package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.GameActionView;

public interface CardEffect {
    String id();

    default boolean isApplicable(Game game, GameActionView actionView) {
        return true;
    }

    default void evaluate(Game game, GameActionView actionView) {
    }

    default void apply(Game game, GameActionView actionView) {
    }
}
