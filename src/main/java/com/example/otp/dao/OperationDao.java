package com.example.otp.dao;

import com.example.otp.model.Operation;
import com.example.otp.util.JdbcConnectionManager;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class OperationDao {
    public void create(Operation op) throws SQLException {
        String sql = "INSERT INTO operations(id, description) VALUES (?, ?)";
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, op.getId());
            ps.setString(2, op.getDescription());
            ps.executeUpdate();
        }
    }
}
