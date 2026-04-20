package com.securix.mapper;

import com.securix.entity.StockPosition;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface StockPositionMapper {
    StockPosition selectByFundAndStk(@Param("fundAcct") String fundAcct, @Param("stkCode") String stkCode);
    List<StockPosition> selectByFundAcct(@Param("fundAcct") String fundAcct);
    int insert(StockPosition stockPosition);
    int update(StockPosition stockPosition);
}
