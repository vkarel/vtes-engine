package net.vekn.vtes.views;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.DrawToHandSizeEvent;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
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
                .playerDeck(playerEntity.id(), deck, (d, c) -> true)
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
                .playerDeck(playerEntity.id(), deck, (d, c) -> true)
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
                .playerDeck(playerEntity.id(), deck, (d, c) -> true)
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

    @Test
    void shouldComputeDynamicHandSizeIncludingAttributeEffects() {
        Entity bonusCardEntity = EntityUtils.card("100001", Region.IN_PLAY, playerEntity.id());
        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(bonusCardEntity)
                .build();

        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        player.set(Attributes.HAND_SIZE, Constants.HAND_SIZE);
        assertThat(player.handSize()).isEqualTo(7);

        player.addAttributeEffect(NumericAttributeEffect.delta(Attributes.HAND_SIZE, 2, "+2 hand size direct"));
        assertThat(player.handSize()).isEqualTo(9);

        CardView bonusCard = game.getView(bonusCardEntity.id(), CardView.class);
        bonusCard.addAttributeEffect(NumericAttributeEffect.delta(Attributes.HAND_SIZE, 4, "+4 hand size attached"));
        player.attachView(bonusCard);
        assertThat(player.handSize()).isEqualTo(13);

        bonusCard.moveTo(Region.ASH_HEAP);
        assertThat(player.handSize()).isEqualTo(9);
    }

    @Test
    void shouldDiscardCardToAshHeapAndCompactRemainingHandIndices() {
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
                .playerDeck(playerEntity.id(), deck, (d, c) -> true)
                .build();

        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        CardView c0 = player.drawCard().orElseThrow();
        CardView c1 = player.drawCard().orElseThrow();
        CardView c2 = player.drawCard().orElseThrow();

        // Discard middle card by CardView -> ash heap index 0, remaining hand re-indexed 0..1
        CardView discarded1 = player.discardCard(c1);
        assertThat(discarded1).isSameAs(c1);
        assertThat(c1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(c1.index()).isZero();
        assertThat(player.ashHeap()).containsExactly(c1);
        assertThat(player.hand()).containsExactly(c0, c2);
        assertThat(c0.index()).isZero();
        assertThat(c2.index()).isEqualTo(1);

        // Subsequent draw uses compacted next hand index 2 without collision
        CardView c3 = player.drawCard().orElseThrow();
        assertThat(c3.index()).isEqualTo(2);
        assertThat(player.hand()).containsExactly(c0, c2, c3);

        // Discard first card by UUID -> ash heap index 1, remaining hand re-indexed 0..1
        CardView discarded2 = player.discardCard(c0.id());
        assertThat(discarded2).isSameAs(c0);
        assertThat(c0.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(c0.index()).isEqualTo(1);
        assertThat(player.ashHeap()).containsExactly(c1, c0);
        assertThat(player.hand()).containsExactly(c2, c3);
        assertThat(c2.index()).isZero();
        assertThat(c3.index()).isEqualTo(1);
    }

    @Test
    void shouldRejectInvalidDiscardCardRequests() {
        Entity otherPlayerEntity = EntityUtils.player("Bob", gameId);
        Entity otherHandCard = EntityUtils.card("100001", Region.HAND, otherPlayerEntity.id());
        Entity libraryCard = EntityUtils.card("100001", Region.LIBRARY, playerEntity.id());
        Entity ashHeapCard = EntityUtils.card("100002", Region.ASH_HEAP, playerEntity.id());

        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(otherPlayerEntity)
                .entity(otherHandCard)
                .entity(libraryCard)
                .entity(ashHeapCard)
                .build();

        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        CardView opponentsCard = game.getView(otherHandCard.id(), CardView.class);
        CardView inLibrary = game.getView(libraryCard.id(), CardView.class);
        CardView inAshHeap = game.getView(ashHeapCard.id(), CardView.class);

        assertThatThrownBy(() -> player.discardCard((UUID) null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("CardId is null");
        assertThatThrownBy(() -> player.discardCard((CardView) null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Card is null");
        assertThatThrownBy(() -> player.discardCard(UUID.randomUUID()))
                .isInstanceOf(EngineNoSuchElementException.class);
        assertThatThrownBy(() -> player.discardCard(player.id()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Cannot cast");
        assertThatThrownBy(() -> player.discardCard(opponentsCard))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not controlled by player");
        assertThatThrownBy(() -> player.discardCard(inLibrary))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("must be in HAND");
        assertThatThrownBy(() -> player.discardCard(inAshHeap))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("must be in HAND");
        assertThat(player.ashHeap()).containsExactly(inAshHeap);
        assertThat(opponentsCard.region()).isEqualTo(Region.HAND);
        assertThat(inLibrary.region()).isEqualTo(Region.LIBRARY);
    }
}

