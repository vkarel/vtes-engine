package net.vekn.vtes.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Objects;
import java.util.UUID;

/**
 * Inbound message sent by a seated player to post an in-game chat message that is recorded in the
 * match's persisted {@link net.vekn.vtes.enums.EntityType#ACTION_LOG} history and broadcast to all
 * players and spectators.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SendChatMessage extends AbstractInboundGameMessage {

    /**
     * Maximum permitted length for a single in-game chat message.
     */
    public static final int MAX_MESSAGE_LENGTH = 500;

    private final String message;

    @JsonCreator
    private SendChatMessage(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("message") String message) {
        super(gameId, playerId);
        this.message = normalizeMessage(message);
    }

    /**
     * Creates a new builder for constructing a {@link SendChatMessage}.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Returns the trimmed chat message text.
     *
     * @return non-blank chat message text (1–{@value #MAX_MESSAGE_LENGTH} chars)
     */
    @JsonGetter("message")
    public String message() {
        return message;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleSendChatMessage(this);
    }

    private static String normalizeMessage(String raw) {
        Objects.requireNonNull(raw, "Message is null");
        String normalized = raw.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (normalized.isEmpty()) {
            throw new IllegalArgumentException("Chat message must not be blank");
        }
        if (normalized.length() > MAX_MESSAGE_LENGTH) {
            throw new IllegalArgumentException(
                    "Chat message must be at most " + MAX_MESSAGE_LENGTH + " characters");
        }
        return normalized;
    }

    /**
     * Fluent builder for {@link SendChatMessage}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private String message;

        /**
         * Constructs a new builder for {@link SendChatMessage}.
         */
        public Builder() {
        }

        /**
         * Sets the chat message body.
         *
         * @param message message text, must not be null or blank
         * @return this builder
         */
        public Builder message(String message) {
            this.message = message;
            return self();
        }

        @Override
        public SendChatMessage build() {
            return new SendChatMessage(gameId(), playerId(), message);
        }
    }
}
