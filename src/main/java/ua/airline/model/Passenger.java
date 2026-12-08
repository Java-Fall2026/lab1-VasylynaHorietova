package ua.airline.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import ua.airline.validation.ValidPassengerAgeForPoints;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.Objects;

/**
 * Passenger entity validated via standard and custom cross-field constraints.
 */
@ValidPassengerAgeForPoints
public record Passenger(
        @NotBlank(message = "Номер паспорта не може бути порожнім")
        @Pattern(regexp = "^[A-Z]{2}\\d{6}$", message = "Номер паспорта має бути у форматі AB123456")
        String passportSeriesNum,

        @NotBlank(message = "Повне ім'я пасажира не може бути порожнім")
        @Size(min = 2, max = 100, message = "Ім'я пасажира має містити від 2 до 100 символів")
        String fullName,

        @Past(message = "Дата народження має бути у минулому")
        LocalDate birthDate,

        @NotBlank(message = "Email не може бути порожнім")
        @Email(message = "Некоректний формат електронної пошти")
        String email,

        @PositiveOrZero(message = "Кількість балів лояльності не може бути від'ємною")
        int loyaltyPoints
) implements Comparable<Passenger> {

    public Passenger(String passportSeriesNum, String fullName, LocalDate birthDate) {
        this(passportSeriesNum, fullName, birthDate, "passenger@example.com", 0);
    }

    @Override
    public int compareTo(Passenger other) {
        Objects.requireNonNull(other, "other Passenger must not be null");
        return Comparator.comparing(Passenger::passportSeriesNum, Comparator.nullsLast(String::compareTo))
                .thenComparing(Passenger::fullName, Comparator.nullsLast(String::compareTo))
                .thenComparing(Passenger::birthDate, Comparator.nullsLast(LocalDate::compareTo))
                .compare(this, other);
    }
}