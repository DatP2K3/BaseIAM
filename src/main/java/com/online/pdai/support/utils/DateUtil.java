package com.online.pdai.support.utils;

import static java.time.DayOfWeek.MONDAY;
import static java.time.DayOfWeek.SUNDAY;

import java.time.*;

public class DateUtil {

    private static final ZoneId ZONE_UTC = ZoneOffset.UTC;

    /* ===========================
     * == DAY LEVEL OPERATIONS ==
     * =========================== */

    public static Instant getStartOfDayInstant(LocalDate date) {
        return date.atStartOfDay(ZONE_UTC).toInstant();
    }

    public static Instant getEndOfDayInstant(LocalDate date) {
        return date.atTime(LocalTime.MAX).atZone(ZONE_UTC).toInstant();
    }

    public static Instant getStartOfTodayInstant() {
        return getStartOfDayInstant(LocalDate.now());
    }

    public static Instant getEndOfTodayInstant() {
        return getEndOfDayInstant(LocalDate.now());
    }

    /* ===========================
     * == WEEK LEVEL OPERATIONS ==
     * =========================== */

    public static Instant getStartOfWeekInstant(LocalDate date) {
        LocalDate monday = date.with(MONDAY);
        return monday.atStartOfDay(ZONE_UTC).toInstant();
    }

    public static Instant getEndOfWeekInstant(LocalDate date) {
        LocalDate sunday = date.with(SUNDAY);
        return sunday.atTime(LocalTime.MAX).atZone(ZONE_UTC).toInstant();
    }

    public static Instant getStartOfCurrentWeekInstant() {
        return getStartOfWeekInstant(LocalDate.now());
    }

    public static Instant getEndOfCurrentWeekInstant() {
        return getEndOfWeekInstant(LocalDate.now());
    }

    /* ===========================
     * == MONTH LEVEL OPERATIONS ==
     * =========================== */

    public static Instant getStartOfMonthInstant(LocalDate date) {
        LocalDate first = date.withDayOfMonth(1);
        return first.atStartOfDay(ZONE_UTC).toInstant();
    }

    public static Instant getEndOfMonthInstant(LocalDate date) {
        LocalDate last = date.withDayOfMonth(date.lengthOfMonth());
        return last.atTime(LocalTime.MAX).atZone(ZONE_UTC).toInstant();
    }

    public static Instant getStartOfCurrentMonthInstant() {
        return getStartOfMonthInstant(LocalDate.now());
    }

    public static Instant getEndOfCurrentMonthInstant() {
        return getEndOfMonthInstant(LocalDate.now());
    }

    /* ===========================
     * == CONVERSIONS ==
     * =========================== */

    public static LocalDateTime toLocalDateTime(Instant instant) {
        return LocalDateTime.ofInstant(instant, ZONE_UTC);
    }

    public static LocalDate toLocalDate(Instant instant) {
        return instant.atZone(ZONE_UTC).toLocalDate();
    }

    public static Instant toInstant(LocalDateTime localDateTime) {
        return localDateTime.atZone(ZONE_UTC).toInstant();
    }

    /* ===========================
     * == HELPERS ==
     * =========================== */

    public static boolean isBetween(Instant target, Instant start, Instant end) {
        return !target.isBefore(start) && !target.isAfter(end);
    }
}
