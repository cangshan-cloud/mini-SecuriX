package com.securix.controller;

import com.securix.common.Result;
import com.securix.entity.Customer;
import com.securix.service.CustomerService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/customer")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/open")
    public Result<Customer> openCustomer(@RequestParam String custName,
                                         @RequestParam String idType,
                                         @RequestParam String idNo,
                                         @RequestParam String cuacctCls,
                                         @RequestParam String shAcct,
                                         @RequestParam String szAcct,
                                         @RequestParam BigDecimal initialBalance) {
        Customer customer = customerService.openCustomer(custName, idType, idNo, cuacctCls, shAcct, szAcct, initialBalance);
        return Result.success(customer);
    }

    @GetMapping("/get")
    public Result<Customer> getCustomer(@RequestParam String custCode) {
        Customer customer = customerService.getCustomer(custCode);
        return Result.success(customer);
    }
}
