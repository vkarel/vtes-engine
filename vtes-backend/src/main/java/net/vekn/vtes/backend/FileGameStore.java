package net.vekn.vtes.backend;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.Clock;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Disk-backed {@link GameStore} persisting serialized {@link StoredGameSnapshot} files per
 * {@code gameId} with per-game advisory file locks and atomic temp-file replacement so multiple
 * {@code vtes-backend} processes sharing a volume enforce monotonic lease fencing.
 */
public final class FileGameStore implements GameStore {

    private final Path directory;
    private final ObjectMapper objectMapper;
    private final Clock clock;
    private final ConcurrentHashMap<UUID, ReentrantLock> locks = new ConcurrentHashMap<>();

    /**
     * Creates a file-backed store rooted at {@code directory} using the UTC system clock.
     *
     * @param directory    directory in which snapshot files are persisted, must not be null
     * @param objectMapper Jackson mapper used to serialize snapshots, must not be null
     */
    public FileGameStore(Path directory, ObjectMapper objectMapper) {
        this(directory, objectMapper, Clock.systemUTC());
    }

    /**
     * Creates a file-backed store bound to a custom clock for deterministic unit testing.
     *
     * @param directory    directory in which snapshot files are persisted, must not be null
     * @param objectMapper Jackson mapper used to serialize snapshots, must not be null
     * @param clock        clock source for snapshot timestamps, must not be null
     */
    public FileGameStore(Path directory, ObjectMapper objectMapper, Clock clock) {
        this.directory = Objects.requireNonNull(directory, "directory is null");
        this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper is null");
        this.clock = Objects.requireNonNull(clock, "clock is null");
        try {
            Files.createDirectories(this.directory);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to create game store directory: " + this.directory, e);
        }
    }

    @FunctionalInterface
    private interface IoOperation<T> {
        T run() throws IOException;
    }

    @Override
    public Optional<StoredGameSnapshot> load(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        return withGameLock(gameId, "Failed to load snapshot for game " + gameId, () -> readSnapshot(gameId));
    }

    @Override
    public StoredGameSnapshot create(UUID gameId, long leaseEpoch, String stateJson) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(stateJson, "stateJson is null");
        return withGameLock(gameId, "Failed to create snapshot for game " + gameId, () -> {
            if (Files.exists(snapshotPath(gameId))) {
                throw new IllegalStateException("Game snapshot already exists: " + gameId);
            }
            StoredGameSnapshot initial = new StoredGameSnapshot(
                    gameId, leaseEpoch, 1L, stateJson, clock.millis());
            writeSnapshotAtomically(gameId, initial);
            return initial;
        });
    }

    @Override
    public StoredGameSnapshot save(UUID gameId, long leaseEpoch, long expectedVersion, String stateJson) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(stateJson, "stateJson is null");
        return withGameLock(gameId, "Failed to save snapshot for game " + gameId, () -> {
            StoredGameSnapshot existing = readSnapshot(gameId)
                    .orElseThrow(() -> new GameNotFoundException(gameId));
            if (leaseEpoch < existing.leaseEpoch()) {
                throw new StaleLeaseException(
                        "Fenced by newer leaseEpoch " + existing.leaseEpoch() + " (attempted " + leaseEpoch + ")");
            }
            if (expectedVersion != existing.version()) {
                throw new StaleLeaseException(
                        "Snapshot version mismatch: expected " + expectedVersion + " but found " + existing.version());
            }
            StoredGameSnapshot updated = new StoredGameSnapshot(
                    gameId,
                    leaseEpoch,
                    existing.version() + 1L,
                    stateJson,
                    clock.millis());
            writeSnapshotAtomically(gameId, updated);
            return updated;
        });
    }

    @Override
    public void delete(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        ReentrantLock localLock = locks.computeIfAbsent(gameId, ignored -> new ReentrantLock());
        localLock.lock();
        try {
            try (FileChannel channel = openLockChannel(gameId);
                    FileLock lock = channel.lock()) {
                if (lock.isValid()) {
                    Files.deleteIfExists(snapshotPath(gameId));
                }
            }
            Files.deleteIfExists(lockPath(gameId));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to delete snapshot for game " + gameId, e);
        } finally {
            localLock.unlock();
        }
    }

    private <T> T withGameLock(UUID gameId, String errorMessage, IoOperation<T> operation) {
        ReentrantLock localLock = locks.computeIfAbsent(gameId, ignored -> new ReentrantLock());
        localLock.lock();
        try (FileChannel channel = openLockChannel(gameId);
                FileLock lock = channel.lock()) {
            if (!lock.isValid()) {
                throw new IOException("Invalid file lock acquired for game " + gameId);
            }
            return operation.run();
        } catch (IOException e) {
            throw new UncheckedIOException(errorMessage, e);
        } finally {
            localLock.unlock();
        }
    }

    @Override
    public void clear() {
        try {
            Files.createDirectories(directory);
            try (Stream<Path> files = Files.list(directory)) {
                for (Path file : files.toList()) {
                    String name = file.getFileName().toString();
                    if (name.endsWith(".json") || name.endsWith(".lock") || name.contains(".json.tmp.")) {
                        Files.deleteIfExists(file);
                    }
                }
            }
            locks.clear();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to clear game store directory: " + directory, e);
        }
    }

    private Path snapshotPath(UUID gameId) {
        return directory.resolve(gameId + ".json");
    }

    private Path lockPath(UUID gameId) {
        return directory.resolve(gameId + ".lock");
    }

    private FileChannel openLockChannel(UUID gameId) throws IOException {
        Files.createDirectories(directory);
        return FileChannel.open(
                lockPath(gameId),
                StandardOpenOption.CREATE,
                StandardOpenOption.WRITE);
    }

    private Optional<StoredGameSnapshot> readSnapshot(UUID gameId) throws IOException {
        Path path = snapshotPath(gameId);
        if (!Files.exists(path)) {
            return Optional.empty();
        }
        return Optional.of(objectMapper.readValue(Files.readString(path), StoredGameSnapshot.class));
    }

    private void writeSnapshotAtomically(UUID gameId, StoredGameSnapshot snapshot) throws IOException {
        Path target = snapshotPath(gameId);
        Path temp = directory.resolve(gameId + ".json.tmp." + UUID.randomUUID());
        try {
            Files.writeString(temp, objectMapper.writeValueAsString(snapshot));
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException | RuntimeException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException suppressed) {
                e.addSuppressed(suppressed);
            }
            throw e;
        }
    }
}
