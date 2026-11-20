package com.ertag.db.dao;

import com.ertag.model.ApiKey;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ApiKeyDao {

    private final JdbcTemplate jdbcTemplate;

    public ApiKeyDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<ApiKey> API_KEY_ROW_MAPPER = (rs, rowNum) -> {
        ApiKey key = new ApiKey();
        key.setId(rs.getLong("id"));
        key.setProviderId(rs.getLong("provider_id"));
        key.setAlias(rs.getString("alias"));
        key.setKeyValue(rs.getString("key_value"));
        java.sql.Date sqlDate = rs.getDate("expiry_date");
        key.setExpiryDate(sqlDate != null ? sqlDate.toLocalDate() : null);
        key.setComment(rs.getString("comment"));
        return key;
    };

    public List<ApiKey> findByProviderId(long providerId) {
        String sql = "SELECT * FROM api_key WHERE provider_id = ? ORDER BY id";
        return jdbcTemplate.query(sql, API_KEY_ROW_MAPPER, providerId);
    }
}