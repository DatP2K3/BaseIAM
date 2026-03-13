package com.online.pdai.service.impl;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.online.pdai.dto.request.UserStatisticRequest;
import com.online.pdai.dto.response.UserStatisticDTO;
import com.online.pdai.repository.UserRepository;
import com.online.pdai.service.UserStatisticService;
import com.online.pdai.support.enums.EntityStatus;
import com.online.pdai.support.enums.Granularity;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserStatisticServiceImpl implements UserStatisticService {

    private final UserRepository userRepository;

    @Override
    public List<UserStatisticDTO> aggregate(UserStatisticRequest request) {
        Granularity granularity = request.getGranularity() != null ? request.getGranularity() : Granularity.DAY;
        String bucket = granularity.name().toLowerCase(); // day | month | year

        List<Object[]> rows = userRepository.aggregateByBucket(
                bucket, request.getFromDate(), request.getToDate(), EntityStatus.ACTIVE);

        DateTimeFormatter formatter = resolveFormatter(granularity);

        return rows.stream()
                .map(row -> {
                    Instant ts = ((java.sql.Timestamp) row[0]).toInstant();
                    long count = ((Number) row[1]).longValue();
                    String label = formatter.format(ts.atZone(ZoneOffset.UTC));
                    return UserStatisticDTO.builder()
                            .timeBucket(label)
                            .count(count)
                            .build();
                })
                .collect(Collectors.toList());
    }

    private DateTimeFormatter resolveFormatter(Granularity granularity) {
        return switch (granularity) {
            case MONTH -> DateTimeFormatter.ofPattern("yyyy-MM");
            case YEAR -> DateTimeFormatter.ofPattern("yyyy");
            default -> DateTimeFormatter.ofPattern("yyyy-MM-dd");
        };
    }
}
