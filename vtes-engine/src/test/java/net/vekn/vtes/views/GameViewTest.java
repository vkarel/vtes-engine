package net.vekn.vtes.views;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.cards.StandardCards;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.effects.NumericAttributeEffect;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.GameActionState;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.events.BurnPermanentEvent;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.events.GameActionFinalizeEvent;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameViewTest {
    private Game game;
    private GameView gameView;
    private PlayerView player1;
    private PlayerView player2;
    private PlayerView player3;
    private PlayerView player4;

    @BeforeEach
    void setUp() {
        var views = Views.instance();
        var cards = StandardCards.create();
        var environment = Environment.builder().cards(cards).views(views).build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity p1 = EntityUtils.player("Alice", gameId);
        Entity p2 = EntityUtils.player("Bob", gameId);
        Entity p3 = EntityUtils.player("Charlie", gameId);
        Entity p4 = EntityUtils.player("Dave", gameId);

        game = new Game.Builder()
                .environment(environment)
                .id(gameId)
                .entity(gameEntity)
                .entity(p1)
                .entity(p2)
                .entity(p3)
                .entity(p4)
                .build();

        gameView = game.getView(gameId, GameView.class);
        player1 = game.getView(p1.id(), PlayerView.class);
        player2 = game.getView(p2.id(), PlayerView.class);
        player3 = game.getView(p3.id(), PlayerView.class);
        player4 = game.getView(p4.id(), PlayerView.class);
    }

    @Test
    void shouldFetchPlayersOnReconcile() {
        assertThat(gameView.players()).isNull();

        gameView.reconcile();

        assertThat(gameView.players())
                .hasSize(4)
                .extracting(PlayerView::id)
                .containsExactlyInAnyOrder(player1.id(), player2.id(), player3.id(), player4.id());
    }

    @Test
    void shouldFindPlayerById() {
        assertThat(gameView.player(player1.id())).isSameAs(player1);
        assertThat(gameView.player(player2.id())).isSameAs(player2);
    }

    @Test
    void shouldThrowWhenRandomOrderCalledBeforeReconcile() {
        assertThatThrownBy(() -> gameView.randomOrder())
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldAssignPredatorAndPreyInCircularOrderAndSetActivePlayer() {
        gameView.reconcile();
        gameView.randomOrder();

        List<PlayerView> orderedPlayers = gameView.players();
        assertThat(orderedPlayers).hasSize(4);

        // Active player is the first player in order
        assertThat(gameView.activePlayerId()).isEqualTo(orderedPlayers.get(0).id());

        int count = orderedPlayers.size();
        for (int i = 0; i < count; i++) {
            PlayerView current = orderedPlayers.get(i);
            PlayerView expectedPredator = orderedPlayers.get((i + 1) % count);
            PlayerView expectedPrey = orderedPlayers.get((i - 1 + count) % count);

            assertThat(current.predatorId()).isEqualTo(expectedPredator.id());
            assertThat(current.preyId()).isEqualTo(expectedPrey.id());
            assertThat(current.predator()).isSameAs(expectedPredator);
            assertThat(current.prey()).isSameAs(expectedPrey);

            // Verify circle consistency: predator's prey is current, prey's predator is
            // current
            assertThat(expectedPredator.preyId()).isEqualTo(current.id());
            assertThat(expectedPrey.predatorId()).isEqualTo(current.id());
        }
    }

    @Test
    void shouldThrowWhenOustPlayerIsNull() {
        assertThatThrownBy(() -> gameView.oustPlayer(null))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldOustPlayerWhenOustedIsNotActivePlayer() {
        gameView.reconcile();
        gameView.randomOrder();

        List<PlayerView> ordered = gameView.players();
        PlayerView p0 = ordered.get(0); // active player
        PlayerView p1 = ordered.get(1); // predator of p0, prey of p2
        PlayerView p2 = ordered.get(2); // ousted player (not active)
        PlayerView p3 = ordered.get(3); // predator of p2, prey of p0

        // P2's predator is P3, prey is P1
        assertThat(p2.predatorId()).isEqualTo(p3.id());
        assertThat(p2.preyId()).isEqualTo(p1.id());
        assertThat(p3.victoryPoints()).isEqualTo(0);

        gameView.oustPlayer(p2);

        // P3's prey should now be P1
        assertThat(p3.preyId()).isEqualTo(p1.id());
        assertThat(p3.prey()).isSameAs(p1);

        // P1's predator should now be P3
        assertThat(p1.predatorId()).isEqualTo(p3.id());
        assertThat(p1.predator()).isSameAs(p3);

        // Active player remains P0 because P2 was not active
        assertThat(gameView.activePlayerId()).isEqualTo(p0.id());

        // P3 (predator) receives 1 victory point
        assertThat(p3.victoryPoints()).isEqualTo(1);
    }

    @Test
    void shouldAdvanceActivePlayerWhenActivePlayerIsOusted() {
        gameView.reconcile();
        gameView.randomOrder();

        List<PlayerView> ordered = gameView.players();
        PlayerView active = ordered.get(0);
        PlayerView activePredator = ordered.get(1);
        PlayerView activePrey = ordered.get(ordered.size() - 1);

        assertThat(gameView.activePlayerId()).isEqualTo(active.id());
        assertThat(activePredator.victoryPoints()).isEqualTo(0);

        gameView.oustPlayer(active);

        // Circle is patched
        assertThat(activePredator.preyId()).isEqualTo(activePrey.id());
        assertThat(activePrey.predatorId()).isEqualTo(activePredator.id());

        // Active player shifts to the ousted player's prey
        assertThat(gameView.activePlayerId()).isEqualTo(activePrey.id());

        // Active player's predator receives 1 VP
        assertThat(activePredator.victoryPoints()).isEqualTo(1);
    }

    @Test
    void shouldAwardBonusVictoryPointWhenHeadToHeadOustOccurs() {
        // Setup a 2-player situation where predator == prey
        player1.set(Attributes.PREDATOR, player2.id());
        player1.set(Attributes.PREY, player2.id());
        player2.set(Attributes.PREDATOR, player1.id());
        player2.set(Attributes.PREY, player1.id());
        player1.set(Attributes.VICTORY_POINTS, 2); // already had 2 VP
        gameView.set(Attributes.ACTIVE_PLAYER, player2.id());

        // Player 2 (active) is ousted by Player 1
        gameView.oustPlayer(player2);

        // When predatorId == preyId, predator gets 1 VP + 1 bonus VP = 2 VP
        assertThat(player1.victoryPoints()).isEqualTo(4);

        // Active player advances to prey (which is Player 1)
        assertThat(gameView.activePlayerId()).isEqualTo(player1.id());
    }

    @Test
    void shouldDefaultToUnlockPhase() {
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
    }

    @Test
    void shouldSetAndRetrievePhase() {
        gameView.setPhase(Phase.MASTER);
        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);

        gameView.setPhase(Phase.MINION);
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);

        assertThatThrownBy(() -> gameView.setPhase(null))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldProgressThroughPlayerTurnPhasesAndAdvanceActivePlayerToPrey() {
        gameView.reconcile();
        gameView.randomOrder();

        PlayerView firstActive = gameView.activePlayer();
        PlayerView secondActive = firstActive.prey();
        PlayerView thirdActive = secondActive.prey();

        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);

        // First player's turn phases: UNLOCK -> MASTER -> MINION -> INFLUENCE ->
        // DISCARD
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);
        assertThat(gameView.activePlayer()).isSameAs(firstActive);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);
        assertThat(gameView.activePlayer()).isSameAs(firstActive);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);
        assertThat(gameView.activePlayer()).isSameAs(firstActive);

        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.DISCARD);
        assertThat(gameView.activePlayer()).isSameAs(firstActive);

        // Ending DISCARD phase ends the player's turn: pushes EndOfTurnEvent which
        // advances to next turn
        gameView.nextPhase();
        game.handleAllEvents();
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
        assertThat(gameView.activePlayer()).isSameAs(secondActive);

        // Explicit nextTurn() also advances active player to prey and resets phase to
        // UNLOCK
        gameView.setPhase(Phase.MINION);
        gameView.nextTurn();
        assertThat(gameView.phase()).isEqualTo(Phase.UNLOCK);
        assertThat(gameView.activePlayer()).isSameAs(thirdActive);
    }

    @Test
    void shouldResetActivePlayerMasterActionsWhenMasterPhaseEnds() {
        gameView.setActivePlayer(player1.id());
        player1.set(Attributes.MASTER_ACTIONS, 0);
        player2.set(Attributes.MASTER_ACTIONS, 0);

        // Entering MASTER phase from UNLOCK does not reset master actions
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);
        assertThat(player1.masterActions()).isEqualTo(0);
        assertThat(player2.masterActions()).isEqualTo(0);

        // Ending active player's MASTER phase resets active player's master actions to 1 via trigger
        gameView.nextPhase();
        game.handleAllEvents();
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);
        assertThat(player1.masterActions()).isEqualTo(1);
        assertThat(player2.masterActions()).isEqualTo(0);

        // Transitioning between non-MASTER phases leaves master actions untouched
        player1.set(Attributes.MASTER_ACTIONS, 2);
        gameView.nextPhase();
        game.handleAllEvents();
        assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);
        assertThat(player1.masterActions()).isEqualTo(2);

        // Ending MASTER phase when player has > 1 unused master actions resets to 1 (does not accumulate)
        gameView.setPhase(Phase.MASTER);
        gameView.nextPhase();
        game.handleAllEvents();
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);
        assertThat(player1.masterActions()).isEqualTo(1);
    }

    @Test
    void shouldThrowEngineInvalidArgumentOnNullArguments() {
        assertThatThrownBy(() -> gameView.player(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.setActivePlayer(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.setWindow(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.newGameAction(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.openCancelWindow(null))
                .isInstanceOf(EngineInvalidArgumentException.class);

        assertThatThrownBy(() -> gameView.closeCancelWindow(null))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void shouldCloseCancelWindowImmediatelyWhenCancelOrderIsEmpty() {
        UUID singleGameId = UUID.randomUUID();
        Entity singleGameEntity = EntityUtils.createTestGame(singleGameId);
        Entity aliceEntity = EntityUtils.player("Alice", singleGameId);
        Entity vampEntity = EntityUtils.card("200001", Region.READY, aliceEntity.id());

        Environment singleEnv = Environment.builder()
                .cards(StandardCards.create())
                .views(Views.instance())
                .build();

        Game singleGame = new Game.Builder()
                .environment(singleEnv)
                .id(singleGameId)
                .entity(singleGameEntity)
                .entity(aliceEntity)
                .entity(vampEntity)
                .build();

        GameView singleView = singleGame.view();
        singleView.setActivePlayer(aliceEntity.id());
        singleView.setPhase(Phase.MINION);
        singleView.setWindow(GameWindow.MINION_PHASE_ACTION);

        GameActionView actionView = singleView.newGameAction(ChooseGameAction.builder()
                .gameId(singleGameId)
                .playerId(aliceEntity.id())
                .actionId(StandardGameActions.HUNT)
                .subjectId(vampEntity.id())
                .build());

        assertThat(singleView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);
        assertThat(singleView.priorityPlayerId()).isEmpty();
        assertThat(actionView.state()).isEqualTo(GameActionState.READY);
        assertThat(singleGame.queue().peek())
                .isInstanceOf(GameActionFinalizeEvent.class)
                .isEqualTo(Events.gameActionFinalize(actionView.id()));
    }

    @Test
    void shouldOustPlayerCleanUpControlledEntitiesAttachmentsActionsAndDraws() {
        GameActionDefinition playerBonus = GameActionDefinitionBuilder.create("player_bonus")
                .name("Player Bonus")
                .use()
                .assignable(subject -> subject != null && subject.type() == EntityType.PLAYER)
                .build();
        Card auraCard = CardBuilder.create("900020")
                .name("Ousted Aura")
                .type("Master")
                .attributeEffect(NumericAttributeEffect.delta(Attributes.CAPACITY, 2, "+2 cap"))
                .build();
        Card tableMaster = CardBuilder.create("900021")
                .name("Ousted Table Master")
                .type("Master")
                .providedGameAction("player_bonus")
                .build();

        Card baseCards = StandardCards.create().byId("200001"); // Aabbt Kindred (capacity 4)
        Card otherCard = StandardCards.create().byId("100001");
        Map<String, Card> customCards = new HashMap<>();
        customCards.put("200001", baseCards);
        customCards.put("100001", otherCard);
        customCards.put("900020", auraCard);
        customCards.put("900021", tableMaster);

        Environment customEnv = Environment.builder()
                .cards(new CardsRepository(customCards))
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(
                        StandardGameActions.drawCard(),
                        StandardGameActions.discardCard(),
                        playerBonus)))
                .build();

        UUID gId = UUID.randomUUID();
        Entity gEntity = EntityUtils.createTestGame(gId);
        Entity p1E = EntityUtils.player("Alice", gId);
        Entity p2E = EntityUtils.player("Bob", gId);
        Entity p3E = EntityUtils.player("Charlie", gId);

        Entity oustedVampE = EntityUtils.card("200001", Region.READY, p2E.id());
        Entity survivorVampE = EntityUtils.card("200001", Region.READY, p1E.id());
        Entity oustedAuraE = EntityUtils.card("900020", Region.IN_PLAY, p2E.id());
        Entity survivorAttachE = EntityUtils.card("100001", Region.IN_PLAY, p1E.id());
        Entity bobAttachOnVampE = EntityUtils.card("100001", Region.IN_PLAY, p2E.id());
        Entity oustedProvidedMasterE = EntityUtils.card("900021", Region.IN_PLAY, p2E.id());
        Entity oustedHandE = Entity.builder().type(EntityType.CARD).attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.HAND).attribute(Attributes.OWNER, p2E.id())
                .attribute(Attributes.CONTROLLER, p2E.id()).attribute(Attributes.INDEX, 0).build();
        Entity oustedLibE = Entity.builder().type(EntityType.CARD).attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.LIBRARY).attribute(Attributes.OWNER, p2E.id())
                .attribute(Attributes.CONTROLLER, p2E.id()).attribute(Attributes.INDEX, 0).build();
        Entity oustedCryptE = Entity.builder().type(EntityType.CARD).attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.CRYPT).attribute(Attributes.OWNER, p2E.id())
                .attribute(Attributes.CONTROLLER, p2E.id()).attribute(Attributes.INDEX, 0).build();
        Entity oustedUncontrolledE = Entity.builder().type(EntityType.CARD).attribute(Attributes.CARD_ID, "200001")
                .attribute(Attributes.REGION, Region.UNCONTROLLED).attribute(Attributes.OWNER, p2E.id())
                .attribute(Attributes.CONTROLLER, p2E.id()).attribute(Attributes.INDEX, 0).build();
        Entity oustedAshE = Entity.builder().type(EntityType.CARD).attribute(Attributes.CARD_ID, "100001")
                .attribute(Attributes.REGION, Region.ASH_HEAP).attribute(Attributes.OWNER, p2E.id())
                .attribute(Attributes.CONTROLLER, p2E.id()).attribute(Attributes.INDEX, 0).build();
        Entity oustedContestedE = EntityUtils.card("200001", Region.CONTESTED, p2E.id());

        Game customGame = new Game.Builder()
                .environment(customEnv)
                .id(gId)
                .entity(gEntity)
                .entity(p1E)
                .entity(p2E)
                .entity(p3E)
                .entity(oustedVampE)
                .entity(survivorVampE)
                .entity(oustedAuraE)
                .entity(survivorAttachE)
                .entity(bobAttachOnVampE)
                .entity(oustedProvidedMasterE)
                .entity(oustedHandE)
                .entity(oustedLibE)
                .entity(oustedCryptE)
                .entity(oustedUncontrolledE)
                .entity(oustedAshE)
                .entity(oustedContestedE)
                .build();

        GameView customGameView = customGame.view();
        customGame.reconcile();
        PlayerView alice = customGame.getView(p1E.id(), PlayerView.class);
        PlayerView bob = customGame.getView(p2E.id(), PlayerView.class);
        PlayerView charlie = customGame.getView(p3E.id(), PlayerView.class);
        alice.set(Attributes.PREY, bob.id());
        alice.set(Attributes.PREDATOR, charlie.id());
        bob.set(Attributes.PREY, charlie.id());
        bob.set(Attributes.PREDATOR, alice.id());
        charlie.set(Attributes.PREY, alice.id());
        charlie.set(Attributes.PREDATOR, bob.id());
        customGameView.setActivePlayer(alice.id());

        CardView oustedVamp = customGame.getView(oustedVampE.id(), CardView.class);
        CardView survivorVamp = customGame.getView(survivorVampE.id(), CardView.class);
        CardView oustedAura = customGame.getView(oustedAuraE.id(), CardView.class);
        CardView survivorAttach = customGame.getView(survivorAttachE.id(), CardView.class);
        CardView bobAttachOnVamp = customGame.getView(bobAttachOnVampE.id(), CardView.class);

        survivorVamp.attachView(oustedAura);
        oustedVamp.attachView(survivorAttach);
        oustedVamp.attachView(bobAttachOnVamp);
        assertThat(survivorVamp.capacity()).isEqualTo(6);
        assertThat(alice.gameActions()).extracting(GameActionDefinition::id).contains("player_bonus");

        // Oust Bob (predator = Alice, prey = Charlie)
        customGameView.oustPlayer(bob);

        assertThat(bob.isOusted()).isTrue();
        assertThat(bob.optionalId(Attributes.PREDATOR)).isEmpty();
        assertThat(bob.optionalId(Attributes.PREY)).isEmpty();
        assertThat(alice.victoryPoints()).isEqualTo(1);

        // Ousting an already ousted player fails cleanly
        assertThatThrownBy(() -> customGameView.oustPlayer(bob))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("already ousted");

        // Active players list excludes Bob both immediately and after reconcile
        assertThat(customGameView.players()).containsExactlyInAnyOrder(alice, charlie);
        customGame.reconcile();
        assertThat(customGameView.players()).containsExactlyInAnyOrder(alice, charlie);

        // Non-permanent zones (HAND, LIBRARY, CRYPT, UNCONTROLLED, ASH_HEAP) moved immediately to REMOVED
        for (Entity e : List.of(oustedHandE, oustedLibE, oustedCryptE, oustedUncontrolledE, oustedAshE)) {
            assertThat(customGame.getView(e.id()).region()).isEqualTo(Region.REMOVED);
        }
        assertThat(bob.hand()).isEmpty();
        assertThat(bob.library()).isEmpty();
        assertThat(bob.crypt()).isEmpty();
        assertThat(bob.uncontrolled()).isEmpty();
        assertThat(bob.ashHeap()).isEmpty();

        // Controlled permanents go through async burn -> REMOVED, with attachments queued ahead of host
        List<BurnPermanentEvent> queuedBurns = customGame.queue().stream()
                .filter(BurnPermanentEvent.class::isInstance)
                .map(BurnPermanentEvent.class::cast)
                .toList();
        assertThat(queuedBurns).containsExactlyInAnyOrder(
                Events.burnPermanent(oustedVampE.id(), Region.REMOVED),
                Events.burnPermanent(oustedAuraE.id(), Region.REMOVED),
                Events.burnPermanent(bobAttachOnVampE.id(), Region.REMOVED),
                Events.burnPermanent(survivorAttachE.id(), Region.ASH_HEAP),
                Events.burnPermanent(oustedProvidedMasterE.id(), Region.REMOVED),
                Events.burnPermanent(oustedContestedE.id(), Region.REMOVED));
        assertThat(queuedBurns.indexOf(Events.burnPermanent(bobAttachOnVampE.id(), Region.REMOVED)))
                .isLessThan(queuedBurns.indexOf(Events.burnPermanent(oustedVampE.id(), Region.REMOVED)));
        assertThat(queuedBurns.indexOf(Events.burnPermanent(survivorAttachE.id(), Region.ASH_HEAP)))
                .isLessThan(queuedBurns.indexOf(Events.burnPermanent(oustedVampE.id(), Region.REMOVED)));

        // Process queued BurnPermanentEvents: attachments always finish burning before host permanent
        while (customGame.handleEvent()) {
            if (oustedVamp.region() == Region.REMOVED) {
                assertThat(survivorAttach.region()).isEqualTo(Region.ASH_HEAP);
                assertThat(bobAttachOnVamp.region()).isEqualTo(Region.REMOVED);
            }
        }

        // All permanents controlled by Bob are now REMOVED
        for (Entity e : List.of(oustedVampE, oustedAuraE, bobAttachOnVampE, oustedProvidedMasterE, oustedContestedE)) {
            assertThat(customGame.getView(e.id()).region()).isEqualTo(Region.REMOVED);
        }

        // Bob's aura detached from Alice's vampire, reverting capacity 6 -> 4
        assertThat(survivorVamp.attachedViews()).isEmpty();
        assertThat(oustedAura.attachedToId()).isEmpty();
        assertThat(survivorVamp.capacity()).isEqualTo(4);

        // Alice's card attached to Bob's burned vampire moved to Alice's ash heap with valid index
        assertThat(survivorAttach.attachedToId()).isEmpty();
        assertThat(survivorAttach.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(survivorAttach.index()).isZero();
        assertThat(alice.ashHeap()).containsExactly(survivorAttach);

        // Provided action revoked from surviving players and ousted player
        assertThat(alice.gameActions()).extracting(GameActionDefinition::id).doesNotContain("player_bonus");
        assertThat(bob.gameActions()).extracting(GameActionDefinition::id).doesNotContain("player_bonus");

        // DrawToHandSizeEvent is a no-op for an ousted player
        bob.set(Attributes.HAND_SIZE, 7);
        customGame.queue().push(Events.drawToHandsize(bob.id()));
        while (customGame.handleEvent()) {
            // drain
        }
        assertThat(bob.hand()).isEmpty();
    }

    @Test
    void shouldSynchronizeGameWindowOnPhaseChangesAndBlockNextPhaseWhenMandatoryActionsRemain() {
        gameView.reconcile();
        gameView.randomOrder();

        PlayerView active = gameView.activePlayer();
        PlayerView nonActive = active.prey();

        gameView.setPhase(Phase.UNLOCK);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.UNLOCK_PHASE);
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MASTER);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MASTER_PHASE);
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.MINION_PHASE_ACTION);

        // Non-active player having a 0-blood ready unlocked vampire does not block active player's MINION phase end
        Entity nonActiveVamp = EntityUtils.card("200001", Region.READY, nonActive.id());
        nonActiveVamp.set(Attributes.BLOOD, "0");
        game.registerEntity(nonActiveVamp);
        assertThat(gameView.hasMandatoryGameActions()).isFalse();

        // Active player having a 0-blood ready unlocked vampire triggers mandatory HUNT and blocks nextPhase()
        Entity activeVamp = EntityUtils.card("200001", Region.READY, active.id());
        activeVamp.set(Attributes.BLOOD, "0");
        game.registerEntity(activeVamp);
        assertThat(gameView.hasMandatoryGameActions()).isTrue();
        assertThatThrownBy(gameView::nextPhase)
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("mandatory game actions remain");
        assertThat(gameView.phase()).isEqualTo(Phase.MINION);

        // Once the vampire gains blood, mandatory requirement clears and nextPhase() succeeds
        activeVamp.set(Attributes.BLOOD, "1");
        assertThat(gameView.hasMandatoryGameActions()).isFalse();
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.INFLUENCE);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.INFLUENCE_PHASE);
        gameView.nextPhase();
        assertThat(gameView.phase()).isEqualTo(Phase.DISCARD);
        assertThat(gameView.currentWindow()).isEqualTo(GameWindow.DISCARD_PHASE);
    }

    @Test
    void shouldTrackClampAndConsumeNextInfluenceTransfers() {
        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(1);

        assertThat(gameView.consumeNextInfluenceTransfers()).isEqualTo(1);
        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(2);

        assertThat(gameView.consumeNextInfluenceTransfers()).isEqualTo(2);
        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(3);

        assertThat(gameView.consumeNextInfluenceTransfers()).isEqualTo(3);
        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(4);

        assertThat(gameView.consumeNextInfluenceTransfers()).isEqualTo(4);
        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(4);

        gameView.set(Attributes.NEXT_INFLUENCE_TRANSFERS, 0);
        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(1);

        gameView.set(Attributes.NEXT_INFLUENCE_TRANSFERS, 9);
        assertThat(gameView.nextInfluenceTransfers()).isEqualTo(4);
    }

    @Test
    void shouldFailFastOnMandatoryCurrentActionWhenAbsent() {
        assertThatThrownBy(() -> gameView.mandatoryCurrentAction())
                .isInstanceOf(net.vekn.vtes.exceptions.EngineNoSuchElementException.class)
                .hasMessageContaining("No active action");
        assertThatThrownBy(() -> gameView.mandatoryCurrentCombat())
                .isInstanceOf(net.vekn.vtes.exceptions.EngineNoSuchElementException.class)
                .hasMessageContaining("No active combat");
        assertThatThrownBy(() -> gameView.mandatoryCurrentReferendum())
                .isInstanceOf(net.vekn.vtes.exceptions.EngineNoSuchElementException.class)
                .hasMessageContaining("No active referendum");
        assertThatThrownBy(() -> gameView.recordActionLog(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("actionView is null");
        assertThatThrownBy(() -> gameView.enrichActionLogFromArguments(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("actionView is null");
        assertThatThrownBy(() -> MarkerLifetimes.expireAll(null, net.vekn.vtes.enums.MarkerLifetime.ACTION_END))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("Game is null");
        assertThatThrownBy(() -> MarkerLifetimes.expireAll(game, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("MarkerLifetime is null");
        assertThatThrownBy(() -> MarkerLifetimes.expireForPlayer(game, net.vekn.vtes.enums.MarkerLifetime.ACTION_END, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("PlayerId is null");
        assertThatThrownBy(() -> MarkerLifetimes.expireForOwner(game, net.vekn.vtes.enums.MarkerLifetime.ACTION_END, null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("OwnerId is null");
    }
}
