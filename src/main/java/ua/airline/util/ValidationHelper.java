package ua.airline.util;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

class ValidationHelper {

    static String requireNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + ": очікується непорожній рядок, отримано: " + formatRaw(value)
            );
        }
        return value.trim();
    }

    static <T> T requireNonNull(T value, String fieldName, String expectedType) {
        if (value == null) {
            throw new IllegalArgumentException(
                    fieldName + ": очікується " + expectedType + " (не null), отримано: null"
            );
        }
        return value;
    }

    static LocalDate requireNotFutureDate(LocalDate date, String fieldName) {
        requireNonNull(date, fieldName, "LocalDate");
        LocalDate today = LocalDate.now();
        if (date.isAfter(today)) {
            throw new IllegalArgumentException(
                    fieldName + ": очікується дата <= " + today + ", отримано: " + date
            );
        }
        return date;
    }

    static String requireIataCode(String code, String fieldName) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + ": очікується 3 латинські літери (напр. KBP), отримано: " + formatRaw(code)
            );
        }
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(
                    fieldName + ": очікується 3 латинські літери (напр. KBP), отримано: " + formatRaw(code)
            );
        }
        return normalized;
    }

    static String requireAllowedValue(String value, String fieldName, List<String> allowedValues) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + ": очікується одне зі значень " + allowedValues + ", отримано: " + formatRaw(value)
            );
        }
        String normalized = value.trim().toUpperCase(Locale.ROOT);
        if (!allowedValues.contains(normalized)) {
            throw new IllegalArgumentException(
                    fieldName + ": очікується одне зі значень " + allowedValues + ", отримано: " + formatRaw(value)
            );
        }
        return normalized;
    }

    static double requirePositive(double value, String fieldName) {
        if (Double.isNaN(value) || Double.isInfinite(value) || value <= 0.0) {
            throw new IllegalArgumentException(
                    fieldName + ": очікується значення > 0, отримано: " + value
            );
        }
        return value;
    }

    private static String formatRaw(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }
}