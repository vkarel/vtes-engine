package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.ConditionalActionAttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;

import java.util.*;

/**
 * Static definition describing the attached-effect lifecycle behavior of an action modifier
 * or reaction ({@link ActionEffectView}) attached to an active {@link ActionView}.
 * <p>
 * Completely decoupled from {@link GameActionDefinition}, which governs only play/invocation and
 * argument gathering prior to commitment.
 */
public interface ActionEffectDefinition {

    /**
     * Returns the unique identifier of this action effect definition.
     *
     * @return the action effect definition identifier
     */
    String id();

    /**
     * Returns the classification of this effect ({@link GameActionType#MODIFIER} or
     * {@link GameActionType#REACTION}).
     *
     * @return the effect kind
     */
    GameActionType effectKind();

    /**
     * Returns the action-level {@link AttributeEffect} instances contributed while attached
     * to an active {@link ActionView}.
     *
     * @return unmodifiable list of attribute effects
     */
    default List<AttributeEffect> attributeEffects() {
        return List.of();
    }

    /**
     * Returns block-restriction predicates contributed while attached to an active {@link ActionView}.
     *
     * @return unmodifiable list of block-restriction predicates
     */
    default List<BlockRestrictionPredicate> blockRestrictions() {
        return List.of();
    }

    /**
     * Returns deferred outcome-scoped resolution effects executed when the host {@link ActionView}
     * resolves.
     *
     * @return unmodifiable list of resolution effects
     */
    default List<ActionResolutionEffect> resolutionEffects() {
        return List.of();
    }

    /**
     * Returns callbacks executed immediately when an active referendum's votes are tallied,
     * before {@code resolvePassed} / {@code resolveFailed} run (e.g., {@code Bribes},
     * {@code Cheval de Bataille}).
     *
     * @return unmodifiable list of referendum-tally effect consumers
     */
    default List<ReferendumEffectConsumer> referendumTallyEffects() {
        return List.of();
    }

    /**
     * Returns callbacks executed immediately before action resolution begins (e.g., {@code Forced Awakening}
     * {@code [LSJ 19990421]} burning 1 blood before resolution if the vampire did not block).
     *
     * @return unmodifiable list of pre-resolution effect consumers
     */
    default List<ActionEffectConsumer> preResolutionEffects() {
        return List.of();
    }

    /**
     * Returns {@code true} if combat carryover specifications on this effect should only promote
     * when this effect's subject minion is the blocking combatant ({@code defendingMinionId}),
     * even if the carryover's target is {@link CombatCarryoverSpec.Target#ACTING_MINION}.
     *
     * @return {@code true} if carryovers require the effect subject to be the blocker
     */
    default boolean carryoversRequireSubjectBlock() {
        return false;
    }

    /**
     * Returns callbacks executed immediately when the host action is blocked, before
     * {@code ACTION_BLOCKED} modifiers and combat begin (e.g., {@code Burning Touch [val]},
     * {@code Gift of Bellona [VAL]}).
     *
     * @return unmodifiable list of pre-combat blocked effect consumers
     */
    default List<ActionEffectConsumer> preCombatBlockedEffects() {
        return List.of();
    }

    /**
     * Returns callbacks executed immediately when an active referendum resolves while this
     * effect is attached to its parent {@link ActionView}.
     *
     * @return unmodifiable list of referendum-resolved effect consumers
     */
    default List<ReferendumEffectConsumer> referendumResolvedEffects() {
        return List.of();
    }

    /**
     * Returns combat carryover specifications promoted when the host action initiates combat.
     *
     * @return unmodifiable list of combat carryover specifications
     */
    default List<CombatCarryoverSpec> combatCarryovers() {
        return List.of();
    }

    /**
     * Computes combat carryover specifications dynamically for a specific attached
     * {@link ActionEffectView} instance (for example, multi-discipline Anarch cards whose combat
     * carryovers depend on {@link ActionEffectView#effectDisciplines()}). Defaults to
     * {@link #combatCarryovers()}.
     *
     * @param game   the current game instance
     * @param effect the attached action effect view
     * @return unmodifiable list of combat carryover specifications
     */
    default List<CombatCarryoverSpec> combatCarryovers(Game game, ActionEffectView effect) {
        return combatCarryovers();
    }

    /**
     * Returns {@code true} if attaching this reaction requires declaring its subject minion as the
     * blocking minion on the active action.
     *
     * @return {@code true} if block declaration is required on attach
     */
    default boolean requiresBlockDeclaration() {
        return false;
    }

    /**
     * Returns {@code true} if this attached effect prevents the blocking minion from locking as
     * normal when the block succeeds (for example, {@code Guardian Vigil [for]}).
     *
     * @param game       the current game instance
     * @param action     the host blocked action view
     * @param effectView the attached effect view
     * @return {@code true} if the blocking minion should not lock upon blocking
     */
    default boolean skipsBlockerLock(Game game, ActionView action, ActionEffectView effectView) {
        return false;
    }

    /**
     * Returns {@code true} if this modifier is an "as the action is announced" modifier (such as
     * Seduction) that keeps the action in {@link net.vekn.vtes.enums.ActionState#AS_THE_ACTION_IS_ANNOUNCED}
     * rather than advancing it to {@link net.vekn.vtes.enums.ActionState#MODIFY_ACTION}.
     *
     * @return {@code true} for announcement-window modifiers
     */
    default boolean isAsActionIsAnnounced() {
        return false;
    }

    /**
     * Returns {@code true} if this announcement modifier is also explicitly usable when a minion
     * is attempting to block (e.g., {@code Day Operation [FOR]}).
     *
     * @return {@code true} when also playable during {@link net.vekn.vtes.enums.ActionState#BLOCK_ATTEMPT}
     */
    default boolean isAsActionIsAnnouncedOrBlockAttempt() {
        return false;
    }

    /**
     * Returns {@code true} if this modifier is a {@code (limited)} bleed-increasing card
     * (at most one such modifier may be played during a single action).
     *
     * @return {@code true} if subject to the limited bleed restriction
     */
    default boolean isLimitedBleed() {
        return false;
    }

    /**
     * Returns {@code true} if this reaction wakes its subject minion so it may play reactions
     * and attempt to block as though unlocked until the end of the action while remaining
     * physically locked.
     *
     * @return {@code true} if attaching this effect wakes the subject minion for the action
     */
    default boolean wakesSubject() {
        return false;
    }

    /**
     * Returns the lowercase discipline keys to which reaction-card plays are restricted when
     * woken by this effect (e.g., {@code ["aus"]} for {@code Helena}). An empty set means the
     * wake is unrestricted for all reaction cards.
     *
     * @return unmodifiable set of permitted reaction discipline keys, or empty if unrestricted
     */
    default Set<String> wakeReactionDisciplines() {
        return Set.of();
    }

    /**
     * Returns {@code true} if this reaction ignores the normal prey, predator, or target
     * restrictions for blocking actions.
     *
     * @return {@code true} if this effect permits cross-table blocking outside normal targets
     */
    default boolean ignoresBlockingRestrictions() {
        return false;
    }

    /**
     * Returns {@code true} if this modifier is played by a non-acting minion controlled by the
     * acting player (such as superior Cloak the Gathering).
     *
     * @return {@code true} if usable by a non-acting minion of the acting player
     */
    default boolean isUsableByNonActingMinion() {
        return false;
    }

    /**
     * Returns {@code true} if this reaction is played in {@link net.vekn.vtes.enums.ActionState#POST_BLOCK}
     * immediately after a blocked action's combat concludes (such as inferior Cats' Guidance).
     *
     * @return {@code true} if usable only in the post-block reaction window
     */
    default boolean isUsableAfterBlocking() {
        return false;
    }

    /**
     * Returns {@code true} if this reaction or modifier may only be played after the acting
     * player has declared the action blocked ({@link net.vekn.vtes.enums.ActionState#ACTION_BLOCKED}),
     * such as {@code Obedience}.
     *
     * @return {@code true} if usable only in {@code ACTION_BLOCKED}
     */
    default boolean isUsableOnlyWhenBlocked() {
        return false;
    }

    /**
     * Returns {@code true} if this effect may also be played during a standalone referendum
     * (such as a Blood Hunt referendum with no parent {@link ActionView}).
     *
     * @return {@code true} if usable during standalone referendums
     */
    default boolean isUsableInStandaloneReferendum() {
        return false;
    }

    /**
     * Returns {@code true} if this effect changes the target of an active bleed action (e.g.,
     * {@code Deflection}, {@code Redirection}, {@code Telepathic Misdirection},
     * {@code My Enemy's Enemy}, {@code Murmur of the False Will}), used by
     * {@code Contingency Planning} ({@code 100419}).
     *
     * @return {@code true} if this effect redirects a bleed
     */
    default boolean changesBleedTarget() {
        return false;
    }

    /**
     * Returns {@code true} if this effect reduces the bleed amount of the host action
     * (e.g., negative {@link Attributes#BLEED_AMOUNT} delta reactions), used to enforce
     * {@code Spying Mission} bleed-reduction prohibitions per {@code [TOM 19960303]}.
     *
     * @return {@code true} if this effect reduces bleed
     */
    default boolean reducesBleed() {
        return false;
    }

    /**
     * Returns {@code true} if this effect modifies {@link Attributes#STEALTH} or
     * {@link Attributes#INTERCEPT}.
     *
     * @return {@code true} if any attribute effect targets stealth or intercept
     */
    default boolean modifiesStealthOrIntercept() {
        return attributeEffects().stream()
                .anyMatch(e -> Attributes.STEALTH.equals(e.attribute())
                        || Attributes.INTERCEPT.equals(e.attribute()));
    }

    /**
     * Returns {@code true} if this effect grants a positive {@link Attributes#STEALTH} bonus.
     * Unless {@link #isUsableEvenIfNotNeeded()} is {@code true}, modifiers granting positive
     * stealth are only usable during a block attempt when blocking intercept is at least stealth.
     *
     * @return {@code true} if this effect grants positive stealth
     */
    default boolean grantsPositiveStealth() {
        return false;
    }

    /**
     * Returns {@code true} if this effect grants a positive {@link Attributes#INTERCEPT} bonus.
     * Unless {@link #isUsableEvenIfNotNeeded()} is {@code true}, reactions granting positive
     * intercept are only usable during a block attempt when action stealth exceeds intercept.
     *
     * @return {@code true} if this effect grants positive intercept
     */
    default boolean grantsPositiveIntercept() {
        return false;
    }

    /**
     * Returns {@code true} if the card text explicitly permits playing this effect to gain
     * stealth or intercept even when stealth/intercept is not yet needed (e.g.
     * {@code Guardian Vigil [aus]}, {@code Creepshow Casino}, {@code Paths in Two Worlds}).
     *
     * @return {@code true} if stealth/intercept need gating is explicitly bypassed
     */
    default boolean isUsableEvenIfNotNeeded() {
        return false;
    }

    /**
     * Returns {@code true} if this modifier is played in {@link net.vekn.vtes.enums.ActionState#POST_ACTION}
     * immediately after a successful action resolves (such as {@code Shadow Cast [OBL]} or
     * {@code Shadow Cloak [OBL]}).
     *
     * @return {@code true} if usable only in the post-action window
     */
    default boolean isUsablePostAction() {
        return false;
    }

    /**
     * Executes immediate side effects when an {@link ActionEffectView} backed by this definition
     * attaches to an active {@link ActionView}.
     *
     * @param game       the current game instance
     * @param action     the host ongoing action view
     * @param effectView the newly attached effect view
     */
    default void onAttach(Game game, ActionView action, ActionEffectView effectView) {
    }

    /**
     * Returns any {@link CostModifier} instances contributed while this effect is attached
     * to an active {@link ActionView}.
     *
     * @return unmodifiable list of cost modifiers
     */
    default List<CostModifier> costModifiers() {
        return List.of();
    }

    /**
     * Creates a new empty {@link Builder} defaulting to {@link GameActionType#MODIFIER}.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new {@link Builder} pre-initialized with an effect definition identifier.
     *
     * @param id the action effect definition identifier, must not be null
     * @return a new builder
     * @throws NullPointerException if {@code id} is null
     */
    static Builder builder(String id) {
        return new Builder().id(id);
    }

    /**
     * Creates a new {@link Builder} pre-configured as {@link GameActionType#MODIFIER}.
     *
     * @return a new modifier effect builder
     */
    static Builder modifier() {
        return new Builder().modifier();
    }

    /**
     * Creates a new {@link Builder} pre-initialized with {@code id} and
     * {@link GameActionType#MODIFIER}.
     *
     * @param id the action effect definition identifier, must not be null
     * @return a new modifier effect builder
     * @throws NullPointerException if {@code id} is null
     */
    static Builder modifier(String id) {
        return new Builder().id(id).modifier();
    }

    /**
     * Creates a new {@link Builder} pre-configured as {@link GameActionType#REACTION}.
     *
     * @return a new reaction effect builder
     */
    static Builder reaction() {
        return new Builder().reaction();
    }

    /**
     * Creates a new {@link Builder} pre-initialized with {@code id} and
     * {@link GameActionType#REACTION}.
     *
     * @param id the action effect definition identifier, must not be null
     * @return a new reaction effect builder
     * @throws NullPointerException if {@code id} is null
     */
    static Builder reaction(String id) {
        return new Builder().id(id).reaction();
    }

    /**
     * Fluent builder for constructing immutable {@link ActionEffectDefinition} instances.
     */
    final class Builder {
        private String id;
        private GameActionType effectKind = GameActionType.MODIFIER;
        private final List<AttributeEffect> attributeEffects = new ArrayList<>();
        private final List<BlockRestrictionPredicate> blockRestrictions = new ArrayList<>();
        private final List<ActionResolutionEffect> resolutionEffects = new ArrayList<>();
        private final List<ActionEffectConsumer> preResolutionEffects = new ArrayList<>();
        private final List<ActionEffectConsumer> preCombatBlockedEffects = new ArrayList<>();
        private boolean carryoversRequireSubjectBlock;
        private final List<ReferendumEffectConsumer> referendumTallyEffects = new ArrayList<>();
        private final List<ReferendumEffectConsumer> referendumResolvedEffects = new ArrayList<>();
        private final List<CombatCarryoverSpec> combatCarryovers = new ArrayList<>();
        private java.util.function.BiFunction<Game, ActionEffectView, List<CombatCarryoverSpec>> dynamicCombatCarryoversFn;
        private final List<CostModifier> costModifiers = new ArrayList<>();
        private boolean requiresBlockDeclaration;
        private boolean limitedBleed;
        private boolean wakesSubject;
        private final Set<String> wakeReactionDisciplines = new LinkedHashSet<>();
        private boolean ignoresBlockingRestrictions;
        private boolean asActionIsAnnounced;
        private boolean asActionIsAnnouncedOrBlockAttempt;
        private boolean usableByNonActingMinion;
        private boolean usableAfterBlocking;
        private boolean usablePostAction;
        private boolean onlyWhenBlocked;
        private boolean usableInStandaloneReferendum;
        private boolean usableEvenIfNotNeeded;
        private boolean grantsPositiveStealth;
        private boolean grantsPositiveIntercept;
        private ActionEffectConsumer onAttachEffect;
        private ActionContextCondition skipsBlockerLockPredicate;
        private boolean changesBleedTarget;
        private boolean reducesBleed;

        private Builder() {
        }

        /**
         * Returns the configured effect definition identifier, or {@code null} if not yet set.
         *
         * @return the effect definition ID or {@code null}
         */
        public String id() {
            return id;
        }

        /**
         * Returns the configured effect kind ({@link GameActionType#MODIFIER} or
         * {@link GameActionType#REACTION}).
         *
         * @return the configured effect kind
         */
        public GameActionType effectKind() {
            return effectKind;
        }

        /**
         * Sets the identifier of this action effect definition.
         *
         * @param id the action effect definition ID, must not be null
         * @return this builder
         * @throws NullPointerException if {@code id} is null
         */
        public Builder id(String id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        /**
         * Sets the effect classification to {@link GameActionType#MODIFIER} or
         * {@link GameActionType#REACTION}.
         *
         * @param effectKind the effect kind, must be MODIFIER or REACTION
         * @return this builder
         * @throws NullPointerException     if {@code effectKind} is null
         * @throws IllegalArgumentException if {@code effectKind} is neither MODIFIER nor REACTION
         */
        public Builder effectKind(GameActionType effectKind) {
            Objects.requireNonNull(effectKind, "EffectKind is null");
            if (effectKind != GameActionType.MODIFIER && effectKind != GameActionType.REACTION) {
                throw new IllegalArgumentException("EffectKind must be MODIFIER or REACTION, got: " + effectKind);
            }
            this.effectKind = effectKind;
            return this;
        }

        /**
         * Configures the effect kind as {@link GameActionType#MODIFIER}.
         *
         * @return this builder
         */
        public Builder modifier() {
            return effectKind(GameActionType.MODIFIER);
        }

        /**
         * Configures the effect kind as {@link GameActionType#REACTION}.
         *
         * @return this builder
         */
        public Builder reaction() {
            return effectKind(GameActionType.REACTION);
        }

        /**
         * Appends an action-level {@link AttributeEffect} contributed while attached to an active
         * {@link ActionView}. Effects targeting {@link Attributes#INTERCEPT} are automatically
         * scoped at build time via {@link ActionContextCondition#hasBlockingMinion()} (for
         * modifiers) or {@link ActionContextCondition#matchesCurrentBlockAttempt()} (for reactions).
         *
         * @param effect the attribute effect to add, must not be null
         * @return this builder
         * @throws NullPointerException if {@code effect} is null
         */
        public Builder attributeEffect(AttributeEffect effect) {
            Objects.requireNonNull(effect, "AttributeEffect is null");
            this.attributeEffects.add(effect);
            if (effect instanceof NumericAttributeEffect nae && nae.modifier().applyAsInt(0) > 0) {
                if (Attributes.STEALTH.equals(nae.attribute())) {
                    this.grantsPositiveStealth = true;
                } else if (Attributes.INTERCEPT.equals(nae.attribute())) {
                    this.grantsPositiveIntercept = true;
                }
            }
            return this;
        }

        /**
         * Appends multiple action-level {@link AttributeEffect} instances contributed while attached
         * to an active {@link ActionView}.
         *
         * @param effects list of attribute effects to add, must not be null
         * @return this builder
         * @throws NullPointerException if {@code effects} or any element is null
         */
        public Builder attributeEffects(List<AttributeEffect> effects) {
            Objects.requireNonNull(effects, "Effects list is null");
            for (AttributeEffect effect : effects) {
                attributeEffect(effect);
            }
            return this;
        }

        /**
         * Appends an unconditional integer delta attribute effect applied to the host
         * {@link ActionView}. Deltas targeting {@link Attributes#INTERCEPT} are automatically
         * scoped to an active blocker (for modifiers) or current block attempt and blocker
         * (for reactions).
         *
         * @param attribute   the target action attribute name, must not be null
         * @param delta       the integer delta to add
         * @param description explanatory description
         * @return this builder
         */
        public Builder delta(String attribute, int delta, String description) {
            if (delta > 0) {
                if (Attributes.STEALTH.equals(attribute)) {
                    this.grantsPositiveStealth = true;
                } else if (Attributes.INTERCEPT.equals(attribute)) {
                    this.grantsPositiveIntercept = true;
                }
            } else if (delta < 0 && Attributes.BLEED_AMOUNT.equals(attribute)) {
                this.reducesBleed = true;
            }
            return attributeEffect(NumericAttributeEffect.delta(attribute, delta, description));
        }

        /**
         * Appends a context-conditional integer delta attribute effect applied dynamically to the
         * host {@link ActionView}. Deltas targeting {@link Attributes#INTERCEPT} additionally
         * enforce active-blocker / current-block-attempt scoping.
         *
         * @param attribute   the target action attribute name, must not be null
         * @param delta       the integer delta to add
         * @param description explanatory description
         * @param condition   live action-context condition predicate
         * @return this builder
         */
        public Builder conditionalDelta(
                String attribute,
                int delta,
                String description,
                ActionContextCondition condition) {
            if (delta > 0) {
                if (Attributes.STEALTH.equals(attribute)) {
                    this.grantsPositiveStealth = true;
                } else if (Attributes.INTERCEPT.equals(attribute)) {
                    this.grantsPositiveIntercept = true;
                }
            } else if (delta < 0 && Attributes.BLEED_AMOUNT.equals(attribute)) {
                this.reducesBleed = true;
            }
            return attributeEffect(
                    ConditionalActionAttributeEffect.delta(attribute, delta, description, condition));
        }

        /**
         * Explicitly marks this action effect as reducing bleed amount (automatically set by
         * negative {@link Attributes#BLEED_AMOUNT} deltas).
         *
         * @return this builder
         */
        public Builder reducesBleed() {
            this.reducesBleed = true;
            return this;
        }

        /**
         * Appends a {@link BlockRestrictionPredicate} preventing matching minions from blocking
         * the host action (or forcing them to cease blocking if already declared).
         *
         * @param predicate the block restriction predicate, must not be null
         * @return this builder
         * @throws NullPointerException if {@code predicate} is null
         */
        public Builder forbidsBlock(BlockRestrictionPredicate predicate) {
            this.blockRestrictions.add(Objects.requireNonNull(predicate, "BlockRestrictionPredicate is null"));
            return this;
        }

        /**
         * Appends a deferred {@link ActionResolutionEffect} executed during action resolution.
         *
         * @param resolutionEffect the resolution effect to add, must not be null
         * @return this builder
         * @throws NullPointerException if {@code resolutionEffect} is null
         */
        public Builder resolutionEffect(ActionResolutionEffect resolutionEffect) {
            this.resolutionEffects.add(Objects.requireNonNull(resolutionEffect, "ActionResolutionEffect is null"));
            return this;
        }

        /**
         * Appends a deferred effect executed only when the action succeeds
         * ({@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}).
         *
         * @param effect the effect consumer, must not be null
         * @return this builder
         */
        public Builder onSuccess(ActionEffectConsumer effect) {
            return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ON_SUCCESS, effect));
        }

        /**
         * Appends a deferred effect executed whenever the action fails
         * ({@link net.vekn.vtes.enums.ActionOutcome#BLOCKED} or
         * {@link net.vekn.vtes.enums.ActionOutcome#FAILED}).
         *
         * @param effect the effect consumer, must not be null
         * @return this builder
         */
        public Builder onFailure(ActionEffectConsumer effect) {
            return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ON_FAILURE, effect));
        }

        /**
         * Appends a deferred effect executed only when the action is blocked
         * ({@link net.vekn.vtes.enums.ActionOutcome#BLOCKED}).
         *
         * @param effect the effect consumer, must not be null
         * @return this builder
         */
        public Builder onBlocked(ActionEffectConsumer effect) {
            return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ON_BLOCKED, effect));
        }

        /**
         * Appends a deferred effect executed only when the action fails without being blocked
         * ({@link net.vekn.vtes.enums.ActionOutcome#FAILED}).
         *
         * @param effect the effect consumer, must not be null
         * @return this builder
         */
        public Builder onFailedUnblocked(ActionEffectConsumer effect) {
            return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ON_FAILED_UNBLOCKED, effect));
        }

        /**
         * Appends a deferred effect executed regardless of action resolution outcome
         * ({@link ActionResolutionTiming#ALWAYS}).
         *
         * @param effect the effect consumer, must not be null
         * @return this builder
         */
        public Builder onResolution(ActionEffectConsumer effect) {
            return resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ALWAYS, effect));
        }

        /**
         * Appends a callback invoked immediately before action resolution begins (before
         * {@code action.definition().resolve(...)} and before {@code POST_ACTION} opens, e.g.
         * {@code Forced Awakening} {@code [LSJ 19990421]}).
         *
         * @param effect the pre-resolution effect consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code effect} is null
         */
        public Builder onPreResolution(ActionEffectConsumer effect) {
            this.preResolutionEffects.add(Objects.requireNonNull(effect, "ActionEffectConsumer is null"));
            return this;
        }

        /**
         * Restricts all {@link CombatCarryoverSpec} entries on this effect so they only promote
         * when this effect's subject minion is the blocking combatant ({@code defendingMinionId}).
         *
         * @return this builder
         */
        public Builder carryoversRequireSubjectBlock() {
            this.carryoversRequireSubjectBlock = true;
            return this;
        }

        /**
         * Appends a callback invoked immediately when the host action is blocked, before
         * {@code ACTION_BLOCKED} modifiers and combat start (e.g., {@code Burning Touch [val]},
         * {@code Gift of Bellona [VAL]}).
         *
         * @param effect the pre-combat blocked effect consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code effect} is null
         */
        public Builder onBlockedBeforeCombat(ActionEffectConsumer effect) {
            this.preCombatBlockedEffects.add(Objects.requireNonNull(effect, "ActionEffectConsumer is null"));
            return this;
        }

        /**
         * Appends a callback invoked when a referendum's votes are tallied, before
         * {@code resolvePassed} / {@code resolveFailed} run (e.g., {@code Bribes},
         * {@code Cheval de Bataille}).
         *
         * @param effect the referendum-tally effect consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code effect} is null
         */
        public Builder onReferendumTally(ReferendumEffectConsumer effect) {
            this.referendumTallyEffects.add(Objects.requireNonNull(effect, "ReferendumEffectConsumer is null"));
            return this;
        }

        /**
         * Appends a callback invoked when a referendum associated with the host action resolves
         * (with {@link net.vekn.vtes.enums.ReferendumOutcome#PASSED} or
         * {@link net.vekn.vtes.enums.ReferendumOutcome#FAILED}).
         *
         * @param effect the referendum-resolved effect consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code effect} is null
         */
        public Builder onReferendumResolved(ReferendumEffectConsumer effect) {
            this.referendumResolvedEffects.add(Objects.requireNonNull(effect, "ReferendumEffectConsumer is null"));
            return this;
        }

        /**
         * Marks this reaction as requiring its subject minion to declare a block upon attaching.
         *
         * @return this builder
         */
        public Builder requiresBlock() {
            return requiresBlock(true);
        }

        /**
         * Configures whether attaching this reaction requires declaring its subject minion as a
         * blocker.
         *
         * @param requiresBlock {@code true} to require declaring a block on attach
         * @return this builder
         */
        public Builder requiresBlock(boolean requiresBlock) {
            this.requiresBlockDeclaration = requiresBlock;
            return this;
        }

        /**
         * Marks this modifier as a {@code (limited)} bleed-increasing card (at most one such
         * modifier may be played during a single action).
         *
         * @return this builder
         */
        public Builder limitedBleed() {
            return limitedBleed(true);
        }

        /**
         * Configures whether this modifier is a {@code (limited)} bleed-increasing card.
         *
         * @param limitedBleed {@code true} if limited to one bleed-increasing modifier per action
         * @return this builder
         */
        public Builder limitedBleed(boolean limitedBleed) {
            this.limitedBleed = limitedBleed;
            return this;
        }

        /**
         * Marks this reaction as waking its subject minion so it may play reactions and attempt
         * to block as though unlocked until the end of the action.
         *
         * @return this builder
         */
        public Builder wakesSubject() {
            return wakesSubject(true);
        }

        /**
         * Configures whether attaching this reaction wakes its subject minion for the duration
         * of the action.
         *
         * @param wakesSubject {@code true} to allow the subject minion to react and block as though unlocked
         * @return this builder
         */
        public Builder wakesSubject(boolean wakesSubject) {
            this.wakesSubject = wakesSubject;
            return this;
        }

        /**
         * Marks this effect as waking its subject minion to attempt to block and/or play reaction
         * cards requiring one of {@code disciplines} (e.g., {@code Helena}'s {@code [aus]}-only wake).
         *
         * @param disciplines discipline keys permitted for reaction-card plays while woken
         * @return this builder
         */
        public Builder wakeReactionDisciplines(String... disciplines) {
            this.wakesSubject = true;
            if (disciplines != null) {
                for (String d : disciplines) {
                    if (d != null && !d.isBlank()) {
                        this.wakeReactionDisciplines.add(d.trim().toLowerCase(Locale.ROOT));
                    }
                }
            }
            return this;
        }

        /**
         * Marks this reaction as ignoring normal prey, predator, or target restrictions for
         * blocking actions.
         *
         * @return this builder
         */
        public Builder ignoresBlockingRestrictions() {
            return ignoresBlockingRestrictions(true);
        }

        /**
         * Configures whether this reaction ignores normal prey, predator, or target
         * restrictions for blocking actions.
         *
         * @param ignoresBlockingRestrictions {@code true} to bypass normal blocking restrictions
         * @return this builder
         */
        public Builder ignoresBlockingRestrictions(boolean ignoresBlockingRestrictions) {
            this.ignoresBlockingRestrictions = ignoresBlockingRestrictions;
            return this;
        }

        /**
         * Configures an immediate callback invoked when an {@link ActionEffectView} backed by
         * this definition attaches to an active {@link ActionView}.
         *
         * @param onAttachEffect the attach callback consumer, must not be null
         * @return this builder
         * @throws NullPointerException if {@code onAttachEffect} is null
         */
        public Builder onAttach(ActionEffectConsumer onAttachEffect) {
            this.onAttachEffect = Objects.requireNonNull(onAttachEffect, "OnAttachEffect is null");
            return this;
        }

        /**
         * Marks this effect as usable during standalone referendums (such as a Blood Hunt
         * referendum when no parent {@link ActionView} is active).
         *
         * @return this builder
         */
        public Builder usableInStandaloneReferendum() {
            this.usableInStandaloneReferendum = true;
            return this;
        }

        /**
         * Marks this modifier as an "as the action is announced" modifier (such as Seduction) so
         * playing it keeps the active action in
         * {@link net.vekn.vtes.enums.ActionState#AS_THE_ACTION_IS_ANNOUNCED}.
         *
         * @return this builder
         */
        public Builder asActionIsAnnounced() {
            this.asActionIsAnnounced = true;
            return this;
        }

        /**
         * Marks this modifier as playable either as the action is announced or when a minion is
         * attempting to block (e.g., {@code Day Operation [FOR]}). Keeps the action in
         * {@link net.vekn.vtes.enums.ActionState#AS_THE_ACTION_IS_ANNOUNCED} when played at
         * announcement.
         *
         * @return this builder
         */
        public Builder asActionIsAnnouncedOrBlockAttempt() {
            this.asActionIsAnnounced = true;
            this.asActionIsAnnouncedOrBlockAttempt = true;
            return this;
        }

        /**
         * Marks this modifier as playable by a non-acting minion controlled by the acting player
         * rather than the acting minion itself.
         *
         * @return this builder
         */
        public Builder usableByNonActingMinion() {
            this.usableByNonActingMinion = true;
            return this;
        }

        /**
         * Marks this reaction as playable only in {@link net.vekn.vtes.enums.ActionState#POST_BLOCK}
         * immediately after a blocked action's combat concludes.
         *
         * @return this builder
         */
        public Builder usableAfterBlocking() {
            this.usableAfterBlocking = true;
            return this;
        }

        /**
         * Marks this modifier as playable only in {@link net.vekn.vtes.enums.ActionState#POST_ACTION}
         * immediately after a successful action resolves.
         *
         * @return this builder
         */
        public Builder usablePostAction() {
            this.usablePostAction = true;
            return this;
        }

        /**
         * Marks this reaction or modifier as playable only in
         * {@link net.vekn.vtes.enums.ActionState#ACTION_BLOCKED} after the acting player has
         * declared the action blocked (such as {@code Obedience}).
         *
         * @return this builder
         */
        public Builder onlyWhenBlocked() {
            this.onlyWhenBlocked = true;
            return this;
        }

        /**
         * Marks this effect as explicitly usable to grant stealth or intercept even when
         * stealth/intercept is not yet needed (matching card text such as
         * {@code "even if stealth/intercept is not yet needed"}).
         *
         * @return this builder
         */
        public Builder evenIfNotNeeded() {
            this.usableEvenIfNotNeeded = true;
            return this;
        }

        /**
         * Registers a combat carryover specification promoted into any matching combat resulting
         * from the host action.
         *
         * @param carryover combat carryover specification, must not be null
         * @return this builder
         * @throws NullPointerException if {@code carryover} is null
         */
        public Builder combatCarryover(CombatCarryoverSpec carryover) {
            this.combatCarryovers.add(Objects.requireNonNull(carryover, "CombatCarryoverSpec is null"));
            return this;
        }

        /**
         * Configures a dynamic supplier of combat carryover specifications evaluated against the
         * attached {@link ActionEffectView}.
         *
         * @param supplier function returning combat carryover specs for the effect, must not be null
         * @return this builder
         */
        public Builder combatCarryovers(
                java.util.function.BiFunction<Game, ActionEffectView, List<CombatCarryoverSpec>> supplier) {
            this.dynamicCombatCarryoversFn = Objects.requireNonNull(supplier, "combatCarryovers supplier is null");
            return this;
        }

        /**
         * Adds a {@link CostModifier} contributed while this effect is attached to an action.
         *
         * @param modifier the cost modifier to add, must not be null
         * @return this builder
         */
        public Builder costModifier(CostModifier modifier) {
            this.costModifiers.add(Objects.requireNonNull(modifier, "CostModifier is null"));
            return this;
        }

        /**
         * Marks this effect as changing the target of a bleed action (for
         * {@code Contingency Planning} {@code 100419}).
         *
         * @return this builder
         */
        public Builder changesBleedTarget() {
            this.changesBleedTarget = true;
            return this;
        }

        /**
         * Configures a predicate determining whether this attached effect prevents the blocking
         * minion from locking as normal when the block succeeds.
         *
         * @param predicate predicate evaluated when the block succeeds, must not be null
         * @return this builder
         */
        public Builder skipsBlockerLock(ActionContextCondition predicate) {
            this.skipsBlockerLockPredicate = Objects.requireNonNull(predicate, "skipsBlockerLock predicate is null");
            return this;
        }

        /**
         * Builds and returns a new immutable {@link ActionEffectDefinition} instance.
         *
         * @return the constructed action effect definition
         * @throws IllegalStateException if the action effect definition identifier is unset
         */
        public ActionEffectDefinition build() {
            if (id == null) {
                throw new IllegalStateException("Action effect definition id is null");
            }
            final String defId = this.id;
            final GameActionType kind = this.effectKind;
            final List<AttributeEffect> scopedEffects = this.attributeEffects.stream()
                    .map(effect -> scopeEffect(effect, kind))
                    .toList();
            final List<BlockRestrictionPredicate> blockRules = List.copyOf(this.blockRestrictions);
            final List<ActionResolutionEffect> resEffects = List.copyOf(this.resolutionEffects);
            final List<ActionEffectConsumer> preResEffects = List.copyOf(this.preResolutionEffects);
            final List<ActionEffectConsumer> preCombatBlocked = List.copyOf(this.preCombatBlockedEffects);
            final boolean requireSubjectBlockForCarryovers = this.carryoversRequireSubjectBlock;
            final List<ReferendumEffectConsumer> refTallyEffects = List.copyOf(this.referendumTallyEffects);
            final List<ReferendumEffectConsumer> refResolvedEffects = List.copyOf(this.referendumResolvedEffects);
            final List<CombatCarryoverSpec> carryovers = List.copyOf(this.combatCarryovers);
            final java.util.function.BiFunction<Game, ActionEffectView, List<CombatCarryoverSpec>> dynamicCarryovers = this.dynamicCombatCarryoversFn;
            final List<CostModifier> modifiers = List.copyOf(this.costModifiers);
            final boolean forceBlock = this.requiresBlockDeclaration;
            final boolean isLimitedBleedMod = this.limitedBleed;
            final boolean isWakingSubject = this.wakesSubject;
            final Set<String> wakeDiscs = Set.copyOf(this.wakeReactionDisciplines);
            final boolean ignoresRestrictions = this.ignoresBlockingRestrictions;
            final boolean isAnnouncementModifier = this.asActionIsAnnounced;
            final boolean isAnnouncementOrBlockAttempt = this.asActionIsAnnouncedOrBlockAttempt;
            final boolean nonActingModifier = this.usableByNonActingMinion;
            final boolean afterBlockingReaction = this.usableAfterBlocking;
            final boolean postActionModifier = this.usablePostAction;
            final boolean blockedOnly = this.onlyWhenBlocked;
            final boolean standaloneRef = this.usableInStandaloneReferendum;
            final boolean evenIfNotNeededFlag = this.usableEvenIfNotNeeded;
            final boolean positiveStealth = this.grantsPositiveStealth;
            final boolean positiveIntercept = this.grantsPositiveIntercept;
            final ActionEffectConsumer attachConsumer = this.onAttachEffect;
            final ActionContextCondition skipLockPred = this.skipsBlockerLockPredicate;
            final boolean redirectsBleed = this.changesBleedTarget;
            final boolean bleedReducer = this.reducesBleed;

            return new ActionEffectDefinition() {
                @Override
                public String id() {
                    return defId;
                }

                @Override
                public GameActionType effectKind() {
                    return kind;
                }

                @Override
                public List<AttributeEffect> attributeEffects() {
                    return scopedEffects;
                }

                @Override
                public List<BlockRestrictionPredicate> blockRestrictions() {
                    return blockRules;
                }

                @Override
                public List<ActionResolutionEffect> resolutionEffects() {
                    return resEffects;
                }

                @Override
                public List<ActionEffectConsumer> preResolutionEffects() {
                    return preResEffects;
                }

                @Override
                public boolean carryoversRequireSubjectBlock() {
                    return requireSubjectBlockForCarryovers;
                }

                @Override
                public List<ActionEffectConsumer> preCombatBlockedEffects() {
                    return preCombatBlocked;
                }

                @Override
                public List<ReferendumEffectConsumer> referendumTallyEffects() {
                    return refTallyEffects;
                }

                @Override
                public List<ReferendumEffectConsumer> referendumResolvedEffects() {
                    return refResolvedEffects;
                }

                @Override
                public List<CombatCarryoverSpec> combatCarryovers() {
                    return carryovers;
                }

                @Override
                public List<CombatCarryoverSpec> combatCarryovers(Game game, ActionEffectView effect) {
                    if (dynamicCarryovers == null) {
                        return carryovers;
                    }
                    List<CombatCarryoverSpec> dyn = dynamicCarryovers.apply(game, effect);
                    if (dyn == null || dyn.isEmpty()) {
                        return carryovers;
                    }
                    if (carryovers.isEmpty()) {
                        return List.copyOf(dyn);
                    }
                    List<CombatCarryoverSpec> combined = new ArrayList<>(carryovers.size() + dyn.size());
                    combined.addAll(carryovers);
                    combined.addAll(dyn);
                    return List.copyOf(combined);
                }

                @Override
                public boolean requiresBlockDeclaration() {
                    return forceBlock;
                }

                @Override
                public boolean skipsBlockerLock(Game game, ActionView action, ActionEffectView effectView) {
                    return skipLockPred != null && skipLockPred.test(game, action, effectView);
                }

                @Override
                public boolean isLimitedBleed() {
                    return isLimitedBleedMod;
                }

                @Override
                public boolean wakesSubject() {
                    return isWakingSubject;
                }

                @Override
                public Set<String> wakeReactionDisciplines() {
                    return wakeDiscs;
                }

                @Override
                public boolean ignoresBlockingRestrictions() {
                    return ignoresRestrictions;
                }

                @Override
                public boolean isAsActionIsAnnounced() {
                    return isAnnouncementModifier;
                }

                @Override
                public boolean isAsActionIsAnnouncedOrBlockAttempt() {
                    return isAnnouncementOrBlockAttempt;
                }

                @Override
                public boolean isUsableByNonActingMinion() {
                    return nonActingModifier;
                }

                @Override
                public boolean isUsableAfterBlocking() {
                    return afterBlockingReaction;
                }

                @Override
                public boolean isUsablePostAction() {
                    return postActionModifier;
                }

                @Override
                public boolean isUsableOnlyWhenBlocked() {
                    return blockedOnly;
                }

                @Override
                public boolean isUsableInStandaloneReferendum() {
                    return standaloneRef;
                }

                @Override
                public boolean changesBleedTarget() {
                    return redirectsBleed;
                }

                @Override
                public boolean reducesBleed() {
                    return bleedReducer;
                }

                @Override
                public boolean grantsPositiveStealth() {
                    return positiveStealth;
                }

                @Override
                public boolean grantsPositiveIntercept() {
                    return positiveIntercept;
                }

                @Override
                public boolean isUsableEvenIfNotNeeded() {
                    return evenIfNotNeededFlag;
                }

                @Override
                public void onAttach(Game game, ActionView action, ActionEffectView effectView) {
                    if (attachConsumer != null) {
                        attachConsumer.accept(game, action, effectView);
                    }
                }

                @Override
                public List<CostModifier> costModifiers() {
                    return modifiers;
                }
            };
        }

        private static AttributeEffect scopeEffect(AttributeEffect effect, GameActionType effectKind) {
            if (!Attributes.INTERCEPT.equals(effect.attribute())) {
                return effect;
            }
            ActionContextCondition scope = effectKind == GameActionType.MODIFIER
                    ? ActionContextCondition.hasBlockingMinion()
                    : ActionContextCondition.matchesCurrentBlockAttempt();
            return effect.when(scope);
        }
    }
}
