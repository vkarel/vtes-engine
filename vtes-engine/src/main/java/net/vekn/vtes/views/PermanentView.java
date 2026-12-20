package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

import java.util.UUID;

/**
 * View projection representing a card attached to another card or minion as a permanent
 * (e.g., equipment, retainers).
 */
public class PermanentView extends View {

    /**
     * Constructs a new permanent view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the permanent entity
     */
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

    @Override
    protected boolean typeAssert() {
        return getEntity().type() == EntityType.PERMANENT;
    }
}
