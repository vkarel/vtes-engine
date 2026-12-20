package net.vekn.vtes.views;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.model.Entity;

import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;

/**
 * Factory and registry mapping {@link EntityType} instances to their corresponding
 * concrete {@link View} constructors.
 */
public final class Views {
    private static final Views instance = new Views();

    private Views() {
    }

    private final Map<EntityType, BiFunction<Game, UUID, ? extends View>> viewMappers = Map.ofEntries(
            Map.entry(EntityType.GAME, GameView::new),
            Map.entry(EntityType.PLAYER, PlayerView::new),
            Map.entry(EntityType.MINION, MinionView::new),
            Map.entry(EntityType.UNCONTROLLED, UncontrolledView::new),
            Map.entry(EntityType.ACTION, ActionView::new),
            Map.entry(EntityType.ACTION_EFFECT, ActionEffectView::new),
            Map.entry(EntityType.REFERENDUM, ReferendumView::new),
            Map.entry(EntityType.COMBAT, CombatView::new),
            Map.entry(EntityType.COMBAT_EFFECT, CombatEffectView::new),
            Map.entry(EntityType.CARD, CardView::new),
            Map.entry(EntityType.PERMANENT, PermanentView::new),
            Map.entry(EntityType.GAME_ACTION, GameActionView::new),
            Map.entry(EntityType.ACTION_LOG, ActionLogView::new));

    /**
     * Resolves the entity by its identifier in the game and returns its corresponding view.
     *
     * @param game     the game instance
     * @param entityId the UUID of the entity
     * @return the constructed view
     */
    public View get(Game game, UUID entityId) {
        return get(game, game.getEntity(entityId));
    }

    /**
     * Constructs and returns the corresponding view for the given entity based on its {@link EntityType}.
     *
     * @param game   the game instance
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
