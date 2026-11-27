package net.vekn.vtes;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.AttributeEffect;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameDirtyTrackingTest {
    private Environment environment;
    private Game game;
    private Entity gameEntity;
    private Entity playerEntity;
    private Entity minionEntity;
    private Entity equipEntity;
    private Entity handCardEntity;

    @BeforeEach
    void setUp() {
        environment = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        gameEntity = EntityUtils.createTestGame();
        playerEntity = EntityUtils.player("Alice", gameEntity.id());
        minionEntity = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.CARD_ID, "201557")
                .attribute(Attributes.REGION, Region.READY.name())
                .attribute(Attributes.OWNER, playerEntity.id().toString())
                .attribute(Attributes.CONTROLLER, playerEntity.id().toString())
                .attribute(Attributes.BLOOD, "5")
                .build();
        equipEntity = EntityUtils.card("101073", Region.IN_PLAY, playerEntity.id());
        handCardEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.CARD_ID, "100845")
                .attribute(Attributes.REGION, Region.HAND.name())
                .attribute(Attributes.INDEX, "0")
                .attribute(Attributes.OWNER, playerEntity.id().toString())
                .attribute(Attributes.CONTROLLER, playerEntity.id().toString())
                .build();

        game = new Game.Builder()
                .environment(environment)
                .id(gameEntity.id())
                .entity(gameEntity)
                .entity(playerEntity)
                .entity(minionEntity)
                .entity(equipEntity)
                .entity(handCardEntity)
                .build();
        game.reconcile();
        game.clearDirty();
    }

    @Test
    void shouldExposeObjectMapperAndClearDirtyBySingleIdOrAll() {
        assertThat(game.objectMapper()).isSameAs(environment.objectMapper());
        assertThat(game.hasDirtyEntities()).isFalse();

        game.markDirty(gameEntity.id());
        game.markDirty(playerEntity.id());
        assertThat(game.hasDirtyEntities()).isTrue();
        assertThat(game.isDirty(gameEntity.id())).isTrue();
        assertThat(game.dirtyEntities()).containsExactlyInAnyOrder(gameEntity.id(), playerEntity.id());

        game.clearDirty(gameEntity.id());
        assertThat(game.isDirty(gameEntity.id())).isFalse();
        assertThat(game.isDirty(playerEntity.id())).isTrue();
        assertThat(game.dirtyEntities()).containsExactly(playerEntity.id());

        game.clearDirty();
        assertThat(game.hasDirtyEntities()).isFalse();
        assertThat(game.dirtyEntities()).isEmpty();
        assertThat(game.dirtyOrigins()).isEmpty();
        assertThat(game.removedOrigins()).isEmpty();
    }

    @Test
    void shouldPropagateDirtyStateToHostOnAttachDetachRemoveAndEffects() {
        View minion = game.getView(minionEntity.id());
        View equip = game.getView(equipEntity.id());

        // Attaching equipment marks host dirty
        minion.attachView(equip);
        assertThat(game.isDirty(minion.id())).isTrue();
        assertThat(game.isDirty(equip.id())).isTrue();
        game.clearDirty();

        // Direct and attached attribute effect changes mark host dirty
        AttributeEffect directEffect = NumericAttributeEffect.delta(Attributes.BLEED_AMOUNT, 1, "+1 bleed");
        minion.addAttributeEffect(directEffect);
        assertThat(game.isDirty(minion.id())).isTrue();
        game.clearDirty();

        minion.removeAttributeEffect(directEffect);
        assertThat(game.isDirty(minion.id())).isTrue();
        game.clearDirty();

        AttributeEffect attachedEffect = NumericAttributeEffect.delta(Attributes.STEALTH, 1, "+1 stealth");
        equip.addAttributeEffect(attachedEffect);
        assertThat(game.isDirty(equip.id())).isTrue();
        assertThat(game.isDirty(minion.id())).isTrue();
        game.clearDirty();

        equip.clearAttributeEffects();
        assertThat(game.isDirty(equip.id())).isTrue();
        assertThat(game.isDirty(minion.id())).isTrue();
        game.clearDirty();

        // Effect level, contest, and region change on attached card mark host dirty
        equip.setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
        assertThat(game.isDirty(minion.id())).isTrue();
        game.clearDirty();

        equip.contest();
        assertThat(game.isDirty(minion.id())).isTrue();
        game.clearDirty();

        equip.moveTo(Region.IN_PLAY);
        assertThat(game.isDirty(minion.id())).isTrue();
        game.clearDirty();

        // Detaching marks host dirty
        minion.detachView(equip);
        assertThat(game.isDirty(minion.id())).isTrue();
        assertThat(game.isDirty(equip.id())).isTrue();
        game.clearDirty();

        // Registering pre-attached entity marks host dirty
        Entity preAttached = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.CARD_ID, "101015")
                .attribute(Attributes.REGION, Region.IN_PLAY.name())
                .attribute(Attributes.OWNER, playerEntity.id().toString())
                .attribute(Attributes.CONTROLLER, playerEntity.id().toString())
                .attribute(Attributes.ATTACHED_TO, minion.id().toString())
                .build();
        game.registerEntity(preAttached);
        assertThat(game.isDirty(preAttached.id())).isTrue();
        assertThat(game.isDirty(minion.id())).isTrue();
        game.clearDirty();

        // Removing an attached entity marks host dirty and records removed origin
        game.removeEntity(preAttached.id());
        assertThat(game.isDirty(minion.id())).isTrue();
        assertThat(game.isDirty(preAttached.id())).isFalse();
        assertThat(game.removedOrigins()).containsEntry(
                preAttached.id(),
                new Game.DirtyOrigin(EntityType.CARD, Region.IN_PLAY, playerEntity.id()));
    }

    @Test
    void shouldCaptureInitialDirtyOriginIgnoreIndexOnlyAndTransientCreations() {
        View handCard = game.getView(handCardEntity.id());
        View libraryCard = game.getView(registerLibraryCard(0));
        game.clearDirty();

        // INDEX-only change does not record DirtyOrigin
        libraryCard.set(Attributes.INDEX, 3);
        assertThat(game.isDirty(libraryCard.id())).isTrue();
        assertThat(game.dirtyOrigins()).doesNotContainKey(libraryCard.id());
        game.clearDirty();

        // Multi-hop region transition retains the initial pre-cycle DirtyOrigin (HAND)
        handCard.moveTo(Region.AS_IS_PLAYED);
        handCard.moveTo(Region.ASH_HEAP);
        assertThat(game.dirtyOrigins()).containsEntry(
                handCard.id(),
                new Game.DirtyOrigin(EntityType.CARD, Region.HAND, playerEntity.id()));

        // Removing after transition in same cycle keeps the initial HAND origin in removedOrigins
        game.removeEntity(handCard.id());
        assertThat(game.dirtyOrigins()).doesNotContainKey(handCard.id());
        assertThat(game.removedOrigins()).containsEntry(
                handCard.id(),
                new Game.DirtyOrigin(EntityType.CARD, Region.HAND, playerEntity.id()));
        game.clearDirty();

        // Entities created AND removed within the same cycle do not produce removedOrigins
        Entity transientEntity = EntityUtils.card("100104", Region.HAND, playerEntity.id());
        game.registerEntity(transientEntity);
        View transientView = game.getView(transientEntity.id());
        transientView.moveTo(Region.AS_IS_PLAYED);
        assertThat(game.dirtyOrigins()).doesNotContainKey(transientEntity.id());

        game.removeEntity(transientEntity.id());
        assertThat(game.removedOrigins()).doesNotContainKey(transientEntity.id());
        assertThat(game.isDirty(transientEntity.id())).isFalse();

        // Null view recordDirtyOrigin is a safe no-op; DirtyOrigin requires non-null type
        game.recordDirtyOrigin(null);
        assertThatThrownBy(() -> new Game.DirtyOrigin(null, Region.READY, playerEntity.id()))
                .isInstanceOf(NullPointerException.class);
    }

    private UUID registerLibraryCard(int index) {
        Entity card = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.CARD_ID, "100104")
                .attribute(Attributes.REGION, Region.LIBRARY.name())
                .attribute(Attributes.INDEX, String.valueOf(index))
                .attribute(Attributes.OWNER, playerEntity.id().toString())
                .attribute(Attributes.CONTROLLER, playerEntity.id().toString())
                .build();
        game.registerEntity(card);
        return card.id();
    }
}
