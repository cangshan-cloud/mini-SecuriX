package com.securix.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class MatchInfo {
    private String matchId;
    private String orderId;
    private String custCode;
    private String fundAcct;
    private String market;
    private String stkCode;
    private String stkName;
    private String trdId;
    private BigDecimal matchPrice;
    private Integer matchQty;
    private BigDecimal matchAmt;
    private BigDecimal actualCommission;
    private BigDecimal actualStampTax;
    private BigDecimal actualTotalFee;
    private LocalDate matchDate;
    private LocalTime matchTime;

    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getCustCode() { return custCode; }
    public void setCustCode(String custCode) { this.custCode = custCode; }

    public String getFundAcct() { return fundAcct; }
    public void setFundAcct(String fundAcct) { this.fundAcct = fundAcct; }

    public String getMarket() { return market; }
    public void setMarket(String market) { this.market = market; }

    public String getStkCode() { return stkCode; }
    public void setStkCode(String stkCode) { this.stkCode = stkCode; }

    public String getStkName() { return stkName; }
    public void setStkName(String stkName) { this.stkName = stkName; }

    public String getTrdId() { return trdId; }
    public void setTrdId(String trdId) { this.trdId = trdId; }

    public BigDecimal getMatchPrice() { return matchPrice; }
    public void setMatchPrice(BigDecimal matchPrice) { this.matchPrice = matchPrice; }

    public Integer getMatchQty() { return matchQty; }
    public void setMatchQty(Integer matchQty) { this.matchQty = matchQty; }

    public BigDecimal getMatchAmt() { return matchAmt; }
    public void setMatchAmt(BigDecimal matchAmt) { this.matchAmt = matchAmt; }

    public BigDecimal getActualCommission() { return actualCommission; }
    public void setActualCommission(BigDecimal actualCommission) { this.actualCommission = actualCommission; }

    public BigDecimal getActualStampTax() { return actualStampTax; }
    public void setActualStampTax(BigDecimal actualStampTax) { this.actualStampTax = actualStampTax; }

    public BigDecimal getActualTotalFee() { return actualTotalFee; }
    public void setActualTotalFee(BigDecimal actualTotalFee) { this.actualTotalFee = actualTotalFee; }

    public LocalDate getMatchDate() { return matchDate; }
    public void setMatchDate(LocalDate matchDate) { this.matchDate = matchDate; }

    public LocalTime getMatchTime() { return matchTime; }
    public void setMatchTime(LocalTime matchTime) { this.matchTime = matchTime; }
}
