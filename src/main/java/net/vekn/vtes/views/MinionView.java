package net.vekn.vtes.views;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;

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

    public int blood() {
        return optionalInteger(Attributes.BLOOD, 0);
    }

    public int capacity() {
        return optionalInteger(Attributes.CAPACITY, 0);
    }

    public boolean isLocked() {
        return optionalBoolean(Attributes.LOCKED, false);
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.MINION);
    }
}
