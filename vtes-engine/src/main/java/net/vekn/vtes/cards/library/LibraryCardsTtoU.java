package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.EquipmentActionWave14Factories;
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
import net.vekn.vtes.effects.ModifierReactionWave25Factories;
import net.vekn.vtes.effects.PendingRegionChange;
import net.vekn.vtes.effects.PoliticalCardFactories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Value;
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
 * Library cards sorted T–U (ignoring leading "The ").
 */
public final class LibraryCardsTtoU {

    private LibraryCardsTtoU() {
    }

    /**
     * Registers part 1 of LibraryCardsTtoU (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, MasterWave12Factories.tabrizAssembly("101924"));

        add(cards, CardBuilder.create("101925")
                        .name("Tainted Spring")
                        .type("Action Modifier")
                        .disciplines("ani")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("ani"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("ani"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, ReactionWave24Factories.taintedVitae("101926"));

        add(cards, MasterWave21Factories.tajdid("101927"));

        add(cards, ModifierCombatWave25Factories.takingTheSkinMinion("101928"));

        add(cards, ReactionWave24Factories.takingTheSkinVulture("101929"));

        add(cards, CardBuilder.create("101930")
                                        .name("Talaq, The Immortal")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(3)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101931")
                        .name("Talbot's Chainsaw")
                        .type("Equipment")
                        .poolCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(3))));

        add(cards, CardBuilder.create("101932")
                        .name("Talith")
                        .type("Equipment")
                        .clan("Ravnos")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Ravnos"))
                                .usable(isReadyAndUnlocked())));

        add(cards, MasterWave12Factories.talonsOfTheDead("101933"));

        add(cards, CombatWave15Factories.tamingTheBeast("101934"));

        add(cards, CardBuilder.create("101935")
                        .name("Tangle Atropos' Hand")
                        .type("Action Modifier")
                        .disciplines("tem pot")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("pot"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("tem"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("tem"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101936")
                        .name("Tapestry of Blood")
                        .type("Equipment")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101937")
                                        .name("Tara, The Hollow One")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(2)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .clan("Ravnos")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Ravnos"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave23Factories.targetHand("101938"));

        add(cards, CombatWave23Factories.targetHead("101939"));

        add(cards, CombatWave23Factories.targetLeg("101940"));

        add(cards, CombatWave23Factories.targetRetainer("101941"));

        add(cards, CardBuilder.create("101942")
                        .name("Target Vitals")
                        .type("Combat")
                        .aim()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101942:aim")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1))
                                .assignable(isMinion())
                                .usable((game, subject) -> game != null && subject != null
                                                && game.view().currentCombat()
                                                        .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                                && c.isCombatant(subject.id())
                                                                && c.declaredStrike(subject.id()).isEmpty()
                                                                && !subject.isUsedInCombatRound("aim_pass_" + c.strikePass()))
                                                        .isPresent())
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(subject -> game.view().currentCombat()
                                        .ifPresent(c -> subject.markUsedInCombatRound("aim_pass_" + c.strikePass()))))));

        add(cards, CardBuilder.create("101943")
                                        .name("Tasha Morgan")
                                        .type("Retainer")
                                        .unique()
                                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 0, 1,
                                                                                                        null)))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101944")
                        .name("Taste of Death")
                        .type("Combat")
                        .disciplines("qui")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101944:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101944:inf",
                                                StrikeKind.SPECIAL,
                                                1,
                                                DamageType.AGGRAVATED,
                                                Set.of(CombatRange.LONG),
                                                false)))
                                .assignable(vampireWith("qui"))
                                .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.LONG))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101944:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101944:sup",
                                                StrikeKind.SPECIAL,
                                                2,
                                                DamageType.AGGRAVATED,
                                                Set.of(CombatRange.LONG),
                                                false)))
                                .assignable(vampireWithSuperior("qui"))
                                .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.LONG)))));

        add(cards, CardBuilder.create("101945")
                        .name("Taste of Vitae")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.END_OF_ROUND)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            int lost = combat.bloodLostToDamageThisRound(
                                                    combat.opposingMinionId(subject.id()));
                                            if (lost > 0) {
                                                StandardGameActions.gainBloodCapped(subject, lost);
                                            }
                                        })))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isVampire(),
                                        notLeavingReadyRegion(),
                                        opposingMinionLostBloodToDamageThisRound()))));

        add(cards, EquipmentActionWave14Factories.tattooSignal("101946"));

        add(cards, CardBuilder.create("101947")
                                        .name("Taunt the Caged Beast")
                                        .type("Action")
                                        .disciplines("ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101948")
                        .name("Telepathic Counter")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed from Telepathic Counter"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Telepathic Counter"))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), isBleedAction(), isDirectedAtController()))));

        add(cards, CardBuilder.create("101949")
                        .name("Telepathic Misdirection")
                        .type("Reaction")
                        .disciplines("aus")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Telepathic Misdirection"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(readyToReactWithBlood(1), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        hasBleedRedirectTarget()))
                                .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, CardBuilder.create("101950")
                        .name("Telepathic Tracking")
                        .type("Combat")
                        .disciplines("aus")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(-1)
                                        .onAttach((game, combat, effectView) ->
                                                effectView.set(Attributes.COMBAT_ROUND, combat.round()))
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.CONTINUE)
                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                .usableWhen((g, c, m, s) -> s != null && c instanceof CombatView cv
                                                        && s.optionalInteger(Attributes.COMBAT_ROUND, cv.round()) == cv.round())
                                                .build())
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                .usableWhen((g, c, m, s) -> s != null && c instanceof CombatView cv
                                                        && s.optionalInteger(Attributes.COMBAT_ROUND, -1) + 1 == cv.round())
                                                .build()))
                                .assignable(vampireWith("aus"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.END_OF_COMBAT)
                                        .initialUses(1)
                                        .onAttach((game, combat, effectView) -> combat.startNewRoundFromEndOfCombat()))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(canPayBlood(1), StandardGameActions::canStartNewRoundAtEndOfCombat))));

        add(cards, CardBuilder.create("101951")
                        .name("Telepathic Vote Counting")
                        .type("Action Modifier")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ReferendumView::cancel)))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                                .ifPresent(vid -> game.view().currentReferendum()
                                                        .ifPresent(ref -> ref.cancelMinionVotesAndAbstain(vid, "Telepathic Vote Counting")))))
                                .argument(StandardGameActions.readyVampireTargetArgument(Attributes.TARGET_MINION))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING),
                                        existsViewMatching(allOf(isVampire(), isReady()))))));

        add(cards, PoliticalWave13Factories.templar("101952"));

        add(cards, CardBuilder.create("101953")
                                        .name("Temple Hunting Ground")
                                        .type("Master")
                                        .clan("Ministry")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Ministry", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101954")
                                        .name("Temptation")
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

        add(cards, CardBuilder.create("101955")
                                        .name("Temptation of Greater Power")
                                        .type("Master")
                                        .poolCost(3)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(3),
                                                                        controlsMinionMatching(
                                                                                        allOf(isReady(), isVampire(), hasTitle(
                                                                                                        Title.JUSTICAR)))))));

        add(cards, MasterWave17Factories.tendTheFlock("101956"));

        add(cards, CardBuilder.create("101957")
                        .name("Tenebrous Form")
                        .type("Action Modifier")
                        .disciplines("obt")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Tenebrous Form"))
                                .assignable(vampireWith("obt"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Tenebrous Form")
                                        .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                                game, action, "BLOOD_NO_OBT:1")))
                                .assignable(vampireWithSuperior("obt"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101958")
                                        .name("Tension in the Ranks")
                                        .type("Master")
                                        .unique()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(StandardGameActions.tensionInTheRanksBurn())
                                        .trigger(TriggerDefinitionBuilder.create("101958:minion_leave_ready")
                                                        .name("Tension in the Ranks: Burn 1 Pool on Ready Minion Burned or Torporized")
                                                        .onMinionLeaveReady()
                                                        .subjectScope(TriggerSubjectScope.SELF)
                                                        .matchSubject(false)
                                                        .optional(false)
                                                        .effect((game, trigger, context) -> {
                                                                Region toRegion = context.toRegion().orElse(null);
                                                                if (toRegion != Region.TORPOR && toRegion != Region.ASH_HEAP) {
                                                                        return;
                                                                }
                                                                context.previousControllerId()
                                                                                .filter(game::hasView)
                                                                                .map(id -> game.getView(id, PlayerView.class))
                                                                                .filter(ctrl -> !ctrl.isOusted())
                                                                                .ifPresent(ctrl -> StandardGameActions
                                                                                                .payPool(game, ctrl, 1));
                                                        })));

        add(cards, ReactionWave24Factories.terraIncognita("101959"));

        add(cards, CardBuilder.create("102343")
                                        .name("Terrifying Visage")
                                        .type("Master")
                                        .path("Cathari")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                canPayPool(1),
                                                                existsViewMatching(allOf(
                                                                                        isReady(),
                                                                                        isVampire(),
                                                                                        hasPath("Cathari"),
                                                                                        (game, v) -> v != null
                                                                                                        && v.attachedViews().stream()
                                                                                                                        .noneMatch(att -> att.isInPlay()
                                                                                                                                        && "102343".equals(att
                                                                                                                                                        .optionalString(Attributes.CARD_ID)
                                                                                                                                                        .orElse(null)))))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> isReady().test(av.game(), v)
                                                                                                        && isVampire().test(av.game(), v)
                                                                                                        && hasPath("Cathari").test(av.game(), v)
                                                                                                        && v.attachedViews().stream()
                                                                                                                        .noneMatch(att -> att.isInPlay()
                                                                                                                                        && "102343".equals(att
                                                                                                                                                        .optionalString(Attributes.CARD_ID)
                                                                                                                                                        .orElse(null))))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                                                                View target = game.getView(av.mandatoryId(Attributes.TARGET_MINION));
                                                                card.set(Attributes.CONTROLLER, target.controllerId());
                                                                card.moveTo(Region.IN_PLAY);
                                                                target.attachView(card);
                                                                target.reconcile();
                                                                av.controller().as(PlayerView.class).reconcile();
                                                        }))));

        add(cards, CardBuilder.create("101960")
                        .name("Terror Frenzy")
                        .type("Combat")
                        .frenzy()
                        .disciplines("ani")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101960:inf")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .equipmentForbidden(true)
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .ifPresent(casterId -> effect.set(
                                                        Attributes.SUBJECT, combat.opposingMinionId(casterId)))))
                                .assignable(vampireWith("ani"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        opposingCombatantCanBeAffectedByFrenzy(),
                                        (game, subject) -> game != null
                                                && game.view().currentCombat()
                                                        .filter(c -> c.round() == 1)
                                                        .isPresent()))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101960:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .costModifier(ctx -> {
                                            if (ctx == null
                                                    || ctx.actionType() != net.vekn.vtes.enums.GameActionType.COMBAT
                                                    || ctx.payingMinion() == null
                                                    || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                                                return CostDelta.ZERO;
                                            }
                                            UUID payerId = ctx.payingMinion().id();
                                            boolean targeted = ctx.game().view().currentCombat()
                                                    .map(c -> c.attachedEffects().stream()
                                                            .anyMatch(e -> "101960:sup".equals(e.definition().id())
                                                                    && payerId.equals(e.subjectId().orElse(null))))
                                                    .orElse(false);
                                            return targeted ? CostDelta.blood(1) : CostDelta.ZERO;
                                        })
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .ifPresent(casterId -> effect.set(
                                                        Attributes.SUBJECT, combat.opposingMinionId(casterId)))))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        opposingCombatantCanBeAffectedByFrenzy(),
                                        (game, subject) -> subject != null && !subject.isUsedInCombat("101960:sup")))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombat("101960:sup")))));

        add(cards, CardBuilder.create("101961")
                                        .name("Terrorists")
                                        .type("Ally")
                                        .life(1)
                                        .strength(2)
                                        .bleed(1)
                                        .clan("Banu Haqim")
                                        .poolCost(2)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101962")
                        .name("The Textbook Damnation")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101963")
                                        .name("Thadius Zho")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(2)
                                        .strength(0)
                                        .bleed(2)
                                        .unique()
                                        .clan("Tremere")
                                        .poolCost(3)
                                        .combatEffect(CombatEffectDefinition.builder("101963:combat")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                                        "101963:strike",
                                                                        StrikeKind.SPECIAL,
                                                                        2,
                                                                        DamageType.NORMAL,
                                                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                                        false))
                                                        .maneuverGrant(ManeuverGrant.builder("101963:maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Tremere"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create("101963:burn_blood")
                                                        .name("Thadius Zho: Burn Blood")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> game.views().filter(
                                                                                                        v -> id.equals(v.id()))
                                                                                                        .findFirst())
                                                                                        .ifPresent(target -> StandardGameActions
                                                                                                        .payBlood(target, 1))))
                                                        .argument(StandardGameActions.minionTargetArgument(isVampire(),
                                                                        Region.READY, Region.TORPOR))
                                                        .assignable(isAlly())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.inPlaySelfProviderUsable())));

        add(cards, CardBuilder.create("101964")
                                        .name("Thanks for the Donation")
                                        .type("Action")
                                        .disciplines("dom")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dom"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101965")
                                        .name("Thaumaturgy")
                                        .type("Master")
                                        .disciplineMasterEffects("tha")
                                        .gameAction(StandardGameActions.disciplineMaster("tha")));

        add(cards, CardBuilder.create("101966")
                        .name("Theft of Vitae")
                        .type("Combat")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101966:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("101966:inf", 1)))
                                .assignable(vampireWith("tha")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101966:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("101966:sup", 2)))
                                .assignable(vampireWithSuperior("tha"))));

        add(cards, ModifierReactionWave11Factories.theirMastersVoice("101967"));
    }

    /**
     * Registers part 2 of LibraryCardsTtoU (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101968")
                                        .name("Therbold Realty")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .costModifier(StandardGameActions.therboldRealtyCostModifier())
                                        .gameAction(StandardGameActions.locationPlay(0, null)));

        add(cards, MasterWave21Factories.thickerThanBlood("101969"));

        add(cards, CombatWave9Factories.thinBlood("101970"));

        add(cards, CardBuilder.create("101971")
                                        .name("Thin-Blooded Seer")
                                        .type("Action")
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isNonSterile(), hasMaxCapacity(2)))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101972")
                                        .name("Thing")
                                        .type("Action")
                                        .clan("Gangrel")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game,
                                                                                        action) -> addBloodToUncontrolledTarget(
                                                                                                        action, 2)))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_CARD,
                                                                        allOf(isVampire(), hasClan("Gangrel"))))
                                                        .assignable(vampireOfClan("Gangrel"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                hasUncontrolledVampireMatching(allOf(isVampire(),
                                                                                        hasClan("Gangrel")))))));

        add(cards, CardBuilder.create("101973")
                                        .name("Third Tradition: Progeny")
                                        .type("Action")
                                        .capacity(1)
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireWithTitle(Title.JUSTICAR, Title.PRINCE),
                                                                isNonSterile()))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101974")
                        .name("Thirst")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("101975")
                        .name("Those Who Endure Judge")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireOfSect(Sect.LAIBON), hasMinCapacity(5)))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CombatWave9Factories.thoughtsBetrayed("101976"));

        add(cards, EquipmentActionWave14Factories.threadingThePathOfOrpheus("101977"));

        add(cards, CardBuilder.create("101978")
                        .name("Threats")
                        .type("Action Modifier")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Threats"))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Threats"))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(isReady(), isBleedAction()))));

        add(cards, CombatWave19Factories.threesACrowd("101979"));

        add(cards, CardBuilder.create("101980")
                                        .name("Threestar Cab Company")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .poolCost(3)
                                        .gameAction(StandardGameActions.locationPlay(3, null))
                                        .providedGameAction(StandardGameActions.threestarAddBlood())
                                        .providedGameAction(StandardGameActions.threestarToPool())
                                        .providedGameAction(StandardGameActions.threestarToVampire()));

        add(cards, EquipmentActionWave14Factories.thronesCrumble("101981"));

        add(cards, CardBuilder.create("101982")
                        .name("Thrown Gate")
                        .type("Combat")
                        .disciplines("pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101982:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                                CombatStep.CHOOSE_STRIKES)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101982:inf",
                                                StrikeKind.SPECIAL,
                                                1,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false)))
                                .assignable(vampireWith("pot")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101982:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                                CombatStep.CHOOSE_STRIKES)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101982:sup",
                                                StrikeKind.SPECIAL,
                                                2,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false)))
                                .assignable(vampireWithSuperior("pot"))));

        add(cards, CardBuilder.create("101983")
                        .name("Thrown Sewer Lid")
                        .type("Combat")
                        .disciplines("pot")
                        .combatEffect(CombatEffectDefinition.builder("101983:press")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101983:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101983:inf",
                                                StrikeKind.SPECIAL,
                                                3,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.LONG),
                                                false)))
                                .assignable(vampireWith("pot"))
                                .usable(inCombatRange(CombatRange.LONG))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101983:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "101983:sup",
                                                StrikeKind.SPECIAL,
                                                3,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.LONG),
                                                false))
                                        .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(subjectId -> {
                                            CombatEffectView.builder(game)
                                                    .combatId(combat.id())
                                                    .definitionId("101983:press")
                                                    .duration(CombatEffectDuration.ROUND)
                                                    .usesRemaining(1)
                                                    .index(combat.nextEffectSequence())
                                                    .subjectId(subjectId)
                                                    .sourceCardId(effect.sourceCardId().orElse(null))
                                                    .cardId("101983")
                                                    .build();
                                            combat.reconcile();
                                        })))
                                .assignable(vampireWithSuperior("pot"))
                                .usable(inCombatRange(CombatRange.LONG))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101984")
                                        .name("Tier of Souls")
                                        .type("Action")
                                        .disciplines("ani")
                                        .actionModifier(LibraryActionModifiers.attachedBleedBonus(1, true))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveTierOfSoulsAction(game, action,
                                                                                                        false)))
                                                        .argument(StandardGameActions.preyMinionWithBloodOrLifeTargetArgument())
                                                        .assignable(vampireWith("ani"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreyMinionWithBloodOrLife())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveTierOfSoulsAction(game, action,
                                                                                                        true)))
                                                        .argument(StandardGameActions.preyMinionWithBloodOrLifeTargetArgument())
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                StandardGameActions.hasPreyMinionWithBloodOrLife(),
                                                                (game, subject) -> !StandardGameActions
                                                                                        .hasAttachedCard(subject, "101984"))))
                                        .providedGameAction(StandardGameActions.burnInPlayCardAction("101984")));

        add(cards, CardBuilder.create("101985")
                        .name("Tinglestripe")
                        .type("Equipment")
                        .disciplines("myt")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWith("myt"))
                                .usable(isReadyAndUnlocked()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWithSuperior("myt"))
                                .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave13Factories.tithings("101986"));

        add(cards, CardBuilder.create("101987")
                                        .name("Tomb of Rameses III")
                                        .type("Master")
                                        .location()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(3))));

        add(cards, CombatCardFactories.tongueOfTheSerpent("101988"));

        add(cards, CardBuilder.create("101989")
                                        .name("Toreador Grand Ball")
                                        .type("Master")
                                        .clan("Toreador")
                                        .poolCost(1)
                                        .actionModifier(LibraryActionModifiers.grandBallUnblockable())
                                        .attributeEffect(new AttributeEffect() {
                                                @Override
                                                public boolean isGlobal() {
                                                        return true;
                                                }

                                                @Override
                                                public String attribute() {
                                                        return Attributes.DOES_NOT_UNLOCK;
                                                }

                                                @Override
                                                public boolean test(View provider, View host) {
                                                        return provider != null && host != null
                                                                        && host.id().equals(provider
                                                                                        .optionalId(Attributes.GRAND_BALL_LOCKED_VAMPIRE)
                                                                                        .orElse(null));
                                                }

                                                @Override
                                                public Value<String> alter(Value<String> current) {
                                                        int next = Conversions.optionalInteger(current.value()).orElse(0) + 1;
                                                        return current.alter(String.valueOf(next), "Toreador Grand Ball");
                                                }
                                        })
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                canPayPool(1),
                                                                (game, subject) -> game != null && subject != null
                                                                                        && game.views()
                                                                                                        .filter(v -> v.optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY)
                                                                                                        .filter(v -> subject
                                                                                                                        .id()
                                                                                                                        .equals(
                                                                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                                                                        .orElse(null)))
                                                                                                        .filter(v -> hasClan(
                                                                                                                        "Toreador")
                                                                                                                        .test(game, v))
                                                                                                        .count() >= 2))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(isReady(), hasClan("Toreador")), Region.READY))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION_2)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                UUID firstId = av.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .orElse(null);
                                                                                return av.game().views()
                                                                                                .filter(v -> !v.id().equals(firstId)
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && av.controllerId()
                                                                                                                                .equals(v.optionalId(
                                                                                                                                                Attributes.CONTROLLER)
                                                                                                                                                .orElse(null))
                                                                                                                && hasClan("Toreador")
                                                                                                                                .test(av.game(),
                                                                                                                                                v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                UUID lockedId = actionView.optionalId(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .orElse(null);
                                                                                UUID unblockableId = actionView.optionalId(
                                                                                                Attributes.TARGET_MINION_2)
                                                                                                .orElse(null);
                                                                                if (lockedId == null || unblockableId == null) {
                                                                                        return;
                                                                                }
                                                                                game.views().filter(
                                                                                                v -> lockedId.equals(v.id()))
                                                                                                .findFirst()
                                                                                                .ifPresent(v -> v.set(
                                                                                                                Attributes.LOCKED,
                                                                                                                true));
                                                                                card.set(Attributes.GRAND_BALL_LOCKED_VAMPIRE,
                                                                                                lockedId);
                                                                                card.set(Attributes.GRAND_BALL_UNBLOCKABLE_VAMPIRE,
                                                                                                unblockableId);
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101989:burn")
                                                        .name("Toreador Grand Ball: Burn")
                                                        .action(ActionDefinition.builder("101989:burn")
                                                                        .baseStealth((game, action) -> action.actingMinion()
                                                                                        .filter(actor -> hasClan("Nosferatu")
                                                                                                        .test(game, actor))
                                                                                        .map(ignored -> -1)
                                                                                        .orElse(0))
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> card
                                                                                                        .burn(Region.ASH_HEAP)))
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, PoliticalCardFactories.clanJusticar("101990", "Toreador"));

        add(cards, CombatWave9Factories.toreadorsBane("101991"));

        add(cards, CombatCardFactories.tormentTheSoul("101992"));

        add(cards, CardBuilder.create("101993")
                        .name("Torn Signpost")
                        .type("Combat")
                        .disciplines("pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_STRIKES)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Torn Signpost"))
                                .assignable(vampireWith("pot"))
                                .usable((game, subject) -> !LibraryCombatHelpers.hasPreternaturalStrength(subject)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_STRIKES)
                                        .delta(Attributes.STRENGTH, 2, "+2 strength from Torn Signpost"))
                                .assignable(vampireWithSuperior("pot"))
                                .usable((game, subject) -> !LibraryCombatHelpers.hasPreternaturalStrength(subject))));

        add(cards, CardBuilder.create("101994")
                        .name("Torpid Blood")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CombatCardFactories.torrent("101995"));

        add(cards, CombatWave23Factories.torturedConfession("101996"));

        add(cards, CardBuilder.create("101997")
                                        .name("Total Insanity")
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

        add(cards, ModifierReactionWave25Factories.touchOfClarity("101998"));

        add(cards, CardBuilder.create("102283")
                        .name("Touch of Oblivion")
                        .type("Combat")
                        .disciplines("obl")
                        .bloodCost(2)
                        .attributeEffect(new AttributeEffect() {
                                @Override
                                public String attribute() {
                                        return Attributes.DOES_NOT_UNLOCK;
                                }

                                @Override
                                public boolean test(View provider, View host) {
                                        return provider != null && provider.optionalInteger(Attributes.COUNTERS, 0) > 0;
                                }

                                @Override
                                public Value<String> alter(Value<String> current) {
                                        int next = Conversions.optionalInteger(current.value()).orElse(0) + 1;
                                        return current.alter(String.valueOf(next), "Touch of Oblivion");
                                }
                        })
                        .trigger(TriggerDefinitionBuilder.create("102283:burn_counter")
                                .name("Touch of Oblivion: Burn Counter Instead of Unlocking")
                                .onPhaseBegin(Phase.UNLOCK)
                                .subjectScope(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER)
                                .matchSubject(true)
                                .effect((game, trigger, context) -> trigger.source(game)
                                        .filter(v -> v.isInPlay() && v.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                        .ifPresent(card -> card.attachedTo()
                                                .filter(host -> host.optionalBoolean(Attributes.LOCKED, false))
                                                .ifPresent(host -> {
                                                        int remaining = card.optionalInteger(Attributes.COUNTERS, 0) - 1;
                                                        if (remaining > 0) {
                                                                card.set(Attributes.COUNTERS, remaining);
                                                        } else {
                                                                host.detachView(card);
                                                                card.moveTo(Region.ASH_HEAP);
                                                                host.reconcile();
                                                                card.optionalId(Attributes.OWNER)
                                                                        .map(game.view()::player)
                                                                        .ifPresent(PlayerView::reconcile);
                                                        }
                                                }))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102283:inf", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE) {
                                                        return;
                                                    }
                                                    View opp = game.getView(combat.opposingMinionId(striker.id()));
                                                    if (source instanceof CombatEffectView eff) {
                                                        eff.sourceCardId()
                                                                .flatMap(cid -> game.views()
                                                                        .filter(v -> cid.equals(v.id()))
                                                                        .findFirst())
                                                                .ifPresent(card -> {
                                                                    card.moveTo(Region.IN_PLAY);
                                                                    card.set(Attributes.COUNTERS, 2);
                                                                    opp.attachView(card);
                                                                    opp.reconcile();
                                                                    card.optionalId(Attributes.CONTROLLER)
                                                                            .map(pid -> game.view().player(pid))
                                                                            .ifPresent(PlayerView::reconcile);
                                                                });
                                                    }
                                                })
                                                .build()))
                                .assignable(vampireWith("obl"))
                                .usable(canPayBlood(2)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102283:sup", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE) {
                                                        return;
                                                    }
                                                    UUID oppId = combat.opposingMinionId(striker.id());
                                                    View opp = game.getView(oppId);
                                                    Region dest = isAlly().test(game, opp)
                                                            ? Region.ASH_HEAP
                                                            : Region.TORPOR;
                                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                                            oppId, dest, RegionChangeCause.UNMENDED_DAMAGE));
                                                })
                                                .build()))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(canPayBlood(2))));

        add(cards, ModifierReactionWave11Factories.touchOfPain("101999"));

        add(cards, CardBuilder.create("102262")
                        .name("Touch of Valeren")
                        .type("Action / Combat")
                        .clan("Salubri")
                        .disciplines("for")
                        .bloodCost(1)
                        .combatEffect(CombatEffectDefinition.builder("102262:prevent_other")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(net.vekn.vtes.effects.ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction(StandardGameActions::resolveTouchOfValerenAction))
                                .argument(StandardGameActions.minionTargetArgument(isReady(), Region.READY))
                                .assignable(allOf(vampireWith("for"), hasClan("Salubri")))
                                .usable(readyWithBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(Integer.MAX_VALUE)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(allOf(vampireWith("for"), hasClan("Salubri")))
                                .usable(allOf(canPayBlood(1), hasOpposingMinionDamage())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .nonCombatant()
                                .assignable(allOf(vampireWithSuperior("for"), hasClan("Salubri")))
                                .usable(allOf(
                                        canPayBlood(1),
                                        (game, subject) -> game != null && subject != null
                                                && game.view().currentCombat()
                                                        .filter(combat -> !combat.isCombatant(subject.id()))
                                                        .map(combat -> combat.pendingDamagePackets().stream()
                                                                .anyMatch(p -> p.remaining() > 0
                                                                        && p.sourceKind() == DamageSourceKind.MINION
                                                                        && subject.controllerId().equals(
                                                                                game.getView(p.targetMinionId())
                                                                                        .controllerId())))
                                                        .orElse(false)))
                                .evaluate((game, actionView) -> game.view().currentCombat().ifPresent(combat -> {
                                    actionView.subject().ifPresent(subject -> combat.pendingDamagePackets().stream()
                                            .filter(p -> p.remaining() > 0
                                                    && p.sourceKind() == DamageSourceKind.MINION
                                                    && subject.controllerId().equals(
                                                            game.getView(p.targetMinionId()).controllerId()))
                                            .map(DamagePacket::targetMinionId)
                                            .findFirst()
                                            .ifPresent(beneficiaryId -> {
                                                CombatEffectView effect = CombatEffectView.builder(game)
                                                        .combatId(combat.id())
                                                        .definitionId("102262:prevent_other")
                                                        .duration(CombatEffectDuration.ROUND)
                                                        .usesRemaining(1)
                                                        .index(combat.nextEffectSequence())
                                                        .subjectId(beneficiaryId)
                                                        .cardId("102262")
                                                        .build();
                                                combat.attachView(effect);
                                                combat.reconcile();
                                            }));
                                }))));

        add(cards, CardBuilder.create("102000")
                        .name("Tourette's Voice")
                        .type("Reaction")
                        .disciplines("mel aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                                .assignable(vampireWith("mel"))
                                .usable(allOf(
                                        isReadyToReact(),
                                        canGrantIntercept(),
                                        blockingMinionControlledByController()))
                                .argument(StandardGameActions.blockingMinionTargetArgument(true)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Tourette's Voice"))
                                .assignable(vampireWithSuperior("mel"))
                                .usable(allOf(isReadyToReact(), canGrantIntercept()))
                                .argument(StandardGameActions.blockingMinionTargetArgument(false))));

        add(cards, MasterWave12Factories.towerOfLondon("102001"));

        add(cards, CardBuilder.create("102002")
                                        .name("Toy Chest Test")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                canPayPool(1),
                                                                controlsMinionMatching(
                                                                                        allOf(
                                                                                                        isReady(),
                                                                                                        isVampire(),
                                                                                                        hasSect(Sect.SABBAT),
                                                                                                        hasMinCapacity(5)))))));

        add(cards, CombatWave23Factories.trackersMark("102003"));

        add(cards, PoliticalWave13Factories.traditionUpheld("102004"));

        add(cards, CardBuilder.create("102005")
                                        .name("Traditionalist")
                                        .type("Master")
                                        .trifle()
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, true, false)));

        add(cards, CardBuilder.create("102006")
                                        .name("Tragic Love Affair")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102007")
                                        .name("Trainer")
                                        .type("Action")
                                        .disciplines("ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatWave15Factories.tranquility("102008"));

        add(cards, CardBuilder.create("102362")
                        .name("Tranquility Shield")
                        .type("Combat")
                        .clan("Salubri")
                        .disciplines("for")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.tranquilityShieldEffect(1))
                                .assignable(allOf(vampireWith("for"), hasClan("Salubri")))
                                .usable(allOf(canPayBlood(1), inCombatRound(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.tranquilityShieldEffect(2))
                                .assignable(allOf(vampireWithSuperior("for"), hasClan("Salubri")))
                                .usable(allOf(canPayBlood(1), inCombatRound(1)))));

        add(cards, CardBuilder.create("102009")
                                        .name("Transcendent Laibon")
                                        .type("Master")
                                        .sect(Sect.LAIBON)
                                        .burnOption()
                                        .burnOptionRequiredAttachments("100119:3,101334:3")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));
    }

    /**
     * Registers part 3 of LibraryCardsTtoU (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, PoliticalWave13Factories.transferOfPower("102010"));

        add(cards, CardBuilder.create("102011")
                        .name("Transfusion")
                        .type("Action Modifier")
                        .disciplines("thn nec")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("nec"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("thn"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("thn"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102012")
                        .name("Trap")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102012:trap")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .onAttach((game, combat, effect) -> effect.sourceCardId()
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(card -> {
                                                    card.moveTo(Region.IN_PLAY);
                                                    card.set(Attributes.COUNTERS, 3);
                                                    UUID ctrlId = card.optionalId(Attributes.CONTROLLER).orElse(null);
                                                    if (ctrlId != null) {
                                                        game.view().player(ctrlId).attachView(card);
                                                    }
                                                    game.reconcile();
                                                }))
                                        .onPressStep((game, combat, effect) -> effect.sourceCardId()
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .filter(View::isInPlay)
                                                .ifPresent(card -> {
                                                    int counters = card.optionalInteger(Attributes.COUNTERS, 0);
                                                    if (counters > 0) {
                                                        card.set(Attributes.COUNTERS, counters - 1);
                                                        if (!combat.pressContinues()) {
                                                            combat.setPressContinues(true);
                                                        }
                                                    }
                                                }))
                                        .onCombatEnd((game, combat, effect) -> effect.sourceCardId()
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .filter(View::isInPlay)
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isMinion())
                                .usable(inCombatRound(1))));

        add(cards, CardBuilder.create("102013")
                                        .name("Travelers Obey the Tenets")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.MAGAJI))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ReactionWave24Factories.treachery("102014"));

        add(cards, CardBuilder.create("102015")
                        .name("Treasured Samadji")
                        .type("Equipment")
                        .clan("Ravnos")
                        .poolCost(1)
                        .unique()
                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(vampireOfClan("Ravnos"))
                                .usable(readyWithPool(1)))
                        .providedGameAction(GameActionDefinitionBuilder.create("102015:dodge")
                                .name("Treasured Samadji: Strike: Dodge")
                                .use()
                                .assignable(vampireOfClan("Ravnos"))
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null
                                            || !subject.id().equals(provider.attachedToId().orElse(null))) {
                                        return false;
                                    }
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    return combat != null
                                            && combat.isCombatant(subject.id())
                                            && combat.step() == CombatStep.CHOOSE_STRIKES
                                            && java.util.Optional.of(subject.controllerId()).equals(combat.impulsePlayerId())
                                            && combat.declaredStrike(subject.id()).isEmpty()
                                            && !provider.isUsedInCombat("dodge");
                                })
                                .evaluate((game, av) -> av.provider().ifPresent(provider ->
                                        game.view().currentCombat().ifPresent(combat -> {
                                            provider.markUsedInCombat("dodge");
                                            combat.chooseStrike(
                                                    av.controllerId(), StrikeKind.DODGE, null, provider.id(), null, false,
                                                    false);
                                        })))));

        add(cards, ReactionWave24Factories.treatTheSickMind("102016"));

        add(cards, CardBuilder.create("102017")
                                        .name("The Treatment")
                                        .type("Master")
                                        .clan("Ravnos")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Ravnos")))));

        add(cards, CardBuilder.create("102018")
                                        .name("Treaty of Laibach")
                                        .type("Master")
                                        .clan("Ministry / Tremere")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                controlsReadyClan("Ministry"),
                                                                controlsReadyClan("Tremere")))));

        add(cards, PoliticalWave13Factories.treatyOfTyreEnforced("102019"));

        add(cards, CardBuilder.create("102020")
                                        .name("Tremere Convocation")
                                        .type("Master")
                                        .clan("Tremere")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Tremere"))));

        add(cards, PoliticalCardFactories.clanJusticar("102021", "Tremere"));

        add(cards, PoliticalWave22Factories.tribunalJudgment("102022"));

        add(cards, CardBuilder.create("102023")
                                        .name("Tribute to the Master")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                int gained = 0;
                                                                for (View v : game.views()
                                                                                .filter(v -> v.optionalId(Attributes.CONTROLLER)
                                                                                                .map(player.id()::equals)
                                                                                                .orElse(false))
                                                                                .filter(v -> isVampire().test(game, v)
                                                                                                && isReady().test(game, v)
                                                                                                && v.optionalInteger(
                                                                                                                Attributes.BLOOD,
                                                                                                                0) >= 1)
                                                                                .toList()) {
                                                                        StandardGameActions.payBlood(v, 1);
                                                                        gained++;
                                                                }
                                                                if (gained > 0) {
                                                                        player.set(Attributes.POOL, player.pool() + gained);
                                                                }
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, EquipmentActionWave14Factories.theTrickOfTheDanya("102024"));

        add(cards, CardBuilder.create("102025")
                                        .name("Triole's Revenge")
                                        .type("Action")
                                        .clan("Brujah")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Brujah"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("102026")
                        .name("Trochomancy")
                        .type("Action Modifier")
                        .disciplines("aus nec")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("nec"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithAll("aus", "nec"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithAllSuperior("aus", "nec"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102027")
                                        .name("Trophy: Chosen")
                                        .type("Master")
                                        .trophy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102028")
                                        .name("Trophy: Clan Respect")
                                        .type("Master")
                                        .trophy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterWave21Factories.trophyDiablerie("102029"));

        add(cards, CardBuilder.create("102030")
                                        .name("Trophy: Discipline")
                                        .type("Master")
                                        .trophy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterCardFactories.trophyDomain("102031"));

        add(cards, MasterCardFactories.trophyHuntingGround("102032"));

        add(cards, MasterCardFactories.trophyLibrary("102033"));

        add(cards, MasterCardFactories.trophyNoQuestions("102034"));

        add(cards, CardBuilder.create("102035")
                                        .name("Trophy: Progeny")
                                        .type("Master")
                                        .trophy()
                                        .capacity(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102036")
                                        .name("Trophy: Retainers")
                                        .type("Master")
                                        .trophy()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterCardFactories.trophyRevered("102037"));

        add(cards, MasterCardFactories.trophySafePassage("102038"));

        add(cards, MasterWave21Factories.trophyWealth("102039"));

        add(cards, CardBuilder.create("102040")
                                        .name("True Faith")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("102041")
                        .name("True Love's Face")
                        .type("Action Modifier")
                        .disciplines("obf pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from True Love's Face"))
                                .assignable(vampireWithAll("obf", "pre"))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach(StandardGameActions.failCurrentBlockOnAttach()))
                                .assignable(vampireWithAllSuperior("obf", "pre"))
                                .usable(allOf(isReady(), inActionState(ActionState.BLOCK_ATTEMPT)))));

        add(cards, PoliticalWave22Factories.trumpedUpCharges("102042"));

        add(cards, CardBuilder.create("102284")
                        .name("Truth in Darkness")
                        .type("Reaction")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Truth in Darkness"))
                                .assignable(vampireWith("obl"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Truth in Darkness")
                                        .onAttach((game, action, effect) -> effect.set(
                                                Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR)))
                                .assignable(vampireWithSuperior("obl"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))));

        add(cards, CardBuilder.create("102043")
                        .name("Truth in Ink")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.BLEED_AMOUNT, -2, "-2 bleed from Truth in Ink"))
                                .assignable(allOf(isVampire(), isBlackHand()))
                                .usable(allOf(
                                        isReadyToReact(),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        actingMinionMatches(allOf(isVampire(), not(isBlackHand())))))));

        add(cards, ModifierReactionFactories.truthOfAThousandLies("102044"));

        add(cards, CardBuilder.create("102045")
                                        .name("Truth of Blood")
                                        .type("Action")
                                        .disciplines("aus qui")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "qui"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "qui"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102046")
                                        .name("Tumnimos")
                                        .type("Action")
                                        .clan("Ravnos")
                                        .capacity(2)
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                vampireOfClan("Ravnos"),
                                                                isNonSterile(),
                                                                hasMinCapacity(5)))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("102047")
                                        .name("Tunnel Runner")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .clan("Akunanse")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Akunanse"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("102048")
                                        .name("Tutu the Doubly Evil One")
                                        .type("Ally")
                                        .life(3)
                                        .strength(2)
                                        .bleed(1)
                                        .unique()
                                        .clan("Ministry")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102049")
                                        .name("Twilight Camp")
                                        .type("Master")
                                        .makesAnarch()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102344")
                                        .name("Twisted Bloodhound")
                                        .type("Retainer")
                                        .path("Caine")
                                        .subtype("Ghoul")
                                        .life(3)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .actionKind(ActionKind.EMPLOY)
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 1, 3,
                                                                                                        null)))
                                                        .assignable(allOf(isVampire(), hasPath("Caine")))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102344:enter_combat")
                                                        .name("Twisted Bloodhound: Enter Combat")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                                                        isReady()))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.optionalInteger(Attributes.LIFE, 0) > 0
                                                                        && subject.id().equals(provider
                                                                                        .optionalId(Attributes.ATTACHED_TO)
                                                                                        .orElse(null)))));

        add(cards, CardBuilder.create("102050")
                                        .name("Twisted Forest")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Gangrel antitribu")
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        2,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Gangrel antitribu")))))
                                        .providedGameAction(StandardGameActions.locationStealthUse(
                                                        StandardGameActions.TWISTED_FOREST_STEALTH,
                                                        "Twisted Forest",
                                                        hasClan("Gangrel antitribu"),
                                                        true)));

        add(cards, CombatWave23Factories.twistingTheKnife("102051"));

        add(cards, CardBuilder.create("102052")
                                        .name("Two Wrongs")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));
    }

    /**
     * Registers part 4 of LibraryCardsTtoU (38 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102053")
                                        .name("Tye Cooper")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(0)
                                        .bleed(1)
                                        .unique()
                                        .clan("Giovanni")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatUtilityFactories.typhonicBeast("102054"));

        add(cards, CardBuilder.create("102306")
                                        .name("Umbrous Clutch")
                                        .type("Action")
                                        .disciplines("obl")
                                        .combatEffect(CombatEffectDefinition.builder("102306:maneuver")
                                                        .duration(CombatEffectDuration.UNTIL_USED)
                                                        .initialUses(1)
                                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(vampireWith("obl"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                        "102306:maneuver")))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(vampireWithSuperior("obl"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102055")
                                        .name("Unacceptable Appearance")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("102056")
                                        .name("Unburdening the Bestial Soul")
                                        .type("Action")
                                        .disciplines("obe ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obe"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obe"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102057")
                        .name("The Uncoiling")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("102058")
                        .name("Uncontrollable Rage")
                        .type("Action Modifier")
                        .disciplines("pro")
                        .bloodCost(2)
                        .combatEffect(CombatEffectDefinition.builder("102058:inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .initialUses(-1)
                                .delta(Attributes.HAND_STRIKE_DAMAGE_BONUS, 1, "+1 hand strike damage from Uncontrollable Rage")
                                .aggravatedHandDamage(true))
                        .combatEffect(CombatEffectDefinition.builder("102058:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .initialUses(-1)
                                .delta(Attributes.HAND_STRIKE_DAMAGE_BONUS, 2, "+2 hand strike damage from Uncontrollable Rage")
                                .aggravatedHandDamage(true))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .combatCarryover(CombatCarryoverSpec.anyCombat(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102058:inf")))
                                .assignable(vampireWith("pro"))
                                .usable(allOf(isReady(), canPayBlood(2), inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .combatCarryover(CombatCarryoverSpec.anyCombat(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102058:sup")))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(allOf(isReady(), canPayBlood(2), inActionState(ActionState.AS_THE_ACTION_IS_ANNOUNCED)))));

        add(cards, CardBuilder.create("102059")
                        .name("Uncontrolled Impulse")
                        .type("Action Modifier")
                        .clan("Ishtarri")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Ishtarri"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102060")
                        .name("Undead Persistence")
                        .type("Combat")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102060:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.END_OF_ROUND)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .ifPresent(combat::applyUndeadPersistence)))
                                .assignable(vampireWith("for"))
                                .usable((game, subject) -> game != null && subject != null
                                        && game.view().currentCombat()
                                                .map(c -> c.isGoingToTorpor(subject.id()))
                                                .orElse(false)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102060:sup")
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
                                .assignable(vampireWithSuperior("for"))
                                .usable(hasPendingDamage())));

        add(cards, CardBuilder.create("102061")
                        .name("Undead Strength")
                        .type("Combat")
                        .disciplines("pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.handOrMeleeWeaponBonusStrike("102061:inf", 1))
                                .argument(LibraryCombatHelpers.optionalMeleeWeaponArgument())
                                .assignable(vampireWith("pot"))
                                .usable(inCombatRange(CombatRange.CLOSE))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.handOrMeleeWeaponBonusStrike("102061:sup", 2))
                                .argument(LibraryCombatHelpers.optionalMeleeWeaponArgument())
                                .assignable(vampireWithSuperior("pot"))
                                .usable(inCombatRange(CombatRange.CLOSE))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave11Factories.underMySkin("102062"));

        add(cards, CardBuilder.create("102063")
                                        .name("Under Siege")
                                        .type("Action")
                                        .unique()
                                        .poolCost(1)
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
                                                                                                                                3);
                                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                                player.attachView(
                                                                                                                                card);
                                                                                                                game.checkContest(
                                                                                                                                card);
                                                                                                                player.reconcile();
                                                                                                        }))))
                                                        .assignable(allOf(vampireOfSect(Sect.SABBAT), isTitled()))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102063:block")
                                                        .name("Under Siege: Burn 1 Counter to Unlock and Block with +1 Intercept")
                                                        .use()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(allOf(
                                                                isReady(),
                                                                hasActiveAction(),
                                                                inActionState(
                                                                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                        net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT),
                                                                hasImpulse(),
                                                                not(isActingPlayer()),
                                                                (game, subject) -> {
                                                                                if (game == null || subject == null) {
                                                                                        return false;
                                                                                }
                                                                                net.vekn.vtes.views.ActionView action = game
                                                                                                .view().currentAction()
                                                                                                .orElse(null);
                                                                                if (action == null
                                                                                                || action.isUsedInAction(
                                                                                                                "102063")) {
                                                                                        return false;
                                                                                }
                                                                                if (action.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT) {
                                                                                        return action.blockingMinionId()
                                                                                                        .map(subject.id()::equals)
                                                                                                        .orElse(false);
                                                                                }
                                                                                UUID ctrlId = subject.controllerId();
                                                                                return !action.hasDeclinedBlocks(ctrlId)
                                                                                                && !action.hasAttemptedBlock(
                                                                                                                subject.id())
                                                                                                && !action.isBlockingForbidden(
                                                                                                                subject)
                                                                                                && (action.currentBlockingPlayerId()
                                                                                                                .map(ctrlId::equals)
                                                                                                                .orElse(false)
                                                                                                                || (action.isCrossTableBlockWindowOpen()
                                                                                                                                && !action.isNormalBlockingPlayer(
                                                                                                                                                ctrlId)));
                                                                        }))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId())
                                                                        && provider.optionalInteger(Attributes.COUNTERS,
                                                                                        0) >= 1)
                                                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject()
                                                                        .ifPresent(vamp -> game.view().currentAction()
                                                                                        .ifPresent(action -> {
                                                                                                action.markUsedInAction(
                                                                                                                "102063");
                                                                                                int remaining = card
                                                                                                                .optionalInteger(
                                                                                                                                Attributes.COUNTERS,
                                                                                                                                0)
                                                                                                                - 1;
                                                                                                if (remaining <= 0) {
                                                                                                        card.set(Attributes.COUNTERS,
                                                                                                                        0);
                                                                                                        StandardGameActions
                                                                                                                        .burnPermanentToAshHeap(
                                                                                                                                        game,
                                                                                                                                        card);
                                                                                                } else {
                                                                                                        card.set(Attributes.COUNTERS,
                                                                                                                        remaining);
                                                                                                }
                                                                                                vamp.set(Attributes.LOCKED,
                                                                                                                false);
                                                                                                if (action.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS) {
                                                                                                        action.declareBlockFromReaction(
                                                                                                                        vamp);
                                                                                                }
                                                                                                action.set(Attributes.INTERCEPT,
                                                                                                                action.optionalInteger(
                                                                                                                                Attributes.INTERCEPT,
                                                                                                                                0)
                                                                                                                                + 1);
                                                                                                game.view().appendActionLogDetail(
                                                                                                                av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                                                .orElse(null),
                                                                                                                "burned 1 counter from Under Siege (+1 intercept)");
                                                                                        }))))));

        add(cards, CardBuilder.create("102064")
                        .name("Under the Skin")
                        .type("Action Modifier")
                        .disciplines("aus pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithAll("aus", "pre"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithAllSuperior("aus", "pre"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102065")
                                        .name("Underbridge Stray")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .subtype("Animal")
                                        .disciplines("ani")
                                        .bloodCost(1)
                                        .combatEffect(CombatEffectDefinition.builder("102065:press_effect")
                                                        .duration(CombatEffectDuration.ROUND)
                                                        .usableSteps(CombatStep.PRESS)
                                                        .pressGrant(PressGrant.builder("102065:press_grant")
                                                                        .direction(PressDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, false, 2,
                                                                        1, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102065:press")
                                                        .name("Underbridge Stray: Burn 1 Life for 1 Press")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.optionalInteger(Attributes.LIFE,
                                                                                                0) < 1
                                                                                || subject == null || !subject.id().equals(
                                                                                                provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                CombatView combat = game.view().currentCombat().orElse(null);
                                                                return combat != null
                                                                                && (subject.id().equals(combat.actingMinion()
                                                                                                .controllerId())
                                                                                                || subject.id().equals(combat
                                                                                                                .defendingMinion()
                                                                                                                .controllerId()));
                                                        })
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                UUID playerId = av.subject().map(View::id).orElse(null);
                                                                CombatView combat = game.view().currentCombat().orElse(null);
                                                                if (playerId == null || combat == null) {
                                                                        return;
                                                                }
                                                                int newLife = provider.optionalInteger(Attributes.LIFE, 0) - 1;
                                                                provider.set(Attributes.LIFE, newLife);
                                                                if (newLife <= 0) {
                                                                        StandardGameActions.burnPermanentToAshHeap(game,
                                                                                        provider);
                                                                }
                                                                View combatant = playerId.equals(
                                                                                combat.actingMinion().controllerId())
                                                                                                ? combat.actingMinion()
                                                                                                : combat.defendingMinion();
                                                                CombatEffectView.builder(game)
                                                                                .combatId(combat.id())
                                                                                .definitionId("102065:press_effect")
                                                                                .duration(CombatEffectDuration.ROUND)
                                                                                .usesRemaining(1)
                                                                                .index(combat.nextEffectSequence())
                                                                                .subjectId(combatant.id())
                                                                                .sourceCardId(provider.id())
                                                                                .cardId("102065")
                                                                                .build();
                                                                combat.reconcile();
                                                                game.reconcile();
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102065:unlock")
                                                        .name("Underbridge Stray: Burn to Unlock Controlled Minion")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || subject == null || !subject.id().equals(
                                                                                                provider.controllerId())) {
                                                                        return false;
                                                                }
                                                                ActionView action = game.view().currentAction().orElse(null);
                                                                if (action == null || !action.isDirected()
                                                                                || !subject.id().equals(
                                                                                                action.targetPlayerId()
                                                                                                                .orElse(null))
                                                                                || provider.id().equals(action
                                                                                                .blockingMinionId()
                                                                                                .orElse(null))) {
                                                                        return false;
                                                                }
                                                                return game.views().anyMatch(v -> v.isInPlay()
                                                                                && !v.isContested()
                                                                                && v.optionalEnum(Attributes.REGION,
                                                                                                Region.class, null) == Region.READY
                                                                                && v.optionalBoolean(Attributes.LOCKED, false)
                                                                                && subject.id().equals(v.controllerId())
                                                                                && isMinion().test(game, v));
                                                        })
                                                        .argument(net.vekn.vtes.effects.EntityChoiceArgument
                                                                        .builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(net.vekn.vtes.enums.EntityType.MINION,
                                                                                        net.vekn.vtes.enums.EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> {
                                                                                UUID ctrlId = av.subject().map(View::id)
                                                                                                .orElse(null);
                                                                                if (ctrlId == null) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && !v.isContested()
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.READY
                                                                                                                && v.optionalBoolean(
                                                                                                                                Attributes.LOCKED,
                                                                                                                                false)
                                                                                                                && ctrlId.equals(v
                                                                                                                                .controllerId())
                                                                                                                && isMinion().test(
                                                                                                                                av.game(),
                                                                                                                                v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                                                                StandardGameActions.burnPermanentToAshHeap(game, provider);
                                                                av.optionalId(Attributes.TARGET_MINION)
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .ifPresent(target -> target.set(
                                                                                                Attributes.LOCKED, false));
                                                                game.reconcile();
                                                        }))));

        add(cards, CardBuilder.create("102066")
                                        .name("Underworld Hunting Ground")
                                        .type("Master")
                                        .clan("Banu Haqim")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Banu Haqim", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("102067")
                                        .name("Undue Influence")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("chi pre qui")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("chi"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatUtilityFactories.undyingTenacity("102068"));

        add(cards, ReactionWave24Factories.undyingThirst("102069"));

        add(cards, ModifierReactionWave25Factories.unexpectedCoalition("102070"));

        add(cards, CardBuilder.create("102071")
                        .name("Unflinching Persistence")
                        .type("Combat")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102071:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("for"))
                                .usable(hasPendingDamage()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102071:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("for"))));

        add(cards, CombatWave23Factories.unholyPenance("102072"));

        add(cards, ModifierReactionWave25Factories.unholyRadiance("102073"));

        add(cards, CardBuilder.create("102345")
                                        .name("Unholy Sacrament")
                                        .type("Master")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(3),
                                                                        hasUncontrolledVampireMatching(allOf(
                                                                                        hasSect(Sect.SABBAT), isTitled()))))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.UNCONTROLLED)
                                                                        .candidates(actionView -> actionView.game().views()
                                                                                        .filter(v -> actionView.controllerId()
                                                                                                        .equals(v.optionalId(
                                                                                                                        Attributes.CONTROLLER)
                                                                                                                        .orElse(null)))
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.UNCONTROLLED)
                                                                                        .filter(v -> isVampire().test(
                                                                                                        actionView.game(), v))
                                                                                        .filter(v -> hasSect(Sect.SABBAT).test(
                                                                                                        actionView.game(), v))
                                                                                        .filter(v -> isTitled().test(
                                                                                                        actionView.game(), v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                View target = game.getView(actionView
                                                                                .mandatoryId(Attributes.TARGET_CARD));
                                                                if (target.optionalEnum(Attributes.REGION, Region.class,
                                                                                null) == Region.UNCONTROLLED) {
                                                                        StandardGameActions.gainBlood(target, 3);
                                                                }
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, CardBuilder.create("102074")
                                        .name("Unity")
                                        .type("Master")
                                        .clan("Visionary")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsMinionMatching(
                                                                        allOf(isReady(), isImbued(), hasClan(
                                                                                        "Visionary"))))));

        add(cards, CardBuilder.create("102075")
                                        .name("University Hunting Ground")
                                        .type("Master")
                                        .clan("Tremere antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Tremere antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("102076")
                                        .name("Unleash Hell's Fury")
                                        .type("Action")
                                        .disciplines("dai")
                                        .poolCost(2)
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(readyWithPool(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("102077")
                        .name("Unleash the Hounds")
                        .type("Action Modifier")
                        .disciplines("vis dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("dom"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("vis"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireWithSuperior("vis"), hasTrait("slave"), hasClan("Gargoyle")))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102263")
                        .name("Unleashing the Bestial Soul")
                        .type("Action Modifier")
                        .clan("Salubri")
                        .disciplines("dom")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .ifPresent(target -> TimedMinionRestrictions.apply(
                                                        target,
                                                        MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                        EffectDuration.END_OF_ACTION,
                                                        action.actingPlayerId(),
                                                        "102263"))))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.isInPlay()
                                                        && !v.isContested()
                                                        && isMinion().test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .selections(1, 1)
                                        .build())
                                .assignable(allOf(vampireWith("dom"), hasClan("Salubri")))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        inActionState(ActionState.DECLARED, ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                ActionState.SELECT_BLOCKERS),
                                        hasNoBlockingMinion())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .ifPresent(target -> TimedMinionRestrictions.apply(
                                                        target,
                                                        MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                                                        EffectDuration.END_OF_ACTION,
                                                        action.actingPlayerId(),
                                                        "102263")))
                                        .costModifier(ctx -> {
                                            if (ctx.actionType() != GameActionType.REACTION) {
                                                return CostModifier.CostDelta.ZERO;
                                            }
                                            ActionView act = ctx.game().view().currentAction().orElse(null);
                                            if (act == null) {
                                                return CostModifier.CostDelta.ZERO;
                                            }
                                            boolean unconsumed = act.attachedEffects().stream()
                                                    .anyMatch(e -> "102263_2".equals(e.definition().id())
                                                            && !e.optionalBoolean(
                                                                    Attributes.NEXT_REACTION_COST_CONSUMED, false));
                                            return unconsumed ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                                        }))
                                .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                        .entityTypes(EntityType.CARD, EntityType.MINION)
                                        .candidates(av -> av.game().views()
                                                .filter(v -> v.isInPlay()
                                                        && !v.isContested()
                                                        && isMinion().test(av.game(), v))
                                                .map(View::id)
                                                .toList())
                                        .selections(1, 1)
                                        .build())
                                .assignable(allOf(vampireWithSuperior("dom"), hasClan("Salubri")))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        inActionState(ActionState.DECLARED, ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                ActionState.SELECT_BLOCKERS),
                                        hasNoBlockingMinion()))));

        add(cards, CardBuilder.create("102078")
                        .name("Unlicensed Taxicab")
                        .type("Equipment")
                        .vehicle()
                        .subtype("Vehicle")
                        .actionModifier(LibraryActionModifiers.attachedHuntOrRecruitOrEmployStealth(1))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(2)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 0, 0, null)))
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null && subject.attachedViews().stream()
                                                .noneMatch(v -> v.optionalCard()
                                                        .map(c -> "Vehicle".equalsIgnoreCase(c.get(Card.SUBTYPE)))
                                                        .orElse(false))))));

        add(cards, CardBuilder.create("102079")
                        .name("The Unmasking")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, MasterWave12Factories.unnaturalDisaster("102080"));

        add(cards, ModifierReactionWave18Factories.unseenHibernation("102081"));

        add(cards, CardBuilder.create("102346")
                        .name("Unthinkable Humiliation")
                        .type("Action Modifier")
                        .path("Power and the Inner Voice")
                        .disciplines("pot pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                                game, action, "BLOOD_OR_LIFE:1")))
                                .assignable(allOf(vampireWithAny("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.INTERCEPT, -1, "-1 intercept from Unthinkable Humiliation")
                                        .onAttach((game, action, effect) -> StandardGameActions.applyBlockAttemptCost(
                                                game, action, "BLOOD_OR_LIFE:1")))
                                .assignable(allOf(vampireWithAnySuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(isReady())));

        add(cards, CardBuilder.create("102082")
                                        .name("Unwholesome Bond")
                                        .type("Action")
                                        .disciplines("san")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("san"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("san"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatWave15Factories.upYours("102083"));

        add(cards, CardBuilder.create("102084")
                                        .name("Uptown Hunting Ground")
                                        .type("Master")
                                        .clan("Ventrue")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Ventrue", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("102085")
                        .name("Urban Jungle")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, MasterWave12Factories.usingTheAdvantage("102086"));
    }
}
