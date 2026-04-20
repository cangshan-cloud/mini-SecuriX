package com.securix.entity;

public class StockPosition {
    private Long positionId;
    private String fundAcct;
    private String market;
    private String stkCode;
    private String stkName;
    private Integer totalQty;
    private Integer availableQty;
    private Integer frozenQty;

    public Long getPositionId() { return positionId; }
    public void setPositionId(Long positionId) { this.positionId = positionId; }

    public String getFundAcct() { return fundAcct; }
    public void setFundAcct(String fundAcct) { this.fundAcct = fundAcct; }

    public String getMarket() { return market; }
    public void setMarket(String market) { this.market = market; }

    public String getStkCode() { return stkCode; }
    public void setStkCode(String stkCode) { this.stkCode = stkCode; }

    public String getStkName() { return stkName; }
    public void setStkName(String stkName) { this.stkName = stkName; }

    public Integer getTotalQty() { return totalQty; }
    public void setTotalQty(Integer totalQty) { this.totalQty = totalQty; }

    public Integer getAvailableQty() { return availableQty; }
    public void setAvailableQty(Integer availableQty) { this.availableQty = availableQty; }

    public Integer getFrozenQty() { return frozenQty; }
    public void setFrozenQty(Integer frozenQty) { this.frozenQty = frozenQty; }
}
