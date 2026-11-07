package net.vekn.vtes;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.events.GameEventQueue;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameTest {
    private Game game;
    private Entity gameEntity;
    private Entity cardEntity;

    @BeforeEach
    void setUp() {
        var views = Views.instance();
        var cards = StandardCards.create();
        var environment = new Environment(cards, views);
        gameEntity = EntityUtils.createTestGame();
        cardEntity = EntityUtils.card("100001", Region.ASH_HEAP);

        game = new Game.Builder()
                .environment(environment)
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(cardEntity)
                .build();
    }

    @Test
    void testGameInitialization() {
        assertThat(game.id()).isEqualTo(gameEntity.id());
        assertThat(game.cards()).isNotNull();
        assertThat(game.getEntity(gameEntity.id())).isSameAs(gameEntity);
        assertThat(game.getView(gameEntity.id())).isInstanceOf(GameView.class);
        assertThat(game.getView(cardEntity.id(), CardView.class)).isNotNull();
        assertThat(game.hasDirtyEntities()).isFalse();
        assertThat(game.dirtyEntities()).isEmpty();
        assertThat(game.isDirty(gameEntity.id())).isFalse();
        assertThat(game.isDirty(cardEntity.id())).isFalse();
        assertThat(game.queue()).isNotNull();
        assertThat(game.queue().isEmpty()).isTrue();
    }

    @Test
    void shouldStreamViews() {
        assertThat(game.views())
                .extracting(View::id)
                .containsExactlyInAnyOrder(gameEntity.id(), cardEntity.id());
    }

    @Test
    void shouldMarkDirtyByEntityId() {
        game.markDirty(gameEntity.id());

        assertThat(game.hasDirtyEntities()).isTrue();
        assertThat(game.isDirty(gameEntity.id())).isTrue();
        assertThat(game.isDirty(gameEntity)).isTrue();
        assertThat(game.isDirty(game.getView(gameEntity.id()))).isTrue();
        assertThat(game.isDirty(cardEntity.id())).isFalse();
        assertThat(game.dirtyEntities()).containsExactly(gameEntity.id());
    }

    @Test
    void shouldMarkDirtyByView() {
        View view = game.getView(cardEntity.id());
        game.markDirty(view);

        assertThat(game.isDirty(cardEntity.id())).isTrue();
        assertThat(game.isDirty(view)).isTrue();
        assertThat(game.isDirty(gameEntity.id())).isFalse();
    }

    @Test
    void shouldMarkDirtyByEntity() {
        game.markDirty(cardEntity);

        assertThat(game.isDirty(cardEntity.id())).isTrue();
        assertThat(game.isDirty(cardEntity)).isTrue();
    }

    @Test
    void shouldClearAllDirtyFlags() {
        game.markDirty(gameEntity.id());
        game.markDirty(cardEntity.id());
        assertThat(game.dirtyEntities()).containsExactlyInAnyOrder(gameEntity.id(), cardEntity.id());

        game.clearDirty();

        assertThat(game.hasDirtyEntities()).isFalse();
        assertThat(game.dirtyEntities()).isEmpty();
        assertThat(game.isDirty(gameEntity.id())).isFalse();
        assertThat(game.isDirty(cardEntity.id())).isFalse();
    }

    @Test
    void shouldClearSingleDirtyFlag() {
        game.markDirty(gameEntity.id());
        game.markDirty(cardEntity.id());

        game.clearDirty(gameEntity.id());

        assertThat(game.isDirty(gameEntity.id())).isFalse();
        assertThat(game.isDirty(cardEntity.id())).isTrue();
        assertThat(game.dirtyEntities()).containsExactly(cardEntity.id());
    }

    @Test
    void shouldReturnUnmodifiableDirtyEntitiesSet() {
        game.markDirty(gameEntity.id());
        var dirtySet = game.dirtyEntities();

        assertThatThrownBy(() -> dirtySet.add(UUID.randomUUID()))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void shouldThrowWhenMarkingNonExistentEntityDirty() {
        UUID nonExistentId = UUID.randomUUID();
        assertThatThrownBy(() -> game.markDirty(nonExistentId))
                .isInstanceOf(EntityException.class)
                .hasMessageContaining("Entity not found");
    }

    @Test
    void shouldThrowWhenMarkingNullDirty() {
        assertThatThrownBy(() -> game.markDirty((UUID) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Entity ID is null");

        assertThatThrownBy(() -> game.markDirty((View) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("View is null");

        assertThatThrownBy(() -> game.markDirty((Entity) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("Entity is null");
    }

    @Test
    void shouldConfigureEventsViaQueue() {
        GameEvent event = new GameEvent() {
            @Override
            public void handle(GameEventHandler handler) {
            }
        };
        Game gameWithEvent = new Game.Builder()
                .environment(new Environment(StandardCards.create(), Views.instance()))
                .id(UUID.randomUUID())
                .entity(gameEntity)
                .build();

        gameWithEvent.queue().push(event);

        assertThat(gameWithEvent.queue().size()).isEqualTo(1);
        assertThat(gameWithEvent.queue().poll()).isSameAs(event);
    }
}
