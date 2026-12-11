package net.vekn.vtes.cards.library.combat;

import java.util.ArrayList;
import java.util.Collections;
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
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DamagePreventionSpec;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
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
import net.vekn.vtes.enums.CombatGrantObligation;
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
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainLimitedAdditionalStrike;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayConviction;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasPath;
import static net.vekn.vtes.cards.CardRequirements.hasPendingDamage;
import static net.vekn.vtes.cards.CardRequirements.hasPriority;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.imbuedWith;
import static net.vekn.vtes.cards.CardRequirements.inCombatRange;
import static net.vekn.vtes.cards.CardRequirements.inCombatRound;
import static net.vekn.vtes.cards.CardRequirements.inWindow;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notPlayedCombatCardInCombat;
import static net.vekn.vtes.cards.CardRequirements.opposingCombatantCanBeAffectedByFrenzy;
import static net.vekn.vtes.cards.CardRequirements.opposingCombatantIsVampire;
import static net.vekn.vtes.cards.CardRequirements.providerAttachedToSubject;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAny;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAnySuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;
import static net.vekn.vtes.cards.library.LibraryMiscHelpers.add;

/**
 * Standard Combat library card registrations (71 cards, alphabetical).
 */
public final class CombatCardsCtoE {

    private CombatCardsCtoE() {
    }

    /**
     * Registers part 1 of CombatCardsCtoE (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart1(Map<String, Card> cards) {
        add(cards, callTheLamprey("100281"));

        add(cards, callTheWildHunt("100282"));

        add(cards, CardBuilder.create("100290")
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
                                                .map(s -> LibraryCombatHelpers.opposingCombatantEquipment(av.game(), s))
                                                .orElse(List.of()))
                                        .build())
                                .assignable(vampireWithSuperior("ani"))
                                .usable((game, subject) -> !LibraryCombatHelpers.opposingCombatantEquipment(game, subject)
                                        .isEmpty())
                                .usable(StandardGameActions.handProviderUsable())));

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

        add(cards, caselessRounds("100304"));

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

        add(cards, cauldronOfBlood("100309"));

        add(cards, chameleonsColors("100321"));

        add(cards, channelingTheBeast("100328"));

        add(cards, charismaticAura("100333"));

        add(cards, chaveDeBraco("102373"));

        add(cards, chiramsHold("100343"));

        add(cards, CardBuilder.create("100344")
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

        add(cards, circle("100349"));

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

        add(cards, cleave("100358"));

        add(cards, clockwerx("100363"));

        add(cards, coagulateBlood("100368"));

        add(cards, cobraFangs("100370"));

        add(cards, coldAura("100376"));

        add(cards, collapseTheArches("100377"));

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

        add(cards, compress("100389"));

        add(cards, concealedWeapon("100392"));

        add(cards, conflagration("100403"));

        add(cards, conquerTheBeast("100408"));

        add(cards, CardBuilder.create("102352")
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
                                        (game, subject) -> LibraryCombatHelpers.hasContrabandEquipment(game, subject, false)))
                                .argument(LibraryCombatHelpers.contrabandEquipmentArgument(false))
                                .evaluate((game, actionView) -> LibraryCombatHelpers.resolveContraband(game, actionView, false)))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(CombatEffectDefinition.builder()
                                        .duration(CombatEffectDuration.COMBAT)
                                        .usableSteps(CombatStep.BEFORE_RANGE))
                                .assignable(allOf(vampireWithSuperior("obf"), hasClan("Ravnos")))
                                .usable(allOf(
                                        notPlayedCombatCardInCombat("102352"),
                                        (game, subject) -> LibraryCombatHelpers.hasContrabandEquipment(game, subject, true)))
                                .argument(LibraryCombatHelpers.contrabandEquipmentArgument(true))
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
                                                    .map(c -> LibraryCombatHelpers.cardInt(c, Card.POOL_COST))
                                                    .orElse(0);
                                            return Math.min(poolCost / 2, subject.optionalInteger(Attributes.BLOOD, 0));
                                        })
                                        .unit("blood")
                                        .build())
                                .evaluate((game, actionView) -> LibraryCombatHelpers.resolveContraband(game, actionView, true))));

        add(cards, coordinateAttacks("100423"));

        add(cards, crawlingChamber("100439"));

        add(cards, creepingInfection("100443"));

        add(cards, crimsonFury("100447"));

        add(cards, dagonsCall("100488"));

        add(cards, damTheHeartsRiver("100489"));

        add(cards, CardBuilder.create("102315")
                        .name("Dance with the Devil")
                        .type("Combat")
                        .path("Caine")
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

        add(cards, darkSteel("100495"));
    }

    /**
     * Registers part 2 of CombatCardsCtoE (35 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart2(Map<String, Card> cards) {
        add(cards, darklingTrickery("100496"));

        add(cards, darknessWithin("100497"));

        add(cards, deadHand("100503"));

        add(cards, CardBuilder.create("100504")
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

        add(cards, theDeathOfMyConscience("100507"));

        add(cards, deathOfTheDrum("100508"));

        add(cards, deathSeeker("100510"));

        add(cards, decapitate("100511"));

        add(cards, denialOfAphroditesFavor("100523"));

        add(cards, devilChannelBack("100537"));

        add(cards, devilChannelFeet("100538"));

        add(cards, devilChannelHands("100539"));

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

        add(cards, disease("100553"));

        add(cards, disengage("100554"));

        add(cards, disguisedWeapon("100555"));

        add(cards, dissolution("100558"));

        add(cards, CardBuilder.create("100563")
                        .name("Diversion")
                        .type("Combat")
                        .sect(Sect.ANARCH)
                        .disciplines("cel for tha")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.limitedAdditionalStrikeEffect())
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
                                        .strikeDefinition(LibraryCombatHelpers.stealBloodStrikeDefinition("100563:tha", 1))
                                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                                .direction(CombatRangeDirection.EITHER)
                                                .usage(CombatGrantUsage.SINGLE_USE)
                                                .build()))
                                .assignable(allOf(vampireWith("tha"), hasSect(Sect.ANARCH)))));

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
                                .delayReplacementAfterCombat()
                                .assignable(isMinion())));

        add(cards, donnybrook("100576"));

        add(cards, dragonsBreathRounds("100580"));

        add(cards, drainEssence("100582"));

        add(cards, CardBuilder.create("100585")
                        .name("Drawing Out the Beast")
                        .type("Combat")
                        .frenzy()
                        .disciplines("ani")
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.drawingOutTheBeastEffect("100585:inf", false))
                                .assignable(vampireWith("ani"))
                                .usable(allOf(
                                        LibraryCombatHelpers::isOpposingCombatantVampire,
                                        opposingCombatantCanBeAffectedByFrenzy(),
                                        (game, subject) -> game != null && subject != null
                                                && !subject.isUsedInCombat("100585")
                                                && game.view().currentCombat()
                                                        .filter(c -> c.round() == 1)
                                                        .isPresent()))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombat("100585"))))
                        .gameAction(GameActionDefinitionBuilder.create()
                                .combat(LibraryCombatHelpers.drawingOutTheBeastEffect("100585:sup", true))
                                .assignable(vampireWithSuperior("ani"))
                                .usable(allOf(
                                        LibraryCombatHelpers::isOpposingCombatantVampire,
                                        opposingCombatantCanBeAffectedByFrenzy(),
                                        (game, subject) -> game != null && subject != null
                                                && !subject.isUsedInCombat("100585")
                                                && game.view().currentCombat()
                                                        .filter(c -> c.round() == 1)
                                                        .isPresent()))
                                .usable(StandardGameActions.handProviderUsable())
                                .evaluate((game, av) -> av.subject().ifPresent(s -> s.markUsedInCombat("100585")))));

        add(cards, dustToDust("100596"));

        add(cards, CardBuilder.create("100597")
                        .name("Dust Up")
                        .type("Combat")
                        .sect(Sect.ANARCH)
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

        add(cards, earthSwords("100602"));

        add(cards, earthshock("100604"));

        add(cards, eldritchGlimmer("100624"));

        add(cards, entombment("100651"));

        add(cards, eruptionOfVitae("100659"));

        add(cards, evilEye("100668"));

        add(cards, expiate("100674"));

        add(cards, exudingBlood("100677"));

        add(cards, eyeOfUnforgivingHeaven("100679"));
    }

    /**
     * Registers part 3 of CombatCardsCtoE (1 cards).
     *
     * @param cards destination map keyed by card ID
     */
    public static void registerPart3(Map<String, Card> cards) {
        add(cards, eyesOfBlades("100681"));
    }

private static final String EQUIPMENT_TYPE = "Equipment";

private static List<View> attachedMeleeWeapons(View minion) {
        return minion.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false))
                .toList();
    }

/**
     * Builds {@code Call the Lamprey} ({@code 100281}): close range; {@code [obt]} steal 1 life from opposing ally;
     * {@code [OBT]} steal 1 blood/life from opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder callTheLamprey(String id) {
        return CombatCardHelpers.combatCard(id, "Call the Lamprey", "obt", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.stealBloodEffect(id + ":inf", 1, CombatCardHelpers.CLOSE_ONLY, true), "obt", false, 0, opposingIsAlly()))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.stealBloodEffect(id + ":sup", 1, CombatCardHelpers.CLOSE_ONLY, true), "obt", true, 0, null));
    }

/**
     * Builds {@code Call the Wild Hunt} ({@code 100282}): before range; {@code [ani][pro]}
     * immune to frenzy cards this combat (once/combat); {@code [ANI][PRO]} as above, and during
     * initial strike resolution may burn X animals from hand to inflict X ranged damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder callTheWildHunt(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Call the Wild Hunt", "ani pro", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    combat.blockFrenzyForMinion(sid);
                                }))
                                .build())
                        .assignable(vampireWithAll("ani", "pro"))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    combat.blockFrenzyForMinion(sid);
                                    eff.set(Attributes.COUNTERS, 1);
                                }))
                                .onStrikeResolve((game, combat, eff) -> {
                                    if (eff.optionalInteger(Attributes.COUNTERS, 0) <= 0) {
                                        return;
                                    }
                                    eff.set(Attributes.COUNTERS, 0);
                                    UUID sid = eff.subjectId().orElse(null);
                                    if (sid == null) {
                                        return;
                                    }
                                    int burned = 0;
                                    String raw = eff.optionalString(Attributes.TARGET_CARD).orElse("");
                                    for (String token : raw.split(",")) {
                                        String trimmed = token.trim();
                                        if (trimmed.isEmpty()) {
                                            continue;
                                        }
                                        try {
                                            UUID cid = UUID.fromString(trimmed);
                                            Optional<View> opt = LibraryCardSupport.findView(game, cid);
                                            if (opt.isPresent() && opt.get() instanceof CardView cv
                                                    && cv.region() == Region.HAND) {
                                                cv.moveTo(Region.ASH_HEAP);
                                                burned++;
                                            }
                                        } catch (IllegalArgumentException ignored) {
                                            // Ignore non-UUID tokens
                                        }
                                    }
                                    if (burned > 0) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(combat.opposingMinionId(sid))
                                                .sourceKind(DamageSourceKind.CARD)
                                                .sourceEntityId(sid)
                                                .sourceCardId(id)
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(burned)
                                                .build());
                                    }
                                })
                                .build())
                        .assignable(vampireWithAllSuperior("ani", "pro"))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerCombat(id)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 7)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .filter(CombatCardsCtoE::isAnimalCard)
                                        .map(View::id)
                                        .toList())
                                .build()));
    }

private static boolean cancelWindowParentIsCombatStrikeByOpponent(Game game, View subject) {
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (parent == null
                || subject.controllerId().equals(parent.controllerId())
                || parent.actionType() != GameActionType.COMBAT) {
            return false;
        }
        return parent.definition().combatEffectDefinition()
                .flatMap(CombatEffectDefinition::strikeDefinition)
                .isPresent();
    }

/**
     * Builds {@code Caseless Rounds} ({@code 100304}): 1 pool; Ammo; before resolution of a
     * gun's strike; once each round when bearer strikes with this gun, bearer gets an optional
     * additional strike (limited) with this gun (max 1 ammo per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder caselessRounds(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Caseless Rounds", null, null, 0, false, false, false)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    CombatCardHelpers.findSubjectGun(game, combat, sid).ifPresent(gun -> {
                                        combat.markCombatUsedAction("ammo:" + gun.id());
                                        eff.set(Attributes.TARGET_CARD, gun.id());
                                        if (combat.canGainLimitedAdditionalStrike(sid)) {
                                            combat.addLimitedAdditionalStrike(sid);
                                            combat.markRoundUsedAction(sid + ":" + id);
                                        }
                                    });
                                }))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID gunId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
                                    boolean usedGun = gunId != null && combat.declaredStrike(sid)
                                            .flatMap(DeclaredStrike::optionalWeaponCardId)
                                            .map(gunId::equals)
                                            .orElse(false);
                                    if (usedGun && !combat.hasRoundUsedAction(sid + ":" + id)
                                            && combat.canGainLimitedAdditionalStrike(sid)) {
                                        combat.addLimitedAdditionalStrike(sid);
                                        combat.markRoundUsedAction(sid + ":" + id);
                                    }
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), canPayPool(1), CombatCardHelpers.hasUnusedAmmoGun())));
    }

/**
     * Builds {@code Cauldron of Blood} ({@code 100309}): cost 1, not round 1; {@code [tha]} hand +2; {@code [THA]} hand +4.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cauldronOfBlood(String id) {
        return CombatCardHelpers.combatCard(id, "Cauldron of Blood", "tha", 1)
                .gameAction(CombatCardHelpers.discOption(handStrikeEffect(id + ":inf", 2, false), "tha", false, 1, thaRoundAtLeast(2)))
                .gameAction(CombatCardHelpers.discOption(handStrikeEffect(id + ":sup", 4, false), "tha", true, 1, thaRoundAtLeast(2)));
    }

/**
     * Builds {@code Chameleon's Colors} ({@code 100321}): cost 1; {@code [ani]} maneuver;
     * {@code [spi]} press, or maneuver with optional press; {@code [SPI]} long range S:CE
     * continuing non-bleed actions as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder chameleonsColors(String id) {
        CombatEffectDefinition.Builder spiManPress = CombatEffectDefinition.builder(id + ":spi_man")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return CombatCardHelpers.combatCard_Wave9(id, "Chameleon's Colors", "spi ani", 1)
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.maneuverEffect(id + ":ani", CombatRangeDirection.EITHER), "ani", false, 1, null))
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.pressEffect(id + ":spi_press", PressDirection.EITHER), "spi", false, 1, null))
                .gameAction(LibraryCardSupport.discOption(spiManPress, "spi", false, 1, null))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.sceContinueActionEffect(id + ":sup", CombatCardHelpers.LONG_ONLY, false, true),
                        "spi", true, 1, CombatCardHelpers.atRange(CombatRange.LONG)));
    }

/**
     * Builds {@code Channeling the Beast} ({@code 100328}): cost 1; hand strike or melee weapon strike at +1 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder channelingTheBeast(String id) {
        return CombatCardHelpers.combatCard(id, "Channeling the Beast", null, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeBonusStrikeEffect(id + ":strike", 1))
                        .assignable(isMinion())
                        .usable(canPayBlood(1)));
    }

/**
     * Builds {@code Charismatic Aura} ({@code 100333}): {@code [aus][pre]} burn 1 blood to cancel
     * a strike card or grapple card played by the opposing minion (max 1/round at basic);
     * {@code [AUS][PRE]} Strike: combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder charismaticAura(String id) {
        return CombatCardHelpers.combatCard(id, "Charismatic Aura", "aus pre", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireWithAll("aus", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.notUsedThisRound(id),
                                opposingPlayingStrikeOrGrapple()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> {
                                StandardGameActions.payBlood(s, 1);
                                game.view().currentCombat()
                                        .ifPresent(c -> c.markRoundUsedAction(s.id() + ":" + id));
                            });
                            av.cancelParent();
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.sceEffect(id + ":sup", CombatCardHelpers.BOTH_RANGES))
                        .assignable(vampireWithAllSuperior("aus", "pre")));
    }

/**
     * Builds {@code Chave de Braço} ({@code 102373}): Grapple; {@code [pot]} Strike: hand strike
     * +2 damage; {@code [POT]} as above, and at end of round at close range if inflicted more
     * damage, attach to opposing minion (-2 strength; burn 2 blood or 1 life to burn this card).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder chaveDeBraco(String id) {
        return CombatCardHelpers.combatCard(id, "Chave de Braço", "pot", null, 0, false)
                .grapple()
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -2, "Chave de Braço (-2 strength)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pot")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(CombatCardHelpers.handStrikeDefinition(id + ":pot:s", id, 2))
                                .build())
                        .assignable(vampireWith("pot"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":POT")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(CombatCardHelpers.handStrikeDefinition(id + ":POT:s", id, 2))
                                .onRoundEnd((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    if (combat.range() == CombatRange.CLOSE) {
                                        CombatCardHelpers.attachCombatCardToTarget_Wave23(game, eff, combat.opposingMinionId(sid), c -> { });
                                    }
                                }))
                                .build())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(isReady()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_self")
                        .name("Chave de Braço: Burn 2 Blood or 1 Life to Burn This Card")
                        .use()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())
                                && (isAlly().test(game, subject)
                                        ? subject.optionalInteger(Attributes.LIFE, 0) >= 1
                                        : subject.optionalInteger(Attributes.BLOOD, 0) >= 2))
                        .evaluate((game, av) -> av.subject().ifPresent(host -> {
                            if (isAlly().test(game, host)) {
                                host.set(Attributes.LIFE, host.optionalInteger(Attributes.LIFE, 1) - 1);
                            } else {
                                StandardGameActions.payBlood(host, 2);
                            }
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                        })));
    }

/**
     * Builds {@code Chiram's Hold} ({@code 100343}): 1 blood; before range in combat with acting
     * minion -> attach to acting minion's controller (max 1) and move a combat card from their ash
     * heap onto it (+1 blood cost for that combat card).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder chiramsHold(String id) {
        return CombatCardHelpers.combatCard(id, "Chiram's Hold", null, null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":hold")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
                                    CombatCardHelpers.attachCombatCardToTarget_Wave23(game, eff, oppCtrl.id(), card -> {
                                        card.set(Attributes.CONTROLLER, oppCtrl.id());
                                        eff.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(cid -> CombatCardHelpers.findView_Wave23(game, cid))
                                                .ifPresent(ashCard -> {
                                                    if (ashCard instanceof CardView cv) {
                                                        cv.moveTo(Region.IN_PLAY);
                                                        card.attachView(cv);
                                                        card.set(Attributes.OPTION,
                                                                cv.optionalString(Attributes.CARD_ID).orElse(""));
                                                    }
                                                });
                                    });
                                }))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1), (game, subject) -> game.view().currentCombat()
                                .map(c -> !subject.id().equals(c.actingMinionId())
                                        && !CombatCardHelpers.hasAttachedCard(game.view().player(c.actingMinion().controllerId()), id)
                                        && !CombatCardHelpers.combatCardsInAshHeap(game.view().player(c.actingMinion().controllerId()))
                                                .isEmpty())
                                .orElse(false)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().view().currentCombat()
                                        .map(c -> CombatCardHelpers.combatCardsInAshHeap(
                                                av.game().view().player(c.actingMinion().controllerId()))
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

/**
     * Builds {@code Circle} ({@code 100349}): requires Flight; press, and if another round of
     * combat occurs, grants 1 optional maneuver during that next round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder circle(String id) {
        String nextManId = id + ":next_man";
        return CombatCardHelpers.combatCard_Wave9(id, "Circle", "fli", 0)
                .combatEffect(CombatEffectDefinition.builder(nextManId)
                        .duration(CombatEffectDuration.COMBAT)
                        .initialUses(1)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .onRoundEnd((game, combat, eff) -> {
                            int targetRound = eff.optionalInteger(Attributes.COUNTERS, 0);
                            if (combat.round() >= targetRound) {
                                game.removeEntity(eff.id());
                                combat.reconcile();
                            }
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onRoundEnd((game, combat, eff) -> {
                                    if (combat.pressContinues()) {
                                        eff.subjectId().ifPresent(subId -> {
                                            CombatEffectView man = CombatCardHelpers.attachCombatSubEffect_Wave9(
                                                    game, combat, nextManId, CombatEffectDuration.COMBAT, subId, 1);
                                            man.set(Attributes.COUNTERS, combat.round() + 1);
                                        });
                                    }
                                }))
                        .assignable(allOf(isMinion(), CombatCardHelpers.hasFlight())));
    }

private static EntityChoiceArgument circleEquipmentArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject()
                        .map(s -> sameCircleEquipments(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

/**
     * Builds {@code Cleave} ({@code 100358}): {@code [ven]} Combat — choose an existing melee
     * weapon on this Imbued (+1 damage, burn at end of combat) OR spend 1 conviction to attach
     * this card as a melee weapon dealing {@code strength + 1} damage and burn it at end of
     * combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cleave(String id) {
        return CardBuilder.create(id)
                .name("Cleave")
                .type("Combat")
                .disciplines("ven")
                .weapon(WeaponDefinition.builder(StrikeDefinition.handStrikeBonus(
                        id + ":weapon_strike", 1, DamageType.NORMAL, false, false, false))
                        .weaponType(WeaponDefinition.WeaponType.MELEE)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create(id + ":enhance")
                        .name("Cleave: Enhance Melee Weapon (+1 Damage)")
                        .combat(CombatEffectDefinition.builder(id + ":enhance")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .delta(Attributes.STRENGTH, 1, "+1 melee weapon damage from Cleave")
                                .onCombatEnd((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .ifPresent(w -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, w);
                                            game.reconcile();
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD, EntityType.PERMANENT)
                                .regions(Region.IN_PLAY)
                                .candidates(av -> av.subject()
                                        .map(s -> attachedMeleeWeapons(s).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(imbuedWith("ven"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable((game, subject) -> subject != null && !attachedMeleeWeapons(subject).isEmpty()))
                .gameAction(GameActionDefinitionBuilder.create(id + ":conjure")
                        .name("Cleave: Spend 1 Conviction for Melee Weapon")
                        .combat(CombatEffectDefinition.builder(id + ":conjure")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .onCombatEnd((game, combat, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .filter(game::hasView)
                                        .map(game::getView)
                                        .filter(View::isInPlay)
                                        .ifPresent(w -> {
                                            StandardGameActions.burnPermanentToAshHeap(game, w);
                                            game.reconcile();
                                        })))
                        .assignable(imbuedWith("ven"))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(canPayConviction(1))
                        .evaluate((game, av) -> {
                            View subject = av.subject().orElse(null);
                            View card = av.provider().orElse(null);
                            if (subject == null || card == null) {
                                return;
                            }
                            StandardGameActions.payConviction(subject, 1);
                            card.moveTo(Region.IN_PLAY);
                            subject.attachView(card);
                            game.reconcile();
                        }));
    }

/**
     * Builds {@code Clockwerx} ({@code 100363}): Blood Brother; {@code [san]} before range
     * determined / {@code [SAN]} any time during combat: move an equipment from a ready Blood
     * Brother of the same circle to this Blood Brother in combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder clockwerx(String id) {
        BiPredicate<Game, View> hasCircleEquipment = (game, subject) -> !sameCircleEquipments(game, subject).isEmpty();
        return CombatCardHelpers.combatCard_Wave19(id, "Clockwerx", "san", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(clockwerxEffect(id + ":san", CombatStep.BEFORE_RANGE))
                        .assignable(vampireWith("san"))
                        .usable(allOf(isReady(), hasClan(CombatCardHelpers.BLOOD_BROTHER_CLAN), hasCircleEquipment))
                        .argument(circleEquipmentArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(clockwerxEffect(id + ":SAN",
                                CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                CombatStep.PRESS))
                        .assignable(vampireWithSuperior("san"))
                        .usable(allOf(isReady(), hasClan(CombatCardHelpers.BLOOD_BROTHER_CLAN), hasCircleEquipment))
                        .argument(circleEquipmentArg()));
    }

private static CombatEffectDefinition clockwerxEffect(String defId, CombatStep... steps) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(steps)
                .onAttach((game, combat, eff) -> {
                    UUID sid = eff.subjectId().orElse(null);
                    UUID eqId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
                    if (sid != null && eqId != null) {
                        LibraryCardSupport.findView(game, eqId).ifPresent(eq -> {
                            eq.set(Attributes.ATTACHED_TO, sid);
                            game.reconcile();
                        });
                    }
                })
                .build();
    }

/**
     * Builds {@code Coagulate Blood} ({@code 100368}): {@code [qui]} 1R (+1 vs ally); {@code [QUI]} 2R (+1 vs ally).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder coagulateBlood(String id) {
        return CombatCardHelpers.combatCard(id, "Coagulate Blood", "qui", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 1, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, true), "qui", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 2, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, true), "qui", true, 0, null));
    }

/**
     * Builds {@code Cobra Fangs} ({@code 100370}): 1 blood; {@code [ser]} hand strike, burn
     * opposing ally after combat if damage inflicted; {@code [SER]} as above, and opposing vampire
     * goes to torpor during their next unlock phase if damage inflicted.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder cobraFangs(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Cobra Fangs", "ser", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(cobraFangsEffect(id + ":ser", id, false))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(cobraFangsEffect(id + ":SER", id, true))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

private static CombatEffectDefinition cobraFangsEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.HAND_STRIKE)
                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()));
                            if (dmg > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(dmg)
                                        .build());
                                combat.attachedEffects().stream()
                                        .filter(e -> defId.equals(e.definition().id()))
                                        .findFirst()
                                        .ifPresent(e -> e.set(Attributes.TARGET_MINION, oppId));
                            }
                        })
                        .build())
                .onCombatEnd((game, combat, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                        .flatMap(oid -> LibraryCardSupport.findView(game, oid))
                        .filter(View::isInPlay)
                        .ifPresent(opp -> {
                            if (isAlly().test(game, opp)) {
                                StandardGameActions.burnPermanentToAshHeap(game, opp);
                            } else if (superior && isVampire().test(game, opp)) {
                                opp.set(Attributes.OPTION, "cobraFangsTorpor");
                            }
                        }))
                .build();
    }

/**
     * Builds {@code Cold Aura} ({@code 100376}): cost 1, before range; {@code [nec]} set range to long;
     * {@code [NEC]} set range to long with optional press to end.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder coldAura(String id) {
        CombatEffectDefinition.Builder inf = CombatCardHelpers.setRangeEffect(id + ":inf", CombatRange.LONG, 0, null);
        CombatEffectDefinition.Builder sup = CombatCardHelpers.setRangeEffect(id + ":sup", CombatRange.LONG, 0, PressDirection.END);
        return CombatCardHelpers.combatCard(id, "Cold Aura", "nec", 1)
                .gameAction(CombatCardHelpers.discOption(inf, "nec", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(sup, "nec", true, 1, null));
    }

/**
     * Builds {@code Collapse the Arches} ({@code 100377}): blocking vampire of a directed action,
     * long range only; {@code [tha]} 2R + optional press; {@code [vis]} 4R undodgeable;
     * {@code [VIS]} 4R undodgeable + first strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder collapseTheArches(String id) {
        BiPredicate<Game, View> cond = allOf(isBlockingDirectedAction(), CombatCardHelpers.atRange(CombatRange.LONG));
        CombatEffectDefinition.Builder thaEff = CombatEffectDefinition.builder(id + ":tha")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":tha", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.LONG_ONLY)
                        .fixedDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver(CombatCardHelpers.fixedDamageResolver(2, DamageType.NORMAL, false, false))
                        .build())
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return CombatCardHelpers.combatCard_Wave9(id, "Collapse the Arches", "vis tha", 0)
                .gameAction(LibraryCardSupport.discOption(thaEff, "tha", false, 0, cond))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.fixedStrikeEffect(id + ":vis", 4, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, true, false, false),
                        "vis", false, 0, cond))
                .gameAction(LibraryCardSupport.discOption(
                        CombatCardHelpers.fixedStrikeEffect(id + ":sup", 4, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, true, true, false),
                        "vis", true, 0, cond));
    }

/**
     * Builds {@code Compress} ({@code 100389}): cost 2; {@code [pot]} hand strike +2; {@code [thn]} 2 agg; {@code [THN]} 3 agg.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder compress(String id) {
        return CombatCardHelpers.combatCard(id, "Compress", "thn pot", 2)
                .gameAction(CombatCardHelpers.discOption(handStrikeEffect(id + ":pot", 2, false), "pot", false, 2, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":thn", 2, DamageType.AGGRAVATED, CombatCardHelpers.CLOSE_ONLY, false, false, null, false), "thn", false, 2, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 3, DamageType.AGGRAVATED, CombatCardHelpers.CLOSE_ONLY, false, false, null, false), "thn", true, 2, null));
    }

/**
     * Builds {@code Concealed Weapon} ({@code 100392}): before range is determined; equip this
     * minion with a non-unique weapon card from hand (pool cost &lt; 3, non-aggravated, &lt; 4
     * damage), paying costs as normal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder concealedWeapon(String id) {
        BiPredicate<Game, View> hasEligibleWeapon = (game, subject) -> !concealedWeaponsInHand(game, subject).isEmpty();
        return CombatCardHelpers.combatCard_Wave19(id, "Concealed Weapon", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":equip")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> equipWeaponFromHand(game, eff))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasEligibleWeapon))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .candidates(av -> av.subject()
                                        .map(s -> concealedWeaponsInHand(av.game(), s).stream()
                                                .map(View::id)
                                                .toList())
                                        .orElse(List.of()))
                                .build()));
    }

private static List<CardView> concealedWeaponsInHand(Game game, View subject) {
        return weaponsInHand(game, subject).stream()
                .filter(c -> c.optionalCard().map(card -> {
                    if (card.isUnique()) {
                        return false;
                    }
                    int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
                    if (poolCost >= 3) {
                        return false;
                    }
                    WeaponDefinition wd = card.weaponDefinition().orElse(null);
                    if (wd == null) {
                        return false;
                    }
                    StrikeDefinition sd = wd.strike();
                    if (sd.damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)) {
                        return false;
                    }
                    return sd.fixedDamage().orElse(0) < 4;
                }).orElse(false))
                .toList();
    }

/**
     * Builds {@code Conflagration} ({@code 100403}): cost 1; {@code [pot]} 2R; {@code [dai]} 1R agg; {@code [DAI]} 2R agg.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder conflagration(String id) {
        return CombatCardHelpers.combatCard(id, "Conflagration", "dai pot", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":pot", 2, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "pot", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":dai", 1, DamageType.AGGRAVATED, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "dai", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 2, DamageType.AGGRAVATED, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "dai", true, 1, null));
    }

/**
     * Builds {@code Conquer the Beast} ({@code 100408}): before range round 1; {@code [ani]} put
     * in play with 3 counters, equipment forbidden, mandatory press to continue each press step
     * burning 1 counter; {@code [ANI]} optional press to continue; burns at end of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder conquerTheBeast(String id) {
        BiPredicate<Game, View> round1 = (g, s) -> g.view().currentCombat()
                .map(c -> c.round() == 1).orElse(false);
        return CombatCardHelpers.combatCard(id, "Conquer the Beast", "ani", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(conquerTheBeastEffect(id + ":ani", CombatGrantObligation.MANDATORY))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), round1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(conquerTheBeastEffect(id + ":ANI", CombatGrantObligation.OPTIONAL))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(isReady(), round1)));
    }

private static CombatEffectDefinition conquerTheBeastEffect(String defId, CombatGrantObligation obligation) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .equipmentForbidden(true)
                .pressGrant(PressGrant.builder("conquer_press")
                        .direction(PressDirection.CONTINUE)
                        .obligation(obligation)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid ->
                        CombatCardHelpers.attachCombatCardToTarget_Wave23(game, eff, sid, card -> card.set(Attributes.COUNTERS, 3))))
                .onPressStep((game, combat, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                        .flatMap(cid -> CombatCardHelpers.findView_Wave23(game, cid))
                        .filter(View::isInPlay)
                        .ifPresent(card -> {
                            int rem = card.optionalInteger(Attributes.COUNTERS, 1) - 1;
                            if (rem <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            } else {
                                card.set(Attributes.COUNTERS, rem);
                            }
                        }))
                .onCombatEnd((game, combat, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                        .flatMap(cid -> CombatCardHelpers.findView_Wave23(game, cid))
                        .filter(View::isInPlay)
                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                .build();
    }

/**
     * Builds {@code Coordinate Attacks} ({@code 100423}): non-combatant ready unlocked Blood
     * Brother of same circle; {@code [san]} at end of round if opponent is still ready, lock and
     * queue follow-up combat (opponent cannot play strike cards round 1); {@code [SAN]} also grants
     * optional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder coordinateAttacks(String id) {
        BiPredicate<Game, View> eligible = (g, s) -> CombatCardHelpers.findSameCircleCombatant(g, s)
                .flatMap(bb -> g.view().currentCombat()
                        .map(c -> g.getView(c.opposingMinionId(bb.id())))
                        .filter(opp -> isReady().test(g, opp)))
                .isPresent();
        return CombatCardHelpers.combatCard(id, "Coordinate Attacks", "san", CombatCardHelpers.BLOOD_BROTHER_CLAN, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(coordinateAttacksEffect(id + ":san", false))
                        .assignable(allOf(vampireOfClan(CombatCardHelpers.BLOOD_BROTHER_CLAN), vampireWith("san")))
                        .usable(allOf(isReadyAndUnlocked(), eligible)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(coordinateAttacksEffect(id + ":SAN", true))
                        .assignable(allOf(vampireOfClan(CombatCardHelpers.BLOOD_BROTHER_CLAN), vampireWithSuperior("san")))
                        .usable(allOf(isReadyAndUnlocked(), eligible)));
    }

private static CombatEffectDefinition coordinateAttacksEffect(String defId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.PRESS)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    View self = game.getView(sid);
                    self.set(Attributes.LOCKED, true);
                    self.set(Attributes.OPTION, superior ? "coordinateAttacks:SAN" : "coordinateAttacks:san");
                }))
                .build();
    }

/**
     * Builds {@code Crawling Chamber} ({@code 100439}): {@code [tha]} maneuver to long;
     * {@code [vis]} maneuver or press; {@code [VIS]} before range, max 1/combat: opposing minion
     * takes 1R damage each round during the press step.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder crawlingChamber(String id) {
        return CombatCardHelpers.combatCard_Wave9(id, "Crawling Chamber", "vis tha", 0)
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.maneuverEffect(id + ":tha", CombatRangeDirection.LONG), "tha", false, 0, null))
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.maneuverEffect(id + ":vis_man", CombatRangeDirection.EITHER), "vis", false, 0, null))
                .gameAction(LibraryCardSupport.discOption(CombatCardHelpers.pressEffect(id + ":vis_press", PressDirection.EITHER), "vis", false, 0, null))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subject()
                                        .ifPresent(s -> combat.markCombatUsedAction(s.id() + ":" + id)))
                                .onPressStep((game, combat, eff) -> eff.subjectId().ifPresent(subId ->
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(combat.opposingMinionId(subId))
                                                .sourceKind(DamageSourceKind.CARD)
                                                .sourceEntityId(eff.id())
                                                .sourceCardId(id)
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(1)
                                                .build()))),
                        "vis", true, 0, CombatCardHelpers.notUsedThisCombat_Wave9(id)));
    }

/**
     * Builds {@code Creeping Infection} ({@code 100443}): 1 blood; {@code [thn]} hand strike and
     * attach to opposing minion (when striking vampire announces an action, burn to forbid block);
     * {@code [THN]} as above, and striking vampire gets +1 bleed vs attached minion's controller.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder creepingInfection(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Creeping Infection", "thn", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(creepingInfectionEffect(id + ":thn", id, false))
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(creepingInfectionEffect(id + ":THN", id, true))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":forbid_block")
                        .name("Creeping Infection: Burn to Forbid Block")
                        .modifier(ActionEffectDefinition.modifier()
                                .asActionIsAnnounced()
                                .forbidsBlock((game, action, eff, blocker) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .map(blocker.id()::equals)
                                        .orElse(false))
                                .onAttach((game, action, eff) -> {
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> LibraryCardSupport.findView(game, cid))
                                            .ifPresent(card -> {
                                                card.attachedToId().ifPresent(
                                                        hostId -> eff.set(Attributes.TARGET_MINION, hostId));
                                                StandardGameActions.burnPermanentToAshHeap(game, card);
                                            });
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.optionalId(Attributes.TARGET_MINION).orElse(null),
                                        subject.id())));
    }

private static CombatEffectDefinition creepingInfectionEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.HAND_STRIKE)
                        .allowedRanges(LibraryCardSupport.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()));
                            if (dmg > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(dmg)
                                        .build());
                            }
                            CombatCardHelpers.attachCombatCardToTarget(game, source, oppId, card -> {
                                card.set(Attributes.CONTROLLER, striker.controllerId());
                                card.set(Attributes.TARGET_MINION, striker.id());
                                if (superior) {
                                    card.set(Attributes.COUNTERS, 1);
                                }
                            });
                        })
                        .build())
                .build();
    }

/**
     * Builds {@code Crimson Fury} ({@code 100447}): {@code [ani]} Combat / Reaction (1 blood) —
     * only usable when this vampire is being diablerized (usable locked or in torpor).
     * {@code [ani]} cancel the diablerie and the diablerist burns 1 blood;
     * {@code [ANI]} burn both the diablerist and this vampire (diablerie still succeeds).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder crimsonFury(String id) {
        return CardBuilder.create(id)
                .name("Crimson Fury")
                .type("Combat / Reaction")
                .disciplines("ani")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_reaction")
                        .name("Crimson Fury [ani]: Cancel Diablerie")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.set(Attributes.DIABLERIE_CANCELED, true);
                                    action.actingMinion().ifPresent(diablerist -> StandardGameActions.payBlood(diablerist, 1));
                                    game.view().appendCurrentActionLogDetail(
                                            "Crimson Fury [ani]: diablerie canceled, diablerist burns 1 blood");
                                }))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(canPayBlood(1), CombatCardHelpers::isBeingDiablerizedInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_reaction")
                        .name("Crimson Fury [ANI]: Burn Both Vampires")
                        .reaction(ActionEffectDefinition.reaction()
                                .onAttach((game, action, eff) -> {
                                    action.set(Attributes.BURN_DIABLERIST_ON_SUCCESS, true);
                                    game.view().appendCurrentActionLogDetail(
                                            "Crimson Fury [ANI]: both diablerist and victim will burn");
                                }))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(canPayBlood(1), CombatCardHelpers::isBeingDiablerizedInAction)))
                .gameAction(GameActionDefinitionBuilder.create(id + ":inf_combat")
                        .name("Crimson Fury [ani] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":inf_combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(vamp -> {
                                    combat.removePendingRegionChange(vamp.id());
                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                            vamp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                    UUID oppId = combat.opposingMinionId(vamp.id());
                                    if (oppId != null && game.hasView(oppId)) {
                                        StandardGameActions.payBlood(game.getView(oppId), 1);
                                    }
                                })))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(canPayBlood(1), (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.isBeingBurned(subject.id()))
                                        .orElse(false))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":sup_combat")
                        .name("Crimson Fury [ANI] (Combat)")
                        .combat(CombatEffectDefinition.builder(id + ":sup_combat")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(vamp -> {
                                    UUID oppId = combat.opposingMinionId(vamp.id());
                                    if (oppId != null) {
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    }
                                })))
                        .assignable(vampireWithSuperior("ani"))
                        .usable(allOf(canPayBlood(1), (game, subject) -> subject != null
                                && game.view().currentCombat()
                                        .map(c -> c.isBeingBurned(subject.id()))
                                        .orElse(false))));
    }

/**
     * Builds {@code Dagon's Call} ({@code 100488}): 1 blood, max 1/combat; {@code [qui]} Strike:
     * hand strike (close range), opposing minion takes 1 unpreventable environmental damage during
     * press step each round this combat; {@code [QUI]} hand strike is at +1 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dagonsCall(String id) {
        String envId = id + ":env";
        return CombatCardHelpers.combatCard(id, "Dagon's Call", "qui", null, 1, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(envId)
                        .duration(CombatEffectDuration.COMBAT)
                        .onPressStep((game, combat, eff) -> eff.subjectId().ifPresent(selfId -> {
                            UUID oppId = combat.opposingMinionId(selfId);
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(oppId)
                                    .sourceKind(DamageSourceKind.CARD)
                                    .sourceEntityId(selfId)
                                    .sourceCardId(id)
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(1)
                                    .unpreventable(true)
                                    .build());
                        })))
                .gameAction(CombatCardHelpers.discOption_Wave15(dagonsCallStrike(id + ":inf", id, envId, 0),
                        "qui", false, 1, allOf(CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE), CombatCardHelpers.notUsedThisCombat(id))))
                .gameAction(CombatCardHelpers.discOption_Wave15(dagonsCallStrike(id + ":sup", id, envId, 1),
                        "qui", true, 1, allOf(CombatCardHelpers.atRange_Wave15(CombatRange.CLOSE), CombatCardHelpers.notUsedThisCombat(id))));
    }

private static CombatEffectDefinition.Builder dagonsCallStrike(
            String defId, String cardId, String envId, int bonus) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> combat.markCombatUsedAction(s + ":" + cardId)))
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.HAND_STRIKE)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .bonusDamage(bonus)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() != StrikeKind.DODGE) {
                                int dmg = Math.max(0, combat.effectiveStrength(striker.id()) + bonus);
                                if (dmg > 0) {
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(combat.opposingMinionId(striker.id()))
                                            .sourceKind(DamageSourceKind.MINION)
                                            .sourceEntityId(striker.id())
                                            .sourceCardId(cardId)
                                            .damageType(combat.handStrikeDamageType(striker.id()))
                                            .initialAmount(dmg)
                                            .build());
                                }
                                CombatCardHelpers.attachCombatSubEffect(game, combat, envId, CombatEffectDuration.COMBAT, striker.id(), -1);
                            }
                        })
                        .build());
    }

/**
     * Builds {@code Dam the Heart's River} ({@code 100489}): Frenzy; before range (once/combat);
     * {@code [qui]} each strike or damaging effect against opposing minion inflicts +1 damage;
     * {@code [QUI]} as above, and opposing minion's strikes cost +1 blood or life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder damTheHeartsRiver(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Dam the Heart's River", "qui", null, 0, false, true, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(damTheHeartsRiverEffect(id + ":qui", id, false))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(damTheHeartsRiverEffect(id + ":QUI", id, true))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), CombatCardHelpers.oncePerCombat(id))));
    }

private static CombatEffectDefinition damTheHeartsRiverEffect(String defId, String cardId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + cardId)))
                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    UUID oppId = combat.opposingMinionId(sid);
                    for (DamagePacket p : combat.pendingDamagePackets()) {
                        if (oppId.equals(p.targetMinionId()) && p.initialAmount() > 0) {
                            combat.updateDamagePacket(DamagePacket.builder()
                                    .packetId(p.packetId())
                                    .targetMinionId(p.targetMinionId())
                                    .sourceKind(p.sourceKind())
                                    .sourceEntityId(p.sourceEntityId())
                                    .sourceCardId(p.optionalSourceCardId().orElse(null))
                                    .damageType(p.damageType())
                                    .initialAmount(p.initialAmount() + 1)
                                    .preventedAmount(p.preventedAmount())
                                    .fortitudeUnpreventable(p.fortitudeUnpreventable())
                                    .unpreventable(p.unpreventable())
                                    .build());
                        }
                    }
                }));
        if (superior) {
            b.costModifier(ctx -> {
                if (ctx == null || ctx.game() == null || ctx.payingMinion() == null
                        || ctx.actionType() != GameActionType.COMBAT) {
                    return CostModifier.CostDelta.ZERO;
                }
                CombatView c = ctx.game().view().currentCombat().orElse(null);
                if (c == null || !c.isCombatant(ctx.payingMinion().id())) {
                    return CostModifier.CostDelta.ZERO;
                }
                UUID oppId = c.opposingMinionId(ctx.payingMinion().id());
                boolean affected = c.attachedEffects().stream()
                        .anyMatch(e -> defId.equals(e.definition().id())
                                && e.subjectId().map(oppId::equals).orElse(false));
                return affected ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
            });
        }
        return b.build();
    }

/**
     * Builds {@code Dark Steel} ({@code 100495}): before range, max 1/combat;
     * {@code [obt][pot]} opposing minion takes 1 environmental damage each round during normal
     * strike resolution at close range + 1 optional maneuver to close this round;
     * {@code [OBT][POT]} same for 2 environmental damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder darkSteel(String id) {
        String manId = id + ":man_close";
        return CombatCardHelpers.combatCard_Wave9(id, "Dark Steel", "obt pot", 0)
                .combatEffect(CombatEffectDefinition.builder(manId)
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.CLOSE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(darkSteelEffect(id + ":inf", id, manId, 1))
                        .assignable(allOf(vampireWith("obt"), vampireWith("pot")))
                        .usable(CombatCardHelpers.notUsedThisCombat_Wave9(id)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(darkSteelEffect(id + ":sup", id, manId, 2))
                        .assignable(allOf(vampireWithSuperior("obt"), vampireWithSuperior("pot")))
                        .usable(CombatCardHelpers.notUsedThisCombat_Wave9(id)));
    }

private static CombatEffectDefinition.Builder darkSteelEffect(
            String defId, String cardId, String manId, int envDamage) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    combat.markCombatUsedAction(s.id() + ":" + cardId);
                    CombatCardHelpers.attachCombatSubEffect_Wave9(game, combat, manId, CombatEffectDuration.ROUND, s.id(), -1);
                }))
                .onStrikeResolve((game, combat, eff) -> {
                    if (combat.range() != CombatRange.CLOSE) {
                        return;
                    }
                    eff.subjectId().ifPresent(subId -> combat.addPendingDamagePacket(DamagePacket.builder()
                            .packetId(combat.nextDamageSequence())
                            .targetMinionId(combat.opposingMinionId(subId))
                            .sourceKind(DamageSourceKind.CARD)
                            .sourceEntityId(eff.id())
                            .sourceCardId(cardId)
                            .damageType(DamageType.NORMAL)
                            .initialAmount(envDamage)
                            .build()));
                });
    }

/**
     * Builds {@code Darkling Trickery} ({@code 100496}): {@code [obt]} press to end combat;
     * {@code [myt]} maneuver or press; {@code [MYT]} usable if opposing minion strikes with a
     * ranged weapon: that weapon inflicts no damage and opponent takes 1R environmental damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder darklingTrickery(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Darkling Trickery", "myt obt", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obt")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press_end")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("obt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":myt")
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
                        .assignable(vampireWith("myt"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":MYT")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    combat.suppressWeaponDamageThisRound(oppId);
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.CARD)
                                            .sourceEntityId(sid)
                                            .sourceCardId(id)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(1)
                                            .build());
                                }))
                                .build())
                        .assignable(vampireWithSuperior("myt"))
                        .usable(allOf(isReady(), (game, subject) -> game.view().currentCombat()
                                .flatMap(c -> c.declaredStrike(c.opposingMinionId(subject.id())))
                                .flatMap(DeclaredStrike::optionalWeaponCardId)
                                .flatMap(wid -> LibraryCardSupport.findView(game, wid))
                                .flatMap(View::optionalCard)
                                .flatMap(Card::weaponDefinition)
                                .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.RANGED)
                                .orElse(false))));
    }

/**
     * Builds {@code Darkness Within} ({@code 100497}): 1 blood; before range (once/combat);
     * {@code [obt]} put in play, move 1 blood/life from opposing minion to this card each round
     * during strike resolution, at end of combat move half rounded up to this vampire and burn;
     * {@code [OBT]} as above, with 1 optional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder darknessWithin(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Darkness Within", "obt", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(darknessWithinEffect(id + ":obt", id, false))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(darknessWithinEffect(id + ":OBT", id, true))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.oncePerCombat(id))));
    }

private static CombatEffectDefinition darknessWithinEffect(String defId, String cardId, boolean withManeuver) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markCombatUsedAction(sid + ":" + cardId);
                    eff.set(Attributes.COUNTERS, 0);
                }))
                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    View opp = game.getView(combat.opposingMinionId(sid));
                    int oppBlood = opp.optionalInteger(Attributes.BLOOD, 0);
                    if (oppBlood > 0) {
                        StandardGameActions.payBlood(opp, 1);
                        eff.set(Attributes.COUNTERS, eff.optionalInteger(Attributes.COUNTERS, 0) + 1);
                    }
                }))
                .onCombatEnd((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    int stored = eff.optionalInteger(Attributes.COUNTERS, 0);
                    int gain = (stored + 1) / 2;
                    if (gain > 0) {
                        CombatCardHelpers.addBlood(game.getView(sid), gain);
                    }
                }));
        if (withManeuver) {
            b.maneuverGrant(ManeuverGrant.builder("maneuver")
                    .direction(CombatRangeDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        return b.build();
    }

/**
     * Builds {@code Dead Hand} ({@code 100503}): {@code [nec]} hand +1; {@code [NEC]} hand +1 Fortitude-unpreventable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder deadHand(String id) {
        return CombatCardHelpers.combatCard(id, "Dead Hand", "nec", 0)
                .gameAction(CombatCardHelpers.discOption(handStrikeEffect(id + ":inf", 1, false), "nec", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(handStrikeEffect(id + ":sup", 1, true), "nec", true, 0, null));
    }

private static GameActionDefinitionBuilder deathOfConscienceAction(
            String defId, int strPerCard, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .combat(CombatEffectDefinition.builder(defId)
                        .duration(CombatEffectDuration.COMBAT)
                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.BEFORE_STRIKES)
                        .attributeEffect(new AttributeEffect() {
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
                                int bonus = host != null ? host.optionalInteger(Attributes.AMOUNT, 0) : 0;
                                if (bonus <= 0) {
                                    return current;
                                }
                                int base = Integer.parseInt(current.value());
                                return current.alter(String.valueOf(base + bonus),
                                        "The Death of My Conscience (+" + bonus + " strength)");
                            }
                        })
                        .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                            PlayerView ctrl = game.view().player(s.controllerId());
                            List<UUID> burned = game.view().currentGameAction()
                                    .map(ga -> parseUuidCsv(ga.optionalString(Attributes.TARGET_CARD_2).orElse("")))
                                    .orElse(List.of());
                            int count = 0;
                            for (UUID cid : burned) {
                                Optional<View> card = CombatCardHelpers.findView(game, cid)
                                        .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND);
                                if (card.isPresent()) {
                                    card.get().moveTo(Region.ASH_HEAP);
                                    ctrl.addDelayedCombatReplacement();
                                    count++;
                                }
                            }
                            ctrl.reconcile();
                            if (count > 0) {
                                eff.set(Attributes.AMOUNT, count * strPerCard);
                            }
                        })))
                .delayReplacementAfterCombat()
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                        .entityTypes(EntityType.CARD)
                        .selections(1, 4)
                        .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                .filter(c -> av.providerId().map(pid -> !pid.equals(c.id())).orElse(true))
                                .map(View::id)
                                .toList())
                        .build())
                .assignable(assignable)
                .usable(allOf(canPayBlood(3), (game, subject) -> game.view().player(subject.controllerId()).hand().size() >= 2));
    }

/**
     * Builds {@code Death of the Drum} ({@code 100508}): 1 blood, long range only; {@code [cel]}
     * Strike: 1R damage; {@code [mel]} Strike: 2R damage (fortitude/visceratika preventable);
     * {@code [MEL]} Strike: 2R aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder deathOfTheDrum(String id) {
        BiPredicate<Game, View> longReq = CombatCardHelpers.atRange_Wave15(CombatRange.LONG);
        return CombatCardHelpers.combatCard(id, "Death of the Drum", "mel cel", null, 1, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.fixedStrike(id + ":cel", 1, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, false),
                        "cel", false, 1, longReq))
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.fixedStrike(id + ":mel", 2, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, false),
                        "mel", false, 1, longReq))
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.fixedStrike(id + ":MEL", 2, DamageType.AGGRAVATED, CombatCardHelpers.LONG_ONLY, false),
                        "mel", true, 1, longReq));
    }

/**
     * Builds {@code Death Seeker} ({@code 100510}): Salubri antitribu, 1 blood, max 1/round;
     * cancel a combat card played by the opposing minion as it is played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder deathSeeker(String id) {
        return CombatCardHelpers.combatCard(id, "Death Seeker", null, "Salubri antitribu", 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireOfClan("Salubri antitribu"))
                        .usable(allOf(isReady(), canPayBlood(1), CombatCardHelpers.notUsedThisRound(id), opposingPlayingCombatCard()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> game.view().currentCombat()
                                    .ifPresent(c -> c.markRoundUsedAction(s.id() + ":" + id)));
                            av.cancelParent();
                        }));
    }

/**
     * Builds {@code Decapitate} ({@code 100511}): cost 2; {@code [pot]} hand or melee weapon strike
     * +2; {@code [POT]} usable when opposing vampire is going to torpor (not usable by a vampire
     * being burned or going to torpor): burn opposing vampire instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder decapitate(String id) {
        BiPredicate<Game, View> oppGoingToTorporSelfSafe = (game, subject) -> {
            if (game == null || subject == null) {
                return false;
            }
            CombatView combat = game.view().currentCombat().orElse(null);
            if (combat == null || !combat.isCombatant(subject.id())) {
                return false;
            }
            if (combat.isGoingToTorpor(subject.id()) || combat.isBeingBurned(subject.id())) {
                return false;
            }
            UUID oppId = combat.opposingMinionId(subject.id());
            View opp = game.getView(oppId);
            return opp != null && isVampire().test(game, opp) && combat.isGoingToTorpor(oppId);
        };
        return CombatCardHelpers.combatCard_Wave9(id, "Decapitate", "pot", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.handOrMeleeStrikeEffect(id + ":inf", 2, 2, false, null))
                        .argument(CombatCardHelpers.optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(canPayBlood(2), CombatCardHelpers.atRange(CombatRange.CLOSE))))
                .gameAction(LibraryCardSupport.discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                                    UUID oppId = combat.opposingMinionId(subId);
                                    if (combat.isGoingToTorpor(oppId)) {
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    }
                                })),
                        "pot", true, 2, oppGoingToTorporSelfSafe));
    }

/**
     * Builds {@code Denial of Aphrodite's Favor} ({@code 100523}): {@code [dom][for]} cancel an
     * action card requiring {@code [pre]} played by a younger vampire (no cost, don't lock);
     * {@code [DOM][FOR]} cancel an action modifier or combat card requiring {@code [pre]} played
     * by a younger vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder denialOfAphroditesFavor(String id) {
        return CardBuilder.create(id)
                .name("Denial of Aphrodite's Favor")
                .type(CombatCardHelpers.COMBAT_REACT_TYPE)
                .disciplines("dom for")
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithAll("dom", "for"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, true,
                                        Set.of("Action"), Set.of("pre"))))
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                parent.subject().ifPresent(actor -> parent.provider()
                                        .flatMap(View::optionalCard)
                                        .ifPresent(c -> actor.markUsedThisTurn("denied:" + c.id())));
                            }
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .assignable(vampireWithAllSuperior("dom", "for"))
                        .usable(allOf(isReady(), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, true,
                                        Set.of("Action Modifier", "Combat"), Set.of("pre"))))
                        .evaluate((game, av) -> {
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

/**
     * Builds {@code Devil-Channel: Back} ({@code 100537}): Frenzy, Reflex; {@code [abo][REFLEX]}
     * cancel a frenzy card played on this vampire; {@code [abo]} burn 1 blood for 1 limited
     * additional strike (hand strike only) this round; {@code [ABO]} free limited additional
     * strike (hand strike only) this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder devilChannelBack(String id) {
        return CombatCardHelpers.combatCard(id, "Devil-Channel: Back", "abo", null, 0, true, true, false)
                .gameAction(CombatCardHelpers.cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(CombatCardHelpers.discOption_Wave15(limitedHandAddStrikeEffect(id + ":inf", 1), "abo", false, 1, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(limitedHandAddStrikeEffect(id + ":sup", 0), "abo", true, 0, null));
    }

/**
     * Builds {@code Devil-Channel: Feet} ({@code 100538}): 1 blood, Reflex, Frenzy; {@code [abo]}
     * Reflex cancel frenzy card; {@code [abo]} Frenzy (not vs flight) strike: dodge with optional
     * press; {@code [ABO]} as above, and lock an Aye on this vampire to unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder devilChannelFeet(String id) {
        BiPredicate<Game, View> oppNotFlight = (game, subject) -> opposingCombatant_Wave19(game, subject)
                .map(opp -> !hasDiscipline("fli").test(game, opp))
                .orElse(true);
        return CombatCardHelpers.combatCard_Wave19(id, "Devil-Channel: Feet", "abo", null, 1, true, true, false)
                .gameAction(CombatCardHelpers.reflexCancelFrenzy("abo", 1))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(devilChannelFeetEffect(id + ":abo", false))
                        .assignable(vampireWith("abo"))
                        .usable(allOf(isReady(), canPayBlood(1), oppNotFlight)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(devilChannelFeetEffect(id + ":ABO", true))
                        .assignable(vampireWithSuperior("abo"))
                        .usable(allOf(isReady(), canPayBlood(1), oppNotFlight)));
    }

private static CombatEffectDefinition devilChannelFeetEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":dodge", StrikeKind.DODGE)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .build())
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        if (superior) {
            b.onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                View subj = game.getView(sid);
                CombatCardHelpers.findUnlockedAye(subj).ifPresent(aye -> {
                    aye.set(Attributes.LOCKED, true);
                    subj.set(Attributes.LOCKED, false);
                });
            }));
        }
        return b.build();
    }

/**
     * Builds {@code Devil-Channel: Hands} ({@code 100539}): 1 blood, Frenzy, Reflex;
     * {@code [abo][REFLEX]} cancel a frenzy card played on this vampire; {@code [abo]} before
     * range: hand damage is aggravated this combat; {@code [ABO]} as above with 1 optional press
     * this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder devilChannelHands(String id) {
        return CombatCardHelpers.combatCard(id, "Devil-Channel: Hands", "abo", null, 1, true, true, false)
                .gameAction(CombatCardHelpers.cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .aggravatedHandDamage(true),
                        "abo", false, 1, null))
                .gameAction(CombatCardHelpers.discOption_Wave15(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .aggravatedHandDamage(true)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build()),
                        "abo", true, 1, null));
    }

/**
     * Builds {@code Disease} ({@code 100553}): cost 1, before range;
     * {@code [qui]} opposing minion gets -1 strength this combat; {@code [QUI]} -2 strength this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder disease(String id) {
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, -1, "Disease: -1 strength")
                .onAttach((game, combat, e) -> e.subjectId()
                        .ifPresent(subId -> e.set(Attributes.SUBJECT, combat.opposingMinionId(subId))));
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, -2, "Disease: -2 strength")
                .onAttach((game, combat, e) -> e.subjectId()
                        .ifPresent(subId -> e.set(Attributes.SUBJECT, combat.opposingMinionId(subId))));
        return CombatCardHelpers.combatCard(id, "Disease", "qui", 1)
                .gameAction(CombatCardHelpers.discOption(inf, "qui", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(sup, "qui", true, 1, null));
    }

/**
     * Builds {@code Disengage} ({@code 100554}): do not replace until after combat; press to end
     * combat, OR burn 1 blood to cancel a grapple card as it is played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder disengage(String id) {
        return CombatCardHelpers.combatCard(id, "Disengage", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":press")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press_end")
                                        .direction(PressDirection.END)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .delayReplacementAfterCombat()
                        .assignable(isMinion()))
                .gameAction(CombatCardHelpers.cancelOpposingGrappleAction(isVampire(), 1, null)
                        .delayReplacementAfterCombat());
    }

/**
     * Builds {@code Disguised Weapon} ({@code 100555}): {@code [obf]} before range is chosen:
     * equip this vampire with a weapon card from hand (pay cost as normal); {@code [OBF]} as
     * above, usable when choosing a strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder disguisedWeapon(String id) {
        BiPredicate<Game, View> hasWeaponInHand = (game, subject) -> !weaponsInHand(game, subject).isEmpty();
        return CombatCardHelpers.combatCard_Wave19(id, "Disguised Weapon", "obf", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> equipWeaponFromHand(game, eff))
                                .build())
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), hasWeaponInHand))
                        .argument(weaponInHandArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":OBF")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> equipWeaponFromHand(game, eff))
                                .build())
                        .assignable(vampireWithSuperior("obf"))
                        .usable(allOf(isReady(), hasWeaponInHand))
                        .argument(weaponInHandArg()));
    }

/**
     * Builds {@code Dissolution} ({@code 100558}): cost 1; {@code [pro]} maneuver or press;
     * {@code [PRO]} maneuver with optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dissolution(String id) {
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.PRESS)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return CombatCardHelpers.combatCard(id, "Dissolution", "pro", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.maneuverEffect(id + ":inf_man", CombatRangeDirection.EITHER), "pro", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":inf_press", PressDirection.EITHER), "pro", false, 1, null))
                .gameAction(CombatCardHelpers.discOption(sup, "pro", true, 1, null));
    }

/**
     * Builds {@code Donnybrook} ({@code 100576}): Anarch, close range; {@code [obf]} burn
     * equipment or retainer with first strike; {@code [pro]} aggravated hand strike;
     * {@code [ser]} steal 2 blood or life (becoming blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder donnybrook(String id) {
        BiPredicate<Game, View> anarch = hasSect(Sect.ANARCH);
        return CombatCardHelpers.combatCard_Wave9(id, "Donnybrook", "obf pro ser", 0)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatCardHelpers.burnAttachedStrikeEffect(id + ":obf", true, true, true))
                        .argument(opposingEquipmentOrRetainerArgument())
                        .assignable(allOf(anarch, vampireWith("obf")))
                        .usable(allOf(CombatCardHelpers.atRange(CombatRange.CLOSE), opposingHasEquipmentOrRetainer())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pro")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        id + ":pro", 0, DamageType.AGGRAVATED, false, false, false)))
                        .assignable(allOf(anarch, vampireWith("pro")))
                        .usable(CombatCardHelpers.atRange(CombatRange.CLOSE)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(stealBloodOrLifeStrikeEffect(id + ":ser", 2))
                        .assignable(allOf(anarch, vampireWith("ser")))
                        .usable(CombatCardHelpers.atRange(CombatRange.CLOSE)));
    }

/**
     * Builds {@code Dragon's Breath Rounds} ({@code 100580}): Ammo; before resolution of a gun's
     * strike; this gun inflicts +2 aggravated damage each strike this combat, burn gun after
     * strike resolution (max 1 ammo per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dragonsBreathRounds(String id) {
        return CombatCardHelpers.combatCard_Wave19(id, "Dragon's Breath Rounds", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    CombatCardHelpers.findSubjectGun(game, combat, sid).ifPresent(gun -> {
                                        combat.markCombatUsedAction("ammo:" + gun.id());
                                        eff.set(Attributes.TARGET_CARD, gun.id());
                                        CombatCardHelpers.upgradeWeaponPackets(combat, gun.id(), 2, DamageType.AGGRAVATED);
                                    });
                                }))
                                .onStrikeResolve((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                                        .ifPresent(wid -> {
                                            CombatCardHelpers.upgradeWeaponPackets(combat, wid, 2, DamageType.AGGRAVATED);
                                            LibraryCardSupport.findView(game, wid).filter(View::isInPlay)
                                                    .ifPresent(w -> StandardGameActions.burnPermanentToAshHeap(game, w));
                                        }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), CombatCardHelpers.hasUnusedAmmoGun())));
    }

/**
     * Builds {@code Drain Essence} ({@code 100582}): cost 1, not round 1, ranged; {@code [tha]} steal 2 blood;
     * {@code [THA]} steal 4 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder drainEssence(String id) {
        return CombatCardHelpers.combatCard(id, "Drain Essence", "tha", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.stealBloodEffect(id + ":inf", 2, CombatCardHelpers.BOTH_RANGES, false), "tha", false, 1, thaRoundAtLeast(2)))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.stealBloodEffect(id + ":sup", 4, CombatCardHelpers.BOTH_RANGES, false), "tha", true, 1, thaRoundAtLeast(2)));
    }

/**
     * Builds {@code Dust to Dust} ({@code 100596}): {@code [obf]} press to end; {@code [thn]} dodge + press;
     * {@code [THN]} dodge + press + maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder dustToDust(String id) {
        return CombatCardHelpers.combatCard(id, "Dust to Dust", "thn obf", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.pressEffect(id + ":obf", PressDirection.END), "obf", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":thn", CombatCardHelpers.BOTH_RANGES, false, PressDirection.EITHER, false), "thn", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.dodgeEffect(id + ":sup", CombatCardHelpers.BOTH_RANGES, true, PressDirection.EITHER, false), "thn", true, 0, null));
    }

/**
     * Builds {@code Earth Swords} ({@code 100602}): {@code [pot]} 1R; {@code [myt]} 2R; {@code [MYT]} 3R.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder earthSwords(String id) {
        return CombatCardHelpers.combatCard(id, "Earth Swords", "myt pot", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":pot", 1, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "pot", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":myt", 2, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "myt", false, 0, null))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 3, DamageType.NORMAL, CombatCardHelpers.BOTH_RANGES, false, false, null, false), "myt", true, 0, null));
    }

/**
     * Builds {@code Earthshock} ({@code 100604}): cost 1, not usable vs Flight;
     * {@code [pot]} strength ranged undodgeable; {@code [POT]} strength+1 ranged undodgeable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder earthshock(String id) {
        return CombatCardHelpers.combatCard(id, "Earthshock", "pot", 1)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.strengthRangedStrikeEffect(id + ":inf", 0, true, false, null), "pot", false, 1, opposingNotFlight()))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.strengthRangedStrikeEffect(id + ":sup", 1, true, false, null), "pot", true, 1, opposingNotFlight()));
    }

/**
     * Builds {@code Eldritch Glimmer} ({@code 100624}): 1 blood, round &ge; 2; {@code [tha]}
     * Strike: 2R + X ranged damage (burn X blood); {@code [THA]} Strike: 4R + X ranged damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eldritchGlimmer(String id) {
        return CombatCardHelpers.combatCard(id, "Eldritch Glimmer", "tha", null, 1, false, false, false)
                .gameAction(eldritchGlimmerAction(id + ":inf", 2, vampireWith("tha")))
                .gameAction(eldritchGlimmerAction(id + ":sup", 4, vampireWithSuperior("tha")));
    }

private static GameActionDefinitionBuilder eldritchGlimmerAction(
            String defId, int baseDamage, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .combat(CombatEffectDefinition.builder(defId)
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                                .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    int extra = combat.attachedEffects().stream()
                                            .filter(e -> defId.equals(e.definition().id())
                                                    && e.subjectId().map(striker.id()::equals).orElse(false))
                                            .mapToInt(e -> e.optionalInteger(Attributes.AMOUNT, 0))
                                            .findFirst()
                                            .orElse(0);
                                    if (extra > 0) {
                                        CombatCardHelpers.burnUpToBlood(striker, extra);
                                    }
                                    if (opposing.kind() != StrikeKind.DODGE) {
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                .sourceKind(DamageSourceKind.MINION)
                                                .sourceEntityId(striker.id())
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(baseDamage + extra)
                                                .build());
                                    }
                                })
                                .build())
                        .onAttach((game, combat, eff) -> {
                            int x = game.view().currentGameAction()
                                    .map(ga -> ga.optionalInteger(Attributes.AMOUNT, 0))
                                    .orElse(0);
                            eff.set(Attributes.AMOUNT, x);
                        }))
                .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                        .min(av -> 0)
                        .max(av -> av.subject().map(s -> Math.max(0, s.optionalInteger(Attributes.BLOOD, 0) - 1)).orElse(0))
                        .unit("blood")
                        .build())
                .assignable(assignable)
                .usable(allOf(canPayBlood(1), thaRoundAtLeast_Wave15(2)));
    }

/**
     * Builds {@code Entombment} ({@code 100651}): cost 2, close range; {@code [obt]} burn opposing ally;
     * {@code [OBT]} send opposing vampire to torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder entombment(String id) {
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":inf", StrikeKind.SPECIAL)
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
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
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
                            if (opp != null && isVampire().test(game, opp)) {
                                combat.recordPendingRegionChange(new PendingRegionChange(
                                        opp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                            }
                        })
                        .build());
        return CombatCardHelpers.combatCard(id, "Entombment", "obt", 2)
                .gameAction(CombatCardHelpers.discOption(inf, "obt", false, 2, opposingIsAlly()))
                .gameAction(CombatCardHelpers.discOption(sup, "obt", true, 2, opposingIsVampire()));
    }

private static void equipWeaponFromHand(Game game, CombatEffectView eff) {
        UUID sid = eff.subjectId().orElse(null);
        UUID wid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (sid == null || wid == null) {
            return;
        }
        View subject = game.getView(sid);
        LibraryCardSupport.findView(game, wid).ifPresent(v -> {
            if (v instanceof CardView weapon && weapon.region() == Region.HAND) {
                Card card = weapon.optionalCard().orElse(null);
                if (card != null) {
                    int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
                    if (poolCost > 0) {
                        StandardGameActions.payPool(game, game.view().player(subject.controllerId()), poolCost);
                    }
                    int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
                    if (bloodCost > 0) {
                        StandardGameActions.payBlood(subject, bloodCost);
                    }
                }
                weapon.moveTo(Region.IN_PLAY);
                weapon.set(Attributes.CONTROLLER, subject.controllerId());
                weapon.set(Attributes.ATTACHED_TO, sid);
                game.reconcile();
            }
        });
    }

/**
     * Builds {@code Eruption of Vitae} ({@code 100659}): 1 blood, long range, round &ge; 2;
     * {@code [qui]} Strike: 2R aggravated; {@code [QUI]} as above, and may burn X blood and
     * randomly discard X cards to inflict X additional normal ranged damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eruptionOfVitae(String id) {
        BiPredicate<Game, View> req = allOf(CombatCardHelpers.atRange_Wave15(CombatRange.LONG), CombatCardHelpers.roundAtLeast_Wave15(2));
        return CombatCardHelpers.combatCard(id, "Eruption of Vitae", "qui", null, 1, false, false, false)
                .gameAction(CombatCardHelpers.discOption_Wave15(CombatCardHelpers.fixedStrike(id + ":inf", 2, DamageType.AGGRAVATED, CombatCardHelpers.LONG_ONLY, false),
                        "qui", false, 1, req))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(CombatCardHelpers.LONG_ONLY)
                                        .damageType(DamageType.AGGRAVATED)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            int extra = combat.attachedEffects().stream()
                                                    .filter(e -> (id + ":sup").equals(e.definition().id())
                                                            && e.subjectId().map(striker.id()::equals).orElse(false))
                                                    .mapToInt(e -> e.optionalInteger(Attributes.AMOUNT, 0))
                                                    .findFirst()
                                                    .orElse(0);
                                            if (extra > 0) {
                                                CombatCardHelpers.burnUpToBlood(striker, extra);
                                                PlayerView ctrl = game.view().player(striker.controllerId());
                                                for (int i = 0; i < extra; i++) {
                                                    List<CardView> hand = new ArrayList<>(ctrl.hand());
                                                    if (hand.isEmpty()) {
                                                        break;
                                                    }
                                                    hand.get(ThreadLocalRandom.current().nextInt(hand.size()))
                                                            .moveTo(Region.ASH_HEAP);
                                                }
                                                ctrl.reconcile();
                                            }
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                UUID oppId = combat.opposingMinionId(striker.id());
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(oppId)
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .damageType(DamageType.AGGRAVATED)
                                                        .initialAmount(2)
                                                        .build());
                                                if (extra > 0) {
                                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                                            .packetId(combat.nextDamageSequence())
                                                            .targetMinionId(oppId)
                                                            .sourceKind(DamageSourceKind.MINION)
                                                            .sourceEntityId(striker.id())
                                                            .damageType(DamageType.NORMAL)
                                                            .initialAmount(extra)
                                                            .build());
                                                }
                                            }
                                        })
                                        .build())
                                .onAttach((game, combat, eff) -> {
                                    int x = game.view().currentGameAction()
                                            .map(ga -> ga.optionalInteger(Attributes.AMOUNT, 0))
                                            .orElse(0);
                                    eff.set(Attributes.AMOUNT, x);
                                }))
                        .argument(NumberRangeArgument.builder(Attributes.AMOUNT)
                                .min(av -> 0)
                                .max(av -> {
                                    int bloodAvail = av.subject()
                                            .map(s -> Math.max(0, s.optionalInteger(Attributes.BLOOD, 0) - 1))
                                            .orElse(0);
                                    int handAvail = av.game().view().player(av.controllerId()).hand().size();
                                    return Math.min(bloodAvail, handAvail);
                                })
                                .unit("blood")
                                .build())
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(canPayBlood(1), req)));
    }

/**
     * Builds {@code Evil Eye} ({@code 100668}): 1 blood, burn option, do not replace until unlock
     * phase; {@code [mal]} Combat cancel opposing strike card (opposing minion gets no strike);
     * {@code [MAL]} Reaction cancel action card as played and lock acting minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder evilEye(String id) {
        return CardBuilder.create(id)
                .name("Evil Eye")
                .type(CombatCardHelpers.COMBAT_REACT_TYPE)
                .disciplines("mal")
                .bloodCost(1)
                .burnOption()
                .combatEffect(CombatEffectDefinition.builder(id + ":no_strike")
                        .duration(CombatEffectDuration.ROUND)
                        .initialUses(-1)
                        .forbidsStrike((game, combat, eff, striker, candidate) ->
                                candidate.kind() != StrikeKind.NONE
                                        && eff.subjectId().map(striker.id()::equals).orElse(false)
                                        ? Optional.of("Evil Eye forbids choosing another strike this round")
                                        : Optional.empty())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWith("mal"))
                        .usable(allOf(isReady(), canPayBlood(1), inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> c.isCombatant(subject.id()))
                                        .isPresent()
                                        && cancelWindowParentIsCombatStrikeByOpponent(game, subject)))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(subj -> game.view().currentCombat()
                                    .ifPresent(combat -> LibraryCardSupport.findView_ReactionWave18(game, combat.opposingMinionId(subj.id()))
                                            .ifPresent(opp -> LibraryCardSupport.attachCombatEffect(
                                                    game, combat, id + ":no_strike", opp.id()))));
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }))
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .assignable(vampireWithSuperior("mal"))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1),
                                inWindow(GameWindow.CANCEL_WINDOW), hasPriority(),
                                (game, subject) -> LibraryCardSupport.cancelWindowCardMatches(game, subject, false,
                                        Set.of("Action"), Set.of())))
                        .evaluate((game, av) -> {
                            GameActionView parent = av.parent();
                            if (parent != null) {
                                parent.subject().ifPresent(actor -> actor.set(Attributes.LOCKED, true));
                            }
                            av.cancelParent();
                            LibraryCardSupport.discardPlayedHandCard(game, av);
                        }));
    }

/**
     * Builds {@code Expiate} ({@code 100674}): {@code [mar]} Combat — requires an Imbued with
     * 5 conviction, before range on round 1. If two consecutive rounds occur at close range
     * and this Imbued remains ready, burn 5 conviction during the round-2 press step to burn
     * self and the opposing monster; otherwise burn 1 conviction when combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder expiate(String id) {
        return CardBuilder.create(id)
                .name("Expiate")
                .type("Combat")
                .disciplines("mar")
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .combat(CombatEffectDefinition.builder(id)
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onPressStep((game, combat, eff) -> {
                                    View subject = eff.subject().orElse(null);
                                    if (subject == null || !combat.isCombatant(subject.id())) {
                                        return;
                                    }
                                    if (combat.range() == CombatRange.CLOSE && isReady().test(game, subject)) {
                                        int streak = eff.optionalInteger(Attributes.COUNTERS, 0) + 1;
                                        eff.set(Attributes.COUNTERS, streak);
                                        UUID oppId = combat.opposingMinionId(subject.id());
                                        View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                                        if (streak >= 2
                                                && opp != null
                                                && !isImbued().test(game, opp)
                                                && StandardGameActions.convictionCount(subject) >= 5) {
                                            StandardGameActions.payConviction(subject, 5);
                                            eff.set(Attributes.AMOUNT, 1);
                                            combat.recordPendingRegionChange(new PendingRegionChange(
                                                    subject.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                            combat.recordPendingRegionChange(new PendingRegionChange(
                                                    opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                            combat.recordCombatLog("EFFECT", subject.id(),
                                                    "Expiate burns 5 conviction to burn both combatants");
                                            combat.enterEndOfCombat();
                                        }
                                    } else {
                                        eff.set(Attributes.COUNTERS, 0);
                                    }
                                })
                                .onCombatEnd((game, combat, eff) -> {
                                    if (eff.optionalInteger(Attributes.AMOUNT, 0) == 0) {
                                        eff.subject().ifPresent(s -> StandardGameActions.payConviction(s, 1));
                                    }
                                }))
                        .assignable(imbuedWith("mar"))
                        .usable(allOf(inCombatRound(1), canPayConviction(5))));
    }

/**
     * Builds {@code Exuding Blood} ({@code 100677}): long range only; {@code [qui]} 1R unpreventable;
     * {@code [QUI]} 2R unpreventable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder exudingBlood(String id) {
        return CombatCardHelpers.combatCard(id, "Exuding Blood", "qui", 0)
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":inf", 1, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, true, false, null, false), "qui", false, 0, CombatCardHelpers.atRange(CombatRange.LONG)))
                .gameAction(CombatCardHelpers.discOption(CombatCardHelpers.fixedStrikeEffect(id + ":sup", 2, DamageType.NORMAL, CombatCardHelpers.LONG_ONLY, true, false, null, false), "qui", true, 0, CombatCardHelpers.atRange(CombatRange.LONG)));
    }

private static CombatEffectDefinition.Builder eyeOfHeavenEffect(
            String defId, String cardId, DamageType selfDamageType) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                        .damageType(DamageType.AGGRAVATED)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            if (opposing.kind() != StrikeKind.DODGE && isVampireOrDemon(game, opp)) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(DamageType.AGGRAVATED)
                                        .initialAmount(2)
                                        .build());
                            }
                            if (isVampireOrDemon(game, striker)) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(striker.id())
                                        .sourceKind(DamageSourceKind.CARD)
                                        .sourceEntityId(striker.id())
                                        .sourceCardId(cardId)
                                        .damageType(selfDamageType)
                                        .initialAmount(2)
                                        .build());
                            }
                        })
                        .build())
                .onCombatEnd((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    boolean burned = combat.pendingRegionChange(s.id())
                            .map(p -> p.targetRegion() == Region.ASH_HEAP)
                            .orElse(false)
                            || s.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP;
                    if (burned) {
                        gainPool(game.view().player(s.controllerId()), 2);
                    }
                }));
    }

/**
     * Builds {@code Eye of Unforgiving Heaven} ({@code 100679}): {@code [aus][val]} Strike: 2R
     * aggravated damage to all vampires and demons in combat (if striker is burned during
     * resolution, controller gains 2 pool); {@code [AUS][VAL]} damage to striker is normal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eyeOfUnforgivingHeaven(String id) {
        return CombatCardHelpers.combatCard(id, "Eye of Unforgiving Heaven", "aus val", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eyeOfHeavenEffect(id + ":inf", id, DamageType.AGGRAVATED))
                        .assignable(vampireWithAll("aus", "val")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eyeOfHeavenEffect(id + ":sup", id, DamageType.NORMAL))
                        .assignable(vampireWithAllSuperior("aus", "val")));
    }

/**
     * Builds {@code Eyes of Blades} ({@code 100681}): delayed replacement until unlock;
     * {@code [aus][cel]} Strike: dodge + prevent 1 damage from retainer; {@code [AUS][CEL]} before
     * range: cannot strike this round, strikes and retainer damage have no effect on this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder eyesOfBlades(String id) {
        return CombatCardHelpers.combatCard(id, "Eyes of Blades", "aus cel", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .combat(CombatEffectDefinition.builder(id + ":aus_cel")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(CombatCardHelpers.BOTH_RANGES)
                                        .build())
                                .preventionSpec(DamagePreventionSpec.builder("retainer_prev")
                                        .amount(1)
                                        .allowedSources(DamageSourceKind.RETAINER)
                                        .duration(CombatEffectDuration.ROUND)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWithAll("aus", "cel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .combat(CombatEffectDefinition.builder(id + ":AUS_CEL")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .forbidsStrike((g, c, eff, m, s) -> Optional.of("Eyes of Blades prevents striking this round"))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    for (DamagePacket p : combat.pendingDamagePackets()) {
                                        if (sid.equals(p.targetMinionId()) && p.remaining() > 0) {
                                            combat.applyExternalPrevention(p.packetId(), p.remaining());
                                        }
                                    }
                                }))
                                .build())
                        .assignable(vampireWithAllSuperior("aus", "cel"))
                        .usable(isReady()));
    }

private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

private static CombatEffectDefinition.Builder handStrikeEffect(
            String id, int bonusDamage, boolean fortitudeUnpreventable) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                        id, bonusDamage, DamageType.NORMAL, false, false, fortitudeUnpreventable));
    }

private static boolean isAnimalCard(CardView cv) {
        return cv.optionalCard().map(c -> {
            String t = c.get(Card.TYPE);
            if (t == null) {
                return false;
            }
            return t.contains(CombatCardHelpers.RETAINER_TYPE) || t.contains("Ally");
        }).orElse(false);
    }

private static BiPredicate<Game, View> isBlockingDirectedAction() {
        return (game, subject) -> CombatCardHelpers.isBlockingCombatant().test(game, subject)
                && game.view().currentAction()
                        .map(ActionView::isDirected)
                        .orElse(false);
    }

private static boolean isVampireOrDemon(Game game, View v) {
        return isVampire().test(game, v) || CombatCardHelpers.isSubtype(v, "Demon");
    }

private static CombatEffectDefinition.Builder limitedHandAddStrikeEffect(String defId, int bloodCost) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.GAIN_ADDITIONAL_STRIKE)
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    if (bloodCost > 0) {
                        StandardGameActions.payBlood(s, bloodCost);
                    }
                    if (combat.canGainLimitedAdditionalStrike(s.id())) {
                        combat.addLimitedAdditionalStrike(s.id());
                    }
                }));
    }

private static java.util.Optional<View> opposingCombatant(Game game, View subject) {
        if (game == null || subject == null) {
            return java.util.Optional.empty();
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }

private static Optional<View> opposingCombatant_Wave19(Game game, View subject) {
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }

private static EntityChoiceArgument opposingEquipmentOrRetainerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject().flatMap(s -> CombatCardHelpers.opposingCombatant(av.game(), s))
                        .map(opp -> opp.attachedViews().stream()
                                .filter(v -> v.isInPlay() && !v.isContested()
                                        && (CombatCardHelpers.isEquipmentView(v) || CombatCardHelpers.isRetainerView(v)))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

private static BiPredicate<Game, View> opposingHasEquipmentOrRetainer() {
        return (game, subject) -> CombatCardHelpers.opposingCombatant(game, subject)
                .map(opp -> opp.attachedViews().stream()
                        .anyMatch(v -> v.isInPlay() && !v.isContested()
                                && (CombatCardHelpers.isEquipmentView(v) || CombatCardHelpers.isRetainerView(v))))
                .orElse(false);
    }

private static BiPredicate<Game, View> opposingIsAlly() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp))
                .orElse(false);
    }

private static BiPredicate<Game, View> opposingIsVampire() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp))
                .orElse(false);
    }

private static BiPredicate<Game, View> opposingNotFlight() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> opp.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() == null)
                .orElse(false);
    }

private static BiPredicate<Game, View> opposingPlayingCombatCard() {
        return (game, subject) -> CombatCardHelpers.currentOpposingGameAction(game, subject)
                .filter(ga -> ga.definition().type() == GameActionType.COMBAT)
                .isPresent();
    }

private static BiPredicate<Game, View> opposingPlayingStrikeOrGrapple() {
        return (game, subject) -> CombatCardHelpers.opposingPlayingStrikeCard().test(game, subject)
                || CombatCardHelpers.opposingPlayingGrapple().test(game, subject);
    }

private static List<UUID> parseUuidCsv(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        List<UUID> result = new ArrayList<>();
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (!trimmed.isEmpty()) {
                try {
                    result.add(UUID.fromString(trimmed));
                } catch (IllegalArgumentException ignored) {
                    // Ignore malformed token
                }
            }
        }
        return result;
    }

private static List<View> sameCircleEquipments(Game game, View subject) {
        int group = CombatCardHelpers.circleOf(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && hasClan(CombatCardHelpers.BLOOD_BROTHER_CLAN).test(game, v)
                        && CombatCardHelpers.circleOf(v) == group)
                .flatMap(bb -> bb.attachedViews().stream())
                .filter(eq -> eq.isInPlay() && eq.optionalCard()
                        .map(c -> {
                            String t = c.get(Card.TYPE);
                            return t != null && t.contains(EQUIPMENT_TYPE);
                        })
                        .orElse(false))
                .toList();
    }

private static CombatEffectDefinition.Builder stealBloodOrLifeStrikeEffect(String id, int amount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CombatCardHelpers.CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            if (opp == null) {
                                return;
                            }
                            int stolen;
                            if (isVampire().test(game, opp)) {
                                int cur = opp.optionalInteger(Attributes.BLOOD, 0);
                                stolen = Math.min(amount, cur);
                                opp.set(Attributes.BLOOD, cur - stolen);
                            } else if (isAlly().test(game, opp)) {
                                int cur = opp.optionalInteger(Attributes.LIFE, 0);
                                stolen = Math.min(amount, cur);
                                int rem = cur - stolen;
                                opp.set(Attributes.LIFE, rem);
                                if (rem <= 0) {
                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                            opp.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                                }
                            } else {
                                return;
                            }
                            if (stolen > 0) {
                                StandardGameActions.gainBloodCapped(striker, stolen);
                            }
                        })
                        .build());
    }

private static BiPredicate<Game, View> thaRoundAtLeast(int minRound) {
        return (game, subject) -> game != null
                && game.view().currentCombat()
                        .map(c -> c.round() >= minRound
                                || (c.round() == 1
                                        && StandardGameActions.allowsFirstRoundBloodSorceryStrike(game, subject)))
                        .orElse(false);
    }

private static BiPredicate<Game, View> thaRoundAtLeast_Wave15(int minRound) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.round() >= minRound
                        || (c.round() == 1
                                && StandardGameActions.allowsFirstRoundBloodSorceryStrike(game, subject)))
                .orElse(false);
    }

/**
     * Builds {@code The Death of My Conscience} ({@code 100507}): 3 blood, capacity > 5, before
     * strikes, do not replace until after combat; {@code [pot]} burn 1..4 cards from hand for
     * {@code +1} strength each this combat; {@code [POT]} {@code +2} strength each.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    private static CardBuilder theDeathOfMyConscience(String id) {
        return CombatCardHelpers.combatCard(id, "The Death of My Conscience", "pot", null, 3, false, false, false)
                .gameAction(deathOfConscienceAction(id + ":inf", 1, allOf(vampireWith("pot"), hasMinCapacity(6))))
                .gameAction(deathOfConscienceAction(id + ":sup", 2, allOf(vampireWithSuperior("pot"), hasMinCapacity(6))));
    }

private static EntityChoiceArgument weaponInHandArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .candidates(av -> av.subject()
                        .map(s -> weaponsInHand(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

private static List<CardView> weaponsInHand(Game game, View subject) {
        return game.view().player(subject.controllerId()).hand().stream()
                .filter(c -> c.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .toList();
    }
}
