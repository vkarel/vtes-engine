package net.vekn.vtes.views;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardRequirements;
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
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ActionViewTest {

        private record Fixture(
                        Game game,
                        Environment env,
                        PlayerView alice,
                        PlayerView bob,
                        PlayerView charles,
                        View actor,
                        View bobBlocker1,
                        View bobBlocker2,
                        View charlesBlocker) {
        }

        private Fixture createTableFixture(List<GameActionDefinitionBuilder> extraBuilders) {
                GameActionDefinitionBuilder bleedBuilder = GameActionDefinitionBuilder.create("test_bleed")
                                .name("Bleed")
                                .action(ActionDefinition.builder().bleed())
                                .argumentValidator(Attributes.TARGET_PLAYER, (a, v) -> true);
                GameActionDefinitionBuilder huntBuilder = GameActionDefinitionBuilder.create("test_hunt")
                                .name("Hunt")
                                .action(ActionDefinition.builder().hunt());
                GameActionDefinitionBuilder unlockedUseBuilder = GameActionDefinitionBuilder.create("test_no_lock")
                                .name("Free Action")
                                .action(ActionDefinition.builder()
                                                .locksActingMinion(false)
                                                .directed(false));
                GameActionDefinitionBuilder governCardBuilder = GameActionDefinitionBuilder.create("990845")
                                .name("Govern Test")
                                .cardId("990845")
                                .action(ActionDefinition.builder().bleed())
                                .argumentValidator(Attributes.TARGET_PLAYER, (a, v) -> true);

                List<GameActionDefinitionBuilder> allBuilders = new java.util.ArrayList<>(List.of(
                                bleedBuilder, huntBuilder, unlockedUseBuilder, governCardBuilder));
                allBuilders.addAll(extraBuilders);

                List<GameActionDefinition> allDefs = new java.util.ArrayList<>();
                List<ActionDefinition> allActionDefs = new java.util.ArrayList<>();
                List<ActionEffectDefinition> allEffectDefs = new java.util.ArrayList<>();
                for (GameActionDefinitionBuilder b : allBuilders) {
                        allDefs.add(b.build());
                        b.definedActionDefinition().ifPresent(allActionDefs::add);
                        b.definedActionEffectDefinition().ifPresent(allEffectDefs::add);
                }

                Cards standardCards = StandardCards.create();
                Map<String, net.vekn.vtes.cards.Card> cardMap = new java.util.HashMap<>();
                for (String id : List.of("200001", "200002", "200003", "200004")) {
                        cardMap.put(id, standardCards.byId(id));
                }
                cardMap.put("990845", CardBuilder.create("990845").name("Govern Test").type("Action").build());
                cardMap.put("990001",
                                CardBuilder.create("990001").name("Conditional Mod").type("Action Modifier").build());
                cardMap.put("990002", CardBuilder.create("990002").name("Forbid Mod").type("Action Modifier").build());
                cardMap.put("990003", CardBuilder.create("990003").name("Wake Block").type("Reaction").build());
                cardMap.put("990004",
                                CardBuilder.create("990004").name("Second Tradition Test").type("Reaction").build());
                Cards cards = new CardsRepository(cardMap);

                Environment env = Environment.builder()
                                .cards(cards)
                                .views(Views.instance())
                                .gameActionDefinitions(new GameActionDefinitionsRepository(allDefs))
                                .actionDefinitions(new ActionDefinitionsRepository(allActionDefs))
                                .actionEffectDefinitions(new ActionEffectDefinitionsRepository(allEffectDefs))
                                .build();

                UUID gameId = UUID.randomUUID();
                Entity gameE = EntityUtils.createTestGame(gameId);
                Entity aliceE = EntityUtils.player("Alice", gameId);
                Entity bobE = EntityUtils.player("Bob", gameId);
                Entity charlesE = EntityUtils.player("Charles", gameId);

                aliceE.set(Attributes.PREY, bobE.id().toString());
                bobE.set(Attributes.PREDATOR, aliceE.id().toString());
                bobE.set(Attributes.PREY, charlesE.id().toString());
                charlesE.set(Attributes.PREDATOR, bobE.id().toString());
                charlesE.set(Attributes.PREY, aliceE.id().toString());
                aliceE.set(Attributes.PREDATOR, charlesE.id().toString());

                Entity actorE = EntityUtils.card("200001", Region.READY, aliceE.id());
                Entity b1E = EntityUtils.card("200002", Region.READY, bobE.id());
                Entity b2E = EntityUtils.card("200003", Region.READY, bobE.id());
                Entity c1E = EntityUtils.card("200004", Region.READY, charlesE.id());

                Game game = new Game.Builder()
                                .environment(env)
                                .id(gameId)
                                .entity(gameE)
                                .entity(aliceE)
                                .entity(bobE)
                                .entity(charlesE)
                                .entity(actorE)
                                .entity(b1E)
                                .entity(b2E)
                                .entity(c1E)
                                .build();
                game.reconcile();
                game.view().setActivePlayer(aliceE.id());
                game.view().setPhase(Phase.MINION);
                game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

                return new Fixture(
                                game,
                                env,
                                game.getView(aliceE.id(), PlayerView.class),
                                game.getView(bobE.id(), PlayerView.class),
                                game.getView(charlesE.id(), PlayerView.class),
                                game.getView(actorE.id()),
                                game.getView(b1E.id()),
                                game.getView(b2E.id()),
                                game.getView(c1E.id()));
        }

        @Test
        void shouldCreateFromReadyCardActionAndUndirectedHuntWithBlockingOrder() {
                Fixture f = createTableFixture(List.of());
                Entity governCardE = EntityUtils.card("990845", Region.AS_IS_PLAYED, f.alice().id());
                f.game().registerEntity(governCardE);

                Entity gaE = Entity.builder()
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, f.alice().id())
                                .attribute(Attributes.CONTROLLER, f.alice().id())
                                .attribute(Attributes.PROVIDER, governCardE.id())
                                .attribute(Attributes.SUBJECT, f.actor().id())
                                .attribute(Attributes.GAME_ACTION_ID, "990845")
                                .attribute(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_SUPERIOR)
                                .attribute(Attributes.TARGET_PLAYER, f.bob().id())
                                .attribute(Attributes.TARGET, f.bob().id())
                                .build();
                f.game().registerEntity(gaE);
                GameActionView readyGa = f.game().getView(gaE.id(), GameActionView.class);
                readyGa.reconcile();

                ActionView bleed = ActionView.createFrom(f.game(), readyGa,
                                f.game().actionDefinitions().byId("990845"));
                assertThat(f.game().view().currentAction()).contains(bleed);
                assertThat(bleed.owner()).isSameAs(f.game().view());
                assertThat(bleed.controller()).isSameAs(f.game().view());
                assertThat(bleed.actionDefinitionId()).isEqualTo("990845");
                assertThat(bleed.optionalCardId()).contains("990845");
                assertThat(bleed.sourceCardId()).contains(governCardE.id());
                assertThat(bleed.sourceCard()).contains(f.game().getView(governCardE.id()));
                assertThat(bleed.actingMinionId()).isEqualTo(f.actor().id());
                assertThat(bleed.actingMinion()).isEqualTo(f.actor());
                assertThat(bleed.actingPlayerId()).isEqualTo(f.alice().id());
                assertThat(bleed.actingPlayer()).isEqualTo(f.alice());
                assertThat(bleed.targetPlayerId()).contains(f.bob().id());
                assertThat(bleed.targetPlayer()).contains(f.bob());
                assertThat(bleed.effectLevel()).contains(Attributes.EFFECT_LEVEL_SUPERIOR);
                assertThat(bleed.argumentNames()).containsExactly(Attributes.TARGET_PLAYER, Attributes.TARGET);
                assertThat(bleed.argument(Attributes.TARGET_PLAYER)).contains(f.bob().id().toString());
                assertThat(bleed.actionKind()).isEqualTo(ActionKind.BLEED);
                assertThat(bleed.isDirected()).isTrue();
                assertThat(bleed.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
                assertThat(bleed.outcome()).isEmpty();
                assertThat(bleed.blockingOrder()).containsExactly(f.bob().id());
                assertThat(bleed.currentBlockingPlayerId()).contains(f.bob().id());
                assertThat(bleed.currentBlockingPlayer()).contains(f.bob());
                assertThat(bleed.impulsePlayerId()).contains(f.alice().id());
                assertThat(bleed.impulsePlayer()).contains(f.alice());
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);
                assertThat(f.actor().optionalBoolean(Attributes.LOCKED, false)).isTrue();

                // Undirected hunt -> baseStealth 1, prey (Bob) then predator (Charles)
                f.game().view().clearCurrentAction();
                f.actor().set(Attributes.LOCKED, false);
                Entity huntGaE = Entity.builder()
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, f.alice().id())
                                .attribute(Attributes.CONTROLLER, f.alice().id())
                                .attribute(Attributes.SUBJECT, f.actor().id())
                                .attribute(Attributes.GAME_ACTION_ID, "test_hunt")
                                .build();
                f.game().registerEntity(huntGaE);
                GameActionView huntGa = f.game().getView(huntGaE.id(), GameActionView.class);
                huntGa.reconcile();
                ActionView hunt = ActionView.createFrom(f.game(), huntGa,
                                f.game().actionDefinitions().byId("test_hunt"));
                assertThat(hunt.actionKind()).isEqualTo(ActionKind.HUNT);
                assertThat(hunt.isDirected()).isFalse();
                assertThat(hunt.stealth()).isEqualTo(1);
                assertThat(hunt.huntAmount()).isEqualTo(1);
                assertThat(hunt.blockingOrder()).containsExactly(f.bob().id(), f.charles().id());

                // Single-player undirected resolves immediately to RESOLVING(SUCCESSFUL)
                f.bob().set(Attributes.OUSTED, true);
                f.charles().set(Attributes.OUSTED, true);
                f.game().view().clearCurrentAction();
                Entity soloGaE = Entity.builder()
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, f.alice().id())
                                .attribute(Attributes.CONTROLLER, f.alice().id())
                                .attribute(Attributes.SUBJECT, f.actor().id())
                                .attribute(Attributes.GAME_ACTION_ID, "test_no_lock")
                                .build();
                f.game().registerEntity(soloGaE);
                GameActionView soloGa = f.game().getView(soloGaE.id(), GameActionView.class);
                soloGa.reconcile();
                f.actor().set(Attributes.LOCKED, false);
                ActionView solo = ActionView.createFrom(f.game(), soloGa,
                                f.game().actionDefinitions().byId("test_no_lock"));
                assertThat(f.actor().optionalBoolean(Attributes.LOCKED, false)).isFalse();
                assertThat(solo.blockingOrder()).isEmpty();
                assertThat(solo.state()).isEqualTo(ActionState.RESOLVING);
                assertThat(solo.outcome()).contains(ActionOutcome.SUCCESSFUL);
                assertThat(solo.impulsePlayerId()).isEmpty();

                // Validation guards
                Entity missingActorGa = Entity.builder()
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, f.alice().id())
                                .attribute(Attributes.CONTROLLER, f.alice().id())
                                .attribute(Attributes.GAME_ACTION_ID, "test_no_lock")
                                .build();
                f.game().registerEntity(missingActorGa);
                GameActionView missingActorGaView = f.game().getView(missingActorGa.id(), GameActionView.class);
                missingActorGaView.reconcile();
                ActionDefinition noLockDef = f.game().actionDefinitions().byId("test_no_lock");
                assertThatThrownBy(() -> ActionView.createFrom(f.game(), missingActorGaView, noLockDef))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> ActionView.builder().build()).isInstanceOf(IllegalStateException.class);
                assertThatThrownBy(() -> ActionView.builder(f.game()).build())
                                .isInstanceOf(EngineNoSuchElementException.class);
                assertThatThrownBy(() -> ActionView.builder(f.game()).actionDefinitionId("  ").build())
                                .isInstanceOf(EngineNoSuchElementException.class);
                assertThatThrownBy(() -> ActionView.builder(f.game()).actionDefinitionId("missing_def").build())
                                .isInstanceOf(EngineNoSuchElementException.class);
                assertThatThrownBy(() -> ActionView.builder(f.game()).actionDefinitionId("test_bleed").build())
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Acting minion ID is missing");
                assertThatThrownBy(() -> ActionView.builder(f.game())
                                .actionDefinitionId("test_bleed")
                                .actingMinionId(f.actor().id())
                                .build())
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Acting player ID is missing");

                Entity rawMissingDef = Entity.builder()
                                .type(EntityType.ACTION)
                                .attribute(Attributes.OWNER, f.game().id())
                                .attribute(Attributes.CONTROLLER, f.game().id())
                                .build();
                Entity rawBlankDef = Entity.builder()
                                .type(EntityType.ACTION)
                                .attribute(Attributes.OWNER, f.game().id())
                                .attribute(Attributes.CONTROLLER, f.game().id())
                                .attribute(Attributes.ACTION_DEFINITION_ID, "  ")
                                .build();
                f.game().registerEntity(rawMissingDef);
                f.game().registerEntity(rawBlankDef);
                ActionView missingDefView = f.game().getView(rawMissingDef.id(), ActionView.class);
                ActionView blankDefView = f.game().getView(rawBlankDef.id(), ActionView.class);
                assertThatThrownBy(missingDefView::reconcile).isInstanceOf(EngineNoSuchElementException.class);
                assertThatThrownBy(missingDefView::definition).isInstanceOf(EngineNoSuchElementException.class);
                assertThatThrownBy(missingDefView::actingMinionId).isInstanceOf(EngineNoSuchElementException.class);
                assertThatThrownBy(missingDefView::actingPlayerId).isInstanceOf(EngineNoSuchElementException.class);
                assertThatThrownBy(blankDefView::reconcile).isInstanceOf(EngineNoSuchElementException.class);
                assertThatThrownBy(blankDefView::definition).isInstanceOf(EngineNoSuchElementException.class);
                f.game().removeEntity(rawMissingDef.id());
                f.game().removeEntity(rawBlankDef.id());
        }

        @Test
        void shouldDriveStrictImpulsePingPongBlockAttemptCeaseDeclineAndDeclareBlocked() {
                Fixture f = createTableFixture(List.of());
                ActionView action = ActionView.builder(f.game())
                                .actionDefinitionId("test_hunt")
                                .actingMinionId(f.actor().id())
                                .actingPlayerId(f.alice().id())
                                .actionKind(ActionKind.HUNT)
                                .directed(false)
                                .baseStealth(0)
                                .blockingOrder(List.of(f.bob().id(), f.charles().id()))
                                .argument(Attributes.TARGET_MINION, f.bobBlocker1().id())
                                .argument(Attributes.TARGET_CARD, f.charlesBlocker().id())
                                .build();
                f.game().view().set(Attributes.CURRENT_ACTION, action.id());
                action.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
                action.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
                action.set(Attributes.IMPULSE_PLAYER, f.alice().id());

                assertThat(action.targetMinionId()).contains(f.bobBlocker1().id());
                assertThat(action.targetMinion()).contains(f.bobBlocker1());
                assertThat(action.targetCardId()).contains(f.charlesBlocker().id());
                assertThat(action.targetCard()).contains(f.charlesBlocker());

                // Blocking player cannot declare block without impulse
                assertThatThrownBy(() -> action.declareBlock(f.bob().id(), f.bobBlocker1().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                // Acting player passes impulse -> CONSECUTIVE_PASSES = 1, IMPULSE_PLAYER = Bob
                action.passImpulse(f.alice().id());
                assertThat(action.consecutivePasses()).isEqualTo(1);
                assertThat(action.impulsePlayerId()).contains(f.bob().id());
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);

                // Bob and Charles pass impulse too -> full-table pass advances from Bob to
                // Charles
                action.passImpulse(f.bob().id());
                assertThat(action.consecutivePasses()).isEqualTo(2);
                assertThat(action.impulsePlayerId()).contains(f.charles().id());
                action.passImpulse(f.charles().id());
                assertThat(action.currentBlockingPlayerId()).contains(f.charles().id());
                assertThat(action.hasDeclinedBlocks(f.bob().id())).isTrue();
                assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(action.impulsePlayerId()).contains(f.alice().id());
                assertThat(action.consecutivePasses()).isZero();

                // Redirect test reset back to Bob to exercise BLOCK_ATTEMPT
                action.set(Attributes.DECLINED_BLOCK_PLAYERS, (String) null);
                action.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
                action.set(Attributes.IMPULSE_PLAYER, f.bob().id());
                action.set(Attributes.STEALTH, 1); // stealth 1 > intercept 0
                action.declareBlock(f.bob().id(), f.bobBlocker1().id());

                assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
                assertThat(action.blockAttempt()).isEqualTo(1);
                assertThat(action.blockingMinionId()).contains(f.bobBlocker1().id());
                assertThat(action.blockingMinion()).contains(f.bobBlocker1());
                // BLOCK_ATTEMPT always starts with the blocking player (Bob)
                assertThat(action.impulsePlayerId()).contains(f.bob().id());

                // Blocking player cannot pass impulse when stealth > intercept (must add intercept or cease/decline)
                assertThat(action.canPlayerPassImpulse(f.bob().id())).isFalse();
                assertThatThrownBy(() -> action.passImpulse(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                // Bob ceases losing block (stealth 1 > intercept 0) -> B1 recorded in ATTEMPTED_BLOCKERS,
                // impulse returns to acting player (Alice)
                action.ceaseBlock(f.bob().id());
                assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(action.blockingMinionId()).isEmpty();
                assertThat(action.hasAttemptedBlock(f.bobBlocker1().id())).isTrue();
                assertThat(action.impulsePlayerId()).contains(f.alice().id());

                action.passImpulse(f.alice().id());
                assertThat(action.impulsePlayerId()).contains(f.bob().id());

                // B1 cannot block again in this action; B2 declares block with intercept 2 >= stealth 1
                assertThatThrownBy(() -> action.declareBlock(f.bob().id(), f.bobBlocker1().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                f.bobBlocker2().set(Attributes.INTERCEPT, 2); // intercept 2 >= stealth 1
                action.declareBlock(f.bob().id(), f.bobBlocker2().id());
                assertThat(action.blockAttempt()).isEqualTo(2);
                // BLOCK_ATTEMPT always starts with the blocking player (Bob) holding impulse
                assertThat(action.impulsePlayerId()).contains(f.bob().id());

                // Acting player cannot declareBlocked while Bob holds impulse; Bob cannot cease or decline while winning (intercept 2 >= stealth 1)
                assertThatThrownBy(() -> action.declareBlocked(f.alice().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> action.ceaseBlock(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> action.declineBlocks(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                // Bob passes impulse to Alice -> Alice cannot pass while stealth 1 <= intercept 2
                action.passImpulse(f.bob().id());
                assertThat(action.impulsePlayerId()).contains(f.alice().id());
                assertThat(action.canPlayerPassImpulse(f.alice().id())).isFalse();
                assertThatThrownBy(() -> action.passImpulse(f.alice().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                // Alice raises stealth to 3 (> intercept 2), passes -> Charles passes -> Bob can cease B2 (adds B2 to ATTEMPTED_BLOCKERS)
                action.set(Attributes.STEALTH, 3);
                action.set(Attributes.CONSECUTIVE_PASSES, 0);
                assertThat(action.canPlayerPassImpulse(f.alice().id())).isTrue();
                assertThatThrownBy(() -> action.declareBlocked(f.alice().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                action.passImpulse(f.alice().id());
                action.passImpulse(f.charles().id());
                assertThat(action.impulsePlayerId()).contains(f.bob().id());
                action.ceaseBlock(f.bob().id());
                assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(action.hasAttemptedBlock(f.bobBlocker2().id())).isTrue();
                assertThat(action.impulsePlayerId()).contains(f.alice().id());

                // Alice passes impulse -> Bob declines blocks -> ATTEMPTED_BLOCKERS (B1, B2) preserved for Charles
                action.passImpulse(f.alice().id());
                action.declineBlocks(f.bob().id());
                assertThat(action.currentBlockingPlayerId()).contains(f.charles().id());
                assertThat(action.attemptedBlockerIds()).containsExactly(f.bobBlocker1().id(), f.bobBlocker2().id());
                action.set(Attributes.STEALTH, 1);
                action.passImpulse(f.alice().id());
                action.passImpulse(f.bob().id());
                assertThat(action.impulsePlayerId()).contains(f.charles().id());
                action.declareBlock(f.charles().id(), f.charlesBlocker().id());
                f.charlesBlocker().set(Attributes.INTERCEPT, 1);
                // Charles passes with intercept 1 >= stealth 1 -> Alice declares blocked
                action.passImpulse(f.charles().id());
                action.declareBlocked(f.alice().id());
                assertThat(action.state()).isEqualTo(ActionState.ACTION_BLOCKED);
                assertThat(action.impulsePlayerId()).contains(f.charles().id());
                action.passImpulse(f.charles().id());
                assertThat(action.state()).isEqualTo(ActionState.RESOLVING);
                assertThat(action.outcome()).contains(ActionOutcome.BLOCKED);
                assertThat(action.impulsePlayerId()).isEmpty();

                // Commands fail once CANCEL_WINDOW is open or open GAME_ACTION exists
                ActionView openAction = ActionView.builder(f.game())
                                .actionDefinitionId("test_bleed")
                                .actingMinionId(f.actor().id())
                                .actingPlayerId(f.alice().id())
                                .directed(true)
                                .blockingOrder(List.of(f.bob().id()))
                                .argument(Attributes.TARGET_PLAYER, f.bob().id())
                                .build();
                f.game().view().set(Attributes.CURRENT_ACTION, openAction.id());
                openAction.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
                openAction.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
                openAction.set(Attributes.IMPULSE_PLAYER, f.bob().id());
                f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
                assertThatThrownBy(() -> openAction.declineBlocks(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                f.game().view().setWindow(GameWindow.REACTION_WINDOW);
                openAction.declineBlocks(f.bob().id());
                // After normal blocker Bob declines, Tier-2 cross-table blocking opens for
                // Charles
                assertThat(openAction.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(openAction.isCrossTableBlockWindowOpen()).isTrue();
                assertThat(openAction.currentBlockingPlayerId()).isEmpty();
                assertThat(openAction.hasDeclinedBlocks(f.bob().id())).isTrue();
                assertThat(openAction.impulsePlayerId()).contains(f.alice().id());
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);

                // All active players pass Tier-2 -> Charles declines -> BLOCKS_DECLINED
                openAction.passImpulse(f.alice().id());
                assertThat(openAction.impulsePlayerId()).contains(f.bob().id());
                openAction.passImpulse(f.bob().id());
                assertThat(openAction.impulsePlayerId()).contains(f.charles().id());
                openAction.passImpulse(f.charles().id());
                assertThat(openAction.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
                assertThat(openAction.currentBlockingPlayerId()).isEmpty();
                assertThat(openAction.impulsePlayerId()).contains(f.alice().id());
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);

                assertThatThrownBy(() -> openAction.declineBlocks(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                openAction.set(Attributes.IMPULSE_PLAYER, f.bob().id());
                assertThatThrownBy(() -> openAction.declareBlock(f.bob().id(), f.bobBlocker1().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                openAction.set(Attributes.IMPULSE_PLAYER, f.alice().id());

                openAction.passImpulse(f.alice().id());
                assertThat(openAction.impulsePlayerId()).contains(f.bob().id());
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);
                openAction.passImpulse(f.bob().id());
                assertThat(openAction.impulsePlayerId()).contains(f.charles().id());
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);

                openAction.passImpulse(f.charles().id());
                assertThat(openAction.state()).isEqualTo(ActionState.RESOLVING);
                assertThat(openAction.outcome()).contains(ActionOutcome.SUCCESSFUL);
                assertThat(openAction.currentBlockingPlayerId()).isEmpty();
                assertThat(openAction.impulsePlayerId()).isEmpty();
        }

        @Test
        void shouldEvaluateConditionalBleedRedirectViaDeflectionAndEnforceBlockRestrictions() {
                GameActionDefinitionBuilder condMod = GameActionDefinitionBuilder.create("cond_bleed_mod")
                                .cardId("990001")
                                .modifier(ActionEffectDefinition.modifier()
                                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed")
                                                .conditionalDelta(
                                                                Attributes.BLEED_AMOUNT,
                                                                1,
                                                                "+1 bleed vs Ventrue controller",
                                                                (game, action, effect) -> action.targetPlayerId()
                                                                                .map(pid -> CardRequirements
                                                                                                .controlsMinionMatching(
                                                                                                                CardRequirements.allOf(
                                                                                                                                CardRequirements.isReady(),
                                                                                                                                CardRequirements.hasClan(
                                                                                                                                                "Ventrue")))
                                                                                                .test(game, game.getView(
                                                                                                                pid)))
                                                                                .orElse(false)));
                GameActionDefinitionBuilder forbidTargetMod = GameActionDefinitionBuilder.create("forbid_mod")
                                .cardId("990002")
                                .modifier(ActionEffectDefinition.modifier()
                                                .forbidsBlock((game, action, effect, minion) -> effect
                                                                .optionalId(Attributes.TARGET_MINION)
                                                                .map(minion.id()::equals)
                                                                .orElse(false)));
                GameActionDefinitionBuilder wakeBlockReaction = GameActionDefinitionBuilder.create("wake_block_react")
                                .cardId("990003")
                                .reaction(ActionEffectDefinition.reaction().requiresBlock());

                Fixture f = createTableFixture(List.of(condMod, forbidTargetMod, wakeBlockReaction));
                // Charles' minion has clan Ventrue via direct attribute; Bob's does not
                f.charlesBlocker().set(Attributes.CLAN, "Ventrue");
                f.bobBlocker1().set(Attributes.CLAN, "Toreador");

                ActionView action = ActionView.builder(f.game())
                                .actionDefinitionId("test_bleed")
                                .actingMinionId(f.actor().id())
                                .actingPlayerId(f.alice().id())
                                .actionKind(ActionKind.BLEED)
                                .directed(true)
                                .blockingOrder(List.of(f.bob().id()))
                                .argument(Attributes.TARGET_PLAYER, f.bob().id())
                                .argument(Attributes.TARGET, f.bob().id())
                                .build();
                f.game().view().set(Attributes.CURRENT_ACTION, action.id());
                action.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
                action.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
                action.set(Attributes.IMPULSE_PLAYER, f.alice().id());

                // Attach conditional bleed modifier (+1 base bleed + 1 unconditional + 0 vs Bob
                // = 2)
                int idx0 = action.nextEffectSequence();
                ActionEffectView modView = ActionEffectView.builder(f.game())
                                .actionId(action.id())
                                .actionEffectDefinitionId("cond_bleed_mod")
                                .cardId("990001")
                                .effectKind(GameActionType.MODIFIER)
                                .subjectId(f.actor().id())
                                .effectPlayerId(f.alice().id())
                                .index(idx0)
                                .build();
                action.onEffectAttached(modView);

                assertThat(action.hasPlayedModifier(f.actor().id(), "990001")).isTrue();
                assertThat(action.hasPlayedModifier(f.actor().id(), "999999")).isFalse();
                assertThat(action.hasPlayedReaction(f.actor().id(), "990001")).isFalse();
                assertThat(action.bleedAmount()).isEqualTo(2);

                // Bob uses reaction requiring block on B1
                int idx1 = action.nextEffectSequence();
                ActionEffectView reactBlockView = ActionEffectView.builder(f.game())
                                .actionId(action.id())
                                .actionEffectDefinitionId("wake_block_react")
                                .cardId("990003")
                                .effectKind(GameActionType.REACTION)
                                .subjectId(f.bobBlocker1().id())
                                .effectPlayerId(f.bob().id())
                                .index(idx1)
                                .build();
                action.onEffectAttached(reactBlockView);
                assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
                assertThat(action.blockingMinionId()).contains(f.bobBlocker1().id());
                assertThat(action.hasPlayedReaction(f.bobBlocker1().id(), "990003")).isTrue();
                assertThat(action.hasPlayedReaction(f.bobBlocker2().id(), "990003")).isFalse();

                // Alice attaches block restriction targeting B1 -> forces immediate cease back
                // to SELECT_BLOCKERS
                int idx2 = action.nextEffectSequence();
                ActionEffectView forbidView = ActionEffectView.builder(f.game())
                                .actionId(action.id())
                                .actionEffectDefinitionId("forbid_mod")
                                .cardId("990002")
                                .effectKind(GameActionType.MODIFIER)
                                .subjectId(f.actor().id())
                                .effectPlayerId(f.alice().id())
                                .index(idx2)
                                .attribute(Attributes.TARGET_MINION, f.bobBlocker1().id())
                                .build();
                action.onEffectAttached(forbidView);

                assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(action.blockingMinionId()).isEmpty();
                assertThat(action.isBlockingForbidden(f.bobBlocker1())).isTrue();
                assertThat(action.isBlockingForbidden(f.bobBlocker2())).isFalse();
                assertThat(action.hasAttemptedBlock(f.bobBlocker1().id())).isTrue();

                // Bob blocks with B2, then Deflection redirects bleed to Charles
                action.passImpulse(f.alice().id());
                action.declareBlock(f.bob().id(), f.bobBlocker2().id());
                assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);

                assertThatThrownBy(() -> action.changeTargetPlayer(f.alice().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> action.changeTargetPlayer(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                action.changeTargetPlayer(f.charles().id());
                assertThat(action.targetPlayerId()).contains(f.charles().id());
                assertThat(action.argument(Attributes.TARGET)).contains(f.charles().id().toString());
                assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(action.blockingMinionId()).isEmpty();
                // B1 attempted blocking earlier -> ATTEMPTED_BLOCKERS is preserved across
                // redirects
                assertThat(action.attemptedBlockerIds()).containsExactly(f.bobBlocker1().id());
                assertThat(action.blockingOrder()).containsExactly(f.charles().id());
                assertThat(action.currentBlockingPlayerId()).contains(f.charles().id());
                assertThat(action.impulsePlayerId()).contains(f.alice().id());
                // Conditional modifier automatically re-evaluated against Charles (+1 Ventrue =
                // 3 bleed)
                assertThat(action.bleedAmount()).isEqualTo(3);

                // Redirecting back to Bob still prevents B1 from attempting to block a second
                // time in the same action
                action.changeTargetPlayer(f.bob().id());
                assertThat(action.attemptedBlockerIds()).containsExactly(f.bobBlocker1().id());
                assertThat(action.hasAttemptedBlock(f.bobBlocker1().id())).isTrue();
                action.passImpulse(f.alice().id());
                assertThatThrownBy(() -> action.declareBlock(f.bob().id(), f.bobBlocker1().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("cannot declare block");
                action.changeTargetPlayer(f.charles().id());
                assertThat(action.attemptedBlockerIds()).containsExactly(f.bobBlocker1().id());

                // JSON serialization round-trip preserves exact attributes, order, and
                // re-evaluates identically
                Map<String, String> originalActionAttrs = Map.copyOf(f.game().getEntity(action.id()).attributes());
                String json = f.game().toJson();
                Game reloaded = new Game.Builder().environment(f.env()).fromJson(json).build();
                reloaded.reconcile();

                ActionView reloadedAction = reloaded.view().currentAction().orElseThrow();
                assertThat(reloadedAction.attachedEffects())
                                .extracting(ActionEffectView::index)
                                .containsExactly(0, 1, 2);
                assertThat(reloadedAction.bleedAmount()).isEqualTo(3);
                assertThat(reloadedAction.hasPlayedModifier(f.actor().id(), "990001")).isTrue();
                assertThat(reloadedAction.isBlockingForbidden(reloaded.getView(f.bobBlocker1().id()))).isTrue();
                assertThat(reloaded.getEntity(action.id()).attributes()).isEqualTo(originalActionAttrs);
        }

        @Test
        void shouldHandleOustPlayerMidActionAndExcludeActionEntities() {
                Fixture f = createTableFixture(List.of());

                // Undirected hunt: ousting current blocking player Bob advances to Charles
                ActionView hunt = ActionView.builder(f.game())
                                .actionDefinitionId("test_hunt")
                                .actingMinionId(f.actor().id())
                                .actingPlayerId(f.alice().id())
                                .actionKind(ActionKind.HUNT)
                                .directed(false)
                                .blockingOrder(List.of(f.bob().id(), f.charles().id()))
                                .build();
                f.game().view().set(Attributes.CURRENT_ACTION, hunt.id());
                hunt.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
                hunt.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
                hunt.set(Attributes.IMPULSE_PLAYER, f.bob().id());
                hunt.declareBlock(f.bob().id(), f.bobBlocker1().id());

                f.game().view().oustPlayer(f.bob());
                assertThat(hunt.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(hunt.blockingMinionId()).isEmpty();
                assertThat(hunt.currentBlockingPlayerId()).contains(f.charles().id());
                // Action entity itself remains registered and untouched by oustPlayer
                assertThat(f.game().view().currentAction()).contains(hunt);

                // Directed bleed targeting Charles fails if Charles is ousted mid-action
                ActionView bleed = ActionView.builder(f.game())
                                .actionDefinitionId("test_bleed")
                                .actingMinionId(f.actor().id())
                                .actingPlayerId(f.alice().id())
                                .actionKind(ActionKind.BLEED)
                                .directed(true)
                                .blockingOrder(List.of(f.charles().id()))
                                .argument(Attributes.TARGET_PLAYER, f.charles().id())
                                .build();
                f.game().view().set(Attributes.CURRENT_ACTION, bleed.id());
                bleed.set(Attributes.CURRENT_BLOCKING_PLAYER, f.charles().id());
                bleed.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
                bleed.set(Attributes.IMPULSE_PLAYER, f.alice().id());

                f.game().view().oustPlayer(f.charles());
                assertThat(bleed.state()).isEqualTo(ActionState.RESOLVING);
                assertThat(bleed.outcome()).contains(ActionOutcome.FAILED);

                // Undirected hunt in BLOCKS_DECLINED stays open while another opponent remains,
                // then resolves SUCCESSFUL once no opponent remains
                Fixture f2 = createTableFixture(List.of());
                ActionView declinedHunt = ActionView.builder(f2.game())
                                .actionDefinitionId("test_hunt")
                                .actingMinionId(f2.actor().id())
                                .actingPlayerId(f2.alice().id())
                                .actionKind(ActionKind.HUNT)
                                .directed(false)
                                .blockingOrder(List.of(f2.bob().id(), f2.charles().id()))
                                .build();
                f2.game().view().set(Attributes.CURRENT_ACTION, declinedHunt.id());
                declinedHunt.set(Attributes.CURRENT_BLOCKING_PLAYER, f2.bob().id());
                declinedHunt.set(Attributes.ACTION_STEP, ActionState.BLOCKS_DECLINED);
                declinedHunt.set(Attributes.IMPULSE_PLAYER, f2.alice().id());

                f2.game().view().oustPlayer(f2.bob());
                assertThat(declinedHunt.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
                assertThat(declinedHunt.currentBlockingPlayerId()).isEmpty();

                f2.game().view().oustPlayer(f2.charles());
                assertThat(declinedHunt.state()).isEqualTo(ActionState.RESOLVING);
                assertThat(declinedHunt.outcome()).contains(ActionOutcome.SUCCESSFUL);
                assertThat(declinedHunt.currentBlockingPlayerId()).isEmpty();
        }

        @Test
        void shouldUnlockDeclareBlockAndScopeInterceptForRequiresBlockReaction() {
                GameActionDefinitionBuilder secondTradition = GameActionDefinitionBuilder
                                .create("second_tradition_test")
                                .cardId("990004")
                                .reaction(ActionEffectDefinition.reaction()
                                                .delta(Attributes.INTERCEPT, 2, "+2 intercept from Second Tradition")
                                                .requiresBlock()
                                                .onAttach((game, action, effect) -> effect.subject()
                                                                .ifPresent(subject -> subject.set(Attributes.LOCKED,
                                                                                false))));

                Fixture f = createTableFixture(List.of(secondTradition));
                f.bobBlocker1().set(Attributes.LOCKED, true);

                ActionView bleed = ActionView.builder(f.game())
                                .actionDefinitionId("test_bleed")
                                .actingMinionId(f.actor().id())
                                .actingPlayerId(f.alice().id())
                                .actionKind(ActionKind.BLEED)
                                .directed(true)
                                .baseStealth(1)
                                .blockingOrder(List.of(f.bob().id()))
                                .argument(Attributes.TARGET_PLAYER, f.bob().id())
                                .build();
                f.game().view().set(Attributes.CURRENT_ACTION, bleed.id());
                bleed.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
                bleed.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
                bleed.set(Attributes.IMPULSE_PLAYER, f.bob().id());

                ActionEffectView reactionEffect = ActionEffectView.builder(f.game())
                                .actionId(bleed.id())
                                .actionEffectDefinitionId("second_tradition_test")
                                .cardId("990004")
                                .effectKind(GameActionType.REACTION)
                                .subjectId(f.bobBlocker1().id())
                                .effectPlayerId(f.bob().id())
                                .blockAttempt(bleed.blockAttempt())
                                .index(bleed.nextEffectSequence())
                                .build();
                bleed.onEffectAttached(reactionEffect);

                // onAttach unlocked B1 before declareBlockFromReaction, and effect's
                // BLOCK_ATTEMPT matches attempt 1
                assertThat(f.bobBlocker1().optionalBoolean(Attributes.LOCKED, false)).isFalse();
                assertThat(bleed.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
                assertThat(bleed.blockingMinionId()).contains(f.bobBlocker1().id());
                assertThat(bleed.blockAttempt()).isEqualTo(1);
                assertThat(reactionEffect.blockAttempt()).isEqualTo(1);
                assertThat(bleed.intercept()).isEqualTo(2);
                // BLOCK_ATTEMPT always starts with the blocking player (Bob)
                assertThat(bleed.impulsePlayerId()).contains(f.bob().id());

                // At intercept 2 >= stealth 0, Bob cannot cease the forced block; raise stealth to 3 so block can cease
                assertThatThrownBy(() -> bleed.ceaseBlock(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                bleed.set(Attributes.STEALTH, 3);
                // If block ceases and B2 blocks on attempt 2, reactionEffect intercept does NOT
                // leak
                bleed.ceaseBlock(f.bob().id());
                assertThat(bleed.hasAttemptedBlock(f.bobBlocker1().id())).isTrue();
                assertThat(bleed.impulsePlayerId()).contains(f.alice().id());
                bleed.passImpulse(f.alice().id());
                bleed.declareBlock(f.bob().id(), f.bobBlocker2().id());
                assertThat(bleed.blockAttempt()).isEqualTo(2);
                assertThat(bleed.intercept()).isZero();
                assertThat(bleed.impulsePlayerId()).contains(f.bob().id());
        }

        @Test
        void shouldTransitionFromAsActionIsAnnouncedThroughModifyActionToSelectBlockers() {
                GameActionDefinitionBuilder announceMod = GameActionDefinitionBuilder.create("announce_mod_test")
                                .name("Seduction Test")
                                .modifier(ActionEffectDefinition.modifier().asActionIsAnnounced())
                                .usable(CardRequirements.asActionIsAnnounced());
                GameActionDefinitionBuilder normalMod = GameActionDefinitionBuilder.create("normal_mod_test")
                                .name("Normal Modifier Test")
                                .modifier(ActionEffectDefinition.modifier())
                                .usable((g, s) -> true);
                GameActionDefinitionBuilder reactionDef = GameActionDefinitionBuilder.create("react_test")
                                .name("Reaction Test")
                                .reaction(ActionEffectDefinition.reaction())
                                .usable((g, s) -> true);

                Fixture f = createTableFixture(List.of(announceMod, normalMod, reactionDef));
                Entity gaE = Entity.builder()
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, f.alice().id())
                                .attribute(Attributes.CONTROLLER, f.alice().id())
                                .attribute(Attributes.SUBJECT, f.actor().id())
                                .attribute(Attributes.GAME_ACTION_ID, "test_bleed")
                                .attribute(Attributes.TARGET_PLAYER, f.bob().id())
                                .build();
                f.game().registerEntity(gaE);
                GameActionView readyGa = f.game().getView(gaE.id(), GameActionView.class);
                readyGa.reconcile();
                ActionView bleed = ActionView.createFrom(f.game(), readyGa,
                                f.game().actionDefinitions().byId("test_bleed"));

                // Starts in AS_THE_ACTION_IS_ANNOUNCED with impulse on acting player (Alice)
                assertThat(bleed.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
                assertThat(bleed.impulsePlayerId()).contains(f.alice().id());
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);
                assertThat(f.env().gameActionDefinitions().byId("announce_mod_test").isUsable(f.game(), f.actor()))
                                .isTrue();
                assertThat(f.env().gameActionDefinitions().byId("normal_mod_test").isUsable(f.game(), f.actor()))
                                .isTrue();
                assertThat(f.env().gameActionDefinitions().byId("react_test").isUsable(f.game(), f.bobBlocker1()))
                                .isFalse();
                assertThatThrownBy(() -> bleed.declareBlock(f.bob().id(), f.bobBlocker1().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                // Playing an as-the-action-is-announced modifier keeps state in
                // AS_THE_ACTION_IS_ANNOUNCED
                ActionEffectView announceEffect = ActionEffectView.builder(f.game())
                                .actionId(bleed.id())
                                .actionEffectDefinitionId("announce_mod_test")
                                .effectKind(GameActionType.MODIFIER)
                                .subjectId(f.actor().id())
                                .effectPlayerId(f.alice().id())
                                .index(bleed.nextEffectSequence())
                                .build();
                bleed.onEffectAttached(announceEffect);
                assertThat(bleed.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
                assertThat(bleed.impulsePlayerId()).contains(f.alice().id());
                assertThat(f.env().gameActionDefinitions().byId("announce_mod_test").isUsable(f.game(), f.actor()))
                                .isTrue();

                // Playing a normal modifier shifts state to MODIFY_ACTION -> announcement-only
                // modifiers are no longer usable
                ActionEffectView normalEffect = ActionEffectView.builder(f.game())
                                .actionId(bleed.id())
                                .actionEffectDefinitionId("normal_mod_test")
                                .effectKind(GameActionType.MODIFIER)
                                .subjectId(f.actor().id())
                                .effectPlayerId(f.alice().id())
                                .index(bleed.nextEffectSequence())
                                .build();
                bleed.onEffectAttached(normalEffect);
                assertThat(bleed.state()).isEqualTo(ActionState.MODIFY_ACTION);
                assertThat(bleed.impulsePlayerId()).contains(f.alice().id());
                assertThat(f.env().gameActionDefinitions().byId("announce_mod_test").isUsable(f.game(), f.actor()))
                                .isFalse();
                assertThat(f.env().gameActionDefinitions().byId("normal_mod_test").isUsable(f.game(), f.actor()))
                                .isTrue();
                assertThat(f.env().gameActionDefinitions().byId("react_test").isUsable(f.game(), f.bobBlocker1()))
                                .isFalse();

                // Passing impulse from MODIFY_ACTION enters SELECT_BLOCKERS with impulse on
                // blocking player (Bob)
                bleed.passImpulse(f.alice().id());
                assertThat(bleed.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(bleed.impulsePlayerId()).contains(f.bob().id());
                assertThat(f.game().view().currentWindow()).isEqualTo(GameWindow.REACTION_WINDOW);
                assertThat(f.env().gameActionDefinitions().byId("react_test").isUsable(f.game(), f.bobBlocker1()))
                                .isTrue();
        }

        @Test
        void shouldEnforceBaselineWindowControllerAndImpulseGuardsForActionModifierAndReaction() {
                GameActionDefinitionBuilder actionDef = GameActionDefinitionBuilder.create("action_guard_test")
                                .name("Action Guard Test")
                                .action()
                                .usable(CardRequirements.isReadyAndUnlocked());
                GameActionDefinitionBuilder modDef = GameActionDefinitionBuilder.create("mod_guard_test")
                                .name("Modifier Guard Test")
                                .modifier(ActionEffectDefinition.modifier())
                                .usable(CardRequirements.isReady());
                GameActionDefinitionBuilder reactDef = GameActionDefinitionBuilder.create("react_guard_test")
                                .name("Reaction Guard Test")
                                .reaction(ActionEffectDefinition.reaction())
                                .usable(CardRequirements.isReady());

                Fixture f = createTableFixture(List.of(actionDef, modDef, reactDef));
                GameActionDefinition action = f.env().gameActionDefinitions().byId("action_guard_test");
                GameActionDefinition mod = f.env().gameActionDefinitions().byId("mod_guard_test");
                GameActionDefinition react = f.env().gameActionDefinitions().byId("react_guard_test");

                // 1. ACTION card: usable only by active player in MINION / MINION_PHASE_ACTION,
                // never in CANCEL_WINDOW
                assertThat(action.isUsable(f.game(), f.actor())).isTrue();
                assertThat(action.isUsable(f.game(), f.bobBlocker1())).isFalse();

                f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
                assertThat(action.isUsable(f.game(), f.actor())).isFalse();
                assertThat(action.isUsable(f.game(), f.bobBlocker1())).isFalse();

                f.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);

                // 2. Start action -> enters AS_THE_ACTION_IS_ANNOUNCED with impulse on Alice
                Entity gaE = Entity.builder()
                                .type(EntityType.GAME_ACTION)
                                .attribute(Attributes.OWNER, f.alice().id())
                                .attribute(Attributes.CONTROLLER, f.alice().id())
                                .attribute(Attributes.SUBJECT, f.actor().id())
                                .attribute(Attributes.GAME_ACTION_ID, "test_bleed")
                                .attribute(Attributes.TARGET_PLAYER, f.bob().id())
                                .build();
                f.game().registerEntity(gaE);
                GameActionView readyGa = f.game().getView(gaE.id(), GameActionView.class);
                readyGa.reconcile();
                ActionView bleed = ActionView.createFrom(f.game(), readyGa,
                                f.game().actionDefinitions().byId("test_bleed"));

                // Action is no longer usable while an action is active
                assertThat(action.isUsable(f.game(), f.actor())).isFalse();

                // Modifier usable only for acting minion (same controller as acting minion +
                // impulse)
                assertThat(mod.isUsable(f.game(), f.actor())).isTrue();
                assertThat(mod.isUsable(f.game(), f.bobBlocker1())).isFalse();
                assertThat(react.isUsable(f.game(), f.bobBlocker1())).isFalse();

                // Advance to SELECT_BLOCKERS with impulse on Bob
                bleed.passImpulse(f.alice().id());
                assertThat(bleed.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
                assertThat(bleed.impulsePlayerId()).contains(f.bob().id());

                // Reaction usable only by non-acting controller holding impulse
                assertThat(react.isUsable(f.game(), f.bobBlocker1())).isTrue();
                assertThat(react.isUsable(f.game(), f.actor())).isFalse();
                assertThat(react.isUsable(f.game(), f.charlesBlocker())).isFalse();
                assertThat(mod.isUsable(f.game(), f.actor())).isFalse();

                // Neither modifier nor reaction is usable during CANCEL_WINDOW
                f.game().view().setWindow(GameWindow.CANCEL_WINDOW);
                assertThat(react.isUsable(f.game(), f.bobBlocker1())).isFalse();
                assertThat(mod.isUsable(f.game(), f.actor())).isFalse();
        }

        @Test
        void shouldEnterActionBlockedStateAndEnforceBlockedWindowRules() {
                GameActionDefinitionBuilder stealthModBuilder = GameActionDefinitionBuilder.create("test:stealth_mod")
                                .modifier(ActionEffectDefinition.modifier()
                                                .delta(Attributes.STEALTH, 1, "+1 stealth"))
                                .usable(CardRequirements.isReady());
                GameActionDefinitionBuilder bleedModBuilder = GameActionDefinitionBuilder.create("test:bleed_mod")
                                .modifier(ActionEffectDefinition.modifier()
                                                .delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed"))
                                .usable(CardRequirements.isReady());
                GameActionDefinitionBuilder interceptReactBuilder = GameActionDefinitionBuilder
                                .create("test:intercept_react")
                                .reaction(ActionEffectDefinition.reaction()
                                                .delta(Attributes.INTERCEPT, 1, "+1 intercept"))
                                .usable(CardRequirements.isReady());
                GameActionDefinitionBuilder genericReactBuilder = GameActionDefinitionBuilder
                                .create("test:generic_react")
                                .reaction(ActionEffectDefinition.reaction())
                                .usable(CardRequirements.isReady());
                GameActionDefinitionBuilder obedienceBuilder = GameActionDefinitionBuilder.create("test:obedience")
                                .reaction(ActionEffectDefinition.reaction("test:obedience_effect").onlyWhenBlocked())
                                .usable(CardRequirements.isReady());

                Fixture f = createTableFixture(List.of(
                                stealthModBuilder, bleedModBuilder, interceptReactBuilder, genericReactBuilder,
                                obedienceBuilder));
                GameActionDefinition stealthMod = f.env().gameActionDefinitions().byId("test:stealth_mod");
                GameActionDefinition bleedMod = f.env().gameActionDefinitions().byId("test:bleed_mod");
                GameActionDefinition interceptReact = f.env().gameActionDefinitions().byId("test:intercept_react");
                GameActionDefinition genericReact = f.env().gameActionDefinitions().byId("test:generic_react");
                GameActionDefinition obedience = f.env().gameActionDefinitions().byId("test:obedience");

                ActionView action = ActionView.builder(f.game())
                                .actionDefinitionId("test_bleed")
                                .actingMinionId(f.actor().id())
                                .actingPlayerId(f.alice().id())
                                .directed(true)
                                .blockingOrder(List.of(f.bob().id(), f.charles().id()))
                                .argument(Attributes.TARGET_PLAYER, f.bob().id())
                                .build();
                f.game().view().set(Attributes.CURRENT_ACTION, action.id());
                action.set(Attributes.CURRENT_BLOCKING_PLAYER, f.bob().id());
                action.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
                action.set(Attributes.IMPULSE_PLAYER, f.bob().id());
                f.game().view().setWindow(GameWindow.REACTION_WINDOW);

                // Obedience is NOT usable in SELECT_BLOCKERS
                assertThat(obedience.isUsable(f.game(), f.bobBlocker1())).isFalse();

                // Bob declares block -> BLOCK_ATTEMPT (stealth 0, intercept 0)
                action.declareBlock(f.bob().id(), f.bobBlocker1().id());
                assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
                assertThat(obedience.isUsable(f.game(), f.bobBlocker1())).isFalse();

                // Bob passes impulse to Alice -> Alice declares blocked -> ACTION_BLOCKED with
                // impulse on Bob
                action.passImpulse(f.bob().id());
                assertThat(action.impulsePlayerId()).contains(f.alice().id());
                action.declareBlocked(f.alice().id());
                assertThat(action.state()).isEqualTo(ActionState.ACTION_BLOCKED);
                assertThat(action.impulsePlayerId()).contains(f.bob().id());

                // Cannot withdraw from blocking or decline blocks in ACTION_BLOCKED
                assertThat(action.canPlayerDeclineBlocks(f.bob().id())).isFalse();
                assertThatThrownBy(() -> action.ceaseBlock(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> action.declineBlocks(f.bob().id()))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                // Reactions: Obedience and generic reaction ARE usable; +1 intercept reaction
                // is NOT usable
                assertThat(obedience.isUsable(f.game(), f.bobBlocker1())).isTrue();
                assertThat(genericReact.isUsable(f.game(), f.bobBlocker1())).isTrue();
                assertThat(interceptReact.isUsable(f.game(), f.bobBlocker1())).isFalse();

                // Bob plays Obedience -> resets consecutive passes so Bob -> Alice -> Charles
                // exchange impulse in ACTION_BLOCKED
                ActionEffectView obedienceEffect = ActionEffectView.builder(f.game())
                                .actionId(action.id())
                                .actionEffectDefinitionId("test:obedience_effect")
                                .effectKind(GameActionType.REACTION)
                                .subjectId(f.bobBlocker1().id())
                                .build();
                action.onEffectAttached(obedienceEffect);

                // Bob passes impulse to Alice -> Modifiers: generic modifier IS usable, +1
                // stealth modifier is NOT usable
                action.passImpulse(f.bob().id());
                assertThat(action.state()).isEqualTo(ActionState.ACTION_BLOCKED);
                assertThat(action.impulsePlayerId()).contains(f.alice().id());
                assertThat(bleedMod.isUsable(f.game(), f.actor())).isTrue();
                assertThat(stealthMod.isUsable(f.game(), f.actor())).isFalse();

                // Alice and Charles pass -> resolves as BLOCKED
                action.passImpulse(f.alice().id());
                action.passImpulse(f.charles().id());
                assertThat(action.state()).isEqualTo(ActionState.RESOLVING);
                assertThat(action.outcome()).contains(ActionOutcome.BLOCKED);
        }

        @Test
        void actingMinionAndActingPlayerShouldFailFastWhenEntityMissing() {
                Fixture f = createTableFixture(List.of());
                ActionView action = ActionView.builder(f.game())
                                .actionDefinitionId("test_bleed")
                                .actingMinionId(f.actor().id())
                                .actingPlayerId(f.alice().id())
                                .build();
                assertThat(action.actingMinion()).isEqualTo(f.actor());
                assertThat(action.actingPlayer()).isEqualTo(f.alice());

                action.set(Attributes.ACTING_MINION, UUID.randomUUID());
                assertThatThrownBy(action::actingMinion)
                                .isInstanceOf(EngineNoSuchElementException.class);

                action.set(Attributes.ACTING_PLAYER, UUID.randomUUID());
                assertThatThrownBy(action::actingPlayer)
                                .isInstanceOf(EngineNoSuchElementException.class);
        }
}
