package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.cards.CardTypes;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Combat library card registrations (56 cards, alphabetical).
 */
public final class CombatCardsS {

    private CombatCardsS() {
    }

    /**
     * Registers part 1 of CombatCardsS (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101669")
                .name("Sacrament of Carnage")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101669:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "101669:inf",
                                        StrikeKind.SPECIAL,
                                        2,
                                        DamageType.NORMAL,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101669:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "101669:sup",
                                        StrikeKind.SPECIAL,
                                        3,
                                        DamageType.NORMAL,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, sanguinaryWind("101678"));

        add(cards, sanguineEntrapment("101679"));

        add(cards, saveFace("101684"));

        add(cards, scattershot("101689"));

        add(cards, CardBuilder.create("101693")
                .name("Scorpion Sting")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101693:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "101693:inf", 1, DamageType.NORMAL, false, false, false)))
                        .assignable(vampireWith("ani"))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101693:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "101693:sup", 1, DamageType.NORMAL, false, true, false)))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, scorpionsTouch("101694"));

        add(cards, scourgeOfAlecto("101696"));

        add(cards, CardBuilder.create("102260")
                .name("Sculpt the Flesh")
                .type("Combat")
                .clan("Tzimisce")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102260:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .initialUses(1)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102260:inf_strike", 0, DamageType.AGGRAVATED, false, false, false))
                                .build())
                        .assignable(allOf(vampireWith("pro"), hasClan(Clan.TZIMISCE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102260:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .initialUses(1)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder("102260:sup_strike", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver(CombatShard5StubHelpers::resolveSculptTheFleshSuperiorStrike)
                                        .build())
                                .build())
                        .assignable(allOf(vampireWithSuperior("pro"), hasClan(Clan.TZIMISCE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102260:unlock_burn")
                        .name("Sculpt the Flesh: Burn 1 Blood or Life")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn()
                                && subject != null
                                && provider.attachedTo()
                                .filter(host -> host.isInPlay()
                                        && subject.id().equals(host.optionalId(Attributes.CONTROLLER).orElse(null)))
                                .isPresent())
                        .evaluate(CombatShard5StubHelpers::resolveSculptTheFleshUnlockBurn))
                .providedGameAction(GameActionDefinitionBuilder.create("102260:burn_card")
                        .name("Burn Sculpt the Flesh (+1 Stealth)")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null && action.sourceCard()
                                        .flatMap(View::attachedTo)
                                        .flatMap(host -> host.optionalId(Attributes.CONTROLLER))
                                        .map(ctrl -> !ctrl.equals(action.actingPlayerId()))
                                        .orElse(false))
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card -> {
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    game.reconcile();
                                    game.view().appendCurrentActionLogDetail("burned Sculpt the Flesh");
                                })))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.attachedTo().isPresent())));

        add(cards, selectiveSilence("101714"));

        add(cards, serpentsNumbingKiss("101727"));

        add(cards, CardBuilder.create("101735")
                .name("Shadow Body")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101735:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101735:inf", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWith("obt"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101735:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101735:sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver((game, combat, striker, source, declared, opposing) ->
                                                CombatShard5StubHelpers.resolveShadowBodySuperiorStrike(
                                                        game, combat, striker))
                                        .build()))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, shadowFeint("101738"));

        add(cards, shadowOfTheWolf("101741"));

        add(cards, shadowParasite("101742"));

        add(cards, CardBuilder.create("102305")
                .name("Shadow Shift")
                .type("Combat")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                        .assignable(vampireWith("obl"))
                        .usable(canGainLimitedAdditionalStrike())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, shadowStep("101744"));

        add(cards, shadowStrike("101745"));

        add(cards, shapeMastery("101754"));

        add(cards, sharedStrength("101756"));

        add(cards, shatteringBlow("101760"));

        add(cards, shotgunRitual("101770"));

        add(cards, shoulderDrop("101771"));

        add(cards, CardBuilder.create("101778")
                .name("Side Strike")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101778:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canGainLimitedAdditionalStrike())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101779")
                .name("Sideslip")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.dodgeStrikeEffect("101779:inf"))
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101779:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(
                                hasPendingDamage(),
                                notPlayedCombatModeInRound("101779:sup")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, silenceOfDeath("101782"));

        add(cards, CardBuilder.create("101790")
                .name("Skin of Night")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101790:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE,
                                        CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND)
                                .treatAggravatedAsNormal(true))
                        .assignable(vampireWith("for"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101790:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(hasPendingFortitudePreventableDamage())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101791")
                .name("Skin of Rock")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101791:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("for"))
                        .usable(hasPendingFortitudePreventableDamage())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101791:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(2)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(hasPendingFortitudePreventableDamage())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101792")
                .name("Skin of Steel")
                .type("Combat")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.UNLIMITED)
                                        .build()))
                        .assignable(vampireWith("for"))
                        .usable(allOf(
                                canPayBlood(1),
                                (g, s) -> CombatShard4StubHelpers.hasPreventableStrikeDamageForDiscipline(g, s, "for")))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .duration(CombatEffectDuration.ROUND)
                                        .usage(CombatGrantUsage.UNLIMITED)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                canPayBlood(1),
                                (g, s) -> CombatShard4StubHelpers.hasPreventableStrikeDamageForDiscipline(g, s, "for")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, skinOfTheAdder("101793"));

        add(cards, skinTrap("101795"));

        add(cards, CardBuilder.create("101798")
                .name("Slam")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "101798:inf", 2, DamageType.NORMAL, false)))
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "101798:sup", 2, DamageType.NORMAL, false))
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, smite("101812"));

        add(cards, CardBuilder.create("101817")
                .name("Soak")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(2)
                                        .allowedTypes(DamageType.NORMAL)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("for"))
                        .usable(allOf(
                                hasPendingFortitudePreventableDamage(DamageType.NORMAL),
                                notPlayedCombatCardInRound("101817")))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(4)
                                        .allowedTypes(DamageType.NORMAL)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                hasPendingFortitudePreventableDamage(DamageType.NORMAL),
                                notPlayedCombatCardInRound("101817")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, songInTheDark("101825"));
    }

    /**
     * Registers part 2 of CombatCardsS (21 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101827")
                .name("Song of Serenity")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101827:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, -1, "-1 strength from Song of Serenity")
                                .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(casterId -> {
                                    effect.set(Attributes.ACTING_MINION, casterId);
                                    effect.set(Attributes.SUBJECT, combat.opposingMinionId(casterId));
                                })))
                        .assignable(vampireWith("ani"))
                        .usable(notPlayedCombatCardInCombat("101827"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101827:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, -1, "-1 strength from Song of Serenity")
                                .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(casterId -> {
                                    effect.set(Attributes.ACTING_MINION, casterId);
                                    effect.set(Attributes.SUBJECT, combat.opposingMinionId(casterId));
                                })))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(notPlayedCombatCardInCombat("101827"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101829")
                .name("Soul Burn")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(CombatShard5StubHelpers.soulBurnStrike("101829:inf", 1)))
                        .assignable(vampireWith("tha"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(CombatShard5StubHelpers.soulBurnStrike("101829:sup", 2)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102340")
                .name("Soulgrinder")
                .type("Combat")
                .path("Caine")
                .disciplines("pot tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102340:pot")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102340:pot", 2, DamageType.NORMAL, false, false, false)))
                        .assignable(allOf(vampireWith("pot"), hasPath("Caine")))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102340:POT")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102340:POT", 2, DamageType.NORMAL, false, false, true)))
                        .assignable(allOf(vampireWithSuperior("pot"), hasPath("Caine")))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102340:tha")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102340:tha", 2, DamageType.NORMAL, false, false, false)))
                        .assignable(allOf(vampireWith("tha"), hasPath("Caine")))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102340:THA")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102340:THA", 2, DamageType.NORMAL, false, false, true)))
                        .assignable(allOf(vampireWithSuperior("tha"), hasPath("Caine")))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, spiritualGuidance("101851"));

        add(cards, spiritualIntervention("101852"));

        add(cards, CardBuilder.create("101859")
                .name("Staredown")
                .type("Combat")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.dodgeStrikeEffect("101859:inf"))
                        .assignable(vampireWith("pre"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101859:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101859:sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, starvationOfMarena("101861"));

        add(cards, stillTheMortalFlesh("101871"));

        add(cards, stoneQuills("101874"));

        add(cards, stonestrength("101876"));

        add(cards, streetCred("101882"));

        add(cards, strengthOfTheBear("101883"));

        add(cards, strikeAtTheTrueFlesh("101885"));

        add(cards, stuntCycle("101888"));

        add(cards, stutterStep("101889"));

        add(cards, summonSpiritBeast("101899"));

        add(cards, CardBuilder.create("101905")
                .name("Superior Mettle")
                .type("Combat")
                .disciplines("for")
                .bloodCost(1)
                .combatEffect(CombatEffectDefinition.builder("101905:sup_ongoing")
                        .duration(CombatEffectDuration.COMBAT)
                        .preventionSpec(DamagePreventionSpec.builder("prevent_initial")
                                .amount(Integer.MAX_VALUE)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION)
                                .duration(CombatEffectDuration.COMBAT)
                                .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                .bloodCost(1)
                                .initialStrikeOnly(true)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101905:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent_all")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.UNLIMITED)
                                        .build()))
                        .assignable(vampireWith("for"))
                        .usable(allOf(
                                canPayBlood(1),
                                (g, s) -> CombatShard4StubHelpers.hasPreventableStrikeDamageForDiscipline(g, s, "for")))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101905:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent_all")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usage(CombatGrantUsage.UNLIMITED)
                                        .build())
                                .onAttach((game, combat, effect) -> effect.subjectId().ifPresent(subjectId -> {
                                    CombatEffectView ongoing = CombatEffectView.builder(game)
                                            .combatId(combat.id())
                                            .definitionId("101905:sup_ongoing")
                                            .duration(CombatEffectDuration.COMBAT)
                                            .usesRemaining(-1)
                                            .index(combat.nextEffectSequence())
                                            .subjectId(subjectId)
                                            .sourceCardId(effect.sourceCardId().orElse(null))
                                            .cardId("101905")
                                            .build();
                                    combat.markRoundUsedAction(subjectId + ":" + ongoing.id() + ":prevent_initial");
                                    combat.reconcile();
                                })))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                canPayBlood(1),
                                (game, subject) -> subject != null
                                        && subject.optionalInteger(Attributes.BLOOD, 0) >= 1,
                                (g, s) -> CombatShard4StubHelpers.hasPreventableStrikeDamageForDiscipline(g, s, "for")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, supernaturalResistance("101906"));

        add(cards, swoop("101918"));

        add(cards, swordOfTheRighteous("101921"));

        add(cards, sympatheticAgony("101923"));
    }

    private static void burnElectronicEquipment(Game game, View minion) {
        boolean burnedAny = false;
        for (View att : List.copyOf(minion.attachedViews())) {
            if (!att.isInPlay() || att.isContested()) {
                continue;
            }
            Card card = att.optionalCard().orElse(null);
            if (card != null && card.isElectronic()) {
                StandardGameActions.burnPermanentToAshHeap(game, att);
                burnedAny = true;
            }
        }
        if (burnedAny) {
            game.reconcile();
        }
    }

    private static BiPredicate<Game, View> hasVampireCombatant() {
        return (g, s) -> g.view().currentCombat()
                .map(c -> isVampire().test(g, c.actingMinion()) || isVampire().test(g, c.defendingMinion()))
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingIsAlly() {
        return (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp))
                .orElse(false);
    }

    /**
     * Builds {@code Sanguinary Wind} ({@code 101678}): {@code [cel]} before strikes are chosen,
     * this vampire's strikes cannot be dodged this round; {@code [CEL]} usable even during strike
     * choice or resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sanguinaryWind(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Sanguinary Wind", "cel", 0)
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES)
                                .undodgeableStrikes(true),
                        "cel", false, 0, null))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .undodgeableStrikes(true),
                        "cel", true, 0, null));
    }

    /**
     * Builds {@code Sanguine Entrapment} ({@code 101679}): before range, max 1/round;
     * {@code [cel][qui]} opposing minion cannot strike: dodge this round;
     * {@code [CEL][QUI]} opposing minion cannot strike: combat ends this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sanguineEntrapment(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Sanguine Entrapment", "cel qui", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .forbidsStrike((game, combat, eff, striker, candidate) -> {
                                    if (eff.subjectId().map(striker.id()::equals).orElse(true)) {
                                        return Optional.empty();
                                    }
                                    return candidate.kind() == StrikeKind.DODGE
                                            ? Optional.of("Sanguine Entrapment forbids Strike: dodge this round")
                                            : Optional.empty();
                                })
                                .onAttach((game, combat, eff) -> eff.subject()
                                        .ifPresent(s -> combat.markRoundUsedAction(s.id() + ":" + id))))
                        .assignable(allOf(vampireWith("cel"), vampireWith("qui")))
                        .usable(notPlayedCombatCardInRound(id))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .forbidsStrike((game, combat, eff, striker, candidate) -> {
                                    if (eff.subjectId().map(striker.id()::equals).orElse(true)) {
                                        return Optional.empty();
                                    }
                                    return candidate.kind() == StrikeKind.COMBAT_ENDS
                                            ? Optional.of("Sanguine Entrapment forbids Strike: combat ends this round")
                                            : Optional.empty();
                                })
                                .onAttach((game, combat, eff) -> eff.subject()
                                        .ifPresent(s -> combat.markRoundUsedAction(s.id() + ":" + id))))
                        .assignable(allOf(vampireWithSuperior("cel"), vampireWithSuperior("qui")))
                        .usable(notPlayedCombatCardInRound(id))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Save Face} ({@code 101684}): unlocked vampire not in combat (ready or torpor);
     * during press step if both combatants ready; choose a younger same-clan vampire in combat —
     * mandatory press to continue combat, and if still ready after combat ends, gains 1 blood
     * (once per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder saveFace(String id) {
        String mandPressDefId = id + ":mand_press";
        return CombatCardHelpers.combatCard_Wave19(id, "Save Face", null, null, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(mandPressDefId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("press_continue")
                                .obligation(CombatGrantObligation.MANDATORY)
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .allowTorporNonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":press")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> CombatShard5StubHelpers.attachSaveFace(
                                        game, combat, eff, mandPressDefId))
                                .onCombatEnd(CombatShard5StubHelpers::onSaveFaceCombatEnd)
                                .build())
                        .argument(CombatShard5StubHelpers.saveFaceTargetArgument())
                        .assignable(isVampire())
                        .usable(CombatShard5StubHelpers::canPlaySaveFace)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Scattershot} ({@code 101689}): Ammo; before resolution of a gun's strike;
     * +2 damage at close range and -2 damage at long range each strike this combat (max 1 ammo
     * per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scattershot(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Scattershot", null, null, 0, false, false, false)
                .ammo()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.RESOLVE_STRIKES)
                                .onAttach(CombatShard5StubHelpers::attachScattershot)
                                .onDamageQueued((game, combat, eff) ->
                                        CombatShard5StubHelpers.applyScattershotOnDamageQueued(combat, eff))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), CombatShard5StubHelpers::hasUnusedAmmoGunForScattershot))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Scorpion's Touch} ({@code 101694}): 1 blood; {@code [qui]} hand or melee
     * weapon strike and attach to opposing minion (-1 strength; any vampire may burn as +1 stealth
     * action); {@code [QUI]} as above, and attached minion burns 1 blood/life during unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scorpionsTouch(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Scorpion's Touch", "qui", null, 1, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -1, "Scorpion's Touch (-1 strength)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatShard5StubHelpers.scorpionsTouchEffect(id + ":qui", id, false))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatShard5StubHelpers.scorpionsTouchEffect(id + ":QUI", id, true))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Scorpion's Touch")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed((game, action) -> action != null && action.sourceCard()
                                        .flatMap(View::attachedTo)
                                        .flatMap(host -> host.optionalId(Attributes.CONTROLLER))
                                        .map(ctrl -> !ctrl.equals(action.actingPlayerId()))
                                        .orElse(false))
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .flatMap(cid -> LibraryCardSupport.findView(game, cid))
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.attachedTo().isPresent()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn_blood")
                        .name("Scorpion's Touch: Attached Minion Burns 1 Blood or Life")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(
                                isPlayer(),
                                inPhase(Phase.UNLOCK),
                                inWindow(GameWindow.UNLOCK_PHASE),
                                isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable(CombatShard5StubHelpers::canBurnScorpionsTouchUnlock)
                        .evaluate(CombatShard5StubHelpers::resolveScorpionsTouchUnlockBurn));
    }

    private static CombatEffectDefinition.Builder scourgeEffect(String defId, boolean withManeuver) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(withManeuver ? CombatEffectDuration.ROUND : CombatEffectDuration.STRIKE)
                .usableSteps(withManeuver
                        ? new CombatStep[]{CombatStep.DETERMINE_RANGE, CombatStep.CHOOSE_STRIKES}
                        : new CombatStep[]{CombatStep.CHOOSE_STRIKES})
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            int oppVal = isVampire().test(game, opp)
                                    ? CombatCardHelpers.capacityOf(opp)
                                    : opp.optionalCard().map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                                    + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)).orElse(0);
                            int dmg = Math.min(4, Math.max(0, CombatCardHelpers.capacityOf(striker) - oppVal - 2));
                            if (dmg > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId("101696")
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(dmg)
                                        .build());
                            }
                        })
                        .build());
        if (withManeuver) {
            b.maneuverGrant(ManeuverGrant.builder("maneuver")
                    .direction(CombatRangeDirection.EITHER)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        } else {
            b.initialUses(1);
        }
        return b;
    }

    /**
     * Builds {@code Scourge of Alecto} ({@code 101696}): Frenzy, vs vampire or werewolf;
     * {@code [cel][pre]} Strike: {@code min(4, max(0, actorCap - oppCap - 2))} ranged damage;
     * {@code [CEL][PRE]} as above with 1 optional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder scourgeOfAlecto(String id) {
        BiPredicate<Game, View> vsVampOrWerewolf = allOf(
                opposingCombatantCanBeAffectedByFrenzy(),
                (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                        .map(opp -> isVampire().test(game, opp) || CombatCardHelpers.isSubtype(opp, "Werewolf"))
                        .orElse(false));
        return CombatCardHelpers.combatCard(id, "Scourge of Alecto", "cel pre", null, 0, true, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(scourgeEffect(id + ":inf", false))
                        .assignable(vampireWithAll("cel", "pre"))
                        .usable(vsVampOrWerewolf)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(scourgeEffect(id + ":sup", true))
                        .assignable(vampireWithAllSuperior("cel", "pre"))
                        .usable(vsVampOrWerewolf)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Selective Silence} ({@code 101714}): round 1 only; {@code [qui]} maneuver;
     * {@code [QUI]} before range, burn 1 blood to set range to close or long.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder selectiveSilence(String id) {
        BiPredicate<Game, View> roundOne = (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.round() == 1).orElse(false);
        BiPredicate<Game, View> supReq = allOf(
                roundOne,
                CombatShard4StubHelpers.hasRawBlood(1),
                (game, subject) -> game.view().currentCombat()
                        .map(c -> !c.isRangeSetThisRound())
                        .orElse(false));
        return CombatCardHelpers.combatCard(id, "Selective Silence", "qui", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.maneuverEffect(id + ":inf", CombatRangeDirection.EITHER), "qui", false, 0, roundOne))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.setRangeEffect(id + ":sup_close", CombatRange.CLOSE, 1, null), "qui", true, 0, supReq))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.setRangeEffect(id + ":sup_long", CombatRange.LONG, 1, null), "qui", true, 0, supReq));
    }

    /**
     * Builds {@code Serpent's Numbing Kiss} ({@code 101727}): {@code [pre][ser]} Strike: combat
     * ends; {@code [PRE][SER]} as above, and if close range, burn 1 blood after combat to attach
     * to opposing minion and lock them with {@code SKIP_NEXT_UNLOCK} (burned during their unlock
     * phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder serpentsNumbingKiss(String id) {
        return CombatCardHelpers.combatCard(id, "Serpent's Numbing Kiss", "pre ser", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.sceEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES).initialUses(1))
                        .assignable(vampireWithAll("pre", "ser"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_strike", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .resolver(CombatShard5StubHelpers::resolveSerpentsNumbingKissSuperiorStrike)
                                        .build()))
                        .assignable(vampireWithAllSuperior("pre", "ser"))
                        .usable(CombatShard5StubHelpers::canPlaySerpentsNumbingKissSuperior)
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_burn")
                        .name("Serpent's Numbing Kiss: Burn During Unlock Phase")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect(CombatShard5StubHelpers::handleSerpentsNumbingKissUnlockBurn));
    }

    /**
     * Builds {@code Shadow Feint} ({@code 101738}): cost 1, before range; {@code [cel][obf]} first
     * strike this round; {@code [CEL][OBF]} first strike and undodgeable strikes this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowFeint(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Shadow Feint", "cel obf", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL))
                        .assignable(allOf(vampireWith("cel"), vampireWith("obf")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL)
                                .undodgeableStrikes(true))
                        .assignable(allOf(vampireWithSuperior("cel"), vampireWithSuperior("obf")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Shadow of the Wolf} ({@code 101741}): cost 2, before range; {@code [pro]} 1 limited
     * additional strike + +1 strength on the additional strike this round; {@code [PRO]} as above with optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowOfTheWolf(String id) {
        AttributeEffect addStrikeStr = CombatShard5StubHelpers.additionalStrikeStrengthEffect();
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .attributeEffect(addStrikeStr)
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, e) -> e.subject().ifPresent(s -> {
                    if (combat.canGainLimitedAdditionalStrike(s.id())) {
                        combat.addLimitedAdditionalStrike(s.id());
                    }
                }));
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .attributeEffect(addStrikeStr)
                .limitedAdditionalStrike(true)
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .onAttach((game, combat, e) -> e.subject().ifPresent(s -> {
                    if (combat.canGainLimitedAdditionalStrike(s.id())) {
                        combat.addLimitedAdditionalStrike(s.id());
                    }
                }));
        return CombatCardHelpers.combatCard(id, "Shadow of the Wolf", "pro", 2)
                .gameAction(CombatCardHelpers.discOption(inf, "pro", false, 2, canGainLimitedAdditionalStrike()))
                .gameAction(CombatCardHelpers.discOption(sup, "pro", true, 2, canGainLimitedAdditionalStrike()));
    }

    /**
     * Builds {@code Shadow Parasite} ({@code 101742}): cost 1, long range only; {@code [obt]} 3R; {@code [OBT]} 4R.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowParasite(String id) {
        return CombatCardHelpers.combatCard(id, "Shadow Parasite", "obt", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 3, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, false, false, null, false), "obt", false, 1, CombatCardHelpers.atRange(CombatRange.LONG)))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 4, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, false, false, null, false), "obt", true, 1, CombatCardHelpers.atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Shadow Step} ({@code 101744}): {@code [obt]} maneuver; {@code [OBT]} before range,
     * burn 2 blood to set range to close or long.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowStep(String id) {
        BiPredicate<Game, View> supReq = allOf(
                CombatShard4StubHelpers.hasRawBlood(2),
                (game, subject) -> game.view().currentCombat()
                        .map(c -> !c.isRangeSetThisRound())
                        .orElse(false));
        return CombatCardHelpers.combatCard(id, "Shadow Step", "obt", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.maneuverEffect(id + ":inf", CombatRangeDirection.EITHER), "obt", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.setRangeEffect(id + ":sup_close", CombatRange.CLOSE, 2, null), "obt", true, 0, supReq))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.setRangeEffect(id + ":sup_long", CombatRange.LONG, 2, null), "obt", true, 0, supReq));
    }

    /**
     * Builds {@code Shadow Strike} ({@code 101745}): cost 1; {@code [obt]} strength ranged + maneuver;
     * {@code [OBT]} strength ranged + maneuver + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shadowStrike(String id) {
        return CombatCardHelpers.combatCard(id, "Shadow Strike", "obt", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.strengthRangedStrikeEffect(id + ":inf", 0, false, true, null), "obt", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.strengthRangedStrikeEffect(id + ":sup", 0, false, true, PressDirection.EITHER), "obt", true, 1, null));
    }

    /**
     * Builds {@code Shape Mastery} ({@code 101754}): {@code [pro]} Combat cancel combat card
     * requiring {@code [obt]}/{@code [pro]}/{@code [vic]} (and opposing minion cannot play it
     * again this action); {@code [PRO]} Reaction cancel action modifier card requiring
     * {@code [obt]}/{@code [pro]}/{@code [vic]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shapeMastery(String id) {
        return CardBuilder.create(id)
                .name("Shape Mastery")
                .type(CardTypes.COMBAT_REACTION)
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireWith("pro"))
                        .usable(allOf(isReady(), CombatShard5StubHelpers::canCancelCombatCardForShapeMastery))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate(CombatShard5StubHelpers::resolveShapeMasteryCombatCancel))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .cancelWindow()
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(isReadyToReact(), CombatShard5StubHelpers::canCancelModifierForShapeMastery))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.cancelParent()));
    }

    /**
     * Builds {@code Shared Strength} ({@code 101756}): 1 blood, non-combatant ready vampire;
     * {@code [for]} chosen vampire in combat gains basic Fortitude for remainder of combat;
     * {@code [FOR]} gains superior Fortitude for remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sharedStrength(String id) {
        return CombatCardHelpers.combatCard(id, "Shared Strength", "for", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(sharedStrengthEffect(id + ":for", DisciplineLevel.INFERIOR))
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(1), hasVampireCombatant()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(CombatShard5StubHelpers.vampireCombatantArgument()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(sharedStrengthEffect(id + ":FOR", DisciplineLevel.SUPERIOR))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), canPayBlood(1), hasVampireCombatant()))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(CombatShard5StubHelpers.vampireCombatantArgument()));
    }

    private static CombatEffectDefinition sharedStrengthEffect(String defId, DisciplineLevel level) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatShard5StubHelpers.ALL_COMBAT_STEPS)
                .onAttach((game, combat, eff) ->
                        CombatShard5StubHelpers.attachSharedStrength(game, combat, eff, level))
                .onCombatEnd(CombatShard5StubHelpers::detachSharedStrength)
                .build();
    }

    /**
     * Builds {@code Shattering Blow} ({@code 101760}): {@code [pot]} Strike: destroy equipment;
     * {@code [POT]} as above with first strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shatteringBlow(String id) {
        BiPredicate<Game, View> hasOppEquip = allOf(CombatCardHelpers.atRange(CombatRange.CLOSE), CombatCardHelpers.opposingHasEquipment());
        return CombatCardHelpers.combatCard_Wave9(id, "Shattering Blow", "pot", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.burnAttachedStrikeEffect(id + ":inf", false, true, false))
                        .argument(CombatCardHelpers.opposingEquipmentArgument())
                        .assignable(vampireWith("pot"))
                        .usable(hasOppEquip)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.burnAttachedStrikeEffect(id + ":sup", true, true, false))
                        .argument(CombatCardHelpers.opposingEquipmentArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(hasOppEquip)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Shotgun Ritual} ({@code 101770}): 2 blood; before range on first round;
     * {@code [tha]} Blood Sorcery strikes normally forbidden on round 1 may be played on round 1;
     * {@code [THA]} as above, with 1 optional press to continue.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shotgunRitual(String id) {
        BiPredicate<Game, View> roundOne = (game, subject) -> game.view().currentCombat()
                .map(c -> c.round() == 1)
                .orElse(false);
        return CombatCardHelpers.combatCard_Wave19(id, "Shotgun Ritual", "tha", null, 2, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(shotgunRitualEffect(id + ":tha", false))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(2), roundOne))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(shotgunRitualEffect(id + ":THA", true))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), canPayBlood(2), roundOne))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition shotgunRitualEffect(String defId, boolean withPress) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE);
        if (withPress) {
            b.pressGrant(PressGrant.builder("press_continue")
                    .direction(PressDirection.CONTINUE)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b.build();
    }

    /**
     * Builds {@code Shoulder Drop} ({@code 101771}): Grapple; play after strike resolution when
     * you successfully inflicted damage from a hand strike (once/strike); opposing minion takes
     * 1 additional damage and cannot press this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder shoulderDrop(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Shoulder Drop", null, null, 0, false, false, false)
                .grapple()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":drop")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .onAttach(CombatShard5StubHelpers::attachShoulderDrop)
                                .build())
                        .assignable(isMinion())
                        .usable(CombatShard5StubHelpers::canPlayShoulderDrop)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Silence of Death} ({@code 101782}): cost 1, before range; {@code [qui]} first
     * strike with hand and melee-weapon strikes this round; {@code [QUI]} as above with 1 optional
     * maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder silenceOfDeath(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Silence of Death", "qui", 1)
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.HAND_AND_MELEE),
                        "qui", false, 1, null))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.HAND_AND_MELEE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()),
                        "qui", true, 1, null));
    }

    /**
     * Builds {@code Skin of the Adder} ({@code 101793}): cost 1, before range, max 1 per combat;
     * {@code [ser]} prevent 1 each round; {@code [SER]} as above plus +1 hand strike damage this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder skinOfTheAdder(String id) {
        CombatEffectDefinition.Builder inf = CombatCardHelpers.perRoundPreventEffect(id + ":inf", 1, false)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.markCombatUsedAction(s.id() + ":" + id)));
        CombatEffectDefinition.Builder sup = CombatCardHelpers.perRoundPreventEffect(id + ":sup", 1, false)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.HAND_STRIKE_DAMAGE_BONUS, 1, "Skin of the Adder: +1 hand strike damage")
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.markCombatUsedAction(s.id() + ":" + id)));
        return CombatCardHelpers.combatCard(id, "Skin of the Adder", "ser", 1)
                .gameAction(CombatCardHelpers.discOption(inf, "ser", false, 1, notPlayedCombatCardInCombat(id)))
                .gameAction(CombatCardHelpers.discOption(sup, "ser", true, 1, notPlayedCombatCardInCombat(id)));
    }

    /**
     * Builds {@code Skin Trap} ({@code 101795}): 1 blood; before range (once/round); {@code [vic]}
     * opposing minion cannot dodge this round; {@code [VIC]} as above, and opposing minion cannot
     * strike this round unless burning 1 blood immediately (allies cannot pay blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder skinTrap(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Skin Trap", "vic", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(skinTrapEffect(id + ":vic", false))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInRound(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(skinTrapEffect(id + ":VIC", true))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInRound(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(CombatShard5StubHelpers.skinTrapBurnChoiceAction());
    }

    private static CombatEffectDefinition skinTrapEffect(String defId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) ->
                        CombatShard5StubHelpers.attachSkinTrap(game, combat, eff, superior))
                .forbidsStrike((game, combat, eff, striker, candidate) ->
                        CombatShard5StubHelpers.forbidsStrikeForSkinTrap(eff, striker, candidate, superior))
                .build();
    }

    /**
     * Builds {@code Smite} ({@code 101812}): {@code [ven]} Combat (3 conviction) — Strike:
     * {@code strength + 1} aggravated ranged damage; even if dodged, burn any electronic
     * equipment on either combatant.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder smite(String id) {
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                    burnElectronicEquipment(game, striker);
                    if (opp != null) {
                        burnElectronicEquipment(game, opp);
                    }
                    boolean dodged = opposing != null && opposing.kind() == StrikeKind.DODGE;
                    if (!dodged && opp != null) {
                        int amount = Math.max(1, combat.effectiveStrength(striker.id()) + 1);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(opp.id())
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.AGGRAVATED)
                                .initialAmount(amount)
                                .build());
                    }
                })
                .build();
        return CardBuilder.create(id)
                .name("Smite")
                .type("Combat")
                .disciplines("ven")
                .convictionCost(3)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .combat(CombatEffectDefinition.builder(id)
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(strike))
                        .assignable(imbuedWith("ven"))
                        .usable(canPayConviction(3))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Song in the Dark} ({@code 101825}): cost 2, close range; {@code [ani]} 2 normal; {@code [ANI]} 2 agg.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder songInTheDark(String id) {
        return CombatCardHelpers.combatCard(id, "Song in the Dark", "ani", 2)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, CombatCardHelpers.CLOSE_ONLY, false, false, null, false), "ani", false, 2, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 2, DamageType.AGGRAVATED, CombatCardHelpers.CLOSE_ONLY, false, false, null, false), "ani", true, 2, null));
    }

    /**
     * Builds {@code Spiritual Guidance} ({@code 101851}): Giovanni, once per combat; play a
     * combat card from your ash heap as if from hand (removed from game when burned).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spiritualGuidance(String id) {
        BiPredicate<Game, View> hasPlayableAshCombat = (g, s) ->
                !CombatShard5StubHelpers.eligibleSpiritualGuidanceAshCards(g, s).isEmpty();
        return CombatCardHelpers.combatCard(id, "Spiritual Guidance", null, Clan.GIOVANNI, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":guidance")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatShard5StubHelpers.ALL_COMBAT_STEPS)
                                .onAttach(CombatShard5StubHelpers::resolveSpiritualGuidance)
                                .build())
                        .assignable(vampireOfClan(Clan.GIOVANNI))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat(id), hasPlayableAshCombat))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(CombatShard5StubHelpers.spiritualGuidanceTargetArgument()));
    }

    /**
     * Builds {@code Spiritual Intervention} ({@code 101852}): {@code [nec]} dodge; {@code [NEC]} S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder spiritualIntervention(String id) {
        return CombatCardHelpers.combatCard(id, "Spiritual Intervention", "nec", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES, false, null, false), "nec", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":sup", false, false, false), "nec", true, 0, null));
    }

    /**
     * Builds {@code Starvation of Marena} ({@code 101861}): cost 1; {@code [vic]} 2R + press; {@code [VIC]} 3R + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder starvationOfMarena(String id) {
        return CombatCardHelpers.combatCard(id, "Starvation of Marena", "vic", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, PressDirection.EITHER, false), "vic", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, PressDirection.EITHER, false), "vic", true, 1, null));
    }

    /**
     * Builds {@code Still the Mortal Flesh} ({@code 101871}): cost 1, usable vs ally or younger
     * vampire (not mummy/wraith/zombie); {@code [dom]} maneuver or press; {@code [DOM]} Strike:
     * burn opposing ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stillTheMortalFlesh(String id) {
        BiPredicate<Game, View> validOpp = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> {
                    String subtype = opp.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
                    String lower = subtype == null ? "" : subtype.toLowerCase();
                    if (lower.contains("mummy") || lower.contains("wraith") || lower.contains("zombie")) {
                        return false;
                    }
                    return isAlly().test(game, opp)
                            || (isVampire().test(game, opp)
                            && LibraryCardSupport.capacityOf(opp)
                            < LibraryCardSupport.capacityOf(subject));
                })
                .orElse(false);
        CombatEffectDefinition.Builder burnAlly = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            if (opp != null && isAlly().test(game, opp)) {
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            }
                        })
                        .build());
        return CombatCardHelpers.combatCard_Wave9(id, "Still the Mortal Flesh", "dom", 1)
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.maneuverEffect(id + ":man", CombatRangeDirection.EITHER), "dom", false, 1, validOpp))
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.pressEffect(id + ":press", PressDirection.EITHER), "dom", false, 1, validOpp))
                .gameAction(LibraryCardSupport.discOption(burnAlly, "dom", true, 1,
                        allOf(validOpp, opposingIsAlly(), CombatCardHelpers.atRange(CombatRange.CLOSE))));
    }

    /**
     * Builds {@code Stone Quills} ({@code 101874}): cost 1; {@code [tha]} 2R; {@code [vis]} 2R + maneuver;
     * {@code [VIS]} 3R + maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stoneQuills(String id) {
        return CombatCardHelpers.combatCard(id, "Stone Quills", "vis tha", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":tha", 2, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "tha", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":vis", 2, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, true, null, false), "vis", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, true, null, false), "vis", true, 1, null));
    }

    /**
     * Builds {@code Stonestrength} ({@code 101876}): {@code [tha]} press (continue);
     * {@code [vis]} press or prevent 1 damage; {@code [VIS]} prevent 2 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stonestrength(String id) {
        return CombatCardHelpers.combatCard(id, "Stonestrength", "vis tha", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":tha", PressDirection.CONTINUE), "tha", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":vis_press", PressDirection.EITHER), "vis", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.preventEffect(id + ":vis_prev", 1, true, false), "vis", false, 0, hasPendingDamage()))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.preventEffect(id + ":sup", 2, true, false), "vis", true, 0, hasPendingDamage()));
    }

    /**
     * Builds {@code Street Cred} ({@code 101882}): 1 blood, end of round if this vampire inflicted
     * more damage than opposing minion, max 1/turn; {@code [pot]} move 1 blood to younger
     * uncontrolled vampire; {@code [POT]} move 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder streetCred(String id) {
        return CombatCardHelpers.combatCard(id, "Street Cred", "pot", null, 1, false, false, false)
                .gameAction(streetCredAction(id + ":inf", id, 1, vampireWith("pot")))
                .gameAction(streetCredAction(id + ":sup", id, 2, vampireWithSuperior("pot")));
    }

    private static GameActionDefinitionBuilder streetCredAction(
            String defId, String cardId, int amount, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .combat(CombatEffectDefinition.builder(defId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                        .onAttach((game, combat, eff) ->
                                CombatShard5StubHelpers.attachStreetCred(game, combat, eff, amount)))
                .argument(CombatShard5StubHelpers.streetCredTargetArgument())
                .assignable(assignable)
                .usable(allOf(
                        canPayBlood(1),
                        CombatShard5StubHelpers::inflictedMoreDamageThanOpponent,
                        notPlayedCombatCardInTurn(cardId),
                        (game, s) -> !CombatShard5StubHelpers.youngerUncontrolledIds(game, s).isEmpty()))
                .usable(StandardGameActions.handProviderUsable());
    }

    /**
     * Builds {@code Strength of the Bear} ({@code 101883}): cost 1, before range; {@code [ani]} +1 strength
     * this round; {@code [spi]} +1 strength this combat; {@code [SPI]} +1 strength this combat + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder strengthOfTheBear(String id) {
        CombatEffectDefinition.Builder ani = CombatEffectDefinition.builder(id + ":ani")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Strength of the Bear: +1 strength");
        CombatEffectDefinition.Builder spi = CombatEffectDefinition.builder(id + ":spi")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Strength of the Bear: +1 strength");
        CombatEffectDefinition.Builder spiSup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Strength of the Bear: +1 strength")
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .usableWhen((game, combat, minion, source) ->
                                combat instanceof CombatView cv
                                        && (source == null
                                        || cv.round() == source.optionalInteger(Attributes.PLAYED_ROUND, cv.round())))
                        .build());
        return CombatCardHelpers.combatCard(id, "Strength of the Bear", "spi ani", 1)
                .gameAction(CombatCardHelpers.discOption(ani, "ani", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(spi, "spi", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(spiSup, "spi", true, 1, null));
    }

    /**
     * Builds {@code Strike at the True Flesh} ({@code 101885}): before resolution of a melee weapon
     * strike; {@code [qui]} melee weapon non-aggravated damage is unpreventable except by equipment
     * or strikes; {@code [QUI]} also +1 damage this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder strikeAtTheTrueFlesh(String id) {
        return CombatCardHelpers.combatCard(id, "Strike at the True Flesh", "qui", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(trueFleshEffect(id + ":qui", 0))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), CombatShard1StubHelpers::hasDeclaredMeleeWeaponStrike))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(trueFleshEffect(id + ":QUI", 1))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), CombatShard1StubHelpers::hasDeclaredMeleeWeaponStrike))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Stunt Cycle} ({@code 101888}): only at long range; {@code [pot]} Strike: 3R
     * damage + prevent 1 damage from opponent's strike; {@code [POT]} 4R damage + prevent 2 damage;
     * opposing minion with Celerity may burn 1 blood to prevent all damage from this strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stuntCycle(String id) {
        String selfPrev1 = id + ":self_prev_1";
        String selfPrev2 = id + ":self_prev_2";
        String celPrev = id + ":cel_prevent";
        return CombatCardHelpers.combatCard(id, "Stunt Cycle", "pot", null, 0, false)
                .combatEffect(CombatEffectDefinition.builder(selfPrev1)
                        .duration(CombatEffectDuration.STRIKE)
                        .preventionSpec(DamagePreventionSpec.builder("stunt_prev")
                                .amount(1)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION)
                                .duration(CombatEffectDuration.STRIKE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .combatEffect(CombatEffectDefinition.builder(selfPrev2)
                        .duration(CombatEffectDuration.STRIKE)
                        .preventionSpec(DamagePreventionSpec.builder("stunt_prev")
                                .amount(2)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION)
                                .duration(CombatEffectDuration.STRIKE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .combatEffect(CombatEffectDefinition.builder(celPrev)
                        .duration(CombatEffectDuration.STRIKE)
                        .preventionSpec(DamagePreventionSpec.builder("cel_prevent")
                                .amount(Integer.MAX_VALUE)
                                .allowedTypes(DamageType.NORMAL)
                                .allowedSources(DamageSourceKind.MINION)
                                .duration(CombatEffectDuration.STRIKE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .bloodCost(1)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatShard5StubHelpers.stuntCycleEffect(id + ":pot", 3, selfPrev1, celPrev))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReady(), CombatCardHelpers.atRange_Wave23(CombatRange.LONG)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatShard5StubHelpers.stuntCycleEffect(id + ":POT", 4, selfPrev2, celPrev))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(isReady(), CombatCardHelpers.atRange_Wave23(CombatRange.LONG)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Stutter-Step} ({@code 101889}): {@code [cel]} Strike: dodge; {@code [CEL]} at
     * close range, initial strike only, no additional strikes this round: Strike: hand strike and
     * dodge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder stutterStep(String id) {
        return CombatCardHelpers.combatCard(id, "Stutter-Step", "cel", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("cel"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":CEL")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .additionalStrikesForbidden(true)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        id + ":CEL:s", 0, DamageType.NORMAL, false, false, false))
                                .onAttach((game, combat, eff) ->
                                        CombatShard5StubHelpers.attachStutterStepSuperior(combat, eff))
                                .build())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(CombatShard5StubHelpers::canPlayStutterStepSuperior)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Summon Spirit Beast} ({@code 101899}): X blood; {@code [ani]} Combat discard X
     * cards; {@code [spi]} Combat/Reaction move X animal retainers from ash heap to this vampire
     * with starting life (burn at end of minion phase); {@code [SPI]} same (burn after your next
     * minion phase).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder summonSpiritBeast(String id) {
        return CardBuilder.create(id)
                .name("Summon Spirit Beast")
                .type(CardTypes.COMBAT_REACTION)
                .disciplines("ani spi")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":discard")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatShard5StubHelpers.ALL_COMBAT_STEPS)
                                .initialUses(-1)
                                .onAttach((game, combat, eff) ->
                                        CombatShard5StubHelpers.resolveSummonSpiritBeastDiscard(game, eff))
                                .build())
                        .argument(CombatShard5StubHelpers.summonSpiritBeastDiscardArgument())
                        .variableBloodCost((game, av) -> CombatShard5StubHelpers.summonSpiritBeastVariableCost(av))
                        .assignable(vampireWith("ani"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subj -> {
                                    String raw = eff.optionalString(Attributes.TARGET_CARD)
                                            .or(() -> game.view().currentGameAction()
                                                    .flatMap(ga -> ga.optionalString(Attributes.TARGET_CARD)))
                                            .orElse("");
                                    CombatShard5StubHelpers.resolveSummonSpiritBeastRetainers(
                                            game, subj, raw, false);
                                })))
                        .argument(CombatShard5StubHelpers.summonSpiritBeastRetainerArgument())
                        .variableBloodCost((game, av) -> CombatShard5StubHelpers.summonSpiritBeastVariableCost(av))
                        .assignable(vampireWith("spi"))
                        .usable(isReadyToReact())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subj -> {
                                    String raw = eff.optionalString(Attributes.TARGET_CARD)
                                            .or(() -> game.view().currentGameAction()
                                                    .flatMap(ga -> ga.optionalString(Attributes.TARGET_CARD)))
                                            .orElse("");
                                    CombatShard5StubHelpers.resolveSummonSpiritBeastRetainers(
                                            game, subj, raw, true);
                                })))
                        .argument(CombatShard5StubHelpers.summonSpiritBeastRetainerArgument())
                        .variableBloodCost((game, av) -> CombatShard5StubHelpers.summonSpiritBeastVariableCost(av))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(isReadyToReact())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":spi_combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatShard5StubHelpers.ALL_COMBAT_STEPS)
                                .initialUses(-1)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subj ->
                                        CombatShard5StubHelpers.resolveSummonSpiritBeastRetainers(
                                                game, subj, eff.optionalString(Attributes.TARGET_CARD).orElse(""),
                                                false)))
                                .build())
                        .argument(CombatShard5StubHelpers.summonSpiritBeastRetainerArgument())
                        .variableBloodCost((game, av) -> CombatShard5StubHelpers.summonSpiritBeastVariableCost(av))
                        .assignable(vampireWith("spi"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":SPI_combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatShard5StubHelpers.ALL_COMBAT_STEPS)
                                .initialUses(-1)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subj ->
                                        CombatShard5StubHelpers.resolveSummonSpiritBeastRetainers(
                                                game, subj, eff.optionalString(Attributes.TARGET_CARD).orElse(""),
                                                true)))
                                .build())
                        .argument(CombatShard5StubHelpers.summonSpiritBeastRetainerArgument())
                        .variableBloodCost((game, av) -> CombatShard5StubHelpers.summonSpiritBeastVariableCost(av))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Supernatural Resistance} ({@code 101906}): burn option, Laibon with 3+ Orun
     * ({@code 101331}); lock an Orun to cancel an action card targeting this Laibon or a strike
     * card requiring a discipline other than {@code [cel]} or {@code [pot]}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder supernaturalResistance(String id) {
        return CardBuilder.create(id)
                .name("Supernatural Resistance")
                .type(CardTypes.COMBAT_REACTION)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .cancelWindow()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(
                                isReadyToReact(),
                                (game, subject) -> CombatShard5StubHelpers.hasThreeOrunAndUnlocked(subject)
                                        && CombatShard5StubHelpers.isSupernaturalResistanceActionTarget(game, subject)))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate(CombatShard5StubHelpers::resolveSupernaturalResistanceCancel))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> CombatShard5StubHelpers.hasThreeOrunAndUnlocked(subject)
                                        && CombatShard5StubHelpers.isSupernaturalResistanceStrikeTarget(game, subject)))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate(CombatShard5StubHelpers::resolveSupernaturalResistanceCancel));
    }

    /**
     * Builds {@code Swoop} ({@code 101918}): requires Flight, max 1/round; maneuver to close range
     * and +1 strength on initial strike this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder swoop(String id) {
        AttributeEffect initialStrikeStrength = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public boolean test(View host) {
                return host != null && host.game().view().currentCombat()
                        .map(c -> c.strikePass() == 0)
                        .orElse(false);
            }

            @Override
            public Value<String> alter(Value<String> current) {
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + 1), "Swoop (+1 initial strike strength)");
            }
        };
        return CombatCardHelpers.combatCard_Wave9(id, "Swoop", "fli", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":swoop")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .attributeEffect(initialStrikeStrength)
                                .onAttach((game, combat, eff) -> eff.subject()
                                        .ifPresent(s -> combat.markRoundUsedAction(s.id() + ":" + id))))
                        .assignable(allOf(isMinion(), CombatCardHelpers.hasFlight()))
                        .usable(notPlayedCombatCardInRound(id))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Sword of the Righteous} ({@code 101921}): 1 blood, before range, once per
     * combat, requires melee weapon; {@code [ani]} +1 damage with chosen melee weapon;
     * {@code [val]} +1 aggravated damage; {@code [VAL]} as above + prevent 1 damage this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder swordOfTheRighteous(String id) {
        BiPredicate<Game, View> hasMelee = (g, s) -> !CombatShard5StubHelpers.meleeWeaponsOn(s).isEmpty();
        BiPredicate<Game, View> usable = allOf(
                isReady(), canPayBlood(1), notPlayedCombatCardInCombat(id), hasMelee);
        return CombatCardHelpers.combatCard(id, "Sword of the Righteous", "val ani", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(swordRighteousEffect(id + ":ani", false, false))
                        .argument(CombatShard5StubHelpers.swordOfTheRighteousWeaponArgument())
                        .assignable(vampireWith("ani"))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(swordRighteousEffect(id + ":val", true, false))
                        .argument(CombatShard5StubHelpers.swordOfTheRighteousWeaponArgument())
                        .assignable(vampireWith("val"))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(swordRighteousEffect(id + ":VAL", true, true))
                        .argument(CombatShard5StubHelpers.swordOfTheRighteousWeaponArgument())
                        .assignable(vampireWithSuperior("val"))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition swordRighteousEffect(
            String defId, boolean aggravated, boolean preventOne) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach(CombatShard5StubHelpers::attachSwordOfTheRighteous)
                .onDamageQueued((game, combat, eff) ->
                        CombatShard5StubHelpers.applySwordOfTheRighteousOnDamageQueued(combat, eff));
        if (aggravated) {
            b.aggravatedMeleeWeapon(true);
        }
        if (preventOne) {
            b.preventionSpec(DamagePreventionSpec.builder("sword_prev")
                    .amount(1)
                    .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                    .allowedSources(
                            DamageSourceKind.MINION,
                            DamageSourceKind.RETAINER,
                            DamageSourceKind.CARD)
                    .duration(CombatEffectDuration.ROUND)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b.build();
    }

    /**
     * Builds {@code Sympathetic Agony} ({@code 101923}): {@code [chi][for]} if damage is
     * successfully inflicted on this vampire in a round, opposing minion cannot press that round;
     * {@code [CHI][FOR]} as above, and opposing minion cannot use additional strikes that round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder sympatheticAgony(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Sympathetic Agony", "chi for", null, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":opp_no_add")
                        .duration(CombatEffectDuration.ROUND)
                        .additionalStrikesForbidden(true)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(sympatheticAgonyEffect(id + ":inf", false))
                        .assignable(vampireWithAll("chi", "for"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(sympatheticAgonyEffect(id + ":sup", true))
                        .assignable(vampireWithAllSuperior("chi", "for"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition sympatheticAgonyEffect(String defId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(
                        CombatStep.BEFORE_RANGE,
                        CombatStep.DETERMINE_RANGE,
                        CombatStep.BEFORE_STRIKES,
                        CombatStep.CHOOSE_STRIKES,
                        CombatStep.RESOLVE_STRIKES,
                        CombatStep.DAMAGE_RESOLUTION,
                        CombatStep.GAIN_ADDITIONAL_STRIKE,
                        CombatStep.PRESS)
                .onAttach((game, combat, eff) ->
                        CombatShard5StubHelpers.applySympatheticAgonyLockout(game, combat, eff, superior))
                .onDamageInflicted((game, combat, eff, victimId, totalDamage, oppStrike, fromHand) -> {
                    if (totalDamage > 0 && eff.subjectId().map(victimId::equals).orElse(false)) {
                        CombatShard5StubHelpers.applySympatheticAgonyLockout(game, combat, eff, superior);
                    }
                })
                .build();
    }

    private static CombatEffectDefinition trueFleshEffect(String defId, int bonusDamage) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.RESOLVE_STRIKES)
                .onAttach((game, combat, eff) ->
                        CombatShard5StubHelpers.attachStrikeAtTheTrueFlesh(game, combat, eff, bonusDamage))
                .onDamageQueued((game, combat, eff) ->
                        CombatShard5StubHelpers.applyStrikeAtTheTrueFleshOnDamageQueued(combat, eff, bonusDamage))
                .build();
    }
}
