package com.anhui.fineract.accountrisk.domain;

import lombok.Getter;

/**
 * 账户类别。仅个人Ⅰ类户或单位活期账户支持风险等级调整，同业活期不支持。
 */
@Getter
public enum AccountRiskAccountClass {
    PERSONAL_CLASS_I("个人Ⅰ类户"), PERSONAL_CLASS_II("个人Ⅱ类户"), PERSONAL_CLASS_III("个人Ⅲ类户"),
    CORPORATE_DEMAND("单位活期账户"), CORPORATE_TIME("单位定期账户"), INTERBANK_DEMAND("同业活期账户"), OTHER("其他账户");

    private final String label;

    AccountRiskAccountClass(String label) {
        this.label = label;
    }

    public static AccountRiskAccountClass fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return AccountRiskAccountClass.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    public boolean isPersonalClassI() {
        return this == PERSONAL_CLASS_I;
    }

    public boolean isCorporateDemand() {
        return this == CORPORATE_DEMAND;
    }
}
