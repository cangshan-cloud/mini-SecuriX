package com.securix.mapper;

import com.securix.entity.CommissionCfg;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CommissionCfgMapper {
    CommissionCfg selectByKeys(@Param("cuacctCls") String cuacctCls, @Param("market") String market, @Param("stkCls") String stkCls);
}
