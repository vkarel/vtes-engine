package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.GameActionProvider;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;

public class PermanentView extends View {
    public PermanentView(Game game, UUID entityId) {
        super(game, entityId);
    }

    @Override
    public PlayerView owner() {
        return game().getView(ownerId(), PlayerView.class);
    }

    @Override
    public PlayerView controller() {
        return game().getView(controllerId(), PlayerView.class);
    }

    public List<GameActionDefinition> actions() {
        if (optionalString(Attributes.CARD_ID).isEmpty()) {
            return List.of();
        }
        Card card = card();
        if (card == null || card.actionProviders() == null) {
            return List.of();
        }
        List<GameActionDefinition> result = new ArrayList<>();
        for (GameActionProvider provider : card.actionProviders()) {
            result.addAll(provider.getActions(game(), this));
        }
        return Collections.unmodifiableList(result);
    }

    public List<GameActionDefinition> availableActions() {
        GameView gameView = game().getView(game().id(), GameView.class);
        GameWindow currentWindow = gameView.currentWindow();
        UUID activePlayerId = gameView.activePlayerId();
        if (!controllerId().equals(activePlayerId)
                && currentWindow != GameWindow.REACTION_WINDOW
                && currentWindow != GameWindow.COMBAT_ROUND) {
            return List.of();
        }
        return actions().stream()
                .filter(def -> def.window() == null || def.window() == currentWindow)
                .toList();
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type() == EntityType.PERMANENT;
    }

    @Override
    public void recalculate() {
    }
}
