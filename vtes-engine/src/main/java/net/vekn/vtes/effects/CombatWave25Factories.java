package net.vekn.vtes.effects;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.*;

/**
 * Card factories for Wave 25: the final remaining {@code Combat} and {@code Action / Combat}
 * cards (Imbued conviction combat powers plus {@code Punish}):
 * <ul>
 *   <li>{@code 100358} — Cleave</li>
 *   <li>{@code 100674} — Expiate</li>
 *   <li>{@code 100963} — Imprison</li>
 *   <li>{@code 100982} — Inflict</li>
 *   <li>{@code 101518} — Punish</li>
 *   <li>{@code 101812} — Smite</li>
 * </ul>
 */
public final class CombatWave25Factories {

    private static final Set<String> ELECTRONIC_EQUIPMENT_IDS = Set.of(
            "100287", // Camera Phone
            "101007", // IR Goggles
            "101073", // Laptop Computer
            "101398"  // Phased Motion Detector
    );

    private CombatWave25Factories() {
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
    public static CardBuilder cleave(String id) {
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
     * Builds {@code Expiate} ({@code 100674}): {@code [mar]} Combat — requires an Imbued with
     * 5 conviction, before range on round 1. If two consecutive rounds occur at close range
     * and this Imbued remains ready, burn 5 conviction during the round-2 press step to burn
     * self and the opposing monster; otherwise burn 1 conviction when combat ends.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder expiate(String id) {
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
     * Builds {@code Imprison} ({@code 100963}): {@code [jud]} Combat (2 conviction) — before
     * range; for the remainder of combat the opposing monster cannot maneuver or press to
     * continue, and strikes other than Strike: Combat Ends cost it an additional blood or life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder imprison(String id) {
        CombatEffectDefinition debuffDef = CombatEffectDefinition.builder(id + ":debuff")
                .duration(CombatEffectDuration.COMBAT)
                .initialUses(-1)
                .maneuverToLongForbidden(true)
                .maneuverToCloseForbidden(true)
                .pressToContinueForbidden(true)
                .onStrikeResolve((game, combat, eff) -> {
                    View monster = eff.subject().orElse(null);
                    if (monster == null || !combat.isCombatant(monster.id())) {
                        return;
                    }
                    DeclaredStrike strike = combat.declaredStrike(monster.id()).orElse(null);
                    if (strike == null
                            || strike.kind() == StrikeKind.COMBAT_ENDS
                            || strike.kind() == StrikeKind.NONE) {
                        return;
                    }
                    if (!eff.isUsedInCombatRound("imprison_cost")) {
                        eff.markUsedInCombatRound("imprison_cost");
                        StandardGameActions.payBlood(monster, 1);
                        combat.recordCombatLog("EFFECT", monster.id(),
                                "Imprison costs 1 additional blood/life for strike");
                    }
                })
                .build();
        return CardBuilder.create(id)
                .name("Imprison")
                .type("Combat")
                .disciplines("jud")
                .convictionCost(2)
                .combatEffect(debuffDef)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .combat(CombatEffectDefinition.builder(id)
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .filter(combat::isCombatant)
                                        .map(combat::opposingMinionId)
                                        .filter(oppId -> oppId != null && game.hasView(oppId))
                                        .ifPresent(oppId -> {
                                            CombatEffectView.builder(game)
                                                    .combatId(combat.id())
                                                    .definitionId(id + ":debuff")
                                                    .duration(CombatEffectDuration.COMBAT)
                                                    .usesRemaining(-1)
                                                    .index(combat.nextEffectSequence())
                                                    .subjectId(oppId)
                                                    .cardId(id)
                                                    .build();
                                            combat.reconcile();
                                        })))
                        .assignable(imbuedWith("jud"))
                        .usable(allOf(
                                canPayConviction(2),
                                (game, subject) -> game.view().currentCombat()
                                        .filter(c -> subject != null && c.isCombatant(subject.id()))
                                        .map(c -> c.opposingMinionId(subject.id()))
                                        .filter(oppId -> oppId != null && game.hasView(oppId))
                                        .map(game::getView)
                                        .map(opp -> !isImbued().test(game, opp))
                                        .orElse(false))));
    }

    /**
     * Builds {@code Inflict} ({@code 100982}): {@code [mar]} Combat (1 conviction) — before
     * range; for the remainder of combat, damage inflicted on this Imbued by hand strikes,
     * melee weapon strikes, or retainers is also inflicted on the striking minion or
     * damage-dealing retainer, even if prevented.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inflict(String id) {
        return CardBuilder.create(id)
                .name("Inflict")
                .type("Combat")
                .disciplines("mar")
                .convictionCost(1)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .combat(CombatEffectDefinition.builder(id)
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onStrikeResolve((game, combat, eff) -> {
                                    View imbued = eff.subject().orElse(null);
                                    if (imbued == null
                                            || !combat.isCombatant(imbued.id())
                                            || eff.isUsedInCombatRound("inflict_reflect")) {
                                        return;
                                    }
                                    UUID oppId = combat.opposingMinionId(imbued.id());
                                    if (oppId == null) {
                                        return;
                                    }
                                    boolean reflected = false;
                                    for (DamagePacket packet : List.copyOf(combat.pendingDamagePackets())) {
                                        if (!imbued.id().equals(packet.targetMinionId()) || packet.initialAmount() <= 0) {
                                            continue;
                                        }
                                        if (packet.sourceKind() == DamageSourceKind.MINION
                                                && isHandOrMeleeStrike(game, combat, oppId)) {
                                            combat.addPendingDamagePacket(DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(oppId)
                                                    .sourceKind(DamageSourceKind.CARD)
                                                    .sourceEntityId(imbued.id())
                                                    .sourceCardId(id)
                                                    .damageType(DamageType.NORMAL)
                                                    .initialAmount(packet.initialAmount())
                                                    .build());
                                            reflected = true;
                                        } else if (packet.sourceKind() == DamageSourceKind.RETAINER
                                                && game.hasView(packet.sourceEntityId())) {
                                            View retainer = game.getView(packet.sourceEntityId());
                                            int life = Math.max(0, retainer.optionalInteger(Attributes.LIFE, 0)
                                                    - packet.initialAmount());
                                            retainer.set(Attributes.LIFE, life);
                                            if (life <= 0 && retainer.isInPlay()) {
                                                StandardGameActions.burnPermanentToAshHeap(game, retainer);
                                                game.reconcile();
                                            }
                                            reflected = true;
                                        }
                                    }
                                    if (reflected) {
                                        eff.markUsedInCombatRound("inflict_reflect");
                                    }
                                }))
                        .assignable(imbuedWith("mar"))
                        .usable(canPayConviction(1)));
    }

    /**
     * Builds {@code Smite} ({@code 101812}): {@code [ven]} Combat (3 conviction) — Strike:
     * {@code strength + 1} aggravated ranged damage; even if dodged, burn any electronic
     * equipment on either combatant.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder smite(String id) {
        StrikeDefinition strike = StrikeDefinition.builder(id + ":strike", StrikeKind.SPECIAL)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .damageType(DamageType.AGGRAVATED)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                    burnElectronicEquipment(game, striker);
                    if (opp != null) {
                        burnElectronicEquipment(game, opp);
                    }
                    boolean dodged = opposing != null && opposing.kind() == StrikeKind.DODGE;
                    if (!dodged && opp != null) {
                        int amount = Math.max(1, combat.effectiveStrength(striker.id()) + 1);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(opp.id())
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.AGGRAVATED)
                                .initialAmount(amount)
                                .build());
                    }
                })
                .build();
        return CardBuilder.create(id)
                .name("Smite")
                .type("Combat")
                .disciplines("ven")
                .convictionCost(3)
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .combat(CombatEffectDefinition.builder(id)
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(strike))
                        .assignable(imbuedWith("ven"))
                        .usable(canPayConviction(3)));
    }

    /**
     * Builds {@code Punish} ({@code 101518}): {@code [red]} Action / Combat — {@code [ACTION]}
     * +1 stealth directed action attaching this card to a vampire (still controlled by acting
     * player) preventing it from gaining blood and burning during controller's next unlock phase;
     * {@code [COMBAT]} hand strike at strength damage that attaches this card to the opposing
     * vampire with the same effect.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder punish(String id) {
        StrikeDefinition combatStrike = StrikeDefinition.builder(id + ":strike", StrikeKind.HAND_STRIKE)
                .allowedRanges(CombatRange.CLOSE)
                .damageType(DamageType.NORMAL)
                .resolver((game, combat, striker, source, declared, opposing) -> {
                    UUID oppId = combat.opposingMinionId(striker.id());
                    View opp = oppId != null && game.hasView(oppId) ? game.getView(oppId) : null;
                    if (opp == null || (opposing != null && opposing.kind() == StrikeKind.DODGE)) {
                        return;
                    }
                    int amount = Math.max(0, combat.effectiveStrength(striker.id()));
                    if (amount > 0) {
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(opp.id())
                                .sourceKind(DamageSourceKind.MINION)
                                .sourceEntityId(striker.id())
                                .sourceCardId(id)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(amount)
                                .build());
                    }
                    if (isVampire().test(game, opp)) {
                        View punishCard = source instanceof CombatEffectView cev
                                ? cev.optionalId(Attributes.SOURCE_CARD).filter(game::hasView).map(game::getView).orElse(null)
                                : source;
                        if (punishCard != null) {
                            punishCard.set(Attributes.CONTROLLER, striker.controllerId());
                            punishCard.moveTo(Region.IN_PLAY);
                            opp.attachView(punishCard);
                            game.reconcile();
                        }
                    }
                })
                .build();

        return CardBuilder.create(id)
                .name("Punish")
                .type("Action / Combat")
                .disciplines("red")
                .gameAction(GameActionDefinitionBuilder.create(id)
                        .name("Punish")
                        .action(ActionDefinition.builder(id)
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View target = action.targetMinion().orElse(null);
                                    View sourceCard = action.sourceCard().orElse(null);
                                    if (target == null || sourceCard == null || !isVampire().test(game, target)) {
                                        return;
                                    }
                                    sourceCard.set(Attributes.CONTROLLER, action.actingPlayerId());
                                    sourceCard.moveTo(Region.IN_PLAY);
                                    target.attachView(sourceCard);
                                    game.reconcile();
                                    game.view().appendCurrentActionLogDetail(
                                            "Punish attached to "
                                                    + target.optionalCard().map(Card::name).orElse("vampire")
                                                    + " (cannot gain blood)");
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY, Region.TORPOR)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested() && isVampire().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(allOf(isMinion(), hasDiscipline("red")))
                        .usable(StandardGameActions.handProviderUsable())
                        .usable(allOf(
                                isReadyAndUnlocked(),
                                existsViewMatching(allOf(isVampire(), (g, v) -> v.isInPlay() && !v.isContested())))))
                .gameAction(GameActionDefinitionBuilder.create(id + ":combat")
                        .name("Punish (Combat Strike)")
                        .combat(CombatEffectDefinition.builder(id + ":combat")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .initialUses(1)
                                .strikeDefinition(combatStrike))
                        .assignable(allOf(isMinion(), hasDiscipline("red")))
                        .usable(StandardGameActions.handProviderUsable()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn")
                        .name("Punish: Burn During Unlock Phase")
                        .use()
                        .mandatory()
                        .assignable(isPlayer())
                        .usable((game, provider, subject) -> provider != null
                                && provider.isInPlay()
                                && !provider.isContested()
                                && subject != null
                                && subject.id().equals(provider.controllerId())
                                && inPhase(Phase.UNLOCK).test(game, subject)
                                && inWindow(GameWindow.UNLOCK_PHASE).test(game, subject)
                                && isActivePlayer().test(game, subject)
                                && game.view().currentGameAction().isEmpty())
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                            game.reconcile();
                        }));
    }

    private static List<View> attachedMeleeWeapons(View minion) {
        return minion.attachedViews().stream()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false))
                .toList();
    }

    private static boolean isHandOrMeleeStrike(Game game, CombatView combat, UUID oppId) {
        DeclaredStrike strike = combat.declaredStrike(oppId).orElse(null);
        if (strike == null) {
            return false;
        }
        if (strike.kind() == StrikeKind.HAND_STRIKE) {
            return true;
        }
        if (strike.kind() == StrikeKind.WEAPON_STRIKE) {
            return strike.optionalWeaponCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .flatMap(View::optionalCard)
                    .flatMap(Card::weaponDefinition)
                    .map(w -> w.weaponType() == WeaponDefinition.WeaponType.MELEE)
                    .orElse(false);
        }
        return false;
    }

    private static void burnElectronicEquipment(Game game, View minion) {
        boolean burnedAny = false;
        for (View att : List.copyOf(minion.attachedViews())) {
            if (!att.isInPlay() || att.isContested()) {
                continue;
            }
            Card card = att.optionalCard().orElse(null);
            if (card == null || !"Equipment".equals(card.get(Card.TYPE))) {
                continue;
            }
            String lower = card.name() != null ? card.name().toLowerCase(Locale.ROOT) : "";
            boolean electronic = ELECTRONIC_EQUIPMENT_IDS.contains(card.id())
                    || lower.contains("ir goggles")
                    || lower.contains("laptop")
                    || lower.contains("phased motion")
                    || lower.contains("camera phone")
                    || lower.contains("cell phone")
                    || lower.contains("electronic")
                    || lower.contains("computer")
                    || lower.contains("radar");
            if (electronic) {
                StandardGameActions.burnPermanentToAshHeap(game, att);
                burnedAny = true;
            }
        }
        if (burnedAny) {
            game.reconcile();
        }
    }
}
