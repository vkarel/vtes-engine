package net.vekn.vtes.effects;

import java.util.List;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.views.GameActionView;

public interface GameActionDefinition {
    String id();

    default String name() {
        return id();
    }

    default GameWindow window() {
        return GameWindow.MINION_PHASE_ACTION;
    }

    default List<GameActionArgument> arguments() {
        return List.of();
    }

    default boolean isApplicable(Game game, GameActionView actionView) {
        return true;
    }

    default List<CardEffect> effects(Game game, GameActionView actionView) {
        return List.of();
    }
}
