package com.example.otp.api;

import com.example.otp.service.OtpExpireScheduler;
import com.example.otp.dao.OtpCodeDao;
import com.example.otp.config.AppConfig;
import com.example.otp.service.UserService;
import com.example.otp.service.OtpService;
import com.example.otp.dao.UserDao;
import com.example.otp.dao.OtpConfigDao;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

public class ApiServer {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(AppConfig.get("server.port", "8080"));
        HttpServer server =HttpServer.create(new InetSocketAddress(port), 0);

        ObjectMapper mapper = new ObjectMapper();
        UserService userService = new UserService();
        OtpService otpService = new OtpService();

        //Auth
        server.createContext("/api/auth/register", new RegisterHandler(mapper, userService));
        server.createContext("/api/auth/login", new LoginHandler(mapper, userService));

        // Admin
        server.createContext("/api/admin/config", new ConfigHandler(mapper, new OtpConfigDao(), userService));
        server.createContext("/api/admin/users", new UsersHandler(mapper, new UserDao(), userService));

        // OTP
        server.createContext("/api/otp/generate", new GenerateOtpHandler(mapper, otpService));
        server.createContext("/api/otp/validate", new ValidateOtpHandler(mapper, otpService));

        // Пул потоков
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();

        long interval = Long.parseLong(AppConfig.get("scheduler.expire-check-interval-seconds"));
        new OtpExpireScheduler(new OtpCodeDao()).start(interval);

        System.out.println("Server started on port " + port);
    }
}