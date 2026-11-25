package net.vekn.vtes.effects;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.Value;
import net.vekn.vtes.views.View;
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

        ActionEffectDefinition condEffectDef = ActionEffectDefinition.modifier("cond_mod")
                .attributeEffect(conditional)
                .build();
        GameActionDefinition condDef = GameActionDefinitionBuilder.create("cond_mod")
                .modifier(condEffectDef)
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(condDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(condEffectDef)))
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
                .actionEffectDefinitionId("cond_mod")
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
        ActionEffectDefinition reactionEffectDef = ActionEffectDefinition.reaction("scoped_reaction")
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, 1, "+1 inf intercept", Attributes.EFFECT_LEVEL_INFERIOR))
                .attributeEffect(NumericAttributeEffect.delta(
                        Attributes.INTERCEPT, 2, "+2 sup intercept", Attributes.EFFECT_LEVEL_SUPERIOR))
                .delta(Attributes.BLEED_AMOUNT, -1, "-1 bleed")
                .build();
        ActionEffectDefinition stealthEffectDef = ActionEffectDefinition.modifier("stealth_mod")
                .delta(Attributes.STEALTH, 1, "+1 stealth")
                .build();
        ActionEffectDefinition interceptPenaltyModEffectDef = ActionEffectDefinition.modifier("intercept_penalty_mod")
                .delta(Attributes.INTERCEPT, -1, "-1 intercept from modifier")
                .build();
        GameActionDefinition reactionDef = GameActionDefinitionBuilder.create("scoped_reaction")
                .reaction(reactionEffectDef)
                .build();
        GameActionDefinition stealthDef = GameActionDefinitionBuilder.create("stealth_mod")
                .modifier(stealthEffectDef)
                .build();
        GameActionDefinition interceptPenaltyModDef = GameActionDefinitionBuilder.create("intercept_penalty_mod")
                .modifier(interceptPenaltyModEffectDef)
                .build();
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(
                        List.of(reactionDef, stealthDef, interceptPenaltyModDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(
                        List.of(reactionEffectDef, stealthEffectDef, interceptPenaltyModEffectDef)))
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
                .actionEffectDefinitionId("scoped_reaction")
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
                .actionEffectDefinitionId("stealth_mod")
                .effectKind(GameActionType.MODIFIER)
                .subjectId(actorE.id())
                .effectPlayerId(p1.id())
                .blockAttempt(1)
                .index(1)
                .build();
        ActionEffectView interceptPenaltyMod = ActionEffectView.builder(game)
                .actionId(actionView.id())
                .actionEffectDefinitionId("intercept_penalty_mod")
                .effectKind(GameActionType.MODIFIER)
                .subjectId(actorE.id())
                .effectPlayerId(p1.id())
                .blockAttempt(1)
                .index(2)
                .build();

        // Direct effect on ActionEffectView is included; Heart of the City permanent card effects are excluded
        assertThat(reactionEffect.providedAttributeEffects(actionView))
                .extracting(AttributeEffect::attribute)
                .containsExactly(Attributes.INTERCEPT, Attributes.BLEED_AMOUNT);
        assertThat(actionView.integerValue(Attributes.INTERCEPT, 0).value()).isZero(); // +1 reaction -1 modifier
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();
        assertThat(actionView.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);

        // Switching to blocker2 on the same attempt disables blocker1's reaction while keeping modifier -1 intercept
        actionView.set(Attributes.BLOCKING_MINION, blocker2E.id());
        assertThat(actionView.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(-1);
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();
        assertThat(actionView.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);

        // Restoring blocker1 but incrementing BLOCK_ATTEMPT to 2 invalidates attempt-1 reaction, keeps modifier -1
        actionView.set(Attributes.BLOCKING_MINION, blocker1E.id());
        actionView.set(Attributes.BLOCK_ATTEMPT, 2);
        assertThat(actionView.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(-1);

        // Clearing BLOCKING_MINION disables both reaction and modifier intercept, while STEALTH and BLEED_AMOUNT remain active
        actionView.set(Attributes.BLOCKING_MINION, (UUID) null);
        actionView.set(Attributes.BLOCK_ATTEMPT, 1);
        assertThat(actionView.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        assertThat(actionView.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);
        assertThat(actionView.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isZero();
        assertThat(stealthEffect.providedAttributeEffects(actionView)).hasSize(1);
        assertThat(interceptPenaltyMod.providedAttributeEffects(actionView)).hasSize(1);
    }

    @Test
    void shouldEnforceOncePerActionLimitedBleedModifiersAndSurviveSerialization() {
        ActionEffectDefinition condEffect = ActionEffectDefinition.modifier("991001")
                .limitedBleed()
                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed (limited)")
                .build();
        ActionEffectDefinition bondEffect = ActionEffectDefinition.modifier("991002")
                .limitedBleed(false)
                .limitedBleed()
                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed (limited)")
                .build();
        ActionEffectDefinition cmdEffect = ActionEffectDefinition.modifier("991003")
                .limitedBleed(false)
                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed (unlimited)")
                .build();
        GameActionDefinition condMod = GameActionDefinitionBuilder.create("991001")
                .cardId("991001")
                .modifier(condEffect)
                .build();
        GameActionDefinition bondMod = GameActionDefinitionBuilder.create("991002")
                .cardId("991002")
                .modifier(bondEffect)
                .build();
        GameActionDefinition cmdMod = GameActionDefinitionBuilder.create("991003")
                .cardId("991003")
                .modifier(cmdEffect)
                .build();

        assertThat(condEffect.isLimitedBleed()).isTrue();
        assertThat(bondEffect.isLimitedBleed()).isTrue();
        assertThat(cmdEffect.isLimitedBleed()).isFalse();

        Cards std = StandardCards.create();
        Cards cards = new CardsRepository(java.util.Map.of(
                "200001", std.byId("200001"),
                "991001", CardBuilder.create("991001").name("Lim Bleed A").type("Action Modifier").build(),
                "991002", CardBuilder.create("991002").name("Lim Bleed B").type("Action Modifier").build(),
                "991003", CardBuilder.create("991003").name("Unlim Bleed C").type("Action Modifier").build()));
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(condMod, bondMod, cmdMod)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(condEffect, bondEffect, cmdEffect)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        p1.set(Attributes.PREY, p2.id().toString());
        p2.set(Attributes.PREDATOR, p1.id().toString());
        Entity actorE = EntityUtils.card("200001", Region.READY, p1.id());
        Entity condCardE = EntityUtils.card("991001", Region.HAND, p1.id());
        condCardE.set(Attributes.INDEX, "0");
        Entity cmdCardE = EntityUtils.card("991003", Region.HAND, p1.id());
        cmdCardE.set(Attributes.INDEX, "1");

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(actorE)
                .entity(condCardE)
                .entity(cmdCardE)
                .build();
        game.reconcile();

        ActionView actionView = ActionView.builder(game)
                .actingMinionId(actorE.id())
                .actingPlayerId(p1.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .blockingOrder(List.of(p2.id()))
                .argument(Attributes.TARGET_PLAYER, p2.id())
                .build();
        game.view().set(Attributes.CURRENT_ACTION, actionView.id());
        actionView.set(Attributes.CURRENT_BLOCKING_PLAYER, p2.id());
        actionView.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        actionView.set(Attributes.IMPULSE_PLAYER, p1.id());
        game.view().setWindow(GameWindow.ACTION_DECLARATION);

        // Blank-definition ActionEffectView never invokes definition() and returns isLimitedBleed() == false
        Entity blankEffectE = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ATTACHED_TO, actionView.id())
                .attribute(Attributes.ACTION_EFFECT_DEFINITION_ID, "  ")
                .build();
        game.registerEntity(blankEffectE);
        actionView.reconcile();
        assertThat(game.getView(blankEffectE.id(), ActionEffectView.class).isLimitedBleed()).isFalse();
        assertThat(actionView.hasPlayedLimitedBleedModifier()).isFalse();
        assertThat(CardRequirements.notPlayedLimitedBleedModifier().test(game, game.getView(actorE.id()))).isTrue();
        game.removeEntity(blankEffectE.id());

        View actor = game.getView(actorE.id());
        assertThat(condMod.isUsable(game, actor)).isTrue();
        assertThat(bondMod.isUsable(game, actor)).isTrue();
        assertThat(cmdMod.isUsable(game, actor)).isTrue();

        // Finalize condMod via GameView.newGameAction + handleGameActionFinalize
        GameActionView condPlay = game.view().newGameAction(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(p1.id())
                .actionId("991001")
                .providerId(condCardE.id())
                .subjectId(actorE.id())
                .build());
        game.view().passCancelPriority();
        assertThat(game.handleEvent()).isTrue(); // finalizes condPlay -> attaches LIMITED_BLEED ActionEffectView

        assertThat(actionView.hasPlayedLimitedBleedModifier()).isTrue();
        assertThat(actionView.bleedAmount()).isEqualTo(3);
        assertThat(CardRequirements.notPlayedLimitedBleedModifier().test(game, actor)).isFalse();
        assertThat(condMod.isUsable(game, actor)).isFalse();
        assertThat(bondMod.isUsable(game, actor)).isFalse(); // blocked by (limited) rule even though different cardId
        assertThat(cmdMod.isUsable(game, actor)).isTrue(); // non-limited modifier remains usable

        // Unlimited modifier can still be played afterward
        game.view().newGameAction(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(p1.id())
                .actionId("991003")
                .providerId(cmdCardE.id())
                .subjectId(actorE.id())
                .build());
        game.view().passCancelPriority();
        assertThat(game.handleEvent()).isTrue();
        assertThat(actionView.bleedAmount()).isEqualTo(4);

        // Serialization preserves limited-bleed state
        Game reloaded = new Game.Builder()
                .environment(env)
                .fromJson(game.toJson())
                .build();
        reloaded.reconcile();
        ActionView reloadedAction = reloaded.view().currentAction().orElseThrow();
        View reloadedActor = reloaded.getView(actorE.id());
        assertThat(reloadedAction.hasPlayedLimitedBleedModifier()).isTrue();
        assertThat(bondMod.isUsable(reloaded, reloadedActor)).isFalse();

        // Builder explicit limitedBleed(true) overrides even if definition has isLimitedBleed() == false
        ActionEffectView explicitLimited = ActionEffectView.builder(game)
                .actionId(actionView.id())
                .actionEffectDefinitionId("991003")
                .limitedBleed(true)
                .index(99)
                .build();
        assertThat(explicitLimited.isLimitedBleed()).isTrue();
    }
}
