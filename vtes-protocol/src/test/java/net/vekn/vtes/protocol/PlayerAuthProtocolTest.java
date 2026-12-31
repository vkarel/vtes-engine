package net.vekn.vtes.protocol;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlayerAuthProtocolTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void shouldRoundTripPlayerAuthContractsAndNormalizeOptionalFields() throws Exception {
        PlayerAuth.AuthProvidersResponse providers = new PlayerAuth.AuthProvidersResponse(
                true, true, false, List.of("google", "discord"));
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(providers), PlayerAuth.AuthProvidersResponse.class))
                .isEqualTo(providers);

        PlayerAuth.GuestLoginRequest guest = new PlayerAuth.GuestLoginRequest("  Guest Methuselah  ");
        assertThat(guest.displayName()).isEqualTo("Guest Methuselah");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(guest), PlayerAuth.GuestLoginRequest.class))
                .isEqualTo(guest);

        PlayerAuth.RegisterRequest register = new PlayerAuth.RegisterRequest(
                "  alice_vtes  ", "secret1234", "  ", "  alice@example.org  ");
        assertThat(register.username()).isEqualTo("alice_vtes");
        assertThat(register.displayName()).isEqualTo("alice_vtes");
        assertThat(register.email()).isEqualTo("alice@example.org");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(register), PlayerAuth.RegisterRequest.class))
                .isEqualTo(register);

        PlayerAuth.RegisterRequest noEmail = new PlayerAuth.RegisterRequest(
                "bob", "secret1234", "Bob the Prince", "   ");
        assertThat(noEmail.displayName()).isEqualTo("Bob the Prince");
        assertThat(noEmail.email()).isNull();

        PlayerAuth.LoginRequest login = new PlayerAuth.LoginRequest("  alice_vtes ", "secret1234");
        assertThat(login.username()).isEqualTo("alice_vtes");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(login), PlayerAuth.LoginRequest.class))
                .isEqualTo(login);

        PlayerAuth.OAuthLoginRequest oauth = new PlayerAuth.OAuthLoginRequest(
                PlayerAuth.AuthProvider.DISCORD,
                "1234567890",
                "alice@example.org",
                true,
                "Alice");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(oauth), PlayerAuth.OAuthLoginRequest.class))
                .isEqualTo(oauth);
        assertThat(PlayerAuth.AuthProvider.fromId("GOOGLE")).contains(PlayerAuth.AuthProvider.GOOGLE);
        assertThat(PlayerAuth.AuthProvider.fromId("discord")).contains(PlayerAuth.AuthProvider.DISCORD);
        assertThat(PlayerAuth.AuthProvider.fromId("unknown")).isEmpty();

        UUID playerId = UUID.randomUUID();
        PlayerAuth.PlayerProfile profile = new PlayerAuth.PlayerProfile(
                playerId, "alice_vtes", "Alice", "alice@example.org", List.of("google"));
        PlayerAuth.AuthSessionResponse session = new PlayerAuth.AuthSessionResponse(
                "tok-abc-123", 1_900_000_000_000L, profile);
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(session), PlayerAuth.AuthSessionResponse.class))
                .isEqualTo(session);

        PlayerAuth.SessionTokenRequest tokenReq = new PlayerAuth.SessionTokenRequest(" tok-abc-123 ");
        assertThat(tokenReq.sessionToken()).isEqualTo("tok-abc-123");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(tokenReq), PlayerAuth.SessionTokenRequest.class))
                .isEqualTo(tokenReq);
    }

    @Test
    void shouldRejectInvalidAuthArguments() {
        assertThatThrownBy(() -> new PlayerAuth.RegisterRequest("ab", "secret1234", null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.RegisterRequest("bad name!", "secret1234", null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.RegisterRequest("alice", "short", null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.RegisterRequest("alice", "        ", null, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.RegisterRequest("alice", "secret1234", null, "not-an-email"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.LoginRequest("  ", "secret1234"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.LoginRequest("alice", ""))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.OAuthLoginRequest(
                PlayerAuth.AuthProvider.GOOGLE, "  ", null, false, null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.SessionTokenRequest("   "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new PlayerAuth.GuestLoginRequest("   "))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
