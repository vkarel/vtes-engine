package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier.CostDelta;
import net.vekn.vtes.effects.DamagePacket;
import net.vekn.vtes.effects.DamagePreventionSpec;
import net.vekn.vtes.effects.EntityChoiceArgument;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.ManeuverGrant;
import net.vekn.vtes.effects.PendingRegionChange;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Second shard of standard Combat library card registrations (parts 6-10).
 */
final class StandardCardsCombatPart2 {

    private StandardCardsCombatPart2() {
    }

    /**
     * Registers the second half of standard Combat cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart6(cards);
        registerPart7(cards);
        registerPart8(cards);
        registerPart9(cards);
        registerPart10(cards);
    }

    private static void registerPart6(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("101196")
                .name("Meld with the Land")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vic")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vic"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101202")
                .name("Mercury's Arrow")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101203")
                .name("Mercy for Seth")
                .type("Combat")
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("nec"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("nec"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101204")
                .name("Mercy for the Weak")
                .type("Combat")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("101209")
                .name("Mighty Grapple")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101235")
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

        StandardCardsCombat.add(cards, CardBuilder.create("102253")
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

        StandardCardsCombat.add(cards, CardBuilder.create("102332")
                .name("Morbidity")
                .type("Combat")
                .disciplines("obl tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.morbidityEffect(false))
                        .assignable(allOf(vampireWithAny("obl", "tha"), hasPath("Death and the Soul")))
                        .usable(allOf(opposingCombatantIsVampire(), StandardCardsCombat.notPlayedMorbidityThisRound())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.morbidityEffect(true)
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
                        .usable(allOf(opposingCombatantIsVampire(), StandardCardsCombat.notPlayedMorbidityThisRound()))));

        StandardCardsCombat.add(cards, CardBuilder.create("101244")
                .name("Morphean Blow")
                .type("Combat")
                .disciplines("val cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("val"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("val"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101246")
                .name("Movement of the Mind")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tha"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101251")
                .name("Mummify")
                .type("Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ser")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ser"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101262")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101268")
                .name("Necrosis")
                .type("Combat")
                .disciplines("thn pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101269")
                .name("Neebi")
                .type("Combat")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfSect(Sect.LAIBON))));

        StandardCardsCombat.add(cards, CardBuilder.create("101288")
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
                        .combat(StandardCardsCombat.limitedAdditionalStrikeEffect())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canGainLimitedAdditionalStrike())));

        StandardCardsCombat.add(cards, CardBuilder.create("101292")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101302")
                .name("Nosferatu Putrescence")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101314")
                .name("Octopod")
                .type("Combat")
                .disciplines("san")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("san"), hasClan("Blood Brother")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWithSuperior("san"), hasClan("Blood Brother")))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101319")
                .name("Olid Loa")
                .type("Combat")
                .clan("Samedi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Samedi"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101323")
                .name("Open Grate")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101330")
                .name("Orgy of Blood")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101334")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101338")
                .name("Outside the Hourglass")
                .type("Combat")
                .disciplines("tem obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tem")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tem"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101342")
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
                                && StandardCardsCombat.notPlayedPackAlphaThisRound(game, subject)
                                && !Boolean.parseBoolean(subject.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                                && !StandardCardsCombat.eligiblePackAlphaHandRetainers(game, subject).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> StandardCardsCombat.eligiblePackAlphaHandRetainers(av.game(), s))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, actionView) -> StandardCardsCombat.resolvePackAlphaInferior(game, actionView)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND))
                        .assignable(vampireWithSuperior("ani"))
                        .usable((game, subject) -> isReady().test(game, subject)
                                && StandardCardsCombat.notPlayedPackAlphaThisRound(game, subject)
                                && notHasAttachedCard("101342").test(game, subject)
                                && !StandardCardsCombat.attachedAnimalRetainers(subject).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(StandardCardsCombat::attachedAnimalRetainers)
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, actionView) -> StandardCardsCombat.resolvePackAlphaSuperior(game, actionView))));

        StandardCardsCombat.add(cards, CardBuilder.create("102279")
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
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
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
                                    effect.subject().ifPresent(subject -> effect.sourceCardId()
                                            .flatMap(cid -> game.views().filter(v -> cid.equals(v.id())).findFirst())
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                subject.attachView(card);
                                                subject.reconcile();
                                                card.optionalId(Attributes.CONTROLLER)
                                                        .map(pid -> game.view().player(pid))
                                                        .ifPresent(PlayerView::reconcile);
                                            }));
                                }))
                        .assignable(vampireWithSuperior("obl"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create("102279:burn_stealth")
                        .name("Pass Through Shadow: Burn for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .delta(Attributes.STEALTH, 1, "+1 stealth from Pass Through Shadow")
                                .onAttach((game, action, effect) -> effect.optionalId(Attributes.SOURCE_CARD)
                                        .flatMap(cid -> game.views().filter(v -> cid.equals(v.id())).findFirst())
                                        .ifPresent(card -> {
                                            card.optionalId(Attributes.ATTACHED_TO)
                                                    .flatMap(pid -> game.views().filter(v -> pid.equals(v.id()))
                                                            .findFirst())
                                                    .ifPresent(parent -> parent.detachView(card));
                                            card.moveTo(Region.ASH_HEAP);
                                        })))
                        .assignable(isVampire())
                        .usable(allOf(isReady(), isActingMinion(), canGainStealth()))
                        .usable((game, provider, subject) -> provider != null && subject != null
                                && provider.isInPlay()
                                && subject.attachedViews().contains(provider))));

        StandardCardsCombat.add(cards, CardBuilder.create("101395")
                .name("Personal Scourge")
                .type("Combat")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dem")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dem"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101426")
                .name("Pounce")
                .type("Combat")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))));

        StandardCardsCombat.add(cards, CardBuilder.create("101482")
                .name("Preternatural Evasion")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101485")
                .name("Primal Instincts")
                .type("Combat")
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("aus"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("aus"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101493")
                .name("Projectile")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101507")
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
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) ->
                                        StandardGameActions.queueNextCombatFromEndOfCombat(game, combat)))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(StandardGameActions::canQueueCombatAtEndOfCombat)));

        StandardCardsCombat.add(cards, CardBuilder.create("101508")
                .name("Psychic Assault")
                .type("Combat")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("aus")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("aus"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101515")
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
                .providedGameAction(GameActionDefinitionBuilder.create("101515:burn")
                        .name("Burn Pulled Fangs")
                        .action(ActionDefinition.builder("101515:burn")
                                .baseStealth(1)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    var targetCard = game.views()
                                            .filter(v -> v.isInPlay()
                                                    && "101515".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                            .findFirst();
                                    targetCard.ifPresent(card -> {
                                        int next = card.optionalInteger(Attributes.COUNTERS, 0) + 1;
                                        card.set(Attributes.COUNTERS, next);
                                        if (next >= 2) {
                                            var attachedTo = card.optionalId(Attributes.ATTACHED_TO)
                                                    .map(game::getView).orElse(null);
                                            card.set(Attributes.ATTACHED_TO, (String) null);
                                            card.optionalId(Attributes.OWNER)
                                                    .map(ownerId -> game.view().player(ownerId))
                                                    .ifPresent(owner -> card.set(Attributes.INDEX, owner.ashHeap().size()));
                                            card.moveTo(Region.ASH_HEAP);
                                            if (attachedTo != null) {
                                                attachedTo.reconcile();
                                            }
                                            card.optionalId(Attributes.OWNER)
                                                    .map(ownerId -> game.view().player(ownerId))
                                                    .ifPresent(PlayerView::reconcile);
                                        }
                                    });
                                }))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isReadyAndUnlocked(),
                                not(hasActiveAction()))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    var oppId = combat.opposingMinionId(subject.id());
                                    var opp = game.getView(oppId);
                                    effect.sourceCardId().map(game::getView).ifPresent(card -> {
                                        card.moveTo(Region.IN_PLAY);
                                        opp.attachView(card);
                                        opp.reconcile();
                                        card.optionalId(Attributes.CONTROLLER)
                                                .map(cid -> game.view().player(cid))
                                                .ifPresent(PlayerView::reconcile);
                                    });
                                    if (opp.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        StandardGameActions.payBlood(opp, 1);
                                    } else {
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                oppId, Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                                    }
                                })))
                        .assignable(isMinion())
                        .usable(allOf(
                                inCombatRange(CombatRange.CLOSE),
                                opposingCombatantIsVampire(),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentCombat()
                                                .filter(combat -> combat.isCombatant(subject.id()))
                                                .filter(combat -> !combat.isLeavingReadyRegion(subject.id()))
                                                .map(combat -> {
                                                    var oppId = combat.opposingMinionId(subject.id());
                                                    var opp = game.getView(oppId);
                                                    boolean moreDamage = combat.damageInflictedThisRound(oppId)
                                                            > combat.damageInflictedThisRound(subject.id());
                                                    boolean oppHasPulledFangs = opp.attachedViews().stream()
                                                            .anyMatch(v -> v.isInPlay()
                                                                    && "101515".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                                                    return moreDamage && !oppHasPulledFangs;
                                                })
                                                .orElse(false)))));

        StandardCardsCombat.add(cards, CardBuilder.create("101518")
                .name("Punish")
                .type("Action / Combat")
                .disciplines("red")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isMinion(), hasDiscipline("red")))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("red")))));

        StandardCardsCombat.add(cards, CardBuilder.create("101523")
                .name("Pursuit")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.limitedAdditionalStrikeEffect())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canGainLimitedAdditionalStrike())));

        StandardCardsCombat.add(cards, CardBuilder.create("101524")
                .name("Pushing the Limit")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.handOrMeleeWeaponBonusStrike("101524:inf", 2, false))
                        .argument(StandardCardsCombat.optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.handOrMeleeWeaponBonusStrike("101524:sup", 3, false))
                        .argument(StandardCardsCombat.optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("101525")
                .name("Putrefaction")
                .type("Combat")
                .disciplines("thn pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pre"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101528")
                .name("Quick Exit")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obf"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101529")
                .name("Quick Jab")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101530")
                .name("Quick Meld")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pro")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pro"))));
    }

    private static void registerPart7(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("101532")
                .name("Quickness")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    StandardGameActions.recordQuicknessUsedThisRound(combat, subject);
                                    combat.addLimitedAdditionalStrike(subject.id());
                                })))
                        .assignable(vampireWith("cel"))
                        .usable(allOf(
                                canGainAdditionalStrike(),
                                (g, s) -> !StandardGameActions.isQuicknessUsedThisRound(g, s))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(1)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    StandardGameActions.recordQuicknessUsedThisRound(combat, subject);
                                    combat.addAdditionalStrikes(subject.id(), 1);
                                })))
                        .assignable(vampireWithSuperior("cel"))
                        .usable((g, s) -> !StandardGameActions.isQuicknessUsedThisRound(g, s))));

        StandardCardsCombat.add(cards, CardBuilder.create("102336")
                .name("Rage of Apedemak")
                .type("Combat")
                .disciplines("ani pot")
                .frenzy()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.rageOfApedemakEffect(1))
                        .assignable(allOf(vampireWithAny("ani", "pot"), hasPath("Caine")))
                        .usable(allOf(notPlayedCombatCardInCombat("102336"), notFrenzyBlockedInCombat())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.rageOfApedemakEffect(2))
                        .assignable(allOf(vampireWithAnySuperior("ani", "pot"), hasPath("Caine")))
                        .usable(allOf(notPlayedCombatCardInCombat("102336"), notFrenzyBlockedInCombat()))));

        StandardCardsCombat.add(cards, CardBuilder.create("101538")
                .name("Raking Talons")
                .type("Combat")
                .clan("Gargoyle")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Gargoyle"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101544")
                .name("Rapid Thought")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101558")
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
                        .assignable(vampireWith("aus")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.dodgeStrikeEffect("101558:sup"))
                        .assignable(vampireWithSuperior("aus"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101561")
                .name("Reality Mirror")
                .type("Combat")
                .clan("Malkavian antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Malkavian antitribu"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101588")
                .name("Rego Motum")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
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
                                notPlayedCombatCardInCombat("101588"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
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
                                notPlayedCombatCardInCombat("101588")))));

        StandardCardsCombat.add(cards, CardBuilder.create("101594")
                .name("Relentless Pursuit")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101595")
                .name("Relentless Reaper")
                .type("Combat")
                .disciplines("thn for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .initialUses(1)
                                .preventionSpec(DamagePreventionSpec.builder("prevent").amount(1).build()))
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .assignable(vampireWith("thn")))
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
                        .usable(allOf(canPayBlood(1), StandardGameActions::canStartNewRoundAtEndOfCombat))));

        StandardCardsCombat.add(cards, CardBuilder.create("101608")
                .name("Resilience")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("for"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101626")
                .name("Revelation of Wrath")
                .type("Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ser")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ser"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101635")
                .name("Righteous Aura")
                .type("Combat")
                .clan("Salubri antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Salubri antitribu"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101636")
                .name("Rigor Mortis")
                .type("Combat")
                .disciplines("thn pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pre"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101637")
                .name("Riposte")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101646")
                .name("Rockheart")
                .type("Combat")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vis")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vis"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101648")
                .name("Roll")
                .type("Combat")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))));

        StandardCardsCombat.add(cards, CardBuilder.create("101649")
                .name("Rolling with the Punches")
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
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent_all")
                                        .amount(Integer.MAX_VALUE)
                                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .duration(CombatEffectDuration.ROUND)
                                        .usage(CombatGrantUsage.UNLIMITED)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(hasOpposingMinionDamage())));

        StandardCardsCombat.add(cards, CardBuilder.create("102215")
                .name("Roundhouse")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102215:inf", 2, DamageType.NORMAL, false, false, true)))
                        .assignable(vampireWith("pot"))
                        .usable(inCombatRange(CombatRange.CLOSE)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102215:sup", 3, DamageType.NORMAL, false, false, true)))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(inCombatRange(CombatRange.CLOSE))));

        StandardCardsCombat.add(cards, CardBuilder.create("101669")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101678")
                .name("Sanguinary Wind")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101679")
                .name("Sanguine Entrapment")
                .type("Combat")
                .disciplines("cel qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("cel", "qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("cel", "qui"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101684")
                .name("Save Face")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        StandardCardsCombat.add(cards, CardBuilder.create("101689")
                .name("Scattershot")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101693")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101694")
                .name("Scorpion's Touch")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101696")
                .name("Scourge of Alecto")
                .type("Combat")
                .frenzy()
                .disciplines("cel pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("cel", "pre")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("cel", "pre"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102260")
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
                        .assignable(allOf(vampireWith("pro"), hasClan("Tzimisce")))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102260:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .initialUses(1)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder("102260:sup_strike", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            UUID opposingId = combat.opposingMinionId(striker.id());
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                int dmg = Math.max(0, combat.effectiveStrength(striker.id()) + 1);
                                                if (dmg > 0) {
                                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                                            .packetId(combat.nextDamageSequence())
                                                            .targetMinionId(opposingId)
                                                            .sourceKind(DamageSourceKind.MINION)
                                                            .sourceEntityId(striker.id())
                                                            .sourceCardId("102260")
                                                            .damageType(DamageType.NORMAL)
                                                            .initialAmount(dmg)
                                                            .build());
                                                }
                                            }
                                            if (source != null && game.hasView(opposingId)) {
                                                View opposingMinion = game.getView(opposingId);
                                                View cardToAttach = source.optionalId(Attributes.SOURCE_CARD)
                                                        .filter(game::hasView)
                                                        .map(game::getView)
                                                        .orElse(source);
                                                if (cardToAttach.optionalCard().isPresent()) {
                                                    cardToAttach.moveTo(Region.IN_PLAY);
                                                    opposingMinion.attachView(cardToAttach);
                                                    game.reconcile();
                                                }
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(allOf(vampireWithSuperior("pro"), hasClan("Tzimisce")))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create("102260:unlock_burn")
                        .name("Sculpt the Flesh: Burn 1 Blood or Life")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable(allOf(inPhase(Phase.UNLOCK), inWindow(GameWindow.UNLOCK_PHASE), isActivePlayer()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && !provider.isUsedThisTurn()
                                && subject != null
                                && provider.attachedTo()
                                        .filter(host -> host.isInPlay()
                                                && subject.id().equals(host.optionalId(Attributes.CONTROLLER).orElse(null)))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(provider -> {
                            provider.markUsedThisTurn();
                            provider.attachedTo().ifPresent(host -> {
                                String hostName = host.optionalCard().map(Card::name).orElse("minion");
                                if (isVampire().test(game, host)) {
                                    if (host.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                        StandardGameActions.payBlood(host, 1);
                                        game.view().appendActionLogDetail(
                                                av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                                hostName + " burned 1 blood");
                                    }
                                } else {
                                    int life = host.optionalInteger(Attributes.LIFE, 0);
                                    if (life > 1) {
                                        host.set(Attributes.LIFE, life - 1);
                                    } else {
                                        host.set(Attributes.LIFE, 0);
                                        game.queue().pushFirst(net.vekn.vtes.events.Events.changeMinionRegion(
                                                host.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                    }
                                    game.view().appendActionLogDetail(
                                            av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                            hostName + " burned 1 life");
                                }
                            });
                        })))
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
                                    card.attachedTo().ifPresent(host -> host.detachView(card));
                                    card.burn(Region.ASH_HEAP);
                                    game.reconcile();
                                    game.view().appendCurrentActionLogDetail("burned Sculpt the Flesh");
                                })))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.attachedTo().isPresent())));

        StandardCardsCombat.add(cards, CardBuilder.create("101714")
                .name("Selective Silence")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101727")
                .name("Serpent's Numbing Kiss")
                .type("Combat")
                .disciplines("pre ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("pre", "ser")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("pre", "ser"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101735")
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
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101735:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101735:sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            ActionView parentAction = combat.parentAction().orElse(null);
                                            boolean canContinue = parentAction != null
                                                    && striker != null
                                                    && striker.id().equals(parentAction.actingMinionId())
                                                    && parentAction.outcome().orElse(null) == ActionOutcome.BLOCKED
                                                    && parentAction.actionKind() != ActionKind.BLEED
                                                    && parentAction.actionKind() != ActionKind.POLITICAL;
                                            if (canContinue) {
                                                combat.setContinueActionAfterCombat(true);
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101738")
                .name("Shadow Feint")
                .type("Combat")
                .disciplines("cel obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("cel", "obf"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("cel", "obf"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101742")
                .name("Shadow Parasite")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obt"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102305")
                .name("Shadow Shift")
                .type("Combat")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.limitedAdditionalStrikeEffect())
                        .assignable(vampireWith("obl"))
                        .usable(canGainLimitedAdditionalStrike()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("obl"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101744")
                .name("Shadow Step")
                .type("Combat")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obt"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101745")
                .name("Shadow Strike")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obt"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101741")
                .name("Shadow of the Wolf")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("101756")
                .name("Shared Strength")
                .type("Combat")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("for"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101760")
                .name("Shattering Blow")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101770")
                .name("Shotgun Ritual")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tha"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("101771")
                .name("Shoulder Drop")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));
    }

    private static void registerPart8(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("101778")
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
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.limitedAdditionalStrikeEffect())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canGainLimitedAdditionalStrike())));

        StandardCardsCombat.add(cards, CardBuilder.create("101779")
                .name("Sideslip")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.dodgeStrikeEffect("101779:inf"))
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101779:sup")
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
                                        .build())
                                .onAttach((game, combat, effect) -> effect.subject()
                                        .ifPresent(s -> s.markUsedInCombatRound("101779:sup"))))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(
                                hasPendingDamage(),
                                (game, subject) -> subject != null
                                        && !subject.isUsedInCombatRound("101779:sup")))));

        StandardCardsCombat.add(cards, CardBuilder.create("101782")
                .name("Silence of Death")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101795")
                .name("Skin Trap")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101790")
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
                                        CombatStep.DAMAGE_RESOLUTION)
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
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(hasPendingDamage())
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("101791")
                .name("Skin of Rock")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101791:inf")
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
                        .usable(hasPendingDamage())
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101791:sup")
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
                        .usable(hasPendingDamage())
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("101792")
                .name("Skin of Steel")
                .type("Combat")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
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
                        .assignable(vampireWith("for"))
                        .usable(allOf(canPayBlood(1), hasPendingDamage())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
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
                                        .build())
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(canPayBlood(1), hasPendingDamage()))));

        StandardCardsCombat.add(cards, CardBuilder.create("101793")
                .name("Skin of the Adder")
                .type("Combat")
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ser"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ser"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101798")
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
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "101798:sup", 2, DamageType.NORMAL, false))
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101812")
                .name("Smite")
                .type("Combat")
                .disciplines("ven")
                .convictionCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("ven"))
                        .usable(canPayConviction(3))));

        StandardCardsCombat.add(cards, CardBuilder.create("101817")
                .name("Soak")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(2)
                                        .allowedTypes(DamageType.NORMAL)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("for"))
                        .usable(hasPendingDamage(DamageType.NORMAL)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(4)
                                        .allowedTypes(DamageType.NORMAL)
                                        .allowedSources(
                                                DamageSourceKind.MINION,
                                                DamageSourceKind.RETAINER,
                                                DamageSourceKind.CARD)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("for"))
                        .usable(hasPendingDamage(DamageType.NORMAL))));

        StandardCardsCombat.add(cards, CardBuilder.create("101825")
                .name("Song in the Dark")
                .type("Combat")
                .disciplines("ani")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ani"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ani"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("101827")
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
                        .usable((game, subject) -> game != null && subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.attachedEffects().stream().noneMatch(e ->
                                                "101827".equals(e.optionalCardId().orElse(null))
                                                        && Optional.of(subject.id()).equals(
                                                                e.optionalId(Attributes.ACTING_MINION))))
                                        .orElse(false)))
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
                        .usable((game, subject) -> game != null && subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.attachedEffects().stream().noneMatch(e ->
                                                "101827".equals(e.optionalCardId().orElse(null))
                                                        && Optional.of(subject.id()).equals(
                                                                e.optionalId(Attributes.ACTING_MINION))))
                                        .orElse(false))));

        StandardCardsCombat.add(cards, CardBuilder.create("101829")
                .name("Soul Burn")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "101829:inf",
                                        StrikeKind.SPECIAL,
                                        1,
                                        DamageType.NORMAL,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false,
                                        true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(vampireWith("tha"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "101829:sup",
                                        StrikeKind.SPECIAL,
                                        2,
                                        DamageType.NORMAL,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false,
                                        true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102340")
                .name("Soulgrinder")
                .type("Combat")
                .disciplines("pot tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102340:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102340:inf", 2, DamageType.NORMAL, false, false, false)))
                        .assignable(allOf(vampireWithAny("pot", "tha"), hasPath("Caine")))
                        .usable(inCombatRange(CombatRange.CLOSE)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102340:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102340:sup", 2, DamageType.NORMAL, false, false, true)))
                        .assignable(allOf(vampireWithAnySuperior("pot", "tha"), hasPath("Caine")))
                        .usable(inCombatRange(CombatRange.CLOSE))));

        StandardCardsCombat.add(cards, CardBuilder.create("101847")
                .name("Spirit Claws")
                .type("Action / Combat")
                .disciplines("pro spi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("pro", "spi"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireWithAllSuperior("pro", "spi"))
                        .usable(readyWithBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101851")
                .name("Spiritual Guidance")
                .type("Combat")
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Giovanni"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101852")
                .name("Spiritual Intervention")
                .type("Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("nec")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("nec"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101859")
                .name("Staredown")
                .type("Combat")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.dodgeStrikeEffect("101859:inf"))
                        .assignable(vampireWith("pre")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101859:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("101859:sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(vampireWithSuperior("pre"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101861")
                .name("Starvation of Marena")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101869")
                .name("Steely Tenacity")
                .type("Action / Combat")
                .disciplines("ani dom qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(readyWithBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101871")
                .name("Still the Mortal Flesh")
                .type("Combat")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dom"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dom"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101874")
                .name("Stone Quills")
                .type("Combat")
                .disciplines("vis tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vis"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vis"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101876")
                .name("Stonestrength")
                .type("Combat")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vis")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vis"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101882")
                .name("Street Cred")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101883")
                .name("Strength of the Bear")
                .type("Combat")
                .disciplines("spi ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ani"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("spi"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("spi"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101885")
                .name("Strike at the True Flesh")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101888")
                .name("Stunt Cycle")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101889")
                .name("Stutter-Step")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101905")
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
                        .usable(allOf(canPayBlood(1), hasOpposingMinionDamage()))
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
                                hasOpposingMinionDamage()))
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("101918")
                .name("Swoop")
                .type("Combat")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))));

        StandardCardsCombat.add(cards, CardBuilder.create("101921")
                .name("Sword of the Righteous")
                .type("Combat")
                .disciplines("val ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ani"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("val"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("val"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101923")
                .name("Sympathetic Agony")
                .type("Combat")
                .disciplines("chi for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("chi", "for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("chi", "for"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101934")
                .name("Taming the Beast")
                .type("Combat")
                .reflex()
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("abo")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("abo"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101938")
                .name("Target Hand")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101939")
                .name("Target Head")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101940")
                .name("Target Leg")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101941")
                .name("Target Retainer")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101942")
                .name("Target Vitals")
                .type("Combat")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101944")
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
    }

    private static void registerPart9(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("101945")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101950")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101960")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100164")
                .name("The Black Beast")
                .type("Combat")
                .clan("Salubri antitribu")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Salubri antitribu"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100507")
                .name("The Death of My Conscience")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("pot"), hasMinCapacity(6)))
                        .usable(canPayBlood(3)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWithSuperior("pot"), hasMinCapacity(6)))
                        .usable(canPayBlood(3))));

        StandardCardsCombat.add(cards, CardBuilder.create("101023")
                .name("The Jones")
                .type("Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ser")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ser"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101044")
                .name("The Khabar: Honor")
                .type("Combat")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Banu Haqim"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101966")
                .name("Theft of Vitae")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101966:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StandardCardsCombat.stealBloodStrikeDefinition("101966:inf", 1)))
                        .assignable(vampireWith("tha")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101966:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StandardCardsCombat.stealBloodStrikeDefinition("101966:sup", 2)))
                        .assignable(vampireWithSuperior("tha"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101970")
                .name("Thin Blood")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101976")
                .name("Thoughts Betrayed")
                .type("Combat")
                .disciplines("dom")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dom"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dom"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("101979")
                .name("Three's a Crowd")
                .type("Combat")
                .clan("Blood Brother")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Blood Brother"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101982")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101983")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101988")
                .name("Tongue of the Serpent")
                .type("Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ser")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ser"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101991")
                .name("Toreador's Bane")
                .type("Combat")
                .disciplines("mel pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pre")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("mel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("mel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101992")
                .name("Torment the Soul")
                .type("Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("nec")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("nec"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101993")
                .name("Torn Signpost")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Torn Signpost"))
                        .assignable(vampireWith("pot"))
                        .usable((game, subject) -> !StandardCardsCombat.hasPreternaturalStrength(subject)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .delta(Attributes.STRENGTH, 2, "+2 strength from Torn Signpost"))
                        .assignable(vampireWithSuperior("pot"))
                        .usable((game, subject) -> !StandardCardsCombat.hasPreternaturalStrength(subject))));

        StandardCardsCombat.add(cards, CardBuilder.create("101995")
                .name("Torrent")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("101996")
                .name("Tortured Confession")
                .type("Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102283")
                .name("Touch of Oblivion")
                .type("Combat")
                .disciplines("obl")
                .bloodCost(2)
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

        StandardCardsCombat.add(cards, CardBuilder.create("102262")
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
                        .argumentValidator(Attributes.TARGET_MINION,
                                StandardGameActions.minionTargetValidator(isReady()))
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

        StandardCardsCombat.add(cards, CardBuilder.create("102003")
                .name("Tracker's Mark")
                .type("Combat")
                .clan("Salubri antitribu")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Salubri antitribu"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102008")
                .name("Tranquility")
                .type("Combat")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dom")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dom"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102362")
                .name("Tranquility Shield")
                .type("Combat")
                .clan("Salubri")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.tranquilityShieldEffect(1))
                        .assignable(allOf(vampireWith("for"), hasClan("Salubri")))
                        .usable(allOf(canPayBlood(1), inCombatRound(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.tranquilityShieldEffect(2))
                        .assignable(allOf(vampireWithSuperior("for"), hasClan("Salubri")))
                        .usable(allOf(canPayBlood(1), inCombatRound(1)))));

        StandardCardsCombat.add(cards, CardBuilder.create("102012")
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

        StandardCardsCombat.add(cards, CardBuilder.create("102051")
                .name("Twisting the Knife")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102054")
                .name("Typhonic Beast")
                .type("Combat")
                .disciplines("pot ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ser"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("pot", "ser"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("pot", "ser"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102060")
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

        StandardCardsCombat.add(cards, CardBuilder.create("102061")
                .name("Undead Strength")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.handOrMeleeWeaponBonusStrike("102061:inf", 1, false))
                        .argument(StandardCardsCombat.optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.handOrMeleeWeaponBonusStrike("102061:sup", 2, false))
                        .argument(StandardCardsCombat.optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("102068")
                .name("Undying Tenacity")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("for"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102071")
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

        StandardCardsCombat.add(cards, CardBuilder.create("102072")
                .name("Unholy Penance")
                .type("Combat")
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pre"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pre"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102083")
                .name("Up Yours!")
                .type("Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102089")
                .name("Vampiric Speed")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102090")
                .name("Vanish from the Mind's Eye")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obf"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102091")
                .name("Vascular Explosion")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("102106")
                .name("Vengeance of Samiel")
                .type("Combat")
                .disciplines("val pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("val"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("val"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102127")
                .name("Vitae Block")
                .type("Combat")
                .disciplines("obe ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ani")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obe")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obe"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102266")
                .name("Voracious Vermin")
                .type("Combat")
                .disciplines("ani")
                .combatEffect(CombatEffectDefinition.builder("102266:burn_weapon")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .initialUses(1)
                        .strikeDefinition(StrikeDefinition.builder("102266:burn_weapon", StrikeKind.SPECIAL)
                                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    var opponent = game.getView(combat.opposingMinionId(striker.id()));
                                    var targetWeapon = opposing.optionalWeaponCardId()
                                            .flatMap(id -> opponent.attachedViews().stream()
                                                    .filter(v -> id.equals(v.id()) && v.isInPlay() && !v.isContested())
                                                    .findFirst())
                                            .or(() -> opponent.attachedViews().stream()
                                                    .filter(v -> v.isInPlay() && !v.isContested()
                                                            && v.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                                                    .findFirst());
                                    targetWeapon.ifPresent(weapon -> {
                                        weapon.set(Attributes.ATTACHED_TO, (String) null);
                                        weapon.optionalId(Attributes.OWNER)
                                                .map(ownerId -> game.view().player(ownerId))
                                                .ifPresent(owner -> weapon.set(Attributes.INDEX, owner.ashHeap().size()));
                                        weapon.moveTo(Region.ASH_HEAP);
                                        opponent.reconcile();
                                        weapon.optionalId(Attributes.OWNER)
                                                .map(ownerId -> game.view().player(ownerId))
                                                .ifPresent(PlayerView::reconcile);
                                    });
                                })
                                .build())
                        .forbidsStrike((game, combat, effect, striker, candidate) -> {
                            if (Optional.of(striker.id()).equals(effect.subjectId())
                                    && combat.strikePass() >= 1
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
                        .assignable(vampireWith("ani")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("102266:dodge_sup", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build())
                                .additionalStrikes(1)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    combat.addAdditionalStrikes(subject.id(), 1);
                                    CombatEffectView.builder(game)
                                            .combatId(combat.id())
                                            .definitionId("102266:burn_weapon")
                                            .duration(CombatEffectDuration.ROUND)
                                            .usesRemaining(1)
                                            .index(combat.nextEffectSequence())
                                            .subjectId(subject.id())
                                            .sourceCardId(effect.sourceCardId().orElse(null))
                                            .cardId("102266")
                                            .build();
                                    combat.reconcile();
                                })))
                        .assignable(vampireWithSuperior("ani"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102139")
                .name("Walk of Flame")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102139:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "102139:inf",
                                        StrikeKind.SPECIAL,
                                        1,
                                        DamageType.AGGRAVATED,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(vampireWith("tha"))
                        .usable((g, s) -> g.view().currentCombat().map(c -> c.round() > 1).orElse(false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102139:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "102139:sup",
                                        StrikeKind.SPECIAL,
                                        2,
                                        DamageType.AGGRAVATED,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(vampireWithSuperior("tha"))
                        .usable((g, s) -> g.view().currentCombat().map(c -> c.round() > 1).orElse(false))));
    }

    private static void registerPart10(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("102347")
                .name("Wall of Filth")
                .type("Combat")
                .disciplines("pro tha")
                .combatEffect(CombatEffectDefinition.builder("102347:prevent_inf")
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                        .preventionSpec(DamagePreventionSpec.builder("prevent")
                                .amount(2)
                                .allowedTypes(DamageType.NORMAL)
                                .allowedSources(
                                        DamageSourceKind.MINION,
                                        DamageSourceKind.RETAINER,
                                        DamageSourceKind.CARD)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .combatEffect(CombatEffectDefinition.builder("102347:prevent_sup")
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
                .providedGameAction(GameActionDefinitionBuilder.create("102347:burn")
                        .name("Burn Wall of Filth to prevent 2 damage")
                        .combat()
                        .assignable(isVampire())
                        .usable(allOf(
                                hasActiveCombat(),
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> game != null && subject != null
                                        && subject.attachedViews().stream()
                                                .filter(v -> v.isInPlay()
                                                        && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                                .findFirst()
                                                .map(card -> DisciplineLevel.SUPERIOR.equals(
                                                        card.optionalEnum(Attributes.EFFECT_LEVEL, DisciplineLevel.class, null))
                                                        ? hasPendingDamage().test(game, subject)
                                                        : hasPendingDamage(DamageType.NORMAL).test(game, subject))
                                                .orElse(false)))
                        .evaluate((game, actionView) -> game.view().currentCombat().ifPresent(combat ->
                                actionView.subject().ifPresent(subject ->
                                        subject.attachedViews().stream()
                                                .filter(v -> v.isInPlay()
                                                        && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                                .findFirst()
                                                .ifPresent(card -> {
                                                    boolean sup = DisciplineLevel.SUPERIOR.equals(
                                                            card.optionalEnum(Attributes.EFFECT_LEVEL, DisciplineLevel.class, null));
                                                    CombatEffectView.builder(game)
                                                            .combatId(combat.id())
                                                            .definitionId(sup ? "102347:prevent_sup" : "102347:prevent_inf")
                                                            .duration(CombatEffectDuration.ROUND)
                                                            .usesRemaining(1)
                                                            .index(combat.nextEffectSequence())
                                                            .subjectId(subject.id())
                                                            .sourceCardId(card.id())
                                                            .cardId("102347")
                                                            .build();
                                                    card.set(Attributes.ATTACHED_TO, (String) null);
                                                    card.optionalId(Attributes.OWNER)
                                                            .map(ownerId -> game.view().player(ownerId))
                                                            .ifPresent(owner -> card.set(Attributes.INDEX, owner.ashHeap().size()));
                                                    card.moveTo(Region.ASH_HEAP);
                                                    subject.reconcile();
                                                    card.optionalId(Attributes.OWNER)
                                                            .map(ownerId -> game.view().player(ownerId))
                                                            .ifPresent(PlayerView::reconcile);
                                                    combat.reconcile();
                                                })))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.wallOfFilthAttachEffect(DisciplineLevel.INFERIOR))
                        .assignable(allOf(vampireWithAny("pro", "tha"), hasPath("Caine")))
                        .usable((game, subject) -> subject != null && subject.attachedViews().stream()
                                        .noneMatch(v -> v.isInPlay()
                                                && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.wallOfFilthAttachEffect(DisciplineLevel.SUPERIOR))
                        .assignable(allOf(vampireWithAnySuperior("pro", "tha"), hasPath("Caine")))
                        .usable((game, subject) -> subject != null && subject.attachedViews().stream()
                                        .noneMatch(v -> v.isInPlay()
                                                && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))));

        StandardCardsCombat.add(cards, CardBuilder.create("102161")
                .name("Wave of Lethargy")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102163")
                .name("Weakness")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102164")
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
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102164:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(
                                notPlayedCombatCardInCombat("102164"),
                                (game, subject) -> game != null && game.view().currentCombat()
                                        .map(c -> c.round() == 1 && c.step() == CombatStep.BEFORE_RANGE)
                                        .orElse(false)))));

        StandardCardsCombat.add(cards, CardBuilder.create("102169")
                .name("Weighted Walking Stick")
                .type("Combat")
                .weapon(WeaponDefinition.builder(StrikeDefinition.builder("102169:strike", StrikeKind.WEAPON_STRIKE)
                                .allowedRanges(CombatRange.CLOSE)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE
                                            || opposing.kind() == StrikeKind.COMBAT_ENDS) {
                                        return;
                                    }
                                    int amount = Math.max(0,
                                            striker.integerValue(Attributes.STRENGTH, 0).value() + 1);
                                    if (amount > 0) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                .sourceKind(DamageSourceKind.MINION)
                                                .sourceEntityId(striker.id())
                                                .sourceCardId("102169")
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(amount)
                                                .build());
                                        if (source != null) {
                                            int remaining = Math.max(0,
                                                    source.optionalInteger(Attributes.COUNTERS, 0) - amount);
                                            source.set(Attributes.COUNTERS, remaining);
                                            if (remaining <= 0) {
                                                GameEventHandler.burnInPlayCard(game, source);
                                            }
                                        }
                                    }
                                })
                                .build())
                        .weaponType(WeaponDefinition.WeaponType.MELEE))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102169:equip")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, effect) -> effect.sourceCardId()
                                        .flatMap(cardUuid -> game.views()
                                                .filter(v -> cardUuid.equals(v.id()))
                                                .findFirst())
                                        .ifPresent(card -> effect.subject().ifPresent(subject -> {
                                            card.set(Attributes.COUNTERS, 5);
                                            card.moveTo(Region.IN_PLAY);
                                            subject.attachView(card);
                                            card.optionalId(Attributes.CONTROLLER)
                                                    .flatMap(ctrlId -> game.views()
                                                            .filter(v -> ctrlId.equals(v.id()))
                                                            .filter(PlayerView.class::isInstance)
                                                            .map(PlayerView.class::cast)
                                                            .findFirst())
                                                    .ifPresent(PlayerView::reconcile);
                                        }))))
                        .assignable(isMinion())
                        .usable(notHasAttachedCard("102169"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102171")
                .name("Well-Aimed Car")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102177")
                .name("Whistling Up the Beast")
                .type("Combat")
                .reflex()
                .frenzy()
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("abo")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("abo"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102185")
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
                        .assignable(vampireWith("tha")))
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
                                            && combat.strikePass() >= 1
                                            && candidate.kind() != StrikeKind.DODGE) {
                                        return Optional.of("Additional strike from Wind Dance must be dodge");
                                    }
                                    return Optional.empty();
                                }))
                        .assignable(vampireWithSuperior("tha"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102188")
                .name("Withering")
                .type("Combat")
                .disciplines("thn ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ani")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102190")
                .name("Wolf Claws")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102190:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES)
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

        StandardCardsCombat.add(cards, CardBuilder.create("102208")
                .name("Zip Gun")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("102373")
                .name("Chave de Bra\u00e7o")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102381")
                .name("H\u00e1lito Negro")
                .type("Combat")
                .disciplines("obl tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWithAny("obl", "tha"), hasPath("Death and the Soul")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWithAnySuperior("obl", "tha"), hasPath("Death and the Soul")))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("102385")
                .name("Meia Lua")
                .type("Combat")
                .disciplines("cel pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("cel", "pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("cel", "pot"))));
    }

}
