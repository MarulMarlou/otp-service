package com.example.otp.service;

import com.example.otp.dao.OperationDao;
import com.example.otp.dao.OtpCodeDao;
import com.example.otp.dao.OtpConfigDao;
import com.example.otp.dao.UserDao;
import com.example.otp.model.*;

import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.Instant;
import java.util.*;

public class OtpService {
    private final OtpConfigDao configDao = new OtpConfigDao();
    private final OtpCodeDao codeDao = new OtpCodeDao();
    private final UserDao userDao = new UserDao();

    // Каналы рассылки
    private final EmailNotificationService emailService = new EmailNotificationService();
    private final SmsNotificationService smsService = new SmsNotificationService();
    private final TelegramNotificationService telegramService = new TelegramNotificationService();
    private final FileNotificationService fileService = new FileNotificationService();

    public void generateAndSend(GenerateOtpRequest req, String senderUsername) throws Exception {
        // Проверка, что пользователь существует
        int userId = userDao.findByLogin(senderUsername)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();

        // Загрузка конфигурации
        OtpConfig cfg = configDao.load();
        // Генерация случайного числового кода
        String code = generateNumericCode(cfg.getCodeLength());

        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(cfg.getTtlSeconds());

        // Сохраняем операцию (если нужна таблица operations)
        // operationsDao.create(new Operation(req.getOperationId(), req.getDescription()));

        OperationDao operationDao = new OperationDao();
        Operation op = new Operation(req.getOperationId(), req.getDescription());
        operationDao.create(op);

        // Сохраняем OTP-код
        OtpCode otp = new OtpCode(req.getOperationId(), userId, code, now, expiresAt, OtpCode.Status.ACTIVE);
        codeDao.create(otp);

        // Отправка по каналам
        for (String channel : req.getChannels()) {
            switch (channel.toUpperCase()) {
                case "EMAIL":
                    emailService.sendCode(req.getEmail(), code);
                    break;
                case "SMS":
                    smsService.sendCode(req.getPhoneNumber(), code);
                    break;
                case "TELEGRAM":
                    telegramService.sendCode(req.getTelegramUsername(), code);
                    break;
                case "FILE":
                    fileService.sendCode("otp_codes.txt", code);
                    break;
                default:
                    throw new IllegalArgumentException("Unknown channel: " + channel);
            }
        }
    }

    public boolean validate(ValidateOtpRequest req) throws SQLException {
        Optional<OtpCode> active = codeDao.findActiveByOperation(req.getOperationId());
        if (active.isEmpty()) return false;

        OtpCode otp = active.get();
        if (otp.getExpiresAt().isBefore(Instant.now())) {
            codeDao.updateStatus(otp.getId(), OtpCode.Status.EXPIRED);
            return false;
        }
        if (!otp.getCode().equals(req.getCode())) {
            return false;
        }
        codeDao.updateStatus(otp.getId(), OtpCode.Status.USED);
        return true;
    }

    private String generateNumericCode(int length) {
        Random rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(rnd.nextInt(10));
        }
        return sb.toString();
    }
}
