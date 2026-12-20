package com.anhui.fineract.accountrisk.service;

import com.anhui.fineract.accountrisk.domain.AccountRiskLevelCode;
import com.anhui.fineract.accountrisk.domain.AccountRiskReasonCode;
import com.anhui.fineract.accountrisk.domain.AccountRiskTransactionScenario;
import java.util.Arrays;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * 规则 ⑧：保护性限额止付状态与业务场景范围判定。
 *
 * <p>
 * 账户风险等级代码为 {@code 10 高危风险} 或风险标识原因代码为 {@code 97 受害人保护账户} 时，
 * 保护性限额止付覆盖手机银行转账、网上银行转账、POS 转账、智能柜员机转账、ATM 设备转账等非柜面业务，
 * 剔除还款、税费、社保、公共事业缴费等业务场景。
 * </p>
 */
@Component
public class ProtectiveLimitStopPolicy {

    public boolean isProtectiveStopState(String riskLevelCode, String riskReasonCode) {
        return AccountRiskLevelCode.HIGH_RISK_PROTECTION.getCode().equals(riskLevelCode)
                || AccountRiskReasonCode.VICTIM_PROTECTION.getCode().equals(riskReasonCode);
    }

    public boolean isSubjectToProtectiveStop(AccountRiskTransactionScenario scenario) {
        return scenario != null && scenario.isSubjectToProtectiveStop();
    }

    public List<String> protectedScenarioNames() {
        return Arrays.stream(AccountRiskTransactionScenario.values())
                .filter(AccountRiskTransactionScenario::isSubjectToProtectiveStop).map(Enum::name).toList();
    }
}
