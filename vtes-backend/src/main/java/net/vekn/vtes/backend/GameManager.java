package net.vekn.vtes.backend;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import com.fasterxml.jackson.core.JsonProcessingException;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameMode;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.OutboundGameMessage;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.CreateGameRequest;
import net.vekn.vtes.protocol.CreateGameResponse;
import net.vekn.vtes.protocol.CreateScenarioRequest;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.InboundMessageEnvelope;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.PlayerRoute;
import net.vekn.vtes.protocol.SubscribeGameRequest;
import net.vekn.vtes.protocol.TraceHeaders;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Coordinates live {@link Game} execution inside {@code vtes-backend}, enforcing per-game
 * serialized command execution, {@link GameStore} snapshot persistence with lease fencing, lazy
 * reconstitution, {@code GameOutput} delivery routed through {@code vtes-registry}, and Micrometer
 * / SLF4J observability.
 */
@ApplicationScoped
public class GameManager {
    private static final Logger LOG = LoggerFactory.getLogger(GameManager.class);

    /**
     * Pre-validated player deck specification supplied by {@link GameLobbyManager}.
     *
     * @param playerExternalId external player UUID
     * @param name             player display name
     * @param deck             validated engine deck
     */
    record SeatedDeck(UUID playerExternalId, String name, Deck deck) {
    }

    private record PreparedSeat(
            UUID playerExternalId,
            String name,
            Deck resolvedDeck,
            List<String> rawCryptCardIds,
            List<String> rawLibraryCardIds) {
    }

    private static final class ManagedGame {
        private final Game game;
        private long leaseEpoch;
        private long version;
        private final Set<UUID> spectators = ConcurrentHashMap.newKeySet();

        private ManagedGame(Game game, long leaseEpoch, long version) {
            this.game = game;
            this.leaseEpoch = leaseEpoch;
            this.version = version;
        }
    }

    private record PendingOutbound(UUID recipientExternalId, OutboundGameMessage message) {
    }

    private final GameStore gameStore;
    private final BackendClusterClient clusterClient;
    private final VdbDeckResolver deckResolver;
    private final PreconstructedDeckCatalog preconCatalog;
    private final MeterRegistry meterRegistry;
    private volatile Environment environment;
    private volatile List<Map<String, Object>> cachedCardSummaries;
    private final Clock clock;
    private final Vertx vertx;
    private final String instanceId;
    private final String publicUrl;
    private final long leaseTtlMs;
    private final long heartbeatIntervalMs;
    private final boolean heartbeatEnabled;
    private final ConcurrentHashMap<UUID, ManagedGame> games = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, ReentrantLock> gameLocks = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, PlayerRoute> playerRouteCache = new ConcurrentHashMap<>();
    private final ThreadLocal<List<PendingOutbound>> outboundBuffer = new ThreadLocal<>();
    private final Counter gamesCreatedCounter;
    private final Counter messagesOkCounter;
    private final Counter messagesStaleLeaseCounter;
    private final Counter messagesErrorCounter;
    private final Counter reconstitutionsCounter;
    private final Counter leaseFencesCounter;
    private final Counter outboundDeliveredCounter;
    private final Counter outboundRetriedCounter;
    private final Counter outboundOfflineCounter;
    private final Timer messageDurationTimer;
    private Long heartbeatTimerId;

    /**
     * Constructs the CDI-managed game manager wired to Quarkus configuration, Micrometer metrics,
     * VDB deck resolution, and Vert.x timers.
     *
     * @param gameStore           snapshot store, must not be null
     * @param clusterClient       registry and frontend client, must not be null
     * @param deckResolver        resolver for {@code vdb.im} deck URLs, must not be null
     * @param preconCatalog       bundled official preconstructed deck catalog, must not be null
     * @param meterRegistry       Micrometer meter registry, must not be null
     * @param vertx               Vert.x instance for periodic heartbeats
     * @param instanceId          unique backend instance ID
     * @param publicUrl           reachable internal HTTP base URL for this backend
     * @param leaseTtlMs          game and instance lease TTL in milliseconds
     * @param heartbeatIntervalMs interval in milliseconds between backend heartbeats
     * @param heartbeatEnabled    whether startup registration and heartbeat timers are active
     */
    @Inject
    public GameManager(
            GameStore gameStore,
            BackendClusterClient clusterClient,
            VdbDeckResolver deckResolver,
            PreconstructedDeckCatalog preconCatalog,
            MeterRegistry meterRegistry,
            Vertx vertx,
            @ConfigProperty(name = "vtes.backend.instance-id", defaultValue = "backend-1") String instanceId,
            @ConfigProperty(name = "vtes.backend.public-url", defaultValue = "http://localhost:8082") String publicUrl,
            @ConfigProperty(name = "vtes.backend.lease-ttl-ms", defaultValue = "30000") long leaseTtlMs,
            @ConfigProperty(name = "vtes.backend.heartbeat-interval-ms", defaultValue = "10000")
            long heartbeatIntervalMs,
            @ConfigProperty(name = "vtes.backend.heartbeat-enabled", defaultValue = "true") boolean heartbeatEnabled) {
        this(
                gameStore,
                clusterClient,
                deckResolver,
                preconCatalog,
                meterRegistry,
                Clock.systemUTC(),
                vertx,
                instanceId,
                publicUrl,
                leaseTtlMs,
                heartbeatIntervalMs,
                heartbeatEnabled);
    }

    /**
     * Constructs a standalone {@link GameManager} for unit testing without starting Quarkus or Vert.x.
     *
     * @param gameStore     snapshot store, must not be null
     * @param clusterClient registry and frontend client, must not be null
     * @param instanceId    backend instance ID, must not be null
     * @param publicUrl     backend base URL, must not be null
     * @param leaseTtlMs    default lease TTL in milliseconds
     * @param clock         clock source used for player route cache expiration, must not be null
     */
    public GameManager(
            GameStore gameStore,
            BackendClusterClient clusterClient,
            String instanceId,
            String publicUrl,
            long leaseTtlMs,
            Clock clock) {
        this(
                gameStore,
                clusterClient,
                new VdbDeckResolver(),
                instanceId,
                publicUrl,
                leaseTtlMs,
                clock);
    }

    /**
     * Constructs a standalone {@link GameManager} with a custom {@link VdbDeckResolver} for unit
     * testing without external network access.
     *
     * @param gameStore     snapshot store, must not be null
     * @param clusterClient registry and frontend client, must not be null
     * @param deckResolver  VDB deck resolver, must not be null
     * @param instanceId    backend instance ID, must not be null
     * @param publicUrl     backend base URL, must not be null
     * @param leaseTtlMs    default lease TTL in milliseconds
     * @param clock         clock source used for player route cache expiration, must not be null
     */
    public GameManager(
            GameStore gameStore,
            BackendClusterClient clusterClient,
            VdbDeckResolver deckResolver,
            String instanceId,
            String publicUrl,
            long leaseTtlMs,
            Clock clock) {
        this(
                gameStore,
                clusterClient,
                deckResolver,
                new PreconstructedDeckCatalog(),
                new SimpleMeterRegistry(),
                clock,
                null,
                instanceId,
                publicUrl,
                leaseTtlMs,
                0L,
                false);
    }

    private GameManager(
            GameStore gameStore,
            BackendClusterClient clusterClient,
            VdbDeckResolver deckResolver,
            PreconstructedDeckCatalog preconCatalog,
            MeterRegistry meterRegistry,
            Clock clock,
            Vertx vertx,
            String instanceId,
            String publicUrl,
            long leaseTtlMs,
            long heartbeatIntervalMs,
            boolean heartbeatEnabled) {
        this.gameStore = Objects.requireNonNull(gameStore, "gameStore is null");
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
        this.deckResolver = Objects.requireNonNull(deckResolver, "deckResolver is null");
        this.preconCatalog = Objects.requireNonNull(preconCatalog, "preconCatalog is null");
        this.meterRegistry = Objects.requireNonNull(meterRegistry, "meterRegistry is null");
        this.clock = Objects.requireNonNull(clock, "clock is null");
        this.vertx = vertx;
        this.instanceId = Objects.requireNonNull(instanceId, "instanceId is null");
        this.publicUrl = Objects.requireNonNull(publicUrl, "publicUrl is null");
        this.leaseTtlMs = leaseTtlMs;
        this.heartbeatIntervalMs = heartbeatIntervalMs;
        this.heartbeatEnabled = heartbeatEnabled;

        Gauge.builder("vtes.backend.games.active", games, ConcurrentHashMap::size)
                .description("Number of live VTES games loaded in backend memory")
                .register(this.meterRegistry);
        this.gamesCreatedCounter = this.meterRegistry.counter("vtes.backend.games.created");
        this.messagesOkCounter = this.meterRegistry.counter("vtes.backend.messages", "outcome", "ok");
        this.messagesStaleLeaseCounter = this.meterRegistry.counter("vtes.backend.messages", "outcome", "stale_lease");
        this.messagesErrorCounter = this.meterRegistry.counter("vtes.backend.messages", "outcome", "error");
        this.reconstitutionsCounter = this.meterRegistry.counter("vtes.backend.reconstitutions");
        this.leaseFencesCounter = this.meterRegistry.counter("vtes.backend.lease.fences");
        this.outboundDeliveredCounter = this.meterRegistry.counter(
                "vtes.backend.outbound.deliveries", "outcome", "delivered");
        this.outboundRetriedCounter = this.meterRegistry.counter(
                "vtes.backend.outbound.deliveries", "outcome", "retried");
        this.outboundOfflineCounter = this.meterRegistry.counter(
                "vtes.backend.outbound.deliveries", "outcome", "offline");
        this.messageDurationTimer = this.meterRegistry.timer("vtes.backend.message.duration");
    }

    Environment environment() {
        Environment current = environment;
        if (current == null) {
            current = initEnvironment();
        }
        return current;
    }

    private synchronized Environment initEnvironment() {
        Environment current = environment;
        if (current == null) {
            Cards cards = StandardCards.create();
            current = Environment.builder()
                    .cards(cards)
                    .views(Views.instance())
                    .gameActionDefinitions(StandardGameActions.create(cards))
                    .output(this::dispatchOutbound)
                    .build();
            environment = current;
        }
        return current;
    }

    /**
     * Registers this backend instance in {@code vtes-registry} and starts periodic heartbeat and
     * active-lease renewal when {@code heartbeatEnabled} is {@code true}.
     *
     * @param event Quarkus startup event
     */
    void onStart(@Observes StartupEvent event) {
        if (!heartbeatEnabled) {
            return;
        }
        sendHeartbeatSafe();
        if (vertx != null && heartbeatIntervalMs > 0L) {
            heartbeatTimerId = vertx.setPeriodic(heartbeatIntervalMs, id -> sendHeartbeatSafe());
        }
    }

    /**
     * Cancels periodic heartbeats, releases held game leases, and deregisters this backend on
     * shutdown.
     *
     * @param event Quarkus shutdown event
     */
    void onStop(@Observes ShutdownEvent event) {
        if (vertx != null && heartbeatTimerId != null) {
            vertx.cancelTimer(heartbeatTimerId);
            heartbeatTimerId = null;
        }
        if (!heartbeatEnabled) {
            return;
        }
        for (UUID gameId : List.copyOf(games.keySet())) {
            ManagedGame managed = games.remove(gameId);
            if (managed != null) {
                try {
                    clusterClient.releaseGame(gameId, instanceId, managed.leaseEpoch);
                } catch (RuntimeException e) {
                    LOG.debug("Ignoring lease release failure on shutdown for game {}", gameId, e);
                }
            }
        }
        try {
            clusterClient.unregisterBackend(instanceId);
        } catch (RuntimeException e) {
            LOG.debug("Ignoring backend unregister failure on shutdown for {}", instanceId, e);
        }
    }

    /**
     * Initializes a new {@link Game}, claims a registry lease preferring this instance, persists the
     * initial snapshot to {@link GameStore}, and caches the live game in memory.
     *
     * @param request game creation specification including player seats and decks, must not be null
     * @return creation response containing assigned {@code gameId}, owning backend, and {@code leaseEpoch}
     * @throws IllegalArgumentException if a referenced card ID or VDB deck link is invalid
     * @throws VdbDeckResolver.VdbUnavailableException if fetching a VDB deck fails due to upstream error
     * @throws IllegalStateException    if no healthy backend lease could be claimed
     */
    public CreateGameResponse createGame(CreateGameRequest request) {
        Objects.requireNonNull(request, "request is null");
        Environment env = environment();
        List<PreparedSeat> preparedSeats = prepareSeats(request.players(), env);

        UUID gameId = request.gameId() != null ? request.gameId() : UUID.randomUUID();
        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            GameRoute route = clusterClient.claimGame(gameId, instanceId, leaseTtlMs)
                    .orElseThrow(() -> new IllegalStateException("Failed to claim registry lease for game " + gameId));

            Game game = buildNewGame(
                    gameId,
                    preparedSeats,
                    request.initialize(),
                    GameMode.NORMAL,
                    env.deckValidator());
            return persistAndCacheGame(
                    gameId,
                    route.leaseEpoch(),
                    route.backendInstanceId(),
                    route.backendBaseUrl(),
                    preparedSeats.size(),
                    game);
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
        }
    }

    /**
     * Creates and persists a custom scenario game with explicit phase, active player, player
     * attributes (defaulting to 4 transfers each), and card/minion placements.
     *
     * @param request scenario creation request, must not be null
     * @return created game metadata including owning backend and lease epoch
     */
    public CreateGameResponse createScenario(CreateScenarioRequest request) {
        Objects.requireNonNull(request, "request is null");
        Environment env = environment();
        Phase phase = Phase.valueOf(request.phase());
        for (CreateScenarioRequest.ScenarioPlayer player : request.players()) {
            if (player.preconstructedDeckId() != null) {
                Deck precon = preconCatalog.findDeckById(player.preconstructedDeckId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Unknown preconstructedDeckId: " + player.preconstructedDeckId()));
                for (String cardId : precon.cards().keySet()) {
                    env.cards().byId(cardId);
                }
            }
            for (CreateScenarioRequest.ScenarioCard card : player.cards()) {
                Region.valueOf(card.region());
                env.cards().byId(card.cardId());
            }
        }

        UUID gameId = request.gameId() != null ? request.gameId() : UUID.randomUUID();
        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            GameRoute route = clusterClient.claimGame(gameId, instanceId, leaseTtlMs)
                    .orElseThrow(() -> new IllegalStateException("Failed to claim registry lease for game " + gameId));

            Game game = buildScenarioGame(gameId, env, phase, request, preconCatalog);
            return persistAndCacheGame(
                    gameId,
                    route.leaseEpoch(),
                    route.backendInstanceId(),
                    route.backendBaseUrl(),
                    request.players().size(),
                    game);
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
        }
    }

    CreateGameResponse createGameFromLobby(
            UUID gameId,
            long leaseEpoch,
            String ownerBackendId,
            String ownerBackendUrl,
            GameMode gameMode,
            DeckValidator deckValidator,
            List<SeatedDeck> seats) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(ownerBackendId, "ownerBackendId is null");
        Objects.requireNonNull(ownerBackendUrl, "ownerBackendUrl is null");
        Objects.requireNonNull(gameMode, "gameMode is null");
        Objects.requireNonNull(deckValidator, "deckValidator is null");
        Objects.requireNonNull(seats, "seats is null");
        List<PreparedSeat> preparedSeats = seats.stream()
                .map(s -> new PreparedSeat(s.playerExternalId(), s.name(), s.deck(), List.of(), List.of()))
                .toList();

        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            Game game = buildNewGame(gameId, preparedSeats, true, gameMode, deckValidator);
            return persistAndCacheGame(gameId, leaseEpoch, ownerBackendId, ownerBackendUrl, preparedSeats.size(), game);
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
        }
    }

    private CreateGameResponse persistAndCacheGame(
            UUID gameId,
            long leaseEpoch,
            String ownerBackendId,
            String ownerBackendUrl,
            int playerCount,
            Game game) {
        GameStore.StoredGameSnapshot saved = gameStore.create(gameId, leaseEpoch, game.toJson());
        if (instanceId.equals(ownerBackendId)) {
            games.put(gameId, new ManagedGame(game, leaseEpoch, saved.version()));
        }
        gamesCreatedCounter.increment();
        LOG.info("Created game game={} ownerBackend={} leaseEpoch={} players={}",
                gameId, ownerBackendId, leaseEpoch, playerCount);
        return new CreateGameResponse(gameId, ownerBackendId, ownerBackendUrl, leaseEpoch);
    }

    private List<PreparedSeat> prepareSeats(List<CreateGameRequest.PlayerSeat> seats, Environment env) {
        List<PreparedSeat> prepared = new ArrayList<>(seats.size());
        for (CreateGameRequest.PlayerSeat seat : seats) {
            if (seat.hasDeckUrl()) {
                VdbDeckResolver.ResolvedDeck resolved = deckResolver.resolveAndValidate(
                        seat.deckUrl(), env.cards(), env.deckValidator());
                prepared.add(new PreparedSeat(
                        seat.playerExternalId(),
                        seat.name(),
                        resolved.deck(),
                        List.of(),
                        List.of()));
            } else {
                prepared.add(new PreparedSeat(
                        seat.playerExternalId(),
                        seat.name(),
                        null,
                        seat.cryptCardIds(),
                        seat.libraryCardIds()));
            }
        }
        return prepared;
    }

    /**
     * Registers a viewer's subscription to {@code gameId}, lazily reconstituting the game if needed,
     * and dispatches an initial non-mutating {@link ClientSerializationMode#ALL} state snapshot.
     *
     * @param request subscription parameters including external viewer ID and lease epoch, must not be null
     */
    public void subscribe(SubscribeGameRequest request) {
        Objects.requireNonNull(request, "request is null");
        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        String prevPlayer = MDC.get(TraceHeaders.MDC_PLAYER_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, request.gameId().toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.playerExternalId().toString());
        ReentrantLock lock = lockFor(request.gameId());
        lock.lock();
        try {
            ManagedGame managed = loadOrReconstitute(request.gameId(), request.leaseEpoch());
            Game game = managed.game;
            Optional<PlayerView> seated = findSeatedPlayer(game, request.playerExternalId());
            if (!request.spectator() && seated.isPresent()) {
                LOG.info("Syncing seated player game={} player={} leaseEpoch={}",
                        request.gameId(), request.playerExternalId(), managed.leaseEpoch);
                game.sendGameState(seated.get(), ClientSerializationMode.ALL);
            } else {
                managed.spectators.add(request.playerExternalId());
                LOG.info("Subscribed spectator game={} player={} leaseEpoch={}",
                        request.gameId(), request.playerExternalId(), managed.leaseEpoch);
                game.sendGameStateToSpectator(request.playerExternalId(), ClientSerializationMode.ALL);
            }
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
            restoreMdc(TraceHeaders.MDC_PLAYER_ID, prevPlayer);
        }
    }

    /**
     * Removes an external subscriber from the spectator notification list for {@code gameId}.
     *
     * @param gameId           target game UUID, must not be null
     * @param playerExternalId external subscriber UUID, must not be null
     */
    public void unsubscribe(UUID gameId, UUID playerExternalId) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        String prevPlayer = MDC.get(TraceHeaders.MDC_PLAYER_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, playerExternalId.toString());
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            ManagedGame managed = games.get(gameId);
            if (managed != null && managed.spectators.remove(playerExternalId)) {
                LOG.info("Unsubscribed spectator game={} player={}", gameId, playerExternalId);
            }
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
            restoreMdc(TraceHeaders.MDC_PLAYER_ID, prevPlayer);
        }
    }

    /**
     * Deserializes and executes a client {@link InboundGameMessage} on {@code gameId}, drains the
     * event queue, persists the resulting snapshot with lease fencing, and broadcasts incremental
     * {@link ClientSerializationMode#DIRTY} updates to players and spectators.
     *
     * @param envelope inbound command envelope from {@code vtes-frontend}, must not be null
     */
    public void handleInboundMessage(InboundMessageEnvelope envelope) {
        Objects.requireNonNull(envelope, "envelope is null");
        Timer.Sample sample = Timer.start(meterRegistry);
        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        String prevPlayer = MDC.get(TraceHeaders.MDC_PLAYER_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, envelope.gameId().toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, envelope.playerExternalId().toString());
        try {
            InboundGameMessage message = parseInboundMessage(envelope.payloadJson());
            if (!envelope.gameId().equals(message.gameId())) {
                throw new IllegalArgumentException(
                        "Envelope gameId " + envelope.gameId() + " does not match message gameId " + message.gameId());
            }

            ReentrantLock lock = lockFor(envelope.gameId());
            lock.lock();
            List<PendingOutbound> pending = new ArrayList<>();
            try {
                ManagedGame managed = loadOrReconstitute(envelope.gameId(), envelope.leaseEpoch());
                Game game = managed.game;
                outboundBuffer.set(pending);
                try {
                    game.input().receive(envelope.playerExternalId(), message);
                    game.handleAllEvents();
                    game.sendGameState(ClientSerializationMode.DIRTY, managed.spectators);
                    GameStore.StoredGameSnapshot saved = gameStore.save(
                            envelope.gameId(),
                            managed.leaseEpoch,
                            managed.version,
                            game.toJson());
                    managed.version = saved.version();
                    messagesOkCounter.increment();
                    LOG.info("Processed inbound message game={} player={} type={} newVersion={}",
                            envelope.gameId(),
                            envelope.playerExternalId(),
                            message.getClass().getSimpleName(),
                            saved.version());
                } catch (GameStore.StaleLeaseException stale) {
                    games.remove(envelope.gameId());
                    pending.clear();
                    leaseFencesCounter.increment();
                    messagesStaleLeaseCounter.increment();
                    LOG.warn("Fenced stale write game={} player={} attemptedEpoch={} reason={}",
                            envelope.gameId(), envelope.playerExternalId(), managed.leaseEpoch, stale.getMessage());
                    throw stale;
                } finally {
                    outboundBuffer.remove();
                }
                for (PendingOutbound item : pending) {
                    sendOutboundNow(item.recipientExternalId(), item.message());
                }
            } finally {
                lock.unlock();
            }
        } catch (GameStore.StaleLeaseException stale) {
            throw stale;
        } catch (RuntimeException e) {
            messagesErrorCounter.increment();
            LOG.warn("Failed inbound message game={} player={} reason={}",
                    envelope.gameId(), envelope.playerExternalId(), e.getMessage());
            throw e;
        } finally {
            sample.stop(messageDurationTimer);
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
            restoreMdc(TraceHeaders.MDC_PLAYER_ID, prevPlayer);
        }
    }

    /**
     * Removes {@code gameId} from this backend's in-memory cache (for idle eviction or testing
     * reconstitution).
     *
     * @param gameId target game UUID, must not be null
     */
    public void evictLocalGame(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            games.remove(gameId);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns the number of live games currently loaded in memory on this backend instance.
     *
     * @return loaded game count
     */
    public int activeGameCount() {
        return games.size();
    }

    /**
     * Returns this backend's configured instance identifier.
     *
     * @return backend instance ID
     */
    public String instanceId() {
        return instanceId;
    }

    /**
     * Returns lightweight metadata summaries for all cards registered in the engine catalog,
     * formatted compatibly with {@code RawKrcgCard} as an offline/fallback catalog for the web client.
     *
     * @return unmodifiable list of card summary maps sorted by name then ID
     */
    public List<Map<String, Object>> listCards() {
        List<Map<String, Object>> cached = cachedCardSummaries;
        if (cached != null) {
            return cached;
        }
        List<Map<String, Object>> summaries = environment().cards().all().stream()
                .sorted(Comparator.comparing(Card::name, String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(Card::id))
                .map(card -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("id", card.id());
                    entry.put("name", card.name());
                    String type = card.get(Card.TYPE);
                    entry.put("types", type != null && !type.isBlank() ? List.of(type.split("/")) : List.of());
                    String clan = card.get(Card.CLAN);
                    if (clan != null && !clan.isBlank()) {
                        entry.put("clan", clan);
                    }
                    String capacity = card.get(Card.CAPACITY);
                    if (capacity != null && !capacity.isBlank()) {
                        try {
                            entry.put("capacity", Integer.parseInt(capacity));
                        } catch (NumberFormatException ignored) {
                            // Omit non-numeric capacity
                        }
                    }
                    String group = card.get(Card.GROUP);
                    if (group != null && !group.isBlank()) {
                        entry.put("group", group);
                    }
                    String title = card.get(Card.TITLE);
                    if (title != null && !title.isBlank()) {
                        entry.put("title", title);
                    }
                    entry.put("implemented", card.isImplemented());
                    return Collections.unmodifiableMap(entry);
                })
                .toList();
        cachedCardSummaries = summaries;
        return summaries;
    }

    /**
     * Clears in-memory games, locks, and cached frontend routes (intended for tests).
     */
    public void clear() {
        games.clear();
        gameLocks.clear();
        playerRouteCache.clear();
    }

    /**
     * Dispatches an {@link OutboundGameMessage} emitted by the engine to the recipient's active
     * {@code vtes-frontend} instance via {@code vtes-registry} lookup (with stale-route retry).
     *
     * @param recipientExternalId external player or spectator UUID
     * @param message             outbound game state message
     */
    void dispatchOutbound(UUID recipientExternalId, OutboundGameMessage message) {
        Objects.requireNonNull(recipientExternalId, "recipientExternalId is null");
        Objects.requireNonNull(message, "message is null");
        List<PendingOutbound> buffered = outboundBuffer.get();
        if (buffered != null) {
            buffered.add(new PendingOutbound(recipientExternalId, message));
            return;
        }
        sendOutboundNow(recipientExternalId, message);
    }

    private void sendOutboundNow(UUID recipientExternalId, OutboundGameMessage message) {
        String payloadJson;
        try {
            payloadJson = environment().objectMapper().writeValueAsString(message);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize OutboundGameMessage", e);
        }
        OutboundMessageEnvelope envelope = new OutboundMessageEnvelope(
                recipientExternalId,
                message.gameId(),
                message.sequence(),
                payloadJson);

        String prevPlayer = MDC.get(TraceHeaders.MDC_PLAYER_ID);
        MDC.put(TraceHeaders.MDC_PLAYER_ID, recipientExternalId.toString());
        try {
            Optional<PlayerRoute> routeOpt = resolvePlayerRoute(recipientExternalId);
            if (routeOpt.isEmpty()) {
                outboundOfflineCounter.increment();
                LOG.debug("Skipping outbound push: recipient offline game={} recipient={} seq={}",
                        message.gameId(), recipientExternalId, message.sequence());
                return;
            }
            PlayerRoute route = routeOpt.get();
            if (clusterClient.deliverToFrontend(route.frontendBaseUrl(), route.deliveryKey(), envelope)) {
                outboundDeliveredCounter.increment();
                LOG.debug("Delivered outbound message game={} recipient={} frontend={} seq={}",
                        message.gameId(), recipientExternalId, route.frontendInstanceId(), message.sequence());
                return;
            }

            // Evict stale cached route and retry once if registry reports an updated route or delivery key
            playerRouteCache.remove(recipientExternalId, route);
            Optional<PlayerRoute> refreshedOpt = clusterClient.findPlayer(recipientExternalId);
            if (refreshedOpt.isEmpty()) {
                outboundOfflineCounter.increment();
                LOG.debug("Recipient offline after stale route eviction game={} recipient={} seq={}",
                        message.gameId(), recipientExternalId, message.sequence());
                return;
            }
            PlayerRoute refreshed = refreshedOpt.get();
            playerRouteCache.put(recipientExternalId, refreshed);
            boolean routeChanged = !refreshed.frontendBaseUrl().equals(route.frontendBaseUrl())
                    || refreshed.connectionEpoch() != route.connectionEpoch()
                    || !refreshed.deliveryKey().equals(route.deliveryKey());
            if (routeChanged
                    && clusterClient.deliverToFrontend(refreshed.frontendBaseUrl(), refreshed.deliveryKey(), envelope)) {
                outboundRetriedCounter.increment();
                LOG.info("Retried outbound delivery to updated frontend game={} recipient={} frontend={} seq={}",
                        message.gameId(), recipientExternalId, refreshed.frontendInstanceId(), message.sequence());
            } else {
                outboundOfflineCounter.increment();
            }
        } finally {
            restoreMdc(TraceHeaders.MDC_PLAYER_ID, prevPlayer);
        }
    }

    private Optional<PlayerRoute> resolvePlayerRoute(UUID playerExternalId) {
        long now = clock.millis();
        PlayerRoute cached = playerRouteCache.get(playerExternalId);
        if (cached != null && cached.expiresAtEpochMs() > now) {
            return Optional.of(cached);
        }
        if (cached != null) {
            playerRouteCache.remove(playerExternalId, cached);
        }
        Optional<PlayerRoute> fresh = clusterClient.findPlayer(playerExternalId);
        fresh.ifPresent(route -> playerRouteCache.put(playerExternalId, route));
        return fresh;
    }

    private ManagedGame loadOrReconstitute(UUID gameId, long expectedLeaseEpoch) {
        ManagedGame current = games.get(gameId);
        if (current != null && expectedLeaseEpoch == current.leaseEpoch) {
            return current;
        }

        GameStore.StoredGameSnapshot snapshot = gameStore.load(gameId)
                .orElseThrow(() -> new GameStore.GameNotFoundException(gameId));
        if (expectedLeaseEpoch < snapshot.leaseEpoch()) {
            leaseFencesCounter.increment();
            throw new GameStore.StaleLeaseException(
                    "Incoming leaseEpoch " + expectedLeaseEpoch + " predates snapshot leaseEpoch " + snapshot.leaseEpoch());
        }
        Game reconstituted = new Game.Builder()
                .environment(environment())
                .id(gameId)
                .fromJson(snapshot.stateJson())
                .build();
        reconstituted.reconcile();
        reconstituted.clearDirty();

        ManagedGame loaded = new ManagedGame(reconstituted, expectedLeaseEpoch, snapshot.version());
        games.put(gameId, loaded);
        reconstitutionsCounter.increment();
        LOG.info("Reconstituted game from snapshot game={} version={} leaseEpoch={}",
                gameId, snapshot.version(), expectedLeaseEpoch);
        return loaded;
    }

    private static void restoreMdc(String key, String previousValue) {
        if (previousValue == null) {
            MDC.remove(key);
        } else {
            MDC.put(key, previousValue);
        }
    }

    private Game buildNewGame(
            UUID gameId,
            List<PreparedSeat> seats,
            boolean initialize,
            GameMode gameMode,
            DeckValidator deckValidator) {
        Environment env = environment();
        Game.Builder builder = new Game.Builder()
                .environment(env)
                .id(gameId);

        List<UUID> seatEntityIds = new ArrayList<>(seats.size());
        for (int i = 0; i < seats.size(); i++) {
            seatEntityIds.add(UUID.randomUUID());
        }

        builder.entity(Entity.builder()
                .id(gameId)
                .type(EntityType.GAME)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.GAME_MODE, gameMode)
                .attribute(Attributes.ROUND, 1)
                .attribute(Attributes.PHASE, Phase.UNLOCK)
                .attribute(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE)
                .attribute(Attributes.ACTIVE_PLAYER, seatEntityIds.getFirst())
                .build());

        int count = seats.size();
        for (int i = 0; i < count; i++) {
            PreparedSeat seat = seats.get(i);
            UUID playerEntityId = seatEntityIds.get(i);
            UUID predatorId = seatEntityIds.get((i + 1) % count);
            UUID preyId = seatEntityIds.get((i - 1 + count) % count);

            builder.entity(Entity.builder()
                    .id(playerEntityId)
                    .type(EntityType.PLAYER)
                    .attribute(Attributes.OWNER, gameId)
                    .attribute(Attributes.CONTROLLER, gameId)
                    .attribute(Attributes.PLAYER_NAME, seat.name())
                    .attribute(Attributes.PLAYER_EXTERNAL_ID, seat.playerExternalId())
                    .attribute(Attributes.POOL, Constants.STARTING_POOL)
                    .attribute(Attributes.HAND_SIZE, Constants.HAND_SIZE)
                    .attribute(Attributes.TRANSFERS, Constants.INFLUENCE_TRANSFERS)
                    .attribute(Attributes.MASTER_ACTIONS, Constants.MASTER_PHASE_ACTIONS)
                    .attribute(Attributes.VICTORY_POINTS, 0)
                    .attribute(Attributes.OUSTED, false)
                    .attribute(Attributes.PREDATOR, predatorId)
                    .attribute(Attributes.PREY, preyId)
                    .build());

            if (seat.resolvedDeck() != null) {
                builder.playerDeck(playerEntityId, seat.resolvedDeck(), deckValidator);
            } else {
                addDeckCards(builder, env, playerEntityId, seat.rawCryptCardIds(), Region.CRYPT);
                addDeckCards(builder, env, playerEntityId, seat.rawLibraryCardIds(), Region.LIBRARY);
            }
        }

        Game game = builder.build();
        game.reconcile();
        if (initialize) {
            game.queue().push(Events.gameInit());
            game.handleAllEvents();
            game.reconcile();
        }
        game.clearDirty();
        return game;
    }

    private static Game buildScenarioGame(
            UUID gameId,
            Environment env,
            Phase phase,
            CreateScenarioRequest request,
            PreconstructedDeckCatalog preconCatalog) {
        Game.Builder builder = new Game.Builder()
                .environment(env)
                .id(gameId);

        List<CreateScenarioRequest.ScenarioPlayer> players = request.players();
        List<UUID> seatEntityIds = new ArrayList<>(players.size());
        for (int i = 0; i < players.size(); i++) {
            seatEntityIds.add(UUID.randomUUID());
        }

        Entity.Builder gameEntity = Entity.builder()
                .id(gameId)
                .type(EntityType.GAME)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.GAME_MODE, GameMode.NORMAL)
                .attribute(Attributes.ROUND, request.round())
                .attribute(Attributes.PHASE, phase)
                .attribute(Attributes.GAME_WINDOW, windowForPhase(phase))
                .attribute(Attributes.NEXT_INFLUENCE_TRANSFERS, Constants.INFLUENCE_TRANSFERS)
                .attribute(Attributes.ACTIVE_PLAYER, seatEntityIds.get(request.activePlayerIndex()));
        applyScenarioAttributes(gameEntity, request.gameAttributes());
        builder.entity(gameEntity.build());

        int count = players.size();
        Map<CreateScenarioRequest.ScenarioCard, UUID> cardUuids = new IdentityHashMap<>();
        Map<String, UUID> byClientId = new HashMap<>();
        for (CreateScenarioRequest.ScenarioPlayer player : players) {
            for (CreateScenarioRequest.ScenarioCard card : player.cards()) {
                UUID cardEntityId = UUID.randomUUID();
                cardUuids.put(card, cardEntityId);
                if (card.clientId() != null) {
                    if (byClientId.put(card.clientId(), cardEntityId) != null) {
                        throw new IllegalArgumentException("Duplicate scenario card clientId: " + card.clientId());
                    }
                }
            }
        }

        List<UUID[]> pendingAttachments = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            CreateScenarioRequest.ScenarioPlayer player = players.get(i);
            UUID playerEntityId = seatEntityIds.get(i);
            UUID predatorId = seatEntityIds.get((i + 1) % count);
            UUID preyId = seatEntityIds.get((i - 1 + count) % count);

            Entity.Builder playerEntity = Entity.builder()
                    .id(playerEntityId)
                    .type(EntityType.PLAYER)
                    .attribute(Attributes.OWNER, gameId)
                    .attribute(Attributes.CONTROLLER, gameId)
                    .attribute(Attributes.PLAYER_NAME, player.name())
                    .attribute(Attributes.PLAYER_EXTERNAL_ID, player.playerExternalId())
                    .attribute(Attributes.POOL, Constants.STARTING_POOL)
                    .attribute(Attributes.HAND_SIZE, Constants.HAND_SIZE)
                    .attribute(Attributes.TRANSFERS, Constants.INFLUENCE_TRANSFERS)
                    .attribute(Attributes.MASTER_ACTIONS, Constants.MASTER_PHASE_ACTIONS)
                    .attribute(Attributes.VICTORY_POINTS, 0)
                    .attribute(Attributes.OUSTED, false)
                    .attribute(Attributes.PREDATOR, predatorId)
                    .attribute(Attributes.PREY, preyId);
            applyScenarioAttributes(playerEntity, player.attributes());
            builder.entity(playerEntity.build());

            Map<Region, Integer> regionCounts = new EnumMap<>(Region.class);
            Map<String, Integer> placedByCardId = new HashMap<>();
            for (CreateScenarioRequest.ScenarioCard card : player.cards()) {
                Region region = Region.valueOf(card.region());
                int index = regionCounts.merge(region, 1, Integer::sum) - 1;
                Card cardDef = env.cards().byId(card.cardId());
                placedByCardId.merge(cardDef.id(), 1, Integer::sum);
                UUID cardEntityId = cardUuids.get(card);
                Entity.Builder cardEntity = Entity.builder()
                        .id(cardEntityId)
                        .type(EntityType.CARD)
                        .attribute(Attributes.OWNER, playerEntityId)
                        .attribute(Attributes.CONTROLLER, playerEntityId)
                        .attribute(Attributes.CARD_ID, cardDef.id())
                        .attribute(Attributes.REGION, region)
                        .attribute(Attributes.INDEX, index);
                if (card.attachedToClientId() != null) {
                    UUID hostUuid = byClientId.get(card.attachedToClientId());
                    if (hostUuid == null) {
                        throw new IllegalArgumentException(
                                "Unknown attachedToClientId: " + card.attachedToClientId());
                    }
                    if (hostUuid.equals(cardEntityId)) {
                        throw new IllegalArgumentException(
                                "Card cannot be attached to itself: " + card.attachedToClientId());
                    }
                    cardEntity.attribute(Attributes.ATTACHED_TO, hostUuid);
                    pendingAttachments.add(new UUID[] { cardEntityId, hostUuid });
                }
                if (region == Region.READY
                        && cardDef.isVampire()
                        && !card.attributes().containsKey(Attributes.BLOOD)) {
                    String capacity = cardDef.get(Card.CAPACITY);
                    if (capacity != null && !capacity.isBlank()) {
                        cardEntity.attribute(Attributes.BLOOD, capacity);
                    }
                }
                applyScenarioAttributes(cardEntity, card.attributes());
                builder.entity(cardEntity.build());
            }

            if (player.preconstructedDeckId() != null) {
                populateScenarioPreconstructedDeck(
                        builder, env, playerEntityId, player, preconCatalog, regionCounts, placedByCardId);
            }
        }

        Game game = builder.build();
        game.reconcile();
        for (UUID[] pair : pendingAttachments) {
            game.getView(pair[1]).attachView(game.getView(pair[0]));
        }
        if (!pendingAttachments.isEmpty()) {
            game.reconcile();
        }
        if (phase == Phase.INFLUENCE) {
            CreateScenarioRequest.ScenarioPlayer activeScenarioPlayer = players.get(request.activePlayerIndex());
            if (!activeScenarioPlayer.attributes().containsKey(Attributes.TRANSFERS)) {
                PlayerView activePlayer = game.view().activePlayer();
                int transferBonus = StandardTriggers.permanentInfluenceTransferBonus(game, activePlayer);
                if (transferBonus > 0) {
                    activePlayer.set(Attributes.TRANSFERS, activePlayer.transfers() + transferBonus);
                }
            }
        }
        game.clearDirty();
        return game;
    }

    private static void populateScenarioPreconstructedDeck(
            Game.Builder builder,
            Environment env,
            UUID playerEntityId,
            CreateScenarioRequest.ScenarioPlayer player,
            PreconstructedDeckCatalog preconCatalog,
            Map<Region, Integer> regionCounts,
            Map<String, Integer> placedByCardId) {
        Deck precon = preconCatalog.findDeckById(player.preconstructedDeckId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unknown preconstructedDeckId: " + player.preconstructedDeckId()));
        List<String> remainingCrypt = new ArrayList<>();
        List<String> remainingLibrary = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : precon.cards().entrySet()) {
            String cardId = entry.getKey();
            int remaining = Math.max(0, entry.getValue() - placedByCardId.getOrDefault(cardId, 0));
            if (remaining == 0) {
                continue;
            }
            Card cardDef = env.cards().byId(cardId);
            List<String> target = cardDef.isCrypt() ? remainingCrypt : remainingLibrary;
            for (int c = 0; c < remaining; c++) {
                target.add(cardDef.id());
            }
        }
        Collections.shuffle(remainingCrypt);
        Collections.shuffle(remainingLibrary);

        int handToDeal = 0;
        int uncontrolledToDeal = 0;
        if (player.shouldDealStartingCards()) {
            int configuredHandSize = parseScenarioIntAttribute(
                    player.attributes(), Attributes.HAND_SIZE, Constants.HAND_SIZE);
            handToDeal = Math.min(
                    remainingLibrary.size(),
                    Math.max(0, configuredHandSize - regionCounts.getOrDefault(Region.HAND, 0)));
            uncontrolledToDeal = Math.min(
                    remainingCrypt.size(),
                    Math.max(0, Constants.STARTING_UNCONTROLLED_SIZE
                            - regionCounts.getOrDefault(Region.UNCONTROLLED, 0)));
        }

        appendScenarioDeckCards(builder, playerEntityId, remainingLibrary.subList(0, handToDeal), Region.HAND, regionCounts);
        appendScenarioDeckCards(
                builder,
                playerEntityId,
                remainingLibrary.subList(handToDeal, remainingLibrary.size()),
                Region.LIBRARY,
                regionCounts);
        appendScenarioDeckCards(
                builder,
                playerEntityId,
                remainingCrypt.subList(0, uncontrolledToDeal),
                Region.UNCONTROLLED,
                regionCounts);
        appendScenarioDeckCards(
                builder,
                playerEntityId,
                remainingCrypt.subList(uncontrolledToDeal, remainingCrypt.size()),
                Region.CRYPT,
                regionCounts);
    }

    private static void appendScenarioDeckCards(
            Game.Builder builder,
            UUID playerEntityId,
            List<String> cardIds,
            Region region,
            Map<Region, Integer> regionCounts) {
        for (String cardId : cardIds) {
            int index = regionCounts.merge(region, 1, Integer::sum) - 1;
            builder.entity(Entity.builder()
                    .type(EntityType.CARD)
                    .attribute(Attributes.OWNER, playerEntityId)
                    .attribute(Attributes.CONTROLLER, playerEntityId)
                    .attribute(Attributes.CARD_ID, cardId)
                    .attribute(Attributes.REGION, region)
                    .attribute(Attributes.INDEX, index)
                    .build());
        }
    }

    private static int parseScenarioIntAttribute(Map<String, String> attributes, String key, int defaultValue) {
        if (attributes == null) {
            return defaultValue;
        }
        String raw = attributes.get(key);
        if (raw == null || raw.isBlank()) {
            return defaultValue;
        }
        try {
            return Math.max(0, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private static void applyScenarioAttributes(Entity.Builder builder, Map<String, String> attributes) {
        if (attributes == null || attributes.isEmpty()) {
            return;
        }
        for (Map.Entry<String, String> entry : attributes.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key != null && !key.isBlank() && value != null) {
                builder.attribute(key.trim(), value);
            }
        }
    }

    private static GameWindow windowForPhase(Phase phase) {
        return switch (phase) {
            case UNLOCK -> GameWindow.UNLOCK_PHASE;
            case MASTER -> GameWindow.MASTER_PHASE;
            case MINION -> GameWindow.MINION_PHASE_ACTION;
            case INFLUENCE -> GameWindow.INFLUENCE_PHASE;
            case DISCARD -> GameWindow.DISCARD_PHASE;
        };
    }

    private static void addDeckCards(
            Game.Builder builder,
            Environment env,
            UUID playerEntityId,
            List<String> cardIds,
            Region region) {
        for (int i = 0; i < cardIds.size(); i++) {
            String cardId = cardIds.get(i);
            env.cards().byId(cardId);
            builder.entity(Entity.builder()
                    .type(EntityType.CARD)
                    .attribute(Attributes.OWNER, playerEntityId)
                    .attribute(Attributes.CONTROLLER, playerEntityId)
                    .attribute(Attributes.CARD_ID, cardId)
                    .attribute(Attributes.REGION, region)
                    .attribute(Attributes.INDEX, i)
                    .build());
        }
    }

    private InboundGameMessage parseInboundMessage(String payloadJson) {
        try {
            return environment().objectMapper().readValue(payloadJson, InboundGameMessage.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Invalid InboundGameMessage payload: " + e.getOriginalMessage(), e);
        }
    }

    private static Optional<PlayerView> findSeatedPlayer(Game game, UUID externalId) {
        return game.views()
                .filter(v -> v.type() == EntityType.PLAYER)
                .map(v -> v.as(PlayerView.class))
                .filter(p -> externalId.equals(p.playerExternalId()))
                .findFirst();
    }

    private ReentrantLock lockFor(UUID gameId) {
        return gameLocks.computeIfAbsent(gameId, ignored -> new ReentrantLock());
    }

    private void sendHeartbeatSafe() {
        try {
            clusterClient.registerBackend(new BackendInstanceRegistration(
                    instanceId, publicUrl, games.size(), leaseTtlMs));
            for (UUID gameId : List.copyOf(games.keySet())) {
                ManagedGame managed = games.get(gameId);
                if (managed == null) {
                    continue;
                }
                Optional<GameRoute> renewed = clusterClient.renewLease(
                        gameId, new LeaseRenewalRequest(instanceId, managed.leaseEpoch, leaseTtlMs));
                if (renewed.isEmpty()) {
                    evictLocalGame(gameId);
                }
            }
        } catch (RuntimeException e) {
            LOG.warn("Backend heartbeat failed for {}: {}", instanceId, e.getMessage());
        }
    }
}
