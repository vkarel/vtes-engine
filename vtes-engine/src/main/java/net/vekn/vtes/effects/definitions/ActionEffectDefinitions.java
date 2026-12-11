package net.vekn.vtes.effects.definitions;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Registry interface for retrieving {@link ActionEffectDefinition} instances by ID.
 */
public interface ActionEffectDefinitions {

    /**
     * Finds an action effect definition by its identifier.
     *
     * @param id the action effect definition identifier
     * @return the matching action effect definition
     * @throws NoSuchElementException if no definition with {@code id} is registered
     */
    ActionEffectDefinition byId(String id);

    /**
     * Optionally finds an action effect definition by its identifier without throwing
     * when undefined.
     *
     * @param id the action effect definition identifier
     * @return an {@link Optional} containing the definition if registered, or empty otherwise
     */
    default Optional<ActionEffectDefinition> findById(String id) {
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
