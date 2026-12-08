package com.ertag.db.dao;

import com.ertag.model.SquareStage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DAO для работы с таблицей square_stage.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-08
 */

@Repository
public class SquareStageDao {
    private final JdbcTemplate jdbcTemplate;

    public SquareStageDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<SquareStage> MAPPER = (rs, rowNum) -> {
        SquareStage s = new SquareStage();
        s.setId(rs.getLong("id"));
        s.setSquareId(rs.getLong("square_id"));
        s.setStageId(rs.getLong("stage_id"));
        s.setName(rs.getString("name"));
        s.setDescription(rs.getString("description"));
        s.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return s;
    };

    public List<SquareStage> findBySquareId(long squareId) {
        return jdbcTemplate.query("SELECT * FROM square_stage WHERE square_id = ? ORDER BY id", MAPPER, squareId);
    }

    public void save(SquareStage stage) {
        String sql = "INSERT INTO square_stage (id, square_id, stage_id, name, description) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, stage.getId(), stage.getSquareId(), stage.getStageId(), stage.getName(), stage.getDescription());
    }
}