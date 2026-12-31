package net.vekn.vtes.effects.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;

import java.util.*;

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
        /**
         * No First Strike granted by this effect.
         */
        NONE,
        /**
         * All strikes made by the subject receive First Strike.
         */
        ALL,
        /**
         * Only the subject's initial strike pass ({@code strikePass == 0}) receives First Strike.
         */
        INITIAL_ONLY,
        /**
         * Hand strikes and melee weapon strikes made by the subject receive First Strike.
         */
        HAND_AND_MELEE
    }

    /**
     * Callback invoked when a damage prevention effect actually prevents damage from a specific
     * {@link DamagePacket} (e.g., {@code Armor of Vitality [FOR]} burning the melee weapon whose
     * damage was prevented).
     */
    @FunctionalInterface
    interface PreventionCallback {

        /**
         * Invoked after {@code preventedAmount} points of {@code packet} are prevented by
         * {@code effectView}.
         *
         * @param game            the current game instance
         * @param combat          the host combat view
         * @param effectView      the combat effect providing the prevention
         * @param packet          the damage packet before prevention was applied
         * @param preventedAmount positive number of damage points prevented
         */
        void accept(Game game, CombatView combat, CombatEffectView effectView, DamagePacket packet, int preventedAmount);
    }

    /**
     * Callback invoked immediately after unprevented damage is applied to a combatant during damage
     * resolution (e.g., {@code Basilisk's Touch} hand-strike torpor trigger, {@code Blood of Acid}
     * reactive environmental damage).
     */
    @FunctionalInterface
    interface DamageInflictedCallback {

        /**
         * Invoked after damage is applied to {@code victimId} during damage resolution.
         *
         * @param game                 the current game instance
         * @param combat               the host combat view
         * @param effectView           the attached combat effect view
         * @param victimId             UUID of the damaged combatant
         * @param totalDamage          total unprevented damage applied to {@code victimId}
         * @param opposingStrikeDamage unprevented non-environmental damage from the opposing minion's strike
         * @param fromHandStrike       {@code true} if any of the applied damage came from a hand strike
         */
        void accept(
                Game game,
                CombatView combat,
                CombatEffectView effectView,
                UUID victimId,
                int totalDamage,
                int opposingStrikeDamage,
                boolean fromHandStrike);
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
     * Returns the number of unconditional additional strikes granted by this combat effect.
     *
     * @return number of additional strikes granted (default {@code 0})
     */
    default int additionalStrikes() {
        return 0;
    }

    /**
     * Returns {@code true} if this combat effect grants a limited additional strike.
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
     * Returns {@code true} if aggravated damage specifically from the opposing minion's strike
     * (excluding environmental card/retainer damage) is treated as normal damage during mending
     * (e.g., {@code Adaptability [pro]}).
     *
     * @return {@code true} when opposing-strike aggravated damage is treated as normal
     */
    default boolean treatStrikeAggravatedAsNormal() {
        return false;
    }

    /**
     * Returns {@code true} if the subject takes no non-aggravated damage (true immunity, not
     * damage prevention — ignores even unpreventable normal damage; e.g., {@code Bloodform [VIC]}
     * per {@code [LSJ 20010627]}).
     *
     * @return {@code true} when the subject is immune to non-aggravated damage
     */
    default boolean immuneToNonAggravatedDamage() {
        return false;
    }

    /**
     * Returns {@code true} if the subject takes no aggravated damage (true immunity, not
     * damage prevention — ignores even unpreventable aggravated damage; e.g.,
     * {@code Ignore the Searing Flames [DAI]} {@code 100949} per {@code [LSJ 20010627]}).
     *
     * @return {@code true} when the subject is immune to aggravated damage
     */
    default boolean immuneToAggravatedDamage() {
        return false;
    }

    /**
     * Returns an optional base-strength override replacing the combatant's base strength before
     * additive modifiers are applied (e.g., {@code Torn Signpost [pot]=2 / [POT]=3} per
     * {@code [PIB 20130303] [LSJ 20100813]}).
     *
     * @return optional base strength override
     */
    default Optional<Integer> baseStrengthOverride() {
        return Optional.empty();
    }

    /**
     * Returns {@code true} if the subject is forbidden from playing strike cards from hand
     * (e.g., {@code Thoughts Betrayed [DOM]} {@code 101976} per {@code [ANK 20210928-2]}).
     *
     * @return {@code true} when playing strike cards is forbidden
     */
    default boolean strikeCardsForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if the subject is forbidden from canceling frenzy cards during this
     * combat (e.g., {@code Taming the Beast} {@code 101934}).
     *
     * @return {@code true} when canceling frenzy cards is forbidden
     */
    default boolean frenzyCancelForbidden() {
        return false;
    }

    /**
     * Returns {@code true} if this effect forbids the opposing combatant from playing grapple cards
     * in combat (e.g., {@code Immense Size} {@code 100958}).
     *
     * @return {@code true} when opposing grapple card plays are forbidden
     */
    default boolean forbidsGrappleCards() {
        return false;
    }

    /**
     * Returns {@code true} if a {@link CombatEffectDuration#ROUND} strike definition on this effect
     * may be chosen and resolved more than once during the same round (e.g., {@code Hunger of Marduk}
     * {@code 102227} per {@code [ANK 20220207]}).
     *
     * @return {@code true} when the strike definition is reusable across additional strike passes
     */
    default boolean reusableInRound() {
        return false;
    }

    /**
     * Returns {@code true} if {@link #pressGrants()} on a {@link CombatEffectDuration#COMBAT} effect
     * are only usable during the round in which the effect was played ({@code [TOM 19960521] [ANK 20180110]}).
     *
     * @return {@code true} when press grants expire after the round in which the effect was played
     */
    default boolean pressCurrentRoundOnly() {
        return false;
    }

    /**
     * Returns {@code true} if {@link #additionalStrikes()} / {@link #limitedAdditionalStrike()} on a
     * {@link CombatEffectDuration#COMBAT} effect apply only to the round in which the effect was played
     * (not re-granted in subsequent rounds; e.g., {@code Imposing Phantasm [CHI]} {@code 100962}).
     *
     * @return {@code true} when additional strikes are not re-applied on later rounds
     */
    default boolean additionalStrikeCurrentRoundOnly() {
        return false;
    }

    /**
     * Returns {@code true} if the opposing combatant's weapons inflict no damage on this effect's
     * subject across the entire combat (e.g., {@code Mayaparisatya [chi]} {@code 101188}).
     *
     * @return {@code true} when opposing weapon damage is suppressed for the combat
     */
    default boolean opposingWeaponsNoDamage() {
        return false;
    }

    /**
     * Returns {@code true} if retainers attached to the opposing combatant lose their abilities
     * for the duration of this combat (e.g., {@code Olid Loa} {@code 101319}).
     *
     * @return {@code true} when opposing retainers are suppressed
     */
    default boolean opposingRetainersSuppressed() {
        return false;
    }

    /**
     * Returns {@code true} if this combat effect definition should be automatically attached to
     * combat at combat start when its {@link #usableSteps()} is empty and its defining card is
     * in play on a combatant. Set to {@code false} for conditionally-triggered combat effects
     * registered on equipment/permanent cards (e.g., {@code Meat Hook}'s close-range press).
     *
     * @return {@code true} when eligible for automatic combat-start attachment (default {@code true})
     */
    default boolean autoAttachInCombat() {
        return true;
    }

    /**
     * Returns an optional discipline effect level ({@link net.vekn.vtes.views.Attributes#EFFECT_LEVEL_INFERIOR}
     * or {@link net.vekn.vtes.views.Attributes#EFFECT_LEVEL_SUPERIOR}) required on an attached
     * permanent card for this combat effect to auto-attach at combat start.
     *
     * @return optional required effect level
     */
    default Optional<String> requiredEffectLevel() {
        return Optional.empty();
    }

    /**
     * Returns {@code true} if strikes and retainer damage have no effect on the subject and
     * non-retainer cards on the subject this round (e.g., {@code Eyes of Blades [AUS][CEL]} {@code 100681}).
     *
     * @return {@code true} when opposing strikes and retainer damage have no effect on the subject
     */
    default boolean strikesAndRetainersHaveNoEffect() {
        return false;
    }

    /**
     * Returns an additional damage bonus added to every damage source received by the subject
     * (e.g., {@code +1} from {@code Dam the Heart's River} {@code 100489}, applied across strikes,
     * retainers, press-step environmental damage, and post-combat damage).
     *
     * @return non-negative incoming damage bonus (default {@code 0})
     */
    default int incomingDamageBonus() {
        return 0;
    }

    /**
     * Returns an additional blood/life surcharge that the subject must pay to declare any strike
     * (e.g., {@code 1} from {@code Dam the Heart's River [QUI]} {@code 100489}).
     *
     * @return non-negative strike declaration blood/life surcharge (default {@code 0})
     */
    default int strikeDeclarationExtraCost() {
        return 0;
    }

    /**
     * Returns {@code true} if this effect allows its subject to optionally choose no strike
     * ({@link StrikeKind#NONE}) even when legal strikes exist (e.g., {@code Dam the Heart's River [QUI]}).
     *
     * @return {@code true} when optional {@link StrikeKind#NONE} is enabled
     */
    default boolean allowsOptionalNoStrike() {
        return false;
    }

    /**
     * Returns an extra separate aggravated damage packet amount added when the subject resolves a
     * strike with the gun identified by {@code TARGET_CARD} on this effect view (e.g., {@code 2}
     * for {@code Dragon's Breath Rounds} {@code 100580} per {@code [LSJ 20030419-2]} and
     * {@code [LSJ 20001127-2]}).
     *
     * @return non-negative separate aggravated damage bonus (default {@code 0})
     */
    default int ammoAggravatedBonus() {
        return 0;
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
     * Returns {@code true} if the subject's melee weapon strikes deal aggravated damage while this
     * effect is attached (scoped to {@code TARGET_CARD} if present on the effect view; e.g.,
     * {@code Baal's Bloody Talons}, {@code Blood Agony}).
     *
     * @return {@code true} when melee weapon strikes deal aggravated damage
     */
    default boolean aggravatedMeleeWeapon() {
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
     * Returns {@code true} if this strike effect may be declared when the acting combatant is
     * already committed to a melee weapon strike (e.g., {@code Blessed Blade}).
     *
     * @return {@code true} when usable with a committed melee weapon
     */
    default boolean allowsCommittedMeleeWeapon() {
        return false;
    }

    /**
     * Returns {@code true} if this strike effect may be declared when the acting combatant is
     * already committed to a ranged gun strike (e.g., {@code Projectile}).
     *
     * @return {@code true} when usable with a committed gun
     */
    default boolean allowsCommittedGun() {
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
     * Executes simultaneous pre-strike-resolution triggers at the start of normal strike resolution
     * before individual strikes mutate retainers or attachments (e.g., {@code Bestial Vengeance}
     * checking animal retainers per {@code [LSJ 20090616]}).
     *
     * @param game       the current game instance
     * @param combat     the host combat view
     * @param effectView the attached combat effect view
     */
    default void onBeforeStrikeResolve(Game game, CombatView combat, CombatEffectView effectView) {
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
     * Executes immediately after damage packets are queued for ANY strike resolution phase
     * (First Strike, normal pass-0 strikes plus retainer damage, or additional strikes) and
     * before entering {@link CombatStep#DAMAGE_RESOLUTION} (e.g., {@code Increased Strength},
     * {@code Inflict}, {@code King of the Mountain [FOR]}, {@code Glaser Rounds},
     * {@code Forearm Block}, {@code Gemini's Mirror [OBF]}).
     *
     * @param game       the current game instance
     * @param combat     the host combat view
     * @param effectView the attached combat effect view
     */
    default void onDamageQueued(Game game, CombatView combat, CombatEffectView effectView) {
    }

    /**
     * Executes at the start of each new combat round (Round 2+) AFTER round trackers have cleared
     * (e.g., {@code Octopod} {@code 101314} additional strikes, {@code Relentless Pursuit} {@code 101594}
     * hand-size bonus + refill draw).
     *
     * @param game       the current game instance
     * @param combat     the host combat view
     * @param effectView the attached combat effect view
     */
    default void onNewRoundStart(Game game, CombatView combat, CombatEffectView effectView) {
    }

    /**
     * Executes a callback after this effect prevents {@code preventedAmount} points of
     * {@code packet}.
     *
     * @param game            the current game instance
     * @param combat          the host combat view
     * @param effectView      the attached combat effect view
     * @param packet          the damage packet before prevention was applied
     * @param preventedAmount positive number of damage points prevented
     */
    default void onPreventedPacket(
            Game game, CombatView combat, CombatEffectView effectView, DamagePacket packet, int preventedAmount) {
    }

    /**
     * Executes a callback immediately after unprevented damage is applied to {@code victimId}
     * during damage resolution.
     *
     * @param game                 the current game instance
     * @param combat               the host combat view
     * @param effectView           the attached combat effect view
     * @param victimId             UUID of the damaged combatant
     * @param totalDamage          total unprevented damage applied to {@code victimId}
     * @param opposingStrikeDamage unprevented non-environmental damage from the opposing minion's strike
     * @param fromHandStrike       {@code true} if any of the applied damage came from a hand strike
     */
    default void onDamageInflicted(
            Game game,
            CombatView combat,
            CombatEffectView effectView,
            UUID victimId,
            int totalDamage,
            int opposingStrikeDamage,
            boolean fromHandStrike) {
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
        private boolean treatStrikeAggravatedAsNormal;
        private boolean immuneToNonAggravatedDamage;
        private boolean immuneToAggravatedDamage;
        private boolean forbidsGrappleCards;
        private boolean reusableInRound;
        private boolean pressCurrentRoundOnly;
        private boolean additionalStrikeCurrentRoundOnly;
        private boolean opposingWeaponsNoDamage;
        private boolean opposingRetainersSuppressed;
        private boolean strikesAndRetainersHaveNoEffect;
        private int incomingDamageBonus;
        private int strikeDeclarationExtraCost;
        private boolean allowsOptionalNoStrike;
        private int ammoAggravatedBonus;
        private boolean aggravatedHandDamage;
        private boolean aggravatedMeleeWeapon;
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
        private Integer baseStrengthOverride;
        private boolean strikeCardsForbidden;
        private boolean frenzyCancelForbidden;
        private FirstStrikeScope firstStrikeScope = FirstStrikeScope.NONE;
        private boolean endCombatAfterStrike;
        private boolean autoAttachInCombat = true;
        private String requiredEffectLevel;
        private boolean allowsCommittedMeleeWeapon;
        private boolean allowsCommittedGun;
        private final List<CostModifier> costModifiers = new ArrayList<>();
        private CombatEffectConsumer onAttachConsumer;
        private CombatEffectConsumer onRoundEndConsumer;
        private CombatEffectConsumer onCombatEndConsumer;
        private CombatEffectConsumer onBeforeStrikeResolveConsumer;
        private CombatEffectConsumer onStrikeResolveConsumer;
        private CombatEffectConsumer onDamageQueuedConsumer;
        private CombatEffectConsumer onNewRoundStartConsumer;
        private CombatEffectConsumer onPressStepConsumer;
        private PreventionCallback onPreventedPacketCallback;
        private DamageInflictedCallback onDamageInflictedCallback;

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
         * Configures whether this strike effect may be declared while committed to a melee weapon.
         *
         * @param allowsCommittedMeleeWeapon {@code true} to allow with a committed melee weapon
         * @return this builder
         */
        public Builder allowsCommittedMeleeWeapon(boolean allowsCommittedMeleeWeapon) {
            this.allowsCommittedMeleeWeapon = allowsCommittedMeleeWeapon;
            return this;
        }

        /**
         * Configures whether this strike effect may be declared while committed to a gun.
         *
         * @param allowsCommittedGun {@code true} to allow with a committed gun
         * @return this builder
         */
        public Builder allowsCommittedGun(boolean allowsCommittedGun) {
            this.allowsCommittedGun = allowsCommittedGun;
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
         * Appends an optional maneuver grant with the given direction and usage limit.
         *
         * @param grantId   maneuver grant identifier, must not be blank
         * @param direction allowed range direction, must not be null
         * @param usage     usage limit, must not be null
         * @return this builder
         */
        public Builder maneuver(String grantId, CombatRangeDirection direction, CombatGrantUsage usage) {
            return maneuverGrant(ManeuverGrant.of(grantId, direction, usage));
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
         * Appends an optional press grant with the given direction and usage limit.
         *
         * @param grantId   press grant identifier, must not be blank
         * @param direction allowed press direction, must not be null
         * @param usage     usage limit, must not be null
         * @return this builder
         */
        public Builder press(String grantId, PressDirection direction, CombatGrantUsage usage) {
            return pressGrant(PressGrant.of(grantId, direction, usage));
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
         * Configures whether aggravated damage from the opposing minion's strike (excluding
         * environmental damage) is treated as normal damage during mending.
         *
         * @param treatStrikeAggravatedAsNormal {@code true} to treat opposing-strike aggravated damage as normal
         * @return this builder
         */
        public Builder treatStrikeAggravatedAsNormal(boolean treatStrikeAggravatedAsNormal) {
            this.treatStrikeAggravatedAsNormal = treatStrikeAggravatedAsNormal;
            return this;
        }

        /**
         * Configures whether the subject is immune to non-aggravated damage (true immunity, not
         * damage prevention; e.g., {@code Bloodform [VIC]}).
         *
         * @param immuneToNonAggravatedDamage {@code true} for immunity to non-aggravated damage
         * @return this builder
         */
        public Builder immuneToNonAggravatedDamage(boolean immuneToNonAggravatedDamage) {
            this.immuneToNonAggravatedDamage = immuneToNonAggravatedDamage;
            return this;
        }

        /**
         * Configures whether the subject is immune to aggravated damage (true immunity, not
         * damage prevention; e.g., {@code Ignore the Searing Flames [DAI]} per {@code [LSJ 20010627]}).
         *
         * @param immuneToAggravatedDamage {@code true} for immunity to aggravated damage
         * @return this builder
         */
        public Builder immuneToAggravatedDamage(boolean immuneToAggravatedDamage) {
            this.immuneToAggravatedDamage = immuneToAggravatedDamage;
            return this;
        }

        /**
         * Configures whether the opposing combatant is forbidden from playing grapple cards while
         * this effect is attached (e.g., {@code Immense Size} {@code 100958}).
         *
         * @param forbidsGrappleCards {@code true} to forbid opposing grapple cards
         * @return this builder
         */
        public Builder forbidsGrappleCards(boolean forbidsGrappleCards) {
            this.forbidsGrappleCards = forbidsGrappleCards;
            return this;
        }

        /**
         * Configures whether a {@link CombatEffectDuration#ROUND} strike definition may be chosen
         * multiple times in the same round (e.g., {@code Hunger of Marduk} per {@code [ANK 20220207]}).
         *
         * @param reusableInRound {@code true} to allow reuse across strike passes in the round
         * @return this builder
         */
        public Builder reusableInRound(boolean reusableInRound) {
            this.reusableInRound = reusableInRound;
            return this;
        }

        /**
         * Restricts {@link #pressGrants()} on a {@link CombatEffectDuration#COMBAT} effect to the
         * round in which the effect was played ({@code [TOM 19960521] [ANK 20180110]}).
         *
         * @param pressCurrentRoundOnly {@code true} to restrict press grants to the played round
         * @return this builder
         */
        public Builder pressCurrentRoundOnly(boolean pressCurrentRoundOnly) {
            this.pressCurrentRoundOnly = pressCurrentRoundOnly;
            return this;
        }

        /**
         * Restricts {@link #additionalStrikes()} / {@link #limitedAdditionalStrike()} on a
         * {@link CombatEffectDuration#COMBAT} effect to the round in which the effect was played.
         *
         * @param additionalStrikeCurrentRoundOnly {@code true} to prevent re-granting on later rounds
         * @return this builder
         */
        public Builder additionalStrikeCurrentRoundOnly(boolean additionalStrikeCurrentRoundOnly) {
            this.additionalStrikeCurrentRoundOnly = additionalStrikeCurrentRoundOnly;
            return this;
        }

        /**
         * Configures whether this combat effect should be automatically attached at combat start
         * when {@link #usableSteps()} is empty. Set to {@code false} for conditionally-triggered
         * combat effects on equipment/permanents (e.g., {@code Meat Hook}'s close-range press).
         *
         * @param autoAttachInCombat {@code true} to auto-attach at combat start (default {@code true})
         * @return this builder
         */
        public Builder autoAttachInCombat(boolean autoAttachInCombat) {
            this.autoAttachInCombat = autoAttachInCombat;
            return this;
        }

        /**
         * Restricts automatic combat-start attachment on an attached permanent card to when its
         * persisted {@code EFFECT_LEVEL} matches {@code effectLevel}.
         *
         * @param effectLevel required effect level string, or {@code null} for any level
         * @return this builder
         */
        public Builder requiredEffectLevel(String effectLevel) {
            this.requiredEffectLevel = effectLevel;
            return this;
        }

        /**
         * Configures whether the opposing combatant's weapons inflict no damage on this effect's
         * subject across the entire combat (e.g., {@code Mayaparisatya [chi]} {@code 101188}).
         *
         * @param opposingWeaponsNoDamage {@code true} to suppress opposing weapon damage
         * @return this builder
         */
        public Builder opposingWeaponsNoDamage(boolean opposingWeaponsNoDamage) {
            this.opposingWeaponsNoDamage = opposingWeaponsNoDamage;
            return this;
        }

        /**
         * Configures whether retainers on the opposing combatant lose their abilities for the
         * duration of this combat (e.g., {@code Olid Loa} {@code 101319}).
         *
         * @param opposingRetainersSuppressed {@code true} to suppress opposing retainers
         * @return this builder
         */
        public Builder opposingRetainersSuppressed(boolean opposingRetainersSuppressed) {
            this.opposingRetainersSuppressed = opposingRetainersSuppressed;
            return this;
        }

        /**
         * Configures whether opposing strikes and retainer damage have no effect on the subject
         * and non-retainer cards on the subject while attached (e.g., {@code Eyes of Blades [AUS][CEL]}).
         *
         * @param strikesAndRetainersHaveNoEffect {@code true} to grant strike/retainer immunity
         * @return this builder
         */
        public Builder strikesAndRetainersHaveNoEffect(boolean strikesAndRetainersHaveNoEffect) {
            this.strikesAndRetainersHaveNoEffect = strikesAndRetainersHaveNoEffect;
            return this;
        }

        /**
         * Configures an additional incoming damage bonus added to every damage packet targeting
         * the subject (e.g., {@code +1} for {@code Dam the Heart's River}).
         *
         * @param incomingDamageBonus non-negative bonus
         * @return this builder
         */
        public Builder incomingDamageBonus(int incomingDamageBonus) {
            this.incomingDamageBonus = Math.max(0, incomingDamageBonus);
            return this;
        }

        /**
         * Configures an extra blood/life surcharge required whenever the subject declares a strike
         * (e.g., {@code 1} for {@code Dam the Heart's River [QUI]}).
         *
         * @param strikeDeclarationExtraCost non-negative surcharge
         * @return this builder
         */
        public Builder strikeDeclarationExtraCost(int strikeDeclarationExtraCost) {
            this.strikeDeclarationExtraCost = Math.max(0, strikeDeclarationExtraCost);
            return this;
        }

        /**
         * Configures whether the subject may optionally choose {@link StrikeKind#NONE}.
         *
         * @param allowsOptionalNoStrike {@code true} to permit optional no-strike
         * @return this builder
         */
        public Builder allowsOptionalNoStrike(boolean allowsOptionalNoStrike) {
            this.allowsOptionalNoStrike = allowsOptionalNoStrike;
            return this;
        }

        /**
         * Configures a separate aggravated damage packet bonus added to strikes made with the
         * gun stored on {@code TARGET_CARD} (e.g., {@code 2} for {@code Dragon's Breath Rounds}).
         *
         * @param ammoAggravatedBonus non-negative bonus
         * @return this builder
         */
        public Builder ammoAggravatedBonus(int ammoAggravatedBonus) {
            this.ammoAggravatedBonus = Math.max(0, ammoAggravatedBonus);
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
         * Configures whether the subject's melee weapon strikes deal aggravated damage while attached
         * (scoped to {@code TARGET_CARD} if present on the effect view).
         *
         * @param aggravatedMeleeWeapon {@code true} when melee weapon strikes deal aggravated damage
         * @return this builder
         */
        public Builder aggravatedMeleeWeapon(boolean aggravatedMeleeWeapon) {
            this.aggravatedMeleeWeapon = aggravatedMeleeWeapon;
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
         * Configures a base-strength override replacing the subject's base strength before additive
         * modifiers are applied (e.g., {@code Torn Signpost [pot]=2 / [POT]=3}).
         *
         * @param baseStrengthOverride non-negative base strength value
         * @return this builder
         */
        public Builder baseStrengthOverride(int baseStrengthOverride) {
            this.baseStrengthOverride = Math.max(0, baseStrengthOverride);
            return this;
        }

        /**
         * Configures whether playing strike cards from hand is forbidden for the subject
         * (e.g., {@code Thoughts Betrayed [DOM]} {@code 101976}).
         *
         * @param strikeCardsForbidden {@code true} to forbid strike cards
         * @return this builder
         */
        public Builder strikeCardsForbidden(boolean strikeCardsForbidden) {
            this.strikeCardsForbidden = strikeCardsForbidden;
            return this;
        }

        /**
         * Configures whether canceling frenzy cards is forbidden for the subject during this combat
         * (e.g., {@code Taming the Beast} {@code 101934}).
         *
         * @param frenzyCancelForbidden {@code true} to forbid frenzy cancellation
         * @return this builder
         */
        public Builder frenzyCancelForbidden(boolean frenzyCancelForbidden) {
            this.frenzyCancelForbidden = frenzyCancelForbidden;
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
         * Registers a callback invoked at the start of normal strike resolution before strikes
         * resolve (preserving simultaneous state such as retainers).
         *
         * @param consumer pre-strike-resolution callback, may be null
         * @return this builder
         */
        public Builder onBeforeStrikeResolve(CombatEffectConsumer consumer) {
            this.onBeforeStrikeResolveConsumer = consumer;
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
         * Registers a callback invoked immediately after strike/retainer damage packets are queued
         * (across First Strikes, normal strikes + retainer damage, and additional strikes) and
         * before entering {@link CombatStep#DAMAGE_RESOLUTION}.
         *
         * @param consumer damage-queued callback, may be null
         * @return this builder
         */
        public Builder onDamageQueued(CombatEffectConsumer consumer) {
            this.onDamageQueuedConsumer = consumer;
            return this;
        }

        /**
         * Registers a callback invoked at the start of each new combat round (Round 2+) after
         * round trackers have been cleared (e.g., {@code Octopod}, {@code Relentless Pursuit}).
         *
         * @param consumer new-round-start callback, may be null
         * @return this builder
         */
        public Builder onNewRoundStart(CombatEffectConsumer consumer) {
            this.onNewRoundStartConsumer = consumer;
            return this;
        }

        /**
         * Registers a callback invoked after this effect prevents damage from a specific
         * {@link DamagePacket}.
         *
         * @param callback prevention callback, may be null
         * @return this builder
         */
        public Builder onPreventedPacket(PreventionCallback callback) {
            this.onPreventedPacketCallback = callback;
            return this;
        }

        /**
         * Registers a callback invoked immediately after unprevented damage is applied to a
         * combatant during damage resolution.
         *
         * @param callback damage-inflicted callback, may be null
         * @return this builder
         */
        public Builder onDamageInflicted(DamageInflictedCallback callback) {
            this.onDamageInflictedCallback = callback;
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
            boolean builtTreatStrikeAggAsNormal = treatStrikeAggravatedAsNormal;
            boolean builtImmuneNonAgg = immuneToNonAggravatedDamage;
            boolean builtImmuneAgg = immuneToAggravatedDamage;
            boolean builtForbidsGrapple = forbidsGrappleCards;
            boolean builtReusableInRound = reusableInRound;
            boolean builtPressCurrentRoundOnly = pressCurrentRoundOnly;
            boolean builtAddStrikeCurrentRoundOnly = additionalStrikeCurrentRoundOnly;
            boolean builtOppWeaponsNoDamage = opposingWeaponsNoDamage;
            boolean builtOppRetainersSuppressed = opposingRetainersSuppressed;
            boolean builtStrikesRetainersNoEffect = strikesAndRetainersHaveNoEffect;
            int builtIncomingDamageBonus = incomingDamageBonus;
            int builtStrikeExtraCost = strikeDeclarationExtraCost;
            boolean builtAllowsOptionalNoStrike = allowsOptionalNoStrike;
            int builtAmmoAggBonus = ammoAggravatedBonus;
            boolean builtAggHandDamage = aggravatedHandDamage;
            boolean builtAggMeleeWeapon = aggravatedMeleeWeapon;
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
            Integer builtBaseStrengthOverride = baseStrengthOverride;
            boolean builtStrikeCardsForbidden = strikeCardsForbidden;
            boolean builtFrenzyCancelForbidden = frenzyCancelForbidden;
            FirstStrikeScope builtFirstStrikeScope = firstStrikeScope;
            boolean builtEndCombatAfterStrike = endCombatAfterStrike;
            boolean builtAutoAttachInCombat = autoAttachInCombat;
            Optional<String> builtRequiredEffectLevel = Optional.ofNullable(requiredEffectLevel);
            boolean builtAllowsCommittedMeleeWeapon = allowsCommittedMeleeWeapon;
            boolean builtAllowsCommittedGun = allowsCommittedGun;
            List<CostModifier> builtCostModifiers = List.copyOf(costModifiers);
            CombatEffectConsumer builtOnAttach = onAttachConsumer;
            CombatEffectConsumer builtOnRoundEnd = onRoundEndConsumer;
            CombatEffectConsumer builtOnCombatEnd = onCombatEndConsumer;
            CombatEffectConsumer builtOnBeforeStrikeResolve = onBeforeStrikeResolveConsumer;
            CombatEffectConsumer builtOnStrikeResolve = onStrikeResolveConsumer;
            CombatEffectConsumer builtOnDamageQueued = onDamageQueuedConsumer;
            CombatEffectConsumer builtOnNewRoundStart = onNewRoundStartConsumer;
            CombatEffectConsumer builtOnPressStep = onPressStepConsumer;
            PreventionCallback builtOnPreventedPacket = onPreventedPacketCallback;
            DamageInflictedCallback builtOnDamageInflicted = onDamageInflictedCallback;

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
                public boolean treatStrikeAggravatedAsNormal() {
                    return builtTreatStrikeAggAsNormal;
                }

                @Override
                public boolean immuneToNonAggravatedDamage() {
                    return builtImmuneNonAgg;
                }

                @Override
                public boolean immuneToAggravatedDamage() {
                    return builtImmuneAgg;
                }

                @Override
                public boolean forbidsGrappleCards() {
                    return builtForbidsGrapple;
                }

                @Override
                public boolean reusableInRound() {
                    return builtReusableInRound;
                }

                @Override
                public boolean pressCurrentRoundOnly() {
                    return builtPressCurrentRoundOnly;
                }

                @Override
                public boolean additionalStrikeCurrentRoundOnly() {
                    return builtAddStrikeCurrentRoundOnly;
                }

                @Override
                public boolean opposingWeaponsNoDamage() {
                    return builtOppWeaponsNoDamage;
                }

                @Override
                public boolean opposingRetainersSuppressed() {
                    return builtOppRetainersSuppressed;
                }

                @Override
                public boolean strikesAndRetainersHaveNoEffect() {
                    return builtStrikesRetainersNoEffect;
                }

                @Override
                public int incomingDamageBonus() {
                    return builtIncomingDamageBonus;
                }

                @Override
                public int strikeDeclarationExtraCost() {
                    return builtStrikeExtraCost;
                }

                @Override
                public boolean allowsOptionalNoStrike() {
                    return builtAllowsOptionalNoStrike;
                }

                @Override
                public int ammoAggravatedBonus() {
                    return builtAmmoAggBonus;
                }

                @Override
                public boolean aggravatedHandDamage() {
                    return builtAggHandDamage;
                }

                @Override
                public boolean aggravatedMeleeWeapon() {
                    return builtAggMeleeWeapon;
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
                public Optional<Integer> baseStrengthOverride() {
                    return Optional.ofNullable(builtBaseStrengthOverride);
                }

                @Override
                public boolean strikeCardsForbidden() {
                    return builtStrikeCardsForbidden;
                }

                @Override
                public boolean frenzyCancelForbidden() {
                    return builtFrenzyCancelForbidden;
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
                public boolean autoAttachInCombat() {
                    return builtAutoAttachInCombat;
                }

                @Override
                public Optional<String> requiredEffectLevel() {
                    return builtRequiredEffectLevel;
                }

                @Override
                public boolean allowsCommittedMeleeWeapon() {
                    return builtAllowsCommittedMeleeWeapon;
                }

                @Override
                public boolean allowsCommittedGun() {
                    return builtAllowsCommittedGun;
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
                public void onBeforeStrikeResolve(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnBeforeStrikeResolve != null) {
                        builtOnBeforeStrikeResolve.accept(game, combat, effectView);
                    }
                }

                @Override
                public void onStrikeResolve(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnStrikeResolve != null) {
                        builtOnStrikeResolve.accept(game, combat, effectView);
                    }
                }

                @Override
                public void onDamageQueued(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnDamageQueued != null) {
                        builtOnDamageQueued.accept(game, combat, effectView);
                    }
                }

                @Override
                public void onNewRoundStart(Game game, CombatView combat, CombatEffectView effectView) {
                    if (builtOnNewRoundStart != null) {
                        builtOnNewRoundStart.accept(game, combat, effectView);
                    }
                }

                @Override
                public void onPreventedPacket(
                        Game game,
                        CombatView combat,
                        CombatEffectView effectView,
                        DamagePacket packet,
                        int preventedAmount) {
                    if (builtOnPreventedPacket != null) {
                        builtOnPreventedPacket.accept(game, combat, effectView, packet, preventedAmount);
                    }
                }

                @Override
                public void onDamageInflicted(
                        Game game,
                        CombatView combat,
                        CombatEffectView effectView,
                        UUID victimId,
                        int totalDamage,
                        int opposingStrikeDamage,
                        boolean fromHandStrike) {
                    if (builtOnDamageInflicted != null) {
                        builtOnDamageInflicted.accept(
                                game, combat, effectView, victimId, totalDamage, opposingStrikeDamage, fromHandStrike);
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
