package ua.airline.util;

import ua.airline.model.Flight;

import java.time.Duration;

public class AirlineUtils {

    private AirlineUtils() {
    }

    public static long flightDurationMinutes(Flight flight) {
        ValidationHelper.requireNonNull(flight, "flight", "Flight");
        return Duration.between(flight.getDepartureTime(), flight.getArrivalTime()).toMinutes();
    }

    public static String route(Flight flight) {
        ValidationHelper.requireNonNull(flight, "flight", "Flight");
        String from = flight.getDepartureAirport().getIataCode();
        String to = flight.getArrivalAirport().getIataCode();
        return from + " \u2192 " + to;
    }
}