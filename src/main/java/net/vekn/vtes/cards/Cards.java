package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.GameActionDefinition;

/**
 * Registry interface for retrieving card definitions by ID.
 */
public interface Cards {

    /**
     * Looks up a card definition by its identifier.
     *
     * @param id card id
     * @return the card definition
     */
    Card byId(String id);

    /**
     * Returns all {@link GameActionDefinition} instances declared directly by
     * cards stored in this repository.
     *
     * @return list of card-defined game action definitions
     */
    default List<GameActionDefinition> gameActionDefinitions() {
        return List.of();
    }
}
