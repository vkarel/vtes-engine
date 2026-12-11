package net.vekn.vtes.effects.definitions;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Registry interface for retrieving {@link GameActionDefinition} instances by ID.
 */
public interface GameActionDefinitions {

    /**
     * Finds a game action definition by its identifier.
     *
     * @param id the action identifier
     * @return the matching game action definition
     */
    GameActionDefinition byId(String id);

    /**
     * Optionally finds a game action definition by its identifier without throwing
     * when undefined.
     *
     * @param id the action identifier
     * @return an {@link Optional} containing the definition if registered, or empty otherwise
     */
    default Optional<GameActionDefinition> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(byId(id));
        } catch (NoSuchElementException ignored) {
            return Optional.empty();
        }
    }
}
