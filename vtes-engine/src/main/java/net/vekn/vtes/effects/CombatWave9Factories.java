package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Reusable card-builder factories for Wave 9 Combat cards covering pre-range lockouts,
 * first-strike/undodgeable/aggravated buffs, specialized strikes (equipment steal/destroy,
 * action-continuing S:CE, post-combat unpreventable damage, retainer splash), and combat
 * utility/maneuver/press/environmental-damage combinations.
 */
public final class CombatWave9Factories {

    private static final String COMBAT_TYPE = "Combat";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);
    private static final Set<CombatRange> LONG_ONLY = Set.of(CombatRange.LONG);

    private CombatWave9Factories() {
    }

    // =========================================================================
    // Group 1: Pre-Range Lockouts, First Strike, Undodgeable & Aggravated (12)
    // =========================================================================

    /**
     * Builds {@code Blight} ({@code 100187}): before range, max 1/combat; {@code [nec]} opposing
     * minion gets -1 strength this combat; {@code [NEC]} also forbids opposing additional strikes
     * and presses to continue combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blight(String id) {
        String infOppId = id + ":inf_opp";
        String supOppId = id + ":sup_opp";
        return combatCard(id, "Blight", "nec", 0)
                .combatEffect(CombatEffectDefinition.builder(infOppId)
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, -1, "Blight (-1 strength)"))
                .combatEffect(CombatEffectDefinition.builder(supOppId)
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, -1, "Blight (-1 strength)")
                        .additionalStrikesForbidden(true)
                        .pressToContinueForbidden(true))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                                    combat.markCombatUsedAction(s.id() + ":" + id);
                                    attachCombatSubEffect(game, combat, infOppId, CombatEffectDuration.COMBAT,
                                            combat.opposingMinionId(s.id()), -1);
                                })),
                        "nec", false, 0, notUsedThisCombat(id)))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, effect) -> effect.subject().ifPresent(s -> {
                                    combat.markCombatUsedAction(s.id() + ":" + id);
                                    attachCombatSubEffect(game, combat, supOppId, CombatEffectDuration.COMBAT,
                                            combat.opposingMinionId(s.id()), -1);
                                })),
                        "nec", true, 0, notUsedThisCombat(id)));
    }

    /**
     * Builds {@code Sanguinary Wind} ({@code 101678}): {@code [cel]} before strikes are chosen,
     * this vampire's strikes cannot be dodged this round; {@code [CEL]} usable even during strike
     * choice or resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sanguinaryWind(String id) {
        return combatCard(id, "Sanguinary Wind", "cel", 0)
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES)
                                .undodgeableStrikes(true),
                        "cel", false, 0, null))
                .gameAction(discOption(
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
    public static CardBuilder sanguineEntrapment(String id) {
        return combatCard(id, "Sanguine Entrapment", "cel qui", 0)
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
                        .usable(notUsedThisRound(id)))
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
                        .usable(notUsedThisRound(id)));
    }

    /**
     * Builds {@code Shadow Feint} ({@code 101738}): cost 1, before range; {@code [cel][obf]} first
     * strike this round; {@code [CEL][OBF]} first strike and undodgeable strikes this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowFeint(String id) {
        return combatCard(id, "Shadow Feint", "cel obf", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL))
                        .assignable(allOf(vampireWith("cel"), vampireWith("obf")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.ALL)
                                .undodgeableStrikes(true))
                        .assignable(allOf(vampireWithSuperior("cel"), vampireWithSuperior("obf")))
                        .usable(canPayBlood(1)));
    }

    /**
     * Builds {@code Silence of Death} ({@code 101782}): cost 1, before range; {@code [qui]} first
     * strike with hand and melee-weapon strikes this round; {@code [QUI]} as above with 1 optional
     * maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder silenceOfDeath(String id) {
        return combatCard(id, "Silence of Death", "qui", 1)
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.HAND_AND_MELEE),
                        "qui", false, 1, null))
                .gameAction(discOption(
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
     * Builds {@code Backstab} ({@code 100124}): cost 2, blocking vampire only, first round only;
     * {@code [cel]} first strike on initial strike this round; {@code [CEL]} as above with 1
     * limited additional strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder backstab(String id) {
        BiPredicate<Game, View> blockerRound1 = allOf(isBlockingCombatant(), isCombatRound(1));
        return combatCard(id, "Backstab", "cel", 2)
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY),
                        "cel", false, 2, blockerRound1))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY)
                                .limitedAdditionalStrike(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .filter(combat::canGainLimitedAdditionalStrike)
                                        .ifPresent(combat::addLimitedAdditionalStrike)),
                        "cel", true, 2, blockerRound1));
    }

    /**
     * Builds {@code Raking Talons} ({@code 101538}): Gargoyle, before range, max 1/combat;
     * hand strikes deal aggravated damage for the remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rakingTalons(String id) {
        return combatCard(id, "Raking Talons", null, 0)
                .clan("Gargoyle")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":agg")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .aggravatedHandDamage(true)
                                .onAttach((game, combat, eff) -> eff.subject()
                                        .ifPresent(s -> combat.markCombatUsedAction(s.id() + ":" + id))))
                        .assignable(vampireOfClan("Gargoyle"))
                        .usable(notUsedThisCombat(id)));
    }

    /**
     * Builds {@code Spirit Claws} ({@code 101847}): cost 1, Action / Combat; {@code [pro]} hand
     * strikes aggravated this round; {@code [pro][spi]} maneuver and hand strikes aggravated this
     * round; {@code [PRO][SPI]} +1 stealth Unique action equipping permanent aggravated hand strikes.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spiritClaws(String id) {
        return CardBuilder.create(id)
                .name("Spirit Claws")
                .type("Action / Combat")
                .disciplines("pro spi")
                .bloodCost(1)
                .unique()
                .attributeEffect(VampireAbilityFactories.aggravatedHandDamage())
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":pro")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .aggravatedHandDamage(true),
                        "pro", false, 1, null))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pro_spi")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .aggravatedHandDamage(true)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build()))
                        .assignable(allOf(vampireWith("pro"), vampireWith("spi")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .resolveAction((game, action) -> action.sourceCard().ifPresent(card ->
                                        action.actingMinion().ifPresent(actor -> {
                                            card.moveTo(Region.IN_PLAY);
                                            actor.attachView(card);
                                            game.checkContest(card);
                                            game.reconcile();
                                        }))))
                        .assignable(allOf(vampireWithSuperior("pro"), vampireWithSuperior("spi")))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))));
    }

    /**
     * Builds {@code Fire in the Blood} ({@code 100734}): cost 1, before range; {@code [pot]} +1
     * strength for remainder of combat; {@code [POT]} +1 strength this round, increasing by +1
     * each subsequent round of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fireInTheBlood(String id) {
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
        return combatCard(id, "Fire in the Blood", "pot", 1)
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .delta(Attributes.STRENGTH, 1, "Fire in the Blood (+1 strength)"),
                        "pot", false, 1, null))
                .gameAction(discOption(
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
     * Builds {@code Thoughts Betrayed} ({@code 101976}): cost 2, before range on first round;
     * {@code [dom]} opposing minion takes 1 additional damage during normal strike resolution on
     * round 1; {@code [DOM]} opposing minion cannot play strike cards for the duration of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thoughtsBetrayed(String id) {
        return combatCard(id, "Thoughts Betrayed", "dom", 2)
                .gameAction(discOption(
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
                        "dom", false, 2, isCombatRound(1)))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .forbidsStrike((game, combat, eff, striker, candidate) -> {
                                    if (eff.subjectId().map(striker.id()::equals).orElse(true)) {
                                        return Optional.empty();
                                    }
                                    if (candidate.sourceCardId() != null && candidate.weaponCardId() == null) {
                                        return Optional.of("Thoughts Betrayed forbids playing strike cards this combat");
                                    }
                                    return Optional.empty();
                                }),
                        "dom", true, 2, isCombatRound(1)));
    }

    /**
     * Builds {@code Thin Blood} ({@code 101970}): cost 1, close range before strikes, max 1/round;
     * {@code [qui]} opposing vampire burns 1 blood; {@code [QUI]} opposing vampire burns 2 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thinBlood(String id) {
        BiPredicate<Game, View> usable = allOf(atRange(CombatRange.CLOSE), opposingIsVampire(), notUsedThisRound(id));
        return combatCard(id, "Thin Blood", "qui", 1)
                .gameAction(discOption(burnOpponentBloodBeforeStrikes(id + ":inf", id, 1), "qui", false, 1, usable))
                .gameAction(discOption(burnOpponentBloodBeforeStrikes(id + ":sup", id, 2), "qui", true, 1, usable));
    }

    /**
     * Builds {@code Blood to Water} ({@code 100214}): cost 2, close range before strike resolution,
     * not first round; {@code [tha]} burn opposing ally or opposing vampire burns 3 blood;
     * {@code [THA]} opposing vampire burns 5 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodToWater(String id) {
        BiPredicate<Game, View> baseCond = allOf(atRange(CombatRange.CLOSE), roundAtLeast(2));
        return combatCard(id, "Blood to Water", "tha", 2)
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":inf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                                    View opp = game.getView(combat.opposingMinionId(subId));
                                    if (opp == null) {
                                        return;
                                    }
                                    if (isAlly().test(game, opp)) {
                                        combat.recordPendingRegionChange(new PendingRegionChange(
                                                opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                    } else if (isVampire().test(game, opp)) {
                                        burnUpToBlood(opp, 3);
                                    }
                                })),
                        "tha", false, 2, baseCond))
                .gameAction(discOption(
                        CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(subId -> {
                                    View opp = game.getView(combat.opposingMinionId(subId));
                                    if (opp != null && isVampire().test(game, opp)) {
                                        burnUpToBlood(opp, 5);
                                    }
                                })),
                        "tha", true, 2, allOf(baseCond, opposingIsVampire())));
    }

    // =========================================================================
    // Group 2: High-Impact Strikes (16)
    // =========================================================================

    /**
     * Builds {@code Ahriman's Demesne} ({@code 100027}): cost 2, long range, not first round;
     * {@code [obt]} 1R aggravated; {@code [OBT]} 1R aggravated and if opposing vampire would go to
     * torpor during resolution of this strike, burn them instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ahrimansDemesne(String id) {
        BiPredicate<Game, View> cond = allOf(atRange(CombatRange.LONG), roundAtLeast(2));
        String burnMarkerId = id + ":burn_torpor";
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(LONG_ONLY)
                        .fixedDamage(1)
                        .damageType(DamageType.AGGRAVATED)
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
                                    .sourceCardId(id)
                                    .damageType(DamageType.AGGRAVATED)
                                    .initialAmount(1)
                                    .build());
                            attachCombatSubEffect(game, combat, burnMarkerId, CombatEffectDuration.ROUND, oppId, -1);
                        })
                        .build());
        return combatCard(id, "Ahriman's Demesne", "obt", 2)
                .combatEffect(CombatEffectDefinition.builder(burnMarkerId)
                        .duration(CombatEffectDuration.ROUND)
                        .onRoundEnd((game, combat, eff) -> upgradeTorporToBurn(game, combat, eff))
                        .onCombatEnd((game, combat, eff) -> upgradeTorporToBurn(game, combat, eff)))
                .gameAction(discOption(
                        fixedStrikeEffect(id + ":inf", 1, DamageType.AGGRAVATED, LONG_ONLY, false, false, false),
                        "obt", false, 2, cond))
                .gameAction(discOption(sup, "obt", true, 2, cond));
    }

    /**
     * Builds {@code Alpha Glint} ({@code 100040}): cost 1, not usable vs ally or older vampire;
     * {@code [ani][for]} Strike: combat ends; {@code [ANI][FOR]} before range: combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder alphaGlint(String id) {
        BiPredicate<Game, View> vsYoungerOrEqualVamp = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isVampire().test(game, opp)
                        && opp.optionalInteger(Attributes.CAPACITY, 0)
                                <= subject.optionalInteger(Attributes.CAPACITY, 0))
                .orElse(false);
        return combatCard(id, "Alpha Glint", "ani for", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(sceEffect(id + ":inf", BOTH_RANGES, false))
                        .assignable(allOf(vampireWith("ani"), vampireWith("for")))
                        .usable(allOf(canPayBlood(1), vsYoungerOrEqualVamp)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":sup")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> combat.enterEndOfCombat()))
                        .assignable(allOf(vampireWithSuperior("ani"), vampireWithSuperior("for")))
                        .usable(allOf(canPayBlood(1), vsYoungerOrEqualVamp)));
    }

    /**
     * Builds {@code Anesthetic Touch} ({@code 100066}): close range; {@code [aus]} Strike: dodge;
     * {@code [obe]} hand strike and combat ends immediately after strike resolution;
     * {@code [OBE]} as {@code [obe]} with first strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder anestheticTouch(String id) {
        return combatCard(id, "Anesthetic Touch", "obe aus", 0)
                .gameAction(discOption(
                        dodgeEffect(id + ":aus", CLOSE_ONLY),
                        "aus", false, 0, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(
                        anestheticHandStrike(id + ":obe", false),
                        "obe", false, 0, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(
                        anestheticHandStrike(id + ":sup", true),
                        "obe", true, 0, atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Blessing of Durga Syn} ({@code 100183}): cost 2; {@code [chi]} Strike: steal
     * equipment; {@code [CHI]} as above with first strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blessingOfDurgaSyn(String id) {
        BiPredicate<Game, View> hasOppEquip = allOf(atRange(CombatRange.CLOSE), opposingHasEquipment());
        return combatCard(id, "Blessing of Durga Syn", "chi", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(stealEquipmentStrikeEffect(id + ":inf", false))
                        .argument(opposingEquipmentArgument())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(canPayBlood(2), hasOppEquip)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(stealEquipmentStrikeEffect(id + ":sup", true))
                        .argument(opposingEquipmentArgument())
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(canPayBlood(2), hasOppEquip)));
    }

    /**
     * Builds {@code Shattering Blow} ({@code 101760}): {@code [pot]} Strike: destroy equipment;
     * {@code [POT]} as above with first strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shatteringBlow(String id) {
        BiPredicate<Game, View> hasOppEquip = allOf(atRange(CombatRange.CLOSE), opposingHasEquipment());
        return combatCard(id, "Shattering Blow", "pot", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(burnAttachedStrikeEffect(id + ":inf", false, true, false))
                        .argument(opposingEquipmentArgument())
                        .assignable(vampireWith("pot"))
                        .usable(hasOppEquip))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(burnAttachedStrikeEffect(id + ":sup", true, true, false))
                        .argument(opposingEquipmentArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(hasOppEquip));
    }

    /**
     * Builds {@code Collapse the Arches} ({@code 100377}): blocking vampire of a directed action,
     * long range only; {@code [tha]} 2R + optional press; {@code [vis]} 4R undodgeable;
     * {@code [VIS]} 4R undodgeable + first strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder collapseTheArches(String id) {
        BiPredicate<Game, View> cond = allOf(isBlockingDirectedAction(), atRange(CombatRange.LONG));
        CombatEffectDefinition.Builder thaEff = CombatEffectDefinition.builder(id + ":tha")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":tha", StrikeKind.SPECIAL)
                        .allowedRanges(LONG_ONLY)
                        .fixedDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver(fixedDamageResolver(2, DamageType.NORMAL, false, false))
                        .build())
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return combatCard(id, "Collapse the Arches", "vis tha", 0)
                .gameAction(discOption(thaEff, "tha", false, 0, cond))
                .gameAction(discOption(
                        fixedStrikeEffect(id + ":vis", 4, DamageType.NORMAL, LONG_ONLY, true, false, false),
                        "vis", false, 0, cond))
                .gameAction(discOption(
                        fixedStrikeEffect(id + ":sup", 4, DamageType.NORMAL, LONG_ONLY, true, true, false),
                        "vis", true, 0, cond));
    }

    /**
     * Builds {@code Donnybrook} ({@code 100576}): Anarch, close range; {@code [obf]} burn
     * equipment or retainer with first strike; {@code [pro]} aggravated hand strike;
     * {@code [ser]} steal 2 blood or life (becoming blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder donnybrook(String id) {
        BiPredicate<Game, View> anarch = hasSect(Sect.ANARCH);
        return combatCard(id, "Donnybrook", "obf pro ser", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(burnAttachedStrikeEffect(id + ":obf", true, true, true))
                        .argument(opposingEquipmentOrRetainerArgument())
                        .assignable(allOf(anarch, vampireWith("obf")))
                        .usable(allOf(atRange(CombatRange.CLOSE), opposingHasEquipmentOrRetainer())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pro")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                                        id + ":pro", 0, DamageType.AGGRAVATED, false, false, false)))
                        .assignable(allOf(anarch, vampireWith("pro")))
                        .usable(atRange(CombatRange.CLOSE)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(stealBloodOrLifeStrikeEffect(id + ":ser", 2))
                        .assignable(allOf(anarch, vampireWith("ser")))
                        .usable(atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Flames of the Netherworld} ({@code 100741}): {@code [tha]} long range, burn 1
     * blood to strike 1R aggravated; {@code [dai]} 1 aggravated (close); {@code [DAI]} 1R aggravated.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder flamesOfTheNetherworld(String id) {
        CombatEffectDefinition.Builder thaEff = fixedStrikeEffect(
                id + ":tha", 1, DamageType.AGGRAVATED, LONG_ONLY, false, false, false)
                .onAttach((game, combat, eff) -> eff.subject()
                        .ifPresent(s -> StandardGameActions.payBlood(s, 1)));
        return combatCard(id, "Flames of the Netherworld", "dai tha", 0)
                .gameAction(discOption(thaEff, "tha", false, 0, allOf(atRange(CombatRange.LONG), canPayBlood(1))))
                .gameAction(discOption(
                        fixedStrikeEffect(id + ":dai", 1, DamageType.AGGRAVATED, CLOSE_ONLY, false, false, false),
                        "dai", false, 0, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(
                        fixedStrikeEffect(id + ":sup", 1, DamageType.AGGRAVATED, BOTH_RANGES, false, false, false),
                        "dai", true, 0, null));
    }

    /**
     * Builds {@code Hálito Negro} ({@code 102381}): cost 1; {@code [obl]} or {@code [tha]} 2R
     * damage on opposing minion and 1R on all retainers on opposing minion;
     * {@code [OBL]} or {@code [THA]} 3R on opposing minion and 2R on all retainers.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder halitoNegro(String id) {
        return combatCard(id, "Hálito Negro", "obl tha", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(halitoStrikeEffect(id + ":inf", 2, 1))
                        .assignable(anyOf(vampireWith("obl"), vampireWith("tha")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(halitoStrikeEffect(id + ":sup", 3, 2))
                        .assignable(anyOf(vampireWithSuperior("obl"), vampireWithSuperior("tha")))
                        .usable(canPayBlood(1)));
    }

    /**
     * Builds {@code Loving Agony} ({@code 101128}): cost 1, close range; {@code [ani]} hand strike
     * +1; {@code [val]} S:CE + 1 unpreventable damage after combat ends; {@code [VAL]} as
     * {@code [val]}, with optional mode to burn 1 extra blood and unlock before combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lovingAgony(String id) {
        return combatCard(id, "Loving Agony", "val ani", 1)
                .gameAction(discOption(
                        handBonusStrikeEffect(id + ":ani", 1),
                        "ani", false, 1, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(
                        sceWithPostCombatDamage(id + ":val", CLOSE_ONLY, 1, false, false),
                        "val", false, 1, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(
                        sceWithPostCombatDamage(id + ":sup", CLOSE_ONLY, 1, false, false),
                        "val", true, 1, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(
                        sceWithPostCombatDamage(id + ":sup_unlock", CLOSE_ONLY, 1, false, true),
                        "val", true, 1, allOf(atRange(CombatRange.CLOSE), canPayBlood(2))));
    }

    /**
     * Builds {@code Projectile} ({@code 101493}): {@code [cel]} Strike: 1R undodgeable or ranged
     * weapon strike undodgeable; {@code [CEL]} as above with 1 limited additional strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder projectile(String id) {
        return combatCard(id, "Projectile", "cel", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(projectileStrikeEffect(id + ":inf", false))
                        .argument(optionalRangedWeaponArgument())
                        .assignable(vampireWith("cel")))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(projectileStrikeEffect(id + ":sup", true))
                        .argument(optionalRangedWeaponArgument())
                        .assignable(vampireWithSuperior("cel")));
    }

    /**
     * Builds {@code Riposte} ({@code 101637}): cost 1, not first round; {@code [cel]} S:CE and if
     * range is close, inflict 1 unpreventable damage to opposing minion after combat ends;
     * {@code [CEL]} inflict 2 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder riposte(String id) {
        return combatCard(id, "Riposte", "cel", 1)
                .gameAction(discOption(
                        sceWithPostCombatDamage(id + ":inf", BOTH_RANGES, 1, true, false),
                        "cel", false, 1, roundAtLeast(2)))
                .gameAction(discOption(
                        sceWithPostCombatDamage(id + ":sup", BOTH_RANGES, 2, true, false),
                        "cel", true, 1, roundAtLeast(2)));
    }

    /**
     * Builds {@code Toreador's Bane} ({@code 101991}): usable vs Toreador, Toreador antitribu,
     * ally, or younger vampire; {@code [pre]} S:CE; {@code [mel]} S:CE and continue non-bleed
     * non-political action; {@code [MEL]} S:CE and continue any action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder toreadorsBane(String id) {
        BiPredicate<Game, View> targetOk = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> isAlly().test(game, opp)
                        || hasClan("Toreador").test(game, opp)
                        || hasClan("Toreador antitribu").test(game, opp)
                        || (isVampire().test(game, opp)
                                && opp.optionalInteger(Attributes.CAPACITY, 0)
                                        < subject.optionalInteger(Attributes.CAPACITY, 0)))
                .orElse(false);
        return combatCard(id, "Toreador's Bane", "mel pre", 0)
                .gameAction(discOption(sceEffect(id + ":pre", BOTH_RANGES, false), "pre", false, 0, targetOk))
                .gameAction(discOption(
                        sceContinueActionEffect(id + ":mel", BOTH_RANGES, false, false),
                        "mel", false, 0, targetOk))
                .gameAction(discOption(
                        sceContinueActionEffect(id + ":sup", BOTH_RANGES, true, true),
                        "mel", true, 0, targetOk));
    }

    /**
     * Builds {@code Vengeance of Samiel} ({@code 102106}): cost 1; {@code [pot]} hand or melee
     * weapon strike +1; {@code [val]} as above, undodgeable; {@code [VAL]} +2, undodgeable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vengeanceOfSamiel(String id) {
        return combatCard(id, "Vengeance of Samiel", "val pot", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(handOrMeleeStrikeEffect(id + ":pot", 1, 1, false, false, null))
                        .argument(optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(canPayBlood(1), atRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(handOrMeleeStrikeEffect(id + ":val", 1, 1, true, false, null))
                        .argument(optionalMeleeWeaponArgument())
                        .assignable(vampireWith("val"))
                        .usable(allOf(canPayBlood(1), atRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(handOrMeleeStrikeEffect(id + ":sup", 2, 2, true, false, null))
                        .argument(optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(canPayBlood(1), atRange(CombatRange.CLOSE))));
    }

    /**
     * Builds {@code Still the Mortal Flesh} ({@code 101871}): cost 1, usable vs ally or younger
     * vampire (not mummy/wraith/zombie); {@code [dom]} maneuver or press; {@code [DOM]} Strike:
     * burn opposing ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stillTheMortalFlesh(String id) {
        BiPredicate<Game, View> validOpp = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> {
                    String subtype = opp.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
                    String lower = subtype == null ? "" : subtype.toLowerCase();
                    if (lower.contains("mummy") || lower.contains("wraith") || lower.contains("zombie")) {
                        return false;
                    }
                    return isAlly().test(game, opp)
                            || (isVampire().test(game, opp)
                                    && opp.optionalInteger(Attributes.CAPACITY, 0)
                                            < subject.optionalInteger(Attributes.CAPACITY, 0));
                })
                .orElse(false);
        CombatEffectDefinition.Builder burnAlly = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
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
        return combatCard(id, "Still the Mortal Flesh", "dom", 1)
                .gameAction(discOption(maneuverEffect(id + ":man", CombatRangeDirection.EITHER), "dom", false, 1, validOpp))
                .gameAction(discOption(pressEffect(id + ":press", PressDirection.EITHER), "dom", false, 1, validOpp))
                .gameAction(discOption(burnAlly, "dom", true, 1,
                        allOf(validOpp, opposingIsAlly(), atRange(CombatRange.CLOSE))));
    }

    /**
     * Builds {@code Weakness} ({@code 102163}): cost 1; {@code [qui]} Strike: burn one Master:
     * Discipline card on opposing vampire (removing excess blood); {@code [QUI]} as above and
     * inflict 1 damage on opposing vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder weakness(String id) {
        BiPredicate<Game, View> hasOppMasterDisc = allOf(
                atRange(CombatRange.CLOSE), opposingIsVampire(), opposingHasMasterDiscipline());
        return combatCard(id, "Weakness", "qui", 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(weaknessStrikeEffect(id + ":inf", false))
                        .argument(opposingMasterDisciplineArgument())
                        .assignable(vampireWith("qui"))
                        .usable(allOf(canPayBlood(1), hasOppMasterDisc)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(weaknessStrikeEffect(id + ":sup", true))
                        .argument(opposingMasterDisciplineArgument())
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(canPayBlood(1), hasOppMasterDisc)));
    }

    // =========================================================================
    // Group 3: Maneuvers, Presses, Range Control, Env Damage & Combos (14)
    // =========================================================================

    /**
     * Builds {@code Brick by Brick} ({@code 100252}): cost 1; {@code [tha]} maneuver;
     * {@code [vis]} 2R + 1 optional maneuver; {@code [VIS]} before range: set range for this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brickByBrick(String id) {
        CombatEffectDefinition.Builder visEff = CombatEffectDefinition.builder(id + ":vis")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .strikeDefinition(StrikeDefinition.builder(id + ":vis", StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
                        .fixedDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver(fixedDamageResolver(2, DamageType.NORMAL, false, false))
                        .build());
        return combatCard(id, "Brick by Brick", "vis tha", 1)
                .gameAction(discOption(maneuverEffect(id + ":tha", CombatRangeDirection.EITHER), "tha", false, 1, null))
                .gameAction(discOption(visEff, "vis", false, 1, null))
                .gameAction(discOption(setRangeEffect(id + ":sup_close", CombatRange.CLOSE), "vis", true, 1, null))
                .gameAction(discOption(setRangeEffect(id + ":sup_long", CombatRange.LONG), "vis", true, 1, null));
    }

    /**
     * Builds {@code Chameleon's Colors} ({@code 100321}): cost 1; {@code [ani]} maneuver;
     * {@code [spi]} press, or maneuver with optional press; {@code [SPI]} long range S:CE
     * continuing non-bleed actions as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chameleonsColors(String id) {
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
        return combatCard(id, "Chameleon's Colors", "spi ani", 1)
                .gameAction(discOption(maneuverEffect(id + ":ani", CombatRangeDirection.EITHER), "ani", false, 1, null))
                .gameAction(discOption(pressEffect(id + ":spi_press", PressDirection.EITHER), "spi", false, 1, null))
                .gameAction(discOption(spiManPress, "spi", false, 1, null))
                .gameAction(discOption(
                        sceContinueActionEffect(id + ":sup", LONG_ONLY, false, true),
                        "spi", true, 1, atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Circle} ({@code 100349}): requires Flight; press, and if another round of
     * combat occurs, grants 1 optional maneuver during that next round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder circle(String id) {
        String nextManId = id + ":next_man";
        return combatCard(id, "Circle", "fli", 0)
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
                                            CombatEffectView man = attachCombatSubEffect(
                                                    game, combat, nextManId, CombatEffectDuration.COMBAT, subId, 1);
                                            man.set(Attributes.COUNTERS, combat.round() + 1);
                                        });
                                    }
                                }))
                        .assignable(allOf(isMinion(), hasFlight())));
    }

    /**
     * Builds {@code Crawling Chamber} ({@code 100439}): {@code [tha]} maneuver to long;
     * {@code [vis]} maneuver or press; {@code [VIS]} before range, max 1/combat: opposing minion
     * takes 1R damage each round during the press step.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder crawlingChamber(String id) {
        return combatCard(id, "Crawling Chamber", "vis tha", 0)
                .gameAction(discOption(maneuverEffect(id + ":tha", CombatRangeDirection.LONG), "tha", false, 0, null))
                .gameAction(discOption(maneuverEffect(id + ":vis_man", CombatRangeDirection.EITHER), "vis", false, 0, null))
                .gameAction(discOption(pressEffect(id + ":vis_press", PressDirection.EITHER), "vis", false, 0, null))
                .gameAction(discOption(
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
                        "vis", true, 0, notUsedThisCombat(id)));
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
    public static CardBuilder darkSteel(String id) {
        String manId = id + ":man_close";
        return combatCard(id, "Dark Steel", "obt pot", 0)
                .combatEffect(CombatEffectDefinition.builder(manId)
                        .duration(CombatEffectDuration.ROUND)
                        .maneuverGrant(ManeuverGrant.builder("maneuver")
                                .direction(CombatRangeDirection.CLOSE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(darkSteelEffect(id + ":inf", id, manId, 1))
                        .assignable(allOf(vampireWith("obt"), vampireWith("pot")))
                        .usable(notUsedThisCombat(id)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(darkSteelEffect(id + ":sup", id, manId, 2))
                        .assignable(allOf(vampireWithSuperior("obt"), vampireWithSuperior("pot")))
                        .usable(notUsedThisCombat(id)));
    }

    /**
     * Builds {@code Quick Meld} ({@code 101530}): {@code [pro]} maneuver; {@code [PRO]} maneuver
     * and once this round may burn 1 blood for an additional maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder quickMeld(String id) {
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .maneuverGrant(ManeuverGrant.builder("maneuver_extra")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .bloodCost(1)
                        .build());
        return combatCard(id, "Quick Meld", "pro", 0)
                .gameAction(discOption(maneuverEffect(id + ":inf", CombatRangeDirection.EITHER), "pro", false, 0, null))
                .gameAction(discOption(sup, "pro", true, 0, null));
    }

    /**
     * Builds {@code Swoop} ({@code 101918}): requires Flight, max 1/round; maneuver to close range
     * and +1 strength on initial strike this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swoop(String id) {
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
        return combatCard(id, "Swoop", "fli", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":swoop")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.CLOSE)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .attributeEffect(initialStrikeStrength)
                                .onAttach((game, combat, eff) -> eff.subject()
                                        .ifPresent(s -> combat.markRoundUsedAction(s.id() + ":" + id))))
                        .assignable(allOf(isMinion(), hasFlight()))
                        .usable(notUsedThisRound(id)));
    }

    /**
     * Builds {@code Mighty Grapple} ({@code 101209}): Grapple; {@code [pot]} press to continue;
     * {@code [POT]} hand or melee weapon strike +1 with 1 optional press to continue.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mightyGrapple(String id) {
        return combatCard(id, "Mighty Grapple", "pot", 0)
                .gameAction(discOption(pressEffect(id + ":inf", PressDirection.CONTINUE), "pot", false, 0, null))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(handOrMeleeStrikeEffect(id + ":sup", 1, 1, false, false, PressDirection.CONTINUE))
                        .argument(optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Far Fatuus} ({@code 100702}): cost 2, long range; {@code [chi]} Strike: 2R
     * damage; {@code [CHI]} as above and prevent all damage from opponent's strikes this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder farFatuus(String id) {
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(LONG_ONLY)
                        .fixedDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver(fixedDamageResolver(2, DamageType.NORMAL, false, false))
                        .build())
                .preventionSpec(DamagePreventionSpec.builder("prevent")
                        .amount(Integer.MAX_VALUE)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.UNLIMITED)
                        .build());
        return combatCard(id, "Far Fatuus", "chi", 2)
                .gameAction(discOption(
                        fixedStrikeEffect(id + ":inf", 2, DamageType.NORMAL, LONG_ONLY, false, false, false),
                        "chi", false, 2, atRange(CombatRange.LONG)))
                .gameAction(discOption(sup, "chi", true, 2, atRange(CombatRange.LONG)));
    }

    /**
     * Builds {@code Lead Fist} ({@code 101077}): {@code [tha]} hand strike +1; {@code [vis]} hand
     * strike +1 and once this round may burn 1 blood for a press to continue; {@code [VIS]} as
     * {@code [vis]} at +2 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder leadFist(String id) {
        return combatCard(id, "Lead Fist", "vis tha", 0)
                .gameAction(discOption(handBonusStrikeEffect(id + ":tha", 1), "tha", false, 0, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(leadFistStrikeEffect(id + ":vis", 1), "vis", false, 0, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(leadFistStrikeEffect(id + ":sup", 2), "vis", true, 0, atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Psychic Assault} ({@code 101508}): {@code [aus]} Strike: 1R normal damage
     * (unpreventable if Black Hand); {@code [AUS]} 2R normal damage (unpreventable if Black Hand).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder psychicAssault(String id) {
        return combatCard(id, "Psychic Assault", "aus", 0)
                .gameAction(discOption(psychicAssaultEffect(id + ":inf", 1), "aus", false, 0, null))
                .gameAction(discOption(psychicAssaultEffect(id + ":sup", 2), "aus", true, 0, null));
    }

    /**
     * Builds {@code Necrosis} ({@code 101268}): {@code [pot]} hand strike +1; {@code [thn]} hand
     * strike +2; {@code [THN]} hand strike +2 and opposing vampire takes 1 unpreventable
     * environmental damage during press step this round (if made at close range).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder necrosis(String id) {
        String envId = id + ":press_env";
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id + ":sup", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .bonusDamage(2)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (combat.range() == CombatRange.CLOSE) {
                                View opp = game.getView(combat.opposingMinionId(striker.id()));
                                if (opp != null && isVampire().test(game, opp)) {
                                    attachCombatSubEffect(game, combat, envId, CombatEffectDuration.ROUND,
                                            striker.id(), -1);
                                }
                            }
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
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
                                        .build());
                            }
                        })
                        .build());
        return combatCard(id, "Necrosis", "thn pot", 0)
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
                .gameAction(discOption(handBonusStrikeEffect(id + ":pot", 1), "pot", false, 0, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(handBonusStrikeEffect(id + ":thn", 2), "thn", false, 0, atRange(CombatRange.CLOSE)))
                .gameAction(discOption(sup, "thn", true, 0, atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Brute Force} ({@code 100264}): do not replace until after combat;
     * {@code [pot]} hand strike +1 or melee weapon strike +2;
     * {@code [POT]} hand strike +2 or melee weapon strike +3.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bruteForce(String id) {
        return combatCard(id, "Brute Force", "pot", 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(handOrMeleeStrikeEffect(id + ":inf", 1, 2, false, true, null))
                        .argument(optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(atRange(CombatRange.CLOSE)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(handOrMeleeStrikeEffect(id + ":sup", 2, 3, false, true, null))
                        .argument(optionalMeleeWeaponArgument())
                        .assignable(vampireWithSuperior("pot"))
                        .usable(atRange(CombatRange.CLOSE)));
    }

    /**
     * Builds {@code Decapitate} ({@code 100511}): cost 2; {@code [pot]} hand or melee weapon strike
     * +2; {@code [POT]} usable when opposing vampire is going to torpor (not usable by a vampire
     * being burned or going to torpor): burn opposing vampire instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder decapitate(String id) {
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
        return combatCard(id, "Decapitate", "pot", 2)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(handOrMeleeStrikeEffect(id + ":inf", 2, 2, false, false, null))
                        .argument(optionalMeleeWeaponArgument())
                        .assignable(vampireWith("pot"))
                        .usable(allOf(canPayBlood(2), atRange(CombatRange.CLOSE))))
                .gameAction(discOption(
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

    // =========================================================================
    // Shared Composable Helpers
    // =========================================================================

    private static CardBuilder combatCard(String id, String name, String disciplines, int bloodCost) {
        CardBuilder builder = CardBuilder.create(id).name(name).type(COMBAT_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            builder.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            builder.bloodCost(bloodCost);
        }
        return builder;
    }

    private static GameActionDefinitionBuilder discOption(
            CombatEffectDefinition.Builder effect,
            String discCode,
            boolean superior,
            int bloodCost,
            BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .combat(effect)
                .assignable(superior ? vampireWithSuperior(discCode) : vampireWith(discCode));
        BiPredicate<Game, View> usable = bloodCost > 0 ? canPayBlood(bloodCost) : null;
        if (extraUsable != null) {
            usable = usable == null ? extraUsable : allOf(usable, extraUsable);
        }
        if (usable != null) {
            b.usable(usable);
        }
        return b;
    }

    private static CombatEffectView attachCombatSubEffect(
            Game game,
            CombatView combat,
            String defId,
            CombatEffectDuration duration,
            UUID subjectId,
            int usesRemaining) {
        CombatEffectView eff = CombatEffectView.builder(game)
                .combatId(combat.id())
                .definitionId(defId)
                .duration(duration)
                .usesRemaining(usesRemaining)
                .index(combat.nextEffectSequence())
                .subjectId(subjectId)
                .build();
        combat.reconcile();
        return eff;
    }

    private static CombatEffectDefinition.Builder burnOpponentBloodBeforeStrikes(
            String defId, String cardId, int amount) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.BEFORE_STRIKES)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    combat.markRoundUsedAction(s.id() + ":" + cardId);
                    View opp = game.getView(combat.opposingMinionId(s.id()));
                    if (opp != null && isVampire().test(game, opp)) {
                        burnUpToBlood(opp, amount);
                    }
                }));
    }

    private static void burnUpToBlood(View vampire, int amount) {
        int current = vampire.optionalInteger(Attributes.BLOOD, 0);
        if (current > 0) {
            vampire.set(Attributes.BLOOD, Math.max(0, current - amount));
        }
    }

    private static void upgradeTorporToBurn(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(oppId -> {
            View opp = game.getView(oppId);
            if (opp != null && isVampire().test(game, opp) && combat.isGoingToTorpor(oppId)) {
                combat.recordPendingRegionChange(new PendingRegionChange(
                        oppId, Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
            }
        });
    }

    private static CombatEffectDefinition.Builder fixedStrikeEffect(
            String id,
            int amount,
            DamageType damageType,
            Set<CombatRange> ranges,
            boolean undodgeable,
            boolean firstStrike,
            boolean unpreventable) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(ranges)
                        .fixedDamage(amount)
                        .damageType(damageType)
                        .undodgeable(undodgeable)
                        .firstStrike(firstStrike)
                        .resolver(fixedDamageResolver(amount, damageType, undodgeable, unpreventable))
                        .build());
    }

    private static StrikeDefinition.StrikeResolver fixedDamageResolver(
            int amount, DamageType damageType, boolean undodgeable, boolean unpreventable) {
        return (game, combat, striker, source, declared, opposing) -> {
            if (!undodgeable && opposing.kind() == StrikeKind.DODGE) {
                return;
            }
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(combat.opposingMinionId(striker.id()))
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(striker.id())
                    .sourceCardId(source != null ? source.optionalString(Attributes.CARD_ID).orElse(null) : null)
                    .damageType(damageType)
                    .initialAmount(amount)
                    .unpreventable(unpreventable)
                    .build());
        };
    }

    private static CombatEffectDefinition.Builder handBonusStrikeEffect(String id, int bonus) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.handStrikeBonus(
                        id, bonus, DamageType.NORMAL, false, false, false));
    }

    private static CombatEffectDefinition.Builder dodgeEffect(String id, Set<CombatRange> ranges) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.DODGE)
                        .allowedRanges(ranges)
                        .build());
    }

    private static CombatEffectDefinition.Builder sceEffect(
            String id, Set<CombatRange> ranges, boolean continueAction) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(ranges)
                        .continueActionAfterCombat(continueAction)
                        .build());
    }

    private static CombatEffectDefinition.Builder sceContinueActionEffect(
            String id, Set<CombatRange> ranges, boolean allowBleed, boolean allowPolitical) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(ranges)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (!combat.isActingMinion(striker.id())) {
                                return;
                            }
                            ActionView action = game.view().currentAction().orElse(null);
                            if (action == null) {
                                return;
                            }
                            boolean isBleed = action.definition().actionKind() == ActionKind.BLEED;
                            boolean isPolitical = action.definition().actionKind() == ActionKind.POLITICAL
                                    || action.definition().referendumDefinitionId().isPresent();
                            if ((!isBleed || allowBleed) && (!isPolitical || allowPolitical)) {
                                combat.setContinueActionAfterCombat(true);
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder sceWithPostCombatDamage(
            String id,
            Set<CombatRange> ranges,
            int postCombatDamage,
            boolean requireCloseForDamage,
            boolean burnOneToUnlock) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.COMBAT_ENDS)
                        .allowedRanges(ranges)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (burnOneToUnlock) {
                                StandardGameActions.payBlood(striker, 1);
                                striker.set(Attributes.LOCKED, false);
                            }
                            boolean dealDmg = !requireCloseForDamage || combat.range() == CombatRange.CLOSE;
                            if (source != null) {
                                source.set(Attributes.COUNTERS, dealDmg ? postCombatDamage : 0);
                            }
                        })
                        .build())
                .onCombatEnd((game, combat, eff) -> {
                    int dmg = eff.optionalInteger(Attributes.COUNTERS, 0);
                    if (dmg > 0) {
                        eff.subjectId().ifPresent(subId ->
                                combat.applyPostCombatUnpreventableDamage(combat.opposingMinionId(subId), dmg));
                    }
                });
    }

    private static CombatEffectDefinition.Builder anestheticHandStrike(String id, boolean firstStrike) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .endCombatAfterStrike(true)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .bonusDamage(0)
                        .damageType(DamageType.NORMAL)
                        .firstStrike(firstStrike)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            int total = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()));
                            if (total > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(total)
                                        .build());
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder stealEquipmentStrikeEffect(String id, boolean firstStrike) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .firstStrike(firstStrike)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                return;
                            }
                            UUID equipId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (equipId == null || !game.hasView(equipId)) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            View equip = game.getView(equipId);
                            if (!equip.isInPlay()
                                    || equip.isContested()
                                    || !oppId.equals(equip.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                    || !isEquipmentView(equip)) {
                                return;
                            }
                            UUID prevCtrl = equip.optionalId(Attributes.CONTROLLER).orElse(null);
                            UUID newCtrl = striker.optionalId(Attributes.CONTROLLER).orElse(null);
                            opp.detachView(equip);
                            if (newCtrl != null) {
                                equip.set(Attributes.CONTROLLER, newCtrl);
                            }
                            striker.attachView(equip);
                            game.checkContest(equip);
                            opp.reconcile();
                            striker.reconcile();
                            if (prevCtrl != null) {
                                game.view().player(prevCtrl).reconcile();
                            }
                            if (newCtrl != null && !newCtrl.equals(prevCtrl)) {
                                game.view().player(newCtrl).reconcile();
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder burnAttachedStrikeEffect(
            String id, boolean firstStrike, boolean allowEquipment, boolean allowRetainer) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .firstStrike(firstStrike)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE || source == null) {
                                return;
                            }
                            UUID targetId = source.optionalId(Attributes.TARGET_CARD).orElse(null);
                            if (targetId == null || !game.hasView(targetId)) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View target = game.getView(targetId);
                            boolean validType = (allowEquipment && isEquipmentView(target))
                                    || (allowRetainer && isRetainerView(target));
                            if (target.isInPlay()
                                    && oppId.equals(target.optionalId(Attributes.ATTACHED_TO).orElse(null))
                                    && validType) {
                                StandardGameActions.burnPermanentToAshHeap(game, target);
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder stealBloodOrLifeStrikeEffect(String id, int amount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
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

    private static CombatEffectDefinition.Builder halitoStrikeEffect(String id, int minionDmg, int retainerDmg) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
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
                                    if (att.isInPlay() && !att.isContested() && isRetainerView(att)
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

    private static CombatEffectDefinition.Builder projectileStrikeEffect(String id, boolean withLimitedAddStrike) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
                        .fixedDamage(1)
                        .damageType(DamageType.NORMAL)
                        .undodgeable(true)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID weaponId = source != null
                                    ? source.optionalId(Attributes.TARGET_CARD).orElse(null)
                                    : null;
                            if (weaponId != null && !combat.isEquipmentForbidden(striker.id())
                                    && game.hasView(weaponId)) {
                                View weaponView = game.getView(weaponId);
                                if (weaponView.isInPlay() && !weaponView.isContested()
                                        && striker.id().equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                    WeaponDefinition weaponDef = weaponView.optionalCard()
                                            .flatMap(Card::weaponDefinition)
                                            .orElse(null);
                                    if (weaponDef != null
                                            && weaponDef.weaponType() == WeaponDefinition.WeaponType.RANGED) {
                                        if (weaponDef.oncePerRound()) {
                                            combat.markWeaponUsedThisRound(weaponId);
                                        }
                                        weaponDef.strike().resolve(
                                                game, combat, striker, weaponView, declared, DeclaredStrike.none());
                                        return;
                                    }
                                }
                            }
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(1)
                                    .build());
                        })
                        .build());
        if (withLimitedAddStrike) {
            b.limitedAdditionalStrike(true)
                    .onAttach((game, combat, eff) -> eff.subjectId()
                            .filter(combat::canGainLimitedAdditionalStrike)
                            .ifPresent(combat::addLimitedAdditionalStrike));
        }
        return b;
    }

    private static CombatEffectDefinition.Builder handOrMeleeStrikeEffect(
            String id,
            int handBonus,
            int meleeBonus,
            boolean undodgeable,
            boolean delayReplacementAfterCombat,
            PressDirection pressDir) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .duration(pressDir != null ? CombatEffectDuration.ROUND : CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .bonusDamage(handBonus)
                        .damageType(DamageType.NORMAL)
                        .undodgeable(undodgeable)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            DeclaredStrike effectiveOpp = undodgeable ? DeclaredStrike.none() : opposing;
                            UUID weaponId = source != null
                                    ? source.optionalId(Attributes.TARGET_CARD).orElse(null)
                                    : null;
                            if (weaponId != null && !combat.isEquipmentForbidden(striker.id())
                                    && game.hasView(weaponId)) {
                                View weaponView = game.getView(weaponId);
                                if (weaponView.isInPlay() && !weaponView.isContested()
                                        && striker.id().equals(weaponView.optionalId(Attributes.ATTACHED_TO).orElse(null))) {
                                    WeaponDefinition weaponDef = weaponView.optionalCard()
                                            .flatMap(Card::weaponDefinition)
                                            .orElse(null);
                                    if (weaponDef != null
                                            && weaponDef.weaponType() == WeaponDefinition.WeaponType.MELEE) {
                                        if (weaponDef.oncePerRound()) {
                                            combat.markWeaponUsedThisRound(weaponId);
                                        }
                                        int beforeSize = combat.pendingDamagePackets().size();
                                        weaponDef.strike().resolve(
                                                game, combat, striker, weaponView, declared, effectiveOpp);
                                        adjustNewMinionPackets(combat, beforeSize, striker.id(), meleeBonus);
                                        return;
                                    }
                                }
                            }
                            if (!undodgeable && opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            int total = Math.max(0, combat.effectiveStrength(striker.id())
                                    + combat.handStrikeDamageBonus(striker.id()) + handBonus);
                            if (total > 0) {
                                combat.addPendingDamagePacket(DamagePacket.builder()
                                        .packetId(combat.nextDamageSequence())
                                        .targetMinionId(combat.opposingMinionId(striker.id()))
                                        .sourceKind(DamageSourceKind.MINION)
                                        .sourceEntityId(striker.id())
                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                        .initialAmount(total)
                                        .build());
                            }
                        })
                        .build());
        if (pressDir != null) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(pressDir)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        if (delayReplacementAfterCombat) {
            b.onAttach((game, combat, eff) -> eff.subject()
                    .ifPresent(s -> game.view().player(s.controllerId()).addDelayedCombatReplacement()));
        }
        return b;
    }

    private static void adjustNewMinionPackets(CombatView combat, int beforeSize, UUID strikerId, int bonus) {
        if (bonus == 0) {
            return;
        }
        List<DamagePacket> after = combat.pendingDamagePackets();
        if (after.size() <= beforeSize) {
            return;
        }
        List<DamagePacket> updated = new ArrayList<>(after.size());
        boolean changed = false;
        for (int i = 0; i < after.size(); i++) {
            DamagePacket p = after.get(i);
            if (i >= beforeSize
                    && p.sourceKind() == DamageSourceKind.MINION
                    && strikerId.equals(p.sourceEntityId())
                    && p.initialAmount() > 0) {
                updated.add(new DamagePacket(
                        p.packetId(),
                        p.targetMinionId(),
                        p.sourceKind(),
                        p.sourceEntityId(),
                        p.sourceCardId(),
                        p.damageType(),
                        Math.max(1, p.initialAmount() + bonus),
                        p.preventedAmount(),
                        p.fortitudeUnpreventable(),
                        p.unpreventable()));
                changed = true;
            } else {
                updated.add(p);
            }
        }
        if (changed) {
            combat.set(Attributes.PENDING_DAMAGE_PACKETS, DamagePacket.encodeList(updated));
        }
    }

    private static CombatEffectDefinition.Builder weaknessStrikeEffect(String id, boolean withDamage) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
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
                                        .damageType(DamageType.NORMAL)
                                        .initialAmount(1)
                                        .build());
                            }
                        })
                        .build());
    }

    private static CombatEffectDefinition.Builder darkSteelEffect(
            String defId, String cardId, String manId, int envDamage) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subject().ifPresent(s -> {
                    combat.markCombatUsedAction(s.id() + ":" + cardId);
                    attachCombatSubEffect(game, combat, manId, CombatEffectDuration.ROUND, s.id(), -1);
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

    private static CombatEffectDefinition.Builder psychicAssaultEffect(String id, int amount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .initialUses(1)
                .strikeDefinition(StrikeDefinition.builder(id, StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
                        .fixedDamage(amount)
                        .damageType(DamageType.NORMAL)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            boolean blackHand = striker.optionalCard()
                                    .map(c -> Boolean.parseBoolean(c.get(Card.BLACK_HAND)))
                                    .orElse(false);
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.MINION)
                                    .sourceEntityId(striker.id())
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(amount)
                                    .unpreventable(blackHand)
                                    .build());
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

    private static CombatEffectDefinition.Builder setRangeEffect(String id, CombatRange targetRange) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subject()
                        .ifPresent(s -> combat.setRangeBeforeDetermine(s.id(), targetRange, null)));
    }

    // =========================================================================
    // Arguments & Predicates
    // =========================================================================

    private static EntityChoiceArgument optionalMeleeWeaponArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.subject().map(subject -> subject.attachedViews().stream()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> v.optionalCard()
                                .flatMap(Card::weaponDefinition)
                                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                .orElse(false))
                        .map(View::id)
                        .toList()).orElse(List.of()))
                .build();
    }

    private static EntityChoiceArgument optionalRangedWeaponArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .selections(0, 1)
                .candidates(av -> av.subject().map(subject -> subject.attachedViews().stream()
                        .filter(v -> v.isInPlay() && !v.isContested())
                        .filter(v -> v.optionalCard()
                                .flatMap(Card::weaponDefinition)
                                .map(w -> w.weaponType() == WeaponDefinition.WeaponType.RANGED)
                                .orElse(false))
                        .map(View::id)
                        .toList()).orElse(List.of()))
                .build();
    }

    private static EntityChoiceArgument opposingEquipmentArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject().flatMap(s -> opposingCombatant(av.game(), s))
                        .map(opp -> opp.attachedViews().stream()
                                .filter(v -> v.isInPlay() && !v.isContested() && isEquipmentView(v))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    private static EntityChoiceArgument opposingEquipmentOrRetainerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject().flatMap(s -> opposingCombatant(av.game(), s))
                        .map(opp -> opp.attachedViews().stream()
                                .filter(v -> v.isInPlay() && !v.isContested()
                                        && (isEquipmentView(v) || isRetainerView(v)))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    private static EntityChoiceArgument opposingMasterDisciplineArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject().flatMap(s -> opposingCombatant(av.game(), s))
                        .map(opp -> opp.attachedViews().stream()
                                .filter(v -> v.isInPlay() && isMasterDisciplineCard(v))
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    private static boolean isEquipmentView(View v) {
        return v.optionalCard()
                .map(c -> c.get(Card.TYPE))
                .map(t -> t != null && t.contains("Equipment"))
                .orElse(false);
    }

    private static boolean isRetainerView(View v) {
        return v.optionalCard()
                .map(c -> c.get(Card.TYPE))
                .map(t -> t != null && t.contains("Retainer"))
                .orElse(false);
    }

    private static boolean isMasterDisciplineCard(View v) {
        return v.optionalCard()
                .map(c -> Boolean.parseBoolean(c.get(Card.DISCIPLINE_MASTER)))
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingHasEquipment() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> opp.attachedViews().stream()
                        .anyMatch(v -> v.isInPlay() && !v.isContested() && isEquipmentView(v)))
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingHasEquipmentOrRetainer() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> opp.attachedViews().stream()
                        .anyMatch(v -> v.isInPlay() && !v.isContested()
                                && (isEquipmentView(v) || isRetainerView(v))))
                .orElse(false);
    }

    private static BiPredicate<Game, View> opposingHasMasterDiscipline() {
        return (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> opp.attachedViews().stream()
                        .anyMatch(v -> v.isInPlay() && isMasterDisciplineCard(v)))
                .orElse(false);
    }

    private static BiPredicate<Game, View> notUsedThisCombat(String cardId) {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                        .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + cardId))
                        .orElse(false);
    }

    private static BiPredicate<Game, View> notUsedThisRound(String cardId) {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                        .map(c -> !c.hasRoundUsedAction(subject.id() + ":" + cardId))
                        .orElse(false);
    }

    private static BiPredicate<Game, View> isCombatRound(int expectedRound) {
        return (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.round() == expectedRound).orElse(false);
    }

    private static BiPredicate<Game, View> roundAtLeast(int minRound) {
        return (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.round() >= minRound).orElse(false);
    }

    private static BiPredicate<Game, View> atRange(CombatRange range) {
        return (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.range() == range).orElse(false);
    }

    private static BiPredicate<Game, View> isBlockingCombatant() {
        return (game, subject) -> game != null && subject != null
                && game.view().currentCombat()
                        .map(c -> c.isDefendingMinion(subject.id()))
                        .orElse(false)
                && game.view().currentAction()
                        .flatMap(ActionView::blockingMinion)
                        .map(b -> subject.id().equals(b.id()))
                        .orElse(false);
    }

    private static BiPredicate<Game, View> isBlockingDirectedAction() {
        return (game, subject) -> isBlockingCombatant().test(game, subject)
                && game.view().currentAction()
                        .map(ActionView::isDirected)
                        .orElse(false);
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

    private static BiPredicate<Game, View> hasFlight() {
        return (game, subject) -> subject != null
                && subject.enumValue(Disciplines.FLIGHT, DisciplineLevel.class).value() != null;
    }

    private static Optional<View> opposingCombatant(Game game, View subject) {
        if (game == null || subject == null) {
            return Optional.empty();
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }
}
