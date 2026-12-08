package ua.airline.io;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Properties;

/**
 * Loads file paths from {@code app.properties} on the classpath.
 */
public class AppConfig {

    private final Properties properties = new Properties();

    public AppConfig(String resourceName) throws IOException {
        Objects.requireNonNull(resourceName, "resourceName must not be null");
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new IOException("Configuration resource not found: " + resourceName);
            }
            properties.load(input);
        }
    }

    public Path getPath(String key) {
        Objects.requireNonNull(key, "key must not be null");
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing required configuration key: " + key);
        }
        return Path.of(value.trim());
    }
}