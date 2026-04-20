package com.securix.service;

import com.securix.entity.CommissionCfg;
import com.securix.mapper.CommissionCfgMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class CommissionService {

    private final CommissionCfgMapper commissionCfgMapper;

    public CommissionService(CommissionCfgMapper commissionCfgMapper) {
        this.commissionCfgMapper = commissionCfgMapper;
    }

    public BigDecimal calculateCommission(String cuacctCls, String market, String stkCls, BigDecimal orderAmt) {
        CommissionCfg cfg = commissionCfgMapper.selectByKeys(cuacctCls, market, stkCls);
        if (cfg == null) {
            throw new IllegalArgumentException("佣金配置不存在");
        }
        return orderAmt.multiply(cfg.getCommRate()).setScale(4, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateStampTax(String trdId, BigDecimal orderAmt) {
        // Stamp tax only on sell orders
        if ("S".equals(trdId)) {
            return orderAmt.multiply(new BigDecimal("0.001")).setScale(4, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO;
    }
}
