package com.ertag.db.dao;

import com.ertag.model.AiModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ModelDao {

    private final JdbcTemplate jdbcTemplate;

    public ModelDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<AiModel> MODEL_ROW_MAPPER = (rs, rowNum) -> {
        AiModel model = new AiModel();
        model.setId(rs.getLong("id"));
        model.setProviderId(rs.getLong("provider_id"));
        model.setModelName(rs.getString("model_name"));
        model.setComment(rs.getString("comment"));
        return model;
    };

    public List<AiModel> findByProviderId(long providerId) {
        String sql = "SELECT * FROM model WHERE provider_id = ? ORDER BY id";
        return jdbcTemplate.query(sql, MODEL_ROW_MAPPER, providerId);
    }
}