package com.securix.service;

import com.securix.common.BusinessException;
import com.securix.common.DictUtil;
import com.securix.entity.*;
import com.securix.mapper.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class QueryService {

    private final CustomerMapper customerMapper;
    private final FundAccountMapper fundAccountMapper;
    private final StockPositionMapper stockPositionMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final MatchInfoMapper matchInfoMapper;
    private final MarketQuoteMapper marketQuoteMapper;
    private final DictUtil dictUtil;

    public QueryService(CustomerMapper customerMapper, FundAccountMapper fundAccountMapper,
                        StockPositionMapper stockPositionMapper, OrderInfoMapper orderInfoMapper,
                        MatchInfoMapper matchInfoMapper, MarketQuoteMapper marketQuoteMapper,
                        DictUtil dictUtil) {
        this.customerMapper = customerMapper;
        this.fundAccountMapper = fundAccountMapper;
        this.stockPositionMapper = stockPositionMapper;
        this.orderInfoMapper = orderInfoMapper;
        this.matchInfoMapper = matchInfoMapper;
        this.marketQuoteMapper = marketQuoteMapper;
        this.dictUtil = dictUtil;
    }

    public Map<String, Object> queryCustomerProfile(String custCode) {
        Customer customer = customerMapper.selectByCustCode(custCode);
        if (customer == null) {
            throw new BusinessException("CUSTOMER_NOT_FOUND", "客户不存在: " + custCode);
        }

        Map<String, Object> profile = new HashMap<>();
        profile.put("custCode", customer.getCustCode());
        profile.put("custName", customer.getCustName());
        profile.put("idTypeName", dictUtil.getDictName("ID_TYPE", customer.getIdType()));
        profile.put("idNo", customer.getIdNo());
        profile.put("cuacctClsName", dictUtil.getDictName("CUACCT_CLS", customer.getCuacctCls()));
        profile.put("shAcct", customer.getShAcct());
        profile.put("szAcct", customer.getSzAcct());
        profile.put("createDate", customer.getCreateDate());

        return profile;
    }

    public Map<String, Object> queryFundAndPosition(String custCode) {
        FundAccount fundAccount = fundAccountMapper.selectByCustCode(custCode);
        if (fundAccount == null) {
            throw new BusinessException("FUND_NOT_FOUND", "资金账户不存在");
        }

        List<StockPosition> positions = stockPositionMapper.selectByFundAcct(fundAccount.getFundAcct());

        // Calculate market value
        BigDecimal totalMarketValue = BigDecimal.ZERO;
        for (StockPosition pos : positions) {
            MarketQuote quote = marketQuoteMapper.selectByStkCode(pos.getStkCode());
            if (quote != null) {
                BigDecimal marketValue = quote.getCurrentPrice().multiply(BigDecimal.valueOf(pos.getTotalQty()));
                totalMarketValue = totalMarketValue.add(marketValue);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("fundAcct", fundAccount.getFundAcct());
        result.put("balance", fundAccount.getBalance());
        result.put("availableBal", fundAccount.getAvailableBal());
        result.put("frozenAmt", fundAccount.getFrozenAmt());
        result.put("cuacctStatusName", dictUtil.getDictName("CUACCT_STATUS", fundAccount.getCuacctStatus()));
        result.put("totalMarketValue", totalMarketValue);
        result.put("positions", positions);

        return result;
    }

    public List<OrderInfo> queryOrderHistory(String custCode, String fundAcct, String stkexAcct,
                                             String startDate, String endDate) {
        String date = (startDate != null && !startDate.isEmpty()) ? startDate : java.time.LocalDate.now().toString();
        if (stkexAcct != null && !stkexAcct.isEmpty()) {
            return orderInfoMapper.selectByStkexAndDate(stkexAcct, date);
        }
        if (fundAcct != null && !fundAcct.isEmpty()) {
            return orderInfoMapper.selectByFundAndDate(fundAcct, date);
        }
        if (custCode != null && !custCode.isEmpty()) {
            return orderInfoMapper.selectByCustAndDate(custCode, date);
        }
        throw new BusinessException("MISSING_QUERY_PARAM", "请至少提供一个查询条件");
    }

    public List<MatchInfo> queryMatchHistory(String custCode, String fundAcct, String stkexAcct, String matchDate) {
        String date = (matchDate != null && !matchDate.isEmpty()) ? matchDate : java.time.LocalDate.now().toString();
        if (stkexAcct != null && !stkexAcct.isEmpty()) {
            return matchInfoMapper.selectByStkexAndDate(stkexAcct, date);
        }
        if (fundAcct != null && !fundAcct.isEmpty()) {
            return matchInfoMapper.selectByFundAndDate(fundAcct, date);
        }
        if (custCode != null && !custCode.isEmpty()) {
            return matchInfoMapper.selectByCustAndDate(custCode, date);
        }
        throw new BusinessException("MISSING_QUERY_PARAM", "请至少提供一个查询条件");
    }

    public MarketQuote queryMarketQuote(String stkCode) {
        return marketQuoteMapper.selectByStkCode(stkCode);
    }
}
