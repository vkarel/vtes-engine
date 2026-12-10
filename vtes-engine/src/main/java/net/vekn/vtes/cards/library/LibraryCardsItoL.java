package net.vekn.vtes.cards.library;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.effects.ActionCardFactories;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.ActionWave16Factories;
import net.vekn.vtes.effects.ActionWave20Factories;
import net.vekn.vtes.effects.AllyRetainerFactories;
import net.vekn.vtes.effects.CombatCardFactories;
import net.vekn.vtes.effects.CombatCarryoverSpec;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CombatUtilityFactories;
import net.vekn.vtes.effects.CombatWave15Factories;
import net.vekn.vtes.effects.CombatWave19Factories;
import net.vekn.vtes.effects.CombatWave23Factories;
import net.vekn.vtes.effects.CombatWave25Factories;
import net.vekn.vtes.effects.CombatWave9Factories;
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
import net.vekn.vtes.enums.ActionOutcome;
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
 * Library cards sorted I–L (ignoring leading "The ").
 */
public final class LibraryCardsItoL {

    private LibraryCardsItoL() {
    }

    /**
     * Registers part 1 of LibraryCardsItoL (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100947")
                        .name("I am Legion")
                        .type("Action Modifier")
                        .disciplines("dai obf")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("dai"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithAll("dai", "obf"))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithAllSuperior("dai", "obf"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102382")
                                        .name("Iara")
                                        .type("Ally")
                                        .life(3)
                                        .strength(1)
                                        .bleed(1)
                                        .unique()
                                        .clan("Malkavian")
                                        .poolCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 2, false))
                                                        .assignable(vampireOfClan("Malkavian"))
                                                        .usable(readyWithPool(2))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave11Factories.ignisFatuus("100948"));

        add(cards, CombatUtilityFactories.ignoreTheSearingFlames("100949"));

        add(cards, CardBuilder.create("100950")
                        .name("Igoli's Loyalty")
                        .type("Action Modifier")
                        .clan("Ishtarri")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Ishtarri"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, MasterWave21Factories.illegalSearchAndSeizure("100951"));

        add(cards, ActionWave20Factories.illegalism("100952"));

        add(cards, CardBuilder.create("100953")
                        .name("Illuminate")
                        .type("Power")
                        .disciplines("inn")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .use()
                                .assignable(imbuedWith("inn"))
                                .usable(isReady())));

        add(cards, CombatWave23Factories.illusionsOfTheKindred("100954"));

        add(cards, CardBuilder.create("100955")
                                        .name("Illusory Resources")
                                        .type("Action")
                                        .disciplines("chi")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("chi"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("chi"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, RetainerWave25Factories.ilomba("100956"));

        add(cards, ReactionWave24Factories.immaculateVitae("100957"));

        add(cards, CombatWave19Factories.immenseSize("100958"));

        add(cards, CardBuilder.create("100959")
                        .name("Immortal Grapple")
                        .type("Combat")
                        .grapple()
                        .disciplines("pot")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES)
                                        .forbidsStrike((game, combat, effect, striker, candidate) ->
                                                combat.range() == CombatRange.CLOSE
                                                        && candidate.kind() != StrikeKind.HAND_STRIKE
                                                        ? Optional.of("Immortal Grapple allows only hand strikes at close range")
                                                        : Optional.empty()))
                                .assignable(vampireWith("pot"))
                                .usable(atCombatRange(CombatRange.CLOSE)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_STRIKES)
                                        .forbidsStrike((game, combat, effect, striker, candidate) ->
                                                combat.range() == CombatRange.CLOSE
                                                        && candidate.kind() != StrikeKind.HAND_STRIKE
                                                        ? Optional.of("Immortal Grapple allows only hand strikes at close range")
                                                        : Optional.empty())
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.CONTINUE)
                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                .build()))
                                .assignable(vampireWithSuperior("pot"))
                                .usable(atCombatRange(CombatRange.CLOSE))));

        add(cards, PoliticalWave22Factories.imperator("100960"));

        add(cards, CardBuilder.create("100961")
                                        .name("Imperial Decree")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.INNER_CIRCLE, Title.JUSTICAR))
                                                        .usable(readyWithBlood(1))));

        add(cards, CombatWave23Factories.imposingPhantasm("100962"));

        add(cards, CombatWave25Factories.imprison("100963"));

        add(cards, CardBuilder.create("100964")
                        .name("Improvised Flamethrower")
                        .type("Equipment")
                        .poolCost(2)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(2))));

        add(cards, CardBuilder.create("100965")
                        .name("Improvised Tactics")
                        .type("Combat")
                        .sect(Sect.ANARCH)
                        .disciplines("aus pot pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100965:aus")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .onPressStep(LibraryCombatHelpers::resolveImprovisedTacticsAusPressStep))
                                .assignable(allOf(vampireWith("aus"), hasSect(Sect.ANARCH)))
                                .usable(allOf(
                                        isReady(),
                                        inCombatRound(1),
                                        LibraryCombatHelpers::notPlayedImprovisedTacticsThisCombat)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100965:pot")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .strikeDefinition(StrikeDefinition.fixedDamage(
                                                "100965:pot",
                                                StrikeKind.SPECIAL,
                                                2,
                                                DamageType.NORMAL,
                                                Set.of(CombatRange.LONG),
                                                false)))
                                .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                                .usable(allOf(
                                        isReady(),
                                        inCombatRound(1),
                                        LibraryCombatHelpers::notPlayedImprovisedTacticsThisCombat)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100965:pro")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                                .bloodCost(1)
                                                .build()))
                                .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                .usable(allOf(
                                        isReady(),
                                        inCombatRound(1),
                                        LibraryCombatHelpers::notPlayedImprovisedTacticsThisCombat))));

        add(cards, AllyRetainerFactories.impundulu("100966"));

        add(cards, MasterWave17Factories.inMemoryOfTheTwoLands("100967"));

        add(cards, MasterWave21Factories.inbaseDiscotekFrankfurt("100968"));

        add(cards, CardBuilder.create("100969")
                                        .name("Inceptor")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("100970")
                        .name("Inconnu Tutelage")
                        .type("Event")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .event()
                                .assignable(isPlayer())));

        add(cards, CombatWave19Factories.increasedStrength("100971"));

        add(cards, CardBuilder.create("100972")
                        .name("Incriminating Videotape")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100973")
                        .name("Indomitability")
                        .type("Combat")
                        .disciplines("for")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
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
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(
                                                        DamageSourceKind.MINION,
                                                        DamageSourceKind.RETAINER,
                                                        DamageSourceKind.CARD)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build())
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("for"))));

        add(cards, ModifierReactionFactories.inevitabilityOfTheVoid("100974"));

        add(cards, MasterWave21Factories.infamousInsurgent("100975"));

        add(cards, MasterCardFactories.infamousWarlock("100976"));

        add(cards, CombatWave23Factories.infection("100977"));

        add(cards, RetainerWave25Factories.infernalFamiliar("100978"));

        add(cards, MasterWave17Factories.infernalPact("100979"));

        add(cards, CombatWave19Factories.infernalPursuit("100980"));

        add(cards, CardBuilder.create("100981")
                                        .name("Infernal Servitor")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(3)
                                        .unique()
                                        .disciplines("dai")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, true,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_INFERIOR))
                                                        .assignable(allOf(vampireWith("dai"), isInfernal()))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, true,
                                                                        null, null, null, Attributes.EFFECT_LEVEL_SUPERIOR))
                                                        .assignable(allOf(vampireWithSuperior("dai"), isInfernal()))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CombatWave25Factories.inflict("100982"));

        add(cards, CardBuilder.create("100983")
                                        .name("Informant")
                                        .type("Ally")
                                        .life(1)
                                        .strength(0)
                                        .bleed(0)
                                        .cannotAct()
                                        .clan("Ishtarri")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 0, false))
                                                        .assignable(vampireOfClan("Ishtarri"))
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, PoliticalWave22Factories.informationExchange("102383"));

        add(cards, CardBuilder.create("100984")
                                        .name("Information Highway")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .attributeEffect(Attributes.INFLUENCE_BONUS_TRANSFERS, 2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, MasterWave12Factories.informationNetwork("100985"));

        add(cards, CardBuilder.create("100986")
                        .name("Inner Essence")
                        .type("Combat")
                        .disciplines("vic")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100986:inf")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .onAttach((game, combat, effect) -> effect.set(
                                                Attributes.INNER_ESSENCE_DISCOUNT_READY, true)))
                                .assignable(vampireWith("vic"))
                                .usable((game, subject) -> game != null && subject != null
                                        && game.view().currentCombat()
                                                .map(c -> c.attachedEffects().stream().noneMatch(e ->
                                                        "100986".equals(e.optionalCardId().orElse(null))
                                                                && Optional.of(subject.id()).equals(e.subjectId())))
                                                .orElse(false)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("100986:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .onAttach((game, combat, effect) -> {
                                            effect.set(Attributes.INNER_ESSENCE_DISCOUNT_READY, true);
                                            effect.subject().ifPresent(s -> StandardGameActions.gainBloodCapped(s, 1));
                                        }))
                                .assignable(vampireWithSuperior("vic"))
                                .usable((game, subject) -> game != null && subject != null
                                        && game.view().currentCombat()
                                                .map(c -> c.attachedEffects().stream().noneMatch(e ->
                                                        "100986".equals(e.optionalCardId().orElse(null))
                                                                && Optional.of(subject.id()).equals(e.subjectId())))
                                                .orElse(false))));

        add(cards, ModifierReactionFactories.innocentBystander("100987"));

        add(cards, CardBuilder.create("100988")
                                        .name("Inquisition")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfSect(Sect.SABBAT))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("100989")
                        .name("Inscription")
                        .type("Equipment")
                        .disciplines("tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWith("tha"))
                                .usable(isReadyAndUnlocked()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireWithSuperior("tha"))
                                .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 2 of LibraryCardsItoL (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, EquipmentActionWave14Factories.insideDirt("100990"));

        add(cards, CardBuilder.create("100991")
                        .name("Inspire")
                        .type("Power")
                        .disciplines("inn")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(imbuedWith("inn"))
                                .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, ModifierReactionWave11Factories.inspireGreatness("100992"));

        add(cards, MasterWave17Factories.instability("100993"));

        add(cards, CardBuilder.create("100994")
                        .name("Instantaneous Transformation")
                        .type("Action Modifier")
                        .disciplines("cel pro")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Instantaneous Transformation"))
                                .assignable(vampireWithAll("cel", "pro"))
                                .usable(allOf(isReady(), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .usablePostAction()
                                        .onAttach((game, action, effect) -> action.actingMinion()
                                                .ifPresent(actor -> {
                                                    actor.markUsedThisTurn("100994:sup");
                                                    actor.set(Attributes.LOCKED, false);
                                                })))
                                .assignable(vampireWithAllSuperior("cel", "pro"))
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> subject != null && !subject.isUsedThisTurn("100994:sup"),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .map(a -> a.outcome().orElse(null) == ActionOutcome.SUCCESSFUL)
                                                .orElse(false)))));

        add(cards, CardBuilder.create("100995")
                        .name("Instinctive Reaction")
                        .type("Reaction")
                        .disciplines("ani")
                        .combatEffect(CombatEffectDefinition.builder("100995:maneuver")
                                .duration(CombatEffectDuration.UNTIL_USED)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Instinctive Reaction"))
                                .assignable(vampireWith("ani"))
                                .usable(allOf(isReadyToReact(), isPredatorActing(), canGainIntercept())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .reaction(ActionEffectDefinition.reaction()
                                        .delta(Attributes.INTERCEPT, 1, "+1 intercept from Instinctive Reaction")
                                        .combatCarryover(CombatCarryoverSpec.onBlocked(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "100995:maneuver")))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(allOf(isReadyToReact(), isPredatorActing(), canGainIntercept()))));

        add(cards, CardBuilder.create("100996")
                                        .name("Institution Hunting Ground")
                                        .type("Master")
                                        .clan("Malkavian antitribu")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Malkavian antitribu", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, MasterWave17Factories.insuranceScam("100997"));

        add(cards, ReactionWave24Factories.internalRecursion("100998"));

        add(cards, CardBuilder.create("100999")
                                        .name("Intimidation")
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
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, MasterCardFactories.intoTheFire("101000"));

        add(cards, ModifierReactionWave18Factories.intoThinAir("101001"));

        add(cards, EquipmentActionWave14Factories.inverarayScotland("101002"));

        add(cards, PoliticalWave22Factories.investiture("101003"));

        add(cards, CardBuilder.create("102251")
                        .name("Invigorate")
                        .type("Action Modifier")
                        .sect(Sect.ANARCH)
                        .disciplines("ani dom pro")
                        .combatEffect(CombatEffectDefinition.builder("102251:strength")
                                .duration(CombatEffectDuration.COMBAT)
                                .initialUses(-1)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Invigorate"))
                        .combatEffect(CombatEffectDefinition.builder("102251:aggravated")
                                .duration(CombatEffectDuration.COMBAT)
                                .initialUses(-1)
                                .aggravatedHandDamage(true))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .combatCarryover(CombatCarryoverSpec.anyCombat(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102251:strength")))
                                .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .forbidsBlock((game, action, effect, blocker) -> isAlly().test(game, blocker)))
                                .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .combatCarryover(CombatCarryoverSpec.anyCombat(
                                                CombatCarryoverSpec.Target.EFFECT_SUBJECT, "102251:aggravated")))
                                .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH)))
                                .usable(isReady())));

        add(cards, PoliticalWave22Factories.invitationAccepted("101004"));

        add(cards, CombatWave19Factories.invokePoisonGlands("101005"));

        add(cards, CombatWave15Factories.invokingTheBeast("101006"));

        add(cards, EquipmentActionWave14Factories.irGoggles("101007"));

        add(cards, CardBuilder.create("101008")
                        .name("Iron Glare")
                        .type("Action Modifier")
                        .disciplines("pot pre")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.VOTES, 2, "+2 votes from Iron Glare"))
                                .assignable(vampireWithAll("pot", "pre"))
                                .usable(allOf(
                                        isReady(),
                                        hasActiveReferendum(),
                                        inReferendumState(ReferendumState.PRE_POLLING, ReferendumState.POLLING))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .limitedBleed()
                                        .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed from Iron Glare"))
                                .assignable(vampireWithAllSuperior("pot", "pre"))
                                .usable(allOf(isReady(), isBleedAction()))));

        add(cards, ReactionWave24Factories.ironHeart("101009"));

        add(cards, ModifierReactionWave18Factories.irregularProtocol("101010"));

        add(cards, ModifierReactionWave25Factories.kholo("101011", "Ishtarri Kholo", "Ishtarri"));

        add(cards, MasterWave12Factories.ishtarriWarlord("101012"));

        add(cards, MasterWave21Factories.islandOfYiaros("101013"));

        add(cards, CardBuilder.create("101014")
                        .name("Ivory Bow")
                        .type("Equipment")
                        .poolCost(1)
                        .unique()
                        .notGun()
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.fixedDamage(
                                                "101014:strike",
                                                StrikeKind.WEAPON_STRIKE,
                                                1,
                                                DamageType.AGGRAVATED,
                                                Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.RANGED))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(readyWithPool(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101015")
                                        .name("J. S. Simmons, Esq.")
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

        add(cards, ActionWave20Factories.jackOfBothSides("101016"));

        add(cards, AllyRetainerFactories.jackal("101017"));

        add(cards, AllyRetainerFactories.jackieTherman("101018"));

        add(cards, CardBuilder.create("101019")
                                        .name("Jake Washington")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, CardBuilder.create("101020")
                        .name("Jar of Skin Eaters")
                        .type("Equipment")
                        .clan("Tremere / Tremere antitribu")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isVampire(), hasAnyClan("Tremere", "Tremere antitribu")))
                                .usable(isReadyAndUnlocked())));

        add(cards, ActionCardFactories.jarTheSoul("101021"));

        add(cards, PoliticalWave22Factories.jerichoFounding("101022"));

        add(cards, CombatWave15Factories.theJones("101023"));

        add(cards, CardBuilder.create("101024")
                                        .name("Joseph Pander")
                                        .type("Master")
                                        .clan("Pander")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Pander"))));

        add(cards, CardBuilder.create("101025")
                        .name("Joumlon's Axe")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101026")
                        .name("Journal of Hrorsh")
                        .type("Equipment")
                        .clan("Salubri")
                        .burnOption()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfClan("Salubri"))
                                .usable(isReadyAndUnlocked())));

        add(cards, CombatWave19Factories.juaVema("101027"));

        add(cards, CardBuilder.create("101028")
                                        .name("Judgment: Camarilla Segregation")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .ifPresent(card -> {
                                                                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                                game.reconcile();
                                                                                        })))
                                                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                        .usable(readyWithBlood(1)))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101028:unlock_burn")
                                                        .name("Judgment: Camarilla Segregation (Burn 1 Pool)")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()
                                                                                        && subject != null
                                                                                        && !controlledNonCamarillaVampireIds(
                                                                                                        game, subject.id())
                                                                                                        .isEmpty()))
                                                        .usable((game, provider, subject) -> providerInPlay().test(game,
                                                                        provider, subject)
                                                                        && providerNotUsedThisTurn("101028:unlock_burn")
                                                                                        .test(game, provider, subject))
                                                        .evaluate((game, av) -> {
                                                                av.provider().ifPresent(
                                                                                p -> p.markUsedThisTurn("101028:unlock_burn"));
                                                                if (av.controller() instanceof PlayerView player) {
                                                                        StandardGameActions.payPool(game, player, 1);
                                                                }
                                                        }))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101028:burn")
                                                        .name("Judgment: Camarilla Segregation (Burn Non-Camarilla Vampire)")
                                                        .use()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.MASTER),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()
                                                                                        && subject != null
                                                                                        && !controlledNonCamarillaVampireIds(
                                                                                                        game, subject.id())
                                                                                                        .isEmpty()))
                                                        .usable(providerInPlay())
                                                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                                                        .entityTypes(EntityType.MINION, EntityType.CARD)
                                                                        .candidates(av -> controlledNonCamarillaVampireIds(
                                                                                        av.game(), av.controllerId()))
                                                                        .build())
                                                        .evaluate((game, av) -> {
                                                                net.vekn.vtes.views.View vamp = game.getView(
                                                                                av.mandatoryId(Attributes.TARGET_MINION));
                                                                vamp.burn(net.vekn.vtes.enums.Region.ASH_HEAP);
                                                                av.provider()
                                                                                .filter(net.vekn.vtes.views.View::isInPlay)
                                                                                .ifPresent(card -> StandardGameActions
                                                                                                .burnPermanentToAshHeap(
                                                                                                                game, card));
                                                                game.reconcile();
                                                        })));

        add(cards, CardBuilder.create("101029")
                                        .name("Judgment: Death to the Brujah!")
                                        .type("Action")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithTitle(Title.JUSTICAR, Title.PRINCE))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101030")
                                        .name("Jungle Hunting Ground")
                                        .type("Master")
                                        .clan("Akunanse")
                                        .poolCost(1)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Akunanse", 1))
                                        .providedGameAction(StandardGameActions.jungleHuntingGroundAddBlood())
                                        .providedGameAction(StandardGameActions.jungleHuntingGroundMoveBlood()));

        add(cards, PoliticalWave13Factories.justicarRetribution("101031"));

        add(cards, CardBuilder.create("101032")
                        .name("Kali's Fang")
                        .type("Equipment")
                        .clan("Banu Haqim")
                        .poolCost(2)
                        .unique()
                        .weapon(WeaponDefinition.builder(
                                        StrikeDefinition.meleeBonus(
                                                "101032:strike",
                                                1,
                                                DamageType.AGGRAVATED,
                                                false))
                                .weaponType(WeaponDefinition.WeaponType.MELEE))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 2, 0, null)))
                                .assignable(vampireOfClan("Banu Haqim"))
                                .usable(readyWithPool(2))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, EquipmentActionWave14Factories.karavalanishaVrana("101033"));
    }

    /**
     * Registers part 3 of LibraryCardsItoL (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, ActionWave20Factories.kaymakliBarrier("101034"));

        add(cards, CardBuilder.create("101035")
                        .name("Kaymakli Fragment")
                        .type("Equipment")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, MasterWave17Factories.kaymakliNightmares("101036"));

        add(cards, EquipmentActionWave14Factories.kduvasMask("101037"));

        add(cards, ModifierReactionFactories.keepItSimple("101038"));

        add(cards, CardBuilder.create("101039")
                        .name("Kerrie")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(vampireOfSect(Sect.LAIBON))
                                .usable(readyWithPool(1))));

        add(cards, CardBuilder.create("101040")
                        .name("Kevlar Vest")
                        .type("Equipment")
                        .poolCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(allOf(
                                        readyWithPool(1),
                                        (game, subject) -> subject != null && subject.attachedViews().stream()
                                                .noneMatch(v -> v.isInPlay()
                                                        && !v.isContested()
                                                        && "101040".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))))
                        .providedGameAction(GameActionDefinitionBuilder.create("101040:prevent_damage")
                                .name("Kevlar Vest: Prevent Damage (2 Gun / 1 Other)")
                                .use()
                                .assignable(isPlayer())
                                .usable((game, provider, subject) -> {
                                    if (provider == null || !provider.isInPlay() || provider.isContested()
                                            || subject == null || !subject.id().equals(provider.controllerId())) {
                                        return false;
                                    }
                                    UUID bearerId = provider.attachedToId().orElse(null);
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (bearerId == null || combat == null || combat.step() != CombatStep.DAMAGE_RESOLUTION) {
                                        return false;
                                    }
                                    if (combat.id().equals(provider.optionalId("kevlarUsedCombatId").orElse(null))) {
                                        return false;
                                    }
                                    return combat.pendingDamagePackets().stream()
                                            .anyMatch(p -> p.remaining() > 0
                                                    && !p.unpreventable()
                                                    && bearerId.equals(p.targetMinionId()));
                                })
                                .evaluate((game, actionView) -> actionView.provider().ifPresent(provider -> {
                                    UUID bearerId = provider.attachedToId().orElse(null);
                                    CombatView combat = game.view().currentCombat().orElse(null);
                                    if (bearerId == null || combat == null) {
                                        return;
                                    }
                                    DamagePacket pkt = combat.pendingDamagePackets().stream()
                                            .filter(p -> p.remaining() > 0
                                                    && !p.unpreventable()
                                                    && bearerId.equals(p.targetMinionId()))
                                            .findFirst()
                                            .orElse(null);
                                    if (pkt != null) {
                                        boolean isGunStrike = pkt.sourceKind() == DamageSourceKind.MINION
                                                && pkt.sourceCardId() != null
                                                && java.util.Optional.ofNullable(game.cards().byId(pkt.sourceCardId()))
                                                        .flatMap(Card::weaponDefinition)
                                                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                                                        .orElse(false);
                                        int amount = isGunStrike ? 2 : 1;
                                        provider.set("kevlarUsedCombatId", combat.id());
                                        combat.applyExternalPrevention(pkt.packetId(), amount);
                                    }
                                }))));

        add(cards, CardBuilder.create("101041")
                                        .name("Keystone Kine")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("cel nec obf")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(0)
                                                                        .baseBleed((game, action) -> action.effectDisciplines()
                                                                                        .contains("nec") ? 1 : 0)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> net.vekn.vtes.effects.MinionActionResolvers
                                                                                        .resolveKeystoneKineAction(
                                                                                                        game,
                                                                                                        action,
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("cel"),
                                                                                                        action.effectDisciplines()
                                                                                                                        .contains("obf"))))
                                                        .argument(net.vekn.vtes.effects.OptionChoiceArgument.multiDiscipline(
                                                                        "cel", "nec", "obf"))
                                                        .assignable(allOf(
                                                                        vampireWithAny("cel", "nec", "obf"),
                                                                        hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101042")
                                        .name("The Khabar: Community")
                                        .type("Master")
                                        .unique()
                                        .clan("Banu Haqim")
                                        .poolCost(2)
                                        .actionModifier(LibraryActionModifiers.khabarCommunityStealth())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(2), controlsReadyClan("Banu Haqim")))
                                                        .evaluate((game, actionView) -> actionView.provider()
                                                                        .ifPresent(card -> {
                                                                                card.moveTo(Region.IN_PLAY);
                                                                                game.checkContest(card);
                                                                                game.reconcile();
                                                                        })))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101042:burn")
                                                        .name("The Khabar: Community (Burn)")
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> action.sourceCard()
                                                                                        .filter(View::isInPlay)
                                                                                        .ifPresent(card -> StandardGameActions
                                                                                                        .burnPermanentToAshHeap(
                                                                                                                        game,
                                                                                                                        card))))
                                                        .assignable(isMinion())
                                                        .usable(isReadyAndUnlocked())
                                                        .usable(providerInPlay())));

        add(cards, CardBuilder.create("101043")
                                        .name("Khabar: Glory")
                                        .type("Action")
                                        .clan("Banu Haqim")
                                        .unique()
                                        .predatorOustPoolBonus(4, false)
                                        .actionModifier(LibraryActionModifiers.attachedBleedBonus(1, false))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(1)
                                                                        .directed(false)
                                                                        .resolveAction((game, action) -> action.actingMinion()
                                                                                        .ifPresent(actor -> action.sourceCard()
                                                                                                        .ifPresent(card -> {
                                                                                                                card.moveTo(net.vekn.vtes.enums.Region.IN_PLAY);
                                                                                                                actor.attachView(card);
                                                                                                                game.checkContest(card);
                                                                                                                actor.set(Attributes.LOCKED,
                                                                                                                                false);
                                                                                                                game.reconcile();
                                                                                                        }))))
                                                        .assignable(vampireOfClan("Banu Haqim"))
                                                        .usable(allOf(
                                                                        isReadyAndUnlocked(),
                                                                        (game, subject) -> game != null
                                                                                        && !game.view().optionalBoolean(
                                                                                                        Attributes.NON_MANDATORY_ACTION_PERFORMED_THIS_TURN,
                                                                                                        false))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101043:unlock_burn")
                                                        .name("Khabar: Glory (Burn During Unlock Phase)")
                                                        .use()
                                                        .mandatory()
                                                        .assignable(isPlayer())
                                                        .usable(allOf(
                                                                        isPlayer(),
                                                                        inPhase(Phase.UNLOCK),
                                                                        inWindow(GameWindow.UNLOCK_PHASE),
                                                                        isActivePlayer(),
                                                                        (game, subject) -> game != null
                                                                                        && game.view().currentGameAction()
                                                                                                        .isEmpty()))
                                                        .usable(providerControlledBySubject())
                                                        .evaluate((game, av) -> av.provider()
                                                                        .filter(net.vekn.vtes.views.View::isInPlay)
                                                                        .ifPresent(card -> {
                                                                                StandardGameActions.burnPermanentToAshHeap(
                                                                                                game, card);
                                                                                game.reconcile();
                                                                        }))));

        add(cards, CombatWave19Factories.theKhabarHonor("101044"));

        add(cards, EquipmentActionWave14Factories.khabarLoyalty("101045"));

        add(cards, CardBuilder.create("101046")
                                        .name("Khazar's Diary (Endless Night)")
                                        .type("Action")
                                        .clan("Giovanni")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireOfClan("Giovanni"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101047")
                                        .name("Kherebutu")
                                        .type("Ally")
                                        .life(3)
                                        .strength(3)
                                        .bleed(2)
                                        .unique()
                                        .clan("Ministry")
                                        .poolCost(5)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 5, false))
                                                        .assignable(vampireOfClan("Ministry"))
                                                        .usable(readyWithPool(5))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, MasterWave12Factories.khobarTowersAlKhubar("101048"));

        add(cards, ReactionWave25Factories.kindredCoercion("101049"));

        add(cards, EquipmentActionWave14Factories.kindredIntelligence("101050"));

        add(cards, CardBuilder.create("101051")
                        .name("Kindred Manipulation")
                        .type("Action Modifier")
                        .clan("Ventrue antitribu")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireOfClan("Ventrue antitribu"))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, PoliticalWave22Factories.kindredRestructure("101052"));

        add(cards, PoliticalWave22Factories.kindredSegregation("101053"));

        add(cards, CardBuilder.create("101054")
                                        .name("Kindred Society Games")
                                        .type("Master")
                                        .clan("Toreador")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(controlsReadyClan("Toreador"))));

        add(cards, CardBuilder.create("101055")
                                        .name("Kindred Spirits")
                                        .type("Action")
                                        .disciplines("dem")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (resolveBleedAction(game, action) >= 1) {
                                                                                        gainActingPlayerPool(action, 1);
                                                                                }
                                                                        }))
                                                        .argument(anyOpponentPlayerTargetArgument(Attributes.TARGET_PLAYER))
                                                        .assignable(vampireWith("dem"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (resolveBleedAction(game, action) >= 1) {
                                                                                        gainActingPlayerPool(action, 1);
                                                                                }
                                                                        }))
                                                        .argument(anyOpponentPlayerTargetArgument(Attributes.TARGET_PLAYER))
                                                        .assignable(vampireWithSuperior("dem"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101056")
                        .name("Kine Resources Contested")
                        .type("Political Action")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .political(ReferendumDefinition.builder()
                                        .term(StandardGameActions.playerPoolAllocationArgument(Attributes.ALLOCATIONS, 2, 4))
                                        .resolvePassed(StandardGameActions::resolvePoolBurnAllocations))
                                .assignable(isVampire())
                                .usable(allOf(isReadyAndUnlocked(), hasAtLeastActivePlayers(2)))));

        add(cards, CombatWave23Factories.kingOfTheMountain("101057"));

        add(cards, ReactionWave25Factories.kingsFavor("101058"));

        add(cards, CardBuilder.create("101059")
                                        .name("King's Rising")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()));

        add(cards, MasterCardFactories.kingstonPenitentiary("101060"));

        add(cards, CardBuilder.create("102330")
                        .name("Kiss of Cathari")
                        .type("Combat")
                        .path("Cathari")
                        .disciplines("obf pre")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102330:inf")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102330:inf", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .build()))
                                .assignable(allOf(vampireWithAny("obf", "pre"), hasPath("Cathari")))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102330:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .strikeDefinition(StrikeDefinition.builder("102330:sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() != StrikeKind.DODGE
                                                            && combat.range() == CombatRange.CLOSE) {
                                                        combat.set(Attributes.KISS_OF_CATHARI_STUN_TARGET,
                                                                combat.opposingMinionId(striker.id()));
                                                    }
                                                })
                                                .build())
                                        .onCombatEnd((game, combat, effect) -> {
                                            if (game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).isPresent()) {
                                                return;
                                            }
                                            combat.optionalId(Attributes.KISS_OF_CATHARI_STUN_TARGET)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(opp -> {
                                                        opp.set(Attributes.LOCKED, true);
                                                        opp.set(Attributes.STUN_COUNTERS,
                                                                opp.optionalInteger(Attributes.STUN_COUNTERS, 0) + 1);
                                                    });
                                        }))
                                .assignable(allOf(vampireWithAnySuperior("obf", "pre"), hasPath("Cathari")))
                                .usable(canPayBlood(1))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101061")
                                        .name("Kiss of Lachesis")
                                        .type("Action")
                                        .disciplines("tem ser")
                                        .bloodCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("ser"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("tem"))
                                                        .usable(readyWithBlood(1)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("tem"))
                                                        .usable(readyWithBlood(1))));

        add(cards, CardBuilder.create("101062")
                        .name("The Kiss of Ra")
                        .type("Action Modifier")
                        .disciplines("for")
                        .bloodCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> {
                                            action.blockingMinion().ifPresent(blocker -> StandardGameActions.payBlood(blocker, 2));
                                            action.set("canceledBeforeResolution", true);
                                            action.set(Attributes.BLOCKING_MINION, (UUID) null);
                                            game.view().appendCurrentActionLogDetail(
                                                    "The Kiss of Ra cancels block (-2 blood) and ends action without combat");
                                            action.fail();
                                        }))
                                .assignable(vampireWith("for"))
                                .usable(allOf(
                                        anyOf(isReady(), isInTorpor()),
                                        canPayBlood(3),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion(),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .flatMap(net.vekn.vtes.views.ActionView::blockingMinion)
                                                .filter(b -> isVampire().test(game, b)
                                                        && !vampireWith("for").test(game, b))
                                                .isPresent())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach((game, action, effect) -> {
                                            action.blockingMinion().ifPresent(blocker -> {
                                                StandardGameActions.payBlood(blocker, 2);
                                                game.queue().push(net.vekn.vtes.events.Events.changeMinionRegion(
                                                        blocker.id(),
                                                        Region.TORPOR,
                                                        net.vekn.vtes.enums.RegionChangeCause.CARD_EFFECT));
                                            });
                                            action.set("canceledBeforeResolution", true);
                                            action.set(Attributes.BLOCKING_MINION, (UUID) null);
                                            game.view().appendCurrentActionLogDetail(
                                                    "The Kiss of Ra [FOR] cancels block (-2 blood, torpor) and ends action");
                                            action.fail();
                                        }))
                                .assignable(vampireWithSuperior("for"))
                                .usable(allOf(
                                        anyOf(isReady(), isInTorpor()),
                                        canPayBlood(3),
                                        inActionState(ActionState.BLOCK_ATTEMPT),
                                        hasBlockingMinion(),
                                        (game, subject) -> game != null && game.view().currentAction()
                                                .flatMap(net.vekn.vtes.views.ActionView::blockingMinion)
                                                .filter(b -> isVampire().test(game, b)
                                                        && !vampireWith("for").test(game, b))
                                                .isPresent()))));

        add(cards, CardBuilder.create("101063")
                                        .name("The Knights")
                                        .type("Ally")
                                        .life(2)
                                        .strength(2)
                                        .bleed(0)
                                        .unique()
                                        .clan("Brujah")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Brujah"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave18Factories.knottedCord("101064"));

        add(cards, EquipmentCardFactories.kpistM45("101065"));

        add(cards, CombatWave23Factories.krakensKiss("101066"));

        add(cards, CardBuilder.create("101067")
                                        .name("KRCG News Radio")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .poolCost(2)
                                        .gameAction(StandardGameActions.locationPlay(2, null))
                                        .providedGameAction(StandardGameActions.krcgIntercept())
                                        .providedGameAction(StandardGameActions.krcgInterceptOther()));

        add(cards, CardBuilder.create("101068")
                                        .name("Kumpania")
                                        .type("Master")
                                        .unique()
                                        .clan("Ravnos")
                                        .poolCost(1)
                                        .gameAction(StandardGameActions.locationPlay(
                                                        1,
                                                        controlsMinionMatching(allOf(isReady(), hasClan("Ravnos")))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101068:intercept")
                                                        .name("Kumpania: Lock for +1 Intercept")
                                                        .reaction(ActionEffectDefinition.reaction()
                                                                        .delta(Attributes.INTERCEPT, 1,
                                                                                        "+1 intercept from Kumpania"))
                                                        .assignable(allOf(vampireOfClan("Ravnos"), hasMinCapacity(5)))
                                                        .usable(isReady())
                                                        .usable((game, provider, subject) -> provider != null
                                                                        && subject != null
                                                                        && provider.isInPlay()
                                                                        && !provider.isContested()
                                                                        && !provider.optionalBoolean(Attributes.LOCKED, false)
                                                                        && provider.controllerId()
                                                                                        .equals(subject.controllerId()))
                                                        .evaluate((game, av) -> av.provider()
                                                                        .ifPresent(k -> k.set(Attributes.LOCKED, true)))));

        add(cards, PoliticalWave22Factories.kuta("101069"));

        add(cards, CardBuilder.create("101070")
                                        .name("The Labyrinth")
                                        .type("Master")
                                        .clan("Nosferatu")
                                        .poolCost(1)
                                        .unique()
                                        .location()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(canPayPool(1), controlsReadyClan("Nosferatu")))
                                                        .evaluate((game, actionView) -> Optional
                                                                        .ofNullable(actionView.controller())
                                                                        .ifPresent(player -> StandardGameActions
                                                                                        .putPlayedMasterInPlay(
                                                                                                        game, actionView,
                                                                                                        player))))
                                        .providedGameAction(GameActionDefinitionBuilder.create("101070:use")
                                                        .name("The Labyrinth: +1 Stealth")
                                                        .modifier(ActionEffectDefinition.modifier()
                                                                        .delta(Attributes.STEALTH, 1,
                                                                                        "+1 stealth from The Labyrinth"))
                                                        .assignable(vampireOfClan("Nosferatu"))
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

        add(cards, CombatWave23Factories.lamInto("101071"));

        add(cards, EquipmentCardFactories.lambreta("102384"));

        add(cards, CombatWave15Factories.lapse("101072"));

        add(cards, CardBuilder.create("101073")
                        .name("Laptop Computer")
                        .type("Equipment")
                        .electronic()
                        .poolCost(1)
                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 0, 1, 0, null)))
                                .assignable(isMinion())
                                .usable(allOf(readyWithPool(1), notHasAttachedCard("101073")))));

        add(cards, PoliticalCardFactories.clanJusticar("102272", "Lasombra"));

        add(cards, CardBuilder.create("101074")
                                        .name("Last Stand")
                                        .type("Master")
                                        .poolCost(6)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(6))));

        add(cards, ModifierCombatWave25Factories.layLow("101075"));
    }

    /**
     * Registers part 4 of LibraryCardsItoL (45 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart4(Map<String, Card> cards) {
        add(cards, MasterWave17Factories.lazareneInquisitor("101076"));

        add(cards, CombatWave9Factories.leadFist("101077"));

        add(cards, CardBuilder.create("101078")
                                        .name("Leadership Vacuum")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CombatCardFactories.leapfrog("101079"));

        add(cards, EquipmentCardFactories.learjet("101080"));

        add(cards, EquipmentCardFactories.leatherJacket("101081"));

        add(cards, CombatUtilityFactories.leatheryHide("101082"));

        add(cards, CardBuilder.create("101083")
                                        .name("Leech")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(
                                                                        isMinion(),
                                                                        isAlly(),
                                                                        anyOf(hasTrait("mortal"), hasTrait("ghoul"),
                                                                                        hasTrait("mage"))))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101084")
                                        .name("Left for Dead")
                                        .type("Master")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101085")
                                        .name("Legacy")
                                        .type("Action")
                                        .burnOption()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .baseStealth(2)
                                                                        .directed(false)
                                                                        .resolveAction(StandardGameActions::resolveLegacyAction))
                                                        .assignable(allOf(isVampire(), isAdvanced(), not(isMerged())))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, MasterWave21Factories.legacyOfCaine("101086"));

        add(cards, PoliticalWave22Factories.legacyOfPander("101087"));

        add(cards, ReactionWave24Factories.legacyOfPower("101088"));

        add(cards, CardBuilder.create("101089")
                                        .name("Legal Manipulations")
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
                                                                        .bleed(2)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> {
                                                                                if (resolveBleedAction(game, action) >= 1) {
                                                                                        gainActingPlayerPool(action, 1);
                                                                                }
                                                                        }))
                                                        .assignable(vampireWithSuperior("pre"))
                                                        .usable(readyWithBlood(1))));

        add(cards, EquipmentActionWave14Factories.legendOfTheLeopard("101090"));

        add(cards, MasterWave21Factories.legendaryVampire("101091"));

        add(cards, CardBuilder.create("101092")
                                        .name("Legion")
                                        .type("Action")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(allOf(isVampire(), hasMinCapacity(8)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, ModifierReactionFactories.legwork("101093"));

        add(cards, AllyRetainerFactories.leonardoMortician("101094"));

        add(cards, CardBuilder.create("101095")
                                        .name("Lesser Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CombatWave23Factories.lessonsInTheSteel("101096"));

        add(cards, MasterWave12Factories.letterFromVienna("101097"));

        add(cards, CardBuilder.create("101098")
                        .name("Leverage")
                        .type("Action Modifier")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Leverage")
                                        .onAttach((game, action, effect) -> {
                                            game.view().clearEdge();
                                            action.set(Attributes.BURN_EDGE_ON_GAIN_THIS_ACTION, true);
                                        }))
                                .assignable(isMinion())
                                .usable(allOf(
                                        isReady(),
                                        isBleedAction(),
                                        (game, subject) -> game != null && subject != null
                                                && controlsEdge().test(game, game.view().player(subject.controllerId()))))));

        add(cards, PoliticalWave22Factories.lextalionis("101099"));

        add(cards, CardBuilder.create("101100")
                                        .name("Libertas")
                                        .type("Master")
                                        .sect(Sect.ANARCH)
                                        .poolCost(1)
                                        .actionModifier(LibraryActionModifiers.libertasAlliesCannotBlockAnarch())
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(allOf(
                                                                        canPayPool(1),
                                                                        controlsReadyVampireOfSect(Sect.ANARCH)))
                                                        .argument(StandardGameActions.minionTargetArgument(
                                                                        allOf(isReady(), vampireOfSect(Sect.ANARCH)),
                                                                        Region.READY))
                                                        .evaluate((game, actionView) -> StandardGameActions
                                                                        .putPlayedMasterInPlay(
                                                                                        game,
                                                                                        actionView,
                                                                                        game.getView(actionView.mandatoryId(
                                                                                                        Attributes.TARGET_MINION))))));

        add(cards, ActionWave16Factories.libertyClubIntrigue("101101"));

        add(cards, CardBuilder.create("101102")
                                        .name("Library Hunting Ground")
                                        .type("Master")
                                        .clan("Tzimisce")
                                        .poolCost(2)
                                        .unique()
                                        .location()
                                        .huntingGround()
                                        .gameAction(StandardGameActions.clanHuntingGroundPlay("Tzimisce", 2))
                                        .providedGameAction(StandardGameActions.huntingGroundGainBlood()));

        add(cards, CardBuilder.create("101103")
                                        .name("Life Boon")
                                        .type("Master")
                                        .boon()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .masterOutOfTurn()));

        add(cards, CardBuilder.create("101104")
                                        .name("Life in the City")
                                        .type("Master")
                                        .trifle()
                                        .gameAction(StandardGameActions.lifeInTheCityMaster()));

        add(cards, CardBuilder.create("101105")
                                        .name("Lifeless Tongues")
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

        add(cards, CardBuilder.create("101106")
                        .name("Light Intensifying Goggles")
                        .type("Equipment")
                        .electronic()
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isMinion())
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101107")
                        .name("Lightning Reflexes")
                        .type("Combat")
                        .disciplines("cel")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                                .assignable(vampireWith("cel"))
                                .usable(allOf(canPayBlood(1), canGainLimitedAdditionalStrike())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(
                                                CombatStep.BEFORE_RANGE,
                                                CombatStep.BEFORE_STRIKES,
                                                CombatStep.GAIN_ADDITIONAL_STRIKE)
                                        .limitedAdditionalStrike(true))
                                .assignable(vampireWithSuperior("cel"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        canGainLimitedAdditionalStrike(),
                                        (game, subject) -> LibraryCombatHelpers.lightningReflexesMaxBurn(game, subject, null) >= 1))
                                .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                        .min(av -> 1)
                                        .max(av -> Math.max(1, LibraryCombatHelpers.lightningReflexesMaxBurn(
                                                av.game(),
                                                av.subject().orElse(null),
                                                av.provider().orElse(null))))
                                        .unit("blood")
                                        .build())
                                .evaluate((game, av) -> av.subject().ifPresent(subject -> game.view().currentCombat()
                                        .ifPresent(combat -> {
                                            int requested = av.optionalInteger(Attributes.BLOOD_TO_BURN, 0);
                                            int burned = Math.min(requested, subject.optionalInteger(Attributes.BLOOD, 0));
                                            if (burned > 0) {
                                                StandardGameActions.payBlood(subject, burned);
                                                combat.addLimitedAdditionalStrikes(subject.id(), burned);
                                            }
                                        })))));

        add(cards, CardBuilder.create("101108")
                                        .name("Lilith's Blessing")
                                        .type("Master")
                                        .poolCost(1)
                                        .banned()
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, PoliticalWave13Factories.lilyPrelude("101109"));

        add(cards, CardBuilder.create("101110")
                                        .name("The Line")
                                        .type("Master")
                                        .unique()
                                        .location()
                                        .alternateCostSource(StandardGameActions.theLineAlternateCostSource())
                                        .gameAction(StandardGameActions.locationPlay(0, null))
                                        .providedGameAction(StandardGameActions.theLinePayBlood())
                                        .providedGameAction(StandardGameActions.stealLocationAction(
                                                        StandardGameActions.THE_LINE_STEAL,
                                                        "Steal The Line",
                                                        isVampire(),
                                                        null)));

        add(cards, CardBuilder.create("102229")
                                        .name("Line Brawl")
                                        .type("Action")
                                        .sect(Sect.ANARCH)
                                        .disciplines("cel pot pre")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> StandardGameActions
                                                                                        .resolveStealPoolAction(game, action,
                                                                                                        1)))
                                                        .argument(StandardGameActions.otherMethuselahTargetArgument())
                                                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .directed(true)
                                                                        .enterCombat()
                                                                        .resolveAction(StandardGameActions::resolveEnterCombatAction))
                                                        .argument(StandardGameActions.otherControllerMinionTargetArgument(isReady()))
                                                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(ActionDefinition.builder()
                                                                        .bleed(1)
                                                                        .directed(true)
                                                                        .resolveAction((game, action) -> resolveBleedAction(
                                                                                        game, action)))
                                                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH)))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CombatWave23Factories.liquefyTheMortalCoil("101111"));

        add(cards, MasterWave12Factories.liquidation("101112"));

        add(cards, EquipmentActionWave14Factories.littleMountainCemetery("101113"));

        add(cards, CardBuilder.create("101114")
                        .name("Living Manse")
                        .type("Equipment")
                        .location()
                        .clan("Tzimisce")
                        .bloodCost(1)
                        .attributeEffect(Attributes.BLEED_AMOUNT, 1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action(ActionDefinition.builder()
                                        .baseStealth(1)
                                        .directed(false)
                                        .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                                game, action, 1, 0, 0, null)))
                                .assignable(vampireOfClan("Tzimisce"))
                                .usable(allOf(
                                        readyWithBlood(1),
                                        (game, subject) -> subject != null
                                                && subject.attachedViews().stream().noneMatch(att -> att.isInPlay()
                                                        && !att.isContested()
                                                        && "101114".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))))
                                .usable(StandardGameActions.handProviderUsable()))
                        .providedGameAction(GameActionDefinitionBuilder.create("101114:end_combat")
                                .name("Living Manse: Burn to End Combat")
                                .use()
                                .assignable(isVampire())
                                .usable(allOf(
                                        hasActiveCombat(),
                                        inCombatStep(CombatStep.BEFORE_RANGE),
                                        hasCombatImpulse(),
                                        isCombatant()))
                                .usable((game, provider, subject) -> provider != null
                                        && provider.isInPlay()
                                        && !provider.isContested()
                                        && subject != null
                                        && provider.optionalId(Attributes.ATTACHED_TO)
                                                .map(subject.id()::equals)
                                                .orElse(false))
                                .evaluate((game, av) -> {
                                    av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                    game.view().currentCombat().ifPresent(CombatView::enterEndOfCombat);
                                    game.reconcile();
                                })));

        add(cards, CardBuilder.create("101115")
                        .name("Living Wood Staff")
                        .type("Equipment")
                        .clan("Avenger")
                        .convictionCost("X")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(allOf(isImbued(), hasClan("Avenger")))
                                .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101116")
                        .name("Lobotomy")
                        .type("Action Modifier")
                        .disciplines("vic")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWith("vic"))
                                .usable(isReady()))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(vampireWithSuperior("vic"))
                                .usable(isReady())));

        add(cards, EquipmentActionWave14Factories.local1111("101117"));

        add(cards, CardBuilder.create("101118")
                                        .name("Lock")
                                        .type("Action")
                                        .disciplines("def")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(imbuedWith("def"))
                                                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101119")
                                        .name("Loki's Gift")
                                        .type("Action")
                                        .disciplines("pro")
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("pro"))
                                                        .usable(isReadyAndUnlocked()))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("pro"))
                                                        .usable(isReadyAndUnlocked())));
    }

    /**
     * Registers part 5 of LibraryCardsItoL (17 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart5(Map<String, Card> cards) {
        add(cards, MasterWave12Factories.londonEveningStar("101120"));

        add(cards, CardBuilder.create("101121")
                                        .name("Loner")
                                        .type("Master")
                                        .archetype()
                                        .gameAction(StandardGameActions.archetypeMaster(false, false, false)));

        add(cards, CardBuilder.create("101122")
                        .name("Loose Cannon")
                        .type("Action Modifier")
                        .sect(Sect.ANARCH)
                        .disciplines("dem tha vic")
                        .bloodCost(1)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireWith("dem"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReady(), canPayBlood(1))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier()
                                .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))
                                .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101123")
                                        .name("Lord of Serenity")
                                        .type("Action")
                                        .disciplines("obe for")
                                        .bloodCost(3)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("for"))
                                                        .usable(readyWithBlood(3)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("obe"))
                                                        .usable(readyWithBlood(3)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("obe"))
                                                        .usable(readyWithBlood(3))));

        add(cards, ActionCardFactories.loss("101124"));

        add(cards, CardBuilder.create("101125")
                        .name("Lost in Crowds")
                        .type("Action Modifier")
                        .disciplines("obf")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 1, "+1 stealth from Lost in Crowds"))
                                .assignable(vampireWith("obf"))
                                .usable(allOf(isReady(), canGainStealth())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .delta(Attributes.STEALTH, 2, "+2 stealth from Lost in Crowds"))
                                .assignable(vampireWithSuperior("obf"))
                                .usable(allOf(isReady(), canGainStealth()))));

        add(cards, ModifierReactionWave11Factories.lostInTranslation("101126"));

        add(cards, CardBuilder.create("102273")
                        .name("Loup")
                        .type("Action Modifier")
                        .clan("Toreador")
                        .actionModifier(LibraryActionModifiers.globalClanStealth("Toreador", 1))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .modifier(ActionEffectDefinition.modifier()
                                        .onAttach(StandardGameActions::applyLoup))
                                .assignable(vampireOfClan("Toreador"))
                                .usable(allOf(
                                        isReady(),
                                        (game, subject) -> game != null
                                                && !game.view().optionalBoolean(Attributes.LOUP_PLAYED_THIS_TURN, false)))));

        add(cards, MasterWave12Factories.theLouvreParis("101127"));

        add(cards, CombatWave9Factories.lovingAgony("101128"));

        add(cards, CardBuilder.create("101129")
                                        .name("Loyal Street Gang")
                                        .type("Ally")
                                        .life(2)
                                        .strength(1)
                                        .bleed(0)
                                        .clan("Brujah")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action(StandardGameActions.recruitAllyActionDefinition(0, 1, false))
                                                        .assignable(vampireOfClan("Brujah"))
                                                        .usable(readyWithPool(1))
                                                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, ModifierReactionWave18Factories.loyalist("101130"));

        add(cards, CardBuilder.create("101131")
                        .name("Lucky Blow")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.handOrMeleeWeaponBonusStrike("101131:strike", 1))
                                .delayReplacementAfterCombat()
                                .argument(LibraryCombatHelpers.optionalMeleeWeaponArgument())
                                .assignable(isMinion())
                                .usable(inCombatRange(CombatRange.CLOSE))
                                .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101132")
                                        .name("Lunatic Eruption")
                                        .type("Action")
                                        .disciplines("dem")
                                        .bloodCost(2)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWith("dem"))
                                                        .usable(readyWithBlood(2)))
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .action()
                                                        .assignable(vampireWithSuperior("dem"))
                                                        .usable(readyWithBlood(2))));

        add(cards, CardBuilder.create("101133")
                                        .name("Lupine Assault")
                                        .type("Master")
                                        .poolCost(1)
                                        .gameAction(GameActionDefinitionBuilder.create()
                                                        .master()
                                                        .usable(canPayPool(1))));

        add(cards, EquipmentActionWave14Factories.lureOfTheSerpent("101134"));

        add(cards, CardBuilder.create("101135")
                        .name("Lyndhurst Estate, New York")
                        .type("Equipment")
                        .bloodCost(3)
                        .gameAction(GameActionDefinitionBuilder.create()
                                .action()
                                .assignable(isVampire())
                                .usable(readyWithBlood(3))));
    }
}
