package com.securix.mapper;

import com.securix.entity.FundAccount;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface FundAccountMapper {
    FundAccount selectByFundAcct(@Param("fundAcct") String fundAcct);
    FundAccount selectByCustCode(@Param("custCode") String custCode);
    int insert(FundAccount fundAccount);
    int updateBalance(FundAccount fundAccount);
    String selectMaxFundAcct();
}
