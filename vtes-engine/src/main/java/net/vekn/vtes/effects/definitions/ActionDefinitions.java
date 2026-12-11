package net.vekn.vtes.effects.definitions;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Registry interface for retrieving {@link ActionDefinition} instances by ID.
 */
public interface ActionDefinitions {

    /**
     * Finds an action definition by its identifier.
     *
     * @param id the action definition identifier
     * @return the matching action definition
     * @throws NoSuchElementException if no definition with {@code id} is registered
     */
    ActionDefinition byId(String id);

    /**
     * Optionally finds an action definition by its identifier without throwing
     * when undefined.
     *
     * @param id the action definition identifier
     * @return an {@link Optional} containing the definition if registered, or empty otherwise
     */
    default Optional<ActionDefinition> findById(String id) {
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
