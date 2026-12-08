package ua.airline.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Cross-field constraint verifying that a passenger with more than 1000 loyalty points
 * is born on or before 2008-01-01.
 */
@Documented
@Constraint(validatedBy = PassengerAgeForPointsValidator.class)
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPassengerAgeForPoints {

    String message() default "Пасажир із понад 1000 балів лояльності повинен народитися не пізніше 2008-01-01";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}