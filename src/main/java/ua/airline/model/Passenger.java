package ua.airline.model;

import ua.airline.util.AirlineUtils;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

public record Passenger(String passportSeriesNum, String fullName, LocalDate birthDate)
        implements Comparable<Passenger> {

    public Passenger {
        passportSeriesNum = AirlineUtils.validatePassportNumber(passportSeriesNum);
        fullName = AirlineUtils.validatePassengerName(fullName);
        birthDate = AirlineUtils.validateBirthDate(birthDate);
    }

    @Override
    public int compareTo(Passenger other) {
        Objects.requireNonNull(other, "other Passenger must not be null");
        return Comparator.comparing(Passenger::passportSeriesNum, Comparator.nullsLast(String::compareTo))
                .thenComparing(Passenger::fullName, Comparator.nullsLast(String::compareTo))
                .thenComparing(Passenger::birthDate, Comparator.nullsLast(LocalDate::compareTo))
                .compare(this, other);
    }
}