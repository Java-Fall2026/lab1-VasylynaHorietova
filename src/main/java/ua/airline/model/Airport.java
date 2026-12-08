package ua.airline.model;

import ua.airline.util.AirlineUtils;

/**
 * Immutable airport record identified by a 3-letter IATA code.
 */
public record Airport(String iataCode, String cityName) {

    public Airport {
        iataCode = AirlineUtils.validateIataCode(iataCode);
        cityName = AirlineUtils.validateCityName(cityName);
    }

    public static Airport of(String iataCode, String cityName) {
        return new Airport(iataCode, cityName);
    }
}