package net.vekn.vtes.effects.standard;

import net.vekn.vtes.effects.definitions.ActionEffectDefinition;
import net.vekn.vtes.effects.definitions.ActionEffectDefinitions;
import net.vekn.vtes.effects.arguments.GameActionArgument;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitions;
import net.vekn.vtes.effects.arguments.NumberRangeArgument;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.DrawActionRole;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.DrawToHandSizeEvent;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StandardGameActionsTest {
        private Environment environment;
        private UUID gameId;
        private Entity gameEntity;
        private Entity playerEntity;

        @BeforeEach
        void setUp() {
                environment = Environment.builder()
                                .cards(StandardCards.create())
                                .views(Views.instance())
                                .gameActionDefinitions(StandardGameActions.create())
                                .build();

                gameId = UUID.randomUUID();
                gameEntity = EntityUtils.createTestGame(gameId);
                playerEntity = EntityUtils.player("Alice", gameId);
        }

        @Test
        void shouldDefineStandardDrawCardAction() {
                GameActionDefinition drawDef = StandardGameActions.drawCard();

                assertThat(drawDef.id()).isEqualTo(StandardGameActions.DRAW_CARD);
                assertThat(drawDef.name()).isEqualTo("Draw Card");
                assertThat(drawDef.type()).isEqualTo(GameActionType.USE);
                assertThat(drawDef.drawRole()).isEqualTo(DrawActionRole.STANDARD);
                assertThat(drawDef.arguments()).isEmpty();

                GameActionDefinitions defs = StandardGameActions.create();
                assertThat(defs.byId(StandardGameActions.DRAW_CARD)).isNotNull();
        }

        @Test
        void shouldExecuteDrawCardActionViaGameActionView() {
                Deck deck = Deck.builder()
                                .card("200016", 6)
                                .card("200001", 6)
                                .card("100001", 3)
                                .card("100002", 4)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .playerDeck(playerEntity.id(), deck, (d, c) -> true)
                                .build();

                GameView gameView = game.view();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                assertThat(player.hand()).isEmpty();
                assertThat(player.library()).hasSize(7);

                CardView expectedTopCard = player.library().getFirst();

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.DRAW_CARD)
                                .build();

                GameActionView actionView = gameView.newGameAction(chooseMsg);

                // Action transitions immediately to READY because it is a USE action with 0
                // arguments
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);
                assertThat(actionView.isReady()).isTrue();

                // Process GameActionFinalizeEvent from queue
                game.handleEvent();

                assertThat(gameView.currentGameAction()).isEmpty();
                assertThatThrownBy(() -> game.getView(actionView.id(), GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class);
                assertThat(player.hand()).hasSize(1);
                assertThat(player.hand().getFirst().id()).isEqualTo(expectedTopCard.id());
                assertThat(player.hand().getFirst().region()).isEqualTo(Region.HAND);
                assertThat(player.library()).hasSize(6);
        }

        @Test
        void shouldRejectDrawCardWhenLibraryIsEmpty() {
                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .build();

                GameView gameView = game.view();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                assertThat(player.library()).isEmpty();
                assertThat(StandardGameActions.drawCard().isUsable(game, player)).isFalse();

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.DRAW_CARD)
                                .build();

                assertThatThrownBy(() -> gameView.newGameAction(chooseMsg))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
                assertThat(gameView.currentGameAction()).isEmpty();
                assertThat(player.hand()).isEmpty();
        }

        @Test
        void shouldDefineDiscardCardActionRestrictedToDiscardPhaseWithDiscardAction() {
                GameActionDefinition discardDef = StandardGameActions.discardCard();

                assertThat(discardDef.id()).isEqualTo(StandardGameActions.DISCARD_CARD);
                assertThat(discardDef.name()).isEqualTo("Discard Card");
                assertThat(discardDef.type()).isEqualTo(GameActionType.USE);
                assertThat(discardDef.drawRole()).isEqualTo(DrawActionRole.NONE);
                assertThat(discardDef.arguments()).hasSize(1);
                assertThat(discardDef.arguments().getFirst().name()).isEqualTo(Attributes.TARGET_CARD);
                assertThat(environment.gameActionDefinitions().byId(StandardGameActions.DISCARD_CARD)).isNotNull();

                Entity p2Entity = EntityUtils.player("Bob", gameId);
                Entity handCard = EntityUtils.card("100001", Region.HAND, playerEntity.id());
                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(p2Entity)
                                .entity(handCard)
                                .build();
                game.reconcile();

                GameView gameView = game.view();
                PlayerView p1 = game.getView(playerEntity.id(), PlayerView.class);
                PlayerView p2 = game.getView(p2Entity.id(), PlayerView.class);
                gameView.setActivePlayer(p1.id());

                assertThat(discardDef.isAssignable(game, p1)).isTrue();
                assertThat(discardDef.isAssignable(game, gameView)).isFalse();

                // Not usable outside DISCARD phase
                for (Phase phase : Phase.values()) {
                        if (phase == Phase.DISCARD) {
                                continue;
                        }
                        gameView.setPhase(phase);
                        game.handleAllEvents();
                        assertThat(discardDef.isUsable(game, p1)).isFalse();
                        assertThat(discardDef.isUsable(game, p2)).isFalse();
                }

                // Entering DISCARD fires trigger granting 1 discard phase action to active player
                gameView.setPhase(Phase.DISCARD);
                assertThat(p1.discardActions()).isZero();
                assertThat(discardDef.isUsable(game, p1)).isFalse();

                game.handleAllEvents();
                assertThat(p1.discardActions()).isEqualTo(Constants.DISCARD_PHASE_ACTIONS);
                assertThat(discardDef.isUsable(game, p1)).isTrue();
                assertThat(discardDef.isUsable(game, p2)).isFalse();

                // Usable becomes false if hand is empty or discardActions == 0
                p1.set(Attributes.DISCARD_ACTIONS, 0);
                assertThat(discardDef.isUsable(game, p1)).isFalse();
                p1.set(Attributes.DISCARD_ACTIONS, 1);
                game.getView(handCard.id()).moveTo(Region.ASH_HEAP);
                p1.reconcile();
                assertThat(discardDef.isUsable(game, p1)).isFalse();
        }

        @Test
        void shouldValidateHandCardArgumentForDiscardCard() {
                Entity p2Entity = EntityUtils.player("Bob", gameId);
                Entity p1HandCard = EntityUtils.card("100001", Region.HAND, playerEntity.id());
                Entity p1LibraryCard = EntityUtils.card("100001", Region.LIBRARY, playerEntity.id());
                Entity p1AshHeapCard = EntityUtils.card("100002", Region.ASH_HEAP, playerEntity.id());
                Entity p2HandCard = EntityUtils.card("100001", Region.HAND, p2Entity.id());

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(p2Entity)
                                .entity(p1HandCard)
                                .entity(p1LibraryCard)
                                .entity(p1AshHeapCard)
                                .entity(p2HandCard)
                                .build();
                game.reconcile();

                GameView gameView = game.view();
                PlayerView p1 = game.getView(playerEntity.id(), PlayerView.class);
                gameView.setActivePlayer(p1.id());
                gameView.setPhase(Phase.DISCARD);
                game.handleAllEvents();
                GameActionView actionView = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId(StandardGameActions.DISCARD_CARD)
                                .build());

                var validator = StandardGameActions.handCardArgumentValidator();
                assertThat(validator.test(null, p1HandCard.id().toString())).isFalse();
                assertThat(validator.test(actionView, null)).isFalse();
                assertThat(validator.test(actionView, "   ")).isFalse();
                assertThat(validator.test(actionView, "not-a-uuid")).isFalse();
                assertThat(validator.test(actionView, UUID.randomUUID().toString())).isFalse();
                assertThat(validator.test(actionView, p1.id().toString())).isFalse();
                assertThat(validator.test(actionView, p2HandCard.id().toString())).isFalse();
                assertThat(validator.test(actionView, p1LibraryCard.id().toString())).isFalse();
                assertThat(validator.test(actionView, p1AshHeapCard.id().toString())).isFalse();
                assertThat(validator.test(actionView, p1HandCard.id().toString())).isTrue();

                assertThat(actionView.handleArgument(Attributes.TARGET_CARD, p2HandCard.id().toString())).isFalse();
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(game.queue().isEmpty()).isTrue();
        }

        @Test
        void shouldExecuteDiscardCardAndImmediatelyEnqueueDrawToHandSize() {
                Deck deck = Deck.builder()
                                .card("200016", 6)
                                .card("200001", 6)
                                .card("100001", 3)
                                .card("100002", 4)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .playerDeck(playerEntity.id(), deck, (d, c) -> true)
                                .build();

                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.HAND_SIZE, 3);
                CardView c0 = player.drawCard().orElseThrow();
                CardView c1 = player.drawCard().orElseThrow();
                CardView c2 = player.drawCard().orElseThrow();
                CardView expectedReplacement = player.library().getFirst();

                // Enter DISCARD phase -> begin-discard trigger grants 1 discard phase action
                game.view().setActivePlayer(player.id());
                game.view().setPhase(Phase.DISCARD);
                game.handleAllEvents();
                assertThat(player.discardActions()).isEqualTo(1);

                GameActionView actionView = game.view().newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.DISCARD_CARD)
                                .build());
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(actionView.currentArgumentName()).contains(Attributes.TARGET_CARD);

                game.input().receive(player.playerExternalId(), ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionView.id())
                                .argumentName(Attributes.TARGET_CARD)
                                .value(c1.id().toString())
                                .build());

                // Process argument event -> READY + Finalize event at head
                game.handleEvent();
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);

                // Process GameActionFinalizeEvent -> spends discard action, discards c1, queues
                // CheckGameStateEvent ahead of DrawToHandSizeEvent
                game.handleEvent();
                assertThat(player.discardActions()).isZero();
                assertThat(c1.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(player.ashHeap()).containsExactly(c1);
                assertThat(player.hand()).containsExactly(c0, c2);
                assertThat(game.view().currentGameAction()).isEmpty();
                assertThat(game.queue().peek()).isEqualTo(Events.checkGameState());
                assertThat(game.queue().toList()).containsExactly(
                                Events.checkGameState(),
                                Events.drawToHandsize(player.id()));

                // Drain DrawToHandSizeEvent -> DRAW_CARD refills hand back to 3
                while (game.handleEvent()) {
                        // drain
                }
                assertThat(player.hand()).containsExactly(c0, c2, expectedReplacement);
                assertThat(player.library()).hasSize(3);

                // Attempting a second DISCARD_CARD in the same discard phase is rejected
                assertThatThrownBy(() -> game.view().newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.DISCARD_CARD)
                                .build()))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
        }

        @Test
        void shouldDefineStandardInfluenceToAndInfluenceFromActions() {
                GameActionDefinition toDef = StandardGameActions.influenceTo();
                assertThat(toDef.id()).isEqualTo(StandardGameActions.INFLUENCE_TO);
                assertThat(toDef.name()).isEqualTo("Influence To");
                assertThat(toDef.type()).isEqualTo(GameActionType.USE);
                assertThat(toDef.arguments()).hasSize(1);
                assertThat(toDef.arguments().getFirst().name()).isEqualTo(Attributes.AMOUNT);

                GameActionDefinition fromDef = StandardGameActions.influenceFrom();
                assertThat(fromDef.id()).isEqualTo(StandardGameActions.INFLUENCE_FROM);
                assertThat(fromDef.name()).isEqualTo("Influence From");
                assertThat(fromDef.type()).isEqualTo(GameActionType.USE);
                assertThat(fromDef.arguments()).hasSize(1);
                assertThat(fromDef.arguments().getFirst().name()).isEqualTo(Attributes.AMOUNT);

                GameActionDefinitions defs = StandardGameActions.create();
                assertThat(defs.byId(StandardGameActions.INFLUENCE_TO)).isNotNull();
                assertThat(defs.byId(StandardGameActions.INFLUENCE_FROM)).isNotNull();
                assertThat(defs.byId(StandardGameActions.INFLUENCE_OUT)).isNotNull();
        }

                @Test
                void shouldRampInfluenceTransfersFrom1To4WhenEnteringInfluencePhase() {
                        Game game = new Game.Builder()
                                        .environment(environment)
                                        .id(gameId)
                                        .entity(gameEntity)
                                        .entity(playerEntity)
                                        .build();

                        GameView gameView = game.view();
                        gameView.setActivePlayer(playerEntity.id());
                        PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                        assertThat(player.transfers()).isZero();
                        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(Constants.INITIAL_INFLUENCE_TRANSFERS);

                        for (int expected : List.of(1, 2, 3, 4, 4)) {
                                gameView.setPhase(Phase.INFLUENCE);
                                game.handleAllEvents();
                                assertThat(player.transfers()).isEqualTo(expected);
                                gameView.setPhase(Phase.DISCARD);
                                game.handleAllEvents();
                        }
                }

                @Test
                void shouldExecuteInfluenceToWithSubjectAndAmount() {
                        Entity uncontrolledCard = Entity.builder()
                                        .type(EntityType.CARD)
                                        .attribute(Attributes.OWNER, playerEntity.id())
                                        .attribute(Attributes.CONTROLLER, playerEntity.id())
                                        .attribute(Attributes.CARD_ID, "200016")
                                        .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                        .attribute(Attributes.INDEX, 0)
                                        .attribute(Attributes.BLOOD, 0)
                                        .build();

                        Game game = new Game.Builder()
                                        .environment(environment)
                                        .id(gameId)
                                        .entity(gameEntity)
                                        .entity(playerEntity)
                                        .entity(uncontrolledCard)
                                        .build();

                        GameView gameView = game.view();
                        gameView.setActivePlayer(playerEntity.id());
                        gameView.set(Attributes.NEXT_INFLUENCE_TRANSFERS, Constants.INFLUENCE_TRANSFERS);
                        gameView.setPhase(Phase.INFLUENCE);
                        game.handleAllEvents();

                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                CardView subjectCard = game.getView(uncontrolledCard.id(), CardView.class);
                player.set(Attributes.POOL, 20);

                assertThat(player.transfers()).isEqualTo(4);
                assertThat(player.pool()).isEqualTo(20);
                assertThat(subjectCard.blood()).isZero();
                assertThat(player.uncontrolled()).hasSize(1);
                assertThat(player.uncontrolled().getFirst().id()).isEqualTo(uncontrolledCard.id());

                // Choose action with uncontrolled card as subject
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.INFLUENCE_TO)
                                .subjectId(uncontrolledCard.id())
                                .build();

                GameActionView actionView = gameView.newGameAction(chooseMsg);
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(actionView.subjectId()).contains(uncontrolledCard.id());
                assertThat(actionView.subject()).isPresent();

                // Provide amount = 2 via message -> event -> gameaction.handleArgument
                ProvideGameActionArgument argMsg = ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionView.id())
                                .argumentName(Attributes.AMOUNT)
                                .value("2")
                                .build();
                game.input().receive(player.playerExternalId(), argMsg);

                // Process GameActionArgumentEvent -> actionView.handleArgument() -> READY +
                // pushes GameActionFinalizeEvent
                game.handleEvent();
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);

                // Process GameActionFinalizeEvent -> evaluates action
                game.handleEvent();

                assertThat(player.transfers()).isEqualTo(2); // 4 - 2 = 2
                assertThat(player.pool()).isEqualTo(18); // 20 - 2 = 18
                assertThat(subjectCard.blood()).isEqualTo(2); // 0 + 2 = 2
        }

        @Test
        void shouldExecuteInfluenceFromWithSubjectAndAmount() {
                Entity uncontrolledCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016")
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 3)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(uncontrolledCard)
                                .build();

                GameView gameView = game.view();
                gameView.setActivePlayer(playerEntity.id());
                gameView.set(Attributes.NEXT_INFLUENCE_TRANSFERS, Constants.INFLUENCE_TRANSFERS);
                gameView.setPhase(Phase.INFLUENCE);
                game.handleAllEvents();

                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                CardView subjectCard = game.getView(uncontrolledCard.id(), CardView.class);
                player.set(Attributes.POOL, 20);

                assertThat(player.transfers()).isEqualTo(4);
                assertThat(player.pool()).isEqualTo(20);
                assertThat(subjectCard.blood()).isEqualTo(3);

                // Transfer 1 blood back to pool (costs 2 transfers)
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.INFLUENCE_FROM)
                                .subjectId(uncontrolledCard.id())
                                .build();

                GameActionView actionView = gameView.newGameAction(chooseMsg);

                ProvideGameActionArgument argMsg = ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionView.id())
                                .argumentName(Attributes.AMOUNT)
                                .value("1")
                                .build();
                game.input().receive(player.playerExternalId(), argMsg);

                // Process GameActionArgumentEvent -> actionView.handleArgument() -> READY +
                // pushes GameActionFinalizeEvent
                game.handleEvent();
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);

                // Process GameActionFinalizeEvent -> evaluates action
                game.handleEvent();

                assertThat(player.transfers()).isEqualTo(2); // 4 - 2 = 2
                assertThat(player.pool()).isEqualTo(21); // 20 + 1 = 21
                assertThat(subjectCard.blood()).isEqualTo(2); // 3 - 1 = 2
        }

        @Test
        void shouldCheckApplicabilityWithUncontrolledCardAsSubject() {
                Entity uncontrolledCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016")
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 2)
                                .build();

                Entity readyMinion = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, 2)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(uncontrolledCard)
                                .entity(readyMinion)
                                .build();

                GameView gameView = game.view();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                CardView subjectCard = game.getView(uncontrolledCard.id(), CardView.class);
                MinionView readyView = game.getView(readyMinion.id(), MinionView.class);
                player.set(Attributes.POOL, 10);
                player.set(Attributes.TRANSFERS, 4);

                GameActionDefinition toDef = StandardGameActions.influenceTo();
                GameActionDefinition fromDef = StandardGameActions.influenceFrom();

                // When subject is not in UNCONTROLLED region -> assignable is true
                // (minion/crypt), usable is false
                gameView.setPhase(Phase.INFLUENCE);
                assertThat(toDef.isAssignable(game, readyView)).isTrue();
                assertThat(fromDef.isAssignable(game, readyView)).isTrue();
                assertThat(toDef.isUsable(game, readyView)).isFalse();
                assertThat(fromDef.isUsable(game, readyView)).isFalse();

                // When phase is not INFLUENCE -> assignable is true, usable is false
                gameView.setPhase(Phase.UNLOCK);
                assertThat(toDef.isAssignable(game, subjectCard)).isTrue();
                assertThat(fromDef.isAssignable(game, subjectCard)).isTrue();
                assertThat(toDef.isUsable(game, subjectCard)).isFalse();
                assertThat(fromDef.isUsable(game, subjectCard)).isFalse();

                // Switch to INFLUENCE with 4 transfers, 10 pool, 2 blood -> usable is true
                gameView.setActivePlayer(player.id());
                gameView.setPhase(Phase.INFLUENCE);
                player.set(Attributes.TRANSFERS, 4);
                player.set(Attributes.POOL, 10);
                assertThat(toDef.isUsable(game, subjectCard)).isTrue();
                assertThat(fromDef.isUsable(game, subjectCard)).isTrue();

                // 1 transfer -> influenceTo usable (cost 1), influenceFrom not usable (cost 2)
                player.set(Attributes.TRANSFERS, 1);
                assertThat(toDef.isUsable(game, subjectCard)).isTrue();
                assertThat(fromDef.isUsable(game, subjectCard)).isFalse();

                // 0 transfers -> neither usable
                player.set(Attributes.TRANSFERS, 0);
                assertThat(toDef.isUsable(game, subjectCard)).isFalse();
                assertThat(fromDef.isUsable(game, subjectCard)).isFalse();

                // 0 blood -> influenceFrom not usable
                player.set(Attributes.TRANSFERS, 4);
                subjectCard.set(Attributes.BLOOD, 0);
                assertThat(toDef.isUsable(game, subjectCard)).isTrue();
                assertThat(fromDef.isUsable(game, subjectCard)).isFalse();
        }

        @Test
        void shouldRejectInfluenceWhenSubjectMissingOrInvalid() {
                Entity readyMinion = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, 2)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(readyMinion)
                                .build();

                GameView gameView = game.view();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.INFLUENCE);
                game.handleAllEvents();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.POOL, 10);

                // Subject not in uncontrolled region fails usability check in newGameAction
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.INFLUENCE_TO)
                                .subjectId(readyMinion.id())
                                .build();

                assertThatThrownBy(() -> gameView.newGameAction(chooseMsg))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
                assertThat(gameView.currentGameAction()).isEmpty();

                // Direct evaluator invocation still guards against invalid region
                GameActionView builtAction = GameActionView.builder(game)
                                .gameActionId(StandardGameActions.INFLUENCE_TO)
                                .ownerId(player.id())
                                .controllerId(player.id())
                                .attribute(Attributes.SUBJECT, readyMinion.id())
                                .build();
                ProvideGameActionArgument argMsg = ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(builtAction.id())
                                .argumentName(Attributes.AMOUNT)
                                .value("1")
                                .build();
                game.input().receive(player.playerExternalId(), argMsg);

                game.handleEvent();
                assertThatThrownBy(game::handleEvent)
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Subject card must be in the uncontrolled region");
        }

        @Test
        void shouldRejectInfluenceWhenAmountNonPositive() {
                Entity uncontrolledCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016")
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 2)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(uncontrolledCard)
                                .build();

                GameView gameView = game.view();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.INFLUENCE);
                game.handleAllEvents();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.POOL, 10);
                player.set(Attributes.TRANSFERS, 4);

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.INFLUENCE_TO)
                                .subjectId(uncontrolledCard.id())
                                .build();

                GameActionView actionView = gameView.newGameAction(chooseMsg);

                ProvideGameActionArgument argMsg = ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionView.id())
                                .argumentName(Attributes.AMOUNT)
                                .value("0")
                                .build();
                game.input().receive(player.playerExternalId(), argMsg);

                assertThatThrownBy(game::handleEvent)
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(actionView.optionalString(Attributes.AMOUNT)).isEmpty();
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(game.queue().isEmpty()).isTrue();
        }

        @Test
        void shouldRejectInfluenceWhenTransfersOrPoolInsufficient() {
                Entity uncontrolledCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016")
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 1)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(uncontrolledCard)
                                .build();

                GameView gameView = game.view();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.INFLUENCE);
                game.handleAllEvents();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.POOL, 1);
                player.set(Attributes.TRANSFERS, 1);

                // Insufficient pool for influenceTo with amount = 2
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.INFLUENCE_TO)
                                .subjectId(uncontrolledCard.id())
                                .build();

                GameActionView actionView = gameView.newGameAction(chooseMsg);

                ProvideGameActionArgument argMsg = ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionView.id())
                                .argumentName(Attributes.AMOUNT)
                                .value("2")
                                .build();
                game.input().receive(player.playerExternalId(), argMsg);

                assertThatThrownBy(game::handleEvent)
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(actionView.optionalString(Attributes.AMOUNT)).isEmpty();
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(game.queue().isEmpty()).isTrue();

                // Insufficient blood for influenceFrom with amount = 2
                player.set(Attributes.TRANSFERS, 4);
                ChooseGameAction chooseFromMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.INFLUENCE_FROM)
                                .subjectId(uncontrolledCard.id())
                                .build();

                GameActionView actionFromView = gameView.newGameAction(chooseFromMsg);

                ProvideGameActionArgument argFromMsg = ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionFromView.id())
                                .argumentName(Attributes.AMOUNT)
                                .value("2")
                                .build();
                game.input().receive(player.playerExternalId(), argFromMsg);

                assertThatThrownBy(game::handleEvent)
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(actionFromView.optionalString(Attributes.AMOUNT)).isEmpty();
                assertThat(actionFromView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(game.queue().isEmpty()).isTrue();
        }

        @Test
        void shouldExecuteInfluenceOutMovingCardToReady() {
                Entity uncontrolledCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016") // Adrianne, capacity 6
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 6)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(uncontrolledCard)
                                .build();

                GameView gameView = game.view();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.INFLUENCE);
                game.handleAllEvents();

                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                CardView subjectCard = game.getView(uncontrolledCard.id(), CardView.class);

                assertThat(subjectCard.capacity()).isEqualTo(6);
                assertThat(subjectCard.blood()).isEqualTo(6);
                assertThat(player.uncontrolled()).hasSize(1);
                assertThat(subjectCard.region()).isEqualTo(Region.UNCONTROLLED);

                // Choose INFLUENCE_OUT with the card as subject
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.INFLUENCE_OUT)
                                .subjectId(uncontrolledCard.id())
                                .build();

                GameActionView actionView = gameView.newGameAction(chooseMsg);

                // Influence out has no arguments -> ready immediately
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);

                // Evaluate action via queue event
                game.handleEvent();

                assertThat(subjectCard.region()).isEqualTo(Region.READY);
                assertThat(player.uncontrolled()).isEmpty();
        }

        @Test
        void shouldCheckApplicabilityForInfluenceOut() {
                Entity uncontrolledCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016") // Adrianne, capacity 6
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 5)
                                .build();

                Entity readyCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 6)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(uncontrolledCard)
                                .entity(readyCard)
                                .build();

                GameView gameView = game.view();
                CardView subjectCard = game.getView(uncontrolledCard.id(), CardView.class);
                CardView readyCardView = game.getView(readyCard.id(), CardView.class);
                GameActionDefinition def = StandardGameActions.influenceOut();

                // Blood 5 < capacity 6 -> assignable true, usable false
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.INFLUENCE);
                assertThat(def.isAssignable(game, subjectCard)).isTrue();
                assertThat(def.isUsable(game, subjectCard)).isFalse();

                // Blood 6 >= capacity 6 -> usable true
                subjectCard.set(Attributes.BLOOD, 6);
                assertThat(def.isUsable(game, subjectCard)).isTrue();

                // Blood 7 > capacity 6 -> usable true
                subjectCard.set(Attributes.BLOOD, 7);
                assertThat(def.isUsable(game, subjectCard)).isTrue();

                // Wrong phase (UNLOCK) -> usable false
                gameView.setPhase(Phase.UNLOCK);
                assertThat(def.isUsable(game, subjectCard)).isFalse();

                // Wrong region (READY) -> usable false
                gameView.setPhase(Phase.INFLUENCE);
                assertThat(def.isUsable(game, readyCardView)).isFalse();

                // Null subject -> false for both
                assertThat(def.isAssignable(game, null)).isFalse();
                assertThat(def.isUsable(game, null)).isFalse();
        }

        @Test
        void shouldDefineAndCheckAssignabilityAndUsabilityForBleedHuntRescueAndDiablerie() {
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016") // Adrianne (Vampire)
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Entity imbuedEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200102") // Anna (Imbued)
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Entity equipmentEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100001") // .44 Magnum (Equipment)
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Entity allyEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100039") // Alia, God's Messenger (Ally)
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Entity torporVampireEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200022") // Agrippina
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 1)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(vampireEntity)
                                .entity(torporVampireEntity)
                                .entity(imbuedEntity)
                                .entity(equipmentEntity)
                                .entity(allyEntity)
                                .build();

                GameView gameView = game.view();
                CardView vampireView = game.getView(vampireEntity.id(), CardView.class);
                CardView torporVampireView = game.getView(torporVampireEntity.id(), CardView.class);
                CardView imbuedView = game.getView(imbuedEntity.id(), CardView.class);
                CardView equipmentView = game.getView(equipmentEntity.id(), CardView.class);
                CardView allyView = game.getView(allyEntity.id(), CardView.class);

                GameActionDefinition bleedDef = environment.gameActionDefinitions().byId(StandardGameActions.BLEED);
                GameActionDefinition huntDef = environment.gameActionDefinitions().byId(StandardGameActions.HUNT);
                GameActionDefinition rescueDef = environment.gameActionDefinitions().byId(StandardGameActions.RESCUE);
                GameActionDefinition diablerieDef = environment.gameActionDefinitions()
                                .byId(StandardGameActions.DIABLERIE);

                assertThat(bleedDef.type()).isEqualTo(GameActionType.ACTION);
                assertThat(bleedDef.arguments()).isEmpty();
                assertThat(huntDef.type()).isEqualTo(GameActionType.ACTION);
                assertThat(rescueDef.type()).isEqualTo(GameActionType.ACTION);
                assertThat(diablerieDef.type()).isEqualTo(GameActionType.ACTION);

                // Assignability: Vampire gets all four; Imbued and Ally get bleed only; Equipment gets none
                assertThat(bleedDef.isAssignable(game, vampireView)).isTrue();
                assertThat(huntDef.isAssignable(game, vampireView)).isTrue();
                assertThat(rescueDef.isAssignable(game, vampireView)).isTrue();
                assertThat(diablerieDef.isAssignable(game, vampireView)).isTrue();

                assertThat(bleedDef.isAssignable(game, imbuedView)).isTrue();
                assertThat(huntDef.isAssignable(game, imbuedView)).isFalse();
                assertThat(rescueDef.isAssignable(game, imbuedView)).isFalse();
                assertThat(diablerieDef.isAssignable(game, imbuedView)).isFalse();

                assertThat(bleedDef.isAssignable(game, allyView)).isTrue();
                assertThat(huntDef.isAssignable(game, allyView)).isFalse();
                assertThat(rescueDef.isAssignable(game, allyView)).isFalse();
                assertThat(diablerieDef.isAssignable(game, allyView)).isFalse();

                assertThat(bleedDef.isAssignable(game, equipmentView)).isFalse();
                assertThat(huntDef.isAssignable(game, equipmentView)).isFalse();
                assertThat(rescueDef.isAssignable(game, equipmentView)).isFalse();
                assertThat(diablerieDef.isAssignable(game, equipmentView)).isFalse();

                // Usability: vampire in UNCONTROLLED -> false even in MINION phase
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.MINION);
                assertThat(bleedDef.isUsable(game, vampireView)).isFalse();
                assertThat(huntDef.isUsable(game, vampireView)).isFalse();

                // Imbued and Ally in READY and MINION phase -> bleed usable
                assertThat(bleedDef.isUsable(game, imbuedView)).isTrue();
                assertThat(bleedDef.isUsable(game, allyView)).isTrue();
                assertThat(allyView.gameActions()).extracting(GameActionDefinition::id)
                                .contains(StandardGameActions.BLEED);

                // Vampire moved to READY during INFLUENCE -> not usable
                vampireView.moveTo(Region.READY);
                gameView.setPhase(Phase.INFLUENCE);
                assertThat(bleedDef.isUsable(game, vampireView)).isFalse();
                assertThat(huntDef.isUsable(game, vampireView)).isFalse();

                // In MINION phase while ready and unlocked -> bleed and hunt usable;
                // rescue and diablerie require a vampire in torpor
                gameView.setPhase(Phase.MINION);
                assertThat(bleedDef.isUsable(game, vampireView)).isTrue();
                assertThat(huntDef.isUsable(game, vampireView)).isTrue();
                assertThat(rescueDef.isUsable(game, vampireView)).isFalse();
                assertThat(diablerieDef.isUsable(game, vampireView)).isFalse();

                // With a vampire in TORPOR -> rescue and diablerie become usable
                torporVampireView.moveTo(Region.TORPOR);
                assertThat(rescueDef.isUsable(game, vampireView)).isTrue();
                assertThat(diablerieDef.isUsable(game, vampireView)).isTrue();

                // Locked -> not usable
                vampireView.set(Attributes.LOCKED, true);
                assertThat(bleedDef.isUsable(game, vampireView)).isFalse();
                assertThat(huntDef.isUsable(game, vampireView)).isFalse();

                // Contested -> not usable
                vampireView.set(Attributes.LOCKED, false);
                vampireView.contest();
                assertThat(bleedDef.isUsable(game, vampireView)).isFalse();
                assertThat(diablerieDef.isUsable(game, vampireView)).isFalse();
        }

        @Test
        void shouldRejectInfluenceOutWhenBloodBelowCapacity() {
                Entity uncontrolledCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016") // Adrianne, capacity 6
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 5)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(uncontrolledCard)
                                .build();

                GameView gameView = game.view();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.INFLUENCE);
                game.handleAllEvents();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(StandardGameActions.INFLUENCE_OUT)
                                .subjectId(uncontrolledCard.id())
                                .build();

                assertThatThrownBy(() -> gameView.newGameAction(chooseMsg))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
                assertThat(gameView.currentGameAction()).isEmpty();

                // Direct evaluator invocation still guards against insufficient blood
                GameActionView.builder(game)
                                .gameActionId(StandardGameActions.INFLUENCE_OUT)
                                .ownerId(player.id())
                                .controllerId(player.id())
                                .attribute(Attributes.SUBJECT, uncontrolledCard.id())
                                .build();

                assertThatThrownBy(game::handleEvent)
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Insufficient blood for influenceOut");
        }

        @Test
        void shouldValidateTargetMinionAndEvaluateDisciplineMasterCard() {
                // Anneke (200106): dom AUS CEL PRE -> has superior AUS, inferior dom
                Entity superiorAusVampire = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200106")
                                .attribute(Attributes.REGION, Region.READY)
                                .build();

                // Aabbt Kindred (200001): pre ser -> no AUS, inferior pre
                Entity noAusVampire = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .build();

                // Anna (200102): Imbued (not a vampire)
                Entity imbuedEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200102")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                // Equipment in play (not a vampire)
                Entity equipmentEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100001")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                // Auspex Master card (100114) in Alice's hand (plus second copy in hand)
                Entity auspexEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Entity secondAuspexEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 1)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(superiorAusVampire)
                                .entity(noAusVampire)
                                .entity(imbuedEntity)
                                .entity(equipmentEntity)
                                .entity(auspexEntity)
                                .entity(secondAuspexEntity)
                                .build();

                game.reconcile();
                GameView gameView = game.view();
                gameView.randomOrder();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.MASTER_ACTIONS, 1);
                CardView auspexCard = game.getView(auspexEntity.id(), CardView.class);
                CardView secondAuspexCard = game.getView(secondAuspexEntity.id(), CardView.class);
                MinionView targetVampire = game.getView(noAusVampire.id(), MinionView.class);

                assertThat(targetVampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE)
                                .value())
                                .isEqualTo(DisciplineLevel.NONE);
                assertThat(targetVampire.capacity()).isEqualTo(4);

                GameActionDefinition auspexDef = environment.gameActionDefinitions().byId("100114");
                assertThat(auspexDef.type()).isEqualTo(GameActionType.MASTER);
                assertThat(auspexDef.arguments()).hasSize(1);
                assertThat(auspexDef.arguments().getFirst().name()).isEqualTo(Attributes.TARGET_MINION);
                assertThat(auspexDef.isAssignable(game, player)).isTrue();
                assertThat(auspexDef.isUsable(game, player)).isTrue();
                player.set(Attributes.MASTER_ACTIONS, 0);
                assertThat(auspexDef.isUsable(game, player)).isFalse();
                player.set(Attributes.MASTER_ACTIONS, 1);

                // Choose Auspex Master card in hand
                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId("100114")
                                .subjectId(auspexCard.id())
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);

                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(actionView.currentArgumentName()).contains(Attributes.TARGET_MINION);

                GameActionArgument targetArg = auspexDef.arguments().getFirst();
                assertThat(targetArg.validate(actionView, (String) null)).isFalse();
                assertThat(targetArg.validate(actionView, "   ")).isFalse();
                assertThat(targetArg.validate(actionView, "not-a-uuid")).isFalse();
                assertThat(targetArg.validate(actionView, UUID.randomUUID().toString())).isFalse();
                assertThat(targetArg.validate(actionView, superiorAusVampire.id().toString())).isFalse();
                assertThat(targetArg.validate(actionView, imbuedEntity.id().toString())).isFalse();
                assertThat(targetArg.validate(actionView, equipmentEntity.id().toString())).isFalse();
                assertThat(targetArg.validate(actionView, player.id().toString())).isFalse();
                assertThat(targetArg.validate(actionView, targetVampire.id().toString())).isTrue();

                // Vampire with only inferior Dominate can target Dominate Master card (100572)
                GameActionDefinition dominateDef = environment.gameActionDefinitions().byId("100572");
                assertThat(dominateDef.arguments().getFirst().validate(actionView, superiorAusVampire.id().toString()))
                                .isTrue();

                // Invalid target supplied via argument message is rejected and state stays
                // GATHERING_ARGUMENTS
                ProvideGameActionArgument invalidTargetMsg = ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionView.id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(superiorAusVampire.id().toString())
                                .build();
                game.input().receive(player.playerExternalId(), invalidTargetMsg);
                assertThatThrownBy(game::handleEvent)
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(actionView.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
                assertThat(actionView.optionalString(Attributes.TARGET_MINION)).isEmpty();

                // Valid vampire without superior Auspex is accepted -> single-player cancel
                // window closes immediately
                ProvideGameActionArgument validTargetMsg = ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionView.id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(targetVampire.id().toString())
                                .build();
                game.input().receive(player.playerExternalId(), validTargetMsg);
                game.handleEvent();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);
                assertThat(actionView.state()).isEqualTo(GameActionState.READY);

                // Process GameActionFinalizeEvent -> evaluates Auspex, puts it into play
                // attached to targetMinion
                game.handleEvent();
                assertThat(gameView.currentGameAction()).isEmpty();
                assertThat(auspexCard.region()).isEqualTo(Region.IN_PLAY);
                assertThat(auspexCard.attachedToId()).contains(targetVampire.id());
                assertThat(targetVampire.attachedViews()).containsExactly(auspexCard);
                assertThat(player.hand()).containsExactly(secondAuspexCard);

                // In play: grants +1 Auspex level (NONE -> INFERIOR) and +1 capacity (4 -> 5)
                assertThat(targetVampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE)
                                .value())
                                .isEqualTo(DisciplineLevel.INFERIOR);
                assertThat(targetVampire.capacity()).isEqualTo(5);
                assertThat(targetVampire.integerValue(Attributes.CAPACITY, 0).description())
                                .containsExactly("Base from card Aabbt Kindred (G2)", "+1 capacity from Auspex");
                assertThat(player.masterActions()).isZero();

                // Advance past MASTER phase and start next MASTER phase to replenish 1 master
                // action
                gameView.nextPhase();
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                assertThat(player.masterActions()).isEqualTo(1);

                // Second Auspex copy upgrades INFERIOR -> SUPERIOR and capacity 5 -> 6
                ChooseGameAction secondChooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId("100114")
                                .subjectId(secondAuspexCard.id())
                                .build();
                GameActionView secondActionView = gameView.newGameAction(secondChooseMsg);
                assertThat(targetArg.validate(secondActionView, targetVampire.id().toString())).isTrue();
                secondActionView.handleArgument(Attributes.TARGET_MINION, targetVampire.id().toString());
                gameView.passCancelPriority();
                game.handleEvent();

                assertThat(secondAuspexCard.region()).isEqualTo(Region.IN_PLAY);
                assertThat(targetVampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE)
                                .value())
                                .isEqualTo(DisciplineLevel.SUPERIOR);
                assertThat(targetVampire.capacity()).isEqualTo(6);
                assertThat(player.hand()).isEmpty();

                // Once vampire reaches SUPERIOR Auspex, another Auspex master cannot target
                // them
                assertThat(targetArg.validate(secondActionView, targetVampire.id().toString())).isFalse();

                // Moving first Auspex out of play removes its effects -> back to INFERIOR and
                // capacity 5
                auspexCard.moveTo(Region.ASH_HEAP);
                assertThat(targetVampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE)
                                .value())
                                .isEqualTo(DisciplineLevel.INFERIOR);
                assertThat(targetVampire.capacity()).isEqualTo(5);
                assertThat(targetArg.validate(secondActionView, targetVampire.id().toString())).isTrue();
        }

        @Test
        void shouldApplyMaleficiaAndStrigaEffectsWithoutCapacityIncrease() {
                // Aabbt Kindred (200001): capacity 4, pre ser
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .build();

                Entity maleficia1Entity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "101149")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Entity maleficia2Entity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "101149")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 1)
                                .build();
                Entity strigaEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "101884")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 2)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(vampireEntity)
                                .entity(maleficia1Entity)
                                .entity(maleficia2Entity)
                                .entity(strigaEntity)
                                .build();

                game.reconcile();
                GameView gameView = game.view();
                gameView.randomOrder();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.MASTER_ACTIONS, 1);
                MinionView vampire = game.getView(vampireEntity.id(), MinionView.class);
                CardView maleficia1 = game.getView(maleficia1Entity.id(), CardView.class);
                CardView striga = game.getView(strigaEntity.id(), CardView.class);

                // Play first Maleficia (101149)
                GameActionView action1 = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId("101149")
                                .subjectId(maleficia1.id())
                                .build());
                action1.handleArgument(Attributes.TARGET_MINION, vampire.id().toString());
                gameView.passCancelPriority();
                game.handleEvent();

                assertThat(maleficia1.region()).isEqualTo(Region.IN_PLAY);
                assertThat(vampire.enumValue(Disciplines.MALEFICIA, DisciplineLevel.class, DisciplineLevel.NONE)
                                .value())
                                .isEqualTo(DisciplineLevel.INFERIOR);
                assertThat(vampire.capacity()).isEqualTo(4);

                // Play second Maleficia -> upgrades Maleficia to SUPERIOR, capacity still
                // unchanged (4)
                gameView.nextPhase();
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                GameActionView action2 = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId("101149")
                                .subjectId(maleficia2Entity.id())
                                .build());
                action2.handleArgument(Attributes.TARGET_MINION, vampire.id().toString());
                gameView.passCancelPriority();
                game.handleEvent();

                assertThat(vampire.enumValue(Disciplines.MALEFICIA, DisciplineLevel.class, DisciplineLevel.NONE)
                                .value())
                                .isEqualTo(DisciplineLevel.SUPERIOR);
                assertThat(vampire.capacity()).isEqualTo(4);

                // Play Striga (101884) -> grants Striga INFERIOR, capacity still unchanged (4)
                gameView.nextPhase();
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                GameActionView action3 = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId("101884")
                                .subjectId(striga.id())
                                .build());
                action3.handleArgument(Attributes.TARGET_MINION, vampire.id().toString());
                gameView.passCancelPriority();
                game.handleEvent();

                assertThat(striga.region()).isEqualTo(Region.IN_PLAY);
                assertThat(vampire.enumValue(Disciplines.STRIGA, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.INFERIOR);
                assertThat(vampire.capacity()).isEqualTo(4);

                // Moving Striga out of play removes the Striga effect
                striga.moveTo(Region.ASH_HEAP);
                assertThat(vampire.enumValue(Disciplines.STRIGA, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.NONE);
        }

        @Test
        void shouldThrowWhenDisciplineMasterSubjectIsMissing() {
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(vampireEntity)
                                .build();

                game.reconcile();
                GameView gameView = game.view();
                gameView.randomOrder();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.MASTER_ACTIONS, 1);
                GameActionDefinition auspexDef = environment.gameActionDefinitions().byId("100114");

                ChooseGameAction chooseMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId("100114")
                                .build();
                GameActionView actionView = gameView.newGameAction(chooseMsg);
                actionView.handleArgument(Attributes.TARGET_MINION, vampireEntity.id().toString());
                gameView.passCancelPriority();

                assertThatThrownBy(game::handleEvent)
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Subject is missing for discipline master action");
        }

        @Test
        void shouldTrackAuspexMasterEffectsAcrossAttachContestRestoreAndRemoval() {
                // 1. Choose vampire without Auspex: Aabbt Kindred (200001), base capacity 4,
                // disciplines pre ser
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .build();

                Entity auspex1Entity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Entity auspex2Entity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 1)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(vampireEntity)
                                .entity(auspex1Entity)
                                .entity(auspex2Entity)
                                .build();

                game.reconcile();
                GameView gameView = game.view();
                gameView.randomOrder();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();

                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.MASTER_ACTIONS, 1);
                MinionView vampire = game.getView(vampireEntity.id(), MinionView.class);
                CardView auspex1 = game.getView(auspex1Entity.id(), CardView.class);
                CardView auspex2 = game.getView(auspex2Entity.id(), CardView.class);
                GameActionDefinition auspexDef = environment.gameActionDefinitions().byId("100114");
                GameActionArgument targetArg = auspexDef.arguments().getFirst();

                // Initial baseline: no Auspex, base capacity 4, nothing attached
                assertThat(vampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.NONE);
                assertThat(vampire.capacity()).isEqualTo(4);
                assertThat(vampire.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(4);
                assertThat(vampire.attachedViews()).isEmpty();
                assertThat(CardRequirements.hasDiscipline("aus").test(game, vampire)).isFalse();

                // 2. Attach first Auspex master card via action invocation -> INFERIOR Auspex
                // and capacity 5
                invokeDisciplineMaster(game, gameView, player, auspexDef, auspex1, vampire);

                assertThat(auspex1.region()).isEqualTo(Region.IN_PLAY);
                assertThat(auspex1.attachedToId()).contains(vampire.id());
                assertThat(vampire.attachedViews()).containsExactly(auspex1);
                assertThat(vampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.INFERIOR);
                assertThat(vampire.capacity()).isEqualTo(5);
                assertThat(vampire.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(5);
                assertThat(CardRequirements.hasDiscipline("aus").test(game, vampire)).isTrue();
                assertThat(CardRequirements.hasSuperiorDiscipline("aus").test(game, vampire)).isFalse();

                // 3. Attach second Auspex master card -> SUPERIOR Auspex and capacity 6
                gameView.nextPhase();
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                invokeDisciplineMaster(game, gameView, player, auspexDef, auspex2, vampire);

                assertThat(auspex2.region()).isEqualTo(Region.IN_PLAY);
                assertThat(auspex2.attachedToId()).contains(vampire.id());
                assertThat(vampire.attachedViews()).containsExactly(auspex1, auspex2);
                assertThat(vampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.SUPERIOR);
                assertThat(vampire.capacity()).isEqualTo(6);
                assertThat(vampire.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(6);
                assertThat(CardRequirements.hasSuperiorDiscipline("aus").test(game, vampire)).isTrue();

                GameActionView checkAction = GameActionView.builder(game)
                                .gameActionId("100114")
                                .ownerId(player.id())
                                .controllerId(player.id())
                                .build();
                assertThat(targetArg.validate(checkAction, vampire.id().toString())).isFalse();
                game.removeGameAction(checkAction);

                // 4. Move vampire into CONTESTED -> capacity and disciplines revert to base
                // (not affected by master cards)
                vampire.moveTo(Region.CONTESTED);

                assertThat(vampire.region()).isEqualTo(Region.CONTESTED);
                assertThat(vampire.isContested()).isTrue();
                assertThat(vampire.isInPlay()).isFalse();
                assertThat(vampire.allAttributeEffects()).isEmpty();
                assertThat(vampire.capacity()).isEqualTo(4);
                assertThat(vampire.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(4);
                assertThat(vampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.NONE);

                // 5. Move vampire back to READY -> attached effects take place again (SUPERIOR
                // Auspex, capacity 6)
                vampire.moveTo(Region.READY);

                assertThat(vampire.region()).isEqualTo(Region.READY);
                assertThat(vampire.isContested()).isFalse();
                assertThat(vampire.isInPlay()).isTrue();
                assertThat(vampire.attachedViews()).containsExactly(auspex1, auspex2);
                assertThat(vampire.allAttributeEffects()).hasSize(4);
                assertThat(vampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.SUPERIOR);
                assertThat(vampire.capacity()).isEqualTo(6);
                assertThat(vampire.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(6);

                // 6. Remove one Auspex master card -> drops back to INFERIOR Auspex and
                // capacity 5
                vampire.detachView(auspex1);
                auspex1.moveTo(Region.REMOVED);

                assertThat(auspex1.region()).isEqualTo(Region.REMOVED);
                assertThat(auspex1.attachedToId()).isEmpty();
                assertThat(auspex1.providedAttributeEffects(vampire)).isEmpty();
                assertThat(vampire.attachedViews()).containsExactly(auspex2);
                assertThat(vampire.allAttributeEffects()).hasSize(2);
                assertThat(vampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.INFERIOR);
                assertThat(vampire.capacity()).isEqualTo(5);
                assertThat(vampire.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(5);
                assertThat(CardRequirements.hasDiscipline("aus").test(game, vampire)).isTrue();
                assertThat(CardRequirements.hasSuperiorDiscipline("aus").test(game, vampire)).isFalse();

                GameActionView recheckAction = GameActionView.builder(game)
                                .gameActionId("100114")
                                .ownerId(player.id())
                                .controllerId(player.id())
                                .build();
                assertThat(targetArg.validate(recheckAction, vampire.id().toString())).isTrue();
                game.removeGameAction(recheckAction);
        }

        private void invokeDisciplineMaster(
                        Game game,
                        GameView gameView,
                        PlayerView player,
                        GameActionDefinition definition,
                        CardView masterCard,
                        MinionView targetMinion) {
                GameActionView actionView = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .actionId(definition.id())
                                .subjectId(masterCard.id())
                                .build());
                game.input().receive(player.playerExternalId(), ProvideGameActionArgument.builder()
                                .gameId(gameId)
                                .playerId(player.id())
                                .gameActionId(actionView.id())
                                .argumentName(Attributes.TARGET_MINION)
                                .value(targetMinion.id().toString())
                                .build());
                while (game.handleEvent() && gameView.currentWindow() != GameWindow.CANCEL_WINDOW) {
                        // drain argument event
                }
                gameView.passCancelPriority();
                while (game.handleEvent()) {
                        // drain finalize and CheckGameStateEvent
                }
        }

        @Test
        void shouldCancelOtherPlayersMasterCardWithSuddenReversal() {
                Entity p2Entity = EntityUtils.player("Bob", gameId);
                Entity p3Entity = EntityUtils.player("Charlie", gameId);
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, 1)
                                .build();
                Entity auspexEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Entity suddenEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, p2Entity.id())
                                .attribute(Attributes.CONTROLLER, p2Entity.id())
                                .attribute(Attributes.CARD_ID, "101896")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(p2Entity)
                                .entity(p3Entity)
                                .entity(vampireEntity)
                                .entity(auspexEntity)
                                .entity(suddenEntity)
                                .build();

                game.reconcile();
                GameView gameView = game.view();
                PlayerView p1 = game.getView(playerEntity.id(), PlayerView.class);
                PlayerView p2 = game.getView(p2Entity.id(), PlayerView.class);
                PlayerView p3 = game.getView(p3Entity.id(), PlayerView.class);
                p1.set(Attributes.MASTER_ACTIONS, 1);
                p2.set(Attributes.MASTER_ACTIONS, 1);
                p3.set(Attributes.MASTER_ACTIONS, 1);
                p1.set(Attributes.PREY, p2.id());
                p1.set(Attributes.PREDATOR, p3.id());
                p2.set(Attributes.PREY, p3.id());
                p2.set(Attributes.PREDATOR, p1.id());
                p3.set(Attributes.PREY, p1.id());
                p3.set(Attributes.PREDATOR, p2.id());

                gameView.setActivePlayer(p1.id());
                gameView.setPhase(Phase.MASTER);
                gameView.setWindow(GameWindow.MASTER_PHASE);

                MinionView vampire = game.getView(vampireEntity.id(), MinionView.class);
                CardView auspexCard = game.getView(auspexEntity.id(), CardView.class);
                CardView suddenCard = game.getView(suddenEntity.id(), CardView.class);
                GameActionDefinition suddenDef = environment.gameActionDefinitions().byId("101896");

                assertThat(suddenDef.type()).isEqualTo(GameActionType.MASTER);
                assertThat(suddenDef.isAssignable(game, p2)).isTrue();
                assertThat(suddenDef.isAssignable(game, vampire)).isFalse();
                assertThat(suddenDef.isUsable(game, p2)).isFalse();

                // Cardless bleed skips CANCEL_WINDOW and proceeds directly to ACTION_DECLARATION
                gameView.setPhase(Phase.MINION);
                gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId(StandardGameActions.BLEED)
                                .subjectId(vampire.id())
                                .build());
                while (game.handleEvent()) {
                        // finalize into ActionView
                }
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);
                assertThat(suddenDef.isUsable(game, p2)).isFalse();
                gameView.currentAction().orElseThrow().fail();
                while (game.handleEvent()) {
                        // resolve failed action
                }
                gameView.setPhase(Phase.MASTER);
                gameView.setWindow(GameWindow.MASTER_PHASE);

                // Player 1 plays Auspex Master card targeting vampire (spends 1 master action)
                GameActionView auspexAction = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId("100114")
                                .subjectId(auspexCard.id())
                                .build());
                assertThat(p1.masterActions()).isZero();
                assertThat(auspexCard.region()).isEqualTo(Region.AS_IS_PLAYED);
                assertThat(p1.hand()).isEmpty();
                auspexAction.handleArgument(Attributes.TARGET_MINION, vampire.id().toString());
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.priorityPlayerId()).contains(p2.id());

                // Only p2 (priority player, not p1's own master action, not p3 without
                // priority) can use Sudden Reversal
                assertThat(suddenDef.isUsable(game, p1)).isFalse();
                assertThat(suddenDef.isUsable(game, p2)).isTrue();
                assertThat(suddenDef.isUsable(game, p3)).isFalse();
                p2.set(Attributes.MASTER_ACTIONS, 0);
                assertThat(suddenDef.isUsable(game, p2)).isFalse();
                p2.set(Attributes.MASTER_ACTIONS, 1);

                // Player 2 plays Sudden Reversal -> spends p2's master action and opens nested
                // cancel window with p3 holding priority
                GameActionView suddenAction = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p2.id())
                                .actionId("101896")
                                .subjectId(suddenCard.id())
                                .build());
                assertThat(p2.masterActions()).isZero();
                assertThat(suddenCard.region()).isEqualTo(Region.AS_IS_PLAYED);
                assertThat(p2.hand()).isEmpty();
                assertThat(suddenAction.parent()).isSameAs(auspexAction);
                assertThat(gameView.priorityPlayerId()).contains(p3.id());

                // p3 and p1 pass cancel priority on Sudden Reversal -> transitions READY and
                // finalizes
                gameView.passCancelPriority();
                gameView.passCancelPriority();
                assertThat(suddenAction.state()).isEqualTo(GameActionState.READY);

                game.handleEvent();

                // Sudden Reversal moved itself to p2's ash heap, marked auspexAction CANCELLED,
                // and closed auspexAction's cancel window
                assertThat(suddenCard.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(p2.hand()).isEmpty();
                assertThat(p2.ashHeap()).containsExactly(suddenCard);
                assertThat(auspexAction.state()).isEqualTo(GameActionState.CANCELLED);
                assertThat(gameView.currentGameAction()).contains(auspexAction);
                assertThat(auspexCard.region()).isEqualTo(Region.AS_IS_PLAYED);
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);

                // Drain CheckGameStateEvent, then finalize auto-queued cancelled Auspex action
                // -> moves auspexCard to p1 ash heap, master action remains spent
                assertThat(game.queue().peek()).isEqualTo(Events.checkGameState());
                game.handleEvent();
                game.handleEvent();

                assertThat(gameView.currentGameAction()).isEmpty();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);
                assertThat(auspexCard.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(p1.hand()).isEmpty();
                assertThat(p1.ashHeap()).containsExactly(auspexCard);
                assertThat(p1.masterActions()).isZero();
                assertThat(vampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.NONE);
                assertThat(vampire.capacity()).isEqualTo(4);
                assertThat(vampire.attachedViews()).isEmpty();
        }

        @Test
        void shouldAllowCancellingSuddenReversalWithAnotherSuddenReversal() {
                Entity p2Entity = EntityUtils.player("Bob", gameId);
                Entity p3Entity = EntityUtils.player("Charlie", gameId);
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, 1)
                                .build();
                Entity auspexEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Entity sudden1Entity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, p2Entity.id())
                                .attribute(Attributes.CONTROLLER, p2Entity.id())
                                .attribute(Attributes.CARD_ID, "101896")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Entity sudden2Entity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, p3Entity.id())
                                .attribute(Attributes.CONTROLLER, p3Entity.id())
                                .attribute(Attributes.CARD_ID, "101896")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(p2Entity)
                                .entity(p3Entity)
                                .entity(vampireEntity)
                                .entity(auspexEntity)
                                .entity(sudden1Entity)
                                .entity(sudden2Entity)
                                .build();

                game.reconcile();
                GameView gameView = game.view();
                PlayerView p1 = game.getView(playerEntity.id(), PlayerView.class);
                PlayerView p2 = game.getView(p2Entity.id(), PlayerView.class);
                PlayerView p3 = game.getView(p3Entity.id(), PlayerView.class);
                p1.set(Attributes.MASTER_ACTIONS, 1);
                p2.set(Attributes.MASTER_ACTIONS, 1);
                p3.set(Attributes.MASTER_ACTIONS, 1);
                p1.set(Attributes.PREY, p2.id());
                p1.set(Attributes.PREDATOR, p3.id());
                p2.set(Attributes.PREY, p3.id());
                p2.set(Attributes.PREDATOR, p1.id());
                p3.set(Attributes.PREY, p1.id());
                p3.set(Attributes.PREDATOR, p2.id());

                gameView.setActivePlayer(p1.id());
                gameView.setPhase(Phase.MASTER);
                gameView.setWindow(GameWindow.MASTER_PHASE);

                MinionView vampire = game.getView(vampireEntity.id(), MinionView.class);
                CardView auspexCard = game.getView(auspexEntity.id(), CardView.class);
                CardView sudden1Card = game.getView(sudden1Entity.id(), CardView.class);
                CardView sudden2Card = game.getView(sudden2Entity.id(), CardView.class);
                GameActionDefinition suddenDef = environment.gameActionDefinitions().byId("101896");

                // p1 plays Auspex
                GameActionView auspexAction = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId("100114")
                                .subjectId(auspexCard.id())
                                .build());
                assertThat(p1.masterActions()).isZero();
                assertThat(auspexCard.region()).isEqualTo(Region.AS_IS_PLAYED);
                auspexAction.handleArgument(Attributes.TARGET_MINION, vampire.id().toString());

                // p2 plays Sudden Reversal #1
                assertThat(suddenDef.isUsable(game, p2)).isTrue();
                GameActionView sudden1Action = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p2.id())
                                .actionId("101896")
                                .subjectId(sudden1Card.id())
                                .build());
                assertThat(p2.masterActions()).isZero();
                assertThat(sudden1Card.region()).isEqualTo(Region.AS_IS_PLAYED);

                // p3 cancels Sudden Reversal #1 with Sudden Reversal #2
                assertThat(suddenDef.isUsable(game, p3)).isTrue();
                GameActionView sudden2Action = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p3.id())
                                .actionId("101896")
                                .subjectId(sudden2Card.id())
                                .build());
                assertThat(p3.masterActions()).isZero();
                assertThat(sudden2Card.region()).isEqualTo(Region.AS_IS_PLAYED);

                // p1 and p2 pass cancel priority on Sudden Reversal #2 -> finalize Sudden
                // Reversal #2
                gameView.passCancelPriority();
                gameView.passCancelPriority();
                assertThat(sudden2Action.state()).isEqualTo(GameActionState.READY);
                game.handleEvent();

                assertThat(sudden2Card.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(p3.ashHeap()).containsExactly(sudden2Card);
                assertThat(sudden1Action.state()).isEqualTo(GameActionState.CANCELLED);
                assertThat(sudden1Card.region()).isEqualTo(Region.AS_IS_PLAYED);
                assertThat(auspexAction.state()).isNotEqualTo(GameActionState.CANCELLED);

                // Drain CheckGameStateEvent, then finalize auto-queued cancelled Sudden
                // Reversal #1
                assertThat(game.queue().peek()).isEqualTo(Events.checkGameState());
                game.handleEvent();
                game.handleEvent();

                assertThat(sudden1Card.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(p2.ashHeap()).containsExactly(sudden1Card);
                assertThat(p2.masterActions()).isZero();
                assertThat(gameView.currentGameAction()).contains(auspexAction);
                assertThat(auspexCard.region()).isEqualTo(Region.AS_IS_PLAYED);

                // Close and finalize uncancelled Auspex action -> resolves normally
                gameView.closeCancelWindow(auspexAction);
                assertThat(auspexAction.state()).isEqualTo(GameActionState.READY);
                game.handleEvent();

                assertThat(gameView.currentGameAction()).isEmpty();
                assertThat(auspexCard.region()).isEqualTo(Region.IN_PLAY);
                assertThat(vampire.enumValue(Disciplines.AUSPEX, DisciplineLevel.class, DisciplineLevel.NONE).value())
                                .isEqualTo(DisciplineLevel.INFERIOR);
                assertThat(vampire.capacity()).isEqualTo(5);
        }

        @Test
        void shouldNotMoveNonHandSubjectToAshHeapWhenActionIsCancelled() {
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, 1)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(vampireEntity)
                                .build();

                game.reconcile();
                GameView gameView = game.view();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.MINION);
                MinionView vampire = game.getView(vampireEntity.id(), MinionView.class);

                GameActionView bleedAction = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(playerEntity.id())
                                .actionId(StandardGameActions.BLEED)
                                .subjectId(vampire.id())
                                .build());
                bleedAction.cancel();
                gameView.closeCancelWindow(bleedAction);
                game.handleEvent();

                assertThat(gameView.currentGameAction()).isEmpty();
                assertThat(vampire.region()).isEqualTo(Region.READY);
        }

        @Test
        void shouldEnforceMasterPhaseActionsAcrossNormalPlayRefillAndOutOfTurnCancel() {
                Entity p2Entity = EntityUtils.player("Bob", gameId);
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .build();
                Entity auspex1Entity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Entity auspex2Entity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 1)
                                .build();
                Entity suddenEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, p2Entity.id())
                                .attribute(Attributes.CONTROLLER, p2Entity.id())
                                .attribute(Attributes.CARD_ID, "101896")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Entity bobAuspexEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, p2Entity.id())
                                .attribute(Attributes.CONTROLLER, p2Entity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 1)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(p2Entity)
                                .entity(vampireEntity)
                                .entity(auspex1Entity)
                                .entity(auspex2Entity)
                                .entity(suddenEntity)
                                .entity(bobAuspexEntity)
                                .build();

                game.queue().push(Events.gameInit());
                game.handleEvent();
                while (!game.queue().isEmpty()) {
                        game.queue().poll();
                }

                GameView gameView = game.view();
                PlayerView p1 = game.getView(playerEntity.id(), PlayerView.class);
                PlayerView p2 = game.getView(p2Entity.id(), PlayerView.class);
                p1.set(Attributes.PREY, p2.id());
                p1.set(Attributes.PREDATOR, p2.id());
                p2.set(Attributes.PREY, p1.id());
                p2.set(Attributes.PREDATOR, p1.id());

                assertThat(p1.masterActions()).isEqualTo(1);
                assertThat(p2.masterActions()).isEqualTo(1);

                MinionView vampire = game.getView(vampireEntity.id(), MinionView.class);
                CardView auspex1 = game.getView(auspex1Entity.id(), CardView.class);
                CardView auspex2 = game.getView(auspex2Entity.id(), CardView.class);
                CardView suddenCard = game.getView(suddenEntity.id(), CardView.class);
                CardView bobAuspex = game.getView(bobAuspexEntity.id(), CardView.class);
                GameActionDefinition auspexDef = environment.gameActionDefinitions().byId("100114");

                // p1 plays 1st Master card during p1's MASTER phase -> masterActions drops 1 ->
                // 0
                gameView.setActivePlayer(p1.id());
                gameView.setPhase(Phase.MASTER);
                GameActionView action1 = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId("100114")
                                .subjectId(auspex1.id())
                                .build());
                assertThat(p1.masterActions()).isZero();
                action1.handleArgument(Attributes.TARGET_MINION, vampire.id().toString());
                gameView.passCancelPriority();
                game.handleEvent();

                // Attempting 2nd Master card in the same MASTER phase fails fast without moving
                // card or registering action
                int entityCount = game.entities().size();
                ChooseGameAction secondMasterMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId("100114")
                                .subjectId(auspex2.id())
                                .build();
                assertThat(auspexDef.isUsable(game, p1)).isFalse();
                assertThatThrownBy(() -> gameView.newGameAction(secondMasterMsg))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
                assertThat(auspex2.region()).isEqualTo(Region.HAND);
                assertThat(game.entities()).hasSize(entityCount);
                assertThat(gameView.currentGameAction()).isEmpty();

                // Ending p1's MASTER phase resets p1's master actions to 1
                gameView.nextPhase();
                game.handleAllEvents();
                assertThat(gameView.phase()).isEqualTo(Phase.MINION);
                assertThat(p1.masterActions()).isEqualTo(1);

                // Next turn/round for p1: p1 plays auspex2 and p2 cancels out-of-turn with
                // Sudden Reversal (spending p2's master action)
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                GameActionView action2 = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId("100114")
                                .subjectId(auspex2.id())
                                .build());
                action2.handleArgument(Attributes.TARGET_MINION, vampire.id().toString());
                assertThat(p1.masterActions()).isZero();

                gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p2.id())
                                .actionId("101896")
                                .subjectId(suddenCard.id())
                                .build());
                assertThat(p2.masterActions()).isZero();
                gameView.passCancelPriority();
                game.handleEvent();
                game.handleEvent();
                game.handleEvent();
                assertThat(gameView.currentGameAction()).isEmpty();
                gameView.nextPhase();
                game.handleAllEvents();
                assertThat(p1.masterActions()).isEqualTo(1);

                // On p2's subsequent MASTER phase, p2 has 0 master actions so cannot play a
                // Master card
                gameView.setActivePlayer(p2.id());
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();
                assertThat(p2.masterActions()).isZero();
                assertThat(auspexDef.isUsable(game, p2)).isFalse();
                ChooseGameAction bobMasterMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p2.id())
                                .actionId("100114")
                                .subjectId(bobAuspex.id())
                                .build();
                assertThatThrownBy(() -> gameView.newGameAction(bobMasterMsg))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
                assertThat(bobAuspex.region()).isEqualTo(Region.HAND);

                // Ending p2's MASTER phase refills p2's master actions to 1
                gameView.nextPhase();
                game.handleAllEvents();
                assertThat(p2.masterActions()).isEqualTo(1);
        }

        @Test
        void shouldRejectUnusableNonMasterActionsInNewGameAction() {
                Entity p2Entity = EntityUtils.player("Bob", gameId);
                Entity vampireEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .build();
                Entity p2CardEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, p2Entity.id())
                                .attribute(Attributes.CONTROLLER, p2Entity.id())
                                .attribute(Attributes.CARD_ID, "100114")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(p2Entity)
                                .entity(vampireEntity)
                                .entity(p2CardEntity)
                                .build();

                game.reconcile();
                GameView gameView = game.view();
                PlayerView p1 = game.getView(playerEntity.id(), PlayerView.class);
                p1.set(Attributes.MASTER_ACTIONS, 1);
                gameView.setActivePlayer(p1.id());
                gameView.setPhase(Phase.MASTER);

                // BLEED is unusable in MASTER phase
                ChooseGameAction bleedInMasterMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId(StandardGameActions.BLEED)
                                .subjectId(vampireEntity.id())
                                .build();
                assertThatThrownBy(() -> gameView.newGameAction(bleedInMasterMsg))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");

                // Player cannot play a hand card owned/controlled by another player
                ChooseGameAction stealHandCardMsg = ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(p1.id())
                                .actionId("100114")
                                .subjectId(p2CardEntity.id())
                                .build();
                assertThatThrownBy(() -> gameView.newGameAction(stealHandCardMsg))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("does not control subject card in hand");

                assertThat(gameView.currentGameAction()).isEmpty();
        }

        @Test
        void shouldAdvanceFullTurnCycleViaEndPhaseAndEnforceMandatoryGating() {
                UUID bobExt = UUID.randomUUID();
                Entity bobEntity = EntityUtils.player("Bob", gameId, bobExt);
                bobEntity.set(Attributes.MASTER_ACTIONS, "1");

                Entity emptyVamp = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, 0)
                                .build();
                Entity richVamp = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, 2)
                                .build();
                Entity bobEmptyVamp = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, bobEntity.id())
                                .attribute(Attributes.CONTROLLER, bobEntity.id())
                                .attribute(Attributes.CARD_ID, "200001")
                                .attribute(Attributes.REGION, Region.READY)
                                .attribute(Attributes.BLOOD, 0)
                                .build();

                // Provide an UNLOCK-phase mandatory in-play tax action on an aura card owned by Alice
                ActionEffectDefinition modEffectDef = ActionEffectDefinition.builder("990902").modifier().build();
                GameActionDefinition taxGaDef = GameActionDefinitionBuilder.create("990901_tax")
                                .name("Unlock Tax")
                                .use()
                                .mandatory()
                                .assignable(CardRequirements.isPlayer())
                                .usable(CardRequirements.allOf(
                                                CardRequirements.inPhase(Phase.UNLOCK),
                                                CardRequirements.isActivePlayer(),
                                                (g, s) -> s.optionalInteger("taxPaid", 0) == 0))
                                .evaluate((g, av) -> av.controller().set("taxPaid", 1))
                                .build();
                GameActionDefinition modGaDef = GameActionDefinitionBuilder.create("990902")
                                .modifier(modEffectDef)
                                .assignable(CardRequirements.isVampire())
                                .build();
                Card taxCardDef = CardBuilder.create("990901")
                                .name("Test Unlock Tax")
                                .type("Master")
                                .providedGameAction("990901_tax")
                                .build();
                Card modifierDef = CardBuilder.create("990902")
                                .name("Test Hunt Mod")
                                .type("Action Modifier")
                                .gameAction("990902")
                                .build();
                Cards baseCards = environment.cards();
                Cards customCards = id -> {
                        if (taxCardDef.id().equals(id)) {
                                return taxCardDef;
                        }
                        if (modifierDef.id().equals(id)) {
                                return modifierDef;
                        }
                        return baseCards.byId(id);
                };
                GameActionDefinitions baseGa = StandardGameActions.create(baseCards);
                GameActionDefinitions customGa = id -> {
                        if (taxGaDef.id().equals(id)) {
                                return taxGaDef;
                        }
                        if (modGaDef.id().equals(id)) {
                                return modGaDef;
                        }
                        return baseGa.byId(id);
                };
                ActionEffectDefinitions baseEffects = StandardGameActions.actionEffectDefinitions(baseCards);
                ActionEffectDefinitions customEffects = id -> modEffectDef.id().equals(id)
                                ? modEffectDef
                                : baseEffects.byId(id);
                Environment customEnv = Environment.builder()
                                .cards(customCards)
                                .views(Views.instance())
                                .gameActionDefinitions(customGa)
                                .actionDefinitions(StandardGameActions.actionDefinitions(baseCards))
                                .actionEffectDefinitions(customEffects)
                                .build();

                Entity taxAura = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "990901")
                                .attribute(Attributes.REGION, Region.IN_PLAY)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.ATTACHED_TO, playerEntity.id())
                                .build();
                Entity modHandCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "990902")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Game game = new Game.Builder()
                                .environment(customEnv)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(bobEntity)
                                .entity(emptyVamp)
                                .entity(richVamp)
                                .entity(bobEmptyVamp)
                                .entity(taxAura)
                                .entity(modHandCard)
                                .build();
                game.reconcile();

                GameView gameView = game.view();
                PlayerView alice = game.getView(playerEntity.id(), PlayerView.class);
                PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
                alice.set(Attributes.PREY, bob.id());
                alice.set(Attributes.PREDATOR, bob.id());
                bob.set(Attributes.PREY, alice.id());
                bob.set(Attributes.PREDATOR, alice.id());
                alice.set(Attributes.POOL, 20);
                alice.set(Attributes.MASTER_ACTIONS, 0);
                gameView.setActivePlayer(alice.id());
                gameView.setPhase(Phase.UNLOCK);
                gameView.setEdgeHolder(alice.id());

                // Non-active player cannot choose END_PHASE
                assertThatThrownBy(() -> game.input().receive(bobExt, ChooseGameAction.builder()
                                .gameId(gameId).playerId(bob.id()).actionId(StandardGameActions.END_PHASE).build()))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");

                // In UNLOCK phase: mandatory tax blocks END_PHASE and nextPhase(), but optional actions mix freely
                assertThat(alice.hasMandatoryGameActions()).isTrue();
                assertThatThrownBy(() -> game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.END_PHASE).build()))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
                assertThatThrownBy(gameView::nextPhase)
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("mandatory game actions remain");

                // Optional EDGE_UNLOCK_POOL is allowed alongside UNLOCK mandatory action
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.EDGE_UNLOCK_POOL)
                                .build());
                while (game.handleEvent()) {
                        // drain
                }
                assertThat(alice.pool()).isEqualTo(21);

                // Resolve mandatory unlock action -> END_PHASE becomes usable -> UNLOCK -> MASTER
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).providerId(taxAura.id())
                                .actionId("990901_tax").subjectId(alice.id()).build());
                while (game.handleEvent()) {
                        // drain
                }
                assertThat(alice.hasMandatoryGameActions()).isFalse();

                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.END_PHASE).build());
                while (game.handleEvent()) {
                        // drain
                }
                assertThat(gameView.phase()).isEqualTo(Phase.MASTER);
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);

                // MASTER -> MINION (refills Alice's masterActions to 1)
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.END_PHASE).build());
                while (game.handleEvent()) {
                        // drain
                }
                assertThat(gameView.phase()).isEqualTo(Phase.MINION);
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
                assertThat(alice.masterActions()).isEqualTo(1);

                // MINION phase with 0-blood ready vampire: END_PHASE and optional BLEED are blocked
                assertThat(alice.hasMandatoryGameActions()).isTrue();
                assertThatThrownBy(() -> game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.END_PHASE).build()))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
                assertThatThrownBy(() -> game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.BLEED)
                                .subjectId(richVamp.id()).build()))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("mandatory game actions remain");

                // Declare mandatory HUNT on 0-blood vampire -> skips CANCEL_WINDOW and enters ActionView; open action blocks END_PHASE
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.HUNT)
                                .subjectId(emptyVamp.id()).build());
                while (game.handleEvent()) {
                        // finalize -> ActionView ACTION_DECLARATION
                }
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.ACTION_DECLARATION);
                assertThat(gameView.currentAction()).isPresent();

                // Nested action modifier IS allowed while ongoing action is active, while END_PHASE stays blocked
                assertThatThrownBy(() -> game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.END_PHASE).build()))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId("990902")
                                .providerId(modHandCard.id()).subjectId(emptyVamp.id()).build());
                gameView.passCancelPriority();
                while (game.handleEvent()) {
                        // attach modifier
                }

                // Resolve HUNT: Alice passes, Bob declines block, both pass BLOCKS_DECLINED
                game.input().receive(alice.playerExternalId(), net.vekn.vtes.messages.PassActionImpulse.builder()
                                .gameId(gameId).playerId(alice.id()).build());
                while (game.handleEvent()) {
                        // drain
                }
                game.input().receive(bobExt, net.vekn.vtes.messages.DeclineBlocks.builder()
                                .gameId(gameId).playerId(bob.id()).build());
                while (game.handleEvent()) {
                        // drain
                }
                game.input().receive(alice.playerExternalId(), net.vekn.vtes.messages.PassActionImpulse.builder()
                                .gameId(gameId).playerId(alice.id()).build());
                while (game.handleEvent()) {
                        // drain
                }
                game.input().receive(bobExt, net.vekn.vtes.messages.PassActionImpulse.builder()
                                .gameId(gameId).playerId(bob.id()).build());
                while (game.handleEvent()) {
                        // drain
                }
                assertThat(emptyVamp.get(Attributes.BLOOD)).isEqualTo("1");
                assertThat(alice.hasMandatoryGameActions()).isFalse();

                // Even though Bob has a 0-blood vampire, Alice (active) can now end MINION -> INFLUENCE -> DISCARD -> Bob UNLOCK
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.END_PHASE).build());
                while (game.handleEvent()) {
                        // drain
                }
                assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.INFLUENCE_PHASE);
                assertThat(alice.transfers()).isEqualTo(Constants.INITIAL_INFLUENCE_TRANSFERS);
                assertThat(gameView.nextInfluenceTransfers()).isEqualTo(2);

                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.END_PHASE).build());
                while (game.handleEvent()) {
                        // drain
                }
                assertThat(gameView.phase()).isEqualTo(Phase.DISCARD);
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.DISCARD_PHASE);

                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id()).actionId(StandardGameActions.END_PHASE).build());
                while (game.handleEvent()) {
                        // drain SwitchPhaseEvent + EndOfTurnEvent
                }
                assertThat(gameView.activePlayerId()).isEqualTo(bob.id());
                assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.UNLOCK_PHASE);
        }

        @Test
        void shouldPassCancelPriorityViaGameActionAcrossPlayersAndNestedCancelWindows() {
                UUID bobExt = UUID.randomUUID();
                UUID charlieExt = UUID.randomUUID();
                Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
                Entity charlieE = EntityUtils.player("Charlie", gameId, charlieExt);
                Entity ascendance1 = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100104")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Entity ascendance2 = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100104")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 1)
                                .build();
                Entity suddenReversal = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, bobE.id())
                                .attribute(Attributes.CONTROLLER, bobE.id())
                                .attribute(Attributes.CARD_ID, "101896")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(bobE)
                                .entity(charlieE)
                                .entity(ascendance1)
                                .entity(ascendance2)
                                .entity(suddenReversal)
                                .build();
                game.reconcile();

                GameView gameView = game.view();
                PlayerView alice = game.getView(playerEntity.id(), PlayerView.class);
                PlayerView bob = game.getView(bobE.id(), PlayerView.class);
                PlayerView charlie = game.getView(charlieE.id(), PlayerView.class);
                // Clockwise circle: Alice -> Bob -> Charlie -> Alice
                alice.set(Attributes.PREY, bob.id());
                bob.set(Attributes.PREDATOR, alice.id());
                bob.set(Attributes.PREY, charlie.id());
                charlie.set(Attributes.PREDATOR, bob.id());
                charlie.set(Attributes.PREY, alice.id());
                alice.set(Attributes.PREDATOR, charlie.id());

                alice.set(Attributes.POOL, 20);
                alice.set(Attributes.MASTER_ACTIONS, 2);
                bob.set(Attributes.POOL, 20);
                bob.set(Attributes.MASTER_ACTIONS, 1);
                charlie.set(Attributes.POOL, 20);
                gameView.setActivePlayer(alice.id());
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();

                GameActionDefinition passDef = environment.gameActionDefinitions()
                                .byId(StandardGameActions.PASS_CANCEL_PRIORITY);
                assertThat(passDef.isAssignable(game, alice)).isTrue();
                assertThat(passDef.isUsable(game, alice)).isFalse();
                assertThat(passDef.isUsable(game, bob)).isFalse();
                assertThat(passDef.isUsable(game, charlie)).isFalse();

                // Alice plays Ascendance #1 -> CANCEL_WINDOW opens with priority on Bob (prey)
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(alice.id())
                                .actionId("100104")
                                .subjectId(ascendance1.id())
                                .providerId(ascendance1.id())
                                .build());
                game.handleAllEvents();

                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.priorityPlayerId()).contains(bob.id());
                assertThat(passDef.isUsable(game, bob)).isTrue();
                assertThat(passDef.isUsable(game, alice)).isFalse();
                assertThat(passDef.isUsable(game, charlie)).isFalse();
                assertThatThrownBy(() -> game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id())
                                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).build()))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("is not usable");

                // Bob passes cancel priority -> advances to Charlie
                game.input().receive(bobExt, ChooseGameAction.builder()
                                .gameId(gameId).playerId(bob.id())
                                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).build());
                game.handleAllEvents();

                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.priorityPlayerId()).contains(charlie.id());
                assertThat(passDef.isUsable(game, charlie)).isTrue();
                assertThat(passDef.isUsable(game, bob)).isFalse();

                // Charlie passes cancel priority -> window closes, Ascendance resolves (+1 pool)
                game.input().receive(charlieExt, ChooseGameAction.builder()
                                .gameId(gameId).playerId(charlie.id())
                                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).build());
                game.handleAllEvents();

                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);
                assertThat(gameView.priorityPlayerId()).isEmpty();
                assertThat(alice.pool()).isEqualTo(21);
                assertThat(passDef.isUsable(game, bob)).isFalse();
                assertThat(passDef.isUsable(game, charlie)).isFalse();

                // Alice plays Ascendance #2 -> Bob plays Sudden Reversal -> Charlie & Alice pass -> Ascendance #2 cancelled
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(alice.id())
                                .actionId("100104")
                                .subjectId(ascendance2.id())
                                .providerId(ascendance2.id())
                                .build());
                game.handleAllEvents();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.priorityPlayerId()).contains(bob.id());

                game.input().receive(bobExt, ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(bob.id())
                                .actionId("101896")
                                .subjectId(suddenReversal.id())
                                .providerId(suddenReversal.id())
                                .build());
                game.handleAllEvents();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.priorityPlayerId()).contains(charlie.id());

                game.input().receive(charlieExt, ChooseGameAction.builder()
                                .gameId(gameId).playerId(charlie.id())
                                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).build());
                game.handleAllEvents();
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(gameView.priorityPlayerId()).contains(alice.id());

                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id())
                                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).build());
                game.handleAllEvents();

                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);
                assertThat(gameView.priorityPlayerId()).isEmpty();
                assertThat(alice.pool()).isEqualTo(21);
                assertThat(game.getView(ascendance2.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
                assertThat(game.getView(suddenReversal.id(), CardView.class).region()).isEqualTo(Region.ASH_HEAP);
        }

        @Test
        void shouldHidePassCancelPriorityWhileNestedCancelActionGathersArguments() {
                GameActionDefinition cancelWithArg = GameActionDefinitionBuilder.create("custom_cancel_with_arg")
                                .name("Custom Cancel With Arg")
                                .masterOutOfTurn()
                                .assignable(CardRequirements.isPlayer())
                                .usable(CardRequirements.allOf(
                                                CardRequirements.inWindow(GameWindow.CANCEL_WINDOW),
                                                CardRequirements.hasPriority()))
                                .argument(NumberRangeArgument.builder(Attributes.AMOUNT).min(1).max(3).build())
                                .evaluate((g, actionView) -> actionView.cancelParent())
                                .build();
                Cards baseCards = StandardCards.create();
                GameActionDefinitions baseDefs = StandardGameActions.create(baseCards);
                GameActionDefinitions customDefs = id -> cancelWithArg.id().equals(id)
                                ? cancelWithArg
                                : baseDefs.byId(id);
                Environment customEnv = Environment.builder()
                                .cards(baseCards)
                                .views(Views.instance())
                                .gameActionDefinitions(customDefs)
                                .build();

                UUID bobExt = UUID.randomUUID();
                Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
                Entity ascendance = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100104")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                Game game = new Game.Builder()
                                .environment(customEnv)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(bobE)
                                .entity(ascendance)
                                .build();
                game.reconcile();

                GameView gameView = game.view();
                PlayerView alice = game.getView(playerEntity.id(), PlayerView.class);
                PlayerView bob = game.getView(bobE.id(), PlayerView.class);
                alice.set(Attributes.PREY, bob.id());
                alice.set(Attributes.PREDATOR, bob.id());
                bob.set(Attributes.PREY, alice.id());
                bob.set(Attributes.PREDATOR, alice.id());
                alice.set(Attributes.POOL, 20);
                alice.set(Attributes.MASTER_ACTIONS, 1);
                bob.set(Attributes.MASTER_ACTIONS, 1);
                gameView.setActivePlayer(alice.id());
                gameView.setPhase(Phase.MASTER);
                game.handleAllEvents();

                // Alice plays Ascendance -> CANCEL_WINDOW opens with priority on Bob
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id())
                                .actionId("100104").subjectId(ascendance.id()).providerId(ascendance.id()).build());
                game.handleAllEvents();

                GameActionDefinition passDef = customEnv.gameActionDefinitions()
                                .byId(StandardGameActions.PASS_CANCEL_PRIORITY);
                assertThat(passDef.isUsable(game, bob)).isTrue();

                // Bob starts custom cancel action that gathers an argument -> PASS_CANCEL_PRIORITY disabled
                GameActionView nestedCancel = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(gameId).playerId(bob.id()).actionId("custom_cancel_with_arg").build());
                assertThat(nestedCancel.currentArgumentName()).contains(Attributes.AMOUNT);
                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
                assertThat(passDef.isUsable(game, bob)).isFalse();

                // Supply the argument -> nested cancel opens its own cancel window on Alice -> usable for Alice
                game.input().receive(bobExt, ProvideGameActionArgument.builder()
                                .gameId(gameId).playerId(bob.id())
                                .gameActionId(nestedCancel.id()).argumentName(Attributes.AMOUNT).value("2").build());
                game.handleAllEvents();

                assertThat(gameView.priorityPlayerId()).contains(alice.id());
                assertThat(passDef.isUsable(game, alice)).isTrue();

                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId).playerId(alice.id())
                                .actionId(StandardGameActions.PASS_CANCEL_PRIORITY).build());
                game.handleAllEvents();

                assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);
                assertThat(alice.pool()).isEqualTo(20);
        }

        @Test
        void shouldDrawCryptCardDuringInfluencePhaseForFourTransfersAndOnePool() {
                Entity aliceEntity = EntityUtils.player("Alice", gameId);
                Entity bobEntity = EntityUtils.player("Bob", gameId);
                Entity cryptCard1 = EntityUtils.card("200016", Region.CRYPT, aliceEntity.id());
                cryptCard1.set(Attributes.INDEX, "0");
                Entity cryptCard2 = EntityUtils.card("200001", Region.CRYPT, aliceEntity.id());
                cryptCard2.set(Attributes.INDEX, "1");

                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(aliceEntity)
                                .entity(bobEntity)
                                .entity(cryptCard1)
                                .entity(cryptCard2)
                                .build();
                game.reconcile();

                GameView gameView = game.view();
                PlayerView alice = game.getView(aliceEntity.id(), PlayerView.class);
                PlayerView bob = game.getView(bobEntity.id(), PlayerView.class);
                alice.set(Attributes.POOL, 10);
                alice.set(Attributes.TRANSFERS, 4);
                bob.set(Attributes.POOL, 10);
                bob.set(Attributes.TRANSFERS, 4);

                GameActionDefinition def = environment.gameActionDefinitions()
                                .byId(StandardGameActions.INFLUENCE_DRAW_CRYPT);
                assertThat(def).isNotNull();
                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .contains(StandardGameActions.INFLUENCE_DRAW_CRYPT);

                // Not usable outside INFLUENCE phase
                gameView.setActivePlayer(alice.id());
                gameView.setPhase(Phase.UNLOCK);
                assertThat(def.isUsable(game, alice)).isFalse();

                // Usable in INFLUENCE phase for active player with >= 4 transfers, >= 1 pool, non-empty crypt
                gameView.setPhase(Phase.INFLUENCE);
                game.handleAllEvents();
                alice.set(Attributes.TRANSFERS, 4);
                assertThat(def.isUsable(game, alice)).isTrue();
                assertThat(def.isUsable(game, bob)).isFalse();

                // Not usable with < 4 transfers or 0 pool
                alice.set(Attributes.TRANSFERS, 3);
                assertThat(def.isUsable(game, alice)).isFalse();
                alice.set(Attributes.TRANSFERS, 4);
                alice.set(Attributes.POOL, 0);
                assertThat(def.isUsable(game, alice)).isFalse();
                alice.set(Attributes.POOL, 10);

                // Execute action -> spends 4 transfers & 1 pool, draws top crypt card to uncontrolled
                game.input().receive(alice.playerExternalId(), ChooseGameAction.builder()
                                .gameId(gameId)
                                .playerId(alice.id())
                                .actionId(StandardGameActions.INFLUENCE_DRAW_CRYPT)
                                .build());
                game.handleAllEvents();

                assertThat(alice.transfers()).isZero();
                assertThat(alice.pool()).isEqualTo(9);
                assertThat(alice.crypt()).hasSize(1);
                assertThat(alice.uncontrolled()).hasSize(1);
                assertThat(alice.uncontrolled().getFirst().id()).isEqualTo(cryptCard1.id());
                assertThat(def.isUsable(game, alice)).isFalse();

                // Empty crypt also disables usability even when transfers & pool are sufficient
                alice.set(Attributes.TRANSFERS, 4);
                alice.drawCryptCard();
                assertThat(alice.crypt()).isEmpty();
                assertThat(def.isUsable(game, alice)).isFalse();
        }

        @Test
        void shouldFailFastWhenResolveParentActionHasInvalidState() {
                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .build();

                GameActionView followUpMissingAction = GameActionView.builder(game)
                                .gameActionId(StandardGameActions.DAWN_OPERATION_DECISION)
                                .ownerId(playerEntity.id())
                                .controllerId(playerEntity.id())
                                .build();

                assertThatThrownBy(() -> ActionModifierReactionHelpers.resolveParentAction(null, followUpMissingAction))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("game is null");
                assertThatThrownBy(() -> ActionModifierReactionHelpers.resolveParentAction(game, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("followUp is null");
                assertThatThrownBy(() -> ActionModifierReactionHelpers.resolveParentAction(game, followUpMissingAction))
                                .isInstanceOf(net.vekn.vtes.exceptions.EngineNoSuchElementException.class);

                GameActionView followUpDanglingAction = GameActionView.builder(game)
                                .gameActionId(StandardGameActions.DAWN_OPERATION_DECISION)
                                .ownerId(playerEntity.id())
                                .controllerId(playerEntity.id())
                                .build();
                followUpDanglingAction.set(Attributes.ACTION, UUID.randomUUID());
                assertThatThrownBy(() -> ActionModifierReactionHelpers.resolveParentAction(game, followUpDanglingAction))
                                .isInstanceOf(net.vekn.vtes.exceptions.EngineNoSuchElementException.class);
        }

        @Test
        void shouldFailFastOnNullCoreArgumentsInModifiersAndStandardEffects() {
                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .build();
                game.reconcile();

                assertThatThrownBy(() -> net.vekn.vtes.effects.ActionModifier.stealthDelta(null, null, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("game is null");
                assertThatThrownBy(() -> net.vekn.vtes.effects.CombatModifier.handStrikeDamageBonus(null, null, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("game is null");
                assertThatThrownBy(() -> net.vekn.vtes.effects.ReferendumModifier.minionVoteBonus(null, null, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("game is null");
                assertThatThrownBy(() -> net.vekn.vtes.effects.CardCostCalculator.findActivePayCostView(null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("game is null");
                assertThatThrownBy(() -> net.vekn.vtes.effects.CardCostCalculator.canPayRemainingFromDefault(game, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("payCostView is null");
                assertThatThrownBy(() -> PoliticalReferendumActions.resolveAnarchSalon(game, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("referendum is null");
                assertThatThrownBy(() -> MinionActionResolvers.transferPermanentControl(game, null, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("permanent is null");
                assertThatThrownBy(() -> CombatContinuationActions.queueNextCombatFromEndOfCombat(game, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("combat is null");
                assertThatThrownBy(() -> StandardGameActions.activePlayerCount(null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("game is null");
                assertThatThrownBy(() -> ArchetypeMasterActions.applyInfluencePhaseArchetypes(game, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("activePlayer is null");
                assertThatThrownBy(() -> net.vekn.vtes.cards.library.LibraryCardSupport.findView(null, UUID.randomUUID()))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("game is null");
                assertThatThrownBy(() -> net.vekn.vtes.cards.library.LibraryCardSupport.findView(game, UUID.randomUUID()))
                                .isInstanceOf(net.vekn.vtes.exceptions.EngineNoSuchElementException.class);
                assertThat(net.vekn.vtes.cards.library.LibraryCardSupport.findView(game, null)).isEmpty();
                assertThatThrownBy(() -> net.vekn.vtes.cards.library.LibraryActionHelpers.resolveMagicOfTheSmith(null, null))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("game is null");
                assertThatThrownBy(() -> net.vekn.vtes.cards.library.LibraryMasterHelpers.referendumChoosesControlledReadyBanuHaqim(game, null, playerEntity.id()))
                                .isInstanceOf(NullPointerException.class)
                                .hasMessage("ref is null");
        }

        @Test
        void disciplineMasterCardsShouldOnlyTargetReadyMinions() {
                net.vekn.vtes.cards.CardTestHarness t = net.vekn.vtes.cards.CardTestHarness.twoPlayer();
                t.enterMasterPhase(t.alice(), 3);
                t.alice().set(Attributes.POOL, 20);

                // Spawn only non-ready vampires (torpor + uncontrolled)
                CardView torporVamp = t.spawnVampire(t.alice(), "200001", 4);
                torporVamp.set(Attributes.REGION, Region.TORPOR);
                CardView uncontrolledVamp = t.spawnVampire(t.alice(), "200002", 4);
                uncontrolledVamp.set(Attributes.REGION, Region.UNCONTROLLED);
                CardView auspex = t.spawnHandCard(t.alice(), "100114");
                CardView agentOfPower = t.spawnHandCard(t.alice(), "100025");
                CardView spontaneousPower = t.spawnHandCard(t.alice(), "101855");
                t.game().reconcile();

                GameActionDefinition auspexDef = t.game().gameActionDefinitions().byId("100114");
                GameActionDefinition agentDef = t.game().gameActionDefinitions().byId("100025");
                GameActionDefinition spontaneousDef = t.game().gameActionDefinitions().byId("101855");

                // None are usable while only torpor / uncontrolled vampires exist
                assertThat(auspexDef.isUsable(t.game(), auspex, t.alice())).isFalse();
                assertThat(agentDef.isUsable(t.game(), agentOfPower, t.alice())).isFalse();
                assertThat(spontaneousDef.isUsable(t.game(), spontaneousPower, t.alice())).isFalse();

                // Spawn a ready vampire without superior Auspex -> all 3 become usable and only offer the ready vampire
                CardView readyVamp = t.spawnVampire(t.alice(), "200003", 4);
                t.game().reconcile();

                assertThat(auspexDef.isUsable(t.game(), auspex, t.alice())).isTrue();
                assertThat(agentDef.isUsable(t.game(), agentOfPower, t.alice())).isTrue();
                assertThat(spontaneousDef.isUsable(t.game(), spontaneousPower, t.alice())).isTrue();

                t.chooseAction(t.alice(), "100114", t.alice(), auspex);
                net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec auspexSpec =
                                (net.vekn.vtes.client.ArgumentPromptSpec.EntityChoiceSpec)
                                                t.game().view().currentGameAction().orElseThrow()
                                                                .argumentPromptSpec().orElseThrow();
                assertThat(auspexSpec.regions()).containsExactly(Region.READY);
                assertThat(auspexSpec.candidateIds()).containsExactly(readyVamp.id());
                assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, torporVamp))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, uncontrolledVamp))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                t.provideArg(t.alice(), Attributes.TARGET_MINION, readyVamp).passCancelWindow();
                assertThat(readyVamp.attachedViews()).anyMatch(v -> v.id().equals(auspex.id()));
        }
}
