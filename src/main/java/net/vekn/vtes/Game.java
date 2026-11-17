package net.vekn.vtes;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.effects.GameActionDefinitions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.events.GameEventQueue;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.exceptions.GameException;
import net.vekn.vtes.messages.GameInput;
import net.vekn.vtes.messages.GameMessageHandler;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.View;

public class Game implements EntitiesProvider {
    private static final TypeReference<List<Entity>> ENTITY_LIST_TYPE = new TypeReference<>() {
    };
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
        this.input = new GameMessageHandler(this);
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
        event.handle(this, handler);
    }

    public UUID id() {
        return id;
    }

    public GameView view() {
        return getView(id, GameView.class);
    }

    public Cards cards() {
        return environment.cards();
    }

    public GameActionDefinitions gameActionDefinitions() {
        return environment.gameActionDefinitions();
    }

    public DeckValidator deckValidator() {
        return environment.deckValidator();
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

    public boolean checkContest(View enteringView) {
        Objects.requireNonNull(enteringView, "enteringView is null");
        Card card = enteringView.card();
        if (card == null || !card.isUnique()) {
            return false;
        }

        String cardId = enteringView.cardId();
        List<View> matches = views()
                .filter(v -> !v.id().equals(enteringView.id()))
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.isInPlay() || v.isContested())
                .toList();

        if (!matches.isEmpty()) {
            for (View match : matches) {
                match.contest();
            }
            enteringView.contest();
            return true;
        }
        return false;
    }

    public void removeEntity(UUID entityId) {
        Objects.requireNonNull(entityId, "Entity ID is null");
        entities.remove(entityId);
        views.remove(entityId);
        dirtyEntities.remove(entityId);
    }

    public boolean removeGameAction(GameActionView action) {
        Objects.requireNonNull(action, "GameActionView is null");
        GameView gameView = view();
        UUID parentId = action.optionalId(Attributes.PARENT).orElse(null);
        if (gameView.optionalId(Attributes.GAME_ACTION).map(currActionId -> currActionId.equals(action.id())).orElse(false)) {
            if (parentId != null) {
                gameView.set(Attributes.GAME_ACTION, parentId);
            } else {
                gameView.clearGameAction();
            }
        }
        action.set(Attributes.PARENT, (UUID) null);
        removeEntity(action.id());
        return gameView.optionalId(Attributes.GAME_ACTION).isEmpty();
    }

    public boolean removeGameAction(UUID actionId) {
        Objects.requireNonNull(actionId, "Action ID is null");
        return removeGameAction(getView(actionId, GameActionView.class));
    }

    public Stream<View> views() {
        return views.values().stream();
    }

    @Override
    public Collection<Entity> entities() {
        return Collections.unmodifiableCollection(entities.values());
    }

    @Override
    public Stream<Entity> stream() {
        return entities.values().stream();
    }

    public void reconcile() {
        views.values().forEach(View::reconcile);
    }

    public String toJson() {
        try {
            return environment.objectMapper().writeValueAsString(entities.values());
        } catch (JsonProcessingException e) {
            throw new GameException(id, "Failed to serialize game entities to JSON", e);
        }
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

        public Builder playerDeck(UUID playerId, Deck deck) {
            Objects.requireNonNull(playerId, "Player ID is null");
            Objects.requireNonNull(deck, "Deck is null");
            if (environment == null) {
                throw new IllegalStateException("Environment is null");
            }
            if (!environment.deckValidator().validate(deck, environment.cards())) {
                throw new IllegalArgumentException("Invalid deck for player " + playerId);
            }

            int cryptIndex = 0;
            int libraryIndex = 0;
            for (Map.Entry<String, Integer> entry : deck.cards().entrySet()) {
                String cardId = entry.getKey();
                int count = entry.getValue();
                Card card = environment.cards().byId(cardId);
                boolean isCrypt = card.isCrypt();
                Region region = isCrypt ? Region.CRYPT : Region.LIBRARY;

                for (int i = 0; i < count; i++) {
                    int index = isCrypt ? cryptIndex++ : libraryIndex++;
                    Entity cardEntity = Entity.builder()
                            .type(EntityType.CARD)
                            .attribute(Attributes.OWNER, playerId)
                            .attribute(Attributes.CONTROLLER, playerId)
                            .attribute(Attributes.CARD_ID, cardId)
                            .attribute(Attributes.REGION, region)
                            .attribute(Attributes.INDEX, index)
                            .build();
                    entity(cardEntity);
                }
            }
            return this;
        }

        public Builder entity(Entity entity) {
            Objects.requireNonNull(entity, "Entity is null");
            this.entities.put(entity.id(), entity);
            return this;
        }

        public Builder entities(Collection<Entity> entities) {
            Objects.requireNonNull(entities, "Entities is null");
            entities.forEach(this::entity);
            return this;
        }

        public Builder fromJson(String json) {
            Objects.requireNonNull(json, "JSON is null");
            if (environment == null) {
                throw new IllegalStateException("Environment is null");
            }
            try {
                List<Entity> parsed = environment.objectMapper().readValue(json, ENTITY_LIST_TYPE);
                return entities(parsed);
            } catch (JsonProcessingException e) {
                throw new IllegalArgumentException("Failed to deserialize game entities from JSON", e);
            }
        }

        public Game build() {
            if (environment == null) {
                throw new IllegalStateException("Environment is null");
            }
            if (id == null) {
                id = entities.values().stream()
                        .filter(e -> e.type() == EntityType.GAME)
                        .map(Entity::id)
                        .findFirst()
                        .orElseGet(UUID::randomUUID);
            }
            return new Game(environment, id, entities);
        }
    }
}
