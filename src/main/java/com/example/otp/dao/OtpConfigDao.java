package com.example.otp.dao;

import com.example.otp.model.OtpConfig;
import com.example.otp.util.JdbcConnectionManager;

import java.sql.*;

public class OtpConfigDao {
    public OtpConfig load() throws SQLException {
        String sql = "SELECT id,code_length,ttl_seconds FROM otp_config WHERE id=1";
        try (Connection c = JdbcConnectionManager.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            if (rs.next()) {
                OtpConfig cfg = new OtpConfig();
                cfg.setId(rs.getInt("id"));
                cfg.setCodeLength(rs.getInt("code_length"));
                cfg.setTtlSeconds(rs.getInt("ttl_seconds"));
                return cfg;
            }
            throw new SQLException("OtpConfig not found");
        }
    }

    public void update(OtpConfig cfg) throws SQLException {
        String sql = "UPDATE otp_config SET code_length=?,ttl_seconds=? WHERE id=1";
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, cfg.getCodeLength());
            ps.setInt(2, cfg.getTtlSeconds());
            ps.executeUpdate();
        }
    }
}
