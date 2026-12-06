package net.vekn.vtes.backend;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.MDC;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import io.opentelemetry.api.OpenTelemetry;
import io.opentelemetry.context.Context;
import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.ClaimGameRequest;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.PlayerRoute;
import net.vekn.vtes.protocol.TraceHeaders;

/**
 * JDK {@link HttpClient}-backed implementation of {@link BackendClusterClient} communicating with
 * {@code vtes-registry} and dynamic {@code vtes-frontend} instances over JSON/HTTP.
 */
@ApplicationScoped
public class HttpBackendClusterClient implements BackendClusterClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final OpenTelemetry openTelemetry;
    private final String registryBaseUrl;

    /**
     * Constructs the cluster HTTP client configured with the registry base URL, Jackson mapper,
     * and OpenTelemetry context propagator.
     *
     * @param objectMapper    JSON serializer/deserializer, must not be null
     * @param openTelemetry   OpenTelemetry entry point for W3C header propagation, must not be null
     * @param registryBaseUrl base URL of {@code vtes-registry}, must not be null or blank
     */
    @Inject
    public HttpBackendClusterClient(
            ObjectMapper objectMapper,
            OpenTelemetry openTelemetry,
            @ConfigProperty(name = "vtes.backend.registry-url", defaultValue = "http://localhost:8081")
            String registryBaseUrl) {
        this(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(),
                objectMapper,
                openTelemetry,
                registryBaseUrl);
    }

    HttpBackendClusterClient(HttpClient httpClient, ObjectMapper objectMapper, String registryBaseUrl) {
        this(httpClient, objectMapper, OpenTelemetry.noop(), registryBaseUrl);
    }

    private HttpBackendClusterClient(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            OpenTelemetry openTelemetry,
            String registryBaseUrl) {
        this.httpClient = Objects.requireNonNull(httpClient, "httpClient is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
        this.openTelemetry = Objects.requireNonNull(openTelemetry, "openTelemetry is null");
        this.registryBaseUrl = trimTrailingSlash(Objects.requireNonNull(registryBaseUrl, "registryBaseUrl is null"));
    }

    @Override
    public void registerBackend(BackendInstanceRegistration registration) {
        Objects.requireNonNull(registration, "registration is null");
        String url = registryBaseUrl + "/api/v1/registry/instances/backends/" + encode(registration.instanceId());
        sendJson("PUT", url, registration, true);
    }

    @Override
    public void unregisterBackend(String instanceId) {
        Objects.requireNonNull(instanceId, "instanceId is null");
        String url = registryBaseUrl + "/api/v1/registry/instances/backends/" + encode(instanceId);
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(3))
                .DELETE());
        try {
            httpClient.send(req, HttpResponse.BodyHandlers.discarding());
        } catch (IOException | InterruptedException e) {
            restoreInterrupt(e);
        }
    }

    @Override
    public Optional<GameRoute> claimGame(UUID gameId, String preferredBackendId, long leaseTtlMs) {
        Objects.requireNonNull(gameId, "gameId is null");
        String url = registryBaseUrl + "/api/v1/registry/games/" + gameId + "/claim";
        HttpResponse<String> response = sendJson(
                "POST", url, new ClaimGameRequest(gameId, preferredBackendId, leaseTtlMs), false);
        if (response.statusCode() == 503 || response.statusCode() == 404) {
            return Optional.empty();
        }
        ensure2xx(response, "claimGame");
        return Optional.of(readJson(response.body(), GameRoute.class));
    }

    @Override
    public Optional<GameRoute> renewLease(UUID gameId, LeaseRenewalRequest request) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(request, "request is null");
        String url = registryBaseUrl + "/api/v1/registry/games/" + gameId + "/lease";
        HttpResponse<String> response = sendJson("PUT", url, request, false);
        if (response.statusCode() == 404 || response.statusCode() == 409) {
            return Optional.empty();
        }
        ensure2xx(response, "renewLease");
        return Optional.of(readJson(response.body(), GameRoute.class));
    }

    @Override
    public void releaseGame(UUID gameId, String backendInstanceId, long leaseEpoch) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(backendInstanceId, "backendInstanceId is null");
        String url = registryBaseUrl + "/api/v1/registry/games/" + gameId
                + "?backendInstanceId=" + encode(backendInstanceId)
                + "&leaseEpoch=" + leaseEpoch;
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(3))
                .DELETE());
        try {
            httpClient.send(req, HttpResponse.BodyHandlers.discarding());
        } catch (IOException | InterruptedException e) {
            restoreInterrupt(e);
        }
    }

    @Override
    public Optional<PlayerRoute> findPlayer(UUID playerExternalId) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        String url = registryBaseUrl + "/api/v1/registry/players/" + playerExternalId;
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(3))
                .header("Accept", "application/json")
                .GET());
        try {
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                return Optional.empty();
            }
            ensure2xx(response, "findPlayer");
            return Optional.of(readJson(response.body(), PlayerRoute.class));
        } catch (IOException | InterruptedException e) {
            restoreInterrupt(e);
            throw new IllegalStateException("Failed to query player route from registry", e);
        }
    }

    @Override
    public boolean deliverToFrontend(String frontendBaseUrl, String deliveryKey, OutboundMessageEnvelope envelope) {
        Objects.requireNonNull(frontendBaseUrl, "frontendBaseUrl is null");
        Objects.requireNonNull(deliveryKey, "deliveryKey is null");
        Objects.requireNonNull(envelope, "envelope is null");
        String url = trimTrailingSlash(frontendBaseUrl) + "/api/v1/frontend/deliver";
        try {
            String json = objectMapper.writeValueAsString(envelope);
            HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(3))
                    .header("Content-Type", "application/json")
                    .header(TraceHeaders.X_DELIVERY_KEY, deliveryKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json)));
            HttpResponse<Void> response = httpClient.send(req, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return true;
            }
            return false;
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            return false;
        }
    }

    private HttpResponse<String> sendJson(String method, String url, Object body, boolean require2xx) {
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

    private HttpRequest buildRequest(HttpRequest.Builder builder) {
        injectTraceHeaders(builder);
        return builder.build();
    }

    private void injectTraceHeaders(HttpRequest.Builder builder) {
        openTelemetry.getPropagators().getTextMapPropagator()
                .inject(Context.current(), builder, HttpRequest.Builder::header);
        String correlationId = MDC.get(TraceHeaders.MDC_CORRELATION_ID);
        if (correlationId != null && !correlationId.isBlank()) {
            builder.header(TraceHeaders.X_CORRELATION_ID, correlationId);
        }
    }

    private <T> T readJson(String body, Class<T> type) {
        try {
            return objectMapper.readValue(body, type);
        } catch (JacksonException e) {
            throw new IllegalStateException("Failed to deserialize " + type.getSimpleName(), e);
        }
    }

    private static void ensure2xx(HttpResponse<String> response, String operation) {
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new IllegalStateException(
                    operation + " failed with HTTP " + response.statusCode() + ": " + response.body());
        }
    }

    private static void restoreInterrupt(Exception e) {
        if (e instanceof InterruptedException) {
            Thread.currentThread().interrupt();
        }
    }

    private static String trimTrailingSlash(String url) {
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
