package ua.airline;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import ua.airline.exception.InvalidDataException;
import ua.airline.io.AirportLoader;
import ua.airline.io.PassengerLoader;
import ua.airline.model.Airport;
import ua.airline.model.Flight;
import ua.airline.model.FlightStatus;
import ua.airline.model.Passenger;
import ua.airline.model.SeatClass;
import ua.airline.util.AirlineUtils;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AirlineLab3Test {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Should create valid Airport and Passenger objects")
    void shouldCreateValidObjects() {
        Airport airport = Airport.of("KBP", "Kyiv");
        Passenger passenger = new Passenger("AB123456", "Vasylyna Horietova", LocalDate.of(2006, 4, 19));

        assertEquals("KBP", airport.iataCode());
        assertEquals("Kyiv", airport.cityName());
        assertEquals("AB123456", passenger.passportSeriesNum());
    }

    @Test
    @DisplayName("Should load valid airports and skip invalid rows in CSV")
    void shouldLoadValidAirportsAndSkipInvalidRows() throws Exception {
        Path csv = tempDir.resolve("airports.csv");
        Files.writeString(csv, String.join("\n",
                "iataCode,cityName",
                "KBP,Kyiv",
                "BAD1,London",
                "WAW,Warsaw",
                "CDG,"
        ), StandardCharsets.UTF_8);

        List<Airport> loaded = new AirportLoader().loadAirports(csv);

        assertEquals(2, loaded.size());
        assertEquals("KBP", loaded.get(0).iataCode());
        assertEquals("WAW", loaded.get(1).iataCode());
    }

    @Test
    @DisplayName("Should construct InvalidDataException with message and cause and include line number in loader")
    void shouldHandleInvalidDataExceptionWithLineNumberAndCause() throws Exception {
        InvalidDataException rootCause = new InvalidDataException("Bad date format");
        InvalidDataException wrapped = new InvalidDataException("Line 3: invalid passenger", rootCause);
        assertTrue(wrapped.getMessage().contains("3"));
        assertEquals(rootCause, wrapped.getCause());

        Path csv = tempDir.resolve("passengers.csv");
        Files.writeString(csv, String.join("\n",
                "passportSeriesNum,fullName,birthDate",
                "AB123456,Vasylyna Horietova,invalid-date"
        ), StandardCharsets.UTF_8);

        List<Passenger> loaded = new PassengerLoader().loadPassengers(csv);
        assertTrue(loaded.isEmpty());
    }

    @Test
    @DisplayName("Should report constraint violations for invalid domain objects via Validator")
    void shouldReportViolationsForInvalidDomainObjects() {
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

        assertFalse(validator.validate(Airport.of("12", "Kyiv")).isEmpty());
        assertFalse(validator.validate(
                new Passenger("AB123456", "Future Traveler", LocalDate.now().plusDays(1))).isEmpty());
    }

    @Test
    @DisplayName("Should handle missing CSV file gracefully and return empty list")
    void shouldReturnEmptyListWhenFileIsMissing() {
        Path missingFile = tempDir.resolve("missing.csv");
        List<Airport> loaded = new AirportLoader().loadAirports(missingFile);

        assertTrue(loaded.isEmpty());
    }

    @Test
    @DisplayName("Should compute flight duration, route, status action, and ticket fare accurately")
    void shouldComputeDomainMethodsCorrectly() {
        Airport kbp = Airport.of("KBP", "Kyiv");
        Airport waw = Airport.of("WAW", "Warsaw");
        Flight flight = new Flight(
                "PS-101",
                kbp,
                waw,
                LocalDateTime.of(2026, 12, 20, 10, 0),
                LocalDateTime.of(2026, 12, 20, 11, 45),
                FlightStatus.BOARDING
        );

        assertEquals(105L, AirlineUtils.flightDurationMinutes(flight));
        assertEquals("KBP \u2192 WAW", AirlineUtils.route(flight));
        assertEquals("Proceed to boarding gate", AirlineUtils.availableAction(flight.getStatus()));
        assertEquals(5500.0, AirlineUtils.calculateFare(2500.0, SeatClass.BUSINESS), 0.001);
    }
}