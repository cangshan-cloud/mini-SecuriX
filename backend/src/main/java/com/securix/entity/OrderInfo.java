package com.securix.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class OrderInfo {
    private String orderId;
    private String custCode;
    private String fundAcct;
    private String stkexAcct;
    private String market;
    private String stkCode;
    private String stkName;
    private String trdId;
    private BigDecimal orderPrice;
    private Integer orderQty;
    private BigDecimal orderAmt;
    private BigDecimal orderFrozenAmt;
    private BigDecimal commission;
    private BigDecimal stampTax;
    private BigDecimal totalFee;
    private Integer matchedQty;
    private BigDecimal matchedAmt;
    private String orderStatus;
    private String isWithdraw;
    private LocalDate orderDate;
    private LocalTime orderTime;

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getCustCode() { return custCode; }
    public void setCustCode(String custCode) { this.custCode = custCode; }

    public String getFundAcct() { return fundAcct; }
    public void setFundAcct(String fundAcct) { this.fundAcct = fundAcct; }

    public String getStkexAcct() { return stkexAcct; }
    public void setStkexAcct(String stkexAcct) { this.stkexAcct = stkexAcct; }

    public String getMarket() { return market; }
    public void setMarket(String market) { this.market = market; }

    public String getStkCode() { return stkCode; }
    public void setStkCode(String stkCode) { this.stkCode = stkCode; }

    public String getStkName() { return stkName; }
    public void setStkName(String stkName) { this.stkName = stkName; }

    public String getTrdId() { return trdId; }
    public void setTrdId(String trdId) { this.trdId = trdId; }

    public BigDecimal getOrderPrice() { return orderPrice; }
    public void setOrderPrice(BigDecimal orderPrice) { this.orderPrice = orderPrice; }

    public Integer getOrderQty() { return orderQty; }
    public void setOrderQty(Integer orderQty) { this.orderQty = orderQty; }

    public BigDecimal getOrderAmt() { return orderAmt; }
    public void setOrderAmt(BigDecimal orderAmt) { this.orderAmt = orderAmt; }

    public BigDecimal getOrderFrozenAmt() { return orderFrozenAmt; }
    public void setOrderFrozenAmt(BigDecimal orderFrozenAmt) { this.orderFrozenAmt = orderFrozenAmt; }

    public BigDecimal getCommission() { return commission; }
    public void setCommission(BigDecimal commission) { this.commission = commission; }

    public BigDecimal getStampTax() { return stampTax; }
    public void setStampTax(BigDecimal stampTax) { this.stampTax = stampTax; }

    public BigDecimal getTotalFee() { return totalFee; }
    public void setTotalFee(BigDecimal totalFee) { this.totalFee = totalFee; }

    public Integer getMatchedQty() { return matchedQty; }
    public void setMatchedQty(Integer matchedQty) { this.matchedQty = matchedQty; }

    public BigDecimal getMatchedAmt() { return matchedAmt; }
    public void setMatchedAmt(BigDecimal matchedAmt) { this.matchedAmt = matchedAmt; }

    public String getOrderStatus() { return orderStatus; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public String getIsWithdraw() { return isWithdraw; }
    public void setIsWithdraw(String isWithdraw) { this.isWithdraw = isWithdraw; }

    public LocalDate getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDate orderDate) { this.orderDate = orderDate; }

    public LocalTime getOrderTime() { return orderTime; }
    public void setOrderTime(LocalTime orderTime) { this.orderTime = orderTime; }
}
