package com.online.pdai.service;

public interface EmailService {
    void sendOtpEmail(String toEmail, String otp);

    void sendWelcomeEmail(String toEmail, String userName);

    void sendPasswordChangedEmail(String toEmail);

    void sendProfileUpdatedEmail(String toEmail);
}
