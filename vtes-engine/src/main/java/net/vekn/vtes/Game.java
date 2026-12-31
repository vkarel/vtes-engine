package net.vekn.vtes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientSerializationMode;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.decks.DeckValidator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.CombatEffectDefinitions;
import net.vekn.vtes.effects.definitions.ActionDefinitions;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitions;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.definitions.ReferendumDefinitions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.events.GameEventQueue;
import net.vekn.vtes.exceptions.*;
import net.vekn.vtes.messages.GameInput;
import net.vekn.vtes.messages.GameMessageHandler;
import net.vekn.vtes.messages.GameOutput;
import net.vekn.vtes.messages.GameStateMessage;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.model.GameProvider;
import net.vekn.vtes.model.IdProvider;
import net.vekn.vtes.model.LoggerProvider;
import net.vekn.vtes.triggers.TriggerDefinitions;
import net.vekn.vtes.utils.TextFormatter;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * Root game aggregate and execution engine for Vampire: The Eternal Struggle.
 * Manages game state entities, cached views, the event queue, messaging, and
 * rule evaluation.
 */
public class Game implements EntitiesProvider, GameProvider, IdProvider, LoggerProvider {
    /**
     * Default safety bound on consecutive events drained by {@link #handleAllEvents()}.
     */
    public static final int DEFAULT_MAX_EVENTS = 10_000;

    private static final Logger LOG = Logger.getLogger(Game.class.getName());

    private static final TypeReference<List<Entity>> ENTITY_LIST_TYPE = new TypeReference<>() {
    };
    private final Environment environment;
    private final UUID id;
    private final Map<UUID, Entity> entities;
    private final Map<UUID, View> views;
    private final Set<UUID> dirtyEntities;
    private final Map<UUID, DirtyOrigin> dirtyOrigins;
    private final Map<UUID, DirtyOrigin> removedOrigins;
    private final Set<UUID> createdEntities;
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
        this.dirtyOrigins = new HashMap<>();
        this.removedOrigins = new HashMap<>();
        this.createdEntities = new HashSet<>();
        this.events = new GameEventQueue();
        this.textFormatter = GameTextFormatter.create(this);
        this.handler = new GameEventHandler(this);
        this.input = new GameMessageHandler(this);
        populateViews(this.entities);
        initializeProvidedGameActions();
        initializeTriggers();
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

    private void initializeTriggers() {
        if (!hasView(id)) {
            return;
        }
        views.values().stream()
                .sorted(Comparator.comparing(View::id))
                .forEach(View::registerTriggers);
    }

    /**
     * Polls and processes the next event from the game event queue.
     *
     * @return {@code true} if an event was processed; {@code false} if the queue
     * was empty
     */
    public boolean handleEvent() {
        if (queue().isEmpty()) {
            return false;
        }
        handleEvent(queue().poll());
        return true;
    }

    /**
     * Drains the game event queue until empty, enforcing {@link #DEFAULT_MAX_EVENTS} as an
     * infinite-loop safeguard.
     *
     * @return the number of queued events processed
     * @throws EngineException if more than {@link #DEFAULT_MAX_EVENTS} events remain queued
     */
    public int handleAllEvents() {
        return handleAllEvents(DEFAULT_MAX_EVENTS);
    }

    /**
     * Drains the game event queue until empty or {@code maxEvents} events have been processed.
     *
     * @param maxEvents maximum positive event count allowed in one drain cycle
     * @return the number of queued events processed
     * @throws EngineInvalidArgumentException if {@code maxEvents} is not positive
     * @throws EngineException                if events remain queued after processing {@code maxEvents}
     */
    public int handleAllEvents(int maxEvents) {
        TraceContext.of(this, "handleAllEvents")
                .argument("maxEvents", maxEvents)
                .require(() -> maxEvents > 0, "maxEvents must be positive");
        int processed = 0;
        while (processed < maxEvents && handleEvent()) {
            processed++;
        }
        if (queue().hasEvents()) {
            throw new EngineException(
                    "Exceeded maximum event processing limit (" + maxEvents + ") while draining game event queue") {
            };
        }
        return processed;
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
     * Returns the trigger definitions repository for this game.
     *
     * @return the trigger definitions repository
     */
    public TriggerDefinitions triggerDefinitions() {
        return environment.triggerDefinitions();
    }

    /**
     * Returns {@code true} if a {@link View} is registered for {@code entityId}.
     *
     * @param entityId the entity UUID to check, may be null
     * @return {@code true} if present; {@code false} otherwise
     */
    public boolean hasView(UUID entityId) {
        return entityId != null && views.containsKey(entityId);
    }

    /**
     * Returns the ongoing minion action definitions repository for this game.
     *
     * @return the action definitions repository
     */
    public ActionDefinitions actionDefinitions() {
        return environment.actionDefinitions();
    }

    /**
     * Returns the attached action effect definitions repository for this game.
     *
     * @return the action effect definitions repository
     */
    public ActionEffectDefinitions actionEffectDefinitions() {
        return environment.actionEffectDefinitions();
    }

    /**
     * Returns the political referendum definitions repository for this game.
     *
     * @return the referendum definitions repository
     */
    public ReferendumDefinitions referendumDefinitions() {
        return environment.referendumDefinitions();
    }

    /**
     * Returns the attached combat effect definitions repository for this game.
     *
     * @return the combat effect definitions repository
     */
    public CombatEffectDefinitions combatEffectDefinitions() {
        return environment.combatEffectDefinitions();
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
     * Returns the configured JSON object mapper associated with this game's environment.
     *
     * @return the object mapper
     */
    public ObjectMapper objectMapper() {
        return environment.objectMapper();
    }

    /**
     * Returns the outbound message output channel associated with this game's environment.
     *
     * @return the game output channel
     */
    public GameOutput output() {
        return environment.output();
    }

    /**
     * Returns the viewer-scoped client state serializer associated with this game's environment.
     *
     * @return the client state serializer
     */
    public ClientStateSerializer clientStateSerializer() {
        return environment.clientStateSerializer();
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
        if (entityId != null) {
            View view = views.get(entityId);
            if (view != null) {
                return view;
            }
        }
        TraceContext context = TraceContext.of(this, "getView")
                .argument("entityId", entityId)
                .requireNonNull(entityId, "Entity ID is null");
        throw context.noSuchElement("View not found").build();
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
        if (entityId != null && type != null) {
            return getView(entityId).as(type);
        }
        TraceContext.of(this, "getView")
                .argument("entityId", entityId)
                .argument("type", type)
                .requireNonNull(entityId, "Entity ID is null")
                .requireNonNull(type, "Type is null");
        return getView(entityId).as(type);
    }

    /**
     * Looks up a {@link View} by ID in O(1) time without throwing when absent or {@code null}.
     *
     * @param entityId the UUID of the entity, may be {@code null}
     * @return optional containing the view if registered, or empty otherwise
     */
    public Optional<View> optionalView(UUID entityId) {
        return entityId != null ? Optional.ofNullable(views.get(entityId)) : Optional.empty();
    }

    /**
     * Looks up a {@link View} by ID in O(1) time and casts it to {@code type} when it matches.
     *
     * @param <T>      the target view type
     * @param entityId the UUID of the entity, may be {@code null}
     * @param type     the target class of the view, must not be null
     * @return optional containing the typed view if registered and assignable, or empty otherwise
     */
    public <T extends View> Optional<T> optionalView(UUID entityId, Class<T> type) {
        Objects.requireNonNull(type, "Type is null");
        if (entityId == null) {
            return Optional.empty();
        }
        View view = views.get(entityId);
        return type.isInstance(view) ? Optional.of(type.cast(view)) : Optional.empty();
    }

    /**
     * Streams all active in-play views (in play, uncontested, and not permanently suppressed).
     *
     * @return stream of active in-play views
     */
    public Stream<View> activeInPlayViews() {
        return views.values().stream().filter(View::isActiveInPlay);
    }

    /**
     * Streams all active in-play views matching {@code cardId}.
     *
     * @param cardId KRCG card ID to match, may be {@code null}
     * @return stream of matching active in-play views
     */
    public Stream<View> activeInPlayViewsWithCardId(String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return Stream.empty();
        }
        return views.values().stream().filter(v -> v.isActiveInPlay() && v.hasCardId(cardId));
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
        if (entityId != null) {
            Entity entity = entities.get(entityId);
            if (entity != null) {
                return entity;
            }
        }
        TraceContext context = TraceContext.of(this, "getEntity")
                .argument("entityId", entityId)
                .requireNonNull(entityId, "Entity ID is null");
        throw context.noSuchElement("Entity not found").build();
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
        if (entityId != null && entities.containsKey(entityId)) {
            dirtyEntities.add(entityId);
            return;
        }
        TraceContext context = TraceContext.of(this, "markDirty")
                .argument("entityId", entityId)
                .requireNonNull(entityId, "Entity ID is null");
        throw context.noSuchElement("Entity not found").build();
    }

    void markDirty(View view) {
        if (view != null) {
            markDirty(view.id());
            return;
        }
        TraceContext.of(this, "markDirty")
                .argument("view", null)
                .requireNonNull(null, "View is null");
    }

    void markDirty(Entity entity) {
        if (entity != null) {
            markDirty(entity.id());
            return;
        }
        TraceContext.of(this, "markDirty")
                .argument("entity", null)
                .requireNonNull(null, "Entity is null");
    }

    /**
     * Returns {@code true} if the specified entity is marked dirty in the current cycle.
     *
     * @param entityId the entity UUID to check
     * @return {@code true} if dirty; {@code false} otherwise
     */
    public boolean isDirty(UUID entityId) {
        return dirtyEntities.contains(entityId);
    }

    boolean isDirty(View view) {
        return view != null && isDirty(view.id());
    }

    boolean isDirty(Entity entity) {
        return entity != null && isDirty(entity.id());
    }

    /**
     * Returns an unmodifiable snapshot set of entity UUIDs marked dirty in the current cycle.
     *
     * @return unmodifiable set of dirty entity UUIDs
     */
    public Set<UUID> dirtyEntities() {
        return Collections.unmodifiableSet(dirtyEntities);
    }

    /**
     * Returns {@code true} if any entities are currently marked dirty in this cycle.
     *
     * @return {@code true} if one or more entities are dirty; {@code false} otherwise
     */
    public boolean hasDirtyEntities() {
        return !dirtyEntities.isEmpty();
    }

    /**
     * Clears all dirty entity markers as well as transient pre-cycle origin, creation,
     * and removal records for the completed delta cycle.
     */
    public void clearDirty() {
        dirtyEntities.clear();
        dirtyOrigins.clear();
        removedOrigins.clear();
        createdEntities.clear();
    }

    /**
     * Clears the dirty marker and transient cycle tracking state for a single entity.
     *
     * @param entityId the entity UUID to clear
     */
    public void clearDirty(UUID entityId) {
        dirtyEntities.remove(entityId);
        dirtyOrigins.remove(entityId);
        removedOrigins.remove(entityId);
        createdEntities.remove(entityId);
    }

    /**
     * Captures the initial pre-cycle visibility metadata for an existing entity prior to
     * its first mutation in the current dirty cycle. Entities newly registered during the
     * current cycle are ignored so clients do not receive spurious removal deltas.
     *
     * @param view the view about to be mutated
     */
    public void recordDirtyOrigin(View view) {
        if (view == null || createdEntities.contains(view.id())) {
            return;
        }
        dirtyOrigins.putIfAbsent(view.id(), captureOrigin(view));
    }

    /**
     * Returns an unmodifiable map of entity UUIDs to their initial metadata captured before
     * their first non-index mutation in the current dirty cycle.
     *
     * @return unmodifiable map of pre-mutation entity origins
     */
    public Map<UUID, DirtyOrigin> dirtyOrigins() {
        return Collections.unmodifiableMap(dirtyOrigins);
    }

    /**
     * Returns an unmodifiable map of entity UUIDs removed during the current dirty cycle to
     * their initial pre-cycle visibility metadata.
     *
     * @return unmodifiable map of removed entity origins
     */
    public Map<UUID, DirtyOrigin> removedOrigins() {
        return Collections.unmodifiableMap(removedOrigins);
    }

    private static DirtyOrigin captureOrigin(View view) {
        return new DirtyOrigin(
                view.type(),
                view.optionalEnum(Attributes.REGION, Region.class, null),
                view.optionalId(Attributes.CONTROLLER).orElse(null));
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
        createdEntities.add(entity.id());
        entities.put(entity.id(), entity);
        View view = environment.views().get(this, entity);
        views.put(entity.id(), view);
        if (view.isInPlay() && !view.isContested()) {
            view.syncProvidedGameActions();
        }
        view.registerTriggers();
        markDirty(entity.id());
        view.attachedToId()
                .filter(entities::containsKey)
                .ifPresent(this::markDirty);
        context.fine("Registered entity " + entity.id() + " of type " + entity.type());
        context.leave();
    }

    /**
     * Returns the normalized base name of a unique crypt card (stripping group, {@code ADV}, and
     * {@code ANY} suffixes such as {@code " (G2)"}, {@code " (G2 ADV)"}, or {@code " (ANY)"}),
     * so base, advanced, and multi-group printings of the same vampire or imbued share a single
     * uniqueness identity per VTES Rulebook &sect;6.5.
     *
     * @param card card definition, may be {@code null}
     * @return trimmed normalized base name, or {@code ""} when {@code card} is null or unnamed
     */
    public static String normalizedUniqueVampireName(Card card) {
        if (card == null) {
            return "";
        }
        String name = card.name();
        if (name == null || name.isBlank()) {
            return "";
        }
        return name.replaceAll("\\s*\\(G\\d+(?:\\s+ADV)?\\)\\s*$", "")
                .replaceAll("\\s*\\((?:ADV|ANY)\\)\\s*$", "")
                .trim();
    }

    /**
     * Returns a canonical uniqueness key for {@code card} under VTES contesting rules:
     * normalized lowercase base name for crypt cards (so multi-group and base/advanced printings
     * like {@code Theo Bell (G2)} and {@code Theo Bell (G6)} share one key), or card ID for
     * non-crypt unique cards.
     *
     * @param card card definition, may be {@code null}
     * @return canonical uniqueness key, or {@code ""} if {@code card} is null
     */
    public static String uniqueContestKey(Card card) {
        if (card == null) {
            return "";
        }
        if (card.isCrypt()) {
            String base = normalizedUniqueVampireName(card);
            if (!base.isEmpty()) {
                return "crypt:" + base.toLowerCase(java.util.Locale.ROOT);
            }
        }
        return card.id() != null ? "card:" + card.id() : "";
    }

    /**
     * Tests whether {@code first} and {@code second} represent the same unique card under VTES
     * contesting rules (both unique and sharing either the same card ID or, for crypt cards, the
     * same normalized base name across base/advanced and multi-group printings).
     *
     * @param first  first card definition, may be {@code null}
     * @param second second card definition, may be {@code null}
     * @return {@code true} if both cards represent the same unique card
     */
    public static boolean isSameUniqueCard(Card first, Card second) {
        if (first == null || second == null || !first.isUnique() || !second.isUnique()) {
            return false;
        }
        if (Objects.equals(first.id(), second.id())) {
            return true;
        }
        if (first.isCrypt() && second.isCrypt()) {
            String baseA = normalizedUniqueVampireName(first);
            String baseB = normalizedUniqueVampireName(second);
            return !baseA.isEmpty() && baseA.equalsIgnoreCase(baseB);
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code view} is effectively unique in play — either its underlying
     * {@link Card#isUnique()} is {@code true} or it was animated as a unique Mummy ally via
     * {@code Spell of Life} ({@code 101845}, per {@code [LSJ 20070928-2]}, {@code [LSJ 20071001-2]}).
     *
     * @param view entity view to inspect, may be {@code null}
     * @return {@code true} if the view is effectively unique
     */
    public static boolean isEffectivelyUniqueView(View view) {
        if (view == null || view.optionalBoolean(Attributes.NON_CONTESTING, false)) {
            return false;
        }
        if (view.optionalBoolean(Attributes.SPELL_OF_LIFE_MUMMY_ALLY, false)) {
            return true;
        }
        return view.optionalCard().map(Card::isUnique).orElse(false);
    }

    /**
     * Returns {@code true} if {@code first} and {@code second} represent the same effectively unique
     * entity for contesting rules (including {@code Spell of Life} unique Mummy allies contesting
     * unique vampires of the same name and other Mummies of the same name, while NOT contesting
     * non-unique vampires such as {@code Aabbt Kindred} per {@code [LSJ 20070928-2]}).
     *
     * @param first  first view, may be {@code null}
     * @param second second view, may be {@code null}
     * @return {@code true} if they contest one another
     */
    public static boolean isSameUniqueView(View first, View second) {
        if (!isEffectivelyUniqueView(first) || !isEffectivelyUniqueView(second)) {
            return false;
        }
        Card c1 = first.optionalCard().orElse(null);
        Card c2 = second.optionalCard().orElse(null);
        if (c1 == null || c2 == null) {
            return false;
        }
        if (c1.isUnique() && c2.isUnique()) {
            return isSameUniqueCard(c1, c2);
        }
        if (c1.isCrypt() && c2.isCrypt()) {
            String baseA = normalizedUniqueVampireName(c1);
            String baseB = normalizedUniqueVampireName(c2);
            return !baseA.isEmpty() && baseA.equalsIgnoreCase(baseB);
        }
        return Objects.equals(c1.id(), c2.id());
    }

    private static boolean isContestEligibleView(View view) {
        return view.isInPlay()
                || view.isAnyContested()
                || (view.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED
                && view.optionalCard().map(Card::isAlly).orElse(false));
    }

    private static boolean isExcludedId(UUID id, UUID... excludedViewIds) {
        if (excludedViewIds == null || excludedViewIds.length == 0) {
            return false;
        }
        for (UUID excluded : excludedViewIds) {
            if (id.equals(excluded)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns {@code true} if {@code controllerId} currently controls an in-play, contested, or
     * uncontrolled-ally entity representing the same unique card as {@code card} (ignoring any
     * non-contesting copies and any entity IDs listed in {@code excludedViewIds}).
     *
     * @param controllerId    Methuselah entity UUID, may be {@code null}
     * @param card            unique card definition to test, may be {@code null}
     * @param excludedViewIds optional entity UUIDs to exclude from the search
     * @return {@code true} if {@code controllerId} already controls a copy of {@code card}
     */
    public boolean controlsUniqueCard(UUID controllerId, Card card, UUID... excludedViewIds) {
        if (controllerId == null || card == null || !card.isUnique()) {
            return false;
        }
        return views()
                .filter(v -> !isExcludedId(v.id(), excludedViewIds))
                .filter(v -> !v.optionalBoolean(Attributes.NON_CONTESTING, false))
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(Game::isContestEligibleView)
                .anyMatch(v -> isSameUniqueCard(card, v.optionalCard().orElse(null)));
    }

    /**
     * Returns {@code true} if putting {@code enteringView} into play (or transferring its control)
     * under {@code controllerId} would cause {@code controllerId} to contest a unique card with
     * themselves (prohibited by VTES Rulebook &sect;6.5).
     *
     * @param controllerId    Methuselah entity UUID gaining or keeping control, may be {@code null}
     * @param enteringView    card/minion view entering play or changing control, may be {@code null}
     * @param excludedViewIds optional additional entity UUIDs to ignore (e.g. a burning host)
     * @return {@code true} if {@code enteringView} would self-contest under {@code controllerId}
     */
    public boolean wouldSelfContest(UUID controllerId, View enteringView, UUID... excludedViewIds) {
        if (controllerId == null || !isEffectivelyUniqueView(enteringView)) {
            return false;
        }
        Card card = enteringView.optionalCard().orElse(null);
        if (card == null || "200705".equals(card.id())) {
            // Jimmy Dunn (200705) cannot be contested and burns the first copy instead [RTR 20180303].
            return false;
        }
        UUID[] allExcluded;
        if (excludedViewIds == null || excludedViewIds.length == 0) {
            allExcluded = new UUID[]{enteringView.id()};
        } else {
            allExcluded = Arrays.copyOf(excludedViewIds, excludedViewIds.length + 1);
            allExcluded[excludedViewIds.length] = enteringView.id();
        }
        return views()
                .filter(v -> !isExcludedId(v.id(), allExcluded))
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(Game::isContestEligibleView)
                .anyMatch(v -> isSameUniqueView(enteringView, v));
    }

    /**
     * Returns {@code true} if putting {@code enteringView} into play would contest any existing
     * in-play or contested unique card table-wide (regardless of controller, e.g., {@code Gather}
     * {@code 100812}).
     *
     * @param enteringView    card/minion view entering play, may be {@code null}
     * @param excludedViewIds optional additional entity UUIDs to ignore
     * @return {@code true} if another copy is currently in play or contested anywhere on the table
     */
    public boolean wouldContestAnyInPlay(View enteringView, UUID... excludedViewIds) {
        if (!isEffectivelyUniqueView(enteringView)) {
            return false;
        }
        Card card = enteringView.optionalCard().orElse(null);
        if (card == null || "200705".equals(card.id())) {
            return false;
        }
        UUID[] allExcluded = (excludedViewIds == null || excludedViewIds.length == 0)
                ? new UUID[]{enteringView.id()}
                : Arrays.copyOf(excludedViewIds, excludedViewIds.length + 1);
        if (excludedViewIds != null && excludedViewIds.length > 0) {
            allExcluded[excludedViewIds.length] = enteringView.id();
        }
        return views()
                .filter(v -> !isExcludedId(v.id(), allExcluded))
                .filter(Game::isContestEligibleView)
                .anyMatch(v -> isSameUniqueView(enteringView, v));
    }

    /**
     * Checks if a unique card entering play causes a contest with existing in-play
     * or contested cards.
     * <p>
     * A Methuselah can never contest a unique card with themselves (VTES Rulebook &sect;6.5):
     * if {@code enteringView}'s controller already controls another copy of the same unique card,
     * the incoming duplicate is burned to the ash heap instead of initiating a self-contest.
     * If copies controlled by other Methuselahs are found, marks both existing views and the
     * entering view as contested.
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
        if (card == null || !isEffectivelyUniqueView(enteringView)) {
            return context.leave(false);
        }

        String cardId = enteringView.cardId();
        List<View> matches = views()
                .filter(v -> !v.id().equals(enteringView.id()))
                .filter(Game::isContestEligibleView)
                .filter(v -> isSameUniqueView(enteringView, v))
                .toList();

        if (!matches.isEmpty()) {
            // Jimmy Dunn (200705): cannot be contested; if a second Jimmy enters play
            // (even under the same controller per [RTR 20180303]), burn the first Jimmy instead.
            if ("200705".equals(cardId)) {
                for (View match : matches) {
                    match.burn(Region.ASH_HEAP);
                }
                checkTitleContest(enteringView);
                return context.leave(false);
            }
            // Anarch Convert (200076), Erlik (200434), Inez (200632) [LSJ 20080526]: "as enters play"
            // pre-contest abilities may resolve before entering contest.
            if (("200076".equals(cardId)
                    && enteringView.optionalBoolean(
                    net.vekn.vtes.cards.crypt.CryptCardsAmToAz.ANARCH_CONVERT_ENTER_PLAY_PENDING, false))
                    || ("200434".equals(cardId)
                    && enteringView.optionalBoolean(Attributes.ERLIK_ENTER_PLAY_PENDING, false))
                    || ("200632".equals(cardId)
                    && enteringView.optionalBoolean(Attributes.INEZ_ENTER_PLAY_PENDING, false))) {
                return context.leave(false);
            }
            UUID enteringControllerId = enteringView.optionalId(Attributes.CONTROLLER).orElse(null);
            boolean hasSameControllerMatch = enteringControllerId != null && matches.stream()
                    .anyMatch(v -> enteringControllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
            if (hasSameControllerMatch) {
                // VTES Rulebook §6.5: a Methuselah cannot contest a unique card with themselves.
                // Burn the incoming duplicate copy instead of self-contesting.
                net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(this, enteringView);
                context.fine("Prevented self-contest by burning duplicate unique card " + cardId);
                return context.leave(false);
            }
            // San Nicolás de los Servitas (101677): cannot be contested; burn incoming contesting copy.
            if ("101677".equals(cardId)) {
                net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(this, enteringView);
                return context.leave(false);
            }
            boolean twoPlayerVampire = view().gameMode() == GameMode.TWO_PLAYER && card.isVampire();
            for (View match : matches) {
                if (twoPlayerVampire) {
                    match.contestInPlay();
                } else {
                    match.contest();
                }
            }
            if (twoPlayerVampire) {
                enteringView.contestInPlay();
            } else {
                enteringView.contest();
            }
            context.fine("Contest initiated for unique card " + enteringView.cardId());
            return context.leave(true);
        }
        checkTitleContest(enteringView);
        return context.leave(false);
    }

    /**
     * Returns {@code true} if another permanent/uncontrolled-ally entity controlled by a
     * different Methuselah besides {@code contestedView} represents the same unique card and is
     * currently in play or contested.
     *
     * @param contestedView the contested view to check, may be null
     * @return {@code true} if at least one other Methuselah's contender exists
     */
    public boolean hasOtherPermanentContender(View contestedView) {
        if (contestedView == null) {
            return false;
        }
        // Political Seizure (101416): proxy-contesting a specific targeted location entity.
        UUID proxyTargetId = contestedView.optionalId(Attributes.PROXY_CONTEST_TARGET).orElse(null);
        if (proxyTargetId != null) {
            return hasView(proxyTargetId)
                    && (getView(proxyTargetId).isInPlay() || getView(proxyTargetId).isAnyContested());
        }
        boolean proxyContestedByOther = views()
                .filter(v -> !v.id().equals(contestedView.id()))
                .filter(v -> v.isInPlay() || v.isAnyContested())
                .anyMatch(v -> contestedView.id().equals(v.optionalId(Attributes.PROXY_CONTEST_TARGET).orElse(null)));
        if (proxyContestedByOther) {
            return true;
        }
        Card card = contestedView.optionalCard().orElse(null);
        if (card == null || !isEffectivelyUniqueView(contestedView)) {
            return false;
        }
        UUID controllerId = contestedView.optionalId(Attributes.CONTROLLER).orElse(null);
        return views()
                .filter(v -> !v.id().equals(contestedView.id()))
                .filter(v -> controllerId == null
                        || !controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(Game::isContestEligibleView)
                .anyMatch(v -> isSameUniqueView(contestedView, v));
    }

    /**
     * Checks whether the title held by {@code enteringOrTitledView} is contested according to its
     * {@link Title#uniqueness()} rule ({@code PER_CITY}, {@code PER_CLAN}, {@code UNIQUE}, or
     * {@code NON_UNIQUE}). Contested vampires cannot contest titles.
     *
     * @param enteringOrTitledView the titled minion view to check
     * @return {@code true} if the title is contested by 2+ holders; {@code false} otherwise
     */
    public boolean checkTitleContest(View enteringOrTitledView) {
        if (enteringOrTitledView == null || enteringOrTitledView.isAnyContested()
                || enteringOrTitledView.optionalBoolean(Attributes.NON_CONTESTING, false)) {
            return false;
        }
        Title title = enteringOrTitledView.enumValue(Attributes.TITLE, Title.class, null).value();
        String city = resolveTitleCity(enteringOrTitledView);
        String clan = resolveTitleClan(enteringOrTitledView);
        return checkTitleContest(title, city, clan);
    }

    /**
     * Checks whether a title (and city for city-bound titles) is currently held by two or more
     * in-play, uncontested minions, setting {@link Attributes#CONTESTED_TITLE} to {@code true}
     * on all holders when contested. City-bound titles ({@link Title#PRINCE},
     * {@link Title#ARCHBISHOP}, and {@link Title#BARON}) contest one another across sects for the
     * same city.
     *
     * @param title the title to check
     * @param city  the city name for city-bound titles ({@code PRINCE}, {@code ARCHBISHOP}, {@code BARON})
     * @return {@code true} if the title is contested by 2+ holders; {@code false} otherwise
     */
    public boolean checkTitleContest(Title title, String city) {
        return checkTitleContest(title, city, null);
    }

    /**
     * Checks whether a title is currently held by two or more in-play, uncontested minions under
     * its {@link Title#uniqueness()} rule, setting {@link Attributes#CONTESTED_TITLE} to
     * {@code true} on all holders when contested. For {@link TitleUniqueness#PER_CITY} titles
     * ({@link Title#PRINCE}, {@link Title#ARCHBISHOP}, {@link Title#BARON}), any two holders of a
     * city title for the same city contest one another regardless of sect/title kind. Does not
     * clear {@code CONTESTED_TITLE} when fewer than two holders remain; the last remaining
     * contender regains full title benefits during its controller's next unlock phase.
     *
     * @param title the title to check
     * @param city  the city name for {@link TitleUniqueness#PER_CITY} titles
     * @param clan  the clan name for {@link TitleUniqueness#PER_CLAN} titles
     * @return {@code true} if the title is contested by 2+ holders; {@code false} otherwise
     */
    public boolean checkTitleContest(Title title, String city, String clan) {
        if (title == null || title.uniqueness() == TitleUniqueness.NON_UNIQUE) {
            return false;
        }
        List<View> holders = titleHolders(title, city, clan);
        if (holders.size() >= 2) {
            // Victor Pelletier (201440): if his title would be contested, he immediately yields instead of contesting.
            boolean yieldedVictor = false;
            for (View holder : List.copyOf(holders)) {
                if ("201440".equals(holder.optionalString(Attributes.CARD_ID).orElse(null))
                        && !holder.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(this, holder)) {
                    holder.set(Attributes.TITLE, "");
                    holder.set(Attributes.CITY, (String) null);
                    holder.set(Attributes.CONTESTED_TITLE, false);
                    yieldedVictor = true;
                }
            }
            if (yieldedVictor) {
                holders = titleHolders(title, city, clan);
                if (holders.size() < 2) {
                    return false;
                }
            }
            // Rise of the Nephtali (101639): if Liaison would be contested with a younger vampire,
            // the younger vampire immediately yields instead of contesting.
            if (title == Title.LIAISON && holders.size() >= 2) {
                int maxCap = holders.stream()
                        .mapToInt(h -> h.integerValue(Attributes.CAPACITY, 0).value())
                        .max()
                        .orElse(0);
                boolean yieldedYounger = false;
                for (View holder : List.copyOf(holders)) {
                    if (holder.integerValue(Attributes.CAPACITY, 0).value() < maxCap) {
                        holder.set(Attributes.TITLE, "");
                        holder.set(Attributes.CONTESTED_TITLE, false);
                        yieldedYounger = true;
                    }
                }
                if (yieldedYounger) {
                    holders = titleHolders(title, city, clan);
                    if (holders.size() < 2) {
                        return false;
                    }
                }
            }
            for (View holder : holders) {
                if (!holder.optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
                    holder.set(Attributes.CONTESTED_TITLE, true);
                }
            }
            return true;
        }
        return false;
    }

    /**
     * Returns {@code true} if another in-play, uncontested minion besides {@code vampire} holds
     * the same unique/per-clan title or any city title ({@link Title#PRINCE},
     * {@link Title#ARCHBISHOP}, {@link Title#BARON}) for the same city.
     *
     * @param vampire the vampire view to check, may be null
     * @return {@code true} if at least one other contender exists
     */
    public boolean hasOtherTitleContender(View vampire) {
        if (vampire == null) {
            return false;
        }
        Title title = vampire.enumValue(Attributes.TITLE, Title.class, null).value();
        if (title == null || title.uniqueness() == TitleUniqueness.NON_UNIQUE) {
            return false;
        }
        String city = resolveTitleCity(vampire);
        String clan = resolveTitleClan(vampire);
        return titleHolders(title, city, clan).stream()
                .anyMatch(other -> !other.id().equals(vampire.id()));
    }

    private List<View> titleHolders(Title title, String city, String clan) {
        TitleUniqueness uniqueness = title.uniqueness();
        if (uniqueness == TitleUniqueness.NON_UNIQUE) {
            return List.of();
        }
        if (uniqueness == TitleUniqueness.PER_CITY && (city == null || city.isBlank())) {
            return List.of();
        }
        if (uniqueness == TitleUniqueness.PER_CLAN && (clan == null || clan.isBlank())) {
            return List.of();
        }
        String normalizedCity = city != null ? city.trim() : null;
        String normalizedClan = clan != null ? clan.trim() : null;
        return views()
                .filter(v -> v.isInPlay() && !v.isAnyContested()
                        && !v.optionalBoolean(Attributes.NON_CONTESTING, false))
                .filter(v -> {
                    Title holderTitle = v.enumValue(Attributes.TITLE, Title.class, null).value();
                    if (holderTitle == null) {
                        return false;
                    }
                    return switch (uniqueness) {
                        case NON_UNIQUE -> false;
                        case UNIQUE -> holderTitle == title;
                        case PER_CITY -> {
                            if (holderTitle.uniqueness() != TitleUniqueness.PER_CITY) {
                                yield false;
                            }
                            String holderCity = resolveTitleCity(v);
                            yield holderCity != null && normalizeCity(holderCity).equalsIgnoreCase(normalizeCity(normalizedCity));
                        }
                        case PER_CLAN -> {
                            if (holderTitle != title) {
                                yield false;
                            }
                            String holderClan = resolveTitleClan(v);
                            yield holderClan != null && holderClan.trim().equalsIgnoreCase(normalizedClan);
                        }
                    };
                })
                .toList();
    }

    private static String normalizeCity(String city) {
        if (city == null) {
            return "";
        }
        String trimmed = city.trim();
        if ("washington".equalsIgnoreCase(trimmed) || "washington d.c.".equalsIgnoreCase(trimmed)) {
            return "Washington, D.C.";
        }
        return trimmed;
    }

    private static String resolveTitleCity(View view) {
        return Optional.ofNullable(view.value(Attributes.CITY, null).value())
                .filter(s -> !s.isBlank())
                .or(() -> view.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                .or(() -> view.optionalCard().map(c -> c.get(Card.CITY)).filter(s -> !s.isBlank()))
                .or(() -> view.attachedViews().stream()
                        .map(attached -> Optional.ofNullable(attached.value(Attributes.CITY, null).value())
                                .filter(s -> !s.isBlank())
                                .or(() -> attached.optionalString(Attributes.CITY).filter(s -> !s.isBlank()))
                                .or(() -> attached.optionalCard()
                                        .map(c -> c.get(Card.CITY))
                                        .filter(s -> !s.isBlank()))
                                .orElse(null))
                        .filter(Objects::nonNull)
                        .findFirst())
                .orElse(null);
    }

    private static String resolveTitleClan(View view) {
        return view.optionalString(Attributes.CLAN)
                .filter(s -> !s.isBlank())
                .or(() -> view.optionalCard().map(c -> c.get(Card.CLAN)).filter(s -> !s.isBlank()))
                .orElse(null);
    }

    /**
     * Computes the blood cost {@code contestingVampire} must pay during its controller's unlock
     * phase to continue contesting its title (base 1 blood plus any active
     * {@link CostModifier.TitleContestCostModifier}s in play, floored at 0).
     *
     * @param contestingVampire the vampire contesting a title, must not be null
     * @return non-negative blood cost
     */
    public int titleContestBloodCost(View contestingVampire) {
        Objects.requireNonNull(contestingVampire, "contestingVampire is null");
        int extra = net.vekn.vtes.effects.ActiveModifiers.sumInt(
                this,
                Card::titleContestCostModifiers,
                (provider, modifier) -> modifier.extraBloodCost(this, provider, contestingVampire));
        return Math.max(0, 1 + extra);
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
            if (!createdEntities.remove(entityId)) {
                DirtyOrigin origin = dirtyOrigins.getOrDefault(entityId, captureOrigin(removed));
                removedOrigins.putIfAbsent(entityId, origin);
            }
            removed.revokeProvidedGameActions();
        } else {
            createdEntities.remove(entityId);
        }
        if (hasView(id) && !id.equals(entityId)) {
            GameView gameView = view();
            gameView.removeTriggersBySource(entityId);
            gameView.removeTriggersBySubject(entityId);
        }
        entities.remove(entityId);
        views.remove(entityId);
        dirtyEntities.remove(entityId);
        dirtyOrigins.remove(entityId);
        hostId.map(views::get).ifPresent(host -> {
            host.reconcile();
            markDirty(host.id());
        });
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
     * parent actions remain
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
     * parent actions remain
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
     * Prepares and sends an incremental ({@link ClientSerializationMode#DIRTY})
     * {@link GameStateMessage} to each player via {@link GameOutput#send(UUID, net.vekn.vtes.messages.OutboundGameMessage)},
     * skipping players whose delta is empty, and clears all dirty tracking state once sent.
     */
    public void sendGameState() {
        sendGameState(ClientSerializationMode.DIRTY);
    }

    /**
     * Prepares and sends a viewer-specific {@link GameStateMessage} to every player registered in
     * the game via {@link GameOutput#send(UUID, net.vekn.vtes.messages.OutboundGameMessage)}, skipping
     * empty deltas when {@code mode} is {@link ClientSerializationMode#DIRTY}, and clears all
     * dirty tracking state afterwards.
     *
     * @param mode full snapshot ({@code ALL}) or incremental delta ({@code DIRTY}), must not be null
     * @throws EngineInvalidArgumentException if {@code mode} is null
     */
    public void sendGameState(ClientSerializationMode mode) {
        sendGameState(mode, List.of());
    }

    /**
     * Prepares and sends viewer-specific {@link GameStateMessage} updates in {@code mode} to every
     * registered player as well as every external spectator subscriber in {@code spectatorExternalIds}
     * (sharing a single monotonic sequence number when at least one message is dispatched), skipping
     * empty deltas in {@link ClientSerializationMode#DIRTY} mode, and clears all dirty tracking state afterwards.
     *
     * @param mode                 full snapshot ({@code ALL}) or incremental delta ({@code DIRTY}), must not be null
     * @param spectatorExternalIds external subscriber UUIDs receiving redacted spectator views, must not be null or contain nulls
     * @throws EngineInvalidArgumentException if {@code mode} is null, {@code spectatorExternalIds} is null, or contains a null element
     */
    public void sendGameState(ClientSerializationMode mode, Collection<UUID> spectatorExternalIds) {
        TraceContext context = TraceContext.of(this, "sendGameState")
                .argument("mode", mode)
                .argument("spectatorExternalIds", spectatorExternalIds)
                .requireNonNull(mode, "Mode is null")
                .requireNonNull(spectatorExternalIds, "SpectatorExternalIds is null")
                .enter();

        Set<UUID> deduplicatedSpectators = new LinkedHashSet<>();
        for (UUID spectatorId : spectatorExternalIds) {
            if (spectatorId == null) {
                throw context.invalidArgument("SpectatorExternalId element is null").build();
            }
            deduplicatedSpectators.add(spectatorId);
        }

        List<PlayerView> orderedPlayers = new ArrayList<>();
        Set<UUID> seenPlayerIds = new HashSet<>();
        List<PlayerView> seated = view().players();
        if (seated != null) {
            for (PlayerView player : seated) {
                if (seenPlayerIds.add(player.id())) {
                    orderedPlayers.add(player);
                }
            }
        }
        views.values().stream()
                .filter(v -> v.type() == EntityType.PLAYER)
                .map(v -> v.as(PlayerView.class))
                .filter(p -> seenPlayerIds.add(p.id()))
                .sorted(Comparator.comparing(View::id))
                .forEach(orderedPlayers::add);

        record PendingDispatch(UUID externalId, UUID viewerPlayerId, ClientGameUpdate update) {
        }
        List<PendingDispatch> pending = new ArrayList<>(orderedPlayers.size() + deduplicatedSpectators.size());

        for (PlayerView player : orderedPlayers) {
            ClientGameUpdate update = environment.clientStateSerializer().project(this, player.id(), mode);
            if (mode == ClientSerializationMode.ALL || !isEmptyDelta(update)) {
                pending.add(new PendingDispatch(player.playerExternalId(), player.id(), update));
            }
        }
        for (UUID spectatorExternalId : deduplicatedSpectators) {
            ClientGameUpdate update = environment.clientStateSerializer().project(this, (UUID) null, mode);
            if (mode == ClientSerializationMode.ALL || !isEmptyDelta(update)) {
                pending.add(new PendingDispatch(spectatorExternalId, null, update));
            }
        }

        if (!pending.isEmpty()) {
            long sequence = view().advanceMessageSequence();
            for (PendingDispatch entry : pending) {
                GameStateMessage message = GameStateMessage.builder()
                        .gameId(id)
                        .playerId(entry.viewerPlayerId())
                        .sequence(sequence)
                        .state(entry.update())
                        .build();
                environment.output().send(entry.externalId(), message);
            }
        }
        clearDirty();
        context.leave();
    }

    /**
     * Prepares and sends a viewer-specific {@link GameStateMessage} to a single player
     * (e.g., for initial sync or reconnect with {@link ClientSerializationMode#ALL}), without
     * advancing the broadcast sequence or clearing pending dirty tracking state for other players.
     *
     * @param playerId entity UUID of the target {@link PlayerView}, must not be null
     * @param mode     full snapshot ({@code ALL}) or incremental delta ({@code DIRTY}), must not be null
     * @throws EngineInvalidArgumentException if {@code playerId} or {@code mode} is null, or the entity is not a player
     * @throws EngineNoSuchElementException   if no entity exists for {@code playerId}
     */
    public void sendGameState(UUID playerId, ClientSerializationMode mode) {
        TraceContext context = TraceContext.of(this, "sendGameState")
                .argument("playerId", playerId)
                .argument("mode", mode)
                .requireNonNull(playerId, "PlayerId is null")
                .requireNonNull(mode, "Mode is null")
                .enter();
        PlayerView player = getView(playerId, PlayerView.class);
        sendGameStateToPlayer(player, mode);
        context.leave();
    }

    /**
     * Prepares and sends a viewer-specific {@link GameStateMessage} to a single player view,
     * without advancing the broadcast sequence or clearing pending dirty tracking state for other players.
     *
     * @param player the target player view, must not be null
     * @param mode   full snapshot ({@code ALL}) or incremental delta ({@code DIRTY}), must not be null
     * @throws EngineInvalidArgumentException if {@code player} or {@code mode} is null
     * @throws EngineNoSuchElementException   if the player is not registered in this game
     */
    public void sendGameState(PlayerView player, ClientSerializationMode mode) {
        TraceContext context = TraceContext.of(this, "sendGameState")
                .argument("player", player)
                .argument("mode", mode)
                .requireNonNull(player, "Player is null")
                .requireNonNull(mode, "Mode is null")
                .enter();
        sendGameStateToPlayer(getView(player.id(), PlayerView.class), mode);
        context.leave();
    }

    /**
     * Prepares and sends a redacted spectator {@link GameStateMessage} ({@code playerId == null})
     * to a single spectator subscriber without advancing the broadcast sequence or clearing pending
     * dirty tracking state.
     *
     * @param spectatorExternalId external UUID of the target spectator subscriber, must not be null
     * @param mode                full snapshot ({@code ALL}) or incremental delta ({@code DIRTY}), must not be null
     * @throws EngineInvalidArgumentException if {@code spectatorExternalId} or {@code mode} is null
     */
    public void sendGameStateToSpectator(UUID spectatorExternalId, ClientSerializationMode mode) {
        TraceContext context = TraceContext.of(this, "sendGameStateToSpectator")
                .argument("spectatorExternalId", spectatorExternalId)
                .argument("mode", mode)
                .requireNonNull(spectatorExternalId, "SpectatorExternalId is null")
                .requireNonNull(mode, "Mode is null")
                .enter();
        ClientGameUpdate update = environment.clientStateSerializer().project(this, (UUID) null, mode);
        if (mode == ClientSerializationMode.DIRTY && isEmptyDelta(update)) {
            context.leave();
            return;
        }
        GameStateMessage message = GameStateMessage.builder()
                .gameId(id)
                .playerId(null)
                .sequence(view().messageSequence())
                .state(update)
                .build();
        environment.output().send(spectatorExternalId, message);
        context.leave();
    }

    private void sendGameStateToPlayer(PlayerView player, ClientSerializationMode mode) {
        ClientGameUpdate update = environment.clientStateSerializer().project(this, player.id(), mode);
        if (mode == ClientSerializationMode.DIRTY && isEmptyDelta(update)) {
            return;
        }
        GameStateMessage message = GameStateMessage.builder()
                .gameId(id)
                .playerId(player.id())
                .sequence(view().messageSequence())
                .state(update)
                .build();
        environment.output().send(player.playerExternalId(), message);
    }

    private static boolean isEmptyDelta(ClientGameUpdate update) {
        return update.game() == null
                && update.players().isEmpty()
                && update.entities().isEmpty()
                && update.removedEntityIds() == null
                && update.gameAction() == null
                && update.action() == null
                && update.referendum() == null
                && update.combat() == null
                && update.prompts() == null;
    }

    /**
     * Transient snapshot of an entity's visibility-relevant metadata captured prior to its
     * first mutation or removal in the current dirty cycle.
     *
     * @param type         the entity type
     * @param region       the entity region prior to mutation, or {@code null} if unset
     * @param controllerId the controlling player UUID prior to mutation, or {@code null} if unset
     */
    public record DirtyOrigin(EntityType type, Region region, UUID controllerId) {
        /**
         * Constructs a dirty origin snapshot, validating non-null entity type.
         */
        public DirtyOrigin {
            Objects.requireNonNull(type, "type is null");
        }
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
         * into the game using the environment's default {@link net.vekn.vtes.decks.DeckValidator}.
         *
         * @param playerId the UUID of the owning player
         * @param deck     the deck containing card IDs and quantities
         * @return this builder
         * @throws NullPointerException     if {@code playerId} or {@code deck} is null
         * @throws IllegalStateException    if {@code environment} has not been set
         * @throws IllegalArgumentException if the deck fails validation
         */
        public Builder playerDeck(UUID playerId, Deck deck) {
            if (environment == null) {
                throw new IllegalStateException("Environment is null");
            }
            return playerDeck(playerId, deck, environment.deckValidator());
        }

        /**
         * Validates and loads a player's crypt and library cards from a {@link Deck}
         * into the game using the specified {@link net.vekn.vtes.decks.DeckValidator}.
         *
         * @param playerId  the UUID of the owning player
         * @param deck      the deck containing card IDs and quantities
         * @param validator the deck validator to apply, must not be null
         * @return this builder
         * @throws NullPointerException     if {@code playerId}, {@code deck}, or {@code validator} is null
         * @throws IllegalStateException    if {@code environment} has not been set
         * @throws IllegalArgumentException if the deck fails validation
         */
        public Builder playerDeck(UUID playerId, Deck deck, net.vekn.vtes.decks.DeckValidator validator) {
            Objects.requireNonNull(playerId, "Player ID is null");
            Objects.requireNonNull(deck, "Deck is null");
            Objects.requireNonNull(validator, "Validator is null");
            if (environment == null) {
                throw new IllegalStateException("Environment is null");
            }
            if (!validator.validate(deck, environment.cards())) {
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
