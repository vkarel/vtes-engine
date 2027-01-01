package net.vekn.vtes.backend;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistence contract for serialized {@code Game} snapshots with monotonic fencing lease epochs
 * and optimistic snapshot versioning.
 */
public interface GameStore {

    /**
     * Persisted snapshot entry for one VTES match.
     *
     * @param gameId           unique game UUID, must not be null
     * @param leaseEpoch       highest fencing lease epoch that wrote this snapshot ({@code >= 1})
     * @param version          monotonic 1-based snapshot revision ({@code >= 1})
     * @param stateJson        full serialized JSON array from {@code Game.toJson()}, must not be null or blank
     * @param updatedAtEpochMs UTC millisecond timestamp when written ({@code >= 0})
     */
    record StoredGameSnapshot(
            UUID gameId,
            long leaseEpoch,
            long version,
            String stateJson,
            long updatedAtEpochMs) {

        /**
         * Validates snapshot identity, monotonic counters, and JSON payload.
         */
        public StoredGameSnapshot {
            Objects.requireNonNull(gameId, "gameId is null");
            if (leaseEpoch < 1L) {
                throw new IllegalArgumentException("leaseEpoch must be >= 1, got: " + leaseEpoch);
            }
            if (version < 1L) {
                throw new IllegalArgumentException("version must be >= 1, got: " + version);
            }
            Objects.requireNonNull(stateJson, "stateJson is null");
            if (stateJson.isBlank()) {
                throw new IllegalArgumentException("stateJson is blank");
            }
            if (updatedAtEpochMs < 0L) {
                throw new IllegalArgumentException("updatedAtEpochMs must be >= 0, got: " + updatedAtEpochMs);
            }
        }
    }

    /**
     * Thrown when a backend attempts to save a game under an outdated fencing epoch or stale
     * snapshot version, preventing split-brain state overwrites.
     */
    final class StaleLeaseException extends RuntimeException {
        /**
         * Creates a stale-lease exception with diagnostic message.
         *
         * @param message explanation of the epoch or version conflict
         */
        public StaleLeaseException(String message) {
            super(message);
        }
    }

    /**
     * Thrown when an operation references a game snapshot that does not exist in {@link GameStore}.
     */
    final class GameNotFoundException extends RuntimeException {
        /**
         * Creates a missing-game exception for the specified game UUID.
         *
         * @param gameId missing game UUID
         */
        public GameNotFoundException(UUID gameId) {
            super("Game snapshot not found: " + gameId);
        }
    }

    /**
     * Loads the latest persisted snapshot for {@code gameId}, if present.
     *
     * @param gameId target game UUID, must not be null
     * @return optional stored game snapshot
     */
    Optional<StoredGameSnapshot> load(UUID gameId);

    /**
     * Atomically creates the initial version {@code 1} snapshot for a newly initialized game.
     *
     * @param gameId     target game UUID, must not be null
     * @param leaseEpoch owning backend's fencing epoch ({@code >= 1})
     * @param stateJson  serialized JSON snapshot, must not be null or blank
     * @return the persisted initial snapshot
     * @throws IllegalStateException if a snapshot already exists for {@code gameId}
     */
    StoredGameSnapshot create(UUID gameId, long leaseEpoch, String stateJson);

    /**
     * Atomically creates the initial version {@code 1} snapshot together with optional indexed
     * match metadata (name, round, phase, participants).
     *
     * @param gameId     target game UUID, must not be null
     * @param leaseEpoch owning backend's fencing epoch ({@code >= 1})
     * @param stateJson  serialized JSON snapshot, must not be null or blank
     * @param metadata   optional indexed match metadata for reconnect discovery
     * @return the persisted initial snapshot
     */
    default StoredGameSnapshot create(
            UUID gameId, long leaseEpoch, String stateJson, net.vekn.vtes.protocol.GameSnapshot.Metadata metadata) {
        return create(gameId, leaseEpoch, stateJson);
    }

    /**
     * Atomically updates an existing snapshot while verifying both {@code leaseEpoch >= storedEpoch}
     * and {@code expectedVersion == storedVersion}.
     *
     * @param gameId          target game UUID, must not be null
     * @param leaseEpoch      caller's active fencing lease epoch ({@code >= 1})
     * @param expectedVersion expected current snapshot version ({@code >= 1})
     * @param stateJson       updated serialized JSON snapshot, must not be null or blank
     * @return updated snapshot with incremented version
     * @throws GameNotFoundException if no snapshot exists for {@code gameId}
     * @throws StaleLeaseException   if a newer lease epoch or unexpected version exists
     */
    StoredGameSnapshot save(UUID gameId, long leaseEpoch, long expectedVersion, String stateJson);

    /**
     * Atomically updates an existing snapshot together with optional indexed match metadata.
     *
     * @param gameId          target game UUID, must not be null
     * @param leaseEpoch      caller's active fencing lease epoch ({@code >= 1})
     * @param expectedVersion expected current snapshot version ({@code >= 1})
     * @param stateJson       updated serialized JSON snapshot, must not be null or blank
     * @param metadata        optional indexed match metadata for reconnect discovery
     * @return updated snapshot with incremented version
     */
    default StoredGameSnapshot save(
            UUID gameId,
            long leaseEpoch,
            long expectedVersion,
            String stateJson,
            net.vekn.vtes.protocol.GameSnapshot.Metadata metadata) {
        return save(gameId, leaseEpoch, expectedVersion, stateJson);
    }

    /**
     * Removes any stored snapshot for {@code gameId}.
     *
     * @param gameId target game UUID, must not be null
     */
    void delete(UUID gameId);

    /**
     * Removes all stored snapshots (intended for tests).
     */
    void clear();
}
