package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionResolutionEffect;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
import net.vekn.vtes.effects.CombatWave25Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.EquipmentActionWave14Factories;
import net.vekn.vtes.effects.EquipmentCardFactories;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.MasterCardFactories;
import net.vekn.vtes.effects.MasterWave12Factories;
import net.vekn.vtes.effects.MasterWave17Factories;
import net.vekn.vtes.effects.MasterWave21Factories;
import net.vekn.vtes.effects.ModifierCombatWave25Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.PendingRegionChange;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.ReactionWave25Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.RetainerWave25Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.controlledNonCamarillaVampireIds;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasAttachedCardId;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.hasEquippableLibraryEquipment;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.makeTheMisereAction;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolveMagicOfTheSmith;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.resolvePreternaturalStrength;
import static net.vekn.vtes.cards.library.LibraryActionHelpers.validateMagicOfTheSmithTarget;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.armBlackThroneForContract;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.isControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.lockAndTickDreamsOfTheSphinx;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.oldestReadyBrujahIds;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.referendumChoosesControlledReadyBanuHaqim;
import static net.vekn.vtes.cards.library.LibraryMasterHelpers.smilingJackPaidThisTurn;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.*;
import static net.vekn.vtes.effects.StandardGameActions.addBloodToUncontrolledTarget;
import static net.vekn.vtes.effects.StandardGameActions.anyOpponentPlayerTargetArgument;
import static net.vekn.vtes.effects.StandardGameActions.gainActingPlayerPool;
import static net.vekn.vtes.effects.StandardGameActions.gainBlood;
import static net.vekn.vtes.effects.StandardGameActions.resolveBleedAction;
import static net.vekn.vtes.effects.StandardGameActions.uncontrolledVampireTargetValidator;
import static net.vekn.vtes.effects.StandardGameActions.youngerUncontrolledVampireTargetValidator;

/**
 * Library cards sorted D–E (ignoring leading "The ").
 */
public final class LibraryCardsDtoE {

    private LibraryCardsDtoE() {
    }

    /**
     * Registers part 1 of LibraryCardsDtoE (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100484")
                                        .name("D'habi Revenant")
                                        .type("Retainer")
                                        .clan("Baali")
                                        .burnOption()
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                                                        host -> "Baali".equals(host.value(Attributes.CLAN).value()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 2,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Baali"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100485")
                                        .name("Dabbler")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true, false)));

        add(cards, CardBuilder.create("100486")
                                        .name("Daemonic Possession")
                                        .type("Action")
                                        .disciplines("nec")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("100487")
                        .name("Dagger")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave15Factories.dagonsCall("100488"));

        add(cards, CombatWave19Factories.damTheHeartsRiver("100489"));

        add(cards, MasterWave21Factories.theDamned("100490"));

        add(cards, CardBuilder.create("102314")
                                        .name("Dance of the Dead")
                                        .type("Action")
                                        .path("Death and the Soul")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> action.actingPlayer()
                                                                                                        .ifPresent(player -> {
                                                                                                                card.set(Attributes.CONTROLLER,
                                                                                                                                player.id());
                                                                                                                card.set(Attributes.COUNTERS,
                                                                                                                                4);
                                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                                player.attachView(
                                                                                                                                card);
                                                                                                                game.checkContest(
                                                                                                                                card);
                                                                                                                player.reconcile();
                                                                                                        }))))
                                                        .assignable(allOf(isVampire(), hasPath("Death and the Soul")))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102314:maneuver")
                                                        .name("Dance of the Dead: Burn 1 Counter for 1 Maneuver")
                                                        .combat(net.vekn.vtes.effects.CombatEffectDefinition
                                                                        .builder("102314:maneuver_eff")
                                                                        .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                                                        .initialUses(1)
                                                                        .usableSteps(net.vekn.vtes.enums.CombatStep.DETERMINE_RANGE)
                                                                        .maneuverGrant(net.vekn.vtes.effects.ManeuverGrant
                                                                                        .builder("maneuver")
                                                                                        .direction(net.vekn.vtes.enums.CombatRangeDirection.EITHER)
                                                                                        .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                                        && subject.optionalCard()
                                                                                                        .map(c -> c.isAlly()
                                                                                                                        && StandardGameActions
                                                                                                                                        .isWraithOrZombieCard(
                                                                                                                                                        c))
                                                                                                        .orElse(false)
                                                                                        && game.view().currentCombat()
                                                                                                        .filter(c -> c.step() == net.vekn.vtes.enums.CombatStep.DETERMINE_RANGE
                                                                                                                        && c.isCombatant(
                                                                                                                                        subject.id()))
                                                                                                        .isPresent())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                                                        && !provider.isUsedInCombat("102314"))
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                                card.markUsedInCombat("102314");
                                                                int remaining = card.optionalInteger(Attributes.COUNTERS, 0)
                                                                                - 1;
                                                                if (remaining <= 0) {
                                                                        card.set(Attributes.COUNTERS, 0);
                                                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                                                } else {
                                                                        card.set(Attributes.COUNTERS, remaining);
                                                                }
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102314:press")
                                                        .name("Dance of the Dead: Burn 1 Counter for 1 Press")
                                                        .combat(net.vekn.vtes.effects.CombatEffectDefinition
                                                                        .builder("102314:press_eff")
                                                                        .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                                                        .initialUses(1)
                                                                        .usableSteps(net.vekn.vtes.enums.CombatStep.PRESS)
                                                                        .pressGrant(net.vekn.vtes.effects.PressGrant
                                                                                        .builder("press")
                                                                                        .direction(net.vekn.vtes.enums.PressDirection.EITHER)
                                                                                        .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                                        && subject.optionalCard()
                                                                                                        .map(c -> c.isAlly()
                                                                                                                        && StandardGameActions
                                                                                                                                        .isWraithOrZombieCard(
                                                                                                                                                        c))
                                                                                                        .orElse(false)
                                                                                        && game.view().currentCombat()
                                                                                                        .filter(c -> c.step() == net.vekn.vtes.enums.CombatStep.PRESS
                                                                                                                        && c.isCombatant(
                                                                                                                                        subject.id()))
                                                                                                        .isPresent())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) >= 1
                                                                        && !provider.isUsedInCombat("102314"))
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                                card.markUsedInCombat("102314");
                                                                int remaining = card.optionalInteger(Attributes.COUNTERS, 0)
                                                                                - 1;
                                                                if (remaining <= 0) {
                                                                        card.set(Attributes.COUNTERS, 0);
                                                                        StandardGameActions.burnPermanentToAshHeap(game, card);
                                                                } else {
                                                                        card.set(Attributes.COUNTERS, remaining);
                                                                }
                                                        }))));

        add(cards, CardBuilder.create("102315")
                        .name("Dance with the Devil")
                        .type("Combat")
                        .path("Caine")
                        .disciplines("obf tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.CLOSE)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(allOf(vampireWithAny("obf", "tha"), hasPath("Caine"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.CLOSE)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .maneuverGrant(ManeuverGrant.builder("extra_maneuver")
                                                .direction(CombatRangeDirection.CLOSE)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .bloodCost(1)
                                                .build()))
                                .assignable(allOf(vampireWithAnySuperior("obf", "tha"), hasPath("Caine")))));

        add(cards, MasterWave21Factories.danseMacabre("100491"));

        add(cards, CardBuilder.create("100492")
                        .name("Daring the Dawn")
                        .type("Action Modifier")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .forbidsBlock((g, act, eff, cand) -> cand.optionalCard().map(Card::isVampire).orElse(false))
                                        .onResolution((g, act, eff) -> act.actingMinion()
                                                .ifPresent(v -> StandardGameActions.applyNonCombatAggravatedDamage(g, v, 2))))
                                .assignable(vampireWith("for"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .forbidsBlock((g, act, eff, cand) -> cand.optionalCard().map(Card::isVampire).orElse(false))
                                        .onResolution((g, act, eff) -> act.actingMinion()
                                                .ifPresent(v -> StandardGameActions.applyNonCombatAggravatedDamage(g, v, 1))))
                                .assignable(vampireWithSuperior("for"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100493")
                                        .name("Dark Influences")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(2))));

        add(cards, ActionCardFactories.gainPoolAction(
                                        "100494", "Dark Mirror of the Mind", null,
                                        allOf(isVampire(), hasMinCapacity(8)), 2));

        add(cards, CombatWave9Factories.darkSteel("100495"));

        add(cards, CardBuilder.create("102235")
                                        .name("Dark Web Procurer")
                                        .type("Ally")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .clan("Banu Haqim")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave19Factories.darklingTrickery("100496"));

        add(cards, CombatWave19Factories.darknessWithin("100497"));

        add(cards, ModifierReactionWave18Factories.darksight("100498"));

        add(cards, EquipmentActionWave14Factories.dartmoorEngland("100499"));

        add(cards, CardBuilder.create("100500")
                                        .name("Dauntain Black Magician")
                                        .type("Ally")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .clan("Malkavian antitribu")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Malkavian antitribu"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100501")
                        .name("Dawn Operation")
                        .type("Action Modifier")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> StandardGameActions.applyDawnOperation(
                                                game, action, true)))
                                .assignable(vampireWith("for"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> StandardGameActions.applyDawnOperation(
                                                game, action, false)))
                                .assignable(vampireWithSuperior("for"))
                                .usable(isReady())));

        add(cards, ModifierReactionWave11Factories.dayOperation("100502"));

        add(cards, CombatCardFactories.deadHand("100503"));

        add(cards, CardBuilder.create("102299")
                                        .name("Dead Pool")
                                        .type("Master")
                                        .unique()
                                        .clan("Lasombra")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Lasombra")))))
                                        .trigger(TriggerDefinitionBuilder.create("102299:vampire_leave_ready")
                                                        .name("Dead Pool: Add 1 Counter When Opposing Vampire Leaves Ready in Combat")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> {
                                                                UUID leavingId = context.subjectId();
                                                                if (leavingId == null || !game.hasView(leavingId)) {
                                                                        return;
                                                                }
                                                                View leaving = game.getView(leavingId);
                                                                if (!isVampire().test(game, leaving)) {
                                                                        return;
                                                                }
                                                                trigger.source(game)
                                                                                .filter(dp -> dp.isInPlay()
                                                                                                && !dp.isContested())
                                                                                .ifPresent(dp -> game.view().currentCombat()
                                                                                                .filter(combat -> combat
                                                                                                                .isCombatant(leavingId))
                                                                                                .map(combat -> combat
                                                                                                                .opposingMinionId(
                                                                                                                                leavingId))
                                                                                                .filter(game::hasView)
                                                                                                .map(game::getView)
                                                                                                .filter(opp -> dp.controllerId()
                                                                                                                .equals(
                                                                                                                                opp.optionalId(Attributes.CONTROLLER)
                                                                                                                                                .orElse(null)))
                                                                                                .filter(opp -> hasClan(
                                                                                                                "Lasombra")
                                                                                                                .test(game, opp))
                                                                                                .ifPresent(ignored -> dp.set(
                                                                                                                Attributes.COUNTERS,
                                                                                                                dp.optionalInteger(
                                                                                                                                Attributes.COUNTERS,
                                                                                                                                0)
                                                                                                                                + 1)));
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102299:bleed")
                                                        .name("Dead Pool: Burn 1 Counter for +2 Bleed")
                                                        .use()
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(allOf(
                                                                        isActingMinion(),
                                                                        isBleedAction(),
                                                                        inActionState(
                                                                                        net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                        net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        net.vekn.vtes.enums.ActionState.MODIFY_ACTION,
                                                                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                        net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT,
                                                                                        net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS,
                                                                                        0) >= 1)
                                                        .evaluate((game, av) -> av.provider().ifPresent(dp -> {
                                                                dp.set(Attributes.COUNTERS,
                                                                                Math.max(0, dp.optionalInteger(
                                                                                                Attributes.COUNTERS, 0) - 1));
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        action.set(Attributes.BLEED_AMOUNT,
                                                                                        action.optionalInteger(
                                                                                                        Attributes.BLEED_AMOUNT,
                                                                                                        0) + 2);
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                        .orElse(null),
                                                                                        "+2 bleed");
                                                                });
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102299:votes")
                                                        .name("Dead Pool: Burn 1 Counter for +2 Votes")
                                                        .use()
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(allOf(
                                                                        isReady(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING)))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS,
                                                                                        0) >= 1)
                                                        .argument(OptionChoiceArgument.builder(
                                                                        Attributes.VOTE_SIDE,
                                                                        ArgumentPromptSpec.OptionDomain.CUSTOM)
                                                                        .options(List.of(
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.FOR.name(),
                                                                                                        "For"),
                                                                                        new ArgumentPromptSpec.OptionItem(
                                                                                                        VoteSide.AGAINST.name(),
                                                                                                        "Against")))
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(dp -> av.subject().ifPresent(vamp -> {
                                                                                dp.set(Attributes.COUNTERS,
                                                                                                Math.max(0, dp.optionalInteger(
                                                                                                                Attributes.COUNTERS,
                                                                                                                0) - 1));
                                                                                VoteSide side = VoteSide.valueOf(
                                                                                                av.mandatoryString(
                                                                                                                Attributes.VOTE_SIDE)
                                                                                                                .toUpperCase());
                                                                                game.view().currentReferendum().ifPresent(
                                                                                                ref -> ref.castDirectVotes(
                                                                                                                av.controller().id(),
                                                                                                                vamp.id(),
                                                                                                                side,
                                                                                                                2));
                                                                        })))));

        add(cards, CardBuilder.create("100504")
                        .name("Dead-End Alley")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100504:press")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(1)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.CONTINUE)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(isMinion())));

        add(cards, ModifierReactionFactories.theDeadliestSin("100505"));

        add(cards, ModifierReactionWave18Factories.deadlySecrets("102376"));

        add(cards, MasterCardFactories.dealWithTheDevil("100506"));

        add(cards, CombatWave15Factories.theDeathOfMyConscience("100507"));

        add(cards, CombatWave15Factories.deathOfTheDrum("100508"));

        add(cards, CardBuilder.create("100509")
                                        .name("Death Pact")
                                        .type("Action")
                                        .disciplines("nec")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatWave15Factories.deathSeeker("100510"));

        add(cards, CombatWave9Factories.decapitate("100511"));

        add(cards, CardBuilder.create("100512")
                                        .name("Decompose")
                                        .type("Action")
                                        .disciplines("thn")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("thn"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("thn"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionWave18Factories.deedTheHeartsDesire("100513"));

        add(cards, ActionWave20Factories.deepCoverAgent("100514"));

        add(cards, CardBuilder.create("102219")
                        .name("Deep Ecology")
                        .type("Reaction")
                        .sect(Sect.ANARCH)
                        .disciplines("ani for pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Deep Ecology"))
                                .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Deep Ecology"))
                                .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false))))
                                .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReady(), isLocked(), canPayBlood(1)))
                                .variableBloodCost((game, av) -> 1)));

        add(cards, CardBuilder.create("100515")
                                        .name("Deep Song")
                                        .type("Action")
                                        .frenzy()
                                        .disciplines("ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveDeepSongSuperiorAction))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(allOf(
                                                                        isVampire(), isReady(), canBeAffectedByFrenzy())))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, EquipmentActionWave14Factories.deerRifle("100516"));

        add(cards, ActionWave16Factories.defenderOfTheHaven("100517"));

        add(cards, CardBuilder.create("100518")
                        .name("Deflection")
                        .type("Reaction")
                        .disciplines("dom")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        hasBleedRedirectTarget()))
                                .argument(StandardGameActions.bleedRedirectTargetArgument()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedOnAttach(false)))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        hasBleedRedirectTarget()))
                                .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, CardBuilder.create("100519")
                        .name("Delaying Tactics")
                        .type("Reaction")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ReferendumView::cancel)))
                                .assignable(isVampire())
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        hasActivePoliticalReferendum(),
                                        inReferendumState(ReferendumState.POLLING)))));

        add(cards, CardBuilder.create("100520")
                        .name("Delivery Truck")
                        .type("Equipment")
                        .vehicle()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100521")
                                        .name("Dementation")
                                        .type("Master")
                                        .disciplineMasterEffects("dem")
                                        .gameAction(StandardGameActions.disciplineMaster("dem")));

        add(cards, MasterWave21Factories.demonstration("100522"));
    }

    /**
     * Registers part 2 of LibraryCardsDtoE (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, ReactionWave24Factories.denialOfAphroditesFavor("100523"));

        add(cards, CardBuilder.create("100524")
                        .name("Deny")
                        .type("Action Modifier / Combat")
                        .disciplines("dem")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100524:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("dem")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Deny"))
                                .assignable(vampireWithSuperior("dem"))
                                .usable(allOf(isReady(), canGainStealth()))));

        add(cards, PoliticalWave22Factories.deployTheHand("100525"));

        add(cards, CardBuilder.create("100526")
                                        .name("Depravity")
                                        .type("Master")
                                        .unique()
                                        .poolCost(1)
                                        .attributeEffect(Attributes.STRENGTH, 1)
                                        .actionModifier(LibraryActionModifiers.attachedStealthOnActionKind(
                                                ActionKind.DIABLERIE, 1))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsMinionMatching(
                                                                                        allOf(isReady(), isVampire()))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION)
                                                                        .regions(Region.READY)
                                                                        .candidates(actionView -> actionView.game().views()
                                                                                        .filter(v -> actionView.controllerId()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.CONTROLLER)
                                                                                                                        .orElse(null)))
                                                                                        .filter(v -> isReady().test(
                                                                                                        actionView.game(), v))
                                                                                        .filter(v -> isVampire().test(
                                                                                                        actionView.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                card.set(Attributes.CONTROLLER,
                                                                                                actionView.controllerId());
                                                                                card.set(Attributes.LOCKED, false);
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                target.attachView(card);
                                                                                game.checkContest(card);
                                                                                target.reconcile();
                                                                        }))));

        add(cards, CardBuilder.create("100527")
                                        .name("Derange")
                                        .type("Action")
                                        .clan("Malkavian / Malkavian antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                        isVampire(),
                                                                        hasAnyClan("Malkavian", "Malkavian antitribu")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100528")
                                        .name("Descent into Darkness")
                                        .type("Action")
                                        .disciplines("obt")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obt"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obt"))
                                                        .usable(readyWithBlood(1))));

        add(cards, EquipmentCardFactories.rangedWeapon(
                        "100529", "Desert Eagle", 1, 2, DamageType.NORMAL, false, false, false, 1));

        add(cards, ActionWave16Factories.despiral("100530"));

        add(cards, CardBuilder.create("102377")
                                        .name("Destilaria Estrela da Para\u00edba")
                                        .type("Master")
                                        .location()
                                        .clan("Nosferatu")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))));

        add(cards, ActionWave20Factories.destructiveSecrets("100531"));

        add(cards, ModifierReactionWave11Factories.detectAuthority("100532"));

        add(cards, CardBuilder.create("100533")
                                        .name("Detection")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, ReactionWave25Factories.determine("100534"));

        add(cards, CardBuilder.create("100535")
                                        .name("Development")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100536")
                                        .name("Deviki Prasanta")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .clan("Banu Haqim")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave15Factories.devilChannelBack("100537"));

        add(cards, CombatWave19Factories.devilChannelFeet("100538"));

        add(cards, CombatWave15Factories.devilChannelHands("100539"));

        add(cards, ModifierReactionWave18Factories.devilChannelThroat("100540"));

        add(cards, CardBuilder.create("100541")
                                        .name("D\u00eda de los Muertos")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        (game, subject) -> !game.view().optionalBoolean(
                                                                                        Attributes.DIA_DE_LOS_MUERTOS_PLAYED,
                                                                                        false)))
                                                        .evaluate((game, actionView) -> {
                                                                game.view().set(Attributes.DIA_DE_LOS_MUERTOS_PLAYED, true);
                                                                View ctrl = actionView.controller();
                                                                if (ctrl != null) {
                                                                        ctrl.set(Attributes.DIA_DE_LOS_MUERTOS_ROUND,
                                                                                        game.view().optionalInteger(
                                                                                                        Attributes.ROUND, 0));
                                                                }
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, ReactionWave24Factories.diabolicLure("100542"));

        add(cards, CardBuilder.create("100543")
                                        .name("The Diamond Thunderbolt")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("100544")
                        .name("Din of the Damned")
                        .type("Action Modifier")
                        .clan("Harbinger of Skulls")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100545")
                                        .name("Direct Intervention")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(allOf(
                                                                        inWindow(GameWindow.CANCEL_WINDOW),
                                                                        currentActionIsMinionCard(),
                                                                        canPayPool(1)))
                                                        .evaluate((game, actionView) -> {
                                                                actionView.cancelParent();
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, MasterWave17Factories.dirtyContract("100546"));

        add(cards, ModifierReactionWave11Factories.dirtyLittleSecrets("100547"));

        add(cards, MasterWave17Factories.disPater("100548"));

        add(cards, CardBuilder.create("100549")
                        .name("Disarm")
                        .type("Combat")
                        .disciplines("pot")
                        .attributeEffect(new AttributeEffect() {
                            @Override
                            public String attribute() {
                                return Attributes.STRENGTH;
                            }

                            @Override
                            public String effectLevel() {
                                return Attributes.EFFECT_LEVEL_INFERIOR;
                            }

                            @Override
                            public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                                int base = 1;
                                if (current.value() != null && !current.value().isBlank()) {
                                    try {
                                        base = Integer.parseInt(current.value().trim());
                                    } catch (NumberFormatException ignored) {
                                        // Keep default base
                                    }
                                }
                                return current.alter(Integer.toString(base - 1), "-1 strength from Disarm");
                            }
                        })
                        .attributeEffect(new AttributeEffect() {
                            @Override
                            public String attribute() {
                                return Attributes.STRENGTH;
                            }

                            @Override
                            public String effectLevel() {
                                return Attributes.EFFECT_LEVEL_SUPERIOR;
                            }

                            @Override
                            public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                                int base = 1;
                                if (current.value() != null && !current.value().isBlank()) {
                                    try {
                                        base = Integer.parseInt(current.value().trim());
                                    } catch (NumberFormatException ignored) {
                                        // Keep default base
                                    }
                                }
                                return current.alter(Integer.toString(base - 2), "-2 strength from Disarm");
                            }
                        })
                        .providedGameAction(GameActionDefinitionBuilder.create("100549:burn")
                                .name("Disarm: Burn 3 Blood to Burn Disarm")
                                .use()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(3)))
                                .usable(providerAttachedToSubject())
                                .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject().ifPresent(vamp -> {
                                    StandardGameActions.payBlood(vamp, 3);
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            "burned 3 blood to burn Disarm");
                                }))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.END_OF_ROUND)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            var oppId = combat.opposingMinionId(subject.id());
                                            var opp = game.getView(oppId);
                                            effect.sourceCardId().map(game::getView).ifPresent(card -> {
                                                card.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                                                card.moveTo(Region.IN_PLAY);
                                                opp.attachView(card);
                                                opp.reconcile();
                                                card.optionalId(Attributes.CONTROLLER)
                                                        .map(cid -> game.view().player(cid))
                                                        .ifPresent(PlayerView::reconcile);
                                            });
                                            combat.recordPendingRegionChange(new PendingRegionChange(
                                                    oppId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                        })))
                                .assignable(vampireWith("pot"))
                                .usable(allOf(
                                        inCombatRange(CombatRange.CLOSE),
                                        opposingCombatantIsVampire(),
                                        (game, subject) -> game != null && subject != null
                                                && game.view().currentCombat()
                                                        .filter(combat -> combat.isCombatant(subject.id()))
                                                        .filter(combat -> !combat.isLeavingReadyRegion(subject.id()))
                                                        .map(combat -> {
                                                            var oppId = combat.opposingMinionId(subject.id());
                                                            var opp = game.getView(oppId);
                                                            boolean moreDamage = combat.damageInflictedThisRound(oppId)
                                                                    > combat.damageInflictedThisRound(subject.id());
                                                            boolean oppHasDisarm = opp.attachedViews().stream()
                                                                    .anyMatch(v -> v.isInPlay()
                                                                            && "100549".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                                                            return moreDamage && !oppHasDisarm;
                                                        })
                                                        .orElse(false)))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.END_OF_ROUND)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            var oppId = combat.opposingMinionId(subject.id());
                                            var opp = game.getView(oppId);
                                            effect.sourceCardId().map(game::getView).ifPresent(card -> {
                                                card.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
                                                card.moveTo(Region.IN_PLAY);
                                                opp.attachView(card);
                                                opp.reconcile();
                                                card.optionalId(Attributes.CONTROLLER)
                                                        .map(cid -> game.view().player(cid))
                                                        .ifPresent(PlayerView::reconcile);
                                            });
                                            combat.recordPendingRegionChange(new PendingRegionChange(
                                                    oppId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                        })))
                                .assignable(vampireWithSuperior("pot"))
                                .usable(allOf(
                                        inCombatRange(CombatRange.CLOSE),
                                        opposingCombatantIsVampire(),
                                        (game, subject) -> game != null && subject != null
                                                && game.view().currentCombat()
                                                        .filter(combat -> combat.isCombatant(subject.id()))
                                                        .filter(combat -> !combat.isLeavingReadyRegion(subject.id()))
                                                        .map(combat -> {
                                                            var oppId = combat.opposingMinionId(subject.id());
                                                            var opp = game.getView(oppId);
                                                            boolean moreDamage = combat.damageInflictedThisRound(oppId)
                                                                    > combat.damageInflictedThisRound(subject.id());
                                                            boolean oppHasDisarm = opp.attachedViews().stream()
                                                                    .anyMatch(v -> v.isInPlay()
                                                                            && "100549".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                                                            return moreDamage && !oppHasDisarm;
                                                        })
                                                        .orElse(false)))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100550")
                        .name("Disarming Presence")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("pre"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("pre"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100551")
                        .name("Discern")
                        .type("Power")
                        .disciplines("jud")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("jud"))
                                .usable(isReady())));

        add(cards, ActionWave16Factories.discipleOfLazarus("100552"));

        add(cards, CombatUtilityFactories.disease("100553"));

        add(cards, CombatWave15Factories.disengage("100554"));

        add(cards, CombatWave19Factories.disguisedWeapon("100555"));

        add(cards, ActionCardFactories.dismembermentOfOsiris("100556"));

        add(cards, CardBuilder.create("100557")
                        .name("Disputed Territory")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.anyInPlayLocationTargetArgument(Attributes.TARGET_CARD))
                                        .term(StandardGameActions.anyActivePlayerTargetArgument(Attributes.TARGET_PLAYER))
                                        .resolvePassed(StandardGameActions::resolveDisputedTerritory))
                                .assignable(isVampire())
                                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(isLocationPermanent())))));

        add(cards, CombatUtilityFactories.dissolution("100558"));

        add(cards, CardBuilder.create("100559")
                                        .name("Distant Friend")
                                        .type("Action")
                                        .disciplines("dom pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("dom", "pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("dom", "pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, EquipmentActionWave14Factories.distraction("100560"));

        add(cards, ActionCardFactories.diveBomb("100561"));

        add(cards, CardBuilder.create("100562")
                                        .name("Dive into Madness")
                                        .type("Action")
                                        .disciplines("dem")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dem"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("dem"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100563")
                        .name("Diversion")
                        .type("Combat")
                        .sect(Sect.ANARCH)
                        .disciplines("cel for tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                                .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                                .usable(canGainLimitedAdditionalStrike()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(2)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                                .usable(hasPendingDamage()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100563:tha")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("100563:tha", 1))
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))));

        add(cards, PoliticalWave13Factories.diversity("100564"));

        add(cards, ModifierReactionWave11Factories.divineImage("100565"));

        add(cards, CardBuilder.create("100566")
                                        .name("Divine Sign")
                                        .type("Action")
                                        .disciplines("nec")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 3 of LibraryCardsDtoE (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100567")
                        .name("Dodge")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("100567:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .delayReplacementAfterCombat()
                                .assignable(isMinion())));

        add(cards, CardBuilder.create("100568")
                                        .name("Dog Pack")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .life(1)
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .combatModifier(LibraryActionModifiers.dogPackNegateCombatEnds())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 2, 1,
                                                                                                        null)))
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102353")
                        .name("Dogged Pursuit")
                        .type("Reaction")
                        .clan("Ravnos")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                        .resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ALWAYS,
                                                (game, action, effect) -> StandardGameActions.applyDoggedPursuitResolution(
                                                        game, action, effect, false))))
                                .assignable(allOf(vampireWith("ani"), hasClan("Ravnos")))
                                .usable(StandardGameActions::canMinionAttemptUnlockBlock)
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                        .resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ALWAYS,
                                                (game, action, effect) -> StandardGameActions.applyDoggedPursuitResolution(
                                                        game, action, effect, true))))
                                .assignable(allOf(vampireWithSuperior("ani"), hasClan("Ravnos")))
                                .usable(StandardGameActions::canMinionAttemptUnlockBlock)
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create(StandardGameActions.DOGGED_PURSUIT_INTERCEPT)
                                .name("Dogged Pursuit: Burn for +1 Intercept")
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Dogged Pursuit")
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isVampire())
                                .usable(allOf(isReadyToReact(), canGainIntercept()))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && Optional.of(subject.id()).equals(provider.attachedToId()))));

        add(cards, PoliticalWave22Factories.dogsOfWar("100569"));

        add(cards, CardBuilder.create("100570")
                        .name("Domain Challenge")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .resolvePassed(StandardGameActions::resolveDomainChallenge))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionWave18Factories.domainOfEvernight("100571"));

        add(cards, CardBuilder.create("102316")
                        .name("Dominant Personality")
                        .type("Action Modifier")
                        .path("Power and the Inner Voice")
                        .disciplines("pot pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .conditionalDelta(
                                                Attributes.INTERCEPT,
                                                -1,
                                                "-1 intercept from Dominant Personality",
                                                StandardGameActions.currentBlockAttemptActive()))
                                .assignable(allOf(vampireWithAny("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT), hasBlockingMinion())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                                .assignable(allOf(vampireWithAnySuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(isReady(), asActionIsAnnounced()))
                                .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))));

        add(cards, CardBuilder.create("100572")
                                        .name("Dominate")
                                        .type("Master")
                                        .disciplineMasterEffects("dom")
                                        .gameAction(StandardGameActions.disciplineMaster("dom")));

        add(cards, CardBuilder.create("100573")
                                        .name("Dominate Kine")
                                        .type("Action")
                                        .disciplines("dom")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                resolveBleedAction(game, action);
                                                                        }))
                                                        .assignable(vampireWith("dom"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                action.optionalId(Attributes.TARGET_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(loc -> action
                                                                                                                .actingPlayer()
                                                                                                                .ifPresent(player -> StandardGameActions
                                                                                                                                .transferPermanentControl(
                                                                                                                                                game,
                                                                                                                                                loc,
                                                                                                                                                player)));
                                                                        }))
                                                        .argument(StandardGameActions.stealLocationTargetArgument())
                                                        .assignable(vampireWithSuperior("dom"))
                                                        .usable(allOf(
                                                                readyWithBlood(2),
                                                                (game, subject) -> game != null && subject != null
                                                                                        && existsViewMatching(allOf(
                                                                                                        isLocationPermanent(),
                                                                                                        (g, v) -> !subject
                                                                                                                        .controllerId()
                                                                                                                        .equals(v.controllerId())))
                                                                                                        .test(game, subject)))));

        add(cards, MasterWave21Factories.dominion("100574"));

        add(cards, CardBuilder.create("100575")
                        .name("Donate")
                        .type("Power")
                        .disciplines("mar")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(imbuedWith("mar"))
                                .usable(allOf(isReady(), canPayConviction(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction()
                                .assignable(imbuedWith("mar"))
                                .usable(allOf(isReady(), canPayConviction(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("mar"))
                                .usable(canPayConviction(1))));

        add(cards, CombatWave9Factories.donnybrook("100576"));

        add(cards, CardBuilder.create("102220")
                                        .name("Double Deuce")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .stealth(1)
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, MasterWave17Factories.doubleSpiralCorporation("102378"));

        add(cards, CardBuilder.create("100577")
                        .name("Dr. Marisa Fletcher, CDC")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, ModifierReactionWave11Factories.draba("100578"));

        add(cards, CardBuilder.create("100579")
                                        .name("Draeven Softfoot")
                                        .type("Ally")
                                        .life(1)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .clan("Kiasyd")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Kiasyd"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave19Factories.dragonsBreathRounds("100580"));

        add(cards, CardBuilder.create("100581")
                        .name("Dragonbound")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CombatCardFactories.drainEssence("100582"));

        add(cards, PoliticalWave22Factories.dramaticUpheaval("100583"));

        add(cards, ModifierCombatWave25Factories.draughtOfTheSoul("100584"));

        add(cards, CardBuilder.create("100585")
                        .name("Drawing Out the Beast")
                        .type("Combat")
                        .frenzy()
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.drawingOutTheBeastEffect("100585:inf", false))
                                .assignable(vampireWith("ani"))
                                .usable(allOf(
                                        LibraryCombatHelpers::isOpposingCombatantVampire,
                                        opposingCombatantCanBeAffectedByFrenzy(),
                                        (game, subject) -> game != null && subject != null
                                                && !subject.isUsedInCombat("100585")
                                                && game.view().currentCombat()
                                                        .filter(c -> c.round() == 1)
                                                        .isPresent()))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombat("100585"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.drawingOutTheBeastEffect("100585:sup", true))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(allOf(
                                        LibraryCombatHelpers::isOpposingCombatantVampire,
                                        opposingCombatantCanBeAffectedByFrenzy(),
                                        (game, subject) -> game != null && subject != null
                                                && !subject.isUsedInCombat("100585")
                                                && game.view().currentCombat()
                                                        .filter(c -> c.round() == 1)
                                                        .isPresent()))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombat("100585")))));

        add(cards, ModifierReactionFactories.dreadGaze("100586"));

        add(cards, CardBuilder.create("102317")
                                        .name("Dread Mastiff")
                                        .type("Retainer")
                                        .path("Caine")
                                        .subtype("Animal")
                                        .life(2)
                                        .disciplines("ani")
                                        .bloodCost(1)
                                        .retainerCombatDamage(1, true)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(allOf(vampireWith("ani"), hasPath("Caine")))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(allOf(vampireWithSuperior("ani"), hasPath("Caine")))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102317:press")
                                                        .name("Dread Mastiff: 1 Optional Press")
                                                        .combat(CombatEffectDefinition.builder("102317:press_eff")
                                                                        .duration(CombatEffectDuration.ROUND)
                                                                        .initialUses(1)
                                                                        .usableSteps(CombatStep.PRESS)
                                                                        .pressGrant(PressGrant.builder("press")
                                                                                        .direction(PressDirection.EITHER)
                                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .onAttach((game, combat, effect) -> effect
                                                                                        .optionalId(Attributes.SOURCE_CARD)
                                                                                        .filter(game::hasView)
                                                                                        .map(game::getView)
                                                                                        .ifPresent(retainer -> retainer
                                                                                                        .markUsedInCombat("102317:press"))))
                                                        .assignable(isMinion())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalInteger(Attributes.LIFE, 0) > 0
                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR.equals(
                                                                                        provider.optionalString(
                                                                                                        Attributes.EFFECT_LEVEL)
                                                                                                        .orElse(null))
                                                                        && subject.id().equals(provider
                                                                                        .optionalId(Attributes.ATTACHED_TO)
                                                                                        .orElse(null))
                                                                        && !provider.isUsedInCombat("102317:press"))));

        add(cards, ActionWave20Factories.dreamWorld("100587"));

        add(cards, CardBuilder.create("100588")
                                        .name("Dreams of the Sphinx")
                                        .type("Master")
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100588:hand_size")
                                                        .name("Dreams of the Sphinx: +2 Hand Size")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(card.controllerId());
                                                                                ctrl.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                                                                                                ctrl.optionalInteger(
                                                                                                                Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD,
                                                                                                                0) + 2);
                                                                                lockAndTickDreamsOfTheSphinx(game, card);
                                                                                game.queue().push(Events
                                                                                                .drawToHandsize(ctrl.id()));
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100588:gain_pool")
                                                        .name("Dreams of the Sphinx: Gain 1 Pool (Edge)")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                                                        && isActivePlayer().test(game, subject)
                                                                        && Optional.of(subject.id()).equals(game.view()
                                                                                        .optionalId(Attributes.EDGE_HOLDER)))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(card.controllerId());
                                                                                ctrl.set(Attributes.POOL, ctrl.pool() + 1);
                                                                                lockAndTickDreamsOfTheSphinx(game, card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100588:add_blood")
                                                        .name("Dreams of the Sphinx: +1 Blood to Uncontrolled Vampire")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.views().anyMatch(v -> v.optionalEnum(
                                                                                        Attributes.REGION, Region.class,
                                                                                        null) == Region.UNCONTROLLED
                                                                                        && subject.id().equals(v.optionalId(
                                                                                                        Attributes.CONTROLLER)
                                                                                                        .orElse(null))
                                                                                        && isVampire().test(game, v)))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_CARD, isVampire()))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                actionView.optionalId(Attributes.TARGET_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(v -> v.set(
                                                                                                                Attributes.BLOOD,
                                                                                                                v.optionalInteger(
                                                                                                                                Attributes.BLOOD,
                                                                                                                                0)
                                                                                                                                + 1));
                                                                                lockAndTickDreamsOfTheSphinx(game, card);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, CardBuilder.create("100589")
                                        .name("Drink the Blood of Ahriman")
                                        .type("Action")
                                        .clan("Lasombra")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, MasterWave17Factories.dropPointNetwork("100590"));

        add(cards, EquipmentActionWave14Factories.drumOfXipeTotec("100591"));

        add(cards, CardBuilder.create("100592")
                                        .name("Dual Form")
                                        .type("Action")
                                        .disciplines("pro")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pro"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pro"))
                                                        .usable(readyWithBlood(2))));

        add(cards, RetainerWave25Factories.dumaRafiki("100593"));

        add(cards, CardBuilder.create("100594")
                                        .name("Dummy Corporation")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(StandardGameActions.dummyCorporationReduceBleed()));

        add(cards, CardBuilder.create("100595")
                        .name("Dusk Work")
                        .type("Action Modifier")
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfSect(Sect.LAIBON))
                                .usable(isReady())));

        add(cards, CombatCardFactories.dustToDust("100596"));

        add(cards, CardBuilder.create("100597")
                        .name("Dust Up")
                        .type("Combat")
                        .sect(Sect.ANARCH)
                        .disciplines("ani cel pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "100597:ani", 1, DamageType.NORMAL, false, true, false)))
                                .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("100597:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build())
                                        .limitedAdditionalStrike(true)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                                combat.addLimitedAdditionalStrike(subject.id());
                                            }
                                        })))
                                .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                                "100597:pot", 2, DamageType.NORMAL, false)))
                                .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))));

        add(cards, CardBuilder.create("100598")
                        .name("Eagle's Sight")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Eagle's Sight"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .ignoresBlockingRestrictions())
                                .assignable(vampireWithSuperior("aus"))
                                .usable(canDeclareCrossTableBlock())));

        add(cards, ModifierReactionFactories.earsOfTheHare("100599"));

        add(cards, CardBuilder.create("100600")
                        .name("Earth Control")
                        .type("Action Modifier")
                        .disciplines("pro")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Earth Control"))
                                .assignable(vampireWith("pro"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 2, "+2 stealth from Earth Control"))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))));

        add(cards, CardBuilder.create("100601")
                        .name("Earth Meld")
                        .type("Combat")
                        .disciplines("pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("100601:sce", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("pro")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("100601:sce_sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) ->
                                                        striker.set(Attributes.LOCKED, false))
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))));

        add(cards, CombatCardFactories.earthSwords("100602"));

        add(cards, ActionWave20Factories.earthFeeder("100603"));

        add(cards, CombatCardFactories.earthshock("100604"));

        add(cards, PoliticalWave22Factories.eatTheRich("100605"));

        add(cards, MasterWave21Factories.ebonyFoxHunt("100606"));
    }

    /**
     * Registers part 4 of LibraryCardsDtoE (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100607")
                                        .name("Eccentric Billionaire")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(2)
                                        .clan("Toreador antitribu")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Toreador antitribu"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100608")
                        .name("Echo of Harmonies")
                        .type("Action Modifier")
                        .disciplines("mel pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("pre"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("mel"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("mel"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100609")
                                        .name("Ecoterrorists")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Gangrel")
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        2, controlsMinionMatching(allOf(isReady(), hasClan("Gangrel")))))
                                        .providedGameAction(StandardGameActions.ecoterroristsAddBlood()));

        add(cards, ModifierReactionFactories.ecstasy("100610"));

        add(cards, CardBuilder.create("100611")
                                        .name("Ecstatic Agony")
                                        .type("Action")
                                        .disciplines("aus")
                                        .combatModifier(LibraryActionModifiers.ecstaticAgonyStrength())
                                        .combatEffect(CombatEffectDefinition.builder("100611:press")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .pressGrant(PressGrant.builder("100611:press")
                                                                        .direction(PressDirection.CONTINUE)
                                                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                        .usableWhen((game, combat, minion, source) -> combat instanceof CombatView cv
                                                                                        && minion != null
                                                                                        && source != null
                                                                                        && Attributes.EFFECT_LEVEL_SUPERIOR
                                                                                                        .equals(source.optionalString(
                                                                                                                        Attributes.EFFECT_LEVEL)
                                                                                                                        .orElse(null))
                                                                                        && cv.damageInflictedThisRound(
                                                                                                        minion.id()) > 0)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> LibraryActionHelpers
                                                                                        .resolvePreternaturalStrength(
                                                                                                        game,
                                                                                                        action,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("aus"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> LibraryActionHelpers
                                                                                        .resolvePreternaturalStrength(
                                                                                                        game,
                                                                                                        action,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("aus"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, AllyRetainerFactories.ectuOperative("102237"));

        add(cards, CardBuilder.create("100612")
                        .name("Edge Explosion")
                        .type("Event")
                        .gehenna()
                        .banned()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("100613")
                        .name("Edge of the World")
                        .type("Action Modifier")
                        .clan("Guruhi")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Guruhi"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100614")
                                        .name("Edge Vitiation")
                                        .type("Action")
                                        .disciplines("ser")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ActionWave16Factories.edgedIllusion("100615"));

        add(cards, CardBuilder.create("100616")
                                        .name("Effective Management")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(hasCardsInCrypt())
                                                        .evaluate((game, actionView) -> {
                                                                actionView.controller().as(PlayerView.class).drawCryptCard();
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, CardBuilder.create("100617")
                        .name("Elder Impersonation")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Elder Impersonation"))
                                .assignable(vampireWith("obf"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach(StandardGameActions.failCurrentBlockOnAttach())
                                        .forbidsBlock(StandardGameActions.forbidTargetMinionBlock()))
                                .assignable(vampireWithSuperior("obf"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion()))));

        add(cards, CardBuilder.create("100618")
                        .name("Elder Intervention")
                        .type("Reaction")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Elder Intervention"))
                                .delayReplacementAfterAction()
                                .assignable(isVampire())
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        canGainIntercept(),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .map(a -> a.attachedEffects().stream().noneMatch(e ->
                                                        java.util.Optional.of(subject.id()).equals(e.subjectId())
                                                                && "101343".equals(e.optionalCardId().orElse(null))))
                                                .orElse(false)))));

        add(cards, ReactionWave24Factories.elderKindredNetwork("100619"));

        add(cards, CardBuilder.create("100620")
                                        .name("Elder Library")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .unique()
                                        .attributeEffect(Attributes.HAND_SIZE, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                StandardGameActions.putPlayedMasterInPlay(game, actionView,
                                                                                player);
                                                        })));

        add(cards, ReactionWave25Factories.elderMichaelissHold("100621"));

        add(cards, ModifierReactionWave11Factories.theEldestAreKholo("100622"));

        add(cards, PoliticalWave22Factories.theEldestCommandUndeath("100623"));

        add(cards, CombatWave15Factories.eldritchGlimmer("100624"));

        add(cards, CombatWave19Factories.elementalStoicism("100625"));

        add(cards, AllyRetainerFactories.elephantGuardian("100626"));

        add(cards, CardBuilder.create("100627")
                        .name("Elixir of Distillation")
                        .type("Equipment")
                        .sect(Sect.ANARCH)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionWave11Factories.eludingTheArmsOfMorpheus("100628"));

        add(cards, CardBuilder.create("100629")
                                        .name("Elysian Fields")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Lasombra")
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        2, controlsMinionMatching(allOf(isReady(), hasClan("Lasombra")))))
                                        .providedGameAction(StandardGameActions.locationStealthUse(
                                                        StandardGameActions.ELYSIAN_FIELDS_STEALTH,
                                                        "Elysian Fields",
                                                        hasClan("Lasombra"),
                                                        true)));

        add(cards, MasterWave21Factories.elysiumSforzescoCastle("100630"));

        add(cards, CardBuilder.create("100631")
                                        .name("Elysium: The Arboretum")
                                        .type("Master")
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100632")
                                        .name("Elysium: The Palace of Versailles")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100632:votes")
                                                        .name("Elysium: The Palace of Versailles (+1 Vote per Titled Camarilla)")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.view().currentReferendum()
                                                                                        .filter(ref -> ref
                                                                                                        .state() == ReferendumState.POLLING)
                                                                                        .isPresent())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                ReferendumView ref = game.view()
                                                                                                .currentReferendum()
                                                                                                .orElse(null);
                                                                                if (ref == null) {
                                                                                        return;
                                                                                }
                                                                                card.set(Attributes.LOCKED, true);
                                                                                String existing = ref.optionalString(
                                                                                                Attributes.VERSAILLES_BONUS_PLAYERS)
                                                                                                .orElse("");
                                                                                String ctrlStr = card.controllerId().toString();
                                                                                ref.set(Attributes.VERSAILLES_BONUS_PLAYERS,
                                                                                                existing.isBlank() ? ctrlStr
                                                                                                                : existing + "," + ctrlStr);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, ModifierReactionFactories.emboldenedCouncilor("102379"));

        add(cards, ActionWave16Factories.theEmbrace("100633"));

        add(cards, CardBuilder.create("100634")
                                        .name("Emerald Legionnaire")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(2)
                                        .strength(2)
                                        .bleed(1)
                                        .unique()
                                        .clan("Harbinger of Skulls")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Harbinger of Skulls"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionWave16Factories.emergencyPowers("100635"));

        add(cards, CardBuilder.create("100636")
                                        .name("Emergency Preparations")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("100637")
                                        .name("Emergency Rations")
                                        .type("Action")
                                        .clan("Nagaraja")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Nagaraja"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100638")
                        .name("Emissary")
                        .type("Action Modifier")
                        .title(Title.BARON)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102318")
                        .name("Empires Fall")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.empiresFallPlayersArgument())
                                        .resolvePassed(StandardGameActions::resolveEmpiresFall))
                                .assignable(vampireOfSect(Sect.SABBAT))
                                .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionFactories.empoweringThePuppetKing("100639"));

        add(cards, CardBuilder.create("100640")
                                        .name("Enchant Kindred")
                                        .type("Action")
                                        .disciplines("pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game,
                                                                                        action) -> addBloodToUncontrolledTarget(
                                                                                                        action, 2)))
                                                        .argument(StandardGameActions.youngerUncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_CARD))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                hasYoungerUncontrolledVampire()))));

        add(cards, EquipmentCardFactories.enchantedMarionette("100641"));

        add(cards, CardBuilder.create("102221")
                        .name("Enchanting Gaze")
                        .type("Action Modifier")
                        .disciplines("pre pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Enchanting Gaze"))
                                .assignable(vampireWithAll("pre", "pro"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Enchanting Gaze")
                                        .onAttach((game, action, effect) -> action.set(Attributes.ENCHANTING_GAZE_FAIL_USES,
                                                action.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0) + 1)))
                                .assignable(vampireWithAllSuperior("pre", "pro"))
                                .usable(isReady())));

        add(cards, ActionCardFactories.enforcer("100642"));

        add(cards, EquipmentActionWave14Factories.englingFury("100643"));

        add(cards, CardBuilder.create("102238")
                        .name("Enhanced Coagulant")
                        .type("Equipment")
                        .subtype("Weapon")
                        .poolCost(1)
                        .trigger(LibraryActionModifiers.enhancedCoagulantHuntCleanupTrigger())
                        .weapon(WeaponDefinition.builder(
                                StrikeDefinition.builder("102238:strike", StrikeKind.WEAPON_STRIKE)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId("102238")
                                                        .damageType(DamageType.NORMAL)
                                                        .initialAmount(3)
                                                        .unpreventable(true)
                                                        .build());
                                            }
                                            if (source != null) {
                                                View opposingMinion = game.getView(combat.opposingMinionId(striker.id()));
                                                if (isVampire().test(game, opposingMinion)) {
                                                    source.set(Attributes.ATTACHED_TO, opposingMinion.id());
                                                    source.set(Attributes.CONTROLLER, opposingMinion.controllerId());
                                                    source.set(Attributes.COAGULANT_PENALTY, true);
                                                    game.reconcile();
                                                }
                                            }
                                        })
                                        .build()))
                        .costModifier(ctx -> {
                            View actor = ctx.payingMinion();
                            Card played = ctx.card();
                            if (ctx.game() == null || actor == null || played == null) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            boolean requiresDiscipline = Disciplines.ALL.stream()
                                    .anyMatch(d -> played.get(d) != null);
                            if (!requiresDiscipline) {
                                return CostModifier.CostDelta.ZERO;
                            }
                            boolean hasPenalty = actor.attachedViews().stream()
                                    .anyMatch(v -> v.isInPlay()
                                            && !v.isContested()
                                            && "102238".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                            && v.optionalBoolean(Attributes.COAGULANT_PENALTY, false));
                            return hasPenalty ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                        })
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100644")
                        .name("Enhanced Senses")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Enhanced Senses"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Enhanced Senses"))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("100645")
                        .name("Enkil Cog")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(isVampire(), hasMinCapacity(10)))
                                .usable(isReady())));

        add(cards, MasterWave12Factories.ennoiasTheater("100646"));
    }

    /**
     * Registers part 5 of LibraryCardsDtoE (44 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100647")
                                        .name("Enrage")
                                        .type("Action")
                                        .frenzy()
                                        .disciplines("pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ReactionWave24Factories.ensconced("100648"));

        add(cards, ModifierReactionFactories.ensemble("100649"));

        add(cards, CardBuilder.create("102319")
                        .name("Ensnare a Beast")
                        .type("Reaction")
                        .path("Caine")
                        .disciplines("ani cel")
                        .combatEffect(CombatEffectDefinition.builder("102319:combat")
                                .duration(CombatEffectDuration.COMBAT)
                                .costModifier(context -> {
                                    if (context == null || context.game() == null || context.payingMinion() == null
                                            || context.card() == null) {
                                        return CostModifier.CostDelta.ZERO;
                                    }
                                    boolean isStrikeCard = context.card().definedCombatEffectDefinitions().stream()
                                            .anyMatch(d -> d.strikeDefinition().isPresent());
                                    if (!isStrikeCard) {
                                        return CostModifier.CostDelta.ZERO;
                                    }
                                    boolean affected = context.game().view().currentCombat()
                                            .map(c -> c.attachedEffects().stream().anyMatch(e ->
                                                    "102319:combat".equals(e.definition().id())
                                                            && Optional.of(context.payingMinion().id()).equals(e.subjectId())))
                                            .orElse(false);
                                    return affected ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                                }))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ensnare a Beast"))
                                .assignable(allOf(vampireWithAny("ani", "cel"), hasPath("Caine")))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Ensnare a Beast")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.ACTING_MINION, "102319:combat")))
                                .assignable(allOf(vampireWithAnySuperior("ani", "cel"), hasPath("Caine")))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("102320")
                                        .name("Enthrall")
                                        .type("Action")
                                        .path("Cathari")
                                        .disciplines("obf pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(allOf(vampireWithAny("obf", "pre"), hasPath("Cathari")))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction(StandardGameActions::resolveEnthrallSuperior))
                                                        .assignable(allOf(
                                                                vampireWithAnySuperior("obf", "pre"),
                                                                hasPath("Cathari")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ActionWave16Factories.enticement("100650"));

        add(cards, CombatCardFactories.entombment("100651"));

        add(cards, CardBuilder.create("100652")
                                        .name("Entrancement")
                                        .type("Action")
                                        .disciplines("pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWith("pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(ally -> action.actingPlayer()
                                                                                                        .ifPresent(player -> StandardGameActions
                                                                                                                        .transferAllyControl(
                                                                                                                                        game,
                                                                                                                                        ally,
                                                                                                                                        player)))))
                                                        .argument(StandardGameActions.stealAllyTargetArgument())
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasOtherPlayerAlly()))));

        add(cards, ActionCardFactories.entrenching("100653"));

        add(cards, MasterWave21Factories.ephor("100654"));

        add(cards, CardBuilder.create("100655")
                                        .name("Epiphany")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(2)
                                                                        .directed(false)
                                                                        .resolveAction(StandardGameActions::resolveEpiphanyAction))
                                                        .assignable(allOf(isVampire(), not(isAdvanced()), not(isMerged())))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100656")
                                        .name("The Erciyes Fragments")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100657")
                        .name("Erebus Mask")
                        .type("Equipment")
                        .clan("Harbinger of Skulls")
                        .poolCost(1)
                        .burnOption()
                        .unique()
                        .attributeEffect(Attributes.STEALTH, 1,
                                host -> "Harbinger of Skulls".equals(host.value(Attributes.CLAN).value()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100658")
                                        .name("Erosion")
                                        .type("Action")
                                        .disciplines("qui")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("qui"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("qui"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatWave15Factories.eruptionOfVitae("100659"));

        add(cards, EquipmentActionWave14Factories.esbat("100660"));

        add(cards, AllyRetainerFactories.escapedMentalPatient("100661"));

        add(cards, MasterWave12Factories.esgrima("100662"));

        add(cards, CardBuilder.create("100663")
                                        .name("Esprit de Corps")
                                        .type("Action")
                                        .disciplines("pot pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("pot", "pre"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("pot", "pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionWave11Factories.esteem("100664"));

        add(cards, CardBuilder.create("100665")
                                        .name("The Eternal Mask")
                                        .type("Action")
                                        .disciplines("ser")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ser"))
                                                        .usable(readyWithBlood(1))));

        add(cards, ActionWave20Factories.eternalVigilance("100666"));

        add(cards, MasterWave12Factories.theEternalsOfSirius("100667"));

        add(cards, ReactionWave24Factories.evilEye("100668"));

        add(cards, CardBuilder.create("100669")
                                        .name("Ex Nihilo")
                                        .type("Action")
                                        .disciplines("nec")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("nec"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("nec"))
                                                        .usable(readyWithBlood(1))));

        add(cards, ModifierReactionWave11Factories.excellentThirst("100670"));

        add(cards, PoliticalWave13Factories.exclusionPrinciple("100671"));

        add(cards, PoliticalWave13Factories.excommunication("100672"));

        add(cards, ActionWave20Factories.exile("100673"));

        add(cards, CombatWave25Factories.expiate("100674"));

        add(cards, CardBuilder.create("102276")
                        .name("Expulsion")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                                .entityTypes(EntityType.CARD, EntityType.MINION)
                                                .candidates(av -> av.game().views()
                                                        .filter(v -> v.isInPlay()
                                                                && !v.isContested()
                                                                && isMinion().test(av.game(), v))
                                                        .map(View::id)
                                                        .toList())
                                                .selections(0, 2)
                                                .build())
                                        .resolvePassed((game, ref) -> {
                                            String raw = ref.optionalString(Attributes.TARGET_MINIONS).orElse("");
                                            if (raw.isBlank()) {
                                                return;
                                            }
                                            UUID callerPlayerId = ref.callingPlayer().map(PlayerView::id).orElse(null);
                                            for (String token : raw.split(",")) {
                                                String trimmed = token.trim();
                                                if (!trimmed.isEmpty()) {
                                                    UUID minionId = UUID.fromString(trimmed);
                                                    game.views()
                                                            .filter(v -> minionId.equals(v.id()))
                                                            .findFirst()
                                                            .ifPresent(v -> TimedMinionRestrictions.applySilence(
                                                                    v, EffectDuration.END_OF_TURN, callerPlayerId, "102276"));
                                                }
                                            }
                                        }))
                                .assignable(vampireWithTitle(Title.PRIMOGEN, Title.PRINCE))
                                .usable(isReadyAndUnlocked())));

        add(cards, ReactionWave24Factories.extortion("100675"));

        add(cards, CardBuilder.create("100676")
                                        .name("Extremis Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CombatCardFactories.exudingBlood("100677"));

        add(cards, CardBuilder.create("100678")
                        .name("Eye of Hazimel")
                        .type("Equipment")
                        .poolCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(3))));

        add(cards, CombatWave15Factories.eyeOfUnforgivingHeaven("100679"));

        add(cards, CardBuilder.create("100680")
                        .name("Eyes of Argus")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from Eyes of Argus"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject())
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        not(isAwakeForCurrentAction()),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, CombatWave23Factories.eyesOfBlades("100681"));

        add(cards, CardBuilder.create("100682")
                        .name("Eyes of Chaos")
                        .type("Action Modifier")
                        .disciplines("dem")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Eyes of Chaos"))
                                .assignable(vampireWith("dem"))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Eyes of Chaos"))
                                .assignable(vampireWithSuperior("dem"))
                                .usable(allOf(isReady(), isBleedAction()))));

        add(cards, ModifierReactionWave11Factories.eyesOfTheBeast("100683"));

        add(cards, ModifierReactionFactories.eyesOfTheDead("100684"));

        add(cards, ModifierReactionFactories.eyesOfTheNight("100685"));

        add(cards, ModifierReactionWave11Factories.eyesOfTheSerpent("100686"));

        add(cards, CardBuilder.create("102222")
                        .name("Eyes of the Wild")
                        .type("Reaction")
                        .clan("Gangrel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                        .resolutionEffect(new ActionResolutionEffect(ActionResolutionTiming.ALWAYS,
                                                (game, action, effect) -> {
                                                    boolean blockedByThis = action.outcome().orElse(ActionOutcome.FAILED)
                                                            == ActionOutcome.BLOCKED
                                                            && effect.subjectId().equals(action.blockingMinionId());
                                                    if (!blockedByThis) {
                                                        effect.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                                                    }
                                                })))
                                .assignable(vampireOfClan("Gangrel"))
                                .usable(StandardGameActions::canMinionAttemptUnlockBlock)));
    }
}
