package ua.airline.util;

import ua.airline.model.Airport;
import ua.airline.model.Flight;
import ua.airline.model.FlightStatus;
import ua.airline.model.Passenger;
import ua.airline.model.SeatClass;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Public validation delegates, formatting helpers, domain calculations, and switch expressions.
 */
public final class AirlineUtils {

    private AirlineUtils() {
    }

    public static String validateIataCode(String code) {
        return ValidationHelper.requireIataCode(code, "iataCode");
    }

    public static String validateCityName(String cityName) {
        return ValidationHelper.requireNonBlank(cityName, "cityName");
    }

    public static String validatePassportNumber(String passport) {
        return ValidationHelper.requireNonBlank(passport, "passportSeriesNum");
    }

    public static String validatePassengerName(String fullName) {
        return ValidationHelper.requireNonBlank(fullName, "fullName");
    }

    public static LocalDate validateBirthDate(LocalDate birthDate) {
        return ValidationHelper.requireNotFutureDate(birthDate, "birthDate");
    }

    public static String validateFlightNumber(String flightNumber) {
        String normalized = ValidationHelper.requireNonBlank(flightNumber, "flightNumber");
        return FormatHelper.normalizeUpperTrimmed(normalized);
    }

    public static Airport validateDepartureAirport(Airport airport) {
        return ValidationHelper.requireNonNull(airport, "departureAirport", "Airport");
    }

    public static Airport validateArrivalAirport(Airport arrival, Airport departure) {
        ValidationHelper.requireNonNull(arrival, "arrivalAirport", "Airport");
        String depCode = departure != null ? departure.iataCode() : null;
        String arrCode = arrival.iataCode();
        return ValidationHelper.requireNotEqual(arrival, departure, arrCode, depCode, "arrivalAirport");
    }

    public static LocalDateTime validateDepartureTime(LocalDateTime departureTime) {
        return ValidationHelper.requireNonNull(departureTime, "departureTime", "LocalDateTime");
    }

    public static LocalDateTime validateArrivalTime(LocalDateTime arrivalTime, LocalDateTime departureTime) {
        return ValidationHelper.requireAfter(arrivalTime, departureTime, "arrivalTime");
    }

    public static FlightStatus validateFlightStatus(FlightStatus status) {
        return ValidationHelper.requireNonNull(status, "status", "FlightStatus");
    }

    public static Flight validateFlight(Flight flight) {
        return ValidationHelper.requireNonNull(flight, "flight", "Flight");
    }

    public static Passenger validatePassenger(Passenger passenger) {
        return ValidationHelper.requireNonNull(passenger, "passenger", "Passenger");
    }

    public static SeatClass validateSeatClass(SeatClass seatClass) {
        return ValidationHelper.requireNonNull(seatClass, "seatClass", "SeatClass");
    }

    public static double validatePrice(double price) {
        return ValidationHelper.requirePositive(price, "price");
    }

    public static String formatDate(LocalDate date) {
        return FormatHelper.formatDate(date);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return FormatHelper.formatDateTime(dateTime);
    }

    public static String formatMoney(double amount) {
        return FormatHelper.formatMoney(amount);
    }

    public static long flightDurationMinutes(Flight flight) {
        ValidationHelper.requireNonNull(flight, "flight", "Flight");
        return Duration.between(flight.getDepartureTime(), flight.getArrivalTime()).toMinutes();
    }

    public static String route(Flight flight) {
        ValidationHelper.requireNonNull(flight, "flight", "Flight");
        String from = flight.getDepartureAirport().iataCode();
        String to = flight.getArrivalAirport().iataCode();
        return from + " \u2192 " + to;
    }

    /**
     * Resolves recommended passenger action for each {@link FlightStatus} without a default branch.
     */
    public static String availableAction(FlightStatus status) {
        ValidationHelper.requireNonNull(status, "status", "FlightStatus");
        return switch (status) {
            case SCHEDULED -> "Check-in open / Manage booking";
            case BOARDING -> "Proceed to boarding gate";
            case DELAYED -> "Check updated departure time";
            case COMPLETED -> "Download travel confirmation";
            case CANCELLED -> "Request refund or rebooking";
        };
    }

    /**
     * Computes ticket price from base fare and {@link SeatClass} multiplier without a default branch.
     */
    public static double calculateFare(double baseFare, SeatClass seatClass) {
        ValidationHelper.requirePositive(baseFare, "baseFare");
        ValidationHelper.requireNonNull(seatClass, "seatClass", "SeatClass");
        return switch (seatClass) {
            case ECONOMY -> baseFare * SeatClass.ECONOMY.getPriceFactor();
            case BUSINESS -> baseFare * SeatClass.BUSINESS.getPriceFactor();
            case FIRST -> baseFare * SeatClass.FIRST.getPriceFactor();
        };
    }
}