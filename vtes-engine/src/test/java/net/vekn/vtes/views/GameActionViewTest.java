package net.vekn.vtes.views;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.GameActionDefinitionsRepository;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameActionFinalizeEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.Conversions;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameActionViewTest {
        private Environment environment;
        private Game game;
        private GameView gameView;
        private PlayerView player1;
        private PlayerView player2;
        private PlayerView player3;
        private MinionView minionP1;
        private MinionView minionP2;
        private Entity gameEntity;
        private Entity p1;
        private Entity p2;
        private Entity p3;
        private Entity m1;
        private Entity m2;
        private Entity m3;

        private Game createTestGame(GameActionDefinition... definitions) {
                this.environment = Environment.builder()
                                .cards(StandardCards.create())
                                .views(Views.instance())
                                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(definitions)))
                                .build();

                Game created = new Game.Builder()
                                .environment(this.environment)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(p1)
                                .entity(p2)
                                .entity(p3)
                                .entity(m1)
                                .entity(m2)
                                .entity(m3)
                                .build();

                GameView createdView = created.getView(gameEntity.id(), GameView.class);
                PlayerView cp1 = created.getView(p1.id(), PlayerView.class);
                PlayerView cp2 = created.getView(p2.id(), PlayerView.class);
                PlayerView cp3 = created.getView(p3.id(), PlayerView.class);

                created.queue().push(Events.gameInit());
                created.handleEvent();

                cp1.set(Attributes.PREY, cp2.id());
                cp2.set(Attributes.PREY, cp3.id());
                cp3.set(Attributes.PREY, cp1.id());
                cp1.set(Attributes.PREDATOR, cp3.id());
                cp2.set(Attributes.PREDATOR, cp1.id());
                cp3.set(Attributes.PREDATOR, cp2.id());
                createdView.setActivePlayer(cp1.id());
                createdView.setWindow(GameWindow.MINION_PHASE_ACTION);

                while (created.queue().size() > 0) {
                        created.queue().poll();
                }
                return created;
        }

        @BeforeEach
        void setUp() {
                UUID gameId = UUID.randomUUID();
                gameEntity = EntityUtils.createTestGame(gameId);
                p1 = EntityUtils.player("Alice", gameId);
                p2 = EntityUtils.player("Bob", gameId);
                p3 = EntityUtils.player("Charlie", gameId);

                UUID m1Id = UUID.randomUUID();
                m1 = Entity.builder()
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
                m2 = Entity.builder()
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
                m3 = Entity.builder()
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

                game = createTestGame(
                                GameActionDefinitionBuilder.create("directed_assault")
                                                .name("Directed Assault")
                                                .window(GameWindow.MINION_PHASE_ACTION)
                                                .argument(Attributes.TARGET_PLAYER, view -> {
                                                })
                                                .argument(Attributes.TARGET_MINION, view -> {
                                                })
                                                .build(),
                                GameActionDefinitionBuilder.create("hunt")
                                                .name("Hunt")
                                                .use()
                                                .window(GameWindow.MINION_PHASE_ACTION)
                                                .build(),
                                GameActionDefinitionBuilder.create("validated_action")
                                                .name("Validated Action")
                                                .use()
                                                .argumentValidator(Attributes.AMOUNT,
                                                                val -> Conversions.optionalInteger(val)
                                                                                .filter(n -> n > 0).isPresent())
                                                .build(),
                                GameActionDefinitionBuilder.create("bleed_action")
                                                .name("Bleed")
                                                .action()
                                                .window(GameWindow.MINION_PHASE_ACTION)
                                                .build(),
                                GameActionDefinitionBuilder.create("use_equipment")
                                                .name("Use Equipment")
                                                .use()
                                                .window(GameWindow.MINION_PHASE_ACTION)
                                                .argument(Attributes.TARGET_MINION, view -> {
                                                })
                                                .build(),
                                GameActionDefinitionBuilder.create("main_action")
                                                .name("Main Action")
                                                .action()
                                                .window(GameWindow.MINION_PHASE_ACTION)
                                                .build(),
                                GameActionDefinitionBuilder.create("direct_intervention")
                                                .name("Direct Intervention")
                                                .event()
                                                .window(GameWindow.CANCEL_WINDOW)
                                                .build(),
                                GameActionDefinitionBuilder.create("action_a")
                                                .action()
                                                .window(GameWindow.MINION_PHASE_ACTION)
                                                .build(),
                                GameActionDefinitionBuilder.create("cancel_b")
                                                .event()
                                                .window(GameWindow.CANCEL_WINDOW)
                                                .build());

                gameView = game.getView(gameId, GameView.class);
                player1 = game.getView(p1.id(), PlayerView.class);
                player2 = game.getView(p2.id(), PlayerView.class);
                player3 = game.getView(p3.id(), PlayerView.class);
                minionP1 = game.getView(m1Id, MinionView.class);
                minionP2 = game.getView(m2Id, MinionView.class);
                gameView.set(Attributes.ACTIVE_PLAYER, player1.id());
                gameView.set(Attributes.PHASE, Phase.MINION);
                gameView.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION);
        }

        @Test
        void shouldDriveArgumentStateMachineAndHandleEvents() {
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("directed_assault")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);
                actionView.set(Attributes.ACTING_MINION, minionP1.id());

                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(actionView.optionalId(Attributes.ACTING_MINION)).contains(minionP1.id());

                assertThat(actionView.currentArgumentIndex()).isEqualTo(0);
                assertThat(actionView.currentArgumentName()).contains(Attributes.TARGET_PLAYER);
                assertThat(actionView.remainingArgumentNames()).containsExactly(Attributes.TARGET_PLAYER,
                                Attributes.TARGET_MINION);

                assertThatThrownBy(() -> actionView.handleArgument(
                                Attributes.TARGET_MINION, minionP2.id().toString()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> actionView.handleArgument(Attributes.TARGET_PLAYER, (String) null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> actionView.handleArgument(null, player2.id().toString()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                actionView.handleArgument(Attributes.TARGET_PLAYER, player2.id().toString());
                assertThat(actionView.optionalId(Attributes.TARGET_PLAYER)).contains(player2.id());

                assertThat(actionView.currentArgumentIndex()).isEqualTo(1);
                assertThat(actionView.currentArgumentName()).contains(Attributes.TARGET_MINION);

                actionView.handleArgument(Attributes.TARGET_MINION, minionP2.id().toString());
                assertThat(actionView.optionalId(Attributes.TARGET_MINION)).contains(minionP2.id());

                // Card play action enters cancel window
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.priorityPlayerId()).contains(player2.id());

                // Player 2 passes priority to player 3
                gameView.passCancelPriority();
                assertThat(gameView.priorityPlayerId()).contains(player3.id());

                // Player 3 passes priority -> cancel window closes
                gameView.passCancelPriority();

                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
                assertThat(actionView.isReady()).isTrue();
                assertThat(actionView.currentArgument()).isEmpty();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
                assertThat(game.queue().stream()
                                .anyMatch(e -> e instanceof GameActionFinalizeEvent ev
                                                && ev.gameActionId().equals(actionView.id())))
                                .isTrue();
        }

        @Test
        void shouldTransitionDirectlyToReadyWhenActionHasNoArguments() {
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("hunt")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);
                actionView.set(Attributes.ACTING_MINION, minionP1.id());

                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
                assertThat(actionView.isReady()).isTrue();
                assertThat(actionView.optionalId(Attributes.ACTING_MINION)).contains(minionP1.id());
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
                assertThat(game.queue().stream()
                                .anyMatch(e -> e instanceof GameActionFinalizeEvent ev
                                                && ev.gameActionId().equals(actionView.id())))
                                .isTrue();
        }

        @Test
        void shouldRejectArgumentsWhenActionAlreadyReady() {
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("hunt")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);

                assertThatThrownBy(() -> actionView.handleArgument("extraArg", "someValue"))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldValidateArgumentAndOnlyUseValidValue() {
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("validated_action")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);

                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);

                // Providing invalid value: not used
                assertThat(actionView.handleArgument(Attributes.AMOUNT, "-1")).isFalse();
                assertThat(actionView.handleArgument(Attributes.AMOUNT, "abc")).isFalse();
                assertThat(actionView.optionalString(Attributes.AMOUNT)).isEmpty();
                assertThat(actionView.currentArgumentIndex()).isEqualTo(0);
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);

                // Providing valid value: used, index increments, state machine advances
                boolean resultValid = actionView.handleArgument(Attributes.AMOUNT, "3");
                assertThat(resultValid).isTrue();
                assertThat(actionView.get(Attributes.AMOUNT)).isEqualTo("3");
                assertThat(actionView.currentArgumentIndex()).isEqualTo(1);
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
        }

        @Test
        void shouldLinkParentGameAction() {
                GameActionView parentView = GameActionView.builder(game)
                                .gameActionId("bleed_action")
                                .ownerId(player1.id())
                                .controllerId(player1.id())
                                .build();
                GameActionView childView = GameActionView.builder(game)
                                .gameActionId("bleed_action")
                                .ownerId(player1.id())
                                .controllerId(player1.id())
                                .build();

                childView.setParent(parentView.id());
                assertThat(childView.parent()).isSameAs(parentView);
        }

        @Test
        void shouldReconcileDefinitionFromRepositoryWithoutAlteringState() {
                GameActionDefinition bleedDef = GameActionDefinitionBuilder.create("bleed_action")
                                .name("Bleed")
                                .build();
                GameActionDefinitionsRepository repository = new GameActionDefinitionsRepository(
                                Map.of("bleed_action", bleedDef));

                Environment env = Environment.builder()
                                .cards(StandardCards.create())
                                .views(Views.instance())
                                .gameActionDefinitions(repository)
                                .build();

                UUID gameId = UUID.randomUUID();
                Entity gameEntity = EntityUtils.createTestGame(gameId);
                UUID actionEntityId = UUID.randomUUID();
                Entity serializedActionEntity = Entity.builder()
                                .id(actionEntityId)
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, gameId.toString())
                                .attribute(Attributes.CONTROLLER, gameId.toString())
                                .attribute(Attributes.GAME_ACTION_ID, "bleed_action")
                                .attribute(Attributes.ACTION_STATE, GameActionState.INITIALIZING.name())
                                .build();

                Game gameWithAction = new Game.Builder()
                                .environment(env)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(serializedActionEntity)
                                .build();

                GameActionView restoredView = gameWithAction.getView(actionEntityId, GameActionView.class);
                assertThatThrownBy(restoredView::definition)
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(restoredView.state()).isEqualTo(GameActionState.INITIALIZING);

                restoredView.reconcile();

                assertThat(restoredView.definition()).isSameAs(bleedDef);
                assertThat(restoredView.state()).isEqualTo(GameActionState.INITIALIZING);
        }

        @Test
        void shouldBuildGameActionViewViaBuilderAndThrowWhenDefinitionIsMissing() {
                GameActionDefinition bleedDef = GameActionDefinitionBuilder.create("bleed_action")
                                .name("Bleed")
                                .build();
                GameActionDefinitionsRepository repository = new GameActionDefinitionsRepository(
                                Map.of("bleed_action", bleedDef));

                Environment env = Environment.builder()
                                .cards(StandardCards.create())
                                .views(Views.instance())
                                .gameActionDefinitions(repository)
                                .build();

                UUID gameId = UUID.randomUUID();
                Entity gameEntity = EntityUtils.createTestGame(gameId);
                Game gameWithDefs = new Game.Builder()
                                .environment(env)
                                .id(gameId)
                                .entity(gameEntity)
                                .build();

                GameActionView builtView = GameActionView.builder(gameWithDefs)
                                .gameActionId("bleed_action")
                                .ownerId(gameId)
                                .controllerId(gameId)
                                .build();

                assertThat(builtView.definition()).isSameAs(bleedDef);
                assertThat(builtView.get(Attributes.GAME_ACTION_ID)).isEqualTo("bleed_action");
                assertThat(builtView.actionType()).isEqualTo(GameActionType.ACTION);

                assertThatThrownBy(() -> GameActionView.builder(gameWithDefs).build())
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("GameActionDefinition is missing");

                assertThatThrownBy(() -> GameActionView.builder(gameWithDefs).gameActionId("missing_id").build())
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("GameActionDefinition 'missing_id' not found");

                Entity entityWithoutActionId = Entity.builder()
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, gameId.toString())
                                .attribute(Attributes.CONTROLLER, gameId.toString())
                                .build();
                gameWithDefs.registerEntity(entityWithoutActionId);
                GameActionView viewWithoutActionId = gameWithDefs.getView(entityWithoutActionId.id(),
                                GameActionView.class);

                assertThatThrownBy(viewWithoutActionId::reconcile)
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'gameActionId'");

                Entity entityWithUnknownActionId = Entity.builder()
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, gameId.toString())
                                .attribute(Attributes.CONTROLLER, gameId.toString())
                                .attribute(Attributes.GAME_ACTION_ID, "unknown_id")
                                .build();
                gameWithDefs.registerEntity(entityWithUnknownActionId);
                GameActionView viewWithUnknownActionId = gameWithDefs.getView(entityWithUnknownActionId.id(),
                                GameActionView.class);

                assertThatThrownBy(viewWithUnknownActionId::reconcile)
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining(gameId.toString())
                                .hasMessageContaining(entityWithUnknownActionId.id().toString())
                                .hasMessageContaining("GameActionView::resolveDefinition")
                                .hasMessageContaining("GameActionDefinition 'unknown_id' not found")
                                .hasCauseInstanceOf(NoSuchElementException.class);
        }

        @Test
        void shouldImmediatelyEvaluateAndReadyForUseActionWithArguments() {
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("use_equipment")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);

                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(actionView.actionType()).isEqualTo(GameActionType.USE);

                actionView.handleArgument(Attributes.TARGET_MINION, minionP2.id().toString());

                // Moves directly to READY without cancel window
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
                assertThat(actionView.isReady()).isTrue();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
                assertThat(gameView.priorityPlayerId()).isEmpty();
                assertThat(game.queue().stream()
                                .anyMatch(e -> e instanceof GameActionFinalizeEvent ev
                                                && ev.gameActionId().equals(actionView.id())))
                                .isTrue();
        }

        @Test
        void shouldFollowCancelOrderInFivePlayerGame() {
                Entity p4 = EntityUtils.player("Dave", game.id());
                Entity p5 = EntityUtils.player("Eve", game.id());
                game.registerEntity(p4);
                game.registerEntity(p5);

                PlayerView player4 = game.getView(p4.id(), PlayerView.class);
                PlayerView player5 = game.getView(p5.id(), PlayerView.class);

                // Circle: 1 -> 2 -> 3 -> 4 -> 5 -> 1
                player1.set(Attributes.PREY, player2.id());
                player1.set(Attributes.PREDATOR, player5.id());

                player2.set(Attributes.PREY, player3.id());
                player2.set(Attributes.PREDATOR, player1.id());

                player3.set(Attributes.PREY, player4.id());
                player3.set(Attributes.PREDATOR, player2.id());

                player4.set(Attributes.PREY, player5.id());
                player4.set(Attributes.PREDATOR, player3.id());

                player5.set(Attributes.PREY, player1.id());
                player5.set(Attributes.PREDATOR, player4.id());

                assertThat(player1.cancelOrder()).containsExactly(player2, player5, player3, player4);

                gameView.setActivePlayer(player1.id());
                gameView.setPhase(Phase.MINION);

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("bleed_action")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);

                // Cancel window opened
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.priorityPlayerId()).contains(player2.id());

                // Prey passes -> Predator
                gameView.passCancelPriority();
                assertThat(gameView.priorityPlayerId()).contains(player5.id());

                // Predator passes -> Grandprey
                gameView.passCancelPriority();
                assertThat(gameView.priorityPlayerId()).contains(player3.id());

                // Grandprey passes -> Grandpredator
                gameView.passCancelPriority();
                assertThat(gameView.priorityPlayerId()).contains(player4.id());

                // Grandpredator passes -> window closes and action is ready
                gameView.passCancelPriority();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
                assertThat(gameView.priorityPlayerId()).isEmpty();
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
        }

        @Test
        void shouldCancelParentActionWhenCancelActionEvaluates() {
                ChooseGameAction chooseMain = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("main_action")
                                .build();
                GameActionView mainAction = gameView.newGameAction(chooseMain);

                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(mainAction.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);

                // Player 2 plays cancel action targeting main action
                ChooseGameAction chooseCancel = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player2.id())
                                .actionId("direct_intervention")
                                .build();
                GameActionView cancelAction = gameView.newGameAction(chooseCancel);

                assertThat(cancelAction.parent()).isSameAs(mainAction);

                // When cancel action evaluates and cancels parent
                cancelAction.cancelParent();

                assertThat(mainAction.state()).isEqualTo(GameActionState.CANCELLED);
                assertThat(mainAction.isReady()).isFalse();

                // Closing cancel window on a cancelled action should not transition it to READY
                gameView.closeCancelWindow(mainAction);
                assertThat(mainAction.state()).isEqualTo(GameActionState.CANCELLED);
        }

        @Test
        void shouldSupportRecursiveCancelWindow() {
                ChooseGameAction chooseA = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("action_a")
                                .build();
                GameActionView actionA = gameView.newGameAction(chooseA);

                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.currentGameAction()).contains(actionA);
                assertThat(gameView.priorityPlayerId()).contains(player2.id());

                // Player 2 plays Cancel action B targeting A
                ChooseGameAction chooseB = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player2.id())
                                .actionId("cancel_b")
                                .build();
                GameActionView actionB = gameView.newGameAction(chooseB);
                assertThat(actionB.parent()).isSameAs(actionA);

                // Cancel window now open for B
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.currentGameAction()).contains(actionB);
                // Player 2's cancel order starts with player 3 (prey of player 2)
                assertThat(gameView.priorityPlayerId()).contains(player3.id());

                // Player 3 and player 1 pass cancel priority for B
                gameView.passCancelPriority();
                gameView.passCancelPriority();

                // B cancel window closed -> B becomes READY and dispatches
                // GameActionFinalizeEvent
                assertThat(actionB.state()).isEqualTo(GameActionState.READY);
                assertThat(gameView.currentGameAction()).contains(actionB);

                // Action B cancels parent
                actionB.cancelParent();

                // Process finalize event for action B -> auto-closes cancelled action A and queues CheckGameStateEvent ahead of A's finalize event
                game.handleEvent();

                assertThatThrownBy(() -> game.getView(actionB.id(), GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class);
                assertThat(gameView.currentGameAction()).contains(actionA);
                assertThat(actionA.state()).isEqualTo(GameActionState.CANCELLED);
                assertThat(game.queue().toList()).containsExactly(
                                Events.checkGameState(),
                                Events.gameActionFinalize(actionA.id()));

                // Process CheckGameStateEvent and auto-queued finalize event for cancelled action A
                game.handleEvent();
                game.handleEvent();

                assertThat(gameView.currentGameAction()).isEmpty();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
                assertThatThrownBy(() -> game.getView(actionA.id(), GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class);
        }

        @Test
        void shouldHandleGameActionFinalizeEventWhenReady() {
                boolean[] evaluated = new boolean[] { false };
                GameActionDefinition testDef = GameActionDefinitionBuilder.create("finalize_ready_test")
                                .use()
                                .evaluate((g, a) -> evaluated[0] = true)
                                .build();
                Game customGame = createTestGame(testDef);
                GameView customGameView = customGame.view();

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(customGame.id())
                                .playerId(player1.id())
                                .actionId("finalize_ready_test")
                                .build();
                GameActionView actionView = customGameView.newGameAction(chooseMsg);

                UUID actionId = actionView.id();
                GameActionFinalizeEvent event = Events.gameActionFinalize(actionId);

                assertThat(event.gameActionId()).isEqualTo(actionId);
                assertThat(event).isEqualTo(new GameActionFinalizeEvent(actionId));
                assertThat(event.hashCode()).isEqualTo(new GameActionFinalizeEvent(actionId).hashCode());
                assertThat(event.toString()).contains(actionId.toString());

                assertThatThrownBy(() -> new GameActionFinalizeEvent(null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("GameActionId is null");

                // Clear existing events in queue (from gameInit and action creation)
                while (customGame.queue().size() > 0) {
                        customGame.queue().poll();
                }

                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
                assertThat(customGameView.currentGameAction()).contains(actionView);

                customGame.queue().push(event);
                assertThat(customGame.queue().size()).isEqualTo(1);
                customGame.handleEvent();
                assertThat(customGame.queue().peek()).isEqualTo(Events.checkGameState());
                assertThat(customGame.queue().toList()).containsExactlyInAnyOrder(
                                Events.checkGameState(),
                                Events.drawToHandsize(player1.id()),
                                Events.drawToHandsize(player2.id()),
                                Events.drawToHandsize(player3.id()));

                assertThat(evaluated[0]).isTrue();
                assertThat(customGameView.currentGameAction()).isEmpty();
                assertThatThrownBy(() -> customGame.getView(actionView.id(), GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class);
        }

        @Test
        void shouldHandleGameActionFinalizeEventWhenCancelled() {
                boolean[] evaluated = new boolean[] { false };
                GameActionDefinition testDef = GameActionDefinitionBuilder.create("finalize_cancelled_test")
                                .action()
                                .evaluate((g, a) -> evaluated[0] = true)
                                .build();
                Game customGame = createTestGame(testDef);
                GameView customGameView = customGame.view();

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(customGame.id())
                                .playerId(player1.id())
                                .actionId("finalize_cancelled_test")
                                .build();
                GameActionView actionView = customGameView.newGameAction(chooseMsg);
                actionView.cancel();

                assertThat(actionView.state()).isEqualTo(GameActionState.CANCELLED);
                assertThat(customGameView.currentGameAction()).contains(actionView);

                // Clear queue
                while (customGame.queue().size() > 0) {
                        customGame.queue().poll();
                }

                GameActionFinalizeEvent event = Events.gameActionFinalize(actionView.id());
                customGame.queue().push(event);
                customGame.handleEvent();

                // Should not evaluate definition, and removes from current game action and game
                assertThat(evaluated[0]).isFalse();
                assertThat(customGameView.currentGameAction()).isEmpty();
                assertThatThrownBy(() -> customGame.getView(actionView.id(), GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class);
        }

        @Test
        void shouldThrowEngineInvalidArgumentOnNullParameters() {
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("bleed_action")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);

                assertThatThrownBy(() -> actionView.setState(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> actionView.setSubject(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> actionView.setParent(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldThrowWhenInitGameActionCalledMoreThanOnce() {
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("bleed_action")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);

                assertThatThrownBy(actionView::initGameAction)
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("GameAction is already initialized");
        }

        @Test
        void shouldFailFastWhenCreatingUnknownGameAction() {
                int entityCountBefore = game.entities().size();
                assertThat(gameView.currentGameAction()).isEmpty();

                ChooseGameAction unknownMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("unknown_action_id")
                                .build();

                assertThatThrownBy(() -> gameView.newGameAction(unknownMsg))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("GameActionDefinition 'unknown_action_id' not found");

                assertThat(game.entities()).hasSize(entityCountBefore);
                assertThat(gameView.currentGameAction()).isEmpty();
        }

        @Test
        void shouldReconcileDeserializedActionWithoutReinitializingAndCompleteExecution() {
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(player1.id())
                                .actionId("validated_action")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(actionView.currentArgumentName()).contains(Attributes.AMOUNT);

                String json = game.toJson();

                Game restoredGame = new Game.Builder()
                                .environment(environment)
                                .fromJson(json)
                                .build();
                GameActionView restoredAction = restoredGame.getView(actionView.id(), GameActionView.class);
                assertThatThrownBy(restoredAction::definition)
                                .isInstanceOf(EngineInvalidArgumentException.class);

                restoredGame.reconcile();

                assertThat(restoredAction.definition()).isSameAs(
                                game.gameActionDefinitions().byId("validated_action"));
                assertThat(restoredAction.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThatThrownBy(restoredAction::initGameAction)
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("GameAction is already initialized");

                assertThat(restoredAction.handleArgument(Attributes.AMOUNT, "3")).isTrue();
                assertThat(restoredAction.state()).isEqualTo(GameActionState.READY);
        }
}
