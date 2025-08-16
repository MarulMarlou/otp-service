package com.example.otp.dao;

import com.example.otp.model.User;
import com.example.otp.util.JdbcConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserDao {
    public void create(User user) throws SQLException {
        String sql = "INSERT INTO users(login, password_hash, role) VALUES (?,?,?)";
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getLogin());
            ps.setString(2, user.getPasswordHash());

            org.postgresql.util.PGobject pgRole = new org.postgresql.util.PGobject();
            pgRole.setType("user_role");
            pgRole.setValue(user.getRole().name());
            ps.setObject(3, pgRole);

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
        }
    }


    public Optional<User> findByLogin(String login) throws SQLException {
        String sql = "SELECT id,login,password_hash,role FROM users WHERE login=?";
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setLogin(rs.getString("login"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    u.setRole(User.Role.valueOf(rs.getString("role")));
                    return Optional.of(u);
                }
                return Optional.empty();
            }
        }
    }

    public List<User> findAllNonAdmins() throws SQLException {
        String sql = "SELECT id,login,password_hash,role FROM users WHERE role='USER'";
        List<User> list = new ArrayList<>();
        try (Connection c = JdbcConnectionManager.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setLogin(rs.getString("login"));
                u.setPasswordHash(rs.getString("password_hash"));
                u.setRole(User.Role.valueOf(rs.getString("role")));
                list.add(u);
            }
        }
        return list;
    }

    public void deleteById(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id=?";
        try (Connection c = JdbcConnectionManager.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
