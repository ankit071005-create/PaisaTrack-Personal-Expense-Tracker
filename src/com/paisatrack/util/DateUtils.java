package com.paisatrack.util;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Date and YearMonth parsing and formatting helpers.
 */
public final class DateUtils {

    public static final DateTimeFormatter ISO_DATE = DateTimeFormatter.ISO_LOCAL_DATE;
    public static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");
    public static final DateTimeFormatter MONTH_SHORT = DateTimeFormatter.ofPattern("MMM yyyy");
    public static final DateTimeFormatter YEAR_MONTH = DateTimeFormatter.ofPattern("yyyy-MM");

    private DateUtils() {
    }

    public static LocalDate parseDate(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Date cannot be empty.");
        }
        String trimmed = text.trim();
        try {
            return LocalDate.parse(trimmed, ISO_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Use YYYY-MM-DD (e.g., 2026-12-07).");
        }
    }

    public static String formatDisplay(LocalDate date) {
        return date == null ? "" : date.format(DISPLAY_DATE);
    }

    public static String formatIso(LocalDate date) {
        return date == null ? "" : date.format(ISO_DATE);
    }

    public static String formatMonth(YearMonth ym) {
        return ym == null ? "" : ym.format(MONTH_SHORT);
    }

    public static YearMonth parseYearMonth(String text) {
        if (text == null || text.isBlank()) {
            return YearMonth.now();
        }
        return YearMonth.parse(text.trim(), YEAR_MONTH);
    }
}
