package com.securix.controller;

import com.securix.common.Result;
import com.securix.entity.MarketQuote;
import com.securix.entity.MatchInfo;
import com.securix.entity.OrderInfo;
import com.securix.service.QueryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/query")
public class QueryController {

    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @GetMapping("/customer-profile")
    public Result<Map<String, Object>> queryCustomerProfile(@RequestParam String custCode) {
        Map<String, Object> profile = queryService.queryCustomerProfile(custCode);
        return Result.success(profile);
    }

    @GetMapping("/fund-position")
    public Result<Map<String, Object>> queryFundAndPosition(@RequestParam String custCode) {
        Map<String, Object> result = queryService.queryFundAndPosition(custCode);
        return Result.success(result);
    }

    @GetMapping("/order-history")
    public Result<List<OrderInfo>> queryOrderHistory(@RequestParam(required = false) String custCode,
                                                      @RequestParam(required = false) String fundAcct,
                                                      @RequestParam(required = false) String stkexAcct,
                                                      @RequestParam(required = false) String startDate,
                                                      @RequestParam(required = false) String endDate) {
        List<OrderInfo> orders = queryService.queryOrderHistory(custCode, fundAcct, stkexAcct, startDate, endDate);
        return Result.success(orders);
    }

    @GetMapping("/match-history")
    public Result<List<MatchInfo>> queryMatchHistory(@RequestParam(required = false) String custCode,
                                                      @RequestParam(required = false) String fundAcct,
                                                      @RequestParam(required = false) String stkexAcct,
                                                      @RequestParam(required = false) String matchDate) {
        List<MatchInfo> matches = queryService.queryMatchHistory(custCode, fundAcct, stkexAcct, matchDate);
        return Result.success(matches);
    }

    @GetMapping("/market-quote")
    public Result<MarketQuote> queryMarketQuote(@RequestParam String stkCode) {
        MarketQuote quote = queryService.queryMarketQuote(stkCode);
        return Result.success(quote);
    }
}
