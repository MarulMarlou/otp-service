package com.example.otp.service;

import java.io.FileWriter;
import java.io.IOException;

public class FileNotificationService implements NotificationService {
    @Override
    public  void sendCode(String filePath, String code) {
        try (FileWriter fw = new FileWriter(filePath, true)) {
            fw.write("Your OTP code: " + code + "\n");
        } catch (IOException e) {
            throw new RuntimeException("Failed to write OTP to file", e);
        }
    }
}