package net.vekn.vtes.triggers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Constants;
import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.cards.Card;
import net.vekn.vtes.cards.CardBuilder;
import net.vekn.vtes.cards.Cards;
import net.vekn.vtes.cards.CardsRepository;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.definitions.GameActionDefinitionBuilder;
import net.vekn.vtes.effects.definitions.GameActionDefinitionsRepository;
import net.vekn.vtes.enums.EntityType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.GameView;
import net.vekn.vtes.views.MinionView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

import static org.assertj.core.api.Assertions.assertThat;

class TriggersIntegrationTest {

    private static void linkPlayers(PlayerView... ordered) {
        for (int i = 0; i < ordered.length; i++) {
            PlayerView current = ordered[i];
            PlayerView prey = ordered[(i + 1) % ordered.length];
            PlayerView predator = ordered[(i - 1 + ordered.length) % ordered.length];
            current.set(Attributes.PREY, prey.id());
            current.set(Attributes.PREDATOR, predator.id());
        }
    }

    @Test
    void shouldExecuteBuiltInPlayerPhaseTriggersAndNextTurnOrderAsynchronously() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);
        Entity vampE = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.LOCKED, "true")
                .attribute(Attributes.BLOOD, "5")
                .attribute(Attributes.INDEX, 0)
                .build();

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of()))
                .views(Views.instance())
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .entity(vampE)
                .build();

        GameView gv = game.view();
        PlayerView alice = gv.player(aliceE.id());
        PlayerView bob = gv.player(bobE.id());
        gv.reconcile();
        linkPlayers(alice, bob);
        gv.setActivePlayer(alice.id());

        List<String> observedTransitions = new ArrayList<>();
        gv.registerTrigger(Trigger.create(
                alice.id(),
                alice.id(),
                alice.id(),
                TriggerDefinitionBuilder.create("record_discard_end")
                        .onPhaseEnd(Phase.DISCARD)
                        .effect((g, t, ctx) -> observedTransitions.add("END:" + ctx.phase() + ":" + ctx.subjectId()))
                        .build()));
        gv.registerTrigger(Trigger.create(
                bob.id(),
                bob.id(),
                bob.id(),
                TriggerDefinitionBuilder.create("record_unlock_begin")
                        .onPhaseBegin(Phase.UNLOCK)
                        .effect((g, t, ctx) -> observedTransitions.add("BEGIN:" + ctx.phase() + ":" + ctx.subjectId()))
                        .build()));

        // MASTER -> MINION queues PHASE_END(MASTER, Alice) -> refills Alice's master actions
        alice.set(Attributes.MASTER_ACTIONS, 0);
        gv.setPhase(Phase.MASTER);
        gv.setPhase(Phase.MINION);
        assertThat(alice.masterActions()).isZero();
        game.handleAllEvents();
        assertThat(alice.masterActions()).isEqualTo(Constants.MASTER_PHASE_ACTIONS);

        // MINION -> INFLUENCE grants Alice her opening turn's 1 transfer asynchronously
        alice.set(Attributes.TRANSFERS, 0);
        gv.setPhase(Phase.INFLUENCE);
        assertThat(alice.transfers()).isZero();
        game.handleAllEvents();
        assertThat(alice.transfers()).isEqualTo(Constants.INITIAL_INFLUENCE_TRANSFERS);
        assertThat(gv.nextInfluenceTransfers()).isEqualTo(2);

        // INFLUENCE -> DISCARD grants Alice 1 discard phase action asynchronously; nextTurn fires PHASE_END before PHASE_BEGIN
        alice.set(Attributes.DISCARD_ACTIONS, 0);
        gv.setPhase(Phase.DISCARD);
        assertThat(alice.discardActions()).isZero();
        game.handleAllEvents();
        assertThat(alice.discardActions()).isEqualTo(Constants.DISCARD_PHASE_ACTIONS);
        observedTransitions.clear();
        gv.set(Attributes.EDGE_UNLOCK_USED, true);
        gv.nextTurn();
        assertThat(gv.activePlayerId()).isEqualTo(bob.id());
        assertThat(gv.phase()).isEqualTo(Phase.UNLOCK);
        game.handleAllEvents();

        assertThat(observedTransitions).containsExactly(
                "END:DISCARD:" + alice.id(),
                "BEGIN:UNLOCK:" + bob.id());
        assertThat(gv.isEdgeUnlockUsed()).isFalse();

        // Next turn back to Alice unlocks Alice's locked minion via async UNLOCK trigger
        gv.nextTurn();
        assertThat(vampE.get(Attributes.LOCKED)).isEqualTo("true");
        game.handleAllEvents();
        assertThat(vampE.get(Attributes.LOCKED)).isEqualTo("false");
    }

    @Test
    void shouldOrderSimultaneousTriggersInTurnOrderAndRevalidateBeforeExecuting() {
        List<String> executionOrder = new ArrayList<>();
        AtomicInteger dynamicGate = new AtomicInteger(1);

        Card firstCard = CardBuilder.create("990101")
                .name("Phase Opener")
                .type("Master")
                .trigger(TriggerDefinitionBuilder.create()
                        .onPhaseEnd(Phase.MASTER)
                        .matchSubject(false)
                        .effect((g, t, ctx) -> executionOrder.add("phase_end:" + t.controllerId())))
                .build();

        Card victimCard = CardBuilder.create("990102")
                .name("Victim Card")
                .type("Master")
                .trigger(TriggerDefinitionBuilder.create()
                        .onPhaseEnd(Phase.MASTER)
                        .matchSubject(false)
                        .effect((g, t, ctx) -> executionOrder.add("victim_should_not_run")))
                .build();

        Card gatedCard = CardBuilder.create("990103")
                .name("Gated Card")
                .type("Master")
                .trigger(TriggerDefinitionBuilder.create()
                        .onPhaseEnd(Phase.MASTER)
                        .matchSubject(false)
                        .condition((g, t) -> dynamicGate.get() > 0)
                        .effect((g, t, ctx) -> executionOrder.add("gated_should_not_run")))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);
        Entity charlieE = EntityUtils.player("Charlie", gameId);

        Entity aliceCardE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.CARD_ID, "990101")
                .attribute(Attributes.INDEX, 0)
                .build();
        Entity bobCardE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, bobE.id())
                .attribute(Attributes.CONTROLLER, bobE.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.CARD_ID, "990101")
                .attribute(Attributes.INDEX, 0)
                .build();
        Entity charlieVictimE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, charlieE.id())
                .attribute(Attributes.CONTROLLER, charlieE.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.CARD_ID, "990102")
                .attribute(Attributes.INDEX, 0)
                .build();
        Entity bobGatedE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, bobE.id())
                .attribute(Attributes.CONTROLLER, bobE.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.CARD_ID, "990103")
                .attribute(Attributes.INDEX, 1)
                .build();

        // Active player's first trigger invalidates Charlie's victim (by burning it) and Bob's gated trigger
        Card saboteurCard = CardBuilder.create("990104")
                .name("Saboteur")
                .type("Master")
                .trigger(TriggerDefinitionBuilder.create()
                        .onPhaseEnd(Phase.MASTER)
                        .matchSubject(false)
                        .effect((g, t, ctx) -> {
                            executionOrder.add("saboteur:" + aliceE.id());
                            g.getView(charlieVictimE.id()).moveTo(Region.ASH_HEAP);
                            dynamicGate.set(0);
                        }))
                .build();
        Entity aliceSaboteurE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.CARD_ID, "990104")
                .attribute(Attributes.INDEX, 1)
                .build();

        Cards cards = new CardsRepository(Map.of(
                firstCard.id(), firstCard,
                victimCard.id(), victimCard,
                gatedCard.id(), gatedCard,
                saboteurCard.id(), saboteurCard));
        Game game = new Game.Builder()
                .environment(Environment.builder().cards(cards).views(Views.instance()).build())
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .entity(charlieE)
                .entity(bobCardE)
                .entity(charlieVictimE)
                .entity(bobGatedE)
                .build();

        GameView gv = game.view();
        gv.reconcile();
        linkPlayers(gv.player(aliceE.id()), gv.player(bobE.id()), gv.player(charlieE.id()));
        // Register Alice's saboteur before Alice's phase_end card to verify insertion-order tie-breaking
        game.registerEntity(aliceSaboteurE);
        game.registerEntity(aliceCardE);
        gv.setActivePlayer(bobE.id());
        gv.setPhase(Phase.MASTER);
        game.handleAllEvents();
        executionOrder.clear();

        // Make Alice active player: turn order is Alice -> Bob -> Charlie
        // (even though Bob/Charlie's entities were registered earlier)
        gv.setActivePlayer(aliceE.id());
        gv.setPhase(Phase.MINION);
        game.handleAllEvents();

        assertThat(executionOrder).containsExactly(
                "saboteur:" + aliceE.id(),
                "phase_end:" + aliceE.id(),
                "phase_end:" + bobE.id());
    }

    @Test
    void shouldPreserveDeterministicTriggersAcrossJsonSaveLoadAndCardLifecycle() {
        List<String> events = new ArrayList<>();

        Card levelCard = CardBuilder.create("990201")
                .name("FameLike")
                .type("Master")
                .trigger(TriggerDefinitionBuilder.create()
                        .id("fame_inf")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST_CONTROLLER)
                        .effectLevel(Attributes.EFFECT_LEVEL_INFERIOR)
                        .condition((g, t) -> t.source(g)
                                .flatMap(net.vekn.vtes.views.View::attachedTo)
                                .map(host -> host.optionalEnum(Attributes.REGION, Region.class, null) == Region.TORPOR)
                                .orElse(false))
                        .effect((g, t, ctx) -> events.add("host_torpor:" + ctx.subjectId()))
                        .build())
                .trigger(TriggerDefinitionBuilder.create()
                        .id("fame_sup")
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .effectLevel(Attributes.EFFECT_LEVEL_SUPERIOR)
                        .effect((g, t, ctx) -> events.add("sup_fired"))
                        .build())
                .build();

        Card selfCard = CardBuilder.create("990202")
                .name("Smiling Jack Like")
                .type("Master")
                .trigger(TriggerDefinitionBuilder.create()
                        .onPhaseBegin(Phase.UNLOCK)
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((g, t, ctx) -> events.add("smiling:" + ctx.subjectId())))
                .build();

        Cards cards = new CardsRepository(Map.of(
                levelCard.id(), levelCard,
                selfCard.id(), selfCard));
        Environment env = Environment.builder().cards(cards).views(Views.instance()).build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);
        Entity bobVampE = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, bobE.id())
                .attribute(Attributes.CONTROLLER, bobE.id())
                .attribute(Attributes.REGION, Region.TORPOR)
                .attribute(Attributes.INDEX, 0)
                .build();
        Entity fameHandE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.REGION, Region.HAND)
                .attribute(Attributes.CARD_ID, "990201")
                .attribute(Attributes.EFFECT_LEVEL, Attributes.EFFECT_LEVEL_INFERIOR)
                .attribute(Attributes.INDEX, 0)
                .build();
        Entity jackE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.CARD_ID, "990202")
                .attribute(Attributes.INDEX, 0)
                .build();

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .entity(bobVampE)
                .entity(fameHandE)
                .entity(jackE)
                .build();

        GameView gv = game.view();
        linkPlayers(gv.player(aliceE.id()), gv.player(bobE.id()));
        gv.setActivePlayer(bobE.id());

        // Fame in HAND has no active triggers yet; Jack in IN_PLAY has SELF-scoped trigger
        assertThat(gv.triggersBySource(fameHandE.id())).isEmpty();
        assertThat(gv.triggersBySource(jackE.id())).hasSize(1);
        assertThat(gv.triggersBySource(jackE.id()).getFirst().subjectId()).isEqualTo(jackE.id());

        // Move Fame to IN_PLAY attached to Bob's vampire in TORPOR
        CardView fameView = game.getView(fameHandE.id(), CardView.class);
        fameView.moveTo(Region.IN_PLAY);
        game.getView(bobVampE.id()).attachView(fameView);

        assertThat(gv.triggersBySource(fameHandE.id())).hasSize(1);
        Trigger fameTrigger = gv.triggersBySource(fameHandE.id()).getFirst();
        assertThat(fameTrigger.definition().id()).isEqualTo("fame_inf");
        assertThat(fameTrigger.subjectId()).isEqualTo(bobE.id());

        // Round-trip JSON save/load + reconcile preserves exact deterministic trigger IDs without mutating entities
        String jsonBefore = game.toJson();
        Game reloaded = new Game.Builder().environment(env).fromJson(jsonBefore).build();
        reloaded.reconcile();
        assertThat(reloaded.view().triggersBySource(fameHandE.id()))
                .extracting(Trigger::id)
                .containsExactly(fameTrigger.id());

        // Enter Bob's UNLOCK phase on reloaded game -> both Fame (inferior, ATTACHED_HOST_CONTROLLER) and Jack fire
        reloaded.view().setPhase(Phase.UNLOCK);
        reloaded.handleAllEvents();
        assertThat(events).containsExactlyInAnyOrder("host_torpor:" + bobE.id(), "smiling:" + bobE.id());

        // Contesting Fame removes its trigger cleanly; uncontesting restores it
        fameView.contest();
        assertThat(gv.triggersBySource(fameHandE.id())).isEmpty();
        fameView.moveTo(Region.IN_PLAY);
        assertThat(gv.triggersBySource(fameHandE.id())).hasSize(1);

        // Moving host out of play or detaching revokes ATTACHED_HOST_CONTROLLER trigger
        game.getView(bobVampE.id()).detachView(fameView);
        assertThat(gv.triggersBySource(fameHandE.id())).isEmpty();

        // Re-attach, then contest host -> revokes attached trigger
        game.getView(bobVampE.id()).attachView(fameView);
        assertThat(gv.triggersBySource(fameHandE.id())).hasSize(1);
        game.getView(bobVampE.id()).contest();
        assertThat(gv.triggersBySource(fameHandE.id())).isEmpty();
        game.getView(bobVampE.id()).moveTo(Region.TORPOR);
        assertThat(gv.triggersBySource(fameHandE.id())).hasSize(1);

        // Ousting Bob removes Bob's player triggers and triggers whose subject is Bob
        gv.oustPlayer(gv.player(bobE.id()));
        assertThat(gv.triggersBySource(bobE.id())).isEmpty();
        assertThat(gv.triggersBySubject(bobE.id())).isEmpty();
        gv.reconcile();
        assertThat(gv.triggersBySource(bobE.id())).isEmpty();

        // Burning Jack removes its trigger
        game.getView(jackE.id()).moveTo(Region.ASH_HEAP);
        assertThat(gv.triggersBySource(jackE.id())).isEmpty();
    }

    @Test
    void shouldDistributeOpeningInfluenceTransfersAcrossFivePlayersAndCapAtFour() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        List<Entity> playerEntities = List.of(
                EntityUtils.player("P1", gameId),
                EntityUtils.player("P2", gameId),
                EntityUtils.player("P3", gameId),
                EntityUtils.player("P4", gameId),
                EntityUtils.player("P5", gameId));

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of()))
                .views(Views.instance())
                .build();
        Game.Builder builder = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity);
        playerEntities.forEach(builder::entity);
        Game game = builder.build();

        GameView gv = game.view();
        PlayerView[] players = playerEntities.stream()
                .map(e -> gv.player(e.id()))
                .toArray(PlayerView[]::new);
        linkPlayers(players);
        gv.setActivePlayer(players[0].id());

        List<Integer> expectedGrants = List.of(1, 2, 3, 4, 4, 4, 4);
        for (int turn = 0; turn < expectedGrants.size(); turn++) {
            PlayerView active = players[turn % players.length];
            assertThat(gv.activePlayerId()).isEqualTo(active.id());
            gv.setPhase(Phase.INFLUENCE);
            game.handleAllEvents();
            assertThat(active.transfers()).isEqualTo(expectedGrants.get(turn));
            gv.setPhase(Phase.DISCARD);
            gv.nextTurn();
            game.handleAllEvents();
        }
    }

    @Test
    void shouldRampOpeningInfluenceTransfersToFourInTwoPlayerGameAndSurviveSerialization() {
        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);

        Environment env = Environment.builder()
                .cards(new CardsRepository(Map.of()))
                .views(Views.instance())
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .build();

        GameView gv = game.view();
        PlayerView alice = gv.player(aliceE.id());
        PlayerView bob = gv.player(bobE.id());
        linkPlayers(alice, bob);
        gv.setActivePlayer(alice.id());

        // Turn 1: Alice -> 1
        gv.setPhase(Phase.INFLUENCE);
        game.handleAllEvents();
        assertThat(alice.transfers()).isEqualTo(1);
        gv.setPhase(Phase.DISCARD);
        gv.nextTurn();
        game.handleAllEvents();

        // Turn 2: Bob -> 2
        gv.setPhase(Phase.INFLUENCE);
        game.handleAllEvents();
        assertThat(bob.transfers()).isEqualTo(2);
        gv.setPhase(Phase.DISCARD);
        gv.nextTurn();
        game.handleAllEvents();

        // Save and reload mid-ramp -> next transfer grant must still be 3
        String saved = game.toJson();
        Game reloaded = new Game.Builder().environment(env).fromJson(saved).build();
        reloaded.reconcile();
        GameView reloadedGv = reloaded.view();
        PlayerView reloadedAlice = reloadedGv.player(aliceE.id());
        PlayerView reloadedBob = reloadedGv.player(bobE.id());
        assertThat(reloadedGv.nextInfluenceTransfers()).isEqualTo(3);
        assertThat(reloadedGv.activePlayerId()).isEqualTo(reloadedAlice.id());

        // Turn 3: Alice -> 3
        reloadedGv.setPhase(Phase.INFLUENCE);
        reloaded.handleAllEvents();
        assertThat(reloadedAlice.transfers()).isEqualTo(3);
        reloadedGv.setPhase(Phase.DISCARD);
        reloadedGv.nextTurn();
        reloaded.handleAllEvents();

        // Turn 4: Bob -> 4
        reloadedGv.setPhase(Phase.INFLUENCE);
        reloaded.handleAllEvents();
        assertThat(reloadedBob.transfers()).isEqualTo(4);
        reloadedGv.setPhase(Phase.DISCARD);
        reloadedGv.nextTurn();
        reloaded.handleAllEvents();

        // Turn 5: Alice -> 4 (capped at 4 until end of game)
        reloadedGv.setPhase(Phase.INFLUENCE);
        reloaded.handleAllEvents();
        assertThat(reloadedAlice.transfers()).isEqualTo(4);
    }

    @Test
    void shouldClearHuntingGroundCountersAtUnlockPhaseEndCapMinionBloodAndEnforceProviderUsability() {
        Card providerCard = CardBuilder.create("990201")
                .name("Test Hunting Ground")
                .type("Master")
                .providedGameAction("hg_test_use")
                .build();
        Card vampCard = CardBuilder.create("990202")
                .name("Test Vampire")
                .type("Vampire")
                .capacity(4)
                .build();
        Card capModCard = CardBuilder.create("990203")
                .name("Capacity Boost")
                .type("Master")
                .attributeEffect(Attributes.CAPACITY, 1)
                .build();

        GameActionDefinition providerGated = GameActionDefinitionBuilder.create("hg_test_use")
                .name("Use Test HG")
                .use()
                .assignable(v -> v != null && v.type() == EntityType.PLAYER)
                .usable((game, provider, subject) -> provider != null
                        && provider.optionalInteger(Attributes.HUNTING_GROUND_USED, 0) == 0)
                .evaluate((game, av) -> av.provider().ifPresent(p -> p.set(Attributes.HUNTING_GROUND_USED, 1)))
                .build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);
        Entity minionE = Entity.builder()
                .type(EntityType.MINION)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.CARD_ID, "990202")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.BLOOD, "3")
                .attribute(Attributes.HUNTING_GROUND_BLOOD_GAINED, "1")
                .build();
        Entity readyCardVampE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.CARD_ID, "990202")
                .attribute(Attributes.REGION, Region.READY)
                .attribute(Attributes.INDEX, 0)
                .attribute(Attributes.BLOOD, "3")
                .build();
        Entity uncontrolledCardVampE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.CARD_ID, "990202")
                .attribute(Attributes.REGION, Region.UNCONTROLLED)
                .attribute(Attributes.INDEX, 0)
                .attribute(Attributes.BLOOD, "2")
                .build();
        Entity hgE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.CARD_ID, "990201")
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.INDEX, 0)
                .attribute(Attributes.HUNTING_GROUND_USED, "1")
                .build();
        Entity capModE = Entity.builder()
                .type(EntityType.CARD)
                .attribute(Attributes.OWNER, aliceE.id())
                .attribute(Attributes.CONTROLLER, aliceE.id())
                .attribute(Attributes.CARD_ID, "990203")
                .attribute(Attributes.REGION, Region.IN_PLAY)
                .attribute(Attributes.INDEX, 1)
                .build();

        Cards cards = new CardsRepository(Map.of(
                "990201", providerCard,
                "990202", vampCard,
                "990203", capModCard));
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(new GameActionDefinitionsRepository(List.of(providerGated)))
                .build();
        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .entity(minionE)
                .entity(readyCardVampE)
                .entity(uncontrolledCardVampE)
                .entity(hgE)
                .entity(capModE)
                .build();
        game.reconcile();

        GameView gv = game.view();
        PlayerView alice = gv.player(aliceE.id());
        PlayerView bob = gv.player(bobE.id());
        linkPlayers(alice, bob);
        gv.setActivePlayer(alice.id());

        // Capped MinionView blood gain (base capacity 4, then +1 with attached modifier = 5)
        MinionView minion = game.getView(minionE.id(), MinionView.class);
        assertThat(minion.gainBlood(0)).isZero();
        assertThat(minion.gainBlood(3)).isEqualTo(1);
        assertThat(minion.blood()).isEqualTo(4);
        assertThat(minion.gainBlood(1)).isZero();
        minion.attachView(game.getView(capModE.id()));
        assertThat(minion.gainBlood(3)).isEqualTo(1);
        assertThat(minion.blood()).isEqualTo(5);

        // CardView: ready in-play vampire caps at capacity; uncontrolled card does not cap
        CardView readyCardVamp = game.getView(readyCardVampE.id(), CardView.class);
        assertThat(readyCardVamp.gainBlood(5)).isEqualTo(1);
        assertThat(readyCardVamp.blood()).isEqualTo(4);
        CardView uncCardVamp = game.getView(uncontrolledCardVampE.id(), CardView.class);
        assertThat(uncCardVamp.gainBlood(4)).isEqualTo(4);
        assertThat(uncCardVamp.blood()).isEqualTo(6);

        // Provider-gated action is hidden while HUNTING_GROUND_USED == 1
        assertThat(alice.usableGameActions()).isEmpty();
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> gv.newGameAction(ChooseGameAction.builder()
                        .gameId(game.id())
                        .playerId(alice.id())
                        .providerId(hgE.id())
                        .actionId("hg_test_use")
                        .build()))
                .isInstanceOf(RuntimeException.class);

        // Transitioning UNLOCK -> MASTER automatically removes temporary HG counters
        gv.setPhase(Phase.MASTER);
        game.handleAllEvents();
        assertThat(minion.optionalInteger(Attributes.HUNTING_GROUND_BLOOD_GAINED)).isEmpty();
        assertThat(game.getView(hgE.id()).optionalInteger(Attributes.HUNTING_GROUND_USED)).isEmpty();
        assertThat(alice.usableGameActions()).extracting(GameActionDefinition::id).containsExactly("hg_test_use");

        // Invoking the provider-gated action succeeds now and marks the provider again
        gv.newGameAction(ChooseGameAction.builder()
                .gameId(game.id())
                .playerId(alice.id())
                .providerId(hgE.id())
                .actionId("hg_test_use")
                .build());
        game.handleAllEvents();
        assertThat(game.getView(hgE.id()).optionalInteger(Attributes.HUNTING_GROUND_USED)).contains(1);
        assertThat(alice.usableGameActions()).isEmpty();
    }

    @Test
    void shouldDispatchMinionLeaveReadyCardBurnedAndCardLeavePlayTriggersWithMetadata() {
        List<String> log = new ArrayList<>();

        Card watcherCard = CardBuilder.create("990401")
                .name("Leave Ready Watcher")
                .type("Master")
                .trigger(TriggerDefinitionBuilder.create("watch_leave_ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((g, t, ctx) -> log.add("leave_ready:"
                                + ctx.fromRegion().orElse(null) + "->" + ctx.toRegion().orElse(null)
                                + ":" + ctx.previousControllerId().orElse(null))))
                .trigger(TriggerDefinitionBuilder.create("watch_burned")
                        .onCardBurned()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(false)
                        .effect((g, t, ctx) -> log.add("burned:"
                                + ctx.subjectId() + ":" + ctx.previousControllerId().orElse(null))))
                .trigger(TriggerDefinitionBuilder.create("watch_self_leave")
                        .onCardLeavePlay()
                        .subjectScope(TriggerSubjectScope.SELF)
                        .matchSubject(true)
                        .effect((g, t, ctx) -> log.add("self_left_play:" + ctx.subjectId())))
                .build();

        Card attachedContract = CardBuilder.create("990402")
                .name("Attached Leave Ready Contract")
                .type("Master")
                .trigger(TriggerDefinitionBuilder.create("attached_leave_ready")
                        .onMinionLeaveReady()
                        .subjectScope(TriggerSubjectScope.ATTACHED_HOST)
                        .matchSubject(true)
                        .effect((g, t, ctx) -> t.source(g).ifPresent(src -> {
                            log.add("attached_fired:" + ctx.toRegion().orElse(null));
                            src.attachedTo().ifPresent(host -> host.detachView(src));
                            src.moveTo(Region.ASH_HEAP);
                        })))
                .build();

        Card dummyVamp = CardBuilder.create("990403")
                .name("Test Vampire")
                .type("Vampire")
                .capacity(4)
                .build();

        Cards cards = new CardsRepository(Map.of(
                watcherCard.id(), watcherCard,
                attachedContract.id(), attachedContract,
                dummyVamp.id(), dummyVamp));
        Environment env = Environment.builder().cards(cards).views(Views.instance()).build();

        UUID gameId = UUID.randomUUID();
        Entity gameEntity = EntityUtils.createTestGame(gameId);
        Entity aliceE = EntityUtils.player("Alice", gameId);
        Entity bobE = EntityUtils.player("Bob", gameId);
        Entity watcherE = EntityUtils.card("990401", Region.IN_PLAY, aliceE.id(), aliceE.id());
        Entity contractE = EntityUtils.card("990402", Region.IN_PLAY, aliceE.id(), aliceE.id());
        Entity bobMinionE = EntityUtils.card("990403", Region.READY, bobE.id(), bobE.id());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameEntity)
                .entity(aliceE)
                .entity(bobE)
                .entity(watcherE)
                .entity(contractE)
                .entity(bobMinionE)
                .build();
        game.reconcile();
        linkPlayers(game.view().player(aliceE.id()), game.view().player(bobE.id()));
        game.view().setActivePlayer(aliceE.id());

        net.vekn.vtes.views.View bobMinion = game.getView(bobMinionE.id());
        net.vekn.vtes.views.View contract = game.getView(contractE.id());
        net.vekn.vtes.views.View watcher = game.getView(watcherE.id());
        bobMinion.attachView(contract);
        game.reconcile();

        // 1. Burning host via View.burn() queues attachment burn before host burn:
        //    attached MINION_LEAVE_READY fires once before attachment is torn down,
        //    then watcher's MINION_LEAVE_READY and CARD_BURNED fire once for the host.
        bobMinion.burn();
        game.handleAllEvents();

        assertThat(contract.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobMinion.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(log).containsExactly(
                "attached_fired:ASH_HEAP",
                "leave_ready:READY->ASH_HEAP:" + bobE.id(),
                "burned:" + bobMinionE.id() + ":" + bobE.id());

        // 2. Burning the watcher itself fires its own CARD_LEAVE_PLAY trigger before leaving play
        log.clear();
        watcher.burn();
        game.handleAllEvents();
        assertThat(watcher.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(log).containsExactly("self_left_play:" + watcherE.id());

        // 3. Re-entering READY and moving to TORPOR fires MINION_LEAVE_READY with toRegion=TORPOR
        log.clear();
        watcher.moveTo(Region.IN_PLAY);
        bobMinion.moveTo(Region.READY);
        game.reconcile();
        game.queue().push(Events.changeMinionRegion(bobMinion.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        game.handleAllEvents();
        assertThat(log).containsExactly("leave_ready:READY->TORPOR:" + bobE.id());
    }
}
