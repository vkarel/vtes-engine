package net.vekn.vtes.views;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.utils.UuidCsv;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CorePrimitivesTest {

    @Test
    void shouldSerializeAndParseUuidListsAndIntMapsSafely() {
        UUID id1 = UUID.randomUUID();
        UUID id2 = UUID.randomUUID();

        assertThat(UuidCsv.parseList(null)).isEmpty();
        assertThat(UuidCsv.parseList(" , not-a-uuid , " + id1 + " , " + id2)).containsExactly(id1, id2);
        assertThat(UuidCsv.encode(List.of(id1, id2))).isEqualTo(id1 + "," + id2);
        assertThat(UuidCsv.encodeOrNull(List.of())).isNull();
        assertThat(UuidCsv.contains(id1 + "," + id2, id2)).isTrue();
        assertThat(UuidCsv.contains(id1.toString(), id2)).isFalse();

        String appended = UuidCsv.appendUnique(id1.toString(), id1);
        assertThat(UuidCsv.parseList(appended)).containsExactly(id1);
        appended = UuidCsv.appendUnique(appended, id2);
        assertThat(UuidCsv.parseList(appended)).containsExactly(id1, id2);
        assertThat(UuidCsv.remove(appended, id1)).isEqualTo(id2.toString());
        assertThat(UuidCsv.remove(id2.toString(), id2)).isNull();

        assertThat(UuidCsv.parseOptional("bad")).isEmpty();
        assertThat(UuidCsv.parseOptional(id1.toString())).contains(id1);
        assertThat(UuidCsv.parseStringList(" a , , b ")).containsExactly("a", "b");

        Map<String, Integer> parsed = UuidCsv.parseIntMap("a=2, bad, =1, b=notanint, c=-3");
        assertThat(parsed).containsExactly(Map.entry("a", 2), Map.entry("c", -3));
        assertThat(UuidCsv.encodeIntMap(parsed)).isEqualTo("a=2,c=-3");
        assertThat(UuidCsv.encodeIntMap(Map.of())).isNull();
    }

    @Test
    void shouldExposeTypedViewGameAndGameViewPrimitives() {
        Card baseCard = CardBuilder.create("base-1").name("Base").type("Vampire").capacity(5).build();
        Card advCard = CardBuilder.create("adv-1").name("Adv").type("Vampire").capacity(6).build();
        Card equipCard = CardBuilder.create("eq-1").name("Equip").type("Equipment").build();
        var cards = new CardsRepository(Map.of(
                baseCard.id(), baseCard,
                advCard.id(), advCard,
                equipCard.id(), equipCard));
        Environment env = Environment.builder().cards(cards).views(Views.instance()).build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity alice = EntityUtils.player("Alice", gameId);
        Entity bob = EntityUtils.player("Bob", gameId);
        Entity carol = EntityUtils.player("Carol", gameId);
        Entity vampEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.CARD_ID, advCard.id())
                .attribute(Attributes.MERGED_CARD_ID, baseCard.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 0)
                .build();
        Entity equipEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, alice.id())
                .attribute(Attributes.CONTROLLER, alice.id())
                .attribute(Attributes.CARD_ID, equipCard.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.ATTACHED_TO, vampEntity.id())
                .attribute(Attributes.INDEX, 1)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(alice)
                .entity(bob)
                .entity(carol)
                .entity(vampEntity)
                .entity(equipEntity)
                .build();
        game.reconcile();
        game.view().set(Attributes.ACTIVE_PLAYER, alice.id());
        game.view().player(alice.id()).set(Attributes.PREY, bob.id());
        game.view().player(bob.id()).set(Attributes.PREY, carol.id());
        game.view().player(carol.id()).set(Attributes.PREY, alice.id());
        game.view().player(bob.id()).set(Attributes.OUSTED, true);

        // O(1) Game lookups & activeInPlayViews
        assertThat(game.optionalView(null)).isEmpty();
        assertThat(game.optionalView(UUID.randomUUID())).isEmpty();
        assertThat(game.optionalView(vampEntity.id())).isPresent();
        assertThat(game.optionalView(vampEntity.id(), CardView.class)).isPresent();
        assertThat(game.optionalView(vampEntity.id(), PlayerView.class)).isEmpty();
        assertThat(game.activeInPlayViewsWithCardId(equipCard.id())).extracting(View::id)
                .containsExactly(equipEntity.id());

        // View structural, lifecycle, and collection helpers
        View vamp = game.getView(vampEntity.id());
        assertThat(vamp.isActiveInPlay()).isTrue();
        assertThat(vamp.isActiveUnlocked()).isTrue();
        assertThat(vamp.isActiveUnlockedControlledBy(alice.id())).isTrue();
        assertThat(vamp.isActiveControlledBy(bob.id())).isFalse();
        assertThat(vamp.isInReadyRegion()).isTrue();
        assertThat(vamp.isInTorpor()).isFalse();
        assertThat(vamp.optionalRegion()).contains(Region.READY);
        assertThat(vamp.optionalCardId()).contains(advCard.id());
        assertThat(vamp.hasCardId(advCard.id())).isTrue();
        assertThat(vamp.optionalControllerId()).contains(alice.id());
        assertThat(vamp.capacity()).isEqualTo(6);
        assertThat(vamp.effectiveCards()).extracting(Card::id).containsExactly(advCard.id(), baseCard.id());
        assertThat(vamp.activeAttachedViews()).extracting(View::id).containsExactly(equipEntity.id());
        assertThat(vamp.hasActiveAttachedCard(equipCard.id())).isTrue();

        vamp.lock();
        assertThat(vamp.isActiveUnlocked()).isFalse();
        vamp.unlock();
        assertThat(vamp.isActiveUnlocked()).isTrue();

        UUID markerId = UUID.randomUUID();
        vamp.addUuidToList("testUuidList", markerId);
        vamp.addUuidToList("testUuidList", markerId);
        assertThat(vamp.uuidList("testUuidList")).containsExactly(markerId);
        vamp.setUuidList("testUuidList", List.of());
        assertThat(vamp.uuidList("testUuidList")).isEmpty();

        assertThat(vamp.incrementIntMap("testIntMap", "k", 2)).isEqualTo(2);
        assertThat(vamp.incrementIntMap("testIntMap", "k", -2)).isZero();
        assertThat(vamp.intMap("testIntMap")).isEmpty();

        // GameView clockwise seating & impulse opportunity
        assertThat(game.view().activePlayersClockwiseFrom(alice.id()))
                .containsExactly(alice.id(), carol.id());
        assertThat(game.view().hasPlayerImpulseOpportunity(alice.id())).isTrue();
        assertThat(game.view().hasPlayerImpulseOpportunity(carol.id())).isFalse();
    }
}
