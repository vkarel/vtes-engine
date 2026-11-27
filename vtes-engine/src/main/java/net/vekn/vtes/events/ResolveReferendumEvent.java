package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;

/**
 * Internal event queued when an active referendum enters {@code RESOLVING} state
 * to tally votes/ballots (or finalize cancellation), invoke outcome callbacks,
 * and open {@code POST_REFERENDUM} or conclude cleanup.
 *
 * @param referendumId the resolving {@code Referendum} entity UUID, must not be null
 */
public record ResolveReferendumEvent(UUID referendumId) implements GameEvent {

    /**
     * Compact constructor validating non-null referendum identifier.
     */
    public ResolveReferendumEvent {
        Objects.requireNonNull(referendumId, "ReferendumId is null");
    }

    /**
     * Dispatches this event to {@link GameEventHandler#handleResolveReferendum(Game, ResolveReferendumEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleResolveReferendum(game, this);
    }
}
