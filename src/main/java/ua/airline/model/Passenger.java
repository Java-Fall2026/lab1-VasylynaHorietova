package ua.airline.model;

import ua.common.BaseEntity;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable passenger record identified by passport series and number.
 */
public record Passenger(String passportSeriesNum, String fullName, LocalDate birthDate) {

    public Passenger {
        if (passportSeriesNum == null || passportSeriesNum.isBlank()) {
            throw new IllegalArgumentException(
                    "passportSeriesNum: expected non-blank String, got: "
                            + (passportSeriesNum == null ? "null" : "\"" + passportSeriesNum + "\"")
            );
        }
        passportSeriesNum = passportSeriesNum.trim();

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "fullName: expected non-blank String, got: "
                            + (fullName == null ? "null" : "\"" + fullName + "\"")
            );
        }
        fullName = fullName.trim();

        if (birthDate == null) {
            throw new IllegalArgumentException("birthDate: expected non-null LocalDate, got: null");
        }
        LocalDate today = LocalDate.now();
        if (birthDate.isAfter(today)) {
            throw new IllegalArgumentException(
                    "birthDate: expected date <= " + today + ", got: " + birthDate
            );
        }
    }
}