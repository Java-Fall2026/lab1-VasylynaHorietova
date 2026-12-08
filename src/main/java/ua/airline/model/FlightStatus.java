package ua.airline.model;

/**
 * Represents the operational status of a {@link Flight}.
 */
public enum FlightStatus {
    SCHEDULED,
    BOARDING,
    DELAYED,
    COMPLETED,
    CANCELLED
}