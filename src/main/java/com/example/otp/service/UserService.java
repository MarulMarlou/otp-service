package com.example.otp.service;

import com.example.otp.dao.UserDao;
import com.example.otp.model.User;
import com.example.otp.model.RegisterRequest;
import com.example.otp.util.JwtUtil;
import com.example.otp.util.PasswordEncoderUtil;

import java.sql.SQLException;
import java.util.Optional;

public class UserService {
    private final UserDao userDao = new UserDao();

    public void register(RegisterRequest req) throws SQLException {
        //Запретить второго админитратора
        if ("ADMIN".equalsIgnoreCase(req.getRole())) {
            Optional<User> existsAdmin = userDao.findAllNonAdmins().stream()
                    .filter(u -> u.getRole() == User.Role.ADMIN)
                    .findAny();
            if (existsAdmin.isPresent()) {
                throw new RuntimeException("Administrator already exists");
            }
        }

        User user = new User();
        user.setLogin(req.getLogin());
        user.setPasswordHash(PasswordEncoderUtil.hash(req.getPassword()));
        user.setRole(User.Role.valueOf(req.getRole()));
        userDao.create(user);
    }

    public String login(String login, String rawPassword) throws SQLException {
        User user =userDao.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));
        if (!PasswordEncoderUtil.matches(rawPassword, user.getPasswordHash())) {
            throw new RuntimeException("Invalid credentials");
        }
        return JwtUtil.generateToken(user);
    }

    public void deleteUser(int id) throws SQLException {
        userDao.deleteById(id);
    }
}