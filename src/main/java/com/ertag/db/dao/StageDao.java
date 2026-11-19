package com.ertag.db.dao;

import com.ertag.model.Stage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO для работы с таблицей stage.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-19
 */
public class StageDao extends BaseDao {

    public List<Stage> getAll() throws SQLException {
        List<Stage> stages = new ArrayList<>();
        String sql = "SELECT * FROM stage ORDER BY id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Stage s = new Stage();
                s.setId(rs.getLong("id"));
                s.setName(rs.getString("name"));
                s.setDescription(rs.getString("description"));
                stages.add(s);
            }
        }
        return stages;
    }

    public Stage findByName(String name) throws SQLException {
        String sql = "SELECT * FROM stage WHERE name = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Stage s = new Stage();
                    s.setId(rs.getLong("id"));
                    s.setName(rs.getString("name"));
                    s.setDescription(rs.getString("description"));
                    return s;
                }
            }
        }
        return null;
    }

    public void save(Stage stage) throws SQLException {
        String sql = "INSERT INTO stage (name, description) VALUES (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, stage.getName());
            pstmt.setString(2, stage.getDescription());
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    stage.setId(keys.getLong(1));
                }
            }
        }
    }
}