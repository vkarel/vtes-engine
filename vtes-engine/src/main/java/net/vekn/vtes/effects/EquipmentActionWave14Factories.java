package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.BiConsumer;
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
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.client.ArgumentPromptSpec;
import net.vekn.vtes.triggers.TriggerDefinitionBuilder;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;

import static net.vekn.vtes.cards.CardRequirements.allOf;
import static net.vekn.vtes.cards.CardRequirements.anyOf;
import static net.vekn.vtes.cards.CardRequirements.existsViewMatching;
import static net.vekn.vtes.cards.CardRequirements.hasClan;
import static net.vekn.vtes.cards.CardRequirements.hasNotSect;
import static net.vekn.vtes.cards.CardRequirements.hasSect;
import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isBlackHand;
import static net.vekn.vtes.cards.CardRequirements.isLocationPermanent;
import static net.vekn.vtes.cards.CardRequirements.isLocked;
import static net.vekn.vtes.cards.CardRequirements.isMinion;
import static net.vekn.vtes.cards.CardRequirements.isNonTitled;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isReadyAndUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isSeraph;
import static net.vekn.vtes.cards.CardRequirements.isTitled;
import static net.vekn.vtes.cards.CardRequirements.isUnlocked;
import static net.vekn.vtes.cards.CardRequirements.isVampire;
import static net.vekn.vtes.cards.CardRequirements.notHasAttachedCard;
import static net.vekn.vtes.cards.CardRequirements.readyWithBlood;
import static net.vekn.vtes.cards.CardRequirements.readyWithPool;
import static net.vekn.vtes.cards.CardRequirements.vampireOfClan;
import static net.vekn.vtes.cards.CardRequirements.vampireOfSect;
import static net.vekn.vtes.cards.CardRequirements.vampireWith;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAll;
import static net.vekn.vtes.cards.CardRequirements.vampireWithAllSuperior;
import static net.vekn.vtes.cards.CardRequirements.vampireWithSuperior;

/**
 * Reusable card-builder factories for Wave 14: 19 Equipment cards and 35 Minion Action cards
 * spanning utility gear, equipment-locations, blood/pool economy, stealing/control transfer,
 * sect/trait attachments, and discipline-tiered actions.
 */
public final class EquipmentActionWave14Factories {

    private static final String EQUIPMENT_TYPE = "Equipment";
    private static final String ACTION_TYPE = "Action";
    private static final String REACTION_TYPE = "Reaction";
    private static final String RETAINER_TYPE = "Retainer";
    private static final String OPTION_BLOOD = "blood";
    private static final String OPTION_KEEP = "keep";
    private static final String OPTION_BURN = "burn";
    private static final Set<CombatRange> BOTH_RANGES = Set.of(CombatRange.CLOSE, CombatRange.LONG);

    private EquipmentActionWave14Factories() {
    }

    // =========================================================================
    // Part A: Equipment Round 2 (19 cards)
    // =========================================================================

    /**
     * Builds {@code Cooler} ({@code 100422}): cost 1 pool; put 4 blood counters on this card.
     * During your unlock phase, if the bearer is a ready vampire, you may move 1 blood from this
     * card to the bearer (once per unlock phase). Burn when it has no counters.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cooler(String id) {
        return baseEquipBuilder(id, "Cooler", 1, 0, false, false, false, null, isMinion(),
                (game, action) -> action.sourceCard().ifPresent(c -> c.set(Attributes.BLOOD, 4)))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_blood")
                        .name("Cooler: Move 1 Blood to Bearer")
                        .use()
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyBearer(game, provider, subject)
                                && game.view().phase() == Phase.UNLOCK
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && !provider.isUsedThisTurn()
                                && provider.optionalInteger(Attributes.BLOOD, 0) > 0)
                        .evaluate((game, av) -> av.provider().ifPresent(card -> {
                            int counters = card.optionalInteger(Attributes.BLOOD, 0);
                            if (counters <= 0) {
                                return;
                            }
                            card.markUsedThisTurn();
                            av.subject().ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 1));
                            int remaining = counters - 1;
                            card.set(Attributes.BLOOD, remaining);
                            if (remaining <= 0) {
                                StandardGameActions.burnPermanentToAshHeap(game, card);
                            }
                        })));
    }

    /**
     * Builds {@code Dartmoor, England} ({@code 100499}): cost 2 blood, unique equipment-location.
     * Bearer gets {@code +1} stealth on any action requiring Animalism or Protean.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder dartmoorEngland(String id) {
        return baseEquipBuilder(id, "Dartmoor, England", 0, 2, true, true, false, null, isVampire(), null)
                .attributeEffect(
                        Attributes.STEALTH,
                        1,
                        host -> host != null && host.game().view().currentAction()
                                .filter(a -> host.id().equals(a.actingMinionId()))
                                .flatMap(ActionView::sourceCard)
                                .flatMap(View::optionalCard)
                                .map(c -> c.get(Disciplines.ANIMALISM) != null || c.get(Disciplines.PROTEAN) != null)
                                .orElse(false));
    }

    /**
     * Builds {@code Deer Rifle} ({@code 100516}): cost 2 pool; gun weapon dealing 1R damage each
     * strike, with two optional maneuvers each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder deerRifle(String id) {
        return baseEquipBuilder(id, "Deer Rifle", 2, 0, false, false, false, null, isMinion(), null)
                .weapon(WeaponDefinition.builder(StrikeDefinition.fixedDamage(
                                id + ":strike", StrikeKind.WEAPON_STRIKE, 1, DamageType.NORMAL, BOTH_RANGES, false))
                        .weaponType(WeaponDefinition.WeaponType.RANGED)
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver_1")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build())
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver_2")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Drum of Xipe Totec} ({@code 100591}): cost 2 pool, unique equipment; bearer
     * gets superior Celerity ({@code CEL}) and 1 optional maneuver each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder drumOfXipeTotec(String id) {
        return baseEquipBuilder(id, "Drum of Xipe Totec", 2, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.CELERITY, DisciplineLevel.SUPERIOR)
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Guarded Rubrics} ({@code 100865}): cost 1 pool, unique equipment requiring a
     * ready Black Hand vampire; bearer may bleed at {@code +2} bleed as a D action costing 1 blood;
     * while bearer is ready, Gehenna cards cost 1 additional pool to play.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder guardedRubrics(String id) {
        BiPredicate<Game, View> blackHandVamp = allOf(isVampire(), isBlackHand());
        return baseEquipBuilder(id, "Guarded Rubrics", 1, 0, true, false, false, null, blackHandVamp, null)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null
                            || !Boolean.parseBoolean(ctx.card().get(Card.GEHENNA))) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean hasReadyBearer = ctx.game().views()
                            .filter(v -> v.isInPlay() && !v.isContested()
                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .anyMatch(eq -> eq.attachedToId()
                                    .flatMap(bid -> findView(ctx.game(), bid))
                                    .filter(b -> isReady().test(ctx.game(), b))
                                    .isPresent());
                    return hasReadyBearer ? CostModifier.CostDelta.pool(1) : CostModifier.CostDelta.ZERO;
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":bleed")
                        .name("Guarded Rubrics: Bleed (+2 Bleed)")
                        .action(ActionDefinition.builder()
                                .bleed(2)
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    payActionBloodCost(action, 1);
                                    StandardGameActions.resolveBleedAction(game, action);
                                }))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && readyWithBlood(1).test(game, subject)));
    }

    /**
     * Builds {@code Hand of Conrad} ({@code 100882}): cost 1 pool, unique equipment; bearer gets
     * superior Potence ({@code POT}) and may move a vampire from controller's ash heap to
     * uncontrolled region as an action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder handOfConrad(String id) {
        return baseEquipBuilder(id, "Hand of Conrad", 1, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.POTENCE, DisciplineLevel.SUPERIOR)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":move_vampire")
                        .name("Hand of Conrad: Move Vampire from Ash Heap to Uncontrolled")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(vamp -> {
                                            vamp.set(Attributes.BLOOD, 0);
                                            vamp.set(Attributes.LOCKED, false);
                                            vamp.moveTo(Region.UNCONTROLLED);
                                            action.actingPlayer().ifPresent(PlayerView::reconcile);
                                        })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> ashHeapVampireIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && !ashHeapVampireIds(game, subject.controllerId()).isEmpty()));
    }

    /**
     * Builds {@code Inveraray, Scotland} ({@code 101002}): cost 1 blood, unique equipment-location.
     * Bearer may move 1 blood to this card as an action (max 3 blood); bearer gets {@code +X} bleed
     * where X is the blood on this card.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder inverarayScotland(String id) {
        return baseEquipBuilder(id, "Inveraray, Scotland", 0, 1, true, true, false, null, isVampire(), null)
                .attributeEffect(new AttributeEffect() {
                    @Override
                    public String attribute() {
                        return Attributes.BLEED_AMOUNT;
                    }

                    @Override
                    public Value<String> alter(Value<String> current) {
                        return current;
                    }

                    @Override
                    public Value<String> alter(View host, Value<String> current) {
                        if (host == null) {
                            return current;
                        }
                        int bonus = host.attachedViews().stream()
                                .filter(a -> a.isInPlay() && !a.isContested()
                                        && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                .mapToInt(a -> a.optionalInteger(Attributes.BLOOD, 0))
                                .sum();
                        if (bonus <= 0) {
                            return current;
                        }
                        int base = Integer.parseInt(current.value());
                        return current.alter(String.valueOf(base + bonus), "Inveraray, Scotland (+" + bonus + " bleed)");
                    }
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Inveraray, Scotland: Move 1 Blood to Location")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> actor.attachedViews().stream()
                                        .filter(a -> a.isInPlay() && !a.isContested()
                                                && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst()
                                        .ifPresent(loc -> {
                                            int current = loc.optionalInteger(Attributes.BLOOD, 0);
                                            if (current < 3 && actor.optionalInteger(Attributes.BLOOD, 0) >= 1) {
                                                StandardGameActions.payBlood(actor, 1);
                                                loc.set(Attributes.BLOOD, current + 1);
                                            }
                                        }))))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && readyWithBlood(1).test(game, subject)
                                && provider.optionalInteger(Attributes.BLOOD, 0) < 3));
    }

    /**
     * Builds {@code IR Goggles} ({@code 101007}): electronic equipment granting 1 optional maneuver
     * each combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder irGoggles(String id) {
        return baseEquipBuilder(id, "IR Goggles", 0, 0, false, false, false, null, isMinion(), null)
                .electronic()
                .combatEffect(CombatEffectDefinition.builder(id + ":maneuver")
                        .maneuverGrant(ManeuverGrant.builder(id + ":maneuver")
                                .direction(CombatRangeDirection.EITHER)
                                .usage(CombatGrantUsage.ONCE_PER_COMBAT)
                                .build()));
    }

    /**
     * Builds {@code Karavalanisha Vrana} ({@code 101033}): cost 2 pool, unique Ravnos equipment.
     * Bearer may add 2 blood to a younger Ravnos in controller's uncontrolled region as a +1 stealth
     * action costing 1 blood; cards requiring Chimerstry cost this Ravnos 1 fewer blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder karavalanishaVrana(String id) {
        return baseEquipBuilder(id, "Karavalanisha Vrana", 2, 0, true, false, false, "Ravnos",
                vampireOfClan("Ravnos"), null)
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    View payer = ctx.payingMinion();
                    if (!hasClan("Ravnos").test(ctx.game(), payer)
                            || ctx.card().get(Disciplines.CHIMERSTRY) == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean bears = payer.attachedViews().stream()
                            .anyMatch(a -> a.isInPlay() && !a.isContested()
                                    && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null)));
                    return bears ? CostModifier.CostDelta.blood(-1) : CostModifier.CostDelta.ZERO;
                })
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":add_blood")
                        .name("Karavalanisha Vrana: Add 2 Blood to Younger Uncontrolled Ravnos")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    payActionBloodCost(action, 1);
                                    action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                    unc.optionalInteger(Attributes.BLOOD, 0) + 2));
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> youngerUncontrolledClanIds(av.game(), av.subject().orElse(null), "Ravnos"))
                                .build())
                        .assignable(vampireOfClan("Ravnos"))
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && readyWithBlood(1).test(game, subject)
                                && !youngerUncontrolledClanIds(game, subject, "Ravnos").isEmpty()));
    }

    /**
     * Builds {@code Kduva's Mask} ({@code 101037}): cost 2 pool, unique equipment requiring a ready
     * Laibon. Grants {@code +1} bleed and {@code +2} votes; reaction cards requiring Auspex cost
     * 1 additional blood while bearer is acting.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kduvasMask(String id) {
        return baseEquipBuilder(id, "Kduva's Mask", 2, 0, true, false, false, null,
                vampireOfSect(Sect.LAIBON), null)
                .attributeEffect(Attributes.BLEED_AMOUNT, 1,
                        host -> host != null && hasSect(Sect.LAIBON).test(host.game(), host))
                .attributeEffect(Attributes.VOTES, 2,
                        host -> host != null && hasSect(Sect.LAIBON).test(host.game(), host))
                .costModifier(ctx -> {
                    if (ctx == null || ctx.game() == null || ctx.card() == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    if (!REACTION_TYPE.equalsIgnoreCase(ctx.card().get(Card.TYPE))
                            || ctx.card().get(Disciplines.AUSPEX) == null) {
                        return CostModifier.CostDelta.ZERO;
                    }
                    boolean actingHasMask = ctx.game().view().currentAction()
                            .flatMap(ActionView::actingMinion)
                            .filter(actor -> hasSect(Sect.LAIBON).test(ctx.game(), actor))
                            .filter(actor -> actor.attachedViews().stream()
                                    .anyMatch(a -> a.isInPlay() && !a.isContested()
                                            && id.equals(a.optionalString(Attributes.CARD_ID).orElse(null))))
                            .isPresent();
                    return actingHasMask ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
                });
    }

    /**
     * Builds {@code Local 1111} ({@code 101117}): cost 2 blood, unique equipment-location requiring
     * a ready Sabbat vampire. Bearer may move 2 blood from the blood bank to any other ready Sabbat
     * vampire as a +1 stealth action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder local1111(String id) {
        BiPredicate<View, View> otherReadySabbat = (actor, v) -> !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasSect(Sect.SABBAT).test(actor.game(), v);
        return baseEquipBuilder(id, "Local 1111", 0, 2, true, true, false, null,
                vampireOfSect(Sect.SABBAT), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":blood")
                        .name("Local 1111: Add 2 Blood to Another Ready Sabbat")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(target -> StandardGameActions.gainBloodCapped(target, 2))))
                        .argument(actorScopedMinionArgument(otherReadySabbat))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && existsActorScopedView(otherReadySabbat).test(game, subject)));
    }

    /**
     * Builds {@code Mummy's Tongue} ({@code 101252}): cost 1 pool, unique Ministry equipment.
     * Bearer can burn this card during controller's master phase to lock any ready vampire; that
     * vampire does not unlock as normal during their next unlock phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mummysTongue(String id) {
        BiPredicate<Game, View> anyReadyVampire = allOf(isVampire(), isReady());
        return baseEquipBuilder(id, "Mummy's Tongue", 1, 0, true, false, false, "Ministry",
                vampireOfClan("Ministry"), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":lock")
                        .name("Mummy's Tongue: Burn to Lock Vampire (Skip Next Unlock)")
                        .use()
                        .argument(inPlayMinionArgument(anyReadyVampire))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyBearer(game, provider, subject)
                                && game.view().phase() == Phase.MASTER
                                && provider.controllerId().equals(game.view().activePlayerId())
                                && existsViewMatching(anyReadyVampire).test(game, subject))
                        .evaluate((game, av) -> {
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findView(game, tid))
                                    .ifPresent(target -> {
                                        target.set(Attributes.LOCKED, true);
                                        target.set(Attributes.SKIP_NEXT_UNLOCK, true);
                                    });
                            av.provider().ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
                        }));
    }

    /**
     * Builds {@code Palatial Estate} ({@code 101345}): cost 2 blood, unique equipment-location.
     * During your master phase, the vampire with this location gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder palatialEstate(String id) {
        return baseEquipBuilder(id, "Palatial Estate", 0, 2, true, true, false, null, isVampire(), null)
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":master_blood")
                        .name("Palatial Estate: Gain 1 Blood in Master Phase")
                        .onPhaseBegin(Phase.MASTER)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .flatMap(View::attachedToId)
                                .flatMap(bid -> findView(game, bid))
                                .filter(b -> isVampire().test(game, b) && isReady().test(game, b))
                                .ifPresent(bearer -> StandardGameActions.gainBloodCapped(bearer, 1))));
    }

    /**
     * Builds {@code Reliquary: Trinket} ({@code 101599}): cost 1 pool, max 1 per minion.
     * If bearer is a ready Laibon, controller gets {@code +1} hand size; bearer may discard up to
     * 3 cards from hand as a +1 stealth action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder reliquaryTrinket(String id) {
        return CardBuilder.create(id)
                .name("Reliquary: Trinket")
                .type(EQUIPMENT_TYPE)
                .poolCost(1)
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.HAND_SIZE,
                        1,
                        "Reliquary: Trinket (+1 hand size)",
                        host -> host != null && isReady().test(host.game(), host)
                                && hasSect(Sect.LAIBON).test(host.game(), host)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> StandardGameActions.resolveEquipOrEmployAction(
                                        game, action, 0, 1, 0, null)))
                        .assignable(isMinion())
                        .usable(allOf(readyWithPool(1), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":discard")
                        .name("Reliquary: Trinket: Discard Up to 3 Cards")
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    for (UUID cardId : parseUuidCsv(action.optionalString(Attributes.TARGET_CARD_2).orElse(""))) {
                                        findView(game, cardId)
                                                .filter(c -> c.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND
                                                        && ctrl.id().equals(c.controllerId()))
                                                .ifPresent(c -> c.moveTo(Region.ASH_HEAP));
                                    }
                                    ctrl.reconcile();
                                })))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD_2)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 3)
                                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfSect(Sect.LAIBON))
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && !game.view().player(subject.controllerId()).hand().isEmpty()));
    }

    /**
     * Builds {@code The Sargon Fragment} ({@code 101681}): cost 1 pool, unique equipment.
     * Bearer gets superior Necromancy ({@code NEC}) and may move a library card from controller's
     * ash heap to hand as an action costing 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theSargonFragment(String id) {
        return baseEquipBuilder(id, "The Sargon Fragment", 1, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.NECROMANCY, DisciplineLevel.SUPERIOR)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":retrieve")
                        .name("The Sargon Fragment: Move Library Card from Ash Heap to Hand")
                        .action(ActionDefinition.builder()
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    payActionBloodCost(action, 1);
                                    retrieveAshHeapLibraryCard(game, action);
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> ashHeapLibraryCardIds(av.game(), av.controllerId()))
                                .build())
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyUnlockedBearer(game, provider, subject)
                                && readyWithBlood(1).test(game, subject)
                                && !ashHeapLibraryCardIds(game, subject.controllerId()).isEmpty()));
    }

    /**
     * Builds {@code Shaal Fragment} ({@code 101732}): unique Harbinger of Skulls equipment with
     * burn option; {@code +2} hand size; any vampire can steal this equipment as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder shaalFragment(String id) {
        return baseEquipBuilder(id, "Shaal Fragment", 0, 0, true, false, true, "Harbinger of Skulls",
                vampireOfClan("Harbinger of Skulls"), null)
                .attributeEffect(Attributes.HAND_SIZE, 2)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Shaal Fragment: Steal Equipment")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> game.views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst()
                                        .ifPresent(eq -> transferEquipmentOrRetainer(game, eq, actor)))))
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && !provider.attachedToId().map(subject.id()::equals).orElse(false)));
    }

    /**
     * Builds {@code Veneficorum Artum Sanguis} ({@code 102102}): unique equipment; bearer gets
     * superior Blood Sorcery ({@code THA}); any Tremere or Tremere antitribu may enter combat with
     * the bearer as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder veneficorumArtumSanguis(String id) {
        BiPredicate<Game, View> tremereReq = anyOf(vampireOfClan("Tremere"), vampireOfClan("Tremere antitribu"));
        return baseEquipBuilder(id, "Veneficorum Artum Sanguis", 0, 0, true, false, false, null, isMinion(), null)
                .attributeEffect(Disciplines.THAUMATURGY, DisciplineLevel.SUPERIOR)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":rush")
                        .name("Veneficorum Artum Sanguis: Enter Combat with Bearer")
                        .action(ActionDefinition.builder()
                                .enterCombat()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    game.views()
                                            .filter(v -> v.isInPlay() && !v.isContested()
                                                    && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                            .findFirst()
                                            .flatMap(View::attachedToId)
                                            .ifPresent(bid -> action.set(Attributes.TARGET_MINION, bid));
                                    StandardGameActions.resolveEnterCombatAction(game, action);
                                }))
                        .assignable(tremereReq)
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && provider.attachedToId()
                                        .filter(bid -> !bid.equals(subject.id()))
                                        .flatMap(bid -> findView(game, bid))
                                        .filter(b -> isReady().test(game, b))
                                        .isPresent()));
    }

    /**
     * Builds {@code Vial of Garou Blood} ({@code 102115}): cost 1 pool equipment. Bearer may burn
     * it before range is chosen in a round of combat to get {@code +1} strength and 1 limited
     * additional strike each round for the remainder of combat; cannot use other equipment cards
     * for the remainder of combat.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder vialOfGarouBlood(String id) {
        CombatEffectDefinition.Builder garouEffect = CombatEffectDefinition.builder(id + ":effect")
                .duration(CombatEffectDuration.COMBAT)
                .usableSteps(CombatStep.BEFORE_RANGE)
                .attributeEffect(NumericAttributeEffect.delta(Attributes.STRENGTH, 1, "Vial of Garou Blood (+1 strength)"))
                .limitedAdditionalStrike(true)
                .equipmentForbidden(true)
                .onAttach((game, combat, effect) -> effect.subjectId()
                        .filter(combat::canGainLimitedAdditionalStrike)
                        .ifPresent(combat::addLimitedAdditionalStrike));
        return baseEquipBuilder(id, "Vial of Garou Blood", 1, 0, false, false, false, null, isMinion(), null)
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":burn")
                        .name("Vial of Garou Blood: Burn for +1 Strength & Additional Strike")
                        .combat(garouEffect)
                        .assignable(isVampire())
                        .usable((game, provider, subject) -> isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentCombat()
                                        .filter(c -> c.step() == CombatStep.BEFORE_RANGE
                                                && c.isCombatant(subject.id()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    /**
     * Builds {@code Writ of Acceptance} ({@code 102196}): equipment making the bearer considered a
     * Camarilla vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder writOfAcceptance(String id) {
        return baseEquipBuilder(id, "Writ of Acceptance", 0, 0, false, false, false, null, isMinion(), null)
                .attributeEffect(EnumAttributeEffect.set(
                        Attributes.SECT, Sect.CAMARILLA, "Camarilla from Writ of Acceptance"));
    }

    // =========================================================================
    // Part B: Minion Actions Part 1 (9 cards)
    // =========================================================================

    /**
     * Builds {@code Blooding} ({@code 100220}): +1 stealth, requires ready Sabbat vampire, max 1
     * per vampire; put on acting vampire, gain 1 blood, vampire is Black Hand.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder blooding(String id) {
        return CardBuilder.create(id)
                .name("Blooding")
                .type(ACTION_TYPE)
                .attributeEffect(booleanTrueEffect(Card.BLACK_HAND, "Black Hand from Blooding"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(actor -> StandardGameActions.gainBloodCapped(actor, 1));
                                }))
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))));
    }

    /**
     * Builds {@code Chronicle of the Lost Tribe} ({@code 100346}): +1 stealth, unique, requires
     * ready Black Hand vampire; put in play (+1 hand size); any vampire with capacity > 4 may steal
     * this card for their controller as a D action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder chronicleOfTheLostTribe(String id) {
        return CardBuilder.create(id)
                .name("Chronicle of the Lost Tribe")
                .type(ACTION_TYPE)
                .unique()
                .attributeEffect(Attributes.HAND_SIZE, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(MinionActionResolvers::putPlayedActionCardInPlay))
                        .assignable(allOf(isVampire(), isBlackHand()))
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":steal")
                        .name("Chronicle of the Lost Tribe: Steal")
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> game.views()
                                        .filter(v -> v.isInPlay() && !v.isContested()
                                                && id.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                        .findFirst()
                                        .ifPresent(card -> MinionActionResolvers.transferPermanentControl(game, card, ctrl)))))
                        .assignable(allOf(isVampire(), (game, s) -> capacityOf(s) > 4))
                        .usable((game, provider, subject) -> game != null
                                && provider != null && provider.isInPlay() && !provider.isContested()
                                && subject != null && isReadyAndUnlocked().test(game, subject)
                                && !provider.controllerId().equals(subject.controllerId())));
    }

    /**
     * Builds {@code Cleansing Ritual} ({@code 100357}): 1 blood, +1 stealth; {@code [dom]} add 1
     * blood to a vampire you control; {@code [obe]} burn a card on an ally or younger vampire in
     * your ready region; {@code [OBE]} as {@code [obe]} and unlock target minion during next
     * discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder cleansingRitual(String id) {
        BiPredicate<View, View> ownReadyVamp = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && actor.controllerId().equals(v.controllerId());
        BiPredicate<View, View> cardOnOwnAllyOrYounger = (actor, card) -> card.isInPlay()
                && !card.isContested()
                && card.attachedToId()
                        .flatMap(hid -> findView(actor.game(), hid))
                        .filter(host -> isReady().test(actor.game(), host)
                                && actor.controllerId().equals(host.controllerId())
                                && (isAlly().test(actor.game(), host)
                                        || (isVampire().test(actor.game(), host)
                                                && capacityOf(host) < capacityOf(actor))))
                        .isPresent();
        return actionCard(id, "Cleansing Ritual", "obe dom", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .argument(actorScopedMinionArgument(ownReadyVamp))
                        .assignable(vampireWith("dom"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(ownReadyVamp))))
                .gameAction(cleansingRitualObeAction(cardOnOwnAllyOrYounger, false))
                .gameAction(cleansingRitualObeAction(cardOnOwnAllyOrYounger, true));
    }

    private static GameActionDefinitionBuilder cleansingRitualObeAction(
            BiPredicate<View, View> targetFilter, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(card -> {
                                    Optional<View> host = card.attachedToId().flatMap(hid -> findView(game, hid));
                                    StandardGameActions.burnPermanentToAshHeap(game, card);
                                    if (superior) {
                                        host.ifPresent(h -> h.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true));
                                    }
                                })))
                .argument(actorScopedCardArgument(targetFilter))
                .assignable(superior ? vampireWithSuperior("obe") : vampireWith("obe"))
                .usable(allOf(readyWithBlood(1), existsActorScopedView(targetFilter)));
    }

    /**
     * Builds {@code Concert Tour} ({@code 100393}): Daughter of Cacophony, 1 blood, burn option,
     * +1 stealth action; attach to acting vampire; during your unlock phase, burn this card to
     * gain enough blood to reach full capacity.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder concertTour(String id) {
        return actionCard(id, "Concert Tour", null, "Daughter of Cacophony", 1, 0, true)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(EquipmentActionWave14Factories::attachPlayedActionToActor))
                        .assignable(vampireOfClan("Daughter of Cacophony"))
                        .usable(readyWithBlood(1)))
                .trigger(TriggerDefinitionBuilder.create()
                        .id(id + ":unlock_fill")
                        .name("Concert Tour: Burn to Fill to Capacity")
                        .onPhaseBegin(Phase.UNLOCK)
                        .matchSubject(false)
                        .effect((game, trigger, context) -> trigger.source(game)
                                .filter(src -> src.isInPlay() && !src.isContested())
                                .filter(src -> Objects.equals(context.subjectId(), src.controllerId()))
                                .ifPresent(src -> {
                                    src.attachedToId()
                                            .flatMap(bid -> findView(game, bid))
                                            .ifPresent(bearer -> {
                                                int cap = capacityOf(bearer);
                                                if (cap > bearer.optionalInteger(Attributes.BLOOD, 0)) {
                                                    bearer.set(Attributes.BLOOD, cap);
                                                }
                                            });
                                    StandardGameActions.burnPermanentToAshHeap(game, src);
                                })));
    }

    /**
     * Builds {@code Condemn the Sins of the Father} ({@code 100396}): 1 blood, +1 stealth;
     * {@code [qui]} D choose a clan, lock all younger vampires of that clan; {@code [QUI]} as
     * above and each burns 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder condemnTheSinsOfTheFather(String id) {
        return actionCard(id, "Condemn the Sins of the Father", "qui", null, 1, 0, false)
                .gameAction(condemnSinsAction(false))
                .gameAction(condemnSinsAction(true));
    }

    private static GameActionDefinitionBuilder condemnSinsAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> {
                            String clan = action.optionalString(Attributes.CLAN).orElse(null);
                            int actorCap = action.actingMinion().map(EquipmentActionWave14Factories::capacityOf).orElse(0);
                            if (clan == null || clan.isBlank()) {
                                return;
                            }
                            game.views()
                                    .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                            && hasClan(clan).test(game, v)
                                            && capacityOf(v) < actorCap)
                                    .toList()
                                    .forEach(v -> {
                                        v.set(Attributes.LOCKED, true);
                                        if (superior && v.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(v, 1);
                                        }
                                    });
                        }))
                .argument(PoliticalReferendumActions.clanArgument(Attributes.CLAN))
                .assignable(superior ? vampireWithSuperior("qui") : vampireWith("qui"))
                .usable(readyWithBlood(1));
    }

    /**
     * Builds {@code Distraction} ({@code 100560}): 1 blood, +1 stealth; {@code [cel]} draw 5 cards
     * (discard down afterward); {@code [CEL]} D lock a minion controlled by your predator or prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder distraction(String id) {
        BiPredicate<View, View> predOrPreyMinion = (actor, v) -> isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && VampireAbilityFactories.isControlledByPredatorOrPrey(actor, v);
        return actionCard(id, "Distraction", "cel", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(p -> {
                                    int draws = Math.min(5, p.library().size());
                                    if (draws > 0) {
                                        net.vekn.vtes.events.GameEventHandler.enqueueLibraryDraw(game, p.id(), draws);
                                    }
                                })))
                        .assignable(vampireWith("cel"))
                        .usable(readyWithBlood(1)))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                        .argument(actorScopedMinionArgument(predOrPreyMinion))
                        .assignable(vampireWithSuperior("cel"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(predOrPreyMinion))));
    }

    /**
     * Builds {@code Engling Fury} ({@code 100643}): +1 stealth; {@code [for]} gain 2 blood;
     * {@code [spi]} gain 2 blood and unlock during next discard phase; {@code [SPI]} gain 2 blood
     * and unlock immediately.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder englingFury(String id) {
        return actionCard(id, "Engling Fury", "spi for", null, 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion()
                                        .ifPresent(a -> StandardGameActions.gainBloodCapped(a, 2))))
                        .assignable(vampireWith("for"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(a -> {
                                    StandardGameActions.gainBloodCapped(a, 2);
                                    a.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                                })))
                        .assignable(vampireWith("spi"))
                        .usable(isReadyAndUnlocked()))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(a -> {
                                    StandardGameActions.gainBloodCapped(a, 2);
                                    a.set(Attributes.LOCKED, false);
                                })))
                        .assignable(vampireWithSuperior("spi"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Esbat} ({@code 100660}): +1 stealth, requires Sabbat vampire; move 2 blood from
     * the blood bank to an unlocked Sabbat vampire, or move 1 blood to each of two unlocked Sabbat
     * vampires.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder esbat(String id) {
        BiPredicate<Game, View> unlockedSabbat = allOf(isVampire(), isReady(), isUnlocked(), hasSect(Sect.SABBAT));
        return CardBuilder.create(id)
                .name("Esbat")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    List<UUID> targets = parseUuidCsv(action.optionalString(Attributes.TARGET_MINIONS).orElse(""));
                                    int each = targets.size() == 1 ? 2 : 1;
                                    for (UUID tid : targets) {
                                        findView(game, tid).ifPresent(v -> StandardGameActions.gainBloodCapped(v, each));
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINIONS)
                                .entityTypes(EntityType.CARD)
                                .selections(1, 2)
                                .candidates(av -> av.game().views()
                                        .filter(v -> unlockedSabbat.test(av.game(), v))
                                        .map(View::id)
                                        .toList())
                                .build())
                        .assignable(vampireOfSect(Sect.SABBAT))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(unlockedSabbat))));
    }

    /**
     * Builds {@code Feline Saboteur} ({@code 100718}): {@code [ani][obf]} D choose any Methuselah
     * to discard 1 card at random from hand; {@code [ANI][OBF]} as above and chosen Methuselah
     * burns top 4 cards of their library.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder felineSaboteur(String id) {
        return actionCard(id, "Feline Saboteur", "ani obf", null, 0, 0, false)
                .gameAction(felineSaboteurAction(false))
                .gameAction(felineSaboteurAction(true));
    }

    private static GameActionDefinitionBuilder felineSaboteurAction(boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_PLAYER)
                                .map(pid -> game.view().player(pid))
                                .ifPresent(target -> {
                                    List<CardView> hand = new ArrayList<>(target.hand());
                                    if (!hand.isEmpty()) {
                                        int idx = ThreadLocalRandom.current().nextInt(hand.size());
                                        hand.get(idx).moveTo(Region.ASH_HEAP);
                                    }
                                    if (superior) {
                                        List<CardView> lib = new ArrayList<>(target.library());
                                        for (int i = 0; i < 4 && i < lib.size(); i++) {
                                            lib.get(i).moveTo(Region.ASH_HEAP);
                                        }
                                    }
                                    target.reconcile();
                                })))
                .argument(anyActivePlayerArgument())
                .assignable(superior ? vampireWithAllSuperior("ani", "obf") : vampireWithAll("ani", "obf"))
                .usable(isReadyAndUnlocked());
    }

    // =========================================================================
    // Part C: Minion Actions Part 2 (16 cards)
    // =========================================================================

    /**
     * Builds {@code Fleecing the Gaje} ({@code 100746}): Ravnos; D move a retainer, an equipment,
     * or 1 blood from a younger vampire controlled by another Methuselah to this Ravnos.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder fleecingTheGaje(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId())
                && capacityOf(v) < capacityOf(actor)
                && (v.optionalInteger(Attributes.BLOOD, 0) > 0 || !stealableAttachments(v).isEmpty());
        return actionCard(id, "Fleecing the Gaje", null, "Ravnos", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    View actor = action.actingMinion().orElse(null);
                                    View target = action.targetMinion().orElse(null);
                                    String choice = action.optionalString(Attributes.OPTION).orElse("");
                                    if (actor == null || target == null) {
                                        return;
                                    }
                                    if (OPTION_BLOOD.equals(choice)) {
                                        if (target.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                            StandardGameActions.payBlood(target, 1);
                                            StandardGameActions.gainBloodCapped(actor, 1);
                                        }
                                    } else {
                                        try {
                                            UUID cardId = UUID.fromString(choice);
                                            findView(game, cardId)
                                                    .ifPresent(card -> transferEquipmentOrRetainer(game, card, actor));
                                        } catch (IllegalArgumentException ignored) {
                                            // Ignore malformed option
                                        }
                                    }
                                }))
                        .argument(actorScopedMinionArgument(targetFilter))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(av -> {
                                    List<ArgumentPromptSpec.OptionItem> items = new ArrayList<>();
                                    View target = av.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(av.game(), tid))
                                            .orElse(null);
                                    if (target == null) {
                                        return items;
                                    }
                                    if (target.optionalInteger(Attributes.BLOOD, 0) > 0) {
                                        items.add(new ArgumentPromptSpec.OptionItem(OPTION_BLOOD, "Move 1 blood"));
                                    }
                                    for (View att : stealableAttachments(target)) {
                                        String label = att.optionalCard().map(Card::name).orElse("Card");
                                        items.add(new ArgumentPromptSpec.OptionItem(att.id().toString(), "Steal " + label));
                                    }
                                    return items;
                                })
                                .build())
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(targetFilter))));
    }

    /**
     * Builds {@code Go Anarch} ({@code 100840}): +1 stealth, requires ready non-titled, non-Anarch
     * vampire; attach to acting vampire; they become Anarch and unlock.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder goAnarch(String id) {
        return CardBuilder.create(id)
                .name("Go Anarch")
                .type(ACTION_TYPE)
                .makesAnarch()
                .attributeEffect(EnumAttributeEffect.set(Attributes.SECT, Sect.ANARCH, "Anarch from Go Anarch"))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    attachPlayedActionToActor(game, action);
                                    action.actingMinion().ifPresent(actor -> actor.set(Attributes.LOCKED, false));
                                }))
                        .assignable(allOf(isVampire(), hasNotSect(Sect.ANARCH), isNonTitled()))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Haqim's Law: Leadership} ({@code 100885}): Banu Haqim, +1 stealth action.
     * Each Methuselah who controls any of the oldest ready Banu Haqim gains 2 pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder haqimsLawLeadership(String id) {
        return actionCard(id, "Haqim's Law: Leadership", null, "Banu Haqim", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    List<View> readyAssamites = game.views()
                                            .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                                    && hasClan("Banu Haqim").test(game, v))
                                            .toList();
                                    int maxCap = readyAssamites.stream()
                                            .mapToInt(EquipmentActionWave14Factories::capacityOf)
                                            .max()
                                            .orElse(-1);
                                    if (maxCap < 0) {
                                        return;
                                    }
                                    readyAssamites.stream()
                                            .filter(v -> capacityOf(v) == maxCap)
                                            .map(View::controllerId)
                                            .distinct()
                                            .forEach(pid -> gainPool(game.view().player(pid), 2));
                                }))
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Inside Dirt} ({@code 100990}): Nosferatu antitribu; D burn the Edge to burn 3
     * blood from a ready vampire controlled by another Methuselah, or burn 3 pool from your prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder insideDirt(String id) {
        return actionCard(id, "Inside Dirt", null, "Nosferatu antitribu", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> {
                                    PlayerView ctrl = action.actingPlayer().orElse(null);
                                    if (ctrl == null || !game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                        return;
                                    }
                                    game.view().clearEdge();
                                    action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .ifPresent(target -> {
                                                if (target instanceof PlayerView player) {
                                                    StandardGameActions.payPool(game, player, 3);
                                                } else {
                                                    burnUpToBlood(target, 3);
                                                }
                                            });
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.CARD, EntityType.PLAYER)
                                .candidates(av -> {
                                    List<UUID> targets = new ArrayList<>();
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    if (ctrl.prey() != null && !ctrl.prey().isOusted()) {
                                        targets.add(ctrl.prey().id());
                                    }
                                    av.game().views()
                                            .filter(v -> isVampire().test(av.game(), v) && isReady().test(av.game(), v)
                                                    && !ctrl.id().equals(v.controllerId()))
                                            .map(View::id)
                                            .forEach(targets::add);
                                    return targets;
                                })
                                .build())
                        .assignable(vampireOfClan("Nosferatu antitribu"))
                        .usable(allOf(isReadyAndUnlocked(), hasTheEdge())));
    }

    /**
     * Builds {@code Khabar: Loyalty} ({@code 101045}): Banu Haqim, +1 stealth action; add 2 blood
     * to a younger Banu Haqim in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder khabarLoyalty(String id) {
        return actionCard(id, "Khabar: Loyalty", null, "Banu Haqim", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                unc.optionalInteger(Attributes.BLOOD, 0) + 2))))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> youngerUncontrolledClanIds(av.game(), av.subject().orElse(null), "Banu Haqim"))
                                .build())
                        .assignable(vampireOfClan("Banu Haqim"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, subject) -> !youngerUncontrolledClanIds(game, subject, "Banu Haqim").isEmpty())));
    }

    /**
     * Builds {@code Kindred Intelligence} ({@code 101050}): Nosferatu, +1 stealth action; move the
     * top card from your crypt to your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder kindredIntelligence(String id) {
        return actionCard(id, "Kindred Intelligence", null, "Nosferatu", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    List<CardView> crypt = ctrl.crypt();
                                    if (!crypt.isEmpty()) {
                                        crypt.get(0).moveTo(Region.UNCONTROLLED);
                                        ctrl.reconcile();
                                    }
                                })))
                        .assignable(vampireOfClan("Nosferatu"))
                        .usable(allOf(isReadyAndUnlocked(),
                                (game, subject) -> !game.view().player(subject.controllerId()).crypt().isEmpty())));
    }

    /**
     * Builds {@code Legend of the Leopard} ({@code 101090}): Osebo, 1 blood, +1 stealth action;
     * D inflict 1 damage on a ready vampire controlled by your predator or prey, or take control
     * of an ally controlled by your predator or prey.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder legendOfTheLeopard(String id) {
        BiPredicate<View, View> targetFilter = (actor, v) -> isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && VampireAbilityFactories.isControlledByPredatorOrPrey(actor, v);
        return actionCard(id, "Legend of the Leopard", null, "Osebo", 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                                    if (isAlly().test(game, target)) {
                                        action.actingPlayer().ifPresent(ctrl ->
                                                MinionActionResolvers.transferAllyControl(game, target, ctrl));
                                    } else {
                                        inflictDamage(game, target, 1);
                                    }
                                })))
                        .argument(actorScopedMinionArgument(targetFilter))
                        .assignable(vampireOfClan("Osebo"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(targetFilter))));
    }

    /**
     * Builds {@code Little Mountain Cemetery} ({@code 101113}): Samedi, +1 stealth action; acting
     * Samedi and all younger Samedi in your uncontrolled region each gain 1 blood from the bank.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder littleMountainCemetery(String id) {
        return actionCard(id, "Little Mountain Cemetery", null, "Samedi", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> {
                                    StandardGameActions.gainBloodCapped(actor, 1);
                                    for (UUID uncId : youngerUncontrolledClanIds(game, actor, "Samedi")) {
                                        findView(game, uncId).ifPresent(unc -> unc.set(Attributes.BLOOD,
                                                unc.optionalInteger(Attributes.BLOOD, 0) + 1));
                                    }
                                })))
                        .assignable(vampireOfClan("Samedi"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Lure of the Serpent} ({@code 101134}): 1 blood; {@code [ser]} D steal a
     * retainer controlled by another vampire; {@code [SER]} D steal an ally controlled by another
     * Methuselah.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder lureOfTheSerpent(String id) {
        BiPredicate<View, View> otherVampRetainer = (actor, v) -> isRetainer(v)
                && v.attachedToId()
                        .filter(hid -> !hid.equals(actor.id()))
                        .flatMap(hid -> findView(actor.game(), hid))
                        .filter(host -> isVampire().test(actor.game(), host) && isReady().test(actor.game(), host))
                        .isPresent();
        BiPredicate<View, View> otherPlayerAlly = (actor, v) -> isAlly().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && !actor.controllerId().equals(v.controllerId());
        return actionCard(id, "Lure of the Serpent", "ser", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> action
                                        .optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(ret -> transferEquipmentOrRetainer(game, ret, actor)))))
                        .argument(actorScopedCardArgument(otherVampRetainer))
                        .assignable(vampireWith("ser"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(otherVampRetainer))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> action
                                        .targetMinion()
                                        .ifPresent(ally -> MinionActionResolvers.transferAllyControl(game, ally, ctrl)))))
                        .argument(actorScopedMinionArgument(otherPlayerAlly))
                        .assignable(vampireWithSuperior("ser"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(otherPlayerAlly))));
    }

    /**
     * Builds {@code Mesmerize} ({@code 101205}): +1 stealth; {@code [dom]} D steal equipment from
     * an ally; {@code [DOM]} D steal equipment from a younger vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder mesmerize(String id) {
        BiPredicate<View, View> equipOnAlly = (actor, v) -> isEquipment(v)
                && v.attachedToId()
                        .flatMap(hid -> findView(actor.game(), hid))
                        .filter(host -> isAlly().test(actor.game(), host) && isReady().test(actor.game(), host))
                        .isPresent();
        BiPredicate<View, View> equipOnYoungerVamp = (actor, v) -> isEquipment(v)
                && v.attachedToId()
                        .flatMap(hid -> findView(actor.game(), hid))
                        .filter(host -> isVampire().test(actor.game(), host)
                                && isReady().test(actor.game(), host)
                                && capacityOf(host) < capacityOf(actor))
                        .isPresent();
        return actionCard(id, "Mesmerize", "dom", null, 0, 0, false)
                .gameAction(stealEquipmentAction(equipOnAlly, vampireWith("dom")))
                .gameAction(stealEquipmentAction(equipOnYoungerVamp, vampireWithSuperior("dom")));
    }

    private static GameActionDefinitionBuilder stealEquipmentAction(
            BiPredicate<View, View> filter, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingMinion().ifPresent(actor -> action
                                .optionalId(Attributes.TARGET_CARD)
                                .flatMap(cid -> findView(game, cid))
                                .ifPresent(eq -> transferEquipmentOrRetainer(game, eq, actor)))))
                .argument(actorScopedCardArgument(filter))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(filter)));
    }

    /**
     * Builds {@code New Management} ({@code 101280}): do not replace until after this action; D
     * take control of a location that is free or costs 1 blood or pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder newManagement(String id) {
        BiPredicate<View, View> cheapLocation = (actor, v) -> v.isInPlay()
                && !v.isContested()
                && !actor.controllerId().equals(v.controllerId())
                && isLocationPermanent().test(actor.game(), v)
                && v.optionalCard().map(EquipmentActionWave14Factories::isFreeOrCostOne).orElse(false);
        return CardBuilder.create(id)
                .name("New Management")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .delayReplacementAfterAction()
                        .action(ActionDefinition.builder()
                                .directed(true)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> action
                                        .optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(loc -> MinionActionResolvers.transferPermanentControl(game, loc, ctrl)))))
                        .argument(actorScopedCardArgument(cheapLocation))
                        .assignable(isMinion())
                        .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(cheapLocation))));
    }

    /**
     * Builds {@code Off Kilter} ({@code 101316}): Samedi, +1 stealth action; gain 1 pool. If you
     * do not have the Edge, you get the Edge; otherwise you may burn the Edge to gain 1 additional
     * pool.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder offKilter(String id) {
        return actionCard(id, "Off Kilter", null, "Samedi", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    gainPool(ctrl, 1);
                                    game.view().setEdgeHolder(ctrl.id());
                                })))
                        .assignable(vampireOfClan("Samedi"))
                        .usable(allOf(isReadyAndUnlocked(), (g, s) -> !hasTheEdge().test(g, s))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.actingPlayer().ifPresent(ctrl -> {
                                    gainPool(ctrl, 1);
                                    if (OPTION_BURN.equals(action.optionalString(Attributes.OPTION).orElse(OPTION_KEEP))
                                            && game.view().edgeHolderId().map(ctrl.id()::equals).orElse(false)) {
                                        game.view().clearEdge();
                                        gainPool(ctrl, 1);
                                    }
                                })))
                        .argument(OptionChoiceArgument.builder(Attributes.OPTION, ArgumentPromptSpec.OptionDomain.CUSTOM)
                                .options(List.of(
                                        new ArgumentPromptSpec.OptionItem(OPTION_KEEP, "Keep the Edge"),
                                        new ArgumentPromptSpec.OptionItem(OPTION_BURN, "Burn the Edge for +1 pool")))
                                .build())
                        .assignable(vampireOfClan("Samedi"))
                        .usable(allOf(isReadyAndUnlocked(), hasTheEdge())));
    }

    /**
     * Builds {@code Panacea} ({@code 101348}): +1 stealth; {@code [aus]} burn 1 blood to unlock a
     * younger vampire; {@code [obe]} add 1 life to a damaged ally; {@code [OBE]} as {@code [obe]}
     * and unlock that ally during next discard phase.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder panacea(String id) {
        BiPredicate<View, View> lockedYoungerVamp = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && capacityOf(v) < capacityOf(actor);
        BiPredicate<Game, View> damagedAlly = EquipmentActionWave14Factories::isDamagedAlly;
        return actionCard(id, "Panacea", "obe aus", null, 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    payActionBloodCost(action, 1);
                                    action.targetMinion().ifPresent(v -> v.set(Attributes.LOCKED, false));
                                }))
                        .argument(actorScopedMinionArgument(lockedYoungerVamp))
                        .assignable(vampireWith("aus"))
                        .usable(allOf(readyWithBlood(1), existsActorScopedView(lockedYoungerVamp))))
                .gameAction(panaceaObeAction(damagedAlly, false))
                .gameAction(panaceaObeAction(damagedAlly, true));
    }

    private static GameActionDefinitionBuilder panaceaObeAction(
            BiPredicate<Game, View> damagedAlly, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(ally -> {
                            healAllyLife(ally, 1);
                            if (superior) {
                                ally.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, true);
                            }
                        })))
                .argument(inPlayMinionArgument(damagedAlly))
                .assignable(superior ? vampireWithSuperior("obe") : vampireWith("obe"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(damagedAlly)));
    }

    /**
     * Builds {@code Passion} ({@code 101356}): {@code [dem]} D lock a minion controlled by your
     * prey; {@code [DEM]} as above with {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder passion(String id) {
        BiPredicate<View, View> preyMinion = (actor, v) -> isMinion().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isControlledByPrey(actor, v);
        return actionCard(id, "Passion", "dem", null, 0, 0, false)
                .gameAction(passionAction(preyMinion, 0, vampireWith("dem")))
                .gameAction(passionAction(preyMinion, 1, vampireWithSuperior("dem")));
    }

    private static GameActionDefinitionBuilder passionAction(
            BiPredicate<View, View> preyMinion, int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion()
                                .ifPresent(t -> t.set(Attributes.LOCKED, true))))
                .argument(actorScopedMinionArgument(preyMinion))
                .assignable(assignable)
                .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(preyMinion)));
    }

    /**
     * Builds {@code Patronage} ({@code 101375}): Toreador antitribu, 1 pool, +1 stealth action;
     * unlock a younger Toreador antitribu and this acting vampire. Playable at most once per turn.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder patronage(String id) {
        BiPredicate<View, View> youngerTorAnti = (actor, v) -> isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && hasClan("Toreador antitribu").test(actor.game(), v)
                && capacityOf(v) < capacityOf(actor);
        return actionCard(id, "Patronage", null, "Toreador antitribu", 0, 1, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    action.actingPlayer().ifPresent(p -> p.markUsedThisTurn(id));
                                    action.targetMinion().ifPresent(v -> v.set(Attributes.LOCKED, false));
                                    action.actingMinion().ifPresent(a -> a.set(Attributes.LOCKED, false));
                                }))
                        .argument(actorScopedMinionArgument(youngerTorAnti))
                        .assignable(vampireOfClan("Toreador antitribu"))
                        .usable(allOf(
                                readyWithPool(1),
                                (game, subject) -> !game.view().player(subject.controllerId()).isUsedThisTurn(id),
                                existsActorScopedView(youngerTorAnti))));
    }

    /**
     * Builds {@code Patshiv} ({@code 101376}): Ravnos, +1 stealth action; each ready unlocked
     * Ravnos gains 1 blood.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder patshiv(String id) {
        return actionCard(id, "Patshiv", null, "Ravnos", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> game.views()
                                        .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                                && isUnlocked().test(game, v) && hasClan("Ravnos").test(game, v))
                                        .toList()
                                        .forEach(v -> StandardGameActions.gainBloodCapped(v, 1))))
                        .assignable(vampireOfClan("Ravnos"))
                        .usable(isReadyAndUnlocked()));
    }

    // =========================================================================
    // Part D: Minion Actions Part 3 (10 cards)
    // =========================================================================

    /**
     * Builds {@code Ritual Challenge} ({@code 101641}): Gangrel, 1 blood, +1 stealth action, max 1
     * per vampire; put on acting Gangrel for {@code +1} strength.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder ritualChallenge(String id) {
        return actionCard(id, "Ritual Challenge", null, "Gangrel", 1, 0, false)
                .attributeEffect(Attributes.STRENGTH, 1)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(EquipmentActionWave14Factories::attachPlayedActionToActor))
                        .assignable(vampireOfClan("Gangrel"))
                        .usable(allOf(readyWithBlood(1), notHasAttachedCard(id))));
    }

    /**
     * Builds {@code Summon the Abyss} ({@code 101900}): 2 blood; {@code [obt]} D each ready
     * vampire controlled by your prey burns 1 blood; {@code [OBT]} as above with {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder summonTheAbyss(String id) {
        return actionCard(id, "Summon the Abyss", "obt", null, 2, 0, false)
                .gameAction(summonTheAbyssAction(0, vampireWith("obt")))
                .gameAction(summonTheAbyssAction(1, vampireWithSuperior("obt")));
    }

    private static GameActionDefinitionBuilder summonTheAbyssAction(int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(true)
                        .resolveAction((game, action) -> action.actingPlayer()
                                .map(PlayerView::prey)
                                .filter(prey -> !prey.isOusted())
                                .ifPresent(prey -> game.views()
                                        .filter(v -> isVampire().test(game, v) && isReady().test(game, v)
                                                && prey.id().equals(v.controllerId()))
                                        .toList()
                                        .forEach(v -> burnUpToBlood(v, 1)))))
                .assignable(assignable)
                .usable(readyWithBlood(2));
    }

    /**
     * Builds {@code Tattoo Signal} ({@code 101946}): burn option, +1 stealth, requires Seraph,
     * max 1 per minion; put on acting Seraph; ready Seraph may lock this card to unlock another
     * ready Black Hand vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder tattooSignal(String id) {
        BiPredicate<View, View> otherLockedBlackHand = (actor, v) -> !v.id().equals(actor.id())
                && isVampire().test(actor.game(), v)
                && isReady().test(actor.game(), v)
                && isLocked().test(actor.game(), v)
                && isBlackHand().test(actor.game(), v);
        return CardBuilder.create(id)
                .name("Tattoo Signal")
                .type(ACTION_TYPE)
                .burnOption()
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction(EquipmentActionWave14Factories::attachPlayedActionToActor))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable(allOf(isReadyAndUnlocked(), notHasAttachedCard(id))))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":unlock")
                        .name("Tattoo Signal: Lock to Unlock Another Black Hand Vampire")
                        .use()
                        .argument(actorScopedMinionArgument(otherLockedBlackHand))
                        .assignable(allOf(isVampire(), isSeraph()))
                        .usable((game, provider, subject) -> isAttachedReadyBearer(game, provider, subject)
                                && !provider.optionalBoolean(Attributes.LOCKED, false)
                                && existsActorScopedView(otherLockedBlackHand).test(game, subject))
                        .evaluate((game, av) -> {
                            av.provider().ifPresent(card -> card.set(Attributes.LOCKED, true));
                            av.optionalId(Attributes.TARGET_MINION)
                                    .flatMap(tid -> findView(game, tid))
                                    .ifPresent(v -> v.set(Attributes.LOCKED, false));
                        }));
    }

    /**
     * Builds {@code Threading the Path of Orpheus} ({@code 101977}): Harbinger of Skulls, +1
     * stealth action; burn a card played by another Methuselah on a vampire you control, and lock
     * that vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder threadingThePathOfOrpheus(String id) {
        BiPredicate<View, View> opponentCardOnOwnVamp = (actor, card) -> card.isInPlay()
                && !card.isContested()
                && !actor.controllerId().equals(card.optionalId(Attributes.OWNER).orElse(null))
                && card.attachedToId()
                        .flatMap(hid -> findView(actor.game(), hid))
                        .filter(host -> isVampire().test(actor.game(), host)
                                && actor.controllerId().equals(host.controllerId()))
                        .isPresent();
        return actionCard(id, "Threading the Path of Orpheus", null, "Harbinger of Skulls", 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> action.optionalId(Attributes.TARGET_CARD)
                                        .flatMap(cid -> findView(game, cid))
                                        .ifPresent(card -> {
                                            Optional<View> host = card.attachedToId().flatMap(hid -> findView(game, hid));
                                            StandardGameActions.burnPermanentToAshHeap(game, card);
                                            host.ifPresent(h -> h.set(Attributes.LOCKED, true));
                                        })))
                        .argument(actorScopedCardArgument(opponentCardOnOwnVamp))
                        .assignable(vampireOfClan("Harbinger of Skulls"))
                        .usable(allOf(isReadyAndUnlocked(), existsActorScopedView(opponentCardOnOwnVamp))));
    }

    /**
     * Builds {@code Thrones Crumble} ({@code 101981}): {@code [ser]} D burn 2 blood from a ready
     * titled vampire; {@code [SER]} as above and lock the target vampire.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder thronesCrumble(String id) {
        BiPredicate<Game, View> readyTitled = allOf(isVampire(), isReady(), isTitled());
        return actionCard(id, "Thrones Crumble", "ser", null, 0, 0, false)
                .gameAction(thronesCrumbleAction(readyTitled, false))
                .gameAction(thronesCrumbleAction(readyTitled, true));
    }

    private static GameActionDefinitionBuilder thronesCrumbleAction(
            BiPredicate<Game, View> readyTitled, boolean superior) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .directed(true)
                        .resolveAction((game, action) -> action.targetMinion().ifPresent(target -> {
                            burnUpToBlood(target, 2);
                            if (superior) {
                                target.set(Attributes.LOCKED, true);
                            }
                        })))
                .argument(inPlayMinionArgument(readyTitled))
                .assignable(superior ? vampireWithSuperior("ser") : vampireWith("ser"))
                .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyTitled)));
    }

    /**
     * Builds {@code The Trick of the Danya} ({@code 102024}): 1 blood, +1 stealth; {@code [chi]}
     * move 1 blood from an uncontrolled minion in your prey's uncontrolled region to your pool or
     * to a vampire in your uncontrolled region.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder theTrickOfTheDanya(String id) {
        return actionCard(id, "The Trick of the Danya", "chi", null, 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> {
                                    View source = action.optionalId(Attributes.TARGET_CARD)
                                            .flatMap(cid -> findView(game, cid))
                                            .orElse(null);
                                    View dest = action.optionalId(Attributes.TARGET_MINION)
                                            .flatMap(tid -> findView(game, tid))
                                            .orElse(null);
                                    if (source == null || dest == null || source.optionalInteger(Attributes.BLOOD, 0) < 1) {
                                        return;
                                    }
                                    source.set(Attributes.BLOOD, source.optionalInteger(Attributes.BLOOD, 0) - 1);
                                    if (dest instanceof PlayerView player) {
                                        gainPool(player, 1);
                                    } else {
                                        dest.set(Attributes.BLOOD, dest.optionalInteger(Attributes.BLOOD, 0) + 1);
                                    }
                                }))
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                                .entityTypes(EntityType.CARD)
                                .candidates(av -> preyUncontrolledWithBloodIds(av.game(), av.controllerId()))
                                .build())
                        .argument(EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                                .entityTypes(EntityType.PLAYER, EntityType.CARD)
                                .candidates(av -> {
                                    List<UUID> dests = new ArrayList<>();
                                    PlayerView ctrl = av.game().view().player(av.controllerId());
                                    dests.add(ctrl.id());
                                    ctrl.uncontrolled().stream()
                                            .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                                            .map(View::id)
                                            .forEach(dests::add);
                                    return dests;
                                })
                                .build())
                        .assignable(vampireWith("chi"))
                        .usable(allOf(readyWithBlood(1),
                                (game, subject) -> !preyUncontrolledWithBloodIds(game, subject.controllerId()).isEmpty())));
    }

    /**
     * Builds {@code Vermin Channel} ({@code 102112}): Nosferatu antitribu, 1 blood, +3 stealth
     * D bleed action.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder verminChannel(String id) {
        return actionCard(id, "Vermin Channel", null, "Nosferatu antitribu", 1, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .bleed()
                                .baseStealth(3)
                                .directed(true)
                                .resolveAction(StandardGameActions::resolveBleedAction))
                        .assignable(vampireOfClan("Nosferatu antitribu"))
                        .usable(readyWithBlood(1)));
    }

    /**
     * Builds {@code Wave of Insanity} ({@code 102160}): +1 stealth; {@code [dem]} D lock an ally;
     * {@code [DEM]} lock all allies.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder waveOfInsanity(String id) {
        BiPredicate<Game, View> readyAlly = allOf(isAlly(), isReady());
        return actionCard(id, "Wave of Insanity", "dem", null, 0, 0, false)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(true)
                                .resolveAction((game, action) -> action.targetMinion()
                                        .ifPresent(a -> a.set(Attributes.LOCKED, true))))
                        .argument(inPlayMinionArgument(readyAlly))
                        .assignable(vampireWith("dem"))
                        .usable(allOf(isReadyAndUnlocked(), existsViewMatching(readyAlly))))
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(1)
                                .directed(false)
                                .resolveAction((game, action) -> game.views()
                                        .filter(v -> readyAlly.test(game, v))
                                        .toList()
                                        .forEach(a -> a.set(Attributes.LOCKED, true))))
                        .assignable(vampireWithSuperior("dem"))
                        .usable(isReadyAndUnlocked()));
    }

    /**
     * Builds {@code Whispers from the Dead} ({@code 102175}): 1 blood; {@code [nec]} move a library
     * card from your ash heap to your hand; {@code [NEC]} as above with {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder whispersFromTheDead(String id) {
        return actionCard(id, "Whispers from the Dead", "nec", null, 1, 0, false)
                .gameAction(whispersAction(0, vampireWith("nec")))
                .gameAction(whispersAction(1, vampireWithSuperior("nec")));
    }

    private static GameActionDefinitionBuilder whispersAction(int stealth, BiPredicate<Game, View> assignable) {
        return GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(stealth)
                        .directed(false)
                        .resolveAction(EquipmentActionWave14Factories::retrieveAshHeapLibraryCard))
                .argument(EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                        .entityTypes(EntityType.CARD)
                        .candidates(av -> ashHeapLibraryCardIds(av.game(), av.controllerId()))
                        .build())
                .assignable(assignable)
                .usable(allOf(readyWithBlood(1),
                        (game, subject) -> !ashHeapLibraryCardIds(game, subject.controllerId()).isEmpty()));
    }

    /**
     * Builds {@code Zip Line} ({@code 102209}): +2 stealth action; attach to acting minion; this
     * minion may burn this card to get {@code +1} stealth.
     *
     * @param id KRCG card identifier
     * @return configured {@link CardBuilder}
     */
    public static CardBuilder zipLine(String id) {
        return CardBuilder.create(id)
                .name("Zip Line")
                .type(ACTION_TYPE)
                .gameAction(GameActionDefinitionBuilder.create()
                        .action(ActionDefinition.builder()
                                .baseStealth(2)
                                .directed(false)
                                .resolveAction(EquipmentActionWave14Factories::attachPlayedActionToActor))
                        .assignable(isMinion())
                        .usable(isReadyAndUnlocked()))
                .providedGameAction(GameActionDefinitionBuilder.create(id + ":stealth")
                        .name("Zip Line: Burn for +1 Stealth")
                        .modifier(ActionEffectDefinition.modifier()
                                .attributeEffect(NumericAttributeEffect.delta(
                                        Attributes.STEALTH, 1, "Zip Line: +1 stealth")))
                        .assignable(isMinion())
                        .usable((game, provider, subject) -> isAttachedReadyBearer(game, provider, subject)
                                && game.view().currentAction()
                                        .filter(a -> subject.id().equals(a.actingMinionId()))
                                        .isPresent())
                        .evaluate((game, av) -> av.provider()
                                .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card))));
    }

    // =========================================================================
    // Shared Helpers
    // =========================================================================

    private static CardBuilder baseEquipBuilder(
            String id,
            String name,
            int poolCost,
            int bloodCost,
            boolean unique,
            boolean location,
            boolean burnOption,
            String clan,
            BiPredicate<Game, View> assignable,
            BiConsumer<Game, ActionView> afterEquip) {
        CardBuilder builder = CardBuilder.create(id)
                .name(name)
                .type(EQUIPMENT_TYPE);
        if (poolCost > 0) {
            builder.poolCost(poolCost);
        }
        if (bloodCost > 0) {
            builder.bloodCost(bloodCost);
        }
        if (unique) {
            builder.unique();
        }
        if (location) {
            builder.location();
        }
        if (burnOption) {
            builder.burnOption();
        }
        if (clan != null && !clan.isBlank()) {
            builder.clan(clan);
        }
        BiPredicate<Game, View> usable;
        if (poolCost > 0 && bloodCost > 0) {
            usable = allOf(readyWithPool(poolCost), readyWithBlood(bloodCost));
        } else if (poolCost > 0) {
            usable = readyWithPool(poolCost);
        } else if (bloodCost > 0) {
            usable = readyWithBlood(bloodCost);
        } else {
            usable = isReadyAndUnlocked();
        }
        return builder.gameAction(GameActionDefinitionBuilder.create()
                .action(ActionDefinition.builder()
                        .baseStealth(1)
                        .directed(false)
                        .resolveAction((game, action) -> {
                            StandardGameActions.resolveEquipOrEmployAction(game, action, bloodCost, poolCost, 0, null);
                            if (afterEquip != null) {
                                afterEquip.accept(game, action);
                            }
                        }))
                .assignable(assignable)
                .usable(usable));
    }

    private static CardBuilder actionCard(
            String id,
            String name,
            String disciplines,
            String clan,
            int bloodCost,
            int poolCost,
            boolean burnOption) {
        CardBuilder builder = CardBuilder.create(id)
                .name(name)
                .type(ACTION_TYPE);
        if (disciplines != null && !disciplines.isBlank()) {
            builder.disciplines(disciplines);
        }
        if (clan != null && !clan.isBlank()) {
            builder.clan(clan);
        }
        if (bloodCost > 0) {
            builder.bloodCost(bloodCost);
        }
        if (poolCost > 0) {
            builder.poolCost(poolCost);
        }
        if (burnOption) {
            builder.burnOption();
        }
        return builder;
    }

    private static boolean isAttachedReadyBearer(Game game, View provider, View subject) {
        return game != null
                && provider != null && provider.isInPlay() && !provider.isContested()
                && subject != null && isReady().test(game, subject)
                && provider.attachedToId().map(subject.id()::equals).orElse(false);
    }

    private static boolean isAttachedReadyUnlockedBearer(Game game, View provider, View subject) {
        return isAttachedReadyBearer(game, provider, subject) && isUnlocked().test(game, subject);
    }

    private static void attachPlayedActionToActor(Game game, ActionView action) {
        Optional<View> sourceOpt = action.sourceCard();
        Optional<View> actorOpt = action.actingMinion();
        if (sourceOpt.isEmpty() || actorOpt.isEmpty()) {
            return;
        }
        View card = sourceOpt.get();
        View actor = actorOpt.get();
        card.moveTo(Region.IN_PLAY);
        actor.attachView(card);
        game.checkContest(card);
        action.actingPlayer().ifPresent(PlayerView::reconcile);
    }

    private static void transferEquipmentOrRetainer(Game game, View card, View newHost) {
        UUID oldCtrlId = card.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID newCtrlId = newHost.controllerId();
        card.optionalId(Attributes.ATTACHED_TO)
                .flatMap(hid -> findView(game, hid))
                .ifPresent(oldHost -> oldHost.detachView(card));
        card.set(Attributes.CONTROLLER, newCtrlId);
        card.moveTo(Region.IN_PLAY);
        newHost.attachView(card);
        game.checkContest(card);
        if (oldCtrlId != null) {
            game.view().player(oldCtrlId).reconcile();
        }
        if (!Objects.equals(oldCtrlId, newCtrlId)) {
            game.view().player(newCtrlId).reconcile();
        }
    }

    private static List<View> stealableAttachments(View host) {
        return host.attachedViews().stream()
                .filter(a -> a.isInPlay() && !a.isContested() && (isEquipment(a) || isRetainer(a)))
                .toList();
    }

    private static boolean isEquipment(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> EQUIPMENT_TYPE.equalsIgnoreCase(c.get(Card.TYPE))
                        && !Boolean.parseBoolean(c.get(Card.LOCATION))).orElse(false);
    }

    private static boolean isRetainer(View v) {
        return v != null && v.isInPlay() && !v.isContested()
                && v.optionalCard().map(c -> RETAINER_TYPE.equalsIgnoreCase(c.get(Card.TYPE))).orElse(false);
    }

    private static boolean isFreeOrCostOne(Card card) {
        String rawBlood = card.get(Card.BLOOD_COST);
        String rawPool = card.get(Card.POOL_COST);
        if ("X".equalsIgnoreCase(rawBlood) || "X".equalsIgnoreCase(rawPool)) {
            return false;
        }
        int blood = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        int pool = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        return blood + pool <= 1;
    }

    private static int capacityOf(View v) {
        return v != null ? v.integerValue(Attributes.CAPACITY, 0).value() : 0;
    }

    private static void gainPool(PlayerView player, int amount) {
        if (player != null && amount > 0) {
            player.set(Attributes.POOL, player.pool() + amount);
        }
    }

    private static void payActionBloodCost(ActionView action, int cost) {
        if (cost > 0) {
            action.actingMinion().ifPresent(actor -> StandardGameActions.payBlood(actor, cost));
        }
    }

    private static void burnUpToBlood(View vampire, int amount) {
        int available = vampire.optionalInteger(Attributes.BLOOD, 0);
        int burn = Math.min(amount, available);
        if (burn > 0) {
            StandardGameActions.payBlood(vampire, burn);
        }
    }

    private static void inflictDamage(Game game, View target, int amount) {
        int blood = target.optionalInteger(Attributes.BLOOD, 0);
        if (blood >= amount) {
            StandardGameActions.payBlood(target, amount);
        } else {
            target.set(Attributes.BLOOD, 0);
            game.queue().push(Events.changeMinionRegion(
                    target.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        }
    }

    private static boolean isDamagedAlly(Game game, View v) {
        if (v == null || !isAlly().test(game, v) || !isReady().test(game, v)) {
            return false;
        }
        int starting = parseStartingLife(v);
        return v.optionalInteger(Attributes.LIFE, 0) < starting;
    }

    private static void healAllyLife(View ally, int amount) {
        int starting = parseStartingLife(ally);
        int current = ally.optionalInteger(Attributes.LIFE, 0);
        if (starting > current) {
            ally.set(Attributes.LIFE, Math.min(starting, current + amount));
        }
    }

    private static int parseStartingLife(View ally) {
        return ally.optionalCard()
                .map(c -> c.get(Card.LIFE))
                .map(s -> {
                    try {
                        return Integer.parseInt(s);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                })
                .orElse(0);
    }

    private static boolean isControlledByPrey(View actor, View target) {
        PlayerView ctrl = actor.game().view().player(actor.controllerId());
        PlayerView prey = ctrl.prey();
        return prey != null && !prey.isOusted() && prey.id().equals(target.controllerId());
    }

    private static BiPredicate<Game, View> hasTheEdge() {
        return (game, subject) -> game != null && subject != null
                && game.view().edgeHolderId().map(subject.controllerId()::equals).orElse(false);
    }

    private static Optional<View> findView(Game game, UUID id) {
        if (game == null || id == null || !game.hasView(id)) {
            return Optional.empty();
        }
        return Optional.of(game.getView(id));
    }

    private static List<UUID> ashHeapVampireIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .map(View::id)
                .toList();
    }

    private static List<UUID> ashHeapLibraryCardIds(Game game, UUID playerId) {
        return game.view().player(playerId).ashHeap().stream()
                .filter(c -> c.optionalCard().map(card -> !card.isVampire()).orElse(false))
                .map(View::id)
                .toList();
    }

    private static void retrieveAshHeapLibraryCard(Game game, ActionView action) {
        action.optionalId(Attributes.TARGET_CARD)
                .flatMap(cid -> findView(game, cid))
                .ifPresent(card -> {
                    card.moveTo(Region.HAND);
                    action.actingPlayer().ifPresent(PlayerView::reconcile);
                });
    }

    private static List<UUID> youngerUncontrolledClanIds(Game game, View actor, String clan) {
        if (game == null || actor == null) {
            return List.of();
        }
        int actorCap = capacityOf(actor);
        return game.view().player(actor.controllerId()).uncontrolled().stream()
                .filter(c -> c.optionalCard().map(Card::isVampire).orElse(false))
                .filter(c -> hasClan(clan).test(game, c))
                .filter(c -> capacityOf(c) < actorCap)
                .map(View::id)
                .toList();
    }

    private static List<UUID> preyUncontrolledWithBloodIds(Game game, UUID controllerId) {
        PlayerView prey = game.view().player(controllerId).prey();
        if (prey == null || prey.isOusted()) {
            return List.of();
        }
        return prey.uncontrolled().stream()
                .filter(c -> c.optionalInteger(Attributes.BLOOD, 0) >= 1)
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
                    // Skip invalid token
                }
            }
        }
        return result;
    }

    private static EntityChoiceArgument inPlayMinionArgument(BiPredicate<Game, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(av -> av.game().views()
                        .filter(v -> filter.test(av.game(), v))
                        .map(View::id)
                        .toList())
                .build();
    }

    private static EntityChoiceArgument actorScopedMinionArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_MINION)
                .entityTypes(EntityType.CARD)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument actorScopedCardArgument(BiPredicate<View, View> filter) {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .entityTypes(EntityType.CARD)
                .candidates(av -> {
                    View actor = av.subject().orElse(null);
                    if (actor == null) {
                        return List.of();
                    }
                    return av.game().views()
                            .filter(v -> filter.test(actor, v))
                            .map(View::id)
                            .toList();
                })
                .build();
    }

    private static EntityChoiceArgument anyActivePlayerArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_PLAYER)
                .entityTypes(EntityType.PLAYER)
                .candidates(av -> av.game().view().players().stream()
                        .filter(p -> !p.isOusted())
                        .map(View::id)
                        .toList())
                .build();
    }

    private static BiPredicate<Game, View> existsActorScopedView(BiPredicate<View, View> filter) {
        return (game, actor) -> game != null && actor != null
                && game.views().anyMatch(v -> filter.test(actor, v));
    }

    private static AttributeEffect booleanTrueEffect(String attributeName, String description) {
        return new AttributeEffect() {
            @Override
            public String attribute() {
                return attributeName;
            }

            @Override
            public Value<String> alter(Value<String> current) {
                return current != null ? current.alter(Boolean.TRUE.toString(), description)
                        : Value.of(Boolean.TRUE.toString(), description);
            }
        };
    }
}
