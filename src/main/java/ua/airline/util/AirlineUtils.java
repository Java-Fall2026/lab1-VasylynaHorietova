package ua.airline.util;

import ua.airline.model.Flight;
import ua.airline.model.FlightStatus;
import ua.airline.model.SeatClass;

import java.time.Duration;
import java.util.Objects;

/**
 * Domain utility operations and switch expressions for airline ticketing.
 */
public class AirlineUtils {

    private AirlineUtils() {
    }

    public static long flightDurationMinutes(Flight flight) {
        Objects.requireNonNull(flight, "flight: expected non-null Flight, got: null");
        return Duration.between(flight.getDepartureTime(), flight.getArrivalTime()).toMinutes();
    }

    public static String route(Flight flight) {
        Objects.requireNonNull(flight, "flight: expected non-null Flight, got: null");
        String from = flight.getDepartureAirport().iataCode();
        String to = flight.getArrivalAirport().iataCode();
        return from + " \u2192 " + to;
    }

    /**
     * Evaluates available passenger action for a given {@link FlightStatus} without a default branch.
     */
    public static String availableAction(FlightStatus status) {
        Objects.requireNonNull(status, "status: expected non-null FlightStatus, got: null");
        return switch (status) {
            case SCHEDULED -> "Check-in open / Manage booking";
            case BOARDING -> "Proceed to boarding gate";
            case DELAYED -> "Check updated departure time";
            case COMPLETED -> "Download travel confirmation";
            case CANCELLED -> "Request refund or rebooking";
        };
    }

    /**
     * Calculates final ticket price based on base fare and {@link SeatClass} multiplier.
     */
    public static double calculateFare(double baseFare, SeatClass seatClass) {
        Objects.requireNonNull(seatClass, "seatClass: expected non-null SeatClass, got: null");
        if (Double.isNaN(baseFare) || Double.isInfinite(baseFare) || baseFare <= 0.0) {
            throw new IllegalArgumentException("baseFare: expected value > 0, got: " + baseFare);
        }
        return switch (seatClass) {
            case ECONOMY -> baseFare * SeatClass.ECONOMY.getPriceFactor();
            case BUSINESS -> baseFare * SeatClass.BUSINESS.getPriceFactor();
            case FIRST -> baseFare * SeatClass.FIRST.getPriceFactor();
        };
    }
}