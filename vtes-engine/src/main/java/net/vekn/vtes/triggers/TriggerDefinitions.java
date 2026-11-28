package net.vekn.vtes.triggers;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Registry interface for retrieving {@link TriggerDefinition} instances by ID.
 */
public interface TriggerDefinitions {

    /**
     * Finds a trigger definition by its identifier.
     *
     * @param id trigger definition identifier
     * @return matching trigger definition
     * @throws NoSuchElementException if no definition with {@code id} is registered
     */
    TriggerDefinition byId(String id);

    /**
     * Optionally finds a trigger definition by its identifier without throwing when undefined.
     *
     * @param id trigger definition identifier, may be null
     * @return an {@link Optional} containing the definition if registered, or empty otherwise
     */
    default Optional<TriggerDefinition> findById(String id) {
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
