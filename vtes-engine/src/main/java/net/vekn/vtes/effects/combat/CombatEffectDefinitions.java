package net.vekn.vtes.effects.combat;

import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Registry interface for retrieving {@link CombatEffectDefinition} instances by ID.
 */
public interface CombatEffectDefinitions {

    /**
     * Finds a combat effect definition by its identifier.
     *
     * @param id the combat effect definition identifier
     * @return the matching combat effect definition
     * @throws NoSuchElementException if no definition with {@code id} is registered
     */
    CombatEffectDefinition byId(String id);

    /**
     * Optionally finds a combat effect definition by its identifier without throwing when undefined.
     *
     * @param id the combat effect definition identifier
     * @return an {@link Optional} containing the definition if registered, or empty otherwise
     */
    default Optional<CombatEffectDefinition> findById(String id) {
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
