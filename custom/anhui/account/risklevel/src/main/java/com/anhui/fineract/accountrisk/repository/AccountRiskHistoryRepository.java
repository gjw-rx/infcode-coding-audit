package com.anhui.fineract.accountrisk.repository;

import com.anhui.fineract.accountrisk.domain.AccountRiskHistoryRecord;

public interface AccountRiskHistoryRepository {

    void save(AccountRiskHistoryRecord history);
}
