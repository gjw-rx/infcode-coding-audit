package com.anhui.fineract.accountrisk.starter;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.ComponentScan;

@AutoConfiguration
@ComponentScan("com.anhui.fineract.accountrisk")
@ConditionalOnProperty(name = "anhui.account-risk.enabled", havingValue = "true", matchIfMissing = true)
public class AccountRiskAutoConfiguration {
}
