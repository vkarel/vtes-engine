package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;

/**
 * Unified internal event emitted when a minion transitions between game regions (such as leaving
 * {@link Region#READY} for {@link Region#TORPOR}, {@link Region#INCAPACITATED}, or
 * {@link Region#ASH_HEAP} at end of combat), allowing all leaving-ready triggers to inspect
 * {@link #targetRegion()} and {@link #cause()} from one dispatch point.
 *
 * @param minionId     UUID of the transitioning minion entity, must not be null
 * @param targetRegion destination region, must not be null
 * @param cause        attributed cause for leaving the prior region, must not be null
 */
public record ChangeMinionRegionEvent(
        UUID minionId,
        Region targetRegion,
        RegionChangeCause cause) implements GameEvent {

    /**
     * Compact constructor validating non-null event parameters.
     */
    public ChangeMinionRegionEvent {
        Objects.requireNonNull(minionId, "MinionId is null");
        Objects.requireNonNull(targetRegion, "TargetRegion is null");
        Objects.requireNonNull(cause, "Cause is null");
    }

    /**
     * Dispatches this event to
     * {@link GameEventHandler#handleChangeMinionRegion(Game, ChangeMinionRegionEvent)}.
     *
     * @param game    the game instance
     * @param handler the game event handler
     */
    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleChangeMinionRegion(game, this);
    }
}
