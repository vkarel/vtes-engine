package net.vekn.vtes.effects;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionEffectsTest {

    @Test
    void shouldValidateAndExposeActionResolutionEffect() {
        ActionEffectConsumer consumer = (game, action, effectView) -> {};
        ActionResolutionEffect effect = new ActionResolutionEffect(ActionResolutionTiming.ON_FAILURE, consumer);

        assertThat(effect.timing()).isEqualTo(ActionResolutionTiming.ON_FAILURE);
        assertThat(effect.effect()).isSameAs(consumer);

        assertThatThrownBy(() -> new ActionResolutionEffect(null, consumer))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ActionResolutionEffect(ActionResolutionTiming.ON_SUCCESS, null))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    void shouldEvaluateConditionalActionAttributeEffectDynamicallyOnActionView() {
        assertThatThrownBy(() -> ConditionalActionAttributeEffect.delta(null, 1, "bad", null))
                .isInstanceOf(NullPointerException.class);
        assertThatThrownBy(() -> new ConditionalActionAttributeEffect(Attributes.BLEED_AMOUNT, null, "bad", null, null))
                .isInstanceOf(NullPointerException.class);

        UUID targetPlayerP2 = UUID.randomUUID();
        ConditionalActionAttributeEffect unconditional = new ConditionalActionAttributeEffect(
                Attributes.BLEED_AMOUNT, v -> v + 1, "+1 unconditional", null, null);
        ConditionalActionAttributeEffect conditional = ConditionalActionAttributeEffect.delta(
                Attributes.BLEED_AMOUNT,
                1,
                "+1 vs P2",
                (game, action, effectView) -> action.optionalId(Attributes.TARGET_PLAYER)
                        .map(targetPlayerP2::equals)
                        .orElse(false),
                Attributes.EFFECT_LEVEL_SUPERIOR);

        assertThat(unconditional.test(null)).isTrue();
        assertThat(conditional.test(null)).isFalse();
        assertThat(conditional.alter(null).value()).isEqualTo("1");
        assertThat(conditional.alter(Value.of(" ", "blank")).value()).isEqualTo("1");
        assertThat(conditional.alter(Value.of("abc", "invalid")).value()).isEqualTo("1");
        assertThat(conditional.alter(Value.of("2", "base")).value()).isEqualTo("3");

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = Entity.builder().id(targetPlayerP2).type(EntityType.PLAYER)
                .attribute(Attributes.OWNER, gameId).attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.PLAYER_NAME, "Bob").build();
        Entity p3 = EntityUtils.player("Charles", gameId);
        Entity actionEntity = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.TARGET_PLAYER, p3.id())
                .build();

        GameActionDefinition condDef = GameActionDefinitionBuilder.create("cond_mod")
                .modifier()
                .actionAttributeEffect(conditional)
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(condDef)))
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(p3)
                .entity(actionEntity)
                .build();

        ActionView actionView = game.getView(actionEntity.id(), ActionView.class);
        ActionEffectView inferiorEffect = ActionEffectView.builder(game)
                .actionId(actionView.id())
                .gameActionId("cond_mod")
                .effectLevel(Attributes.EFFECT_LEVEL_INFERIOR)
                .index(0)
                .build();

        // Wrong effectLevel and wrong target player -> base 1
        assertThat(conditional.test(inferiorEffect, actionView)).isFalse();
        assertThat(conditional.test(inferiorEffect, game.getView(p1.id()))).isFalse();
        assertThat(conditional.test(game.getView(p1.id()), actionView)).isFalse();
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // Matching effectLevel & unconditional null condition
        inferiorEffect.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(unconditional.test(inferiorEffect, actionView)).isTrue();
        assertThat(conditional.test(inferiorEffect, actionView)).isFalse();
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // Redirect target player to Bob -> conditional activates (+1 bleed)
        actionView.set(Attributes.TARGET_PLAYER, p2.id());
        assertThat(conditional.test(inferiorEffect, actionView)).isTrue();
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        // Redirect away again -> reverts to 1
        actionView.set(Attributes.TARGET_PLAYER, p3.id());
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
    }

    @Test
    void shouldSupportGameActionDefinitionDefaultsAndBuilderExtensions() {
        GameActionDefinition bare = () -> "bare_action";
        assertThat(bare.cardId()).isEmpty();
        assertThat(bare.actionKind()).isEmpty();
        assertThat(bare.baseStealth()).isZero();
        assertThat(bare.locksActingMinion()).isTrue();
        assertThat(bare.isDirected(null, null)).isFalse();
        assertThat(bare.hasActionResolver()).isFalse();
        bare.resolveAction(null, null);
        assertThat(bare.actionAttributeEffects()).isEmpty();
        assertThat(bare.blockRestrictions()).isEmpty();
        assertThat(bare.resolutionEffects()).isEmpty();
        assertThat(bare.requiresBlockDeclaration()).isFalse();
        bare.onAttach(null, null, null);

        List<String> calls = new ArrayList<>();
        BlockRestrictionPredicate blockerRule = (game, action, effect, minion) -> true;
        ActionEffectConsumer attachFn = (game, action, effect) -> calls.add("attach");

        GameActionDefinition bleedDef = GameActionDefinitionBuilder.create("custom_bleed")
                .cardId("100845")
                .bleed()
                .baseStealth(2)
                .locksActingMinion(false)
                .resolveAction(action -> calls.add("resolve_consumer"))
                .actionDelta(Attributes.BLEED_AMOUNT, 2, "+2 bleed")
                .conditionalActionDelta(Attributes.STEALTH, 1, "+1 stealth", (g, a, e) -> true)
                .forbidsBlock(blockerRule)
                .onActionSuccess((g, a, e) -> calls.add("success"))
                .onActionFailure((g, a, e) -> calls.add("failure"))
                .onActionBlocked((g, a, e) -> calls.add("blocked"))
                .onActionFailedUnblocked((g, a, e) -> calls.add("failed_unblocked"))
                .onActionResolution((g, a, e) -> calls.add("always"))
                .requiresBlock()
                .onAttach(attachFn)
                .build();

        assertThat(bleedDef.cardId()).contains("100845");
        assertThat(bleedDef.actionKind()).contains(ActionKind.BLEED);
        assertThat(bleedDef.baseStealth()).isEqualTo(2);
        assertThat(bleedDef.locksActingMinion()).isFalse();
        assertThat(bleedDef.isDirected(null, null)).isTrue();
        assertThat(bleedDef.hasActionResolver()).isTrue();
        bleedDef.resolveAction(null, null);
        bleedDef.onAttach(null, null, null);
        assertThat(calls).containsExactly("resolve_consumer", "attach");
        assertThat(bleedDef.actionAttributeEffects()).hasSize(2);
        assertThat(bleedDef.blockRestrictions()).containsExactly(blockerRule);
        assertThat(bleedDef.resolutionEffects()).extracting(ActionResolutionEffect::timing).containsExactly(
                ActionResolutionTiming.ON_SUCCESS,
                ActionResolutionTiming.ON_FAILURE,
                ActionResolutionTiming.ON_BLOCKED,
                ActionResolutionTiming.ON_FAILED_UNBLOCKED,
                ActionResolutionTiming.ALWAYS);
        assertThat(bleedDef.requiresBlockDeclaration()).isTrue();

        GameActionDefinition huntDef = GameActionDefinitionBuilder.create("custom_hunt").hunt().build();
        assertThat(huntDef.actionKind()).contains(ActionKind.HUNT);
        assertThat(huntDef.baseStealth()).isEqualTo(1);
        assertThat(huntDef.isDirected(null, null)).isFalse();

        GameActionDefinition rescueDef = GameActionDefinitionBuilder.create("custom_rescue")
                .rescue()
                .resolveAction((g, a) -> calls.add("rescue_bi"))
                .requiresBlock(false)
                .build();
        assertThat(rescueDef.actionKind()).contains(ActionKind.RESCUE);
        assertThat(rescueDef.requiresBlockDeclaration()).isFalse();
        rescueDef.resolveAction(null, null);
        assertThat(calls).contains("rescue_bi");

        GameActionDefinition diablerieDef = GameActionDefinitionBuilder.create("custom_diab")
                .diablerie()
                .directed((g, a) -> a != null)
                .actionAttributeEffects(List.of(NumericAttributeEffect.delta(Attributes.DAMAGE, 1, "+1 dmg")))
                .build();
        assertThat(diablerieDef.actionKind()).contains(ActionKind.DIABLERIE);
        assertThat(diablerieDef.isDirected(null, null)).isFalse();
        assertThat(diablerieDef.actionAttributeEffects()).hasSize(1);

        GameActionDefinition useDef = GameActionDefinitionBuilder.create("plain_use")
                .use()
                .actionKind(ActionKind.POLITICAL)
                .build();
        assertThat(useDef.locksActingMinion()).isFalse();

        // Test default isDirected heuristic against GameActionView targets
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity vampP1 = EntityUtils.card("200001", Region.READY, p1.id());
        Entity vampP2 = EntityUtils.card("200002", Region.TORPOR, p2.id());
        Entity selfGaE = Entity.builder().type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, p1.id()).attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.GAME_ACTION_ID, "custom_rescue")
                .attribute(Attributes.TARGET_PLAYER, p1.id())
                .attribute(Attributes.TARGET_MINION, vampP1.id()).build();
        Entity crossPlayerGaE = Entity.builder().type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, p1.id()).attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.GAME_ACTION_ID, "custom_rescue")
                .attribute(Attributes.TARGET_PLAYER, p2.id()).build();
        Entity crossMinionGaE = Entity.builder().type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, p1.id()).attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.GAME_ACTION_ID, "custom_rescue")
                .attribute(Attributes.TARGET_MINION, vampP2.id()).build();
        Entity missingTargetGaE = Entity.builder().type(EntityType.GAME_ACTION)
                .attribute(Attributes.OWNER, p1.id()).attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.GAME_ACTION_ID, "custom_rescue")
                .attribute(Attributes.TARGET, UUID.randomUUID()).build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(rescueDef, diablerieDef)))
                .build();
        Game game = new Game.Builder().environment(env).id(gameId)
                .entity(gameEntity).entity(p1).entity(p2).entity(vampP1).entity(vampP2)
                .entity(selfGaE).entity(crossPlayerGaE).entity(crossMinionGaE).entity(missingTargetGaE)
                .build();

        assertThat(rescueDef.isDirected(game, game.getView(selfGaE.id(), GameActionView.class))).isFalse();
        assertThat(rescueDef.isDirected(game, game.getView(crossPlayerGaE.id(), GameActionView.class))).isTrue();
        assertThat(rescueDef.isDirected(game, game.getView(crossMinionGaE.id(), GameActionView.class))).isTrue();
        assertThat(rescueDef.isDirected(game, game.getView(missingTargetGaE.id(), GameActionView.class))).isFalse();
        assertThat(diablerieDef.isDirected(game, game.getView(selfGaE.id(), GameActionView.class))).isTrue();
    }

    @Test
    void shouldPropagateCardIdInCardBuilderAndCheckStandardCards() {
        Card multiModeCard = CardBuilder.create("990001")
                .name("Test Multi-Mode Modifier")
                .type("Action Modifier")
                .gameAction(GameActionDefinitionBuilder.create().modifier())
                .gameAction(GameActionDefinitionBuilder.create().modifier())
                .gameAction(GameActionDefinitionBuilder.create("explicit_id").cardId("override").modifier())
                .build();

        assertThat(multiModeCard.definedGameActions())
                .extracting(GameActionDefinition::cardId)
                .containsExactly(
                        java.util.Optional.of("990001"),
                        java.util.Optional.of("990001"),
                        java.util.Optional.of("override"));

        Cards standardCards = StandardCards.create();
        Card conditioning = standardCards.byId("100401");
        assertThat(conditioning.definedGameActions())
                .isNotEmpty()
                .allSatisfy(def -> assertThat(def.cardId()).contains("100401"));
    }

    @Test
    void shouldScopeInterceptByAttemptAndBlockerAndExcludePermanentCardEffects() {
        GameActionDefinition reactionDef = GameActionDefinitionBuilder.create("scoped_reaction")
                .reaction()
                .actionAttributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, 1, "+1 inf intercept", Attributes.EFFECT_LEVEL_INFERIOR))
                .actionAttributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, 2, "+2 sup intercept", Attributes.EFFECT_LEVEL_SUPERIOR))
                .actionDelta(Attributes.BLEED_AMOUNT, -1, "-1 bleed")
                .build();
        GameActionDefinition stealthDef = GameActionDefinitionBuilder.create("stealth_mod")
                .modifier()
                .actionDelta(Attributes.STEALTH, 1, "+1 stealth")
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(reactionDef, stealthDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity actorE = EntityUtils.card("200001", Region.READY, p1.id());
        Entity blocker1E = EntityUtils.card("200002", Region.READY, p2.id());
        Entity blocker2E = EntityUtils.card("200003", Region.READY, p2.id());
        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.BLOCK_ATTEMPT, 1)
                .attribute(Attributes.BLOCKING_MINION, blocker1E.id())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(actorE)
                .entity(blocker1E)
                .entity(blocker2E)
                .entity(actionE)
                .build();

        ActionView actionView = game.getView(actionE.id(), ActionView.class);

        // Attach Heart of the City CARD_ID ("100904") which has permanent card.attributeEffects() for bleedAmount
        ActionEffectView reactionEffect = ActionEffectView.builder(game)
                .actionId(actionView.id())
                .gameActionId("scoped_reaction")
                .cardId("100904")
                .effectKind(GameActionType.REACTION)
                .subjectId(blocker1E.id())
                .effectPlayerId(p2.id())
                .effectLevel(Attributes.EFFECT_LEVEL_INFERIOR)
                .blockAttempt(1)
                .index(0)
                .build();
        ActionEffectView stealthEffect = ActionEffectView.builder(game)
                .actionId(actionView.id())
                .gameActionId("stealth_mod")
                .effectKind(GameActionType.MODIFIER)
                .subjectId(actorE.id())
                .effectPlayerId(p1.id())
                .blockAttempt(1)
                .index(1)
                .build();

        // Direct effect on ActionEffectView is included; Heart of the City permanent card effects are excluded
        assertThat(reactionEffect.providedAttributeEffects(actionView))
                .extracting(AttributeEffect::attribute)
                .containsExactly(Attributes.INTERCEPT, Attributes.BLEED_AMOUNT);
        assertThat(actionView.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();
        assertThat(actionView.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);

        // Switching to blocker2 on the same attempt disables blocker1's intercept while retaining bleed/stealth
        actionView.set(Attributes.BLOCKING_MINION, blocker2E.id());
        assertThat(actionView.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();
        assertThat(actionView.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);

        // Restoring blocker1 but incrementing BLOCK_ATTEMPT to 2 invalidates attempt-1 intercept
        actionView.set(Attributes.BLOCKING_MINION, blocker1E.id());
        actionView.set(Attributes.BLOCK_ATTEMPT, 2);
        assertThat(actionView.integerValue(Attributes.INTERCEPT, 0).value()).isZero();

        // Clearing BLOCKING_MINION yields no intercept, while STEALTH and BLEED_AMOUNT remain active
        actionView.set(Attributes.BLOCKING_MINION, (UUID) null);
        actionView.set(Attributes.BLOCK_ATTEMPT, 1);
        assertThat(actionView.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        assertThat(actionView.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();
        assertThat(stealthEffect.providedAttributeEffects(actionView)).hasSize(1);
    }
}
