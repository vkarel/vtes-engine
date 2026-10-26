package net.vekn.vtes;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.model.Entity;

public class Game {
    private final Environment environment;
    private final UUID id;
    private final Map<UUID, Entity> entities;

    private Game(Environment environment, UUID id, Map<UUID, Entity> entities) {
        this.environment = Objects.requireNonNull(environment, "Environment is null");
        this.id = Objects.requireNonNull(id, "ID is null");
        this.entities = Objects.requireNonNull(entities, "Entities is null");
    }

    public UUID id() {
        return id;
    }

    public Cards cards() {
        return environment.cards();
    }

    public Entity getEntity(UUID entityId) {
        if(!entities.containsKey(entityId)) {
            throw new EntityException(id, entityId, "Not found");
        }
        return entities.get(entityId);
    }

    public void applyOperation(GameOperation operation) {
        operation.apply(this);
    }

    public static final class Builder {
        private Environment environment;
        private UUID id;
        private final Map<UUID, Entity> entities = new HashMap<>();

        public Builder() {
        }
        
        public Builder environment(Environment environment) {
            this.environment = Objects.requireNonNull(environment, "Environment is null");
            return this;
        }

        public Builder id(UUID id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        public Builder entity(Entity entity) {
            Objects.requireNonNull(entity, "Entity is null");
            this.entities.put(entity.id(), entity);
            return this;
        }

        public Game build() {
            if(environment == null) {
                throw new IllegalStateException("Environment is null");
            }
            if(id == null) {
                id = UUID.randomUUID();
            }
            return new Game(environment, id, entities);
        }
    }
}
