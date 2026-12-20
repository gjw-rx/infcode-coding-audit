package com.anhui.fineract.accountrisk.repository.jdbc;

import com.anhui.fineract.accountrisk.domain.AccountRiskProfileRecord;
import com.anhui.fineract.accountrisk.repository.AccountRiskProfileRepository;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JdbcAccountRiskProfileRepository implements AccountRiskProfileRepository {

    private static final String SELECT_COLUMNS = "id, account_no, currency_code, account_sub_no, product_type_code, "
            + "base_risk_level_code, base_risk_reason_code, base_reason_description, current_risk_level_code, "
            + "current_risk_reason_code, current_reason_description, temporary_adjustment, temporary_expiry_date, "
            + "current_risk_limit_amount, accumulated_risk_amount, protective_stop_active, last_channel, last_updated_by, "
            + "last_updated_at";

    private static final RowMapper<AccountRiskProfileRecord> ROW_MAPPER = (rs, rowNum) -> AccountRiskProfileRecord.builder()
            .id(rs.getObject("id") == null ? null : rs.getLong("id")).accountNo(text(rs.getString("account_no")))
            .currencyCode(text(rs.getString("currency_code"))).accountSubNo(text(rs.getString("account_sub_no")))
            .productTypeCode(text(rs.getString("product_type_code"))).baseRiskLevelCode(emptyToNull(rs.getString("base_risk_level_code")))
            .baseRiskReasonCode(emptyToNull(rs.getString("base_risk_reason_code")))
            .baseReasonDescription(emptyToNull(rs.getString("base_reason_description")))
            .currentRiskLevelCode(emptyToNull(rs.getString("current_risk_level_code")))
            .currentRiskReasonCode(emptyToNull(rs.getString("current_risk_reason_code")))
            .currentReasonDescription(emptyToNull(rs.getString("current_reason_description")))
            .temporaryAdjustment(rs.getBoolean("temporary_adjustment")).temporaryExpiryDate(toLocalDate(rs.getDate("temporary_expiry_date")))
            .currentRiskLimitAmount(decimal(rs.getBigDecimal("current_risk_limit_amount")))
            .accumulatedRiskAmount(decimal(rs.getBigDecimal("accumulated_risk_amount")))
            .protectiveStopActive(rs.getBoolean("protective_stop_active")).lastChannel(emptyToNull(rs.getString("last_channel")))
            .lastUpdatedBy(emptyToNull(rs.getString("last_updated_by"))).lastUpdatedAt(toInstant(rs.getTimestamp("last_updated_at")))
            .build();

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public Optional<AccountRiskProfileRecord> findByAccountIdentity(String accountNo, String currencyCode, String accountSubNo,
            String productTypeCode) {
        String sql = "SELECT " + SELECT_COLUMNS + " FROM anhui_account_risk_profile WHERE account_no = :accountNo "
                + "AND currency_code = :currencyCode AND account_sub_no = :accountSubNo AND product_type_code = :productTypeCode";
        MapSqlParameterSource params = new MapSqlParameterSource().addValue("accountNo", accountNo)
                .addValue("currencyCode", currencyCode).addValue("accountSubNo", accountSubNo)
                .addValue("productTypeCode", productTypeCode);
        return jdbcTemplate.query(sql, params, rs -> rs.next() ? Optional.ofNullable(ROW_MAPPER.mapRow(rs, 0)) : Optional.empty());
    }

    @Override
    public void save(AccountRiskProfileRecord profile) {
        if (profile.getId() == null) {
            insert(profile);
        } else {
            update(profile);
        }
    }

    private void insert(AccountRiskProfileRecord profile) {
        String sql = "INSERT INTO anhui_account_risk_profile (account_no, currency_code, account_sub_no, product_type_code, "
                + "base_risk_level_code, base_risk_reason_code, base_reason_description, current_risk_level_code, "
                + "current_risk_reason_code, current_reason_description, temporary_adjustment, temporary_expiry_date, "
                + "current_risk_limit_amount, accumulated_risk_amount, protective_stop_active, last_channel, last_updated_by, "
                + "last_updated_at) VALUES (:accountNo, :currencyCode, :accountSubNo, :productTypeCode, :baseRiskLevelCode, "
                + ":baseRiskReasonCode, :baseReasonDescription, :currentRiskLevelCode, :currentRiskReasonCode, "
                + ":currentReasonDescription, :temporaryAdjustment, :temporaryExpiryDate, :currentRiskLimitAmount, "
                + ":accumulatedRiskAmount, :protectiveStopActive, :lastChannel, :lastUpdatedBy, :lastUpdatedAt)";
        jdbcTemplate.update(sql, params(profile));
    }

    private void update(AccountRiskProfileRecord profile) {
        String sql = "UPDATE anhui_account_risk_profile SET base_risk_level_code = :baseRiskLevelCode, "
                + "base_risk_reason_code = :baseRiskReasonCode, base_reason_description = :baseReasonDescription, "
                + "current_risk_level_code = :currentRiskLevelCode, current_risk_reason_code = :currentRiskReasonCode, "
                + "current_reason_description = :currentReasonDescription, temporary_adjustment = :temporaryAdjustment, "
                + "temporary_expiry_date = :temporaryExpiryDate, current_risk_limit_amount = :currentRiskLimitAmount, "
                + "accumulated_risk_amount = :accumulatedRiskAmount, protective_stop_active = :protectiveStopActive, "
                + "last_channel = :lastChannel, last_updated_by = :lastUpdatedBy, last_updated_at = :lastUpdatedAt WHERE id = :id";
        MapSqlParameterSource params = params(profile).addValue("id", profile.getId());
        jdbcTemplate.update(sql, params);
    }

    private static MapSqlParameterSource params(AccountRiskProfileRecord profile) {
        return new MapSqlParameterSource().addValue("accountNo", profile.getAccountNo())
                .addValue("currencyCode", profile.getCurrencyCode()).addValue("accountSubNo", profile.getAccountSubNo())
                .addValue("productTypeCode", profile.getProductTypeCode())
                .addValue("baseRiskLevelCode", profile.getBaseRiskLevelCode())
                .addValue("baseRiskReasonCode", profile.getBaseRiskReasonCode())
                .addValue("baseReasonDescription", profile.getBaseReasonDescription())
                .addValue("currentRiskLevelCode", profile.getCurrentRiskLevelCode())
                .addValue("currentRiskReasonCode", profile.getCurrentRiskReasonCode())
                .addValue("currentReasonDescription", profile.getCurrentReasonDescription())
                .addValue("temporaryAdjustment", profile.isTemporaryAdjustment())
                .addValue("temporaryExpiryDate", toSqlDate(profile.getTemporaryExpiryDate()))
                .addValue("currentRiskLimitAmount", decimal(profile.getCurrentRiskLimitAmount()))
                .addValue("accumulatedRiskAmount", decimal(profile.getAccumulatedRiskAmount()))
                .addValue("protectiveStopActive", profile.isProtectiveStopActive()).addValue("lastChannel", profile.getLastChannel())
                .addValue("lastUpdatedBy", profile.getLastUpdatedBy()).addValue("lastUpdatedAt", toTimestamp(profile.getLastUpdatedAt()));
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }

    private static String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private static BigDecimal decimal(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static Date toSqlDate(LocalDate date) {
        return date == null ? null : Date.valueOf(date);
    }

    private static LocalDate toLocalDate(Date date) {
        return date == null ? null : date.toLocalDate();
    }

    private static Timestamp toTimestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }

    private static Instant toInstant(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant();
    }
}
