package ua.airline.web;

import jakarta.servlet.http.HttpServletRequest;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Shared helper for parsing resource paths and query parameters without duplicating logic across servlets.
 */
public final class RequestSupport {

    public enum SortOrder {
        ASC,
        DESC
    }

    public record ParsedPath(RouteKind kind, String id) {
        public enum RouteKind {
            COLLECTION,
            STATS,
            ITEM
        }
    }

    public record PageParams(int limit, int offset) {
    }

    private RequestSupport() {
    }

    public static ParsedPath parseSubPath(String pathInfo, String fullPath) {
        if (pathInfo == null || pathInfo.isEmpty() || "/".equals(pathInfo)) {
            return new ParsedPath(ParsedPath.RouteKind.COLLECTION, null);
        }

        String trimmed = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        if (trimmed.endsWith("/")) {
            throw new NotFoundException("Ресурс за шляхом '" + fullPath + "' не знайдено");
        }

        String[] segments = trimmed.split("/", -1);
        if (segments.length > 1) {
            throw new NotFoundException("Ресурс за шляхом '" + fullPath + "' не знайдено");
        }

        String rawSegment = segments[0];
        if ("stats".equals(rawSegment)) {
            return new ParsedPath(ParsedPath.RouteKind.STATS, null);
        }

        String decodedId = URLDecoder.decode(rawSegment, StandardCharsets.UTF_8);
        if (decodedId.isEmpty()) {
            throw new NotFoundException("Ресурс за шляхом '" + fullPath + "' не знайдено");
        }
        return new ParsedPath(ParsedPath.RouteKind.ITEM, decodedId);
    }

    public static <T> Comparator<T> resolveComparator(
            HttpServletRequest request,
            Map<String, Comparator<T>> comparators,
            String defaultSortKey
    ) {
        String sortParam = request.getParameter("sort");
        String orderParam = request.getParameter("order");

        SortOrder order = parseOrder(orderParam);
        String key = (sortParam == null || sortParam.isBlank()) ? defaultSortKey : sortParam.trim();

        Comparator<T> comparator = comparators.get(key);
        if (comparator == null) {
            throw new BadRequestException("Невідомий параметр сортування 'sort': " + key);
        }

        return order == SortOrder.DESC ? comparator.reversed() : comparator;
    }

    public static SortOrder parseOrder(String orderParam) {
        if (orderParam == null || orderParam.isBlank()) {
            return SortOrder.ASC;
        }
        return switch (orderParam.trim().toUpperCase(Locale.ROOT)) {
            case "ASC" -> SortOrder.ASC;
            case "DESC" -> SortOrder.DESC;
            default -> throw new BadRequestException("Некоректне значення 'order': " + orderParam);
        };
    }

    public static PageParams parsePagination(HttpServletRequest request, int defaultLimit) {
        int limit = parseNonNegativeInt(request.getParameter("limit"), "limit", defaultLimit);
        int offset = parseNonNegativeInt(request.getParameter("offset"), "offset", 0);
        return new PageParams(limit, offset);
    }

    public static Integer parseOptionalInt(HttpServletRequest request, String name) {
        String raw = request.getParameter(name);
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ex) {
            throw new BadRequestException("Параметр '" + name + "' має бути цілим числом");
        }
    }

    public static <T> List<T> paginate(List<T> items, int offset, int limit) {
        if (offset >= items.size()) {
            return List.of();
        }
        int end = Math.min(items.size(), offset + limit);
        return items.subList(offset, end);
    }

    private static int parseNonNegativeInt(String raw, String name, int defaultValue) {
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            int value = Integer.parseInt(raw.trim());
            if (value < 0) {
                throw new BadRequestException("Параметр '" + name + "' не може бути від'ємним");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw new BadRequestException("Параметр '" + name + "' має бути цілим числом");
        }
    }
}