package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.effects.standard.StandardGameActions;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionDefinitionTest {

    @Test
    void shouldProvideDefaultsAndBuilderMethods() {
        ActionDefinition bare = () -> "bare_action";
        assertThat(bare.id()).isEqualTo("bare_action");
        assertThat(bare.actionKind()).isEqualTo(ActionKind.OTHER);
        assertThat(bare.baseStealth()).isZero();
        assertThat(bare.baseBleed()).isZero();
        assertThat(bare.locksActingMinion()).isTrue();
        assertThat(bare.isDirected(null, null)).isFalse();
        assertThat(bare.hasResolver()).isFalse();
        bare.resolve(null, null);

        AtomicBoolean consumerResolved = new AtomicBoolean(false);
        ActionDefinition.Builder governBuilder = ActionDefinition.builder()
                .id("govern")
                .bleed(2)
                .baseStealth(1)
                .locksActingMinion(false)
                .resolveAction(action -> consumerResolved.set(true));
        assertThat(governBuilder.id()).isEqualTo("govern");

        ActionDefinition govern = governBuilder.build();
        assertThat(govern.id()).isEqualTo("govern");
        assertThat(govern.actionKind()).isEqualTo(ActionKind.BLEED);
        assertThat(govern.baseBleed()).isEqualTo(2);
        assertThat(govern.baseStealth()).isEqualTo(1);
        assertThat(govern.locksActingMinion()).isFalse();
        assertThat(govern.isDirected(null, null)).isTrue();
        assertThat(govern.hasResolver()).isTrue();
        Game mockGame = org.mockito.Mockito.mock(Game.class);
        ActionView mockAction = org.mockito.Mockito.mock(ActionView.class);
        govern.resolve(mockGame, mockAction);
        assertThat(consumerResolved.get()).isTrue();

        ActionDefinition huntDef = ActionDefinition.builder("hunt").hunt().build();
        assertThat(huntDef.actionKind()).isEqualTo(ActionKind.HUNT);
        assertThat(huntDef.baseStealth()).isEqualTo(1);
        assertThat(huntDef.isDirected(null, null)).isFalse();

        AtomicBoolean biResolved = new AtomicBoolean(false);
        ActionDefinition rescueDef = ActionDefinition.builder("rescue")
                .rescue()
                .resolveAction((game, action) -> biResolved.set(true))
                .build();
        assertThat(rescueDef.actionKind()).isEqualTo(ActionKind.RESCUE);
        assertThat(rescueDef.hasResolver()).isTrue();
        rescueDef.resolve(mockGame, mockAction);
        assertThat(biResolved.get()).isTrue();

        ActionDefinition diablerieDef = ActionDefinition.builder("diablerie")
                .diablerie()
                .directed((game, action) -> action != null)
                .build();
        assertThat(diablerieDef.actionKind()).isEqualTo(ActionKind.DIABLERIE);
        assertThat(diablerieDef.isDirected(null, null)).isFalse();

        ActionDefinition forcedDirected = ActionDefinition.builder("equip")
                .actionKind(ActionKind.EQUIP)
                .directed(true)
                .build();
        assertThat(forcedDirected.actionKind()).isEqualTo(ActionKind.EQUIP);
        assertThat(forcedDirected.isDirected(null, null)).isTrue();
    }

    @Test
    void shouldEvaluateDefaultDirectednessAgainstActionTargets() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity vampP1 = EntityUtils.card("200001", Region.READY, p1.id());
        Entity vampP2 = EntityUtils.card("200002", Region.TORPOR, p2.id());

        Entity selfActionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.RESCUE)
                .attribute(Attributes.ACTING_PLAYER, p1.id())
                .attribute(Attributes.TARGET_PLAYER, p1.id())
                .attribute(Attributes.TARGET_MINION, vampP1.id())
                .build();
        Entity crossPlayerE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.RESCUE)
                .attribute(Attributes.ACTING_PLAYER, p1.id())
                .attribute(Attributes.TARGET_PLAYER, p2.id())
                .build();
        Entity crossMinionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.RESCUE)
                .attribute(Attributes.ACTING_PLAYER, p1.id())
                .attribute(Attributes.TARGET_MINION, vampP2.id())
                .build();
        Entity crossCardE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.RESCUE)
                .attribute(Attributes.ACTING_PLAYER, p1.id())
                .attribute(Attributes.TARGET_CARD, vampP2.id())
                .build();
        Entity missingTargetE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.RESCUE)
                .attribute(Attributes.ACTING_PLAYER, p1.id())
                .attribute(Attributes.TARGET, UUID.randomUUID())
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(vampP1)
                .entity(vampP2)
                .entity(selfActionE)
                .entity(crossPlayerE)
                .entity(crossMinionE)
                .entity(crossCardE)
                .entity(missingTargetE)
                .build();

        ActionDefinition rescueDef = ActionDefinition.builder("rescue").rescue().build();
        ActionDefinition enterCombatDef = ActionDefinition.builder("rush").actionKind(ActionKind.ENTER_COMBAT).build();

        assertThat(rescueDef.isDirected(game, game.getView(selfActionE.id(), ActionView.class))).isFalse();
        assertThat(rescueDef.isDirected(game, game.getView(crossPlayerE.id(), ActionView.class))).isTrue();
        assertThat(rescueDef.isDirected(game, game.getView(crossMinionE.id(), ActionView.class))).isTrue();
        assertThat(rescueDef.isDirected(game, game.getView(crossCardE.id(), ActionView.class))).isTrue();
        assertThat(rescueDef.isDirected(game, game.getView(missingTargetE.id(), ActionView.class))).isFalse();
        assertThat(enterCombatDef.isDirected(game, null)).isTrue();
    }

    @Test
    void shouldValidateBuilderAndStoreInRepository() {
        assertThatThrownBy(() -> ActionDefinition.builder().build())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Action definition id is null");
        assertThatThrownBy(() -> ActionDefinition.builder().id(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ID is null");
        assertThatThrownBy(() -> ActionDefinition.builder("a").actionKind(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ActionKind is null");
        assertThatThrownBy(() -> ActionDefinition.builder("a").directed(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("DirectedPredicate is null");
        assertThatThrownBy(() -> ActionDefinition.builder("a")
                .resolveAction((java.util.function.BiConsumer<Game, ActionView>) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ActionResolver is null");
        assertThatThrownBy(() -> ActionDefinition.builder("a")
                .resolveAction((java.util.function.Consumer<ActionView>) null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ActionResolver is null");

        ActionDefinition d1 = ActionDefinition.builder("d1").bleed().build();
        ActionDefinition d2 = ActionDefinition.builder("d2").hunt().build();

        ActionDefinitions repoFromMap = new ActionDefinitionsRepository(Map.of("d1", d1));
        assertThat(repoFromMap.byId("d1")).isSameAs(d1);
        assertThat(repoFromMap.findById("d1")).contains(d1);
        assertThat(repoFromMap.findById("missing")).isEmpty();
        assertThat(repoFromMap.findById(null)).isEmpty();
        assertThatThrownBy(() -> repoFromMap.byId("missing"))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("ActionDefinition 'missing' not defined");

        ActionDefinitions repoFromList = new ActionDefinitionsRepository(List.of(d1, d2));
        assertThat(repoFromList.byId("d1")).isSameAs(d1);
        assertThat(repoFromList.byId("d2")).isSameAs(d2);

        ActionDefinitions defaultFindFallback = id -> {
            if ("known".equals(id)) {
                return d1;
            }
            throw new NoSuchElementException("missing");
        };
        assertThat(defaultFindFallback.findById(null)).isEmpty();
        assertThat(defaultFindFallback.findById("known")).contains(d1);
        assertThat(defaultFindFallback.findById("other")).isEmpty();
    }

    @Test
    void shouldFailFastWhenResolvingWithNullGameOrAction() {
        ActionDefinition def = ActionDefinition.builder("test_resolve")
                .bleed()
                .resolveAction((g, a) -> {
                })
                .onBlocked((g, a, b) -> {
                })
                .build();
        GameActionDefinition gameActionDef = GameActionDefinitionBuilder.create("test_ga")
                .use()
                .build();
        Game emptyGame = org.mockito.Mockito.mock(Game.class);

        assertThatThrownBy(() -> def.resolve(null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("game is null");
        assertThatThrownBy(() -> def.resolve(emptyGame, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("action is null");
        assertThatThrownBy(() -> def.onBlocked(null, null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("game is null");
        assertThatThrownBy(() -> def.onBlocked(emptyGame, null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("action is null");
        assertThatThrownBy(() -> gameActionDef.evaluate(null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("game is null");
        assertThatThrownBy(() -> gameActionDef.evaluate(emptyGame, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("actionView is null");
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .resolveBleedAction(null, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("game is null");
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .resolveBleedAction(emptyGame, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("action is null");

        net.vekn.vtes.views.CombatView mockCombat = org.mockito.Mockito.mock(net.vekn.vtes.views.CombatView.class);
        net.vekn.vtes.views.View mockView = org.mockito.Mockito.mock(net.vekn.vtes.views.View.class);
        ActionView mockAction = org.mockito.Mockito.mock(ActionView.class);
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .performCombatDiablerie(null, mockCombat, mockView, mockView))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("game is null");
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .performCombatDiablerie(emptyGame, null, mockView, mockView))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("combat is null");
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .performCombatDiablerie(emptyGame, mockCombat, null, mockView))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("diablerist is null");
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .performCombatDiablerie(emptyGame, mockCombat, mockView, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("victim is null");
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .openRedListTrophySearchIfApplicable(emptyGame, null, mockView))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("killer is null");
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .handleBlockedSelfRescue(emptyGame, mockAction, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("blocker is null");
        assertThatThrownBy(() -> net.vekn.vtes.effects.standard.StandardMinionLifecycleActions
                .recordDiablerieTargetThisTurn(null, UUID.randomUUID()))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("actor is null");
    }
}
