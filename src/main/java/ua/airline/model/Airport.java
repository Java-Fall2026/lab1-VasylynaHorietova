package ua.airline.model;

import ua.airline.util.AirlineUtils;

import java.util.Comparator;
import java.util.Objects;

/**
 * Immutable airport record identified by a 3-letter IATA code.
 */
public record Airport(String iataCode, String cityName) implements Comparable<Airport> {

    public Airport {
        iataCode = AirlineUtils.validateIataCode(iataCode);
        cityName = AirlineUtils.validateCityName(cityName);
    }

    public static Airport of(String iataCode, String cityName) {
        return new Airport(iataCode, cityName);
    }

    @Override
    public int compareTo(Airport other) {
        Objects.requireNonNull(other, "other Airport must not be null");
        return Comparator.comparing(Airport::iataCode, Comparator.nullsLast(String::compareTo))
                .thenComparing(Airport::cityName, Comparator.nullsLast(String::compareTo))
                .compare(this, other);
    }
}