package com.anhui.fineract.accountrisk.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 账户风险等级当前生效状态（已考虑临时调整是否到期）。
 */
public record AccountRiskEffectiveState(String riskLevelCode, String riskReasonCode, String reasonDescription,
        boolean temporaryAdjustment, LocalDate temporaryExpiryDate, BigDecimal riskLimitAmount, boolean protectiveStopActive) {

    public static AccountRiskEffectiveState empty() {
        return new AccountRiskEffectiveState(null, null, null, false, null, BigDecimal.ZERO, false);
    }
}
