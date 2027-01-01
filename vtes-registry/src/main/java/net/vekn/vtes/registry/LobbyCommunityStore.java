package net.vekn.vtes.registry;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import net.vekn.vtes.protocol.LobbyChat;

import java.time.Clock;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe in-memory coordinator for online player presence and bounded recent lobby chat
 * shared across all {@code vtes-frontend} instances via {@code vtes-registry}.
 */
@ApplicationScoped
public class LobbyCommunityStore {

    /**
     * Default presence heartbeat expiration window (20 seconds).
     */
    public static final long DEFAULT_PRESENCE_TTL_MS = 20_000L;
    /**
     * Maximum number of recent lobby chat messages retained in memory.
     */
    public static final int DEFAULT_MAX_MESSAGES = 100;

    private final Clock clock;
    private final long presenceTtlMs;
    private final int maxMessages;
    private final ConcurrentHashMap<UUID, LobbyChat.OnlinePlayer> onlinePlayers = new ConcurrentHashMap<>();
    private final Deque<LobbyChat.ChatMessage> messages = new ArrayDeque<>();
    private final AtomicLong nextMessageId = new AtomicLong(0L);

    /**
     * Constructs the CDI-managed community store using the UTC system clock and default limits.
     */
    @Inject
    public LobbyCommunityStore() {
        this(Clock.systemUTC(), DEFAULT_PRESENCE_TTL_MS, DEFAULT_MAX_MESSAGES);
    }

    LobbyCommunityStore(Clock clock, long presenceTtlMs, int maxMessages) {
        this.clock = Objects.requireNonNull(clock, "clock is null");
        if (presenceTtlMs <= 0L) {
            throw new IllegalArgumentException("presenceTtlMs must be > 0");
        }
        if (maxMessages < 1) {
            throw new IllegalArgumentException("maxMessages must be >= 1");
        }
        this.presenceTtlMs = presenceTtlMs;
        this.maxMessages = maxMessages;
    }

    /**
     * Records or refreshes an online player's presence heartbeat and returns the current community
     * snapshot.
     *
     * @param request heartbeat payload, must not be null
     * @return current {@link LobbyChat.CommunityState}
     */
    public LobbyChat.CommunityState recordHeartbeat(LobbyChat.PresenceHeartbeatRequest request) {
        Objects.requireNonNull(request, "request is null");
        long now = clock.millis();
        onlinePlayers.put(
                request.playerId(),
                new LobbyChat.OnlinePlayer(
                        request.playerId(),
                        request.displayName(),
                        request.guest(),
                        request.status(),
                        now));
        return snapshot(0L);
    }

    /**
     * Appends a new chat message to the bounded ring buffer (also refreshing the author's
     * presence timestamp if online) and returns the stored message.
     *
     * @param request chat send payload, must not be null
     * @return newly created {@link LobbyChat.ChatMessage}
     */
    public LobbyChat.ChatMessage postMessage(LobbyChat.SendChatRequest request) {
        Objects.requireNonNull(request, "request is null");
        long now = clock.millis();
        long id = nextMessageId.incrementAndGet();
        LobbyChat.ChatMessage msg = new LobbyChat.ChatMessage(
                id, request.senderId(), request.senderName(), request.text(), now);
        synchronized (messages) {
            messages.addLast(msg);
            while (messages.size() > maxMessages) {
                messages.removeFirst();
            }
        }
        onlinePlayers.computeIfPresent(request.senderId(), (ignored, existing) ->
                new LobbyChat.OnlinePlayer(
                        existing.playerId(),
                        request.senderName(),
                        existing.guest(),
                        existing.status(),
                        now));
        return msg;
    }

    /**
     * Returns the current online players (evicting expired entries) and recent chat messages with
     * {@code id > sinceId}.
     *
     * @param sinceId optional lower bound message ID ({@code 0} returns all retained messages)
     * @return immutable {@link LobbyChat.CommunityState}
     */
    public LobbyChat.CommunityState snapshot(long sinceId) {
        long cutoff = clock.millis() - presenceTtlMs;
        onlinePlayers.entrySet().removeIf(entry -> entry.getValue().lastSeenEpochMs() <= cutoff);
        List<LobbyChat.OnlinePlayer> active = new ArrayList<>(onlinePlayers.values());
        active.sort(Comparator.comparing(
                (LobbyChat.OnlinePlayer p) -> p.displayName().toLowerCase(java.util.Locale.ROOT))
                .thenComparing(p -> p.playerId().toString()));

        List<LobbyChat.ChatMessage> recent;
        synchronized (messages) {
            recent = new ArrayList<>(messages.size());
            for (LobbyChat.ChatMessage m : messages) {
                if (m.id() > sinceId) {
                    recent.add(m);
                }
            }
        }
        return new LobbyChat.CommunityState(active, recent);
    }

    /**
     * Removes a player immediately from the online roster (for example on explicit sign-out).
     *
     * @param playerId player UUID to remove, must not be null
     */
    public void removePlayer(UUID playerId) {
        Objects.requireNonNull(playerId, "playerId is null");
        onlinePlayers.remove(playerId);
    }

    /**
     * Clears all online players and chat messages (intended for tests).
     */
    public void clear() {
        onlinePlayers.clear();
        synchronized (messages) {
            messages.clear();
        }
        nextMessageId.set(0L);
    }
}
