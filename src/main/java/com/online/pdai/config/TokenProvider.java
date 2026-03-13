package com.online.pdai.config;

import java.security.KeyPair;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.encrypt.KeyStoreKeyFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.RSASSAVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.online.pdai.exception.PDAIError;
import com.online.pdai.exception.PDAIException;
import com.online.pdai.service.TokenCacheService;
import com.online.pdai.support.utils.StrUtils;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Getter
@Component
@Slf4j
@RequiredArgsConstructor
public class TokenProvider implements InitializingBean {
    private final JwtProperties jwtProperties;
    private KeyPair keyPair;
    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER = "Bearer ";
    private final TokenCacheService tokenCacheService;

    @Override
    public void afterPropertiesSet() {
        try {
            this.keyPair = keyPair(
                    jwtProperties.getKeyStore(), jwtProperties.getKeyStorePassword(), jwtProperties.getKeyAlias());
        } catch (Exception e) {
            log.error("Lỗi tạo KeyPair");
            throw e;
        }
    }

    private KeyPair keyPair(String keyStore, String password, String alias) {
        KeyStoreKeyFactory keyStoreKeyFactory =
                new KeyStoreKeyFactory(new ClassPathResource(keyStore), password.toCharArray());
        return keyStoreKeyFactory.getKeyPair(alias);
    }

    public JWTClaimsSet parseAndValidate(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);

            JWSVerifier verifier = new RSASSAVerifier((RSAPublicKey) keyPair.getPublic());
            if (!signedJWT.verify(verifier)) {
                throw new PDAIException(PDAIError.TOKEN_INVALID);
            }

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();

            Date exp = claims.getExpirationTime();
            if (exp != null && exp.before(new Date())) {
                throw new PDAIException(PDAIError.TOKEN_INVALID);
            }

            return claims;
        } catch (Exception e) {
            log.error("Token parse/verify error", e);
            throw new PDAIException(PDAIError.TOKEN_INVALID);
        }
    }

    public String getUserName(String token) {
        JWTClaimsSet claims = parseAndValidate(token);
        return claims.getSubject();
    }

    public String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);

        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER)) {
            return bearerToken.substring(BEARER.length());
        }

        return null;
    }

    public void invalidJwt(String accessToken, String refreshToken) {
        if (!StrUtils.isNullOrEmpty(accessToken)) {
            tokenCacheService.invalidToken(accessToken);
        }
        if (!StrUtils.isNullOrEmpty(refreshToken)) {
            tokenCacheService.invalidRefreshToken(refreshToken);
        }
    }
}
