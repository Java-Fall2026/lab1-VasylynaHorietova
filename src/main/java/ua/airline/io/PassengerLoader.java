package ua.airline.io;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.exception.InvalidDataException;
import ua.airline.model.Passenger;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Loads {@link Passenger} entries from a UTF-8 CSV file using line-level error isolation.
 */
public class PassengerLoader {

    private static final Logger log = LoggerFactory.getLogger(PassengerLoader.class);

    public List<Passenger> loadPassengers(Path filePath) {
        if (filePath == null) {
            log.error("Cannot load passengers: target path is null");
            return Collections.emptyList();
        }

        List<Passenger> passengers = new ArrayList<>();
        int skippedCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            log.info("Starting passenger CSV import from {}", filePath);
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1) {
                    continue;
                }

                try {
                    passengers.add(parsePassengerLine(line, lineNumber));
                } catch (InvalidDataException ex) {
                    skippedCount++;
                    log.warn("Skipped invalid row while reading {}: {}", filePath, ex.getMessage());
                }
            }
        } catch (NoSuchFileException ex) {
            log.error("Passenger CSV file not found at {}: {}", filePath, ex.getMessage());
            return Collections.emptyList();
        } catch (IOException ex) {
            log.error("Failed to read passenger CSV from {}: {}", filePath, ex.getMessage(), ex);
            return Collections.emptyList();
        } finally {
            log.info("Finished passenger CSV processing for {} (loaded: {}, skipped: {})",
                    filePath, passengers.size(), skippedCount);
        }

        return passengers;
    }

    private Passenger parsePassengerLine(String line, int lineNumber) throws InvalidDataException {
        if (line == null || line.isBlank()) {
            throw new InvalidDataException("Line " + lineNumber + ": empty or blank row");
        }

        String[] columns = line.split(",", -1);
        if (columns.length != 3) {
            throw new InvalidDataException(
                    "Line " + lineNumber + ": expected 3 columns (passportSeriesNum,fullName,birthDate), got "
                            + columns.length
            );
        }

        try {
            LocalDate birthDate = LocalDate.parse(columns[2].trim());
            return new Passenger(columns[0], columns[1], birthDate, "passenger@example.com", 0);
        } catch (DateTimeParseException | IllegalArgumentException ex) {
            throw new InvalidDataException("Line " + lineNumber + ": " + ex.getMessage(), ex);
        }
    }
}