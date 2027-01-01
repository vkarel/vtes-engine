package net.vekn.vtes.backend;

import com.fasterxml.jackson.databind.ObjectMapper;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.messages.GameStateMessage;
import net.vekn.vtes.protocol.*;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameManagerTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final class StubClusterClient implements BackendClusterClient {
        private final Map<UUID, PlayerRoute> players = new ConcurrentHashMap<>();
        private final List<OutboundMessageEnvelope> delivered = new CopyOnWriteArrayList<>();
        private final List<String> deliveredKeys = new CopyOnWriteArrayList<>();
        private final AtomicLong nextLeaseEpoch = new AtomicLong(1L);
        private final Map<UUID, String> failingFrontendOnce = new ConcurrentHashMap<>();

        private void registerPlayerRoute(UUID externalId, String frontendId, String baseUrl, long epoch) {
            registerPlayerRoute(externalId, frontendId, baseUrl, epoch, "key-" + epoch);
        }

        private void registerPlayerRoute(
                UUID externalId, String frontendId, String baseUrl, long epoch, String deliveryKey) {
            players.put(externalId, new PlayerRoute(
                    externalId, frontendId, baseUrl, epoch, 2_000_000_000_000L, deliveryKey));
        }

        @Override
        public void registerBackend(BackendInstanceRegistration registration) {
        }

        @Override
        public void unregisterBackend(String instanceId) {
        }

        @Override
        public Optional<GameRoute> claimGame(UUID gameId, String preferredBackendId, long leaseTtlMs) {
            return Optional.of(new GameRoute(
                    gameId,
                    preferredBackendId != null ? preferredBackendId : "backend-1",
                    "http://backend-1:8082",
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
            if (failingFrontendOnce.remove(envelope.recipientExternalId(), frontendBaseUrl)) {
                return false;
            }
            PlayerRoute current = players.get(envelope.recipientExternalId());
            if (current != null && !current.deliveryKey().equals(deliveryKey)) {
                return false;
            }
            delivered.add(envelope);
            deliveredKeys.add(deliveryKey);
            return true;
        }
    }

    @Test
    void shouldCreateSubscribeExecuteReconstituteFenceAndRetryStaleFrontendRoutes() throws Exception {
        InMemoryGameStore store = new InMemoryGameStore();
        StubClusterClient cluster = new StubClusterClient();
        GameManager manager = new GameManager(
                store,
                cluster,
                "backend-1",
                "http://backend-1:8082",
                30_000L,
                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlieExt = UUID.randomUUID();

        cluster.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 1L);
        cluster.registerPlayerRoute(charlieExt, "fe-1", "http://fe-1:8080", 1L);
        // bobExt intentionally unregistered (offline)

        CreateGameResponse created = manager.createGame(new CreateGameRequest(
                null,
                List.of(
                        new CreateGameRequest.PlayerSeat(
                                aliceExt,
                                "Alice",
                                List.of("201557"),
                                java.util.Collections.nCopies(9, "100845")),
                        new CreateGameRequest.PlayerSeat(bobExt, "Bob", List.of("201529"), List.of("100845")))));
        UUID gameId = created.gameId();
        assertThat(created.leaseEpoch()).isEqualTo(1L);
        assertThat(manager.activeGameCount()).isEqualTo(1);
        assertThat(store.load(gameId)).isPresent();

        // Subscribe Alice (player) and Charlie (spectator) -> initial ALL snapshots
        manager.subscribe(new SubscribeGameRequest(aliceExt, gameId, 1L, false));
        manager.subscribe(new SubscribeGameRequest(charlieExt, gameId, 1L, true));
        assertThat(cluster.delivered).hasSize(2);

        GameStateMessage aliceAll = (GameStateMessage) MAPPER.readValue(
                cluster.delivered.get(0).payloadJson(), GameMessage.class);
        GameStateMessage spectatorAll = (GameStateMessage) MAPPER.readValue(
                cluster.delivered.get(1).payloadJson(), GameMessage.class);
        assertThat(aliceAll.state().mode()).isEqualTo(ClientSerializationMode.ALL);
        assertThat(aliceAll.isSpectator()).isFalse();
        assertThat(spectatorAll.state().mode()).isEqualTo(ClientSerializationMode.ALL);
        assertThat(spectatorAll.isSpectator()).isTrue();
        assertThat(spectatorAll.state().prompts()).isNull();

        UUID alicePlayerEntityId = aliceAll.playerId();
        cluster.delivered.clear();

        // Simulate Alice reconnecting to fe-2 while fe-1 is still cached on
        // GameManager;
        // fe-1 fails delivery once -> manager evicts cache, queries registry, and
        // delivers to fe-2
        cluster.failingFrontendOnce.put(aliceExt, "http://fe-1:8080");
        cluster.registerPlayerRoute(aliceExt, "fe-2", "http://fe-2:8080", 2L);

        String drawCardJson = MAPPER.writeValueAsString(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alicePlayerEntityId)
                .actionId(StandardGameActions.END_PHASE)
                .build());
        manager.handleInboundMessage(new InboundMessageEnvelope(aliceExt, gameId, 1L, drawCardJson));

        assertThat(store.load(gameId).orElseThrow().version()).isEqualTo(2L);
        assertThat(cluster.delivered).hasSize(2);
        GameStateMessage aliceDelta = (GameStateMessage) MAPPER.readValue(
                cluster.delivered.get(0).payloadJson(), GameMessage.class);
        assertThat(aliceDelta.state().mode()).isEqualTo(ClientSerializationMode.DIRTY);
        assertThat(aliceDelta.sequence()).isEqualTo(1L);
        assertThat(aliceDelta.state().game().attributes()).containsEntry("phase", "MASTER");

        cluster.delivered.clear();

        // Simulate backend crash/eviction and reconstitution on new leaseEpoch = 2
        manager.evictLocalGame(gameId);
        assertThat(manager.activeGameCount()).isZero();

        manager.subscribe(new SubscribeGameRequest(aliceExt, gameId, 2L, false));
        assertThat(manager.activeGameCount()).isEqualTo(1);
        assertThat(cluster.delivered).hasSize(1);
        GameStateMessage reconstitutedAll = (GameStateMessage) MAPPER.readValue(
                cluster.delivered.getFirst().payloadJson(), GameMessage.class);
        assertThat(reconstitutedAll.sequence()).isEqualTo(1L);

        // Simulate split-brain fence: another backend saves with leaseEpoch = 3 in
        // GameStore
        GameStore.StoredGameSnapshot current = store.load(gameId).orElseThrow();
        store.save(gameId, 3L, current.version(), current.stateJson());

        assertThatThrownBy(() -> manager.handleInboundMessage(
                new InboundMessageEnvelope(aliceExt, gameId, 2L, drawCardJson)))
                .isInstanceOf(GameStore.StaleLeaseException.class);
        assertThat(manager.activeGameCount()).isZero();
        // Fenced write must not emit any new outbound messages after
        // StaleLeaseException
        assertThat(cluster.delivered).hasSize(1);
    }

    @Test
    void shouldAcceptWebClientCorrelationIdAndReportOffendingFieldOnInvalidPayload() {
        InMemoryGameStore store = new InMemoryGameStore();
        StubClusterClient cluster = new StubClusterClient();
        GameManager manager = new GameManager(
                store,
                cluster,
                "backend-1",
                "http://backend-1:8082",
                30_000L,
                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        cluster.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 1L);

        CreateGameResponse created = manager.createGame(new CreateGameRequest(
                null,
                List.of(
                        new CreateGameRequest.PlayerSeat(
                                aliceExt,
                                "Alice",
                                List.of("201557"),
                                java.util.Collections.nCopies(9, "100845")),
                        new CreateGameRequest.PlayerSeat(bobExt, "Bob", List.of("201529"), List.of("100845")))));
        UUID gameId = created.gameId();

        manager.subscribe(new SubscribeGameRequest(aliceExt, gameId, 1L, false));
        GameStateMessage aliceAll = assertStateMessage(cluster.delivered.getFirst().payloadJson());
        UUID alicePlayerEntityId = aliceAll.playerId();
        cluster.delivered.clear();

        String webClientPayload = String.format(
                "{\"type\":\"CHOOSE_GAME_ACTION\",\"gameId\":\"%s\",\"playerId\":\"%s\","
                        + "\"actionId\":\"%s\",\"subjectId\":null,\"providerId\":null,"
                        + "\"correlationId\":\"0123456789abcdef0123456789abcdef\"}",
                gameId,
                alicePlayerEntityId,
                StandardGameActions.END_PHASE);
        manager.handleInboundMessage(new InboundMessageEnvelope(aliceExt, gameId, 1L, webClientPayload));

        assertThat(cluster.delivered).hasSize(1);

        // Same-frontend reconnect with new epoch + deliveryKey causes cached key rejection,
        // route refresh from registry, and successful retry using the new deliveryKey.
        cluster.delivered.clear();
        cluster.deliveredKeys.clear();
        cluster.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 2L, "key-reconnected");
        manager.subscribe(new SubscribeGameRequest(aliceExt, gameId, 1L, false));
        assertThat(cluster.delivered).hasSize(1);
        assertThat(cluster.deliveredKeys).containsExactly("key-reconnected");

        String invalidPayload = String.format(
                "{\"type\":\"CHOOSE_GAME_ACTION\",\"gameId\":\"%s\",\"playerId\":\"%s\","
                        + "\"actionId\":\"%s\",\"bogusField\":123}",
                gameId,
                alicePlayerEntityId,
                StandardGameActions.END_PHASE);
        assertThatThrownBy(() -> manager.handleInboundMessage(
                new InboundMessageEnvelope(aliceExt, gameId, 1L, invalidPayload)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid InboundGameMessage payload")
                .hasMessageContaining("bogusField");
    }

    @Test
    void shouldCreateScenarioWithCustomPhaseActivePlayerTransfersAndCardAttributes() throws Exception {
        StubClusterClient cluster = new StubClusterClient();
        InMemoryGameStore store = new InMemoryGameStore();
        GameManager manager = new GameManager(
                store,
                cluster,
                "backend-1",
                "http://backend-1:8082",
                30_000L,
                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        cluster.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 1L);
        cluster.registerPlayerRoute(bobExt, "fe-1", "http://fe-1:8080", 2L);

        CreateScenarioRequest request = new CreateScenarioRequest(
                null,
                "MINION",
                1,
                3,
                Map.of(),
                List.of(
                        new CreateScenarioRequest.ScenarioPlayer(
                                aliceExt,
                                "Alice",
                                Map.of("pool", "22"),
                                List.of(
                                        new CreateScenarioRequest.ScenarioCard(
                                                "200016",
                                                "READY",
                                                Map.of("blood", "3", "locked", "true")),
                                        new CreateScenarioRequest.ScenarioCard(
                                                "100845",
                                                "HAND",
                                                Map.of()))),
                        new CreateScenarioRequest.ScenarioPlayer(
                                bobExt,
                                "Bob",
                                Map.of(),
                                List.of(
                                        new CreateScenarioRequest.ScenarioCard(
                                                "200001",
                                                "READY",
                                                Map.of())))));

        CreateGameResponse created = manager.createScenario(request);
        UUID gameId = created.gameId();
        assertThat(created.leaseEpoch()).isEqualTo(1L);

        manager.subscribe(new SubscribeGameRequest(bobExt, gameId, 1L, false));
        GameStateMessage snapshot = assertStateMessage(cluster.delivered.getFirst().payloadJson());
        assertThat(snapshot.state().game().attributes().get("phase")).isEqualTo("MINION");
        assertThat(snapshot.state().game().attributes().get("round")).isEqualTo("3");

        var alicePlayer = snapshot.state().players().stream()
                .filter(p -> "Alice".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();
        var bobPlayer = snapshot.state().players().stream()
                .filter(p -> "Bob".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();
        assertThat(snapshot.state().game().activePlayerId()).isEqualTo(bobPlayer.id());
        assertThat(alicePlayer.attributes().get("pool")).isEqualTo("22");
        assertThat(alicePlayer.attributes().get("transfers")).isEqualTo("4");
        assertThat(bobPlayer.attributes().get("pool")).isEqualTo("30");
        assertThat(bobPlayer.attributes().get("transfers")).isEqualTo("4");

        var aliceVamp = snapshot.state().entities().stream()
                .filter(e -> "200016".equals(e.cardId()))
                .findFirst()
                .orElseThrow();
        assertThat(aliceVamp.evaluatedAttributes().get("blood").value()).isEqualTo("3");
        assertThat(aliceVamp.evaluatedAttributes().get("locked").value()).isEqualTo("true");

        var bobVamp = snapshot.state().entities().stream()
                .filter(e -> "200001".equals(e.cardId()))
                .findFirst()
                .orElseThrow();
        assertThat(bobVamp.evaluatedAttributes().get("blood").value()).isEqualTo("4");

        // Normal gameplay works immediately: Bob (active player) ends MINION phase -> enters INFLUENCE
        cluster.delivered.clear();
        String endPhaseJson = MAPPER.writeValueAsString(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(bobPlayer.id())
                .actionId(StandardGameActions.END_PHASE)
                .build());
        manager.handleInboundMessage(new InboundMessageEnvelope(bobExt, gameId, 1L, endPhaseJson));
        GameStateMessage delta = assertStateMessage(cluster.delivered.getFirst().payloadJson());
        assertThat(delta.state().game().attributes().get("phase")).isEqualTo("INFLUENCE");
    }

    @Test
    void shouldAttachScenarioPermanentToHostAndRejectInvalidTarget() throws Exception {
        StubClusterClient cluster = new StubClusterClient();
        InMemoryGameStore store = new InMemoryGameStore();
        GameManager manager = new GameManager(
                store,
                cluster,
                "backend-1",
                "http://backend-1:8082",
                30_000L,
                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        cluster.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 1L);

        CreateScenarioRequest validRequest = new CreateScenarioRequest(
                null,
                "MINION",
                0,
                1,
                Map.of(),
                List.of(
                        new CreateScenarioRequest.ScenarioPlayer(
                                aliceExt,
                                "Alice",
                                Map.of(),
                                List.of(
                                        new CreateScenarioRequest.ScenarioCard(
                                                "200016",
                                                "READY",
                                                Map.of(),
                                                "vamp-1",
                                                null),
                                        new CreateScenarioRequest.ScenarioCard(
                                                "100001",
                                                "IN_PLAY",
                                                Map.of("effectLevel", "superior"),
                                                "equip-1",
                                                "vamp-1"))),
                        new CreateScenarioRequest.ScenarioPlayer(
                                bobExt,
                                "Bob",
                                Map.of(),
                                List.of())));

        CreateGameResponse created = manager.createScenario(validRequest);
        manager.subscribe(new SubscribeGameRequest(aliceExt, created.gameId(), 1L, false));
        GameStateMessage snapshot = assertStateMessage(cluster.delivered.getFirst().payloadJson());

        var vamp = snapshot.state().entities().stream()
                .filter(e -> "200016".equals(e.cardId()))
                .findFirst()
                .orElseThrow();
        var equip = snapshot.state().entities().stream()
                .filter(e -> "100001".equals(e.cardId()))
                .findFirst()
                .orElseThrow();
        assertThat(equip.evaluatedAttributes().get("attachedTo").value()).isEqualTo(vamp.id().toString());

        CreateScenarioRequest invalidRequest = new CreateScenarioRequest(
                null,
                "MINION",
                0,
                1,
                Map.of(),
                List.of(
                        new CreateScenarioRequest.ScenarioPlayer(
                                aliceExt,
                                "Alice",
                                Map.of(),
                                List.of(new CreateScenarioRequest.ScenarioCard(
                                        "100001",
                                        "IN_PLAY",
                                        Map.of(),
                                        "equip-1",
                                        "missing-host"))),
                        new CreateScenarioRequest.ScenarioPlayer(
                                bobExt,
                                "Bob",
                                Map.of(),
                                List.of())));

        assertThatThrownBy(() -> manager.createScenario(invalidRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown attachedToClientId");
    }

    @Test
    void shouldGrantInformationHighwayBonusTransfersInScenarioMode() throws Exception {
        StubClusterClient cluster = new StubClusterClient();
        InMemoryGameStore store = new InMemoryGameStore();
        GameManager manager = new GameManager(
                store,
                cluster,
                "backend-1",
                "http://backend-1:8082",
                30_000L,
                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        cluster.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 1L);
        cluster.registerPlayerRoute(bobExt, "fe-1", "http://fe-1:8080", 2L);

        // (a) Scenario starting in MINION with Information Highway (100984) in IN_PLAY:
        // ending MINION phase enters INFLUENCE with 6 transfers (4 base + 2 bonus).
        CreateScenarioRequest minionRequest = new CreateScenarioRequest(
                null,
                "MINION",
                0,
                1,
                Map.of(),
                List.of(
                        new CreateScenarioRequest.ScenarioPlayer(
                                aliceExt,
                                "Alice",
                                Map.of(),
                                List.of(new CreateScenarioRequest.ScenarioCard("100984", "IN_PLAY", Map.of()))),
                        new CreateScenarioRequest.ScenarioPlayer(
                                bobExt,
                                "Bob",
                                Map.of(),
                                List.of())));
        var minionCreated = manager.createScenario(minionRequest);
        UUID minionGameId = minionCreated.gameId();
        manager.subscribe(new SubscribeGameRequest(aliceExt, minionGameId, minionCreated.leaseEpoch(), false));
        GameStateMessage minionSnapshot = assertStateMessage(cluster.delivered.getFirst().payloadJson());
        var aliceMinion = minionSnapshot.state().players().stream()
                .filter(p -> "Alice".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();

        cluster.delivered.clear();
        manager.handleInboundMessage(new InboundMessageEnvelope(
                aliceExt,
                minionGameId,
                minionCreated.leaseEpoch(),
                MAPPER.writeValueAsString(ChooseGameAction.builder()
                        .gameId(minionGameId)
                        .playerId(aliceMinion.id())
                        .actionId(StandardGameActions.END_PHASE)
                        .build())));
        GameStateMessage influenceDelta = assertStateMessage(cluster.delivered.getFirst().payloadJson());
        assertThat(influenceDelta.state().game().attributes().get("phase")).isEqualTo("INFLUENCE");
        var aliceAfterTransition = influenceDelta.state().players().stream()
                .filter(p -> "Alice".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();
        assertThat(aliceAfterTransition.attributes().get("transfers")).isEqualTo("6");

        // (b) Scenario starting directly in INFLUENCE with Information Highway in IN_PLAY:
        // active player immediately has 6 transfers (4 + 2), opponent without it has 4.
        cluster.delivered.clear();
        CreateScenarioRequest influenceRequest = new CreateScenarioRequest(
                null,
                "INFLUENCE",
                0,
                1,
                Map.of(),
                List.of(
                        new CreateScenarioRequest.ScenarioPlayer(
                                aliceExt,
                                "Alice",
                                Map.of(),
                                List.of(new CreateScenarioRequest.ScenarioCard("100984", "IN_PLAY", Map.of()))),
                        new CreateScenarioRequest.ScenarioPlayer(
                                bobExt,
                                "Bob",
                                Map.of(),
                                List.of())));
        var influenceCreated = manager.createScenario(influenceRequest);
        UUID influenceGameId = influenceCreated.gameId();
        manager.subscribe(new SubscribeGameRequest(aliceExt, influenceGameId, influenceCreated.leaseEpoch(), false));
        GameStateMessage directSnapshot = assertStateMessage(cluster.delivered.getFirst().payloadJson());
        var aliceDirect = directSnapshot.state().players().stream()
                .filter(p -> "Alice".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();
        var bobDirect = directSnapshot.state().players().stream()
                .filter(p -> "Bob".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();
        assertThat(aliceDirect.attributes().get("transfers")).isEqualTo("6");
        assertThat(bobDirect.attributes().get("transfers")).isEqualTo("4");

        // (c) Explicit nextInfluenceTransfers="1" in gameAttributes is respected -> 1 + 2 = 3.
        cluster.delivered.clear();
        CreateScenarioRequest customNextRequest = new CreateScenarioRequest(
                null,
                "MINION",
                0,
                1,
                Map.of("nextInfluenceTransfers", "1"),
                List.of(
                        new CreateScenarioRequest.ScenarioPlayer(
                                aliceExt,
                                "Alice",
                                Map.of(),
                                List.of(new CreateScenarioRequest.ScenarioCard("100984", "IN_PLAY", Map.of()))),
                        new CreateScenarioRequest.ScenarioPlayer(
                                bobExt,
                                "Bob",
                                Map.of(),
                                List.of())));
        var customCreated = manager.createScenario(customNextRequest);
        UUID customGameId = customCreated.gameId();
        manager.subscribe(new SubscribeGameRequest(aliceExt, customGameId, customCreated.leaseEpoch(), false));
        GameStateMessage customSnapshot = assertStateMessage(cluster.delivered.getFirst().payloadJson());
        var aliceCustom = customSnapshot.state().players().stream()
                .filter(p -> "Alice".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();

        cluster.delivered.clear();
        manager.handleInboundMessage(new InboundMessageEnvelope(
                aliceExt,
                customGameId,
                customCreated.leaseEpoch(),
                MAPPER.writeValueAsString(ChooseGameAction.builder()
                        .gameId(customGameId)
                        .playerId(aliceCustom.id())
                        .actionId(StandardGameActions.END_PHASE)
                        .build())));
        GameStateMessage customDelta = assertStateMessage(cluster.delivered.getFirst().payloadJson());
        var aliceCustomAfter = customDelta.state().players().stream()
                .filter(p -> "Alice".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();
        assertThat(aliceCustomAfter.attributes().get("transfers")).isEqualTo("3");
    }

    @Test
    void shouldSetupScenarioPlayersFromPreconstructedDecks() {
        InMemoryGameStore store = new InMemoryGameStore();
        StubClusterClient cluster = new StubClusterClient();
        Clock clock = Clock.fixed(Instant.parse("2026-04-12T12:00:00Z"), ZoneOffset.UTC);
        GameManager manager = new GameManager(
                store, cluster, "backend-1", "http://backend-1:8082", 30_000L, clock);

        PreconstructedDeckCatalog catalog = new PreconstructedDeckCatalog();
        var allPrecons = catalog.listAll(manager.environment().cards());
        assertThat(allPrecons).hasSizeGreaterThanOrEqualTo(90);

        String preconId = "2P:BH";
        var preconDeck = catalog.findDeckById(preconId).orElseThrow();
        int expectedCrypt = preconDeck.cards().entrySet().stream()
                .filter(e -> manager.environment().cards().byId(e.getKey()).isCrypt())
                .mapToInt(Map.Entry::getValue)
                .sum();
        int expectedLibrary = preconDeck.cards().entrySet().stream()
                .filter(e -> !manager.environment().cards().byId(e.getKey()).isCrypt())
                .mapToInt(Map.Entry::getValue)
                .sum();
        String preconVampId = preconDeck.cards().keySet().stream()
                .filter(id -> manager.environment().cards().byId(id).isCrypt())
                .findFirst()
                .orElseThrow();
        String preconLibCardId = preconDeck.cards().keySet().stream()
                .filter(id -> !manager.environment().cards().byId(id).isCrypt())
                .findFirst()
                .orElseThrow();

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID carolExt = UUID.randomUUID();
        cluster.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 1L);
        cluster.registerPlayerRoute(bobExt, "fe-1", "http://fe-1:8080", 1L);
        cluster.registerPlayerRoute(carolExt, "fe-1", "http://fe-1:8080", 1L);

        // Alice: full precon with default dealStartingCards (7 HAND, 4 UNCONTROLLED)
        // Bob: precon + 1 overlapping vampire in READY and 1 overlapping library card in HAND (subtracted, no duplicates)
        // Carol: precon with dealStartingCards = false (all cards in LIBRARY and CRYPT)
        CreateScenarioRequest request = new CreateScenarioRequest(
                null,
                "MINION",
                0,
                1,
                Map.of(),
                List.of(
                        new CreateScenarioRequest.ScenarioPlayer(
                                aliceExt, "Alice", Map.of(), List.of(), preconId, null),
                        new CreateScenarioRequest.ScenarioPlayer(
                                bobExt,
                                "Bob",
                                Map.of(),
                                List.of(
                                        new CreateScenarioRequest.ScenarioCard(preconVampId, "READY", Map.of()),
                                        new CreateScenarioRequest.ScenarioCard(preconLibCardId, "HAND", Map.of())),
                                preconId,
                                true),
                        new CreateScenarioRequest.ScenarioPlayer(
                                carolExt, "Carol", Map.of(), List.of(), preconId, false)));

        CreateGameResponse created = manager.createScenario(request);
        UUID gameId = created.gameId();

        // Inspect persisted game state via each player's own subscription
        manager.subscribe(new SubscribeGameRequest(aliceExt, gameId, created.leaseEpoch(), false));
        GameStateMessage aliceSnap = assertStateMessage(cluster.delivered.getLast().payloadJson());
        var aliceSeat = aliceSnap.state().players().stream()
                .filter(p -> "Alice".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();
        var bobSeat = aliceSnap.state().players().stream()
                .filter(p -> "Bob".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();
        var carolSeat = aliceSnap.state().players().stream()
                .filter(p -> "Carol".equals(p.attributes().get("name")))
                .findFirst()
                .orElseThrow();

        long aliceUncontrolled = aliceSnap.state().entities().stream()
                .filter(e -> aliceSeat.id().equals(e.controllerId()) && e.region() == Region.UNCONTROLLED)
                .count();
        long bobReady = aliceSnap.state().entities().stream()
                .filter(e -> bobSeat.id().equals(e.controllerId()) && e.region() == Region.READY)
                .count();
        long bobUncontrolled = aliceSnap.state().entities().stream()
                .filter(e -> bobSeat.id().equals(e.controllerId()) && e.region() == Region.UNCONTROLLED)
                .count();
        long carolUncontrolled = aliceSnap.state().entities().stream()
                .filter(e -> carolSeat.id().equals(e.controllerId()) && e.region() == Region.UNCONTROLLED)
                .count();

        // Alice: 7 in hand, rest in library; 4 in uncontrolled, rest in crypt
        assertThat(aliceSeat.handCount()).isEqualTo(7);
        assertThat(aliceSeat.libraryCount()).isEqualTo(expectedLibrary - 7);
        assertThat(aliceUncontrolled).isEqualTo(4);
        assertThat(aliceSeat.cryptCount()).isEqualTo(expectedCrypt - 4);

        // Bob: 1 in READY (subtracted from crypt), 4 in UNCONTROLLED, remaining in CRYPT;
        // 7 total in HAND (1 explicit + 6 dealt), remaining in LIBRARY (total library still == expectedLibrary)
        assertThat(bobReady).isEqualTo(1);
        assertThat(bobUncontrolled).isEqualTo(4);
        assertThat(bobSeat.cryptCount()).isEqualTo(expectedCrypt - 5);
        assertThat(bobSeat.handCount()).isEqualTo(7);
        assertThat(bobSeat.libraryCount()).isEqualTo(expectedLibrary - 7);

        // Carol: dealStartingCards = false -> 0 in HAND/UNCONTROLLED, all in LIBRARY/CRYPT
        assertThat(carolSeat.handCount()).isZero();
        assertThat(carolUncontrolled).isZero();
        assertThat(carolSeat.libraryCount()).isEqualTo(expectedLibrary);
        assertThat(carolSeat.cryptCount()).isEqualTo(expectedCrypt);

        // Unknown preconstructedDeckId is rejected
        CreateScenarioRequest badRequest = new CreateScenarioRequest(
                null,
                "MINION",
                0,
                1,
                Map.of(),
                List.of(
                        new CreateScenarioRequest.ScenarioPlayer(
                                aliceExt, "Alice", Map.of(), List.of(), "NO_SUCH_PRECON", true),
                        new CreateScenarioRequest.ScenarioPlayer(bobExt, "Bob", Map.of(), List.of())));
        assertThatThrownBy(() -> manager.createScenario(badRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Unknown preconstructedDeckId");
    }

    @Test
    void shouldReconstituteGameOnPeerBackendAfterCrashPreservingSequenceAndFencingOldBackend() throws Exception {
        InMemoryGameStore sharedStore = new InMemoryGameStore();
        StubClusterClient cluster1 = new StubClusterClient();
        StubClusterClient cluster2 = new StubClusterClient();
        Clock fixedClock = Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC);

        GameManager backend1 = new GameManager(
                sharedStore, cluster1, "backend-1", "http://backend-1:8082", 30_000L, fixedClock);
        GameManager backend2 = new GameManager(
                sharedStore, cluster2, "backend-2", "http://backend-2:8083", 30_000L, fixedClock);

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        cluster1.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 1L);
        cluster1.registerPlayerRoute(bobExt, "fe-1", "http://fe-1:8080", 1L);
        cluster2.registerPlayerRoute(aliceExt, "fe-1", "http://fe-1:8080", 1L);
        cluster2.registerPlayerRoute(bobExt, "fe-1", "http://fe-1:8080", 1L);

        CreateGameResponse created = backend1.createGame(new CreateGameRequest(
                null,
                List.of(
                        new CreateGameRequest.PlayerSeat(
                                aliceExt, "Alice", List.of("201557"), java.util.Collections.nCopies(9, "100845")),
                        new CreateGameRequest.PlayerSeat(
                                bobExt, "Bob", List.of("201529"), java.util.Collections.nCopies(9, "100845")))));
        UUID gameId = created.gameId();

        // Alice connects on backend-1 and ends Unlock phase -> Master phase
        backend1.subscribe(new SubscribeGameRequest(aliceExt, gameId, 1L, false));
        GameStateMessage initialAll = assertStateMessage(cluster1.delivered.getFirst().payloadJson());
        UUID aliceEntityId = initialAll.playerId();
        cluster1.delivered.clear();

        String endPhaseJson = String.format(
                "{\"type\":\"CHOOSE_GAME_ACTION\",\"gameId\":\"%s\",\"playerId\":\"%s\","
                        + "\"actionId\":\"%s\",\"subjectId\":null,\"providerId\":null}",
                gameId, aliceEntityId, StandardGameActions.END_PHASE);
        backend1.handleInboundMessage(new InboundMessageEnvelope(aliceExt, gameId, 1L, endPhaseJson));
        long seqBeforeCrash = assertStateMessage(cluster1.delivered.getFirst().payloadJson()).sequence();
        assertThat(seqBeforeCrash).isGreaterThanOrEqualTo(1L);

        // Simulate backend-1 crash: registry fails over gameId to backend-2 with leaseEpoch=2.
        // Alice reconnects and subscribes on backend-2 -> reconstitutes from sharedStore cleanly.
        backend2.subscribe(new SubscribeGameRequest(aliceExt, gameId, 2L, false));
        GameStateMessage reconstitutedAll = assertStateMessage(cluster2.delivered.getFirst().payloadJson());
        assertThat(reconstitutedAll.state().mode()).isEqualTo(ClientSerializationMode.ALL);
        assertThat(reconstitutedAll.state().game().attributes().get("phase")).isEqualTo("MASTER");
        cluster2.delivered.clear();

        // Alice continues playing on backend-2 (ends Master phase -> Minion phase); sequence advances monotonically
        backend2.handleInboundMessage(new InboundMessageEnvelope(aliceExt, gameId, 2L, endPhaseJson));
        GameStateMessage afterFailoverMove = assertStateMessage(cluster2.delivered.getFirst().payloadJson());
        assertThat(afterFailoverMove.sequence()).isGreaterThan(seqBeforeCrash);
        assertThat(afterFailoverMove.state().game().attributes().get("phase")).isEqualTo("MINION");

        // Zombie backend-1 attempting a stale write under leaseEpoch=1 is fenced cleanly
        assertThatThrownBy(() -> backend1.handleInboundMessage(
                new InboundMessageEnvelope(aliceExt, gameId, 1L, endPhaseJson)))
                .isInstanceOf(GameStore.StaleLeaseException.class);
    }

    private static GameStateMessage assertStateMessage(String json) {
        try {
            return (GameStateMessage) MAPPER.readValue(json, GameMessage.class);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }
}
