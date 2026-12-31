package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.utils.DefinitionRepository;

import java.util.Collection;
import java.util.Map;

/**
 * Immutable in-memory repository for storing and looking up {@link ActionEffectDefinition}
 * instances.
 */
public class ActionEffectDefinitionsRepository extends DefinitionRepository<ActionEffectDefinition>
        implements ActionEffectDefinitions {

    /**
     * Constructs a repository with a map of action effect definitions keyed by ID.
     *
     * @param definitions the map of action effect definition ID to definition, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public ActionEffectDefinitionsRepository(Map<String, ActionEffectDefinition> definitions) {
        super(definitions, "ActionEffectDefinition");
    }

    /**
     * Constructs a repository from a collection of action effect definitions.
     *
     * @param definitions the collection of definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public ActionEffectDefinitionsRepository(Collection<ActionEffectDefinition> definitions) {
        super(definitions, ActionEffectDefinition::id, "ActionEffectDefinition");
    }
}
