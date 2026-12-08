package ua.airline.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Comparator;
import java.util.Objects;

/**
 * Airport entity validated via Jakarta Bean Validation constraints.
 */
public record Airport(
        @NotBlank(message = "IATA-код аеропорту не може бути порожнім")
        @Pattern(regexp = "^[A-Z]{3}$", message = "IATA-код має складатися рівно з 3 великих латинських літер")
        String iataCode,

        @NotBlank(message = "Назва міста не може бути порожньою")
        @Size(min = 2, max = 80, message = "Назва міста має містити від 2 до 80 символів")
        String cityName,

        @Min(value = 1, message = "Рейтинг хабу не може бути меншим за 1")
        @Max(value = 5, message = "Рейтинг хабу не може перевищувати 5")
        int hubRating,

        @NotBlank(message = "Код країни не може бути порожнім")
        @Pattern(regexp = "^[A-Z]{2}$", message = "Код країни має складатися з 2 великих літер")
        String countryCode
) implements Comparable<Airport> {

    public static Airport of(String iataCode, String cityName) {
        return new Airport(iataCode, cityName, 3, "UA");
    }

    @Override
    public int compareTo(Airport other) {
        Objects.requireNonNull(other, "other Airport must not be null");
        return Comparator.comparing(Airport::iataCode, Comparator.nullsLast(String::compareTo))
                .thenComparing(Airport::cityName, Comparator.nullsLast(String::compareTo))
                .compare(this, other);
    }
}