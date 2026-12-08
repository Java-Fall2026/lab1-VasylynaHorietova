package ua.airline.repository;

/**
 * Unchecked exception thrown when adding an entity whose identity already exists in the repository.
 */
public class DuplicateIdentityException extends IllegalStateException {

    public DuplicateIdentityException(String identity, String typeName) {
        super("Duplicate identity '" + identity + "' for type " + typeName);
    }
}