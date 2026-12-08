package ua.airline.io;

import java.util.List;

/**
 * Summary of loading entities from a file into a repository.
 *
 * @param <T> entity type
 */
public record LoadResult<T>(
        int readCount,
        int addedCount,
        List<RejectedRecord<T>> rejected
) {
    public LoadResult {
        rejected = rejected == null ? List.of() : List.copyOf(rejected);
    }

    public int rejectedCount() {
        return rejected.size();
    }

    public record RejectedRecord<T>(
            int recordIndex,
            T item,
            String field,
            String reason
    ) { }
}