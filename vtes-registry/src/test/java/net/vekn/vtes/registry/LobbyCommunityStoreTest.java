package net.vekn.vtes.registry;

import net.vekn.vtes.protocol.LobbyChat;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;

class LobbyCommunityStoreTest {

    @Test
    void shouldTrackOnlinePresenceWithTtlAndBoundChatRingBuffer() {
        AtomicLong nowMs = new AtomicLong(1_700_000_000_000L);
        Clock mutableClock = new Clock() {
            @Override
            public ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return Instant.ofEpochMilli(nowMs.get());
            }
        };

        LobbyCommunityStore store = new LobbyCommunityStore(mutableClock, 10_000L, 3);
        UUID alice = UUID.randomUUID();
        UUID bob = UUID.randomUUID();

        store.recordHeartbeat(new LobbyChat.PresenceHeartbeatRequest(alice, "Alice", false, LobbyChat.STATUS_LOBBY));
        nowMs.addAndGet(5_000L);
        store.recordHeartbeat(new LobbyChat.PresenceHeartbeatRequest(bob, "Bob", true, LobbyChat.STATUS_IN_GAME));

        LobbyChat.CommunityState bothOnline = store.snapshot(0L);
        assertThat(bothOnline.onlinePlayers())
                .extracting(LobbyChat.OnlinePlayer::displayName)
                .containsExactly("Alice", "Bob");
        assertThat(bothOnline.onlinePlayers().get(1).status()).isEqualTo(LobbyChat.STATUS_IN_GAME);
        assertThat(bothOnline.onlinePlayers().get(1).guest()).isTrue();

        // Advance +6s (total +11s for Alice > 10s TTL, +6s for Bob <= 10s TTL)
        nowMs.addAndGet(6_000L);
        assertThat(store.snapshot(0L).onlinePlayers())
                .extracting(LobbyChat.OnlinePlayer::displayName)
                .containsExactly("Bob");

        // Explicit removal clears Bob immediately
        store.removePlayer(bob);
        assertThat(store.snapshot(0L).onlinePlayers()).isEmpty();

        // Post 4 messages with maxMessages=3 -> oldest evicted, monotonic IDs preserved
        store.postMessage(new LobbyChat.SendChatRequest(alice, "Alice", "msg 1"));
        store.postMessage(new LobbyChat.SendChatRequest(bob, "Bob", "msg 2"));
        store.postMessage(new LobbyChat.SendChatRequest(alice, "Alice", "msg 3"));
        LobbyChat.ChatMessage m4 = store.postMessage(new LobbyChat.SendChatRequest(bob, "Bob", "msg 4"));
        assertThat(m4.id()).isEqualTo(4L);

        assertThat(store.snapshot(0L).messages())
                .extracting(LobbyChat.ChatMessage::text)
                .containsExactly("msg 2", "msg 3", "msg 4");
        assertThat(store.snapshot(2L).messages())
                .extracting(LobbyChat.ChatMessage::text)
                .containsExactly("msg 3", "msg 4");
    }
}
