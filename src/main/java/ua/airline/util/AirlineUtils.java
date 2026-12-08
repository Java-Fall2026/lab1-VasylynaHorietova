package ua.airline.util;

import ua.airline.model.Airport;
import ua.airline.model.Flight;
import ua.airline.model.Passenger;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class AirlineUtils {

    public static final String STATUS_SCHEDULED = ValidationHelper.STATUS_SCHEDULED;
    public static final String STATUS_BOARDING = ValidationHelper.STATUS_BOARDING;
    public static final String STATUS_DELAYED = ValidationHelper.STATUS_DELAYED;
    public static final String STATUS_COMPLETED = ValidationHelper.STATUS_COMPLETED;
    public static final String STATUS_CANCELLED = ValidationHelper.STATUS_CANCELLED;

    public static final String CLASS_ECONOMY = ValidationHelper.CLASS_ECONOMY;
    public static final String CLASS_BUSINESS = ValidationHelper.CLASS_BUSINESS;
    public static final String CLASS_FIRST = ValidationHelper.CLASS_FIRST;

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
        String depCode = departure != null ? departure.getIataCode() : null;
        String arrCode = arrival.getIataCode();
        return ValidationHelper.requireNotEqual(arrival, departure, arrCode, depCode, "arrivalAirport");
    }

    public static LocalDateTime validateDepartureTime(LocalDateTime departureTime) {
        return ValidationHelper.requireNonNull(departureTime, "departureTime", "LocalDateTime");
    }

    public static LocalDateTime validateArrivalTime(LocalDateTime arrivalTime, LocalDateTime departureTime) {
        return ValidationHelper.requireAfter(arrivalTime, departureTime, "arrivalTime");
    }

    public static String validateFlightStatus(String status) {
        return ValidationHelper.requireAllowedValue(status, "status", ValidationHelper.ALLOWED_STATUSES);
    }

    public static Flight validateFlight(Flight flight) {
        return ValidationHelper.requireNonNull(flight, "flight", "Flight");
    }

    public static Passenger validatePassenger(Passenger passenger) {
        return ValidationHelper.requireNonNull(passenger, "passenger", "Passenger");
    }

    public static String validateSeatClass(String seatClass) {
        return ValidationHelper.requireAllowedValue(seatClass, "seatClass", ValidationHelper.ALLOWED_SEAT_CLASSES);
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
        String from = flight.getDepartureAirport().getIataCode();
        String to = flight.getArrivalAirport().getIataCode();
        return from + " \u2192 " + to;
    }
}