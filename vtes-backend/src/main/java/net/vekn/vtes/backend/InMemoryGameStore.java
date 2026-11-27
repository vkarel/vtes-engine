package net.vekn.vtes.backend;

import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.enterprise.context.ApplicationScoped;

/**
 * Thread-safe in-memory {@link GameStore} enforcing atomic initial creation, optimistic snapshot
 * versioning, and monotonic lease epoch fencing.
 */
@ApplicationScoped
public class InMemoryGameStore implements GameStore {

    private final Clock clock;
    private final ConcurrentHashMap<UUID, StoredGameSnapshot> snapshots = new ConcurrentHashMap<>();

    /**
     * Creates a CDI-managed in-memory store using the UTC system clock.
     */
    public InMemoryGameStore() {
        this(Clock.systemUTC());
    }

    /**
     * Creates an in-memory store bound to a custom clock for deterministic unit testing.
     *
     * @param clock clock source for snapshot timestamps, must not be null
     */
    public InMemoryGameStore(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock is null");
    }

    @Override
    public Optional<StoredGameSnapshot> load(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        return Optional.ofNullable(snapshots.get(gameId));
    }

    @Override
    public StoredGameSnapshot create(UUID gameId, long leaseEpoch, String stateJson) {
        Objects.requireNonNull(gameId, "gameId is null");
        StoredGameSnapshot initial = new StoredGameSnapshot(
                gameId, leaseEpoch, 1L, stateJson, clock.millis());
        StoredGameSnapshot existing = snapshots.putIfAbsent(gameId, initial);
        if (existing != null) {
            throw new IllegalStateException("Game snapshot already exists: " + gameId);
        }
        return initial;
    }

    @Override
    public StoredGameSnapshot save(UUID gameId, long leaseEpoch, long expectedVersion, String stateJson) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(stateJson, "stateJson is null");
        AtomicReference<RuntimeException> errorRef = new AtomicReference<>();

        StoredGameSnapshot updated = snapshots.compute(gameId, (id, existing) -> {
            if (existing == null) {
                errorRef.set(new GameNotFoundException(gameId));
                return null;
            }
            if (leaseEpoch < existing.leaseEpoch()) {
                errorRef.set(new StaleLeaseException(
                        "Fenced by newer leaseEpoch " + existing.leaseEpoch() + " (attempted " + leaseEpoch + ")"));
                return existing;
            }
            if (expectedVersion != existing.version()) {
                errorRef.set(new StaleLeaseException(
                        "Snapshot version mismatch: expected " + expectedVersion + " but found " + existing.version()));
                return existing;
            }
            return new StoredGameSnapshot(
                    gameId,
                    leaseEpoch,
                    existing.version() + 1L,
                    stateJson,
                    clock.millis());
        });

        RuntimeException error = errorRef.get();
        if (error != null) {
            throw error;
        }
        return updated;
    }

    @Override
    public void delete(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        snapshots.remove(gameId);
    }

    @Override
    public void clear() {
        snapshots.clear();
    }
}
