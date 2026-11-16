package net.vekn.vtes.views;

import java.util.Map;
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
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EntityException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameActionViewTest {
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

        game.queue().push(Events.gameInit());
        game.handleEvent();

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

        assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
        assertThat(actionView.optionalId(Attributes.ACTING_MINION)).contains(minionP1.id());

        assertThat(actionView.currentArgumentIndex()).isEqualTo(0);
        assertThat(actionView.currentArgumentName()).contains(Attributes.TARGET_PLAYER);
        assertThat(actionView.remainingArgumentNames()).containsExactly(Attributes.TARGET_PLAYER, Attributes.TARGET_MINION);

        assertThatThrownBy(() -> actionView.handleArgument(
                ProvideGameActionArgument.builder()
                        .gameId(game.id())
                        .playerId(player1.id())
                        .gameActionId(actionView.id())
                        .argumentName(Attributes.TARGET_MINION)
                        .value(minionP2.id().toString())
                        .build()))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> actionView.handleArgument(Attributes.TARGET_PLAYER, null))
                .isInstanceOf(NullPointerException.class);

        actionView.handleArgument(
                ProvideGameActionArgument.builder()
                        .gameId(game.id())
                        .playerId(player1.id())
                        .gameActionId(actionView.id())
                        .argumentName(Attributes.TARGET_PLAYER)
                        .value(player2.id().toString())
                        .build());
        assertThat(actionView.optionalId(Attributes.TARGET_PLAYER)).contains(player2.id());

        assertThat(actionView.currentArgumentIndex()).isEqualTo(1);
        assertThat(actionView.currentArgumentName()).contains(Attributes.TARGET_MINION);

        actionView.handleArgument(
                ProvideGameActionArgument.builder()
                        .gameId(game.id())
                        .playerId(player1.id())
                        .gameActionId(actionView.id())
                        .argumentName(Attributes.TARGET_MINION)
                        .value(minionP2.id().toString())
                        .build());
        assertThat(actionView.optionalId(Attributes.TARGET_MINION)).contains(minionP2.id());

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

    @Test
    void shouldLinkParentGameAction() {
        GameActionDefinition bleedDef = GameActionDefinitionBuilder.create("bleed_action").build();
        GameActionView parentView = GameActionView.builder(game)
                .definition(bleedDef)
                .ownerId(player1.id())
                .controllerId(player1.id())
                .build();
        GameActionView childView = GameActionView.builder(game)
                .definition(bleedDef)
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
        GameActionDefinitionsRepository repository = new GameActionDefinitionsRepository(Map.of("bleed_action", bleedDef));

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
                .isInstanceOf(EntityException.class)
                .hasMessageContaining("GameActionDefinition is missing");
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
        GameActionDefinitionsRepository repository = new GameActionDefinitionsRepository(Map.of("bleed_action", bleedDef));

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
                .isInstanceOf(EntityException.class)
                .hasMessageContaining("GameActionDefinition is missing");

        assertThatThrownBy(() -> GameActionView.builder(gameWithDefs).gameActionId("missing_id").build())
                .isInstanceOf(EntityException.class)
                .hasMessageContaining("GameActionDefinition 'missing_id' not found");

        Entity entityWithoutActionId = Entity.builder()
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, gameId.toString())
                .attribute(Attributes.CONTROLLER, gameId.toString())
                .build();
        gameWithDefs.registerEntity(entityWithoutActionId);
        GameActionView viewWithoutActionId = gameWithDefs.getView(entityWithoutActionId.id(), GameActionView.class);

        assertThatThrownBy(viewWithoutActionId::reconcile)
                .isInstanceOf(EntityException.class)
                .hasMessageContaining("Conversion failed for attribute 'gameActionId'");
    }
}

