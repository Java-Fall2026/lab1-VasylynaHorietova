package ua.airline;

import ua.airline.model.Airport;
import ua.airline.model.Flight;
import ua.airline.model.FlightStatus;
import ua.airline.model.FlightTicket;
import ua.airline.model.Passenger;
import ua.airline.model.SeatClass;
import ua.airline.util.AirlineUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== 1. Створення record і звернення до компонентів ===");
        Airport kbp = Airport.of("  kbp ", "Kyiv");
        Airport waw = Airport.of("waw", "Warsaw");
        Passenger passenger = new Passenger(
                "AB123456",
                "Василина Горєтова",
                LocalDate.of(2006, 4, 19)
        );
        System.out.println("Аеропорт: код=" + kbp.iataCode() + ", місто=" + kbp.cityName());
        System.out.println("Пасажир: паспорт=" + passenger.passportSeriesNum()
                + ", ПІБ=" + passenger.fullName()
                + ", дата народження=" + passenger.birthDate());

        System.out.println("\n=== 2. Робота з enum (values(), власне поле, valueOf у try/catch) ===");
        for (SeatClass seatClass : SeatClass.values()) {
            System.out.println("Клас " + seatClass.name() + ", коефіцієнт ціни: " + seatClass.getPriceFactor());
        }
        try {
            SeatClass.valueOf("VIP_ULTRA");
            System.out.println("[FAIL] valueOf мав кинути виняток");
        } catch (IllegalArgumentException ex) {
            System.out.println("[OK] Невалідне значення SeatClass.valueOf -> " + ex.getMessage());
        }

        System.out.println("\n=== 3. Switch-вирази ===");
        LocalDateTime departure = LocalDateTime.of(2026, 12, 20, 9, 30);
        LocalDateTime arrival = LocalDateTime.of(2026, 12, 20, 11, 10);
        Flight flight = new Flight("PS-101", kbp, waw, departure, arrival, FlightStatus.SCHEDULED);
        System.out.println("Маршрут: " + AirlineUtils.route(flight)
                + ", тривалість (хв): " + AirlineUtils.flightDurationMinutes(flight));
        System.out.println("Дія для статусу " + flight.getStatus() + ": "
                + AirlineUtils.availableAction(flight.getStatus()));
        flight.setStatus(FlightStatus.BOARDING);
        System.out.println("Дія після зміни статусу на " + flight.getStatus() + ": "
                + AirlineUtils.availableAction(flight.getStatus()));
        double businessPrice = AirlineUtils.calculateFare(2500.0, SeatClass.BUSINESS);
        System.out.println("Вартість бізнес-квитка від бази 2500.0: " + AirlineUtils.formatMoney(businessPrice));

        System.out.println("\n=== 4. Невалідний record у try/catch ===");
        try {
            new Airport("KB1", "Kyiv");
            System.out.println("[FAIL] Очікувався IllegalArgumentException для Airport");
        } catch (IllegalArgumentException ex) {
            System.out.println("[OK] Невалідний Airport -> " + ex.getMessage());
        }

        try {
            new Passenger("AB123456", "   ", LocalDate.of(2000, 1, 1));
            System.out.println("[FAIL] Очікувався IllegalArgumentException для Passenger");
        } catch (IllegalArgumentException ex) {
            System.out.println("[OK] Невалідний Passenger -> " + ex.getMessage());
        }

        try {
            FlightTicket.of(flight, passenger, SeatClass.ECONOMY, -50.0);
            System.out.println("[FAIL] Очікувався IllegalArgumentException для FlightTicket");
        } catch (IllegalArgumentException ex) {
            System.out.println("[OK] Невалідний FlightTicket -> " + ex.getMessage());
        }

        System.out.println("\n=== 5. equals і hashCode двох однакових record ===");
        Airport kbpCopy = Airport.of("KBP", "Kyiv");
        System.out.println("kbp.equals(kbpCopy): " + kbp.equals(kbpCopy));
        System.out.println("Однакові hashCode: " + (kbp.hashCode() == kbpCopy.hashCode())
                + " (" + kbp.hashCode() + " vs " + kbpCopy.hashCode() + ")");

        // Does not compile because record components are implicitly final and immutable:
        // kbp.iataCode() = "WAW";

        System.out.println("\n=== 6. Згенерований toString() для record ===");
        FlightTicket ticket = FlightTicket.of(flight, passenger, SeatClass.ECONOMY, 2500.0);
        System.out.println(ticket.toString());
        System.out.println(passenger.toString());
    }
}