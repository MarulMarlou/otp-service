package com.example.otp.service;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

public class EmailNotificationService implements NotificationService {
    private final String username;
    private final String password;
    private final String fromEmail;
    private final Session session;

    public EmailNotificationService() {
        Properties props = new Properties();
        try {
            props.load(getClass().getClassLoader().getResourceAsStream("email.properties"));
        } catch (Exception e) {
            throw new RuntimeException("Failed to load email configuration", e);
        }
        this.username = props.getProperty("email.username");
        this.password = props.getProperty("email.password");
        this.fromEmail = props.getProperty("email.from");
        this.session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    @Override
    public void sendCode(String toEmail, String code) {
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(fromEmail));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(toEmail));
            message.setSubject("Your OTP Code");
            message.setText("Your verification code is: " + code);
            Transport.send(message);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
