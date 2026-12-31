package net.vekn.vtes.service;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.context.Context;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.TraceHeaders;
import org.slf4j.MDC;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

/**
 * Shared JDK {@link HttpClient} + Jackson 3 + OpenTelemetry/MDC trace-header propagation helper
 * used by inter-service HTTP cluster clients.
 */
public final class ClusterHttpSupport {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final OpenTelemetry openTelemetry;

    /**
     * Constructs a cluster HTTP helper with the given dependencies.
     *
     * @param httpClient    JDK HTTP client, must not be null
     * @param objectMapper  Jackson 3 object mapper, must not be null
     * @param openTelemetry OpenTelemetry instance for W3C context propagation, must not be null
     */
    public ClusterHttpSupport(HttpClient httpClient, ObjectMapper objectMapper, OpenTelemetry openTelemetry) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
        this.openTelemetry = Objects.requireNonNull(openTelemetry, "openTelemetry is null");
    }

    /**
     * Creates a default {@link HttpClient} configured with a 2-second connect timeout.
     *
     * @return new HTTP client
     */
    public static HttpClient defaultHttpClient() {
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(2))
                .build();
    }

    /**
     * Returns the underlying {@link HttpClient}.
     *
     * @return HTTP client
     */
    public HttpClient httpClient() {
        return httpClient;
    }

    /**
     * Returns the underlying {@link ObjectMapper}.
     *
     * @return Jackson object mapper
     */
    public ObjectMapper objectMapper() {
        return objectMapper;
    }

    /**
     * Serializes {@code body} as JSON and executes an HTTP request with a 3-second timeout and
     * propagated trace/correlation headers.
     *
     * @param method     HTTP method (e.g. {@code POST}, {@code PUT})
     * @param url        target URL
     * @param body       request body object to serialize as JSON
     * @param require2xx whether non-2xx responses should throw {@link IllegalStateException}
     * @return string HTTP response
     */
    public HttpResponse<String> sendJson(String method, String url, Object body, boolean require2xx) {
        try {
            String json = objectMapper.writeValueAsString(body);
            HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(3))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json)));
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (require2xx) {
                ensure2xx(response, method + " " + url);
            }
            return response;
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            throw new IllegalStateException("HTTP request failed for " + method + " " + url, e);
        }
    }

    /**
     * Injects W3C OpenTelemetry trace context and SLF4J MDC {@link TraceHeaders#X_CORRELATION_ID}
     * into {@code builder} and builds the {@link HttpRequest}.
     *
     * @param builder request builder
     * @return built HTTP request
     */
    public HttpRequest buildRequest(HttpRequest.Builder builder) {
        injectTraceHeaders(builder);
        return builder.build();
    }

    /**
     * Injects W3C OpenTelemetry trace headers and {@link TraceHeaders#X_CORRELATION_ID} from MDC
     * into {@code builder}.
     *
     * @param builder request builder
     */
    public void injectTraceHeaders(HttpRequest.Builder builder) {
        openTelemetry.getPropagators().getTextMapPropagator()
                .inject(Context.current(), builder, HttpRequest.Builder::header);
        String correlationId = MDC.get(TraceHeaders.MDC_CORRELATION_ID);
        if (correlationId != null && !correlationId.isBlank()) {
            builder.header(TraceHeaders.X_CORRELATION_ID, correlationId);
        }
    }

    /**
     * Deserializes a JSON string into {@code type}, wrapping {@link JacksonException} in
     * {@link IllegalStateException}.
     *
     * @param <T>  target type
     * @param body JSON string
     * @param type target class
     * @return deserialized instance
     */
    public <T> T readJson(String body, Class<T> type) {
        try {
            return objectMapper.readValue(body, type);
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to deserialize " + type.getSimpleName(), e);
        }
    }

    /**
     * Attempts to parse an {@link ErrorResponse} from a JSON body, returning {@code null} on blank
     * or non-JSON payloads.
     *
     * @param body response body string, may be {@code null}
     * @return parsed error response, or {@code null}
     */
    public ErrorResponse tryReadError(String body) {
        if (body == null || body.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readValue(body, ErrorResponse.class);
        } catch (JacksonException ignored) {
            return null;
        }
    }

    /**
     * Throws {@link IllegalStateException} if {@code response} status is outside {@code 200..299}.
     *
     * @param response  HTTP response
     * @param operation descriptive operation label for diagnostics
     */
    public static void ensure2xx(HttpResponse<String> response, String operation) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException(
                    operation + " failed with HTTP " + response.statusCode() + ": " + response.body());
        }
    }

    /**
     * Restores the current thread's interrupt flag if {@code e} is an {@link InterruptedException}.
     *
     * @param e caught exception
     */
    public static void restoreInterrupt(Exception e) {
        if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Trims a single trailing {@code /} from {@code url} if present.
     *
     * @param url base URL string
     * @return normalized base URL without trailing slash
     */
    public static String trimTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    /**
     * URL-encodes {@code value} using UTF-8.
     *
     * @param value raw path/query segment
     * @return URL-encoded string
     */
    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /**
     * Returns {@code value} when non-blank, otherwise {@code fallback}.
     *
     * @param value    candidate string
     * @param fallback fallback string
     * @return non-blank string
     */
    public static String nonBlankOrFallback(String value, String fallback) {
        return (value == null || value.isBlank()) ? fallback : value;
    }
}
