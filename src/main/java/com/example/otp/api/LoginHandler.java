package com.example.otp.api;

import com.example.otp.model.LoginRequest;
import com.example.otp.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.util.Map;

public class LoginHandler extends BaseHandler implements HttpHandler {
    private final UserService userService;

    public LoginHandler(ObjectMapper mapper, UserService userService) {
        super(mapper);
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange ex) {
        try {
            if (!"POST".equals(ex.getRequestMethod())) {
                sendError(ex, 405, "Method Not Allowed");
                return;
            }
            LoginRequest req = readBody(ex, LoginRequest.class);
            String token = userService.login(req.getLogin(), req.getPassword());
            sendResponse(ex, 200, Map.of("token", token));
        } catch (Exception e) {
            sendError(ex, 401, e.getMessage());
        }
    }
}
