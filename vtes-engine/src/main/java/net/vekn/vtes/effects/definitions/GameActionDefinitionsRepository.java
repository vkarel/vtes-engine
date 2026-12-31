package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.utils.DefinitionRepository;

import java.util.Collection;
import java.util.Map;

/**
 * Immutable in-memory repository for storing and looking up {@link GameActionDefinition}s.
 */
public class GameActionDefinitionsRepository extends DefinitionRepository<GameActionDefinition>
        implements GameActionDefinitions {

    /**
     * Constructs a repository with a map of action definitions.
     *
     * @param definitions the map of action ID to definition
     */
    public GameActionDefinitionsRepository(Map<String, GameActionDefinition> definitions) {
        super(definitions, "GameActionDefinition");
    }

    /**
     * Constructs a repository from a collection of action definitions.
     *
     * @param definitions the collection of definitions
     */
    public GameActionDefinitionsRepository(Collection<GameActionDefinition> definitions) {
        super(definitions, GameActionDefinition::id, "GameActionDefinition");
    }
}

