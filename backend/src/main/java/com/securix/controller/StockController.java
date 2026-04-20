package com.securix.controller;

import com.securix.common.Result;
import com.securix.entity.MarketQuote;
import com.securix.entity.StockInfo;
import com.securix.mapper.MarketQuoteMapper;
import com.securix.mapper.StockInfoMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockInfoMapper stockInfoMapper;
    private final MarketQuoteMapper marketQuoteMapper;

    public StockController(StockInfoMapper stockInfoMapper, MarketQuoteMapper marketQuoteMapper) {
        this.stockInfoMapper = stockInfoMapper;
        this.marketQuoteMapper = marketQuoteMapper;
    }

    @GetMapping("/info")
    public Result<StockInfo> getStockInfo(@RequestParam String stkCode) {
        StockInfo info = stockInfoMapper.selectByStkCode(stkCode);
        return Result.success(info);
    }

    @GetMapping("/quote")
    public Result<MarketQuote> getMarketQuote(@RequestParam String stkCode) {
        MarketQuote quote = marketQuoteMapper.selectByStkCode(stkCode);
        return Result.success(quote);
    }
}
