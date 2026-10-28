package net.vekn.vtes.views;

import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

public class GameView extends View {
    public static final String ROUND = "ROUND";
    public static final String ACTIVE_PLAYER = "ACTIVE_PLAYER";

    public GameView(Game game, UUID gameId) {
        super(game, gameId);
    }

    @Override
    protected void copyBaseAttributes() {

    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.GAME);
    }
}
