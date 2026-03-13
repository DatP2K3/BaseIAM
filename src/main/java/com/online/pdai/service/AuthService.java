package com.online.pdai.service;

import com.online.pdai.dto.request.LoginRequest;
import com.online.pdai.dto.request.RefreshTokenRequest;
import com.online.pdai.dto.response.TokenDTO;
import com.online.pdai.model.UserAuthority;

public interface AuthService {
    TokenDTO loginPDAI(LoginRequest request);

    TokenDTO refreshToken(RefreshTokenRequest request);

    UserAuthority getUserAuthority(String username);
}
