package com.anhui.fineract.accountrisk.domain;

import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import lombok.Getter;

/**
 * 风险标识原因代码。
 */
@Getter
public enum AccountRiskReasonCode {

    CASE_ACCOUNT_SUSPECTED_OR_UNVERIFIED("01", "涉案账户以及涉案账户延伸排查的相关账户为可疑或无法核实"), //
    JUDICIALLY_INQUIRED_FROZEN_DEDUCTED("02", "账户被有权司法或行政机关依法查询、冻结、扣划"), //
    MONITORED_RISK_ACCOUNT_SUSPECTED("03", "经过银行相关风险监测系统排查出的风险账户，经核实认为可疑或者无法核实"), //
    ML_HIGH_RISK_ACCOUNT("04", "客户洗钱风险为高风险、账户曾被上报可疑交易报告，且经分析认为需要采取管控"), //
    SHARED_SUSPICIOUS_LIST("05", "公安机关、监管机构提供的可疑名单库信息共享的相关账户和线索"), //
    PUNISHMENT_PERIOD_EXPIRED("06", "已满5年惩戒期"), //
    BATCH_ACCOUNT_OPENING("07", "批量开立账户"), //
    SELF_SERVICE_ACCOUNT_OPENING("08", "智能柜员机、多媒体自助终端开立账户"), //
    DORMANT_OR_ABNORMAL_ACCOUNT("09", "不动户/久悬户、异常账户"), //
    OTHER_10("10", "其他"), //
    SIMPLIFIED_ACCOUNT_OPENING("21", "通过简易开户流程开立的新开账户"), //
    ML_MEDIUM_RISK_ACCOUNT("22", "客户洗钱风险评级结果为中风险，且经分析认为需要采取管控"), //
    MONITORED_RISK_ACCOUNT_CONFIRMED_SUSPECTED("23", "经银行风险监测系统及反洗钱系统排查出的风险账户，经核实确认可疑"), //
    ITM_BATCH_ACCOUNT_ACTIVATION("24", "智能柜员机批量开立账户激活、Ⅱ类户升级为Ⅰ类户账户"), //
    SELF_SERVICE_UPGRADE_TO_CLASS_I("25", "多媒体自助终端、网上银行Ⅱ类户升级为Ⅰ类户"), //
    OTHER_26("26", "其他"), //
    MONITORED_RISK_ACCOUNT_CONTROLLED("31", "经银行风险监测系统及反洗钱系统排查出的风险账户，经核实确认风险较小或风险可控"), //
    ML_LOW_RISK_ACCOUNT("32", "客户洗钱风险评级结果为较低，且经分析认为需要采取管控"), //
    EXISTING_ACCOUNT_NOT_MANUALLY_ASSESSED("33", "存量账户未人工评定"), //
    FRONT_END_UPGRADE_TO_CLASS_I("34", "综合前端系统、移动营销平台Ⅱ类户升级Ⅰ类户"), //
    OTHER_35("35", "其他"), //
    CUSTOMER_INFO_VALID_AND_CLEAR("41", "客户信息真实有效，开户意愿明确，开户目的合理，且不存在异常可疑和需要强化识别的情形"), //
    EXISTING_CUSTOMER_NEW_ACCOUNT("42", "存量客户再次开立新的账户，客户信息真实有效、历史交易正常、风险级别较低"), //
    OTHER_43("43", "其他"), //
    KEY_QUALITY_CUSTOMER_ACCOUNT("51", "银行的重点领域、区域、平台的名单制管理的专项客户开立的账户，且被银行认定的重点、优质客户"), //
    RURAL_BANK_LOW_RISK_ACCOUNT("52", "存量账户农商行认定为低风险账户"), //
    OTHER_53("53", "其他"), //
    // 本次新增码值：97 受害人保护账户
    VICTIM_PROTECTION("97", "受害人保护账户"), //
    WARNING_MODEL_SECOND_HIGH_RISK("98", "预警模型管控次高风险"), //
    WARNING_MODEL_HIGH_RISK("99", "预警模型管控高风险");

    private static final Set<String> REASONS_REQUIRING_DESCRIPTION = Set.of("10", "26", "35", "43", "53");

    private final String code;
    private final String label;

    AccountRiskReasonCode(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public static Optional<AccountRiskReasonCode> fromCode(String code) {
        if (code == null) {
            return Optional.empty();
        }
        String trimmed = code.trim();
        return Arrays.stream(values()).filter(reason -> reason.code.equals(trimmed)).findFirst();
    }

    /**
     * 标识原因为“其他”时，标识原因说明必输。
     */
    public boolean requiresDescription() {
        return REASONS_REQUIRING_DESCRIPTION.contains(this.code);
    }

    public boolean isVictimProtection() {
        return this == VICTIM_PROTECTION;
    }

    public boolean isWarningModelResult() {
        return this == WARNING_MODEL_SECOND_HIGH_RISK || this == WARNING_MODEL_HIGH_RISK;
    }
}
