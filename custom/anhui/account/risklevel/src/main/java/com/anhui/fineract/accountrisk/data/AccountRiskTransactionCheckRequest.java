package com.anhui.fineract.accountrisk.data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 交易保护性限额止付检查输入。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRiskTransactionCheckRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String accountNo;
    private String currencyCode;
    private String accountSubNo;
    private String productTypeCode;
    /** 业务场景，如 MOBILE_BANKING_TRANSFER / 手机银行转账。 */
    private String scenario;
    /** 交易金额，可选；上送时进行保护性限额校验。 */
    private BigDecimal transactionAmount;
}
