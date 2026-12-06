package net.vekn.vtes.cards;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.vekn.vtes.effects.ActionDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CombatEffectDefinition;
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
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * First shard of standard Combat library card registrations (parts 1-5).
 */
final class StandardCardsCombatPart1 {

    private StandardCardsCombatPart1() {
    }

    /**
     * Registers the first half of standard Combat cards into the provided map.
     *
     * @param cards destination map keyed by card id
     */
    static void register(Map<String, Card> cards) {
        registerPart1(cards);
        registerPart2(cards);
        registerPart3(cards);
        registerPart4(cards);
        registerPart5(cards);
    }

    private static void registerPart1(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("100013")
                .name("Absorb the Mind")
                .type("Combat")
                .disciplines("myt dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dom")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("myt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("myt"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100020")
                .name("Acrobatics")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.limitedAdditionalStrikeEffect())
                        .assignable(vampireWith("cel"))
                        .usable(allOf(canPayBlood(1), canGainLimitedAdditionalStrike())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100020:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .limitedAdditionalStrike(true)
                                .strikeDefinition(StrikeDefinition.builder("100020:dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .build())
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .filter(combat::canGainLimitedAdditionalStrike)
                                        .ifPresent(combat::addLimitedAdditionalStrike)))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100021")
                .name("Adaptability")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100027")
                .name("Ahriman's Demesne")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obt"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100029")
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
                        .assignable(vampireWith("ani")))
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
                        .assignable(vampireWithSuperior("ani"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100040")
                .name("Alpha Glint")
                .type("Combat")
                .disciplines("ani for")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("ani", "for"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("ani", "for"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100043")
                .name("Amaranth")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100043:amaranth")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(diablerist -> {
                                    View victim = game.getView(combat.opposingMinionId(diablerist.id()));
                                    StandardGameActions.performCombatDiablerie(game, combat, diablerist, victim);
                                })))
                        .assignable(isVampire())
                        .usable(allOf(
                                isVampire(),
                                notLeavingReadyRegion(),
                                opposingMinionGoingToTorpor(),
                                StandardCardsCombat::isOpposingCombatantVampire))));

        StandardCardsCombat.add(cards, CardBuilder.create("100047")
                .name("Amria")
                .type("Combat")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100066")
                .name("Anesthetic Touch")
                .type("Combat")
                .disciplines("obe aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("aus")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obe")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obe"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102349")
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
                        .assignable(vampireOfClan("Salubri"))
                        .usable((game, subject) -> game != null && subject != null
                                        && !subject.isUsedInCombatRound("102349")
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                        && c.isCombatant(subject.id()))
                                                .isPresent())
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
                        .assignable(vampireOfClan("Salubri"))
                        .usable((game, subject) -> game != null && subject != null
                                        && !subject.isUsedInCombatRound("102349")
                                        && game.view().currentCombat()
                                                .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                        && c.isCombatant(subject.id()))
                                                .isPresent())
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombatRound("102349")))));

        StandardCardsCombat.add(cards, CardBuilder.create("102350")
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
                        .assignable(allOf(vampireWith("aus"), hasClan("Salubri")))
                        .usable(allOf(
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
                        .assignable(allOf(vampireWithSuperior("aus"), hasClan("Salubri")))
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

        StandardCardsCombat.add(cards, CardBuilder.create("100076")
                .name("Apparition")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100077")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100087")
                .name("Armor of Caine's Fury")
                .type("Combat")
                .disciplines("val pre")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pre"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("val"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("val"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100089")
                .name("Armor of Vitality")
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

        StandardCardsCombat.add(cards, CardBuilder.create("102275")
                .name("Arms of Ahriman")
                .type("Combat")
                .disciplines("obl")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.limitedAdditionalStrikeEffect())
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
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    if (combat.canGainLimitedAdditionalStrike(subject.id())) {
                                        combat.addLimitedAdditionalStrike(subject.id());
                                    }
                                })))
                        .assignable(vampireWithSuperior("obl"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100091")
                .name("Arms of the Abyss")
                .type("Combat")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obt"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100105")
                .name("Ashes to Ashes")
                .type("Combat")
                .disciplines("thn for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100113")
                .name("Aura Reading")
                .type("Combat")
                .disciplines("aus")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("aus")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("aus"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100117")
                .name("Autonomic Mastery")
                .type("Combat")
                .disciplines("dom")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dom")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dom"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100121")
                .name("Baal's Bloody Talons")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100123")
                .name("Backflip")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100124")
                .name("Backstab")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100125")
                .name("Backstep")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100138")
                .name("Basilisk's Touch")
                .type("Combat")
                .disciplines("myt pot")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("myt"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("myt"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100145")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100149")
                .name("Behind You!")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100149:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("obf"))
                        .usable(inCombatRound(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.dodgeStrikeEffect("100149:sup"))
                        .assignable(vampireWithSuperior("obf"))
                        .usable(inCombatRound(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100153")
                .name("Bestial Vengeance")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.LAIBON))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWithSuperior("ani"), hasSect(Sect.LAIBON)))));

        StandardCardsCombat.add(cards, CardBuilder.create("100180")
                .name("Blessed Blade")
                .type("Combat")
                .reflex()
                .disciplines("val")
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("val"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("val")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("val"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100183")
                .name("Blessing of Durga Syn")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100187")
                .name("Blight")
                .type("Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("nec")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("nec"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100190")
                .name("Blissful Agony")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100192")
                .name("Blood Agony")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100201")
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
                        .assignable(vampireWith("tha"))
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100201:sup", 2, DamageType.NORMAL, false, false, true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(canPayBlood(1), inCombatRange(CombatRange.CLOSE)))));

        StandardCardsCombat.add(cards, CardBuilder.create("100208")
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
                        .assignable(vampireWith("tha"))
                        .usable(inCombatRange(CombatRange.CLOSE)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100208:sup", 1, DamageType.NORMAL, false, false, true))
                                .onAttach(StandardCardsCombat::suppressOpposingWeaponDamage))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(inCombatRange(CombatRange.CLOSE))));

        StandardCardsCombat.add(cards, CardBuilder.create("100211")
                .name("Blood Sweat")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100203")
                .name("Blood of Acid")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100205")
                .name("Blood of the Cobra")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100214")
                .name("Blood to Water")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100219")
                .name("Bloodform")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vic")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vic"))));
    }

    private static void registerPart2(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("100227")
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
                        .assignable(vampireWith("cel"))
                        .usable(allOf(canPayBlood(1), canGainAdditionalStrike())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(2)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    combat.addAdditionalStrikes(subject.id(), 2);
                                })))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(canPayBlood(1), canGainAdditionalStrike()))));

        StandardCardsCombat.add(cards, CardBuilder.create("100228")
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
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, effect) -> effect.subjectId()
                                        .ifPresent(combat::upgradePendingHandDamageToAggravated)))
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100228:sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION)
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
                                    combat.upgradePendingHandDamageToAggravated(subId);
                                })))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100230")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100231")
                .name("Body of Sun")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(4)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(4)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(4))));

        StandardCardsCombat.add(cards, CardBuilder.create("100232")
                .name("Bollix")
                .type("Combat")
                .disciplines("cel pre tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("pre"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))));

        StandardCardsCombat.add(cards, CardBuilder.create("100235")
                .name("Bond with the Mountain")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100237")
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
                                        CombatStep.RESOLVE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, effect) ->
                                        effect.subjectId().ifPresent(combat::upgradePendingHandDamageToAggravated)))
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
                                        CombatStep.RESOLVE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, effect) ->
                                        effect.subjectId().ifPresent(combat::upgradePendingHandDamageToAggravated)))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("100238")
                .name("Bonecraft")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100241")
                .name("Botched Move")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100244")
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
                                        .build())
                                .onAttach((game, combat, effect) -> effect.subject()
                                        .ifPresent(s -> game.view().player(s.controllerId())
                                                .addDelayedCombatReplacement())))
                        .assignable(isMinion())
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("100250")
                .name("Breath of the Dragon")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.breathOfTheDragonEffect("100250:inf", 1))
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.breathOfTheDragonEffect("100250:sup", 2))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100252")
                .name("Brick by Brick")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100257")
                .name("Brother's Blood")
                .type("Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("san"), hasClan("Blood Brother"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWithSuperior("san"), hasClan("Blood Brother")))));

        StandardCardsCombat.add(cards, CardBuilder.create("100264")
                .name("Brute Force")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100271")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100273")
                .name("Burst of Sunlight")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tha"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100281")
                .name("Call the Lamprey")
                .type("Combat")
                .disciplines("obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obt"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100282")
                .name("Call the Wild Hunt")
                .type("Combat")
                .disciplines("ani pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("ani", "pro")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("ani", "pro"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100290")
                .name("Canine Horde")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100290:inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.fixedDamage(
                                        "100290:inf",
                                        StrikeKind.SPECIAL,
                                        1,
                                        DamageType.NORMAL,
                                        Set.of(CombatRange.CLOSE, CombatRange.LONG),
                                        false)))
                        .assignable(vampireWith("ani"))
                        .usable(StandardGameActions.handProviderUsable()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100290:sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.builder("100290:sup", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                                        .firstStrike(true)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                                return;
                                            }
                                            UUID opponentId = combat.opposingMinionId(striker.id());
                                            source.optionalId(Attributes.TARGET_CARD)
                                                    .filter(game::hasView)
                                                    .map(game::getView)
                                                    .filter(equip -> equip.isInPlay()
                                                            && !equip.isContested()
                                                            && opponentId.equals(
                                                                    equip.optionalId(Attributes.ATTACHED_TO)
                                                                            .orElse(null))
                                                            && equip.optionalCard()
                                                                    .map(c -> "Equipment".equals(c.get(Card.TYPE)))
                                                                    .orElse(false))
                                                    .ifPresent(equip -> {
                                                        StandardGameActions.burnPermanentToAshHeap(game, equip);
                                                        String equipName = equip.optionalCard()
                                                                .map(c -> c.get(Card.NAME))
                                                                .orElse("equipment");
                                                        combat.recordCombatLog("STRIKE", striker.id(),
                                                                "Canine Horde destroys " + equipName);
                                                    });
                                        })
                                        .build()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(s -> StandardCardsCombat.opposingCombatantEquipment(av.game(), s))
                                        .orElse(List.of()))
                                .build())
                        .assignable(vampireWithSuperior("ani"))
                        .usable((game, subject) -> !StandardCardsCombat.opposingCombatantEquipment(game, subject)
                                .isEmpty())
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("100301")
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
                        .assignable(vampireWith("ani"))
                        .usable(notPlayedCombatCardInCombat("100301")))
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
                        .assignable(vampireWithSuperior("ani"))
                        .usable(notPlayedCombatCardInCombat("100301"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100304")
                .name("Caseless Rounds")
                .type("Combat")
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())
                        .usable(canPayPool(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100307")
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
                        .assignable(vampireWith("pre"))
                        .usable(canPayBlood(1))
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
                        .assignable(vampireWithSuperior("pre"))
                        .usable(canPayBlood(1))
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("100309")
                .name("Cauldron of Blood")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tha"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100321")
                .name("Chameleon's Colors")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100328")
                .name("Channeling the Beast")
                .type("Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100333")
                .name("Charismatic Aura")
                .type("Combat")
                .disciplines("aus pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("aus", "pre")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("aus", "pre"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100343")
                .name("Chiram's Hold")
                .type("Combat")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isVampire())
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100344")
                .name("Chiropteran Marauder")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100344:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWith("vic")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100344:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                                    StandardGameActions.payBlood(subject, 1);
                                    combat.upgradePendingHandDamageToAggravated(subject.id());
                                })))
                        .assignable(vampireWithSuperior("vic"))
                        .usable((game, subject) -> subject != null
                                && subject.optionalInteger(Attributes.BLOOD, 0) >= 1)));

        StandardCardsCombat.add(cards, CardBuilder.create("100349")
                .name("Circle")
                .type("Combat")
                .disciplines("fli")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))));

        StandardCardsCombat.add(cards, CardBuilder.create("100356")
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
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100358")
                .name("Cleave")
                .type("Combat")
                .disciplines("ven")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("ven"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100363")
                .name("Clockwerx")
                .type("Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("san")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("san"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100368")
                .name("Coagulate Blood")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100370")
                .name("Cobra Fangs")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100376")
                .name("Cold Aura")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100377")
                .name("Collapse the Arches")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100378")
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
                        .assignable(vampireWith("dem"))
                        .usable(canPayBlood(3)))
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
                        .assignable(vampireWithSuperior("dem"))
                        .usable(canPayBlood(3))));

        StandardCardsCombat.add(cards, CardBuilder.create("100389")
                .name("Compress")
                .type("Combat")
                .disciplines("thn pot")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100392")
                .name("Concealed Weapon")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100403")
                .name("Conflagration")
                .type("Combat")
                .disciplines("dai pot")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dai"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dai"))
                        .usable(canPayBlood(1))));
    }

    private static void registerPart3(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("100408")
                .name("Conquer the Beast")
                .type("Combat")
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ani")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ani"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102352")
                .name("Contraband")
                .type("Combat")
                .clan("Ravnos")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(allOf(vampireWith("obf"), hasClan("Ravnos")))
                        .usable(allOf(
                                notPlayedCombatCardInCombat("102352"),
                                (game, subject) -> StandardCardsCombat.hasContrabandEquipment(game, subject, false)))
                        .argument(StandardCardsCombat.contrabandEquipmentArgument(false))
                        .evaluate((game, actionView) -> StandardCardsCombat.resolveContraband(game, actionView, false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE))
                        .assignable(allOf(vampireWithSuperior("obf"), hasClan("Ravnos")))
                        .usable(allOf(
                                notPlayedCombatCardInCombat("102352"),
                                (game, subject) -> StandardCardsCombat.hasContrabandEquipment(game, subject, true)))
                        .argument(StandardCardsCombat.contrabandEquipmentArgument(true))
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
                                            .map(c -> StandardCardsCombat.cardInt(c, Card.POOL_COST))
                                            .orElse(0);
                                    return Math.min(poolCost / 2, subject.optionalInteger(Attributes.BLOOD, 0));
                                })
                                .unit("blood")
                                .build())
                        .evaluate((game, actionView) -> StandardCardsCombat.resolveContraband(game, actionView, true))));

        StandardCardsCombat.add(cards, CardBuilder.create("100423")
                .name("Coordinate Attacks")
                .type("Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("san"), hasClan("Blood Brother"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWithSuperior("san"), hasClan("Blood Brother")))));

        StandardCardsCombat.add(cards, CardBuilder.create("100439")
                .name("Crawling Chamber")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100443")
                .name("Creeping Infection")
                .type("Combat")
                .disciplines("thn")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100488")
                .name("Dagon's Call")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100489")
                .name("Dam the Heart's River")
                .type("Combat")
                .frenzy()
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))));

        StandardCardsCombat.add(cards, CardBuilder.create("102315")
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
                        .assignable(allOf(vampireWithAny("obf", "tha"), hasPath("Caine"))))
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
                        .assignable(allOf(vampireWithAnySuperior("obf", "tha"), hasPath("Caine")))));

        StandardCardsCombat.add(cards, CardBuilder.create("100495")
                .name("Dark Steel")
                .type("Combat")
                .disciplines("obt pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("obt", "pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("obt", "pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100496")
                .name("Darkling Trickery")
                .type("Combat")
                .disciplines("myt obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("myt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("myt"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100497")
                .name("Darkness Within")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100503")
                .name("Dead Hand")
                .type("Combat")
                .disciplines("nec")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("nec")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("nec"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100504")
                .name("Dead-End Alley")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100504:press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .initialUses(1)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.CONTINUE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100510")
                .name("Death Seeker")
                .type("Combat")
                .clan("Salubri antitribu")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Salubri antitribu"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100508")
                .name("Death of the Drum")
                .type("Combat")
                .disciplines("mel cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("mel"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("mel"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100511")
                .name("Decapitate")
                .type("Combat")
                .disciplines("pot")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100537")
                .name("Devil-Channel: Back")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100538")
                .name("Devil-Channel: Feet")
                .type("Combat")
                .reflex()
                .frenzy()
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("abo"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("abo"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100539")
                .name("Devil-Channel: Hands")
                .type("Combat")
                .reflex()
                .frenzy()
                .disciplines("abo")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .reaction()
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("abo"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("abo"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100549")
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
                        .usable(providerAttachedToSubject())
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
                        .assignable(vampireWith("pot"))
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
                        .assignable(vampireWithSuperior("pot"))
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
                                                    boolean oppHasDisarm = opp.attachedViews().stream()
                                                            .anyMatch(v -> v.isInPlay()
                                                                    && "100549".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
                                                    return moreDamage && !oppHasDisarm;
                                                })
                                                .orElse(false)))
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("100553")
                .name("Disease")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100554")
                .name("Disengage")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100555")
                .name("Disguised Weapon")
                .type("Combat")
                .disciplines("obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obf"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100558")
                .name("Dissolution")
                .type("Combat")
                .disciplines("pro")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pro"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pro"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100563")
                .name("Diversion")
                .type("Combat")
                .disciplines("cel for tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.limitedAdditionalStrikeEffect())
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                        .usable(canGainLimitedAdditionalStrike()))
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
                        .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH)))
                        .usable(hasPendingDamage()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100563:tha")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(
                                        CombatStep.BEFORE_RANGE,
                                        CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StandardCardsCombat.stealBloodStrikeDefinition("100563:tha", 1))
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))));

        StandardCardsCombat.add(cards, CardBuilder.create("100567")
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
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100576")
                .name("Donnybrook")
                .type("Combat")
                .disciplines("obf pro ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("obf"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("pro"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("ser"), hasSect(Sect.ANARCH)))));

        StandardCardsCombat.add(cards, CardBuilder.create("100580")
                .name("Dragon's Breath Rounds")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100582")
                .name("Drain Essence")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tha"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100585")
                .name("Drawing Out the Beast")
                .type("Combat")
                .frenzy()
                .disciplines("ani")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.drawingOutTheBeastEffect("100585:inf", false))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(
                                StandardCardsCombat::isOpposingCombatantVampire,
                                opposingCombatantCanBeAffectedByFrenzy(),
                                (game, subject) -> game != null && subject != null
                                        && !subject.isUsedInCombat("100585")
                                        && game.view().currentCombat()
                                                .filter(c -> c.round() == 1)
                                                .isPresent()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombat("100585"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.drawingOutTheBeastEffect("100585:sup", true))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(
                                StandardCardsCombat::isOpposingCombatantVampire,
                                opposingCombatantCanBeAffectedByFrenzy(),
                                (game, subject) -> game != null && subject != null
                                        && !subject.isUsedInCombat("100585")
                                        && game.view().currentCombat()
                                                .filter(c -> c.round() == 1)
                                                .isPresent()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombat("100585")))));

        StandardCardsCombat.add(cards, CardBuilder.create("100597")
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
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH))))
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
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder()
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        "100597:pot", 2, DamageType.NORMAL, false)))
                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH)))));

        StandardCardsCombat.add(cards, CardBuilder.create("100596")
                .name("Dust to Dust")
                .type("Combat")
                .disciplines("thn obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100601")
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
                        .assignable(vampireWith("pro")))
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
                        .assignable(vampireWithSuperior("pro"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100602")
                .name("Earth Swords")
                .type("Combat")
                .disciplines("myt pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("myt")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("myt"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100604")
                .name("Earthshock")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100624")
                .name("Eldritch Glimmer")
                .type("Combat")
                .disciplines("tha")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tha"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100625")
                .name("Elemental Stoicism")
                .type("Action / Combat")
                .disciplines("for obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(vampireWithAll("for", "obf"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("for", "obf")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action()
                        .assignable(allOf(vampireWithSuperior("for"), hasDiscipline("obf")))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWithSuperior("for"), hasDiscipline("obf")))));

        StandardCardsCombat.add(cards, CardBuilder.create("100651")
                .name("Entombment")
                .type("Combat")
                .disciplines("obt")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obt"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obt"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100659")
                .name("Eruption of Vitae")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100674")
                .name("Expiate")
                .type("Combat")
                .disciplines("mar")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("mar"))));
    }

    private static void registerPart4(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("100677")
                .name("Exuding Blood")
                .type("Combat")
                .disciplines("qui")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("qui")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("qui"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100679")
                .name("Eye of Unforgiving Heaven")
                .type("Combat")
                .disciplines("aus val")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("aus", "val")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("aus", "val"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100681")
                .name("Eyes of Blades")
                .type("Combat")
                .disciplines("aus cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("aus", "cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("aus", "cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100688")
                .name("Fade from View")
                .type("Combat")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obf"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100693")
                .name("Fake Out")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100693:maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .initialUses(1)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onAttach((game, combat, effect) -> effect.subject()
                                        .ifPresent(s -> game.view().player(s.controllerId())
                                                .addDelayedCombatReplacement())))
                        .assignable(isMinion())
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("100702")
                .name("Far Fatuus")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100704")
                .name("Fast Hands")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.stealWeaponStrikeEffect("100704:inf", false))
                        .argument(StandardCardsCombat.opposingWeaponArgument())
                        .assignable(vampireWith("cel"))
                        .usable(allOf(
                                canPayBlood(1),
                                inCombatRange(CombatRange.CLOSE),
                                (game, subject) -> !StandardCardsCombat
                                        .opposingCombatantWeapons(game, subject).isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.stealWeaponStrikeEffect("100704:sup", true))
                        .argument(StandardCardsCombat.opposingWeaponArgument())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(
                                canPayBlood(1),
                                inCombatRange(CombatRange.CLOSE),
                                (game, subject) -> !StandardCardsCombat
                                        .opposingCombatantWeapons(game, subject).isEmpty()))));

        StandardCardsCombat.add(cards, CardBuilder.create("100711")
                .name("Fear of the Void Below")
                .type("Combat")
                .disciplines("dai obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dai"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dai"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100734")
                .name("Fire in the Blood")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100738")
                .name("Fists of Death")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100741")
                .name("Flames of the Netherworld")
                .type("Combat")
                .disciplines("dai tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dai")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dai"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100744")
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
                        .assignable(vampireWithSuperior("cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100748")
                .name("Flesh Bond")
                .type("Combat")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ani"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("ani"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100749")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100750")
                .name("Fleshcraft")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vic")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vic"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100751")
                .name("Flow Within the Mountain")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100753")
                .name("Focus the Blood")
                .type("Combat")
                .clan("Banu Haqim")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Banu Haqim"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100763")
                .name("Forearm Block")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100771")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100772")
                .name("Form of the Ghost")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100772:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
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

        StandardCardsCombat.add(cards, CardBuilder.create("102225")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100783")
                .name("Fractura")
                .type("Combat")
                .disciplines("str cel")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("str")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("str"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100784")
                .name("Fractured Armament")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.destroyEquipmentStrikeEffect("100784:inf", false))
                        .argument(StandardCardsCombat.opposingEquipmentArgument())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(
                                inCombatRange(CombatRange.CLOSE),
                                (game, subject) -> !StandardCardsCombat
                                        .opposingCombatantEquipment(game, subject).isEmpty())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.destroyEquipmentStrikeEffect("100784:sup", true))
                        .argument(StandardCardsCombat.opposingEquipmentArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(
                                inCombatRange(CombatRange.CLOSE),
                                (game, subject) -> !StandardCardsCombat
                                        .opposingCombatantEquipment(game, subject).isEmpty()))));

        StandardCardsCombat.add(cards, CardBuilder.create("100789")
                .name("Free Fight")
                .type("Combat")
                .disciplines("san")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("san")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("san"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100814")
                .name("Gemini's Mirror")
                .type("Combat")
                .disciplines("obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obf"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100834")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100836")
                .name("Glaser Rounds")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100838")
                .name("Gleam of Red Eyes")
                .type("Combat")
                .disciplines("pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pro")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pro"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100850")
                .name("Grasp of the Python")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100859")
                .name("Groaning Corpse")
                .type("Combat")
                .disciplines("thn")
                .bloodCost("X")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100861")
                .name("Groundfighting")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfSect(Sect.ANARCH))));

        StandardCardsCombat.add(cards, CardBuilder.create("100862")
                .name("Growing Fury")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100879")
                .name("Hall of Mirrors")
                .type("Combat")
                .disciplines("chi")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100900")
                .name("Haymaker")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100907")
                .name("Heaven's Gate")
                .type("Combat")
                .disciplines("obe nec")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("nec"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obe"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("obe"))
                        .usable(readyWithBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100910")
                .name("Hell-for-Leather")
                .type("Combat")
                .disciplines("ani cel obt")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("obt"), hasSect(Sect.ANARCH)))));

        StandardCardsCombat.add(cards, CardBuilder.create("100915")
                .name("Hexe")
                .type("Combat")
                .disciplines("str dai")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dai"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("str"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("str"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100918")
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
                                (game, subject) -> StandardCardsCombat.hasPreventableCombatDamageForFortitude(game)))
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .min(actionView -> 0)
                                .max(actionView -> actionView.subject()
                                        .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .evaluate((game, actionView) -> StandardCardsCombat.applyHiddenStrength(game, actionView, false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> StandardCardsCombat.hasPreventableCombatDamageForFortitude(game)))
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .min(actionView -> 0)
                                .max(actionView -> actionView.subject()
                                        .map(s -> s.optionalInteger(Attributes.BLOOD, 0))
                                        .orElse(0))
                                .unit("blood")
                                .build())
                        .evaluate((game, actionView) -> StandardCardsCombat.applyHiddenStrength(game, actionView, true))));

        StandardCardsCombat.add(cards, CardBuilder.create("100925")
                .name("High Ground")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("100934")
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
    }

    private static void registerPart5(Map<String, Card> cards) {
        StandardCardsCombat.add(cards, CardBuilder.create("100935")
                .name("Horrid Reality")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("102227")
                .name("Hunger of Marduk")
                .type("Combat")
                .clan("Banu Haqim")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102227:inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .strikeDefinition(StandardCardsCombat.stealBloodStrikeDefinition("102227:inf", 1)))
                        .assignable(allOf(vampireWith("tha"), hasClan("Banu Haqim"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("102227:sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .strikeDefinition(StandardCardsCombat.stealBloodStrikeDefinition("102227:sup", 2)))
                        .assignable(allOf(vampireWithSuperior("tha"), hasClan("Banu Haqim")))));

        StandardCardsCombat.add(cards, CardBuilder.create("102329")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100949")
                .name("Ignore the Searing Flames")
                .type("Combat")
                .disciplines("dai ser")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("ser")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("dai")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("dai"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100954")
                .name("Illusions of the Kindred")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100958")
                .name("Immense Size")
                .type("Combat")
                .disciplines("vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vic")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vic"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100959")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100962")
                .name("Imposing Phantasm")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100963")
                .name("Imprison")
                .type("Combat")
                .disciplines("jud")
                .convictionCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("jud"))
                        .usable(canPayConviction(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100965")
                .name("Improvised Tactics")
                .type("Combat")
                .disciplines("aus pot pro")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder("100965:aus")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onPressStep(StandardCardsCombat::resolveImprovisedTacticsAusPressStep))
                        .assignable(allOf(vampireWith("aus"), hasSect(Sect.ANARCH)))
                        .usable(allOf(
                                isReady(),
                                inCombatRound(1),
                                StandardCardsCombat::notPlayedImprovisedTacticsThisCombat)))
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
                                StandardCardsCombat::notPlayedImprovisedTacticsThisCombat)))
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
                                StandardCardsCombat::notPlayedImprovisedTacticsThisCombat))));

        StandardCardsCombat.add(cards, CardBuilder.create("100971")
                .name("Increased Strength")
                .type("Combat")
                .disciplines("pot")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pot"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100973")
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

        StandardCardsCombat.add(cards, CardBuilder.create("100977")
                .name("Infection")
                .type("Combat")
                .disciplines("thn for")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("thn"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("thn"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("100980")
                .name("Infernal Pursuit")
                .type("Combat")
                .disciplines("cel")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("cel"))));

        StandardCardsCombat.add(cards, CardBuilder.create("100982")
                .name("Inflict")
                .type("Combat")
                .disciplines("mar")
                .convictionCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(imbuedWith("mar"))
                        .usable(canPayConviction(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("100986")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101005")
                .name("Invoke Poison Glands")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101006")
                .name("Invoking the Beast")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101027")
                .name("Jua Vema")
                .type("Combat")
                .disciplines("for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("for"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101057")
                .name("King of the Mountain")
                .type("Combat")
                .disciplines("for")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("for"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("for"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("102330")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101066")
                .name("Kraken's Kiss")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101071")
                .name("Lam Into")
                .type("Combat")
                .disciplines("for pot vic")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("for"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("pot"), hasSect(Sect.ANARCH))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(allOf(vampireWith("vic"), hasSect(Sect.ANARCH)))));

        StandardCardsCombat.add(cards, CardBuilder.create("101072")
                .name("Lapse")
                .type("Combat")
                .disciplines("tem pot")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pot"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tem"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tem"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("101077")
                .name("Lead Fist")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101079")
                .name("Leapfrog")
                .type("Combat")
                .disciplines("spi obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("obf")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("spi")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("spi"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101082")
                .name("Leathery Hide")
                .type("Combat")
                .clan("Gangrel antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireOfClan("Gangrel antitribu"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101096")
                .name("Lessons in the Steel")
                .type("Combat")
                .disciplines("aus for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("aus", "for")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("aus", "for"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101107")
                .name("Lightning Reflexes")
                .type("Combat")
                .disciplines("cel")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.limitedAdditionalStrikeEffect())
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
                                (game, subject) -> StandardCardsCombat.lightningReflexesMaxBurn(game, subject, null) >= 1))
                        .argument(NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                                .min(av -> 1)
                                .max(av -> Math.max(1, StandardCardsCombat.lightningReflexesMaxBurn(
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

        StandardCardsCombat.add(cards, CardBuilder.create("101111")
                .name("Liquefy the Mortal Coil")
                .type("Combat")
                .disciplines("vic")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("vic"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("vic"))
                        .usable(canPayBlood(2))));

        StandardCardsCombat.add(cards, CardBuilder.create("101128")
                .name("Loving Agony")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101131")
                .name("Lucky Blow")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(StandardCardsCombat.handOrMeleeWeaponBonusStrike("101131:strike", 1, true))
                        .argument(StandardCardsCombat.optionalMeleeWeaponArgument())
                        .assignable(isMinion())
                        .usable(inCombatRange(CombatRange.CLOSE))
                        .usable(StandardGameActions.handProviderUsable())));

        StandardCardsCombat.add(cards, CardBuilder.create("101137")
                .name("Machine Blitz")
                .type("Combat")
                .disciplines("tha")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("tha")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("tha"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101142")
                .name("Magazine")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101144")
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

        StandardCardsCombat.add(cards, CardBuilder.create("101160")
                .name("Manstopper Rounds")
                .type("Combat")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(isMinion())));

        StandardCardsCombat.add(cards, CardBuilder.create("101175")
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
                                (game, subject) -> StandardCardsCombat.hasPreventableCombatDamageForFortitude(game)))
                        .evaluate((game, actionView) -> StandardCardsCombat.applyMartyrsResilience(game, actionView, 0)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .nonCombatant()
                        .assignable(vampireWithAllSuperior("aus", "for"))
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                inCombatStep(CombatStep.DAMAGE_RESOLUTION),
                                (game, subject) -> StandardCardsCombat.hasPreventableCombatDamageForFortitude(game)))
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
                            StandardCardsCombat.applyMartyrsResilience(game, actionView, burn);
                        })));

        StandardCardsCombat.add(cards, CardBuilder.create("101178")
                .name("Mask Empathy")
                .type("Combat")
                .disciplines("pre")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("pre")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("pre"))));

        StandardCardsCombat.add(cards, CardBuilder.create("101181")
                .name("Masque of Judas")
                .type("Combat")
                .disciplines("aus obf")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAll("aus", "obf"))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithAllSuperior("aus", "obf"))
                        .usable(canPayBlood(1))));

        StandardCardsCombat.add(cards, CardBuilder.create("101188")
                .name("Mayaparisatya")
                .type("Combat")
                .disciplines("chi")
                .bloodCost(2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWith("chi"))
                        .usable(canPayBlood(2)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(canPayBlood(2))));
    }

}
