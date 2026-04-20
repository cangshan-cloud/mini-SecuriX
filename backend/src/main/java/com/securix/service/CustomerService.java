package com.securix.service;

import com.securix.common.BusinessException;
import com.securix.entity.Customer;
import com.securix.entity.FundAccount;
import com.securix.mapper.CustomerMapper;
import com.securix.mapper.FundAccountMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class CustomerService {

    private final CustomerMapper customerMapper;
    private final FundAccountMapper fundAccountMapper;

    public CustomerService(CustomerMapper customerMapper, FundAccountMapper fundAccountMapper) {
        this.customerMapper = customerMapper;
        this.fundAccountMapper = fundAccountMapper;
    }

    @Transactional
    public Customer openCustomer(String custName, String idType, String idNo, String cuacctCls,
                                  String shAcct, String szAcct, BigDecimal initialBalance) {
        // Generate customer code
        String custCode = generateCustCode();
        // Generate fund account
        String fundAcct = generateFundAcct();

        // Create customer
        Customer customer = new Customer();
        customer.setCustCode(custCode);
        customer.setCustName(custName);
        customer.setIdType(idType);
        customer.setIdNo(idNo);
        customer.setCuacctCls(cuacctCls);
        customer.setShAcct(shAcct);
        customer.setSzAcct(szAcct);
        customer.setCreateDate(LocalDate.now());
        customerMapper.insert(customer);

        // Create fund account
        FundAccount fundAccount = new FundAccount();
        fundAccount.setFundAcct(fundAcct);
        fundAccount.setCustCode(custCode);
        fundAccount.setCuacctCls(cuacctCls);
        fundAccount.setCurrency("0");
        fundAccount.setBalance(initialBalance);
        fundAccount.setAvailableBal(initialBalance);
        fundAccount.setFrozenAmt(BigDecimal.ZERO);
        fundAccount.setCuacctStatus("0");
        fundAccountMapper.insert(fundAccount);

        return customer;
    }

    public Customer getCustomer(String custCode) {
        Customer customer = customerMapper.selectByCustCode(custCode);
        if (customer == null) {
            throw new BusinessException("CUSTOMER_NOT_FOUND", "客户不存在: " + custCode);
        }
        return customer;
    }

    private String generateCustCode() {
        String maxCode = customerMapper.selectMaxCustCode();
        if (maxCode == null) {
            return "C000001";
        }
        int num = Integer.parseInt(maxCode.substring(1)) + 1;
        return String.format("C%06d", num);
    }

    private String generateFundAcct() {
        String maxCode = fundAccountMapper.selectMaxFundAcct();
        if (maxCode == null) {
            return "F000001";
        }
        int num = Integer.parseInt(maxCode.substring(1)) + 1;
        return String.format("F%06d", num);
    }
}
