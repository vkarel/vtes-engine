package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.utils.DefinitionRepository;

import java.util.Collection;
import java.util.Map;

/**
 * Immutable in-memory repository for storing and looking up {@link ActionDefinition} instances.
 */
public class ActionDefinitionsRepository extends DefinitionRepository<ActionDefinition>
        implements ActionDefinitions {

    /**
     * Constructs a repository with a map of action definitions keyed by ID.
     *
     * @param definitions the map of action definition ID to definition, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public ActionDefinitionsRepository(Map<String, ActionDefinition> definitions) {
        super(definitions, "ActionDefinition");
    }

    /**
     * Constructs a repository from a collection of action definitions.
     *
     * @param definitions the collection of definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public ActionDefinitionsRepository(Collection<ActionDefinition> definitions) {
        super(definitions, ActionDefinition::id, "ActionDefinition");
    }
}
