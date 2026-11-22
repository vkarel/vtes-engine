package net.vekn.vtes.views;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameViewTest {
    private Game game;
    private GameView gameView;
    private PlayerView player1;
    private PlayerView player2;
    private PlayerView player3;
    private PlayerView player4;

    @BeforeEach
    void setUp() {
        var views = Views.instance();
        var cards = StandardCards.create();
        var environment = Environment.builder().cards(cards).views(views).build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity p3 = EntityUtils.player("Charlie", gameId);
        Entity p4 = EntityUtils.player("Dave", gameId);

        game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(p3)
                .entity(p4)
                .build();

        gameView = game.getView(gameId, GameView.class);
        player1 = game.getView(p1.id(), PlayerView.class);
        player2 = game.getView(p2.id(), PlayerView.class);
        player3 = game.getView(p3.id(), PlayerView.class);
        player4 = game.getView(p4.id(), PlayerView.class);
    }

    @Test
    void shouldFetchPlayersOnReconcile() {
        assertThat(gameView.players()).isNull();

        gameView.reconcile();

        assertThat(gameView.players())
                .hasSize(4)
                .extracting(PlayerView::id)
                .containsExactlyInAnyOrder(player1.id(), player2.id(), player3.id(), player4.id());
    }

    @Test
    void shouldFindPlayerById() {
        assertThat(gameView.player(player1.id())).isSameAs(player1);
        assertThat(gameView.player(player2.id())).isSameAs(player2);
    }

    @Test
    void shouldThrowWhenRandomOrderCalledBeforeReconcile() {
        assertThatThrownBy(() -> gameView.randomOrder())
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldAssignPredatorAndPreyInCircularOrderAndSetActivePlayer() {
        gameView.reconcile();
        gameView.randomOrder();

        List<PlayerView> orderedPlayers = gameView.players();
        assertThat(orderedPlayers).hasSize(4);

        // Active player is the first player in order
        assertThat(gameView.activePlayerId()).isEqualTo(orderedPlayers.get(0).id());

        int count = orderedPlayers.size();
        for (int i = 0; i < count; i++) {
            PlayerView current = orderedPlayers.get(i);
            PlayerView expectedPredator = orderedPlayers.get((i + 1) % count);
            PlayerView expectedPrey = orderedPlayers.get((i - 1 + count) % count);

            assertThat(current.predatorId()).isEqualTo(expectedPredator.id());
            assertThat(current.preyId()).isEqualTo(expectedPrey.id());
            assertThat(current.predator()).isSameAs(expectedPredator);
            assertThat(current.prey()).isSameAs(expectedPrey);

            // Verify circle consistency: predator's prey is current, prey's predator is
            // current
            assertThat(expectedPredator.preyId()).isEqualTo(current.id());
            assertThat(expectedPrey.predatorId()).isEqualTo(current.id());
        }
    }

    @Test
    void shouldThrowWhenOustPlayerIsNull() {
        assertThatThrownBy(() -> gameView.oustPlayer(null))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldOustPlayerWhenOustedIsNotActivePlayer() {
        gameView.reconcile();
        gameView.randomOrder();

        List<PlayerView> ordered = gameView.players();
        PlayerView p0 = ordered.get(0); // active player
        PlayerView p1 = ordered.get(1); // predator of p0, prey of p2
        PlayerView p2 = ordered.get(2); // ousted player (not active)
        PlayerView p3 = ordered.get(3); // predator of p2, prey of p0

        // P2's predator is P3, prey is P1
        assertThat(p2.predatorId()).isEqualTo(p3.id());
        assertThat(p2.preyId()).isEqualTo(p1.id());
        assertThat(p3.victoryPoints()).isEqualTo(0);

        gameView.oustPlayer(p2);

        // P3's prey should now be P1
        assertThat(p3.preyId()).isEqualTo(p1.id());
        assertThat(p3.prey()).isSameAs(p1);

        // P1's predator should now be P3
        assertThat(p1.predatorId()).isEqualTo(p3.id());
        assertThat(p1.predator()).isSameAs(p3);

        // Active player remains P0 because P2 was not active
        assertThat(gameView.activePlayerId()).isEqualTo(p0.id());

        // P3 (predator) receives 1 victory point
        assertThat(p3.victoryPoints()).isEqualTo(1);
    }

    @Test
    void shouldAdvanceActivePlayerWhenActivePlayerIsOusted() {
        gameView.reconcile();
        gameView.randomOrder();

        List<PlayerView> ordered = gameView.players();
        PlayerView active = ordered.get(0);
        PlayerView activePredator = ordered.get(1);
        PlayerView activePrey = ordered.get(ordered.size() - 1);

        assertThat(gameView.activePlayerId()).isEqualTo(active.id());
        assertThat(activePredator.victoryPoints()).isEqualTo(0);

        gameView.oustPlayer(active);

        // Circle is patched
        assertThat(activePredator.preyId()).isEqualTo(activePrey.id());
        assertThat(activePrey.predatorId()).isEqualTo(activePredator.id());

        // Active player shifts to the ousted player's prey
        assertThat(gameView.activePlayerId()).isEqualTo(activePrey.id());

        // Active player's predator receives 1 VP
        assertThat(activePredator.victoryPoints()).isEqualTo(1);
    }

    @Test
    void shouldAwardBonusVictoryPointWhenHeadToHeadOustOccurs() {
        // Setup a 2-player situation where predator == prey
        player1.set(Attributes.PREDATOR, player2.id());
        player1.set(Attributes.PREY, player2.id());
        player2.set(Attributes.PREDATOR, player1.id());
        player2.set(Attributes.PREY, player1.id());
        player1.set(Attributes.VICTORY_POINTS, 2); // already had 2 VP
        gameView.set(Attributes.ACTIVE_PLAYER, player2.id());

        // Player 2 (active) is ousted by Player 1
        gameView.oustPlayer(player2);

        // When predatorId == preyId, predator gets 1 VP + 1 bonus VP = 2 VP
        assertThat(player1.victoryPoints()).isEqualTo(4);

        // Active player advances to prey (which is Player 1)
        assertThat(gameView.activePlayerId()).isEqualTo(player1.id());
    }

    @Test
    void shouldDefaultToUnlockPhase() {
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
    }

    @Test
    void shouldSetAndRetrievePhase() {
        gameView.setPhase(Phase.MASTER);
        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);

        gameView.setPhase(Phase.MINION);
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);

        assertThatThrownBy(() -> gameView.setPhase(null))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldProgressThroughPlayerTurnPhasesAndAdvanceActivePlayerToPrey() {
        gameView.reconcile();
        gameView.randomOrder();

        PlayerView firstActive = gameView.activePlayer();
        PlayerView secondActive = firstActive.prey();
        PlayerView thirdActive = secondActive.prey();

        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);

        // First player's turn phases: UNLOCK -> MASTER -> MINION -> INFLUENCE ->
        // DISCARD
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);
        assertThat(gameView.activePlayer()).isSameAs(firstActive);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);
        assertThat(gameView.activePlayer()).isSameAs(firstActive);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);
        assertThat(gameView.activePlayer()).isSameAs(firstActive);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.DISCARD);
        assertThat(gameView.activePlayer()).isSameAs(firstActive);

        // Ending DISCARD phase ends the player's turn: pushes EndOfTurnEvent which
        // advances to next turn
        gameView.nextPhase();
        game.handleEvent();
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
        assertThat(gameView.activePlayer()).isSameAs(secondActive);

        // Explicit nextTurn() also advances active player to prey and resets phase to
        // UNLOCK
        gameView.setPhase(Phase.MINION);
        gameView.nextTurn();
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
        assertThat(gameView.activePlayer()).isSameAs(thirdActive);
    }

    @Test
    void shouldResetActivePlayerMasterActionsWhenMasterPhaseEnds() {
        gameView.setActivePlayer(player1.id());
        player1.set(Attributes.MASTER_ACTIONS, 0);
        player2.set(Attributes.MASTER_ACTIONS, 0);

        // Entering MASTER phase from UNLOCK does not reset master actions
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);
        assertThat(player1.masterActions()).isEqualTo(0);
        assertThat(player2.masterActions()).isEqualTo(0);

        // Ending active player's MASTER phase resets active player's master actions to 1
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);
        assertThat(player1.masterActions()).isEqualTo(1);
        assertThat(player2.masterActions()).isEqualTo(0);

        // Transitioning between non-MASTER phases leaves master actions untouched
        player1.set(Attributes.MASTER_ACTIONS, 2);
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);
        assertThat(player1.masterActions()).isEqualTo(2);

        // Ending MASTER phase when player has > 1 unused master actions resets to 1 (does not accumulate)
        gameView.setPhase(Phase.MASTER);
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);
        assertThat(player1.masterActions()).isEqualTo(1);
    }

    @Test
    void shouldThrowEngineInvalidArgumentOnNullArguments() {
        assertThatThrownBy(() -> gameView.player(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.setActivePlayer(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.setWindow(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.newGameAction(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.openCancelWindow(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.closeCancelWindow(null))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }
}
