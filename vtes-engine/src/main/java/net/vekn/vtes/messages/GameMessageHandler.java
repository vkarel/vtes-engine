package net.vekn.vtes.messages;

import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.model.GameProvider;
import net.vekn.vtes.model.LoggerProvider;
import net.vekn.vtes.views.*;

import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Message handler that authenticates, validates, and processes incoming {@link InboundGameMessage}
 * instances against the target {@link Game}.
 */
public final class GameMessageHandler implements GameInput, GameProvider, LoggerProvider {
    private static final Logger LOG = Logger.getLogger(GameMessageHandler.class.getName());

    private final Game game;

    /**
     * Constructs a new message handler for the specified game.
     *
     * @param game the game instance, must not be null
     * @throws EngineInvalidArgumentException if {@code game} is null
     */
    public GameMessageHandler(Game game) {
        this.game = game;
        TraceContext.of(this, "constructor")
                .argument("game", game)
                .requireNonNull(game, "Game is null");
    }

    /**
     * Returns the game associated with this message handler.
     *
     * @return the game
     */
    @Override
    public Game game() {
        return game;
    }

    /**
     * Returns the logger associated with this message handler.
     *
     * @return the logger
     */
    @Override
    public Logger logger() {
        return LOG;
    }

    @Override
    public void receive(UUID playerExternalId, InboundGameMessage message) {
        TraceContext context = TraceContext.of(this, "receive")
                .argument("playerExternalId", playerExternalId)
                .argument("message", message)
                .requireNonNull(playerExternalId, "PlayerExternalId is null")
                .requireNonNull(message, "Message is null")
                .enter();

        if (!game.id().equals(message.gameId())) {
            context.argument("messageGameId", message.gameId());
            throw context.invalidArgument("Invalid game ID: ${messageGameId}").build();
        }

        PlayerView player = game.views()
                .filter(view -> view.type().equals(EntityType.PLAYER))
                .map(view -> view.as(PlayerView.class))
                .filter(p -> playerExternalId.equals(p.playerExternalId()))
                .findFirst()
                .orElseThrow(() -> context.noSuchElement("Player not found for external ID: ${playerExternalId}").build());

        if (!player.id().equals(message.playerId())) {
            context.argument("playerId", player.id());
            context.argument("messagePlayerId", message.playerId());
            throw context.invalidArgument("Player ID mismatch for external ID: ${playerExternalId}").build();
        }

        message.handle(this);
        context.leave();
    }

    /**
     * Handles a {@link ChooseGameAction} message from a player by creating and initializing
     * the corresponding {@link GameActionView} in the game.
     *
     * @param message the action selection message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, the action is not assignable/usable,
     *                                        a hand-card subject is not controlled by {@code message.playerId()},
     *                                        or the action is an engine-internal draw action
     * @throws EngineNoSuchElementException   if {@code actionId} is missing or unknown, or if the player or
     *                                        subject entity does not exist
     */
    public void handleChooseGameAction(ChooseGameAction message) {
        TraceContext context = TraceContext.of(this, "handleChooseGameAction")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        if (message.actionId() != null && game.gameActionDefinitions() != null) {
            game.gameActionDefinitions().findById(message.actionId())
                    .filter(def -> def.drawRole() != DrawActionRole.NONE)
                    .ifPresent(def -> {
                        throw context.argument("actionId", message.actionId())
                                .invalidArgument("Draw action '${actionId}' is executed automatically "
                                        + "and cannot be chosen")
                                .build();
                    });
        }
        GameActionView actionView = game.view().newGameAction(message);
        context.fine("Created game action " + actionView.id());
        context.leave();
    }

    /**
     * Handles a {@link ProvideGameActionArgument} message, resolving the target action
     * and queueing a corresponding argument event.
     *
     * @param message the argument message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null
     * @throws EngineNoSuchElementException   if no explicit or active game action can be resolved
     */
    public void handleGameActionArgument(ProvideGameActionArgument message) {
        TraceContext context = TraceContext.of(this, "handleGameActionArgument")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();

        UUID actionId = message.gameActionId();
        if (actionId == null) {
            GameView gameView = game.getView(game.id(), GameView.class);
            actionId = gameView.currentGameAction()
                    .map(GameActionView::id)
                    .orElseThrow(() -> context.noSuchElement("No active game action found").build());
        }

        final UUID resolvedActionId = actionId;
        Optional<GameActionView> targetActionOpt = game.views()
                .filter(v -> resolvedActionId.equals(v.id()) && v instanceof GameActionView)
                .map(GameActionView.class::cast)
                .findFirst();
        if (targetActionOpt.isPresent()
                && StandardGameActions.GAME_OF_MALKAV_CHOOSE.equals(targetActionOpt.get().definition().id())
                && !"DONE".equals(message.value())) {
            StandardGameActions.handleGameOfMalkavSubmission(
                    game, targetActionOpt.get(), message.playerId(), message.value());
            context.fine("Recorded Game of Malkav submission for player " + message.playerId());
            context.leave();
            return;
        }

        game.queue().push(Events.gameActionArgument(
                actionId, message.argumentName(), message.value(), message.argumentValue()));
        context.fine("Queued argument for action " + actionId);
        context.leave();
    }

    /**
     * Handles a {@link CancelGameAction} message, cancelling the active game action if it is
     * still in {@link net.vekn.vtes.enums.GameActionState#GATHERING_ARGUMENTS} and controlled
     * by {@code message.playerId()}.
     *
     * @param message the cancel message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, targets a different action,
     *                                        is not controlled by {@code message.playerId()}, or is
     *                                        not cancellable during argument gathering
     * @throws EngineNoSuchElementException   if no active game action exists
     */
    public void handleCancelGameAction(CancelGameAction message) {
        TraceContext context = TraceContext.of(this, "handleCancelGameAction")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        GameView gameView = game.getView(game.id(), GameView.class);
        GameActionView current = gameView.currentGameAction()
                .orElseThrow(() -> context.noSuchElement("No active game action found").build());
        if (message.gameActionId() != null) {
            context.require(() -> message.gameActionId().equals(current.id()),
                    "Requested gameActionId '${message.gameActionId}' does not match current game action '${current.id}'");
        }
        context.require(current::isCancellableDuringArguments,
                "GameAction cannot be cancelled once arguments are completed");
        context.require(() -> message.playerId().equals(current.controllerId()),
                "Only the controller of the game action may cancel it during argument gathering");
        current.cancelDuringArguments();
        context.fine("Cancelled game action " + current.id() + " during argument gathering");
        context.leave();
    }

    /**
     * Handles a {@link DeclareBlock} message by validating blocker eligibility and impulse
     * synchronously before queueing a {@link net.vekn.vtes.events.DeclareBlockEvent}.
     *
     * @param message the declare block message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, wrong state/impulse/player, or
     *                                        minion cannot declare block
     * @throws EngineNoSuchElementException   if no active minion action exists or the target minion does not exist
     */
    public void handleDeclareBlock(DeclareBlock message) {
        TraceContext context = TraceContext.of(this, "handleDeclareBlock")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        ActionView action = requireActiveAction(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> action.state() == ActionState.SELECT_BLOCKERS,
                "Cannot declare block outside SELECT_BLOCKERS");
        context.require(() -> action.blockingMinionId().isEmpty(),
                "Another minion is already declared as blocking");
        context.require(() -> action.canPlayerDeclareBlock(message.playerId()),
                "Player does not have the opportunity to block");
        context.require(() -> Optional.of(message.playerId()).equals(action.impulsePlayerId()),
                "Player does not hold action impulse");
        View minion = game.getView(message.minionId());
        context.require(() -> CardRequirements.canDeclareBlock().test(game, minion),
                "Minion cannot declare block");
        game.queue().push(Events.declareBlock(message.playerId(), message.minionId()));
        context.fine("Queued declare block by minion " + message.minionId());
        context.leave();
    }

    /**
     * Handles a {@link CeaseBlock} message by validating block-attempt state and impulse
     * synchronously before queueing a {@link net.vekn.vtes.events.CeaseBlockEvent}.
     *
     * @param message the cease block message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, wrong state/impulse/player, or no blocker exists
     * @throws EngineNoSuchElementException   if no active minion action exists
     */
    public void handleCeaseBlock(CeaseBlock message) {
        TraceContext context = TraceContext.of(this, "handleCeaseBlock")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        ActionView action = requireActiveAction(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> action.state() == ActionState.BLOCK_ATTEMPT,
                "Cannot cease block outside BLOCK_ATTEMPT");
        context.require(() -> action.blockingMinionId().isPresent(),
                "No blocking minion is currently declared");
        context.require(() -> Optional.of(message.playerId()).equals(action.currentBlockingPlayerId()),
                "Player is not the current blocking player");
        context.require(() -> Optional.of(message.playerId()).equals(action.impulsePlayerId()),
                "Player does not hold action impulse");
        context.require(() -> action.stealth() > action.intercept(),
                "Cannot cease block when intercept meets or exceeds stealth");
        game.queue().push(Events.ceaseBlock(message.playerId()));
        context.fine("Queued cease block for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link DeclineBlocks} message by validating current blocking player and impulse
     * synchronously before queueing a {@link net.vekn.vtes.events.DeclineBlocksEvent}.
     *
     * @param message the decline blocks message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, or wrong state/impulse/player
     * @throws EngineNoSuchElementException   if no active minion action exists
     */
    public void handleDeclineBlocks(DeclineBlocks message) {
        TraceContext context = TraceContext.of(this, "handleDeclineBlocks")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        ActionView action = requireActiveAction(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> action.state() == ActionState.SELECT_BLOCKERS || action.state() == ActionState.BLOCK_ATTEMPT,
                "Cannot decline blocks in state " + action.state());
        context.require(() -> action.canPlayerDeclineBlocks(message.playerId()),
                "Player is not the current blocking player");
        context.require(() -> Optional.of(message.playerId()).equals(action.impulsePlayerId()),
                "Player does not hold action impulse");
        game.queue().push(Events.declineBlocks(message.playerId()));
        context.fine("Queued decline blocks for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link DeclareBlocked} message by validating acting player, impulse, declared blocker,
     * and intercept-vs-stealth condition before queueing a {@link net.vekn.vtes.events.DeclareBlockedEvent}.
     *
     * @param message the declare blocked message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, wrong state/impulse/player, no blocker
     *                                        exists, or {@code intercept() < stealth()}
     * @throws EngineNoSuchElementException   if no active minion action exists
     */
    public void handleDeclareBlocked(DeclareBlocked message) {
        TraceContext context = TraceContext.of(this, "handleDeclareBlocked")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        ActionView action = requireActiveAction(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> action.state() == ActionState.BLOCK_ATTEMPT,
                "Cannot declare blocked outside BLOCK_ATTEMPT");
        context.require(() -> action.blockingMinionId().isPresent(),
                "Cannot declare blocked without a blocking minion");
        context.require(() -> message.playerId().equals(action.actingPlayerId()),
                "Only the acting player can declare the action blocked");
        context.require(() -> Optional.of(message.playerId()).equals(action.impulsePlayerId()),
                "Acting player does not hold action impulse");
        context.require(() -> action.intercept() >= action.stealth(),
                "Cannot declare blocked when stealth exceeds intercept");
        game.queue().push(Events.declareBlocked(message.playerId()));
        context.fine("Queued declare blocked for action " + action.id());
        context.leave();
    }

    /**
     * Handles a {@link PassActionImpulse} message by validating active action state and impulse
     * before queueing a {@link net.vekn.vtes.events.PassActionImpulseEvent}.
     *
     * @param message the pass action impulse message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, or caller does not hold impulse
     * @throws EngineNoSuchElementException   if no active minion action exists
     */
    public void handlePassActionImpulse(PassActionImpulse message) {
        TraceContext context = TraceContext.of(this, "handlePassActionImpulse")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        ActionView action = requireActiveAction(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> action.state() == ActionState.AS_THE_ACTION_IS_ANNOUNCED
                        || action.state() == ActionState.MODIFY_ACTION
                        || action.state() == ActionState.SELECT_BLOCKERS
                        || action.state() == ActionState.BLOCK_ATTEMPT
                        || action.state() == ActionState.ACTION_BLOCKED
                        || action.state() == ActionState.BLOCKS_DECLINED
                        || action.state() == ActionState.POST_BLOCK
                        || action.state() == ActionState.POST_ACTION,
                "Cannot pass action impulse in state " + action.state());
        context.require(() -> Optional.of(message.playerId()).equals(action.impulsePlayerId()),
                "Player does not hold action impulse");
        if (action.state() == ActionState.SELECT_BLOCKERS) {
            context.require(
                    () -> !action.canPlayerDeclineBlocks(message.playerId()),
                    "Blocking player cannot pass impulse in SELECT_BLOCKERS; must declare a block or decline blocks");
        }
        if (action.state() == ActionState.BLOCK_ATTEMPT && action.blockingMinionId().isPresent()) {
            context.require(
                    () -> !(Optional.of(message.playerId()).equals(action.currentBlockingPlayerId())
                            && action.stealth() > action.intercept()
                            && !action.hasOtherPlayerBlockAttemptAction(message.playerId())),
                    "Blocking player cannot pass impulse when stealth exceeds intercept; must add intercept or cease/decline block");
            context.require(
                    () -> !(message.playerId().equals(action.actingPlayerId())
                            && action.intercept() >= action.stealth()
                            && !action.hasOtherPlayerBlockAttemptAction(message.playerId())),
                    "Acting player cannot pass impulse when intercept meets or exceeds stealth; must add stealth or declare action blocked");
        }
        game.queue().push(Events.passActionImpulse(message.playerId()));
        context.fine("Queued pass action impulse for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link CastVotes} message by validating polling state, referendum impulse, vote
     * source ownership, and available votes or Edge control before queueing a
     * {@link net.vekn.vtes.events.CastVotesEvent}.
     *
     * @param message the cast votes message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, wrong state/impulse/source, or
     *                                        insufficient votes
     * @throws EngineNoSuchElementException   if no active referendum exists or source entity is missing
     */
    public void handleCastVotes(CastVotes message) {
        TraceContext context = TraceContext.of(this, "handleCastVotes")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        ReferendumView referendum = requireActiveReferendum(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> referendum.state() == ReferendumState.POLLING,
                "Cannot cast votes outside POLLING");
        context.require(() -> Optional.of(message.playerId()).equals(referendum.impulsePlayerId()),
                "Player does not hold referendum impulse");
        context.require(() -> message.amount() >= 1,
                "Vote amount must be at least 1");

        if (message.burnEdge()) {
            context.require(() -> message.amount() == 1,
                    "Burning The Edge grants exactly 1 vote");
            context.require(() -> referendum.canBurnEdgeForVote(message.playerId()),
                    "Player cannot burn The Edge for a vote");
        } else {
            context.require(() -> message.sourceId() != null,
                    "Vote source ID is required when not burning The Edge");
            if (message.sourceId().equals(message.playerId())) {
                PlayerView player = game.getView(message.playerId(), PlayerView.class);
                context.require(() -> referendum.availableVotesForPlayer(player) >= message.amount(),
                        "Insufficient available player votes");
            } else {
                View minion = game.getView(message.sourceId());
                context.require(() -> CardRequirements.isMinion().test(game, minion),
                        "Vote source is not a minion");
                UUID effectiveVoter = referendum.forcedVoteController(message.sourceId())
                        .orElseGet(() -> minion.optionalId(Attributes.CONTROLLER).orElse(null));
                context.require(() -> message.playerId().equals(effectiveVoter),
                        "Player does not control voting minion");
                int available = referendum.availableVotesForMinion(minion, message.side());
                context.require(() -> available > 0 && message.amount() == available,
                        "Minion must cast all available votes (" + available + ") on one side");
            }
        }

        game.queue().push(Events.castVotes(
                message.playerId(),
                message.sourceId(),
                message.side(),
                message.amount(),
                message.burnEdge()));
        context.fine("Queued cast votes for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link CastBallot} message by validating polling state, referendum impulse, Priscus
     * minion ownership, and available ballot before queueing a
     * {@link net.vekn.vtes.events.CastBallotEvent}.
     *
     * @param message the cast ballot message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, wrong state/impulse/minion, or no
     *                                        ballot available
     * @throws EngineNoSuchElementException   if no active referendum exists or minion entity is missing
     */
    public void handleCastBallot(CastBallot message) {
        TraceContext context = TraceContext.of(this, "handleCastBallot")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        ReferendumView referendum = requireActiveReferendum(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> referendum.state() == ReferendumState.POLLING,
                "Cannot cast ballot outside POLLING");
        context.require(() -> Optional.of(message.playerId()).equals(referendum.impulsePlayerId()),
                "Player does not hold referendum impulse");

        View minion = game.getView(message.minionId());
        context.require(() -> CardRequirements.isMinion().test(game, minion),
                "Ballot source is not a minion");
        UUID effectiveVoter = referendum.forcedVoteController(message.minionId())
                .orElseGet(() -> minion.optionalId(Attributes.CONTROLLER).orElse(null));
        context.require(() -> message.playerId().equals(effectiveVoter),
                "Player does not control Priscus minion");
        context.require(() -> referendum.availableBallotsForMinion(minion) >= 1,
                "Minion has no available Priscus ballot");

        game.queue().push(Events.castBallot(message.playerId(), message.minionId(), message.side()));
        context.fine("Queued cast ballot by minion " + message.minionId());
        context.leave();
    }

    /**
     * Handles a {@link PassReferendumImpulse} message by validating active referendum state and
     * impulse synchronously before queueing a {@link net.vekn.vtes.events.PassReferendumImpulseEvent}.
     *
     * @param message the pass referendum impulse message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, wrong state, or caller does not hold
     *                                        referendum impulse
     * @throws EngineNoSuchElementException   if no active referendum exists
     */
    public void handlePassReferendumImpulse(PassReferendumImpulse message) {
        TraceContext context = TraceContext.of(this, "handlePassReferendumImpulse")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        ReferendumView referendum = requireActiveReferendum(context);
        requireNoOpenGameActionOrCancelWindow(context);
        ReferendumState current = referendum.state();
        context.require(() -> current == ReferendumState.PRE_POLLING
                        || current == ReferendumState.POLLING
                        || current == ReferendumState.POST_REFERENDUM,
                "Cannot pass referendum impulse in state " + current);
        context.require(() -> Optional.of(message.playerId()).equals(referendum.impulsePlayerId()),
                "Player does not hold referendum impulse");
        game.queue().push(Events.passReferendumImpulse(message.playerId()));
        context.fine("Queued pass referendum impulse for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link PassCombatImpulse} message by validating active combat state,
     * interactive impulse step, combat impulse ownership, and absence of unfulfilled
     * mandatory maneuvers or presses before queueing a {@link net.vekn.vtes.events.PassCombatImpulseEvent}.
     *
     * @param message the pass combat impulse message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, wrong step, caller does not hold
     *                                        combat impulse, or a mandatory maneuver/press is unfulfilled
     * @throws EngineNoSuchElementException   if no active combat exists
     */
    public void handlePassCombatImpulse(PassCombatImpulse message) {
        TraceContext context = TraceContext.of(this, "handlePassCombatImpulse")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        CombatView combat = requireActiveCombat(context);
        requireNoOpenGameActionOrCancelWindow(context);
        CombatStep current = combat.step();
        boolean awaitingPreStrikeResolution = current == CombatStep.RESOLVE_STRIKES
                && (combat.actingDeclaredStrike().isPresent() || combat.defendingDeclaredStrike().isPresent());
        context.require(() -> combat.isInteractiveImpulseStep(current) || awaitingPreStrikeResolution,
                "Cannot pass combat impulse in step " + current);
        context.require(() -> Optional.of(message.playerId()).equals(combat.impulsePlayerId()),
                "Player does not hold combat impulse");
        if (current == CombatStep.DETERMINE_RANGE) {
            context.require(() -> !combat.hasUnfulfilledMandatoryManeuverForPlayer(message.playerId()),
                    "Cannot pass combat impulse while an unfulfilled mandatory maneuver exists");
        } else if (current == CombatStep.PRESS) {
            context.require(() -> !combat.hasUnfulfilledMandatoryPressForPlayer(message.playerId()),
                    "Cannot pass combat impulse while an unfulfilled mandatory press exists");
        }
        game.queue().push(Events.passCombatImpulse(message.playerId()));
        context.fine("Queued pass combat impulse for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link DeclareManeuver} message by validating active combat state,
     * {@link CombatStep#DETERMINE_RANGE}, combat impulse ownership, consecutive-maneuver
     * restrictions, and range change before queueing a {@link net.vekn.vtes.events.DeclareManeuverEvent}.
     *
     * @param message the declare maneuver message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, step is not {@code DETERMINE_RANGE},
     *                                        caller does not hold combat impulse, minion maneuvered
     *                                        last, or target range equals current range
     * @throws EngineNoSuchElementException   if no active combat exists
     */
    public void handleDeclareManeuver(DeclareManeuver message) {
        TraceContext context = TraceContext.of(this, "handleDeclareManeuver")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        CombatView combat = requireActiveCombat(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> combat.step() == CombatStep.DETERMINE_RANGE,
                "Cannot declare maneuver outside DETERMINE_RANGE");
        context.require(() -> Optional.of(message.playerId()).equals(combat.impulsePlayerId()),
                "Player does not hold combat impulse");
        UUID minionId = combat.combatantForPlayer(message.playerId());
        context.require(() -> !minionId.equals(combat.lastManeuverMinionId().orElse(null)),
                "Minion cannot use two maneuvers in a row");
        context.require(() -> message.targetRange() != combat.range(),
                "Maneuver target range must differ from current range");
        game.queue().push(Events.declareManeuver(
                message.playerId(),
                message.sourceId(),
                message.grantId(),
                message.targetRange()));
        context.fine("Queued declare maneuver to " + message.targetRange() + " for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link ChooseStrike} message by validating active combat state,
     * {@link CombatStep#CHOOSE_STRIKES}, and combat impulse ownership before queueing a
     * {@link net.vekn.vtes.events.ChooseStrikeEvent}.
     *
     * @param message the choose strike message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, step is not {@code CHOOSE_STRIKES},
     *                                        or caller does not hold combat impulse
     * @throws EngineNoSuchElementException   if no active combat exists
     */
    public void handleChooseStrike(ChooseStrike message) {
        TraceContext context = TraceContext.of(this, "handleChooseStrike")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        CombatView combat = requireActiveCombat(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> combat.step() == CombatStep.CHOOSE_STRIKES,
                "Cannot choose strike outside CHOOSE_STRIKES");
        context.require(() -> Optional.of(message.playerId()).equals(combat.impulsePlayerId()),
                "Player does not hold combat impulse");
        game.queue().push(Events.chooseStrike(
                message.playerId(),
                message.kind(),
                message.weaponCardId(),
                message.sourceCardId(),
                message.strikeDefinitionId(),
                message.firstStrike(),
                message.continueActionAfterCombat()));
        context.fine("Queued choose strike " + message.kind() + " for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link PreventDamage} message by validating active combat state,
     * {@link CombatStep#DAMAGE_RESOLUTION}, and combat impulse ownership before queueing a
     * {@link net.vekn.vtes.events.PreventDamageEvent}.
     *
     * @param message the prevent damage message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, step is not {@code DAMAGE_RESOLUTION},
     *                                        or caller does not hold combat impulse
     * @throws EngineNoSuchElementException   if no active combat exists
     */
    public void handlePreventDamage(PreventDamage message) {
        TraceContext context = TraceContext.of(this, "handlePreventDamage")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        CombatView combat = requireActiveCombat(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> combat.step() == CombatStep.DAMAGE_RESOLUTION,
                "Cannot prevent damage outside DAMAGE_RESOLUTION");
        context.require(() -> Optional.of(message.playerId()).equals(combat.impulsePlayerId()),
                "Player does not hold combat impulse");
        game.queue().push(Events.preventDamage(
                message.playerId(),
                message.sourceId(),
                message.grantId(),
                message.packetId(),
                message.amount()));
        context.fine("Queued prevent damage (" + message.amount() + ") for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link DeclarePress} message by validating active combat state,
     * {@link CombatStep#PRESS}, combat impulse ownership, consecutive-press restrictions,
     * and press state change before queueing a {@link net.vekn.vtes.events.DeclarePressEvent}.
     *
     * @param message the declare press message, must not be null
     * @throws EngineInvalidArgumentException if {@code message} is null, cancel/game-action stack
     *                                        blocks progression, step is not {@code PRESS},
     *                                        caller does not hold combat impulse, minion pressed
     *                                        last, or press direction does not alter press state
     * @throws EngineNoSuchElementException   if no active combat exists
     */
    public void handleDeclarePress(DeclarePress message) {
        TraceContext context = TraceContext.of(this, "handleDeclarePress")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        CombatView combat = requireActiveCombat(context);
        requireNoOpenGameActionOrCancelWindow(context);
        context.require(() -> combat.step() == CombatStep.PRESS,
                "Cannot declare press outside PRESS");
        context.require(() -> Optional.of(message.playerId()).equals(combat.impulsePlayerId()),
                "Player does not hold combat impulse");
        UUID minionId = combat.combatantForPlayer(message.playerId());
        context.require(() -> !minionId.equals(combat.lastPressMinionId().orElse(null)),
                "Minion cannot use two presses in a row");
        context.require(() -> message.direction().appliesTo(combat.pressContinues()),
                "Press direction does not alter current press state");
        game.queue().push(Events.declarePress(
                message.playerId(),
                message.sourceId(),
                message.grantId(),
                message.direction()));
        context.fine("Queued declare press " + message.direction() + " for player " + message.playerId());
        context.leave();
    }

    /**
     * Handles a {@link SendChatMessage} from any seated player (regardless of turn, phase, impulse,
     * or ousted status) by recording a persisted chat {@link ActionLogView} entry on the game.
     *
     * @param message chat message payload, must not be null
     */
    public void handleSendChatMessage(SendChatMessage message) {
        TraceContext context = TraceContext.of(this, "handleSendChatMessage")
                .argument("message", message)
                .requireNonNull(message, "Message is null")
                .enter();
        PlayerView sender = game.getView(message.playerId(), PlayerView.class);
        ActionLogView logView = game.view().recordChatLog(sender, message.message());
        context.fine("Recorded in-game chat log " + logView.id() + " for player " + sender.id());
        context.leave();
    }

    private ActionView requireActiveAction(TraceContext context) {
        return game.view().currentAction()
                .orElseThrow(() -> context.noSuchElement("No active minion action in game").build());
    }

    private ReferendumView requireActiveReferendum(TraceContext context) {
        return game.view().currentReferendum()
                .orElseThrow(() -> context.noSuchElement("No active referendum in game").build());
    }

    private CombatView requireActiveCombat(TraceContext context) {
        return game.view().currentCombat()
                .orElseThrow(() -> context.noSuchElement("No active combat in game").build());
    }

    private void requireNoOpenGameActionOrCancelWindow(TraceContext context) {
        game.view().requireNoOpenGameActionOrCancelWindow(context, "action");
    }
}
