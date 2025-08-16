package com.example.otp.dao;

import com.example.otp.model.OtpCode;
import com.example.otp.util.JdbcConnectionManager;
import org.postgresql.util.PGobject;

import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class OtpCodeDao {
    public void create(OtpCode code) throws SQLException {
        String sql = "INSERT INTO otp_codes(operation_id, user_id, code, created_at, expires_at, status) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setObject(1, code.getOperationId());
            ps.setInt(2, code.getUserId());
            ps.setString(3, code.getCode());
            ps.setTimestamp(4, Timestamp.from(code.getCreatedAt()));
            ps.setTimestamp(5, Timestamp.from(code.getExpiresAt()));

            PGobject pgStatus = new PGobject();
            pgStatus.setType("otp_status");
            pgStatus.setValue(code.getStatus().name());
            ps.setObject(6, pgStatus);

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    code.setId(rs.getInt(1));
                }
            }
        }
    }

    public Optional<OtpCode> findActiveByOperation(UUID operationId) throws SQLException {
        String sql = "SELECT * FROM otp_codes WHERE operation_id=? AND status='ACTIVE'";
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setObject(1, operationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    OtpCode oc = mapRow(rs);
                    return Optional.of(oc);
                }
                return Optional.empty();
            }
        }
    }

    public void updateStatus(int id, OtpCode.Status status) throws SQLException {
        String sql = "UPDATE otp_codes SET status = ? WHERE id = ?";
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            org.postgresql.util.PGobject pgStatus = new org.postgresql.util.PGobject();
            pgStatus.setType("otp_status");
            pgStatus.setValue(status.name());
            ps.setObject(1, pgStatus);

            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }


    public List<OtpCode> findAllExpired(Instant now) throws SQLException {
        String sql = "SELECT * FROM otp_codes WHERE status='ACTIVE' AND expires_at<?";
        List<OtpCode> list = new ArrayList<>();
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.from(now));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private OtpCode mapRow(ResultSet rs) throws SQLException {
        OtpCode oc = new OtpCode();
        oc.setId(rs.getInt("id"));
        oc.setOperationId((UUID) rs.getObject("operation_id"));
        oc.setUserId(rs.getInt("user_id"));
        oc.setCode(rs.getString("code"));
        oc.setCreatedAt(rs.getTimestamp("created_at").toInstant());
        oc.setExpiresAt(rs.getTimestamp("expires_at").toInstant());
        oc.setStatus(OtpCode.Status.valueOf(rs.getString("status")));
        return oc;
    }
}
