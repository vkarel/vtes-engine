package net.vekn.vtes.views;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.standard.StandardGameActions;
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
                ActionState.AS_THE_ACTION_IS_ANNOUNCED,
                ActionState.MODIFY_ACTION,
                ActionState.SELECT_BLOCKERS,
                ActionState.BLOCK_ATTEMPT,
                ActionState.ACTION_BLOCKED,
                ActionState.BLOCKS_DECLINED,
                ActionState.REFERENDUM,
                ActionState.IN_COMBAT,
                ActionState.POST_BLOCK,
                ActionState.POST_ACTION,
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
        ActionEffectDefinition modEffectDef = ActionEffectDefinition.modifier("test_conditioning").build();
        ActionEffectDefinition reactEffectDef = ActionEffectDefinition.reaction("test_wake").build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(modEffectDef, reactEffectDef)))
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
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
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
                .actionEffectDefinitionId("test_conditioning")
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
        assertThat(fullEffect.actionEffectDefinitionId()).isEqualTo("test_conditioning");
        assertThat(fullEffect.definition()).isSameAs(modEffectDef);
        assertThat(fullEffect.isLimitedBleed()).isFalse();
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
        assertThat(fullEffect.action()).isSameAs(actionView);
        assertThat(fullEffect.mandatoryId(Attributes.TARGET_MINION)).isEqualTo(targetVampE.id());
        assertThat(fullEffect.optionalString(Attributes.REGION)).isEmpty();
        assertThat(fullEffect.get(Attributes.REGION)).isNull();
        assertThat(actionView.attachedViews()).containsExactly(fullEffect);

        ActionEffectView defaultEffect = ActionEffectView.builder()
                .game(game)
                .actionId(actionE.id())
                .actionEffectDefinitionId("test_wake")
                .build();

        assertThat(defaultEffect.effectKind()).isEqualTo(GameActionType.REACTION);
        assertThat(defaultEffect.blockAttempt()).isZero();
        assertThat(defaultEffect.index()).isZero();
        assertThat(defaultEffect.optionalCardId()).isEmpty();
        assertThat(defaultEffect.subjectId()).isEmpty();
        assertThat(defaultEffect.subject()).isEmpty();
        assertThat(defaultEffect.effectPlayerId()).isEmpty();
        assertThat(defaultEffect.effectPlayer()).isEmpty();
        assertThat(defaultEffect.effectLevel()).isEmpty();
        assertThat(defaultEffect.definition()).isSameAs(reactEffectDef);
        assertThat(actionView.attachedViews()).containsExactly(fullEffect, defaultEffect);
    }

    @Test
    void shouldRejectInvalidActionEffectBuilderAndMissingDefinitionInputs() {
        ActionEffectDefinition modEffectDef = ActionEffectDefinition.modifier("test_mod").build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(modEffectDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
                .build();
        Entity rawWithoutDefId = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .build();

        Entity rawBlankDefId = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ATTACHED_TO, actionE.id())
                .attribute(Attributes.ACTION_EFFECT_DEFINITION_ID, "  ")
                .attribute(Attributes.EFFECT_KIND, GameActionType.MODIFIER)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(actionE)
                .entity(rawWithoutDefId)
                .entity(rawBlankDefId)
                .build();

        assertThatThrownBy(() -> ActionEffectView.builder().build())
                .isInstanceOf(IllegalStateException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionEffectDefinitionId("test_mod")
                .build())
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionId(actionE.id())
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionId(actionE.id())
                .actionEffectDefinitionId("   ")
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionId(actionE.id())
                .actionEffectDefinitionId("unknown_definition")
                .build())
                .isInstanceOf(EngineNoSuchElementException.class);

        assertThatThrownBy(() -> ActionEffectView.builder(game)
                .actionId(p1.id())
                .actionEffectDefinitionId("test_mod")
                .build())
                .isInstanceOf(EngineInvalidArgumentException.class);

        ActionEffectView invalidEffectView = game.getView(rawWithoutDefId.id(), ActionEffectView.class);
        assertThatThrownBy(invalidEffectView::definition)
                .isInstanceOf(EngineNoSuchElementException.class);
        assertThatThrownBy(invalidEffectView::reconcile)
                .isInstanceOf(EngineNoSuchElementException.class);
        assertThatThrownBy(invalidEffectView::action)
                .isInstanceOf(EngineNoSuchElementException.class);
        assertThatThrownBy(invalidEffectView::effectKind)
                .isInstanceOf(EngineNoSuchElementException.class);

        ActionEffectView blankEffectView = game.getView(rawBlankDefId.id(), ActionEffectView.class);
        assertThatThrownBy(blankEffectView::reconcile)
                .isInstanceOf(EngineNoSuchElementException.class);
        assertThatThrownBy(blankEffectView::definition)
                .isInstanceOf(EngineNoSuchElementException.class);
    }

    @Test
    void shouldPreserveStateAcrossJsonRoundTripAndReconcileWithoutMutatingAttributes() {
        ActionEffectDefinition modEffectDef = ActionEffectDefinition.modifier("test_roundtrip_mod").build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(modEffectDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity vampE = EntityUtils.card("200001", Region.READY, p1.id());
        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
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
                .actionEffectDefinitionId("test_roundtrip_mod")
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

        assertThat(reloadedEffect.definition()).isSameAs(modEffectDef);
        assertThat(reloadedEffect.action()).isSameAs(reloadedAction);
        assertThat(reloadedAction.attachedViews()).containsExactly(reloadedEffect);
        assertThat(reloaded.getEntity(effect.id()).attributes()).isEqualTo(originalAttributes);
    }

    @Test
    void shouldCreateActionEffectFromGameActionAndReadLimitedBleedFromAttributes() {
        ActionEffectDefinition limitedEffectDef = ActionEffectDefinition.modifier("test_limited")
                .limitedBleed()
                .build();
        GameActionDefinition dummyGaDef = GameActionDefinitionBuilder.create("dummy_play")
                .name("Dummy Play")
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(dummyGaDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(limitedEffectDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity vampE = EntityUtils.card("200001", Region.READY, p1.id());
        Entity playedCardE = EntityUtils.card("100401", Region.AS_IS_PLAYED, p1.id());
        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
                .attribute(Attributes.ACTING_MINION, vampE.id())
                .attribute(Attributes.ACTING_PLAYER, p1.id())
                .attribute(Attributes.ACTION_KIND, ActionKind.BLEED)
                .attribute(Attributes.DIRECTED, true)
                .build();
        Entity gaE = Entity.builder()
                .type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.GAME_ACTION_ID, "dummy_play")
                .attribute(Attributes.PROVIDER, playedCardE.id())
                .attribute(Attributes.SUBJECT, vampE.id())
                .attribute(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR)
                .attribute(Attributes.AMOUNT, 2)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(vampE)
                .entity(playedCardE)
                .entity(actionE)
                .entity(gaE)
                .build();
        game.reconcile();

        ActionView action = game.getView(actionE.id(), ActionView.class);
        GameActionView gaView = game.getView(gaE.id(), GameActionView.class);
        ActionEffectView created = ActionEffectView.createFrom(game, action, gaView, limitedEffectDef);

        assertThat(created.actionEffectDefinitionId()).isEqualTo("test_limited");
        assertThat(created.optionalString(Attributes.GAME_ACTION_ID)).isEmpty();
        assertThat(created.isLimitedBleed()).isTrue();
        assertThat(created.effectKind()).isEqualTo(GameActionType.MODIFIER);
        assertThat(created.cardId()).isEqualTo("100401");
        assertThat(created.optionalId(Attributes.SOURCE_CARD)).contains(playedCardE.id());
        assertThat(created.optionalInteger(Attributes.AMOUNT)).contains(2);
    }
}
