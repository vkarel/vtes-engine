package net.vekn.vtes.events;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.ActionResolutionEffect;
import net.vekn.vtes.effects.GameActionArgument;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;

/**
 * Event handler responsible for dispatching and executing logic associated with
 * internal game events.
 */
public class GameEventHandler {
    private final Game game;

    /**
     * Constructs a new game event handler for the given game.
     *
     * @param game the game instance
     */
    public GameEventHandler(Game game) {
        this.game = game;
    }

    /**
     * Returns the game instance associated with this handler.
     *
     * @return the game
     */
    public Game game() {
        return game;
    }

    /**
     * Prepends a {@link DrawToHandSizeEvent} for {@code playerId} to the front of
     * the
     * game event queue if an identical event is not already queued.
     *
     * @param game     the game instance, must not be null
     * @param playerId the target player UUID, must not be null
     * @throws NullPointerException if {@code game} or {@code playerId} is null
     */
    public static void enqueueDrawToHandSize(Game game, UUID playerId) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(playerId, "PlayerId is null");
        DrawToHandSizeEvent drawEvent = Events.drawToHandsize(playerId);
        boolean alreadyQueued = game.queue().stream().anyMatch(drawEvent::equals);
        if (!alreadyQueued) {
            game.queue().pushFirst(drawEvent);
        }
    }

    /**
     * Handles a request for a player to draw cards up to their effective hand size
     * by selecting and directly initiating a usable draw
     * {@link GameActionDefinition}
     * assigned to that player ({@link DrawActionRole#REPLACEMENT} ahead of
     * {@link DrawActionRole#STANDARD}). No cards are drawn or replaced while
     * {@link GameWindow#CANCEL_WINDOW} is open, and execution stops cleanly when
     * hand size is met or no draw actions are usable.
     *
     * @param game  the game instance, must not be null
     * @param event the draw to hand size event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDrawToHandSize(Game game, DrawToHandSizeEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDrawToHandSize")
                .argument("event", event)
                .enter();
        if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            context.leave();
            return;
        }
        PlayerView player = game.view().player(event.playerId());
        if (player.isOusted() || player.hand().size() >= player.handSize()) {
            context.leave();
            return;
        }
        List<GameActionDefinition> replacements = player.gameActions().stream()
                .filter(def -> def.drawRole() == DrawActionRole.REPLACEMENT && def.isUsable(game, player))
                .toList();
        List<GameActionDefinition> candidates = !replacements.isEmpty()
                ? replacements
                : player.gameActions().stream()
                        .filter(def -> def.drawRole() == DrawActionRole.STANDARD && def.isUsable(game, player))
                        .toList();
        if (candidates.isEmpty()) {
            context.leave();
            return;
        }
        GameActionDefinition drawDef = candidates.getFirst();
        game.view().newGameAction(ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(drawDef.id())
                .build());
        context.leave();
    }

    /**
     * Handles burning a permanent asynchronously. Detaches stale attachments and
     * any host view, revokes
     * provided game actions, resets transient in-play attributes
     * ({@link Attributes#LOCKED},
     * {@link Attributes#BLOOD}, {@link Attributes#CONTROLLER} -&gt;
     * {@link Attributes#OWNER},
     * {@link Attributes#CONTESTED}), moves the permanent to
     * {@link BurnPermanentEvent#targetRegion()}, and
     * reconciles affected players. Attached views are queued ahead of their host by
     * {@link View#burn(Region)}.
     *
     * @param game  the game instance, must not be null
     * @param event the burn permanent event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleBurnPermanent(Game game, BurnPermanentEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleBurnPermanent")
                .argument("event", event)
                .enter();

        View permanent = game.views()
                .filter(v -> event.permanentId().equals(v.id()))
                .findFirst()
                .orElse(null);
        if (permanent == null) {
            context.leave();
            return;
        }
        Region currentRegion = permanent.optionalEnum(Attributes.REGION, Region.class, null);
        if (currentRegion == Region.ASH_HEAP || currentRegion == Region.REMOVED
                || currentRegion == event.targetRegion()) {
            context.leave();
            return;
        }

        for (View stale : List.copyOf(permanent.attachedViews())) {
            permanent.detachView(stale);
        }

        UUID previousControllerId = permanent.optionalId(Attributes.CONTROLLER).orElse(null);
        UUID ownerId = permanent.optionalId(Attributes.OWNER).orElse(null);

        permanent.attachedTo().ifPresent(host -> host.detachView(permanent));
        permanent.revokeProvidedGameActions();

        if (permanent.optionalBoolean(Attributes.LOCKED, false)) {
            permanent.set(Attributes.LOCKED, false);
        }
        if (permanent.optionalInteger(Attributes.BLOOD, 0) != 0) {
            permanent.set(Attributes.BLOOD, 0);
        }
        if (ownerId != null && !ownerId.equals(previousControllerId)) {
            permanent.set(Attributes.CONTROLLER, ownerId);
        }

        PlayerView ownerPlayer = resolvePlayerView(game, ownerId);
        PlayerView previousController = resolvePlayerView(game, previousControllerId);

        if (event.targetRegion() == Region.ASH_HEAP
                && permanent.type() == EntityType.CARD
                && ownerPlayer != null) {
            permanent.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
        }
        permanent.moveTo(event.targetRegion());

        if (ownerPlayer != null) {
            ownerPlayer.reconcile();
        }
        if (previousController != null && !previousController.id().equals(ownerId)) {
            previousController.reconcile();
        }
        context.leave();
    }

    private static PlayerView resolvePlayerView(Game game, UUID playerId) {
        if (playerId == null) {
            return null;
        }
        return game.views()
                .filter(v -> playerId.equals(v.id()))
                .filter(PlayerView.class::isInstance)
                .map(PlayerView.class::cast)
                .findFirst()
                .orElse(null);
    }

    /**
     * Handles setting an argument value on a game action.
     *
     * @param game  the game instance
     * @param event the game action argument event
     */
    public void handleGameActionArgument(Game game, GameActionArgumentEvent event) {
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        actionView.handleArgument(event.argumentName(), event.value());
    }

    /**
     * Handles finalizing a game action. If the action is in the
     * {@link GameActionState#READY} state,
     * initiates an ongoing {@link ActionView} for root
     * {@link GameActionType#ACTION} actions with
     * an acting minion, attaches an {@link ActionEffectView} and runs attach hooks
     * for root
     * {@link GameActionType#MODIFIER}/{@link GameActionType#REACTION} effects when
     * an active action
     * exists, or evaluates the definition directly otherwise before marking it
     * {@link GameActionState#RESOLVED}. If the action is
     * {@link GameActionState#CANCELLED}, moves
     * any played provider or subject card still in {@link Region#AS_IS_PLAYED} to
     * {@link Region#ASH_HEAP}. Cleans up the action from the stack in all cases,
     * enqueueing
     * {@link DrawToHandSizeEvent} when the stack drains, closing any restored
     * {@link GameActionState#CANCELLED} parent window, or restoring a non-cancelled
     * parent's
     * saved cancel priority when returning to an open
     * {@link GameWindow#CANCEL_WINDOW}.
     *
     * @param game  the game instance
     * @param event the game action finalize event
     */
    public void handleGameActionFinalize(Game game, GameActionFinalizeEvent event) {
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        UUID controllerId = actionView.controllerId();
        View controllerView = actionView.controller();
        if (actionView.state() == GameActionState.READY) {
            finalizeReadyGameAction(game, actionView);
            actionView.setState(GameActionState.RESOLVED);
        } else if (actionView.state() == GameActionState.CANCELLED) {
            actionView.provider().ifPresent(card -> movePlayedCardToAshHeap(game, card));
            actionView.subject().ifPresent(card -> movePlayedCardToAshHeap(game, card));
        }
        boolean stackEmpty = game.removeGameAction(actionView);
        if (stackEmpty) {
            enqueueDrawsAfterStackDrain(game, controllerId, controllerView);
        } else {
            game.view().currentGameAction().ifPresent(parent -> {
                if (parent.state() == GameActionState.CANCELLED) {
                    game.view().closeCancelWindow(parent);
                } else if (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                        && game.view().priorityPlayerId().isEmpty()) {
                    parent.optionalId(Attributes.PRIORITY_PLAYER)
                            .ifPresent(game.view()::setPriorityPlayer);
                }
            });
        }
    }

    private static void finalizeReadyGameAction(Game game, GameActionView actionView) {
        GameActionDefinition def = actionView.definition();
        GameActionType type = actionView.actionType();
        if (actionView.parent() == null
                && type == GameActionType.ACTION
                && actionView.optionalId(Attributes.ACTING_MINION).or(actionView::subjectId).isPresent()) {
            ActionView.createFrom(game, actionView);
            return;
        }
        Optional<ActionView> ongoingOpt = game.view().currentAction();
        if (actionView.parent() == null
                && (type == GameActionType.MODIFIER || type == GameActionType.REACTION)
                && ongoingOpt.isPresent()) {
            ActionView ongoing = ongoingOpt.get();
            View sourceCard = actionView.provider()
                    .filter(v -> v.type() == EntityType.CARD)
                    .or(() -> actionView.subject().filter(v -> v.type() == EntityType.CARD
                            && v.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED))
                    .orElse(null);
            String cardId = def.cardId()
                    .or(() -> sourceCard != null ? sourceCard.optionalString(Attributes.CARD_ID) : Optional.empty())
                    .orElse(null);

            ActionEffectView.Builder effectBuilder = ActionEffectView.builder(game)
                    .actionId(ongoing.id())
                    .gameActionId(def.id())
                    .effectKind(type)
                    .effectPlayerId(actionView.controllerId())
                    .blockAttempt(ongoing.blockAttempt())
                    .index(ongoing.nextEffectSequence())
                    .limitedBleed(def.isLimitedBleed());
            if (cardId != null) {
                effectBuilder.cardId(cardId);
            }
            actionView.subjectId().ifPresent(effectBuilder::subjectId);
            actionView.effectLevel().ifPresent(effectBuilder::effectLevel);
            if (sourceCard != null) {
                effectBuilder.attribute(Attributes.SOURCE_CARD, sourceCard.id());
            }
            copyEffectArguments(def, actionView, effectBuilder);

            ActionEffectView effectView = effectBuilder.build();
            ongoing.onEffectAttached(effectView);
            def.evaluate(game, actionView);
            return;
        }
        def.evaluate(game, actionView);
    }

    private static void copyEffectArguments(
            GameActionDefinition def,
            GameActionView actionView,
            ActionEffectView.Builder effectBuilder) {
        Set<String> copied = new HashSet<>();
        for (GameActionArgument arg : def.arguments()) {
            String argName = arg.name();
            actionView.optionalString(argName).ifPresent(val -> {
                copied.add(argName);
                effectBuilder.attribute(argName, val);
            });
        }
        for (String standardArg : List.of(
                Attributes.TARGET_PLAYER,
                Attributes.TARGET_MINION,
                Attributes.TARGET_CARD,
                Attributes.TARGET,
                Attributes.AMOUNT)) {
            if (!copied.contains(standardArg)) {
                actionView.optionalString(standardArg).ifPresent(val -> effectBuilder.attribute(standardArg, val));
            }
        }
    }

    private static void enqueueDrawsAfterStackDrain(Game game, UUID controllerId, View controllerView) {
        List<UUID> playersNeedingDraw = new ArrayList<>();
        if (controllerView instanceof PlayerView controllerPlayer
                && !controllerPlayer.isOusted()
                && controllerPlayer.hand().size() < controllerPlayer.handSize()) {
            playersNeedingDraw.add(controllerPlayer.id());
        }
        List<PlayerView> gamePlayers = game.view().players();
        List<PlayerView> allPlayers = gamePlayers != null
                ? gamePlayers
                : game.views()
                        .filter(v -> v.type() == EntityType.PLAYER)
                        .map(v -> v.as(PlayerView.class))
                        .toList();
        for (PlayerView player : allPlayers) {
            if (!player.isOusted()
                    && !player.id().equals(controllerId)
                    && player.hand().size() < player.handSize()) {
                playersNeedingDraw.add(player.id());
            }
        }
        for (int i = playersNeedingDraw.size() - 1; i >= 0; i--) {
            enqueueDrawToHandSize(game, playersNeedingDraw.get(i));
        }
    }

    /**
     * Handles advancing cancel priority when a player passes their opportunity to
     * play a cancel reaction.
     *
     * @param game  the game instance
     * @param event the pass cancel priority event
     * @throws IllegalStateException if the game is not currently in a cancel window
     *                               or if the player does not have priority
     */
    public void handlePassCancelPriority(Game game, PassCancelPriorityEvent event) {
        GameView gameView = game.view();
        if (gameView.currentWindow() != GameWindow.CANCEL_WINDOW) {
            throw new IllegalStateException("Game is not in CANCEL_WINDOW");
        }
        Optional<UUID> currentPriority = gameView.priorityPlayerId();
        if (currentPriority.isPresent() && !currentPriority.get().equals(event.playerId())) {
            throw new IllegalStateException("Player " + event.playerId() + " does not have cancel priority");
        }
        gameView.passCancelPriority();
    }

    /**
     * Handles initializing a game by shuffling libraries and crypts, setting
     * starting pool,
     * initial hand size, victory points, master actions, drawing initial
     * uncontrolled crypt cards,
     * and queuing initial draws.
     *
     * @param game  the game instance
     * @param event the game initialization event
     */
    public void handleGameInit(Game game, GameInitEvent event) {
        game.reconcile();
        game.view().players().forEach(p -> {
            p.shuffle(p.library());
            p.shuffle(p.crypt());
            p.set(Attributes.VICTORY_POINTS, 0);
            p.set(Attributes.POOL, Constants.STARTING_POOL);
            p.set(Attributes.HAND_SIZE, Constants.HAND_SIZE);
            p.set(Attributes.MASTER_ACTIONS, Constants.MASTER_PHASE_ACTIONS);
            p.drawCryptCards(Constants.STARTING_UNCONTROLLED_SIZE);
            game.queue().push(Events.drawToHandsize(p.id()));
        });
        game.reconcile();
    }

    /**
     * Handles switching the game turn phase. If a target phase is specified,
     * switches to that phase;
     * otherwise advances the game to the next phase in the standard turn order.
     *
     * @param game  the game instance
     * @param event the switch phase event
     */
    public void handleSwitchPhase(Game game, SwitchPhaseEvent event) {
        GameView gameView = game.view();
        if (event.phase() != null) {
            gameView.setPhase(event.phase());
        } else {
            gameView.nextPhase();
        }
    }

    /**
     * Handles the end of a player's turn, advancing to the next player's turn.
     *
     * @param game  the game instance
     * @param event the end of turn event
     */
    public void handleEndOfTurn(Game game, EndOfTurnEvent event) {
        game.view().nextTurn();
    }

    /**
     * Handles declaring a ready unlocked minion as blocking the active minion
     * action.
     *
     * @param game  the game instance, must not be null
     * @param event the declare block event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDeclareBlock(Game game, DeclareBlockEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDeclareBlock")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handleDeclareBlock");
        action.declareBlock(event.playerId(), event.minionId());
        context.leave();
    }

    /**
     * Handles withdrawing the currently declared blocking minion from blocking.
     *
     * @param game  the game instance, must not be null
     * @param event the cease block event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleCeaseBlock(Game game, CeaseBlockEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleCeaseBlock")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handleCeaseBlock");
        action.ceaseBlock(event.playerId());
        context.leave();
    }

    /**
     * Handles declining to block on behalf of the current defending player.
     *
     * @param game  the game instance, must not be null
     * @param event the decline blocks event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDeclineBlocks(Game game, DeclineBlocksEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDeclineBlocks")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handleDeclineBlocks");
        action.declineBlocks(event.playerId());
        context.leave();
    }

    /**
     * Handles the acting player declaring the active minion action blocked.
     *
     * @param game  the game instance, must not be null
     * @param event the declare blocked event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleDeclareBlocked(Game game, DeclareBlockedEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleDeclareBlocked")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handleDeclareBlocked");
        action.declareBlocked(event.playerId());
        context.leave();
    }

    /**
     * Handles passing action impulse between the acting player and the current
     * blocking player.
     *
     * @param game  the game instance, must not be null
     * @param event the pass action impulse event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handlePassActionImpulse(Game game, PassActionImpulseEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handlePassActionImpulse")
                .argument("event", event)
                .enter();
        ActionView action = requireActiveAction(game, "handlePassActionImpulse");
        action.passImpulse(event.playerId());
        context.leave();
    }

    /**
     * Handles resolving an active minion action that has transitioned into
     * {@link ActionState#RESOLVING}: executes the action's own resolver (on
     * {@link ActionOutcome#SUCCESSFUL} only), runs matching deferred resolution
     * effects from
     * attached {@link ActionEffectView}s in {@link Attributes#INDEX} order, logs
     * combat
     * transition on {@link ActionOutcome#BLOCKED}, moves played cards still in
     * {@link Region#AS_IS_PLAYED} to {@link Region#ASH_HEAP} (leaving
     * {@link Region#IN_PLAY}
     * cards intact), removes action and effect entities safely, clears
     * {@link Attributes#CURRENT_ACTION}, and restores
     * {@link GameWindow#MINION_PHASE_ACTION}
     * when the current window is {@link GameWindow#ACTION_DECLARATION} or
     * {@link GameWindow#REACTION_WINDOW}. Idempotent if the action is absent or not
     * resolving.
     *
     * @param game  the game instance, must not be null
     * @param event the resolve action event, must not be null
     * @throws NullPointerException if {@code game} or {@code event} is null
     */
    public void handleResolveAction(Game game, ResolveActionEvent event) {
        Objects.requireNonNull(game, "Game is null");
        Objects.requireNonNull(event, "Event is null");
        TraceContext context = TraceContext.of(game, "handleResolveAction")
                .argument("event", event)
                .enter();
        Optional<ActionView> optionalAction = game.views()
                .filter(v -> event.actionId().equals(v.id()))
                .filter(ActionView.class::isInstance)
                .map(ActionView.class::cast)
                .findFirst();
        if (optionalAction.isEmpty()) {
            context.leave();
            return;
        }
        ActionView action = optionalAction.get();
        if (action.state() != ActionState.RESOLVING) {
            context.leave();
            return;
        }

        ActionOutcome outcome = action.outcome().orElse(ActionOutcome.FAILED);
        UUID actionId = action.id();
        UUID actingMinionId = action.actingMinionId().orElse(null);
        UUID blockingMinionId = action.blockingMinionId().orElse(null);
        List<ActionEffectView> effects = List.copyOf(action.attachedEffects());
        List<UUID> playedCardIds = new ArrayList<>();
        action.sourceCardId().ifPresent(playedCardIds::add);
        for (ActionEffectView effectView : effects) {
            effectView.optionalId(Attributes.SOURCE_CARD).ifPresent(playedCardIds::add);
        }

        if (outcome == ActionOutcome.SUCCESSFUL) {
            action.optionalDefinition().ifPresent(def -> def.resolveAction(game, action));
        }

        for (ActionEffectView effectView : effects) {
            if (effectView.optionalString(Attributes.GAME_ACTION_ID).filter(s -> !s.isBlank()).isEmpty()) {
                continue;
            }
            for (ActionResolutionEffect resolutionEffect : effectView.definition().resolutionEffects()) {
                if (resolutionEffect.timing().matches(outcome)) {
                    resolutionEffect.effect().accept(game, action, effectView);
                }
            }
        }

        if (outcome == ActionOutcome.BLOCKED) {
            context.info("Action blocked; combat begins between "
                    + actingMinionId
                    + " and "
                    + blockingMinionId);
        }

        for (UUID sourceId : playedCardIds) {
            game.views()
                    .filter(v -> sourceId.equals(v.id()))
                    .findFirst()
                    .ifPresent(card -> movePlayedCardToAshHeap(game, card));
        }

        for (ActionEffectView effectView : effects) {
            UUID effectId = effectView.id();
            if (game.views().anyMatch(v -> effectId.equals(v.id()))) {
                game.removeEntity(effectId);
            }
        }
        if (game.views().anyMatch(v -> actionId.equals(v.id()))) {
            action.set(Attributes.ACTION_STEP, ActionState.RESOLVED);
            game.removeEntity(actionId);
        }

        GameView gameView = game.view();
        if (Optional.of(actionId).equals(gameView.currentActionId())) {
            gameView.clearCurrentAction();
        }
        GameWindow currentWindow = gameView.currentWindow();
        if (currentWindow == GameWindow.ACTION_DECLARATION || currentWindow == GameWindow.REACTION_WINDOW) {
            gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
        }
        context.leave();
    }

    private static ActionView requireActiveAction(Game game, String operation) {
        TraceContext context = TraceContext.of(game, operation);
        return game.view().currentAction()
                .orElseThrow(() -> context.noSuchElement("No active minion action in game").build());
    }

    private static void movePlayedCardToAshHeap(Game game, View card) {
        if (card.type() != EntityType.CARD
                || card.optionalEnum(Attributes.REGION, Region.class, null) != Region.AS_IS_PLAYED) {
            return;
        }
        UUID ownerId = card.optionalId(Attributes.OWNER).orElse(null);
        UUID controllerId = card.optionalId(Attributes.CONTROLLER).orElse(null);
        PlayerView ownerPlayer = resolvePlayerView(game, ownerId);
        PlayerView controllerPlayer = resolvePlayerView(game, controllerId);
        if (ownerPlayer != null) {
            card.set(Attributes.INDEX, ownerPlayer.ashHeap().size());
        }
        card.moveTo(Region.ASH_HEAP);
        if (ownerPlayer != null) {
            ownerPlayer.reconcile();
        }
        if (controllerPlayer != null && !controllerPlayer.id().equals(ownerId)) {
            controllerPlayer.reconcile();
        }
    }
}
