package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

import java.util.UUID;

/**
 * View projection representing an uncontrolled vampire or card residing in a player's
 * uncontrolled region during the influence phase.
 */
public class UncontrolledView extends View {

    /**
     * Constructs a new uncontrolled view for the specified game and entity ID.
     *
     * @param game     the game instance
     * @param entityId the UUID of the uncontrolled entity
     */
    public UncontrolledView(Game game, UUID entityId) {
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
        return getEntity().type() == EntityType.UNCONTROLLED;
    }
}
