package net.vekn.vtes.events;

import java.util.UUID;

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
}
