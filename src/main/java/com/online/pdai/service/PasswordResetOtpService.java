package com.online.pdai.service;

public interface PasswordResetOtpService {
    void saveOtp(String email, String otp, long expirationMinutes);

    boolean verifyOtp(String email, String otp);

    void deleteOtp(String email);
}
