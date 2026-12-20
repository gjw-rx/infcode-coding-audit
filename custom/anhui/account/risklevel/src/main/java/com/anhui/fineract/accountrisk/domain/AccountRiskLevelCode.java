package com.anhui.fineract.accountrisk.domain;

import java.util.Arrays;
import java.util.Optional;
import lombok.Getter;

/**
 * 账户风险等级代码。
 *
 * <p>
 * 取值与《账户风险等级维护》输入输出保持一致。{@code 02 次高风险}、{@code 03 中风险} 为存在小类的大类码值，
 * 交易中不允许直接上送大类码值（规则 ⑥）。
 * </p>
 */
@Getter
public enum AccountRiskLevelCode {

    HIGH("01", "高风险", 9, false), //
    SECOND_HIGH("02", "次高风险", 8, true), //
    MEDIUM("03", "中风险", 5, true), //
    LOWER("04", "较低风险", 1, false), //
    LOW("05", "低风险", 0, false), //
    // 本次新增码值：10 高危风险
    HIGH_RISK_PROTECTION("10", "高危风险", 10, false), //
    SECOND_HIGH_ONE("20", "次高一风险", 8, false), //
    SECOND_HIGH_TWO("21", "次高二风险", 7, false), //
    SECOND_HIGH_THREE("22", "次高三风险", 6, false), //
    MEDIUM_ONE("30", "中一风险", 5, false), //
    MEDIUM_TWO("31", "中二风险", 4, false), //
    MEDIUM_THREE("32", "中三风险", 3, false), //
    MEDIUM_FOUR("33", "中四风险", 2, false);

    private final String code;
    private final String label;
    /** 风险等级由低到高的顺序值，用于临时调整“只能逐级调整，不允许跨等级”的判断。 */
    private final int severityRank;
    /** 风险等级大类下是否存在小类。 */
    private final boolean majorCategoryWithSubLevels;

    AccountRiskLevelCode(String code, String label, int severityRank, boolean majorCategoryWithSubLevels) {
        this.code = code;
        this.label = label;
        this.severityRank = severityRank;
        this.majorCategoryWithSubLevels = majorCategoryWithSubLevels;
    }

    public static Optional<AccountRiskLevelCode> fromCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        String trimmed = code.trim();
        return Arrays.stream(values()).filter(level -> level.code.equals(trimmed)).findFirst();
    }

    public boolean isHighRiskProtection() {
        return this == HIGH_RISK_PROTECTION;
    }

    public boolean isHighRisk() {
        return this == HIGH;
    }

    /**
     * 次高风险（含小类）是否属于“中高风险”档位，用于规则 ⑦ 的渠道限制判断。
     */
    public boolean isSecondaryHighRiskFamily() {
        return this == SECOND_HIGH || this == SECOND_HIGH_ONE || this == SECOND_HIGH_TWO || this == SECOND_HIGH_THREE;
    }

    /**
     * 判断临时调整是否相邻等级（只允许逐级调整，不允许跨等级）。
     */
    public boolean isAdjacentTo(AccountRiskLevelCode other) {
        return other != null && Math.abs(this.severityRank - other.severityRank) == 1;
    }
}
