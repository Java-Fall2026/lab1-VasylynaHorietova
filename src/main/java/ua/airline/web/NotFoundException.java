package ua.airline.web;

/**
 * Unchecked exception thrown when a requested resource or route does not exist (HTTP 404).
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}