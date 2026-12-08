package ua.airline.model;

import ua.common.BaseEntity;

import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Objects;

/**
 * Mutable flight entity whose operational {@link FlightStatus} can change over time.
 */
public class Flight extends BaseEntity {

    private final String flightNumber;
    private final Airport departureAirport;
    private final Airport arrivalAirport;
    private final LocalDateTime departureTime;
    private final LocalDateTime arrivalTime;
    private FlightStatus status;

    public Flight(
            String flightNumber,
            Airport departureAirport,
            Airport arrivalAirport,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime,
            FlightStatus status
    ) {
        super();
        this.flightNumber = validateFlightNumber(flightNumber);
        this.departureAirport = validateDepartureAirport(departureAirport);
        this.arrivalAirport = validateArrivalAirport(arrivalAirport, this.departureAirport);
        this.departureTime = validateDepartureTime(departureTime);
        this.arrivalTime = validateArrivalTime(arrivalTime, this.departureTime);
        this.status = validateStatus(status);
    }

    private static String validateFlightNumber(String flightNumber) {
        if (flightNumber == null || flightNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "flightNumber: expected non-blank String (e.g. PS-101), got: "
                            + (flightNumber == null ? "null" : "\"" + flightNumber + "\"")
            );
        }
        return flightNumber.trim().toUpperCase(Locale.ROOT);
    }

    private static Airport validateDepartureAirport(Airport airport) {
        if (airport == null) {
            throw new IllegalArgumentException("departureAirport: expected non-null Airport, got: null");
        }
        return airport;
    }

    private static Airport validateArrivalAirport(Airport arrival, Airport departure) {
        if (arrival == null) {
            throw new IllegalArgumentException("arrivalAirport: expected non-null Airport, got: null");
        }
        if (departure != null && arrival.equals(departure)) {
            throw new IllegalArgumentException(
                    "arrivalAirport: expected airport different from " + departure.iataCode()
                            + ", got: " + arrival.iataCode()
            );
        }
        return arrival;
    }

    private static LocalDateTime validateDepartureTime(LocalDateTime departureTime) {
        if (departureTime == null) {
            throw new IllegalArgumentException("departureTime: expected non-null LocalDateTime, got: null");
        }
        return departureTime;
    }

    private static LocalDateTime validateArrivalTime(LocalDateTime arrivalTime, LocalDateTime departureTime) {
        if (arrivalTime == null) {
            throw new IllegalArgumentException("arrivalTime: expected non-null LocalDateTime, got: null");
        }
        if (departureTime != null && !arrivalTime.isAfter(departureTime)) {
            throw new IllegalArgumentException(
                    "arrivalTime: expected timestamp strictly after " + departureTime
                            + ", got: " + arrivalTime
            );
        }
        return arrivalTime;
    }

    private static FlightStatus validateStatus(FlightStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("status: expected non-null FlightStatus, got: null");
        }
        return status;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public Airport getDepartureAirport() {
        return departureAirport;
    }

    public Airport getArrivalAirport() {
        return arrivalAirport;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public FlightStatus getStatus() {
        return status;
    }

    public final void setStatus(FlightStatus status) {
        this.status = validateStatus(status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Flight other)) return false;
        return Objects.equals(flightNumber, other.flightNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flightNumber);
    }

    @Override
    public String toString() {
        return "Flight{" +
                "flightNumber='" + flightNumber + '\'' +
                ", departureAirport=" + departureAirport.iataCode() +
                ", arrivalAirport=" + arrivalAirport.iataCode() +
                ", departureTime=" + departureTime +
                ", arrivalTime=" + arrivalTime +
                ", status=" + status +
                '}';
    }
}