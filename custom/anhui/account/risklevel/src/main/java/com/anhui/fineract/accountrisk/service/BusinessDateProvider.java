package com.anhui.fineract.accountrisk.service;

import java.time.LocalDate;

/**
 * 交易/业务日期（临时调整到期日校验基准）。
 */
public interface BusinessDateProvider {

    LocalDate today();
}
