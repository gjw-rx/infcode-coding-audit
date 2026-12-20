package com.anhui.fineract.accountrisk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.anhui.fineract.accountrisk.data.AccountRiskTransactionCheckRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskTransactionCheckResponse;
import com.anhui.fineract.accountrisk.exception.AccountRiskLevelException;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class AccountRiskTransactionCheckServiceTest extends AbstractAccountRiskServiceTest {

    private AccountRiskTransactionCheckRequest checkRequest(String scenario, String amount) {
        return AccountRiskTransactionCheckRequest.builder().accountNo(ACCOUNT_NO).currencyCode(CURRENCY).accountSubNo(SUB_NO)
                .productTypeCode(PRODUCT).scenario(scenario).transactionAmount(amount == null ? null : new BigDecimal(amount))
                .build();
    }

    @Test
    void nonProtectiveAccountIsAllowed() {
        persistedProfile("04", "41", "04", "41", false, null, new BigDecimal("20000"), new BigDecimal("1000"));
        AccountRiskTransactionCheckResponse response = transactionCheckService.check(checkRequest("MOBILE_BANKING_TRANSFER", "5000"));
        assertThat(response.isAllowed()).isTrue();
        assertThat(response.isBlocked()).isFalse();
        assertThat(response.isProtectedScenario()).isFalse();
        assertThat(response.getResultCode()).isEqualTo("NOT_PROTECTIVE_STOP");
        assertThat(response.getRiskLevelCode()).isEqualTo("04");
    }

    @Test
    void highRiskProtectionStopsAllNonCounterScenariosWhenLimitIsZero() {
        persistedProfile("05", "41", "10", "97", true, BUSINESS_DATE.plusDays(30), BigDecimal.ZERO, BigDecimal.ZERO);
        List<String> scenarios = List.of("MOBILE_BANKING_TRANSFER", "ONLINE_BANKING_TRANSFER", "POS_TRANSFER", "ITM_TRANSFER",
                "ATM_TRANSFER", "OTHER_NON_COUNTER", "手机银行转账");
        for (String scenario : scenarios) {
            AccountRiskTransactionCheckResponse response = transactionCheckService.check(checkRequest(scenario, "100"));
            assertThat(response.isBlocked()).as(scenario).isTrue();
            assertThat(response.isAllowed()).as(scenario).isFalse();
            assertThat(response.isProtectedScenario()).as(scenario).isTrue();
            assertThat(response.getResultCode()).as(scenario).isEqualTo("PROTECTIVE_LIMIT_EXHAUSTED");
        }
    }

    @Test
    void repaymentTaxSocialSecurityUtilityAndCounterScenariosAreExcluded() {
        persistedProfile("05", "41", "10", "97", true, BUSINESS_DATE.plusDays(30), BigDecimal.ZERO, BigDecimal.ZERO);
        List<String> excluded = List.of("LOAN_REPAYMENT", "TAX_PAYMENT", "SOCIAL_SECURITY_PAYMENT", "UTILITY_PAYMENT",
                "COUNTER_BUSINESS", "还款", "税费", "社保", "公共事业缴费");
        for (String scenario : excluded) {
            AccountRiskTransactionCheckResponse response = transactionCheckService.check(checkRequest(scenario, "100"));
            assertThat(response.isAllowed()).as(scenario).isTrue();
            assertThat(response.isBlocked()).as(scenario).isFalse();
            assertThat(response.isProtectedScenario()).as(scenario).isFalse();
            assertThat(response.getResultCode()).as(scenario).isEqualTo("SCENARIO_EXCLUDED");
        }
    }

    @Test
    void victimProtectionReasonTriggersProtectiveStopEvenWhenLevelIsNotHighRisk() {
        persistedProfile("05", "97", "05", "97", false, null, new BigDecimal("50000"), BigDecimal.ZERO);
        AccountRiskTransactionCheckResponse response = transactionCheckService.check(checkRequest("MOBILE_BANKING_TRANSFER", "1000"));
        assertThat(response.isProtectiveStopActive()).isTrue();
        assertThat(response.isProtectedScenario()).isTrue();
        assertThat(response.isAllowed()).isTrue();
        assertThat(response.getResultCode()).isEqualTo("WITHIN_PROTECTIVE_LIMIT");
    }

    @Test
    void protectiveLimitIsEnforcedOnTransactionAmount() {
        persistedProfile("05", "41", "10", "97", true, BUSINESS_DATE.plusDays(30), new BigDecimal("1000"),
                new BigDecimal("200"));
        AccountRiskTransactionCheckResponse within = transactionCheckService
                .check(checkRequest("MOBILE_BANKING_TRANSFER", "500"));
        assertThat(within.isAllowed()).isTrue();
        assertThat(within.getResultCode()).isEqualTo("WITHIN_PROTECTIVE_LIMIT");
        assertThat(within.getRemainingRiskLimitAmount()).isEqualByComparingTo("800");

        AccountRiskTransactionCheckResponse exceeded = transactionCheckService
                .check(checkRequest("MOBILE_BANKING_TRANSFER", "900"));
        assertThat(exceeded.isBlocked()).isTrue();
        assertThat(exceeded.getResultCode()).isEqualTo("PROTECTIVE_LIMIT_EXCEEDED");

        AccountRiskTransactionCheckResponse noAmount = transactionCheckService
                .check(checkRequest("MOBILE_BANKING_TRANSFER", null));
        assertThat(noAmount.isAllowed()).isTrue();
        assertThat(noAmount.getResultCode()).isEqualTo("WITHIN_PROTECTIVE_LIMIT");
    }

    @Test
    void invalidScenarioIsRejected() {
        assertThatThrownBy(() -> transactionCheckService.check(checkRequest("UNKNOWN_SCENARIO", "100")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("业务场景不合法：UNKNOWN_SCENARIO");
    }

    @Test
    void expiredTemporaryHighRiskRestoresAndAllowsTransaction() {
        persistedProfile("05", "41", "10", "97", true, BUSINESS_DATE.minusDays(1), BigDecimal.ZERO, BigDecimal.ZERO);
        AccountRiskTransactionCheckResponse response = transactionCheckService.check(checkRequest("MOBILE_BANKING_TRANSFER", "100"));
        assertThat(response.isProtectiveStopActive()).isFalse();
        assertThat(response.isAllowed()).isTrue();
        assertThat(response.getResultCode()).isEqualTo("NOT_PROTECTIVE_STOP");
        assertThat(response.getRiskLevelCode()).isEqualTo("05");
        assertThat(histories).hasSize(1);
        assertThat(histories.get(0).getChangeType()).isEqualTo("EXPIRY_RESTORE");
    }
}
