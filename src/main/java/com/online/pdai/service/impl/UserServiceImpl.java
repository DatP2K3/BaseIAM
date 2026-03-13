package com.online.pdai.service.impl;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.online.pdai.dto.request.ForgotPasswordRequest;
import com.online.pdai.dto.request.ResetPasswordRequest;
import com.online.pdai.dto.request.UserRequest;
import com.online.pdai.dto.request.UserSearchRequest;
import com.online.pdai.dto.response.UserDTO;
import com.online.pdai.entity.User;
import com.online.pdai.exception.PDAIError;
import com.online.pdai.exception.PDAIException;
import com.online.pdai.mapper.RequestMapper;
import com.online.pdai.mapper.UserMapper;
import com.online.pdai.repository.UserRepository;
import com.online.pdai.service.EmailService;
import com.online.pdai.service.PasswordResetOtpService;
import com.online.pdai.service.UserService;
import com.online.pdai.support.enums.EntityStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;
    private final RequestMapper requestMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final PasswordResetOtpService passwordResetOtpService;
    private final EmailService emailService;
    private final SecureRandom secureRandom = new SecureRandom();

    @Override
    public UserDTO register(UserRequest request) {
        User existUser = this.userRepository
                .findByUserNameAndStatus(request.getUserName(), EntityStatus.ACTIVE)
                .orElse(null);
        if (existUser != null) {
            throw new PDAIException(PDAIError.USER_IS_ALREADY_EXIST);
        }
        User user = this.requestMapper.fromRequest(request);
        user.setPassword(this.passwordEncoder.encode(request.getPassword()));
        user.setStatus(EntityStatus.ACTIVE);
        User savedUser = this.userRepository.save(user);

        // Gửi email chào mừng
        this.emailService.sendWelcomeEmail(savedUser.getEmail(), savedUser.getFullName());

        return this.userMapper.toDto(savedUser);
    }

    @Override
    public UserDTO update(UserRequest request) {
        User user = this.userRepository
                .findByIdAndStatus(request.getId(), EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_NOT_EXISTED));

        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail());
        User updatedUser = this.userRepository.save(user);

        // Gửi email thông báo cập nhật thông tin
        this.emailService.sendProfileUpdatedEmail(updatedUser.getEmail());

        return this.userMapper.toDto(updatedUser);
    }

    @Override
    public void lock(UUID userId) {
        User user = this.userRepository
                .findByIdAndStatus(userId, EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_NOT_EXISTED));
        user.setStatus(EntityStatus.INACTIVE);
        this.userRepository.save(user);
    }

    @Override
    public void unlock(UUID userId) {
        User user = this.userRepository
                .findByIdAndStatus(userId, EntityStatus.INACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_NOT_EXISTED));
        user.setStatus(EntityStatus.ACTIVE);
        this.userRepository.save(user);
    }

    @Override
    public List<UserDTO> search(UserSearchRequest request) {
        Long count = userRepository.count(request);
        if (count == 0) {
            return new ArrayList<>();
        }

        List<User> users = userRepository.search(request);
        return userMapper.toDto(users);
    }

    @Override
    public void forgotPassword(ForgotPasswordRequest request) {
        this.userRepository
                .findByEmailAndStatus(request.getEmail(), EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_NOT_EXISTED));

        String otp = String.format("%06d", secureRandom.nextInt(1000000));

        this.passwordResetOtpService.saveOtp(request.getEmail(), otp, 5);

        this.emailService.sendOtpEmail(request.getEmail(), otp);
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        // Kiểm tra user có tồn tại không
        User user = this.userRepository
                .findByEmailAndStatus(request.getEmail(), EntityStatus.ACTIVE)
                .orElseThrow(() -> new PDAIException(PDAIError.USER_NOT_EXISTED));

        // Kiểm tra OTP có hợp lệ không (Redis tự động xóa OTP hết hạn)
        if (!this.passwordResetOtpService.verifyOtp(request.getEmail(), request.getOtp())) {
            throw new PDAIException(PDAIError.INVALID_OTP);
        }

        // Cập nhật mật khẩu mới
        user.setPassword(this.passwordEncoder.encode(request.getNewPassword()));
        this.userRepository.save(user);

        // Xóa OTP khỏi Redis sau khi sử dụng
        this.passwordResetOtpService.deleteOtp(request.getEmail());

        // Gửi email thông báo đã đổi mật khẩu thành công
        this.emailService.sendPasswordChangedEmail(user.getEmail());
    }
}
