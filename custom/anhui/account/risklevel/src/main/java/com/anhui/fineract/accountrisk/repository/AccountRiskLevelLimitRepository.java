package com.anhui.fineract.accountrisk.repository;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountRiskLevelLimitRepository {

    Optional<BigDecimal> findLimitAmountByRiskLevelCode(String riskLevelCode);
}
