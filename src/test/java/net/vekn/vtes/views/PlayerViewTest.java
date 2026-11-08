package net.vekn.vtes.views;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlayerViewTest {
    private Game game;
    private PlayerView playerView;

    @BeforeEach
    void setUp() {
        var environment = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity playerEntity = EntityUtils.player("Alice", gameId);

        game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        playerView = game.getView(playerEntity.id(), PlayerView.class);
    }

    @Test
    void shouldInitializePlayerWithValidDeck() {
        // 200016 = Adrianne (G1 Vampire), 200001 = Aabbt Kindred (G2 Vampire)
        // 100001 = .44 Magnum (Equipment), 100002 = 419 Operation (Action)
        Deck deck = Deck.builder()
                .card("200016", 6)
                .card("200001", 6)
                .card("100001", 3)
                .card("100002", 4)
                .build();

        playerView.initialize(deck);

        assertThat(playerView.pool()).isEqualTo(30);
        assertThat(playerView.victoryPoints()).isEqualTo(0);
        assertThat(playerView.crypt()).hasSize(12);
        assertThat(playerView.library()).hasSize(7);
        assertThat(playerView.hand()).isEmpty();
        assertThat(playerView.ashHeap()).isEmpty();

        assertThat(playerView.crypt())
                .allSatisfy(cardView -> {
                    assertThat(cardView.ownerId()).isEqualTo(playerView.id());
                    assertThat(cardView.controllerId()).isEqualTo(playerView.id());
                    assertThat(cardView.region()).isEqualTo(Region.CRYPT);
                    assertThat(cardView.cardId()).isIn("200016", "200001");
                });

        assertThat(playerView.library())
                .allSatisfy(cardView -> {
                    assertThat(cardView.ownerId()).isEqualTo(playerView.id());
                    assertThat(cardView.controllerId()).isEqualTo(playerView.id());
                    assertThat(cardView.region()).isEqualTo(Region.LIBRARY);
                    assertThat(cardView.cardId()).isIn("100001", "100002");
                });
    }

    @Test
    void shouldRejectInvalidDeckDuringPlayerInitialization() {
        // Only 5 crypt cards (< 12 required)
        Deck invalidDeck = Deck.builder()
                .card("200016", 5)
                .card("100001", 10)
                .build();

        assertThatThrownBy(() -> playerView.initialize(invalidDeck))
                .isInstanceOf(EntityException.class)
                .hasMessageContaining("Invalid deck");

        assertThatThrownBy(() -> playerView.initialize(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Deck is null");
    }
}

