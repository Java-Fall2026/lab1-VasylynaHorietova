package ua.airline.model;

import ua.airline.util.AirlineUtils;

import java.time.LocalDate;

/**
 * Immutable passenger record identified by passport series and number.
 */
public record Passenger(String passportSeriesNum, String fullName, LocalDate birthDate) {

    public Passenger {
        passportSeriesNum = AirlineUtils.validatePassportNumber(passportSeriesNum);
        fullName = AirlineUtils.validatePassengerName(fullName);
        birthDate = AirlineUtils.validateBirthDate(birthDate);
    }
}