package ua.airline;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.model.Airport;
import ua.airline.model.Passenger;
import ua.airline.repository.AirportRepository;
import ua.airline.repository.PassengerRepository;
import ua.airline.repository.SortOrder;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Stream;

public class Main {

    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        System.out.println("=== 1. Наповнення двох доменних репозиторіїв ===");
        AirportRepository airportRepo = new AirportRepository();
        airportRepo.addAll(List.of(
                Airport.of("WAW", "Warsaw"),
                Airport.of("KBP", "Kyiv"),
                Airport.of("FRA", "Frankfurt"),
                Airport.of("AMS", "Amsterdam")
        ));

        PassengerRepository passengerRepo = new PassengerRepository();
        passengerRepo.addAll(List.of(
                new Passenger("AB100001", "Vasylyna Horietova", LocalDate.of(2006, 4, 19)),
                new Passenger("AB100002", "Andrii Koval", LocalDate.of(1998, 7, 12)),
                new Passenger("CD200003", "Olena Bondar", LocalDate.of(2001, 2, 25)),
                new Passenger("CD200004", "Maksym Tkach", LocalDate.of(1998, 11, 3))
        ));
        System.out.println("Аеропортів: " + airportRepo.size() + ", пасажирів: " + passengerRepo.size());

        System.out.println("\n=== 2. Сортування за природним порядком та доменними критеріями ===");
        List<Airport> naturalAirports = airportRepo.findAllSorted(Comparator.<Airport>naturalOrder());
        System.out.println("Природний порядок аеропортів: " + naturalAirports);
        System.out.println("За містом (DESC) і кодом (ASC): " + airportRepo.findAllSortedByCityDescThenIataAsc());
        System.out.println("Пасажири за ім'ям: " + passengerRepo.findAllSortedByFullName());
        System.out.println("Пасажири за датою народження (DESC) та ім'ям: " + passengerRepo.findAllSortedByBirthDateDescThenName());

        System.out.println("\n=== 3. findAllSortedByIdentity у ASC та DESC ===");
        System.out.println("ASC:  " + airportRepo.findAllSortedByIdentity(SortOrder.ASC));
        System.out.println("DESC: " + airportRepo.findAllSortedByIdentity(SortOrder.DESC));

        System.out.println("\n=== 4. TreeSet із власним компаратором ===");
        Comparator<Airport> byCityLengthOnly = Comparator.comparingInt(a -> a.cityName().length());
        TreeSet<Airport> lengthSet = new TreeSet<>(byCityLengthOnly);
        lengthSet.add(Airport.of("KBP", "Kyiv"));   // довжина 4
        lengthSet.add(Airport.of("FRA", "Rome"));   // довжина 4 — компаратор вважає рівним "Kyiv"
        System.out.println("Елементів у TreeSet при додаванні двох міст довжини 4: " + lengthSet.size());

        System.out.println("\n=== 5. Пошук за критеріями ===");
        System.out.println("Підрядок міста 'ar': " + airportRepo.searchByCitySubstring("ar"));
        System.out.println("Діапазон IATA [FRA..WAW]: " + airportRepo.searchByIataRange("FRA", "WAW"));
        System.out.println("Префікс 'A' та довжина >= 5: " + airportRepo.searchByCityPrefixAndMinLength("A", 5));
        System.out.println("Пасажири з 'AB' після 1995-01-01: "
                + passengerRepo.searchByPassportPrefixAndBornAfter("AB", LocalDate.of(1995, 1, 1)));

        System.out.println("\n=== 6. Пошук одного об'єкта та відсутній результат через Optional ===");
        Optional<Airport> missingAirport = airportRepo.findFirstByExactCity("Tokyo");
        String fallbackCity = missingAirport.map(Airport::cityName).orElse("аеропорт не знайдено");
        System.out.println("Результат пошуку 'Tokyo': " + fallbackCity);

        Optional<Passenger> foundPassenger = passengerRepo.findFirstByPassport("AB100001");
        foundPassenger.ifPresent(p -> System.out.println("Знайдено пасажира: " + p.fullName()));

        System.out.println("\n=== 7. Групування та агрегація ===");
        Map<String, List<Airport>> groupedByInitial = airportRepo.groupByCityInitial();
        System.out.println("Групи за першою літерою міста: " + groupedByInitial.keySet());
        System.out.println("Кількість за літерою: " + airportRepo.countByCityInitial());
        System.out.println("Сумарна довжина назв міст: " + airportRepo.totalCityNameLength());
        System.out.println("Групування пасажирів за роком народження: " + passengerRepo.groupByBirthYear());
        System.out.println("Середній рік народження за декадою: " + passengerRepo.averageBirthYearByDecade());
        System.out.println("Сума років народження: " + passengerRepo.sumBirthYears());

        System.out.println("\n=== 8. Одноразовість стріму ===");
        Stream<Airport> onceStream = airportRepo.stream();
        long countFirstPass = onceStream.count();
        System.out.println("Перше споживання стріму, елементів: " + countFirstPass);
        try {
            long countSecondPass = onceStream.count();
            System.out.println("Друге споживання стріму: " + countSecondPass);
        } catch (IllegalStateException ex) {
            log.error("Attempted to reuse an already consumed stream: {}", ex.getMessage());
            System.out.println("Повторне використання стріму перехоплено: " + ex.getMessage());
        }

        System.out.println("\n=== 9. Підсумкове логування ===");
        log.info("Lab 5 demonstration completed successfully");
    }
}