package com.online.pdai.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private int validDuration;
    private int refreshableDuration;
    private String keyStore;
    private String keyStorePassword;
    private String keyAlias;
}
