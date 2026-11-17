package net.vekn.vtes.views;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.DrawToHandSizeEvent;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PlayerViewTest {
    private Environment environment;
    private UUID gameId;
    private Entity gameEntity;
    private Entity playerEntity;

    @BeforeEach
    void setUp() {
        environment = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        gameId = UUID.randomUUID();
        gameEntity = EntityUtils.createTestGame(gameId);
        playerEntity = EntityUtils.player("Alice", gameId);
    }

    @Test
    void shouldInitializePlayerWithValidDeckViaGameBuilder() {
        // 200016 = Adrianne (G1 Vampire), 200001 = Aabbt Kindred (G2 Vampire)
        // 100001 = .44 Magnum (Equipment), 100002 = 419 Operation (Action)
        Deck deck = Deck.builder()
                .card("200016", 6)
                .card("200001", 6)
                .card("100001", 3)
                .card("100002", 4)
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .playerDeck(playerEntity.id(), deck)
                .build();

        PlayerView playerView = game.getView(playerEntity.id(), PlayerView.class);
        game.queue().push(Events.gameInit());
        game.handleEvent();

        assertThat(playerView.pool()).isEqualTo(Constants.STARTING_POOL);
        assertThat(playerView.handSize()).isEqualTo(Constants.HAND_SIZE);
        assertThat(playerView.masterActions()).isEqualTo(1);
        assertThat(playerView.victoryPoints()).isEqualTo(0);
        assertThat(playerView.crypt()).hasSize(8);
        assertThat(playerView.uncontrolled()).hasSize(4);
        assertThat(playerView.library()).hasSize(7);
        assertThat(playerView.hand()).isEmpty();
        assertThat(playerView.ashHeap()).isEmpty();
        assertThat(game.queue().size()).isEqualTo(1);
        GameEvent queuedEvent = game.queue().poll();
        assertThat(queuedEvent).isInstanceOf(DrawToHandSizeEvent.class);
        assertThat(((DrawToHandSizeEvent) queuedEvent).playerId()).isEqualTo(playerView.id());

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
    void shouldRejectInvalidDeckInGameBuilder() {
        // Only 5 crypt cards (< 12 required)
        Deck invalidDeck = Deck.builder()
                .card("200016", 5)
                .card("100001", 10)
                .build();

        Game.Builder builder = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity);

        assertThatThrownBy(() -> builder.playerDeck(playerEntity.id(), invalidDeck))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid deck for player " + playerEntity.id());

        assertThatThrownBy(() -> builder.playerDeck(playerEntity.id(), null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Deck is null");

        assertThatThrownBy(() -> builder.playerDeck(null, invalidDeck))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Player ID is null");
    }

    @Test
    void shouldDrawCardFromLibraryIntoHand() {
        Deck deck = Deck.builder()
                .card("200016", 6)
                .card("200001", 6)
                .card("100001", 3)
                .card("100002", 4)
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .playerDeck(playerEntity.id(), deck)
                .build();

        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        assertThat(player.hand()).isEmpty();
        assertThat(player.library()).hasSize(7);

        CardView expectedFirstCard = player.library().getFirst();
        var drawnCardOpt = player.drawCard();

        assertThat(drawnCardOpt).isPresent();
        CardView drawnCard = drawnCardOpt.get();
        assertThat(drawnCard.id()).isEqualTo(expectedFirstCard.id());
        assertThat(drawnCard.region()).isEqualTo(Region.HAND);
        assertThat(drawnCard.index()).isEqualTo(0);

        assertThat(player.hand()).hasSize(1);
        assertThat(player.hand().getFirst().id()).isEqualTo(drawnCard.id());
        assertThat(player.library()).hasSize(6);

        // Draw a second card
        CardView expectedSecondCard = player.library().getFirst();
        var secondDrawnOpt = player.drawCard();

        assertThat(secondDrawnOpt).isPresent();
        CardView secondDrawn = secondDrawnOpt.get();
        assertThat(secondDrawn.id()).isEqualTo(expectedSecondCard.id());
        assertThat(secondDrawn.region()).isEqualTo(Region.HAND);
        assertThat(secondDrawn.index()).isEqualTo(1);

        assertThat(player.hand()).hasSize(2);
        assertThat(player.library()).hasSize(5);
    }

    @Test
    void shouldReturnEmptyOptionalWhenDrawingFromEmptyLibrary() {
        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        assertThat(player.library()).isEmpty();
        assertThat(player.hand()).isEmpty();

        var drawnOpt = player.drawCard();
        assertThat(drawnOpt).isEmpty();
        assertThat(player.hand()).isEmpty();
    }

    @Test
    void shouldDrawCryptCardIntoUncontrolledRegion() {
        Deck deck = Deck.builder()
                .card("200016", 6)
                .card("200001", 6)
                .card("100001", 3)
                .card("100002", 4)
                .build();

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .playerDeck(playerEntity.id(), deck)
                .build();

        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        assertThat(player.crypt()).hasSize(12);
        assertThat(player.uncontrolled()).isEmpty();

        CardView expectedFirstCard = player.crypt().getFirst();
        var drawnCryptOpt = player.drawCryptCard();

        assertThat(drawnCryptOpt).isPresent();
        CardView drawnCard = drawnCryptOpt.get();
        assertThat(drawnCard.id()).isEqualTo(expectedFirstCard.id());
        assertThat(drawnCard.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(drawnCard.index()).isEqualTo(0);

        assertThat(player.crypt()).hasSize(11);
        assertThat(player.uncontrolled()).hasSize(1);
        assertThat(player.uncontrolled().getFirst().id()).isEqualTo(drawnCard.id());

        // Draw a second crypt card using drawCrypt() alias
        CardView expectedSecondCard = player.crypt().getFirst();
        var secondDrawnOpt = player.drawCrypt();

        assertThat(secondDrawnOpt).isPresent();
        CardView secondDrawn = secondDrawnOpt.get();
        assertThat(secondDrawn.id()).isEqualTo(expectedSecondCard.id());
        assertThat(secondDrawn.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(secondDrawn.index()).isEqualTo(1);

        assertThat(player.crypt()).hasSize(10);
        assertThat(player.uncontrolled()).hasSize(2);
        assertThat(player.uncontrolled().get(1).id()).isEqualTo(secondDrawn.id());
    }

    @Test
    void shouldReturnEmptyOptionalWhenDrawingFromEmptyCrypt() {
        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        assertThat(player.crypt()).isEmpty();
        assertThat(player.uncontrolled()).isEmpty();

        var drawnOpt = player.drawCryptCard();
        assertThat(drawnOpt).isEmpty();
        assertThat(player.uncontrolled()).isEmpty();
    }
}

