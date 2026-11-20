package com.ertag.db.dao;

import com.ertag.model.Square;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

/**
 * DAO для работы с таблицей square.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-20
 */
@Repository
public class SquareDao {

    private final JdbcTemplate jdbcTemplate;

    public SquareDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Square> SQUARE_ROW_MAPPER = (rs, rowNum) -> {
        Square s = new Square();
        s.setId(rs.getLong("id"));
        s.setArtistName(rs.getString("artist_name"));
        s.setComment(rs.getString("comment"));

        long stageId = rs.getLong("processing_stage_id");
        if (!rs.wasNull()) {
            s.setProcessingStageId(stageId);
        }
        return s;
    };

    public List<Square> getAll() {
        String sql = "SELECT * FROM square ORDER BY artist_name";
        return jdbcTemplate.query(sql, SQUARE_ROW_MAPPER);
    }

    public void save(Square square) {
        String sql = "INSERT INTO square (artist_name, comment, processing_stage_id) VALUES (?, ?, ?)";

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, square.getArtistName());
            ps.setString(2, square.getComment());
            if (square.getProcessingStageId() != null) {
                ps.setLong(3, square.getProcessingStageId());
            } else {
                ps.setNull(3, java.sql.Types.BIGINT);
            }
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            square.setId(keyHolder.getKey().longValue());
        }
    }
}