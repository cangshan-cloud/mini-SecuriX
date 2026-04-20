package com.securix.entity;

import java.time.LocalDate;

public class Customer {
    private String custCode;
    private String custName;
    private String idType;
    private String idNo;
    private String cuacctCls;
    private String shAcct;
    private String szAcct;
    private LocalDate createDate;

    public String getCustCode() { return custCode; }
    public void setCustCode(String custCode) { this.custCode = custCode; }

    public String getCustName() { return custName; }
    public void setCustName(String custName) { this.custName = custName; }

    public String getIdType() { return idType; }
    public void setIdType(String idType) { this.idType = idType; }

    public String getIdNo() { return idNo; }
    public void setIdNo(String idNo) { this.idNo = idNo; }

    public String getCuacctCls() { return cuacctCls; }
    public void setCuacctCls(String cuacctCls) { this.cuacctCls = cuacctCls; }

    public String getShAcct() { return shAcct; }
    public void setShAcct(String shAcct) { this.shAcct = shAcct; }

    public String getSzAcct() { return szAcct; }
    public void setSzAcct(String szAcct) { this.szAcct = szAcct; }

    public LocalDate getCreateDate() { return createDate; }
    public void setCreateDate(LocalDate createDate) { this.createDate = createDate; }
}
