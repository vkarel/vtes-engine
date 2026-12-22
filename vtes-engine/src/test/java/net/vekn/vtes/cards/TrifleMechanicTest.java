package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TrifleMechanicTest {

    private static final List<String> ALL_MASTER_TRIFLE_IDS = List.of(
            "100009", // Abombwe
            "100025", // Agent of Power
            "100120", // Aye
            "100196", // Blood Buff
            "100275", // Cadet
            "100425", // Corporal Reservoir
            "100435", // The Coven
            "100442", // Creep Show
            "100482", // Curmudgeon
            "100485", // Dabbler
            "100535", // Development
            "100662", // Esgrima
            "100691", // Failsafe
            "100728", // Filchware's Pawn Shop
            "100798", // Galaric's Legacy
            "100880", // Hand Contract
            "100884", // Haqim's Law: Judgment
            "101000", // Into the Fire
            "101104", // Life in the City
            "101149", // Maleficia
            "101295", // Nod
            "101331", // Orun
            "101336", // Out of the Frying Pan
            "101487", // Priority Contract
            "101564", // Rebel
            "101647", // Rogue
            "101719", // Sense Vibrations
            "101749", // Shakar: the Hunt
            "101884", // Striga
            "101890", // Subdued by the Blood
            "102005", // Traditionalist
            "102052", // Two Wrongs
            "102113", // Vessel
            "102121", // Villein
            "102151", // Wash
            "102180", // Wider View
            "102241", // Mithraic Cultist
            "102289"  // Family Gathering
    );

    private record TwoPlayerFixture(
            Game game,
            PlayerView alice,
            UUID aliceExtId,
            PlayerView bob,
            UUID bobExtId,
            View aliceVamp) {
    }

    private TwoPlayerFixture createFixture() {
        Cards standard = StandardCards.create();
        java.util.Map<String, Card> cardMap = new java.util.HashMap<>();
        cardMap.put("100199", standard.byId("100199")); // Blood Doll
        cardMap.put("100435", standard.byId("100435")); // The Coven (Trifle)
        cardMap.put("100691", standard.byId("100691")); // Failsafe (Trifle)
        cardMap.put("100798", standard.byId("100798")); // Galaric's Legacy (Trifle)
        cardMap.put("101104", standard.byId("101104")); // Life in the City (Trifle)
        cardMap.put("101217", standard.byId("101217")); // Minion Tap
        cardMap.put("101896", standard.byId("101896")); // Sudden Reversal (cancel)
        cardMap.put("100247", standard.byId("100247")); // Bravo (non-Trifle archetype)
        cardMap.put("102113", standard.byId("102113")); // Vessel (Trifle)
        cardMap.put("102121", standard.byId("102121")); // Villein (Trifle)
        cardMap.put("102151", standard.byId("102151")); // Wash (Trifle)
        cardMap.put("102180", standard.byId("102180")); // Wider View (Trifle)
        cardMap.put("200001", standard.byId("200001")); // Vampire (cap 4)
        cardMap.put("200002", standard.byId("200002")); // Vampire 2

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

        Entity avE = EntityUtils.card("200001", Region.READY, alice.id());
        avE.set(Attributes.BLOOD, "3");
        game.registerEntity(avE);

        gv.setActivePlayer(alice.id());
        game.reconcile();
        return new TwoPlayerFixture(game, alice, alice.playerExternalId(), bob, bob.playerExternalId(),
                game.getView(avE.id()));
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

    @Test
    void allThirtyEightMasterTrifleCardsHaveTrifleFlag() {
        Cards standard = StandardCards.create();
        for (String id : ALL_MASTER_TRIFLE_IDS) {
            Card card = standard.byId(id);
            assertThat(card.isTrifle()).as("Card %s (%s) isTrifle", card.name(), id).isTrue();
        }
        assertThat(standard.byId("100247").isTrifle()).isFalse();
        assertThat(standard.byId("102207").isTrifle()).isFalse();
    }

    @Test
    void firstTrifleGrantsExtraMasterActionOncePerTurnAndResetsNextTurn() {
        TwoPlayerFixture f = createFixture();
        Entity trifle1 = EntityUtils.card("100435", Region.HAND, f.alice().id());
        trifle1.set(Attributes.INDEX, "0");
        Entity trifle2 = EntityUtils.card("102180", Region.HAND, f.alice().id());
        trifle2.set(Attributes.INDEX, "1");
        Entity nonTrifle = EntityUtils.card("100247", Region.HAND, f.alice().id());
        nonTrifle.set(Attributes.INDEX, "2");
        f.game().registerEntity(trifle1);
        f.game().registerEntity(trifle2);
        f.game().registerEntity(nonTrifle);
        f.alice().reconcile();

        // 1. First Trifle -> grants +1 master action (1 - 1 + 1 = 1)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("100435").subjectId(trifle1.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.alice().masterActions()).isEqualTo(1);
        assertThat(f.alice().optionalBoolean(Attributes.TRIFLE_USED_THIS_TURN, false)).isTrue();

        // 2. Second Trifle in the same turn -> does NOT grant another master action (1 - 1 = 0)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("102180").subjectId(trifle2.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.alice().masterActions()).isEqualTo(0);

        // 3. End Master phase -> masterActions refilled and TRIFLE_USED_THIS_TURN cleared
        f.game().queue().push(Events.switchPhase(Phase.MINION));
        drain(f.game());
        assertThat(f.alice().masterActions()).isEqualTo(1);
        assertThat(f.alice().optionalBoolean(Attributes.TRIFLE_USED_THIS_TURN, false)).isFalse();
    }

    @Test
    void cancelledTrifleDoesNotGrantExtraMasterAction() {
        TwoPlayerFixture f = createFixture();
        Entity trifle = EntityUtils.card("100435", Region.HAND, f.alice().id());
        trifle.set(Attributes.INDEX, "0");
        Entity sudden = EntityUtils.card("101896", Region.HAND, f.bob().id());
        sudden.set(Attributes.INDEX, "0");
        f.game().registerEntity(trifle);
        f.game().registerEntity(sudden);
        f.alice().reconcile();
        f.bob().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("100435").subjectId(trifle.id()).build());
        drain(f.game());

        // Pass cancel priority from Alice to Bob, then Bob cancels with Sudden Reversal
        if (!f.bob().id().equals(f.game().view().priorityPlayerId().orElse(null))) {
            f.game().queue().push(Events.passCancelPriority(f.alice().id()));
            drain(f.game());
        }
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId("101896").subjectId(sudden.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.alice().masterActions()).isEqualTo(0);
        assertThat(f.alice().optionalBoolean(Attributes.TRIFLE_USED_THIS_TURN, false)).isFalse();
    }

    @Test
    void lifeInTheCityAddsOneBloodToReadyVampire() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.BLOOD, 1);
        Entity card = EntityUtils.card(StandardGameActions.CARD_LIFE_IN_THE_CITY, Region.HAND, f.alice().id());
        card.set(Attributes.INDEX, "0");
        f.game().registerEntity(card);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_LIFE_IN_THE_CITY).subjectId(card.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(f.alice().masterActions()).isEqualTo(1);
    }

    @Test
    void failsafeBurnsForFourPoolOnlyWhenBelowThreePool() {
        TwoPlayerFixture f = createFixture();
        Entity card = EntityUtils.card(StandardGameActions.CARD_FAILSAFE, Region.HAND, f.alice().id());
        card.set(Attributes.INDEX, "0");
        f.game().registerEntity(card);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_FAILSAFE).subjectId(card.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Pool is 20 -> Failsafe burn action is NOT usable
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.FAILSAFE_BURN_FOR_POOL);

        // Drop pool to 2 (< 3) -> Failsafe burn action becomes usable and grants +4 pool (2 -> 6)
        f.alice().set(Attributes.POOL, 2);
        assertThat(f.alice().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.FAILSAFE_BURN_FOR_POOL);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.FAILSAFE_BURN_FOR_POOL)
                .subjectId(f.alice().id()).providerId(card.id()).build());
        drain(f.game());

        assertThat(f.alice().pool()).isEqualTo(6);
        assertThat(f.alice().masterActions()).isEqualTo(0);
        assertThat(f.game().getView(card.id()).region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void galaricsLegacyMakesNonTitledVampireAnarch() {
        TwoPlayerFixture f = createFixture();
        Entity card = EntityUtils.card(StandardGameActions.CARD_GALARICS_LEGACY, Region.HAND, f.alice().id());
        card.set(Attributes.INDEX, "0");
        f.game().registerEntity(card);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_GALARICS_LEGACY).subjectId(card.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.aliceVamp().enumValue(Attributes.SECT, net.vekn.vtes.enums.Sect.class, null).value())
                .isEqualTo(net.vekn.vtes.enums.Sect.ANARCH);
    }

    @Test
    void theCovenAddsTwoBloodAndTransfersToPredatorInDiscard() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.BLOOD, 1);
        Entity coven = EntityUtils.card(StandardGameActions.CARD_THE_COVEN, Region.HAND, f.alice().id());
        coven.set(Attributes.INDEX, "0");
        f.game().registerEntity(coven);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_THE_COVEN).subjectId(coven.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.THE_COVEN_ADD_BLOOD)
                .subjectId(f.alice().id()).providerId(coven.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        drain(f.game());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(f.game().getView(coven.id()).optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // [LSJ 20100723]: Entering Discard phase keeps control with Alice; ending Discard phase transfers to predator (Bob)
        f.game().queue().push(Events.switchPhase(Phase.DISCARD));
        drain(f.game());
        assertThat(f.game().getView(coven.id()).controllerId()).isEqualTo(f.alice().id());

        f.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drain(f.game());
        assertThat(f.game().getView(coven.id()).controllerId()).isEqualTo(f.bob().id());
    }

    @Test
    void vesselBurnsBloodDollAndMovesBloodAndPoolInUnlock() {
        TwoPlayerFixture f = createFixture();
        Entity doll = EntityUtils.card(StandardGameActions.CARD_BLOOD_DOLL, Region.IN_PLAY, f.alice().id());
        f.game().registerEntity(doll);
        f.aliceVamp().attachView(f.game().getView(doll.id()));

        Entity vessel = EntityUtils.card(StandardGameActions.CARD_VESSEL, Region.HAND, f.alice().id());
        vessel.set(Attributes.INDEX, "0");
        f.game().registerEntity(vessel);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_VESSEL).subjectId(vessel.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(doll.id().toString()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Paid 1 pool (20 -> 19), burned Blood Doll, Trifle refunded master action
        assertThat(f.alice().pool()).isEqualTo(19);
        assertThat(f.game().getView(doll.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.alice().masterActions()).isEqualTo(1);

        // Next turn UNLOCK phase -> move 1 blood from vampire to pool (3 -> 2, pool 19 -> 20)
        f.game().view().setPhase(Phase.UNLOCK);
        drain(f.game());
        f.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        assertThat(f.aliceVamp().usableGameActions()).extracting(d -> d.id())
                .contains(StandardGameActions.VESSEL_BLOOD_TO_POOL, StandardGameActions.VESSEL_POOL_TO_BLOOD);

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.VESSEL_BLOOD_TO_POOL)
                .subjectId(f.aliceVamp().id()).providerId(vessel.id()).build());
        drain(f.game());

        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(f.alice().pool()).isEqualTo(20);
        // Once per unlock phase
        assertThat(f.aliceVamp().usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.VESSEL_BLOOD_TO_POOL, StandardGameActions.VESSEL_POOL_TO_BLOOD);
    }

    @Test
    void villeinMovesTwoToFiveBloodAndSurchargesExtraVilleinAndMinionTap() {
        TwoPlayerFixture f = createFixture();
        f.aliceVamp().set(Attributes.BLOOD, 6);
        f.aliceVamp().set(Attributes.CAPACITY, 6);

        Entity v1 = EntityUtils.card(StandardGameActions.CARD_VILLEIN, Region.HAND, f.alice().id());
        v1.set(Attributes.INDEX, "0");
        Entity v2 = EntityUtils.card(StandardGameActions.CARD_VILLEIN, Region.HAND, f.alice().id());
        v2.set(Attributes.INDEX, "1");
        Entity mt = EntityUtils.card("101217", Region.HAND, f.alice().id());
        mt.set(Attributes.INDEX, "2");
        f.game().registerEntity(v1);
        f.game().registerEntity(v2);
        f.game().registerEntity(mt);
        f.alice().reconcile();

        // First Villein: move 3 blood -> pool 20 -> 23, blood 6 -> 3
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_VILLEIN).subjectId(v1.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.AMOUNT).value("3").build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.alice().pool()).isEqualTo(23);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Second Villein on same vampire costs +1 pool and moves 2 blood -> net pool 23 - 1 + 2 = 24, blood 3 -> 1
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_VILLEIN).subjectId(v2.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.AMOUNT).value("2").build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.alice().pool()).isEqualTo(24);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // Minion Tap costs +2 pool (2 Villeins in play) and moves 1 blood -> net pool 24 - 2 + 1 = 23
        f.alice().set(Attributes.MASTER_ACTIONS, 1);
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId("101217").subjectId(mt.id()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(f.aliceVamp().id().toString()).build());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.AMOUNT).value("1").build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        assertThat(f.alice().pool()).isEqualTo(23);
        assertThat(f.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
    }

    @Test
    void washCancelsPredatorOrPreyMasterAndRefundsMasterAction() {
        TwoPlayerFixture f = createFixture();
        Entity coven = EntityUtils.card(StandardGameActions.CARD_THE_COVEN, Region.HAND, f.alice().id());
        coven.set(Attributes.INDEX, "0");
        Entity wash = EntityUtils.card(StandardGameActions.CARD_WASH, Region.HAND, f.bob().id());
        wash.set(Attributes.INDEX, "0");
        f.game().registerEntity(coven);
        f.game().registerEntity(wash);
        f.alice().reconcile();
        f.bob().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_THE_COVEN).subjectId(coven.id()).build());
        drain(f.game());

        if (!f.bob().id().equals(f.game().view().priorityPlayerId().orElse(null))) {
            f.game().queue().push(Events.passCancelPriority(f.alice().id()));
            drain(f.game());
        }
        f.game().input().receive(f.bobExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.bob().id())
                .actionId(StandardGameActions.CARD_WASH).subjectId(wash.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Coven was cancelled & discarded, and Alice got +1 master phase action immediately (0 -> 1)
        assertThat(f.game().getView(coven.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(f.alice().masterActions()).isEqualTo(1);
    }

    @Test
    void widerViewCyclesCryptForOneTransferAndBurnsForTwoPoolForFourTransfers() {
        TwoPlayerFixture f = createFixture();
        Entity wider = EntityUtils.card(StandardGameActions.CARD_WIDER_VIEW, Region.HAND, f.alice().id());
        wider.set(Attributes.INDEX, "0");
        Entity unc = EntityUtils.card("200001", Region.UNCONTROLLED, f.alice().id());
        unc.set(Attributes.INDEX, "0");
        Entity cryptCard = EntityUtils.card("200002", Region.CRYPT, f.alice().id());
        cryptCard.set(Attributes.INDEX, "0");
        f.game().registerEntity(wider);
        f.game().registerEntity(unc);
        f.game().registerEntity(cryptCard);
        f.alice().reconcile();

        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.CARD_WIDER_VIEW).subjectId(wider.id()).build());
        drain(f.game());
        passAllCancel(f.game());
        drain(f.game());

        // Enter Influence phase with 5 transfers
        f.game().view().setPhase(Phase.INFLUENCE);
        drain(f.game());
        f.game().view().setWindow(GameWindow.INFLUENCE_PHASE);
        f.alice().set(Attributes.TRANSFERS, 5);

        // 1. Cycle crypt for 1 transfer -> draws cryptCard to UNCONTROLLED and opens mandatory remove prompt
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.WIDER_VIEW_CYCLE_CRYPT)
                .subjectId(f.alice().id()).providerId(wider.id()).build());
        drain(f.game());
        f.game().input().receive(f.aliceExtId(), ProvideGameActionArgument.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .argumentName(Attributes.TARGET_CARD).value(unc.id().toString()).build());
        drain(f.game());

        assertThat(f.alice().transfers()).isEqualTo(4);
        assertThat(f.game().getView(unc.id()).region()).isEqualTo(Region.REMOVED);
        assertThat(f.game().getView(cryptCard.id()).region()).isEqualTo(Region.UNCONTROLLED);

        // 2. Burn Wider View for 4 transfers -> +2 pool (19 -> 21)
        f.game().input().receive(f.aliceExtId(), ChooseGameAction.builder()
                .gameId(f.game().id()).playerId(f.alice().id())
                .actionId(StandardGameActions.WIDER_VIEW_BURN_FOR_POOL)
                .subjectId(f.alice().id()).providerId(wider.id()).build());
        drain(f.game());

        assertThat(f.alice().transfers()).isEqualTo(0);
        assertThat(f.alice().pool()).isEqualTo(21);
        assertThat(f.game().getView(wider.id()).region()).isEqualTo(Region.ASH_HEAP);
    }
}
