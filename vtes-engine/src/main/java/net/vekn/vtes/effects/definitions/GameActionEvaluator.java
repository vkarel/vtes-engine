package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Runtime execution collaborator for {@link GameActionDefinitionImpl}, dispatching evaluation
 * cleanly across minion actions, action modifiers/reactions, standalone referendum effects,
 * and combat effects (including automatic strike, maneuver, and press declarations).
 */
final class GameActionEvaluator {

    private GameActionEvaluator() {
    }

    /**
     * Executes {@code actionView} under {@link CardRequirements#evaluateWithPlayAsVampire} context.
     *
     * @param config     resolved action configuration
     * @param game       current game instance
     * @param actionView live game action view being evaluated
     */
    static void evaluate(GameActionConfig config, Game game, GameActionView actionView) {
        Objects.requireNonNull(game, "game is null");
        Objects.requireNonNull(actionView, "actionView is null");
        View evalSubject = actionView.subject().orElse(null);
        CardRequirements.evaluateWithPlayAsVampire(
                game, evalSubject, config.rawCardId(), config.type(),
                () -> {
                    evaluateInternal(config, game, actionView);
                    return true;
                });
    }

    private static void evaluateInternal(GameActionConfig config, Game game, GameActionView actionView) {
        GameActionType actionType = config.type();
        if (actionType == GameActionType.ACTION
                && actionView.parent() == null
                && actionView.optionalId(Attributes.ACTING_MINION).or(actionView::subjectId).isPresent()) {
            evaluateMinionAction(config, game, actionView);
            return;
        }
        if ((actionType == GameActionType.MODIFIER || actionType == GameActionType.REACTION)
                && (actionView.parent() == null
                || (config.actionEffectDefinition() != null && config.actionEffectDefinition().wakesSubject()))) {
            if (evaluateRootActionEffect(config, game, actionView)) {
                return;
            }
        }
        if ((actionType == GameActionType.MODIFIER || actionType == GameActionType.REACTION)
                && actionView.parent() != null) {
            recordChildActionEffect(config, game, actionView);
        }
        if (actionType == GameActionType.COMBAT && actionView.parent() != null) {
            recordChildCombatPlay(config, game, actionView);
        }
        if (actionType == GameActionType.COMBAT && actionView.parent() == null) {
            if (evaluateRootCombatEffect(config, game, actionView)) {
                return;
            }
        }
        if (config.evaluator() != null) {
            config.evaluator().accept(game, actionView);
        }
    }

    private static void evaluateMinionAction(GameActionConfig config, Game game, GameActionView actionView) {
        if (config.evaluator() != null) {
            config.evaluator().accept(game, actionView);
        }
        ActionView.createFrom(game, actionView, config.actionDefinition());
    }

    private static boolean evaluateRootActionEffect(GameActionConfig config, Game game, GameActionView actionView) {
        Optional<ActionView> ongoingOpt = game.view().currentAction();
        if (ongoingOpt.isPresent()) {
            attachEffectToOngoingAction(config, game, actionView, ongoingOpt.get());
            return true;
        }
        ActionEffectDefinition effectDef = config.actionEffectDefinition();
        if (effectDef != null
                && effectDef.wakesSubject()
                && actionView.parent() != null
                && game.view().currentReferendum().isEmpty()) {
            evaluateStandaloneWake(config, game, actionView);
            return true;
        }
        if (effectDef != null
                && (effectDef.isUsableInStandaloneReferendum() || effectDef.wakesSubject())
                && game.view().currentReferendum().isPresent()) {
            evaluateStandaloneReferendumEffect(config, game, actionView, game.view().currentReferendum().get());
            return true;
        }
        return false;
    }

    private static void attachEffectToOngoingAction(
            GameActionConfig config, Game game, GameActionView actionView, ActionView ongoing) {
        int stealthBefore = ongoing.stealth();
        int interceptBefore = ongoing.intercept();
        int bleedBefore = ongoing.bleedAmount();
        int huntBefore = ongoing.huntAmount();
        int votesBefore = ongoing.integerValue(Attributes.VOTES, 0).value();
        boolean hadBlockerBefore = ongoing.blockingMinionId().isPresent();
        UUID targetPlayerBefore = ongoing.targetPlayerId().orElse(null);
        int subjectVotesBefore = actionView.subject()
                .map(s -> s.integerValue(Attributes.VOTES, 0).value())
                .orElse(0);
        if (config.evaluator() != null) {
            config.evaluator().accept(game, actionView);
        }
        ActionEffectView effectView = ActionEffectView.createFrom(
                game, ongoing, actionView, config.actionEffectDefinition());
        ongoing.onEffectAttached(effectView);
        ongoing.recordEffectLogDeltas(
                actionView,
                effectView,
                stealthBefore,
                interceptBefore,
                bleedBefore,
                huntBefore,
                votesBefore,
                hadBlockerBefore,
                targetPlayerBefore,
                subjectVotesBefore);
        movePlayedCardsToAshHeap(game, actionView);
    }

    private static void evaluateStandaloneWake(GameActionConfig config, Game game, GameActionView actionView) {
        if (config.evaluator() != null) {
            config.evaluator().accept(game, actionView);
        }
        UUID wakeTargetId = actionView.optionalId(Attributes.TARGET_MINION)
                .or(actionView::subjectId)
                .orElse(null);
        if (wakeTargetId != null && game.hasView(wakeTargetId)) {
            game.getView(wakeTargetId).set(Attributes.STANDALONE_AWAKE_MINION, true);
        }
        movePlayedCardsToAshHeap(game, actionView);
    }

    private static void evaluateStandaloneReferendumEffect(
            GameActionConfig config, Game game, GameActionView actionView, ReferendumView ref) {
        ActionEffectDefinition effectDef = config.actionEffectDefinition();
        if (config.evaluator() != null) {
            config.evaluator().accept(game, actionView);
        }
        UUID beneficiaryId = actionView.optionalId(Attributes.TARGET_MINION)
                .or(actionView::subjectId)
                .orElse(null);
        if (effectDef.wakesSubject() && beneficiaryId != null) {
            ref.wakeMinionForStandaloneReferendum(beneficiaryId);
        }
        if (beneficiaryId != null) {
            applyStandaloneReferendumVoteBonuses(effectDef, ref, beneficiaryId);
        }
        if (!effectDef.referendumTallyEffects().isEmpty()
                || !effectDef.referendumResolvedEffects().isEmpty()) {
            ref.recordStandaloneEffect(
                    effectDef.id(),
                    actionView.subjectId().orElse(null),
                    actionView.providerId().orElse(null),
                    config.rawCardId());
        }
        movePlayedCardsToAshHeap(game, actionView);
    }

    private static void applyStandaloneReferendumVoteBonuses(
            ActionEffectDefinition effectDef, ReferendumView ref, UUID beneficiaryId) {
        int voteDelta = 0;
        int againstOnlyDelta = 0;
        for (AttributeEffect ae : effectDef.attributeEffects()) {
            if (Attributes.VOTES.equals(ae.attribute())) {
                Value<String> altered = ae.alter(Value.of(String.valueOf(voteDelta), "Votes"));
                voteDelta = Conversions.toInteger(altered.value());
            } else if (Attributes.VOTES_AGAINST.equals(ae.attribute())) {
                Value<String> altered = ae.alter(Value.of(String.valueOf(againstOnlyDelta), "VotesAgainst"));
                againstOnlyDelta = Conversions.toInteger(altered.value());
            }
        }
        if (voteDelta != 0) {
            ref.addStandaloneVoteBonus(beneficiaryId, voteDelta);
        }
        if (againstOnlyDelta != 0) {
            ref.addStandaloneAgainstOnlyVoteBonus(beneficiaryId, againstOnlyDelta);
        }
    }

    private static void recordChildActionEffect(GameActionConfig config, Game game, GameActionView actionView) {
        game.view().currentAction().ifPresent(ongoing -> {
            UUID subjId = actionView.subjectId().orElse(null);
            config.cardId().ifPresent(cid -> ongoing.recordPlayedEffect(config.type(), subjId, cid));
        });
    }

    private static void recordChildCombatPlay(GameActionConfig config, Game game, GameActionView actionView) {
        game.view().currentCombat().ifPresent(combat -> {
            if (actionView.subjectId().isPresent() && config.cardId().isPresent()) {
                combat.recordPlayedCombatCard(actionView.subjectId().get(), config.cardId().get());
            }
            if (actionView.subjectId().isPresent()) {
                String modeId = config.combatEffectDefinition() != null
                        ? config.combatEffectDefinition().id()
                        : config.id();
                if (modeId != null && !modeId.isBlank()) {
                    combat.recordPlayedCombatMode(actionView.subjectId().get(), modeId);
                }
            }
        });
    }

    private static boolean evaluateRootCombatEffect(GameActionConfig config, Game game, GameActionView actionView) {
        Optional<CombatView> combatOpt = game.view().currentCombat();
        if (combatOpt.isEmpty()) {
            return false;
        }
        CombatView combat = combatOpt.get();
        List<String> playedDiscs = recordCombatCardPlayLogAndHistory(config, game, actionView, combat);
        if (config.evaluator() != null) {
            config.evaluator().accept(game, actionView);
        }
        CombatStep stepBeforeAttach = combat.step();
        CombatEffectView effectView = attachCombatEffectIfPresent(config, game, actionView, combat, playedDiscs);
        movePlayedCardsToAshHeap(game, actionView);
        if (tryAutoDeclareStrike(config, game, actionView, combat, effectView)) {
            return true;
        }
        if (tryAutoDeclareManeuver(config, game, actionView, combat, effectView)) {
            return true;
        }
        if (tryAutoDeclarePress(config, game, actionView, combat, effectView)) {
            return true;
        }
        if (combat.step() == stepBeforeAttach
                && (combat.isInteractiveImpulseStep(combat.step())
                || combat.step() == CombatStep.RESOLVE_STRIKES)
                && Optional.of(actionView.controllerId()).equals(combat.impulsePlayerId())) {
            combat.recordImpulsePlay(actionView.controllerId());
        }
        return true;
    }

    private static List<String> recordCombatCardPlayLogAndHistory(
            GameActionConfig config, Game game, GameActionView actionView, CombatView combat) {
        String playedName = config.cardId()
                .map(cid -> {
                    try {
                        return game.cards().byId(cid).name();
                    } catch (RuntimeException ignored) {
                        return config.name();
                    }
                })
                .orElse(config.name());
        List<String> playedDiscs = actionView.effectDisciplines();
        if (playedDiscs.isEmpty()) {
            playedDiscs = config.requiredDisciplines();
        }
        String modeSuffix = !playedDiscs.isEmpty()
                ? " " + playedDiscs.stream().map(d -> "[" + d + "]").collect(Collectors.joining())
                : actionView.effectLevel().map(lvl -> " (" + lvl + ")").orElse("");
        String descSuffix = config.description() != null && !config.description().isBlank()
                ? " — " + config.description()
                : "";
        combat.recordCombatLog("CARD", actionView.subjectId().orElse(null),
                playedName + modeSuffix + descSuffix);
        if (actionView.subjectId().isPresent() && config.cardId().isPresent()) {
            combat.recordPlayedCombatCard(actionView.subjectId().get(), config.cardId().get());
        }
        if (actionView.subjectId().isPresent()) {
            String modeId = config.combatEffectDefinition() != null
                    ? config.combatEffectDefinition().id()
                    : config.id();
            if (modeId != null && !modeId.isBlank()) {
                combat.recordPlayedCombatMode(actionView.subjectId().get(), modeId);
            }
        }
        return playedDiscs;
    }

    private static CombatEffectView attachCombatEffectIfPresent(
            GameActionConfig config,
            Game game,
            GameActionView actionView,
            CombatView combat,
            List<String> playedDiscs) {
        CombatEffectDefinition def = config.combatEffectDefinition();
        if (def == null) {
            return null;
        }
        CombatEffectView effectView = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(def.id())
                .duration(def.duration())
                .usesRemaining(def.initialUses())
                .index(combat.nextEffectSequence())
                .subjectId(actionView.subjectId().orElse(null))
                .sourceCardId(actionView.providerId().orElse(null))
                .cardId(config.rawCardId())
                .effectLevel(actionView.effectLevel().orElse(null))
                .build();
        copyCombatEffectArguments(actionView, effectView, combat.round(), playedDiscs);
        combat.reconcile();
        def.onAttach(game, combat, effectView);
        return effectView;
    }

    private static void copyCombatEffectArguments(
            GameActionView actionView, CombatEffectView effectView, int round, List<String> playedDiscs) {
        String targetCardRaw = actionView.optionalString(Attributes.TARGET_CARD).orElse(null);
        if (targetCardRaw != null && !targetCardRaw.isBlank()) {
            effectView.set(Attributes.TARGET_CARD, targetCardRaw);
        }
        UUID targetMinionId = actionView.optionalId(Attributes.TARGET_MINION).orElse(null);
        if (targetMinionId != null) {
            effectView.set(Attributes.TARGET_MINION, targetMinionId);
        }
        Integer amountVal = actionView.optionalInteger(Attributes.AMOUNT).orElse(null);
        if (amountVal != null) {
            effectView.set(Attributes.AMOUNT, amountVal);
        }
        String optionVal = actionView.optionalString(Attributes.OPTION).orElse(null);
        if (optionVal != null && !optionVal.isBlank()) {
            effectView.set(Attributes.OPTION, optionVal);
        }
        effectView.set(Attributes.PLAYED_ROUND, round);
        if (!playedDiscs.isEmpty()) {
            String discCsv = playedDiscs.stream()
                    .filter(d -> d != null && !d.isBlank())
                    .map(d -> d.trim().toLowerCase(Locale.ROOT))
                    .distinct()
                    .collect(Collectors.joining(","));
            if (!discCsv.isEmpty()) {
                effectView.set(Attributes.EFFECT_USED_DISCIPLINES, discCsv);
            }
        }
    }

    private static boolean tryAutoDeclareStrike(
            GameActionConfig config,
            Game game,
            GameActionView actionView,
            CombatView combat,
            CombatEffectView effectView) {
        CombatEffectDefinition def = config.combatEffectDefinition();
        if (effectView == null
                || def == null
                || combat.step() != CombatStep.CHOOSE_STRIKES
                || def.strikeDefinition().isEmpty()
                || !Optional.of(actionView.controllerId()).equals(combat.impulsePlayerId())
                || !actionView.subjectId()
                .map(id -> combat.isCombatant(id) && combat.declaredStrike(id).isEmpty())
                .orElse(false)) {
            return false;
        }
        StrikeDefinition strikeDef = def.strikeDefinition().get();
        UUID declaredWeaponId = null;
        boolean declaredFirstStrike = strikeDef.firstStrike();
        if (strikeDef.kind() == StrikeKind.HAND_STRIKE) {
            UUID targetWeaponId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
            if (targetWeaponId != null && game.hasView(targetWeaponId)) {
                View weaponView = game.getView(targetWeaponId);
                if (weaponView.isInPlay()
                        && !weaponView.isContested()
                        && actionView.subjectId().equals(weaponView.attachedToId())) {
                    Optional<WeaponDefinition> weaponDefOpt = weaponView.optionalCard()
                            .flatMap(Card::weaponDefinition)
                            .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE);
                    if (weaponDefOpt.isPresent()) {
                        declaredWeaponId = targetWeaponId;
                        declaredFirstStrike = declaredFirstStrike || weaponDefOpt.get().strike().firstStrike();
                    }
                }
            }
        }
        combat.chooseStrike(
                actionView.controllerId(),
                strikeDef.kind(),
                declaredWeaponId,
                effectView.id(),
                effectView.definitionId(),
                declaredFirstStrike,
                strikeDef.continueActionAfterCombat());
        return true;
    }

    private static boolean tryAutoDeclareManeuver(
            GameActionConfig config,
            Game game,
            GameActionView actionView,
            CombatView combat,
            CombatEffectView effectView) {
        CombatEffectDefinition def = config.combatEffectDefinition();
        if (effectView == null
                || def == null
                || combat.step() != CombatStep.DETERMINE_RANGE
                || def.maneuverGrants().isEmpty()
                || !Optional.of(actionView.controllerId()).equals(combat.impulsePlayerId())
                || !actionView.subjectId()
                .map(id -> combat.isCombatant(id) && !id.equals(combat.lastManeuverMinionId().orElse(null)))
                .orElse(false)) {
            return false;
        }
        UUID subjectId = actionView.subjectId().orElseThrow();
        CombatRange currentRange = combat.range();
        Optional<ManeuverGrant> autoGrant = selectAutoManeuverGrant(
                game, combat, game.getView(subjectId), effectView, def.maneuverGrants(), currentRange);
        if (autoGrant.isEmpty()) {
            return false;
        }
        ManeuverGrant grant = autoGrant.get();
        combat.declareManeuver(
                actionView.controllerId(),
                effectView.id(),
                grant.grantId(),
                grant.direction().targetRange(currentRange));
        return true;
    }

    private static boolean tryAutoDeclarePress(
            GameActionConfig config,
            Game game,
            GameActionView actionView,
            CombatView combat,
            CombatEffectView effectView) {
        CombatEffectDefinition def = config.combatEffectDefinition();
        if (effectView == null
                || def == null
                || combat.step() != CombatStep.PRESS
                || def.pressGrants().isEmpty()
                || !Optional.of(actionView.controllerId()).equals(combat.impulsePlayerId())
                || !actionView.subjectId()
                .map(id -> combat.isCombatant(id)
                        && !id.equals(combat.lastPressMinionId().orElse(null))
                        && !combat.isCannotPressThisRound(id))
                .orElse(false)) {
            return false;
        }
        UUID subjectId = actionView.subjectId().orElseThrow();
        boolean continuing = combat.pressContinues();
        PressDirection concreteDir = continuing ? PressDirection.END : PressDirection.CONTINUE;
        Optional<PressGrant> autoGrant = selectAutoPressGrant(
                game, combat, game.getView(subjectId), effectView, def.pressGrants(), continuing, concreteDir);
        if (autoGrant.isEmpty()) {
            return false;
        }
        combat.declarePress(
                actionView.controllerId(),
                effectView.id(),
                autoGrant.get().grantId(),
                concreteDir);
        return true;
    }

    private static Optional<ManeuverGrant> selectAutoManeuverGrant(
            Game game,
            CombatView combat,
            View subject,
            CombatEffectView effectView,
            List<ManeuverGrant> grants,
            CombatRange currentRange) {
        UUID subjectId = subject.id();
        ManeuverGrant paidFallback = null;
        for (ManeuverGrant grant : grants) {
            if (!grant.appliesTo(currentRange)) {
                continue;
            }
            CombatRange targetRange = grant.direction().targetRange(currentRange);
            if ((targetRange == CombatRange.CLOSE && combat.isManeuverToCloseForbidden(subjectId))
                    || (targetRange == CombatRange.LONG && combat.isManeuverToLongForbidden(subjectId))) {
                continue;
            }
            if (!grant.isUsable(game, combat, subject, effectView)) {
                continue;
            }
            if (grant.bloodCost() == 0) {
                return Optional.of(grant);
            }
            if (paidFallback == null) {
                paidFallback = grant;
            }
        }
        return Optional.ofNullable(paidFallback);
    }

    private static Optional<PressGrant> selectAutoPressGrant(
            Game game,
            CombatView combat,
            View subject,
            CombatEffectView effectView,
            List<PressGrant> grants,
            boolean continuing,
            PressDirection concreteDir) {
        UUID subjectId = subject.id();
        PressGrant paidFallback = null;
        for (PressGrant grant : grants) {
            if (!grant.appliesTo(continuing)) {
                continue;
            }
            if ((concreteDir == PressDirection.CONTINUE && combat.isPressToContinueForbidden(subjectId))
                    || (concreteDir == PressDirection.END && combat.isPressToEndForbidden(subjectId))) {
                continue;
            }
            if (!grant.isUsable(game, combat, subject, effectView)) {
                continue;
            }
            if (grant.bloodCost() == 0) {
                return Optional.of(grant);
            }
            if (paidFallback == null) {
                paidFallback = grant;
            }
        }
        return Optional.ofNullable(paidFallback);
    }

    private static void movePlayedCardsToAshHeap(Game game, GameActionView actionView) {
        actionView.provider().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
        actionView.subject().ifPresent(card -> GameEventHandler.movePlayedCardToAshHeap(game, card));
    }
}
