package net.vekn.vtes.backend;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import net.vekn.vtes.Environment;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.decks.StandardDeckValidator;
import net.vekn.vtes.protocol.GameLobby;
import net.vekn.vtes.protocol.GameLobby.CreateLobbyRequest;
import net.vekn.vtes.protocol.GameLobby.DeckValidatorType;
import net.vekn.vtes.protocol.GameLobby.GameMode;
import net.vekn.vtes.protocol.GameLobby.JoinLobbyRequest;
import net.vekn.vtes.protocol.GameLobby.LobbyState;
import net.vekn.vtes.protocol.GameLobby.LobbyStatus;
import net.vekn.vtes.protocol.GameLobby.SeatState;
import net.vekn.vtes.protocol.GameLobby.SelectDeckRequest;
import net.vekn.vtes.protocol.GameLobby.StartLobbyRequest;
import net.vekn.vtes.protocol.GameRoute;
import net.vekn.vtes.protocol.LeaseRenewalRequest;
import net.vekn.vtes.protocol.TraceHeaders;

/**
 * Coordinates pre-game multi-player lobbies inside {@code vtes-backend}, letting each Methuselah
 * join a table and submit a validated {@code vdb.im} deck link before the host launches the game.
 */
@ApplicationScoped
public class GameLobbyManager {
    private static final Logger LOG = LoggerFactory.getLogger(GameLobbyManager.class);

    /**
     * Raised when a requested lobby UUID does not exist on this backend.
     */
    public static final class LobbyNotFoundException extends RuntimeException {

        /**
         * Constructs a missing-lobby exception for the specified lobby UUID.
         *
         * @param gameId target lobby UUID
         */
        public LobbyNotFoundException(UUID gameId) {
            super("Lobby " + gameId + " was not found");
        }
    }

    /**
     * Raised when a lobby state transition conflicts with current status or capacity.
     */
    public static final class LobbyConflictException extends RuntimeException {

        /**
         * Constructs a lobby conflict exception.
         *
         * @param message diagnostic reason
         */
        public LobbyConflictException(String message) {
            super(message);
        }
    }

    /**
     * Raised when a non-host player attempts a host-only lobby operation.
     */
    public static final class LobbyForbiddenException extends RuntimeException {

        /**
         * Constructs a lobby authorization exception.
         *
         * @param message diagnostic reason
         */
        public LobbyForbiddenException(String message) {
            super(message);
        }
    }

    private static final class LobbySeat {
        private final UUID playerExternalId;
        private final boolean host;
        private String name;
        private VdbDeckResolver.ResolvedDeck deck;

        private LobbySeat(UUID playerExternalId, String name, boolean host, VdbDeckResolver.ResolvedDeck deck) {
            this.playerExternalId = playerExternalId;
            this.name = name;
            this.host = host;
            this.deck = deck;
        }

        private SeatState toState() {
            return new SeatState(
                    playerExternalId,
                    name,
                    host,
                    deck != null ? deck.sourceUrl() : null,
                    deck != null ? deck.name() : null,
                    deck != null ? deck.author() : null,
                    deck != null ? deck.cryptCount() : 0,
                    deck != null ? deck.libraryCount() : 0,
                    deck != null);
        }
    }

    private static final class ManagedLobby {
        private final UUID gameId;
        private final UUID hostExternalId;
        private final GameMode gameMode;
        private final DeckValidatorType deckValidator;
        private final int maxPlayers;
        private final String backendInstanceId;
        private final String backendBaseUrl;
        private final long leaseEpoch;
        private LobbyStatus status = LobbyStatus.OPEN;
        private volatile long lastActivityMs;
        private final List<LobbySeat> seats = new ArrayList<>();

        private ManagedLobby(
                UUID gameId,
                UUID hostExternalId,
                GameMode gameMode,
                DeckValidatorType deckValidator,
                int maxPlayers,
                String backendInstanceId,
                String backendBaseUrl,
                long leaseEpoch,
                long createdAtMs) {
            this.gameId = gameId;
            this.hostExternalId = hostExternalId;
            this.gameMode = gameMode;
            this.deckValidator = deckValidator;
            this.maxPlayers = maxPlayers;
            this.backendInstanceId = backendInstanceId;
            this.backendBaseUrl = backendBaseUrl;
            this.leaseEpoch = leaseEpoch;
            this.lastActivityMs = createdAtMs;
        }

        private LobbySeat findSeat(UUID playerExternalId) {
            for (LobbySeat seat : seats) {
                if (seat.playerExternalId.equals(playerExternalId)) {
                    return seat;
                }
            }
            return null;
        }

        private LobbyState toState() {
            List<SeatState> seatStates = seats.stream().map(LobbySeat::toState).toList();
            boolean canStart = status == LobbyStatus.OPEN
                    && seatStates.size() >= 2
                    && seatStates.stream().allMatch(SeatState::ready);
            return new LobbyState(
                    gameId,
                    status,
                    hostExternalId,
                    gameMode,
                    deckValidator,
                    maxPlayers,
                    backendInstanceId,
                    backendBaseUrl,
                    leaseEpoch,
                    seatStates,
                    canStart);
        }
    }

    private static final int DEFAULT_MAX_OPEN_LOBBIES = 50;
    private static final long DEFAULT_LOBBY_TTL_MS = 1_800_000L;

    private final GameManager gameManager;
    private final BackendClusterClient clusterClient;
    private final VdbDeckResolver deckResolver;
    private final PreconstructedDeckCatalog preconCatalog;
    private final String instanceId;
    private final long leaseTtlMs;
    private final int maxOpenLobbies;
    private final long lobbyTtlMs;
    private final Clock clock;
    private final ConcurrentHashMap<UUID, ManagedLobby> lobbies = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, ReentrantLock> lobbyLocks = new ConcurrentHashMap<>();
    private final Counter lobbiesCreatedCounter;
    private final Counter lobbiesStartedCounter;

    /**
     * Constructs the CDI-managed lobby coordinator.
     *
     * @param gameManager    live game manager owning engine initialization, must not be null
     * @param clusterClient  registry cluster client, must not be null
     * @param deckResolver   VDB deck resolver, must not be null
     * @param preconCatalog  bundled preconstructed deck catalog, must not be null
     * @param meterRegistry  Micrometer registry, must not be null
     * @param instanceId     backend instance ID
     * @param leaseTtlMs     default registry lease TTL in milliseconds
     * @param maxOpenLobbies maximum number of concurrent open lobbies
     * @param lobbyTtlMs     idle TTL in milliseconds after which open lobbies are evicted
     */
    @Inject
    public GameLobbyManager(
            GameManager gameManager,
            BackendClusterClient clusterClient,
            VdbDeckResolver deckResolver,
            PreconstructedDeckCatalog preconCatalog,
            MeterRegistry meterRegistry,
            @ConfigProperty(name = "vtes.backend.instance-id", defaultValue = "backend-1") String instanceId,
            @ConfigProperty(name = "vtes.backend.lease-ttl-ms", defaultValue = "30000") long leaseTtlMs,
            @ConfigProperty(name = "vtes.backend.max-open-lobbies", defaultValue = "50") int maxOpenLobbies,
            @ConfigProperty(name = "vtes.backend.lobby-ttl-ms", defaultValue = "1800000") long lobbyTtlMs) {
        this(
                gameManager,
                clusterClient,
                deckResolver,
                preconCatalog,
                meterRegistry,
                instanceId,
                leaseTtlMs,
                maxOpenLobbies,
                lobbyTtlMs,
                Clock.systemUTC());
    }

    GameLobbyManager(
            GameManager gameManager,
            BackendClusterClient clusterClient,
            VdbDeckResolver deckResolver,
            PreconstructedDeckCatalog preconCatalog,
            MeterRegistry meterRegistry,
            String instanceId,
            long leaseTtlMs,
            int maxOpenLobbies,
            long lobbyTtlMs,
            Clock clock) {
        this.gameManager = Objects.requireNonNull(gameManager, "gameManager is null");
        this.clusterClient = Objects.requireNonNull(clusterClient, "clusterClient is null");
        this.deckResolver = Objects.requireNonNull(deckResolver, "deckResolver is null");
        this.preconCatalog = Objects.requireNonNull(preconCatalog, "preconCatalog is null");
        Objects.requireNonNull(meterRegistry, "meterRegistry is null");
        this.instanceId = Objects.requireNonNull(instanceId, "instanceId is null");
        this.leaseTtlMs = leaseTtlMs;
        this.maxOpenLobbies = Math.max(1, maxOpenLobbies);
        this.lobbyTtlMs = Math.max(1_000L, lobbyTtlMs);
        this.clock = Objects.requireNonNull(clock, "clock is null");

        Gauge.builder(
                        "vtes.backend.lobbies.active",
                        lobbies,
                        map -> (double) map.values().stream()
                                .filter(lobby -> lobby.status == LobbyStatus.OPEN)
                                .count())
                .description("Number of open pre-game VTES lobbies on this backend")
                .register(meterRegistry);
        this.lobbiesCreatedCounter = meterRegistry.counter("vtes.backend.lobbies.created");
        this.lobbiesStartedCounter = meterRegistry.counter("vtes.backend.lobbies.started");
    }

    /**
     * Constructs a standalone {@link GameLobbyManager} for unit testing without Quarkus CDI.
     *
     * @param gameManager   live game manager, must not be null
     * @param clusterClient registry cluster client, must not be null
     * @param deckResolver  VDB deck resolver, must not be null
     * @param instanceId    backend instance ID, must not be null
     * @param leaseTtlMs    default registry lease TTL in milliseconds
     */
    public GameLobbyManager(
            GameManager gameManager,
            BackendClusterClient clusterClient,
            VdbDeckResolver deckResolver,
            String instanceId,
            long leaseTtlMs) {
        this(
                gameManager,
                clusterClient,
                deckResolver,
                new PreconstructedDeckCatalog(),
                new SimpleMeterRegistry(),
                instanceId,
                leaseTtlMs,
                DEFAULT_MAX_OPEN_LOBBIES,
                DEFAULT_LOBBY_TTL_MS,
                Clock.systemUTC());
    }

    /**
     * Creates a new open pre-game lobby, claims a registry lease on this backend, seats the host
     * player, and optionally imports the host's initial {@code vdb.im} deck link.
     *
     * @param request lobby creation request, must not be null
     * @return newly created {@link LobbyState}
     */
    public LobbyState createLobby(CreateLobbyRequest request) {
        Objects.requireNonNull(request, "request is null");
        evictExpiredOpenLobbies();
        VdbDeckResolver.ResolvedDeck hostDeck = request.hostDeckUrl() != null
                ? resolveDeck(request.hostDeckUrl(), request.deckValidator())
                : null;

        UUID gameId = request.gameId() != null ? request.gameId() : UUID.randomUUID();
        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        String prevPlayer = MDC.get(TraceHeaders.MDC_PLAYER_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.hostExternalId().toString());
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            if (lobbies.containsKey(gameId)) {
                throw new LobbyConflictException("Lobby " + gameId + " already exists");
            }
            if (activeLobbyCount() >= maxOpenLobbies) {
                throw new LobbyConflictException(
                        "Maximum number of open lobbies (" + maxOpenLobbies + ") reached");
            }
            GameRoute route = clusterClient.claimGame(gameId, instanceId, leaseTtlMs)
                    .orElseThrow(() -> new IllegalStateException("Failed to claim registry lease for lobby " + gameId));

            ManagedLobby lobby = new ManagedLobby(
                    gameId,
                    request.hostExternalId(),
                    request.gameMode(),
                    request.deckValidator(),
                    request.maxPlayers(),
                    route.backendInstanceId(),
                    route.backendBaseUrl(),
                    route.leaseEpoch(),
                    clock.millis());
            lobby.seats.add(new LobbySeat(request.hostExternalId(), request.hostName().trim(), true, hostDeck));
            lobbies.put(gameId, lobby);
            lobbiesCreatedCounter.increment();
            LOG.info("Created lobby game={} host={} mode={} validator={} maxPlayers={} leaseEpoch={}",
                    gameId, request.hostExternalId(), request.gameMode(), request.deckValidator(),
                    request.maxPlayers(), route.leaseEpoch());
            return lobby.toState();
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
            restoreMdc(TraceHeaders.MDC_PLAYER_ID, prevPlayer);
        }
    }

    /**
     * Returns all {@link LobbyStatus#OPEN} lobbies currently hosted on this backend, ordered by
     * lobby UUID.
     *
     * @return immutable list of open {@link LobbyState} snapshots
     */
    public List<LobbyState> listOpenLobbies() {
        evictExpiredOpenLobbies();
        List<LobbyState> open = new ArrayList<>();
        for (ManagedLobby candidate : lobbies.values()) {
            ReentrantLock lock = lockFor(candidate.gameId);
            lock.lock();
            try {
                if (candidate.status == LobbyStatus.OPEN) {
                    open.add(candidate.toState());
                }
            } finally {
                lock.unlock();
            }
        }
        open.sort(Comparator.comparing(state -> state.gameId().toString()));
        return List.copyOf(open);
    }

    /**
     * Returns the current state snapshot of the specified lobby.
     *
     * @param gameId target lobby UUID, must not be null
     * @return current {@link LobbyState}
     */
    public LobbyState getLobby(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            ManagedLobby lobby = requireLobby(gameId);
            if (lobby.status == LobbyStatus.OPEN) {
                renewLeaseSafe(lobby);
            }
            return lobby.toState();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Seats a joining player into an {@link LobbyStatus#OPEN} lobby (or refreshes an already seated
     * player's display name / optional deck link).
     *
     * @param gameId  target lobby UUID, must not be null
     * @param request join request payload, must not be null
     * @return updated {@link LobbyState}
     */
    public LobbyState joinLobby(UUID gameId, JoinLobbyRequest request) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(request, "request is null");

        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        String prevPlayer = MDC.get(TraceHeaders.MDC_PLAYER_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.playerExternalId().toString());
        ReentrantLock lock = lockFor(gameId);
        DeckValidatorType validatorType;
        lock.lock();
        try {
            validatorType = requireOpenLobby(gameId).deckValidator;
        } finally {
            lock.unlock();
        }
        VdbDeckResolver.ResolvedDeck deck = request.deckUrl() != null
                ? resolveDeck(request.deckUrl(), validatorType)
                : null;
        lock.lock();
        try {
            ManagedLobby lobby = requireOpenLobby(gameId);
            LobbySeat existing = lobby.findSeat(request.playerExternalId());
            if (existing != null) {
                existing.name = request.name().trim();
                if (deck != null) {
                    existing.deck = deck;
                }
            } else {
                if (lobby.seats.size() >= lobby.maxPlayers) {
                    throw new LobbyConflictException("Lobby " + gameId + " is full (" + lobby.maxPlayers + " players)");
                }
                lobby.seats.add(new LobbySeat(request.playerExternalId(), request.name().trim(), false, deck));
            }
            lobby.lastActivityMs = clock.millis();
            renewLeaseSafe(lobby);
            LOG.info("Player joined lobby game={} player={} seats={}/{}",
                    gameId, request.playerExternalId(), lobby.seats.size(), lobby.maxPlayers);
            return lobby.toState();
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
            restoreMdc(TraceHeaders.MDC_PLAYER_ID, prevPlayer);
        }
    }

    /**
     * Imports and validates a {@code vdb.im} deck link for a player already seated in the lobby.
     *
     * @param gameId  target lobby UUID, must not be null
     * @param request deck selection payload, must not be null
     * @return updated {@link LobbyState}
     */
    public LobbyState selectDeck(UUID gameId, SelectDeckRequest request) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(request, "request is null");

        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        String prevPlayer = MDC.get(TraceHeaders.MDC_PLAYER_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.playerExternalId().toString());
        ReentrantLock lock = lockFor(gameId);
        DeckValidatorType validatorType;
        lock.lock();
        try {
            validatorType = requireOpenLobby(gameId).deckValidator;
        } finally {
            lock.unlock();
        }
        VdbDeckResolver.ResolvedDeck deck = resolveDeck(request.deckUrl(), validatorType);
        lock.lock();
        try {
            ManagedLobby lobby = requireOpenLobby(gameId);
            LobbySeat seat = lobby.findSeat(request.playerExternalId());
            if (seat == null) {
                throw new IllegalArgumentException(
                        "Player " + request.playerExternalId() + " is not seated in lobby " + gameId);
            }
            seat.deck = deck;
            lobby.lastActivityMs = clock.millis();
            renewLeaseSafe(lobby);
            LOG.info("Selected deck in lobby game={} player={} deckName={} crypt={} library={}",
                    gameId, request.playerExternalId(), deck.name(), deck.cryptCount(), deck.libraryCount());
            return lobby.toState();
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
            restoreMdc(TraceHeaders.MDC_PLAYER_ID, prevPlayer);
        }
    }

    /**
     * Validates that the caller is the lobby host and every seated player has submitted a valid deck,
     * initializes the live match via {@link GameManager}, and transitions the lobby to
     * {@link LobbyStatus#STARTED}.
     *
     * @param gameId  target lobby UUID, must not be null
     * @param request start request identifying the host player, must not be null
     * @return started {@link LobbyState}
     */
    public LobbyState startLobby(UUID gameId, StartLobbyRequest request) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(request, "request is null");

        String prevGame = MDC.get(TraceHeaders.MDC_GAME_ID);
        String prevPlayer = MDC.get(TraceHeaders.MDC_PLAYER_ID);
        MDC.put(TraceHeaders.MDC_GAME_ID, gameId.toString());
        MDC.put(TraceHeaders.MDC_PLAYER_ID, request.hostExternalId().toString());
        ReentrantLock lock = lockFor(gameId);
        lock.lock();
        try {
            ManagedLobby lobby = requireOpenLobby(gameId);
            if (!lobby.hostExternalId.equals(request.hostExternalId())) {
                throw new LobbyForbiddenException("Only the lobby host can start lobby " + gameId);
            }
            if (lobby.seats.size() < 2) {
                throw new IllegalArgumentException("At least 2 players are required to start a game");
            }
            List<GameManager.SeatedDeck> seatedDecks = new ArrayList<>(lobby.seats.size());
            for (LobbySeat seat : lobby.seats) {
                if (seat.deck == null) {
                    throw new IllegalArgumentException(
                            "All seated players must choose a valid deck before starting (missing: " + seat.name + ")");
                }
                seatedDecks.add(new GameManager.SeatedDeck(seat.playerExternalId, seat.name, seat.deck.deck()));
            }

            gameManager.createGameFromLobby(
                    lobby.gameId,
                    lobby.leaseEpoch,
                    lobby.backendInstanceId,
                    lobby.backendBaseUrl,
                    mapGameMode(lobby.gameMode),
                    resolveValidator(lobby.deckValidator),
                    seatedDecks);
            lobby.status = LobbyStatus.STARTED;
            lobby.lastActivityMs = clock.millis();
            lobbiesStartedCounter.increment();
            LOG.info("Started lobby match game={} players={}", gameId, seatedDecks.size());
            return lobby.toState();
        } finally {
            lock.unlock();
            restoreMdc(TraceHeaders.MDC_GAME_ID, prevGame);
            restoreMdc(TraceHeaders.MDC_PLAYER_ID, prevPlayer);
        }
    }

    /**
     * Returns the count of {@link LobbyStatus#OPEN} lobbies currently hosted on this backend.
     *
     * @return open lobby count
     */
    public int activeLobbyCount() {
        return (int) lobbies.values().stream()
                .filter(lobby -> lobby.status == LobbyStatus.OPEN)
                .count();
    }

    /**
     * Clears all stored lobbies and locks (intended for tests).
     */
    public void clear() {
        lobbies.clear();
        lobbyLocks.clear();
    }

    /**
     * Lists all bundled preconstructed decks legal under the specified {@link DeckValidatorType}.
     *
     * @param validatorType target deck validator type, must not be null
     * @return immutable list of eligible preconstructed deck summaries
     */
    public List<GameLobby.PreconstructedDeckSummary> listPreconstructedDecks(DeckValidatorType validatorType) {
        Objects.requireNonNull(validatorType, "validatorType is null");
        return preconCatalog.listForValidator(validatorType, gameManager.environment().cards());
    }

    /**
     * Lists all bundled preconstructed decks regardless of format validator.
     *
     * @return immutable list of all bundled preconstructed deck summaries
     */
    public List<GameLobby.PreconstructedDeckSummary> listAllPreconstructedDecks() {
        return preconCatalog.listAll(gameManager.environment().cards());
    }

    private VdbDeckResolver.ResolvedDeck resolveDeck(String deckUrl, DeckValidatorType validatorType) {
        Environment env = gameManager.environment();
        DeckValidator validator = resolveValidator(validatorType);
        return preconCatalog.resolveByUrl(deckUrl, env.cards(), validator)
                .orElseGet(() -> deckResolver.resolveAndValidate(deckUrl, env.cards(), validator));
    }

    private static DeckValidator resolveValidator(DeckValidatorType validatorType) {
        return switch (validatorType) {
            case STANDARD -> StandardDeckValidator.standard();
            case TEACHING -> StandardDeckValidator.teaching();
            case TWO_PLAYER -> StandardDeckValidator.twoPlayer();
        };
    }

    private static net.vekn.vtes.enums.GameMode mapGameMode(GameMode gameMode) {
        return switch (gameMode) {
            case NORMAL -> net.vekn.vtes.enums.GameMode.NORMAL;
            case TWO_PLAYER -> net.vekn.vtes.enums.GameMode.TWO_PLAYER;
        };
    }

    private void evictExpiredOpenLobbies() {
        long now = clock.millis();
        for (ManagedLobby candidate : List.copyOf(lobbies.values())) {
            if (candidate.status != LobbyStatus.OPEN || now - candidate.lastActivityMs <= lobbyTtlMs) {
                continue;
            }
            ReentrantLock lock = lockFor(candidate.gameId);
            lock.lock();
            try {
                if (candidate.status == LobbyStatus.OPEN && now - candidate.lastActivityMs > lobbyTtlMs) {
                    if (lobbies.remove(candidate.gameId, candidate)) {
                        lobbyLocks.remove(candidate.gameId);
                        releaseGameSafe(candidate);
                        LOG.info("Evicted idle open lobby game={}", candidate.gameId);
                    }
                }
            } finally {
                lock.unlock();
            }
        }
    }

    private void releaseGameSafe(ManagedLobby lobby) {
        try {
            clusterClient.releaseGame(lobby.gameId, instanceId, lobby.leaseEpoch);
        } catch (RuntimeException e) {
            LOG.debug("Ignoring registry release failure for evicted lobby {}: {}",
                    lobby.gameId, e.getMessage());
        }
    }

    private void renewLeaseSafe(ManagedLobby lobby) {
        try {
            clusterClient.renewLease(
                    lobby.gameId,
                    new LeaseRenewalRequest(instanceId, lobby.leaseEpoch, leaseTtlMs));
        } catch (RuntimeException e) {
            LOG.debug("Ignoring lobby lease renewal failure for game {}: {}", lobby.gameId, e.getMessage());
        }
    }

    private ManagedLobby requireLobby(UUID gameId) {
        ManagedLobby lobby = lobbies.get(gameId);
        if (lobby == null) {
            throw new LobbyNotFoundException(gameId);
        }
        return lobby;
    }

    private ManagedLobby requireOpenLobby(UUID gameId) {
        ManagedLobby lobby = requireLobby(gameId);
        if (lobby.status != LobbyStatus.OPEN) {
            throw new LobbyConflictException("Lobby " + gameId + " has already started");
        }
        return lobby;
    }

    private ReentrantLock lockFor(UUID gameId) {
        return lobbyLocks.computeIfAbsent(gameId, ignored -> new ReentrantLock());
    }

    private static void restoreMdc(String key, String previousValue) {
        if (previousValue == null) {
            MDC.remove(key);
        } else {
            MDC.put(key, previousValue);
        }
    }
}
