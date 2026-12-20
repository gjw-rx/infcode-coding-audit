package com.anhui.fineract.accountrisk.repository;

import com.anhui.fineract.accountrisk.domain.AccountRiskProfileRecord;
import java.util.Optional;

public interface AccountRiskProfileRepository {

    Optional<AccountRiskProfileRecord> findByAccountIdentity(String accountNo, String currencyCode, String accountSubNo,
            String productTypeCode);

    void save(AccountRiskProfileRecord profile);
}
