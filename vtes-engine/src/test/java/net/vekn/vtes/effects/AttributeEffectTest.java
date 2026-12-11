package net.vekn.vtes.effects;

import net.vekn.vtes.effects.definitions.ActionContextCondition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.standard.StandardGameActions;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AttributeEffectTest {

    @Test
    void shouldApplyNumericDeltaEffect() {
        NumericAttributeEffect effect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed from Computer Hacking");

        assertThat(effect.attribute()).isEqualTo(Attributes.BLEED_AMOUNT);
        assertThat(effect.appliesTo(Attributes.BLEED_AMOUNT)).isTrue();
        assertThat(effect.appliesTo(Attributes.STEALTH)).isFalse();

        Value<String> base = Value.of("1", "Base bleed");
        Value<String> altered = effect.alter(base);

        assertThat(altered.value()).isEqualTo("2");
        assertThat(altered.description()).containsExactly("Base bleed", "+1 bleed from Computer Hacking");
    }

    @Test
    void shouldHandleNullBaseValueInNumericEffect() {
        NumericAttributeEffect effect = NumericAttributeEffect.delta(Attributes.STEALTH, 2, "+2 stealth");

        Value<String> altered = effect.alter(null);

        assertThat(altered.value()).isEqualTo("2");
        assertThat(altered.description()).containsExactly("+2 stealth");
    }

    @Test
    void shouldSupportCustomAttributeEffect() {
        AttributeEffect effect = current -> current.alter(current.value() + " [Modified]", "Custom modifier");

        assertThat(effect.attribute()).isNull();
        assertThat(effect.appliesTo(Attributes.DAMAGE)).isTrue();

        Value<String> base = Value.of("Normal", "Base");
        Value<String> altered = effect.alter(base);

        assertThat(altered.value()).isEqualTo("Normal [Modified]");
        assertThat(altered.description()).containsExactly("Base", "Custom modifier");
    }

    @Test
    void shouldFilterByTargetViewCondition() {
        NumericAttributeEffect conditionalEffect = NumericAttributeEffect.delta(
                Attributes.INTERCEPT,
                1,
                "+1 intercept if ready",
                view -> !view.optionalBoolean(Attributes.LOCKED, false)
        );

        assertThat(conditionalEffect.appliesTo(Attributes.INTERCEPT)).isTrue();
    }

    @Test
    void shouldSupportEffectLevelMarkerOnNumericAttributeEffect() {
        NumericAttributeEffect inferior = NumericAttributeEffect.delta(
                Attributes.BLEED_AMOUNT,
                1,
                "+1 bleed",
                Attributes.EFFECT_LEVEL_INFERIOR
        );
        NumericAttributeEffect superiorConditional = NumericAttributeEffect.delta(
                Attributes.BLEED_AMOUNT,
                2,
                "+2 bleed if ready",
                view -> !view.optionalBoolean(Attributes.LOCKED, false),
                Attributes.EFFECT_LEVEL_SUPERIOR
        );

        assertThat(inferior.effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(inferior.matchesEffectLevel(null)).isFalse();
        assertThat(inferior.appliesTo(Attributes.BLEED_AMOUNT, null, null)).isFalse();

        assertThat(superiorConditional.effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(superiorConditional.matchesEffectLevel(null)).isFalse();
    }

    @Test
    void shouldComposeWhenAndActionContextConditionsForBlockingAttemptScoping() {
        NumericAttributeEffect base = NumericAttributeEffect.delta(
                Attributes.INTERCEPT,
                2,
                "+2 intercept",
                Attributes.EFFECT_LEVEL_SUPERIOR);

        assertThatThrownBy(() -> base.when(null)).isInstanceOf(NullPointerException.class);
        ActionContextCondition hasBlocker = ActionContextCondition.hasBlockingMinion();
        assertThatThrownBy(() -> hasBlocker.and(null)).isInstanceOf(NullPointerException.class);

        AttributeEffect scoped = base.when(ActionContextCondition.matchesCurrentBlockAttempt());
        assertThat(scoped.attribute()).isEqualTo(Attributes.INTERCEPT);
        assertThat(scoped.effectLevel()).isEqualTo(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(scoped.alter(Value.of("1", "base")).value()).isEqualTo("3");
        assertThat(scoped.test(null)).isFalse();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity blocker1 = EntityUtils.card("200001", Region.READY, p1.id());
        Entity blocker2 = EntityUtils.card("200002", Region.READY, p1.id());
        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
                .build();
        ActionEffectDefinition dummyEffectDef = ActionEffectDefinition.reaction("dummy").build();
        GameActionDefinition dummyDef = GameActionDefinitionBuilder.create("dummy")
                .reaction(dummyEffectDef)
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(dummyDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(dummyEffectDef)))
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(p1)
                .entity(blocker1)
                .entity(blocker2)
                .entity(actionE)
                .build();

        ActionView action = game.getView(actionE.id(), ActionView.class);
        ActionEffectView reactionEffect = ActionEffectView.builder(game)
                .actionId(action.id())
                .actionEffectDefinitionId("dummy")
                .effectKind(GameActionType.REACTION)
                .subjectId(blocker1.id())
                .effectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                .blockAttempt(1)
                .build();
        ActionEffectView genericSubjectEffect = ActionEffectView.builder(game)
                .actionId(action.id())
                .actionEffectDefinitionId("dummy")
                .effectKind(GameActionType.REACTION)
                .effectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                .blockAttempt(1)
                .index(1)
                .build();

        // Missing blocker -> false for both hasBlockingMinion and matchesCurrentBlockAttempt
        assertThat(ActionContextCondition.hasBlockingMinion().test(game, null, reactionEffect)).isFalse();
        assertThat(ActionContextCondition.hasBlockingMinion().test(game, action, reactionEffect)).isFalse();
        assertThat(ActionContextCondition.matchesCurrentBlockAttempt().test(game, null, reactionEffect)).isFalse();
        assertThat(ActionContextCondition.matchesCurrentBlockAttempt().test(game, action, null)).isFalse();
        assertThat(ActionContextCondition.matchesCurrentBlockAttempt().test(game, action, reactionEffect)).isFalse();
        assertThat(scoped.test(reactionEffect, action)).isFalse();
        assertThat(scoped.test(game.getView(p1.id()), action)).isFalse();
        assertThat(scoped.test(reactionEffect, game.getView(p1.id()))).isFalse();

        // Set blocker1 without positive attempt -> matches hasBlockingMinion, fails blockAttempt <= 0
        action.set(Attributes.BLOCKING_MINION, blocker1.id());
        assertThat(ActionContextCondition.hasBlockingMinion().test(game, action, reactionEffect)).isTrue();
        assertThat(scoped.test(reactionEffect, action)).isFalse();

        // Positive matching attempt and matching blocker -> true; wrong effectLevel -> delegate fails -> false
        action.set(Attributes.BLOCK_ATTEMPT, 1);
        assertThat(scoped.test(reactionEffect, action)).isTrue();
        assertThat(scoped.test(genericSubjectEffect, action)).isTrue();
        assertThat(ActionContextCondition.hasBlockingMinion()
                .and(ActionContextCondition.matchesCurrentBlockAttempt())
                .test(game, action, reactionEffect)).isTrue();

        reactionEffect.setEffectLevel(Attributes.EFFECT_LEVEL_INFERIOR);
        assertThat(scoped.test(reactionEffect, action)).isFalse();
        reactionEffect.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);

        // Wrong blocker -> fails for subject-bound reaction, still passes for subject-less effect
        action.set(Attributes.BLOCKING_MINION, blocker2.id());
        assertThat(scoped.test(reactionEffect, action)).isFalse();
        assertThat(scoped.test(genericSubjectEffect, action)).isTrue();

        // Incremented attempt -> fails
        action.set(Attributes.BLOCKING_MINION, blocker1.id());
        action.set(Attributes.BLOCK_ATTEMPT, 2);
        assertThat(scoped.test(reactionEffect, action)).isFalse();
        assertThat(ActionContextCondition.hasBlockingMinion()
                .and(ActionContextCondition.matchesCurrentBlockAttempt())
                .test(game, action, reactionEffect)).isFalse();
    }
}

