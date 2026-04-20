package com.securix.entity;

import java.math.BigDecimal;

public class MarketQuote {
    private String stkCode;
    private BigDecimal currentPrice;
    private BigDecimal prevClose;
    private BigDecimal limitUp;
    private BigDecimal limitDown;

    public String getStkCode() { return stkCode; }
    public void setStkCode(String stkCode) { this.stkCode = stkCode; }

    public BigDecimal getCurrentPrice() { return currentPrice; }
    public void setCurrentPrice(BigDecimal currentPrice) { this.currentPrice = currentPrice; }

    public BigDecimal getPrevClose() { return prevClose; }
    public void setPrevClose(BigDecimal prevClose) { this.prevClose = prevClose; }

    public BigDecimal getLimitUp() { return limitUp; }
    public void setLimitUp(BigDecimal limitUp) { this.limitUp = limitUp; }

    public BigDecimal getLimitDown() { return limitDown; }
    public void setLimitDown(BigDecimal limitDown) { this.limitDown = limitDown; }
}
