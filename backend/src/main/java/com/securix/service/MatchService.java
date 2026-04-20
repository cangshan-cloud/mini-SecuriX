package com.securix.service;

import com.securix.common.BusinessException;
import com.securix.entity.*;
import com.securix.mapper.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalTime;

@Service
public class MatchService {

    private final OrderInfoMapper orderInfoMapper;
    private final MatchInfoMapper matchInfoMapper;
    private final FundAccountMapper fundAccountMapper;
    private final StockPositionMapper stockPositionMapper;
    private final StockInfoMapper stockInfoMapper;
    private final CommissionService commissionService;
    private final CustomerMapper customerMapper;
    private final MarketQuoteMapper marketQuoteMapper;

    public MatchService(OrderInfoMapper orderInfoMapper, MatchInfoMapper matchInfoMapper,
                        FundAccountMapper fundAccountMapper, StockPositionMapper stockPositionMapper,
                        StockInfoMapper stockInfoMapper, CommissionService commissionService,
                        CustomerMapper customerMapper, MarketQuoteMapper marketQuoteMapper) {
        this.orderInfoMapper = orderInfoMapper;
        this.matchInfoMapper = matchInfoMapper;
        this.fundAccountMapper = fundAccountMapper;
        this.stockPositionMapper = stockPositionMapper;
        this.stockInfoMapper = stockInfoMapper;
        this.commissionService = commissionService;
        this.customerMapper = customerMapper;
        this.marketQuoteMapper = marketQuoteMapper;
    }

    @Transactional
    public MatchInfo matchOrder(String orderId, BigDecimal matchPrice, Integer matchQty) {
        OrderInfo order = orderInfoMapper.selectByOrderId(orderId);
        if (order == null) {
            throw new BusinessException("ORDER_NOT_FOUND", "委托不存在: " + orderId);
        }
        if (!"2".equals(order.getOrderStatus()) && !"7".equals(order.getOrderStatus())) {
            throw new BusinessException("ORDER_CANNOT_MATCH", "委托状态不允许成交");
        }

        // Validate match quantity
        int remainingQty = order.getOrderQty() - order.getMatchedQty();
        if (matchQty > remainingQty) {
            throw new BusinessException("MATCH_QTY_EXCEEDED", "成交数量超过剩余可成交数量");
        }

        // Validate match price
        if (matchPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("INVALID_PRICE", "成交价格必须大于0");
        }
        MarketQuote quote = marketQuoteMapper.selectByStkCode(order.getStkCode());
        if (quote == null) {
            throw new BusinessException("QUOTE_NOT_FOUND", "行情不存在: " + order.getStkCode());
        }
        if (matchPrice.compareTo(quote.getLimitUp()) > 0 || matchPrice.compareTo(quote.getLimitDown()) < 0) {
            throw new BusinessException("PRICE_OUT_OF_RANGE", "成交价格超出涨跌停范围");
        }

        // Calculate actual amounts and fees
        BigDecimal matchAmt = matchPrice.multiply(BigDecimal.valueOf(matchQty));
        StockInfo stockInfo = stockInfoMapper.selectByStkCode(order.getStkCode());
        FundAccount fundAccount = fundAccountMapper.selectByFundAcct(order.getFundAcct());
        Customer customer = customerMapper.selectByCustCode(order.getCustCode());

        BigDecimal actualCommission = commissionService.calculateCommission(
                customer.getCuacctCls(), stockInfo.getMarket(), stockInfo.getStkCls(), matchAmt);
        BigDecimal actualStampTax = commissionService.calculateStampTax(order.getTrdId(), matchAmt);
        BigDecimal actualTotalFee = actualCommission.add(actualStampTax);

        if ("B".equals(order.getTrdId())) {
            // Buy: deduct frozen funds, add position
            BigDecimal frozenForThisMatch = order.getOrderFrozenAmt()
                    .multiply(BigDecimal.valueOf(matchQty))
                    .divide(BigDecimal.valueOf(order.getOrderQty()), 2, RoundingMode.HALF_UP);

            fundAccount.setFrozenAmt(fundAccount.getFrozenAmt().subtract(frozenForThisMatch));
            fundAccount.setBalance(fundAccount.getBalance().subtract(actualTotalFee).add(frozenForThisMatch.subtract(matchAmt.add(actualTotalFee))));
            fundAccount.setAvailableBal(fundAccount.getAvailableBal().add(frozenForThisMatch.subtract(matchAmt.add(actualTotalFee))));
            fundAccountMapper.updateBalance(fundAccount);

            // Add position
            StockPosition position = stockPositionMapper.selectByFundAndStk(order.getFundAcct(), order.getStkCode());
            if (position == null) {
                position = new StockPosition();
                position.setFundAcct(order.getFundAcct());
                position.setMarket(order.getMarket());
                position.setStkCode(order.getStkCode());
                position.setStkName(order.getStkName());
                position.setTotalQty(matchQty);
                position.setAvailableQty(matchQty);
                position.setFrozenQty(0);
                stockPositionMapper.insert(position);
            } else {
                position.setTotalQty(position.getTotalQty() + matchQty);
                position.setAvailableQty(position.getAvailableQty() + matchQty);
                stockPositionMapper.update(position);
            }
        } else {
            // Sell: deduct frozen shares, add funds
            StockPosition position = stockPositionMapper.selectByFundAndStk(order.getFundAcct(), order.getStkCode());
            position.setFrozenQty(position.getFrozenQty() - matchQty);
            position.setTotalQty(position.getTotalQty() - matchQty);
            stockPositionMapper.update(position);

            // Add funds (net of fees)
            BigDecimal netAmount = matchAmt.subtract(actualTotalFee);
            fundAccount.setBalance(fundAccount.getBalance().add(netAmount));
            fundAccount.setAvailableBal(fundAccount.getAvailableBal().add(netAmount));
            fundAccountMapper.updateBalance(fundAccount);
        }

        // Update order
        order.setMatchedQty(order.getMatchedQty() + matchQty);
        order.setMatchedAmt(order.getMatchedAmt().add(matchAmt));
        if (order.getMatchedQty().equals(order.getOrderQty())) {
            order.setOrderStatus("8"); // 已成
        } else {
            order.setOrderStatus("7"); // 部成
        }
        orderInfoMapper.update(order);

        // Create match record
        String matchId = generateMatchId();
        MatchInfo match = new MatchInfo();
        match.setMatchId(matchId);
        match.setOrderId(orderId);
        match.setCustCode(order.getCustCode());
        match.setFundAcct(order.getFundAcct());
        match.setMarket(order.getMarket());
        match.setStkCode(order.getStkCode());
        match.setStkName(order.getStkName());
        match.setTrdId(order.getTrdId());
        match.setMatchPrice(matchPrice);
        match.setMatchQty(matchQty);
        match.setMatchAmt(matchAmt);
        match.setActualCommission(actualCommission);
        match.setActualStampTax(actualStampTax);
        match.setActualTotalFee(actualTotalFee);
        match.setMatchDate(LocalDate.now());
        match.setMatchTime(LocalTime.now());
        matchInfoMapper.insert(match);

        return match;
    }

    private String generateMatchId() {
        String datePrefix = LocalDate.now().toString().replace("-", "");
        String maxId = matchInfoMapper.selectMaxMatchIdByDate(datePrefix);
        int seq = 1;
        if (maxId != null) {
            seq = Integer.parseInt(maxId.substring(8)) + 1;
        }
        return datePrefix + String.format("%04d", seq);
    }
}
