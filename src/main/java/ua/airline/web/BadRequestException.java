package ua.airline.web;

import java.util.List;

/**
 * Unchecked exception representing malformed requests, invalid query parameters, or validation failures (HTTP 400).
 */
public class BadRequestException extends RuntimeException {

    private final List<ApiError.ViolationDetail> violations;

    public BadRequestException(String message) {
        this(message, List.of());
    }

    public BadRequestException(String message, List<ApiError.ViolationDetail> violations) {
        super(message);
        this.violations = violations == null ? List.of() : List.copyOf(violations);
    }

    public List<ApiError.ViolationDetail> violations() {
        return violations;
    }
}