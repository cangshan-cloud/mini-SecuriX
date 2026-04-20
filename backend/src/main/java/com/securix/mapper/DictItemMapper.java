package com.securix.mapper;

import com.securix.entity.DictItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DictItemMapper {
    DictItem selectByKeys(@Param("dictId") String dictId, @Param("itemCode") String itemCode);
}
