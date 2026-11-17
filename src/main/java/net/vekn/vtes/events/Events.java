package net.vekn.vtes.events;

import java.util.UUID;

public class Events {
    private Events() {
    }

    public static DrawToHandSizeEvent drawToHandsize(UUID playerId) {
        return new DrawToHandSizeEvent(playerId);
    }

    public static GameInitEvent gameInit() {
        return new GameInitEvent();
    }

    public static GameActionArgumentEvent gameActionArgument(UUID gameActionId, String argumentName, String value) {
        return new GameActionArgumentEvent(gameActionId, argumentName, value);
    }

    public static GameActionFinalizeEvent gameActionFinalize(UUID gameActionId) {
        return new GameActionFinalizeEvent(gameActionId);
    }

    public static PassCancelPriorityEvent passCancelPriority(UUID playerId) {
        return new PassCancelPriorityEvent(playerId);
    }
}
