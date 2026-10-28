package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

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

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.GAME);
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
    protected void recalculate() {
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
