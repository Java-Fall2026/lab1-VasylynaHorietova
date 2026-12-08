package ua.airline.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.exception.InvalidDataException;
import ua.airline.model.Airport;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Loads {@link Airport} entries from a CSV file while skipping malformed rows.
 */
public class AirportLoader {

    private static final Logger log = LoggerFactory.getLogger(AirportLoader.class);

    public List<Airport> loadAirports(Path file) {
        Objects.requireNonNull(file, "file must not be null");
        List<Airport> result = new ArrayList<>();
        if (!Files.exists(file)) {
            log.warn("Airport CSV file not found: {}", file);
            return result;
        }

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            boolean headerSkipped = false;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty()) {
                    continue;
                }
                if (!headerSkipped && trimmed.toLowerCase().startsWith("iatacode,")) {
                    headerSkipped = true;
                    continue;
                }

                try {
                    result.add(parseAirportLine(line, lineNumber));
                } catch (InvalidDataException ex) {
                    log.warn("Skipping invalid airport row at line {}: {}", lineNumber, ex.getMessage());
                }
            }
        } catch (IOException ex) {
            log.error("Failed to read airport CSV file '{}': {}", file, ex.getMessage());
        }

        return result;
    }

    private Airport parseAirportLine(String line, int lineNumber) throws InvalidDataException {
        String[] columns = line.split(",", -1);
        if (columns.length < 2) {
            throw new InvalidDataException("Line " + lineNumber + ": expected at least 2 columns");
        }

        String iataCode = columns[0].trim();
        String cityName = columns[1].trim();

        if (!iataCode.matches("^[A-Z]{3}$")) {
            throw new InvalidDataException("Line " + lineNumber + ": invalid IATA code '" + iataCode + "'");
        }
        if (cityName.isEmpty()) {
            throw new InvalidDataException("Line " + lineNumber + ": city name must not be blank");
        }

        return Airport.of(iataCode, cityName);
    }
}