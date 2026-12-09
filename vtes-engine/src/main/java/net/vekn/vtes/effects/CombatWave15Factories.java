package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasMinCapacity;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Reusable card-builder factories for Wave 15 Combat cards (52 cards across
 * {@code StandardCardsCombatPart1} and {@code StandardCardsCombatPart2}): reflex/cancel cards,
 * specialized strikes, pre-range lockouts, prevention/aggravated buffs, and persistent combat
 * attachments.
 */
public final class CombatWave15Factories {

    private static final String COMBAT_TYPE = "Combat";
    private static final String EQUIPMENT_TYPE = "Equipment";
    private static final String RETAINER_TYPE = "Retainer";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);
    private static final Set<CombatRange> LONG_ONLY = Set.of(CombatRange.LONG);
    private static final Set<String> GRAPPLE_CARD_IDS = Set.of(
            "102373", // Chave de Braço
            "100850", // Grasp of the Python
            "100959", // Immortal Grapple
            "101209", // Mighty Grapple
            "101771"  // Shoulder Drop
    );

    private CombatWave15Factories() {
    }

    // =========================================================================
    // Part 1: StandardCardsCombatPart1 (27 cards)
    // =========================================================================

    /**
     * Builds {@code Absorb the Mind} ({@code 100013}): {@code [dom]} Strike: dodge;
     * {@code [myt]} Strike: ranged, steal 1 blood; {@code [MYT]} Strike: ranged, steal 1 blood
     * and steal 1 master: Discipline card from opposing vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder absorbTheMind(String id) {
        return combatCard(id, "Absorb the Mind", "myt dom", null, 0, false, false, false)
                .gameAction(discOption(dodgeEffect(id + ":dom", BOTH_RANGES), "dom", false, 0, null))
                .gameAction(discOption(stealBloodStrike(id + ":myt", 1, false), "myt", false, 0, null))
                .gameAction(discOption(stealBloodStrike(id + ":MYT", 1, true), "myt", true, 0, null));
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
    public static CardBuilder autonomicMastery(String id) {
        BiPredicate<Game, View> vsNonWraithAllyOrRetainer = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isNonWraithAlly(game, opp) || !nonWraithRetainers(opp).isEmpty())
                .orElse(false);
        BiPredicate<Game, View> vsNonWraithAllyOrYounger = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isNonWraithAlly(game, opp)
                        || (isVampire().test(game, opp) && capacityOf(opp) < capacityOf(subject)))
                .orElse(false);
        return combatCard(id, "Autonomic Mastery", "dom", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":inf_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                                            if (isNonWraithAlly(game, opp)) {
                                                combat.recordPendingRegionChange(
                                                        new PendingRegionChange(opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                            } else {
                                                nonWraithRetainers(opp).stream().findFirst()
                                                        .ifPresent(r -> StandardGameActions.burnPermanentToAshHeap(game, r));
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(atRange(CombatRange.CLOSE), vsNonWraithAllyOrRetainer)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_strike", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CLOSE_ONLY)
                                        .fixedDamage(0)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                combat.set(Attributes.COMBAT_ENDED_BY_STRIKE, true);
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWithSuperior("dom"))
                        .usable(allOf(atRange(CombatRange.CLOSE), vsNonWraithAllyOrYounger)));
    }

    /**
     * Builds {@code Backstep} ({@code 100125}): maneuver to long range; if opposing minion's
     * strike successfully inflicts damage on this minion this round, opposing minion gets 1
     * optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder backstep(String id) {
        String oppPressId = id + ":opp_press";
        return combatCard(id, "Backstep", null, null, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppPressId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder(oppPressId)
                                .direction(PressDirection.EITHER)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":maneuver")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.LONG)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onPressStep((game, combat, eff) -> eff.subjectId().ifPresent(selfId -> {
                                    if (combat.bloodLostToDamageThisRound(selfId) > 0) {
                                        attachCombatSubEffect(game, combat, oppPressId, CombatEffectDuration.ROUND,
                                                combat.opposingMinionId(selfId), 1);
                                    }
                                })))
                        .assignable(isMinion()));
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
    public static CardBuilder basilisksTouch(String id) {
        BiPredicate<Game, View> vsAllyOrYounger = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp)
                        || (isVampire().test(game, opp) && capacityOf(opp) < capacityOf(subject)))
                .orElse(false);
        return combatCard(id, "Basilisk's Touch", "myt pot", null, 2, false, false, false)
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":pot")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "Basilisk's Touch (+1 strength)"),
                        "pot", false, 2, vsAllyOrYounger))
                .gameAction(discOption(basiliskMytEffect(id + ":myt", false), "myt", false, 2, vsAllyOrYounger))
                .gameAction(discOption(basiliskMytEffect(id + ":MYT", true), "myt", true, 2, vsAllyOrYounger));
    }

    private static CombatEffectDefinition.Builder basiliskMytEffect(String defId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onRoundEnd((game, combat, eff) -> eff.subjectId().ifPresent(selfId -> {
                    UUID oppId = combat.opposingMinionId(selfId);
                    if (combat.damageInflictedThisRound(selfId) <= 0) {
                        return;
                    }
                    View opp = game.getView(oppId);
                    if (isAlly().test(game, opp)) {
                        combat.recordPendingRegionChange(
                                new PendingRegionChange(oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                    } else if (isVampire().test(game, opp)) {
                        if (superior) {
                            burnUpToBlood(opp, 1);
                        }
                        combat.recordPendingRegionChange(
                                new PendingRegionChange(oppId, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                    }
                }));
    }

    /**
     * Builds {@code Blessed Blade} ({@code 100180}): {@code [val][REFLEX]} cancel a grapple card
     * played by the opposing minion; {@code [val]} melee weapon strike at +2 damage; {@code [VAL]}
     * melee weapon strike at +3 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessedBlade(String id) {
        return combatCard(id, "Blessed Blade", "val", null, 0, false, true, false)
                .gameAction(cancelOpposingGrappleAction(vampireWith("val"), 0, null))
                .gameAction(meleeWeaponBonusAction(id + ":inf", 2, vampireWith("val")))
                .gameAction(meleeWeaponBonusAction(id + ":sup", 3, vampireWithSuperior("val")));
    }

    /**
     * Builds {@code Blood Agony} ({@code 100192}): 1 blood, round &ge; 2; {@code [qui]} next hand
     * or melee weapon strike is aggravated; {@code [QUI]} hand and melee weapon strikes are
     * aggravated this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodAgony(String id) {
        return combatCard(id, "Blood Agony", "qui", null, 1, false, false, false)
                .gameAction(discOption(bloodAgonyEffect(id + ":inf", CombatEffectDuration.ROUND),
                        "qui", false, 1, roundAtLeast(2)))
                .gameAction(discOption(bloodAgonyEffect(id + ":sup", CombatEffectDuration.COMBAT),
                        "qui", true, 1, roundAtLeast(2)));
    }

    private static CombatEffectDefinition.Builder bloodAgonyEffect(String defId, CombatEffectDuration duration) {
        return CombatEffectDefinition.builder(defId)
                .duration(duration)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.BEFORE_STRIKES)
                .aggravatedHandDamage(true)
                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(selfId -> {
                    Optional<DeclaredStrike> strike = combat.declaredStrike(selfId);
                    if (strike.isPresent() && isHandOrMeleeStrike(game, strike.get())) {
                        upgradePacketsFromStrikerToAggravated(combat, selfId);
                    }
                }));
    }

    /**
     * Builds {@code Blood of Acid} ({@code 100203}): 2 blood, close range before strikes, max
     * 1/round; {@code [vic]} opposing minion takes environmental damage equal to damage they
     * successfully inflict on this vampire this round; {@code [VIC]} aggravated.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodOfAcid(String id) {
        BiPredicate<Game, View> req = allOf(atRange(CombatRange.CLOSE), notUsedThisRound(id));
        return combatCard(id, "Blood of Acid", "vic", null, 2, false, false, false)
                .gameAction(discOption(bloodOfAcidEffect(id + ":inf", id, DamageType.NORMAL), "vic", false, 2, req))
                .gameAction(discOption(bloodOfAcidEffect(id + ":sup", id, DamageType.AGGRAVATED), "vic", true, 2, req));
    }

    private static CombatEffectDefinition.Builder bloodOfAcidEffect(String defId, String cardId, DamageType type) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_STRIKES)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> combat.markRoundUsedAction(s + ":" + cardId)))
                .onPressStep((game, combat, eff) -> eff.subjectId().ifPresent(selfId -> {
                    int inflicted = combat.bloodLostToDamageThisRound(selfId);
                    if (inflicted > 0) {
                        UUID oppId = combat.opposingMinionId(selfId);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(oppId)
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(selfId)
                                .sourceCardId(cardId)
                                .damageType(type)
                                .initialAmount(inflicted)
                                .build());
                    }
                }));
    }

    /**
     * Builds {@code Bloodform} ({@code 100219}): {@code [vic]} vs ally: Strike: combat ends;
     * {@code [VIC]} before range: this round immune to non-aggravated damage, cannot strike,
     * and 1 optional press to end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodform(String id) {
        return combatCard(id, "Bloodform", "vic", null, 0, false, false, false)
                .gameAction(discOption(sceEffect(id + ":inf", BOTH_RANGES), "vic", false, 0, opposingIsAlly()))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .preventionSpec(DamagePreventionSpec.builder("immune_normal")
                                        .amount(999)
                                        .allowedTypes(DamageType.NORMAL)
                                        .duration(CombatEffectDuration.ROUND)
                                        .usage(CombatGrantUsage.UNLIMITED)
                                        .build())
                                .forbidsStrike((game, combat, eff, striker, candidate) ->
                                        eff.subjectId().map(striker.id()::equals).orElse(false)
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
    public static CardBuilder bodyOfSun(String id) {
        return combatCard(id, "Body of Sun", "pro", null, 4, false, false, false)
                .gameAction(discOption(bodyOfSunEffect(id + ":inf", id, true), "pro", false, 4, null))
                .gameAction(discOption(bodyOfSunEffect(id + ":sup", id, false), "pro", true, 4, null));
    }

    private static CombatEffectDefinition.Builder bodyOfSunEffect(String defId, String cardId, boolean damagesSelf) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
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
                            damageRetainers(game, striker, dmg);
                            damageRetainers(game, opp, dmg);
                        })
                        .build());
    }

    /**
     * Builds {@code Charismatic Aura} ({@code 100333}): {@code [aus][pre]} burn 1 blood to cancel
     * a strike card or grapple card played by the opposing minion (max 1/round at basic);
     * {@code [AUS][PRE]} Strike: combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder charismaticAura(String id) {
        return combatCard(id, "Charismatic Aura", "aus pre", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireWithAll("aus", "pre"))
                        .usable(allOf(isReady(), canPayBlood(1), notUsedThisRound(id),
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
                        .combat(sceEffect(id + ":sup", BOTH_RANGES))
                        .assignable(vampireWithAllSuperior("aus", "pre")));
    }

    /**
     * Builds {@code Dagon's Call} ({@code 100488}): 1 blood, max 1/combat; {@code [qui]} Strike:
     * hand strike (close range), opposing minion takes 1 unpreventable environmental damage during
     * press step each round this combat; {@code [QUI]} hand strike is at +1 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dagonsCall(String id) {
        String envId = id + ":env";
        return combatCard(id, "Dagon's Call", "qui", null, 1, false, false, false)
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
                .gameAction(discOption(dagonsCallStrike(id + ":inf", id, envId, 0),
                        "qui", false, 1, allOf(atRange(CombatRange.CLOSE), notUsedThisCombat(id))))
                .gameAction(discOption(dagonsCallStrike(id + ":sup", id, envId, 1),
                        "qui", true, 1, allOf(atRange(CombatRange.CLOSE), notUsedThisCombat(id))));
    }

    private static CombatEffectDefinition.Builder dagonsCallStrike(
            String defId, String cardId, String envId, int bonus) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> combat.markCombatUsedAction(s + ":" + cardId)))
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.HAND_STRIKE)
                        .allowedRanges(CLOSE_ONLY)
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
                                attachCombatSubEffect(game, combat, envId, CombatEffectDuration.COMBAT, striker.id(), -1);
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code Death of the Drum} ({@code 100508}): 1 blood, long range only; {@code [cel]}
     * Strike: 1R damage; {@code [mel]} Strike: 2R damage (fortitude/visceratika preventable);
     * {@code [MEL]} Strike: 2R aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deathOfTheDrum(String id) {
        BiPredicate<Game, View> longReq = atRange(CombatRange.LONG);
        return combatCard(id, "Death of the Drum", "mel cel", null, 1, false, false, false)
                .gameAction(discOption(fixedStrike(id + ":cel", 1, DamageType.NORMAL, LONG_ONLY, false),
                        "cel", false, 1, longReq))
                .gameAction(discOption(fixedStrike(id + ":mel", 2, DamageType.NORMAL, LONG_ONLY, false),
                        "mel", false, 1, longReq))
                .gameAction(discOption(fixedStrike(id + ":MEL", 2, DamageType.AGGRAVATED, LONG_ONLY, false),
                        "mel", true, 1, longReq));
    }

    /**
     * Builds {@code Death Seeker} ({@code 100510}): Salubri antitribu, 1 blood, max 1/round;
     * cancel a combat card played by the opposing minion as it is played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deathSeeker(String id) {
        return combatCard(id, "Death Seeker", null, "Salubri antitribu", 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireOfClan("Salubri antitribu"))
                        .usable(allOf(isReady(), canPayBlood(1), notUsedThisRound(id), opposingPlayingCombatCard()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> game.view().currentCombat()
                                    .ifPresent(c -> c.markRoundUsedAction(s.id() + ":" + id)));
                            av.cancelParent();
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
    public static CardBuilder devilChannelBack(String id) {
        return combatCard(id, "Devil-Channel: Back", "abo", null, 0, true, true, false)
                .gameAction(cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(discOption(limitedHandAddStrikeEffect(id + ":inf", 1), "abo", false, 1, null))
                .gameAction(discOption(limitedHandAddStrikeEffect(id + ":sup", 0), "abo", true, 0, null));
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

    /**
     * Builds {@code Devil-Channel: Hands} ({@code 100539}): 1 blood, Frenzy, Reflex;
     * {@code [abo][REFLEX]} cancel a frenzy card played on this vampire; {@code [abo]} before
     * range: hand damage is aggravated this combat; {@code [ABO]} as above with 1 optional press
     * this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder devilChannelHands(String id) {
        return combatCard(id, "Devil-Channel: Hands", "abo", null, 1, true, true, false)
                .gameAction(cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .aggravatedHandDamage(true),
                        "abo", false, 1, null))
                .gameAction(discOption(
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
     * Builds {@code Disengage} ({@code 100554}): do not replace until after combat; press to end
     * combat, OR burn 1 blood to cancel a grapple card as it is played.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder disengage(String id) {
        return combatCard(id, "Disengage", null, null, 0, false, false, false)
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
                .gameAction(cancelOpposingGrappleAction(isVampire(), 1, null)
                        .delayReplacementAfterCombat());
    }

    /**
     * Builds {@code Eldritch Glimmer} ({@code 100624}): 1 blood, round &ge; 2; {@code [tha]}
     * Strike: 2R + X ranged damage (burn X blood); {@code [THA]} Strike: 4R + X ranged damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eldritchGlimmer(String id) {
        return combatCard(id, "Eldritch Glimmer", "tha", null, 1, false, false, false)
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
                                .allowedRanges(BOTH_RANGES)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    int extra = combat.attachedEffects().stream()
                                            .filter(e -> defId.equals(e.definition().id())
                                                    && e.subjectId().map(striker.id()::equals).orElse(false))
                                            .mapToInt(e -> e.optionalInteger(Attributes.AMOUNT, 0))
                                            .findFirst()
                                            .orElse(0);
                                    if (extra > 0) {
                                        burnUpToBlood(striker, extra);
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
                .usable(allOf(canPayBlood(1), thaRoundAtLeast(2)));
    }

    /**
     * Builds {@code Eruption of Vitae} ({@code 100659}): 1 blood, long range, round &ge; 2;
     * {@code [qui]} Strike: 2R aggravated; {@code [QUI]} as above, and may burn X blood and
     * randomly discard X cards to inflict X additional normal ranged damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eruptionOfVitae(String id) {
        BiPredicate<Game, View> req = allOf(atRange(CombatRange.LONG), roundAtLeast(2));
        return combatCard(id, "Eruption of Vitae", "qui", null, 1, false, false, false)
                .gameAction(discOption(fixedStrike(id + ":inf", 2, DamageType.AGGRAVATED, LONG_ONLY, false),
                        "qui", false, 1, req))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(LONG_ONLY)
                                        .damageType(DamageType.AGGRAVATED)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            int extra = combat.attachedEffects().stream()
                                                    .filter(e -> (id + ":sup").equals(e.definition().id())
                                                            && e.subjectId().map(striker.id()::equals).orElse(false))
                                                    .mapToInt(e -> e.optionalInteger(Attributes.AMOUNT, 0))
                                                    .findFirst()
                                                    .orElse(0);
                                            if (extra > 0) {
                                                burnUpToBlood(striker, extra);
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
     * Builds {@code Eye of Unforgiving Heaven} ({@code 100679}): {@code [aus][val]} Strike: 2R
     * aggravated damage to all vampires and demons in combat (if striker is burned during
     * resolution, controller gains 2 pool); {@code [AUS][VAL]} damage to striker is normal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eyeOfUnforgivingHeaven(String id) {
        return combatCard(id, "Eye of Unforgiving Heaven", "aus val", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eyeOfHeavenEffect(id + ":inf", id, DamageType.AGGRAVATED))
                        .assignable(vampireWithAll("aus", "val")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eyeOfHeavenEffect(id + ":sup", id, DamageType.NORMAL))
                        .assignable(vampireWithAllSuperior("aus", "val")));
    }

    private static CombatEffectDefinition.Builder eyeOfHeavenEffect(
            String defId, String cardId, DamageType selfDamageType) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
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
     * Builds {@code Fleshcraft} ({@code 100750}): {@code [vic]} Strike: 1 damage and attach to
     * opposing minion ({@code -1} stealth; bearer can burn as +1 stealth action); {@code [VIC]}
     * {@code -2} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fleshcraft(String id) {
        return combatCard(id, "Fleshcraft", "vic", null, 0, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -1, "Fleshcraft (-1 stealth)", Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -2, "Fleshcraft (-2 stealth)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(discOption(attachOnStrikeEffect(id + ":inf", 1, Attributes.EFFECT_LEVEL_INFERIOR, false),
                        "vic", false, 0, null))
                .gameAction(discOption(attachOnStrikeEffect(id + ":sup", 1, Attributes.EFFECT_LEVEL_SUPERIOR, false),
                        "vic", true, 0, null))
                .providedGameAction(burnAttachedSelfAction(id, "Fleshcraft", 1));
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
    public static CardBuilder groaningCorpse(String id) {
        return CardBuilder.create(id)
                .name("Groaning Corpse")
                .type(COMBAT_TYPE)
                .disciplines("thn")
                .bloodCost("X")
                .gameAction(discOption(groaningCorpseEffect(id + ":inf", id, 1, false), "thn", false, 0, null))
                .gameAction(discOption(groaningCorpseEffect(id + ":sup", id, 2, true),
                        "thn", true, 0, notUsedThisCombat(id + ":sup")));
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
                        burnUpToBlood(s, prior);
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
     * Builds {@code Hall of Mirrors} ({@code 100879}): round 1 only; {@code [chi]} Maneuver;
     * {@code [CHI]} burn 1 blood to cancel opposing minion's strike card (max 1 superior/combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hallOfMirrors(String id) {
        return combatCard(id, "Hall of Mirrors", "chi", null, 0, false, false, false)
                .gameAction(discOption(maneuverEffect(id + ":inf", CombatRangeDirection.EITHER),
                        "chi", false, 0, isCombatRound(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat()
                        .cancelWindow()
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), isCombatRound(1),
                                notUsedThisCombat(id + ":sup"), opposingPlayingStrikeCard()))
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
     * Builds {@code Hell-for-Leather} ({@code 100910}): requires Anarch, max 1 per discipline
     * per combat; {@code [ani]} Strike: dodge + 1 limited additional strike; {@code [cel]} 1
     * unlimited additional strike; {@code [obt]} if Anarch is ready and opponent is not,
     * opponent's controller burns 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hellForLeather(String id) {
        return combatCard(id, "Hell-for-Leather", "ani cel obt", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ani")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":ani_dodge", StrikeKind.DODGE)
                                        .allowedRanges(BOTH_RANGES)
                                        .build())
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    combat.markCombatUsedAction(s + ":" + id + ":ani");
                                    if (combat.canGainLimitedAdditionalStrike(s)) {
                                        combat.addLimitedAdditionalStrike(s);
                                    }
                                })))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(notUsedThisCombat(id + ":ani")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                                .additionalStrikes(1)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    combat.markCombatUsedAction(s + ":" + id + ":cel");
                                    if (!combat.isAdditionalStrikesForbidden(s)) {
                                        combat.addAdditionalStrikes(s, 1);
                                    }
                                })))
                        .assignable(allOf(vampireWith("cel"), hasSect(Sect.ANARCH)))
                        .usable(notUsedThisCombat(id + ":cel")))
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
                        .usable(allOf(notUsedThisCombat(id + ":obt"), selfReadyAndOpponentNotReady())));
    }

    /**
     * Builds {@code Invoking the Beast} ({@code 101006}): Reflex; {@code [abo][REFLEX]} cancel a
     * frenzy card played on this vampire; {@code [abo]} before range, max 1/combat: {@code +1}
     * strength this combat; {@code [ABO]} as above with 1 optional press this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder invokingTheBeast(String id) {
        return combatCard(id, "Invoking the Beast", "abo", null, 0, false, true, false)
                .gameAction(cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "Invoking the Beast (+1 strength)")
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> combat.markCombatUsedAction(s + ":" + id))),
                        "abo", false, 0, notUsedThisCombat(id)))
                .gameAction(discOption(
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
                        "abo", true, 0, notUsedThisCombat(id)));
    }

    /**
     * Builds {@code Lapse} ({@code 101072}): 2 blood, before range; {@code [pot]} +2 strength this
     * round; {@code [tem]} opposing minion cannot maneuver this round; {@code [TEM]} opposing
     * minion cannot strike during initial strike step this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lapse(String id) {
        String oppNoManeuverId = id + ":opp_no_man";
        return combatCard(id, "Lapse", "tem pot", null, 2, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppNoManeuverId)
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverToCloseForbidden(true)
                        .maneuverToLongForbidden(true))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":pot")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 2, "Lapse (+2 strength)"),
                        "pot", false, 2, null))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":tem")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        attachCombatSubEffect(game, combat, oppNoManeuverId,
                                                CombatEffectDuration.ROUND, combat.opposingMinionId(s), -1))),
                        "tem", false, 2, null))
                .gameAction(discOption(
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
     * Builds {@code Mask Empathy} ({@code 101178}): {@code [pre]} Strike: ranged, burn a retainer
     * employed by opposing minion; {@code [PRE]} before range: burn 1 blood to burn a retainer
     * employed by opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder maskEmpathy(String id) {
        BiPredicate<Game, View> oppHasRetainer = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> !retainersOf(opp).isEmpty())
                .orElse(false);
        return combatCard(id, "Mask Empathy", "pre", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":inf_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                View opp = game.getView(combat.opposingMinionId(striker.id()));
                                                retainersOf(opp).stream().findFirst()
                                                        .ifPresent(r -> StandardGameActions.burnPermanentToAshHeap(game, r));
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWith("pre"))
                        .usable(oppHasRetainer))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                                    StandardGameActions.payBlood(s, 1);
                                    View opp = game.getView(combat.opposingMinionId(s.id()));
                                    retainersOf(opp).stream().findFirst()
                                            .ifPresent(r -> StandardGameActions.burnPermanentToAshHeap(game, r));
                                })))
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(canPayBlood(1), oppHasRetainer)));
    }

    /**
     * Builds {@code Mayaparisatya} ({@code 101188}): 2 blood; {@code [chi]} opposing minion's
     * weapons inflict no damage on this vampire this combat; {@code [CHI]} long range only:
     * Strike: 1R unpreventable aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mayaparisatya(String id) {
        return combatCard(id, "Mayaparisatya", "chi", null, 2, false, false, false)
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.BEFORE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> combat.suppressWeaponDamageThisRound(combat.opposingMinionId(s))))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> combat.suppressWeaponDamageThisRound(combat.opposingMinionId(s)))),
                        "chi", false, 2, null))
                .gameAction(discOption(fixedStrike(id + ":sup", 1, DamageType.AGGRAVATED, LONG_ONLY, true),
                        "chi", true, 2, atRange(CombatRange.LONG)));
    }

    // =========================================================================
    // Part 2: StandardCardsCombatPart2 (25 cards)
    // =========================================================================

    /**
     * Builds {@code The Black Beast} ({@code 100164}): Salubri antitribu, burn option, before
     * range vs Camarilla vampire, max 1 per vampire; attach to vampire for {@code +1} strength in
     * combat with Camarilla vampires and burn for 1 press to continue combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theBlackBeast(String id) {
        BiPredicate<Game, View> vsCamarilla = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp) && hasSect(Sect.CAMARILLA).test(game, opp))
                .orElse(false);
        return combatCard(id, "The Black Beast", null, "Salubri antitribu", 0, false, false, true)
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
                                        eff.optionalId(Attributes.SOURCE_CARD).flatMap(cid -> findView(game, cid)).ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            s.attachView(card);
                                            game.view().player(s.controllerId()).reconcile();
                                        }))))
                        .assignable(vampireOfClan("Salubri antitribu"))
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

    /**
     * Builds {@code The Death of My Conscience} ({@code 100507}): 3 blood, capacity > 5, before
     * strikes, do not replace until after combat; {@code [pot]} burn 1..4 cards from hand for
     * {@code +1} strength each this combat; {@code [POT]} {@code +2} strength each.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theDeathOfMyConscience(String id) {
        return combatCard(id, "The Death of My Conscience", "pot", null, 3, false, false, false)
                .gameAction(deathOfConscienceAction(id + ":inf", 1, allOf(vampireWith("pot"), hasMinCapacity(6))))
                .gameAction(deathOfConscienceAction(id + ":sup", 2, allOf(vampireWithSuperior("pot"), hasMinCapacity(6))));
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
                                Optional<View> card = findView(game, cid)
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
     * Builds {@code The Jones} ({@code 101023}): vs ally or younger vampire; {@code [ser]} Strike:
     * dodge with 1 optional press to end combat; {@code [SER]} cancel opposing minion's strike
     * card as it is played (max 1 superior/round).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theJones(String id) {
        BiPredicate<Game, View> vsAllyOrYounger = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp)
                        || (isVampire().test(game, opp) && capacityOf(opp) < capacityOf(subject)))
                .orElse(false);
        return combatCard(id, "The Jones", "ser", null, 0, false, false, false)
                .gameAction(discOption(
                        dodgeEffect(id + ":inf", BOTH_RANGES)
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
                                notUsedThisRound(id + ":sup"), opposingPlayingStrikeCard()))
                        .usable(StandardGameActions.handProviderUsable())
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> game.view().currentCombat()
                                    .ifPresent(c -> c.markRoundUsedAction(s.id() + ":" + id + ":sup")));
                            av.cancelParent();
                        }));
    }

    /**
     * Builds {@code Mercy for Seth} ({@code 101203}): 1 blood; {@code [nec]} Strike: attach to
     * opposing minion (burn if mortal; during attached minion's unlock phase, 1 unpreventable
     * environmental damage; can burn as +1 stealth action); {@code [NEC]} also inflicts 1 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mercyForSeth(String id) {
        return combatCard(id, "Mercy for Seth", "nec", null, 1, false, false, false)
                .gameAction(discOption(attachOnStrikeEffect(id + ":inf", 0, Attributes.EFFECT_LEVEL_INFERIOR, true),
                        "nec", false, 1, null))
                .gameAction(discOption(attachOnStrikeEffect(id + ":sup", 1, Attributes.EFFECT_LEVEL_SUPERIOR, true),
                        "nec", true, 1, null))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_dmg")
                        .name("Mercy for Seth: Attached Minion Takes 1 Unpreventable Damage")
                        .use()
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
                                        .flatMap(hid -> findView(game, hid))
                                        .filter(host -> Objects.equals(subject.id(), host.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_dmg");
                            src.attachedToId()
                                    .flatMap(hid -> findView(game, hid))
                                    .ifPresent(host -> inflictNonCombatDamage(game, host, 1));
                            game.reconcile();
                        })))
                .providedGameAction(burnAttachedSelfAction(id, "Mercy for Seth", 1));
    }

    /**
     * Builds {@code Mummify} ({@code 101251}): {@code [ser]} Strike: combat ends; vampire unlocks,
     * goes to torpor with card attached (burns if vampire leaves torpor); {@code [SER]} same,
     * may attempt leave torpor.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mummify(String id) {
        return combatCard(id, "Mummify", "ser", null, 0, false, false, false)
                .gameAction(discOption(mummifyEffect(id + ":inf", Attributes.EFFECT_LEVEL_INFERIOR), "ser", false, 0, null))
                .gameAction(discOption(mummifyEffect(id + ":sup", Attributes.EFFECT_LEVEL_SUPERIOR), "ser", true, 0, null));
    }

    private static CombatEffectDefinition.Builder mummifyEffect(String defId, String effectLevel) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            striker.set(Attributes.LOCKED, false);
                            combat.recordPendingRegionChange(
                                    new PendingRegionChange(striker.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                            View cardView = resolveCardFromStrikeSource(game, source);
                            if (cardView != null) {
                                cardView.setEffectLevel(effectLevel);
                                cardView.moveTo(Region.IN_PLAY);
                                striker.attachView(cardView);
                                game.view().player(striker.controllerId()).reconcile();
                            }
                        })
                        .build());
    }

    /**
     * Builds {@code Nosferatu Putrescence} ({@code 101302}): attach to a Nosferatu in combat
     * (usable even if not involved in combat); attached Nosferatu gets {@code -1} strength each
     * combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder nosferatuPutrescence(String id) {
        BiPredicate<Game, View> nosferatuInCombat = (game, v) -> game.view().currentCombat()
                .filter(c -> c.isCombatant(v.id()))
                .isPresent()
                && hasClan("Nosferatu").test(game, v);
        return combatCard(id, "Nosferatu Putrescence", null, null, 0, false, false, false)
                .attributeEffect(Attributes.STRENGTH, -1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .use()
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.game().views()
                                        .filter(v -> nosferatuInCombat.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> game != null
                                && provider != null
                                && provider.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                && game.view().currentCombat().isPresent()
                                && game.views().anyMatch(v -> nosferatuInCombat.test(game, v)))
                        .evaluate((game, av) -> av.optionalId(Attributes.TARGET_MINION)
                                .flatMap(tid -> findView(game, tid))
                                .ifPresent(target -> av.provider().ifPresent(card -> {
                                    card.moveTo(Region.IN_PLAY);
                                    target.attachView(card);
                                    game.view().player(av.controllerId()).reconcile();
                                }))));
    }

    /**
     * Builds {@code Olid Loa} ({@code 101319}): Samedi, before range; opposing minion cannot
     * maneuver to close or press to continue this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder olidLoa(String id) {
        String oppIdDef = id + ":opp";
        return combatCard(id, "Olid Loa", null, "Samedi", 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppIdDef)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverToCloseForbidden(true)
                        .pressToContinueForbidden(true))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":play")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        attachCombatSubEffect(game, combat, oppIdDef, CombatEffectDuration.COMBAT,
                                                combat.opposingMinionId(s), -1))))
                        .assignable(vampireOfClan("Samedi")));
    }

    /**
     * Builds {@code Outside the Hourglass} ({@code 101338}): {@code [obf]} Strike: dodge;
     * {@code [tem]} Maneuver OR Strike: dodge with 1 optional maneuver; {@code [TEM]} before range,
     * max 1 superior/round: inflict 2 damage on opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder outsideTheHourglass(String id) {
        return combatCard(id, "Outside the Hourglass", "tem obf", null, 0, false, false, false)
                .gameAction(discOption(dodgeEffect(id + ":obf", BOTH_RANGES), "obf", false, 0, null))
                .gameAction(discOption(maneuverEffect(id + ":tem_man", CombatRangeDirection.EITHER), "tem", false, 0, null))
                .gameAction(discOption(
                        dodgeEffect(id + ":tem_dodge", BOTH_RANGES)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()),
                        "tem", false, 0, null))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":TEM")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    combat.markRoundUsedAction(s + ":" + id + ":sup");
                                    View opp = game.getView(combat.opposingMinionId(s));
                                    inflictNonCombatDamage(game, opp, 2);
                                })),
                        "tem", true, 0, notUsedThisRound(id + ":sup")));
    }

    /**
     * Builds {@code Personal Scourge} ({@code 101395}): close range; {@code [dem]} Strike: 1
     * fortitude-unpreventable damage and opposing vampire's weapon strikes inflict no damage this
     * round; {@code [DEM]} as above with 1 optional press to end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder personalScourge(String id) {
        return combatCard(id, "Personal Scourge", "dem", null, 0, false, false, false)
                .gameAction(discOption(personalScourgeEffect(id + ":inf", false),
                        "dem", false, 0, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(personalScourgeEffect(id + ":sup", true),
                        "dem", true, 0, atRange(CombatRange.CLOSE)));
    }

    private static CombatEffectDefinition.Builder personalScourgeEffect(String defId, boolean withPress) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .fixedDamage(1)
                        .fortitudeUnpreventable(true)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            if (isVampire().test(game, opp)) {
                                combat.suppressWeaponDamageThisRound(oppId);
                            }
                            if (opposing.kind() != StrikeKind.DODGE) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .fortitudeUnpreventable(true)
                                        .build());
                            }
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
     * minion cannot strike for remainder of round; if dodged, striker takes 1 damage and opponent
     * gets 1 optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder pounce(String id) {
        String oppPressId = id + ":opp_press";
        return combatCard(id, "Pounce", "fli", null, 0, false, false, false)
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
                                        combat.strikePass() > 0
                                                && eff.subjectId().map(self -> !self.equals(striker.id())).orElse(false)
                                                ? Optional.of("Pounce forbids opposing minion from striking again this round")
                                                : Optional.empty())
                                .strikeDefinition(StrikeDefinition.builder(id + ":hand", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CLOSE_ONLY)
                                        .bonusDamage(2)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            UUID oppId = combat.opposingMinionId(striker.id());
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(striker.id())
                                                        .sourceKind(DamageSourceKind.CARD)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId(id)
                                                        .damageType(DamageType.NORMAL)
                                                        .initialAmount(1)
                                                        .build());
                                                attachCombatSubEffect(game, combat, oppPressId,
                                                        CombatEffectDuration.ROUND, oppId, 1);
                                            } else {
                                                int dmg = Math.max(0, combat.effectiveStrength(striker.id()) + 2);
                                                if (dmg > 0) {
                                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                                            .packetId(combat.nextDamageSequence())
                                                            .targetMinionId(oppId)
                                                            .sourceKind(DamageSourceKind.MINION)
                                                            .sourceEntityId(striker.id())
                                                            .sourceCardId(id)
                                                            .damageType(combat.handStrikeDamageType(striker.id()))
                                                            .initialAmount(dmg)
                                                            .build());
                                                }
                                            }
                                        })
                                        .build()))
                        .assignable(allOf(isMinion(), hasDiscipline("fli"))));
    }

    /**
     * Builds {@code Quick Jab} ({@code 101529}): do not replace until after combat; Strike: hand
     * strike with first strike (max 1 damage).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder quickJab(String id) {
        return combatCard(id, "Quick Jab", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL)
                                .strikeDefinition(StrikeDefinition.builder(id + ":hand", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CLOSE_ONLY)
                                        .firstStrike(true)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                int dmg = Math.min(1, Math.max(0, combat.effectiveStrength(striker.id())));
                                                if (dmg > 0) {
                                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                                            .packetId(combat.nextDamageSequence())
                                                            .targetMinionId(combat.opposingMinionId(striker.id()))
                                                            .sourceKind(DamageSourceKind.MINION)
                                                            .sourceEntityId(striker.id())
                                                            .sourceCardId(id)
                                                            .damageType(combat.handStrikeDamageType(striker.id()))
                                                            .initialAmount(dmg)
                                                            .build());
                                                }
                                            }
                                        })
                                        .build()))
                        .delayReplacementAfterCombat()
                        .assignable(isMinion()));
    }

    /**
     * Builds {@code Relentless Pursuit} ({@code 101594}): 1 blood; {@code [pot]} Press;
     * {@code [POT]} Press, and if another round starts, controller gets {@code +2} hand size for
     * remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder relentlessPursuit(String id) {
        return combatCard(id, "Relentless Pursuit", "pot", null, 1, false, false, false)
                .gameAction(discOption(pressEffect(id + ":inf", PressDirection.EITHER), "pot", false, 1, null))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                        .build())
                                .onRoundEnd((game, combat, eff) -> {
                                    if (combat.pressContinues() && !eff.optionalBoolean(Attributes.USED_IN_COMBAT, false)) {
                                        eff.set(Attributes.USED_IN_COMBAT, true);
                                        eff.subject().ifPresent(s -> {
                                            PlayerView p = game.view().player(s.controllerId());
                                            p.set(Attributes.HAND_SIZE, p.optionalInteger(Attributes.HAND_SIZE, 7) + 2);
                                        });
                                    }
                                })
                                .onCombatEnd((game, combat, eff) -> {
                                    if (eff.optionalBoolean(Attributes.USED_IN_COMBAT, false)) {
                                        eff.subject().ifPresent(s -> {
                                            PlayerView p = game.view().player(s.controllerId());
                                            p.set(Attributes.HAND_SIZE, Math.max(0, p.optionalInteger(Attributes.HAND_SIZE, 7) - 2));
                                        });
                                    }
                                }),
                        "pot", true, 1, null));
    }

    /**
     * Builds {@code Righteous Aura} ({@code 101635}): Salubri antitribu, max 1 per vampire;
     * usable if this vampire is ready and opposing minion is not; attach to vampire for {@code +2}
     * bleed; burn if vampire leaves ready region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder righteousAura(String id) {
        return combatCard(id, "Righteous Aura", null, "Salubri antitribu", 0, false, false, false)
                .attributeEffect(Attributes.BLEED_AMOUNT, 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":play")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.END_OF_COMBAT)
                                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s ->
                                        eff.optionalId(Attributes.SOURCE_CARD).flatMap(cid -> findView(game, cid)).ifPresent(card -> {
                                            card.moveTo(Region.IN_PLAY);
                                            s.attachView(card);
                                            game.view().player(s.controllerId()).reconcile();
                                        }))))
                        .assignable(vampireOfClan("Salubri antitribu"))
                        .usable(allOf(selfReadyAndOpponentNotReady(), notHasAttachedCard(id))))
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
     * {@code [pre]} with 1 optional press; {@code [THN]} as {@code [thn]} and opposing minion
     * cannot maneuver this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rigorMortis(String id) {
        String oppNoAddId = id + ":opp_no_add";
        String oppNoAddNoManId = id + ":opp_no_add_no_man";
        return combatCard(id, "Rigor Mortis", "thn pre", null, 1, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(oppNoAddId)
                        .duration(CombatEffectDuration.ROUND)
                        .additionalStrikesForbidden(true))
                .combatEffect(CombatEffectDefinition.builder(oppNoAddNoManId)
                        .duration(CombatEffectDuration.ROUND)
                        .additionalStrikesForbidden(true)
                        .maneuverToCloseForbidden(true)
                        .maneuverToLongForbidden(true))
                .gameAction(discOption(rigorMortisEffect(id + ":pre", id, oppNoAddId, false),
                        "pre", false, 1, notUsedThisRound(id)))
                .gameAction(discOption(rigorMortisEffect(id + ":thn", id, oppNoAddId, true),
                        "thn", false, 1, notUsedThisRound(id)))
                .gameAction(discOption(rigorMortisEffect(id + ":THN", id, oppNoAddNoManId, true),
                        "thn", true, 1, notUsedThisRound(id)));
    }

    private static CombatEffectDefinition.Builder rigorMortisEffect(
            String defId, String cardId, String oppSubId, boolean withPress) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                    combat.markRoundUsedAction(s + ":" + cardId);
                    attachCombatSubEffect(game, combat, oppSubId, CombatEffectDuration.ROUND,
                            combat.opposingMinionId(s), -1);
                }));
        if (withPress) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(PressDirection.EITHER)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b;
    }

    /**
     * Builds {@code Rockheart} ({@code 101646}): {@code [tha]} Strike: dodge; {@code [vis]}
     * prevent half (rounded up) of opponent's strike damage; {@code [VIS]} as {@code [vis]} for
     * remainder of combat (max 1 superior/combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rockheart(String id) {
        return combatCard(id, "Rockheart", "vis tha", null, 0, false, false, false)
                .gameAction(discOption(dodgeEffect(id + ":tha", BOTH_RANGES), "tha", false, 0, null))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":vis")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> preventHalfStrikeDamage(combat, s))),
                        "vis", false, 0, hasPreventableStrikeDamage()))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":VIS")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s -> {
                                    combat.markCombatUsedAction(s + ":" + id + ":sup");
                                    preventHalfStrikeDamage(combat, s);
                                }))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> preventHalfStrikeDamage(combat, s))),
                        "vis", true, 0, notUsedThisCombat(id + ":sup")));
    }

    /**
     * Builds {@code Scourge of Alecto} ({@code 101696}): Frenzy, vs vampire or werewolf;
     * {@code [cel][pre]} Strike: {@code min(4, max(0, actorCap - oppCap - 2))} ranged damage;
     * {@code [CEL][PRE]} as above with 1 optional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scourgeOfAlecto(String id) {
        BiPredicate<Game, View> vsVampOrWerewolf = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp) || isSubtype(opp, "Werewolf"))
                .orElse(false);
        return combatCard(id, "Scourge of Alecto", "cel pre", null, 0, true, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(scourgeEffect(id + ":inf", false))
                        .assignable(vampireWithAll("cel", "pre"))
                        .usable(vsVampOrWerewolf))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(scourgeEffect(id + ":sup", true))
                        .assignable(vampireWithAllSuperior("cel", "pre"))
                        .usable(vsVampOrWerewolf));
    }

    private static CombatEffectDefinition.Builder scourgeEffect(String defId, boolean withManeuver) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":strike", StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            int oppVal = isVampire().test(game, opp)
                                    ? capacityOf(opp)
                                    : opp.optionalCard().map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                                            + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)).orElse(0);
                            int dmg = Math.min(4, Math.max(0, capacityOf(striker) - oppVal - 2));
                            if (dmg > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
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
        }
        return b;
    }

    /**
     * Builds {@code Serpent's Numbing Kiss} ({@code 101727}): {@code [pre][ser]} Strike: combat
     * ends; {@code [PRE][SER]} as above, and if close range, burn 1 blood to lock opposing minion
     * with {@code SKIP_NEXT_UNLOCK}.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder serpentsNumbingKiss(String id) {
        return combatCard(id, "Serpent's Numbing Kiss", "pre ser", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(sceEffect(id + ":inf", BOTH_RANGES))
                        .assignable(vampireWithAll("pre", "ser")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_strike", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (combat.range() == CombatRange.CLOSE
                                                    && striker.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(striker, 1);
                                                View opp = game.getView(combat.opposingMinionId(striker.id()));
                                                opp.set(Attributes.LOCKED, true);
                                                opp.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                            }
                                        })
                                        .build()))
                        .assignable(vampireWithAllSuperior("pre", "ser")));
    }

    /**
     * Builds {@code Street Cred} ({@code 101882}): 1 blood, end of round if this vampire inflicted
     * more damage than opposing minion, max 1/turn; {@code [pot]} move 1 blood to younger
     * uncontrolled vampire; {@code [POT]} move 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder streetCred(String id) {
        BiPredicate<Game, View> inflictedMore = (game, subject) -> game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .filter(c -> c.damageInflictedThisRound(subject.id())
                        > c.damageInflictedThisRound(c.opposingMinionId(subject.id())))
                .isPresent();
        return combatCard(id, "Street Cred", "pot", null, 1, false, false, false)
                .gameAction(streetCredAction(id + ":inf", id, 1, vampireWith("pot"), inflictedMore))
                .gameAction(streetCredAction(id + ":sup", id, 2, vampireWithSuperior("pot"), inflictedMore));
    }

    private static GameActionDefinitionBuilder streetCredAction(
            String defId, String cardId, int amount, BiPredicate<Game, View> assignable,
            BiPredicate<Game, View> inflictedMore) {
        return GameActionDefinitionBuilder.create()
                .combat(CombatEffectDefinition.builder(defId)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.END_OF_ROUND)
                        .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                            s.markUsedThisTurn(cardId);
                            game.view().currentGameAction()
                                    .flatMap(ga -> ga.optionalId(Attributes.TARGET_CARD))
                                    .flatMap(cid -> findView(game, cid))
                                    .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                            unc.optionalInteger(Attributes.BLOOD, 0) + amount));
                        })))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> youngerUncontrolledIds(av.game(), av.subject().orElse(null)))
                        .build())
                .assignable(assignable)
                .usable(allOf(canPayBlood(1), inflictedMore,
                        (game, s) -> !s.isUsedThisTurn(cardId) && !youngerUncontrolledIds(game, s).isEmpty()));
    }

    /**
     * Builds {@code Taming the Beast} ({@code 101934}): Reflex; {@code [abo][REFLEX]} cancel a
     * frenzy card played on this vampire; {@code [abo]} Strike: hand strike +1 damage, cannot
     * press to end this combat; {@code [ABO]} Strike: burn opposing equipment, cannot press to end.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tamingTheBeast(String id) {
        String noPressEndId = id + ":no_press_end";
        BiPredicate<Game, View> oppHasEquip = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> !equipmentOf(opp).isEmpty())
                .orElse(false);
        return combatCard(id, "Taming the Beast", "abo", null, 0, false, true, false)
                .combatEffect(CombatEffectDefinition.builder(noPressEndId)
                        .duration(CombatEffectDuration.COMBAT)
                        .pressToEndForbidden(true))
                .gameAction(cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        attachCombatSubEffect(game, combat, noPressEndId, CombatEffectDuration.COMBAT, s, -1)))
                                .strikeDefinition(StrikeDefinition.builder(id + ":inf_strike", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CLOSE_ONLY)
                                        .bonusDamage(1)
                                        .build()),
                        "abo", false, 0, null))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                                        attachCombatSubEffect(game, combat, noPressEndId, CombatEffectDuration.COMBAT, s, -1)))
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_strike", StrikeKind.SPECIAL)
                                        .allowedRanges(CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                View opp = game.getView(combat.opposingMinionId(striker.id()));
                                                equipmentOf(opp).stream().findFirst()
                                                        .ifPresent(eq -> StandardGameActions.burnPermanentToAshHeap(game, eq));
                                            }
                                        })
                                        .build()),
                        "abo", true, 0, allOf(atRange(CombatRange.CLOSE), oppHasEquip)));
    }

    /**
     * Builds {@code Tranquility} ({@code 102008}): ready vampire not involved in combat;
     * {@code [dom]} cancel a frenzy card as it is played; {@code [DOM]} as above and target of
     * frenzy card gets 1 optional press to end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tranquility(String id) {
        String pressEndId = id + ":press_end";
        return combatCard(id, "Tranquility", "dom", null, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(pressEndId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder(pressEndId)
                                .direction(PressDirection.END)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(tranquilityCancelAction(false, pressEndId))
                .gameAction(tranquilityCancelAction(true, pressEndId));
    }

    private static GameActionDefinitionBuilder tranquilityCancelAction(boolean superior, String pressEndId) {
        return GameActionDefinitionBuilder.create()
                .combat()
                .cancelWindow()
                .assignable(superior ? vampireWithSuperior("dom") : vampireWith("dom"))
                .usable(allOf(isReady(), (game, subject) -> {
                    if (game == null || subject == null
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    if (combat != null && combat.isCombatant(subject.id())) {
                        return false;
                    }
                    return game.view().currentGameAction()
                            .flatMap(GameActionView::provider)
                            .flatMap(View::optionalCard)
                            .map(Card::isFrenzy)
                            .orElse(false);
                }))
                .usable(StandardGameActions.handProviderUsable())
                .evaluate((game, av) -> {
                    if (superior) {
                        CombatView combat = game.view().currentCombat().orElse(null);
                        UUID targetId = game.view().currentGameAction()
                                .flatMap(GameActionView::subjectId)
                                .orElse(null);
                        if (combat != null && targetId != null && combat.isCombatant(targetId)) {
                            attachCombatSubEffect(game, combat, pressEndId, CombatEffectDuration.ROUND, targetId, 1);
                        }
                    }
                    av.cancelParent();
                });
    }

    /**
     * Builds {@code Up Yours!} ({@code 102083}): 1 blood, close range; choose a weapon possessed
     * by opposing minion -> Strike: X damage where X is the pool cost of that weapon.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder upYours(String id) {
        BiPredicate<Game, View> oppHasWeapon = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> !weaponsOf(opp).isEmpty())
                .orElse(false);
        return combatCard(id, "Up Yours!", null, null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> game.view().currentGameAction()
                                        .flatMap(ga -> ga.optionalId(Attributes.TARGET_CARD))
                                        .ifPresent(wid -> eff.set(Attributes.TARGET_CARD, wid)))
                                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                                        .allowedRanges(CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            int dmg = combat.attachedEffects().stream()
                                                    .filter(e -> (id + ":strike").equals(e.definition().id())
                                                            && e.subjectId().map(striker.id()::equals).orElse(false))
                                                    .findFirst()
                                                    .flatMap(e -> e.optionalId(Attributes.TARGET_CARD))
                                                    .flatMap(wid -> findView(game, wid))
                                                    .flatMap(View::optionalCard)
                                                    .map(c -> CardCostCalculator.parsePrintedCost(c, Card.POOL_COST))
                                                    .orElse(0);
                                            if (dmg > 0) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .damageType(DamageType.NORMAL)
                                                        .initialAmount(dmg)
                                                        .build());
                                            }
                                        })
                                        .build()))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> av.subject()
                                        .flatMap(s -> opposingCombatant(av.game(), s))
                                        .map(opp -> weaponsOf(opp).stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(canPayBlood(1), atRange(CombatRange.CLOSE), oppHasWeapon)));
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
    public static CardBuilder vitaeBlock(String id) {
        BiPredicate<Game, View> req = allOf(opposingIsVampire(), notUsedThisCombat(id));
        return combatCard(id, "Vitae Block", "obe ani", null, 0, false, false, false)
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":ani")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(s -> combat.markCombatUsedAction(s + ":" + id))),
                        "ani", false, 0, req))
                .gameAction(discOption(vitaeBlockObeEffect(id + ":obe", id, 2), "obe", false, 0, req))
                .gameAction(discOption(vitaeBlockObeEffect(id + ":OBE", id, 3), "obe", true, 0, req))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_return")
                        .name("Vitae Block: Return Blood and Burn")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> {
                                    int stored = src.optionalInteger(Attributes.BLOOD, 0);
                                    if (stored > 0) {
                                        src.optionalId(Attributes.TARGET_MINION)
                                                .flatMap(tid -> findView(game, tid))
                                                .ifPresent(opp -> StandardGameActions.gainBloodCapped(opp, stored));
                                    }
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                })));
    }

    private static CombatEffectDefinition.Builder vitaeBlockObeEffect(String defId, String cardId, int maxBlood) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    combat.markCombatUsedAction(s.id() + ":" + cardId);
                    View opp = game.getView(combat.opposingMinionId(s.id()));
                    int moved = Math.min(maxBlood, opp.optionalInteger(Attributes.BLOOD, 0));
                    if (moved > 0) {
                        StandardGameActions.payBlood(opp, moved);
                    }
                    eff.optionalId(Attributes.SOURCE_CARD).flatMap(cid -> findView(game, cid)).ifPresent(card -> {
                        card.set(Attributes.BLOOD, moved);
                        card.set(Attributes.TARGET_MINION, opp.id());
                        card.moveTo(Region.IN_PLAY);
                        PlayerView ctrl = game.view().player(s.controllerId());
                        ctrl.attachView(card);
                        ctrl.reconcile();
                    });
                }));
    }

    /**
     * Builds {@code Wave of Lethargy} ({@code 102161}): 1 blood, before range, max 1/round;
     * {@code [qui]} cards providing maneuvers/presses cost opposing vampire +1 blood this round;
     * {@code [QUI]} as above and strike cards cost opposing vampire +1 blood this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder waveOfLethargy(String id) {
        return combatCard(id, "Wave of Lethargy", "qui", null, 1, false, false, false)
                .gameAction(discOption(waveOfLethargyEffect(id + ":inf", id, false),
                        "qui", false, 1, notUsedThisRound(id)))
                .gameAction(discOption(waveOfLethargyEffect(id + ":sup", id, true),
                        "qui", true, 1, notUsedThisRound(id)));
    }

    private static CombatEffectDefinition.Builder waveOfLethargyEffect(
            String defId, String cardId, boolean includeStrikes) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .ifPresent(s -> combat.markRoundUsedAction(s + ":" + cardId)))
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    CombatView combat = ctx.game().view().currentCombat().orElse(null);
                    if (combat == null || !combat.isCombatant(ctx.payingMinion().id())
                            || !isVampire().test(ctx.game(), ctx.payingMinion())) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    UUID oppId = combat.opposingMinionId(ctx.payingMinion().id());
                    boolean casterActive = combat.attachedEffects().stream()
                            .anyMatch(e -> defId.equals(e.definition().id())
                                    && e.subjectId().map(oppId::equals).orElse(false));
                    if (!casterActive) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean matches = ctx.card().definedCombatEffectDefinitions().stream()
                            .anyMatch(d -> !d.maneuverGrants().isEmpty()
                                    || !d.pressGrants().isEmpty()
                                    || (includeStrikes && d.strikeDefinition().isPresent()));
                    return matches ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                });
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
    public static CardBuilder whistlingUpTheBeast(String id) {
        String oppLockId = id + ":opp_lock";
        return combatCard(id, "Whistling Up the Beast", "abo", null, 0, true, true, false)
                .combatEffect(CombatEffectDefinition.builder(oppLockId)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverToCloseForbidden(true)
                        .pressToContinueForbidden(true))
                .gameAction(cancelFrenzyOnSelfAction(vampireWith("abo")))
                .gameAction(discOption(whistlingEffect(id + ":inf", oppLockId, false),
                        "abo", false, 0, allOf(isCombatRound(1), opposingIsVampire())))
                .gameAction(discOption(whistlingEffect(id + ":sup", oppLockId, true),
                        "abo", true, 0, allOf(isCombatRound(1), opposingIsVampire())));
    }

    private static CombatEffectDefinition.Builder whistlingEffect(
            String defId, String oppLockId, boolean withManeuver) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(s ->
                        attachCombatSubEffect(game, combat, oppLockId, CombatEffectDuration.COMBAT,
                                combat.opposingMinionId(s), -1)));
        if (withManeuver) {
            b.maneuverGrant(ManeuverGrant.builder("maneuver")
                    .direction(CombatRangeDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        return b;
    }

    /**
     * Builds {@code Meia Lua} ({@code 102385}): {@code [cel][pot]} Strike: dodge OR Strike: hand
     * strike at +1 damage; {@code [CEL][POT]} Strike: dodge with 1 limited additional strike
     * (hand strike at +2 damage).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder meiaLua(String id) {
        return combatCard(id, "Meia Lua", "cel pot", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(dodgeEffect(id + ":inf_dodge", BOTH_RANGES))
                        .assignable(vampireWithAll("cel", "pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf_hand")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":inf_hand_s", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CLOSE_ONLY)
                                        .bonusDamage(1)
                                        .build()))
                        .assignable(vampireWithAll("cel", "pot")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_dodge", StrikeKind.DODGE)
                                        .allowedRanges(BOTH_RANGES)
                                        .build())
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .filter(combat::canGainLimitedAdditionalStrike)
                                        .ifPresent(combat::addLimitedAdditionalStrike))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(selfId -> {
                                    if (combat.strikePass() > 0) {
                                        boostMinionPackets(combat, selfId, 2);
                                    }
                                })))
                        .assignable(vampireWithAllSuperior("cel", "pot")));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static CardBuilder combatCard(
            String id, String name, String disciplines, String clan, int bloodCost,
            boolean frenzy, boolean reflex, boolean burnOption) {
        CardBuilder b = CardBuilder.create(id)
                .name(name)
                .type(COMBAT_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (clan != null && !clan.isBlank()) {
            b.clan(clan);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        if (frenzy) {
            b.frenzy();
        }
        if (reflex) {
            b.reflex();
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    private static GameActionDefinitionBuilder discOption(
            CombatEffectDefinition.Builder effectBuilder,
            String disc,
            boolean superior,
            int bloodCost,
            BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .combat(effectBuilder)
                .assignable(superior ? vampireWithSuperior(disc) : vampireWith(disc));
        if (bloodCost > 0 && extraUsable != null) {
            b.usable(allOf(canPayBlood(bloodCost), extraUsable));
        } else if (bloodCost > 0) {
            b.usable(canPayBlood(bloodCost));
        } else if (extraUsable != null) {
            b.usable(extraUsable);
        }
        return b;
    }

    private static CombatEffectDefinition.Builder dodgeEffect(String id, Set<CombatRange> ranges) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                        .allowedRanges(ranges)
                        .build());
    }

    private static CombatEffectDefinition.Builder sceEffect(String id, Set<CombatRange> ranges) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(id + ":sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(ranges)
                        .build());
    }

    private static CombatEffectDefinition.Builder fixedStrike(
            String id, int dmg, DamageType type, Set<CombatRange> ranges, boolean unpreventable) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(ranges)
                        .fixedDamage(dmg)
                        .damageType(type)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() != StrikeKind.DODGE && dmg > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .damageType(type)
                                        .initialAmount(dmg)
                                        .unpreventable(unpreventable)
                                        .build());
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder maneuverEffect(String id, CombatRangeDirection dir) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(dir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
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

    private static CombatEffectDefinition.Builder stealBloodStrike(String id, int amount, boolean alsoStealDisc) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            int avail = isAlly().test(game, opp)
                                    ? opp.optionalInteger(Attributes.LIFE, 0)
                                    : opp.optionalInteger(Attributes.BLOOD, 0);
                            int stolen = Math.min(amount, avail);
                            if (stolen > 0) {
                                if (isAlly().test(game, opp)) {
                                    opp.set(Attributes.LIFE, avail - stolen);
                                } else {
                                    StandardGameActions.payBlood(opp, stolen);
                                }
                                StandardGameActions.gainBloodCapped(striker, stolen);
                            }
                            if (alsoStealDisc && isVampire().test(game, opp)) {
                                opp.attachedViews().stream()
                                        .filter(a -> a.isInPlay() && !a.isContested()
                                                && a.optionalCard().map(Card::isDisciplineMaster).orElse(false))
                                        .findFirst()
                                        .ifPresent(discCard -> {
                                            UUID oldCtrl = discCard.controllerId();
                                            opp.detachView(discCard);
                                            discCard.set(Attributes.CONTROLLER, striker.controllerId());
                                            striker.attachView(discCard);
                                            game.view().player(oldCtrl).reconcile();
                                            game.view().player(striker.controllerId()).reconcile();
                                        });
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder attachOnStrikeEffect(
            String defId, int damage, String effectLevel, boolean burnIfMortal) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .fixedDamage(damage)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            if (damage > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(oppId)
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(damage)
                                        .build());
                            }
                            if (burnIfMortal && isSubtype(opp, "Mortal")) {
                                combat.recordPendingRegionChange(
                                        new PendingRegionChange(oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                            } else {
                                View cardView = resolveCardFromStrikeSource(game, source);
                                if (cardView != null) {
                                    cardView.setEffectLevel(effectLevel);
                                    cardView.moveTo(Region.IN_PLAY);
                                    opp.attachView(cardView);
                                    game.view().player(striker.controllerId()).reconcile();
                                }
                            }
                        })
                        .build());
    }

    private static GameActionDefinitionBuilder burnAttachedSelfAction(String cardId, String cardName, int stealth) {
        return GameActionDefinitionBuilder.create(cardId + ":burn_attached")
                .name(cardName + ": Burn Attached Card")
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> actor.attachedViews().stream()
                                .filter(a -> a.isInPlay() && !a.isContested()
                                        && cardId.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                .findFirst()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))))
                .assignable(isMinion())
                .usable((game, provider, subject) -> game != null
                        && provider != null && provider.isInPlay() && !provider.isContested()
                        && subject != null && isReadyAndUnlocked().test(game, subject)
                        && provider.attachedToId().map(subject.id()::equals).orElse(false));
    }

    private static GameActionDefinitionBuilder meleeWeaponBonusAction(
            String defId, int bonus, BiPredicate<Game, View> assignable) {
        BiPredicate<Game, View> hasMeleeWeapon = (game, subject) -> !meleeWeaponsOf(subject).isEmpty();
        return GameActionDefinitionBuilder.create()
                .combat(CombatEffectDefinition.builder(defId)
                        .duration(CombatEffectDuration.STRIKE)
                        .usableSteps(CombatStep.CHOOSE_STRIKES)
                        .onAttach((game, combat, eff) -> game.view().currentGameAction()
                                .flatMap(ga -> ga.optionalId(Attributes.TARGET_CARD))
                                .ifPresent(wid -> eff.set(Attributes.TARGET_CARD, wid)))
                        .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.WEAPON_STRIKE)
                                .allowedRanges(CLOSE_ONLY)
                                .resolver((game, combat, striker, source, declared, opposing) -> {
                                    if (opposing.kind() == StrikeKind.DODGE) {
                                        return;
                                    }
                                    View weapon = combat.attachedEffects().stream()
                                            .filter(e -> defId.equals(e.definition().id())
                                                    && e.subjectId().map(striker.id()::equals).orElse(false))
                                            .findFirst()
                                            .flatMap(e -> e.optionalId(Attributes.TARGET_CARD))
                                            .flatMap(wid -> findView(game, wid))
                                            .orElseGet(() -> meleeWeaponsOf(striker).stream().findFirst().orElse(null));
                                    if (weapon == null) {
                                        return;
                                    }
                                    int before = combat.pendingDamagePackets().size();
                                    weapon.optionalCard().flatMap(Card::weaponDefinition).ifPresent(wd -> {
                                        StrikeDefinition wStrike = wd.strike();
                                        int dmg = wStrike.fixedDamage().isPresent()
                                                ? wStrike.fixedDamage().getAsInt() + bonus
                                                : Math.max(0, combat.effectiveStrength(striker.id())
                                                        + wStrike.bonusDamage().orElse(0) + bonus);
                                        if (dmg > 0) {
                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                                    .sourceKind(DamageSourceKind.MINION)
                                                    .sourceEntityId(striker.id())
                                                    .sourceCardId(weapon.optionalString(Attributes.CARD_ID).orElse(null))
                                                    .damageType(wStrike.damageType().orElse(DamageType.NORMAL))
                                                    .initialAmount(dmg)
                                                    .build());
                                        }
                                    });
                                    if (combat.pendingDamagePackets().size() == before) {
                                        int dmg = Math.max(0, combat.effectiveStrength(striker.id()) + bonus);
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(combat.opposingMinionId(striker.id()))
                                                .sourceKind(DamageSourceKind.MINION)
                                                .sourceEntityId(striker.id())
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(dmg)
                                                .build());
                                    }
                                })
                                .build()))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> av.subject()
                                .map(s -> meleeWeaponsOf(s).stream().map(View::id).toList())
                                .orElse(List.of()))
                        .build())
                .assignable(assignable)
                .usable(allOf(atRange(CombatRange.CLOSE), hasMeleeWeapon));
    }

    private static GameActionDefinitionBuilder cancelFrenzyOnSelfAction(BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .combat()
                .reflex()
                .assignable(assignable)
                .usable(allOf(isReady(), (game, subject) -> {
                    if (game == null || subject == null
                            || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
                        return false;
                    }
                    GameActionView ga = game.view().currentGameAction().orElse(null);
                    if (ga == null || !ga.provider().flatMap(View::optionalCard).map(Card::isFrenzy).orElse(false)) {
                        return false;
                    }
                    if (ga.subjectId().map(subject.id()::equals).orElse(false)
                            || ga.optionalId(Attributes.TARGET_MINION).map(subject.id()::equals).orElse(false)) {
                        return true;
                    }
                    CombatView combat = game.view().currentCombat().orElse(null);
                    return combat != null && combat.isCombatant(subject.id())
                            && ga.subjectId().map(combat.opposingMinionId(subject.id())::equals).orElse(false);
                }))
                .usable(StandardGameActions.handProviderUsable())
                .evaluate((game, av) -> av.cancelParent());
    }

    private static GameActionDefinitionBuilder cancelOpposingGrappleAction(
            BiPredicate<Game, View> assignable,
            int bloodCost,
            java.util.function.BiConsumer<Game, GameActionView> extra) {
        BiPredicate<Game, View> usable = allOf(isReady(), opposingPlayingGrapple());
        if (bloodCost > 0) {
            usable = allOf(usable, canPayBlood(bloodCost));
        }
        return GameActionDefinitionBuilder.create()
                .combat()
                .reflex()
                .assignable(assignable)
                .usable(usable)
                .usable(StandardGameActions.handProviderUsable())
                .evaluate((game, av) -> {
                    if (bloodCost > 0) {
                        av.subject().ifPresent(s -> StandardGameActions.payBlood(s, bloodCost));
                    }
                    if (extra != null) {
                        extra.accept(game, av);
                    }
                    av.cancelParent();
                });
    }

    private static BiPredicate<Game, View> opposingPlayingCombatCard() {
        return (game, subject) -> currentOpposingGameAction(game, subject)
                .filter(ga -> ga.definition().type() == GameActionType.COMBAT)
                .isPresent();
    }

    private static BiPredicate<Game, View> opposingPlayingStrikeCard() {
        return (game, subject) -> currentOpposingGameAction(game, subject)
                .filter(ga -> ga.definition().combatEffectDefinition()
                        .flatMap(CombatEffectDefinition::strikeDefinition)
                        .isPresent())
                .isPresent();
    }

    private static BiPredicate<Game, View> opposingPlayingGrapple() {
        return (game, subject) -> currentOpposingGameAction(game, subject)
                .flatMap(GameActionView::provider)
                .flatMap(p -> p.optionalString(Attributes.CARD_ID))
                .map(GRAPPLE_CARD_IDS::contains)
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingPlayingStrikeOrGrapple() {
        return (game, subject) -> opposingPlayingStrikeCard().test(game, subject)
                || opposingPlayingGrapple().test(game, subject);
    }

    private static Optional<GameActionView> currentOpposingGameAction(Game game, View subject) {
        if (game == null || subject == null || game.view().currentWindow() != GameWindow.CANCEL_WINDOW) {
            return Optional.empty();
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null || !combat.isCombatant(subject.id())) {
            return Optional.empty();
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        return game.view().currentGameAction()
                .filter(ga -> ga.subjectId().map(oppId::equals).orElse(false));
    }

    private static CombatEffectView attachCombatSubEffect(
            Game game, CombatView combat, String defId, CombatEffectDuration duration, UUID subjectId, int uses) {
        CombatEffectView eff = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(defId)
                .duration(duration)
                .usesRemaining(uses)
                .index(combat.nextEffectSequence())
                .subjectId(subjectId)
                .build();
        combat.reconcile();
        return eff;
    }

    private static void preventHalfStrikeDamage(CombatView combat, UUID targetId) {
        for (DamagePacket pkt : combat.pendingDamagePackets()) {
            if (pkt.remaining() > 0 && !pkt.unpreventable()
                    && targetId.equals(pkt.targetMinionId())
                    && pkt.sourceKind() == DamageSourceKind.MINION) {
                int halfUp = (pkt.remaining() + 1) / 2;
                combat.applyExternalPrevention(pkt.packetId(), halfUp);
            }
        }
    }

    private static BiPredicate<Game, View> hasPreventableStrikeDamage() {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.pendingDamagePackets().stream()
                        .anyMatch(p -> p.remaining() > 0 && !p.unpreventable()
                                && subject.id().equals(p.targetMinionId())
                                && p.sourceKind() == DamageSourceKind.MINION))
                .orElse(false);
    }

    private static void upgradePacketsFromStrikerToAggravated(CombatView combat, UUID strikerId) {
        List<DamagePacket> updated = new ArrayList<>();
        boolean changed = false;
        for (DamagePacket pkt : combat.pendingDamagePackets()) {
            if (strikerId.equals(pkt.sourceEntityId()) && pkt.damageType() != DamageType.AGGRAVATED) {
                updated.add(DamagePacket.builder()
                        .packetId(pkt.packetId())
                        .targetMinionId(pkt.targetMinionId())
                        .sourceKind(pkt.sourceKind())
                        .sourceEntityId(pkt.sourceEntityId())
                        .sourceCardId(pkt.sourceCardId())
                        .damageType(DamageType.AGGRAVATED)
                        .initialAmount(pkt.initialAmount())
                        .preventedAmount(pkt.preventedAmount())
                        .unpreventable(pkt.unpreventable())
                        .fortitudeUnpreventable(pkt.fortitudeUnpreventable())
                        .build());
                changed = true;
            } else {
                updated.add(pkt);
            }
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(updated));
        }
    }

    private static void boostMinionPackets(CombatView combat, UUID strikerId, int bonus) {
        List<DamagePacket> updated = new ArrayList<>();
        boolean changed = false;
        for (DamagePacket pkt : combat.pendingDamagePackets()) {
            if (strikerId.equals(pkt.sourceEntityId()) && pkt.sourceKind() == DamageSourceKind.MINION) {
                updated.add(DamagePacket.builder()
                        .packetId(pkt.packetId())
                        .targetMinionId(pkt.targetMinionId())
                        .sourceKind(pkt.sourceKind())
                        .sourceEntityId(pkt.sourceEntityId())
                        .sourceCardId(pkt.sourceCardId())
                        .damageType(pkt.damageType())
                        .initialAmount(pkt.initialAmount() + bonus)
                        .preventedAmount(pkt.preventedAmount())
                        .unpreventable(pkt.unpreventable())
                        .fortitudeUnpreventable(pkt.fortitudeUnpreventable())
                        .build());
                changed = true;
            } else {
                updated.add(pkt);
            }
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(updated));
        }
    }

    private static boolean isHandOrMeleeStrike(Game game, DeclaredStrike strike) {
        if (strike.kind() == StrikeKind.HAND_STRIKE) {
            return true;
        }
        if (strike.kind() == StrikeKind.WEAPON_STRIKE && strike.weaponCardId() != null) {
            return findView(game, strike.weaponCardId())
                    .flatMap(View::optionalCard)
                    .flatMap(Card::weaponDefinition)
                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                    .orElse(false);
        }
        return false;
    }

    private static void damageRetainers(Game game, View host, int dmg) {
        for (View ret : List.copyOf(retainersOf(host))) {
            int life = ret.optionalInteger(Attributes.LIFE, 0);
            int remaining = life - dmg;
            if (remaining <= 0) {
                StandardGameActions.burnPermanentToAshHeap(game, ret);
            } else {
                ret.set(Attributes.LIFE, remaining);
            }
        }
    }

    private static void inflictNonCombatDamage(Game game, View target, int amount) {
        if (isAlly().test(game, target)) {
            int life = Math.max(0, target.optionalInteger(Attributes.LIFE, 0) - amount);
            target.set(Attributes.LIFE, life);
            if (life <= 0) {
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
            }
        } else {
            int blood = target.optionalInteger(Attributes.BLOOD, 0);
            if (blood >= amount) {
                StandardGameActions.payBlood(target, amount);
            } else {
                target.set(Attributes.BLOOD, 0);
                game.queue().push(Events.changeMinionRegion(
                        target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            }
        }
    }

    private static void burnUpToBlood(View vampire, int amount) {
        int available = vampire.optionalInteger(Attributes.BLOOD, 0);
        int burn = Math.min(amount, available);
        if (burn > 0) {
            StandardGameActions.payBlood(vampire, burn);
        }
    }

    private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static int capacityOf(View v) {
        return v != null ? v.integerValue(Attributes.CAPACITY, 0).value() : 0;
    }

    private static Optional<View> findView(Game game, UUID id) {
        if (game == null || id == null || !game.hasView(id)) {
            return Optional.empty();
        }
        return Optional.of(game.getView(id));
    }

    private static View resolveCardFromStrikeSource(Game game, View source) {
        if (source == null) {
            return null;
        }
        return source.optionalId(Attributes.SOURCE_CARD)
                .flatMap(cid -> findView(game, cid))
                .orElse(source);
    }

    private static Optional<View> opposingCombatant(Game game, View subject) {
        if (game == null || subject == null) {
            return Optional.empty();
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }

    private static BiPredicate<Game, View> opposingIsVampire() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp))
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingIsAlly() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp))
                .orElse(false);
    }

    private static BiPredicate<Game, View> selfReadyAndOpponentNotReady() {
        return (game, subject) -> game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> {
                    boolean selfReady = isReady().test(game, subject) && c.pendingRegionChange(subject.id()).isEmpty();
                    UUID oppId = c.opposingMinionId(subject.id());
                    View opp = game.getView(oppId);
                    boolean oppNotReady = !isReady().test(game, opp) || c.pendingRegionChange(oppId).isPresent();
                    return selfReady && oppNotReady;
                })
                .orElse(false);
    }

    private static BiPredicate<Game, View> atRange(CombatRange range) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.range() == range)
                .orElse(false);
    }

    private static BiPredicate<Game, View> isCombatRound(int round) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.round() == round)
                .orElse(false);
    }

    private static BiPredicate<Game, View> roundAtLeast(int minRound) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.round() >= minRound)
                .orElse(false);
    }

    private static BiPredicate<Game, View> thaRoundAtLeast(int minRound) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.round() >= minRound
                        || (c.round() == 1
                                && VampireSpecialRules.allowsFirstRoundBloodSorceryStrike(game, subject)))
                .orElse(false);
    }

    private static BiPredicate<Game, View> notUsedThisCombat(String key) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + key))
                .orElse(true);
    }

    private static BiPredicate<Game, View> notUsedThisRound(String key) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> !c.hasRoundUsedAction(subject.id() + ":" + key))
                .orElse(true);
    }

    private static boolean isSubtype(View v, String subtype) {
        return v != null && v.optionalCard()
                .map(c -> subtype.equalsIgnoreCase(c.get(Card.SUBTYPE)))
                .orElse(false);
    }

    private static boolean isNonWraithAlly(Game game, View v) {
        return isAlly().test(game, v) && !isSubtype(v, "Wraith");
    }

    private static boolean isVampireOrDemon(Game game, View v) {
        return isVampire().test(game, v) || isSubtype(v, "Demon");
    }

    private static List<View> retainersOf(View host) {
        return host.attachedViews().stream()
                .filter(a -> a.isInPlay() && !a.isContested()
                        && a.optionalCard().map(c -> RETAINER_TYPE.equalsIgnoreCase(c.get(Card.TYPE))).orElse(false))
                .toList();
    }

    private static List<View> nonWraithRetainers(View host) {
        return retainersOf(host).stream()
                .filter(r -> !isSubtype(r, "Wraith"))
                .toList();
    }

    private static List<View> equipmentOf(View host) {
        return host.attachedViews().stream()
                .filter(a -> a.isInPlay() && !a.isContested()
                        && a.optionalCard().map(c -> EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE))).orElse(false))
                .toList();
    }

    private static List<View> weaponsOf(View host) {
        return host.attachedViews().stream()
                .filter(a -> a.isInPlay() && !a.isContested()
                        && a.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .toList();
    }

    private static List<View> meleeWeaponsOf(View host) {
        return weaponsOf(host).stream()
                .filter(a -> a.optionalCard().flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false))
                .toList();
    }

    private static List<UUID> youngerUncontrolledIds(Game game, View actor) {
        if (game == null || actor == null) {
            return List.of();
        }
        int actorCap = capacityOf(actor);
        return game.view().player(actor.controllerId()).uncontrolled().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .filter(c -> capacityOf(c) < actorCap)
                .map(View::id)
                .toList();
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
}
