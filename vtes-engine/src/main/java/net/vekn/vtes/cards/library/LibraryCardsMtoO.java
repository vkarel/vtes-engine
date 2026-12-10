package net.vekn.vtes.cards.library;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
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
import net.vekn.vtes.effects.CombatWave9Factories;
import net.vekn.vtes.effects.CostModifier.CostDelta;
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
import net.vekn.vtes.effects.ModifierReactionFactories;
import net.vekn.vtes.effects.ModifierReactionWave11Factories;
import net.vekn.vtes.effects.ModifierReactionWave18Factories;
import net.vekn.vtes.effects.ModifierReactionWave25Factories;
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.OptionChoiceArgument;
import net.vekn.vtes.effects.PoliticalCardFactories;
import net.vekn.vtes.effects.PoliticalWave13Factories;
import net.vekn.vtes.effects.PoliticalWave22Factories;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.ReactionWave24Factories;
import net.vekn.vtes.effects.ReactionWave25Factories;
import net.vekn.vtes.effects.ReferendumDefinition;
import net.vekn.vtes.effects.RetainerWave25Factories;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionResolutionTiming;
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
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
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
 * Library cards sorted M–O (ignoring leading "The ").
 */
public final class LibraryCardsMtoO {

    private LibraryCardsMtoO() {
    }

    /**
     * Registers part 1 of LibraryCardsMtoO (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101136")
                                        .name("Maabara")
                                        .type("Master")
                                        .location()
                                        .clan("Harbinger of Skulls")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Harbinger of Skulls"))));

        add(cards, CombatWave23Factories.machineBlitz("101137"));

        add(cards, CardBuilder.create("101138")
                                        .name("Madman's Quill")
                                        .type("Action")
                                        .disciplines("aus dem")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "dem"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "dem"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101139")
                                        .name("Madness Network")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian"))));

        add(cards, CardBuilder.create("101140")
                                        .name("Madness of the Bard")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .poolCost(2)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Malkavian")))));

        add(cards, ModifierReactionWave25Factories.madrigal("101141"));

        add(cards, CombatWave23Factories.magazine("101142"));

        add(cards, CardBuilder.create("101143")
                                        .name("Magic of the Smith")
                                        .type("Action")
                                        .disciplines("tha")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction(LibraryActionHelpers::resolveMagicOfTheSmith))
                                                        .assignable(vampireWith("tha"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> hasEquippableLibraryEquipment(game,
                                                                                        subject)))
                                                        .argument(LibraryActionHelpers.magicOfTheSmithTargetArgument()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(3)
                                                                        .directed(false)
                                                                        .resolveAction(LibraryActionHelpers::resolveMagicOfTheSmith))
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                (game, subject) -> hasEquippableLibraryEquipment(game,
                                                                                        subject)))
                                                        .argument(LibraryActionHelpers.magicOfTheSmithTargetArgument())));

        add(cards, CardBuilder.create("102331")
                        .name("Magnetic Authority")
                        .type("Action Modifier")
                        .path("Power and the Inner Voice")
                        .disciplines("dom pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> StandardGameActions.resolveMagneticAuthority(
                                                game, action, effect, false)))
                                .argument(StandardGameActions.magneticAuthorityTargetArgument())
                                .assignable(allOf(vampireWithAny("dom", "pot"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        isReady(),
                                        hasActivePoliticalReferendum(),
                                        inReferendumState(ReferendumState.POST_REFERENDUM),
                                        referendumPassed(),
                                        (game, subject) -> game != null && subject != null && game.views().anyMatch(v ->
                                                subject.controllerId().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                        && v.optionalEnum(Attributes.REGION, Region.class, null)
                                                                == Region.UNCONTROLLED
                                                        && isVampire().test(game, v)
                                                        && hasSect(Sect.SABBAT).test(game, v)))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> StandardGameActions.resolveMagneticAuthority(
                                                game, action, effect, true)))
                                .assignable(allOf(vampireWithAnySuperior("dom", "pot"), hasPath("Power and the Inner Voice")))
                                .usable(allOf(
                                        isReady(),
                                        hasActivePoliticalReferendum(),
                                        inReferendumState(ReferendumState.POST_REFERENDUM),
                                        referendumPassed()))));

        add(cards, CardBuilder.create("101144")
                        .name("Majesty")
                        .type("Combat")
                        .disciplines("pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101144:sce", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("pre"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101144:sce_sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) ->
                                                        striker.set(Attributes.LOCKED, false))
                                                .build()))
                                .assignable(vampireWithSuperior("pre"))
                                .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("101145")
                                        .name("Major Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, ModifierReactionWave18Factories.makeAnExample("101146"));

        add(cards, CardBuilder.create("101147")
                                        .name("Make the Misere")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("cel obf pot")
                                        .combatEffect(CombatEffectDefinition.builder("101147:maneuver")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .maneuverGrant(ManeuverGrant.builder("101147:maneuver")
                                                                        .direction(CombatRangeDirection.EITHER)
                                                                        .usage(CombatGrantUsage.SINGLE_USE)
                                                                        .build()))
                                        .combatEffect(CombatEffectDefinition.builder("101147:strength")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .delta(Attributes.STRENGTH, 1, "Make the Misere [pot] (+1 strength)"))
                                        .gameAction(makeTheMisereAction()));

        add(cards, AllyRetainerFactories.malajitChandramouli("101148"));

        add(cards, CardBuilder.create("101149")
                                        .name("Maleficia")
                                        .type("Master")
                                        .trifle()
                                        .disciplineMasterEffects("mal")
                                        .gameAction(StandardGameActions.disciplineMaster("mal")));

        add(cards, MasterWave21Factories.malkavianDementia("101150"));

        add(cards, CardBuilder.create("101151")
                                        .name("Malkavian Derangement: Alternate Personality")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, MasterWave21Factories.malkavianDerangementParanoia("101152"));

        add(cards, CardBuilder.create("101153")
                                        .name("Malkavian Game")
                                        .type("Master")
                                        .clan("Malkavian antitribu")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian antitribu"))));

        add(cards, PoliticalCardFactories.clanJusticar("101154", "Malkavian"));

        add(cards, CardBuilder.create("101155")
                                        .name("Malkavian Prank")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian"))));

        add(cards, CardBuilder.create("101156")
                        .name("Malkavian Rider Clause")
                        .type("Reaction")
                        .clan("Malkavian")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction())
                                .assignable(vampireOfClan("Malkavian"))
                                .usable(allOf(
                                        readyToReactWithBlood(1),
                                        inReferendumState(ReferendumState.POLLING),
                                        (game, subject) -> game != null && game.view().currentReferendum()
                                                .map(r -> r.castVotes().isEmpty()
                                                        && r.castVotesFor() == 0
                                                        && r.castVotesAgainst() == 0)
                                                .orElse(false)))));

        add(cards, MasterWave17Factories.theMalkavianSevenMiseries("101157"));

        add(cards, CardBuilder.create("101158")
                                        .name("Malkavian Time Auction")
                                        .type("Master")
                                        .clan("Malkavian")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Malkavian"))));

        add(cards, CardBuilder.create("101159")
                        .name("Malleable Visage")
                        .type("Action Modifier")
                        .disciplines("vic")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("vic"))
                                .usable(readyWithBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("vic"))
                                .usable(readyWithBlood(1))));

        add(cards, CombatWave19Factories.manstopperRounds("101160"));

        add(cards, ActionWave20Factories.mantleOfTheBestialMajesty("101161"));

        add(cards, CardBuilder.create("101162")
                        .name("Mantle of the Moon")
                        .type("Action Modifier")
                        .clan("Ravnos")
                        .bloodCost(4)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .forbidsBlock((g, act, eff, cand) -> true))
                                .assignable(vampireOfClan("Ravnos"))
                                .usable(allOf(isReady(), canPayBlood(4), asActionIsAnnounced()))));

        add(cards, CardBuilder.create("101163")
                                        .name("Mapatano Utando")
                                        .type("Master")
                                        .clan("Akunanse")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Akunanse"))));

        add(cards, AllyRetainerFactories.marijavaGhoul("101164"));

        add(cards, CardBuilder.create("101165")
                                        .name("Marijava Thuggee")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(allOf(isVampire(), isBlackHand()))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101166")
                                        .name("Mark of Damnation")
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

        add(cards, PoliticalWave13Factories.markOfTheDamned("101167"));

        add(cards, EquipmentCardFactories.rangedWeapon(
                        "101168", "Mark V", 2, 4, DamageType.NORMAL, false, false, true, 1));

        add(cards, CardBuilder.create("101169")
                        .name("Marked Path")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("obf"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("obf"))
                                .usable(isReady())));

        add(cards, ActionWave16Factories.markedTerritory("101170"));

        add(cards, CardBuilder.create("101171")
                                        .name("Market Square")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Banu Haqim")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1, controlsMinionMatching(allOf(isReady(), hasClan("Banu Haqim")))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101171:intercept")
                                                        .name("Market Square: +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from Market Square"))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(allOf(isBlockingMinion(), canGainIntercept()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate(av -> av.provider()
                                                                        .ifPresent(p -> p.set(Attributes.LOCKED, true)))));

        add(cards, MasterWave17Factories.theMarrakeshCodex("101172"));

        add(cards, ActionWave16Factories.martialRitus("101173"));

        add(cards, CardBuilder.create("101174")
                        .name("Martinelli's Ring")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101175")
                        .name("Martyr's Resilience")
                        .type("Combat")
                        .disciplines("aus for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .nonCombatant()
                                .assignable(vampireWithAll("aus", "for"))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                        (game, subject) -> LibraryCombatHelpers.hasPreventableCombatDamageForFortitude(game)))
                                .evaluate((game, actionView) -> LibraryCombatHelpers.applyMartyrsResilience(game, actionView, 0)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .nonCombatant()
                                .assignable(vampireWithAllSuperior("aus", "for"))
                                .usable(allOf(
                                        isReadyAndUnlocked(),
                                        inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                        (game, subject) -> LibraryCombatHelpers.hasPreventableCombatDamageForFortitude(game)))
                                .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                        .min(actionView -> 0)
                                        .max(actionView -> actionView.subject()
                                                .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                                .orElse(0))
                                        .unit("blood")
                                        .build())
                                .evaluate((game, actionView) -> {
                                    int burn = actionView.optionalInteger(Attributes.BLOOD_TO_BURN, 0);
                                    if (burn > 0) {
                                        actionView.subject().ifPresent(s -> StandardGameActions.payBlood(s, burn));
                                    }
                                    LibraryCombatHelpers.applyMartyrsResilience(game, actionView, burn);
                                })));

        add(cards, ActionWave20Factories.masaiBloodMilk("101176"));

        add(cards, ModifierReactionWave18Factories.masca("101177"));

        add(cards, CombatWave15Factories.maskEmpathy("101178"));

        add(cards, CardBuilder.create("101179")
                        .name("Mask of a Thousand Faces")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("obf"))
                                .usable(isReadyAndUnlocked()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("obf"))
                                .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 2 of LibraryCardsMtoO (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101180")
                                        .name("Masochism")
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

        add(cards, CombatWave23Factories.masqueOfJudas("101181"));

        add(cards, RetainerWave25Factories.masquer("101182"));

        add(cards, CardBuilder.create("101183")
                                        .name("Masquerade Endangered")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, PoliticalWave22Factories.masqueradeEnforcement("101184"));

        add(cards, ActionWave20Factories.massReality("101185"));

        add(cards, CardBuilder.create("101186")
                        .name("Massassi's Honor")
                        .type("Action Modifier")
                        .clan("Osebo")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Osebo"))
                                .usable(isReady())));

        add(cards, CardBuilder.create("101187")
                                        .name("The Mausoleum, Venice")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Giovanni")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1, controlsMinionMatching(allOf(isReady(), hasClan("Giovanni")))))
                                        .providedGameAction(StandardGameActions.mausoleumVeniceVotes()));

        add(cards, CombatWave15Factories.mayaparisatya("101188"));

        add(cards, MasterWave12Factories.mbareMarketHarare("101189"));

        add(cards, EquipmentCardFactories.meleeWeapon(
                        "101190", "Meat Cleaver", 1, 1, DamageType.NORMAL, false, false));

        add(cards, CardBuilder.create("101191")
                        .name("Meat Hook")
                        .type("Equipment")
                        .combatEffect(CombatEffectDefinition.builder("101191:press")
                                .duration(CombatEffectDuration.ROUND)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.builder("101191:strike", StrikeKind.WEAPON_STRIKE)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .bonusDamage(1)
                                                .damageType(DamageType.NORMAL)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE) {
                                                        return;
                                                    }
                                                    int amount = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                                    if (amount > 0) {
                                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                                .packetId(combat.nextDamageSequence())
                                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                                .sourceKind(DamageSourceKind.MINION)
                                                                .sourceEntityId(striker.id())
                                                                .sourceCardId("101191")
                                                                .damageType(DamageType.NORMAL)
                                                                .initialAmount(amount)
                                                                .build());
                                                    }
                                                    if (combat.range() == CombatRange.CLOSE
                                                            && source != null
                                                            && !source.isUsedInCombat("101191:press")) {
                                                        source.markUsedInCombat("101191:press");
                                                        CombatEffectView.builder(game)
                                                                .combatId(combat.id())
                                                                .definitionId("101191:press")
                                                                .duration(CombatEffectDuration.ROUND)
                                                                .usesRemaining(1)
                                                                .index(combat.nextEffectSequence())
                                                                .subjectId(striker.id())
                                                                .sourceCardId(source.id())
                                                                .cardId("101191")
                                                                .build();
                                                        combat.reconcile();
                                                    }
                                                })
                                                .build())
                                .weaponType(WeaponDefinition.WeaponType.MELEE)
                                .oncePerRound(true))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 0, 0, null)))
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("101191:destroy")
                                .name("Meat Hook: Destroy Weapon (1 Blood, First Strike)")
                                .combat(CombatEffectDefinition.builder("101191:destroy")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101191:destroy", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE)
                                                .firstStrike(true)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                                        return;
                                                    }
                                                    UUID oppId = combat.opposingMinionId(striker.id());
                                                    source.optionalId(Attributes.SOURCE_CARD)
                                                            .filter(game::hasView)
                                                            .map(game::getView)
                                                            .filter(hook -> hook.isInPlay()
                                                                    && !hook.isContested()
                                                                    && oppId.equals(
                                                                            hook.optionalId(Attributes.ATTACHED_TO)
                                                                                    .orElse(null)))
                                                            .ifPresent(hook -> {
                                                                StandardGameActions.burnPermanentToAshHeap(game, hook);
                                                                combat.recordCombatLog("STRIKE", striker.id(),
                                                                        "Destroyed Meat Hook");
                                                            });
                                                })
                                                .build()))
                                .variableBloodCost((game, av) -> 1)
                                .assignable(vampireWith("pot"))
                                .usable(allOf(inCombatRange(CombatRange.CLOSE), canPayBlood(1)))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                        && c.range() == CombatRange.CLOSE
                                                        && c.isCombatant(subject.id())
                                                        && c.declaredStrike(subject.id()).isEmpty()
                                                        && provider.attachedToId()
                                                                .map(host -> c.opposingMinionId(subject.id()).equals(host))
                                                                .orElse(false))
                                                .isPresent())));

        add(cards, PoliticalWave22Factories.theMeddlingOfSemsith("101192"));

        add(cards, CardBuilder.create("101193")
                                        .name("Media Influence")
                                        .type("Action")
                                        .disciplines("pre")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                resolveBleedAction(game, action);
                                                                        }))
                                                        .assignable(vampireWith("pre"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                UUID playerId = action.actingPlayerId();
                                                                                game.views()
                                                                                                .filter(v -> v.optionalId(
                                                                                                                Attributes.CONTROLLER)
                                                                                                                .map(playerId::equals)
                                                                                                                .orElse(false))
                                                                                                .filter(v -> isVampire()
                                                                                                                .test(game, v)
                                                                                                                && isReadyAndUnlocked()
                                                                                                                                .test(game, v))
                                                                                                .forEach(v -> gainBlood(v, 1));
                                                                        }))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("102252")
                                        .name("Meditative Grove")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .clan("Salubri")
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Salubri", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood(hasClan("Salubri")))
                                        .providedGameAction(GameActionDefinitionBuilder.create("102252:cancel_frenzy")
                                                        .name("Meditative Grove: Lock to Cancel Frenzy Card")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && subject.id().equals(provider.controllerId())
                                                                        && game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                                                                        && hasPriority().test(game, subject)
                                                                        && StandardGameActions
                                                                                        .isFrenzyPlayedOnControlledSalubri(game,
                                                                                                        subject.id()))
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true));
                                                                av.cancelParent();
                                                        })));

        add(cards, AllyRetainerFactories.mehemetAhlIBatin("101194"));

        add(cards, CombatWave15Factories.meiaLua("102385"));

        add(cards, CardBuilder.create("101195")
                        .name("Melange")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Melange"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Melange")
                                        .resolutionEffect(new ActionResolutionEffect(
                                                ActionResolutionTiming.ON_BLOCKED, StandardGameActions::attachMelangeOnBlock)))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept()))
                                .usable((game, provider, subject) -> provider != null && provider.region() == Region.HAND))
                        .gameAction(GameActionDefinitionBuilder.create(StandardGameActions.MELANGE_BLEED)
                                .name("Melange: Burn for +1 Bleed")
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Melange")
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                                .flatMap(id -> game.views().filter(v -> id.equals(v.id())).findFirst())
                                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                                .assignable(isVampire())
                                .usable(allOf(isReady(), isBleedAction()))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && Optional.of(subject.id()).equals(provider.optionalId(Attributes.SUBJECT))
                                        && game.view().currentAction()
                                                .flatMap(ActionView::targetPlayerId)
                                                .flatMap(tp -> provider.attachedTo()
                                                        .flatMap(att -> att.optionalId(Attributes.CONTROLLER))
                                                        .map(tp::equals))
                                                .orElse(false))));

        add(cards, CombatCardFactories.meldWithTheLand("101196"));

        add(cards, CardBuilder.create("101197")
                                        .name("Member of the Entourage")
                                        .type("Ally")
                                        .life(2)
                                        .strength(0)
                                        .bleed(0)
                                        .clan("Daughter of Cacophony")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Daughter of Cacophony"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101198")
                                        .name("Memories of Mortality")
                                        .type("Master")
                                        .poolCost(1)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, ModifierReactionWave18Factories.memoryRift("101199"));

        add(cards, ActionWave16Factories.memorysFadingGlimpse("101200"));

        add(cards, ModifierReactionWave18Factories.mentalMaze("101201"));

        add(cards, CombatCardFactories.mercurysArrow("101202"));

        add(cards, CombatWave15Factories.mercyForSeth("101203"));

        add(cards, CombatCardFactories.mercyForTheWeak("101204"));

        add(cards, EquipmentActionWave14Factories.mesmerize("101205"));

        add(cards, ActionWave16Factories.mesuBedshet("101206"));

        add(cards, MasterWave12Factories.metroUnderground("101207"));

        add(cards, CardBuilder.create("102239")
                                        .name("Michael Harris, the Incinerator")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, PoliticalWave22Factories.mightOfTheCamarilla("101208"));

        add(cards, CombatWave9Factories.mightyGrapple("101209"));

        add(cards, CardBuilder.create("101210")
                                        .name("Millicent Smith, Puritan Vampire Hunter")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101211")
                                        .name("Mind Numb")
                                        .type("Action")
                                        .disciplines("pre")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetMinion()
                                                                                        .filter(target -> isReady().test(game,
                                                                                                        target)
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        target)
                                                                                                        && !target.optionalBoolean(
                                                                                                                        Attributes.LOCKED,
                                                                                                                        false))
                                                                                        .ifPresent(target -> {
                                                                                                target.set(Attributes.LOCKED,
                                                                                                                true);
                                                                                                target.set(Attributes.STUN_COUNTERS,
                                                                                                                target.optionalInteger(
                                                                                                                                Attributes.STUN_COUNTERS,
                                                                                                                                0)
                                                                                                                                + 1);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> isReady().test(av.game(),
                                                                                                        v)
                                                                                                        && isVampire().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && !v.optionalBoolean(
                                                                                                                        Attributes.LOCKED,
                                                                                                                        false))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(vampireWith("pre"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                existsViewMatching(allOf(isReady(), isVampire(),
                                                                                        isUnlocked())))))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.targetMinion()
                                                                                        .filter(target -> isReady().test(game,
                                                                                                        target)
                                                                                                        && isVampire().test(
                                                                                                                        game,
                                                                                                                        target)
                                                                                                        && !target.optionalBoolean(
                                                                                                                        Attributes.LOCKED,
                                                                                                                        false))
                                                                                        .ifPresent(target -> {
                                                                                                target.set(Attributes.LOCKED,
                                                                                                                true);
                                                                                                target.set(Attributes.STUN_COUNTERS,
                                                                                                                target.optionalInteger(
                                                                                                                                Attributes.STUN_COUNTERS,
                                                                                                                                0)
                                                                                                                                + 1);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .regions(Region.READY)
                                                                        .candidates(av -> av.game().views()
                                                                                        .filter(v -> isReady().test(av.game(),
                                                                                                        v)
                                                                                                        && isVampire().test(av
                                                                                                                        .game(),
                                                                                                                        v)
                                                                                                        && !v.optionalBoolean(
                                                                                                                        Attributes.LOCKED,
                                                                                                                        false))
                                                                                        .map(View::id)
                                                                                        .toList())
                                                                        .build())
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(allOf(
                                                                readyWithBlood(1),
                                                                existsViewMatching(allOf(isReady(), isVampire(),
                                                                                        isUnlocked()))))));

        add(cards, ActionWave20Factories.mindOfAChild("101212"));

        add(cards, CardBuilder.create("101213")
                                        .name("Mind of a Killer")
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

        add(cards, ModifierReactionWave18Factories.mindOfTheWilds("101214"));

        add(cards, CardBuilder.create("101216")
                        .name("Mind Tricks")
                        .type("Action Modifier")
                        .disciplines("dem")
                        .bloodCost(1)
                        .combatEffect(CombatEffectDefinition.builder("101216:maneuver")
                                .duration(CombatEffectDuration.UNTIL_USED)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Mind Tricks"))
                                .assignable(vampireWith("dem"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Mind Tricks")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.ACTING_MINION, "101216:maneuver")))
                                .assignable(vampireWithSuperior("dem"))
                                .usable(allOf(isReady(), canPayBlood(1), canGainStealth()))));

        add(cards, CardBuilder.create("101217")
                                        .name("Minion Tap")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        (game, subject) -> subject instanceof PlayerView player
                                                                                        && player.pool() >= StandardGameActions
                                                                                                        .countControlledCardsInPlay(
                                                                                                                        game,
                                                                                                                        player.id(),
                                                                                                                        StandardGameActions.CARD_VILLEIN),
                                                                        controlsMinionMatching(allOf(
                                                                                        isVampire(),
                                                                                        anyOf(isReady(), isInTorpor()),
                                                                                        canPayBlood(1)))))
                                                        .argument(StandardGameActions.controlledVampireTargetArgument(
                                                                        allOf(anyOf(isReady(), isInTorpor()), canPayBlood(1)),
                                                                        Region.READY, Region.TORPOR))
                                                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                                                        .min(1)
                                                                        .max(actionView -> actionView
                                                                                        .optionalId(Attributes.TARGET_MINION)
                                                                                        .flatMap(id -> actionView.game().views()
                                                                                                        .filter(v -> id.equals(
                                                                                                                        v.id()))
                                                                                                        .findFirst())
                                                                                        .map(target -> target.optionalInteger(
                                                                                                        Attributes.BLOOD, 0))
                                                                                        .orElse(0))
                                                                        .unit("blood")
                                                                        .build())
                                                        .evaluate((game, actionView) -> {
                                                                PlayerView player = actionView.controller()
                                                                                .as(PlayerView.class);
                                                                int villeinSurcharge = StandardGameActions
                                                                                .countControlledCardsInPlay(
                                                                                                game, player.id(),
                                                                                                StandardGameActions.CARD_VILLEIN);
                                                                if (villeinSurcharge > 0) {
                                                                        StandardGameActions.payPool(game, player,
                                                                                        villeinSurcharge);
                                                                }
                                                                View target = game.getView(actionView
                                                                                .mandatoryId(Attributes.TARGET_MINION));
                                                                int requested = actionView.optionalInteger(Attributes.AMOUNT,
                                                                                0);
                                                                int moved = Math.min(Math.max(0, requested),
                                                                                target.optionalInteger(Attributes.BLOOD, 0));
                                                                if (moved > 0) {
                                                                        StandardGameActions.payBlood(target, moved);
                                                                        player.set(Attributes.POOL, player.pool() + moved);
                                                                }
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, ModifierReactionWave18Factories.ministry("101218"));

        add(cards, CardBuilder.create("101219")
                                        .name("Minor Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101220")
                                        .name("Minor Curse")
                                        .type("Action")
                                        .disciplines("mal")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("mal"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("mal"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionWave11Factories.minorIrritation("101221"));

        add(cards, ModifierReactionWave11Factories.mirrorImage("101222"));
    }

    /**
     * Registers part 3 of LibraryCardsMtoO (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101223")
                        .name("Mirror Walk")
                        .type("Action Modifier")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Mirror Walk"))
                                .delayedReplacementUntil(Phase.DISCARD)
                                .assignable(vampireWith("tha"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Mirror Walk")
                                        .onAttach((game, action, effect) -> action.set(Attributes.SKIP_COMBAT_ON_BLOCK, true)))
                                .delayedReplacementUntil(Phase.DISCARD)
                                .assignable(vampireWithSuperior("tha"))
                                .usable(isReady())));

        add(cards, ModifierReactionWave18Factories.mirrorsVisage("101224"));

        add(cards, CardBuilder.create("101225")
                                        .name("Misdirection")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        existsViewMatching(allOf(isMinion(),
                                                                                        isReadyAndUnlocked()))))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        isReadyAndUnlocked(), Region.READY))
                                                        .evaluate((game, actionView) -> {
                                                                game.getView(actionView.mandatoryId(Attributes.TARGET_MINION))
                                                                                .set(Attributes.LOCKED, true);
                                                                StandardGameActions.discardPlayedMasterCard(game, actionView);
                                                        })));

        add(cards, CardBuilder.create("101226")
                        .name("The Missing Voice")
                        .type("Action Modifier")
                        .disciplines("mel cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireWith("cel"), hasMinCapacity(5)))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("mel"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("mel"))
                                .usable(isReady())));

        add(cards, ModifierReactionWave18Factories.mistakenIdentity("101227"));

        add(cards, MasterWave21Factories.mistrust("101228"));

        add(cards, CardBuilder.create("102240")
                                        .name("The Mithraeum, London")
                                        .type("Master")
                                        .location()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, CardBuilder.create("102241")
                                        .name("Mithraic Cultist")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101229")
                                        .name("Mob Connections")
                                        .type("Master")
                                        .unique()
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101229:press")
                                                        .name("Mob Connections: Lock for 1 Press to Continue")
                                                        .combat(net.vekn.vtes.effects.CombatEffectDefinition
                                                                        .builder("101229:press_eff")
                                                                        .duration(net.vekn.vtes.enums.CombatEffectDuration.ROUND)
                                                                        .initialUses(1)
                                                                        .usableSteps(CombatStep.PRESS)
                                                                        .pressGrant(net.vekn.vtes.effects.PressGrant
                                                                                        .builder("press")
                                                                                        .direction(net.vekn.vtes.enums.PressDirection.CONTINUE)
                                                                                        .usage(net.vekn.vtes.enums.CombatGrantUsage.SINGLE_USE)
                                                                                        .build())
                                                                        .build())
                                                        .assignable(isMinion())
                                                        .usable((game, subject) -> game != null && subject != null
                                                                        && game.view().currentCombat()
                                                                                        .filter(c -> c.step() == CombatStep.PRESS)
                                                                                        .filter(c -> c.isCombatant(
                                                                                                        subject.id()))
                                                                                        .isPresent())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(mc -> mc.set(Attributes.LOCKED, true))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101229:burn")
                                                        .name("Burn Mob Connections")
                                                        .action(ActionDefinition.builder("101229:burn")
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card))))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(providerInPlay())));

        add(cards, ModifierReactionWave25Factories.mobRule("101230"));

        add(cards, CardBuilder.create("102242")
                                        .name("Mobile HQ, Operation Antigen")
                                        .type("Master")
                                        .location()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("101231")
                                        .name("Moise Kasavubu")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(isImbued())
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101232")
                        .name("Mokol\u00e9 Blood")
                        .type("Equipment")
                        .clan("Ministry")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Ministry"))
                                .usable(readyWithPool(1))));

        add(cards, ReactionWave24Factories.theMole("101233"));

        add(cards, ModifierReactionFactories.molesTunneling("101234"));

        add(cards, CardBuilder.create("101235")
                        .name("Molotov Cocktail")
                        .type("Combat")
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.builder("101235:weapon_strike", StrikeKind.WEAPON_STRIKE)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .fixedDamage(2)
                                                .damageType(DamageType.AGGRAVATED)
                                                .resolver((game, combat, striker, weaponView, declared, opposing) -> {
                                                    if (opposing.kind() != StrikeKind.DODGE) {
                                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                                .packetId(combat.nextDamageSequence())
                                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                                .sourceKind(DamageSourceKind.MINION)
                                                                .sourceEntityId(striker.id())
                                                                .sourceCardId("101235")
                                                                .damageType(DamageType.AGGRAVATED)
                                                                .initialAmount(2)
                                                                .build());
                                                    }
                                                    if (weaponView != null && weaponView.isInPlay()) {
                                                        StandardGameActions.burnPermanentToAshHeap(game, weaponView);
                                                    }
                                                })
                                                .build())
                                .weaponType(WeaponDefinition.WeaponType.RANGED))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101235:equip")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101235:equip", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (source == null) {
                                                        return;
                                                    }
                                                    source.optionalId(Attributes.SOURCE_CARD)
                                                            .filter(game::hasView)
                                                            .map(game::getView)
                                                            .ifPresent(card -> {
                                                                card.moveTo(Region.IN_PLAY);
                                                                card.set(Attributes.MOLOTOV_EQUIPPED_ROUND, combat.round());
                                                                striker.attachView(card);
                                                                striker.reconcile();
                                                                card.optionalId(Attributes.OWNER)
                                                                        .map(game.view()::player)
                                                                        .ifPresent(PlayerView::reconcile);
                                                            });
                                                })
                                                .build()))
                                .assignable(isMinion())
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101236")
                        .name("Momentary Delay")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(isVampire(), hasMinCapacity(7)))
                                .usable(isReady())));

        add(cards, MasterWave12Factories.momentumsEdge("101237"));

        add(cards, MasterWave12Factories.monasteryOfShadows("101238"));

        add(cards, CardBuilder.create("101239")
                        .name("Monkey Wrench")
                        .type("Action Modifier")
                        .sect(Sect.ANARCH)
                        .bloodCost("X")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed())
                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                        .min(1)
                                        .max(av -> Math.min(3, av.subject()
                                                .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                                .orElse(0)))
                                        .unit("blood")
                                        .build())
                                .assignable(vampireOfSect(Sect.ANARCH))
                                .usable(allOf(isReady(), canPayBlood(1), isBleedAction()))
                                .variableBloodCost((game, av) -> av.optionalInteger(Attributes.AMOUNT, 1))
                                .evaluate(av -> {
                                    int x = av.optionalInteger(Attributes.AMOUNT, 1);
                                    av.game().view().currentAction().ifPresent(a -> a.set(
                                            Attributes.BLEED_AMOUNT,
                                            a.optionalInteger(Attributes.BLEED_AMOUNT, 0) + x));
                                })));

        add(cards, CardBuilder.create("101240")
                        .name("Monocle of Clarity")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101241")
                                        .name("Monomancy")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101242")
                                        .name("Monster")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(true, false)));

        add(cards, CardBuilder.create("102253")
                        .name("Monstrous Form")
                        .type("Action / Combat")
                        .disciplines("dom pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102253:inf_strength")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .initialUses(-1)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Monstrous Form")
                                        .build())
                                .assignable(vampireWithAll("dom", "pro"))
                                .usable((game, subject) -> subject != null && !subject.isUsedInCombatRound("102253"))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(v -> v.markUsedInCombatRound("102253"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> action.sourceCard().ifPresent(card ->
                                                action.actingMinion().ifPresent(actor -> {
                                                    card.moveTo(Region.IN_PLAY);
                                                    actor.attachView(card);
                                                    game.reconcile();
                                                }))))
                                .assignable(vampireWithAllSuperior("dom", "pro"))
                                .usable(isReadyAndUnlocked())
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("102253:strength")
                                .name("Monstrous Form: Lock for +1 Strength")
                                .combat(CombatEffectDefinition.builder("102253:strength_eff")
                                        .duration(CombatEffectDuration.ROUND)
                                        .initialUses(-1)
                                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                                CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Monstrous Form")
                                        .build())
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                        && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                                .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))))
                        .providedGameAction(GameActionDefinitionBuilder.create("102253:maneuver")
                                .name("Monstrous Form: Lock for 1 Maneuver")
                                .combat(CombatEffectDefinition.builder("102253:maneuver_eff")
                                        .duration(CombatEffectDuration.ROUND)
                                        .initialUses(1)
                                        .usableSteps(CombatStep.DETERMINE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .build())
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                        && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                                .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))))
                        .providedGameAction(GameActionDefinitionBuilder.create("102253:press")
                                .name("Monstrous Form: Lock for 1 Press")
                                .combat(CombatEffectDefinition.builder("102253:press_eff")
                                        .duration(CombatEffectDuration.ROUND)
                                        .initialUses(1)
                                        .usableSteps(CombatStep.PRESS)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .build())
                                .assignable(isVampire())
                                .usable((game, provider, subject) -> provider != null
                                        && subject != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                        && provider.optionalId(Attributes.ATTACHED_TO).map(subject.id()::equals).orElse(false))
                                .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("102332")
                        .name("Morbidity")
                        .type("Combat")
                        .path("Death and the Soul")
                        .disciplines("obl tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.morbidityEffect(false))
                                .assignable(allOf(vampireWithAny("obl", "tha"), hasPath("Death and the Soul")))
                                .usable(allOf(opposingCombatantIsVampire(), LibraryCombatHelpers.notPlayedMorbidityThisRound())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.morbidityEffect(true)
                                        .costModifier(ctx -> {
                                            if (ctx == null || ctx.game() == null || ctx.card() == null
                                                    || ctx.payingMinion() == null) {
                                                return CostDelta.ZERO;
                                            }
                                            if (!"Combat".equals(ctx.card().get(Card.TYPE))) {
                                                return CostDelta.ZERO;
                                            }
                                            var combat = ctx.game().view().currentCombat().orElse(null);
                                            if (combat == null || !combat.isCombatant(ctx.payingMinion().id())) {
                                                return CostDelta.ZERO;
                                            }
                                            var oppId = combat.opposingMinionId(ctx.payingMinion().id());
                                            boolean activeMorbidity = combat.attachedEffects().stream()
                                                    .anyMatch(eff -> "102332:sup".equals(eff.definitionId())
                                                            && Optional.of(oppId).equals(eff.subjectId()));
                                            return activeMorbidity ? CostDelta.blood(1) : CostDelta.ZERO;
                                        }))
                                .assignable(allOf(vampireWithAnySuperior("obl", "tha"), hasPath("Death and the Soul")))
                                .usable(allOf(opposingCombatantIsVampire(), LibraryCombatHelpers.notPlayedMorbidityThisRound()))));

        add(cards, CardBuilder.create("101243")
                                        .name("Morgue Hunting Ground")
                                        .type("Master")
                                        .clan("Giovanni")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Giovanni", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CombatWave19Factories.morpheanBlow("101244"));

        add(cards, CardBuilder.create("101245")
                        .name("Mouthpiece")
                        .type("Action Modifier")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("dom"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("dom"))
                                .usable(isReady())));

        add(cards, CombatUtilityFactories.movementOfTheMind("101246"));

        add(cards, CardBuilder.create("101247")
                                        .name("Movement of the Slow Body")
                                        .type("Action")
                                        .disciplines("pro")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pro"))
                                                        .usable(allOf(isInTorpor(), isLocked())))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pro"))
                                                        .usable(allOf(isInTorpor(), isLocked()))));

        add(cards, CardBuilder.create("101248")
                                        .name("Mozambique Allure")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(),
                                                                        anyOf(hasSect(Sect.LAIBON), isNonTitled())))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101249")
                                        .name("Mr. Winthrop")
                                        .type("Retainer")
                                        .unique()
                                        .attributeEffect(Attributes.INTERCEPT, 1)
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

        add(cards, AllyRetainerFactories.muddledVampireHunter("101250"));

        add(cards, CardBuilder.create("102386")
                                        .name("Mulher de Branco")
                                        .type("Ally")
                                        .subtype("Wraith")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .unique()
                                        .clan("Hecata")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Hecata"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave15Factories.mummify("101251"));

        add(cards, EquipmentActionWave14Factories.mummysTongue("101252"));

        add(cards, CardBuilder.create("101253")
                                        .name("Mundane")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101254")
                                        .name("Murder of Crows")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .disciplines("ani")
                                        .bloodCost(1)
                                        .combatEffect(CombatEffectDefinition.builder("101254:strike")
                                                        .duration(CombatEffectDuration.COMBAT)
                                                        .onStrikeResolve((game, combat, effect) -> {
                                                                View source = effect.sourceCardId()
                                                                                .flatMap(id -> game.views()
                                                                                                .filter(v -> id.equals(v.id()))
                                                                                                .findFirst())
                                                                                .orElse(null);
                                                                if (source == null || !source.isInPlay()
                                                                                || source.isContested()) {
                                                                        return;
                                                                }
                                                                effect.subjectId().ifPresent(ownerMinionId -> {
                                                                        if (!combat.isCombatant(ownerMinionId)) {
                                                                                return;
                                                                        }
                                                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                                                        .packetId(combat.nextDamageSequence())
                                                                                        .targetMinionId(combat.opposingMinionId(
                                                                                                        ownerMinionId))
                                                                                        .sourceKind(DamageSourceKind.RETAINER)
                                                                                        .sourceEntityId(source.id())
                                                                                        .sourceCardId("101254")
                                                                                        .damageType(DamageType.NORMAL)
                                                                                        .initialAmount(1)
                                                                                        .build());
                                                                });
                                                        }))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 1, 0, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101255")
                                        .name("Muricia's Call")
                                        .type("Action")
                                        .disciplines("ani spi")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ani"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("ani", "spi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("ani", "spi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101256")
                        .name("Murmur of the False Will")
                        .type("Action Modifier / Reaction")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Murmur of the False Will"))
                                .assignable(vampireWith("dom"))
                                .usable(allOf(isReady(), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedOnAttach(true)))
                                .assignable(vampireWithSuperior("dom"))
                                .usable(allOf(
                                        isReadyToReact(),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        actingMinionIsYoungerVampire(),
                                        hasBleedRedirectTarget()))
                                .argument(StandardGameActions.bleedRedirectTargetArgument())));

        add(cards, CardBuilder.create("101257")
                                        .name("Muse of Flame")
                                        .type("Action")
                                        .disciplines("ven")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(imbuedWith("ven"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101258")
                                        .name("Mustajib")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), isBlackHand()))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101259")
                        .name("My Enemy's Enemy")
                        .type("Reaction")
                        .disciplines("aus")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from My Enemy's Enemy"))
                                .assignable(vampireWith("aus"))
                                .usable(allOf(isReadyToReact(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach(StandardGameActions.redirectBleedToPredatorsPredatorOnAttach()))
                                .assignable(vampireWithSuperior("aus"))
                                .usable(allOf(
                                        isReadyToReact(),
                                        inActionState(ActionState.BLOCKS_DECLINED),
                                        isBleedAction(),
                                        isDirectedAtController(),
                                        canRedirectToPredatorsPredator()))));

        add(cards, PoliticalWave13Factories.myKinAgainstTheWorld("101260"));

        add(cards, CardBuilder.create("101261")
                                        .name("Mylan Horseed")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(1)
                                        .unique()
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));
    }

    /**
     * Registers part 4 of LibraryCardsMtoO (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101262")
                        .name("Mythic Form")
                        .type("Combat")
                        .disciplines("pro")
                        .bloodCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "Mythic Form")
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                .build()))
                                .assignable(vampireWith("pro"))
                                .usable(allOf(canPayBlood(3), inCombatRound(1), notPlayedCombatCardInCombat("101262"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "Mythic Form")
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                .build())
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .usableWhen((game, combatObj, minion, source) -> combatObj instanceof CombatView c
                                                        && c.round() == 1)
                                                .build())
                                        .strikeDefinition(StrikeDefinition.builder("101262:strike", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    combat.markRoundUsedAction("101262:strike:" + striker.id());
                                                    if (opposing.kind() == StrikeKind.DODGE) {
                                                        return;
                                                    }
                                                    var target = combat.opposingMinionId(striker.id());
                                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                                            .packetId(combat.nextDamageSequence())
                                                            .targetMinionId(target)
                                                            .sourceKind(DamageSourceKind.MINION)
                                                            .sourceEntityId(striker.id())
                                                            .sourceCardId("101262")
                                                            .damageType(DamageType.AGGRAVATED)
                                                            .initialAmount(2)
                                                            .build());
                                                })
                                                .build())
                                        .forbidsStrike((game, combat, effect, striker, candidate) -> {
                                            if (Optional.of(striker.id()).equals(effect.subjectId())
                                                    && "101262:strike".equals(candidate.strikeDefinitionId())
                                                    && combat.hasRoundUsedAction("101262:strike:" + striker.id())) {
                                                return Optional.of("Mythic Form aggravated strike already used this round");
                                            }
                                            return Optional.empty();
                                        }))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(allOf(canPayBlood(3), inCombatRound(1), notPlayedCombatCardInCombat("101262")))));

        add(cards, CardBuilder.create("101263")
                                        .name("The Name Forgotten")
                                        .type("Action")
                                        .disciplines("tha")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tha"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tha"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, RetainerWave25Factories.narSheptha("101264"));

        add(cards, CardBuilder.create("101265")
                        .name("Narrow Minds")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, PoliticalWave22Factories.nationalGuardSupport("101266"));

        add(cards, CardBuilder.create("101267")
                                        .name("Necromancy")
                                        .type("Master")
                                        .disciplineMasterEffects("nec")
                                        .gameAction(StandardGameActions.disciplineMaster("nec")));

        add(cards, CombatWave9Factories.necrosis("101268"));

        add(cards, CombatWave19Factories.neebi("101269"));

        add(cards, CardBuilder.create("101270")
                                        .name("Neighborhood Watch Commander")
                                        .type("Ally")
                                        .life(1)
                                        .strength(1)
                                        .bleed(0)
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(2, 0, false))
                                                        .assignable(isVampire())
                                                        .usable(readyWithBlood(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101271")
                        .name("Neonate Breach")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder("101271")
                                        .term(EntityChoiceArgument.builder(Attributes.TARGET_PLAYERS)
                                                .entityTypes(EntityType.PLAYER)
                                                .selections(1, 10)
                                                .candidates(av -> av.game().view().players().stream()
                                                        .filter(p -> !p.isOusted())
                                                        .map(PlayerView::id)
                                                        .toList())
                                                .build())
                                        .resolvePassed((game, ref) -> {
                                            String raw = ref.argument(Attributes.TARGET_PLAYERS).orElse("");
                                            if (raw.isBlank()) {
                                                return;
                                            }
                                            for (String token : raw.split(",")) {
                                                String trimmed = token.trim();
                                                if (trimmed.isEmpty()) {
                                                    continue;
                                                }
                                                UUID playerId;
                                                try {
                                                    playerId = UUID.fromString(trimmed);
                                                } catch (IllegalArgumentException ignored) {
                                                    continue;
                                                }
                                                PlayerView player = game.view().players().stream()
                                                        .filter(p -> playerId.equals(p.id()) && !p.isOusted())
                                                        .findFirst()
                                                        .orElse(null);
                                                if (player == null) {
                                                    continue;
                                                }
                                                boolean hasYoungVamp = game.views().anyMatch(v -> v.optionalEnum(
                                                        Attributes.REGION, Region.class, null) == Region.READY
                                                        && !v.isContested()
                                                        && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                                        && isVampire().test(game, v)
                                                        && v.integerValue(Attributes.CAPACITY, 0).value() <= 4);
                                                StandardGameActions.payPool(game, player, hasYoungVamp ? 4 : 1);
                                            }
                                        }))
                                .assignable(isVampire())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101272")
                                        .name("Nephandus")
                                        .type("Ally")
                                        .subtype("Mage")
                                        .life(2)
                                        .strength(0)
                                        .bleed(1)
                                        .clan("Tremere antitribu")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Tremere antitribu"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101273")
                                        .name("Nephren-Ka")
                                        .type("Ally")
                                        .life(5)
                                        .strength(2)
                                        .bleed(0)
                                        .unique()
                                        .clan("Ministry")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(false, null, 0, 0)));

        add(cards, ModifierReactionFactories.nestOfEagles("101274"));

        add(cards, ReactionWave24Factories.netwar("101275"));

        add(cards, CardBuilder.create("101276")
                        .name("Neutral Guard")
                        .type("Action Modifier")
                        .disciplines("obe for")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("for"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("obe"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("obe"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101277")
                                        .name("New Carthage")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Brujah")
                                        .actionModifier(LibraryActionModifiers.newCarthageBleedBonus())
                                        .referendumModifier(LibraryActionModifiers.newCarthageVoteModifier())
                                        .poolCost(3)
                                        .gameAction(StandardGameActions.locationPlay(3, controlsReadyClan("Brujah"))));

        add(cards, MasterWave21Factories.newInTown("101278"));

        add(cards, CardBuilder.create("101279")
                        .name("The New Inquisition")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, EquipmentActionWave14Factories.newManagement("101280"));

        add(cards, ActionWave16Factories.newMoonSigil("101281"));

        add(cards, CardBuilder.create("101282")
                        .name("Ni Dieu ni Ma\u00eetre")
                        .type("Action Modifier")
                        .sect(Sect.ANARCH)
                        .disciplines("ani for vic")
                        .combatEffect(CombatEffectDefinition.builder("101282:no_maneuver")
                                .duration(CombatEffectDuration.COMBAT)
                                .maneuverToLongForbidden(true)
                                .maneuverToCloseForbidden(true)
                                .build())
                        .combatEffect(CombatEffectDefinition.builder("101282:strength")
                                .duration(CombatEffectDuration.COMBAT)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Ni Dieu ni Ma\u00eetre")
                                .build())
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .asActionIsAnnounced()
                                        .onAttach((game, action, eff) -> {
                                            if (eff.effectDisciplines().contains("for")) {
                                                action.addBlockAttemptCost("BLOOD:1");
                                            }
                                        })
                                        .combatCarryovers((game, eff) -> {
                                            java.util.List<CombatCarryoverSpec> specs = new java.util.ArrayList<>();
                                            if (eff.effectDisciplines().contains("ani")) {
                                                specs.add(CombatCarryoverSpec.onBlocked(
                                                        CombatCarryoverSpec.Target.DEFENDING_MINION, "101282:no_maneuver"));
                                            }
                                            if (eff.effectDisciplines().contains("vic")) {
                                                specs.add(CombatCarryoverSpec.onBlocked(
                                                        CombatCarryoverSpec.Target.ACTING_MINION, "101282:strength"));
                                            }
                                            return specs;
                                        }))
                                .argument(net.vekn.vtes.effects.OptionChoiceArgument.multiDiscipline("ani", "for", "vic"))
                                .assignable(allOf(vampireWithAny("ani", "for", "vic"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReady(), isActingMinion(), hasActiveAction()))));

        add(cards, ActionCardFactories.nightMoves("101283"));

        add(cards, CardBuilder.create("102254")
                        .name("Night Terrors")
                        .type("Reaction")
                        .clan("Ravnos")
                        .disciplines("obf pre")
                        .bloodCost(1)
                        .combatEffect(CombatEffectDefinition.builder("102254:sce")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(net.vekn.vtes.enums.CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(net.vekn.vtes.effects.StrikeDefinition.builder(
                                                "102254:sce_strike", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(
                                                net.vekn.vtes.enums.CombatRange.CLOSE,
                                                net.vekn.vtes.enums.CombatRange.LONG)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> {
                                            int currentStealth = action.stealth();
                                            if (currentStealth > 0) {
                                                action.set(Attributes.STEALTH,
                                                        action.optionalInteger(Attributes.STEALTH, 0) - currentStealth);
                                            }
                                        }))
                                .assignable(allOf(vampireWithAll("obf", "pre"), hasClan("Ravnos")))
                                .usable(readyToReactWithBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .onAttach((game, action, effect) -> {
                                            int currentStealth = action.stealth();
                                            if (currentStealth > 0) {
                                                action.set(Attributes.STEALTH,
                                                        action.optionalInteger(Attributes.STEALTH, 0) - currentStealth);
                                            }
                                        })
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102254:sce")))
                                .assignable(allOf(vampireWithAllSuperior("obf", "pre"), hasClan("Ravnos")))
                                .usable(readyToReactWithBlood(1))));

        add(cards, CardBuilder.create("101284")
                                        .name("Nightmare Curse")
                                        .type("Action")
                                        .disciplines("aus chi")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAll("aus", "chi"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithAllSuperior("aus", "chi"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("101285")
                        .name("Nightmares upon Nightmares")
                        .type("Event")
                        .gehenna()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, ModifierReactionWave18Factories.nightshades("101286"));

        add(cards, CardBuilder.create("101287")
                        .name("Nightstick")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101288")
                        .name("Nimble Feet")
                        .type("Combat")
                        .disciplines("cel")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101288:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .initialUses(1)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("cel")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                                .assignable(vampireWithSuperior("cel"))
                                .usable(canGainLimitedAdditionalStrike())));

        add(cards, CardBuilder.create("101289")
                        .name("Nkishi")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfSect(Sect.LAIBON))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101290")
                        .name("No Confidence")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(isMinion())
                                .usable(isReady())));

        add(cards, CardBuilder.create("101291")
                                        .name("No Secrets From the Magaji")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.MAGAJI))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101292")
                        .name("No Trace")
                        .type("Combat")
                        .disciplines("obf")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101292:inf")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.builder("101292:inf", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("obf"))
                                .usable(allOf(canPayBlood(1), atCombatRange(CombatRange.LONG))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101292:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                        .strikeDefinition(StrikeDefinition.builder("101292:sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWithSuperior("obf"))
                                .usable(canPayBlood(1))));

        add(cards, CardBuilder.create("101293")
                                        .name("Nocturn")
                                        .type("Ally")
                                        .life(1)
                                        .strength(1)
                                        .bleed(1)
                                        .disciplines("obt")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, true,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(vampireWith("obt"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(1, 0, true,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(vampireWithSuperior("obt"))
                                                        .usable(readyWithBlood(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, MasterWave12Factories.nocturnTheater("101294"));

        add(cards, CardBuilder.create("101295")
                                        .name("Nod")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101296")
                                        .name("Nose of the Hound")
                                        .type("Action")
                                        .disciplines("spi aus")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("aus"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("spi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("spi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101297")
                                        .name("Nosferatu Bestial")
                                        .type("Action")
                                        .clan("Nosferatu")
                                        .capacity(2)
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Nosferatu"))
                                                        .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101298")
                                        .name("Nosferatu Hosting")
                                        .type("Master")
                                        .clan("Nosferatu")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))));

        add(cards, PoliticalCardFactories.clanJusticar("101299", "Nosferatu"));

        add(cards, MasterWave12Factories.nosferatuKingdom("101300"));

        add(cards, ActionCardFactories.nosferatuPerformanceArt("101301"));

        add(cards, CombatWave15Factories.nosferatuPutrescence("101302"));

        add(cards, CardBuilder.create("101303")
                                        .name("Not to Be")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()
                                                        .usable(canPayPool(1))));

        add(cards, ModifierReactionWave11Factories.notoriousBrutality("101304"));

        add(cards, CardBuilder.create("101305")
                        .name("NRA PAC")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));
    }

    /**
     * Registers part 5 of LibraryCardsMtoO (41 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101306")
                        .name("NSA Trio")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, ReactionWave25Factories.theOath("101307"));

        add(cards, MasterWave21Factories.oathOfLoyalty("101308"));

        add(cards, CardBuilder.create("101309")
                        .name("Obedience")
                        .type("Reaction")
                        .disciplines("dom")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction().onlyWhenBlocked())
                                .assignable(vampireWith("dom"))
                                .usable(isReadyToReact()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction().onlyWhenBlocked())
                                .assignable(vampireWithSuperior("dom"))
                                .usable(isReadyToReact())));

        add(cards, CardBuilder.create("102255")
                        .name("Obedient Flesh")
                        .type("Action Modifier / Combat")
                        .disciplines("dom pro")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Obedient Flesh")
                                        .conditionalDelta(Attributes.INTERCEPT, -1, "Allies get -1 intercept from Obedient Flesh",
                                                (game, action, eff) -> action.blockingMinion()
                                                        .map(b -> isAlly().test(game, b))
                                                        .orElse(false)))
                                .assignable(vampireWithAll("dom", "pro"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102255:combat")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Obedient Flesh")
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
                                .assignable(vampireWithAllSuperior("dom", "pro"))
                                .usable(allOf(canPayBlood(1), notPlayedCombatCardInCombat("102255")))));

        add(cards, CardBuilder.create("101310")
                                        .name("Obfuscate")
                                        .type("Master")
                                        .disciplineMasterEffects("obf")
                                        .gameAction(StandardGameActions.disciplineMaster("obf")));

        add(cards, CardBuilder.create("102277")
                                        .name("Oblivion")
                                        .type("Master")
                                        .disciplineMasterEffects("obl")
                                        .gameAction(StandardGameActions.disciplineMaster("obl")));

        add(cards, CardBuilder.create("101311")
                                        .name("Obsession")
                                        .type("Master")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(2))));

        add(cards, CardBuilder.create("101312")
                                        .name("Obtenebration")
                                        .type("Master")
                                        .disciplineMasterEffects("obt")
                                        .gameAction(StandardGameActions.disciplineMaster("obt")));

        add(cards, ModifierReactionWave11Factories.occlusion("101313"));

        add(cards, CombatWave19Factories.octopod("101314"));

        add(cards, ActionWave16Factories.ofNobleBlood("101315"));

        add(cards, EquipmentActionWave14Factories.offKilter("101316"));

        add(cards, CardBuilder.create("101317")
                                        .name("Ohoyo Hopoksia (Bastet)")
                                        .type("Ally")
                                        .life(3)
                                        .strength(3)
                                        .bleed(0)
                                        .unique()
                                        .clan("Ahrimane")
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(vampireOfClan("Ahrimane"))
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .trigger(StandardGameActions.allyUnlockPhaseHealTrigger(1)));

        add(cards, CardBuilder.create("101318")
                        .name("Old Friends")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Old Friends"))
                                .delayedReplacementUntil(Phase.UNLOCK)
                                .assignable(vampireWith("obf"))
                                .usable(allOf(isReady(), canPayBlood(1), isBleedAction())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.VOTES, 2, "+2 votes from Old Friends"))
                                .delayedReplacementUntil(Phase.UNLOCK)
                                .assignable(vampireWithSuperior("obf"))
                                .usable(allOf(
                                        isReady(),
                                        canPayBlood(1),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))));

        add(cards, CombatWave15Factories.olidLoa("101319"));

        add(cards, AllyRetainerFactories.omaelKuman("101320"));

        add(cards, CardBuilder.create("102278")
                        .name("Ominous Chorus")
                        .type("Action Modifier / Reaction")
                        .clan("Lasombra")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.VOTES, 3, "+3 votes from Ominous Chorus"))
                                .assignable(vampireOfClan("Lasombra"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.VOTES, 3, "+3 votes from Ominous Chorus"))
                                .assignable(vampireOfClan("Lasombra"))
                                .usable(allOf(
                                        isReadyToReact(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING)))));

        add(cards, CardBuilder.create("101321")
                        .name("On the Qui Vive")
                        .type("Reaction")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .wakesSubject())
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReady(),
                                        isLocked(),
                                        not(isAwakeForCurrentAction()),
                                        not(inReferendumState(ReferendumState.POST_REFERENDUM))))));

        add(cards, CardBuilder.create("102256")
                        .name("One With the Land")
                        .type("Reaction")
                        .clan("Tzimisce")
                        .disciplines("pro")
                        .combatEffect(CombatEffectDefinition.builder("102256:combat")
                                .duration(CombatEffectDuration.ROUND)
                                .forbidsStrike((game, combat, effectView, striker, candidate) ->
                                        (combat.round() == 1 && candidate.kind() != StrikeKind.NONE)
                                                ? Optional.of("Cannot strike during first round (One With the Land)")
                                                : Optional.empty()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 2, "+2 intercept from One With the Land"))
                                .assignable(allOf(vampireWith("pro"), hasClan("Tzimisce")))
                                .usable(allOf(isReadyToReact(), canGainIntercept(), isDirectedAtController())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.subject()
                                                .ifPresent(s -> s.set(Attributes.LOCKED, false)))
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.ACTING_MINION, "102256:combat"))
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.DEFENDING_MINION, "102256:combat")))
                                .assignable(allOf(vampireWithSuperior("pro"), hasClan("Tzimisce")))
                                .usable(allOf(isDirectedAtController(), StandardGameActions::canMinionAttemptUnlockBlock))));

        add(cards, ReactionWave24Factories.openDossier("101322"));

        add(cards, CombatUtilityFactories.openGrate("101323"));

        add(cards, CardBuilder.create("101324")
                                        .name("Open War")
                                        .type("Action")
                                        .title(Title.BARON)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> {
                                                                                game.view().set(Attributes.OPEN_WAR_PLAYED,
                                                                                                true);
                                                                                action.sourceCard().ifPresent(card -> {
                                                                                        card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                        game.reconcile();
                                                                                });
                                                                        }))
                                                        .assignable(vampireWithTitle(Title.BARON))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> game != null
                                                                                        && !game.view().optionalBoolean(
                                                                                                        Attributes.OPEN_WAR_PLAYED,
                                                                                                        false))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101324:enter_combat")
                                                        .name("Open War: Enter Combat")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> subject != null
                                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && isMinion().test(game, v)
                                                                                                        && isReady().test(game, v)
                                                                                                        && !subject.controllerId()
                                                                                                                        .equals(v.controllerId()))))
                                                        .usable(providerInPlay())
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady())))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101324:burn_location")
                                                        .name("Open War: Burn Location")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .variablePoolCost((game, action) -> 2)
                                                                        .resolveAction((game, action) -> action.targetCard()
                                                                                        .filter(net.vekn.vtes.views.View::isInPlay)
                                                                                        .ifPresent(loc -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        loc))))
                                                        .assignable(vampireOfSect(Sect.ANARCH))
                                                        .usable(allOf(
                                                                        readyWithPool(2),
                                                                        (game, subject) -> game != null
                                                                                        && game.views().anyMatch(v -> v.isInPlay()
                                                                                                        && !v.isContested()
                                                                                                        && Boolean.parseBoolean(
                                                                                                                        v.get(Card.LOCATION)))))
                                                        .usable(providerInPlay())
                                                        .argument(StandardGameActions.anyInPlayLocationTargetArgument(
                                                                        Attributes.TARGET_CARD)))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101324:add_counter")
                                                        .name("Open War: Move 1 Pool Counter")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        hasMasterAction(),
                                                                        canPayPool(1),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable(providerInPlay())
                                                        .evaluate((game, av) -> av.provider().ifPresent(openWar -> {
                                                                if (!(av.controller() instanceof PlayerView player)) {
                                                                        return;
                                                                }
                                                                player.set(Attributes.MASTER_ACTIONS,
                                                                                Math.max(0, player.optionalInteger(
                                                                                                Attributes.MASTER_ACTIONS, 0)
                                                                                                - 1));
                                                                StandardGameActions.payPool(game, player, 1);
                                                                int counters = openWar.optionalInteger(Attributes.COUNTERS, 0)
                                                                                + 1;
                                                                openWar.set(Attributes.COUNTERS, counters);
                                                                if (counters >= 4) {
                                                                        StandardGameActions.burnPermanentToAshHeap(game,
                                                                                        openWar);
                                                                        if (!player.isOusted()) {
                                                                                player.set(Attributes.POOL, player.pool() + 4);
                                                                        }
                                                                }
                                                                game.reconcile();
                                                        }))));

        add(cards, ReactionWave24Factories.ophidianGaze("101325"));

        add(cards, CardBuilder.create("101326")
                                        .name("Opium Den")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Ministry")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1, controlsMinionMatching(allOf(isReady(), hasClan("Ministry")))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101326:use")
                                                        .name("Opium Den: +1 Stealth")
                                                        .modifier(ActionEffectDefinition.modifier()
                                                                        .delta(Attributes.STEALTH, 1,
                                                                                        "+1 stealth from Opium Den"))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(allOf(isActingMinion(), canGainStealth()))
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && subject != null
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate(av -> av.provider().ifPresent(
                                                                        provider -> provider.set(Attributes.LOCKED, true)))));

        add(cards, CardBuilder.create("101327")
                                        .name("Oppugnant Night")
                                        .type("Action")
                                        .clan("Blood Brother")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Blood Brother"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101328")
                        .name("Orb of Ulain")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, AllyRetainerFactories.orderOfHermesCabal("101329"));

        add(cards, CardBuilder.create("102230")
                        .name("Organized Resistance")
                        .type("Reaction")
                        .title(Title.BARON)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Organized Resistance"))
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(allOf(
                                        isReady(),
                                        canGrantIntercept(),
                                        blockingMinionControlledByController(),
                                        (game, subject) -> game.view().currentAction()
                                                .flatMap(ActionView::blockingMinion)
                                                .map(blocker -> hasSect(Sect.ANARCH).test(game, blocker))
                                                .orElse(false)))
                                .argument(StandardGameActions.blockingMinionTargetArgument(true, hasSect(Sect.ANARCH))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Organized Resistance")
                                        .evenIfNotNeeded()
                                        .requiresBlock()
                                        .onAttach((game, action, effect) -> effect.optionalId(Attributes.TARGET_MINION)
                                                .map(game::getView)
                                                .ifPresent(target -> target.set(Attributes.LOCKED, false))))
                                .assignable(vampireWithTitle(Title.BARON))
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> subject.optionalId(Attributes.CONTROLLER)
                                                .map(ctrlId -> controlsMinionMatching(allOf(
                                                        hasSect(Sect.ANARCH),
                                                        StandardGameActions::canMinionAttemptUnlockBlock))
                                                        .test(game, game.getView(ctrlId)))
                                                .orElse(false)))
                                .argument(StandardGameActions.unlockAndBlockTargetArgument(hasSect(Sect.ANARCH)))));

        add(cards, CombatWave19Factories.orgyOfBlood("101330"));

        add(cards, CardBuilder.create("101331")
                                        .name("Orun")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, ModifierReactionWave25Factories.kholo("101332", "Osebo Kholo", "Osebo"));

        add(cards, CardBuilder.create("101333")
                                        .name("Ossian")
                                        .type("Ally")
                                        .life(4)
                                        .strength(2)
                                        .bleed(0)
                                        .unique()
                                        .poolCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 3, false))
                                                        .assignable(isMinion())
                                                        .usable(readyWithPool(3))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(StandardGameActions.allyEnterCombatAction(true, null, 0, 1)));

        add(cards, CardBuilder.create("101334")
                        .name("Oubliette")
                        .type("Combat")
                        .disciplines("obt")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101334:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101334:inf", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(vampireWith("obt"))
                                .usable(canPayBlood(1)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("101334:sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("101334:sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() != StrikeKind.DODGE) {
                                                        combat.set(Attributes.OUBLIETTE_PENDING_TARGET,
                                                                combat.opposingMinionId(striker.id()));
                                                    }
                                                })
                                                .build()))
                                .assignable(vampireWithSuperior("obt"))
                                .usable(canPayBlood(1))));

        add(cards, MasterWave12Factories.outOfControl("101335"));

        add(cards, MasterCardFactories.outOfTheFryingPan("101336"));

        add(cards, AllyRetainerFactories.outcastMage("101337"));

        add(cards, CombatWave15Factories.outsideTheHourglass("101338"));

        add(cards, PoliticalWave22Factories.overseer("101339"));

        add(cards, CardBuilder.create("101340")
                                        .name("Owl Companion")
                                        .type("Retainer")
                                        .subtype("Animal")
                                        .disciplines("ani")
                                        .poolCost(1)
                                        .attributeEffect(new AttributeEffect() {
                                                @Override
                                                public String attribute() {
                                                        return Attributes.OPEN_OPPONENT_HAND_IN_COMBAT;
                                                }

                                                @Override
                                                public net.vekn.vtes.views.Value<String> alter(
                                                                net.vekn.vtes.views.Value<String> current) {
                                                        return current.alter("true", "Owl Companion");
                                                }
                                        })
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 1, 1,
                                                                                                        Attributes.EFFECT_LEVEL_INFERIOR)))
                                                        .assignable(vampireWith("ani"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveEquipOrEmployAction(
                                                                                                        game, action, 0, 1, 2,
                                                                                                        Attributes.EFFECT_LEVEL_SUPERIOR)))
                                                        .assignable(vampireWithSuperior("ani"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101341")
                                        .name("Oxford University, England")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .clan("Brujah")
                                        .gameAction(StandardGameActions.locationPlay(
                                                        0, controlsMinionMatching(allOf(isReady(), hasClan("Brujah")))))
                                        .providedGameAction(StandardGameActions.oxfordUniversityVotes()));
    }
}
