package net.vekn.vtes.cards.library.combat;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Clan;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.cards.library.LibraryCombatHelpers;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.CostModifier.CostContext;
import net.vekn.vtes.effects.arguments.EntityChoiceArgument;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.combat.StrikeDefinition;
import net.vekn.vtes.effects.combat.WeaponDefinition;
import net.vekn.vtes.effects.standard.CombatContinuationActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static net.vekn.vtes.cards.CardRequirements.isAlly;
import static net.vekn.vtes.cards.CardRequirements.isImbued;
import static net.vekn.vtes.cards.CardRequirements.isReady;
import static net.vekn.vtes.cards.CardRequirements.isVampire;

/**
 * Helper implementations for complex cards in Combat Shard 2 ({@link CombatCardsCtoE}).
 */
public final class CombatShard2StubHelpers {

    private static final String EQUIPMENT_TYPE = "Equipment";

    private CombatShard2StubHelpers() {
    }

    /**
     * Returns {@code true} if {@code cv} is backed by a card with the {@code Animal} subtype
     * (used by {@code Call the Wild Hunt} {@code 100282}).
     *
     * @param cv hand card view to inspect
     * @return {@code true} when {@code cv} is an Animal card
     */
    public static boolean isAnimalCard(CardView cv) {
        return cv != null && cv.optionalCard().map(c -> c.hasSubtype("Animal")).orElse(false);
    }

    /**
     * Builds the animal-card hand selection argument for {@code Call the Wild Hunt [ANI][PRO]}
     * ({@code 100282}) with dynamic upper bound equal to the controller's current hand size.
     *
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument callTheWildHuntAnimalArgument() {
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description("Choose animal cards from your hand to burn (optional)")
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .minSelections(av -> 0)
                .maxSelections(av -> av.game().view().player(av.controllerId()).hand().size())
                .candidates(av -> av.game().view().player(av.controllerId()).hand().stream()
                        .filter(CombatShard2StubHelpers::isAnimalCard)
                        .map(View::id)
                        .toList())
                .build();
    }

    /**
     * Resolves {@code Call the Wild Hunt [ANI][PRO]} ({@code 100282}) during initial normal strike
     * resolution of the attached round: burns the selected Animal cards from hand, replaces them
     * via the standard draw-to-hand-size queue, and inflicts {@code X} ranged environmental damage.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached combat effect view
     * @param cardId KRCG card ID ({@code "100282"})
     */
    public static void resolveCallTheWildHuntStrike(
            Game game, CombatView combat, CombatEffectView eff, String cardId) {
        if (eff.optionalInteger(Attributes.COUNTERS, 0) <= 0) {
            return;
        }
        if (eff.optionalInteger(Attributes.COMBAT_ROUND, -1) != combat.round()) {
            eff.set(Attributes.COUNTERS, 0);
            return;
        }
        eff.set(Attributes.COUNTERS, 0);
        UUID sid = eff.subjectId().orElse(null);
        if (sid == null || !game.hasView(sid)) {
            return;
        }
        View subject = game.getView(sid);
        PlayerView ctrl = game.view().player(subject.controllerId());
        List<CardView> toBurn = new ArrayList<>();
        String raw = eff.optionalString(Attributes.TARGET_CARD).orElse("");
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                UUID cid = UUID.fromString(trimmed);
                LibraryCardSupport.findView(game, cid)
                        .filter(CardView.class::isInstance)
                        .map(CardView.class::cast)
                        .filter(cv -> cv.region() == Region.HAND && isAnimalCard(cv))
                        .ifPresent(toBurn::add);
            } catch (IllegalArgumentException ignored) {
                // Ignore non-UUID tokens
            }
        }
        int burned = discardAndReplaceHandCards(game, ctrl, toBurn);
        if (burned > 0) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(combat.opposingMinionId(sid))
                    .sourceKind(DamageSourceKind.CARD)
                    .sourceEntityId(sid)
                    .sourceCardId(cardId)
                    .damageType(DamageType.NORMAL)
                    .initialAmount(burned)
                    .build());
        }
    }

    /**
     * Moves each card in {@code cardsToDiscard} from {@link Region#HAND} to {@link Region#ASH_HEAP},
     * updates Ash Heap and remaining Hand indices, reconciles {@code player}, and enqueues
     * replacement draws via {@link GameEventHandler#enqueueDrawToHandSize(Game, UUID)}.
     *
     * @param game           the current game instance
     * @param player         the player whose hand cards are being discarded/burned
     * @param cardsToDiscard hand cards to move to the Ash Heap
     * @return number of cards actually moved from hand to Ash Heap
     */
    public static int discardAndReplaceHandCards(Game game, PlayerView player, List<CardView> cardsToDiscard) {
        if (game == null || player == null || cardsToDiscard == null || cardsToDiscard.isEmpty()) {
            return 0;
        }
        int ashIndex = player.ashHeap().size();
        int moved = 0;
        for (CardView cv : cardsToDiscard) {
            if (cv != null && cv.region() == Region.HAND) {
                cv.set(Attributes.INDEX, ashIndex++);
                cv.moveTo(Region.ASH_HEAP);
                moved++;
            }
        }
        if (moved > 0) {
            player.reconcile();
            List<CardView> remainingHand = player.hand();
            for (int i = 0; i < remainingHand.size(); i++) {
                remainingHand.get(i).set(Attributes.INDEX, i);
            }
            player.reconcile();
            GameEventHandler.enqueueDrawToHandSize(game, player.id());
        }
        return moved;
    }

    /**
     * Attaches {@code Caseless Rounds} ({@code 100304}) to the currently declared gun strike:
     * marks the gun as having used ammo this combat, stores the gun UUID on {@code eff}, and grants
     * the gun-restricted optional limited additional strike for this round when eligible.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Caseless Rounds} effect view
     * @param cardId KRCG card ID ({@code "100304"})
     */
    public static void attachCaselessRounds(Game game, CombatView combat, CombatEffectView eff, String cardId) {
        eff.subjectId().ifPresent(sid -> CombatCardHelpers.findSubjectGun(game, combat, sid).ifPresent(gun -> {
            combat.markCombatUsedAction("ammo:" + gun.id());
            eff.set(Attributes.TARGET_CARD, gun.id());
            grantCaselessRoundsAdditionalStrike(combat, sid, gun.id(), cardId);
        }));
    }

    /**
     * Grants {@code Caseless Rounds}' ({@code 100304}) once-per-round gun-restricted limited
     * additional strike when {@code sid} has declared a strike with the ammo-loaded gun.
     *
     * @param combat the active combat view
     * @param eff    the attached {@code Caseless Rounds} effect view
     * @param cardId KRCG card ID ({@code "100304"})
     */
    public static void applyCaselessRoundsOnStrike(CombatView combat, CombatEffectView eff, String cardId) {
        eff.subjectId().ifPresent(sid -> {
            UUID gunId = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
            boolean usedGun = gunId != null && combat.declaredStrike(sid)
                    .filter(ds -> ds.kind() == StrikeKind.WEAPON_STRIKE)
                    .flatMap(DeclaredStrike::optionalWeaponCardId)
                    .map(gunId::equals)
                    .orElse(false);
            if (usedGun) {
                grantCaselessRoundsAdditionalStrike(combat, sid, gunId, cardId);
            }
        });
    }

    private static void grantCaselessRoundsAdditionalStrike(
            CombatView combat, UUID sid, UUID gunId, String cardId) {
        if (!combat.hasRoundUsedAction(sid + ":" + cardId)
                && combat.canGainLimitedAdditionalStrike(sid)) {
            combat.addLimitedAdditionalStrike(sid);
            combat.set(combat.isActingMinion(sid)
                    ? Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON
                    : Attributes.DEFENDING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON, gunId);
            combat.markRoundUsedAction(sid + ":" + cardId);
        }
    }

    /**
     * Checks whether {@code subject} can pay to burn an attached {@code Chave de Braço}
     * ({@code 102373}) card (2 blood for vampires/mortal-ally tricks, 1 life for allies/Imbued).
     *
     * @param game     the current game instance
     * @param provider the in-play {@code Chave de Braço} card view
     * @param subject  the attached host minion view
     * @return {@code true} when the ability is usable
     */
    public static boolean canPayChaveDeBracoBurnSelf(Game game, View provider, View subject) {
        if (game == null || provider == null || subject == null
                || !provider.isInPlay()
                || provider.isContested()
                || !isReady().test(game, subject)
                || !Objects.equals(provider.attachedToId().orElse(null), subject.id())) {
            return false;
        }
        boolean usesLife = (isAlly().test(game, subject) || isImbued().test(game, subject))
                && !subject.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
        return usesLife
                ? subject.optionalInteger(Attributes.LIFE, 0) >= 1
                : subject.optionalInteger(Attributes.BLOOD, 0) >= 2;
    }

    /**
     * Resolves {@code Chave de Braço}'s ({@code 102373}) burn-self ability: deducts 2 blood or
     * 1 life, burns a 0-life ally or incapacitates a 0-life Imbued, and burns {@code Chave de Braço}.
     *
     * @param game the current game instance
     * @param av   the resolving {@link GameActionView}
     */
    public static void resolveChaveDeBracoBurnSelf(Game game, GameActionView av) {
        av.subject().ifPresent(host -> {
            boolean isMortalTrick = host.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
            boolean hostIsImbued = isImbued().test(game, host);
            boolean hostIsAlly = isAlly().test(game, host);
            if ((hostIsAlly || hostIsImbued) && !isMortalTrick) {
                int nextLife = Math.max(0, host.optionalInteger(Attributes.LIFE, 1) - 1);
                host.set(Attributes.LIFE, nextLife);
                if (nextLife <= 0) {
                    if (hostIsImbued) {
                        host.moveTo(Region.INCAPACITATED);
                        host.set(Attributes.LOCKED, true);
                    } else {
                        StandardGameActions.burnPermanentToAshHeap(game, host);
                    }
                }
            } else if (isMortalTrick) {
                int nextBlood = Math.max(0, host.optionalInteger(Attributes.BLOOD, 2) - 2);
                host.set(Attributes.BLOOD, nextBlood);
                if (nextBlood <= 0) {
                    StandardGameActions.burnPermanentToAshHeap(game, host);
                }
            } else {
                StandardGameActions.payBlood(host, 2);
            }
            av.provider()
                    .filter(View::isInPlay)
                    .ifPresent(p -> StandardGameActions.burnPermanentToAshHeap(game, p));
            game.reconcile();
        });
    }

    /**
     * Lists eligible Equipment weapon cards in {@code subject}'s controller's hand for
     * {@code Concealed Weapon} ({@code 100392}, {@code concealedRestrictions == true}) or
     * {@code Disguised Weapon} ({@code 100555}, {@code concealedRestrictions == false}).
     * Enforces equipment prohibitions, card requirements ({@code [LSJ 20100725]}), uniqueness rules
     * ({@code [LSJ 19980319]}), non-action {@link CardCostCalculator} effective cost
     * ({@code [ANK 20230824]}, {@code [RTR 20070707]}), and Concealed Weapon's cost/damage limits.
     *
     * @param game                  the current game instance
     * @param subject               the equipping minion view
     * @param concealedRestrictions {@code true} for {@code Concealed Weapon}, {@code false} for {@code Disguised Weapon}
     * @return list of eligible weapon {@link CardView}s in hand
     */
    public static List<CardView> eligibleHandWeaponsForEquip(
            Game game, View subject, boolean concealedRestrictions) {
        if (game == null || subject == null || cannotHaveEquipment(subject)) {
            return List.of();
        }
        PlayerView controller = game.view().player(subject.controllerId());
        if (controller == null) {
            return List.of();
        }
        return controller.hand().stream()
                .filter(cv -> isEligibleHandWeaponForEquip(game, subject, controller, cv, concealedRestrictions))
                .toList();
    }

    private static boolean cannotHaveEquipment(View minion) {
        return minion.booleanValue(Attributes.CANNOT_HAVE_EQUIPMENT_OR_RETAINERS, false).value()
                || minion.booleanValue(Attributes.CANNOT_HAVE_OR_USE_EQUIPMENT, false).value();
    }

    private static boolean isEligibleHandWeaponForEquip(
            Game game, View subject, PlayerView controller, CardView cardView, boolean concealedRestrictions) {
        Card card = cardView.optionalCard().orElse(null);
        if (card == null || !EQUIPMENT_TYPE.equals(card.get(Card.TYPE))) {
            return false;
        }
        WeaponDefinition wd = card.weaponDefinition().orElse(null);
        if (wd == null) {
            return false;
        }
        if (card.isUnique()) {
            if (concealedRestrictions) {
                return false;
            }
            boolean alreadyControlledBySelf = game.views()
                    .anyMatch(v -> v.isInPlay()
                            && card.id().equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && Objects.equals(v.optionalId(Attributes.CONTROLLER).orElse(null), controller.id()));
            if (alreadyControlledBySelf) {
                return false;
            }
        }
        if (card.gameActions(game).noneMatch(ga -> ga.isAssignable(game, subject))) {
            return false;
        }
        CardCostCalculator.EffectiveCost effective = nonActionEquipCost(game, subject, controller, card, cardView);
        if (controller.pool() < effective.poolCost()
                || subject.optionalInteger(Attributes.BLOOD, 0) < effective.bloodCost()) {
            return false;
        }
        if (concealedRestrictions) {
            if (effective.poolCost() >= 3) {
                return false;
            }
            StrikeDefinition sd = wd.strike();
            if (sd.damageType().map(dt -> dt == DamageType.AGGRAVATED).orElse(false)) {
                return false;
            }
            if (sd.fixedDamage().orElse(0) >= 4 || sd.bonusDamage().orElse(0) >= 4) {
                return false;
            }
        }
        return true;
    }

    private static CardCostCalculator.EffectiveCost nonActionEquipCost(
            Game game, View subject, PlayerView controller, Card card, View cardView) {
        int poolCost = CardCostCalculator.parsePrintedCost(card, Card.POOL_COST);
        int bloodCost = CardCostCalculator.parsePrintedCost(card, Card.BLOOD_COST);
        CostContext ctx = new CostContext(
                game, card, cardView, GameActionType.COMBAT, subject, controller, null,
                bloodCost, poolCost, 0, 0);
        return CardCostCalculator.effectiveCost(ctx);
    }

    /**
     * Builds the hand weapon choice argument for {@code Concealed Weapon} ({@code 100392}) or
     * {@code Disguised Weapon} ({@code 100555}).
     *
     * @param concealedRestrictions {@code true} for {@code Concealed Weapon}, {@code false} for {@code Disguised Weapon}
     * @return configured {@link EntityChoiceArgument}
     */
    public static EntityChoiceArgument handWeaponChoiceArgument(boolean concealedRestrictions) {
        String prompt = concealedRestrictions
                ? "Choose a non-unique weapon card from your hand to equip"
                : "Choose a weapon card from your hand to equip";
        return EntityChoiceArgument.builder(Attributes.TARGET_CARD)
                .description(prompt)
                .entityTypes(EntityType.CARD)
                .regions(Region.HAND)
                .candidates(av -> av.subject()
                        .map(s -> eligibleHandWeaponsForEquip(av.game(), s, concealedRestrictions).stream()
                                .map(View::id)
                                .toList())
                        .orElse(List.of()))
                .build();
    }

    /**
     * Equips the chosen weapon card from hand onto {@code eff}'s subject, paying non-action
     * {@link CardCostCalculator} costs, contesting unique cards ({@code [LSJ 19980319]}),
     * syncing provided game actions, reconciling, and enqueuing hand replacement draw.
     *
     * @param game the current game instance
     * @param eff  the attached combat effect view carrying {@link Attributes#TARGET_CARD}
     */
    public static void equipHandWeapon(Game game, CombatEffectView eff) {
        UUID sid = eff.subjectId().orElse(null);
        UUID wid = eff.optionalId(Attributes.TARGET_CARD).orElse(null);
        if (sid == null || wid == null || !game.hasView(sid)) {
            return;
        }
        View subject = game.getView(sid);
        if (cannotHaveEquipment(subject)) {
            return;
        }
        PlayerView controller = game.view().player(subject.controllerId());
        LibraryCardSupport.findView(game, wid).ifPresent(v -> {
            if (v instanceof CardView weapon && weapon.region() == Region.HAND) {
                Card card = weapon.optionalCard().orElse(null);
                if (card != null && controller != null) {
                    CardCostCalculator.EffectiveCost effective = nonActionEquipCost(
                            game, subject, controller, card, weapon);
                    if (effective.poolCost() > 0) {
                        StandardGameActions.payPool(game, controller, effective.poolCost());
                    }
                    if (effective.bloodCost() > 0) {
                        StandardGameActions.payBlood(subject, effective.bloodCost());
                    }
                }
                weapon.moveTo(Region.IN_PLAY);
                weapon.set(Attributes.CONTROLLER, subject.controllerId());
                subject.attachView(weapon);
                game.checkContest(weapon);
                weapon.syncProvidedGameActions();
                subject.reconcile();
                if (controller != null) {
                    controller.reconcile();
                    List<CardView> remainingHand = controller.hand();
                    for (int i = 0; i < remainingHand.size(); i++) {
                        remainingHand.get(i).set(Attributes.INDEX, i);
                    }
                    controller.reconcile();
                    GameEventHandler.enqueueDrawToHandSize(game, controller.id());
                }
                game.reconcile();
            }
        });
    }

    /**
     * Builds the {@link Attributes#BLOOD_TO_BURN} numeric argument for {@code Contraband [OBF]}
     * ({@code 102352}), respecting {@link LibraryCombatHelpers#contrabandEffectiveCost}, controller
     * pool floor, and vampire blood availability after paying any blood cost.
     *
     * @return configured {@link NumberRangeArgument}
     */
    public static NumberRangeArgument contrabandBloodToBurnArgument() {
        return NumberRangeArgument.builder(Attributes.BLOOD_TO_BURN)
                .description("Choose how much blood to burn toward the equipment's pool cost")
                .min(actionView -> {
                    View subject = actionView.subject().orElse(null);
                    UUID equipId = actionView.optionalId(Attributes.EQUIPMENT_CARD).orElse(null);
                    if (subject == null || equipId == null || !actionView.game().hasView(equipId)) {
                        return 0;
                    }
                    View equip = actionView.game().getView(equipId);
                    var effective = LibraryCombatHelpers.contrabandEffectiveCost(actionView.game(), subject, equip);
                    PlayerView controller = actionView.game().view().player(subject.controllerId());
                    int pool = controller != null ? controller.pool() : 0;
                    return Math.max(0, effective.poolCost() - pool);
                })
                .max(actionView -> {
                    View subject = actionView.subject().orElse(null);
                    UUID equipId = actionView.optionalId(Attributes.EQUIPMENT_CARD).orElse(null);
                    if (subject == null || equipId == null || !actionView.game().hasView(equipId)) {
                        return 0;
                    }
                    View equip = actionView.game().getView(equipId);
                    var effective = LibraryCombatHelpers.contrabandEffectiveCost(actionView.game(), subject, equip);
                    int availBlood = subject.optionalInteger(Attributes.BLOOD, 0);
                    return Math.min(effective.poolCost() / 2, Math.max(0, availBlood - effective.bloodCost()));
                })
                .unit("blood")
                .build();
    }

    /**
     * Builds the passive {@link ActionModifier} for {@code Creeping Infection [THN]} ({@code 100443})
     * granting {@code +1} bleed when the original striking vampire bleeds the attached minion's
     * controller.
     *
     * @return configured {@link ActionModifier}
     */
    public static ActionModifier creepingInfectionActionModifier() {
        return new ActionModifier() {
            @Override
            public int bleedDelta(
                    Game game, ActionView action, View source, View actingMinion, PlayerView targetPlayer) {
                if (source == null || actingMinion == null || targetPlayer == null
                        || !source.isInPlay() || source.isContested()) {
                    return 0;
                }
                if (!source.optionalId(Attributes.CREEPING_INFECTION_BLEED_ACTOR)
                        .map(actingMinion.id()::equals)
                        .orElse(false)) {
                    return 0;
                }
                View host = source.attachedTo().orElse(null);
                if (host == null || !host.isInPlay()) {
                    return 0;
                }
                return Objects.equals(host.optionalId(Attributes.CONTROLLER).orElse(null), targetPlayer.id())
                        ? 1
                        : 0;
            }
        };
    }

    /**
     * Resolves {@code Darkness Within}'s ({@code 100497}) normal-strike-resolution drain: moves
     * 1 blood or life from the opposing minion (vampire, ally, Imbued, or mortal-ally trick) onto
     * the in-play {@code Darkness Within} card.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Darkness Within} combat effect view
     */
    public static void resolveDarknessWithinDrain(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            UUID oppId = combat.opposingMinionId(sid);
            if (oppId == null || !game.hasView(oppId)) {
                return;
            }
            View opp = game.getView(oppId);
            boolean drained = false;
            boolean oppIsMortalTrick = opp.optionalBoolean(Attributes.TREATED_AS_MORTAL_ALLY, false);
            boolean oppIsImbued = isImbued().test(game, opp);
            boolean oppIsAlly = isAlly().test(game, opp);
            if (oppIsMortalTrick) {
                int cur = opp.optionalInteger(Attributes.BLOOD, 0);
                if (cur > 0) {
                    int rem = cur - 1;
                    opp.set(Attributes.BLOOD, rem);
                    drained = true;
                    if (rem <= 0) {
                        combat.recordPendingRegionChange(new PendingRegionChange(
                                opp.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
                    }
                }
            } else if (oppIsAlly || oppIsImbued) {
                int cur = opp.optionalInteger(Attributes.LIFE, 0);
                if (cur > 0) {
                    int rem = cur - 1;
                    opp.set(Attributes.LIFE, rem);
                    drained = true;
                    if (rem <= 0) {
                        Region dest = oppIsImbued ? Region.INCAPACITATED : Region.ASH_HEAP;
                        combat.recordPendingRegionChange(new PendingRegionChange(
                                opp.id(), dest, RegionChangeCause.ZERO_LIFE));
                    }
                }
            } else {
                int cur = opp.optionalInteger(Attributes.BLOOD, 0);
                if (cur > 0) {
                    StandardGameActions.payBlood(opp, 1);
                    drained = true;
                }
            }
            if (drained) {
                int next = eff.optionalInteger(Attributes.COUNTERS, 0) + 1;
                eff.set(Attributes.COUNTERS, next);
                eff.sourceCardId()
                        .filter(game::hasView)
                        .map(game::getView)
                        .filter(View::isInPlay)
                        .ifPresent(card -> card.set(Attributes.BLOOD, next));
            }
        });
    }

    /**
     * Resolves {@code Darkness Within}'s ({@code 100497}) end-of-combat transfer: moves half the
     * blood (rounded up) to the vampire (capped at capacity and guarded against being burned) and
     * burns the in-play {@code Darkness Within} card.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached {@code Darkness Within} combat effect view
     */
    public static void resolveDarknessWithinEnd(Game game, CombatView combat, CombatEffectView eff) {
        eff.subjectId().ifPresent(sid -> {
            int stored = eff.sourceCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(View::isInPlay)
                    .map(c -> c.optionalInteger(Attributes.BLOOD, eff.optionalInteger(Attributes.COUNTERS, 0)))
                    .orElse(eff.optionalInteger(Attributes.COUNTERS, 0));
            int gain = (stored + 1) / 2;
            if (gain > 0 && game.hasView(sid) && !combat.isBeingBurned(sid)) {
                View vamp = game.getView(sid);
                if (vamp.isInPlay()) {
                    StandardGameActions.gainBloodCapped(vamp, gain);
                }
            }
            eff.sourceCardId()
                    .filter(game::hasView)
                    .map(game::getView)
                    .filter(View::isInPlay)
                    .ifPresent(card -> StandardGameActions.burnPermanentToAshHeap(game, card));
        });
    }

    /**
     * Records {@code cardId} in {@code actor}'s {@link Attributes#PROHIBITED_ACTIONS_THIS_TURN}
     * comma-separated list (used by {@code Denial of Aphrodite's Favor [dom][for]} {@code 100523}).
     *
     * @param actor  the acting vampire whose action was canceled
     * @param cardId the KRCG card ID of the canceled action card
     */
    public static void recordProhibitedActionCardId(View actor, String cardId) {
        if (actor == null || cardId == null || cardId.isBlank()) {
            return;
        }
        String existing = actor.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse("");
        if (existing.isBlank()) {
            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, cardId);
        } else if (!Arrays.asList(existing.split(",")).contains(cardId)) {
            actor.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, existing + "," + cardId);
        }
    }

    /**
     * Returns {@code true} if the current {@link GameActionView} in {@code CANCEL_WINDOW} is a
     * combat strike card played from hand by the opposing combatant of {@code subject}
     * (used by {@code Evil Eye [mal]} {@code 100668}).
     *
     * @param game    the current game instance
     * @param subject the defending/reacting combatant vampire
     * @return {@code true} when the opposing combatant is playing a strike card from hand
     */
    public static boolean isOpposingCombatantPlayingStrikeCardFromHand(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        GameActionView parent = game.view().currentGameAction().orElse(null);
        if (combat == null || parent == null || !combat.isCombatant(subject.id())) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(subject.id());
        if (parent.actionType() != GameActionType.COMBAT
                || !parent.subjectId().map(oppId::equals).orElse(false)) {
            return false;
        }
        boolean fromHandCard = parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isPresent()
                || parent.provider().filter(p -> p.type() == EntityType.CARD).isPresent();
        if (!fromHandCard) {
            return false;
        }
        return parent.definition().combatEffectDefinition()
                .flatMap(CombatEffectDefinition::strikeDefinition)
                .isPresent();
    }

    /**
     * Computes the maximum optional extra blood {@code X} that {@code av}'s subject can burn
     * after paying the effective blood cost of playing {@code cardId}
     * (used by {@code Eldritch Glimmer} {@code 100624} and {@code Eruption of Vitae} {@code 100659}).
     *
     * @param game             the current game instance
     * @param av               the initializing {@link GameActionView}
     * @param cardId           KRCG card ID of the played card
     * @param printedBloodCost printed blood cost of the card
     * @param effectLevel      {@link Attributes#EFFECT_LEVEL_INFERIOR} or {@link Attributes#EFFECT_LEVEL_SUPERIOR}
     * @return maximum non-negative extra blood available to burn
     */
    public static int maxBloodBurnAfterEffectiveCost(
            Game game, GameActionView av, String cardId, int printedBloodCost, String effectLevel) {
        View subject = av.subject().orElse(null);
        if (game == null || subject == null) {
            return 0;
        }
        Card card = game.cards().byId(cardId);
        View provider = av.provider().orElse(null);
        PlayerView controller = game.view().player(subject.controllerId());
        int effectiveBloodCost = CardCostCalculator.effectiveCost(new CostContext(
                game, card, provider, GameActionType.COMBAT, subject, controller, effectLevel,
                printedBloodCost, 0, 0, 0)).bloodCost();
        return Math.max(0, subject.optionalInteger(Attributes.BLOOD, 0) - effectiveBloodCost);
    }

    /**
     * Resolves {@code Eye of Unforgiving Heaven} ({@code 100679}): registers the 2-pool burn watch,
     * inflicts 2R aggravated damage to opposing vampires/demon allies/demon retainers (when not
     * dodged) and to friendly demon retainers, and inflicts 2R damage of {@code selfDamageType}
     * (with {@link DamageSourceKind#MINION}) to the striking vampire.
     *
     * @param game           the current game instance
     * @param combat         the active combat view
     * @param striker        the striking vampire view
     * @param opposing       the opposing combatant's declared strike
     * @param cardId         KRCG card ID ({@code "100679"})
     * @param selfDamageType {@link DamageType#AGGRAVATED} at basic or {@link DamageType#NORMAL} at superior
     */
    public static void resolveEyeOfHeavenStrike(
            Game game,
            CombatView combat,
            View striker,
            DeclaredStrike opposing,
            String cardId,
            DamageType selfDamageType) {
        combat.addEyeOfHeavenBurnWatch(striker.id(), striker.controllerId());
        UUID oppId = combat.opposingMinionId(striker.id());
        View opp = game.getView(oppId);
        if (opposing.kind() != StrikeKind.DODGE) {
            if (isVampireOrDemon(game, opp)) {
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
            damageDemonRetainers(combat, opp, striker.id(), cardId);
        }
        damageDemonRetainers(combat, striker, striker.id(), cardId);
        if (isVampireOrDemon(game, striker)) {
            combat.addPendingDamagePacket(DamagePacket.builder()
                    .packetId(combat.nextDamageSequence())
                    .targetMinionId(striker.id())
                    .sourceKind(DamageSourceKind.MINION)
                    .sourceEntityId(striker.id())
                    .sourceCardId(cardId)
                    .damageType(selfDamageType)
                    .initialAmount(2)
                    .build());
        }
    }

    private static void damageDemonRetainers(CombatView combat, View host, UUID strikerId, String cardId) {
        if (host == null) {
            return;
        }
        for (View att : host.attachedViews()) {
            if (att.isInPlay() && !att.isContested()
                    && CombatCardHelpers.isRetainerView(att)
                    && CombatCardHelpers.isSubtype(att, "Demon")) {
                combat.addPendingDamagePacket(DamagePacket.builder()
                        .packetId(combat.nextDamageSequence())
                        .targetMinionId(att.id())
                        .sourceKind(DamageSourceKind.MINION)
                        .sourceEntityId(strikerId)
                        .sourceCardId(cardId)
                        .damageType(DamageType.AGGRAVATED)
                        .initialAmount(2)
                        .build());
            }
        }
    }

    private static boolean isVampireOrDemon(Game game, View v) {
        return v != null && (isVampire().test(game, v) || CombatCardHelpers.isSubtype(v, "Demon"));
    }

    /**
     * Finds eligible in-play uncontested equipment on ready Blood Brothers of the same circle
     * controlled by {@code subject}'s controller (used by {@code Clockwerx} {@code 100363}),
     * returning an empty list if {@code subject} cannot have equipment.
     *
     * @param game    the current game instance
     * @param subject the Blood Brother in combat
     * @return list of eligible equipment {@link View}s
     */
    public static List<View> sameCircleEquipments(Game game, View subject) {
        if (game == null || subject == null || cannotHaveEquipment(subject)) {
            return List.of();
        }
        return game.views()
                .filter(v -> v.isInPlay() && !v.isContested()
                        && !v.id().equals(subject.id())
                        && Objects.equals(v.controllerId(), subject.controllerId())
                        && isReady().test(game, v)
                        && net.vekn.vtes.cards.CardRequirements.hasClan(Clan.BLOOD_BROTHER)
                        .test(game, v)
                        && ActionModifier.sameBloodBrotherCircleForSanguinus(subject, v))
                .flatMap(bb -> bb.attachedViews().stream())
                .filter(eq -> eq.isInPlay() && !eq.isContested() && eq.optionalCard()
                        .map(c -> {
                            String t = c.get(Card.TYPE);
                            return t != null && t.contains(EQUIPMENT_TYPE);
                        })
                        .orElse(false))
                .toList();
    }

    /**
     * Checks whether {@code subject} is in combat and is being burned specifically by a combat
     * diablerie effect (tracked via {@link Attributes#AMARANTH_BLOOD_HUNT_VICTIM}; used by
     * {@code Crimson Fury} {@code 100447}).
     *
     * @param game    the current game instance
     * @param subject the victim vampire view
     * @return {@code true} when being burned by combat diablerie
     */
    public static boolean isBeingDiablerizedInCombat(Game game, View subject) {
        if (game == null || subject == null) {
            return false;
        }
        return game.view().currentCombat()
                .filter(c -> c.isCombatant(subject.id())
                        && c.isBeingBurned(subject.id())
                        && c.optionalId(Attributes.AMARANTH_BLOOD_HUNT_VICTIM)
                        .map(subject.id()::equals)
                        .orElse(false))
                .isPresent();
    }

    /**
     * Returns {@code true} if {@code subject}'s controller can afford to play {@code Eldritch Glimmer}
     * or {@code Eruption of Vitae} at the given range, and returns the clamped extra blood/discard
     * amount actually consumed for {@code Eruption of Vitae [QUI]} ({@code 100659}).
     *
     * @param game      the current game instance
     * @param striker   the striking vampire
     * @param requested requested X value stored on the combat effect
     * @return actual number of blood burned and hand cards randomly discarded
     */
    public static int payEruptionOfVitaeExtraCost(Game game, View striker, int requested) {
        if (game == null || striker == null || requested <= 0) {
            return 0;
        }
        PlayerView ctrl = game.view().player(striker.controllerId());
        if (ctrl == null) {
            return 0;
        }
        int availBlood = Math.max(0, striker.optionalInteger(Attributes.BLOOD, 0));
        List<CardView> hand = new ArrayList<>(ctrl.hand());
        int actualCount = Math.min(requested, Math.min(availBlood, hand.size()));
        if (actualCount <= 0) {
            return 0;
        }
        StandardGameActions.payBlood(striker, actualCount);
        List<CardView> discarded = new ArrayList<>(actualCount);
        for (int i = 0; i < actualCount; i++) {
            int idx = java.util.concurrent.ThreadLocalRandom.current().nextInt(hand.size());
            discarded.add(hand.remove(idx));
        }
        return discardAndReplaceHandCards(game, ctrl, discarded);
    }

    /**
     * Computes the {@code +1 blood} cost surcharge applied by {@code Chiram's Hold} ({@code 100343})
     * when a vampire controlled by the holder plays a copy of the combat card placed on it.
     *
     * @param cardId KRCG card identifier ({@code "100343"})
     * @param ctx    evaluated cost context
     * @return {@code CostDelta.blood(1)} when matching, otherwise {@code CostDelta.ZERO}
     */
    public static CostModifier.CostDelta chiramsHoldCostDelta(String cardId, CostContext ctx) {
        if (ctx == null || ctx.game() == null || ctx.card() == null || ctx.payingMinion() == null
                || !isVampire().test(ctx.game(), ctx.payingMinion())) {
            return CostModifier.CostDelta.ZERO;
        }
        UUID controllerId = ctx.payingMinion().optionalId(Attributes.CONTROLLER).orElse(null);
        String playedCardId = ctx.card().id();
        String playedName = ctx.card().name();
        if (controllerId == null || (playedCardId == null && (playedName == null || playedName.isBlank()))) {
            return CostModifier.CostDelta.ZERO;
        }
        boolean matches = ctx.game().views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> cardId.equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> controllerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .anyMatch(hold -> {
                    String heldId = hold.optionalString(Attributes.CHIRAMS_HOLD_CARD_ID).orElse("");
                    if (!heldId.isBlank() && heldId.equals(playedCardId)) {
                        return true;
                    }
                    return hold.attachedViews().stream()
                            .anyMatch(att -> att.optionalCard()
                                    .map(c -> (playedCardId != null && playedCardId.equals(c.id()))
                                            || (playedName != null && playedName.equalsIgnoreCase(c.name())))
                                    .orElse(false));
                });
        return matches ? CostModifier.CostDelta.blood(1) : CostModifier.CostDelta.ZERO;
    }

    /**
     * Lists copies of the combat card held on {@code hold} currently in its controller's hand
     * (eligible to be discarded during the discard phase to burn {@code Chiram's Hold} {@code 100343}).
     *
     * @param game the current game instance
     * @param hold in-play {@code Chiram's Hold} view
     * @return list of matching hand {@link CardView}s
     */
    public static List<CardView> matchingHandCopiesForChiramsHold(Game game, View hold) {
        if (game == null || hold == null || !hold.isInPlay() || hold.isContested()) {
            return List.of();
        }
        UUID ctrlId = hold.optionalId(Attributes.CONTROLLER).orElse(null);
        if (ctrlId == null || !game.hasView(ctrlId)) {
            return List.of();
        }
        PlayerView ctrl = game.view().player(ctrlId);
        if (ctrl == null) {
            return List.of();
        }
        String heldId = hold.optionalString(Attributes.CHIRAMS_HOLD_CARD_ID).orElse("");
        String heldName = hold.attachedViews().stream()
                .findFirst()
                .flatMap(View::optionalCard)
                .map(Card::name)
                .orElse(null);
        return ctrl.hand().stream()
                .filter(c -> (!heldId.isBlank()
                        && heldId.equals(c.optionalString(Attributes.CARD_ID).orElse(null)))
                        || (heldName != null && c.optionalCard()
                        .map(Card::name)
                        .map(heldName::equalsIgnoreCase)
                        .orElse(false)))
                .toList();
    }

    /**
     * Attaches {@code Chiram's Hold} ({@code 100343}) to the acting minion's controller, moves the
     * chosen Ash Heap combat card out of play onto {@code Chiram's Hold} (burned if it leaves play
     * per {@code [LSJ 20021128]}), and syncs provided game actions after setting controller.
     *
     * @param game   the current game instance
     * @param combat the active combat view
     * @param eff    the attached combat effect view
     */
    public static void attachChiramsHold(Game game, CombatView combat, CombatEffectView eff) {
        UUID sid = eff.subjectId().orElse(null);
        if (sid == null) {
            return;
        }
        UUID oppId = combat.opposingMinionId(sid);
        PlayerView oppCtrl = game.view().player(game.getView(oppId).controllerId());
        CombatCardHelpers.attachCombatCardToTarget(game, eff, oppCtrl.id(), card -> {
            card.set(Attributes.CONTROLLER, oppCtrl.id());
            eff.optionalId(Attributes.TARGET_CARD)
                    .flatMap(cid -> CombatCardHelpers.findView_Wave23(game, cid))
                    .ifPresent(ashCard -> {
                        if (ashCard instanceof CardView cv) {
                            cv.moveTo(Region.REMOVED);
                            card.attachView(cv);
                            card.set(Attributes.CHIRAMS_HOLD_CARD_ID,
                                    cv.optionalString(Attributes.CARD_ID).orElse(""));
                        }
                    });
        });
        oppCtrl.reconcile();
        game.reconcile();
    }

    /**
     * Returns {@code true} if {@code helper} can legally play {@code Coordinate Attacks} ({@code 100423})
     * at the end of a round when combat is about to end and the opposing minion is ready and staying
     * ({@code [RTR 20030519]}, {@code [LSJ 20020609]}).
     *
     * @param game   the current game instance
     * @param helper the non-combatant Blood Brother view
     * @return {@code true} when {@code Coordinate Attacks} may be played
     */
    public static boolean canPlayCoordinateAttacks(Game game, View helper) {
        if (game == null || helper == null || CombatContinuationActions.hasQueuedCombat(game)) {
            return false;
        }
        CombatView combat = game.view().currentCombat().orElse(null);
        if (combat == null) {
            return false;
        }
        CombatStep step = combat.step();
        if (step != CombatStep.END_OF_ROUND && step != CombatStep.END_OF_COMBAT) {
            return false;
        }
        View mate = CombatCardHelpers.findSameCircleCombatant(game, helper).orElse(null);
        if (mate == null) {
            return false;
        }
        UUID oppId = combat.opposingMinionId(mate.id());
        if (!combat.isCombatantReadyAndStaying(oppId)) {
            return false;
        }
        if (step == CombatStep.END_OF_COMBAT) {
            return true;
        }
        return !combat.pressContinues()
                || combat.combatEndedByStrike()
                || !combat.isCombatantReadyAndStaying(mate.id());
    }

    /**
     * Resolves {@code Coordinate Attacks} ({@code 100423}): locks the non-combatant same-circle
     * Blood Brother and queues a follow-up combat with it acting first against the opposing minion,
     * forbidding opposing strike cards during round 1 and (at {@code [SAN]}) granting an optional
     * maneuver during round 1.
     *
     * @param game     the current game instance
     * @param combat   the ending combat view
     * @param eff      the attached combat effect view
     * @param superior {@code true} for {@code [SAN]}, {@code false} for {@code [san]}
     */
    public static void resolveCoordinateAttacks(
            Game game, CombatView combat, CombatEffectView eff, boolean superior) {
        UUID helperId = eff.subjectId().orElse(null);
        if (helperId == null || !game.hasView(helperId)) {
            return;
        }
        View helper = game.getView(helperId);
        View mate = CombatCardHelpers.findSameCircleCombatant(game, helper).orElse(null);
        if (mate == null) {
            return;
        }
        UUID oppId = combat.opposingMinionId(mate.id());
        if (!combat.isCombatantReadyAndStaying(oppId)) {
            return;
        }
        helper.set(Attributes.LOCKED, true);
        combat.set(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, true);
        game.view().set(Attributes.QUEUED_COMBAT_ACTING, helperId);
        game.view().set(Attributes.QUEUED_COMBAT_DEFENDING, oppId);
        game.view().set(Attributes.QUEUED_COMBAT_PARENT_ACTION, combat.parentActionId().orElse(null));
        game.view().set(Attributes.QUEUED_COMBAT_NOT_FROM_BLOCK, true);

        StringBuilder queuedEffects = new StringBuilder(
                game.view().optionalString(Attributes.QUEUED_COMBAT_EFFECT_IDS).orElse(""));
        if (!queuedEffects.isEmpty()) {
            queuedEffects.append(',');
        }
        queuedEffects.append(oppId).append("|100423:no_strike_cards_r1");
        if (superior) {
            queuedEffects.append(',').append(helperId).append("|100423:maneuver_r1");
        }
        game.view().set(Attributes.QUEUED_COMBAT_EFFECT_IDS, queuedEffects.toString());
    }
}
