package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = ChooseGameAction.class, name = "CHOOSE_GAME_ACTION"),
        @JsonSubTypes.Type(value = ProvideGameActionArgument.class, name = "PROVIDE_GAME_ACTION_ARGUMENT"),
})
public interface GameMessage {
    UUID gameId();

    UUID playerId();

    void handle(GameMessageHandler handler);

    abstract class Builder<B extends Builder<B>> {
        private UUID gameId;
        private UUID playerId;

        protected Builder() {
        }

        @SuppressWarnings("unchecked")
        protected B self() {
            return (B) this;
        }

        public B gameId(UUID gameId) {
            this.gameId = Objects.requireNonNull(gameId, "GameId is null");
            return self();
        }

        public B playerId(UUID playerId) {
            this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
            return self();
        }

        protected UUID gameId() {
            return gameId;
        }

        protected UUID playerId() {
            return playerId;
        }

        public abstract GameMessage build();
    }
}
