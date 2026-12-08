package com.ertag.db.dao;

import com.ertag.model.SquareDirectory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;



@Repository
public class SquareDirectoryDao {
    private final JdbcTemplate jdbcTemplate;

    public SquareDirectoryDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<SquareDirectory> MAPPER = (rs, rowNum) -> {
        SquareDirectory d = new SquareDirectory();
        d.setId(rs.getLong("id"));
        d.setSquareId(rs.getLong("square_id"));
        d.setName(rs.getString("name"));
        d.setDescription(rs.getString("description"));
        d.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return d;
    };

    public List<SquareDirectory> findBySquareId(long squareId) {
        return jdbcTemplate.query("SELECT * FROM square_directory WHERE square_id = ? ORDER BY id", MAPPER, squareId);
    }

    public void save(SquareDirectory dir) {
        String sql = "INSERT INTO square_directory (id, square_id, name, description) VALUES (?, ?, ?, ?)";
        jdbcTemplate.update(sql, dir.getId(), dir.getSquareId(), dir.getName(), dir.getDescription());
    }
}