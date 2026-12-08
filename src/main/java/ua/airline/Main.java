package ua.airline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.io.AirportLoader;
import ua.airline.io.PassengerLoader;
import ua.airline.model.Airport;
import ua.airline.model.Flight;
import ua.airline.model.FlightStatus;
import ua.airline.model.Passenger;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        AirportLoader airportLoader = new AirportLoader();
        PassengerLoader passengerLoader = new PassengerLoader();

        System.out.println("=== 1. Читання CSV-файлу з коректними та некоректними рядками ===");
        List<Airport> airports = airportLoader.loadAirports(Path.of("data", "airports.csv"));
        System.out.println("Завантажено коректних аеропортів: " + airports.size());
        for (Airport airport : airports) {
            System.out.println("  - " + airport.iataCode() + " (" + airport.cityName() + ")");
        }

        List<Passenger> passengers = passengerLoader.loadPassengers(Path.of("data", "passengers.csv"));
        System.out.println("Завантажено коректних пасажирів: " + passengers.size());

        System.out.println("\n=== 2. Спроба прочитати відсутній файл ===");
        List<Airport> missingFileAirports = airportLoader.loadAirports(Path.of("data", "no_such_file.csv"));
        System.out.println("Програма не впала. Отримано записів: " + missingFileAirports.size());

        System.out.println("\n=== 3. Некоректне значення в сеттері змінюваного класу та його обробка ===");
        Airport dep = airports.size() >= 2 ? airports.get(0) : Airport.of("KBP", "Kyiv");
        Airport arr = airports.size() >= 2 ? airports.get(1) : Airport.of("WAW", "Warsaw");
        Flight flight = new Flight(
                "PS-101",
                dep,
                arr,
                LocalDateTime.of(2026, 12, 20, 9, 30),
                LocalDateTime.of(2026, 12, 20, 11, 10),
                FlightStatus.SCHEDULED
        );
        System.out.println("Початковий статус рейсу: " + flight.getStatus());
        try {
            flight.setStatus(null);
        } catch (IllegalArgumentException ex) {
            System.out.println("Помилка при виклику setStatus(null): " + ex.getMessage());
        }
        System.out.println("Поточний статус рейсу після помилки: " + flight.getStatus());

        System.out.println("\n=== 4. Логування всіх трьох рівнів (INFO, WARN, ERROR) ===");
        log.info("INFO log check: main scenario execution in progress");
        log.warn("WARN log check: sample warning during demonstration");
        log.error("ERROR log check: sample error event during demonstration");
    }
}