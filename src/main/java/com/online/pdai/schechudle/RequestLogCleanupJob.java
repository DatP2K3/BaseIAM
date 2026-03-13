package com.online.pdai.schechudle;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.online.pdai.repository.RequestLogRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RequestLogCleanupJob {

    private static final int RETENTION_DAYS = 90;

    private final RequestLogRepository requestLogRepository;

    @Transactional
    @Scheduled(cron = "0 0 2 * * *")
    public void purgeOldLogs() {
        Instant threshold = Instant.now().minus(RETENTION_DAYS, ChronoUnit.DAYS);
        long deleted = requestLogRepository.deleteByRequestAtBefore(threshold);
        if (deleted > 0) {
            log.info("Purged {} request logs older than {} days", deleted, RETENTION_DAYS);
        }
    }
}
