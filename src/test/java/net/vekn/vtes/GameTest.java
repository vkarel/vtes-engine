package net.vekn.vtes;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Views;

public class GameTest {

    @Test
    public void testGame() {
        var views = Views.instance();
        var cards = StandardCards.create();
        var environment = new Environment(cards, views);
        var gameEntity = EntityUtils.createTestGame();
        var game = new Game.Builder()
                .environment(environment)
                .id(gameEntity.id())
                .entity(gameEntity)
                .build();

    }
}
