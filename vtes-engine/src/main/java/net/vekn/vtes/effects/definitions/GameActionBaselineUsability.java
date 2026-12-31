package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

/**
 * Constructs baseline phase, window, impulse, timing, and domain-specific usability predicates
 * for a {@link GameActionConfig} (decomposed cleanly by {@link GameActionType}).
 */
final class GameActionBaselineUsability {

    private GameActionBaselineUsability() {
    }

    /**
     * Builds the baseline usability predicate for {@code config}, or {@code null} if no baseline
     * constraint applies.
     *
     * @param config resolved game action configuration
     * @return baseline usability predicate, or {@code null}
     */
    static BiPredicate<Game, View> build(GameActionConfig config) {
        GameActionType actionType = config.type();
        if (config.cancelWindow() && (actionType == GameActionType.COMBAT
                || actionType == GameActionType.MODIFIER
                || actionType == GameActionType.REACTION)) {
            return cancelWindowUsability(config);
        }
        return switch (actionType) {
            case MASTER -> masterUsability(config);
            case ACTION -> actionUsability(config);
            case MODIFIER -> modifierUsability(config);
            case REACTION -> reactionUsability(config);
            case COMBAT -> combatUsability(config);
            case EVENT -> eventUsability(config);
            case USE -> config.cancelWindow()
                    ? CardRequirements.allOf(
                    CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                    CardRequirements.hasPriority())
                    : null;
            default -> null;
        };
    }

    private static BiPredicate<Game, View> cancelWindowUsability(GameActionConfig config) {
        GameActionType actionType = config.type();
        String cardId = config.rawCardId();
        if (config.anyCancelSubject() && actionType == GameActionType.COMBAT) {
            return CardRequirements.allOf(
                    CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                    CardRequirements.hasPriority());
        }
        BiPredicate<Game, View> cancelBase = CardRequirements.allOf(
                CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                CardRequirements.hasPriority(),
                CardRequirements.isReady());
        if (actionType == GameActionType.COMBAT) {
            return cancelBase.and(CardRequirements.hasActiveCombat())
                    .and(config.nonCombatant()
                            ? CardRequirements.not(CardRequirements.isCombatant())
                            : CardRequirements.isCombatant());
        }
        if (actionType == GameActionType.MODIFIER && !config.reflexAction()) {
            ActionEffectDefinition effectDef = config.actionEffectDefinition();
            boolean nonActing = effectDef != null && effectDef.isUsableByNonActingMinion();
            cancelBase = cancelBase.and(CardRequirements.hasActiveAction())
                    .and(CardRequirements.isActingPlayer())
                    .and((game, subject) -> game == null
                            || !game.view().currentAction()
                            .map(ActionView::areActionModifiersForbidden)
                            .orElse(false))
                    .and(nonActing
                            ? CardRequirements.not(CardRequirements.isActingMinion())
                            : CardRequirements.isActingMinion());
            if (cardId != null && !cardId.isBlank()) {
                cancelBase = cancelBase.and((game, subject) -> !isModifierCardPlay(game, cardId)
                        || CardRequirements.notPlayedModifierInAction(cardId).test(game, subject));
            }
        } else if (actionType == GameActionType.REACTION && !config.reflexAction()) {
            cancelBase = cancelBase.and((game, subject) -> subject == null
                    || !isReactionCardPlay(game, cardId, actionType, false)
                    || (!TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_PLAY_REACTION_CARDS)
                    && !subject.booleanValue(Attributes.CANNOT_PLAY_REACTION_CARDS, false).value()
                    && !ActionView.isBlindSpotForbiddenAgainstCurrentActor(game, subject)));
            if (cardId != null && !cardId.isBlank()) {
                cancelBase = cancelBase.and((game, subject) -> !isReactionCardPlay(game, cardId, actionType, false)
                        || game.view().currentAction().isEmpty()
                        || CardRequirements.notPlayedReactionInAction(cardId).test(game, subject));
            }
        }
        return cancelBase;
    }

    private static BiPredicate<Game, View> masterUsability(GameActionConfig config) {
        String cardId = config.rawCardId();
        BiPredicate<Game, View> boonGuard = (!config.inPlayProvidedAbility() && cardId != null && !cardId.isBlank())
                ? (game, subject) -> !isBoonCardBlockedByBloodTrade(game, cardId)
                : (game, subject) -> true;
        if (!config.outOfTurn()) {
            return CardRequirements.allOf(
                    boonGuard,
                    CardRequirements.inPhase(Phase.MASTER),
                    CardRequirements.isActivePlayer(),
                    CardRequirements.hasMasterAction(),
                    (game, subject) -> game != null
                            && game.view().currentWindow() != GameWindow.CANCEL_WINDOW
                            && game.view().currentGameAction().isEmpty());
        }
        boolean allowOwnTurn = config.outOfTurnAllowOwnTurn();
        return CardRequirements.allOf(
                boonGuard,
                allowOwnTurn
                        ? (game, subject) -> true
                        : CardRequirements.not(CardRequirements.isActivePlayer()),
                (game, subject) -> hasOutOfTurnMasterTiming(game, subject),
                (game, subject) -> CardRequirements.hasMasterAction().test(game, subject)
                        || (allowOwnTurn
                        && game != null
                        && game.view().phase() != Phase.MASTER
                        && CardRequirements.isActivePlayer().test(game, subject)
                        && subject instanceof PlayerView p
                        && !p.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false)),
                (game, subject) -> !(subject instanceof PlayerView p)
                        || (allowOwnTurn
                        && CardRequirements.isActivePlayer().test(game, subject)
                        && game != null
                        && game.view().phase() == Phase.MASTER)
                        || !p.optionalBoolean(Attributes.OUT_OF_TURN_MASTER_USED, false));
    }

    private static boolean hasOutOfTurnMasterTiming(Game game, View subject) {
        if (CardRequirements.hasPriority().test(game, subject)) {
            return true;
        }
        if (game == null || subject == null) {
            return false;
        }
        GameWindow window = game.view().currentWindow();
        if (window == GameWindow.CANCEL_WINDOW || window == GameWindow.PAY_COST) {
            return false;
        }
        if ((window == GameWindow.UNLOCK_PHASE || window == GameWindow.INFLUENCE_PHASE)
                && game.view().currentGameAction().isEmpty()) {
            return true;
        }
        if (window == GameWindow.MINION_PHASE_ACTION
                && game.view().currentGameAction().isEmpty()
                && game.view().optionalId(Attributes.XTC_HUNT_WINDOW_VAMP).isPresent()) {
            return true;
        }
        return game.view().currentCombat().flatMap(CombatView::impulsePlayerId).map(subject.id()::equals).orElse(false)
                || game.view().currentAction().flatMap(ActionView::impulsePlayerId).map(subject.id()::equals).orElse(false)
                || game.view().currentReferendum().flatMap(ReferendumView::impulsePlayerId).map(subject.id()::equals).orElse(false);
    }

    private static BiPredicate<Game, View> actionUsability(GameActionConfig config) {
        String cardId = config.rawCardId();
        String actionId = config.id();
        ActionDefinition actionDef = config.actionDefinition();
        String actionKey = (config.inPlayProvidedAbility() || (actionId != null && actionId.contains(":")))
                ? actionId
                : (cardId != null && !cardId.isBlank() ? cardId : actionId);
        BiPredicate<Game, View> base = CardRequirements.allOf(
                CardRequirements.inPhase(Phase.MINION),
                CardRequirements.inWindow(GameWindow.MINION_PHASE_ACTION),
                config.outOfTurn()
                        ? (game, subject) -> true
                        : (game, subject) -> CardRequirements.isActivePlayer().test(game, subject)
                        || (game != null && subject != null
                        && subject.id().equals(game.view()
                        .optionalId(Attributes.ENKIL_COG_ACTION_MINION)
                        .orElse(null))),
                CardRequirements.not(CardRequirements.hasActiveAction()),
                CardRequirements.not(CardRequirements.hasActiveCombat()),
                (game, subject) -> game != null && game.view().currentGameAction().isEmpty(),
                (game, subject) -> subject == null
                        || (!subject.optionalCard().map(Card::cannotAct).orElse(false)
                        && !subject.booleanValue(Attributes.CANNOT_ACT, false).value()
                        && !ActionView.isLegionFledglingRestricted(game, subject)
                        && (!subject.booleanValue(Attributes.CANNOT_PERFORM_NON_HUNT_ACTIONS, false).value()
                        || StandardGameActions.HUNT.equals(actionId)
                        || (actionDef != null && actionDef.actionKind() == ActionKind.HUNT))
                        && (!subject.booleanValue(Attributes.CANNOT_PERFORM_DIRECTED_ACTIONS, false).value()
                        || actionDef == null
                        || !actionDef.isDirected(game, null))
                        && (!subject.booleanValue(Attributes.CANNOT_PLAY_ACTION_CARDS, false).value()
                        || config.inPlayProvidedAbility()
                        || cardId == null
                        || cardId.isBlank()
                        || !isPureActionCard(game, cardId))),
                (game, subject) -> !isActionProhibitedThisTurn(game, subject, actionKey, actionDef),
                (game, subject) -> ActionModifier.actionDefinitionProhibitionReason(game, subject, actionId).isEmpty());
        if ((actionDef != null && actionDef.actionKind() == ActionKind.BLEED)
                || StandardGameActions.BLEED.equals(actionId)) {
            base = base.and((game, subject) -> {
                if (subject == null) {
                    return true;
                }
                if (subject.optionalCard().map(Card::cannotBleed).orElse(false)
                        || subject.booleanValue(Attributes.CANNOT_BLEED, false).value()) {
                    return false;
                }
                if (game != null && subject.optionalId(Attributes.CONTROLLER).isPresent()) {
                    UUID ctrlId = subject.controllerId();
                    if (game.hasView(ctrlId)
                            && game.getView(ctrlId).optionalBoolean(Attributes.PLAYER_CANNOT_BLEED_THIS_TURN, false)) {
                        return false;
                    }
                }
                return true;
            });
        }
        if ((actionDef != null && actionDef.actionKind() == ActionKind.HUNT)
                || StandardGameActions.HUNT.equals(actionId)) {
            if ("102166:hunt".equals(actionId)) {
                // Week of Nightmares (102166) blocks normal hunts while providing 102166:hunt;
                // only cards forbidding ALL hunts (e.g. Earth-Feeder 100603) block 102166:hunt.
                base = base.and((game, subject) -> subject == null
                        || subject.attachedViews().stream().noneMatch(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && "100603".equals(att.optionalString(Attributes.CARD_ID).orElse(null))));
            } else {
                base = base.and((game, subject) -> subject == null
                        || !subject.booleanValue(Attributes.CANNOT_HUNT, false).value());
            }
            // Restricted Vitae (101614): vampires cannot hunt unless they must hunt.
            base = base.and((game, subject) -> subject == null
                    || !net.vekn.vtes.cards.library.event.EventCardHelpers.isRestrictedVitaeInPlay(game)
                    || !CardRequirements.isVampire().test(game, subject)
                    || net.vekn.vtes.cards.library.event.EventCardHelpers.mustVampireHunt(subject));
        }
        // Edge Explosion (100612): an imbued can have at most ONE power card for which they don't
        // meet the requirements.
        if (!config.inPlayProvidedAbility() && cardId != null && !cardId.isBlank()) {
            base = base.and((game, subject) -> {
                if (game == null || subject == null
                        || !CardRequirements.isImbued().test(game, subject)
                        || !net.vekn.vtes.cards.library.event.EventCardHelpers.isEdgeExplosionInPlay(game)) {
                    return true;
                }
                try {
                    Card c = game.cards().byId(cardId);
                    if (c == null || !"Power".equalsIgnoreCase(c.get(Card.TYPE))) {
                        return true;
                    }
                    return net.vekn.vtes.cards.library.event.EventCardHelpers
                            .imbuedMeetsPowerVirtues(game, subject, c)
                            || net.vekn.vtes.cards.library.event.EventCardHelpers
                            .countAttachedUnmetPowers(game, subject) < 1;
                } catch (RuntimeException ignored) {
                    return true;
                }
            });
        }
        if (StandardGameActions.RESCUE_SELF.equals(actionId)
                || (actionDef != null
                && actionDef.actionKind() == ActionKind.RESCUE
                && actionDef.requiredActorRegion() == Region.TORPOR)) {
            base = base.and((game, subject) -> subject == null
                    || !subject.booleanValue(Attributes.CANNOT_RESCUE_SELF, false).value());
        }
        if (actionDef != null && actionDef.putsVampireInPlay()) {
            base = base.and(CardRequirements.isNonSterile());
        }
        if (actionDef != null) {
            base = base.and((game, subject) -> {
                boolean directed;
                try {
                    directed = actionDef.isDirected(game, null);
                } catch (RuntimeException ignored) {
                    directed = false;
                }
                return !directed || CardRequirements.slaveMayTakeDirectedAction().test(game, subject);
            });
        }
        return base;
    }

    private static BiPredicate<Game, View> modifierUsability(GameActionConfig config) {
        ActionEffectDefinition effectDef = config.actionEffectDefinition();
        boolean nonActing = effectDef != null && effectDef.isUsableByNonActingMinion();
        boolean requiresStealthNeed = effectDef != null
                && effectDef.grantsPositiveStealth()
                && !effectDef.isUsableEvenIfNotNeeded();
        BiPredicate<Game, View> stateReq = resolveModifierStateRequirement(effectDef, requiresStealthNeed);
        boolean isInPlayProvided = config.inPlayProvidedAbility();
        BiPredicate<Game, View> actionBase = CardRequirements.allOf(
                CardRequirements.hasActiveAction(),
                stateReq,
                CardRequirements.hasImpulse(),
                CardRequirements.isActingPlayer(),
                (game, subject) -> isInPlayProvided
                        || game == null
                        || !game.view().currentAction()
                        .map(ActionView::areActionModifiersForbidden)
                        .orElse(false),
                nonActing
                        ? CardRequirements.not(CardRequirements.isActingMinion())
                        : CardRequirements.isActingMinion());
        BiPredicate<Game, View> base = actionBase;
        if (effectDef != null && effectDef.isUsableInStandaloneReferendum()) {
            BiPredicate<Game, View> standaloneBase = CardRequirements.allOf(
                    CardRequirements.not(CardRequirements.hasActiveAction()),
                    CardRequirements.hasActiveReferendum(),
                    CardRequirements.hasImpulse(),
                    (game, subject) -> game != null && subject != null
                            && game.view().currentReferendum()
                            .filter(ref -> ref.callingPlayerId().equals(subject.controllerId()))
                            .filter(ref -> nonActing
                                    ? ref.callingMinionId().map(id -> !id.equals(subject.id())).orElse(true)
                                    : ref.callingMinionId().map(subject.id()::equals).orElse(true))
                            .isPresent());
            base = CardRequirements.anyOf(actionBase, standaloneBase);
        }
        if (requiresStealthNeed) {
            base = base.and(CardRequirements.hasBlockingMinion())
                    .and((game, subject) -> game.view().currentAction()
                            .map(action -> action.intercept() >= action.stealth())
                            .orElse(false));
        }
        String cardId = config.rawCardId();
        if (!isInPlayProvided && cardId != null && !cardId.isBlank()) {
            base = base.and((game, subject) -> !isModifierCardPlay(game, cardId)
                    || game.view().currentAction().isEmpty()
                    || (!game.view().currentAction().get().optionalBoolean(Attributes.NO_ACTION_MODIFIERS, false)
                    && !isForbiddenByBlessingOfChaosModifier(game, subject, cardId)
                    && !isForbiddenByCheatTheFates(game, subject, cardId)
                    && CardRequirements.notPlayedModifierInAction(cardId).test(game, subject)));
            base = base.and((game, subject) -> !isForbiddenByHidingInTheOpen(game, cardId));
        }
        if (config.isLimitedBleed()) {
            base = base.and(CardRequirements.notPlayedLimitedBleedModifier());
        }
        return base;
    }

    private static boolean requiresAnyDiscipline(Card card) {
        if (card == null || card.isCrypt()) {
            return false;
        }
        return Disciplines.VAMPIRE_DISCIPLINES.stream().anyMatch(d -> card.get(d) != null);
    }

    private static boolean isForbiddenByCheatTheFates(Game game, View subject, String cardId) {
        if (game == null || subject == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || !action.optionalBoolean(Attributes.CHEAT_THE_FATES_TEM_MODE, false)
                || !subject.id().equals(action.actingMinionId())) {
            return false;
        }
        try {
            return requiresAnyDiscipline(game.cards().byId(cardId));
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static boolean requiresBlessingOfChaosDiscipline(Card card) {
        if (card == null || card.isCrypt()) {
            return false;
        }
        return card.get(Disciplines.DEMENTATION) != null
                || card.get(Disciplines.CHIMERSTRY) != null
                || card.get(Disciplines.DOMINATE) != null
                || card.get(Disciplines.PRESENCE) != null;
    }

    private static boolean isForbiddenByBlessingOfChaosModifier(Game game, View subject, String cardId) {
        if (game == null || subject == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        ActionView action = game.view().currentAction().orElse(null);
        if (action == null || !action.optionalBoolean(Attributes.BLESSING_OF_CHAOS_BLOCKED_ACTOR, false)
                || !subject.id().equals(action.actingMinionId())) {
            return false;
        }
        try {
            return requiresBlessingOfChaosDiscipline(game.cards().byId(cardId));
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static boolean isForbiddenByHidingInTheOpen(Game game, String cardId) {
        if (game == null || cardId == null || cardId.isBlank()) {
            return false;
        }
        Card card;
        try {
            card = game.cards().byId(cardId);
        } catch (java.util.NoSuchElementException ignored) {
            return false;
        }
        if (card == null || card.isCrypt()) {
            return false;
        }
        String reqTitle = card.get(Card.TITLE);
        if (reqTitle == null || reqTitle.isBlank() || Title.MAGAJI.name().equalsIgnoreCase(reqTitle.trim())) {
            return false;
        }
        return game.view().currentAction()
                .map(ActionView::actingMinion)
                .map(actor -> actor.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                        && "100922".equals(att.optionalString(Attributes.CARD_ID).orElse(null))))
                .orElse(false);
    }

    private static BiPredicate<Game, View> resolveModifierStateRequirement(
            ActionEffectDefinition effectDef, boolean requiresStealthNeed) {
        if (effectDef != null && effectDef.isUsablePostAction()) {
            return CardRequirements.inActionState(ActionState.POST_ACTION);
        }
        if (effectDef != null && effectDef.isUsableAfterBlocking()) {
            return CardRequirements.inActionState(ActionState.POST_BLOCK);
        }
        if (effectDef != null && effectDef.isUsableOnlyWhenBlocked()) {
            return CardRequirements.inActionState(ActionState.ACTION_BLOCKED);
        }
        if (effectDef != null && effectDef.isAsActionIsAnnouncedOrBlockAttempt()) {
            return CardRequirements.anyOf(
                    CardRequirements.inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED),
                    CardRequirements.allOf(
                            CardRequirements.inActionState(ActionState.BLOCK_ATTEMPT),
                            CardRequirements.hasBlockingMinion()));
        }
        if (effectDef != null && effectDef.isAsActionIsAnnounced()) {
            return CardRequirements.inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        }
        if (requiresStealthNeed) {
            return CardRequirements.inActionState(ActionState.BLOCK_ATTEMPT);
        }
        boolean forbiddenWhenBlocked = effectDef != null
                && (effectDef.modifiesStealthOrIntercept() || !effectDef.blockRestrictions().isEmpty());
        if (forbiddenWhenBlocked) {
            return CardRequirements.inActionState(
                    ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                    ActionState.MODIFY_ACTION,
                    ActionState.SELECT_BLOCKERS,
                    ActionState.BLOCK_ATTEMPT,
                    ActionState.BLOCKS_DECLINED,
                    ActionState.REFERENDUM);
        }
        return CardRequirements.inActionState(
                ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                ActionState.MODIFY_ACTION,
                ActionState.SELECT_BLOCKERS,
                ActionState.BLOCK_ATTEMPT,
                ActionState.ACTION_BLOCKED,
                ActionState.BLOCKS_DECLINED,
                ActionState.REFERENDUM);
    }

    private static BiPredicate<Game, View> reactionUsability(GameActionConfig config) {
        ActionEffectDefinition effectDef = config.actionEffectDefinition();
        boolean postBlock = effectDef != null && effectDef.isUsableAfterBlocking();
        boolean wakesSubject = effectDef != null && effectDef.wakesSubject();
        BiPredicate<Game, View> base = buildReactionWindowBase(config, effectDef, postBlock, wakesSubject);
        String cardId = config.rawCardId();
        GameActionType actionType = config.type();
        boolean isReflex = config.reflexAction();
        base = base.and((game, subject) -> subject == null
                || !isReactionCardPlay(game, cardId, actionType, isReflex)
                || (!TimedMinionRestrictions.hasRestriction(subject, MinionRestriction.CANNOT_PLAY_REACTION_CARDS)
                && !subject.booleanValue(Attributes.CANNOT_PLAY_REACTION_CARDS, false).value()
                && !ActionView.isBlindSpotForbiddenAgainstCurrentActor(game, subject)
                && !ActionModifier.isReactionCardForbidden(game, subject)));
        if (!wakesSubject && !postBlock && !config.usableByLockedMinion()) {
            base = base.and(awakeReactionDisciplineCheck(config));
        }
        if (cardId != null && !cardId.isBlank()) {
            base = base.and((game, subject) -> !isReactionCardPlay(game, cardId, actionType, isReflex)
                    || game.view().currentAction().isEmpty()
                    || CardRequirements.notPlayedReactionInAction(cardId).test(game, subject));
            base = base.and((game, subject) -> !isForbiddenByHidingInTheOpen(game, cardId));
            if (!config.inPlayProvidedAbility()) {
                base = base.and((game, subject) -> !isBoonCardBlockedByBloodTrade(game, cardId));
            }
        }
        return base;
    }

    private static boolean isBoonCardBlockedByBloodTrade(Game game, String cardId) {
        if (game == null || cardId == null || cardId.isBlank()
                || !net.vekn.vtes.cards.library.event.EventCardHelpers.areBoonsInPlayBlocked(game)) {
            return false;
        }
        try {
            Card card = game.cards().byId(cardId);
            return card != null && card.isBoon();
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static BiPredicate<Game, View> buildReactionWindowBase(
            GameActionConfig config, ActionEffectDefinition effectDef, boolean postBlock, boolean wakesSubject) {
        if (config.beforeRangeCombatReaction()) {
            return CardRequirements.allOf(
                    CardRequirements.hasActiveCombat(),
                    CardRequirements.inCombatStep(CombatStep.BEFORE_RANGE),
                    (game, subject) -> game != null && game.view().currentCombat()
                            .map(c -> c.round() == 1).orElse(false),
                    CardRequirements.hasCombatImpulse(),
                    CardRequirements.notInInterruptWindow(),
                    CardRequirements.not(CardRequirements.isActivePlayer()),
                    (game, subject) -> game == null || subject == null
                            || game.view().currentAction()
                            .map(a -> !a.actingPlayerId().equals(subject.controllerId())).orElse(true));
        }
        if (config.endOfCombatReaction()) {
            return CardRequirements.allOf(
                    CardRequirements.hasActiveCombat(),
                    CardRequirements.inCombatStep(CombatStep.END_OF_COMBAT),
                    CardRequirements.hasCombatImpulse(),
                    CardRequirements.notInInterruptWindow(),
                    CardRequirements.not(CardRequirements.isActivePlayer()),
                    (game, subject) -> game == null || subject == null
                            || game.view().currentAction()
                            .map(a -> !a.actingPlayerId().equals(subject.controllerId())).orElse(true));
        }
        if (effectDef != null && effectDef.isUsablePostAction()) {
            return CardRequirements.allOf(
                    CardRequirements.hasActiveAction(),
                    CardRequirements.inActionState(ActionState.POST_ACTION, ActionState.REFERENDUM),
                    CardRequirements.hasImpulse(),
                    CardRequirements.not(CardRequirements.isActingMinion()),
                    CardRequirements.not(CardRequirements.isActingPlayer()));
        }
        if (effectDef != null && effectDef.isUsableOnlyWhenBlocked()) {
            return CardRequirements.allOf(
                    CardRequirements.hasActiveAction(),
                    CardRequirements.inActionState(ActionState.ACTION_BLOCKED),
                    CardRequirements.hasImpulse(),
                    CardRequirements.not(CardRequirements.isActingMinion()),
                    CardRequirements.not(CardRequirements.isActingPlayer()));
        }
        if (postBlock) {
            return CardRequirements.allOf(
                    CardRequirements.hasActiveAction(),
                    CardRequirements.inActionState(ActionState.POST_BLOCK),
                    CardRequirements.hasImpulse(),
                    CardRequirements.isBlockingMinion(),
                    CardRequirements.not(CardRequirements.isActingPlayer()));
        }
        return buildStandardReactionBase(effectDef, wakesSubject);
    }

    private static BiPredicate<Game, View> buildStandardReactionBase(
            ActionEffectDefinition effectDef, boolean wakesSubject) {
        boolean asAnnounced = effectDef != null && effectDef.isAsActionIsAnnounced();
        boolean requiresInterceptNeed = effectDef != null
                && effectDef.grantsPositiveIntercept()
                && !effectDef.isUsableEvenIfNotNeeded();
        boolean forbiddenWhenBlocked = effectDef != null
                && (effectDef.modifiesStealthOrIntercept() || effectDef.requiresBlockDeclaration());
        BiPredicate<Game, View> stateReq;
        if (asAnnounced) {
            stateReq = CardRequirements.inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        } else if (requiresInterceptNeed) {
            stateReq = CardRequirements.inActionState(ActionState.BLOCK_ATTEMPT);
        } else if (wakesSubject && !forbiddenWhenBlocked) {
            stateReq = CardRequirements.anyOf(
                    CardRequirements.inActionState(
                            ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                            ActionState.SELECT_BLOCKERS,
                            ActionState.BLOCK_ATTEMPT,
                            ActionState.ACTION_BLOCKED,
                            ActionState.BLOCKS_DECLINED,
                            ActionState.REFERENDUM,
                            ActionState.POST_BLOCK,
                            ActionState.POST_ACTION),
                    CardRequirements.allOf(
                            CardRequirements.inActionState(ActionState.IN_COMBAT),
                            CardRequirements.inCombatStep(CombatStep.END_OF_COMBAT)));
        } else {
            stateReq = CardRequirements.inActionState(
                    ActionState.SELECT_BLOCKERS,
                    ActionState.BLOCK_ATTEMPT,
                    ActionState.BLOCKS_DECLINED,
                    ActionState.REFERENDUM);
        }
        BiPredicate<Game, View> impulseOrWakeWindow = wakesSubject && !forbiddenWhenBlocked
                ? CardRequirements.anyOf(
                CardRequirements.hasImpulse(),
                CardRequirements.allOf(
                        CardRequirements.inCombatStep(CombatStep.END_OF_COMBAT),
                        CardRequirements.hasCombatImpulse(),
                        CardRequirements.notInInterruptWindow()),
                CardRequirements.allOf(
                        CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                        CardRequirements.hasPriority(),
                        CardRequirements.not(CardRequirements.hasActiveCombat())))
                : CardRequirements.hasImpulse();
        BiPredicate<Game, View> combined = CardRequirements.allOf(
                CardRequirements.hasActiveAction(),
                stateReq,
                impulseOrWakeWindow,
                CardRequirements.not(CardRequirements.isActingMinion()),
                CardRequirements.not(CardRequirements.isActingPlayer()));
        if (wakesSubject && !forbiddenWhenBlocked) {
            // [ANK 20210817] / [LSJ 20021011]: Wake during CANCEL_WINDOW of an action announcement.
            BiPredicate<Game, View> cancelActionAnnouncementWake = CardRequirements.allOf(
                    CardRequirements.not(CardRequirements.hasActiveAction()),
                    CardRequirements.not(CardRequirements.hasActiveCombat()),
                    CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                    CardRequirements.hasPriority(),
                    (game, subject) -> game != null && subject != null
                            && game.view().currentGameAction()
                            .filter(ga -> ga.definition().type() == GameActionType.ACTION)
                            .filter(ga -> !ga.controllerId().equals(subject.controllerId()))
                            .isPresent());
            combined = CardRequirements.anyOf(combined, cancelActionAnnouncementWake);
        }
        boolean standaloneRef = (effectDef != null && effectDef.isUsableInStandaloneReferendum())
                || (wakesSubject && !forbiddenWhenBlocked);
        if (standaloneRef) {
            BiPredicate<Game, View> standaloneReactBase = CardRequirements.allOf(
                    CardRequirements.not(CardRequirements.hasActiveAction()),
                    CardRequirements.hasActiveReferendum(),
                    CardRequirements.hasImpulse(),
                    (game, subject) -> game != null && subject != null
                            && game.view().currentReferendum()
                            .filter(ref -> !ref.callingPlayerId().equals(subject.controllerId()))
                            .isPresent());
            combined = CardRequirements.anyOf(combined, standaloneReactBase);
        }
        if (requiresInterceptNeed) {
            combined = combined.and(CardRequirements.hasBlockingMinion())
                    .and((game, subject) -> game.view().currentAction()
                            .map(action -> action.stealth() > action.intercept())
                            .orElse(false));
        }
        if (effectDef != null && effectDef.reducesBleed()) {
            // [TOM 19960303] [LSJ 20061212]: Bleed-reduction reactions cannot be played after Spying Mission diverts.
            combined = combined.and((game, subject) -> game == null
                    || !game.view().currentAction()
                    .map(a -> a.optionalBoolean(Attributes.SPYING_MISSION_DIVERTED, false))
                    .orElse(false));
        }
        return combined;
    }

    private static BiPredicate<Game, View> awakeReactionDisciplineCheck(GameActionConfig config) {
        List<String> declaredReqDiscs = List.copyOf(config.requiredDisciplines());
        String cardId = config.rawCardId();
        GameActionType actionType = config.type();
        boolean isReflex = config.reflexAction();
        return (game, subject) -> {
            if (game == null || subject == null
                    || !isReactionCardPlay(game, cardId, actionType, isReflex)
                    || !subject.optionalBoolean(Attributes.LOCKED, false)) {
                return true;
            }
            List<String> effectiveDiscs = declaredReqDiscs;
            if (effectiveDiscs.isEmpty() && cardId != null && game.cards() != null) {
                Card card = game.cards().byId(cardId);
                if (card != null) {
                    effectiveDiscs = Disciplines.ALL.stream()
                            .filter(d -> card.get(d) != null)
                            .toList();
                }
            }
            List<String> finalDiscs = effectiveDiscs;
            return game.view().currentAction()
                    .map(action -> !action.isAwakeForAction(subject.id())
                            || action.isAwakeForReaction(subject.id(), finalDiscs))
                    .orElse(true);
        };
    }

    private static BiPredicate<Game, View> combatUsability(GameActionConfig config) {
        boolean nonCombatant = config.nonCombatant();
        BiPredicate<Game, View> base = CardRequirements.allOf(
                CardRequirements.hasActiveCombat(),
                (game, subject) -> game != null && game.view().currentWindow().isCombatWindow(),
                nonCombatant
                        ? CardRequirements.not(CardRequirements.isCombatant())
                        : CardRequirements.isCombatant(),
                config.allowTorporNonCombatant()
                        ? CardRequirements.anyOf(CardRequirements.isReady(), CardRequirements.inRegion(Region.TORPOR))
                        : CardRequirements.isReady(),
                nonCombatant
                        ? (game, subject) -> hasNonCombatantCombatTiming(game, subject)
                        : CardRequirements.hasCombatImpulse());
        String cardId = config.rawCardId();
        if (!nonCombatant && !config.inPlayProvidedAbility() && cardId != null && !cardId.isBlank()) {
            base = base.and(combatCardPlayRestrictions(cardId));
        }
        CombatEffectDefinition combatEffectDef = config.combatEffectDefinition();
        if (combatEffectDef == null) {
            return base;
        }
        if (!combatEffectDef.usableSteps().isEmpty()) {
            base = base.and(CardRequirements.inCombatStep(
                    combatEffectDef.usableSteps().toArray(CombatStep[]::new)));
        }
        if (!nonCombatant) {
            if (combatEffectDef.limitedAdditionalStrike()) {
                base = base.and(CardRequirements.canGainLimitedAdditionalStrike());
            } else if (combatEffectDef.additionalStrikes() > 0) {
                base = base.and(CardRequirements.canGainAdditionalStrike());
            }
            // [LSJ 20001206]: Wait until pending additional strikes are resolved before gaining
            // further additional strikes during GAIN_ADDITIONAL_STRIKE.
            if (combatEffectDef.limitedAdditionalStrike() || combatEffectDef.additionalStrikes() > 0) {
                base = base.and((game, subject) -> game == null || subject == null
                        || game.view().currentCombat()
                        .map(c -> c.step() != CombatStep.GAIN_ADDITIONAL_STRIKE
                                || c.additionalStrikes(subject.id()) == 0)
                        .orElse(true));
            }
            if (hasDamageResolutionOnlyPrevention(combatEffectDef)) {
                base = base.and(combatDamagePreventionUsability(config, combatEffectDef));
            }
            if (!combatEffectDef.maneuverGrants().isEmpty()
                    && !combatEffectDef.usableSteps().contains(CombatStep.BEFORE_RANGE)) {
                base = base.and(combatManeuverUsability(config, combatEffectDef));
            }
            if (!combatEffectDef.pressGrants().isEmpty()
                    && combatEffectDef.usableSteps().contains(CombatStep.PRESS)) {
                base = base.and(combatPressUsability(config, combatEffectDef));
            }
        }
        if (combatEffectDef.strikeDefinition().isPresent()) {
            base = base.and(combatStrikeUsability(config, combatEffectDef));
        }
        return base;
    }

    private static boolean hasNonCombatantCombatTiming(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat().map(c -> {
            if (c.impulsePlayerId().isEmpty()) {
                return false;
            }
            UUID ctrl = subject.controllerId();
            boolean isCombatPlayer = ctrl != null
                    && (ctrl.equals(c.actingPlayerId()) || ctrl.equals(c.defendingPlayerId()));
            return !isCombatPlayer || ctrl.equals(c.impulsePlayerId().get());
        }).orElse(false);
    }

    private static BiPredicate<Game, View> combatCardPlayRestrictions(String cardId) {
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            if (game.view().currentCombat()
                    .map(cb -> cb.isCombatCardProhibitedForAction(subject.id(), cardId))
                    .orElse(false)) {
                return false;
            }
            try {
                Card c = game.cards().byId(cardId);
                if (isForbiddenByCheatTheFates(game, subject, cardId)) {
                    return false;
                }
                if (c != null
                        && game.view().currentCombat()
                        .map(cb -> cb.isAdditionalStrikesForbidden(subject.id()))
                        .orElse(false)
                        && c.definedCombatEffectDefinitions().stream()
                        .anyMatch(d -> d.limitedAdditionalStrike() || d.additionalStrikes() > 0)) {
                    // [LSJ 20011214-5]: Cannot play a card that provides an additional strike (e.g. Acrobatics).
                    return false;
                }
                if (c != null && c.isGrapple()
                        && game.view().currentCombat()
                        .map(cb -> cb.isGrappleCardForbidden(subject.id()))
                        .orElse(false)) {
                    return false;
                }
                if (c != null && requiresBlessingOfChaosDiscipline(c)
                        && CardRequirements.isVampire().test(game, subject)
                        && game.view().currentCombat().map(cb -> {
                    UUID oppId = cb.opposingMinionId(subject.id());
                    if (oppId == null || !game.hasView(oppId)) {
                        return false;
                    }
                    View opp = game.getView(oppId);
                    return opp.attachedViews().stream().anyMatch(att -> att.isInPlay()
                            && !att.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, att)
                            && "100182".equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
                }).orElse(false)) {
                    return false;
                }
            } catch (RuntimeException ignored) {
                // Non-card or unknown ID
            }
            return true;
        };
    }

    private static boolean hasDamageResolutionOnlyPrevention(CombatEffectDefinition def) {
        return !def.preventionSpecs().isEmpty()
                && def.usableSteps().contains(CombatStep.DAMAGE_RESOLUTION)
                && !def.usableSteps().contains(CombatStep.BEFORE_RANGE)
                && !def.usableSteps().contains(CombatStep.BEFORE_STRIKES)
                && !def.usableSteps().contains(CombatStep.CHOOSE_STRIKES);
    }

    private static BiPredicate<Game, View> combatDamagePreventionUsability(
            GameActionConfig config, CombatEffectDefinition combatEffectDef) {
        List<DamagePreventionSpec> prevSpecs = combatEffectDef.preventionSpecs();
        List<String> discCodes = List.copyOf(config.requiredDisciplines());
        boolean isFortCard = discCodes.stream()
                .anyMatch(d -> "for".equalsIgnoreCase(d) || "fortitude".equalsIgnoreCase(d));
        boolean damageResOnly = combatEffectDef.usableSteps().equals(Set.of(CombatStep.DAMAGE_RESOLUTION));
        boolean isStrikeDef = combatEffectDef.strikeDefinition().isPresent();
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
                return true;
            }
            UUID subjectId = subject.id();
            List<DamagePacket> matchingPackets = combat.pendingDamagePackets().stream()
                    .filter(p -> p.remaining() > 0
                            && !p.unpreventable()
                            && (!p.onlyEquipmentOrStrikePreventable() || isStrikeDef)
                            && subjectId.equals(p.targetMinionId())
                            && prevSpecs.stream().anyMatch(s -> s.matches(p)))
                    .toList();
            if (matchingPackets.isEmpty()) {
                return false;
            }
            boolean hasAnyDiscRestriction = matchingPackets.stream()
                    .anyMatch(p -> p.onlyPreventableByDisciplines() != null);
            if (!isFortCard && !hasAnyDiscRestriction) {
                return damageResOnly || !matchingPackets.isEmpty();
            }
            return matchingPackets.stream()
                    .filter(p -> !isFortCard || !p.fortitudeUnpreventable())
                    .anyMatch(p -> p.allowsPreventionByDisciplines(discCodes));
        };
    }

    private static BiPredicate<Game, View> combatManeuverUsability(
            GameActionConfig config, CombatEffectDefinition combatEffectDef) {
        List<ManeuverGrant> grants = combatEffectDef.maneuverGrants();
        List<String> requiredDisciplines = config.requiredDisciplines();
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null) {
                return false;
            }
            if (combat.step() != CombatStep.DETERMINE_RANGE) {
                return true;
            }
            UUID subjectId = subject.id();
            if (!combat.isCombatant(subjectId)
                    || subjectId.equals(combat.lastManeuverMinionId().orElse(null))) {
                return false;
            }
            if (combat.isTargetLegRestricted(subjectId)
                    && !CombatView.isTargetLegAllowedDisciplines(requiredDisciplines)) {
                return false;
            }
            CombatRange currentRange = combat.range();
            for (ManeuverGrant grant : grants) {
                if (!grant.appliesTo(currentRange)) {
                    continue;
                }
                CombatRange targetRange = grant.direction().targetRange(currentRange);
                if ((targetRange == CombatRange.CLOSE && combat.isManeuverToCloseForbidden(subjectId))
                        || (targetRange == CombatRange.LONG && combat.isManeuverToLongForbidden(subjectId))) {
                    continue;
                }
                if (grant.bloodCost() > 0 && subject.optionalInteger(Attributes.BLOOD, 0) < grant.bloodCost()) {
                    continue;
                }
                return true;
            }
            return false;
        };
    }

    private static BiPredicate<Game, View> combatPressUsability(
            GameActionConfig config, CombatEffectDefinition combatEffectDef) {
        List<PressGrant> grants = combatEffectDef.pressGrants();
        List<String> requiredDisciplines = config.requiredDisciplines();
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null) {
                return false;
            }
            if (combat.step() != CombatStep.PRESS) {
                return true;
            }
            UUID subjectId = subject.id();
            if (!combat.isCombatant(subjectId)
                    || subjectId.equals(combat.lastPressMinionId().orElse(null))
                    || combat.isCannotPressThisRound(subjectId)) {
                return false;
            }
            if (combat.isTargetLegRestricted(subjectId)
                    && !CombatView.isTargetLegAllowedDisciplines(requiredDisciplines)) {
                return false;
            }
            boolean continuing = combat.pressContinues();
            PressDirection concreteDir = continuing ? PressDirection.END : PressDirection.CONTINUE;
            for (PressGrant grant : grants) {
                if (!grant.appliesTo(continuing)) {
                    continue;
                }
                if ((concreteDir == PressDirection.CONTINUE && combat.isPressToContinueForbidden(subjectId))
                        || (concreteDir == PressDirection.END && combat.isPressToEndForbidden(subjectId))) {
                    continue;
                }
                if (grant.bloodCost() > 0 && subject.optionalInteger(Attributes.BLOOD, 0) < grant.bloodCost()) {
                    continue;
                }
                return true;
            }
            return false;
        };
    }

    private static BiPredicate<Game, View> combatStrikeUsability(
            GameActionConfig config, CombatEffectDefinition combatEffectDef) {
        StrikeDefinition strikeDef = combatEffectDef.strikeDefinition().orElseThrow();
        String effectDefId = combatEffectDef.id();
        String cardId = config.rawCardId();
        boolean hasMeleeWeaponChoice = config.hasTargetCardArg();
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || combat.isStrikeCardForbidden(subject.id())) {
                return false;
            }
            CombatStep currentStep = combat.step();
            if (currentStep == CombatStep.DETERMINE_RANGE) {
                if (!combat.isCombatant(subject.id())
                        || combat.committedStrikeSource(subject.id()).isPresent()) {
                    return false;
                }
                StrikeCandidate candidate = buildStrikeCandidate(strikeDef, effectDefId);
                return combat.strikeRestrictionReason(subject.id(), candidate).isEmpty();
            }
            if (currentStep != CombatStep.CHOOSE_STRIKES) {
                return true;
            }
            if (!combat.isCombatant(subject.id()) || combat.declaredStrike(subject.id()).isPresent()) {
                return false;
            }
            if (combat.strikePass() == 0 && combat.committedStrikeSource(subject.id()).isPresent()
                    && !matchesCommittedWeaponStrike(subject, combat.committedStrikeSource(subject.id()).get(),
                    strikeDef, combatEffectDef, hasMeleeWeaponChoice)) {
                return false;
            }
            if (!strikeDef.allowedRanges().contains(combat.range())) {
                return false;
            }
            StrikeCandidate candidate = buildStrikeCandidate(strikeDef, effectDefId);
            if (combat.strikeRestrictionReason(subject.id(), candidate).isEmpty()) {
                return true;
            }
            return strikeDef.kind() == StrikeKind.HAND_STRIKE
                    && hasMeleeWeaponChoice
                    && !combat.isWeaponForbidden(subject.id())
                    && hasUsableMeleeWeaponStrike(subject, combat);
        };
    }

    private static StrikeCandidate buildStrikeCandidate(StrikeDefinition strikeDef, String effectDefId) {
        return StrikeCandidate.builder(strikeDef.kind())
                .strikeDefinitionId(effectDefId)
                .firstStrike(strikeDef.firstStrike())
                .allowedRanges(strikeDef.allowedRanges())
                .build();
    }

    private static boolean matchesCommittedWeaponStrike(
            View subject,
            UUID committedId,
            StrikeDefinition strikeDef,
            CombatEffectDefinition combatEffectDef,
            boolean hasMeleeWeaponChoice) {
        boolean allowsCommittedMelee = (strikeDef.kind() == StrikeKind.WEAPON_STRIKE
                || combatEffectDef.allowsCommittedMeleeWeapon()
                || (strikeDef.kind() == StrikeKind.HAND_STRIKE && hasMeleeWeaponChoice))
                && subject.attachedViews().stream()
                .filter(v -> committedId.equals(v.id()) && v.isInPlay() && !v.isContested())
                .flatMap(v -> v.optionalCard().stream())
                .flatMap(c -> c.weaponDefinition().stream())
                .anyMatch(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE);
        boolean allowsCommittedGun = combatEffectDef.allowsCommittedGun()
                && subject.attachedViews().stream()
                .filter(v -> committedId.equals(v.id()) && v.isInPlay() && !v.isContested())
                .anyMatch(v -> v.optionalCard()
                        .filter(c -> !Boolean.parseBoolean(c.get(Attributes.NOT_GUN)))
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                        .orElse(false));
        return allowsCommittedMelee || allowsCommittedGun;
    }

    private static boolean hasUsableMeleeWeaponStrike(View subject, CombatView combat) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .anyMatch(v -> v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .map(w -> StrikeCandidate.builder(StrikeKind.WEAPON_STRIKE)
                                .weaponCardId(v.id())
                                .strikeDefinitionId(w.strike().id())
                                .firstStrike(w.strike().firstStrike())
                                .allowedRanges(w.strike().allowedRanges())
                                .build())
                        .map(wc -> wc.usableAt(combat.range())
                                && combat.strikeRestrictionReason(subject.id(), wc).isEmpty())
                        .orElse(false));
    }

    private static BiPredicate<Game, View> eventUsability(GameActionConfig config) {
        String cardId = config.rawCardId();
        if (cardId == null || cardId.isBlank()) {
            return null;
        }
        return (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            boolean isEventCard;
            boolean isGehennaEvent = false;
            try {
                Card c = game.cards().byId(cardId);
                isEventCard = c != null && "Event".equals(c.get(Card.TYPE));
                isGehennaEvent = isEventCard && c.isGehenna();
            } catch (RuntimeException ignored) {
                isEventCard = false;
            }
            if (!isEventCard) {
                return true;
            }
            if (isGehennaEvent
                    && net.vekn.vtes.cards.library.event.EventCardHelpers.areGehennaEventsBlocked(game)) {
                return false;
            }
            return CardRequirements.isPlayer().test(game, subject)
                    && CardRequirements.inPhase(Phase.DISCARD).test(game, subject)
                    && CardRequirements.inWindow(GameWindow.DISCARD_PHASE).test(game, subject)
                    && CardRequirements.isActivePlayer().test(game, subject)
                    && subject instanceof PlayerView p
                    && p.discardActions() >= 1
                    && game.view().currentGameAction().isEmpty()
                    && !game.view().optionalBoolean(Attributes.EVENT_PLAYED_THIS_TURN, false)
                    && !StandardGameActions.hasEventBeenPlayedThisGame(game, cardId);
        };
    }

    static boolean isActionProhibitedThisTurn(
            Game game, View subject, String actionKey, ActionDefinition actionDef) {
        if (subject == null || actionKey == null || actionKey.isBlank()) {
            return false;
        }
        boolean isPolitical = actionDef != null && actionDef.actionKind() == ActionKind.POLITICAL;
        String raw = subject.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (!raw.isBlank()) {
            for (String token : raw.split(",")) {
                String trimmed = token.trim();
                if ("*".equals(trimmed)
                        || actionKey.equals(trimmed)
                        || (isPolitical && "__POLITICAL_ACTION__".equals(trimmed))) {
                    return true;
                }
            }
        }
        return isPolitical && isPoliticalActionProhibitedForController(game, subject, actionKey);
    }

    static boolean isPoliticalActionProhibitedForController(Game game, View subject, String key) {
        if (game == null || subject == null || key == null || key.isBlank()) {
            return false;
        }
        UUID ctrlId = subject.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null || !game.hasView(ctrlId)) {
            return false;
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return false;
        }
        String raw = ctrl.optionalString(Attributes.PROHIBITED_POLITICAL_ACTIONS_THIS_TURN).orElse("");
        if (raw.isBlank()) {
            return false;
        }
        for (String token : raw.split(",")) {
            if (key.equals(token.trim())) {
                return true;
            }
        }
        return false;
    }

    static boolean isModifierCardPlay(Game game, String cardId) {
        if (cardId == null || cardId.isBlank()) {
            return false;
        }
        if (game == null || game.cards() == null) {
            return true;
        }
        try {
            Card card = game.cards().byId(cardId);
            if (card == null) {
                return true;
            }
            if (card.isCrypt()) {
                return false;
            }
            String type = card.get(Card.TYPE);
            return type == null || type.toLowerCase(Locale.ROOT).contains("modifier");
        } catch (NoSuchElementException e) {
            return true;
        }
    }

    static boolean isReactionCardPlay(
            Game game, String cardId, GameActionType actionType, boolean isReflex) {
        if (cardId == null || cardId.isBlank()) {
            return false;
        }
        if (game == null || game.cards() == null) {
            return actionType == GameActionType.REACTION && !isReflex;
        }
        try {
            Card card = game.cards().byId(cardId);
            if (card == null) {
                return actionType == GameActionType.REACTION && !isReflex;
            }
            if (card.isCrypt()) {
                return false;
            }
            String type = card.get(Card.TYPE);
            if (type == null) {
                return actionType == GameActionType.REACTION && !isReflex;
            }
            if (type.contains("Reaction")) {
                return actionType != GameActionType.MODIFIER;
            }
            // [LSJ 20070403] [LSJ 20070413]: Using a Power card's [REACTION] ability does not
            // count as playing a reaction card.
            if (type.contains("Power")) {
                return false;
            }
            return false;
        } catch (NoSuchElementException ignored) {
            return actionType == GameActionType.REACTION && !isReflex;
        }
    }

    private static boolean isPureActionCard(Game game, String cardId) {
        if (cardId == null || cardId.isBlank() || game == null || game.cards() == null) {
            return false;
        }
        try {
            Card card = game.cards().byId(cardId);
            if (card == null || card.isCrypt()) {
                return false;
            }
            String type = card.get(Card.TYPE);
            if (type == null || type.isBlank()) {
                return false;
            }
            for (String token : type.split("/")) {
                if ("Action".equalsIgnoreCase(token.trim())) {
                    return true;
                }
            }
            return false;
        } catch (NoSuchElementException ignored) {
            return false;
        }
    }
}
