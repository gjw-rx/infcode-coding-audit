package com.anhui.fineract.accountrisk.api;

import com.anhui.fineract.accountrisk.command.AccountRiskLevelMaintenanceCommand;
import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceResponse;
import com.anhui.fineract.accountrisk.data.AccountRiskTransactionCheckRequest;
import com.anhui.fineract.accountrisk.data.AccountRiskTransactionCheckResponse;
import com.anhui.fineract.accountrisk.service.AccountRiskLevelMaintenanceService;
import com.anhui.fineract.accountrisk.service.AccountRiskTransactionCheckService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.apache.fineract.command.core.CommandDispatcher;
import org.springframework.stereotype.Component;

@Path("/v1/account-risk-levels")
@Component
@Tag(name = "Account Risk Level", description = "账户风险等级维护与保护性限额止付检查")
@RequiredArgsConstructor
public class AccountRiskLevelApiResource {

    private static final String SOURCE_CHANNEL_HEADER = "X-Source-Channel";
    private static final String OPERATOR_LEGAL_ENTITY_HEADER = "X-Operator-Legal-Entity-Id";
    private static final String OPERATOR_INSTITUTION_HEADER = "X-Operator-Institution-Id";

    private final CommandDispatcher dispatcher;
    private final AccountRiskLevelMaintenanceService maintenanceService;
    private final AccountRiskTransactionCheckService transactionCheckService;

    @POST
    @Path("/maintenance")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "账户风险等级维护", description = "更新账户风险等级或风险标识原因代码，并更新账户风险等级限额")
    public AccountRiskLevelMaintenanceResponse maintain(@HeaderParam(SOURCE_CHANNEL_HEADER) final String sourceChannel,
            @HeaderParam(OPERATOR_LEGAL_ENTITY_HEADER) final String operatorLegalEntityId,
            @HeaderParam(OPERATOR_INSTITUTION_HEADER) final String operatorInstitutionId,
            final AccountRiskLevelMaintenanceRequest request) {
        enrichContext(request, sourceChannel, operatorLegalEntityId, operatorInstitutionId);
        final var command = new AccountRiskLevelMaintenanceCommand();
        command.setPayload(request);
        final Supplier<AccountRiskLevelMaintenanceResponse> response = dispatcher.dispatch(command);
        return response.get();
    }

    @GET
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "查询账户风险等级当前生效状态", description = "返回当前生效风险等级、临时调整到期信息、风险限额与保护性限额止付状态")
    public AccountRiskLevelMaintenanceResponse retrieve(@QueryParam("accountNo") final String accountNo,
            @QueryParam("currencyCode") final String currencyCode, @QueryParam("accountSubNo") final String accountSubNo,
            @QueryParam("productTypeCode") final String productTypeCode) {
        return maintenanceService.retrieve(accountNo, currencyCode, accountSubNo, productTypeCode);
    }

    @POST
    @Path("/transaction-check")
    @Consumes({ MediaType.APPLICATION_JSON })
    @Produces({ MediaType.APPLICATION_JSON })
    @Operation(summary = "交易保护性限额止付检查", description = "按规则⑧判断业务场景是否属于保护性限额止付范围并校验限额")
    public AccountRiskTransactionCheckResponse transactionCheck(final AccountRiskTransactionCheckRequest request) {
        return transactionCheckService.check(request);
    }

    private static void enrichContext(AccountRiskLevelMaintenanceRequest request, String sourceChannel,
            String operatorLegalEntityId, String operatorInstitutionId) {
        if (sourceChannel != null && !sourceChannel.isBlank()) {
            request.setChannel(sourceChannel);
        }
        if (request.getOperatorLegalEntityId() == null && operatorLegalEntityId != null) {
            request.setOperatorLegalEntityId(operatorLegalEntityId);
        }
        if (request.getOperatorInstitutionId() == null && operatorInstitutionId != null) {
            request.setOperatorInstitutionId(operatorInstitutionId);
        }
    }
}
