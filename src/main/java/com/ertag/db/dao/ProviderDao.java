package com.ertag.db.dao;

import com.ertag.model.Provider;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DAO для работы с таблицей provider.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-20
 */
@Repository
public class ProviderDao {

    private final JdbcTemplate jdbcTemplate;

    public ProviderDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Provider> PROVIDER_ROW_MAPPER = (rs, rowNum) -> {
        Provider p = new Provider();
        p.setId(rs.getLong("id"));
        p.setProviderName(rs.getString("provider_name"));
        p.setApiUrl(rs.getString("api_url"));
        p.setComment(rs.getString("comment"));
        return p;
    };

    public List<Provider> getAll() {
        String sql = "SELECT * FROM provider ORDER BY id";
        return jdbcTemplate.query(sql, PROVIDER_ROW_MAPPER);
    }

    public Provider findById(long id) {
        String sql = "SELECT * FROM provider WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, PROVIDER_ROW_MAPPER, id);
    }
}