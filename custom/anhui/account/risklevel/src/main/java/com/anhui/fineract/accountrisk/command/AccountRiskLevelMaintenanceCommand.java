package com.anhui.fineract.accountrisk.command;

import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.fineract.command.core.Command;

@Data
@EqualsAndHashCode(callSuper = true)
public class AccountRiskLevelMaintenanceCommand extends Command<AccountRiskLevelMaintenanceRequest> {

    @Override
    public String entityName() {
        return "ACCOUNT_RISK_LEVEL";
    }

    @Override
    public String actionName() {
        return "MAINTAIN";
    }
}
