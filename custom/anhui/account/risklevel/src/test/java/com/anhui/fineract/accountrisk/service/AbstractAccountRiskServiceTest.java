package com.anhui.fineract.accountrisk.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.anhui.fineract.accountrisk.data.AccountRiskLevelMaintenanceRequest;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountClass;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountView;
import com.anhui.fineract.accountrisk.domain.AccountRiskHistoryRecord;
import com.anhui.fineract.accountrisk.domain.AccountRiskOwnership;
import com.anhui.fineract.accountrisk.domain.AccountRiskProfileRecord;
import com.anhui.fineract.accountrisk.repository.AccountRiskAccountRepository;
import com.anhui.fineract.accountrisk.repository.AccountRiskHistoryRepository;
import com.anhui.fineract.accountrisk.repository.AccountRiskProfileRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;

abstract class AbstractAccountRiskServiceTest {

    protected static final String ACCOUNT_NO = "6222000000000001";
    protected static final String CURRENCY = "CNY";
    protected static final String SUB_NO = "001";
    protected static final String PRODUCT = "P001";
    protected static final LocalDate BUSINESS_DATE = LocalDate.of(2026, 12, 20);

    protected AccountRiskAccountRepository accountRepository;
    protected AccountRiskProfileRepository profileRepository;
    protected AccountRiskHistoryRepository historyRepository;
    protected RiskLevelLimitProvider limitProvider;
    protected BusinessDateProvider businessDateProvider;
    protected RiskOperatorProvider operatorProvider;
    protected ProtectiveLimitStopPolicy protectiveStopPolicy;
    protected AccountRiskProfileResolver resolver;
    protected AccountRiskLevelMaintenanceServiceImpl maintenanceService;
    protected AccountRiskTransactionCheckServiceImpl transactionCheckService;

    protected LocalDate businessDate;
    protected AccountRiskAccountView account;
    protected AccountRiskProfileRecord storedProfile;
    protected List<AccountRiskHistoryRecord> histories;

    @BeforeEach
    void setUpFramework() {
        accountRepository = mock(AccountRiskAccountRepository.class);
        profileRepository = mock(AccountRiskProfileRepository.class);
        historyRepository = mock(AccountRiskHistoryRepository.class);
        limitProvider = mock(RiskLevelLimitProvider.class);
        businessDateProvider = mock(BusinessDateProvider.class);
        operatorProvider = mock(RiskOperatorProvider.class);
        protectiveStopPolicy = new ProtectiveLimitStopPolicy();

        businessDate = BUSINESS_DATE;
        account = personalAccount();
        storedProfile = null;
        histories = new ArrayList<>();

        when(businessDateProvider.today()).thenAnswer(invocation -> businessDate);
        when(operatorProvider.currentOperator()).thenReturn("tester");
        when(limitProvider.limitFor(any())).thenAnswer(invocation -> defaultLimit(invocation.getArgument(0)));
        when(accountRepository.findByAccountIdentity(anyString(), any(), any(), any()))
                .thenAnswer(invocation -> account == null ? List.of() : List.of(account));
        when(profileRepository.findByAccountIdentity(anyString(), anyString(), anyString(), anyString()))
                .thenAnswer(invocation -> Optional.ofNullable(storedProfile));
        doAnswer(invocation -> {
            storedProfile = invocation.getArgument(0);
            return null;
        }).when(profileRepository).save(any(AccountRiskProfileRecord.class));
        doAnswer(invocation -> {
            histories.add(invocation.getArgument(0));
            return null;
        }).when(historyRepository).save(any(AccountRiskHistoryRecord.class));

        resolver = new AccountRiskProfileResolver(accountRepository, profileRepository, historyRepository, limitProvider,
                protectiveStopPolicy, operatorProvider);
        maintenanceService = new AccountRiskLevelMaintenanceServiceImpl(resolver, profileRepository, historyRepository,
                limitProvider, protectiveStopPolicy, businessDateProvider, operatorProvider);
        transactionCheckService = new AccountRiskTransactionCheckServiceImpl(resolver, protectiveStopPolicy,
                businessDateProvider);
    }

    protected static BigDecimal defaultLimit(String riskLevelCode) {
        if (riskLevelCode == null) {
            return BigDecimal.ZERO;
        }
        return switch (riskLevelCode) {
            case "01" -> new BigDecimal("1000");
            case "02" -> new BigDecimal("5000");
            case "03" -> new BigDecimal("10000");
            case "04" -> new BigDecimal("20000");
            case "05" -> new BigDecimal("50000");
            case "10" -> BigDecimal.ZERO;
            case "20" -> new BigDecimal("4000");
            case "21" -> new BigDecimal("3500");
            case "22" -> new BigDecimal("3000");
            case "30" -> new BigDecimal("9000");
            case "31" -> new BigDecimal("8000");
            case "32" -> new BigDecimal("7000");
            case "33" -> new BigDecimal("6000");
            default -> BigDecimal.ZERO;
        };
    }

    protected static AccountRiskAccountView personalAccount() {
        return new AccountRiskAccountView(ACCOUNT_NO, CURRENCY, SUB_NO, PRODUCT, true, true, AccountRiskOwnership.PERSONAL,
                AccountRiskAccountClass.PERSONAL_CLASS_I, false, false, "LE1", "INST1");
    }

    protected static AccountRiskAccountView corporateAccount() {
        return new AccountRiskAccountView(ACCOUNT_NO, CURRENCY, SUB_NO, PRODUCT, true, true, AccountRiskOwnership.CORPORATE,
                AccountRiskAccountClass.CORPORATE_DEMAND, false, false, "LE1", "INST1");
    }

    protected AccountRiskLevelMaintenanceRequest request(String levelCode, String reasonCode, String temporary,
            LocalDate expiry, String channel) {
        return AccountRiskLevelMaintenanceRequest.builder().accountNo(ACCOUNT_NO).currencyCode(CURRENCY).accountSubNo(SUB_NO)
                .productTypeCode(PRODUCT).riskLevelCode(levelCode).riskReasonCode(reasonCode).temporaryAdjustment(temporary)
                .temporaryExpiryDate(expiry).channel(channel).instrumentType("CARD").build();
    }

    protected AccountRiskProfileRecord persistedProfile(String baseLevel, String baseReason, String currentLevel,
            String currentReason, boolean temporary, LocalDate expiry, BigDecimal limit, BigDecimal accumulated) {
        AccountRiskProfileRecord profile = AccountRiskProfileRecord.builder().id(1L).accountNo(ACCOUNT_NO)
                .currencyCode(CURRENCY).accountSubNo(SUB_NO).productTypeCode(PRODUCT).baseRiskLevelCode(baseLevel)
                .baseRiskReasonCode(baseReason).currentRiskLevelCode(currentLevel).currentRiskReasonCode(currentReason)
                .temporaryAdjustment(temporary).temporaryExpiryDate(expiry).currentRiskLimitAmount(limit)
                .accumulatedRiskAmount(accumulated).build();
        storedProfile = profile;
        return profile;
    }
}
