package net.vekn.vtes.effects;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EntityException;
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

class GameActionDefinitionTest {
    private Game game;
    private GameView gameView;
    private PlayerView player1;
    private PlayerView player2;
    private MinionView minion1;
    private MinionView minion2;
    private GameActionView actionView;

    @BeforeEach
    void setUp() {
        var views = Views.instance();
        var cards = StandardCards.create();
        var environment = Environment.builder().cards(cards).views(views).build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        UUID m1Id = UUID.randomUUID();
        Entity m1 = Entity.builder()
                .id(m1Id)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id().toString())
                .attribute(Attributes.CONTROLLER, p1.id().toString())
                .attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "3")
                .attribute(Attributes.LOCKED, "false")
                .build();

        UUID m2Id = UUID.randomUUID();
        Entity m2 = Entity.builder()
                .id(m2Id)
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p2.id().toString())
                .attribute(Attributes.CONTROLLER, p2.id().toString())
                .attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.BLOOD, "2")
                .attribute(Attributes.LOCKED, "true")
                .build();

        UUID actionId = UUID.randomUUID();
        Entity actionEntity = Entity.builder()
                .id(actionId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, p1.id().toString())
                .attribute(Attributes.CONTROLLER, p1.id().toString())
                .build();

        game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(m1)
                .entity(m2)
                .entity(actionEntity)
                .build();

        gameView = game.getView(gameId, GameView.class);
        player1 = game.getView(p1.id(), PlayerView.class);
        player2 = game.getView(p2.id(), PlayerView.class);
        minion1 = game.getView(m1Id, MinionView.class);
        minion2 = game.getView(m2Id, MinionView.class);
        actionView = game.getView(actionId, GameActionView.class);

        gameView.reconcile();
        player1.reconcile();
        player2.reconcile();
        gameView.setActivePlayer(player1.id());
    }

    @Test
    void shouldBuildGameActionDefinitionWithBuilder() {
        GameActionDefinition def = GameActionDefinitionBuilder.create("bleed_action")
                .name("Bleed")
                .window(GameWindow.MINION_PHASE_ACTION)
                .argument(Attributes.TARGET_PLAYER, view -> {})
                .applicable((g, act) -> act.optionalId(Attributes.ACTING_MINION)
                        .map(id -> g.getView(id, MinionView.class))
                        .map(m -> !m.isLocked())
                        .orElse(false))
                .build();

        assertThat(def.id()).isEqualTo("bleed_action");
        assertThat(def.name()).isEqualTo("Bleed");
        assertThat(def.window()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        assertThat(def.arguments()).extracting(GameActionArgument::name).containsExactly(Attributes.TARGET_PLAYER);

        actionView.set(Attributes.ACTING_MINION, minion1.id());
        assertThat(def.isApplicable(game, actionView)).isTrue();

        actionView.set(Attributes.ACTING_MINION, minion2.id()); // minion2 is locked
        assertThat(def.isApplicable(game, actionView)).isFalse();
    }

    @Test
    void shouldSupportMultipleArgumentsInBuilder() {
        AtomicBoolean evaluated = new AtomicBoolean(false);
        GameActionDefinition def = GameActionDefinitionBuilder.create("custom_action")
                .arguments(List.of(GameActionArgument.of("arg1", view -> {}), GameActionArgument.of("arg2", view -> {})))
                .argument("arg3", view -> evaluated.set(true))
                .build();

        assertThat(def.arguments()).extracting(GameActionArgument::name).containsExactly("arg1", "arg2", "arg3");
        def.arguments().get(2).evaluate(actionView);
        assertThat(evaluated.get()).isTrue();
    }

    @Test
    void shouldLinkParentGameAction() {
        UUID parentId = UUID.randomUUID();
        Entity parentEntity = Entity.builder()
                .id(parentId)
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, player1.id().toString())
                .attribute(Attributes.CONTROLLER, player1.id().toString())
                .build();
        game.registerEntity(parentEntity);

        actionView.setParent(parentId);
        assertThat(actionView.parent()).isNotNull();
        assertThat(actionView.parent().id()).isEqualTo(parentId);
    }

    @Test
    void shouldReconcileDefinitionFromRepositoryWithoutAlteringState() {
        GameActionDefinition bleedDef = GameActionDefinitionBuilder.create("bleed_action")
                .name("Bleed")
                .build();
        GameActionDefinitionsRepository repository = new GameActionDefinitionsRepository(Map.of("bleed_action", bleedDef));

        assertThat(repository.byId("bleed_action")).isSameAs(bleedDef);
        assertThatThrownBy(() -> repository.byId("unknown_action"))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("GameActionDefinition 'unknown_action' not defined");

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
