package net.vekn.vtes.registry;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.PlayerAuth;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@QuarkusTest
class JdbcPlayerAccountStoreTest {

    @Inject
    PlayerAccountStore accountStore;

    @Inject
    DataSource dataSource;

    @BeforeEach
    void setUp() {
        accountStore.clear();
    }

    @Test
    void shouldApplyPlayerAccountsLiquibaseMigrationAtStartup() throws Exception {
        List<String> appliedIds = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT ID FROM DATABASECHANGELOG ORDER BY ORDEREXECUTED");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                appliedIds.add(rs.getString(1));
            }
        }
        assertThat(appliedIds).contains(
                "001-create-game-snapshots",
                "002-create-player-accounts",
                "003-add-player-guest-flag");
    }

    @Test
    void shouldRegisterLoginLookupAndRevokeLocalAccounts() {
        PlayerAuth.AuthSessionResponse registered = accountStore.register(
                new PlayerAuth.RegisterRequest("Alice_VTES", "my-secret-pass", "Alice", "alice@example.org"),
                60_000L);
        assertThat(registered.sessionToken()).isNotBlank();
        assertThat(registered.profile().username()).isEqualTo("Alice_VTES");
        assertThat(registered.profile().displayName()).isEqualTo("Alice");
        assertThat(registered.profile().email()).isEqualTo("alice@example.org");
        assertThat(registered.profile().linkedProviders()).isEmpty();

        // Duplicate username (case-insensitive) rejected
        assertThatThrownBy(() -> accountStore.register(
                new PlayerAuth.RegisterRequest("alice_vtes", "another-pass", "Alice2", null),
                60_000L))
                .isInstanceOf(PlayerAccountStore.UsernameAlreadyExistsException.class);

        // Duplicate email (case-insensitive) rejected
        assertThatThrownBy(() -> accountStore.register(
                new PlayerAuth.RegisterRequest("bob_vtes", "another-pass", "Bob", "ALICE@EXAMPLE.ORG"),
                60_000L))
                .isInstanceOf(PlayerAccountStore.EmailAlreadyExistsException.class);

        // Registration without optional email succeeds (multiple null emails allowed)
        PlayerAuth.AuthSessionResponse bob = accountStore.register(
                new PlayerAuth.RegisterRequest("bob_vtes", "bob-secret-1", null, null),
                60_000L);
        PlayerAuth.AuthSessionResponse carol = accountStore.register(
                new PlayerAuth.RegisterRequest("carol_vtes", "carol-secret-1", "Carol", null),
                60_000L);
        assertThat(bob.profile().displayName()).isEqualTo("bob_vtes");
        assertThat(bob.profile().email()).isNull();
        assertThat(carol.profile().email()).isNull();

        // Session lookup resolves authenticated profile
        assertThat(accountStore.lookupSession(registered.sessionToken()))
                .contains(registered.profile());

        // Case-insensitive login succeeds; wrong password fails
        PlayerAuth.AuthSessionResponse loggedIn = accountStore.login(
                new PlayerAuth.LoginRequest("ALICE_VTES", "my-secret-pass"),
                60_000L);
        assertThat(loggedIn.profile().playerId()).isEqualTo(registered.profile().playerId());
        assertThat(loggedIn.sessionToken()).isNotEqualTo(registered.sessionToken());

        assertThatThrownBy(() -> accountStore.login(
                new PlayerAuth.LoginRequest("alice_vtes", "wrong-password"),
                60_000L))
                .isInstanceOf(PlayerAccountStore.InvalidCredentialsException.class);

        // Revoking one session invalidates it while keeping the other valid
        accountStore.revokeSession(registered.sessionToken());
        assertThat(accountStore.lookupSession(registered.sessionToken())).isEmpty();
        assertThat(accountStore.lookupSession(loggedIn.sessionToken())).isPresent();

        // Server-backed guest session creates a guest player profile and resolves on lookup
        PlayerAuth.AuthSessionResponse guest = accountStore.loginAsGuest(
                new PlayerAuth.GuestLoginRequest("Visiting Neonate"), 30_000L);
        assertThat(guest.profile().guest()).isTrue();
        assertThat(guest.profile().username()).isNull();
        assertThat(guest.profile().displayName()).isEqualTo("Visiting Neonate");
        assertThat(accountStore.lookupSession(guest.sessionToken()))
                .contains(guest.profile());
    }

    @Test
    void shouldHandleOAuthLoginAutoLinkVerifiedEmailAndExpireSessions() {
        AtomicLong nowMs = new AtomicLong(1_700_000_000_000L);
        Clock mutableClock = new Clock() {
            @Override
            public ZoneOffset getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(java.time.ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return Instant.ofEpochMilli(nowMs.get());
            }
        };
        JdbcPlayerAccountStore store = new JdbcPlayerAccountStore(
                dataSource, mutableClock, new PasswordHasher(1_000));

        // 1. Register local user with email
        PlayerAuth.AuthSessionResponse local = store.register(
                new PlayerAuth.RegisterRequest("alice", "secret1234", "Alice", "alice@example.org"),
                5_000L);

        // 2. OAuth login with verified matching email auto-links to existing local playerId
        PlayerAuth.AuthSessionResponse googleLinked = store.loginWithOAuth(
                new PlayerAuth.OAuthLoginRequest(
                        PlayerAuth.AuthProvider.GOOGLE, "google-sub-1", "alice@example.org", true, "Alice G"),
                5_000L);
        assertThat(googleLinked.profile().playerId()).isEqualTo(local.profile().playerId());
        assertThat(googleLinked.profile().linkedProviders()).containsExactly("google");

        // 3. OAuth login with UNVERIFIED email must NOT auto-link to Alice; creates separate account
        PlayerAuth.AuthSessionResponse unverifiedDiscord = store.loginWithOAuth(
                new PlayerAuth.OAuthLoginRequest(
                        PlayerAuth.AuthProvider.DISCORD, "discord-sub-99", "alice@example.org", false, "Impostor"),
                5_000L);
        assertThat(unverifiedDiscord.profile().playerId()).isNotEqualTo(local.profile().playerId());
        assertThat(unverifiedDiscord.profile().username()).isNull();
        assertThat(unverifiedDiscord.profile().email()).isNull();
        assertThat(unverifiedDiscord.profile().linkedProviders()).containsExactly("discord");

        // 4. Subsequent OAuth login with same provider + subject returns the same playerId
        PlayerAuth.AuthSessionResponse returningDiscord = store.loginWithOAuth(
                new PlayerAuth.OAuthLoginRequest(
                        PlayerAuth.AuthProvider.DISCORD, "discord-sub-99", "alice@example.org", false, "Impostor"),
                5_000L);
        assertThat(returningDiscord.profile().playerId()).isEqualTo(unverifiedDiscord.profile().playerId());

        // 5. Advancing clock past TTL expires sessions and purge cleans them up
        nowMs.addAndGet(6_000L);
        assertThat(store.lookupSession(local.sessionToken())).isEmpty();
        assertThat(store.lookupSession(googleLinked.sessionToken())).isEmpty();
        assertThat(store.purgeExpiredSessions()).isGreaterThanOrEqualTo(4);
    }
}
