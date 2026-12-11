package net.vekn.vtes;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameMode;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.View;
import net.vekn.vtes.views.Views;

/**
 * Unit tests for unique permanent contesting (normal out-of-play contesting,
 * 2-player variant in-play vampire contesting, mandatory unlock-phase pay/yield
 * actions, and title-contest interaction).
 */
class PermanentContestingTest {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView charles,
            UUID charlesExt) {
    }

    private Table createTable(GameMode mode) {
        Map<String, Card> cardMap = new HashMap<>();
        StandardCards.create().all().forEach(c -> cardMap.put(c.id(), c));

        cardMap.put("test:unique-loc", CardBuilder.create("test:unique-loc")
                .name("Test Unique Location")
                .type("Master")
                .unique()
                .build());

        cardMap.put("test:ny-prince", CardBuilder.create("test:ny-prince")
                .name("Test NY Prince")
                .type("Vampire")
                .clan("Ventrue")
                .capacity(7)
                .group(4)
                .sect(Sect.CAMARILLA)
                .title(Title.PRINCE)
                .city("New York")
                .build());

        CardsRepository cards = new CardsRepository(cardMap);
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .triggerDefinitions(StandardTriggers.create(cards))
                .build();

        UUID gameId = UUID.randomUUID();
        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID charlesExt = UUID.randomUUID();

        Entity gameE = EntityUtils.createTestGame(gameId);
        gameE.set(Attributes.GAME_MODE, mode.name());
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity charlesE = EntityUtils.player("Charles", gameId, charlesExt);

        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        charlesE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        charlesE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.MASTER_ACTIONS, "1");
        bobE.set(Attributes.MASTER_ACTIONS, "1");
        charlesE.set(Attributes.MASTER_ACTIONS, "1");

        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, charlesE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        bobE.set(Attributes.PREY, charlesE.id().toString());
        charlesE.set(Attributes.PREDATOR, bobE.id().toString());
        charlesE.set(Attributes.PREY, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .build();
        game.reconcile();
        game.view().setActivePlayer(aliceE.id());
        game.view().setPhase(Phase.MINION);
        game.view().setWindow(GameWindow.MINION_PHASE_ACTION);

        return new Table(
                env, game,
                game.getView(aliceE.id(), PlayerView.class), aliceExt,
                game.getView(bobE.id(), PlayerView.class), bobExt,
                game.getView(charlesE.id(), PlayerView.class), charlesExt);
    }

    private MinionView addVampire(Table t, PlayerView owner, String cardId, int blood, Region region) {
        Entity e = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.BLOOD, Integer.toString(blood))
                .build();
        t.game().registerEntity(e);
        owner.reconcile();
        return t.game().getView(e.id(), MinionView.class);
    }

    private View addPermanent(Table t, PlayerView owner, String cardId, Region region) {
        Entity e = Entity.builder()
                .id(UUID.randomUUID())
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, owner.id())
                .attribute(Attributes.CONTROLLER, owner.id())
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.INDEX, "0")
                .build();
        t.game().registerEntity(e);
        owner.reconcile();
        return t.game().getView(e.id());
    }

    private UUID extIdFor(Table t, UUID playerId) {
        if (playerId.equals(t.alice().id())) {
            return t.aliceExt();
        }
        if (playerId.equals(t.bob().id())) {
            return t.bobExt();
        }
        return t.charlesExt();
    }

    private void drainEvents(Game game) {
        while (game.handleEvent()) {
            // drain
        }
    }

    private void passAllCancelPriority(Game game) {
        while (game.view().currentWindow() == GameWindow.CANCEL_WINDOW
                && game.view().priorityPlayerId().isPresent()) {
            UUID prio = game.view().priorityPlayerId().orElseThrow();
            game.queue().push(Events.passCancelPriority(prio));
            drainEvents(game);
        }
    }

    private void send(Table t, PlayerView player, InboundGameMessage msg) {
        t.game().input().receive(extIdFor(t, player.id()), msg);
        drainEvents(t.game());
        passAllCancelPriority(t.game());
    }

    @Test
    void normalUniquePermanentContestIsOutOfPlayRequiresUnlockPoolOrYieldAndReturnsOnLastPlayerUnlock() {
        Table t = createTable(GameMode.NORMAL);
        View loc1 = addPermanent(t, t.alice(), "test:unique-loc", Region.IN_PLAY);
        View loc2 = addPermanent(t, t.bob(), "test:unique-loc", Region.IN_PLAY);

        assertThat(t.game().checkContest(loc2)).isTrue();
        assertThat(loc1.isInPlay()).isFalse();
        assertThat(loc1.isContested()).isTrue();
        assertThat(loc1.region()).isEqualTo(Region.CONTESTED);
        assertThat(loc2.isInPlay()).isFalse();
        assertThat(loc2.isContested()).isTrue();
        assertThat(loc2.region()).isEqualTo(Region.CONTESTED);

        // On Bob's unlock phase: mandatory contest blocks ending phase and exposes Pay/Yield
        t.game().view().setActivePlayer(t.bob().id());
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drainEvents(t.game());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        assertThat(loc2.usableGameActions())
                .extracting(a -> a.id())
                .contains(StandardGameActions.PAY_PERMANENT_CONTEST, StandardGameActions.YIELD_PERMANENT_CONTEST);

        ClientGameUpdate bobUpdate = ClientStateSerializer.create().project(t.game(), t.bob().id());
        assertThat(bobUpdate.entities().stream()
                .filter(e -> e.id().equals(loc2.id()))
                .findFirst())
                .isPresent()
                .get()
                .satisfies(e -> assertThat(e.usableGameActions())
                        .extracting(a -> a.actionId())
                        .contains(StandardGameActions.PAY_PERMANENT_CONTEST,
                                StandardGameActions.YIELD_PERMANENT_CONTEST));

        // Bob pays 1 pool -> stays contested, canEndCurrentPhase becomes true
        send(t, t.bob(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .subjectId(loc2.id()).actionId(StandardGameActions.PAY_PERMANENT_CONTEST).build());
        assertThat(t.bob().pool()).isEqualTo(19);
        assertThat(loc2.region()).isEqualTo(Region.CONTESTED);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        // Next Bob unlock: Bob yields -> loc2 moves directly to ash heap; loc1 stays CONTESTED until Alice's unlock
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drainEvents(t.game());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        send(t, t.bob(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .subjectId(loc2.id()).actionId(StandardGameActions.YIELD_PERMANENT_CONTEST).build());
        assertThat(loc2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(loc2.isContested()).isFalse();
        assertThat(t.bob().ashHeap()).anyMatch(c -> c.id().equals(loc2.id()));
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
        assertThat(loc1.region()).isEqualTo(Region.CONTESTED);

        // On Alice's unlock phase: Alice is last contender, so loc1 returns to IN_PLAY at 0 pool cost
        int alicePoolBefore = t.alice().pool();
        t.game().view().setActivePlayer(t.alice().id());
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drainEvents(t.game());
        assertThat(loc1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(loc1.isContested()).isFalse();
        assertThat(loc1.isInPlay()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void twoPlayerVariantContestedVampiresStayInPlayMustPayOrYieldAndCannotContestTitle() {
        Table t = createTable(GameMode.TWO_PLAYER);
        MinionView epikastaAlice = addVampire(t, t.alice(), "200427", 8, Region.READY); // Prince of New York
        MinionView epikastaBob = addVampire(t, t.bob(), "200427", 8, Region.READY);     // Prince of New York
        MinionView otherNyPrince = addVampire(t, t.charles(), "test:ny-prince", 7, Region.READY);

        assertThat(t.game().checkContest(epikastaBob)).isTrue();
        // In 2-player variant, contested vampires stay in play (READY) while contested
        assertThat(epikastaAlice.region()).isEqualTo(Region.READY);
        assertThat(epikastaBob.region()).isEqualTo(Region.READY);
        assertThat(epikastaAlice.isInPlay()).isTrue();
        assertThat(epikastaAlice.isContestedInPlay()).isTrue();
        assertThat(epikastaAlice.isAnyContested()).isTrue();
        assertThat(epikastaBob.isContestedInPlay()).isTrue();
        // Contested vampires can still perform normal actions (e.g. BLEED)
        assertThat(epikastaAlice.usableGameActions())
                .extracting(a -> a.id())
                .contains(StandardGameActions.BLEED);
        // Contested vampires cannot contest titles
        assertThat(t.game().checkTitleContest(otherNyPrince)).isFalse();
        assertThat(epikastaAlice.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
        assertThat(epikastaBob.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();
        assertThat(otherNyPrince.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

        // Client serialization exposes contestedInPlay
        ClientGameUpdate aliceUpdate = ClientStateSerializer.create().project(t.game(), t.alice().id());
        assertThat(aliceUpdate.entities().stream()
                .filter(e -> e.id().equals(epikastaAlice.id()))
                .findFirst())
                .isPresent()
                .get()
                .satisfies(e -> assertThat(e.evaluatedAttributes().get(Attributes.CONTESTED_IN_PLAY).value())
                        .isEqualTo("true"));

        // On Bob's unlock phase: mandatory contest pay/yield
        t.game().view().setActivePlayer(t.bob().id());
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drainEvents(t.game());
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        send(t, t.bob(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .subjectId(epikastaBob.id()).actionId(StandardGameActions.PAY_PERMANENT_CONTEST).build());
        assertThat(t.bob().pool()).isEqualTo(19);
        assertThat(epikastaBob.isContestedInPlay()).isTrue();
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();

        // Bob yields on next unlock -> Epikasta Bob moves to ash heap; Alice stays contestedInPlay until her unlock
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drainEvents(t.game());
        send(t, t.bob(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .subjectId(epikastaBob.id()).actionId(StandardGameActions.YIELD_PERMANENT_CONTEST).build());
        assertThat(epikastaBob.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(epikastaBob.isAnyContested()).isFalse();
        assertThat(epikastaAlice.isContestedInPlay()).isTrue();
        assertThat(otherNyPrince.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

        // On Alice's unlock phase: Alice's Epikasta clears contestedInPlay and checks title contest against otherNyPrince
        t.game().view().setActivePlayer(t.alice().id());
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drainEvents(t.game());
        assertThat(epikastaAlice.isContestedInPlay()).isFalse();
        assertThat(epikastaAlice.isAnyContested()).isFalse();
        assertThat(epikastaAlice.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(otherNyPrince.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
    }

    @Test
    void normalContestedVampireCannotContestTitleUntilReturningToPlay() {
        Table t = createTable(GameMode.NORMAL);
        MinionView epikastaAlice = addVampire(t, t.alice(), "200427", 8, Region.READY); // Prince of New York
        MinionView epikastaBob = addVampire(t, t.bob(), "200427", 8, Region.READY);     // Prince of New York
        MinionView otherNyPrince = addVampire(t, t.charles(), "test:ny-prince", 7, Region.READY);

        assertThat(t.game().checkContest(epikastaBob)).isTrue();
        assertThat(epikastaAlice.region()).isEqualTo(Region.CONTESTED);
        assertThat(epikastaBob.region()).isEqualTo(Region.CONTESTED);
        assertThat(t.game().checkTitleContest(otherNyPrince)).isFalse();
        assertThat(otherNyPrince.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

        // Bob yields Epikasta to ash heap
        t.game().view().setActivePlayer(t.bob().id());
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drainEvents(t.game());
        send(t, t.bob(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .subjectId(epikastaBob.id()).actionId(StandardGameActions.YIELD_PERMANENT_CONTEST).build());
        assertThat(epikastaBob.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(epikastaAlice.region()).isEqualTo(Region.CONTESTED);
        assertThat(otherNyPrince.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isFalse();

        // On Alice's unlock phase: Epikasta returns to READY and now contests Prince of New York
        t.game().view().setActivePlayer(t.alice().id());
        t.game().queue().push(Events.switchPhase(Phase.UNLOCK));
        drainEvents(t.game());
        assertThat(epikastaAlice.region()).isEqualTo(Region.READY);
        assertThat(epikastaAlice.isContested()).isFalse();
        assertThat(epikastaAlice.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(otherNyPrince.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
    }
}
