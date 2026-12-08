package ua.airline.model;

import ua.common.BaseEntity;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class FlightTicket extends BaseEntity {

    public static final String CLASS_ECONOMY = "ECONOMY";
    public static final String CLASS_BUSINESS = "BUSINESS";
    public static final String CLASS_FIRST = "FIRST";

    private static final List<String> ALLOWED_SEAT_CLASSES = List.of(
            CLASS_ECONOMY,
            CLASS_BUSINESS,
            CLASS_FIRST
    );

    private final Flight flight;
    private final Passenger passenger;
    private final String seatClass;
    private final double price;

    private FlightTicket(Flight flight, Passenger passenger, String seatClass, double price) {
        super();
        this.flight = validateFlight(flight);
        this.passenger = validatePassenger(passenger);
        this.seatClass = validateSeatClass(seatClass);
        this.price = validatePrice(price);
    }

    public static FlightTicket of(Flight flight, Passenger passenger, String seatClass, double price) {
        return new FlightTicket(flight, passenger, seatClass, price);
    }

    private static Flight validateFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException(
                    "flight: очікується Flight (не null), отримано: null"
            );
        }
        return flight;
    }

    private static Passenger validatePassenger(Passenger passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException(
                    "passenger: очікується Passenger (не null), отримано: null"
            );
        }
        return passenger;
    }

    private static String validateSeatClass(String seatClass) {
        if (seatClass == null || seatClass.isBlank()) {
            throw new IllegalArgumentException(
                    "seatClass: очікується одне зі значень " + ALLOWED_SEAT_CLASSES + ", отримано: " + formatRaw(seatClass)
            );
        }
        String normalized = seatClass.trim().toUpperCase(Locale.ROOT);
        if (!ALLOWED_SEAT_CLASSES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "seatClass: очікується одне зі значень " + ALLOWED_SEAT_CLASSES + ", отримано: " + formatRaw(seatClass)
            );
        }
        return normalized;
    }

    private static double validatePrice(double price) {
        if (Double.isNaN(price) || Double.isInfinite(price) || price <= 0.0) {
            throw new IllegalArgumentException(
                    "price: очікується значення > 0, отримано: " + price
            );
        }
        return price;
    }

    private static String formatRaw(Object value) {
        return value == null ? "null" : "\"" + value + "\"";
    }

    public Flight getFlight() {
        return flight;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public String getSeatClass() {
        return seatClass;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FlightTicket other)) return false;
        return Objects.equals(flight, other.flight) &&
                Objects.equals(passenger, other.passenger);
    }

    @Override
    public int hashCode() {
        return Objects.hash(flight, passenger);
    }

    @Override
    public String toString() {
        return "FlightTicket{" +
                "flight=" + flight.getFlightNumber() +
                ", passenger=" + passenger.getPassportSeriesNum() +
                ", seatClass='" + seatClass + '\'' +
                ", price=" + price +
                '}';
    }
}