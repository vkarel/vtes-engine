package net.vekn.vtes.effects;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;

public class GameActionDefinitionsRepository implements GameActionDefinitions {
    private final Map<String, GameActionDefinition> definitions;

    public GameActionDefinitionsRepository(Map<String, GameActionDefinition> definitions) {
        this.definitions = Map.copyOf(Objects.requireNonNull(definitions, "Definitions is null"));
    }

    public GameActionDefinitionsRepository(Collection<GameActionDefinition> definitions) {
        Objects.requireNonNull(definitions, "Definitions is null");
        Map<String, GameActionDefinition> map = new HashMap<>();
        for (GameActionDefinition def : definitions) {
            Objects.requireNonNull(def, "GameActionDefinition is null");
            map.put(def.id(), def);
        }
        this.definitions = Map.copyOf(map);
    }

    @Override
    public GameActionDefinition byId(String id) {
        if (definitions.containsKey(id)) {
            return definitions.get(id);
        }
        throw new NoSuchElementException("GameActionDefinition '" + id + "' not defined");
    }
}

