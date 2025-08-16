package com.example.otp.api;

import com.example.otp.model.RegisterRequest;
import com.example.otp.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.util.Map;

public class RegisterHandler extends BaseHandler implements HttpHandler {
    private final UserService userService;

    public RegisterHandler(ObjectMapper mapper, UserService userService) {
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
            RegisterRequest req = readBody(ex, RegisterRequest.class);
            userService.register(req);
            sendResponse(ex, 201, Map.of("status", "user registered"));
        } catch (Exception e) {
            sendError(ex, 400, e.getMessage());
        }
    }
}
