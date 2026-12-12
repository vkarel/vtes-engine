package net.vekn.vtes.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.ActionDefinition;
import net.vekn.vtes.effects.definitions.ActionDefinitionsRepository;
import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitionsRepository;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionEventsTest {

    private record Fixture(
            Game game,
            PlayerView alice,
            PlayerView bob,
            View actor,
            View bobBlocker) {
    }

    private Fixture createTwoPlayerFixture(List<GameActionDefinitionBuilder> extraBuilders) {
        GameActionDefinitionBuilder bleedBuilder = GameActionDefinitionBuilder.create("test_bleed")
                .name("Bleed")
                .action(ActionDefinition.builder().bleed())
                .argumentValidator(Attributes.TARGET_PLAYER, (a, v) -> true);

        List<GameActionDefinitionBuilder> allBuilders = new ArrayList<>();
        allBuilders.add(bleedBuilder);
        allBuilders.addAll(extraBuilders);

        List<GameActionDefinition> allDefs = new ArrayList<>();
        List<ActionDefinition> allActionDefs = new ArrayList<>();
        List<ActionEffectDefinition> allEffectDefs = new ArrayList<>();
        for (GameActionDefinitionBuilder b : allBuilders) {
            allDefs.add(b.build());
            b.definedActionDefinition().ifPresent(allActionDefs::add);
            b.definedActionEffectDefinition().ifPresent(allEffectDefs::add);
        }

        Cards standardCards = StandardCards.create();
        Map<String, Card> cardMap = new HashMap<>();
        cardMap.put("200001", standardCards.byId("200001"));
        cardMap.put("200002", standardCards.byId("200002"));
        cardMap.put("990100", CardBuilder.create("990100").name("Test Action Card").type("Action").build());
        cardMap.put("990101", CardBuilder.create("990101").name("Test Permanent Action").type("Equipment").build());
        cardMap.put("990102", CardBuilder.create("990102").name("Test Modifier").type("Action Modifier").build());
        cardMap.put("990103", CardBuilder.create("990103").name("Test Reaction").type("Reaction").build());

        Environment env = Environment.builder()
                .cards(new CardsRepository(cardMap))
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(allDefs))
                .actionDefinitions(new ActionDefinitionsRepository(allActionDefs))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(allEffectDefs))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());

        Entity actorE = EntityUtils.card("200001", Region.READY, aliceE.id());
        Entity bobBlockerE = EntityUtils.card("200002", Region.READY, bobE.id());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(actorE)
                .entity(bobBlockerE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.handleAllEvents();
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Fixture(
                game,
                game.getView(aliceE.id(), PlayerView.class),
                game.getView(bobE.id(), PlayerView.class),
                game.getView(actorE.id()),
                game.getView(bobBlockerE.id()));
    }

    private ActionView startBleedAction(Fixture f, String actionDefId, UUID sourceCardId) {
        ActionView action = ActionView.builder(f.game())
                .actionDefinitionId(actionDefId)
                .actingMinionId(f.actor().id())
                .actingPlayerId(f.alice().id())
                .sourceCardId(sourceCardId)
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .blockingOrder(List.of(f.bob().id()))
                .argument(Attributes.TARGET_PLAYER, f.bob().id())
                .build();
        f.game().view().set(Attributes.CURRENT_ACTION, action.id());
        action.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
        action.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        action.set(Attributes.IMPULSE_PLAYER, f.alice().id());
        f.game().view().setWindow(GameWindow.ACTION_DECLARATION);
        return action;
    }

    @Test
    void shouldCreateEventsValidateNullsAndDispatchToHandlers() {
        UUID playerId = UUID.randomUUID();
        UUID minionId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        DeclareBlockEvent declareBlock = Events.declareBlock(playerId, minionId);
        CeaseBlockEvent ceaseBlock = Events.ceaseBlock(playerId);
        DeclineBlocksEvent declineBlocks = Events.declineBlocks(playerId);
        DeclareBlockedEvent declareBlocked = Events.declareBlocked(playerId);
        PassActionImpulseEvent passImpulse = Events.passActionImpulse(playerId);
        ResolveActionEvent resolveAction = Events.resolveAction(actionId);

        assertThat(declareBlock.playerId()).isEqualTo(playerId);
        assertThat(declareBlock.minionId()).isEqualTo(minionId);
        assertThat(declareBlock).isEqualTo(new DeclareBlockEvent(playerId, minionId));
        assertThat(ceaseBlock.playerId()).isEqualTo(playerId);
        assertThat(declineBlocks.playerId()).isEqualTo(playerId);
        assertThat(declareBlocked.playerId()).isEqualTo(playerId);
        assertThat(passImpulse.playerId()).isEqualTo(playerId);
        assertThat(resolveAction.actionId()).isEqualTo(actionId);

        assertThatThrownBy(() -> Events.declareBlock(null, minionId))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> Events.declareBlock(playerId, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("MinionId is null");
        assertThatThrownBy(() -> Events.ceaseBlock(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> Events.declineBlocks(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> Events.declareBlocked(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> Events.passActionImpulse(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> Events.resolveAction(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("ActionId is null");

        List<String> dispatched = new ArrayList<>();
        GameEventHandler spy = new GameEventHandler(null) {
            @Override
            public void handleDeclareBlock(Game game, DeclareBlockEvent event) {
                dispatched.add("declareBlock");
            }

            @Override
            public void handleCeaseBlock(Game game, CeaseBlockEvent event) {
                dispatched.add("ceaseBlock");
            }

            @Override
            public void handleDeclineBlocks(Game game, DeclineBlocksEvent event) {
                dispatched.add("declineBlocks");
            }

            @Override
            public void handleDeclareBlocked(Game game, DeclareBlockedEvent event) {
                dispatched.add("declareBlocked");
            }

            @Override
            public void handlePassActionImpulse(Game game, PassActionImpulseEvent event) {
                dispatched.add("passImpulse");
            }

            @Override
            public void handleResolveAction(Game game, ResolveActionEvent event) {
                dispatched.add("resolveAction");
            }
        };

        declareBlock.handle(null, spy);
        ceaseBlock.handle(null, spy);
        declineBlocks.handle(null, spy);
        declareBlocked.handle(null, spy);
        passImpulse.handle(null, spy);
        resolveAction.handle(null, spy);

        assertThat(dispatched).containsExactly(
                "declareBlock",
                "ceaseBlock",
                "declineBlocks",
                "declareBlocked",
                "passImpulse",
                "resolveAction");
    }

    @Test
    void shouldThrowNoSuchElementWhenControlEventHandledWithoutActiveAction() {
        Fixture f = createTwoPlayerFixture(List.of());
        GameEventHandler handler = new GameEventHandler(f.game());

        assertThatThrownBy(() -> handler.handleDeclareBlock(f.game(), Events.declareBlock(f.bob().id(), f.bobBlocker().id())))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
        assertThatThrownBy(() -> handler.handleCeaseBlock(f.game(), Events.ceaseBlock(f.bob().id())))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
        assertThatThrownBy(() -> handler.handleDeclineBlocks(f.game(), Events.declineBlocks(f.bob().id())))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
        assertThatThrownBy(() -> handler.handleDeclareBlocked(f.game(), Events.declareBlocked(f.alice().id())))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
        assertThatThrownBy(() -> handler.handlePassActionImpulse(f.game(), Events.passActionImpulse(f.alice().id())))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
    }

    @Test
    void shouldProcessDeclareCeaseAndDeclineBlockEventsThroughGameQueue() {
        Fixture f = createTwoPlayerFixture(List.of());
        ActionView action = startBleedAction(f, "test_bleed", null);

        // Existing unrelated event behind in queue should wait behind pushFirst ResolveActionEvent
        EndOfTurnEvent tailEvent = Events.endOfTurn(f.alice().id());
        f.game().queue().push(tailEvent);

        f.game().queue().pushFirst(Events.passActionImpulse(f.alice().id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(action.impulsePlayerId()).contains(f.bob().id());
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);

        f.game().queue().pushFirst(Events.declareBlock(f.bob().id(), f.bobBlocker().id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(action.blockingMinionId()).contains(f.bobBlocker().id());
        assertThat(action.impulsePlayerId()).contains(f.bob().id());

        // Alice cannot declareBlocked while Bob holds impulse
        assertThatThrownBy(() -> new GameEventHandler(f.game()).handleDeclareBlocked(
                f.game(), Events.declareBlocked(f.alice().id())))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Raise stealth above intercept so Bob can cease the losing block attempt
        action.set(Attributes.STEALTH, 1);
        f.game().queue().pushFirst(Events.ceaseBlock(f.bob().id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action.blockingMinionId()).isEmpty();
        assertThat(action.hasAttemptedBlock(f.bobBlocker().id())).isTrue();
        assertThat(action.impulsePlayerId()).contains(f.alice().id());

        f.game().queue().pushFirst(Events.passActionImpulse(f.alice().id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(action.impulsePlayerId()).contains(f.bob().id());

        f.game().queue().pushFirst(Events.declineBlocks(f.bob().id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(action.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(action.impulsePlayerId()).contains(f.alice().id());
        assertThat(f.game().queue().peek()).isEqualTo(tailEvent);

        f.game().queue().pushFirst(Events.passActionImpulse(f.alice().id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(action.impulsePlayerId()).contains(f.bob().id());

        f.game().queue().pushFirst(Events.passActionImpulse(f.bob().id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(action.state()).isEqualTo(ActionState.RESOLVING);
        assertThat(action.outcome()).contains(ActionOutcome.SUCCESSFUL);

        // ResolveActionEvent was pushed first via pushFirst ahead of tailEvent, deduplicated on duplicate calls
        assertThat(f.game().queue().peek()).isEqualTo(Events.resolveAction(action.id()));
        assertThat(f.game().queue().stream().filter(Events.resolveAction(action.id())::equals).count()).isEqualTo(1);
    }

    @Test
    void shouldHandleDeclareBlockedAndBlockedResolutionWithTimedEffectsAndCleanup() {
        List<String> log = new ArrayList<>();
        GameActionDefinitionBuilder trackedBleed = GameActionDefinitionBuilder.create("tracked_bleed")
                .name("Tracked Bleed")
                .action(ActionDefinition.builder()
                        .bleed()
                        .resolveAction((game, action) -> log.add("own_resolve")))
                .argumentValidator(Attributes.TARGET_PLAYER, (a, v) -> true);

        GameActionDefinitionBuilder firstIndexMod = GameActionDefinitionBuilder.create("mod_a")
                .name("Mod A")
                .cardId("990102")
                .modifier(ActionEffectDefinition.modifier()
                        .onSuccess((g, a, e) -> log.add("mod_a:on_success"))
                        .onFailure((g, a, e) -> log.add("mod_a:on_failure"))
                        .onBlocked((g, a, e) -> log.add("mod_a:on_blocked"))
                        .onFailedUnblocked((g, a, e) -> log.add("mod_a:on_failed_unblocked"))
                        .onResolution((g, a, e) -> log.add("mod_a:always")));

        GameActionDefinitionBuilder secondIndexReaction = GameActionDefinitionBuilder.create("react_b")
                .name("React B")
                .cardId("990103")
                .reaction(ActionEffectDefinition.reaction()
                        .onFailure((g, a, e) -> log.add("react_b:on_failure"))
                        .onBlocked((g, a, e) -> log.add("react_b:on_blocked"))
                        .onSuccess((g, a, e) -> log.add("react_b:on_success"))
                        .onResolution((g, a, e) -> log.add("react_b:always")));

        Fixture f = createTwoPlayerFixture(List.of(trackedBleed, firstIndexMod, secondIndexReaction));

        Entity actionCardE = EntityUtils.card("990100", Region.AS_IS_PLAYED, f.alice().id());
        Entity modCardE = EntityUtils.card("990102", Region.AS_IS_PLAYED, f.alice().id());
        Entity reactCardE = EntityUtils.card("990103", Region.AS_IS_PLAYED, f.bob().id());
        f.game().registerEntity(actionCardE);
        f.game().registerEntity(modCardE);
        f.game().registerEntity(reactCardE);

        ActionView action = startBleedAction(f, "tracked_bleed", actionCardE.id());

        // Attach react (index 2) before mod (index 1) to verify resolution sorts strictly by INDEX
        ActionEffectView reactEffect = ActionEffectView.builder(f.game())
                .actionId(action.id())
                .actionEffectDefinitionId("react_b")
                .cardId("990103")
                .subjectId(f.bobBlocker().id())
                .effectPlayerId(f.bob().id())
                .index(2)
                .attribute(Attributes.SOURCE_CARD, reactCardE.id())
                .build();
        ActionEffectView modEffect = ActionEffectView.builder(f.game())
                .actionId(action.id())
                .actionEffectDefinitionId("mod_a")
                .cardId("990102")
                .subjectId(f.actor().id())
                .effectPlayerId(f.alice().id())
                .index(1)
                .attribute(Attributes.SOURCE_CARD, modCardE.id())
                .build();

        f.game().queue().push(Events.passActionImpulse(f.alice().id()));
        f.game().queue().push(Events.declareBlock(f.bob().id(), f.bobBlocker().id()));
        f.game().queue().push(Events.passActionImpulse(f.bob().id()));
        f.game().queue().push(Events.declareBlocked(f.alice().id()));
        f.game().queue().push(Events.passActionImpulse(f.bob().id()));

        while (f.game().handleEvent()) {
            // drain queue
        }

        assertThat(action.state()).isEqualTo(ActionState.IN_COMBAT);
        assertThat(f.game().view().currentCombat()).isPresent();

        CombatView combat = f.game().view().currentCombat().orElseThrow();
        for (int s = 0; s < 3; s++) {
            for (int p = 0; p < 2; p++) {
                f.game().queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
                while (f.game().handleEvent()) {
                    // drain queue
                }
            }
        }
        f.game().queue().push(Events.chooseStrike(
                combat.actingPlayerId(), StrikeKind.COMBAT_ENDS, null, null, null, false, false));
        f.game().queue().push(Events.chooseStrike(
                combat.defendingPlayerId(), StrikeKind.HAND_STRIKE, null, null, null, false, false));
        while (f.game().handleEvent()) {
            // drain queue
        }
        for (int p = 0; p < 2; p++) {
            f.game().queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
            while (f.game().handleEvent()) {
                // drain queue
            }
        }

        assertThat(log).containsExactly(
                "mod_a:on_failure",
                "mod_a:on_blocked",
                "mod_a:always",
                "react_b:on_failure",
                "react_b:on_blocked",
                "react_b:always");
        assertThat(log).doesNotContain("own_resolve", "mod_a:on_success", "mod_a:on_failed_unblocked", "react_b:on_success");

        assertThat(f.game().getView(actionCardE.id()).optionalEnum(Attributes.REGION, Region.class, null))
                .isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().getView(modCardE.id()).optionalEnum(Attributes.REGION, Region.class, null))
                .isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().getView(reactCardE.id()).optionalEnum(Attributes.REGION, Region.class, null))
                .isEqualTo(Region.ASH_HEAP);

        f.alice().reconcile();
        f.bob().reconcile();
        assertThat(f.alice().ashHeap()).extracting(View::id).containsExactlyInAnyOrder(actionCardE.id(), modCardE.id());
        assertThat(f.bob().ashHeap()).extracting(View::id).containsExactly(reactCardE.id());

        assertThat(f.game().views().map(View::id)).doesNotContain(action.id(), modEffect.id(), reactEffect.id());
        assertThat(f.game().view().currentActionId()).isEmpty();
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);

        // Duplicate ResolveActionEvent is idempotent and does not replay effects
        int countBefore = log.size();
        f.game().queue().push(Events.resolveAction(action.id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(log).hasSize(countBefore);
    }

    @Test
    void shouldRunOwnResolverFirstOnSuccessKeepInPlayCardsAndExecuteFailedUnblockedEffects() {
        List<String> log = new ArrayList<>();
        GameActionDefinitionBuilder equipmentAction = GameActionDefinitionBuilder.create("equip_item")
                .name("Equip Test Item")
                .action(ActionDefinition.builder()
                        .directed(false)
                        .resolveAction((game, action) -> {
                            log.add("own_resolve");
                            action.sourceCard().ifPresent(card -> card.moveTo(Region.IN_PLAY));
                        }));

        GameActionDefinitionBuilder modOrder1 = GameActionDefinitionBuilder.create("mod_first")
                .name("Mod First")
                .cardId("990102")
                .modifier(ActionEffectDefinition.modifier()
                        .onSuccess((g, a, e) -> {
                            log.add("first:on_success");
                            g.removeEntity(e.id());
                        })
                        .onFailure((g, a, e) -> log.add("first:on_failure"))
                        .onBlocked((g, a, e) -> log.add("first:on_blocked"))
                        .onFailedUnblocked((g, a, e) -> log.add("first:on_failed_unblocked"))
                        .onResolution((g, a, e) -> log.add("first:always")));

        Fixture f = createTwoPlayerFixture(List.of(equipmentAction, modOrder1));

        // 1. SUCCESSFUL action keeping permanent source card in IN_PLAY and removing effect inside callback safely
        Entity equipCardE = EntityUtils.card("990101", Region.AS_IS_PLAYED, f.alice().id());
        f.game().registerEntity(equipCardE);
        ActionView equipAction = ActionView.builder(f.game())
                .actionDefinitionId("equip_item")
                .actingMinionId(f.actor().id())
                .actingPlayerId(f.alice().id())
                .sourceCardId(equipCardE.id())
                .directed(false)
                .blockingOrder(List.of(f.bob().id()))
                .build();
        f.game().view().set(Attributes.CURRENT_ACTION, equipAction.id());
        equipAction.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
        equipAction.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        equipAction.set(Attributes.IMPULSE_PLAYER, f.alice().id());
        f.game().view().setWindow(GameWindow.REACTION_WINDOW);

        ActionEffectView eff1 = ActionEffectView.builder(f.game())
                .actionId(equipAction.id())
                .actionEffectDefinitionId("mod_first")
                .cardId("990102")
                .subjectId(f.actor().id())
                .effectPlayerId(f.alice().id())
                .index(1)
                .build();
        equipAction.reconcile();

        // Non-resolving action triggers idempotent no-op if ResolveActionEvent runs early
        new GameEventHandler(f.game()).handleResolveAction(f.game(), Events.resolveAction(equipAction.id()));
        assertThat(log).isEmpty();
        assertThat(f.game().views().map(View::id)).contains(equipAction.id());

        // Both players pass twice -> transitions to BLOCKS_DECLINED, then two more passes run ResolveActionEvent
        f.game().queue().push(Events.passActionImpulse(f.alice().id()));
        f.game().queue().push(Events.passActionImpulse(f.bob().id()));
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(f.game().handleEvent()).isTrue();
        assertThat(equipAction.state()).isEqualTo(ActionState.BLOCKS_DECLINED);

        f.game().queue().push(Events.passActionImpulse(f.alice().id()));
        f.game().queue().push(Events.passActionImpulse(f.bob().id()));
        while (f.game().handleEvent()) {
            // drain
        }

        assertThat(log).containsExactly("own_resolve", "first:on_success", "first:always");
        assertThat(f.game().getView(equipCardE.id()).optionalEnum(Attributes.REGION, Region.class, null))
                .isEqualTo(Region.IN_PLAY);
        assertThat(f.game().views().map(View::id)).doesNotContain(equipAction.id(), eff1.id());
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);

        // 2. FAILED (unblocked) action skips resolveAction, runs ON_FAILURE + ON_FAILED_UNBLOCKED + ALWAYS,
        // and preserves unrelated windows (e.g., UNLOCK_PHASE)
        log.clear();
        Entity failedCardE = EntityUtils.card("990100", Region.AS_IS_PLAYED, f.alice().id());
        f.game().registerEntity(failedCardE);
        ActionView failedAction = ActionView.builder(f.game())
                .actionDefinitionId("equip_item")
                .actingMinionId(f.actor().id())
                .actingPlayerId(f.alice().id())
                .sourceCardId(failedCardE.id())
                .directed(false)
                .blockingOrder(List.of(f.bob().id()))
                .build();
        f.game().view().set(Attributes.CURRENT_ACTION, failedAction.id());
        ActionEffectView eff2 = ActionEffectView.builder(f.game())
                .actionId(failedAction.id())
                .actionEffectDefinitionId("mod_first")
                .cardId("990102")
                .subjectId(f.actor().id())
                .effectPlayerId(f.alice().id())
                .index(1)
                .build();

        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        failedAction.fail();
        assertThat(f.game().queue().peek()).isEqualTo(Events.resolveAction(failedAction.id()));
        assertThat(f.game().handleEvent()).isTrue();

        assertThat(log).containsExactly("first:on_failure", "first:on_failed_unblocked", "first:always");
        assertThat(log).doesNotContain("own_resolve", "first:on_success", "first:on_blocked");
        assertThat(f.game().getView(failedCardE.id()).optionalEnum(Attributes.REGION, Region.class, null))
                .isEqualTo(Region.ASH_HEAP);
        assertThat(f.game().views().map(View::id)).doesNotContain(failedAction.id(), eff2.id());
        assertThat(f.game().view().currentActionId()).isEmpty();
        assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.UNLOCK_PHASE);
    }
}
