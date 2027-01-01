package net.vekn.vtes.views;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.arguments.*;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.model.TriggerMap;
import net.vekn.vtes.triggers.Trigger;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.triggers.TriggerDefinition;

import java.util.*;
import java.util.function.Predicate;

/**
 * Root game-level view representing the overall match state, current turn
 * phase,
 * active player, game window, priority resolution, cancel windows, and player
 * ousting.
 */
public class GameView extends View {
    private List<PlayerView> players;
    private final TriggerMap triggers = TriggerMap.create();

    /**
     * Constructs a new game view for the specified game and game entity ID.
     *
     * @param game   the game instance
     * @param gameId the UUID of the game entity
     */
    public GameView(Game game, UUID gameId) {
        super(game, gameId);
    }

    @Override
    public GameView owner() {
        return game().getView(ownerId(), GameView.class);
    }

    @Override
    public GameView controller() {
        return game().getView(controllerId(), GameView.class);
    }

    /**
     * Retrieves the {@link PlayerView} for a player by their UUID.
     *
     * @param playerId the UUID of the player, must not be null
     * @return the player view
     * @throws EngineInvalidArgumentException if {@code playerId} is null
     */
    public PlayerView player(UUID playerId) {
        TraceContext.of(this, "player")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null");
        return game().getView(playerId, PlayerView.class);
    }

    /**
     * Returns the mandatory UUID of the currently active player whose turn it is.
     *
     * @return the active player UUID
     */
    public UUID activePlayerId() {
        return mandatoryId(Attributes.ACTIVE_PLAYER);
    }

    /**
     * Returns the {@link PlayerView} of the currently active player.
     *
     * @return the active player view
     */
    public PlayerView activePlayer() {
        return player(activePlayerId());
    }

    /**
     * Returns the optional UUID of the winning Methuselah once the game has resolved.
     *
     * @return optional winner player UUID
     */
    public Optional<UUID> winnerId() {
        return optionalId(Attributes.WINNER);
    }

    /**
     * Returns {@code true} if the game has resolved into {@link GameWindow#GAME_OVER}.
     *
     * @return {@code true} when the game is over
     */
    public boolean isGameOver() {
        return currentWindow() == GameWindow.GAME_OVER;
    }

    /**
     * Resolves the Methuselah UUID currently holding impulse or priority across the active
     * engine context in canonical precedence order:
     * <ol>
     * <li>Top-of-stack {@link GameActionView} in {@link GameActionState#GATHERING_ARGUMENTS}
     * with a pending {@link GameActionView#currentArgumentName()} &rarr; its controller;</li>
     * <li>{@link GameWindow#CANCEL_WINDOW} &rarr; {@link #priorityPlayerId()};</li>
     * <li>Active {@link CombatView} &rarr; {@link CombatView#impulsePlayerId()};</li>
     * <li>Active {@link ReferendumView} &rarr; {@link ReferendumView#impulsePlayerId()};</li>
     * <li>Active {@link ActionView} &rarr; {@link ActionView#impulsePlayerId()};</li>
     * <li>Normal turn phase &rarr; {@link #priorityPlayerId()}, falling back to
     * {@link Attributes#ACTIVE_PLAYER}.</li>
     * </ol>
     *
     * @return optional UUID of the Methuselah currently holding impulse or priority
     */
    public Optional<UUID> impulsePlayerId() {
        Optional<UUID> gatheringController = optionalId(Attributes.GAME_ACTION)
                .flatMap(actionId -> game().views()
                        .filter(v -> actionId.equals(v.id()))
                        .filter(GameActionView.class::isInstance)
                        .map(GameActionView.class::cast)
                        .findFirst())
                .filter(ga -> ga.state() == GameActionState.GATHERING_ARGUMENTS)
                .filter(ga -> ga.currentArgumentName().isPresent())
                .map(GameActionView::controllerId);
        if (gatheringController.isPresent()) {
            return gatheringController;
        }
        if (currentWindow() == GameWindow.CANCEL_WINDOW) {
            return priorityPlayerId();
        }
        Optional<CombatView> combat = currentCombat();
        if (combat.isPresent()) {
            return combat.get().impulsePlayerId();
        }
        Optional<ReferendumView> referendum = currentReferendum();
        if (referendum.isPresent()) {
            return referendum.get().impulsePlayerId();
        }
        Optional<ActionView> action = currentAction();
        if (action.isPresent()) {
            return action.get().impulsePlayerId();
        }
        return priorityPlayerId().or(() -> optionalId(Attributes.ACTIVE_PLAYER));
    }

    /**
     * Resolves and returns the {@link PlayerView} currently holding impulse or priority, if any.
     *
     * @return optional impulse player view
     * @see #impulsePlayerId()
     */
    public Optional<PlayerView> impulsePlayer() {
        return impulsePlayerId().map(this::player);
    }

    /**
     * Sets the currently active player by their UUID.
     *
     * @param playerId the UUID of the active player, must not be null
     * @throws EngineInvalidArgumentException if {@code playerId} is null
     */
    public void setActivePlayer(UUID playerId) {
        TraceContext.of(this, "setActivePlayer")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null");
        set(Attributes.ACTIVE_PLAYER, playerId);
    }

    /**
     * Returns the current {@link Phase} of the turn (defaulting to
     * {@link Phase#UNLOCK}).
     *
     * @return the current phase
     */
    public Phase phase() {
        return optionalEnum(Attributes.PHASE, Phase.class, Phase.UNLOCK);
    }

    /**
     * Maps a turn {@link Phase} to its base interactive {@link GameWindow}.
     *
     * @param phase the turn phase, must not be null
     * @return corresponding base game window
     */
    public static GameWindow baseWindowForPhase(Phase phase) {
        Objects.requireNonNull(phase, "Phase is null");
        return switch (phase) {
            case UNLOCK -> GameWindow.UNLOCK_PHASE;
            case MASTER -> GameWindow.MASTER_PHASE;
            case MINION -> GameWindow.MINION_PHASE_ACTION;
            case INFLUENCE -> GameWindow.INFLUENCE_PHASE;
            case DISCARD -> GameWindow.DISCARD_PHASE;
        };
    }

    private static boolean isBasePhaseWindow(GameWindow window) {
        return window == GameWindow.UNLOCK_PHASE
                || window == GameWindow.MASTER_PHASE
                || window == GameWindow.MINION_PHASE_ACTION
                || window == GameWindow.INFLUENCE_PHASE
                || window == GameWindow.DISCARD_PHASE;
    }

    /**
     * Sets the current turn phase, synchronizes the active {@link GameWindow} to that phase's base
     * window, and queues asynchronous {@link net.vekn.vtes.triggers.TriggerType#PHASE_END} and
     * {@link net.vekn.vtes.triggers.TriggerType#PHASE_BEGIN} trigger evaluations when an active
     * Methuselah is assigned.
     *
     * @param phase the new phase, must not be null
     * @throws EngineInvalidArgumentException if {@code phase} is null
     */
    public void setPhase(Phase phase) {
        TraceContext.of(this, "setPhase")
                .argument("phase", phase)
                .requireNonNull(phase, "Phase is null");
        Phase previous = phase();
        Optional<UUID> activeId = optionalId(Attributes.ACTIVE_PLAYER);
        if (previous != phase) {
            clearCurrentMasterLog();
            if (previous == Phase.MASTER) {
                game().views()
                        .filter(v -> v.optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false))
                        .forEach(v -> v.set(Attributes.MATTHEW_MASTER_DISCOUNT_READY, (String) null));
            }
            if (previous == Phase.MINION) {
                activeId.ifPresent(actId -> game().views()
                        .filter(v -> v.optionalId(Attributes.ZONING_BOARD_TARGET).isPresent()
                                && actId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                        .forEach(v -> v.set(Attributes.ZONING_BOARD_TARGET, (UUID) null)));
            }
            if (previous == Phase.INFLUENCE) {
                activeId.filter(game()::hasView).map(this::player).ifPresent(actPlayer -> {
                    actPlayer.set(Attributes.LAST_INFLUENCE_TURN, turnNumber());
                    // Tomb of Rameses III (101987): at end of influence phase, check if blood + counters >= capacity
                    game().views()
                            .filter(v -> v.isInPlay()
                                    && !v.isAnyContested()
                                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                                    && actPlayer.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                    && "101987".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                            .toList()
                            .forEach(tomb -> tomb.optionalId(Attributes.TOMB_RAMESES_TARGET)
                                    .filter(game()::hasView)
                                    .map(game()::getView)
                                    .filter(vamp -> vamp.optionalEnum(Attributes.REGION, Region.class, null) == Region.UNCONTROLLED)
                                    .ifPresent(vamp -> {
                                        int cap = vamp.optionalInteger(Attributes.CAPACITY, 0);
                                        int total = vamp.optionalInteger(Attributes.BLOOD, 0)
                                                + tomb.optionalInteger(Attributes.COUNTERS, 0);
                                        if (cap > 0 && total >= cap
                                                && game().gameActionDefinitions().findById("101987:ready_choice").isPresent()) {
                                            StandardGameActions.openFollowUpPrompt(
                                                    game(), "101987:ready_choice", actPlayer.id(), tomb.id(), null);
                                        }
                                    }));
                });
                game().views()
                        .filter(v -> v.optionalBoolean(Attributes.QUFUR_RETURN_ACTIVE, false)
                                || v.optionalBoolean(Attributes.PAULO_BLOOD_READY, false)
                                || v.optionalBoolean("porphyrionSearchReady", false))
                        .forEach(v -> {
                            if (v.optionalBoolean(Attributes.QUFUR_RETURN_ACTIVE, false)) {
                                v.set(Attributes.QUFUR_RETURN_ACTIVE, (String) null);
                            }
                            if (v.optionalBoolean(Attributes.PAULO_BLOOD_READY, false)) {
                                v.set(Attributes.PAULO_BLOOD_READY, (String) null);
                            }
                            if (v.optionalBoolean("porphyrionSearchReady", false)) {
                                v.set("porphyrionSearchReady", (String) null);
                            }
                        });
            }
            if (activeId.isPresent()) {
                fireTriggers(TriggerContext.phaseEnd(previous, activeId.get()));
            }
        }
        set(Attributes.PHASE, phase);
        set(Attributes.GAME_WINDOW, baseWindowForPhase(phase));
        if (activeId.isPresent()) {
            PlayerView active = player(activeId.get());
            if (phase == Phase.UNLOCK) {
                // [ANK 20200629-2] [LSJ 20091208] [RTR 19951017]: Replace cards delayed until
                // the unlock phase BEFORE unlocking cards or running other unlock-phase triggers.
                if (!active.isOusted() && active.releaseDelayedReplacements(Phase.UNLOCK) > 0
                        && active.hand().size() < active.effectiveHandSize()) {
                    game().queue().push(Events.drawToHandsize(active.id()));
                }
            }
            fireTriggers(TriggerContext.phaseBegin(phase, activeId.get()));
            if (phase == Phase.UNLOCK) {
                active.set(Attributes.TEMP_HAND_SIZE_UNTIL_UNLOCK, 0);
                net.vekn.vtes.effects.standard.StandardGameActions.burnShadowCloaksForPlayer(game(), active.id());
                net.vekn.vtes.effects.standard.StandardGameActions.clearShadowSentinelForPlayer(game(), active.id());
                net.vekn.vtes.effects.standard.StandardGameActions.maybeTriggerGnaeusUnlock(game(), active);
                TimedMinionRestrictions.expireForPlayerUnlock(game(), active.id());
            }
            if (phase == Phase.MASTER && previous != Phase.MASTER) {
                boolean hasTwoBaseMasters = game().views().anyMatch(v ->
                        v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !v.isAnyContested()
                                && active.id().equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                                && v.optionalCard()
                                .map(c -> Boolean.parseBoolean(c.get(Attributes.TWO_BASE_MASTER_PHASE_ACTIONS)))
                                .orElse(false));
                if (hasTwoBaseMasters) {
                    active.set(Attributes.MASTER_ACTIONS, active.masterActions() + 1);
                }
                int bonusMasters = active.optionalInteger(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, 0);
                if (bonusMasters > 0) {
                    active.set(Attributes.MASTER_ACTIONS, active.masterActions() + bonusMasters);
                    active.set(Attributes.BONUS_MASTER_ACTIONS_NEXT_TURN, (String) null);
                }
                int penaltyMasters = active.optionalInteger(Attributes.NEXT_TURN_MASTER_ACTION_PENALTY, 0);
                if (penaltyMasters > 0) {
                    active.set(Attributes.MASTER_ACTIONS, Math.max(0, active.masterActions() - penaltyMasters));
                    active.set(Attributes.NEXT_TURN_MASTER_ACTION_PENALTY, (String) null);
                }
            }
            if (previous == Phase.MINION && phase != Phase.MINION) {
                active.set(Attributes.RECENT_ENTERED_PLAY_MINIONS, (String) null);
            }
            if (phase == Phase.INFLUENCE && previous != Phase.INFLUENCE) {
                game().views()
                        .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.ASH_HEAP
                                && active.id().equals(v.optionalId(Attributes.OWNER).orElse(null))
                                && v.optionalBoolean(Attributes.QUFUR_RETURN_PENDING, false))
                        .forEach(v -> {
                            v.set(Attributes.QUFUR_RETURN_PENDING, (String) null);
                            v.set(Attributes.QUFUR_RETURN_ACTIVE, true);
                            v.syncProvidedGameActions();
                        });
            }
            if (phase == Phase.DISCARD) {
                active.set(Attributes.TEMP_HAND_SIZE_UNTIL_DISCARD, 0);
                game().views()
                        .filter(v -> v.optionalBoolean(Attributes.UNLOCK_NEXT_DISCARD_PHASE, false)
                                || active.id().equals(v.optionalId(Attributes.UNLOCK_YOUR_NEXT_DISCARD_PHASE).orElse(null)))
                        .forEach(v -> {
                            v.set(Attributes.UNLOCK_NEXT_DISCARD_PHASE, (String) null);
                            if (active.id().equals(v.optionalId(Attributes.UNLOCK_YOUR_NEXT_DISCARD_PHASE).orElse(null))) {
                                v.set(Attributes.UNLOCK_YOUR_NEXT_DISCARD_PHASE, (UUID) null);
                            }
                            if (v.region() == Region.READY
                                    && !v.isAnyContested()
                                    && v.optionalBoolean(Attributes.LOCKED, false)) {
                                v.set(Attributes.LOCKED, false);
                            }
                        });
            }
            if (phase != Phase.UNLOCK && !active.isOusted() && active.releaseDelayedReplacements(phase) > 0
                    && active.hand().size() < active.effectiveHandSize()) {
                game().queue().push(Events.drawToHandsize(active.id()));
            }
        }
    }

    /**
     * Returns the current {@link GameWindow}.
     *
     * @return the current game window
     */
    public GameWindow currentWindow() {
        return optionalEnum(Attributes.GAME_WINDOW, GameWindow.class, GameWindow.UNLOCK_PHASE);
    }

    /**
     * Sets the current game window.
     *
     * @param window the game window, must not be null
     * @throws EngineInvalidArgumentException if {@code window} is null
     */
    public void setWindow(GameWindow window) {
        TraceContext.of(this, "setWindow")
                .argument("window", window)
                .requireNonNull(window, "GameWindow is null");
        set(Attributes.GAME_WINDOW, window);
    }

    /**
     * Returns {@code true} if any non-ousted player currently has an unresolved mandatory game action.
     *
     * @return {@code true} if at least one mandatory game action is usable
     */
    public boolean hasMandatoryGameActions() {
        List<PlayerView> activeList = players != null ? players : fetchPlayers();
        return activeList.stream()
                .filter(p -> !p.isOusted())
                .anyMatch(PlayerView::hasMandatoryGameActions);
    }

    /**
     * Returns {@code true} if no sub-window/action is open, the game is in a normal phase window,
     * and no player has unresolved mandatory game actions.
     *
     * @return {@code true} if the current phase may end
     */
    public boolean canEndCurrentPhase() {
        return currentGameAction().isEmpty()
                && currentAction().isEmpty()
                && currentCombat().isEmpty()
                && currentReferendum().isEmpty()
                && isBasePhaseWindow(currentWindow())
                && !hasMandatoryGameActions();
    }

    /**
     * Returns {@code true} when {@code player} is restricted to mandatory top-level actions during
     * {@link Phase#MINION} (no open game/minion/combat/referendum stack and player has usable mandatory actions).
     *
     * @param player the player view to test, may be null
     * @return {@code true} if only mandatory actions are legal for {@code player} right now
     */
    public boolean isMinionMandatoryOnly(PlayerView player) {
        return player != null
                && !player.isOusted()
                && phase() == Phase.MINION
                && currentGameAction().isEmpty()
                && currentAction().isEmpty()
                && currentCombat().isEmpty()
                && currentReferendum().isEmpty()
                && player.hasMandatoryGameActions();
    }

    /**
     * Advances the game to the next phase in the standard turn order:
     * UNLOCK -> MASTER -> MINION -> INFLUENCE -> DISCARD -> (next turn).
     *
     * @throws EngineInvalidArgumentException if any player still has unresolved mandatory game actions
     */
    public void nextPhase() {
        Phase current = phase();
        TraceContext.of(this, "nextPhase")
                .argument("phase", current)
                .require(() -> !hasMandatoryGameActions(),
                        "Cannot end phase ${phase}: mandatory game actions remain");
        switch (current) {
            case UNLOCK -> setPhase(Phase.MASTER);
            case MASTER -> setPhase(Phase.MINION);
            case MINION -> setPhase(Phase.INFLUENCE);
            case INFLUENCE -> setPhase(Phase.DISCARD);
            case DISCARD -> game().queue().push(Events.endOfTurn(activePlayerId()));
        }
    }

    /**
     * Advances the turn to the active player's prey, resets the phase to {@link Phase#UNLOCK},
     * and queues {@code PHASE_END} for the outgoing player before {@code PHASE_BEGIN} for the
     * incoming player.
     */
    public void nextTurn() {
        PlayerView outgoing = activePlayer();
        Phase outgoingPhase = phase();
        fireTriggers(TriggerContext.phaseEnd(outgoingPhase, outgoing.id()));
        set(Attributes.LOUP_PLAYED_THIS_TURN, (String) null);
        set(Attributes.LAST_INFLUENCE_READY_VAMP, (UUID) null);
        set(Attributes.INFLUENCE_SCARCE_PAID, (String) null);
        outgoing.set(Attributes.LAST_TURN_NUMBER, turnNumber());
        outgoing.set(Attributes.RECENT_BLEEDERS, (String) null);
        outgoing.set(Attributes.RECENT_BLEED_GT1_MINIONS, (String) null);
        outgoing.set(Attributes.BLED_FOR_3_SINCE_LAST_TURN, (String) null);
        outgoing.set(Attributes.BURNED_NON_RED_LIST_VAMP_SINCE_LAST_TURN, (String) null);
        outgoing.set(Attributes.RECENT_DIABLERIE_VAMPIRES, (String) null);
        outgoing.set(Attributes.RECENT_SUCCESSFUL_HUNT_VAMPIRES, (String) null);
        outgoing.set(Attributes.RECENT_DIABLERIE_CLANS, (String) null);
        outgoing.set(Attributes.RECENT_BURNED_FROM_PLAY, (String) null);
        outgoing.set(Attributes.POWERBASE_LA_DISCARD_USES, (String) null);
        outgoing.set(Attributes.POWERBASE_LA_UNLOCK_PENDING, (String) null);
        int temptationDebt = outgoing.optionalInteger(Attributes.TEMPTATION_DEBT, 0);
        if (outgoingPhase == Phase.DISCARD && temptationDebt > 0 && !outgoing.isOusted()) {
            StandardGameActions.payPool(game(), outgoing, 1);
            int remainingDebt = temptationDebt - 1;
            outgoing.set(Attributes.TEMPTATION_DEBT, remainingDebt > 0 ? Integer.toString(remainingDebt) : null);
        }
        net.vekn.vtes.effects.standard.StandardGameActions.burnAllInPlayLoups(game());
        StandardGameActions.returnTemporaryControlMinions(game());
        TimedMinionRestrictions.expireForTurnEnd(game());
        // Release "Do not replace until after the current turn" cards (e.g. Sonar) for all active players
        List<PlayerView> allPlayers = players();
        if (allPlayers != null) {
            for (PlayerView pv : allPlayers) {
                if (!pv.isOusted() && pv.releaseDelayedEndOfTurnReplacements() > 0
                        && pv.hand().size() < pv.effectiveHandSize()) {
                    game().queue().push(Events.drawToHandsize(pv.id()));
                }
            }
        }
        UUID lastStandNext = optionalId(Attributes.LAST_STAND_NEXT_PLAYER).orElse(null);
        set(Attributes.LAST_STAND_NEXT_PLAYER, (UUID) null);
        UUID incomingId = (lastStandNext != null && game().hasView(lastStandNext)
                && !player(lastStandNext).isOusted())
                ? lastStandNext
                : (optionalBoolean(Attributes.PLAY_DIRECTION_REVERSED, false)
                        ? outgoing.predatorId()
                        : outgoing.preyId());
        set(Attributes.ROUND, optionalInteger(Attributes.ROUND, 1) + 1);
        set(Attributes.ACTIVE_PLAYER, incomingId);
        if (Optional.of(incomingId).equals(optionalId(Attributes.SUNSET_STRIP_HUNT_OWNER))) {
            set(Attributes.SUNSET_STRIP_HUNT_STEALTH, (String) null);
            set(Attributes.SUNSET_STRIP_HUNT_OWNER, (UUID) null);
        }
        set(Attributes.PHASE, Phase.UNLOCK);
        set(Attributes.GAME_WINDOW, baseWindowForPhase(Phase.UNLOCK));
        PlayerView incoming = player(incomingId);
        // [ANK 20200629-2] [LSJ 20091208] [RTR 19951017]: Replace cards delayed until
        // the unlock phase BEFORE unlocking cards or running other unlock-phase triggers.
        if (!incoming.isOusted() && incoming.releaseDelayedReplacements(Phase.UNLOCK) > 0
                && incoming.hand().size() < incoming.effectiveHandSize()) {
            game().queue().push(Events.drawToHandsize(incoming.id()));
        }
        // Malkavian Dementia (101150) [ANK 20200629-2] [LSJ 20010119]: Return temporarily stolen
        // minions at the start of the stealer's next unlock phase before unlocking/contests.
        returnUnlockTemporaryControlMinions(incomingId);
        fireTriggers(TriggerContext.phaseBegin(Phase.UNLOCK, incomingId));
        net.vekn.vtes.effects.standard.StandardGameActions.burnShadowCloaksForPlayer(game(), incomingId);
        net.vekn.vtes.effects.standard.StandardGameActions.clearShadowSentinelForPlayer(game(), incomingId);
        TimedMinionRestrictions.expireForPlayerUnlock(game(), incomingId);
    }

    private void returnUnlockTemporaryControlMinions(UUID incomingPlayerId) {
        if (incomingPlayerId == null) {
            return;
        }
        List<View> returning = game().views()
                .filter(v -> incomingPlayerId.equals(v.optionalId(Attributes.UNLOCK_RETURN_ON_CONTROLLER).orElse(null)))
                .toList();
        for (View minion : returning) {
            UUID origCtrlId = minion.optionalId(Attributes.UNLOCK_RETURN_TO).orElse(null);
            minion.set(Attributes.UNLOCK_RETURN_TO, (UUID) null);
            minion.set(Attributes.UNLOCK_RETURN_ON_CONTROLLER, (UUID) null);
            if (!minion.isInPlay() && !minion.isAnyContested()) {
                continue;
            }
            if (origCtrlId == null || !game().hasView(origCtrlId) || player(origCtrlId).isOusted()) {
                // [ANK 20181110]: Original controller ousted -> remove from game.
                minion.burn(Region.REMOVED);
            } else if (!origCtrlId.equals(minion.optionalId(Attributes.CONTROLLER).orElse(null))) {
                StandardGameActions.transferPermanentControl(game(), minion, player(origCtrlId));
            }
        }
    }

    /**
     * Returns the monotonic 1-based game turn counter ({@link Attributes#ROUND}).
     *
     * @return current 1-based turn number
     */
    public int turnNumber() {
        return optionalInteger(Attributes.ROUND, 1);
    }

    /**
     * Records that {@code minionId} successfully bled {@code victim} since {@code victim}'s last
     * turn ({@code The Treatment} {@code 102017}, {@code [LSJ 20020429]}).
     *
     * @param victim   bled Methuselah view
     * @param minionId acting minion UUID
     */
    public static void recordRecentBleeder(PlayerView victim, UUID minionId) {
        if (victim == null || minionId == null) {
            return;
        }
        String raw = victim.optionalString(Attributes.RECENT_BLEEDERS).orElse("");
        String idStr = minionId.toString();
        for (String token : raw.split(",")) {
            if (idStr.equals(token.trim())) {
                return;
            }
        }
        victim.set(Attributes.RECENT_BLEEDERS, raw.isBlank() ? idStr : raw + "," + idStr);
    }

    /**
     * Records that {@code minionId} successfully bled {@code victim} for more than {@code 1} pool
     * since {@code victim}'s last turn ({@code Retribution} {@code 101619}, {@code [LSJ 20020429]}).
     *
     * @param victim   bled Methuselah view
     * @param minionId acting minion UUID
     */
    public static void recordRecentBleedGt1(PlayerView victim, UUID minionId) {
        if (victim == null || minionId == null || victim.isOusted()) {
            return;
        }
        appendUniqueUuidCsv(victim, Attributes.RECENT_BLEED_GT1_MINIONS, minionId);
    }

    /**
     * Records that {@code vampireId} committed diablerie since each active Methuselah's last turn
     * ({@code Rogue} {@code 101647}, {@code [LSJ 20020429]}).
     *
     * @param game      active game
     * @param vampireId diablerizing vampire UUID
     */
    public static void recordRecentDiablerie(Game game, UUID vampireId) {
        if (game == null || vampireId == null) {
            return;
        }
        List<PlayerView> all = game.view().players();
        if (all == null) {
            return;
        }
        for (PlayerView pv : all) {
            if (!pv.isOusted()) {
                appendUniqueUuidCsv(pv, Attributes.RECENT_DIABLERIE_VAMPIRES, vampireId);
            }
        }
    }

    /**
     * Records that {@code vampireId} successfully gained blood from hunting since each active
     * Methuselah's last turn ended ({@code Songs of the Distant Vitae [QUI]} {@code 101828},
     * {@code [LSJ 20050720-2]}, {@code [LSJ 20020429]}).
     *
     * @param game      active game
     * @param vampireId hunting vampire UUID
     */
    public static void recordRecentSuccessfulHunt(Game game, UUID vampireId) {
        if (game == null || vampireId == null) {
            return;
        }
        List<PlayerView> all = game.view().players();
        if (all == null) {
            return;
        }
        for (PlayerView pv : all) {
            if (!pv.isOusted()) {
                appendUniqueUuidCsv(pv, Attributes.RECENT_SUCCESSFUL_HUNT_VAMPIRES, vampireId);
            }
        }
    }

    /**
     * Records that {@code vampireId} diablerized a victim of {@code victimClanName} since each
     * active Methuselah's last turn ({@code Community Justice} {@code 100387}, {@code [LSJ 20020429]}).
     *
     * @param game           active game
     * @param vampireId      diablerizing vampire UUID
     * @param victimClanName evaluated clan name of the diablerized victim, may be {@code null}
     */
    public static void recordRecentDiablerieClan(Game game, UUID vampireId, String victimClanName) {
        if (game == null || vampireId == null || victimClanName == null || victimClanName.isBlank()) {
            return;
        }
        String token = vampireId + ":" + victimClanName.trim();
        List<PlayerView> all = game.view().players();
        if (all == null) {
            return;
        }
        for (PlayerView pv : all) {
            if (!pv.isOusted()) {
                appendUniqueTokenCsv(pv, Attributes.RECENT_DIABLERIE_CLANS, token);
            }
        }
    }

    /**
     * Records that {@code entityId} (controlled by {@code previousControllerId}) was burned from
     * play since each active Methuselah's last turn ({@code Compel the Spirit} {@code 100388},
     * {@code Daemonic Possession} {@code 100486}, {@code [LSJ 20020429]}).
     *
     * @param game                 active game
     * @param entityId             burned minion or retainer UUID
     * @param previousControllerId controller UUID right before being burned
     */
    public static void recordRecentBurnedFromPlay(Game game, UUID entityId, UUID previousControllerId) {
        if (game == null || entityId == null || previousControllerId == null) {
            return;
        }
        String token = entityId + ":" + previousControllerId;
        List<PlayerView> all = game.view().players();
        if (all == null) {
            return;
        }
        for (PlayerView pv : all) {
            if (!pv.isOusted()) {
                appendUniqueTokenCsv(pv, Attributes.RECENT_BURNED_FROM_PLAY, token);
            }
        }
    }

    /**
     * Records that {@code vampireId} entered play since each active Methuselah's last minion phase
     * ({@code Chameleon} {@code 100320}, excluding merges per {@code [PIB 20150728]}).
     *
     * @param game      active game
     * @param vampireId vampire UUID entering play
     */
    public static void recordVampireEnteredPlaySinceMinionPhase(Game game, UUID vampireId) {
        if (game == null || vampireId == null || !game.hasView(game.id())) {
            return;
        }
        List<PlayerView> all = game.view().players();
        if (all == null) {
            return;
        }
        for (PlayerView pv : all) {
            if (!pv.isOusted()) {
                appendUniqueUuidCsv(pv, Attributes.RECENT_ENTERED_PLAY_MINIONS, vampireId);
            }
        }
    }

    private static void appendUniqueTokenCsv(View target, String attribute, String token) {
        String existing = target.optionalString(attribute).orElse("");
        if (existing.isBlank()) {
            target.set(attribute, token);
            return;
        }
        for (String part : existing.split(",")) {
            if (token.equalsIgnoreCase(part.trim())) {
                return;
            }
        }
        target.set(attribute, existing + "," + token);
    }

    private static void appendUniqueUuidCsv(View target, String attribute, UUID id) {
        String token = id.toString();
        String existing = target.optionalString(attribute).orElse("");
        if (existing.isBlank()) {
            target.set(attribute, token);
            return;
        }
        for (String part : existing.split(",")) {
            if (token.equals(part.trim())) {
                return;
            }
        }
        target.set(attribute, existing + "," + token);
    }

    /**
     * Returns the current monotonic outbound message sequence counter persisted on this game
     * ({@code 0L} before any outbound broadcast has occurred).
     *
     * @return current non-negative message sequence number
     */
    public long messageSequence() {
        return optionalString(Attributes.MESSAGE_SEQUENCE)
                .map(Long::parseLong)
                .orElse(0L);
    }

    /**
     * Increments and persists {@link Attributes#MESSAGE_SEQUENCE} directly on the underlying game
     * entity without marking this view dirty, so monotonic sequence numbers survive JSON save/reload
     * without triggering synthetic {@link net.vekn.vtes.client.ClientGame} deltas.
     *
     * @return the newly allocated monotonic sequence number ({@code >= 1})
     */
    public long advanceMessageSequence() {
        long next = messageSequence() + 1L;
        getEntity().set(Attributes.MESSAGE_SEQUENCE, Long.toString(next));
        return next;
    }

    @Override
    protected boolean typeAssert() {
        return getEntity().type().equals(EntityType.GAME);
    }

    /**
     * Creates and registers a new {@link GameActionView} from a
     * {@link ChooseGameAction} message,
     * nesting it as a child of the current action if one exists on the stack.
     *
     * @param message the action selection message, must not be null
     * @return the created game action view
     * @throws EngineInvalidArgumentException if {@code message} is null, the action
     *                                        is not assignable/usable,
     *                                        a hand-card subject or provider is not
     *                                        controlled by
     *                                        {@code message.playerId()},
     *                                        or a new {@link GameActionType#ACTION}
     *                                        is initiated while another minion
     *                                        action is already active
     * @throws EngineNoSuchElementException   if {@code actionId} is missing or not
     *                                        registered, or if
     *                                        {@code message.playerId()},
     *                                        {@code message.subjectId()}, or
     *                                        {@code message.providerId()} does not
     *                                        exist
     */
    public GameActionView newGameAction(ChooseGameAction message) {
        TraceContext context = TraceContext.of(this, "newGameAction")
                .argument("message", message)
                .requireNonNull(message, "Message is null");

        UUID actionEntityId = UUID.randomUUID();
        String actionId = message.actionId();
        context.argument("actionId", actionId);
        if (actionId == null || actionId.isEmpty()) {
            throw context.noSuchElement("GameActionDefinition is missing").build();
        }
        GameActionDefinition def;
        try {
            def = game().gameActionDefinitions().byId(actionId);
        } catch (NoSuchElementException e) {
            throw context.noSuchElement("GameActionDefinition '${actionId}' not found")
                    .cause(e)
                    .build();
        }

        UUID controllerId = message.playerId();
        View playerView = game().getView(controllerId);
        View subjectView = message.subjectId() != null ? game().getView(message.subjectId()) : null;
        if (subjectView != null && subjectView.type() == EntityType.CARD
                && subjectView.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND) {
            context.require(() -> controllerId.equals(subjectView.controllerId()),
                    "Player does not control subject card in hand");
        }
        View providerView = message.providerId() != null ? game().getView(message.providerId()) : null;
        if (providerView != null && providerView.type() == EntityType.CARD
                && providerView.optionalEnum(Attributes.REGION, Region.class, null) == Region.HAND) {
            context.require(() -> controllerId.equals(providerView.controllerId()),
                    "Player does not control provider card in hand");
        }
        if (def.type() == GameActionType.ACTION) {
            context.require(() -> currentAction().isEmpty(),
                    "Cannot initiate a new minion action while another action is active");
        }

        View usabilityTarget;
        if (subjectView != null && def.isAssignable(game(), subjectView)) {
            usabilityTarget = subjectView;
        } else if (providerView != null && def.isAssignable(game(), providerView)) {
            usabilityTarget = providerView;
        } else {
            usabilityTarget = playerView;
        }
        View resolvedProvider = providerView != null ? providerView : usabilityTarget;
        if (def.type() == GameActionType.ACTION) {
            Optional<String> prohibition = net.vekn.vtes.effects.ActionModifier
                    .actionDefinitionProhibitionReason(game(), usabilityTarget, actionId);
            if (prohibition.isPresent()) {
                throw context.invalidArgument(prohibition.get()).build();
            }
        }
        context.require(() -> def.isAssignable(game(), usabilityTarget)
                        && def.isUsable(game(), resolvedProvider, usabilityTarget),
                "GameAction '${actionId}' is not usable");
        if (playerView instanceof PlayerView actingPlayer
                && actingPlayer.optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0) > 0) {
            context.require(() -> "100903:bottom".equals(actionId)
                            || def.drawRole() != DrawActionRole.NONE,
                    "Must finish returning cards to the bottom of the library for Heart of Nizchetus first");
        }
        if (playerView instanceof PlayerView actingPlayer && isMinionMandatoryOnly(actingPlayer)) {
            context.require(() -> def.isMandatory(game(), resolvedProvider, usabilityTarget),
                    "GameAction '${actionId}' cannot be chosen while mandatory game actions remain in MINION phase");
        }
        if (def.type() == GameActionType.ACTION
                && net.vekn.vtes.effects.standard.StandardGameActions.isElenMandatoryBleedCondition(game(), usabilityTarget)
                && usabilityTarget.isUsedThisTurn("bleed_action")) {
            throw context.invalidArgument(
                    "Elen Kamjian must bleed but has already performed a bleed action this turn").build();
        }

        Entity.Builder builder = Entity.builder()
                .id(actionEntityId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, controllerId)
                .attribute(Attributes.CONTROLLER, controllerId)
                .attribute(Attributes.GAME_ACTION_ID, actionId)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, "0");

        if (message.subjectId() != null) {
            builder.attribute(Attributes.SUBJECT, message.subjectId().toString());
        }
        if (message.providerId() != null) {
            builder.attribute(Attributes.PROVIDER, message.providerId().toString());
        }

        optionalId(Attributes.GAME_ACTION).ifPresent(parentActionId -> {
            builder.attribute(Attributes.PARENT, parentActionId.toString());
        });

        boolean cancellable = def.drawRole() == DrawActionRole.NONE
                && def.type() != GameActionType.PAY_COST
                && def.type() != GameActionType.REFERENDUM
                && !StandardGameActions.CHOOSE_DRAW_REPLACEMENT.equals(actionId)
                && !StandardGameActions.FRAGMENT_DISCARD.equals(actionId)
                && !StandardGameActions.GAME_OF_MALKAV_CHOOSE.equals(actionId)
                && !StandardGameActions.GOLCONDA_CANCEL_PROMPT.equals(actionId)
                && !net.vekn.vtes.effects.CardCostCalculator.PAY_COST_ACTION_ID.equals(actionId);
        if (cancellable) {
            builder.attribute(Attributes.CANCELLABLE_DURING_ARGUMENTS, "true");
        }

        Entity actionEntity = builder.build();
        game().registerEntity(actionEntity);

        set(Attributes.GAME_ACTION, actionEntityId);

        GameActionView actionView = game().getView(actionEntityId, GameActionView.class);
        actionView.initGameAction();
        if (!game().hasView(actionEntityId)) {
            return actionView;
        }
        if (def.type() == GameActionType.ACTION
                && usabilityTarget != null
                && Optional.of(usabilityTarget.id()).equals(optionalId(Attributes.ENKIL_COG_ACTION_MINION))) {
            set(Attributes.ENKIL_COG_ACTION_MINION, (UUID) null);
        }
        if (providerView instanceof CardView playedCardView) {
            if (playedCardView.optionalBoolean(Attributes.ECHO_OF_HARMONIES_HELD, false)) {
                playedCardView.set(Attributes.ECHO_OF_HARMONIES_HELD, (String) null);
                playedCardView.set(Attributes.ATTACHED_TO, (UUID) null);
            }
            if (playedCardView.optionalBoolean(Attributes.MASSASSI_STOWED_CARD, false)) {
                playedCardView.set(Attributes.MASSASSI_STOWED_CARD, (String) null);
                playedCardView.set(Attributes.ATTACHED_TO, (UUID) null);
            }
            currentAction().ifPresent(act -> {
                if (usabilityTarget != null && act.actingMinionId().equals(usabilityTarget.id())) {
                    act.recordCardPlayedByActor(playedCardView.id());
                }
            });
            currentCombat().ifPresent(combat -> {
                if (usabilityTarget != null
                        && def.type() == GameActionType.COMBAT
                        && usabilityTarget.attachedViews().stream().anyMatch(att -> att.isInPlay()
                        && !att.isContested()
                        && "100820".equals(att.optionalString(Attributes.CARD_ID).orElse(null)))
                        && playedCardView.card().get(net.vekn.vtes.cards.Disciplines.POTENCE) != null) {
                    combat.set(Attributes.GHOULED_POT_STRIKE_USED, true);
                }
            });
        }
        recordActionLog(actionView);
        return actionView;
    }

    /**
     * Records a serialized {@link ActionLogView} entry for the given {@link GameActionView},
     * linking it under its explicit parent log, stacked parent game action, active master card,
     * or active minion action as appropriate. Safe to call multiple times (no-op if already logged).
     *
     * @param actionView the initialized game action view to log
     */
    public void recordActionLog(GameActionView actionView) {
        Objects.requireNonNull(actionView, "actionView is null");
        if (actionView.optionalId(Attributes.ACTION_LOG_ID).isPresent()) {
            return;
        }
        GameActionDefinition def = actionView.definition();
        String defId = def.id();
        if (def.drawRole() != DrawActionRole.NONE
                || StandardGameActions.CHOOSE_DRAW_REPLACEMENT.equals(defId)
                || StandardGameActions.PASS_CANCEL_PRIORITY.equals(defId)
                || StandardGameActions.TRUE_LOVES_FACE_CANCEL.equals(defId)
                || StandardGameActions.CROCODILES_TONGUE_CANCEL.equals(defId)
                || StandardGameActions.FALSE_RESONANCE_ACTIVATE_CANCEL.equals(defId)
                || StandardGameActions.END_PHASE.equals(defId)
                || StandardGameActions.PAY_REMAINING_COST.equals(defId)
                || net.vekn.vtes.effects.CardCostCalculator.PAY_COST_ACTION_ID.equals(defId)) {
            return;
        }

        UUID parentLogId = actionView.optionalId(Attributes.PARENT_LOG_ID)
                .or(() -> actionView.optionalId(Attributes.PARENT)
                        .flatMap(parentId -> game().views()
                                .filter(v -> parentId.equals(v.id()))
                                .findFirst())
                        .flatMap(parent -> parent.optionalId(Attributes.ACTION_LOG_ID)))
                .orElse(null);

        if (parentLogId == null
                && def.type() != GameActionType.ACTION
                && def.type() != GameActionType.MASTER) {
            parentLogId = optionalId(Attributes.CURRENT_MASTER_LOG_ID)
                    .or(() -> optionalId(Attributes.CURRENT_ACTION_LOG_ID))
                    .or(() -> currentCombat().flatMap(c -> c.optionalId(Attributes.ACTION_LOG_ID)))
                    .or(() -> currentReferendum().flatMap(r -> r.optionalId(Attributes.ACTION_LOG_ID)))
                    .orElse(null);
        }

        UUID playerId = actionView.controllerId();
        String playerName = game().views()
                .filter(v -> playerId.equals(v.id()) && v instanceof PlayerView)
                .findFirst()
                .flatMap(v -> v.optionalString(Attributes.PLAYER_NAME))
                .orElse("Player");

        View subjectView = actionView.subject().orElse(null);
        View providerView = actionView.provider().orElse(null);

        UUID minionId = null;
        String minionName = null;
        boolean hiddenSubject = isHiddenCardRegion(subjectView);
        boolean hiddenProvider = isHiddenCardRegion(providerView);
        if (!hiddenSubject
                && subjectView != null
                && (subjectView instanceof MinionView || CardRequirements.isMinion().test(game(), subjectView))) {
            minionId = subjectView.id();
            minionName = subjectView.optionalCard().map(Card::name).orElse(null);
        }

        String cardId = null;
        String cardName = null;
        if (!hiddenProvider && providerView != null && !providerView.id().equals(minionId)
                && providerView.optionalCard().isPresent()) {
            Card card = providerView.optionalCard().get();
            cardId = card.id();
            cardName = card.name();
        } else if (!hiddenSubject && subjectView != null && subjectView.optionalCard().isPresent() && minionId == null) {
            Card card = subjectView.optionalCard().get();
            cardId = card.id();
            cardName = card.name();
        }
        String label = cardName != null ? cardName : def.name();

        int seq = optionalInteger(Attributes.ACTION_LOG_SEQUENCE, 0) + 1;
        set(Attributes.ACTION_LOG_SEQUENCE, seq);

        UUID logId = UUID.randomUUID();
        Entity.Builder logBuilder = Entity.builder()
                .id(logId)
                .type(EntityType.ACTION_LOG)
                .attribute(Attributes.OWNER, id())
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.INDEX, seq)
                .attribute(Attributes.ROUND, optionalInteger(Attributes.ROUND, 1))
                .attribute(Attributes.PHASE, phase())
                .attribute(Attributes.ACTION_TYPE, def.type())
                .attribute(Attributes.GAME_ACTION_ID, defId)
                .attribute(Attributes.LOG_LABEL, label)
                .attribute(Attributes.PLAYER_NAME, playerName);

        if (parentLogId != null) {
            logBuilder.attribute(Attributes.PARENT, parentLogId);
        }
        if (cardId != null) {
            logBuilder.attribute(Attributes.CARD_ID, cardId);
        }
        if (minionId != null) {
            logBuilder.attribute(Attributes.ACTING_MINION, minionId);
        }
        if (minionName != null) {
            logBuilder.attribute(Attributes.MINION_NAME, minionName);
        }
        String discsDetail = def.requiredDisciplines().stream()
                .map(d -> "[" + d + "]")
                .collect(java.util.stream.Collectors.joining(""));
        if (!discsDetail.isEmpty()) {
            logBuilder.attribute(Attributes.LOG_DETAIL, discsDetail);
        } else {
            actionView.optionalString(Attributes.EFFECT_LEVEL)
                    .ifPresent(level -> logBuilder.attribute(Attributes.LOG_DETAIL, level));
        }

        game().registerEntity(logBuilder.build());
        actionView.set(Attributes.ACTION_LOG_ID, logId);
        if (def.type() == GameActionType.ACTION) {
            set(Attributes.CURRENT_ACTION_LOG_ID, logId);
            if (parentLogId == null) {
                clearCurrentMasterLog();
            }
        } else if (parentLogId == null && def.type() == GameActionType.MASTER) {
            set(Attributes.CURRENT_MASTER_LOG_ID, logId);
        }
    }

    /**
     * Static {@link Attributes#GAME_ACTION_ID} value identifying in-game chat entries stored in the
     * persisted {@link EntityType#ACTION_LOG} history.
     */
    public static final String CHAT_LOG_ACTION_ID = "game_chat";

    /**
     * Records a serialized {@link ActionLogView} entry for a player's in-game chat message so that
     * chat history is persisted inside the match snapshot and interleaved chronologically with game
     * actions.
     *
     * @param sender seated player posting the message, must not be null
     * @param text   trimmed chat message text, must not be null or blank
     * @return the newly recorded {@link ActionLogView}
     */
    public ActionLogView recordChatLog(PlayerView sender, String text) {
        Objects.requireNonNull(sender, "sender is null");
        Objects.requireNonNull(text, "text is null");
        String trimmed = text.replace("\r\n", "\n").replace('\r', '\n').trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Chat message must not be blank");
        }
        int seq = optionalInteger(Attributes.ACTION_LOG_SEQUENCE, 0) + 1;
        set(Attributes.ACTION_LOG_SEQUENCE, seq);

        String playerName = sender.optionalString(Attributes.PLAYER_NAME).orElse("Player");
        UUID logId = UUID.randomUUID();
        Entity entity = Entity.builder()
                .id(logId)
                .type(EntityType.ACTION_LOG)
                .attribute(Attributes.OWNER, id())
                .attribute(Attributes.CONTROLLER, sender.id())
                .attribute(Attributes.INDEX, seq)
                .attribute(Attributes.ROUND, optionalInteger(Attributes.ROUND, 1))
                .attribute(Attributes.PHASE, phase())
                .attribute(Attributes.ACTION_TYPE, GameActionType.USE)
                .attribute(Attributes.GAME_ACTION_ID, CHAT_LOG_ACTION_ID)
                .attribute(Attributes.LOG_LABEL, trimmed)
                .attribute(Attributes.PLAYER_NAME, playerName)
                .attribute(Attributes.LOG_DETAIL, Long.toString(System.currentTimeMillis()))
                .build();
        game().registerEntity(entity);
        return game().getView(logId, ActionLogView.class);
    }

    /**
     * Clears the active root master log reference on this game view, if set.
     */
    public void clearCurrentMasterLog() {
        optionalId(Attributes.CURRENT_MASTER_LOG_ID).ifPresent(ignored -> {
            getEntity().set(Attributes.CURRENT_MASTER_LOG_ID, null);
            markDirty();
        });
    }

    /**
     * Clears the active root master log reference if it matches {@code logId}.
     *
     * @param logId the log entry UUID to compare against
     */
    public void clearCurrentMasterLogIfMatches(UUID logId) {
        if (logId != null && optionalId(Attributes.CURRENT_MASTER_LOG_ID).map(logId::equals).orElse(false)) {
            clearCurrentMasterLog();
        }
    }

    /**
     * Appends {@code detail} to the specified {@link ActionLogView}'s {@link Attributes#LOG_DETAIL}
     * unless {@code detail} is blank or already present as a segment.
     *
     * @param logId  the target {@link ActionLogView} entity UUID
     * @param detail detail text to append
     */
    public void appendActionLogDetail(UUID logId, String detail) {
        if (logId == null || detail == null || detail.isBlank()) {
            return;
        }
        String trimmed = detail.trim();
        game().views()
                .filter(v -> logId.equals(v.id()) && v instanceof ActionLogView)
                .map(ActionLogView.class::cast)
                .findFirst()
                .ifPresent(logView -> {
                    String existing = logView.detail().orElse(null);
                    if (existing == null || existing.isBlank()) {
                        logView.set(Attributes.LOG_DETAIL, trimmed);
                        return;
                    }
                    if (existing.equals(trimmed)
                            || existing.startsWith(trimmed + " · ")
                            || existing.endsWith(" · " + trimmed)
                            || existing.contains(" · " + trimmed + " · ")) {
                        return;
                    }
                    logView.set(Attributes.LOG_DETAIL, existing + " · " + trimmed);
                });
    }

    /**
     * Appends {@code detail} to the active top-level action log entry's {@link Attributes#LOG_DETAIL}.
     *
     * @param detail detail text to append (ignored if null or blank)
     */
    public void appendCurrentActionLogDetail(String detail) {
        if (detail == null || detail.isBlank()) {
            return;
        }
        optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .ifPresent(logId -> appendActionLogDetail(logId, detail));
    }

    /**
     * Formats gathered {@link GameActionArgument} values on {@code actionView} into concise
     * human-readable detail segments (resolving entity names while redacting hidden regions)
     * and appends them to the action's {@link ActionLogView}. Idempotent per game action.
     *
     * @param actionView the game action view whose gathered arguments should be summarized
     */
    public void enrichActionLogFromArguments(GameActionView actionView) {
        enrichActionLogFromArguments(actionView, false);
    }

    /**
     * Formats gathered {@link GameActionArgument} values on {@code actionView} into concise
     * human-readable detail segments (resolving entity names while redacting hidden regions)
     * and appends them to the action's {@link ActionLogView}. When {@code refreshRedacted} is
     * {@code true}, previously redacted hidden-region placeholders (such as {@code "hand card"})
     * are replaced with resolved public card names if the card moved to a public region during
     * evaluation.
     *
     * @param actionView      the game action view whose gathered arguments should be summarized
     * @param refreshRedacted {@code true} to refresh previously redacted hidden-region placeholders
     */
    public void enrichActionLogFromArguments(GameActionView actionView, boolean refreshRedacted) {
        Objects.requireNonNull(actionView, "actionView is null");
        boolean alreadyEnriched = actionView.optionalBoolean(Attributes.LOG_ARGS_ENRICHED, false);
        if (alreadyEnriched && !refreshRedacted) {
            return;
        }
        UUID logId = actionView.optionalId(Attributes.ACTION_LOG_ID).orElse(null);
        if (logId == null) {
            return;
        }
        GameActionDefinition def = actionView.definition();
        if (StandardGameActions.GAME_OF_MALKAV_CHOOSE.equals(def.id())) {
            actionView.set(Attributes.LOG_ARGS_ENRICHED, true);
            return;
        }
        List<GameActionArgument> arguments = def.arguments();
        if (arguments.isEmpty()) {
            actionView.set(Attributes.LOG_ARGS_ENRICHED, true);
            return;
        }
        List<String> segments = new ArrayList<>();
        for (GameActionArgument arg : arguments) {
            String raw = actionView.optionalString(arg.name()).orElse(null);
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String formatted = formatArgumentForLog(actionView, arg, raw.trim());
            if (formatted != null && !formatted.isBlank()) {
                segments.add(formatted);
            }
        }
        if (alreadyEnriched) {
            refreshRedactedLogDetail(logId, segments);
        } else {
            if (!segments.isEmpty()) {
                appendActionLogDetail(logId, String.join(" · ", segments));
            }
            actionView.set(Attributes.LOG_ARGS_ENRICHED, true);
        }
    }

    private void refreshRedactedLogDetail(UUID logId, List<String> freshSegments) {
        if (freshSegments.isEmpty()) {
            return;
        }
        game().views()
                .filter(v -> logId.equals(v.id()) && v instanceof ActionLogView)
                .map(ActionLogView.class::cast)
                .findFirst()
                .ifPresent(logView -> {
                    String existing = logView.detail().orElse(null);
                    if (existing == null || existing.isBlank() || !containsHiddenRegionPlaceholder(existing)) {
                        return;
                    }
                    String[] parts = existing.split(" · ");
                    List<String> updated = new ArrayList<>(parts.length);
                    boolean changed = false;
                    int freshIdx = 0;
                    for (String part : parts) {
                        String trimmed = part.trim();
                        if (containsHiddenRegionPlaceholder(trimmed)) {
                            String replacement = findMatchingReplacement(trimmed, freshSegments, freshIdx);
                            if (replacement != null && !replacement.equals(trimmed)) {
                                updated.add(replacement);
                                changed = true;
                                freshIdx++;
                                continue;
                            }
                        }
                        updated.add(trimmed);
                    }
                    if (changed) {
                        logView.set(Attributes.LOG_DETAIL, String.join(" · ", updated));
                    }
                });
    }

    private static boolean containsHiddenRegionPlaceholder(String text) {
        return text.contains("hand card")
                || text.contains("library card")
                || text.contains("crypt card")
                || text.contains("uncontrolled vampire");
    }

    private static String findMatchingReplacement(String oldSegment, List<String> freshSegments, int startIdx) {
        int colon = oldSegment.indexOf(':');
        String prefix = colon > 0 ? oldSegment.substring(0, colon + 1) : null;
        for (int i = startIdx; i < freshSegments.size(); i++) {
            String candidate = freshSegments.get(i);
            if (!containsHiddenRegionPlaceholder(candidate)
                    && (prefix == null || candidate.startsWith(prefix))) {
                return candidate;
            }
        }
        return null;
    }

    private String formatArgumentForLog(GameActionView actionView, GameActionArgument arg, String raw) {
        GameActionArgument unwrapped = arg.unwrap();
        if (unwrapped instanceof EntityChoiceArgument) {
            return formatEntityChoiceForLog(unwrapped.name(), raw);
        }
        if (unwrapped instanceof NumberRangeArgument numArg) {
            String unit = numArg.unit();
            if (unit != null && !unit.isBlank()) {
                return raw + " " + unit.trim();
            }
            if (Attributes.BLOOD_TO_BURN.equals(unwrapped.name())) {
                return raw + " blood";
            }
            return raw;
        }
        if (unwrapped instanceof OptionChoiceArgument optArg) {
            String formatted = optArg.formatValue(actionView, raw);
            if (formatted.isBlank()) {
                return null;
            }
            if (Attributes.CLAN.equals(unwrapped.name())) {
                return "clan: " + formatted;
            }
            if (Attributes.SECT.equals(unwrapped.name())) {
                return "sect: " + formatted;
            }
            if (Attributes.VOTE_SIDE.equals(unwrapped.name())) {
                return "vote: " + formatted;
            }
            return formatted;
        }
        if (unwrapped instanceof AllocationArgument) {
            return formatAllocationForLog(raw);
        }
        if (isTargetArgumentName(unwrapped.name()) || looksLikeUuidList(raw)) {
            return formatEntityChoiceForLog(unwrapped.name(), raw);
        }
        if (Attributes.ALLOCATIONS.equals(unwrapped.name())) {
            String formatted = formatAllocationForLog(raw);
            if (formatted != null) {
                return formatted;
            }
        }
        return humanizeArgumentName(unwrapped.name()) + ": " + raw;
    }

    private String formatEntityChoiceForLog(String argName, String raw) {
        String[] tokens = raw.split(",");
        List<String> names = new ArrayList<>(tokens.length);
        for (String token : tokens) {
            String resolved = formatEntityReferenceForLog(token.trim());
            if (resolved != null && !resolved.isBlank()) {
                names.add(resolved);
            }
        }
        if (names.isEmpty()) {
            return null;
        }
        String joined = String.join(", ", names);
        return isTargetArgumentName(argName)
                ? "target: " + joined
                : humanizeArgumentName(argName) + ": " + joined;
    }

    private String formatAllocationForLog(String raw) {
        Map<UUID, Integer> allocations;
        try {
            allocations = StandardGameActions.parseAllocations(raw);
        } catch (IllegalArgumentException e) {
            return null;
        }
        List<String> entries = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : allocations.entrySet()) {
            if (entry.getValue() == null || entry.getValue() <= 0) {
                continue;
            }
            String entityName = formatEntityReferenceForLog(entry.getKey().toString());
            if (entityName != null && !entityName.isBlank()) {
                entries.add(entityName + ": " + entry.getValue());
            }
        }
        return entries.isEmpty() ? null : String.join(", ", entries);
    }

    private static boolean looksLikeUuidList(String raw) {
        if (raw == null || raw.isBlank()) {
            return false;
        }
        for (String token : raw.split(",")) {
            String trimmed = token.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            try {
                UUID.fromString(trimmed);
            } catch (IllegalArgumentException e) {
                return false;
            }
        }
        return true;
    }

    private String formatEntityReferenceForLog(String uuidToken) {
        if (uuidToken == null || uuidToken.isBlank()) {
            return null;
        }
        UUID entityId;
        try {
            entityId = UUID.fromString(uuidToken);
        } catch (IllegalArgumentException e) {
            return uuidToken;
        }
        Optional<View> viewOpt = game().views()
                .filter(v -> entityId.equals(v.id()))
                .findFirst();
        if (viewOpt.isEmpty()) {
            return null;
        }
        View view = viewOpt.get();
        if (view instanceof PlayerView playerView) {
            return playerView.optionalString(Attributes.PLAYER_NAME).orElse("Player");
        }
        Region region = view.optionalEnum(Attributes.REGION, Region.class, null);
        if (region == Region.UNCONTROLLED) {
            return "uncontrolled vampire";
        }
        if (region == Region.CRYPT) {
            return "crypt card";
        }
        if (region == Region.LIBRARY) {
            return "library card";
        }
        if (region == Region.HAND) {
            return "hand card";
        }
        return view.optionalCard().map(Card::name).orElse(null);
    }

    private static boolean isTargetArgumentName(String argName) {
        return Attributes.TARGET.equals(argName)
                || Attributes.TARGET_MINION.equals(argName)
                || Attributes.TARGET_MINION_2.equals(argName)
                || Attributes.TARGET_MINIONS.equals(argName)
                || Attributes.TARGET_PLAYER.equals(argName)
                || Attributes.TARGET_PLAYERS.equals(argName)
                || Attributes.TARGET_CARD.equals(argName)
                || Attributes.TARGET_CARD_2.equals(argName)
                || Attributes.EQUIPMENT_CARD.equals(argName)
                || Attributes.DISCIPLINE_CARD.equals(argName);
    }

    private static String humanizeArgumentName(String argName) {
        if (argName == null || argName.isBlank()) {
            return "choice";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < argName.length(); i++) {
            char c = argName.charAt(i);
            if (Character.isUpperCase(c) && i > 0) {
                sb.append(' ').append(Character.toLowerCase(c));
            } else {
                sb.append(Character.toLowerCase(c));
            }
        }
        return sb.toString();
    }

    /**
     * Records a child {@link ActionLogView} entry under {@code parentLogId} (or as a root entry
     * when {@code parentLogId} is {@code null}).
     *
     * @param parentLogId  optional parent {@link ActionLogView} UUID
     * @param playerId     Methuselah UUID associated with the event, must not be null
     * @param minionId     optional minion UUID associated with the event
     * @param actionType   {@link GameActionType} classification of the entry, must not be null
     * @param gameActionId static or synthetic event identifier, must not be null
     * @param label        human-readable display label, must not be null
     * @param cardId       optional static card ID
     * @param detail       optional secondary detail text
     * @return the newly registered {@link ActionLogView} UUID, or {@code null} if required inputs are missing
     */
    public UUID recordChildActionLog(
            UUID parentLogId,
            UUID playerId,
            UUID minionId,
            GameActionType actionType,
            String gameActionId,
            String label,
            String cardId,
            String detail) {
        if (playerId == null || actionType == null || gameActionId == null || label == null) {
            return null;
        }
        String playerName = game().views()
                .filter(v -> playerId.equals(v.id()) && v instanceof PlayerView)
                .findFirst()
                .flatMap(v -> v.optionalString(Attributes.PLAYER_NAME))
                .orElse("Player");
        String minionName = minionId != null
                ? game().views()
                .filter(v -> minionId.equals(v.id()))
                .findFirst()
                .filter(v -> !isHiddenCardRegion(v))
                .flatMap(View::optionalCard)
                .map(Card::name)
                .orElse(null)
                : null;
        int seq = optionalInteger(Attributes.ACTION_LOG_SEQUENCE, 0) + 1;
        set(Attributes.ACTION_LOG_SEQUENCE, seq);

        UUID logId = UUID.randomUUID();
        Entity.Builder logBuilder = Entity.builder()
                .id(logId)
                .type(EntityType.ACTION_LOG)
                .attribute(Attributes.OWNER, id())
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.INDEX, seq)
                .attribute(Attributes.ROUND, optionalInteger(Attributes.ROUND, 1))
                .attribute(Attributes.PHASE, phase())
                .attribute(Attributes.ACTION_TYPE, actionType)
                .attribute(Attributes.GAME_ACTION_ID, gameActionId)
                .attribute(Attributes.LOG_LABEL, label)
                .attribute(Attributes.PLAYER_NAME, playerName);
        if (parentLogId != null) {
            logBuilder.attribute(Attributes.PARENT, parentLogId);
        }
        if (cardId != null && !cardId.isBlank()) {
            logBuilder.attribute(Attributes.CARD_ID, cardId);
        }
        if (minionId != null) {
            logBuilder.attribute(Attributes.ACTING_MINION, minionId);
        }
        if (minionName != null) {
            logBuilder.attribute(Attributes.MINION_NAME, minionName);
        }
        if (detail != null && !detail.isBlank()) {
            logBuilder.attribute(Attributes.LOG_DETAIL, detail);
        }
        game().registerEntity(logBuilder.build());
        return logId;
    }

    /**
     * Records a child status entry (such as a block declaration, decline, cease, success, or failure)
     * under the active top-level action log entry, if one exists.
     *
     * @param playerId     Methuselah UUID associated with the status event, must not be null
     * @param minionId     optional minion UUID associated with the status event
     * @param gameActionId synthetic event identifier, must not be null
     * @param label        human-readable status label, must not be null
     * @param detail       optional secondary detail text
     */
    public void recordActionStatusLog(
            UUID playerId,
            UUID minionId,
            String gameActionId,
            String label,
            String detail) {
        UUID parentLogId = optionalId(Attributes.CURRENT_ACTION_LOG_ID).orElse(null);
        if (parentLogId == null) {
            return;
        }
        recordChildActionLog(parentLogId, playerId, minionId, GameActionType.EVENT, gameActionId, label, null, detail);
    }

    private static boolean isHiddenCardRegion(View view) {
        if (view == null) {
            return false;
        }
        Region region = view.optionalEnum(Attributes.REGION, Region.class, null);
        return region == Region.UNCONTROLLED || region == Region.CRYPT || region == Region.LIBRARY;
    }

    /**
     * Returns the current top-of-stack {@link GameActionView}, if any action is
     * active.
     *
     * @return optional current game action view
     */
    public Optional<GameActionView> currentGameAction() {
        return optionalId(Attributes.GAME_ACTION)
                .map(id -> game().getView(id, GameActionView.class));
    }

    /**
     * Clears the current game action reference on this game view.
     */
    public void clearGameAction() {
        optionalId(Attributes.GAME_ACTION).ifPresent(actionId -> {
            getEntity().set(Attributes.GAME_ACTION, null);
            markDirty();
        });
    }

    /**
     * Returns the optional UUID of the currently ongoing minion {@link ActionView}.
     *
     * @return optional current action UUID
     */
    public Optional<UUID> currentActionId() {
        return optionalId(Attributes.CURRENT_ACTION);
    }

    /**
     * Resolves and returns the currently ongoing minion {@link ActionView}, safely
     * returning
     * empty if absent or if the underlying entity has already been removed.
     *
     * @return optional current action view
     */
    public Optional<ActionView> currentAction() {
        return currentActionId().flatMap(actionId -> game().views()
                .filter(v -> actionId.equals(v.id()))
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast)
                .findFirst());
    }

    /**
     * Resolves and returns the currently ongoing minion {@link ActionView}, failing fast when
     * no active action exists in the game state.
     *
     * @return the active {@link ActionView}
     * @throws net.vekn.vtes.exceptions.EngineNoSuchElementException if no active action exists
     */
    public ActionView mandatoryCurrentAction() {
        return currentAction().orElseThrow(() -> TraceContext.of(this, "mandatoryCurrentAction")
                .noSuchElement("No active action")
                .build());
    }

    /**
     * Clears the current ongoing minion action reference on this game view.
     */
    public void clearCurrentAction() {
        optionalId(Attributes.CURRENT_ACTION).ifPresent(actionId -> {
            getEntity().set(Attributes.CURRENT_ACTION, null);
            markDirty();
        });
        optionalId(Attributes.CURRENT_ACTION_LOG_ID).ifPresent(logId -> {
            getEntity().set(Attributes.CURRENT_ACTION_LOG_ID, null);
            markDirty();
        });
        TimedMinionRestrictions.expireForActionEnd(game());
        MarkerLifetimes.expireAll(game(), net.vekn.vtes.enums.MarkerLifetime.ACTION_END);
    }

    /**
     * Returns the optional UUID of the currently active {@link ReferendumView}.
     *
     * @return optional current referendum UUID
     */
    public Optional<UUID> currentReferendumId() {
        return optionalId(Attributes.CURRENT_REFERENDUM);
    }

    /**
     * Resolves and returns the currently active {@link ReferendumView}, safely returning empty
     * if absent or if the underlying entity has already been removed.
     *
     * @return optional current referendum view
     */
    public Optional<ReferendumView> currentReferendum() {
        return currentReferendumId().flatMap(refId -> game().views()
                .filter(v -> refId.equals(v.id()))
                .filter(ReferendumView.class::isInstance)
                .map(ReferendumView.class::cast)
                .findFirst());
    }

    /**
     * Resolves and returns the currently active {@link ReferendumView}, failing fast when
     * no active referendum exists in the game state.
     *
     * @return the active {@link ReferendumView}
     * @throws EngineNoSuchElementException if no active referendum exists
     */
    public ReferendumView mandatoryCurrentReferendum() {
        return currentReferendum().orElseThrow(() -> TraceContext.of(this, "mandatoryCurrentReferendum")
                .noSuchElement("No active referendum")
                .build());
    }

    /**
     * Clears the current ongoing referendum reference on this game view.
     */
    public void clearCurrentReferendum() {
        optionalId(Attributes.CURRENT_REFERENDUM).ifPresent(refId -> {
            getEntity().set(Attributes.CURRENT_REFERENDUM, null);
            markDirty();
        });
    }

    /**
     * Returns the optional UUID of the currently active {@link CombatView}.
     *
     * @return optional current combat UUID
     */
    public Optional<UUID> currentCombatId() {
        return optionalId(Attributes.CURRENT_COMBAT);
    }

    /**
     * Resolves and returns the currently active {@link CombatView}, safely returning empty
     * if absent or if the underlying entity has already been removed.
     *
     * @return optional current combat view
     */
    public Optional<CombatView> currentCombat() {
        return currentCombatId().flatMap(combatId -> game().views()
                .filter(v -> combatId.equals(v.id()))
                .filter(CombatView.class::isInstance)
                .map(CombatView.class::cast)
                .findFirst());
    }

    /**
     * Resolves and returns the currently active {@link CombatView}, failing fast when
     * no active combat exists in the game state.
     *
     * @return the active {@link CombatView}
     * @throws EngineNoSuchElementException if no active combat exists
     */
    public CombatView mandatoryCurrentCombat() {
        return currentCombat().orElseThrow(() -> TraceContext.of(this, "mandatoryCurrentCombat")
                .noSuchElement("No active combat")
                .build());
    }

    /**
     * Sets {@link Attributes#CURRENT_COMBAT} to the specified active combat UUID.
     *
     * @param combatId combat entity UUID, must not be null
     * @throws EngineInvalidArgumentException if {@code combatId} is null
     */
    public void setCurrentCombat(UUID combatId) {
        TraceContext.of(this, "setCurrentCombat")
                .argument("combatId", combatId)
                .requireNonNull(combatId, "CombatId is null");
        set(Attributes.CURRENT_COMBAT, combatId);
    }

    /**
     * Clears the current ongoing combat reference on this game view.
     */
    public void clearCurrentCombat() {
        optionalId(Attributes.CURRENT_COMBAT).ifPresent(combatId -> {
            getEntity().set(Attributes.CURRENT_COMBAT, null);
            markDirty();
        });
        TimedMinionRestrictions.expireForCombatEnd(game());
        MarkerLifetimes.expireAll(game(), net.vekn.vtes.enums.MarkerLifetime.COMBAT_END);
    }

    /**
     * Returns the optional UUID of the Methuselah who currently controls The Edge.
     *
     * @return optional Edge holder player UUID
     */
    public Optional<UUID> edgeHolderId() {
        return optionalId(Attributes.EDGE_HOLDER);
    }

    /**
     * Resolves and returns the active {@link PlayerView} who currently controls The Edge, if any.
     *
     * @return optional Edge holder player view
     */
    public Optional<PlayerView> edgeHolder() {
        return edgeHolderId().flatMap(id -> game().views()
                        .filter(v -> id.equals(v.id()))
                        .filter(PlayerView.class::isInstance)
                        .map(PlayerView.class::cast)
                        .findFirst())
                .filter(p -> !p.isOusted());
    }

    /**
     * Tests whether {@code playerId} currently controls The Edge.
     *
     * @param playerId the player UUID to check
     * @return {@code true} if {@code playerId} controls The Edge
     */
    public boolean hasEdge(UUID playerId) {
        return playerId != null && Optional.of(playerId).equals(edgeHolderId());
    }

    /**
     * Transfers control of The Edge to {@code playerId}.
     *
     * @param playerId the new Edge holder player UUID, must not be null or ousted
     * @throws EngineInvalidArgumentException if {@code playerId} is null or ousted
     */
    public void setEdgeHolder(UUID playerId) {
        TraceContext context = TraceContext.of(this, "setEdgeHolder")
                .argument("playerId", playerId)
                .requireNonNull(playerId, "PlayerId is null");
        PlayerView holder = player(playerId);
        context.require(() -> !holder.isOusted(), "Ousted player cannot hold The Edge");
        UUID previousHolder = optionalId(Attributes.EDGE_HOLDER).orElse(null);
        set(Attributes.EDGE_HOLDER, playerId);
        if (previousHolder != null && !previousHolder.equals(playerId)) {
            notifyEdgeLost(previousHolder);
        }
        if (!playerId.equals(previousHolder)) {
            notifyEdgeGained(playerId);
        }
    }

    private void notifyEdgeGained(UUID newHolderId) {
        if (newHolderId == null || game() == null) {
            return;
        }
        // Curse of Nitocris (100483) [LSJ 19971006]: "Whenever a Methuselah gets the Edge
        // (who does not already have it), you may move this card to any Methuselah."
        game().views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && "100483".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(curse -> {
                    curse.set(Attributes.CURSE_OF_NITOCRIS_PENDING_TRANSFER, true);
                    if (currentGameAction().isEmpty()
                            && currentWindow() != GameWindow.CANCEL_WINDOW
                            && game().gameActionDefinitions().findById("100483:edge_transfer").isPresent()) {
                        UUID ctrlId = curse.controllerId();
                        if (ctrlId != null && !player(ctrlId).isOusted()) {
                            newGameAction(net.vekn.vtes.messages.ChooseGameAction.builder()
                                    .gameId(game().id())
                                    .playerId(ctrlId)
                                    .actionId("100483:edge_transfer")
                                    .providerId(curse.id())
                                    .subjectId(ctrlId)
                                    .build());
                        }
                    }
                });
        // Form of Corruption (100770): "If your prey gets the Edge anew, you can add 1 counter to this card."
        game().views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && "100770".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .toList()
                .forEach(foc -> {
                    UUID ctrlId = foc.controllerId();
                    if (ctrlId == null) {
                        return;
                    }
                    PlayerView ctrl = player(ctrlId);
                    if (ctrl == null || ctrl.isOusted()) {
                        return;
                    }
                    PlayerView prey = ctrl.prey();
                    if (prey == null || !newHolderId.equals(prey.id())) {
                        return;
                    }
                    foc.set("formOfCorruptionPendingCounter", true);
                    if (currentGameAction().isEmpty()
                            && currentWindow() != GameWindow.CANCEL_WINDOW
                            && game().gameActionDefinitions().findById("100770:edge_counter").isPresent()) {
                        newGameAction(net.vekn.vtes.messages.ChooseGameAction.builder()
                                .gameId(game().id())
                                .playerId(ctrlId)
                                .actionId("100770:edge_counter")
                                .providerId(foc.id())
                                .subjectId(ctrlId)
                                .build());
                    }
                });
    }

    /**
     * Returns The Edge to uncontrolled state (e.g., when burned during polling or when its holder
     * is ousted).
     */
    public void clearEdge() {
        optionalId(Attributes.EDGE_HOLDER).ifPresent(previousHolder -> {
            getEntity().set(Attributes.EDGE_HOLDER, null);
            markDirty();
            notifyEdgeLost(previousHolder);
        });
    }

    private void notifyEdgeLost(UUID loserPlayerId) {
        if (loserPlayerId == null || game() == null) {
            return;
        }
        UUID activeId = optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        PlayerView loser = game().hasView(loserPlayerId) ? player(loserPlayerId) : null;
        String handCsv = loser == null ? "" : loser.hand().stream()
                .map(c -> c.id().toString())
                .collect(java.util.stream.Collectors.joining(","));
        // Sennadurek (201263): whenever a Methuselah loses The Edge during another Methuselah's
        // turn, Sennadurek unlocks and her controller may look at that Methuselah's hand.
        game().views()
                .filter(v -> v.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY)
                .filter(v -> !v.isAnyContested())
                .filter(v -> !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v))
                .filter(v -> "201263".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .filter(v -> v.optionalId(Attributes.CONTROLLER).isPresent()
                        && !v.optionalId(Attributes.CONTROLLER).get().equals(activeId))
                .forEach(sennadurek -> {
                    sennadurek.set(Attributes.LOCKED, false);
                    sennadurek.set(Attributes.SENNADUREK_REVEALED_HAND, handCsv);
                    sennadurek.set(Attributes.PRIVATE_PEEK_VIEWER, sennadurek.controllerId());
                    sennadurek.set(Attributes.PRIVATE_PEEK_HAND_TARGET, loserPlayerId);
                });
    }

    /**
     * Returns {@code true} if The Edge unlock-phase {@code +1} pool bonus has already been used
     * during the current turn's unlock phase.
     *
     * @return {@code true} if already used this unlock phase
     */
    public boolean isEdgeUnlockUsed() {
        return optionalBoolean(Attributes.EDGE_UNLOCK_USED, false);
    }

    /**
     * Returns the {@link GameMode} ruleset variant of this match, defaulting to
     * {@link GameMode#NORMAL}.
     *
     * @return match game mode
     */
    public GameMode gameMode() {
        return optionalEnum(Attributes.GAME_MODE, GameMode.class, GameMode.NORMAL);
    }

    /**
     * Returns the opening influence transfer count for round 1 based on {@link #gameMode()}
     * ({@code 1} for {@link GameMode#NORMAL}, {@code 3} for {@link GameMode#TWO_PLAYER}).
     *
     * @return opening influence transfer grant
     */
    public int initialInfluenceTransfers() {
        return gameMode() == GameMode.TWO_PLAYER
                ? Constants.TWO_PLAYER_INITIAL_INFLUENCE_TRANSFERS
                : Constants.INITIAL_INFLUENCE_TRANSFERS;
    }

    /**
     * Returns the number of influence transfers to be granted when the next {@link Phase#INFLUENCE}
     * begins, clamped between {@link Constants#INITIAL_INFLUENCE_TRANSFERS} and
     * {@link Constants#INFLUENCE_TRANSFERS}.
     *
     * @return next influence phase transfer grant ({@code 1} through {@code 4})
     */
    public int nextInfluenceTransfers() {
        int value = optionalInteger(Attributes.NEXT_INFLUENCE_TRANSFERS, initialInfluenceTransfers());
        return Math.clamp(value, Constants.INITIAL_INFLUENCE_TRANSFERS, Constants.INFLUENCE_TRANSFERS);
    }

    /**
     * Returns the current influence transfer grant for the entering {@link Phase#INFLUENCE} and
     * advances the persisted counter toward {@link Constants#INFLUENCE_TRANSFERS} so transfers ramp
     * {@code 1 -> 2 -> 3 -> 4} across opening turns and remain {@code 4} thereafter.
     *
     * @return number of influence transfers granted on this influence phase entry
     */
    public int consumeNextInfluenceTransfers() {
        int granted = nextInfluenceTransfers();
        int next = Math.min(granted + 1, Constants.INFLUENCE_TRANSFERS);
        if (optionalInteger(Attributes.NEXT_INFLUENCE_TRANSFERS).map(v -> v != next).orElse(true)) {
            set(Attributes.NEXT_INFLUENCE_TRANSFERS, next);
        }
        return granted;
    }

    /**
     * Initiates the terms-gathering {@link GameActionView} for a referendum, setting
     * {@link GameWindow#REFERENDUM_TERMS} and immediately creating the referendum if no
     * terms arguments are declared.
     *
     * @param termsGameActionId the terms-gathering {@link GameActionDefinition} identifier, must not be null
     * @param callingPlayerId   the calling Methuselah player UUID, must not be null
     * @param callingMinionId   optional calling minion UUID
     * @param parentActionId    optional parent ongoing {@link ActionView} UUID
     * @param sourceCardId      optional physical source card UUID
     * @return the created terms-gathering game action view
     * @throws EngineInvalidArgumentException if {@code termsGameActionId} or {@code callingPlayerId} is null
     * @throws EngineNoSuchElementException   if {@code termsGameActionId} is not registered
     */
    public GameActionView startReferendumTerms(
            String termsGameActionId,
            UUID callingPlayerId,
            UUID callingMinionId,
            UUID parentActionId,
            UUID sourceCardId) {
        TraceContext context = TraceContext.of(this, "startReferendumTerms")
                .argument("termsGameActionId", termsGameActionId)
                .argument("callingPlayerId", callingPlayerId)
                .requireNonNull(termsGameActionId, "TermsGameActionId is null")
                .requireNonNull(callingPlayerId, "CallingPlayerId is null")
                .enter();
        try {
            game().gameActionDefinitions().byId(termsGameActionId);
        } catch (NoSuchElementException e) {
            throw context.noSuchElement("GameActionDefinition '${termsGameActionId}' not found")
                    .cause(e)
                    .build();
        }

        UUID actionEntityId = UUID.randomUUID();
        Entity.Builder builder = Entity.builder()
                .id(actionEntityId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, callingPlayerId)
                .attribute(Attributes.CONTROLLER, callingPlayerId)
                .attribute(Attributes.GAME_ACTION_ID, termsGameActionId)
                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING)
                .attribute(Attributes.CURRENT_ARGUMENT_INDEX, "0");

        if (callingMinionId != null) {
            builder.attribute(Attributes.SUBJECT, callingMinionId.toString());
            builder.attribute(Attributes.ACTING_MINION, callingMinionId.toString());
        }
        if (parentActionId != null) {
            builder.attribute(Attributes.ACTION, parentActionId.toString());
        }
        if (sourceCardId != null) {
            builder.attribute(Attributes.SOURCE_CARD, sourceCardId.toString());
        }
        optionalId(Attributes.GAME_ACTION)
                .ifPresent(parentGameActionId -> builder.attribute(Attributes.PARENT, parentGameActionId.toString()));
        optionalId(Attributes.CURRENT_ACTION_LOG_ID)
                .or(() -> optionalId(Attributes.CURRENT_MASTER_LOG_ID))
                .or(() -> currentReferendum().flatMap(r -> r.optionalId(Attributes.ACTION_LOG_ID)))
                .ifPresent(parentLogId -> builder.attribute(Attributes.PARENT_LOG_ID, parentLogId.toString()));

        Entity entity = builder.build();
        game().registerEntity(entity);
        set(Attributes.GAME_ACTION, actionEntityId);
        setWindow(GameWindow.REFERENDUM_TERMS);

        GameActionView termsActionView = game().getView(actionEntityId, GameActionView.class);
        termsActionView.initGameAction();
        recordActionLog(termsActionView);
        return context.leave(termsActionView);
    }

    /**
     * Returns the optional UUID of the player who currently holds priority.
     *
     * @return optional priority player UUID
     */
    public Optional<UUID> priorityPlayerId() {
        return optionalId(Attributes.PRIORITY_PLAYER);
    }

    /**
     * Resolves and returns the {@link PlayerView} currently holding priority, if
     * any.
     *
     * @return optional priority player view
     */
    public Optional<PlayerView> priorityPlayer() {
        return priorityPlayerId().map(id -> game().getView(id, PlayerView.class));
    }

    /**
     * Sets the player holding priority.
     *
     * @param playerId the UUID of the priority player
     */
    public void setPriorityPlayer(UUID playerId) {
        set(Attributes.PRIORITY_PLAYER, playerId);
    }

    /**
     * Opens a cancel window for the specified game action, saving the previous game
     * window (and any interrupted parent cancel window's priority player) and
     * awarding initial priority according to the controller's cancel order.
     * If no other player exists in the cancel order (or controller is not a
     * player),
     * closes the cancel window immediately so the action proceeds directly to
     * finalization.
     *
     * @param action the game action being played, must not be null
     * @throws EngineInvalidArgumentException if {@code action} is null
     */
    public void openCancelWindow(GameActionView action) {
        TraceContext.of(this, "openCancelWindow")
                .argument("action", action)
                .requireNonNull(action, "GameActionView is null");
        if (currentWindow() == GameWindow.CANCEL_WINDOW && action.parent() != null) {
            priorityPlayerId().ifPresent(id -> action.parent().set(Attributes.PRIORITY_PLAYER, id));
            if (interceptCancelCardWithDarkInfluences(action)) {
                return;
            }
        }
        set(Attributes.GAME_ACTION, action.id());
        set(Attributes.PREVIOUS_GAME_WINDOW, currentWindow());
        action.set(Attributes.PREVIOUS_GAME_WINDOW, currentWindow());
        setWindow(GameWindow.CANCEL_WINDOW);

        View controllerView = action.controller();
        if (controllerView instanceof PlayerView player) {
            List<PlayerView> order = player.cancelOrder();
            if (!order.isEmpty()) {
                setPriorityPlayer(order.get(0).id());
                return;
            }
        }
        closeCancelWindow(action);
    }

    /**
     * Passes cancel priority to the next player in the cancel order, or closes the
     * cancel window
     * if all eligible players have passed.
     */
    public void passCancelPriority() {
        if (currentWindow() != GameWindow.CANCEL_WINDOW) {
            return;
        }
        Optional<GameActionView> currentActionOpt = currentGameAction();
        if (currentActionOpt.isEmpty()) {
            return;
        }
        GameActionView currentAction = currentActionOpt.get();
        View controllerView = currentAction.controller();
        if (!(controllerView instanceof PlayerView player)) {
            closeCancelWindow(currentAction);
            return;
        }
        List<PlayerView> order = player.cancelOrder();

        Optional<UUID> currentPriorityOpt = priorityPlayerId();
        int nextIndex = -1;
        if (currentPriorityOpt.isPresent()) {
            for (int i = 0; i < order.size(); i++) {
                if (order.get(i).id().equals(currentPriorityOpt.get())) {
                    nextIndex = i + 1;
                    break;
                }
            }
        }

        if (nextIndex >= 0 && nextIndex < order.size()) {
            setPriorityPlayer(order.get(nextIndex).id());
        } else {
            closeCancelWindow(currentAction);
        }
    }

    /**
     * Closes the cancel window for an action, restores the previous game window,
     * transitions non-cancelled actions to {@link GameActionState#READY}, and
     * queues finalization.
     *
     * @param action the game action closing its cancel window, must not be null
     * @throws EngineInvalidArgumentException if {@code action} is null
     */
    public void closeCancelWindow(GameActionView action) {
        TraceContext.of(this, "closeCancelWindow")
                .argument("action", action)
                .requireNonNull(action, "GameActionView is null");
        set(Attributes.PRIORITY_PLAYER, (UUID) null);
        GameWindow prevWindow = action.optionalEnum(Attributes.PREVIOUS_GAME_WINDOW, GameWindow.class,
                optionalEnum(Attributes.PREVIOUS_GAME_WINDOW, GameWindow.class, GameWindow.MINION_PHASE_ACTION));
        setWindow(prevWindow);
        set(Attributes.PREVIOUS_GAME_WINDOW, (String) null);

        if (action.state() != GameActionState.CANCELLED) {
            action.setState(GameActionState.READY);
        }
        game().queue().pushFirst(Events.gameActionFinalize(action.id()));
    }

    /**
     * Implements the in-play replacement clause of {@code Dark Influences} ({@code 100493}):
     * "The next time a card is played that would cancel another Methuselah's minion card as it is
     * played, that canceling card is canceled instead (cost is not paid) and this card is burned."
     */
    private boolean interceptCancelCardWithDarkInfluences(GameActionView cancelAction) {
        GameActionView parent = cancelAction.parent();
        if (parent == null || game() == null) {
            return false;
        }
        // Wakes played during CANCEL_WINDOW are REACTION cards that do not cancel the parent card.
        if (cancelAction.actionType() == GameActionType.REACTION) {
            String cid = cancelAction.definition().cardId().orElse("");
            // Reaction cards that actually cancel a minion card as played (e.g., Elder Intervention 100622,
            // Treat the Sick Mind [OBE] 102016).
            boolean isCancelingReaction = "100622".equals(cid) || "102016".equals(cid);
            if (!isCancelingReaction) {
                return false;
            }
        }
        if (cancelAction.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
            return false;
        }
        if (cancelAction.controllerId().equals(parent.controllerId())) {
            return false;
        }
        GameActionType parentType = parent.actionType();
        if (parentType == GameActionType.MASTER || parentType == GameActionType.EVENT || parentType == GameActionType.USE) {
            return false;
        }
        if (parent.optionalId(Attributes.PLAYED_FROM_HAND_CARD).isEmpty()) {
            return false;
        }
        View darkInfluences = game().views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && "100493".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .findFirst()
                .orElse(null);
        if (darkInfluences == null) {
            return false;
        }
        net.vekn.vtes.effects.standard.StandardGameActions.burnPermanentToAshHeap(game(), darkInfluences);
        cancelAction.set(Attributes.COST_STILL_PAID, false);
        cancelAction.setState(GameActionState.CANCELLED);
        set(Attributes.GAME_ACTION, cancelAction.id());
        game().queue().pushFirst(Events.gameActionFinalize(cancelAction.id()));
        return true;
    }

    /**
     * Queries and returns all active (non-ousted) player views currently registered
     * in the game.
     *
     * @return list of active player views
     */
    protected List<PlayerView> fetchPlayers() {
        return game().views().filter(view -> view.type().equals(EntityType.PLAYER))
                .map(v -> v.as(PlayerView.class))
                .filter(player -> !player.isOusted())
                .toList();
    }

    /**
     * Returns an unmodifiable list of players in the game.
     *
     * @return list of players
     */
    public List<PlayerView> players() {
        return this.players;
    }

    @Override
    public void registerTriggers() {
        // GameView manages registered triggers and does not register source triggers itself.
    }

    /**
     * Returns an unmodifiable list of all currently registered transient {@link Trigger} instances
     * in registration order.
     *
     * @return list of registered triggers
     */
    public List<Trigger> triggers() {
        return triggers.values();
    }

    /**
     * Looks up a registered trigger by its unique deterministic identifier.
     *
     * @param triggerId the trigger UUID
     * @return an {@link Optional} containing the trigger if registered
     */
    public Optional<Trigger> trigger(UUID triggerId) {
        return triggers.byId(triggerId);
    }

    /**
     * Returns all registered triggers originating from {@code sourceId}.
     *
     * @param sourceId the originating entity UUID
     * @return unmodifiable list of matching triggers
     */
    public List<Trigger> triggersBySource(UUID sourceId) {
        return triggers.bySource(sourceId);
    }

    /**
     * Returns all registered triggers targeting or monitoring {@code subjectId}.
     *
     * @param subjectId the subject entity UUID
     * @return unmodifiable list of matching triggers
     */
    public List<Trigger> triggersBySubject(UUID subjectId) {
        return triggers.bySubject(subjectId);
    }

    /**
     * Matches all active triggers applicable to {@code context} whose live condition evaluates to
     * {@code true}, ordered by VTES simultaneous trigger precedence (active Methuselah first,
     * then clockwise around prey links, preserving registration order per controller).
     *
     * @param context the firing point context, must not be null
     * @return unmodifiable list of matching triggers in execution order
     */
    public List<Trigger> matchingTriggers(TriggerContext context) {
        Objects.requireNonNull(context, "TriggerContext is null");
        Map<UUID, Integer> playerRanks = buildPlayerTurnOrderRanks();
        record RankedTrigger(Trigger trigger, int priority, int rank, int order) {
        }
        List<RankedTrigger> matched = new ArrayList<>();
        int index = 0;
        for (Trigger trigger : triggers.values()) {
            TriggerDefinition def = trigger.definition();
            if (def.type() != context.type()) {
                index++;
                continue;
            }
            if (def.phase().map(p -> p != context.phase()).orElse(false)) {
                index++;
                continue;
            }
            if (def.matchSubject() && !Objects.equals(trigger.subjectId(), context.subjectId())) {
                index++;
                continue;
            }
            if (!def.condition().test(game(), trigger)) {
                index++;
                continue;
            }
            int rank = trigger.controllerId() != null
                    ? playerRanks.getOrDefault(trigger.controllerId(), Integer.MAX_VALUE)
                    : Integer.MAX_VALUE;
            matched.add(new RankedTrigger(trigger, def.priority().ordinal(), rank, index));
            index++;
        }
        matched.sort(Comparator.comparingInt(RankedTrigger::priority)
                .thenComparingInt(RankedTrigger::rank)
                .thenComparingInt(RankedTrigger::order));
        return matched.stream().map(RankedTrigger::trigger).toList();
    }

    private Map<UUID, Integer> buildPlayerTurnOrderRanks() {
        Map<UUID, Integer> ranks = new HashMap<>();
        Set<UUID> visited = new HashSet<>();
        UUID cursor = optionalId(Attributes.ACTIVE_PLAYER).orElse(null);
        int rank = 0;
        while (cursor != null && visited.add(cursor) && game().hasView(cursor)) {
            View candidate = game().getView(cursor);
            if (candidate instanceof PlayerView playerView) {
                if (!playerView.isOusted()) {
                    ranks.put(cursor, rank++);
                }
                cursor = playerView.optionalId(Attributes.PREY).orElse(null);
            } else {
                break;
            }
        }
        List<PlayerView> remaining = players != null ? players : fetchPlayers();
        for (PlayerView player : remaining) {
            if (!player.isOusted() && !ranks.containsKey(player.id())) {
                ranks.put(player.id(), rank++);
            }
        }
        return ranks;
    }

    /**
     * Registers a transient {@link Trigger} instance on this game view.
     *
     * @param trigger the trigger instance to register, must not be null
     * @return the registered trigger
     */
    public Trigger registerTrigger(Trigger trigger) {
        return triggers.add(trigger);
    }

    /**
     * Resolves {@code definitionId} from the game's trigger repository and registers a deterministic
     * {@link Trigger} instance for {@code (sourceId, subjectId, controllerId)}.
     *
     * @param definitionId trigger definition ID, must not be null
     * @param sourceId     originating entity UUID, must not be null
     * @param subjectId    subject entity UUID, must not be null
     * @param controllerId controlling Methuselah UUID, may be null
     * @return the registered trigger
     */
    public Trigger registerTrigger(String definitionId, UUID sourceId, UUID subjectId, UUID controllerId) {
        TriggerDefinition def = game().triggerDefinitions().byId(definitionId);
        return triggers.add(Trigger.create(sourceId, subjectId, controllerId, def));
    }

    /**
     * Removes a trigger by its unique deterministic identifier.
     *
     * @param triggerId the trigger UUID
     * @return {@code true} if removed; {@code false} otherwise
     */
    public boolean removeTrigger(UUID triggerId) {
        return triggers.remove(triggerId);
    }

    /**
     * Removes all triggers registered with {@code sourceId}.
     *
     * @param sourceId the source entity UUID
     */
    public void removeTriggersBySource(UUID sourceId) {
        triggers.removeBySource(sourceId);
    }

    /**
     * Removes all triggers registered with {@code subjectId}.
     *
     * @param subjectId the subject entity UUID
     */
    public void removeTriggersBySubject(UUID subjectId) {
        triggers.removeBySubject(subjectId);
    }

    /**
     * Enqueues a {@link net.vekn.vtes.events.TriggerEvent} for asynchronous evaluation of all
     * triggers matching {@code context}.
     *
     * @param context the trigger firing point context, must not be null
     */
    public void fireTriggers(TriggerContext context) {
        Objects.requireNonNull(context, "TriggerContext is null");
        game().queue().push(Events.trigger(context));
    }

    /**
     * Immediately executes all registered triggers matching {@code context} synchronously without
     * pushing a {@code TriggerEvent} onto the event queue, re-validating each trigger's
     * registration and live condition before execution.
     *
     * @param context trigger context describing the occurring event, must not be null
     */
    public void fireTriggersNow(TriggerContext context) {
        fireTriggersNow(context, null);
    }

    /**
     * Immediately executes registered triggers matching {@code context} and optional {@code filter}
     * synchronously, re-validating each trigger's registration and live condition before execution.
     *
     * @param context trigger context describing the occurring event, must not be null
     * @param filter  optional predicate to restrict which matched triggers execute, or {@code null}
     */
    public void fireTriggersNow(TriggerContext context, Predicate<Trigger> filter) {
        Objects.requireNonNull(context, "TriggerContext is null");
        for (Trigger trigger : matchingTriggers(context)) {
            if (filter != null && !filter.test(trigger)) {
                continue;
            }
            trigger(trigger.id())
                    .filter(t -> t.definition().condition().test(game(), t))
                    .ifPresent(t -> t.definition().effect().execute(game(), t, context));
        }
    }

    /**
     * Returns active (non-ousted) player IDs ordered clockwise around {@link Attributes#PREY}
     * links starting from {@code startPlayerId}, appending any unreachable non-ousted players.
     *
     * @param startPlayerId starting player UUID, may be {@code null}
     * @return ordered list of non-ousted player UUIDs
     */
    public List<UUID> activePlayersClockwiseFrom(UUID startPlayerId) {
        List<UUID> result = new ArrayList<>();
        Set<UUID> visited = new LinkedHashSet<>();
        UUID cursor = startPlayerId;
        while (cursor != null && visited.add(cursor)) {
            Optional<PlayerView> playerOpt = game().optionalView(cursor, PlayerView.class);
            if (playerOpt.isEmpty()) {
                break;
            }
            PlayerView player = playerOpt.get();
            if (!player.isOusted()) {
                result.add(cursor);
            }
            cursor = player.optionalId(Attributes.PREY).orElse(null);
        }
        game().views()
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .filter(p -> !p.isOusted() && !result.contains(p.id()))
                .map(View::id)
                .forEach(result::add);
        return result;
    }

    /**
     * Returns {@code true} if {@code playerId} currently has impulse (or active-player priority
     * when no combat, referendum, or action is open) to use player-level optional abilities.
     *
     * @param playerId player UUID to check, may be {@code null}
     * @return {@code true} if the player currently has an opportunity to act
     */
    public boolean hasPlayerImpulseOpportunity(UUID playerId) {
        if (playerId == null) {
            return false;
        }
        if (currentCombat().isPresent()) {
            return currentCombat().get().impulsePlayerId().map(playerId::equals).orElse(true);
        }
        if (currentReferendum().isPresent()) {
            return currentReferendum().get().impulsePlayerId().map(playerId::equals).orElse(true);
        }
        if (currentAction().isPresent()) {
            return currentAction().get().impulsePlayerId().map(playerId::equals).orElse(true);
        }
        return optionalId(Attributes.ACTIVE_PLAYER).map(playerId::equals).orElse(true);
    }

    /**
     * Enforces that neither a cancel window nor a game action stack frame is currently open.
     *
     * @param context trace context used for failure reporting
     * @param label   context verb/noun describing what cannot proceed (e.g., {@code "action"})
     */
    public void requireNoOpenGameActionOrCancelWindow(TraceContext context, String label) {
        context.require(() -> currentWindow() != GameWindow.CANCEL_WINDOW,
                "Cannot advance " + label + " while cancel window is open");
        context.require(() -> currentGameAction().isEmpty(),
                "Cannot advance " + label + " while a game action is on the stack");
    }

    @Override
    public void reconcile() {
        super.reconcile();
        this.players = new ArrayList<>(fetchPlayers());
        triggers.clear();
        game().views()
                .filter(v -> !v.id().equals(id()))
                .sorted(Comparator.comparing(View::id))
                .forEach(View::registerTriggers);
    }

    /**
     * Randomizes player seating order, establishes circular predator/prey links,
     * and sets the first seated player as the active player.
     *
     * @throws EngineInvalidArgumentException if players collection is null
     */
    public void randomOrder() {
        TraceContext.of(this, "randomOrder")
                .requireNonNull(players, "Players is null");
        Collections.shuffle(players);
        for (int i = 0; i < players.size(); i++) {
            if (i == 0)
                set(Attributes.ACTIVE_PLAYER, players.get(i).id());
            players.get(i).set(Attributes.PREDATOR, players.get((i + 1) % players.size()).id());
            players.get(i).set(Attributes.PREY, players.get((i - 1 + players.size()) % players.size()).id());
        }
    }

    /**
     * Ousts a player from the game, marking them ousted, rewiring the predator/prey
     * circle,
     * moving non-permanent controlled cards directly to {@link Region#REMOVED},
     * calling
     * {@link View#burn(Region)} with {@link Region#REMOVED} on every permanent they
     * control
     * (and with {@link Region#ASH_HEAP} on surviving players' cards attached
     * directly to the
     * ousted player), excluding them from active players, and awarding victory
     * points to
     * their predator.
     *
     * @param player the player view being ousted, must not be null or already
     *               ousted
     * @throws EngineInvalidArgumentException if {@code player} is null or already
     *                                        ousted
     */
    public void oustPlayer(PlayerView player) {
        TraceContext context = TraceContext.of(this, "oustPlayer")
                .argument("player", player)
                .requireNonNull(player, "Player is null")
                .enter();
        context.require(() -> !player.isOusted(), "Player is already ousted");

        int victoryPoints = 1;
        UUID oustedPlayerId = player.id();
        UUID predatorId = player.predatorId();
        UUID preyId = player.preyId();
        // Gambit Accepted (100799) [RTR 20040501]: when ousted, predator gains +1 additional VP per copy.
        int gambitOustBonus = (int) game().views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && oustedPlayerId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                        && "100799".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                .count();
        victoryPoints += gambitOustBonus;

        PlayerView predator = player(predatorId);

        player.set(Attributes.OUSTED, true);
        player.set(Attributes.PREDATOR, (UUID) null);
        player.set(Attributes.PREY, (UUID) null);

        // remove ousted player from circle
        predator.set(Attributes.PREY, preyId);
        player(preyId).set(Attributes.PREDATOR, predatorId);

        if (Optional.of(oustedPlayerId).equals(optionalId(Attributes.ACTIVE_PLAYER))) {
            set(Attributes.ACTIVE_PLAYER, preyId);
        }

        // Partition controlled entities: permanents go through async burn -> REMOVED;
        // non-permanent zones move directly to REMOVED.
        List<View> controlledViews = game().views()
                .filter(view -> !view.id().equals(oustedPlayerId))
                .filter(view -> view.type() != EntityType.GAME
                        && view.type() != EntityType.GAME_ACTION
                        && view.type() != EntityType.ACTION
                        && view.type() != EntityType.ACTION_EFFECT
                        && view.type() != EntityType.REFERENDUM
                        && view.type() != EntityType.COMBAT
                        && view.type() != EntityType.COMBAT_EFFECT)
                .filter(view -> Optional.of(oustedPlayerId).equals(view.optionalId(Attributes.CONTROLLER)))
                .toList();
        for (View controlled : controlledViews) {
            if (controlled.isInPlay() || controlled.isContested()) {
                controlled.burn(Region.REMOVED);
            } else {
                controlled.attachedTo().ifPresent(host -> host.detachView(controlled));
                controlled.revokeProvidedGameActions();
                controlled.moveTo(Region.REMOVED);
            }
        }
        for (View attached : List.copyOf(player.attachedViews())) {
            if (!Optional.of(oustedPlayerId).equals(attached.optionalId(Attributes.CONTROLLER))) {
                attached.burn(Region.ASH_HEAP);
            }
        }

        player.reconcile();
        removeTriggersBySource(oustedPlayerId);
        removeTriggersBySubject(oustedPlayerId);
        if (this.players != null) {
            this.players.removeIf(p -> p.id().equals(oustedPlayerId));
        }
        if (hasEdge(oustedPlayerId)) {
            clearEdge();
        }
        currentReferendum().ifPresent(ref -> ref.handlePlayerOusted(oustedPlayerId));
        currentCombat().ifPresent(combat -> combat.handlePlayerOusted(oustedPlayerId));
        currentAction().ifPresent(action -> action.handlePlayerOusted(oustedPlayerId));

        if (predatorId.equals(preyId)) {
            victoryPoints += 1;
        }

        // Award victory points BEFORE +6 oust pool so The Rising (101640) [LSJ 20100208] lets the
        // predator gain their VP first and receive the +6 pool.
        int baseOustPool = optionalInteger(Attributes.POLITICAL_FLUX_OUST_POOL, 6);
        if (optionalInteger(Attributes.POLITICAL_FLUX_OUST_POOL, -1) > 0) {
            set(Attributes.POLITICAL_FLUX_OUST_POOL, (String) null);
        }
        int remainingPredatorVps = victoryPoints;
        // Life Boon (101103) [RTR 19951017] [RTR 19991206] [RTR 20000501]:
        // Next VP(s) predator gains from ousting another Methuselah go to creditor(s) instead.
        if (!predatorId.equals(oustedPlayerId) && remainingPredatorVps > 0) {
            List<View> activeLifeBoons = game().views()
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                            && "101103".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                            && predatorId.equals(v.optionalId(Attributes.BOON_DEBTOR).orElse(null)))
                    .toList();
            boolean lastTwoPlayers = predatorId.equals(preyId);
            for (View lifeBoon : activeLifeBoons) {
                if (remainingPredatorVps <= 0) {
                    break;
                }
                UUID creditorId = lifeBoon.optionalId(Attributes.BOON_CREDITOR).orElse(null);
                if (creditorId != null && !creditorId.equals(oustedPlayerId)
                        && game().hasView(creditorId) && !player(creditorId).isOusted()) {
                    PlayerView creditor = player(creditorId);
                    if (lastTwoPlayers && creditorId.equals(oustedPlayerId)) {
                        continue;
                    }
                    creditor.set(Attributes.VICTORY_POINTS, creditor.victoryPoints() + 1);
                    creditor.set(Attributes.LAST_VP_GAINED_TURN, turnNumber());
                    remainingPredatorVps--;
                    StandardGameActions.burnPermanentToAshHeap(game(), lifeBoon);
                } else if (lastTwoPlayers && creditorId != null && creditorId.equals(oustedPlayerId)) {
                    // [RTR 19991206]: Simultaneous oust / last-two special half-VP case if applicable
                    player.set(Attributes.HALF_VICTORY_POINTS, player.halfVictoryPoints() + 1);
                    predator.set(Attributes.HALF_VICTORY_POINTS, predator.halfVictoryPoints() + 1);
                    remainingPredatorVps--;
                    StandardGameActions.burnPermanentToAshHeap(game(), lifeBoon);
                }
            }
        }
        if (remainingPredatorVps > 0) {
            predator.set(Attributes.VICTORY_POINTS, predator.victoryPoints() + remainingPredatorVps);
            predator.set(Attributes.LAST_VP_GAINED_TURN, turnNumber());
        }
        predator.set(Attributes.POOL, predator.pool() + baseOustPool);
        if (victoryPoints > 0) {
            currentAction().ifPresent(act -> act.recordVpGained(predatorId));
        }
        // Release Event delayed replacements gated on oust (Absimiliard's Army 100011, The Rising 101640)
        net.vekn.vtes.cards.library.event.EventCardHelpers.releaseConditionalReplacementForAllPlayers(
                game(), net.vekn.vtes.cards.library.event.EventCardHelpers.COND_OUST);
        net.vekn.vtes.cards.library.event.EventCardHelpers.releaseConditionalReplacementForPlayer(
                game(), predatorId, net.vekn.vtes.cards.library.event.EventCardHelpers.COND_PREY_OUST);
        // Absimiliard's Army (100011): burn this card after a Methuselah is ousted.
        game().activeInPlayViewsWithCardId("100011").toList()
                .forEach(army -> StandardGameActions.burnPermanentToAshHeap(game(), army));
        // Last Stand (101074) [LSJ 20090731]: When any Methuselah is ousted while > 1 remain,
        // the current turn ends (after current action/post-action) and the ousted player's predator takes next turn.
        if (!predatorId.equals(preyId)) {
            boolean hasLastStand = game().views().anyMatch(v -> v.isInPlay()
                    && !v.isAnyContested()
                    && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                    && "101074".equals(v.optionalString(Attributes.CARD_ID).orElse(null)));
            if (hasLastStand) {
                set(Attributes.LAST_STAND_NEXT_PLAYER, predatorId);
            }
        }
        game().views()
                .filter(v -> v.isInPlay()
                        && !v.isAnyContested()
                        && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                        && predatorId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null)))
                .filter(v -> v.attachedTo()
                        .filter(host -> CardRequirements.isMinion().test(game(), host))
                        .map(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.READY
                                && !host.isAnyContested())
                        .orElse(true))
                .toList()
                .forEach(view -> view.optionalCard().ifPresent(card -> {
                    String bonusRaw = card.get(Attributes.PREDATOR_OUST_POOL_BONUS);
                    if (bonusRaw != null && !bonusRaw.isBlank()) {
                        int bonus = Integer.parseInt(bonusRaw);
                        if (bonus > 0) {
                            if (Boolean.parseBoolean(card.get(Attributes.BURN_ON_PREDATOR_OUST))) {
                                StandardGameActions.burnPermanentToAshHeap(game(), view);
                            }
                            predator.set(Attributes.POOL, predator.pool() + bonus);
                        }
                    }
                }));

        // If only one non-ousted player remains, resolve the game
        if (predatorId.equals(preyId)) {
            // Gambit Accepted (100799): surviving controller gains +1 VP per copy when game ends.
            int gambitSurviveBonus = (int) game().views()
                    .filter(v -> v.isInPlay()
                            && !v.isAnyContested()
                            && !net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(game(), v)
                            && predatorId.equals(v.optionalId(Attributes.CONTROLLER).orElse(null))
                            && "100799".equals(v.optionalString(Attributes.CARD_ID).orElse(null)))
                    .count();
            if (gambitSurviveBonus > 0) {
                predator.set(Attributes.VICTORY_POINTS, predator.victoryPoints() + gambitSurviveBonus);
            }
            set(Attributes.WINNER, predator.id());
            setWindow(GameWindow.GAME_OVER);
            set(Attributes.PRIORITY_PLAYER, (UUID) null);
        }
        context.leave();
    }
}
