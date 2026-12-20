package com.anhui.fineract.accountrisk.service;

import lombok.RequiredArgsConstructor;
import org.apache.fineract.infrastructure.security.service.PlatformSecurityContext;
import org.apache.fineract.useradministration.domain.AppUser;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PlatformRiskOperatorProvider implements RiskOperatorProvider {

    private final PlatformSecurityContext securityContext;

    @Override
    public String currentOperator() {
        AppUser user = securityContext.getAuthenticatedUserIfPresent();
        if (user != null && user.getUsername() != null && !user.getUsername().isBlank()) {
            return user.getUsername();
        }
        return "SYSTEM";
    }
}
