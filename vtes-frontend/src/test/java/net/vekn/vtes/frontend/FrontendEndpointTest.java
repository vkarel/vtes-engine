package net.vekn.vtes.frontend;

import io.opentelemetry.api.trace.Span;
import io.quarkus.test.Mock;
import io.quarkus.test.common.http.TestHTTPResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

@QuarkusTest
class FrontendEndpointTest {

    public record CapturedCall(String correlationId, boolean validSpan, Object payload) {
    }

    @Mock
    @ApplicationScoped
    public static class StubFrontendClusterClient implements FrontendClusterClient {

        private static final ObjectMapper STUB_MAPPER = JsonMapper.builder().build();

        private final Map<UUID, PlayerRoute> players = new ConcurrentHashMap<>();
        private final Map<UUID, GameRoute> games = new ConcurrentHashMap<>();
        private final List<CapturedCall> subscribed = new CopyOnWriteArrayList<>();
        private final List<CapturedCall> messages = new CopyOnWriteArrayList<>();
        private final List<CapturedCall> lobbyCalls = new CopyOnWriteArrayList<>();
        private final AtomicBoolean failClaim = new AtomicBoolean(false);
        private volatile GameLobby.LobbyState stubLobbyState;

        public void reset() {
            players.clear();
            games.clear();
            subscribed.clear();
            messages.clear();
            lobbyCalls.clear();
            failClaim.set(false);
            stubLobbyState = null;
        }

        public void putGameRoute(GameRoute route) {
            games.put(route.gameId(), route);
        }

        public Optional<PlayerRoute> findPlayerRoute(UUID playerExternalId) {
            return Optional.ofNullable(players.get(playerExternalId));
        }

        public void setFailClaim(boolean fail) {
            failClaim.set(fail);
        }

        public void setStubLobbyState(GameLobby.LobbyState state) {
            this.stubLobbyState = state;
        }

        public List<CapturedCall> subscribed() {
            return subscribed;
        }

        public List<CapturedCall> messages() {
            return messages;
        }

        public List<CapturedCall> lobbyCalls() {
            return lobbyCalls;
        }

        @Override
        public void registerFrontend(FrontendInstanceRegistration registration) {
        }

        @Override
        public void unregisterFrontend(String instanceId) {
        }

        @Override
        public PlayerRegistrationResponse registerPlayer(PlayerRegistrationRequest request) {
            PlayerRoute previous = players.get(request.playerExternalId());
            PlayerRoute current = new PlayerRoute(
                    request.playerExternalId(),
                    request.frontendInstanceId(),
                    request.frontendBaseUrl(),
                    request.connectionEpoch(),
                    2_000_000_000_000L,
                    request.deliveryKey());
            players.put(request.playerExternalId(), current);
            return new PlayerRegistrationResponse(current, previous);
        }

        @Override
        public void unregisterPlayer(UUID playerExternalId, long connectionEpoch) {
            players.compute(playerExternalId, (id, existing) ->
                    (existing != null && existing.connectionEpoch() == connectionEpoch) ? null : existing);
        }

        @Override
        public Optional<GameRoute> findGame(UUID gameId) {
            return Optional.ofNullable(games.get(gameId));
        }

        @Override
        public Optional<GameRoute> claimGame(UUID gameId) {
            if (failClaim.get()) {
                return Optional.empty();
            }
            GameRoute route = games.computeIfAbsent(gameId, id -> new GameRoute(
                    id, "backend-1", "http://backend-1:8082", 1L, 2_000_000_000_000L));
            return Optional.of(route);
        }

        @Override
        public void supersedeRemoteSession(
                String frontendBaseUrl,
                UUID playerExternalId,
                long supersededByEpoch,
                String deliveryKey) {
        }

        @Override
        public BackendCallResult subscribeGame(String backendBaseUrl, SubscribeGameRequest request) {
            subscribed.add(new CapturedCall(
                    MDC.get(TraceHeaders.MDC_CORRELATION_ID),
                    Span.current().getSpanContext().isValid(),
                    request));
            return BackendCallResult.ok();
        }

        @Override
        public void unsubscribeGame(String backendBaseUrl, UUID gameId, UUID playerExternalId) {
        }

        @Override
        public BackendCallResult sendInboundMessage(String backendBaseUrl, InboundMessageEnvelope envelope) {
            messages.add(new CapturedCall(
                    MDC.get(TraceHeaders.MDC_CORRELATION_ID),
                    Span.current().getSpanContext().isValid(),
                    envelope));
            return BackendCallResult.ok();
        }

        @Override
        public List<BackendInstanceRegistration> listBackends() {
            if (stubLobbyState == null || stubLobbyState.status() != GameLobby.LobbyStatus.OPEN) {
                return List.of();
            }
            return List.of(new BackendInstanceRegistration(
                    stubLobbyState.backendInstanceId(),
                    stubLobbyState.backendBaseUrl(),
                    0,
                    30_000L));
        }

        @Override
        public List<GameLobby.LobbyState> listOpenLobbies(String backendBaseUrl) {
            if (stubLobbyState == null || stubLobbyState.status() != GameLobby.LobbyStatus.OPEN) {
                return List.of();
            }
            return List.of(stubLobbyState);
        }

        @Override
        public ProxyHttpResponse listPreconstructedDecks(
                String backendBaseUrl,
                GameLobby.DeckValidatorType validator) {
            return new ProxyHttpResponse(
                    200,
                    "[{\"id\":\"2P:BH\",\"setCode\":\"2P\",\"setName\":\"Two Players\","
                            + "\"name\":\"Banu Haqim\",\"vdbUrl\":\"https://vdb.im/decks/2P:BH\","
                            + "\"cryptCount\":12,\"libraryCount\":42}]");
        }

        @Override
        public ProxyHttpResponse createScenario(String backendBaseUrl, CreateScenarioRequest request) {
            return recordLobbyProxy(201, backendBaseUrl + "|scenario|" + request.gameId(), request);
        }

        @Override
        public ProxyHttpResponse createLobby(String backendBaseUrl, GameLobby.CreateLobbyRequest request) {
            return recordLobbyProxy(201, backendBaseUrl + "|create|" + request.gameId(), request);
        }

        @Override
        public ProxyHttpResponse getLobby(String backendBaseUrl, UUID gameId) {
            return recordLobbyProxy(200, backendBaseUrl + "|get|" + gameId, gameId);
        }

        @Override
        public ProxyHttpResponse joinLobby(String backendBaseUrl, UUID gameId, GameLobby.JoinLobbyRequest request) {
            return recordLobbyProxy(200, backendBaseUrl + "|join|" + gameId, request);
        }

        @Override
        public ProxyHttpResponse selectLobbyDeck(
                String backendBaseUrl, UUID gameId, GameLobby.SelectDeckRequest request) {
            return recordLobbyProxy(200, backendBaseUrl + "|deck|" + gameId, request);
        }

        @Override
        public ProxyHttpResponse startLobby(String backendBaseUrl, UUID gameId, GameLobby.StartLobbyRequest request) {
            return recordLobbyProxy(200, backendBaseUrl + "|start|" + gameId, request);
        }

        private ProxyHttpResponse recordLobbyProxy(int status, String summary, Object payload) {
            lobbyCalls.add(new CapturedCall(
                    MDC.get(TraceHeaders.MDC_CORRELATION_ID),
                    Span.current().getSpanContext().isValid(),
                    Map.of("summary", summary, "payload", payload)));
            try {
                String json = stubLobbyState != null ? STUB_MAPPER.writeValueAsString(stubLobbyState) : "{}";
                return new ProxyHttpResponse(status, json);
            } catch (JacksonException e) {
                throw new IllegalStateException(e);
            }
        }
    }

    @TestHTTPResource("/ws")
    URI wsBaseUri;

    @Inject
    FrontendSessionManager sessionManager;

    @Inject
    StubFrontendClusterClient clusterClient;

    @Inject
    ObjectMapper objectMapper;

    @BeforeEach
    void resetState() {
        sessionManager.clear();
        clusterClient.reset();
    }

    @Test
    void shouldServeHealthMetricsLiveWebSocketDeliveryAndCorrelationPropagation() throws Exception {
        given()
                .header(TraceHeaders.X_CORRELATION_ID, "corr-health-1")
                .when().get("/api/v1/frontend/health")
                .then()
                .statusCode(200)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-health-1")
                .body("status", is("UP"))
                .body("instanceId", is("frontend-1"))
                .body("activeSessions", is(0));

        given()
                .when().get("/q/metrics")
                .then()
                .statusCode(200)
                .body(containsString("vtes_frontend_sessions_active"));

        given()
                .when().get("/ws")
                .then()
                .statusCode(400)
                .body("code", is("INVALID_PLAYER_ID"));

        UUID aliceId = UUID.randomUUID();
        UUID gameId = UUID.randomUUID();
        clusterClient.putGameRoute(new GameRoute(
                gameId, "backend-1", "http://backend-1:8082", 1L, 2_000_000_000_000L));

        BlockingQueue<String> incoming = new LinkedBlockingQueue<>();
        CompletableFuture<Integer> closedCode = new CompletableFuture<>();

        URI wsUri = URI.create(wsBaseUri.toString().replaceFirst("^http", "ws") + "?playerId=" + aliceId);
        HttpClient client = HttpClient.newHttpClient();
        WebSocket ws = client.newWebSocketBuilder()
                .buildAsync(wsUri, new WebSocket.Listener() {
                    private final StringBuilder buffer = new StringBuilder();

                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        buffer.append(data);
                        if (last) {
                            incoming.offer(buffer.toString());
                            buffer.setLength(0);
                        }
                        webSocket.request(1);
                        return null;
                    }

                    @Override
                    public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
                        closedCode.complete(statusCode);
                        return null;
                    }
                })
                .get(5, TimeUnit.SECONDS);

        // 1. Live PING -> PONG
        ws.sendText("{\"type\":\"PING\",\"timestamp\":4242}", true).get(5, TimeUnit.SECONDS);
        String pongRaw = incoming.poll(5, TimeUnit.SECONDS);
        assertThat(pongRaw).isNotNull();
        JsonNode pong = objectMapper.readTree(pongRaw);
        assertThat(pong.get("type").asString()).isEqualTo(WsFrameTypes.PONG);
        assertThat(pong.get("timestamp").asLong()).isEqualTo(4242L);

        // 2. SUBSCRIBE_GAME propagates correlationId and valid OTel span
        ws.sendText("{\"type\":\"SUBSCRIBE_GAME\",\"gameId\":\"" + gameId + "\",\"correlationId\":\"corr-ws-123\"}",
                true).get(5, TimeUnit.SECONDS);
        waitUntil(() -> !clusterClient.subscribed().isEmpty());
        CapturedCall subCall = clusterClient.subscribed().getFirst();
        assertThat(subCall.correlationId()).isEqualTo("corr-ws-123");
        assertThat(subCall.validSpan()).isTrue();
        assertThat(((SubscribeGameRequest) subCall.payload()).gameId()).isEqualTo(gameId);

        // 3. Gameplay frame forwards raw JSON with correlationId and valid OTel span
        String moveJson = "{\"type\":\"PASS_ACTION_IMPULSE\",\"gameId\":\"" + gameId
                + "\",\"correlationId\":\"corr-move-456\"}";
        ws.sendText(moveJson, true).get(5, TimeUnit.SECONDS);
        waitUntil(() -> !clusterClient.messages().isEmpty());
        CapturedCall msgCall = clusterClient.messages().getFirst();
        assertThat(msgCall.correlationId()).isEqualTo("corr-move-456");
        assertThat(msgCall.validSpan()).isTrue();
        assertThat(((InboundMessageEnvelope) msgCall.payload()).payloadJson()).isEqualTo(moveJson);

        // 4. Backend push via REST /deliver rejects missing/wrong X-Delivery-Key, and succeeds with valid key
        String deliveryKey = clusterClient.findPlayerRoute(aliceId).orElseThrow().deliveryKey();
        String statePayload = "{\"type\":\"GAME_STATE\",\"gameId\":\"" + gameId + "\",\"sequence\":1}";
        given()
                .contentType(ContentType.JSON)
                .body(new OutboundMessageEnvelope(aliceId, gameId, 1L, statePayload))
                .when().post("/api/v1/frontend/deliver")
                .then()
                .statusCode(401)
                .body("code", is("UNAUTHORIZED"));
        given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_DELIVERY_KEY, "wrong-key")
                .body(new OutboundMessageEnvelope(aliceId, gameId, 1L, statePayload))
                .when().post("/api/v1/frontend/deliver")
                .then()
                .statusCode(401)
                .body("code", is("UNAUTHORIZED"));
        assertThat(incoming.poll(100, TimeUnit.MILLISECONDS)).isNull();

        given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_DELIVERY_KEY, deliveryKey)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-push-999")
                .body(new OutboundMessageEnvelope(aliceId, gameId, 1L, statePayload))
                .when().post("/api/v1/frontend/deliver")
                .then()
                .statusCode(204)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-push-999");

        String deliveredFrame = incoming.poll(5, TimeUnit.SECONDS);
        assertThat(deliveredFrame).isEqualTo(statePayload);

        // 5. Deliver to offline player -> 401 when unauthenticated, 404 PLAYER_OFFLINE with a key
        given()
                .contentType(ContentType.JSON)
                .body(new OutboundMessageEnvelope(UUID.randomUUID(), gameId, 1L, statePayload))
                .when().post("/api/v1/frontend/deliver")
                .then()
                .statusCode(401)
                .body("code", is("UNAUTHORIZED"));
        given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_DELIVERY_KEY, deliveryKey)
                .body(new OutboundMessageEnvelope(UUID.randomUUID(), gameId, 1L, statePayload))
                .when().post("/api/v1/frontend/deliver")
                .then()
                .statusCode(404)
                .body("code", is("PLAYER_OFFLINE"));

        // 6. Supersede session rejects missing/wrong X-Delivery-Key, closes live WebSocket with valid key
        given()
                .queryParam("supersededByEpoch", Long.MAX_VALUE)
                .when().delete("/api/v1/frontend/sessions/{playerExternalId}", aliceId)
                .then()
                .statusCode(401)
                .body("code", is("UNAUTHORIZED"));
        given()
                .header(TraceHeaders.X_DELIVERY_KEY, "wrong-key")
                .queryParam("supersededByEpoch", Long.MAX_VALUE)
                .when().delete("/api/v1/frontend/sessions/{playerExternalId}", aliceId)
                .then()
                .statusCode(401)
                .body("code", is("UNAUTHORIZED"));
        assertThat(closedCode.isDone()).isFalse();

        given()
                .header(TraceHeaders.X_DELIVERY_KEY, deliveryKey)
                .queryParam("supersededByEpoch", Long.MAX_VALUE)
                .when().delete("/api/v1/frontend/sessions/{playerExternalId}", aliceId)
                .then()
                .statusCode(204);

        assertThat(closedCode.get(5, TimeUnit.SECONDS)).isEqualTo(FrontendSessionManager.WS_CLOSE_SUPERSEDED);
    }

    @Test
    void shouldProxyLobbyLifecycleEndpointsAndPropagateCorrelationId() {
        UUID gameId = UUID.randomUUID();
        UUID hostId = UUID.randomUUID();
        UUID guestId = UUID.randomUUID();

        clusterClient.setStubLobbyState(new GameLobby.LobbyState(
                gameId,
                "Friday Night VTES",
                GameLobby.LobbyStatus.OPEN,
                hostId,
                GameLobby.GameMode.NORMAL,
                GameLobby.DeckValidatorType.STANDARD,
                5,
                "backend-1",
                "http://backend-1:8082",
                1L,
                List.of(new GameLobby.SeatState(
                        hostId,
                        "Alice",
                        true,
                        "https://vdb.im/decks/11906",
                        "Flipmode",
                        "Milos",
                        12,
                        60,
                        true)),
                false));

        given()
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-list")
                .when().get("/api/v1/frontend/lobbies")
                .then()
                .statusCode(200)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-list")
                .body("size()", is(1))
                .body("[0].gameId", is(gameId.toString()))
                .body("[0].gameName", is("Friday Night VTES"))
                .body("[0].gameMode", is("NORMAL"))
                .body("[0].deckValidator", is("STANDARD"));

        given()
                .when().get("/api/v1/frontend/precons?validator=TWO_PLAYER")
                .then()
                .statusCode(200)
                .body("size()", is(1))
                .body("[0].id", is("2P:BH"))
                .body("[0].vdbUrl", is("https://vdb.im/decks/2P:BH"));

        given()
                .when().get("/api/v1/frontend/precons?validator=UNKNOWN")
                .then()
                .statusCode(400)
                .body("code", is("INVALID_VALIDATOR"));

        given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-create")
                .body(new GameLobby.CreateLobbyRequest(
                        gameId,
                        "Friday Night VTES",
                        hostId,
                        "Alice",
                        "https://vdb.im/decks/11906",
                        GameLobby.GameMode.NORMAL,
                        GameLobby.DeckValidatorType.STANDARD))
                .when().post("/api/v1/frontend/lobbies")
                .then()
                .statusCode(201)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-create")
                .body("gameId", is(gameId.toString()))
                .body("gameName", is("Friday Night VTES"))
                .body("status", is("OPEN"));

        given()
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-get")
                .when().get("/api/v1/frontend/lobbies/{gameId}", gameId)
                .then()
                .statusCode(200)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-get")
                .body("gameId", is(gameId.toString()));

        given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-join")
                .body(new GameLobby.JoinLobbyRequest(guestId, "Bob", null))
                .when().post("/api/v1/frontend/lobbies/{gameId}/join", gameId)
                .then()
                .statusCode(200)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-join");

        given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-deck")
                .body(new GameLobby.SelectDeckRequest(guestId, "https://vdb.im/decks/V5:Ventrue"))
                .when().put("/api/v1/frontend/lobbies/{gameId}/deck", gameId)
                .then()
                .statusCode(200)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-deck");

        given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-start")
                .body(new GameLobby.StartLobbyRequest(hostId))
                .when().post("/api/v1/frontend/lobbies/{gameId}/start", gameId)
                .then()
                .statusCode(200)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-lobby-start");

        assertThat(clusterClient.lobbyCalls())
                .extracting(CapturedCall::correlationId)
                .containsExactly(
                        "corr-lobby-create",
                        "corr-lobby-get",
                        "corr-lobby-join",
                        "corr-lobby-deck",
                        "corr-lobby-start");
        assertThat(clusterClient.lobbyCalls())
                .allSatisfy(call -> assertThat(call.validSpan()).isTrue());

        UUID missingGameId = UUID.randomUUID();
        given()
                .when().get("/api/v1/frontend/lobbies/{gameId}", missingGameId)
                .then()
                .statusCode(404)
                .body("code", is("LOBBY_NOT_FOUND"));

        clusterClient.setFailClaim(true);
        given()
                .contentType(ContentType.JSON)
                .body(new GameLobby.CreateLobbyRequest(null, hostId, "Alice", null, null, null))
                .when().post("/api/v1/frontend/lobbies")
                .then()
                .statusCode(503)
                .body("code", is("NO_HEALTHY_BACKEND"));
    }

    @Test
    void shouldRedactOtherPlayersExternalIdsAndBackendUrlFromLobbyResponses() throws Exception {
        UUID gameId = UUID.randomUUID();
        UUID hostId = UUID.randomUUID();
        UUID guestId = UUID.randomUUID();
        GameLobby.LobbyState rawLobby = new GameLobby.LobbyState(
                gameId,
                GameLobby.LobbyStatus.OPEN,
                hostId,
                GameLobby.GameMode.NORMAL,
                GameLobby.DeckValidatorType.STANDARD,
                5,
                "backend-1",
                "http://vtes-backend-1:8080",
                1L,
                List.of(
                        new GameLobby.SeatState(hostId, "Alice", true, null, null, null, 0, 0, false),
                        new GameLobby.SeatState(guestId, "Bob", false, null, null, null, 0, 0, false)),
                false);
        String rawJson = objectMapper.writeValueAsString(rawLobby);

        String anonRedacted = FrontendResource.redactLobbyJson(objectMapper, rawJson, null);
        assertThat(anonRedacted).doesNotContain(hostId.toString());
        assertThat(anonRedacted).doesNotContain(guestId.toString());
        assertThat(anonRedacted).doesNotContain("http://vtes-backend-1:8080");

        String hostRedacted = FrontendResource.redactLobbyJson(objectMapper, rawJson, hostId);
        assertThat(hostRedacted).contains(hostId.toString());
        assertThat(hostRedacted).doesNotContain(guestId.toString());
        assertThat(hostRedacted).doesNotContain("http://vtes-backend-1:8080");

        String guestRedacted = FrontendResource.redactLobbyJson(objectMapper, rawJson, guestId);
        assertThat(guestRedacted).doesNotContain(hostId.toString());
        assertThat(guestRedacted).contains(guestId.toString());
        assertThat(guestRedacted).doesNotContain("http://vtes-backend-1:8080");
    }

    @Test
    void shouldExposeAuthProvidersAndEnforceSessionIdentityWhenAuthenticated() {
        given()
                .when().get("/api/v1/frontend/auth/providers")
                .then()
                .statusCode(200)
                .body("passwordEnabled", is(true))
                .body("guestDevEnabled", is(true))
                .body("oauthProviders.size()", is(0));

        // Direct unit verification of strict (guestDevEnabled = false) enforcement
        UUID verifiedPlayerId = UUID.randomUUID();
        UUID spoofedId = UUID.randomUUID();
        PlayerAuth.PlayerProfile verifiedProfile = new PlayerAuth.PlayerProfile(
                verifiedPlayerId, "alice", "Alice", null, List.of());
        java.util.concurrent.atomic.AtomicReference<GameLobby.CreateLobbyRequest> captured =
                new java.util.concurrent.atomic.AtomicReference<>();
        FrontendClusterClient strictStub = new FrontendClusterClient() {
            @Override
            public Optional<PlayerAuth.PlayerProfile> lookupSession(String sessionToken) {
                return "valid-cookie".equals(sessionToken) ? Optional.of(verifiedProfile) : Optional.empty();
            }

            @Override
            public Optional<GameRoute> claimGame(UUID gameId) {
                return Optional.of(new GameRoute(gameId, "backend-1", "http://backend-1:8082", 1L, Long.MAX_VALUE));
            }

            @Override
            public ProxyHttpResponse createLobby(String backendBaseUrl, GameLobby.CreateLobbyRequest request) {
                captured.set(request);
                return new ProxyHttpResponse(201, "{}");
            }

            @Override public void registerFrontend(FrontendInstanceRegistration r) {}
            @Override public void unregisterFrontend(String id) {}
            @Override public PlayerRegistrationResponse registerPlayer(PlayerRegistrationRequest r) { throw new UnsupportedOperationException(); }
            @Override public void unregisterPlayer(UUID p, long e) {}
            @Override public Optional<GameRoute> findGame(UUID g) { return Optional.empty(); }
            @Override public void supersedeRemoteSession(String u, UUID p, long e, String k) {}
            @Override public BackendCallResult subscribeGame(String u, SubscribeGameRequest r) { return BackendCallResult.ok(); }
            @Override public void unsubscribeGame(String u, UUID g, UUID p) {}
            @Override public BackendCallResult sendInboundMessage(String u, InboundMessageEnvelope e) { return BackendCallResult.ok(); }
            @Override public List<BackendInstanceRegistration> listBackends() { return List.of(); }
            @Override public List<GameLobby.LobbyState> listOpenLobbies(String u) { return List.of(); }
            @Override public ProxyHttpResponse listPreconstructedDecks(String u, GameLobby.DeckValidatorType v) { return new ProxyHttpResponse(200, "[]"); }
            @Override public ProxyHttpResponse createScenario(String u, CreateScenarioRequest r) { return new ProxyHttpResponse(201, "{}"); }
            @Override public ProxyHttpResponse getLobby(String u, UUID g) { return new ProxyHttpResponse(200, "{}"); }
            @Override public ProxyHttpResponse joinLobby(String u, UUID g, GameLobby.JoinLobbyRequest r) { return new ProxyHttpResponse(200, "{}"); }
            @Override public ProxyHttpResponse selectLobbyDeck(String u, UUID g, GameLobby.SelectDeckRequest r) { return new ProxyHttpResponse(200, "{}"); }
            @Override public ProxyHttpResponse startLobby(String u, UUID g, GameLobby.StartLobbyRequest r) { return new ProxyHttpResponse(200, "{}"); }
        };
        FrontendAuthConfig strictConfig = new FrontendAuthConfig(
                true, false, false, "", "", false, "", "", "", true, 3600, "sec", java.time.Clock.systemUTC());
        FrontendResource strictResource = new FrontendResource(
                new FrontendSessionManager(
                        strictStub, objectMapper, "fe-1", "http://fe-1:8080", 60_000L, java.time.Clock.systemUTC()),
                strictStub,
                strictConfig,
                objectMapper,
                "dev",
                Optional.empty());

        GameLobby.CreateLobbyRequest spoofedReq = new GameLobby.CreateLobbyRequest(
                null, "My Game", spoofedId, "SpoofedName", null, null, null);
        // Unauthenticated rejected with 401
        assertThat(strictResource.createLobby(null, spoofedReq).getStatus()).isEqualTo(401);
        // Authenticated overrides spoofed hostId and hostName from verified session
        assertThat(strictResource.createLobby("valid-cookie", spoofedReq).getStatus()).isEqualTo(201);
        assertThat(captured.get().hostExternalId()).isEqualTo(verifiedPlayerId);
        assertThat(captured.get().hostName()).isEqualTo("Alice");
    }

    private static void waitUntil(java.util.function.BooleanSupplier condition) throws InterruptedException {
        long deadline = System.currentTimeMillis() + 5_000L;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() >= deadline) {
                throw new AssertionError("Timed out waiting for async frontend call");
            }
            Thread.sleep(20L);
        }
    }
}
