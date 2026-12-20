package com.anhui.fineract.accountrisk.service;

import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceResponse;

public interface AccountRiskLevelMaintenanceService {

    AccountRiskLevelMaintenanceResponse maintain(AccountRiskLevelMaintenanceRequest request);

    AccountRiskLevelMaintenanceResponse retrieve(String accountNo, String currencyCode, String accountSubNo, String productTypeCode);
}
