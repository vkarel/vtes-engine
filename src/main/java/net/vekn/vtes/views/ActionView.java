package net.vekn.vtes.views;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

/**
 * View projection representing an active action declared by a minion during the minion phase.
 */
public class ActionView extends View {

    /**
     * Constructs a new action view for the specified game and entity ID.
     *
     * @param game the game instance
     * @param entityId the UUID of the action entity
     */
    public ActionView(Game game, UUID entityId) {
        super(game, entityId);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.ACTION);
    }
}
