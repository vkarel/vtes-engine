package net.vekn.vtes.views;

import java.util.Map;
import java.util.UUID;
import java.util.function.BiFunction;

import net.vekn.vtes.Game;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.model.Entity;

public final class Views {
    private static final Views instance = new Views();

    private final Map<EntityType, BiFunction<Game, UUID, ? extends View>> viewMappers = Map.of(
            EntityType.GAME, GameView::new,
            EntityType.PLAYER, PlayerView::new,
            EntityType.MINION, MinionView::new,
            EntityType.UNCONTROLLED, UncontrolledView::new,
            EntityType.ACTION, ActionView::new,
            EntityType.CARD, CardView::new,
            EntityType.PERMANENT, PermanentView::new,
            EntityType.GAME_ACTION, GameActionView::new);

    public View get(Game game, UUID entityId) {
        return get(game, game.getEntity(entityId));
    }

    public View get(Game game, Entity entity) {
        return viewMappers.get(entity.type()).apply(game, entity.id());
    }

    public static Views instance() {
        return instance;
    }
}
