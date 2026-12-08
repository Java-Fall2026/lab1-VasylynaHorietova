package ua.airline.repository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ua.airline.model.Airport;
import ua.airline.model.Passenger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Lab5RepositoryTest {

    @Test
    @DisplayName("Should sort list by natural order using Comparable and Collections.sort")
    void shouldSortByNaturalOrder() {
        List<Airport> list = new ArrayList<>(List.of(
                Airport.of("WAW", "Warsaw"),
                Airport.of("AMS", "Amsterdam"),
                Airport.of("KBP", "Kyiv")
        ));

        Collections.sort(list);

        assertEquals(List.of("AMS", "KBP", "WAW"), list.stream().map(Airport::iataCode).toList());
    }

    @Test
    @DisplayName("Should order items with equal primary key by secondary key in multi-level comparator")
    void shouldSortBySecondaryKeyWhenPrimaryKeyMatches() {
        PassengerRepository repo = new PassengerRepository();
        Passenger zed = new Passenger("P001", "Zed", LocalDate.of(2000, 1, 1));
        Passenger anna = new Passenger("P002", "Anna", LocalDate.of(2000, 1, 1));
        repo.addAll(List.of(zed, anna));

        List<Passenger> sorted = repo.findAllSortedByBirthDateDescThenName();

        assertEquals(List.of("P002", "P001"), sorted.stream().map(Passenger::passportSeriesNum).toList());
    }

    @Test
    @DisplayName("Should return mutually reversed lists for ASC and DESC in findAllSortedByIdentity")
    void shouldReturnReversedListsForAscAndDesc() {
        AirportRepository repo = new AirportRepository();
        repo.addAll(List.of(
                Airport.of("WAW", "Warsaw"),
                Airport.of("AMS", "Amsterdam"),
                Airport.of("KBP", "Kyiv")
        ));

        List<Airport> asc = repo.findAllSortedByIdentity(SortOrder.ASC);
        List<Airport> desc = repo.findAllSortedByIdentity(SortOrder.DESC);

        assertEquals(asc.reversed(), desc);
    }

    @Test
    @DisplayName("Should distinguish fractional differences smaller than 1.0 when comparing doubles")
    void shouldDistinguishFractionalDifferencesSmallerThanOne() {
        Comparator<Double> byPrice = Double::compare;
        Double cheaper = 100.25;
        Double pricier = 100.75;

        assertTrue(byPrice.compare(cheaper, pricier) < 0);
    }

    @Test
    @DisplayName("Should collapse distinct elements with equal comparator key inside TreeSet")
    void shouldCollapseEqualKeysInTreeSetWithInconsistentComparator() {
        TreeSet<Airport> set = new TreeSet<>(Comparator.comparingInt(a -> a.cityName().length()));
        set.add(Airport.of("KBP", "Kyiv"));
        set.add(Airport.of("FRA", "Rome"));

        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("Should exclude out-of-range items in range search")
    void shouldExcludeOutOfRangeItemsInRangeSearch() {
        AirportRepository repo = new AirportRepository();
        repo.addAll(List.of(
                Airport.of("AAA", "Alpha"),
                Airport.of("KBP", "Kyiv"),
                Airport.of("WAW", "Warsaw"),
                Airport.of("ZZZ", "Omega")
        ));

        List<Airport> inRange = repo.searchByIataRange("KBP", "WAW");

        assertEquals(List.of("KBP", "WAW"), inRange.stream().map(Airport::iataCode).toList());
    }

    @Test
    @DisplayName("Should require both conditions in two-criteria search")
    void shouldRequireBothConditionsInTwoCriteriaSearch() {
        PassengerRepository repo = new PassengerRepository();
        repo.addAll(List.of(
                new Passenger("UA100", "Match", LocalDate.of(2002, 5, 1)),
                new Passenger("UA200", "OldPrefixMatch", LocalDate.of(1990, 5, 1)),
                new Passenger("PL300", "YoungOtherPrefix", LocalDate.of(2005, 5, 1))
        ));

        List<Passenger> result = repo.searchByPassportPrefixAndBornAfter("UA", LocalDate.of(2000, 1, 1));

        assertEquals(1, result.size());
        assertEquals("UA100", result.get(0).passportSeriesNum());
    }

    @Test
    @DisplayName("Should return Optional.empty when single-item search finds no match")
    void shouldReturnEmptyOptionalWhenNoMatchFound() {
        AirportRepository repo = new AirportRepository();
        repo.add(Airport.of("KBP", "Kyiv"));

        assertEquals(Optional.empty(), repo.findFirstByExactCity("NonExistentCity"));
    }

    @Test
    @DisplayName("Should produce expected group count and group size with groupingBy")
    void shouldGroupByFieldWithExpectedGroupCountAndSize() {
        AirportRepository repo = new AirportRepository();
        repo.addAll(List.of(
                Airport.of("KBP", "Kyiv"),
                Airport.of("KRK", "Krakow"),
                Airport.of("WAW", "Warsaw")
        ));

        Map<String, List<Airport>> groups = repo.groupByCityInitial();

        assertEquals(2, groups.size());
        assertEquals(2, groups.get("K").size());
    }

    @Test
    @DisplayName("Should handle empty repository gracefully in aggregation")
    void shouldAggregateEmptyRepositoryWithoutError() {
        AirportRepository emptyRepo = new AirportRepository();

        assertEquals(0, emptyRepo.totalCityNameLength());
    }

    @Test
    @DisplayName("Should throw IllegalStateException when stream is consumed more than once")
    void shouldThrowWhenStreamIsReused() {
        AirportRepository repo = new AirportRepository();
        repo.add(Airport.of("KBP", "Kyiv"));

        Stream<Airport> stream = repo.stream();
        assertEquals(1L, stream.count());
        assertThrows(IllegalStateException.class, stream::count);
    }
}