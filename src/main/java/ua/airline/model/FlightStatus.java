package ua.airline.model;

/**
 * Represents the lifecycle status of a {@link Flight}.
 */
public enum FlightStatus {
    SCHEDULED,
    BOARDING,
    DELAYED,
    COMPLETED,
    CANCELLED
}