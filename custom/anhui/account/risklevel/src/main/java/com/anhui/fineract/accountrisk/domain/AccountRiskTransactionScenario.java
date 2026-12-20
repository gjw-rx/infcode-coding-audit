package com.anhui.fineract.accountrisk.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.Getter;

/**
 * 风险等级为 10 高危风险或原因为 97 受害人保护账户时的保护性限额止付业务场景。
 *
 * <p>
 * 规则 ⑧：保护性限额止付场景为手机银行转账、网上银行转账、POS 转账、智能柜员机转账、ATM 设备转账等非柜面业务，
 * 剔除还款、税费、社保、公共事业缴费等业务场景。
 * </p>
 */
@Getter
public enum AccountRiskTransactionScenario {

    MOBILE_BANKING_TRANSFER("手机银行转账", false, false, true, List.of("MOBILE_TRANSFER")), //
    ONLINE_BANKING_TRANSFER("网上银行转账", false, false, true, List.of("ONLINE_TRANSFER")), //
    POS_TRANSFER("POS转账", false, false, true, List.of("POS")), //
    ITM_TRANSFER("智能柜员机转账", false, false, true, List.of("ITM", "智能柜员机")), //
    ATM_TRANSFER("ATM设备转账", false, false, true, List.of("ATM")), //
    OTHER_NON_COUNTER("其他非柜面业务", false, false, true, List.of("NON_COUNTER")), //
    COUNTER_BUSINESS("柜面业务", true, false, false, List.of("COUNTER")), //
    LOAN_REPAYMENT("还款", false, true, false, List.of("REPAYMENT", "LOAN_REPAYMENT")), //
    TAX_PAYMENT("税费", false, true, false, List.of("TAX")), //
    SOCIAL_SECURITY_PAYMENT("社保", false, true, false, List.of("SOCIAL_SECURITY")), //
    UTILITY_PAYMENT("公共事业缴费", false, true, false, List.of("UTILITY", "PUBLIC_UTILITY"));

    private final String label;
    private final boolean counterBusiness;
    private final boolean excludedFromProtectiveStop;
    private final boolean listedProtectedStopScenario;
    private final List<String> aliases;

    AccountRiskTransactionScenario(String label, boolean counterBusiness, boolean excludedFromProtectiveStop,
            boolean listedProtectedStopScenario, List<String> aliases) {
        this.label = label;
        this.counterBusiness = counterBusiness;
        this.excludedFromProtectiveStop = excludedFromProtectiveStop;
        this.listedProtectedStopScenario = listedProtectedStopScenario;
        this.aliases = aliases;
    }

    public static Optional<AccountRiskTransactionScenario> fromValue(String value) {
        if (value == null || value.isBlank()) {
            return Optional.empty();
        }
        String trimmed = value.trim();
        Optional<AccountRiskTransactionScenario> byName = Arrays.stream(values())
                .filter(scenario -> scenario.name().equalsIgnoreCase(trimmed)).findFirst();
        if (byName.isPresent()) {
            return byName;
        }
        return Arrays.stream(values()).filter(scenario -> scenario.label.equals(trimmed) || scenario.aliases.contains(trimmed))
                .findFirst();
    }

    /**
     * 是否属于保护性限额止付覆盖的场景：非柜面业务且不在剔除范围内。
     */
    public boolean isSubjectToProtectiveStop() {
        return !this.counterBusiness && !this.excludedFromProtectiveStop;
    }
}
