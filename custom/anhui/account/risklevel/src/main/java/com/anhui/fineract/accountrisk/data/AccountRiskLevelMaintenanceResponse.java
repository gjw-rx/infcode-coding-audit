package com.anhui.fineract.accountrisk.data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 账户风险等级维护输出要素。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRiskLevelMaintenanceResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String accountNo;
    private String currencyCode;
    private String accountSubNo;
    private String productTypeCode;

    /** 当前生效的账户风险等级代码。 */
    private String riskLevelCode;
    /** 当前生效的风险标识原因代码。 */
    private String riskReasonCode;
    /** 当前生效的标识原因说明。 */
    private String reasonDescription;

    /** 正式（非临时）风险等级代码，临时调整到期或撤销后恢复至此等级。 */
    private String baseRiskLevelCode;
    /** 正式（非临时）风险标识原因代码。 */
    private String baseRiskReasonCode;

    private boolean temporaryAdjustment;
    private LocalDate temporaryExpiryDate;

    /** 账户风险限额，已累计的风险等级限额不清零。 */
    private BigDecimal riskLimitAmount;
    private BigDecimal accumulatedRiskAmount;

    /** 是否处于保护性限额止付状态（10 高危风险或 97 受害人保护账户）。 */
    private boolean protectiveStopActive;
    /** 保护性限额止付覆盖的业务场景。 */
    private List<String> protectiveStopScenarios;

    private Instant lastUpdatedAt;
}
