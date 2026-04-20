package com.securix.controller;

import com.securix.common.Result;
import com.securix.entity.OrderInfo;
import com.securix.mapper.OrderInfoMapper;
import com.securix.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;
    private final OrderInfoMapper orderInfoMapper;

    public OrderController(OrderService orderService, OrderInfoMapper orderInfoMapper) {
        this.orderService = orderService;
        this.orderInfoMapper = orderInfoMapper;
    }

    @PostMapping("/place")
    public Result<OrderInfo> placeOrder(@RequestParam String custCode,
                                        @RequestParam String fundAcct,
                                        @RequestParam String stkCode,
                                        @RequestParam String trdId,
                                        @RequestParam BigDecimal orderPrice,
                                        @RequestParam Integer orderQty) {
        OrderInfo order = orderService.placeOrder(custCode, fundAcct, stkCode, trdId, orderPrice, orderQty);
        return Result.success(order);
    }

    @PostMapping("/cancel")
    public Result<OrderInfo> cancelOrder(@RequestParam String orderId) {
        OrderInfo order = orderService.cancelOrder(orderId);
        return Result.success(order);
    }

    @GetMapping("/available-cancel")
    public Result<List<OrderInfo>> getAvailableForCancel(@RequestParam String custCode) {
        List<OrderInfo> orders = orderInfoMapper.selectAvailableForCancel(custCode);
        return Result.success(orders);
    }

    @GetMapping("/available-match")
    public Result<List<OrderInfo>> getAvailableForMatch(@RequestParam String custCode) {
        List<OrderInfo> orders = orderInfoMapper.selectAvailableForMatch(custCode);
        return Result.success(orders);
    }
}
