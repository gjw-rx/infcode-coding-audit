package com.anhui.fineract.accountrisk.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceResponse;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountClass;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountView;
import com.anhui.fineract.accountrisk.domain.AccountRiskOwnership;
import com.anhui.fineract.accountrisk.exception.AccountRiskLevelException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class AccountRiskLevelMaintenanceServiceTest extends AbstractAccountRiskServiceTest {

    @Test
    void accountIsRequired() {
        AccountRiskLevelMaintenanceRequest request = request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END");
        request.setAccountNo("  ");
        assertThatThrownBy(() -> maintenanceService.maintain(request)).isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("账号必输");
    }

    @Test
    void accountNotFound() {
        account = null;
        assertThatThrownBy(() -> maintenanceService.maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("账户信息不存在：" + ACCOUNT_NO);
    }

    @Test
    void interbankAccountIsNotSupported() {
        account = new AccountRiskAccountView(ACCOUNT_NO, CURRENCY, SUB_NO, PRODUCT, true, true, AccountRiskOwnership.INTERBANK,
                AccountRiskAccountClass.INTERBANK_DEMAND, false, false, "LE1", "INST1");
        assertThatThrownBy(() -> maintenanceService.maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("同业活期不支持调整风险等级");
    }

    @Test
    void invalidDemandAccountClassIsRejected() {
        account = new AccountRiskAccountView(ACCOUNT_NO, CURRENCY, SUB_NO, PRODUCT, true, true, AccountRiskOwnership.PERSONAL,
                AccountRiskAccountClass.PERSONAL_CLASS_II, false, false, "LE1", "INST1");
        assertThatThrownBy(() -> maintenanceService.maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("账户必须为个人Ⅰ类户或单位活期账户");
    }

    @Test
    void corporateDemandAccountIsSupported() {
        account = corporateAccount();
        AccountRiskLevelMaintenanceResponse response = maintenanceService
                .maintain(request("04", "41", "0", null, "COMPREHENSIVE_FRONT_END"));
        assertThat(response.getRiskLevelCode()).isEqualTo("04");
        assertThat(response.getRiskLimitAmount()).isEqualByComparingTo("20000");
    }

    @Test
    void cardPassbookCombinedOnlyAllowsCardAndSupplementaryCardIsNotAllowed() {
        account = new AccountRiskAccountView(ACCOUNT_NO, CURRENCY, SUB_NO, PRODUCT, true, true, AccountRiskOwnership.PERSONAL,
                AccountRiskAccountClass.PERSONAL_CLASS_I, true, false, "LE1", "INST1");
        AccountRiskLevelMaintenanceRequest passbookRequest = request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END");
        passbookRequest.setInstrumentType("PASSBOOK");
        assertThatThrownBy(() -> maintenanceService.maintain(passbookRequest)).isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("交易账户为卡折一体户时，仅允许使用卡做此交易");
        assertThat(maintenanceService.maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END")).getRiskLevelCode())
                .isEqualTo("05");

        account = new AccountRiskAccountView(ACCOUNT_NO, CURRENCY, SUB_NO, PRODUCT, true, true, AccountRiskOwnership.PERSONAL,
                AccountRiskAccountClass.PERSONAL_CLASS_I, false, true, "LE1", "INST1");
        assertThatThrownBy(() -> maintenanceService.maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("交易账户为附属卡时，不允许做此交易");
    }

    @Test
    void atLeastOneRiskElementAndTemporaryFlagAreRequired() {
        assertThatThrownBy(() -> maintenanceService.maintain(request(null, null, "0", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("风险等级与标识原因二要素至少有一项修改");
        assertThatThrownBy(() -> maintenanceService.maintain(request("05", "41", null, null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("是否临时调整必须输入");
    }

    @Test
    void formalAdjustmentMustNotHaveTemporaryExpiryDate() {
        assertThatThrownBy(() -> maintenanceService
                .maintain(request("05", "41", "0", BUSINESS_DATE.plusDays(1), "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("临时调整到期日应为空");
    }

    @Test
    void formalAdjustmentUpdatesRiskLimitAndKeepsAccumulatedRiskAmount() {
        persistedProfile("04", "41", "04", "41", false, null, new BigDecimal("20000"), new BigDecimal("123.45"));
        AccountRiskLevelMaintenanceResponse response = maintenanceService
                .maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END"));
        assertThat(response.getRiskLevelCode()).isEqualTo("05");
        assertThat(response.getRiskReasonCode()).isEqualTo("41");
        assertThat(response.getBaseRiskLevelCode()).isEqualTo("05");
        assertThat(response.getRiskLimitAmount()).isEqualByComparingTo("50000");
        assertThat(response.getAccumulatedRiskAmount()).isEqualByComparingTo("123.45");
        assertThat(response.isProtectiveStopActive()).isFalse();
        assertThat(storedProfile.getBaseRiskLevelCode()).isEqualTo("05");
        assertThat(storedProfile.getCurrentRiskLevelCode()).isEqualTo("05");
        assertThat(histories).hasSize(1);
        assertThat(histories.get(0).getChangeType()).isEqualTo("MAINTENANCE");
        assertThat(histories.get(0).getBeforeRiskLevelCode()).isEqualTo("04");
        assertThat(histories.get(0).getAfterRiskLevelCode()).isEqualTo("05");
        assertThat(histories.get(0).getOperator()).isEqualTo("tester");
    }

    @Test
    void majorCategoryCodeWithSubLevelsIsRejected() {
        assertThatThrownBy(() -> maintenanceService.maintain(request("03", "41", "0", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("风险等级大类下如果存在小类，交易中上送的风险等级码值不能送大类码值，只能送小类码值");
    }

    @Test
    void temporaryAdjustmentValidationsForNormalChannel() {
        persistedProfile("05", "41", "05", "41", false, null, new BigDecimal("50000"), BigDecimal.ZERO);
        // b. 到期日必输
        assertThatThrownBy(() -> maintenanceService.maintain(request("04", "41", "1", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("临时调整到期日必须输入");
        // c. 到期日不能小于交易日期
        assertThatThrownBy(() -> maintenanceService
                .maintain(request("04", "41", "1", BUSINESS_DATE.minusDays(1), "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("临时调整到期日不能小于当前日期");
        // a. 只能逐级调整
        assertThatThrownBy(() -> maintenanceService
                .maintain(request("33", "41", "1", BUSINESS_DATE.plusDays(5), "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("临时调整只能逐级调整，不允许跨等级");        // 未到期不能再次临时调整
        persistedProfile("05", "41", "04", "41", true, BUSINESS_DATE.plusDays(5), new BigDecimal("20000"), BigDecimal.ZERO);
        assertThatThrownBy(() -> maintenanceService
                .maintain(request("05", "41", "1", BUSINESS_DATE.plusDays(6), "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("临时调整未到期不能再次进行临时调整，可进行正式调整");
        // 正式调整允许覆盖未到期的临时调整
        AccountRiskLevelMaintenanceResponse response = maintenanceService
                .maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END"));
        assertThat(response.isTemporaryAdjustment()).isFalse();
        assertThat(response.getRiskLevelCode()).isEqualTo("05");
    }

    @Test
    void enterpriseAntiFraudSkipsTemporaryAdjustmentValidations() {
        persistedProfile("05", "41", "04", "32", true, BUSINESS_DATE.plusDays(5), new BigDecimal("20000"), BigDecimal.ZERO);
        // 跨等级、存在未到期临时调整、到期日在过去均不做校验
        AccountRiskLevelMaintenanceRequest request = request("01", "41", "1", BUSINESS_DATE.plusDays(10),
                "ENTERPRISE_ANTI_FRAUD");
        AccountRiskLevelMaintenanceResponse response = maintenanceService.maintain(request);
        assertThat(response.getRiskLevelCode()).isEqualTo("01");
        assertThat(response.isTemporaryAdjustment()).isTrue();
        assertThat(response.getTemporaryExpiryDate()).isEqualTo(BUSINESS_DATE.plusDays(10));
        assertThat(response.getBaseRiskLevelCode()).isEqualTo("05");
    }

    @Test
    void highRiskProtectionRequiresPersonalAccountAndJudicialChannel() {
        account = corporateAccount();
        assertThatThrownBy(() -> maintenanceService
                .maintain(request("10", "97", "1", BUSINESS_DATE.plusDays(10), "JUDICIAL_CONTROL")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("仅支持调整对私账户，对公账户不做该风险等级调整");

        account = personalAccount();
        assertThatThrownBy(
                () -> maintenanceService.maintain(request("10", "97", "1", BUSINESS_DATE.plusDays(10), "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("仅支持司法查控系统进行高危风险等级调出和调入");

        assertThatThrownBy(() -> maintenanceService
                .maintain(request("10", "99", "1", BUSINESS_DATE.plusDays(10), "JUDICIAL_CONTROL")))
                .isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("账户风险等级代码为10：高危风险时，可列举标识原因为97：受害人保护账户");

        account = corporateAccount();
        assertThatThrownBy(
                () -> maintenanceService.maintain(request("05", "97", "0", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("仅支持调整对私账户，对公账户不做该风险等级调整");
    }

    @Test
    void judicialHighRiskAdjustmentForcesReason97AndActivatesProtectiveStop() {
        account = personalAccount();
        AccountRiskLevelMaintenanceResponse response = maintenanceService
                .maintain(request("10", null, "1", BUSINESS_DATE.plusDays(30), "JUDICIAL_CONTROL"));
        assertThat(response.getRiskLevelCode()).isEqualTo("10");
        assertThat(response.getRiskReasonCode()).isEqualTo("97");
        assertThat(response.isTemporaryAdjustment()).isTrue();
        assertThat(response.isProtectiveStopActive()).isTrue();
        assertThat(response.getRiskLimitAmount()).isEqualByComparingTo("0");
        assertThat(response.getProtectiveStopScenarios()).contains("MOBILE_BANKING_TRANSFER", "ONLINE_BANKING_TRANSFER",
                "POS_TRANSFER", "ITM_TRANSFER", "ATM_TRANSFER", "OTHER_NON_COUNTER");
        assertThat(response.getProtectiveStopScenarios()).doesNotContain("LOAN_REPAYMENT", "TAX_PAYMENT",
                "SOCIAL_SECURITY_PAYMENT", "UTILITY_PAYMENT", "COUNTER_BUSINESS");
    }

    @Test
    void judicialRevocationWithYesterdayExpiryRestoresOriginalLevelAndLimit() {
        maintenanceService.maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END"));
        AccountRiskLevelMaintenanceResponse highRisk = maintenanceService
                .maintain(request("10", "97", "1", BUSINESS_DATE.plusDays(30), "JUDICIAL_CONTROL"));
        assertThat(highRisk.getBaseRiskLevelCode()).isEqualTo("05");
        assertThat(highRisk.isProtectiveStopActive()).isTrue();

        // 撤销场景：到期日使用当前日期的前一日
        AccountRiskLevelMaintenanceResponse revoked = maintenanceService
                .maintain(request("10", "97", "1", BUSINESS_DATE.minusDays(1), "JUDICIAL_CONTROL"));
        assertThat(revoked.getRiskLevelCode()).isEqualTo("05");
        assertThat(revoked.getRiskReasonCode()).isEqualTo("41");
        assertThat(revoked.isTemporaryAdjustment()).isFalse();
        assertThat(revoked.getTemporaryExpiryDate()).isNull();
        assertThat(revoked.getRiskLimitAmount()).isEqualByComparingTo("50000");
        assertThat(revoked.isProtectiveStopActive()).isFalse();
    }

    @Test
    void judicialExtensionAdjustsDirectlyWithoutCheckingCurrentExpiry() {
        maintenanceService.maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END"));
        maintenanceService.maintain(request("10", "97", "1", BUSINESS_DATE.plusDays(10), "JUDICIAL_CONTROL"));
        AccountRiskLevelMaintenanceResponse extended = maintenanceService
                .maintain(request("10", "97", "1", BUSINESS_DATE.plusDays(20), "JUDICIAL_CONTROL"));
        assertThat(extended.getRiskLevelCode()).isEqualTo("10");
        assertThat(extended.isTemporaryAdjustment()).isTrue();
        assertThat(extended.getTemporaryExpiryDate()).isEqualTo(BUSINESS_DATE.plusDays(20));
        assertThat(extended.getBaseRiskLevelCode()).isEqualTo("05");
        assertThat(extended.isProtectiveStopActive()).isTrue();
    }

    @Test
    void expiredTemporaryAdjustmentRestoresOriginalLevelAndLimitOnRetrieve() {
        maintenanceService.maintain(request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END"));
        AccountRiskLevelMaintenanceResponse temporary = maintenanceService
                .maintain(request("04", "41", "1", BUSINESS_DATE.plusDays(3), "COMPREHENSIVE_FRONT_END"));
        assertThat(temporary.getRiskLevelCode()).isEqualTo("04");
        assertThat(temporary.getRiskLimitAmount()).isEqualByComparingTo("20000");

        businessDate = BUSINESS_DATE.plusDays(4);
        AccountRiskLevelMaintenanceResponse restored = maintenanceService.retrieve(ACCOUNT_NO, CURRENCY, SUB_NO, PRODUCT);
        assertThat(restored.getRiskLevelCode()).isEqualTo("05");
        assertThat(restored.getRiskReasonCode()).isEqualTo("41");
        assertThat(restored.isTemporaryAdjustment()).isFalse();
        assertThat(restored.getRiskLimitAmount()).isEqualByComparingTo("50000");
        assertThat(histories).last().extracting("changeType").isEqualTo("EXPIRY_RESTORE");
    }

    @Test
    void restrictedResultPairOnlyAllowedForSpecifiedChannels() {
        assertThatThrownBy(() -> maintenanceService.maintain(request("01", "99", "0", null, "OTHER")))
                .isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("账户" + ACCOUNT_NO + "不允许通过此渠道调整风险等级");
        assertThat(maintenanceService.maintain(request("01", "99", "0", null, "COMPREHENSIVE_FRONT_END")).getRiskLevelCode())
                .isEqualTo("01");

        assertThatThrownBy(() -> maintenanceService.maintain(request("20", "98", "0", null, "MOBILE_BANKING")))
                .isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("账户" + ACCOUNT_NO + "不允许通过此渠道调整风险等级");
        assertThat(maintenanceService.maintain(request("20", "98", "0", null, "RISK_WARNING")).getRiskLevelCode()).isEqualTo("20");
    }

    @Test
    void ownershipScopeCannotCrossLegalEntityOrInstitution() {
        AccountRiskLevelMaintenanceRequest personalCross = request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END");
        personalCross.setOperatorLegalEntityId("LE2");
        assertThatThrownBy(() -> maintenanceService.maintain(personalCross)).isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("交易账户为对私账户时，不允许跨法人进行操作");

        account = corporateAccount();
        AccountRiskLevelMaintenanceRequest corporateCross = request("05", "41", "0", null, "COMPREHENSIVE_FRONT_END");
        corporateCross.setOperatorInstitutionId("INST2");
        assertThatThrownBy(() -> maintenanceService.maintain(corporateCross)).isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("交易账户为对公账户时，不允许跨机构进行操作");
    }

    @Test
    void otherReasonRequiresDescription() {
        AccountRiskLevelMaintenanceRequest noDescription = request("05", "10", "0", null, "COMPREHENSIVE_FRONT_END");
        assertThatThrownBy(() -> maintenanceService.maintain(noDescription)).isInstanceOf(AccountRiskLevelException.class)
                .hasMessage("标识原因说明，标识原因为其他时必输");
        AccountRiskLevelMaintenanceRequest withDescription = request("05", "10", "0", null, "COMPREHENSIVE_FRONT_END");
        withDescription.setReasonDescription("其他原因说明");
        assertThat(maintenanceService.maintain(withDescription).getReasonDescription()).isEqualTo("其他原因说明");
    }

    @Test
    void retrieveWithoutProfileReturnsEmptyRiskState() {
        AccountRiskLevelMaintenanceResponse response = maintenanceService.retrieve(ACCOUNT_NO, CURRENCY, SUB_NO, PRODUCT);
        assertThat(response.getAccountNo()).isEqualTo(ACCOUNT_NO);
        assertThat(response.getRiskLevelCode()).isNull();
        assertThat(response.isProtectiveStopActive()).isFalse();
        assertThat(response.getRiskLimitAmount()).isEqualByComparingTo("0");
        assertThat(response.getAccumulatedRiskAmount()).isEqualByComparingTo("0");
    }

    @Test
    void victimProtectionReasonForCorporateIsRejected() {
        account = corporateAccount();
        assertThatThrownBy(() -> maintenanceService.maintain(request("05", "97", "0", null, "COMPREHENSIVE_FRONT_END")))
                .isInstanceOf(AccountRiskLevelException.class).hasMessage("仅支持调整对私账户，对公账户不做该风险等级调整");
    }
}
