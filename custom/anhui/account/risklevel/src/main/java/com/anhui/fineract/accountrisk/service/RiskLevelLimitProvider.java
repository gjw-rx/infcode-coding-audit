package com.anhui.fineract.accountrisk.service;

import java.math.BigDecimal;

/**
 * 根据风险等级代码获取账户风险限额值。
 */
public interface RiskLevelLimitProvider {

    BigDecimal limitFor(String riskLevelCode);
}
