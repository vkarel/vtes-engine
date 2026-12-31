package net.vekn.vtes;

import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardTestHarness;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.Disciplines;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.client.ClientGameUpdate;
import net.vekn.vtes.client.ClientStateSerializer;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.InboundGameMessage;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.triggers.StandardTriggers;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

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

    @Test
    void playerCannotPlayInfluenceOutOrStealUniqueCardTheyAlreadyControl() {
        Table t = createTable(GameMode.NORMAL);

        // 1. Unique Master (The Rack = 101536): cannot play a second copy from hand when already controlled
        View rackInPlay = addPermanent(t, t.alice(), "101536", Region.IN_PLAY);
        rackInPlay.syncProvidedGameActions();
        View rackInHand = addPermanent(t, t.alice(), "101536", Region.HAND);
        t.game().view().setActivePlayer(t.alice().id());
        t.game().view().setPhase(Phase.MASTER);
        t.game().view().setWindow(GameWindow.MASTER_PHASE);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().reconcile();

        var rackDef = t.game().gameActionDefinitions().byId("101536");
        assertThat(t.game().wouldSelfContest(t.alice().id(), rackInHand)).isTrue();
        assertThat(rackDef.isUsable(t.game(), rackInHand, t.alice())).isFalse();

        // Bob CAN still play The Rack from hand against Alice's copy (different controller -> legal contest)
        addVampire(t, t.bob(), "200040", 6, Region.READY);
        View bobRackInHand = addPermanent(t, t.bob(), "101536", Region.HAND);
        t.game().view().setActivePlayer(t.bob().id());
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        t.game().reconcile();
        assertThat(t.game().wouldSelfContest(t.bob().id(), bobRackInHand)).isFalse();
        assertThat(rackDef.isUsable(t.game(), bobRackInHand, t.bob())).isTrue();

        // 2. Contested copy controlled by Alice still prevents Alice from playing another copy
        View bobRackInPlay = addPermanent(t, t.bob(), "101536", Region.IN_PLAY);
        assertThat(t.game().checkContest(bobRackInPlay)).isTrue();
        assertThat(rackInPlay.isContested()).isTrue();
        t.game().view().setActivePlayer(t.alice().id());
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().reconcile();
        assertThat(rackDef.isUsable(t.game(), rackInHand, t.alice())).isFalse();

        // 3. Unique Equipment (Ivory Bow = 101014): cannot equip a second copy when already controlled
        MinionView aliceVamp1 = addVampire(t, t.alice(), "200018", 6, Region.READY); // Agaitas
        MinionView aliceVamp2 = addVampire(t, t.alice(), "200031", 5, Region.READY); // Aisling Sturbridge (G2)
        View bowInPlay = addPermanent(t, t.alice(), "101014", Region.IN_PLAY);
        aliceVamp1.attachView(bowInPlay);
        View bowInHand = addPermanent(t, t.alice(), "101014", Region.HAND);
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().reconcile();
        var bowDef = t.game().gameActionDefinitions().byId("101014");
        assertThat(bowDef.isUsable(t.game(), bowInHand, aliceVamp2)).isFalse();

        // 4. Stealing a unique location you already control is blocked (The Rack = 101536)
        View aliceRackLoc = addPermanent(t, t.alice(), "101536", Region.IN_PLAY);
        View bobRackLoc = addPermanent(t, t.bob(), "101536", Region.IN_PLAY);
        bobRackLoc.syncProvidedGameActions();
        t.game().reconcile();
        assertThat(aliceRackLoc.isInPlay()).isTrue();
        var stealDef = t.game().gameActionDefinitions().byId(StandardGameActions.RACK_STEAL);
        assertThat(stealDef.isUsable(t.game(), bobRackLoc, aliceVamp1)).isFalse();
        // Once Alice no longer controls any copy of The Rack, stealing Bob's copy IS usable
        StandardGameActions.burnPermanentToAshHeap(t.game(), rackInPlay);
        StandardGameActions.burnPermanentToAshHeap(t.game(), aliceRackLoc);
        t.game().reconcile();
        assertThat(stealDef.isUsable(t.game(), bobRackLoc, aliceVamp1)).isTrue();

        // 5. Unique Vampire Influence Out: blocked for same card ID AND for base/ADV or multi-group pair
        MinionView dupAgaitas = addVampire(t, t.alice(), "200018", 6, Region.UNCONTROLLED);
        MinionView aislingG6 = addVampire(t, t.alice(), "201788", 5, Region.UNCONTROLLED); // Aisling Sturbridge (G6)
        MinionView kemintiriBase = addVampire(t, t.alice(), "200769", 10, Region.READY);
        MinionView kemintiriAdv = addVampire(t, t.alice(), "200770", 10, Region.UNCONTROLLED);
        t.game().view().setPhase(Phase.INFLUENCE);
        t.game().view().setWindow(GameWindow.INFLUENCE_PHASE);
        t.alice().set(Attributes.TRANSFERS, 4);
        t.game().reconcile();

        var infOutDef = t.game().gameActionDefinitions().byId(StandardGameActions.INFLUENCE_OUT);
        var mergeDef = t.game().gameActionDefinitions().byId(StandardGameActions.MERGE_VAMPIRE);
        assertThat(infOutDef.isUsable(t.game(), dupAgaitas, dupAgaitas)).isFalse();
        assertThat(infOutDef.isUsable(t.game(), aislingG6, aislingG6)).isFalse();
        assertThat(infOutDef.isUsable(t.game(), kemintiriAdv, kemintiriAdv)).isFalse();
        // Base + ADV can still merge via MERGE_VAMPIRE
        assertThat(kemintiriBase.isInPlay()).isTrue();
        assertThat(mergeDef.isUsable(t.game(), kemintiriAdv, kemintiriAdv)).isTrue();
    }

    @Test
    void checkContestNeverSelfContestsAndBurnsIncomingDuplicateInstead() {
        Table t = createTable(GameMode.NORMAL);
        View loc1 = addPermanent(t, t.alice(), "test:unique-loc", Region.IN_PLAY);
        View loc2 = addPermanent(t, t.alice(), "test:unique-loc", Region.IN_PLAY);

        // Even if checkContest is invoked directly with two copies controlled by Alice,
        // Alice never contests with herself: loc2 burns to ash heap and loc1 stays uncontested in play.
        assertThat(t.game().checkContest(loc2)).isFalse();
        assertThat(loc1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(loc1.isAnyContested()).isFalse();
        assertThat(loc2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(loc2.isAnyContested()).isFalse();

        // Cross-player base vs ADV vampire contesting still works cleanly
        MinionView kemBaseAlice = addVampire(t, t.alice(), "200769", 10, Region.READY);
        MinionView kemAdvBob = addVampire(t, t.bob(), "200770", 10, Region.READY);
        assertThat(t.game().checkContest(kemAdvBob)).isTrue();
        assertThat(kemBaseAlice.isContested()).isTrue();
        assertThat(kemAdvBob.isContested()).isTrue();
    }

    @Test
    void multiGroupVampiresContestByNormalizedNameAcrossCoreContestTaxCliosKissAndChainOfCommand() {
        // 1. Theo Bell (G2) (201362) vs Theo Bell (G6) (201613) contest across players,
        //    prevent self-contesting, and trigger Democritus (200335) contest tax.
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView democritus = t.spawnVampire(t.alice(), "200335", 10);
        assertThat(democritus.isInReadyRegion()).isTrue();
        CardView theoG2Alice = t.spawnVampire(t.alice(), "201362", 7);
        CardView theoG6UnctrlAlice = t.spawnUncontrolled(t.alice(), "201613", 8);

        assertThat(Game.uniqueContestKey(theoG2Alice.card()))
                .isEqualTo(Game.uniqueContestKey(theoG6UnctrlAlice.card()));
        assertThat(t.game().wouldSelfContest(t.alice().id(), theoG6UnctrlAlice)).isTrue();
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        assertThat(t.usableActionIds(theoG6UnctrlAlice)).doesNotContain(StandardGameActions.INFLUENCE_OUT);

        // Bob brings out Theo Bell (G6) -> contests Alice's Theo Bell (G2)
        CardView theoG6Bob = t.spawnVampire(t.bob(), "201613", 8);
        assertThat(t.game().checkContest(theoG6Bob)).isTrue();
        assertThat(theoG2Alice.region()).isEqualTo(Region.CONTESTED);
        assertThat(theoG6Bob.region()).isEqualTo(Region.CONTESTED);
        assertThat(t.game().hasOtherPermanentContender(theoG2Alice)).isTrue();
        assertThat(t.game().hasOtherPermanentContender(theoG6Bob)).isTrue();

        // Bob's unlock phase: paying to continue contesting Theo Bell (G6) against Alice's Theo Bell (G2)
        // costs 2 pool (base 1 + Democritus contestTax 1)
        int bobPoolBefore = t.bob().pool();
        t.advanceToNextUnlock(t.bob());
        t.playAction(t.bob(), StandardGameActions.PAY_PERMANENT_CONTEST, theoG6Bob, theoG6Bob);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(theoG6Bob.region()).isEqualTo(Region.CONTESTED);

        // 2. Clio's Kiss (100359) [TEM] recognizes Alice's Theo Bell (G2) contesting Bob's Theo Bell (G6)
        //    and forces Bob to yield, returning Alice's Theo Bell (G2) to READY unlocked.
        CardView temVamp = t.spawnVampire(t.alice(), "201047", 4);
        temVamp.set(Disciplines.TEMPORIS, DisciplineLevel.SUPERIOR);
        CardView cliosKiss = t.spawnHandCard(t.alice(), "100359");
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), cliosKiss, 2, temVamp, Arg.of(Attributes.TARGET_PLAYER, t.bob().id()));
        t.resolveCurrentActionUnblocked();

        assertThat(theoG6Bob.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(theoG2Alice.region()).isEqualTo(Region.READY);
        assertThat(theoG2Alice.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 3. Chain of Command (100316): rejects uncontrolled Theo Bell (G6) when Theo Bell (G2) is in play,
        //    and rejects selecting both Theo Bell (G2) and Theo Bell (G6) simultaneously from uncontrolled.
        CardView cap10Dom = t.spawnVampire(t.alice(), "200049", 10); // Alexandra (cap 10)
        cap10Dom.set(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR);
        CardView coc = t.spawnHandCard(t.alice(), "100316");
        t.game().reconcile();

        // With Theo Bell (G2) in play, Theo Bell (G6) in uncontrolled is NOT a legal Chain of Command target
        assertThat(t.usableActions(coc, cap10Dom)).isEmpty();

        // Move Theo Bell (G2) back to uncontrolled alongside Theo Bell (G6): selecting BOTH is rejected
        theoG2Alice.set(Attributes.INDEX, 1);
        theoG2Alice.moveTo(Region.UNCONTROLLED);
        t.game().reconcile();
        var cocActions = t.usableActions(coc, cap10Dom);
        assertThat(cocActions).isNotEmpty();
        t.chooseAction(t.alice(), cocActions.getLast().id(), cap10Dom, coc);
        GameActionView cocGa = t.game().view().currentGameAction().orElseThrow();
        var argDef = cocGa.definition().arguments().get(0);
        assertThat(argDef.validate(cocGa, theoG2Alice.id() + "," + theoG6UnctrlAlice.id())).isFalse();
        assertThat(argDef.validate(cocGa, theoG2Alice.id().toString())).isTrue();
    }
}
