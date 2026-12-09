package net.vekn.vtes.effects;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Disciplines;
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
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Reusable card-builder factories for Wave 23 Combat cards (all 42 remaining non-Imbued Combat
 * cards across {@code StandardCardsCombatPart1} and {@code StandardCardsCombatPart2}): Aim cards,
 * Blood Brother circle support, Anarch multi-discipline strikes, weapon/ammo combat plays,
 * Chimerstry illusions, persistent combat attachments, and specialized strike/cancel effects.
 */
public final class CombatWave23Factories {

    private static final String COMBAT_TYPE = "Combat";
    private static final String BLOOD_BROTHER_CLAN = "Blood Brother";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);
    private static final Set<CombatRange> LONG_ONLY = Set.of(CombatRange.LONG);

    private CombatWave23Factories() {
    }

    // =========================================================================
    // Part 1: StandardCardsCombatPart1 (25 cards)
    // =========================================================================

    /**
     * Builds {@code Blood of the Cobra} ({@code 100205}): {@code [qui]} Strike: 1R damage;
     * {@code [QUI]} Strike: ranged (use a non-ranged Quietus strike from hand at range, or deal
     * 1R damage).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bloodOfTheCobra(String id) {
        return combatCard(id, "Blood of the Cobra", "qui", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fixedRangedStrike(id + ":qui", id, 1, DamageType.NORMAL, false))
                        .assignable(vampireWith("qui"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":QUI")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":QUI:s", StrikeKind.SPECIAL)
                                        .allowedRanges(BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            int dmg = Math.max(1, combat.effectiveStrength(striker.id()));
                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                                    .sourceKind(DamageSourceKind.CARD)
                                                    .sourceEntityId(striker.id())
                                                    .sourceCardId(id)
                                                    .damageType(DamageType.NORMAL)
                                                    .initialAmount(dmg)
                                                    .build());
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("qui"))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Bollix} ({@code 100232}): requires Anarch; {@code [cel]} maneuver or press;
     * {@code [pre]} cancel aim/frenzy/grapple card played by opposing minion; {@code [tha]} hand
     * strike +1 damage (cannot be prevented by Fortitude) and opposing weapon strikes deal 0 damage
     * this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bollix(String id) {
        return combatCard(id, "Bollix", "cel pre tha", null, 0, false)
                .sect(Sect.ANARCH)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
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
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("cel")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .cancelWindow()
                        .combat()
                        .evaluate((game, av) -> av.cancelParent())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("pre")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":tha")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":tha:s", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CLOSE_ONLY)
                                        .bonusDamage(1)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                                                        + combat.handStrikeDamageBonus(striker.id()) + 1);
                                                if (dmg > 0) {
                                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                                            .packetId(combat.nextDamageSequence())
                                                            .targetMinionId(combat.opposingMinionId(striker.id()))
                                                            .sourceKind(DamageSourceKind.MINION)
                                                            .sourceEntityId(striker.id())
                                                            .sourceCardId(id)
                                                            .damageType(combat.handStrikeDamageType(striker.id()))
                                                            .initialAmount(dmg)
                                                            .fortitudeUnpreventable(true)
                                                            .build());
                                                }
                                            }
                                        })
                                        .build())
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    for (DamagePacket p : combat.pendingDamagePackets()) {
                                        if (sid.equals(p.targetMinionId())
                                                && p.sourceKind() == DamageSourceKind.MINION
                                                && p.remaining() > 0) {
                                            combat.applyExternalPrevention(p.packetId(), p.remaining());
                                        }
                                    }
                                }))
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("tha")))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Botched Move} ({@code 100241}): once per combat, cancel window as opposing
     * minion plays a Discipline card -> reveals top 2 cards of opponent's library; if matching copy
     * revealed, cancels card, burns revealed copies, and deals 1 unpreventable damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder botchedMove(String id) {
        return combatCard(id, "Botched Move", null, null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .cancelWindow()
                        .combat()
                        .evaluate((game, av) -> av.subjectId().ifPresent(sid -> game.view().currentCombat()
                                .ifPresent(combat -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    UUID oppId = combat.opposingMinionId(sid);
                                    PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
                                    String playedCardId = av.parent() != null
                                            ? av.parent().optionalId(Attributes.PLAYED_FROM_HAND_CARD)
                                                    .flatMap(cid -> findView(game, cid))
                                                    .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                                                    .orElse(null)
                                            : null;
                                    List<CardView> top2 = oppCtrl.library().stream().limit(2).toList();
                                    List<CardView> matches = top2.stream()
                                            .filter(c -> playedCardId != null
                                                    && playedCardId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                                            .toList();
                                    if (!matches.isEmpty()) {
                                        av.cancelParent();
                                        matches.forEach(c -> c.burn(Region.ASH_HEAP));
                                        combat.addPendingDamagePacket(DamagePacket.builder()
                                                .packetId(combat.nextDamageSequence())
                                                .targetMinionId(oppId)
                                                .sourceKind(DamageSourceKind.CARD)
                                                .sourceEntityId(sid)
                                                .sourceCardId(id)
                                                .damageType(DamageType.NORMAL)
                                                .initialAmount(1)
                                                .unpreventable(true)
                                                .build());
                                        game.reconcile();
                                    }
                                })))
                        .assignable(isMinion())
                        .usable(allOf(isReady(), oncePerCombat(id))));
    }

    /**
     * Builds {@code Brother's Blood} ({@code 100257}): non-combatant ready Blood Brother of same
     * circle; {@code [san]} burn 1 blood to prevent 1 damage to circle member in combat;
     * {@code [SAN]} attach to this vampire (max 1) granting repeatable blood-to-prevention.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder brothersBlood(String id) {
        BiPredicate<Game, View> sameCircleInCombat = (g, s) -> findSameCircleCombatant(g, s).isPresent();
        return combatCard(id, "Brother's Blood", "san", BLOOD_BROTHER_CLAN, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":san")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    View self = game.getView(sid);
                                    findSameCircleCombatant(game, self).ifPresent(allyBb -> {
                                        if (self.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(self, 1);
                                            preventDamageTo(combat, allyBb.id(), 1);
                                        }
                                    });
                                }))
                                .build())
                        .assignable(allOf(vampireOfClan(BLOOD_BROTHER_CLAN), vampireWith("san")))
                        .usable(allOf(isReady(), canPayBlood(1), sameCircleInCombat)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":SAN")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    attachCombatCardToTarget(game, eff, sid, card -> { });
                                    View self = game.getView(sid);
                                    findSameCircleCombatant(game, self).ifPresent(allyBb -> {
                                        if (self.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(self, 1);
                                            preventDamageTo(combat, allyBb.id(), 1);
                                        }
                                    });
                                }))
                                .build())
                        .assignable(allOf(vampireOfClan(BLOOD_BROTHER_CLAN), vampireWithSuperior("san")))
                        .usable(allOf(isReady(), notHasAttachedCard(id), sameCircleInCombat)));
    }

    /**
     * Builds {@code Chiram's Hold} ({@code 100343}): 1 blood; before range in combat with acting
     * minion -> attach to acting minion's controller (max 1) and move a combat card from their ash
     * heap onto it (+1 blood cost for that combat card).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chiramsHold(String id) {
        return combatCard(id, "Chiram's Hold", null, null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":hold")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
                                    attachCombatCardToTarget(game, eff, oppCtrl.id(), card -> {
                                        card.set(Attributes.CONTROLLER, oppCtrl.id());
                                        eff.optionalId(Attributes.TARGET_CARD)
                                                .flatMap(cid -> findView(game, cid))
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
                                        && !hasAttachedCard(game.view().player(c.actingMinion().controllerId()), id)
                                        && !combatCardsInAshHeap(game.view().player(c.actingMinion().controllerId()))
                                                .isEmpty())
                                .orElse(false)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.game().view().currentCombat()
                                        .map(c -> combatCardsInAshHeap(
                                                av.game().view().player(c.actingMinion().controllerId()))
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Conquer the Beast} ({@code 100408}): before range round 1; {@code [ani]} put
     * in play with 3 counters, equipment forbidden, mandatory press to continue each press step
     * burning 1 counter; {@code [ANI]} optional press to continue; burns at end of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder conquerTheBeast(String id) {
        BiPredicate<Game, View> round1 = (g, s) -> g.view().currentCombat()
                .map(c -> c.round() == 1).orElse(false);
        return combatCard(id, "Conquer the Beast", "ani", null, 0, false)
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
                        attachCombatCardToTarget(game, eff, sid, card -> card.set(Attributes.COUNTERS, 3))))
                .onPressStep((game, combat, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                        .flatMap(cid -> findView(game, cid))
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
                        .flatMap(cid -> findView(game, cid))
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
    public static CardBuilder coordinateAttacks(String id) {
        BiPredicate<Game, View> eligible = (g, s) -> findSameCircleCombatant(g, s)
                .flatMap(bb -> g.view().currentCombat()
                        .map(c -> g.getView(c.opposingMinionId(bb.id())))
                        .filter(opp -> isReady().test(g, opp)))
                .isPresent();
        return combatCard(id, "Coordinate Attacks", "san", BLOOD_BROTHER_CLAN, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(coordinateAttacksEffect(id + ":san", false))
                        .assignable(allOf(vampireOfClan(BLOOD_BROTHER_CLAN), vampireWith("san")))
                        .usable(allOf(isReadyAndUnlocked(), eligible)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(coordinateAttacksEffect(id + ":SAN", true))
                        .assignable(allOf(vampireOfClan(BLOOD_BROTHER_CLAN), vampireWithSuperior("san")))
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
     * Builds {@code Eyes of Blades} ({@code 100681}): delayed replacement until unlock;
     * {@code [aus][cel]} Strike: dodge + prevent 1 damage from retainer; {@code [AUS][CEL]} before
     * range: cannot strike this round, strikes and retainer damage have no effect on this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder eyesOfBlades(String id) {
        return combatCard(id, "Eyes of Blades", "aus cel", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayedReplacementUntil(Phase.UNLOCK)
                        .combat(CombatEffectDefinition.builder(id + ":aus_cel")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(BOTH_RANGES)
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

    /**
     * Builds {@code Free Fight} ({@code 100789}): before range; {@code [san]} lock this Blood
     * Brother and ready unlocked same-circle Blood Brothers (allowing swaps); {@code [SAN]} also
     * grants an optional press this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder freeFight(String id) {
        return combatCard(id, "Free Fight", "san", BLOOD_BROTHER_CLAN, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(freeFightEffect(id + ":san", false))
                        .assignable(allOf(vampireOfClan(BLOOD_BROTHER_CLAN), vampireWith("san")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(freeFightEffect(id + ":SAN", true))
                        .assignable(allOf(vampireOfClan(BLOOD_BROTHER_CLAN), vampireWithSuperior("san")))
                        .usable(isReady()));
    }

    private static CombatEffectDefinition freeFightEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    View self = game.getView(sid);
                    int circle = circleOf(self);
                    self.set(Attributes.LOCKED, true);
                    game.views()
                            .filter(v -> v.isInPlay() && !v.id().equals(sid)
                                    && Objects.equals(v.controllerId(), self.controllerId())
                                    && isReadyAndUnlocked().test(game, v)
                                    && hasClan(BLOOD_BROTHER_CLAN).test(game, v)
                                    && circleOf(v) == circle)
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
    public static CardBuilder geminisMirror(String id) {
        return combatCard(id, "Gemini's Mirror", "obf", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE, CombatStep.CHOOSE_STRIKES)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(BOTH_RANGES)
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
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id + ":OBF"))));
    }

    /**
     * Builds {@code Groundfighting} ({@code 100861}): requires ready Anarch; do not replace until
     * after combat; maneuver or press, OR pay 1 blood to cancel a strike-restricting combat card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder groundfighting(String id) {
        return combatCard(id, "Groundfighting", null, null, 0, false)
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
     * Builds {@code Haymaker} ({@code 100900}): after range at close range (not played last round);
     * initial strike is hand strike +1 damage, opposing minion gets initial first strike; whoever
     * inflicts more damage this round gets an optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder haymaker(String id) {
        String oppFirstStrikeId = id + ":opp_fs";
        return combatCard(id, "Haymaker", null, null, 0, false)
                .combatEffect(CombatEffectDefinition.builder(oppFirstStrikeId)
                        .duration(CombatEffectDuration.ROUND)
                        .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":haymaker")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":s", id, 1))
                                .pressGrant(PressGrant.builder("haymaker_press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    attachCombatSubEffect(game, combat, oppFirstStrikeId,
                                            CombatEffectDuration.ROUND, oppId, 1);
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), atRange(CombatRange.CLOSE))));
    }

    /**
     * Builds {@code Heaven's Gate} ({@code 100907}): 1 blood, non-combatant ready unlocked vampire;
     * {@code [nec]} prevent 1 damage to an ally in combat; {@code [obe]} save an ally about to burn
     * (gain 1 life if 0, end combat); {@code [OBE]} gain up to 2 life (capped) and end combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder heavensGate(String id) {
        BiPredicate<Game, View> allyInCombat = (g, s) -> findAllyCombatant(g).isPresent();
        return combatCard(id, "Heaven's Gate", "obe nec", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":nec")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> findAllyCombatant(game)
                                        .ifPresent(ally -> preventDamageTo(combat, ally.id(), 1)))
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
     * Builds {@code Horrid Reality} ({@code 100935}): 2 blood, before range; {@code [chi]} equip
     * first weapon from library for free (burns at end of combat); {@code [CHI]} shuffles weapon
     * back into library at end of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder horridReality(String id) {
        return combatCard(id, "Horrid Reality", "chi", null, 2, false)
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
                        .flatMap(wid -> findView(game, wid))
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
     * Builds {@code Illusions of the Kindred} ({@code 100954}): 2 blood, before range;
     * {@code [chi]} end combat, move bottom crypt card to ready with floor(cap/2) blood (removed
     * after combat); {@code [CHI]} gains full capacity blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder illusionsOfTheKindred(String id) {
        BiPredicate<Game, View> hasCrypt = (g, s) -> !g.view().player(s.controllerId()).crypt().isEmpty();
        return combatCard(id, "Illusions of the Kindred", "chi", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(illusionsEffect(id + ":chi", false))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(2), hasCrypt)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(illusionsEffect(id + ":CHI", true))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(2), hasCrypt)));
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
                    int cap = capacityOf(illusion);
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
     * Builds {@code Imposing Phantasm} ({@code 100962}): 1 blood, before range, once per combat;
     * {@code [chi]} +1 strength this combat (after combat, if opponent ready, heals lost blood/life);
     * {@code [CHI]} as above + 1 limited additional strike this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder imposingPhantasm(String id) {
        return combatCard(id, "Imposing Phantasm", "chi", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(imposingPhantasmEffect(id + ":chi", id, false))
                        .assignable(vampireWith("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(imposingPhantasmEffect(id + ":CHI", id, true))
                        .assignable(vampireWithSuperior("chi"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id))));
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
     * Builds {@code Infection} ({@code 100977}): 2 blood; {@code [for]} prevent all damage from
     * opponent's strikes this round; {@code [thn]} non-combatant prevent all damage to a ghoul in
     * combat; {@code [THN]} end of round after inflicting damage -> attach to opposing vampire
     * (cannot block this vampire).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infection(String id) {
        return combatCard(id, "Infection", "thn for", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> preventDamageTo(combat, sid, Integer.MAX_VALUE)))
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(2))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":thn")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> findAllyCombatant(game)
                                        .ifPresent(ally -> preventDamageTo(combat, ally.id(), Integer.MAX_VALUE)))
                                .build())
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(2), (g, s) -> findAllyCombatant(g).isPresent())))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":THN")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    attachCombatCardToTarget(game, eff, oppId, card ->
                                            card.set(Attributes.OPTION, "cannotBlock:" + sid));
                                }))
                                .build())
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(2),
                                (g, s) -> opposingCombatant(g, s).map(o -> isVampire().test(g, o)).orElse(false))));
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
    public static CardBuilder kingOfTheMountain(String id) {
        return combatCard(id, "King of the Mountain", "for", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    preventDamageTo(combat, sid, Integer.MAX_VALUE);
                                    UUID oppId = combat.opposingMinionId(sid);
                                    combat.declaredStrike(oppId)
                                            .flatMap(DeclaredStrike::optionalWeaponCardId)
                                            .flatMap(wid -> findView(game, wid))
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
    public static CardBuilder krakensKiss(String id) {
        return combatCard(id, "Kraken's Kiss", "vic", null, 1, false)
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
                        .allowedRanges(BOTH_RANGES)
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
    public static CardBuilder lamInto(String id) {
        return combatCard(id, "Lam Into", "for pot vic", null, 0, false)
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
                                .strikeDefinition(handStrikeDefinition(id + ":for:s", id, 1))
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("for")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .combat(CombatEffectDefinition.builder(id + ":pot")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":pot:s", id, 2))
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("pot")))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .combat(CombatEffectDefinition.builder(id + ":vic")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":vic:s", id, 1))
                                .pressGrant(PressGrant.builder("lam_press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(allOf(vampireOfSect(Sect.ANARCH), vampireWith("vic")))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Lessons in the Steel} ({@code 101096}): once per round during damage
     * resolution; {@code [aus][for]} inspect opponent's hand + optional press; {@code [AUS][FOR]}
     * also discard a card from opponent's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lessonsInTheSteel(String id) {
        return combatCard(id, "Lessons in the Steel", "aus for", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(lessonsEffect(id + ":aus_for", id, false))
                        .assignable(vampireWithAll("aus", "for"))
                        .usable(allOf(isReady(), oncePerRound(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(lessonsEffect(id + ":AUS_FOR", id, true))
                        .assignable(vampireWithAllSuperior("aus", "for"))
                        .usable(allOf(isReady(), oncePerRound(id))));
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
     * Builds {@code Liquefy the Mortal Coil} ({@code 101111}): 2 blood; {@code [vic]} Strike: burn
     * opposing ally OR burn 3 blood from opposing younger vampire (if 0 blood after, end combat);
     * {@code [VIC]} before range vs younger vampire: cannot strike this round, marks next-round
     * initial strike diablerie.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder liquefyTheMortalCoil(String id) {
        BiPredicate<Game, View> vsYoungerVamp = (g, s) -> opposingCombatant(g, s)
                .map(o -> isVampire().test(g, o) && capacityOf(o) < capacityOf(s)).orElse(false);
        BiPredicate<Game, View> vsAllyOrYounger = (g, s) -> opposingCombatant(g, s)
                .map(o -> isAlly().test(g, o) || (isVampire().test(g, o) && capacityOf(o) < capacityOf(s)))
                .orElse(false);
        return combatCard(id, "Liquefy the Mortal Coil", "vic", null, 2, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":vic")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":vic:s", StrikeKind.SPECIAL)
                                        .allowedRanges(CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                                            if (isAlly().test(game, opp)) {
                                                opp.burn(Region.ASH_HEAP);
                                                game.reconcile();
                                            } else if (isVampire().test(game, opp)
                                                    && capacityOf(opp) < capacityOf(striker)) {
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
     * Builds {@code Machine Blitz} ({@code 101137}): choose a weapon on the opposing minion;
     * {@code [tha]} Strike: ranged X damage (weapon's strike damage); {@code [THA]} X+1R damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder machineBlitz(String id) {
        BiPredicate<Game, View> oppHasWeapon = (g, s) -> opposingCombatant(g, s)
                .map(o -> !weaponsOn(o).isEmpty()).orElse(false);
        return combatCard(id, "Machine Blitz", "tha", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(machineBlitzEffect(id + ":tha", id, 0))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), oppHasWeapon)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(machineBlitzEffect(id + ":THA", id, 1))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), oppHasWeapon)));
    }

    private static CombatEffectDefinition machineBlitzEffect(String defId, String cardId, int bonus) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                            int base = weaponsOn(opp).stream()
                                    .findFirst()
                                    .flatMap(w -> w.optionalCard().flatMap(Card::weaponDefinition))
                                    .map(wd -> wd.strike().fixedDamage().orElse(1))
                                    .orElse(1);
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(opp.id())
                                    .sourceKind(DamageSourceKind.CARD)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(cardId)
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(base + bonus)
                                    .build());
                        })
                        .build())
                .build();
    }

    /**
     * Builds {@code Magazine} ({@code 101142}): before range -> attach to a gun on this minion
     * (and attach an ammo card from hand if provided).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder magazine(String id) {
        BiPredicate<Game, View> hasGun = (g, s) -> !gunsOn(s).isEmpty();
        return combatCard(id, "Magazine", null, null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":attach")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    View gun = gunsOn(game.getView(sid)).stream().findFirst().orElse(null);
                                    if (gun != null) {
                                        attachCombatCardToTarget(game, eff, gun.id(), card -> { });
                                    }
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasGun)));
    }

    /**
     * Builds {@code Masque of Judas} ({@code 101181}): 1 blood, once per combat, vs ally or
     * younger vampire; {@code [aus][obf]} maneuver + optional press; {@code [AUS][OBF]} before
     * range: opposing controller discards 2 cards from hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder masqueOfJudas(String id) {
        BiPredicate<Game, View> vsAllyOrYounger = (g, s) -> opposingCombatant(g, s)
                .map(o -> isAlly().test(g, o) || (isVampire().test(g, o) && capacityOf(o) < capacityOf(s)))
                .orElse(false);
        return combatCard(id, "Masque of Judas", "aus obf", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aus_obf")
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
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + id)))
                                .build())
                        .assignable(vampireWithAll("aus", "obf"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id), vsAllyOrYounger)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":AUS_OBF")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    PlayerView oppCtrl = game.view().player(
                                            game.getView(combat.opposingMinionId(sid)).controllerId());
                                    oppCtrl.hand().stream().limit(2).toList()
                                            .forEach(c -> c.moveTo(Region.ASH_HEAP));
                                    game.reconcile();
                                }))
                                .build())
                        .assignable(vampireWithAllSuperior("aus", "obf"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id), vsAllyOrYounger)));
    }

    // =========================================================================
    // Part 2: StandardCardsCombatPart2 (17 cards)
    // =========================================================================

    /**
     * Builds {@code Chave de Braço} ({@code 102373}): Grapple; {@code [pot]} Strike: hand strike
     * +2 damage; {@code [POT]} as above, and at end of round at close range if inflicted more
     * damage, attach to opposing minion (-2 strength; burn 2 blood or 1 life to burn this card).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chaveDeBraco(String id) {
        return combatCard(id, "Chave de Braço", "pot", null, 0, false)
                .grapple()
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -2, "Chave de Braço (-2 strength)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pot")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":pot:s", id, 2))
                                .build())
                        .assignable(vampireWith("pot"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":POT")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":POT:s", id, 2))
                                .onRoundEnd((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    if (combat.range() == CombatRange.CLOSE) {
                                        attachCombatCardToTarget(game, eff, combat.opposingMinionId(sid), c -> { });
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
     * Builds {@code Reality Mirror} ({@code 101561}): Malkavian antitribu, max 1 per game; move a
     * combat card from opposing controller's ash heap to your hand to play during combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder realityMirror(String id) {
        BiPredicate<Game, View> eligible = (g, s) -> !g.view().optionalBoolean("playedOnce:" + id, false)
                && opposingCombatant(g, s)
                        .map(o -> !combatCardsInAshHeap(g.view().player(o.controllerId())).isEmpty())
                        .orElse(false);
        return combatCard(id, "Reality Mirror", null, "Malkavian antitribu", 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":mirror")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    game.view().set("playedOnce:" + id, true);
                                    UUID ctrlId = game.getView(sid).controllerId();
                                    eff.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(v -> {
                                                if (v instanceof CardView cv) {
                                                    cv.set(Attributes.CONTROLLER, ctrlId);
                                                    cv.moveTo(Region.HAND);
                                                    game.reconcile();
                                                }
                                            });
                                }))
                                .build())
                        .assignable(vampireOfClan("Malkavian antitribu"))
                        .usable(allOf(isReady(), eligible))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .flatMap(s -> opposingCombatant(av.game(), s))
                                        .map(o -> combatCardsInAshHeap(av.game().view().player(o.controllerId()))
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Shared Strength} ({@code 101756}): 1 blood, non-combatant ready vampire;
     * {@code [for]} chosen vampire in combat gains basic Fortitude for remainder of combat;
     * {@code [FOR]} gains superior Fortitude for remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sharedStrength(String id) {
        return combatCard(id, "Shared Strength", "for", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(sharedStrengthEffect(id + ":for", DisciplineLevel.INFERIOR))
                        .assignable(vampireWith("for"))
                        .usable(allOf(isReady(), canPayBlood(1), hasVampireCombatant()))
                        .argument(vampireCombatantArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(sharedStrengthEffect(id + ":FOR", DisciplineLevel.SUPERIOR))
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), canPayBlood(1), hasVampireCombatant()))
                        .argument(vampireCombatantArg()));
    }

    private static CombatEffectDefinition sharedStrengthEffect(String defId, DisciplineLevel level) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                .onAttach((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                        .flatMap(tid -> findView(game, tid))
                        .ifPresent(v -> {
                            String prev = v.get(Disciplines.FORTITUDE);
                            eff.set(Attributes.OPTION, prev == null ? "" : prev);
                            v.set(Disciplines.FORTITUDE, level);
                            game.reconcile();
                        }))
                .onCombatEnd((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                        .flatMap(tid -> findView(game, tid))
                        .ifPresent(v -> {
                            String prev = eff.optionalString(Attributes.OPTION).orElse("");
                            v.set(Disciplines.FORTITUDE, prev.isEmpty() ? null : prev);
                            game.reconcile();
                        }))
                .build();
    }

    /**
     * Builds {@code Spiritual Guidance} ({@code 101851}): Giovanni, once per combat; retrieve a
     * combat card from your ash heap to play as from hand (removed from game when burned).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder spiritualGuidance(String id) {
        BiPredicate<Game, View> hasAshCombat = (g, s) -> !combatCardsInAshHeap(g.view().player(s.controllerId())).isEmpty();
        return combatCard(id, "Spiritual Guidance", null, "Giovanni", 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":guidance")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    eff.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(v -> {
                                                if (v instanceof CardView cv) {
                                                    cv.moveTo(Region.HAND);
                                                    cv.set(Attributes.OPTION, "removeIfBurned");
                                                    game.reconcile();
                                                }
                                            });
                                }))
                                .build())
                        .assignable(vampireOfClan("Giovanni"))
                        .usable(allOf(isReady(), oncePerCombat(id), hasAshCombat))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.ASH_HEAP)
                                .candidates(av -> av.subject()
                                        .map(s -> combatCardsInAshHeap(av.game().view().player(s.controllerId()))
                                                .stream().map(View::id).toList())
                                        .orElse(List.of()))
                                .build()));
    }

    /**
     * Builds {@code Strike at the True Flesh} ({@code 101885}): before resolution of a melee weapon
     * strike; {@code [qui]} melee weapon non-aggravated damage is unpreventable by non-equipment;
     * {@code [QUI]} also +1 damage this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder strikeAtTheTrueFlesh(String id) {
        return combatCard(id, "Strike at the True Flesh", "qui", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(trueFleshEffect(id + ":qui", 0))
                        .assignable(vampireWith("qui"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(trueFleshEffect(id + ":QUI", 1))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(isReady()));
    }

    private static CombatEffectDefinition trueFleshEffect(String defId, int bonusDamage) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES)
                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    UUID oppId = combat.opposingMinionId(sid);
                    for (DamagePacket p : combat.pendingDamagePackets()) {
                        if (oppId.equals(p.targetMinionId()) && p.sourceKind() == DamageSourceKind.MINION) {
                            combat.updateDamagePacket(DamagePacket.builder()
                                    .packetId(p.packetId())
                                    .targetMinionId(p.targetMinionId())
                                    .sourceKind(p.sourceKind())
                                    .sourceEntityId(p.sourceEntityId())
                                    .sourceCardId(p.optionalSourceCardId().orElse(null))
                                    .damageType(p.damageType())
                                    .initialAmount(p.initialAmount() + bonusDamage)
                                    .preventedAmount(p.preventedAmount())
                                    .fortitudeUnpreventable(true)
                                    .unpreventable(p.damageType() == DamageType.NORMAL)
                                    .build());
                        }
                    }
                }))
                .build();
    }

    /**
     * Builds {@code Stunt Cycle} ({@code 101888}): only at long range; {@code [pot]} Strike: 3R
     * damage + prevent 1 damage from opponent's strike; {@code [POT]} 4R damage + prevent 2 damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stuntCycle(String id) {
        return combatCard(id, "Stunt Cycle", "pot", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(stuntCycleEffect(id + ":pot", id, 3, 1))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReady(), atRange(CombatRange.LONG))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(stuntCycleEffect(id + ":POT", id, 4, 2))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(isReady(), atRange(CombatRange.LONG))));
    }

    private static CombatEffectDefinition stuntCycleEffect(String defId, String cardId, int dmg, int prevent) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(LONG_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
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
                        .build())
                .preventionSpec(DamagePreventionSpec.builder("stunt_prev")
                        .amount(prevent)
                        .duration(CombatEffectDuration.ROUND)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .build();
    }

    /**
     * Builds {@code Stutter-Step} ({@code 101889}): {@code [cel]} Strike: dodge; {@code [CEL]} at
     * close range, no additional strikes this round: Strike: hand strike and dodge.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder stutterStep(String id) {
        return combatCard(id, "Stutter-Step", "cel", null, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("cel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":CEL")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .additionalStrikesForbidden(true)
                                .strikeDefinition(handStrikeDefinition(id + ":CEL:s", id, 0))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> preventDamageTo(combat, sid, Integer.MAX_VALUE)))
                                .build())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(isReady(), atRange(CombatRange.CLOSE))));
    }

    /**
     * Builds {@code Sword of the Righteous} ({@code 101921}): 1 blood, before range, once per
     * combat, requires melee weapon; {@code [ani]} +1 damage with melee weapon; {@code [val]} +1
     * aggravated damage; {@code [VAL]} as above + prevent 1 damage this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder swordOfTheRighteous(String id) {
        BiPredicate<Game, View> hasMelee = (g, s) -> !meleeWeaponsOn(s).isEmpty();
        return combatCard(id, "Sword of the Righteous", "val ani", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(swordRighteousEffect(id + ":ani", id, false, false))
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id), hasMelee)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(swordRighteousEffect(id + ":val", id, true, false))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id), hasMelee)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(swordRighteousEffect(id + ":VAL", id, true, true))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id), hasMelee)));
    }

    private static CombatEffectDefinition swordRighteousEffect(
            String defId, String cardId, boolean aggravated, boolean preventOne) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + cardId)))
                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    UUID oppId = combat.opposingMinionId(sid);
                    for (DamagePacket p : combat.pendingDamagePackets()) {
                        if (oppId.equals(p.targetMinionId()) && p.sourceKind() == DamageSourceKind.MINION) {
                            combat.updateDamagePacket(DamagePacket.builder()
                                    .packetId(p.packetId())
                                    .targetMinionId(p.targetMinionId())
                                    .sourceKind(p.sourceKind())
                                    .sourceEntityId(p.sourceEntityId())
                                    .sourceCardId(p.optionalSourceCardId().orElse(null))
                                    .damageType(aggravated ? DamageType.AGGRAVATED : p.damageType())
                                    .initialAmount(p.initialAmount() + 1)
                                    .preventedAmount(p.preventedAmount())
                                    .fortitudeUnpreventable(p.fortitudeUnpreventable())
                                    .unpreventable(p.unpreventable())
                                    .build());
                        }
                    }
                }));
        if (preventOne) {
            b.preventionSpec(DamagePreventionSpec.builder("sword_prev")
                    .amount(1)
                    .duration(CombatEffectDuration.ROUND)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b.build();
    }

    /**
     * Builds {@code Target Hand} ({@code 101938}): Aim (once per strike); if damage inflicted on
     * opposing minion -> -1 strength this action and destroy a weapon on opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder targetHand(String id) {
        String debuffId = id + ":str_debuff";
        return combatCard(id, "Target Hand", null, null, 0, false)
                .aim()
                .combatEffect(CombatEffectDefinition.builder(debuffId)
                        .duration(CombatEffectDuration.COMBAT)
                        .delta(Attributes.STRENGTH, -1, "Target Hand (-1 strength)")
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aim")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markRoundUsedAction(sid + ":aim")))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    if (hasRemainingDamageTo(combat, oppId)) {
                                        attachCombatSubEffect(game, combat, debuffId,
                                                CombatEffectDuration.COMBAT, oppId, 1);
                                        weaponsOn(game.getView(oppId)).stream().findFirst()
                                                .ifPresent(w -> StandardGameActions.burnPermanentToAshHeap(game, w));
                                    }
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), oncePerRound("aim"))));
    }

    /**
     * Builds {@code Target Head} ({@code 101939}): Aim (once per strike); strike does +2 damage; if
     * damage inflicted, opposing minion cannot use additional strikes or presses this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder targetHead(String id) {
        String lockId = id + ":no_extra";
        return combatCard(id, "Target Head", null, null, 0, false)
                .aim()
                .combatEffect(CombatEffectDefinition.builder(lockId)
                        .duration(CombatEffectDuration.ROUND)
                        .additionalStrikesForbidden(true)
                        .pressToContinueForbidden(true)
                        .pressToEndForbidden(true)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aim")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markRoundUsedAction(sid + ":aim")))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    boolean boosted = boostFirstPacketTo(combat, oppId, 2);
                                    if (boosted && hasRemainingDamageTo(combat, oppId)) {
                                        attachCombatSubEffect(game, combat, lockId,
                                                CombatEffectDuration.ROUND, oppId, 1);
                                    }
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), oncePerRound("aim"))));
    }

    /**
     * Builds {@code Target Leg} ({@code 101940}): Aim (once per strike); if damage inflicted on
     * opposing minion -> restricts opponent's maneuvers and presses this combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder targetLeg(String id) {
        String crippleId = id + ":cripple";
        return combatCard(id, "Target Leg", null, null, 0, false)
                .aim()
                .combatEffect(CombatEffectDefinition.builder(crippleId)
                        .duration(CombatEffectDuration.COMBAT)
                        .maneuverToCloseForbidden(true)
                        .maneuverToLongForbidden(true)
                        .pressToContinueForbidden(true)
                        .pressToEndForbidden(true)
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aim")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markRoundUsedAction(sid + ":aim")))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    if (hasRemainingDamageTo(combat, oppId)) {
                                        attachCombatSubEffect(game, combat, crippleId,
                                                CombatEffectDuration.COMBAT, oppId, 1);
                                    }
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), oncePerRound("aim"))));
    }

    /**
     * Builds {@code Target Retainer} ({@code 101941}): Aim (once per strike); target a retainer on
     * opponent OR inflict +1 damage to opposing minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder targetRetainer(String id) {
        return combatCard(id, "Target Retainer", null, null, 0, false)
                .aim()
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aim")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markRoundUsedAction(sid + ":aim")))
                                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppId = combat.opposingMinionId(sid);
                                    boostFirstPacketTo(combat, oppId, 1);
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), oncePerRound("aim"))));
    }

    /**
     * Builds {@code Tortured Confession} ({@code 101996}): 1 blood; usable when opposing vampire
     * goes into torpor -> combat ends and inspect opposing controller's hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder torturedConfession(String id) {
        return combatCard(id, "Tortured Confession", null, null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":confess")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    PlayerView oppCtrl = game.view().player(
                                            game.getView(combat.opposingMinionId(sid)).controllerId());
                                    eff.set(Attributes.OPTION, "handInspected:" + oppCtrl.hand().size());
                                    combat.enterEndOfCombat();
                                }))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isReady(), canPayBlood(1), (g, s) -> opposingCombatant(g, s)
                                .map(o -> isVampire().test(g, o)
                                        && (o.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR
                                                || g.view().currentCombat()
                                                        .map(c -> c.isGoingToTorpor(o.id())).orElse(false)))
                                .orElse(false))));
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
    public static CardBuilder trackersMark(String id) {
        return combatCard(id, "Tracker's Mark", null, "Salubri antitribu", 0, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":mark")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    attachCombatCardToTarget(game, eff, combat.opposingMinionId(sid),
                                            card -> card.set(Attributes.OPTION, "markedBy:" + sid));
                                }))
                                .build())
                        .assignable(vampireOfClan("Salubri antitribu"))
                        .usable(allOf(isReady(), oncePerCombat(id))))
                .providedGameAction(burnAttachedCardAction(id, "Tracker's Mark"));
    }

    /**
     * Builds {@code Twisting the Knife} ({@code 102051}): 1 blood, damage resolution when
     * inflicting ≥ 3 damage, once per strike; {@code [pot]} +1 damage; {@code [POT]} +1 damage +
     * optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder twistingTheKnife(String id) {
        BiPredicate<Game, View> inflictedThreePlus = (g, s) -> g.view().currentCombat()
                .map(c -> {
                    UUID oppId = c.opposingMinionId(s.id());
                    return c.pendingDamagePackets().stream()
                            .filter(p -> oppId.equals(p.targetMinionId())
                                    && p.sourceKind() == DamageSourceKind.MINION)
                            .mapToInt(DamagePacket::initialAmount)
                            .sum() >= 3;
                }).orElse(false);
        return combatCard(id, "Twisting the Knife", "pot", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(twistingKnifeEffect(id + ":pot", id, false))
                        .assignable(vampireWith("pot"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerRound(id), inflictedThreePlus)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(twistingKnifeEffect(id + ":POT", id, true))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerRound(id), inflictedThreePlus)));
    }

    private static CombatEffectDefinition twistingKnifeEffect(String defId, String cardId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markRoundUsedAction(sid + ":" + cardId);
                    boostFirstPacketTo(combat, combat.opposingMinionId(sid), 1);
                }));
        if (superior) {
            b.pressGrant(PressGrant.builder("twist_press")
                    .direction(PressDirection.EITHER)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b.build();
    }

    /**
     * Builds {@code Unholy Penance} ({@code 102072}): 1 blood; {@code [pre]} Strike: combat ends;
     * {@code [PRE]} Strike: combat ends (ranged) + attach to opposing minion (max 1; striker gets
     * +1 bleed vs controller; host may burn as +1 stealth action).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder unholyPenance(String id) {
        return combatCard(id, "Unholy Penance", "pre", null, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pre")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":pre:s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":PRE")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":PRE:s", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() != StrikeKind.DODGE) {
                                                UUID oppId = combat.opposingMinionId(striker.id());
                                                if (!hasAttachedCard(game.getView(oppId), id)) {
                                                    attachCombatCardToTarget(game, source, oppId,
                                                            card -> card.set(Attributes.OPTION,
                                                                    "penanceBy:" + striker.id()));
                                                }
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("pre"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .providedGameAction(burnAttachedCardAction(id, "Unholy Penance"));
    }

    /**
     * Builds {@code Zip Gun} ({@code 102208}): before range -> attach to this minion as permanent
     * gun equipment (1R damage, optional maneuver each combat, bearer takes 1 damage once per
     * combat when striking).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder zipGun(String id) {
        return combatCard(id, "Zip Gun", null, null, 0, false)
                .weapon(WeaponDefinition.builder(StrikeDefinition.builder(id + ":strike", StrikeKind.WEAPON_STRIKE)
                                .allowedRanges(BOTH_RANGES)
                                .fixedDamage(1)
                                .damageType(DamageType.NORMAL)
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
                                        attachCombatCardToTarget(game, eff, sid, card -> { })))
                                .build())
                        .assignable(isMinion())
                        .usable(isReady()));
    }

    // =========================================================================
    // Shared Private Helpers
    // =========================================================================

    private static CardBuilder combatCard(
            String id,
            String name,
            String disciplines,
            String clan,
            int bloodCost,
            boolean burnOption) {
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
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    private static CombatEffectDefinition fixedRangedStrike(
            String defId, String cardId, int dmg, DamageType damageType, boolean unpreventable) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(BOTH_RANGES)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(combat.opposingMinionId(striker.id()))
                                    .sourceKind(DamageSourceKind.CARD)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(cardId)
                                    .damageType(damageType)
                                    .initialAmount(dmg)
                                    .unpreventable(unpreventable)
                                    .build());
                        })
                        .build())
                .build();
    }

    private static StrikeDefinition handStrikeDefinition(String defId, String cardId, int bonusDamage) {
        return StrikeDefinition.builder(defId, StrikeKind.HAND_STRIKE)
                .allowedRanges(CLOSE_ONLY)
                .bonusDamage(bonusDamage)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    if (opposing.kind() == StrikeKind.DODGE) {
                        return;
                    }
                    int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                            + combat.handStrikeDamageBonus(striker.id()) + bonusDamage);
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
                })
                .build();
    }

    private static GameActionDefinitionBuilder burnAttachedCardAction(String id, String name) {
        return GameActionDefinitionBuilder.create(id + ":burn")
                .name("Burn " + name)
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.optionalId(Attributes.PROVIDER)
                                .flatMap(pid -> findView(game, pid))
                                .filter(View::isInPlay)
                                .ifPresent(c -> StandardGameActions.burnPermanentToAshHeap(game, c))))
                .assignable(isMinion())
                .usable(isReadyAndUnlocked())
                .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                        && Objects.equals(provider.attachedToId().orElse(null), subject.id()));
    }

    private static void preventDamageTo(CombatView combat, UUID targetId, int maxAmount) {
        int remainingBudget = maxAmount;
        for (DamagePacket p : combat.pendingDamagePackets()) {
            if (remainingBudget <= 0) {
                break;
            }
            if (targetId.equals(p.targetMinionId()) && p.remaining() > 0 && !p.unpreventable()) {
                int prev = Math.min(remainingBudget, p.remaining());
                combat.applyExternalPrevention(p.packetId(), prev);
                if (remainingBudget != Integer.MAX_VALUE) {
                    remainingBudget -= prev;
                }
            }
        }
    }

    private static boolean hasRemainingDamageTo(CombatView combat, UUID targetId) {
        return combat.pendingDamagePackets().stream()
                .anyMatch(p -> targetId.equals(p.targetMinionId()) && p.remaining() > 0);
    }

    private static boolean boostFirstPacketTo(CombatView combat, UUID targetId, int delta) {
        for (DamagePacket p : combat.pendingDamagePackets()) {
            if (targetId.equals(p.targetMinionId()) && p.initialAmount() > 0) {
                combat.updateDamagePacket(DamagePacket.builder()
                        .packetId(p.packetId())
                        .targetMinionId(p.targetMinionId())
                        .sourceKind(p.sourceKind())
                        .sourceEntityId(p.sourceEntityId())
                        .sourceCardId(p.optionalSourceCardId().orElse(null))
                        .damageType(p.damageType())
                        .initialAmount(p.initialAmount() + delta)
                        .preventedAmount(p.preventedAmount())
                        .fortitudeUnpreventable(p.fortitudeUnpreventable())
                        .unpreventable(p.unpreventable())
                        .build());
                return true;
            }
        }
        return false;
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

    private static void attachCombatCardToTarget(
            Game game, View source, UUID targetId, Consumer<CardView> customizer) {
        if (source == null) {
            return;
        }
        View cardView = source.optionalId(Attributes.SOURCE_CARD)
                .flatMap(cid -> findView(game, cid))
                .orElse(source);
        if (cardView instanceof CardView card) {
            View target = game.getView(targetId);
            card.moveTo(Region.IN_PLAY);
            target.attachView(card);
            card.syncProvidedGameActions();
            customizer.accept(card);
            game.reconcile();
        }
    }

    private static Optional<View> findView(Game game, UUID id) {
        return game.views().filter(v -> id.equals(v.id())).findFirst();
    }

    private static Optional<View> opposingCombatant(Game game, View subject) {
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }

    private static Optional<View> findSameCircleCombatant(Game game, View subject) {
        int group = circleOf(subject);
        return game.view().currentCombat().flatMap(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                .filter(m -> !m.id().equals(subject.id())
                        && Objects.equals(m.controllerId(), subject.controllerId())
                        && hasClan(BLOOD_BROTHER_CLAN).test(game, m)
                        && circleOf(m) == group)
                .findFirst());
    }

    private static Optional<View> findAllyCombatant(Game game) {
        return game.view().currentCombat().flatMap(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                .filter(m -> isAlly().test(game, m))
                .findFirst());
    }

    private static BiPredicate<Game, View> hasVampireCombatant() {
        return (g, s) -> g.view().currentCombat()
                .map(c -> isVampire().test(g, c.actingMinion()) || isVampire().test(g, c.defendingMinion()))
                .orElse(false);
    }

    private static EntityChoiceArgument vampireCombatantArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.MINION, EntityType.CARD)
                .regions(Region.READY)
                .candidates(av -> av.game().view().currentCombat()
                        .map(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                                .filter(m -> isVampire().test(av.game(), m))
                                .map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    private static List<View> weaponsOn(View subject) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && v.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .toList();
    }

    private static List<View> meleeWeaponsOn(View subject) {
        return weaponsOn(subject).stream()
                .filter(v -> v.optionalCard().flatMap(Card::weaponDefinition)
                        .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.MELEE).orElse(false))
                .toList();
    }

    private static List<View> gunsOn(View subject) {
        return weaponsOn(subject).stream()
                .filter(v -> v.optionalCard().flatMap(Card::weaponDefinition)
                        .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.RANGED).orElse(false))
                .toList();
    }

    private static List<CardView> combatCardsInAshHeap(PlayerView player) {
        return player.ashHeap().stream()
                .filter(c -> c.optionalCard().map(cd -> cd.get(Card.TYPE) != null
                        && cd.get(Card.TYPE).contains(COMBAT_TYPE)).orElse(false))
                .toList();
    }

    private static boolean hasAttachedCard(View host, String cardId) {
        return host.attachedViews().stream()
                .anyMatch(att -> att.isInPlay() && cardId.equals(att.optionalString(Attributes.CARD_ID).orElse(null)));
    }

    private static BiPredicate<Game, View> oncePerCombat(String key) {
        return (g, s) -> g.view().currentCombat()
                .map(c -> !c.hasCombatUsedAction(s.id() + ":" + key)).orElse(false);
    }

    private static BiPredicate<Game, View> oncePerRound(String key) {
        return (g, s) -> g.view().currentCombat()
                .map(c -> !c.hasRoundUsedAction(s.id() + ":" + key)).orElse(false);
    }

    private static BiPredicate<Game, View> atRange(CombatRange range) {
        return (g, s) -> g.view().currentCombat().map(c -> c.range() == range).orElse(false);
    }

    private static int circleOf(View minion) {
        return minion.optionalCard().map(c -> {
            String g = c.get(Card.GROUP);
            try {
                return g != null ? Integer.parseInt(g.trim()) : -1;
            } catch (NumberFormatException ignored) {
                return -1;
            }
        }).orElse(-1);
    }

    private static int capacityOf(View minion) {
        return minion.integerValue(Attributes.CAPACITY, 0).value();
    }
}
