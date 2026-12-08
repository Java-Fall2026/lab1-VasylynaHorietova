package ua.airline.model;

import java.util.Objects;

/**
 * Immutable flight ticket record linking a {@link Flight}, {@link Passenger}, {@link SeatClass}, and fare.
 */
public record FlightTicket(Flight flight, Passenger passenger, SeatClass seatClass, double price) {

    public FlightTicket {
        Objects.requireNonNull(flight, "flight: expected non-null Flight, got: null");
        Objects.requireNonNull(passenger, "passenger: expected non-null Passenger, got: null");
        Objects.requireNonNull(seatClass, "seatClass: expected non-null SeatClass, got: null");
        if (Double.isNaN(price) || Double.isInfinite(price) || price <= 0.0) {
            throw new IllegalArgumentException("price: expected value > 0, got: " + price);
        }
    }

    public static FlightTicket of(Flight flight, Passenger passenger, SeatClass seatClass, double price) {
        return new FlightTicket(flight, passenger, seatClass, price);
    }
}