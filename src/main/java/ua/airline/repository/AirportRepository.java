package ua.airline.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.model.Airport;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.Objects;

/**
 * Domain repository for {@link Airport} entities supporting domain sorting,
 * Stream-based search queries, and grouping/aggregation operations.
 */
public class AirportRepository extends GenericRepository<Airport> {

    private static final Logger log = LoggerFactory.getLogger(AirportRepository.class);

    public AirportRepository() {
        super(Airport.class, Airport::iataCode);
    }

    public List<Airport> findAllSortedByCityName() {
        Comparator<Airport> byCity = Comparator.comparing(
                Airport::cityName,
                Comparator.nullsLast(String::compareToIgnoreCase)
        );
        List<Airport> result = findAllSorted(byCity);
        log.info("Airport search/sort criterion='cityName', returned {} items", result.size());
        return result;
    }

    /**
     * Multi-level sort: city name descending (with nulls last), then IATA code ascending.
     */
    public List<Airport> findAllSortedByCityDescThenIataAsc() {
        Comparator<Airport> multiLevel = Comparator.comparing(
                        Airport::cityName,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)
                )
                .reversed()
                .thenComparing(Airport::iataCode, Comparator.nullsLast(String::compareTo));
        List<Airport> result = findAllSorted(multiLevel);
        log.info("Airport sort criterion='cityName DESC, iataCode ASC', returned {} items", result.size());
        return result;
    }

    public List<Airport> searchByCitySubstring(String fragment) {
        String needle = fragment == null ? "" : fragment.trim().toLowerCase(Locale.ROOT);
        List<Airport> matches = stream()
                .filter(airport -> airport.cityName() != null
                        && airport.cityName().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(Comparator.comparing(Airport::cityName))
                .limit(50)
                .toList();
        logSearchResult("citySubstring='" + fragment + "'", matches.size());
        return matches;
    }

    /**
     * Filters airports whose IATA code falls inclusively within [fromCode, toCode] lexicographically.
     */
    public List<Airport> searchByIataRange(String fromCode, String toCode) {
        String start = fromCode == null ? "" : fromCode.trim().toUpperCase(Locale.ROOT);
        String end = toCode == null ? "" : toCode.trim().toUpperCase(Locale.ROOT);
        List<Airport> matches = stream()
                .filter(airport -> airport.iataCode() != null
                        && airport.iataCode().compareTo(start) >= 0
                        && airport.iataCode().compareTo(end) <= 0)
                .sorted()
                .toList();
        logSearchResult("iataRange=[" + start + ".." + end + "]", matches.size());
        return matches;
    }

    public List<Airport> searchByCityPrefixAndMinLength(String prefix, int minCityLength) {
        String normalizedPrefix = prefix == null ? "" : prefix.trim().toLowerCase(Locale.ROOT);
        List<Airport> matches = stream()
                .filter(airport -> airport.cityName() != null
                        && airport.cityName().toLowerCase(Locale.ROOT).startsWith(normalizedPrefix)
                        && airport.cityName().length() >= minCityLength)
                .toList();
        logSearchResult("cityPrefix='" + prefix + "' AND minLen=" + minCityLength, matches.size());
        return matches;
    }

    public Optional<Airport> findFirstByExactCity(String exactCity) {
        if (exactCity == null || exactCity.isBlank()) {
            log.warn("Airport search criterion='exactCity=<blank>' returned empty result (0 matches)");
            return Optional.empty();
        }
        String target = exactCity.trim();
        Optional<Airport> found = stream()
                .filter(airport -> target.equalsIgnoreCase(airport.cityName()))
                .findFirst();
        logSearchResult("exactCity='" + target + "'", found.isPresent() ? 1 : 0);
        return found;
    }

    public List<String> findDistinctCityInitials() {
        List<String> initials = stream()
                .map(Airport::cityName)
                .filter(name -> name != null && !name.isBlank())
                .map(name -> name.trim().substring(0, 1).toUpperCase(Locale.ROOT))
                .distinct()
                .sorted()
                .toList();
        logSearchResult("distinctCityInitials", initials.size());
        return initials;
    }

    public Map<String, List<Airport>> groupByCityInitial() {
        return stream()
                .collect(Collectors.groupingBy(airport -> {
                    String city = airport.cityName();
                    return (city == null || city.isBlank())
                            ? "#"
                            : city.trim().substring(0, 1).toUpperCase(Locale.ROOT);
                }));
    }

    public Map<String, Long> countByCityInitial() {
        return stream()
                .collect(Collectors.groupingBy(
                        airport -> {
                            String city = airport.cityName();
                            return (city == null || city.isBlank())
                                    ? "#"
                                    : city.trim().substring(0, 1).toUpperCase(Locale.ROOT);
                        },
                        Collectors.counting()
                ));
    }

    public int totalCityNameLength() {
        return stream()
                .map(Airport::cityName)
                .filter(Objects::nonNull)
                .map(String::length)
                .reduce(0, Integer::sum);
    }

    private void logSearchResult(String criterion, int count) {
        if (count == 0) {
            log.warn("Airport search criterion={} returned empty result (0 matches)", criterion);
        } else {
            log.info("Airport search criterion={} found {} match(es)", criterion, count);
        }
    }
}