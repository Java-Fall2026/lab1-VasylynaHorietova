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

import java.io.IOException;

/**
 * Logs a single summary line for each HTTP request using log level determined by final response status.
 */
public class RequestLoggingFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        long startNanos = System.nanoTime();

        try {
            chain.doFilter(request, response);
        } finally {
            long elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L;
            String query = req.getQueryString();
            String target = (query == null || query.isBlank())
                    ? req.getRequestURI()
                    : req.getRequestURI() + "?" + query;
            int status = resp.getStatus();

            if (status >= 500) {
                log.error("{} {} -> {} ({} ms)", req.getMethod(), target, status, elapsedMs);
            } else if (status >= 400) {
                log.warn("{} {} -> {} ({} ms)", req.getMethod(), target, status, elapsedMs);
            } else {
                log.info("{} {} -> {} ({} ms)", req.getMethod(), target, status, elapsedMs);
            }
        }
    }
}