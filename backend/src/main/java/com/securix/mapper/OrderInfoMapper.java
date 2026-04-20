package com.securix.mapper;

import com.securix.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface OrderInfoMapper {
    OrderInfo selectByOrderId(@Param("orderId") String orderId);
    List<OrderInfo> selectByCustAndDate(@Param("custCode") String custCode, @Param("orderDate") String orderDate);
    List<OrderInfo> selectByFundAndDate(@Param("fundAcct") String fundAcct, @Param("orderDate") String orderDate);
    List<OrderInfo> selectByStkexAndDate(@Param("stkexAcct") String stkexAcct, @Param("orderDate") String orderDate);
    List<OrderInfo> selectAvailableForCancel(@Param("custCode") String custCode);
    List<OrderInfo> selectAvailableForMatch(@Param("custCode") String custCode);
    int insert(OrderInfo orderInfo);
    int update(OrderInfo orderInfo);
    String selectMaxOrderIdByDate(@Param("datePrefix") String datePrefix);
}
