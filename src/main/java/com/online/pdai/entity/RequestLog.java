package com.online.pdai.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Table(name = "request_logs")
@FieldDefaults(level = AccessLevel.PRIVATE)
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
@Entity
public class RequestLog {
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.UUID)
    @Id
    UUID id;

    @Column(name = "duration_ms")
    Long durationMs;

    @Column(name = "response_at")
    Instant responseAt;

    @Column(name = "request_at", nullable = false)
    Instant requestAt;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    String userAgent;

    @Column(name = "client_os")
    String clientOs;

    @Column(name = "client_browser")
    String clientBrowser;

    @Column(name = "client_device")
    String clientDevice;

    @Column(name = "client_ip")
    String clientIp;

    @Column(name = "response_body", columnDefinition = "TEXT")
    String responseBody;

    @Column(name = "request_body", columnDefinition = "TEXT")
    String requestBody;

    @Column(name = "status")
    Integer status;

    @Column(name = "query_string")
    String queryString;

    @Column(name = "path", nullable = false)
    String path;

    @Column(name = "method", nullable = false)
    String method;
}
