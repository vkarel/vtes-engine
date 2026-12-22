package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.View;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Combat library card registrations (59 cards, alphabetical).
 */
public final class CombatCardsAtoB {

    private CombatCardsAtoB() {
    }

    /**
     * Registers part 1 of CombatCardsAtoB (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, abandoningTheFlesh("100005"));

        add(cards, absorbTheMind("100013"));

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
                                .strikeDefinition(StrikeDefinition.builder("100020:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build())
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .filter(combat::canGainLimitedAdditionalStrike)
                                        .ifPresent(combat::addLimitedAdditionalStrike)))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(canPayBlood(1), canGainAdditionalStrike()))));

        add(cards, adaptability("100021"));

        add(cards, ahrimansDemesne("100027"));

        add(cards, CardBuilder.create("100029")
                .name("Aid from Bats")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100029:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.DETERMINE_RANGE,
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
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.CHOOSE_STRIKES)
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

        add(cards, alphaGlint("100040"));

        add(cards, CardBuilder.create("100043")
                .name("Amaranth")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100043:amaranth")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(diablerist -> {
                                    View victim = game.getView(combat.opposingMinionId(diablerist.id()));
                                    StandardGameActions.performCombatDiablerie(game, combat, diablerist, victim);
                                })))
                        .assignable(allOf(isVampire(), not(isAlly())))
                        .usable(allOf(
                                isVampire(),
                                not(isBloodCursed()),
                                notLeavingReadyRegion(),
                                opposingMinionGoingToTorpor(),
                                LibraryCombatHelpers::isOpposingCombatantVampire,
                                CombatShard1StubHelpers::opposingHasNoHostageCounters,
                                (game, subject) -> subject != null
                                        && net.vekn.vtes.effects.ActionModifier.actionDefinitionProhibitionReason(
                                        game, subject, StandardGameActions.DIABLERIE).isEmpty()))));

        add(cards, amria("100047"));

        add(cards, anestheticTouch("100066"));

        add(cards, CardBuilder.create("102349")
                .name("Angel's Gift")
                .type("Combat")
                .clan("Salubri")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102349:equip")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a melee weapon from your hand to equip")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> CombatShard1StubHelpers.eligibleAngelsGiftHandMeleeWeapons(
                                                av.game(), av.subject().orElse(null), av.providerId().orElse(null))
                                        .stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfClan(Clan.SALUBRI))
                        .usable(allOf(
                                notPlayedCombatCardInRound("102349"),
                                (game, subject) -> !CombatShard1StubHelpers.eligibleAngelsGiftHandMeleeWeapons(
                                        game, subject, null).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate(CombatShard1StubHelpers::resolveAngelsGiftEquip))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102349:maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireOfClan(Clan.SALUBRI))
                        .usable(notPlayedCombatCardInRound("102349"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102350")
                .name("Anticipation")
                .type("Combat")
                .clan("Salubri")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect("102350:inf", 2, 2, false, null))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(allOf(vampireWith("aus"), hasClan(Clan.SALUBRI)))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(allOf(vampireWithSuperior("aus"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(
                                isReady(),
                                hasRawBlood(1),
                                (game, subject) -> CombatCardHelpers.currentOpposingGameAction(game, subject)
                                        .filter(ga -> ga.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent()
                                                || ga.provider().map(p -> p.type() == EntityType.CARD).orElse(false))
                                        .filter(ga -> ga.definition().combatEffectDefinition()
                                                .flatMap(CombatEffectDefinition::strikeDefinition)
                                                .isPresent())
                                        .isPresent()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                            av.cancelParent();
                        })));

        add(cards, apparition("100076"));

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

        add(cards, armorOfCainesFury("100087"));

        add(cards, armorOfVitality("100089"));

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
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                        combat.addLimitedAdditionalStrike(subject.id());
                                    }
                                })))
                        .assignable(vampireWithSuperior("obl"))));

        add(cards, armsOfTheAbyss("100091"));

        add(cards, ashesToAshes("100105"));

        add(cards, auraReading("100113"));

        add(cards, autonomicMastery("100117"));

        add(cards, baalsBloodyTalons("100121"));

        add(cards, backflip("100123"));

        add(cards, backstab("100124"));

        add(cards, backstep("100125"));

        add(cards, basilisksTouch("100138"));

        add(cards, CardBuilder.create("100145")
                .name("Bear's Skin")
                .type("Combat")
                .disciplines("ani pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Bear's Skin")
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithAll("ani", "pro"))
                        .usable(notPlayedCombatCardInCombat("100145")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Bear's Skin")
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                        .build()))
                        .assignable(vampireWithAllSuperior("ani", "pro"))
                        .usable(notPlayedCombatCardInCombat("100145"))));

        add(cards, CardBuilder.create("100149")
                .name("Behind You!")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100149:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("obf"))
                        .usable(inCombatRound(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.dodgeStrikeEffect("100149:sup"))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(inCombatRound(1))));

        add(cards, bestialVengeance("100153"));

        add(cards, theBlackBeast("100164"));

        add(cards, blessedBlade("100180"));

        add(cards, blessingOfDurgaSyn("100183"));

        add(cards, blight("100187"));

        add(cards, bliss("100189"));

        add(cards, blissfulAgony("100190"));
    }

    /**
     * Registers part 2 of CombatCardsAtoB (24 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, bloodAgony("100192"));

        add(cards, CardBuilder.create("100201")
                .name("Blood Fury")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100201:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(CombatShard1StubHelpers.weaponSuppressingHandStrike(
                                        "100201:inf", "100201", 1)))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100201:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(CombatShard1StubHelpers.weaponSuppressingHandStrike(
                                        "100201:sup", "100201", 2)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))));

        add(cards, bloodOfAcid("100203"));

        add(cards, bloodOfTheCobra("100205"));

        add(cards, CardBuilder.create("100208")
                .name("Blood Rage")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100208:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(CombatShard1StubHelpers.weaponSuppressingHandStrike(
                                        "100208:inf", "100208", 0)))
                        .assignable(vampireWith("tha"))
                        .usable(inCombatRange(CombatRange.CLOSE)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100208:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(CombatShard1StubHelpers.weaponSuppressingHandStrike(
                                        "100208:sup", "100208", 1)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(inCombatRange(CombatRange.CLOSE))));

        add(cards, bloodSweat("100211"));

        add(cards, bloodToWater("100214"));

        add(cards, bloodform("100219"));

        add(cards, CardBuilder.create("100227")
                .name("Blur")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(1)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    combat.addLimitedAdditionalStrike(subject.id());
                                })))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(canPayBlood(1), canGainLimitedAdditionalStrike())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(2)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    combat.addLimitedAdditionalStrikes(subject.id(), 2);
                                })))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(canPayBlood(1), canGainLimitedAdditionalStrike()))));

        add(cards, CardBuilder.create("100228")
                .name("Body Arsenal")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(2)
                .combatEffect(CombatEffectDefinition.builder("100228:agg")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE)
                        .aggravatedHandDamage(true))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100228:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .aggravatedHandDamage(true))
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100228:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Body Arsenal")
                                .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(subId -> {
                                    CombatEffectView.builder(game)
                                            .combatId(combat.id())
                                            .definitionId("100228:agg")
                                            .duration(CombatEffectDuration.ROUND)
                                            .usesRemaining(-1)
                                            .index(combat.nextEffectSequence())
                                            .subjectId(subId)
                                            .build();
                                    combat.reconcile();
                                })))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(2))));

        add(cards, CardBuilder.create("100230")
                .name("Body Flare")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "100230:inf",
                                        StrikeKind.SPECIAL,
                                        2,
                                        DamageType.AGGRAVATED,
                                        Set.of(CombatRange.CLOSE),
                                        false)))
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "100230:sup",
                                        StrikeKind.SPECIAL,
                                        2,
                                        DamageType.AGGRAVATED,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(2))));

        add(cards, bodyOfSun("100231"));

        add(cards, bollix("100232"));

        add(cards, bondWithTheMountain("100235"));

        add(cards, CardBuilder.create("100237")
                .name("Bone Spur")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100237:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .aggravatedHandDamage(true))
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100237:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .aggravatedHandDamage(true))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, bonecraft("100238"));

        add(cards, botchedMove("100241"));

        add(cards, CardBuilder.create("100244")
                .name("Boxed In")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100244:press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .delayReplacementAfterCombat()
                        .assignable(isMinion())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100250")
                .name("Breath of the Dragon")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.breathOfTheDragonEffect("100250:inf", 1))
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.breathOfTheDragonEffect("100250:sup", 2))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(1))));

        add(cards, brickByBrick("100252"));

        add(cards, brothersBlood("100257"));

        add(cards, bruteForce("100264"));

        add(cards, CardBuilder.create("100271")
                .name("Burning Wrath")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100271:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100271:inf", 1, DamageType.AGGRAVATED, false, false, false)))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(canPayBlood(3), inCombatRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100271:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100271:sup", 2, DamageType.AGGRAVATED, false, false, false)))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(canPayBlood(3), inCombatRange(CombatRange.CLOSE)))));

        add(cards, burstOfSunlight("100273"));
    }

    private static final String COMBAT_REACT_TYPE = "Combat / Reaction";

    /**
     * Builds {@code Abandoning the Flesh} ({@code 100005}): {@code [dem]} Combat / Reaction —
     * only usable if this vampire would be burned (usable in torpor, not Blood Hunt); instead
     * remove this vampire from the game (diablerie, if any, is canceled) and put this card in
     * play (max 1 per Methuselah). Lock during a bleed action to give an acting vampire with
     * {@code [dem]} +1 bleed.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder abandoningTheFlesh(String id) {
        BiPredicate<Game, View> notAlreadyControlling = (game, subject) -> subject != null
                && !CombatShard1StubHelpers.controlsAbandoningTheFlesh(game, subject.controllerId());
        return CardBuilder.create(id)
                .name("Abandoning the Flesh")
                .type("Combat / Reaction")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Abandoning the Flesh (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(vamp -> {
                                    UUID ctrlId = vamp.controllerId();
                                    combat.removePendingRegionChange(vamp.id());
                                    CombatShard1StubHelpers.removeVampireFromGame(game, vamp);
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(card -> CombatShard1StubHelpers.putAbandoningTheFleshInPlay(
                                                    game, ctrlId, card));
                                })))
                        .assignable(vampireWith("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(notAlreadyControlling, (game, subject) -> subject != null
                                && game.view().currentReferendum().isEmpty()
                                && game.view().currentCombat()
                                .map(c -> c.isBeingBurned(subject.id()))
                                .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat_amaranth_cancel")
                        .name("Abandoning the Flesh (Cancel Combat Diablerie)")
                        .combat()
                        .anyCancelSubject()
                        .assignable(vampireWith("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(notAlreadyControlling, CombatShard1StubHelpers::isBeingAmaranthanedInCancelWindow))
                        .evaluate((game, av) -> av.subject().ifPresent(vamp -> {
                            UUID ctrlId = vamp.controllerId();
                            av.cancelParent();
                            game.view().currentCombat().ifPresent(c -> c.removePendingRegionChange(vamp.id()));
                            CombatShard1StubHelpers.removeVampireFromGame(game, vamp);
                            av.provider().ifPresent(card -> CombatShard1StubHelpers.putAbandoningTheFleshInPlay(
                                    game, ctrlId, card));
                        })))
                .gameAction(GameActionDefinitionBuilder.create(id + ":reaction")
                        .name("Abandoning the Flesh (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.set(Attributes.DIABLERIE_CANCELED, true);
                                    eff.subject().ifPresent(vamp -> {
                                        UUID ctrlId = vamp.controllerId();
                                        CombatShard1StubHelpers.removeVampireFromGame(game, vamp);
                                        eff.optionalId(Attributes.SOURCE_CARD)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(card -> CombatShard1StubHelpers.putAbandoningTheFleshInPlay(
                                                        game, ctrlId, card));
                                    });
                                }))
                        .assignable(vampireWith("dem"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(notAlreadyControlling, CombatCardHelpers::isBeingDiablerizedInAction)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Abandoning the Flesh: Lock for +1 Bleed")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Abandoning the Flesh"))
                        .assignable(vampireWith("dem"))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && subject != null
                                && isBleedAction().test(game, subject)
                                && isActingMinion().test(game, subject))
                        .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.LOCKED, true))));
    }

    /**
     * Builds {@code Absorb the Mind} ({@code 100013}): {@code [dom]} Strike: dodge;
     * {@code [myt]} Strike: ranged, steal 1 blood; {@code [MYT]} Strike: ranged, steal 1 blood
     * and steal 1 master: Discipline card from opposing vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder absorbTheMind(String id) {
        return CombatCardHelpers.combatCard(id, "Absorb the Mind", "myt dom", null, 0, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.dodgeEffect(id + ":dom", CombatCardHelpers.BOTH_RANGES), "dom", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(stealBloodStrike(id + ":myt", 1, false), "myt", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(stealBloodStrike(id + ":MYT", 1, true), "myt", true, 0, null)
                        .argument(CombatShard1StubHelpers.absorbTheMindDisciplineArgument()));
    }

    /**
     * Builds {@code Adaptability} ({@code 100021}): cost 1; {@code [pro]} treat opposing strike's
     * aggravated damage as normal; {@code [PRO]} prevent all aggravated damage from opposing strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder adaptability(String id) {
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                        CombatStep.BEFORE_STRIKES, CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                .treatStrikeAggravatedAsNormal(true);
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(DamagePreventionSpec.builder("prevent_agg")
                        .amount(Integer.MAX_VALUE)
                        .allowedTypes(DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return CombatCardHelpers.combatCard(id, "Adaptability", "pro", 1)
                .gameAction(CombatCardHelpers.discOption(inf, "pro", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(sup, "pro", true, 1,
                        hasPendingDamageFromSource(DamageSourceKind.MINION, DamageType.AGGRAVATED)));
    }

    /**
     * Builds {@code Ahriman's Demesne} ({@code 100027}): cost 2, long range, not first round;
     * {@code [obt]} 1R aggravated; {@code [OBT]} 1R aggravated and if opposing vampire would go to
     * torpor during resolution of this strike, burn them instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ahrimansDemesne(String id) {
        BiPredicate<Game, View> cond = allOf(CombatCardHelpers.atRange(CombatRange.LONG), CombatCardHelpers.roundAtLeast(2));
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.LONG_ONLY)
                        .fixedDamage(1)
                        .damageType(DamageType.AGGRAVATED)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(oppId)
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(id)
                                    .damageType(DamageType.AGGRAVATED)
                                    .initialAmount(1)
                                    .burnsIfSentToTorpor(true)
                                    .build());
                        })
                        .build());
        return CombatCardHelpers.combatCard_Wave9(id, "Ahriman's Demesne", "obt", 2)
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.fixedStrikeEffect(id + ":inf", 1, DamageType.AGGRAVATED, CombatCardHelpers.LONG_ONLY, false, false, false),
                        "obt", false, 2, cond))
                .gameAction(LibraryCardSupport.discOption(sup, "obt", true, 2, cond));
    }

    /**
     * Builds {@code Alpha Glint} ({@code 100040}): cost 1, not usable vs ally or older vampire;
     * {@code [ani][for]} Strike: combat ends; {@code [ANI][FOR]} before range: combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder alphaGlint(String id) {
        BiPredicate<Game, View> validOpponent = CombatShard1StubHelpers::notOpposingAllyOrOlderVampire;
        return CombatCardHelpers.combatCard_Wave9(id, "Alpha Glint", "ani for", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.sceEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES, false))
                        .assignable(allOf(vampireWith("ani"), vampireWith("for")))
                        .usable(allOf(canPayBlood(1), validOpponent)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> combat.endCombatViaEndOfRound()))
                        .assignable(allOf(vampireWithSuperior("ani"), vampireWithSuperior("for")))
                        .usable(allOf(canPayBlood(1), validOpponent)));
    }

    /**
     * Builds {@code Amria} ({@code 100047}): {@code [chi]} maneuver to long; {@code [CHI]} dodge + press to end.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder amria(String id) {
        return CombatCardHelpers.combatCard(id, "Amria", "chi", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.maneuverEffect(id + ":inf", CombatRangeDirection.LONG), "chi", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":sup", CombatCardHelpers.BOTH_RANGES, false, PressDirection.END, false), "chi", true, 0, null));
    }

    private static CombatEffectDefinition.Builder anestheticHandStrike(String id, boolean firstStrike) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .endCombatAfterStrike(true)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.HAND_STRIKE)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .bonusDamage(0)
                        .damageType(DamageType.NORMAL)
                        .firstStrike(firstStrike)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            int total = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()));
                            if (total > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(total)
                                        .fromHandStrike(true)
                                        .build());
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code Anesthetic Touch} ({@code 100066}): close range; {@code [aus]} Strike: dodge;
     * {@code [obe]} hand strike and combat ends immediately after strike resolution;
     * {@code [OBE]} as {@code [obe]} with first strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder anestheticTouch(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Anesthetic Touch", "obe aus", 0)
                .gameAction(LibraryCardSupport.discOption(
                        dodgeEffect(id + ":aus", CombatCardHelpers.CLOSE_ONLY),
                        "aus", false, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(
                        anestheticHandStrike(id + ":obe", false),
                        "obe", false, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(
                        anestheticHandStrike(id + ":sup", true),
                        "obe", true, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Apparition} ({@code 100076}): cost 1, do not replace until after combat;
     * {@code [chi]} prevent 1 damage each round this combat; {@code [CHI]} prevent 2 each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder apparition(String id) {
        return CombatCardHelpers.combatCard(id, "Apparition", "chi", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.perRoundPreventEffect(id + ":inf", 1, false), "chi", false, 1, null)
                        .delayReplacementAfterCombat())
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.perRoundPreventEffect(id + ":sup", 2, false), "chi", true, 1, null)
                        .delayReplacementAfterCombat());
    }

    /**
     * Builds {@code Armor of Caine's Fury} ({@code 100087}): cost 1; {@code [pre]} prevent 1 damage;
     * {@code [val]} before range, prevent 1 from opposing strikes each round + block/cancel frenzy;
     * {@code [VAL]} as {@code [val]} with 2 prevention per round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder armorOfCainesFury(String id) {
        return CombatCardHelpers.combatCard(id, "Armor of Caine's Fury", "val pre", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.preventEffect(id + ":pre", 1, true, false), "pre", false, 1, hasPendingDamage()))
                .gameAction(CombatCardHelpers.discOption(frenzyShieldEffect(id + ":val", 1), "val", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(frenzyShieldEffect(id + ":sup", 2), "val", true, 1, null));
    }

    /**
     * Builds {@code Armor of Vitality} ({@code 100089}): cost 1; {@code [for]} prevent 3 damage;
     * {@code [FOR]} prevent 3 damage and destroy the opposing melee weapon if any damage came from it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder armorOfVitality(String id) {
        CombatEffectDefinition.Builder sup = CombatCardHelpers.preventEffect(id + ":sup", 3, true, false)
                .onPreventedPacket(CombatShard1StubHelpers::burnPreventedMeleeWeapon);
        return CombatCardHelpers.combatCard(id, "Armor of Vitality", "for", 1)
                .gameAction(CombatCardHelpers.discOption(
                        CombatCardHelpers.preventEffect(id + ":inf", 3, true, false),
                        "for", false, 1, hasPendingFortitudePreventableDamage()))
                .gameAction(CombatCardHelpers.discOption(
                        sup, "for", true, 1, hasPendingFortitudePreventableDamage()));
    }

    /**
     * Builds {@code Arms of the Abyss} ({@code 100091}): {@code [obt]} dodge; {@code [OBT]} dodge + 1 limited additional strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder armsOfTheAbyss(String id) {
        return CombatCardHelpers.combatCard(id, "Arms of the Abyss", "obt", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES, false, null, false), "obt", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":sup", CombatCardHelpers.BOTH_RANGES, false, null, true), "obt", true, 0, null));
    }

    /**
     * Builds {@code Ashes to Ashes} ({@code 100105}): {@code [for]} usable by a vampire being
     * burned — sent to torpor instead; {@code [thn]} prevent all damage, unlock, and go to torpor
     * (ending combat); {@code [THN]} as {@code [thn]} and gain 2 blood from the blood bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ashesToAshes(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Ashes to Ashes", "thn for", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subj -> {
                                    // [ANK 20170412]: Allies cannot go to torpor and remain burned.
                                    if (!isAlly().test(game, subj)) {
                                        combat.removePendingRegionChange(subj.id());
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                subj.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                    }
                                })))
                        .assignable(vampireWith("for"))
                        .usable((game, subject) -> game.view().currentReferendum().isEmpty()
                                && game.view().currentCombat()
                                .map(c -> c.isBeingBurned(subject.id()))
                                .orElse(false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(ashesToAshesThnEffect(id + ":thn", 0))
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), hasPendingDamage())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(ashesToAshesThnEffect(id + ":THN", 2))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), hasPendingDamage())))
                .gameAction(GameActionDefinitionBuilder.create(id + ":for_amaranth_cancel")
                        .name("Ashes to Ashes (Cancel Combat Diablerie)")
                        .combat()
                        .anyCancelSubject()
                        .assignable(vampireWith("for"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(CombatShard1StubHelpers::isBeingAmaranthanedInCancelWindow)
                        .evaluate((game, av) -> av.cancelParent()));
    }

    private static CombatEffectDefinition ashesToAshesThnEffect(String defId, int bonusBlood) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    View vamp = game.getView(sid);
                    vamp.set(Attributes.LOCKED, false);
                    if (bonusBlood > 0) {
                        StandardGameActions.gainBloodCapped(vamp, bonusBlood);
                    }
                    combat.recordPendingRegionChange(new PendingRegionChange(
                            sid, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    combat.setPressContinues(false);
                    for (DamagePacket p : combat.pendingDamagePackets()) {
                        if (sid.equals(p.targetMinionId()) && p.remaining() > 0 && !p.unpreventable()) {
                            combat.applyExternalPrevention(p.packetId(), p.remaining());
                        }
                    }
                }))
                .build();
    }

    /**
     * Builds {@code Aura Reading} ({@code 100113}): before range is chosen; {@code [aus]}
     * opposing minion's controller plays with an open hand for the remainder of combat;
     * {@code [AUS]} +2 hand size for the remainder of combat (once per combat at superior).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder auraReading(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Aura Reading", "aus", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aus")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppCtrl = combat.controllerOf(combat.opposingMinionId(sid));
                                    combat.markHandOpenForPlayer(oppCtrl);
                                })))
                        .assignable(vampireWith("aus"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":AUS")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id + ":sup");
                                    combat.addCombatHandSizeBonus(combat.controllerOf(sid), 2);
                                })))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat(id),
                                CombatCardHelpers.oncePerCombat(id + ":sup"))));
    }

    /**
     * Builds {@code Autonomic Mastery} ({@code 100117}): close range only; {@code [dom]} Strike:
     * burn opposing non-wraith ally or non-wraith retainer on opposing minion; {@code [DOM]}
     * Strike: hand strike (0 damage), combat ends immediately after strike resolves unless dodged
     * (vs non-wraith ally or younger vampire).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder autonomicMastery(String id) {
        BiPredicate<Game, View> vsNonWraithAllyOrRetainer = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isNonWraithAlly(game, opp) || !nonWraithRetainers(opp).isEmpty())
                .orElse(false);
        BiPredicate<Game, View> vsNonWraithAllyOrYounger = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isNonWraithAlly(game, opp)
                        || (isVampire().test(game, opp) && CombatCardHelpers.capacityOf(opp) < CombatCardHelpers.capacityOf(subject)))
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "Autonomic Mastery", "dom", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":inf_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            UUID oppId = combat.opposingMinionId(striker.id());
                                            View opp = game.getView(oppId);
                                            UUID chosenId = source != null
                                                    ? source.optionalId(Attributes.TARGET_CARD).orElse(null)
                                                    : null;
                                            if (chosenId != null && chosenId.equals(oppId) && isNonWraithAlly(game, opp)) {
                                                combat.recordPendingRegionChange(
                                                        new PendingRegionChange(opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                                return;
                                            }
                                            if (chosenId != null && game.hasView(chosenId)) {
                                                View ret = game.getView(chosenId);
                                                if (ret.isInPlay() && !ret.isContested()
                                                        && oppId.equals(ret.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                                        && CombatCardHelpers.isRetainerView(ret)
                                                        && !CombatCardHelpers.isSubtype(ret, "Wraith")) {
                                                    StandardGameActions.burnPermanentToAshHeap(game, ret);
                                                    return;
                                                }
                                            }
                                            if (isNonWraithAlly(game, opp)) {
                                                combat.recordPendingRegionChange(
                                                        new PendingRegionChange(opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                            } else {
                                                nonWraithRetainers(opp).stream().findFirst()
                                                        .ifPresent(r -> StandardGameActions.burnPermanentToAshHeap(game, r));
                                            }
                                        })
                                        .build()))
                        .argument(CombatShard1StubHelpers.autonomicMasteryTargetArgument())
                        .assignable(vampireWith("dom"))
                        .usable(allOf(CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE), vsNonWraithAllyOrRetainer)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_strike", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .fixedDamage(0)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                combat.markEndCombatAfterStrikeResolved();
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE), vsNonWraithAllyOrYounger)));
    }

    /**
     * Builds {@code Baal's Bloody Talons} ({@code 100121}): 1 blood; before resolution of a
     * melee weapon's strike; {@code [qui]} weapon's strikes inflict aggravated damage this round
     * and burn the weapon at end of round; {@code [QUI]} as above, and +1 aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder baalsBloodyTalons(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Baal's Bloody Talons", "qui", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(baalsBloodyTalonsEffect(id + ":qui", 0))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), canPayBlood(1),
                                CombatShard1StubHelpers::hasDeclaredMeleeWeaponStrike)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(baalsBloodyTalonsEffect(id + ":QUI", 1))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1),
                                CombatShard1StubHelpers::hasDeclaredMeleeWeaponStrike)));
    }

    private static CombatEffectDefinition baalsBloodyTalonsEffect(String defId, int bonusDamage) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.RESOLVE_STRIKES)
                .aggravatedMeleeWeapon(true)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    if (bonusDamage > 0) {
                        eff.set(Attributes.COUNTERS, bonusDamage);
                    }
                    combat.declaredStrike(sid)
                            .flatMap(DeclaredStrike::optionalWeaponCardId)
                            .ifPresent(wid -> eff.set(Attributes.TARGET_CARD, wid));
                }))
                .onRoundEnd((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                        .flatMap(wid -> LibraryCardSupport.findView(game, wid))
                        .filter(w -> w.isInPlay() && !w.isContested())
                        .ifPresent(w -> StandardGameActions.burnPermanentToAshHeap(game, w)))
                .build();
    }

    /**
     * Builds {@code Backflip} ({@code 100123}): long range only; dodge with optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder backflip(String id) {
        return CombatCardHelpers.combatCard(id, "Backflip", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.dodgeEffect(id + ":dodge", CombatCardHelpers.LONG_ONLY, false, PressDirection.EITHER, false))
                        .assignable(isMinion())
                        .usable(CombatCardHelpers.atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Backstab} ({@code 100124}): cost 2, blocking vampire only, first round only;
     * {@code [cel]} first strike on initial strike this round; {@code [CEL]} as above with 1
     * limited additional strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder backstab(String id) {
        BiPredicate<Game, View> blockerRound1 = allOf(CombatCardHelpers.isBlockingCombatant(), CombatCardHelpers.isCombatRound_Wave9(1));
        return CombatCardHelpers.combatCard_Wave9(id, "Backstab", "cel", 2)
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY),
                        "cel", false, 2, blockerRound1))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .filter(combat::canGainLimitedAdditionalStrike)
                                        .ifPresent(combat::addLimitedAdditionalStrike)),
                        "cel", true, 2, blockerRound1));
    }

    /**
     * Builds {@code Backstep} ({@code 100125}): maneuver to long range; if opposing minion's
     * strike successfully inflicts damage on this minion this round, opposing minion gets 1
     * optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder backstep(String id) {
        String oppPressId = id + ":opp_press";
        return CombatCardHelpers.combatCard(id, "Backstep", null, null, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppPressId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder(oppPressId)
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.LONG)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onPressStep((game, combat, eff) -> eff.subjectId().ifPresent(selfId -> {
                                    if (combat.opposingStrikeDamageThisRound(selfId) > 0) {
                                        CombatCardHelpers.attachCombatSubEffect(game, combat, oppPressId, CombatEffectDuration.ROUND,
                                                combat.opposingMinionId(selfId), 1);
                                    }
                                })))
                        .assignable(isMinion()));
    }

    private static CombatEffectDefinition.Builder basiliskMytEffect(String defId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onDamageInflicted((game, combat, eff, victimId, totalDamage, opposingStrikeDamage, fromHandStrike) -> {
                    UUID selfId = eff.subjectId().orElse(null);
                    if (selfId == null || !fromHandStrike || totalDamage <= 0) {
                        return;
                    }
                    UUID oppId = combat.opposingMinionId(selfId);
                    if (!oppId.equals(victimId)) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (isAlly().test(game, opp)) {
                        combat.recordPendingRegionChange(
                                new PendingRegionChange(oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                    } else if (isVampire().test(game, opp)) {
                        if (superior) {
                            CombatCardHelpers.burnUpToBlood(opp, 1);
                        }
                        combat.recordPendingRegionChange(
                                new PendingRegionChange(oppId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    }
                });
    }

    /**
     * Builds {@code Basilisk's Touch} ({@code 100138}): 2 blood, before range vs ally or younger
     * vampire; {@code [pot]} +1 strength for remainder of combat; {@code [myt]} if hand strike
     * inflicts damage this round, send opposing vampire to torpor or burn opposing ally;
     * {@code [MYT]} as {@code [myt]} and opposing vampire burns 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder basilisksTouch(String id) {
        BiPredicate<Game, View> vsAllyOrYounger = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp)
                        || (isVampire().test(game, opp) && CombatCardHelpers.capacityOf(opp) < CombatCardHelpers.capacityOf(subject)))
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "Basilisk's Touch", "myt pot", null, 2, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":pot")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "Basilisk's Touch (+1 strength)"),
                        "pot", false, 2, vsAllyOrYounger))
                .gameAction(CombatCardHelpers.discOption_Wave15(basiliskMytEffect(id + ":myt", false), "myt", false, 2, vsAllyOrYounger))
                .gameAction(CombatCardHelpers.discOption_Wave15(basiliskMytEffect(id + ":MYT", true), "myt", true, 2, vsAllyOrYounger));
    }

    /**
     * Builds {@code Bestial Vengeance} ({@code 100153}): Laibon; before range; choose a retainer
     * on this Laibon; immune to frenzy cards this combat and opposing minion takes 1 ({@code [ani]})
     * or 2 ({@code [ANI]}) damage during strike resolution if retainer is ready (once/combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bestialVengeance(String id) {
        BiPredicate<Game, View> hasRetainer = (game, subject) -> !CombatShard1StubHelpers.uncontestedRetainersOn(subject).isEmpty();
        return CombatCardHelpers.combatCard_Wave19(id, "Bestial Vengeance", "ani", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(bestialVengeanceEffect(id + ":ani", id, 1))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.LAIBON)))
                        .usable(allOf(isReady(), hasRetainer, notPlayedCombatCardInCombat(id)))
                        .argument(retainerOnSubjectArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(bestialVengeanceEffect(id + ":ANI", id, 2))
                        .assignable(allOf(vampireWithSuperior("ani"), hasSect(Sect.LAIBON)))
                        .usable(allOf(isReady(), hasRetainer, notPlayedCombatCardInCombat(id)))
                        .argument(retainerOnSubjectArg()));
    }

    private static CombatEffectDefinition bestialVengeanceEffect(String defId, String cardId, int dmg) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markCombatUsedAction(sid + ":" + cardId);
                    combat.blockFrenzyForMinion(sid);
                    combat.cancelFrenzyEffectsOn(sid);
                }))
                .onBeforeStrikeResolve((game, combat, eff) -> {
                    UUID sid = eff.subjectId().orElse(null);
                    if (sid == null) {
                        return;
                    }
                    boolean retainerReady = eff.optionalId(Attributes.TARGET_CARD)
                            .flatMap(rid -> LibraryCardSupport.findView(game, rid))
                            .map(v -> v.isInPlay() && !v.isContested())
                            .orElse(!CombatShard1StubHelpers.uncontestedRetainersOn(game.getView(sid)).isEmpty());
                    if (retainerReady) {
                        UUID oppId = combat.opposingMinionId(sid);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(oppId)
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(sid)
                                .sourceCardId(cardId)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(dmg)
                                .build());
                    }
                })
                .build();
    }

    /**
     * Builds {@code Blessed Blade} ({@code 100180}): {@code [val][REFLEX]} cancel a grapple card
     * played by the opposing minion; {@code [val]} melee weapon strike at +2 damage; {@code [VAL]}
     * melee weapon strike at +3 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blessedBlade(String id) {
        return CombatCardHelpers.combatCard(id, "Blessed Blade", "val", null, 0, false, true, false)
                .gameAction(CombatCardHelpers.cancelOpposingGrappleAction(vampireWith("val"), 0, null))
                .gameAction(CombatShard1StubHelpers.blessedBladeMeleeStrikeAction(id + ":inf", 2, vampireWith("val")))
                .gameAction(CombatShard1StubHelpers.blessedBladeMeleeStrikeAction(id + ":sup", 3, vampireWithSuperior("val")));
    }

    /**
     * Builds {@code Blessing of Durga Syn} ({@code 100183}): cost 2; {@code [chi]} Strike: steal
     * equipment; {@code [CHI]} as above with first strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blessingOfDurgaSyn(String id) {
        BiPredicate<Game, View> hasOppEquip = allOf(CombatCardHelpers.atRange(CombatRange.CLOSE), CombatCardHelpers.opposingHasEquipment());
        return CombatCardHelpers.combatCard_Wave9(id, "Blessing of Durga Syn", "chi", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(stealEquipmentStrikeEffect(id + ":inf", false))
                        .argument(CombatCardHelpers.opposingEquipmentArgument())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(canPayBlood(2), hasOppEquip)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(stealEquipmentStrikeEffect(id + ":sup", true))
                        .argument(CombatCardHelpers.opposingEquipmentArgument())
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(canPayBlood(2), hasOppEquip)));
    }

    /**
     * Builds {@code Blight} ({@code 100187}): before range, max 1/combat; {@code [nec]} opposing
     * minion gets -1 strength this combat; {@code [NEC]} also forbids opposing additional strikes
     * and presses to continue combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blight(String id) {
        String infOppId = id + ":inf_opp";
        String supOppId = id + ":sup_opp";
        return CombatCardHelpers.combatCard_Wave9(id, "Blight", "nec", 0)
                .combatEffect(CombatEffectDefinition.builder(infOppId)
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, -1, "Blight (-1 strength)"))
                .combatEffect(CombatEffectDefinition.builder(supOppId)
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, -1, "Blight (-1 strength)")
                        .additionalStrikesForbidden(true)
                        .pressToContinueForbidden(true))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                                    combat.markCombatUsedAction(s.id() + ":" + id);
                                    CombatCardHelpers.attachCombatSubEffect_Wave9(game, combat, infOppId, CombatEffectDuration.COMBAT,
                                            combat.opposingMinionId(s.id()), -1);
                                })),
                        "nec", false, 0, notPlayedCombatCardInCombat(id)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                                    combat.markCombatUsedAction(s.id() + ":" + id);
                                    CombatCardHelpers.attachCombatSubEffect_Wave9(game, combat, supOppId, CombatEffectDuration.COMBAT,
                                            combat.opposingMinionId(s.id()), -1);
                                })),
                        "nec", true, 0, notPlayedCombatCardInCombat(id)));
    }

    /**
     * Builds {@code Bliss} ({@code 100189}): {@code [dom][pre]} cancel a frenzy card as it is
     * played; {@code [DOM][PRE]} Combat strike: combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bliss(String id) {
        return CardBuilder.create(id)
                .name("Bliss")
                .type(COMBAT_REACT_TYPE)
                .disciplines("dom pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .anyCancelSubject()
                        .assignable(vampireWithAll("dom", "pre"))
                        .usable(CombatShard1StubHelpers::canPlayBlissCancel)
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            if (av.parent() != null) {
                                av.parent().set(Attributes.COST_STILL_PAID, true);
                            }
                            av.cancelParent();
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sce")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce_s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(LibraryCardSupport.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWithAllSuperior("dom", "pre"))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Blissful Agony} ({@code 100190}): 1 blood; {@code [ani]} hand strike at +1
     * damage; {@code [val]} close range before strikes: opposing minion takes 1 unpreventable
     * damage during strike resolution each round at close range (once/combat); {@code [VAL]}
     * strike: combat ends, choose another Methuselah's minion and opposing vampire enters combat
     * with it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder blissfulAgony(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Blissful Agony", "val ani", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ani")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(LibraryCardSupport.handStrikeDefinition(id + ":ani_s", id, 1))
                                .build())
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":val")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + id + ":val")))
                                .onStrikeResolve((game, combat, eff) -> {
                                    if (combat.range() != CombatRange.CLOSE) {
                                        return;
                                    }
                                    eff.subjectId().ifPresent(sid -> combat.addPendingDamagePacket(
                                            DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(sid))
                                                    .sourceKind(DamageSourceKind.CARD)
                                                    .sourceEntityId(sid)
                                                    .sourceCardId(id)
                                                    .damageType(DamageType.NORMAL)
                                                    .initialAmount(1)
                                                    .unpreventable(true)
                                                    .build()));
                                })
                                .build())
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE),
                                CombatCardHelpers.oncePerCombat(id + ":val"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":VAL")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":val_sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) ->
                                                CombatShard1StubHelpers.resolveBlissfulAgonySuperior(
                                                        game, combat, striker, source, opposing))
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                CombatCardHelpers.opposingIsVampire(),
                                (game, subject) -> !CombatShard1StubHelpers.blissfulAgonyTargetMinions(game, subject).isEmpty()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a ready minion controlled by another Methuselah to enter combat with the opposing vampire")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(1, 1)
                                .candidates(av -> CombatShard1StubHelpers.blissfulAgonyTargetMinions(
                                        av.game(), av.subject().orElse(null)))
                                .build()));
    }

    /**
     * Builds {@code Blood Agony} ({@code 100192}): 1 blood, round &ge; 2; {@code [qui]} next hand
     * or melee weapon strike is aggravated; {@code [QUI]} hand and melee weapon strikes are
     * aggravated this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodAgony(String id) {
        return CombatCardHelpers.combatCard(id, "Blood Agony", "qui", null, 1, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(bloodAgonyEffect(id + ":inf", 1),
                        "qui", false, 1, CombatCardHelpers.roundAtLeast_Wave15(2)))
                .gameAction(CombatCardHelpers.discOption_Wave15(bloodAgonyEffect(id + ":sup", -1),
                        "qui", true, 1, CombatCardHelpers.roundAtLeast_Wave15(2)));
    }

    private static CombatEffectDefinition.Builder bloodAgonyEffect(String defId, int initialUses) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                .initialUses(initialUses)
                .aggravatedHandDamage(true)
                .aggravatedMeleeWeapon(true);
    }

    /**
     * Builds {@code Blood of Acid} ({@code 100203}): 2 blood, close range before strikes, max
     * 1/round; {@code [vic]} opposing minion takes environmental damage equal to damage they
     * successfully inflict on this vampire this round; {@code [VIC]} aggravated.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodOfAcid(String id) {
        BiPredicate<Game, View> req = allOf(
                CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE),
                notPlayedCombatCardInRound(id));
        return CombatCardHelpers.combatCard(id, "Blood of Acid", "vic", null, 2, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(bloodOfAcidEffect(id + ":inf", id, DamageType.NORMAL), "vic", false, 2, req))
                .gameAction(CombatCardHelpers.discOption_Wave15(bloodOfAcidEffect(id + ":sup", id, DamageType.AGGRAVATED), "vic", true, 2, req));
    }

    private static CombatEffectDefinition.Builder bloodOfAcidEffect(String defId, String cardId, DamageType type) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_STRIKES)
                .onDamageInflicted((game, combat, eff, victimId, totalDamage, opposingStrikeDamage, fromHandStrike) -> {
                    UUID selfId = eff.subjectId().orElse(null);
                    if (selfId != null && selfId.equals(victimId) && opposingStrikeDamage > 0) {
                        UUID oppId = combat.opposingMinionId(selfId);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(oppId)
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(selfId)
                                .sourceCardId(cardId)
                                .damageType(type)
                                .initialAmount(opposingStrikeDamage)
                                .build());
                    }
                });
    }

    /**
     * Builds {@code Blood of the Cobra} ({@code 100205}): {@code [qui]} Strike: 1R damage;
     * {@code [QUI]} Strike: ranged — play a non-ranged Quietus strike card from hand as ranged
     * ({@code [RTR 20010711]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodOfTheCobra(String id) {
        return CombatCardHelpers.combatCard(id, "Blood of the Cobra", "qui", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.fixedRangedStrike(id + ":qui", id, 1, DamageType.NORMAL, false))
                        .assignable(vampireWith("qui"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":QUI")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach(CombatShard1StubHelpers::attachBloodOfTheCobraSuperior)
                                .strikeDefinition(StrikeDefinition.builder(id + ":QUI:s", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .resolver(CombatShard1StubHelpers::resolveBloodOfTheCobraSuperior)
                                        .build())
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a non-ranged Quietus strike card from your hand")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(1, 1)
                                .candidates(av -> CombatShard1StubHelpers.eligibleBloodOfTheCobraHandStrikes(
                                        av.game(), av.subject().orElse(null), av.providerId().orElse(null)))
                                .build())
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), (game, subject) ->
                                !CombatShard1StubHelpers.eligibleBloodOfTheCobraHandStrikes(game, subject, null).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Blood Sweat} ({@code 100211}): cost 1, long range only; {@code [qui]} 2R unpreventable;
     * {@code [QUI]} 3R unpreventable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodSweat(String id) {
        return CombatCardHelpers.combatCard(id, "Blood Sweat", "qui", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, true, false, null, false), "qui", false, 1, CombatCardHelpers.atRange(CombatRange.LONG)))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, true, false, null, false), "qui", true, 1, CombatCardHelpers.atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Blood to Water} ({@code 100214}): cost 2, close range before strike resolution,
     * not first round; {@code [tha]} burn opposing ally or opposing vampire burns 3 blood;
     * {@code [THA]} opposing vampire burns 5 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodToWater(String id) {
        BiPredicate<Game, View> baseCond = allOf(CombatCardHelpers.atRange(CombatRange.CLOSE), CombatCardHelpers.roundAtLeast(2));
        return CombatCardHelpers.combatCard_Wave9(id, "Blood to Water", "tha", 2)
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                                    View opp = game.getView(combat.opposingMinionId(subId));
                                    if (opp == null) {
                                        return;
                                    }
                                    if (isAlly().test(game, opp)) {
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    } else if (isVampire().test(game, opp)) {
                                        CombatCardHelpers.burnUpToBlood_Wave9(opp, 3);
                                    }
                                })),
                        "tha", false, 2, allOf(baseCond, CombatShard1StubHelpers::opposingIsAllyOrVampire)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                                    View opp = game.getView(combat.opposingMinionId(subId));
                                    if (opp != null && isVampire().test(game, opp)) {
                                        CombatCardHelpers.burnUpToBlood_Wave9(opp, 5);
                                    }
                                })),
                        "tha", true, 2, allOf(baseCond, CombatCardHelpers.opposingIsVampire())));
    }

    /**
     * Builds {@code Bloodform} ({@code 100219}): {@code [vic]} vs ally: Strike: combat ends;
     * {@code [VIC]} before range: this round immune to non-aggravated damage, cannot strike,
     * and 1 optional press to end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bloodform(String id) {
        return CombatCardHelpers.combatCard(id, "Bloodform", "vic", null, 0, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.sceEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES), "vic", false, 0, opposingIsAlly()))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .immuneToNonAggravatedDamage(true)
                                .forbidsStrike((game, combat, eff, striker, candidate) ->
                                        candidate.kind() != StrikeKind.NONE
                                                && eff.subjectId().map(striker.id()::equals).orElse(false)
                                                ? Optional.of("Bloodform [VIC] forbids striking this round")
                                                : Optional.empty())
                                .pressGrant(PressGrant.builder("press_end")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()),
                        "vic", true, 0, null));
    }

    /**
     * Builds {@code Body of Sun} ({@code 100231}): 4 blood; {@code [pro]} Strike: 3 aggravated at
     * close range or 1R aggravated at long range, same amount of aggravated damage to self and all
     * retainers on either combatant; {@code [PRO]} self takes no damage (retainers still do).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bodyOfSun(String id) {
        return CombatCardHelpers.combatCard(id, "Body of Sun", "pro", null, 4, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(bodyOfSunEffect(id + ":inf", id, true), "pro", false, 4, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(bodyOfSunEffect(id + ":sup", id, false), "pro", true, 4, null));
    }

    private static CombatEffectDefinition.Builder bodyOfSunEffect(String defId, String cardId, boolean damagesSelf) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .damageType(DamageType.AGGRAVATED)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            int dmg = combat.range() == CombatRange.CLOSE ? 3 : 1;
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            if (opposing.kind() != StrikeKind.DODGE) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(DamageType.AGGRAVATED)
                                        .initialAmount(dmg)
                                        .build());
                            }
                            if (damagesSelf) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(striker.id())
                                        .sourceKind(DamageSourceKind.CARD)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(DamageType.AGGRAVATED)
                                        .initialAmount(dmg)
                                        .build());
                            }
                            CombatShard1StubHelpers.queueBodyOfSunRetainerDamage(combat, striker, striker.id(), cardId, dmg);
                            CombatShard1StubHelpers.queueBodyOfSunRetainerDamage(combat, opp, striker.id(), cardId, dmg);
                        })
                        .build());
    }

    /**
     * Builds {@code Bollix} ({@code 100232}): requires Anarch; {@code [cel]} maneuver or press;
     * {@code [pre]} cancel aim/frenzy/grapple card played by opposing minion; {@code [tha]} hand
     * strike +1 damage (cannot be prevented by Fortitude) and opposing weapon strikes deal 0 damage
     * this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bollix(String id) {
        return CombatCardHelpers.combatCard(id, "Bollix", "cel pre tha", null, 0, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel_maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel_press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .cancelWindow()
                        .combat()
                        .evaluate((game, av) -> av.cancelParent())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("pre")))
                        .usable(allOf(isReady(), CombatShard1StubHelpers::isOpposingPlayingAimFrenzyOrGrapple)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":tha")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(CombatShard1StubHelpers.weaponSuppressingHandStrike(
                                        id + ":tha:s", id, 1))
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("tha")))
                        .usable(allOf(isReady(), CombatCardHelpers.atRange(CombatRange.CLOSE))));
    }

    /**
     * Builds {@code Bond with the Mountain} ({@code 100235}): cost 1; {@code [tha]} dodge + press;
     * {@code [vis]} S:CE + unlock both; {@code [VIS]} S:CE + unlock self.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bondWithTheMountain(String id) {
        return CombatCardHelpers.combatCard(id, "Bond with the Mountain", "vis tha", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":tha", CombatCardHelpers.BOTH_RANGES, false, PressDirection.EITHER, false), "tha", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":vis", false, true, true), "vis", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":sup", false, true, false), "vis", true, 1, null));
    }

    /**
     * Builds {@code Bonecraft} ({@code 100238}): 1 blood; {@code [vic]} strike: 1 damage and
     * attach to opposing minion (-1 strength; attached minion can burn as +1 stealth 2 blood
     * action); {@code [VIC]} as above, -2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bonecraft(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Bonecraft", "vic", null, 1, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -1, "Bonecraft (-1 strength)", Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -2, "Bonecraft (-2 strength)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(bonecraftStrikeEffect(id + ":vic", id, 1))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(bonecraftStrikeEffect(id + ":VIC", id, 2))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Bonecraft")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    StandardGameActions.payBlood(action.actingMinion(), 2);
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> LibraryCardSupport.findView(game, cid))
                                            .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(2)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && !provider.isContested()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    private static CombatEffectDefinition bonecraftStrikeEffect(String defId, String cardId, int penalty) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(oppId)
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(cardId)
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(1)
                                    .build());
                            View cardView = CombatCardHelpers.resolveCardFromStrikeSource(game, source);
                            if (cardView != null) {
                                combat.set(Attributes.PENDING_BONECRAFT_ATTACH,
                                        cardView.id() + ":" + oppId + ":" + penalty);
                            }
                        })
                        .build())
                .build();
    }

    /**
     * Builds {@code Botched Move} ({@code 100241}): once per combat, cancel window as opposing
     * minion plays a Discipline card -> reveals top 2 cards of opponent's library; if matching copy
     * revealed, cancels card, burns revealed copies, and deals 1 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder botchedMove(String id) {
        return CombatCardHelpers.combatCard(id, "Botched Move", null, null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .cancelWindow()
                        .combat()
                        .evaluate(CombatShard1StubHelpers::resolveBotchedMove)
                        .assignable(isMinion())
                        .usable(allOf(
                                isReady(),
                                notPlayedCombatCardInCombat(id),
                                CombatShard1StubHelpers::isOpposingPlayingDisciplineCombatCard)));
    }

    /**
     * Builds {@code Brick by Brick} ({@code 100252}): cost 1; {@code [tha]} maneuver;
     * {@code [vis]} 2R + 1 optional maneuver; {@code [VIS]} before range: set range for this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder brickByBrick(String id) {
        CombatEffectDefinition.Builder visEff = CombatEffectDefinition.builder(id + ":vis")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.CHOOSE_STRIKES)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .strikeDefinition(StrikeDefinition.builder(id + ":vis", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .fixedDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver(CombatCardHelpers.fixedDamageResolver(2, DamageType.NORMAL, false, false))
                        .build());
        BiPredicate<Game, View> rangeNotYetSet = (game, subject) -> game != null
                && game.view().currentCombat().map(c -> !c.isRangeSetThisRound()).orElse(false);
        return CombatCardHelpers.combatCard_Wave9(id, "Brick by Brick", "vis tha", 1)
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.maneuverEffect(id + ":tha", CombatRangeDirection.EITHER), "tha", false, 1, null))
                .gameAction(LibraryCardSupport.discOption(visEff, "vis", false, 1, null))
                .gameAction(LibraryCardSupport.discOption(setRangeEffect(id + ":sup_close", CombatRange.CLOSE), "vis", true, 1, rangeNotYetSet))
                .gameAction(LibraryCardSupport.discOption(setRangeEffect(id + ":sup_long", CombatRange.LONG), "vis", true, 1, rangeNotYetSet));
    }

    /**
     * Builds {@code Brother's Blood} ({@code 100257}): non-combatant ready Blood Brother of same
     * circle; {@code [san]} may burn own blood this combat to heal or prevent destruction from
     * damage taken by a circle-mate in combat ({@code [LSJ 20100527]}); {@code [SAN]} attach
     * permanently to this vampire (max 1) granting the same ability in any combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder brothersBlood(String id) {
        BiPredicate<Game, View> sameCircleInCombat = (g, s) -> CombatCardHelpers.findSameCircleCombatant(g, s).isPresent();
        return CombatCardHelpers.combatCard(id, "Brother's Blood", "san", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":san")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid ->
                                        CombatCardHelpers.attachCombatCardToTarget_Wave23(game, eff, sid, card ->
                                                card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR))))
                                .onCombatEnd((game, combat, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                                .build())
                        .assignable(allOf(vampireOfClan(Clan.BLOOD_BROTHER), vampireWith("san")))
                        .usable(allOf(isReady(), sameCircleInCombat))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":SAN")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid ->
                                        CombatCardHelpers.attachCombatCardToTarget_Wave23(game, eff, sid, card ->
                                                card.set(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR))))
                                .build())
                        .assignable(allOf(vampireOfClan(Clan.BLOOD_BROTHER), vampireWithSuperior("san")))
                        .usable(allOf(isReady(), notHasAttachedCard(id), sameCircleInCombat))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_blood")
                        .name("Brother's Blood: Burn Blood to Heal or Prevent Destruction")
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":burn_blood_eff")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .build())
                        .assignable(vampireOfClan(Clan.BLOOD_BROTHER))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && isReady().test(game, subject)
                                && hasRawBlood(1).test(game, subject)
                                && CombatShard1StubHelpers.sameCircleCombatantHasPendingDamage(game, subject))
                        .argument(net.vekn.vtes.effects.arguments.NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .description("Choose how much blood to burn to heal or prevent destruction for your circle-mate")
                                .unit("blood")
                                .min(1)
                                .max(av -> CombatShard1StubHelpers.maxBrothersBloodBurn(av.game(), av.subject().orElse(null)))
                                .build())
                        .evaluate(CombatShard1StubHelpers::resolveBrothersBloodBurn));
    }

    /**
     * Builds {@code Brute Force} ({@code 100264}): do not replace until after combat;
     * {@code [pot]} hand strike +1 or melee weapon strike +2;
     * {@code [POT]} hand strike +2 or melee weapon strike +3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder bruteForce(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Brute Force", "pot", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":inf", 1, 2, false, null))
                        .delayReplacementAfterCombat()
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":sup", 2, 3, false, null))
                        .delayReplacementAfterCombat()
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(CombatCardHelpers.atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Burst of Sunlight} ({@code 100273}): {@code [tha]} 1R agg + 1 agg self; {@code [THA]} 2R agg + 2 agg self.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder burstOfSunlight(String id) {
        return CombatCardHelpers.combatCard(id, "Burst of Sunlight", "tha", 0)
                .gameAction(CombatCardHelpers.discOption(burstOfSunlightEffect(id + ":inf", 1), "tha", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(burstOfSunlightEffect(id + ":sup", 2), "tha", true, 0, null));
    }

    private static CombatEffectDefinition.Builder burstOfSunlightEffect(String id, int amount) {
        StrikeDefinition strike = StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                .fixedDamage(amount)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    String cardId = source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null;
                    if (opposing.kind() != StrikeKind.DODGE) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(cardId)
                                .damageType(DamageType.AGGRAVATED)
                                .initialAmount(amount)
                                .build());
                    }
                    combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(striker.id())
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(source != null ? source.id() : striker.id())
                            .sourceCardId(cardId)
                            .damageType(DamageType.AGGRAVATED)
                            .initialAmount(amount)
                            .build());
                })
                .build();
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(strike);
    }

    private static CombatEffectDefinition.Builder dodgeEffect(String id, Set<CombatRange> ranges) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.DODGE)
                        .allowedRanges(ranges)
                        .build());
    }

    private static CombatEffectDefinition.Builder frenzyShieldEffect(String id, int preventAmount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .preventionSpec(DamagePreventionSpec.builder("prevent")
                        .amount(preventAmount)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .onAttach((game, combat, e) -> e.subject().ifPresent(subject -> {
                    combat.blockFrenzyForMinion(subject.id());
                    combat.cancelFrenzyEffectsOn(subject.id());
                }));
    }

    private static boolean isNonWraithAlly(Game game, View v) {
        return isAlly().test(game, v) && !CombatCardHelpers.isSubtype(v, "Wraith");
    }

    private static List<View> nonWraithRetainers(View host) {
        return CombatCardHelpers.retainersOf(host).stream()
                .filter(r -> !CombatCardHelpers.isSubtype(r, "Wraith"))
                .toList();
    }

    private static BiPredicate<Game, View> opposingIsAlly() {
        return (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp))
                .orElse(false);
    }

    private static EntityChoiceArgument retainerOnSubjectArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a retainer on this Laibon")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject()
                        .map(s -> CombatShard1StubHelpers.uncontestedRetainersOn(s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    private static CombatEffectDefinition.Builder setRangeEffect(String id, CombatRange targetRange) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subject()
                        .ifPresent(s -> combat.setRangeBeforeDetermine(s.id(), targetRange, null)));
    }

    private static CombatEffectDefinition.Builder stealBloodStrike(String id, int amount, boolean alsoStealDisc) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            int effectiveAmount = amount + net.vekn.vtes.effects.CombatModifier.stealBloodStrikeBonus(
                                    game, striker, source, id + ":s");
                            int avail = isAlly().test(game, opp)
                                    ? opp.optionalInteger(Attributes.LIFE, 0)
                                    : opp.optionalInteger(Attributes.BLOOD, 0);
                            int stolen = Math.min(effectiveAmount, avail);
                            if (stolen > 0) {
                                if (isAlly().test(game, opp)) {
                                    int remaining = avail - stolen;
                                    opp.set(Attributes.LIFE, remaining);
                                    if (remaining <= 0) {
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                opp.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                    }
                                } else {
                                    StandardGameActions.payBlood(opp, stolen);
                                }
                                StandardGameActions.gainBloodCapped(striker, stolen);
                            }
                            if (alsoStealDisc && isVampire().test(game, opp)) {
                                UUID chosenDiscId = source != null
                                        ? source.optionalId(Attributes.TARGET_CARD).orElse(null)
                                        : null;
                                Optional<View> discOpt = chosenDiscId != null && game.hasView(chosenDiscId)
                                        ? Optional.of(game.getView(chosenDiscId))
                                        .filter(a -> a.isInPlay() && !a.isContested()
                                                && opp.id().equals(a.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                                && CombatShard1StubHelpers.canStealDisciplineMaster(game, striker, a))
                                        : opp.attachedViews().stream()
                                        .filter(a -> a.isInPlay() && !a.isContested()
                                                && CombatShard1StubHelpers.canStealDisciplineMaster(game, striker, a))
                                        .findFirst();
                                discOpt.ifPresent(discCard -> {
                                    UUID oldCtrl = discCard.controllerId();
                                    opp.detachView(discCard);
                                    discCard.set(Attributes.CONTROLLER, striker.controllerId());
                                    striker.attachView(discCard);
                                    opp.reconcile();
                                    striker.reconcile();
                                    game.view().player(oldCtrl).reconcile();
                                    game.view().player(striker.controllerId()).reconcile();
                                    game.reconcile();
                                });
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder stealEquipmentStrikeEffect(String id, boolean firstStrike) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .firstStrike(firstStrike)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                return;
                            }
                            UUID equipId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (equipId == null || !game.hasView(equipId)) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            View equip = game.getView(equipId);
                            if (!equip.isInPlay()
                                    || equip.isContested()
                                    || !oppId.equals(equip.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                    || !CombatCardHelpers.isEquipmentView(equip)) {
                                return;
                            }
                            UUID prevCtrl = equip.optionalId(Attributes.CONTROLLER).orElse(null);
                            UUID newCtrl = striker.optionalId(Attributes.CONTROLLER).orElse(null);
                            opp.detachView(equip);
                            if (newCtrl != null) {
                                equip.set(Attributes.CONTROLLER, newCtrl);
                            }
                            striker.attachView(equip);
                            game.checkContest(equip);
                            equip.syncProvidedGameActions();
                            opp.reconcile();
                            striker.reconcile();
                            if (prevCtrl != null) {
                                game.view().player(prevCtrl).reconcile();
                            }
                            if (newCtrl != null && !newCtrl.equals(prevCtrl)) {
                                game.view().player(newCtrl).reconcile();
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code The Black Beast} ({@code 100164}): Salubri antitribu, burn option, before
     * range vs Camarilla vampire, max 1 per vampire; attach to vampire for {@code +1} strength in
     * combat with Camarilla vampires and burn for 1 press to continue combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theBlackBeast(String id) {
        BiPredicate<Game, View> vsCamarilla = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp) && hasSect(Sect.CAMARILLA).test(game, opp))
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "The Black Beast", null, Clan.SALUBRI_ANTITRIBU, 0, false, false, true)
                .attributeEffect(Attributes.STRENGTH, 1, host -> host != null
                        && host.game().view().currentCombat()
                        .filter(c -> c.isCombatant(host.id()))
                        .map(c -> host.game().getView(c.opposingMinionId(host.id())))
                        .filter(opp -> isVampire().test(host.game(), opp)
                                && hasSect(Sect.CAMARILLA).test(host.game(), opp))
                        .isPresent())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":attach")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s ->
                                        eff.optionalId(Attributes.SOURCE_CARD).flatMap(cid -> CombatCardHelpers.findView(game, cid)).ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            s.attachView(card);
                                            card.syncProvidedGameActions();
                                            s.reconcile();
                                            game.view().player(s.controllerId()).reconcile();
                                        }))))
                        .assignable(vampireOfClan(Clan.SALUBRI_ANTITRIBU))
                        .usable(allOf(vsCamarilla, notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":press")
                        .name("The Black Beast: Burn for Press to Continue")
                        .combat(CombatEffectDefinition.builder(id + ":press_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press_continue")
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && vsCamarilla.test(game, subject))
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }
}
