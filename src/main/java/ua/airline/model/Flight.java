package ua.airline.model;

import ua.airline.util.AirlineUtils;
import ua.common.BaseEntity;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Mutable flight entity whose {@link FlightStatus} can be updated over time.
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
        this.flightNumber = AirlineUtils.validateFlightNumber(flightNumber);
        this.departureAirport = AirlineUtils.validateDepartureAirport(departureAirport);
        this.arrivalAirport = AirlineUtils.validateArrivalAirport(arrivalAirport, this.departureAirport);
        this.departureTime = AirlineUtils.validateDepartureTime(departureTime);
        this.arrivalTime = AirlineUtils.validateArrivalTime(arrivalTime, this.departureTime);
        this.status = AirlineUtils.validateFlightStatus(status);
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
        this.status = AirlineUtils.validateFlightStatus(status);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Flight other = (Flight) o;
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
                ", departureTime=" + AirlineUtils.formatDateTime(departureTime) +
                ", arrivalTime=" + AirlineUtils.formatDateTime(arrivalTime) +
                ", status=" + status +
                ", createdAt=" + AirlineUtils.formatDateTime(getCreatedAt()) +
                '}';
    }
}