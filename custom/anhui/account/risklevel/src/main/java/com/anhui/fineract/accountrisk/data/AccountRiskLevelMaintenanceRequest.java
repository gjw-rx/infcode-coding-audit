package com.anhui.fineract.accountrisk.data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 账户风险等级维护输入要素。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountRiskLevelMaintenanceRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 是否临时调整：0:否，1:是。必输。 */
    private String temporaryAdjustment;
    /** 临时调整到期日（yyyy-MM-dd）。是否临时调整为“是”时必输。 */
    private LocalDate temporaryExpiryDate;

    /** 账号。必输。 */
    private String accountNo;
    /** 币种代码。 */
    private String currencyCode;
    /** 账户子编号。 */
    private String accountSubNo;
    /** 产品类型编码。 */
    private String productTypeCode;

    /** 账户风险等级代码。与风险标识原因代码二者必输其一。 */
    private String riskLevelCode;
    /** 风险标识原因代码。与账户风险等级代码二者必输其一。 */
    private String riskReasonCode;
    /** 标识原因说明。标识原因为“其他”时必输。 */
    private String reasonDescription;

    /**
     * 发起方渠道。HTTP 调用时由请求头 X-Source-Channel 覆盖，服务内部直连时可显式设置。
     */
    private String channel;
    /** 交易媒介：CARD/卡 或 PASSBOOK/存折，用于卡折一体户校验。 */
    private String instrumentType;
    /** 操作员所属法人编号（对私账户不允许跨法人），实际接入时由会话信息带入。 */
    private String operatorLegalEntityId;
    /** 操作员所属机构编号（对公账户不允许跨机构），实际接入时由会话信息带入。 */
    private String operatorInstitutionId;
}
