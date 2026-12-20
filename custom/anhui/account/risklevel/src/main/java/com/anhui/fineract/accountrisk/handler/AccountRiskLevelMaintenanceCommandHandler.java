package com.anhui.fineract.accountrisk.handler;

import com.anhui.fineract.accountrisk.command.AccountRiskLevelMaintenanceCommand;
import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceResponse;
import com.anhui.fineract.accountrisk.service.AccountRiskLevelMaintenanceService;
import lombok.RequiredArgsConstructor;
import org.apache.fineract.command.core.Command;
import org.apache.fineract.command.core.CommandHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AccountRiskLevelMaintenanceCommandHandler
        implements CommandHandler<AccountRiskLevelMaintenanceRequest, AccountRiskLevelMaintenanceResponse> {

    private final AccountRiskLevelMaintenanceService maintenanceService;

    @Override
    @Transactional
    public AccountRiskLevelMaintenanceResponse handle(Command<AccountRiskLevelMaintenanceRequest> command) {
        return maintenanceService.maintain(command.getPayload());
    }

    public void test(){
        return 0;
    }
}

