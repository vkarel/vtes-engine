package net.vekn.vtes.cards.library;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.EquipmentCardFactories;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.MasterCardFactories;
import net.vekn.vtes.effects.MasterWave12Factories;
import net.vekn.vtes.effects.MasterWave17Factories;
import net.vekn.vtes.effects.MasterWave21Factories;
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.ModifierReactionWave25Factories;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave25Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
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
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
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
 * Library cards sorted A (ignoring leading "The ", including non-alphabetic names).
 */
public final class LibraryCardsA {

    private LibraryCardsA() {
    }

    /**
     * Registers part 1 of LibraryCardsA (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, ActionWave20Factories.operation419("100002"));

        add(cards, CardBuilder.create("100001")
                        .name(".44 Magnum")
                        .type("Equipment")
                        .poolCost(2)
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.fixedDamage(
                                                "100001:strike",
                                                StrikeKind.WEAPON_STRIKE,
                                                2,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED)
                                .maneuverGrant(ManeuverGrant.builder("100001:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 2, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("102217")
                                        .name("47th Street Royals")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .clan("Brujah")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Brujah"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102217:reduce_bleed")
                                                        .name("47th Street Royals: Burn to Reduce Bleed by 3")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.BLEED_AMOUNT, -3,
                                                                                        "-3 bleed from 47th Street Royals"))
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                isBleedAction(),
                                                                isDirectedAtController()))
                                                        .usable(providerControlledBySubject())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(ally -> {
                                                                                ally.moveTo(Region.ASH_HEAP);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, CardBuilder.create("102367")
                                        .name("Aaron Fletcher, Silent Investor")
                                        .type("Ally")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100003")
                        .name("Aaron's Feeding Razor")
                        .type("Equipment")
                        .poolCost(1)
                        .unique()
                        .attributeEffect(Attributes.HUNT_AMOUNT, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, ActionWave20Factories.abactor("100004"));

        add(cards, ReactionWave25Factories.abandoningTheFlesh("100005"));

        add(cards, CardBuilder.create("100006")
                                        .name("Abbot")
                                        .type("Action")
                                        .actionModifier(LibraryActionModifiers.abbotDirectedIntercept())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> action.actingMinion()
                                                                                                        .ifPresent(actor -> {
                                                                                                                card.set(Attributes.CONTROLLER,
                                                                                                                                actor.controllerId());
                                                                                                                card.set(Attributes.LOCKED,
                                                                                                                                false);
                                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                                actor.attachView(
                                                                                                                                card);
                                                                                                                actor.set(Attributes.LOCKED,
                                                                                                                                false);
                                                                                                                actor.reconcile();
                                                                                                        }))))
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> subject.attachedViews().stream()
                                                                                        .noneMatch(v -> v.isInPlay()
                                                                                                        && "100006".equals(v
                                                                                                                        .optionalString(Attributes.CARD_ID)
                                                                                                                        .orElse(null)))))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100007")
                        .name("Abjure")
                        .type("Power")
                        .disciplines("red")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(imbuedWith("red"))));

        add(cards, CardBuilder.create("100008")
                                        .name("Ablative Skin")
                                        .type("Action")
                                        .disciplines("for")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("for"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100009")
                                        .name("Abombwe")
                                        .type("Master")
                                        .trifle()
                                        .disciplineMasterEffects("abo")
                                        .gameAction(StandardGameActions.disciplineMaster("abo")));

        add(cards, CardBuilder.create("100010")
                                        .name("Abomination")
                                        .type("Action")
                                        .capacity(4)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isNonSterile()))
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("100011")
                        .name("Absimiliard's Army")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("102308")
                        .name("Absolute Tyranny")
                        .type("Action Modifier / Reaction")
                        .path("Power and the Inner Voice")
                        .disciplines("pot pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.VOTES, 3, "+3 votes from Absolute Tyranny"))
                                .assignable(allOf(vampireWithAll("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.VOTES, 3, "+3 votes from Absolute Tyranny"))
                                .assignable(allOf(vampireWithAll("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addNonPathVotePenalty("Power and the Inner Voice", 1))))
                                .assignable(allOf(vampireWithAllSuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> ref.addNonPathVotePenalty("Power and the Inner Voice", 1))))
                                .assignable(allOf(vampireWithAllSuperior("pot", "pre"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))));

        add(cards, MasterWave21Factories.absolutionOfTheDiabolist("100012"));

        add(cards, CombatWave15Factories.absorbTheMind("100013"));

        add(cards, CardBuilder.create("102309")
                                        .name("Abuse of Power")
                                        .type("Action")
                                        .path("Caine")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .onPostCombat((game, combat, parentAction) -> {
                                                                                View actingVamp = parentAction.actingMinion().orElse(null);
                                                                                View opposingVamp = parentAction.targetMinion().orElse(null);
                                                                                if (actingVamp == null || opposingVamp == null) {
                                                                                        return;
                                                                                }
                                                                                boolean actingReady = actingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                                                                boolean opposingReady = opposingVamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY;
                                                                                if (actingReady != opposingReady) {
                                                                                        opposingVamp.optionalId(Attributes.CONTROLLER)
                                                                                                        .filter(game::hasView)
                                                                                                        .map(id -> game.getView(id, PlayerView.class))
                                                                                                        .filter(p -> !p.isOusted())
                                                                                                        .ifPresent(oppCtrl -> StandardGameActions.payPool(game, oppCtrl, 1));
                                                                                }
                                                                        }))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(allOf(isVampire(), hasPath("Caine")))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100014")
                                        .name("Abyssal Hunter")
                                        .type("Ally")
                                        .life(4)
                                        .strength(3)
                                        .bleed(0)
                                        .clan("Lasombra")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Lasombra"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, MasterWave17Factories.academiaDeCampeoesSaoPaulo("102368"));

        add(cards, CardBuilder.create("100015")
                                        .name("Academic Hunting Ground")
                                        .type("Master")
                                        .clan("Tremere")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Tremere", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100016")
                        .name("Acheron Vortex")
                        .type("Action Modifier")
                        .clan("Harbinger of Skulls")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .conditionalDelta(
                                                Attributes.INTERCEPT,
                                                -1,
                                                "-1 intercept from Acheron Vortex",
                                                (g, act, eff) -> act.blockingMinion()
                                                        .map(b -> !hasAnyDiscipline("nec", "obt").test(g, b))
                                                        .orElse(false)))
                                .assignable(vampireOfClan("Harbinger of Skulls"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("100017")
                                        .name("Achilles' Heel")
                                        .type("Master")
                                        .clan("Blood Brother")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Blood Brother"))));

        add(cards, CardBuilder.create("100018")
                                        .name("Aching Beauty")
                                        .type("Master")
                                        .clan("Toreador")
                                        .poolCost(2)
                                        .trigger(LibraryActionModifiers.achingBeautyBlockAttemptPoolBurnTrigger())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Toreador")))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(isReady(), hasClan("Toreador")), Region.READY))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, MasterWave12Factories.acquiredVentrueAssets("100019"));

        add(cards, CardBuilder.create("100020")
                        .name("Acrobatics")
                        .type("Combat")
                        .disciplines("cel")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                                .assignable(vampireWith("cel"))
                                .usable(allOf(canPayBlood(1), canGainLimitedAdditionalStrike())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100020:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .limitedAdditionalStrike(true)
                                        .strikeDefinition(StrikeDefinition.builder("100020:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build())
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .filter(combat::canGainLimitedAdditionalStrike)
                                                .ifPresent(combat::addLimitedAdditionalStrike)))
                                .assignable(vampireWithSuperior("cel"))
                                .usable(canPayBlood(1))));

        add(cards, CombatUtilityFactories.adaptability("100021"));

        add(cards, ModifierReactionFactories.adhocracy("100022"));

        add(cards, CardBuilder.create("100023")
                                        .name("The Admonitions")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, EquipmentCardFactories.agateTalisman("100024"));

        add(cards, MasterCardFactories.agentOfPower("100025"));

        add(cards, CardBuilder.create("102286")
                                        .name("Aggressive Corpse")
                                        .type("Ally")
                                        .subtype("Zombie")
                                        .life(3)
                                        .strength(2)
                                        .bleed(0)
                                        .clan("Hecata")
                                        .bloodCost(2)
                                        .cannotGainLife()
                                        .untargetableByDirectedActionDisciplines("dom", "pre")
                                        .combatEffect(CombatEffectDefinition.builder("102286:undodgeable")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .initialUses(-1)
                                                        .undodgeableStrikes(true))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, MasterWave12Factories.aggressiveTactics("100026"));

        add(cards, CombatWave9Factories.ahrimansDemesne("100027"));

        add(cards, CardBuilder.create("100028")
                                        .name("Ahrimane Protectorate")
                                        .type("Action")
                                        .clan("Ahrimane")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100029")
                        .name("Aid from Bats")
                        .type("Combat")
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100029:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "100029:inf",
                                                StrikeKind.SPECIAL,
                                                1,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("ani")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100029:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.CHOOSE_STRIKES,
                                                CombatStep.PRESS)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "100029:sup",
                                                StrikeKind.SPECIAL,
                                                1,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("ani"))));

        add(cards, ActionWave20Factories.theAilingSpirit("100030"));

        add(cards, CardBuilder.create("100031")
                        .name("Aire of Elation")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Aire of Elation")
                                        .conditionalDelta(
                                                Attributes.BLEED_AMOUNT,
                                                1,
                                                "+1 bleed (Toreador) from Aire of Elation",
                                                (g, act, eff) -> act.actingMinion()
                                                        .map(m -> hasClan("Toreador").test(g, m))
                                                        .orElse(false)))
                                .assignable(vampireWith("pre"))
                                .usable(allOf(isReady(), canPayBlood(1), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Aire of Elation")
                                        .conditionalDelta(
                                                Attributes.BLEED_AMOUNT,
                                                1,
                                                "+1 bleed (Toreador) from Aire of Elation",
                                                (g, act, eff) -> act.actingMinion()
                                                        .map(m -> hasClan("Toreador").test(g, m))
                                                        .orElse(false)))
                                .assignable(vampireWithSuperior("pre"))
                                .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))));

        add(cards, CardBuilder.create("100032")
                        .name("AK-47")
                        .type("Equipment")
                        .poolCost(5)
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.fixedDamage(
                                                "100032:strike",
                                                StrikeKind.WEAPON_STRIKE,
                                                2,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED)
                                .maneuverGrant(ManeuverGrant.builder("100032:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 5, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(5))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100033")
                                        .name("Akhenaten, The Sun Pharaoh")
                                        .type("Ally")
                                        .life(3)
                                        .strength(3)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave25Factories.kholo("100034", "Akunanse Kholo", "Akunanse"));

        add(cards, MasterWave17Factories.alsArmyApparatus("100035"));

        add(cards, CardBuilder.create("100036")
                        .name("Alacrity")
                        .type("Action Modifier")
                        .disciplines("cel")
                        .bloodCost(2)
                        .combatEffect(CombatEffectDefinition.builder("100036:maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Alacrity"))
                                .assignable(vampireWith("cel"))
                                .usable(allOf(isReady(), canPayBlood(2), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Alacrity")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.ACTING_MINION, "100036:maneuver")))
                                .assignable(vampireWithSuperior("cel"))
                                .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100037")
                                        .name("Alamut")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .trigger(LibraryActionModifiers.alamutBleedCountersTrigger())
                                        .gameAction(StandardGameActions.locationPlay(1, controlsReadyClan("Banu Haqim")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100037:votes")
                                                        .name("Alamut: Burn Counters for +X Votes")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        hasActiveReferendum(),
                                                                        inReferendumState(ReferendumState.POLLING),
                                                                        (game, subject) -> subject != null
                                                                                        && game.views().anyMatch(v -> v
                                                                                                        .optionalEnum(
                                                                                                                        Attributes.REGION,
                                                                                                                        Region.class,
                                                                                                                        null) == Region.READY
                                                                                                        && !v.isContested()
                                                                                                        && subject.id().equals(
                                                                                                                        v.optionalId(Attributes.CONTROLLER)
                                                                                                                                        .orElse(null))
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        v))))
                                                        .usable((game, provider, subject) -> providerControlledBySubject()
                                                                        .test(game, provider, subject)
                                                                        && provider.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> v.optionalEnum(
                                                                                                        Attributes.REGION,
                                                                                                        Region.class,
                                                                                                        null) == Region.READY
                                                                                                        && !v.isContested()
                                                                                                        && av.controllerId()
                                                                                                                        .equals(v.optionalId(
                                                                                                                                        Attributes.CONTROLLER)
                                                                                                                                        .orElse(null))
                                                                                                        && isVampire().test(
                                                                                                                        av.game(),
                                                                                                                        v))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(av -> 1)
                                                                        .max(av -> Math.max(1, av.provider()
                                                                                        .map(p -> p.optionalInteger(
                                                                                                        Attributes.COUNTERS,
                                                                                                        0))
                                                                                        .orElse(0)))
                                                                        .unit("counters")
                                                                        .build())
                                                        .evaluate((game, av) -> av.provider().ifPresent(alamut -> {
                                                                int available = alamut.optionalInteger(Attributes.COUNTERS, 0);
                                                                int spend = Math.min(available,
                                                                                av.optionalInteger(Attributes.AMOUNT, 0));
                                                                if (spend <= 0) {
                                                                        return;
                                                                }
                                                                alamut.set(Attributes.COUNTERS, available - spend);
                                                                UUID targetId = av.mandatoryId(Attributes.TARGET_MINION);
                                                                game.view().currentReferendum()
                                                                                .ifPresent(ref -> ref.addMinionBonusVotes(
                                                                                                targetId, spend));
                                                        }))));

        add(cards, PoliticalWave22Factories.alastor("100038"));

        add(cards, CardBuilder.create("100039")
                                        .name("Alia, God's Messenger")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));
    }

    /**
     * Registers part 2 of LibraryCardsA (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CombatWave9Factories.alphaGlint("100040"));

        add(cards, MasterWave17Factories.alvusia("100041"));

        add(cards, CardBuilder.create("100042")
                                        .name("Amam the Devourer")
                                        .type("Ally")
                                        .life(3)
                                        .strength(2)
                                        .bleed(0)
                                        .unique()
                                        .clan("Ministry")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, CardBuilder.create("100043")
                        .name("Amaranth")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100043:amaranth")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.END_OF_ROUND)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(diablerist -> {
                                            View victim = game.getView(combat.opposingMinionId(diablerist.id()));
                                            StandardGameActions.performCombatDiablerie(game, combat, diablerist, victim);
                                        })))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isVampire(),
                                        notLeavingReadyRegion(),
                                        opposingMinionGoingToTorpor(),
                                        LibraryCombatHelpers::isOpposingCombatantVampire))));

        add(cards, CardBuilder.create("100044")
                                        .name("Ambrosius, The Ferryman")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .unique()
                                        .clan("Giovanni")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100045")
                        .name("Ambulance")
                        .type("Equipment")
                        .vehicle()
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100046")
                                        .name("Ambush")
                                        .type("Action")
                                        .combatEffect(CombatEffectDefinition.builder("100046:maneuver")
                                                        .duration(CombatEffectDuration.UNTIL_USED)
                                                        .initialUses(1)
                                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction)
                                                                        .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                                                                                        CombatCarryoverSpec.Target.ACTING_MINION,
                                                                                        "100046:maneuver")))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("102274")
                        .name("Amici Noctis")
                        .type("Action Modifier")
                        .clan("Lasombra")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> game.view().currentReferendum()
                                                .ifPresent(ref -> StandardGameActions.resolveAmiciNoctis(game, ref, effect))))
                                .argument(StandardGameActions.amiciNoctisAllocationArgument(Attributes.ALLOCATIONS))
                                .assignable(vampireOfClan("Lasombra"))
                                .usable(allOf(
                                        isReady(),
                                        hasActivePoliticalReferendum(),
                                        inReferendumState(ReferendumState.POST_REFERENDUM),
                                        referendumPassed()))));

        add(cards, CombatCardFactories.amria("100047"));

        add(cards, CardBuilder.create("100048")
                        .name("Amulet of Temporal Perception")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100049")
                                        .name("Amusement Park Hunting Ground")
                                        .type("Master")
                                        .clan("Brujah antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Brujah antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, MasterWave21Factories.anachronism("100050"));

        add(cards, CardBuilder.create("100051")
                                        .name("Ananasi Vampirephile")
                                        .type("Ally")
                                        .life(4)
                                        .strength(2)
                                        .bleed(1)
                                        .clan("Guruhi")
                                        .poolCost(4)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 4, false))
                                                        .assignable(vampireOfClan("Guruhi"))
                                                        .usable(readyWithPool(4))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyGainLifeAction(1, 1)));

        add(cards, CardBuilder.create("100052")
                                        .name("The Anarch Free Press")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .unique()
                                        .poolCost(1)
                                        .trigger(LibraryActionModifiers.anarchFreePressHuntTrigger())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                canPayPool(1),
                                                                controlsReadyVampireOfSect(Sect.ANARCH)))
                                                        .evaluate((game, av) -> Optional.ofNullable(av.controller())
                                                                        .ifPresent(p -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(game, av, p))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100052:intercept")
                                                        .name("The Anarch Free Press: +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from The Anarch Free Press"))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(isReadyToReact(), canGainIntercept()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate(av -> av.provider()
                                                                        .ifPresent(p -> p.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("100053")
                        .name("Anarch Manifesto, An")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100054")
                                        .name("Anarch Railroad")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.locationStealthUse(
                                                        StandardGameActions.ANARCH_RAILROAD_STEALTH,
                                                        "Anarch Railroad",
                                                        hasSect(Sect.ANARCH),
                                                        false)));

        add(cards, CardBuilder.create("100055")
                                        .name("Anarch Revolt")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100055:unlock_burn")
                                                        .name("Anarch Revolt: Burn 1 Pool")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject instanceof PlayerView activePlayer
                                                                        && !activePlayer.isOusted()
                                                                        && !controlsMinionMatching(
                                                                                        allOf(isReady(), hasSect(Sect.ANARCH)))
                                                                                        .test(game, activePlayer))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
                                                                                StandardGameActions.payPool(game, actionView
                                                                                                .controller()
                                                                                                .as(PlayerView.class), 1);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100055:burn")
                                                        .name("Anarch Revolt: Burn")
                                                        .political(ReferendumDefinition.builder("100055:burn")
                                                                        .resolvePassed((game, referendum) -> referendum
                                                                                        .sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card)))
                                                                        .build())
                                                        .assignable(isVampire())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && isReadyAndUnlocked().test(game, subject)
                                                                        && inPhase(Phase.MINION).test(game, subject))));

        add(cards, CardBuilder.create("100056")
                        .name("Anarch Salon")
                        .type("Political Action")
                        .sect(Sect.ANARCH)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .resolvePassed(StandardGameActions::resolveAnarchSalon))
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(isReadyAndUnlocked())));

        add(cards, ActionWave20Factories.anarchSecession("100057"));

        add(cards, CardBuilder.create("100058")
                                        .name("Anarch Troublemaker")
                                        .type("Master")
                                        .unique()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100058:lock_vampires")
                                                        .name("Anarch Troublemaker: Give Control & Lock Vampires")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                                                        && isActivePlayer().test(game, subject)
                                                                        && Optional.ofNullable(
                                                                                        game.view().player(subject.id()).prey())
                                                                                        .filter(prey -> !prey.isOusted())
                                                                                        .isPresent())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .selections(0, 2)
                                                                        .maxSelections(av -> {
                                                                                PlayerView prey = av.game().view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return 0;
                                                                                }
                                                                                int count = (int) av.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY)
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isVampire().test(
                                                                                                                av.game(), v))
                                                                                                .count();
                                                                                return Math.min(2, count);
                                                                        })
                                                                        .candidates(av -> {
                                                                                PlayerView prey = av.game().view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> v.optionalEnum(
                                                                                                                Attributes.REGION,
                                                                                                                Region.class,
                                                                                                                null) == Region.READY)
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null)))
                                                                                                .filter(v -> isVampire().test(
                                                                                                                av.game(), v))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(card.controllerId());
                                                                                PlayerView prey = ctrl.prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return;
                                                                                }
                                                                                String raw = actionView.optionalString(
                                                                                                Attributes.TARGET_MINION)
                                                                                                .orElse("");
                                                                                for (String part : raw.split(",")) {
                                                                                        if (!part.isBlank()) {
                                                                                                UUID targetId = UUID.fromString(
                                                                                                                part.trim());
                                                                                                game.views()
                                                                                                                .filter(v -> targetId
                                                                                                                                .equals(v.id()))
                                                                                                                .findFirst()
                                                                                                                .ifPresent(v -> v
                                                                                                                                .set(Attributes.LOCKED,
                                                                                                                                                true));
                                                                                        }
                                                                                }
                                                                                card.set(Attributes.CONTROLLER, prey.id());
                                                                                card.revokeProvidedGameActions();
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100058:burn_equipment")
                                                        .name("Anarch Troublemaker: Give Control & Burn Equipment")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.view().phase() == Phase.UNLOCK
                                                                        && game.view().currentWindow() == GameWindow.UNLOCK_PHASE
                                                                        && isActivePlayer().test(game, subject)
                                                                        && Optional.ofNullable(
                                                                                        game.view().player(subject.id()).prey())
                                                                                        .filter(prey -> !prey.isOusted())
                                                                                        .filter(prey -> game.views().anyMatch(
                                                                                                        eq -> eq.isInPlay()
                                                                                                                        && eq.optionalCard()
                                                                                                                                        .map(c -> "Equipment"
                                                                                                                                                        .equals(c.get(Card.TYPE)))
                                                                                                                                        .orElse(false)
                                                                                                                        && eq.attachedTo()
                                                                                                                                        .map(host -> prey
                                                                                                                                                        .id()
                                                                                                                                                        .equals(
                                                                                                                                                                        host.optionalId(Attributes.CONTROLLER)
                                                                                                                                                                                        .orElse(null)))
                                                                                                                                        .orElse(false)))
                                                                                        .isPresent())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                                                        .entityTypes(EntityType.CARD)
                                                                        .regions(Region.IN_PLAY)
                                                                        .candidates(av -> {
                                                                                PlayerView prey = av.game().view()
                                                                                                .player(av.controllerId())
                                                                                                .prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return List.of();
                                                                                }
                                                                                return av.game().views()
                                                                                                .filter(v -> v.isInPlay()
                                                                                                                && v.optionalCard()
                                                                                                                                .map(c -> "Equipment".equals(
                                                                                                                                                c.get(Card.TYPE)))
                                                                                                                                .orElse(false)
                                                                                                                && v.attachedTo()
                                                                                                                                .map(host -> prey.id()
                                                                                                                                                .equals(host.optionalId(
                                                                                                                                                                Attributes.CONTROLLER)
                                                                                                                                                                .orElse(null)))
                                                                                                                                .orElse(false))
                                                                                                .map(View::id)
                                                                                                .toList();
                                                                        })
                                                                        .build())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                PlayerView ctrl = game.view()
                                                                                                .player(card.controllerId());
                                                                                PlayerView prey = ctrl.prey();
                                                                                if (prey == null || prey.isOusted()) {
                                                                                        return;
                                                                                }
                                                                                actionView.optionalId(Attributes.TARGET_CARD)
                                                                                                .flatMap(id -> game.views()
                                                                                                                .filter(v -> id.equals(
                                                                                                                                v.id()))
                                                                                                                .findFirst())
                                                                                                .ifPresent(eq -> eq.burn(
                                                                                                                Region.ASH_HEAP));
                                                                                card.set(Attributes.CONTROLLER, prey.id());
                                                                                card.revokeProvidedGameActions();
                                                                                game.reconcile();
                                                                        }))));

        add(cards, CardBuilder.create("100059")
                        .name("Anarchist Uprising")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .resolvePassed(StandardGameActions::resolveAncillaEmpowerment))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave22Factories.anathema("100060"));

        add(cards, MasterCardFactories.ancestorSpirit("100061"));

        add(cards, ModifierReactionWave11Factories.ancestorsInsight("100062"));

        add(cards, CardBuilder.create("100063")
                        .name("The Ancestor's Talisman")
                        .type("Equipment")
                        .clan("Banu Haqim")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Banu Haqim"))
                                .usable(isReadyAndUnlocked())));

        add(cards, PoliticalWave22Factories.ancientInfluence("100064"));

        add(cards, CardBuilder.create("100065")
                        .name("Ancilla Empowerment")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .resolvePassed(StandardGameActions::resolveAncillaEmpowerment))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        add(cards, CombatWave9Factories.anestheticTouch("100066"));

        add(cards, CardBuilder.create("100067")
                                        .name("Angel of Berlin")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(controlsMinionMatching(allOf(isReady(), isImbued())))));

        add(cards, CardBuilder.create("102349")
                        .name("Angel's Gift")
                        .type("Combat")
                        .clan("Salubri")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102349:equip")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE))
                                .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                        .regions(Region.HAND)
                                        .candidates(av -> {
                                            View subject = av.subject().orElse(null);
                                            if (subject == null || !(av.controller() instanceof PlayerView player)) {
                                                return List.of();
                                            }
                                            return player.hand().stream()
                                                    .filter(c -> !c.id().equals(av.providerId().orElse(null)))
                                                    .filter(c -> c.optionalCard()
                                                            .filter(card -> "Equipment".equals(card.get(Card.TYPE)))
                                                            .filter(card -> card.weaponDefinition()
                                                                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                                                    .orElse(false))
                                                            .filter(card -> card.gameActions(av.game())
                                                                    .anyMatch(ga -> ga.isAssignable(av.game(), subject)))
                                                            .filter(card -> {
                                                                int poolCost = 0;
                                                                int bloodCost = 0;
                                                                String pc = card.get(Card.POOL_COST);
                                                                if (pc != null && !pc.isBlank()) {
                                                                    try {
                                                                        poolCost = Integer.parseInt(pc.trim());
                                                                    } catch (NumberFormatException ignored) {
                                                                        // non-numeric
                                                                    }
                                                                }
                                                                String bc = card.get(Card.BLOOD_COST);
                                                                if (bc != null && !bc.isBlank()) {
                                                                    try {
                                                                        bloodCost = Integer.parseInt(bc.trim());
                                                                    } catch (NumberFormatException ignored) {
                                                                        // non-numeric
                                                                    }
                                                                }
                                                                return player.pool() >= poolCost
                                                                        && subject.optionalInteger(Attributes.BLOOD, 0) >= bloodCost;
                                                            })
                                                            .isPresent())
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(vampireOfClan("Salubri"))
                                .usable((game, subject) -> game != null && subject != null
                                                && !subject.isUsedInCombatRound("102349")
                                                && game.view().currentCombat()
                                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                                && c.isCombatant(subject.id()))
                                                        .isPresent())
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> {
                                    View subject = av.subject().orElse(null);
                                    if (subject == null) {
                                        return;
                                    }
                                    subject.markUsedInCombatRound("102349");
                                    av.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(weapon -> {
                                                Card staticCard = weapon.optionalCard().orElse(null);
                                                int poolCost = 0;
                                                int bloodCost = 0;
                                                if (staticCard != null) {
                                                    String pc = staticCard.get(Card.POOL_COST);
                                                    if (pc != null && !pc.isBlank()) {
                                                        try {
                                                            poolCost = Integer.parseInt(pc.trim());
                                                        } catch (NumberFormatException ignored) {
                                                            // non-numeric
                                                        }
                                                    }
                                                    String bc = staticCard.get(Card.BLOOD_COST);
                                                    if (bc != null && !bc.isBlank()) {
                                                        try {
                                                            bloodCost = Integer.parseInt(bc.trim());
                                                        } catch (NumberFormatException ignored) {
                                                            // non-numeric
                                                        }
                                                    }
                                                }
                                                if (bloodCost > 0) {
                                                    StandardGameActions.payBlood(subject, bloodCost);
                                                }
                                                if (poolCost > 0 && av.controller() instanceof PlayerView player) {
                                                    StandardGameActions.payPool(game, player, poolCost);
                                                }
                                                weapon.moveTo(Region.IN_PLAY);
                                                subject.attachView(weapon);
                                                game.checkContest(weapon);
                                                subject.reconcile();
                                                if (av.controller() instanceof PlayerView player) {
                                                    player.reconcile();
                                                }
                                                String weaponName = staticCard != null ? staticCard.name() : "weapon";
                                                game.view().appendActionLogDetail(
                                                        av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                        "equipped " + weaponName);
                                            });
                                }))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102349:maneuver")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.CLOSE)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireOfClan("Salubri"))
                                .usable((game, subject) -> game != null && subject != null
                                                && !subject.isUsedInCombatRound("102349")
                                                && game.view().currentCombat()
                                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                                && c.isCombatant(subject.id()))
                                                        .isPresent())
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombatRound("102349")))));

        add(cards, CardBuilder.create("100068")
                                        .name("Anima Gathering")
                                        .type("Action")
                                        .disciplines("aus")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("aus"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("aus"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionFactories.animalMagnetism("100069"));

        add(cards, CardBuilder.create("100070")
                                        .name("Animalism")
                                        .type("Master")
                                        .disciplineMasterEffects("ani")
                                        .gameAction(StandardGameActions.disciplineMaster("ani")));

        add(cards, CardBuilder.create("100071")
                        .name("The Ankara Citadel, Turkey")
                        .type("Equipment")
                        .clan("Tremere")
                        .bloodCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Tremere"))
                                .usable(readyWithBlood(2))));

        add(cards, ActionWave20Factories.anonymousFreight("100072"));

        add(cards, MasterWave17Factories.antediluvianAwakening("100073"));

        add(cards, CardBuilder.create("100074")
                        .name("Anthelios, The Red Star")
                        .type("Event")
                        .gehenna()
                        .banned()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CardBuilder.create("102350")
                        .name("Anticipation")
                        .type("Combat")
                        .clan("Salubri")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102350:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102350:inf", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .bonusDamage(2)
                                                .damageType(DamageType.NORMAL)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    UUID weaponId = combat.optionalId(Attributes.ANTICIPATION_WEAPON).orElse(null);
                                                    combat.set(Attributes.ANTICIPATION_WEAPON, (String) null);
                                                    if (weaponId != null && game.hasView(weaponId)) {
                                                        View weaponView = game.getView(weaponId);
                                                        WeaponDefinition weaponDef = weaponView.optionalCard()
                                                                .flatMap(Card::weaponDefinition)
                                                                .orElse(null);
                                                        if (weaponDef != null) {
                                                            StrikeDefinition ws = weaponDef.strike();
                                                            if (weaponDef.oncePerRound()) {
                                                                combat.markWeaponUsedThisRound(weaponId);
                                                            }
                                                            if (opposing.kind() == StrikeKind.DODGE && !ws.undodgeable()) {
                                                                return;
                                                            }
                                                            int baseDmg = ws.fixedDamage().isPresent()
                                                                    ? ws.fixedDamage().getAsInt()
                                                                    : combat.effectiveStrength(striker.id()) + ws.bonusDamage().orElse(0);
                                                            int total = Math.max(0, baseDmg + 2);
                                                            if (total <= 0) {
                                                                return;
                                                            }
                                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                                    .packetId(combat.nextDamageSequence())
                                                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                                                    .sourceKind(DamageSourceKind.MINION)
                                                                    .sourceEntityId(striker.id())
                                                                    .sourceCardId(weaponView.optionalString(Attributes.CARD_ID).orElse("102350"))
                                                                    .damageType(ws.damageType().orElse(DamageType.NORMAL))
                                                                    .initialAmount(total)
                                                                    .fortitudeUnpreventable(ws.fortitudeUnpreventable())
                                                                    .build());
                                                            return;
                                                        }
                                                    }
                                                    if (opposing.kind() == StrikeKind.DODGE) {
                                                        return;
                                                    }
                                                    int total = Math.max(0, combat.effectiveStrength(striker.id())
                                                            + combat.handStrikeDamageBonus(striker.id()) + 2);
                                                    if (total <= 0) {
                                                        return;
                                                    }
                                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                                            .packetId(combat.nextDamageSequence())
                                                            .targetMinionId(combat.opposingMinionId(striker.id()))
                                                            .sourceKind(DamageSourceKind.MINION)
                                                            .sourceEntityId(striker.id())
                                                            .sourceCardId("102350")
                                                            .damageType(combat.handStrikeDamageType(striker.id()))
                                                            .initialAmount(total)
                                                            .build());
                                                })
                                                .build()))
                                .argument(net.vekn.vtes.effects.EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                        .entityTypes(net.vekn.vtes.enums.EntityType.CARD)
                                        .regions(Region.IN_PLAY)
                                        .selections(0, 1)
                                        .candidates(av -> {
                                            View subject = av.subject().orElse(null);
                                            CombatView combat = av.game().view().currentCombat().orElse(null);
                                            if (subject == null || combat == null || combat.isEquipmentForbidden(subject.id())) {
                                                return List.of();
                                            }
                                            return subject.attachedViews().stream()
                                                    .filter(v -> v.isInPlay() && !v.isContested())
                                                    .filter(v -> v.optionalCard()
                                                            .flatMap(Card::weaponDefinition)
                                                            .filter(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                                            .filter(w -> !w.oncePerRound() || !combat.hasUsedWeaponThisRound(v.id()))
                                                            .isPresent())
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .build())
                                .assignable(allOf(vampireWith("aus"), hasClan("Salubri")))
                                .usable(allOf(
                                        inCombatRange(CombatRange.CLOSE),
                                        (game, subject) -> game != null && subject != null
                                                && game.view().currentCombat()
                                                        .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                                && c.isCombatant(subject.id())
                                                                && c.declaredStrike(subject.id()).isEmpty())
                                                        .isPresent()))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> game.view().currentCombat().ifPresent(combat -> {
                                    UUID weaponId = av.optionalId(Attributes.TARGET_CARD).orElse(null);
                                    combat.set(Attributes.ANTICIPATION_WEAPON,
                                            weaponId != null ? weaponId.toString() : null);
                                })))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .cancelWindow()
                                .assignable(allOf(vampireWithSuperior("aus"), hasClan("Salubri")))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        (game, subject) -> {
                                            if (game == null || subject == null
                                                    || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                                                return false;
                                            }
                                            CombatView combat = game.view().currentCombat().orElse(null);
                                            if (combat == null || !combat.isCombatant(subject.id())) {
                                                return false;
                                            }
                                            var currentGa = game.view().currentGameAction().orElse(null);
                                            if (currentGa == null) {
                                                return false;
                                            }
                                            UUID oppId = combat.opposingMinionId(subject.id());
                                            if (!oppId.equals(currentGa.subjectId().orElse(null))) {
                                                return false;
                                            }
                                            return currentGa.definition().combatEffectDefinition()
                                                    .flatMap(CombatEffectDefinition::strikeDefinition)
                                                    .isPresent();
                                        }))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> {
                                    av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                    av.cancelParent();
                                })));

        add(cards, CardBuilder.create("100075")
                                        .name("Antithesis")
                                        .type("Action")
                                        .disciplines("jud")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(imbuedWith("jud"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatUtilityFactories.apparition("100076"));

        add(cards, CardBuilder.create("100077")
                        .name("Apportation")
                        .type("Combat")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.CONTINUE)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("tha")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("tha"))));

        add(cards, CardBuilder.create("100078")
                        .name("Approximation of Loyalty")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireWith("pre"), hasMinCapacity(7)))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireWithSuperior("pre"), hasMinCapacity(7)))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100079")
                                        .name("Aranthebes, The Immortal")
                                        .type("Action")
                                        .unique()
                                        .poolCost(1)
                                        .actionModifier(LibraryActionModifiers.aranthebesDefensiveBleedPenalty())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> action.actingPlayer()
                                                                                                        .ifPresent(player -> {
                                                                                                                card.set(Attributes.CONTROLLER,
                                                                                                                                player.id());
                                                                                                                card.set(Attributes.LOCKED,
                                                                                                                                false);
                                                                                                                card.moveTo(Region.IN_PLAY);
                                                                                                                player.attachView(
                                                                                                                                card);
                                                                                                                game.checkContest(
                                                                                                                                card);
                                                                                                                player.reconcile();
                                                                                                        }))))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100079:stealth")
                                                        .name("Aranthebes, The Immortal: Lock for -1 Stealth to Predator")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                hasActiveAction(),
                                                                inActionState(
                                                                                        net.vekn.vtes.enums.ActionState.DECLARED,
                                                                                        net.vekn.vtes.enums.ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                                                                                        net.vekn.vtes.enums.ActionState.MODIFY_ACTION,
                                                                                        net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS,
                                                                                        net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT,
                                                                                        net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED),
                                                                (game, subject) -> {
                                                                                if (!(subject instanceof PlayerView player)
                                                                                                || player.predator() == null) {
                                                                                        return false;
                                                                                }
                                                                                return game.view().currentAction()
                                                                                                .map(a -> player.predator().id()
                                                                                                                .equals(a.actingPlayerId()))
                                                                                                .orElse(false);
                                                                        }))
                                                        .usable(providerUnlockedControlledBySubject())
                                                        .evaluate((game, av) -> av.provider().ifPresent(aranthebes -> {
                                                                aranthebes.set(Attributes.LOCKED, true);
                                                                game.view().currentAction().ifPresent(action -> {
                                                                        action.set(Attributes.STEALTH,
                                                                                        action.optionalInteger(
                                                                                                        Attributes.STEALTH, 0)
                                                                                                        - 1);
                                                                        game.view().appendActionLogDetail(
                                                                                        av.optionalId(Attributes.ACTION_LOG_ID)
                                                                                                        .orElse(null),
                                                                                        "-1 stealth from Aranthebes");
                                                                });
                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100079:shuffle")
                                                        .name("Shuffle Aranthebes, The Immortal into Owner's Library")
                                                        .action(ActionDefinition.builder("100079:shuffle")
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> {
                                                                                                card.optionalId(Attributes.ATTACHED_TO)
                                                                                                                .filter(game::hasView)
                                                                                                                .map(game::getView)
                                                                                                                .ifPresent(host -> host
                                                                                                                                .detachView(card));
                                                                                                card.set(Attributes.ATTACHED_TO,
                                                                                                                (String) null);
                                                                                                card.set(Attributes.LOCKED,
                                                                                                                false);
                                                                                                card.set(Attributes.CONTESTED,
                                                                                                                false);
                                                                                                PlayerView owner = game.view()
                                                                                                                .player(card.ownerId());
                                                                                                card.set(Attributes.CONTROLLER,
                                                                                                                owner.id());
                                                                                                card.set(Attributes.INDEX, owner
                                                                                                                .library()
                                                                                                                .size());
                                                                                                card.moveTo(Region.LIBRARY);
                                                                                                game.reconcile();
                                                                                                owner.shuffle(owner.library());
                                                                                                game.view().appendCurrentActionLogDetail(
                                                                                                                "shuffled Aranthebes into library");
                                                                                        })))
                                                        .assignable(allOf(isVampire(), hasMinCapacity(5)))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(providerInPlay())));

        add(cards, CardBuilder.create("100080")
                                        .name("Arcane Appraiser")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(1)
                                        .unique()
                                        .clan("Toreador")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Toreador"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100081")
                                        .name("Arcane Library")
                                        .type("Master")
                                        .clan("Tremere")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Tremere")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100081:use")
                                                        .name("Arcane Library: Put Blood on Uncontrolled Tremere")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.INFLUENCE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && provider.controllerId().equals(player.id())
                                                                        && existsViewMatching(allOf(
                                                                                        isVampire(),
                                                                                        hasClan("Tremere"),
                                                                                        inRegion(Region.UNCONTROLLED),
                                                                                        (g, v) -> player.id().equals(
                                                                                                        v.controllerId())))
                                                                                        .test(game, subject))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_MINION, hasClan("Tremere")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                StandardGameActions.gainBloodCapped(target, 1);
                                                                        }))));
    }

    /**
     * Registers part 3 of LibraryCardsA (42 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, MasterWave12Factories.arcanumChapterhouseAlexandria("100082"));

        add(cards, AllyRetainerFactories.arcanumInvestigator("100083"));

        add(cards, CardBuilder.create("100084")
                        .name("Archon")
                        .type("Political Action")
                        .trigger(LibraryActionModifiers.archonBlockAttemptBloodBurnTrigger())
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder("100084")
                                        .term(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                                .candidates(av -> av.game().views()
                                                        .filter(v -> v.isInPlay()
                                                                && !v.isContested()
                                                                && vampireOfSect(Sect.CAMARILLA).test(av.game(), v))
                                                        .map(View::id)
                                                        .toList())
                                                .build())
                                        .resolvePassed((game, ref) -> ref.sourceCard().ifPresent(card -> ref
                                                .optionalId(Attributes.TARGET_MINION)
                                                .map(game::getView)
                                                .filter(View::isInPlay)
                                                .ifPresent(target -> {
                                                    card.moveTo(Region.IN_PLAY);
                                                    card.set(Attributes.CONTROLLER, target.controllerId());
                                                    target.attachView(card);
                                                    card.syncProvidedGameActions();
                                                    game.reconcile();
                                                }))))
                                .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                .usable(isReadyAndUnlocked()))
                        .providedGameAction(GameActionDefinitionBuilder.create("100084:enter_combat")
                                .name("Archon: Enter Combat")
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(true)
                                        .enterCombat()
                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                .assignable(isVampire())
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        (game, subject) -> subject != null && game.views().anyMatch(v -> v.isInPlay()
                                                && !v.isContested()
                                                && isVampire().test(game, v)
                                                && isReady().test(game, v)
                                                && !subject.controllerId().equals(v.controllerId()))))
                                .usable(providerAttachedToSubject())
                                .argument(StandardGameActions.otherControllerMinionTargetArgument(
                                        allOf(isVampire(), isReady()))))
                        .providedGameAction(GameActionDefinitionBuilder.create("100084:burn_referendum")
                                .name("Archon: Call Referendum to Burn")
                                .political(ReferendumDefinition.builder("100084:burn_referendum")
                                        .resolvePassed((game, ref) -> ref.sourceCard()
                                                .filter(View::isInPlay)
                                                .ifPresent(archon -> StandardGameActions.burnPermanentToAshHeap(game, archon))))
                                .assignable(vampireOfSect(Sect.CAMARILLA))
                                .usable(isReadyAndUnlocked())
                                .usable(providerInPlay()))
                        .trigger(net.vekn.vtes.triggers.TriggerDefinitionBuilder.create("100084:no_blood_hunt")
                                .name("Archon: No Blood Hunt on Attached Vampire")
                                .onBloodHuntStart()
                                .effect((game, trigger, context) -> trigger.source(game)
                                        .filter(v -> v.isInPlay() && !v.isContested())
                                        .flatMap(View::attachedToId)
                                        .filter(hostId -> context.diableristId().filter(hostId::equals).isPresent())
                                        .ifPresent(hostId -> {
                                            UUID refId = context.subjectId();
                                            if (refId != null && game.hasView(refId)
                                                    && game.getView(refId) instanceof net.vekn.vtes.views.ReferendumView ref) {
                                                ref.cancelBloodHuntStart();
                                            }
                                        }))));

        add(cards, CardBuilder.create("100085")
                                        .name("Archon Investigation")
                                        .type("Master")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(allOf(
                                                                        canPayPool(3),
                                                                        (game, subject) -> {
                                                                                ActionView action = game.view().currentAction()
                                                                                                .orElse(null);
                                                                                return action != null
                                                                                                && action.actionKind() == ActionKind.BLEED
                                                                                                && action.state() == net.vekn.vtes.enums.ActionState.BLOCKS_DECLINED
                                                                                                && subject != null
                                                                                                && subject.id().equals(action
                                                                                                                .targetPlayerId()
                                                                                                                .orElse(null))
                                                                                                && action.bleedAmount() >= 4;
                                                                        }))
                                                        .evaluate((game, av) -> game.view().currentAction()
                                                                        .ifPresent(action -> {
                                                                                game.queue().push(Events.changeMinionRegion(
                                                                                                action.actingMinionId(),
                                                                                                Region.ASH_HEAP,
                                                                                                net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
                                                                                action.failAction();
                                                                        }))));

        add(cards, CardBuilder.create("100086")
                        .name("Argent Baton")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CombatUtilityFactories.armorOfCainesFury("100087"));

        add(cards, CardBuilder.create("100088")
                                        .name("Armor of Terra")
                                        .type("Action")
                                        .disciplines("vis tha")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tha"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("vis"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("vis"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatUtilityFactories.armorOfVitality("100089"));

        add(cards, AllyRetainerFactories.armsDealer("100090"));

        add(cards, CardBuilder.create("102275")
                        .name("Arms of Ahriman")
                        .type("Combat")
                        .disciplines("obl")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                                .assignable(vampireWith("obl"))
                                .usable(canGainLimitedAdditionalStrike()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102275:dodge", StrikeKind.DODGE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build())
                                        .limitedAdditionalStrike(true)
                                        .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                            if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                                combat.addLimitedAdditionalStrike(subject.id());
                                            }
                                        })))
                                .assignable(vampireWithSuperior("obl"))));

        add(cards, CombatCardFactories.armsOfTheAbyss("100091"));

        add(cards, ModifierReactionWave11Factories.armyOfApparitions("100092"));

        add(cards, CardBuilder.create("100093")
                                        .name("Army of Rats")
                                        .type("Action")
                                        .disciplines("ani")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction(StandardGameActions::putPlayedActionCardInPlay))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100093:unlock_burn")
                                                        .name("Army of Rats: Prey Burns 1 Pool")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.isUsedThisTurn()
                                                                        && subject instanceof PlayerView ctrl
                                                                        && !ctrl.isOusted()
                                                                        && ctrl.id().equals(provider.controllerId())
                                                                        && ctrl.prey() != null
                                                                        && !ctrl.prey().isOusted())
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
                                                                                PlayerView prey = actionView.controller()
                                                                                                .as(PlayerView.class).prey();
                                                                                if (prey != null && !prey.isOusted()) {
                                                                                        StandardGameActions.payPool(game, prey,
                                                                                                        1);
                                                                                }
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(StandardGameActions.burnInPlayCardAction("100093")));

        add(cards, ActionCardFactories.arson("100094"));

        add(cards, MasterWave12Factories.theArtHoleNewYork("102369"));

        add(cards, CardBuilder.create("100095")
                                        .name("Art Museum")
                                        .type("Master")
                                        .clan("Toreador")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Toreador")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("100095:use")
                                                        .name("Art Museum: Put Blood on Uncontrolled Toreador")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.INFLUENCE),
                                                                        isActivePlayer()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject instanceof PlayerView player
                                                                        && provider.controllerId().equals(player.id())
                                                                        && existsViewMatching(allOf(
                                                                                        isVampire(),
                                                                                        hasClan("Toreador"),
                                                                                        inRegion(Region.UNCONTROLLED),
                                                                                        (g, v) -> player.id().equals(
                                                                                                        v.controllerId())))
                                                                                        .test(game, subject))
                                                        .argument(StandardGameActions.uncontrolledVampireTargetArgument(
                                                                        Attributes.TARGET_MINION, hasClan("Toreador")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(provider -> {
                                                                                provider.set(Attributes.LOCKED, true);
                                                                                View target = game.getView(actionView
                                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                                StandardGameActions.gainBloodCapped(target, 1);
                                                                        }))));

        add(cards, MasterWave21Factories.theArtOfLove("100096"));

        add(cards, CardBuilder.create("100097")
                        .name("The Art of Memory")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(isVampire(), isBlackHand()))
                                .usable(isReady())));

        add(cards, MasterWave12Factories.theArtOfPain("100098"));

        add(cards, ActionCardFactories.gainPoolAction(
                                        "100099", "Art Scam", "Toreador antitribu",
                                        vampireOfClan("Toreador antitribu"), 2));

        add(cards, CardBuilder.create("100100")
                                        .name("Art's Traumatic Essence")
                                        .type("Action")
                                        .disciplines("mel aus")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("aus"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mel"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mel"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, MasterWave21Factories.artisticallyInept("100101"));

        add(cards, ModifierReactionFactories.asTheCrow("100102"));

        add(cards, AllyRetainerFactories.asanbonsamGhoul("100103"));

        add(cards, CardBuilder.create("100104")
                                        .name("Ascendance")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                player.set(Attributes.POOL, player.pool() + 1);
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, CombatWave19Factories.ashesToAshes("100105"));

        add(cards, CardBuilder.create("100106")
                                        .name("Ashur Tablets")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100107")
                        .name("Assault Rifle")
                        .type("Equipment")
                        .poolCost(5)
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.fixedDamage(
                                                "100107:strike",
                                                StrikeKind.WEAPON_STRIKE,
                                                4,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED)
                                .maneuverGrant(ManeuverGrant.builder("100107:maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 5, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(5))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100108")
                                        .name("Asylum Hunting Ground")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Malkavian", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("100109")
                                        .name("Atonement")
                                        .type("Action")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), hasMaxCapacity(5)))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("100110")
                                        .name("Augur")
                                        .type("Action")
                                        .disciplines("viz")
                                        .convictionCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(imbuedWith("viz"))
                                                        .usable(allOf(isReadyAndUnlocked(), canPayConviction(1)))));

        add(cards, CardBuilder.create("102310")
                                        .name("Augury of Doom")
                                        .type("Action")
                                        .path("Caine")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                StandardGameActions.putPlayedActionCardInPlay(
                                                                                                game, action);
                                                                                StandardGameActions.checkAuguryOfDoom(game);
                                                                        }))
                                                        .assignable(allOf(isVampire(), hasPath("Caine")))
                                                        .usable(allOf(
                                                                isReadyAndUnlocked(),
                                                                (game, subject) -> game != null && subject != null
                                                                                        && StandardGameActions
                                                                                                        .countControlledInPlayCopies(
                                                                                                                        game,
                                                                                                                        subject.controllerId(),
                                                                                                                        "102310") == 0)))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102310:prey_unlock_burn")
                                                        .name("Augury of Doom: Burn Pool per Torpor Vampire")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                isPlayer(),
                                                                inPhase(Phase.UNLOCK),
                                                                inWindow(GameWindow.UNLOCK_PHASE),
                                                                isActivePlayer(),
                                                                (game, subject) -> game != null && game.view()
                                                                                        .currentGameAction().isEmpty()))
                                                        .usable((game, provider, subject) -> {
                                                                if (provider == null || !provider.isInPlay()
                                                                                || provider.isContested()
                                                                                || provider.isUsedThisTurn()
                                                                                || !(subject instanceof PlayerView activePlayer)
                                                                                || activePlayer.isOusted()) {
                                                                        return false;
                                                                }
                                                                PlayerView ctrl = game.view().player(provider.controllerId());
                                                                PlayerView prey = ctrl != null ? ctrl.prey() : null;
                                                                if (prey == null || prey.isOusted()
                                                                                || !prey.id().equals(activePlayer.id())) {
                                                                        return false;
                                                                }
                                                                return game.views().anyMatch(v -> prey.id().equals(
                                                                                v.optionalId(Attributes.CONTROLLER)
                                                                                                .orElse(null))
                                                                                && v.optionalEnum(Attributes.REGION,
                                                                                                Region.class,
                                                                                                null) == Region.TORPOR
                                                                                && isVampire().test(game, v));
                                                        })
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.markUsedThisTurn();
                                                                                PlayerView prey = actionView.controller()
                                                                                                .as(PlayerView.class);
                                                                                int torporCount = (int) game.views()
                                                                                                .filter(v -> prey.id().equals(v
                                                                                                                .optionalId(Attributes.CONTROLLER)
                                                                                                                .orElse(null))
                                                                                                                && v.optionalEnum(
                                                                                                                                Attributes.REGION,
                                                                                                                                Region.class,
                                                                                                                                null) == Region.TORPOR
                                                                                                                && isVampire().test(
                                                                                                                                game,
                                                                                                                                v))
                                                                                                .count();
                                                                                if (torporCount > 0) {
                                                                                        StandardGameActions.payPool(game, prey,
                                                                                                        torporCount);
                                                                                }
                                                                                StandardGameActions.checkAuguryOfDoom(game);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, ModifierReactionWave11Factories.auraAbsorption("100111"));

        add(cards, CardBuilder.create("100112")
                        .name("Aura of Invincibility")
                        .type("Action Modifier")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isVampire())
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CombatWave19Factories.auraReading("100113"));

        add(cards, CardBuilder.create("100114")
                                        .name("Auspex")
                                        .type("Master")
                                        .disciplineMasterEffects("aus")
                                        .gameAction(StandardGameActions.disciplineMaster("aus")));

        add(cards, PoliticalWave13Factories.autarkisPersecution("100115"));

        add(cards, PoliticalWave22Factories.autoDaFe("100116"));

        add(cards, CombatWave15Factories.autonomicMastery("100117"));

        add(cards, ModifierReactionWave18Factories.aversion("100118"));

        add(cards, CardBuilder.create("100119")
                        .name("Awe")
                        .type("Action Modifier")
                        .disciplines("pre")
                        .bloodCost("X")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> effect.set(
                                                Attributes.VOTES,
                                                effect.optionalInteger(Attributes.AMOUNT, 0) + 1)))
                                .argument(StandardGameActions.aweBloodAmountArgument(Attributes.AMOUNT))
                                .assignable(vampireWith("pre"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))
                                .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> effect.set(
                                                Attributes.VOTES,
                                                2 * effect.optionalInteger(Attributes.AMOUNT, 0) + 1)))
                                .argument(StandardGameActions.aweBloodAmountArgument(Attributes.AMOUNT))
                                .assignable(vampireWithSuperior("pre"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))
                                .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 0))));

        add(cards, CardBuilder.create("100120")
                                        .name("Aye")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));
    }
}
