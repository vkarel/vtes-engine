package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Internal event queued when an active minion action enters {@code RESOLVING} state
 * to execute outcome-scoped action/effect resolution, card cleanup, and state teardown.
 *
 * @param actionId the resolving {@code Action} entity UUID, must not be null
 */
public record ResolveActionEvent(UUID actionId) implements GameEvent {

    /**
     * Compact constructor validating non-null action identifier.
     */
    public ResolveActionEvent {
        Objects.requireNonNull(actionId, "ActionId is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handleResolveAction(Game, ResolveActionEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleResolveAction(game, this);
    }
}
