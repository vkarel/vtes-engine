package net.vekn.vtes.effects;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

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

        gameView.recalculate();
        player1.recalculate();
        player2.recalculate();
        gameView.setActivePlayer(player1.id());
    }

    @Test
    void shouldBuildGameActionDefinitionWithBuilder() {
        GameActionDefinition def = GameActionDefinitionBuilder.create("bleed_action")
                .name("Bleed")
                .window(GameWindow.MINION_PHASE_ACTION)
                .argument(Attributes.TARGET_PLAYER, view -> {})
                .applicable((g, act) -> act.actingMinion() != null && !Boolean.parseBoolean(act.actingMinion().get(Attributes.LOCKED)))
                .build();

        assertThat(def.id()).isEqualTo("bleed_action");
        assertThat(def.name()).isEqualTo("Bleed");
        assertThat(def.window()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        assertThat(def.arguments()).extracting(GameActionArgument::name).containsExactly(Attributes.TARGET_PLAYER);

        actionView.setActingMinion(minion1);
        assertThat(def.isApplicable(game, actionView)).isTrue();

        actionView.setActingMinion(minion2); // minion2 is locked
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
    void shouldManipulateGameActionViewAttributesAndLinks() {
        actionView.setActingMinion(minion1);
        actionView.setTargetPlayer(player2.id());
        actionView.setTargetMinion(minion2.id());
        actionView.setActionName("Direct Bleed");

        assertThat(actionView.actingMinionId()).contains(minion1.id());
        assertThat(actionView.actingMinion()).isSameAs(minion1);
        assertThat(actionView.targetPlayerId()).contains(player2.id());
        assertThat(actionView.targetPlayer()).isSameAs(player2);
        assertThat(actionView.targetMinionId()).contains(minion2.id());
        assertThat(actionView.targetMinion()).isSameAs(minion2);
        assertThat(actionView.actionName()).contains("Direct Bleed");

        // Stealth, intercept, bleed and damage modifiers
        actionView.setStealth(1);
        actionView.addStealth(2);
        assertThat(actionView.stealth()).isEqualTo(3);

        actionView.setIntercept(0);
        actionView.addIntercept(1);
        assertThat(actionView.intercept()).isEqualTo(1);

        actionView.setBleedAmount(1);
        actionView.addBleedAmount(2);
        assertThat(actionView.bleedAmount()).isEqualTo(3);

        actionView.setDamage(2);
        actionView.addDamage(1);
        assertThat(actionView.damage()).isEqualTo(3);

        // Parent action link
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
}
