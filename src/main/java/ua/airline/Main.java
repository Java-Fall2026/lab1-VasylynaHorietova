package ua.airline;

import ua.airline.model.Airport;
import ua.airline.model.Flight;
import ua.airline.model.FlightTicket;
import ua.airline.model.Passenger;
import ua.airline.util.AirlineUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Успішні сценарії ===");

        Airport kbp = Airport.of("  kbp ", "Kyiv");
        Airport kbpSameCode = Airport.of("KBP", "Kyiv");
        Airport waw = Airport.of("waw", "Warsaw");

        System.out.println("Нормалізація IATA коду: введено \"  kbp \", отримано \"" + kbp.getIataCode() + "\"");
        System.out.println(kbp);
        System.out.println(waw);

        Passenger passenger = new Passenger(
                "AB123456",
                "Василина Горєтова",
                LocalDate.of(2006, 4, 19)
        );
        Passenger otherPassenger = new Passenger(
                "CD987654",
                "Олена Коваль",
                LocalDate.of(2001, 7, 12)
        );
        System.out.println(passenger);

        LocalDateTime departure = LocalDateTime.of(2026, 12, 20, 9, 30);
        LocalDateTime arrival = LocalDateTime.of(2026, 12, 20, 11, 10);
        Flight flight = new Flight("ps-101", kbp, waw, departure, arrival, Flight.STATUS_SCHEDULED);
        System.out.println(flight);
        System.out.println("Маршрут: " + AirlineUtils.route(flight));
        System.out.println("Тривалість (хв): " + AirlineUtils.flightDurationMinutes(flight));

        flight.setStatus(Flight.STATUS_BOARDING);
        System.out.println("Новий статус рейсу: " + flight.getStatus());

        FlightTicket t1 = FlightTicket.of(flight, passenger, FlightTicket.CLASS_ECONOMY, 2800.0);
        FlightTicket t2 = FlightTicket.of(flight, passenger, FlightTicket.CLASS_BUSINESS, 6400.0);
        FlightTicket t3 = FlightTicket.of(flight, otherPassenger, FlightTicket.CLASS_ECONOMY, 2800.0);
        System.out.println(t1);

        System.out.println("\n=== Порівняння == та hashCode ===");
        System.out.println("kbp == kbpSameCode (різні екземпляри): " + (kbp == kbpSameCode));
        System.out.println("kbp.equals(kbpSameCode): " + kbp.equals(kbpSameCode));
        System.out.println("hashCode однакових аеропортів: " + kbp.hashCode() + " vs " + kbpSameCode.hashCode());
        System.out.println("kbp.equals(waw): " + kbp.equals(waw));
        System.out.println("hashCode різних аеропортів: " + kbp.hashCode() + " vs " + waw.hashCode());
        System.out.println("t1.equals(t2) (однакові flight та passenger): " + t1.equals(t2));
        System.out.println("hashCode t1 vs t2: " + t1.hashCode() + " vs " + t2.hashCode());
        System.out.println("t1.equals(t3) (різні пасажири): " + t1.equals(t3));
        System.out.println("hashCode t1 vs t3: " + t1.hashCode() + " vs " + t3.hashCode());

        // Does not compile because Airport has a private constructor:
        // Airport invalidDirect = new Airport("KBP", "Kyiv");

        System.out.println("\n=== Невдалі сценарії ===");

        checkFailure("Невалідний IATA", () -> Airport.of("KB1", "Kyiv"));
        checkFailure("Порожнє ПІБ", () -> new Passenger("AB123456", "   ", LocalDate.of(2000, 1, 1)));
        checkFailure("Дата народження у майбутньому", () -> new Passenger(
                "AB123456", "Тест", LocalDate.now().plusDays(1)
        ));
        checkFailure("Однакові аеропорти", () -> new Flight(
                "PS-102", kbp, kbp, departure, arrival, Flight.STATUS_SCHEDULED
        ));
        checkFailure("Приліт раніше вильоту", () -> new Flight(
                "PS-103", kbp, waw, arrival, departure, Flight.STATUS_SCHEDULED
        ));

        String statusBeforeInvalidSet = flight.getStatus();
        checkFailure("Невалідний статус", () -> flight.setStatus("FLYING"));
        System.out.println("Статус рейсу після невдалого setStatus: " + flight.getStatus()
                + " (не змінився з " + statusBeforeInvalidSet + ")");

        checkFailure("Невалідний клас квитка", () -> FlightTicket.of(
                flight, passenger, "PREMIUM", 3000.0
        ));
        checkFailure("Ціна <= 0", () -> FlightTicket.of(
                flight, passenger, FlightTicket.CLASS_ECONOMY, -10.0
        ));
    }

    private static void checkFailure(String label, Runnable task) {
        try {
            task.run();
            System.out.println("[FAIL] " + label + " — виняток не виник");
        } catch (IllegalArgumentException ex) {
            System.out.println("[OK] " + label + " -> " + ex.getMessage());
        }
    }
}