package ua.airline.web;

import java.util.List;

/**
 * Unified JSON error payload returned by {@link ErrorHandlingFilter}.
 */
public record ApiError(
        int status,
        String error,
        String message,
        String path,
        List<ViolationDetail> violations
) {
    public record ViolationDetail(String field, String message) {
    }
}