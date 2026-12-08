package ua.airline.model;

import ua.airline.util.AirlineUtils;
import ua.common.BaseEntity;

import java.time.LocalDate;
import java.util.Objects;

public class Passenger extends BaseEntity {

    private final String passportSeriesNum;
    private final String fullName;
    private final LocalDate birthDate;

    public Passenger(String passportSeriesNum, String fullName, LocalDate birthDate) {
        super();
        this.passportSeriesNum = AirlineUtils.validatePassportNumber(passportSeriesNum);
        this.fullName = AirlineUtils.validatePassengerName(fullName);
        this.birthDate = AirlineUtils.validateBirthDate(birthDate);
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
        if (o == null || getClass() != o.getClass()) return false;
        Passenger other = (Passenger) o;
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
                ", birthDate=" + AirlineUtils.formatDate(birthDate) +
                ", createdAt=" + AirlineUtils.formatDateTime(getCreatedAt()) +
                '}';
    }
}