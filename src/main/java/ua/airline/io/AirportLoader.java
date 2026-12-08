package ua.airline.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.exception.InvalidDataException;
import ua.airline.model.Airport;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loads {@link Airport} entries from a UTF-8 CSV file and skips malformed rows.
 */
public class AirportLoader {

    private static final Logger log = LoggerFactory.getLogger(AirportLoader.class);

    public List<Airport> loadAirports(Path filePath) {
        if (filePath == null) {
            log.error("Cannot load airports: target path is null");
            return Collections.emptyList();
        }

        List<Airport> airports = new ArrayList<>();
        int skippedCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            log.info("Starting airport CSV import from {}", filePath);
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) {
                    continue;
                }

                try {
                    airports.add(parseAirportLine(line, lineNumber));
                } catch (InvalidDataException ex) {
                    skippedCount++;
                    log.warn("Skipped invalid row while reading {}: {}", filePath, ex.getMessage());
                }
            }
        } catch (NoSuchFileException ex) {
            log.error("Airport CSV file not found at {}: {}", filePath, ex.getMessage());
            return Collections.emptyList();
        } catch (IOException ex) {
            log.error("Failed to read airport CSV from {}: {}", filePath, ex.getMessage(), ex);
            return Collections.emptyList();
        } finally {
            log.info("Finished airport CSV processing for {} (loaded: {}, skipped: {})",
                    filePath, airports.size(), skippedCount);
        }

        return airports;
    }

    private Airport parseAirportLine(String line, int lineNumber) throws InvalidDataException {
        if (line == null || line.isBlank()) {
            throw new InvalidDataException("Line " + lineNumber + ": empty or blank row");
        }

        String[] columns = line.split(",", -1);
        if (columns.length != 2) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": expected 2 columns (iataCode,cityName), got " + columns.length
            );
        }

        try {
            return Airport.of(columns[0], columns[1]);
        } catch (IllegalArgumentException ex) {
            throw new InvalidDataException("Line " + lineNumber + ": " + ex.getMessage(), ex);
        }
    }
}