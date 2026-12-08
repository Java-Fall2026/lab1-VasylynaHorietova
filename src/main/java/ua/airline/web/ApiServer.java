package ua.airline.web;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.DispatcherType;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.eclipse.jetty.ee10.servlet.FilterHolder;
import org.eclipse.jetty.ee10.servlet.ServletContextHandler;
import org.eclipse.jetty.ee10.servlet.ServletHolder;
import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import ua.airline.repository.AirportRepository;
import ua.airline.repository.PassengerRepository;

import java.util.EnumSet;
import java.util.Objects;

/**
 * Embedded Jetty 12 server hosting the REST API for airports and passengers.
 */
public class ApiServer {

    private final int configuredPort;
    private final Server server;
    private final ServerConnector connector;

    public ApiServer(int port, AirportRepository airports, PassengerRepository passengers) {
        Objects.requireNonNull(airports, "airports repository must not be null");
        Objects.requireNonNull(passengers, "passengers repository must not be null");
        if (port < 0) {
            throw new IllegalArgumentException("port must not be negative");
        }
        this.configuredPort = port;

        ObjectMapper mapper = createJsonMapper();
        Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
        JsonSupport json = new JsonSupport(mapper, validator);

        AirportServlet airportServlet = new AirportServlet(airports, json);
        PassengerServlet passengerServlet = new PassengerServlet(passengers, json);
        ErrorHandlingFilter errorHandlingFilter = new ErrorHandlingFilter(json);
        RequestLoggingFilter requestLoggingFilter = new RequestLoggingFilter();

        this.server = new Server();
        this.connector = new ServerConnector(this.server);
        this.connector.setPort(port);
        this.server.addConnector(this.connector);

        ServletContextHandler context = new ServletContextHandler(ServletContextHandler.NO_SESSIONS);
        context.setContextPath("/");

        EnumSet<DispatcherType> dispatchers = EnumSet.of(DispatcherType.REQUEST, DispatcherType.ERROR);
        context.addFilter(new FilterHolder(requestLoggingFilter), "/*", dispatchers);
        context.addFilter(new FilterHolder(errorHandlingFilter), "/*", dispatchers);

        context.addServlet(new ServletHolder(airportServlet), "/api/airports/*");
        context.addServlet(new ServletHolder(passengerServlet), "/api/passengers/*");

        this.server.setHandler(context);
    }

    public void start() throws Exception {
        server.start();
    }

    public void stop() throws Exception {
        server.stop();
    }

    public int port() {
        int localPort = connector.getLocalPort();
        return localPort > 0 ? localPort : configuredPort;
    }

    private static ObjectMapper createJsonMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}