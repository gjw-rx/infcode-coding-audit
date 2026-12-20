package com.anhui.fineract.accountrisk.repository.jdbc;

import com.anhui.fineract.accountrisk.domain.AccountRiskAccountClass;
import com.anhui.fineract.accountrisk.domain.AccountRiskAccountView;
import com.anhui.fineract.accountrisk.domain.AccountRiskOwnership;
import com.anhui.fineract.accountrisk.repository.AccountRiskAccountRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class JdbcAccountRiskAccountRepository implements AccountRiskAccountRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    @Override
    public List<AccountRiskAccountView> findByAccountIdentity(String accountNo, String currencyCode, String accountSubNo,
            String productTypeCode) {
        StringBuilder sql = new StringBuilder("SELECT account_no, currency_code, account_sub_no, product_type_code, active, "
                + "demand_deposit, ownership, account_class, card_passbook_combined, supplementary_card, legal_entity_id, "
                + "institution_id FROM anhui_account_risk_account WHERE account_no = :accountNo");
        MapSqlParameterSource params = new MapSqlParameterSource("accountNo", accountNo);
        appendOptionalFilter(sql, params, "currency_code", "currencyCode", currencyCode);
        appendOptionalFilter(sql, params, "account_sub_no", "accountSubNo", accountSubNo);
        appendOptionalFilter(sql, params, "product_type_code", "productTypeCode", productTypeCode);

        return jdbcTemplate.query(sql.toString(), params, (rs, rowNum) -> new AccountRiskAccountView(
                text(rs.getString("account_no")), text(rs.getString("currency_code")), text(rs.getString("account_sub_no")),
                text(rs.getString("product_type_code")), rs.getBoolean("active"), rs.getBoolean("demand_deposit"),
                AccountRiskOwnership.fromValue(rs.getString("ownership")),
                AccountRiskAccountClass.fromValue(rs.getString("account_class")), rs.getBoolean("card_passbook_combined"),
                rs.getBoolean("supplementary_card"), text(rs.getString("legal_entity_id")), text(rs.getString("institution_id"))));
    }

    private static void appendOptionalFilter(StringBuilder sql, MapSqlParameterSource params, String column, String paramName,
            String value) {
        if (value != null && !value.isBlank()) {
            sql.append(" AND ").append(column).append(" = :").append(paramName);
            params.addValue(paramName, value.trim());
        }
    }

    private static String text(String value) {
        return value == null ? "" : value;
    }
}
