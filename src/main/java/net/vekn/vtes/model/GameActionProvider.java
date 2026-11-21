package net.vekn.vtes.model;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;

/**
 * Provider interface for objects (such as cards) that declare intrinsic self
 * game actions and/or game actions granted to other in-play permanents.
 */
public interface GameActionProvider {
    /**
     * Returns the list of intrinsic game action definition identifiers assigned
     * directly to the view backed by this provider.
     *
     * @return list of self game action IDs
     */
    List<String> gameActionIds();

    /**
     * Resolves and returns a stream of intrinsic {@link GameActionDefinition}
     * instances for this object within the specified game.
     *
     * @param game the game context to resolve action definitions from
     * @return stream of resolved self game action definitions
     */
    default Stream<GameActionDefinition> gameActions(Game game) {
        return gameActionIds().stream()
                .map(gaId -> game.gameActionDefinitions().findById(gaId))
                .flatMap(Optional::stream);
    }

    /**
     * Returns the list of game action definition identifiers provided by this
     * object while in play to qualifying permanents (its host when attached, or
     * matching in-play permanents when unattached).
     *
     * @return list of provided game action IDs
     */
    default List<String> providedGameActionIds() {
        return List.of();
    }

    /**
     * Resolves and returns a stream of {@link GameActionDefinition} instances
     * provided to target permanents within the specified game.
     *
     * @param game the game context to resolve action definitions from
     * @return stream of resolved provided game action definitions
     */
    default Stream<GameActionDefinition> providedGameActions(Game game) {
        return providedGameActionIds().stream()
                .map(gaId -> game.gameActionDefinitions().findById(gaId))
                .flatMap(Optional::stream);
    }
}
