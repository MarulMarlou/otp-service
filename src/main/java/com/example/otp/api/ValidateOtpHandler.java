package com.example.otp.api;

import com.example.otp.model.ValidateOtpRequest;
import com.example.otp.service.OtpService;
import com.example.otp.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.util.Map;

public class ValidateOtpHandler extends BaseHandler implements HttpHandler {
    private final OtpService otpService;

    public ValidateOtpHandler(ObjectMapper mapper, OtpService otpService) {
        super(mapper);
        this.otpService = otpService;
    }

    @Override
    public void handle(HttpExchange ex) {
        try {
            if (!"POST".equals(ex.getRequestMethod())) {
                sendError(ex, 405, "Method Not Allowed");
                return;
            }
            String token = getAuthToken(ex);
            Claims claims = JwtUtil.parseToken(token).getBody();
            if (!"USER".equals(claims.get("role", String.class))) {
                sendError(ex, 403, "Forbidden");
                return;
            }
            ValidateOtpRequest req = readBody(ex, ValidateOtpRequest.class);
            boolean valid = otpService.validate(req);
            if (valid) {
                sendResponse(ex, 200, Map.of("status", "valid"));
            } else {
                sendError(ex, 400, "Invalid or expired code");
            }
        } catch (Exception e) {
            sendError(ex, 400, e.getMessage());
        }
    }
}
