package net.vekn.vtes.effects;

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
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantObligation;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.triggers.TriggerSubjectScope;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.canPayBlood;
import static net.vekn.vtes.cards.CardRequirements.canPayPool;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasDiscipline;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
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
 * Reusable card-builder factories for Wave 19 Combat cards (52 cards across
 * {@code StandardCardsCombatPart1} and {@code StandardCardsCombatPart2}): ammo modifiers,
 * weapon/equipment combat plays, frenzy/reflex combat cards, non-combatant Blood Brother and
 * clan support, persistent combat attachments, and specialized strikes.
 */
public final class CombatWave19Factories {

    private static final String COMBAT_TYPE = "Combat";
    private static final String ACTION_COMBAT_TYPE = "Action / Combat";
    private static final String EQUIPMENT_TYPE = "Equipment";
    private static final String RETAINER_TYPE = "Retainer";
    private static final String BLOOD_BROTHER_CLAN = "Blood Brother";
    private static final String BANU_HAQIM_CLAN = "Banu Haqim";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);
    private static final Set<CombatRange> CLOSE_ONLY = Set.of(CombatRange.CLOSE);
    private static final Set<String> GRAPPLE_CARD_IDS = Set.of(
            "102373", // Chave de Braço
            "100850", // Grasp of the Python
            "100959", // Immortal Grapple
            "101209", // Mighty Grapple
            "101771"  // Shoulder Drop
    );

    private CombatWave19Factories() {
    }

    // =========================================================================
    // Part 1: StandardCardsCombatPart1 (32 cards)
    // =========================================================================

    /**
     * Builds {@code Ashes to Ashes} ({@code 100105}): {@code [for]} usable by a vampire being
     * burned — sent to torpor instead; {@code [thn]} prevent all damage, unlock, and go to torpor
     * (ending combat); {@code [THN]} as {@code [thn]} and gain 2 blood from the blood bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ashesToAshes(String id) {
        return combatCard(id, "Ashes to Ashes", "thn for", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.END_OF_ROUND)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.removePendingRegionChange(sid);
                                    combat.recordPendingRegionChange(new PendingRegionChange(
                                            sid, Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                                })))
                        .assignable(vampireWith("for"))
                        .usable((game, subject) -> game.view().currentCombat()
                                .map(c -> c.isBeingBurned(subject.id()))
                                .orElse(false)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(ashesToAshesThnEffect(id + ":thn", 0))
                        .assignable(vampireWith("thn"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(ashesToAshesThnEffect(id + ":THN", 2))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(isReady()));
    }

    private static CombatEffectDefinition ashesToAshesThnEffect(String defId, int bonusBlood) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    for (DamagePacket p : combat.pendingDamagePackets()) {
                        if (sid.equals(p.targetMinionId()) && p.remaining() > 0 && !p.unpreventable()) {
                            combat.applyExternalPrevention(p.packetId(), p.remaining());
                        }
                    }
                    View vamp = game.getView(sid);
                    vamp.set(Attributes.LOCKED, false);
                    if (bonusBlood > 0) {
                        addBlood(vamp, bonusBlood);
                    }
                    sendToTorpor(game, vamp);
                    combat.enterEndOfCombat();
                }))
                .build();
    }

    /**
     * Builds {@code Aura Reading} ({@code 100113}): before range is chosen; {@code [aus]}
     * opposing minion's controller plays with an open hand for the remainder of combat;
     * {@code [AUS]} +2 hand size for the remainder of combat (once per combat at superior).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder auraReading(String id) {
        return combatCard(id, "Aura Reading", "aus", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aus")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppCtrl = combat.controllerOf(combat.opposingMinionId(sid));
                                    combat.set(Attributes.OPTION, "openHand:" + oppCtrl);
                                })))
                        .assignable(vampireWith("aus"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":AUS")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id + ":sup");
                                    PlayerView ctrl = game.view().player(combat.controllerOf(sid));
                                    ctrl.set(Attributes.HAND_SIZE, ctrl.optionalInteger(Attributes.HAND_SIZE, 7) + 2);
                                }))
                                .onCombatEnd((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    PlayerView ctrl = game.view().player(combat.controllerOf(sid));
                                    ctrl.set(Attributes.HAND_SIZE,
                                            Math.max(1, ctrl.optionalInteger(Attributes.HAND_SIZE, 7) - 2));
                                })))
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(isReady(), oncePerCombat(id + ":sup"))));
    }

    /**
     * Builds {@code Baal's Bloody Talons} ({@code 100121}): 1 blood; before resolution of a
     * melee weapon's strike; {@code [qui]} weapon's strikes inflict aggravated damage this round
     * and burn the weapon at end of round; {@code [QUI]} as above, and +1 aggravated damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder baalsBloodyTalons(String id) {
        BiPredicate<Game, View> hasMelee = (game, subject) -> !meleeWeaponsOn(subject).isEmpty();
        return combatCard(id, "Baal's Bloody Talons", "qui", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(baalsBloodyTalonsEffect(id + ":qui", 0))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), hasMelee)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(baalsBloodyTalonsEffect(id + ":QUI", 1))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1), hasMelee)));
    }

    private static CombatEffectDefinition baalsBloodyTalonsEffect(String defId, int bonusDamage) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                        CombatStep.RESOLVE_STRIKES)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    View subject = game.getView(sid);
                    Optional<UUID> weaponId = combat.declaredStrike(sid)
                            .flatMap(DeclaredStrike::optionalWeaponCardId)
                            .or(() -> meleeWeaponsOn(subject).stream().findFirst().map(View::id));
                    weaponId.ifPresent(wid -> {
                        eff.set(Attributes.TARGET_CARD, wid);
                        upgradeWeaponPackets(combat, wid, bonusDamage, DamageType.AGGRAVATED);
                    });
                }))
                .onStrikeResolve((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                        .ifPresent(wid -> upgradeWeaponPackets(combat, wid, bonusDamage, DamageType.AGGRAVATED)))
                .onRoundEnd((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                        .flatMap(wid -> findView(game, wid))
                        .filter(View::isInPlay)
                        .ifPresent(w -> StandardGameActions.burnPermanentToAshHeap(game, w)))
                .build();
    }

    /**
     * Builds {@code Bestial Vengeance} ({@code 100153}): Laibon; before range; choose a retainer
     * on this Laibon; immune to frenzy cards this combat and opposing minion takes 1 ({@code [ani]})
     * or 2 ({@code [ANI]}) damage during strike resolution if retainer is ready (once/combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bestialVengeance(String id) {
        BiPredicate<Game, View> hasRetainer = (game, subject) -> !retainersOn(subject).isEmpty();
        return combatCard(id, "Bestial Vengeance", "ani", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(bestialVengeanceEffect(id + ":ani", id, 1))
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.LAIBON)))
                        .usable(allOf(isReady(), hasRetainer, oncePerCombat(id)))
                        .argument(retainerOnSubjectArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(bestialVengeanceEffect(id + ":ANI", id, 2))
                        .assignable(allOf(vampireWithSuperior("ani"), hasSect(Sect.LAIBON)))
                        .usable(allOf(isReady(), hasRetainer, oncePerCombat(id)))
                        .argument(retainerOnSubjectArg()));
    }

    private static CombatEffectDefinition bestialVengeanceEffect(String defId, String cardId, int dmg) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markCombatUsedAction(sid + ":" + cardId);
                    combat.blockFrenzyForMinion(sid);
                }))
                .onStrikeResolve((game, combat, eff) -> {
                    UUID sid = eff.subjectId().orElse(null);
                    if (sid == null) {
                        return;
                    }
                    boolean retainerReady = eff.optionalId(Attributes.TARGET_CARD)
                            .flatMap(rid -> findView(game, rid))
                            .map(View::isInPlay)
                            .orElse(!retainersOn(game.getView(sid)).isEmpty());
                    if (retainerReady) {
                        UUID oppId = combat.opposingMinionId(sid);
                        combat.addPendingDamagePacket(DamagePacket.builder()
                                .packetId(combat.nextDamageSequence())
                                .targetMinionId(oppId)
                                .sourceKind(DamageSourceKind.CARD)
                                .sourceEntityId(sid)
                                .sourceCardId(cardId)
                                .damageType(DamageType.NORMAL)
                                .initialAmount(dmg)
                                .build());
                    }
                })
                .build();
    }

    /**
     * Builds {@code Blissful Agony} ({@code 100190}): 1 blood; {@code [ani]} hand strike at +1
     * damage; {@code [val]} close range before strikes: opposing minion takes 1 unpreventable
     * damage during strike resolution each round at close range (once/combat); {@code [VAL]}
     * strike: combat ends, choose another Methuselah's minion and opposing vampire enters combat
     * with it.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blissfulAgony(String id) {
        return combatCard(id, "Blissful Agony", "val ani", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ani")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":ani_s", id, 1))
                                .build())
                        .assignable(vampireWith("ani"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":val")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + id + ":val")))
                                .onStrikeResolve((game, combat, eff) -> {
                                    if (combat.range() != CombatRange.CLOSE) {
                                        return;
                                    }
                                    eff.subjectId().ifPresent(sid -> combat.addPendingDamagePacket(
                                            DamagePacket.builder()
                                                    .packetId(combat.nextDamageSequence())
                                                    .targetMinionId(combat.opposingMinionId(sid))
                                                    .sourceKind(DamageSourceKind.CARD)
                                                    .sourceEntityId(sid)
                                                    .sourceCardId(id)
                                                    .damageType(DamageType.NORMAL)
                                                    .initialAmount(1)
                                                    .unpreventable(true)
                                                    .build()));
                                })
                                .build())
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReady(), canPayBlood(1), atRange(CombatRange.CLOSE),
                                oncePerCombat(id + ":val"))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":VAL")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":val_sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            UUID oppId = combat.opposingMinionId(striker.id());
                                            View opp = game.getView(oppId);
                                            if (!isVampire().test(game, opp)) {
                                                return;
                                            }
                                            combat.attachedEffects().stream()
                                                    .filter(e -> (id + ":VAL").equals(e.definition().id()))
                                                    .findFirst()
                                                    .flatMap(e -> e.optionalId(Attributes.TARGET_MINION))
                                                    .ifPresent(tid -> combat.set(Attributes.OPTION,
                                                            "redirectCombat:" + oppId + ":" + tid));
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .selections(0, 1)
                                .candidates(av -> {
                                    UUID oppCtrl = av.game().view().currentCombat()
                                            .flatMap(c -> av.subjectId().map(sid -> c.controllerOf(c.opposingMinionId(sid))))
                                            .orElse(null);
                                    return av.game().views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && isReady().test(av.game(), v)
                                                    && isMinion().test(av.game(), v)
                                                    && !Objects.equals(v.controllerId(), oppCtrl))
                                            .map(View::id)
                                            .toList();
                                })
                                .build()));
    }

    /**
     * Builds {@code Bonecraft} ({@code 100238}): 1 blood; {@code [vic]} strike: 1 damage and
     * attach to opposing minion (-1 strength; attached minion can burn as +1 stealth 2 blood
     * action); {@code [VIC]} as above, -2 strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder bonecraft(String id) {
        return combatCard(id, "Bonecraft", "vic", null, 1, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -1, "Bonecraft (-1 strength)", Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -2, "Bonecraft (-2 strength)", Attributes.EFFECT_LEVEL_SUPERIOR))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(bonecraftStrikeEffect(id + ":vic", id, 1))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(bonecraftStrikeEffect(id + ":VIC", id, 2))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Bonecraft")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingMinion().ifPresent(a -> StandardGameActions.payBlood(a, 2));
                                    action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src));
                                }))
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(2)))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    private static CombatEffectDefinition bonecraftStrikeEffect(String defId, String cardId, int penalty) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(oppId)
                                    .sourceKind(DamageSourceKind.CARD)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(cardId)
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(1)
                                    .build());
                            attachCombatCardToTarget(game, source, oppId, card -> card.set(
                                    Attributes.EFFECT_LEVEL,
                                    penalty >= 2 ? Attributes.EFFECT_LEVEL_SUPERIOR : Attributes.EFFECT_LEVEL_INFERIOR));
                        })
                        .build())
                .build();
    }

    /**
     * Builds {@code Call the Wild Hunt} ({@code 100282}): before range; {@code [ani][pro]}
     * immune to frenzy cards this combat (once/combat); {@code [ANI][PRO]} as above, and during
     * initial strike resolution may burn X animals from hand to inflict X ranged damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder callTheWildHunt(String id) {
        return combatCard(id, "Call the Wild Hunt", "ani pro", null, 0, false, false, false)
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
                        .usable(allOf(isReady(), oncePerCombat(id))))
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
                                            Optional<View> opt = findView(game, cid);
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
                        .usable(allOf(isReady(), oncePerCombat(id)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .regions(Region.HAND)
                                .selections(0, 7)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .filter(CombatWave19Factories::isAnimalCard)
                                        .map(View::id)
                                        .toList())
                                .build()));
    }

    /**
     * Builds {@code Caseless Rounds} ({@code 100304}): 1 pool; Ammo; before resolution of a
     * gun's strike; once each round when bearer strikes with this gun, bearer gets an optional
     * additional strike (limited) with this gun (max 1 ammo per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder caselessRounds(String id) {
        return combatCard(id, "Caseless Rounds", null, null, 0, false, false, false)
                .poolCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    findSubjectGun(game, combat, sid).ifPresent(gun -> {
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
                        .usable(allOf(isReady(), canPayPool(1), hasUnusedAmmoGun())));
    }

    /**
     * Builds {@code Clockwerx} ({@code 100363}): Blood Brother; {@code [san]} before range
     * determined / {@code [SAN]} any time during combat: move an equipment from a ready Blood
     * Brother of the same circle to this Blood Brother in combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder clockwerx(String id) {
        BiPredicate<Game, View> hasCircleEquipment = (game, subject) -> !sameCircleEquipments(game, subject).isEmpty();
        return combatCard(id, "Clockwerx", "san", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(clockwerxEffect(id + ":san", CombatStep.BEFORE_RANGE))
                        .assignable(vampireWith("san"))
                        .usable(allOf(isReady(), hasClan(BLOOD_BROTHER_CLAN), hasCircleEquipment))
                        .argument(circleEquipmentArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(clockwerxEffect(id + ":SAN",
                                CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE, CombatStep.BEFORE_STRIKES,
                                CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES, CombatStep.DAMAGE_RESOLUTION,
                                CombatStep.PRESS))
                        .assignable(vampireWithSuperior("san"))
                        .usable(allOf(isReady(), hasClan(BLOOD_BROTHER_CLAN), hasCircleEquipment))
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
                        findView(game, eqId).ifPresent(eq -> {
                            eq.set(Attributes.ATTACHED_TO, sid);
                            game.reconcile();
                        });
                    }
                })
                .build();
    }

    /**
     * Builds {@code Cobra Fangs} ({@code 100370}): 1 blood; {@code [ser]} hand strike, burn
     * opposing ally after combat if damage inflicted; {@code [SER]} as above, and opposing vampire
     * goes to torpor during their next unlock phase if damage inflicted.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cobraFangs(String id) {
        return combatCard(id, "Cobra Fangs", "ser", null, 1, false, false, false)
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
                        .allowedRanges(CLOSE_ONLY)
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
                        .flatMap(oid -> findView(game, oid))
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
     * Builds {@code Concealed Weapon} ({@code 100392}): before range is determined; equip this
     * minion with a non-unique weapon card from hand (pool cost &lt; 3, non-aggravated, &lt; 4
     * damage), paying costs as normal.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder concealedWeapon(String id) {
        BiPredicate<Game, View> hasEligibleWeapon = (game, subject) -> !concealedWeaponsInHand(game, subject).isEmpty();
        return combatCard(id, "Concealed Weapon", null, null, 0, false, false, false)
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

    /**
     * Builds {@code Creeping Infection} ({@code 100443}): 1 blood; {@code [thn]} hand strike and
     * attach to opposing minion (when striking vampire announces an action, burn to forbid block);
     * {@code [THN]} as above, and striking vampire gets +1 bleed vs attached minion's controller.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder creepingInfection(String id) {
        return combatCard(id, "Creeping Infection", "thn", null, 1, false, false, false)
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
                                            .flatMap(cid -> findView(game, cid))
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
                        .allowedRanges(CLOSE_ONLY)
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
                            attachCombatCardToTarget(game, source, oppId, card -> {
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
     * Builds {@code Dam the Heart's River} ({@code 100489}): Frenzy; before range (once/combat);
     * {@code [qui]} each strike or damaging effect against opposing minion inflicts +1 damage;
     * {@code [QUI]} as above, and opposing minion's strikes cost +1 blood or life.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder damTheHeartsRiver(String id) {
        return combatCard(id, "Dam the Heart's River", "qui", null, 0, false, true, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(damTheHeartsRiverEffect(id + ":qui", id, false))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(damTheHeartsRiverEffect(id + ":QUI", id, true))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), oncePerCombat(id))));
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
     * Builds {@code Darkling Trickery} ({@code 100496}): {@code [obt]} press to end combat;
     * {@code [myt]} maneuver or press; {@code [MYT]} usable if opposing minion strikes with a
     * ranged weapon: that weapon inflicts no damage and opponent takes 1R environmental damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder darklingTrickery(String id) {
        return combatCard(id, "Darkling Trickery", "myt obt", null, 0, false, false, false)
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
                                .flatMap(wid -> findView(game, wid))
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
    public static CardBuilder darknessWithin(String id) {
        return combatCard(id, "Darkness Within", "obt", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(darknessWithinEffect(id + ":obt", id, false))
                        .assignable(vampireWith("obt"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(darknessWithinEffect(id + ":OBT", id, true))
                        .assignable(vampireWithSuperior("obt"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id))));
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
                        addBlood(game.getView(sid), gain);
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
     * Builds {@code Devil-Channel: Feet} ({@code 100538}): 1 blood, Reflex, Frenzy; {@code [abo]}
     * Reflex cancel frenzy card; {@code [abo]} Frenzy (not vs flight) strike: dodge with optional
     * press; {@code [ABO]} as above, and lock an Aye on this vampire to unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder devilChannelFeet(String id) {
        BiPredicate<Game, View> oppNotFlight = (game, subject) -> opposingCombatant(game, subject)
                .map(opp -> !hasDiscipline("fli").test(game, opp))
                .orElse(true);
        return combatCard(id, "Devil-Channel: Feet", "abo", null, 1, true, true, false)
                .gameAction(reflexCancelFrenzy("abo", 1))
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
                        .allowedRanges(BOTH_RANGES)
                        .build())
                .pressGrant(PressGrant.builder("press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        if (superior) {
            b.onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                View subj = game.getView(sid);
                findUnlockedAye(subj).ifPresent(aye -> {
                    aye.set(Attributes.LOCKED, true);
                    subj.set(Attributes.LOCKED, false);
                });
            }));
        }
        return b.build();
    }

    /**
     * Builds {@code Disguised Weapon} ({@code 100555}): {@code [obf]} before range is chosen:
     * equip this vampire with a weapon card from hand (pay cost as normal); {@code [OBF]} as
     * above, usable when choosing a strike.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder disguisedWeapon(String id) {
        BiPredicate<Game, View> hasWeaponInHand = (game, subject) -> !weaponsInHand(game, subject).isEmpty();
        return combatCard(id, "Disguised Weapon", "obf", null, 0, false, false, false)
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
     * Builds {@code Dragon's Breath Rounds} ({@code 100580}): Ammo; before resolution of a gun's
     * strike; this gun inflicts +2 aggravated damage each strike this combat, burn gun after
     * strike resolution (max 1 ammo per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dragonsBreathRounds(String id) {
        return combatCard(id, "Dragon's Breath Rounds", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    findSubjectGun(game, combat, sid).ifPresent(gun -> {
                                        combat.markCombatUsedAction("ammo:" + gun.id());
                                        eff.set(Attributes.TARGET_CARD, gun.id());
                                        upgradeWeaponPackets(combat, gun.id(), 2, DamageType.AGGRAVATED);
                                    });
                                }))
                                .onStrikeResolve((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                                        .ifPresent(wid -> {
                                            upgradeWeaponPackets(combat, wid, 2, DamageType.AGGRAVATED);
                                            findView(game, wid).filter(View::isInPlay)
                                                    .ifPresent(w -> StandardGameActions.burnPermanentToAshHeap(game, w));
                                        }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasUnusedAmmoGun())));
    }

    /**
     * Builds {@code Elemental Stoicism} ({@code 100625}): Action / Combat; {@code [for]} prevent
     * 1 non-aggravated damage; {@code [for][obf]} treat all aggravated damage as normal this
     * combat; {@code [FOR][obf]} +1 stealth action: attach so vampire treats aggravated combat
     * damage as normal (burn if vampire goes to torpor).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder elementalStoicism(String id) {
        return CardBuilder.create(id)
                .name("Elemental Stoicism")
                .type(ACTION_COMBAT_TYPE)
                .disciplines("for obf")
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION)
                                .preventionSpec(DamagePreventionSpec.builder("prevent")
                                        .amount(1)
                                        .allowedTypes(DamageType.NORMAL)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for_obf")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(vampireWithAll("for", "obf"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View source = action.optionalId(Attributes.SOURCE_CARD)
                                            .or(() -> action.optionalId(Attributes.PROVIDER))
                                            .flatMap(cid -> findView(game, cid))
                                            .orElse(null);
                                    if (actor != null && source instanceof CardView card) {
                                        card.moveTo(Region.IN_PLAY);
                                        card.set(Attributes.CONTROLLER, actor.controllerId());
                                        card.set(Attributes.ATTACHED_TO, actor.id());
                                        game.reconcile();
                                    }
                                }))
                        .assignable(allOf(vampireWithSuperior("for"), hasDiscipline("obf")))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":attached_agg")
                        .name("Elemental Stoicism: Treat Aggravated as Normal")
                        .combat(CombatEffectDefinition.builder(id + ":attached_agg_eff")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_on_torpor")
                        .onMinionEnterTorpor()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    /**
     * Builds {@code Fear of the Void Below} ({@code 100711}): 1 blood (once/combat); {@code [obf]}
     * maneuver; {@code [dai]} before range: each round defaults to long range + 1 optional press
     * to end combat each round; {@code [DAI]} as above, and opponent's controller discards 1
     * random card each round during strike resolution.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fearOfTheVoidBelow(String id) {
        return combatCard(id, "Fear of the Void Below", "dai obf", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":obf")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + id)))
                                .build())
                        .assignable(vampireWith("obf"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fearOfTheVoidEffect(id + ":dai", id, false))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fearOfTheVoidEffect(id + ":DAI", id, true))
                        .assignable(vampireWithSuperior("dai"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerCombat(id))));
    }

    private static CombatEffectDefinition fearOfTheVoidEffect(String defId, String cardId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .pressGrant(PressGrant.builder("press_end")
                        .direction(PressDirection.END)
                        .usage(CombatGrantUsage.ONCE_PER_ROUND)
                        .build())
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markCombatUsedAction(sid + ":" + cardId);
                    combat.setRange(CombatRange.LONG);
                }))
                .onRoundEnd((game, combat, eff) -> combat.setRange(CombatRange.LONG));
        if (superior) {
            b.onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                PlayerView oppCtrl = game.view().player(combat.controllerOf(combat.opposingMinionId(sid)));
                List<CardView> hand = oppCtrl.hand();
                if (!hand.isEmpty()) {
                    CardView victim = hand.get(ThreadLocalRandom.current().nextInt(hand.size()));
                    victim.moveTo(Region.ASH_HEAP);
                }
            }));
        }
        return b.build();
    }

    /**
     * Builds {@code Focus the Blood} ({@code 100753}): Banu Haqim; before range (once/combat);
     * put this card and 1 blood on this Banu Haqim; burn this card to reduce the cost of a combat
     * card played by 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder focusTheBlood(String id) {
        return combatCard(id, "Focus the Blood", null, BANU_HAQIM_CLAN, 0, false, false, false)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.payingMinion() == null
                            || ctx.actionType() != GameActionType.COMBAT) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasFocus = ctx.game().views()
                            .anyMatch(v -> v.isInPlay()
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                    && Objects.equals(v.attachedToId().orElse(null), ctx.payingMinion().id())
                                    && v.optionalBoolean(Attributes.OPTION, false));
                    return hasFocus ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
                })
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":attach")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markCombatUsedAction(sid + ":" + id);
                                    View vamp = game.getView(sid);
                                    addBlood(vamp, 1);
                                    eff.optionalId(Attributes.SOURCE_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(card -> {
                                                card.moveTo(Region.IN_PLAY);
                                                card.set(Attributes.CONTROLLER, vamp.controllerId());
                                                card.set(Attributes.ATTACHED_TO, sid);
                                                game.reconcile();
                                            });
                                }))
                                .build())
                        .assignable(vampireOfClan(BANU_HAQIM_CLAN))
                        .usable(allOf(isReady(), oncePerCombat(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discount")
                        .name("Focus the Blood: Burn for -1 Blood Cost")
                        .combat(CombatEffectDefinition.builder(id + ":discount_eff")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                                .costModifier(ctx -> ctx != null && ctx.actionType() == GameActionType.COMBAT
                                        ? CostModifier.CostDelta.blood(-1)
                                        : CostModifier.CostDelta.ZERO)
                                .onAttach((game, combat, eff) -> eff.optionalId(Attributes.SOURCE_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card)))
                                .build())
                        .assignable(vampireOfClan(BANU_HAQIM_CLAN))
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id())));
    }

    /**
     * Builds {@code Forearm Block} ({@code 100763}): Strike: prevent 2 damage from opposing
     * minion's next hand strike this round; if another round occurs, gets first strike on initial
     * strike next round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder forearmBlock(String id) {
        return combatCard(id, "Forearm Block", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .firstStrikeScope(CombatEffectDefinition.FirstStrikeScope.INITIAL_ONLY)
                                .strikeDefinition(StrikeDefinition.builder(id + ":s", StrikeKind.SPECIAL)
                                        .allowedRanges(CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.HAND_STRIKE) {
                                                int left = 2;
                                                for (DamagePacket p : combat.pendingDamagePackets()) {
                                                    if (left <= 0) {
                                                        break;
                                                    }
                                                    if (striker.id().equals(p.targetMinionId())
                                                            && p.remaining() > 0 && !p.unpreventable()) {
                                                        int take = Math.min(left, p.remaining());
                                                        combat.applyExternalPrevention(p.packetId(), take);
                                                        left -= take;
                                                    }
                                                }
                                            }
                                        })
                                        .build())
                                .preventionSpec(DamagePreventionSpec.builder("prevent_hand")
                                        .amount(2)
                                        .allowedSources(DamageSourceKind.MINION)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(isMinion())
                        .usable(isReady()));
    }

    /**
     * Builds {@code Fractura} ({@code 100783}): X blood; {@code [cel]} X is 0, strike: dodge;
     * {@code [str]} X additional strikes (limited) each round (hand strikes only); {@code [STR]}
     * as above, and +1 strength for the remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fractura(String id) {
        return CardBuilder.create(id)
                .name("Fractura")
                .type(COMBAT_TYPE)
                .disciplines("str cel")
                .bloodCost("X")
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
                        .combat(fracturaStrEffect(id + ":str", false))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .argument(xBloodArg()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fracturaStrEffect(id + ":STR", true))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(), canPayBlood(1)))
                        .argument(xBloodArg()));
    }

    private static CombatEffectDefinition fracturaStrEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                        CombatStep.GAIN_ADDITIONAL_STRIKE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    int x = Math.max(0, eff.optionalInteger(Attributes.AMOUNT, 1));
                    View vamp = game.getView(sid);
                    int paid = Math.min(x, vamp.optionalInteger(Attributes.BLOOD, 0));
                    if (paid > 0) {
                        StandardGameActions.payBlood(vamp, paid);
                        eff.set(Attributes.COUNTERS, paid);
                        combat.addLimitedAdditionalStrikes(sid, paid);
                    }
                }))
                .onRoundEnd((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    int x = eff.optionalInteger(Attributes.COUNTERS, 0);
                    if (x > 0) {
                        combat.addLimitedAdditionalStrikes(sid, x);
                    }
                }));
        if (superior) {
            b.delta(Attributes.STRENGTH, 1, "+1 strength from Fractura");
        }
        return b.build();
    }

    /**
     * Builds {@code Glaser Rounds} ({@code 100836}): Ammo; before resolution of a gun's strike;
     * +2 damage each strike this combat; not usable the first time the gun is used in this combat
     * (max 1 ammo per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder glaserRounds(String id) {
        BiPredicate<Game, View> hasAlreadyUsedGun = (game, subject) -> game.view().currentCombat()
                .flatMap(c -> findSubjectGun(game, c, subject.id())
                        .filter(g -> c.hasUsedWeaponThisCombat(g.id())
                                && !c.hasCombatUsedAction("ammo:" + g.id())))
                .isPresent();
        return combatCard(id, "Glaser Rounds", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    findSubjectGun(game, combat, sid).ifPresent(gun -> {
                                        combat.markCombatUsedAction("ammo:" + gun.id());
                                        eff.set(Attributes.TARGET_CARD, gun.id());
                                        upgradeWeaponPackets(combat, gun.id(), 2, null);
                                    });
                                }))
                                .onStrikeResolve((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                                        .ifPresent(wid -> upgradeWeaponPackets(combat, wid, 2, null)))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasAlreadyUsedGun)));
    }

    /**
     * Builds {@code Grasp of the Python} ({@code 100850}): 1 blood; Grapple (close range);
     * {@code [ser]} hand strike + 1 optional press to continue; {@code [SER]} as above, and next
     * round is close range (skip determine range) with hand strikes only.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder graspOfThePython(String id) {
        return combatCard(id, "Grasp of the Python", "ser", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(graspOfThePythonEffect(id + ":ser", false))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), atRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(graspOfThePythonEffect(id + ":SER", true))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), canPayBlood(1), atRange(CombatRange.CLOSE))));
    }

    private static CombatEffectDefinition graspOfThePythonEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(superior ? CombatEffectDuration.COMBAT : CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(handStrikeDefinition(defId + ":s", "100850", 0))
                .pressGrant(PressGrant.builder("press_continue")
                        .direction(PressDirection.CONTINUE)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build());
        if (superior) {
            b.onAttach((game, combat, eff) -> eff.set(Attributes.COUNTERS, combat.round() + 1))
                    .onRoundEnd((game, combat, eff) -> {
                        if (combat.round() + 1 == eff.optionalInteger(Attributes.COUNTERS, -1)) {
                            combat.setRange(CombatRange.CLOSE);
                        }
                    })
                    .forbidsStrike((game, combat, eff, striker, candidate) -> (combat.round()
                            == eff.optionalInteger(Attributes.COUNTERS, -1)
                            && candidate.kind() != StrikeKind.HAND_STRIKE)
                            ? Optional.of("Grasp of the Python: only hand strikes allowed this round")
                            : Optional.empty());
        }
        return b.build();
    }

    /**
     * Builds {@code Hexe} ({@code 100915}): 1 blood; {@code [dai]} strike: 2R damage;
     * {@code [str]} strike: 1R aggravated damage; {@code [STR]} as {@code [str]}, unpreventable.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder hexe(String id) {
        return combatCard(id, "Hexe", "str dai", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fixedRangedStrike(id + ":dai", id, 2, DamageType.NORMAL, false))
                        .assignable(vampireWith("dai"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fixedRangedStrike(id + ":str", id, 1, DamageType.AGGRAVATED, false))
                        .assignable(vampireWith("str"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fixedRangedStrike(id + ":STR", id, 1, DamageType.AGGRAVATED, true))
                        .assignable(vampireWithSuperior("str"))
                        .usable(allOf(isReady(), canPayBlood(1))));
    }

    /**
     * Builds {@code Immense Size} ({@code 100958}): before range (once/combat); {@code [vic]}
     * opposing minion cannot play grapple cards this combat; {@code [VIC]} as above, with 1
     * optional press.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder immenseSize(String id) {
        return combatCard(id, "Immense Size", "vic", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(immenseSizeEffect(id + ":vic", id, false))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), oncePerCombat(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(immenseSizeEffect(id + ":VIC", id, true))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), oncePerCombat(id))));
    }

    private static CombatEffectDefinition immenseSizeEffect(String defId, String cardId, boolean withPress) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .ifPresent(sid -> combat.markCombatUsedAction(sid + ":" + cardId)))
                .forbidsStrike((game, combat, eff, striker, candidate) -> {
                    boolean opp = eff.subjectId().map(sid -> !sid.equals(striker.id())).orElse(false);
                    boolean grapple = candidate.sourceCardId() != null
                            && findView(game, candidate.sourceCardId())
                                    .flatMap(v -> v.optionalString(Attributes.CARD_ID))
                                    .map(GRAPPLE_CARD_IDS::contains)
                                    .orElse(false);
                    return (opp && grapple)
                            ? Optional.of("Immense Size forbids grapple cards")
                            : Optional.empty();
                });
        if (withPress) {
            b.pressGrant(PressGrant.builder("press")
                    .direction(PressDirection.EITHER)
                    .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                    .build());
        }
        return b.build();
    }

    /**
     * Builds {@code Increased Strength} ({@code 100971}): before range; {@code [pot]} Potence
     * damaging strikes made by this vampire inflict +1 damage this combat; {@code [POT]} +2
     * damage.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder increasedStrength(String id) {
        return combatCard(id, "Increased Strength", "pot", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(increasedStrengthEffect(id + ":pot", 1))
                        .assignable(vampireWith("pot"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(increasedStrengthEffect(id + ":POT", 2))
                        .assignable(vampireWithSuperior("pot"))
                        .usable(isReady()));
    }

    private static CombatEffectDefinition increasedStrengthEffect(String defId, int bonus) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onStrikeResolve((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    UUID oppId = combat.opposingMinionId(sid);
                    for (DamagePacket p : combat.pendingDamagePackets()) {
                        if (oppId.equals(p.targetMinionId()) && p.initialAmount() > 0
                                && isPotenceStrikePacket(game, p)) {
                            combat.updateDamagePacket(DamagePacket.builder()
                                    .packetId(p.packetId())
                                    .targetMinionId(p.targetMinionId())
                                    .sourceKind(p.sourceKind())
                                    .sourceEntityId(p.sourceEntityId())
                                    .sourceCardId(p.optionalSourceCardId().orElse(null))
                                    .damageType(p.damageType())
                                    .initialAmount(p.initialAmount() + bonus)
                                    .preventedAmount(p.preventedAmount())
                                    .fortitudeUnpreventable(p.fortitudeUnpreventable())
                                    .unpreventable(p.unpreventable())
                                    .build());
                        }
                    }
                }))
                .build();
    }

    /**
     * Builds {@code Infernal Pursuit} ({@code 100980}): {@code [cel]} press; {@code [CEL]} for
     * the remainder of combat, each time you replace a card, draw an additional card and discard
     * down to hand size.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder infernalPursuit(String id) {
        return combatCard(id, "Infernal Pursuit", "cel", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.PRESS)
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .assignable(vampireWith("cel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":CEL")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                        CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    PlayerView ctrl = game.view().player(combat.controllerOf(sid));
                                    combat.set(Attributes.OPTION, "infernalPursuit:" + ctrl.id());
                                    String existing = combat.optionalString(Attributes.INFERNAL_PURSUIT_PLAYERS)
                                            .orElse("");
                                    String updated = existing.isBlank()
                                            ? ctrl.id().toString()
                                            : existing + "," + ctrl.id();
                                    combat.set(Attributes.INFERNAL_PURSUIT_PLAYERS, updated);
                                }))
                                .build())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Invoke Poison Glands} ({@code 101005}): Reflex; {@code [abo]} Reflex cancel
     * frenzy card; {@code [abo]} hand strike at +1 damage; {@code [ABO]} strike: burn opposing
     * animal or mortal, or hand strike at +X damage where X is the number of Orun on this vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder invokePoisonGlands(String id) {
        return combatCard(id, "Invoke Poison Glands", "abo", null, 0, true, false, false)
                .gameAction(reflexCancelFrenzy("abo", 0))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":abo")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":abo_s", id, 1))
                                .build())
                        .assignable(vampireWith("abo"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ABO")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sup_s", StrikeKind.HAND_STRIKE)
                                        .allowedRanges(CLOSE_ONLY)
                                        .resolver((game, combat, striker, source, declared, opposing) -> {
                                            if (opposing.kind() == StrikeKind.DODGE) {
                                                return;
                                            }
                                            View opp = game.getView(combat.opposingMinionId(striker.id()));
                                            if (isAnimalOrMortalAlly(game, opp)) {
                                                combat.recordPendingRegionChange(new PendingRegionChange(
                                                        opp.id(), Region.ASH_HEAP, RegionChangeCause.CARD_EFFECT));
                                                return;
                                            }
                                            int orun = countOrunOn(striker);
                                            int dmg = Math.max(0, combat.effectiveStrength(striker.id())
                                                    + combat.handStrikeDamageBonus(striker.id()) + orun);
                                            if (dmg > 0) {
                                                combat.addPendingDamagePacket(DamagePacket.builder()
                                                        .packetId(combat.nextDamageSequence())
                                                        .targetMinionId(opp.id())
                                                        .sourceKind(DamageSourceKind.MINION)
                                                        .sourceEntityId(striker.id())
                                                        .sourceCardId(id)
                                                        .damageType(combat.handStrikeDamageType(striker.id()))
                                                        .initialAmount(dmg)
                                                        .build());
                                            }
                                        })
                                        .build())
                                .build())
                        .assignable(vampireWithSuperior("abo"))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Jua Vema} ({@code 101027}): {@code [for]} treats aggravated damage as normal
     * this round; {@code [FOR]} as above for remainder of combat/action if you lock an Aye on him
     * or her.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder juaVema(String id) {
        return combatCard(id, "Jua Vema", "for", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":for")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .build())
                        .assignable(vampireWith("for"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":FOR")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.DAMAGE_RESOLUTION)
                                .treatAggravatedAsNormal(true)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .flatMap(sid -> findUnlockedAye(game.getView(sid)))
                                        .ifPresent(aye -> aye.set(Attributes.LOCKED, true)))
                                .build())
                        .assignable(vampireWithSuperior("for"))
                        .usable(allOf(isReady(), (game, subject) -> findUnlockedAye(subject).isPresent())));
    }

    /**
     * Builds {@code Manstopper Rounds} ({@code 101160}): Ammo; before resolution of a gun's
     * strike; this gun inflicts +1 damage each strike for the remainder of combat (max 1 ammo
     * per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder manstopperRounds(String id) {
        return combatCard(id, "Manstopper Rounds", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    findSubjectGun(game, combat, sid).ifPresent(gun -> {
                                        combat.markCombatUsedAction("ammo:" + gun.id());
                                        eff.set(Attributes.TARGET_CARD, gun.id());
                                        upgradeWeaponPackets(combat, gun.id(), 1, null);
                                    });
                                }))
                                .onStrikeResolve((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                                        .ifPresent(wid -> upgradeWeaponPackets(combat, wid, 1, null)))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasUnusedAmmoGun())));
    }

    // =========================================================================
    // Part 2: StandardCardsCombatPart2 (20 cards)
    // =========================================================================

    /**
     * Builds {@code The Khabar: Honor} ({@code 101044}): Banu Haqim; strike: hand strike at +3
     * damage (usable if chosen for a contract on the opposing minion).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theKhabarHonor(String id) {
        return combatCard(id, "The Khabar: Honor", null, BANU_HAQIM_CLAN, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":strike")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":s", id, 3))
                                .build())
                        .assignable(vampireOfClan(BANU_HAQIM_CLAN))
                        .usable(isReady()));
    }

    /**
     * Builds {@code Morphean Blow} ({@code 101244}): 1 blood, close range; {@code [cel]} strike:
     * combat ends; {@code [val]} strike: combat ends + attach so minion cannot act or block until
     * end of turn; {@code [VAL]} as {@code [val]}, and continue non-bleed action as if unblocked.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder morpheanBlow(String id) {
        return combatCard(id, "Morphean Blow", "val cel", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":cel")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":cel_sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(CLOSE_ONLY)
                                        .build())
                                .build())
                        .assignable(vampireWith("cel"))
                        .usable(allOf(isReady(), canPayBlood(1), atRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(morpheanBlowValEffect(id + ":val", false))
                        .assignable(vampireWith("val"))
                        .usable(allOf(isReady(), canPayBlood(1), atRange(CombatRange.CLOSE))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(morpheanBlowValEffect(id + ":VAL", true))
                        .assignable(vampireWithSuperior("val"))
                        .usable(allOf(isReady(), canPayBlood(1), atRange(CombatRange.CLOSE))))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_eot")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static CombatEffectDefinition morpheanBlowValEffect(String defId, boolean continueAction) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":sce", StrikeKind.COMBAT_ENDS)
                        .allowedRanges(CLOSE_ONLY)
                        .continueActionAfterCombat(continueAction)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            UUID oppId = combat.opposingMinionId(striker.id());
                            View opp = game.getView(oppId);
                            opp.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, "*");
                            attachCombatCardToTarget(game, source, oppId, card -> { });
                            if (continueAction && combat.isActingMinion(striker.id())) {
                                boolean isBleed = combat.parentAction()
                                        .map(a -> a.definition().actionKind() == ActionKind.BLEED)
                                        .orElse(false);
                                if (!isBleed) {
                                    combat.setContinueActionAfterCombat(true);
                                }
                            }
                        })
                        .build())
                .build();
    }

    /**
     * Builds {@code Neebi} ({@code 101269}): Laibon with 3+ Aye, Burn Option; before range is
     * determined: set range (close or long) for this round and skip determine range step.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder neebi(String id) {
        return combatCard(id, "Neebi", null, null, 0, false, false, true)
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
                        .usable(allOf(isReady(), (game, subject) -> countAyeOn(subject) >= 3))
                        .argument(OptionChoiceArgument.builder(
                                        Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem("CLOSE", "Close Range"),
                                        new ArgumentPromptSpec.OptionItem("LONG", "Long Range")))
                                .build()));
    }

    /**
     * Builds {@code Octopod} ({@code 101314}): 1 blood; ready Blood Brother not in combat (same
     * circle as Blood Brother in combat); before range: other Blood Brother gets 1 ({@code [san]})
     * or 2 ({@code [SAN]}) limited additional strikes each round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder octopod(String id) {
        BiPredicate<Game, View> sameCircleInCombat = (game, subject) -> findSameCircleCombatant(game, subject)
                .isPresent();
        return combatCard(id, "Octopod", "san", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(octopodEffect(id + ":san", 1))
                        .assignable(allOf(vampireWith("san"), hasClan(BLOOD_BROTHER_CLAN)))
                        .usable(allOf(isReady(), canPayBlood(1), sameCircleInCombat)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(octopodEffect(id + ":SAN", 2))
                        .assignable(allOf(vampireWithSuperior("san"), hasClan(BLOOD_BROTHER_CLAN)))
                        .usable(allOf(isReady(), canPayBlood(1), sameCircleInCombat)));
    }

    private static CombatEffectDefinition octopodEffect(String defId, int count) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .flatMap(sid -> findSameCircleCombatant(game, game.getView(sid)))
                        .ifPresent(bb -> {
                            eff.set(Attributes.TARGET_MINION, bb.id());
                            combat.addLimitedAdditionalStrikes(bb.id(), count);
                        }))
                .onRoundEnd((game, combat, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                        .ifPresent(bbId -> combat.addLimitedAdditionalStrikes(bbId, count)))
                .build();
    }

    /**
     * Builds {@code Orgy of Blood} ({@code 101330}): usable when opposing ally is being burned;
     * each vampire you control gains X blood, where X is the cost to recruit the ally.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder orgyOfBlood(String id) {
        return combatCard(id, "Orgy of Blood", null, null, 0, false, false, false)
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
                                            .forEach(v -> addBlood(v, cost));
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), (game, subject) -> game.view().currentCombat()
                                .map(c -> {
                                    UUID oppId = c.opposingMinionId(subject.id());
                                    View opp = game.getView(oppId);
                                    return isAlly().test(game, opp) && c.isBeingBurned(oppId);
                                })
                                .orElse(false))));
    }

    /**
     * Builds {@code Primal Instincts} ({@code 101485}): 1 blood; {@code [aus]} strike: dodge;
     * {@code [AUS]} usable by acting vampire after opposing minion has chosen strike: cancel
     * acting vampire's strike and choose a new one.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder primalInstincts(String id) {
        return combatCard(id, "Primal Instincts", "aus", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":aus")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":dodge", StrikeKind.DODGE)
                                        .allowedRanges(BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("aus"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":AUS")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.setDeclaredStrike(sid, null);
                                    combat.setStep(CombatStep.CHOOSE_STRIKES);
                                    combat.setImpulsePlayer(combat.actingPlayerId());
                                }))
                                .build())
                        .assignable(vampireWithSuperior("aus"))
                        .usable(allOf(isReady(), canPayBlood(1), (game, subject) -> game.view().currentCombat()
                                .map(c -> c.isActingMinion(subject.id())
                                        && c.declaredStrike(c.defendingMinionId()).isPresent())
                                .orElse(false))));
    }

    /**
     * Builds {@code Putrefaction} ({@code 101525}): 1 blood; {@code [pre]} strike: combat ends;
     * {@code [thn]} strike: 1 damage + attach to opposing minion (-1 stealth; may choose not to
     * unlock to burn); {@code [THN]} as {@code [thn]}, and attached minion takes 1 unpreventable
     * damage when striking or taking an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder putrefaction(String id) {
        return combatCard(id, "Putrefaction", "thn pre", null, 1, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STEALTH, -1, "Putrefaction (-1 stealth)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":pre")
                                .duration(CombatEffectDuration.STRIKE)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(StrikeDefinition.builder(id + ":sce", StrikeKind.COMBAT_ENDS)
                                        .allowedRanges(BOTH_RANGES)
                                        .build())
                                .build())
                        .assignable(vampireWith("pre"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(putrefactionThnEffect(id + ":thn", id, false))
                        .assignable(vampireWith("thn"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(putrefactionThnEffect(id + ":THN", id, true))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn_unlock")
                        .name("Putrefaction: Skip Unlock to Burn")
                        .use()
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()
                                && game.view().phase() == Phase.UNLOCK
                                && Objects.equals(provider.attachedToId().orElse(null), subject.id()))
                        .evaluate((game, av) -> {
                            av.subject().ifPresent(s -> s.set(Attributes.LOCKED, true));
                            av.provider().ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
                        }));
    }

    private static CombatEffectDefinition putrefactionThnEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.SPECIAL)
                        .allowedRanges(CLOSE_ONLY)
                        .resolver((game, combat, striker, source, declared, opposing) -> {
                            if (opposing.kind() == StrikeKind.DODGE) {
                                return;
                            }
                            UUID oppId = combat.opposingMinionId(striker.id());
                            combat.addPendingDamagePacket(DamagePacket.builder()
                                    .packetId(combat.nextDamageSequence())
                                    .targetMinionId(oppId)
                                    .sourceKind(DamageSourceKind.CARD)
                                    .sourceEntityId(striker.id())
                                    .sourceCardId(cardId)
                                    .damageType(DamageType.NORMAL)
                                    .initialAmount(1)
                                    .build());
                            if (notHasAttachedCard(cardId).test(game, game.getView(oppId))) {
                                attachCombatCardToTarget(game, source, oppId, card -> {
                                    if (superior) {
                                        card.set(Attributes.COUNTERS, 1);
                                    }
                                });
                            }
                        })
                        .build())
                .build();
    }

    /**
     * Builds {@code Rapid Thought} ({@code 101544}): {@code [cel]} maneuver or press;
     * {@code [CEL]} choose-strike step (if this vampire would choose first): opposing minion
     * chooses strike first instead.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder rapidThought(String id) {
        return combatCard(id, "Rapid Thought", "cel", null, 0, false, false, false)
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
                        .assignable(vampireWith("cel"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":CEL")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    UUID oppCtrl = combat.controllerOf(combat.opposingMinionId(sid));
                                    combat.setImpulsePlayer(oppCtrl);
                                    combat.set(Attributes.OPTION, "strikeOrderSwapped");
                                }))
                                .build())
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(isReady(), (game, subject) -> game.view().currentCombat()
                                .map(c -> c.isActingMinion(subject.id())
                                        && c.declaredStrike(subject.id()).isEmpty()
                                        && c.declaredStrike(c.opposingMinionId(subject.id())).isEmpty())
                                .orElse(false))));
    }

    /**
     * Builds {@code Revelation of Wrath} ({@code 101626}): end of round after opposing minion
     * inflicted 2+ damage or any aggravated damage (once/round); {@code [ser]} 1 corruption counter
     * on opposing minion; {@code [SER]} +1 additional corruption counter if 3+ damage inflicted.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder revelationOfWrath(String id) {
        BiPredicate<Game, View> oppInflictedEnough = (game, subject) -> game.view().currentCombat()
                .map(c -> {
                    UUID oppId = c.opposingMinionId(subject.id());
                    return c.damageInflictedThisRound(oppId) >= 2
                            || c.isStrikeAttemptingAggravatedDamage(oppId);
                })
                .orElse(false);
        return combatCard(id, "Revelation of Wrath", "ser", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(revelationOfWrathEffect(id + ":ser", id, false))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(isReady(), oncePerRound(id), oppInflictedEnough)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(revelationOfWrathEffect(id + ":SER", id, true))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(isReady(), oncePerRound(id), oppInflictedEnough)));
    }

    private static CombatEffectDefinition revelationOfWrathEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.END_OF_ROUND, CombatStep.PRESS)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markRoundUsedAction(sid + ":" + cardId);
                    UUID oppId = combat.opposingMinionId(sid);
                    View opp = game.getView(oppId);
                    int dealt = combat.damageInflictedThisRound(oppId);
                    int counters = (superior && dealt >= 3) ? 2 : 1;
                    opp.set(Attributes.CORRUPTION_COUNTERS,
                            opp.optionalInteger(Attributes.CORRUPTION_COUNTERS, 0) + counters);
                }))
                .build();
    }

    /**
     * Builds {@code Roll} ({@code 101648}): {@code [FLIGHT]} maneuver (once/round); do not replace
     * until after combat; if still ready when combat ends, move this card from ash heap to hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder roll(String id) {
        return combatCard(id, "Roll", "fli", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":fli")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.DETERMINE_RANGE)
                                .maneuverGrant(ManeuverGrant.builder("maneuver")
                                        .direction(CombatRangeDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .ifPresent(sid -> combat.markRoundUsedAction(sid + ":" + id)))
                                .build())
                        .delayReplacementAfterCombat()
                        .assignable(allOf(isMinion(), hasDiscipline("fli")))
                        .usable(allOf(isReady(), oncePerRound(id))))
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
     * Builds {@code Save Face} ({@code 101684}): unlocked vampire not in combat; during press step
     * if both combatants ready; choose a younger same-clan vampire in combat — mandatory press to
     * continue combat, and if still ready after combat ends, gains 1 blood (once per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder saveFace(String id) {
        BiPredicate<Game, View> hasYoungerSameClan = (game, subject) -> findYoungerSameClanCombatant(game, subject)
                .isPresent();
        String mandPressDefId = id + ":mand_press";
        return combatCard(id, "Save Face", null, null, 0, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(mandPressDefId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("press_continue")
                                .obligation(CombatGrantObligation.MANDATORY)
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":press")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .flatMap(sid -> findYoungerSameClanCombatant(game, game.getView(sid)))
                                        .ifPresent(target -> {
                                            combat.markCombatUsedAction("global:" + id);
                                            eff.set(Attributes.TARGET_MINION, target.id());
                                            attachCombatSubEffect(game, combat, mandPressDefId,
                                                    CombatEffectDuration.ROUND, target.id(), 1);
                                        }))
                                .onCombatEnd((game, combat, eff) -> eff.optionalId(Attributes.TARGET_MINION)
                                        .flatMap(tid -> findView(game, tid))
                                        .filter(t -> isReady().test(game, t))
                                        .ifPresent(t -> addBlood(t, 1)))
                                .build())
                        .assignable(isVampire())
                        .usable(allOf(isReadyAndUnlocked(), hasYoungerSameClan,
                                (game, subject) -> game.view().currentCombat()
                                        .map(c -> c.areBothCombatantsReadyAndStaying()
                                                && !c.hasCombatUsedAction("global:" + id))
                                        .orElse(false))));
    }

    /**
     * Builds {@code Scattershot} ({@code 101689}): Ammo; before resolution of a gun's strike;
     * +2 damage at close range and -2 damage at long range each strike this combat (max 1 ammo
     * per gun per combat).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scattershot(String id) {
        return combatCard(id, "Scattershot", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ammo")
                                .duration(CombatEffectDuration.COMBAT)
                                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES,
                                        CombatStep.CHOOSE_STRIKES, CombatStep.RESOLVE_STRIKES)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    findSubjectGun(game, combat, sid).ifPresent(gun -> {
                                        combat.markCombatUsedAction("ammo:" + gun.id());
                                        eff.set(Attributes.TARGET_CARD, gun.id());
                                        int delta = combat.range() == CombatRange.CLOSE ? 2 : -2;
                                        upgradeWeaponPackets(combat, gun.id(), delta, null);
                                    });
                                }))
                                .onStrikeResolve((game, combat, eff) -> eff.optionalId(Attributes.TARGET_CARD)
                                        .ifPresent(wid -> {
                                            int delta = combat.range() == CombatRange.CLOSE ? 2 : -2;
                                            upgradeWeaponPackets(combat, wid, delta, null);
                                        }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), hasUnusedAmmoGun())));
    }

    /**
     * Builds {@code Scorpion's Touch} ({@code 101694}): 1 blood; {@code [qui]} hand or melee
     * weapon strike and attach to opposing minion (-1 strength; any vampire may burn as +1 stealth
     * action); {@code [QUI]} as above, and attached minion burns 1 blood/life during unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder scorpionsTouch(String id) {
        return combatCard(id, "Scorpion's Touch", "qui", null, 1, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -1, "Scorpion's Touch (-1 strength)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(scorpionsTouchEffect(id + ":qui", id, false))
                        .assignable(vampireWith("qui"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(scorpionsTouchEffect(id + ":QUI", id, true))
                        .assignable(vampireWithSuperior("qui"))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Burn Scorpion's Touch")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.SOURCE_CARD)
                                        .or(() -> action.optionalId(Attributes.PROVIDER))
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))))
                        .assignable(isVampire())
                        .usable(isReadyAndUnlocked())
                        .usable((game, provider, subject) -> provider != null && provider.isInPlay()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock_burn_blood")
                        .name("Scorpion's Touch: Attached Minion Burns 1 Blood or Life")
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
                                && provider.optionalInteger(Attributes.COUNTERS, 0) > 0
                                && !provider.isUsedThisTurn(id + ":unlock_burn_blood")
                                && subject != null
                                && provider.attachedToId()
                                        .flatMap(hid -> findView(game, hid))
                                        .filter(host -> Objects.equals(subject.id(), host.controllerId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider().ifPresent(src -> {
                            src.markUsedThisTurn(id + ":unlock_burn_blood");
                            src.attachedToId()
                                    .flatMap(hid -> findView(game, hid))
                                    .ifPresent(host -> {
                                        if (host.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(host, 1);
                                        }
                                    });
                            game.reconcile();
                        })));
    }

    private static CombatEffectDefinition scorpionsTouchEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.HAND_STRIKE)
                        .allowedRanges(CLOSE_ONLY)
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
                            if (notHasAttachedCard(cardId).test(game, game.getView(oppId))) {
                                attachCombatCardToTarget(game, source, oppId, card -> {
                                    if (superior) {
                                        card.set(Attributes.COUNTERS, 1);
                                    }
                                });
                            }
                        })
                        .build())
                .build();
    }

    /**
     * Builds {@code Shotgun Ritual} ({@code 101770}): 2 blood; before range on first round;
     * {@code [tha]} Blood Sorcery strikes normally forbidden on round 1 may be played on round 1;
     * {@code [THA]} as above, with 1 optional press to continue.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shotgunRitual(String id) {
        BiPredicate<Game, View> roundOne = (game, subject) -> game.view().currentCombat()
                .map(c -> c.round() == 1)
                .orElse(false);
        return combatCard(id, "Shotgun Ritual", "tha", null, 2, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(shotgunRitualEffect(id + ":tha", false))
                        .assignable(vampireWith("tha"))
                        .usable(allOf(isReady(), canPayBlood(2), roundOne)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(shotgunRitualEffect(id + ":THA", true))
                        .assignable(vampireWithSuperior("tha"))
                        .usable(allOf(isReady(), canPayBlood(2), roundOne)));
    }

    private static CombatEffectDefinition shotgunRitualEffect(String defId, boolean withPress) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId()
                        .ifPresent(sid -> combat.set(Attributes.OPTION, "shotgunRitual:" + sid)));
        if (withPress) {
            b.pressGrant(PressGrant.builder("press_continue")
                    .direction(PressDirection.CONTINUE)
                    .usage(CombatGrantUsage.SINGLE_USE)
                    .build());
        }
        return b.build();
    }

    /**
     * Builds {@code Shoulder Drop} ({@code 101771}): Grapple; play when you successfully inflict
     * damage from a hand strike (once/strike); opposing minion takes 1 additional damage and
     * cannot press this round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shoulderDrop(String id) {
        return combatCard(id, "Shoulder Drop", null, null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":drop")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.DAMAGE_RESOLUTION, CombatStep.RESOLVE_STRIKES,
                                        CombatStep.PRESS)
                                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                                    combat.markRoundUsedAction(sid + ":" + id);
                                    UUID oppId = combat.opposingMinionId(sid);
                                    combat.addPendingDamagePacket(DamagePacket.builder()
                                            .packetId(combat.nextDamageSequence())
                                            .targetMinionId(oppId)
                                            .sourceKind(DamageSourceKind.CARD)
                                            .sourceEntityId(sid)
                                            .sourceCardId(id)
                                            .damageType(DamageType.NORMAL)
                                            .initialAmount(1)
                                            .build());
                                    if (combat.isActingMinion(oppId)) {
                                        combat.set(Attributes.ACTING_CANNOT_PRESS_ROUND, true);
                                    } else {
                                        combat.set(Attributes.DEFENDING_CANNOT_PRESS_ROUND, true);
                                    }
                                }))
                                .build())
                        .assignable(isMinion())
                        .usable(allOf(isReady(), oncePerRound(id),
                                (game, subject) -> game.view().currentCombat()
                                        .map(c -> c.damageInflictedThisRound(subject.id()) > 0
                                                || c.declaredStrike(subject.id())
                                                        .map(d -> d.kind() == StrikeKind.HAND_STRIKE)
                                                        .orElse(false))
                                        .orElse(false))));
    }

    /**
     * Builds {@code Skin Trap} ({@code 101795}): 1 blood; before range (once/round); {@code [vic]}
     * opposing minion cannot dodge this round; {@code [VIC]} as above, and opposing minion cannot
     * strike this round unless burning 1 blood immediately (allies cannot pay blood).
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder skinTrap(String id) {
        return combatCard(id, "Skin Trap", "vic", null, 1, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(skinTrapEffect(id + ":vic", id, false))
                        .assignable(vampireWith("vic"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerRound(id))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(skinTrapEffect(id + ":VIC", id, true))
                        .assignable(vampireWithSuperior("vic"))
                        .usable(allOf(isReady(), canPayBlood(1), oncePerRound(id))));
    }

    private static CombatEffectDefinition skinTrapEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.ROUND)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(sid -> {
                    combat.markRoundUsedAction(sid + ":" + cardId);
                    if (superior) {
                        View opp = game.getView(combat.opposingMinionId(sid));
                        if (!isVampire().test(game, opp) || opp.optionalInteger(Attributes.BLOOD, 0) < 1) {
                            eff.set(Attributes.COUNTERS, 1);
                        } else {
                            StandardGameActions.payBlood(opp, 1);
                        }
                    }
                }))
                .forbidsStrike((game, combat, eff, striker, candidate) -> {
                    if (eff.subjectId().map(striker.id()::equals).orElse(true)) {
                        return Optional.empty();
                    }
                    if (candidate.kind() == StrikeKind.DODGE) {
                        return Optional.of("Skin Trap forbids dodge");
                    }
                    return (superior && eff.optionalInteger(Attributes.COUNTERS, 0) > 0)
                            ? Optional.of("Skin Trap forbids striking without burning 1 blood")
                            : Optional.empty();
                })
                .build();
    }

    /**
     * Builds {@code Steely Tenacity} ({@code 101869}): 1 blood, Anarch; {@code [ani]} Combat:
     * hand/melee strike at +1 damage with 1 optional press; {@code [dom]} Action: bleed at +1
     * bleed; {@code [qui]} Action: +1 stealth, enter combat with a minion.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder steelyTenacity(String id) {
        return CardBuilder.create(id)
                .name("Steely Tenacity")
                .type(ACTION_COMBAT_TYPE)
                .disciplines("ani dom qui")
                .bloodCost(1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(CombatEffectDefinition.builder(id + ":ani")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.CHOOSE_STRIKES)
                                .strikeDefinition(handStrikeDefinition(id + ":ani_s", id, 1))
                                .pressGrant(PressGrant.builder("press")
                                        .direction(PressDirection.EITHER)
                                        .usage(CombatGrantUsage.SINGLE_USE)
                                        .build())
                                .build())
                        .delayReplacementAfterAction()
                        .assignable(allOf(vampireWith("ani"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReady(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .delayReplacementAfterAction()
                        .assignable(allOf(vampireWith("dom"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveEnterCombatAction))
                        .delayReplacementAfterAction()
                        .assignable(allOf(vampireWith("qui"), hasSect(Sect.ANARCH)))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1)))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.MINION, EntityType.CARD)
                                .regions(Region.READY)
                                .candidates(av -> av.game().views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && !v.id().equals(av.subjectId().orElse(null))
                                                && isReady().test(av.game(), v)
                                                && isMinion().test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":replace_self")
                        .name("Steely Tenacity: Return from Ash Heap to Hand")
                        .use()
                        .optionalReplacementDraw()
                        .drawCauses(net.vekn.vtes.enums.DrawCause.CARD_PLAY_REPLACEMENT)
                        .allowOutOfTurn()
                        .assignable(net.vekn.vtes.cards.CardRequirements.isPlayer())
                        .usable((game, provider, subject) -> provider instanceof CardView cv
                                && cv.region() == Region.ASH_HEAP
                                && subject instanceof PlayerView player
                                && player.activeDrawContext()
                                        .filter(ctx -> cv.id().equals(ctx.sourceCardId()))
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
     * Builds {@code Sympathetic Agony} ({@code 101923}): {@code [chi][for]} if damage is
     * successfully inflicted on this vampire in a round, opposing minion cannot press that round;
     * {@code [CHI][FOR]} as above, and opposing minion cannot use additional strikes that round.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder sympatheticAgony(String id) {
        return combatCard(id, "Sympathetic Agony", "chi for", null, 0, false, false, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(sympatheticAgonyEffect(id + ":inf", false))
                        .assignable(vampireWithAll("chi", "for"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(sympatheticAgonyEffect(id + ":sup", true))
                        .assignable(vampireWithAllSuperior("chi", "for"))
                        .usable(isReady()));
    }

    private static CombatEffectDefinition sympatheticAgonyEffect(String defId, boolean superior) {
        CombatEffectDefinition.Builder b = CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                        CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                .onAttach((game, combat, eff) -> applySympatheticAgonyLockout(combat, eff, superior))
                .onStrikeResolve((game, combat, eff) -> applySympatheticAgonyLockout(combat, eff, superior))
                .onPressStep((game, combat, eff) -> applySympatheticAgonyLockout(combat, eff, superior));
        if (superior) {
            b.additionalStrikesForbidden(true);
        }
        return b.build();
    }

    private static void applySympatheticAgonyLockout(CombatView combat, CombatEffectView eff, boolean superior) {
        eff.subjectId().ifPresent(sid -> {
            if (combat.bloodLostToDamageThisRound(sid) > 0
                    || combat.damageInflictedThisRound(combat.opposingMinionId(sid)) > 0) {
                UUID oppId = combat.opposingMinionId(sid);
                if (combat.isActingMinion(oppId)) {
                    combat.set(Attributes.ACTING_CANNOT_PRESS_ROUND, true);
                } else {
                    combat.set(Attributes.DEFENDING_CANNOT_PRESS_ROUND, true);
                }
                if (superior) {
                    combat.set(Attributes.OPTION, "noAdditionalStrikes:" + oppId);
                }
            }
        });
    }

    /**
     * Builds {@code Three's a Crowd} ({@code 101979}): 1 blood; ready unlocked Blood Brother not
     * in combat (same circle as Blood Brother in combat); before range: range is automatically
     * close and the Blood Brother in combat gets 1 optional press to continue.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder threesACrowd(String id) {
        BiPredicate<Game, View> sameCircleInCombat = (game, subject) -> findSameCircleCombatant(game, subject)
                .isPresent();
        String pressDefId = id + ":press_def";
        return combatCard(id, "Three's a Crowd", null, BLOOD_BROTHER_CLAN, 1, false, false, false)
                .combatEffect(CombatEffectDefinition.builder(pressDefId)
                        .duration(CombatEffectDuration.ROUND)
                        .pressGrant(PressGrant.builder("press_continue")
                                .direction(PressDirection.CONTINUE)
                                .usage(CombatGrantUsage.SINGLE_USE)
                                .build())
                        .build())
                .gameAction(GameActionDefinitionBuilder.create()
                        .nonCombatant()
                        .combat(CombatEffectDefinition.builder(id + ":crowd")
                                .duration(CombatEffectDuration.ROUND)
                                .usableSteps(CombatStep.BEFORE_RANGE)
                                .onAttach((game, combat, eff) -> eff.subjectId()
                                        .flatMap(sid -> findSameCircleCombatant(game, game.getView(sid)))
                                        .ifPresent(bb -> {
                                            combat.setRangeBeforeDetermine(bb.id(), CombatRange.CLOSE, null);
                                            attachCombatSubEffect(game, combat, pressDefId,
                                                    CombatEffectDuration.ROUND, bb.id(), 1);
                                        }))
                                .build())
                        .assignable(vampireOfClan(BLOOD_BROTHER_CLAN))
                        .usable(allOf(isReadyAndUnlocked(), canPayBlood(1), sameCircleInCombat)));
    }

    /**
     * Builds {@code Withering} ({@code 102188}): {@code [ani]} strike: 1R damage; {@code [thn]}
     * hand strike + attach to opposing minion (-1 strength; burn during controller's next discard
     * phase); {@code [THN]} as {@code [thn]}, and attached minion cannot play cards requiring
     * Disciplines.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder withering(String id) {
        return combatCard(id, "Withering", "thn ani", null, 0, false, false, false)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.STRENGTH, -1, "Withering (-1 strength)"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(fixedRangedStrike(id + ":ani", id, 1, DamageType.NORMAL, false))
                        .assignable(vampireWith("ani"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(witheringThnEffect(id + ":thn", id, false))
                        .assignable(vampireWith("thn"))
                        .usable(isReady()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .combat(witheringThnEffect(id + ":THN", id, true))
                        .assignable(vampireWithSuperior("thn"))
                        .usable(isReady()))
                .trigger(TriggerDefinitionBuilder.create(id + ":burn_discard")
                        .onPhaseEnd(Phase.DISCARD)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(View::isInPlay)
                                .filter(src -> src.attachedToId()
                                        .flatMap(hid -> findView(game, hid))
                                        .map(host -> Objects.equals(host.controllerId(), game.view().activePlayerId()))
                                        .orElse(false))
                                .ifPresent(src -> StandardGameActions.burnPermanentToAshHeap(game, src))));
    }

    private static CombatEffectDefinition witheringThnEffect(String defId, String cardId, boolean superior) {
        return CombatEffectDefinition.builder(defId)
                .duration(CombatEffectDuration.STRIKE)
                .usableSteps(CombatStep.CHOOSE_STRIKES)
                .strikeDefinition(StrikeDefinition.builder(defId + ":s", StrikeKind.HAND_STRIKE)
                        .allowedRanges(CLOSE_ONLY)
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
                            attachCombatCardToTarget(game, source, oppId, card -> {
                                if (superior) {
                                    card.set(Attributes.COUNTERS, 1);
                                }
                            });
                        })
                        .build())
                .build();
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static CardBuilder combatCard(
            String id,
            String name,
            String disciplines,
            String clan,
            int bloodCost,
            boolean reflex,
            boolean frenzy,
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
        if (reflex) {
            b.reflex();
        }
        if (frenzy) {
            b.frenzy();
        }
        if (burnOption) {
            b.burnOption();
        }
        return b;
    }

    private static GameActionDefinitionBuilder reflexCancelFrenzy(String disc, int bloodCost) {
        BiPredicate<Game, View> usable = bloodCost > 0
                ? allOf(isReady(), canPayBlood(bloodCost), (g, s) -> g.view().currentCombat().isPresent())
                : allOf(isReady(), (g, s) -> g.view().currentCombat().isPresent());
        return GameActionDefinitionBuilder.create()
                .combat(CombatEffectDefinition.builder("reflex_cancel_frenzy_" + disc + "_" + bloodCost)
                        .duration(CombatEffectDuration.ROUND)
                        .usableSteps(CombatStep.BEFORE_RANGE, CombatStep.DETERMINE_RANGE,
                                CombatStep.BEFORE_STRIKES, CombatStep.CHOOSE_STRIKES,
                                CombatStep.DAMAGE_RESOLUTION, CombatStep.PRESS)
                        .onAttach((game, combat, eff) -> eff.subjectId().ifPresent(combat::cancelFrenzyEffectsOn))
                        .build())
                .assignable(vampireWith(disc))
                .usable(usable);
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

    private static Optional<View> findView(Game game, UUID id) {
        return game.views().filter(v -> id.equals(v.id())).findFirst();
    }

    private static Optional<View> opposingCombatant(Game game, View subject) {
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id()))
                .map(c -> game.getView(c.opposingMinionId(subject.id())));
    }

    private static BiPredicate<Game, View> oncePerCombat(String key) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> !c.hasCombatUsedAction(subject.id() + ":" + key))
                .orElse(false);
    }

    private static BiPredicate<Game, View> oncePerRound(String key) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> !c.hasRoundUsedAction(subject.id() + ":" + key))
                .orElse(false);
    }

    private static BiPredicate<Game, View> atRange(CombatRange range) {
        return (game, subject) -> game.view().currentCombat()
                .map(c -> c.range() == range)
                .orElse(false);
    }

    private static BiPredicate<Game, View> hasUnusedAmmoGun() {
        return (game, subject) -> game.view().currentCombat()
                .flatMap(c -> findSubjectGun(game, c, subject.id())
                        .filter(g -> !c.hasCombatUsedAction("ammo:" + g.id())))
                .isPresent();
    }

    private static List<View> meleeWeaponsOn(View subject) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.MELEE)
                        .orElse(false))
                .toList();
    }

    private static Optional<View> findSubjectGun(Game game, CombatView combat, UUID subjectId) {
        Optional<View> declared = combat.declaredStrike(subjectId)
                .flatMap(DeclaredStrike::optionalWeaponCardId)
                .flatMap(wid -> findView(game, wid))
                .filter(v -> v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.RANGED)
                        .orElse(false));
        if (declared.isPresent()) {
            return declared;
        }
        return game.getView(subjectId).attachedViews().stream()
                .filter(v -> v.isInPlay() && v.optionalCard()
                        .flatMap(Card::weaponDefinition)
                        .map(wd -> wd.weaponType() == WeaponDefinition.WeaponType.RANGED)
                        .orElse(false))
                .findFirst();
    }

    private static void upgradeWeaponPackets(
            CombatView combat, UUID weaponId, int delta, DamageType overrideType) {
        for (DamagePacket p : combat.pendingDamagePackets()) {
            if (weaponId.equals(p.sourceEntityId())) {
                int newAmt = Math.max(0, p.initialAmount() + delta);
                DamageType newType = overrideType != null ? overrideType : p.damageType();
                combat.updateDamagePacket(DamagePacket.builder()
                        .packetId(p.packetId())
                        .targetMinionId(p.targetMinionId())
                        .sourceKind(p.sourceKind())
                        .sourceEntityId(p.sourceEntityId())
                        .sourceCardId(p.optionalSourceCardId().orElse(null))
                        .damageType(newType)
                        .initialAmount(newAmt)
                        .preventedAmount(p.preventedAmount())
                        .fortitudeUnpreventable(p.fortitudeUnpreventable())
                        .unpreventable(p.unpreventable())
                        .build());
            }
        }
    }

    private static List<View> retainersOn(View subject) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && v.optionalCard()
                        .map(c -> {
                            String t = c.get(Card.TYPE);
                            return t != null && t.contains(RETAINER_TYPE);
                        })
                        .orElse(false))
                .toList();
    }

    private static EntityChoiceArgument retainerOnSubjectArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.IN_PLAY)
                .candidates(av -> av.subject()
                        .map(s -> retainersOn(s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    private static List<CardView> weaponsInHand(Game game, View subject) {
        return game.view().player(subject.controllerId()).hand().stream()
                .filter(c -> c.optionalCard().flatMap(Card::weaponDefinition).isPresent())
                .toList();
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

    private static EntityChoiceArgument weaponInHandArg() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .candidates(av -> av.subject()
                        .map(s -> weaponsInHand(av.game(), s).stream().map(View::id).toList())
                        .orElse(List.of()))
                .build();
    }

    private static void equipWeaponFromHand(Game game, CombatEffectView eff) {
        UUID sid = eff.subjectId().orElse(null);
        UUID wid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (sid == null || wid == null) {
            return;
        }
        View subject = game.getView(sid);
        findView(game, wid).ifPresent(v -> {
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

    private static List<View> sameCircleEquipments(Game game, View subject) {
        int group = circleOf(subject);
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && hasClan(BLOOD_BROTHER_CLAN).test(game, v)
                        && circleOf(v) == group)
                .flatMap(bb -> bb.attachedViews().stream())
                .filter(eq -> eq.isInPlay() && eq.optionalCard()
                        .map(c -> {
                            String t = c.get(Card.TYPE);
                            return t != null && t.contains(EQUIPMENT_TYPE);
                        })
                        .orElse(false))
                .toList();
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

    private static Optional<View> findSameCircleCombatant(Game game, View subject) {
        int group = circleOf(subject);
        return game.view().currentCombat().flatMap(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                .filter(m -> !m.id().equals(subject.id())
                        && Objects.equals(m.controllerId(), subject.controllerId())
                        && hasClan(BLOOD_BROTHER_CLAN).test(game, m)
                        && circleOf(m) == group)
                .findFirst());
    }

    private static Optional<View> findYoungerSameClanCombatant(Game game, View subject) {
        String clan = clanOf(subject);
        int cap = capacityOf(subject);
        if (clan.isBlank()) {
            return Optional.empty();
        }
        return game.view().currentCombat().flatMap(c -> List.of(c.actingMinion(), c.defendingMinion()).stream()
                .filter(m -> isVampire().test(game, m)
                        && clan.equalsIgnoreCase(clanOf(m))
                        && capacityOf(m) < cap)
                .findFirst());
    }

    private static int circleOf(View minion) {
        return minion.optionalCard()
                .map(c -> {
                    String g = c.get(Card.GROUP);
                    try {
                        return g != null ? Integer.parseInt(g.trim()) : -1;
                    } catch (NumberFormatException ignored) {
                        return -1;
                    }
                })
                .orElse(-1);
    }

    private static String clanOf(View minion) {
        return minion.optionalString(Attributes.CLAN)
                .or(() -> minion.optionalCard().map(c -> c.get(Card.CLAN)))
                .orElse("");
    }

    private static int capacityOf(View minion) {
        return minion.integerValue(Attributes.CAPACITY, 0).value();
    }

    private static boolean isAnimalCard(CardView cv) {
        return cv.optionalCard().map(c -> {
            String t = c.get(Card.TYPE);
            if (t == null) {
                return false;
            }
            return t.contains(RETAINER_TYPE) || t.contains("Ally");
        }).orElse(false);
    }

    private static boolean isAnimalOrMortalAlly(Game game, View minion) {
        if (!isAlly().test(game, minion)) {
            return false;
        }
        String sub = minion.optionalCard().map(c -> c.get(Card.SUBTYPE)).orElse("");
        return sub == null || !sub.toLowerCase().contains("wraith");
    }

    private static int countOrunOn(View subject) {
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && "101331".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static int countAyeOn(View subject) {
        return (int) subject.attachedViews().stream()
                .filter(v -> v.isInPlay() && "100120".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
    }

    private static Optional<View> findUnlockedAye(View subject) {
        return subject.attachedViews().stream()
                .filter(v -> v.isInPlay()
                        && "100120".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && !v.optionalBoolean(Attributes.LOCKED, false))
                .findFirst();
    }

    private static boolean isPotenceStrikePacket(Game game, DamagePacket packet) {
        Optional<String> cid = packet.optionalSourceCardId();
        if (cid.isEmpty()) {
            return false;
        }
        Card card = game.cards().byId(cid.get());
        if (card == null) {
            return false;
        }
        return card.get("pot") != null || card.get("POT") != null;
    }

    private static int allyRecruitCost(View ally) {
        return ally.optionalCard()
                .map(c -> Math.max(0, CardCostCalculator.parsePrintedCost(c, Card.POOL_COST)
                        + CardCostCalculator.parsePrintedCost(c, Card.BLOOD_COST)))
                .orElse(0);
    }

    private static OptionChoiceArgument xBloodArg() {
        return OptionChoiceArgument.builder(Attributes.AMOUNT, ArgumentPromptSpec.OptionDomain.CUSTOM)
                .options(List.of(
                        new ArgumentPromptSpec.OptionItem("1", "Pay 1 blood"),
                        new ArgumentPromptSpec.OptionItem("2", "Pay 2 blood"),
                        new ArgumentPromptSpec.OptionItem("3", "Pay 3 blood")))
                .build();
    }

    private static void addBlood(View minion, int amount) {
        if (amount > 0) {
            minion.set(Attributes.BLOOD, minion.optionalInteger(Attributes.BLOOD, 0) + amount);
        }
    }

    private static void sendToTorpor(Game game, View vamp) {
        if (vamp instanceof CardView cv) {
            cv.moveTo(Region.TORPOR);
            game.reconcile();
        }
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

    private static void attachCombatCardToTarget(
            Game game,
            View source,
            UUID targetId,
            java.util.function.Consumer<CardView> customizer) {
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
            customizer.accept(card);
            game.reconcile();
        }
    }
}
