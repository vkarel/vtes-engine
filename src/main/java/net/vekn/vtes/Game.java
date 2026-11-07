package net.vekn.vtes;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.exceptions.GameException;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.events.GameEventQueue;
import net.vekn.vtes.messages.GameInput;
import net.vekn.vtes.messages.GameMessage;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

public class Game {
    private final Environment environment;
    private final UUID id;
    private final Map<UUID, Entity> entities;
    private final Map<UUID, View> views;
    private final Set<UUID> dirtyEntities;
    private final GameEventQueue events;
    private final GameEventHandler handler;
    private final GameInput input;

    private Game(Environment environment, UUID id, Map<UUID, Entity> entities) {
        this.environment = Objects.requireNonNull(environment, "Environment is null");
        this.id = Objects.requireNonNull(id, "ID is null");
        this.entities = Objects.requireNonNull(entities, "Entities is null");
        this.views = constructViews(this.entities);
        this.dirtyEntities = new HashSet<>();
        this.events = new GameEventQueue();
        this.handler = new GameEventHandler(this);
        this.input = this::receiveMessage;
    }

    private void receiveMessage(UUID playerExternalId, GameMessage message) {
        Objects.requireNonNull(playerExternalId, "PlayerExternalId is null");
        Objects.requireNonNull(message, "Message is null");
        if (!id.equals(message.gameId())) {
            throw new GameException(id, "Invalid game ID: " + message.gameId());
        }
        PlayerView player = views.values().stream()
                .filter(view -> view.type().equals(EntityType.PLAYER))
                .map(view -> view.as(PlayerView.class))
                .filter(p -> playerExternalId.equals(p.playerExternalId()))
                .findFirst()
                .orElseThrow(() -> new GameException(id, "Player not found for external ID: " + playerExternalId));
        if (!player.id().equals(message.playerId())) {
            throw new GameException(id, "Player ID mismatch for external ID: " + playerExternalId);
        }
    }

    private Map<UUID, View> constructViews(Map<UUID, Entity> entities) {
        Map<UUID, View> views = new HashMap<>();
        for (Map.Entry<UUID, Entity> entry : entities.entrySet()) {
            views.put(entry.getKey(), environment.views().get(this, entry.getValue()));
        }
        return views;
    }

    public boolean handleEvent() {
        if (queue().isEmpty()) {
            return false;
        }
        handleEvent(queue().poll());
        return true;
    }

    protected void handleEvent(GameEvent event) {
        event.handle(handler);
    }

    public UUID id() {
        return id;
    }

    public Cards cards() {
        return environment.cards();
    }

    public View getView(UUID entityId) {
        if (!views.containsKey(entityId)) {
            throw new EntityException(id, entityId, "View not found");
        }
        return views.get(entityId);
    }

    public <T extends View> T getView(UUID entityId, Class<T> type) {
        return getView(entityId).as(type);
    }

    public Entity getEntity(UUID entityId) {
        if (!entities.containsKey(entityId)) {
            throw new EntityException(id, entityId, "Entity not found");
        }
        return entities.get(entityId);
    }

    public void markDirty(UUID entityId) {
        Objects.requireNonNull(entityId, "Entity ID is null");
        if (!entities.containsKey(entityId)) {
            throw new EntityException(id, entityId, "Entity not found");
        }
        dirtyEntities.add(entityId);
    }

    void markDirty(View view) {
        Objects.requireNonNull(view, "View is null");
        markDirty(view.id());
    }

    void markDirty(Entity entity) {
        Objects.requireNonNull(entity, "Entity is null");
        markDirty(entity.id());
    }

    boolean isDirty(UUID entityId) {
        return dirtyEntities.contains(entityId);
    }

    boolean isDirty(View view) {
        return view != null && isDirty(view.id());
    }

    boolean isDirty(Entity entity) {
        return entity != null && isDirty(entity.id());
    }

    Set<UUID> dirtyEntities() {
        return Collections.unmodifiableSet(dirtyEntities);
    }

    boolean hasDirtyEntities() {
        return !dirtyEntities.isEmpty();
    }

    void clearDirty() {
        dirtyEntities.clear();
    }

    void clearDirty(UUID entityId) {
        dirtyEntities.remove(entityId);
    }

    public void applyOperation(GameOperation operation) {
        operation.apply(this);
    }

    public void registerEntity(Entity entity) {
        Objects.requireNonNull(entity, "Entity is null");
        entities.put(entity.id(), entity);
        views.put(entity.id(), environment.views().get(this, entity));
        markDirty(entity.id());
    }

    public void removeEntity(UUID entityId) {
        Objects.requireNonNull(entityId, "Entity ID is null");
        entities.remove(entityId);
        views.remove(entityId);
        dirtyEntities.remove(entityId);
    }

    public Stream<View> views() {
        return views.values().stream();
    }

    public GameEventQueue queue() {
        return events;
    }

    public GameInput input() {
        return input;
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
            if (environment == null) {
                throw new IllegalStateException("Environment is null");
            }
            if (id == null) {
                id = UUID.randomUUID();
            }
            return new Game(environment, id, entities);
        }
    }
}
