package net.vekn.vtes.effects;

import net.vekn.vtes.Game;

public interface Effect {
    boolean applicable(Game game);

    void apply(Game game);
}
