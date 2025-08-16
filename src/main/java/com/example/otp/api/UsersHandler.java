package com.example.otp.api;

import com.example.otp.dao.UserDao;
import com.example.otp.model.User;
import com.example.otp.service.UserService;
import com.example.otp.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class UsersHandler extends BaseHandler implements HttpHandler {
    private final UserDao userDao;
    private final UserService userService;

    public UsersHandler(ObjectMapper mapper, UserDao userDao, UserService userService) {
        super(mapper);
        this.userDao = userDao;
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange ex) {
        try {
            String token = getAuthToken(ex);
            Claims claims = JwtUtil.parseToken(token).getBody();
            if (!"ADMIN".equals(claims.get("role", String.class))) {
                sendError(ex, 403, "Forbidden");
                return;
            }
            switch (ex.getRequestMethod()) {
                case "GET":
                    List<User> users = userDao.findAllNonAdmins();
                    sendResponse(ex, 200, users);
                    break;
                case "DELETE":
                    String path = ex.getRequestURI().getPath();
                    String[] parts = path.split("/");
                    int userId = Integer.parseInt(parts[parts.length-1]);
                    userService.deleteUser(userId);
                    sendResponse(ex, 200, Map.of("status", "deleted"));
                    break;
                default:
                    sendError(ex, 405, "Method Not Allowed");
            }
        } catch (Exception e) {
            sendError(ex, 400, e.getMessage());
        }
    }
}
