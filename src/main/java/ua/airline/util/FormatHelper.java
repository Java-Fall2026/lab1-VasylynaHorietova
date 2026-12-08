package ua.airline.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

class FormatHelper {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    static String formatDate(LocalDate date) {
        return date == null ? "null" : date.format(DATE_FORMAT);
    }

    static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "null" : dateTime.format(DATE_TIME_FORMAT);
    }

    static String formatMoney(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}