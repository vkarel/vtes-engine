package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonGetter;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Message indicating that a player has selected an action to initiate or play.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChooseGameAction implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final String actionId;
    private final UUID subjectId;
    private final UUID providerId;

    @JsonCreator
    private ChooseGameAction(
            @JsonProperty("gameId") UUID gameId,
            @JsonProperty("playerId") UUID playerId,
            @JsonProperty("actionId") String actionId,
            @JsonProperty("subjectId") UUID subjectId,
            @JsonProperty("providerId") UUID providerId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.actionId = Objects.requireNonNull(actionId, "ActionId is null");
        this.subjectId = subjectId;
        this.providerId = providerId;
    }

    /**
     * Creates a new builder for constructing a {@link ChooseGameAction} message.
     *
     * @return a new builder
     */
    public static Builder builder() {
        return new Builder();
    }

    @Override
    @JsonGetter("gameId")
    public UUID gameId() {
        return gameId;
    }

    @Override
    @JsonGetter("playerId")
    public UUID playerId() {
        return playerId;
    }

    /**
     * Returns the identifier of the chosen game action definition.
     *
     * @return the action ID string
     */
    @JsonGetter("actionId")
    public String actionId() {
        return actionId;
    }

    /**
     * Returns the optional subject entity identifier performing or initiating this action.
     *
     * @return the subject UUID, or null if unassigned
     */
    @JsonGetter("subjectId")
    public UUID subjectId() {
        return subjectId;
    }

    /**
     * Returns the optional provider entity identifier (such as a hand card) supplying this action.
     *
     * @return the provider UUID, or null if unassigned
     */
    @JsonGetter("providerId")
    public UUID providerId() {
        return providerId;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleChooseGameAction(this);
    }

    /**
     * Fluent builder for {@link ChooseGameAction}.
     */
    public static final class Builder extends InboundGameMessage.Builder<Builder> {
        private String actionId;
        private UUID subjectId;
        private UUID providerId;

        /**
         * Constructs a new builder for {@link ChooseGameAction}.
         */
        public Builder() {
        }

        /**
         * Sets the action definition identifier.
         *
         * @param actionId the action ID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code actionId} is null
         */
        public Builder actionId(String actionId) {
            this.actionId = Objects.requireNonNull(actionId, "ActionId is null");
            return this;
        }

        /**
         * Sets the subject entity identifier for this action.
         *
         * @param subjectId the subject entity UUID
         * @return this builder
         */
        public Builder subjectId(UUID subjectId) {
            this.subjectId = subjectId;
            return this;
        }

        /**
         * Sets the provider entity identifier (such as a played card from hand) for this action.
         *
         * @param providerId the provider entity UUID
         * @return this builder
         */
        public Builder providerId(UUID providerId) {
            this.providerId = providerId;
            return this;
        }

        @Override
        public ChooseGameAction build() {
            return new ChooseGameAction(gameId(), playerId(), actionId, subjectId, providerId);
        }
    }
}
