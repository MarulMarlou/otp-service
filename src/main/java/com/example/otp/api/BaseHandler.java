package com.example.otp.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;

import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

public abstract class BaseHandler {
    protected final ObjectMapper mapper;

    public BaseHandler(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    protected <T> T readBody(HttpExchange ex, Class<T> clazz) {
        try (InputStream is = ex.getRequestBody()) {
            return mapper.readValue(is, clazz);
        } catch (Exception e) {
            throw new RuntimeException("Failed to read request body", e);
        }
    }

    protected void sendResponse(HttpExchange ex, int status, Object resp) {
        try {
            byte[] bytes = mapper.writeValueAsBytes(resp);
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(status, bytes.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(bytes);
            }
        } catch (Exception e) {
            System.err.println("Failed to send response: " + e.getMessage());
            e.printStackTrace();
        }
    }

    protected void sendError(HttpExchange ex, int status, String message) {
        sendResponse(ex, status, Map.of("error", message));
    }

    protected String getAuthToken(HttpExchange ex) {
        String auth = ex.getRequestHeaders().getFirst("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7);
        }
        return null;
    }
}
