package com.online.pdai.service;

import java.util.List;
import java.util.UUID;

import com.online.pdai.dto.request.ForgotPasswordRequest;
import com.online.pdai.dto.request.ResetPasswordRequest;
import com.online.pdai.dto.request.UserRequest;
import com.online.pdai.dto.request.UserSearchRequest;
import com.online.pdai.dto.response.UserDTO;

public interface UserService {
    UserDTO register(UserRequest request);

    UserDTO update(UserRequest request);

    void lock(UUID userId);

    void unlock(UUID userId);

    List<UserDTO> search(UserSearchRequest request);

    void forgotPassword(ForgotPasswordRequest request);

    void resetPassword(ResetPasswordRequest request);
}
