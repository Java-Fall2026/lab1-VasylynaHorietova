package ua.airline.model;

import ua.common.BaseEntity;

import java.time.LocalDate;
import java.util.Objects;

public class Passenger extends BaseEntity {

    private final String passportSeriesNum;
    private final String fullName;
    private final LocalDate birthDate;

    public Passenger(String passportSeriesNum, String fullName, LocalDate birthDate) {
        super();
        this.passportSeriesNum = validatePassport(passportSeriesNum);
        this.fullName = validateFullName(fullName);
        this.birthDate = validateBirthDate(birthDate);
    }

    private static String validatePassport(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "passportSeriesNum: очікується непорожній рядок, отримано: " + formatRaw(value)
            );
        }
        return value.trim();
    }

    private static String validateFullName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "fullName: очікується непорожній рядок, отримано: " + formatRaw(value)
            );
        }
        return value.trim();
    }

    private static LocalDate validateBirthDate(LocalDate value) {
        if (value == null) {
            throw new IllegalArgumentException(
                    "birthDate: очікується LocalDate (не null), отримано: null"
            );
        }
        LocalDate today = LocalDate.now();
        if (value.isAfter(today)) {
            throw new IllegalArgumentException(
                    "birthDate: очікується дата <= " + today + ", отримано: " + value
            );
        }
        return value;
    }

    private static String formatRaw(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    public String getPassportSeriesNum() {
        return passportSeriesNum;
    }

    public String getFullName() {
        return fullName;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Passenger other)) return false;
        return Objects.equals(passportSeriesNum, other.passportSeriesNum);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passportSeriesNum);
    }

    @Override
    public String toString() {
        return "Passenger{" +
                "passportSeriesNum='" + passportSeriesNum + '\'' +
                ", fullName='" + fullName + '\'' +
                ", birthDate=" + birthDate +
                '}';
    }
}