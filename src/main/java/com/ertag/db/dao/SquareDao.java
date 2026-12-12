package com.ertag.db.dao;

import com.ertag.model.Square;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

/**
 * DAO для работы с таблицей square.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-12
 */

@Repository
public class SquareDao {
    private final JdbcTemplate jdbcTemplate;

    public SquareDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Square> MAPPER = (rs, rowNum) -> {
        Square s = new Square();
        s.setId(rs.getLong("id"));
        s.setName(rs.getString("name"));
        s.setDescription(rs.getString("description"));
        Timestamp created = rs.getTimestamp("created_at");
        s.setCreatedAt(created != null ? created.toLocalDateTime() : null);
        Timestamp closed = rs.getTimestamp("closed_at");
        s.setClosedAt(closed != null ? closed.toLocalDateTime() : null);
        return s;
    };

    public List<Square> getAll() {
        return jdbcTemplate.query("SELECT * FROM square ORDER BY name", MAPPER);
    }

    public List<Square> getActive() {
        return jdbcTemplate.query("SELECT * FROM square WHERE closed_at IS NULL ORDER BY name", MAPPER);
    }

    public void save(Square square) {
        String sql = "INSERT INTO square (name, description) VALUES (?, ?)";
        jdbcTemplate.update(sql, square.getName(), square.getDescription());
    }
}