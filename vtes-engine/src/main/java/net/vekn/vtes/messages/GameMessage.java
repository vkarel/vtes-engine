package net.vekn.vtes.messages;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.Objects;
import java.util.UUID;

/**
 * Base interface for client-originated inbound and engine-originated outbound messages
 * exchanged with the VTES game engine.
 */
@JsonIgnoreProperties("correlationId")
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ChooseGameAction.class, name = "CHOOSE_GAME_ACTION"),
        @JsonSubTypes.Type(value = ProvideGameActionArgument.class, name = "PROVIDE_GAME_ACTION_ARGUMENT"),
        @JsonSubTypes.Type(value = CancelGameAction.class, name = "CANCEL_GAME_ACTION"),
        @JsonSubTypes.Type(value = DeclareBlock.class, name = "DECLARE_BLOCK"),
        @JsonSubTypes.Type(value = CeaseBlock.class, name = "CEASE_BLOCK"),
        @JsonSubTypes.Type(value = DeclineBlocks.class, name = "DECLINE_BLOCKS"),
        @JsonSubTypes.Type(value = DeclareBlocked.class, name = "DECLARE_BLOCKED"),
        @JsonSubTypes.Type(value = PassActionImpulse.class, name = "PASS_ACTION_IMPULSE"),
        @JsonSubTypes.Type(value = CastVotes.class, name = "CAST_VOTES"),
        @JsonSubTypes.Type(value = CastBallot.class, name = "CAST_BALLOT"),
        @JsonSubTypes.Type(value = PassReferendumImpulse.class, name = "PASS_REFERENDUM_IMPULSE"),
        @JsonSubTypes.Type(value = DeclareManeuver.class, name = "DECLARE_MANEUVER"),
        @JsonSubTypes.Type(value = ChooseStrike.class, name = "CHOOSE_STRIKE"),
        @JsonSubTypes.Type(value = PreventDamage.class, name = "PREVENT_DAMAGE"),
        @JsonSubTypes.Type(value = DeclarePress.class, name = "DECLARE_PRESS"),
        @JsonSubTypes.Type(value = PassCombatImpulse.class, name = "PASS_COMBAT_IMPULSE"),
        @JsonSubTypes.Type(value = SendChatMessage.class, name = "SEND_CHAT_MESSAGE"),
        @JsonSubTypes.Type(value = GameStateMessage.class, name = "GAME_STATE"),
})
public interface GameMessage {
    /**
     * Returns the UUID of the target game.
     *
     * @return the game UUID
     */
    UUID gameId();

    /**
     * Returns the UUID of the player sending an inbound message, or receiving an outbound
     * message ({@code null} for spectator-bound outbound messages).
     *
     * @return the player UUID, or {@code null} for spectator outbound messages
     */
    UUID playerId();

    /**
     * Base builder for constructing {@link GameMessage} instances.
     *
     * @param <B> the self builder type
     */
    abstract class Builder<B extends Builder<B>> {
        private UUID gameId;
        private UUID playerId;

        /**
         * Protected default constructor for message builder.
         */
        protected Builder() {
        }

        /**
         * Returns this builder instance with proper generic typing.
         *
         * @return this builder
         */
        @SuppressWarnings("unchecked")
        protected B self() {
            return (B) this;
        }

        /**
         * Sets the target game identifier.
         *
         * @param gameId the game UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code gameId} is null
         */
        public B gameId(UUID gameId) {
            this.gameId = Objects.requireNonNull(gameId, "GameId is null");
            return self();
        }

        /**
         * Sets the player identifier.
         *
         * @param playerId the player UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code playerId} is null
         */
        public B playerId(UUID playerId) {
            this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
            return self();
        }

        /**
         * Returns the configured game ID.
         *
         * @return the game UUID
         */
        protected UUID gameId() {
            return gameId;
        }

        /**
         * Returns the configured player ID.
         *
         * @return the player UUID
         */
        protected UUID playerId() {
            return playerId;
        }

        /**
         * Builds and returns the concrete {@link GameMessage}.
         *
         * @return a new game message
         */
        public abstract GameMessage build();
    }
}
