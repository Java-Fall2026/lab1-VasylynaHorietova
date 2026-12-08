package ua.airline.util;

import java.time.LocalDate;
import java.time.LocalDateTime;

final class ValidationHelper {

    private ValidationHelper() {
    }

    static <T> T requireNonNull(T value, String fieldName, String expectedType) {
        if (value == null) {
            throw new IllegalArgumentException(
                    fieldName + ": expected " + expectedType + " (non-null), got: null"
            );
        }
        return value;
    }

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + ": expected non-blank string, got: " + FormatHelper.formatRaw(value)
            );
        }
        return FormatHelper.normalizeTrimmed(value);
    }

    static LocalDate requireNotFutureDate(LocalDate date, String fieldName) {
        requireNonNull(date, fieldName, "LocalDate");
        LocalDate today = LocalDate.now();
        if (date.isAfter(today)) {
            throw new IllegalArgumentException(
                    fieldName + ": expected date <= " + today + ", got: " + FormatHelper.formatDate(date)
            );
        }
        return date;
    }

    static String requireIataCode(String code, String fieldName) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + ": expected 3 Latin letters (e.g. KBP), got: " + FormatHelper.formatRaw(code)
            );
        }
        String normalized = FormatHelper.normalizeUpperTrimmed(code);
        if (!normalized.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(
                    fieldName + ": expected 3 Latin letters (e.g. KBP), got: " + FormatHelper.formatRaw(code)
            );
        }
        return normalized;
    }

    static LocalDateTime requireAfter(LocalDateTime arrivalTime, LocalDateTime departureTime, String fieldName) {
        requireNonNull(arrivalTime, fieldName, "LocalDateTime");
        requireNonNull(departureTime, "departureTime", "LocalDateTime");
        if (!arrivalTime.isAfter(departureTime)) {
            throw new IllegalArgumentException(
                    fieldName + ": expected timestamp strictly after "
                            + FormatHelper.formatDateTime(departureTime)
                            + ", got: " + FormatHelper.formatDateTime(arrivalTime)
            );
        }
        return arrivalTime;
    }

    static <T> T requireNotEqual(T candidate, T forbidden, String candidateCode, String forbiddenCode, String fieldName) {
        requireNonNull(candidate, fieldName, forbidden.getClass().getSimpleName());
        if (candidate.equals(forbidden)) {
            throw new IllegalArgumentException(
                    fieldName + ": expected value different from " + forbiddenCode + ", got: " + candidateCode
            );
        }
        return candidate;
    }

    static double requirePositive(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(
                    fieldName + ": expected value > 0, got: " + FormatHelper.formatMoney(value)
            );
        }
        return value;
    }
}