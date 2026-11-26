package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

/**
 * Message indicating that a player has selected an action to initiate or play.
 */
public class ChooseGameAction implements InboundGameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final String actionId;
    private final UUID subjectId;
    private final UUID providerId;

    private ChooseGameAction(UUID gameId, UUID playerId, String actionId, UUID subjectId, UUID providerId) {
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
    public UUID gameId() {
        return gameId;
    }

    @Override
    public UUID playerId() {
        return playerId;
    }

    /**
     * Returns the identifier of the chosen game action definition.
     *
     * @return the action ID string
     */
    public String actionId() {
        return actionId;
    }

    /**
     * Returns the optional subject entity identifier performing or initiating this action.
     *
     * @return the subject UUID, or null if unassigned
     */
    public UUID subjectId() {
        return subjectId;
    }

    /**
     * Returns the optional provider entity identifier (such as a hand card) supplying this action.
     *
     * @return the provider UUID, or null if unassigned
     */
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
