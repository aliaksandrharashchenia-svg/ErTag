package com.ertag.db.dao;

import com.ertag.model.AiModel;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ModelDao extends BaseDao {

    public List<AiModel> findByProviderId(long providerId) throws SQLException {
        List<AiModel> models = new ArrayList<>();
        String sql = "SELECT * FROM model WHERE provider_id = ? ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, providerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    AiModel model = new AiModel();
                    model.setId(rs.getLong("id"));
                    model.setProviderId(rs.getLong("provider_id"));
                    model.setModelName(rs.getString("model_name"));
                    model.setComment(rs.getString("comment"));
                    models.add(model);
                }
            }
        }
        return models;
    }
}