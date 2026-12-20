package com.anhui.fineract.accountrisk.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 账户风险等级档案。
 *
 * <p>
 * {@code base*} 字段保存非临时（正式）风险等级及原因；{@code current*} 字段保存最近一次维护后的风险等级及原因。
 * 当临时调整生效时有效值取 {@code current*}，临时调整到期或撤销后恢复为 {@code base*} 与对应限额。
 * </p>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRiskProfileRecord {

    private Long id;
    private String accountNo;
    private String currencyCode;
    private String accountSubNo;
    private String productTypeCode;

    private String baseRiskLevelCode;
    private String baseRiskReasonCode;
    private String baseReasonDescription;

    private String currentRiskLevelCode;
    private String currentRiskReasonCode;
    private String currentReasonDescription;

    private boolean temporaryAdjustment;
    private LocalDate temporaryExpiryDate;

    @Builder.Default
    private BigDecimal currentRiskLimitAmount = BigDecimal.ZERO;
    @Builder.Default
    private BigDecimal accumulatedRiskAmount = BigDecimal.ZERO;
    private boolean protectiveStopActive;

    private String lastChannel;
    private String lastUpdatedBy;
    private Instant lastUpdatedAt;
}
