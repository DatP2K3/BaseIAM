package com.online.pdai.repository;

import java.time.Instant;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.online.pdai.entity.RequestLog;

public interface RequestLogRepository extends JpaRepository<RequestLog, UUID> {
    long deleteByRequestAtBefore(Instant threshold);
}
