package net.vekn.vtes.registry;

import net.vekn.vtes.protocol.GameSnapshot;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Persistence contract for serialized VTES game snapshots stored by {@code vtes-registry} with
 * monotonic fencing lease epochs and optimistic snapshot versioning.
 */
public interface GameSnapshotStore {

    /**
     * Thrown when creating a snapshot for a {@code gameId} that already exists in storage.
     */
    final class SnapshotAlreadyExistsException extends RuntimeException {
        /**
         * Creates a duplicate-snapshot exception for the specified game UUID.
         *
         * @param gameId duplicate game UUID
         */
        public SnapshotAlreadyExistsException(UUID gameId) {
            super("Game snapshot already exists: " + gameId);
        }
    }

    /**
     * Thrown when updating a snapshot that does not exist in storage.
     */
    final class SnapshotNotFoundException extends RuntimeException {
        /**
         * Creates a missing-snapshot exception for the specified game UUID.
         *
         * @param gameId missing game UUID
         */
        public SnapshotNotFoundException(UUID gameId) {
            super("Game snapshot not found: " + gameId);
        }
    }

    /**
     * Thrown when a save attempt uses an outdated fencing lease epoch or stale snapshot version.
     */
    final class StaleLeaseException extends RuntimeException {
        /**
         * Creates a stale-lease exception with diagnostic details.
         *
         * @param message explanation of the fencing or version conflict
         */
        public StaleLeaseException(String message) {
            super(message);
        }
    }

    /**
     * Loads the latest persisted snapshot for {@code gameId}, if present.
     *
     * @param gameId target game UUID, must not be null
     * @return optional stored game snapshot
     */
    Optional<GameSnapshot.Snapshot> load(UUID gameId);

    /**
     * Atomically creates the initial version {@code 1} snapshot for a newly initialized game.
     *
     * @param gameId     target game UUID, must not be null
     * @param leaseEpoch owning backend's fencing epoch ({@code >= 1})
     * @param stateJson  serialized JSON snapshot, must not be null or blank
     * @return the persisted initial snapshot
     * @throws SnapshotAlreadyExistsException if a snapshot already exists for {@code gameId}
     */
    default GameSnapshot.Snapshot create(UUID gameId, long leaseEpoch, String stateJson) {
        return create(gameId, leaseEpoch, stateJson, null);
    }

    /**
     * Atomically creates the initial version {@code 1} snapshot and optional indexed match metadata.
     *
     * @param gameId     target game UUID, must not be null
     * @param leaseEpoch owning backend's fencing epoch ({@code >= 1})
     * @param stateJson  serialized JSON snapshot, must not be null or blank
     * @param metadata   optional match summary metadata and seated participants
     * @return the persisted initial snapshot
     * @throws SnapshotAlreadyExistsException if a snapshot already exists for {@code gameId}
     */
    GameSnapshot.Snapshot create(UUID gameId, long leaseEpoch, String stateJson, GameSnapshot.Metadata metadata);

    /**
     * Atomically updates an existing snapshot while verifying both {@code leaseEpoch >= storedEpoch}
     * and {@code expectedVersion == storedVersion}.
     *
     * @param gameId          target game UUID, must not be null
     * @param leaseEpoch      caller's active fencing lease epoch ({@code >= 1})
     * @param expectedVersion expected currently stored snapshot version ({@code >= 1})
     * @param stateJson       updated serialized JSON snapshot, must not be null or blank
     * @return updated snapshot with incremented version
     * @throws SnapshotNotFoundException if no snapshot exists for {@code gameId}
     * @throws StaleLeaseException       if a newer lease epoch or unexpected version exists
     */
    default GameSnapshot.Snapshot save(UUID gameId, long leaseEpoch, long expectedVersion, String stateJson) {
        return save(gameId, leaseEpoch, expectedVersion, stateJson, null);
    }

    /**
     * Atomically updates an existing snapshot and optional indexed match metadata while verifying
     * both {@code leaseEpoch >= storedEpoch} and {@code expectedVersion == storedVersion}.
     *
     * @param gameId          target game UUID, must not be null
     * @param leaseEpoch      caller's active fencing lease epoch ({@code >= 1})
     * @param expectedVersion expected currently stored snapshot version ({@code >= 1})
     * @param stateJson       updated serialized JSON snapshot, must not be null or blank
     * @param metadata        optional updated match metadata and participant states
     * @return updated snapshot with incremented version
     * @throws SnapshotNotFoundException if no snapshot exists for {@code gameId}
     * @throws StaleLeaseException       if a newer lease epoch or unexpected version exists
     */
    GameSnapshot.Snapshot save(
            UUID gameId, long leaseEpoch, long expectedVersion, String stateJson, GameSnapshot.Metadata metadata);

    /**
     * Removes any stored snapshot for {@code gameId}.
     *
     * @param gameId target game UUID, must not be null
     */
    void delete(UUID gameId);

    /**
     * Lists metadata summaries for all stored game snapshots ordered by most recently updated first.
     *
     * @return immutable list of snapshot summaries
     */
    List<GameSnapshot.Summary> listSummaries();

    /**
     * Lists active (non-finished) persisted matches in which {@code playerId} is seated, ordered
     * by most recently updated first.
     *
     * @param playerId canonical external player UUID, must not be null
     * @return immutable list of active game summaries
     */
    List<GameSnapshot.ActiveGameSummary> listActiveGamesForPlayer(UUID playerId);

    /**
     * Removes all stored snapshots (intended for tests).
     */
    void clear();
}
