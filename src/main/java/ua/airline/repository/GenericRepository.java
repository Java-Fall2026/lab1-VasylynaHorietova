package ua.airline.repository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Generic in-memory repository keyed by string identity.
 *
 * @param <T> domain entity type
 */
public class GenericRepository<T> {

    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);

    private final Class<T> type;
    private final IdentityExtractor<T> extractor;
    private final Map<String, T> storage = new LinkedHashMap<>();

    public GenericRepository(Class<T> type, IdentityExtractor<T> extractor) {
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.extractor = Objects.requireNonNull(extractor, "extractor must not be null");
    }

    public void add(T item) {
        String identity = requireValidIdentity(item);
        if (storage.containsKey(identity)) {
            log.warn("Rejected duplicate identity '{}' for {}", identity, type.getSimpleName());
            throw new DuplicateIdentityException(identity, type.getSimpleName());
        }
        storage.put(identity, item);
        log.info("Added {} with identity '{}'", type.getSimpleName(), identity);
    }

    public boolean addIfAbsent(T item) {
        String identity = requireValidIdentity(item);
        if (storage.containsKey(identity)) {
            log.warn("Skipped existing identity '{}' for {}", identity, type.getSimpleName());
            return false;
        }
        storage.put(identity, item);
        log.info("Added {} with identity '{}' via addIfAbsent", type.getSimpleName(), identity);
        return true;
    }

    public void addAll(Collection<T> items) {
        Objects.requireNonNull(items, "items collection must not be null");
        for (T item : items) {
            add(item);
        }
    }

    public boolean removeByIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            log.warn("Attempted to remove {} with blank or null identity", type.getSimpleName());
            return false;
        }
        String normalizedKey = identity.trim();
        T removed = storage.remove(normalizedKey);
        if (removed == null) {
            log.warn("Could not remove {}: identity '{}' not found", type.getSimpleName(), normalizedKey);
            return false;
        }
        log.info("Removed {} with identity '{}'", type.getSimpleName(), normalizedKey);
        return true;
    }

    public Optional<T> findByIdentity(String identity) {
        if (identity == null || identity.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(storage.get(identity.trim()));
    }

    public List<T> findAll() {
        return List.copyOf(storage.values());
    }

    /**
     * Returns a sequential stream over the elements currently stored in this repository.
     * Unlike {@link #findAll()}, this does not allocate a defensive list copy upfront and
     * can only be consumed once.
     *
     * @return stream of entities in insertion order
     */
    public Stream<T> stream() {
        return storage.values().stream();
    }

    public List<T> findAllSorted(Comparator<T> comparator) {
        Objects.requireNonNull(comparator, "comparator must not be null");
        List<T> sorted = storage.values().stream()
                .sorted(comparator)
                .toList();
        log.info("Sorted {} items by custom comparator, returned {} elements", type.getSimpleName(), sorted.size());
        return sorted;
    }

    public List<T> findAllSortedByIdentity(SortOrder order) {
        Objects.requireNonNull(order, "order must not be null");
        Comparator<String> keyComparator = order == SortOrder.DESC
                ? Comparator.reverseOrder()
                : Comparator.naturalOrder();
        List<T> sorted = storage.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(keyComparator))
                .map(Map.Entry::getValue)
                .toList();
        log.info("Sorted {} items by identity in {} order, returned {} elements",
                type.getSimpleName(), order, sorted.size());
        return sorted;
    }

    public int size() {
        return storage.size();
    }

    protected Class<T> getEntityType() {
        return type;
    }

    protected IdentityExtractor<T> getIdentityExtractor() {
        return extractor;
    }

    private String requireValidIdentity(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot store null " + type.getSimpleName());
        }
        String identity = extractor.identityOf(item);
        if (identity == null || identity.isBlank()) {
            throw new IllegalArgumentException(
                    "Identity for " + type.getSimpleName() + " must not be null or blank"
            );
        }
        return identity.trim();
    }
}