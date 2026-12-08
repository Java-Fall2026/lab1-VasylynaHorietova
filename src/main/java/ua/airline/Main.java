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

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) throws IOException {
        System.out.println("=== 1. Читання конфігурації ===");
        AppConfig config = new AppConfig("app.properties");
        Path airportsPath = config.getPath("airports.file");
        Path passengersPath = config.getPath("passengers.file");
        Path brokenPath = config.getPath("broken.file");
        Path exportedAirportsPath = config.getPath("exported.airports.file");
        System.out.println("Шляхи завантажено з app.properties.");

        System.out.println("\n=== 2. Завантаження файлів аеропортів і пасажирів ===");
        DataLoader loader = new DataLoader();
        AirportRepository airportRepo = new AirportRepository();
        PassengerRepository passengerRepo = new PassengerRepository();

        LoadResult<Airport> airportResult =
                loader.loadIntoRepository(airportsPath, Airport.class, Airport::iataCode, airportRepo);
        LoadResult<Passenger> passengerResult =
                loader.loadIntoRepository(passengersPath, Passenger.class, Passenger::passportSeriesNum, passengerRepo);

        System.out.printf("Аеропорти -> прочитано: %d, додано: %d, відкинуто: %d%n",
                airportResult.readCount(), airportResult.addedCount(), airportResult.rejectedCount());
        System.out.printf("Пасажири  -> прочитано: %d, додано: %d, відкинуто: %d%n",
                passengerResult.readCount(), passengerResult.addedCount(), passengerResult.rejectedCount());

        System.out.println("\n=== 3. Відкинуті записи ===");
        airportResult.rejected().forEach(r -> System.out.printf(
                "Аеропорти [запис #%d, поле '%s']: %s%n", r.recordIndex(), r.field(), r.reason()));
        passengerResult.rejected().forEach(r -> System.out.printf(
                "Пасажири  [запис #%d, поле '%s']: %s%n", r.recordIndex(), r.field(), r.reason()));

        System.out.println("\n=== 4. Спроба завантажити broken.json ===");
        AirportRepository dummyRepo = new AirportRepository();
        LoadResult<Airport> brokenResult =
                loader.loadIntoRepository(brokenPath, Airport.class, Airport::iataCode, dummyRepo);
        System.out.printf("broken.json -> прочитано: %d, додано: %d, відкинуто: %d%n",
                brokenResult.readCount(), brokenResult.addedCount(), brokenResult.rejectedCount());

        System.out.println("\n=== 5. Зміна вмісту репозиторію та збереження у новий файл ===");
        airportRepo.add(Airport.of("OSL", "Oslo"));
        FileStorage<Airport> airportStorage = new FileStorage<>(Airport.class);
        List<Airport> snapshotBeforeSave = airportRepo.findAllSortedByCityName();
        airportStorage.save(exportedAirportsPath, snapshotBeforeSave);
        System.out.println("Збережено аеропортів у файл: " + snapshotBeforeSave.size());

        System.out.println("\n=== 6. Повторне завантаження збереженого файлу ===");
        List<Airport> reloaded = airportStorage.load(exportedAirportsPath);
        System.out.println("Вміст після повторного завантаження збігається: " + snapshotBeforeSave.equals(reloaded));

        System.out.println("\n=== 7. Підсумкове логування ===");
        log.info("Lab 6 finished: airportsInRepo={}, passengersInRepo={}",
                airportRepo.size(), passengerRepo.size());
    }
}