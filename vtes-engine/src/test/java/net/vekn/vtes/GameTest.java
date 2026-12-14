package net.vekn.vtes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.GameEvent;
import net.vekn.vtes.events.GameEventHandler;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.EngineSerializationException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PermanentView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GameTest {
        private Environment environment;
        private Game game;
        private Entity gameEntity;
        private Entity playerEntity;
        private UUID playerExternalId;
        private Entity cardEntity;

        @BeforeEach
        void setUp() {
                var views = Views.instance();
                var cards = StandardCards.create();
                environment = Environment.builder().cards(cards).views(views).build();
                gameEntity = EntityUtils.createTestGame();
                playerExternalId = UUID.randomUUID();
                playerEntity = EntityUtils.player("Alice", gameEntity.id(), playerExternalId);
                cardEntity = EntityUtils.card("100001", Region.ASH_HEAP);

                game = new Game.Builder()
                                .environment(environment)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(cardEntity)
                                .build();
        }

        @Test
        void testGameInitialization() {
                assertThat(game.id()).isEqualTo(gameEntity.id());
                assertThat(game.cards()).isNotNull();
                assertThat(game.input()).isNotNull();
                assertThat(game.getEntity(gameEntity.id())).isSameAs(gameEntity);
                assertThat(game.getView(gameEntity.id())).isInstanceOf(GameView.class);
                assertThat(game.getView(playerEntity.id(), PlayerView.class).playerExternalId())
                                .isEqualTo(playerExternalId);
                assertThat(game.getView(cardEntity.id(), CardView.class)).isNotNull();
                assertThat(game.hasDirtyEntities()).isFalse();
                assertThat(game.dirtyEntities()).isEmpty();
                assertThat(game.isDirty(gameEntity.id())).isFalse();
                assertThat(game.isDirty(cardEntity.id())).isFalse();
                assertThat(game.queue()).isNotNull();
                assertThat(game.queue().isEmpty()).isTrue();
        }

        @Test
        void shouldStreamViews() {
                assertThat(game.views())
                                .extracting(View::id)
                                .containsExactlyInAnyOrder(gameEntity.id(), playerEntity.id(), cardEntity.id());
        }

        @Test
        void shouldMarkDirtyByEntityId() {
                game.markDirty(gameEntity.id());

                assertThat(game.hasDirtyEntities()).isTrue();
                assertThat(game.isDirty(gameEntity.id())).isTrue();
                assertThat(game.isDirty(gameEntity)).isTrue();
                assertThat(game.isDirty(game.getView(gameEntity.id()))).isTrue();
                assertThat(game.isDirty(cardEntity.id())).isFalse();
                assertThat(game.dirtyEntities()).containsExactly(gameEntity.id());
        }

        @Test
        void shouldMarkDirtyByView() {
                View view = game.getView(cardEntity.id());
                game.markDirty(view);

                assertThat(game.isDirty(cardEntity.id())).isTrue();
                assertThat(game.isDirty(view)).isTrue();
                assertThat(game.isDirty(gameEntity.id())).isFalse();
        }

        @Test
        void shouldMarkDirtyByEntity() {
                game.markDirty(cardEntity);

                assertThat(game.isDirty(cardEntity.id())).isTrue();
                assertThat(game.isDirty(cardEntity)).isTrue();
        }

        @Test
        void shouldClearAllDirtyFlags() {
                game.markDirty(gameEntity.id());
                game.markDirty(cardEntity.id());
                assertThat(game.dirtyEntities()).containsExactlyInAnyOrder(gameEntity.id(), cardEntity.id());

                game.clearDirty();

                assertThat(game.hasDirtyEntities()).isFalse();
                assertThat(game.dirtyEntities()).isEmpty();
                assertThat(game.isDirty(gameEntity.id())).isFalse();
                assertThat(game.isDirty(cardEntity.id())).isFalse();
        }

        @Test
        void shouldClearSingleDirtyFlag() {
                game.markDirty(gameEntity.id());
                game.markDirty(cardEntity.id());

                game.clearDirty(gameEntity.id());

                assertThat(game.isDirty(gameEntity.id())).isFalse();
                assertThat(game.isDirty(cardEntity.id())).isTrue();
                assertThat(game.dirtyEntities()).containsExactly(cardEntity.id());
        }

        @Test
        void shouldReturnUnmodifiableDirtyEntitiesSet() {
                game.markDirty(gameEntity.id());
                var dirtySet = game.dirtyEntities();

                assertThatThrownBy(() -> dirtySet.add(UUID.randomUUID()))
                                .isInstanceOf(UnsupportedOperationException.class);
        }

        @Test
        void shouldThrowWhenMarkingNonExistentEntityDirty() {
                UUID nonExistentId = UUID.randomUUID();
                assertThatThrownBy(() -> game.markDirty(nonExistentId))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Entity not found");
        }

        @Test
        void shouldThrowWhenMarkingNullDirty() {
                assertThatThrownBy(() -> game.markDirty((UUID) null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.markDirty((View) null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.markDirty((Entity) null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldConfigureEventsViaQueue() {
                GameEvent event = new GameEvent() {
                        @Override
                        public void handle(Game game, GameEventHandler handler) {
                        }
                };
                Game gameWithEvent = new Game.Builder()
                                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance())
                                                .build())
                                .id(UUID.randomUUID())
                                .entity(gameEntity)
                                .build();

                gameWithEvent.queue().push(event);

                assertThat(gameWithEvent.queue().size()).isEqualTo(1);
                assertThat(gameWithEvent.queue().poll()).isSameAs(event);
        }

        @Test
        void shouldAcceptValidMessageInGameInput() {
                Entity handCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "100001")
                                .attribute(Attributes.REGION, Region.HAND)
                                .attribute(Attributes.INDEX, 0)
                                .build();
                game.registerEntity(handCard);
                game.reconcile();
                game.view().setActivePlayer(playerEntity.id());
                game.view().setPhase(Phase.DISCARD);
                game.handleAllEvents();

                ChooseGameAction message = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(playerEntity.id())
                                .actionId(StandardGameActions.DISCARD_CARD)
                                .build();

                assertThatCode(() -> game.input().receive(playerExternalId, message))
                                .doesNotThrowAnyException();
                assertThat(game.view().currentGameAction())
                                .isPresent()
                                .get()
                                .satisfies(action -> assertThat(action.definition().id())
                                                .isEqualTo(StandardGameActions.DISCARD_CARD));
        }

        @Test
        void shouldRejectNullArgumentsInGameInput() {
                ChooseGameAction message = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(playerEntity.id())
                                .actionId("hunt")
                                .build();

                assertThatThrownBy(() -> game.input().receive(null, message))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("PlayerExternalId is null");

                assertThatThrownBy(() -> game.input().receive(playerExternalId, null))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Message is null");
        }

        @Test
        void shouldRejectMessageWithMismatchedGameId() {
                UUID wrongGameId = UUID.randomUUID();
                ChooseGameAction message = ChooseGameAction.builder()
                                .gameId(wrongGameId)
                                .playerId(playerEntity.id())
                                .actionId("hunt")
                                .build();

                assertThatThrownBy(() -> game.input().receive(playerExternalId, message))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Invalid game ID");
        }

        @Test
        void shouldRejectMessageWithUnknownPlayerExternalId() {
                UUID unknownExternalId = UUID.randomUUID();
                ChooseGameAction message = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(playerEntity.id())
                                .actionId("hunt")
                                .build();

                assertThatThrownBy(() -> game.input().receive(unknownExternalId, message))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Player not found for external ID");
        }

        @Test
        void shouldRejectMessageWhenPlayerExternalIdDoesNotMatchMessagePlayerId() {
                UUID wrongPlayerId = UUID.randomUUID();
                ChooseGameAction message = ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(wrongPlayerId)
                                .actionId("hunt")
                                .build();

                assertThatThrownBy(() -> game.input().receive(playerExternalId, message))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Player ID mismatch for external ID");
        }

        @Test
        void shouldExposeEntitiesViaEntitiesProvider() {
                assertThat(game.entities())
                                .containsExactlyInAnyOrder(gameEntity, playerEntity, cardEntity);
                assertThat(game.stream())
                                .containsExactlyInAnyOrder(gameEntity, playerEntity, cardEntity);
        }

        @Test
        void shouldSerializeAndDeserializeGameViaJsonAndReconcile() {
                var views = Views.instance();
                var cards = StandardCards.create();
                var huntDef = GameActionDefinitionBuilder.create("hunt")
                                .name("Hunt")
                                .build();
                var definitions = new GameActionDefinitionsRepository(List.of(huntDef));
                var environment = Environment.builder()
                                .cards(cards)
                                .views(views)
                                .gameActionDefinitions(definitions)
                                .build();

                UUID gameId = UUID.randomUUID();
                Entity gEntity = EntityUtils.createTestGame(gameId);
                Entity p1 = EntityUtils.player("Alice", gameId, UUID.randomUUID());
                Entity p2 = EntityUtils.player("Bob", gameId, UUID.randomUUID());
                p1.set(Attributes.PREY, p2.id().toString());
                p1.set(Attributes.PREDATOR, p2.id().toString());
                p2.set(Attributes.PREY, p1.id().toString());
                p2.set(Attributes.PREDATOR, p1.id().toString());
                gEntity.set(Attributes.ACTIVE_PLAYER, p1.id().toString());

                Entity handCard = EntityUtils.card("100001", Region.HAND, p1.id());
                handCard.set(Attributes.INDEX, "0");

                Entity minionEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, p1.id())
                                .attribute(Attributes.CONTROLLER, p1.id())
                                .build();

                Entity equipEntity = Entity.builder()
                                .type(EntityType.PERMANENT)
                                .attribute(Attributes.OWNER, p1.id())
                                .attribute(Attributes.CONTROLLER, p1.id())
                                .attribute(Attributes.ATTACHED_TO, minionEntity.id())
                                .build();

                Game originalGame = new Game.Builder()
                                .environment(environment)
                                .entity(gEntity)
                                .entity(p1)
                                .entity(p2)
                                .entity(handCard)
                                .entity(minionEntity)
                                .entity(equipEntity)
                                .build();

                GameActionView actionView = GameActionView.builder(originalGame)
                                .ownerId(p1.id())
                                .controllerId(p1.id())
                                .gameActionId("hunt")
                                .build();
                originalGame.getView(gameId, GameView.class).set(Attributes.GAME_ACTION, actionView.id());

                String json = originalGame.toJson();
                assertThat(json).isNotBlank();

                Game restoredGame = new Game.Builder()
                                .environment(environment)
                                .fromJson(json)
                                .build();

                assertThat(restoredGame.id()).isEqualTo(gameId);
                assertThat(restoredGame.entities()).containsExactlyInAnyOrderElementsOf(originalGame.entities());

                // Before explicit reconcile, transient caches are not populated
                GameView restoredGameView = restoredGame.getView(gameId, GameView.class);
                assertThat(restoredGameView.players()).isNull();

                // Explicit reconcile re-establishes all references across all views
                restoredGame.reconcile();

                assertThat(restoredGameView.players())
                                .extracting(PlayerView::id)
                                .containsExactlyInAnyOrder(p1.id(), p2.id());
                assertThat(restoredGameView.activePlayer().id()).isEqualTo(p1.id());
                assertThat(restoredGameView.currentGameAction()).isPresent();
                assertThat(restoredGameView.currentGameAction().get().definition()).isSameAs(huntDef);

                PlayerView restoredP1 = restoredGame.getView(p1.id(), PlayerView.class);
                assertThat(restoredP1.hand())
                                .extracting(CardView::id)
                                .containsExactly(handCard.id());

                MinionView restoredMinion = restoredGame.getView(minionEntity.id(), MinionView.class);
                PermanentView restoredEquip = restoredGame.getView(equipEntity.id(), PermanentView.class);
                assertThat(restoredMinion.attachedViews()).containsExactly(restoredEquip);
                assertThat(restoredEquip.attachedTo()).contains(restoredMinion);
        }

        @Test
        void shouldThrowOnInvalidJsonDeserialization() {
                var environment = Environment.builder()
                                .cards(StandardCards.create())
                                .views(Views.instance())
                                .build();

                assertThatThrownBy(() -> new Game.Builder().environment(environment).fromJson("not-valid-json"))
                                .isInstanceOf(EngineSerializationException.class)
                                .hasMessageContaining("Failed to deserialize game entities from JSON");

                assertThatThrownBy(() -> new Game.Builder().fromJson("[]"))
                                .isInstanceOf(IllegalStateException.class)
                                .hasMessageContaining("Environment is null");
        }

        @Test
        void shouldThrowEngineSerializationExceptionWhenToJsonFails() throws JsonProcessingException {
                ObjectMapper failingMapper = mock(ObjectMapper.class);
                when(failingMapper.writeValueAsString(any()))
                                .thenThrow(new JsonProcessingException("boom") {
                                });
                Environment env = Environment.builder()
                                .cards(StandardCards.create())
                                .views(Views.instance())
                                .objectMapper(failingMapper)
                                .build();
                UUID customGameId = UUID.randomUUID();
                Game customGame = new Game.Builder()
                                .environment(env)
                                .id(customGameId)
                                .entity(EntityUtils.createTestGame(customGameId))
                                .build();

                assertThatThrownBy(customGame::toJson)
                                .isInstanceOf(EngineSerializationException.class)
                                .hasMessageContaining("Failed to serialize game entities to JSON")
                                .hasCauseInstanceOf(JsonProcessingException.class);
        }

        @Test
        void shouldRemoveGameActionFromChainOnGameLevel() {
                Entity uncontrolledCard = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.OWNER, playerEntity.id())
                                .attribute(Attributes.CONTROLLER, playerEntity.id())
                                .attribute(Attributes.CARD_ID, "200016")
                                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                                .attribute(Attributes.INDEX, 0)
                                .attribute(Attributes.BLOOD, 6)
                                .build();
                game.registerEntity(uncontrolledCard);

                GameView gameView = game.view();
                gameView.setActivePlayer(playerEntity.id());
                gameView.setPhase(Phase.INFLUENCE);
                PlayerView player = game.getView(playerEntity.id(), PlayerView.class);
                player.set(Attributes.POOL, 10);
                player.set(Attributes.TRANSFERS, 4);

                GameActionView action1 = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(playerEntity.id())
                                .actionId(StandardGameActions.INFLUENCE_TO)
                                .subjectId(uncontrolledCard.id())
                                .build());

                GameActionView action2 = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(playerEntity.id())
                                .actionId(StandardGameActions.INFLUENCE_FROM)
                                .subjectId(uncontrolledCard.id())
                                .build());

                GameActionView action3 = gameView.newGameAction(ChooseGameAction.builder()
                                .gameId(game.id())
                                .playerId(playerEntity.id())
                                .actionId(StandardGameActions.INFLUENCE_OUT)
                                .subjectId(uncontrolledCard.id())
                                .build());

                assertThat(gameView.currentGameAction()).contains(action3);
                assertThat(action3.parent()).isSameAs(action2);
                assertThat(action2.parent()).isSameAs(action1);

                // Remove top action via Game
                boolean emptyAfterAction3 = game.removeGameAction(action3);
                assertThat(emptyAfterAction3).isFalse();
                assertThat(gameView.currentGameAction()).contains(action2);
                assertThatThrownBy(() -> game.getView(action3.id(), GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("View not found");
                assertThatThrownBy(() -> game.getEntity(action3.id()))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Entity not found");

                // Remove middle action via Game by UUID
                boolean emptyAfterAction2 = game.removeGameAction(action2.id());
                assertThat(emptyAfterAction2).isFalse();
                assertThat(gameView.currentGameAction()).contains(action1);
                assertThatThrownBy(() -> game.getView(action2.id(), GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("View not found");
                assertThatThrownBy(() -> game.getEntity(action2.id()))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Entity not found");

                // Remove root action via Game
                boolean emptyAfterAction1 = game.removeGameAction(action1);
                assertThat(emptyAfterAction1).isTrue();
                assertThat(gameView.currentGameAction()).isEmpty();
                assertThatThrownBy(() -> game.getView(action1.id(), GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("View not found");
                assertThatThrownBy(() -> game.getEntity(action1.id()))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Entity not found");

                assertThatThrownBy(() -> game.removeGameAction((GameActionView) null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.removeGameAction((UUID) null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldThrowEngineInvalidArgumentOnNullParameters() {
                assertThatThrownBy(() -> game.getView((UUID) null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.getView(UUID.randomUUID(), null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.getEntity(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.applyOperation(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.registerEntity(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.checkContest(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.removeEntity(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> game.handleEvent(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldThrowEngineNoSuchElementExceptionWhenEntityOrViewNotFound() {
                UUID nonExistentId = UUID.randomUUID();
                assertThatThrownBy(() -> game.getView(nonExistentId))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("View not found");

                assertThatThrownBy(() -> game.getView(nonExistentId, GameActionView.class))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("View not found");

                assertThatThrownBy(() -> game.getEntity(nonExistentId))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Entity not found");
        }

        @Test
        void shouldProvideTextFormatter() {
                assertThat(game.textFormatter()).isNotNull();
        }

        @Test
        void shouldAssignAndRevokeInPlayProvidedActionsAcrossLifecycleAndReconcile() {
                GameActionDefinition havenHunt = GameActionDefinitionBuilder.create("haven_hunt")
                                .name("Haven Hunt")
                                .action()
                                .assignable(subject -> subject != null
                                                && subject.optionalCard().map(Card::isVampire).orElse(false))
                                .build();

                Card huntingGround = CardBuilder.create("900010")
                                .name("Custom Hunting Ground")
                                .type("Master")
                                .providedGameAction("haven_hunt")
                                .build();

                Map<String, Card> cardMap = new HashMap<>();
                cardMap.put("200016", environment.cards().byId("200016")); // Adrianne (Vampire)
                cardMap.put("200102", environment.cards().byId("200102")); // Anna (Imbued)
                cardMap.put("900010", huntingGround);

                Environment customEnv = Environment.builder()
                                .cards(new CardsRepository(cardMap))
                                .views(Views.instance())
                                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(havenHunt)))
                                .build();

                Entity vamp1Entity = EntityUtils.card("200016", Region.READY, playerEntity.id());
                Entity vamp2Entity = EntityUtils.card("200016", Region.UNCONTROLLED, playerEntity.id());
                Entity imbuedEntity = EntityUtils.card("200102", Region.READY, playerEntity.id());
                Entity masterEntity = EntityUtils.card("900010", Region.HAND, playerEntity.id());

                Game customGame = new Game.Builder()
                                .environment(customEnv)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(vamp1Entity)
                                .entity(vamp2Entity)
                                .entity(imbuedEntity)
                                .entity(masterEntity)
                                .build();

                CardView vamp1 = customGame.getView(vamp1Entity.id(), CardView.class);
                CardView vamp2 = customGame.getView(vamp2Entity.id(), CardView.class);
                CardView imbued = customGame.getView(imbuedEntity.id(), CardView.class);
                CardView master = customGame.getView(masterEntity.id(), CardView.class);

                // Master in HAND provides nothing
                assertThat(vamp1.gameActions()).isEmpty();

                // Master enters IN_PLAY -> ready Vampire gets action; Imbued and uncontrolled Vampire do not
                master.moveTo(Region.IN_PLAY);
                assertThat(vamp1.gameActions()).extracting(GameActionDefinition::id).containsExactly("haven_hunt");
                assertThat(imbued.gameActions()).extracting(GameActionDefinition::id).doesNotContain("haven_hunt");
                assertThat(vamp2.gameActions()).isEmpty();

                // Uncontrolled vampire enters READY later -> receives haven_hunt automatically
                vamp2.moveTo(Region.READY);
                assertThat(vamp2.gameActions()).extracting(GameActionDefinition::id).containsExactly("haven_hunt");

                // Serialization + deserialization + reconcile preserves actions without duplicates
                String json = customGame.toJson();
                Game restoredGame = new Game.Builder()
                                .environment(customEnv)
                                .fromJson(json)
                                .build();
                CardView restoredVamp1 = restoredGame.getView(vamp1Entity.id(), CardView.class);
                CardView restoredVamp2 = restoredGame.getView(vamp2Entity.id(), CardView.class);
                assertThat(restoredVamp1.gameActions()).extracting(GameActionDefinition::id)
                                .containsExactly("haven_hunt");
                assertThat(restoredVamp2.gameActions()).extracting(GameActionDefinition::id)
                                .containsExactly("haven_hunt");

                restoredGame.reconcile();
                assertThat(restoredVamp1.gameActions()).extracting(GameActionDefinition::id)
                                .containsExactly("haven_hunt");
                assertThat(restoredVamp2.gameActions()).extracting(GameActionDefinition::id)
                                .containsExactly("haven_hunt");

                // Removing provider entity revokes provided actions across all views
                restoredGame.removeEntity(masterEntity.id());
                assertThat(restoredVamp1.gameActions()).isEmpty();
                assertThat(restoredVamp2.gameActions()).isEmpty();
        }

        @Test
        void shouldRemoveAttachedViewReferenceAndProvidedActionsWhenEntityRemoved() {
                GameActionDefinition equipAction = GameActionDefinitionBuilder.create("equip_ability")
                                .name("Equip Ability")
                                .build();
                Card equipCard = CardBuilder.create("900011")
                                .name("Test Equip")
                                .type("Equipment")
                                .providedGameAction("equip_ability")
                                .build();

                Map<String, Card> cardMap = new HashMap<>();
                cardMap.put("200016", environment.cards().byId("200016"));
                cardMap.put("900011", equipCard);

                Environment customEnv = Environment.builder()
                                .cards(new CardsRepository(cardMap))
                                .views(Views.instance())
                                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(equipAction)))
                                .build();

                Entity vampEntity = EntityUtils.card("200016", Region.READY, playerEntity.id());
                Entity equipEntity = EntityUtils.card("900011", Region.READY, playerEntity.id());

                Game customGame = new Game.Builder()
                                .environment(customEnv)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .entity(vampEntity)
                                .entity(equipEntity)
                                .build();

                CardView vamp = customGame.getView(vampEntity.id(), CardView.class);
                CardView equip = customGame.getView(equipEntity.id(), CardView.class);

                vamp.attachView(equip);
                assertThat(vamp.attachedViews()).containsExactly(equip);
                assertThat(vamp.gameActions()).extracting(GameActionDefinition::id).containsExactly("equip_ability");

                customGame.removeEntity(equipEntity.id());

                assertThat(vamp.attachedViews()).isEmpty();
                assertThat(vamp.gameActions()).isEmpty();
        }

        @Test
        void shouldFormatMissingOrRemovedEntityLinksSafelyWithoutThrowing() {
                Game game = new Game.Builder()
                                .environment(environment)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity)
                                .build();

                UUID missingId = UUID.randomUUID();
                Entity source = Entity.builder()
                                .type(EntityType.CONTEXT)
                                .attribute("target", playerEntity.id().toString())
                                .attribute("missing", missingId.toString())
                                .build();

                assertThat(game.textFormatter().resolveLink(missingId)).isNull();
                assertThat(game.textFormatter().format("Target=${target.name}, Missing=${missing.name}", source))
                                .isEqualTo("Target=Alice, Missing=");

                // Removing an existing entity leaves dangling references formatting safely too
                game.removeEntity(playerEntity.id());
                assertThat(game.textFormatter().format("Removed=${target.name}", source))
                                .isEqualTo("Removed=");
        }
}
