package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Centralized public facade for vampire special-text engine hooks (action modifiers, block
 * restrictions, combat passives, referendum modifiers, turn-phase hooks, and post-event triggers).
 * <p>
 * Delegates to domain-focused package-private helpers ({@link VampireActionRules},
 * {@link VampireCombatRules}, {@link VampireReferendumRules}, and
 * {@link VampireLifecycleRules}) so callers have a single stable entry point while keeping every
 * source file compact.
 */
public final class VampireSpecialRules {

    private VampireSpecialRules() {
    }

    // =========================================================================
    // Action Hooks (ActionView)
    // =========================================================================

    /**
     * Validates whether {@code actingMinion} is forbidden by a vampire special rule from
     * announcing {@code actionView}.
     *
     * @param game           current game instance
     * @param actionView     newly constructed action view
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return optional human-readable rejection reason if announcement is illegal
     */
    public static Optional<String> validateActionAnnouncement(
            Game game, ActionView actionView, View actingMinion, UUID actingPlayerId) {
        return VampireActionRules.validateActionAnnouncement(game, actionView, actingMinion, actingPlayerId);
    }

    /**
     * Tests whether {@code minion} counts as a member of any Blood Brother circle for Sanguinus
     * {@code [san]} cards ({@code Angelo} {@code 200094}).
     *
     * @param minion minion view, may be null
     * @return {@code true} if {@code minion} is a wildcard Blood Brother circle member
     */
    public static boolean isWildcardBloodBrotherCircle(View minion) {
        return VampireActionRules.isWildcardBloodBrotherCircle(minion);
    }

    /**
     * Tests whether {@code actingMinion} skips locking when announcing {@code action} (e.g.,
     * {@code Marlena} performing a recruit ally action).
     *
     * @param game         current game instance
     * @param action       announced action view
     * @param actingMinion acting minion view
     * @return {@code true} if {@code actingMinion} does not lock
     */
    public static boolean shouldSkipActorLock(Game game, ActionView action, View actingMinion) {
        return VampireActionRules.shouldSkipActorLock(game, action, actingMinion);
    }

    /**
     * Evaluates whether a vampire special rule causes {@code actionView} to fail immediately upon
     * announcement (e.g., {@code Evan Klein}'s coin flip).
     *
     * @param game           current game instance
     * @param actionView     newly announced action view
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return {@code true} if the action fails immediately on announcement
     */
    public static boolean failsOnAnnouncement(
            Game game, ActionView actionView, View actingMinion, UUID actingPlayerId) {
        return VampireActionRules.failsOnAnnouncement(game, actionView, actingMinion, actingPlayerId);
    }

    /**
     * Computes passive bleed deltas granted or imposed by in-play vampire special abilities for
     * {@code actingMinion} bleeding {@code targetPlayer}.
     *
     * @param game         current game instance
     * @param action       ongoing bleed action view
     * @param actingMinion acting minion view, may be null
     * @param targetPlayer bled Methuselah view, may be null
     * @return signed cumulative vampire bleed delta
     */
    public static int actionBleedDelta(
            Game game, ActionView action, View actingMinion, PlayerView targetPlayer) {
        return VampireActionRules.actionBleedDelta(game, action, actingMinion, targetPlayer);
    }

    /**
     * Computes passive stealth deltas granted by in-play vampire special abilities for
     * {@code actingMinion} performing {@code action}.
     *
     * @param game         current game instance
     * @param action       ongoing action view
     * @param actingMinion acting minion view, may be null
     * @return cumulative vampire stealth delta
     */
    public static int actionStealthDelta(Game game, ActionView action, View actingMinion) {
        return VampireActionRules.actionStealthDelta(game, action, actingMinion);
    }

    static boolean actionRequiresDiscipline(Game game, ActionView action, String disciplineKey) {
        return VampireActionRules.actionRequiresDiscipline(game, action, disciplineKey);
    }

    /**
     * Computes intercept deltas caused by the acting vampire's special rules against {@code blocker}.
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param actor   acting minion view, may be null
     * @param blocker blocking minion view, may be null
     * @return intercept delta from the acting vampire
     */
    public static int actorInterceptDelta(Game game, ActionView action, View actor, View blocker) {
        return VampireActionRules.actorInterceptDelta(game, action, actor, blocker);
    }

    /**
     * Computes intercept deltas caused by the blocking vampire's special rules against {@code actor}.
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param actor   acting minion view, may be null
     * @param blocker blocking minion view, may be null
     * @return intercept delta from the blocking vampire
     */
    public static int blockerInterceptDelta(Game game, ActionView action, View actor, View blocker) {
        return VampireActionRules.blockerInterceptDelta(game, action, actor, blocker);
    }

    /**
     * Tests whether a vampire special rule forbids {@code candidateBlocker} from blocking
     * {@code action}.
     *
     * @param game             current game instance
     * @param action           ongoing action view
     * @param actor            acting minion view, may be null
     * @param candidateBlocker candidate blocking minion view, may be null
     * @return {@code true} if blocking is forbidden
     */
    public static boolean isBlockingForbidden(
            Game game, ActionView action, View actor, View candidateBlocker) {
        return VampireActionRules.isBlockingForbidden(game, action, actor, candidateBlocker);
    }

    /**
     * Computes additional blood required from {@code blocker} to attempt to block {@code action}
     * due to vampire special rules (e.g., {@code Hafsa, The Watcher} and {@code Janet Langer}).
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param actor   acting minion view, may be null
     * @param blocker candidate blocking minion view, may be null
     * @return non-negative extra blood cost to attempt to block
     */
    public static int vampireBlockAttemptBloodCost(
            Game game, ActionView action, View actor, View blocker) {
        return VampireActionRules.vampireBlockAttemptBloodCost(game, action, actor, blocker);
    }

    /**
     * Fires vampire triggers immediately when {@code blocker} declares a block attempt on
     * {@code action}.
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param blocker blocking minion view
     */
    public static void onBlockAttempted(Game game, ActionView action, View blocker) {
        VampireActionRules.onBlockAttempted(game, action, blocker);
    }

    /**
     * Fires vampire triggers when a block attempt by {@code blockerId} fails before action
     * resolution.
     *
     * @param game      current game instance
     * @param action    ongoing action view
     * @param blockerId UUID of the minion whose block attempt failed, may be null
     */
    public static void onBlockFailed(Game game, ActionView action, UUID blockerId) {
        VampireActionRules.onBlockFailed(game, action, blockerId);
    }

    /**
     * Fires vampire triggers when {@code blocker} successfully blocks {@code action}, immediately
     * before block resolution / combat begins.
     *
     * @param game    current game instance
     * @param action  blocked action view
     * @param blocker blocking minion view, may be null
     */
    public static void onBlockSucceeded(Game game, ActionView action, View blocker) {
        VampireActionRules.onBlockSucceeded(game, action, blocker);
    }

    /**
     * Tests whether {@code blocker} skips locking when successfully blocking {@code action}.
     *
     * @param game    current game instance
     * @param action  blocked action view
     * @param blocker blocking minion view
     * @return {@code true} if {@code blocker} does not lock
     */
    public static boolean shouldSkipBlockerLock(Game game, ActionView action, View blocker) {
        return VampireActionRules.shouldSkipBlockerLock(game, action, blocker);
    }

    /**
     * Applies vampire triggers and costs when {@code action} resolves with
     * {@link net.vekn.vtes.enums.ActionOutcome#SUCCESSFUL}.
     *
     * @param game   current game instance
     * @param action resolved action view
     */
    public static void onActionSucceeded(Game game, ActionView action) {
        VampireActionRules.onActionSucceeded(game, action);
    }

    // =========================================================================
    // Combat Hooks (CombatView)
    // =========================================================================

    /**
     * Returns any temporary hand-size bonus granted to {@code combatant}'s controller while
     * {@code combatant} is in combat.
     *
     * @param game      current game instance
     * @param combatant acting or defending combatant view
     * @return hand-size bonus during combat ({@code >= 0})
     */
    public static int combatHandSizeBonus(Game game, View combatant) {
        return VampireCombatRules.combatHandSizeBonus(game, combatant);
    }

    /**
     * Tests whether {@code striker} has an innate conditional first-strike ability against
     * {@code opposing}.
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param striker  striking minion view, may be null
     * @param opposing opposing minion view, may be null
     * @return {@code true} if innate first strike applies
     */
    public static boolean hasInnateFirstStrike(Game game, CombatView combat, View striker, View opposing) {
        return VampireCombatRules.hasInnateFirstStrike(game, combat, striker, opposing);
    }

    /**
     * Returns extra hand-strike damage granted by {@code strikerId}'s vampire special text
     * (e.g., {@code Harry Reese}'s {@code +1} damage against non-mortal allies).
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param strikerId striking minion UUID
     * @return hand-strike damage delta
     */
    public static int handStrikeDamageBonus(Game game, CombatView combat, UUID strikerId) {
        return VampireCombatRules.handStrikeDamageBonus(game, combat, strikerId);
    }

    /**
     * Returns extra weapon-strike damage granted by {@code striker}'s vampire special text when
     * striking with {@code weapon}.
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return signed damage delta to apply to positive weapon damage packets
     */
    public static int weaponStrikeDamageBonus(
            Game game, CombatView combat, View striker, WeaponDefinition weapon) {
        return VampireCombatRules.weaponStrikeDamageBonus(game, combat, striker, weapon);
    }

    /**
     * Returns {@code true} if {@code striker}'s vampire special text makes strikes with
     * {@code weapon} undodgeable (e.g., {@code Elihu} {@code 200409} with melee weapons).
     *
     * @param game    current game instance
     * @param combat  active combat view
     * @param striker striking minion view
     * @param weapon  resolved weapon definition
     * @return {@code true} when this weapon strike cannot be dodged
     */
    public static boolean isWeaponStrikeUndodgeable(
            Game game, CombatView combat, View striker, WeaponDefinition weapon) {
        return VampireCombatRules.isWeaponStrikeUndodgeable(game, combat, striker, weapon);
    }

    /**
     * Returns extra strike damage granted by {@code striker}'s vampire special text when resolving
     * a non-weapon effect {@link StrikeDefinition} that inflicts positive damage (e.g.,
     * {@code Casino Reeds}'s {@code +1} damage with ranged strikes).
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param striker   striking minion view
     * @param strikeDef resolved strike definition
     * @return signed damage delta to apply to positive strike damage packets
     */
    public static int effectStrikeDamageBonus(
            Game game, CombatView combat, View striker, StrikeDefinition strikeDef) {
        return VampireCombatRules.effectStrikeDamageBonus(game, combat, striker, strikeDef);
    }

    /**
     * Returns the number of aggravated damage points inflicted on {@code target} in {@code combat}
     * that are converted to normal damage by {@code target}'s vampire special text (recording
     * per-combat usage state on {@code combat}).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param target   damaged minion view
     * @param aggTotal incoming aggravated damage total
     * @return points converted from aggravated to normal ({@code 0..aggTotal})
     */
    public static int aggravatedConvertedToNormal(Game game, CombatView combat, View target, int aggTotal) {
        return VampireCombatRules.aggravatedConvertedToNormal(game, combat, target, aggTotal);
    }

    /**
     * Tests whether {@code minionId}'s hand strikes deal aggravated damage due to vampire special
     * text (e.g., {@code Étienne Fauberge} in combat with a Baali or Ministry).
     *
     * @param game     current game instance
     * @param combat   active combat view
     * @param minionId striking minion UUID
     * @return {@code true} if hand strikes are aggravated
     */
    public static boolean isHandStrikeAggravated(Game game, CombatView combat, UUID minionId) {
        return VampireCombatRules.isHandStrikeAggravated(game, combat, minionId);
    }

    /**
     * Returns additional blood stolen by {@code striker} when resolving a blood-stealing strike
     * backed by {@code source} / {@code strikeId} ({@code Ardan Lane} {@code 200128}: {@code +1}
     * blood on {@code [tha]} blood-steal strikes).
     *
     * @param game     current game instance
     * @param striker  striking minion view
     * @param source   backing strike source view, may be null
     * @param strikeId strike definition identifier, may be null
     * @return non-negative extra blood stolen
     */
    public static int stealBloodStrikeBonus(Game game, View striker, View source, String strikeId) {
        return VampireCombatRules.stealBloodStrikeBonus(game, striker, source, strikeId);
    }

    /**
     * Tests whether {@code target} is immune to {@code packet} due to vampire special text
     * ({@code Helena (ADV)} {@code 200587} {@code [MERGED]} immune to damage from demons).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if damage is ignored completely
     */
    public static boolean isImmuneToDamage(Game game, CombatView combat, DamagePacket packet, View target) {
        return VampireCombatRules.isImmuneToDamage(game, combat, packet, target);
    }

    /**
     * Tests whether a normal damage packet inflicted on {@code target} is upgraded to aggravated
     * by vampire special text (e.g., {@code Selena} taking damage from a werewolf).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param packet incoming damage packet
     * @param target target minion view
     * @return {@code true} if damage should be upgraded to aggravated
     */
    public static boolean shouldUpgradeDamageToAggravated(
            Game game, CombatView combat, DamagePacket packet, View target) {
        return VampireCombatRules.shouldUpgradeDamageToAggravated(game, combat, packet, target);
    }

    /**
     * Applies post-combat vampire triggers after a combat closes.
     *
     * @param game                   current game instance
     * @param actingMinionId         acting combatant UUID
     * @param defendingMinionId      defending combatant UUID
     * @param marielPostCombatDamage whether {@code Mariel, Lady Thunder} ended this combat
     * @param amaranthResolved       whether {@code Amaranth} resolved during this combat
     */
    public static void onCombatEnded(
            Game game,
            UUID actingMinionId,
            UUID defendingMinionId,
            boolean marielPostCombatDamage,
            boolean amaranthResolved) {
        VampireCombatRules.onCombatEnded(game, actingMinionId, defendingMinionId, marielPostCombatDamage, amaranthResolved);
    }

    /**
     * Tests whether an animal retainer's abilities are currently suppressed by {@code Midget}
     * ({@code 200985}) acting or being in combat.
     *
     * @param game     current game instance
     * @param retainer candidate permanent view
     * @return {@code true} if {@code retainer} is an animal retainer suppressed by Midget
     */
    public static boolean isAnimalRetainerSuppressed(Game game, View retainer) {
        return VampireCombatRules.isAnimalRetainerSuppressed(game, retainer);
    }

    /**
     * Tracks consecutive-round hand damage inflicted by {@code Smallpox Griet} ({@code 201299}),
     * placing a pox counter on {@code target} whenever Smallpox inflicts hand damage in
     * consecutive rounds of a combat.
     *
     * @param game      current game instance
     * @param combat    active combat view
     * @param strikerId striking minion UUID
     * @param target    damaged opposing minion view
     */
    public static void onCombatHandDamageInflicted(
            Game game, CombatView combat, UUID strikerId, View target) {
        VampireCombatRules.onCombatHandDamageInflicted(game, combat, strikerId, target);
    }

    /**
     * Applies {@code Arianne, The Conqueror}'s ({@code 200133}) 1 post-combat damage after combat
     * fully ends (only when combat did not continue and no queued combat launched).
     *
     * @param game     current game instance
     * @param targetId opposing minion UUID, may be null
     */
    public static void applyAriannePostCombatDamage(Game game, UUID targetId) {
        VampireCombatRules.applyAriannePostCombatDamage(game, targetId);
    }

    // =========================================================================
    // Referendum Hooks (ReferendumView)
    // =========================================================================

    /**
     * Tests whether {@code minion} is forbidden from casting votes or ballots in {@code referendum}
     * by a vampire special rule.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot vote or cast ballots
     */
    public static boolean isMinionForbiddenFromVoting(Game game, ReferendumView referendum, View minion) {
        return VampireReferendumRules.isMinionForbiddenFromVoting(game, referendum, minion);
    }

    /**
     * Computes bonus votes granted to {@code minion} in {@code referendum} by vampire special rules.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     voting minion view
     * @return bonus vote count
     */
    public static int minionReferendumVoteBonus(Game game, ReferendumView referendum, View minion) {
        return VampireReferendumRules.minionReferendumVoteBonus(game, referendum, minion);
    }

    /**
     * Fires vampire reactions when any Methuselah burns The Edge for a vote during a referendum.
     *
     * @param game            current game instance
     * @param referendum      active referendum view
     * @param burningPlayerId Methuselah who burned The Edge
     */
    public static void onEdgeBurnedForVote(Game game, ReferendumView referendum, UUID burningPlayerId) {
        VampireReferendumRules.onEdgeBurnedForVote(game, referendum, burningPlayerId);
    }

    /**
     * Returns the ready, uncontested entity UUID of {@code Astrid Thomas} ({@code 200148}) if she
     * is in play and eligible to align Tremere votes at referendum tally.
     *
     * @param game current game instance
     * @return optional UUID of Astrid Thomas
     */
    public static Optional<UUID> findActiveAstridThomas(Game game) {
        return VampireReferendumRules.findActiveAstridThomas(game);
    }

    /**
     * Computes Methuselah-level bonus votes granted to {@code playerId} in {@code referendum} by
     * vampire special rules (e.g., {@code Ilyana Ravidovich}'s {@code +2} votes for her controller
     * in any Blood Hunt referendum called on her).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param playerId   Methuselah UUID
     * @return bonus vote count
     */
    public static int playerReferendumVoteBonus(Game game, ReferendumView referendum, UUID playerId) {
        return VampireReferendumRules.playerReferendumVoteBonus(game, referendum, playerId);
    }

    /**
     * Computes bonus votes in favor added to {@code referendum} by vampire special text (e.g.,
     * {@code Styles Margs}'s {@code +2} votes in favor on a Blood Hunt called on him).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @return non-negative extra votes in favor
     */
    public static int referendumExtraVotesFor(Game game, ReferendumView referendum) {
        return VampireReferendumRules.referendumExtraVotesFor(game, referendum);
    }

    /**
     * Computes bonus votes against added to {@code referendum} by vampire special text (e.g.,
     * {@code Enzo Giovanni (ADV)} ({@code 200426}) burning 1 blood for {@code +4} votes against).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @return non-negative extra votes against
     */
    public static int referendumExtraVotesAgainst(Game game, ReferendumView referendum) {
        return VampireReferendumRules.referendumExtraVotesAgainst(game, referendum);
    }

    /**
     * Captures ready uncontested {@code Donald Cargill} ({@code 200365}) entities whose controller's
     * predator called {@code referendum}, prior to referendum effects resolving (so Donald still
     * burns 1 blood even if the predator is ousted by the referendum).
     *
     * @param game       current game instance
     * @param referendum resolving referendum view
     * @return list of matching Donald Cargill entity UUIDs
     */
    public static List<UUID> findDonaldsForPredatorReferendum(Game game, ReferendumView referendum) {
        return VampireReferendumRules.findDonaldsForPredatorReferendum(game, referendum);
    }

    /**
     * Fires vampire triggers after a referendum is tallied and its effects have resolved
     * ({@code Carlak} blood gain per Methuselah casting 0 FOR and &gt;= 1 AGAINST, and
     * {@code Donald Cargill} burning 1 blood when a predator's referendum passes).
     *
     * @param game       current game instance
     * @param referendum resolved referendum view
     * @param outcome    resolved referendum outcome
     * @param wasTallied {@code true} if votes were tallied (not auto-passed or forced-failed)
     * @param donaldIds  pre-captured Donald Cargill UUIDs from {@link #findDonaldsForPredatorReferendum}
     */
    public static void onReferendumResolved(
            Game game,
            ReferendumView referendum,
            ReferendumOutcome outcome,
            boolean wasTallied,
            List<UUID> donaldIds) {
        VampireReferendumRules.onReferendumResolved(game, referendum, outcome, wasTallied, donaldIds);
    }

    /**
     * Applies vampire triggers when a referendum is cancelled or fails.
     *
     * @param game       current game instance
     * @param referendum resolved/cancelled referendum view
     */
    public static void onReferendumFailedOrCancelled(Game game, ReferendumView referendum) {
        VampireReferendumRules.onReferendumFailedOrCancelled(game, referendum);
    }

    // =========================================================================
    // Lifecycle, Event, Player & Phase Hooks
    // =========================================================================

    /**
     * Fires vampire reactions when an Investment master card enters play ({@code Alan Sovereign}
     * {@code 200040}: add 1 additional counter from the blood bank).
     *
     * @param game       current game instance
     * @param playedCard newly played Investment card view
     */
    public static void onInvestmentPlayed(Game game, View playedCard) {
        VampireLifecycleRules.onInvestmentPlayed(game, playedCard);
    }

    /**
     * Fires vampire reactions immediately after a {@link GameActionView} finishes evaluating
     * ({@code Jesse Menks} {@code 200698}, {@code Marcel de Breau} {@code 200909}, and
     * {@code Ira Rivers} {@code 200639}).
     *
     * @param game           current game instance
     * @param actionView     evaluated game action view
     * @param controllerView acting controller view
     */
    public static void onGameActionEvaluated(Game game, GameActionView actionView, View controllerView) {
        VampireLifecycleRules.onGameActionEvaluated(game, actionView, controllerView);
    }

    /**
     * Enforces vampire state-based invariants during {@code handleCheckGameState}.
     *
     * @param game current game instance
     */
    public static void onCheckGameState(Game game) {
        VampireLifecycleRules.onCheckGameState(game);
    }

    /**
     * Tests whether card replacement for {@code playerId} is currently delayed by an unlocked
     * {@code Hagar Stone} ({@code 200560}) during their turn, marking Hagar so replacement occurs
     * when he locks or the turn ends.
     *
     * @param game     current game instance
     * @param playerId Methuselah attempting to replace cards
     * @return {@code true} if replacement should be skipped until Hagar locks or turn ends
     */
    public static boolean shouldDelayCardReplacement(Game game, UUID playerId) {
        return VampireLifecycleRules.shouldDelayCardReplacement(game, playerId);
    }

    /**
     * Releases any delayed card replacements for {@code endingPlayerId} after their turn ends
     * ({@code Hagar Stone}).
     *
     * @param game           current game instance
     * @param endingPlayerId Methuselah whose turn just ended, may be null
     */
    public static void onEndOfTurn(Game game, UUID endingPlayerId) {
        VampireLifecycleRules.onEndOfTurn(game, endingPlayerId);
    }

    /**
     * Tests whether {@code card} is treated as a trifle by a ready uncontested vampire in play
     * ({@code Reiner Stoschka}: master discipline cards can be played as trifles).
     *
     * @param game     current game instance
     * @param playerId Methuselah playing the card
     * @param card     master card definition
     * @return {@code true} if treated as a trifle
     */
    public static boolean isCardTreatedAsTrifle(Game game, UUID playerId, Card card) {
        return VampireLifecycleRules.isCardTreatedAsTrifle(game, playerId, card);
    }

    /**
     * Computes the effective replacement draw cap for {@code player}, accounting for
     * {@code Nedal, The Careless} ({@code 201040}) delaying combat-card replacement until
     * controller's next unlock phase.
     *
     * @param game   current game instance
     * @param player Methuselah drawing to hand size
     * @return effective hand-size target for automatic card replacement
     */
    public static int effectiveReplacementHandSize(Game game, PlayerView player) {
        return VampireLifecycleRules.effectiveReplacementHandSize(game, player);
    }

    /**
     * Fires vampire hooks immediately after {@code player} draws or replaces a card:
     * {@code Slag} ({@code 201298}) referendum reveal, {@code Blackhorse Tanner} ({@code 200204})
     * once-per-turn bottom-and-redraw tracking, and {@code Yseult} ({@code 201492}) Melpominee
     * replacement extra-draw trigger.
     *
     * @param game   current game instance
     * @param player Methuselah who just drew a replacement card
     * @param drawn  the newly drawn replacement card view
     */
    public static void onCardReplaced(Game game, PlayerView player, CardView drawn) {
        VampireLifecycleRules.onCardReplaced(game, player, drawn, DrawContext.handSizeRefill());
    }

    /**
     * Fires vampire hooks immediately after {@code player} draws or replaces a card, carrying
     * the completed {@link DrawContext} (cause, replaced card, and playing minion).
     *
     * @param game    current game instance
     * @param player  Methuselah who just drew a card
     * @param drawn   the newly drawn card view
     * @param context draw context describing why the draw occurred, may be null
     */
    public static void onCardReplaced(Game game, PlayerView player, CardView drawn, DrawContext context) {
        VampireLifecycleRules.onCardReplaced(game, player, drawn, context);
    }

    /**
     * Fires vampire hooks immediately before {@code permanent} is burned and its in-play attributes
     * are reset ({@code Monty Coven} gaining Bishop/Priscus eligibility after burning a titled
     * vampire).
     *
     * @param game         current game instance
     * @param permanent    permanent being burned
     * @param targetRegion destination region ({@link Region#ASH_HEAP} or {@link Region#REMOVED})
     */
    public static void onPermanentBurning(Game game, View permanent, Region targetRegion) {
        VampireLifecycleRules.onPermanentBurning(game, permanent, targetRegion);
    }

    /**
     * Returns passive hand-size bonuses granted to {@code playerId} by ready uncontested vampires.
     *
     * @param game     current game instance
     * @param playerId Methuselah entity UUID
     * @return passive vampire hand-size bonus
     */
    public static int passiveHandSizeBonus(Game game, UUID playerId) {
        return VampireLifecycleRules.passiveHandSizeBonus(game, playerId);
    }

    /**
     * Tests whether {@code subject} is forbidden by its vampire text from using cards requiring
     * {@code disciplineKey}.
     *
     * @param game          current game instance, may be null
     * @param subject       minion view, may be null
     * @param disciplineKey full discipline key from {@link Disciplines}
     * @return {@code true} if {@code subject} cannot use cards requiring {@code disciplineKey}
     */
    public static boolean isDisciplineUsageForbidden(Game game, View subject, String disciplineKey) {
        return VampireLifecycleRules.isDisciplineUsageForbidden(game, subject, disciplineKey);
    }

    /**
     * Fires vampire hooks after {@code actor} gains {@code amount} blood from a hunt.
     *
     * @param game   current game instance
     * @param action hunt action view
     * @param actor  hunting minion view
     * @param amount blood gained from the hunt
     */
    public static void onHuntBloodGained(Game game, ActionView action, View actor, int amount) {
        VampireLifecycleRules.onHuntBloodGained(game, action, actor, amount);
    }

    /**
     * Tests whether {@code actor}'s controller controls a ready uncontested {@code Brunhilde (ADV)}
     * ({@code 200224}), reducing the Go Anarch blood cost to 0.
     *
     * @param game  current game instance
     * @param actor vampire considering or performing Go Anarch
     * @return {@code true} if Go Anarch costs 0 blood for {@code actor}
     */
    public static boolean hasFreeGoAnarch(Game game, View actor) {
        return VampireLifecycleRules.hasFreeGoAnarch(game, actor);
    }

    /**
     * Computes vampire-specific rescue blood-cost modifiers when {@code actor} rescues
     * {@code target} from torpor.
     *
     * @param game   current game instance
     * @param actor  rescuing vampire view, may be null
     * @param target rescued vampire view, may be null
     * @return signed rescue blood-cost delta
     */
    public static int rescueCostDelta(Game game, View actor, View target) {
        return VampireLifecycleRules.rescueCostDelta(game, actor, target);
    }

    /**
     * Fires vampire hooks when {@code diablerist} finishes diablerizing {@code victim}.
     *
     * @param game           current game instance
     * @param diablerist     diablerist vampire view
     * @param victim         victim vampire view
     * @param victimCapacity evaluated capacity of {@code victim}
     */
    public static void onDiablerieCompleted(Game game, View diablerist, View victim, int victimCapacity) {
        VampireLifecycleRules.onDiablerieCompleted(game, diablerist, victim, victimCapacity);
    }

    /**
     * Tests whether diablerizing {@code victim} prevents a Blood Hunt from being called.
     *
     * @param game       current game instance
     * @param diablerist diablerist vampire view
     * @param victim     victim vampire view
     * @return {@code true} if no Blood Hunt may be called
     */
    public static boolean forbidsBloodHuntOnVictim(Game game, View diablerist, View victim) {
        return VampireLifecycleRules.forbidsBloodHuntOnVictim(game, diablerist, victim);
    }

    /**
     * Tests whether a passed Blood Hunt referendum sends {@code diablerist} to torpor instead of
     * burning them ({@code Genina, The Red Poet} {@code 200504}).
     *
     * @param game       current game instance
     * @param diablerist diablerist targeted by the passed Blood Hunt
     * @return {@code true} if {@code diablerist} goes to torpor instead of being burned
     */
    public static boolean bloodHuntSendsToTorporInsteadOfBurn(Game game, View diablerist) {
        return VampireLifecycleRules.bloodHuntSendsToTorporInsteadOfBurn(game, diablerist);
    }

    /**
     * Fires vampire checks at the start of {@code activePlayer}'s unlock phase, immediately before
     * locked permanents unlock.
     *
     * @param game         current game instance
     * @param activePlayer active Methuselah view
     */
    public static void onUnlockPhaseBeforeUnlock(Game game, PlayerView activePlayer) {
        VampireLifecycleRules.onUnlockPhaseBeforeUnlock(game, activePlayer);
    }

    /**
     * Computes extra discard-phase actions granted to {@code activePlayer} by ready uncontested
     * vampires.
     *
     * @param game         current game instance
     * @param activePlayer active Methuselah view
     * @return extra discard-phase action count
     */
    public static int extraDiscardPhaseActions(Game game, PlayerView activePlayer) {
        return VampireLifecycleRules.extraDiscardPhaseActions(game, activePlayer);
    }

    /**
     * Clears end-of-turn temporary vampire state flags and restores temporary EOT hand-size bonuses.
     *
     * @param game current game instance
     */
    public static void onDiscardPhaseEndCleanup(Game game) {
        VampireLifecycleRules.onDiscardPhaseEndCleanup(game);
    }

    /**
     * Clamps {@code totalIntercept} for vampire-specific hard intercept caps
     * ({@code Gaël Pilet} {@code 200491}).
     *
     * @param game           current game instance
     * @param action         ongoing action view
     * @param blocker        blocking minion view, may be null
     * @param totalIntercept computed non-negative intercept before clamping
     * @return effective clamped intercept
     */
    public static int clampBlockerIntercept(Game game, ActionView action, View blocker, int totalIntercept) {
        return VampireActionRules.clampBlockerIntercept(game, action, blocker, totalIntercept);
    }

    /**
     * Fires vampire reactions when an action finishes unsuccessfully (blocked or failed),
     * such as {@code Donatien} ({@code 200367}) recording unsuccessful bleeders.
     *
     * @param game   current game instance
     * @param action unsuccessful action view
     */
    public static void onActionUnsuccessful(Game game, ActionView action) {
        VampireActionRules.onActionUnsuccessful(game, action);
    }

    /**
     * Tests whether {@code minion} is forbidden by a vampire special rule from casting votes or
     * ballots <em>against</em> {@code referendum}.
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate voting minion view
     * @return {@code true} if {@code minion} cannot cast votes or ballots against {@code referendum}
     */
    public static boolean isMinionForbiddenFromVotingAgainst(Game game, ReferendumView referendum, View minion) {
        return VampireReferendumRules.isMinionForbiddenFromVotingAgainst(game, referendum, minion);
    }

    /**
     * Computes bonus Priscus sub-referendum ballots granted to {@code minion} by vampire special
     * rules ({@code Gratiano} {@code 200534}).
     *
     * @param game       current game instance
     * @param referendum active referendum view
     * @param minion     candidate Priscus minion view
     * @return bonus ballot count
     */
    public static int minionReferendumBallotBonus(Game game, ReferendumView referendum, View minion) {
        return VampireReferendumRules.minionReferendumBallotBonus(game, referendum, minion);
    }

    /**
     * Fires vampire reactions whenever unprevented combat damage is recorded against {@code target}
     * in {@code combat} ({@code Franciscus} {@code 200477}: burned without going to torpor if
     * taking more than 3 damage during a single combat).
     *
     * @param game   current game instance
     * @param combat active combat view
     * @param target damaged combatant view
     * @param amount unprevented damage points recorded
     */
    public static void onCombatDamageInflicted(Game game, CombatView combat, View target, int amount) {
        VampireCombatRules.onCombatDamageInflicted(game, combat, target, amount);
    }

    /**
     * Tests whether {@code subject} may use strikes requiring Blood Sorcery ({@code [tha]}) during
     * the first round of combat even when the strike normally forbids first-round use
     * ({@code Al-Ashrad (ADV)} {@code 200036}, {@code Hector Trelane} {@code 200582}, or
     * {@code Shotgun Ritual} {@code 101770}).
     *
     * @param game    current game instance, may be null
     * @param subject striking minion view, may be null
     * @return {@code true} if round-1 Blood Sorcery strikes are allowed
     */
    public static boolean allowsFirstRoundBloodSorceryStrike(Game game, View subject) {
        return VampireCombatRules.allowsFirstRoundBloodSorceryStrike(game, subject);
    }
}
