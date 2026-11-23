package net.vekn.vtes.views;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.GameActionDefinition;
import net.vekn.vtes.effects.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.GameActionDefinitionsRepository;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionEffectViewTest {

    @Test
    void shouldMatchActionResolutionTimingAcrossAllOutcomes() {
        assertThat(ActionResolutionTiming.ON_SUCCESS.matches(ActionOutcome.SUCCESSFUL)).isTrue();
        assertThat(ActionResolutionTiming.ON_SUCCESS.matches(ActionOutcome.BLOCKED)).isFalse();
        assertThat(ActionResolutionTiming.ON_SUCCESS.matches(ActionOutcome.FAILED)).isFalse();

        assertThat(ActionResolutionTiming.ON_FAILURE.matches(ActionOutcome.SUCCESSFUL)).isFalse();
        assertThat(ActionResolutionTiming.ON_FAILURE.matches(ActionOutcome.BLOCKED)).isTrue();
        assertThat(ActionResolutionTiming.ON_FAILURE.matches(ActionOutcome.FAILED)).isTrue();

        assertThat(ActionResolutionTiming.ON_BLOCKED.matches(ActionOutcome.SUCCESSFUL)).isFalse();
        assertThat(ActionResolutionTiming.ON_BLOCKED.matches(ActionOutcome.BLOCKED)).isTrue();
        assertThat(ActionResolutionTiming.ON_BLOCKED.matches(ActionOutcome.FAILED)).isFalse();

        assertThat(ActionResolutionTiming.ON_FAILED_UNBLOCKED.matches(ActionOutcome.SUCCESSFUL)).isFalse();
        assertThat(ActionResolutionTiming.ON_FAILED_UNBLOCKED.matches(ActionOutcome.BLOCKED)).isFalse();
        assertThat(ActionResolutionTiming.ON_FAILED_UNBLOCKED.matches(ActionOutcome.FAILED)).isTrue();

        for (ActionOutcome outcome : ActionOutcome.values()) {
            assertThat(ActionResolutionTiming.ALWAYS.matches(outcome)).isTrue();
        }

        assertThatThrownBy(() -> ActionResolutionTiming.ALWAYS.matches(null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldExposeActionEnumsAndViewsRegistryMapping() {
        assertThat(ActionState.values()).containsExactly(
                ActionState.DECLARED,
                ActionState.SELECT_BLOCKERS,
                ActionState.BLOCK_ATTEMPT,
                ActionState.BLOCKS_DECLINED,
                ActionState.RESOLVING,
                ActionState.RESOLVED);
        assertThat(ActionOutcome.values()).containsExactly(
                ActionOutcome.SUCCESSFUL,
                ActionOutcome.BLOCKED,
                ActionOutcome.FAILED);
        assertThat(ActionKind.values()).containsExactly(
                ActionKind.BLEED,
                ActionKind.HUNT,
                ActionKind.RESCUE,
                ActionKind.DIABLERIE,
                ActionKind.POLITICAL,
                ActionKind.EQUIP,
                ActionKind.RECRUIT,
                ActionKind.EMPLOY,
                ActionKind.ENTER_COMBAT,
                ActionKind.OTHER);
        assertThat(EntityType.ACTION_EFFECT).isNotNull();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity effectEntity = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(effectEntity)
                .build();

        View mapped = Views.instance().get(game, effectEntity);
        assertThat(mapped).isInstanceOf(ActionEffectView.class);
    }

    @Test
    void shouldBuildAttachReconcileAndReadAllActionEffectViewAccessors() {
        GameActionDefinition modDef = GameActionDefinitionBuilder.create("test_conditioning")
                .name("Conditioning")
                .modifier()
                .build();
        GameActionDefinition reactDef = GameActionDefinitionBuilder.create("test_wake")
                .name("Wake")
                .reaction()
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(modDef, reactDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity vampE = EntityUtils.card("200001", Region.READY, p1.id());
        Entity targetVampE = EntityUtils.card("200002", Region.READY, p2.id());
        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(vampE)
                .entity(targetVampE)
                .entity(actionE)
                .build();

        UUID effectId = UUID.randomUUID();
        ActionEffectView fullEffect = ActionEffectView.builder(game)
                .id(effectId)
                .actionId(actionE.id())
                .gameActionId("test_conditioning")
                .cardId("100401")
                .effectKind(GameActionType.MODIFIER)
                .subjectId(vampE.id())
                .effectPlayerId(p1.id())
                .effectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                .blockAttempt(2)
                .index(3)
                .attribute(Attributes.TARGET_MINION, targetVampE.id())
                .build();

        ActionView actionView = game.getView(actionE.id(), ActionView.class);
        GameView gameView = game.view();

        assertThat(fullEffect.id()).isEqualTo(effectId);
        assertThat(fullEffect.owner()).isSameAs(gameView);
        assertThat(fullEffect.controller()).isSameAs(gameView);
        assertThat(fullEffect.gameActionId()).isEqualTo("test_conditioning");
        assertThat(fullEffect.definition()).isSameAs(modDef);
        assertThat(fullEffect.cardId()).isEqualTo("100401");
        assertThat(fullEffect.optionalCardId()).contains("100401");
        assertThat(fullEffect.effectKind()).isEqualTo(GameActionType.MODIFIER);
        assertThat(fullEffect.subjectId()).contains(vampE.id());
        assertThat(fullEffect.subject()).contains(game.getView(vampE.id()));
        assertThat(fullEffect.effectPlayerId()).contains(p1.id());
        assertThat(fullEffect.effectPlayer()).contains(game.getView(p1.id(), PlayerView.class));
        assertThat(fullEffect.effectLevel()).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(fullEffect.blockAttempt()).isEqualTo(2);
        assertThat(fullEffect.index()).isEqualTo(3);
        assertThat(fullEffect.action()).contains(actionView);
        assertThat(fullEffect.mandatoryId(Attributes.TARGET_MINION)).isEqualTo(targetVampE.id());
        assertThat(fullEffect.optionalString(Attributes.REGION)).isEmpty();
        assertThat(fullEffect.get(Attributes.REGION)).isNull();
        assertThat(actionView.attachedViews()).containsExactly(fullEffect);

        ActionEffectView defaultEffect = ActionEffectView.builder()
                .game(game)
                .actionId(actionE.id())
                .gameActionId("test_wake")
                .build();

        assertThat(defaultEffect.effectKind()).isEqualTo(GameActionType.MODIFIER);
        assertThat(defaultEffect.blockAttempt()).isZero();
        assertThat(defaultEffect.index()).isZero();
        assertThat(defaultEffect.optionalCardId()).isEmpty();
        assertThat(defaultEffect.subjectId()).isEmpty();
        assertThat(defaultEffect.subject()).isEmpty();
        assertThat(defaultEffect.effectPlayerId()).isEmpty();
        assertThat(defaultEffect.effectPlayer()).isEmpty();
        assertThat(defaultEffect.effectLevel()).isEmpty();
        assertThat(defaultEffect.definition()).isSameAs(reactDef);
        assertThat(actionView.attachedViews()).containsExactly(fullEffect, defaultEffect);
    }

    @Test
    void shouldRejectInvalidActionEffectBuilderAndMissingDefinitionInputs() {
        GameActionDefinition modDef = GameActionDefinitionBuilder.create("test_mod")
                .modifier()
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(modDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .build();
        Entity rawWithoutDefId = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(actionE)
                .entity(rawWithoutDefId)
                .build();

        assertThatThrownBy(() -> ActionEffectView.builder().build())
                .isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .gameActionId("test_mod")
                .build())
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionId(actionE.id())
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionId(actionE.id())
                .gameActionId("   ")
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionId(actionE.id())
                .gameActionId("unknown_definition")
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionId(p1.id())
                .gameActionId("test_mod")
                .build())
                .isInstanceOf(EngineInvalidArgumentException.class);

        ActionEffectView invalidEffectView = game.getView(rawWithoutDefId.id(), ActionEffectView.class);
        assertThatThrownBy(invalidEffectView::definition)
                .isInstanceOf(EngineNoSuchElementException.class);
    }

    @Test
    void shouldPreserveStateAcrossJsonRoundTripAndReconcileWithoutMutatingAttributes() {
        GameActionDefinition modDef = GameActionDefinitionBuilder.create("test_roundtrip_mod")
                .name("Roundtrip Modifier")
                .modifier()
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(modDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity vampE = EntityUtils.card("200001", Region.READY, p1.id());
        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(vampE)
                .entity(actionE)
                .build();

        ActionEffectView effect = ActionEffectView.builder(game)
                .actionId(actionE.id())
                .gameActionId("test_roundtrip_mod")
                .cardId("100617")
                .effectKind(GameActionType.MODIFIER)
                .subjectId(vampE.id())
                .effectPlayerId(p1.id())
                .effectLevel(Attributes.EFFECT_LEVEL_INFERIOR)
                .blockAttempt(1)
                .index(0)
                .attribute(Attributes.TARGET_PLAYER, p1.id())
                .build();

        Map<String, String> originalAttributes = Map.copyOf(game.getEntity(effect.id()).attributes());
        String json = game.toJson();

        Game reloaded = new Game.Builder()
                .environment(env)
                .fromJson(json)
                .build();
        reloaded.reconcile();

        ActionView reloadedAction = reloaded.getView(actionE.id(), ActionView.class);
        ActionEffectView reloadedEffect = reloaded.getView(effect.id(), ActionEffectView.class);

        assertThat(reloadedEffect.definition()).isSameAs(modDef);
        assertThat(reloadedEffect.action()).contains(reloadedAction);
        assertThat(reloadedAction.attachedViews()).containsExactly(reloadedEffect);
        assertThat(reloaded.getEntity(effect.id()).attributes()).isEqualTo(originalAttributes);
    }
}
