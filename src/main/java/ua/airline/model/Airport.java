package ua.airline.model;

import java.util.Locale;
import java.util.Objects;

/**
 * Immutable airport identified by a 3-letter IATA code.
 */
public record Airport(String iataCode, String cityName) {

    public Airport {
        Objects.requireNonNull(iataCode, "iataCode: expected non-null String, got: null");
        String normalizedCode = iataCode.trim().toUpperCase(Locale.ROOT);
        if (!normalizedCode.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(
                    "iataCode: expected 3 Latin letters (e.g. KBP), got: \"" + iataCode + "\""
            );
        }
        iataCode = normalizedCode;

        if (cityName == null || cityName.isBlank()) {
            throw new IllegalArgumentException(
                    "cityName: expected non-blank String, got: " + (cityName == null ? "null" : "\"" + cityName + "\"")
            );
        }
        cityName = cityName.trim();
    }

    public static Airport of(String iataCode, String cityName) {
        return new Airport(iataCode, cityName);
    }
}