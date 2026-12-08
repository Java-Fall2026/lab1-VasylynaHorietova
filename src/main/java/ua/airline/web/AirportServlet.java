package ua.airline.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ua.airline.model.Airport;
import ua.airline.repository.AirportRepository;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * REST servlet exposing {@link AirportRepository} operations under /api/airports/*.
 */
public class AirportServlet extends HttpServlet {

    private static final String BASE_PATH = "/api/airports";
    private static final int DEFAULT_LIMIT = 50;
    private static final Set<String> SUPPORTED_METHODS = Set.of("GET", "POST", "PUT", "DELETE");

    private static final Map<String, Comparator<Airport>> SORT_COMPARATORS = Map.of(
            "iataCode", Comparator.comparing(Airport::iataCode, Comparator.nullsLast(String::compareTo)),
            "cityName", Comparator.comparing(Airport::cityName, Comparator.nullsLast(String::compareToIgnoreCase)),
            "hubRating", Comparator.comparingInt(Airport::hubRating),
            "countryCode", Comparator.comparing(Airport::countryCode, Comparator.nullsLast(String::compareTo))
    );

    private final AirportRepository repository;
    private final JsonSupport json;

    public AirportServlet(AirportRepository repository, JsonSupport json) {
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
            case STATS -> json.write(resp, 200, repository.countByCityInitial());
            case ITEM -> {
                Airport airport = repository.findByIdentity(parsed.id())
                        .orElseThrow(() -> new NotFoundException("Airport with id '" + parsed.id() + "' not found"));
                json.write(resp, 200, airport);
            }
            case COLLECTION -> handleGetCollection(req, resp);
        }
    }

    private void handleGetCollection(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String cityQuery = req.getParameter("city");
        Integer minRating = RequestSupport.parseOptionalInt(req, "minRating");
        Integer maxRating = RequestSupport.parseOptionalInt(req, "maxRating");

        if (minRating != null && maxRating != null && minRating > maxRating) {
            throw new BadRequestException("minRating must not exceed maxRating");
        }

        Comparator<Airport> comparator = RequestSupport.resolveComparator(req, SORT_COMPARATORS, "iataCode");
        RequestSupport.PageParams page = RequestSupport.parsePagination(req, DEFAULT_LIMIT);

        String normalizedCity = cityQuery == null ? null : cityQuery.trim().toLowerCase(Locale.ROOT);

        List<Airport> filtered = repository.findAllSorted(comparator).stream()
                .filter(airport -> normalizedCity == null || normalizedCity.isEmpty()
                        || (airport.cityName() != null
                        && airport.cityName().toLowerCase(Locale.ROOT).contains(normalizedCity)))
                .filter(airport -> minRating == null || airport.hubRating() >= minRating)
                .filter(airport -> maxRating == null || airport.hubRating() <= maxRating)
                .toList();

        List<Airport> result = RequestSupport.paginate(filtered, page.offset(), page.limit());
        json.write(resp, 200, result);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        RequestSupport.ParsedPath parsed = RequestSupport.parseSubPath(req.getPathInfo(), req.getRequestURI());
        if (parsed.kind() != RequestSupport.ParsedPath.RouteKind.COLLECTION) {
            throw new MethodNotAllowedException("POST is only supported on " + BASE_PATH);
        }

        Airport created = json.readValid(req, Airport.class);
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

        Airport updated = json.readValid(req, Airport.class);
        String bodyId = repository.identityOf(updated);
        if (!parsed.id().equals(bodyId)) {
            throw new BadRequestException("Path id '" + parsed.id() + "' does not match body identity '" + bodyId + "'");
        }

        boolean replaced = repository.replace(updated);
        if (!replaced) {
            throw new NotFoundException("Airport with id '" + parsed.id() + "' not found");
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
            throw new NotFoundException("Airport with id '" + parsed.id() + "' not found");
        }

        resp.setStatus(204);
    }
}