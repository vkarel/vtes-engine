package net.vekn.vtes.backend;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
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

import com.fasterxml.jackson.core.JsonProcessingException;

import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.messages.OutboundGameMessage;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.protocol.BackendInstanceRegistration;
import net.vekn.vtes.protocol.CreateGameRequest;
import net.vekn.vtes.protocol.CreateGameResponse;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.InboundMessageEnvelope;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.OutboundMessageEnvelope;
import net.vekn.vtes.protocol.PlayerRoute;
import net.vekn.vtes.protocol.SubscribeGameRequest;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Coordinates live {@link Game} execution inside {@code vtes-backend}, enforcing per-game
 * serialized command execution, {@link GameStore} snapshot persistence with lease fencing, lazy
 * reconstitution, and {@code GameOutput} delivery routed through {@code vtes-registry}.
 */
@ApplicationScoped
public class GameManager {
    private static final Logger LOG = LoggerFactory.getLogger(GameManager.class);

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
    private volatile Environment environment;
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
    private Long heartbeatTimerId;

    /**
     * Constructs the CDI-managed game manager wired to Quarkus configuration and Vert.x timers.
     *
     * @param gameStore           snapshot store, must not be null
     * @param clusterClient       registry and frontend client, must not be null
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
        this(gameStore, clusterClient, clock, null, instanceId, publicUrl, leaseTtlMs, 0L, false);
    }

    private GameManager(
            GameStore gameStore,
            BackendClusterClient clusterClient,
            Clock clock,
            Vertx vertx,
            String instanceId,
            String publicUrl,
            long leaseTtlMs,
            long heartbeatIntervalMs,
            boolean heartbeatEnabled) {
        this.gameStore = Objects.requireNonNull(gameStore, "gameStore is null");
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
        this.clock = Objects.requireNonNull(clock, "clock is null");
        this.vertx = vertx;
        this.instanceId = Objects.requireNonNull(instanceId, "instanceId is null");
        this.publicUrl = Objects.requireNonNull(publicUrl, "publicUrl is null");
        this.leaseTtlMs = leaseTtlMs;
        this.heartbeatIntervalMs = heartbeatIntervalMs;
        this.heartbeatEnabled = heartbeatEnabled;
    }

    private Environment environment() {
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
     * @throws IllegalArgumentException if a referenced card ID does not exist
     * @throws IllegalStateException    if no healthy backend lease could be claimed
     */
    public CreateGameResponse createGame(CreateGameRequest request) {
        Objects.requireNonNull(request, "request is null");
        UUID gameId = request.gameId() != null ? request.gameId() : UUID.randomUUID();
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            GameRoute route = clusterClient.claimGame(gameId, instanceId, leaseTtlMs)
                    .orElseThrow(() -> new IllegalStateException("Failed to claim registry lease for game " + gameId));

            Game game = buildNewGame(gameId, request.players());
            GameStore.StoredGameSnapshot saved = gameStore.create(gameId, route.leaseEpoch(), game.toJson());
            if (instanceId.equals(route.backendInstanceId())) {
                games.put(gameId, new ManagedGame(game, route.leaseEpoch(), saved.version()));
            }
            return new CreateGameResponse(
                    gameId,
                    route.backendInstanceId(),
                    route.backendBaseUrl(),
                    route.leaseEpoch());
        } finally {
            lock.unlock();
        }
    }

    /**
     * Registers a viewer's subscription to {@code gameId}, lazily reconstituting the game if needed,
     * and dispatches an initial non-mutating {@link ClientSerializationMode#ALL} state snapshot.
     *
     * @param request subscription parameters including external viewer ID and lease epoch, must not be null
     */
    public void subscribe(SubscribeGameRequest request) {
        Objects.requireNonNull(request, "request is null");
        ReentrantLock lock = lockFor(request.gameId());
        lock.lock();
        try {
            ManagedGame managed = loadOrReconstitute(request.gameId(), request.leaseEpoch());
            Game game = managed.game;
            Optional<PlayerView> seated = findSeatedPlayer(game, request.playerExternalId());
            if (!request.spectator() && seated.isPresent()) {
                game.sendGameState(seated.get(), ClientSerializationMode.ALL);
            } else {
                managed.spectators.add(request.playerExternalId());
                game.sendGameStateToSpectator(request.playerExternalId(), ClientSerializationMode.ALL);
            }
        } finally {
            lock.unlock();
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
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            ManagedGame managed = games.get(gameId);
            if (managed != null) {
                managed.spectators.remove(playerExternalId);
            }
        } finally {
            lock.unlock();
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
                while (game.handleEvent()) {
                    // drain all queued follow-up events
                }
                game.sendGameState(ClientSerializationMode.DIRTY, managed.spectators);
                GameStore.StoredGameSnapshot saved = gameStore.save(
                        envelope.gameId(),
                        managed.leaseEpoch,
                        managed.version,
                        game.toJson());
                managed.version = saved.version();
            } catch (GameStore.StaleLeaseException stale) {
                games.remove(envelope.gameId());
                pending.clear();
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

        Optional<PlayerRoute> routeOpt = resolvePlayerRoute(recipientExternalId);
        if (routeOpt.isEmpty()) {
            return;
        }
        PlayerRoute route = routeOpt.get();
        if (clusterClient.deliverToFrontend(route.frontendBaseUrl(), envelope)) {
            return;
        }

        // Evict stale cached route and retry once if registry reports a newer frontend
        playerRouteCache.remove(recipientExternalId, route);
        Optional<PlayerRoute> refreshedOpt = clusterClient.findPlayer(recipientExternalId);
        if (refreshedOpt.isEmpty()) {
            return;
        }
        PlayerRoute refreshed = refreshedOpt.get();
        playerRouteCache.put(recipientExternalId, refreshed);
        if (!refreshed.frontendBaseUrl().equals(route.frontendBaseUrl())) {
            clusterClient.deliverToFrontend(refreshed.frontendBaseUrl(), envelope);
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
        return loaded;
    }

    private Game buildNewGame(UUID gameId, List<CreateGameRequest.PlayerSeat> seats) {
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
                .attribute(Attributes.ROUND, 1)
                .attribute(Attributes.PHASE, Phase.UNLOCK)
                .attribute(Attributes.GAME_WINDOW, GameWindow.UNLOCK_PHASE)
                .attribute(Attributes.ACTIVE_PLAYER, seatEntityIds.getFirst())
                .build());

        int count = seats.size();
        for (int i = 0; i < count; i++) {
            CreateGameRequest.PlayerSeat seat = seats.get(i);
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

            addDeckCards(builder, env, playerEntityId, seat.cryptCardIds(), Region.CRYPT);
            addDeckCards(builder, env, playerEntityId, seat.libraryCardIds(), Region.LIBRARY);
        }

        Game game = builder.build();
        game.reconcile();
        game.clearDirty();
        return game;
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
            throw new IllegalArgumentException("Invalid InboundGameMessage payload", e);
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
