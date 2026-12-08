package ua.airline.web;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.airline.model.Airport;
import ua.airline.model.Passenger;
import ua.airline.repository.AirportRepository;
import ua.airline.repository.PassengerRepository;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ApiServerLab7Test {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    private AirportRepository airportRepo;
    private PassengerRepository passengerRepo;
    private ApiServer server;
    private HttpClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() throws Exception {
        airportRepo = new AirportRepository();
        passengerRepo = new PassengerRepository();

        airportRepo.add(new Airport("KBP", "Kyiv", 4, "UA"));
        airportRepo.add(new Airport("WAW", "Warsaw", 2, "PL"));
        airportRepo.add(new Airport("MUC", "Munich", 5, "DE"));

        passengerRepo.add(new Passenger("AA100100", "Olena Koval", LocalDate.of(1995, 5, 12), "olena@example.com", 120));
        passengerRepo.add(new Passenger("BB200200", "Ivan Melnyk", LocalDate.of(2001, 8, 24), "ivan@example.com", 45));

        server = new ApiServer(0, airportRepo, passengerRepo);
        server.start();

        assertTrue(server.port() > 0, "Ephemeral port should be assigned after start");
        baseUrl = "http://localhost:" + server.port();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    void tearDown() throws Exception {
        if (server != null) {
            server.stop();
        }
    }

    @Test
    @DisplayName("GET collection returns 200, JSON array of expected size, and UTF-8 JSON content type")
    void getCollectionReturnsOkAndUtf8Json() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports"))
                .GET()
                .build());

        assertEquals(200, response.statusCode());
        String contentType = response.headers().firstValue("Content-Type").orElse("");
        assertTrue(contentType.toLowerCase().contains("application/json"));
        assertTrue(contentType.toLowerCase().contains("charset=utf-8"));

        JsonNode array = MAPPER.readTree(response.body());
        assertTrue(array.isArray());
        assertEquals(3, array.size());
    }

    @Test
    @DisplayName("GET by identity returns 200 for existing item and 404 ApiError for missing item")
    void getByIdentityFoundAndNotFound() throws Exception {
        HttpResponse<String> okResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports/KBP"))
                .GET()
                .build());
        assertEquals(200, okResponse.statusCode());
        assertEquals("KBP", MAPPER.readTree(okResponse.body()).get("iataCode").asText());

        HttpResponse<String> missingResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports/UNKNOWN"))
                .GET()
                .build());
        assertEquals(404, missingResponse.statusCode());
        JsonNode error = MAPPER.readTree(missingResponse.body());
        assertEquals(404, error.get("status").asInt());
        assertEquals("Not Found", error.get("error").asText());
        assertTrue(error.has("violations"));
    }

    @Test
    @DisplayName("POST valid entity returns 201 with Location header and GET via Location returns created entity")
    void postValidEntityCreatesAndLocationWorks() throws Exception {
        String payload = MAPPER.writeValueAsString(new Airport("FRA", "Frankfurt", 5, "DE"));

        HttpResponse<String> postResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build());

        assertEquals(201, postResponse.statusCode());
        String location = postResponse.headers().firstValue("Location").orElse(null);
        assertNotNull(location);
        assertTrue(location.endsWith("/api/airports/FRA"));

        HttpResponse<String> getResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + location))
                .GET()
                .build());
        assertEquals(200, getResponse.statusCode());
        assertEquals("FRA", MAPPER.readTree(getResponse.body()).get("iataCode").asText());
        assertEquals(4, airportRepo.size());
    }

    @Test
    @DisplayName("POST invalid entity returns 400 with multiple violations and does not modify repository")
    void postInvalidEntityReturnsBadRequestWithViolations() throws Exception {
        int initialSize = passengerRepo.size();
        String invalidPayload = """
                {
                  "passportSeriesNum": "bad",
                  "fullName": "",
                  "birthDate": "2015-01-10",
                  "email": "not-an-email",
                  "loyaltyPoints": 500
                }
                """;

        HttpResponse<String> response = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/passengers"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(invalidPayload))
                .build());

        assertEquals(400, response.statusCode());
        JsonNode body = MAPPER.readTree(response.body());
        assertEquals(400, body.get("status").asInt());
        assertTrue(body.get("violations").isArray());
        assertTrue(body.get("violations").size() >= 2, "Expected multiple constraint violations");
        assertEquals(initialSize, passengerRepo.size());
    }

    @Test
    @DisplayName("POST duplicate identity returns 409 Conflict without changing repository size")
    void postDuplicateIdentityReturnsConflict() throws Exception {
        int initialSize = airportRepo.size();
        String duplicatePayload = MAPPER.writeValueAsString(new Airport("KBP", "Kyiv", 4, "UA"));

        HttpResponse<String> response = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(duplicatePayload))
                .build());

        assertEquals(409, response.statusCode());
        assertEquals("Conflict", MAPPER.readTree(response.body()).get("error").asText());
        assertEquals(initialSize, airportRepo.size());
    }

    @Test
    @DisplayName("POST malformed JSON returns 400 rather than 500")
    void postMalformedJsonReturnsBadRequest() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{not-valid-json"))
                .build());

        assertEquals(400, response.statusCode());
        assertEquals(400, MAPPER.readTree(response.body()).get("status").asInt());
    }

    @Test
    @DisplayName("POST with text/plain Content-Type returns 415 Unsupported Media Type")
    void postUnsupportedMediaTypeReturns415() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports"))
                .header("Content-Type", "text/plain")
                .POST(HttpRequest.BodyPublishers.ofString("KBP,Kyiv,4,UA"))
                .build());

        assertEquals(415, response.statusCode());
        assertEquals("Unsupported Media Type", MAPPER.readTree(response.body()).get("error").asText());
    }

    @Test
    @DisplayName("PUT updates existing item (200), returns 404 for missing item, and 400 on identity mismatch")
    void putExistingMissingAndMismatchedIdentity() throws Exception {
        String updatedKbp = MAPPER.writeValueAsString(new Airport("KBP", "Kyiv Boryspil", 5, "UA"));
        HttpResponse<String> okResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports/KBP"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(updatedKbp))
                .build());
        assertEquals(200, okResponse.statusCode());
        assertEquals("Kyiv Boryspil", MAPPER.readTree(okResponse.body()).get("cityName").asText());

        String missingItem = MAPPER.writeValueAsString(new Airport("LWO", "Lviv", 2, "UA"));
        HttpResponse<String> notFoundResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports/LWO"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(missingItem))
                .build());
        assertEquals(404, notFoundResponse.statusCode());

        String mismatchedBody = MAPPER.writeValueAsString(new Airport("WAW", "Kyiv", 3, "UA"));
        HttpResponse<String> mismatchResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports/KBP"))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(mismatchedBody))
                .build());
        assertEquals(400, mismatchResponse.statusCode());
    }

    @Test
    @DisplayName("DELETE removes existing item with 204 and subsequent GET returns 404")
    void deleteExistingItemThenGetReturnsNotFound() throws Exception {
        HttpResponse<String> deleteResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports/MUC"))
                .DELETE()
                .build());
        assertEquals(204, deleteResponse.statusCode());
        assertTrue(deleteResponse.body().isEmpty());

        HttpResponse<String> getAfterDelete = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports/MUC"))
                .GET()
                .build());
        assertEquals(404, getAfterDelete.statusCode());
    }

    @Test
    @DisplayName("Unsupported HTTP method returns 405 in ApiError JSON format")
    void unsupportedMethodReturns405ApiError() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports/KBP"))
                .method("PATCH", HttpRequest.BodyPublishers.noBody())
                .build());

        assertEquals(405, response.statusCode());
        JsonNode body = MAPPER.readTree(response.body());
        assertEquals(405, body.get("status").asInt());
        assertEquals("Method Not Allowed", body.get("error").asText());
    }

    @Test
    @DisplayName("ASC and DESC sort order produce reversed lists; unknown sort returns 400")
    void sortAscDescAndInvalidSort() throws Exception {
        HttpResponse<String> ascResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports?sort=hubRating&order=ASC"))
                .GET()
                .build());
        HttpResponse<String> descResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports?sort=hubRating&order=DESC"))
                .GET()
                .build());

        assertEquals(200, ascResponse.statusCode());
        assertEquals(200, descResponse.statusCode());

        JsonNode ascList = MAPPER.readTree(ascResponse.body());
        JsonNode descList = MAPPER.readTree(descResponse.body());
        assertEquals(ascList.size(), descList.size());
        assertEquals(ascList.get(0).get("iataCode").asText(),
                descList.get(descList.size() - 1).get("iataCode").asText());

        HttpResponse<String> badSortResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports?sort=unknownField"))
                .GET()
                .build());
        assertEquals(400, badSortResponse.statusCode());
    }

    @Test
    @DisplayName("Range filter and pagination return expected subset")
    void rangeFilterAndPaginationReturnExpectedSubset() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/airports?minRating=3&maxRating=5&sort=hubRating&order=ASC&limit=1&offset=1"))
                .GET()
                .build());

        assertEquals(200, response.statusCode());
        JsonNode result = MAPPER.readTree(response.body());
        assertEquals(1, result.size());
        assertEquals("MUC", result.get(0).get("iataCode").asText());
    }

    @Test
    @DisplayName("Cyrillic text in POST and GET round-trips without corruption")
    void cyrillicTextRoundTripsIntact() throws Exception {
        String cyrillicName = "Олена Шевченко-Коваленко";
        Passenger passenger = new Passenger("CC300300", cyrillicName, LocalDate.of(1998, 3, 15), "olena.sh@example.com", 25);
        String payload = MAPPER.writeValueAsString(passenger);

        HttpResponse<String> postResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/passengers"))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(payload, StandardCharsets.UTF_8))
                .build());
        assertEquals(201, postResponse.statusCode());

        String encodedId = URLEncoder.encode("CC300300", StandardCharsets.UTF_8);
        HttpResponse<String> getResponse = send(HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + "/api/passengers/" + encodedId))
                .GET()
                .build());
        assertEquals(200, getResponse.statusCode());
        assertEquals(cyrillicName, MAPPER.readTree(getResponse.body()).get("fullName").asText());
    }

    @Test
    @DisplayName("Concurrent POST requests with same identity yield exactly one 201 and rest 409")
    void concurrentPostWithSameIdentityYieldsSingle201() throws Exception {
        String payload = MAPPER.writeValueAsString(new Airport("CDG", "Paris", 4, "FR"));
        int threadCount = 6;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);

        try {
            List tasks = new ArrayList();
            for (int i = 0; i < threadCount; i++) {
                Callable task = () -> {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(baseUrl + "/api/airports"))
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(payload))
                            .build();
                    return send(request).statusCode();
                };
                tasks.add(task);
            }

            List futures = pool.invokeAll(tasks);
            List statuses = new ArrayList();
            for (Object obj : futures) {
                Future future = (Future) obj;
                statuses.add(future.get());
            }

            long createdCount = statuses.stream().filter(s -> Integer.valueOf(201).equals(s)).count();
            long conflictCount = statuses.stream().filter(s -> Integer.valueOf(409).equals(s)).count();

            assertEquals(1L, createdCount, "Exactly one concurrent POST should succeed with 201");
            assertEquals(threadCount - 1L, conflictCount, "Remaining concurrent POSTs should return 409");
            assertFalse(statuses.stream().anyMatch(s -> ((Integer) s) >= 500), "No 5xx errors expected");
            assertNotEquals(0, airportRepo.size());
        } finally {
            pool.shutdownNow();
        }
    }

    private HttpResponse<String> send(HttpRequest request) throws IOException, InterruptedException {
        return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
}