package net.vekn.vtes.protocol;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LobbyChatProtocolTest {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Test
    void shouldRoundTripLobbyChatContractsAndNormalizeStatusAndText() throws Exception {
        UUID alice = UUID.randomUUID();
        LobbyChat.OnlinePlayer online = new LobbyChat.OnlinePlayer(
                alice, "  Alice  ", false, "in_game", 1_700_000_000_000L);
        assertThat(online.displayName()).isEqualTo("Alice");
        assertThat(online.status()).isEqualTo(LobbyChat.STATUS_IN_GAME);

        LobbyChat.PresenceHeartbeatRequest hb = new LobbyChat.PresenceHeartbeatRequest(
                alice, "Alice", true, null);
        assertThat(hb.status()).isEqualTo(LobbyChat.STATUS_LOBBY);

        LobbyChat.PublicHeartbeatRequest pubHb = new LobbyChat.PublicHeartbeatRequest("IN_GAME");
        assertThat(pubHb.status()).isEqualTo(LobbyChat.STATUS_IN_GAME);

        LobbyChat.ChatMessage msg = new LobbyChat.ChatMessage(
                1L, alice, "Alice", "  Hello Methuselahs!\r\nReady to bleed?  ", 1_700_000_000_100L);
        assertThat(msg.text()).isEqualTo("Hello Methuselahs!\nReady to bleed?");

        LobbyChat.CommunityState state = new LobbyChat.CommunityState(List.of(online), List.of(msg));
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(state), LobbyChat.CommunityState.class))
                .isEqualTo(state);

        LobbyChat.SendChatRequest sendReq = new LobbyChat.SendChatRequest(alice, "Alice", "  gg  ");
        assertThat(MAPPER.readValue(MAPPER.writeValueAsString(sendReq), LobbyChat.SendChatRequest.class))
                .isEqualTo(sendReq);

        LobbyChat.PublicSendChatRequest pubSend = new LobbyChat.PublicSendChatRequest("  Looking for 4th! ");
        assertThat(pubSend.text()).isEqualTo("Looking for 4th!");
    }

    @Test
    void shouldRejectBlankOrOverlongChatMessages() {
        UUID alice = UUID.randomUUID();
        assertThatThrownBy(() -> new LobbyChat.PublicSendChatRequest("   "))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LobbyChat.SendChatRequest(
                alice, "Alice", "x".repeat(LobbyChat.MAX_MESSAGE_LENGTH + 1)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
