package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

import org.junit.jupiter.api.Test;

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
        cardMap.put("100435", standard.byId("100435")); // The Coven (Trifle)
        cardMap.put("102180", standard.byId("102180")); // Wider View (Trifle)
        cardMap.put("101896", standard.byId("101896")); // Sudden Reversal (cancel)
        cardMap.put("100247", standard.byId("100247")); // Bravo (non-Trifle archetype)
        cardMap.put("200001", standard.byId("200001")); // Vampire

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
}
