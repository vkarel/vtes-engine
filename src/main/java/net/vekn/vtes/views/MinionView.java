package net.vekn.vtes.views;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

public class MinionView extends View<MinionView> {
    public MinionView(Game game, UUID entityId) {
        super(game, entityId);
    }

    @Override
    protected void copyBaseAttributes() {
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.MINION);
    }
}
