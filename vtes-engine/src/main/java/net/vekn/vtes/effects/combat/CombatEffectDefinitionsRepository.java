package net.vekn.vtes.effects.combat;

import net.vekn.vtes.utils.DefinitionRepository;

import java.util.Collection;
import java.util.Map;

/**
 * Immutable in-memory repository for storing and looking up {@link CombatEffectDefinition} instances.
 */
public class CombatEffectDefinitionsRepository extends DefinitionRepository<CombatEffectDefinition>
        implements CombatEffectDefinitions {
    private static final CombatEffectDefinitionsRepository EMPTY =
            new CombatEffectDefinitionsRepository(Map.of());

    /**
     * Constructs a repository backed by the given map keyed by definition ID.
     *
     * @param definitions map of definition ID to {@link CombatEffectDefinition}, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public CombatEffectDefinitionsRepository(Map<String, CombatEffectDefinition> definitions) {
        super(definitions, "CombatEffectDefinition");
    }

    /**
     * Constructs a repository from a collection of combat effect definitions.
     *
     * @param definitions collection of definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public CombatEffectDefinitionsRepository(Collection<CombatEffectDefinition> definitions) {
        super(definitions, CombatEffectDefinition::id, "CombatEffectDefinition");
    }

    /**
     * Returns an empty combat effect definitions repository.
     *
     * @return empty repository instance
     */
    public static CombatEffectDefinitionsRepository empty() {
        return EMPTY;
    }
}
