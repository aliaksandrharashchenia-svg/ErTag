package com.ertag.db.dao;

import com.ertag.model.Square;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO для работы с таблицей square.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-19
 */
public class SquareDao extends BaseDao {

    public List<Square> getAll() throws SQLException {
        List<Square> squares = new ArrayList<>();
        String sql = "SELECT * FROM square ORDER BY artist_name";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Square s = new Square();
                s.setId(rs.getLong("id"));
                s.setArtistName(rs.getString("artist_name"));
                s.setComment(rs.getString("comment"));
                squares.add(s);
            }
        }
        return squares;
    }

    public void save(Square square) throws SQLException {
        String sql = "INSERT INTO square (artist_name, comment) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, square.getArtistName());
            pstmt.setString(2, square.getComment());
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    square.setId(keys.getLong(1));
                }
            }
        }
    }
}