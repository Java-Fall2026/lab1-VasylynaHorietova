package ua.airline.web;

/**
 * Unchecked exception thrown when an HTTP method is not supported for a given endpoint (HTTP 405).
 */
public class MethodNotAllowedException extends RuntimeException {

    public MethodNotAllowedException(String message) {
        super(message);
    }
}