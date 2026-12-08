package ua.airline.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.airline.model.Airport;
import ua.airline.model.Flight;
import ua.airline.model.FlightStatus;
import ua.airline.model.Passenger;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GenericRepositoryTest {

    @Test
    @DisplayName("Should store item and find it by identity via findByIdentity")
    void shouldAddAndFindByIdentity() {
        GenericRepository<Airport> repo = new GenericRepository<>(Airport.class, Airport::iataCode);
        Airport kbp = Airport.of("KBP", "Kyiv");

        repo.add(kbp);
        Optional<Airport> found = repo.findByIdentity("KBP");

        assertTrue(found.isPresent());
        assertEquals("Kyiv", found.get().cityName());
        assertEquals(1, repo.size());
    }

    @Test
    @DisplayName("Should return empty Optional when identity is not found")
    void shouldReturnEmptyOptionalWhenMissing() {
        GenericRepository<Airport> repo = new GenericRepository<>(Airport.class, Airport::iataCode);

        Optional<Airport> found = repo.findByIdentity("UNKNOWN");

        assertTrue(found.isEmpty());
    }

    @Test
    @DisplayName("Should throw DuplicateIdentityException containing identity and type name on duplicate add")
    void shouldThrowDuplicateIdentityExceptionOnDuplicateAdd() {
        GenericRepository<Airport> repo = new GenericRepository<>(Airport.class, Airport::iataCode);
        repo.add(Airport.of("KBP", "Kyiv"));

        DuplicateIdentityException ex = assertThrows(
                DuplicateIdentityException.class,
                () -> repo.add(Airport.of("KBP", "Boryspil"))
        );

        assertTrue(ex.getMessage().contains("KBP"));
        assertTrue(ex.getMessage().contains("Airport"));
    }

    @Test
    @DisplayName("Should return false and keep size unchanged when addIfAbsent receives existing identity")
    void shouldReturnFalseOnAddIfAbsentForDuplicate() {
        GenericRepository<Passenger> repo = new GenericRepository<>(
                Passenger.class, Passenger::passportSeriesNum
        );
        Passenger p1 = new Passenger("AB123456", "Alice", LocalDate.of(2000, 1, 1));
        Passenger p2 = new Passenger("AB123456", "Alice Updated", LocalDate.of(2000, 1, 1));

        assertTrue(repo.addIfAbsent(p1));
        assertFalse(repo.addIfAbsent(p2));
        assertEquals(1, repo.size());
    }

    @Test
    @DisplayName("Should remove existing item and return false for missing item on removeByIdentity")
    void shouldRemoveExistingAndHandleMissingIdentity() {
        GenericRepository<Airport> repo = new GenericRepository<>(Airport.class, Airport::iataCode);
        repo.add(Airport.of("WAW", "Warsaw"));

        assertTrue(repo.removeByIdentity("WAW"));
        assertFalse(repo.removeByIdentity("WAW"));
        assertEquals(0, repo.size());
    }

    @Test
    @DisplayName("Should not allow mutating repository state through list returned by findAll")
    void shouldProtectRepositoryStateFromFindAllMutation() {
        GenericRepository<Airport> repo = new GenericRepository<>(Airport.class, Airport::iataCode);
        repo.add(Airport.of("FRA", "Frankfurt"));

        List<Airport> snapshot = repo.findAll();
        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertEquals(1, repo.size());
    }

    @Test
    @DisplayName("Should work across multiple domain types including record and mutable class")
    void shouldSupportMultipleDomainTypes() {
        GenericRepository<Airport> airportRepo = new GenericRepository<>(Airport.class, Airport::iataCode);
        GenericRepository<Passenger> passengerRepo = new GenericRepository<>(
                Passenger.class, Passenger::passportSeriesNum
        );
        GenericRepository<Flight> flightRepo = new GenericRepository<>(Flight.class, Flight::getFlightNumber);

        Airport kbp = Airport.of("KBP", "Kyiv");
        Airport waw = Airport.of("WAW", "Warsaw");
        airportRepo.add(kbp);
        airportRepo.add(waw);

        passengerRepo.add(new Passenger("CD987654", "Bob", LocalDate.of(1998, 5, 10)));

        Flight flight = new Flight(
                "PS-505",
                kbp,
                waw,
                LocalDateTime.of(2026, 12, 22, 8, 0),
                LocalDateTime.of(2026, 12, 22, 9, 30),
                FlightStatus.SCHEDULED
        );
        flightRepo.add(flight);

        assertEquals(2, airportRepo.size());
        assertEquals(1, passengerRepo.size());
        assertEquals(1, flightRepo.size());
        assertEquals("PS-505", flightRepo.findByIdentity("PS-505").orElseThrow().getFlightNumber());
    }

    @Test
    @DisplayName("Should throw IllegalArgumentException on null item or blank identity")
    void shouldThrowIllegalArgumentExceptionOnNullOrBlankIdentity() {
        GenericRepository<Airport> repo = new GenericRepository<>(Airport.class, Airport::iataCode);

        assertThrows(IllegalArgumentException.class, () -> repo.add(null));
        assertThrows(IllegalArgumentException.class, () -> repo.add(Airport.of("   ", "Kyiv")));
    }
}