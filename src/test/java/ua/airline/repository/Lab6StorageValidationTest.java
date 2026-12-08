package ua.airline.io;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ua.airline.model.Airport;
import ua.airline.model.Passenger;
import ua.airline.repository.AirportRepository;
import ua.airline.repository.PassengerRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Lab6StorageValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    @DisplayName("Should save and load equal list for JSON format")
    void shouldSaveAndLoadJson(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("airports.json");
        FileStorage<Airport> storage = new FileStorage<>(Airport.class);
        List<Airport> original = List.of(
                Airport.of("KBP", "Kyiv"),
                Airport.of("WAW", "Warsaw")
        );

        storage.save(file, original);
        List<Airport> loaded = storage.load(file);

        assertEquals(original, loaded);
    }

    @Test
    @DisplayName("Should save and load equal list for YAML format")
    void shouldSaveAndLoadYaml(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("passengers.yaml");
        FileStorage<Passenger> storage = new FileStorage<>(Passenger.class);
        List<Passenger> original = List.of(
                new Passenger("AB100001", "Vasylyna Horietova", LocalDate.of(2006, 4, 19),
                        "vasylyna@example.com", 1200)
        );

        storage.save(file, original);
        List<Passenger> loaded = storage.load(file);

        assertEquals(original, loaded);
    }

    @Test
    @DisplayName("Should serialize dates as ISO strings rather than numeric arrays")
    void shouldWriteDatesAsIsoStrings(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("passengers.json");
        FileStorage<Passenger> storage = new FileStorage<>(Passenger.class);
        storage.save(file, List.of(
                new Passenger("AB100001", "Vasylyna Horietova", LocalDate.of(2026, 11, 2),
                        "vasylyna@example.com", 100)
        ));

        String content = Files.readString(file);
        assertTrue(content.contains("\"2026-11-02\""));
    }

    @Test
    @DisplayName("Should throw exception for unsupported file extension")
    void shouldThrowForUnknownExtension(@TempDir Path tempDir) {
        Path file = tempDir.resolve("data.xml");
        FileStorage<Airport> storage = new FileStorage<>(Airport.class);

        assertThrows(IllegalArgumentException.class, () -> storage.load(file));
    }

    static Stream<Arguments> invalidStandardCases() {
        return Stream.of(
                Arguments.of(new Airport("", "Kyiv", 5, "UA"), "iataCode"),
                Arguments.of(new Airport("KBP", "", 5, "UA"), "cityName"),
                Arguments.of(new Airport("KBP", "Kyiv", 99, "UA"), "hubRating"),
                Arguments.of(new Passenger("AB100001", "Test User", LocalDate.of(2099, 1, 1),
                        "test@example.com", 10), "birthDate"),
                Arguments.of(new Passenger("AB100001", "Test User", LocalDate.of(2000, 1, 1),
                        "invalid-email", 10), "email"),
                Arguments.of(new Passenger("AB100001", "Test User", LocalDate.of(2000, 1, 1),
                        "test@example.com", -5), "loyaltyPoints")
        );
    }

    @ParameterizedTest
    @MethodSource("invalidStandardCases")
    @DisplayName("Should report constraint violation on expected property for standard annotations")
    void shouldValidateStandardAnnotations(Object candidate, String expectedField) {
        Set<ConstraintViolation<Object>> violations = validator.validate(candidate);

        assertFalse(violations.isEmpty());
        assertTrue(violations.stream().anyMatch(v -> v.getPropertyPath().toString().equals(expectedField)));
    }

    @Test
    @DisplayName("Should pass valid cross-field data and reject invalid cross-field data")
    void shouldValidateCustomCrossFieldConstraint() {
        Passenger valid = new Passenger("AB100001", "Adult User", LocalDate.of(2000, 5, 5),
                "adult@example.com", 1500);
        Passenger invalid = new Passenger("AB100002", "Young High Points", LocalDate.of(2015, 5, 5),
                "young@example.com", 1500);

        assertTrue(validator.validate(valid).isEmpty());
        assertFalse(validator.validate(invalid).isEmpty());
    }

    @Test
    @DisplayName("Should keep only valid items in repository and report rejected count")
    void shouldLoadOnlyValidItemsAndCountRejected(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("mixed-airports.json");
        String json = """
                [
                  { "iataCode": "KBP", "cityName": "Kyiv", "hubRating": 5, "countryCode": "UA" },
                  { "iataCode": "FRA", "cityName": "A", "hubRating": 4, "countryCode": "DE" }
                ]
                """;
        Files.writeString(file, json);

        AirportRepository repo = new AirportRepository();
        LoadResult<Airport> result = new DataLoader(validator)
                .loadIntoRepository(file, Airport.class, Airport::iataCode, repo);

        assertEquals(1, repo.size());
        assertEquals(2, result.readCount());
        assertEquals(1, result.addedCount());
        assertEquals(1, result.rejectedCount());
    }

    @Test
    @DisplayName("Should put duplicate identity into rejected list instead of throwing")
    void shouldRejectDuplicateIdentityWithoutThrowing(@TempDir Path tempDir) throws IOException {
        Path file = tempDir.resolve("dup-airports.json");
        String json = """
                [
                  { "iataCode": "KBP", "cityName": "Kyiv", "hubRating": 5, "countryCode": "UA" },
                  { "iataCode": "KBP", "cityName": "Kyiv", "hubRating": 5, "countryCode": "UA" }
                ]
                """;
        Files.writeString(file, json);

        AirportRepository repo = new AirportRepository();
        LoadResult<Airport> result = new DataLoader(validator)
                .loadIntoRepository(file, Airport.class, Airport::iataCode, repo);

        assertEquals(1, repo.size());
        assertEquals(1, result.rejectedCount());
        assertEquals("identity", result.rejected().get(0).field());
    }

    @Test
    @DisplayName("Should not crash on syntax-broken or missing file")
    void shouldHandleBrokenAndMissingFilesGracefully(@TempDir Path tempDir) throws IOException {
        Path broken = tempDir.resolve("broken.json");
        Files.writeString(broken, "{ not valid json");
        Path missing = tempDir.resolve("does-not-exist.yaml");

        AirportRepository repo = new AirportRepository();
        PassengerRepository passengerRepo = new PassengerRepository();
        DataLoader loader = new DataLoader(validator);

        LoadResult<Airport> brokenRes = loader.loadIntoRepository(broken, Airport.class, Airport::iataCode, repo);
        LoadResult<Passenger> missingRes = loader.loadIntoRepository(
                missing, Passenger.class, Passenger::passportSeriesNum, passengerRepo);

        assertEquals(1, brokenRes.rejectedCount());
        assertEquals(1, missingRes.rejectedCount());
    }

    @Test
    @DisplayName("Should throw exception containing key name when property is missing")
    void shouldThrowWithKeyNameWhenPropertyMissing() throws IOException {
        AppConfig config = new AppConfig("app.properties");

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> config.getPath("non.existent.key"));
        assertTrue(ex.getMessage().contains("non.existent.key"));
    }
}