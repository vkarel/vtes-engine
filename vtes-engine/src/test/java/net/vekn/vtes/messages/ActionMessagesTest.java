package net.vekn.vtes.messages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonSubTypes;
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
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionEffectView;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionMessagesTest {

    private record Fixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            View actor,
            View bobBlocker1,
            View bobBlocker2,
            View bobLockedMinion,
            View bobTorporMinion) {
    }

    private Fixture createFixture(List<String> log) {
        ActionDefinition bleedActionDef = ActionDefinition.builder("test_bleed")
                .bleed()
                .resolveAction((g, a) -> log.add("resolved:" + a.targetPlayerId().orElse(null)))
                .build();
        GameActionDefinition bleedDef = GameActionDefinitionBuilder.create("test_bleed")
                .name("Bleed")
                .action(bleedActionDef)
                .argumentValidator(Attributes.TARGET_PLAYER, (a, v) -> true)
                .build();

        GameActionDefinition openArgDef = GameActionDefinitionBuilder.create("open_arg_action")
                .name("Open Action")
                .use()
                .argumentValidator(Attributes.TARGET_PLAYER, (a, v) -> true)
                .build();

        ActionEffectDefinition forbidEffectDef = ActionEffectDefinition.modifier("forbid_b1")
                .forbidsBlock((g, action, effect, candidate) -> "200002".equals(candidate.cardId()))
                .build();
        GameActionDefinition forbidBlocker1Mod = GameActionDefinitionBuilder.create("forbid_b1")
                .name("Forbid Blocker 1")
                .cardId("990200")
                .modifier(forbidEffectDef)
                .build();

        Cards std = StandardCards.create();
        Map<String, Card> cardMap = new HashMap<>();
        for (String id : List.of("200001", "200002", "200003", "200004", "200005")) {
            cardMap.put(id, std.byId(id));
        }
        cardMap.put("990200", CardBuilder.create("990200").name("Forbid Mod").type("Action Modifier").build());

        Environment env = Environment.builder()
                .cards(new CardsRepository(cardMap))
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(bleedDef, openArgDef, forbidBlocker1Mod)))
                .actionDefinitions(new ActionDefinitionsRepository(List.of(bleedActionDef)))
                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(List.of(forbidEffectDef)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        UUID aliceExtId = UUID.randomUUID();
        UUID bobExtId = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExtId);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExtId);

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, bobE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, aliceE.id().toString());

        Entity actorE = EntityUtils.card("200001", Region.READY, aliceE.id());
        Entity b1E = EntityUtils.card("200002", Region.READY, bobE.id());
        Entity b2E = EntityUtils.card("200003", Region.READY, bobE.id());
        Entity bLockedE = EntityUtils.card("200004", Region.READY, bobE.id());
        bLockedE.set(Attributes.LOCKED, "true");
        Entity bTorporE = EntityUtils.card("200005", Region.TORPOR, bobE.id());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(actorE)
                .entity(b1E)
                .entity(b2E)
                .entity(bLockedE)
                .entity(bTorporE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.handleAllEvents();
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Fixture(
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExtId,
                game.getView(bobE.id(), PlayerView.class),
                bobExtId,
                game.getView(actorE.id()),
                game.getView(b1E.id()),
                game.getView(b2E.id()),
                game.getView(bLockedE.id()),
                game.getView(bTorporE.id()));
    }

    private ActionView startBleedInSelectBlockers(Fixture f) {
        ActionView action = ActionView.builder(f.game())
                .actionDefinitionId("test_bleed")
                .actingMinionId(f.actor().id())
                .actingPlayerId(f.alice().id())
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
    void shouldBuildControlMessagesValidateNullsAndRegisterJsonSubTypes() {
        UUID gameId = UUID.randomUUID();
        UUID playerId = UUID.randomUUID();
        UUID minionId = UUID.randomUUID();

        DeclareBlock declareBlock = DeclareBlock.builder()
                .gameId(gameId)
                .playerId(playerId)
                .minionId(minionId)
                .build();
        CeaseBlock ceaseBlock = CeaseBlock.builder().gameId(gameId).playerId(playerId).build();
        DeclineBlocks declineBlocks = DeclineBlocks.builder().gameId(gameId).playerId(playerId).build();
        DeclareBlocked declareBlocked = DeclareBlocked.builder().gameId(gameId).playerId(playerId).build();
        PassActionImpulse passImpulse = PassActionImpulse.builder().gameId(gameId).playerId(playerId).build();

        assertThat(declareBlock.gameId()).isEqualTo(gameId);
        assertThat(declareBlock.playerId()).isEqualTo(playerId);
        assertThat(declareBlock.minionId()).isEqualTo(minionId);
        assertThat(ceaseBlock.gameId()).isEqualTo(gameId);
        assertThat(ceaseBlock.playerId()).isEqualTo(playerId);
        assertThat(declineBlocks.gameId()).isEqualTo(gameId);
        assertThat(declineBlocks.playerId()).isEqualTo(playerId);
        assertThat(declareBlocked.gameId()).isEqualTo(gameId);
        assertThat(declareBlocked.playerId()).isEqualTo(playerId);
        assertThat(passImpulse.gameId()).isEqualTo(gameId);
        assertThat(passImpulse.playerId()).isEqualTo(playerId);

        assertThatThrownBy(() -> DeclareBlock.builder().minionId(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("MinionId is null");
        assertThatThrownBy(() -> DeclareBlock.builder().gameId(gameId).playerId(playerId).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("MinionId is null");
        assertThatThrownBy(() -> CeaseBlock.builder().playerId(playerId).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("GameId is null");
        assertThatThrownBy(() -> DeclineBlocks.builder().gameId(gameId).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> DeclareBlocked.builder().gameId(gameId).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> PassActionImpulse.builder().playerId(playerId).build())
                .isInstanceOf(NullPointerException.class)
                .hasMessage("GameId is null");

        JsonSubTypes subTypes = GameMessage.class.getAnnotation(JsonSubTypes.class);
        assertThat(subTypes).isNotNull();
        List<String> typeNames = Arrays.stream(subTypes.value()).map(JsonSubTypes.Type::name).toList();
        assertThat(typeNames).containsExactlyInAnyOrder(
                "CHOOSE_GAME_ACTION",
                "PROVIDE_GAME_ACTION_ARGUMENT",
                "CANCEL_GAME_ACTION",
                "DECLARE_BLOCK",
                "CEASE_BLOCK",
                "DECLINE_BLOCKS",
                "DECLARE_BLOCKED",
                "PASS_ACTION_IMPULSE",
                "CAST_VOTES",
                "CAST_BALLOT",
                "PASS_REFERENDUM_IMPULSE",
                "DECLARE_MANEUVER",
                "CHOOSE_STRIKE",
                "PREVENT_DAMAGE",
                "DECLARE_PRESS",
                "PASS_COMBAT_IMPULSE",
                "GAME_STATE");
    }

    @Test
    void shouldRejectNullMessagesDirectlyAndMissingActiveActionViaInput() {
        Fixture f = createFixture(new ArrayList<>());
        GameMessageHandler handler = new GameMessageHandler(f.game());

        assertThatThrownBy(() -> handler.handleDeclareBlock(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
        assertThatThrownBy(() -> handler.handleCeaseBlock(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
        assertThatThrownBy(() -> handler.handleDeclineBlocks(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
        assertThatThrownBy(() -> handler.handleDeclareBlocked(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");
        assertThatThrownBy(() -> handler.handlePassActionImpulse(null))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Message is null");

        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker1().id()).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                CeaseBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclineBlocks.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                DeclareBlocked.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                PassActionImpulse.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineNoSuchElementException.class)
                .hasMessageContaining("No active minion action");

        assertThat(f.game().queue().isEmpty()).isTrue();
    }

    @Test
    void shouldRejectMessagesWhenCancelWindowOrGameActionStackIsOpen() {
        Fixture f = createFixture(new ArrayList<>());
        ActionView action = startBleedInSelectBlockers(f);

        f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                PassActionImpulse.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cancel window is open");

        action.set(Attributes.IMPULSE_PLAYER, f.bob().id());
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker1().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cancel window is open");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclineBlocks.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("cancel window is open");
        assertThat(f.game().queue().isEmpty()).isTrue();

        f.game().view().setWindow(GameWindow.REACTION_WINDOW);
        GameActionView openGa = GameActionView.builder(f.game())
                .ownerId(f.alice().id())
                .controllerId(f.alice().id())
                .gameActionId("open_arg_action")
                .build();
        f.game().view().set(Attributes.GAME_ACTION, openGa.id());

        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker1().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("game action is on the stack");

        action.set(Attributes.ACTION_STEP, ActionState.BLOCK_ATTEMPT);
        action.set(Attributes.BLOCKING_MINION, f.bobBlocker1().id());
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                CeaseBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("game action is on the stack");

        action.set(Attributes.IMPULSE_PLAYER, f.alice().id());
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                DeclareBlocked.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("game action is on the stack");

        assertThat(f.game().queue().isEmpty()).isTrue();
    }

    @Test
    void shouldEnforceDefenseInDepthPreconditionsWithoutQueueingInvalidEvents() {
        Fixture f = createFixture(new ArrayList<>());
        ActionView action = startBleedInSelectBlockers(f);

        // Wrong state & non-impulse checks in SELECT_BLOCKERS (Alice holds impulse, Bob is currentBlockingPlayer)
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                PassActionImpulse.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not hold action impulse");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker1().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not hold action impulse");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclineBlocks.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("does not hold action impulse");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                CeaseBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside BLOCK_ATTEMPT");
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                DeclareBlocked.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside BLOCK_ATTEMPT");

        // Acting player cannot declare block or decline blocks even while holding impulse
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.alice().id()).minionId(f.actor().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("opportunity to block");
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                DeclineBlocks.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not the current blocking player");

        // Grant impulse to Bob -> check DeclareBlock minion validation guards
        action.set(Attributes.IMPULSE_PLAYER, f.bob().id());
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(UUID.randomUUID()).build()))
                .isInstanceOf(EngineNoSuchElementException.class);
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobLockedMinion().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Minion cannot declare block");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobTorporMinion().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Minion cannot declare block");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.actor().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Minion cannot declare block");

        // Attached forbid-block effect blocks B1 from declaring block
        ActionEffectView forbidEff = ActionEffectView.builder(f.game())
                .actionId(action.id())
                .actionEffectDefinitionId("forbid_b1")
                .cardId("990200")
                .subjectId(f.actor().id())
                .effectPlayerId(f.alice().id())
                .index(1)
                .build();
        assertThat(forbidEff.id()).isNotNull();
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker1().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Minion cannot declare block");

        // Block already present in SELECT_BLOCKERS rejects second blocker
        action.set(Attributes.BLOCKING_MINION, f.bobBlocker2().id());
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker2().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("already declared as blocking");

        // BLOCK_ATTEMPT checks: missing blocker for CeaseBlock & DeclareBlocked, stealth > intercept, wrong player
        action.set(Attributes.ACTION_STEP, ActionState.BLOCK_ATTEMPT);
        action.set(Attributes.BLOCKING_MINION, (UUID) null);
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                CeaseBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("No blocking minion");
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                DeclareBlocked.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("without a blocking minion");

        action.set(Attributes.BLOCKING_MINION, f.bobBlocker2().id());
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                CeaseBlock.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not the current blocking player");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlocked.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Only the acting player");

        action.set(Attributes.STEALTH, 2);
        action.set(Attributes.IMPULSE_PLAYER, f.alice().id());
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                DeclareBlocked.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("stealth exceeds intercept");

        // BLOCKS_DECLINED rejects DeclareBlock, CeaseBlock, DeclineBlocks, and DeclareBlocked
        action.set(Attributes.ACTION_STEP, ActionState.BLOCKS_DECLINED);
        action.set(Attributes.BLOCKING_MINION, f.bobBlocker2().id());
        action.set(Attributes.IMPULSE_PLAYER, f.bob().id());
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclareBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).minionId(f.bobBlocker2().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside SELECT_BLOCKERS");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                CeaseBlock.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside BLOCK_ATTEMPT");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclineBlocks.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Cannot decline blocks in state BLOCKS_DECLINED");
        action.set(Attributes.IMPULSE_PLAYER, f.alice().id());
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                DeclareBlocked.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("outside BLOCK_ATTEMPT");

        // DECLARED rejects PassActionImpulse and DeclineBlocks
        action.set(Attributes.ACTION_STEP, ActionState.DECLARED);
        assertThatThrownBy(() -> f.game().input().receive(f.aliceExtId(),
                PassActionImpulse.builder().gameId(f.game().id()).playerId(f.alice().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Cannot pass action impulse in state DECLARED");
        assertThatThrownBy(() -> f.game().input().receive(f.bobExtId(),
                DeclineBlocks.builder().gameId(f.game().id()).playerId(f.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Cannot decline blocks in state DECLARED");

        assertThat(f.game().queue().isEmpty()).isTrue();
    }

    @Test
    void shouldRoundTripMessagesThroughInputToSuccessfulAndBlockedResolutions() {
        // Round-trip 1: PassActionImpulse -> DeclareBlock -> PassActionImpulse -> CeaseBlock -> DeclineBlocks -> ResolveActionEvent
        List<String> log1 = new ArrayList<>();
        Fixture f1 = createFixture(log1);
        ActionView a1 = startBleedInSelectBlockers(f1);

        f1.game().input().receive(f1.aliceExtId(),
                PassActionImpulse.builder().gameId(f1.game().id()).playerId(f1.alice().id()).build());
        assertThat(f1.game().handleEvent()).isTrue();
        assertThat(a1.impulsePlayerId()).contains(f1.bob().id());

        f1.game().input().receive(f1.bobExtId(),
                DeclareBlock.builder().gameId(f1.game().id()).playerId(f1.bob().id()).minionId(f1.bobBlocker1().id()).build());
        assertThat(f1.game().handleEvent()).isTrue();
        assertThat(a1.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(a1.blockingMinionId()).contains(f1.bobBlocker1().id());
        assertThat(a1.impulsePlayerId()).contains(f1.bob().id());

        // Cannot cease block while intercept (0) >= stealth (0)
        assertThatThrownBy(() -> f1.game().input().receive(f1.bobExtId(),
                CeaseBlock.builder().gameId(f1.game().id()).playerId(f1.bob().id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        a1.set(Attributes.STEALTH, 1);

        f1.game().input().receive(f1.bobExtId(),
                CeaseBlock.builder().gameId(f1.game().id()).playerId(f1.bob().id()).build());
        assertThat(f1.game().handleEvent()).isTrue();
        assertThat(a1.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(a1.hasAttemptedBlock(f1.bobBlocker1().id())).isTrue();
        assertThat(a1.impulsePlayerId()).contains(f1.alice().id());

        f1.game().input().receive(f1.aliceExtId(),
                PassActionImpulse.builder().gameId(f1.game().id()).playerId(f1.alice().id()).build());
        assertThat(f1.game().handleEvent()).isTrue();
        assertThat(a1.impulsePlayerId()).contains(f1.bob().id());

        f1.game().input().receive(f1.bobExtId(),
                DeclineBlocks.builder().gameId(f1.game().id()).playerId(f1.bob().id()).build());
        assertThat(f1.game().handleEvent()).isTrue(); // transitions a1 to BLOCKS_DECLINED
        assertThat(a1.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(a1.impulsePlayerId()).contains(f1.alice().id());

        f1.game().input().receive(f1.aliceExtId(),
                PassActionImpulse.builder().gameId(f1.game().id()).playerId(f1.alice().id()).build());
        assertThat(f1.game().handleEvent()).isTrue();
        assertThat(a1.impulsePlayerId()).contains(f1.bob().id());

        f1.game().input().receive(f1.bobExtId(),
                PassActionImpulse.builder().gameId(f1.game().id()).playerId(f1.bob().id()).build());
        assertThat(f1.game().handleEvent()).isTrue(); // pushes ResolveActionEvent
        assertThat(f1.game().handleEvent()).isTrue(); // handles ResolveActionEvent

        assertThat(log1).containsExactly("resolved:" + f1.bob().id());
        assertThat(f1.game().views().map(View::id)).doesNotContain(a1.id());
        assertThat(f1.game().view().currentActionId()).isEmpty();
        assertThat(f1.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);

        // Round-trip 2: PassActionImpulse -> DeclareBlock -> DeclareBlocked -> ResolveActionEvent (BLOCKED)
        List<String> log2 = new ArrayList<>();
        Fixture f2 = createFixture(log2);
        ActionView a2 = startBleedInSelectBlockers(f2);

        f2.game().input().receive(f2.aliceExtId(),
                PassActionImpulse.builder().gameId(f2.game().id()).playerId(f2.alice().id()).build());
        assertThat(f2.game().handleEvent()).isTrue();

        f2.game().input().receive(f2.bobExtId(),
                DeclareBlock.builder().gameId(f2.game().id()).playerId(f2.bob().id()).minionId(f2.bobBlocker2().id()).build());
        assertThat(f2.game().handleEvent()).isTrue();
        assertThat(a2.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(a2.impulsePlayerId()).contains(f2.bob().id());

        f2.game().input().receive(f2.bobExtId(),
                PassActionImpulse.builder().gameId(f2.game().id()).playerId(f2.bob().id()).build());
        assertThat(f2.game().handleEvent()).isTrue();
        assertThat(a2.impulsePlayerId()).contains(f2.alice().id());

        f2.game().input().receive(f2.aliceExtId(),
                DeclareBlocked.builder().gameId(f2.game().id()).playerId(f2.alice().id()).build());
        assertThat(f2.game().handleEvent()).isTrue(); // handles DeclareBlockedEvent -> passes impulse to Bob one last time
        assertThat(a2.impulsePlayerId()).contains(f2.bob().id());
        f2.game().input().receive(f2.bobExtId(),
                PassActionImpulse.builder().gameId(f2.game().id()).playerId(f2.bob().id()).build());
        assertThat(f2.game().handleEvent()).isTrue(); // handles PassActionImpulseEvent -> pushes ResolveActionEvent
        assertThat(f2.game().handleEvent()).isTrue(); // handles ResolveActionEvent -> enters combat
        assertThat(a2.state()).isEqualTo(ActionState.IN_COMBAT);
        assertThat(f2.game().view().currentCombat()).isPresent();
        assertThat(f2.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_BEFORE_RANGE);

        finishCombatNoDamage(f2.game());

        assertThat(log2).isEmpty();
        assertThat(f2.game().views().map(View::id)).doesNotContain(a2.id());
        assertThat(f2.game().view().currentActionId()).isEmpty();
        assertThat(f2.game().view().currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
    }

    private static void finishCombatNoDamage(Game game) {
        CombatView combat = game.view().currentCombat().orElseThrow();
        for (int s = 0; s < 3; s++) {
            for (int p = 0; p < 2; p++) {
                game.queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
                while (game.handleEvent()) {
                    // drain
                }
            }
        }
        game.queue().push(Events.chooseStrike(
                combat.actingPlayerId(), StrikeKind.COMBAT_ENDS, null, null, null, false, false));
        game.queue().push(Events.chooseStrike(
                combat.defendingPlayerId(), StrikeKind.HAND_STRIKE, null, null, null, false, false));
        while (game.handleEvent()) {
            // drain
        }
        for (int p = 0; p < 2; p++) {
            game.queue().push(Events.passCombatImpulse(combat.impulsePlayerId().orElseThrow()));
            while (game.handleEvent()) {
                // drain
            }
        }
    }
}
