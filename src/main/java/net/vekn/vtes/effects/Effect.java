package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.GameOperation;

public interface Effect extends GameOperation {
    default boolean applicable(Game game) {
        return true;
    }

    @Override
    void apply(Game game);
}
