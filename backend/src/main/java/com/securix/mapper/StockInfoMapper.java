package com.securix.mapper;

import com.securix.entity.StockInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface StockInfoMapper {
    StockInfo selectByStkCode(@Param("stkCode") String stkCode);
}
