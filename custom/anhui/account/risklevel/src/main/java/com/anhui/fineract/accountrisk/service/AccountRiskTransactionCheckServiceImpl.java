package com.anhui.fineract.accountrisk.service;

import com.anhui.fineract.accountrisk.data.AccountRiskTransactionCheckRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskTransactionCheckResponse;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountView;
import com.anhui.fineract.accountrisk.domain.AccountRiskProfileRecord;
import com.anhui.fineract.accountrisk.domain.AccountRiskTransactionScenario;
import com.anhui.fineract.accountrisk.exception.AccountRiskLevelException;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 根据账户当前生效的风险等级状态，按规则 ⑧ 对交易场景执行保护性限额止付判断。
 */
@Service
@RequiredArgsConstructor
public class AccountRiskTransactionCheckServiceImpl implements AccountRiskTransactionCheckService {

    private final AccountRiskProfileResolver resolver;
    private final ProtectiveLimitStopPolicy protectiveStopPolicy;
    private final BusinessDateProvider businessDateProvider;

    @Override
    @Transactional
    public AccountRiskTransactionCheckResponse check(AccountRiskTransactionCheckRequest request) {
        if (request == null) {
            throw new AccountRiskLevelException("error.msg.account.risk.level.request.required", "请求不能为空");
        }
        String accountNo = AccountRiskProfileResolver.trimToNull(request.getAccountNo());
        if (accountNo == null) {
            throw new AccountRiskLevelException("error.msg.account.risk.level.account.required", "账号必输");
        }
        AccountRiskTransactionScenario scenario = AccountRiskTransactionScenario.fromValue(request.getScenario())
                .orElseThrow(() -> new AccountRiskLevelException("error.msg.account.risk.level.scenario.invalid",
                        "业务场景不合法：" + request.getScenario()));

        AccountRiskAccountView account = resolver.resolveUniqueAccount(accountNo, request.getCurrencyCode(),
                request.getAccountSubNo(), request.getProductTypeCode());
        LocalDate businessDate = businessDateProvider.today();
        AccountRiskProfileRecord profile = resolver.loadOrNormalize(account, businessDate);
        AccountRiskEffectiveState state = resolver.effectiveState(profile, businessDate);

        BigDecimal limit = AccountRiskProfileResolver.decimal(state.riskLimitAmount());
        BigDecimal accumulated = profile != null ? AccountRiskProfileResolver.decimal(profile.getAccumulatedRiskAmount())
                : BigDecimal.ZERO;
        BigDecimal remaining = limit.subtract(accumulated).max(BigDecimal.ZERO);
        boolean protectiveStopActive = state.protectiveStopActive();
        boolean protectedScenario = protectiveStopActive && protectiveStopPolicy.isSubjectToProtectiveStop(scenario);

        boolean allowed = true;
        boolean blocked = false;
        String resultCode;
        String message;
        if (!protectiveStopActive) {
            resultCode = "NOT_PROTECTIVE_STOP";
            message = "账户未处于保护性限额止付状态";
        } else if (!protectedScenario) {
            resultCode = "SCENARIO_EXCLUDED";
            message = "业务场景不属于保护性限额止付范围";
        } else if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            allowed = false;
            blocked = true;
            resultCode = "PROTECTIVE_LIMIT_EXHAUSTED";
            message = "账户保护性限额已用尽，停止支付";
        } else {
            BigDecimal amount = request.getTransactionAmount();
            if (amount != null && accumulated.add(amount).compareTo(limit) > 0) {
                allowed = false;
                blocked = true;
                resultCode = "PROTECTIVE_LIMIT_EXCEEDED";
                message = "交易金额超过账户保护性限额，停止支付";
            } else {
                resultCode = "WITHIN_PROTECTIVE_LIMIT";
                message = "交易在账户保护性限额内";
            }
        }

        return AccountRiskTransactionCheckResponse.builder().accountNo(accountNo).scenario(scenario.name()).allowed(allowed)
                .blocked(blocked).protectedScenario(protectedScenario).resultCode(resultCode).message(message)
                .riskLevelCode(state.riskLevelCode()).riskReasonCode(state.riskReasonCode())
                .protectiveStopActive(protectiveStopActive).riskLimitAmount(limit).accumulatedRiskAmount(accumulated)
                .remainingRiskLimitAmount(remaining).businessDate(businessDate).build();
    }
}
