package ua.airline.web;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ua.airline.repository.DuplicateIdentityException;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

/**
 * Single point converting exceptions thrown by downstream filters or servlets into {@link ApiError} JSON responses.
 */
public class ErrorHandlingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandlingFilter.class);

    private final JsonSupport json;

    public ErrorHandlingFilter(JsonSupport json) {
        this.json = Objects.requireNonNull(json, "json must not be null");
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        String path = req.getRequestURI();

        try {
            chain.doFilter(request, response);
        } catch (BadRequestException ex) {
            json.write(resp, 400, new ApiError(400, "Bad Request", ex.getMessage(), path, ex.violations()));
        } catch (NotFoundException ex) {
            json.write(resp, 404, new ApiError(404, "Not Found", ex.getMessage(), path, List.of()));
        } catch (MethodNotAllowedException ex) {
            json.write(resp, 405, new ApiError(405, "Method Not Allowed", ex.getMessage(), path, List.of()));
        } catch (DuplicateIdentityException ex) {
            json.write(resp, 409, new ApiError(409, "Conflict", ex.getMessage(), path, List.of()));
        } catch (UnsupportedMediaTypeException ex) {
            json.write(resp, 415, new ApiError(415, "Unsupported Media Type", ex.getMessage(), path, List.of()));
        } catch (Exception ex) {
            log.error("Unhandled exception during {} {}", req.getMethod(), path, ex);
            json.write(resp, 500, new ApiError(
                    500,
                    "Internal Server Error",
                    "Внутрішня помилка сервера",
                    path,
                    List.of()
            ));
        }
    }
}