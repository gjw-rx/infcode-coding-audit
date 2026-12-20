package com.anhui.fineract.accountrisk.domain;

/**
 * 活期子账户信息（风险等级维护所需的账户事实）。
 */
public record AccountRiskAccountView(String accountNo, String currencyCode, String accountSubNo, String productTypeCode,
        boolean active, boolean demandDeposit, AccountRiskOwnership ownership, AccountRiskAccountClass accountClass,
        boolean cardPassbookCombined, boolean supplementaryCard, String legalEntityId, String institutionId) {
}
