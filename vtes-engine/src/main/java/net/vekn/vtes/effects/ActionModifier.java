package net.vekn.vtes.effects;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.crypt.CryptCardsAmToAz;
import net.vekn.vtes.cards.crypt.CryptCardsD;
import net.vekn.vtes.cards.crypt.CryptCardsMaToMar;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.BloodBrotherCircle;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.*;

/**
 * Composable passive action, stealth, intercept, bleed, and blocking modifier interface attached
 * directly to {@link Card} definitions via
 * {@link net.vekn.vtes.cards.CardBuilder#actionModifier(ActionModifier)}.
 * <p>
 * Active modifiers on uncontested in-play entities (including merged advanced cards) are aggregated
 * dynamically by the static evaluation helpers on this interface, eliminating centralized card-ID
 * switches.
 */
public interface ActionModifier {

    /**
     * Checks whether {@code source} statically forbids {@code actingMinion} from performing
     * the action definition identified by {@code actionDefId} (used during usability checks
     * so prohibited actions such as Kyoko Shinsegawa's normal hunt are not offered).
     *
     * @param game         current game instance
     * @param source       uncontested in-play entity providing this modifier
     * @param actingMinion candidate acting minion view
     * @param actionDefId  game action / action definition identifier
     * @return optional human-readable prohibition reason if the action cannot be performed
     */
    default Optional<String> actionDefinitionProhibitionReason(
            Game game, View source, View actingMinion, String actionDefId) {
        return Optional.empty();
    }

    /**
     * Validates whether {@code source} forbids {@code actingMinion} from announcing {@code action}.
     *
     * @param game           current game instance
     * @param action         newly constructed action view
     * @param source         uncontested in-play entity providing this modifier
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return optional human-readable rejection reason if announcement is illegal
     */
    default Optional<String> validateActionAnnouncement(
            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
        return Optional.empty();
    }

    /**
     * Computes additional blood required from {@code actingMinion} to announce {@code action}
     * (paid upon announcement if the action card is not canceled as played; e.g., {@code Hazimel}).
     *
     * @param game           current game instance
     * @param action         newly constructed action view
     * @param source         uncontested in-play entity providing this modifier
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return non-negative extra blood cost to announce the action
     */
    default int announcementBloodCost(
            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
        return 0;
    }

    /**
     * Tests whether {@code actingMinion} skips locking when announcing {@code action}.
     *
     * @param game         current game instance
     * @param action       announced action view
     * @param source       uncontested in-play entity providing this modifier
     * @param actingMinion acting minion view
     * @return {@code true} if {@code actingMinion} does not lock
     */
    default boolean shouldSkipActorLock(Game game, ActionView action, View source, View actingMinion) {
        return false;
    }

    /**
     * Tests whether {@code blocker} skips locking when successfully blocking {@code action}.
     *
     * @param game    current game instance
     * @param action  blocked action view
     * @param source  uncontested in-play entity providing this modifier
     * @param blocker blocking minion view
     * @return {@code true} if {@code blocker} does not lock
     */
    default boolean shouldSkipBlockerLock(Game game, ActionView action, View source, View blocker) {
        return false;
    }

    /**
     * Tests whether {@code source} causes {@code action} to fail immediately upon announcement.
     *
     * @param game           current game instance
     * @param action         newly announced action view
     * @param source         uncontested in-play entity providing this modifier
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return {@code true} if the action fails immediately on announcement
     */
    default boolean failsOnAnnouncement(
            Game game, ActionView action, View source, View actingMinion, UUID actingPlayerId) {
        return false;
    }

    /**
     * Tests whether {@code source} forbids {@code candidateBlocker} from blocking {@code action}.
     *
     * @param game             current game instance
     * @param action           ongoing action view, may be null in direct checks
     * @param source           uncontested in-play entity providing this modifier
     * @param actor            acting minion view, may be null
     * @param candidateBlocker candidate blocking minion view
     * @return {@code true} if blocking is forbidden
     */
    default boolean isBlockingForbidden(
            Game game, ActionView action, View source, View actor, View candidateBlocker) {
        return false;
    }

    /**
     * Computes additional blood required from {@code blocker} to attempt to block {@code action}.
     *
     * @param game    current game instance
     * @param action  ongoing action view, may be null
     * @param source  uncontested in-play entity providing this modifier
     * @param actor   acting minion view, may be null
     * @param blocker candidate blocking vampire view
     * @return non-negative extra blood cost to attempt to block
     */
    default int blockAttemptBloodCost(
            Game game, ActionView action, View source, View actor, View blocker) {
        return 0;
    }

    /**
     * Computes intercept deltas caused by the acting side's special rules against {@code blocker}.
     *
     * @param game    current game instance
     * @param action  ongoing action view, may be null
     * @param source  uncontested in-play entity providing this modifier
     * @param actor   acting minion view
     * @param blocker blocking minion view
     * @return signed intercept delta
     */
    default int actorInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
        return 0;
    }

    /**
     * Computes intercept deltas caused by the blocking side's or target's special rules.
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param source  uncontested in-play entity providing this modifier
     * @param actor   acting minion view, may be null
     * @param blocker blocking minion view
     * @return signed intercept delta
     */
    default int blockerInterceptDelta(Game game, ActionView action, View source, View actor, View blocker) {
        return 0;
    }

    /**
     * Clamps {@code totalIntercept} for hard intercept caps (e.g., {@code Gaël Pilet}: max 1).
     *
     * @param game           current game instance
     * @param action         ongoing action view, may be null
     * @param source         uncontested in-play entity providing this modifier
     * @param blocker        blocking minion view
     * @param totalIntercept current computed non-negative intercept
     * @return clamped intercept value
     */
    default int clampBlockerIntercept(
            Game game, ActionView action, View source, View blocker, int totalIntercept) {
        return totalIntercept;
    }

    /**
     * Computes passive bleed deltas for {@code actingMinion} bleeding {@code targetPlayer}.
     *
     * @param game         current game instance
     * @param action       ongoing bleed action view
     * @param source       uncontested in-play entity providing this modifier
     * @param actingMinion acting minion view
     * @param targetPlayer bled Methuselah view
     * @return signed bleed delta
     */
    default int bleedDelta(
            Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
        return 0;
    }

    /**
     * Computes passive stealth deltas for {@code actingMinion} performing {@code action}.
     *
     * @param game         current game instance
     * @param action       ongoing action view
     * @param source       uncontested in-play entity providing this modifier
     * @param actingMinion acting minion view
     * @return signed stealth delta
     */
    default int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
        return 0;
    }

    /**
     * Returns signed passive hunt blood-gain delta for {@code actingMinion} performing a hunt.
     *
     * @param game         current game instance
     * @param action       ongoing hunt action view
     * @param source       uncontested in-play entity providing this modifier
     * @param actingMinion acting minion view
     * @return signed hunt delta
     */
    default int huntDelta(Game game, ActionView action, View source, View actingMinion) {
        return 0;
    }

    /**
     * Returns additional blood-or-life cost required from {@code candidateBlocker} (vampire blood
     * or ally life) to attempt to block {@code action}.
     *
     * @param game             current game instance
     * @param action           ongoing action view, may be null
     * @param source           uncontested in-play entity providing this modifier
     * @param actor            acting minion view, may be null
     * @param candidateBlocker candidate blocking minion view
     * @return non-negative extra blood-or-life cost
     */
    default int blockAttemptBloodOrLifeCost(
            Game game, ActionView action, View source, View actor, View candidateBlocker) {
        return 0;
    }

    /**
     * Returns number of top library cards the blocking minion's controller must burn to attempt to
     * block {@code action}.
     *
     * @param game             current game instance
     * @param action           ongoing action view, may be null
     * @param source           uncontested in-play entity providing this modifier
     * @param actor            acting minion view, may be null
     * @param candidateBlocker candidate blocking minion view
     * @return non-negative library cards to burn
     */
    default int blockAttemptLibraryBurnCost(
            Game game, ActionView action, View source, View actor, View candidateBlocker) {
        return 0;
    }

    // =========================================================================
    // Functional Static Factories
    // =========================================================================

    /**
     * Functional interface for stealth or hunt deltas on an ongoing action.
     */
    @FunctionalInterface
    interface ActionDeltaFn {
        /**
         * Computes a signed delta for {@code actingMinion} in {@code action}.
         *
         * @param game         current game instance
         * @param action       ongoing action view
         * @param source       active modifier source view
         * @param actingMinion acting minion view
         * @return signed delta
         */
        int apply(Game game, ActionView action, View source, View actingMinion);
    }

    /**
     * Functional interface for blocker-scoped integer deltas (e.g., intercept or block blood cost).
     */
    @FunctionalInterface
    interface BlockerDeltaFn {
        /**
         * Computes a signed delta for {@code candidateBlocker}.
         *
         * @param game             current game instance
         * @param action           ongoing action view
         * @param source           active modifier source view
         * @param actor            acting minion view
         * @param candidateBlocker candidate blocking minion view
         * @return signed delta
         */
        int apply(Game game, ActionView action, View source, View actor, View candidateBlocker);
    }

    /**
     * Functional interface for bleed deltas targeting a Methuselah.
     */
    @FunctionalInterface
    interface BleedDeltaFn {
        /**
         * Computes a signed bleed delta for {@code actingMinion} bleeding {@code targetPlayer}.
         *
         * @param game         current game instance
         * @param action       ongoing bleed action view
         * @param source       active modifier source view
         * @param actingMinion acting minion view
         * @param targetPlayer target Methuselah view, may be null
         * @return signed bleed delta
         */
        int apply(Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer);
    }

    /**
     * Functional interface for block-prohibition predicates.
     */
    @FunctionalInterface
    interface BlockPredicate {
        /**
         * Tests whether {@code candidateBlocker} is forbidden from blocking {@code action}.
         *
         * @param game             current game instance
         * @param action           ongoing action view
         * @param source           active modifier source view
         * @param actor            acting minion view
         * @param candidateBlocker candidate blocking minion view
         * @return {@code true} if blocking is forbidden
         */
        boolean test(Game game, ActionView action, View source, View actor, View candidateBlocker);
    }

    /**
     * Creates an {@link ActionModifier} contributing {@link #stealthDelta}.
     *
     * @param fn stealth delta function, must not be null
     * @return action modifier
     */
    static ActionModifier stealth(ActionDeltaFn fn) {
        Objects.requireNonNull(fn, "fn is null");
        return new ActionModifier() {
            @Override
            public int stealthDelta(Game game, ActionView action, View source, View actingMinion) {
                return fn.apply(game, action, source, actingMinion);
            }
        };
    }

    /**
     * Creates an {@link ActionModifier} contributing {@link #blockerInterceptDelta}.
     *
     * @param fn blocker intercept delta function, must not be null
     * @return action modifier
     */
    static ActionModifier blockerIntercept(BlockerDeltaFn fn) {
        Objects.requireNonNull(fn, "fn is null");
        return new ActionModifier() {
            @Override
            public int blockerInterceptDelta(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return fn.apply(game, action, source, actor, candidateBlocker);
            }
        };
    }

    /**
     * Creates an {@link ActionModifier} contributing {@link #bleedDelta}.
     *
     * @param fn bleed delta function, must not be null
     * @return action modifier
     */
    static ActionModifier bleed(BleedDeltaFn fn) {
        Objects.requireNonNull(fn, "fn is null");
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                return fn.apply(game, action, source, actingMinion, targetPlayer);
            }
        };
    }

    /**
     * Creates an {@link ActionModifier} forbidding blocks matching {@code predicate}.
     *
     * @param predicate block prohibition predicate, must not be null
     * @return action modifier
     */
    static ActionModifier forbidBlock(BlockPredicate predicate) {
        Objects.requireNonNull(predicate, "predicate is null");
        return new ActionModifier() {
            @Override
            public boolean isBlockingForbidden(
                    Game game, ActionView action, View source, View actor, View candidateBlocker) {
                return predicate.test(game, action, source, actor, candidateBlocker);
            }
        };
    }

    // =========================================================================
    // Static Aggregation Helpers
    // =========================================================================

    private static boolean isActiveModifierSource(Game game, View source) {
        if (!source.isActiveInPlay()
                || CardRequirements.isMinionSpecialAbilitiesSuppressed(game, source)) {
            return false;
        }
        boolean isNonLocationEquipment = source.optionalCard()
                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)) && !c.isLocation())
                .orElse(false);
        if (isNonLocationEquipment) {
            View host = source.attachedTo().orElse(null);
            if (host != null && host.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value()) {
                return false;
            }
        }
        Card sourceCard = source.optionalCard().orElse(null);
        if (sourceCard != null && "Retainer".equalsIgnoreCase(sourceCard.get(Card.TYPE))) {
            View host = source.attachedTo().orElse(null);
            if (host != null) {
                if (host.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()) {
                    return false;
                }
                if (!sourceCard.isRetainerTorporActive()
                        && host.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR) {
                    return false;
                }
            }
        }
        return true;
    }

    private static List<ActionModifier> modifiersOf(View source) {
        return ActiveModifiers.of(source, Card::actionModifiers);
    }

    /**
     * Checks whether any active uncontested in-play {@link ActionModifier} prohibits
     * {@code actingMinion} from performing the action definition {@code actionDefId}.
     *
     * @param game         current game instance
     * @param actingMinion candidate acting minion view
     * @param actionDefId  game action / action definition identifier
     * @return optional human-readable prohibition reason
     */
    static Optional<String> actionDefinitionProhibitionReason(
            Game game, View actingMinion, String actionDefId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        if (actingMinion.isContested() || actionDefId == null || actionDefId.isBlank()) {
            return Optional.empty();
        }
        // Shock Troops (101768): animated vampires cannot attempt bleeds or political actions,
        // and must hunt on the turn they were created.
        if (actingMinion.optionalBoolean(Attributes.SHOCK_TROOPS_VAMPIRE, false)) {
            if (net.vekn.vtes.effects.standard.StandardGameActions.BLEED.equals(actionDefId)) {
                return Optional.of("Shock Troops vampires cannot attempt bleeds");
            }
            var actionDef = game.actionDefinitions().findById(actionDefId).orElse(null);
            if (actionDef != null && (actionDef.actionKind() == ActionKind.BLEED
                    || actionDef.actionKind() == ActionKind.POLITICAL)) {
                return Optional.of("Shock Troops vampires cannot attempt bleeds or political actions");
            }
            int mustHuntTurn = actingMinion.optionalInteger(Attributes.SHOCK_TROOPS_MUST_HUNT_TURN, -1);
            if (mustHuntTurn >= 0
                    && mustHuntTurn == game.view().turnNumber()
                    && !actingMinion.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false)
                    && !net.vekn.vtes.effects.standard.StandardGameActions.HUNT.equals(actionDefId)
                    && (actionDef == null || actionDef.actionKind() != ActionKind.HUNT)) {
                return Optional.of("Shock Troops vampires must hunt on the turn they are created");
            }
        }
        // Cry Wolf (100475) [LSJ 20090226]: must attempt to enter combat if any ready target exists.
        if (!actingMinion.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false)
                && actingMinion.booleanValue(Attributes.CRY_WOLF_MUST_ENTER_COMBAT, false).value()
                && !"100475:enter_combat".equals(actionDefId)
                && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isAnyContested()
                && !v.id().equals(actingMinion.id())
                && net.vekn.vtes.cards.CardRequirements.isMinion().test(game, v)
                && !actingMinion.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))) {
            return Optional.of("Cry Wolf must enter combat with a minion controlled by another Methuselah");
        }
        // Lunatic Eruption (101132) [LSJ 20001127] [LSJ 20041103] [LSJ 20090226]:
        // Must enter combat with prey's minion unless hunting; >= 2 active copies deadlocks non-hunt actions.
        Optional<String> lunaticReason = lunaticEruptionProhibitionReason(
                game, actingMinion, actionDefId, game.actionDefinitions().findById(actionDefId).orElse(null));
        if (lunaticReason.isPresent()) {
            return lunaticReason;
        }
        // XTC-Laced Blood (102198) / Childe of the Revolution (102246): vampire must hunt this turn.
        if (!actingMinion.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false)
                && (actingMinion.optionalBoolean(Attributes.MANDATORY_HUNT_THIS_TURN, false)
                || actingMinion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, att)
                && att.booleanValue(Attributes.MANDATORY_HUNT_ATTACHED, false).value()))) {
            var actionDef = game.actionDefinitions().findById(actionDefId).orElse(null);
            if (!net.vekn.vtes.effects.standard.StandardGameActions.HUNT.equals(actionDefId)
                    && (actionDef == null || actionDef.actionKind() != ActionKind.HUNT)) {
                return Optional.of("This vampire must hunt");
            }
        }
        // Chain of Command (100316): commanded vampires must bleed.
        if (actingMinion.optionalString(Attributes.CHAIN_OF_COMMAND_GROUP).isPresent()) {
            var actionDef = game.actionDefinitions().findById(actionDefId).orElse(null);
            if (!net.vekn.vtes.effects.standard.StandardGameActions.BLEED.equals(actionDefId)
                    && (actionDef == null || actionDef.actionKind() != ActionKind.BLEED)) {
                return Optional.of("This vampire must bleed (Chain of Command)");
            }
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                Optional<String> rejection = mod.actionDefinitionProhibitionReason(
                        game, source, actingMinion, actionDefId);
                if (rejection.isPresent()) {
                    return rejection;
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Returns {@code true} if {@code actingMinion} currently has an active, uncontested,
     * non-suppressed {@code Undying Thirst} ({@code 102069}) attached, can legally commit
     * diablerie (honoring {@code [LSJ 20050324-2]} for {@code Humanitas} / blood-cursed /
     * diablerie prohibitions), and there is at least one vampire in torpor it can diablerize.
     *
     * @param game         current game instance
     * @param actingMinion candidate acting minion view
     * @return {@code true} when Undying Thirst restricts this vampire's actions to diablerie
     */
    static boolean hasActiveUndyingThirstRestriction(Game game, View actingMinion) {
        if (game == null || actingMinion == null || !actingMinion.isInPlay() || actingMinion.isContested()) {
            return false;
        }
        boolean hasUndyingThirst = actingMinion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "102069".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (!hasUndyingThirst) {
            return false;
        }
        if (!net.vekn.vtes.cards.CardRequirements.isVampire().test(game, actingMinion)
                || !net.vekn.vtes.cards.CardRequirements.isNotBloodCursed().test(game, actingMinion)) {
            return false;
        }
        boolean hasHumanitas = actingMinion.attachedViews().stream()
                .anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "100943".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
        if (hasHumanitas) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            if ("102069".equals(source.optionalString(Attributes.CARD_ID).orElse(null))) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                if (mod.actionDefinitionProhibitionReason(
                        game, source, actingMinion,
                        net.vekn.vtes.effects.standard.StandardGameActions.DIABLERIE).isPresent()) {
                    return false;
                }
            }
        }
        return net.vekn.vtes.effects.standard.StandardMinionLifecycleActions.hasEligibleDiablerieTargetInTorpor()
                .test(game, actingMinion);
    }

    /**
     * Validates whether any active uncontested in-play {@link ActionModifier} forbids
     * {@code actingMinion} from announcing {@code action}.
     *
     * @param game           current game instance
     * @param action         newly constructed action view
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return optional human-readable rejection reason
     */
    static Optional<String> validateActionAnnouncement(
            Game game, ActionView action, View actingMinion, UUID actingPlayerId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        Objects.requireNonNull(actingPlayerId, "actingPlayerId is null");
        if (actingMinion.isContested()) {
            return Optional.empty();
        }
        if (actingMinion.optionalBoolean(Attributes.SHOCK_TROOPS_VAMPIRE, false)) {
            if (action.actionKind() == ActionKind.BLEED || action.actionKind() == ActionKind.POLITICAL) {
                return Optional.of("Shock Troops vampires cannot attempt bleeds or political actions");
            }
            int mustHuntTurn = actingMinion.optionalInteger(Attributes.SHOCK_TROOPS_MUST_HUNT_TURN, -1);
            if (mustHuntTurn >= 0
                    && mustHuntTurn == game.view().turnNumber()
                    && !actingMinion.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false)
                    && action.actionKind() != ActionKind.HUNT) {
                return Optional.of("Shock Troops vampires must hunt on the turn they are created");
            }
        }
        if (!actingMinion.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false)
                && actingMinion.booleanValue(Attributes.CRY_WOLF_MUST_ENTER_COMBAT, false).value()
                && !"100475:enter_combat".equals(action.actionDefinitionId())
                && game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isAnyContested()
                && !v.id().equals(actingMinion.id())
                && net.vekn.vtes.cards.CardRequirements.isMinion().test(game, v)
                && !actingMinion.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))) {
            return Optional.of("Cry Wolf must enter combat with a minion controlled by another Methuselah");
        }
        Optional<String> lunaticAnnounceReason = lunaticEruptionProhibitionReason(
                game, actingMinion, action.actionDefinitionId(), action.definition());
        if (lunaticAnnounceReason.isPresent()) {
            return lunaticAnnounceReason;
        }
        if (!actingMinion.optionalBoolean(Attributes.ATTEMPTED_ACTION_THIS_TURN, false)
                && action.actionKind() != ActionKind.HUNT
                && (actingMinion.optionalBoolean(Attributes.MANDATORY_HUNT_THIS_TURN, false)
                || actingMinion.attachedViews().stream().anyMatch(att -> att.isInPlay()
                && !att.isAnyContested()
                && !CombatModifier.isPermanentSuppressed(game, att)
                && att.booleanValue(Attributes.MANDATORY_HUNT_ATTACHED, false).value()))) {
            return Optional.of("This vampire must hunt");
        }
        if (actingMinion.optionalString(Attributes.CHAIN_OF_COMMAND_GROUP).isPresent()
                && action.actionKind() != ActionKind.BLEED) {
            return Optional.of("This vampire must bleed (Chain of Command)");
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                Optional<String> rejection = mod.validateActionAnnouncement(
                        game, action, source, actingMinion, actingPlayerId);
                if (rejection.isPresent()) {
                    return rejection;
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Aggregates additional blood required from {@code actingMinion} to announce {@code action}
     * across all active uncontested in-play {@link ActionModifier}s (e.g., {@code Hazimel}).
     *
     * @param game           current game instance
     * @param action         newly constructed action view
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return non-negative total extra blood required to announce {@code action}
     */
    static int announcementBloodCost(
            Game game, ActionView action, View actingMinion, UUID actingPlayerId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        Objects.requireNonNull(actingPlayerId, "actingPlayerId is null");
        if (actingMinion.isContested()) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += Math.max(0, mod.announcementBloodCost(game, action, source, actingMinion, actingPlayerId));
            }
        }
        return total;
    }

    /**
     * Tests whether any active uncontested in-play {@link ActionModifier} lets {@code actingMinion}
     * skip locking when announcing {@code action}.
     *
     * @param game         current game instance
     * @param action       announced action view
     * @param actingMinion acting minion view
     * @return {@code true} if {@code actingMinion} does not lock
     */
    private static Optional<String> lunaticEruptionProhibitionReason(
            Game game, View actingMinion, String actionDefId,
            net.vekn.vtes.effects.definitions.ActionDefinition actionDef) {
        if (game == null || actingMinion == null
                || actingMinion.optionalBoolean(Attributes.ENTERED_COMBAT_THIS_TURN, false)) {
            return Optional.empty();
        }
        long activeCopies = actingMinion.attachedViews().stream()
                .filter(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !CombatModifier.isPermanentSuppressed(game, att)
                        && "101132".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        if (activeCopies == 0) {
            return Optional.empty();
        }
        boolean isHunt = net.vekn.vtes.effects.standard.StandardGameActions.HUNT.equals(actionDefId)
                || (actionDef != null && actionDef.actionKind() == ActionKind.HUNT);
        if (isHunt) {
            return Optional.empty();
        }
        net.vekn.vtes.views.PlayerView ctrl = actingMinion.optionalId(Attributes.CONTROLLER)
                .map(game.view()::player)
                .orElse(null);
        net.vekn.vtes.views.PlayerView prey = ctrl != null ? ctrl.prey() : null;
        if (prey == null || prey.isOusted()) {
            return Optional.empty();
        }
        boolean preyHasReadyMinion = game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isAnyContested()
                && net.vekn.vtes.cards.CardRequirements.isMinion().test(game, v)
                && prey.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)));
        if (!preyHasReadyMinion) {
            return Optional.empty();
        }
        if (activeCopies >= 2) {
            return Optional.of("Multiple Lunatic Eruption cards prevent non-hunt actions");
        }
        if (!"101132:enter_combat".equals(actionDefId)) {
            return Optional.of("Lunatic Eruption requires entering combat with a prey's minion first");
        }
        return Optional.empty();
    }

    static boolean shouldSkipActorLock(Game game, ActionView action, View actingMinion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        if (actingMinion.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                if (mod.shouldSkipActorLock(game, action, source, actingMinion)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether any active uncontested in-play {@link ActionModifier} lets {@code blocker} skip
     * locking when successfully blocking {@code action}.
     *
     * @param game    current game instance
     * @param action  blocked action view
     * @param blocker blocking minion view
     * @return {@code true} if {@code blocker} does not lock
     */
    static boolean shouldSkipBlockerLock(Game game, ActionView action, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(blocker, "blocker is null");
        if (blocker.isContested()) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                if (mod.shouldSkipBlockerLock(game, action, source, blocker)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether any active uncontested in-play {@link ActionModifier} causes {@code action} to
     * fail immediately upon announcement.
     *
     * @param game           current game instance
     * @param action         newly announced action view
     * @param actingMinion   acting minion view
     * @param actingPlayerId acting Methuselah UUID
     * @return {@code true} if the action fails immediately on announcement
     */
    static boolean failsOnAnnouncement(
            Game game, ActionView action, View actingMinion, UUID actingPlayerId) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        Objects.requireNonNull(actingPlayerId, "actingPlayerId is null");
        for (View source : game.views().toList()) {
            Region sourceRegion = source.optionalEnum(Attributes.REGION, Region.class, null);
            if (!isActiveModifierSource(game, source)
                    || sourceRegion == Region.TORPOR
                    || sourceRegion == Region.INCAPACITATED) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                if (mod.failsOnAnnouncement(game, action, source, actingMinion, actingPlayerId)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether any active uncontested in-play {@link ActionModifier} forbids {@code subject}
     * from playing reaction cards in the current game state.
     *
     * @param game    current game instance
     * @param subject candidate reacting minion view, may be null
     * @return {@code true} if reaction cards are forbidden for {@code subject}
     */
    static boolean isReactionCardForbidden(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                if (mod.isReactionCardForbidden(game, source, subject)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether any active uncontested in-play {@link ActionModifier} forbids
     * {@code candidateBlocker} from blocking {@code action}.
     *
     * @param game             current game instance
     * @param action           ongoing action view, may be null
     * @param actor            acting minion view, may be null
     * @param candidateBlocker candidate blocking minion view, may be null
     * @return {@code true} if blocking is forbidden
     */
    static boolean isBlockingForbidden(
            Game game, ActionView action, View actor, View candidateBlocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(candidateBlocker, "candidateBlocker is null");
        if (action != null && action.optionalBoolean(Attributes.ACTION_UNBLOCKABLE, false)) {
            return true;
        }
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                if (mod.isBlockingForbidden(game, action, source, actor, candidateBlocker)) {
                    return true;
                }
            }
        }
        if (action != null) {
            View actionSource = action.sourceCard().orElse(null);
            for (ActionModifier mod : actionCardModifiers(game, action, actionSource)) {
                if (mod.isBlockingForbidden(game, action, actionSource, actor, candidateBlocker)) {
                    return true;
                }
            }
        }
        // Trophy: Clan Respect (102028) & True Faith (102040): attached block prohibitions
        if (actor != null) {
            for (View att : actor.attachedViews()) {
                if (!att.isInPlay() || att.isAnyContested() || CombatModifier.isPermanentSuppressed(game, att)) {
                    continue;
                }
                String attCardId = att.optionalString(Attributes.CARD_ID).orElse(null);
                if ("102028".equals(attCardId)) {
                    String chosenClan = att.optionalString(Attributes.TROPHY_CLAN_RESPECT).orElse(null);
                    if (CardRequirements.isVampire().test(game, candidateBlocker)
                            && net.vekn.vtes.enums.Clan.fromName(chosenClan)
                            .map(c -> CardRequirements.hasClan(c).test(game, candidateBlocker))
                            .orElse(false)) {
                        return true;
                    }
                } else if ("102040".equals(attCardId)
                        && CardRequirements.isInfernal().test(game, candidateBlocker)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Tests whether {@code source} forbids {@code subject} from playing reaction cards in the
     * current game state (e.g., {@code Polaris Coach} during undirected or non-self-directed actions).
     *
     * @param game    current game instance
     * @param source  uncontested in-play entity providing this modifier
     * @param subject candidate reacting minion view
     * @return {@code true} if playing reaction cards is forbidden for {@code subject}
     */
    default boolean isReactionCardForbidden(Game game, View source, View subject) {
        return false;
    }

    /**
     * Sums additional blood required from {@code blocker} to attempt to block {@code action} from
     * all active uncontested in-play {@link ActionModifier}s.
     *
     * @param game    current game instance
     * @param action  ongoing action view, may be null
     * @param actor   acting minion view, may be null
     * @param blocker candidate blocking minion view, may be null
     * @return non-negative extra blood cost
     */
    static int blockAttemptBloodCost(
            Game game, ActionView action, View actor, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(blocker, "blocker is null");
        if (!CardRequirements.isVampire().test(game, blocker)) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += mod.blockAttemptBloodCost(game, action, source, actor, blocker);
            }
        }
        return total;
    }

    /**
     * Sums actor-side intercept deltas against {@code blocker} from all active uncontested in-play
     * {@link ActionModifier}s.
     *
     * @param game    current game instance
     * @param action  ongoing action view, may be null
     * @param actor   acting minion view, may be null
     * @param blocker blocking minion view, may be null
     * @return signed intercept delta
     */
    static int actorInterceptDelta(Game game, ActionView action, View actor, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actor, "actor is null");
        Objects.requireNonNull(blocker, "blocker is null");
        if (actor.isContested()) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += mod.actorInterceptDelta(game, action, source, actor, blocker);
            }
        }
        return total;
    }

    /**
     * Sums blocker-side and target-side intercept deltas from all active uncontested in-play
     * {@link ActionModifier}s.
     *
     * @param game    current game instance
     * @param action  ongoing action view
     * @param actor   acting minion view, may be null
     * @param blocker blocking minion view, may be null
     * @return signed intercept delta
     */
    static int blockerInterceptDelta(Game game, ActionView action, View actor, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(blocker, "blocker is null");
        if (blocker.isContested()) {
            return 0;
        }
        int total = 0;
        boolean dinActive = action.optionalBoolean(Attributes.DIN_OF_THE_DAMNED_ACTIVE, false);
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            if (dinActive && source.optionalCard().map(c -> {
                String ct = c.get(Card.TYPE);
                return ct != null && (ct.contains("Equipment") || ct.contains("Conviction"));
            }).orElse(false)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += mod.blockerInterceptDelta(game, action, source, actor, blocker);
            }
        }
        View actionSource = action.sourceCard().orElse(null);
        for (ActionModifier mod : actionCardModifiers(game, action, actionSource)) {
            total += mod.blockerInterceptDelta(game, action, actionSource, actor, blocker);
        }
        if (action.optionalId(CryptCardsMaToMar.MARCIANA_INTERCEPT_RECIPIENT)
                .map(blocker.id()::equals)
                .orElse(false)) {
            total += action.optionalInteger(CryptCardsMaToMar.MARCIANA_INTERCEPT_BONUS, 0);
        }
        if (action.optionalId(Attributes.OSKAR_INTERCEPT_RECIPIENT)
                .map(blocker.id()::equals)
                .orElse(false)) {
            total += action.optionalInteger(Attributes.OSKAR_INTERCEPT_BONUS, 0);
        }
        return total;
    }

    /**
     * Clamps {@code totalIntercept} across all active uncontested in-play {@link ActionModifier}s.
     *
     * @param game           current game instance
     * @param action         ongoing action view, may be null
     * @param blocker        blocking minion view, may be null
     * @param totalIntercept computed non-negative intercept before clamping
     * @return effective clamped intercept
     */
    static int clampBlockerIntercept(Game game, ActionView action, View blocker, int totalIntercept) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(blocker, "blocker is null");
        if (blocker.isContested()) {
            return totalIntercept;
        }
        int clamped = totalIntercept;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                clamped = mod.clampBlockerIntercept(game, action, source, blocker, clamped);
            }
        }
        return clamped;
    }

    /**
     * Sums passive bleed deltas for {@code actingMinion} bleeding {@code targetPlayer} from all
     * active uncontested in-play {@link ActionModifier}s.
     *
     * @param game         current game instance
     * @param action       ongoing bleed action view
     * @param actingMinion acting minion view, may be null
     * @param targetPlayer bled Methuselah view, may be null
     * @return signed cumulative bleed delta
     */
    static int bleedDelta(Game game, ActionView action, View actingMinion, PlayerView targetPlayer) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        if (targetPlayer == null) {
            return 0;
        }
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += mod.bleedDelta(game, action, source, actingMinion, targetPlayer);
            }
        }
        View actionSource = action.sourceCard().orElse(null);
        if (actionSource != null) {
            for (ActionModifier mod : actionCardModifiers(game, action, actionSource)) {
                total += mod.bleedDelta(game, action, actionSource, actingMinion, targetPlayer);
            }
        }
        // Annabelle Triabell (200103): turn-long +1 bleed for all Toreador (persists even if Annabelle leaves play)
        if (CardRequirements.isVampire().test(game, actingMinion)
                && CardRequirements.hasClan(Clan.TOREADOR).test(game, actingMinion)) {
            total += game.view().optionalInteger(CryptCardsAmToAz.ANNABELLE_TOREADOR_BLEED_TURN, 0);
        }
        return total;
    }

    /**
     * Collects read-only explanation lines for each non-zero passive bleed delta contributed by
     * {@link #bleedDelta(Game, ActionView, View, PlayerView)}.
     *
     * @param game         current game instance, must not be null
     * @param action       ongoing action view, must not be null
     * @param actingMinion acting minion view, must not be null
     * @param targetPlayer target Methuselah view, may be null
     * @return immutable list of human-readable bleed modifier explanation lines
     */
    static List<String> bleedDeltaExplanations(
            Game game, ActionView action, View actingMinion, PlayerView targetPlayer) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        if (targetPlayer == null) {
            return List.of();
        }
        List<String> explanations = new ArrayList<>();
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            int sourceTotal = 0;
            for (ActionModifier mod : modifiersOf(source)) {
                sourceTotal += mod.bleedDelta(game, action, source, actingMinion, targetPlayer);
            }
            if (sourceTotal != 0) {
                String name = source.optionalCard().map(Card::name).orElse("card effect");
                explanations.add((sourceTotal > 0 ? "+" : "") + sourceTotal + " bleed from " + name);
            }
        }
        View actionSource = action.sourceCard().orElse(null);
        if (actionSource != null) {
            int sourceTotal = 0;
            for (ActionModifier mod : actionCardModifiers(game, action, actionSource)) {
                sourceTotal += mod.bleedDelta(game, action, actionSource, actingMinion, targetPlayer);
            }
            if (sourceTotal != 0) {
                String name = actionSource.optionalCard().map(Card::name).orElse("action card");
                explanations.add((sourceTotal > 0 ? "+" : "") + sourceTotal + " bleed from " + name);
            }
        }
        if (CardRequirements.isVampire().test(game, actingMinion)
                && CardRequirements.hasClan(Clan.TOREADOR).test(game, actingMinion)) {
            int annabelle = game.view().optionalInteger(CryptCardsAmToAz.ANNABELLE_TOREADOR_BLEED_TURN, 0);
            if (annabelle != 0) {
                explanations.add((annabelle > 0 ? "+" : "") + annabelle + " bleed from Annabelle Triabell");
            }
        }
        return List.copyOf(explanations);
    }

    /**
     * Sums passive stealth deltas for {@code actingMinion} performing {@code action} from all
     * active uncontested in-play {@link ActionModifier}s.
     *
     * @param game         current game instance
     * @param action       ongoing action view
     * @param actingMinion acting minion view, may be null
     * @return signed cumulative stealth delta
     */
    static int stealthDelta(Game game, ActionView action, View actingMinion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += mod.stealthDelta(game, action, source, actingMinion);
            }
        }
        View actionSource = action.sourceCard().orElse(null);
        if (actionSource != null) {
            for (ActionModifier mod : actionCardModifiers(game, action, actionSource)) {
                total += mod.stealthDelta(game, action, actionSource, actingMinion);
            }
        }
        // Dr. Morrow, The Skindoctor (200381): graft counters on an ally impose -1 stealth (persists on ally)
        if (CardRequirements.isAlly().test(game, actingMinion)
                && actingMinion.optionalInteger(CryptCardsD.GRAFT_COUNTERS, 0) > 0) {
            total -= 1;
        }
        // Shock Troops (101768): animated vampires get -1 stealth on all actions
        if (actingMinion.optionalBoolean(Attributes.SHOCK_TROOPS_VAMPIRE, false)) {
            total -= 1;
        }
        // Sunset Strip, Hollywood (101904): +1 stealth on hunts for all vampires until next unlock phase
        if (action.actionKind() == ActionKind.HUNT
                && CardRequirements.isVampire().test(game, actingMinion)) {
            total += game.view().optionalInteger(Attributes.SUNSET_STRIP_HUNT_STEALTH, 0);
        }
        return total;
    }

    /**
     * Sums passive hunt blood-gain deltas for {@code actingMinion} performing {@code action} from
     * all active uncontested in-play {@link ActionModifier}s.
     *
     * @param game         current game instance
     * @param action       ongoing hunt action view
     * @param actingMinion acting minion view, may be null
     * @return signed cumulative hunt delta
     */
    static int huntDelta(Game game, ActionView action, View actingMinion) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(action, "action is null");
        Objects.requireNonNull(actingMinion, "actingMinion is null");
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += mod.huntDelta(game, action, source, actingMinion);
            }
        }
        return total;
    }

    /**
     * Sums additional blood-or-life cost required from {@code blocker} to attempt to block
     * {@code action} from all active uncontested in-play {@link ActionModifier}s.
     *
     * @param game    current game instance
     * @param action  ongoing action view, may be null
     * @param actor   acting minion view, may be null
     * @param blocker candidate blocking minion view, may be null
     * @return non-negative extra blood-or-life cost
     */
    static int blockAttemptBloodOrLifeCost(
            Game game, ActionView action, View actor, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(blocker, "blocker is null");
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += mod.blockAttemptBloodOrLifeCost(game, action, source, actor, blocker);
            }
        }
        return total;
    }

    /**
     * Sums top library cards the blocking minion's controller must burn to attempt to block
     * {@code action} from all active uncontested in-play {@link ActionModifier}s.
     *
     * @param game    current game instance
     * @param action  ongoing action view, may be null
     * @param actor   acting minion view, may be null
     * @param blocker candidate blocking minion view, may be null
     * @return non-negative library cards to burn
     */
    static int blockAttemptLibraryBurnCost(
            Game game, ActionView action, View actor, View blocker) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(blocker, "blocker is null");
        int total = 0;
        for (View source : game.views().toList()) {
            if (!isActiveModifierSource(game, source)) {
                continue;
            }
            for (ActionModifier mod : modifiersOf(source)) {
                total += mod.blockAttemptLibraryBurnCost(game, action, source, actor, blocker);
            }
        }
        return total;
    }

    private static List<ActionModifier> actionCardModifiers(Game game, ActionView action, View actionSource) {
        if (actionSource != null && actionSource.isInPlay()) {
            return List.of();
        }
        Card actionCard = actionSource != null
                ? actionSource.optionalCard().orElse(null)
                : action.optionalCardId().map(game.cards()::byId).orElse(null);
        return actionCard != null ? actionCard.actionModifiers() : List.of();
    }

    // =========================================================================
    // Shared Action-Inspection Utilities
    // =========================================================================

    /**
     * Tests whether {@code minion} is a ready uncontested wildcard Blood Brother circle member
     * ({@link Attributes#WILDCARD_BLOOD_BROTHER_CIRCLE}).
     *
     * @param minion minion view, may be null
     * @return {@code true} if {@code minion} counts as a member of any Blood Brother circle
     */
    static boolean isWildcardBloodBrotherCircle(View minion) {
        return minion != null
                && !minion.isAnyContested()
                && minion.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && minion.booleanValue(Attributes.WILDCARD_BLOOD_BROTHER_CIRCLE, false).value();
    }

    /**
     * Tests whether {@code a} and {@code b} count as members of the same Blood Brother circle
     * when playing cards requiring Sanguinus {@code [san]}, honoring wildcard circle abilities
     * such as {@code Angelo} ({@code 200094}) and {@code New Blood} ({@code 201052}) circle
     * assignments (including unique circles of one per {@code [ANK 20211113]}).
     *
     * @param a first minion view, may be null
     * @param b second minion view, may be null
     * @return {@code true} if both share a circle or either is a wildcard circle member
     */
    static boolean sameBloodBrotherCircleForSanguinus(View a, View b) {
        if (a == null || b == null) {
            return false;
        }
        if (a.id().equals(b.id())) {
            return true;
        }
        if (isWildcardBloodBrotherCircle(a) || isWildcardBloodBrotherCircle(b)) {
            return true;
        }
        String circleA = explicitBloodBrotherCircle(a);
        String circleB = explicitBloodBrotherCircle(b);
        String prefix = BloodBrotherCircle.UNIQUE_CIRCLE_PREFIX;
        if (circleA != null && circleA.regionMatches(true, 0, prefix, 0, prefix.length())) {
            if (circleA.substring(prefix.length()).trim().equalsIgnoreCase(b.id().toString())) {
                return true;
            }
        }
        if (circleB != null && circleB.regionMatches(true, 0, prefix, 0, prefix.length())) {
            if (circleB.substring(prefix.length()).trim().equalsIgnoreCase(a.id().toString())) {
                return true;
            }
        }
        if (circleA != null && circleB != null) {
            return circleA.equalsIgnoreCase(circleB);
        }
        // [LSJ 20020609]: Vampires without a circle designation are each in their own unique
        // circle of one and do not share a circle based on crypt group.
        return false;
    }

    private static String explicitBloodBrotherCircle(View v) {
        String raw = v.optionalString(Attributes.NEW_BLOOD_CIRCLE)
                .filter(s -> !s.isBlank())
                .or(() -> v.optionalString(Card.SUBTYPE).filter(s -> !s.isBlank()))
                .orElse(null);
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        if (BloodBrotherCircle.UNIQUE_TOKEN.equalsIgnoreCase(trimmed)) {
            return BloodBrotherCircle.UNIQUE_CIRCLE_PREFIX + v.id();
        }
        return BloodBrotherCircle.normalize(trimmed);
    }

    /**
     * Tests whether {@code action} is an employ-retainer action.
     *
     * @param game   current game instance
     * @param action action view
     * @return {@code true} if {@code action} employs a retainer
     */
    static boolean isEmployRetainerAction(Game game, ActionView action) {
        if (action.actionKind() == ActionKind.EMPLOY) {
            return true;
        }
        return action.sourceCard().flatMap(View::optionalCard)
                .or(() -> action.optionalCardId().map(game.cards()::byId))
                .map(c -> "Retainer".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Tests whether {@code action} is a recruit-ally action.
     *
     * @param game   current game instance
     * @param action action view
     * @return {@code true} if {@code action} recruits an ally
     */
    static boolean isRecruitAllyAction(Game game, ActionView action) {
        if (action.actionKind() == ActionKind.RECRUIT) {
            return true;
        }
        return action.sourceCard()
                .filter(v -> !v.isInPlay())
                .flatMap(View::optionalCard)
                .map(Card::isAlly)
                .orElse(false);
    }

    /**
     * Tests whether {@code action} is a recruit-ally or employ-retainer action.
     *
     * @param game   current game instance
     * @param action action view
     * @return {@code true} if {@code action} recruits an ally or employs a retainer
     */
    static boolean isRecruitOrEmployAction(Game game, ActionView action) {
        return isRecruitAllyAction(game, action) || isEmployRetainerAction(game, action);
    }

    /**
     * Tests whether {@code action} is an equip action (either explicitly typed as
     * {@link ActionKind#EQUIP} or played from an Equipment library card).
     *
     * @param game   current game instance
     * @param action action view
     * @return {@code true} if {@code action} equips an equipment card
     */
    static boolean isEquipAction(Game game, ActionView action) {
        if (action.actionKind() == ActionKind.EQUIP) {
            return true;
        }
        return action.sourceCard().flatMap(View::optionalCard)
                .or(() -> action.optionalCardId().map(game.cards()::byId))
                .map(c -> "Equipment".equalsIgnoreCase(c.get(Card.TYPE)))
                .orElse(false);
    }

    /**
     * Resolves the targeted Methuselah UUID of a directed {@code action} (player, minion
     * controller, or card controller).
     *
     * @param action directed action view
     * @return targeted Methuselah UUID, or {@code null} if none
     */
    static UUID resolveDirectedTargetPlayerId(ActionView action) {
        return action.targetPlayerId()
                .or(() -> action.targetMinion().flatMap(t -> t.optionalId(Attributes.CONTROLLER)))
                .or(() -> action.targetCard().flatMap(t -> t.optionalId(Attributes.CONTROLLER)))
                .orElse(null);
    }

    /**
     * Tests whether {@code action} requires {@code disciplineKey} (either via chosen/used action
     * disciplines or the source card's printed disciplines).
     *
     * @param game          current game instance
     * @param action        action view
     * @param disciplineKey discipline attribute key (e.g. {@code "ser"})
     * @return {@code true} if {@code action} requires {@code disciplineKey}
     */
    static boolean actionRequiresDiscipline(Game game, ActionView action, String disciplineKey) {
        String used = action.optionalString(Attributes.ACTION_DISCIPLINES_USED).orElse("");
        if (!used.isBlank()) {
            for (String token : used.split(",")) {
                if (disciplineKey.equalsIgnoreCase(token.trim())) {
                    return true;
                }
            }
            return false;
        }
        return actionCardRequiresDiscipline(game, action, disciplineKey);
    }

    /**
     * Tests whether {@code action}'s source card requires {@code disciplineKey}.
     *
     * @param game          current game instance
     * @param action        action view
     * @param disciplineKey discipline attribute key (e.g. {@code "ani"})
     * @return {@code true} if the source card requires {@code disciplineKey}
     */
    static boolean actionCardRequiresDiscipline(Game game, ActionView action, String disciplineKey) {
        List<String> chosenDiscs = action.effectDisciplines();
        if (!chosenDiscs.isEmpty()) {
            String targetDisc = disciplineKey.length() == 3
                    ? net.vekn.vtes.cards.DisciplineHelper.toDiscipline(disciplineKey)
                    : disciplineKey;
            return chosenDiscs.stream().anyMatch(d ->
                    disciplineKey.equalsIgnoreCase(d)
                            || targetDisc.equalsIgnoreCase(d)
                            || (d.length() == 3 && targetDisc.equalsIgnoreCase(
                            net.vekn.vtes.cards.DisciplineHelper.toDiscipline(d))));
        }
        return action.sourceCard().flatMap(View::optionalCard)
                .or(() -> action.optionalCardId().map(game.cards()::byId))
                .filter(c -> !c.isCrypt())
                .map(c -> c.get(disciplineKey) != null && !c.get(disciplineKey).isBlank())
                .orElse(false);
    }

    /**
     * Tests whether {@code playerId} controls at least one ready uncontested vampire of {@code clan}.
     *
     * @param game     current game instance
     * @param playerId Methuselah UUID
     * @param clan     clan name
     * @return {@code true} if a ready uncontested vampire of {@code clan} is controlled
     */
    static boolean controlsReadyClanVampire(Game game, UUID playerId, String clan) {
        net.vekn.vtes.enums.Clan parsed = net.vekn.vtes.enums.Clan.fromName(clan).orElse(null);
        if (parsed == null) {
            return false;
        }
        return game.views().anyMatch(v ->
                v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && !v.isAnyContested()
                        && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && CardRequirements.isVampire().test(game, v)
                        && CardRequirements.hasClan(parsed).test(game, v));
    }

    /**
     * Tests whether {@code playerId} controls at least one ready uncontested Sabbat vampire.
     *
     * @param game     current game instance
     * @param playerId Methuselah UUID
     * @return {@code true} if a ready uncontested Sabbat vampire is controlled
     */
    static boolean controlsReadySabbatVampire(Game game, UUID playerId) {
        return game.views().anyMatch(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                && !v.isContested()
                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.isVampire().test(game, v)
                && CardRequirements.hasSect(Sect.SABBAT).test(game, v));
    }

    /**
     * Tests whether {@code playerId} controls at least one in-play (ready or torpor) uncontested
     * Ventrue vampire.
     *
     * @param game     current game instance
     * @param playerId Methuselah UUID
     * @return {@code true} if an in-play uncontested Ventrue vampire is controlled
     */
    static boolean controlsInPlayVentrue(Game game, UUID playerId) {
        return game.views().anyMatch(v -> v.isInPlay()
                && !v.isContested()
                && playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                && CardRequirements.isVampire().test(game, v)
                && CardRequirements.hasClan(Clan.VENTRUE).test(game, v));
    }
}
