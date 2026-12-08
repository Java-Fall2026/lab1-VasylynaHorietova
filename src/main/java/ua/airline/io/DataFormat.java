package ua.airline.io;

import java.nio.file.Path;
import java.util.Locale;

/**
 * Supported serialization formats determined by file extension.
 */
public enum DataFormat {
    JSON,
    YAML;

    public static DataFormat fromPath(Path file) {
        if (file == null || file.getFileName() == null) {
            throw new IllegalArgumentException("File path must not be null or empty");
        }
        String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
        if (name.endsWith(".json")) {
            return JSON;
        }
        if (name.endsWith(".yaml") || name.endsWith(".yml")) {
            return YAML;
        }
        throw new IllegalArgumentException("Unsupported file extension for path: " + file);
    }
}