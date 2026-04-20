package com.securix.entity;

import java.math.BigDecimal;

public class FundAccount {
    private String fundAcct;
    private String custCode;
    private String cuacctCls;
    private String currency;
    private BigDecimal balance;
    private BigDecimal availableBal;
    private BigDecimal frozenAmt;
    private String cuacctStatus;

    public String getFundAcct() { return fundAcct; }
    public void setFundAcct(String fundAcct) { this.fundAcct = fundAcct; }

    public String getCustCode() { return custCode; }
    public void setCustCode(String custCode) { this.custCode = custCode; }

    public String getCuacctCls() { return cuacctCls; }
    public void setCuacctCls(String cuacctCls) { this.cuacctCls = cuacctCls; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public BigDecimal getAvailableBal() { return availableBal; }
    public void setAvailableBal(BigDecimal availableBal) { this.availableBal = availableBal; }

    public BigDecimal getFrozenAmt() { return frozenAmt; }
    public void setFrozenAmt(BigDecimal frozenAmt) { this.frozenAmt = frozenAmt; }

    public String getCuacctStatus() { return cuacctStatus; }
    public void setCuacctStatus(String cuacctStatus) { this.cuacctStatus = cuacctStatus; }
}
