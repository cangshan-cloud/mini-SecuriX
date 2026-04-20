package com.securix.entity;

import java.math.BigDecimal;

public class StockInfo {
    private String market;
    private String stkCode;
    private String stkName;
    private String stkCls;
    private BigDecimal stampTaxRate;

    public String getMarket() { return market; }
    public void setMarket(String market) { this.market = market; }

    public String getStkCode() { return stkCode; }
    public void setStkCode(String stkCode) { this.stkCode = stkCode; }

    public String getStkName() { return stkName; }
    public void setStkName(String stkName) { this.stkName = stkName; }

    public String getStkCls() { return stkCls; }
    public void setStkCls(String stkCls) { this.stkCls = stkCls; }

    public BigDecimal getStampTaxRate() { return stampTaxRate; }
    public void setStampTaxRate(BigDecimal stampTaxRate) { this.stampTaxRate = stampTaxRate; }
}
