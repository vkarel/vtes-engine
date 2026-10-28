package net.vekn.vtes.views;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

public class UncontrolledView extends View {
    public UncontrolledView(Game game, UUID entityId) {
        super(game, entityId);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type() == EntityType.UNCONTROLLED;
    }

    @Override
    protected void copyBaseAttributes() {

    }

}
