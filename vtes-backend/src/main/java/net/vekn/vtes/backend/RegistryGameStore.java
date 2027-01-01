package net.vekn.vtes.backend;

import io.opentelemetry.api.OpenTelemetry;
import net.vekn.vtes.protocol.ErrorResponse;
import net.vekn.vtes.protocol.GameSnapshot;
import net.vekn.vtes.service.ClusterHttpSupport;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * {@link GameStore} implementation that persists and loads serialized VTES game snapshots through
 * {@code vtes-registry}'s PostgreSQL-backed snapshot REST API, propagating W3C OpenTelemetry trace
 * context and {@code X-Correlation-Id} headers.
 */
public final class RegistryGameStore implements GameStore {

    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    private final ClusterHttpSupport http;
    private final String registryBaseUrl;

    /**
     * Constructs a registry-backed game store using a default JDK {@link HttpClient}.
     *
     * @param registryBaseUrl base URL of {@code vtes-registry}, must not be null or blank
     * @param objectMapper    Jackson object mapper managed by Quarkus, must not be null
     * @param openTelemetry   OpenTelemetry entry point for W3C header propagation, must not be null
     */
    public RegistryGameStore(String registryBaseUrl, ObjectMapper objectMapper, OpenTelemetry openTelemetry) {
        this(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(),
                registryBaseUrl,
                objectMapper,
                openTelemetry);
    }

    RegistryGameStore(
            HttpClient httpClient,
            String registryBaseUrl,
            ObjectMapper objectMapper,
            OpenTelemetry openTelemetry) {
        Objects.requireNonNull(registryBaseUrl, "registryBaseUrl is null");
        if (registryBaseUrl.isBlank()) {
            throw new IllegalArgumentException("registryBaseUrl is blank");
        }
        this.http = new ClusterHttpSupport(httpClient, objectMapper, openTelemetry);
        this.registryBaseUrl = ClusterHttpSupport.trimTrailingSlash(registryBaseUrl);
    }

    @Override
    public Optional<StoredGameSnapshot> load(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        String url = snapshotUrl(gameId);
        HttpRequest req = http.buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(REQUEST_TIMEOUT)
                .header("Accept", "application/json")
                .GET());
        try {
            HttpResponse<String> response = http.httpClient().send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                return Optional.empty();
            }
            ClusterHttpSupport.ensure2xx(response, "loadGameSnapshot");
            return Optional.of(toStored(http.readJson(response.body(), GameSnapshot.Snapshot.class)));
        } catch (IOException | InterruptedException e) {
            ClusterHttpSupport.restoreInterrupt(e);
            throw new IllegalStateException("Failed to load game snapshot from registry for game " + gameId, e);
        }
    }

    @Override
    public StoredGameSnapshot create(UUID gameId, long leaseEpoch, String stateJson) {
        return create(gameId, leaseEpoch, stateJson, null);
    }

    @Override
    public StoredGameSnapshot create(
            UUID gameId, long leaseEpoch, String stateJson, GameSnapshot.Metadata metadata) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(stateJson, "stateJson is null");
        HttpResponse<String> response = sendSnapshotJson(
                "POST", snapshotUrl(gameId), new GameSnapshot.CreateRequest(leaseEpoch, stateJson, metadata));
        if (response.statusCode() == 409) {
            throw new IllegalStateException("Game snapshot already exists: " + gameId);
        }
        ClusterHttpSupport.ensure2xx(response, "createGameSnapshot");
        return toStored(http.readJson(response.body(), GameSnapshot.Snapshot.class));
    }

    @Override
    public StoredGameSnapshot save(UUID gameId, long leaseEpoch, long expectedVersion, String stateJson) {
        return save(gameId, leaseEpoch, expectedVersion, stateJson, null);
    }

    @Override
    public StoredGameSnapshot save(
            UUID gameId,
            long leaseEpoch,
            long expectedVersion,
            String stateJson,
            GameSnapshot.Metadata metadata) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(stateJson, "stateJson is null");
        HttpResponse<String> response = sendSnapshotJson(
                "PUT",
                snapshotUrl(gameId),
                new GameSnapshot.SaveRequest(leaseEpoch, expectedVersion, stateJson, metadata));
        if (response.statusCode() == 404) {
            throw new GameNotFoundException(gameId);
        }
        if (response.statusCode() == 409) {
            ErrorResponse err = http.tryReadError(response.body());
            String msg = err != null && err.message() != null
                    ? err.message()
                    : "Stale lease or version conflict saving snapshot for game " + gameId;
            throw new StaleLeaseException(msg);
        }
        ClusterHttpSupport.ensure2xx(response, "saveGameSnapshot");
        return toStored(http.readJson(response.body(), GameSnapshot.Snapshot.class));
    }

    @Override
    public void delete(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        String url = snapshotUrl(gameId);
        HttpRequest req = http.buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(REQUEST_TIMEOUT)
                .DELETE());
        try {
            HttpResponse<String> response = http.httpClient().send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 404) {
                ClusterHttpSupport.ensure2xx(response, "deleteGameSnapshot");
            }
        } catch (IOException | InterruptedException e) {
            ClusterHttpSupport.restoreInterrupt(e);
            throw new IllegalStateException("Failed to delete game snapshot from registry for game " + gameId, e);
        }
    }

    @Override
    public void clear() {
        // Registry-backed store is shared across cluster nodes; bulk clear is intentionally unsupported.
    }

    private HttpResponse<String> sendSnapshotJson(String method, String url, Object body) {
        try {
            String json = http.objectMapper().writeValueAsString(body);
            HttpRequest req = http.buildRequest(HttpRequest.newBuilder(URI.create(url))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(json)));
            return http.httpClient().send(req, HttpResponse.BodyHandlers.ofString());
        } catch (IOException | InterruptedException | JacksonException e) {
            ClusterHttpSupport.restoreInterrupt(e);
            throw new IllegalStateException("HTTP request failed for " + method + " " + url, e);
        }
    }

    private String snapshotUrl(UUID gameId) {
        return registryBaseUrl + "/api/v1/registry/games/" + gameId + "/snapshot";
    }

    private static StoredGameSnapshot toStored(GameSnapshot.Snapshot snap) {
        return new StoredGameSnapshot(
                snap.gameId(),
                snap.leaseEpoch(),
                snap.version(),
                snap.stateJson(),
                snap.updatedAtEpochMs());
    }
}
