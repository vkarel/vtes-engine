package net.vekn.vtes.views;

import java.util.logging.Logger;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.BurnPermanentEvent;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.exceptions.ValueFormatException;
import net.vekn.vtes.model.AttributeProvider;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.model.GameActionMap;
import net.vekn.vtes.model.GameProvider;
import net.vekn.vtes.model.IdProvider;
import net.vekn.vtes.model.LoggerProvider;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;

/**
 * Base abstract view representing a typed domain projection over an underlying
 * {@link Entity}.
 * Provides property conversions, attached view tracking, and an attribute
 * modifier evaluation pipeline.
 */
public abstract class View implements AttributeProvider, IdProvider, GameProvider, LoggerProvider {
    private static final Logger LOG = Logger.getLogger(View.class.getName());
    private static final String DEFAULT_USAGE_KEY = "*";

    private final Game game;
    private final UUID entityId;
    private final List<View> attachedViews = new ArrayList<>();
    private final List<AttributeEffect> attributeEffects = new ArrayList<>();

    private static final ThreadLocal<Set<String>> ACTIVE_GLOBAL_EVAL = ThreadLocal.withInitial(HashSet::new);
    private final GameActionMap gameActions = GameActionMap.create();

    /**
     * Constructs a view for the given game and entity identifier, asserting that
     * the entity type matches.
     *
     * @param game     the game instance, must not be null
     * @param entityId the UUID of the entity, must not be null
     * @throws EngineInvalidArgumentException if {@code game} or {@code entityId} is
     *                                        null,
     *                                        or if the underlying entity type does
     *                                        not match
     *                                        this view
     */
    @SuppressWarnings("this-escape")
    protected View(Game game, UUID entityId) {
        this.game = game;
        this.entityId = entityId;

        TraceContext context = TraceContext.of(this, "constructor")
                .requireNonNull(game, "game")
                .requireNonNull(entityId, "entityId");
        context.require(this::typeAssert, "Incorrect type");
        assignSelfGameActions();
    }

    /**
     * Returns the UUID of the underlying entity.
     *
     * @return the entity ID
     */
    @Override
    public UUID id() {
        return entityId;
    }

    /**
     * Returns the logger associated with this view.
     *
     * @return the logger
     */
    @Override
    public Logger logger() {
        return LOG;
    }

    /**
     * Returns the {@link EntityType} of the underlying entity.
     *
     * @return the entity type
     */
    public EntityType type() {
        return getEntity().type();
    }

    void markDirty() {
        game.markDirty(entityId);
    }

    /**
     * Returns the game instance associated with this view.
     *
     * @return the game
     */
    @Override
    public Game game() {
        return game;
    }

    /**
     * Sets a string attribute on the underlying entity, marking the entity dirty if
     * changed.
     *
     * @param attribute the attribute name, must not be null
     * @param value     the string value to set, or {@code null} to remove
     * @throws EngineInvalidArgumentException if {@code attribute} is null
     */
    public void set(String attribute, String value) {
        TraceContext.of(this, "set")
                .argument("attribute", attribute)
                .requireNonNull(attribute, "attribute is null");
        String current = get(attribute);
        if (Attributes.LIFE.equals(attribute) && current != null && value != null
                && isInPlay() && !isContested()
                && "true".equalsIgnoreCase(get(Attributes.CANNOT_GAIN_LIFE))) {
            try {
                if (Integer.parseInt(value) > Integer.parseInt(current)) {
                    return;
                }
            } catch (NumberFormatException ignored) {
                // Non-numeric life value falls through
            }
        }
        if (!Objects.equals(current, value)) {
            if (!Attributes.INDEX.equals(attribute)) {
                game.recordDirtyOrigin(this);
            }
            getEntity().set(attribute, value);
            markDirty();
            onAttributeChanged(attribute, value);
            if (this instanceof PlayerView pv && Attributes.POOL.equals(attribute)
                    && current != null && value != null) {
                try {
                    int oldPool = Integer.parseInt(current);
                    int newPool = Integer.parseInt(value);
                    if (newPool < oldPool) {
                        net.vekn.vtes.effects.StandardGameActions.applyPreyPoolLossArchetypes(game, pv);
                    }
                } catch (NumberFormatException ignored) {
                    // Non-numeric pool values are ignored.
                }
            }
        }
    }

    /**
     * Sets an integer attribute on the underlying entity.
     *
     * @param attribute the attribute name
     * @param value     the integer value
     */
    public void set(String attribute, int value) {
        set(attribute, String.valueOf(value));
    }

    /**
     * Sets a boolean attribute on the underlying entity.
     *
     * @param attribute the attribute name
     * @param value     the boolean value
     */
    public void set(String attribute, boolean value) {
        if (Attributes.LOCKED.equals(attribute) && !value && game() != null
                && net.vekn.vtes.cards.CardRequirements.isMinion().test(game(), this)
                && game().view().currentAction()
                        .map(a -> a.optionalBoolean(Attributes.MINIONS_CANNOT_UNLOCK, false))
                        .orElse(false)) {
            return;
        }
        set(attribute, String.valueOf(value));
    }

    /**
     * Sets a UUID attribute on the underlying entity.
     *
     * @param attribute the attribute name
     * @param value     the UUID value, or {@code null} to remove
     */
    public void set(String attribute, UUID value) {
        set(attribute, value != null ? value.toString() : null);
    }

    /**
     * Sets an enum attribute on the underlying entity by storing its name.
     *
     * @param <E>       the enum type
     * @param attribute the attribute name
     * @param value     the enum value, or {@code null} to remove
     */
    public <E extends Enum<E>> void set(String attribute, E value) {
        set(attribute, value != null ? value.name() : null);
    }

    /**
     * Casts this view to the specified target view class.
     *
     * @param <U>       the target view type
     * @param javaClass the class of the target view, must not be null
     * @return this view cast to {@code U}
     * @throws EngineInvalidArgumentException if {@code javaClass} is null or if
     *                                        this view
     *                                        cannot be cast to the specified class
     */
    public <U extends View> U as(Class<U> javaClass) {
        TraceContext context = TraceContext.of(this, "as")
                .argument("targetClass", javaClass != null ? javaClass.getName() : null)
                .requireNonNull(javaClass, "Target class is null");
        if (javaClass.isInstance(this)) {
            return javaClass.cast(this);
        }
        throw context.invalidArgument("Cannot cast to ${targetClass}")
                .build();
    }

    /**
     * Returns the mandatory {@link Region} where this entity currently resides.
     *
     * @return the region
     * @throws EngineNoSuchElementException   if the region attribute is missing
     * @throws EngineInvalidArgumentException if the region attribute is invalid
     */
    public Region region() {
        return mandatoryEnum(Attributes.REGION, Region.class);
    }

    /**
     * Moves this entity to the specified game region.
     *
     * @param region the target region, must not be null
     * @throws EngineInvalidArgumentException if {@code region} is null
     */
    public void moveTo(Region region) {
        TraceContext context = TraceContext.of(this, "moveTo")
                .argument("region", region)
                .requireNonNull(region, "Region is null")
                .enter();
        Region currentRegion = optionalEnum(Attributes.REGION, Region.class, null);
        if (region == Region.ASH_HEAP && currentRegion != Region.ASH_HEAP && game() != null) {
            UUID ownerId = optionalId(Attributes.OWNER)
                    .or(() -> optionalId(Attributes.CONTROLLER))
                    .orElse(null);
            int nextIndex = ownerId == null ? 0
                    : game().views()
                            .filter(v -> !v.id().equals(id()))
                            .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP)
                            .filter(v -> v.optionalId(Attributes.OWNER)
                                    .or(() -> v.optionalId(Attributes.CONTROLLER))
                                    .map(ownerId::equals)
                                    .orElse(false))
                            .mapToInt(v -> v.optionalInteger(Attributes.INDEX, -1))
                            .max()
                            .orElse(-1) + 1;
            set(Attributes.INDEX, nextIndex);
        }
        set(Attributes.REGION, region);
        if (region != Region.CONTESTED && optionalBoolean(Attributes.CONTESTED, false)) {
            set(Attributes.CONTESTED, false);
        }
        if (region != Region.READY && region != Region.TORPOR && region != Region.INCAPACITATED
                && region != Region.IN_PLAY && optionalBoolean(Attributes.CONTESTED_IN_PLAY, false)) {
            set(Attributes.CONTESTED_IN_PLAY, false);
        }
        if (region == Region.UNCONTROLLED && currentRegion != Region.UNCONTROLLED && game() != null) {
            List<View> attachedToMove = game().views()
                    .filter(v -> Optional.of(id()).equals(v.optionalId(Attributes.ATTACHED_TO)))
                    .toList();
            for (View attached : attachedToMove) {
                if (attached.optionalBoolean(Attributes.LOCKED, false)) {
                    attached.set(Attributes.LOCKED, false);
                }
                if (attached.optionalEnum(Attributes.REGION, Region.class, null) != Region.UNCONTROLLED) {
                    attached.moveTo(Region.UNCONTROLLED);
                }
            }
        } else if (currentRegion == Region.UNCONTROLLED && isInPlay() && game() != null) {
            List<View> attachedToRestore = game().views()
                    .filter(v -> Optional.of(id()).equals(v.optionalId(Attributes.ATTACHED_TO)))
                    .toList();
            for (View attached : attachedToRestore) {
                if (attached.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED) {
                    attached.moveTo(Region.IN_PLAY);
                }
            }
        }
        context.fine("Moved to region " + region);
        context.leave();
    }

    /**
     * Returns {@code true} if this entity is currently in play (READY, TORPOR,
     * INCAPACITATED,
     * or IN_PLAY).
     *
     * @return {@code true} if in play; {@code false} otherwise
     */
    public boolean isInPlay() {
        Region r = optionalEnum(Attributes.REGION, Region.class, null);
        return r == Region.READY || r == Region.TORPOR || r == Region.INCAPACITATED || r == Region.IN_PLAY;
    }

    /**
     * Returns {@code true} if this entity is contested (either in the CONTESTED
     * region or marked contested).
     *
     * @return {@code true} if contested; {@code false} otherwise
     */
    public boolean isContested() {
        return optionalEnum(Attributes.REGION, Region.class, null) == Region.CONTESTED
                || optionalBoolean(Attributes.CONTESTED, false);
    }

    /**
     * Returns {@code true} if this entity is a contested vampire remaining in play
     * under the 2-player variant rule.
     *
     * @return {@code true} if contested in play; {@code false} otherwise
     */
    public boolean isContestedInPlay() {
        return optionalBoolean(Attributes.CONTESTED_IN_PLAY, false);
    }

    /**
     * Returns {@code true} if this entity is contested either out of play
     * ({@link #isContested()}) or in play ({@link #isContestedInPlay()}).
     *
     * @return {@code true} if contested in any form; {@code false} otherwise
     */
    public boolean isAnyContested() {
        return isContested() || isContestedInPlay();
    }

    /**
     * Marks this entity as contested and moves it to {@link Region#CONTESTED}.
     */
    public void contest() {
        TraceContext context = TraceContext.of(this, "contest").enter();
        Region currentRegion = optionalEnum(Attributes.REGION, Region.class, null);
        if (currentRegion != null && currentRegion != Region.CONTESTED) {
            set(Attributes.PRE_CONTEST_REGION, currentRegion);
        }
        if (optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            set(Attributes.CONTESTED_TITLE, false);
        }
        moveTo(Region.CONTESTED);
        set(Attributes.CONTESTED, true);
        context.fine("Marked as contested");
        context.leave();
    }

    /**
     * Marks this vampire as contested while remaining in play (2-player variant
     * exception).
     */
    public void contestInPlay() {
        TraceContext context = TraceContext.of(this, "contestInPlay").enter();
        if (optionalBoolean(Attributes.CONTESTED_TITLE, false)) {
            set(Attributes.CONTESTED_TITLE, false);
        }
        set(Attributes.CONTESTED_IN_PLAY, true);
        context.fine("Marked as contested in play");
        context.leave();
    }

    /**
     * Initiates burning this view into {@link Region#ASH_HEAP}.
     * <p>
     * First recursively initiates burning all attached views, then pushes a
     * {@link BurnPermanentEvent}
     * for this entity onto the game event queue.
     */
    public void burn() {
        burn(Region.ASH_HEAP);
    }

    /**
     * Initiates burning this view into {@code targetRegion}.
     * <p>
     * Attached views are burned recursively before this view so their burn events
     * strictly precede
     * this entity's burn event on the queue. Duplicate burn events for the same
     * permanent ID are not
     * queued twice, and views already in {@link Region#ASH_HEAP},
     * {@link Region#REMOVED}, or
     * {@code targetRegion} are ignored.
     *
     * @param targetRegion destination region for this entity
     *                     ({@link Region#ASH_HEAP} or {@link Region#REMOVED})
     * @throws EngineInvalidArgumentException if {@code targetRegion} is null
     */
    public void burn(Region targetRegion) {
        TraceContext context = TraceContext.of(this, "burn")
                .argument("targetRegion", targetRegion)
                .enter();
        if (targetRegion == null) {
            throw context.invalidArgument("Target region must not be null").build();
        }
        Region currentRegion = optionalEnum(Attributes.REGION, Region.class, null);
        if (currentRegion == Region.ASH_HEAP || currentRegion == Region.REMOVED || currentRegion == targetRegion) {
            context.leave();
            return;
        }
        for (View attached : List.copyOf(attachedViews())) {
            Region attachedTarget = resolveAttachedBurnRegion(attached, targetRegion);
            attached.burn(attachedTarget);
        }
        boolean alreadyQueued = game().queue().stream()
                .anyMatch(existing -> existing instanceof BurnPermanentEvent burnEvent
                        && burnEvent.permanentId().equals(id()));
        if (!alreadyQueued) {
            game().queue().push(Events.burnPermanent(id(), targetRegion));
            context.fine("Queued burn event");
        }
        context.leave();
    }

    private Region resolveAttachedBurnRegion(View attached, Region hostTargetRegion) {
        if (hostTargetRegion != Region.REMOVED) {
            return Region.ASH_HEAP;
        }
        boolean controlledByOusted = attached.optionalId(Attributes.CONTROLLER)
                .flatMap(controllerId -> game().views()
                        .filter(v -> controllerId.equals(v.id()))
                        .filter(PlayerView.class::isInstance)
                        .map(PlayerView.class::cast)
                        .findFirst())
                .map(PlayerView::isOusted)
                .orElse(false);
        return controlledByOusted ? Region.REMOVED : Region.ASH_HEAP;
    }

    /**
     * Returns the mandatory card definition identifier associated with this entity.
     *
     * @return the card ID string
     * @throws EngineNoSuchElementException if the cardId attribute is missing
     */
    public String cardId() {
        return mandatoryString(Attributes.CARD_ID);
    }

    /**
     * Returns the mandatory owner player UUID.
     *
     * @return the owner UUID
     * @throws EngineNoSuchElementException   if the owner attribute is missing
     * @throws EngineInvalidArgumentException if the owner attribute is invalid
     */
    public UUID ownerId() {
        return mandatoryId(Attributes.OWNER);
    }

    /**
     * Returns the mandatory controller player UUID.
     *
     * @return the controller UUID
     * @throws EngineNoSuchElementException   if the controller attribute is missing
     * @throws EngineInvalidArgumentException if the controller attribute is invalid
     */
    public UUID controllerId() {
        return mandatoryId(Attributes.CONTROLLER);
    }

    /**
     * Resolves and returns the owning view for this entity.
     *
     * @return the owner view
     */
    public abstract View owner();

    /**
     * Resolves and returns the controlling view for this entity.
     *
     * @return the controller view
     */
    public abstract View controller();

    /**
     * Returns the optional effect level marker stored on this entity (e.g.
     * {@link Attributes#EFFECT_LEVEL_INFERIOR} or
     * {@link Attributes#EFFECT_LEVEL_SUPERIOR}).
     *
     * @return optional effect level marker
     */
    public Optional<String> effectLevel() {
        return optionalString(Attributes.EFFECT_LEVEL);
    }

    /**
     * Sets the effect level marker on the underlying entity.
     *
     * @param effectLevel the effect level marker, or {@code null} to clear
     */
    public void setEffectLevel(String effectLevel) {
        set(Attributes.EFFECT_LEVEL, effectLevel);
    }

    /**
     * Returns the ordered list of 3-letter discipline codes chosen when this action or effect
     * was played (e.g. {@code ["dom"]}, {@code ["DOM"]}, or {@code ["DOM", "FOR"]}).
     *
     * @return unmodifiable list of chosen discipline codes, or an empty list when none are recorded
     */
    public List<String> effectDisciplines() {
        String raw = optionalString(Attributes.EFFECT_DISCIPLINES).orElse(null);
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        List<String> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result.isEmpty() ? List.of() : List.copyOf(result);
    }

    /**
     * Persists the ordered list of 3-letter discipline codes chosen for this action or effect
     * onto the underlying entity.
     *
     * @param disciplines discipline codes to store, or {@code null}/empty to clear
     */
    public void setEffectDisciplines(List<String> disciplines) {
        if (disciplines == null || disciplines.isEmpty()) {
            set(Attributes.EFFECT_DISCIPLINES, (String) null);
            return;
        }
        List<String> cleaned = disciplines.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
        set(Attributes.EFFECT_DISCIPLINES, cleaned.isEmpty() ? null : String.join(",", cleaned));
    }

    /**
     * Returns an unmodifiable list of views currently attached to this entity.
     *
     * @return list of attached views
     */
    public List<View> attachedViews() {
        return Collections.unmodifiableList(attachedViews);
    }

    /**
     * Returns the optional UUID of the entity that this view is attached to.
     *
     * @return optional attached-to UUID
     */
    public Optional<UUID> attachedToId() {
        return optionalId(Attributes.ATTACHED_TO);
    }

    /**
     * Resolves and returns the view that this entity is attached to, if any.
     *
     * @return optional attached-to view
     */
    public Optional<View> attachedTo() {
        return attachedToId().map(game::getView);
    }

    /**
     * Attaches another view to this entity.
     *
     * @param view the view to attach, must not be null
     * @throws EngineInvalidArgumentException if {@code view} is null
     */
    public void attachView(View view) {
        TraceContext context = TraceContext.of(this, "attachView")
                .argument("view", view)
                .requireNonNull(view, "View is null")
                .enter();
        view.set(Attributes.ATTACHED_TO, id());
        if (!attachedViews.contains(view)) {
            attachedViews.add(view);
        }
        view.assignProvidedGameActions();
        refreshGameActions();
        view.registerTriggers();
        markDirty();
        context.fine("Attached view " + view.id());
        context.leave();
    }

    /**
     * Detaches a view from this entity.
     *
     * @param view the view to detach, must not be null
     * @throws EngineInvalidArgumentException if {@code view} is null
     */
    public void detachView(View view) {
        TraceContext context = TraceContext.of(this, "detachView")
                .argument("view", view)
                .requireNonNull(view, "View is null")
                .enter();
        if (Optional.of(id()).equals(view.optionalId(Attributes.ATTACHED_TO))) {
            view.set(Attributes.ATTACHED_TO, (String) null);
        }
        attachedViews.remove(view);
        removeGameActionsFrom(view.id());
        view.revokeProvidedGameActions();
        refreshGameActions();
        view.registerTriggers();
        markDirty();
        context.fine("Detached view " + view.id());
        context.leave();
    }

    /**
     * Registers an attribute effect directly on this view.
     *
     * @param effect the attribute effect to add, must not be null
     * @throws EngineInvalidArgumentException if {@code effect} is null
     */
    public void addAttributeEffect(AttributeEffect effect) {
        TraceContext.of(this, "addAttributeEffect")
                .argument("effect", effect)
                .requireNonNull(effect, "effect is null");
        this.attributeEffects.add(effect);
        refreshAffectedGameActions();
        markDirty();
        markHostDirty();
    }

    /**
     * Removes an attribute effect from this view.
     *
     * @param effect the attribute effect to remove, must not be null
     * @throws EngineInvalidArgumentException if {@code effect} is null
     */
    public void removeAttributeEffect(AttributeEffect effect) {
        TraceContext.of(this, "removeAttributeEffect")
                .argument("effect", effect)
                .requireNonNull(effect, "effect is null");
        this.attributeEffects.remove(effect);
        refreshAffectedGameActions();
        markDirty();
        markHostDirty();
    }

    /**
     * Clears all direct attribute effects registered on this view.
     */
    public void clearAttributeEffects() {
        this.attributeEffects.clear();
        refreshAffectedGameActions();
        markDirty();
        markHostDirty();
    }

    /**
     * Returns an unmodifiable list of attribute effects directly attached to this
     * view.
     *
     * @return list of direct attribute effects
     */
    public List<AttributeEffect> attributeEffects() {
        return Collections.unmodifiableList(attributeEffects);
    }

    /**
     * Returns the list of attribute effects provided by this view to a host view
     * (e.g. when attached).
     * Returns an empty list if this view is out of play or contested.
     *
     * @param host the host view receiving the effects
     * @return list of provided attribute effects
     */
    public List<AttributeEffect> providedAttributeEffects(View host) {
        if (isContested() || (optionalEnum(Attributes.REGION, Region.class, null) != null && !isInPlay())) {
            return List.of();
        }
        List<AttributeEffect> effects = new ArrayList<>();
        for (AttributeEffect effect : this.attributeEffects) {
            if (!effect.isGlobal() && effect.matchesEffectLevel(this)) {
                effects.add(effect);
            }
        }
        Optional<String> cId = optionalString(Attributes.CARD_ID);
        if (cId.isPresent() && game() != null && game().cards() != null) {
            Card card = game().cards().byId(cId.get());
            if (card != null) {
                for (AttributeEffect effect : card.attributeEffects()) {
                    if (!effect.isGlobal() && effect.matchesEffectLevel(this)) {
                        effects.add(effect);
                    }
                }
            }
        }
        return Collections.unmodifiableList(effects);
    }

    /**
     * Returns an unmodifiable list of all attribute effects applicable to this
     * view,
     * including direct effects and effects provided by attached views.
     *
     * @return list of all applicable attribute effects
     */
    public List<AttributeEffect> allAttributeEffects() {
        if (isContested()) {
            return List.of();
        }
        List<AttributeEffect> all = new ArrayList<>(this.attributeEffects);
        for (View attached : attachedViews()) {
            all.addAll(attached.providedAttributeEffects(this));
        }
        return Collections.unmodifiableList(all);
    }

    /**
     * Resolves the buried base {@link Card} when this view is a merged advanced vampire
     * ({@link Attributes#MERGED_CARD_ID}), or empty otherwise.
     *
     * @return optional merged base card definition
     */
    public Optional<Card> optionalMergedCard() {
        return optionalString(Attributes.MERGED_CARD_ID)
                .filter(id -> !id.isBlank() && game != null && game.cards() != null)
                .map(id -> {
                    try {
                        return game.cards().byId(id);
                    } catch (RuntimeException ignored) {
                        return null;
                    }
                });
    }

    /**
     * Evaluates the string value of an attribute through the attribute modifier
     * pipeline.
     *
     * @param attribute the attribute name, must not be null
     * @return the evaluated {@link Value}
     */
    public Value<String> value(String attribute) {
        return value(attribute, null);
    }

    /**
     * Evaluates the string value of an attribute through the modifier pipeline with
     * a fallback default.
     *
     * @param attribute    the attribute name, must not be null
     * @param defaultValue the fallback value if the attribute is absent
     * @return the evaluated {@link Value}
     * @throws EngineInvalidArgumentException if {@code attribute} is null
     */
    public Value<String> value(String attribute, String defaultValue) {
        TraceContext.of(this, "value")
                .argument("attribute", attribute)
                .requireNonNull(attribute, "attribute is null");

        Value<String> current = resolveBaseValue(attribute, defaultValue);
        if (isContested()) {
            return current;
        }
        for (AttributeEffect effect : attributeEffects) {
            if (effect.appliesTo(attribute, this, this)) {
                current = effect.alter(this, current);
            }
        }
        if (!Attributes.HAND_SIZE.equals(attribute) && isInPlay()) {
            Card card = optionalCard().orElse(null);
            if (card != null && (card.isVampire() || card.isAlly() || card.isImbued() || card.isLocation())) {
                for (AttributeEffect effect : card.attributeEffects()) {
                    if (!effect.isGlobal()
                            && effect.matchesEffectLevel(this)
                            && effect.appliesTo(attribute, this, this)) {
                        current = effect.alter(this, this, current);
                    }
                }
            }
            Card mergedCard = optionalMergedCard().orElse(null);
            if (mergedCard != null) {
                for (AttributeEffect effect : mergedCard.attributeEffects()) {
                    if (!effect.isGlobal()
                            && effect.matchesEffectLevel(this)
                            && effect.appliesTo(attribute, this, this)) {
                        current = effect.alter(this, this, current);
                    }
                }
            }
        }
        for (View attached : attachedViews()) {
            for (AttributeEffect effect : attached.providedAttributeEffects(this)) {
                if (effect.appliesTo(attribute, attached, this)) {
                    current = effect.alter(attached, this, current);
                }
            }
        }
        for (AttributeEffect effect : extraAttributeEffects()) {
            if (effect.appliesTo(attribute, this, this)) {
                current = effect.alter(this, this, current);
            }
        }
        current = applyGlobalAttributeEffects(attribute, current);
        return current;
    }

    private Value<String> applyGlobalAttributeEffects(String attribute, Value<String> current) {
        if (game == null || game.cards() == null) {
            return current;
        }
        String evalKey = id() + ":" + attribute;
        Set<String> active = ACTIVE_GLOBAL_EVAL.get();
        if (!active.add(evalKey)) {
            return current;
        }
        try {
            Value<String> result = current;
            List<View> providers = game.views()
                    .filter(v -> v.isInPlay() && !v.isContested())
                    .toList();
            for (View provider : providers) {
                Card providerCard = provider.optionalCard().orElse(null);
                if (providerCard == null) {
                    continue;
                }
                for (AttributeEffect effect : providerCard.attributeEffects()) {
                    if (effect.isGlobal()
                            && attribute.equals(effect.attribute())
                            && effect.appliesTo(attribute, provider, this)) {
                        result = effect.alter(provider, this, result);
                    }
                }
            }
            return result;
        } finally {
            active.remove(evalKey);
            if (active.isEmpty()) {
                ACTIVE_GLOBAL_EVAL.remove();
            }
        }
    }

    /**
     * Returns additional {@link AttributeEffect}s gathered from non-attached
     * sources
     * (such as ready minions granting {@link Attributes#HAND_SIZE} to their
     * controller).
     *
     * @return extra attribute effects for this view
     */
    protected List<AttributeEffect> extraAttributeEffects() {
        return List.of();
    }

    /**
     * Evaluates an integer attribute through the modifier pipeline.
     *
     * @param attribute    the attribute name
     * @param defaultValue default integer value
     * @return the evaluated integer {@link Value}
     */
    public Value<Integer> integerValue(String attribute, int defaultValue) {
        Value<String> raw = value(attribute, String.valueOf(defaultValue));
        return raw.map(Conversions::toInteger);
    }

    /**
     * Evaluates an enum attribute through the modifier pipeline.
     *
     * @param <E>       the enum type
     * @param attribute the attribute name
     * @param enumClass the enum class
     * @return the evaluated enum {@link Value}
     */
    public <E extends Enum<E>> Value<E> enumValue(String attribute, Class<E> enumClass) {
        return enumValue(attribute, enumClass, null);
    }

    /**
     * Evaluates an enum attribute through the modifier pipeline with a default
     * value.
     *
     * @param <E>          the enum type
     * @param attribute    the attribute name
     * @param enumClass    the enum class, must not be null
     * @param defaultValue default enum constant
     * @return the evaluated enum {@link Value}
     * @throws EngineInvalidArgumentException if {@code enumClass} is null
     */
    public <E extends Enum<E>> Value<E> enumValue(String attribute, Class<E> enumClass, E defaultValue) {
        TraceContext.of(this, "enumValue")
                .argument("attribute", attribute)
                .argument("enumClass", enumClass)
                .argument("default", defaultValue)
                .requireNonNull(enumClass, "enumClass is null")
                .enter();
        Value<String> raw = value(attribute, defaultValue != null ? defaultValue.name() : null);
        return raw.map(v -> v != null && !v.isBlank() ? Conversions.toEnum(v, enumClass) : defaultValue);
    }

    /**
     * Evaluates a boolean attribute through the modifier pipeline.
     *
     * @param attribute    the attribute name
     * @param defaultValue default boolean value
     * @return the evaluated boolean {@link Value}
     */
    public Value<Boolean> booleanValue(String attribute, boolean defaultValue) {
        Value<String> raw = value(attribute, String.valueOf(defaultValue));
        return raw.map(Boolean::valueOf);
    }

    private Value<String> resolveBaseValue(String attribute, String defaultValue) {
        String entityValue = getEntity().get(attribute);
        if (entityValue != null) {
            return Value.of(entityValue, "Entity attribute");
        }

        Optional<String> cId = optionalString(Attributes.CARD_ID);
        if (cId.isPresent() && game() != null && game().cards() != null) {
            Card card = game().cards().byId(cId.get());
            if (card != null) {
                String cardValue = card.get(attribute);
                if (cardValue != null) {
                    String cardName = card.name() != null ? card.name() : cId.get();
                    return Value.of(cardValue, "Base from card " + cardName);
                }
            }
        }

        return Value.of(defaultValue, defaultValue != null ? "Default value" : null);
    }

    /**
     * Returns the raw {@link Entity} backing this view.
     *
     * @return the entity
     */
    protected Entity getEntity() {
        return game.getEntity(entityId);
    }

    @Override
    public String get(String attribute) {
        String entityValue = getEntity().get(attribute);
        if (entityValue != null) {
            return entityValue;
        }
        String cardId = getEntity().get(Attributes.CARD_ID);
        if (cardId != null && game != null && game.cards() != null) {
            Card card = game.cards().byId(cardId);
            if (card != null) {
                return card.get(attribute);
            }
        }
        return null;
    }

    /**
     * Resolves the static {@link Card} definition associated with this view's card
     * ID.
     *
     * @return the card definition
     */
    public Card card() {
        return game.cards().byId(cardId());
    }

    /**
     * Resolves and returns the optional static {@link Card} definition associated
     * with this view's card ID, if {@code cardId} is present.
     *
     * @return optional card definition
     */
    public Optional<Card> optionalCard() {
        if (game == null || game.cards() == null) {
            return Optional.empty();
        }
        return optionalString(Attributes.CARD_ID).map(game.cards()::byId);
    }

    /**
     * Returns an unmodifiable list of game action definitions currently assigned to
     * this view.
     *
     * @return list of assigned game action definitions
     */
    public List<GameActionDefinition> gameActions() {
        if (isAnyContested()) {
            return gameActionEntries().stream()
                    .map(GameActionMap.GameActionEntry::definition)
                    .toList();
        }
        return gameActions.values();
    }

    /**
     * Returns an unmodifiable list of assigned game action entries preserving their
     * originating provider entity UUID alongside each definition.
     *
     * @return list of provider-action entries assigned to this view
     */
    public List<GameActionMap.GameActionEntry> gameActionEntries() {
        List<GameActionMap.GameActionEntry> base = gameActions.entries();
        if (!isAnyContested() || game == null || game.gameActionDefinitions() == null) {
            return base;
        }
        List<GameActionMap.GameActionEntry> combined = new ArrayList<>(base);
        addContestedStandardAction(combined, net.vekn.vtes.effects.StandardGameActions.PAY_PERMANENT_CONTEST);
        addContestedStandardAction(combined, net.vekn.vtes.effects.StandardGameActions.YIELD_PERMANENT_CONTEST);
        return Collections.unmodifiableList(combined);
    }

    private void addContestedStandardAction(List<GameActionMap.GameActionEntry> target, String actionId) {
        if (target.stream().anyMatch(e -> actionId.equals(e.definition().id()))) {
            return;
        }
        game.gameActionDefinitions().findById(actionId)
                .ifPresent(def -> target.add(new GameActionMap.GameActionEntry(entityId, def)));
    }

    /**
     * Returns an unmodifiable list of game action definitions currently assigned to
     * this view that are usable in the current game state.
     *
     * @return list of usable game action definitions
     */
    public List<GameActionDefinition> usableGameActions() {
        return gameActionEntries().stream()
                .filter(entry -> entry.definition().isUsable(game, resolveActionProvider(entry.providerId()), this))
                .map(GameActionMap.GameActionEntry::definition)
                .toList();
    }

    private View resolveActionProvider(UUID providerId) {
        if (providerId == null || providerId.equals(entityId) || !hasGameViews()) {
            return this;
        }
        return game.views()
                .filter(v -> providerId.equals(v.id()))
                .findFirst()
                .orElse(this);
    }

    /**
     * Removes all game actions assigned to this view by the specified provider
     * entity UUID.
     *
     * @param providerId the UUID of the provider entity, must not be null
     * @throws EngineInvalidArgumentException if {@code providerId} is null
     */
    public void removeGameActionsFrom(UUID providerId) {
        TraceContext.of(this, "removeGameActionsFrom")
                .argument("providerId", providerId)
                .requireNonNull(providerId, "Provider ID is null");
        gameActions.removeByProvider(providerId);
    }

    /**
     * Synchronizes game actions provided by this view to eligible targets and
     * game actions received by this view from active in-play providers.
     */
    public void syncProvidedGameActions() {
        assignProvidedGameActions();
        receiveProvidedGameActions();
    }

    /**
     * Revokes all game actions provided by this view across all other views in
     * the game.
     */
    public void revokeProvidedGameActions() {
        if (!hasGameViews()) {
            return;
        }
        for (View view : game.views().toList()) {
            if (!view.id().equals(entityId)) {
                view.removeGameActionsFrom(entityId);
            }
        }
    }

    private boolean hasGameViews() {
        return game != null && game.views() != null;
    }

    private void markHostDirty() {
        attachedToId().ifPresent(hostId -> {
            if (hasGameViews() && game.views().anyMatch(v -> hostId.equals(v.id()))) {
                game.markDirty(hostId);
            }
        });
    }

    private boolean requiresAttachment() {
        return optionalCard()
                .map(card -> {
                    String cardType = card.get(Card.TYPE);
                    return "Equipment".equals(cardType) || "Retainer".equals(cardType);
                })
                .orElse(false);
    }

    /**
     * Returns the list of standard/intrinsic game action definition identifiers
     * belonging directly to this view type even without a static {@link Card}
     * backing.
     * Subclasses such as {@link PlayerView} may override this hook.
     *
     * @return unmodifiable list of intrinsic game action IDs
     */
    protected List<String> intrinsicGameActionIds() {
        return List.of();
    }

    /**
     * Returns {@code true} if this view is eligible to receive game actions
     * provided
     * by in-play cards (an uncontested in-play entity or an active non-ousted
     * player).
     *
     * @return {@code true} if this view can receive provided game actions;
     *         {@code false} otherwise
     */
    protected boolean canReceiveProvidedGameActions() {
        return (isInPlay() && !isContested())
                || (this instanceof PlayerView player && !player.isOusted());
    }

    private void assignSelfGameActions() {
        if (game == null || game.gameActionDefinitions() == null) {
            return;
        }
        gameActions.removeByProvider(entityId);
        optionalCard().ifPresent(card -> card.gameActions(game)
                .filter(def -> def.isAssignable(game, this))
                .forEach(def -> gameActions.add(entityId, def)));
        optionalMergedCard().ifPresent(mergedCard -> mergedCard.gameActions(game)
                .filter(def -> def.isAssignable(game, this))
                .forEach(def -> gameActions.add(entityId, def)));
        for (String actionId : intrinsicGameActionIds()) {
            game.gameActionDefinitions().findById(actionId)
                    .filter(def -> def.isAssignable(game, this))
                    .ifPresent(def -> gameActions.add(entityId, def));
        }
    }

    private void assignProvidedGameActions() {
        if (!hasGameViews()) {
            return;
        }
        revokeProvidedGameActions();
        if (!isInPlay() || isContested()) {
            return;
        }
        List<GameActionDefinition> provided = new ArrayList<>();
        optionalCard().ifPresent(card -> card.providedGameActions(game).forEach(provided::add));
        optionalMergedCard().ifPresent(mergedCard -> mergedCard.providedGameActions(game).forEach(provided::add));
        if (provided.isEmpty()) {
            return;
        }
        Optional<UUID> hostId = attachedToId();
        boolean attachedToNonPlayer = hostId.isPresent()
                && game.views()
                        .filter(target -> target.id().equals(hostId.get()))
                        .findFirst()
                        .map(target -> target.type() != EntityType.PLAYER)
                        .orElse(true);
        if (attachedToNonPlayer) {
            game.views()
                    .filter(target -> target.id().equals(hostId.get()))
                    .filter(View::canReceiveProvidedGameActions)
                    .findFirst()
                    .ifPresent(host -> provided.stream()
                            .filter(def -> def.isAssignable(game, host))
                            .forEach(def -> host.gameActions.add(entityId, def)));
            for (View target : game.views().toList()) {
                if (!target.canReceiveProvidedGameActions() || target.id().equals(hostId.get())) {
                    continue;
                }
                if (target.type() == EntityType.PLAYER) {
                    provided.stream()
                            .filter(def -> def.isAssignable(game, target))
                            .forEach(def -> target.gameActions.add(entityId, def));
                } else {
                    provided.stream()
                            .filter(def -> isGlobalAttachedProvidedAction(def.id()))
                            .filter(def -> def.isAssignable(game, target))
                            .forEach(def -> target.gameActions.add(entityId, def));
                }
            }
        } else if (!requiresAttachment()) {
            for (View target : game.views().toList()) {
                if (!target.id().equals(entityId) && target.canReceiveProvidedGameActions()) {
                    provided.stream()
                            .filter(def -> def.isAssignable(game, target))
                            .forEach(def -> target.gameActions.add(entityId, def));
                }
            }
        }
    }

    private static boolean isGlobalAttachedProvidedAction(String defId) {
        return "100897:enter_combat".equals(defId)
                || "101384:burn".equals(defId)
                || "101872:burn".equals(defId)
                || "100084:burn_referendum".equals(defId)
                || "101191:destroy".equals(defId);
    }

    private void receiveProvidedGameActions() {
        if (!hasGameViews() || game.gameActionDefinitions() == null) {
            return;
        }
        gameActions.removeExternalProviders(entityId);
        if (!canReceiveProvidedGameActions()) {
            return;
        }
        for (View provider : game.views().toList()) {
            if (provider.id().equals(entityId) || !provider.isInPlay() || provider.isContested()) {
                continue;
            }
            Optional<UUID> attachedTarget = provider.attachedToId();
            boolean attachedToNonPlayer = attachedTarget.isPresent()
                    && game.views()
                            .filter(target -> target.id().equals(attachedTarget.get()))
                            .findFirst()
                            .map(target -> target.type() != EntityType.PLAYER)
                            .orElse(true);
            boolean applies = attachedToNonPlayer
                    ? (entityId.equals(attachedTarget.get()) || type() == EntityType.PLAYER)
                    : !provider.requiresAttachment();
            provider.optionalCard().ifPresent(card -> card.providedGameActions(game)
                    .filter(def -> applies
                            || (attachedToNonPlayer && isGlobalAttachedProvidedAction(def.id())))
                    .filter(def -> def.isAssignable(game, this))
                    .forEach(def -> gameActions.add(provider.id(), def)));
            provider.optionalMergedCard().ifPresent(mergedCard -> mergedCard.providedGameActions(game)
                    .filter(def -> applies
                            || (attachedToNonPlayer && isGlobalAttachedProvidedAction(def.id())))
                    .filter(def -> def.isAssignable(game, this))
                    .forEach(def -> gameActions.add(provider.id(), def)));
        }
    }

    private void refreshGameActions() {
        assignSelfGameActions();
        syncProvidedGameActions();
    }

    private void refreshAffectedGameActions() {
        refreshGameActions();
        if (hasGameViews()) {
            attachedToId()
                    .flatMap(hostId -> game.views().filter(v -> v.id().equals(hostId)).findFirst())
                    .ifPresent(View::refreshGameActions);
        }
    }

    /**
     * Synchronizes transient triggers originating from this view with
     * {@link GameView}.
     * Clears any stale triggers previously registered by this view and registers
     * all declared
     * card triggers whose {@link Attributes#EFFECT_LEVEL} and
     * {@link TriggerSubjectScope}
     * resolve cleanly while this entity is in an uncontested in-play region.
     */
    public void registerTriggers() {
        if (game == null || !game.hasView(game.id())) {
            return;
        }
        GameView gameView = game.view();
        gameView.removeTriggersBySource(entityId);
        if (!isInPlay() || isContested()) {
            return;
        }
        optionalCard().ifPresent(card -> registerCardTriggers(gameView, card));
        optionalMergedCard().ifPresent(mergedCard -> registerCardTriggers(gameView, mergedCard));
    }

    private void registerCardTriggers(GameView gameView, Card card) {
        String currentEffectLevel = get(Attributes.EFFECT_LEVEL);
        UUID controllerId = optionalId(Attributes.CONTROLLER).orElse(null);
        card.triggers(game).forEach(def -> {
            if (def.effectLevel().isPresent()
                    && !def.effectLevel().get().equalsIgnoreCase(currentEffectLevel)) {
                return;
            }
            resolveTriggerSubjectId(def.subjectScope())
                    .ifPresent(subjectId -> gameView.registerTrigger(
                            Trigger.create(entityId, subjectId, controllerId, def)));
        });
    }

    private Optional<UUID> resolveTriggerSubjectId(TriggerSubjectScope scope) {
        return switch (scope) {
            case SELF -> Optional.of(entityId);
            case CONTROLLER -> Optional.of(optionalId(Attributes.CONTROLLER).orElse(entityId));
            case ATTACHED_HOST -> resolveValidTriggerHost().map(View::id);
            case ATTACHED_HOST_CONTROLLER -> resolveValidTriggerHost()
                    .flatMap(host -> host.optionalId(Attributes.CONTROLLER));
        };
    }

    private Optional<View> resolveValidTriggerHost() {
        return attachedToId()
                .filter(game::hasView)
                .map(game::getView)
                .filter(host -> host.isInPlay() && !host.isContested());
    }

    private void refreshAttachedTriggers() {
        if (game == null || !hasGameViews()) {
            return;
        }
        game.views()
                .filter(view -> Optional.of(entityId).equals(view.optionalId(Attributes.ATTACHED_TO)))
                .toList()
                .forEach(View::registerTriggers);
    }

    private void onAttributeChanged(String attribute, String value) {
        if (Attributes.INDEX.equals(attribute)) {
            return;
        }
        if (Attributes.CARD_ID.equals(attribute)
                || Attributes.MERGED_CARD_ID.equals(attribute)
                || Attributes.REGION.equals(attribute)
                || Attributes.CONTESTED.equals(attribute)
                || Attributes.EFFECT_LEVEL.equals(attribute)) {
            refreshAffectedGameActions();
            registerTriggers();
            refreshAttachedTriggers();
            markHostDirty();
        } else if (Attributes.ATTACHED_TO.equals(attribute)) {
            if (value != null) {
                assignProvidedGameActions();
            } else {
                revokeProvidedGameActions();
            }
            registerTriggers();
        } else if (Attributes.CONTROLLER.equals(attribute)) {
            if (isInPlay() && !isContested()) {
                refreshGameActions();
            }
            registerTriggers();
            refreshAttachedTriggers();
        } else if (Attributes.OUSTED.equals(attribute)) {
            registerTriggers();
        } else if (isInPlay() && !isContested()) {
            refreshGameActions();
        }
    }

    private <T> T convert(String attribute, Function<String, T> converter) {
        TraceContext context = TraceContext.of(this, "convert")
                .argument("attribute", attribute);
        String raw = get(attribute);
        if (raw == null || raw.isEmpty()) {
            throw context.noSuchElement("Conversion failed for attribute '${attribute}'")
                    .build();
        }
        try {
            return converter.apply(raw);
        } catch (ValueFormatException e) {
            throw context.invalidArgument("Conversion failed for attribute '${attribute}'")
                    .cause(e)
                    .build();
        }
    }

    private <T> Optional<T> convertOptional(String attribute, Function<String, T> converter) {
        TraceContext context = TraceContext.of(this, "convertOptional")
                .argument("attribute", attribute);
        String raw = get(attribute);
        if (raw == null || raw.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(converter.apply(raw));
        } catch (ValueFormatException e) {
            throw context.invalidArgument("Conversion failed for attribute '${attribute}'")
                    .cause(e)
                    .build();
        }
    }

    /**
     * Retrieves a mandatory string attribute, throwing an exception if absent.
     *
     * @param attribute the attribute name
     * @return the string value
     * @throws EngineNoSuchElementException if absent
     */
    public String mandatoryString(String attribute) {
        return convert(attribute, Function.identity());
    }

    /**
     * Retrieves a mandatory integer attribute, throwing an exception if absent or
     * invalid.
     *
     * @param attribute the attribute name
     * @return the integer value
     * @throws EngineNoSuchElementException   if absent
     * @throws EngineInvalidArgumentException if not an integer
     */
    public Integer mandatoryInteger(String attribute) {
        return convert(attribute, Conversions::toInteger);
    }

    /**
     * Retrieves a mandatory UUID attribute, throwing an exception if absent or
     * invalid.
     *
     * @param attribute the attribute name
     * @return the UUID value
     * @throws EngineNoSuchElementException   if absent
     * @throws EngineInvalidArgumentException if not a UUID
     */
    public UUID mandatoryId(String attribute) {
        return convert(attribute, Conversions::toId);
    }

    /**
     * Retrieves a mandatory enum attribute, throwing an exception if absent or
     * invalid.
     *
     * @param <E>       the enum type
     * @param attribute the attribute name
     * @param enumClass the enum class
     * @return the enum constant
     * @throws EngineNoSuchElementException   if absent
     * @throws EngineInvalidArgumentException if invalid
     */
    public <E extends Enum<E>> E mandatoryEnum(String attribute, Class<E> enumClass) {
        return convert(attribute, raw -> Conversions.toEnum(raw, enumClass));
    }

    /**
     * Retrieves a mandatory boolean attribute.
     *
     * @param attribute the attribute name
     * @return the boolean value
     * @throws EngineNoSuchElementException if absent
     */
    public Boolean mandatoryBoolean(String attribute) {
        return convert(attribute, Boolean::valueOf);
    }

    /**
     * Retrieves an optional string attribute.
     *
     * @param attribute the attribute name
     * @return optional string value
     */
    public Optional<String> optionalString(String attribute) {
        return convertOptional(attribute, Function.identity());
    }

    /**
     * Retrieves an optional integer attribute.
     *
     * @param attribute the attribute name
     * @return optional integer value
     */
    public Optional<Integer> optionalInteger(String attribute) {
        return convertOptional(attribute, Conversions::toInteger);
    }

    /**
     * Retrieves an optional UUID attribute.
     *
     * @param attribute the attribute name
     * @return optional UUID value
     */
    public Optional<UUID> optionalId(String attribute) {
        return convertOptional(attribute, Conversions::toId);
    }

    /**
     * Retrieves an optional enum attribute.
     *
     * @param <E>       the enum type
     * @param attribute the attribute name
     * @param enumClass the enum class
     * @return optional enum value
     */
    public <E extends Enum<E>> Optional<E> optionalEnum(String attribute, Class<E> enumClass) {
        return convertOptional(attribute, raw -> Conversions.toEnum(raw, enumClass));
    }

    /**
     * Retrieves an optional boolean attribute.
     *
     * @param attribute the attribute name
     * @return optional boolean value
     */
    public Optional<Boolean> optionalBoolean(String attribute) {
        return convertOptional(attribute, Conversions::toBoolean);
    }

    /**
     * Retrieves an optional string attribute with a fallback default.
     *
     * @param attribute    the attribute name
     * @param defaultValue default value
     * @return the string value or default
     */
    public String optionalString(String attribute, String defaultValue) {
        return optionalString(attribute).orElse(defaultValue);
    }

    /**
     * Retrieves an optional integer attribute with a fallback default.
     *
     * @param attribute    the attribute name
     * @param defaultValue default integer value
     * @return the integer value or default
     */
    public Integer optionalInteger(String attribute, int defaultValue) {
        return optionalInteger(attribute).orElse(defaultValue);
    }

    /**
     * Retrieves an optional UUID attribute with a fallback default.
     *
     * @param attribute    the attribute name
     * @param defaultValue default UUID
     * @return the UUID value or default
     */
    public UUID optionalId(String attribute, UUID defaultValue) {
        return optionalId(attribute).orElse(defaultValue);
    }

    /**
     * Retrieves an optional enum attribute with a fallback default.
     *
     * @param <E>          the enum type
     * @param attribute    the attribute name
     * @param enumClass    the enum class
     * @param defaultValue default enum value
     * @return the enum value or default
     */
    public <E extends Enum<E>> E optionalEnum(String attribute, Class<E> enumClass, E defaultValue) {
        return optionalEnum(attribute, enumClass).orElse(defaultValue);
    }

    /**
     * Retrieves an optional boolean attribute with a fallback default.
     *
     * @param attribute    the attribute name
     * @param defaultValue default boolean value
     * @return the boolean value or default
     */
    public Boolean optionalBoolean(String attribute, boolean defaultValue) {
        return optionalBoolean(attribute).orElse(defaultValue);
    }

    /**
     * Returns whether this view's default once-per-turn usage slot has already been consumed this turn.
     *
     * @return {@code true} if marked used this turn
     */
    public boolean isUsedThisTurn() {
        return isUsedThisTurn(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-turn usage {@code key} has already been consumed on this view this turn.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used this turn
     */
    public boolean isUsedThisTurn(String key) {
        String normalized = validateUsageKey(key);
        return containsUsageToken(optionalString(Attributes.USED_THIS_TURN).orElse(""), normalized);
    }

    /**
     * Marks this view's default once-per-turn usage slot as consumed for the current turn.
     */
    public void markUsedThisTurn() {
        markUsedThisTurn(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-turn usage {@code key} as consumed on this view for the current turn.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedThisTurn(String key) {
        String normalized = validateUsageKey(key);
        String existing = optionalString(Attributes.USED_THIS_TURN).orElse("");
        if (containsUsageToken(existing, normalized)) {
            return;
        }
        set(Attributes.USED_THIS_TURN, existing.isEmpty() ? normalized : existing + "," + normalized);
    }

    /**
     * Clears all once-per-turn usage markers on this view.
     */
    public void clearUsedThisTurn() {
        set(Attributes.USED_THIS_TURN, (String) null);
    }

    /**
     * Returns whether this view's default once-per-game-round usage slot was consumed in the current round.
     *
     * @return {@code true} if marked used in the current game round
     */
    public boolean isUsedInRound() {
        return isUsedInRound(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-game-round usage {@code key} was consumed in the current round.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used in the current game round
     */
    public boolean isUsedInRound(String key) {
        return isScopedUsageMarked(Attributes.USED_IN_ROUND, currentRoundStamp(), key);
    }

    /**
     * Marks this view's default once-per-game-round usage slot as consumed in the current round.
     */
    public void markUsedInRound() {
        markUsedInRound(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-game-round usage {@code key} as consumed in the current round.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedInRound(String key) {
        markScopedUsage(Attributes.USED_IN_ROUND, currentRoundStamp(), key);
    }

    /**
     * Returns whether this view's default once-per-action usage slot was consumed in the current action.
     *
     * @return {@code true} if marked used in the current action
     */
    public boolean isUsedInAction() {
        return isUsedInAction(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-action usage {@code key} was consumed in the current action.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used in the current action
     */
    public boolean isUsedInAction(String key) {
        return isScopedUsageMarked(Attributes.USED_IN_ACTION, currentActionStamp(), key);
    }

    /**
     * Marks this view's default once-per-action usage slot as consumed in the current action.
     */
    public void markUsedInAction() {
        markUsedInAction(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-action usage {@code key} as consumed in the current action.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedInAction(String key) {
        markScopedUsage(Attributes.USED_IN_ACTION, currentActionStamp(), key);
    }

    /**
     * Returns whether this view's default once-per-combat usage slot was consumed in the current combat.
     *
     * @return {@code true} if marked used in the current combat
     */
    public boolean isUsedInCombat() {
        return isUsedInCombat(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-combat usage {@code key} was consumed in the current combat.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used in the current combat
     */
    public boolean isUsedInCombat(String key) {
        return isScopedUsageMarked(Attributes.USED_IN_COMBAT, currentCombatStamp(), key);
    }

    /**
     * Marks this view's default once-per-combat usage slot as consumed in the current combat.
     */
    public void markUsedInCombat() {
        markUsedInCombat(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-combat usage {@code key} as consumed in the current combat.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedInCombat(String key) {
        markScopedUsage(Attributes.USED_IN_COMBAT, currentCombatStamp(), key);
    }

    /**
     * Returns whether this view's default once-per-combat-round usage slot was consumed in the current combat round.
     *
     * @return {@code true} if marked used in the current combat round
     */
    public boolean isUsedInCombatRound() {
        return isUsedInCombatRound(DEFAULT_USAGE_KEY);
    }

    /**
     * Returns whether the given once-per-combat-round usage {@code key} was consumed in the current combat round.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     * @return {@code true} if marked used in the current combat round
     */
    public boolean isUsedInCombatRound(String key) {
        return isScopedUsageMarked(Attributes.USED_IN_COMBAT_ROUND, currentCombatRoundStamp(), key);
    }

    /**
     * Marks this view's default once-per-combat-round usage slot as consumed in the current combat round.
     */
    public void markUsedInCombatRound() {
        markUsedInCombatRound(DEFAULT_USAGE_KEY);
    }

    /**
     * Marks the given once-per-combat-round usage {@code key} as consumed in the current combat round.
     *
     * @param key non-blank usage key (must not contain {@code ','} or {@code '|'})
     */
    public void markUsedInCombatRound(String key) {
        markScopedUsage(Attributes.USED_IN_COMBAT_ROUND, currentCombatRoundStamp(), key);
    }

    private String currentRoundStamp() {
        return String.valueOf(game.view().optionalInteger(Attributes.ROUND, 1));
    }

    private String currentActionStamp() {
        if (this instanceof ActionView av) {
            return av.id().toString();
        }
        return game.view().currentAction().map(a -> a.id().toString()).orElse(null);
    }

    private CombatView resolveActiveCombat() {
        if (this instanceof CombatView cv) {
            return cv;
        }
        return game.view().currentCombat().orElse(null);
    }

    private String currentCombatStamp() {
        CombatView combat = resolveActiveCombat();
        return combat == null ? null : combat.id().toString();
    }

    private String currentCombatRoundStamp() {
        CombatView combat = resolveActiveCombat();
        return combat == null ? null : combat.id() + ":" + combat.round();
    }

    private boolean isScopedUsageMarked(String attribute, String stamp, String key) {
        String normalized = validateUsageKey(key);
        if (stamp == null) {
            return false;
        }
        String raw = optionalString(attribute).orElse("");
        String prefix = stamp + "|";
        if (!raw.startsWith(prefix)) {
            return false;
        }
        return containsUsageToken(raw.substring(prefix.length()), normalized);
    }

    private void markScopedUsage(String attribute, String stamp, String key) {
        String normalized = validateUsageKey(key);
        if (stamp == null) {
            return;
        }
        String raw = optionalString(attribute).orElse("");
        String prefix = stamp + "|";
        if (!raw.startsWith(prefix)) {
            set(attribute, prefix + normalized);
            return;
        }
        String existingKeys = raw.substring(prefix.length());
        if (containsUsageToken(existingKeys, normalized)) {
            return;
        }
        set(attribute, existingKeys.isEmpty() ? prefix + normalized : raw + "," + normalized);
    }

    private static boolean containsUsageToken(String csv, String token) {
        if (csv == null || csv.isEmpty()) {
            return false;
        }
        for (String part : csv.split(",")) {
            if (token.equals(part)) {
                return true;
            }
        }
        return false;
    }

    private String validateUsageKey(String key) {
        boolean valid = key != null && !key.isBlank() && key.indexOf(',') < 0 && key.indexOf('|') < 0;
        TraceContext.of(this, "validateUsageKey").require(() -> valid, "Invalid usage key: " + key);
        return key;
    }

    /**
     * Asserts that the underlying entity matches the expected entity type for this
     * view subclass.
     *
     * @return {@code true} if type assertion succeeds; {@code false} otherwise
     */
    protected abstract boolean typeAssert();

    /**
     * Reconciles transient view references and attached views from current game
     * state.
     */
    public void reconcile() {
        TraceContext context = TraceContext.of(this, "reconcile").enter();
        attachedViews.clear();
        game.views()
                .filter(view -> Optional.of(entityId).equals(view.optionalId(Attributes.ATTACHED_TO)))
                .forEach(attachedViews::add);
        refreshGameActions();
        registerTriggers();
        context.leave();
    }
}
