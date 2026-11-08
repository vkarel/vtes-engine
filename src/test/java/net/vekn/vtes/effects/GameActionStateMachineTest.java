package net.vekn.vtes.effects;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameActionStateMachineTest {
        private Game game;
        private GameView gameView;
        private PlayerView player1;
        private PlayerView player2;
        private PlayerView player3;
        private MinionView minionP1;
        private MinionView minionP2;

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

                UUID m1Id = UUID.randomUUID();
                Entity m1 = Entity.builder()
                                .id(m1Id)
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, p1.id().toString())
                                .attribute(Attributes.CONTROLLER, p1.id().toString())
                                .attribute(Attributes.CARD_ID, "100001")
                                .attribute(Attributes.REGION, Region.READY.name())
                                .attribute(Attributes.BLOOD, "3")
                                .attribute(Attributes.CAPACITY, "6")
                                .attribute(Attributes.LOCKED, "false")
                                .build();

                UUID m2Id = UUID.randomUUID();
                Entity m2 = Entity.builder()
                                .id(m2Id)
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, p2.id().toString())
                                .attribute(Attributes.CONTROLLER, p2.id().toString())
                                .attribute(Attributes.CARD_ID, "100002")
                                .attribute(Attributes.REGION, Region.READY.name())
                                .attribute(Attributes.BLOOD, "2")
                                .attribute(Attributes.CAPACITY, "5")
                                .attribute(Attributes.LOCKED, "false")
                                .build();

                UUID m3Id = UUID.randomUUID();
                Entity m3 = Entity.builder()
                                .id(m3Id)
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, p3.id().toString())
                                .attribute(Attributes.CONTROLLER, p3.id().toString())
                                .attribute(Attributes.CARD_ID, "100003")
                                .attribute(Attributes.REGION, Region.READY.name())
                                .attribute(Attributes.BLOOD, "4")
                                .attribute(Attributes.CAPACITY, "8")
                                .attribute(Attributes.LOCKED, "false")
                                .build();

                game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(p1)
                                .entity(p2)
                                .entity(p3)
                                .entity(m1)
                                .entity(m2)
                                .entity(m3)
                                .build();

                gameView = game.getView(gameId, GameView.class);
                player1 = game.getView(p1.id(), PlayerView.class);
                player2 = game.getView(p2.id(), PlayerView.class);
                player3 = game.getView(p3.id(), PlayerView.class);
                minionP1 = game.getView(m1Id, MinionView.class);
                minionP2 = game.getView(m2Id, MinionView.class);

                player1.initialize();
                player2.initialize();
                player3.initialize();
                gameView.reconcile();
                player1.reconcile();
                player2.reconcile();
                player3.reconcile();

                player1.set(Attributes.PREY, player2.id());
                player2.set(Attributes.PREY, player3.id());
                player3.set(Attributes.PREY, player1.id());
                gameView.setActivePlayer(player1.id());
                gameView.setWindow(GameWindow.MINION_PHASE_ACTION);
        }

        @Test
        void shouldDriveArgumentStateMachineAndHandleEvents() {
                GameActionDefinition customAction = GameActionDefinitionBuilder.create("directed_assault")
                                .name("Directed Assault")
                                .window(GameWindow.MINION_PHASE_ACTION)
                                .argument(Attributes.TARGET_PLAYER, view -> {})
                                .argument(Attributes.TARGET_MINION, view -> {})
                                .build();

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("directed_assault")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);
                actionView.set(Attributes.ACTING_MINION, minionP1.id());
                actionView.setDefinition(customAction);

                // State machine should be in GATHERING_ARGUMENTS
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(actionView.optionalId(Attributes.ACTING_MINION)).contains(minionP1.id());

                // Current expected argument is targetPlayer
                assertThat(actionView.currentArgumentIndex()).isEqualTo(0);
                assertThat(actionView.currentArgumentName()).contains(Attributes.TARGET_PLAYER);
                assertThat(actionView.remainingArgumentNames()).containsExactly(Attributes.TARGET_PLAYER, Attributes.TARGET_MINION);

                // Providing an unexpected argument name is rejected
                assertThatThrownBy(() -> actionView.handleArgument(
                                ProvideGameActionArgument.builder()
                                                .gameId(game.id())
                                                .playerId(player1.id())
                                                .gameActionId(actionView.id())
                                                .argumentName(Attributes.TARGET_MINION)
                                                .value(minionP2.id().toString())
                                                .build()))
                                .isInstanceOf(IllegalArgumentException.class);

                // Providing null value is rejected
                assertThatThrownBy(() -> actionView.handleArgument(Attributes.TARGET_PLAYER, null))
                                .isInstanceOf(NullPointerException.class);

                // Provide valid player 2
                actionView.handleArgument(
                                ProvideGameActionArgument.builder()
                                                .gameId(game.id())
                                                .playerId(player1.id())
                                                .gameActionId(actionView.id())
                                                .argumentName(Attributes.TARGET_PLAYER)
                                                .value(player2.id().toString())
                                                .build());
                assertThat(actionView.optionalId(Attributes.TARGET_PLAYER)).contains(player2.id());

                // Next expected argument is targetMinion
                assertThat(actionView.currentArgumentIndex()).isEqualTo(1);
                assertThat(actionView.currentArgumentName()).contains(Attributes.TARGET_MINION);

                // Provide valid minionP2
                actionView.handleArgument(
                                ProvideGameActionArgument.builder()
                                                .gameId(game.id())
                                                .playerId(player1.id())
                                                .gameActionId(actionView.id())
                                                .argumentName(Attributes.TARGET_MINION)
                                                .value(minionP2.id().toString())
                                                .build());
                assertThat(actionView.optionalId(Attributes.TARGET_MINION)).contains(minionP2.id());

                // Action is now ready
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
                assertThat(actionView.isReady()).isTrue();
                assertThat(actionView.currentArgument()).isEmpty();
        }

        @Test
        void shouldTransitionDirectlyToReadyWhenActionHasNoArguments() {
                GameActionDefinition noArgAction = GameActionDefinitionBuilder.create("hunt")
                                .name("Hunt")
                                .window(GameWindow.MINION_PHASE_ACTION)
                                .build();
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("hunt")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);
                actionView.set(Attributes.ACTING_MINION, minionP1.id());
                actionView.setDefinition(noArgAction);

                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
                assertThat(actionView.isReady()).isTrue();
                assertThat(actionView.optionalId(Attributes.ACTING_MINION)).contains(minionP1.id());
        }

        @Test
        void shouldRejectArgumentsWhenActionAlreadyReady() {
                GameActionDefinition noArgAction = GameActionDefinitionBuilder.create("hunt")
                                .name("Hunt")
                                .window(GameWindow.MINION_PHASE_ACTION)
                                .build();
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("hunt")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);
                actionView.setDefinition(noArgAction);

                assertThatThrownBy(() -> actionView.handleArgument("extraArg", "someValue"))
                                .isInstanceOf(IllegalStateException.class);
        }
}
