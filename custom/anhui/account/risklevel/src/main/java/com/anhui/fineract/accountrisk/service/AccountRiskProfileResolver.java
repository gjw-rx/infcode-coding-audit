package com.anhui.fineract.accountrisk.service;

import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceResponse;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountView;
import com.anhui.fineract.accountrisk.domain.AccountRiskChannel;
import com.anhui.fineract.accountrisk.domain.AccountRiskHistoryRecord;
import com.anhui.fineract.accountrisk.domain.AccountRiskProfileRecord;
import com.anhui.fineract.accountrisk.exception.AccountRiskLevelException;
import com.anhui.fineract.accountrisk.repository.AccountRiskAccountRepository;
import com.anhui.fineract.accountrisk.repository.AccountRiskHistoryRepository;
import com.anhui.fineract.accountrisk.repository.AccountRiskProfileRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 账户查询、风险档案读取、临时调整到期恢复与响应组装。
 */
@Component
@RequiredArgsConstructor
public class AccountRiskProfileResolver {

    private final AccountRiskAccountRepository accountRepository;
    private final AccountRiskProfileRepository profileRepository;
    private final AccountRiskHistoryRepository historyRepository;
    private final RiskLevelLimitProvider limitProvider;
    private final ProtectiveLimitStopPolicy protectiveStopPolicy;
    private final RiskOperatorProvider operatorProvider;

    public AccountRiskAccountView resolveUniqueAccount(String accountNo, String currencyCode, String accountSubNo,
            String productTypeCode) {
        List<AccountRiskAccountView> accounts = accountRepository.findByAccountIdentity(accountNo, trimToNull(currencyCode),
                trimToNull(accountSubNo), trimToNull(productTypeCode));
        if (accounts == null || accounts.isEmpty()) {
            throw new AccountRiskLevelException("error.msg.account.risk.level.account.not.found", "账户信息不存在：" + accountNo);
        }
        if (accounts.size() > 1) {
            throw new AccountRiskLevelException("error.msg.account.risk.level.account.not.unique",
                    "账户信息不唯一，无法唯一确定活期子账户：" + accountNo);
        }
        return accounts.get(0);
    }

    public AccountRiskProfileRecord loadOrNormalize(AccountRiskAccountView account, LocalDate businessDate) {
        AccountRiskProfileRecord profile = profileRepository
                .findByAccountIdentity(account.accountNo(), trimToEmpty(account.currencyCode()), trimToEmpty(account.accountSubNo()),
                        trimToEmpty(account.productTypeCode()))
                .orElse(null);
        if (profile != null) {
            normalizeExpired(profile, businessDate);
        }
        return profile;
    }

    /**
     * 临时调整超过时效后恢复至原（正式）风险等级与对应限额。
     */
    public boolean normalizeExpired(AccountRiskProfileRecord profile, LocalDate businessDate) {
        if (!profile.isTemporaryAdjustment() || profile.getTemporaryExpiryDate() == null
                || !profile.getTemporaryExpiryDate().isBefore(businessDate)) {
            return false;
        }
        AccountRiskEffectiveState before = new AccountRiskEffectiveState(profile.getCurrentRiskLevelCode(),
                profile.getCurrentRiskReasonCode(), profile.getCurrentReasonDescription(), true, profile.getTemporaryExpiryDate(),
                decimal(profile.getCurrentRiskLimitAmount()),
                protectiveStopPolicy.isProtectiveStopState(profile.getCurrentRiskLevelCode(), profile.getCurrentRiskReasonCode()));

        profile.setCurrentRiskLevelCode(profile.getBaseRiskLevelCode());
        profile.setCurrentRiskReasonCode(profile.getBaseRiskReasonCode());
        profile.setCurrentReasonDescription(profile.getBaseReasonDescription());
        profile.setTemporaryAdjustment(false);
        profile.setTemporaryExpiryDate(null);
        BigDecimal baseLimit = limitProvider.limitFor(profile.getBaseRiskLevelCode());
        profile.setCurrentRiskLimitAmount(baseLimit);
        profile.setProtectiveStopActive(
                protectiveStopPolicy.isProtectiveStopState(profile.getBaseRiskLevelCode(), profile.getBaseRiskReasonCode()));
        Instant now = Instant.now();
        profile.setLastUpdatedAt(now);
        profileRepository.save(profile);

        AccountRiskEffectiveState after = new AccountRiskEffectiveState(profile.getBaseRiskLevelCode(),
                profile.getBaseRiskReasonCode(), profile.getBaseReasonDescription(), false, null, baseLimit,
                profile.isProtectiveStopActive());
        String channel = profile.getLastChannel() != null ? profile.getLastChannel() : AccountRiskChannel.OTHER.name();
        historyRepository.save(buildHistory(profile, "EXPIRY_RESTORE", before, after, channel, operatorProvider.currentOperator(),
                businessDate, now));
        return true;
    }

    public AccountRiskEffectiveState effectiveState(AccountRiskProfileRecord profile, LocalDate businessDate) {
        if (profile == null) {
            return AccountRiskEffectiveState.empty();
        }
        if (profile.isTemporaryAdjustment()) {
            LocalDate expiry = profile.getTemporaryExpiryDate();
            if (expiry != null && expiry.isBefore(businessDate)) {
                BigDecimal baseLimit = limitProvider.limitFor(profile.getBaseRiskLevelCode());
                boolean protective = protectiveStopPolicy.isProtectiveStopState(profile.getBaseRiskLevelCode(),
                        profile.getBaseRiskReasonCode());
                return new AccountRiskEffectiveState(profile.getBaseRiskLevelCode(), profile.getBaseRiskReasonCode(),
                        profile.getBaseReasonDescription(), false, null, baseLimit, protective);
            }
            BigDecimal limit = profile.getCurrentRiskLimitAmount() == null
                    ? limitProvider.limitFor(profile.getCurrentRiskLevelCode())
                    : profile.getCurrentRiskLimitAmount();
            boolean protective = protectiveStopPolicy.isProtectiveStopState(profile.getCurrentRiskLevelCode(),
                    profile.getCurrentRiskReasonCode());
            return new AccountRiskEffectiveState(profile.getCurrentRiskLevelCode(), profile.getCurrentRiskReasonCode(),
                    profile.getCurrentReasonDescription(), true, expiry, limit, protective);
        }
        BigDecimal limit = profile.getCurrentRiskLimitAmount() == null ? limitProvider.limitFor(profile.getCurrentRiskLevelCode())
                : profile.getCurrentRiskLimitAmount();
        boolean protective = protectiveStopPolicy.isProtectiveStopState(profile.getCurrentRiskLevelCode(),
                profile.getCurrentRiskReasonCode());
        return new AccountRiskEffectiveState(profile.getCurrentRiskLevelCode(), profile.getCurrentRiskReasonCode(),
                profile.getCurrentReasonDescription(), false, null, limit, protective);
    }

    public AccountRiskLevelMaintenanceResponse toResponse(AccountRiskProfileRecord profile, AccountRiskEffectiveState state,
            AccountRiskAccountView account) {
        String accountNo = account != null ? account.accountNo() : profile != null ? profile.getAccountNo() : null;
        String currencyCode = account != null ? trimToEmpty(account.currencyCode())
                : profile != null ? profile.getCurrencyCode() : null;
        String accountSubNo = account != null ? trimToEmpty(account.accountSubNo())
                : profile != null ? profile.getAccountSubNo() : null;
        String productTypeCode = account != null ? trimToEmpty(account.productTypeCode())
                : profile != null ? profile.getProductTypeCode() : null;
        List<String> scenarios = state.protectiveStopActive() ? protectiveStopPolicy.protectedScenarioNames() : List.of();
        return AccountRiskLevelMaintenanceResponse.builder().accountNo(accountNo).currencyCode(currencyCode)
                .accountSubNo(accountSubNo).productTypeCode(productTypeCode).riskLevelCode(state.riskLevelCode())
                .riskReasonCode(state.riskReasonCode()).reasonDescription(state.reasonDescription())
                .baseRiskLevelCode(profile != null ? profile.getBaseRiskLevelCode() : null)
                .baseRiskReasonCode(profile != null ? profile.getBaseRiskReasonCode() : null)
                .temporaryAdjustment(state.temporaryAdjustment()).temporaryExpiryDate(state.temporaryExpiryDate())
                .riskLimitAmount(decimal(state.riskLimitAmount()))
                .accumulatedRiskAmount(profile != null ? decimal(profile.getAccumulatedRiskAmount()) : BigDecimal.ZERO)
                .protectiveStopActive(state.protectiveStopActive()).protectiveStopScenarios(scenarios)
                .lastUpdatedAt(profile != null ? profile.getLastUpdatedAt() : null).build();
    }

    public AccountRiskHistoryRecord buildHistory(AccountRiskProfileRecord profile, String changeType,
            AccountRiskEffectiveState before, AccountRiskEffectiveState after, String channel, String operator,
            LocalDate businessDate, Instant changedAt) {
        return AccountRiskHistoryRecord.builder().accountNo(profile.getAccountNo()).currencyCode(profile.getCurrencyCode())
                .accountSubNo(profile.getAccountSubNo()).productTypeCode(profile.getProductTypeCode()).changeType(changeType)
                .beforeRiskLevelCode(before.riskLevelCode()).beforeRiskReasonCode(before.riskReasonCode())
                .beforeReasonDescription(before.reasonDescription())
                .beforeTemporaryAdjustment(before.temporaryAdjustment())
                .beforeTemporaryExpiryDate(before.temporaryExpiryDate())
                .beforeRiskLimitAmount(decimal(before.riskLimitAmount()))
                .afterRiskLevelCode(after.riskLevelCode()).afterRiskReasonCode(after.riskReasonCode())
                .afterReasonDescription(after.reasonDescription()).afterTemporaryAdjustment(after.temporaryAdjustment())
                .afterTemporaryExpiryDate(after.temporaryExpiryDate()).afterRiskLimitAmount(decimal(after.riskLimitAmount()))
                .channel(channel).operator(operator).businessDate(businessDate).changedAt(changedAt).build();
    }

    public static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    public static BigDecimal decimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
