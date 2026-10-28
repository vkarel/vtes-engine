package net.vekn.vtes.views;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

public class ActionView extends View {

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

    @Override
    protected void recalculate() {
    }
}
