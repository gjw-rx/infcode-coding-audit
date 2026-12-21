package com.anhui.fineract.accountrisk.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AccountRiskDomainTest {

    @Test
    void newCodeValuesArePresent() {
        AccountRiskLevelCode highRiskLevel = AccountRiskLevelCode.fromCode("10").orElseThrow();
        assertThat(highRiskLevel.getLabel()).isEqualTo("高危风险");
        assertThat(highRiskLevel.isHighRiskProtection()).isTrue();

        AccountRiskReasonCode victimReason = AccountRiskReasonCode.fromCode("97").orElseThrow();
        assertThat(victimReason.getLabel()).isEqualTo("受害人保护账户");
        assertThat(victimReason.isVictimProtection()).isTrue();
        assertThat(victimReason.requiresDescription()).isFalse();
    }

    @Test
    void majorCategoriesWithSubLevelsAreMarked() {
        assertThat(AccountRiskLevelCode.fromCode("02").orElseThrow().isMajorCategoryWithSubLevels()).isTrue();
        assertThat(AccountRiskLevelCode.fromCode("03").orElseThrow().isMajorCategoryWithSubLevels()).isTrue();
        assertThat(AccountRiskLevelCode.fromCode("05").orElseThrow().isMajorCategoryWithSubLevels()).isFalse();
        assertThat(AccountRiskLevelCode.fromCode("10").orElseThrow().isMajorCategoryWithSubLevels()).isFalse();
    }

    @Test
    void stepwiseAdjustmentRequiresAdjacentLevels() {
        AccountRiskLevelCode low = AccountRiskLevelCode.fromCode("05").orElseThrow();
        AccountRiskLevelCode lower = AccountRiskLevelCode.fromCode("04").orElseThrow();
        AccountRiskLevelCode mediumFour = AccountRiskLevelCode.fromCode("33").orElseThrow();
        assertThat(low.isAdjacentTo(lower)).isTrue();
        assertThat(lower.isAdjacentTo(mediumFour)).isTrue();
        assertThat(low.isAdjacentTo(mediumFour)).isFalse();
        assertThat(AccountRiskLevelCode.fromCode("01").orElseThrow().isAdjacentTo(
                AccountRiskLevelCode.fromCode("10").orElseThrow())).isTrue();
    }

    @Test
    void riskCodesIgnoreOuterWhitespaceButKeepLeadingZeros() {
        assertThat(AccountRiskLevelCode.fromCode(" 05 ")).contains(AccountRiskLevelCode.LOW);
        assertThat(AccountRiskLevelCode.fromCode("5")).isEmpty();
        assertThat(AccountRiskReasonCode.fromCode(" 97 ")).contains(AccountRiskReasonCode.VICTIM_PROTECTION);
        assertThat(AccountRiskReasonCode.fromCode("097")).isEmpty();
    }

    @Test
    void adjacentLevelsCrossCategoryBoundariesInBothDirections() {
        AccountRiskLevelCode medium = AccountRiskLevelCode.MEDIUM_ONE;
        AccountRiskLevelCode next = AccountRiskLevelCode.SECOND_HIGH_THREE;
        assertThat(medium.isAdjacentTo(next)).isTrue();
        assertThat(next.isAdjacentTo(medium)).isTrue();
        assertThat(medium.isAdjacentTo(medium)).isFalse();
        assertThat(medium.isAdjacentTo(null)).isFalse();
    }

    @Test
    void protectiveStopScenariosFollowRuleEight() {
        assertThat(AccountRiskTransactionScenario.MOBILE_BANKING_TRANSFER.isSubjectToProtectiveStop()).isTrue();
        assertThat(AccountRiskTransactionScenario.ONLINE_BANKING_TRANSFER.isSubjectToProtectiveStop()).isTrue();
        assertThat(AccountRiskTransactionScenario.POS_TRANSFER.isSubjectToProtectiveStop()).isTrue();
        assertThat(AccountRiskTransactionScenario.ITM_TRANSFER.isSubjectToProtectiveStop()).isTrue();
        assertThat(AccountRiskTransactionScenario.ATM_TRANSFER.isSubjectToProtectiveStop()).isTrue();
        assertThat(AccountRiskTransactionScenario.OTHER_NON_COUNTER.isSubjectToProtectiveStop()).isTrue();

        assertThat(AccountRiskTransactionScenario.LOAN_REPAYMENT.isSubjectToProtectiveStop()).isFalse();
        assertThat(AccountRiskTransactionScenario.TAX_PAYMENT.isSubjectToProtectiveStop()).isFalse();
        assertThat(AccountRiskTransactionScenario.SOCIAL_SECURITY_PAYMENT.isSubjectToProtectiveStop()).isFalse();
        assertThat(AccountRiskTransactionScenario.UTILITY_PAYMENT.isSubjectToProtectiveStop()).isFalse();
        assertThat(AccountRiskTransactionScenario.COUNTER_BUSINESS.isSubjectToProtectiveStop()).isFalse();
    }

    @Test
    void otherReasonCodesRequireDescription() {
        for (String code : new String[] { "10", "26", "35", "43", "53" }) {
            assertThat(AccountRiskReasonCode.fromCode(code).orElseThrow().requiresDescription()).as(code).isTrue();
        }
        assertThat(AccountRiskReasonCode.fromCode("01").orElseThrow().requiresDescription()).isFalse();
    }

    @Test
    void channelsAreResolvedFromNameLabelAndAliases() {
        assertThat(AccountRiskChannel.resolve("JUDICIAL_CONTROL")).isEqualTo(AccountRiskChannel.JUDICIAL_CONTROL);
        assertThat(AccountRiskChannel.resolve("司法查控系统")).isEqualTo(AccountRiskChannel.JUDICIAL_CONTROL);
        assertThat(AccountRiskChannel.resolve("企业级反欺诈系统")).isEqualTo(AccountRiskChannel.ENTERPRISE_ANTI_FRAUD);
        assertThat(AccountRiskChannel.resolve("未知渠道")).isEqualTo(AccountRiskChannel.OTHER);
        assertThat(AccountRiskChannel.resolve(null)).isEqualTo(AccountRiskChannel.OTHER);
    }

    @Test
    void channelNumericAliasesResolveAndAllowWarningModelRestriction() {
        AccountRiskChannel frontEnd = AccountRiskChannel.resolve(" 20280 ");
        assertThat(frontEnd).isEqualTo(AccountRiskChannel.COMPREHENSIVE_FRONT_END);
        assertThat(frontEnd.isAllowedForWarningModelRestriction()).isTrue();

        AccountRiskChannel mobileMarketing = AccountRiskChannel.resolve("031");
        assertThat(mobileMarketing).isEqualTo(AccountRiskChannel.MOBILE_MARKETING);
        assertThat(mobileMarketing.isAllowedForWarningModelRestriction()).isTrue();
    }

    @Test
    void invalidChannelCodesCannotMaintainWarningModelResults() {
        for (String code : new String[] { "31", "2028", " ", null }) {
            AccountRiskChannel channel = AccountRiskChannel.resolve(code);
            assertThat(channel).as("channel for <%s>", code).isEqualTo(AccountRiskChannel.OTHER);
            assertThat(channel.isAllowedForWarningModelRestriction()).isFalse();
        }
    }

    @Test
    void transactionScenarioFromValueResolvesNameLabelAndAliases() {
        assertThat(AccountRiskTransactionScenario.fromValue("  mobile_Banking_Transfer  "))
                .contains(AccountRiskTransactionScenario.MOBILE_BANKING_TRANSFER);
        assertThat(AccountRiskTransactionScenario.fromValue(" 手机银行转账 "))
                .contains(AccountRiskTransactionScenario.MOBILE_BANKING_TRANSFER);
        assertThat(AccountRiskTransactionScenario.fromValue("ATM")).contains(AccountRiskTransactionScenario.ATM_TRANSFER);
        assertThat(AccountRiskTransactionScenario.fromValue("PUBLIC_UTILITY"))
                .contains(AccountRiskTransactionScenario.UTILITY_PAYMENT);
    }

    @Test
    void transactionScenarioFromValueReturnsEmptyForBlankAndUnknown() {
        assertThat(AccountRiskTransactionScenario.fromValue(null)).isEmpty();
        assertThat(AccountRiskTransactionScenario.fromValue("   ")).isEmpty();
        assertThat(AccountRiskTransactionScenario.fromValue("UNKNOWN_SCENARIO")).isEmpty();
    }
}
