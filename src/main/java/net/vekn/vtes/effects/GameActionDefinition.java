package net.vekn.vtes.effects;

import java.util.List;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.View;

public interface GameActionDefinition {
    String id();

    default String name() {
        return id();
    }

    default GameActionType type() {
        return GameActionType.ACTION;
    }

    default List<GameActionArgument> arguments() {
        return List.of();
    }

    default boolean isApplicable(Game game, View subject) {
        return true;
    }

    default void evaluate(Game game, GameActionView actionView) {
    }
}
