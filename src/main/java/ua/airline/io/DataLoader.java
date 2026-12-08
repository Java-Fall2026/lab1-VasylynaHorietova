package ua.airline.io;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.repository.DuplicateIdentityException;
import ua.airline.repository.GenericRepository;
import ua.airline.repository.IdentityExtractor;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Reads entities through {@link FileStorage}, validates them via Jakarta Validation,
 * rejects invalid or duplicate entries with details, and never crashes on unreadable files.
 */
public class DataLoader {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final Validator validator;

    public DataLoader() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        this.validator = factory.getValidator();
    }

    public DataLoader(Validator validator) {
        this.validator = validator;
    }

    public <T> LoadResult<T> loadIntoRepository(
            Path file,
            Class<T> type,
            IdentityExtractor<T> extractor,
            GenericRepository<T> repository
    ) {
        FileStorage<T> storage = new FileStorage<>(type);
        List<T> rawItems;
        try {
            rawItems = storage.load(file);
        } catch (IOException | RuntimeException ex) {
            log.error("Failed to read or parse file '{}': {}", file, ex.getMessage());
            LoadResult.RejectedRecord<T> fileError = new LoadResult.RejectedRecord<>(
                    0,
                    null,
                    "file",
                    "Failed to read file '" + file + "': " + ex.getMessage()
            );
            return new LoadResult<>(0, 0, List.of(fileError));
        }

        int readCount = rawItems.size();
        int addedCount = 0;
        List<LoadResult.RejectedRecord<T>> rejected = new ArrayList<>();

        for (int i = 0; i < rawItems.size(); i++) {
            int recordNumber = i + 1;
            T item = rawItems.get(i);
            Set<ConstraintViolation<T>> violations = validator.validate(item);
            if (!violations.isEmpty()) {
                for (ConstraintViolation<T> violation : violations) {
                    String field = violation.getPropertyPath().toString();
                    String message = violation.getMessage();
                    rejected.add(new LoadResult.RejectedRecord<>(recordNumber, item, field, message));
                    log.warn("Rejected record #{} from '{}' [field='{}']: {}",
                            recordNumber, file.getFileName(), field, message);
                }
                continue;
            }

            try {
                repository.add(item);
                addedCount++;
            } catch (DuplicateIdentityException ex) {
                String id = extractor.identityOf(item);
                String reason = "Duplicate identity '" + id + "'";
                rejected.add(new LoadResult.RejectedRecord<>(recordNumber, item, "identity", reason));
                log.warn("Rejected record #{} from '{}' [field='identity']: {}",
                        recordNumber, file.getFileName(), reason);
            }
        }

        log.info("File '{}': read={}, added={}, rejected={}",
                file.getFileName(), readCount, addedCount, rejected.size());
        return new LoadResult<>(readCount, addedCount, rejected);
    }
}