package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.utils.DefinitionRepository;

import java.util.Collection;
import java.util.Map;

/**
 * Immutable in-memory repository for storing and looking up {@link ReferendumDefinition} instances.
 */
public class ReferendumDefinitionsRepository extends DefinitionRepository<ReferendumDefinition>
        implements ReferendumDefinitions {

    /**
     * Constructs a repository with a map of referendum definitions keyed by ID.
     *
     * @param definitions the map of referendum definition ID to definition, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public ReferendumDefinitionsRepository(Map<String, ReferendumDefinition> definitions) {
        super(definitions, "ReferendumDefinition");
    }

    /**
     * Constructs a repository from a collection of referendum definitions.
     *
     * @param definitions the collection of definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public ReferendumDefinitionsRepository(Collection<ReferendumDefinition> definitions) {
        super(definitions, ReferendumDefinition::id, "ReferendumDefinition");
    }
}
