package ua.airline.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.airline.model.Passenger;

import java.time.LocalDate;

/**
 * Validates cross-field consistency between {@code loyaltyPoints} and {@code birthDate}.
 */
public class PassengerAgeForPointsValidator
        implements ConstraintValidator<ValidPassengerAgeForPoints, Passenger> {

    private static final LocalDate CUTOFF_BIRTH_DATE = LocalDate.of(2008, 1, 1);
    private static final int HIGH_POINTS_THRESHOLD = 1000;

    @Override
    public boolean isValid(Passenger passenger, ConstraintValidatorContext context) {
        if (passenger == null || passenger.birthDate() == null) {
            return true;
        }
        if (passenger.loyaltyPoints() > HIGH_POINTS_THRESHOLD
                && passenger.birthDate().isAfter(CUTOFF_BIRTH_DATE)) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(
                            "Пасажир із понад 1000 балів лояльності повинен народитися не пізніше 2008-01-01"
                    )
                    .addPropertyNode("birthDate")
                    .addConstraintViolation();
            return false;
        }
        return true;
    }
}