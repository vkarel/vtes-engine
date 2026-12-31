package net.vekn.vtes.triggers;

import net.vekn.vtes.utils.DefinitionRepository;

import java.util.Collection;
import java.util.Map;

/**
 * Immutable in-memory repository for storing and looking up {@link TriggerDefinition} instances.
 */
public class TriggerDefinitionsRepository extends DefinitionRepository<TriggerDefinition>
        implements TriggerDefinitions {
    private static final TriggerDefinitionsRepository EMPTY = new TriggerDefinitionsRepository(Map.of());

    /**
     * Constructs a repository backed by the given map keyed by definition ID.
     *
     * @param definitions map of definition ID to {@link TriggerDefinition}, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public TriggerDefinitionsRepository(Map<String, TriggerDefinition> definitions) {
        super(definitions, "TriggerDefinition");
    }

    /**
     * Constructs a repository from a collection of trigger definitions.
     *
     * @param definitions collection of trigger definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public TriggerDefinitionsRepository(Collection<TriggerDefinition> definitions) {
        super(definitions, TriggerDefinition::id, "TriggerDefinition");
    }

    /**
     * Returns an empty trigger definitions repository.
     *
     * @return empty repository instance
     */
    public static TriggerDefinitionsRepository empty() {
        return EMPTY;
    }
}
