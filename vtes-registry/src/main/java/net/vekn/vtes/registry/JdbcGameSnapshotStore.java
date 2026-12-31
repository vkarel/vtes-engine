package net.vekn.vtes.registry;

import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.GameSnapshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * JDBC-backed {@link GameSnapshotStore} persisting VTES game snapshots into PostgreSQL (using
 * {@code JSONB}) or H2 (using {@code CLOB} in tests) against the Liquibase-managed
 * {@code game_snapshots} schema with database-enforced lease-epoch and optimistic version fencing.
 */
@ApplicationScoped
public class JdbcGameSnapshotStore implements GameSnapshotStore {
    private static final Logger LOG = LoggerFactory.getLogger(JdbcGameSnapshotStore.class);
    private static final String SQLSTATE_UNIQUE_VIOLATION = "23505";

    private final DataSource dataSource;
    private final Clock clock;
    private volatile boolean postgresDialect;
    private volatile boolean dialectDetected;

    /**
     * Constructs a CDI-managed JDBC snapshot store using the UTC system clock.
     *
     * @param dataSource Agroal datasource configured by Quarkus, must not be null
     */
    @Inject
    public JdbcGameSnapshotStore(DataSource dataSource) {
        this(dataSource, Clock.systemUTC());
    }

    JdbcGameSnapshotStore(DataSource dataSource, Clock clock) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource is null");
        this.clock = Objects.requireNonNull(clock, "clock is null");
    }

    /**
     * Detects the active JDBC database dialect on startup (PostgreSQL vs H2).
     */
    @PostConstruct
    void initDialect() {
        ensureDialect();
    }

    private void ensureDialect() {
        if (dialectDetected) {
            return;
        }
        synchronized (this) {
            if (dialectDetected) {
                return;
            }
            try (Connection conn = dataSource.getConnection()) {
                String product = conn.getMetaData().getDatabaseProductName();
                boolean isPg = product != null && product.toLowerCase(Locale.ROOT).contains("postgres");
                this.postgresDialect = isPg;
                this.dialectDetected = true;
                LOG.info("Configured JdbcGameSnapshotStore dialect={}", isPg ? "postgresql" : product);
            } catch (SQLException e) {
                throw new IllegalStateException("Failed to inspect database metadata for game_snapshots", e);
            }
        }
    }

    @Override
    public Optional<GameSnapshot.Snapshot> load(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        ensureDialect();
        String sql = postgresDialect
                ? "SELECT game_id, lease_epoch, version, state_json::text, updated_at_epoch_ms "
                  + "FROM game_snapshots WHERE game_id = ?"
                : "SELECT game_id, lease_epoch, version, state_json, updated_at_epoch_ms "
                  + "FROM game_snapshots WHERE game_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameId.toString());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new GameSnapshot.Snapshot(
                        UUID.fromString(rs.getString(1)),
                        rs.getLong(2),
                        rs.getLong(3),
                        rs.getString(4),
                        rs.getLong(5)));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load snapshot for game " + gameId, e);
        }
    }

    @Override
    public GameSnapshot.Snapshot create(UUID gameId, long leaseEpoch, String stateJson) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(stateJson, "stateJson is null");
        if (leaseEpoch < 1L) {
            throw new IllegalArgumentException("leaseEpoch must be >= 1, got: " + leaseEpoch);
        }
        if (stateJson.isBlank()) {
            throw new IllegalArgumentException("stateJson is blank");
        }
        ensureDialect();
        long now = clock.millis();
        String valueExpr = postgresDialect ? "CAST(? AS jsonb)" : "?";
        String sql = "INSERT INTO game_snapshots (game_id, lease_epoch, version, state_json, updated_at_epoch_ms) "
                + "VALUES (?, ?, ?, " + valueExpr + ", ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, gameId.toString());
            ps.setLong(2, leaseEpoch);
            ps.setLong(3, 1L);
            ps.setString(4, stateJson);
            ps.setLong(5, now);
            ps.executeUpdate();
            return new GameSnapshot.Snapshot(gameId, leaseEpoch, 1L, stateJson, now);
        } catch (SQLException e) {
            if (SQLSTATE_UNIQUE_VIOLATION.equals(e.getSQLState())) {
                throw new SnapshotAlreadyExistsException(gameId);
            }
            throw new IllegalStateException("Failed to create snapshot for game " + gameId, e);
        }
    }

    @Override
    public GameSnapshot.Snapshot save(UUID gameId, long leaseEpoch, long expectedVersion, String stateJson) {
        Objects.requireNonNull(gameId, "gameId is null");
        Objects.requireNonNull(stateJson, "stateJson is null");
        if (leaseEpoch < 1L) {
            throw new IllegalArgumentException("leaseEpoch must be >= 1, got: " + leaseEpoch);
        }
        if (expectedVersion < 1L) {
            throw new IllegalArgumentException("expectedVersion must be >= 1, got: " + expectedVersion);
        }
        if (stateJson.isBlank()) {
            throw new IllegalArgumentException("stateJson is blank");
        }
        ensureDialect();
        long now = clock.millis();
        long nextVersion = expectedVersion + 1L;
        String valueExpr = postgresDialect ? "CAST(? AS jsonb)" : "?";
        String updateSql = "UPDATE game_snapshots "
                + "SET lease_epoch = ?, version = ?, state_json = " + valueExpr + ", updated_at_epoch_ms = ? "
                + "WHERE game_id = ? AND lease_epoch <= ? AND version = ?";
        try (Connection conn = dataSource.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setLong(1, leaseEpoch);
                ps.setLong(2, nextVersion);
                ps.setString(3, stateJson);
                ps.setLong(4, now);
                ps.setString(5, gameId.toString());
                ps.setLong(6, leaseEpoch);
                ps.setLong(7, expectedVersion);
                int updated = ps.executeUpdate();
                if (updated == 1) {
                    return new GameSnapshot.Snapshot(gameId, leaseEpoch, nextVersion, stateJson, now);
                }
            }
            // Differentiate missing row from lease-epoch / version conflict
            String inspectSql = "SELECT lease_epoch, version FROM game_snapshots WHERE game_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(inspectSql)) {
                ps.setString(1, gameId.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SnapshotNotFoundException(gameId);
                    }
                    long storedEpoch = rs.getLong(1);
                    long storedVersion = rs.getLong(2);
                    if (leaseEpoch < storedEpoch) {
                        throw new StaleLeaseException(
                                "Fenced by newer leaseEpoch " + storedEpoch + " (attempted " + leaseEpoch + ")");
                    }
                    throw new StaleLeaseException(
                            "Snapshot version mismatch: expected " + expectedVersion
                                    + " but found " + storedVersion);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save snapshot for game " + gameId, e);
        }
    }

    @Override
    public void delete(UUID gameId) {
        Objects.requireNonNull(gameId, "gameId is null");
        ensureDialect();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM game_snapshots WHERE game_id = ?")) {
            ps.setString(1, gameId.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete snapshot for game " + gameId, e);
        }
    }

    @Override
    public List<GameSnapshot.Summary> listSummaries() {
        ensureDialect();
        String sql = "SELECT game_id, lease_epoch, version, updated_at_epoch_ms "
                + "FROM game_snapshots ORDER BY updated_at_epoch_ms DESC, game_id ASC";
        List<GameSnapshot.Summary> summaries = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                summaries.add(new GameSnapshot.Summary(
                        UUID.fromString(rs.getString(1)),
                        rs.getLong(2),
                        rs.getLong(3),
                        rs.getLong(4)));
            }
            return List.copyOf(summaries);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to list game snapshot summaries", e);
        }
    }

    @Override
    public void clear() {
        ensureDialect();
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM game_snapshots");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to clear game_snapshots table", e);
        }
    }
}
