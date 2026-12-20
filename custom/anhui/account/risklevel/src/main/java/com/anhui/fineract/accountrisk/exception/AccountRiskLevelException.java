package com.anhui.fineract.accountrisk.exception;

import org.apache.fineract.infrastructure.core.exception.AbstractPlatformDomainRuleException;

/**
 * 账户风险等级维护业务规则异常。
 */
public class AccountRiskLevelException extends AbstractPlatformDomainRuleException {

    public AccountRiskLevelException(String globalisationMessageCode, String defaultUserMessage) {
        super(globalisationMessageCode, defaultUserMessage);
    }
}
