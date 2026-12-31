package net.vekn.vtes.registry;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.PlayerAuth;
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
 * JDBC-backed {@link PlayerAccountStore} persisting player accounts, external SSO identities, and
 * SHA-256-hashed opaque sessions in the Liquibase-managed PostgreSQL / H2 schema.
 */
@ApplicationScoped
public class JdbcPlayerAccountStore implements PlayerAccountStore {
    private static final Logger LOG = LoggerFactory.getLogger(JdbcPlayerAccountStore.class);
    private static final String SQLSTATE_UNIQUE_VIOLATION = "23505";

    private final DataSource dataSource;
    private final Clock clock;
    private final PasswordHasher passwordHasher;

    /**
     * Constructs a CDI-managed JDBC account store using the UTC clock and default PBKDF2 settings.
     *
     * @param dataSource Agroal datasource configured by Quarkus, must not be null
     */
    @Inject
    public JdbcPlayerAccountStore(DataSource dataSource) {
        this(dataSource, Clock.systemUTC(), new PasswordHasher());
    }

    JdbcPlayerAccountStore(DataSource dataSource, Clock clock, PasswordHasher passwordHasher) {
        this.dataSource = Objects.requireNonNull(dataSource, "dataSource is null");
        this.clock = Objects.requireNonNull(clock, "clock is null");
        this.passwordHasher = Objects.requireNonNull(passwordHasher, "passwordHasher is null");
    }

    @Override
    public PlayerAuth.AuthSessionResponse register(PlayerAuth.RegisterRequest request, long sessionTtlMs) {
        Objects.requireNonNull(request, "request is null");
        validateSessionTtl(sessionTtlMs);

        UUID playerId = UUID.randomUUID();
        String usernameLower = request.username().toLowerCase(Locale.ROOT);
        String emailLower = request.email() != null ? request.email().toLowerCase(Locale.ROOT) : null;
        String passwordHash = passwordHasher.hash(request.password());
        long now = clock.millis();

        try (Connection conn = dataSource.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (existsByUsernameLower(conn, usernameLower)) {
                    throw new UsernameAlreadyExistsException(request.username());
                }
                if (emailLower != null && existsByEmailLower(conn, emailLower)) {
                    throw new EmailAlreadyExistsException();
                }

                String insertSql = "INSERT INTO players "
                        + "(player_id, username, username_lower, display_name, email, email_lower, "
                        + "password_hash, created_at_epoch_ms, updated_at_epoch_ms) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, playerId.toString());
                    ps.setString(2, request.username());
                    ps.setString(3, usernameLower);
                    ps.setString(4, request.displayName());
                    ps.setString(5, request.email());
                    ps.setString(6, emailLower);
                    ps.setString(7, passwordHash);
                    ps.setLong(8, now);
                    ps.setLong(9, now);
                    ps.executeUpdate();
                } catch (SQLException e) {
                    if (SQLSTATE_UNIQUE_VIOLATION.equals(e.getSQLState())) {
                        throw classifyUniqueViolation(conn, usernameLower, emailLower, request.username(), e);
                    }
                    throw e;
                }

                SessionRecord session = insertSession(conn, playerId, now, sessionTtlMs);
                conn.commit();
                LOG.info("Registered local player account playerId={} username={}", playerId, request.username());
                PlayerAuth.PlayerProfile profile = new PlayerAuth.PlayerProfile(
                        playerId, request.username(), request.displayName(), request.email(), List.of());
                return new PlayerAuth.AuthSessionResponse(session.rawToken, session.expiresAtEpochMs, profile);
            } catch (RuntimeException | SQLException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to register player account", e);
        }
    }

    @Override
    public PlayerAuth.AuthSessionResponse login(PlayerAuth.LoginRequest request, long sessionTtlMs) {
        Objects.requireNonNull(request, "request is null");
        validateSessionTtl(sessionTtlMs);

        String usernameLower = request.username().toLowerCase(Locale.ROOT);
        long now = clock.millis();

        try (Connection conn = dataSource.getConnection()) {
            StoredPlayer stored = findPlayerByUsernameLower(conn, usernameLower)
                    .orElseThrow(InvalidCredentialsException::new);
            if (!passwordHasher.verify(request.password(), stored.passwordHash)) {
                throw new InvalidCredentialsException();
            }
            SessionRecord session = insertSession(conn, stored.playerId, now, sessionTtlMs);
            List<String> linkedProviders = findLinkedProviders(conn, stored.playerId);
            LOG.info("Authenticated local player playerId={} username={}", stored.playerId, stored.username);
            PlayerAuth.PlayerProfile profile = new PlayerAuth.PlayerProfile(
                    stored.playerId, stored.username, stored.displayName, stored.email, linkedProviders, stored.guest);
            return new PlayerAuth.AuthSessionResponse(session.rawToken, session.expiresAtEpochMs, profile);
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to authenticate player", e);
        }
    }

    @Override
    public PlayerAuth.AuthSessionResponse loginAsGuest(PlayerAuth.GuestLoginRequest request, long sessionTtlMs) {
        Objects.requireNonNull(request, "request is null");
        validateSessionTtl(sessionTtlMs);

        UUID playerId = UUID.randomUUID();
        long now = clock.millis();

        try (Connection conn = dataSource.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                String insertSql = "INSERT INTO players "
                        + "(player_id, username, username_lower, display_name, email, email_lower, "
                        + "password_hash, is_guest, created_at_epoch_ms, updated_at_epoch_ms) "
                        + "VALUES (?, NULL, NULL, ?, NULL, NULL, NULL, TRUE, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, playerId.toString());
                    ps.setString(2, request.displayName());
                    ps.setLong(3, now);
                    ps.setLong(4, now);
                    ps.executeUpdate();
                }
                SessionRecord session = insertSession(conn, playerId, now, sessionTtlMs);
                conn.commit();
                LOG.info("Created server-backed guest player session playerId={} displayName={}",
                        playerId, request.displayName());
                PlayerAuth.PlayerProfile profile = new PlayerAuth.PlayerProfile(
                        playerId, null, request.displayName(), null, List.of(), true);
                return new PlayerAuth.AuthSessionResponse(session.rawToken, session.expiresAtEpochMs, profile);
            } catch (RuntimeException | SQLException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to create guest player session", e);
        }
    }

    @Override
    public PlayerAuth.AuthSessionResponse loginWithOAuth(PlayerAuth.OAuthLoginRequest request, long sessionTtlMs) {
        Objects.requireNonNull(request, "request is null");
        validateSessionTtl(sessionTtlMs);

        String providerId = request.provider().id();
        long now = clock.millis();

        try (Connection conn = dataSource.getConnection()) {
            boolean originalAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                Optional<UUID> existingByIdentity = findPlayerIdByIdentity(conn, providerId, request.providerSubject());
                UUID playerId;
                if (existingByIdentity.isPresent()) {
                    playerId = existingByIdentity.get();
                } else {
                    String verifiedEmailLower = request.providerEmailVerified() && request.providerEmail() != null
                            ? request.providerEmail().toLowerCase(Locale.ROOT)
                            : null;
                    Optional<StoredPlayer> existingByEmail = verifiedEmailLower != null
                            ? findPlayerByEmailLower(conn, verifiedEmailLower)
                            : Optional.empty();
                    if (existingByEmail.isPresent()) {
                        playerId = existingByEmail.get().playerId;
                        insertIdentity(conn, providerId, request.providerSubject(), playerId,
                                request.providerEmail(), request.providerName(), now);
                        LOG.info("Linked OAuth provider={} to existing playerId={}", providerId, playerId);
                    } else {
                        playerId = UUID.randomUUID();
                        String displayName = deriveOAuthDisplayName(request);
                        String storedEmail = request.providerEmailVerified() ? request.providerEmail() : null;
                        String storedEmailLower = storedEmail != null ? storedEmail.toLowerCase(Locale.ROOT) : null;
                        String insertPlayerSql = "INSERT INTO players "
                                + "(player_id, username, username_lower, display_name, email, email_lower, "
                                + "password_hash, created_at_epoch_ms, updated_at_epoch_ms) "
                                + "VALUES (?, NULL, NULL, ?, ?, ?, NULL, ?, ?)";
                        try (PreparedStatement ps = conn.prepareStatement(insertPlayerSql)) {
                            ps.setString(1, playerId.toString());
                            ps.setString(2, displayName);
                            ps.setString(3, storedEmail);
                            ps.setString(4, storedEmailLower);
                            ps.setLong(5, now);
                            ps.setLong(6, now);
                            ps.executeUpdate();
                        }
                        insertIdentity(conn, providerId, request.providerSubject(), playerId,
                                request.providerEmail(), request.providerName(), now);
                        LOG.info("Created new OAuth player account playerId={} provider={}", playerId, providerId);
                    }
                }

                StoredPlayer player = findPlayerById(conn, playerId)
                        .orElseThrow(() -> new IllegalStateException("Player disappeared during OAuth login: " + playerId));
                List<String> linkedProviders = findLinkedProviders(conn, playerId);
                SessionRecord session = insertSession(conn, playerId, now, sessionTtlMs);
                conn.commit();

                PlayerAuth.PlayerProfile profile = new PlayerAuth.PlayerProfile(
                        player.playerId, player.username, player.displayName, player.email, linkedProviders, player.guest);
                return new PlayerAuth.AuthSessionResponse(session.rawToken, session.expiresAtEpochMs, profile);
            } catch (RuntimeException | SQLException e) {
                rollbackQuietly(conn);
                throw e;
            } finally {
                restoreAutoCommitQuietly(conn, originalAutoCommit);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to complete OAuth login for provider " + providerId, e);
        }
    }

    @Override
    public Optional<PlayerAuth.PlayerProfile> lookupSession(String sessionToken) {
        Objects.requireNonNull(sessionToken, "sessionToken is null");
        String trimmed = sessionToken.trim();
        if (trimmed.isEmpty()) {
            return Optional.empty();
        }
        String tokenHash = PasswordHasher.sha256Hex(trimmed);
        long now = clock.millis();
        String sql = "SELECT p.player_id, p.username, p.display_name, p.email, p.is_guest "
                + "FROM player_sessions s "
                + "JOIN players p ON p.player_id = s.player_id "
                + "WHERE s.token_hash = ? AND s.expires_at_epoch_ms > ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            ps.setLong(2, now);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                UUID playerId = UUID.fromString(rs.getString(1));
                String username = rs.getString(2);
                String displayName = rs.getString(3);
                String email = rs.getString(4);
                boolean guest = rs.getBoolean(5);
                List<String> linkedProviders = findLinkedProviders(conn, playerId);
                return Optional.of(new PlayerAuth.PlayerProfile(
                        playerId, username, displayName, email, linkedProviders, guest));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to lookup player session", e);
        }
    }

    @Override
    public void revokeSession(String sessionToken) {
        Objects.requireNonNull(sessionToken, "sessionToken is null");
        String trimmed = sessionToken.trim();
        if (trimmed.isEmpty()) {
            return;
        }
        String tokenHash = PasswordHasher.sha256Hex(trimmed);
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM player_sessions WHERE token_hash = ?")) {
            ps.setString(1, tokenHash);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to revoke player session", e);
        }
    }

    @Override
    public int purgeExpiredSessions() {
        long now = clock.millis();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "DELETE FROM player_sessions WHERE expires_at_epoch_ms <= ?")) {
            ps.setLong(1, now);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to purge expired player sessions", e);
        }
    }

    @Override
    public void clear() {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("DELETE FROM player_sessions");
            stmt.executeUpdate("DELETE FROM player_identities");
            stmt.executeUpdate("DELETE FROM players");
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to clear player account tables", e);
        }
    }

    private SessionRecord insertSession(Connection conn, UUID playerId, long now, long sessionTtlMs)
            throws SQLException {
        String rawToken = passwordHasher.generateSessionToken();
        String tokenHash = PasswordHasher.sha256Hex(rawToken);
        long expiresAt = now + sessionTtlMs;
        String sql = "INSERT INTO player_sessions (token_hash, player_id, created_at_epoch_ms, expires_at_epoch_ms) "
                + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tokenHash);
            ps.setString(2, playerId.toString());
            ps.setLong(3, now);
            ps.setLong(4, expiresAt);
            ps.executeUpdate();
        }
        return new SessionRecord(rawToken, expiresAt);
    }

    private static void insertIdentity(
            Connection conn,
            String provider,
            String providerSubject,
            UUID playerId,
            String providerEmail,
            String providerName,
            long now) throws SQLException {
        String sql = "INSERT INTO player_identities "
                + "(provider, provider_subject, player_id, provider_email, provider_name, created_at_epoch_ms) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, provider);
            ps.setString(2, providerSubject);
            ps.setString(3, playerId.toString());
            ps.setString(4, providerEmail);
            ps.setString(5, providerName);
            ps.setLong(6, now);
            ps.executeUpdate();
        }
    }

    private static boolean existsByUsernameLower(Connection conn, String usernameLower) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM players WHERE username_lower = ?")) {
            ps.setString(1, usernameLower);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static boolean existsByEmailLower(Connection conn, String emailLower) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM players WHERE email_lower = ?")) {
            ps.setString(1, emailLower);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static Optional<StoredPlayer> findPlayerByUsernameLower(Connection conn, String usernameLower)
            throws SQLException {
        String sql = "SELECT player_id, username, display_name, email, password_hash, is_guest "
                + "FROM players WHERE username_lower = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, usernameLower);
            return readStoredPlayer(ps);
        }
    }

    private static Optional<StoredPlayer> findPlayerByEmailLower(Connection conn, String emailLower)
            throws SQLException {
        String sql = "SELECT player_id, username, display_name, email, password_hash, is_guest "
                + "FROM players WHERE email_lower = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, emailLower);
            return readStoredPlayer(ps);
        }
    }

    private static Optional<StoredPlayer> findPlayerById(Connection conn, UUID playerId) throws SQLException {
        String sql = "SELECT player_id, username, display_name, email, password_hash, is_guest "
                + "FROM players WHERE player_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, playerId.toString());
            return readStoredPlayer(ps);
        }
    }

    private static Optional<StoredPlayer> readStoredPlayer(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                return Optional.empty();
            }
            return Optional.of(new StoredPlayer(
                    UUID.fromString(rs.getString(1)),
                    rs.getString(2),
                    rs.getString(3),
                    rs.getString(4),
                    rs.getString(5),
                    rs.getBoolean(6)));
        }
    }

    private static Optional<UUID> findPlayerIdByIdentity(
            Connection conn, String provider, String providerSubject) throws SQLException {
        String sql = "SELECT player_id FROM player_identities WHERE provider = ? AND provider_subject = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, provider);
            ps.setString(2, providerSubject);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(UUID.fromString(rs.getString(1)));
            }
        }
    }

    private static List<String> findLinkedProviders(Connection conn, UUID playerId) throws SQLException {
        String sql = "SELECT provider FROM player_identities WHERE player_id = ? ORDER BY provider ASC";
        List<String> providers = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, playerId.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    providers.add(rs.getString(1));
                }
            }
        }
        return List.copyOf(providers);
    }

    private static RuntimeException classifyUniqueViolation(
            Connection conn,
            String usernameLower,
            String emailLower,
            String rawUsername,
            SQLException cause) {
        try {
            if (existsByUsernameLower(conn, usernameLower)) {
                return new UsernameAlreadyExistsException(rawUsername);
            }
            if (emailLower != null && existsByEmailLower(conn, emailLower)) {
                return new EmailAlreadyExistsException();
            }
        } catch (SQLException ignored) {
            // Fall through to generic illegal state below
        }
        return new IllegalStateException("Unique constraint violation during player registration", cause);
    }

    private static String deriveOAuthDisplayName(PlayerAuth.OAuthLoginRequest request) {
        if (request.providerName() != null && !request.providerName().isBlank()) {
            return request.providerName();
        }
        if (request.providerEmail() != null) {
            int at = request.providerEmail().indexOf('@');
            if (at > 0) {
                return request.providerEmail().substring(0, Math.min(at, PlayerAuth.MAX_DISPLAY_NAME_LENGTH));
            }
        }
        return "Methuselah";
    }

    private static void validateSessionTtl(long sessionTtlMs) {
        if (sessionTtlMs <= 0L) {
            throw new IllegalArgumentException("sessionTtlMs must be > 0");
        }
    }

    private static void rollbackQuietly(Connection conn) {
        try {
            conn.rollback();
        } catch (SQLException ignored) {
            // Best-effort rollback
        }
    }

    private static void restoreAutoCommitQuietly(Connection conn, boolean originalAutoCommit) {
        try {
            conn.setAutoCommit(originalAutoCommit);
        } catch (SQLException ignored) {
            // Best-effort restore
        }
    }

    private record StoredPlayer(
            UUID playerId,
            String username,
            String displayName,
            String email,
            String passwordHash,
            boolean guest) {
    }

    private record SessionRecord(String rawToken, long expiresAtEpochMs) {
    }
}
