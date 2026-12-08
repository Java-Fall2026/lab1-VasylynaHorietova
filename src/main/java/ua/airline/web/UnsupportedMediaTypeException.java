package ua.airline.web;

/**
 * Unchecked exception thrown when request Content-Type is not supported (HTTP 415).
 */
public class UnsupportedMediaTypeException extends RuntimeException {

    public UnsupportedMediaTypeException(String message) {
        super(message);
    }
}