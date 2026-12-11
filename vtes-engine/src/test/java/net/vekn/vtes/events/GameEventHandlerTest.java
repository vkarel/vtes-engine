package net.vekn.vtes.events;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.decks.Deck;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameActionView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameEventHandlerTest {

    private static Entity indexedCard(String cardId, Region region, UUID playerId, int index) {
        return Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.CARD_ID, cardId)
                .attribute(Attributes.REGION, region)
                .attribute(Attributes.OWNER, playerId)
                .attribute(Attributes.CONTROLLER, playerId)
                .attribute(Attributes.INDEX, index)
                .build();
    }

    @Test
    void shouldExposeGame() {
        Entity gameEntity = EntityUtils.createTestGame();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .build();
        GameEventHandler handler = new GameEventHandler(game);

        assertThat(handler.game()).isSameAs(game);
    }

    @Test
    void shouldDrawCardsUpToHandSizeViaDrawActions() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create())
                .build();

        Deck deck = Deck.builder()
                .card("200016", 6)
                .card("200001", 6)
                .card("100001", 5)
                .card("100002", 5)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .playerDeck(p1.id(), deck, (d, c) -> true)
                .build();

        PlayerView player = game.getView(p1.id(), PlayerView.class);
        player.set(Attributes.HAND_SIZE, Constants.HAND_SIZE);

        game.queue().push(Events.drawToHandsize(player.id()));
        while (game.handleEvent()) {
            // drain
        }

        assertThat(player.hand()).hasSize(Constants.HAND_SIZE);
        assertThat(player.library()).hasSize(3);
        assertThat(game.view().currentGameAction()).isEmpty();
        assertThat(game.queue().isEmpty()).isTrue();
    }

    @Test
    void shouldRefillAllPlayersSequentiallyAfterGameInit() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create())
                .build();

        Deck deck = Deck.builder()
                .card("200016", 6)
                .card("200001", 6)
                .card("100001", 4)
                .card("100002", 5)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .playerDeck(p1.id(), deck, (d, c) -> true)
                .playerDeck(p2.id(), deck, (d, c) -> true)
                .build();

        game.queue().push(Events.gameInit());
        while (game.handleEvent()) {
            // drain opening initialization and all draws
        }

        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        PlayerView player2 = game.getView(p2.id(), PlayerView.class);

        assertThat(player1.hand()).hasSize(Constants.HAND_SIZE);
        assertThat(player1.library()).hasSize(2);
        assertThat(player2.hand()).hasSize(Constants.HAND_SIZE);
        assertThat(player2.library()).hasSize(2);
        assertThat(game.view().nextInfluenceTransfers()).isEqualTo(Constants.INITIAL_INFLUENCE_TRANSFERS);
        assertThat(game.view().currentGameAction()).isEmpty();
        assertThat(game.queue().isEmpty()).isTrue();
    }

    @Test
    void shouldStopCleanlyWhenLibraryRunsEmptyAndNoOpAtHandSize() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity lib1 = indexedCard("100001", Region.LIBRARY, p1.id(), 0);
        Entity lib2 = indexedCard("100002", Region.LIBRARY, p1.id(), 1);
        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(lib1)
                .entity(lib2)
                .build();

        PlayerView player = game.getView(p1.id(), PlayerView.class);
        player.set(Attributes.HAND_SIZE, Constants.HAND_SIZE);

        game.queue().push(Events.drawToHandsize(player.id()));
        while (game.handleEvent()) {
            // drain short library without looping forever
        }

        assertThat(player.hand()).hasSize(2);
        assertThat(player.library()).isEmpty();
        assertThat(game.queue().isEmpty()).isTrue();

        // Already at or above hand size -> no-op without drawing from newly added card
        Entity lib3 = indexedCard("100001", Region.LIBRARY, p1.id(), 0);
        game.registerEntity(lib3);
        player.set(Attributes.HAND_SIZE, 2);
        player.reconcile();

        game.queue().push(Events.drawToHandsize(player.id()));
        while (game.handleEvent()) {
            // drain
        }

        assertThat(player.hand()).hasSize(2);
        assertThat(player.library()).hasSize(1);
    }

    @Test
    void shouldPreferReplacementDrawActionAndFallbackToStandardDraw() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity lib1 = indexedCard("100001", Region.LIBRARY, p1.id(), 0);
        Entity lib2 = indexedCard("100002", Region.LIBRARY, p1.id(), 1);
        Entity hand1 = indexedCard("100001", Region.HAND, p1.id(), 0);
        Entity hand2 = indexedCard("100002", Region.HAND, p1.id(), 1);

        int[] counters = new int[] { 1 };
        GameActionDefinition capuchinReplacement = GameActionDefinitionBuilder.create("900010")
                .name("Capuchin Burn Counter")
                .use()
                .replacementDraw()
                .assignable(subject -> subject != null && subject.type() == EntityType.PLAYER)
                .usable((g, subject) -> counters[0] > 0)
                .evaluate((g, actionView) -> {
                    counters[0]--;
                    if (counters[0] == 0) {
                        PlayerView controller = actionView.controller().as(PlayerView.class);
                        g.views().filter(v -> v.type() == EntityType.CARD
                                        && "900010".equals(v.optionalString(Attributes.CARD_ID).orElse(null))
                                        && v.region() == Region.IN_PLAY)
                                .findFirst()
                                .ifPresent(card -> {
                                    controller.detachView(card);
                                    card.moveTo(Region.ASH_HEAP);
                                });
                    }
                })
                .build();

        Card capuchinCard = CardBuilder.create("900010")
                .name("Test Capuchin")
                .type("Master")
                .unique()
                .attributeEffect(NumericAttributeEffect.delta(Attributes.HAND_SIZE, 1, "+1 hand size"))
                .providedGameAction("900010")
                .build();

        Map<String, Card> cards = new HashMap<>();
        cards.put("100001", StandardCards.create().byId("100001"));
        cards.put("100002", StandardCards.create().byId("100002"));
        cards.put("900010", capuchinCard);

        Environment env = Environment.builder()
                .cards(new CardsRepository(cards))
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        StandardGameActions.drawCard(),
                        StandardGameActions.discardCard(),
                        capuchinReplacement)))
                .build();

        Entity capuchinEntity = EntityUtils.card("900010", Region.IN_PLAY, p1.id());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(lib1)
                .entity(lib2)
                .entity(hand1)
                .entity(hand2)
                .entity(capuchinEntity)
                .build();

        PlayerView player = game.getView(p1.id(), PlayerView.class);
        player.set(Attributes.HAND_SIZE, 3);
        CardView capuchinView = game.getView(capuchinEntity.id(), CardView.class);
        player.attachView(capuchinView);
        assertThat(player.handSize()).isEqualTo(4); // 3 base + 1 Capuchin

        // Trigger drawToHandsize (hand = 2 < 4): REPLACEMENT runs instead of DRAW_CARD,
        // burning counter 1 -> 0 and burning Capuchin (handSize drops 4 -> 3).
        // Subsequent DrawToHandSizeEvent falls back to STANDARD DRAW_CARD to go 2 -> 3.
        game.queue().push(Events.drawToHandsize(player.id()));
        while (game.handleEvent()) {
            // drain
        }

        assertThat(counters[0]).isZero();
        assertThat(capuchinView.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(player.handSize()).isEqualTo(3);
        assertThat(player.hand()).hasSize(3);
        assertThat(player.library()).hasSize(1);
    }

    @Test
    void shouldSupportReplacementDrawActionWithArgumentsBeforeResuming() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity lib1 = indexedCard("100001", Region.LIBRARY, p1.id(), 0);
        Entity lib2 = indexedCard("100002", Region.LIBRARY, p1.id(), 1);
        Entity hand1 = indexedCard("100001", Region.HAND, p1.id(), 0);

        boolean[] pursuitActive = new boolean[] { true };
        GameActionDefinition pursuitDraw = GameActionDefinitionBuilder.create("900011")
                .name("Infernal Pursuit Replacement")
                .use()
                .replacementDraw()
                .assignable(subject -> subject != null && subject.type() == EntityType.PLAYER)
                .usable((g, subject) -> pursuitActive[0])
                .argumentValidator(Attributes.TARGET_CARD, StandardGameActions.handCardArgumentValidator())
                .evaluate((g, actionView) -> {
                    PlayerView player = actionView.controller().as(PlayerView.class);
                    player.drawCard();
                    player.drawCard();
                    player.discardCard(actionView.mandatoryId(Attributes.TARGET_CARD));
                    pursuitActive[0] = false;
                })
                .build();

        Card pursuitCard = CardBuilder.create("900011")
                .name("Test Infernal Pursuit")
                .type("Master")
                .providedGameAction("900011")
                .build();

        Map<String, Card> cards = new HashMap<>();
        cards.put("100001", StandardCards.create().byId("100001"));
        cards.put("100002", StandardCards.create().byId("100002"));
        cards.put("900011", pursuitCard);

        Environment env = Environment.builder()
                .cards(new CardsRepository(cards))
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        StandardGameActions.drawCard(),
                        StandardGameActions.discardCard(),
                        pursuitDraw)))
                .build();

        Entity pursuitEntity = EntityUtils.card("900011", Region.IN_PLAY, p1.id());
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(lib1)
                .entity(lib2)
                .entity(hand1)
                .entity(pursuitEntity)
                .build();

        PlayerView player = game.getView(p1.id(), PlayerView.class);
        player.set(Attributes.HAND_SIZE, 2);

        game.queue().push(Events.drawToHandsize(player.id()));
        game.handleEvent();

        // Initiated replacement action pauses in GATHERING_ARGUMENTS without looping
        GameActionView inFlight = game.view().currentGameAction().orElseThrow();
        assertThat(inFlight.definition().id()).isEqualTo("900011");
        assertThat(inFlight.state()).isEqualTo(GameActionState.GATHERING_ARGUMENTS);
        assertThat(game.queue().isEmpty()).isTrue();

        game.input().receive(player.playerExternalId(), ProvideGameActionArgument.builder()
                .gameId(gameId)
                .playerId(player.id())
                .gameActionId(inFlight.id())
                .argumentName(Attributes.TARGET_CARD)
                .value(hand1.id().toString())
                .build());

        while (game.handleEvent()) {
            // resolves argument + finalize + trailing DrawToHandSizeEvent no-op
        }

        assertThat(game.view().currentGameAction()).isEmpty();
        assertThat(player.hand()).hasSize(2);
        assertThat(player.ashHeap()).hasSize(1);
        assertThat(player.library()).isEmpty();
    }

    @Test
    void shouldEnqueueDrawToHandSizeOnlyWhenLastStackActionFinalizes() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity vampire = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .build();
        Entity auspexEntity = indexedCard("100114", Region.HAND, p1.id(), 0);
        Entity suddenEntity = indexedCard("101896", Region.HAND, p2.id(), 0);
        Entity p1Lib1 = indexedCard("100001", Region.LIBRARY, p1.id(), 0);
        Entity p1Lib2 = indexedCard("100002", Region.LIBRARY, p1.id(), 1);
        Entity p2Lib1 = indexedCard("100001", Region.LIBRARY, p2.id(), 0);

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(vampire)
                .entity(auspexEntity)
                .entity(suddenEntity)
                .entity(p1Lib1)
                .entity(p1Lib2)
                .entity(p2Lib1)
                .build();

        game.reconcile();
        GameView gameView = game.view();
        PlayerView alice = game.getView(p1.id(), PlayerView.class);
        PlayerView bob = game.getView(p2.id(), PlayerView.class);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, bob.id());
        bob.set(Attributes.PREY, alice.id());
        bob.set(Attributes.PREDATOR, alice.id());
        alice.set(Attributes.HAND_SIZE, 2);
        bob.set(Attributes.HAND_SIZE, 1);
        alice.set(Attributes.MASTER_ACTIONS, 1);
        bob.set(Attributes.MASTER_ACTIONS, 1);
        gameView.setActivePlayer(alice.id());
        gameView.setPhase(Phase.MASTER);
        game.handleAllEvents();
        gameView.setWindow(GameWindow.MASTER_PHASE);

        MinionView vampView = game.getView(vampire.id(), MinionView.class);
        GameActionView auspexAction = gameView.newGameAction(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .actionId("100114")
                .subjectId(auspexEntity.id())
                .build());
        auspexAction.handleArgument(Attributes.TARGET_MINION, vampView.id().toString());

        gameView.newGameAction(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(bob.id())
                .actionId("101896")
                .subjectId(suddenEntity.id())
                .build());
        gameView.passCancelPriority();

        // Finalize Sudden Reversal -> CheckGameStateEvent pushed ahead of cancelled Auspex finalization
        game.handleEvent();
        assertThat(gameView.currentGameAction()).contains(auspexAction);
        assertThat(alice.hand()).isEmpty();
        assertThat(bob.hand()).isEmpty();
        assertThat(game.queue().peek()).isEqualTo(Events.checkGameState());

        // Handle CheckGameStateEvent, then finalize cancelled Auspex -> DrawToHandSizeEvents enqueued
        game.handleEvent();
        game.handleEvent();
        assertThat(gameView.currentGameAction()).isEmpty();
        assertThat(game.queue().toList()).containsExactly(
                Events.drawToHandsize(alice.id()),
                Events.drawToHandsize(bob.id()));

        while (game.handleEvent()) {
            // drain
        }

        assertThat(alice.hand()).hasSize(2);
        assertThat(bob.hand()).hasSize(1);
    }

    @Test
    void shouldNotReplaceCardsWhileCancelWindowIsOpen() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity p3 = EntityUtils.player("Charlie", gameId);
        Entity vampire = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .build();
        Entity auspexEntity = indexedCard("100114", Region.HAND, p1.id(), 0);
        Entity otherHandEntity = indexedCard("100001", Region.HAND, p1.id(), 1);
        Entity lib1 = indexedCard("100001", Region.LIBRARY, p1.id(), 0);
        Entity lib2 = indexedCard("100002", Region.LIBRARY, p1.id(), 1);

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(p3)
                .entity(vampire)
                .entity(auspexEntity)
                .entity(otherHandEntity)
                .entity(lib1)
                .entity(lib2)
                .build();

        game.reconcile();
        GameView gameView = game.view();
        PlayerView alice = game.getView(p1.id(), PlayerView.class);
        PlayerView bob = game.getView(p2.id(), PlayerView.class);
        PlayerView charlie = game.getView(p3.id(), PlayerView.class);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, charlie.id());
        bob.set(Attributes.PREY, charlie.id());
        bob.set(Attributes.PREDATOR, alice.id());
        charlie.set(Attributes.PREY, alice.id());
        charlie.set(Attributes.PREDATOR, bob.id());

        alice.set(Attributes.HAND_SIZE, 2);
        alice.set(Attributes.MASTER_ACTIONS, 1);
        gameView.setActivePlayer(alice.id());
        gameView.setPhase(Phase.MASTER);
        game.handleAllEvents();
        gameView.setWindow(GameWindow.MASTER_PHASE);

        CardView auspexCard = game.getView(auspexEntity.id(), CardView.class);
        CardView otherHandCard = game.getView(otherHandEntity.id(), CardView.class);
        MinionView vampView = game.getView(vampire.id(), MinionView.class);

        GameActionView auspexAction = gameView.newGameAction(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(alice.id())
                .actionId("100114")
                .subjectId(auspexCard.id())
                .build());
        auspexAction.handleArgument(Attributes.TARGET_MINION, vampView.id().toString());

        assertThat(auspexCard.region()).isEqualTo(Region.AS_IS_PLAYED);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(gameView.priorityPlayerId()).contains(bob.id());
        assertThat(game.queue().isEmpty()).isTrue();
        assertThat(alice.hand()).containsExactly(otherHandCard);
        assertThat(alice.library()).hasSize(2);

        // First reacting player passes priority -> cancel window remains open for Charlie, still no replacement
        game.queue().push(Events.passCancelPriority(bob.id()));
        game.handleEvent();

        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(gameView.priorityPlayerId()).contains(charlie.id());
        assertThat(alice.hand()).containsExactly(otherHandCard);
        assertThat(alice.library()).hasSize(2);

        // Even an explicit DrawToHandSizeEvent does not replace cards while CANCEL_WINDOW is open
        game.queue().push(Events.drawToHandsize(alice.id()));
        game.handleEvent();

        assertThat(alice.hand()).containsExactly(otherHandCard);
        assertThat(alice.library()).hasSize(2);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(gameView.priorityPlayerId()).contains(charlie.id());
        assertThat(gameView.currentGameAction()).contains(auspexAction);
        assertThat(game.queue().isEmpty()).isTrue();

        // Final reacting player passes priority -> cancel window closes, Auspex resolves, and Alice replaces 1 card
        game.queue().push(Events.passCancelPriority(charlie.id()));
        while (game.handleEvent()) {
            // drain pass priority -> finalize Auspex -> draw replacement card
        }

        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);
        assertThat(gameView.currentGameAction()).isEmpty();
        assertThat(auspexCard.region()).isEqualTo(Region.IN_PLAY);
        assertThat(alice.hand()).hasSize(2);
        assertThat(alice.library()).hasSize(1);
    }

    @Test
    void shouldAcceptGameInitEvent() {
        Entity gameEntity = EntityUtils.createTestGame();
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameEntity.id())
                .entity(gameEntity)
                .build();
        game.reconcile();
        GameEventHandler handler = new GameEventHandler(game);
        GameInitEvent event = new GameInitEvent();

        handler.handleGameInit(game, event);
    }

    @Test
    void shouldHandleGameActionArgumentEventDelegatingToActionView() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity playerEntity = EntityUtils.player("Alice", gameId);
        GameActionDefinition def = GameActionDefinitionBuilder.create("action")
                .use()
                .argument(Attributes.AMOUNT, a -> {})
                .build();

        Game game = new Game.Builder()
                .environment(Environment.builder()
                        .cards(StandardCards.create())
                        .views(Views.instance())
                        .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(def)))
                        .build())
                .id(gameId)
                .entity(gameEntity)
                .entity(playerEntity)
                .build();

        GameView gameView = game.view();
        GameActionView actionView = gameView.newGameAction(ChooseGameAction.builder()
                .gameId(gameId)
                .playerId(playerEntity.id())
                .actionId("action")
                .build());

        GameEventHandler handler = new GameEventHandler(game);
        GameActionArgumentEvent event = new GameActionArgumentEvent(actionView.id(), Attributes.AMOUNT, "3");
        handler.handleGameActionArgument(game, event);

        assertThat(actionView.get(Attributes.AMOUNT)).isEqualTo("3");
        assertThat(actionView.state()).isEqualTo(GameActionState.READY);
    }

    @Test
    void shouldInitializePlayersOnGameInit() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        Deck deck = Deck.builder()
                .card("200016", 6)
                .card("200001", 6)
                .card("100001", 3)
                .card("100002", 4)
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .playerDeck(p1.id(), deck, (d, c) -> true)
                .playerDeck(p2.id(), deck, (d, c) -> true)
                .build();

        game.queue().push(Events.gameInit());
        game.handleEvent();

        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        PlayerView player2 = game.getView(p2.id(), PlayerView.class);

        assertThat(player1.pool()).isEqualTo(Constants.STARTING_POOL);
        assertThat(player1.handSize()).isEqualTo(Constants.HAND_SIZE);
        assertThat(player1.masterActions()).isEqualTo(1);
        assertThat(player1.victoryPoints()).isEqualTo(0);
        assertThat(player1.crypt()).hasSize(8);
        assertThat(player1.uncontrolled()).hasSize(4);
        assertThat(player1.library()).hasSize(7);

        assertThat(player2.pool()).isEqualTo(Constants.STARTING_POOL);
        assertThat(player2.handSize()).isEqualTo(Constants.HAND_SIZE);
        assertThat(player2.masterActions()).isEqualTo(1);
        assertThat(player2.victoryPoints()).isEqualTo(0);
        assertThat(player2.crypt()).hasSize(8);
        assertThat(player2.uncontrolled()).hasSize(4);
        assertThat(player2.library()).hasSize(7);

        assertThat(game.queue().size()).isEqualTo(2);
        assertThat(List.of(game.queue().poll(), game.queue().poll()))
                .containsExactlyInAnyOrder(
                        Events.drawToHandsize(p1.id()),
                        Events.drawToHandsize(p2.id()));
    }

    @Test
    void shouldHandlePassCancelPriorityAndAdvancePriority() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity p3 = EntityUtils.player("Charlie", gameId);

        Entity vampireEntity = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p1.id())
                .attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, 1)
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(p3)
                .entity(vampireEntity)
                .build();

        GameView gameView = game.view();
        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        PlayerView player2 = game.getView(p2.id(), PlayerView.class);
        PlayerView player3 = game.getView(p3.id(), PlayerView.class);

        player1.set(Attributes.PREY, player2.id());
        player1.set(Attributes.PREDATOR, player3.id());
        player2.set(Attributes.PREY, player3.id());
        player2.set(Attributes.PREDATOR, player1.id());
        player3.set(Attributes.PREY, player1.id());
        player3.set(Attributes.PREDATOR, player2.id());

        gameView.setActivePlayer(player1.id());
        gameView.setPhase(Phase.MINION);
        game.handleAllEvents();
        gameView.setWindow(GameWindow.MINION_PHASE_ACTION);

        GameEventHandler handler = new GameEventHandler(game);

        // Cannot pass cancel priority when not in CANCEL_WINDOW
        assertThatThrownBy(() -> handler.handlePassCancelPriority(game, Events.passCancelPriority(player2.id())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("Game is not in CANCEL_WINDOW");

        // Start card action to open cancel window (cardless bleed/hunt cannot be cancelled)
        Entity actionCard = EntityUtils.card("101056", Region.HAND, player1.id());
        game.registerEntity(actionCard);
        player1.reconcile();
        ChooseGameAction chooseMsg = ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(player1.id())
                .actionId("101056")
                .providerId(actionCard.id())
                .subjectId(vampireEntity.id())
                .build();
        GameActionView actionView = gameView.newGameAction(chooseMsg);

        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(gameView.priorityPlayerId()).contains(player2.id());

        // Player without priority cannot pass
        assertThatThrownBy(() -> handler.handlePassCancelPriority(game, Events.passCancelPriority(player3.id())))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("does not have cancel priority");

        // Active priority player passes via event queue
        game.queue().push(Events.passCancelPriority(player2.id()));
        game.handleEvent();

        assertThat(gameView.priorityPlayerId()).contains(player3.id());

        // Next player passes via event queue
        game.queue().push(Events.passCancelPriority(player3.id()));
        game.handleEvent();

        // Cancel window closed, action is ready
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        assertThat(gameView.priorityPlayerId()).isEmpty();
        assertThat(actionView.state()).isEqualTo(GameActionState.READY);
    }

    @Test
    void shouldSwitchToExplicitPhaseViaEvent() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);

        Game game = new Game.Builder()
                .environment(Environment.builder()
                        .cards(StandardCards.create())
                        .views(Views.instance())
                        .build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .build();

        GameView gameView = game.view();
        gameView.setActivePlayer(p1.id());
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);

        game.queue().push(Events.switchPhase(Phase.INFLUENCE));
        game.handleAllEvents();

        assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);
        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        assertThat(player1.transfers()).isEqualTo(Constants.INITIAL_INFLUENCE_TRANSFERS);
        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(2);
    }

    @Test
    void shouldAdvanceToNextPhaseWhenPhaseIsNullViaEvent() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);

        Game game = new Game.Builder()
                .environment(Environment.builder()
                        .cards(StandardCards.create())
                        .views(Views.instance())
                        .build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .build();

        GameView gameView = game.view();
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);

        game.queue().push(Events.switchPhase());
        game.handleEvent();

        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);
    }

    @Test
    void shouldAdvanceTurnOnEndOfTurnEvent() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        Game game = new Game.Builder()
                .environment(Environment.builder()
                        .cards(StandardCards.create())
                        .views(Views.instance())
                        .build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .build();

        GameView gameView = game.view();
        gameView.reconcile();
        PlayerView player1 = game.getView(p1.id(), PlayerView.class);
        PlayerView player2 = game.getView(p2.id(), PlayerView.class);
        player1.set(Attributes.PREY, player2.id());
        player2.set(Attributes.PREY, player1.id());
        gameView.setActivePlayer(player1.id());
        gameView.setPhase(Phase.DISCARD);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.DISCARD);

        game.handleAllEvents();
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
        assertThat(gameView.activePlayerId()).isEqualTo(player2.id());
    }

    @Test
    void shouldBurnNormalOrStolenPermanentToAshHeapResettingTransientState() {
        GameActionDefinition playerAbility = GameActionDefinitionBuilder.create("stolen_ability")
                .name("Stolen Ability")
                .use()
                .assignable(subject -> subject != null && subject.type() == EntityType.PLAYER)
                .build();
        Card equipmentCard = CardBuilder.create("900030")
                .name("Test Equipment")
                .type("Master")
                .providedGameAction("stolen_ability")
                .build();

        Map<String, Card> cardMap = new HashMap<>();
        cardMap.put("100001", StandardCards.create().byId("100001"));
        cardMap.put("900030", equipmentCard);

        Environment env = Environment.builder()
                .cards(new CardsRepository(cardMap))
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        StandardGameActions.drawCard(),
                        StandardGameActions.discardCard(),
                        playerAbility)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity existingAsh = indexedCard("100001", Region.ASH_HEAP, p1.id(), 0);
        Entity stolenPermanentEntity = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.CARD_ID, "900030")
                .attribute(Attributes.OWNER, p1.id())
                .attribute(Attributes.CONTROLLER, p2.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.LOCKED, true)
                .attribute(Attributes.BLOOD, 3)
                .attribute(Attributes.CONTESTED, true)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(existingAsh)
                .entity(stolenPermanentEntity)
                .build();

        PlayerView alice = game.getView(p1.id(), PlayerView.class);
        PlayerView bob = game.getView(p2.id(), PlayerView.class);
        CardView stolenCard = game.getView(stolenPermanentEntity.id(), CardView.class);

        // Clear CONTESTED temporarily to verify provided action gets revoked cleanly, then re-set attributes
        stolenCard.set(Attributes.CONTESTED, false);
        assertThat(bob.gameActions()).extracting(GameActionDefinition::id).contains("stolen_ability");
        stolenCard.set(Attributes.CONTESTED, true);
        stolenCard.set(Attributes.LOCKED, true);
        stolenCard.set(Attributes.BLOOD, 3);

        game.queue().push(Events.burnPermanent(stolenCard.id()));
        game.handleEvent();

        assertThat(stolenCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(stolenCard.index()).isEqualTo(1);
        assertThat(stolenCard.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(stolenCard.blood()).isZero();
        assertThat(stolenCard.isContested()).isFalse();
        assertThat(stolenCard.controllerId()).isEqualTo(alice.id());
        assertThat(alice.ashHeap()).containsExactly(game.getView(existingAsh.id(), CardView.class), stolenCard);
        assertThat(alice.gameActions()).extracting(GameActionDefinition::id).doesNotContain("stolen_ability");
        assertThat(bob.gameActions()).extracting(GameActionDefinition::id).doesNotContain("stolen_ability");
    }

    @Test
    void shouldBurnNestedAttachmentsBeforeBurningHostPermanent() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity hostEntity = EntityUtils.card("200001", Region.READY, p1.id());
        Entity childEntity = EntityUtils.card("100001", Region.IN_PLAY, p1.id());
        Entity grandchildEntity = EntityUtils.card("100002", Region.IN_PLAY, p1.id());

        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(hostEntity)
                .entity(childEntity)
                .entity(grandchildEntity)
                .build();

        PlayerView alice = game.getView(p1.id(), PlayerView.class);
        CardView host = game.getView(hostEntity.id(), CardView.class);
        CardView child = game.getView(childEntity.id(), CardView.class);
        CardView grandchild = game.getView(grandchildEntity.id(), CardView.class);

        host.attachView(child);
        child.attachView(grandchild);

        host.burn();
        assertThat(game.queue().toList()).containsExactly(
                Events.burnPermanent(grandchild.id(), Region.ASH_HEAP),
                Events.burnPermanent(child.id(), Region.ASH_HEAP),
                Events.burnPermanent(host.id(), Region.ASH_HEAP));

        // Step 1: grandchild burns first
        game.handleEvent();
        assertThat(grandchild.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(child.attachedViews()).isEmpty();
        assertThat(child.region()).isEqualTo(Region.IN_PLAY);
        assertThat(host.region()).isEqualTo(Region.READY);

        // Step 2: child burns second
        game.handleEvent();
        assertThat(child.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(host.attachedViews()).isEmpty();
        assertThat(host.region()).isEqualTo(Region.READY);

        // Step 3: host burns last
        game.handleEvent();
        assertThat(host.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(alice.ashHeap()).containsExactly(grandchild, child, host);
        assertThat(grandchild.index()).isZero();
        assertThat(child.index()).isEqualTo(1);
        assertThat(host.index()).isEqualTo(2);
        assertThat(game.queue().isEmpty()).isTrue();
    }

    @Test
    void shouldBurnPermanentToRemovedWhileRoutingSurvivingAttachedCardsToAshHeap() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity bobHostEntity = EntityUtils.card("200001", Region.READY, p2.id());
        Entity bobAttachEntity = EntityUtils.card("100001", Region.IN_PLAY, p2.id());
        Entity aliceAttachEntity = EntityUtils.card("100002", Region.IN_PLAY, p1.id());

        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(bobHostEntity)
                .entity(bobAttachEntity)
                .entity(aliceAttachEntity)
                .build();

        PlayerView alice = game.getView(p1.id(), PlayerView.class);
        PlayerView bob = game.getView(p2.id(), PlayerView.class);
        bob.set(Attributes.OUSTED, true);

        CardView bobHost = game.getView(bobHostEntity.id(), CardView.class);
        CardView bobAttach = game.getView(bobAttachEntity.id(), CardView.class);
        CardView aliceAttach = game.getView(aliceAttachEntity.id(), CardView.class);
        bobHost.attachView(bobAttach);
        bobHost.attachView(aliceAttach);

        bobHost.burn(Region.REMOVED);
        while (game.handleEvent()) {
            // drain
        }

        assertThat(bobAttach.region()).isEqualTo(Region.REMOVED);
        assertThat(aliceAttach.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(aliceAttach.index()).isZero();
        assertThat(alice.ashHeap()).containsExactly(aliceAttach);
        assertThat(bobHost.region()).isEqualTo(Region.REMOVED);
        assertThat(bob.ashHeap()).isEmpty();
    }

    @Test
    void shouldBeIdempotentForMissingOrAlreadyBurnedPermanentsAndRejectNulls() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity ashEntity = indexedCard("100001", Region.ASH_HEAP, p1.id(), 0);
        Entity removedEntity = indexedCard("100002", Region.REMOVED, p1.id(), 0);

        Game game = new Game.Builder()
                .environment(Environment.builder().cards(StandardCards.create()).views(Views.instance()).build())
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(ashEntity)
                .entity(removedEntity)
                .build();

        GameEventHandler handler = new GameEventHandler(game);
        BurnPermanentEvent missingEvent = Events.burnPermanent(UUID.randomUUID());
        BurnPermanentEvent ashEvent = Events.burnPermanent(ashEntity.id(), Region.REMOVED);
        BurnPermanentEvent removedEvent = Events.burnPermanent(removedEntity.id(), Region.ASH_HEAP);

        handler.handleBurnPermanent(game, missingEvent);
        handler.handleBurnPermanent(game, ashEvent);
        handler.handleBurnPermanent(game, removedEvent);

        assertThat(game.getView(ashEntity.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(game.getView(removedEntity.id()).region()).isEqualTo(Region.REMOVED);

        assertThatThrownBy(() -> handler.handleBurnPermanent(null, ashEvent))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Game is null");
        assertThatThrownBy(() -> handler.handleBurnPermanent(game, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Event is null");
    }

    @Test
    void shouldHandleCheckGameStateClockwiseOustSelfOustAndMidActionInvalidation() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);
        Entity charlesE = EntityUtils.player("Charles", gameId);
        aliceE.set(Attributes.POOL, "10");
        bobE.set(Attributes.POOL, "0");
        charlesE.set(Attributes.POOL, "0");

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlesE)
                .build();
        game.reconcile();
        GameView gameView = game.view();
        PlayerView alice = game.getView(aliceE.id(), PlayerView.class);
        PlayerView bob = game.getView(bobE.id(), PlayerView.class);
        PlayerView charles = game.getView(charlesE.id(), PlayerView.class);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, charles.id());
        bob.set(Attributes.PREY, charles.id());
        bob.set(Attributes.PREDATOR, alice.id());
        charles.set(Attributes.PREY, alice.id());
        charles.set(Attributes.PREDATOR, bob.id());
        gameView.setActivePlayer(bob.id());

        // Deduplication and null validation
        GameEventHandler.enqueueCheckGameState(game);
        GameEventHandler.enqueueCheckGameState(game);
        assertThat(game.queue().stream().filter(CheckGameStateEvent.class::isInstance).count()).isEqualTo(1);
        assertThatThrownBy(() -> GameEventHandler.enqueueCheckGameState(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Game is null");
        GameEventHandler handler = new GameEventHandler(game);
        assertThatThrownBy(() -> handler.handleCheckGameState(null, Events.checkGameState()))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Game is null");
        assertThatThrownBy(() -> handler.handleCheckGameState(game, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Event is null");

        // Clockwise from ACTIVE_PLAYER = Bob: Bob is ousted first (Alice +1 VP), then Charles (Alice +2 VP)
        game.handleEvent();
        assertThat(bob.isOusted()).isTrue();
        assertThat(charles.isOusted()).isTrue();
        assertThat(alice.victoryPoints()).isEqualTo(3);
        assertThat(bob.victoryPoints()).isZero();

        // Sole surviving Methuselah with 0 pool does not self-oust or gain extra VPs,
        // and players without an initialized POOL attribute are ignored
        alice.set(Attributes.POOL, 0);
        handler.handleCheckGameState(game, Events.checkGameState());
        assertThat(alice.isOusted()).isFalse();
        assertThat(alice.victoryPoints()).isEqualTo(3);

        Entity noPoolPlayer1 = EntityUtils.player("NoPool1", gameId);
        Entity noPoolPlayer2 = EntityUtils.player("NoPool2", gameId);
        noPoolPlayer1.set(Attributes.PREDATOR, noPoolPlayer2.id().toString());
        noPoolPlayer1.set(Attributes.PREY, noPoolPlayer2.id().toString());
        noPoolPlayer2.set(Attributes.PREDATOR, noPoolPlayer1.id().toString());
        noPoolPlayer2.set(Attributes.PREY, noPoolPlayer1.id().toString());
        game.registerEntity(noPoolPlayer1);
        game.registerEntity(noPoolPlayer2);
        handler.handleCheckGameState(game, Events.checkGameState());
        assertThat(game.getView(noPoolPlayer1.id(), PlayerView.class).isOusted()).isFalse();
        assertThat(game.getView(noPoolPlayer2.id(), PlayerView.class).isOusted()).isFalse();

        // Self-ousting on Direct Intervention: cancels parent and discards DI first, then CheckGameStateEvent
        // ousts Bob cleanly and moves DI to REMOVED while preventing Bob from drawing replacement cards
        UUID selfOustGameId = UUID.randomUUID();
        Entity g2 = EntityUtils.createTestGame(selfOustGameId);
        Entity a2E = EntityUtils.player("Alice", selfOustGameId);
        Entity b2E = EntityUtils.player("Bob", selfOustGameId);
        a2E.set(Attributes.POOL, "10");
        b2E.set(Attributes.POOL, "1");
        b2E.set(Attributes.HAND_SIZE, "2");
        Entity actorE = EntityUtils.card("201634", Region.READY, a2E.id());
        actorE.set(Attributes.BLOOD, "4");
        Entity governE = indexedCard("100845", Region.HAND, a2E.id(), 0);
        Entity diE = indexedCard("100545", Region.HAND, b2E.id(), 0);
        Entity bobLibE = indexedCard("100001", Region.LIBRARY, b2E.id(), 0);
        Entity bobOtherE = EntityUtils.card("200002", Region.READY, b2E.id());

        Game game2 = new Game.Builder()
                .environment(env)
                .id(selfOustGameId)
                .entity(g2)
                .entity(a2E)
                .entity(b2E)
                .entity(actorE)
                .entity(governE)
                .entity(diE)
                .entity(bobLibE)
                .entity(bobOtherE)
                .build();
        game2.reconcile();
        GameView gv2 = game2.view();
        PlayerView a2 = game2.getView(a2E.id(), PlayerView.class);
        PlayerView b2 = game2.getView(b2E.id(), PlayerView.class);
        b2.set(Attributes.MASTER_ACTIONS, 1);
        a2.set(Attributes.PREY, b2.id());
        a2.set(Attributes.PREDATOR, b2.id());
        b2.set(Attributes.PREY, a2.id());
        b2.set(Attributes.PREDATOR, a2.id());
        gv2.setActivePlayer(a2.id());
        gv2.setPhase(Phase.MINION);
        gv2.setWindow(GameWindow.MINION_PHASE_ACTION);

        GameActionView governAction = gv2.newGameAction(ChooseGameAction.builder()
                .gameId(selfOustGameId).playerId(a2.id()).actionId("100845")
                .providerId(governE.id()).subjectId(actorE.id()).build());
        assertThat(gv2.currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        gv2.newGameAction(ChooseGameAction.builder()
                .gameId(selfOustGameId).playerId(b2.id()).actionId("100545")
                .subjectId(diE.id()).build());
        gv2.passCancelPriority(); // Alice passes on DI -> DI READY & GameActionFinalizeEvent queued
        game2.handleEvent(); // Finalize DI

        assertThat(b2.pool()).isZero();
        assertThat(b2.isOusted()).isFalse();
        assertThat(game2.getView(diE.id()).region()).isEqualTo(Region.ASH_HEAP);
        assertThat(governAction.state()).isEqualTo(GameActionState.CANCELLED);
        assertThat(game2.queue().peek()).isEqualTo(Events.checkGameState());

        while (game2.handleEvent()) {
            // CheckGameStateEvent ousts Bob -> BurnPermanentEvent -> cancelled govern finalize -> DrawToHandSize
        }
        assertThat(b2.isOusted()).isTrue();
        assertThat(game2.getView(diE.id()).region()).isEqualTo(Region.REMOVED);
        assertThat(b2.hand()).isEmpty();
        assertThat(game2.getView(bobLibE.id()).region()).isEqualTo(Region.REMOVED);
        assertThat(a2.victoryPoints()).isEqualTo(2);

        // Mid-action participant invalidation via BurnPermanentEvent + CheckGameStateEvent
        UUID actionGameId = UUID.randomUUID();
        Entity g3 = EntityUtils.createTestGame(actionGameId);
        Entity a3E = EntityUtils.player("Alice", actionGameId);
        Entity b3E = EntityUtils.player("Bob", actionGameId);
        a3E.set(Attributes.POOL, "10");
        b3E.set(Attributes.POOL, "10");
        Entity actor1E = EntityUtils.card("200001", Region.READY, a3E.id());
        Entity actor2E = EntityUtils.card("200002", Region.READY, a3E.id());
        Entity blockerE = EntityUtils.card("200003", Region.READY, b3E.id());
        Entity torporVampE = EntityUtils.card("200004", Region.TORPOR, a3E.id());
        Entity allyTargetE = EntityUtils.card("100001", Region.READY, b3E.id());

        Game game3 = new Game.Builder()
                .environment(env)
                .id(actionGameId)
                .entity(g3)
                .entity(a3E)
                .entity(b3E)
                .entity(actor1E)
                .entity(actor2E)
                .entity(blockerE)
                .entity(torporVampE)
                .entity(allyTargetE)
                .build();
        game3.reconcile();
        GameView gv3 = game3.view();
        PlayerView a3 = game3.getView(a3E.id(), PlayerView.class);
        PlayerView b3 = game3.getView(b3E.id(), PlayerView.class);
        a3.set(Attributes.PREY, b3.id());
        a3.set(Attributes.PREDATOR, b3.id());
        b3.set(Attributes.PREY, a3.id());
        b3.set(Attributes.PREDATOR, a3.id());
        gv3.setActivePlayer(a3.id());
        gv3.setPhase(Phase.MINION);

        // 1. Rescue targeting a vampire in TORPOR remains valid on CheckGameStateEvent
        ActionView rescue = ActionView.builder(game3)
                .actionDefinitionId(StandardGameActions.RESCUE)
                .actingMinionId(actor1E.id())
                .actingPlayerId(a3.id())
                .blockingOrder(List.of(b3.id()))
                .argument(Attributes.TARGET_MINION, torporVampE.id())
                .build();
        gv3.set(Attributes.CURRENT_ACTION, rescue.id());
        rescue.set(Attributes.CURRENT_BLOCKING_PLAYER, b3.id());
        rescue.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        rescue.set(Attributes.IMPULSE_PLAYER, a3.id());
        handler.handleCheckGameState(game3, Events.checkGameState());
        assertThat(rescue.state()).isEqualTo(ActionState.SELECT_BLOCKERS);

        // 2. Burning blocking minion in BLOCK_ATTEMPT forces cease -> SELECT_BLOCKERS with impulse to Alice
        rescue.passImpulse(a3.id());
        rescue.declareBlock(b3.id(), blockerE.id());
        assertThat(rescue.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        game3.getView(blockerE.id()).burn();
        while (game3.handleEvent()) {
            // BurnPermanentEvent -> CheckGameStateEvent -> enforceBlockRestrictions
        }
        assertThat(rescue.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(rescue.blockingMinionId()).isEmpty();
        assertThat(rescue.hasAttemptedBlock(blockerE.id())).isTrue();
        assertThat(rescue.impulsePlayerId()).contains(a3.id());

        // 3. Burning TARGET_MINION fails the action cleanly
        game3.getView(torporVampE.id()).burn();
        game3.handleEvent(); // BurnPermanentEvent pushes CheckGameStateEvent
        assertThat(game3.queue().peek()).isEqualTo(Events.checkGameState());
        game3.handleEvent(); // CheckGameStateEvent transitions rescue to RESOLVING(FAILED)
        assertThat(rescue.state()).isEqualTo(ActionState.RESOLVING);
        assertThat(rescue.outcome()).contains(ActionOutcome.FAILED);
        while (game3.handleEvent()) {
            // ResolveActionEvent + final CheckGameStateEvent
        }
        assertThat(gv3.currentAction()).isEmpty();

        // 4. Burning actingMinion mid-action fails the action cleanly
        ActionView bleed2 = ActionView.builder(game3)
                .actionDefinitionId(StandardGameActions.BLEED)
                .actingMinionId(actor2E.id())
                .actingPlayerId(a3.id())
                .directed(true)
                .blockingOrder(List.of(b3.id()))
                .argument(Attributes.TARGET_PLAYER, b3.id())
                .build();
        gv3.set(Attributes.CURRENT_ACTION, bleed2.id());
        bleed2.set(Attributes.CURRENT_BLOCKING_PLAYER, b3.id());
        bleed2.set(Attributes.ACTION_STEP, ActionState.SELECT_BLOCKERS);
        bleed2.set(Attributes.IMPULSE_PLAYER, a3.id());

        game3.getView(actor2E.id()).burn();
        game3.handleEvent(); // BurnPermanentEvent -> pushes CheckGameStateEvent
        game3.handleEvent(); // CheckGameStateEvent -> RESOLVING(FAILED)
        assertThat(bleed2.state()).isEqualTo(ActionState.RESOLVING);
        assertThat(bleed2.outcome()).contains(ActionOutcome.FAILED);
        while (game3.handleEvent()) {
            // ResolveActionEvent
        }
        assertThat(gv3.currentAction()).isEmpty();
        assertThat(b3.pool()).isEqualTo(10);
    }

    @Test
    void shouldStartTwoPlayerGameWithNormalPoolAndThreeThenFourOpeningTransfers() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = Entity.builder()
                .id(gameId)
                .type(EntityType.GAME)
                .attribute(Attributes.OWNER, gameId)
                .attribute(Attributes.CONTROLLER, gameId)
                .attribute(Attributes.GAME_MODE, net.vekn.vtes.enums.GameMode.TWO_PLAYER)
                .build();
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);

        Deck deck = Deck.builder()
                .card("201591", 8)
                .card("101850", 40)
                .build();

        Environment env = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .deckValidator(net.vekn.vtes.decks.StandardDeckValidator.twoPlayer())
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .playerDeck(p1.id(), deck)
                .playerDeck(p2.id(), deck)
                .build();

        game.queue().push(Events.gameInit());
        game.handleAllEvents();

        PlayerView alice = game.getView(p1.id(), PlayerView.class);
        PlayerView bob = game.getView(p2.id(), PlayerView.class);
        assertThat(alice.pool()).isEqualTo(Constants.STARTING_POOL);
        assertThat(bob.pool()).isEqualTo(Constants.STARTING_POOL);
        assertThat(game.view().gameMode()).isEqualTo(net.vekn.vtes.enums.GameMode.TWO_PLAYER);
        assertThat(game.view().nextInfluenceTransfers()).isEqualTo(Constants.TWO_PLAYER_INITIAL_INFLUENCE_TRANSFERS);
        assertThat(game.view().consumeNextInfluenceTransfers()).isEqualTo(3);
        assertThat(game.view().consumeNextInfluenceTransfers()).isEqualTo(4);
        assertThat(game.view().consumeNextInfluenceTransfers()).isEqualTo(4);
    }
}
