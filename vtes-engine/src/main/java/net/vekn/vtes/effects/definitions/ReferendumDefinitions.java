package net.vekn.vtes.effects.definitions;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Registry interface for retrieving {@link ReferendumDefinition} instances by ID.
 */
public interface ReferendumDefinitions {

    /**
     * Finds a referendum definition by its identifier.
     *
     * @param id the referendum definition identifier
     * @return the matching referendum definition
     * @throws NoSuchElementException if no definition with {@code id} is registered
     */
    ReferendumDefinition byId(String id);

    /**
     * Optionally finds a referendum definition by its identifier without throwing
     * when undefined.
     *
     * @param id the referendum definition identifier
     * @return an {@link Optional} containing the definition if registered, or empty otherwise
     */
    default Optional<ReferendumDefinition> findById(String id) {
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
