package net.vekn.vtes.triggers;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.MarkerLifetimes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Factory and repository builder for built-in VTES engine phase triggers and card-defined triggers.
 */
public final class StandardTriggers {
    /**
     * Built-in unlock-phase begin trigger that unlocks the active Methuselah's locked in-play permanents.
     */
    public static final String UNLOCK_PHASE_BEGIN_UNLOCK = "standard_unlock_phase_begin_unlock";
    /**
     * Built-in unlock-phase begin trigger that resets per-unlock-phase Edge pool usage.
     */
    public static final String UNLOCK_PHASE_BEGIN_RESET_EDGE = "standard_unlock_phase_begin_reset_edge";
    /**
     * Built-in unlock-phase end trigger that clears temporary hunting ground usage and blood-gain counters.
     */
    public static final String UNLOCK_PHASE_END_CLEAR_HUNTING_GROUNDS = "standard_unlock_phase_end_clear_hunting_grounds";
    /**
     * Built-in master-phase end trigger that refills a Methuselah's master phase actions.
     */
    public static final String MASTER_PHASE_END_REFILL = "standard_master_phase_end_refill";
    /**
     * Built-in influence-phase begin trigger that grants the active Methuselah's influence transfers.
     */
    public static final String INFLUENCE_PHASE_BEGIN_TRANSFERS = "standard_influence_phase_begin_transfers";
    /**
     * Built-in influence-phase begin trigger that moves controlled allies from uncontrolled to ready.
     */
    public static final String INFLUENCE_PHASE_BEGIN_READY_ALLIES = "standard_influence_phase_begin_ready_allies";
    /**
     * Built-in discard-phase begin trigger that grants the active Methuselah their discard phase action.
     */
    public static final String DISCARD_PHASE_BEGIN_ACTIONS = "standard_discard_phase_begin_actions";
    /**
     * Built-in discard-phase end trigger that clears temporary turn-end flags and unlocks marked minions.
     */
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
                .priority(TriggerPriority.STANDARD)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.subject(game)
                        .map(v -> v.as(PlayerView.class))
                        .ifPresent(player -> {
                            unlockControlledPermanents(player);
                            burnSheepdogAfterNormalUnlock(game, player);
                            applyShatteredCountersUnlockBurn(game, player);
                            resolveCobraFangsUnlockTorpor(game, player);
                            StandardGameActions.returnTemporaryControlMinions(game);
                            clearTurnStartFlags(game, player);
                            decayAmbrosiusPathosCounters(game, player);
                            resolveUncontestedPermanentsAndTitles(game, player);
                        }))
                .build();
    }

    /**
     * Burns attached {@code Sheepdog} ({@code 101762}) cards after {@link #unlockControlledPermanents}
     * has run so their continuous {@link Attributes#DOES_NOT_UNLOCK} prevented normal unlock first.
     */
    private static void burnSheepdogAfterNormalUnlock(Game game, PlayerView player) {
        game.views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && "101762".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                        && v.attachedTo()
                                .map(host -> player.id().equals(host.controllerId()))
                                .orElse(false))
                .toList()
                .forEach(sheepdog -> StandardGameActions.burnPermanentToAshHeap(game, sheepdog));
    }

    /**
     * Burns 3 pool per shattered counter placed on {@code player} by {@code Shatter the Gate}
     * ({@code 101757}); persists even if the original caster's controller was ousted ({@code [LSJ 20100206-2]}).
     */
    private static void applyShatteredCountersUnlockBurn(Game game, PlayerView player) {
        int counters = player.optionalInteger(Attributes.SHATTERED_COUNTERS, 0);
        if (counters > 0 && !player.isOusted()) {
            StandardGameActions.payPool(game, player, 3 * counters);
        }
    }

    private static void decayAmbrosiusPathosCounters(Game game, PlayerView player) {
        player.controlledPermanents().stream()
                .filter(v -> v.isInPlay()
                        && v.optionalInteger(Attributes.AMBROSIUS_PATHOS_COUNTERS, 0) > 0
                        && !v.isUsedThisTurn("100044:pathos_decay"))
                .toList()
                .forEach(ret -> {
                    ret.markUsedThisTurn("100044:pathos_decay");
                    int remaining = ret.optionalInteger(Attributes.AMBROSIUS_PATHOS_COUNTERS, 0) - 1;
                    if (remaining <= 0) {
                        ret.set(Attributes.AMBROSIUS_PATHOS_COUNTERS, (String) null);
                        ret.attachedTo().ifPresent(host -> host.detachView(ret));
                        ret.moveTo(Region.REMOVED);
                        game.reconcile();
                    } else {
                        ret.set(Attributes.AMBROSIUS_PATHOS_COUNTERS, remaining);
                    }
                });
    }

    private static void resolveCobraFangsUnlockTorpor(Game game, PlayerView player) {
        player.controlledPermanents().stream()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                        && v.optionalBoolean(Attributes.COBRA_FANGS_TORPOR_PENDING, false))
                .toList()
                .forEach(v -> {
                    v.set(Attributes.COBRA_FANGS_TORPOR_PENDING, (String) null);
                    game.queue().push(Events.changeMinionRegion(
                            v.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
                });
    }

    private static void unlockControlledPermanents(PlayerView player) {
        player.controlledPermanents().forEach(v -> v.set(Attributes.UNLOCKED_NORMALLY_THIS_TURN, (String) null));
        player.controlledPermanents().stream()
                .filter(v -> v.isInPlay() && v.optionalBoolean(Attributes.LOCKED, false))
                .forEach(StandardTriggers::attemptNormalUnlock);
        // Clear SKIP_NEXT_UNLOCK and STUN_COUNTERS on any controlled permanent that was already unlocked
        player.controlledPermanents().forEach(v -> {
            v.set(Attributes.SKIP_NEXT_UNLOCK, (String) null);
            if (!v.optionalBoolean(Attributes.LOCKED, false)) {
                v.set(Attributes.STUN_COUNTERS, (String) null);
            }
        });
    }

    private static void attemptNormalUnlock(View v) {
        int stuns = v.optionalInteger(Attributes.STUN_COUNTERS, 0);
        if (stuns > 0) {
            // [LSJ 20050114]: Clear STUN_COUNTERS unconditionally during controller's unlock phase
            // so Infernal / SKIP_NEXT_UNLOCK / NO_UNLOCK_IN_TORPOR vampires don't leak stuns to future turns.
            v.set(Attributes.STUN_COUNTERS, (String) null);
        }
        if (v.booleanValue(Card.INFERNAL, false).value()
                || v.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value() > 0
                || v.booleanValue(Attributes.SKIP_NORMAL_UNLOCK, false).value()
                || "100475".equals(v.optionalString(Attributes.CARD_ID).orElse(null))) {
            return;
        }
        if (v.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)) {
            v.set(Attributes.SKIP_NEXT_UNLOCK, (String) null);
            return;
        }
        if (v.region() == Region.TORPOR && v.integerValue(Attributes.NO_UNLOCK_IN_TORPOR, 0).value() > 0) {
            return;
        }
        if (stuns <= 0) {
            Game g = v.game();
            // Riddle Phantastique (101634): minion burns 1 riddle counter instead of unlocking;
            // burn Riddle Phantastique when it has no counters.
            if (g != null) {
                View riddle = v.attachedViews().stream()
                        .filter(att -> att.isInPlay()
                                && !att.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(g, att)
                                && "101634".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                        .findFirst()
                        .orElse(null);
                if (riddle != null) {
                    int remaining = riddle.optionalInteger(Attributes.COUNTERS, 0) - 1;
                    if (remaining <= 0) {
                        riddle.set(Attributes.COUNTERS, 0);
                        StandardGameActions.burnPermanentToAshHeap(g, riddle);
                    } else {
                        riddle.set(Attributes.COUNTERS, remaining);
                    }
                    return;
                }
            }
            // Whispers of the Nictuku (102176): every Nosferatu burns 1 additional blood to unlock
            // during its controller's unlock phase (stays locked if unable to pay).
            if (g != null && CardRequirements.isVampire().test(g, v)
                    && CardRequirements.hasClan(Clan.NOSFERATU).test(g, v)) {
                int whispersTax = (int) g.views()
                        .filter(w -> w.isInPlay()
                                && !w.isAnyContested()
                                && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(g, w)
                                && "102176".equals(w.optionalString(Attributes.CARD_ID).orElse(null)))
                        .count();
                if (whispersTax > 0) {
                    if (v.optionalInteger(Attributes.BLOOD, 0) < whispersTax) {
                        return;
                    }
                    StandardGameActions.payBlood(v, whispersTax);
                }
            }
            v.set(Attributes.LOCKED, false);
            v.set(Attributes.UNLOCKED_NORMALLY_THIS_TURN, true);
        }
    }

    private static void clearTurnStartFlags(Game game, PlayerView player) {
        MarkerLifetimes.expireForPlayer(game, MarkerLifetime.UNLOCK_PHASE_BEGIN_CONTROLLER, player.id());
        MarkerLifetimes.expireAll(game, MarkerLifetime.UNLOCK_PHASE_BEGIN_GLOBAL);
        TimedMinionRestrictions.expireForTurnEnd(game);
        TimedMinionRestrictions.expireForPlayerUnlock(game, player.id());
    }

    private static void resolveUncontestedPermanentsAndTitles(Game game, PlayerView player) {
        game.views()
                .filter(v -> player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(View::isAnyContested)
                .toList()
                .forEach(v -> {
                    if (!game.hasOtherPermanentContender(v)) {
                        // Political Seizure (101416): if target left play without yielding, burn self cleanly.
                        if ("101416".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                && v.optionalId(Attributes.PROXY_CONTEST_TARGET).isPresent()) {
                            v.set(Attributes.PROXY_CONTEST_TARGET, (java.util.UUID) null);
                            StandardGameActions.burnPermanentToAshHeap(game, v);
                            return;
                        }
                        if (v.isContested()) {
                            Region restoreRegion = v.optionalEnum(Attributes.PRE_CONTEST_REGION, Region.class, null);
                            if (restoreRegion == null || restoreRegion == Region.CONTESTED) {
                                restoreRegion = CardRequirements.isMinion().test(game, v)
                                        ? Region.READY : Region.IN_PLAY;
                            }
                            v.set(Attributes.PRE_CONTEST_REGION, (String) null);
                            v.moveTo(restoreRegion);
                            player.reconcile();
                            v.syncProvidedGameActions();
                            // High Museum of Art, Atlanta (100926): gain 4 pool when regaining uncontested control.
                            if (restoreRegion == Region.IN_PLAY
                                    && "100926".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                    && !player.isOusted()
                                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)) {
                                player.set(Attributes.POOL, player.pool() + 4);
                            }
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
                .priority(TriggerPriority.STANDARD)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> game.view().set(Attributes.EDGE_UNLOCK_USED, false))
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
                .effect((game, trigger, context) -> MarkerLifetimes.expireAll(game, MarkerLifetime.UNLOCK_PHASE_END))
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
                            MarkerLifetimes.expireForPlayer(game, MarkerLifetime.MASTER_PHASE_END, player.id());
                        }))
                .build();
    }

    /**
     * Computes the total bonus influence transfers granted to {@code player} by uncontested
     * in-play cards or ready minions they control carrying
     * {@link Attributes#INFLUENCE_BONUS_TRANSFERS} (e.g., {@code Information Highway},
     * {@code Ingrid Rossler}).
     *
     * @param game   the current game instance, may be {@code null}
     * @param player the active Methuselah view, may be {@code null}
     * @return non-negative sum of permanent influence transfer bonuses
     */
    public static int permanentInfluenceTransferBonus(Game game, PlayerView player) {
        if (game == null || player == null) {
            return 0;
        }
        return game.views()
                .filter(v -> !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game, v)
                        && player.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> {
                    Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                    return r == Region.READY || r == Region.IN_PLAY;
                })
                .mapToInt(v -> v.integerValue(Attributes.INFLUENCE_BONUS_TRANSFERS, 0).value())
                .sum();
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
                            int permanentTransferBonus = permanentInfluenceTransferBonus(game, player);
                            int bonusTransfers = player.optionalInteger(Attributes.BONUS_TRANSFERS_THIS_TURN, 0);
                            player.set(Attributes.BONUS_TRANSFERS_THIS_TURN, (String) null);
                            int nextTransfers = game.view().consumeNextInfluenceTransfers()
                                    + permanentTransferBonus
                                    + bonusTransfers;
                            if (player.optionalBoolean(
                                    net.vekn.vtes.cards.crypt.CryptCardsL.LEANDRO_LOSE_TRANSFERS, false)) {
                                player.set(net.vekn.vtes.cards.crypt.CryptCardsL.LEANDRO_LOSE_TRANSFERS, (String) null);
                                player.set(Attributes.TRANSFERS, 0);
                            } else {
                                player.set(Attributes.TRANSFERS, nextTransfers);
                            }
                            StandardGameActions.applyInfluencePhaseArchetypes(game, player);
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
                .priority(TriggerPriority.STANDARD)
                .subjectScope(TriggerSubjectScope.CONTROLLER)
                .matchSubject(true)
                .effect((game, trigger, context) -> trigger.subject(game)
                        .map(v -> v.as(PlayerView.class))
                        .ifPresent(player -> {
                            int bonusDiscards = player.extraDiscardPhaseActions();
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
                            .ifPresent(player -> {
                                lockUnlockedRoys(player);
                                MarkerLifetimes.expireForPlayer(game, MarkerLifetime.DISCARD_PHASE_END_ACTIVE, player.id());
                                MarkerLifetimes.expireForOwner(game, MarkerLifetime.DISCARD_PHASE_END_OWNER, player.id());
                            });
                    game.views().toList().forEach(v -> {
                        if (v.optionalBoolean(Attributes.REPO_MAN_EOT_UNLOCK, false)) {
                            v.set(Attributes.REPO_MAN_EOT_UNLOCK, (String) null);
                            if (v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                    && !v.isAnyContested()) {
                                v.set(Attributes.LOCKED, false);
                            }
                        }
                    });
                    MarkerLifetimes.expireAll(game, MarkerLifetime.DISCARD_PHASE_END_GLOBAL);
                    game.views().toList().forEach(v -> {
                        if (v.optionalInteger(Attributes.FUTURE_ACTION_STEALTH_CHARGES, 0) > 0) {
                            v.set(Attributes.FUTURE_ACTION_STEALTH_CHARGES, (String) null);
                        }
                        if (v.optionalInteger(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, 0) > 0) {
                            v.set(Attributes.EXTRA_BLEED_ACTIONS_THIS_TURN, (String) null);
                        }
                        if (v.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false)) {
                            v.set(Attributes.UNLOCK_AT_END_OF_TURN, (String) null);
                            Region r = v.optionalEnum(Attributes.REGION, Region.class, null);
                            if (!v.isAnyContested() && (r == Region.READY || r == Region.TORPOR)) {
                                v.set(Attributes.LOCKED, false);
                            }
                        }
                    });
                    StandardGameActions.returnEndOfTurnTemporaryControlMinions(game);
                })
                .build();
    }

    private static void lockUnlockedRoys(PlayerView player) {
        player.controlledPermanents().stream()
                .filter(v -> !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(player.game(), v)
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
