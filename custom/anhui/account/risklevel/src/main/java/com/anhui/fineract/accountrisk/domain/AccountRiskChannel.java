package com.anhui.fineract.accountrisk.domain;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import lombok.Getter;

/**
 * 风险等级维护的发起方渠道。
 */
@Getter
public enum AccountRiskChannel {

    COMPREHENSIVE_FRONT_END("综合前端系统", true, List.of("综合前端", "COMPREHENSIVE_FRONT_END", "20280")),
    MOBILE_MARKETING("移动营销平台", true, List.of("移动营销", "MOBILE_MARKETING", "031")),
    RISK_WARNING("风险预警监测系统", true, List.of("风险预警系统", "风险预警", "RISK_WARNING")),
    ENTERPRISE_ANTI_FRAUD("企业级反欺诈系统", true, List.of("反欺诈系统", "企业级反欺诈", "ENTERPRISE_ANTI_FRAUD")),
    JUDICIAL_CONTROL("司法部门联网查控系统", false,
            List.of("司法查控系统", "司法部门联网查控系统", "司法查控", "JUDICIAL_CONTROL")),
    MOBILE_BANKING("手机银行", false, List.of("MOBILE_BANKING")),
    ONLINE_BANKING("网上银行", false, List.of("ONLINE_BANKING")),
    OTHER("其他渠道", false, List.of("OTHER"));

    private final String label;
    /** 规则 ⑦ 中允许维护“风险等级高风险+原因99 / 中高风险+原因98”的渠道。 */
    private final boolean allowedForWarningModelRestriction;
    private final List<String> aliases;

    AccountRiskChannel(String label, boolean allowedForWarningModelRestriction, List<String> aliases) {
        this.label = label;
        this.allowedForWarningModelRestriction = allowedForWarningModelRestriction;
        this.aliases = aliases;
    }

    public static AccountRiskChannel resolve(String value) {
        if (value == null || value.isBlank()) {
            return OTHER;
        }
        String trimmed = value.trim();
        Optional<AccountRiskChannel> byName = Arrays.stream(values())
                .filter(channel -> channel.name().equalsIgnoreCase(trimmed)).findFirst();
        if (byName.isPresent()) {
            return byName.get();
        }
        return Arrays.stream(values()).filter(channel -> channel.label.equals(trimmed) || channel.aliases.contains(trimmed))
                .findFirst().orElse(OTHER);
    }

    public boolean isEnterpriseAntiFraud() {
        return this == ENTERPRISE_ANTI_FRAUD;
    }

    public boolean isJudicialControl() {
        return this == JUDICIAL_CONTROL;
    }
}
