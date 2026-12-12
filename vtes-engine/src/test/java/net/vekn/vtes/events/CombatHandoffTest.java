package net.vekn.vtes.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.ActionDefinitionsRepository;
import net.vekn.vtes.effects.combat.CombatCarryoverSpec;
import net.vekn.vtes.effects.combat.CombatEffectDefinition;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.combat.ManeuverGrant;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatEffectDuration;
import net.vekn.vtes.enums.CombatGrantUsage;
import net.vekn.vtes.enums.CombatRangeDirection;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.Views;

/**
 * Integration tests verifying Batch 3 action-to-combat handoff, carryover promotion,
 * {@link ActionState#IN_COMBAT} suspension, and {@link ResumeActionAfterCombatEvent}.
 */
class CombatHandoffTest {

    @Test
    void enterCombatActionSuspendsParentActionPromotesCarryoverAndFinalizesAfterCombat() {
        List<String> resolutionLog = new ArrayList<>();

        CombatEffectDefinition bumsRushPress = CombatEffectDefinition.builder("bums-rush:press")
                .duration(CombatEffectDuration.UNTIL_USED)
                .initialUses(1)
                .pressGrant(PressGrant.builder("rush-press")
                        .direction(PressDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .build();
        Card bumsRushCard = CardBuilder.create("bums-rush")
                .name("Bum's Rush Test")
                .type("Action")
                .combatEffect(bumsRushPress)
                .build();

        ActionDefinition rushDef = ActionDefinition.builder("bums-rush")
                .enterCombat()
                .resolveAction(StandardGameActions::resolveEnterCombatAction)
                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                        CombatCarryoverSpec.Target.ACTING_MINION, "bums-rush:press"))
                .combatCarryover(CombatCarryoverSpec.onBlocked(
                        CombatCarryoverSpec.Target.DEFENDING_MINION, "bums-rush:press"))
                .build();

        ActionEffectDefinition modSuccess = ActionEffectDefinition.modifier("after-rush")
                .onSuccess((g, a, e) -> resolutionLog.add("on_success"))
                .build();

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of(bumsRushCard.id(), bumsRushCard)))
                .views(Views.instance())
                .actionDefinitions(new ActionDefinitionsRepository(List.of(rushDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(modSuccess)))
                .build();

        // Environment auto-loaded combatEffectDefinitions from CardsRepository
        assertEquals(bumsRushPress.id(), env.combatEffectDefinitions().byId("bums-rush:press").id());

        UUID gameId = UUID.randomUUID();
        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        UUID targetId = UUID.randomUUID();
        UUID rushCardEntityId = UUID.randomUUID();

        Game game = new Game.Builder()
                .environment(env)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .attribute(Attributes.ACTIVE_PLAYER, p1Id)
                        .build())
                .entity(Entity.builder()
                        .id(p1Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p1")
                        .attribute(Attributes.PREY, p2Id)
                        .attribute(Attributes.PREDATOR, p2Id)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(p2Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p2")
                        .attribute(Attributes.PREY, p1Id)
                        .attribute(Attributes.PREDATOR, p1Id)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(actorId)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.BLOOD, 4)
                        .build())
                .entity(Entity.builder()
                        .id(targetId)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.BLOOD, 4)
                        .build())
                .entity(Entity.builder()
                        .id(rushCardEntityId)
                        .type(EntityType.CARD)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.REGION, Region.AS_IS_PLAYED)
                        .attribute(Attributes.CARD_ID, "bums-rush")
                        .build())
                .build();
        game.reconcile();

        ActionView action = ActionView.builder(game)
                .actionDefinitionId("bums-rush")
                .actionKind(ActionKind.ENTER_COMBAT)
                .actingMinionId(actorId)
                .actingPlayerId(p1Id)
                .sourceCardId(rushCardEntityId)
                .build();
        action.set(Attributes.TARGET_MINION, targetId);
        action.set(Attributes.ACTION_STEP, ActionState.RESOLVING);
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        game.view().set(Attributes.CURRENT_ACTION, action.id());

        ActionEffectView modView = ActionEffectView.builder(game)
                .actionId(action.id())
                .actionEffectDefinitionId("after-rush")
                .subjectId(actorId)
                .effectPlayerId(p1Id)
                .index(0)
                .build();
        action.reconcile();

        new GameEventHandler(game).handleResolveAction(game, Events.resolveAction(action.id()));

        // Parent action is suspended in IN_COMBAT and currentCombat is open
        assertEquals(ActionState.IN_COMBAT, action.state());
        assertEquals(GameWindow.COMBAT_BEFORE_RANGE, game.view().currentWindow());
        CombatView combat = game.view().currentCombat().orElseThrow();
        assertEquals(Optional.of(action.id()), combat.parentActionId());
        assertEquals(CombatStep.BEFORE_RANGE, combat.step());

        // Only ON_ENTER_COMBAT carryover was promoted (ON_BLOCKED skipped)
        assertEquals(1, combat.attachedEffects().size());
        CombatEffectView promoted = combat.attachedEffects().get(0);
        assertEquals(CombatEffectDuration.UNTIL_USED, promoted.duration());
        assertEquals(1, promoted.usesRemaining());
        assertEquals(Optional.of(actorId), promoted.subjectId());

        // Source card still AS_IS_PLAYED while combat is active
        assertEquals(Region.AS_IS_PLAYED,
                game.getView(rushCardEntityId).optionalEnum(Attributes.REGION, Region.class, null));
        assertTrue(resolutionLog.isEmpty());

        // ResumeActionAfterCombatEvent cleans up combat and finalizes suspended ActionView
        new GameEventHandler(game).handleResumeActionAfterCombat(
                game, new ResumeActionAfterCombatEvent(combat.id(), action.id()));
        while (game.handleEvent()) {
            // drain CheckGameStateEvent
        }

        assertEquals(List.of("on_success"), resolutionLog);
        assertTrue(game.view().currentCombat().isEmpty());
        assertTrue(game.view().currentAction().isEmpty());
        assertEquals(GameWindow.MINION_PHASE_ACTION, game.view().currentWindow());
        assertEquals(Region.ASH_HEAP,
                game.getView(rushCardEntityId).optionalEnum(Attributes.REGION, Region.class, null));
        assertFalse(game.views().anyMatch(v -> v.id().equals(combat.id())));
        assertFalse(game.views().anyMatch(v -> v.id().equals(promoted.id())));
        assertFalse(game.views().anyMatch(v -> v.id().equals(modView.id())));
        assertFalse(game.views().anyMatch(v -> v.id().equals(action.id())));
    }

    @Test
    void blockedActionCarryoverAndFormOfTheMistContinuationWorkWhenReadyAndFinalizeWhenTorpor() {
        CombatEffectDefinition spiritsTouchManeuver = CombatEffectDefinition.builder("spirits-touch:aus")
                .duration(CombatEffectDuration.UNTIL_USED)
                .initialUses(1)
                .maneuverGrant(ManeuverGrant.builder("maneuver")
                        .direction(CombatRangeDirection.EITHER)
                        .usage(CombatGrantUsage.SINGLE_USE)
                        .build())
                .build();
        Card reactionCard = CardBuilder.create("spirits-touch")
                .name("Spirit's Touch Test")
                .type("Reaction")
                .combatEffect(spiritsTouchManeuver)
                .build();

        ActionDefinition bleedDef = ActionDefinition.builder("bleed").bleed().build();
        ActionEffectDefinition spiritsReaction = ActionEffectDefinition.reaction("spirits-touch-reaction")
                .combatCarryover(CombatCarryoverSpec.onBlocked(
                        CombatCarryoverSpec.Target.EFFECT_SUBJECT, "spirits-touch:aus"))
                .combatCarryover(CombatCarryoverSpec.onEnterCombat(
                        CombatCarryoverSpec.Target.ACTING_MINION, "spirits-touch:aus"))
                .build();

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of(reactionCard.id(), reactionCard)))
                .views(Views.instance())
                .actionDefinitions(new ActionDefinitionsRepository(List.of(bleedDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(spiritsReaction)))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID p1Id = UUID.randomUUID();
        UUID p2Id = UUID.randomUUID();
        UUID actorId = UUID.randomUUID();
        UUID blockerId = UUID.randomUUID();
        UUID cardId = UUID.randomUUID();

        Game game = new Game.Builder()
                .environment(env)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .attribute(Attributes.ACTIVE_PLAYER, p1Id)
                        .build())
                .entity(Entity.builder()
                        .id(p1Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p1")
                        .attribute(Attributes.PREY, p2Id)
                        .attribute(Attributes.PREDATOR, p2Id)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(p2Id)
                        .type(EntityType.PLAYER)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.PLAYER_EXTERNAL_ID, "p2")
                        .attribute(Attributes.PREY, p1Id)
                        .attribute(Attributes.PREDATOR, p1Id)
                        .attribute(Attributes.POOL, 30)
                        .build())
                .entity(Entity.builder()
                        .id(actorId)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p1Id)
                        .attribute(Attributes.CONTROLLER, p1Id)
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.BLOOD, 4)
                        .build())
                .entity(Entity.builder()
                        .id(blockerId)
                        .type(EntityType.MINION)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.REGION, Region.READY)
                        .attribute(Attributes.BLOOD, 4)
                        .build())
                .entity(Entity.builder()
                        .id(cardId)
                        .type(EntityType.CARD)
                        .attribute(Attributes.OWNER, p2Id)
                        .attribute(Attributes.CONTROLLER, p2Id)
                        .attribute(Attributes.REGION, Region.AS_IS_PLAYED)
                        .attribute(Attributes.CARD_ID, "spirits-touch")
                        .build())
                .build();
        game.reconcile();

        ActionView action = ActionView.builder(game)
                .actionDefinitionId("bleed")
                .actionKind(ActionKind.BLEED)
                .actingMinionId(actorId)
                .actingPlayerId(p1Id)
                .build();
        action.set(Attributes.BLOCKING_MINION, blockerId);
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.BLOCKED);
        game.view().set(Attributes.CURRENT_ACTION, action.id());

        ActionEffectView.builder(game)
                .actionId(action.id())
                .actionEffectDefinitionId("spirits-touch-reaction")
                .subjectId(blockerId)
                .effectPlayerId(p2Id)
                .attribute(Attributes.SOURCE_CARD, cardId)
                .effectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                .index(0)
                .build();
        action.reconcile();

        CombatView combat1 = CombatView.createFromAction(game, action, blockerId, true);
        assertEquals(1, combat1.attachedEffects().size());
        assertEquals(Optional.of(blockerId), combat1.attachedEffects().get(0).subjectId());
        assertEquals(Optional.of(Attributes.EFFECT_LEVEL_SUPERIOR), combat1.attachedEffects().get(0).effectLevel());
        assertEquals(ActionState.IN_COMBAT, action.state());

        // Form of the Mist: continueActionAfterCombat while acting minion stays READY -> SELECT_BLOCKERS
        combat1.setContinueActionAfterCombat(true);
        new GameEventHandler(game).handleResumeActionAfterCombat(
                game, new ResumeActionAfterCombatEvent(combat1.id(), action.id()));

        assertTrue(game.view().currentCombat().isEmpty());
        assertEquals(ActionState.SELECT_BLOCKERS, action.state());
        assertTrue(action.blockingMinionId().isEmpty());
        assertTrue(action.outcome().isEmpty());
        assertEquals(Optional.of(p1Id), action.impulsePlayerId());
        assertEquals(GameWindow.ACTION_DECLARATION, game.view().currentWindow());

        // If a subsequent block puts acting minion in TORPOR, continuation is skipped and action finalizes
        action.set(Attributes.BLOCKING_MINION, blockerId);
        action.set(Attributes.ACTION_OUTCOME, ActionOutcome.BLOCKED);
        CombatView combat2 = CombatView.createFromAction(game, action, blockerId, true);
        combat2.setContinueActionAfterCombat(true);
        game.getView(actorId).moveTo(Region.TORPOR);

        new GameEventHandler(game).handleResumeActionAfterCombat(
                game, new ResumeActionAfterCombatEvent(combat2.id(), action.id()));
        while (game.handleEvent()) {
            // drain
        }

        assertTrue(game.view().currentAction().isEmpty());
        assertEquals(GameWindow.MINION_PHASE_ACTION, game.view().currentWindow());
        assertEquals(Region.ASH_HEAP,
                game.getView(cardId).optionalEnum(Attributes.REGION, Region.class, null));
    }
}
