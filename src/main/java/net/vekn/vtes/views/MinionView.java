package net.vekn.vtes.views;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

public class MinionView extends View {
    public MinionView(Game game, UUID entityId) {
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
        return getEntity().type().equals(EntityType.MINION);
    }

    @Override
    protected void recalculate() {
    }
}
