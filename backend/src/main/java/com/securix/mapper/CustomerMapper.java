package com.securix.mapper;

import com.securix.entity.Customer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CustomerMapper {
    Customer selectByCustCode(@Param("custCode") String custCode);
    int insert(Customer customer);
    String selectMaxCustCode();
}
