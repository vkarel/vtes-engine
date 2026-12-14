package net.vekn.vtes.views;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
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
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ViewTest {
        private Game game;
        private Entity gameEntity;
        private Entity playerEntity1;
        private Entity playerEntity2;
        private Entity actionEntity;
        private Entity cardEntity;
        private Entity minionEntity;
        private Entity permanentEntity;
        private Entity uncontrolledEntity;

        private CardView cardView;
        private GameView gameView;
        private PlayerView playerView1;
        private PlayerView playerView2;
        private ActionView actionView;
        private Environment environment;

        @BeforeEach
        void setUp() {
                var views = Views.instance();
                var cards = StandardCards.create();
                environment = Environment.builder().cards(cards).views(views).build();

                gameEntity = EntityUtils.createTestGame();
                playerEntity1 = EntityUtils.player("Player 1", gameEntity.id());
                playerEntity2 = EntityUtils.player("Player 2", gameEntity.id());

                actionEntity = Entity.builder()
                                .type(EntityType.ACTION)
                                .attribute(Attributes.OWNER, gameEntity.id().toString())
                                .attribute(Attributes.CONTROLLER, gameEntity.id().toString())
                                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
                                .build();

                cardEntity = EntityUtils.card("100001", Region.READY, playerEntity1.id());

                minionEntity = Entity.builder()
                                .type(EntityType.MINION)
                                .attribute(Attributes.OWNER, playerEntity1.id().toString())
                                .attribute(Attributes.CONTROLLER, playerEntity1.id().toString())
                                .build();

                permanentEntity = Entity.builder()
                                .type(EntityType.PERMANENT)
                                .attribute(Attributes.OWNER, playerEntity1.id().toString())
                                .attribute(Attributes.CONTROLLER, playerEntity1.id().toString())
                                .build();

                uncontrolledEntity = Entity.builder()
                                .type(EntityType.UNCONTROLLED)
                                .attribute(Attributes.OWNER, playerEntity1.id().toString())
                                .attribute(Attributes.CONTROLLER, playerEntity2.id().toString())
                                .build();

                game = new Game.Builder()
                                .environment(environment)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity1)
                                .entity(playerEntity2)
                                .entity(actionEntity)
                                .entity(cardEntity)
                                .entity(minionEntity)
                                .entity(permanentEntity)
                                .entity(uncontrolledEntity)
                                .build();

                gameView = game.getView(gameEntity.id(), GameView.class);
                playerView1 = game.getView(playerEntity1.id(), PlayerView.class);
                playerView2 = game.getView(playerEntity2.id(), PlayerView.class);
                actionView = game.getView(actionEntity.id(), ActionView.class);
                cardView = game.getView(cardEntity.id(), CardView.class);
        }

        @Test
        void shouldExposeEntityId() {
                assertThat(cardView.id()).isEqualTo(cardEntity.id());
        }

        @Test
        void shouldPointGameActionAndPlayerToGame() {
                // GameView
                assertThat(gameView.ownerId()).isEqualTo(game.id());
                assertThat(gameView.controllerId()).isEqualTo(game.id());
                assertThat(gameView.owner()).isSameAs(gameView);
                assertThat(gameView.controller()).isSameAs(gameView);
                assertThat(gameEntity.get(Attributes.OWNER)).isEqualTo(game.id().toString());
                assertThat(gameEntity.get(Attributes.CONTROLLER)).isEqualTo(game.id().toString());

                // ActionView
                assertThat(actionView.ownerId()).isEqualTo(game.id());
                assertThat(actionView.controllerId()).isEqualTo(game.id());
                assertThat(actionView.owner()).isSameAs(gameView);
                assertThat(actionView.controller()).isSameAs(gameView);
                assertThat(actionEntity.get(Attributes.OWNER)).isEqualTo(game.id().toString());
                assertThat(actionEntity.get(Attributes.CONTROLLER)).isEqualTo(game.id().toString());

                // PlayerView
                assertThat(playerView1.ownerId()).isEqualTo(game.id());
                assertThat(playerView1.controllerId()).isEqualTo(game.id());
                assertThat(playerView1.owner()).isSameAs(gameView);
                assertThat(playerView1.controller()).isSameAs(gameView);
                assertThat(playerEntity1.get(Attributes.OWNER)).isEqualTo(game.id().toString());
                assertThat(playerEntity1.get(Attributes.CONTROLLER)).isEqualTo(game.id().toString());
        }

        @Test
        void shouldPointRestOfViewsToPlayer() {
                // CardView
                assertThat(cardView.ownerId()).isEqualTo(playerEntity1.id());
                assertThat(cardView.controllerId()).isEqualTo(playerEntity1.id());
                assertThat(cardView.owner()).isSameAs(playerView1);
                assertThat(cardView.controller()).isSameAs(playerView1);
                assertThat(cardEntity.get(Attributes.OWNER)).isEqualTo(playerEntity1.id().toString());
                assertThat(cardEntity.get(Attributes.CONTROLLER)).isEqualTo(playerEntity1.id().toString());

                // MinionView
                MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
                assertThat(minionView.ownerId()).isEqualTo(playerEntity1.id());
                assertThat(minionView.controllerId()).isEqualTo(playerEntity1.id());
                assertThat(minionView.owner()).isSameAs(playerView1);
                assertThat(minionView.controller()).isSameAs(playerView1);
                assertThat(minionEntity.get(Attributes.OWNER)).isEqualTo(playerEntity1.id().toString());
                assertThat(minionEntity.get(Attributes.CONTROLLER)).isEqualTo(playerEntity1.id().toString());

                // PermanentView
                PermanentView permanentView = game.getView(permanentEntity.id(), PermanentView.class);
                assertThat(permanentView.ownerId()).isEqualTo(playerEntity1.id());
                assertThat(permanentView.controllerId()).isEqualTo(playerEntity1.id());
                assertThat(permanentView.owner()).isSameAs(playerView1);
                assertThat(permanentView.controller()).isSameAs(playerView1);
                assertThat(permanentEntity.get(Attributes.OWNER)).isEqualTo(playerEntity1.id().toString());
                assertThat(permanentEntity.get(Attributes.CONTROLLER)).isEqualTo(playerEntity1.id().toString());

                // UncontrolledView (different owner and controller)
                UncontrolledView uncontrolledView = game.getView(uncontrolledEntity.id(), UncontrolledView.class);
                assertThat(uncontrolledView.ownerId()).isEqualTo(playerEntity1.id());
                assertThat(uncontrolledView.controllerId()).isEqualTo(playerEntity2.id());
                assertThat(uncontrolledView.owner()).isSameAs(playerView1);
                assertThat(uncontrolledView.controller()).isSameAs(playerView2);
                assertThat(uncontrolledEntity.get(Attributes.OWNER)).isEqualTo(playerEntity1.id().toString());
                assertThat(uncontrolledEntity.get(Attributes.CONTROLLER)).isEqualTo(playerEntity2.id().toString());
        }

        @Test
        void shouldThrowWhenOwnerAttributeMissing() {
                Entity bareEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.CARD_ID, "100002")
                                .attribute(Attributes.REGION, Region.ASH_HEAP.name())
                                .attribute(Attributes.CONTROLLER, UUID.randomUUID().toString())
                                .build();

                Game gameWithBareCard = new Game.Builder()
                                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance())
                                                .build())
                                .id(UUID.randomUUID())
                                .entity(EntityUtils.createTestGame())
                                .entity(bareEntity)
                                .build();

                CardView bareCardView = gameWithBareCard.getView(bareEntity.id(), CardView.class);
                assertThatThrownBy(bareCardView::ownerId)
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'owner'");

                assertThatThrownBy(bareCardView::owner)
                                .isInstanceOf(EngineNoSuchElementException.class);
        }

        @Test
        void shouldThrowWhenControllerAttributeMissing() {
                Entity bareEntity = Entity.builder()
                                .type(EntityType.CARD)
                                .attribute(Attributes.CARD_ID, "100002")
                                .attribute(Attributes.REGION, Region.ASH_HEAP.name())
                                .attribute(Attributes.OWNER, UUID.randomUUID().toString())
                                .build();

                Game gameWithBareCard = new Game.Builder()
                                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance())
                                                .build())
                                .id(UUID.randomUUID())
                                .entity(EntityUtils.createTestGame())
                                .entity(bareEntity)
                                .build();

                CardView bareCardView = gameWithBareCard.getView(bareEntity.id(), CardView.class);
                assertThatThrownBy(bareCardView::controllerId)
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'controller'");

                assertThatThrownBy(bareCardView::controller)
                                .isInstanceOf(EngineNoSuchElementException.class);
        }

        @Test
        void shouldExposeEntityType() {
                assertThat(cardView.type()).isEqualTo(EntityType.CARD);
                assertThat(gameView.type()).isEqualTo(EntityType.GAME);
                assertThat(playerView1.type()).isEqualTo(EntityType.PLAYER);
        }

        @Test
        void shouldFilterCardsInRegionForPlayer() {
                var predicate = playerView1.myCardsInRegion(Region.READY);
                assertThat(predicate.test(cardView)).isTrue();

                var ashHeapPredicate = playerView1.myCardsInRegion(Region.ASH_HEAP);
                assertThat(ashHeapPredicate.test(cardView)).isFalse();

                var player2Predicate = playerView2.myCardsInRegion(Region.READY);
                assertThat(player2Predicate.test(cardView)).isFalse();
        }

        @Test
        void shouldMarkDirtyViaPackagePrivateMethod() {
                cardView.markDirty();
                assertThat(cardView.id()).isEqualTo(cardEntity.id());
        }

        @Test
        void shouldMarkDirtyWhenPackagePrivateSetModifiesAttribute() {
                assertThat(cardView.get(Attributes.REGION)).isEqualTo(Region.READY.name());

                // Modifying attribute updates entity
                cardView.set(Attributes.REGION, Region.ASH_HEAP.name());
                assertThat(cardView.get(Attributes.REGION)).isEqualTo(Region.ASH_HEAP.name());
        }

        @Test
        void shouldKeepSameValueWhenSettingIdenticalValue() {
                cardView.set(Attributes.REGION, Region.READY.name());
                assertThat(cardView.get(Attributes.REGION)).isEqualTo(Region.READY.name());
        }

        @Test
        void shouldProvideAccessToGame() {
                assertThat(cardView.game()).isSameAs(game);
        }

        @Test
        void shouldAllowCallingReconcile() {
                cardView.reconcile();
                playerView1.reconcile();
                gameView.reconcile();
        }

        @Test
        void shouldFallbackToCardAttributesWhenAbsentOnEntity() {
                Entity vampireCard = EntityUtils.card("200016", Region.UNCONTROLLED, playerEntity1.id());
                Game testGame = new Game.Builder()
                                .environment(environment)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity1)
                                .entity(vampireCard)
                                .build();

                CardView vampireView = testGame.getView(vampireCard.id(), CardView.class);
                assertThat(vampireCard.get(Attributes.CAPACITY)).isNull();
                assertThat(vampireView.get(Attributes.CAPACITY)).isEqualTo("6");
                assertThat(vampireView.capacity()).isEqualTo(6);
                assertThat(vampireView.optionalInteger(Attributes.CAPACITY)).contains(6);

                vampireView.set(Attributes.CAPACITY, 7);
                assertThat(vampireView.get(Attributes.CAPACITY)).isEqualTo("7");
                assertThat(vampireView.capacity()).isEqualTo(7);
                assertThat(vampireView.optionalInteger(Attributes.CAPACITY)).contains(7);
        }

        @Test
        void shouldPersistAndReconcileAttachedViews() {
                MinionView minionView = game.getView(minionEntity.id(), MinionView.class);
                PermanentView permanentView = game.getView(permanentEntity.id(), PermanentView.class);

                assertThat(minionView.attachedViews()).isEmpty();
                assertThat(permanentView.attachedToId()).isEmpty();
                assertThat(permanentView.attachedTo()).isEmpty();

                minionView.attachView(permanentView);

                assertThat(minionView.attachedViews()).containsExactly(permanentView);
                assertThat(permanentView.attachedToId()).contains(minionView.id());
                assertThat(permanentView.attachedTo()).contains(minionView);
                assertThat(permanentEntity.get(Attributes.ATTACHED_TO)).isEqualTo(minionView.id().toString());

                // Calling attachView again with same view does not duplicate it
                minionView.attachView(permanentView);
                assertThat(minionView.attachedViews()).containsExactly(permanentView);

                // Simulate deserialization into a fresh Game and reconcile
                Game restoredGame = new Game.Builder()
                                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance())
                                                .build())
                                .entities(game.entities())
                                .build();
                MinionView restoredMinion = restoredGame.getView(minionEntity.id(), MinionView.class);
                PermanentView restoredPermanent = restoredGame.getView(permanentEntity.id(), PermanentView.class);

                assertThat(restoredMinion.attachedViews()).isEmpty();
                restoredMinion.reconcile();
                assertThat(restoredMinion.attachedViews()).containsExactly(restoredPermanent);
                assertThat(restoredPermanent.attachedTo()).contains(restoredMinion);

                // Detaching clears the attribute and removes from attachedViews
                minionView.detachView(permanentView);
                assertThat(minionView.attachedViews()).isEmpty();
                assertThat(permanentView.attachedToId()).isEmpty();
                assertThat(permanentEntity.get(Attributes.ATTACHED_TO)).isNull();
        }

        @Test
        void shouldSupportMandatoryString() {
                cardView.set("customText", "hello");
                assertThat(cardView.mandatoryString("customText")).isEqualTo("hello");

                assertThatThrownBy(() -> cardView.mandatoryString("nonExistent"))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'nonExistent'");

                cardView.set("emptyText", "");
                assertThatThrownBy(() -> cardView.mandatoryString("emptyText"))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'emptyText'");
        }

        @Test
        void shouldSupportMandatoryInteger() {
                cardView.set("count", 42);
                assertThat(cardView.mandatoryInteger("count")).isEqualTo(42);

                assertThatThrownBy(() -> cardView.mandatoryInteger("missingCount"))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'missingCount'");

                cardView.set("badCount", "not-a-number");
                assertThatThrownBy(() -> cardView.mandatoryInteger("badCount"))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badCount'");
        }

        @Test
        void shouldSupportMandatoryId() {
                UUID randomId = UUID.randomUUID();
                cardView.set("targetId", randomId);
                assertThat(cardView.mandatoryId("targetId")).isEqualTo(randomId);

                assertThatThrownBy(() -> cardView.mandatoryId("missingTargetId"))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'missingTargetId'");

                cardView.set("badTargetId", "not-a-uuid");
                assertThatThrownBy(() -> cardView.mandatoryId("badTargetId"))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badTargetId'");
        }

        @Test
        void shouldSupportMandatoryEnum() {
                cardView.set("myRegion", Region.TORPOR.name());
                assertThat(cardView.mandatoryEnum("myRegion", Region.class)).isEqualTo(Region.TORPOR);

                assertThatThrownBy(() -> cardView.mandatoryEnum("missingRegion", Region.class))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'missingRegion'");

                cardView.set("badRegion", "UNKNOWN_REGION");
                assertThatThrownBy(() -> cardView.mandatoryEnum("badRegion", Region.class))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badRegion'");
        }

        @Test
        void shouldSupportMandatoryBoolean() {
                cardView.set("flag", "true");
                assertThat(cardView.mandatoryBoolean("flag")).isTrue();

                assertThatThrownBy(() -> cardView.mandatoryBoolean("missingFlag"))
                                .isInstanceOf(EngineNoSuchElementException.class)
                                .hasMessageContaining("Conversion failed for attribute 'missingFlag'");
        }

        @Test
        void shouldSupportOptionalString() {
                cardView.set("note", "text");
                assertThat(cardView.optionalString("note")).contains("text");
                assertThat(cardView.optionalString("note", "defaultVal")).isEqualTo("text");

                assertThat(cardView.optionalString("missingNote")).isEmpty();
                assertThat(cardView.optionalString("missingNote", "defaultVal")).isEqualTo("defaultVal");

                cardView.set("emptyNote", "");
                assertThat(cardView.optionalString("emptyNote")).isEmpty();
                assertThat(cardView.optionalString("emptyNote", "defaultVal")).isEqualTo("defaultVal");
        }

        @Test
        void shouldSupportOptionalInteger() {
                cardView.set("level", 5);
                assertThat(cardView.optionalInteger("level")).contains(5);
                assertThat(cardView.optionalInteger("level", 1)).isEqualTo(5);

                assertThat(cardView.optionalInteger("missingLevel")).isEmpty();
                assertThat(cardView.optionalInteger("missingLevel", 1)).isEqualTo(1);

                cardView.set("badLevel", "xyz");
                assertThatThrownBy(() -> cardView.optionalInteger("badLevel"))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badLevel'");

                assertThatThrownBy(() -> cardView.optionalInteger("badLevel", 1))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badLevel'");
        }

        @Test
        void shouldSupportOptionalId() {
                UUID id = UUID.randomUUID();
                UUID defaultId = UUID.randomUUID();
                cardView.set("refId", id);
                assertThat(cardView.optionalId("refId")).contains(id);
                assertThat(cardView.optionalId("refId", defaultId)).isEqualTo(id);

                assertThat(cardView.optionalId("missingRefId")).isEmpty();
                assertThat(cardView.optionalId("missingRefId", defaultId)).isEqualTo(defaultId);

                cardView.set("badRefId", "invalid-uuid");
                assertThatThrownBy(() -> cardView.optionalId("badRefId"))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badRefId'");

                assertThatThrownBy(() -> cardView.optionalId("badRefId", defaultId))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badRefId'");
        }

        @Test
        void shouldSupportOptionalEnum() {
                cardView.set("preferredRegion", Region.READY.name());
                assertThat(cardView.optionalEnum("preferredRegion", Region.class)).contains(Region.READY);
                assertThat(cardView.optionalEnum("preferredRegion", Region.class, Region.ASH_HEAP))
                                .isEqualTo(Region.READY);

                assertThat(cardView.optionalEnum("missingRegion", Region.class)).isEmpty();
                assertThat(cardView.optionalEnum("missingRegion", Region.class, Region.ASH_HEAP))
                                .isEqualTo(Region.ASH_HEAP);

                cardView.set("badEnum", "INVALID");
                assertThatThrownBy(() -> cardView.optionalEnum("badEnum", Region.class))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badEnum'");

                assertThatThrownBy(() -> cardView.optionalEnum("badEnum", Region.class, Region.ASH_HEAP))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Conversion failed for attribute 'badEnum'");
        }

        @Test
        void shouldSupportOptionalBoolean() {
                cardView.set("activeFlag", "true");
                assertThat(cardView.optionalBoolean("activeFlag")).contains(true);
                assertThat(cardView.optionalBoolean("activeFlag", false)).isTrue();

                assertThat(cardView.optionalBoolean("missingFlag")).isEmpty();
                assertThat(cardView.optionalBoolean("missingFlag", false)).isFalse();
        }

        @Test
        void shouldThrowEngineInvalidArgumentOnInvalidAsCast() {
                assertThatThrownBy(() -> cardView.as(PlayerView.class))
                                .isInstanceOf(EngineInvalidArgumentException.class)
                                .hasMessageContaining("Cannot cast to " + PlayerView.class.getName());

                assertThatThrownBy(() -> cardView.as(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldThrowEngineInvalidArgumentOnNullArgumentsInViewOperations() {
                assertThatThrownBy(() -> cardView.moveTo(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> cardView.attachView(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> cardView.detachView(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> cardView.addAttributeEffect(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> cardView.removeAttributeEffect(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> cardView.value(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> cardView.enumValue("test", null, null))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> cardView.set(null, "val"))
                                .isInstanceOf(EngineInvalidArgumentException.class);

                assertThatThrownBy(() -> cardView.removeGameActionsFrom(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldAssignCryptAndVampireGameActionsAndFilterUsableActions() {
                Entity vampireEntity = EntityUtils.card("200016", Region.UNCONTROLLED, playerEntity1.id());
                Entity imbuedEntity = EntityUtils.card("200102", Region.UNCONTROLLED, playerEntity1.id());
                Entity equipEntity = EntityUtils.card("100001", Region.HAND, playerEntity1.id());

                Game customGame = new Game.Builder()
                                .environment(environment)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity1)
                                .entity(vampireEntity)
                                .entity(imbuedEntity)
                                .entity(equipEntity)
                                .build();

                GameView gv = customGame.view();
                gv.setActivePlayer(playerEntity1.id());
                PlayerView pv = customGame.getView(playerEntity1.id(), PlayerView.class);
                pv.set(Attributes.POOL, 10);
                pv.set(Attributes.TRANSFERS, 4);

                CardView vampView = customGame.getView(vampireEntity.id(), CardView.class);
                CardView imbuedView = customGame.getView(imbuedEntity.id(), CardView.class);
                CardView equipView = customGame.getView(equipEntity.id(), CardView.class);

                assertThat(vampView.optionalCard()).isPresent();
                assertThat(vampView.gameActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactlyInAnyOrder(
                                                StandardGameActions.INFLUENCE_TO,
                                                StandardGameActions.INFLUENCE_FROM,
                                                StandardGameActions.INFLUENCE_OUT,
                                                StandardGameActions.BLEED,
                                                StandardGameActions.HUNT,
                                                StandardGameActions.GO_ANARCH,
                                                StandardGameActions.RESCUE,
                                                StandardGameActions.RESCUE_SELF,
                                                StandardGameActions.DIABLERIE,
                                                StandardGameActions.CAST_VOTES,
                                                StandardGameActions.CAST_BALLOT,
                                                StandardGameActions.PAY_TITLE_CONTEST,
                                                StandardGameActions.YIELD_TITLE_CONTEST);

                assertThat(imbuedView.gameActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactlyInAnyOrder(
                                                "200102:move_blood",
                                                StandardGameActions.INFLUENCE_TO,
                                                StandardGameActions.INFLUENCE_FROM,
                                                StandardGameActions.INFLUENCE_OUT,
                                                StandardGameActions.BLEED);

                assertThat(equipView.gameActions()).isEmpty();

                // Influence phase: blood=2 -> influenceTo and influenceFrom usable
                gv.setPhase(Phase.INFLUENCE);
                vampView.set(Attributes.BLOOD, 2);
                assertThat(vampView.usableGameActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactlyInAnyOrder(
                                                StandardGameActions.INFLUENCE_TO,
                                                StandardGameActions.INFLUENCE_FROM);

                // Blood >= capacity (6) -> influenceOut becomes usable
                vampView.set(Attributes.BLOOD, 6);
                assertThat(vampView.usableGameActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactlyInAnyOrder(
                                                StandardGameActions.INFLUENCE_TO,
                                                StandardGameActions.INFLUENCE_FROM,
                                                StandardGameActions.INFLUENCE_OUT);

                // Enter play (READY) and switch to MINION phase -> bleed, hunt usable
                // (rescue and diablerie require a vampire in torpor)
                vampView.moveTo(Region.READY);
                gv.setPhase(Phase.MINION);
                assertThat(vampView.usableGameActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactlyInAnyOrder(
                                                StandardGameActions.BLEED,
                                                StandardGameActions.HUNT,
                                                StandardGameActions.GO_ANARCH);

                // Locking prevents usability while assigned actions remain
                vampView.set(Attributes.LOCKED, true);
                assertThat(vampView.usableGameActions()).isEmpty();
                assertThat(vampView.gameActions()).hasSize(13);
        }

        @Test
        void shouldAssignAndRevokeProvidedGameActionsForAttachedCardInPlay() {
                GameActionDefinition equipShoot = GameActionDefinitionBuilder.create("equip_shoot")
                                .name("Shoot")
                                .combat()
                                .assignable(subject -> subject != null
                                                && subject.optionalCard().map(Card::isCrypt).orElse(false))
                                .build();
                GameActionDefinition toreadorDance = GameActionDefinitionBuilder.create("toreador_dance")
                                .name("Toreador Dance")
                                .action()
                                .assignable(subject -> subject != null
                                                && "Toreador".equals(subject.get(Attributes.CLAN)))
                                .usable((g, subject) -> g.view().phase() == Phase.MINION
                                                && subject.region() == Region.READY)
                                .build();

                Card magicWeapon = CardBuilder.create("900001")
                                .name("Special Weapon")
                                .type("Equipment")
                                .providedGameAction("equip_shoot")
                                .providedGameAction("toreador_dance")
                                .build();

                Map<String, Card> cardMap = new HashMap<>();
                cardMap.put("200016", environment.cards().byId("200016")); // Adrianne (Toreador)
                cardMap.put("200022", environment.cards().byId("200022")); // Agrippina (Nosferatu)
                cardMap.put("900001", magicWeapon);

                List<GameActionDefinition> allDefs = new java.util.ArrayList<>(
                                List.of(
                                                StandardGameActions.drawCard(),
                                                StandardGameActions.influenceTo(),
                                                StandardGameActions.influenceFrom(),
                                                StandardGameActions.influenceOut(),
                                                StandardGameActions.bleed(),
                                                StandardGameActions.hunt(),
                                                StandardGameActions.rescue(),
                                                StandardGameActions.diablerie(),
                                                equipShoot,
                                                toreadorDance));

                Environment customEnv = Environment.builder()
                                .cards(new CardsRepository(cardMap))
                                .views(Views.instance())
                                .gameActionDefinitions(new GameActionDefinitionsRepository(allDefs))
                                .build();

                Entity toreadorEntity = EntityUtils.card("200016", Region.READY, playerEntity1.id());
                Entity nosferatuEntity = EntityUtils.card("200022", Region.READY, playerEntity1.id());
                Entity uncontrolledToreadorEntity = EntityUtils.card("200016", Region.UNCONTROLLED,
                                playerEntity1.id());
                Entity weaponEntity = EntityUtils.card("900001", Region.READY, playerEntity1.id());

                Game customGame = new Game.Builder()
                                .environment(customEnv)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity1)
                                .entity(toreadorEntity)
                                .entity(nosferatuEntity)
                                .entity(uncontrolledToreadorEntity)
                                .entity(weaponEntity)
                                .build();

                CardView toreador = customGame.getView(toreadorEntity.id(), CardView.class);
                CardView nosferatu = customGame.getView(nosferatuEntity.id(), CardView.class);
                CardView uncontrolledToreador = customGame.getView(uncontrolledToreadorEntity.id(), CardView.class);
                CardView weapon = customGame.getView(weaponEntity.id(), CardView.class);

                // Unattached Equipment in READY grants nothing yet
                assertThat(toreador.gameActions()).extracting(GameActionDefinition::id)
                                .doesNotContain("equip_shoot", "toreador_dance");
                assertThat(nosferatu.gameActions()).extracting(GameActionDefinition::id)
                                .doesNotContain("equip_shoot", "toreador_dance");

                // Attach to Toreador -> gets both actions
                toreador.attachView(weapon);
                assertThat(toreador.gameActions()).extracting(GameActionDefinition::id)
                                .contains("equip_shoot", "toreador_dance");
                assertThat(nosferatu.gameActions()).extracting(GameActionDefinition::id)
                                .doesNotContain("equip_shoot", "toreador_dance");
                assertThat(uncontrolledToreador.gameActions()).extracting(GameActionDefinition::id)
                                .doesNotContain("equip_shoot", "toreador_dance");

                // Burn equipment -> actions are removed from host
                weapon.moveTo(Region.ASH_HEAP);
                assertThat(toreador.gameActions()).extracting(GameActionDefinition::id)
                                .doesNotContain("equip_shoot", "toreador_dance");

                // Move back to READY while still attached -> actions are restored
                weapon.moveTo(Region.READY);
                assertThat(toreador.gameActions()).extracting(GameActionDefinition::id)
                                .contains("equip_shoot", "toreador_dance");

                // Detach from Toreador and attach to Nosferatu -> Nosferatu only gets
                // equip_shoot
                toreador.detachView(weapon);
                assertThat(toreador.gameActions()).extracting(GameActionDefinition::id)
                                .doesNotContain("equip_shoot", "toreador_dance");

                nosferatu.attachView(weapon);
                assertThat(nosferatu.gameActions()).extracting(GameActionDefinition::id)
                                .contains("equip_shoot")
                                .doesNotContain("toreador_dance");

                // If Nosferatu changes clan to Toreador dynamically, missing assignable action
                // is added
                nosferatu.set(Attributes.CLAN, "Toreador");
                assertThat(nosferatu.gameActions()).extracting(GameActionDefinition::id)
                                .contains("equip_shoot", "toreador_dance");

                // Removing weapon from game region removes provided actions
                weapon.moveTo(Region.REMOVED);
                assertThat(nosferatu.gameActions()).extracting(GameActionDefinition::id)
                                .doesNotContain("equip_shoot", "toreador_dance");
        }

        @Test
        void shouldRevokeProvidedGameActionsWhenUniqueCardBecomesContested() {
                GameActionDefinition bikeAction = GameActionDefinitionBuilder.create("bike_untap")
                                .name("Bike Action")
                                .use()
                                .build();
                Card uniqueBike = CardBuilder.create("900002")
                                .name("Special Bike")
                                .type("Equipment")
                                .unique()
                                .providedGameAction("bike_untap")
                                .build();

                Map<String, Card> cardMap = new HashMap<>();
                cardMap.put("200016", environment.cards().byId("200016"));
                cardMap.put("900002", uniqueBike);

                Environment customEnv = Environment.builder()
                                .cards(new CardsRepository(cardMap))
                                .views(Views.instance())
                                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(bikeAction)))
                                .build();

                Entity minion1Entity = EntityUtils.card("200016", Region.READY, playerEntity1.id());
                Entity minion2Entity = EntityUtils.card("200016", Region.READY, playerEntity2.id());
                Entity bike1Entity = EntityUtils.card("900002", Region.READY, playerEntity1.id());
                Entity bike2Entity = EntityUtils.card("900002", Region.READY, playerEntity2.id());

                Game customGame = new Game.Builder()
                                .environment(customEnv)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(playerEntity1)
                                .entity(playerEntity2)
                                .entity(minion1Entity)
                                .entity(minion2Entity)
                                .entity(bike1Entity)
                                .build();

                CardView minion1 = customGame.getView(minion1Entity.id(), CardView.class);
                CardView minion2 = customGame.getView(minion2Entity.id(), CardView.class);
                CardView bike1 = customGame.getView(bike1Entity.id(), CardView.class);

                minion1.attachView(bike1);
                assertThat(customGame.checkContest(bike1)).isFalse();
                assertThat(minion1.gameActions()).extracting(GameActionDefinition::id).containsExactly("bike_untap");

                // Register second copy and attach to minion2 -> checkContest contests both
                // bikes
                customGame.registerEntity(bike2Entity);
                CardView bike2 = customGame.getView(bike2Entity.id(), CardView.class);
                minion2.attachView(bike2);
                assertThat(minion2.gameActions()).extracting(GameActionDefinition::id).containsExactly("bike_untap");

                assertThat(customGame.checkContest(bike2)).isTrue();

                assertThat(bike1.isContested()).isTrue();
                assertThat(bike2.isContested()).isTrue();
                assertThat(minion1.gameActions()).isEmpty();
                assertThat(minion2.gameActions()).isEmpty();
        }

        @Test
        void shouldAssignIntrinsicDrawAndDiscardActionsToPlayerAcrossReconcile() {
                Environment stdEnv = Environment.builder()
                                .cards(environment.cards())
                                .views(Views.instance())
                                .gameActionDefinitions(StandardGameActions.create(environment.cards()))
                                .build();

                Entity p1 = EntityUtils.player("Alice", gameEntity.id());
                Game stdGame = new Game.Builder()
                                .environment(stdEnv)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(p1)
                                .build();

                PlayerView alice = stdGame.getView(p1.id(), PlayerView.class);
                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactlyInAnyOrder(
                                                StandardGameActions.DRAW_CARD,
                                                StandardGameActions.DISCARD_CARD,
                                                StandardGameActions.INFLUENCE_DRAW_CRYPT,
                                                StandardGameActions.EDGE_UNLOCK_POOL,
                                                StandardGameActions.BURN_POLITICAL_CARD_FOR_VOTE,
                                                StandardGameActions.END_PHASE,
                                                StandardGameActions.PASS_CANCEL_PRIORITY);

                stdGame.reconcile();
                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .containsExactlyInAnyOrder(
                                                StandardGameActions.DRAW_CARD,
                                                StandardGameActions.DISCARD_CARD,
                                                StandardGameActions.INFLUENCE_DRAW_CRYPT,
                                                StandardGameActions.EDGE_UNLOCK_POOL,
                                                StandardGameActions.BURN_POLITICAL_CARD_FOR_VOTE,
                                                StandardGameActions.END_PHASE,
                                                StandardGameActions.PASS_CANCEL_PRIORITY);
        }

        @Test
        void shouldGrantAndRevokeProvidedGameActionsForPlayerView() {
                GameActionDefinition playerDrawReplacement = GameActionDefinitionBuilder
                                .create("player_capuchin_draw")
                                .name("Capuchin Replacement")
                                .use()
                                .replacementDraw()
                                .assignable(subject -> subject != null && subject.type() == EntityType.PLAYER)
                                .build();

                Card capuchin = CardBuilder.create("900003")
                                .name("Test Capuchin")
                                .type("Master")
                                .unique()
                                .providedGameAction("player_capuchin_draw")
                                .build();

                Map<String, Card> cardMap = new HashMap<>();
                cardMap.put("900003", capuchin);

                List<GameActionDefinition> allDefs = List.of(
                                StandardGameActions.drawCard(),
                                StandardGameActions.discardCard(),
                                playerDrawReplacement);

                Environment customEnv = Environment.builder()
                                .cards(new CardsRepository(cardMap))
                                .views(Views.instance())
                                .gameActionDefinitions(new GameActionDefinitionsRepository(allDefs))
                                .build();

                Entity p1 = EntityUtils.player("Alice", gameEntity.id());
                Entity cardInHand = EntityUtils.card("900003", Region.HAND, p1.id());

                Game customGame = new Game.Builder()
                                .environment(customEnv)
                                .id(gameEntity.id())
                                .entity(gameEntity)
                                .entity(p1)
                                .entity(cardInHand)
                                .build();

                PlayerView alice = customGame.getView(p1.id(), PlayerView.class);
                CardView capuchinView = customGame.getView(cardInHand.id(), CardView.class);

                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .doesNotContain("player_capuchin_draw");

                capuchinView.moveTo(Region.IN_PLAY);
                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .contains("player_capuchin_draw");

                customGame.reconcile();
                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .contains("player_capuchin_draw");

                capuchinView.contest();
                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .doesNotContain("player_capuchin_draw");

                capuchinView.moveTo(Region.IN_PLAY);
                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .contains("player_capuchin_draw");

                capuchinView.moveTo(Region.ASH_HEAP);
                assertThat(alice.gameActions())
                                .extracting(GameActionDefinition::id)
                                .doesNotContain("player_capuchin_draw");
        }

        @Test
        void shouldBurnQueueNestedAttachmentsBeforeHostAndDeduplicate() {
                UUID gameId = UUID.randomUUID();
                Entity gEntity = EntityUtils.createTestGame(gameId);
                Entity p1 = EntityUtils.player("Alice", gameId);
                Entity p2 = EntityUtils.player("Bob", gameId);
                Entity hostE = EntityUtils.card("200001", Region.READY, p1.id());
                Entity childE = EntityUtils.card("100001", Region.IN_PLAY, p1.id());
                Entity grandchildE = EntityUtils.card("100002", Region.IN_PLAY, p2.id());

                Game customGame = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gEntity)
                                .entity(p1)
                                .entity(p2)
                                .entity(hostE)
                                .entity(childE)
                                .entity(grandchildE)
                                .build();

                View host = customGame.getView(hostE.id());
                View child = customGame.getView(childE.id());
                View grandchild = customGame.getView(grandchildE.id());

                child.attachView(grandchild);
                host.attachView(child);

                host.burn();
                assertThat(customGame.queue().toList()).containsExactly(
                                Events.burnPermanent(grandchild.id(), Region.ASH_HEAP),
                                Events.burnPermanent(child.id(), Region.ASH_HEAP),
                                Events.burnPermanent(host.id(), Region.ASH_HEAP));

                host.burn();
                child.burn(Region.REMOVED);
                assertThat(customGame.queue().toList()).containsExactly(
                                Events.burnPermanent(grandchild.id(), Region.ASH_HEAP),
                                Events.burnPermanent(child.id(), Region.ASH_HEAP),
                                Events.burnPermanent(host.id(), Region.ASH_HEAP));
        }

        @Test
        void shouldBurnToRemovedRouteOustedAndSurvivingAttachmentsAndIgnoreTerminalOrSameRegion() {
                UUID gameId = UUID.randomUUID();
                Entity gEntity = EntityUtils.createTestGame(gameId);
                Entity p1 = EntityUtils.player("Alice", gameId);
                Entity p2 = EntityUtils.player("Bob", gameId);
                Entity bobHostE = EntityUtils.card("200001", Region.READY, p2.id());
                Entity bobAttachE = EntityUtils.card("100001", Region.IN_PLAY, p2.id());
                Entity aliceAttachE = EntityUtils.card("100002", Region.IN_PLAY, p1.id());
                Entity ashE = EntityUtils.card("100001", Region.ASH_HEAP, p1.id());
                Entity removedE = EntityUtils.card("100002", Region.REMOVED, p1.id());

                Game customGame = new Game.Builder()
                                .environment(environment)
                                .id(gameId)
                                .entity(gEntity)
                                .entity(p1)
                                .entity(p2)
                                .entity(bobHostE)
                                .entity(bobAttachE)
                                .entity(aliceAttachE)
                                .entity(ashE)
                                .entity(removedE)
                                .build();

                customGame.getView(p2.id()).set(Attributes.OUSTED, true);
                View bobHost = customGame.getView(bobHostE.id());
                View bobAttach = customGame.getView(bobAttachE.id());
                View aliceAttach = customGame.getView(aliceAttachE.id());
                View alreadyAsh = customGame.getView(ashE.id());
                View alreadyRemoved = customGame.getView(removedE.id());

                bobHost.attachView(bobAttach);
                bobHost.attachView(aliceAttach);

                alreadyAsh.burn();
                alreadyRemoved.burn(Region.ASH_HEAP);
                bobHost.burn(Region.READY);
                assertThat(customGame.queue().isEmpty()).isTrue();

                bobHost.burn(Region.REMOVED);
                assertThat(customGame.queue().toList()).containsExactly(
                                Events.burnPermanent(bobAttach.id(), Region.REMOVED),
                                Events.burnPermanent(aliceAttach.id(), Region.ASH_HEAP),
                                Events.burnPermanent(bobHost.id(), Region.REMOVED));
        }

        @Test
        void shouldBurnRejectNullTargetRegion() {
                assertThatThrownBy(() -> cardView.burn(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThat(game.queue().isEmpty()).isTrue();
        }

        @Test
        void shouldTrackTurnAndRoundScopedUsageWithIndependentKeysAndRejectInvalidKeys() {
                // Turn-scoped usage: default + keyed slots are independent and cleared together
                assertThat(cardView.isUsedThisTurn()).isFalse();
                assertThat(cardView.isUsedThisTurn("abilityA")).isFalse();

                cardView.markUsedThisTurn();
                cardView.markUsedThisTurn(); // idempotent
                assertThat(cardView.isUsedThisTurn()).isTrue();
                assertThat(cardView.isUsedThisTurn("abilityA")).isFalse();

                cardView.markUsedThisTurn("abilityA");
                assertThat(cardView.isUsedThisTurn("abilityA")).isTrue();
                assertThat(cardView.isUsedThisTurn("abilityB")).isFalse();

                cardView.clearUsedThisTurn();
                assertThat(cardView.isUsedThisTurn()).isFalse();
                assertThat(cardView.isUsedThisTurn("abilityA")).isFalse();

                // Round-scoped usage: auto-expires when ROUND advances without explicit clearing
                game.view().set(Attributes.ROUND, 1);
                assertThat(cardView.isUsedInRound()).isFalse();
                cardView.markUsedInRound();
                cardView.markUsedInRound("unlock");
                assertThat(cardView.isUsedInRound()).isTrue();
                assertThat(cardView.isUsedInRound("unlock")).isTrue();
                assertThat(cardView.isUsedInRound("other")).isFalse();

                game.view().set(Attributes.ROUND, 2);
                assertThat(cardView.isUsedInRound()).isFalse();
                assertThat(cardView.isUsedInRound("unlock")).isFalse();

                // Invalid keys rejected
                assertThatThrownBy(() -> cardView.markUsedThisTurn(null))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> cardView.markUsedThisTurn("   "))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> cardView.markUsedThisTurn("a,b"))
                                .isInstanceOf(EngineInvalidArgumentException.class);
                assertThatThrownBy(() -> cardView.markUsedInRound("a|b"))
                                .isInstanceOf(EngineInvalidArgumentException.class);
        }

        @Test
        void shouldTrackActionCombatAndCombatRoundScopedUsageAcrossTransitions() {
                // Without active action or combat, queries return false and marks are no-ops
                assertThat(cardView.isUsedInAction()).isFalse();
                assertThat(cardView.isUsedInCombat()).isFalse();
                assertThat(cardView.isUsedInCombatRound()).isFalse();
                cardView.markUsedInAction();
                cardView.markUsedInCombat();
                cardView.markUsedInCombatRound();
                assertThat(cardView.optionalString(Attributes.USED_IN_ACTION)).isEmpty();
                assertThat(cardView.optionalString(Attributes.USED_IN_COMBAT)).isEmpty();
                assertThat(cardView.optionalString(Attributes.USED_IN_COMBAT_ROUND)).isEmpty();

                // Action scope: tracks on cardView and directly on ActionView, resets on new action
                UUID act1Id = UUID.randomUUID();
                UUID act2Id = UUID.randomUUID();
                Entity act1 = Entity.builder()
                                .id(act1Id)
                                .type(EntityType.ACTION)
                                .attribute(Attributes.OWNER, playerEntity1.id())
                                .attribute(Attributes.CONTROLLER, playerEntity1.id())
                                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
                                .attribute(Attributes.ACTING_MINION, cardView.id())
                                .attribute(Attributes.ACTING_PLAYER, playerEntity1.id())
                                .build();
                Entity act2 = Entity.builder()
                                .id(act2Id)
                                .type(EntityType.ACTION)
                                .attribute(Attributes.OWNER, playerEntity1.id())
                                .attribute(Attributes.CONTROLLER, playerEntity1.id())
                                .attribute(Attributes.ACTION_DEFINITION_ID, StandardGameActions.BLEED)
                                .attribute(Attributes.ACTING_MINION, cardView.id())
                                .attribute(Attributes.ACTING_PLAYER, playerEntity1.id())
                                .build();
                game.registerEntity(act1);
                game.registerEntity(act2);
                game.view().set(Attributes.CURRENT_ACTION, act1Id);

                ActionView action1 = game.getView(act1Id, ActionView.class);
                cardView.markUsedInAction();
                action1.markUsedInAction("100366");
                assertThat(cardView.isUsedInAction()).isTrue();
                assertThat(action1.isUsedInAction("100366")).isTrue();
                assertThat(action1.isUsedInAction("other")).isFalse();

                game.view().set(Attributes.CURRENT_ACTION, act2Id);
                assertThat(cardView.isUsedInAction()).isFalse();

                // Combat & combat-round scopes: multiple keys coexist, combat round resets independently of combat
                Entity defenderE = EntityUtils.card("200001", Region.READY, playerEntity2.id());
                game.registerEntity(defenderE);
                CombatView combat1 = CombatView.createStandalone(game, cardView.id(), defenderE.id());

                cardView.markUsedInCombat("cancel");
                combat1.markUsedInCombat("101772");
                cardView.markUsedInCombatRound("101348");
                cardView.markUsedInCombatRound("101538");

                assertThat(cardView.isUsedInCombat("cancel")).isTrue();
                assertThat(cardView.isUsedInCombat("dodge")).isFalse();
                assertThat(combat1.isUsedInCombat("101772")).isTrue();
                assertThat(cardView.isUsedInCombatRound("101348")).isTrue();
                assertThat(cardView.isUsedInCombatRound("101538")).isTrue();

                // Advancing combat round clears combat-round usage while keeping combat-wide usage intact
                combat1.set(Attributes.COMBAT_ROUND, 2);
                assertThat(cardView.isUsedInCombatRound("101348")).isFalse();
                assertThat(cardView.isUsedInCombatRound("101538")).isFalse();
                assertThat(cardView.isUsedInCombat("cancel")).isTrue();

                // New combat resets combat-wide usage as well
                CombatView.createStandalone(game, cardView.id(), defenderE.id());
                assertThat(cardView.isUsedInCombat("cancel")).isFalse();
        }

        @Test
        void shouldPreserveScopedUsageAcrossJsonSerializationRoundtrip() {
                game.view().set(Attributes.ROUND, 3);
                Entity defenderE = EntityUtils.card("200001", Region.READY, playerEntity2.id());
                game.registerEntity(defenderE);
                CombatView.createStandalone(game, cardView.id(), defenderE.id());

                cardView.markUsedThisTurn();
                cardView.markUsedInRound("unlock");
                cardView.markUsedInCombat("cancel");
                cardView.markUsedInCombatRound("101538");

                String json = game.toJson();
                Game reloaded = new Game.Builder()
                                .environment(environment)
                                .id(game.id())
                                .fromJson(json)
                                .build();
                reloaded.reconcile();

                View reloadedCard = reloaded.getView(cardView.id());
                assertThat(reloadedCard.isUsedThisTurn()).isTrue();
                assertThat(reloadedCard.isUsedInRound("unlock")).isTrue();
                assertThat(reloadedCard.isUsedInCombat("cancel")).isTrue();
                assertThat(reloadedCard.isUsedInCombatRound("101538")).isTrue();
                assertThat(reloadedCard.isUsedInCombat("other")).isFalse();
        }
}
