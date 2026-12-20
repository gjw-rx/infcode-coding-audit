package com.anhui.fineract.accountrisk.data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 交易保护性限额止付检查结果。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRiskTransactionCheckResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String accountNo;
    private String scenario;
    private boolean allowed;
    private boolean blocked;
    /** 是否属于保护性限额止付覆盖场景（非柜面且未剔除）。 */
    private boolean protectedScenario;
    /** 判定结果说明：NOT_PROTECTIVE_STOP / SCENARIO_EXCLUDED / WITHIN_PROTECTIVE_LIMIT / PROTECTIVE_LIMIT_EXCEEDED / PROTECTIVE_LIMIT_EXHAUSTED。 */
    private String resultCode;
    private String message;
    private String riskLevelCode;
    private String riskReasonCode;
    private boolean protectiveStopActive;
    private BigDecimal riskLimitAmount;
    private BigDecimal accumulatedRiskAmount;
    private BigDecimal remainingRiskLimitAmount;
    private LocalDate businessDate;
}
