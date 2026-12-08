package ua.airline.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.airline.model.Passenger;
import ua.airline.repository.PassengerRepository;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * REST servlet exposing {@link PassengerRepository} operations under /api/passengers/*.
 */
public class PassengerServlet extends HttpServlet {

    private static final String BASE_PATH = "/api/passengers";
    private static final int DEFAULT_LIMIT = 50;
    private static final Set<String> SUPPORTED_METHODS = Set.of("GET", "POST", "PUT", "DELETE");

    private static final Map<String, Comparator<Passenger>> SORT_COMPARATORS = Map.of(
            "passportSeriesNum", Comparator.comparing(
                    Passenger::passportSeriesNum, Comparator.nullsLast(String::compareTo)),
            "fullName", Comparator.comparing(
                    Passenger::fullName, Comparator.nullsLast(String::compareToIgnoreCase)),
            "birthDate", Comparator.comparing(
                    Passenger::birthDate, Comparator.nullsLast(LocalDate::compareTo)),
            "loyaltyPoints", Comparator.comparingInt(Passenger::loyaltyPoints)
    );

    private final PassengerRepository repository;
    private final JsonSupport json;

    public PassengerServlet(PassengerRepository repository, JsonSupport json) {
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.json = Objects.requireNonNull(json, "json must not be null");
    }

    @Override
    protected void service(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SUPPORTED_METHODS.contains(req.getMethod())) {
            throw new MethodNotAllowedException("HTTP method '" + req.getMethod() + "' is not allowed");
        }
        super.service(req, resp);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        RequestSupport.ParsedPath parsed = RequestSupport.parseSubPath(req.getPathInfo(), req.getRequestURI());
        switch (parsed.kind()) {
            case STATS -> json.write(resp, 200, repository.groupByBirthYear());
            case ITEM -> {
                Passenger passenger = repository.findByIdentity(parsed.id())
                        .orElseThrow(() -> new NotFoundException("Passenger with id '" + parsed.id() + "' not found"));
                json.write(resp, 200, passenger);
            }
            case COLLECTION -> handleGetCollection(req, resp);
        }
    }

    private void handleGetCollection(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String nameQuery = req.getParameter("name");
        LocalDate bornFrom = parseOptionalDate(req, "bornFrom");
        LocalDate bornTo = parseOptionalDate(req, "bornTo");

        if (bornFrom != null && bornTo != null && bornFrom.isAfter(bornTo)) {
            throw new BadRequestException("bornFrom must not be after bornTo");
        }

        Comparator<Passenger> comparator = RequestSupport.resolveComparator(req, SORT_COMPARATORS, "passportSeriesNum");
        RequestSupport.PageParams page = RequestSupport.parsePagination(req, DEFAULT_LIMIT);

        String normalizedName = nameQuery == null ? null : nameQuery.trim().toLowerCase(Locale.ROOT);

        List<Passenger> filtered = repository.findAllSorted(comparator).stream()
                .filter(p -> normalizedName == null || normalizedName.isEmpty()
                        || (p.fullName() != null
                        && p.fullName().toLowerCase(Locale.ROOT).contains(normalizedName)))
                .filter(p -> bornFrom == null || (p.birthDate() != null && !p.birthDate().isBefore(bornFrom)))
                .filter(p -> bornTo == null || (p.birthDate() != null && !p.birthDate().isAfter(bornTo)))
                .toList();

        List<Passenger> result = RequestSupport.paginate(filtered, page.offset(), page.limit());
        json.write(resp, 200, result);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        RequestSupport.ParsedPath parsed = RequestSupport.parseSubPath(req.getPathInfo(), req.getRequestURI());
        if (parsed.kind() != RequestSupport.ParsedPath.RouteKind.COLLECTION) {
            throw new MethodNotAllowedException("POST is only supported on " + BASE_PATH);
        }

        Passenger created = json.readValid(req, Passenger.class);
        repository.add(created);

        String encodedId = URLEncoder.encode(repository.identityOf(created), StandardCharsets.UTF_8)
                .replace("+", "%20");
        resp.setHeader("Location", BASE_PATH + "/" + encodedId);
        json.write(resp, 201, created);
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        RequestSupport.ParsedPath parsed = RequestSupport.parseSubPath(req.getPathInfo(), req.getRequestURI());
        if (parsed.kind() != RequestSupport.ParsedPath.RouteKind.ITEM) {
            throw new MethodNotAllowedException("PUT requires a resource id at " + BASE_PATH + "/{id}");
        }

        Passenger updated = json.readValid(req, Passenger.class);
        String bodyId = repository.identityOf(updated);
        if (!parsed.id().equals(bodyId)) {
            throw new BadRequestException("Path id '" + parsed.id() + "' does not match body identity '" + bodyId + "'");
        }

        boolean replaced = repository.replace(updated);
        if (!replaced) {
            throw new NotFoundException("Passenger with id '" + parsed.id() + "' not found");
        }

        json.write(resp, 200, updated);
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        RequestSupport.ParsedPath parsed = RequestSupport.parseSubPath(req.getPathInfo(), req.getRequestURI());
        if (parsed.kind() != RequestSupport.ParsedPath.RouteKind.ITEM) {
            throw new MethodNotAllowedException("DELETE requires a resource id at " + BASE_PATH + "/{id}");
        }

        boolean removed = repository.removeByIdentity(parsed.id());
        if (!removed) {
            throw new NotFoundException("Passenger with id '" + parsed.id() + "' not found");
        }

        resp.setStatus(204);
    }

    private LocalDate parseOptionalDate(HttpServletRequest req, String paramName) {
        String raw = req.getParameter(paramName);
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException ex) {
            throw new BadRequestException("Parameter '" + paramName + "' must be a valid ISO date (YYYY-MM-DD)");
        }
    }
}