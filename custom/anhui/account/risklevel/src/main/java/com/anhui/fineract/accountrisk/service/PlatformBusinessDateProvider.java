package com.anhui.fineract.accountrisk.service;

import java.time.LocalDate;
import org.apache.fineract.infrastructure.core.service.ThreadLocalContextUtil;
import org.springframework.stereotype.Component;

@Component
public class PlatformBusinessDateProvider implements BusinessDateProvider {

    @Override
    public LocalDate today() {
        try {
            LocalDate businessDate = ThreadLocalContextUtil.getBusinessDate();
            return businessDate != null ? businessDate : LocalDate.now();
        } catch (RuntimeException ex) {
            // 业务日期上下文尚未初始化（例如单元测试或内部直连调用）时退回到系统当前日期。
            return LocalDate.now();
        }
    }
}
