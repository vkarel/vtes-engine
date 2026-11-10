package net.vekn.vtes.model;

import java.util.List;
import java.util.stream.Stream;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;

public interface GameActionProvider {
    List<String> gameActionIds();

    default Stream<GameActionDefinition> gameActions(Game game) {
        return gameActionIds().stream()
                .map(gaId -> game.gameActionDefinitions().byId(gaId));
    }
}
