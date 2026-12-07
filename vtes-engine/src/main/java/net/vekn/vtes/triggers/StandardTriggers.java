package net.vekn.vtes.triggers;

import java.util.LinkedHashMap;
import java.util.Map;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Factory and repository builder for built-in VTES engine phase triggers and card-defined triggers.
 */
public final class StandardTriggers {
    /** Built-in unlock-phase begin trigger that unlocks the active Methuselah's locked in-play permanents. */
    public static final String UNLOCK_PHASE_BEGIN_UNLOCK = "standard_unlock_phase_begin_unlock";
    /** Built-in unlock-phase begin trigger that resets per-unlock-phase Edge pool usage. */
    public static final String UNLOCK_PHASE_BEGIN_RESET_EDGE = "standard_unlock_phase_begin_reset_edge";
    /** Built-in unlock-phase end trigger that clears temporary hunting ground usage and blood-gain counters. */
    public static final String UNLOCK_PHASE_END_CLEAR_HUNTING_GROUNDS = "standard_unlock_phase_end_clear_hunting_grounds";
    /** Built-in master-phase end trigger that refills a Methuselah's master phase actions. */
    public static final String MASTER_PHASE_END_REFILL = "standard_master_phase_end_refill";
    /** Built-in influence-phase begin trigger that grants the active Methuselah's influence transfers. */
    public static final String INFLUENCE_PHASE_BEGIN_TRANSFERS = "standard_influence_phase_begin_transfers";
    /** Built-in influence-phase begin trigger that moves controlled allies from uncontrolled to ready. */
    public static final String INFLUENCE_PHASE_BEGIN_READY_ALLIES = "standard_influence_phase_begin_ready_allies";
    /** Built-in discard-phase begin trigger that grants the active Methuselah their discard phase action. */
    public static final String DISCARD_PHASE_BEGIN_ACTIONS = "standard_discard_phase_begin_actions";
    /** Built-in discard-phase end trigger that clears temporary turn-end flags and unlocks marked minions. */
    public static final String DISCARD_PHASE_END_CLEAR_TEMP_FLAGS = "discard_phase_end_clear_temp_flags";

    private StandardTriggers() {
    }

    /**
     * Creates the built-in trigger definition that unlocks locked in-play permanents controlled by the
     * active Methuselah at the start of their {@link Phase#UNLOCK}.
     *
     * @return unlock-phase unlock trigger definition
     */
    public static TriggerDefinition unlockPhaseBeginUnlock() {
        return TriggerDefinitionBuilder.create(UNLOCK_PHASE_BEGIN_UNLOCK)
                .name("Unlock Controlled Cards")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.subject(game)
                        .map(v -> v.as(PlayerView.class))
                        .ifPresent(player -> {
                            game.view().set(Attributes.ACTIONS_THIS_MINION_PHASE, (String) null);
                            player.controlledPermanents().stream()
                                    .filter(v -> v.isInPlay()
                                            && net.vekn.vtes.effects.StandardGameActions.CARD_CLUB_ZOMBIE
                                                    .equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .forEach(v -> {
                                        if (!v.isContested() && !v.optionalBoolean(Attributes.LOCKED, false)) {
                                            v.set(Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN, true);
                                        } else {
                                            v.set(Attributes.CLUB_ZOMBIE_ELIGIBLE_THIS_TURN, (String) null);
                                        }
                                    });
                            player.controlledPermanents().stream()
                                    .filter(v -> v.isInPlay()
                                            && "200375".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .forEach(v -> {
                                        if (!v.isContested()
                                                && v.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class,
                                                        null) == net.vekn.vtes.enums.Region.READY
                                                && !v.optionalBoolean(Attributes.LOCKED, false)) {
                                            v.set(Attributes.DR_JEST_ELIGIBLE, true);
                                        } else {
                                            v.set(Attributes.DR_JEST_ELIGIBLE, (String) null);
                                        }
                                    });
                            player.controlledPermanents().stream()
                                    .filter(v -> v.isInPlay() && v.optionalBoolean(Attributes.LOCKED, false))
                                    .forEach(v -> {
                                        boolean grandBallLocked = game.views().anyMatch(gb -> gb.isInPlay()
                                                && !gb.isContested()
                                                && "101989".equals(gb.optionalString(Attributes.CARD_ID).orElse(null))
                                                && v.id().equals(gb.optionalId(Attributes.GRAND_BALL_LOCKED_VAMPIRE)
                                                        .orElse(null)));
                                        if (grandBallLocked) {
                                            return;
                                        }
                                        boolean puppetMasterLocked = v.attachedViews().stream()
                                                .anyMatch(att -> att.isInPlay()
                                                        && "101215".equals(att.optionalString(Attributes.CARD_ID)
                                                                .orElse(null)));
                                        if (puppetMasterLocked) {
                                            return;
                                        }
                                        View touchOfOblivion = v.attachedViews().stream()
                                                .filter(att -> att.isInPlay()
                                                        && "102283".equals(att.optionalString(Attributes.CARD_ID).orElse(null))
                                                        && att.optionalInteger(Attributes.COUNTERS, 0) > 0)
                                                .findFirst()
                                                .orElse(null);
                                        if (touchOfOblivion != null) {
                                            int remaining = touchOfOblivion.optionalInteger(Attributes.COUNTERS, 0) - 1;
                                            if (remaining > 0) {
                                                touchOfOblivion.set(Attributes.COUNTERS, remaining);
                                            } else {
                                                v.detachView(touchOfOblivion);
                                                touchOfOblivion.moveTo(net.vekn.vtes.enums.Region.ASH_HEAP);
                                                v.reconcile();
                                                touchOfOblivion.optionalId(Attributes.OWNER)
                                                        .map(game.view()::player)
                                                        .ifPresent(PlayerView::reconcile);
                                            }
                                            return;
                                        }
                                        View rotschreck = v.attachedViews().stream()
                                                .filter(att -> att.isInPlay()
                                                        && "101654".equals(att.optionalString(Attributes.CARD_ID)
                                                                .orElse(null)))
                                                .findFirst()
                                                .orElse(null);
                                        if (rotschreck != null) {
                                            v.detachView(rotschreck);
                                            rotschreck.moveTo(net.vekn.vtes.enums.Region.ASH_HEAP);
                                            v.reconcile();
                                            rotschreck.optionalId(Attributes.OWNER)
                                                    .map(game.view()::player)
                                                    .ifPresent(PlayerView::reconcile);
                                            return;
                                        }
                                        if (v.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)) {
                                            v.set(Attributes.SKIP_NEXT_UNLOCK, (String) null);
                                            return;
                                        }
                                        if (v.booleanValue(Card.INFERNAL, false).value()) {
                                            return;
                                        }
                                        if (v.region() == net.vekn.vtes.enums.Region.TORPOR
                                                && v.integerValue(Attributes.NO_UNLOCK_IN_TORPOR, 0).value() > 0) {
                                            return;
                                        }
                                        int stuns = v.optionalInteger(Attributes.STUN_COUNTERS, 0);
                                        if (stuns > 0) {
                                            int remaining = stuns - 1;
                                            v.set(Attributes.STUN_COUNTERS, remaining > 0 ? String.valueOf(remaining) : null);
                                        } else {
                                            v.set(Attributes.LOCKED, false);
                                        }
                                    });
                            // Clear SKIP_NEXT_UNLOCK on any controlled permanent that was already unlocked before unlock phase
                            player.controlledPermanents().stream()
                                    .filter(v -> v.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false))
                                    .forEach(v -> v.set(Attributes.SKIP_NEXT_UNLOCK, (String) null));
                            // Also burn Rötschreck attached to unlocked or torpor vampires during their next unlock phase
                            game.views()
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class,
                                            null) == net.vekn.vtes.enums.Region.TORPOR
                                            || (v.isInPlay() && !v.optionalBoolean(Attributes.LOCKED, false)))
                                    .toList()
                                    .forEach(v -> v.attachedViews().stream()
                                            .filter(att -> att.isInPlay()
                                                    && "101654".equals(att.optionalString(Attributes.CARD_ID)
                                                            .orElse(null)))
                                            .toList()
                                            .forEach(rotschreck -> {
                                                v.detachView(rotschreck);
                                                rotschreck.moveTo(net.vekn.vtes.enums.Region.ASH_HEAP);
                                                v.reconcile();
                                                rotschreck.optionalId(Attributes.OWNER)
                                                        .map(game.view()::player)
                                                        .ifPresent(PlayerView::reconcile);
                                            }));
                            game.views()
                                    .filter(card -> card.isInPlay()
                                            && player.id().equals(card.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && "101215".equals(card.optionalString(Attributes.CARD_ID).orElse(null))
                                            && !card.optionalBoolean(Attributes.PUPPET_MASTER_ARMED, false))
                                    .toList()
                                    .forEach(card -> card.set(Attributes.PUPPET_MASTER_ARMED, true));
                            StandardGameActions.returnTemporaryControlMinions(game);
                            // Blade Clot (100174): a minion with clot counters goes to torpor (or burns if ally)
                            game.views()
                                    .filter(v -> v.isInPlay()
                                            && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                            && v.optionalInteger(Attributes.CLOT_COUNTERS, 0) > 0)
                                    .toList()
                                    .forEach(v -> {
                                        if (net.vekn.vtes.cards.CardRequirements.isVampire().test(game, v)) {
                                            if (v.optionalEnum(Attributes.REGION, net.vekn.vtes.enums.Region.class,
                                                    null) == net.vekn.vtes.enums.Region.READY) {
                                                v.moveTo(net.vekn.vtes.enums.Region.TORPOR);
                                            }
                                        } else {
                                            v.burn(net.vekn.vtes.enums.Region.ASH_HEAP);
                                        }
                                    });
                            game.views()
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalInteger(Attributes.LAST_BLOOD_GAINED, 0) > 0
                                            || v.optionalInteger(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, 0) > 0
                                            || v.optionalId(Attributes.PROVISION_SILSILA_CONTRACT_CARD).isPresent())
                                    .toList()
                                    .forEach(v -> {
                                        v.set(Attributes.LAST_BLOOD_GAINED, (String) null);
                                        v.set(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, (String) null);
                                        v.set(Attributes.PROVISION_SILSILA_CONTRACT_CARD, (String) null);
                                    });
                            game.views()
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).isPresent())
                                    .forEach(v -> v.set(Attributes.PROHIBITED_ACTIONS_THIS_TURN, (String) null));
                            game.views()
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalString(Attributes.DIABLERIE_TARGETS_THIS_TURN).isPresent())
                                    .forEach(v -> v.set(Attributes.DIABLERIE_TARGETS_THIS_TURN, (String) null));
                            game.views()
                                    .filter(v -> v.optionalString(Attributes.ARCHETYPE_USED_THIS_TURN).isPresent())
                                    .toList()
                                    .forEach(v -> v.set(Attributes.ARCHETYPE_USED_THIS_TURN, (String) null));
                            game.views()
                                    .filter(v -> v.optionalString(Attributes.ATTEMPTED_ACTION_THIS_TURN).isPresent())
                                    .toList()
                                    .forEach(v -> v.set(Attributes.ATTEMPTED_ACTION_THIS_TURN, (String) null));
                            game.view().set(Attributes.NON_MANDATORY_ACTION_PERFORMED_THIS_TURN, (String) null);
                            game.views()
                                    .filter(v -> v.optionalString(Attributes.SUCCEEDED_ACTION_THIS_TURN).isPresent())
                                    .toList()
                                    .forEach(v -> v.set(Attributes.SUCCEEDED_ACTION_THIS_TURN, (String) null));
                            game.views()
                                    .filter(v -> v.optionalString(Attributes.CURMUDGEON_TARGET).isPresent())
                                    .toList()
                                    .forEach(v -> v.set(Attributes.CURMUDGEON_TARGET, (String) null));
                            TimedMinionRestrictions.expireForTurnEnd(game);
                            TimedMinionRestrictions.expireForPlayerUnlock(game, player.id());
                            game.views()
                                    .filter(v -> v.optionalString(Attributes.TRIFLE_USED_THIS_TURN).isPresent())
                                    .toList()
                                    .forEach(v -> v.set(Attributes.TRIFLE_USED_THIS_TURN, (String) null));
                            game.views()
                                    .filter(v -> v.optionalString(Attributes.USED_THIS_TURN).isPresent())
                                    .toList()
                                    .forEach(View::clearUsedThisTurn);
                            game.views()
                                    .filter(v -> v.optionalId(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET).isPresent())
                                    .toList()
                                    .forEach(v -> v.set(Attributes.FORWARD_MOMENTUM_UNLOCK_TARGET, (java.util.UUID) null));
                            game.views()
                                    .filter(v -> v.optionalBoolean(Attributes.BLACK_THRONE_CONTRACT_TRIGGERED, false))
                                    .toList()
                                    .forEach(v -> v.set(Attributes.BLACK_THRONE_CONTRACT_TRIGGERED, (String) null));
                            int bonusMasters = player.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0);
                            if (bonusMasters > 0) {
                                player.set(Attributes.MASTER_ACTIONS, player.masterActions() + bonusMasters);
                                player.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, (String) null);
                            }
                            player.controlledPermanents().stream()
                                    .filter(v -> v.optionalString(Attributes.TITLE_CONTEST_RESOLVED_THIS_TURN).isPresent())
                                    .forEach(v -> v.set(Attributes.TITLE_CONTEST_RESOLVED_THIS_TURN, (String) null));
                            game.views()
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> v.optionalString(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN).isPresent())
                                    .toList()
                                    .forEach(v -> v.set(Attributes.PERMANENT_CONTEST_RESOLVED_THIS_TURN, (String) null));
                            game.views()
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(View::isAnyContested)
                                    .toList()
                                    .forEach(v -> {
                                        if (!game.hasOtherPermanentContender(v)) {
                                            if (v.isContested()) {
                                                Region restoreRegion = v.optionalEnum(Attributes.PRE_CONTEST_REGION,
                                                        Region.class, null);
                                                if (restoreRegion == null || restoreRegion == Region.CONTESTED) {
                                                    restoreRegion = net.vekn.vtes.cards.CardRequirements.isMinion()
                                                            .test(game, v) ? Region.READY : Region.IN_PLAY;
                                                }
                                                v.set(Attributes.PRE_CONTEST_REGION, (String) null);
                                                v.moveTo(restoreRegion);
                                                player.reconcile();
                                                v.syncProvidedGameActions();
                                            }
                                            if (v.isContestedInPlay()) {
                                                v.set(Attributes.CONTESTED_IN_PLAY, false);
                                            }
                                            game.checkTitleContest(v);
                                        }
                                    });
                            player.controlledPermanents().stream()
                                    .filter(v -> v.isInPlay() && !v.isAnyContested()
                                            && v.optionalBoolean(Attributes.CONTESTED_TITLE, false))
                                    .forEach(v -> {
                                        if (!game.hasOtherTitleContender(v)) {
                                            v.set(Attributes.CONTESTED_TITLE, false);
                                        }
                                    });
                        }))
                .build();
    }

    /**
     * Creates the built-in trigger definition that clears {@link Attributes#EDGE_UNLOCK_USED} at the
     * start of {@link Phase#UNLOCK}.
     *
     * @return unlock-phase Edge reset trigger definition
     */
    public static TriggerDefinition unlockPhaseBeginResetEdge() {
        return TriggerDefinitionBuilder.create(UNLOCK_PHASE_BEGIN_RESET_EDGE)
                .name("Reset Edge Unlock Usage")
                .onPhaseBegin(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    if (game.view().optionalBoolean(Attributes.EDGE_UNLOCK_USED, false)) {
                        game.view().set(Attributes.EDGE_UNLOCK_USED, false);
                    }
                })
                .build();
    }

    /**
     * Creates the built-in trigger definition that removes temporary hunting ground
     * counters ({@link Attributes#HUNTING_GROUND_BLOOD_GAINED} and
     * {@link Attributes#HUNTING_GROUND_USED}) from all entities when the active
     * Methuselah's {@link Phase#UNLOCK} ends.
     *
     * @return unlock-phase hunting ground cleanup trigger definition
     */
    public static TriggerDefinition unlockPhaseEndClearHuntingGrounds() {
        return TriggerDefinitionBuilder.create(UNLOCK_PHASE_END_CLEAR_HUNTING_GROUNDS)
                .name("Clear Hunting Ground Counters")
                .onPhaseEnd(Phase.UNLOCK)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> game.views().toList().forEach(view -> {
                    if (view.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED, 0) != 0) {
                        view.set(Attributes.HUNTING_GROUND_BLOOD_GAINED, (String) null);
                    }
                    if (view.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) != 0) {
                        view.set(Attributes.HUNTING_GROUND_USED, (String) null);
                    }
                    if (view.optionalBoolean(Attributes.BURN_OPTION_USED_UNLOCK, false)) {
                        view.set(Attributes.BURN_OPTION_USED_UNLOCK, (String) null);
                    }
                }))
                .build();
    }

    /**
     * Creates the built-in trigger definition that refills {@link Attributes#MASTER_ACTIONS} when a
     * Methuselah's {@link Phase#MASTER} ends.
     *
     * @return master-phase refill trigger definition
     */
    public static TriggerDefinition masterPhaseEndRefill() {
        return TriggerDefinitionBuilder.create(MASTER_PHASE_END_REFILL)
                .name("Refill Master Phase Action")
                .onPhaseEnd(Phase.MASTER)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.subject(game)
                        .map(v -> v.as(PlayerView.class))
                        .ifPresent(player -> {
                            player.set(Attributes.MASTER_ACTIONS, Constants.MASTER_PHASE_ACTIONS);
                            player.set(Attributes.TRIFLE_USED_THIS_TURN, (String) null);
                            player.set(Attributes.OUT_OF_TURN_MASTER_USED, (String) null);
                        }))
                .build();
    }

    /**
     * Computes the bonus influence transfers granted to {@code player} by uncontested in-play
     * copies of {@code Information Highway} ({@code 100984}).
     *
     * @param game   the game instance, must not be null
     * @param player the Methuselah player view, must not be null
     * @return bonus influence transfers ({@code 2} per uncontested in-play Information Highway)
     */
    public static int informationHighwayBonus(Game game, PlayerView player) {
        return (int) game.views()
                .filter(v -> v.isInPlay() && !v.isContested())
                .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> "100984".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count() * 2;
    }

    /**
     * Creates the built-in trigger definition that grants influence transfers
     * ({@code 1 -> 2 -> 3 -> 4}, remaining at {@link Constants#INFLUENCE_TRANSFERS} thereafter)
     * when the active Methuselah enters {@link Phase#INFLUENCE}.
     *
     * @return influence-phase transfers trigger definition
     */
    public static TriggerDefinition influencePhaseBeginTransfers() {
        return TriggerDefinitionBuilder.create(INFLUENCE_PHASE_BEGIN_TRANSFERS)
                .name("Gain Influence Phase Transfers")
                .onPhaseBegin(Phase.INFLUENCE)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.subject(game)
                        .map(v -> v.as(PlayerView.class))
                        .ifPresent(player -> {
                            int infoHighwayBonus = informationHighwayBonus(game, player);
                            int readyPermanentTransferBonus = game.views()
                                    .filter(v -> v.isInPlay()
                                            && !v.isContested()
                                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                            && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .mapToInt(v -> v.integerValue(Attributes.INFLUENCE_BONUS_TRANSFERS, 0).value())
                                    .sum();
                            int bonusTransfers = player.optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0);
                            if (bonusTransfers != 0) {
                                player.set(Attributes.BONUS_TRANSFERS_THIS_TURN, (String) null);
                            }
                            player.set(
                                    Attributes.TRANSFERS,
                                    game.view().consumeNextInfluenceTransfers()
                                            + infoHighwayBonus
                                            + readyPermanentTransferBonus
                                            + bonusTransfers);
                            net.vekn.vtes.effects.StandardGameActions
                                    .applyInfluencePhaseArchetypes(game, player);
                        }))
                .build();
    }

    /**
     * Creates the built-in trigger definition that automatically moves controlled, non-contested
     * allies from {@link Region#UNCONTROLLED} to {@link Region#READY} at the start of the active
     * Methuselah's {@link Phase#INFLUENCE}.
     *
     * @return influence-phase ready-allies trigger definition
     */
    public static TriggerDefinition influencePhaseBeginReadyAllies() {
        return TriggerDefinitionBuilder.create(INFLUENCE_PHASE_BEGIN_READY_ALLIES)
                .name("Ready Recruited Allies")
                .onPhaseBegin(Phase.INFLUENCE)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.subject(game)
                        .map(v -> v.as(PlayerView.class))
                        .ifPresent(player -> {
                            java.util.UUID playerId = player.id();
                            java.util.List<View> readyCandidates = game.views()
                                    .filter(v -> playerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> !v.isContested())
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                    .filter(v -> v.optionalCard().map(Card::isAlly).orElse(false))
                                    .toList();
                            if (!readyCandidates.isEmpty()) {
                                for (View ally : readyCandidates) {
                                    ally.moveTo(Region.READY);
                                    game.checkContest(ally);
                                }
                                player.reconcile();
                            }
                        }))
                .build();
    }

    /**
     * Creates the built-in trigger definition that grants {@link Constants#DISCARD_PHASE_ACTIONS}
     * discard phase action when the active Methuselah enters {@link Phase#DISCARD}.
     *
     * @return discard-phase actions trigger definition
     */
    public static TriggerDefinition discardPhaseBeginActions() {
        return TriggerDefinitionBuilder.create(DISCARD_PHASE_BEGIN_ACTIONS)
                .name("Gain Discard Phase Action")
                .onPhaseBegin(Phase.DISCARD)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.subject(game)
                        .map(v -> v.as(PlayerView.class))
                        .ifPresent(player -> {
                            int bonusDiscards = (int) game.views()
                                    .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                                    .filter(v -> !v.isContested())
                                    .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                                    .filter(v -> "201404".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                                    .count();
                            player.set(Attributes.DISCARD_ACTIONS, Constants.DISCARD_PHASE_ACTIONS + bonusDiscards);
                            lockUnlockedRoys(player);
                        }))
                .build();
    }

    /**
     * Creates the built-in trigger definition that clears temporary discard-phase
     * unlock flags (such as {@link Attributes#FIENDISH_TONGUE_UNLOCK_READY}) when
     * {@link Phase#DISCARD} ends.
     *
     * @return discard-phase cleanup trigger definition
     */
    public static TriggerDefinition discardPhaseEndClearTempFlags() {
        return TriggerDefinitionBuilder.create(DISCARD_PHASE_END_CLEAR_TEMP_FLAGS)
                .name("Clear Discard Phase Unlock Flags")
                .onPhaseEnd(Phase.DISCARD)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> {
                    trigger.subject(game)
                            .map(v -> v.as(PlayerView.class))
                            .ifPresent(StandardTriggers::lockUnlockedRoys);
                    game.views()
                            .filter(v -> v.optionalBoolean(Attributes.FIENDISH_TONGUE_UNLOCK_READY, false))
                            .toList()
                            .forEach(v -> v.set(Attributes.FIENDISH_TONGUE_UNLOCK_READY, (String) null));
                    game.view().set(Attributes.EVENT_PLAYED_THIS_TURN, (String) null);
                    game.views()
                            .filter(v -> v.optionalId(Attributes.RED_LIST_MARKED_BY).isPresent())
                            .toList()
                            .forEach(v -> v.set(Attributes.RED_LIST_MARKED_BY, (java.util.UUID) null));
                    game.views()
                            .filter(v -> v.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false))
                            .toList()
                            .forEach(v -> {
                                v.set(Attributes.UNLOCK_AT_END_OF_TURN, (String) null);
                                if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY) {
                                    v.set(Attributes.LOCKED, false);
                                }
                            });
                    if (game.view().players() != null) {
                        for (PlayerView pv : game.view().players()) {
                            int tempHs = pv.optionalInteger(Attributes.TEMP_HAND_SIZE_EOT, 0);
                            if (tempHs > 0) {
                                pv.set(Attributes.TEMP_HAND_SIZE_EOT, (String) null);
                                pv.set(Attributes.HAND_SIZE, Math.max(1, pv.optionalInteger(Attributes.HAND_SIZE, 7) - tempHs));
                            }
                            if (pv.optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false)) {
                                pv.set(Attributes.MATTHEW_MASTER_DISCOUNT_READY, (String) null);
                            }
                            if (pv.optionalBoolean(Attributes.REGINA_LOCATION_DISCOUNT, false)) {
                                pv.set(Attributes.REGINA_LOCATION_DISCOUNT, (String) null);
                            }
                        }
                    }
                    game.views()
                            .filter(v -> v.optionalBoolean(Attributes.BOLESLAW_STRENGTH_BONUS, false)
                                    || v.optionalBoolean(Attributes.ALINE_UNLOCK_READY, false)
                                    || v.optionalBoolean(Attributes.KEEGAN_UNLOCK_READY, false)
                                    || v.optionalId(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET).isPresent()
                                    || v.optionalId(Attributes.GUARDIAN_RETALIATE_TARGET).isPresent()
                                    || v.optionalId(Attributes.RICHARD_BLEED_TARGET_PLAYER).isPresent())
                            .toList()
                            .forEach(v -> {
                                v.set(Attributes.BOLESLAW_STRENGTH_BONUS, (String) null);
                                v.set(Attributes.ALINE_UNLOCK_READY, (String) null);
                                v.set(Attributes.KEEGAN_UNLOCK_READY, (String) null);
                                v.set(Attributes.MARIE_PIERRE_FOLLOWUP_TARGET, (java.util.UUID) null);
                                v.set(Attributes.GUARDIAN_RETALIATE_TARGET, (java.util.UUID) null);
                                v.set(Attributes.RICHARD_BLEED_TARGET_PLAYER, (java.util.UUID) null);
                            });
                })
                .build();
    }

    private static void lockUnlockedRoys(PlayerView player) {
        player.controlledPermanents().stream()
                .filter(v -> !v.isContested()
                        && "201684".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                || v.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                        && !v.optionalBoolean(Attributes.LOCKED, false))
                .forEach(v -> v.set(Attributes.LOCKED, true));
    }

    /**
     * Creates a {@link TriggerDefinitions} repository containing all built-in standard triggers.
     *
     * @return repository containing standard engine triggers
     */
    public static TriggerDefinitions create() {
        return create(null);
    }

    /**
     * Creates a {@link TriggerDefinitions} repository containing all built-in standard triggers
     * together with any inline trigger definitions declared by cards in {@code cards}.
     *
     * @param cards optional cards repository whose inline triggers should be indexed, may be null
     * @return repository containing standard and card-defined triggers
     */
    public static TriggerDefinitions create(Cards cards) {
        Map<String, TriggerDefinition> defs = new LinkedHashMap<>();
        register(defs, unlockPhaseBeginUnlock());
        register(defs, unlockPhaseBeginResetEdge());
        register(defs, unlockPhaseEndClearHuntingGrounds());
        register(defs, masterPhaseEndRefill());
        register(defs, influencePhaseBeginTransfers());
        register(defs, influencePhaseBeginReadyAllies());
        register(defs, discardPhaseBeginActions());
        register(defs, discardPhaseEndClearTempFlags());
        if (cards != null) {
            for (TriggerDefinition def : cards.triggerDefinitions()) {
                defs.put(def.id(), def);
            }
        }
        return new TriggerDefinitionsRepository(defs);
    }

    private static void register(Map<String, TriggerDefinition> defs, TriggerDefinition def) {
        defs.put(def.id(), def);
    }
}
