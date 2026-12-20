package com.anhui.fineract.accountrisk.domain;

import lombok.Getter;

/**
 * 交易使用的卡折类型。卡折一体户仅允许使用卡办理交易。
 */
@Getter
public enum AccountRiskInstrumentType {
    CARD("卡"), PASSBOOK("存折");

    private final String label;

    AccountRiskInstrumentType(String label) {
        this.label = label;
    }

    public static AccountRiskInstrumentType fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if ("CARD".equalsIgnoreCase(trimmed) || "卡".equals(trimmed)) {
            return CARD;
        }
        if ("PASSBOOK".equalsIgnoreCase(trimmed) || "存折".equals(trimmed)) {
            return PASSBOOK;
        }
        return null;
    }
}
