package net.vekn.vtes.effects.combat;

import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;

/**
 * Static definition describing the lifecycle behavior, grants, mending modifiers, and
 * attribute deltas of a combat effect or action-to-combat carryover ({@link CombatEffectView})
 * attached to an active {@link CombatView}.
 */
public interface CombatEffectDefinition {

    /**
     * Scope describing which strikes made by the effect's subject receive First Strike.
     */
    enum FirstStrikeScope {
        /** No First Strike granted by this effect. */
        NONE,
        /** All strikes made by the subject receive First Strike. */
        ALL,
        /** Only the subject's initial strike pass ({@code strikePass == 0}) receives First Strike. */
        INITIAL_ONLY,
        /** Hand strikes and melee weapon strikes made by the subject receive First Strike. */
        HAND_AND_MELEE
    }

    /**
     * Consumer callback invoked at combat lifecycle hooks such as attachment or end of round.
     */
    @FunctionalInterface
    interface CombatEffectConsumer {

        /**
         * Applies a lifecycle hook for {@code effectView} within {@code combat}.
         *
         * @param game       the current game instance
         * @param combat     the host combat view
         * @param effectView the attached combat effect view
         */
        void accept(Game game, CombatView combat, CombatEffectView effectView);
    }

    /**
     * Returns the unique identifier of this combat effect definition.
     *
     * @return the combat effect definition identifier
     */
    String id();

    /**
     * Returns the persistence lifetime of effects created from this definition.
     *
     * @return combat effect duration
     */
    default CombatEffectDuration duration() {
        return CombatEffectDuration.ROUND;
    }

    /**
     * Returns the combat steps in which a card backed by this effect may be played directly
     * during interactive impulse windows, or an empty set for passive/carryover effects.
     *
     * @return unmodifiable set of playable combat steps
     */
    default Set<CombatStep> usableSteps() {
        return Set.of();
    }

    /**
     * Returns the initial activation count stored on materialized effects
     * ({@code -1} indicates unlimited activations during the effect's {@link #duration()}).
     *
     * @return initial use count, or {@code -1} when unlimited
     */
    default int initialUses() {
        return -1;
    }

    /**
     * Returns attribute modifiers contributed while this effect is attached to a {@link CombatView}.
     *
     * @return unmodifiable list of attribute effects
     */
    default List<AttributeEffect> attributeEffects() {
        return List.of();
    }

    /**
     * Returns maneuver grants exposed by an attached effect backed by this definition.
     *
     * @return unmodifiable list of maneuver grants
     */
    default List<ManeuverGrant> maneuverGrants() {
        return List.of();
    }

    /**
     * Returns press grants exposed by an attached effect backed by this definition.
     *
     * @return unmodifiable list of press grants
     */
    default List<PressGrant> pressGrants() {
        return List.of();
    }

    /**
     * Returns damage prevention specifications exposed while this effect is attached.
     *
     * @return unmodifiable list of damage prevention specifications
     */
    default List<DamagePreventionSpec> preventionSpecs() {
        return List.of();
    }

    /**
     * Returns strike restriction predicates contributed while this effect is attached.
     *
     * @return unmodifiable list of strike restriction predicates
     */
    default List<StrikeRestrictionPredicate> strikeRestrictions() {
        return List.of();
    }

    /**
     * Returns an optional {@link StrikeDefinition} when this combat effect directly defines a strike.
     *
     * @return optional strike definition
     */
    default Optional<StrikeDefinition> strikeDefinition() {
        return Optional.empty();
    }

    /**
     * Returns the number of unconditional additional strikes granted by this combat effect
     * (used as declarative metadata for UI descriptions).
     *
     * @return number of additional strikes granted (default {@code 0})
     */
    default int additionalStrikes() {
        return 0;
    }

    /**
     * Returns {@code true} if this combat effect grants a limited additional strike
     * (used as declarative metadata for UI descriptions).
     *
     * @return {@code true} when a limited additional strike is granted
     */
    default boolean limitedAdditionalStrike() {
        return false;
    }

    /**
     * Returns {@code true} if aggravated damage suffered by the effect's subject is treated as
     * normal damage during mending (allowing standard blood mending).
     *
     * @return {@code true} when aggravated damage may be mended like normal damage
     */
    default boolean treatAggravatedAsNormal() {
        return false;
    }

    /**
     * Returns {@code true} if the subject's hand strikes deal aggravated damage while this effect
     * is attached.
     *
     * @return {@code true} when hand-strike damage is aggravated
     */
    default boolean aggravatedHandDamage() {
        return false;
    }

    /**
     * Returns {@code true} if strikes made by the subject cannot be dodged while this effect is
     * attached (the opponent may still declare dodge, but it has no effect; e.g., Aggressive Corpse).
     *
     * @return {@code true} when the subject's strikes are undodgeable
     */
    default boolean undodgeableStrikes() {
        return false;
    }

    /**
     * Returns the blood cost required per point of normal damage mended by the effect's subject.
     *
     * @return blood cost per point of normal damage (default {@code 1})
     */
    default int mendingBloodCostPerPoint() {
        return 1;
    }

    /**
     * Returns {@code true} if the effect forbids its subject vampire from burning blood to mend
     * normal damage during damage resolution.
     *
     * @return {@code true} when mending normal damage is forbidden
     */
    default boolean isMendingForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the effect forbids its subject minion from using equipment
     * during combat.
     *
     * @return {@code true} when equipment usage is forbidden
     */
    default boolean equipmentForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the effect forbids the opposing combatant minion from using
     * weapons (strikes, maneuvers, presses, or combat abilities) during combat
     * (e.g., {@code Count Germaine}).
     *
     * @return {@code true} when opposing minion weapon usage is forbidden
     */
    default boolean opponentWeaponsForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the effect forbids its own subject minion from using weapons
     * (strikes, maneuvers, presses, or combat abilities) during combat (e.g., {@code Howler}),
     * while still permitting the minion to have/equip weapons and allowing retainers to use them.
     *
     * @return {@code true} when the subject minion's weapon usage is forbidden
     */
    default boolean selfWeaponsForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the effect forbids its subject minion from using presses to end
     * combat (e.g. {@code Frenzy} or {@code Drawing Out the Beast}).
     *
     * @return {@code true} when pressing to end combat is forbidden
     */
    default boolean pressToEndForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the effect forbids its subject minion from using maneuvers to
     * maneuver to long range (e.g. {@code Drawing Out the Beast}).
     *
     * @return {@code true} when maneuvering to long range is forbidden
     */
    default boolean maneuverToLongForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the effect forbids its subject minion from using maneuvers to
     * maneuver to close range.
     *
     * @return {@code true} when maneuvering to close range is forbidden
     */
    default boolean maneuverToCloseForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the effect forbids its subject minion from using presses to
     * continue combat.
     *
     * @return {@code true} when pressing to continue combat is forbidden
     */
    default boolean pressToContinueForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the effect forbids its subject minion from gaining or using
     * additional strikes.
     *
     * @return {@code true} when additional strikes are forbidden
     */
    default boolean additionalStrikesForbidden() {
        return false;
    }

    /**
     * Returns the {@link FirstStrikeScope} granted to the effect's subject while attached.
     *
     * @return granted first-strike scope (default {@link FirstStrikeScope#NONE})
     */
    default FirstStrikeScope firstStrikeScope() {
        return FirstStrikeScope.NONE;
    }

    /**
     * Returns {@code true} if resolving this effect's strike ends combat immediately after
     * strike resolution completes (e.g. {@code Anesthetic Touch}).
     *
     * @return {@code true} when combat ends immediately after this strike resolves
     */
    default boolean endCombatAfterStrike() {
        return false;
    }

    /**
     * Returns cost modifiers applied while this combat effect is active.
     *
     * @return unmodifiable list of cost modifiers
     */
    default List<CostModifier> costModifiers() {
        return List.of();
    }

    /**
     * Executes immediate side effects when a {@link CombatEffectView} backed by this definition
     * attaches to an active {@link CombatView}.
     *
     * @param game       the current game instance
     * @param combat     the host combat view
     * @param effectView the newly attached combat effect view
     */
    default void onAttach(Game game, CombatView combat, CombatEffectView effectView) {
    }

    /**
     * Executes end-of-round triggers when {@link CombatStep#END_OF_ROUND} resolves while this
     * effect is attached to {@code combat}.
     *
     * @param game       the current game instance
     * @param combat     the host combat view
     * @param effectView the attached combat effect view
     */
    default void onRoundEnd(Game game, CombatView combat, CombatEffectView effectView) {
    }

    /**
     * Executes end-of-combat triggers when combat finishes (or when an effect is cancelled)
     * while this effect is attached to {@code combat}.
     *
     * @param game       the current game instance
     * @param combat     the host combat view
     * @param effectView the attached combat effect view
     */
    default void onCombatEnd(Game game, CombatView combat, CombatEffectView effectView) {
    }

    /**
     * Executes strike-resolution triggers (such as retainer or environmental card damage) during
     * normal strike resolution while this effect is attached to {@code combat}.
     *
     * @param game       the current game instance
     * @param combat     the host combat view
     * @param effectView the attached combat effect view
     */
    default void onStrikeResolve(Game game, CombatView combat, CombatEffectView effectView) {
    }

    /**
     * Executes press-step triggers when combat enters {@link CombatStep#PRESS} while this effect
     * is attached to {@code combat} (e.g. environmental press-step damage from
     * {@code Drawing Out the Beast [ANI]}). Does not fire if combat ends before the press step.
     *
     * @param game       the current game instance
     * @param combat     the host combat view
     * @param effectView the attached combat effect view
     */
    default void onPressStep(Game game, CombatView combat, CombatEffectView effectView) {
    }

    /**
     * Creates a new empty fluent {@link Builder}.
     *
     * @return a new builder
     */
    static Builder builder() {
        return new Builder();
    }

    /**
     * Creates a new fluent {@link Builder} pre-initialized with an identifier.
     *
     * @param id combat effect definition identifier, must not be null
     * @return a new builder
     * @throws NullPointerException if {@code id} is null
     */
    static Builder builder(String id) {
        return new Builder().id(id);
    }

    /**
     * Fluent builder for constructing immutable {@link CombatEffectDefinition} instances.
     */
    final class Builder {
        private String id;
        private CombatEffectDuration duration = CombatEffectDuration.ROUND;
        private Set<CombatStep> usableSteps = Set.of();
        private int initialUses = -1;
        private final List<AttributeEffect> attributeEffects = new ArrayList<>();
        private final List<ManeuverGrant> maneuverGrants = new ArrayList<>();
        private final List<PressGrant> pressGrants = new ArrayList<>();
        private final List<DamagePreventionSpec> preventionSpecs = new ArrayList<>();
        private final List<StrikeRestrictionPredicate> strikeRestrictions = new ArrayList<>();
        private StrikeDefinition strikeDefinition;
        private int additionalStrikes;
        private boolean limitedAdditionalStrike;
        private boolean limitedAdditionalStrikeExplicit;
        private boolean treatAggravatedAsNormal;
        private boolean aggravatedHandDamage;
        private boolean undodgeableStrikes;
        private int mendingBloodCostPerPoint = 1;
        private boolean mendingForbidden;
        private boolean equipmentForbidden;
        private boolean opponentWeaponsForbidden;
        private boolean selfWeaponsForbidden;
        private boolean pressToEndForbidden;
        private boolean maneuverToLongForbidden;
        private boolean maneuverToCloseForbidden;
        private boolean pressToContinueForbidden;
        private boolean additionalStrikesForbidden;
        private FirstStrikeScope firstStrikeScope = FirstStrikeScope.NONE;
        private boolean endCombatAfterStrike;
        private final List<CostModifier> costModifiers = new ArrayList<>();
        private CombatEffectConsumer onAttachConsumer;
        private CombatEffectConsumer onRoundEndConsumer;
        private CombatEffectConsumer onCombatEndConsumer;
        private CombatEffectConsumer onStrikeResolveConsumer;
        private CombatEffectConsumer onPressStepConsumer;

        private Builder() {
        }

        /**
         * Returns the configured combat effect definition identifier, or {@code null} if unset.
         *
         * @return the definition identifier or {@code null}
         */
        public String id() {
            return id;
        }

        /**
         * Sets the identifier of this combat effect definition.
         *
         * @param id combat effect definition identifier, must not be null
         * @return this builder
         * @throws NullPointerException if {@code id} is null
         */
        public Builder id(String id) {
            this.id = Objects.requireNonNull(id, "ID is null");
            return this;
        }

        /**
         * Sets the duration governing how long effects created from this definition remain active.
         *
         * @param duration effect lifetime duration, must not be null
         * @return this builder
         * @throws NullPointerException if {@code duration} is null
         */
        public Builder duration(CombatEffectDuration duration) {
            this.duration = Objects.requireNonNull(duration, "CombatEffectDuration is null");
            return this;
        }

        /**
         * Sets the combat steps during which a card backed by this definition is directly playable.
         *
         * @param steps one or more allowed combat steps
         * @return this builder
         */
        public Builder usableSteps(CombatStep... steps) {
            Objects.requireNonNull(steps, "steps is null");
            EnumSet<CombatStep> set = EnumSet.noneOf(CombatStep.class);
            for (CombatStep step : steps) {
                set.add(Objects.requireNonNull(step, "CombatStep element is null"));
            }
            this.usableSteps = Collections.unmodifiableSet(set);
            return this;
        }

        /**
         * Sets the finite activation count on materialized effects ({@code -1} for unlimited).
         *
         * @param initialUses number of finite uses, or {@code -1} for unlimited
         * @return this builder
         * @throws IllegalArgumentException if {@code initialUses == 0} or {@code initialUses < -1}
         */
        public Builder initialUses(int initialUses) {
            if (initialUses == 0 || initialUses < -1) {
                throw new IllegalArgumentException(
                        "initialUses must be > 0 or -1 (unlimited), got: " + initialUses);
            }
            this.initialUses = initialUses;
            return this;
        }

        /**
         * Appends an attribute effect applied while attached to a combat.
         *
         * @param effect attribute effect, must not be null
         * @return this builder
         * @throws NullPointerException if {@code effect} is null
         */
        public Builder attributeEffect(AttributeEffect effect) {
            this.attributeEffects.add(Objects.requireNonNull(effect, "AttributeEffect is null"));
            return this;
        }

        /**
         * Appends an integer delta attribute effect (e.g. strength bonus).
         *
         * @param attribute   target attribute key, must not be null
         * @param delta       integer delta to add
         * @param description explanatory description
         * @return this builder
         */
        public Builder delta(String attribute, int delta, String description) {
            return attributeEffect(NumericAttributeEffect.delta(attribute, delta, description));
        }

        /**
         * Appends a maneuver grant exposed while this effect is attached.
         *
         * @param grant maneuver grant, must not be null
         * @return this builder
         * @throws NullPointerException if {@code grant} is null
         */
        public Builder maneuverGrant(ManeuverGrant grant) {
            this.maneuverGrants.add(Objects.requireNonNull(grant, "ManeuverGrant is null"));
            return this;
        }

        /**
         * Appends a press grant exposed while this effect is attached.
         *
         * @param grant press grant, must not be null
         * @return this builder
         * @throws NullPointerException if {@code grant} is null
         */
        public Builder pressGrant(PressGrant grant) {
            this.pressGrants.add(Objects.requireNonNull(grant, "PressGrant is null"));
            return this;
        }

        /**
         * Appends a damage prevention specification exposed while this effect is attached.
         *
         * @param spec damage prevention specification, must not be null
         * @return this builder
         * @throws NullPointerException if {@code spec} is null
         */
        public Builder preventionSpec(DamagePreventionSpec spec) {
            this.preventionSpecs.add(Objects.requireNonNull(spec, "DamagePreventionSpec is null"));
            return this;
        }

        /**
         * Appends a {@link StrikeRestrictionPredicate} preventing matching combatants from declaring
         * disallowed strikes while attached.
         *
         * @param predicate strike restriction predicate, must not be null
         * @return this builder
         * @throws NullPointerException if {@code predicate} is null
         */
        public Builder forbidsStrike(StrikeRestrictionPredicate predicate) {
            this.strikeRestrictions.add(Objects.requireNonNull(predicate, "StrikeRestrictionPredicate is null"));
            return this;
        }

        /**
         * Associates an inline {@link StrikeDefinition} with this combat effect definition.
         *
         * @param strikeDefinition strike definition, may be null
         * @return this builder
         */
        public Builder strikeDefinition(StrikeDefinition strikeDefinition) {
            this.strikeDefinition = strikeDefinition;
            return this;
        }

        /**
         * Declares the number of unconditional additional strikes granted by this combat effect
         * for UI description derivation.
         *
         * @param additionalStrikes non-negative additional strike count
         * @return this builder
         * @throws IllegalArgumentException if {@code additionalStrikes < 0}
         */
        public Builder additionalStrikes(int additionalStrikes) {
            if (additionalStrikes < 0) {
                throw new IllegalArgumentException("additionalStrikes must be >= 0, got: " + additionalStrikes);
            }
            this.additionalStrikes = additionalStrikes;
            return this;
        }

        /**
         * Declares whether this combat effect's additional strikes count against the
         * per-round additional-strike limit.
         *
         * <p>By VTES rules, every additional-strike source is limited by default when
         * {@link #additionalStrikes(int)} is positive unless explicitly marked as not
         * counting against the limit via {@code limitedAdditionalStrike(false)}.
         *
         * @param limitedAdditionalStrike {@code true} when limited (counts against the limit),
         *                                {@code false} when explicitly unrestricted
         * @return this builder
         */
        public Builder limitedAdditionalStrike(boolean limitedAdditionalStrike) {
            this.limitedAdditionalStrike = limitedAdditionalStrike;
            this.limitedAdditionalStrikeExplicit = true;
            return this;
        }

        /**
         * Configures whether aggravated damage on the subject may be mended as normal damage.
         *
         * @param treatAggravatedAsNormal {@code true} to allow normal mending for aggravated damage
         * @return this builder
         */
        public Builder treatAggravatedAsNormal(boolean treatAggravatedAsNormal) {
            this.treatAggravatedAsNormal = treatAggravatedAsNormal;
            return this;
        }

        /**
         * Configures whether the subject's hand strikes deal aggravated damage while attached.
         *
         * @param aggravatedHandDamage {@code true} when hand strikes deal aggravated damage
         * @return this builder
         */
        public Builder aggravatedHandDamage(boolean aggravatedHandDamage) {
            this.aggravatedHandDamage = aggravatedHandDamage;
            return this;
        }

        /**
         * Configures whether strikes made by the subject cannot be dodged while attached.
         *
         * @param undodgeableStrikes {@code true} when strikes cannot be dodged
         * @return this builder
         */
        public Builder undodgeableStrikes(boolean undodgeableStrikes) {
            this.undodgeableStrikes = undodgeableStrikes;
            return this;
        }

        /**
         * Configures the blood cost per point of normal damage mended by the subject.
         *
         * @param cost positive blood cost per point
         * @return this builder
         * @throws IllegalArgumentException if {@code cost <= 0}
         */
        public Builder mendingBloodCostPerPoint(int cost) {
            if (cost <= 0) {
                throw new IllegalArgumentException("mendingBloodCostPerPoint must be > 0, got: " + cost);
            }
            this.mendingBloodCostPerPoint = cost;
            return this;
        }

        /**
         * Configures whether normal damage mending with blood is forbidden for the subject.
         *
         * @param mendingForbidden {@code true} to forbid normal damage mending
         * @return this builder
         */
        public Builder mendingForbidden(boolean mendingForbidden) {
            this.mendingForbidden = mendingForbidden;
            return this;
        }

        /**
         * Configures whether using equipment is forbidden for the subject during this combat.
         *
         * @param equipmentForbidden {@code true} to forbid equipment usage
         * @return this builder
         */
        public Builder equipmentForbidden(boolean equipmentForbidden) {
            this.equipmentForbidden = equipmentForbidden;
            return this;
        }

        /**
         * Configures whether the opposing combatant minion is forbidden from using weapons
         * during this combat (e.g., {@code Count Germaine}).
         *
         * @param opponentWeaponsForbidden {@code true} to forbid opposing minion weapon usage
         * @return this builder
         */
        public Builder opponentWeaponsForbidden(boolean opponentWeaponsForbidden) {
            this.opponentWeaponsForbidden = opponentWeaponsForbidden;
            return this;
        }

        /**
         * Configures whether the effect's subject minion is forbidden from using weapons
         * (strikes, maneuvers, presses, or combat abilities) during this combat (e.g., {@code Howler}).
         *
         * @param selfWeaponsForbidden {@code true} to forbid subject weapon usage
         * @return this builder
         */
        public Builder selfWeaponsForbidden(boolean selfWeaponsForbidden) {
            this.selfWeaponsForbidden = selfWeaponsForbidden;
            return this;
        }

        /**
         * Configures whether using presses to end combat is forbidden for the subject.
         *
         * @param pressToEndForbidden {@code true} to forbid pressing to end combat
         * @return this builder
         */
        public Builder pressToEndForbidden(boolean pressToEndForbidden) {
            this.pressToEndForbidden = pressToEndForbidden;
            return this;
        }

        /**
         * Configures whether using maneuvers to maneuver to long range is forbidden for the subject.
         *
         * @param maneuverToLongForbidden {@code true} to forbid maneuvering to long range
         * @return this builder
         */
        public Builder maneuverToLongForbidden(boolean maneuverToLongForbidden) {
            this.maneuverToLongForbidden = maneuverToLongForbidden;
            return this;
        }

        /**
         * Configures whether using maneuvers to maneuver to close range is forbidden for the subject.
         *
         * @param maneuverToCloseForbidden {@code true} to forbid maneuvering to close range
         * @return this builder
         */
        public Builder maneuverToCloseForbidden(boolean maneuverToCloseForbidden) {
            this.maneuverToCloseForbidden = maneuverToCloseForbidden;
            return this;
        }

        /**
         * Configures whether using presses to continue combat is forbidden for the subject.
         *
         * @param pressToContinueForbidden {@code true} to forbid pressing to continue combat
         * @return this builder
         */
        public Builder pressToContinueForbidden(boolean pressToContinueForbidden) {
            this.pressToContinueForbidden = pressToContinueForbidden;
            return this;
        }

        /**
         * Configures whether gaining or using additional strikes is forbidden for the subject.
         *
         * @param additionalStrikesForbidden {@code true} to forbid additional strikes
         * @return this builder
         */
        public Builder additionalStrikesForbidden(boolean additionalStrikesForbidden) {
            this.additionalStrikesForbidden = additionalStrikesForbidden;
            return this;
        }

        /**
         * Configures the {@link FirstStrikeScope} granted to the subject while attached.
         *
         * @param firstStrikeScope first-strike scope, must not be null
         * @return this builder
         */
        public Builder firstStrikeScope(FirstStrikeScope firstStrikeScope) {
            this.firstStrikeScope = Objects.requireNonNull(firstStrikeScope, "FirstStrikeScope is null");
            return this;
        }

        /**
         * Configures whether combat ends immediately after this effect's strike finishes resolving.
         *
         * @param endCombatAfterStrike {@code true} to end combat after this strike resolves
         * @return this builder
         */
        public Builder endCombatAfterStrike(boolean endCombatAfterStrike) {
            this.endCombatAfterStrike = endCombatAfterStrike;
            return this;
        }

        /**
         * Appends a cost modifier applied while this combat effect is active.
         *
         * @param modifier cost modifier, must not be null
         * @return this builder
         */
        public Builder costModifier(CostModifier modifier) {
            this.costModifiers.add(Objects.requireNonNull(modifier, "CostModifier is null"));
            return this;
        }

        /**
         * Registers a callback invoked when the effect attaches to a {@link CombatView}.
         *
         * @param consumer attach callback, may be null
         * @return this builder
         */
        public Builder onAttach(CombatEffectConsumer consumer) {
            this.onAttachConsumer = consumer;
            return this;
        }

        /**
         * Registers a callback invoked during {@link CombatStep#END_OF_ROUND}.
         *
         * @param consumer round-end callback, may be null
         * @return this builder
         */
        public Builder onRoundEnd(CombatEffectConsumer consumer) {
            this.onRoundEndConsumer = consumer;
            return this;
        }

        /**
         * Registers a callback invoked when combat finishes or when the effect is cancelled.
         *
         * @param consumer combat-end callback, may be null
         * @return this builder
         */
        public Builder onCombatEnd(CombatEffectConsumer consumer) {
            this.onCombatEndConsumer = consumer;
            return this;
        }

        /**
         * Registers a callback invoked during normal strike resolution (e.g. retainer or
         * environmental combat damage effects).
         *
         * @param consumer strike-resolution callback, may be null
         * @return this builder
         */
        public Builder onStrikeResolve(CombatEffectConsumer consumer) {
            this.onStrikeResolveConsumer = consumer;
            return this;
        }

        /**
         * Registers a callback invoked when combat enters {@link CombatStep#PRESS} (e.g.
         * environmental press-step damage from {@code Drawing Out the Beast [ANI]}).
         *
         * @param consumer press-step callback, may be null
         * @return this builder
         */
        public Builder onPressStep(CombatEffectConsumer consumer) {
            this.onPressStepConsumer = consumer;
            return this;
        }

        /**
         * Builds the immutable {@link CombatEffectDefinition}.
         *
         * @return constructed {@link CombatEffectDefinition}
         * @throws IllegalStateException if {@code id} is null or blank
         */
        public CombatEffectDefinition build() {
            if (id == null || id.isBlank()) {
                throw new IllegalStateException("CombatEffectDefinition ID must not be blank");
            }
            String builtId = id.trim();
            CombatEffectDuration builtDuration = duration;
            Set<CombatStep> builtSteps = Set.copyOf(usableSteps);
            int builtInitialUses = initialUses;
            List<AttributeEffect> builtAttrEffects = List.copyOf(attributeEffects);
            List<ManeuverGrant> builtManeuvers = List.copyOf(maneuverGrants);
            List<PressGrant> builtPresses = List.copyOf(pressGrants);
            List<DamagePreventionSpec> builtPreventions = List.copyOf(preventionSpecs);
            List<StrikeRestrictionPredicate> builtStrikeRestrictions = List.copyOf(strikeRestrictions);
            StrikeDefinition builtStrikeDef = strikeDefinition;
            int builtAdditionalStrikes = additionalStrikes;
            boolean builtLimitedAdditionalStrike = limitedAdditionalStrikeExplicit
                    ? limitedAdditionalStrike
                    : additionalStrikes > 0;
            boolean builtTreatAggAsNormal = treatAggravatedAsNormal;
            boolean builtAggHandDamage = aggravatedHandDamage;
            boolean builtUndodgeableStrikes = undodgeableStrikes;
            int builtMendCost = mendingBloodCostPerPoint;
            boolean builtMendForbidden = mendingForbidden;
            boolean builtEquipmentForbidden = equipmentForbidden;
            boolean builtOpponentWeaponsForbidden = opponentWeaponsForbidden;
            boolean builtSelfWeaponsForbidden = selfWeaponsForbidden;
            boolean builtPressToEndForbidden = pressToEndForbidden;
            boolean builtManeuverToLongForbidden = maneuverToLongForbidden;
            boolean builtManeuverToCloseForbidden = maneuverToCloseForbidden;
            boolean builtPressToContinueForbidden = pressToContinueForbidden;
            boolean builtAdditionalStrikesForbidden = additionalStrikesForbidden;
            FirstStrikeScope builtFirstStrikeScope = firstStrikeScope;
            boolean builtEndCombatAfterStrike = endCombatAfterStrike;
            List<CostModifier> builtCostModifiers = List.copyOf(costModifiers);
            CombatEffectConsumer builtOnAttach = onAttachConsumer;
            CombatEffectConsumer builtOnRoundEnd = onRoundEndConsumer;
            CombatEffectConsumer builtOnCombatEnd = onCombatEndConsumer;
            CombatEffectConsumer builtOnStrikeResolve = onStrikeResolveConsumer;
            CombatEffectConsumer builtOnPressStep = onPressStepConsumer;

            return new CombatEffectDefinition() {
                @Override
                public String id() {
                    return builtId;
                }

                @Override
                public CombatEffectDuration duration() {
                    return builtDuration;
                }

                @Override
                public Set<CombatStep> usableSteps() {
                    return builtSteps;
                }

                @Override
                public int initialUses() {
                    return builtInitialUses;
                }

                @Override
                public List<AttributeEffect> attributeEffects() {
                    return builtAttrEffects;
                }

                @Override
                public List<ManeuverGrant> maneuverGrants() {
                    return builtManeuvers;
                }

                @Override
                public List<PressGrant> pressGrants() {
                    return builtPresses;
                }

                @Override
                public List<DamagePreventionSpec> preventionSpecs() {
                    return builtPreventions;
                }

                @Override
                public List<StrikeRestrictionPredicate> strikeRestrictions() {
                    return builtStrikeRestrictions;
                }

                @Override
                public Optional<StrikeDefinition> strikeDefinition() {
                    return Optional.ofNullable(builtStrikeDef);
                }

                @Override
                public int additionalStrikes() {
                    return builtAdditionalStrikes;
                }

                @Override
                public boolean limitedAdditionalStrike() {
                    return builtLimitedAdditionalStrike;
                }

                @Override
                public boolean treatAggravatedAsNormal() {
                    return builtTreatAggAsNormal;
                }

                @Override
                public boolean aggravatedHandDamage() {
                    return builtAggHandDamage;
                }

                @Override
                public boolean undodgeableStrikes() {
                    return builtUndodgeableStrikes;
                }

                @Override
                public int mendingBloodCostPerPoint() {
                    return builtMendCost;
                }

                @Override
                public boolean isMendingForbidden() {
                    return builtMendForbidden;
                }

                @Override
                public boolean equipmentForbidden() {
                    return builtEquipmentForbidden;
                }

                @Override
                public boolean opponentWeaponsForbidden() {
                    return builtOpponentWeaponsForbidden;
                }

                @Override
                public boolean selfWeaponsForbidden() {
                    return builtSelfWeaponsForbidden;
                }

                @Override
                public boolean pressToEndForbidden() {
                    return builtPressToEndForbidden;
                }

                @Override
                public boolean maneuverToLongForbidden() {
                    return builtManeuverToLongForbidden;
                }

                @Override
                public boolean maneuverToCloseForbidden() {
                    return builtManeuverToCloseForbidden;
                }

                @Override
                public boolean pressToContinueForbidden() {
                    return builtPressToContinueForbidden;
                }

                @Override
                public boolean additionalStrikesForbidden() {
                    return builtAdditionalStrikesForbidden;
                }

                @Override
                public FirstStrikeScope firstStrikeScope() {
                    return builtFirstStrikeScope;
                }

                @Override
                public boolean endCombatAfterStrike() {
                    return builtEndCombatAfterStrike;
                }

                @Override
                public List<CostModifier> costModifiers() {
                    return builtCostModifiers;
                }

                @Override
                public void onAttach(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnAttach != null) {
                        builtOnAttach.accept(game, combat, effectView);
                    }
                }

                @Override
                public void onRoundEnd(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnRoundEnd != null) {
                        builtOnRoundEnd.accept(game, combat, effectView);
                    }
                }

                @Override
                public void onCombatEnd(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnCombatEnd != null) {
                        builtOnCombatEnd.accept(game, combat, effectView);
                    }
                }

                @Override
                public void onStrikeResolve(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnStrikeResolve != null) {
                        builtOnStrikeResolve.accept(game, combat, effectView);
                    }
                }

                @Override
                public void onPressStep(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnPressStep != null) {
                        builtOnPressStep.accept(game, combat, effectView);
                    }
                }
            };
        }
    }
}
