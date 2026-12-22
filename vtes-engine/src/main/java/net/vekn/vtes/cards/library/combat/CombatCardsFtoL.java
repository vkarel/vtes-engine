package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.CombatContinuationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Combat library card registrations (73 cards, alphabetical).
 */
public final class CombatCardsFtoL {

    private CombatCardsFtoL() {
    }

    /**
     * Registers part 1 of CombatCardsFtoL (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, fadeFromView("100688"));

        add(cards, CardBuilder.create("100693")
                .name("Fake Out")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100693:maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .delayReplacementAfterCombat()
                        .assignable(isMinion())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, farFatuus("100702"));

        add(cards, CardBuilder.create("100704")
                .name("Fast Hands")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.stealWeaponStrikeEffect("100704:inf", false))
                        .argument(LibraryCombatHelpers.opposingWeaponArgument())
                        .assignable(vampireWith("cel"))
                        .usable(allOf(
                                canPayBlood(1),
                                inCombatRange(CombatRange.CLOSE),
                                (game, subject) -> !LibraryCombatHelpers
                                        .opposingCombatantWeapons(game, subject).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.stealWeaponStrikeEffect("100704:sup", true))
                        .argument(LibraryCombatHelpers.opposingWeaponArgument())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(
                                canPayBlood(1),
                                inCombatRange(CombatRange.CLOSE),
                                (game, subject) -> !LibraryCombatHelpers
                                        .opposingCombatantWeapons(game, subject).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, fataAmria("100706"));

        add(cards, fearOfTheVoidBelow("100711"));

        add(cards, fireInTheBlood("100734"));

        add(cards, fistsOfDeath("100738"));

        add(cards, flamesOfTheNetherworld("100741"));

        add(cards, CardBuilder.create("100744")
                .name("Flash")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Flash [cel] (Maneuver)")
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Flash [cel] (Press)")
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Flash [CEL] (Maneuver + Optional Press)")
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .initialUses(-1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, fleshBond("100748"));

        add(cards, CardBuilder.create("100749")
                .name("Flesh of Marble")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100749:inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .initialUses(-1))
                        .assignable(vampireWith("pro"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100749:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .initialUses(-1))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Flesh of Marble [PRO] (Keep Aggravated on Mixed Damage)")
                        .combat(CombatEffectDefinition.builder("100749:sup_keep_agg")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .initialUses(-1)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    CombatEffectView sup = CombatCardHelpers.attachCombatSubEffect(
                                            game, combat, "100749:sup", CombatEffectDuration.COMBAT, sid, -1);
                                    sup.set(Attributes.FLESH_OF_MARBLE_KEEP_AGG, true);
                                })))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, fleshcraft("100750"));

        add(cards, flowWithinTheMountain("100751"));

        add(cards, focusTheBlood("100753"));

        add(cards, forearmBlock("100763"));

        add(cards, CardBuilder.create("100771")
                .name("Form of Mist")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("100771:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWith("pro"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100771:sce_sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) -> effectView.subjectId()
                                        .ifPresent(subId -> StandardGameActions
                                                .recordFormOfMistSuperiorUsed(combat, subId)))
                                .strikeDefinition(StrikeDefinition.builder("100771:sce_sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver(CombatShard3StubHelpers::resolveFormOfMistSuperior)
                                        .build()))
                        .assignable(vampireWithSuperior("pro"))
                        .usable((g, s) -> !StandardGameActions.isFormOfMistSuperiorUsed(g, s))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100771:sce_sup_continue")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) -> effectView.subjectId()
                                        .ifPresent(subId -> StandardGameActions
                                                .recordFormOfMistSuperiorUsed(combat, subId)))
                                .strikeDefinition(StrikeDefinition
                                        .builder("100771:sce_sup_continue", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .continueActionAfterCombat(true)
                                        .resolver(CombatShard3StubHelpers::resolveFormOfMistSuperior)
                                        .build()))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(
                                hasRawBlood(1),
                                StandardGameActions::canContinueWithFormOfMistSuperior,
                                (g, s) -> g.view().currentCombat()
                                        .map(c -> CombatShard3StubHelpers.canContinueBlockedAction(g, c, s))
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100772")
                .name("Form of the Ghost")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100772:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("pro"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100772:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102225")
                .name("Form of the Wolf")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Form of the Wolf"))
                        .assignable(vampireWith("pro"))
                        .usable(notPlayedCombatCardInCombat("102225"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Form of the Wolf")
                                .pressCurrentRoundOnly(true)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(notPlayedCombatCardInCombat("102225"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, fractura("100783"));

        add(cards, CardBuilder.create("100784")
                .name("Fractured Armament")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.destroyEquipmentStrikeEffect("100784:inf", false))
                        .argument(LibraryCombatHelpers.opposingEquipmentArgument())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(
                                inCombatRange(CombatRange.CLOSE),
                                (game, subject) -> !LibraryCombatHelpers
                                        .opposingCombatantEquipment(game, subject).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.destroyEquipmentStrikeEffect("100784:sup", true))
                        .argument(LibraryCombatHelpers.opposingEquipmentArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(
                                inCombatRange(CombatRange.CLOSE),
                                (game, subject) -> !LibraryCombatHelpers
                                        .opposingCombatantEquipment(game, subject).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, freeFight("100789"));

        add(cards, geminisMirror("100814"));

        add(cards, CardBuilder.create("100834")
                .name("Glancing Blow")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(isMinion())
                        .usable(hasOpposingMinionDamage())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, glaserRounds("100836"));

        add(cards, gleamOfRedEyes("100838"));

        add(cards, graspOfThePython("100850"));

        add(cards, groaningCorpse("100859"));

        add(cards, groundfighting("100861"));

        add(cards, growingFury("100862"));

        add(cards, hallOfMirrors("100879"));

        add(cards, haymaker("100900"));

        add(cards, heavensGate("100907"));

        add(cards, hellForLeather("100910"));

        add(cards, hexe("100915"));
    }

    /**
     * Registers part 2 of CombatCardsFtoL (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100918")
                .name("Hidden Strength")
                .type("Combat")
                .disciplines("for")
                .bloodCost("X")
                .combatEffect(CombatEffectDefinition.builder("100918:press")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.PRESS)
                        .pressGrant(PressGrant.builder("press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .variableBloodCost((g, av) -> av.optionalInteger(Attributes.BLOOD_TO_BURN, 0))
                        .assignable(vampireWith("for"))
                        .usable(allOf(
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                LibraryCombatHelpers::hasPreventableCombatDamageForFortitude))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .description("Choose X blood to spend on Hidden Strength")
                                .min(actionView -> 0)
                                .max(actionView -> CombatShard3StubHelpers.maxVariableBloodX(
                                        actionView.game(), actionView, "100918",
                                        Attributes.EFFECT_LEVEL_INFERIOR))
                                .unit("blood")
                                .build())
                        .evaluate((game, actionView) -> LibraryCombatHelpers.applyHiddenStrength(game, actionView, false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .variableBloodCost((g, av) -> av.optionalInteger(Attributes.BLOOD_TO_BURN, 0))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                LibraryCombatHelpers::hasPreventableCombatDamageForFortitude))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .description("Choose X blood to spend on Hidden Strength")
                                .min(actionView -> 0)
                                .max(actionView -> CombatShard3StubHelpers.maxVariableBloodX(
                                        actionView.game(), actionView, "100918",
                                        Attributes.EFFECT_LEVEL_SUPERIOR))
                                .unit("blood")
                                .build())
                        .evaluate((game, actionView) -> LibraryCombatHelpers.applyHiddenStrength(game, actionView, true))));

        add(cards, highGround("100925"));

        add(cards, CardBuilder.create("100934")
                .name("Horrid Form")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100934:inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Horrid Form"))
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100934:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Horrid Form")
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                        .build()))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, horridReality("100935"));

        add(cards, CardBuilder.create("102227")
                .name("Hunger of Marduk")
                .type("Combat")
                .clan("Banu Haqim")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102227:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .reusableInRound(true)
                                .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("102227:inf", 1)))
                        .assignable(allOf(vampireWith("tha"), hasClan(Clan.BANU_HAQIM)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102227:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .reusableInRound(true)
                                .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("102227:sup", 2)))
                        .assignable(allOf(vampireWithSuperior("tha"), hasClan(Clan.BANU_HAQIM)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102329")
                .name("Hunting the Quarry")
                .type("Combat")
                .path("Caine")
                .disciplines("cel tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102329:inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(subject -> {
                                            combat.set(Attributes.COMBAT_WOULD_END_BLOCKED, true);
                                            effect.optionalId(Attributes.SOURCE_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(card -> {
                                                        UUID oppId = combat.opposingMinionId(subject.id());
                                                        if (oppId != null && game.hasView(oppId)) {
                                                            View opp = game.getView(oppId);
                                                            card.set(Attributes.CONTROLLER, subject.controllerId());
                                                            card.moveTo(Region.IN_PLAY);
                                                            opp.attachView(card);
                                                            card.syncProvidedGameActions();
                                                            opp.reconcile();
                                                            game.view().player(subject.controllerId()).reconcile();
                                                            game.reconcile();
                                                        }
                                                    });
                                        })))
                        .assignable(allOf(vampireWithAny("cel", "tha"), hasPath("Caine")))
                        .usable(allOf(
                                StandardGameActions::canStartNewRoundAtEndOfCombat,
                                notPlayedCombatCardInCombat("102329")))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102329:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(subject -> {
                                            StandardGameActions.payBlood(subject, 1);
                                            combat.startNewRoundFromEndOfCombat();
                                        })))
                        .assignable(allOf(vampireWithAnySuperior("cel", "tha"), hasPath("Caine")))
                        .usable(allOf(
                                hasRawBlood(1),
                                StandardGameActions::canQueueCombatAtEndOfCombat,
                                notPlayedCombatCardInCombat("102329"),
                                (game, subject) -> game.view().currentCombat()
                                        .map(c -> !c.optionalBoolean(Attributes.COMBAT_WOULD_END_BLOCKED, false))
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102329:enter_combat")
                        .name("Hunting the Quarry: Burn to Enter Combat")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .enterCombat()
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject.controllerId().equals(provider.controllerId())
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                .filter(game::hasView)
                                .map(game::getView)
                                .map(target -> isReady().test(game, target)
                                        && !subject.controllerId().equals(target.controllerId()))
                                .orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> card
                                .optionalId(Attributes.ATTACHED_TO)
                                .ifPresent(targetId -> {
                                    av.set(Attributes.TARGET_MINION, targetId);
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                })))));

        add(cards, halitoNegro("102381"));

        add(cards, ignoreTheSearingFlames("100949"));

        add(cards, illusionsOfTheKindred("100954"));

        add(cards, immenseSize("100958"));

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
                                                && candidate.kind() != StrikeKind.NONE
                                                && !net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                                                .isDualHandAndMeleeWeaponStrike(game, candidate)
                                                ? Optional.of("Immortal Grapple allows only hand strikes at close range")
                                                : Optional.empty()))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(atCombatRange(CombatRange.CLOSE), notPlayedCombatCardInRound("100959")))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .forbidsStrike((game, combat, effect, striker, candidate) ->
                                        combat.range() == CombatRange.CLOSE
                                                && candidate.kind() != StrikeKind.HAND_STRIKE
                                                && candidate.kind() != StrikeKind.NONE
                                                && !net.vekn.vtes.cards.library.equipment.EquipmentShard1StubHelpersAtoC
                                                .isDualHandAndMeleeWeaponStrike(game, candidate)
                                                ? Optional.of("Immortal Grapple allows only hand strikes at close range")
                                                : Optional.empty())
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onAttach((game, combat, effect) ->
                                        CombatShard3StubHelpers.setNextRoundCloseIfNotNeutralGuard(combat)))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(atCombatRange(CombatRange.CLOSE), notPlayedCombatCardInRound("100959")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, imposingPhantasm("100962"));

        add(cards, imprison("100963"));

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
                                LibraryCombatHelpers::notPlayedImprovisedTacticsThisCombat))
                        .usable(StandardGameActions.handProviderUsable()))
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
                                LibraryCombatHelpers::notPlayedImprovisedTacticsThisCombat))
                        .usable(StandardGameActions.handProviderUsable()))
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
                                LibraryCombatHelpers::notPlayedImprovisedTacticsThisCombat))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, increasedStrength("100971"));

        add(cards, CardBuilder.create("100973")
                .name("Indomitability")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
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
                        .usable(hasPendingFortitudePreventableDamage())
                        .usable(StandardGameActions.handProviderUsable()))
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
                        .assignable(vampireWithSuperior("for"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, infection("100977"));

        add(cards, infernalPursuit("100980"));

        add(cards, inflict("100982"));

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
                        .usable(notPlayedCombatCardInCombat("100986"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100986:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, effect) -> {
                                    effect.set(Attributes.INNER_ESSENCE_DISCOUNT_READY, true);
                                    effect.subject().ifPresent(s -> StandardGameActions.gainBloodCapped(s, 1));
                                }))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(notPlayedCombatCardInCombat("100986"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, invokePoisonGlands("101005"));

        add(cards, invokingTheBeast("101006"));

        add(cards, theJones("101023"));

        add(cards, juaVema("101027"));

        add(cards, theKhabarHonor("101044"));

        add(cards, kingOfTheMountain("101057"));

        add(cards, kissOfCathari("102330"));

        add(cards, krakensKiss("101066"));

        add(cards, lamInto("101071"));

        add(cards, lapse("101072"));

        add(cards, leadFist("101077"));

        add(cards, leapfrog("101079"));

        add(cards, leatheryHide("101082"));

        add(cards, lessonsInTheSteel("101096"));

        add(cards, CardBuilder.create("101107")
                .name("Lightning Reflexes")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                        .assignable(vampireWith("cel"))
                        .usable(allOf(canPayBlood(1), canGainLimitedAdditionalStrike()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .limitedAdditionalStrike(true))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(
                                canPayBlood(1),
                                canGainLimitedAdditionalStrike(),
                                (game, subject) -> LibraryCombatHelpers.lightningReflexesMaxBurn(game, subject, null) >= 1))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .description("Choose X blood to burn for X limited additional strikes")
                                .min(av -> 1)
                                .max(av -> Math.max(1, LibraryCombatHelpers.lightningReflexesMaxBurn(
                                        av.game(),
                                        av.subject().orElse(null),
                                        av.provider().orElse(null))))
                                .unit("blood")
                                .build())
                        .evaluate((game, av) -> av.subject().ifPresent(subject -> {
                            CombatView combat = game.view().mandatoryCurrentCombat();
                            int requested = av.optionalInteger(Attributes.BLOOD_TO_BURN, 0);
                            int burned = Math.min(requested, subject.optionalInteger(Attributes.BLOOD, 0));
                            if (burned > 0) {
                                StandardGameActions.payBlood(subject, burned);
                                combat.addLimitedAdditionalStrikes(subject.id(), burned);
                            }
                        }))));
    }

    /**
     * Registers part 3 of CombatCardsFtoL (3 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, liquefyTheMortalCoil("101111"));

        add(cards, lovingAgony("101128"));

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
    }

    private static final String BANU_HAQIM_CLAN = "Banu Haqim";

    private static int countOrunOn(View subject) {
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && "101331".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    /**
     * Builds {@code Fade from View} ({@code 100688}): cost 1; {@code [obf]} press; {@code [OBF]} dodge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fadeFromView(String id) {
        return CombatCardHelpers.combatCard(id, "Fade from View", "obf", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":inf", PressDirection.EITHER), "obf", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":sup", CombatCardHelpers.BOTH_RANGES, false, null, false), "obf", true, 1, null));
    }

    /**
     * Builds {@code Far Fatuus} ({@code 100702}): cost 2, long range; {@code [chi]} Strike: 2R
     * damage; {@code [CHI]} as above and prevent all damage from opponent's strikes this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder farFatuus(String id) {
        String prevDefId = id + ":chi_prev";
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.LONG_ONLY)
                        .fixedDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            CombatCardHelpers.fixedDamageResolver(2, DamageType.NORMAL, false, false)
                                    .resolve(game, combat, striker, source, declared, opposing);
                            CombatCardHelpers.attachCombatSubEffect(
                                    game, combat, prevDefId, CombatEffectDuration.ROUND, striker.id(), -1);
                        })
                        .build());
        return CombatCardHelpers.combatCard_Wave9(id, "Far Fatuus", "chi", 2)
                .combatEffect(CombatEffectDefinition.builder(prevDefId)
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(-1)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(Integer.MAX_VALUE)
                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                .allowedSources(DamageSourceKind.MINION)
                                .usage(CombatGrantUsage.UNLIMITED)
                                .build()))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, false, false, false),
                        "chi", false, 2, CombatCardHelpers.atRange(CombatRange.LONG)))
                .gameAction(LibraryCardSupport.discOption(sup, "chi", true, 2, CombatCardHelpers.atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Fata Amria} ({@code 100706}): 1 blood; {@code [chi]} Combat undodgeable strike
     * attaching this card to opposing vampire (cannot play superior-discipline cards; may burn
     * during unlock phase instead of unlocking); {@code [CHI]} Reaction attach to acting vampire
     * on successful action directed at you or a card you control.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fataAmria(String id) {
        return CardBuilder.create(id)
                .name("Fata Amria")
                .type(CombatCardHelpers.COMBAT_REACT_TYPE)
                .disciplines("chi")
                .bloodCost(1)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CANNOT_PLAY_SUPERIOR_DISCIPLINES;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current.alter("true", "Fata Amria: cannot play cards requiring superior Disciplines");
                    }
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .undodgeable(true)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            UUID oppId = combat.opposingMinionId(striker.id());
                                            if (oppId != null && game.hasView(oppId)) {
                                                CombatShard3StubHelpers.attachFataAmriaInCombat(
                                                        game, striker, source, game.getView(oppId));
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), atCombatRange(CombatRange.CLOSE),
                                CombatCardHelpers.opposingIsVampire()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .usablePostAction()
                                .onAttach((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    if (isVampire().test(game, actor)) {
                                        LibraryCardSupport.attachEffectCardTo(game, eff, actor, actor.controllerId());
                                    }
                                }))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(
                                readyToReactWithBlood(1),
                                isDirectedAtController(),
                                (game, subject) -> game.view().currentAction()
                                        .filter(a -> a.outcome().filter(o -> o == ActionOutcome.SUCCESSFUL).isPresent()
                                                && isVampire().test(game, a.actingMinion()))
                                        .isPresent()))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_instead_unlock")
                        .name("Fata Amria: Burn Instead of Unlocking")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                        .usable(CombatShard3StubHelpers::canBurnFataAmriaInsteadOfUnlocking)
                        .evaluate(CombatShard3StubHelpers::resolveFataAmriaBurnInsteadOfUnlocking));
    }

    /**
     * Builds {@code Fear of the Void Below} ({@code 100711}): 1 blood (once/combat); {@code [obf]}
     * maneuver; {@code [dai]} before range: each round defaults to long range + 1 optional press
     * to end combat each round; {@code [DAI]} as above, and opponent's controller discards 1
     * random card each round during strike resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fearOfTheVoidBelow(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Fear of the Void Below", "dai obf", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInCombat(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fearOfTheVoidEffect(id + ":dai", false))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInCombat(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fearOfTheVoidEffect(id + ":DAI", true))
                        .assignable(vampireWithSuperior("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInCombat(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition fearOfTheVoidEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .pressGrant(PressGrant.builder("press_end")
                        .direction(PressDirection.END)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .onAttach((game, combat, eff) -> {
                    combat.setRange(CombatRange.LONG);
                    CombatShard3StubHelpers.applyFearOfTheVoidNextRoundLong(combat);
                })
                .onRoundEnd((game, combat, eff) -> CombatShard3StubHelpers.applyFearOfTheVoidNextRoundLong(combat));
        if (superior) {
            b.onStrikeResolve(CombatShard3StubHelpers::resolveFearOfTheVoidRandomDiscard);
        }
        return b.build();
    }

    /**
     * Builds {@code Fire in the Blood} ({@code 100734}): cost 1, before range; {@code [pot]} +1
     * strength for remainder of combat; {@code [POT]} +1 strength this round, increasing by +1
     * each subsequent round of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fireInTheBlood(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Fire in the Blood", "pot", 1)
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "Fire in the Blood (+1 strength)"),
                        "pot", false, 1, null))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .attributeEffect(CombatShard3StubHelpers.fireInTheBloodScalingStrength()),
                        "pot", true, 1, null));
    }

    /**
     * Builds {@code Fists of Death} ({@code 100738}): cost 1, before range;
     * {@code [pot]} +1 strength this combat; {@code [POT]} +2 strength this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fistsOfDeath(String id) {
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Fists of Death: +1 strength");
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 2, "Fists of Death: +2 strength");
        return CombatCardHelpers.combatCard(id, "Fists of Death", "pot", 1)
                .gameAction(CombatCardHelpers.discOption(inf, "pot", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(sup, "pot", true, 1, null));
    }

    /**
     * Builds {@code Flames of the Netherworld} ({@code 100741}): {@code [tha]} long range, burn 1
     * blood to strike 1R aggravated; {@code [dai]} 1 aggravated (close); {@code [DAI]} 1R aggravated.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder flamesOfTheNetherworld(String id) {
        CombatEffectDefinition.Builder thaEff = CombatCardHelpers.fixedStrikeEffect(
                        id + ":tha", 1, DamageType.AGGRAVATED, CombatCardHelpers.LONG_ONLY, false, false, false)
                .onAttach((game, combat, eff) -> eff.subject()
                        .ifPresent(s -> StandardGameActions.payBlood(s, 1)));
        return CombatCardHelpers.combatCard_Wave9(id, "Flames of the Netherworld", "dai tha", 0)
                .gameAction(LibraryCardSupport.discOption(thaEff, "tha", false, 0,
                        allOf(CombatCardHelpers.atRange(CombatRange.LONG), hasRawBlood(1))))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.fixedStrikeEffect(id + ":dai", 1, DamageType.AGGRAVATED, CombatCardHelpers.CLOSE_ONLY, false, false, false),
                        "dai", false, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.fixedStrikeEffect(id + ":sup", 1, DamageType.AGGRAVATED, CombatCardHelpers.BOTH_RANGES, false, false, false),
                        "dai", true, 0, null));
    }

    /**
     * Builds {@code Flesh Bond} ({@code 100748}): cost 1; {@code [ani]} 2R; {@code [ANI]} S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fleshBond(String id) {
        return CombatCardHelpers.combatCard(id, "Flesh Bond", "ani", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "ani", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":sup", false, false, false), "ani", true, 1, null));
    }

    /**
     * Builds {@code Fleshcraft} ({@code 100750}): {@code [vic]} Strike: 1 damage and attach to
     * opposing minion ({@code -1} stealth; bearer can burn as +1 stealth action); {@code [VIC]}
     * {@code -2} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fleshcraft(String id) {
        return CombatCardHelpers.combatCard(id, "Fleshcraft", "vic", null, 0, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -1, "Fleshcraft (-1 stealth)", Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -2, "Fleshcraft (-2 stealth)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.attachOnStrikeEffect(id + ":inf", 1, Attributes.EFFECT_LEVEL_INFERIOR, false),
                        "vic", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.attachOnStrikeEffect(id + ":sup", 1, Attributes.EFFECT_LEVEL_SUPERIOR, false),
                        "vic", true, 0, null))
                .providedGameAction(CombatCardHelpers.burnAttachedSelfAction(id, "Fleshcraft", 1));
    }

    /**
     * Builds {@code Flow Within the Mountain} ({@code 100751}): cost 1; {@code [tha]} press;
     * {@code [vis]} S:CE; {@code [VIS]} S:CE continuing action if blocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder flowWithinTheMountain(String id) {
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) ->
                                CombatShard3StubHelpers.resolveFlowWithinMountainSuperior(game, combat, striker))
                        .build());
        return CombatCardHelpers.combatCard(id, "Flow Within the Mountain", "vis tha", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":tha", PressDirection.EITHER), "tha", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":vis", false, false, false), "vis", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(sup, "vis", true, 1, null));
    }

    /**
     * Builds {@code Focus the Blood} ({@code 100753}): Banu Haqim; before range (once/combat);
     * put this card and 1 blood on this Banu Haqim; burn this card to reduce the cost of a combat
     * card played by 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder focusTheBlood(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Focus the Blood", null, BANU_HAQIM_CLAN, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":attach")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    View vamp = game.getView(sid);
                                    StandardGameActions.gainBloodCapped(vamp, 1);
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                card.set(Attributes.CONTROLLER, vamp.controllerId());
                                                vamp.attachView(card);
                                                card.syncProvidedGameActions();
                                                vamp.reconcile();
                                                game.view().player(vamp.controllerId()).reconcile();
                                                game.reconcile();
                                            });
                                }))
                                .build())
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discount")
                        .name("Focus the Blood: Burn for -1 Blood Cost")
                        .combat(CombatEffectDefinition.builder(id + ":discount_eff")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> {
                                    eff.set(Attributes.INNER_ESSENCE_DISCOUNT_READY, true);
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                                })
                                .build())
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Forearm Block} ({@code 100763}): Strike: prevent 2 damage from opposing
     * minion's next hand strike this round; if another round occurs, gets first strike on initial
     * strike next round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder forearmBlock(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Forearm Block", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY)
                                .onAttach((game, combat, eff) ->
                                        eff.set(Attributes.FOREARM_BLOCK_FIRST_STRIKE_ROUND, combat.round() + 1))
                                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (source != null) {
                                                source.set(Attributes.OPTION, "resolved");
                                            }
                                        })
                                        .build())
                                .onDamageQueued((game, combat, eff) ->
                                        CombatShard3StubHelpers.applyForearmBlockPrevention(combat, eff))
                                .build())
                        .assignable(isMinion())
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Fractura} ({@code 100783}): X blood; {@code [cel]} X is 0, strike: dodge;
     * {@code [str]} X additional strikes (limited) each round (hand strikes only); {@code [STR]}
     * as above, and +1 strength for the remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder fractura(String id) {
        return CardBuilder.create(id)
                .name("Fractura")
                .type(CombatCardHelpers.COMBAT_TYPE)
                .disciplines("str cel")
                .bloodCost("X")
                .combatEffect(CombatEffectDefinition.builder(id + ":lim")
                        .duration(CombatEffectDuration.COMBAT)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(true))
                .combatEffect(CombatEffectDefinition.builder(id + ":extra")
                        .duration(CombatEffectDuration.COMBAT)
                        .additionalStrikes(1)
                        .limitedAdditionalStrike(false))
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
                        .combat(fracturaStrEffect(id + ":str", false))
                        .variableBloodCost((g, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(),
                                (g, s) -> CombatShard3StubHelpers.canPayFracturaMinCost(g, s, false)))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(CombatShard3StubHelpers.fracturaXBloodArgument(false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fracturaStrEffect(id + ":STR", true))
                        .variableBloodCost((g, av) -> av.optionalInteger(Attributes.AMOUNT, 0))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(),
                                (g, s) -> CombatShard3StubHelpers.canPayFracturaMinCost(g, s, true)))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(CombatShard3StubHelpers.fracturaXBloodArgument(true)));
    }

    private static CombatEffectDefinition fracturaStrEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                        CombatStep.DAMAGE_RESOLUTION, CombatStep.GAIN_ADDITIONAL_STRIKE)
                .additionalStrikeCurrentRoundOnly(true)
                .onAttach(CombatShard3StubHelpers::attachFractura)
                .forbidsStrike((game, combat, eff, striker, candidate) ->
                        eff.subjectId().map(striker.id()::equals).orElse(false)
                                && combat.strikePass() > 0
                                && eff.optionalInteger(Attributes.COUNTERS, 0) > 0
                                && candidate.kind() != StrikeKind.HAND_STRIKE
                                && candidate.kind() != StrikeKind.NONE
                                ? Optional.of("Fractura additional strikes can only be hand strikes")
                                : Optional.empty());
        if (superior) {
            b.delta(Attributes.STRENGTH, 1, "+1 strength from Fractura");
        }
        return b.build();
    }

    /**
     * Builds {@code Free Fight} ({@code 100789}): before range; {@code [san]} lock this Blood
     * Brother and ready unlocked same-circle Blood Brothers (allowing swaps); {@code [SAN]} also
     * grants an optional press this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder freeFight(String id) {
        return CombatCardHelpers.combatCard(id, "Free Fight", "san", null, 0, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("free_fight_press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(freeFightEffect(id + ":san", false))
                        .argument(CombatShard3StubHelpers.freeFightCircleArgument())
                        .assignable(vampireWith("san"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(freeFightEffect(id + ":SAN", true))
                        .argument(CombatShard3StubHelpers.freeFightCircleArgument())
                        .assignable(vampireWithSuperior("san"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":swap")
                        .name("Free Fight: Swap Combatant")
                        .combat(CombatEffectDefinition.builder(id + ":swap_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach(CombatShard3StubHelpers::resolveFreeFightSwap)
                                .build())
                        .argument(CombatShard3StubHelpers.freeFightSwapArgument())
                        .assignable(isVampire())
                        .usable(CombatShard3StubHelpers::canUseFreeFightSwap));
    }

    private static CombatEffectDefinition freeFightEffect(String defId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) ->
                        CombatShard3StubHelpers.attachFreeFight(game, combat, eff, superior))
                .onCombatEnd((game, combat, eff) ->
                        CombatShard3StubHelpers.cleanupFreeFightOnCombatEnd(game, eff))
                .build();
    }

    /**
     * Builds {@code Gemini's Mirror} ({@code 100814}): 1 blood; {@code [obf]} Strike: dodge with
     * optional maneuver; {@code [OBF]} before range (once per combat): coin flip against incoming
     * strikes (tails negates strike; lasts until heads or end of combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder geminisMirror(String id) {
        return CombatCardHelpers.combatCard(id, "Gemini's Mirror", "obf", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.CHOOSE_STRIKES)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":OBF")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onDamageQueued(CombatShard3StubHelpers::applyGeminisMirrorOnDamageQueued)
                                .build())
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatModeInCombat(id + ":OBF")))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Glaser Rounds} ({@code 100836}): Ammo; before resolution of a gun's strike;
     * +2 damage each strike this combat; not usable the first time the gun is used in this combat
     * (max 1 ammo per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder glaserRounds(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Glaser Rounds", null, null, 0, false, false, false)
                .ammo()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.RESOLVE_STRIKES)
                                .onAttach(CombatShard3StubHelpers::attachGlaserRounds)
                                .onDamageQueued((game, combat, eff) ->
                                        CombatShard3StubHelpers.applyGlaserRoundsOnDamageQueued(combat, eff))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), CombatShard3StubHelpers::hasGlaserEligibleGun))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Gleam of Red Eyes} ({@code 100838}): {@code [pro]} press; {@code [PRO]} maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder gleamOfRedEyes(String id) {
        return CombatCardHelpers.combatCard(id, "Gleam of Red Eyes", "pro", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":inf", PressDirection.EITHER), "pro", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.maneuverEffect(id + ":sup", CombatRangeDirection.EITHER), "pro", true, 0, null));
    }

    /**
     * Builds {@code Grasp of the Python} ({@code 100850}): 1 blood; Grapple (close range);
     * {@code [ser]} hand strike + 1 optional press to continue; {@code [SER]} as above, and next
     * round is close range (skip determine range) with hand strikes only.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder graspOfThePython(String id) {
        String nextRoundLockId = id + ":next_round_lock";
        return CombatCardHelpers.combatCard_Wave19(id, "Grasp of the Python", "ser", null, 1, false, false, false)
                .grapple()
                .combatEffect(CombatEffectDefinition.builder(nextRoundLockId)
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .forbidsStrike((game, combat, eff, striker, candidate) ->
                                combat.round() == eff.optionalInteger(Attributes.COUNTERS, -1)
                                        && candidate.kind() != StrikeKind.HAND_STRIKE
                                        && candidate.kind() != StrikeKind.NONE
                                        ? Optional.of("Grasp of the Python: only hand strikes allowed this round")
                                        : Optional.empty()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(graspOfThePythonEffect(id + ":ser", nextRoundLockId, false))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(graspOfThePythonEffect(id + ":SER", nextRoundLockId, true))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition graspOfThePythonEffect(
            String defId, String nextRoundLockId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(LibraryCardSupport.handStrikeDefinition(defId + ":s", "100850", 0))
                .pressCurrentRoundOnly(true)
                .pressGrant(PressGrant.builder("press_continue")
                        .direction(PressDirection.CONTINUE)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        if (superior) {
            b.onAttach((game, combat, eff) -> {
                CombatShard3StubHelpers.setNextRoundCloseIfNotNeutralGuard(combat);
                CombatEffectView lock = CombatCardHelpers.attachCombatSubEffect(
                        game, combat, nextRoundLockId, CombatEffectDuration.COMBAT,
                        eff.subjectId().orElse(null), -1);
                lock.set(Attributes.COUNTERS, combat.round() + 1);
            });
        }
        return b.build();
    }

    /**
     * Builds {@code Groaning Corpse} ({@code 100859}): X blood (X = # Groaning Corpses already
     * played this combat), before range; {@code [thn]} opposing minion takes 1 environmental
     * damage each round during strike resolution at close range; {@code [THN]} 2 environmental
     * damage (max 1 superior/combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder groaningCorpse(String id) {
        return CardBuilder.create(id)
                .name("Groaning Corpse")
                .type(CombatCardHelpers.COMBAT_TYPE)
                .disciplines("thn")
                .bloodCost("X")
                .gameAction(CombatCardHelpers.discOption_Wave15(
                                groaningCorpseEffect(id + ":inf", id, 1),
                                "thn", false, 0,
                                (g, s) -> CombatShard3StubHelpers.canPayGroaningCorpseCost(g, s, false))
                        .variableBloodCost((g, av) -> CombatShard3StubHelpers.groaningCorpseVariableCost(g)))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                                groaningCorpseEffect(id + ":sup", id, 2),
                                "thn", true, 0,
                                allOf(notPlayedCombatModeInCombat(id + ":sup"),
                                        (g, s) -> CombatShard3StubHelpers.canPayGroaningCorpseCost(g, s, true)))
                        .variableBloodCost((g, av) -> CombatShard3StubHelpers.groaningCorpseVariableCost(g)));
    }

    private static CombatEffectDefinition.Builder groaningCorpseEffect(
            String defId, String cardId, int dmg) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(selfId -> {
                    if (combat.range() == CombatRange.CLOSE && combat.strikePass() == 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(combat.opposingMinionId(selfId))
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(selfId)
                                .sourceCardId(cardId)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(dmg)
                                .build());
                    }
                }));
    }

    /**
     * Builds {@code Groundfighting} ({@code 100861}): requires ready Anarch; do not replace until
     * after combat; maneuver or press, OR pay 1 blood to cancel a strike-restricting combat card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder groundfighting(String id) {
        return CombatCardHelpers.combatCard(id, "Groundfighting", null, null, 0, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Groundfighting (Maneuver)")
                        .delayReplacementAfterCombat()
                        .combat(CombatEffectDefinition.builder(id + ":maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Groundfighting (Press)")
                        .delayReplacementAfterCombat()
                        .combat(CombatEffectDefinition.builder(id + ":press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Groundfighting (Cancel Strike Restriction)")
                        .delayReplacementAfterCombat()
                        .cancelWindow()
                        .combat()
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                            if (av.parent() != null) {
                                av.parent().set(Attributes.COST_STILL_PAID, true);
                            }
                            av.cancelParent();
                        })
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReady(), hasRawBlood(1),
                                CombatShard3StubHelpers.opposingPlayingStrikeRestrictionCard()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Growing Fury} ({@code 100862}): not round 1; {@code [pot]} hand/melee +2; {@code [POT]} hand/melee +3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder growingFury(String id) {
        return CombatCardHelpers.combatCard(id, "Growing Fury", "pot", 0)
                .gameAction(CombatCardHelpers.discOption(
                                CombatCardHelpers.handOrMeleeBonusStrikeEffect(id + ":inf", 2),
                                "pot", false, 0, CombatCardHelpers.roundAtLeast(2))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument()))
                .gameAction(CombatCardHelpers.discOption(
                                CombatCardHelpers.handOrMeleeBonusStrikeEffect(id + ":sup", 3),
                                "pot", true, 0, CombatCardHelpers.roundAtLeast(2))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument()));
    }

    /**
     * Builds {@code Hálito Negro} ({@code 102381}): cost 1; {@code [obl]} or {@code [tha]} 2R
     * damage on opposing minion and 1R on all retainers on opposing minion;
     * {@code [OBL]} or {@code [THA]} 3R on opposing minion and 2R on all retainers.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder halitoNegro(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Hálito Negro", "obl tha", 1)
                .path("Death and the Soul")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(halitoStrikeEffect(id + ":inf", id, 2, 1))
                        .assignable(allOf(anyOf(vampireWith("obl"), vampireWith("tha")),
                                hasPath("Death and the Soul")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(halitoStrikeEffect(id + ":sup", id, 3, 2))
                        .assignable(allOf(anyOf(vampireWithSuperior("obl"), vampireWithSuperior("tha")),
                                hasPath("Death and the Soul")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition.Builder halitoStrikeEffect(
            String defId, String cardId, int minionDmg, int retainerDmg) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId, StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .fixedDamage(minionDmg)
                        .damageType(DamageType.NORMAL)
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
                                    .initialAmount(minionDmg)
                                    .build());
                            View opp = game.getView(oppId);
                            if (opp != null) {
                                for (View att : List.copyOf(opp.attachedViews())) {
                                    if (att.isInPlay() && !att.isContested() && CombatCardHelpers.isRetainerView(att)
                                            && att.optionalInteger(Attributes.LIFE, 0) > 0) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(att.id())
                                                .sourceKind(DamageSourceKind.MINION)
                                                .sourceEntityId(striker.id())
                                                .sourceCardId(cardId)
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(retainerDmg)
                                                .build());
                                    }
                                }
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code Hall of Mirrors} ({@code 100879}): round 1 only; {@code [chi]} Maneuver;
     * {@code [CHI]} burn 1 blood to cancel opposing minion's strike card (max 1 superior/combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hallOfMirrors(String id) {
        return CombatCardHelpers.combatCard(id, "Hall of Mirrors", "chi", null, 0, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.maneuverEffect(id + ":inf", CombatRangeDirection.EITHER),
                        "chi", false, 0, CombatCardHelpers.isCombatRound(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), hasRawBlood(1), CombatCardHelpers.isCombatRound(1),
                                notPlayedCombatModeInCombat(id + "_2"), CombatCardHelpers.opposingPlayingStrikeCard()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> {
                                StandardGameActions.payBlood(s, 1);
                                game.view().currentCombat()
                                        .ifPresent(c -> c.recordPlayedCombatMode(s.id(), id + "_2"));
                            });
                            av.cancelParent();
                        }));
    }

    /**
     * Builds {@code Haymaker} ({@code 100900}): after range at close range (not played last round);
     * initial strike is hand strike +1 damage, opposing minion gets initial first strike; whoever
     * inflicts strictly more damage this round gets an optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder haymaker(String id) {
        String oppFirstStrikeId = id + ":opp_fs";
        String winnerPressId = id + ":winner_press";
        String strikeDefId = id + ":s";
        return CombatCardHelpers.combatCard(id, "Haymaker", null, null, 0, false)
                .combatEffect(CombatEffectDefinition.builder(oppFirstStrikeId)
                        .duration(CombatEffectDuration.ROUND)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY)
                        .build())
                .combatEffect(CombatEffectDefinition.builder(winnerPressId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("haymaker_press")
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":haymaker")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .strikeDefinition(CombatCardHelpers.handStrikeDefinition(strikeDefId, id, 1))
                                .forbidsStrike((game, combat, eff, striker, candidate) ->
                                        eff.subjectId().map(striker.id()::equals).orElse(false)
                                                && combat.strikePass() == 0
                                                && candidate.kind() != StrikeKind.NONE
                                                && !strikeDefId.equals(candidate.strikeDefinitionId())
                                                ? Optional.of("Haymaker commits initial strike to hand strike +1 damage")
                                                : Optional.empty())
                                .onAttach((game, combat, eff) ->
                                        CombatShard3StubHelpers.attachHaymaker(game, combat, eff, oppFirstStrikeId))
                                .onPressStep((game, combat, eff) ->
                                        CombatShard3StubHelpers.grantHaymakerWinnerPress(game, combat, eff, winnerPressId))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), CombatCardHelpers.atRange_Wave23(CombatRange.CLOSE),
                                CombatShard3StubHelpers::canPlayHaymaker))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Heaven's Gate} ({@code 100907}): 1 blood, non-combatant ready unlocked vampire;
     * {@code [nec]} prevent 1 damage to an ally in combat; {@code [obe]} save an ally about to burn
     * (gain 1 life if 0, restricted this turn, end combat); {@code [OBE]} gain up to 2 life (capped)
     * and end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder heavensGate(String id) {
        return CombatCardHelpers.combatCard(id, "Heaven's Gate", "obe nec", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":nec")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach(CombatShard3StubHelpers::resolveHeavensGateNec)
                                .build())
                        .argument(CombatShard3StubHelpers.heavensGateNecTargetArgument())
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                (g, s) -> !CombatShard3StubHelpers.alliesWithPendingDamage(g).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(heavensGateObeEffect(id + ":obe", 1))
                        .argument(CombatShard3StubHelpers.heavensGateObeTargetArgument())
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                (g, s) -> !CombatShard3StubHelpers.dyingAlliesInCombat(g).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(heavensGateObeEffect(id + ":OBE", 2))
                        .argument(CombatShard3StubHelpers.heavensGateObeTargetArgument())
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                (g, s) -> !CombatShard3StubHelpers.dyingAlliesInCombat(g).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition heavensGateObeEffect(String defId, int lifeGain) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                .onAttach((game, combat, eff) ->
                        CombatShard3StubHelpers.resolveHeavensGateObe(game, combat, eff, lifeGain))
                .build();
    }

    /**
     * Builds {@code Hell-for-Leather} ({@code 100910}): requires Anarch, max 1 per discipline
     * per combat (combat-global); {@code [ani]} Strike: dodge + 1 limited additional strike;
     * {@code [cel]} 1 unlimited additional strike; {@code [obt]} if Anarch is ready and opponent
     * is not, opponent's controller burns 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hellForLeather(String id) {
        return CombatCardHelpers.combatCard(id, "Hell-for-Leather", "ani cel obt", null, 0, false, false, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ani")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":ani_dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    if (combat.canGainLimitedAdditionalStrike(s)) {
                                        combat.addLimitedAdditionalStrike(s);
                                    }
                                })))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(CombatShard3StubHelpers.notPlayedCombatModeGlobally(id + ":ani"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(1)
                                .limitedAdditionalStrike(false)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    if (combat.canGainAdditionalStrike(s)) {
                                        combat.addAdditionalStrikes(s, 1);
                                    }
                                })))
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                        .usable(CombatShard3StubHelpers.notPlayedCombatModeGlobally(id + ":cel"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obt")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    UUID oppId = combat.opposingMinionId(s);
                                    View opp = game.getView(oppId);
                                    StandardGameActions.payPool(game, game.view().player(opp.controllerId()), 2);
                                })))
                        .assignable(allOf(vampireWith("obt"), hasSect(Sect.ANARCH)))
                        .usable(allOf(CombatShard3StubHelpers.notPlayedCombatModeGlobally(id + ":obt"),
                                CombatCardHelpers.selfReadyAndOpponentNotReady()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Hexe} ({@code 100915}): 1 blood; {@code [dai]} strike: 2R damage;
     * {@code [str]} strike: 1R aggravated damage; {@code [STR]} as {@code [str]}, unpreventable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder hexe(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Hexe", "str dai", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.fixedRangedStrike(id + ":dai", id, 2, DamageType.NORMAL, false))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.fixedRangedStrike(id + ":str", id, 1, DamageType.AGGRAVATED, false))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.fixedRangedStrike(id + ":STR", id, 1, DamageType.AGGRAVATED, true))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code High Ground} ({@code 100925}): max 1 per round; maneuver to long range, or if
     * bearer has Flight and opponent does not, play before range to set range to long.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder highGround(String id) {
        BiPredicate<Game, View> flightAdvantage = (game, subject) -> {
            if (game == null || subject == null || !CombatCardHelpers.hasFlight().test(game, subject)) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(subject.id()) || combat.isRangeSetThisRound()) {
                return false;
            }
            View opp = game.getView(combat.opposingMinionId(subject.id()));
            return opp != null && !CombatCardHelpers.hasFlight().test(game, opp);
        };
        CombatEffectDefinition.Builder man = CombatCardHelpers.maneuverEffect(id + ":man", CombatRangeDirection.LONG);
        CombatEffectDefinition.Builder setLong = CombatCardHelpers.setRangeEffect(id + ":flight", CombatRange.LONG, 0, null);
        return CombatCardHelpers.combatCard(id, "High Ground", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(man)
                        .assignable(isMinion())
                        .usable(notPlayedCombatCardInRound(id))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(setLong)
                        .assignable(isMinion())
                        .usable(allOf(notPlayedCombatCardInRound(id), flightAdvantage))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Horrid Reality} ({@code 100935}): 2 blood, before range; {@code [chi]} equip
     * first weapon from library for free (burns at end of combat); {@code [CHI]} shuffles weapon
     * back into library at end of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder horridReality(String id) {
        return CombatCardHelpers.combatCard(id, "Horrid Reality", "chi", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(horridRealityEffect(id + ":chi", false))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(2)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(horridRealityEffect(id + ":CHI", true))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(2)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition horridRealityEffect(String defId, boolean shuffleOnEnd) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach(CombatShard3StubHelpers::attachHorridReality)
                .onCombatEnd((game, combat, eff) ->
                        CombatShard3StubHelpers.endHorridReality(game, eff, shuffleOnEnd))
                .build();
    }

    /**
     * Builds {@code Ignore the Searing Flames} ({@code 100949}): {@code [ser]} treat strike agg as normal;
     * {@code [dai]} prevent all agg from strike; {@code [DAI]} burn 1 raw blood, immune to agg this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ignoreTheSearingFlames(String id) {
        CombatEffectDefinition.Builder ser = CombatEffectDefinition.builder(id + ":ser")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .treatStrikeAggravatedAsNormal(true);
        CombatEffectDefinition.Builder daiInf = CombatEffectDefinition.builder(id + ":dai")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(DamagePreventionSpec.builder("prevent_agg")
                        .amount(Integer.MAX_VALUE)
                        .allowedTypes(DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.UNLIMITED)
                        .build());
        CombatEffectDefinition.Builder daiSup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS,
                        CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                .immuneToAggravatedDamage(true)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> StandardGameActions.payBlood(s, 1)));
        return CombatCardHelpers.combatCard(id, "Ignore the Searing Flames", "dai ser", 0)
                .gameAction(CombatCardHelpers.discOption(ser, "ser", false, 0,
                        hasPendingDamageFromSource(DamageSourceKind.MINION, DamageType.AGGRAVATED)))
                .gameAction(CombatCardHelpers.discOption(daiInf, "dai", false, 0,
                        hasPendingDamageFromSource(DamageSourceKind.MINION, DamageType.AGGRAVATED)))
                .gameAction(CombatCardHelpers.discOption(daiSup, "dai", true, 0, hasRawBlood(1)));
    }

    private static CombatEffectDefinition illusionsEffect(String defId, boolean fullCapacity) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> {
                    combat.set(Attributes.ILLUSIONS_OF_THE_KINDRED_PENDING, eff.id().toString());
                    combat.enterEndOfCombat();
                })
                .onCombatEnd((game, combat, eff) ->
                        CombatShard3StubHelpers.resolveIllusionsOfTheKindredOnCombatEnd(
                                game, combat, eff, fullCapacity))
                .build();
    }

    /**
     * Builds {@code Illusions of the Kindred} ({@code 100954}): 2 blood, before range;
     * {@code [chi]} end combat, move bottom crypt card to ready with floor(cap/2) blood (removed
     * after combat) and queue new combat; {@code [CHI]} gains full capacity blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder illusionsOfTheKindred(String id) {
        BiPredicate<Game, View> hasCrypt = (g, s) -> !g.view().player(s.controllerId()).crypt().isEmpty();
        BiPredicate<Game, View> noQueued = (g, s) -> !CombatContinuationActions.hasQueuedCombat(g);
        return CombatCardHelpers.combatCard(id, "Illusions of the Kindred", "chi", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(illusionsEffect(id + ":chi", false))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(2), hasCrypt, noQueued))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(illusionsEffect(id + ":CHI", true))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(2), hasCrypt, noQueued))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Immense Size} ({@code 100958}): before range (once/combat); {@code [vic]}
     * opposing minion cannot play grapple cards this combat; {@code [VIC]} as above, with 1
     * optional press this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder immenseSize(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Immense Size", "vic", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(immenseSizeEffect(id + ":vic", false))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(immenseSizeEffect(id + ":VIC", true))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition immenseSizeEffect(String defId, boolean withPress) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .forbidsGrappleCards(true);
        if (withPress) {
            b.pressCurrentRoundOnly(true)
                    .pressGrant(PressGrant.builder("press")
                            .direction(PressDirection.EITHER)
                            .usage(CombatGrantUsage.SINGLE_USE)
                            .build());
        }
        return b.build();
    }

    /**
     * Builds {@code Imposing Phantasm} ({@code 100962}): 1 blood, before range, once per combat;
     * {@code [chi]} +1 strength this combat (after combat, if opponent ready, heals blood/life
     * lost to damage this combat); {@code [CHI]} as above + 1 limited additional strike this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder imposingPhantasm(String id) {
        return CombatCardHelpers.combatCard(id, "Imposing Phantasm", "chi", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(imposingPhantasmEffect(id + ":chi", false))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInCombat(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(imposingPhantasmEffect(id + ":CHI", true))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInCombat(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition imposingPhantasmEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Imposing Phantasm (+1 strength)")
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    if (superior && combat.canGainLimitedAdditionalStrike(sid)) {
                        combat.addLimitedAdditionalStrike(sid);
                    }
                }))
                .onCombatEnd((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    UUID oppId = combat.opposingMinionId(sid);
                    if (oppId == null || !game.hasView(oppId)) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY
                            || combat.pendingRegionChange(oppId).isPresent()) {
                        return;
                    }
                    int lost = combat.bloodLostToDamageThisCombat(oppId);
                    if (lost <= 0) {
                        return;
                    }
                    if (isAlly().test(game, opp) || isImbued().test(game, opp)) {
                        opp.set(Attributes.LIFE, opp.optionalInteger(Attributes.LIFE, 0) + lost);
                    } else {
                        StandardGameActions.gainBloodCapped(opp, lost);
                    }
                }));
        if (superior) {
            b.additionalStrikes(1)
                    .limitedAdditionalStrike(true)
                    .additionalStrikeCurrentRoundOnly(true);
        }
        return b.build();
    }

    /**
     * Builds {@code Imprison} ({@code 100963}): {@code [jud]} Combat (2 conviction) — before
     * range; for the remainder of combat the opposing monster cannot maneuver or press to
     * continue, and strikes other than Strike: Combat Ends cost it an additional blood or life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder imprison(String id) {
        CombatEffectDefinition debuffDef = CombatEffectDefinition.builder(id + ":debuff")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(-1)
                .maneuverToLongForbidden(true)
                .maneuverToCloseForbidden(true)
                .pressToContinueForbidden(true)
                .strikeDeclarationExtraCost(1)
                .allowsOptionalNoStrike(true)
                .costModifier(CombatShard3StubHelpers::imprisonStrikeCardCostModifier)
                .build();
        return CardBuilder.create(id)
                .name("Imprison")
                .type("Combat")
                .disciplines("jud")
                .convictionCost(2)
                .combatEffect(debuffDef)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .combat(CombatEffectDefinition.builder(id)
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .filter(combat::isCombatant)
                                        .map(combat::opposingMinionId)
                                        .filter(oppId -> oppId != null && game.hasView(oppId))
                                        .ifPresent(oppId -> {
                                            CombatEffectView.builder(game)
                                                    .combatId(combat.id())
                                                    .definitionId(id + ":debuff")
                                                    .duration(CombatEffectDuration.COMBAT)
                                                    .usesRemaining(-1)
                                                    .index(combat.nextEffectSequence())
                                                    .subjectId(oppId)
                                                    .cardId(id)
                                                    .build();
                                            combat.reconcile();
                                        })))
                        .assignable(imbuedWith("jud"))
                        .usable(allOf(
                                canPayConviction(2),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> subject != null && c.isCombatant(subject.id()))
                                        .map(c -> c.opposingMinionId(subject.id()))
                                        .filter(oppId -> oppId != null && game.hasView(oppId))
                                        .map(game::getView)
                                        .map(opp -> !isImbued().test(game, opp))
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Increased Strength} ({@code 100971}): before range; {@code [pot]} Potence
     * damaging strikes made by this vampire inflict +1 damage this combat; {@code [POT]} +2
     * damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder increasedStrength(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Increased Strength", "pot", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(increasedStrengthEffect(id + ":pot", 1))
                        .assignable(vampireWith("pot"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(increasedStrengthEffect(id + ":POT", 2))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition increasedStrengthEffect(String defId, int bonus) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onDamageQueued((game, combat, eff) ->
                        CombatShard3StubHelpers.applyIncreasedStrengthBonus(game, combat, eff, bonus))
                .build();
    }

    /**
     * Builds {@code Infection} ({@code 100977}): 2 blood; {@code [for]} prevent all damage from
     * opponent's strikes this round; {@code [thn]} non-combatant prevent all damage to a ghoul in
     * combat; {@code [THN]} end of round after inflicting damage -> attach to opposing vampire
     * (cannot block this vampire).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder infection(String id) {
        return CombatCardHelpers.combatCard(id, "Infection", "thn for", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.UNLIMITED)
                                        .build())
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(2),
                                CombatShard3StubHelpers.hasFortitudePreventableOpposingStrikeDamage()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":thn")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach(CombatShard3StubHelpers::resolveInfectionThn)
                                .build())
                        .argument(CombatShard3StubHelpers.ghoulInCombatArgument())
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(2),
                                (g, s) -> !CombatShard3StubHelpers.ghoulsWithPendingDamageInCombat(g).isEmpty()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":THN")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    CombatCardHelpers.attachCombatCardToTarget_Wave23(game, eff, oppId, card ->
                                            card.set(Attributes.INFECTION_CANNOT_BLOCK_ACTOR, sid));
                                }))
                                .build())
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(2),
                                CombatCardHelpers.opposingIsVampire(),
                                (g, s) -> g.view().currentCombat()
                                        .filter(c -> c.isCombatant(s.id()))
                                        .map(c -> c.damageInflictedThisRound(c.opposingMinionId(s.id())) > 0)
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Infernal Pursuit} ({@code 100980}): {@code [cel]} press; {@code [CEL]} for
     * the remainder of combat, each time you replace a card, draw an additional card and discard
     * down to hand size.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder infernalPursuit(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Infernal Pursuit", "cel", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("cel"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":CEL")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    PlayerView ctrl = game.view().player(combat.controllerOf(sid));
                                    String existing = combat.optionalString(Attributes.INFERNAL_PURSUIT_PLAYERS)
                                            .orElse("");
                                    String updated = existing.isBlank()
                                            ? ctrl.id().toString()
                                            : existing + "," + ctrl.id();
                                    combat.set(Attributes.INFERNAL_PURSUIT_PLAYERS, updated);
                                }))
                                .build())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Inflict} ({@code 100982}): {@code [mar]} Combat (1 conviction) — before
     * range; for the remainder of combat, damage inflicted on this Imbued by hand strikes,
     * melee weapon strikes, or retainers is also inflicted on the striking minion or
     * damage-dealing retainer, even if prevented.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder inflict(String id) {
        return CardBuilder.create(id)
                .name("Inflict")
                .type("Combat")
                .disciplines("mar")
                .convictionCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .combat(CombatEffectDefinition.builder(id)
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onDamageQueued((game, combat, eff) ->
                                        CombatShard3StubHelpers.applyInflictReflection(game, combat, eff, id)))
                        .assignable(imbuedWith("mar"))
                        .usable(canPayConviction(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Invoke Poison Glands} ({@code 101005}): Reflex; {@code [abo]} Reflex cancel
     * frenzy card; {@code [abo]} hand strike at +1 damage; {@code [ABO]} hand strike at +X damage
     * (X = Orun on this vampire) OR strike: burn opposing animal or mortal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder invokePoisonGlands(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Invoke Poison Glands", "abo", null, 0, true, false, false)
                .gameAction(CombatCardHelpers.reflexCancelFrenzy("abo", 0))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":abo")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(LibraryCardSupport.handStrikeDefinition(id + ":abo_s", id, 1))
                                .build())
                        .assignable(vampireWith("abo"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Invoke Poison Glands [ABO] (Hand Strike +Orun)")
                        .combat(CombatEffectDefinition.builder(id + ":ABO_hand")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_hand", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            int orun = countOrunOn(striker);
                                            int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                                                    + combat.handStrikeDamageBonus(striker.id()) + orun);
                                            if (dmg > 0) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId(id)
                                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                                        .initialAmount(dmg)
                                                        .fromHandStrike(true)
                                                        .build());
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("abo"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Invoke Poison Glands [ABO] (Burn Animal or Mortal)")
                        .combat(CombatEffectDefinition.builder(id + ":ABO_burn")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_burn", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                                            if (CombatShard3StubHelpers.isAnimalOrMortal(game, opp)) {
                                                combat.recordPendingRegionChange(new PendingRegionChange(
                                                        opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), CombatShard3StubHelpers.opposingIsAnimalOrMortal()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Invoking the Beast} ({@code 101006}): Reflex; {@code [abo][REFLEX]} cancel a
     * frenzy card played on this vampire; {@code [abo]} before range, max 1/combat: {@code +1}
     * strength this combat; {@code [ABO]} as above with 1 optional press this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder invokingTheBeast(String id) {
        return CombatCardHelpers.combatCard(id, "Invoking the Beast", "abo", null, 0, false, true, false)
                .gameAction(CombatCardHelpers.cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "Invoking the Beast (+1 strength)"),
                        "abo", false, 0, notPlayedCombatCardInCombat(id)))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "Invoking the Beast (+1 strength)")
                                .pressCurrentRoundOnly(true)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()),
                        "abo", true, 0, notPlayedCombatCardInCombat(id)));
    }

    /**
     * Builds {@code Jua Vema} ({@code 101027}): {@code [for]} treats aggravated damage as normal
     * this round; {@code [FOR]} as above for remainder of the action if you lock an Aye on him
     * or her.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder juaVema(String id) {
        CombatStep[] allSteps = {
                CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS,
                CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT
        };
        return CombatCardHelpers.combatCard_Wave19(id, "Jua Vema", "for", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(allSteps)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":FOR")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(allSteps)
                                .treatAggravatedAsNormal(true)
                                .onAttach(CombatShard3StubHelpers::attachJuaVemaSuperior)
                                .build())
                        .argument(CombatShard3StubHelpers.unlockedAyeArgument())
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), (game, subject) -> CombatCardHelpers.findUnlockedAye(subject).isPresent()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code King of the Mountain} ({@code 101057}): 2 blood; {@code [for]} prevent all
     * damage from opposing minion's strike (destroys melee weapon if used); {@code [FOR]} after
     * range before strikes: if opponent inflicts hand-strike damage this round, deals equal
     * environmental damage back to opponent.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kingOfTheMountain(String id) {
        return CombatCardHelpers.combatCard(id, "King of the Mountain", "for", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach(CombatShard3StubHelpers::resolveKingOfTheMountainInf)
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(2),
                                CombatShard3StubHelpers.hasFortitudePreventableOpposingStrikeDamage()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":FOR")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .onDamageQueued((game, combat, eff) ->
                                        CombatShard3StubHelpers.applyKingOfTheMountainReflection(game, combat, eff, id))
                                .build())
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), canPayBlood(2)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Kiss of Cathari} ({@code 102330}): 1 blood; requires Path of Cathari;
     * {@code [obf]} or {@code [pre]} Strike: combat ends; {@code [OBF]} or {@code [PRE]} as above
     * and after combat ends, if at close range and not dodged, stun opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kissOfCathari(String id) {
        return CardBuilder.create(id)
                .name("Kiss of Cathari")
                .type("Combat")
                .path("Cathari")
                .disciplines("obf pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(kissOfCathariInfEffect(id + ":obf"))
                        .assignable(allOf(vampireWith("obf"), hasPath("Cathari")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(kissOfCathariSupEffect(id + ":OBF"))
                        .assignable(allOf(vampireWithSuperior("obf"), hasPath("Cathari")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(kissOfCathariInfEffect(id + ":pre"))
                        .assignable(allOf(vampireWith("pre"), hasPath("Cathari")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(kissOfCathariSupEffect(id + ":PRE"))
                        .assignable(allOf(vampireWithSuperior("pre"), hasPath("Cathari")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition.Builder kissOfCathariInfEffect(String defId) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .build());
    }

    private static CombatEffectDefinition.Builder kissOfCathariSupEffect(String defId) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() != StrikeKind.DODGE
                                    && combat.range() == CombatRange.CLOSE
                                    && source != null) {
                                source.set(Attributes.TARGET_MINION, combat.opposingMinionId(striker.id()));
                            }
                        })
                        .build())
                .onCombatEnd((game, combat, effect) -> {
                    if (CombatContinuationActions.hasQueuedCombat(game)
                            || game.view().optionalBoolean("queuedCombatAfterAction", false)
                            || combat.round() != effect.optionalInteger(Attributes.PLAYED_ROUND, 1)) {
                        return;
                    }
                    effect.optionalId(Attributes.TARGET_MINION)
                            .filter(game::hasView)
                            .map(game::getView)
                            .filter(View::isInPlay)
                            .ifPresent(opp -> {
                                opp.set(Attributes.LOCKED, true);
                                opp.set(Attributes.STUN_COUNTERS,
                                        opp.optionalInteger(Attributes.STUN_COUNTERS, 0) + 1);
                            });
                });
    }

    /**
     * Builds {@code Kraken's Kiss} ({@code 101066}): 1 blood; {@code [vic]} Strike: strength+1
     * ranged damage (torpor if taking 4+ post-play damage); {@code [VIC]} as above + optional press
     * to continue this round + once-per-round ranged steal 2 blood/life strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder krakensKiss(String id) {
        return CombatCardHelpers.combatCard(id, "Kraken's Kiss", "vic", null, 1, false)
                .combatEffect(CombatEffectDefinition.builder(id + ":torpor_watch")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .onDamageInflicted((game, combat, eff, victimId, totalDamage, oppStrike, fromHand) ->
                                CombatShard3StubHelpers.onKrakensKissDamageInflicted(combat, eff, victimId, totalDamage)))
                .combatEffect(CombatEffectDefinition.builder(id + ":press")
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("kraken_press")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder(id + ":steal_2")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition(id + ":steal_2", 2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(krakensKissEffect(id + ":vic", id, false))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(krakensKissEffect(id + ":VIC", id, true))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition krakensKissEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .onAttach((game, combat, eff) ->
                        CombatShard3StubHelpers.attachKrakensKiss(game, combat, eff, superior))
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            int dmg = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                            if (dmg > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(dmg)
                                        .build());
                            }
                        })
                        .build())
                .build();
    }

    /**
     * Builds {@code Lam Into} ({@code 101071}): requires Anarch, delayed replacement after combat;
     * hand or melee weapon strike: {@code [for]} +1 dmg + optional maneuver; {@code [pot]} +2 dmg;
     * {@code [vic]} +1 dmg + optional press (next round close range, skip determine range).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lamInto(String id) {
        return CombatCardHelpers.combatCard(id, "Lam Into", "for pot vic", null, 0, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterCombat()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":for", 1, 1, false, null)
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.CHOOSE_STRIKES)
                                .initialUses(-1)
                                .maneuverGrant(ManeuverGrant.builder("lam_maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("for")))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterCombat()
                        .combat(CombatCardHelpers.handOrMeleeBonusStrikeEffect(id + ":pot", 2))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("pot")))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterCombat()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":vic", 1, 1, false, PressDirection.EITHER)
                                .initialUses(-1)
                                .onAttach((game, combat, eff) ->
                                        CombatShard3StubHelpers.setNextRoundCloseIfNotNeutralGuard(combat)))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("vic")))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Lapse} ({@code 101072}): 2 blood, before range; {@code [pot]} +2 strength this
     * round; {@code [tem]} opposing minion cannot maneuver this round; {@code [TEM]} opposing
     * minion cannot strike during initial strike step this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lapse(String id) {
        String oppNoManeuverId = id + ":opp_no_man";
        return CombatCardHelpers.combatCard(id, "Lapse", "tem pot", null, 2, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppNoManeuverId)
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverToCloseForbidden(true)
                        .maneuverToLongForbidden(true))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":pot")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 2, "Lapse (+2 strength)"),
                        "pot", false, 2, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":tem")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        CombatCardHelpers.attachCombatSubEffect(game, combat, oppNoManeuverId,
                                                CombatEffectDuration.ROUND, combat.opposingMinionId(s), -1))),
                        "tem", false, 2, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":TEM")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .forbidsStrike((game, combat, eff, striker, candidate) ->
                                        combat.strikePass() == 0
                                                && candidate.kind() != StrikeKind.NONE
                                                && eff.subjectId().map(idSelf -> !idSelf.equals(striker.id())).orElse(false)
                                                ? Optional.of("Lapse [TEM] forbids initial strike this round")
                                                : Optional.empty()),
                        "tem", true, 2, null));
    }

    /**
     * Builds {@code Lead Fist} ({@code 101077}): {@code [tha]} hand strike +1; {@code [vis]} hand
     * strike +1 and once this round may burn 1 blood for a press to continue; {@code [VIS]} as
     * {@code [vis]} at +2 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder leadFist(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Lead Fist", "vis tha", 0)
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.handBonusStrikeEffect(id + ":tha", 1), "tha", false, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(leadFistStrikeEffect(id + ":vis", 1), "vis", false, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(leadFistStrikeEffect(id + ":sup", 2), "vis", true, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)));
    }

    private static CombatEffectDefinition.Builder leadFistStrikeEffect(String id, int bonus) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(-1)
                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                        id, bonus, DamageType.NORMAL, false, false, false))
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.CONTINUE)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .bloodCost(1)
                        .build());
    }

    /**
     * Builds {@code Leapfrog} ({@code 101079}): {@code [obf]} maneuver to long; {@code [spi]} maneuver; {@code [SPI]} S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder leapfrog(String id) {
        return CombatCardHelpers.combatCard(id, "Leapfrog", "spi obf", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.maneuverEffect(id + ":obf", CombatRangeDirection.LONG), "obf", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.maneuverEffect(id + ":spi", CombatRangeDirection.EITHER), "spi", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":sup", false, false, false), "spi", true, 0, null));
    }

    /**
     * Builds {@code Leathery Hide} ({@code 101082}): Gangrel antitribu, max 1 per round;
     * prevent 4 non-aggravated damage from opposing minion's strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder leatheryHide(String id) {
        CombatEffectDefinition.Builder eff = CombatCardHelpers.preventEffect(id + ":prev", 4, false, true);
        return CombatCardHelpers.combatCard(id, "Leathery Hide", null, 0)
                .clan("Gangrel antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eff)
                        .assignable(vampireOfClan(Clan.GANGREL_ANTITRIBU))
                        .usable(allOf(
                                hasPendingDamageFromSource(DamageSourceKind.MINION, DamageType.NORMAL),
                                notPlayedCombatCardInRound(id)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition lessonsEffect(String defId, boolean discardCard) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.GAIN_ADDITIONAL_STRIKE,
                        CombatStep.PRESS, CombatStep.END_OF_ROUND)
                .pressGrant(PressGrant.builder("lessons_press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .onAttach((game, combat, eff) ->
                        CombatShard3StubHelpers.attachLessonsInTheSteel(game, combat, eff, discardCard))
                .build();
    }

    /**
     * Builds {@code Lessons in the Steel} ({@code 101096}): once per round when damage is
     * successfully inflicted on this vampire; {@code [aus][for]} inspect opponent's hand + optional
     * press; {@code [AUS][FOR]} also discard a card of your choice from opponent's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lessonsInTheSteel(String id) {
        BiPredicate<Game, View> tookDamageThisRound = (g, s) -> g.view().currentCombat()
                .filter(c -> c.isCombatant(s.id()))
                .map(c -> c.damageInflictedThisRound(s.id()) > 0)
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "Lessons in the Steel", "aus for", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(lessonsEffect(id + ":aus_for", false))
                        .assignable(vampireWithAll("aus", "for"))
                        .usable(allOf(isReady(), notPlayedCombatCardInRound(id), tookDamageThisRound))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(lessonsEffect(id + ":AUS_FOR", true))
                        .argument(CombatShard3StubHelpers.opposingControllerHandCardArgument())
                        .assignable(vampireWithAllSuperior("aus", "for"))
                        .usable(allOf(isReady(), notPlayedCombatCardInRound(id), tookDamageThisRound))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Liquefy the Mortal Coil} ({@code 101111}): 2 blood; {@code [vic]} Strike: burn
     * opposing ally OR burn 3 blood from opposing younger vampire (if 0 blood after strike
     * resolves, end combat); {@code [VIC]} before range vs younger vampire: cannot strike this
     * round, next-round initial strike may diablerize the opposing younger vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder liquefyTheMortalCoil(String id) {
        BiPredicate<Game, View> vsYoungerVamp = (g, s) -> CombatCardHelpers.opposingCombatant_Wave23(g, s)
                .map(o -> isVampire().test(g, o) && CombatCardHelpers.capacityOf_Wave23(o) < CombatCardHelpers.capacityOf_Wave23(s)).orElse(false);
        BiPredicate<Game, View> vsAllyOrYounger = (g, s) -> CombatCardHelpers.opposingCombatant_Wave23(g, s)
                .map(o -> isAlly().test(g, o) || (isVampire().test(g, o) && CombatCardHelpers.capacityOf_Wave23(o) < CombatCardHelpers.capacityOf_Wave23(s)))
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "Liquefy the Mortal Coil", "vic", null, 2, false)
                .combatEffect(CombatShard3StubHelpers.liquefyDiablerieStrikeEffect(id))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":vic")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":vic:s", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                                            if (isAlly().test(game, opp)) {
                                                combat.recordPendingRegionChange(new PendingRegionChange(
                                                        opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                            } else if (isVampire().test(game, opp)
                                                    && CombatCardHelpers.capacityOf_Wave23(opp) < CombatCardHelpers.capacityOf_Wave23(striker)) {
                                                int burn = Math.min(3, opp.optionalInteger(Attributes.BLOOD, 0));
                                                if (burn > 0) {
                                                    StandardGameActions.payBlood(opp, burn);
                                                }
                                                if (opp.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                                    combat.markEndCombatAfterStrikeResolved();
                                                }
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(2), atCombatRange(CombatRange.CLOSE), vsAllyOrYounger))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":VIC")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .forbidsStrike((g, c, eff, m, s) ->
                                        eff.subjectId().map(m.id()::equals).orElse(false)
                                                && c.round() == eff.optionalInteger(Attributes.PLAYED_ROUND, 1)
                                                && s.kind() != StrikeKind.NONE
                                                ? Optional.of("Liquefy the Mortal Coil prevents striking this round")
                                                : Optional.empty())
                                .onAttach(CombatShard3StubHelpers::attachLiquefySuperior)
                                .build())
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canPayBlood(2), vsYoungerVamp))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Loving Agony} ({@code 101128}): cost 1, close range; {@code [ani]} hand strike
     * +1; {@code [val]} S:CE + 1 unpreventable damage after combat ends; {@code [VAL]} as
     * {@code [val]}, with optional burn 1 raw blood to unlock anytime before combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lovingAgony(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Loving Agony", "val ani", 1)
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.handBonusStrikeEffect(id + ":ani", 1),
                        "ani", false, 1, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatShard3StubHelpers.lovingAgonyValEffect(id + ":val", false, false),
                        "val", false, 1, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatShard3StubHelpers.lovingAgonyValEffect(id + ":sup", true, false),
                        "val", true, 1, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatShard3StubHelpers.lovingAgonyValEffect(id + ":sup_unlock", true, true),
                        "val", true, 1, allOf(
                                CombatCardHelpers.atRange(CombatRange.CLOSE),
                                (g, s) -> CombatShard3StubHelpers.canPayCardCostPlusRawBlood(
                                        g, s, id, 1, Attributes.EFFECT_LEVEL_SUPERIOR, 1))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":val_unlock")
                        .name("Loving Agony [VAL]: Burn 1 Blood to Unlock")
                        .combat(CombatEffectDefinition.builder(id + ":val_unlock_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> {
                                    eff.subject().ifPresent(s -> {
                                        StandardGameActions.payBlood(s, 1);
                                        s.set(Attributes.LOCKED, false);
                                    });
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(card -> {
                                                card.set(Attributes.LOVING_AGONY_UNLOCK_READY, (String) null);
                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                            });
                                })
                                .build())
                        .assignable(isVampire())
                        .usable(hasRawBlood(1))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.optionalBoolean(Attributes.LOVING_AGONY_UNLOCK_READY, false)
                                && subject != null
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code The Jones} ({@code 101023}): vs ally or younger vampire; {@code [ser]} Strike:
     * dodge with 1 optional press to end combat; {@code [SER]} cancel opposing minion's strike
     * card as it is played (max 1 superior/round).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theJones(String id) {
        BiPredicate<Game, View> vsAllyOrYounger = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .filter(opp -> opp.isContested()
                        || !"200712".equals(opp.optionalString(Attributes.CARD_ID).orElse(null)))
                .map(opp -> isAlly().test(game, opp)
                        || (isVampire().test(game, opp) && CombatCardHelpers.capacityOf(opp) < CombatCardHelpers.capacityOf(subject)))
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "The Jones", "ser", null, 0, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatCardHelpers.dodgeEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES,
                                false, PressDirection.END, false),
                        "ser", false, 0, vsAllyOrYounger))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), vsAllyOrYounger,
                                CombatShard3StubHelpers::canPlayTheJonesSuperior,
                                CombatCardHelpers.opposingPlayingStrikeCard()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> game.view().currentCombat()
                                    .ifPresent(c -> c.markRoundUsedAction(s.id() + ":" + id + ":sup")));
                            av.cancelParent();
                        }));
    }

    /**
     * Builds {@code The Khabar: Honor} ({@code 101044}): Banu Haqim; strike: hand strike at +3
     * damage (usable only if chosen for a contract on the opposing minion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theKhabarHonor(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "The Khabar: Honor", null, BANU_HAQIM_CLAN, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(LibraryCardSupport.handStrikeDefinition(id + ":s", id, 3))
                                .build())
                        .assignable(vampireOfClan(Clan.BANU_HAQIM))
                        .usable(allOf(isReady(), CombatShard3StubHelpers.isChosenForContractOnOpposingMinion()))
                        .usable(StandardGameActions.handProviderUsable()));
    }
}
