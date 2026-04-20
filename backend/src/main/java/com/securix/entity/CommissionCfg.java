package com.securix.entity;

import java.math.BigDecimal;

public class CommissionCfg {
    private String cuacctCls;
    private String market;
    private String stkCls;
    private BigDecimal commRate;

    public String getCuacctCls() { return cuacctCls; }
    public void setCuacctCls(String cuacctCls) { this.cuacctCls = cuacctCls; }

    public String getMarket() { return market; }
    public void setMarket(String market) { this.market = market; }

    public String getStkCls() { return stkCls; }
    public void setStkCls(String stkCls) { this.stkCls = stkCls; }

    public BigDecimal getCommRate() { return commRate; }
    public void setCommRate(BigDecimal commRate) { this.commRate = commRate; }
}
