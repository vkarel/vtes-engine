package net.vekn.vtes.triggers;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Phase;

import java.util.Objects;
import java.util.Optional;
import java.util.function.BiPredicate;

/**
 * Fluent builder for constructing immutable {@link TriggerDefinition} instances.
 */
public final class TriggerDefinitionBuilder {
    private String id;
    private String name;
    private TriggerType type;
    private Phase phase;
    private boolean matchSubject = true;
    private TriggerSubjectScope subjectScope = TriggerSubjectScope.CONTROLLER;
    private TriggerRegistrationScope registrationScope = TriggerRegistrationScope.UNCONTESTED_IN_PLAY;
    private boolean optional;
    private String effectLevel;
    private TriggerPriority priority = TriggerPriority.AFTER_STANDARD;
    private BiPredicate<Game, Trigger> condition = (game, trigger) -> true;
    private TriggerFunction effect;

    private TriggerDefinitionBuilder() {
    }

    /**
     * Creates an empty trigger definition builder.
     *
     * @return a new builder
     */
    public static TriggerDefinitionBuilder create() {
        return new TriggerDefinitionBuilder();
    }

    /**
     * Creates a trigger definition builder pre-populated with an identifier.
     *
     * @param id trigger definition identifier, must not be null
     * @return a new builder
     */
    public static TriggerDefinitionBuilder create(String id) {
        return new TriggerDefinitionBuilder().id(id);
    }

    /**
     * Returns the currently configured identifier, or {@code null} if unset.
     *
     * @return nullable definition ID
     */
    public String id() {
        return id;
    }

    /**
     * Sets the unique definition identifier.
     *
     * @param id definition identifier, must not be null or blank
     * @return this builder
     */
    public TriggerDefinitionBuilder id(String id) {
        this.id = Objects.requireNonNull(id, "TriggerDefinition ID is null");
        return this;
    }

    /**
     * Returns the currently configured display name, or {@code null} if unset.
     *
     * @return nullable display name
     */
    public String name() {
        return name;
    }

    /**
     * Sets the human-readable trigger name.
     *
     * @param name display name, may be null to fall back to {@code id}
     * @return this builder
     */
    public TriggerDefinitionBuilder name(String name) {
        this.name = name;
        return this;
    }

    /**
     * Sets the trigger firing type.
     *
     * @param type trigger type, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder type(TriggerType type) {
        this.type = Objects.requireNonNull(type, "TriggerType is null");
        return this;
    }

    /**
     * Sets the optional turn phase filter.
     *
     * @param phase turn phase filter, may be null
     * @return this builder
     */
    public TriggerDefinitionBuilder phase(Phase phase) {
        this.phase = phase;
        return this;
    }

    /**
     * Configures this trigger to fire at the beginning of {@code phase}.
     *
     * @param phase turn phase, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder onPhaseBegin(Phase phase) {
        this.type = TriggerType.PHASE_BEGIN;
        this.phase = Objects.requireNonNull(phase, "Phase is null");
        return this;
    }

    /**
     * Configures this trigger to fire at the end of {@code phase}.
     *
     * @param phase turn phase, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder onPhaseEnd(Phase phase) {
        this.type = TriggerType.PHASE_END;
        this.phase = Objects.requireNonNull(phase, "Phase is null");
        return this;
    }

    /**
     * Configures this trigger to fire at the end of a Methuselah's turn.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onTurnEnd() {
        this.type = TriggerType.TURN_END;
        this.phase = null;
        return this;
    }

    /**
     * Configures this trigger to fire when a ready minion leaves the ready region.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onMinionLeaveReady() {
        this.type = TriggerType.MINION_LEAVE_READY;
        this.phase = null;
        return this;
    }

    /**
     * Configures this trigger to fire when a minion enters torpor from another region.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onMinionEnterTorpor() {
        this.type = TriggerType.MINION_ENTER_TORPOR;
        this.phase = null;
        return this;
    }

    /**
     * Configures this trigger to fire when a card, permanent, or minion is burned to the ash heap.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCardBurned() {
        this.type = TriggerType.CARD_BURNED;
        this.phase = null;
        return this;
    }

    /**
     * Configures this trigger to fire whenever a drawn or replacement card enters a Methuselah's hand.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCardPutInHand() {
        this.type = TriggerType.CARD_PUT_IN_HAND;
        this.phase = null;
        return this;
    }

    /**
     * Configures this trigger to fire when a card enters play.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCardEnterPlay() {
        this.type = TriggerType.CARD_ENTER_PLAY;
        this.phase = null;
        return this;
    }

    /**
     * Configures this trigger to fire whenever a card-backed game action finishes evaluating
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCardPlayed() {
        this.type = TriggerType.CARD_PLAYED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire whenever a card is discarded via {@code DISCARD_CARD}
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCardDiscarded() {
        this.type = TriggerType.CARD_DISCARDED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire when a card leaves play.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCardLeavePlay() {
        this.type = TriggerType.CARD_LEAVE_PLAY;
        this.phase = null;
        return this;
    }

    /**
     * Configures this trigger to fire during {@link TriggerType#STATE_CHECK} checks
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onStateCheck() {
        this.type = TriggerType.STATE_CHECK;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire when a Blood Hunt referendum is about to start
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     * Triggers may call {@link net.vekn.vtes.views.ReferendumView#cancelBloodHuntStart()} to block
     * the Blood Hunt from starting, or add initial votes / player bonus votes on the referendum.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onBloodHuntStart() {
        this.type = TriggerType.BLOOD_HUNT_START;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire when a vampire finishes committing diablerie (defaulting to
     * {@link TriggerSubjectScope#SELF} with {@code matchSubject(true)}, matching when the source
     * card itself is the diablerist). Call {@link #matchSubject(boolean) matchSubject(false)} to
     * observe diablerie committed by any vampire.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onDiablerieCompleted() {
        this.type = TriggerType.DIABLERIE_COMPLETED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = true;
        return this;
    }

    /**
     * Configures this trigger to fire after a combat closes (defaulting to
     * {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)} so both combatants and
     * sideline observers can react).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCombatEnd() {
        this.type = TriggerType.COMBAT_END;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire whenever unprevented combat damage is recorded against a
     * combatant (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)} so
     * either the damaged minion or the inflicting minion can react).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCombatDamageInflicted() {
        this.type = TriggerType.COMBAT_DAMAGE_INFLICTED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire when any Methuselah burns The Edge for a vote in a referendum
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onEdgeBurnedForVote() {
        this.type = TriggerType.EDGE_BURNED_FOR_VOTE;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire immediately before a referendum's pass/fail effects execute
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onReferendumPreResolve() {
        this.type = TriggerType.REFERENDUM_PRE_RESOLVE;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire after a referendum resolves ({@code PASSED}, {@code FAILED},
     * or {@code CANCELLED}; defaulting to {@link TriggerSubjectScope#SELF} with
     * {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onReferendumResolved() {
        this.type = TriggerType.REFERENDUM_RESOLVED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire after a minion action is declared (defaulting to
     * {@link TriggerSubjectScope#SELF} with {@code matchSubject(true)}, matching when the source
     * card itself is the acting minion).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onActionDeclared() {
        this.type = TriggerType.ACTION_DECLARED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = true;
        return this;
    }

    /**
     * Configures this trigger to fire when a minion action resolves (defaulting to
     * {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onActionResolved() {
        this.type = TriggerType.ACTION_RESOLVED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire immediately when a minion declares a block attempt
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onBlockAttempted() {
        this.type = TriggerType.BLOCK_ATTEMPTED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire when a block attempt fails before action resolution
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onBlockFailed() {
        this.type = TriggerType.BLOCK_FAILED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire when a block succeeds, immediately before combat or block
     * resolution (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onBlockSucceeded() {
        this.type = TriggerType.BLOCK_SUCCEEDED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire after a minion gains blood from a hunt (defaulting to
     * {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)} so either the hunting
     * minion or sideline observers can react).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onHuntBloodGained() {
        this.type = TriggerType.HUNT_BLOOD_GAINED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire immediately before a game action enters the cancel window
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(true)}, matching
     * when the source card itself is the game action's subject).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onGameActionAsPlayed() {
        this.type = TriggerType.GAME_ACTION_AS_PLAYED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = true;
        return this;
    }

    /**
     * Configures this trigger to fire synchronously when a combat begins (defaulting to
     * {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onCombatStart() {
        this.type = TriggerType.COMBAT_START;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire synchronously when a hunt action finishes resolving
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onHuntResolved() {
        this.type = TriggerType.HUNT_RESOLVED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Configures this trigger to fire synchronously after a bleed action deducts positive pool
     * (defaulting to {@link TriggerSubjectScope#SELF} with {@code matchSubject(false)}).
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onBleedResolved() {
        this.type = TriggerType.BLEED_RESOLVED;
        this.phase = null;
        this.subjectScope = TriggerSubjectScope.SELF;
        this.matchSubject = false;
        return this;
    }

    /**
     * Sets the registration scope controlling when this trigger is registered on its source view.
     *
     * @param registrationScope registration scope, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder registrationScope(TriggerRegistrationScope registrationScope) {
        this.registrationScope = Objects.requireNonNull(registrationScope, "TriggerRegistrationScope is null");
        return this;
    }

    /**
     * Registers this trigger while the source card is in play even when contested.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder includeContested() {
        return registrationScope(TriggerRegistrationScope.IN_PLAY_INCLUDING_CONTESTED);
    }

    /**
     * Registers this trigger while the source card is in play (including contested) or uncontrolled.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder includeUncontrolled() {
        return registrationScope(TriggerRegistrationScope.IN_PLAY_OR_UNCONTROLLED);
    }

    /**
     * Configures whether {@code context.subjectId()} must equal {@code trigger.subjectId()}.
     *
     * @param matchSubject {@code true} to require matching subject; {@code false} for table-wide
     * @return this builder
     */
    public TriggerDefinitionBuilder matchSubject(boolean matchSubject) {
        this.matchSubject = matchSubject;
        return this;
    }

    /**
     * Sets how an in-play source card resolves {@code trigger.subjectId()}.
     *
     * @param subjectScope subject resolution scope, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder subjectScope(TriggerSubjectScope subjectScope) {
        this.subjectScope = Objects.requireNonNull(subjectScope, "TriggerSubjectScope is null");
        return this;
    }

    /**
     * Sets whether the trigger effect is optional.
     *
     * @param optional {@code true} if optional
     * @return this builder
     */
    public TriggerDefinitionBuilder optional(boolean optional) {
        this.optional = optional;
        return this;
    }

    /**
     * Restricts registration to cards played at the specified {@code Attributes.EFFECT_LEVEL}.
     *
     * @param effectLevel required effect level (e.g. {@code "inferior"} or {@code "superior"}), may be null
     * @return this builder
     */
    public TriggerDefinitionBuilder effectLevel(String effectLevel) {
        this.effectLevel = effectLevel;
        return this;
    }

    /**
     * Sets the execution priority stage relative to built-in engine triggers.
     *
     * @param priority trigger priority stage, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder priority(TriggerPriority priority) {
        this.priority = Objects.requireNonNull(priority, "TriggerPriority is null");
        return this;
    }

    /**
     * Sets the live condition predicate evaluated during matching and execution.
     *
     * @param condition condition predicate, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder condition(BiPredicate<Game, Trigger> condition) {
        this.condition = Objects.requireNonNull(condition, "Trigger condition is null");
        return this;
    }

    /**
     * Conjoins an additional live condition predicate onto the currently configured condition.
     *
     * @param extraCondition additional predicate, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder andCondition(BiPredicate<Game, Trigger> extraCondition) {
        Objects.requireNonNull(extraCondition, "Trigger condition is null");
        this.condition = this.condition.and(extraCondition);
        return this;
    }

    /**
     * Requires the trigger's source view to be present and active in play
     * ({@link net.vekn.vtes.views.View#isActiveInPlay()}) for the trigger to match and execute.
     *
     * @return this builder
     */
    public TriggerDefinitionBuilder onlyWhenSourceActive() {
        return andCondition((game, trigger) -> trigger.source(game)
                .filter(net.vekn.vtes.views.View::isActiveInPlay)
                .isPresent());
    }

    /**
     * Creates a phase-end cleanup trigger builder that clears all specified attributes on the
     * trigger's source entity when {@code phase} ends.
     *
     * @param id         unique trigger definition ID, must not be null
     * @param phase      turn phase at whose end attributes are cleared, must not be null
     * @param scope      subject scope (e.g., {@link TriggerSubjectScope#CONTROLLER} or {@link TriggerSubjectScope#ANY_PLAYER})
     * @param attributes attribute keys to clear (set to {@code null}), must not be empty
     * @return configured builder ready for further customization or {@link #build()}
     */
    public static TriggerDefinitionBuilder clearAttributesAtPhaseEnd(
            String id, Phase phase, TriggerSubjectScope scope, String... attributes) {
        Objects.requireNonNull(attributes, "attributes is null");
        if (attributes.length == 0) {
            throw new IllegalArgumentException("attributes must not be empty");
        }
        String[] keys = attributes.clone();
        return create(id)
                .onPhaseEnd(phase)
                .subjectScope(Objects.requireNonNull(scope, "scope is null"))
                .effect((game, trigger, ctx) -> trigger.source(game).ifPresent(src -> {
                    for (String key : keys) {
                        src.set(key, (String) null);
                    }
                }));
    }

    /**
     * Sets the execution function invoked when the trigger fires and its condition holds.
     *
     * @param effect trigger execution function, must not be null
     * @return this builder
     */
    public TriggerDefinitionBuilder effect(TriggerFunction effect) {
        this.effect = Objects.requireNonNull(effect, "Trigger effect is null");
        return this;
    }

    /**
     * Builds and returns an immutable {@link TriggerDefinition}.
     *
     * @return built trigger definition
     * @throws NullPointerException     if required properties ({@code id}, {@code type}, {@code effect}) are missing
     * @throws IllegalArgumentException if {@code id} is blank
     */
    public TriggerDefinition build() {
        Objects.requireNonNull(id, "TriggerDefinition ID is null");
        if (id.isBlank()) {
            throw new IllegalArgumentException("TriggerDefinition ID must not be blank");
        }
        Objects.requireNonNull(type, "TriggerType is null");
        Objects.requireNonNull(effect, "Trigger effect is null");
        Objects.requireNonNull(subjectScope, "TriggerSubjectScope is null");
        Objects.requireNonNull(registrationScope, "TriggerRegistrationScope is null");
        Objects.requireNonNull(priority, "TriggerPriority is null");
        Objects.requireNonNull(condition, "Trigger condition is null");

        final String resolvedId = id;
        final String resolvedName = name != null && !name.isBlank() ? name : resolvedId;
        final TriggerType resolvedType = type;
        final Optional<Phase> resolvedPhase = Optional.ofNullable(phase);
        final boolean resolvedMatchSubject = matchSubject;
        final TriggerSubjectScope resolvedSubjectScope = subjectScope;
        final TriggerRegistrationScope resolvedRegistrationScope = registrationScope;
        final boolean resolvedOptional = optional;
        final Optional<String> resolvedEffectLevel = Optional.ofNullable(effectLevel)
                .filter(level -> !level.isBlank());
        final TriggerPriority resolvedPriority = priority;
        final BiPredicate<Game, Trigger> resolvedCondition = condition;
        final TriggerFunction resolvedEffect = effect;

        return new TriggerDefinition() {
            @Override
            public String id() {
                return resolvedId;
            }

            @Override
            public String name() {
                return resolvedName;
            }

            @Override
            public TriggerType type() {
                return resolvedType;
            }

            @Override
            public Optional<Phase> phase() {
                return resolvedPhase;
            }

            @Override
            public boolean matchSubject() {
                return resolvedMatchSubject;
            }

            @Override
            public TriggerSubjectScope subjectScope() {
                return resolvedSubjectScope;
            }

            @Override
            public TriggerRegistrationScope registrationScope() {
                return resolvedRegistrationScope;
            }

            @Override
            public boolean optional() {
                return resolvedOptional;
            }

            @Override
            public Optional<String> effectLevel() {
                return resolvedEffectLevel;
            }

            @Override
            public TriggerPriority priority() {
                return resolvedPriority;
            }

            @Override
            public BiPredicate<Game, Trigger> condition() {
                return resolvedCondition;
            }

            @Override
            public TriggerFunction effect() {
                return resolvedEffect;
            }
        };
    }
}
