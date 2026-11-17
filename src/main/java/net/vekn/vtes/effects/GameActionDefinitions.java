package net.vekn.vtes.effects;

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
}

