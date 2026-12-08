package ua.airline.model;

import ua.common.BaseEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Flight extends BaseEntity {

    public static final String STATUS_SCHEDULED = "SCHEDULED";
    public static final String STATUS_BOARDING = "BOARDING";
    public static final String STATUS_DELAYED = "DELAYED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private static final List<String> ALLOWED_STATUSES = List.of(
            STATUS_SCHEDULED,
            STATUS_BOARDING,
            STATUS_DELAYED,
            STATUS_COMPLETED,
            STATUS_CANCELLED
    );

    private final String flightNumber;
    private final Airport departureAirport;
    private final Airport arrivalAirport;
    private final LocalDateTime departureTime;
    private final LocalDateTime arrivalTime;
    private String status;

    public Flight(
            String flightNumber,
            Airport departureAirport,
            Airport arrivalAirport,
            LocalDateTime departureTime,
            LocalDateTime arrivalTime,
            String status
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
                    "flightNumber: очікується непорожній рядок (напр. PS-101), отримано: " + formatRaw(flightNumber)
            );
        }
        return flightNumber.trim().toUpperCase(Locale.ROOT);
    }

    private static Airport validateDepartureAirport(Airport airport) {
        if (airport == null) {
            throw new IllegalArgumentException(
                    "departureAirport: очікується Airport (не null), отримано: null"
            );
        }
        return airport;
    }

    private static Airport validateArrivalAirport(Airport arrival, Airport departure) {
        if (arrival == null) {
            throw new IllegalArgumentException(
                    "arrivalAirport: очікується Airport (не null), отримано: null"
            );
        }
        if (departure != null && arrival.equals(departure)) {
            throw new IllegalArgumentException(
                    "arrivalAirport: очікується аеропорт відмінний від " + departure.getIataCode() +
                            ", отримано: " + arrival.getIataCode()
            );
        }
        return arrival;
    }

    private static LocalDateTime validateDepartureTime(LocalDateTime departureTime) {
        if (departureTime == null) {
            throw new IllegalArgumentException(
                    "departureTime: очікується LocalDateTime (не null), отримано: null"
            );
        }
        return departureTime;
    }

    private static LocalDateTime validateArrivalTime(LocalDateTime arrivalTime, LocalDateTime departureTime) {
        if (arrivalTime == null) {
            throw new IllegalArgumentException(
                    "arrivalTime: очікується LocalDateTime (не null), отримано: null"
            );
        }
        if (departureTime != null && !arrivalTime.isAfter(departureTime)) {
            throw new IllegalArgumentException(
                    "arrivalTime: очікується момент строго пізніший за " + departureTime +
                            ", отримано: " + arrivalTime
            );
        }
        return arrivalTime;
    }

    private static String validateStatus(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException(
                    "status: очікується одне зі значень " + ALLOWED_STATUSES + ", отримано: " + formatRaw(status)
            );
        }
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "status: очікується одне зі значень " + ALLOWED_STATUSES + ", отримано: " + formatRaw(status)
            );
        }
        return normalized;
    }

    private static String formatRaw(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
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

    public String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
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
                ", departureAirport=" + departureAirport.getIataCode() +
                ", arrivalAirport=" + arrivalAirport.getIataCode() +
                ", departureTime=" + departureTime +
                ", arrivalTime=" + arrivalTime +
                ", status='" + status + '\'' +
                '}';
    }
}