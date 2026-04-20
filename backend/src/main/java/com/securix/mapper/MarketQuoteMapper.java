package com.securix.mapper;

import com.securix.entity.MarketQuote;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface MarketQuoteMapper {
    MarketQuote selectByStkCode(@Param("stkCode") String stkCode);
}
