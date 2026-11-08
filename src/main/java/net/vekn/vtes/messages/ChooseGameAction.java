package net.vekn.vtes.messages;

import java.util.Objects;
import java.util.UUID;

public class ChooseGameAction implements GameMessage {
    private final UUID gameId;
    private final UUID playerId;
    private final String actionId;

    private ChooseGameAction(UUID gameId, UUID playerId, String actionId) {
        this.gameId = Objects.requireNonNull(gameId, "GameId is null");
        this.playerId = Objects.requireNonNull(playerId, "PlayerId is null");
        this.actionId = Objects.requireNonNull(actionId, "ActionId is null");
    }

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

    public String actionId() {
        return actionId;
    }

    @Override
    public void handle(GameMessageHandler handler) {
        handler.handleChooseGameAction(this);
    }

    public static final class Builder extends GameMessage.Builder<Builder> {
        private String actionId;

        public Builder() {
        }

        public Builder actionId(String actionId) {
            this.actionId = Objects.requireNonNull(actionId, "ActionId is null");
            return this;
        }

        @Override
        public ChooseGameAction build() {
            return new ChooseGameAction(gameId(), playerId(), actionId);
        }
    }
}
