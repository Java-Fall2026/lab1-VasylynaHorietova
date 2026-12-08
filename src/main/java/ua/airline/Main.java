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

        Airport kbp = Airport.of("kbp", "Kyiv");
        Airport waw = Airport.of("waw", "Warsaw");
        System.out.println(kbp);
        System.out.println(waw);

        Passenger passenger = new Passenger(
                "AB123456",
                "Василина Горєтова",
                LocalDate.of(2006, 4, 19)
        );
        System.out.println(passenger);

        LocalDateTime departure = LocalDateTime.of(2026, 12, 20, 9, 30);
        LocalDateTime arrival = LocalDateTime.of(2026, 12, 20, 11, 10);
        Flight flight = new Flight("PS-101", kbp, waw, departure, arrival, "scheduled");
        System.out.println(flight);
        System.out.println("Маршрут: " + AirlineUtils.route(flight));
        System.out.println("Тривалість (хв): " + AirlineUtils.flightDurationMinutes(flight));

        flight.setStatus("boarding");
        System.out.println("Новий статус рейсу: " + flight.getStatus());

        FlightTicket t1 = FlightTicket.of(flight, passenger, "economy", 2800.0);
        FlightTicket t2 = FlightTicket.of(flight, passenger, "business", 6400.0);
        System.out.println(t1);
        System.out.println("t1.equals(t2): " + t1.equals(t2));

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
        checkFailure("Невалідний статус", () -> flight.setStatus("FLYING"));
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