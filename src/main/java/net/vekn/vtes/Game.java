package net.vekn.vtes;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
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
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.EngineSerializationException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.messages.GameInput;
import net.vekn.vtes.messages.GameMessageHandler;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.model.GameProvider;
import net.vekn.vtes.model.IdProvider;
import net.vekn.vtes.model.LoggerProvider;
import net.vekn.vtes.utils.TextFormatter;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.View;

/**
 * Root game aggregate and execution engine for Vampire: The Eternal Struggle.
 * Manages game state entities, cached views, the event queue, messaging, and
 * rule evaluation.
 */
public class Game implements EntitiesProvider, GameProvider, IdProvider, LoggerProvider {
    private static final Logger LOG = Logger.getLogger(Game.class.getName());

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
    private final TextFormatter textFormatter;

    private Game(Environment environment, UUID id, Map<UUID, Entity> entities) {
        this.environment = Objects.requireNonNull(environment, "Environment is null");
        this.id = Objects.requireNonNull(id, "ID is null");
        this.entities = Objects.requireNonNull(entities, "Entities is null");
        this.views = new HashMap<>();
        this.dirtyEntities = new HashSet<>();
        this.events = new GameEventQueue();
        this.textFormatter = GameTextFormatter.create(this);
        this.handler = new GameEventHandler(this);
        this.input = new GameMessageHandler(this);
        populateViews(this.entities);
        initializeProvidedGameActions();
    }

    private void populateViews(Map<UUID, Entity> entities) {
        for (Map.Entry<UUID, Entity> entry : entities.entrySet()) {
            views.put(entry.getKey(), environment.views().get(this, entry.getValue()));
        }
    }

    private void initializeProvidedGameActions() {
        for (View view : List.copyOf(views.values())) {
            if (view.isInPlay() && !view.isContested()) {
                view.syncProvidedGameActions();
            }
        }
    }

    /**
     * Polls and processes the next event from the game event queue.
     *
     * @return {@code true} if an event was processed; {@code false} if the queue
     *         was empty
     */
    public boolean handleEvent() {
        if (queue().isEmpty()) {
            return false;
        }
        handleEvent(queue().poll());
        return true;
    }

    /**
     * Dispatches an event to the game event handler.
     *
     * @param event the event to handle, must not be null
     * @throws EngineInvalidArgumentException if {@code event} is null
     */
    protected void handleEvent(GameEvent event) {
        TraceContext context = TraceContext.of(this, "handleEvent")
                .argument("event", event)
                .requireNonNull(event, "Event is null")
                .enter();
        event.handle(this, handler);
        context.leave();
    }

    /**
     * Returns the unique identifier of this game.
     *
     * @return the game UUID
     */
    @Override
    public UUID id() {
        return id;
    }

    /**
     * Returns this game instance.
     *
     * @return this game
     */
    @Override
    public Game game() {
        return this;
    }

    /**
     * Returns the logger associated with this game.
     *
     * @return the logger
     */
    @Override
    public Logger logger() {
        return LOG;
    }

    /**
     * Returns the root {@link GameView} for this game.
     *
     * @return the game view
     */
    public GameView view() {
        return getView(id, GameView.class);
    }

    /**
     * Returns the static cards repository associated with this game's environment.
     *
     * @return the cards repository
     */
    public Cards cards() {
        return environment.cards();
    }

    /**
     * Returns the game action definitions repository for this game.
     *
     * @return the game action definitions
     */
    public GameActionDefinitions gameActionDefinitions() {
        return environment.gameActionDefinitions();
    }

    /**
     * Returns the deck validator for this game.
     *
     * @return the deck validator
     */
    public DeckValidator deckValidator() {
        return environment.deckValidator();
    }

    /**
     * Returns the text formatting utility associated with this game's environment.
     *
     * @return the text formatter
     */
    public TextFormatter textFormatter() {
        return textFormatter;
    }

    /**
     * Retrieves the {@link View} for an entity by its identifier.
     *
     * @param entityId the UUID of the entity, must not be null
     * @return the corresponding view
     * @throws EngineInvalidArgumentException if {@code entityId} is null
     * @throws EngineNoSuchElementException   if no view exists for the given ID
     */
    public View getView(UUID entityId) {
        TraceContext context = TraceContext.of(this, "getView")
                .argument("entityId", entityId)
                .requireNonNull(entityId, "Entity ID is null");
        if (!views.containsKey(entityId)) {
            throw context.noSuchElement("View not found").build();
        }
        return views.get(entityId);
    }

    /**
     * Retrieves the {@link View} for an entity by its identifier and casts it to
     * the specified view type.
     *
     * @param <T>      the target view type
     * @param entityId the UUID of the entity, must not be null
     * @param type     the target class of the view, must not be null
     * @return the typed view
     * @throws EngineInvalidArgumentException if {@code entityId} or {@code type} is
     *                                        null
     * @throws EngineNoSuchElementException   if no view exists for the ID
     */
    public <T extends View> T getView(UUID entityId, Class<T> type) {
        TraceContext.of(this, "getView")
                .argument("entityId", entityId)
                .argument("type", type)
                .requireNonNull(entityId, "Entity ID is null")
                .requireNonNull(type, "Type is null");
        return getView(entityId).as(type);
    }

    /**
     * Retrieves the underlying raw {@link Entity} by its identifier.
     *
     * @param entityId the UUID of the entity, must not be null
     * @return the entity
     * @throws EngineInvalidArgumentException if {@code entityId} is null
     * @throws EngineNoSuchElementException   if no entity exists for the given ID
     */
    public Entity getEntity(UUID entityId) {
        TraceContext context = TraceContext.of(this, "getEntity")
                .argument("entityId", entityId)
                .requireNonNull(entityId, "Entity ID is null");
        if (!entities.containsKey(entityId)) {
            throw context.noSuchElement("Entity not found").build();
        }
        return entities.get(entityId);
    }

    /**
     * Marks an entity as dirty, indicating that its serialized attributes have been
     * modified.
     *
     * @param entityId the UUID of the entity to mark dirty, must not be null
     * @throws EngineInvalidArgumentException if {@code entityId} is null
     * @throws EngineNoSuchElementException   if the entity is not found
     */
    public void markDirty(UUID entityId) {
        TraceContext context = TraceContext.of(this, "markDirty")
                .argument("entityId", entityId)
                .requireNonNull(entityId, "Entity ID is null");
        if (!entities.containsKey(entityId)) {
            throw context.noSuchElement("Entity not found").build();
        }
        dirtyEntities.add(entityId);
    }

    void markDirty(View view) {
        TraceContext.of(this, "markDirty")
                .argument("view", view)
                .requireNonNull(view, "View is null");
        markDirty(view.id());
    }

    void markDirty(Entity entity) {
        TraceContext.of(this, "markDirty")
                .argument("entity", entity)
                .requireNonNull(entity, "Entity is null");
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

    /**
     * Applies a functional operation to this game instance.
     *
     * @param operation the operation to apply, must not be null
     * @throws EngineInvalidArgumentException if {@code operation} is null
     */
    public void applyOperation(GameOperation operation) {
        TraceContext context = TraceContext.of(this, "applyOperation")
                .argument("operation", operation)
                .requireNonNull(operation, "Operation is null")
                .enter();
        operation.apply(this);
        context.leave();
    }

    /**
     * Registers a new entity into the game, creates its associated view, and marks
     * it dirty.
     *
     * @param entity the entity to register, must not be null
     * @throws EngineInvalidArgumentException if {@code entity} is null
     */
    public void registerEntity(Entity entity) {
        TraceContext context = TraceContext.of(this, "registerEntity")
                .argument("entity", entity)
                .requireNonNull(entity, "Entity is null")
                .enter();
        entities.put(entity.id(), entity);
        View view = environment.views().get(this, entity);
        views.put(entity.id(), view);
        if (view.isInPlay() && !view.isContested()) {
            view.syncProvidedGameActions();
        }
        markDirty(entity.id());
        context.fine("Registered entity " + entity.id() + " of type " + entity.type());
        context.leave();
    }

    /**
     * Checks if a unique card entering play causes a contest with existing in-play
     * or contested cards.
     * If matches are found, marks both existing views and the entering view as
     * contested.
     *
     * @param enteringView the view of the card entering play, must not be null
     * @return {@code true} if a contest was initiated; {@code false} otherwise
     * @throws EngineInvalidArgumentException if {@code enteringView} is null
     */
    public boolean checkContest(View enteringView) {
        TraceContext context = TraceContext.of(this, "checkContest")
                .argument("enteringView", enteringView)
                .requireNonNull(enteringView, "enteringView is null")
                .enter();
        Card card = enteringView.card();
        if (card == null || !card.isUnique()) {
            return context.leave(false);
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
            context.fine("Contest initiated for unique card " + enteringView.cardId());
            return context.leave(true);
        }
        return context.leave(false);
    }

    /**
     * Completely removes an entity and its associated view from the game.
     *
     * @param entityId the UUID of the entity to remove, must not be null
     * @throws EngineInvalidArgumentException if {@code entityId} is null
     */
    public void removeEntity(UUID entityId) {
        TraceContext context = TraceContext.of(this, "removeEntity")
                .argument("entityId", entityId)
                .requireNonNull(entityId, "Entity ID is null")
                .enter();
        View removed = views.get(entityId);
        Optional<UUID> hostId = removed != null ? removed.attachedToId() : Optional.empty();
        if (removed != null) {
            removed.revokeProvidedGameActions();
        }
        entities.remove(entityId);
        views.remove(entityId);
        dirtyEntities.remove(entityId);
        hostId.map(views::get).ifPresent(View::reconcile);
        context.leave();
    }

    /**
     * Removes a game action from the action stack and deletes its entity and view
     * from the game.
     * If the action was the current game action, restores its parent action or
     * clears the current action.
     *
     * @param action the game action view to remove, must not be null
     * @return {@code true} if the game action stack is now empty; {@code false} if
     *         parent actions remain
     * @throws EngineInvalidArgumentException if {@code action} is null
     */
    public boolean removeGameAction(GameActionView action) {
        TraceContext context = TraceContext.of(this, "removeGameAction")
                .argument("action", action)
                .requireNonNull(action, "GameActionView is null")
                .enter();
        GameView gameView = view();
        UUID parentId = action.optionalId(Attributes.PARENT).orElse(null);
        if (gameView.optionalId(Attributes.GAME_ACTION).map(currActionId -> currActionId.equals(action.id()))
                .orElse(false)) {
            if (parentId != null) {
                gameView.set(Attributes.GAME_ACTION, parentId);
            } else {
                gameView.clearGameAction();
            }
        } else {
            context.warning("Action being removed is not the current game action: " + action.id());
        }
        action.set(Attributes.PARENT, (UUID) null);
        removeEntity(action.id());
        boolean empty = gameView.optionalId(Attributes.GAME_ACTION).isEmpty();
        return context.leave(empty);
    }

    /**
     * Removes a game action by its action identifier.
     *
     * @param actionId the UUID of the game action, must not be null
     * @return {@code true} if the game action stack is now empty; {@code false} if
     *         parent actions remain
     * @throws EngineInvalidArgumentException if {@code actionId} is null
     * @throws EngineNoSuchElementException   if no game action view exists for the
     *                                        ID
     */
    public boolean removeGameAction(UUID actionId) {
        TraceContext.of(this, "removeGameAction")
                .argument("actionId", actionId)
                .requireNonNull(actionId, "Action ID is null");
        return removeGameAction(getView(actionId, GameActionView.class));
    }

    /**
     * Returns a sequential stream of all views registered in the game.
     *
     * @return stream of views
     */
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

    /**
     * Reconciles all cached transient references and collections across all views
     * in the game.
     * Must be called after entity state changes or deserialization.
     */
    public void reconcile() {
        TraceContext context = TraceContext.of(this, "reconcile").enter();
        views.values().forEach(View::reconcile);
        context.leave();
    }

    /**
     * Serializes all game entities to a JSON string.
     *
     * @return JSON representation of all entities
     * @throws EngineSerializationException if serialization fails
     */
    public String toJson() {
        try {
            return environment.objectMapper().writeValueAsString(entities.values());
        } catch (JsonProcessingException e) {
            throw TraceContext.of(this, "toJson")
                    .serialization("Failed to serialize game entities to JSON")
                    .cause(e)
                    .build();
        }
    }

    /**
     * Returns the internal game event queue.
     *
     * @return the event queue
     */
    public GameEventQueue queue() {
        return events;
    }

    /**
     * Returns the message input processor for incoming client actions.
     *
     * @return the game input handler
     */
    public GameInput input() {
        return input;
    }

    /**
     * Fluent builder for constructing and initializing {@link Game} instances.
     */
    public static final class Builder {
        private Environment environment;
        private UUID id;
        private final Map<UUID, Entity> entities = new HashMap<>();

        /**
         * Constructs a new builder for {@link Game}.
         */
        public Builder() {
        }

        /**
         * Sets the execution environment for the game.
         *
         * @param environment the environment, must not be null
         * @return this builder
         * @throws NullPointerException if {@code environment} is null
         */
        public Builder environment(Environment environment) {
            this.environment = Objects.requireNonNull(environment, "Environment is null");
            return this;
        }

        /**
         * Sets the explicit UUID of the game. If omitted, uses the ID of the root game
         * entity
         * or generates a random UUID.
         *
         * @param id the game UUID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code id} is null
         */
        public Builder id(UUID id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        /**
         * Validates and loads a player's crypt and library cards from a {@link Deck}
         * into the game.
         *
         * @param playerId the UUID of the owning player
         * @param deck     the deck containing card IDs and quantities
         * @return this builder
         * @throws NullPointerException     if {@code playerId} or {@code deck} is null
         * @throws IllegalStateException    if {@code environment} has not been set
         * @throws IllegalArgumentException if the deck fails validation
         */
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

        /**
         * Adds a single entity to the game during initialization.
         *
         * @param entity the entity to add, must not be null
         * @return this builder
         * @throws NullPointerException if {@code entity} is null
         */
        public Builder entity(Entity entity) {
            Objects.requireNonNull(entity, "Entity is null");
            this.entities.put(entity.id(), entity);
            return this;
        }

        /**
         * Adds a collection of entities to the game during initialization.
         *
         * @param entities the entities to add, must not be null
         * @return this builder
         * @throws NullPointerException if {@code entities} is null
         */
        public Builder entities(Collection<Entity> entities) {
            Objects.requireNonNull(entities, "Entities is null");
            entities.forEach(this::entity);
            return this;
        }

        /**
         * Deserializes and adds entities from a JSON string representation.
         *
         * @param json the JSON string containing a serialized list of entities
         * @return this builder
         * @throws NullPointerException         if {@code json} is null
         * @throws IllegalStateException        if {@code environment} has not been set
         * @throws EngineSerializationException if JSON parsing fails
         */
        public Builder fromJson(String json) {
            Objects.requireNonNull(json, "JSON is null");
            if (environment == null) {
                throw new IllegalStateException("Environment is null");
            }
            try {
                List<Entity> parsed = environment.objectMapper().readValue(json, ENTITY_LIST_TYPE);
                return entities(parsed);
            } catch (JsonProcessingException e) {
                throw new EngineSerializationException("Failed to deserialize game entities from JSON", e);
            }
        }

        /**
         * Constructs a new {@link Game} with the configured environment, id, and
         * entities.
         *
         * @return a new game instance
         * @throws IllegalStateException if {@code environment} is null
         */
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
