package net.vekn.vtes.effects;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardGameActionsTest {
    private Environment environment;
    private UUID gameId;
    private Entity gameEntity;
    private Entity playerEntity;

    @BeforeEach
    void setUp() {
        environment = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create())
                .build();

        gameId = UUID.randomUUID();
        gameEntity = EntityUtils.createTestGame(gameId);
        playerEntity = EntityUtils.player("Alice", gameId);
    }

    @Test
    void shouldDefineStandardDrawCardAction() {
        GameActionDefinition drawDef = StandardGameActions.drawCard();

        assertThat(drawDef.id()).isEqualTo(StandardGameActions.DRAW_CARD);
        assertThat(drawDef.name()).isEqualTo("Draw Card");
        assertThat(drawDef.type()).isEqualTo(GameActionType.USE);
        assertThat(drawDef.arguments()).isEmpty();

        GameActionDefinitions defs = StandardGameActions.create();
        assertThat(defs.byId(StandardGameActions.DRAW_CARD)).isNotNull();
    }

    @Test
    void shouldExecuteDrawCardActionViaGameActionView() {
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

        GameView gameView = game.view();
        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        assertThat(player.hand()).isEmpty();
        assertThat(player.library()).hasSize(7);

        CardView expectedTopCard = player.library().getFirst();

        ChooseGameAction chooseMsg = ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(player.id())
                .actionId(StandardGameActions.DRAW_CARD)
                .build();

        GameActionView actionView = gameView.newGameAction(chooseMsg);
        actionView.setDefinition(StandardGameActions.drawCard());

        // Action transitions immediately to READY because it is a USE action with 0 arguments
        assertThat(actionView.state()).isEqualTo(GameActionState.READY);
        assertThat(actionView.isReady()).isTrue();

        // Process GameActionFinalizeEvent from queue
        game.handleEvent();

        assertThat(gameView.currentGameAction()).isEmpty();
        assertThatThrownBy(() -> game.getView(actionView.id(), GameActionView.class))
                .isInstanceOf(EntityException.class);
        assertThat(player.hand()).hasSize(1);
        assertThat(player.hand().getFirst().id()).isEqualTo(expectedTopCard.id());
        assertThat(player.hand().getFirst().region()).isEqualTo(Region.HAND);
        assertThat(player.library()).hasSize(6);
    }

    @Test
    void shouldHandleDrawCardWhenLibraryIsEmpty() {
        Game game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        GameView gameView = game.view();
        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
        assertThat(player.library()).isEmpty();

        ChooseGameAction chooseMsg = ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(player.id())
                .actionId(StandardGameActions.DRAW_CARD)
                .build();

        GameActionView actionView = gameView.newGameAction(chooseMsg);
        actionView.setDefinition(StandardGameActions.drawCard());

        game.handleEvent();

        assertThat(gameView.currentGameAction()).isEmpty();
        assertThatThrownBy(() -> game.getView(actionView.id(), GameActionView.class))
                .isInstanceOf(EntityException.class);
        assertThat(player.hand()).isEmpty();
    }
}

