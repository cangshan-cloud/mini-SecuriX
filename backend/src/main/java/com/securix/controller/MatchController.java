package com.securix.controller;

import com.securix.common.Result;
import com.securix.entity.MatchInfo;
import com.securix.service.MatchService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/match")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/execute")
    public Result<MatchInfo> matchOrder(@RequestParam String orderId,
                                        @RequestParam BigDecimal matchPrice,
                                        @RequestParam Integer matchQty) {
        MatchInfo match = matchService.matchOrder(orderId, matchPrice, matchQty);
        return Result.success(match);
    }
}
