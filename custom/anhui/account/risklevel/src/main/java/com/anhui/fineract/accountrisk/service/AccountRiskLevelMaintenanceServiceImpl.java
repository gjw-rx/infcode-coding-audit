package com.anhui.fineract.accountrisk.service;

import static com.anhui.fineract.accountrisk.service.AccountRiskProfileResolver.trimToEmpty;
import static com.anhui.fineract.accountrisk.service.AccountRiskProfileResolver.trimToNull;

import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceResponse;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountClass;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountView;
import com.anhui.fineract.accountrisk.domain.AccountRiskChannel;
import com.anhui.fineract.accountrisk.domain.AccountRiskInstrumentType;
import com.anhui.fineract.accountrisk.domain.AccountRiskLevelCode;
import com.anhui.fineract.accountrisk.domain.AccountRiskOwnership;
import com.anhui.fineract.accountrisk.domain.AccountRiskProfileRecord;
import com.anhui.fineract.accountrisk.domain.AccountRiskReasonCode;
import com.anhui.fineract.accountrisk.exception.AccountRiskLevelException;
import com.anhui.fineract.accountrisk.repository.AccountRiskHistoryRepository;
import com.anhui.fineract.accountrisk.repository.AccountRiskProfileRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@SuppressWarnings("java:S3776")
public class AccountRiskLevelMaintenanceServiceImpl implements AccountRiskLevelMaintenanceService {

    private final AccountRiskProfileResolver resolver;
    private final AccountRiskProfileRepository profileRepository;
    private final AccountRiskHistoryRepository historyRepository;
    private final RiskLevelLimitProvider limitProvider;
    private final ProtectiveLimitStopPolicy protectiveStopPolicy;
    private final BusinessDateProvider businessDateProvider;
    private final RiskOperatorProvider operatorProvider;

    @Override
    @Transactional
    public AccountRiskLevelMaintenanceResponse maintain(AccountRiskLevelMaintenanceRequest request) {
        if (request == null) {
            throw error("error.msg.account.risk.level.request.required", "请求不能为空");
        }
        String accountNo = trimToNull(request.getAccountNo());
        if (accountNo == null) {
            throw error("error.msg.account.risk.level.account.required", "账号必输");
        }

        AccountRiskLevelCode requestedLevel = parseRiskLevel(trimToNull(request.getRiskLevelCode()));
        AccountRiskReasonCode requestedReason = parseRiskReason(trimToNull(request.getRiskReasonCode()));
        AccountRiskChannel channel = AccountRiskChannel.resolve(request.getChannel());

        // （2）客户、账户信息校验
        AccountRiskAccountView account = resolver.resolveUniqueAccount(accountNo, request.getCurrencyCode(),
                request.getAccountSubNo(), request.getProductTypeCode());
        validateAccount(account, request);
        validateHighRiskRequest(requestedLevel, requestedReason, account, channel);

        // （4）交易信息检查 ① 二要素至少维护其中一项
        if (requestedLevel == null && requestedReason == null) {
            throw error("error.msg.account.risk.level.elements.required", "风险等级与标识原因二要素至少有一项修改");
        }
        // ② 是否临时调整标志必输
        boolean temporary = parseTemporaryFlag(request.getTemporaryAdjustment());
        // ⑥ 风险等级大类下存在小类时，不能上送大类码值
        if (requestedLevel != null && requestedLevel.isMajorCategoryWithSubLevels()) {
            throw error("error.msg.account.risk.level.major.category.not.allowed",
                    "风险等级大类下如果存在小类，交易中上送的风险等级码值不能送大类码值，只能送小类码值");
        }
        // ⑤ 对私不允许跨法人、对公不允许跨机构
        validateOwnershipScope(account, request);

        LocalDate businessDate = businessDateProvider.today();
        AccountRiskProfileRecord profile = resolver.loadOrNormalize(account, businessDate);
        AccountRiskEffectiveState beforeState = resolver.effectiveState(profile, businessDate);

        // 规则 ⑤：当前或目标为 10 高危风险时，仅支持司法查控系统调出和调入
        boolean touchesHighRiskProtection = AccountRiskLevelCode.HIGH_RISK_PROTECTION.getCode().equals(beforeState.riskLevelCode())
                || (requestedLevel != null && requestedLevel.isHighRiskProtection());
        if (touchesHighRiskProtection && !channel.isJudicialControl()) {
            throw error("error.msg.account.risk.level.high.risk.judicial.only", "仅支持司法查控系统进行高危风险等级调出和调入");
        }

        String newLevelCode = requestedLevel != null ? requestedLevel.getCode() : beforeState.riskLevelCode();
        String newReasonCode = requestedReason != null ? requestedReason.getCode() : beforeState.riskReasonCode();

        // 规则 ⑤：风险等级为 10 高危风险时，标识原因只能为 97 受害人保护账户
        if (AccountRiskLevelCode.HIGH_RISK_PROTECTION.getCode().equals(newLevelCode)) {
            if (requestedReason != null && requestedReason != AccountRiskReasonCode.VICTIM_PROTECTION) {
                throw error("error.msg.account.risk.level.high.risk.reason",
                        "账户风险等级代码为10：高危风险时，可列举标识原因为97：受害人保护账户");
            }
            newReasonCode = AccountRiskReasonCode.VICTIM_PROTECTION.getCode();
        }
        if (AccountRiskReasonCode.VICTIM_PROTECTION.getCode().equals(newReasonCode)
                && account.ownership() != AccountRiskOwnership.PERSONAL) {
            throw error("error.msg.account.risk.level.personal.only", "仅支持调整对私账户，对公账户不做该风险等级调整");
        }

        String newDescription = resolveReasonDescription(request, beforeState, newReasonCode);
        boolean reasonRequiresDescription = AccountRiskReasonCode.fromCode(newReasonCode)
                .map(AccountRiskReasonCode::requiresDescription).orElse(false);
        if (reasonRequiresDescription && (newDescription == null || newDescription.isBlank())) {
            throw error("error.msg.account.risk.level.reason.description.required", "标识原因说明，标识原因为其他时必输");
        }

        // ⑦ 风险等级+标识原因维护后结果受限渠道校验
        validateRestrictedChannelPair(newLevelCode, newReasonCode, channel, accountNo);

        // ③ / ④ 临时调整与正式调整校验
        if (temporary) {
            validateTemporaryAdjustment(request, channel, beforeState, newLevelCode, businessDate, profile);
        } else {
            // ④ 正式调整时，临时调整到期日不允许输入
            if (request.getTemporaryExpiryDate() != null) {
                throw error("error.msg.account.risk.level.formal.expiry.must.be.empty", "临时调整到期日应为空");
            }
        }

        // 2.【业务处理】更新风险等级、风险限额并登记变更信息
        AccountRiskProfileRecord profileToSave = profile != null ? profile : newProfile(account);
        AppliedState applied = applyAdjustment(profileToSave, temporary, newLevelCode, newReasonCode, newDescription,
                request.getTemporaryExpiryDate(), businessDate);

        BigDecimal finalLimit = AccountRiskProfileResolver.decimal(limitProvider.limitFor(applied.riskLevelCode()));
        profileToSave.setCurrentRiskLimitAmount(finalLimit);
        if (profileToSave.getAccumulatedRiskAmount() == null) {
            // 账户已累计的风险等级限额不清零
            profileToSave.setAccumulatedRiskAmount(BigDecimal.ZERO);
        }
        profileToSave.setProtectiveStopActive(
                protectiveStopPolicy.isProtectiveStopState(applied.riskLevelCode(), applied.riskReasonCode()));
        Instant now = Instant.now();
        String operator = operatorProvider.currentOperator();
        profileToSave.setLastChannel(channel.name());
        profileToSave.setLastUpdatedBy(operator);
        profileToSave.setLastUpdatedAt(now);
        profileRepository.save(profileToSave);

        AccountRiskEffectiveState afterState = new AccountRiskEffectiveState(applied.riskLevelCode(), applied.riskReasonCode(),
                applied.reasonDescription(), applied.temporaryAdjustment(), applied.temporaryExpiryDate(), finalLimit,
                profileToSave.isProtectiveStopActive());
        historyRepository.save(resolver.buildHistory(profileToSave, "MAINTENANCE", beforeState, afterState, channel.name(),
                operator, businessDate, now));

        return resolver.toResponse(profileToSave, afterState, account);
    }

    @Override
    @Transactional
    public AccountRiskLevelMaintenanceResponse retrieve(String accountNo, String currencyCode, String accountSubNo,
            String productTypeCode) {
        String normalizedAccountNo = trimToNull(accountNo);
        if (normalizedAccountNo == null) {
            throw error("error.msg.account.risk.level.account.required", "账号必输");
        }
        AccountRiskAccountView account = resolver.resolveUniqueAccount(normalizedAccountNo, currencyCode, accountSubNo,
                productTypeCode);
        LocalDate businessDate = businessDateProvider.today();
        AccountRiskProfileRecord profile = resolver.loadOrNormalize(account, businessDate);
        AccountRiskEffectiveState state = resolver.effectiveState(profile, businessDate);
        return resolver.toResponse(profile, state, account);
    }

    private void validateAccount(AccountRiskAccountView account, AccountRiskLevelMaintenanceRequest request) {
        if (!account.active() || !account.demandDeposit()) {
            throw error("error.msg.account.risk.level.account.invalid", "账户必须为有效活期存款账户，且必须为个人Ⅰ类户或单位活期账户");
        }
        if (account.ownership() == AccountRiskOwnership.INTERBANK
                || account.accountClass() == AccountRiskAccountClass.INTERBANK_DEMAND) {
            throw error("error.msg.account.risk.level.interbank.not.supported", "同业活期不支持调整风险等级");
        }
        boolean eligible = (account.ownership() == AccountRiskOwnership.PERSONAL && account.accountClass() != null
                && account.accountClass().isPersonalClassI())
                || (account.ownership() == AccountRiskOwnership.CORPORATE && account.accountClass() != null
                        && account.accountClass().isCorporateDemand());
        if (!eligible) {
            throw error("error.msg.account.risk.level.account.class.not.supported", "账户必须为个人Ⅰ类户或单位活期账户");
        }
        // ③ 卡折一体户仅允许使用卡做此交易
        AccountRiskInstrumentType instrument = AccountRiskInstrumentType.fromValue(request.getInstrumentType());
        if (account.cardPassbookCombined() && instrument != AccountRiskInstrumentType.CARD) {
            throw error("error.msg.account.risk.level.card.passbook.combined.only.card", "交易账户为卡折一体户时，仅允许使用卡做此交易");
        }
        // ④ 附属卡不允许做此交易
        if (account.supplementaryCard()) {
            throw error("error.msg.account.risk.level.supplementary.card.not.allowed", "交易账户为附属卡时，不允许做此交易");
        }
    }

    private void validateHighRiskRequest(AccountRiskLevelCode requestedLevel, AccountRiskReasonCode requestedReason,
            AccountRiskAccountView account, AccountRiskChannel channel) {
        if (requestedLevel != null && requestedLevel.isHighRiskProtection()) {
            if (account.ownership() != AccountRiskOwnership.PERSONAL) {
                throw error("error.msg.account.risk.level.personal.only", "仅支持调整对私账户，对公账户不做该风险等级调整");
            }
            if (!channel.isJudicialControl()) {
                throw error("error.msg.account.risk.level.high.risk.judicial.only", "仅支持司法查控系统进行高危风险等级调出和调入");
            }
            if (requestedReason != null && requestedReason != AccountRiskReasonCode.VICTIM_PROTECTION) {
                throw error("error.msg.account.risk.level.high.risk.reason",
                        "账户风险等级代码为10：高危风险时，可列举标识原因为97：受害人保护账户");
            }
        }
        if (requestedReason != null && requestedReason.isVictimProtection()
                && account.ownership() != AccountRiskOwnership.PERSONAL) {
            throw error("error.msg.account.risk.level.personal.only", "仅支持调整对私账户，对公账户不做该风险等级调整");
        }
    }

    private void validateOwnershipScope(AccountRiskAccountView account, AccountRiskLevelMaintenanceRequest request) {
        if (account.ownership() == AccountRiskOwnership.PERSONAL) {
            if (hasText(account.legalEntityId()) && hasText(request.getOperatorLegalEntityId())
                    && !account.legalEntityId().equals(request.getOperatorLegalEntityId())) {
                throw error("error.msg.account.risk.level.cross.legal.entity.not.allowed", "交易账户为对私账户时，不允许跨法人进行操作");
            }
        } else if (account.ownership() == AccountRiskOwnership.CORPORATE) {
            if (hasText(account.institutionId()) && hasText(request.getOperatorInstitutionId())
                    && !account.institutionId().equals(request.getOperatorInstitutionId())) {
                throw error("error.msg.account.risk.level.cross.institution.not.allowed", "交易账户为对公账户时，不允许跨机构进行操作");
            }
        }
    }

    private void validateRestrictedChannelPair(String riskLevelCode, String reasonCode, AccountRiskChannel channel,
            String accountNo) {
        AccountRiskLevelCode level = AccountRiskLevelCode.fromCode(riskLevelCode).orElse(null);
        AccountRiskReasonCode reason = AccountRiskReasonCode.fromCode(reasonCode).orElse(null);
        if (level == null || reason == null) {
            return;
        }
        boolean restricted = (level.isHighRisk() && reason == AccountRiskReasonCode.WARNING_MODEL_HIGH_RISK)
                || (level.isSecondaryHighRiskFamily() && reason == AccountRiskReasonCode.WARNING_MODEL_SECOND_HIGH_RISK);
        if (restricted && !channel.isAllowedForWarningModelRestriction()) {
            throw error("error.msg.account.risk.level.channel.not.allowed",
                    "账户" + accountNo + "不允许通过此渠道调整风险等级");
        }
    }

    private void validateTemporaryAdjustment(AccountRiskLevelMaintenanceRequest request, AccountRiskChannel channel,
            AccountRiskEffectiveState currentState, String newLevelCode, LocalDate businessDate,
            AccountRiskProfileRecord profile) {
        // 修改后规则③：企业级反欺诈系统发起临时调整时，不做临时调整相关校验
        if (channel.isEnterpriseAntiFraud()) {
            return;
        }
        // 规则⑤：司法查控系统调出/调入高危风险（撤销、延期）不判断当前临时调级是否到期，直接调整；
        // 撤销场景到期日为当前日期前一日，因此跳过 a/c/d 校验，仅保留到期日必输校验 b。
        if (!channel.isJudicialControl()) {
            validateStepwiseAdjustment(currentState, newLevelCode);
        }
        if (request.getTemporaryExpiryDate() == null) {
            throw error("error.msg.account.risk.level.temporary.expiry.required", "临时调整到期日必须输入");
        }
        if (channel.isJudicialControl()) {
            return;
        }
        if (request.getTemporaryExpiryDate().isBefore(businessDate)) {
            throw error("error.msg.account.risk.level.temporary.expiry.before.transaction.date", "临时调整到期日不能小于当前日期");
        }
        if (profile != null && profile.isTemporaryAdjustment() && profile.getTemporaryExpiryDate() != null
                && !profile.getTemporaryExpiryDate().isBefore(businessDate)) {
            throw error("error.msg.account.risk.level.temporary.adjustment.active.can.not.retemp",
                    "临时调整未到期不能再次进行临时调整，可进行正式调整");
        }
    }

    private void validateStepwiseAdjustment(AccountRiskEffectiveState currentState, String newLevelCode) {
        AccountRiskLevelCode currentLevel = AccountRiskLevelCode.fromCode(currentState.riskLevelCode()).orElse(null);
        AccountRiskLevelCode targetLevel = AccountRiskLevelCode.fromCode(newLevelCode).orElse(null);
        if (currentLevel != null && targetLevel != null && currentLevel != targetLevel
                && !currentLevel.isAdjacentTo(targetLevel)) {
            throw error("error.msg.account.risk.level.temporary.stepwise.only", "临时调整只能逐级调整，不允许跨等级");
        }
    }

    private AppliedState applyAdjustment(AccountRiskProfileRecord profile, boolean temporary, String newLevelCode,
            String newReasonCode, String newDescription, LocalDate requestedExpiry, LocalDate businessDate) {
        if (!temporary) {
            // 正式调整：更新正式风险等级与原因，并清除临时调整状态
            profile.setBaseRiskLevelCode(newLevelCode);
            profile.setBaseRiskReasonCode(newReasonCode);
            profile.setBaseReasonDescription(newDescription);
            profile.setCurrentRiskLevelCode(newLevelCode);
            profile.setCurrentRiskReasonCode(newReasonCode);
            profile.setCurrentReasonDescription(newDescription);
            profile.setTemporaryAdjustment(false);
            profile.setTemporaryExpiryDate(null);
            return new AppliedState(newLevelCode, newReasonCode, newDescription, false, null);
        }

        // 临时调整：保留原正式风险等级作为到期/撤销后的恢复目标
        profile.setCurrentRiskLevelCode(newLevelCode);
        profile.setCurrentRiskReasonCode(newReasonCode);
        profile.setCurrentReasonDescription(newDescription);
        boolean expiredImmediately = requestedExpiry != null && requestedExpiry.isBefore(businessDate);
        if (expiredImmediately) {
            // 司法查控撤销场景：到期日为当前日期前一日，直接恢复至原风险等级及对应限额
            profile.setCurrentRiskLevelCode(profile.getBaseRiskLevelCode());
            profile.setCurrentRiskReasonCode(profile.getBaseRiskReasonCode());
            profile.setCurrentReasonDescription(profile.getBaseReasonDescription());
            profile.setTemporaryAdjustment(false);
            profile.setTemporaryExpiryDate(null);
            return new AppliedState(profile.getBaseRiskLevelCode(), profile.getBaseRiskReasonCode(),
                    profile.getBaseReasonDescription(), false, null);
        }
        profile.setTemporaryAdjustment(true);
        profile.setTemporaryExpiryDate(requestedExpiry);
        return new AppliedState(newLevelCode, newReasonCode, newDescription, true, requestedExpiry);
    }

    private AccountRiskProfileRecord newProfile(AccountRiskAccountView account) {
        return AccountRiskProfileRecord.builder().accountNo(account.accountNo()).currencyCode(trimToEmpty(account.currencyCode()))
                .accountSubNo(trimToEmpty(account.accountSubNo())).productTypeCode(trimToEmpty(account.productTypeCode()))
                .accumulatedRiskAmount(BigDecimal.ZERO).currentRiskLimitAmount(BigDecimal.ZERO).protectiveStopActive(false)
                .temporaryAdjustment(false).build();
    }

    private AccountRiskLevelCode parseRiskLevel(String code) {
        if (code == null) {
            return null;
        }
        return AccountRiskLevelCode.fromCode(code)
                .orElseThrow(() -> error("error.msg.account.risk.level.invalid", "账户风险等级代码不合法：" + code));
    }

    private AccountRiskReasonCode parseRiskReason(String code) {
        if (code == null) {
            return null;
        }
        return AccountRiskReasonCode.fromCode(code)
                .orElseThrow(() -> error("error.msg.account.risk.reason.invalid", "风险标识原因代码不合法：" + code));
    }

    private boolean parseTemporaryFlag(String value) {
        if (value == null || value.isBlank()) {
            throw error("error.msg.account.risk.level.temporary.flag.required", "是否临时调整必须输入");
        }
        String trimmed = value.trim();
        if ("1".equals(trimmed) || "true".equalsIgnoreCase(trimmed) || "是".equals(trimmed)) {
            return true;
        }
        if ("0".equals(trimmed) || "false".equalsIgnoreCase(trimmed) || "否".equals(trimmed)) {
            return false;
        }
        throw error("error.msg.account.risk.level.temporary.flag.required", "是否临时调整必须输入");
    }

    private String resolveReasonDescription(AccountRiskLevelMaintenanceRequest request, AccountRiskEffectiveState beforeState,
            String newReasonCode) {
        String requestedDescription = trimToNull(request.getReasonDescription());
        if (requestedDescription != null) {
            return requestedDescription;
        }
        if (Objects.equals(newReasonCode, beforeState.riskReasonCode())) {
            return beforeState.reasonDescription();
        }
        return null;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static AccountRiskLevelException error(String code, String message) {
        return new AccountRiskLevelException(code, message);
    }

    private record AppliedState(String riskLevelCode, String riskReasonCode, String reasonDescription,
            boolean temporaryAdjustment, LocalDate temporaryExpiryDate) {
    }
}
