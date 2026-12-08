package ua.airline.web;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/**
 * Deserializes and validates JSON request bodies and writes UTF-8 JSON responses.
 */
public class JsonSupport {

    private final ObjectMapper mapper;
    private final Validator validator;

    public JsonSupport(ObjectMapper mapper, Validator validator) {
        this.mapper = Objects.requireNonNull(mapper, "mapper must not be null");
        this.validator = Objects.requireNonNull(validator, "validator must not be null");
    }

    public <T> T readValid(HttpServletRequest request, Class<T> type) throws IOException {
        Objects.requireNonNull(request, "request must not be null");
        Objects.requireNonNull(type, "type must not be null");

        String contentType = request.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("application/json")) {
            throw new UnsupportedMediaTypeException("Підтримується лише Content-Type: application/json");
        }

        T parsed;
        try {
            parsed = mapper.readValue(request.getInputStream(), type);
        } catch (JsonMappingException ex) {
            throw new BadRequestException("Некоректна структура або тип даних у JSON");
        } catch (IOException ex) {
            throw new BadRequestException("Некоректний синтаксис JSON");
        } catch (RuntimeException ex) {
            throw new BadRequestException("Некоректні дані об'єкта у запиті");
        }

        if (parsed == null) {
            throw new BadRequestException("Тіло запиту не може бути порожнім");
        }

        Set<ConstraintViolation<T>> violations = validator.validate(parsed);
        if (!violations.isEmpty()) {
            List<ApiError.ViolationDetail> details = violations.stream()
                    .map(v -> new ApiError.ViolationDetail(
                            v.getPropertyPath().toString(),
                            v.getMessage()
                    ))
                    .toList();
            throw new BadRequestException("Тіло запиту не пройшло валідацію", details);
        }

        return parsed;
    }

    public <T> void write(HttpServletResponse response, int status, T body) throws IOException {
        Objects.requireNonNull(response, "response must not be null");
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json; charset=UTF-8");
        if (body != null) {
            mapper.writeValue(response.getOutputStream(), body);
        }
    }
}