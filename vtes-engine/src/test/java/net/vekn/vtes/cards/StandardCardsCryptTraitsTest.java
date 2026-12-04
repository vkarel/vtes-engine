package net.vekn.vtes.cards;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionKind;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class StandardCardsCryptTraitsTest {

    private static Environment createEnv(Cards cards) {
        return Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .build();
    }

    private static View registerReadyVampire(Game game, UUID ownerId, String cardId) {
        Entity entity = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, ownerId)
                .attribute(Attributes.CONTROLLER, ownerId)
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, Region.READY)
                .build();
        game.registerEntity(entity);
        return game.getView(entity.id());
    }

    @Test
    void shouldPopulateCryptTraitsAndNonUniqueFlagsAndSatisfyCardRequirements() {
        Cards cards = StandardCards.create();
        Environment env = createEnv(cards);
        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .build();
        game.reconcile();

        View appius = registerReadyVampire(game, aliceE.id(), "200124");
        View horde = registerReadyVampire(game, aliceE.id(), "200605");
        View enkidu = registerReadyVampire(game, aliceE.id(), "200424");
        View mariaAdv = registerReadyVampire(game, aliceE.id(), "200923");
        View aabbt = registerReadyVampire(game, aliceE.id(), "200001");
        View alAshrad = registerReadyVampire(game, aliceE.id(), "200036");

        assertThat(CardRequirements.isBlackHand().test(game, appius)).isTrue();
        assertThat(CardRequirements.isSeraph().test(game, appius)).isTrue();
        assertThat(CardRequirements.isInfernal().test(game, appius)).isFalse();
        assertThat(CardRequirements.isRedList().test(game, appius)).isFalse();
        assertThat(CardRequirements.isNonSterile().test(game, appius)).isTrue();
        assertThat(cards.byId("200124").isUnique()).isTrue();

        assertThat(CardRequirements.isInfernal().test(game, horde)).isTrue();
        assertThat(CardRequirements.isBlackHand().test(game, horde)).isFalse();
        assertThat(cards.byId("200605").isUnique()).isFalse();

        assertThat(CardRequirements.isRedList().test(game, enkidu)).isTrue();
        assertThat(enkidu.integerValue(Card.STRENGTH, 1).value()).isEqualTo(3);

        assertThat(CardRequirements.isNonSterile().test(game, mariaAdv)).isFalse();
        assertThat(mariaAdv.integerValue(Card.STRENGTH, 1).value()).isZero();

        assertThat(CardRequirements.isNonSterile().test(game, aabbt)).isTrue();
        assertThat(cards.byId("200001").isUnique()).isFalse();

        // Al-Ashrad only gets +1 bleed when merged; unmerged card stays at default bleed 1
        assertThat(cards.byId("200036").get(Card.BLEED)).isNull();
        assertThat(alAshrad.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // Exercise CardBuilder fluent trait and passive stat methods directly
        Card builtTrue = CardBuilder.create("990901")
                .name("Test Vampire")
                .type("Vampire")
                .stealth(1)
                .intercept(1)
                .blackHand()
                .seraph()
                .infernal()
                .redList()
                .sterile()
                .build();
        assertThat(builtTrue.get(Card.STEALTH)).isEqualTo("1");
        assertThat(builtTrue.get(Card.INTERCEPT)).isEqualTo("1");
        assertThat(builtTrue.get(Card.BLACK_HAND)).isEqualTo("true");
        assertThat(builtTrue.get(Card.SERAPH)).isEqualTo("true");
        assertThat(builtTrue.get(Card.INFERNAL)).isEqualTo("true");
        assertThat(builtTrue.get(Card.RED_LIST)).isEqualTo("true");
        assertThat(builtTrue.get(Card.STERILE)).isEqualTo("true");

        Card builtOverloads = CardBuilder.create("990902")
                .name("Test Vampire Overloads")
                .type("Vampire")
                .withStealth(-1)
                .withIntercept(-1)
                .withBlackHand(false)
                .blackHand(true)
                .withSeraph(true)
                .seraph(false)
                .withInfernal(true)
                .infernal(false)
                .withRedList(true)
                .redList(false)
                .withSterile(true)
                .sterile(false)
                .build();
        assertThat(builtOverloads.get(Card.STEALTH)).isEqualTo("-1");
        assertThat(builtOverloads.get(Card.INTERCEPT)).isEqualTo("-1");
        assertThat(builtOverloads.get(Card.BLACK_HAND)).isEqualTo("true");
        assertThat(builtOverloads.get(Card.SERAPH)).isEqualTo("false");
        assertThat(builtOverloads.get(Card.INFERNAL)).isEqualTo("false");
        assertThat(builtOverloads.get(Card.RED_LIST)).isEqualTo("false");
        assertThat(builtOverloads.get(Card.STERILE)).isEqualTo("false");
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldApplyInherentVampirePassiveStatsInActionViewAndMatchAggregateCounts() throws Exception {
        Cards cards = StandardCards.create();
        Environment env = createEnv(cards);
        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .build();
        game.reconcile();
        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);

        View adrianne = registerReadyVampire(game, alice.id(), "200016");
        View adana = registerReadyVampire(game, alice.id(), "200011");
        View lucian = registerReadyVampire(game, alice.id(), "200871");
        View appius = registerReadyVampire(game, alice.id(), "200124");
        View bela = registerReadyVampire(game, alice.id(), "200186");
        View anatole = registerReadyVampire(game, bob.id(), "200079");
        View muse = registerReadyVampire(game, bob.id(), "201025");

        // Bleed amounts: Adrianne (+1 = 2), Adana (+2 = 3), Lucian (+3 = 4)
        for (Map.Entry<View, Integer> entry : List.of(
                Map.entry(adrianne, 2),
                Map.entry(adana, 3),
                Map.entry(lucian, 4))) {
            ActionView bleed = ActionView.builder(game)
                    .actionDefinitionId(StandardGameActions.BLEED)
                    .actingMinionId(entry.getKey().id())
                    .actingPlayerId(alice.id())
                    .actionKind(ActionKind.BLEED)
                    .directed(true)
                    .baseStealth(0)
                    .argument(Attributes.TARGET_PLAYER, bob.id())
                    .build();
            assertThat(bleed.bleedAmount()).isEqualTo(entry.getValue());
        }

        // Stealth: Appius (+1) on 0-stealth action -> 1, on Hunt -> 2
        ActionView appiusBleed = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(appius.id())
                .actingPlayerId(alice.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .baseStealth(0)
                .argument(Attributes.TARGET_PLAYER, bob.id())
                .build();
        assertThat(appiusBleed.stealth()).isEqualTo(1);

        ActionView appiusHunt = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.HUNT)
                .actingMinionId(appius.id())
                .actingPlayerId(alice.id())
                .actionKind(ActionKind.HUNT)
                .directed(false)
                .baseStealth(1)
                .build();
        assertThat(appiusHunt.stealth()).isEqualTo(2);

        // Stealth: Bela (-1) on 0-stealth action -> -1 (not floored), on Hunt (base 1 + (-1)) -> 0
        ActionView belaBleed = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(bela.id())
                .actingPlayerId(alice.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .baseStealth(0)
                .argument(Attributes.TARGET_PLAYER, bob.id())
                .build();
        assertThat(belaBleed.stealth()).isEqualTo(-1);

        ActionView belaHunt = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.HUNT)
                .actingMinionId(bela.id())
                .actingPlayerId(alice.id())
                .actionKind(ActionKind.HUNT)
                .directed(false)
                .baseStealth(1)
                .build();
        assertThat(belaHunt.stealth()).isZero();

        // Intercept: Anatole (+1) blocking -> 1; Muse (-1) blocking -> 0 (floored), +1 -> 0, +2 -> 1
        ActionView blockTestAction = ActionView.builder(game)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(adrianne.id())
                .actingPlayerId(alice.id())
                .actionKind(ActionKind.BLEED)
                .directed(true)
                .baseStealth(0)
                .argument(Attributes.TARGET_PLAYER, bob.id())
                .build();
        blockTestAction.set(Attributes.BLOCKING_MINION, anatole.id());
        assertThat(blockTestAction.intercept()).isEqualTo(1);

        blockTestAction.set(Attributes.BLOCKING_MINION, muse.id());
        assertThat(blockTestAction.intercept()).isZero();
        blockTestAction.set(Attributes.INTERCEPT, 1);
        assertThat(blockTestAction.intercept()).isZero();
        blockTestAction.set(Attributes.INTERCEPT, 2);
        assertThat(blockTestAction.intercept()).isEqualTo(1);

        // Aggregate counts across all StandardCards vampires
        Field cardsField = cards.getClass().getDeclaredField("cards");
        cardsField.setAccessible(true);
        Map<String, Card> allCards = (Map<String, Card>) cardsField.get(cards);
        List<Card> vampires = allCards.values().stream()
                .filter(Card::isVampire)
                .toList();

        assertThat(vampires).hasSize(1802);
        assertThat(vampires.stream().filter(c -> "true".equals(c.get(Card.BLACK_HAND))).count()).isEqualTo(64);
        assertThat(vampires.stream().filter(c -> "true".equals(c.get(Card.SERAPH))).count()).isEqualTo(10);
        assertThat(vampires.stream().filter(c -> "true".equals(c.get(Card.INFERNAL))).count()).isEqualTo(24);
        assertThat(vampires.stream().filter(c -> "true".equals(c.get(Card.RED_LIST))).count()).isEqualTo(22);
        assertThat(vampires.stream().filter(c -> "true".equals(c.get(Card.STERILE))).count()).isEqualTo(42);
        assertThat(vampires.stream().filter(c -> !c.isUnique()).count()).isEqualTo(5);
        assertThat(vampires.stream().filter(c -> c.get(Card.BLEED) != null).count()).isEqualTo(150);
        assertThat(vampires.stream().filter(c -> c.get(Card.STEALTH) != null).count()).isEqualTo(23);
        assertThat(vampires.stream().filter(c -> c.get(Card.INTERCEPT) != null).count()).isEqualTo(22);
        assertThat(vampires.stream().filter(c -> c.get(Card.STRENGTH) != null).count()).isEqualTo(96);
    }
}
