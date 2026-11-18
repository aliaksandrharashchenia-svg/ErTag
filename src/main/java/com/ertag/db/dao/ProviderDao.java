package com.ertag.db.dao;

import com.ertag.model.Provider;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProviderDao extends BaseDao {

    public List<Provider> getAll() throws SQLException {
        List<Provider> providers = new ArrayList<>();
        String sql = "SELECT * FROM provider ORDER BY id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Provider p = new Provider();
                p.setId(rs.getLong("id"));
                p.setProviderName(rs.getString("provider_name"));
                p.setApiUrl(rs.getString("api_url"));
                p.setComment(rs.getString("comment"));
                providers.add(p);
            }
        }
        return providers;
    }

    public Provider findById(long id) throws SQLException {
        String sql = "SELECT * FROM provider WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setLong(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Provider p = new Provider();
                    p.setId(rs.getLong("id"));
                    p.setProviderName(rs.getString("provider_name"));
                    p.setApiUrl(rs.getString("api_url"));
                    p.setComment(rs.getString("comment"));
                    return p;
                }
            }
        }
        return null;
    }
}