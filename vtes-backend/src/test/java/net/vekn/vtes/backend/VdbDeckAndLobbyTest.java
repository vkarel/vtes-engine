package net.vekn.vtes.backend;

import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.decks.StandardDeckValidator;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.messages.GameStateMessage;
import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.CreateGameRequest;
import net.vekn.vtes.protocol.CreateGameResponse;
import net.vekn.vtes.protocol.GameLobby;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.PlayerRoute;
import net.vekn.vtes.protocol.SubscribeGameRequest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class VdbDeckAndLobbyTest {
        private static final ObjectMapper MAPPER = JsonMapper.builder().build();
        private static final Cards CARDS = StandardCards.create();

        private static final String VALID_G1_DECK_JSON = """
                        {
                          "name": "Camarilla G1 Test",
                          "author": "Test Author",
                          "cards": {
                            "200016": 3,
                            "200022": 3,
                            "200045": 3,
                            "200077": 3,
                            "100845": 60
                          }
                        }
                        """;

        private static final String VALID_PRECON_JSON = """
                        {
                          "name": "Ventrue V5 Precon",
                          "author": "VTES Team",
                          "cards": {
                            "201521": 3,
                            "201557": 3,
                            "201529": 3,
                            "201611": 3,
                            "102230": 60
                          }
                        }
                        """;

        private static final class StubClusterClient implements BackendClusterClient {
                private final Map<UUID, PlayerRoute> players = new ConcurrentHashMap<>();
                private final List<OutboundMessageEnvelope> delivered = new CopyOnWriteArrayList<>();
                private final AtomicLong nextLeaseEpoch = new AtomicLong(1L);

                private void registerPlayerRoute(UUID externalId) {
                        players.put(externalId, new PlayerRoute(
                                        externalId, "fe-1", "http://fe-1:8080", 1L, 2_000_000_000_000L, "key-1"));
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
                public boolean deliverToFrontend(String frontendBaseUrl, String deliveryKey,
                                OutboundMessageEnvelope envelope) {
                        delivered.add(envelope);
                        return true;
                }
        }

        @Test
        void shouldResolveStandardPreconQueryAndFragmentVdbLinksAndRejectInvalidInputs() {
                AtomicInteger fetchCount = new AtomicInteger();
                Map<URI, String> responses = Map.of(
                                URI.create("https://vdb.im/api/deck/11906"), VALID_G1_DECK_JSON,
                                URI.create("https://vdb.im/api/deck/V5:Ventrue"), VALID_PRECON_JSON,
                                URI.create("https://vdb.im/api/deck/abc123def"), VALID_G1_DECK_JSON,
                                URI.create("https://vdb.im/api/deck/shortcrypt"), """
                                                {"name":"Too Small","cards":{"200016":11,"100845":49}}
                                                """,
                                URI.create("https://vdb.im/api/deck/mixedgroups"), """
                                                {"name":"Mixed Groups","cards":{"200016":6,"201557":6,"100845":60}}
                                                """,
                                URI.create("https://vdb.im/api/deck/unknowncard"), """
                                                {"name":"Unknown","cards":{"200016":12,"9999999":10}}
                                                """);

                VdbDeckResolver resolver = new VdbDeckResolver(
                                MAPPER,
                                uri -> {
                                        fetchCount.incrementAndGet();
                                        String body = responses.get(uri);
                                        if (body == null) {
                                                throw new IllegalArgumentException("Unexpected URI: " + uri);
                                        }
                                        return body;
                                },
                                new SimpleMeterRegistry());
                StandardDeckValidator validator = new StandardDeckValidator();

                VdbDeckResolver.ResolvedDeck standard = resolver.resolveAndValidate(
                                "https://vdb.im/decks/11906", CARDS, validator);
                assertThat(standard.deckId()).isEqualTo("11906");
                assertThat(standard.name()).isEqualTo("Camarilla G1 Test");
                assertThat(standard.author()).isEqualTo("Test Author");
                assertThat(standard.cryptCount()).isEqualTo(12);
                assertThat(standard.libraryCount()).isEqualTo(60);

                VdbDeckResolver.ResolvedDeck precon = resolver.resolveAndValidate(
                                "https://vdb.im/decks/V5:Ventrue/", CARDS, validator);
                assertThat(precon.deckId()).isEqualTo("V5:Ventrue");
                assertThat(precon.cryptCount()).isEqualTo(12);
                assertThat(precon.libraryCount()).isEqualTo(60);

                VdbDeckResolver.ResolvedDeck query = resolver.resolveAndValidate(
                                "https://vdb.im/decks/deck?id=abc123def", CARDS, validator);
                assertThat(query.deckId()).isEqualTo("abc123def");

                int fetchesBeforeFragment = fetchCount.get();
                VdbDeckResolver.ResolvedDeck fragment = resolver.resolveAndValidate(
                                "https://vdb.im/decks/deck#name=Hash%20Deck&author=Alice&200016=3&200022=3&200045=3&200077=3&100845=60",
                                CARDS,
                                validator);
                assertThat(fetchCount.get()).isEqualTo(fetchesBeforeFragment);
                assertThat(fragment.deckId()).isEqualTo("url");
                assertThat(fragment.name()).isEqualTo("Hash Deck");
                assertThat(fragment.author()).isEqualTo("Alice");
                assertThat(fragment.cryptCount()).isEqualTo(12);
                assertThat(fragment.libraryCount()).isEqualTo(60);

                assertThatThrownBy(() -> resolver.resolveAndValidate(
                                "http://169.254.169.254/decks/11906", CARDS, validator))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("vdb.im");

                assertThatThrownBy(() -> resolver.resolveAndValidate(
                                "https://evil.example/decks/11906", CARDS, validator))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("vdb.im");

                assertThatThrownBy(() -> resolver.resolveAndValidate(
                                "https://vdb.im/cards/200016", CARDS, validator))
                                .isInstanceOf(IllegalArgumentException.class);

                assertThatThrownBy(() -> resolver.resolveAndValidate(
                                "https://vdb.im/decks/shortcrypt", CARDS, validator))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("12 crypt");

                assertThatThrownBy(() -> resolver.resolveAndValidate(
                                "https://vdb.im/decks/mixedgroups", CARDS, validator))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("incompatible");

                assertThatThrownBy(() -> resolver.resolveAndValidate(
                                "https://vdb.im/decks/unknowncard", CARDS, validator))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("9999999");
        }

        @Test
        void shouldCoordinateLobbyDeckSelectionStartMatchAndInitializeGameState() throws Exception {
                InMemoryGameStore store = new InMemoryGameStore();
                StubClusterClient cluster = new StubClusterClient();
                VdbDeckResolver resolver = new VdbDeckResolver(
                                MAPPER,
                                uri -> uri.getPath().endsWith("V5:Ventrue") ? VALID_PRECON_JSON : VALID_G1_DECK_JSON,
                                new SimpleMeterRegistry());
                GameManager gameManager = new GameManager(
                                store,
                                cluster,
                                resolver,
                                "backend-1",
                                "http://backend-1:8082",
                                30_000L,
                                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));
                GameLobbyManager lobbyManager = new GameLobbyManager(
                                gameManager, cluster, resolver, "backend-1", 30_000L);

                UUID aliceExt = UUID.randomUUID();
                UUID bobExt = UUID.randomUUID();
                cluster.registerPlayerRoute(aliceExt);
                cluster.registerPlayerRoute(bobExt);

                GameLobby.LobbyState created = lobbyManager.createLobby(
                                new GameLobby.CreateLobbyRequest(null, aliceExt, "Alice", null, null, null));
                UUID gameId = created.gameId();
                assertThat(created.status()).isEqualTo(GameLobby.LobbyStatus.OPEN);
                assertThat(created.gameMode()).isEqualTo(GameLobby.GameMode.NORMAL);
                assertThat(created.deckValidator()).isEqualTo(GameLobby.DeckValidatorType.STANDARD);
                assertThat(created.maxPlayers()).isEqualTo(5);
                assertThat(created.canStart()).isFalse();
                assertThat(lobbyManager.activeLobbyCount()).isEqualTo(1);
                assertThat(lobbyManager.listOpenLobbies()).containsExactly(created);

                GameLobby.LobbyState afterJoin = lobbyManager.joinLobby(
                                gameId,
                                new GameLobby.JoinLobbyRequest(bobExt, "Bob", "https://vdb.im/decks/V5:Ventrue"));
                assertThat(afterJoin.seats()).hasSize(2);
                assertThat(afterJoin.canStart()).isFalse();

                assertThatThrownBy(() -> lobbyManager.startLobby(gameId, new GameLobby.StartLobbyRequest(aliceExt)))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("Alice");

                GameLobby.LobbyState readyLobby = lobbyManager.selectDeck(
                                gameId, new GameLobby.SelectDeckRequest(aliceExt, "https://vdb.im/decks/11906"));
                assertThat(readyLobby.canStart()).isTrue();
                assertThat(readyLobby.seats().get(0).deckName()).isEqualTo("Camarilla G1 Test");
                assertThat(readyLobby.seats().get(0).cryptCount()).isEqualTo(12);
                assertThat(readyLobby.seats().get(0).libraryCount()).isEqualTo(60);

                assertThatThrownBy(() -> lobbyManager.startLobby(gameId, new GameLobby.StartLobbyRequest(bobExt)))
                                .isInstanceOf(GameLobbyManager.LobbyForbiddenException.class);

                GameLobby.LobbyState started = lobbyManager.startLobby(
                                gameId, new GameLobby.StartLobbyRequest(aliceExt));
                assertThat(started.status()).isEqualTo(GameLobby.LobbyStatus.STARTED);
                assertThat(lobbyManager.activeLobbyCount()).isZero();
                assertThat(gameManager.activeGameCount()).isEqualTo(1);
                assertThat(store.load(gameId)).isPresent();

                gameManager.subscribe(new SubscribeGameRequest(aliceExt, gameId, started.leaseEpoch(), false));
                gameManager.subscribe(new SubscribeGameRequest(bobExt, gameId, started.leaseEpoch(), false));
                assertThat(cluster.delivered).hasSize(2);

                GameStateMessage aliceSnapshot = (GameStateMessage) MAPPER.readValue(
                                cluster.delivered.get(0).payloadJson(), GameMessage.class);
                assertThat(aliceSnapshot.state().mode()).isEqualTo(ClientSerializationMode.ALL);
                assertThat(aliceSnapshot.state().players())
                                .allSatisfy(p -> {
                                        assertThat(p.attributes().get("pool")).isEqualTo("30");
                                        assertThat(p.handCount()).isEqualTo(7);
                                        assertThat(p.libraryCount()).isEqualTo(53);
                                        assertThat(p.cryptCount()).isEqualTo(8);
                                });
                long aliceUncontrolled = aliceSnapshot.state().entities().stream()
                                .filter(e -> "UNCONTROLLED".equals(e.region().name())
                                                && aliceSnapshot.playerId().toString()
                                                                .equals(String.valueOf(e.controllerId())))
                                .count();
                assertThat(aliceUncontrolled).isEqualTo(4L);

                CreateGameResponse directCreated = gameManager.createGame(new CreateGameRequest(
                                null,
                                List.of(
                                                new CreateGameRequest.PlayerSeat(
                                                                aliceExt, "Alice", "https://vdb.im/decks/11906", null,
                                                                null),
                                                new CreateGameRequest.PlayerSeat(
                                                                bobExt, "Bob", "https://vdb.im/decks/V5:Ventrue", null,
                                                                null))));
                assertThat(gameManager.activeGameCount()).isEqualTo(2);
                assertThat(store.load(directCreated.gameId())).isPresent();
        }

        @Test
        void shouldEnforceTeachingAndTwoPlayerValidatorsAndTwoPlayerTransfersInLobby() throws Exception {
                String teachingJson = """
                                {
                                  "name": "New Blood Teaching",
                                  "author": "VTES Team",
                                  "cards": {
                                    "200016": 4,
                                    "200022": 3,
                                    "100845": 40
                                  }
                                }
                                """;
                String twoPlayerJson = """
                                {
                                  "name": "2P Duel",
                                  "author": "VTES Team",
                                  "cards": {
                                    "201591": 4,
                                    "201596": 4,
                                    "101850": 40
                                  }
                                }
                                """;

                InMemoryGameStore store = new InMemoryGameStore();
                StubClusterClient cluster = new StubClusterClient();
                VdbDeckResolver resolver = new VdbDeckResolver(
                                MAPPER,
                                uri -> {
                                        if (uri.getPath().endsWith("teaching")) {
                                                return teachingJson;
                                        }
                                        if (uri.getPath().endsWith("twoplayer")) {
                                                return twoPlayerJson;
                                        }
                                        return VALID_G1_DECK_JSON;
                                },
                                new SimpleMeterRegistry());
                GameManager gameManager = new GameManager(
                                store,
                                cluster,
                                resolver,
                                "backend-1",
                                "http://backend-1:8082",
                                30_000L,
                                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));
                GameLobbyManager lobbyManager = new GameLobbyManager(
                                gameManager, cluster, resolver, "backend-1", 30_000L);

                UUID aliceExt = UUID.randomUUID();
                UUID bobExt = UUID.randomUUID();
                UUID carolExt = UUID.randomUUID();
                cluster.registerPlayerRoute(aliceExt);
                cluster.registerPlayerRoute(bobExt);

                // 1. Normal + Teaching allows 7-crypt / 40-library deck
                GameLobby.LobbyState teachingLobby = lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null,
                                aliceExt,
                                "Alice",
                                "https://vdb.im/decks/teaching",
                                GameLobby.GameMode.NORMAL,
                                GameLobby.DeckValidatorType.TEACHING));
                assertThat(teachingLobby.maxPlayers()).isEqualTo(5);
                assertThat(teachingLobby.seats().getFirst().ready()).isTrue();
                assertThat(teachingLobby.seats().getFirst().cryptCount()).isEqualTo(7);
                assertThat(teachingLobby.seats().getFirst().libraryCount()).isEqualTo(40);

                // 2. Two-Player rejects disallowed cards (including 7-crypt teaching deck and standard G1 deck),
                // accepts 8-crypt / 40-library allowed cards, caps at 2 seats
                assertThatThrownBy(() -> lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null,
                                aliceExt,
                                "Alice",
                                "https://vdb.im/decks/teaching",
                                GameLobby.GameMode.TWO_PLAYER,
                                null)))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("not allowed in this format");

                assertThatThrownBy(() -> lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null,
                                aliceExt,
                                "Alice",
                                "https://vdb.im/decks/11906",
                                GameLobby.GameMode.TWO_PLAYER,
                                null)))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("not allowed in this format");

                GameLobby.LobbyState twoPlayerLobby = lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null,
                                aliceExt,
                                "Alice",
                                "https://vdb.im/decks/twoplayer",
                                GameLobby.GameMode.TWO_PLAYER,
                                null));
                assertThat(twoPlayerLobby.maxPlayers()).isEqualTo(2);
                assertThat(twoPlayerLobby.deckValidator()).isEqualTo(GameLobby.DeckValidatorType.TWO_PLAYER);
                assertThat(lobbyManager.listOpenLobbies()).hasSize(2);

                lobbyManager.joinLobby(
                                twoPlayerLobby.gameId(),
                                new GameLobby.JoinLobbyRequest(bobExt, "Bob", "https://vdb.im/decks/twoplayer"));

                assertThatThrownBy(() -> lobbyManager.joinLobby(
                                twoPlayerLobby.gameId(),
                                new GameLobby.JoinLobbyRequest(carolExt, "Carol", null)))
                                .isInstanceOf(GameLobbyManager.LobbyConflictException.class)
                                .hasMessageContaining("full");

                GameLobby.LobbyState startedTwoPlayer = lobbyManager.startLobby(
                                twoPlayerLobby.gameId(),
                                new GameLobby.StartLobbyRequest(aliceExt));
                assertThat(startedTwoPlayer.status()).isEqualTo(GameLobby.LobbyStatus.STARTED);
                assertThat(lobbyManager.listOpenLobbies())
                                .extracting(GameLobby.LobbyState::gameId)
                                .containsExactly(teachingLobby.gameId());

                Game loadedTwoPlayer = new Game.Builder()
                                .environment(gameManager.environment())
                                .id(twoPlayerLobby.gameId())
                                .fromJson(store.load(twoPlayerLobby.gameId()).orElseThrow().stateJson())
                                .build();
                assertThat(loadedTwoPlayer.view().gameMode()).isEqualTo(net.vekn.vtes.enums.GameMode.TWO_PLAYER);
                assertThat(loadedTwoPlayer.view().nextInfluenceTransfers()).isEqualTo(3);
        }

        @Test
        void shouldListAndResolveBundledPreconstructedDecksByValidatorFormat() {
                PreconstructedDeckCatalog catalog = new PreconstructedDeckCatalog();
                assertThat(catalog.listForValidator(GameLobby.DeckValidatorType.STANDARD, CARDS)).hasSize(62);
                assertThat(catalog.listForValidator(GameLobby.DeckValidatorType.TEACHING, CARDS)).hasSize(99);
                List<GameLobby.PreconstructedDeckSummary> twoPlayerPrecons = catalog.listForValidator(
                                GameLobby.DeckValidatorType.TWO_PLAYER, CARDS);
                assertThat(twoPlayerPrecons).hasSize(14);
                assertThat(twoPlayerPrecons).allSatisfy(p -> assertThat(p.setCode()).isEqualTo("2P"));

                InMemoryGameStore store = new InMemoryGameStore();
                StubClusterClient cluster = new StubClusterClient();
                VdbDeckResolver failingFetcherResolver = new VdbDeckResolver(
                                MAPPER,
                                uri -> {
                                        throw new AssertionError("Bundled precon should resolve offline: " + uri);
                                },
                                new SimpleMeterRegistry());
                GameManager gameManager = new GameManager(
                                store,
                                cluster,
                                failingFetcherResolver,
                                "backend-1",
                                "http://backend-1:8082",
                                30_000L,
                                Clock.fixed(Instant.ofEpochMilli(1_700_000_000_000L), ZoneOffset.UTC));
                GameLobbyManager lobbyManager = new GameLobbyManager(
                                gameManager, cluster, failingFetcherResolver, "backend-1", 30_000L);

                assertThat(lobbyManager.listPreconstructedDecks(GameLobby.DeckValidatorType.TWO_PLAYER)).hasSize(14);

                UUID aliceExt = UUID.randomUUID();
                GameLobby.LobbyState twoPlayerLobby = lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null,
                                aliceExt,
                                "Alice",
                                "https://vdb.im/decks/2P:BH",
                                GameLobby.GameMode.TWO_PLAYER,
                                null));
                assertThat(twoPlayerLobby.seats().getFirst().ready()).isTrue();
                assertThat(twoPlayerLobby.seats().getFirst().deckName()).isEqualTo("Banu Haqim");

                assertThatThrownBy(() -> lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null,
                                aliceExt,
                                "Alice",
                                "https://vdb.im/decks/V5:PV",
                                GameLobby.GameMode.TWO_PLAYER,
                                null)))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("not allowed in this format");
        }

        @Test
        void shouldCapOpenLobbiesEvictExpiredIdleLobbiesAndGateScenarios() {
                InMemoryGameStore store = new InMemoryGameStore();
                StubClusterClient cluster = new StubClusterClient();
                VdbDeckResolver resolver = new VdbDeckResolver(MAPPER, uri -> "{}", new SimpleMeterRegistry());
                java.util.concurrent.atomic.AtomicLong nowMs = new java.util.concurrent.atomic.AtomicLong(
                                1_700_000_000_000L);
                Clock mutableClock = new Clock() {
                        @Override
                        public ZoneOffset getZone() {
                                return ZoneOffset.UTC;
                        }

                        @Override
                        public Clock withZone(java.time.ZoneId zone) {
                                return this;
                        }

                        @Override
                        public Instant instant() {
                                return Instant.ofEpochMilli(nowMs.get());
                        }
                };
                GameManager gameManager = new GameManager(
                                store,
                                cluster,
                                resolver,
                                "backend-1",
                                "http://backend-1:8082",
                                30_000L,
                                mutableClock);
                GameLobbyManager lobbyManager = new GameLobbyManager(
                                gameManager,
                                cluster,
                                resolver,
                                new PreconstructedDeckCatalog(),
                                new SimpleMeterRegistry(),
                                "backend-1",
                                30_000L,
                                2,
                                5_000L,
                                mutableClock);

                UUID alice = UUID.randomUUID();
                UUID bob = UUID.randomUUID();
                GameLobby.LobbyState first = lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null, alice, "Alice", null, GameLobby.GameMode.NORMAL,
                                GameLobby.DeckValidatorType.STANDARD));
                GameLobby.LobbyState second = lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null, bob, "Bob", null, GameLobby.GameMode.NORMAL,
                                GameLobby.DeckValidatorType.STANDARD));

                // Cap reached -> 3rd lobby rejected
                assertThatThrownBy(() -> lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null, alice, "Alice", null, GameLobby.GameMode.NORMAL,
                                GameLobby.DeckValidatorType.STANDARD)))
                                .isInstanceOf(GameLobbyManager.LobbyConflictException.class)
                                .hasMessageContaining("Maximum number of open lobbies");

                // Refresh second lobby at +3s, then advance past +5s -> first expires, second stays
                nowMs.addAndGet(3_000L);
                lobbyManager.joinLobby(second.gameId(), new GameLobby.JoinLobbyRequest(alice, "Alice", null));
                nowMs.addAndGet(3_000L); // total +6s: first idle 6s (>5s), second idle 3s (<=5s)

                assertThat(lobbyManager.listOpenLobbies())
                                .extracting(GameLobby.LobbyState::gameId)
                                .containsExactly(second.gameId());
                assertThat(first.gameId()).isNotEqualTo(second.gameId());

                // Capacity freed -> creating a 3rd lobby now succeeds
                GameLobby.LobbyState third = lobbyManager.createLobby(new GameLobby.CreateLobbyRequest(
                                null, alice, "Alice", null, GameLobby.GameMode.NORMAL,
                                GameLobby.DeckValidatorType.STANDARD));
                assertThat(lobbyManager.activeLobbyCount()).isEqualTo(2);
                assertThat(third.gameId()).isNotNull();

                // Scenarios disabled -> 403 Forbidden
                BackendResource disabledResource = new BackendResource(gameManager, lobbyManager, false);
                jakarta.ws.rs.core.Response scenarioResp = disabledResource.createScenario(null);
                assertThat(scenarioResp.getStatus()).isEqualTo(403);
        }
}
