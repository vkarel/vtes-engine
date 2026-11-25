package net.vekn.vtes.views;

import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.model.Entity;

/**
 * Factory and registry mapping {@link EntityType} instances to their corresponding
 * concrete {@link View} constructors.
 */
public final class Views {
    private static final Views instance = new Views();

    private Views() {
    }

    private final Map<EntityType, BiFunction<Game, UUID, ? extends View>> viewMappers = Map.of(
            EntityType.GAME, GameView::new,
            EntityType.PLAYER, PlayerView::new,
            EntityType.MINION, MinionView::new,
            EntityType.UNCONTROLLED, UncontrolledView::new,
            EntityType.ACTION, ActionView::new,
            EntityType.ACTION_EFFECT, ActionEffectView::new,
            EntityType.REFERENDUM, ReferendumView::new,
            EntityType.CARD, CardView::new,
            EntityType.PERMANENT, PermanentView::new,
            EntityType.GAME_ACTION, GameActionView::new);

    /**
     * Resolves the entity by its identifier in the game and returns its corresponding view.
     *
     * @param game the game instance
     * @param entityId the UUID of the entity
     * @return the constructed view
     */
    public View get(Game game, UUID entityId) {
        return get(game, game.getEntity(entityId));
    }

    /**
     * Constructs and returns the corresponding view for the given entity based on its {@link EntityType}.
     *
     * @param game the game instance
     * @param entity the entity to construct a view for
     * @return the constructed view
     */
    public View get(Game game, Entity entity) {
        return viewMappers.get(entity.type()).apply(game, entity.id());
    }

    /**
     * Returns the singleton instance of the views registry.
     *
     * @return the views registry instance
     */
    public static Views instance() {
        return instance;
    }
}
