package net.vekn.vtes.registry;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import io.quarkus.runtime.ShutdownEvent;
import io.quarkus.runtime.StartupEvent;
import io.vertx.core.Vertx;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.*;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import java.time.Clock;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Thread-safe in-memory {@link RegistryStore} backed by {@link ConcurrentHashMap} atomic
 * updates, monotonic fencing epochs, periodic Vert.x timer eviction, and Micrometer gauges.
 */
@ApplicationScoped
public class InMemoryRegistryStore implements RegistryStore {

    private record BackendEntry(String instanceId, String baseUrl, int activeGames, long expiresAtEpochMs) {
    }

    private record FrontendEntry(String instanceId, String baseUrl, long expiresAtEpochMs) {
    }

    private final Clock clock;
    private final Vertx vertx;
    private final long sweepIntervalMs;
    private final ConcurrentHashMap<String, BackendEntry> backends = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, FrontendEntry> frontends = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, PlayerRoute> playerRoutes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, GameRoute> gameRoutes = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<UUID, AtomicLong> gameEpochs = new ConcurrentHashMap<>();
    private Long timerId;

    /**
     * Creates the CDI-managed registry store wired with UTC system clock, periodic sweep timer,
     * and Micrometer registry gauges.
     *
     * @param vertx           Vert.x instance for scheduling expiration sweeps
     * @param meterRegistry   Micrometer meter registry, must not be null
     * @param sweepIntervalMs interval in milliseconds between background eviction passes
     */
    @Inject
    public InMemoryRegistryStore(
            Vertx vertx,
            MeterRegistry meterRegistry,
            @ConfigProperty(name = "vtes.registry.sweep-interval-ms", defaultValue = "5000") long sweepIntervalMs) {
        this(Clock.systemUTC(), vertx, meterRegistry, sweepIntervalMs);
    }

    /**
     * Creates an isolated registry store bound to a custom {@link Clock} for unit testing without
     * starting a Vert.x container.
     *
     * @param clock clock source used for TTL and expiration checks, must not be null
     */
    public InMemoryRegistryStore(Clock clock) {
        this(clock, null, new SimpleMeterRegistry(), 0L);
    }

    private InMemoryRegistryStore(Clock clock, Vertx vertx, MeterRegistry meterRegistry, long sweepIntervalMs) {
        this.clock = Objects.requireNonNull(clock, "clock is null");
        this.vertx = vertx;
        Objects.requireNonNull(meterRegistry, "meterRegistry is null");
        this.sweepIntervalMs = sweepIntervalMs;

        Gauge.builder("vtes.registry.backends.active", backends, ConcurrentHashMap::size)
                .description("Number of registered healthy backend instances")
                .register(meterRegistry);
        Gauge.builder("vtes.registry.frontends.active", frontends, ConcurrentHashMap::size)
                .description("Number of registered healthy frontend instances")
                .register(meterRegistry);
        Gauge.builder("vtes.registry.players.active", playerRoutes, ConcurrentHashMap::size)
                .description("Number of active player WebSocket routes")
                .register(meterRegistry);
        Gauge.builder("vtes.registry.games.active", gameRoutes, ConcurrentHashMap::size)
                .description("Number of active leased game routes")
                .register(meterRegistry);
    }

    /**
     * Starts periodic expiration sweeps when running inside Quarkus.
     *
     * @param event Quarkus startup event
     */
    void onStart(@Observes StartupEvent event) {
        if (vertx != null && sweepIntervalMs > 0L) {
            timerId = vertx.setPeriodic(sweepIntervalMs, id -> evictExpired());
        }
    }

    /**
     * Cancels the periodic expiration timer during Quarkus shutdown.
     *
     * @param event Quarkus shutdown event
     */
    void onStop(@Observes ShutdownEvent event) {
        if (vertx != null && timerId != null) {
            vertx.cancelTimer(timerId);
            timerId = null;
        }
    }

    @Override
    public void registerBackend(BackendInstanceRegistration registration) {
        Objects.requireNonNull(registration, "registration is null");
        long expiresAt = clock.millis() + registration.leaseTtlMs();
        backends.put(
                registration.instanceId(),
                new BackendEntry(
                        registration.instanceId(),
                        registration.baseUrl(),
                        registration.activeGames(),
                        expiresAt));
    }

    @Override
    public void unregisterBackend(String instanceId) {
        requireNonBlank(instanceId, "instanceId");
        backends.remove(instanceId);
        gameRoutes.entrySet().removeIf(entry -> instanceId.equals(entry.getValue().backendInstanceId()));
    }

    @Override
    public List<BackendInstanceRegistration> listBackends() {
        long now = clock.millis();
        return backends.values().stream()
                .filter(entry -> entry.expiresAtEpochMs() > now)
                .sorted(Comparator.comparing(BackendEntry::instanceId))
                .map(entry -> new BackendInstanceRegistration(
                        entry.instanceId(),
                        entry.baseUrl(),
                        entry.activeGames(),
                        Math.max(1L, entry.expiresAtEpochMs() - now)))
                .toList();
    }

    @Override
    public void registerFrontend(FrontendInstanceRegistration registration) {
        Objects.requireNonNull(registration, "registration is null");
        long expiresAt = clock.millis() + registration.heartbeatTtlMs();
        frontends.put(
                registration.instanceId(),
                new FrontendEntry(registration.instanceId(), registration.baseUrl(), expiresAt));
    }

    @Override
    public void unregisterFrontend(String instanceId) {
        requireNonBlank(instanceId, "instanceId");
        frontends.remove(instanceId);
        playerRoutes.entrySet().removeIf(entry -> instanceId.equals(entry.getValue().frontendInstanceId()));
    }

    @Override
    public PlayerRegistrationResponse registerPlayer(PlayerRegistrationRequest request) {
        Objects.requireNonNull(request, "request is null");
        long now = clock.millis();
        long expiresAt = now + request.ttlMs();
        AtomicReference<PlayerRoute> supersededRef = new AtomicReference<>();

        PlayerRoute authoritative = playerRoutes.compute(request.playerExternalId(), (id, existing) -> {
            if (existing != null && existing.expiresAtEpochMs() > now
                    && existing.connectionEpoch() > request.connectionEpoch()) {
                return existing;
            }
            if (existing != null && existing.expiresAtEpochMs() > now
                    && (!existing.frontendInstanceId().equals(request.frontendInstanceId())
                    || existing.connectionEpoch() < request.connectionEpoch())) {
                supersededRef.set(existing);
            }
            return new PlayerRoute(
                    request.playerExternalId(),
                    request.frontendInstanceId(),
                    request.frontendBaseUrl(),
                    request.connectionEpoch(),
                    expiresAt,
                    request.deliveryKey());
        });
        return new PlayerRegistrationResponse(authoritative, supersededRef.get());
    }

    @Override
    public DeletionResult unregisterPlayer(UUID playerExternalId, long connectionEpoch) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        long now = clock.millis();
        AtomicReference<DeletionResult> resultRef = new AtomicReference<>(DeletionResult.NOT_FOUND);

        playerRoutes.computeIfPresent(playerExternalId, (id, existing) -> {
            if (existing.expiresAtEpochMs() <= now) {
                resultRef.set(DeletionResult.NOT_FOUND);
                return null;
            }
            if (existing.connectionEpoch() != connectionEpoch) {
                resultRef.set(DeletionResult.CONFLICT);
                return existing;
            }
            resultRef.set(DeletionResult.DELETED);
            return null;
        });
        return resultRef.get();
    }

    @Override
    public Optional<PlayerRoute> findPlayer(UUID playerExternalId) {
        Objects.requireNonNull(playerExternalId, "playerExternalId is null");
        long now = clock.millis();
        PlayerRoute route = playerRoutes.computeIfPresent(playerExternalId, (id, existing) -> {
            if (existing.expiresAtEpochMs() <= now) {
                return null;
            }
            return existing;
        });
        return Optional.ofNullable(route);
    }

    @Override
    public Optional<GameRoute> findGame(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        long now = clock.millis();
        GameRoute route = gameRoutes.computeIfPresent(gameId, (id, existing) ->
                isGameRouteLive(existing, now) ? existing : null);
        return Optional.ofNullable(route);
    }

    @Override
    public Optional<GameRoute> claimGame(ClaimGameRequest request, long defaultLeaseTtlMs) {
        Objects.requireNonNull(request, "request is null");
        if (defaultLeaseTtlMs <= 0L && request.leaseTtlMs() <= 0L) {
            throw new IllegalArgumentException("defaultLeaseTtlMs must be > 0");
        }
        long now = clock.millis();
        long ttl = request.leaseTtlMs() > 0L ? request.leaseTtlMs() : defaultLeaseTtlMs;

        GameRoute assigned = gameRoutes.compute(request.gameId(), (id, existing) -> {
            String failedBackendId = request.failedBackendId();
            if (existing != null && isGameRouteLive(existing, now)) {
                boolean reportedFailed = failedBackendId != null
                        && existing.backendInstanceId().equals(failedBackendId);
                if (!reportedFailed) {
                    return existing;
                }
                BackendEntry replacement = selectBackend(request.preferredBackendId(), failedBackendId, now);
                if (replacement == null) {
                    return existing;
                }
                long nextEpoch = gameEpochs
                        .computeIfAbsent(request.gameId(), ignored -> new AtomicLong(0L))
                        .incrementAndGet();
                return new GameRoute(
                        request.gameId(),
                        replacement.instanceId(),
                        replacement.baseUrl(),
                        nextEpoch,
                        now + ttl);
            }
            BackendEntry chosen = selectBackend(request.preferredBackendId(), failedBackendId, now);
            if (chosen == null && failedBackendId != null) {
                chosen = selectBackend(request.preferredBackendId(), null, now);
            }
            if (chosen == null) {
                return null;
            }
            long nextEpoch = gameEpochs
                    .computeIfAbsent(request.gameId(), ignored -> new AtomicLong(0L))
                    .incrementAndGet();
            return new GameRoute(
                    request.gameId(),
                    chosen.instanceId(),
                    chosen.baseUrl(),
                    nextEpoch,
                    now + ttl);
        });
        return Optional.ofNullable(assigned);
    }

    @Override
    public LeaseRenewalResult renewGameLease(UUID gameId, LeaseRenewalRequest request) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(request, "request is null");
        long now = clock.millis();
        AtomicReference<LeaseRenewalResult> resultRef = new AtomicReference<>(
                new LeaseRenewalResult(LeaseRenewalResult.Status.NOT_FOUND, null));

        gameRoutes.computeIfPresent(gameId, (id, existing) -> {
            if (existing.expiresAtEpochMs() <= now) {
                resultRef.set(new LeaseRenewalResult(LeaseRenewalResult.Status.NOT_FOUND, null));
                return null;
            }
            if (!existing.backendInstanceId().equals(request.backendInstanceId())
                    || existing.leaseEpoch() != request.leaseEpoch()) {
                resultRef.set(new LeaseRenewalResult(LeaseRenewalResult.Status.CONFLICT, existing));
                return existing;
            }
            GameRoute updated = new GameRoute(
                    gameId,
                    existing.backendInstanceId(),
                    existing.backendBaseUrl(),
                    existing.leaseEpoch(),
                    now + request.leaseTtlMs());
            resultRef.set(new LeaseRenewalResult(LeaseRenewalResult.Status.RENEWED, updated));
            return updated;
        });
        return resultRef.get();
    }

    @Override
    public DeletionResult releaseGame(UUID gameId, String backendInstanceId, long leaseEpoch) {
        Objects.requireNonNull(gameId, "gameId is null");
        requireNonBlank(backendInstanceId, "backendInstanceId");
        long now = clock.millis();
        AtomicReference<DeletionResult> resultRef = new AtomicReference<>(DeletionResult.NOT_FOUND);

        gameRoutes.computeIfPresent(gameId, (id, existing) -> {
            if (existing.expiresAtEpochMs() <= now) {
                resultRef.set(DeletionResult.NOT_FOUND);
                return null;
            }
            if (!existing.backendInstanceId().equals(backendInstanceId)
                    || existing.leaseEpoch() != leaseEpoch) {
                resultRef.set(DeletionResult.CONFLICT);
                return existing;
            }
            resultRef.set(DeletionResult.DELETED);
            return null;
        });
        return resultRef.get();
    }

    @Override
    public void evictExpired() {
        long now = clock.millis();
        backends.entrySet().removeIf(entry -> entry.getValue().expiresAtEpochMs() <= now);
        frontends.entrySet().removeIf(entry -> entry.getValue().expiresAtEpochMs() <= now);
        playerRoutes.entrySet().removeIf(entry -> entry.getValue().expiresAtEpochMs() <= now);
        gameRoutes.entrySet().removeIf(entry -> !isGameRouteLive(entry.getValue(), now));
    }

    @Override
    public void clear() {
        backends.clear();
        frontends.clear();
        playerRoutes.clear();
        gameRoutes.clear();
        gameEpochs.clear();
    }

    private boolean isGameRouteLive(GameRoute route, long now) {
        if (route.expiresAtEpochMs() <= now) {
            return false;
        }
        BackendEntry backend = backends.get(route.backendInstanceId());
        return backend != null && backend.expiresAtEpochMs() > now;
    }

    private BackendEntry selectBackend(String preferredBackendId, String excludedBackendId, long now) {
        if (preferredBackendId != null && !preferredBackendId.equals(excludedBackendId)) {
            BackendEntry preferred = backends.get(preferredBackendId);
            if (preferred != null && preferred.expiresAtEpochMs() > now) {
                return preferred;
            }
        }
        return backends.values().stream()
                .filter(entry -> entry.expiresAtEpochMs() > now)
                .filter(entry -> excludedBackendId == null || !entry.instanceId().equals(excludedBackendId))
                .min(Comparator.comparingInt(BackendEntry::activeGames)
                        .thenComparing(BackendEntry::instanceId))
                .orElse(null);
    }

    private static void requireNonBlank(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName + " is null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is blank");
        }
    }
}
