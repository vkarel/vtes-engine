package net.vekn.vtes.frontend;

import io.opentelemetry.api.OpenTelemetry;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.*;
import net.vekn.vtes.service.ClusterHttpSupport;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * JDK {@link HttpClient}-backed implementation of {@link FrontendClusterClient} communicating with
 * {@code vtes-registry}, peer {@code vtes-frontend} nodes, and {@code vtes-backend} hosts over
 * JSON/HTTP.
 */
@ApplicationScoped
public class HttpFrontendClusterClient implements FrontendClusterClient {

    private final ClusterHttpSupport http;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final String registryBaseUrl;

    /**
     * Constructs the HTTP cluster client configured with the registry URL, Quarkus Jackson mapper,
     * and OpenTelemetry context propagator.
     *
     * @param objectMapper    JSON serializer/deserializer, must not be null
     * @param openTelemetry   OpenTelemetry entry point for W3C header propagation, must not be null
     * @param registryBaseUrl base URL of {@code vtes-registry}, must not be null
     */
    @Inject
    public HttpFrontendClusterClient(
            ObjectMapper objectMapper,
            OpenTelemetry openTelemetry,
            @ConfigProperty(name = "vtes.frontend.registry-url", defaultValue = "http://localhost:8081")
            String registryBaseUrl) {
        this(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build(),
                objectMapper,
                openTelemetry,
                registryBaseUrl);
    }

    HttpFrontendClusterClient(HttpClient httpClient, ObjectMapper objectMapper, String registryBaseUrl) {
        this(httpClient, objectMapper, OpenTelemetry.noop(), registryBaseUrl);
    }

    private HttpFrontendClusterClient(
            HttpClient httpClient,
            ObjectMapper objectMapper,
            OpenTelemetry openTelemetry,
            String registryBaseUrl) {
        this.http = new ClusterHttpSupport(httpClient, objectMapper, openTelemetry);
        this.httpClient = this.http.httpClient();
        this.objectMapper = this.http.objectMapper();
        this.registryBaseUrl = trimTrailingSlash(Objects.requireNonNull(registryBaseUrl, "registryBaseUrl is null"));
    }

    @Override
    public void registerFrontend(FrontendInstanceRegistration registration) {
        Objects.requireNonNull(registration, "registration is null");
        String url = registryBaseUrl + "/api/v1/registry/instances/frontends/" + encode(registration.instanceId());
        sendJson("PUT", url, registration, true);
    }

    @Override
    public void unregisterFrontend(String instanceId) {
        Objects.requireNonNull(instanceId, "instanceId is null");
        String url = registryBaseUrl + "/api/v1/registry/instances/frontends/" + encode(instanceId);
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
    public PlayerRegistrationResponse registerPlayer(PlayerRegistrationRequest request) {
        Objects.requireNonNull(request, "request is null");
        String url = registryBaseUrl + "/api/v1/registry/players/" + request.playerExternalId();
        HttpResponse<String> response = sendJson("PUT", url, request, true);
        return readJson(response.body(), PlayerRegistrationResponse.class);
    }

    @Override
    public void unregisterPlayer(UUID playerExternalId, long connectionEpoch) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        String url = registryBaseUrl + "/api/v1/registry/players/" + playerExternalId
                + "?connectionEpoch=" + connectionEpoch;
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
    public Optional<GameRoute> findGame(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        String url = registryBaseUrl + "/api/v1/registry/games/" + gameId;
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(3))
                .header("Accept", "application/json")
                .GET());
        try {
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                return Optional.empty();
            }
            ensure2xx(response, "findGame");
            return Optional.of(readJson(response.body(), GameRoute.class));
        } catch (IOException | InterruptedException e) {
            restoreInterrupt(e);
            throw new IllegalStateException("Failed to look up game route from registry", e);
        }
    }

    @Override
    public Optional<GameRoute> claimGame(UUID gameId) {
        return claimGame(gameId, null);
    }

    @Override
    public Optional<GameRoute> claimGame(UUID gameId, String failedBackendId) {
        Objects.requireNonNull(gameId, "gameId is null");
        String url = registryBaseUrl + "/api/v1/registry/games/" + gameId + "/claim";
        HttpResponse<String> response = sendJson(
                "POST", url, new ClaimGameRequest(gameId, null, 0L, failedBackendId), false);
        if (response.statusCode() == 404 || response.statusCode() == 503) {
            return Optional.empty();
        }
        ensure2xx(response, "claimGame");
        return Optional.of(readJson(response.body(), GameRoute.class));
    }

    @Override
    public void supersedeRemoteSession(
            String frontendBaseUrl,
            UUID playerExternalId,
            long supersededByEpoch,
            String deliveryKey) {
        Objects.requireNonNull(frontendBaseUrl, "frontendBaseUrl is null");
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        Objects.requireNonNull(deliveryKey, "deliveryKey is null");
        String url = trimTrailingSlash(frontendBaseUrl) + "/api/v1/frontend/sessions/" + playerExternalId
                + "?supersededByEpoch=" + supersededByEpoch;
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(2))
                .header(TraceHeaders.X_DELIVERY_KEY, deliveryKey)
                .DELETE());
        try {
            httpClient.send(req, HttpResponse.BodyHandlers.discarding());
        } catch (IOException | InterruptedException e) {
            restoreInterrupt(e);
        }
    }

    @Override
    public BackendCallResult subscribeGame(String backendBaseUrl, SubscribeGameRequest request) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(request, "request is null");
        String url = trimTrailingSlash(backendBaseUrl)
                + "/api/v1/backend/games/" + request.gameId() + "/subscribe";
        return postToBackend(url, request);
    }

    @Override
    public void unsubscribeGame(String backendBaseUrl, UUID gameId, UUID playerExternalId) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        String url = trimTrailingSlash(backendBaseUrl)
                + "/api/v1/backend/games/" + gameId
                + "/unsubscribe?playerExternalId=" + playerExternalId;
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(2))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.noBody()));
        try {
            httpClient.send(req, HttpResponse.BodyHandlers.discarding());
        } catch (IOException | InterruptedException e) {
            restoreInterrupt(e);
        }
    }

    @Override
    public BackendCallResult sendInboundMessage(String backendBaseUrl, InboundMessageEnvelope envelope) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(envelope, "envelope is null");
        String url = trimTrailingSlash(backendBaseUrl)
                + "/api/v1/backend/games/" + envelope.gameId() + "/messages";
        return postToBackend(url, envelope);
    }

    @Override
    public List<BackendInstanceRegistration> listBackends() {
        String url = registryBaseUrl + "/api/v1/registry/instances/backends";
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(3))
                .header("Accept", "application/json")
                .GET());
        try {
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            ensure2xx(response, "listBackends");
            return objectMapper.readValue(response.body(), new TypeReference<>() {
            });
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            return List.of();
        }
    }

    @Override
    public List<GameLobby.LobbyState> listOpenLobbies(String backendBaseUrl) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/lobbies";
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET());
        try {
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return List.of();
            }
            return objectMapper.readValue(response.body(), new TypeReference<>() {
            });
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            return List.of();
        }
    }

    @Override
    public ProxyHttpResponse listPreconstructedDecks(
            String backendBaseUrl,
            GameLobby.DeckValidatorType validator) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(validator, "validator is null");
        String url = trimTrailingSlash(backendBaseUrl)
                + "/api/v1/backend/precons?validator=" + encode(validator.name());
        return proxyToBackend("GET", url, null, null);
    }

    @Override
    public ProxyHttpResponse listAllPreconstructedDecks(String backendBaseUrl) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/precons?validator=ALL";
        return proxyToBackend("GET", url, null, null);
    }

    @Override
    public ProxyHttpResponse listCards(String backendBaseUrl) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/cards";
        return proxyToBackend("GET", url, null, null);
    }

    @Override
    public ProxyHttpResponse createScenario(String backendBaseUrl, CreateScenarioRequest request) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(request, "request is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/scenarios";
        return proxyToBackend("POST", url, request, request.gameId());
    }

    @Override
    public ProxyHttpResponse createLobby(String backendBaseUrl, GameLobby.CreateLobbyRequest request) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(request, "request is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/lobbies";
        return proxyToBackend("POST", url, request, request.gameId());
    }

    @Override
    public ProxyHttpResponse getLobby(String backendBaseUrl, UUID gameId) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(gameId, "gameId is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/lobbies/" + gameId;
        return proxyToBackend("GET", url, null, gameId);
    }

    @Override
    public ProxyHttpResponse joinLobby(String backendBaseUrl, UUID gameId, GameLobby.JoinLobbyRequest request) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(request, "request is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/lobbies/" + gameId + "/join";
        return proxyToBackend("POST", url, request, gameId);
    }

    @Override
    public ProxyHttpResponse selectLobbyDeck(String backendBaseUrl, UUID gameId, GameLobby.SelectDeckRequest request) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(request, "request is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/lobbies/" + gameId + "/deck";
        return proxyToBackend("PUT", url, request, gameId);
    }

    @Override
    public ProxyHttpResponse startLobby(String backendBaseUrl, UUID gameId, GameLobby.StartLobbyRequest request) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(request, "request is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/lobbies/" + gameId + "/start";
        return proxyToBackend("POST", url, request, gameId);
    }

    @Override
    public ProxyHttpResponse fetchBackendHealth(String backendBaseUrl) {
        Objects.requireNonNull(backendBaseUrl, "backendBaseUrl is null");
        String url = trimTrailingSlash(backendBaseUrl) + "/api/v1/backend/health";
        return proxyToBackend("GET", url, null, null);
    }

    private ProxyHttpResponse proxyToBackend(String method, String url, Object body, UUID gameId) {
        try {
            HttpRequest.BodyPublisher publisher = body == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(body));
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(15))
                    .header("Accept", "application/json")
                    .method(method, publisher);
            if (body != null) {
                builder.header("Content-Type", "application/json");
            }
            HttpResponse<String> response = httpClient.send(buildRequest(builder), HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            String responseBody = response.body();
            if (responseBody == null || responseBody.isBlank()) {
                responseBody = status >= 200 && status < 300
                        ? "{}"
                        : serializeError("HTTP_" + status, "Backend returned HTTP " + status, gameId);
            }
            return new ProxyHttpResponse(status, responseBody);
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            String msg = nonBlankOrFallback(e.getMessage(), "Backend unreachable");
            return new ProxyHttpResponse(503, serializeError("BACKEND_UNREACHABLE", msg, gameId));
        }
    }

    private String serializeError(String code, String message, UUID gameId) {
        try {
            return objectMapper.writeValueAsString(new ErrorResponse(code, message, gameId));
        } catch (JacksonException e) {
            return "{\"code\":\"BACKEND_UNREACHABLE\",\"message\":\"Backend request failed\"}";
        }
    }

    @Override
    public ProxyHttpResponse registerAccount(PlayerAuth.RegisterRequest request) {
        Objects.requireNonNull(request, "request is null");
        return proxyToBackend("POST", registryBaseUrl + "/api/v1/registry/auth/register", request, null);
    }

    @Override
    public ProxyHttpResponse loginAccount(PlayerAuth.LoginRequest request) {
        Objects.requireNonNull(request, "request is null");
        return proxyToBackend("POST", registryBaseUrl + "/api/v1/registry/auth/login", request, null);
    }

    @Override
    public ProxyHttpResponse loginAsGuest(PlayerAuth.GuestLoginRequest request) {
        Objects.requireNonNull(request, "request is null");
        return proxyToBackend("POST", registryBaseUrl + "/api/v1/registry/auth/guest", request, null);
    }

    @Override
    public ProxyHttpResponse loginWithOAuth(PlayerAuth.OAuthLoginRequest request) {
        Objects.requireNonNull(request, "request is null");
        return proxyToBackend("POST", registryBaseUrl + "/api/v1/registry/auth/oauth", request, null);
    }

    @Override
    public Optional<PlayerAuth.PlayerProfile> lookupSession(String sessionToken) {
        Objects.requireNonNull(sessionToken, "sessionToken is null");
        if (sessionToken.isBlank()) {
            return Optional.empty();
        }
        String url = registryBaseUrl + "/api/v1/registry/auth/session";
        try {
            String json = objectMapper.writeValueAsString(new PlayerAuth.SessionTokenRequest(sessionToken));
            HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(3))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)));
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return Optional.of(readJson(response.body(), PlayerAuth.PlayerProfile.class));
            }
            return Optional.empty();
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            return Optional.empty();
        }
    }

    @Override
    public void logoutSession(String sessionToken) {
        Objects.requireNonNull(sessionToken, "sessionToken is null");
        if (sessionToken.isBlank()) {
            return;
        }
        String url = registryBaseUrl + "/api/v1/registry/auth/logout";
        try {
            String json = objectMapper.writeValueAsString(new PlayerAuth.SessionTokenRequest(sessionToken));
            HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(3))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)));
            httpClient.send(req, HttpResponse.BodyHandlers.discarding());
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
        }
    }

    @Override
    public List<GameSnapshot.ActiveGameSummary> listPlayerActiveGames(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId is null");
        String url = registryBaseUrl + "/api/v1/registry/players/" + playerId + "/games";
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(3))
                .header("Accept", "application/json")
                .GET());
        try {
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return List.copyOf(objectMapper.readValue(
                        response.body(), new TypeReference<List<GameSnapshot.ActiveGameSummary>>() {}));
            }
            return List.of();
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            return List.of();
        }
    }

    @Override
    public LobbyChat.CommunityState getCommunityState(long sinceId) {
        String url = registryBaseUrl + "/api/v1/registry/community?sinceId=" + Math.max(0L, sinceId);
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(3))
                .header("Accept", "application/json")
                .GET());
        try {
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return readJson(response.body(), LobbyChat.CommunityState.class);
            }
            return new LobbyChat.CommunityState(List.of(), List.of());
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            return new LobbyChat.CommunityState(List.of(), List.of());
        }
    }

    @Override
    public LobbyChat.CommunityState sendCommunityHeartbeat(LobbyChat.PresenceHeartbeatRequest request) {
        Objects.requireNonNull(request, "request is null");
        String url = registryBaseUrl + "/api/v1/registry/community/heartbeat";
        try {
            String json = objectMapper.writeValueAsString(request);
            HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(3))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)));
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                return readJson(response.body(), LobbyChat.CommunityState.class);
            }
            return new LobbyChat.CommunityState(List.of(), List.of());
        } catch (IOException | InterruptedException | JacksonException e) {
            restoreInterrupt(e);
            return new LobbyChat.CommunityState(List.of(), List.of());
        }
    }

    @Override
    public ProxyHttpResponse postCommunityChat(LobbyChat.SendChatRequest request) {
        Objects.requireNonNull(request, "request is null");
        return proxyToBackend("POST", registryBaseUrl + "/api/v1/registry/community/chat", request, null);
    }

    @Override
    public void removeCommunityPresence(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId is null");
        String url = registryBaseUrl + "/api/v1/registry/community/presence/" + playerId;
        HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(3))
                .DELETE());
        try {
            httpClient.send(req, HttpResponse.BodyHandlers.discarding());
        } catch (IOException | InterruptedException e) {
            restoreInterrupt(e);
        }
    }

    private BackendCallResult postToBackend(String url, Object body) {
        try {
            String json = objectMapper.writeValueAsString(body);
            HttpRequest req = buildRequest(HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json)));
            HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            if (status >= 200 && status < 300) {
                return BackendCallResult.ok();
            }
            ErrorResponse err = tryReadError(response.body());
            String code = err != null ? err.code() : "HTTP_" + status;
            String message = err != null ? err.message() : nonBlankOrFallback(response.body(), "Backend returned HTTP " + status);
            if (status == 409) {
                return BackendCallResult.staleRoute(code, message);
            }
            if (status == 404) {
                return BackendCallResult.notFound(code, message);
            }
            if (status == 400) {
                return BackendCallResult.clientError(code, message);
            }
            return BackendCallResult.unavailable(code, message);
        } catch (IOException | InterruptedException e) {
            restoreInterrupt(e);
            String msg = nonBlankOrFallback(e.getMessage(), "Backend unreachable");
            return BackendCallResult.staleRoute("BACKEND_UNREACHABLE", msg);
        }
    }

    private ErrorResponse tryReadError(String body) {
        return http.tryReadError(body);
    }

    private HttpResponse<String> sendJson(String method, String url, Object body, boolean require2xx) {
        return http.sendJson(method, url, body, require2xx);
    }

    private HttpRequest buildRequest(HttpRequest.Builder builder) {
        return http.buildRequest(builder);
    }

    private <T> T readJson(String body, Class<T> type) {
        return http.readJson(body, type);
    }

    private static void ensure2xx(HttpResponse<String> response, String operation) {
        ClusterHttpSupport.ensure2xx(response, operation);
    }

    private static void restoreInterrupt(Exception e) {
        ClusterHttpSupport.restoreInterrupt(e);
    }

    private static String nonBlankOrFallback(String value, String fallback) {
        return ClusterHttpSupport.nonBlankOrFallback(value, fallback);
    }

    private static String trimTrailingSlash(String url) {
        return ClusterHttpSupport.trimTrailingSlash(url);
    }

    private static String encode(String value) {
        return ClusterHttpSupport.encode(value);
    }
}
