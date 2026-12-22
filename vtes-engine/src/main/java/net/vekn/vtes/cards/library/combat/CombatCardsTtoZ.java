package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Combat library card registrations (53 cards, alphabetical).
 */
public final class CombatCardsTtoZ {

    private CombatCardsTtoZ() {
    }

    /**
     * Registers part 1 of CombatCardsTtoZ (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, tamingTheBeast("101934"));

        add(cards, targetHand("101938"));

        add(cards, targetHead("101939"));

        add(cards, targetLeg("101940"));

        add(cards, targetRetainer("101941"));

        add(cards, CardBuilder.create("101942")
                .name("Target Vitals")
                .type("Combat")
                .aim()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101942:aim")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1))
                        .assignable(isMinion())
                        .usable(CombatShard6StubHelpers.canPlayAimCard())
                        .usable(StandardGameActions.handProviderUsable())));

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
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.LONG)))
                        .usable(StandardGameActions.handProviderUsable()))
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
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.LONG)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101945")
                .name("Taste of Vitae")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    int lost = combat.bloodLostToDamageThisRound(
                                            combat.opposingMinionId(subject.id()));
                                    if (lost > 0) {
                                        int before = subject.optionalInteger(Attributes.BLOOD, 0);
                                        StandardGameActions.gainBloodCapped(subject, lost);
                                        if (subject.optionalInteger(Attributes.BLOOD, 0) > before
                                                && combat.isCombatant(subject.id())) {
                                            combat.recordOathEligiblePair(
                                                    subject.id(), combat.opposingMinionId(subject.id()));
                                        }
                                    }
                                })))
                        .assignable(isVampire())
                        .usable(allOf(
                                isVampire(),
                                notLeavingReadyRegion(),
                                opposingCombatantIsVampire(),
                                opposingMinionLostBloodToDamageThisRound(),
                                notPlayedCombatCardInRound("101945")))
                        .usable(StandardGameActions.handProviderUsable())));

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
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) -> combat.startNewRoundFromEndOfCombat()))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(canPayBlood(1), StandardGameActions::canStartNewRoundAtEndOfCombat))
                        .usable(StandardGameActions.handProviderUsable())));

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
                                .maneuverToCloseForbidden(true)
                                .pressToContinueForbidden(true)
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
                                .costModifier(CombatShard6StubHelpers.terrorFrenzyCostModifier())
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .ifPresent(casterId -> effect.set(
                                                Attributes.SUBJECT, combat.opposingMinionId(casterId)))))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(
                                canPayBlood(1),
                                opposingCombatantIsVampire(),
                                opposingCombatantCanBeAffectedByFrenzy(),
                                notPlayedCombatModeInCombat("101960:sup")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101966")
                .name("Theft of Vitae")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101966:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("101966:inf", 1)))
                        .assignable(vampireWith("tha"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101966:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("101966:sup", 2)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, thinBlood("101970"));

        add(cards, thoughtsBetrayed("101976"));

        add(cards, threesACrowd("101979"));

        add(cards, CardBuilder.create("101982")
                .name("Thrown Gate")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101982:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.CHOOSE_STRIKES)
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
                        .assignable(vampireWith("pot"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101982:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.CHOOSE_STRIKES)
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
                        .assignable(vampireWithSuperior("pot"))
                        .usable(StandardGameActions.handProviderUsable())));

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

        add(cards, tongueOfTheSerpent("101988"));

        add(cards, toreadorsBane("101991"));

        add(cards, tormentTheSoul("101992"));

        add(cards, CardBuilder.create("101993")
                .name("Torn Signpost")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .baseStrengthOverride(2))
                        .assignable(vampireWith("pot"))
                        .usable((game, subject) -> !LibraryCombatHelpers.hasPreternaturalStrength(subject))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .baseStrengthOverride(3))
                        .assignable(vampireWithSuperior("pot"))
                        .usable((game, subject) -> !LibraryCombatHelpers.hasPreternaturalStrength(subject))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, torrent("101995"));

        add(cards, torturedConfession("101996"));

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
                                .ifPresent(card -> CombatShard6StubHelpers.resolveTouchOfOblivionUnlock(game, card))))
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
                                                        .map(game::getView)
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
                        .usable(canPayBlood(2))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102283:sup", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) ->
                                                CombatShard6StubHelpers.resolveTouchOfOblivionSuperior(
                                                        game, combat, striker, opposing))
                                        .build()))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(canPayBlood(2))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, trackersMark("102003"));

        add(cards, tranquility("102008"));

        add(cards, CardBuilder.create("102362")
                .name("Tranquility Shield")
                .type("Combat")
                .clan("Salubri")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.tranquilityShieldEffect(1))
                        .assignable(allOf(vampireWith("for"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(canPayBlood(1), inCombatRound(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.tranquilityShieldEffect(2))
                        .assignable(allOf(vampireWithSuperior("for"), hasClan(Clan.SALUBRI)))
                        .usable(allOf(canPayBlood(1), inCombatRound(1)))
                        .usable(StandardGameActions.handProviderUsable())));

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
                                            if (combat.pressContinues()) {
                                                return;
                                            }
                                            int counters = card.optionalInteger(Attributes.COUNTERS, 0);
                                            if (counters > 0) {
                                                card.set(Attributes.COUNTERS, counters - 1);
                                                combat.setPressContinues(true);
                                            }
                                        }))
                                .onCombatEnd((game, combat, effect) -> effect.sourceCardId()
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isMinion())
                        .usable(inCombatRound(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, twistingTheKnife("102051"));

        add(cards, typhonicBeast("102054"));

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
                                        .ifPresent(sid -> combat.applyUndeadPersistence(sid, true))))
                        .assignable(vampireWith("for"))
                        .usable((game, subject) -> game != null && subject != null
                                && game.view().currentCombat()
                                .map(c -> c.isGoingToTorpor(subject.id()))
                                .orElse(false))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102060:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(2)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(hasPendingDamage())
                        .usable(StandardGameActions.handProviderUsable())));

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

        add(cards, undyingTenacity("102068"));

        add(cards, CardBuilder.create("102071")
                .name("Unflinching Persistence")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102071:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .duration(CombatEffectDuration.STRIKE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("for"))
                        .usable(hasPendingDamage())
                        .usable(StandardGameActions.handProviderUsable()))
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
                        .assignable(vampireWithSuperior("for"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, unholyPenance("102072"));

        add(cards, upYours("102083"));
    }

    /**
     * Registers part 2 of CombatCardsTtoZ (18 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, vampiricSpeed("102089"));

        add(cards, vanishFromTheMindsEye("102090"));

        add(cards, vascularExplosion("102091"));

        add(cards, vengeanceOfSamiel("102106"));

        add(cards, vitaeBlock("102127"));

        add(cards, CardBuilder.create("102266")
                .name("Voracious Vermin")
                .type("Combat")
                .disciplines("ani")
                .combatEffect(CombatEffectDefinition.builder("102266:burn_weapon")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .initialUses(1)
                        .strikeDefinition(StrikeDefinition.builder("102266:burn_weapon", StrikeKind.SPECIAL)
                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                .resolver((game, combat, striker, source, declared, opposing) ->
                                        CombatShard6StubHelpers.resolveVoraciousVerminBurnWeapon(
                                                game, combat, striker, source, opposing))
                                .build())
                        .forbidsStrike((game, combat, effect, striker, candidate) -> {
                            if (Optional.of(striker.id()).equals(effect.subjectId())
                                    && effect.hasRemainingUses()
                                    && combat.strikePass() >= 1
                                    && candidate.kind() != StrikeKind.NONE
                                    && !"102266:burn_weapon".equals(candidate.strikeDefinitionId())) {
                                return Optional.of("Additional strike from Voracious Vermin must burn weapon");
                            }
                            return Optional.empty();
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102266:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWith("ani"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102266:dodge_sup", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build())
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                        combat.addLimitedAdditionalStrike(subject.id());
                                        CombatEffectView sub = CombatEffectView.builder(game)
                                                .combatId(combat.id())
                                                .definitionId("102266:burn_weapon")
                                                .duration(CombatEffectDuration.ROUND)
                                                .usesRemaining(1)
                                                .index(combat.nextEffectSequence())
                                                .subjectId(subject.id())
                                                .sourceCardId(effect.sourceCardId().orElse(null))
                                                .cardId("102266")
                                                .build();
                                        effect.optionalId(Attributes.TARGET_CARD)
                                                .ifPresent(wid -> sub.set(Attributes.TARGET_CARD, wid));
                                        combat.reconcile();
                                    }
                                })))
                        .argument(CombatShard6StubHelpers.voraciousVerminWeaponArgument())
                        .assignable(vampireWithSuperior("ani"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102139")
                .name("Walk of Flame")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102139:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "102139:inf",
                                        StrikeKind.SPECIAL,
                                        1,
                                        DamageType.AGGRAVATED,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(vampireWith("tha"))
                        .usable((g, s) -> g.view().currentCombat()
                                .map(c -> c.round() > 1
                                        || (c.round() == 1
                                        && StandardGameActions
                                        .allowsFirstRoundBloodSorceryStrike(g, s)))
                                .orElse(false))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102139:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "102139:sup",
                                        StrikeKind.SPECIAL,
                                        2,
                                        DamageType.AGGRAVATED,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable((g, s) -> g.view().currentCombat()
                                .map(c -> c.round() > 1
                                        || (c.round() == 1
                                        && StandardGameActions
                                        .allowsFirstRoundBloodSorceryStrike(g, s)))
                                .orElse(false))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102347")
                .name("Wall of Filth")
                .type("Combat")
                .path("Caine")
                .disciplines("pro tha")
                .combatEffect(CombatShard6StubHelpers.wallOfFilthPreventEffect("102347:prevent_inf", false))
                .combatEffect(CombatShard6StubHelpers.wallOfFilthPreventEffect("102347:prevent_sup", true))
                .providedGameAction(GameActionDefinitionBuilder.create("102347:burn")
                        .name("Burn Wall of Filth to prevent 2 damage")
                        .combat()
                        .inPlayProvidedAbility()
                        .assignable(isVampire())
                        .usable(CombatShard6StubHelpers::canBurnWallOfFilth)
                        .evaluate(CombatShard6StubHelpers::resolveBurnWallOfFilth))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.wallOfFilthAttachEffect(DisciplineLevel.INFERIOR))
                        .assignable(allOf(vampireWith("pro"), hasPath("Caine")))
                        .usable(notHasAttachedCard("102347"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.wallOfFilthAttachEffect(DisciplineLevel.SUPERIOR))
                        .assignable(allOf(vampireWithSuperior("pro"), hasPath("Caine")))
                        .usable(notHasAttachedCard("102347"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.wallOfFilthAttachEffect(DisciplineLevel.INFERIOR))
                        .assignable(allOf(vampireWith("tha"), hasPath("Caine")))
                        .usable(notHasAttachedCard("102347"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.wallOfFilthAttachEffect(DisciplineLevel.SUPERIOR))
                        .assignable(allOf(vampireWithSuperior("tha"), hasPath("Caine")))
                        .usable(notHasAttachedCard("102347"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, waveOfLethargy("102161"));

        add(cards, weakness("102163"));

        add(cards, CardBuilder.create("102164")
                .name("Weather Control")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102164:inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(
                                notPlayedCombatCardInCombat("102164"),
                                (game, subject) -> game != null && game.view().currentCombat()
                                        .map(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102164:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(
                                notPlayedCombatCardInCombat("102164"),
                                (game, subject) -> game != null && game.view().currentCombat()
                                        .map(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102169")
                .name("Weighted Walking Stick")
                .type("Combat")
                .combatEffect(CombatEffectDefinition.builder("102169:counter_burn")
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(-1)
                        .onDamageQueued(CombatShard6StubHelpers::applyWeightedWalkingStickCounterBurn))
                .weapon(WeaponDefinition.builder(StrikeDefinition.builder("102169:strike", StrikeKind.WEAPON_STRIKE)
                                .allowedRanges(CombatRange.CLOSE)
                                .resolver((game, combat, striker, source, declared, opposing) ->
                                        CombatShard6StubHelpers.resolveWeightedWalkingStickStrike(
                                                game, combat, striker, source, opposing))
                                .build())
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102169:equip")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, effect) -> effect.sourceCardId()
                                        .map(game::getView)
                                        .ifPresent(card -> effect.subject().ifPresent(subject -> {
                                            card.set(Attributes.COUNTERS, 5);
                                            card.set(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, true);
                                            card.moveTo(Region.IN_PLAY);
                                            subject.attachView(card);
                                            card.optionalId(Attributes.CONTROLLER)
                                                    .flatMap(ctrlId -> game.views()
                                                            .filter(v -> ctrlId.equals(v.id()))
                                                            .filter(PlayerView.class::isInstance)
                                                            .map(PlayerView.class::cast)
                                                            .findFirst())
                                                    .ifPresent(PlayerView::reconcile);
                                            subject.reconcile();
                                        }))))
                        .assignable(isMinion())
                        .usable(allOf(
                                inCombatRound(1),
                                notHasAttachedCard("102169"),
                                CombatShard6StubHelpers.notEquipmentOrWeaponForbidden()))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, wellAimedCar("102171"));

        add(cards, whistlingUpTheBeast("102177"));

        add(cards, CardBuilder.create("102185")
                .name("Wind Dance")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102185:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWith("tha"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(2)
                                .strikeDefinition(StrikeDefinition.builder("102185:dodge_sup", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build())
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                        combat.addLimitedAdditionalStrike(subject.id());
                                    }
                                }))
                                .forbidsStrike((game, combat, effect, striker, candidate) -> {
                                    if (Optional.of(striker.id()).equals(effect.subjectId())
                                            && effect.hasRemainingUses()
                                            && combat.strikePass() >= 1
                                            && candidate.kind() != StrikeKind.NONE
                                            && candidate.kind() != StrikeKind.DODGE) {
                                        return Optional.of("Additional strike from Wind Dance must be dodge");
                                    }
                                    return Optional.empty();
                                }))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, withering("102188"));

        add(cards, CardBuilder.create("102190")
                .name("Wolf Claws")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102190:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .ifPresent(combat::upgradePendingHandDamageToAggravated)))
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102190:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, zipGun("102208"));
    }

    private static CombatEffectDefinition.Builder burnOpponentBloodBeforeStrikes(
            String defId, int amount) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_STRIKES)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    View opp = game.getView(combat.opposingMinionId(s.id()));
                    if (opp != null && isVampire().test(game, opp)) {
                        int toBurn = Math.min(amount, opp.optionalInteger(Attributes.BLOOD, 0));
                        if (toBurn > 0) {
                            StandardGameActions.payBlood(opp, toBurn);
                        }
                    }
                }));
    }

    private static boolean isMasterDisciplineCard(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.DISCIPLINE_MASTER)))
                .orElse(false);
    }

    private static CombatEffectDefinition.Builder limitedAddStrikeEffect(String id) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                    if (combat.canGainLimitedAdditionalStrike(s.id())) {
                        combat.addLimitedAdditionalStrike(s.id());
                    }
                }));
    }

    private static BiPredicate<Game, View> opposingHasMasterDiscipline() {
        return (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> opp.attachedViews().stream()
                        .anyMatch(v -> v.isInPlay() && !v.isContested() && isMasterDisciplineCard(v)))
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingIsVampire() {
        return (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp))
                .orElse(false);
    }

    private static EntityChoiceArgument opposingMasterDisciplineArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose a Master: Discipline card on the opposing vampire to burn")
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject().flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> opp.attachedViews().stream()
                                .filter(v -> v.isInPlay() && !v.isContested() && isMasterDisciplineCard(v))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Builds {@code Taming the Beast} ({@code 101934}): Reflex; {@code [abo][REFLEX]} cancel a
     * frenzy card played on this vampire; {@code [abo]} Strike: hand strike +1 damage, cannot
     * cancel frenzy cards nor press to end this combat; {@code [ABO]} Strike: burn opposing
     * equipment, cannot cancel frenzy cards nor press to end.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tamingTheBeast(String id) {
        String noPressEndId = id + ":no_press_end";
        return CombatCardHelpers.combatCard(id, "Taming the Beast", "abo", null, 0, false, true, false)
                .combatEffect(CombatEffectDefinition.builder(noPressEndId)
                        .duration(CombatEffectDuration.COMBAT)
                        .pressToEndForbidden(true)
                        .frenzyCancelForbidden(true))
                .gameAction(CombatCardHelpers.cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        CombatCardHelpers.attachCombatSubEffect(
                                                game, combat, noPressEndId, CombatEffectDuration.COMBAT, s, -1, id)))
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        id + ":inf_strike", 1, DamageType.NORMAL, false)),
                        "abo", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                                CombatEffectDefinition.builder(id + ":sup")
                                        .duration(CombatEffectDuration.STRIKE)
                                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                                        .initialUses(1)
                                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                                CombatCardHelpers.attachCombatSubEffect(
                                                        game, combat, noPressEndId, CombatEffectDuration.COMBAT, s, -1, id)))
                                        .strikeDefinition(StrikeDefinition.builder(id + ":sup_strike", StrikeKind.SPECIAL)
                                                .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                                    if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                                        return;
                                                    }
                                                    UUID oppId = combat.opposingMinionId(striker.id());
                                                    UUID equipId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                                                    if (equipId != null && game.hasView(equipId)) {
                                                        View eq = game.getView(equipId);
                                                        if (eq.isInPlay()
                                                                && !eq.isContested()
                                                                && oppId.equals(eq.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                                                && CombatCardHelpers.isEquipmentView(eq)) {
                                                            StandardGameActions.burnPermanentToAshHeap(game, eq);
                                                        }
                                                    }
                                                })
                                                .build()),
                                "abo", true, 0, allOf(
                                        CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE),
                                        CombatCardHelpers.opposingHasEquipment()))
                        .argument(CombatCardHelpers.opposingEquipmentArgument()));
    }

    /**
     * Builds {@code Target Hand} ({@code 101938}): Aim (once per strike); if damage inflicted on
     * opposing minion -> -1 strength this action and may destroy a weapon on opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder targetHand(String id) {
        return CombatCardHelpers.combatCard(id, "Target Hand", null, null, 0, false)
                .aim()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aim")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach((game, combat, eff) ->
                                        CombatShard6StubHelpers.attachTargetHandChoice(eff))
                                .build())
                        .argument(CombatShard6StubHelpers.targetHandWeaponArgument())
                        .assignable(isMinion())
                        .usable(CombatShard6StubHelpers.canPlayAimCard())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Target Head} ({@code 101939}): Aim (once per strike); strike does +2 damage; if
     * damage inflicted, opposing minion cannot use additional strikes or presses this round and
     * striker may set next round's range.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder targetHead(String id) {
        return CombatCardHelpers.combatCard(id, "Target Head", null, null, 0, false)
                .aim()
                .combatEffect(CombatEffectDefinition.builder(id + ":lock")
                        .duration(CombatEffectDuration.ROUND)
                        .additionalStrikesForbidden(true)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aim")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach((game, combat, eff) ->
                                        CombatShard6StubHelpers.attachTargetHeadChoice(eff))
                                .build())
                        .argument(CombatShard6StubHelpers.targetHeadRangeArgument())
                        .assignable(isMinion())
                        .usable(CombatShard6StubHelpers.canPlayAimCard())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Target Leg} ({@code 101940}): Aim (once per strike); if damage inflicted on
     * opposing minion -> restricts opponent's maneuvers and presses to {@code [obf]}/{@code [tha]}/
     * {@code [FLIGHT]} this action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder targetLeg(String id) {
        return CombatCardHelpers.combatCard(id, "Target Leg", null, null, 0, false)
                .aim()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aim")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .build())
                        .assignable(isMinion())
                        .usable(CombatShard6StubHelpers.canPlayAimCard())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Target Retainer} ({@code 101941}): Aim (once per strike); target a retainer on
     * opponent OR inflict +1 damage to opposing minion when damage is successfully inflicted.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder targetRetainer(String id) {
        return CombatCardHelpers.combatCard(id, "Target Retainer", null, null, 0, false)
                .aim()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aim")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach((game, combat, eff) ->
                                        CombatShard6StubHelpers.attachTargetRetainerChoice(eff))
                                .build())
                        .argument(CombatShard6StubHelpers.targetRetainerArgument())
                        .assignable(isMinion())
                        .usable(CombatShard6StubHelpers.canPlayAimCard())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Thin Blood} ({@code 101970}): cost 1, close range before strikes, max 1/round;
     * {@code [qui]} opposing vampire burns 1 blood; {@code [QUI]} opposing vampire burns 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder thinBlood(String id) {
        BiPredicate<Game, View> usable = allOf(
                CombatCardHelpers.atRange(CombatRange.CLOSE),
                CombatCardHelpers.opposingIsVampire(),
                notPlayedCombatCardInRound(id));
        return CombatCardHelpers.combatCard_Wave9(id, "Thin Blood", "qui", 1)
                .gameAction(LibraryCardSupport.discOption(burnOpponentBloodBeforeStrikes(id + ":inf", 1), "qui", false, 1, usable))
                .gameAction(LibraryCardSupport.discOption(burnOpponentBloodBeforeStrikes(id + ":sup", 2), "qui", true, 1, usable));
    }

    /**
     * Builds {@code Thoughts Betrayed} ({@code 101976}): cost 2, before range on first round;
     * {@code [dom]} opposing minion takes 1 additional damage during normal strike resolution on
     * round 1; {@code [DOM]} opposing minion cannot play strike cards for the duration of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder thoughtsBetrayed(String id) {
        String supLockId = id + ":sup_lock";
        return CombatCardHelpers.combatCard_Wave9(id, "Thoughts Betrayed", "dom", 2)
                .combatEffect(CombatEffectDefinition.builder(supLockId)
                        .duration(CombatEffectDuration.COMBAT)
                        .strikeCardsForbidden(true))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onStrikeResolve((game, combat, eff) -> {
                                    if (combat.round() != 1) {
                                        return;
                                    }
                                    eff.subjectId().ifPresent(subId -> combat.addPendingDamagePacket(
                                            DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(subId))
                                                    .sourceKind(DamageSourceKind.CARD)
                                                    .sourceEntityId(eff.id())
                                                    .sourceCardId(id)
                                                    .damageType(DamageType.NORMAL)
                                                    .initialAmount(1)
                                                    .build()));
                                }),
                        "dom", false, 2, CombatCardHelpers.isCombatRound_Wave9(1)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(casterId ->
                                        CombatCardHelpers.attachCombatSubEffect(
                                                game, combat, supLockId, CombatEffectDuration.COMBAT,
                                                combat.opposingMinionId(casterId), -1, id))),
                        "dom", true, 2, CombatCardHelpers.isCombatRound_Wave9(1)));
    }

    /**
     * Builds {@code Three's a Crowd} ({@code 101979}): 1 blood; ready unlocked Blood Brother not
     * in combat (same circle as Blood Brother in combat); before range: range is automatically
     * close and the Blood Brother in combat gets 1 optional press to continue.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder threesACrowd(String id) {
        BiPredicate<Game, View> sameCircleInCombat = (game, subject) -> CombatCardHelpers.findSameCircleCombatant(game, subject)
                .isPresent();
        String pressDefId = id + ":press_def";
        return CombatCardHelpers.combatCard_Wave19(id, "Three's a Crowd", null, Clan.BLOOD_BROTHER, 1, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(pressDefId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("press_continue")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":crowd")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .flatMap(sid -> CombatCardHelpers.findSameCircleCombatant(game, game.getView(sid)))
                                        .ifPresent(bb -> {
                                            combat.setRangeBeforeDetermine(bb.id(), CombatRange.CLOSE, null);
                                            CombatCardHelpers.attachCombatSubEffect(game, combat, pressDefId,
                                                    CombatEffectDuration.ROUND, bb.id(), 1, id);
                                        }))
                                .build())
                        .assignable(vampireOfClan(Clan.BLOOD_BROTHER))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), sameCircleInCombat))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Tongue of the Serpent} ({@code 101988}): close range; {@code [ser]} steal 1 blood/life;
     * {@code [SER]} steal 2 blood/life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tongueOfTheSerpent(String id) {
        return CombatCardHelpers.combatCard(id, "Tongue of the Serpent", "ser", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.stealBloodEffect(id + ":inf", 1, CombatCardHelpers.CLOSE_ONLY, true), "ser", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.stealBloodEffect(id + ":sup", 2, CombatCardHelpers.CLOSE_ONLY, true), "ser", true, 0, null));
    }

    /**
     * Builds {@code Toreador's Bane} ({@code 101991}): usable vs Toreador, Toreador antitribu,
     * ally, or younger vampire; {@code [pre]} S:CE; {@code [mel]} S:CE and continue non-bleed
     * non-political action; {@code [MEL]} S:CE and continue any action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder toreadorsBane(String id) {
        BiPredicate<Game, View> targetOk = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp)
                        || hasClan(Clan.TOREADOR).test(game, opp)
                        || hasClan(Clan.TOREADOR_ANTITRIBU).test(game, opp)
                        || (isVampire().test(game, opp)
                        && opp.integerValue(Attributes.CAPACITY, 0).value()
                        < subject.integerValue(Attributes.CAPACITY, 0).value()))
                .orElse(false);
        return CombatCardHelpers.combatCard_Wave9(id, "Toreador's Bane", "mel pre", 0)
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.sceEffect(id + ":pre", CombatCardHelpers.BOTH_RANGES, false), "pre", false, 0, targetOk))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.sceContinueActionEffect(id + ":mel", CombatCardHelpers.BOTH_RANGES, false, false),
                        "mel", false, 0, targetOk))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.sceContinueActionEffect(id + ":sup", CombatCardHelpers.BOTH_RANGES, true, true),
                        "mel", true, 0, targetOk));
    }

    /**
     * Builds {@code Torment the Soul} ({@code 101992}): not round 1; {@code [nec]} 1R; {@code [NEC]} 1R agg.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tormentTheSoul(String id) {
        return CombatCardHelpers.combatCard(id, "Torment the Soul", "nec", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 1, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "nec", false, 0, CombatCardHelpers.roundAtLeast(2)))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 1, DamageType.AGGRAVATED, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "nec", true, 0, CombatCardHelpers.roundAtLeast(2)));
    }

    /**
     * Builds {@code Torrent} ({@code 101995}): cost 2; {@code [cel]} limited additional strike;
     * {@code [CEL]} S:CE continuing action if blocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder torrent(String id) {
        return CombatCardHelpers.combatCard(id, "Torrent", "cel", 2)
                .gameAction(CombatCardHelpers.discOption(limitedAddStrikeEffect(id + ":inf"), "cel", false, 2, canGainLimitedAdditionalStrike()))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":sup", true, false, false), "cel", true, 2, null));
    }

    /**
     * Builds {@code Tortured Confession} ({@code 101996}): 1 blood; usable when opposing vampire
     * goes into torpor -> combat ends and inspect opposing controller's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder torturedConfession(String id) {
        return CombatCardHelpers.combatCard(id, "Tortured Confession", null, null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":confess")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND, CombatStep.PRESS)
                                .onAttach(CombatShard6StubHelpers::attachTorturedConfession)
                                .build())
                        .argument(CombatShard6StubHelpers.torturedConfessionChoiceArgument())
                        .assignable(isVampire())
                        .usable(allOf(canPayBlood(1), CombatShard6StubHelpers.canPlayTorturedConfession()))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Tracker's Mark} ({@code 102003}): Salubri antitribu, Burn Option, once per
     * combat; play when opposing minion loses blood/life to damage -> attach to opposing minion
     * (+1 intercept to Salubri antitribu vs host; Tremere/Baali D enter-combat; host +1 stealth
     * action to burn).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder trackersMark(String id) {
        return CombatCardHelpers.combatCard(id, "Tracker's Mark", null, Clan.SALUBRI_ANTITRIBU, 0, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":mark")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE,
                                        CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND,
                                        CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid ->
                                        CombatCardHelpers.attachCombatCardToTarget_Wave23(
                                                game, eff, combat.opposingMinionId(sid),
                                                card -> card.set(Attributes.TRACKERS_MARK_MARKER, sid))))
                                .build())
                        .assignable(vampireOfClan(Clan.SALUBRI_ANTITRIBU))
                        .usable(allOf(
                                isReady(),
                                notPlayedCombatCardInCombat(id),
                                CombatShard6StubHelpers.opposingLostBloodOrLifeToDamageInCombat()))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(CombatShard6StubHelpers.trackersMarkEnterCombatAction())
                .providedGameAction(CombatShard6StubHelpers.burnAttachedCardAction(id, "Tracker's Mark"));
    }

    /**
     * Builds {@code Tranquility} ({@code 102008}): ready vampire not involved in combat;
     * {@code [dom]} cancel a frenzy card as it is played; {@code [DOM]} as above and target of
     * frenzy card gets 1 optional press to end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder tranquility(String id) {
        String pressEndId = id + ":press_end";
        return CombatCardHelpers.combatCard(id, "Tranquility", "dom", null, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(pressEndId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder(pressEndId)
                                .direction(PressDirection.END)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(CombatShard6StubHelpers.tranquilityCancelAction(false, pressEndId))
                .gameAction(CombatShard6StubHelpers.tranquilityCancelAction(true, pressEndId));
    }

    /**
     * Builds {@code Twisting the Knife} ({@code 102051}): 1 blood, damage resolution when
     * inflicting ≥ 3 hand/melee strike damage, once per strike pass; {@code [pot]} +1 damage;
     * {@code [POT]} +1 damage + optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder twistingTheKnife(String id) {
        BiPredicate<Game, View> usable = allOf(
                isReady(),
                canPayBlood(1),
                notPlayedCombatCardInStrikePass(id),
                CombatShard6StubHelpers.twistingTheKnifeInflictedThreePlus());
        return CombatCardHelpers.combatCard(id, "Twisting the Knife", "pot", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatShard6StubHelpers.twistingKnifeEffect(id + ":pot", false))
                        .assignable(vampireWith("pot"))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatShard6StubHelpers.twistingKnifeEffect(id + ":POT", true))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Typhonic Beast} ({@code 102054}): cost 1, before range; {@code [ser]} +1 strength
     * this combat; {@code [pot][ser]} +1 strength + prevent 1 each round; {@code [POT][SER]} as above + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder typhonicBeast(String id) {
        CombatEffectDefinition.Builder ser = CombatEffectDefinition.builder(id + ":ser")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Typhonic Beast: +1 strength");
        CombatEffectDefinition.Builder dualInf = CombatCardHelpers.perRoundPreventEffect(id + ":inf", 1, false)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Typhonic Beast: +1 strength");
        CombatEffectDefinition.Builder dualSup = CombatCardHelpers.perRoundPreventEffect(id + ":sup", 1, false)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Typhonic Beast: +1 strength")
                .pressCurrentRoundOnly(true)
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return CombatCardHelpers.combatCard(id, "Typhonic Beast", "pot ser", 1)
                .gameAction(CombatCardHelpers.discOption(ser, "ser", false, 1, null))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(dualInf)
                        .assignable(allOf(vampireWith("pot"), vampireWith("ser")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(dualSup)
                        .assignable(allOf(vampireWithSuperior("pot"), vampireWithSuperior("ser")))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Undying Tenacity} ({@code 102068}): {@code [for]} defer torpor until end of combat
     * (without 3-round stalemate); {@code [FOR]} press or prevent 1 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder undyingTenacity(String id) {
        BiPredicate<Game, View> goingToTorpor = (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                .map(c -> c.isGoingToTorpor(subject.id()) && !c.hasUndeadPersistence(subject.id()))
                .orElse(false);
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS, CombatStep.END_OF_ROUND)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.applyUndeadPersistence(s.id(), false)));
        return CombatCardHelpers.combatCard(id, "Undying Tenacity", "for", 0)
                .gameAction(CombatCardHelpers.discOption(inf, "for", false, 0, goingToTorpor))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":sup_press", PressDirection.EITHER), "for", true, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.preventEffect(id + ":sup_prev", 1, true, false), "for", true, 0, hasPendingDamage()));
    }

    /**
     * Builds {@code Unholy Penance} ({@code 102072}): 1 blood; {@code [pre]} Strike: combat ends;
     * {@code [PRE]} Strike: combat ends (ranged) + attach to opposing minion after combat ends
     * (max 1; striker gets +1 bleed vs controller; host may burn as +1 stealth action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder unholyPenance(String id) {
        return CombatCardHelpers.combatCard(id, "Unholy Penance", "pre", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pre")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":pre:s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":PRE")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":PRE:s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) ->
                                                CombatShard6StubHelpers.queueUnholyPenanceAttach(
                                                        game, combat, striker, source))
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(CombatShard6StubHelpers.burnAttachedCardAction(id, "Unholy Penance"));
    }

    /**
     * Builds {@code Up Yours!} ({@code 102083}): 1 blood, close range; choose a weapon possessed
     * by opposing minion -> Strike: X damage where X is the pool cost of that weapon.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder upYours(String id) {
        BiPredicate<Game, View> oppHasWeapon = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> !CombatCardHelpers.weaponsOf(opp).isEmpty())
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "Up Yours!", null, null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                                return;
                                            }
                                            int dmg = source.optionalId(Attributes.TARGET_CARD)
                                                    .flatMap(wid -> CombatCardHelpers.findView(game, wid))
                                                    .flatMap(View::optionalCard)
                                                    .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST))
                                                    .orElse(0);
                                            if (dmg > 0) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId(id)
                                                        .damageType(DamageType.NORMAL)
                                                        .initialAmount(dmg)
                                                        .build());
                                            }
                                        })
                                        .build()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a weapon possessed by the opposing minion")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                                        .map(opp -> CombatCardHelpers.weaponsOf(opp).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE), oppHasWeapon))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Vampiric Speed} ({@code 102089}): {@code [cel]} dodge; {@code [CEL]} dodge + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vampiricSpeed(String id) {
        return CombatCardHelpers.combatCard(id, "Vampiric Speed", "cel", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES, false, null, false), "cel", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":sup", CombatCardHelpers.BOTH_RANGES, false, PressDirection.EITHER, false), "cel", true, 0, null));
    }

    /**
     * Builds {@code Vanish from the Mind's Eye} ({@code 102090}): {@code [obf]} press to end; {@code [OBF]} press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vanishFromTheMindsEye(String id) {
        return CombatCardHelpers.combatCard(id, "Vanish from the Mind's Eye", "obf", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":inf", PressDirection.END), "obf", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":sup", PressDirection.EITHER), "obf", true, 0, null));
    }

    /**
     * Builds {@code Vascular Explosion} ({@code 102091}): cost 2, close range; {@code [qui]} 2 unpreventable (+1 vs ally);
     * {@code [QUI]} 3 unpreventable (+1 vs ally).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vascularExplosion(String id) {
        return CombatCardHelpers.combatCard(id, "Vascular Explosion", "qui", 2)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, CombatCardHelpers.CLOSE_ONLY, true, false, null, true), "qui", false, 2, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, CombatCardHelpers.CLOSE_ONLY, true, false, null, true), "qui", true, 2, null));
    }

    /**
     * Builds {@code Vengeance of Samiel} ({@code 102106}): cost 1; {@code [pot]} hand or melee
     * weapon strike +1; {@code [val]} as above, undodgeable; {@code [VAL]} +2, undodgeable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vengeanceOfSamiel(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Vengeance of Samiel", "val pot", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":pot", 1, 1, false, null))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(canPayBlood(1), CombatCardHelpers.atRange(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":val", 1, 1, true, null))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWith("val"))
                        .usable(allOf(canPayBlood(1), CombatCardHelpers.atRange(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":sup", 2, 2, true, null))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(canPayBlood(1), CombatCardHelpers.atRange(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Vitae Block} ({@code 102127}): before range vs vampire, max 1/combat;
     * {@code [ani]} 1 optional press this round; {@code [obe]} put in play and move up to 2 blood
     * from opposing vampire to this card (returned during controller's unlock phase & burn);
     * {@code [OBE]} move up to 3 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder vitaeBlock(String id) {
        BiPredicate<Game, View> req = allOf(opposingIsVampire(), notPlayedCombatCardInCombat(id));
        return CombatCardHelpers.combatCard(id, "Vitae Block", "obe ani", null, 0, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":ani")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()),
                        "ani", false, 0, req))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                                vitaeBlockObeEffect(id + ":obe", 2), "obe", false, 0, req)
                        .argument(CombatShard6StubHelpers.vitaeBlockAmountArgument(2)))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                                vitaeBlockObeEffect(id + ":OBE", 3), "obe", true, 0, req)
                        .argument(CombatShard6StubHelpers.vitaeBlockAmountArgument(3)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_return")
                        .name("Vitae Block: Return Blood and Burn")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> CombatShard6StubHelpers.resolveVitaeBlockUnlockReturn(game, src))));
    }

    private static CombatEffectDefinition.Builder vitaeBlockObeEffect(String defId, int maxBlood) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> CombatShard6StubHelpers.attachVitaeBlockObe(game, combat, eff, maxBlood));
    }

    /**
     * Builds {@code Wave of Lethargy} ({@code 102161}): 1 blood, before range, max 1/round;
     * {@code [qui]} cards providing maneuvers/presses cost opposing vampire +1 blood this round;
     * {@code [QUI]} as above and strike cards cost opposing vampire +1 blood this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder waveOfLethargy(String id) {
        return CombatCardHelpers.combatCard(id, "Wave of Lethargy", "qui", null, 1, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(waveOfLethargyEffect(id + ":inf", false),
                        "qui", false, 1, notPlayedCombatCardInRound(id)))
                .gameAction(CombatCardHelpers.discOption_Wave15(waveOfLethargyEffect(id + ":sup", true),
                        "qui", true, 1, notPlayedCombatCardInRound(id)));
    }

    private static CombatEffectDefinition.Builder waveOfLethargyEffect(String defId, boolean includeStrikes) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .costModifier(CombatShard6StubHelpers.waveOfLethargyCostModifier(includeStrikes));
    }

    /**
     * Builds {@code Weakness} ({@code 102163}): cost 1; {@code [qui]} Strike: burn one Master:
     * Discipline card on opposing vampire (removing excess blood); {@code [QUI]} as above and
     * inflict 1 damage on opposing vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder weakness(String id) {
        BiPredicate<Game, View> closeVsVamp = allOf(
                CombatCardHelpers.atRange(CombatRange.CLOSE), CombatCardHelpers.opposingIsVampire());
        return CombatCardHelpers.combatCard_Wave9(id, "Weakness", "qui", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(weaknessStrikeEffect(id + ":inf", id, false))
                        .argument(opposingMasterDisciplineArgument())
                        .assignable(vampireWith("qui"))
                        .usable(allOf(canPayBlood(1), closeVsVamp, opposingHasMasterDiscipline()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(weaknessStrikeEffect(id + ":sup", id, true))
                        .argument(CombatShard6StubHelpers.optionalOpposingMasterDisciplineArgument(
                                CombatCardsTtoZ::isMasterDisciplineCard))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(canPayBlood(1), closeVsVamp))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition.Builder weaknessStrikeEffect(String defId, String cardId, boolean withDamage) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(defId, StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            UUID targetId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (opp != null && targetId != null && game.hasView(targetId)) {
                                View discCard = game.getView(targetId);
                                if (discCard.isInPlay()
                                        && !discCard.isContested()
                                        && oppId.equals(discCard.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                        && isMasterDisciplineCard(discCard)) {
                                    StandardGameActions.burnPermanentToAshHeap(game, discCard);
                                    int cap = opp.integerValue(Attributes.CAPACITY, 0).value();
                                    int blood = opp.optionalInteger(Attributes.BLOOD, 0);
                                    if (blood > cap) {
                                        opp.set(Attributes.BLOOD, cap);
                                    }
                                }
                            }
                            if (withDamage && opp != null && isVampire().test(game, opp)) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .build());
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code Well-Aimed Car} ({@code 102171}): long range only, not round 1; {@code [pot]} 4R; {@code [POT]} 4R + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder wellAimedCar(String id) {
        BiPredicate<Game, View> cond = allOf(CombatCardHelpers.atRange(CombatRange.LONG), CombatCardHelpers.roundAtLeast(2));
        return CombatCardHelpers.combatCard(id, "Well-Aimed Car", "pot", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 4, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, false, false, null, false), "pot", false, 0, cond))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 4, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, false, false, PressDirection.EITHER, false), "pot", true, 0, cond));
    }

    private static CombatEffectDefinition.Builder whistlingEffect(
            String defId, String cardId, String oppLockId, boolean withManeuver) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                        CombatCardHelpers.attachCombatSubEffect(game, combat, oppLockId, CombatEffectDuration.COMBAT,
                                combat.opposingMinionId(s), -1, cardId)));
        if (withManeuver) {
            b.maneuverGrant(ManeuverGrant.builder("maneuver")
                    .direction(CombatRangeDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .usableWhen((g, c, m, s) -> s != null && c instanceof CombatView cv
                            && s.optionalInteger(Attributes.PLAYED_ROUND, cv.round()) == cv.round())
                    .build());
        }
        return b;
    }

    /**
     * Builds {@code Whistling Up the Beast} ({@code 102177}): Frenzy, Reflex; {@code [abo][REFLEX]}
     * cancel a frenzy card played on this vampire; {@code [abo]} before range on round 1: opposing
     * vampire cannot maneuver to close or press to continue this combat; {@code [ABO]} as above
     * with 1 optional maneuver this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder whistlingUpTheBeast(String id) {
        String oppLockId = id + ":opp_lock";
        BiPredicate<Game, View> req = allOf(
                CombatCardHelpers.isCombatRound(1),
                opposingIsVampire(),
                opposingCombatantCanBeAffectedByFrenzy());
        return CombatCardHelpers.combatCard(id, "Whistling Up the Beast", "abo", null, 0, true, true, false)
                .combatEffect(CombatEffectDefinition.builder(oppLockId)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverToCloseForbidden(true)
                        .pressToContinueForbidden(true))
                .gameAction(CombatCardHelpers.cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(CombatCardHelpers.discOption_Wave15(whistlingEffect(id + ":inf", id, oppLockId, false),
                        "abo", false, 0, req))
                .gameAction(CombatCardHelpers.discOption_Wave15(whistlingEffect(id + ":sup", id, oppLockId, true),
                        "abo", true, 0, req));
    }

    /**
     * Builds {@code Withering} ({@code 102188}): {@code [ani]} strike: 1R damage; {@code [thn]}
     * hand strike + attach to opposing minion after simultaneous strikes (-1 strength; burn during
     * controller's next discard phase); {@code [THN]} as {@code [thn]}, and attached minion cannot
     * play cards requiring Disciplines.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder withering(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Withering", "thn ani", null, 0, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -1, "Withering (-1 strength)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.fixedRangedStrike(id + ":ani", id, 1, DamageType.NORMAL, false))
                        .assignable(vampireWith("ani"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatShard6StubHelpers.witheringThnEffect(id + ":thn", id, false))
                        .assignable(vampireWith("thn"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatShard6StubHelpers.witheringThnEffect(id + ":THN", id, true))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_discard")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> src.attachedToId()
                                        .flatMap(hid -> LibraryCardSupport.findView(game, hid))
                                        .map(host -> Objects.equals(host.controllerId(), game.view().activePlayerId()))
                                        .orElse(false))
                                .ifPresent(src -> {
                                    src.set(Attributes.WITHERING_NO_DISCIPLINES, (String) null);
                                    src.set(Attributes.EFFECT_LEVEL, (String) null);
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                })));
    }

    /**
     * Builds {@code Zip Gun} ({@code 102208}): before range -> attach to this minion as permanent
     * gun equipment (forbids ammo cards; 1R damage, optional maneuver each combat, bearer takes 1
     * environmental damage once per combat when striking).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder zipGun(String id) {
        return CombatCardHelpers.combatCard(id, "Zip Gun", null, null, 0, false)
                .weapon(WeaponDefinition.builder(StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                                .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                .resolver((game, combat, striker, source, declared, opposing) ->
                                        CombatShard6StubHelpers.resolveZipGunStrike(combat, striker, source, opposing))
                                .build())
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .maneuverGrant(ManeuverGrant.builder("zip_gun_maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":equip")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid ->
                                        CombatCardHelpers.attachCombatCardToTarget_Wave23(game, eff, sid, card -> {
                                            card.set(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, true);
                                            card.set(Attributes.AMMO_FORBIDDEN, true);
                                        })))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), CombatShard6StubHelpers.notEquipmentOrWeaponForbidden()))
                        .usable(StandardGameActions.handProviderUsable()));
    }
}
