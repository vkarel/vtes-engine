package net.vekn.vtes.events;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.TraceContext;
import net.vekn.vtes.messages.ChooseGameAction;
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
     * Prepends a {@link DrawToHandSizeEvent} for {@code playerId} to the front of the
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
     * by selecting and directly initiating a usable draw {@link GameActionDefinition}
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
     * Handles burning a permanent asynchronously. Detaches stale attachments and any host view, revokes
     * provided game actions, resets transient in-play attributes ({@link Attributes#LOCKED},
     * {@link Attributes#BLOOD}, {@link Attributes#CONTROLLER} -&gt; {@link Attributes#OWNER},
     * {@link Attributes#CONTESTED}), moves the permanent to {@link BurnPermanentEvent#targetRegion()}, and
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
     * @param game the game instance
     * @param event the game action argument event
     */
    public void handleGameActionArgument(Game game, GameActionArgumentEvent event) {
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        actionView.handleArgument(event.argumentName(), event.value());
    }

    /**
     * Handles finalizing a game action. If the action is in the {@link GameActionState#READY} state,
     * evaluates its definition and transitions it to {@link GameActionState#RESOLVED}.
     * If the action is {@link GameActionState#CANCELLED} and its subject is a card in
     * {@link Region#AS_IS_PLAYED}, moves that card to {@link Region#ASH_HEAP}.
     * Cleans up the action from the game stack and entity repository in all cases; when the
     * last action leaves the stack, pushes {@link DrawToHandSizeEvent} for players below hand size
     * (prioritizing the finalized action's controller), otherwise closes any restored
     * {@link GameActionState#CANCELLED} parent action window so it also finalizes.
     *
     * @param game the game instance
     * @param event the game action finalize event
     */
    public void handleGameActionFinalize(Game game, GameActionFinalizeEvent event) {
        GameActionView actionView = game.getView(event.gameActionId(), GameActionView.class);
        UUID controllerId = actionView.controllerId();
        View controllerView = actionView.controller();
        if (actionView.state() == GameActionState.READY) {
            actionView.definition().evaluate(game, actionView);
            actionView.setState(GameActionState.RESOLVED);
        } else if (actionView.state() == GameActionState.CANCELLED) {
            actionView.subject()
                    .filter(subject -> subject.type() == EntityType.CARD
                            && subject.optionalEnum(Attributes.REGION, Region.class, null) == Region.AS_IS_PLAYED)
                    .ifPresent(card -> {
                        card.moveTo(Region.ASH_HEAP);
                        if (card.optionalId(Attributes.CONTROLLER).isPresent()) {
                            card.controller().reconcile();
                        }
                    });
        }
        boolean stackEmpty = game.removeGameAction(actionView);
        if (stackEmpty) {
            enqueueDrawsAfterStackDrain(game, controllerId, controllerView);
        } else {
            game.view().currentGameAction()
                    .filter(parent -> parent.state() == GameActionState.CANCELLED)
                    .ifPresent(game.view()::closeCancelWindow);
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
     * Handles advancing cancel priority when a player passes their opportunity to play a cancel reaction.
     *
     * @param game the game instance
     * @param event the pass cancel priority event
     * @throws IllegalStateException if the game is not currently in a cancel window or if the player does not have priority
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
     * Handles initializing a game by shuffling libraries and crypts, setting starting pool,
     * initial hand size, victory points, master actions, drawing initial uncontrolled crypt cards,
     * and queuing initial draws.
     *
     * @param game the game instance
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
     * Handles switching the game turn phase. If a target phase is specified, switches to that phase;
     * otherwise advances the game to the next phase in the standard turn order.
     *
     * @param game the game instance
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
     * @param game the game instance
     * @param event the end of turn event
     */
    public void handleEndOfTurn(Game game, EndOfTurnEvent event) {
        game.view().nextTurn();
    }
}
