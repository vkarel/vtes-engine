package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;

public class GameView extends View<GameView> {
    public static final String ROUND = "ROUND";
    public static final String ACTIVE_PLAYER = "ACTIVE_PLAYER";

    public GameView(Game game) {
        super(game, game.id());
    }

    @Override
    protected void copyBaseAttributes() {
        
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.GAME);
    }
}
