package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Stream;
import net.vekn.vtes.Game;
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
import net.vekn.vtes.effects.NumberRangeArgument;
import net.vekn.vtes.effects.PendingRegionChange;
import net.vekn.vtes.effects.PressGrant;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.StrikeDefinition;
import net.vekn.vtes.effects.WeaponDefinition;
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
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Registry helper for standard Combat library cards.
 */
final class StandardCardsCombat {

    private StandardCardsCombat() {
    }

    /**
     * Registers cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
        registerPart2(cards);
        registerPart3(cards);
        registerPart4(cards);
        registerPart5(cards);
        registerPart6(cards);
        registerPart7(cards);
        registerPart8(cards);
        registerPart9(cards);
        registerPart10(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100013")
                .name("Absorb the Mind")
                .type("Combat")
                .disciplines("myt dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("myt")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100020")
                .name("Acrobatics")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100021")
                .name("Adaptability")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100027")
                .name("Ahriman's Demesne")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100040")
                .name("Alpha Glint")
                .type("Combat")
                .disciplines("ani for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("ani", "for")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("ani", "for")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100043")
                .name("Amaranth")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100047")
                .name("Amria")
                .type("Combat")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100066")
                .name("Anesthetic Touch")
                .type("Combat")
                .disciplines("obe aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obe")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasClan("Salubri")))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && subject != null
                                        && !subject.isUsedInCombatRound("102349")
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                        && c.isCombatant(subject.id()))
                                                .isPresent()))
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
                        .assignable(allOf(isVampire(), hasClan("Salubri")))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && subject != null
                                        && !subject.isUsedInCombatRound("102349")
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                        && c.isCombatant(subject.id()))
                                                .isPresent()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombatRound("102349")))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("aus"), hasClan("Salubri")))
                        .usable(allOf(
                                isReady(),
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
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("aus"),
                                hasClan("Salubri")))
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

        add(cards, CardBuilder.create("100076")
                .name("Apparition")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100087")
                .name("Armor of Caine's Fury")
                .type("Combat")
                .disciplines("val pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100089")
                .name("Armor of Vitality")
                .type("Combat")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102275")
                .name("Arms of Ahriman")
                .type("Combat")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(limitedAdditionalStrikeEffect())
                        .assignable(allOf(isVampire(), hasDiscipline("obl")))
                        .usable(allOf(isReady(), canGainLimitedAdditionalStrike())))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100091")
                .name("Arms of the Abyss")
                .type("Combat")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100105")
                .name("Ashes to Ashes")
                .type("Combat")
                .disciplines("thn for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100113")
                .name("Aura Reading")
                .type("Combat")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100117")
                .name("Autonomic Mastery")
                .type("Combat")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100121")
                .name("Baal's Bloody Talons")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100123")
                .name("Backflip")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100124")
                .name("Backstab")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100125")
                .name("Backstep")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100138")
                .name("Basilisk's Touch")
                .type("Combat")
                .disciplines("myt pot")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("myt")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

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
                        .assignable(allOf(isVampire(), hasAllDisciplines("ani", "pro")))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat("100145"))))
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
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("ani", "pro")))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat("100145")))));

        add(cards, CardBuilder.create("100149")
                .name("Behind You!")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100153")
                .name("Bestial Vengeance")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasSect(Sect.LAIBON)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("ani"),
                                hasSect(Sect.LAIBON)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100180")
                .name("Blessed Blade")
                .type("Combat")
                .disciplines("val")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100183")
                .name("Blessing of Durga Syn")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100187")
                .name("Blight")
                .type("Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100190")
                .name("Blissful Agony")
                .type("Combat")
                .disciplines("val ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100192")
                .name("Blood Agony")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100201")
                .name("Blood Fury")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100201:inf", 1, DamageType.NORMAL, false, false, true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1), inCombatRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100201:sup", 2, DamageType.NORMAL, false, false, true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1), inCombatRange(CombatRange.CLOSE)))));

        add(cards, CardBuilder.create("100208")
                .name("Blood Rage")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100208:inf", 0, DamageType.NORMAL, false, false, true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), inCombatRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100208:sup", 1, DamageType.NORMAL, false, false, true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(isReady(), inCombatRange(CombatRange.CLOSE)))));

        add(cards, CardBuilder.create("100211")
                .name("Blood Sweat")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100203")
                .name("Blood of Acid")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100205")
                .name("Blood of the Cobra")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100214")
                .name("Blood to Water")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100219")
                .name("Bloodform")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(isReady())));
    }

    private static void registerPart2(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100227")
                .name("Blur")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(1)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    combat.addAdditionalStrikes(subject.id(), 1);
                                })))
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1), canGainAdditionalStrike())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(2)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    combat.addAdditionalStrikes(subject.id(), 2);
                                })))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1), canGainAdditionalStrike()))));

        add(cards, CardBuilder.create("100228")
                .name("Body Arsenal")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(2))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100231")
                .name("Body of Sun")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(4))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(4)))));

        add(cards, CardBuilder.create("100232")
                .name("Bollix")
                .type("Combat")
                .disciplines("cel pre tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pre"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100235")
                .name("Bond with the Mountain")
                .type("Combat")
                .disciplines("vis tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100237")
                .name("Bone Spur")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100238")
                .name("Bonecraft")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100241")
                .name("Botched Move")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100244")
                .name("Boxed In")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100250")
                .name("Breath of the Dragon")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100252")
                .name("Brick by Brick")
                .type("Combat")
                .disciplines("vis tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100257")
                .name("Brother's Blood")
                .type("Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasDiscipline("san"),
                                hasClan("Blood Brother")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("san"),
                                hasClan("Blood Brother")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100264")
                .name("Brute Force")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100271")
                .name("Burning Wrath")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(3))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(3)))));

        add(cards, CardBuilder.create("100273")
                .name("Burst of Sunlight")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100281")
                .name("Call the Lamprey")
                .type("Combat")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100282")
                .name("Call the Wild Hunt")
                .type("Combat")
                .disciplines("ani pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("ani", "pro")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("ani", "pro")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100290")
                .name("Canine Horde")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100301")
                .name("Carrion Crows")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onStrikeResolve((game, combat, effect) -> effect.subjectId().ifPresent(subjectId -> {
                                    if (!combat.isCombatant(subjectId)) {
                                        return;
                                    }
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(combat.opposingMinionId(subjectId))
                                            .sourceKind(DamageSourceKind.CARD)
                                            .sourceEntityId(effect.id())
                                            .sourceCardId("100301")
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(1)
                                            .build());
                                })))
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat("100301"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onStrikeResolve((game, combat, effect) -> effect.subjectId().ifPresent(subjectId -> {
                                    if (!combat.isCombatant(subjectId)) {
                                        return;
                                    }
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(combat.opposingMinionId(subjectId))
                                            .sourceKind(DamageSourceKind.CARD)
                                            .sourceEntityId(effect.id())
                                            .sourceCardId("100301")
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(2)
                                            .build());
                                })))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat("100301")))));

        add(cards, CardBuilder.create("100304")
                .name("Caseless Rounds")
                .type("Combat")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(allOf(isReady(), canPayPool(1)))));

        add(cards, CardBuilder.create("100307")
                .name("Catatonic Fear")
                .type("Combat")
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100307:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("100307:inf", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100307:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .onAttach((game, combat, effect) -> effect.set(Attributes.COMBAT_ROUND, combat.round()))
                                .strikeDefinition(StrikeDefinition.builder("100307:sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE
                                                    && combat.range() == CombatRange.CLOSE) {
                                                combat.set(Attributes.CATATONIC_FEAR_TARGET,
                                                        combat.opposingMinionId(striker.id()));
                                            }
                                        })
                                        .build())
                                .onCombatEnd((game, combat, effect) -> {
                                    if (game.view().optionalId(Attributes.QUEUED_COMBAT_PARENT_ACTION).isPresent()) {
                                        return;
                                    }
                                    if (effect.optionalInteger(Attributes.COMBAT_ROUND, -1) != combat.round()) {
                                        return;
                                    }
                                    combat.optionalId(Attributes.CATATONIC_FEAR_TARGET)
                                            .filter(game::hasView)
                                            .map(game::getView)
                                            .ifPresent(opp -> {
                                                if (opp.optionalEnum(Attributes.REGION, Region.class, null) != Region.READY) {
                                                    return;
                                                }
                                                if (isVampire().test(game, opp)) {
                                                    int blood = opp.optionalInteger(Attributes.BLOOD, 0);
                                                    if (blood > 0) {
                                                        StandardGameActions.payBlood(opp, 1);
                                                    } else {
                                                        opp.moveTo(Region.TORPOR);
                                                        opp.set(Attributes.LOCKED, true);
                                                    }
                                                } else if (isAlly().test(game, opp)) {
                                                    int nextLife = opp.optionalInteger(Attributes.LIFE, 0) - 1;
                                                    opp.set(Attributes.LIFE, Math.max(0, nextLife));
                                                    if (nextLife <= 0) {
                                                        StandardGameActions.burnPermanentToAshHeap(game, opp);
                                                    }
                                                }
                                            });
                                }))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100309")
                .name("Cauldron of Blood")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100321")
                .name("Chameleon's Colors")
                .type("Combat")
                .disciplines("spi ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("spi")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100328")
                .name("Channeling the Beast")
                .type("Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100333")
                .name("Charismatic Aura")
                .type("Combat")
                .disciplines("aus pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "pre")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "pre")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100343")
                .name("Chiram's Hold")
                .type("Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100344")
                .name("Chiropteran Marauder")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100349")
                .name("Circle")
                .type("Combat")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100356")
                .name("Claws of the Dead")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, effect) ->
                                        effect.subjectId().ifPresent(combat::upgradePendingHandDamageToAggravated)))
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100358")
                .name("Cleave")
                .type("Combat")
                .disciplines("ven")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isImbued(), hasDiscipline("ven")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100363")
                .name("Clockwerx")
                .type("Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("san")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("san")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100368")
                .name("Coagulate Blood")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100370")
                .name("Cobra Fangs")
                .type("Combat")
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100376")
                .name("Cold Aura")
                .type("Combat")
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100377")
                .name("Collapse the Arches")
                .type("Combat")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100378")
                .name("Coma")
                .type("Combat")
                .disciplines("dem")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100378:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder("100378:inf", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            var opponent = game.getView(combat.opposingMinionId(striker.id()));
                                            if (isVampire().test(game, opponent)) {
                                                combat.recordPendingRegionChange(new PendingRegionChange(
                                                        opponent.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                                            }
                                        })
                                        .build()))
                        .assignable(allOf(isVampire(), hasDiscipline("dem")))
                        .usable(allOf(isReady(), canPayBlood(3))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100378:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder("100378:sup", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            var opponent = game.getView(combat.opposingMinionId(striker.id()));
                                            if (isVampire().test(game, opponent)) {
                                                combat.recordPendingRegionChange(new PendingRegionChange(
                                                        opponent.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
                                                int stuns = opponent.optionalInteger(Attributes.STUN_COUNTERS, 0);
                                                opponent.set(Attributes.STUN_COUNTERS, stuns + 1);
                                            }
                                        })
                                        .build()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                        .usable(allOf(isReady(), canPayBlood(3)))));

        add(cards, CardBuilder.create("100389")
                .name("Compress")
                .type("Combat")
                .disciplines("thn pot")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100392")
                .name("Concealed Weapon")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100403")
                .name("Conflagration")
                .type("Combat")
                .disciplines("dai pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dai")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai")))
                        .usable(allOf(isReady(), canPayBlood(1)))));
    }

    private static void registerPart3(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100408")
                .name("Conquer the Beast")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102352")
                .name("Contraband")
                .type("Combat")
                .clan("Ravnos")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(allOf(isVampire(), hasDiscipline("obf"), hasClan("Ravnos")))
                        .usable(allOf(
                                isReady(),
                                notPlayedCombatCardInCombat("102352"),
                                (game, subject) -> hasContrabandEquipment(game, subject, false)))
                        .argument(contrabandEquipmentArgument(false))
                        .evaluate((game, actionView) -> resolveContraband(game, actionView, false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("obf"),
                                hasClan("Ravnos")))
                        .usable(allOf(
                                isReady(),
                                notPlayedCombatCardInCombat("102352"),
                                (game, subject) -> hasContrabandEquipment(game, subject, true)))
                        .argument(contrabandEquipmentArgument(true))
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .min(actionView -> 0)
                                .max(actionView -> {
                                    var subject = actionView.subject().orElse(null);
                                    var equipId = actionView.optionalId(Attributes.EQUIPMENT_CARD).orElse(null);
                                    if (subject == null || equipId == null) {
                                        return 0;
                                    }
                                    var equip = actionView.game().getView(equipId);
                                    int poolCost = equip.optionalCard()
                                            .map(c -> cardInt(c, Card.POOL_COST))
                                            .orElse(0);
                                    return Math.min(poolCost / 2, subject.optionalInteger(Attributes.BLOOD, 0));
                                })
                                .unit("blood")
                                .build())
                        .evaluate((game, actionView) -> resolveContraband(game, actionView, true))));

        add(cards, CardBuilder.create("100423")
                .name("Coordinate Attacks")
                .type("Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasDiscipline("san"),
                                hasClan("Blood Brother")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("san"),
                                hasClan("Blood Brother")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100439")
                .name("Crawling Chamber")
                .type("Combat")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100443")
                .name("Creeping Infection")
                .type("Combat")
                .disciplines("thn")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100488")
                .name("Dagon's Call")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100489")
                .name("Dam the Heart's River")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102315")
                .name("Dance with the Devil")
                .type("Combat")
                .disciplines("obf tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("obf", "tha"),
                                hasPath("Caine")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .maneuverGrant(ManeuverGrant.builder("extra_maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .bloodCost(1)
                                        .build()))
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("obf", "tha"),
                                hasPath("Caine")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100495")
                .name("Dark Steel")
                .type("Combat")
                .disciplines("obt pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("obt", "pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("obt", "pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100496")
                .name("Darkling Trickery")
                .type("Combat")
                .disciplines("myt obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("myt")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100497")
                .name("Darkness Within")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100503")
                .name("Dead Hand")
                .type("Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100504")
                .name("Dead-End Alley")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100510")
                .name("Death Seeker")
                .type("Combat")
                .clan("Salubri antitribu")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Salubri antitribu")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100508")
                .name("Death of the Drum")
                .type("Combat")
                .disciplines("mel cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("mel")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100511")
                .name("Decapitate")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100537")
                .name("Devil-Channel: Back")
                .type("Combat")
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100538")
                .name("Devil-Channel: Feet")
                .type("Combat")
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100539")
                .name("Devil-Channel: Hands")
                .type("Combat")
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100549")
                .name("Disarm")
                .type("Combat")
                .disciplines("pot")
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.STRENGTH;
                    }

                    @Override
                    public String effectLevel() {
                        return Attributes.EFFECT_LEVEL_INFERIOR;
                    }

                    @Override
                    public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                        int base = 1;
                        if (current.value() != null && !current.value().isBlank()) {
                            try {
                                base = Integer.parseInt(current.value().trim());
                            } catch (NumberFormatException ignored) {
                                // Keep default base
                            }
                        }
                        return current.alter(Integer.toString(base - 1), "-1 strength from Disarm");
                    }
                })
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.STRENGTH;
                    }

                    @Override
                    public String effectLevel() {
                        return Attributes.EFFECT_LEVEL_SUPERIOR;
                    }

                    @Override
                    public net.vekn.vtes.views.Value<String> alter(net.vekn.vtes.views.Value<String> current) {
                        int base = 1;
                        if (current.value() != null && !current.value().isBlank()) {
                            try {
                                base = Integer.parseInt(current.value().trim());
                            } catch (NumberFormatException ignored) {
                                // Keep default base
                            }
                        }
                        return current.alter(Integer.toString(base - 2), "-2 strength from Disarm");
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create("100549:burn")
                        .name("Disarm: Burn 3 Blood to Burn Disarm")
                        .use()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(3)))
                        .usable((game, provider, subject) -> provider != null
                                && subject != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject.id().equals(provider.optionalId(Attributes.ATTACHED_TO).orElse(null)))
                        .evaluate((game, av) -> av.provider().ifPresent(card -> av.subject().ifPresent(vamp -> {
                            StandardGameActions.payBlood(vamp, 3);
                            StandardGameActions.burnPermanentToAshHeap(game, card);
                            game.view().appendActionLogDetail(
                                    av.optionalId(Attributes.ACTION_LOG_ID).orElse(null),
                                    "burned 3 blood to burn Disarm");
                        }))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    var oppId = combat.opposingMinionId(subject.id());
                                    var opp = game.getView(oppId);
                                    effect.sourceCardId().map(game::getView).ifPresent(card -> {
                                        card.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
                                        card.moveTo(Region.IN_PLAY);
                                        opp.attachView(card);
                                        opp.reconcile();
                                        card.optionalId(Attributes.CONTROLLER)
                                                .map(cid -> game.view().player(cid))
                                                .ifPresent(PlayerView::reconcile);
                                    });
                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                            oppId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                })))
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(
                                isReady(),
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
                                                    boolean oppHasDisarm = opp.attachedViews().stream()
                                                            .anyMatch(v -> v.isInPlay()
                                                                    && "100549".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                                                    return moreDamage && !oppHasDisarm;
                                                })
                                                .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    var oppId = combat.opposingMinionId(subject.id());
                                    var opp = game.getView(oppId);
                                    effect.sourceCardId().map(game::getView).ifPresent(card -> {
                                        card.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
                                        card.moveTo(Region.IN_PLAY);
                                        opp.attachView(card);
                                        opp.reconcile();
                                        card.optionalId(Attributes.CONTROLLER)
                                                .map(cid -> game.view().player(cid))
                                                .ifPresent(PlayerView::reconcile);
                                    });
                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                            oppId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                })))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(
                                isReady(),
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
                                                    boolean oppHasDisarm = opp.attachedViews().stream()
                                                            .anyMatch(v -> v.isInPlay()
                                                                    && "100549".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                                                    return moreDamage && !oppHasDisarm;
                                                })
                                                .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("100553")
                .name("Disease")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100554")
                .name("Disengage")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100555")
                .name("Disguised Weapon")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100558")
                .name("Dissolution")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100563")
                .name("Diversion")
                .type("Combat")
                .disciplines("cel for tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(limitedAdditionalStrikeEffect())
                        .assignable(allOf(isVampire(), hasDiscipline("cel"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canGainLimitedAdditionalStrike())))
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
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), hasPendingDamage())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100563:tha")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(stealBloodStrikeDefinition("100563:tha", 1))
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(isVampire(), hasDiscipline("tha"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100567")
                .name("Dodge")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("100567:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100576")
                .name("Donnybrook")
                .type("Combat")
                .disciplines("obf pro ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100580")
                .name("Dragon's Breath Rounds")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100582")
                .name("Drain Essence")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100585")
                .name("Drawing Out the Beast")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100597")
                .name("Dust Up")
                .type("Combat")
                .disciplines("ani cel pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100597:ani", 1, DamageType.NORMAL, false, true, false)))
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("100597:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build())
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                        combat.addLimitedAdditionalStrike(subject.id());
                                    }
                                })))
                        .assignable(allOf(isVampire(), hasDiscipline("cel"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100597:pot", 2, DamageType.NORMAL, false)))
                        .assignable(allOf(isVampire(), hasDiscipline("pot"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100596")
                .name("Dust to Dust")
                .type("Combat")
                .disciplines("thn obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100601")
                .name("Earth Meld")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("100601:sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("100601:sce_sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .resolver((game, combat, striker, source, declared, opposing) ->
                                                striker.set(Attributes.LOCKED, false))
                                        .build()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100602")
                .name("Earth Swords")
                .type("Combat")
                .disciplines("myt pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("myt")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("myt")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100604")
                .name("Earthshock")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100624")
                .name("Eldritch Glimmer")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100625")
                .name("Elemental Stoicism")
                .type("Action / Combat")
                .disciplines("for obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasAllDisciplines("for", "obf")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("for", "obf")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("for"),
                                hasDiscipline("obf")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("for"),
                                hasDiscipline("obf")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100651")
                .name("Entombment")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100659")
                .name("Eruption of Vitae")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100674")
                .name("Expiate")
                .type("Combat")
                .disciplines("mar")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isImbued(), hasDiscipline("mar")))
                        .usable(isReady())));
    }

    private static void registerPart4(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100677")
                .name("Exuding Blood")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100679")
                .name("Eye of Unforgiving Heaven")
                .type("Combat")
                .disciplines("aus val")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "val")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "val")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100681")
                .name("Eyes of Blades")
                .type("Combat")
                .disciplines("aus cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100688")
                .name("Fade from View")
                .type("Combat")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100693")
                .name("Fake Out")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100702")
                .name("Far Fatuus")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100704")
                .name("Fast Hands")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100711")
                .name("Fear of the Void Below")
                .type("Combat")
                .disciplines("dai obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dai")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100734")
                .name("Fire in the Blood")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100738")
                .name("Fists of Death")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100741")
                .name("Flames of the Netherworld")
                .type("Combat")
                .disciplines("dai tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dai")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100744")
                .name("Flash")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Flash [cel] (Maneuver)")
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Flash [cel] (Press)")
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .name("Flash [CEL] (Maneuver + Optional Press)")
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .initialUses(-1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100748")
                .name("Flesh Bond")
                .type("Combat")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100749")
                .name("Flesh of Marble")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100750")
                .name("Fleshcraft")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100751")
                .name("Flow Within the Mountain")
                .type("Combat")
                .disciplines("vis tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100753")
                .name("Focus the Blood")
                .type("Combat")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100763")
                .name("Forearm Block")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReady()))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(),
                                (g, s) -> !StandardGameActions.isFormOfMistSuperiorUsed(g, s))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1),
                                StandardGameActions::canContinueWithFormOfMistSuperior))));

        add(cards, CardBuilder.create("100772")
                .name("Form of the Ghost")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102225")
                .name("Form of the Wolf")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Form of the Wolf"))
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat("102225"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Form of the Wolf")
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), notPlayedCombatCardInCombat("102225")))));

        add(cards, CardBuilder.create("100783")
                .name("Fractura")
                .type("Combat")
                .disciplines("str cel")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("str")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("str")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100784")
                .name("Fractured Armament")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100789")
                .name("Free Fight")
                .type("Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("san")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("san")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100814")
                .name("Gemini's Mirror")
                .type("Combat")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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
                        .usable(allOf(isReady(), hasOpposingMinionDamage()))));

        add(cards, CardBuilder.create("100836")
                .name("Glaser Rounds")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100838")
                .name("Gleam of Red Eyes")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100850")
                .name("Grasp of the Python")
                .type("Combat")
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100859")
                .name("Groaning Corpse")
                .type("Combat")
                .disciplines("thn")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100861")
                .name("Groundfighting")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100862")
                .name("Growing Fury")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100879")
                .name("Hall of Mirrors")
                .type("Combat")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100900")
                .name("Haymaker")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100907")
                .name("Heaven's Gate")
                .type("Combat")
                .disciplines("obe nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obe")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100910")
                .name("Hell-for-Leather")
                .type("Combat")
                .disciplines("ani cel obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100915")
                .name("Hexe")
                .type("Combat")
                .disciplines("str dai")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dai")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("str")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("str")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> hasPreventableCombatDamageForFortitude(game)))
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .min(actionView -> 0)
                                .max(actionView -> actionView.subject()
                                        .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .evaluate((game, actionView) -> applyHiddenStrength(game, actionView, false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> hasPreventableCombatDamageForFortitude(game)))
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .min(actionView -> 0)
                                .max(actionView -> actionView.subject()
                                        .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .evaluate((game, actionView) -> applyHiddenStrength(game, actionView, true))));

        add(cards, CardBuilder.create("100925")
                .name("High Ground")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("100934")
                .name("Horrid Form")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1)))));
    }

    private static void registerPart5(Map<String, Card> cards) {
        add(cards, CardBuilder.create("100935")
                .name("Horrid Reality")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("102227")
                .name("Hunger of Marduk")
                .type("Combat")
                .clan("Banu Haqim")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102227:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .strikeDefinition(stealBloodStrikeDefinition("102227:inf", 1)))
                        .assignable(allOf(isVampire(), hasDiscipline("tha"), hasClan("Banu Haqim")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102227:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .strikeDefinition(stealBloodStrikeDefinition("102227:sup", 2)))
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("tha"),
                                hasClan("Banu Haqim")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102329")
                .name("Hunting the Quarry")
                .type("Combat")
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
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("cel", "tha"),
                                hasPath("Caine")))
                        .usable(allOf(
                                isReady(),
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
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("cel", "tha"),
                                hasPath("Caine")))
                        .usable(allOf(
                                isReady(),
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
                        .usable(allOf(inPhase(Phase.MINION), isActivePlayer(), isReadyAndUnlocked()))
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

        add(cards, CardBuilder.create("100949")
                .name("Ignore the Searing Flames")
                .type("Combat")
                .disciplines("dai ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dai")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dai")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100954")
                .name("Illusions of the Kindred")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100958")
                .name("Immense Size")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100959")
                .name("Immortal Grapple")
                .type("Combat")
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
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), atCombatRange(CombatRange.CLOSE))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), atCombatRange(CombatRange.CLOSE)))));

        add(cards, CardBuilder.create("100962")
                .name("Imposing Phantasm")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("100963")
                .name("Imprison")
                .type("Combat")
                .disciplines("jud")
                .convictionCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isImbued(), hasDiscipline("jud")))
                        .usable(allOf(isReady(), canPayConviction(2)))));

        add(cards, CardBuilder.create("100965")
                .name("Improvised Tactics")
                .type("Combat")
                .disciplines("aus pot pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("aus"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100971")
                .name("Increased Strength")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), hasPendingDamage())))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100977")
                .name("Infection")
                .type("Combat")
                .disciplines("thn for")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("100980")
                .name("Infernal Pursuit")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100982")
                .name("Inflict")
                .type("Combat")
                .disciplines("mar")
                .convictionCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isImbued(), hasDiscipline("mar")))
                        .usable(allOf(isReady(), canPayConviction(1)))));

        add(cards, CardBuilder.create("100986")
                .name("Inner Essence")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101005")
                .name("Invoke Poison Glands")
                .type("Combat")
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101006")
                .name("Invoking the Beast")
                .type("Combat")
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101027")
                .name("Jua Vema")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101057")
                .name("King of the Mountain")
                .type("Combat")
                .disciplines("for")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("102330")
                .name("Kiss of Cathari")
                .type("Combat")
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
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("obf", "pre"),
                                hasPath("Cathari")))
                        .usable(allOf(isReady(), canPayBlood(1)))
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
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("obf", "pre"),
                                hasPath("Cathari")))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .usable(StandardGameActions.handProviderUsable())));

        add(cards, CardBuilder.create("101066")
                .name("Kraken's Kiss")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101071")
                .name("Lam Into")
                .type("Combat")
                .disciplines("for pot vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot"), hasSect(Sect.ANARCH)))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic"), hasSect(Sect.ANARCH)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101072")
                .name("Lapse")
                .type("Combat")
                .disciplines("tem pot")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tem")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101077")
                .name("Lead Fist")
                .type("Combat")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101079")
                .name("Leapfrog")
                .type("Combat")
                .disciplines("spi obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("spi")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101082")
                .name("Leathery Hide")
                .type("Combat")
                .clan("Gangrel antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Gangrel antitribu")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101096")
                .name("Lessons in the Steel")
                .type("Combat")
                .disciplines("aus for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101107")
                .name("Lightning Reflexes")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101111")
                .name("Liquefy the Mortal Coil")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101128")
                .name("Loving Agony")
                .type("Combat")
                .disciplines("val ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101131")
                .name("Lucky Blow")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101137")
                .name("Machine Blitz")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101142")
                .name("Magazine")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101160")
                .name("Manstopper Rounds")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101175")
                .name("Martyr's Resilience")
                .type("Combat")
                .disciplines("aus for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .nonCombatant()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "for")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> hasPreventableCombatDamageForFortitude(game)))
                        .evaluate((game, actionView) -> applyMartyrsResilience(game, actionView, 0)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .nonCombatant()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "for")))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> hasPreventableCombatDamageForFortitude(game)))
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
                            applyMartyrsResilience(game, actionView, burn);
                        })));

        add(cards, CardBuilder.create("101178")
                .name("Mask Empathy")
                .type("Combat")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101181")
                .name("Masque of Judas")
                .type("Combat")
                .disciplines("aus obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("aus", "obf")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("aus", "obf")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101188")
                .name("Mayaparisatya")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("chi")))
                        .usable(allOf(isReady(), canPayBlood(2)))));
    }

    private static void registerPart6(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101196")
                .name("Meld with the Land")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101202")
                .name("Mercury's Arrow")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101203")
                .name("Mercy for Seth")
                .type("Combat")
                .disciplines("nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101204")
                .name("Mercy for the Weak")
                .type("Combat")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101209")
                .name("Mighty Grapple")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101235")
                .name("Molotov Cocktail")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasAllDisciplines("dom", "pro")))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null && !subject.isUsedInCombatRound("102253")))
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
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("dom", "pro")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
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
                        .usable(isReady())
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
                        .usable(isReady())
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
                        .usable(isReady())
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
                .disciplines("obl tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(morbidityEffect(false))
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("obl", "tha"),
                                hasPath("Death and the Soul")))
                        .usable(allOf(
                                isReady(),
                                opposingCombatantIsVampire(),
                                notPlayedMorbidityThisRound())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(morbidityEffect(true)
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
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("obl", "tha"),
                                hasPath("Death and the Soul")))
                        .usable(allOf(
                                isReady(),
                                opposingCombatantIsVampire(),
                                notPlayedMorbidityThisRound()))));

        add(cards, CardBuilder.create("101244")
                .name("Morphean Blow")
                .type("Combat")
                .disciplines("val cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101246")
                .name("Movement of the Mind")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101251")
                .name("Mummify")
                .type("Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(3),
                                inCombatRound(1),
                                notPlayedCombatCardInCombat("101262"))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(3),
                                inCombatRound(1),
                                notPlayedCombatCardInCombat("101262")))));

        add(cards, CardBuilder.create("101268")
                .name("Necrosis")
                .type("Combat")
                .disciplines("thn pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101269")
                .name("Neebi")
                .type("Combat")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSect(Sect.LAIBON)))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101288")
                .name("Nimble Feet")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(allOf(isReady(), canPayBlood(1), atCombatRange(CombatRange.LONG))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101292:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder("101292:sup", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101302")
                .name("Nosferatu Putrescence")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101314")
                .name("Octopod")
                .type("Combat")
                .disciplines("san")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasDiscipline("san"),
                                hasClan("Blood Brother")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("san"),
                                hasClan("Blood Brother")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101319")
                .name("Olid Loa")
                .type("Combat")
                .clan("Samedi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Samedi")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101323")
                .name("Open Grate")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101330")
                .name("Orgy of Blood")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101334")
                .name("Oubliette")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101338")
                .name("Outside the Hourglass")
                .type("Combat")
                .disciplines("tem obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tem")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tem")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101342")
                .name("Pack Alpha")
                .type("Combat")
                .disciplines("ani")
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable((game, subject) -> isReady().test(game, subject)
                                && notPlayedPackAlphaThisRound(game, subject)
                                && !Boolean.parseBoolean(subject.get(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS))
                                && !eligiblePackAlphaHandRetainers(game, subject).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> eligiblePackAlphaHandRetainers(av.game(), s))
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, actionView) -> resolvePackAlphaInferior(game, actionView)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable((game, subject) -> isReady().test(game, subject)
                                && notPlayedPackAlphaThisRound(game, subject)
                                && notHasAttachedCard("101342").test(game, subject)
                                && !attachedAnimalRetainers(subject).isEmpty())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(StandardCardsCombat::attachedAnimalRetainers)
                                        .orElse(List.of()))
                                .build())
                        .evaluate((game, actionView) -> resolvePackAlphaSuperior(game, actionView))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("obl")))
                        .usable(allOf(isReady(), canPayBlood(1))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                        .usable(allOf(isReady(), canPayBlood(1))))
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

        add(cards, CardBuilder.create("101395")
                .name("Personal Scourge")
                .type("Combat")
                .disciplines("dem")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dem")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dem")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101426")
                .name("Pounce")
                .type("Combat")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101482")
                .name("Preternatural Evasion")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101485")
                .name("Primal Instincts")
                .type("Combat")
                .disciplines("aus")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101493")
                .name("Projectile")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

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
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) ->
                                        StandardGameActions.queueNextCombatFromEndOfCombat(game, combat)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), StandardGameActions::canQueueCombatAtEndOfCombat))));

        add(cards, CardBuilder.create("101508")
                .name("Psychic Assault")
                .type("Combat")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(isReady())));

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
                                inPhase(Phase.MINION),
                                inWindow(GameWindow.MINION_PHASE_ACTION),
                                isActivePlayer(),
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
                                isReady(),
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

        add(cards, CardBuilder.create("101518")
                .name("Punish")
                .type("Action / Combat")
                .disciplines("red")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isMinion(), hasDiscipline("red")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("red")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101523")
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
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(limitedAdditionalStrikeEffect())
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canGainLimitedAdditionalStrike()))));

        add(cards, CardBuilder.create("101524")
                .name("Pushing the Limit")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101525")
                .name("Putrefaction")
                .type("Combat")
                .disciplines("thn pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101528")
                .name("Quick Exit")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101529")
                .name("Quick Jab")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101530")
                .name("Quick Meld")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(isReady())));
    }

    private static void registerPart7(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101532")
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
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canGainAdditionalStrike(),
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(),
                                (g, s) -> !StandardGameActions.isQuicknessUsedThisRound(g, s)))));

        add(cards, CardBuilder.create("102336")
                .name("Rage of Apedemak")
                .type("Combat")
                .disciplines("ani pot")
                .frenzy()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(rageOfApedemakEffect(1))
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("ani", "pot"),
                                hasPath("Caine")))
                        .usable(allOf(
                                isReady(),
                                notPlayedCombatCardInCombat("102336"),
                                notFrenzyBlockedInCombat())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(rageOfApedemakEffect(2))
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("ani", "pot"),
                                hasPath("Caine")))
                        .usable(allOf(
                                isReady(),
                                notPlayedCombatCardInCombat("102336"),
                                notFrenzyBlockedInCombat()))));

        add(cards, CardBuilder.create("101538")
                .name("Raking Talons")
                .type("Combat")
                .clan("Gargoyle")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Gargoyle")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101544")
                .name("Rapid Thought")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101558")
                .name("Read Intentions")
                .type("Combat")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101561")
                .name("Reality Mirror")
                .type("Combat")
                .clan("Malkavian antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Malkavian antitribu")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101588")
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
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(
                                isReady(),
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                hasOpposingMinionDamage(),
                                notPlayedCombatCardInCombat("101588")))));

        add(cards, CardBuilder.create("101594")
                .name("Relentless Pursuit")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()))
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) -> {
                                    effectView.subject().ifPresent(s -> StandardGameActions.payBlood(s, 1));
                                    combat.startNewRoundFromEndOfCombat();
                                }))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(1),
                                StandardGameActions::canStartNewRoundAtEndOfCombat))));

        add(cards, CardBuilder.create("101608")
                .name("Resilience")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101626")
                .name("Revelation of Wrath")
                .type("Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101635")
                .name("Righteous Aura")
                .type("Combat")
                .clan("Salubri antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Salubri antitribu")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101636")
                .name("Rigor Mortis")
                .type("Combat")
                .disciplines("thn pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101637")
                .name("Riposte")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101646")
                .name("Rockheart")
                .type("Combat")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101648")
                .name("Roll")
                .type("Combat")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101649")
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
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), hasPendingDamage())))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), hasOpposingMinionDamage()))));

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
                                        "102215:inf", 2, DamageType.NORMAL, false, false, true)))
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), inCombatRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102215:sup", 3, DamageType.NORMAL, false, false, true)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), inCombatRange(CombatRange.CLOSE)))));

        add(cards, CardBuilder.create("101669")
                .name("Sacrament of Carnage")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101678")
                .name("Sanguinary Wind")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101679")
                .name("Sanguine Entrapment")
                .type("Combat")
                .disciplines("cel qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("cel", "qui")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("cel", "qui")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101684")
                .name("Save Face")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())));

        add(cards, CardBuilder.create("101689")
                .name("Scattershot")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101693")
                .name("Scorpion Sting")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101694")
                .name("Scorpion's Touch")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101696")
                .name("Scourge of Alecto")
                .type("Combat")
                .disciplines("cel pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("cel", "pre")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("cel", "pre")))
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("pro"), hasClan("Tzimisce")))
                        .usable(isReady())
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
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("pro"),
                                hasClan("Tzimisce")))
                        .usable(isReady())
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
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked()))
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && provider.attachedTo().isPresent())));

        add(cards, CardBuilder.create("101714")
                .name("Selective Silence")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101727")
                .name("Serpent's Numbing Kiss")
                .type("Combat")
                .disciplines("pre ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("pre", "ser")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pre", "ser")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101735")
                .name("Shadow Body")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101738")
                .name("Shadow Feint")
                .type("Combat")
                .disciplines("cel obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("cel", "obf")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("cel", "obf")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101742")
                .name("Shadow Parasite")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102305")
                .name("Shadow Shift")
                .type("Combat")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(limitedAdditionalStrikeEffect())
                        .assignable(allOf(isVampire(), hasDiscipline("obl")))
                        .usable(allOf(isReady(), canGainLimitedAdditionalStrike())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101744")
                .name("Shadow Step")
                .type("Combat")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101745")
                .name("Shadow Strike")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obt")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101741")
                .name("Shadow of the Wolf")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101756")
                .name("Shared Strength")
                .type("Combat")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101760")
                .name("Shattering Blow")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101770")
                .name("Shotgun Ritual")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101771")
                .name("Shoulder Drop")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));
    }

    private static void registerPart8(Map<String, Card> cards) {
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
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(limitedAdditionalStrikeEffect())
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canGainLimitedAdditionalStrike()))));

        add(cards, CardBuilder.create("101779")
                .name("Sideslip")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101782")
                .name("Silence of Death")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101795")
                .name("Skin Trap")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101790")
                .name("Skin of Night")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101791")
                .name("Skin of Rock")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101792")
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
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(1), hasPendingDamage())))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(1), hasPendingDamage()))));

        add(cards, CardBuilder.create("101793")
                .name("Skin of the Adder")
                .type("Combat")
                .disciplines("ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101812")
                .name("Smite")
                .type("Combat")
                .disciplines("ven")
                .convictionCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isImbued(), hasDiscipline("ven")))
                        .usable(allOf(isReady(), canPayConviction(3)))));

        add(cards, CardBuilder.create("101817")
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
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), hasPendingDamage(DamageType.NORMAL))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), hasPendingDamage(DamageType.NORMAL)))));

        add(cards, CardBuilder.create("101825")
                .name("Song in the Dark")
                .type("Combat")
                .disciplines("ani")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101827")
                .name("Song of Serenity")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(isReady())));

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
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "101829:inf",
                                        StrikeKind.SPECIAL,
                                        1,
                                        DamageType.NORMAL,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false,
                                        true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102340")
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
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("pot", "tha"),
                                hasPath("Caine")))
                        .usable(allOf(isReady(), inCombatRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102340:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "102340:sup", 2, DamageType.NORMAL, false, false, true)))
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("pot", "tha"),
                                hasPath("Caine")))
                        .usable(allOf(isReady(), inCombatRange(CombatRange.CLOSE)))));

        add(cards, CardBuilder.create("101847")
                .name("Spirit Claws")
                .type("Action / Combat")
                .disciplines("pro spi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("pro", "spi")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pro", "spi")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101851")
                .name("Spiritual Guidance")
                .type("Combat")
                .clan("Giovanni")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Giovanni")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101852")
                .name("Spiritual Intervention")
                .type("Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101859")
                .name("Staredown")
                .type("Combat")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101861")
                .name("Starvation of Marena")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vic")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101869")
                .name("Steely Tenacity")
                .type("Action / Combat")
                .disciplines("ani dom qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("dom"), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(isVampire(), hasDiscipline("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101871")
                .name("Still the Mortal Flesh")
                .type("Combat")
                .disciplines("dom")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101874")
                .name("Stone Quills")
                .type("Combat")
                .disciplines("vis tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101876")
                .name("Stonestrength")
                .type("Combat")
                .disciplines("vis tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("vis")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("vis")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101882")
                .name("Street Cred")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101883")
                .name("Strength of the Bear")
                .type("Combat")
                .disciplines("spi ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("spi")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("spi")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101885")
                .name("Strike at the True Flesh")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101888")
                .name("Stunt Cycle")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101889")
                .name("Stutter-Step")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101905")
                .name("Superior Mettle")
                .type("Combat")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101918")
                .name("Swoop")
                .type("Combat")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101921")
                .name("Sword of the Righteous")
                .type("Combat")
                .disciplines("val ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101923")
                .name("Sympathetic Agony")
                .type("Combat")
                .disciplines("chi for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("chi", "for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("chi", "for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101934")
                .name("Taming the Beast")
                .type("Combat")
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101938")
                .name("Target Hand")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101939")
                .name("Target Head")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101940")
                .name("Target Leg")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101941")
                .name("Target Retainer")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("101942")
                .name("Target Vitals")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101942:aim")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1))
                        .assignable(isMinion())
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> game != null && subject != null
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.CHOOSE_STRIKES
                                                        && c.isCombatant(subject.id())
                                                        && c.declaredStrike(subject.id()).isEmpty()
                                                        && !subject.isUsedInCombatRound("aim_pass_" + c.strikePass()))
                                                .isPresent()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(subject -> game.view().currentCombat()
                                .ifPresent(c -> subject.markUsedInCombatRound("aim_pass_" + c.strikePass()))))));

        add(cards, CardBuilder.create("101944")
                .name("Taste of Death")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));
    }

    private static void registerPart9(Map<String, Card> cards) {
        add(cards, CardBuilder.create("101945")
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
                        .usable(allOf(isVampire(), notLeavingReadyRegion(), opposingMinionLostBloodToDamageThisRound()))));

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
                        .assignable(allOf(isVampire(), hasDiscipline("aus")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_COMBAT)
                                .initialUses(1)
                                .onAttach((game, combat, effectView) -> combat.startNewRoundFromEndOfCombat()))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("aus")))
                        .usable(allOf(isReady(), canPayBlood(1),
                                StandardGameActions::canStartNewRoundAtEndOfCombat))));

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
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .ifPresent(casterId -> effect.set(
                                                Attributes.SUBJECT, combat.opposingMinionId(casterId)))))
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(allOf(
                                isReady(),
                                canPayBlood(1),
                                (game, subject) -> subject != null && !subject.isUsedInCombat("101960:sup")))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombat("101960:sup")))));

        add(cards, CardBuilder.create("100164")
                .name("The Black Beast")
                .type("Combat")
                .clan("Salubri antitribu")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Salubri antitribu")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("100507")
                .name("The Death of My Conscience")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(3)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot"), hasMinCapacity(6)))
                        .usable(allOf(isReady(), canPayBlood(3))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("pot"),
                                hasMinCapacity(6)))
                        .usable(allOf(isReady(), canPayBlood(3)))));

        add(cards, CardBuilder.create("101023")
                .name("The Jones")
                .type("Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101044")
                .name("The Khabar: Honor")
                .type("Combat")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Banu Haqim")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101966")
                .name("Theft of Vitae")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101966:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(stealBloodStrikeDefinition("101966:inf", 1)))
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("101966:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(stealBloodStrikeDefinition("101966:sup", 2)))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101970")
                .name("Thin Blood")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101976")
                .name("Thoughts Betrayed")
                .type("Combat")
                .disciplines("dom")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101979")
                .name("Three's a Crowd")
                .type("Combat")
                .clan("Blood Brother")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Blood Brother")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("101982")
                .name("Thrown Gate")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101983")
                .name("Thrown Sewer Lid")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101988")
                .name("Tongue of the Serpent")
                .type("Combat")
                .disciplines("ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ser")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101991")
                .name("Toreador's Bane")
                .type("Combat")
                .disciplines("mel pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("mel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("mel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101992")
                .name("Torment the Soul")
                .type("Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("nec")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("nec")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("101993")
                .name("Torn Signpost")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .delta(Attributes.STRENGTH, 1, "+1 strength from Torn Signpost"))
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), (game, subject) -> !hasPreternaturalStrength(subject))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .delta(Attributes.STRENGTH, 2, "+2 strength from Torn Signpost"))
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), (game, subject) -> !hasPreternaturalStrength(subject)))));

        add(cards, CardBuilder.create("101995")
                .name("Torrent")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("101996")
                .name("Tortured Confession")
                .type("Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102283")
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
                        .assignable(allOf(isVampire(), hasDiscipline("obl")))
                        .usable(allOf(isReady(), canPayBlood(2))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obl")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("102262")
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
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasClan("Salubri")))
                        .usable(allOf(inPhase(Phase.MINION), isReadyAndUnlocked(), canPayBlood(1))))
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
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasClan("Salubri")))
                        .usable(allOf(isReady(), canPayBlood(1), hasOpposingMinionDamage())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .nonCombatant()
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("for"),
                                hasClan("Salubri")))
                        .usable(allOf(
                                isReady(),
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

        add(cards, CardBuilder.create("102003")
                .name("Tracker's Mark")
                .type("Combat")
                .clan("Salubri antitribu")
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasClan("Salubri antitribu")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102008")
                .name("Tranquility")
                .type("Combat")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("dom")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("dom")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102362")
                .name("Tranquility Shield")
                .type("Combat")
                .clan("Salubri")
                .disciplines("for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(tranquilityShieldEffect(1))
                        .assignable(allOf(isVampire(), hasDiscipline("for"), hasClan("Salubri")))
                        .usable(allOf(isReady(), canPayBlood(1), inCombatRound(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(tranquilityShieldEffect(2))
                        .assignable(allOf(
                                isVampire(),
                                hasSuperiorDiscipline("for"),
                                hasClan("Salubri")))
                        .usable(allOf(isReady(), canPayBlood(1), inCombatRound(1)))));

        add(cards, CardBuilder.create("102012")
                .name("Trap")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("102051")
                .name("Twisting the Knife")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102054")
                .name("Typhonic Beast")
                .type("Combat")
                .disciplines("pot ser")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ser")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("pot", "ser")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("pot", "ser")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102060")
                .name("Undead Persistence")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102061")
                .name("Undead Strength")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102068")
                .name("Undying Tenacity")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102071")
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
                        .assignable(allOf(isVampire(), hasDiscipline("for")))
                        .usable(allOf(isReady(), hasPendingDamage())))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("for")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102072")
                .name("Unholy Penance")
                .type("Combat")
                .disciplines("pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pre")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102083")
                .name("Up Yours!")
                .type("Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102089")
                .name("Vampiric Speed")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("cel")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102090")
                .name("Vanish from the Mind's Eye")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obf")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obf")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102091")
                .name("Vascular Explosion")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(2)))));

        add(cards, CardBuilder.create("102106")
                .name("Vengeance of Samiel")
                .type("Combat")
                .disciplines("val pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("val")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102127")
                .name("Vitae Block")
                .type("Combat")
                .disciplines("obe ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("obe")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("obe")))
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("ani")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102139")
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
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(allOf(
                                isReady(),
                                (g, s) -> g.view().currentCombat().map(c -> c.round() > 1).orElse(false))))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(allOf(
                                isReady(),
                                (g, s) -> g.view().currentCombat().map(c -> c.round() > 1).orElse(false)))));
    }

    private static void registerPart10(Map<String, Card> cards) {
        add(cards, CardBuilder.create("102347")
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
                                isReady(),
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
                        .combat(wallOfFilthAttachEffect(DisciplineLevel.INFERIOR))
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("pro", "tha"),
                                hasPath("Caine")))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null && subject.attachedViews().stream()
                                        .noneMatch(v -> v.isInPlay()
                                                && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null))))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(wallOfFilthAttachEffect(DisciplineLevel.SUPERIOR))
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("pro", "tha"),
                                hasPath("Caine")))
                        .usable(allOf(
                                isReady(),
                                (game, subject) -> subject != null && subject.attachedViews().stream()
                                        .noneMatch(v -> v.isInPlay()
                                                && "102347".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))))));

        add(cards, CardBuilder.create("102161")
                .name("Wave of Lethargy")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102163")
                .name("Weakness")
                .type("Combat")
                .disciplines("qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("qui")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102164")
                .name("Weather Control")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102169")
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
                        .usable(allOf(isReady(), notHasAttachedCard("102169")))));

        add(cards, CardBuilder.create("102171")
                .name("Well-Aimed Car")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102177")
                .name("Whistling Up the Beast")
                .type("Combat")
                .disciplines("abo")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("abo")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("abo")))
                        .usable(isReady())));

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
                        .assignable(allOf(isVampire(), hasDiscipline("tha")))
                        .usable(isReady()))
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
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("tha")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102188")
                .name("Withering")
                .type("Combat")
                .disciplines("thn ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("ani")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("thn")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("thn")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102190")
                .name("Wolf Claws")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pro")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102208")
                .name("Zip Gun")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(isReady())));

        add(cards, CardBuilder.create("102373")
                .name("Chave de Bra\u00e7o")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasDiscipline("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasSuperiorDiscipline("pot")))
                        .usable(isReady())));

        add(cards, CardBuilder.create("102381")
                .name("H\u00e1lito Negro")
                .type("Combat")
                .disciplines("obl tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasAnyDiscipline("obl", "tha"),
                                hasPath("Death and the Soul")))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(
                                isVampire(),
                                hasAnySuperiorDiscipline("obl", "tha"),
                                hasPath("Death and the Soul")))
                        .usable(allOf(isReady(), canPayBlood(1)))));

        add(cards, CardBuilder.create("102385")
                .name("Meia Lua")
                .type("Combat")
                .disciplines("cel pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllDisciplines("cel", "pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isVampire(), hasAllSuperiorDisciplines("cel", "pot")))
                        .usable(isReady())));
    }

    private static CombatEffectDefinition.Builder rageOfApedemakEffect(int bonus) {
        return CombatEffectDefinition.builder()
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.HAND_STRIKE_DAMAGE_BONUS, bonus, "Rage of Apedemak")
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                    var controller = game.view().player(subject.controllerId());
                    controller.set(Attributes.HAND_SIZE, controller.handSize() + 1);
                }))
                .onCombatEnd((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                    var controller = game.view().player(subject.controllerId());
                    controller.set(Attributes.HAND_SIZE, Math.max(0, controller.handSize() - 1));
                }));
    }

    private static CombatEffectDefinition.Builder tranquilityShieldEffect(int preventAmount) {
        return CombatEffectDefinition.builder()
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .preventionSpec(DamagePreventionSpec.builder("prevent")
                        .amount(preventAmount)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(
                                DamageSourceKind.MINION,
                                DamageSourceKind.RETAINER,
                                DamageSourceKind.CARD)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                    combat.blockFrenzyForMinion(subject.id());
                    combat.cancelFrenzyEffectsOn(subject.id());
                }));
    }

    private static CombatEffectDefinition.Builder wallOfFilthAttachEffect(DisciplineLevel level) {
        return CombatEffectDefinition.builder()
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject ->
                        effect.sourceCardId().map(game::getView).ifPresent(card -> {
                            card.set(Attributes.EFFECT_LEVEL, level.name());
                            card.moveTo(Region.IN_PLAY);
                            subject.attachView(card);
                            subject.reconcile();
                            card.optionalId(Attributes.CONTROLLER)
                                    .map(cid -> game.view().player(cid))
                                    .ifPresent(PlayerView::reconcile);
                        })));
    }

    private static java.util.function.BiPredicate<net.vekn.vtes.Game, net.vekn.vtes.views.View> notPlayedMorbidityThisRound() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                        .map(combat -> !combat.hasRoundUsedAction("102332:" + subject.id()))
                        .orElse(false);
    }

    private static CombatEffectDefinition.Builder morbidityEffect(boolean superior) {
        String id = superior ? "102332:sup" : "102332:inf";
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                    combat.markRoundUsedAction("102332:" + subject.id());
                    var oppId = combat.opposingMinionId(subject.id());
                    var opp = game.getView(oppId);
                    int moved = Math.min(2, opp.optionalInteger(Attributes.BLOOD, 0));
                    if (moved > 0) {
                        StandardGameActions.payBlood(opp, moved);
                    }
                    effect.sourceCardId().map(game::getView).ifPresent(card -> {
                        card.set(Attributes.BLOOD, moved);
                        card.moveTo(Region.IN_PLAY);
                        card.optionalId(Attributes.CONTROLLER)
                                .map(cid -> game.view().player(cid))
                                .ifPresent(PlayerView::reconcile);
                    });
                }))
                .onCombatEnd((game, combat, effect) -> effect.subject().ifPresent(subject ->
                        effect.sourceCardId().map(game::getView).ifPresent(card -> {
                            int stored = card.optionalInteger(Attributes.BLOOD, 0);
                            if (stored > 0) {
                                var opp = game.getView(combat.opposingMinionId(subject.id()));
                                StandardGameActions.gainBloodCapped(opp, stored);
                                card.set(Attributes.BLOOD, 0);
                            }
                            if (card.isInPlay()) {
                                card.optionalId(Attributes.OWNER)
                                        .map(ownerId -> game.view().player(ownerId))
                                        .ifPresent(owner -> card.set(Attributes.INDEX, owner.ashHeap().size()));
                                card.moveTo(Region.ASH_HEAP);
                                card.optionalId(Attributes.OWNER)
                                        .map(ownerId -> game.view().player(ownerId))
                                        .ifPresent(PlayerView::reconcile);
                            }
                        })));
    }

    private static boolean hasPreventableCombatDamageForFortitude(net.vekn.vtes.Game game) {
        return game != null && game.view().currentCombat()
                .map(combat -> combat.pendingDamagePackets().stream()
                        .anyMatch(p -> p.remaining() > 0 && !p.fortitudeUnpreventable()))
                .orElse(false);
    }

    private static void applyMartyrsResilience(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.GameActionView actionView,
            int bonusBurn) {
        game.view().currentCombat().ifPresent(combat ->
                combat.pendingDamagePackets().stream()
                        .filter(p -> p.remaining() > 0 && !p.fortitudeUnpreventable())
                        .findFirst()
                        .ifPresent(p -> combat.applyExternalPrevention(p.packetId(), 1 + bonusBurn)));
    }

    private static void applyHiddenStrength(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.GameActionView actionView,
            boolean superior) {
        int burn = actionView.optionalInteger(Attributes.BLOOD_TO_BURN, 0);
        if (burn > 0) {
            actionView.subject().ifPresent(s -> StandardGameActions.payBlood(s, burn));
        }
        game.view().currentCombat().ifPresent(combat -> {
            combat.pendingDamagePackets().stream()
                    .filter(p -> p.remaining() > 0 && !p.fortitudeUnpreventable())
                    .findFirst()
                    .ifPresent(p -> combat.applyExternalPrevention(p.packetId(), 1 + burn));
            if (superior && actionView.subjectId().isPresent()) {
                net.vekn.vtes.views.CombatEffectView.builder(game)
                        .combatId(combat.id())
                        .definitionId("100918:press")
                        .duration(CombatEffectDuration.ROUND)
                        .usesRemaining(1)
                        .index(combat.nextEffectSequence())
                        .subjectId(actionView.subjectId().get())
                        .cardId("100918")
                        .build();
                combat.reconcile();
            }
        });
    }

    private static boolean hasPreternaturalStrength(net.vekn.vtes.views.View subject) {
        return subject != null && subject.attachedViews().stream()
                .anyMatch(v -> v.isInPlay()
                        && !v.isContested()
                        && "101483".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static int cardInt(Card card, String attr) {
        String raw = card.get(attr);
        if (raw == null || raw.isBlank()) {
            return 0;
        }
        return Integer.parseInt(raw.trim());
    }

    private static boolean isEligibleContrabandEquipment(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.View subject,
            net.vekn.vtes.views.View cardView,
            boolean superior) {
        if (game == null || subject == null || cardView == null || cardView.optionalCard().isEmpty()) {
            return false;
        }
        Card card = cardView.card();
        if (!"Equipment".equals(card.get(Card.TYPE)) || card.isUnique()) {
            return false;
        }
        int poolCost = cardInt(card, Card.POOL_COST);
        int bloodCost = cardInt(card, Card.BLOOD_COST);
        var controller = game.view().player(subject.controllerId());
        int maxBloodSub = superior ? Math.min(poolCost / 2, subject.optionalInteger(Attributes.BLOOD, 0)) : 0;
        int minPoolNeeded = Math.max(0, poolCost - maxBloodSub);
        return controller.pool() >= minPoolNeeded
                && subject.optionalInteger(Attributes.BLOOD, 0) >= bloodCost + (poolCost > controller.pool() ? poolCost - controller.pool() : 0);
    }

    private static boolean hasContrabandEquipment(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.View subject,
            boolean superior) {
        if (game == null || subject == null) {
            return false;
        }
        var controller = game.view().player(subject.controllerId());
        return controller.hand().stream()
                .anyMatch(card -> isEligibleContrabandEquipment(game, subject, card, superior));
    }

    private static EntityChoiceArgument contrabandEquipmentArgument(boolean superior) {
        return EntityChoiceArgument.builder(Attributes.EQUIPMENT_CARD)
                .entityTypes(EntityType.CARD)
                .candidates(actionView -> actionView.subject()
                        .map(subject -> actionView.game().view().player(subject.controllerId()).hand().stream()
                                .filter(c -> isEligibleContrabandEquipment(actionView.game(), subject, c, superior))
                                .map(net.vekn.vtes.views.View::id)
                                .toList())
                        .orElse(java.util.List.of()))
                .build();
    }

    private static void resolveContraband(
            net.vekn.vtes.Game game,
            net.vekn.vtes.views.GameActionView actionView,
            boolean superior) {
        var subject = actionView.subject().orElse(null);
        var equipId = actionView.optionalId(Attributes.EQUIPMENT_CARD).orElse(null);
        if (subject == null || equipId == null) {
            return;
        }
        var equip = game.getView(equipId);
        Card equipCard = equip.optionalCard().orElse(null);
        if (equipCard == null) {
            return;
        }
        int poolCost = cardInt(equipCard, Card.POOL_COST);
        int bloodCost = cardInt(equipCard, Card.BLOOD_COST);
        int bloodSub = superior ? Math.min(poolCost / 2, actionView.optionalInteger(Attributes.BLOOD_TO_BURN, 0)) : 0;
        int finalPoolCost = Math.max(0, poolCost - bloodSub);
        int finalBloodCost = bloodCost + bloodSub;
        var controller = game.view().player(subject.controllerId());
        if (finalPoolCost > 0) {
            controller.set(Attributes.POOL, controller.pool() - finalPoolCost);
        }
        if (finalBloodCost > 0) {
            StandardGameActions.payBlood(subject, finalBloodCost);
        }
        equip.moveTo(Region.IN_PLAY);
        subject.attachView(equip);
        subject.reconcile();
        controller.reconcile();
    }

    private static void suppressOpposingWeaponDamage(
            net.vekn.vtes.Game game,
            CombatView combat,
            CombatEffectView effect) {
        effect.subject().ifPresent(subject -> {
            var opponentId = combat.opposingMinionId(subject.id());
            var opponent = game.getView(opponentId);
            if (isVampire().test(game, opponent)) {
                combat.suppressWeaponDamageThisRound(opponentId);
            }
        });
    }

    private static boolean notPlayedPackAlphaThisRound(Game game, View subject) {
        return game != null && subject != null
                && game.view().currentCombat().isPresent()
                && !subject.isUsedInCombatRound("101348");
    }

    private static void markPackAlphaUsedThisRound(Game game, View subject) {
        if (subject != null) {
            subject.markUsedInCombatRound("101348");
        }
    }

    private static boolean isAnimalRetainerCard(View cardView) {
        return cardView != null && cardView.optionalCard()
                .map(c -> "Retainer".equals(c.get(Card.TYPE)) && "Animal".equals(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    private static List<UUID> eligiblePackAlphaHandRetainers(Game game, View subject) {
        if (game == null || subject == null) {
            return List.of();
        }
        PlayerView controller = game.view().player(subject.controllerId());
        return controller.hand().stream()
                .filter(cardView -> isEligiblePackAlphaHandRetainer(game, subject, controller, cardView))
                .map(View::id)
                .toList();
    }

    private static boolean isEligiblePackAlphaHandRetainer(
            Game game, View subject, PlayerView controller, View cardView) {
        if (!isAnimalRetainerCard(cardView)) {
            return false;
        }
        Card card = cardView.card();
        if (card.isUnique() && game.views()
                .anyMatch(v -> v.isInPlay() && card.id().equals(v.optionalString(Attributes.CARD_ID).orElse(null)))) {
            return false;
        }
        int poolCost = cardInt(card, Card.POOL_COST);
        int bloodCost = cardInt(card, Card.BLOOD_COST);
        if (controller.pool() < poolCost || subject.optionalInteger(Attributes.BLOOD, 0) < bloodCost) {
            return false;
        }
        if (game.gameActionDefinitions() != null) {
            List<net.vekn.vtes.effects.GameActionDefinition> defs = Stream.of(
                            card.id(), card.id() + "_1", card.id() + "_2")
                    .map(id -> game.gameActionDefinitions().findById(id))
                    .flatMap(Optional::stream)
                    .filter(ga -> ga.type() == GameActionType.ACTION)
                    .toList();
            if (!defs.isEmpty() && defs.stream().noneMatch(ga -> ga.isAssignable(game, subject))) {
                return false;
            }
        }
        return true;
    }

    private static List<UUID> attachedAnimalRetainers(View subject) {
        if (subject == null) {
            return List.of();
        }
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && isAnimalRetainerCard(v))
                .map(View::id)
                .toList();
    }

    private static void resolvePackAlphaInferior(Game game, net.vekn.vtes.views.GameActionView actionView) {
        View subject = actionView.subject().orElse(null);
        UUID targetCardId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (subject == null || targetCardId == null) {
            return;
        }
        markPackAlphaUsedThisRound(game, subject);
        View retainer = game.getView(targetCardId);
        Card card = retainer.optionalCard().orElse(null);
        if (card == null) {
            return;
        }
        int poolCost = cardInt(card, Card.POOL_COST);
        int bloodCost = cardInt(card, Card.BLOOD_COST);
        PlayerView controller = game.view().player(subject.controllerId());
        if (poolCost > 0) {
            StandardGameActions.payPool(game, controller, poolCost);
        }
        if (bloodCost > 0) {
            StandardGameActions.payBlood(subject, bloodCost);
        }
        int life = cardInt(card, Card.LIFE);
        if (life <= 0) {
            life = 1;
        }
        if (hasSuperiorDiscipline("ani").test(game, subject) && "101550".equals(card.id())) {
            life = 2;
        }
        retainer.set(Attributes.LIFE, life);
        retainer.moveTo(Region.IN_PLAY);
        subject.attachView(retainer);
        game.checkContest(retainer);
        retainer.syncProvidedGameActions();
        subject.reconcile();
        controller.reconcile();
    }

    private static void resolvePackAlphaSuperior(Game game, net.vekn.vtes.views.GameActionView actionView) {
        View subject = actionView.subject().orElse(null);
        UUID targetCardId = actionView.optionalId(Attributes.TARGET_CARD).orElse(null);
        View packAlpha = actionView.provider().orElse(null);
        if (subject == null || targetCardId == null || packAlpha == null) {
            return;
        }
        markPackAlphaUsedThisRound(game, subject);
        View retainer = game.getView(targetCardId);
        retainer.moveTo(Region.ASH_HEAP);
        packAlpha.moveTo(Region.IN_PLAY);
        subject.attachView(packAlpha);
        subject.reconcile();
        game.view().player(subject.controllerId()).reconcile();
    }

    private static CombatEffectDefinition.Builder limitedAdditionalStrikeEffect() {
        return CombatEffectDefinition.builder()
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, effect) -> effect.subject()
                        .ifPresent(subject -> combat.addLimitedAdditionalStrike(subject.id())));
    }

    private static StrikeDefinition stealBloodStrikeDefinition(String id, int amount) {
        return StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    var opponent = game.getView(combat.opposingMinionId(striker.id()));
                    int available = isAlly().test(game, opponent)
                            ? opponent.optionalInteger(Attributes.LIFE, 0)
                            : opponent.optionalInteger(Attributes.BLOOD, 0);
                    int stolen = Math.min(amount, available);
                    if (stolen > 0) {
                        if (isAlly().test(game, opponent)) {
                            opponent.set(Attributes.LIFE, available - stolen);
                        } else {
                            StandardGameActions.payBlood(opponent, stolen);
                        }
                        StandardGameActions.gainBloodCapped(striker, stolen);
                    }
                })
                .build();
    }

    private static void add(Map<String, Card> cards, CardBuilder builder) {
        Card card = builder.build();
        cards.put(card.id(), card);
    }
}
