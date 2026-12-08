package ua.airline.repository;

/**
 * Extracts a unique string identity from an entity of type {@code T}.
 *
 * @param <T> entity type
 */
@FunctionalInterface
public interface IdentityExtractor<T> {

    String identityOf(T item);
}