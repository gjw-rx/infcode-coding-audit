package com.anhui.fineract.accountrisk.repository.jdbc;

import com.anhui.fineract.accountrisk.domain.AccountRiskHistoryRecord;
import com.anhui.fineract.accountrisk.repository.AccountRiskHistoryRepository;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JdbcAccountRiskHistoryRepository implements AccountRiskHistoryRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public void save(AccountRiskHistoryRecord history) {
        String sql = "INSERT INTO anhui_account_risk_history (account_no, currency_code, account_sub_no, product_type_code, "
                + "change_type, before_risk_level_code, before_risk_reason_code, before_reason_description, "
                + "before_temporary_adjustment, before_temporary_expiry_date, before_risk_limit_amount, after_risk_level_code, "
                + "after_risk_reason_code, after_reason_description, after_temporary_adjustment, after_temporary_expiry_date, "
                + "after_risk_limit_amount, channel, operator, business_date, changed_at) VALUES (:accountNo, :currencyCode, "
                + ":accountSubNo, :productTypeCode, :changeType, :beforeRiskLevelCode, :beforeRiskReasonCode, "
                + ":beforeReasonDescription, :beforeTemporaryAdjustment, :beforeTemporaryExpiryDate, :beforeRiskLimitAmount, "
                + ":afterRiskLevelCode, :afterRiskReasonCode, :afterReasonDescription, :afterTemporaryAdjustment, "
                + ":afterTemporaryExpiryDate, :afterRiskLimitAmount, :channel, :operator, :businessDate, :changedAt)";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("accountNo", history.getAccountNo())
                .addValue("currencyCode", history.getCurrencyCode()).addValue("accountSubNo", history.getAccountSubNo())
                .addValue("productTypeCode", history.getProductTypeCode()).addValue("changeType", history.getChangeType())
                .addValue("beforeRiskLevelCode", history.getBeforeRiskLevelCode())
                .addValue("beforeRiskReasonCode", history.getBeforeRiskReasonCode())
                .addValue("beforeReasonDescription", history.getBeforeReasonDescription())
                .addValue("beforeTemporaryAdjustment", history.isBeforeTemporaryAdjustment())
                .addValue("beforeTemporaryExpiryDate", toSqlDate(history.getBeforeTemporaryExpiryDate()))
                .addValue("beforeRiskLimitAmount", decimal(history.getBeforeRiskLimitAmount()))
                .addValue("afterRiskLevelCode", history.getAfterRiskLevelCode())
                .addValue("afterRiskReasonCode", history.getAfterRiskReasonCode())
                .addValue("afterReasonDescription", history.getAfterReasonDescription())
                .addValue("afterTemporaryAdjustment", history.isAfterTemporaryAdjustment())
                .addValue("afterTemporaryExpiryDate", toSqlDate(history.getAfterTemporaryExpiryDate()))
                .addValue("afterRiskLimitAmount", decimal(history.getAfterRiskLimitAmount()))
                .addValue("channel", history.getChannel()).addValue("operator", history.getOperator())
                .addValue("businessDate", toSqlDate(history.getBusinessDate()))
                .addValue("changedAt", toTimestamp(history.getChangedAt()));
        jdbcTemplate.update(sql, params);
    }

    private static BigDecimal decimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static Date toSqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    private static Timestamp toTimestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }
}
