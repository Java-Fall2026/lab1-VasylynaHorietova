package ua.airline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.io.AppConfig;
import ua.airline.io.DataLoader;
import ua.airline.io.FileStorage;
import ua.airline.io.LoadResult;
import ua.airline.model.Airport;
import ua.airline.model.Passenger;
import ua.airline.repository.AirportRepository;
import ua.airline.repository.PassengerRepository;
import ua.airline.web.ApiServer;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/**
 * Application entry point for Lab 7: loads initial datasets, starts the embedded Jetty REST API,
 * and persists repository snapshots on shutdown.
 */
public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws Exception {
        AppConfig config = new AppConfig("app.properties");
        int port = readServerPort("app.properties");
        Path airportsInput = config.getPath("airports.file");
        Path passengersInput = config.getPath("passengers.file");
        Path airportsOutput = config.getPath("output.airports.file");
        Path passengersOutput = config.getPath("output.passengers.file");

        DataLoader loader = new DataLoader();
        AirportRepository airportRepo = new AirportRepository();
        PassengerRepository passengerRepo = new PassengerRepository();

        LoadResult<Airport> airportResult = loader.loadIntoRepository(
                airportsInput, Airport.class, Airport::iataCode, airportRepo);
        LoadResult<Passenger> passengerResult = loader.loadIntoRepository(
                passengersInput, Passenger.class, Passenger::passportSeriesNum, passengerRepo);

        System.out.printf("Аеропорти -> прочитано: %d, додано: %d, відкинуто: %d%n",
                airportResult.readCount(), airportResult.addedCount(), airportResult.rejectedCount());
        System.out.printf("Пасажири  -> прочитано: %d, додано: %d, відкинуто: %d%n",
                passengerResult.readCount(), passengerResult.addedCount(), passengerResult.rejectedCount());

        ApiServer server = new ApiServer(port, airportRepo, passengerRepo);
        registerShutdownHook(server, airportRepo, passengerRepo, airportsOutput, passengersOutput);

        server.start();
        System.out.printf("Сервер запущено: http://localhost:%d%n", server.port());
    }

    private static int readServerPort(String resourceName) throws IOException {
        Properties props = new Properties();
        try (InputStream in = Main.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in != null) {
                props.load(in);
            } else {
                Path fallback = Path.of("src/main/resources", resourceName);
                if (Files.exists(fallback)) {
                    try (InputStream fileIn = Files.newInputStream(fallback)) {
                        props.load(fileIn);
                    }
                }
            }
        }
        String rawPort = props.getProperty("server.port");
        if (rawPort == null || rawPort.isBlank()) {
            throw new IllegalStateException("Missing required property: server.port");
        }
        return Integer.parseInt(rawPort.trim());
    }

    private static void registerShutdownHook(
            ApiServer server,
            AirportRepository airportRepo,
            PassengerRepository passengerRepo,
            Path airportsOutput,
            Path passengersOutput
    ) {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Зупинка сервера та збереження даних...");
            try {
                server.stop();
            } catch (Exception ex) {
                log.error("Failed to stop HTTP server cleanly during shutdown", ex);
            }

            try {
                saveSnapshot(airportsOutput, new FileStorage<>(Airport.class), airportRepo.findAll());
                saveSnapshot(passengersOutput, new FileStorage<>(Passenger.class), passengerRepo.findAll());
                System.out.println("Дані репозиторіїв збережено.");
            } catch (IOException ex) {
                log.error("Failed to persist repository data during shutdown", ex);
            }
        }, "lab7-shutdown-hook"));
    }

    private static <T> void saveSnapshot(Path targetFile, FileStorage<T> storage, List<T> items) throws IOException {
        Path parent = targetFile.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        storage.save(targetFile, items);
    }
}