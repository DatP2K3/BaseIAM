package com.online.pdai.dto.request;

import java.time.Instant;

import jakarta.validation.constraints.NotNull;

import com.online.pdai.support.enums.Granularity;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserStatisticRequest {
    Instant fromDate;
    Instant toDate;

    @NotNull(message = "granularity must not be null")
    Granularity granularity = Granularity.DAY;
}
