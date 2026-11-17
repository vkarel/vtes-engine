package net.vekn.vtes.model;

import java.util.List;
import java.util.stream.Stream;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;

/**
 * Provider interface for objects (such as cards) that offer game actions.
 */
public interface GameActionProvider {
    /**
     * Returns the list of game action definition identifiers provided by this object.
     *
     * @return list of game action IDs
     */
    List<String> gameActionIds();

    /**
     * Resolves and returns a stream of {@link GameActionDefinition} instances
     * provided by this object within the specified game.
     *
     * @param game the game context to resolve action definitions from
     * @return stream of resolved game action definitions
     */
    default Stream<GameActionDefinition> gameActions(Game game) {
        return gameActionIds().stream()
                .map(gaId -> game.gameActionDefinitions().byId(gaId));
    }
}
