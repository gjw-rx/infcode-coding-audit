package com.anhui.fineract.accountrisk.service;

import com.anhui.fineract.accountrisk.data.AccountRiskTransactionCheckRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskTransactionCheckResponse;

public interface AccountRiskTransactionCheckService {

    AccountRiskTransactionCheckResponse check(AccountRiskTransactionCheckRequest request);
}
