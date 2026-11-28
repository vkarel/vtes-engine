package net.vekn.vtes.views;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;

class GameWindowTest {
    private Game game;
    private GameView gameView;
    private PlayerView player1;
    private PlayerView player2;

    @BeforeEach
    void setUp() {
        var views = Views.instance();
        var cards = StandardCards.create();
        var environment = Environment.builder().cards(cards).views(views).build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .build();

        gameView = game.getView(gameId, GameView.class);
        player1 = game.getView(p1.id(), PlayerView.class);
        player2 = game.getView(p2.id(), PlayerView.class);

        gameView.reconcile();
        gameView.randomOrder();
    }

    @Test
    void shouldDefaultToUnlockPhaseWhenWindowNotSet() {
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.UNLOCK_PHASE);
    }

    @Test
    void shouldSetAndRetrieveGameWindow() {
        gameView.setWindow(GameWindow.MASTER_PHASE);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);

        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);

        gameView.setWindow(GameWindow.REACTION_WINDOW);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);
    }

    @Test
    void shouldProgressPhasesInStandardOrder() {
        gameView.setPhase(Phase.UNLOCK);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.DISCARD);

        UUID initialActive = gameView.activePlayerId();
        gameView.nextPhase(); // From discard phase -> pushes EndOfTurnEvent
        game.handleAllEvents();

        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
        assertThat(gameView.activePlayerId()).isNotEqualTo(initialActive);
    }

    @Test
    void shouldAdvanceTurnToPreyOnNextTurn() {
        PlayerView active = gameView.activePlayer();
        UUID preyId = active.preyId();

        gameView.setPhase(Phase.MINION);
        gameView.nextTurn();

        assertThat(gameView.activePlayerId()).isEqualTo(preyId);
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
    }

    @Test
    void shouldAllowSettingActivePlayerExplicitly() {
        gameView.setActivePlayer(player2.id());
        assertThat(gameView.activePlayerId()).isEqualTo(player2.id());
        assertThat(gameView.activePlayer()).isSameAs(player2);
    }
}
