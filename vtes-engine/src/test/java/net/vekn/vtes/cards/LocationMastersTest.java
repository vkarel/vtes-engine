package net.vekn.vtes.cards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.DeclineBlocks;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit and end-to-end tests for Master Location keyword tagging and Batch 1
 * classic Location Master cards.
 */
class LocationMastersTest {

    private record TwoPlayerFixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            View aliceVamp,
            View bobVamp) {
    }

    private TwoPlayerFixture createFixture(String aliceVampId, String bobVampId) {
        Cards standard = StandardCards.create();
        Map<String, Card> cardMap = new HashMap<>();
        for (String id : List.of(
                "100054", // Anarch Railroad
                "100126", // Backways
                "100594", // Dummy Corporation
                "100620", // Elder Library
                "100629", // Elysian Fields
                "101104", // Life in the City
                "101355", // The Parthenon
                "101536", // The Rack
                "101800", // The Slaughterhouse
                "101968", // Therbold Realty
                "102050", // Twisted Forest
                "102153", // Waste Management Operation
                "102374", // Circulatory System Outlet
                "101980", // Threestar Cab Company
                aliceVampId,
                bobVampId)) {
            cardMap.put(id, standard.byId(id));
        }

        Cards repo = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(repo)
                .gameActionDefinitions(StandardGameActions.create(repo))
                .actionDefinitions(StandardGameActions.actionDefinitions(repo))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(repo))
                .views(Views.instance())
                .build();
        UUID gameId = UUID.randomUUID();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(Entity.builder()
                        .id(gameId)
                        .type(EntityType.GAME)
                        .attribute(Attributes.OWNER, gameId)
                        .attribute(Attributes.CONTROLLER, gameId)
                        .build())
                .build();

        GameView gv = game.view();
        gv.set(Attributes.PHASE, Phase.MASTER);
        gv.set(Attributes.GAME_WINDOW, GameWindow.MASTER_PHASE);

        Entity aE = EntityUtils.player("Alice", UUID.randomUUID());
        Entity bE = EntityUtils.player("Bob", UUID.randomUUID());
        aE.set(Attributes.POOL, "20");
        aE.set(Attributes.MASTER_ACTIONS, "1");
        bE.set(Attributes.POOL, "20");
        bE.set(Attributes.MASTER_ACTIONS, "1");
        game.registerEntity(aE);
        game.registerEntity(bE);

        PlayerView alice = game.getView(aE.id(), PlayerView.class);
        PlayerView bob = game.getView(bE.id(), PlayerView.class);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());

        Entity avE = EntityUtils.card(aliceVampId, Region.READY, alice.id());
        avE.set(Attributes.BLOOD, "4");
        game.registerEntity(avE);

        Entity bvE = EntityUtils.card(bobVampId, Region.READY, bob.id());
        bvE.set(Attributes.BLOOD, "4");
        game.registerEntity(bvE);

        gv.setActivePlayer(alice.id());
        game.reconcile();
        return new TwoPlayerFixture(
                game,
                alice, alice.playerExternalId(),
                bob, bob.playerExternalId(),
                game.getView(avE.id()),
                game.getView(bvE.id()));
    }

    private static View addCardToHand(Game game, PlayerView owner, String cardId, int index) {
        Entity card = EntityUtils.card(cardId, Region.HAND, owner.id());
        card.set(Attributes.INDEX, Integer.toString(index));
        game.registerEntity(card);
        game.reconcile();
        return game.getView(card.id());
    }

    private static View addCardToLibrary(Game game, PlayerView owner, String cardId, int index) {
        Entity card = EntityUtils.card(cardId, Region.LIBRARY, owner.id());
        card.set(Attributes.INDEX, Integer.toString(index));
        game.registerEntity(card);
        game.reconcile();
        return game.getView(card.id());
    }

    private static View addLocationInPlay(Game game, PlayerView owner, String cardId) {
        Entity card = EntityUtils.card(cardId, Region.IN_PLAY, owner.id());
        card.set(Attributes.INDEX, "0");
        game.registerEntity(card);
        game.reconcile();
        return game.getView(card.id());
    }

    private static void drain(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private static void passAllCancel(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            UUID priorityId = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(priorityId));
            drain(game);
        }
    }

    private static void playMasterFromHand(Game game, PlayerView player, UUID extId, View card) {
        String cardId = card.optionalString(Attributes.CARD_ID).orElseThrow();
        game.input().receive(extId, ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player.id())
                .actionId(cardId)
                .subjectId(card.id())
                .providerId(card.id())
                .build());
        drain(game);
        passAllCancel(game);
        drain(game);
    }

    @Test
    void allMasterLocationsHaveLocationKeywordAndHuntingGroundTags() {
        Cards standard = StandardCards.create();
        long locationMasterCount = standard.all().stream()
                .filter(c -> "Master".equals(c.get(Card.TYPE)) && c.isLocation())
                .count();
        assertThat(locationMasterCount).isGreaterThanOrEqualTo(169);

        assertThat(standard.byId("100620").isLocation()).isTrue(); // Elder Library
        assertThat(standard.byId("101355").isLocation()).isTrue(); // The Parthenon
        assertThat(standard.byId("101968").isLocation()).isTrue(); // Therbold Realty
        assertThat(standard.byId("102374").isLocation()).isTrue(); // Circulatory System Outlet
        assertThat(standard.byId("102374").isHuntingGround()).isTrue();
        assertThat(standard.byId("101980").isLocation()).isTrue(); // Threestar Cab Company
        assertThat(standard.byId("101980").isHuntingGround()).isTrue();
    }

    @Test
    void parthenonLocksForExtraMasterPhaseAction() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        f.aliceVamp().set(Attributes.BLOOD, 2);
        View parthenon = addCardToHand(f.game(), f.alice(), "101355", 0);
        View lifeInCity = addCardToHand(f.game(), f.alice(), "101104", 1);
        f.alice().set(Attributes.MASTER_ACTIONS, 2);

        playMasterFromHand(f.game(), f.alice(), f.aliceExtId(), parthenon);
        assertThat(parthenon.isInPlay()).isTrue();
        assertThat(f.alice().pool()).isEqualTo(18);
        assertThat(f.alice().masterActions()).isEqualTo(1);

        // Lock The Parthenon -> +1 master action (1 -> 2)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.PARTHENON_EXTRA_MASTER)
                .subjectId(f.alice().id())
                .providerId(parthenon.id())
                .build());
        drain(f.game());

        assertThat(parthenon.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.alice().masterActions()).isEqualTo(2);
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.PARTHENON_EXTRA_MASTER);

        // Can now play Life in the City using the granted master action
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId("101104")
                .subjectId(lifeInCity.id())
                .build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(f.aliceVamp().id().toString())
                .build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void therboldRealtyReducesLocationCostForControllerUnlessContested() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        addLocationInPlay(f.game(), f.alice(), "101968"); // Therbold Realty
        View parthenon = addCardToHand(f.game(), f.alice(), "101355", 0); // 2-pool location

        // With 2 pool, Alice pays 1 pool (2 - 1 = 1) for The Parthenon instead of 2
        f.alice().set(Attributes.POOL, 2);
        playMasterFromHand(f.game(), f.alice(), f.aliceExtId(), parthenon);
        assertThat(parthenon.isInPlay()).isTrue();
        assertThat(f.alice().pool()).isEqualTo(1);

        // Contested Therbold Realty does NOT reduce cost for Bob
        View bobTherbold = addLocationInPlay(f.game(), f.bob(), "101968");
        bobTherbold.set(Attributes.CONTESTED, true);
        View bobParthenon = addCardToHand(f.game(), f.bob(), "101355", 0);
        f.game().view().setActivePlayer(f.bob().id());
        f.bob().set(Attributes.POOL, 1);
        org.assertj.core.api.Assertions.assertThatThrownBy(() ->
                playMasterFromHand(f.game(), f.bob(), f.bobExtId(), bobParthenon))
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void slaughterhouseBurnsTopTwoCardsOfPreysLibrary() {
        TwoPlayerFixture f = createFixture("200559", "200002"); // 200559 Harbinger of Skulls
        View slaughterhouse = addLocationInPlay(f.game(), f.alice(), "101800");
        View top1 = addCardToLibrary(f.game(), f.bob(), "101104", 0);
        View top2 = addCardToLibrary(f.game(), f.bob(), "101355", 1);
        View third = addCardToLibrary(f.game(), f.bob(), "100594", 2);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.SLAUGHTERHOUSE_BURN_LIBRARY)
                .subjectId(f.alice().id())
                .providerId(slaughterhouse.id())
                .build());
        drain(f.game());

        assertThat(slaughterhouse.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(top1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(top2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(third.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.LIBRARY);
        assertThat(f.bob().library()).containsExactly((CardView) third);
    }

    @Test
    void wasteManagementOperationMovesAshHeapCardToBottomOfLibrary() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View wmo = addLocationInPlay(f.game(), f.alice(), "102153");
        View topLib = addCardToLibrary(f.game(), f.alice(), "101104", 0);

        Entity ashEntity = EntityUtils.card("101355", Region.ASH_HEAP, f.alice().id());
        ashEntity.set(Attributes.INDEX, "0");
        f.game().registerEntity(ashEntity);
        f.game().reconcile();
        View ashCard = f.game().getView(ashEntity.id());

        f.game().view().setPhase(Phase.DISCARD);
        drain(f.game());
        f.game().view().setWindow(GameWindow.DISCARD_PHASE);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.WASTE_MANAGEMENT_RETURN)
                .subjectId(f.alice().id())
                .providerId(wmo.id())
                .build());
        drain(f.game());

        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(ashCard.id().toString())
                .build());
        drain(f.game());

        assertThat(wmo.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ashCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.LIBRARY);
        assertThat(f.alice().ashHeap()).isEmpty();
        assertThat(f.alice().library()).containsExactly((CardView) topLib, (CardView) ashCard);
    }

    @Test
    void dummyCorporationBurnsToReduceBleedByTwo() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        View dummyCorp = addLocationInPlay(f.game(), f.bob(), "100594");
        f.aliceVamp().set(Attributes.BLEED_AMOUNT, 3);

        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        // Alice bleeds Bob with 3 bleed
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(f.aliceVamp().id())
                .build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Alice passes impulse -> Bob gets impulse and burns Dummy Corporation (-2 bleed)
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .build());
        drain(f.game());

        assertThat(f.bob().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.DUMMY_CORPORATION_REDUCE_BLEED);

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.bob().id())
                .actionId(StandardGameActions.DUMMY_CORPORATION_REDUCE_BLEED)
                .subjectId(f.bob().id())
                .providerId(dummyCorp.id())
                .build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(dummyCorp.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        ActionView action = f.game().view().currentAction().orElseThrow();
        assertThat(action.bleedAmount()).isEqualTo(1);
    }

    @Test
    void stealthLocationsGrantPlusOneStealthToMatchingVampires() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        f.aliceVamp().set(Attributes.SECT, Sect.ANARCH);
        View railroad = addLocationInPlay(f.game(), f.alice(), "100054");
        addLocationInPlay(f.game(), f.alice(), "100126"); // Backways
        addLocationInPlay(f.game(), f.alice(), "100629"); // Elysian Fields
        addLocationInPlay(f.game(), f.alice(), "102050"); // Twisted Forest

        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        // Alice bleeds Bob and Bob blocks
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(f.aliceVamp().id())
                .build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), DeclareBlock.builder()
                .gameId(f.game().id())
                .playerId(f.bob().id())
                .minionId(f.bobVamp().id())
                .build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.bob().id())
                .build());
        drain(f.game());

        // Alice's Anarch vampire can use Anarch Railroad, but not Gangrel/Lasombra/Gangrel antitribu locations
        assertThat(f.aliceVamp().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.ANARCH_RAILROAD_STEALTH)
                .doesNotContain(
                        StandardGameActions.BACKWAYS_STEALTH,
                        StandardGameActions.ELYSIAN_FIELDS_STEALTH,
                        StandardGameActions.TWISTED_FOREST_STEALTH);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.ANARCH_RAILROAD_STEALTH)
                .subjectId(f.aliceVamp().id())
                .providerId(railroad.id())
                .build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());
        assertThat(railroad.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(f.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
    }

    @Test
    void rackChoosesVampireGrantsTwoBloodInUnlockAndCanBeStolen() {
        TwoPlayerFixture f = createFixture("200001", "200002");
        f.aliceVamp().set(Attributes.BLOOD, 1);
        View rack = addCardToHand(f.game(), f.alice(), "101536", 0);

        // Play The Rack and choose aliceVamp
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId("101536")
                .subjectId(rack.id())
                .build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(f.aliceVamp().id().toString())
                .build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(rack.isInPlay()).isTrue();
        assertThat(rack.optionalId(Attributes.TARGET_MINION)).contains(f.aliceVamp().id());

        // Unlock phase -> gain 2 blood once (1 -> 3)
        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .actionId(StandardGameActions.RACK_GAIN_BLOOD)
                .subjectId(f.alice().id())
                .providerId(rack.id())
                .build());
        drain(f.game());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.RACK_GAIN_BLOOD);

        // Bob's turn -> Bob's vampire steals The Rack as a directed action
        f.game().view().setActivePlayer(f.bob().id());
        f.game().view().setPhase(Phase.MINION);
        drain(f.game());

        assertThat(f.bobVamp().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.RACK_STEAL);

        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id())
                .playerId(f.bob().id())
                .actionId(StandardGameActions.RACK_STEAL)
                .subjectId(f.bobVamp().id())
                .providerId(rack.id())
                .build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Bob passes impulse, Alice declines blocks -> Bob & Alice pass impulse -> action resolves
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.bob().id())
                .build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), DeclineBlocks.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .build());
        drain(f.game());
        f.game().input().receive(f.bobExtId(), PassActionImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.bob().id())
                .build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), PassActionImpulse.builder()
                .gameId(f.game().id())
                .playerId(f.alice().id())
                .build());
        drain(f.game());

        assertThat(rack.controllerId()).isEqualTo(f.bob().id());
        assertThat(rack.optionalId(Attributes.TARGET_MINION)).contains(f.bobVamp().id());
    }
}
