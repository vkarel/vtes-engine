package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;

public class GameView extends View {
    private List<PlayerView> players;

    public GameView(Game game, UUID gameId) {
        super(game, gameId);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    public PlayerView player(UUID playerId) {
        return game().getView(playerId, PlayerView.class);
    }

    public UUID activePlayerId() {
        return mandatoryId(Attributes.ACTIVE_PLAYER);
    }

    public PlayerView activePlayer() {
        return player(activePlayerId());
    }

    public void setActivePlayer(UUID playerId) {
        Objects.requireNonNull(playerId, "PlayerId is null");
        set(Attributes.ACTIVE_PLAYER, playerId);
    }

    public GameWindow currentWindow() {
        return optionalEnum(Attributes.GAME_WINDOW, GameWindow.class, GameWindow.UNLOCK_PHASE);
    }

    public void setWindow(GameWindow window) {
        Objects.requireNonNull(window, "GameWindow is null");
        set(Attributes.GAME_WINDOW, window);
    }

    public void nextPhase() {
        GameWindow current = currentWindow();
        switch (current) {
            case UNLOCK_PHASE -> setWindow(GameWindow.MASTER_PHASE);
            case MASTER_PHASE -> setWindow(GameWindow.MINION_PHASE_ACTION);
            case MINION_PHASE_ACTION -> setWindow(GameWindow.INFLUENCE_PHASE);
            case INFLUENCE_PHASE -> setWindow(GameWindow.DISCARD_PHASE);
            case DISCARD_PHASE -> nextTurn();
            default -> setWindow(GameWindow.MINION_PHASE_ACTION);
        }
    }

    public void nextTurn() {
        PlayerView active = activePlayer();
        set(Attributes.ACTIVE_PLAYER, active.preyId());
        setWindow(GameWindow.UNLOCK_PHASE);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.GAME);
    }

    public GameActionView newGameAction(ChooseGameAction message) {
        Objects.requireNonNull(message, "Message is null");

        UUID actionEntityId = UUID.randomUUID();
        UUID controllerId = message.actingEntityId() != null
                ? game().getView(message.actingEntityId()).controllerId()
                : activePlayerId();

        Entity.Builder builder = Entity.builder()
                .id(actionEntityId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, controllerId)
                .attribute(Attributes.CONTROLLER, controllerId)
                .attribute(Attributes.ACTION_NAME, message.actionId())
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, "0");

        if (message.actingEntityId() != null) {
            builder.attribute(Attributes.ACTING_MINION, message.actingEntityId().toString());
        }

        optionalId(Attributes.GAME_ACTION).ifPresent(parentActionId -> {
            builder.attribute(Attributes.PARENT, parentActionId.toString());
        });

        Entity actionEntity = builder.build();
        game().registerEntity(actionEntity);

        set(Attributes.GAME_ACTION, actionEntityId);

        GameActionView actionView = game().getView(actionEntityId, GameActionView.class);

        return actionView;
    }

    public Optional<GameActionView> currentGameAction() {
        return optionalId(Attributes.GAME_ACTION)
                .map(id -> game().getView(id, GameActionView.class));
    }

    public void clearGameAction() {
        optionalId(Attributes.GAME_ACTION).ifPresent(actionId -> {
            getEntity().set(Attributes.GAME_ACTION, null);
            markDirty();
        });
    }

    protected List<PlayerView> fetchPlayers() {
        return game().views().filter(view -> view.type().equals(EntityType.PLAYER))
                .map(v -> v.as(PlayerView.class))
                .toList();
    }

    public List<PlayerView> players() {
        return this.players;
    }

    @Override
    public void recalculate() {
        this.players = new ArrayList<>(fetchPlayers());
    }

    public void randomOrder() {
        Objects.requireNonNull(players, "Players is null");
        Collections.shuffle(players);
        for (int i = 0; i < players.size(); i++) {
            if (i == 0)
                set(Attributes.ACTIVE_PLAYER, players.get(i).id());
            players.get(i).set(Attributes.PREDATOR, players.get((i + 1) % players.size()).id());
            players.get(i).set(Attributes.PREY, players.get((i - 1 + players.size()) % players.size()).id());
        }
    }

    public void oustPlayer(PlayerView player) {
        Objects.requireNonNull(player, "Player is null");

        int victoryPoints = 1;
        UUID oustedPlayerId = player.id();
        UUID predatorId = player.predatorId();
        UUID preyId = player.preyId();

        PlayerView predator = player(predatorId);

        // remove ousted player from circle
        predator.set(Attributes.PREY, preyId);
        player(preyId).set(Attributes.PREDATOR, predatorId);

        if (oustedPlayerId.equals(activePlayerId())) {
            set(Attributes.ACTIVE_PLAYER, preyId);
        }

        // clear everything controlled by ousted player
        if (predatorId.equals(preyId)) {
            victoryPoints += 1;

            // game ended
        }

        // award victory points to predator
        predator.set(Attributes.VICTORY_POINTS, predator.victoryPoints() + victoryPoints);
    }
}
