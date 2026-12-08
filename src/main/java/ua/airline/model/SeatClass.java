package ua.airline.model;

/**
 * Represents a cabin seat class with a base price multiplier.
 */
public enum SeatClass {
    ECONOMY(1.0),
    BUSINESS(2.2),
    FIRST(3.5);

    private final double priceFactor;

    SeatClass(double priceFactor) {
        this.priceFactor = priceFactor;
    }

    public double getPriceFactor() {
        return priceFactor;
    }
}