package net.vekn.vtes.events;

import java.util.UUID;

import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;

/**
 * Static factory class for creating standard {@link GameEvent} instances.
 */
public class Events {
    private Events() {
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
}
