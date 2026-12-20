package com.anhui.fineract.accountrisk.service;

import com.anhui.fineract.accountrisk.repository.AccountRiskLevelLimitRepository;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class DefaultRiskLevelLimitProvider implements RiskLevelLimitProvider {

    private final AccountRiskLevelLimitRepository limitRepository;

    @Override
    public BigDecimal limitFor(String riskLevelCode) {
        if (riskLevelCode == null || riskLevelCode.isBlank()) {
            return BigDecimal.ZERO;
        }
        return limitRepository.findLimitAmountByRiskLevelCode(riskLevelCode).map(limit -> limit == null ? BigDecimal.ZERO : limit)
                .orElseGet(() -> {
                    log.warn("No risk limit configured for account risk level [{}], falling back to zero", riskLevelCode);
                    return BigDecimal.ZERO;
                });
    }
}
