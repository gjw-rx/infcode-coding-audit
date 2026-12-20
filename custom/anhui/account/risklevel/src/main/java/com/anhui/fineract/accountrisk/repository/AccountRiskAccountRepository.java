package com.anhui.fineract.accountrisk.repository;

import com.anhui.fineract.accountrisk.domain.AccountRiskAccountView;
import java.util.List;

/**
 * 活期子账户信息查询适配器。实际核心工程可替换为对核心账户表的查询实现。
 */
public interface AccountRiskAccountRepository {

    List<AccountRiskAccountView> findByAccountIdentity(String accountNo, String currencyCode, String accountSubNo,
            String productTypeCode);
}
