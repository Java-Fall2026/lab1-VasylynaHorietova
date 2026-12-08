package ua.airline.repository;

import ua.airline.model.Passenger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Compares identity lookup performance between {@link GenericRepository} (Map-backed)
 * and linear scan over a {@link List} for 100,000 items.
 */
public class SearchBenchmark {

    private static final int ITEM_COUNT = 100_000;
    private static final int ITERATIONS = 15;

    public static void main(String[] args) {
        IdentityExtractor<Passenger> passengerIdentity = Passenger::passportSeriesNum;
        GenericRepository<Passenger> repository = new GenericRepository<>(Passenger.class, passengerIdentity);

        List<Passenger> generated = new ArrayList<>(ITEM_COUNT);
        LocalDate birthDate = LocalDate.of(1995, 5, 15);
        for (int i = 0; i < ITEM_COUNT; i++) {
            generated.add(new Passenger("ID" + String.format("%06d", i), "Passenger " + i, birthDate,
        "user" + i + "@example.com", 0));
        }
        repository.addAll(generated);

        // Fetch list once before measurements so list copying is not measured inside loops
        List<Passenger> listSnapshot = repository.findAll();

        String firstId = listSnapshot.get(0).passportSeriesNum();
        String lastId = listSnapshot.get(listSnapshot.size() - 1).passportSeriesNum();
        String missingId = "MISSING-999999";

        // Warm-up run
        for (int i = 0; i < 500; i++) {
            repository.findByIdentity(firstId);
            repository.findByIdentity(lastId);
            repository.findByIdentity(missingId);
            linearSearch(listSnapshot, firstId, passengerIdentity);
            linearSearch(listSnapshot, lastId, passengerIdentity);
            linearSearch(listSnapshot, missingId, passengerIdentity);
        }

        long mapFirstNs = measureMapLookup(repository, firstId);
        long mapLastNs = measureMapLookup(repository, lastId);
        long mapMissingNs = measureMapLookup(repository, missingId);

        long listFirstNs = measureLinearLookup(listSnapshot, firstId, passengerIdentity);
        long listLastNs = measureLinearLookup(listSnapshot, lastId, passengerIdentity);
        long listMissingNs = measureLinearLookup(listSnapshot, missingId, passengerIdentity);

        System.out.printf("First item (%s)   -> Map: %6d ns | List: %8d ns%n", firstId, mapFirstNs, listFirstNs);
        System.out.printf("Last item (%s)    -> Map: %6d ns | List: %8d ns%n", lastId, mapLastNs, listLastNs);
        System.out.printf("Missing item (%s) -> Map: %6d ns | List: %8d ns%n", missingId, mapMissingNs, listMissingNs);
    }

    private static <E> Optional<E> linearSearch(
            List<E> items, String identity, IdentityExtractor<E> extractor) {
        for (E item : items) {
            if (identity.equals(extractor.identityOf(item))) {
                return Optional.of(item);
            }
        }
        return Optional.empty();
    }

    private static long measureMapLookup(GenericRepository<Passenger> repo, String targetId) {
        long[] samples = new long[ITERATIONS];
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.nanoTime();
            Optional<Passenger> found = repo.findByIdentity(targetId);
            long elapsed = System.nanoTime() - start;
            if (found == null) {
                throw new AssertionError("Unexpected null Optional");
            }
            samples[i] = elapsed;
        }
        Arrays.sort(samples);
        return samples[0];
    }

    private static long measureLinearLookup(
            List<Passenger> items, String targetId, IdentityExtractor<Passenger> extractor) {
        long[] samples = new long[ITERATIONS];
        for (int i = 0; i < ITERATIONS; i++) {
            long start = System.nanoTime();
            Optional<Passenger> found = linearSearch(items, targetId, extractor);
            long elapsed = System.nanoTime() - start;
            if (found == null) {
                throw new AssertionError("Unexpected null Optional");
            }
            samples[i] = elapsed;
        }
        Arrays.sort(samples);
        return samples[0];
    }
}