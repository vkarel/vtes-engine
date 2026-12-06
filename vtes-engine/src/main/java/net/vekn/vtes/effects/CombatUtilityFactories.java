package net.vekn.vtes.effects;

import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canGainLimitedAdditionalStrike;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasPendingDamage;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Reusable card-builder factories for non-strike Combat cards (damage prevention, presses,
 * maneuvers, range setters, additional strikes, and strength modifiers).
 */
public final class CombatUtilityFactories {

    private static final String COMBAT_TYPE = "Combat";

    private CombatUtilityFactories() {
    }

    // -------------------------------------------------------------------------
    // Damage Prevention (11 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Resilience} ({@code 101608}): {@code [for]} prevent 1 damage;
     * {@code [FOR]} prevent 3 non-aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder resilience(String id) {
        return combatCard(id, "Resilience", "for", 0)
                .gameAction(discOption(preventEffect(id + ":inf", 1, true, false), "for", false, 0, hasPendingDamage()))
                .gameAction(discOption(preventEffect(id + ":sup", 3, false, false), "for", true, 0, hasPendingDamage()));
    }

    /**
     * Builds {@code Stonestrength} ({@code 101876}): {@code [tha]} press (continue);
     * {@code [vis]} press or prevent 1 damage; {@code [VIS]} prevent 2 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stonestrength(String id) {
        return combatCard(id, "Stonestrength", "vis tha", 0)
                .gameAction(discOption(pressEffect(id + ":tha", PressDirection.CONTINUE), "tha", false, 0, null))
                .gameAction(discOption(pressEffect(id + ":vis_press", PressDirection.EITHER), "vis", false, 0, null))
                .gameAction(discOption(preventEffect(id + ":vis_prev", 1, true, false), "vis", false, 0, hasPendingDamage()))
                .gameAction(discOption(preventEffect(id + ":sup", 2, true, false), "vis", true, 0, hasPendingDamage()));
    }

    /**
     * Builds {@code Leathery Hide} ({@code 101082}): Gangrel antitribu, max 1 per round;
     * prevent 4 non-aggravated damage from opposing minion's strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder leatheryHide(String id) {
        CombatEffectDefinition.Builder eff = preventEffect(id + ":prev", 4, false, true)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.markRoundUsedAction(s.id() + ":" + id)));
        return combatCard(id, "Leathery Hide", null, 0)
                .clan("Gangrel antitribu")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(eff)
                        .assignable(vampireOfClan("Gangrel antitribu"))
                        .usable(allOf(hasPendingDamage(), notUsedThisRound(id))));
    }

    /**
     * Builds {@code Armor of Vitality} ({@code 100089}): cost 1; {@code [for]} prevent 3 damage;
     * {@code [FOR]} prevent 3 damage and destroy the opposing melee weapon if any damage came from it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder armorOfVitality(String id) {
        CombatEffectDefinition.Builder sup = preventEffect(id + ":sup", 3, true, false)
                .onAttach((game, combat, effect) -> effect.subject().ifPresent(subject -> {
                    UUID oppId = combat.opposingMinionId(subject.id());
                    View opp = game.getView(oppId);
                    if (opp == null) {
                        return;
                    }
                    combat.pendingDamagePackets().stream()
                            .filter(p -> p.remaining() > 0 && subject.id().equals(p.targetMinionId()))
                            .filter(p -> p.sourceKind() == DamageSourceKind.MINION && p.sourceCardId() != null)
                            .map(DamagePacket::sourceCardId)
                            .findFirst()
                            .ifPresent(cardId -> opp.attachedViews().stream()
                                    .filter(att -> att.isInPlay() && !att.isContested())
                                    .filter(att -> cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .filter(att -> att.optionalCard()
                                            .flatMap(Card::weaponDefinition)
                                            .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                                            .orElse(false))
                                    .findFirst()
                                    .ifPresent(w -> StandardGameActions.burnPermanentToAshHeap(game, w)));
                }));
        return combatCard(id, "Armor of Vitality", "for", 1)
                .gameAction(discOption(preventEffect(id + ":inf", 3, true, false), "for", false, 1, hasPendingDamage()))
                .gameAction(discOption(sup, "for", true, 1, hasPendingDamage()));
    }

    /**
     * Builds {@code Apparition} ({@code 100076}): cost 1, do not replace until after combat;
     * {@code [chi]} prevent 1 damage each round this combat; {@code [CHI]} prevent 2 each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder apparition(String id) {
        return combatCard(id, "Apparition", "chi", 1)
                .gameAction(discOption(perRoundPreventEffect(id + ":inf", 1, false, true), "chi", false, 1, null))
                .gameAction(discOption(perRoundPreventEffect(id + ":sup", 2, false, true), "chi", true, 1, null));
    }

    /**
     * Builds {@code Adaptability} ({@code 100021}): cost 1; {@code [pro]} treat opposing strike's
     * aggravated damage as normal; {@code [PRO]} prevent all aggravated damage from opposing strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder adaptability(String id) {
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                .treatAggravatedAsNormal(true);
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(DamagePreventionSpec.builder("prevent_agg")
                        .amount(Integer.MAX_VALUE)
                        .allowedTypes(DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return combatCard(id, "Adaptability", "pro", 1)
                .gameAction(discOption(inf, "pro", false, 1, null))
                .gameAction(discOption(sup, "pro", true, 1, hasPendingDamage()));
    }

    /**
     * Builds {@code Skin of the Adder} ({@code 101793}): cost 1, before range, max 1 per combat;
     * {@code [ser]} prevent 1 each round; {@code [SER]} as above plus +1 hand strike damage this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder skinOfTheAdder(String id) {
        CombatEffectDefinition.Builder inf = perRoundPreventEffect(id + ":inf", 1, false, false)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.markCombatUsedAction(s.id() + ":" + id)));
        CombatEffectDefinition.Builder sup = perRoundPreventEffect(id + ":sup", 1, false, false)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.HAND_STRIKE_DAMAGE_BONUS, 1, "Skin of the Adder: +1 hand strike damage")
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.markCombatUsedAction(s.id() + ":" + id)));
        return combatCard(id, "Skin of the Adder", "ser", 1)
                .gameAction(discOption(inf, "ser", false, 1, notUsedThisCombat(id)))
                .gameAction(discOption(sup, "ser", true, 1, notUsedThisCombat(id)));
    }

    /**
     * Builds {@code Typhonic Beast} ({@code 102054}): cost 1, before range; {@code [ser]} +1 strength
     * this combat; {@code [pot][ser]} +1 strength + prevent 1 each round; {@code [POT][SER]} as above + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder typhonicBeast(String id) {
        CombatEffectDefinition.Builder ser = CombatEffectDefinition.builder(id + ":ser")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Typhonic Beast: +1 strength");
        CombatEffectDefinition.Builder dualInf = perRoundPreventEffect(id + ":inf", 1, false, false)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Typhonic Beast: +1 strength");
        CombatEffectDefinition.Builder dualSup = perRoundPreventEffect(id + ":sup", 1, false, false)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Typhonic Beast: +1 strength")
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return combatCard(id, "Typhonic Beast", "pot ser", 1)
                .gameAction(discOption(ser, "ser", false, 1, null))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(dualInf)
                        .assignable(allOf(vampireWith("pot"), vampireWith("ser")))
                        .usable(canPayBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(dualSup)
                        .assignable(allOf(vampireWithSuperior("pot"), vampireWithSuperior("ser")))
                        .usable(canPayBlood(1)));
    }

    /**
     * Builds {@code Undying Tenacity} ({@code 102068}): {@code [for]} defer torpor until end of combat;
     * {@code [FOR]} press or prevent 1 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder undyingTenacity(String id) {
        BiPredicate<Game, View> goingToTorpor = (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                        .map(c -> c.isGoingToTorpor(subject.id()) && !c.hasUndeadPersistence(subject.id()))
                        .orElse(false);
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS, CombatStep.END_OF_ROUND)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.applyUndeadPersistence(s.id())));
        return combatCard(id, "Undying Tenacity", "for", 0)
                .gameAction(discOption(inf, "for", false, 0, goingToTorpor))
                .gameAction(discOption(pressEffect(id + ":sup_press", PressDirection.EITHER), "for", true, 0, null))
                .gameAction(discOption(preventEffect(id + ":sup_prev", 1, true, false), "for", true, 0, hasPendingDamage()));
    }

    /**
     * Builds {@code Ignore the Searing Flames} ({@code 100949}): {@code [ser]} treat strike agg as normal;
     * {@code [dai]} prevent all agg from strike; {@code [DAI]} burn 1 blood, prevent all agg this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ignoreTheSearingFlames(String id) {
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
        return combatCard(id, "Ignore the Searing Flames", "dai ser", 0)
                .gameAction(discOption(ser, "ser", false, 0, hasPendingDamage()))
                .gameAction(discOption(daiInf, "dai", false, 0, hasPendingDamage()))
                .gameAction(discOption(daiSup, "dai", true, 1, null));
    }

    /**
     * Builds {@code Armor of Caine's Fury} ({@code 100087}): cost 1; {@code [pre]} prevent 1 damage;
     * {@code [val]} before range, prevent 1 from opposing strikes each round + block/cancel frenzy;
     * {@code [VAL]} as {@code [val]} with 2 prevention per round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder armorOfCainesFury(String id) {
        return combatCard(id, "Armor of Caine's Fury", "val pre", 1)
                .gameAction(discOption(preventEffect(id + ":pre", 1, true, false), "pre", false, 1, hasPendingDamage()))
                .gameAction(discOption(frenzyShieldEffect(id + ":val", 1), "val", false, 1, null))
                .gameAction(discOption(frenzyShieldEffect(id + ":sup", 2), "val", true, 1, null));
    }

    // -------------------------------------------------------------------------
    // Press, Maneuver, and Range Control (10 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Open Grate} ({@code 101323}): press, only usable to end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder openGrate(String id) {
        return combatCard(id, "Open Grate", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(pressEffect(id + ":press", PressDirection.END))
                        .assignable(isMinion()));
    }

    /**
     * Builds {@code Vanish from the Mind's Eye} ({@code 102090}): {@code [obf]} press to end; {@code [OBF]} press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vanishFromTheMindsEye(String id) {
        return combatCard(id, "Vanish from the Mind's Eye", "obf", 0)
                .gameAction(discOption(pressEffect(id + ":inf", PressDirection.END), "obf", false, 0, null))
                .gameAction(discOption(pressEffect(id + ":sup", PressDirection.EITHER), "obf", true, 0, null));
    }

    /**
     * Builds {@code Gleam of Red Eyes} ({@code 100838}): {@code [pro]} press; {@code [PRO]} maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder gleamOfRedEyes(String id) {
        return combatCard(id, "Gleam of Red Eyes", "pro", 0)
                .gameAction(discOption(pressEffect(id + ":inf", PressDirection.EITHER), "pro", false, 0, null))
                .gameAction(discOption(maneuverEffect(id + ":sup", CombatRangeDirection.EITHER), "pro", true, 0, null));
    }

    /**
     * Builds {@code Movement of the Mind} ({@code 101246}): {@code [tha]} press to end; {@code [THA]} maneuver.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder movementOfTheMind(String id) {
        return combatCard(id, "Movement of the Mind", "tha", 0)
                .gameAction(discOption(pressEffect(id + ":inf", PressDirection.END), "tha", false, 0, null))
                .gameAction(discOption(maneuverEffect(id + ":sup", CombatRangeDirection.EITHER), "tha", true, 0, null));
    }

    /**
     * Builds {@code Dissolution} ({@code 100558}): cost 1; {@code [pro]} maneuver or press;
     * {@code [PRO]} maneuver with optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dissolution(String id) {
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
        return combatCard(id, "Dissolution", "pro", 1)
                .gameAction(discOption(maneuverEffect(id + ":inf_man", CombatRangeDirection.EITHER), "pro", false, 1, null))
                .gameAction(discOption(pressEffect(id + ":inf_press", PressDirection.EITHER), "pro", false, 1, null))
                .gameAction(discOption(sup, "pro", true, 1, null));
    }

    /**
     * Builds {@code Strength of the Bear} ({@code 101883}): cost 1, before range; {@code [ani]} +1 strength
     * this round; {@code [spi]} +1 strength this combat; {@code [SPI]} +1 strength this combat + press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder strengthOfTheBear(String id) {
        CombatEffectDefinition.Builder ani = CombatEffectDefinition.builder(id + ":ani")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Strength of the Bear: +1 strength");
        CombatEffectDefinition.Builder spi = CombatEffectDefinition.builder(id + ":spi")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Strength of the Bear: +1 strength");
        CombatEffectDefinition.Builder spiSup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Strength of the Bear: +1 strength")
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        return combatCard(id, "Strength of the Bear", "spi ani", 1)
                .gameAction(discOption(ani, "ani", false, 1, null))
                .gameAction(discOption(spi, "spi", false, 1, null))
                .gameAction(discOption(spiSup, "spi", true, 1, null));
    }

    /**
     * Builds {@code Cold Aura} ({@code 100376}): cost 1, before range; {@code [nec]} set range to long;
     * {@code [NEC]} set range to long with optional press to end.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder coldAura(String id) {
        CombatEffectDefinition.Builder inf = setRangeEffect(id + ":inf", CombatRange.LONG, 0, null);
        CombatEffectDefinition.Builder sup = setRangeEffect(id + ":sup", CombatRange.LONG, 0, PressDirection.END);
        return combatCard(id, "Cold Aura", "nec", 1)
                .gameAction(discOption(inf, "nec", false, 1, null))
                .gameAction(discOption(sup, "nec", true, 1, null));
    }

    /**
     * Builds {@code Shadow Step} ({@code 101744}): {@code [obt]} maneuver; {@code [OBT]} before range,
     * burn 2 blood to set range to close or long.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowStep(String id) {
        return combatCard(id, "Shadow Step", "obt", 0)
                .gameAction(discOption(maneuverEffect(id + ":inf", CombatRangeDirection.EITHER), "obt", false, 0, null))
                .gameAction(discOption(setRangeEffect(id + ":sup_close", CombatRange.CLOSE, 2, null), "obt", true, 2, null))
                .gameAction(discOption(setRangeEffect(id + ":sup_long", CombatRange.LONG, 2, null), "obt", true, 2, null));
    }

    /**
     * Builds {@code Selective Silence} ({@code 101714}): round 1 only; {@code [qui]} maneuver;
     * {@code [QUI]} before range, burn 1 blood to set range to close or long.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder selectiveSilence(String id) {
        BiPredicate<Game, View> roundOne = (game, subject) -> game != null
                && game.view().currentCombat().map(c -> c.round() == 1).orElse(false);
        return combatCard(id, "Selective Silence", "qui", 0)
                .gameAction(discOption(maneuverEffect(id + ":inf", CombatRangeDirection.EITHER), "qui", false, 0, roundOne))
                .gameAction(discOption(setRangeEffect(id + ":sup_close", CombatRange.CLOSE, 1, null), "qui", true, 1, roundOne))
                .gameAction(discOption(setRangeEffect(id + ":sup_long", CombatRange.LONG, 1, null), "qui", true, 1, roundOne));
    }

    /**
     * Builds {@code High Ground} ({@code 100925}): max 1 per round; maneuver to long range, or if
     * bearer has Flight and opponent does not, play before range to set range to long.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder highGround(String id) {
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
        CombatEffectDefinition.Builder man = maneuverEffect(id + ":man", CombatRangeDirection.LONG)
                .onAttach((game, combat, e) -> e.subject()
                        .ifPresent(s -> combat.markRoundUsedAction(s.id() + ":" + id)));
        CombatEffectDefinition.Builder setLong = setRangeEffect(id + ":flight", CombatRange.LONG, 0, null)
                .onAttach((game, combat, e) -> e.subject().ifPresent(s -> {
                    combat.markRoundUsedAction(s.id() + ":" + id);
                    combat.setRangeBeforeDetermine(s.id(), CombatRange.LONG, null);
                }));
        return combatCard(id, "High Ground", null, 0)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(man)
                        .assignable(isMinion())
                        .usable(notUsedThisRound(id)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(setLong)
                        .assignable(isMinion())
                        .usable(allOf(notUsedThisRound(id), flightAdvantage)));
    }

    // -------------------------------------------------------------------------
    // Additional Strike & Strength Modifiers (3 cards)
    // -------------------------------------------------------------------------

    /**
     * Builds {@code Shadow of the Wolf} ({@code 101741}): cost 2, before range; {@code [pro]} 1 limited
     * additional strike + +1 strength this round; {@code [PRO]} as above with optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shadowOfTheWolf(String id) {
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Shadow of the Wolf: +1 strength")
                .limitedAdditionalStrike(true)
                .onAttach((game, combat, e) -> e.subject().ifPresent(s -> {
                    if (combat.canGainLimitedAdditionalStrike(s.id())) {
                        combat.addLimitedAdditionalStrike(s.id());
                    }
                }));
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Shadow of the Wolf: +1 strength")
                .limitedAdditionalStrike(true)
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .onAttach((game, combat, e) -> e.subject().ifPresent(s -> {
                    if (combat.canGainLimitedAdditionalStrike(s.id())) {
                        combat.addLimitedAdditionalStrike(s.id());
                    }
                }));
        return combatCard(id, "Shadow of the Wolf", "pro", 2)
                .gameAction(discOption(inf, "pro", false, 2, canGainLimitedAdditionalStrike()))
                .gameAction(discOption(sup, "pro", true, 2, canGainLimitedAdditionalStrike()));
    }

    /**
     * Builds {@code Fists of Death} ({@code 100738}): cost 1, before range;
     * {@code [pot]} +1 strength this combat; {@code [POT]} +2 strength this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fistsOfDeath(String id) {
        CombatEffectDefinition.Builder inf = CombatEffectDefinition.builder(id + ":inf")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 1, "Fists of Death: +1 strength");
        CombatEffectDefinition.Builder sup = CombatEffectDefinition.builder(id + ":sup")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .delta(Attributes.STRENGTH, 2, "Fists of Death: +2 strength");
        return combatCard(id, "Fists of Death", "pot", 1)
                .gameAction(discOption(inf, "pot", false, 1, null))
                .gameAction(discOption(sup, "pot", true, 1, null));
    }

    /**
     * Builds {@code Disease} ({@code 100553}): cost 1, before range;
     * {@code [qui]} opposing minion gets -1 strength this combat; {@code [QUI]} -2 strength this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder disease(String id) {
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
        return combatCard(id, "Disease", "qui", 1)
                .gameAction(discOption(inf, "qui", false, 1, null))
                .gameAction(discOption(sup, "qui", true, 1, null));
    }

    // -------------------------------------------------------------------------
    // Shared Helpers
    // -------------------------------------------------------------------------

    private static CardBuilder combatCard(String id, String name, String disciplines, int bloodCost) {
        Objects.requireNonNull(id, "Card id is null");
        Objects.requireNonNull(name, "Card name is null");
        CardBuilder b = CardBuilder.create(id).name(name).type(COMBAT_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            b.disciplines(disciplines);
        }
        if (bloodCost > 0) {
            b.bloodCost(bloodCost);
        }
        return b;
    }

    private static GameActionDefinitionBuilder discOption(
            CombatEffectDefinition.Builder effect,
            String disc,
            boolean superior,
            int bloodCost,
            BiPredicate<Game, View> extraUsable) {
        GameActionDefinitionBuilder b = GameActionDefinitionBuilder.create()
                .combat(effect)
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

    private static CombatEffectDefinition.Builder preventEffect(
            String id, int amount, boolean allowAggravated, boolean strikeOnly) {
        DamagePreventionSpec.Builder spec = DamagePreventionSpec.builder("prevent")
                .amount(amount)
                .usage(CombatGrantUsage.SINGLE_USE);
        if (allowAggravated) {
            spec.allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED);
        } else {
            spec.allowedTypes(DamageType.NORMAL);
        }
        if (strikeOnly) {
            spec.allowedSources(DamageSourceKind.MINION);
        } else {
            spec.allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD);
        }
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(spec.build());
    }

    private static CombatEffectDefinition.Builder perRoundPreventEffect(
            String id, int amount, boolean strikeOnly, boolean delayReplacementAfterCombat) {
        DamagePreventionSpec.Builder spec = DamagePreventionSpec.builder("prevent")
                .amount(amount)
                .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                .usage(CombatGrantUsage.ONCE_PER_ROUND);
        if (strikeOnly) {
            spec.allowedSources(DamageSourceKind.MINION);
        } else {
            spec.allowedSources(DamageSourceKind.MINION, DamageSourceKind.RETAINER, DamageSourceKind.CARD);
        }
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                .preventionSpec(spec.build());
        if (delayReplacementAfterCombat) {
            b.onAttach((game, combat, e) -> e.subject()
                    .ifPresent(s -> game.view().player(s.controllerId()).addDelayedCombatReplacement()));
        }
        return b;
    }

    private static CombatEffectDefinition.Builder frenzyShieldEffect(String id, int preventAmount) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .preventionSpec(DamagePreventionSpec.builder("prevent")
                        .amount(preventAmount)
                        .allowedTypes(DamageType.NORMAL, DamageType.AGGRAVATED)
                        .allowedSources(DamageSourceKind.MINION)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .onAttach((game, combat, e) -> e.subject().ifPresent(subject -> {
                    combat.blockFrenzyForMinion(subject.id());
                    combat.cancelFrenzyEffectsOn(subject.id());
                }));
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

    private static CombatEffectDefinition.Builder maneuverEffect(String id, CombatRangeDirection dir) {
        return CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(dir)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
    }

    private static CombatEffectDefinition.Builder setRangeEffect(
            String id, CombatRange targetRange, int extraBloodBurn, PressDirection pressDir) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(id)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, e) -> e.subject().ifPresent(s -> {
                    if (extraBloodBurn > 0) {
                        StandardGameActions.payBlood(s, extraBloodBurn);
                    }
                    combat.setRangeBeforeDetermine(s.id(), targetRange, null);
                }));
        if (pressDir != null) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(pressDir)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b;
    }

    private static BiPredicate<Game, View> notUsedThisRound(String cardId) {
        return (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                        .map(c -> !c.hasRoundUsedAction(subject.id() + ":" + cardId))
                        .orElse(false);
    }

    private static BiPredicate<Game, View> notUsedThisCombat(String cardId) {
        return (game, subject) -> game != null
                && subject != null
                && game.view().currentCombat()
                        .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + cardId))
                        .orElse(false);
    }
}
