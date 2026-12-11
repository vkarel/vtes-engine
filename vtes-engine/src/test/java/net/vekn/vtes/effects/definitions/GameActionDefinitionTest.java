package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.effects.arguments.GameActionArgument;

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
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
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
                gameView.setPhase(Phase.MINION);
        }

        @Test
        void shouldBuildGameActionDefinitionWithBuilder() {
                GameActionDefinition def = GameActionDefinitionBuilder.create("bleed_action")
                                .name("Bleed")
                                .action()
                                .argument(Attributes.TARGET_PLAYER, view -> {
                                })
                                .assignable((g, subject) -> subject != null && subject.type() == EntityType.GAME_ACTION)
                                .usable((g, act) -> act.optionalId(Attributes.ACTING_MINION)
                                                .map(id -> g.getView(id, MinionView.class))
                                                .map(m -> !m.isLocked())
                                                .orElse(false))
                                .build();

                assertThat(def.id()).isEqualTo("bleed_action");
                assertThat(def.name()).isEqualTo("Bleed");
                assertThat(def.type()).isEqualTo(GameActionType.ACTION);
                assertThat(def.arguments()).extracting(GameActionArgument::name)
                                .containsExactly(Attributes.TARGET_PLAYER);

                assertThat(def.isAssignable(game, actionView)).isTrue();
                assertThat(def.isAssignable(game, minion1)).isFalse();

                actionView.set(Attributes.ACTING_MINION, minion1.id());
                assertThat(def.isUsable(game, actionView)).isTrue();

                actionView.set(Attributes.ACTING_MINION, minion2.id()); // minion2 is locked
                assertThat(def.isUsable(game, actionView)).isFalse();
        }

        @Test
        void shouldSupportMultipleArgumentsInBuilder() {
                AtomicBoolean evaluated = new AtomicBoolean(false);
                GameActionDefinition def = GameActionDefinitionBuilder.create("custom_action")
                                .arguments(List.of(GameActionArgument.of("arg1", view -> {
                                }), GameActionArgument.of("arg2", view -> {
                                })))
                                .argument("arg3", view -> evaluated.set(true))
                                .build();

                assertThat(def.arguments()).extracting(GameActionArgument::name).containsExactly("arg1", "arg2",
                                "arg3");
                def.arguments().get(2).evaluate(actionView);
                assertThat(evaluated.get()).isTrue();
        }

        @Test
        void shouldStoreAndRetrieveDefinitionsInRepository() {
                GameActionDefinition bleedDef = GameActionDefinitionBuilder.create("bleed_action")
                                .name("Bleed")
                                .build();
                GameActionDefinitionsRepository repository = new GameActionDefinitionsRepository(
                                Map.of("bleed_action", bleedDef));

                assertThat(repository.byId("bleed_action")).isSameAs(bleedDef);
                assertThatThrownBy(() -> repository.byId("unknown_action"))
                                .isInstanceOf(NoSuchElementException.class)
                                .hasMessage("GameActionDefinition 'unknown_action' not defined");
        }

        @Test
        void shouldSupportAllGameActionTypesInBuilder() {
                assertThat(GameActionDefinitionBuilder.create("a").action().build().type())
                                .isEqualTo(GameActionType.ACTION);
                assertThat(GameActionDefinitionBuilder.create("m").modifier().build().type())
                                .isEqualTo(GameActionType.MODIFIER);
                assertThat(GameActionDefinitionBuilder.create("r").reaction().build().type())
                                .isEqualTo(GameActionType.REACTION);
                assertThat(GameActionDefinitionBuilder.create("c").combat().build().type())
                                .isEqualTo(GameActionType.COMBAT);
                assertThat(GameActionDefinitionBuilder.create("mst").master().build().type())
                                .isEqualTo(GameActionType.MASTER);
                assertThat(GameActionDefinitionBuilder.create("e").event().build().type())
                                .isEqualTo(GameActionType.EVENT);
                assertThat(GameActionDefinitionBuilder.create("u").use().build().type())
                                .isEqualTo(GameActionType.USE);
                assertThat(GameActionDefinitionBuilder.create("explicit").type(GameActionType.COMBAT).build().type())
                                .isEqualTo(GameActionType.COMBAT);
        }

        @Test
        void shouldSupportEvaluatorInBuilder() {
                AtomicBoolean called = new AtomicBoolean(false);
                GameActionDefinition actionWithConsumer = GameActionDefinitionBuilder.create("eval_consumer")
                                .evaluate(actView -> called.set(true))
                                .build();

                actionWithConsumer.evaluate(game, actionView);
                assertThat(called.get()).isTrue();

                AtomicBoolean biCalled = new AtomicBoolean(false);
                GameActionDefinition actionWithBiConsumer = GameActionDefinitionBuilder.create("eval_biconsumer")
                                .evaluate((g, actView) -> biCalled.set(true))
                                .build();

                actionWithBiConsumer.evaluate(game, actionView);
                assertThat(biCalled.get()).isTrue();

                assertThatThrownBy(() -> GameActionDefinitionBuilder.create("invalid")
                                .evaluate((java.util.function.Consumer<GameActionView>) null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("Evaluator is null");

                assertThatThrownBy(() -> GameActionDefinitionBuilder.create("invalid")
                                .evaluate((java.util.function.BiConsumer<Game, GameActionView>) null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("Evaluator is null");
        }

        @Test
        void shouldSupportDrawActionRoleInBuilder() {
                assertThat(GameActionDefinitionBuilder.create("normal").use().build().drawRole())
                                .isEqualTo(DrawActionRole.NONE);
                assertThat(GameActionDefinitionBuilder.create("std").use().standardDraw().build().drawRole())
                                .isEqualTo(DrawActionRole.STANDARD);
                GameActionDefinition sourceDef = GameActionDefinitionBuilder.create("src").use().drawSource().build();
                assertThat(sourceDef.drawRole()).isEqualTo(DrawActionRole.DRAW_SOURCE);
                assertThat(sourceDef.drawReplacementMandatory()).isTrue();
                GameActionDefinition optSourceDef = GameActionDefinitionBuilder.create("opt_src")
                                .use().optionalLibraryDrawSource().build();
                assertThat(optSourceDef.drawRole()).isEqualTo(DrawActionRole.DRAW_SOURCE);
                assertThat(optSourceDef.drawReplacementMandatory()).isFalse();
                assertThat(GameActionDefinitionBuilder.create("repl").use().replacementDraw().build().drawRole())
                                .isEqualTo(DrawActionRole.REPLACEMENT);
                assertThat(GameActionDefinitionBuilder.create("explicit").use()
                                .drawRole(DrawActionRole.REPLACEMENT).build().drawRole())
                                .isEqualTo(DrawActionRole.REPLACEMENT);

                assertThatThrownBy(() -> GameActionDefinitionBuilder.create("invalid").drawRole(null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("DrawActionRole is null");
        }

        @Test
        void shouldExposePurePlayLifecycleDefaults() {
                GameActionDefinition bare = () -> "bare_action";

                assertThat(bare.id()).isEqualTo("bare_action");
                assertThat(bare.name()).isEqualTo("bare_action");
                assertThat(bare.type()).isEqualTo(GameActionType.ACTION);
                assertThat(bare.drawRole()).isEqualTo(DrawActionRole.NONE);
                assertThat(bare.arguments()).isEmpty();
                assertThat(bare.isAssignable(game, minion1)).isTrue();
                assertThat(bare.isUsable(game, minion1)).isTrue();
                assertThat(bare.cardId()).isEmpty();
                bare.evaluate(game, actionView);
        }

        @Test
        void shouldComposeActionAndActionEffectDefinitionsAndRejectMismatchedKinds() {
                GameActionDefinitionBuilder actionBuilder = GameActionDefinitionBuilder.create("govern_play")
                                .cardId("100845")
                                .action(ActionDefinition.builder()
                                                .bleed(2)
                                                .baseStealth(1));
                GameActionDefinition governPlay = actionBuilder.build();
                assertThat(governPlay.type()).isEqualTo(GameActionType.ACTION);
                assertThat(governPlay.cardId()).contains("100845");
                assertThat(actionBuilder.definedActionDefinition()).hasValueSatisfying(def -> {
                        assertThat(def.id()).isEqualTo("govern_play");
                        assertThat(def.actionKind()).isEqualTo(ActionKind.BLEED);
                        assertThat(def.baseBleed()).isEqualTo(2);
                        assertThat(def.baseStealth()).isEqualTo(1);
                });
                assertThat(actionBuilder.definedActionEffectDefinition()).isEmpty();

                ActionDefinition explicitActionDef = ActionDefinition.builder("explicit_hunt").hunt().build();
                GameActionDefinitionBuilder explicitActionBuilder = GameActionDefinitionBuilder.create("hunt_play")
                                .action(explicitActionDef);
                explicitActionBuilder.build();
                assertThat(explicitActionBuilder.definedActionDefinition()).containsSame(explicitActionDef);

                GameActionDefinitionBuilder modBuilder = GameActionDefinitionBuilder.create("cond_play")
                                .cardId("100401")
                                .modifier(ActionEffectDefinition.modifier()
                                                .limitedBleed()
                                                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed"));
                assertThat(modBuilder.build().type()).isEqualTo(GameActionType.MODIFIER);
                assertThat(modBuilder.definedActionDefinition()).isEmpty();
                assertThat(modBuilder.definedActionEffectDefinition()).hasValueSatisfying(def -> {
                        assertThat(def.id()).isEqualTo("cond_play");
                        assertThat(def.effectKind()).isEqualTo(GameActionType.MODIFIER);
                        assertThat(def.isLimitedBleed()).isTrue();
                });

                ActionEffectDefinition modDef = ActionEffectDefinition.modifier("mod_eff").build();
                ActionEffectDefinition reactDef = ActionEffectDefinition.reaction("react_eff").build();
                GameActionDefinitionBuilder reactBuilder = GameActionDefinitionBuilder.create("wake_play")
                                .reaction(reactDef);
                assertThat(reactBuilder.build().type()).isEqualTo(GameActionType.REACTION);
                assertThat(reactBuilder.definedActionEffectDefinition()).containsSame(reactDef);

                assertThatThrownBy(() -> GameActionDefinitionBuilder.create("bad_mod").modifier(reactDef))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("Expected MODIFIER ActionEffectDefinition");
                assertThatThrownBy(() -> GameActionDefinitionBuilder.create("bad_react").reaction(modDef))
                                .isInstanceOf(IllegalArgumentException.class)
                                .hasMessageContaining("Expected REACTION ActionEffectDefinition");
                assertThatThrownBy(() -> GameActionDefinitionBuilder.create("bad_switch")
                                .modifier(modDef)
                                .reaction()
                                .build())
                                .isInstanceOf(IllegalStateException.class)
                                .hasMessageContaining("Expected REACTION ActionEffectDefinition");
        }
}
