package com.anhui.fineract.accountrisk.repository.jdbc;

import com.anhui.fineract.accountrisk.repository.AccountRiskLevelLimitRepository;
import java.math.BigDecimal;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JdbcAccountRiskLevelLimitRepository implements AccountRiskLevelLimitRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public Optional<BigDecimal> findLimitAmountByRiskLevelCode(String riskLevelCode) {
        String sql = "SELECT limit_amount FROM anhui_risk_level_limit WHERE risk_level_code = :riskLevelCode";
        MapSqlParameterSource params = new MapSqlParameterSource("riskLevelCode", riskLevelCode);
        return jdbcTemplate.query(sql, params, rs -> rs.next() ? Optional.ofNullable(rs.getBigDecimal("limit_amount")) : Optional.empty());
    }
}
