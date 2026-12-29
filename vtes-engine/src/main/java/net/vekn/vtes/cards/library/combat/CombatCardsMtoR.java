package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.arguments.OptionChoiceArgument;
import net.vekn.vtes.effects.combat.*;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.*;

import java.util.*;
import java.util.function.BiPredicate;

import static net.vekn.vtes.cards.CardRequirements.*;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Combat library card registrations (67 cards, alphabetical).
 */
public final class CombatCardsMtoR {

    private CombatCardsMtoR() {
    }

    /**
     * Registers part 1 of CombatCardsMtoR (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, machineBlitz("101137"));

        add(cards, magazine("101142"));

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
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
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
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, manstopperRounds("101160"));

        add(cards, CardBuilder.create("101175")
                .name("Martyr's Resilience")
                .type("Combat")
                .disciplines("aus for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .allowTorporNonCombatant()
                        .assignable(vampireWithAll("aus", "for"))
                        .usable(allOf(
                                CombatShard4StubHelpers.isReadyOrTorporUnlocked(),
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> LibraryCombatHelpers.hasPreventableCombatDamageForDisciplines(
                                        game, Set.of("aus", "for"))))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(CombatShard4StubHelpers.martyrsResilienceTargetArgument())
                        .evaluate((game, actionView) -> LibraryCombatHelpers.applyMartyrsResilience(
                                game, actionView, 0, Set.of("aus", "for"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .allowTorporNonCombatant()
                        .assignable(vampireWithAllSuperior("aus", "for"))
                        .usable(allOf(
                                CombatShard4StubHelpers.isReadyOrTorporUnlocked(),
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> LibraryCombatHelpers.hasPreventableCombatDamageForDisciplines(
                                        game, Set.of("aus", "for"))))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .description("Choose X blood to burn to prevent X+1 damage")
                                .min(actionView -> 0)
                                .max(actionView -> actionView.subject()
                                        .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .argument(CombatShard4StubHelpers.martyrsResilienceTargetArgument())
                        .evaluate((game, actionView) -> {
                            int burn = actionView.optionalInteger(Attributes.BLOOD_TO_BURN, 0);
                            if (burn > 0) {
                                actionView.subject().ifPresent(s -> StandardGameActions.payBlood(s, burn));
                            }
                            LibraryCombatHelpers.applyMartyrsResilience(
                                    game, actionView, burn, Set.of("aus", "for"));
                        })));

        add(cards, maskEmpathy("101178"));

        add(cards, masqueOfJudas("101181"));

        add(cards, mayaparisatya("101188"));

        add(cards, meiaLua("102385"));

        add(cards, meldWithTheLand("101196"));

        add(cards, mercurysArrow("101202"));

        add(cards, mercyForSeth("101203"));

        add(cards, mercyForTheWeak("101204"));

        add(cards, mightyGrapple("101209"));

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
                                                        .weaponEntityId(weaponView != null ? weaponView.id() : null)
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
                .notGun()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101235:equip")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101235:equip", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (source == null
                                                    || striker.booleanValue(
                                                    Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                                                    || combat.isEquipmentForbidden(striker.id())) {
                                                return;
                                            }
                                            source.optionalId(Attributes.SOURCE_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(card -> {
                                                        card.moveTo(Region.IN_PLAY);
                                                        card.set(Attributes.MOLOTOV_EQUIPPED_ROUND, combat.round());
                                                        card.set(Attributes.MOLOTOV_IS_EQUIPMENT, true);
                                                        striker.attachView(card);
                                                        striker.reconcile();
                                                        card.optionalId(Attributes.OWNER)
                                                                .map(game.view()::player)
                                                                .ifPresent(PlayerView::reconcile);
                                                    });
                                        })
                                        .build()))
                        .assignable(isMinion())
                        .usable((game, subject) -> subject != null
                                && !subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                                && game.view().currentCombat()
                                .map(c -> !c.isEquipmentForbidden(subject.id()))
                                .orElse(false))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, morbidity("102332"));

        add(cards, morpheanBlow("101244"));

        add(cards, movementOfTheMind("101246"));

        add(cards, mummify("101251"));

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
                        .usable(allOf(canPayBlood(3), inCombatRound(1), notPlayedCombatCardInCombat("101262")))
                        .usable(StandardGameActions.handProviderUsable()))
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
                                        .fixedDamage(2)
                                        .damageType(DamageType.AGGRAVATED)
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
                                    boolean isMythicStrike = "101262:strike".equals(candidate.strikeDefinitionId())
                                            || "101262_2".equals(candidate.strikeDefinitionId())
                                            || effect.id().equals(candidate.sourceCardId());
                                    if (Optional.of(striker.id()).equals(effect.subjectId())
                                            && isMythicStrike
                                            && combat.hasRoundUsedAction("101262:strike:" + striker.id())) {
                                        return Optional.of("Mythic Form aggravated strike already used this round");
                                    }
                                    return Optional.empty();
                                }))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(allOf(canPayBlood(3), inCombatRound(1), notPlayedCombatCardInCombat("101262")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, necrosis("101268"));

        add(cards, neebi("101269"));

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
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canGainLimitedAdditionalStrike())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101292")
                .name("No Trace")
                .type("Combat")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101292:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101292:inf", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWith("obf"))
                        .usable(allOf(canPayBlood(1), atCombatRange(CombatRange.LONG)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101292:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101292:sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, nosferatuPutrescence("101302"));

        add(cards, theOath("101307"));

        add(cards, octopod("101314"));

        add(cards, olidLoa("101319"));

        add(cards, openGrate("101323"));

        add(cards, orgyOfBlood("101330"));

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
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101334:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101334:sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                UUID oppId = combat.opposingMinionId(striker.id());
                                                if (oppId != null) {
                                                    CombatShard4StubHelpers.appendCsvToken(
                                                            combat, Attributes.OUBLIETTE_PENDING_TARGETS,
                                                            oppId.toString());
                                                }
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, outsideTheHourglass("101338"));

        add(cards, CardBuilder.create("101342")
                .name("Pack Alpha")
                .type("Combat")
                .disciplines("ani")
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(vampireWith("ani"))
                        .usable((game, subject) -> isReady().test(game, subject)
                                && LibraryCombatHelpers.notPlayedPackAlphaThisRound(game, subject)
                                && !subject.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                                && !LibraryCombatHelpers.eligiblePackAlphaHandRetainers(game, subject).isEmpty())
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an animal retainer from your hand to employ")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> LibraryCombatHelpers.eligiblePackAlphaHandRetainers(av.game(), s))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, actionView) -> LibraryCombatHelpers.resolvePackAlphaInferior(game, actionView)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND))
                        .assignable(vampireWithSuperior("ani"))
                        .usable((game, subject) -> isReady().test(game, subject)
                                && LibraryCombatHelpers.notPlayedPackAlphaThisRound(game, subject)
                                && notHasAttachedCard("101342").test(game, subject)
                                && !LibraryCombatHelpers.attachedAnimalRetainers(subject).isEmpty())
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose an animal retainer employed by this vampire to burn")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(LibraryCombatHelpers::attachedAnimalRetainers)
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, actionView) -> LibraryCombatHelpers.resolvePackAlphaSuperior(game, actionView))));

        add(cards, CardBuilder.create("102279")
                .name("Pass Through Shadow")
                .type("Combat")
                .disciplines("obl")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102279:sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWith("obl"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102279:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102279:sce_sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (source != null) {
                                                source.set(Attributes.STRIKE_RESOLVED, true);
                                            }
                                        })
                                        .build())
                                .onCombatEnd((game, combat, effect) -> {
                                    if (!effect.optionalBoolean(Attributes.STRIKE_RESOLVED, false)) {
                                        return;
                                    }
                                    if (game.view().optionalId(Attributes.QUEUED_COMBAT_ACTING).isPresent()
                                            || game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).isPresent()) {
                                        return;
                                    }
                                    effect.subject()
                                            .filter(View::isInPlay)
                                            .ifPresent(subject -> effect.sourceCardId()
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .ifPresent(card -> {
                                                        card.moveTo(Region.IN_PLAY);
                                                        card.set(Attributes.CONTROLLER, subject.controllerId());
                                                        subject.attachView(card);
                                                        card.syncProvidedGameActions();
                                                        subject.reconcile();
                                                        card.optionalId(Attributes.CONTROLLER)
                                                                .map(pid -> game.view().player(pid))
                                                                .ifPresent(PlayerView::reconcile);
                                                        game.reconcile();
                                                    }));
                                }))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102279:burn_stealth")
                        .name("Pass Through Shadow: Burn for +1 Stealth")
                        .inPlayProvidedAbility()
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Pass Through Shadow")
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth()))
                        .usable((game, provider, subject) -> provider != null && subject != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.attachedToId().map(subject.id()::equals).orElse(false))));

        add(cards, personalScourge("101395"));
    }

    /**
     * Registers part 2 of CombatCardsMtoR (32 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, pounce("101426"));

        add(cards, preternaturalEvasion("101482"));

        add(cards, primalInstincts("101485"));

        add(cards, projectile("101493"));

        add(cards, CardBuilder.create("101507")
                .name("Psyche!")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) ->
                                        StandardGameActions.queueNextCombatFromEndOfCombat(game, combat)))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(StandardGameActions::canQueueCombatAtEndOfCombat)
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, psychicAssault("101508"));

        add(cards, CardBuilder.create("101515")
                .name("Pulled Fangs")
                .type("Combat")
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CANNOT_HUNT;
                    }

                    @Override
                    public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                        return current.alter("true", "Pulled Fangs");
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create("101515:mandatory_torpor")
                        .name("Pulled Fangs: Go to Torpor Instead of Mandatory Hunt")
                        .use()
                        .inPlayProvidedAbility()
                        .mandatory((game, s) -> s != null && s.optionalInteger(Attributes.BLOOD, 0) <= 0)
                        .assignable(isVampire())
                        .usable(allOf(
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isReadyAndUnlocked(),
                                not(hasActiveAction())))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && subject.optionalInteger(Attributes.BLOOD, 0) <= 0)
                        .evaluate((game, av) -> av.subject().ifPresent(v -> game.queue().push(
                                Events.changeMinionRegion(v.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT)))))
                .providedGameAction(GameActionDefinitionBuilder.create("101515:burn")
                        .name("Burn Pulled Fangs")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder("101515:burn")
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(CombatShard4StubHelpers::resolvePulledFangsBurnAction)
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isReadyAndUnlocked(),
                                not(hasActiveAction())))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.attachedToId().filter(game::hasView).isPresent()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach(CombatShard4StubHelpers::attachPulledFangs))
                        .assignable(isMinion())
                        .usable(CombatShard4StubHelpers::canPlayPulledFangs)
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101523")
                .name("Pursuit")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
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
                        .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canGainLimitedAdditionalStrike())
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101524")
                .name("Pushing the Limit")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.handOrMeleeWeaponBonusStrike("101524:inf", 2))
                        .argument(LibraryCombatHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.handOrMeleeWeaponBonusStrike("101524:sup", 3))
                        .argument(LibraryCombatHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, putrefaction("101525"));

        add(cards, quickExit("101528"));

        add(cards, quickJab("101529"));

        add(cards, quickMeld("101530"));

        add(cards, CardBuilder.create("101532")
                .name("Quickness")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    StandardGameActions.recordQuicknessUsedThisRound(combat, subject);
                                    combat.addLimitedAdditionalStrike(subject.id());
                                })))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(
                                canGainLimitedAdditionalStrike(),
                                notPlayedCombatCardInRound("101532"),
                                (g, s) -> !StandardGameActions.isQuicknessUsedThisRound(g, s)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(1)
                                .limitedAdditionalStrike(false)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    StandardGameActions.recordQuicknessUsedThisRound(combat, subject);
                                    combat.addAdditionalStrikes(subject.id(), 1);
                                })))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(
                                canGainAdditionalStrike(),
                                notPlayedCombatCardInRound("101532"),
                                (g, s) -> !StandardGameActions.isQuicknessUsedThisRound(g, s)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102336")
                .name("Rage of Apedemak")
                .type("Combat")
                .path("Caine")
                .disciplines("ani pot")
                .frenzy()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.rageOfApedemakEffect(1))
                        .assignable(allOf(vampireWith("pot"), hasPath("Caine")))
                        .usable(allOf(notPlayedCombatCardInCombat("102336"), notFrenzyBlockedInCombat()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.rageOfApedemakEffect(2))
                        .assignable(allOf(vampireWithSuperior("pot"), hasPath("Caine")))
                        .usable(allOf(notPlayedCombatCardInCombat("102336"), notFrenzyBlockedInCombat()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create("102336:ani")
                        .combat(LibraryCombatHelpers.rageOfApedemakEffect(1))
                        .assignable(allOf(vampireWith("ani"), hasPath("Caine")))
                        .usable(allOf(notPlayedCombatCardInCombat("102336"), notFrenzyBlockedInCombat()))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create("102336:ANI")
                        .combat(LibraryCombatHelpers.rageOfApedemakEffect(2))
                        .assignable(allOf(vampireWithSuperior("ani"), hasPath("Caine")))
                        .usable(allOf(notPlayedCombatCardInCombat("102336"), notFrenzyBlockedInCombat()))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, rakingTalons("101538"));

        add(cards, rapidThought("101544"));

        add(cards, CardBuilder.create("101558")
                .name("Read Intentions")
                .type("Combat")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101558:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("aus"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.dodgeStrikeEffect("101558:sup"))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, realityMirror("101561"));

        add(cards, reformBody("101581"));

        add(cards, CardBuilder.create("101588")
                .name("Rego Motum")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .initialUses(1)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(2)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(
                                canPayBlood(1),
                                hasOpposingMinionDamage(),
                                notPlayedCombatCardInRound("101588")))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .initialUses(1)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(4)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(
                                canPayBlood(1),
                                hasOpposingMinionDamage(),
                                notPlayedCombatCardInRound("101588")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, relentlessPursuit("101594"));

        add(cards, CardBuilder.create("101595")
                .name("Relentless Reaper")
                .type("Combat")
                .disciplines("thn for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .initialUses(1)
                                .preventionSpec(DamagePreventionSpec.builder("prevent").amount(1).build()))
                        .assignable(vampireWith("for"))
                        .usable(hasPendingFortitudePreventableDamage())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("thn"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) -> {
                                    effectView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                    combat.startNewRoundFromEndOfCombat();
                                }))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(
                                CombatShard4StubHelpers.hasRawBlood(1),
                                StandardGameActions::canStartNewRoundAtEndOfCombat))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, resilience("101608"));

        add(cards, revelationOfWrath("101626"));

        add(cards, righteousAura("101635"));

        add(cards, rigorMortis("101636"));

        add(cards, riposte("101637"));

        add(cards, rockheart("101646"));

        add(cards, roll("101648"));

        add(cards, CardBuilder.create("101649")
                .name("Rolling with the Punches")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .initialUses(1)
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
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, effect) -> effect.subject()
                                        .ifPresent(s -> StandardGameActions.payBlood(s, 1)))
                                .preventionSpec(DamagePreventionSpec.builder("prevent_all")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .duration(CombatEffectDuration.ROUND)
                                        .usage(CombatGrantUsage.UNLIMITED)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                CombatShard4StubHelpers.hasRawBlood(1),
                                (g, s) -> CombatShard4StubHelpers.hasPreventableStrikeDamageForDiscipline(
                                        g, s, "for")))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("102215")
                .name("Roundhouse")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102215:inf", 2, DamageType.NORMAL, false, false, false)))
                        .assignable(vampireWith("pot"))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102215:sup", 3, DamageType.NORMAL, false, false, false)))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable())));
    }

    private static int allyRecruitCost(View ally) {
        return ally.optionalCard()
                .map(c -> Math.max(0, CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                        + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)))
                .orElse(0);
    }

    private static int countAyeOn(View subject) {
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && "100120".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    /**
     * Builds {@code Machine Blitz} ({@code 101137}): choose a weapon on the opposing minion;
     * {@code [tha]} Strike: ranged X damage (weapon's strike damage snapshotted at announcement);
     * {@code [THA]} X+1R damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder machineBlitz(String id) {
        BiPredicate<Game, View> oppHasWeapon = (g, s) ->
                !LibraryCombatHelpers.opposingCombatantWeapons(g, s).isEmpty();
        return CombatCardHelpers.combatCard(id, "Machine Blitz", "tha", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(machineBlitzEffect(id + ":tha", 0))
                        .argument(LibraryCombatHelpers.opposingWeaponArgument())
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), oppHasWeapon))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(machineBlitzEffect(id + ":THA", 1))
                        .argument(LibraryCombatHelpers.opposingWeaponArgument())
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), oppHasWeapon))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition machineBlitzEffect(String defId, int bonus) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .onAttach(CombatShard4StubHelpers::attachMachineBlitz)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) ->
                                CombatShard4StubHelpers.resolveMachineBlitzStrike(
                                        game, combat, striker, source, opposing, bonus))
                        .build())
                .build();
    }

    /**
     * Builds {@code Magazine} ({@code 101142}): before range -> attach to a gun on this minion
     * and store an ammo card from hand under it; when using that gun, play the stored ammo card's
     * effect as if from hand (burn stored ammo if Magazine or gun leaves play).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder magazine(String id) {
        BiPredicate<Game, View> hasGun = (g, s) -> !CombatShard4StubHelpers.gunsOn(s).isEmpty();
        return CombatCardHelpers.combatCard(id, "Magazine", null, null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":attach")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .build())
                        .argument(CombatShard4StubHelpers.subjectGunArgument())
                        .argument(CombatShard4StubHelpers.optionalHandAmmoArgument())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasGun))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate(CombatShard4StubHelpers::evaluateAttachMagazine))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":store_ammo")
                        .name("Magazine: Store Ammo Card from Hand")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":store_ammo")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> {
                                    View subject = eff.subject().orElse(null);
                                    View mag = eff.sourceCardId().filter(game::hasView).map(game::getView).orElse(null);
                                    View ammo = eff.optionalId(Attributes.TARGET_CARD)
                                            .filter(game::hasView).map(game::getView).orElse(null);
                                    if (subject != null && mag != null && ammo != null) {
                                        CombatShard4StubHelpers.storeAmmoOnMagazine(
                                                game, mag, ammo, game.view().player(subject.controllerId()));
                                    }
                                })
                                .build())
                        .argument(CombatShard4StubHelpers.requiredHandAmmoArgument())
                        .assignable(isMinion())
                        .usable(CombatShard4StubHelpers::canStoreAmmoOnMagazine))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":use_ammo")
                        .name("Magazine: Use Stored Ammo Card")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":use_ammo")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.RESOLVE_STRIKES)
                                .onAttach(CombatShard4StubHelpers::resolveUseMagazineAmmo)
                                .build())
                        .assignable(isMinion())
                        .usable(CombatShard4StubHelpers::canUseMagazineAmmo))
                .trigger(TriggerDefinitionBuilder.create(id + ":leave_play")
                        .name("Magazine: Burn Stored Ammo on Leave Play")
                        .onCardLeavePlay()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .ifPresent(mag -> CombatShard4StubHelpers.handleMagazineLeavePlay(
                                        game, mag, context.subjectId()))));
    }

    /**
     * Builds {@code Manstopper Rounds} ({@code 101160}): Ammo; before resolution of a gun's
     * strike ({@link CombatStep#RESOLVE_STRIKES}); this gun inflicts +1 damage each strike for
     * the remainder of combat (max 1 ammo per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder manstopperRounds(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Manstopper Rounds", null, null, 0, false, false, false)
                .ammo()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.RESOLVE_STRIKES)
                                .onAttach(CombatShard4StubHelpers::attachManstopperRounds)
                                .onDamageQueued((game, combat, eff) ->
                                        CombatShard4StubHelpers.applyManstopperRoundsOnDamageQueued(combat, eff))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), CombatShard4StubHelpers::hasUnusedAmmoGunForManstopper))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Mask Empathy} ({@code 101178}): {@code [pre]} Strike: ranged, burn a retainer
     * employed by opposing minion; {@code [PRE]} before range: burn 1 blood to burn a retainer
     * employed by opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder maskEmpathy(String id) {
        BiPredicate<Game, View> oppHasRetainer = (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> !CombatCardHelpers.retainersOf(opp).isEmpty())
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "Mask Empathy", "pre", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":inf_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                UUID chosen = source != null
                                                        ? source.optionalId(Attributes.TARGET_CARD).orElse(null)
                                                        : null;
                                                CombatShard4StubHelpers.burnChosenOrFirstOpposingRetainer(
                                                        game, combat, striker.id(), chosen);
                                            }
                                        })
                                        .build()))
                        .argument(CombatShard4StubHelpers.opposingRetainerArgument())
                        .assignable(vampireWith("pre"))
                        .usable(oppHasRetainer)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                                    StandardGameActions.payBlood(s, 1);
                                    UUID chosen = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
                                    CombatShard4StubHelpers.burnChosenOrFirstOpposingRetainer(
                                            game, combat, s.id(), chosen);
                                })))
                        .argument(CombatShard4StubHelpers.opposingRetainerArgument())
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(CombatShard4StubHelpers.hasRawBlood(1), oppHasRetainer))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Masque of Judas} ({@code 101181}): 1 blood, once per combat, vs ally or
     * younger vampire; {@code [aus][obf]} maneuver + optional press; {@code [AUS][OBF]} before
     * range: opposing controller discards 2 cards at random (not replaced until after combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder masqueOfJudas(String id) {
        BiPredicate<Game, View> vsAllyOrYounger = (g, s) -> CombatCardHelpers.opposingCombatant_Wave23(g, s)
                .map(o -> isAlly().test(g, o)
                        || (isVampire().test(g, o)
                        && CombatCardHelpers.capacityOf_Wave23(o) < CombatCardHelpers.capacityOf_Wave23(s)))
                .orElse(false);
        return CombatCardHelpers.combatCard(id, "Masque of Judas", "aus obf", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aus_obf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWithAll("aus", "obf"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInCombat(id), vsAllyOrYounger))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":AUS_OBF")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid ->
                                        CombatShard4StubHelpers.resolveMasqueOfJudasRandomDiscard(game, combat, sid)))
                                .build())
                        .assignable(vampireWithAllSuperior("aus", "obf"))
                        .usable(allOf(isReady(), canPayBlood(1), notPlayedCombatCardInCombat(id), vsAllyOrYounger))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Mayaparisatya} ({@code 101188}): 2 blood; {@code [chi]} opposing minion's
     * weapons inflict no damage on this vampire this combat; {@code [CHI]} long range only:
     * Strike: 1R unpreventable aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mayaparisatya(String id) {
        return CombatCardHelpers.combatCard(id, "Mayaparisatya", "chi", null, 2, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.PRESS)
                                .opposingWeaponsNoDamage(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> combat.suppressWeaponDamageThisRound(combat.opposingMinionId(s)))),
                        "chi", false, 2, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatCardHelpers.fixedStrike(id + ":sup", 1, DamageType.AGGRAVATED, CombatCardHelpers.LONG_ONLY, true),
                        "chi", true, 2, CombatCardHelpers.atRange_Wave15(CombatRange.LONG)));
    }

    /**
     * Builds {@code Meia Lua} ({@code 102385}): {@code [cel][pot]} Strike: dodge OR Strike: hand
     * strike at +1 damage; {@code [CEL][POT]} Strike: dodge with 1 limited additional strike
     * (hand strike at +2 damage).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder meiaLua(String id) {
        return CombatCardHelpers.combatCard(id, "Meia Lua", "cel pot", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .description("Strike: dodge.")
                        .combat(CombatCardHelpers.dodgeEffect(id + ":inf_dodge", CombatCardHelpers.BOTH_RANGES))
                        .assignable(vampireWithAll("cel", "pot"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .description("Strike: hand strike at +1 damage.")
                        .combat(CombatEffectDefinition.builder(id + ":inf_hand")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        id + ":inf_hand_s", 1, DamageType.NORMAL, false, false, false)))
                        .assignable(vampireWithAll("cel", "pot"))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .description("Strike: dodge, with 1 additional strike: hand strike at +2 damage (limited).")
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .forbidsStrike((game, combat, eff, striker, candidate) ->
                                        CombatShard4StubHelpers.forbidMeiaLuaNonHandAdditionalStrike(
                                                combat, eff, striker, candidate))
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .filter(combat::canGainLimitedAdditionalStrike)
                                        .ifPresent(combat::addLimitedAdditionalStrike))
                                .onDamageQueued((game, combat, eff) ->
                                        CombatShard4StubHelpers.applyMeiaLuaAdditionalStrikeBonus(combat, eff)))
                        .assignable(vampireWithAllSuperior("cel", "pot"))
                        .usable((game, subject) -> game.view().currentCombat()
                                .map(c -> !c.isAdditionalStrikesForbidden(subject.id()))
                                .orElse(false))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Meld with the Land} ({@code 101196}): {@code [vic]} S:CE and unlock opponent; {@code [VIC]} S:CE.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder meldWithTheLand(String id) {
        return CombatCardHelpers.combatCard(id, "Meld with the Land", "vic", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":inf", false, false, true), "vic", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.sceEffect(id + ":sup", false, false, false), "vic", true, 0, null));
    }

    /**
     * Builds {@code Mercury's Arrow} ({@code 101202}): cost 1; {@code [cel]} 1R + maneuver; {@code [CEL]} 3R.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mercurysArrow(String id) {
        return CombatCardHelpers.combatCard(id, "Mercury's Arrow", "cel", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 1, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, true, null, false), "cel", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "cel", true, 1, null));
    }

    /**
     * Builds {@code Mercy for Seth} ({@code 101203}): 1 blood; {@code [nec]} Strike: attach to
     * opposing minion (burn if mortal; during attached minion's unlock phase, 1 unpreventable
     * environmental damage; can burn as +1 stealth action); {@code [NEC]} also inflicts 1 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mercyForSeth(String id) {
        return CombatCardHelpers.combatCard(id, "Mercy for Seth", "nec", null, 1, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.attachOnStrikeEffect(id + ":inf", 0, Attributes.EFFECT_LEVEL_INFERIOR, true),
                        "nec", false, 1, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.attachOnStrikeEffect(id + ":sup", 1, Attributes.EFFECT_LEVEL_SUPERIOR, true),
                        "nec", true, 1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_dmg")
                        .name("Mercy for Seth: Attached Minion Takes 1 Unpreventable Damage")
                        .use()
                        .inPlayProvidedAbility()
                        .mandatory()
                        .assignable(net.vekn.vtes.cards.CardRequirements.isPlayer())
                        .usable(allOf(
                                net.vekn.vtes.cards.CardRequirements.isPlayer(),
                                net.vekn.vtes.cards.CardRequirements.inPhase(Phase.UNLOCK),
                                net.vekn.vtes.cards.CardRequirements.inWindow(net.vekn.vtes.enums.GameWindow.UNLOCK_PHASE),
                                net.vekn.vtes.cards.CardRequirements.isActivePlayer(),
                                (game, subject) -> game != null && game.view().currentGameAction().isEmpty()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn(id + ":unlock_dmg")
                                && subject != null
                                && provider.attachedToId()
                                .flatMap(hid -> CombatCardHelpers.findView(game, hid))
                                .filter(host -> Objects.equals(subject.id(), host.controllerId()))
                                .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_dmg");
                            src.attachedToId()
                                    .flatMap(hid -> CombatCardHelpers.findView(game, hid))
                                    .ifPresent(host -> CombatShard4StubHelpers.inflictMercyForSethUnlockDamage(
                                            game, host, 1));
                            game.reconcile();
                        })))
                .providedGameAction(CombatCardHelpers.burnAttachedSelfAction(id, "Mercy for Seth", 1));
    }

    /**
     * Builds {@code Mercy for the Weak} ({@code 101204}): cost 2; S:CE only if striker has more
     * blood than opposing vampire; opposing vampire gains 1 blood after combat ends (capped).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mercyForTheWeak(String id) {
        BiPredicate<Game, View> moreBloodThanOppVamp = (game, subject) -> {
            if (game == null || subject == null || !isVampire().test(game, subject)) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(subject.id())) {
                return false;
            }
            View opp = game.getView(combat.opposingMinionId(subject.id()));
            return opp != null
                    && isVampire().test(game, opp)
                    && subject.optionalInteger(Attributes.BLOOD, 0) > opp.optionalInteger(Attributes.BLOOD, 0);
        };
        CombatEffectDefinition.Builder eff = CombatEffectDefinition.builder(id + ":sce")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            if (opp != null && isVampire().test(game, opp)) {
                                CombatShard4StubHelpers.appendCsvToken(
                                        combat, Attributes.MERCY_FOR_THE_WEAK_PENDING_TARGET, opp.id() + ":1");
                            }
                        })
                        .build());
        return CombatCardHelpers.combatCard(id, "Mercy for the Weak", null, 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eff)
                        .assignable(isVampire())
                        .usable(allOf(canPayBlood(2), moreBloodThanOppVamp))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Mighty Grapple} ({@code 101209}): Grapple; {@code [pot]} press to continue;
     * {@code [POT]} hand or melee weapon strike +1 with 1 optional press to continue.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mightyGrapple(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Mighty Grapple", "pot", 0)
                .grapple()
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.pressEffect(id + ":inf", PressDirection.CONTINUE), "pot", false, 0, null))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":sup", 1, 1, false, PressDirection.CONTINUE))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(CombatCardHelpers.atRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Morbidity} ({@code 102332}): Path of Death and the Soul, before range in combat
     * with a vampire, once per round; {@code [obl]}/{@code [tha]} move up to 2 blood onto this card
     * until after combat; {@code [OBL]}/{@code [THA]} also makes opposing combat cards cost +1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder morbidity(String id) {
        NumberRangeArgument bloodMoveArg = NumberRangeArgument.builder(Attributes.AMOUNT)
                .description("Choose how much blood (0 to 2) to move from the opposing vampire")
                .min(0)
                .max(av -> av.subject()
                        .flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> Math.min(2, opp.optionalInteger(Attributes.BLOOD, 0)))
                        .orElse(0))
                .unit("blood")
                .build();
        net.vekn.vtes.effects.CostModifier supCostMod = ctx -> {
            if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                return CostDelta.ZERO;
            }
            String type = ctx.card().get(Card.TYPE);
            if (type == null || !type.contains("Combat")) {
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
        };
        BiPredicate<Game, View> usable = allOf(
                opposingCombatantIsVampire(),
                LibraryCombatHelpers.notPlayedMorbidityThisRound());
        return CardBuilder.create(id)
                .name("Morbidity")
                .type("Combat")
                .path("Death and the Soul")
                .disciplines("obl tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.morbidityEffect(false))
                        .argument(bloodMoveArg)
                        .assignable(allOf(vampireWith("tha"), hasPath("Death and the Soul")))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(LibraryCombatHelpers.morbidityEffect(true).costModifier(supCostMod))
                        .argument(bloodMoveArg)
                        .assignable(allOf(vampireWithSuperior("tha"), hasPath("Death and the Soul")))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":obl")
                        .combat(LibraryCombatHelpers.morbidityEffect(false))
                        .argument(bloodMoveArg)
                        .assignable(allOf(vampireWith("obl"), hasPath("Death and the Soul")))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":OBL")
                        .combat(LibraryCombatHelpers.morbidityEffect(true).costModifier(supCostMod))
                        .argument(bloodMoveArg)
                        .assignable(allOf(vampireWithSuperior("obl"), hasPath("Death and the Soul")))
                        .usable(usable)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Morphean Blow} ({@code 101244}): 1 blood, close range; {@code [cel]} strike:
     * combat ends; {@code [val]} strike: combat ends + attach after combat so minion cannot act or
     * block until end of turn; {@code [VAL]} as {@code [val]}, and continue blocked non-bleed
     * action as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder morpheanBlow(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Morphean Blow", "val cel", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":cel_sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                                        .build())
                                .build())
                        .assignable(vampireWith("cel"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(morpheanBlowValEffect(id + ":val", false))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(morpheanBlowValEffect(id + ":VAL", true))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> CombatShard4StubHelpers.burnMorpheanBlowEndOfTurn(game, src))));
    }

    private static CombatEffectDefinition morpheanBlowValEffect(String defId, boolean continueAction) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) ->
                                CombatShard4StubHelpers.resolveMorpheanBlowVal(
                                        game, combat, striker, source, opposing, continueAction))
                        .build())
                .build();
    }

    /**
     * Builds {@code Movement of the Mind} ({@code 101246}): {@code [tha]} press to end; {@code [THA]} maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder movementOfTheMind(String id) {
        return CombatCardHelpers.combatCard(id, "Movement of the Mind", "tha", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":inf", PressDirection.END), "tha", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.maneuverEffect(id + ":sup", CombatRangeDirection.EITHER), "tha", true, 0, null));
    }

    /**
     * Builds {@code Mummify} ({@code 101251}): {@code [ser]} Strike: combat ends; vampire unlocks
     * immediately, and after combat ends goes to torpor with card attached (cannot leave torpor,
     * burns if vampire leaves torpor); {@code [SER]} same, may attempt leave torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder mummify(String id) {
        return CombatCardHelpers.combatCard(id, "Mummify", "ser", null, 0, false, false, false)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.CANNOT_RESCUE_SELF;
                    }

                    @Override
                    public String effectLevel() {
                        return Attributes.EFFECT_LEVEL_INFERIOR;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current.alter("true", "Mummify [ser]: cannot rescue self from torpor");
                    }
                })
                .gameAction(CombatCardHelpers.discOption_Wave15(mummifyEffect(id + ":inf", Attributes.EFFECT_LEVEL_INFERIOR), "ser", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(mummifyEffect(id + ":sup", Attributes.EFFECT_LEVEL_SUPERIOR), "ser", true, 0, null));
    }

    private static CombatEffectDefinition.Builder mummifyEffect(String defId, String effectLevel) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) ->
                                CombatShard4StubHelpers.resolveMummifyStrike(
                                        game, combat, striker, source, effectLevel))
                        .build());
    }

    /**
     * Builds {@code Necrosis} ({@code 101268}): {@code [pot]} hand strike +1; {@code [thn]} hand
     * strike +2; {@code [THN]} hand strike +2 and opposing vampire takes 1 unpreventable
     * environmental damage during press step this round (if made at close range and not dodged).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder necrosis(String id) {
        String envId = id + ":press_env";
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.HAND_STRIKE)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .bonusDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            if (combat.range() == CombatRange.CLOSE) {
                                View opp = game.getView(combat.opposingMinionId(striker.id()));
                                if (opp != null && isVampire().test(game, opp)) {
                                    CombatCardHelpers.attachCombatSubEffect_Wave9(
                                            game, combat, envId, CombatEffectDuration.ROUND, striker.id(), -1);
                                }
                            }
                            int total = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()) + 2);
                            if (total > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(id)
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(total)
                                        .fromHandStrike(true)
                                        .build());
                            }
                        })
                        .build());
        return CombatCardHelpers.combatCard_Wave9(id, "Necrosis", "thn pot", 0)
                .combatEffect(CombatEffectDefinition.builder(envId)
                        .duration(CombatEffectDuration.ROUND)
                        .onPressStep((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                            UUID oppId = combat.opposingMinionId(subId);
                            View opp = game.getView(oppId);
                            if (opp != null && isVampire().test(game, opp)) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.CARD)
                                        .sourceEntityId(eff.id())
                                        .sourceCardId(id)
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .unpreventable(true)
                                        .build());
                            }
                        })))
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.handBonusStrikeEffect(id + ":pot", 1), "pot", false, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.handBonusStrikeEffect(id + ":thn", 2), "thn", false, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(LibraryCardSupport.discOption(sup, "thn", true, 0, CombatCardHelpers.atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Neebi} ({@code 101269}): Laibon with 3+ Aye, Burn Option; before range is
     * determined: set range (close or long) for this round and skip determine range step.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder neebi(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Neebi", null, null, 0, false, false, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":range")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    String opt = eff.optionalString(Attributes.OPTION).orElse("LONG");
                                    CombatRange target = "CLOSE".equalsIgnoreCase(opt)
                                            ? CombatRange.CLOSE : CombatRange.LONG;
                                    combat.setRangeBeforeDetermine(sid, target, null);
                                }))
                                .build())
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> countAyeOn(subject) >= 3
                                        && game.view().currentCombat()
                                        .map(c -> !c.isRangeSetThisRound())
                                        .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .description("Choose the range to set for this round")
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("CLOSE", "Close Range"),
                                        new ArgumentPromptSpec.OptionItem("LONG", "Long Range")))
                                .build()));
    }

    /**
     * Builds {@code Nosferatu Putrescence} ({@code 101302}): attach to a Nosferatu in combat
     * (usable even if not involved in combat or in torpor); attached Nosferatu gets {@code -1}
     * strength each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder nosferatuPutrescence(String id) {
        CombatStep[] allSteps = {
                CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.BEFORE_STRIKES,
                CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                CombatStep.GAIN_ADDITIONAL_STRIKE, CombatStep.PRESS, CombatStep.END_OF_ROUND,
                CombatStep.END_OF_COMBAT
        };
        CombatEffectDefinition.Builder attachEff = CombatEffectDefinition.builder(id + ":attach")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(allSteps)
                .onAttach((game, combat, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(t -> t.isInPlay() && !t.isContested() && hasClan(Clan.NOSFERATU).test(game, t))
                        .ifPresent(target -> eff.sourceCardId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(card -> {
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    target.reconcile();
                                    eff.subject().ifPresent(s -> game.view().player(s.controllerId()).reconcile());
                                    game.reconcile();
                                })));
        return CombatCardHelpers.combatCard(id, "Nosferatu Putrescence", null, null, 0, false, false, false)
                .attributeEffect(CombatShard4StubHelpers.nosferatuInCombatStrengthEffect())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(attachEff)
                        .argument(CombatShard4StubHelpers.nosferatuInCombatArgument())
                        .assignable(isMinion())
                        .usable((game, subject) -> CombatShard4StubHelpers.hasNosferatuInCombat(game))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":non_combatant")
                        .combat(attachEff)
                        .allowTorporNonCombatant()
                        .argument(CombatShard4StubHelpers.nosferatuInCombatArgument())
                        .assignable(isMinion())
                        .usable((game, subject) -> CombatShard4StubHelpers.hasNosferatuInCombat(game))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Octopod} ({@code 101314}): 1 blood; ready Blood Brother not in combat (same
     * circle as Blood Brother in combat); before range: other Blood Brother gets 1 ({@code [san]})
     * or 2 ({@code [SAN]}) limited additional strikes each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder octopod(String id) {
        BiPredicate<Game, View> sameCircleInCombat = (game, subject) ->
                CombatShard4StubHelpers.findAnySameCircleCombatant(game, subject).isPresent();
        return CombatCardHelpers.combatCard_Wave19(id, "Octopod", "san", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(octopodEffect(id + ":san", 1))
                        .assignable(allOf(vampireWith("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReady(), canPayBlood(1), sameCircleInCombat))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(octopodEffect(id + ":SAN", 2))
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(Clan.BLOOD_BROTHER)))
                        .usable(allOf(isReady(), canPayBlood(1), sameCircleInCombat))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition octopodEffect(String defId, int count) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .flatMap(sid -> CombatShard4StubHelpers.findAnySameCircleCombatant(game, game.getView(sid)))
                        .ifPresent(bb -> {
                            eff.set(Attributes.TARGET_MINION, bb.id());
                            CombatShard4StubHelpers.grantOctopodAdditionalStrikes(combat, bb.id(), count);
                        }))
                .onNewRoundStart((game, combat, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                        .ifPresent(bbId -> CombatShard4StubHelpers.grantOctopodAdditionalStrikes(combat, bbId, count)))
                .build();
    }

    /**
     * Builds {@code Olid Loa} ({@code 101319}): Samedi, before range; opposing minion's retainers
     * lose their abilities this combat, and opposing minion cannot maneuver to close or press to
     * continue this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder olidLoa(String id) {
        String oppIdDef = id + ":opp";
        return CombatCardHelpers.combatCard(id, "Olid Loa", null, Clan.SAMEDI, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppIdDef)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverToCloseForbidden(true)
                        .pressToContinueForbidden(true))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":play")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .opposingRetainersSuppressed(true)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        CombatCardHelpers.attachCombatSubEffect(
                                                game, combat, oppIdDef, CombatEffectDuration.COMBAT,
                                                combat.opposingMinionId(s), -1))))
                        .assignable(vampireOfClan(Clan.SAMEDI))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Open Grate} ({@code 101323}): press, only usable to end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder openGrate(String id) {
        return CombatCardHelpers.combatCard(id, "Open Grate", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.pressEffect(id + ":press", PressDirection.END))
                        .assignable(isMinion())
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Orgy of Blood} ({@code 101330}): usable when opposing ally is being burned;
     * each vampire you control gains X blood (capped), where X is the cost to recruit the ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder orgyOfBlood(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Orgy of Blood", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":gain")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND,
                                        CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    View opp = game.getView(combat.opposingMinionId(sid));
                                    int cost = allyRecruitCost(opp);
                                    if (cost <= 0) {
                                        return;
                                    }
                                    UUID ctrlId = combat.controllerOf(sid);
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && ctrlId.equals(v.controllerId())
                                                    && isVampire().test(game, v))
                                            .forEach(v -> StandardGameActions.gainBloodCapped(v, cost));
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), (game, subject) -> game.view().currentCombat()
                                .map(c -> {
                                    UUID oppId = c.opposingMinionId(subject.id());
                                    View opp = game.getView(oppId);
                                    return isAlly().test(game, opp) && c.isBeingBurned(oppId);
                                })
                                .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Outside the Hourglass} ({@code 101338}): {@code [obf]} Strike: dodge;
     * {@code [tem]} Maneuver OR Strike: dodge with 1 optional maneuver; {@code [TEM]} before range,
     * max 1 superior/round: inflict 2 minion damage on opposing minion (routed via DamagePacket).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder outsideTheHourglass(String id) {
        return CombatCardHelpers.combatCard(id, "Outside the Hourglass", "tem obf", null, 0, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatCardHelpers.dodgeEffect(id + ":obf", CombatCardHelpers.BOTH_RANGES),
                        "obf", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatCardHelpers.maneuverEffect(id + ":tem_man", CombatRangeDirection.EITHER),
                        "tem", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatCardHelpers.dodgeEffect(id + ":tem_dodge", CombatCardHelpers.BOTH_RANGES, true, null, false),
                        "tem", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":TEM")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    UUID oppId = combat.opposingMinionId(s);
                                    if (oppId != null) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(oppId)
                                                .sourceKind(DamageSourceKind.MINION)
                                                .sourceEntityId(s)
                                                .sourceCardId(id)
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(2)
                                                .build());
                                    }
                                })),
                        "tem", true, 0, notPlayedCombatCardInRound(id)));
    }

    /**
     * Builds {@code Personal Scourge} ({@code 101395}): close range; {@code [dem]} Strike: 1
     * equipment- and fortitude-unpreventable damage and opposing vampire's weapon strikes inflict
     * no damage this round (unless dodged); {@code [DEM]} as above with 1 optional press to end
     * combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder personalScourge(String id) {
        return CombatCardHelpers.combatCard(id, "Personal Scourge", "dem", null, 0, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(personalScourgeEffect(id + ":inf", false),
                        "dem", false, 0, CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE)))
                .gameAction(CombatCardHelpers.discOption_Wave15(personalScourgeEffect(id + ":sup", true),
                        "dem", true, 0, CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE)));
    }

    private static CombatEffectDefinition.Builder personalScourgeEffect(String defId, boolean withPress) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .fixedDamage(1)
                        .fortitudeUnpreventable(true)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            CombatShard4StubHelpers.suppressAndClearOpposingWeaponDamage(game, combat, oppId);
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(oppId)
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId("101395")
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(1)
                                    .fortitudeUnpreventable(true)
                                    .equipmentUnpreventable(true)
                                    .build());
                        })
                        .build());
        if (withPress) {
            b.pressGrant(PressGrant.builder("press_end")
                    .direction(PressDirection.END)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b;
    }

    /**
     * Builds {@code Pounce} ({@code 101426}): Flight; Strike: hand strike at +2 damage, opposing
     * minion cannot strike for remainder of round (and if First Strike, cancels opponent's normal
     * non-dodge non-S:CE strike); if dodged, striker takes 1 environmental damage and opponent
     * gets 1 optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder pounce(String id) {
        String oppPressId = id + ":opp_press";
        return CombatCardHelpers.combatCard(id, "Pounce", "fli", null, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppPressId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder(oppPressId)
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .forbidsStrike((game, combat, eff, striker, candidate) ->
                                        "landed".equals(eff.optionalString(Attributes.OPTION).orElse(""))
                                                && candidate.kind() != StrikeKind.NONE
                                                && combat.strikePass() > eff.optionalInteger(Attributes.COUNTERS, 0)
                                                && eff.subjectId().map(self -> !self.equals(striker.id())).orElse(false)
                                                ? Optional.of("Pounce forbids opposing minion from striking again this round")
                                                : Optional.empty())
                                .strikeDefinition(StrikeDefinition.builder(id + ":hand", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .bonusDamage(2)
                                        .resolver((game, combat, striker, source, declared, opposing) ->
                                                CombatShard4StubHelpers.resolvePounceStrike(
                                                        game, combat, striker, source, declared, opposing, oppPressId))
                                        .build()))
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition.Builder pressEffect(String id, PressDirection dir) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.PRESS)
                .pressGrant(PressGrant.builder("press")
                        .direction(dir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
    }

    /**
     * Builds {@code Preternatural Evasion} ({@code 101482}): {@code [cel]} dodge; {@code [CEL]}
     * burn 1 raw blood for S:CE ({@code [ANK 20210226]}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder preternaturalEvasion(String id) {
        CombatEffectDefinition.Builder sup = CombatCardHelpers.sceEffect(id + ":sup", false, false, false)
                .onAttach((game, combat, effect) -> effect.subject()
                        .ifPresent(s -> StandardGameActions.payBlood(s, 1)));
        return CombatCardHelpers.combatCard(id, "Preternatural Evasion", "cel", 0)
                .gameAction(CombatCardHelpers.discOption(
                        CombatCardHelpers.dodgeEffect(id + ":inf", CombatCardHelpers.BOTH_RANGES, false, null, false),
                        "cel", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(
                        sup, "cel", true, 0, CombatShard4StubHelpers.hasRawBlood(1)));
    }

    /**
     * Builds {@code Primal Instincts} ({@code 101485}): 1 blood; {@code [aus]} strike: dodge;
     * {@code [AUS]} usable by acting vampire after opposing minion has chosen strike: cancel
     * acting vampire's strike (and its attached strike effect) and choose a new one.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder primalInstincts(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Primal Instincts", "aus", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aus")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":AUS")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.cancelDeclaredStrikeAndEffect(sid);
                                    combat.setStep(CombatStep.CHOOSE_STRIKES);
                                    combat.setImpulsePlayer(combat.actingPlayerId());
                                }))
                                .build())
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(isReady(), canPayBlood(1), (game, subject) -> game.view().currentCombat()
                                .map(c -> c.isActingMinion(subject.id())
                                        && c.declaredStrike(subject.id()).isPresent()
                                        && c.declaredStrike(c.defendingMinionId()).isPresent())
                                .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Projectile} ({@code 101493}): {@code [cel]} Strike: 1R undodgeable or ranged
     * weapon strike undodgeable; {@code [CEL]} as above with 1 limited additional strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder projectile(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Projectile", "cel", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(projectileStrikeEffect(id + ":inf", false))
                        .argument(CombatShard4StubHelpers.optionalRangedWeaponArgument())
                        .assignable(vampireWith("cel"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(projectileStrikeEffect(id + ":sup", true))
                        .argument(CombatShard4StubHelpers.optionalRangedWeaponArgument())
                        .assignable(vampireWithSuperior("cel"))
                        .usable((game, subject) -> game.view().currentCombat()
                                .map(c -> !c.isAdditionalStrikesForbidden(subject.id()))
                                .orElse(false))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition.Builder projectileStrikeEffect(String id, boolean withLimitedAddStrike) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .allowsCommittedGun(true)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .fixedDamage(1)
                        .damageType(DamageType.NORMAL)
                        .undodgeable(true)
                        .resolver((game, combat, striker, source, declared, opposing) ->
                                CombatShard4StubHelpers.resolveProjectileStrike(
                                        game, combat, striker, source, declared))
                        .build());
        if (withLimitedAddStrike) {
            b.onAttach((game, combat, eff) -> eff.subjectId()
                    .filter(combat::canGainLimitedAdditionalStrike)
                    .ifPresent(combat::addLimitedAdditionalStrike));
        }
        return b;
    }

    /**
     * Builds {@code Psychic Assault} ({@code 101508}): {@code [aus]} Strike: 1R normal damage
     * (cannot be aggravated; unpreventable if Black Hand); {@code [AUS]} 2R normal damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder psychicAssault(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Psychic Assault", "aus", 0)
                .gameAction(LibraryCardSupport.discOption(psychicAssaultEffect(id + ":inf", 1), "aus", false, 0, null))
                .gameAction(LibraryCardSupport.discOption(psychicAssaultEffect(id + ":sup", 2), "aus", true, 0, null));
    }

    private static CombatEffectDefinition.Builder psychicAssaultEffect(String id, int amount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .fixedDamage(amount)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            boolean blackHand = net.vekn.vtes.cards.CardRequirements.isBlackHand().test(game, striker);
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId("101508")
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(amount)
                                    .unpreventable(blackHand)
                                    .cannotBeAggravated(true)
                                    .build());
                        })
                        .build());
    }

    /**
     * Builds {@code Putrefaction} ({@code 101525}): 1 blood; {@code [pre]} strike: combat ends;
     * {@code [thn]} strike: 1 damage + attach to opposing minion (-1 stealth; may choose not to
     * unlock during own unlock phase to burn); {@code [THN]} as {@code [thn]}, and attached minion
     * takes 1 unpreventable environmental damage when striking or taking an action and may choose
     * not to strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder putrefaction(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Putrefaction", "thn pre", null, 1, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -1, "Putrefaction (-1 stealth)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pre")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(putrefactionThnEffect(id + ":thn", id, false))
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(putrefactionThnEffect(id + ":THN", id, true))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Putrefaction: Skip Unlock to Burn")
                        .use()
                        .inPlayProvidedAbility()
                        .assignable(isMinion())
                        .usable(CombatShard4StubHelpers::canBurnPutrefactionOnUnlock)
                        .evaluate(CombatShard4StubHelpers::resolvePutrefactionUnlockBurn));
    }

    private static CombatEffectDefinition putrefactionThnEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                        .fixedDamage(1)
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
                                    .initialAmount(1)
                                    .build());
                            View opp = game.getView(oppId);
                            if (notHasAttachedCard(cardId).test(game, opp)) {
                                CombatCardHelpers.attachCombatCardToTarget(game, source, oppId, card -> {
                                    if (superior) {
                                        card.set(Attributes.PUTREFACTION_SUPERIOR_ACTIVE, true);
                                        card.set(Attributes.COUNTERS, 1);
                                    }
                                    card.syncProvidedGameActions();
                                });
                                opp.reconcile();
                                game.reconcile();
                            }
                        })
                        .build())
                .build();
    }

    /**
     * Builds {@code Quick Exit} ({@code 101528}): {@code [obf]} press to end; {@code [OBF]} dodge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder quickExit(String id) {
        return CombatCardHelpers.combatCard(id, "Quick Exit", "obf", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":inf", PressDirection.END), "obf", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":sup", CombatCardHelpers.BOTH_RANGES, false, null, false), "obf", true, 0, null));
    }

    /**
     * Builds {@code Quick Jab} ({@code 101529}): do not replace until after combat; Strike: hand
     * strike with first strike (max 1 damage).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder quickJab(String id) {
        return CombatCardHelpers.combatCard(id, "Quick Jab", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL)
                                .strikeDefinition(StrikeDefinition.builder(id + ":hand", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                                        .firstStrike(true)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                int dmg = Math.min(1, Math.max(0,
                                                        combat.effectiveStrength(striker.id())
                                                                + combat.handStrikeDamageBonus(striker.id())));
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
                                            }
                                        })
                                        .build()))
                        .delayReplacementAfterCombat()
                        .assignable(isMinion())
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Quick Meld} ({@code 101530}): {@code [pro]} maneuver; {@code [PRO]} maneuver
     * and once this round may burn 1 blood for an additional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder quickMeld(String id) {
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DETERMINE_RANGE)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .maneuverGrant(ManeuverGrant.builder("maneuver_extra")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .bloodCost(1)
                        .build());
        return CombatCardHelpers.combatCard_Wave9(id, "Quick Meld", "pro", 0)
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.maneuverEffect(id + ":inf", CombatRangeDirection.EITHER), "pro", false, 0, null))
                .gameAction(LibraryCardSupport.discOption(sup, "pro", true, 0, null));
    }

    /**
     * Builds {@code Raking Talons} ({@code 101538}): Gargoyle, before range, max 1/combat;
     * hand strikes deal aggravated damage for the remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rakingTalons(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Raking Talons", null, 0)
                .clan("Gargoyle")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":agg")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .aggravatedHandDamage(true))
                        .assignable(vampireOfClan(Clan.GARGOYLE))
                        .usable(notPlayedCombatCardInCombat(id))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Rapid Thought} ({@code 101544}): {@code [cel]} maneuver OR press;
     * {@code [CEL]} choose-strike step (if this vampire would choose first): opposing minion
     * chooses strike first instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rapidThought(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Rapid Thought", "cel", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel_maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("cel"))
                        .usable(isReady())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":cel_press")
                        .combat(CombatEffectDefinition.builder(id + ":cel_press")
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
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppCtrl = combat.controllerOf(combat.opposingMinionId(sid));
                                    combat.setImpulsePlayer(oppCtrl);
                                }))
                                .build())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(isReady(), (game, subject) -> game.view().currentCombat()
                                .map(c -> c.isCombatant(subject.id())
                                        && c.impulsePlayerId().map(subject.controllerId()::equals).orElse(false)
                                        && c.declaredStrike(subject.id()).isEmpty()
                                        && c.declaredStrike(c.opposingMinionId(subject.id())).isEmpty())
                                .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    /**
     * Builds {@code Reality Mirror} ({@code 101561}): Malkavian antitribu, max 1 per game
     * (cancel-safe); play a combat card from opposing controller's ash heap as if from hand
     * (optionally treating this vampire as having basic level of 1 required discipline).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder realityMirror(String id) {
        BiPredicate<Game, View> eligible = (g, s) -> !CombatShard4StubHelpers.isRealityMirrorPlayedThisGame(g)
                && !CombatShard4StubHelpers.eligibleRealityMirrorAshCards(g, s).isEmpty();
        return CombatCardHelpers.combatCard(id, "Reality Mirror", null, Clan.MALKAVIAN_ANTITRIBU, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":mirror")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.RESOLVE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE,
                                        CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND,
                                        CombatStep.END_OF_COMBAT)
                                .onAttach(CombatShard4StubHelpers::resolveRealityMirror)
                                .build())
                        .assignable(vampireOfClan(Clan.MALKAVIAN_ANTITRIBU))
                        .usable(allOf(isReady(), eligible))
                        .usable(StandardGameActions.handProviderUsable())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .description("Choose a combat card from the opposing Methuselah's ash heap")
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(s -> CombatShard4StubHelpers.eligibleRealityMirrorAshCards(av.game(), s)
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Reform Body} ({@code 101581}): {@code [vic]} Combat / Reaction — only
     * usable if this vampire would be burned (usable locked or in torpor, not Blood Hunt).
     * {@code [vic]} go to torpor instead (diablerie unsuccessful); {@code [VIC]} go to torpor
     * and gain 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder reformBody(String id) {
        return CardBuilder.create(id)
                .name("Reform Body")
                .type("Combat / Reaction")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_combat")
                        .name("Reform Body [vic] (Combat)")
                        .usableByLockedMinion()
                        .combat(reformBodyCombatEffect(id + ":inf_combat", 0))
                        .assignable(vampireWith("vic"))
                        .usable(CombatShard4StubHelpers::isBeingBurnedInCombat)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_combat")
                        .name("Reform Body [VIC] (Combat)")
                        .usableByLockedMinion()
                        .combat(reformBodyCombatEffect(id + ":sup_combat", 2))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(CombatShard4StubHelpers::isBeingBurnedInCombat)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_burn_cancel")
                        .name("Reform Body [vic] (Cancel Burn)")
                        .usableByLockedMinion()
                        .combat()
                        .anyCancelSubject()
                        .assignable(vampireWith("vic"))
                        .usable(CombatShard4StubHelpers::isBeingBurnedInCancelWindow)
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> CombatShard4StubHelpers.resolveReformBodyCancelBurn(game, av, 0)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_burn_cancel")
                        .name("Reform Body [VIC] (Cancel Burn)")
                        .usableByLockedMinion()
                        .combat()
                        .anyCancelSubject()
                        .assignable(vampireWithSuperior("vic"))
                        .usable(CombatShard4StubHelpers::isBeingBurnedInCancelWindow)
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> CombatShard4StubHelpers.resolveReformBodyCancelBurn(game, av, 2)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_reaction")
                        .name("Reform Body [vic] (Reaction)")
                        .usableByLockedMinion()
                        .reaction(reformBodyReactionEffect(0))
                        .assignable(vampireWith("vic"))
                        .usable(CombatShard4StubHelpers::isBeingBurnedInActionResolution)
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_reaction")
                        .name("Reform Body [VIC] (Reaction)")
                        .usableByLockedMinion()
                        .reaction(reformBodyReactionEffect(2))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(CombatShard4StubHelpers::isBeingBurnedInActionResolution)
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition.Builder reformBodyCombatEffect(String defId, int bonusBlood) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(vamp -> {
                    combat.removePendingRegionChange(vamp.id());
                    combat.recordPendingRegionChange(new PendingRegionChange(
                            vamp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    if (bonusBlood > 0) {
                        StandardGameActions.gainBloodCapped(vamp, bonusBlood);
                    }
                }));
    }

    private static ActionEffectDefinition.Builder reformBodyReactionEffect(int bonusBlood) {
        return ActionEffectDefinition.reaction()
                .onAttach((game, action, eff) -> {
                    action.set(Attributes.DIABLERIE_CANCELED, true);
                    eff.subject().ifPresent(vamp -> {
                        if (vamp.region() != Region.TORPOR) {
                            vamp.moveTo(Region.TORPOR);
                        }
                        if (bonusBlood > 0) {
                            StandardGameActions.gainBloodCapped(vamp, bonusBlood);
                        }
                    });
                });
    }

    /**
     * Builds {@code Relentless Pursuit} ({@code 101594}): 1 blood; {@code [pot]} Press;
     * {@code [POT]} Press, and if another round starts, controller gets {@code +2} hand size for
     * remainder of combat (via {@link CombatView#addCombatHandSizeBonus}).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder relentlessPursuit(String id) {
        return CombatCardHelpers.combatCard(id, "Relentless Pursuit", "pot", null, 1, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(pressEffect(id + ":inf", PressDirection.EITHER), "pot", false, 1, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .usableWhen((game, combatObj, minion, source) ->
                                                combatObj instanceof CombatView c
                                                        && source != null
                                                        && c.round() == source.optionalInteger(
                                                        Attributes.PLAYED_ROUND, c.round()))
                                        .build())
                                .onNewRoundStart((game, combat, eff) -> {
                                    if (!eff.optionalBoolean(Attributes.USED_IN_COMBAT, false)) {
                                        eff.set(Attributes.USED_IN_COMBAT, true);
                                        eff.subject().ifPresent(s -> {
                                            combat.addCombatHandSizeBonus(s.controllerId(), 2);
                                            PlayerView p = game.view().player(s.controllerId());
                                            if (p != null && !p.isOusted()
                                                    && p.hand().size() < p.effectiveHandSize()) {
                                                game.queue().push(Events.drawToHandsize(p.id()));
                                            }
                                        });
                                    }
                                }),
                        "pot", true, 1, null));
    }

    /**
     * Builds {@code Resilience} ({@code 101608}): {@code [for]} prevent 1 damage;
     * {@code [FOR]} prevent 3 non-aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder resilience(String id) {
        return CombatCardHelpers.combatCard(id, "Resilience", "for", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.preventEffect(id + ":inf", 1, true, false), "for", false, 0, hasPendingDamage()))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.preventEffect(id + ":sup", 3, false, false), "for", true, 0, hasPendingDamage()));
    }

    /**
     * Builds {@code Revelation of Wrath} ({@code 101626}): end of round after opposing minion
     * inflicted 2+ non-environmental strike damage or any aggravated damage (even if prevented or
     * immune, once/round); {@code [ser]} 1 corruption counter on opposing minion; {@code [SER]} +1
     * additional corruption counter if 3+ total or 2+ aggravated strike damage inflicted.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder revelationOfWrath(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Revelation of Wrath", "ser", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(revelationOfWrathEffect(id + ":ser", false))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), CombatShard4StubHelpers::canPlayRevelationOfWrath))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(revelationOfWrathEffect(id + ":SER", true))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), CombatShard4StubHelpers::canPlayRevelationOfWrath))
                        .usable(StandardGameActions.handProviderUsable()));
    }

    private static CombatEffectDefinition revelationOfWrathEffect(String defId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                .onAttach((game, combat, eff) ->
                        CombatShard4StubHelpers.resolveRevelationOfWrath(game, combat, eff, superior))
                .build();
    }

    /**
     * Builds {@code Righteous Aura} ({@code 101635}): Salubri antitribu, max 1 per vampire;
     * usable if this vampire is ready and opposing minion is not; attach to vampire for {@code +2}
     * bleed; burn if vampire is about to leave the ready region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder righteousAura(String id) {
        return CombatCardHelpers.combatCard(id, "Righteous Aura", null, Clan.SALUBRI_ANTITRIBU, 0, false, false, false)
                .attributeEffect(Attributes.BLEED_AMOUNT, 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":play")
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
                                        CombatStep.END_OF_ROUND,
                                        CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s ->
                                        eff.optionalId(Attributes.SOURCE_CARD)
                                                .filter(game::hasView)
                                                .map(game::getView)
                                                .ifPresent(card -> {
                                                    card.moveTo(Region.IN_PLAY);
                                                    s.attachView(card);
                                                    s.reconcile();
                                                    game.view().player(s.controllerId()).reconcile();
                                                    game.reconcile();
                                                }))))
                        .assignable(vampireOfClan(Clan.SALUBRI_ANTITRIBU))
                        .usable(allOf(CombatCardHelpers.selfReadyAndOpponentNotReady(), notHasAttachedCard(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":leave_ready")
                        .name("Righteous Aura: Burn on Leave Ready")
                        .onMinionLeaveReady()
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> src.attachedToId()
                                        .map(hid -> hid.equals(context.subjectId()))
                                        .orElse(false))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Rigor Mortis} ({@code 101636}): 1 blood, before range, max 1/round;
     * {@code [pre]} opposing minion cannot use additional strikes this round; {@code [thn]} as
     * {@code [pre]} with 1 optional press; {@code [THN]} as {@code [thn]} and once each round this
     * combat may cancel a maneuver used by the opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rigorMortis(String id) {
        String oppNoAddId = id + ":opp_no_add";
        return CombatCardHelpers.combatCard(id, "Rigor Mortis", "thn pre", null, 1, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppNoAddId)
                        .duration(CombatEffectDuration.ROUND)
                        .additionalStrikesForbidden(true))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        rigorMortisEffect(id + ":pre", oppNoAddId, false, false),
                        "pre", false, 1, notPlayedCombatCardInRound(id)))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        rigorMortisEffect(id + ":thn", oppNoAddId, true, false),
                        "thn", false, 1, notPlayedCombatCardInRound(id)))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        rigorMortisEffect(id + ":THN", oppNoAddId, true, true),
                        "thn", true, 1, notPlayedCombatCardInRound(id)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":cancel_maneuver")
                        .name("Rigor Mortis [THN]: Cancel Opposing Maneuver")
                        .inPlayProvidedAbility()
                        .combat(CombatEffectDefinition.builder(id + ":cancel_maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .onAttach(CombatShard4StubHelpers::resolveRigorMortisCancelManeuver)
                                .build())
                        .assignable(isVampire())
                        .usable(CombatShard4StubHelpers::canUseRigorMortisCancelManeuver));
    }

    private static CombatEffectDefinition.Builder rigorMortisEffect(
            String defId, String oppSubId, boolean withPress, boolean superiorCancelManeuver) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(superiorCancelManeuver ? CombatEffectDuration.COMBAT : CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    CombatCardHelpers.attachCombatSubEffect(
                            game, combat, oppSubId, CombatEffectDuration.ROUND,
                            combat.opposingMinionId(s.id()), -1);
                    if (superiorCancelManeuver) {
                        eff.sourceCardId()
                                .filter(game::hasView)
                                .map(game::getView)
                                .ifPresent(card -> {
                                    card.moveTo(Region.IN_PLAY);
                                    card.set(Attributes.CONTROLLER, s.controllerId());
                                    s.attachView(card);
                                    card.syncProvidedGameActions();
                                    s.reconcile();
                                    game.view().player(s.controllerId()).reconcile();
                                    game.reconcile();
                                });
                    }
                }));
        if (superiorCancelManeuver) {
            b.onCombatEnd((game, combat, eff) -> eff.sourceCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(View::isInPlay)
                    .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)));
        }
        if (withPress) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(PressDirection.EITHER)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .usableWhen((game, combatObj, minion, source) ->
                            combatObj instanceof CombatView c
                                    && (source == null
                                    || c.round() == source.optionalInteger(Attributes.PLAYED_ROUND, c.round())))
                    .build());
        }
        return b;
    }

    /**
     * Builds {@code Riposte} ({@code 101637}): cost 1, not first round; {@code [cel]} S:CE and if
     * range is close, inflict 1 unpreventable damage to opposing minion after combat ends;
     * {@code [CEL]} inflict 2 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder riposte(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Riposte", "cel", 1)
                .gameAction(LibraryCardSupport.discOption(
                        CombatShard4StubHelpers.riposteEffect(id + ":inf", 1),
                        "cel", false, 1, CombatCardHelpers.roundAtLeast(2)))
                .gameAction(LibraryCardSupport.discOption(
                        CombatShard4StubHelpers.riposteEffect(id + ":sup", 2),
                        "cel", true, 1, CombatCardHelpers.roundAtLeast(2)));
    }

    /**
     * Builds {@code Rockheart} ({@code 101646}): {@code [tha]} Strike: dodge; {@code [vis]}
     * prevent half (rounded up) of opponent's strike damage; {@code [VIS]} as {@code [vis]} for
     * remainder of combat (max 1 superior/combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder rockheart(String id) {
        BiPredicate<Game, View> hasVisStrikeDamage = (game, subject) ->
                CombatShard4StubHelpers.hasPreventableStrikeDamageForDiscipline(game, subject, "vis");
        return CombatCardHelpers.combatCard(id, "Rockheart", "vis tha", null, 0, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatCardHelpers.dodgeEffect(id + ":tha", CombatCardHelpers.BOTH_RANGES),
                        "tha", false, 0, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":vis")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        CombatShard4StubHelpers.preventHalfStrikeDamage(combat, s, null, true))),
                        "vis", false, 0, hasVisStrikeDamage))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":VIS")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        CombatShard4StubHelpers.preventHalfStrikeDamage(combat, s, eff, true)))
                                .onDamageQueued((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        CombatShard4StubHelpers.preventHalfStrikeDamage(combat, s, eff, false))),
                        "vis", true, 0, allOf(notPlayedCombatModeInCombat(id + ":VIS"), hasVisStrikeDamage)));
    }

    /**
     * Builds {@code Roll} ({@code 101648}): {@code [FLIGHT]} maneuver (once/round, cancel-safe);
     * do not replace until after combat; if still ready when replacing (and not canceled per
     * {@code [LSJ 20080630]}), move this card from ash heap to hand instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder roll(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Roll", "fli", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":fli")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .delayReplacementAfterCombat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(allOf(isReady(), notPlayedCombatCardInRound(id)))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":replace_self")
                        .name("Roll: Return from Ash Heap to Hand")
                        .use()
                        .optionalReplacementDraw()
                        .drawCauses(net.vekn.vtes.enums.DrawCause.CARD_PLAY_REPLACEMENT)
                        .allowOutOfTurn()
                        .assignable(net.vekn.vtes.cards.CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> provider instanceof CardView cv
                                && cv.region() == Region.ASH_HEAP
                                && subject instanceof PlayerView player
                                && !CombatShard4StubHelpers.wasCardPlayCanceled(player, cv.id())
                                && player.activeDrawContext()
                                .filter(ctx -> cv.id().equals(ctx.sourceCardId()))
                                .filter(ctx -> ctx.playingMinionId() != null
                                        && game.hasView(ctx.playingMinionId())
                                        && isReady().test(game, game.getView(ctx.playingMinionId())))
                                .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .filter(CardView.class::isInstance)
                                .map(CardView.class::cast)
                                .ifPresent(cv -> {
                                    PlayerView player = av.controller().as(PlayerView.class);
                                    cv.set(Attributes.INDEX, player.hand().size());
                                    cv.moveTo(Region.HAND);
                                    player.reconcile();
                                })));
    }

    /**
     * Builds {@code The Oath} ({@code 101307}): Combat / Reaction — play once per round when a
     * vampire gains blood from {@code Taste of Vitae} or steals blood from this vampire; put an
     * oath counter on that vampire. While in play on this vampire, it may perform a directed
     * action to put another oath counter on that vampire; a vampire with 2 oath counters from
     * this vampire cannot block or enter combat with this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theOath(String id) {
        return CardBuilder.create(id)
                .name("The Oath")
                .type("Combat / Reaction")
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("The Oath (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE,
                                        CombatStep.PRESS,
                                        CombatStep.END_OF_ROUND,
                                        CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(subject -> {
                                    UUID oppId = combat.opposingMinionId(subject.id());
                                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                                    View card = eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    CombatShard4StubHelpers.attachOathAndAddCounter(game, subject, opp, card);
                                })))
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(CombatShard4StubHelpers::isOathCombatUsable))
                .gameAction(GameActionDefinitionBuilder.create(id + ":reaction")
                        .name("The Oath (Reaction)")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> eff.subject().ifPresent(subject -> {
                                    subject.markUsedInRound(id);
                                    View card = eff.optionalId(Attributes.SOURCE_CARD)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .orElse(null);
                                    CombatShard4StubHelpers.attachOathAndAddCounter(
                                            game, subject, action.actingMinion(), card);
                                })))
                        .assignable(isVampire())
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(CombatShard4StubHelpers::isOathReactionUsable))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_counter")
                        .name("The Oath: Put Second Oath Counter")
                        .inPlayProvidedAbility()
                        .action(ActionDefinition.builder(id + ":add_counter")
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion();
                                    View target = action.targetMinion().orElse(null);
                                    if (actor != null && target != null) {
                                        CombatShard4StubHelpers.addOathCounter(target, actor.id(), 1);
                                        game.view().appendCurrentActionLogDetail(
                                                "Added oath counter on "
                                                        + target.optionalCard().map(Card::name).orElse("vampire")
                                                        + " (total " + LibraryCardSupport.oathCountersFrom(target, actor.id()) + ")");
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .description("Choose a vampire with an oath counter from this vampire")
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.subject()
                                        .map(subject -> {
                                            UUID pinned = av.provider()
                                                    .flatMap(p -> p.optionalId(Attributes.TARGET_MINION))
                                                    .orElse(null);
                                            return av.game().views()
                                                    .filter(v -> v.isInPlay()
                                                            && !v.isContested()
                                                            && (pinned == null || pinned.equals(v.id()))
                                                            && LibraryCardSupport.oathCountersFrom(v, subject.id()) >= 1)
                                                    .map(View::id)
                                                    .toList();
                                        })
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isReadyAndUnlocked(),
                                not(hasActiveAction())))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && provider.attachedToId().map(subject.id()::equals).orElse(false)
                                && game.views().anyMatch(v -> v.isInPlay()
                                && !v.isContested()
                                && provider.optionalId(Attributes.TARGET_MINION)
                                .map(v.id()::equals).orElse(true)
                                && LibraryCardSupport.oathCountersFrom(v, subject.id()) >= 1)));
    }
}
