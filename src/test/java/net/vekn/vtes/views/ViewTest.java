package net.vekn.vtes.views;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.exceptions.EngineInvalidArgument;
import net.vekn.vtes.exceptions.EngineNoSuchElementException;
import net.vekn.vtes.exceptions.EntityException;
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
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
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
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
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
        assertThat(predicate.apply(cardView)).isTrue();

        var ashHeapPredicate = playerView1.myCardsInRegion(Region.ASH_HEAP);
        assertThat(ashHeapPredicate.apply(cardView)).isFalse();

        var player2Predicate = playerView2.myCardsInRegion(Region.READY);
        assertThat(player2Predicate.apply(cardView)).isFalse();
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
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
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
                .isInstanceOf(EngineInvalidArgument.class)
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
                .isInstanceOf(EngineInvalidArgument.class)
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
                .isInstanceOf(EngineInvalidArgument.class)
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
                .isInstanceOf(EngineInvalidArgument.class)
                .hasMessageContaining("Conversion failed for attribute 'badLevel'");

        assertThatThrownBy(() -> cardView.optionalInteger("badLevel", 1))
                .isInstanceOf(EngineInvalidArgument.class)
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
                .isInstanceOf(EngineInvalidArgument.class)
                .hasMessageContaining("Conversion failed for attribute 'badRefId'");

        assertThatThrownBy(() -> cardView.optionalId("badRefId", defaultId))
                .isInstanceOf(EngineInvalidArgument.class)
                .hasMessageContaining("Conversion failed for attribute 'badRefId'");
    }

    @Test
    void shouldSupportOptionalEnum() {
        cardView.set("preferredRegion", Region.READY.name());
        assertThat(cardView.optionalEnum("preferredRegion", Region.class)).contains(Region.READY);
        assertThat(cardView.optionalEnum("preferredRegion", Region.class, Region.ASH_HEAP)).isEqualTo(Region.READY);

        assertThat(cardView.optionalEnum("missingRegion", Region.class)).isEmpty();
        assertThat(cardView.optionalEnum("missingRegion", Region.class, Region.ASH_HEAP)).isEqualTo(Region.ASH_HEAP);

        cardView.set("badEnum", "INVALID");
        assertThatThrownBy(() -> cardView.optionalEnum("badEnum", Region.class))
                .isInstanceOf(EngineInvalidArgument.class)
                .hasMessageContaining("Conversion failed for attribute 'badEnum'");

        assertThatThrownBy(() -> cardView.optionalEnum("badEnum", Region.class, Region.ASH_HEAP))
                .isInstanceOf(EngineInvalidArgument.class)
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
                .isInstanceOf(EngineInvalidArgument.class)
                .hasMessageContaining("Cannot cast to " + PlayerView.class.getName());

        assertThatThrownBy(() -> cardView.as(null))
                .isInstanceOf(EngineInvalidArgument.class);
    }

    @Test
    void shouldThrowEngineInvalidArgumentOnNullArgumentsInViewOperations() {
        assertThatThrownBy(() -> cardView.moveTo(null))
                .isInstanceOf(EngineInvalidArgument.class);

        assertThatThrownBy(() -> cardView.attachView(null))
                .isInstanceOf(EngineInvalidArgument.class);

        assertThatThrownBy(() -> cardView.detachView(null))
                .isInstanceOf(EngineInvalidArgument.class);

        assertThatThrownBy(() -> cardView.addAttributeEffect(null))
                .isInstanceOf(EngineInvalidArgument.class);

        assertThatThrownBy(() -> cardView.removeAttributeEffect(null))
                .isInstanceOf(EngineInvalidArgument.class);

        assertThatThrownBy(() -> cardView.value(null))
                .isInstanceOf(EngineInvalidArgument.class);

        assertThatThrownBy(() -> cardView.enumValue("test", null, null))
                .isInstanceOf(EngineInvalidArgument.class);

        assertThatThrownBy(() -> cardView.set(null, "val"))
                .isInstanceOf(EngineInvalidArgument.class);
    }
}
