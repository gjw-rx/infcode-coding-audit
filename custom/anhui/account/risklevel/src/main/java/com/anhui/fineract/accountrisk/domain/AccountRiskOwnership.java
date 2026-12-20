package com.anhui.fineract.accountrisk.domain;

import lombok.Getter;

/**
 * 账户属性（对私 / 对公 / 同业）。
 */
@Getter
public enum AccountRiskOwnership {
    PERSONAL("对私账户"), CORPORATE("对公账户"), INTERBANK("同业账户");

    private final String label;

    AccountRiskOwnership(String label) {
        this.label = label;
    }

    public static AccountRiskOwnership fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return AccountRiskOwnership.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
