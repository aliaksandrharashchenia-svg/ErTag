package com.ertag.db.dao;

import com.ertag.model.Square;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * DAO для работы с таблицей square.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-08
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
        s.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return s;
    };

    public List<Square> getAll() {
        return jdbcTemplate.query("SELECT * FROM square ORDER BY name", MAPPER);
    }

    public void save(Square square) {
        String sql = "INSERT INTO square (id, name, description) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, square.getId(), square.getName(), square.getDescription());
    }

    public void delete(long id) {
        String sql = "DELETE FROM square WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}