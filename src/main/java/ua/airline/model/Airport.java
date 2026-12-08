package ua.airline.model;

import ua.common.BaseEntity;

import java.util.Locale;
import java.util.Objects;

public class Airport extends BaseEntity {

    private final String iataCode;
    private final String cityName;

    private Airport(String iataCode, String cityName) {
        super();
        this.iataCode = validateIataCode(iataCode);
        this.cityName = validateCityName(cityName);
    }

    public static Airport of(String iataCode, String cityName) {
        return new Airport(iataCode, cityName);
    }

    private static String validateIataCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "iataCode: очікується 3 латинські літери (напр. KBP), отримано: " + formatRaw(code)
            );
        }
        String normalized = code.trim().toUpperCase(Locale.ROOT);
        if (!normalized.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException(
                    "iataCode: очікується 3 латинські літери (напр. KBP), отримано: " + formatRaw(code)
            );
        }
        return normalized;
    }

    private static String validateCityName(String city) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException(
                    "cityName: очікується непорожній рядок, отримано: " + formatRaw(city)
            );
        }
        return city.trim();
    }

    private static String formatRaw(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    public String getIataCode() {
        return iataCode;
    }

    public String getCityName() {
        return cityName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Airport other)) return false;
        return Objects.equals(iataCode, other.iataCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(iataCode);
    }

    @Override
    public String toString() {
        return "Airport{" +
                "iataCode='" + iataCode + '\'' +
                ", cityName='" + cityName + '\'' +
                '}';
    }
}