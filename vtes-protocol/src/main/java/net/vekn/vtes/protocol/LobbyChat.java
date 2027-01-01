package net.vekn.vtes.protocol;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Shared wire contracts for online player presence and lobby chat displayed on the Games screen.
 */
public final class LobbyChat {

    /**
     * Presence status indicating the player is browsing the Games screen.
     */
    public static final String STATUS_LOBBY = "LOBBY";
    /**
     * Presence status indicating the player is currently connected to a live game table.
     */
    public static final String STATUS_IN_GAME = "IN_GAME";
    /**
     * Maximum permitted character length of a single lobby chat message.
     */
    public static final int MAX_MESSAGE_LENGTH = 500;

    private LobbyChat() {
    }

    /**
     * Snapshot of one currently online player visible on the Games screen.
     *
     * @param playerId        canonical external player UUID, must not be null
     * @param displayName     player display name, must not be blank
     * @param guest           whether this player is using a temporary guest session
     * @param status          presence status ({@value #STATUS_LOBBY} or {@value #STATUS_IN_GAME})
     * @param lastSeenEpochMs UTC epoch millisecond timestamp of the player's latest heartbeat
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record OnlinePlayer(
            UUID playerId,
            String displayName,
            boolean guest,
            String status,
            long lastSeenEpochMs) {

        /**
         * Validates non-null identity, non-blank display name, and normalized status.
         */
        public OnlinePlayer {
            Objects.requireNonNull(playerId, "playerId is null");
            ProtocolPreconditions.requireNonBlank(displayName, "displayName");
            displayName = displayName.trim();
            status = normalizeStatus(status);
            ProtocolPreconditions.requireAtLeast(lastSeenEpochMs, 0L, "lastSeenEpochMs");
        }
    }

    /**
     * Internal presence heartbeat sent from {@code vtes-frontend} to {@code vtes-registry} for an
     * authenticated player.
     *
     * @param playerId    canonical external player UUID, must not be null
     * @param displayName authenticated player display name, must not be blank
     * @param guest       whether this player is using a temporary guest session
     * @param status      presence status ({@value #STATUS_LOBBY} or {@value #STATUS_IN_GAME})
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PresenceHeartbeatRequest(
            UUID playerId,
            String displayName,
            boolean guest,
            String status) {

        /**
         * Validates player identity and normalizes presence status.
         */
        public PresenceHeartbeatRequest {
            Objects.requireNonNull(playerId, "playerId is null");
            ProtocolPreconditions.requireNonBlank(displayName, "displayName");
            displayName = displayName.trim();
            status = normalizeStatus(status);
        }
    }

    /**
     * Public presence heartbeat payload sent from the browser to {@code vtes-frontend}. Player
     * identity is derived server-side from the session cookie.
     *
     * @param status presence status ({@value #STATUS_LOBBY} or {@value #STATUS_IN_GAME})
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PublicHeartbeatRequest(String status) {

        /**
         * Normalizes presence status.
         */
        public PublicHeartbeatRequest {
            status = normalizeStatus(status);
        }
    }

    /**
     * Single lobby chat message stored in {@code vtes-registry}'s bounded recent-message ring buffer.
     *
     * @param id            monotonic 1-based message sequence ID
     * @param senderId      canonical external player UUID of the author, must not be null
     * @param senderName    display name of the author at send time, must not be blank
     * @param text          trimmed chat message text (1–{@value #MAX_MESSAGE_LENGTH} chars)
     * @param sentAtEpochMs UTC epoch millisecond timestamp when recorded
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ChatMessage(
            long id,
            UUID senderId,
            String senderName,
            String text,
            long sentAtEpochMs) {

        /**
         * Validates message ID, author identity, text length, and timestamp.
         */
        public ChatMessage {
            ProtocolPreconditions.requireAtLeast(id, 1L, "id");
            Objects.requireNonNull(senderId, "senderId is null");
            ProtocolPreconditions.requireNonBlank(senderName, "senderName");
            senderName = senderName.trim();
            text = normalizeMessageText(text);
            ProtocolPreconditions.requireAtLeast(sentAtEpochMs, 0L, "sentAtEpochMs");
        }
    }

    /**
     * Internal chat send request forwarded from {@code vtes-frontend} to {@code vtes-registry}
     * using server-verified sender identity.
     *
     * @param senderId   canonical external player UUID of the author, must not be null
     * @param senderName display name of the author, must not be blank
     * @param text       chat message body (1–{@value #MAX_MESSAGE_LENGTH} chars)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SendChatRequest(
            UUID senderId,
            String senderName,
            String text) {

        /**
         * Validates author identity and message length.
         */
        public SendChatRequest {
            Objects.requireNonNull(senderId, "senderId is null");
            ProtocolPreconditions.requireNonBlank(senderName, "senderName");
            senderName = senderName.trim();
            text = normalizeMessageText(text);
        }
    }

    /**
     * Public chat send request submitted by the browser to {@code vtes-frontend}. Sender identity
     * is derived strictly from the authenticated session cookie.
     *
     * @param text chat message body (1–{@value #MAX_MESSAGE_LENGTH} chars)
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PublicSendChatRequest(String text) {

        /**
         * Validates and trims chat message body.
         */
        public PublicSendChatRequest {
            text = normalizeMessageText(text);
        }
    }

    /**
     * Combined snapshot of currently online players and recent lobby chat messages.
     *
     * @param onlinePlayers sorted list of online players
     * @param messages      chronological list of recent chat messages
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record CommunityState(
            List<OnlinePlayer> onlinePlayers,
            List<ChatMessage> messages) {

        /**
         * Defensively copies online players and chat message lists.
         */
        public CommunityState {
            onlinePlayers = onlinePlayers != null ? List.copyOf(onlinePlayers) : List.of();
            messages = messages != null ? List.copyOf(messages) : List.of();
        }
    }

    private static String normalizeStatus(String status) {
        if (status != null && STATUS_IN_GAME.equalsIgnoreCase(status.trim())) {
            return STATUS_IN_GAME;
        }
        return STATUS_LOBBY;
    }

    private static String normalizeMessageText(String text) {
        Objects.requireNonNull(text, "text is null");
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Chat message must not be blank");
        }
        if (normalized.length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException(
                    "Chat message must be at most " + MAX_MESSAGE_LENGTH + " characters");
        }
        return normalized;
    }
}
