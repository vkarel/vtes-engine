package net.vekn.vtes.views;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

public class PlayerView extends View<PlayerView> {
    public static final String PLAYER_NAME = "name";
    public static final String POOL = "pool";
    public static final String HAND_SIZE = "handSize";
    public static final String PREY = "prey";
    public static final String PREDATOR = "predator";

    public PlayerView(Game game, UUID entityId) {
        super(game, entityId);
    }

    public String name() {
        return get(PLAYER_NAME);
    }

    public int pool() {
        return getInteger(POOL);
    }

    public int handSize() {
        return getInteger(HAND_SIZE);
    }

    public UUID preyId() {
        return getId(PREY);
    }

    public UUID predatorId() {
        return getId(PREDATOR);
    }

    @Override
    protected void copyBaseAttributes() {
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.PLAYER);
    }
}
