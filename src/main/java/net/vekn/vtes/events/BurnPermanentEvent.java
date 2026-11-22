package net.vekn.vtes.events;

import java.util.Objects;
import java.util.UUID;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.Region;

/**
 * Event requesting an in-play or contested permanent to go through the full burn process
 * asynchronously, burning all attached cards first before moving the permanent to {@code targetRegion}.
 *
 * @param permanentId  the UUID of the permanent entity to burn, must not be null
 * @param targetRegion the destination region after burning (typically {@link Region#ASH_HEAP}
 *                     or {@link Region#REMOVED}), must not be null
 */
public record BurnPermanentEvent(UUID permanentId, Region targetRegion) implements GameEvent {

    /**
     * Constructs a new burn permanent event, validating non-null parameters.
     */
    public BurnPermanentEvent {
        Objects.requireNonNull(permanentId, "PermanentId is null");
        Objects.requireNonNull(targetRegion, "TargetRegion is null");
    }

    /**
     * Constructs a new burn permanent event defaulting the destination region to {@link Region#ASH_HEAP}.
     *
     * @param permanentId the UUID of the permanent entity to burn, must not be null
     */
    public BurnPermanentEvent(UUID permanentId) {
        this(permanentId, Region.ASH_HEAP);
    }

    @Override
    public void handle(Game game, GameEventHandler handler) {
        handler.handleBurnPermanent(game, this);
    }
}
