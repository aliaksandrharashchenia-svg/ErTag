package com.ertag.db.dao;

import com.ertag.model.ApiKey;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ApiKeyDao extends BaseDao {

    public List<ApiKey> findByProviderId(long providerId) throws SQLException {
        List<ApiKey> keys = new ArrayList<>();
        String sql = "SELECT * FROM api_key WHERE provider_id = ? ORDER BY id";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setLong(1, providerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    ApiKey key = new ApiKey();
                    key.setId(rs.getLong("id"));
                    key.setProviderId(rs.getLong("provider_id"));
                    key.setAlias(rs.getString("alias"));
                    key.setKeyValue(rs.getString("key_value"));
                    Date sqlDate = rs.getDate("expiry_date");
                    key.setExpiryDate(sqlDate != null ? sqlDate.toLocalDate() : null);
                    key.setComment(rs.getString("comment"));
                    keys.add(key);
                }
            }
        }
        return keys;
    }
}