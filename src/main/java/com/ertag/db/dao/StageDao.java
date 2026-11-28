package com.ertag.db.dao;

import com.ertag.model.Stage;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/**
 * DAO для работы с таблицей stage.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-20
 */
@Repository
public class StageDao {

    private final JdbcTemplate jdbcTemplate;

    public StageDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Stage> STAGE_ROW_MAPPER = (rs, rowNum) -> {
        Stage s = new Stage();
        s.setId(rs.getLong("id"));
        s.setName(rs.getString("name"));
        s.setDescription(rs.getString("description"));
        return s;
    };

    public List<Stage> getAll() {
        String sql = "SELECT * FROM stage ORDER BY id";
        return jdbcTemplate.query(sql, STAGE_ROW_MAPPER);
    }

    public void save(Stage stage) {
        String sql = "INSERT INTO stage (name, description) VALUES (?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, stage.getName());
            ps.setString(2, stage.getDescription());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            stage.setId(keyHolder.getKey().longValue());
        }
    }

    public void update(Stage stage) {
        String sql = "UPDATE stage SET name = ?, description = ? WHERE id = ?";
        jdbcTemplate.update(sql, stage.getName(), stage.getDescription(), stage.getId());
    }

    public void delete(long id) {
        String sql = "DELETE FROM stage WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    /**
     * Проверяет, есть ли записи в таблице square, ссылающиеся на этот этап.
     */
    public boolean isUsedInSquares(long stageId) {
        String sql = "SELECT COUNT(*) FROM square WHERE processing_stage_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, stageId);
        return count != null && count > 0;
    }
}