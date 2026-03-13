package com.online.pdai.service.impl;

import java.util.concurrent.TimeUnit;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.online.pdai.service.PasswordResetOtpService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PasswordResetOtpServiceImpl implements PasswordResetOtpService {
    private static final String OTP_PREFIX = "password_reset_otp:";

    private final RedisTemplate<Object, Object> redisTemplate;

    @Override
    public void saveOtp(String email, String otp, long expirationMinutes) {
        String key = OTP_PREFIX + email;
        redisTemplate.opsForValue().set(key, otp, expirationMinutes, TimeUnit.MINUTES);
    }

    @Override
    public boolean verifyOtp(String email, String otp) {
        String key = OTP_PREFIX + email;
        String storedOtp = (String) redisTemplate.opsForValue().get(key);
        return storedOtp != null && storedOtp.equals(otp);
    }

    @Override
    public void deleteOtp(String email) {
        String key = OTP_PREFIX + email;
        redisTemplate.delete(key);
    }
}
