package net.vekn.vtes.backend;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import tools.jackson.databind.ObjectMapper;

import io.opentelemetry.api.trace.Span;
import io.quarkus.test.Mock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.messages.GameStateMessage;
import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.CreateGameRequest;
import net.vekn.vtes.protocol.CreateGameResponse;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.InboundMessageEnvelope;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.PlayerRoute;
import net.vekn.vtes.protocol.SubscribeGameRequest;
import net.vekn.vtes.protocol.TraceHeaders;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;

@QuarkusTest
class BackendResourceTest {

    @Mock
    @ApplicationScoped
    public static class StubBackendClusterClient implements BackendClusterClient {

        private final Map<UUID, PlayerRoute> players = new ConcurrentHashMap<>();
        private final List<OutboundMessageEnvelope> delivered = new CopyOnWriteArrayList<>();
        private final List<String> capturedCorrelations = new CopyOnWriteArrayList<>();
        private final List<Boolean> capturedValidSpans = new CopyOnWriteArrayList<>();
        private final AtomicLong nextLeaseEpoch = new AtomicLong(1L);
        private final AtomicBoolean failClaim = new AtomicBoolean(false);

        public void reset() {
            players.clear();
            delivered.clear();
            capturedCorrelations.clear();
            capturedValidSpans.clear();
            nextLeaseEpoch.set(1L);
            failClaim.set(false);
        }

        public void registerPlayer(UUID externalId, String frontendId, String baseUrl, long epoch) {
            players.put(externalId, new PlayerRoute(
                    externalId, frontendId, baseUrl, epoch, 2_000_000_000_000L, "key-" + epoch));
        }

        public void setFailClaim(boolean fail) {
            failClaim.set(fail);
        }

        public List<OutboundMessageEnvelope> delivered() {
            return delivered;
        }

        public List<String> capturedCorrelations() {
            return capturedCorrelations;
        }

        public List<Boolean> capturedValidSpans() {
            return capturedValidSpans;
        }

        @Override
        public void registerBackend(BackendInstanceRegistration registration) {
        }

        @Override
        public void unregisterBackend(String instanceId) {
        }

        @Override
        public Optional<GameRoute> claimGame(UUID gameId, String preferredBackendId, long leaseTtlMs) {
            if (failClaim.get()) {
                return Optional.empty();
            }
            return Optional.of(new GameRoute(
                    gameId,
                    preferredBackendId != null ? preferredBackendId : "backend-1",
                    "http://localhost:8082",
                    nextLeaseEpoch.getAndIncrement(),
                    2_000_000_000_000L));
        }

        @Override
        public Optional<GameRoute> renewLease(UUID gameId, LeaseRenewalRequest request) {
            return Optional.empty();
        }

        @Override
        public void releaseGame(UUID gameId, String backendInstanceId, long leaseEpoch) {
        }

        @Override
        public Optional<PlayerRoute> findPlayer(UUID playerExternalId) {
            return Optional.ofNullable(players.get(playerExternalId));
        }

        @Override
        public boolean deliverToFrontend(String frontendBaseUrl, String deliveryKey, OutboundMessageEnvelope envelope) {
            capturedCorrelations.add(MDC.get(TraceHeaders.MDC_CORRELATION_ID));
            capturedValidSpans.add(Span.current().getSpanContext().isValid());
            delivered.add(envelope);
            return true;
        }
    }

    @Inject
    GameManager gameManager;

    @Inject
    GameStore gameStore;

    @Inject
    StubBackendClusterClient clusterClient;

    @Inject
    ObjectMapper objectMapper;

    @BeforeEach
    void resetState() {
        gameManager.clear();
        gameStore.clear();
        clusterClient.reset();
    }

    @Test
    void shouldExposeHealthCreateSubscribeExecuteAndMapErrors() throws Exception {
        given()
                .when().get("/api/v1/backend/health")
                .then()
                .statusCode(200)
                .body("status", is("UP"))
                .body("instanceId", is("backend-1"))
                .body("activeGames", is(0));

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID spectatorExt = UUID.randomUUID();
        clusterClient.registerPlayer(aliceExt, "fe-1", "http://fe-1:8080", 1L);
        clusterClient.registerPlayer(spectatorExt, "fe-1", "http://fe-1:8080", 1L);

        CreateGameRequest createRequest = new CreateGameRequest(
                null,
                List.of(
                        new CreateGameRequest.PlayerSeat(
                                aliceExt,
                                "Alice",
                                List.of("201557"),
                                Collections.nCopies(9, "100845")),
                        new CreateGameRequest.PlayerSeat(
                                bobExt,
                                "Bob",
                                List.of("201529"),
                                List.of("100845"))));

        CreateGameResponse created = given()
                .contentType(ContentType.JSON)
                .body(createRequest)
                .when().post("/api/v1/backend/games")
                .then()
                .statusCode(201)
                .extract().as(CreateGameResponse.class);
        UUID gameId = created.gameId();
        assertThat(created.backendInstanceId()).isEqualTo("backend-1");
        assertThat(created.leaseEpoch()).isEqualTo(1L);

        given()
                .when().get("/api/v1/backend/health")
                .then()
                .statusCode(200)
                .body("activeGames", is(1));

        // Subscribe Alice and a spectator
        given()
                .contentType(ContentType.JSON)
                .body(new SubscribeGameRequest(aliceExt, gameId, 1L, false))
                .when().post("/api/v1/backend/games/{gameId}/subscribe", gameId)
                .then()
                .statusCode(204);
        given()
                .contentType(ContentType.JSON)
                .body(new SubscribeGameRequest(spectatorExt, gameId, 1L, true))
                .when().post("/api/v1/backend/games/{gameId}/subscribe", gameId)
                .then()
                .statusCode(204);

        assertThat(clusterClient.delivered()).hasSize(2);
        GameStateMessage aliceAll = (GameStateMessage) objectMapper.readValue(
                clusterClient.delivered().getFirst().payloadJson(), GameMessage.class);
        assertThat(aliceAll.state().mode()).isEqualTo(ClientSerializationMode.ALL);
        UUID aliceEntityId = aliceAll.playerId();

        // Unsubscribe spectator
        given()
                .contentType(ContentType.JSON)
                .queryParam("playerExternalId", spectatorExt)
                .when().post("/api/v1/backend/games/{gameId}/unsubscribe", gameId)
                .then()
                .statusCode(204);

        clusterClient.delivered().clear();
        clusterClient.capturedCorrelations().clear();
        clusterClient.capturedValidSpans().clear();

        // Execute draw card action via REST endpoint -> DIRTY update to Alice with X-Correlation-Id
        String drawCardJson = objectMapper.writeValueAsString(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(aliceEntityId)
                .actionId(StandardGameActions.END_PHASE)
                .build());
        given()
                .contentType(ContentType.JSON)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-be-777")
                .body(new InboundMessageEnvelope(aliceExt, gameId, 1L, drawCardJson))
                .when().post("/api/v1/backend/games/{gameId}/messages", gameId)
                .then()
                .statusCode(204)
                .header(TraceHeaders.X_CORRELATION_ID, "corr-be-777");

        assertThat(clusterClient.delivered()).hasSize(1);
        assertThat(clusterClient.capturedCorrelations()).containsExactly("corr-be-777");
        assertThat(clusterClient.capturedValidSpans()).containsExactly(true);
        GameStateMessage delta = (GameStateMessage) objectMapper.readValue(
                clusterClient.delivered().getFirst().payloadJson(), GameMessage.class);
        assertThat(delta.state().mode()).isEqualTo(ClientSerializationMode.DIRTY);
        assertThat(delta.sequence()).isEqualTo(1L);

        given()
                .when().get("/q/metrics")
                .then()
                .statusCode(200)
                .body(containsString("vtes_backend_games_active"))
                .body(containsString("vtes_backend_messages_total"))
                .body(containsString("vtes_backend_message_duration_seconds"));

        // Missing game -> 404 GAME_NOT_FOUND
        UUID missingGameId = UUID.randomUUID();
        String missingGameMsgJson = objectMapper.writeValueAsString(ChooseGameAction.builder()
                .gameId(missingGameId)
                .playerId(aliceEntityId)
                .actionId(StandardGameActions.END_PHASE)
                .build());
        given()
                .contentType(ContentType.JSON)
                .body(new SubscribeGameRequest(aliceExt, missingGameId, 1L, false))
                .when().post("/api/v1/backend/games/{gameId}/subscribe", missingGameId)
                .then()
                .statusCode(404)
                .body("code", is("GAME_NOT_FOUND"));
        given()
                .contentType(ContentType.JSON)
                .body(new InboundMessageEnvelope(aliceExt, missingGameId, 1L, missingGameMsgJson))
                .when().post("/api/v1/backend/games/{gameId}/messages", missingGameId)
                .then()
                .statusCode(404)
                .body("code", is("GAME_NOT_FOUND"));

        // Mismatched path gameId / invalid payload -> 400
        given()
                .contentType(ContentType.JSON)
                .body(new SubscribeGameRequest(aliceExt, missingGameId, 1L, false))
                .when().post("/api/v1/backend/games/{gameId}/subscribe", gameId)
                .then()
                .statusCode(400)
                .body("code", is("INVALID_SUBSCRIPTION"));
        given()
                .contentType(ContentType.JSON)
                .body(new InboundMessageEnvelope(aliceExt, gameId, 1L, "{not-valid-json"))
                .when().post("/api/v1/backend/games/{gameId}/messages", gameId)
                .then()
                .statusCode(400)
                .body("code", is("INVALID_MESSAGE"));

        // Fenced snapshot in GameStore -> 409 STALE_LEASE
        GameStore.StoredGameSnapshot stored = gameStore.load(gameId).orElseThrow();
        gameStore.save(gameId, 2L, stored.version(), stored.stateJson());
        given()
                .contentType(ContentType.JSON)
                .body(new InboundMessageEnvelope(aliceExt, gameId, 1L, drawCardJson))
                .when().post("/api/v1/backend/games/{gameId}/messages", gameId)
                .then()
                .statusCode(409)
                .body("code", is("STALE_LEASE"));

        // No healthy backend on claim -> 503 NO_HEALTHY_BACKEND
        clusterClient.setFailClaim(true);
        given()
                .contentType(ContentType.JSON)
                .body(createRequest)
                .when().post("/api/v1/backend/games")
                .then()
                .statusCode(503)
                .body("code", is("NO_HEALTHY_BACKEND"));
    }
}
