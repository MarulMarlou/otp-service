package com.example.otp.service;

public interface NotificationService {
    void sendCode(String destination, String code);
}