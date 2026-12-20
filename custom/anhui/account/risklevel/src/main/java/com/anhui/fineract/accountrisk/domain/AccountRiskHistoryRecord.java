package com.anhui.fineract.accountrisk.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 账户风险等级变更登记信息。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRiskHistoryRecord {

    private Long id;
    private String accountNo;
    private String currencyCode;
    private String accountSubNo;
    private String productTypeCode;
    private String changeType;

    private String beforeRiskLevelCode;
    private String beforeRiskReasonCode;
    private String beforeReasonDescription;
    private boolean beforeTemporaryAdjustment;
    private LocalDate beforeTemporaryExpiryDate;
    private BigDecimal beforeRiskLimitAmount;

    private String afterRiskLevelCode;
    private String afterRiskReasonCode;
    private String afterReasonDescription;
    private boolean afterTemporaryAdjustment;
    private LocalDate afterTemporaryExpiryDate;
    private BigDecimal afterRiskLimitAmount;

    private String channel;
    private String operator;
    private LocalDate businessDate;
    private Instant changedAt;
}
