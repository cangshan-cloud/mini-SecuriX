package com.securix.mapper;

import com.securix.entity.MatchInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface MatchInfoMapper {
    MatchInfo selectByMatchId(@Param("matchId") String matchId);
    List<MatchInfo> selectByOrderId(@Param("orderId") String orderId);
    List<MatchInfo> selectByCustAndDate(@Param("custCode") String custCode, @Param("matchDate") String matchDate);
    List<MatchInfo> selectByFundAndDate(@Param("fundAcct") String fundAcct, @Param("matchDate") String matchDate);
    List<MatchInfo> selectByStkexAndDate(@Param("stkexAcct") String stkexAcct, @Param("matchDate") String matchDate);
    int insert(MatchInfo matchInfo);
    String selectMaxMatchIdByDate(@Param("datePrefix") String datePrefix);
}
