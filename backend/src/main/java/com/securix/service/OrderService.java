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
public class OrderService {

    private final OrderInfoMapper orderInfoMapper;
    private final FundAccountMapper fundAccountMapper;
    private final StockPositionMapper stockPositionMapper;
    private final StockInfoMapper stockInfoMapper;
    private final MarketQuoteMapper marketQuoteMapper;
    private final CommissionService commissionService;

    public OrderService(OrderInfoMapper orderInfoMapper, FundAccountMapper fundAccountMapper,
                        StockPositionMapper stockPositionMapper, StockInfoMapper stockInfoMapper,
                        MarketQuoteMapper marketQuoteMapper, CommissionService commissionService) {
        this.orderInfoMapper = orderInfoMapper;
        this.fundAccountMapper = fundAccountMapper;
        this.stockPositionMapper = stockPositionMapper;
        this.stockInfoMapper = stockInfoMapper;
        this.marketQuoteMapper = marketQuoteMapper;
        this.commissionService = commissionService;
    }

    @Transactional
    public OrderInfo placeOrder(String custCode, String fundAcct, String stkCode, String trdId,
                                BigDecimal orderPrice, Integer orderQty) {
        // Validate quantity multiple of 100
        if (orderQty % 100 != 0) {
            throw new BusinessException("INVALID_QTY", "委托数量必须为100的整数倍");
        }

        // Get stock info
        StockInfo stockInfo = stockInfoMapper.selectByStkCode(stkCode);
        if (stockInfo == null) {
            throw new BusinessException("STOCK_NOT_FOUND", "证券不存在: " + stkCode);
        }

        // Validate price within limit up/down
        MarketQuote quote = marketQuoteMapper.selectByStkCode(stkCode);
        if (orderPrice.compareTo(quote.getLimitUp()) > 0 || orderPrice.compareTo(quote.getLimitDown()) < 0) {
            throw new BusinessException("PRICE_OUT_OF_RANGE", "委托价格超出涨跌停范围");
        }

        // Calculate amounts
        BigDecimal orderAmt = orderPrice.multiply(BigDecimal.valueOf(orderQty));
        BigDecimal commission = commissionService.calculateCommission(
                fundAccountMapper.selectByFundAcct(fundAcct).getCuacctCls(),
                stockInfo.getMarket(), stockInfo.getStkCls(), orderAmt);
        BigDecimal stampTax = commissionService.calculateStampTax(trdId, orderAmt);
        BigDecimal totalFee = commission.add(stampTax);

        // Get fund account
        FundAccount fundAccount = fundAccountMapper.selectByFundAcct(fundAcct);
        if (fundAccount == null) {
            throw new BusinessException("FUND_NOT_FOUND", "资金账户不存在: " + fundAcct);
        }

        if ("B".equals(trdId)) {
            // Buy: freeze funds
            BigDecimal frozenAmt = orderAmt.add(totalFee);
            if (fundAccount.getAvailableBal().compareTo(frozenAmt) < 0) {
                throw new BusinessException("INSUFFICIENT_FUND", "可用资金不足");
            }
            fundAccount.setAvailableBal(fundAccount.getAvailableBal().subtract(frozenAmt));
            fundAccount.setFrozenAmt(fundAccount.getFrozenAmt().add(frozenAmt));
            fundAccountMapper.updateBalance(fundAccount);
        } else {
            // Sell: freeze shares
            StockPosition position = stockPositionMapper.selectByFundAndStk(fundAcct, stkCode);
            if (position == null || position.getAvailableQty() < orderQty) {
                throw new BusinessException("INSUFFICIENT_POSITION", "可用持仓不足");
            }
            position.setAvailableQty(position.getAvailableQty() - orderQty);
            position.setFrozenQty(position.getFrozenQty() + orderQty);
            stockPositionMapper.update(position);
        }

        // Create order
        String orderId = generateOrderId();
        String stkexAcct = "B".equals(trdId) ? getShOrSzAcct(fundAccount.getCustCode(), stockInfo.getMarket()) : stkCode;

        OrderInfo order = new OrderInfo();
        order.setOrderId(orderId);
        order.setCustCode(custCode);
        order.setFundAcct(fundAcct);
        order.setStkexAcct(stkexAcct);
        order.setMarket(stockInfo.getMarket());
        order.setStkCode(stkCode);
        order.setStkName(stockInfo.getStkName());
        order.setTrdId(trdId);
        order.setOrderPrice(orderPrice);
        order.setOrderQty(orderQty);
        order.setOrderAmt(orderAmt);
        order.setOrderFrozenAmt("B".equals(trdId) ? orderAmt.add(totalFee) : BigDecimal.ZERO);
        order.setCommission(commission);
        order.setStampTax(stampTax);
        order.setTotalFee(totalFee);
        order.setMatchedQty(0);
        order.setMatchedAmt(BigDecimal.ZERO);
        order.setOrderStatus("2");
        order.setIsWithdraw("F");
        order.setOrderDate(LocalDate.now());
        order.setOrderTime(LocalTime.now());
        orderInfoMapper.insert(order);

        return order;
    }

    @Transactional
    public OrderInfo cancelOrder(String orderId) {
        OrderInfo order = orderInfoMapper.selectByOrderId(orderId);
        if (order == null) {
            throw new BusinessException("ORDER_NOT_FOUND", "委托不存在: " + orderId);
        }
        if (!"2".equals(order.getOrderStatus()) && !"7".equals(order.getOrderStatus())) {
            throw new BusinessException("ORDER_CANNOT_CANCEL", "委托状态不允许撤单");
        }

        // Calculate remaining quantity to cancel
        int cancelQty = order.getOrderQty() - order.getMatchedQty();

        // Unfreeze funds or shares (proportional for partial matches)
        if ("B".equals(order.getTrdId())) {
            FundAccount fundAccount = fundAccountMapper.selectByFundAcct(order.getFundAcct());
            BigDecimal unfrozenAmt = order.getOrderFrozenAmt()
                    .multiply(BigDecimal.valueOf(cancelQty))
                    .divide(BigDecimal.valueOf(order.getOrderQty()), 2, RoundingMode.HALF_UP);
            fundAccount.setFrozenAmt(fundAccount.getFrozenAmt().subtract(unfrozenAmt));
            fundAccount.setAvailableBal(fundAccount.getAvailableBal().add(unfrozenAmt));
            fundAccountMapper.updateBalance(fundAccount);
        } else {
            StockPosition position = stockPositionMapper.selectByFundAndStk(order.getFundAcct(), order.getStkCode());
            if (position != null) {
                position.setFrozenQty(position.getFrozenQty() - cancelQty);
                position.setAvailableQty(position.getAvailableQty() + cancelQty);
                stockPositionMapper.update(position);
            }
        }

        order.setOrderStatus("6");
        order.setIsWithdraw("T");
        orderInfoMapper.update(order);

        return order;
    }

    private String generateOrderId() {
        String datePrefix = LocalDate.now().toString().replace("-", "");
        String maxId = orderInfoMapper.selectMaxOrderIdByDate(datePrefix);
        int seq = 1;
        if (maxId != null) {
            seq = Integer.parseInt(maxId.substring(8)) + 1;
        }
        return datePrefix + String.format("%04d", seq);
    }

    private String getShOrSzAcct(String custCode, String market) {
        // This would need customer lookup - simplified for now
        return custCode;
    }
}
