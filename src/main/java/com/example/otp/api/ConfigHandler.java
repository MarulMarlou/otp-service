package com.example.otp.api;

import com.example.otp.model.OtpConfig;
import com.example.otp.dao.OtpConfigDao;
import com.example.otp.service.UserService;
import com.example.otp.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.util.Map;

public class ConfigHandler extends BaseHandler implements HttpHandler {
    private final OtpConfigDao configDao;
    private final UserService userService;

    public ConfigHandler(ObjectMapper mapper, OtpConfigDao configDao, UserService userService) {
        super(mapper);
        this.configDao = configDao;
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
                    OtpConfig cfg = configDao.load();
                    sendResponse(ex, 200, cfg);
                    break;
                case "PUT":
                    OtpConfig update = readBody(ex, OtpConfig.class);
                    configDao.update(update);
                    sendResponse(ex, 200, Map.of("status", "updated"));
                    break;
                default:
                    sendError(ex, 405, "Method Not Allowed");
            }
        } catch (Exception e) {
            sendError(ex, 400, e.getMessage());
        }
    }
}
