package ua.airline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.io.AirportLoader;
import ua.airline.model.Airport;
import ua.airline.model.Flight;
import ua.airline.model.FlightStatus;
import ua.airline.model.Passenger;
import ua.airline.repository.DuplicateIdentityException;
import ua.airline.repository.GenericRepository;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.out.println("=== 1. Три репозиторії різних типів та пошук за identity ===");
        GenericRepository<Airport> airportRepo = new GenericRepository<>(Airport.class, Airport::iataCode);
        GenericRepository<Passenger> passengerRepo = new GenericRepository<>(
                Passenger.class, Passenger::passportSeriesNum
        );
        GenericRepository<Flight> flightRepo = new GenericRepository<>(Flight.class, Flight::getFlightNumber);

        Airport kbp = Airport.of("KBP", "Kyiv");
        Airport waw = Airport.of("WAW", "Warsaw");
        airportRepo.add(kbp);
        airportRepo.add(waw);

        passengerRepo.add(new Passenger("AB123456", "Vasylyna Horietova", LocalDate.of(2006, 4, 19)));

        Flight flight = new Flight(
                "PS-101",
                kbp,
                waw,
                LocalDateTime.of(2026, 12, 20, 10, 0),
                LocalDateTime.of(2026, 12, 20, 11, 40),
                FlightStatus.SCHEDULED
        );
        flightRepo.add(flight);

        Optional<Airport> foundAirport = airportRepo.findByIdentity("KBP");
        Optional<Airport> missingAirport = airportRepo.findByIdentity("JFK");
        System.out.println("Пошук KBP: " + (foundAirport.isPresent() ? foundAirport.get().cityName() : "не знайдено"));
        System.out.println("Пошук JFK: " + (missingAirport.isPresent() ? missingAirport.get().cityName() : "не знайдено"));

        System.out.println("\n=== 2. Наповнення репозиторію з CSV-файлу ===");
        GenericRepository<Airport> csvAirportRepo = new GenericRepository<>(Airport.class, Airport::iataCode);
        List<Airport> loadedFromCsv = new AirportLoader().loadAirports(Path.of("data", "airports.csv"));
        for (Airport item : loadedFromCsv) {
            try {
                csvAirportRepo.add(item);
            } catch (DuplicateIdentityException ex) {
                System.out.println("Пропущено дублікат із CSV: " + ex.getMessage());
            }
        }
        System.out.println("Усього в csvAirportRepo після завантаження: " + csvAirportRepo.size());

        System.out.println("\n=== 3. Додавання дубліката через add та addIfAbsent ===");
        try {
            airportRepo.add(Airport.of("KBP", "Kyiv Duplicate"));
        } catch (DuplicateIdentityException ex) {
            System.out.println("add() кинув виняток: " + ex.getMessage());
        }
        boolean addedByAbsent = airportRepo.addIfAbsent(Airport.of("KBP", "Kyiv Duplicate"));
        System.out.println("addIfAbsent() для наявного KBP повернув: " + addedByAbsent + ", розмір: " + airportRepo.size());

        System.out.println("\n=== 4. Видалення наявного та відсутнього елемента ===");
        boolean removedExisting = airportRepo.removeByIdentity("WAW");
        boolean removedMissing = airportRepo.removeByIdentity("NON_EXISTENT");
        System.out.println("Видалення WAW: " + removedExisting + ", видалення NON_EXISTENT: " + removedMissing);
        System.out.println("Залишилось аеропортів у airportRepo: " + airportRepo.size());

        System.out.println("\n=== 5. Логування всіх трьох рівнів (INFO, WARN, ERROR) ===");
        log.info("INFO log: repository demo completed with {} airports", airportRepo.size());
        log.warn("WARN log: sample warning during Lab 4 demonstration");
        try {
            airportRepo.add(null);
        } catch (IllegalArgumentException ex) {
            log.error("ERROR log: invalid argument caught in Main: {}", ex.getMessage());
        }
    }
}