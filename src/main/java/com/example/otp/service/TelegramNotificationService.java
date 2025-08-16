package com.example.otp.service;

import com.example.otp.config.AppConfig;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.spec.ECField;

public class TelegramNotificationService implements NotificationService {
    private static final Logger logger = LogManager.getLogger(TelegramNotificationService.class);

    private final String botToken = AppConfig.get("telegram.bot.token");
    private final String chatId = AppConfig.get("telegram.chat.id");
    private final String apiUrl = "https://api.telegram.org/bot" + botToken + "/sendMessage";

    @Override
    public void sendCode(String destinationUsername, String code) {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            String text = URLEncoder.encode("Your OTP code: " + code, StandardCharsets.UTF_8);
            URIBuilder uri = new URIBuilder(apiUrl);
            uri.addParameter("chat_id", chatId);
            uri.addParameter("text", text);
            HttpGet get = new HttpGet(uri.build());
            try (CloseableHttpResponse resp = client.execute(get)) {
                int status = resp.getStatusLine().getStatusCode();
                if (status == 200) {
                    logger.info("Telegram message sent: {}", code);
                } else {
                    logger.error("Telegram API error, status {}", status);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Telegram send error", e);
        }
    }
}