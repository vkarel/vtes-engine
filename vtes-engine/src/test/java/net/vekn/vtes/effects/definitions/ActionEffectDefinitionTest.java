package net.vekn.vtes.effects.definitions;

import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.StandardGameActions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.ActionResolutionTiming;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionEffectDefinitionTest {

    @Test
    void shouldProvideDefaultsAndSupportModifierAndReactionBuilders() {
        ActionEffectDefinition bare = new ActionEffectDefinition() {
            @Override
            public String id() {
                return "bare_effect";
            }

            @Override
            public GameActionType effectKind() {
                return GameActionType.MODIFIER;
            }
        };
        assertThat(bare.id()).isEqualTo("bare_effect");
        assertThat(bare.effectKind()).isEqualTo(GameActionType.MODIFIER);
        assertThat(bare.attributeEffects()).isEmpty();
        assertThat(bare.blockRestrictions()).isEmpty();
        assertThat(bare.resolutionEffects()).isEmpty();
        assertThat(bare.requiresBlockDeclaration()).isFalse();
        assertThat(bare.isLimitedBleed()).isFalse();
        assertThat(bare.wakesSubject()).isFalse();
        assertThat(bare.ignoresBlockingRestrictions()).isFalse();
        bare.onAttach(null, null, null);

        List<String> calls = new ArrayList<>();
        BlockRestrictionPredicate blockerRule = (game, action, effect, minion) -> true;
        ActionEffectConsumer attachFn = (game, action, effect) -> calls.add("attach");

        ActionEffectDefinition.Builder condBuilder = ActionEffectDefinition.modifier()
                .id("conditioning")
                .limitedBleed()
                .delta(Attributes.BLEED_AMOUNT, 2, "+2 bleed")
                .conditionalDelta(Attributes.STEALTH, 1, "+1 stealth", (g, a, e) -> true)
                .forbidsBlock(blockerRule)
                .onSuccess((g, a, e) -> calls.add("success"))
                .onFailure((g, a, e) -> calls.add("failure"))
                .onBlocked((g, a, e) -> calls.add("blocked"))
                .onFailedUnblocked((g, a, e) -> calls.add("failed_unblocked"))
                .onResolution((g, a, e) -> calls.add("always"))
                .onAttach(attachFn);

        assertThat(condBuilder.id()).isEqualTo("conditioning");
        assertThat(condBuilder.effectKind()).isEqualTo(GameActionType.MODIFIER);

        ActionEffectDefinition cond = condBuilder.build();
        assertThat(cond.id()).isEqualTo("conditioning");
        assertThat(cond.effectKind()).isEqualTo(GameActionType.MODIFIER);
        assertThat(cond.isLimitedBleed()).isTrue();
        assertThat(cond.requiresBlockDeclaration()).isFalse();
        assertThat(cond.attributeEffects()).hasSize(2);
        assertThat(cond.blockRestrictions()).containsExactly(blockerRule);
        assertThat(cond.resolutionEffects()).extracting(ActionResolutionEffect::timing).containsExactly(
                ActionResolutionTiming.ON_SUCCESS,
                ActionResolutionTiming.ON_FAILURE,
                ActionResolutionTiming.ON_BLOCKED,
                ActionResolutionTiming.ON_FAILED_UNBLOCKED,
                ActionResolutionTiming.ALWAYS);
        cond.onAttach(null, null, null);
        assertThat(calls).containsExactly("attach");

        ActionEffectDefinition wake = ActionEffectDefinition.reaction("wake")
                .requiresBlock()
                .wakesSubject()
                .ignoresBlockingRestrictions()
                .attributeEffects(List.of(NumericAttributeEffect.delta(Attributes.INTERCEPT, 1, "+1 intercept")))
                .build();
        assertThat(wake.effectKind()).isEqualTo(GameActionType.REACTION);
        assertThat(wake.requiresBlockDeclaration()).isTrue();
        assertThat(wake.wakesSubject()).isTrue();
        assertThat(wake.ignoresBlockingRestrictions()).isTrue();
        assertThat(wake.attributeEffects()).hasSize(1);

        ActionEffectDefinition noLimit = ActionEffectDefinition.builder("plain")
                .modifier()
                .limitedBleed(false)
                .requiresBlock(false)
                .wakesSubject(false)
                .ignoresBlockingRestrictions(false)
                .build();
        assertThat(noLimit.isLimitedBleed()).isFalse();
        assertThat(noLimit.requiresBlockDeclaration()).isFalse();
        assertThat(noLimit.wakesSubject()).isFalse();
        assertThat(noLimit.ignoresBlockingRestrictions()).isFalse();

        ActionEffectDefinition explicitMod = ActionEffectDefinition.modifier("explicit_mod").build();
        assertThat(explicitMod.id()).isEqualTo("explicit_mod");
        assertThat(explicitMod.effectKind()).isEqualTo(GameActionType.MODIFIER);
    }

    @Test
    void shouldAutomaticallyScopeInterceptEffectsAtBuildTime() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity actorE = EntityUtils.card("200001", Region.READY, p1.id());
        Entity blocker1E = EntityUtils.card("200002", Region.READY, p2.id());
        Entity blocker2E = EntityUtils.card("200003", Region.READY, p2.id());

        ActionEffectDefinition modDef = ActionEffectDefinition.modifier("acheron")
                .delta(Attributes.INTERCEPT, -1, "-1 intercept")
                .build();
        ActionEffectDefinition reactDef = ActionEffectDefinition.reaction("enhanced_senses")
                .delta(Attributes.INTERCEPT, 1, "+1 intercept")
                .build();

        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
                .attribute(Attributes.ACTING_MINION, actorE.id())
                .attribute(Attributes.ACTING_PLAYER, p1.id())
                .attribute(Attributes.BLOCK_ATTEMPT, 1)
                .build();
        Entity modEffectE = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ATTACHED_TO, actionE.id())
                .attribute(Attributes.ACTION_EFFECT_DEFINITION_ID, "acheron")
                .attribute(Attributes.EFFECT_KIND, GameActionType.MODIFIER)
                .attribute(Attributes.SUBJECT, actorE.id())
                .build();
        Entity reactEffectE = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ATTACHED_TO, actionE.id())
                .attribute(Attributes.ACTION_EFFECT_DEFINITION_ID, "enhanced_senses")
                .attribute(Attributes.EFFECT_KIND, GameActionType.REACTION)
                .attribute(Attributes.SUBJECT, blocker1E.id())
                .attribute(Attributes.BLOCK_ATTEMPT, 1)
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(modDef, reactDef)))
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
                .entity(modEffectE)
                .entity(reactEffectE)
                .build();

        ActionView action = game.getView(actionE.id(), ActionView.class);
        ActionEffectView modEffect = game.getView(modEffectE.id(), ActionEffectView.class);
        ActionEffectView reactEffect = game.getView(reactEffectE.id(), ActionEffectView.class);

        AttributeEffect modIntercept = modDef.attributeEffects().getFirst();
        AttributeEffect reactIntercept = reactDef.attributeEffects().getFirst();

        // Without an active blocking minion, neither scoped intercept effect applies
        assertThat(modIntercept.test(modEffect, action)).isFalse();
        assertThat(reactIntercept.test(reactEffect, action)).isFalse();

        // When blocker1 is blocking attempt 1, both apply
        action.set(Attributes.BLOCKING_MINION, blocker1E.id());
        assertThat(modIntercept.test(modEffect, action)).isTrue();
        assertThat(reactIntercept.test(reactEffect, action)).isTrue();

        // When blocker2 blocks on attempt 2, modifier still applies, reaction from attempt 1 does not
        action.set(Attributes.BLOCKING_MINION, blocker2E.id());
        action.set(Attributes.BLOCK_ATTEMPT, 2);
        assertThat(modIntercept.test(modEffect, action)).isTrue();
        assertThat(reactIntercept.test(reactEffect, action)).isFalse();
    }

    @Test
    void shouldScopeTargetedInterceptReactionToTargetMinionAndCurrentBlockAttempt() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity p3 = EntityUtils.player("Charles", gameId);
        Entity actorE = EntityUtils.card("200001", Region.READY, p1.id());
        Entity blocker1E = EntityUtils.card("200002", Region.READY, p2.id());
        Entity blocker2E = EntityUtils.card("200003", Region.READY, p2.id());
        Entity helperE = EntityUtils.card("200004", Region.READY, p3.id());

        ActionEffectDefinition targetedReactDef = ActionEffectDefinition.reaction("tourettes_voice_sup")
                .delta(Attributes.INTERCEPT, 1, "+1 intercept")
                .build();

        Entity actionE = Entity.builder()
                .type(EntityType.ACTION)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
                .attribute(Attributes.ACTING_MINION, actorE.id())
                .attribute(Attributes.ACTING_PLAYER, p1.id())
                .attribute(Attributes.BLOCKING_MINION, blocker1E.id())
                .attribute(Attributes.BLOCK_ATTEMPT, 1)
                .build();
        Entity targetedEffectE = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ATTACHED_TO, actionE.id())
                .attribute(Attributes.ACTION_EFFECT_DEFINITION_ID, "tourettes_voice_sup")
                .attribute(Attributes.EFFECT_KIND, GameActionType.REACTION)
                .attribute(Attributes.SUBJECT, helperE.id())
                .attribute(Attributes.TARGET_MINION, blocker1E.id())
                .attribute(Attributes.BLOCK_ATTEMPT, 1)
                .build();
        Entity untargetedEffectE = Entity.builder()
                .type(EntityType.ACTION_EFFECT)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.ATTACHED_TO, actionE.id())
                .attribute(Attributes.ACTION_EFFECT_DEFINITION_ID, "tourettes_voice_sup")
                .attribute(Attributes.EFFECT_KIND, GameActionType.REACTION)
                .attribute(Attributes.SUBJECT, helperE.id())
                .attribute(Attributes.BLOCK_ATTEMPT, 1)
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(targetedReactDef)))
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(p3)
                .entity(actorE)
                .entity(blocker1E)
                .entity(blocker2E)
                .entity(helperE)
                .entity(actionE)
                .entity(targetedEffectE)
                .entity(untargetedEffectE)
                .build();

        ActionView action = game.getView(actionE.id(), ActionView.class);
        ActionEffectView targetedEffect = game.getView(targetedEffectE.id(), ActionEffectView.class);
        ActionEffectView untargetedEffect = game.getView(untargetedEffectE.id(), ActionEffectView.class);
        AttributeEffect reactIntercept = targetedReactDef.attributeEffects().getFirst();

        // Targeted reaction grants intercept to TARGET_MINION even when SUBJECT is a third player's minion
        assertThat(reactIntercept.test(targetedEffect, action)).isTrue();
        assertThat(reactIntercept.test(untargetedEffect, action)).isFalse();

        // Different blocking minion on same attempt does not receive targeted intercept
        action.set(Attributes.BLOCKING_MINION, blocker2E.id());
        assertThat(reactIntercept.test(targetedEffect, action)).isFalse();

        // Restoring blocker1 on next block attempt does not match attempt-1 reaction
        action.set(Attributes.BLOCKING_MINION, blocker1E.id());
        action.set(Attributes.BLOCK_ATTEMPT, 2);
        assertThat(reactIntercept.test(targetedEffect, action)).isFalse();
    }

    @Test
    void shouldValidateBuilderAndStoreInRepository() {
        assertThatThrownBy(() -> ActionEffectDefinition.builder().build())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Action effect definition id is null");
        assertThatThrownBy(() -> ActionEffectDefinition.builder().id(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ID is null");
        assertThatThrownBy(() -> ActionEffectDefinition.builder("e").effectKind(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("EffectKind is null");
        assertThatThrownBy(() -> ActionEffectDefinition.builder("e").effectKind(GameActionType.ACTION))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("MODIFIER or REACTION");
        assertThatThrownBy(() -> ActionEffectDefinition.builder("e").attributeEffect(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("AttributeEffect is null");
        assertThatThrownBy(() -> ActionEffectDefinition.builder("e").attributeEffects(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Effects list is null");
        assertThatThrownBy(() -> ActionEffectDefinition.builder("e").forbidsBlock(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("BlockRestrictionPredicate is null");
        assertThatThrownBy(() -> ActionEffectDefinition.builder("e").resolutionEffect(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ActionResolutionEffect is null");
        assertThatThrownBy(() -> ActionEffectDefinition.builder("e").onAttach(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("OnAttachEffect is null");

        ActionEffectDefinition e1 = ActionEffectDefinition.modifier("e1").build();
        ActionEffectDefinition e2 = ActionEffectDefinition.reaction("e2").build();

        ActionEffectDefinitions repoFromMap = new ActionEffectDefinitionsRepository(Map.of("e1", e1));
        assertThat(repoFromMap.byId("e1")).isSameAs(e1);
        assertThat(repoFromMap.findById("e1")).contains(e1);
        assertThat(repoFromMap.findById("missing")).isEmpty();
        assertThat(repoFromMap.findById(null)).isEmpty();
        assertThatThrownBy(() -> repoFromMap.byId("missing"))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("ActionEffectDefinition 'missing' not defined");

        ActionEffectDefinitions repoFromList = new ActionEffectDefinitionsRepository(List.of(e1, e2));
        assertThat(repoFromList.byId("e1")).isSameAs(e1);
        assertThat(repoFromList.byId("e2")).isSameAs(e2);

        ActionEffectDefinitions defaultFindFallback = id -> {
            if ("known".equals(id)) {
                return e1;
            }
            throw new NoSuchElementException("missing");
        };
        assertThat(defaultFindFallback.findById(null)).isEmpty();
        assertThat(defaultFindFallback.findById("known")).contains(e1);
        assertThat(defaultFindFallback.findById("other")).isEmpty();
    }
}
