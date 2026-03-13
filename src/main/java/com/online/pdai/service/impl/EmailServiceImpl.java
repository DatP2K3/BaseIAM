package com.online.pdai.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import com.online.pdai.exception.PDAIError;
import com.online.pdai.exception.PDAIException;
import com.online.pdai.service.EmailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {
    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.name:PDAI}")
    private String appName;

    /**
     * Gửi email OTP cho quên mật khẩu
     */
    @Override
    public void sendOtpEmail(String toEmail, String otp) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("otp", otp);
        variables.put("appName", appName);
        variables.put("expirationMinutes", 5);

        sendHtmlEmail(toEmail, "Mã OTP Đặt Lại Mật Khẩu - " + appName, "email-otp", variables);
    }

    /**
     * Gửi email chào mừng đăng ký thành công
     */
    @Override
    public void sendWelcomeEmail(String toEmail, String userName) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("userName", userName);
        variables.put("appName", appName);

        sendHtmlEmail(toEmail, "Chào Mừng Đến Với " + appName, "email-welcome", variables);
    }

    /**
     * Gửi email thông báo đã đổi mật khẩu thành công
     */
    @Override
    public void sendPasswordChangedEmail(String toEmail) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("appName", appName);

        sendHtmlEmail(toEmail, "Mật Khẩu Đã Được Thay Đổi - " + appName, "email-password-changed", variables);
    }

    /**
     * Gửi email thông báo cập nhật thông tin thành công
     */
    @Override
    public void sendProfileUpdatedEmail(String toEmail) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("appName", appName);

        sendHtmlEmail(toEmail, "Thông Tin Đã Được Cập Nhật - " + appName, "email-profile-updated", variables);
    }

    /**
     * Method private để gửi HTML email với Thymeleaf template
     */
    private void sendHtmlEmail(String toEmail, String subject, String templateName, Map<String, Object> variables) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message, MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED, StandardCharsets.UTF_8.name());

            // Set email properties
            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);

            // Process template with Thymeleaf
            Context context = new Context();
            context.setVariables(variables);
            String htmlContent = templateEngine.process(templateName, context);
            helper.setText(htmlContent, true);

            // Send email
            mailSender.send(message);

            log.info("Email sent successfully to: {} with template: {}", toEmail, templateName);

        } catch (MessagingException e) {
            log.error("Failed to send email to: {} with template: {}", toEmail, templateName, e);
            throw new PDAIException(PDAIError.CANT_NOT_SEND_EMAIL);
        } catch (MailException e) {
            log.error("Mail service error when sending to: {}", toEmail, e);
            throw new PDAIException(PDAIError.CANT_NOT_SEND_EMAIL);
        }
    }

    /**
     * Fallback method - gửi simple text email (backward compatibility)
     */
    private void sendSimpleEmail(String toEmail, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject(subject);
            message.setText(content);

            mailSender.send(message);

            log.info("Simple email sent successfully to: {}", toEmail);

        } catch (MailException e) {
            log.error("Failed to send simple email to: {}", toEmail, e);
            throw new PDAIException(PDAIError.CANT_NOT_SEND_EMAIL);
        }
    }
}
