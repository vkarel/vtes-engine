package net.vekn.vtes.effects;

import java.util.List;

import net.vekn.vtes.Game;
import net.vekn.vtes.views.View;

public interface GameActionDefinition {
    String id();

    default String name() {
        return id();
    }

    default List<GameActionArgument> arguments() {
        return List.of();
    }

    default boolean isApplicable(Game game, View subject) {
        return true;
    }
}
