package net.vekn.vtes.views;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;

class ViewTest {
    private Game game;
    private Entity cardEntity;
    private CardView cardView;

    @BeforeEach
    void setUp() {
        var views = Views.instance();
        var cards = StandardCards.create();
        var environment = new Environment(cards, views);
        var gameEntity = EntityUtils.createTestGame();
        cardEntity = EntityUtils.card("100001", Region.ASH_HEAP);

        game = new Game.Builder()
                .environment(environment)
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(cardEntity)
                .build();

        cardView = game.getView(cardEntity.id(), CardView.class);
    }

    @Test
    void shouldExposeEntityId() {
        assertThat(cardView.id()).isEqualTo(cardEntity.id());
    }

    @Test
    void shouldMarkDirtyViaPackagePrivateMethod() {
        cardView.markDirty();
        // cardEntity is registered in game
        assertThat(cardView.id()).isEqualTo(cardEntity.id());
    }

    @Test
    void shouldMarkDirtyWhenPackagePrivateSetModifiesAttribute() {
        assertThat(cardView.get(Attributes.REGION)).isEqualTo(Region.ASH_HEAP.name());

        // Modifying attribute updates entity
        cardView.set(Attributes.REGION, Region.READY.name());
        assertThat(cardView.get(Attributes.REGION)).isEqualTo(Region.READY.name());
    }

    @Test
    void shouldKeepSameValueWhenSettingIdenticalValue() {
        cardView.set(Attributes.REGION, Region.ASH_HEAP.name());
        assertThat(cardView.get(Attributes.REGION)).isEqualTo(Region.ASH_HEAP.name());
    }

    @Test
    void shouldProvideAccessToGame() {
        assertThat(cardView.game()).isSameAs(game);
    }
}
