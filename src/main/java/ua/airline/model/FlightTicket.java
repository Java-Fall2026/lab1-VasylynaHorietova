package ua.airline.model;

import ua.airline.util.AirlineUtils;
import ua.common.BaseEntity;

import java.util.Objects;

public class FlightTicket extends BaseEntity {

    public static final String CLASS_ECONOMY = AirlineUtils.CLASS_ECONOMY;
    public static final String CLASS_BUSINESS = AirlineUtils.CLASS_BUSINESS;
    public static final String CLASS_FIRST = AirlineUtils.CLASS_FIRST;

    private final Flight flight;
    private final Passenger passenger;
    private final String seatClass;
    private final double price;

    private FlightTicket(Flight flight, Passenger passenger, String seatClass, double price) {
        super();
        this.flight = AirlineUtils.validateFlight(flight);
        this.passenger = AirlineUtils.validatePassenger(passenger);
        this.seatClass = AirlineUtils.validateSeatClass(seatClass);
        this.price = AirlineUtils.validatePrice(price);
    }

    public static FlightTicket of(Flight flight, Passenger passenger, String seatClass, double price) {
        return new FlightTicket(flight, passenger, seatClass, price);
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
        if (o == null || getClass() != o.getClass()) return false;
        FlightTicket other = (FlightTicket) o;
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
                ", price=" + AirlineUtils.formatMoney(price) +
                ", createdAt=" + AirlineUtils.formatDateTime(getCreatedAt()) +
                '}';
    }
}