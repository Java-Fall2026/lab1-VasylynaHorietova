package ua.airline.model;

import ua.airline.util.AirlineUtils;

/**
 * Immutable flight ticket record linking a {@link Flight}, {@link Passenger}, {@link SeatClass}, and fare.
 */
public record FlightTicket(Flight flight, Passenger passenger, SeatClass seatClass, double price) {

    public FlightTicket {
        flight = AirlineUtils.validateFlight(flight);
        passenger = AirlineUtils.validatePassenger(passenger);
        seatClass = AirlineUtils.validateSeatClass(seatClass);
        price = AirlineUtils.validatePrice(price);
    }

    public static FlightTicket of(Flight flight, Passenger passenger, SeatClass seatClass, double price) {
        return new FlightTicket(flight, passenger, seatClass, price);
    }
}