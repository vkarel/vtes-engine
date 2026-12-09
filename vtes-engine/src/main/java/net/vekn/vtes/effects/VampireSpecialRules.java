package net.vekn.vtes.effects;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Centralized public facade for remaining vampire special-text engine hooks (action modifiers,
 * block restrictions, and turn-phase hooks).
 * <p>
 * Delegates to domain-focused package-private helpers ({@link VampireActionRules} and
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
    // Lifecycle, Event, Player & Phase Hooks
    // =========================================================================

    /**
     * Computes extra pool cost imposed when paying to continue contesting a unique permanent
     * ({@code Democritus} {@code 200335}).
     *
     * @param game          current game instance
     * @param contestedView contested permanent view being paid for
     * @return extra pool cost (non-negative)
     */
    public static int extraPermanentContestPoolCost(Game game, View contestedView) {
        return VampireLifecycleRules.extraPermanentContestPoolCost(game, contestedView);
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
     * Checks whether a vampire as-played rule cancels {@code actionView} immediately before the
     * cancel window opens (e.g. {@code Andrew Stuart} {@code 200086}).
     *
     * @param game       current game instance
     * @param actionView game action about to enter the cancel window
     * @return {@code true} if the action was cancelled immediately
     */
    public static boolean checkAsPlayedCancel(Game game, GameActionView actionView) {
        return VampireLifecycleRules.checkAsPlayedCancel(game, actionView);
    }
}
