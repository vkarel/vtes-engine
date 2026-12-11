package net.vekn.vtes.effects.combat;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable in-memory repository for storing and looking up {@link CombatEffectDefinition} instances.
 */
public class CombatEffectDefinitionsRepository implements CombatEffectDefinitions {
    private static final CombatEffectDefinitionsRepository EMPTY =
            new CombatEffectDefinitionsRepository(Map.of());

    private final Map<String, CombatEffectDefinition> definitions;

    /**
     * Constructs a repository backed by the given map keyed by definition ID.
     *
     * @param definitions map of definition ID to {@link CombatEffectDefinition}, must not be null
     * @throws NullPointerException if {@code definitions} is null
     */
    public CombatEffectDefinitionsRepository(Map<String, CombatEffectDefinition> definitions) {
        this.definitions = Map.copyOf(Objects.requireNonNull(definitions, "Definitions is null"));
    }

    /**
     * Constructs a repository from a collection of combat effect definitions.
     *
     * @param definitions collection of definitions, must not be null
     * @throws NullPointerException if {@code definitions} or any element is null
     */
    public CombatEffectDefinitionsRepository(Collection<CombatEffectDefinition> definitions) {
        Objects.requireNonNull(definitions, "Definitions is null");
        Map<String, CombatEffectDefinition> map = new HashMap<>();
        for (CombatEffectDefinition def : definitions) {
            Objects.requireNonNull(def, "CombatEffectDefinition is null");
            map.put(def.id(), def);
        }
        this.definitions = Map.copyOf(map);
    }

    /**
     * Returns an empty combat effect definitions repository.
     *
     * @return empty repository instance
     */
    public static CombatEffectDefinitionsRepository empty() {
        return EMPTY;
    }

    @Override
    public CombatEffectDefinition byId(String id) {
        if (id != null && definitions.containsKey(id)) {
            return definitions.get(id);
        }
        throw new NoSuchElementException("CombatEffectDefinition '" + id + "' not defined");
    }

    @Override
    public Optional<CombatEffectDefinition> findById(String id) {
        return id != null ? Optional.ofNullable(definitions.get(id)) : Optional.empty();
    }
}
