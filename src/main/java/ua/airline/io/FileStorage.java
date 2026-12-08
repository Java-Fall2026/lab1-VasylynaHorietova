package ua.airline.io;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Generic serializer and deserializer supporting JSON and YAML files with ISO date strings.
 *
 * @param <T> entity type stored in files
 */
public class FileStorage<T> {

    private final Class<T> type;
    private final ObjectMapper jsonMapper;
    private final ObjectMapper yamlMapper;

    public FileStorage(Class<T> type) {
        this.type = Objects.requireNonNull(type, "type must not be null");
        this.jsonMapper = configureMapper(new ObjectMapper());
        this.yamlMapper = configureMapper(new ObjectMapper(new YAMLFactory()));
    }

    public List<T> load(Path file) throws IOException {
        Objects.requireNonNull(file, "file must not be null");
        DataFormat format = DataFormat.fromPath(file);
        ObjectMapper mapper = mapperFor(format);
        CollectionType listType = mapper.getTypeFactory().constructCollectionType(List.class, type);
        return mapper.readValue(file.toFile(), listType);
    }

    public void save(Path file, List<T> items) throws IOException {
        Objects.requireNonNull(file, "file must not be null");
        Objects.requireNonNull(items, "items must not be null");
        DataFormat format = DataFormat.fromPath(file);
        ObjectMapper mapper = mapperFor(format);
        mapper.writerWithDefaultPrettyPrinter().writeValue(file.toFile(), items);
    }

    private ObjectMapper mapperFor(DataFormat format) {
        return switch (format) {
            case JSON -> jsonMapper;
            case YAML -> yamlMapper;
        };
    }

    private static ObjectMapper configureMapper(ObjectMapper mapper) {
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}