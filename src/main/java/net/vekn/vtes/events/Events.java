package net.vekn.vtes.events;

import java.util.UUID;

import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.VoteSide;

/**
 * Static factory class for creating standard {@link GameEvent} instances.
 */
public class Events {
    private Events() {
    }

    /**
     * Creates a new internal event requesting asynchronous state-based checks
     * (player ousting and active minion action participant validation).
     *
     * @return a new {@link CheckGameStateEvent}
     */
    public static CheckGameStateEvent checkGameState() {
        return new CheckGameStateEvent();
    }

    /**
     * Creates a new event requesting a player to draw cards up to their hand size.
     *
     * @param playerId the UUID of the player
     * @return a new {@link DrawToHandSizeEvent}
     */
    public static DrawToHandSizeEvent drawToHandsize(UUID playerId) {
        return new DrawToHandSizeEvent(playerId);
    }

    /**
     * Creates a new game initialization event.
     *
     * @return a new {@link GameInitEvent}
     */
    public static GameInitEvent gameInit() {
        return new GameInitEvent();
    }

    /**
     * Creates a new game action argument assignment event.
     *
     * @param gameActionId the UUID of the game action
     * @param argumentName the name of the argument
     * @param value the serialized value of the argument
     * @return a new {@link GameActionArgumentEvent}
     */
    public static GameActionArgumentEvent gameActionArgument(UUID gameActionId, String argumentName, String value) {
        return new GameActionArgumentEvent(gameActionId, argumentName, value);
    }

    /**
     * Creates a new game action finalization event for evaluating and cleaning up an action.
     *
     * @param gameActionId the UUID of the game action to finalize
     * @return a new {@link GameActionFinalizeEvent}
     */
    public static GameActionFinalizeEvent gameActionFinalize(UUID gameActionId) {
        return new GameActionFinalizeEvent(gameActionId);
    }

    /**
     * Creates a new event for passing cancel priority by a player.
     *
     * @param playerId the UUID of the player passing cancel priority
     * @return a new {@link PassCancelPriorityEvent}
     */
    public static PassCancelPriorityEvent passCancelPriority(UUID playerId) {
        return new PassCancelPriorityEvent(playerId);
    }

    /**
     * Creates a new event for advancing to the next phase in the standard turn order.
     *
     * @return a new {@link SwitchPhaseEvent}
     */
    public static SwitchPhaseEvent switchPhase() {
        return new SwitchPhaseEvent();
    }

    /**
     * Creates a new event for switching to the specified turn phase.
     *
     * @param phase the target turn phase, or {@code null} to advance to the next phase
     * @return a new {@link SwitchPhaseEvent}
     */
    public static SwitchPhaseEvent switchPhase(Phase phase) {
        return new SwitchPhaseEvent(phase);
    }

    /**
     * Creates a new event representing the end of a player's turn.
     *
     * @param playerId the UUID of the player whose turn is ending, must not be null
     * @return a new {@link EndOfTurnEvent}
     */
    public static EndOfTurnEvent endOfTurn(UUID playerId) {
        return new EndOfTurnEvent(playerId);
    }

    /**
     * Creates a new event to asynchronously burn a permanent and its attached cards into {@link Region#ASH_HEAP}.
     *
     * @param permanentId the UUID of the permanent to burn, must not be null
     * @return a new {@link BurnPermanentEvent}
     */
    public static BurnPermanentEvent burnPermanent(UUID permanentId) {
        return new BurnPermanentEvent(permanentId, Region.ASH_HEAP);
    }

    /**
     * Creates a new event to asynchronously burn a permanent and its attached cards into {@code targetRegion}.
     *
     * @param permanentId  the UUID of the permanent to burn, must not be null
     * @param targetRegion the destination region after burning, must not be null
     * @return a new {@link BurnPermanentEvent}
     */
    public static BurnPermanentEvent burnPermanent(UUID permanentId, Region targetRegion) {
        return new BurnPermanentEvent(permanentId, targetRegion);
    }

    /**
     * Creates a new event to declare {@code minionId} as blocking the active minion action
     * on behalf of {@code playerId}.
     *
     * @param playerId the defending Methuselah player UUID, must not be null
     * @param minionId the blocking minion UUID, must not be null
     * @return a new {@link DeclareBlockEvent}
     */
    public static DeclareBlockEvent declareBlock(UUID playerId, UUID minionId) {
        return new DeclareBlockEvent(playerId, minionId);
    }

    /**
     * Creates a new event to withdraw the currently blocking minion from the block attempt.
     *
     * @param playerId the current blocking Methuselah player UUID, must not be null
     * @return a new {@link CeaseBlockEvent}
     */
    public static CeaseBlockEvent ceaseBlock(UUID playerId) {
        return new CeaseBlockEvent(playerId);
    }

    /**
     * Creates a new event for the current defending player to decline blocking the active action.
     *
     * @param playerId the defending Methuselah player UUID, must not be null
     * @return a new {@link DeclineBlocksEvent}
     */
    public static DeclineBlocksEvent declineBlocks(UUID playerId) {
        return new DeclineBlocksEvent(playerId);
    }

    /**
     * Creates a new event for the acting player to declare the active action blocked.
     *
     * @param playerId the acting Methuselah player UUID, must not be null
     * @return a new {@link DeclareBlockedEvent}
     */
    public static DeclareBlockedEvent declareBlocked(UUID playerId) {
        return new DeclareBlockedEvent(playerId);
    }

    /**
     * Creates a new event for {@code playerId} to pass action impulse in the current step.
     *
     * @param playerId the Methuselah player UUID passing impulse, must not be null
     * @return a new {@link PassActionImpulseEvent}
     */
    public static PassActionImpulseEvent passActionImpulse(UUID playerId) {
        return new PassActionImpulseEvent(playerId);
    }

    /**
     * Creates a new internal event to resolve an active minion action in {@code RESOLVING} state.
     *
     * @param actionId the resolving action entity UUID, must not be null
     * @return a new {@link ResolveActionEvent}
     */
    public static ResolveActionEvent resolveAction(UUID actionId) {
        return new ResolveActionEvent(actionId);
    }

    /**
     * Creates a new internal event to resolve an active referendum in {@code RESOLVING} state.
     *
     * @param referendumId the resolving referendum entity UUID, must not be null
     * @return a new {@link ResolveReferendumEvent}
     */
    public static ResolveReferendumEvent resolveReferendum(UUID referendumId) {
        return new ResolveReferendumEvent(referendumId);
    }

    /**
     * Creates a new event to cast referendum votes during {@code POLLING}.
     *
     * @param playerId the Methuselah casting votes, must not be null
     * @param sourceId the minion or player UUID supplying votes, or {@code null} when {@code burnEdge} is {@code true}
     * @param side     the vote side, must not be null
     * @param amount   number of votes to cast
     * @param burnEdge {@code true} to burn The Edge for 1 vote
     * @return a new {@link CastVotesEvent}
     */
    public static CastVotesEvent castVotes(
            UUID playerId, UUID sourceId, VoteSide side, int amount, boolean burnEdge) {
        return new CastVotesEvent(playerId, sourceId, side, amount, burnEdge);
    }

    /**
     * Creates a new event to cast 1 Priscus sub-referendum ballot during {@code POLLING}.
     *
     * @param playerId the Methuselah casting the ballot, must not be null
     * @param minionId the controlled Priscus minion UUID, must not be null
     * @param side     the ballot side, must not be null
     * @return a new {@link CastBallotEvent}
     */
    public static CastBallotEvent castBallot(UUID playerId, UUID minionId, VoteSide side) {
        return new CastBallotEvent(playerId, minionId, side);
    }

    /**
     * Creates a new event for {@code playerId} to pass referendum impulse in the current referendum step.
     *
     * @param playerId the Methuselah passing referendum impulse, must not be null
     * @return a new {@link PassReferendumImpulseEvent}
     */
    public static PassReferendumImpulseEvent passReferendumImpulse(UUID playerId) {
        return new PassReferendumImpulseEvent(playerId);
    }
}
