package ua.airline.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.model.Passenger;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Domain repository for {@link Passenger} entities supporting domain sorting,
 * Stream-based search queries, and grouping/aggregation operations.
 */
public class PassengerRepository extends GenericRepository<Passenger> {

    private static final Logger log = LoggerFactory.getLogger(PassengerRepository.class);

    public PassengerRepository() {
        super(Passenger.class, Passenger::passportSeriesNum);
    }

    public List<Passenger> findAllSortedByFullName() {
        Comparator<Passenger> byName = Comparator.comparing(
                Passenger::fullName,
                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
        );
        List<Passenger> result = findAllSorted(byName);
        log.info("Passenger sort criterion='fullName', returned {} items", result.size());
        return result;
    }

    public List<Passenger> findAllSortedByBirthDateDescThenName() {
        Comparator<Passenger> comparator = Comparator.comparing(
                        Passenger::birthDate,
                        Comparator.nullsLast(LocalDate::compareTo)
                )
                .reversed()
                .thenComparing(Passenger::fullName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        List<Passenger> result = findAllSorted(comparator);
        log.info("Passenger sort criterion='birthDate DESC, fullName ASC', returned {} items", result.size());
        return result;
    }

    public List<Passenger> searchByNameSubstring(String namePart) {
        String needle = namePart == null ? "" : namePart.trim().toLowerCase(Locale.ROOT);
        List<Passenger> matches = stream()
                .filter(p -> p.fullName() != null && p.fullName().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(Comparator.comparing(Passenger::fullName))
                .toList();
        logSearchResult("nameSubstring='" + namePart + "'", matches.size());
        return matches;
    }

    public List<Passenger> searchByBirthDateRange(LocalDate inclusiveFrom, LocalDate inclusiveTo) {
        List<Passenger> matches = stream()
                .filter(p -> p.birthDate() != null
                        && (inclusiveFrom == null || !p.birthDate().isBefore(inclusiveFrom))
                        && (inclusiveTo == null || !p.birthDate().isAfter(inclusiveTo)))
                .sorted(Comparator.comparing(Passenger::birthDate))
                .toList();
        logSearchResult("birthDateRange=[" + inclusiveFrom + ".." + inclusiveTo + "]", matches.size());
        return matches;
    }

    public List<Passenger> searchByPassportPrefixAndBornAfter(String passportPrefix, LocalDate afterDate) {
        String prefix = passportPrefix == null ? "" : passportPrefix.trim().toUpperCase(Locale.ROOT);
        List<Passenger> matches = stream()
                .filter(p -> p.passportSeriesNum() != null
                        && p.passportSeriesNum().toUpperCase(Locale.ROOT).startsWith(prefix)
                        && p.birthDate() != null
                        && (afterDate == null || p.birthDate().isAfter(afterDate)))
                .toList();
        logSearchResult("passportPrefix='" + prefix + "' AND bornAfter=" + afterDate, matches.size());
        return matches;
    }

    public Optional<Passenger> findFirstByPassport(String passport) {
        if (passport == null || passport.isBlank()) {
            log.warn("Passenger search criterion='passport=<blank>' returned empty result (0 matches)");
            return Optional.empty();
        }
        String normalized = passport.trim();
        Optional<Passenger> found = stream()
                .filter(p -> normalized.equalsIgnoreCase(p.passportSeriesNum()))
                .findFirst();
        logSearchResult("passport='" + normalized + "'", found.isPresent() ? 1 : 0);
        return found;
    }

    public Map<Integer, List<Passenger>> groupByBirthYear() {
        return stream()
                .filter(p -> p.birthDate() != null)
                .collect(Collectors.groupingBy(p -> p.birthDate().getYear()));
    }

    public Map<Integer, Double> averageBirthYearByDecade() {
        return stream()
                .filter(p -> p.birthDate() != null)
                .collect(Collectors.groupingBy(
                        p -> (p.birthDate().getYear() / 10) * 10,
                        Collectors.averagingInt(p -> p.birthDate().getYear())
                ));
    }

    public int sumBirthYears() {
        return stream()
                .filter(p -> p.birthDate() != null)
                .collect(Collectors.summingInt(p -> p.birthDate().getYear()));
    }

    private void logSearchResult(String criterion, int count) {
        if (count == 0) {
            log.warn("Passenger search criterion={} returned empty result (0 matches)", criterion);
        } else {
            log.info("Passenger search criterion={} found {} match(es)", criterion, count);
        }
    }
}