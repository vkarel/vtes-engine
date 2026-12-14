package net.vekn.vtes.cards.library.combat;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.atCombatRange;
import static net.vekn.vtes.cards.CardRequirements.canGainLimitedAdditionalStrike;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayConviction;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasOpposingMinionDamage;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasPendingDamage;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.imbuedWith;
import static net.vekn.vtes.cards.CardRequirements.inCombatRange;
import static net.vekn.vtes.cards.CardRequirements.inCombatRound;
import static net.vekn.vtes.cards.CardRequirements.inCombatStep;
import static net.vekn.vtes.cards.CardRequirements.inPhase;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isActivePlayer;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isDirectedAtController;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isPlayer;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notPlayedCombatCardInCombat;
import static net.vekn.vtes.cards.CardRequirements.readyToReactWithBlood;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAny;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAnySuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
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
                                                .opposingCombatantWeapons(game, subject).isEmpty())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.stealWeaponStrikeEffect("100704:sup", true))
                                .argument(LibraryCombatHelpers.opposingWeaponArgument())
                                .assignable(vampireWithSuperior("cel"))
                                .usable(allOf(
                                        canPayBlood(1),
                                        inCombatRange(CombatRange.CLOSE),
                                        (game, subject) -> !LibraryCombatHelpers
                                                .opposingCombatantWeapons(game, subject).isEmpty()))));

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
                                .assignable(vampireWith("cel")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .name("Flash [cel] (Press)")
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.PRESS)
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWith("cel")))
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
                                .assignable(vampireWithSuperior("cel"))));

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
                                .assignable(vampireWith("pro")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .onAttach((game, combat, effectView) -> effectView.subjectId()
                                                .ifPresent(subId -> StandardGameActions
                                                        .recordFormOfMistSuperiorUsed(combat, subId)))
                                        .strikeDefinition(StrikeDefinition.builder("100771:sce_sup", StrikeKind.COMBAT_ENDS)
                                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                                .resolver(StandardGameActions::resolveFormOfMistSuperiorStrike)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable((g, s) -> !StandardGameActions.isFormOfMistSuperiorUsed(g, s)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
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
                                                .resolver(StandardGameActions::resolveFormOfMistSuperiorStrike)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(allOf(canPayBlood(1), StandardGameActions::canContinueWithFormOfMistSuperior))));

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
                                .usable(notPlayedCombatCardInCombat("102225")))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .delta(Attributes.STRENGTH, 1, "+1 strength from Form of the Wolf")
                                        .pressGrant(PressGrant.builder("press")
                                                .direction(PressDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(vampireWithSuperior("pro"))
                                .usable(notPlayedCombatCardInCombat("102225"))));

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
                                                .opposingCombatantEquipment(game, subject).isEmpty())))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.destroyEquipmentStrikeEffect("100784:sup", true))
                                .argument(LibraryCombatHelpers.opposingEquipmentArgument())
                                .assignable(vampireWithSuperior("pot"))
                                .usable(allOf(
                                        inCombatRange(CombatRange.CLOSE),
                                        (game, subject) -> !LibraryCombatHelpers
                                                .opposingCombatantEquipment(game, subject).isEmpty()))));

        add(cards, freeFight("100789"));

        add(cards, geminisMirror("100814"));

        add(cards, CardBuilder.create("100834")
                        .name("Glancing Blow")
                        .type("Combat")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .delayedReplacementUntil(Phase.UNLOCK)
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                                .amount(1)
                                                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                                .allowedSources(DamageSourceKind.MINION)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(isMinion())
                                .usable(hasOpposingMinionDamage())));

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
                                .assignable(vampireWith("for"))
                                .usable(allOf(
                                        inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                        (game, subject) -> LibraryCombatHelpers.hasPreventableCombatDamageForFortitude(game)))
                                .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                        .min(actionView -> 0)
                                        .max(actionView -> actionView.subject()
                                                .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                                .orElse(0))
                                        .unit("blood")
                                        .build())
                                .evaluate((game, actionView) -> LibraryCombatHelpers.applyHiddenStrength(game, actionView, false)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat()
                                .assignable(vampireWithSuperior("for"))
                                .usable(allOf(
                                        inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                        (game, subject) -> LibraryCombatHelpers.hasPreventableCombatDamageForFortitude(game)))
                                .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                        .min(actionView -> 0)
                                        .max(actionView -> actionView.subject()
                                                .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                                .orElse(0))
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
                                .usable(canPayBlood(1)))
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
                                .usable(canPayBlood(1))));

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
                                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("102227:inf", 1)))
                                .assignable(allOf(vampireWith("tha"), hasClan("Banu Haqim"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102227:sup")
                                        .duration(CombatEffectDuration.ROUND)
                                        .usableSteps(CombatStep.BEFORE_RANGE)
                                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("102227:sup", 2)))
                                .assignable(allOf(vampireWithSuperior("tha"), hasClan("Banu Haqim")))));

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
                                                    subject.markUsedInCombat("102329");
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
                                                                    opp.reconcile();
                                                                }
                                                            });
                                                })))
                                .assignable(allOf(vampireWithAny("cel", "tha"), hasPath("Caine")))
                                .usable(allOf(
                                        StandardGameActions::canStartNewRoundAtEndOfCombat,
                                        (game, subject) -> !subject.isUsedInCombat("102329"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder("102329:sup")
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.END_OF_COMBAT)
                                        .initialUses(1)
                                        .onAttach((game, combat, effect) -> effect.subjectId()
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(subject -> {
                                                    subject.markUsedInCombat("102329");
                                                    StandardGameActions.payBlood(subject, 1);
                                                    combat.startNewRoundFromEndOfCombat();
                                                })))
                                .assignable(allOf(vampireWithAnySuperior("cel", "tha"), hasPath("Caine")))
                                .usable(allOf(
                                        canPayBlood(1),
                                        StandardGameActions::canQueueCombatAtEndOfCombat,
                                        (game, subject) -> !subject.isUsedInCombat("102329"))))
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

        add(cards, increasedStrength("100971"));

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

        add(cards, invokePoisonGlands("101005"));

        add(cards, invokingTheBeast("101006"));

        add(cards, theJones("101023"));

        add(cards, juaVema("101027"));

        add(cards, theKhabarHonor("101044"));

        add(cards, kingOfTheMountain("101057"));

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
                                .usable(allOf(canPayBlood(1), canGainLimitedAdditionalStrike())))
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
                                .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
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

private static void attachCombatCardTo(Game game, CombatView combat, String cardId, UUID ownerMinionId, View target) {
        View owner = LibraryCardSupport.findView_ReactionWave18(game, ownerMinionId).orElse(null);
        if (owner == null) {
            return;
        }
        PlayerView ctrl = game.view().player(owner.controllerId());
        ctrl.ashHeap().stream()
                .filter(c -> cardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .ifPresent(card -> {
                    card.moveTo(Region.IN_PLAY);
                    card.set(Attributes.CONTROLLER, target.controllerId());
                    card.set(Attributes.ATTACHED_TO, target.id());
                    game.reconcile();
                });
    }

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
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.LONG_ONLY)
                        .fixedDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver(CombatCardHelpers.fixedDamageResolver(2, DamageType.NORMAL, false, false))
                        .build())
                .preventionSpec(DamagePreventionSpec.builder("prevent")
                        .amount(Integer.MAX_VALUE)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.UNLIMITED)
                        .build());
        return CombatCardHelpers.combatCard_Wave9(id, "Far Fatuus", "chi", 2)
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
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                                        .allowedRanges(LibraryCardSupport.BOTH_RANGES)
                                        .undodgeable(true)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            View target = LibraryCardSupport.findView_ReactionWave18(game, combat.opposingMinionId(striker.id())).orElse(null);
                                            if (target != null && isVampire().test(game, target)) {
                                                attachCombatCardTo(game, combat, id, striker.id(), target);
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction(ActionEffectDefinition.reaction()
                                .onSuccess((game, action, eff) -> {
                                    View actor = action.actingMinion();
                                    if (isVampire().test(game, actor)) {
                                        LibraryCardSupport.attachEffectCardTo(game, eff, actor, actor.controllerId());
                                    }
                                }))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(readyToReactWithBlood(1), isDirectedAtController())))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_instead_unlock")
                        .name("Fata Amria: Burn Instead of Unlocking")
                        .use()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.optionalId(Attributes.ATTACHED_TO)
                                        .flatMap(hid -> LibraryCardSupport.findView_ReactionWave18(game, hid))
                                        .map(host -> subject.id().equals(host.controllerId()))
                                        .orElse(false))
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            provider.optionalId(Attributes.ATTACHED_TO)
                                    .flatMap(hid -> LibraryCardSupport.findView_ReactionWave18(game, hid))
                                    .ifPresent(host -> host.set(Attributes.LOCKED, true));
                            StandardGameActions.burnPermanentToAshHeap(game, provider);
                        })));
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
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + id)))
                                .build())
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fearOfTheVoidEffect(id + ":dai", id, false))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fearOfTheVoidEffect(id + ":DAI", id, true))
                        .assignable(vampireWithSuperior("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.oncePerCombat(id))));
    }

private static CombatEffectDefinition fearOfTheVoidEffect(String defId, String cardId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .pressGrant(PressGrant.builder("press_end")
                        .direction(PressDirection.END)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markCombatUsedAction(sid + ":" + cardId);
                    combat.setRange(CombatRange.LONG);
                }))
                .onRoundEnd((game, combat, eff) -> combat.setRange(CombatRange.LONG));
        if (superior) {
            b.onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                PlayerView oppCtrl = game.view().player(combat.controllerOf(combat.opposingMinionId(sid)));
                List<CardView> hand = oppCtrl.hand();
                if (!hand.isEmpty()) {
                    CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                    victim.moveTo(Region.ASH_HEAP);
                }
            }));
        }
        return b.build();
    }

private static Optional<View> findAllyCombatant(Game game) {
        return game.view().currentCombat().flatMap(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                .filter(m -> isAlly().test(game, m))
                .findFirst());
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
        AttributeEffect scalingStrength = new AttributeEffect() {
            @Override
            public String attribute() {
                return Attributes.STRENGTH;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current;
            }

            @Override
            public Value<String> alter(View host, Value<String> current) {
                int bonus = host != null ? host.optionalInteger(Attributes.COUNTERS, 1) : 1;
                int cur = Integer.parseInt(current.value());
                return Value.of(String.valueOf(cur + bonus), "Fire in the Blood (+" + bonus + ")");
            }
        };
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
                                .attributeEffect(scalingStrength)
                                .onAttach((game, combat, eff) -> eff.set(Attributes.COUNTERS, 1))
                                .onRoundEnd((game, combat, eff) ->
                                        eff.set(Attributes.COUNTERS, eff.optionalInteger(Attributes.COUNTERS, 1) + 1)),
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
                .gameAction(LibraryCardSupport.discOption(thaEff, "tha", false, 0, allOf(CombatCardHelpers.atRange(CombatRange.LONG), canPayBlood(1))))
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
        return CombatCardHelpers.combatCard(id, "Flow Within the Mountain", "vis tha", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":tha", PressDirection.EITHER), "tha", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":vis", false, false, false), "vis", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":sup", true, false, false), "vis", true, 1, null));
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
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.payingMinion() == null
                            || ctx.actionType() != GameActionType.COMBAT) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasFocus = ctx.game().views()
                            .anyMatch(v -> v.isInPlay()
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                    && Objects.equals(v.attachedToId().orElse(null), ctx.payingMinion().id())
                                    && v.optionalBoolean(Attributes.OPTION, false));
                    return hasFocus ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":attach")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    View vamp = game.getView(sid);
                                    CombatCardHelpers.addBlood(vamp, 1);
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView(game, cid))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                card.set(Attributes.CONTROLLER, vamp.controllerId());
                                                card.set(Attributes.ATTACHED_TO, sid);
                                                game.reconcile();
                                            });
                                }))
                                .build())
                        .assignable(vampireOfClan(BANU_HAQIM_CLAN))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerCombat(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discount")
                        .name("Focus the Blood: Burn for -1 Blood Cost")
                        .combat(CombatEffectDefinition.builder(id + ":discount_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                                .costModifier(ctx -> ctx != null && ctx.actionType() == GameActionType.COMBAT
                                        ? CostModifier.CostDelta.blood(-1)
                                        : CostModifier.CostDelta.ZERO)
                                .onAttach((game, combat, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .flatMap(cid -> LibraryCardSupport.findView(game, cid))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                                .build())
                        .assignable(vampireOfClan(BANU_HAQIM_CLAN))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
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
                                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.HAND_STRIKE) {
                                                int left = 2;
                                                for (DamagePacket p : combat.pendingDamagePackets()) {
                                                    if (left <= 0) {
                                                        break;
                                                    }
                                                    if (striker.id().equals(p.targetMinionId())
                                                            && p.remaining() > 0 && !p.unpreventable()) {
                                                        int take = Math.min(left, p.remaining());
                                                        combat.applyExternalPrevention(p.packetId(), take);
                                                        left -= take;
                                                    }
                                                }
                                            }
                                        })
                                        .build())
                                .preventionSpec(DamagePreventionSpec.builder("prevent_hand")
                                        .amount(2)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isMinion())
                        .usable(isReady()));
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
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("cel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fracturaStrEffect(id + ":str", false))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .argument(xBloodArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fracturaStrEffect(id + ":STR", true))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .argument(xBloodArg()));
    }

private static CombatEffectDefinition fracturaStrEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(superior
                        ? new CombatStep[] { CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                CombatStep.GAIN_ADDITIONAL_STRIKE }
                        : new CombatStep[] { CombatStep.GAIN_ADDITIONAL_STRIKE })
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    int x = Math.max(0, eff.optionalInteger(Attributes.AMOUNT, 1));
                    View vamp = game.getView(sid);
                    int paid = Math.min(x, vamp.optionalInteger(Attributes.BLOOD, 0));
                    if (paid > 0) {
                        StandardGameActions.payBlood(vamp, paid);
                        eff.set(Attributes.COUNTERS, paid);
                        if (combat.canGainLimitedAdditionalStrike(sid)) {
                            combat.addLimitedAdditionalStrikes(sid, paid);
                        }
                    }
                }))
                .onRoundEnd((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    int x = eff.optionalInteger(Attributes.COUNTERS, 0);
                    if (x > 0) {
                        combat.addLimitedAdditionalStrikes(sid, x);
                    }
                }));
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
        return CombatCardHelpers.combatCard(id, "Free Fight", "san", CombatCardHelpers.BLOOD_BROTHER_CLAN, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(freeFightEffect(id + ":san", false))
                        .assignable(allOf(vampireOfClan(CombatCardHelpers.BLOOD_BROTHER_CLAN), vampireWith("san")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(freeFightEffect(id + ":SAN", true))
                        .assignable(allOf(vampireOfClan(CombatCardHelpers.BLOOD_BROTHER_CLAN), vampireWithSuperior("san")))
                        .usable(isReady()));
    }

private static CombatEffectDefinition freeFightEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    View self = game.getView(sid);
                    self.set(Attributes.LOCKED, true);
                    game.views()
                            .filter(v -> v.isInPlay() && !v.id().equals(sid)
                                    && Objects.equals(v.controllerId(), self.controllerId())
                                    && isReadyAndUnlocked().test(game, v)
                                    && hasClan(CombatCardHelpers.BLOOD_BROTHER_CLAN).test(game, v)
                                    && net.vekn.vtes.effects.ActionModifier.sameBloodBrotherCircleForSanguinus(self, v))
                            .toList()
                            .forEach(bb -> bb.set(Attributes.LOCKED, true));
                }));
        if (superior) {
            b.pressGrant(PressGrant.builder("free_fight_press")
                    .direction(PressDirection.EITHER)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b.build();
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
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":OBF")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + id + ":OBF")))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    if (eff.optionalBoolean(Attributes.OPTION, false)) {
                                        return;
                                    }
                                    boolean tails = ThreadLocalRandom.current().nextBoolean();
                                    if (tails) {
                                        for (DamagePacket p : combat.pendingDamagePackets()) {
                                            if (sid.equals(p.targetMinionId()) && p.remaining() > 0) {
                                                combat.applyExternalPrevention(p.packetId(), p.remaining());
                                            }
                                        }
                                    } else {
                                        eff.set(Attributes.OPTION, true);
                                    }
                                }))
                                .build())
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.oncePerCombat_Wave23(id + ":OBF"))));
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
        BiPredicate<Game, View> hasAlreadyUsedGun = (game, subject) -> game.view().currentCombat()
                .flatMap(c -> CombatCardHelpers.findSubjectGun(game, c, subject.id())
                        .filter(g -> c.hasUsedWeaponThisCombat(g.id())
                                && !c.hasCombatUsedAction("ammo:" + g.id())))
                .isPresent();
        return CombatCardHelpers.combatCard_Wave19(id, "Glaser Rounds", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    CombatCardHelpers.findSubjectGun(game, combat, sid).ifPresent(gun -> {
                                        combat.markCombatUsedAction("ammo:" + gun.id());
                                        eff.set(Attributes.TARGET_CARD, gun.id());
                                        CombatCardHelpers.upgradeWeaponPackets(combat, gun.id(), 2, null);
                                    });
                                }))
                                .onStrikeResolve((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                                        .ifPresent(wid -> CombatCardHelpers.upgradeWeaponPackets(combat, wid, 2, null)))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasAlreadyUsedGun)));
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
        return CombatCardHelpers.combatCard_Wave19(id, "Grasp of the Python", "ser", null, 1, false, false, false)
                .grapple()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(graspOfThePythonEffect(id + ":ser", false))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(graspOfThePythonEffect(id + ":SER", true))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE))));
    }

private static CombatEffectDefinition graspOfThePythonEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(superior ? CombatEffectDuration.COMBAT : CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(LibraryCardSupport.handStrikeDefinition(defId + ":s", "100850", 0))
                .pressGrant(PressGrant.builder("press_continue")
                        .direction(PressDirection.CONTINUE)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        if (superior) {
            b.onAttach((game, combat, eff) -> eff.set(Attributes.COUNTERS, combat.round() + 1))
                    .onRoundEnd((game, combat, eff) -> {
                        if (combat.round() + 1 == eff.optionalInteger(Attributes.COUNTERS, -1)) {
                            combat.setRange(CombatRange.CLOSE);
                        }
                    })
                    .forbidsStrike((game, combat, eff, striker, candidate) -> (combat.round()
                            == eff.optionalInteger(Attributes.COUNTERS, -1)
                            && candidate.kind() != StrikeKind.HAND_STRIKE)
                            ? Optional.of("Grasp of the Python: only hand strikes allowed this round")
                            : Optional.empty());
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
                .gameAction(CombatCardHelpers.discOption_Wave15(groaningCorpseEffect(id + ":inf", id, 1, false), "thn", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(groaningCorpseEffect(id + ":sup", id, 2, true),
                        "thn", true, 0, CombatCardHelpers.notUsedThisCombat(id + ":sup")));
    }

private static CombatEffectDefinition.Builder groaningCorpseEffect(
            String defId, String cardId, int dmg, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    int prior = (int) combat.attachedEffects().stream()
                            .filter(e -> !e.id().equals(eff.id())
                                    && (e.definition().id().equals(cardId + ":inf")
                                            || e.definition().id().equals(cardId + ":sup")))
                            .count();
                    if (prior > 0) {
                        CombatCardHelpers.burnUpToBlood(s, prior);
                    }
                    if (superior) {
                        combat.markCombatUsedAction(s.id() + ":" + cardId + ":sup");
                    }
                }))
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
                        .delayReplacementAfterAction()
                        .combat(CombatEffectDefinition.builder(id + ":mp")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.PRESS)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .cancelWindow()
                        .variableBloodCost((g, av) -> 1)
                        .combat()
                        .evaluate((game, av) -> av.cancelParent())
                        .assignable(vampireOfSect(Sect.ANARCH))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

/**
     * Builds {@code Growing Fury} ({@code 100862}): not round 1; {@code [pot]} hand/melee +2; {@code [POT]} hand/melee +3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder growingFury(String id) {
        return CombatCardHelpers.combatCard(id, "Growing Fury", "pot", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.handOrMeleeBonusStrikeEffect(id + ":inf", 2), "pot", false, 0, CombatCardHelpers.roundAtLeast(2)))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.handOrMeleeBonusStrikeEffect(id + ":sup", 3), "pot", true, 0, CombatCardHelpers.roundAtLeast(2)));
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
                        .combat(halitoStrikeEffect(id + ":inf", 2, 1))
                        .assignable(anyOf(vampireWith("obl"), vampireWith("tha")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(halitoStrikeEffect(id + ":sup", 3, 2))
                        .assignable(anyOf(vampireWithSuperior("obl"), vampireWithSuperior("tha")))
                        .usable(canPayBlood(1)));
    }

private static CombatEffectDefinition.Builder halitoStrikeEffect(String id, int minionDmg, int retainerDmg) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .fixedDamage(minionDmg)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            if (opposing.kind() != StrikeKind.DODGE) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(minionDmg)
                                        .build());
                            }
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
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.isCombatRound(1),
                                CombatCardHelpers.notUsedThisCombat(id + ":sup"), CombatCardHelpers.opposingPlayingStrikeCard()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> {
                                StandardGameActions.payBlood(s, 1);
                                game.view().currentCombat()
                                        .ifPresent(c -> c.markCombatUsedAction(s.id() + ":" + id + ":sup"));
                            });
                            av.cancelParent();
                        }));
    }

/**
     * Builds {@code Haymaker} ({@code 100900}): after range at close range (not played last round);
     * initial strike is hand strike +1 damage, opposing minion gets initial first strike; whoever
     * inflicts more damage this round gets an optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder haymaker(String id) {
        String oppFirstStrikeId = id + ":opp_fs";
        return CombatCardHelpers.combatCard(id, "Haymaker", null, null, 0, false)
                .combatEffect(CombatEffectDefinition.builder(oppFirstStrikeId)
                        .duration(CombatEffectDuration.ROUND)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":haymaker")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(CombatCardHelpers.handStrikeDefinition(id + ":s", id, 1))
                                .pressGrant(PressGrant.builder("haymaker_press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    CombatCardHelpers.attachCombatSubEffect(game, combat, oppFirstStrikeId,
                                            CombatEffectDuration.ROUND, oppId, 1);
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), CombatCardHelpers.atRange_Wave23(CombatRange.CLOSE))));
    }

/**
     * Builds {@code Heaven's Gate} ({@code 100907}): 1 blood, non-combatant ready unlocked vampire;
     * {@code [nec]} prevent 1 damage to an ally in combat; {@code [obe]} save an ally about to burn
     * (gain 1 life if 0, end combat); {@code [OBE]} gain up to 2 life (capped) and end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder heavensGate(String id) {
        BiPredicate<Game, View> allyInCombat = (g, s) -> findAllyCombatant(g).isPresent();
        return CombatCardHelpers.combatCard(id, "Heaven's Gate", "obe nec", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":nec")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> findAllyCombatant(game)
                                        .ifPresent(ally -> CombatCardHelpers.preventDamageTo(combat, ally.id(), 1)))
                                .build())
                        .assignable(vampireWith("nec"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), allyInCombat)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(heavensGateObeEffect(id + ":obe", 1))
                        .assignable(vampireWith("obe"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), allyInCombat)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(heavensGateObeEffect(id + ":OBE", 2))
                        .assignable(vampireWithSuperior("obe"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), allyInCombat)));
    }

private static CombatEffectDefinition heavensGateObeEffect(String defId, int lifeGain) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                .onAttach((game, combat, eff) -> findAllyCombatant(game).ifPresent(ally -> {
                    combat.removePendingRegionChange(ally.id());
                    int startLife = ally.optionalCard()
                            .map(c -> CardCostCalculator.parsePrintedCost(c, Card.LIFE))
                            .orElse(lifeGain);
                    if (ally.optionalInteger(Attributes.LIFE, 0) <= 0) {
                        ally.set(Attributes.LIFE, Math.min(Math.max(1, startLife), lifeGain));
                    }
                    combat.enterEndOfCombat();
                }))
                .build();
    }

/**
     * Builds {@code Hell-for-Leather} ({@code 100910}): requires Anarch, max 1 per discipline
     * per combat; {@code [ani]} Strike: dodge + 1 limited additional strike; {@code [cel]} 1
     * unlimited additional strike; {@code [obt]} if Anarch is ready and opponent is not,
     * opponent's controller burns 2 pool.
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
                                    combat.markCombatUsedAction(s + ":" + id + ":ani");
                                    if (combat.canGainLimitedAdditionalStrike(s)) {
                                        combat.addLimitedAdditionalStrike(s);
                                    }
                                })))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(CombatCardHelpers.notUsedThisCombat(id + ":ani")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(1)
                                .limitedAdditionalStrike(false)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    combat.markCombatUsedAction(s + ":" + id + ":cel");
                                    if (combat.canGainAdditionalStrike(s)) {
                                        combat.addAdditionalStrikes(s, 1);
                                    }
                                })))
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                        .usable(CombatCardHelpers.notUsedThisCombat(id + ":cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obt")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    combat.markCombatUsedAction(s + ":" + id + ":obt");
                                    UUID oppId = combat.opposingMinionId(s);
                                    View opp = game.getView(oppId);
                                    StandardGameActions.payPool(game, game.view().player(opp.controllerId()), 2);
                                })))
                        .assignable(allOf(vampireWith("obt"), hasSect(Sect.ANARCH)))
                        .usable(allOf(CombatCardHelpers.notUsedThisCombat(id + ":obt"), CombatCardHelpers.selfReadyAndOpponentNotReady())));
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
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.fixedRangedStrike(id + ":str", id, 1, DamageType.AGGRAVATED, false))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.fixedRangedStrike(id + ":STR", id, 1, DamageType.AGGRAVATED, true))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(), canPayBlood(1))));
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
            if (game == null || subject == null
                    || subject.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() == null) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(subject.id())) {
                return false;
            }
            View opp = game.getView(combat.opposingMinionId(subject.id()));
            return opp != null && opp.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() == null;
        };
        CombatEffectDefinition.Builder man = CombatCardHelpers.maneuverEffect(id + ":man", CombatRangeDirection.LONG)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.markRoundUsedAction(s.id() + ":" + id)));
        CombatEffectDefinition.Builder setLong = CombatCardHelpers.setRangeEffect(id + ":flight", CombatRange.LONG, 0, null)
                .onAttach((game, combat, e) -> e.subject().ifPresent(s -> {
                    combat.markRoundUsedAction(s.id() + ":" + id);
                    combat.setRangeBeforeDetermine(s.id(), CombatRange.LONG, null);
                }));
        return CombatCardHelpers.combatCard(id, "High Ground", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(man)
                        .assignable(isMinion())
                        .usable(notUsedThisRound(id)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(setLong)
                        .assignable(isMinion())
                        .usable(allOf(notUsedThisRound(id), flightAdvantage)));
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
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(horridRealityEffect(id + ":CHI", true))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(2))));
    }

private static CombatEffectDefinition horridRealityEffect(String defId, boolean shuffleOnEnd) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    View vamp = game.getView(sid);
                    PlayerView ctrl = game.view().player(vamp.controllerId());
                    ctrl.library().stream()
                            .filter(c -> c.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                            .findFirst()
                            .ifPresent(w -> {
                                w.moveTo(Region.IN_PLAY);
                                w.set(Attributes.CONTROLLER, vamp.controllerId());
                                vamp.attachView(w);
                                eff.set(Attributes.TARGET_CARD, w.id());
                                game.reconcile();
                            });
                }))
                .onCombatEnd((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                        .flatMap(wid -> CombatCardHelpers.findView_Wave23(game, wid))
                        .filter(View::isInPlay)
                        .ifPresent(w -> {
                            if (shuffleOnEnd && w instanceof CardView cv) {
                                cv.set(Attributes.ATTACHED_TO, (String) null);
                                cv.moveTo(Region.LIBRARY);
                                game.reconcile();
                            } else {
                                StandardGameActions.burnPermanentToAshHeap(game, w);
                            }
                        }))
                .build();
    }

/**
     * Builds {@code Ignore the Searing Flames} ({@code 100949}): {@code [ser]} treat strike agg as normal;
     * {@code [dai]} prevent all agg from strike; {@code [DAI]} burn 1 blood, prevent all agg this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder ignoreTheSearingFlames(String id) {
        CombatEffectDefinition.Builder ser = CombatEffectDefinition.builder(id + ":ser")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .treatAggravatedAsNormal(true);
        CombatEffectDefinition.Builder daiInf = CombatEffectDefinition.builder(id + ":dai")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(DamagePreventionSpec.builder("prevent_agg")
                        .amount(Integer.MAX_VALUE)
                        .allowedTypes(DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        CombatEffectDefinition.Builder daiSup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(DamagePreventionSpec.builder("immune_agg")
                        .amount(Integer.MAX_VALUE)
                        .allowedTypes(DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.UNLIMITED)
                        .build())
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> StandardGameActions.payBlood(s, 1)));
        return CombatCardHelpers.combatCard(id, "Ignore the Searing Flames", "dai ser", 0)
                .gameAction(CombatCardHelpers.discOption(ser, "ser", false, 0, hasPendingDamage()))
                .gameAction(CombatCardHelpers.discOption(daiInf, "dai", false, 0, hasPendingDamage()))
                .gameAction(CombatCardHelpers.discOption(daiSup, "dai", true, 1, null));
    }

private static CombatEffectDefinition illusionsEffect(String defId, boolean fullCapacity) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    PlayerView ctrl = game.view().player(game.getView(sid).controllerId());
                    List<CardView> crypt = ctrl.crypt();
                    if (crypt.isEmpty()) {
                        return;
                    }
                    CardView illusion = crypt.get(crypt.size() - 1);
                    int cap = CombatCardHelpers.capacityOf_Wave23(illusion);
                    int blood = fullCapacity ? cap : (cap / 2);
                    illusion.moveTo(Region.READY);
                    illusion.set(Attributes.BLOOD, blood);
                    illusion.set(Attributes.OPTION, "illusionRemoveAfterCombat");
                    combat.enterEndOfCombat();
                    game.reconcile();
                }))
                .build();
    }

/**
     * Builds {@code Illusions of the Kindred} ({@code 100954}): 2 blood, before range;
     * {@code [chi]} end combat, move bottom crypt card to ready with floor(cap/2) blood (removed
     * after combat); {@code [CHI]} gains full capacity blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder illusionsOfTheKindred(String id) {
        BiPredicate<Game, View> hasCrypt = (g, s) -> !g.view().player(s.controllerId()).crypt().isEmpty();
        return CombatCardHelpers.combatCard(id, "Illusions of the Kindred", "chi", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(illusionsEffect(id + ":chi", false))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(2), hasCrypt)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(illusionsEffect(id + ":CHI", true))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(2), hasCrypt)));
    }

/**
     * Builds {@code Immense Size} ({@code 100958}): before range (once/combat); {@code [vic]}
     * opposing minion cannot play grapple cards this combat; {@code [VIC]} as above, with 1
     * optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder immenseSize(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Immense Size", "vic", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(immenseSizeEffect(id + ":vic", id, false))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(immenseSizeEffect(id + ":VIC", id, true))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerCombat(id))));
    }

private static CombatEffectDefinition immenseSizeEffect(String defId, String cardId, boolean withPress) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + cardId)))
                .forbidsStrike((game, combat, eff, striker, candidate) -> {
                    boolean opp = eff.subjectId().map(sid -> !sid.equals(striker.id())).orElse(false);
                    boolean grapple = candidate.sourceCardId() != null
                            && LibraryCardSupport.findView(game, candidate.sourceCardId())
                                    .flatMap(View::optionalCard)
                                    .map(Card::isGrapple)
                                    .orElse(false);
                    return (opp && grapple)
                            ? Optional.of("Immense Size forbids grapple cards")
                            : Optional.empty();
                });
        if (withPress) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(PressDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        return b.build();
    }

/**
     * Builds {@code Imposing Phantasm} ({@code 100962}): 1 blood, before range, once per combat;
     * {@code [chi]} +1 strength this combat (after combat, if opponent ready, heals lost blood/life);
     * {@code [CHI]} as above + 1 limited additional strike this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder imposingPhantasm(String id) {
        return CombatCardHelpers.combatCard(id, "Imposing Phantasm", "chi", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(imposingPhantasmEffect(id + ":chi", id, false))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.oncePerCombat_Wave23(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(imposingPhantasmEffect(id + ":CHI", id, true))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.oncePerCombat_Wave23(id))));
    }

private static CombatEffectDefinition imposingPhantasmEffect(String defId, String cardId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Imposing Phantasm (+1 strength)")
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markCombatUsedAction(sid + ":" + cardId);
                    View opp = game.getView(combat.opposingMinionId(sid));
                    int start = isAlly().test(game, opp)
                            ? opp.optionalInteger(Attributes.LIFE, 0)
                            : opp.optionalInteger(Attributes.BLOOD, 0);
                    eff.set(Attributes.AMOUNT, start);
                    if (superior && combat.canGainLimitedAdditionalStrike(sid)) {
                        combat.addLimitedAdditionalStrike(sid);
                    }
                }))
                .onCombatEnd((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    View opp = game.getView(combat.opposingMinionId(sid));
                    if (!isReady().test(game, opp)) {
                        return;
                    }
                    int start = eff.optionalInteger(Attributes.AMOUNT, 0);
                    if (isAlly().test(game, opp)) {
                        int cur = opp.optionalInteger(Attributes.LIFE, 0);
                        if (cur < start) {
                            opp.set(Attributes.LIFE, start);
                        }
                    } else {
                        int cur = opp.optionalInteger(Attributes.BLOOD, 0);
                        if (cur < start) {
                            StandardGameActions.gainBloodCapped(opp, start - cur);
                        }
                    }
                }));
        if (superior) {
            b.additionalStrikes(1).limitedAdditionalStrike(true);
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
                .onStrikeResolve((game, combat, eff) -> {
                    View monster = eff.subject().orElse(null);
                    if (monster == null || !combat.isCombatant(monster.id())) {
                        return;
                    }
                    DeclaredStrike strike = combat.declaredStrike(monster.id()).orElse(null);
                    if (strike == null
                            || strike.kind() == StrikeKind.COMBAT_ENDS
                            || strike.kind() == StrikeKind.NONE) {
                        return;
                    }
                    if (!eff.isUsedInCombatRound("imprison_cost")) {
                        eff.markUsedInCombatRound("imprison_cost");
                        StandardGameActions.payBlood(monster, 1);
                        combat.recordCombatLog("EFFECT", monster.id(),
                                "Imprison costs 1 additional blood/life for strike");
                    }
                })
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
                                        .orElse(false))));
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
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(increasedStrengthEffect(id + ":POT", 2))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(isReady()));
    }

private static CombatEffectDefinition increasedStrengthEffect(String defId, int bonus) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    UUID oppId = combat.opposingMinionId(sid);
                    for (DamagePacket p : combat.pendingDamagePackets()) {
                        if (oppId.equals(p.targetMinionId()) && p.initialAmount() > 0
                                && isPotenceStrikePacket(game, p)) {
                            combat.updateDamagePacket(DamagePacket.builder()
                                    .packetId(p.packetId())
                                    .targetMinionId(p.targetMinionId())
                                    .sourceKind(p.sourceKind())
                                    .sourceEntityId(p.sourceEntityId())
                                    .sourceCardId(p.optionalSourceCardId().orElse(null))
                                    .damageType(p.damageType())
                                    .initialAmount(p.initialAmount() + bonus)
                                    .preventedAmount(p.preventedAmount())
                                    .fortitudeUnpreventable(p.fortitudeUnpreventable())
                                    .unpreventable(p.unpreventable())
                                    .build());
                        }
                    }
                }))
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
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> CombatCardHelpers.preventDamageTo(combat, sid, Integer.MAX_VALUE)))
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":thn")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> findAllyCombatant(game)
                                        .ifPresent(ally -> CombatCardHelpers.preventDamageTo(combat, ally.id(), Integer.MAX_VALUE)))
                                .build())
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(2), (g, s) -> findAllyCombatant(g).isPresent())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":THN")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    CombatCardHelpers.attachCombatCardToTarget_Wave23(game, eff, oppId, card ->
                                            card.set(Attributes.OPTION, "cannotBlock:" + sid));
                                }))
                                .build())
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(2),
                                (g, s) -> CombatCardHelpers.opposingCombatant_Wave23(g, s).map(o -> isVampire().test(g, o)).orElse(false))));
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
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":CEL")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    PlayerView ctrl = game.view().player(combat.controllerOf(sid));
                                    combat.set(Attributes.OPTION, "infernalPursuit:" + ctrl.id());
                                    String existing = combat.optionalString(Attributes.INFERNAL_PURSUIT_PLAYERS)
                                            .orElse("");
                                    String updated = existing.isBlank()
                                            ? ctrl.id().toString()
                                            : existing + "," + ctrl.id();
                                    combat.set(Attributes.INFERNAL_PURSUIT_PLAYERS, updated);
                                }))
                                .build())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReady()));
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
                                .onStrikeResolve((game, combat, eff) -> {
                                    View imbued = eff.subject().orElse(null);
                                    if (imbued == null
                                            || !combat.isCombatant(imbued.id())
                                            || eff.isUsedInCombatRound("inflict_reflect")) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(imbued.id());
                                    if (oppId == null) {
                                        return;
                                    }
                                    boolean reflected = false;
                                    for (DamagePacket packet : List.copyOf(combat.pendingDamagePackets())) {
                                        if (!imbued.id().equals(packet.targetMinionId()) || packet.initialAmount() <= 0) {
                                            continue;
                                        }
                                        if (packet.sourceKind() == DamageSourceKind.MINION
                                                && isHandOrMeleeStrike(game, combat, oppId)) {
                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(oppId)
                                                    .sourceKind(DamageSourceKind.CARD)
                                                    .sourceEntityId(imbued.id())
                                                    .sourceCardId(id)
                                                    .damageType(DamageType.NORMAL)
                                                    .initialAmount(packet.initialAmount())
                                                    .build());
                                            reflected = true;
                                        } else if (packet.sourceKind() == DamageSourceKind.RETAINER
                                                && game.hasView(packet.sourceEntityId())) {
                                            View retainer = game.getView(packet.sourceEntityId());
                                            int life = Math.max(0, retainer.optionalInteger(Attributes.LIFE, 0)
                                                    - packet.initialAmount());
                                            retainer.set(Attributes.LIFE, life);
                                            if (life <= 0 && retainer.isInPlay()) {
                                                StandardGameActions.burnPermanentToAshHeap(game, retainer);
                                                game.reconcile();
                                            }
                                            reflected = true;
                                        }
                                    }
                                    if (reflected) {
                                        eff.markUsedInCombatRound("inflict_reflect");
                                    }
                                }))
                        .assignable(imbuedWith("mar"))
                        .usable(canPayConviction(1)));
    }

/**
     * Builds {@code Invoke Poison Glands} ({@code 101005}): Reflex; {@code [abo]} Reflex cancel
     * frenzy card; {@code [abo]} hand strike at +1 damage; {@code [ABO]} strike: burn opposing
     * animal or mortal, or hand strike at +X damage where X is the number of Orun on this vampire.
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
                                .strikeDefinition(LibraryCardSupport.handStrikeDefinition(id + ":abo_s", id, 1))
                                .build())
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ABO")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_s", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                                            if (isAnimalOrMortalAlly(game, opp)) {
                                                combat.recordPendingRegionChange(new PendingRegionChange(
                                                        opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                                return;
                                            }
                                            int orun = countOrunOn(striker);
                                            int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                                                    + combat.handStrikeDamageBonus(striker.id()) + orun);
                                            if (dmg > 0) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(opp.id())
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId(id)
                                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                                        .initialAmount(dmg)
                                                        .build());
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("abo"))
                        .usable(isReady()));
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
                                .delta(Attributes.STRENGTH, 1, "Invoking the Beast (+1 strength)")
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> combat.markCombatUsedAction(s + ":" + id))),
                        "abo", false, 0, CombatCardHelpers.notUsedThisCombat(id)))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "Invoking the Beast (+1 strength)")
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> combat.markCombatUsedAction(s + ":" + id))),
                        "abo", true, 0, CombatCardHelpers.notUsedThisCombat(id)));
    }

private static boolean isAnimalOrMortalAlly(Game game, View minion) {
        if (!isAlly().test(game, minion)) {
            return false;
        }
        String sub = minion.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
        return sub == null || !sub.toLowerCase().contains("wraith");
    }

private static boolean isHandOrMeleeStrike(Game game, CombatView combat, UUID oppId) {
        DeclaredStrike strike = combat.declaredStrike(oppId).orElse(null);
        if (strike == null) {
            return false;
        }
        if (strike.kind() == StrikeKind.HAND_STRIKE) {
            return true;
        }
        if (strike.kind() == StrikeKind.WEAPON_STRIKE) {
            return strike.optionalWeaponCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .flatMap(View::optionalCard)
                    .flatMap(Card::weaponDefinition)
                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                    .orElse(false);
        }
        return false;
    }

private static boolean isPotenceStrikePacket(Game game, DamagePacket packet) {
        Optional<String> cid = packet.optionalSourceCardId();
        if (cid.isEmpty()) {
            return false;
        }
        Card card = game.cards().byId(cid.get());
        if (card == null) {
            return false;
        }
        return card.get("pot") != null || card.get("POT") != null;
    }

/**
     * Builds {@code Jua Vema} ({@code 101027}): {@code [for]} treats aggravated damage as normal
     * this round; {@code [FOR]} as above for remainder of combat/action if you lock an Aye on him
     * or her.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder juaVema(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Jua Vema", "for", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":FOR")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .flatMap(sid -> CombatCardHelpers.findUnlockedAye(game.getView(sid)))
                                        .ifPresent(aye -> aye.set(Attributes.LOCKED, true)))
                                .build())
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), (game, subject) -> CombatCardHelpers.findUnlockedAye(subject).isPresent())));
    }

/**
     * Builds {@code King of the Mountain} ({@code 101057}): 2 blood; {@code [for]} prevent all
     * damage from opposing minion's strike (destroys melee weapon if used); {@code [FOR]} after
     * range before strikes: if opponent inflicts hand-strike damage this round, deals equal damage
     * back to opponent.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder kingOfTheMountain(String id) {
        return CombatCardHelpers.combatCard(id, "King of the Mountain", "for", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    CombatCardHelpers.preventDamageTo(combat, sid, Integer.MAX_VALUE);
                                    UUID oppId = combat.opposingMinionId(sid);
                                    combat.declaredStrike(oppId)
                                            .flatMap(DeclaredStrike::optionalWeaponCardId)
                                            .flatMap(wid -> CombatCardHelpers.findView_Wave23(game, wid))
                                            .filter(w -> w.optionalCard().flatMap(Card::weaponDefinition)
                                                    .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                                    .orElse(false))
                                            .ifPresent(w -> StandardGameActions.burnPermanentToAshHeap(game, w));
                                }))
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":FOR")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    int handDmg = combat.pendingDamagePackets().stream()
                                            .filter(p -> sid.equals(p.targetMinionId())
                                                    && p.sourceKind() == DamageSourceKind.MINION
                                                    && oppId.equals(p.sourceEntityId()))
                                            .mapToInt(DamagePacket::initialAmount)
                                            .sum();
                                    if (handDmg > 0) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(oppId)
                                                .sourceKind(DamageSourceKind.CARD)
                                                .sourceEntityId(sid)
                                                .sourceCardId(id)
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(handDmg)
                                                .build());
                                    }
                                }))
                                .build())
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), canPayBlood(2))));
    }

/**
     * Builds {@code Kraken's Kiss} ({@code 101066}): 1 blood; {@code [vic]} Strike: strength+1
     * ranged damage (torpor if taking 4+ damage); {@code [VIC]} as above + optional press to
     * continue + ranged steal 2 blood/life strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder krakensKiss(String id) {
        return CombatCardHelpers.combatCard(id, "Kraken's Kiss", "vic", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(krakensKissEffect(id + ":vic", id, false))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(krakensKissEffect(id + ":VIC", id, true))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

private static CombatEffectDefinition krakensKissEffect(String defId, String cardId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            int dmg = Math.max(1, combat.effectiveStrength(striker.id()) + 1);
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.CARD)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(cardId)
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(dmg)
                                    .build());
                        })
                        .build());
        if (superior) {
            b.pressGrant(PressGrant.builder("kraken_press")
                    .direction(PressDirection.CONTINUE)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b.build();
    }

/**
     * Builds {@code Lam Into} ({@code 101071}): requires Anarch, delayed replacement after combat;
     * {@code [for]} hand strike +1 dmg + optional maneuver; {@code [pot]} hand strike +2 dmg;
     * {@code [vic]} hand strike +1 dmg + optional press (next round close range).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lamInto(String id) {
        return CombatCardHelpers.combatCard(id, "Lam Into", "for pot vic", null, 0, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.CHOOSE_STRIKES)
                                .maneuverGrant(ManeuverGrant.builder("lam_maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .strikeDefinition(CombatCardHelpers.handStrikeDefinition(id + ":for:s", id, 1))
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .combat(CombatEffectDefinition.builder(id + ":pot")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(CombatCardHelpers.handStrikeDefinition(id + ":pot:s", id, 2))
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .combat(CombatEffectDefinition.builder(id + ":vic")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(CombatCardHelpers.handStrikeDefinition(id + ":vic:s", id, 1))
                                .pressGrant(PressGrant.builder("lam_press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("vic")))
                        .usable(isReady()));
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
                .initialUses(1)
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
        CombatEffectDefinition.Builder eff = CombatCardHelpers.preventEffect(id + ":prev", 4, false, true)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.markRoundUsedAction(s.id() + ":" + id)));
        return CombatCardHelpers.combatCard(id, "Leathery Hide", null, 0)
                .clan("Gangrel antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eff)
                        .assignable(vampireOfClan("Gangrel antitribu"))
                        .usable(allOf(hasPendingDamage(), notUsedThisRound(id))));
    }

private static CombatEffectDefinition lessonsEffect(String defId, String cardId, boolean discardCard) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .pressGrant(PressGrant.builder("lessons_press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markRoundUsedAction(sid + ":" + cardId);
                    PlayerView oppCtrl = game.view().player(game.getView(combat.opposingMinionId(sid)).controllerId());
                    eff.set(Attributes.OPTION, "handInspected:" + oppCtrl.hand().size());
                    if (discardCard && !oppCtrl.hand().isEmpty()) {
                        oppCtrl.hand().get(0).moveTo(Region.ASH_HEAP);
                        game.reconcile();
                    }
                }))
                .build();
    }

/**
     * Builds {@code Lessons in the Steel} ({@code 101096}): once per round during damage
     * resolution; {@code [aus][for]} inspect opponent's hand + optional press; {@code [AUS][FOR]}
     * also discard a card from opponent's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder lessonsInTheSteel(String id) {
        return CombatCardHelpers.combatCard(id, "Lessons in the Steel", "aus for", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(lessonsEffect(id + ":aus_for", id, false))
                        .assignable(vampireWithAll("aus", "for"))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerRound_Wave23(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(lessonsEffect(id + ":AUS_FOR", id, true))
                        .assignable(vampireWithAllSuperior("aus", "for"))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerRound_Wave23(id))));
    }

/**
     * Builds {@code Liquefy the Mortal Coil} ({@code 101111}): 2 blood; {@code [vic]} Strike: burn
     * opposing ally OR burn 3 blood from opposing younger vampire (if 0 blood after, end combat);
     * {@code [VIC]} before range vs younger vampire: cannot strike this round, marks next-round
     * initial strike diablerie.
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
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":vic")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":vic:s", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                                            if (isAlly().test(game, opp)) {
                                                opp.burn(Region.ASH_HEAP);
                                                game.reconcile();
                                            } else if (isVampire().test(game, opp)
                                                    && CombatCardHelpers.capacityOf_Wave23(opp) < CombatCardHelpers.capacityOf_Wave23(striker)) {
                                                int burn = Math.min(3, opp.optionalInteger(Attributes.BLOOD, 0));
                                                if (burn > 0) {
                                                    StandardGameActions.payBlood(opp, burn);
                                                }
                                                if (opp.optionalInteger(Attributes.BLOOD, 0) <= 0) {
                                                    combat.enterEndOfCombat();
                                                }
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(2), vsAllyOrYounger)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":VIC")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .forbidsStrike((g, c, eff, m, s) -> c.round() == 1
                                        ? Optional.of("Liquefy the Mortal Coil prevents striking this round")
                                        : Optional.empty())
                                .onAttach((game, combat, eff) -> eff.set(Attributes.OPTION, "diablerizeNextRound"))
                                .build())
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canPayBlood(2), vsYoungerVamp)));
    }

/**
     * Builds {@code Loving Agony} ({@code 101128}): cost 1, close range; {@code [ani]} hand strike
     * +1; {@code [val]} S:CE + 1 unpreventable damage after combat ends; {@code [VAL]} as
     * {@code [val]}, with optional mode to burn 1 extra blood and unlock before combat ends.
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
                        CombatCardHelpers.sceWithPostCombatDamage(id + ":val", CombatCardHelpers.CLOSE_ONLY, 1, false, false),
                        "val", false, 1, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.sceWithPostCombatDamage(id + ":sup", CombatCardHelpers.CLOSE_ONLY, 1, false, false),
                        "val", true, 1, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.sceWithPostCombatDamage(id + ":sup_unlock", CombatCardHelpers.CLOSE_ONLY, 1, false, true),
                        "val", true, 1, allOf(CombatCardHelpers.atRange(CombatRange.CLOSE), canPayBlood(2))));
    }

private static BiPredicate<Game, View> notUsedThisRound(String cardId) {
        return (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                        .map(c -> !c.hasRoundUsedAction(subject.id() + ":" + cardId))
                        .orElse(false);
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
                        CombatCardHelpers.dodgeEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES)
                                .pressGrant(PressGrant.builder("press_end")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()),
                        "ser", false, 0, vsAllyOrYounger))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), vsAllyOrYounger,
                                CombatCardHelpers.notUsedThisRound(id + ":sup"), CombatCardHelpers.opposingPlayingStrikeCard()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> game.view().currentCombat()
                                    .ifPresent(c -> c.markRoundUsedAction(s.id() + ":" + id + ":sup")));
                            av.cancelParent();
                        }));
    }

/**
     * Builds {@code The Khabar: Honor} ({@code 101044}): Banu Haqim; strike: hand strike at +3
     * damage (usable if chosen for a contract on the opposing minion).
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
                                .strikeDefinition(LibraryCardSupport.handStrikeDefinition(id + ":s", id, 3))
                                .build())
                        .assignable(vampireOfClan(BANU_HAQIM_CLAN))
                        .usable(isReady()));
    }

private static NumberRangeArgument xBloodArg() {
        return NumberRangeArgument.builder(Attributes.AMOUNT)
                .min(1)
                .max(av -> av.subject()
                        .map(s -> Math.max(1, s.optionalInteger(Attributes.BLOOD, 0)))
                        .orElse(1))
                .unit("blood")
                .build();
    }
}
