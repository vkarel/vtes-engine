package net.vekn.vtes.cards;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Batch V5HL-2 (remaining library cards from V5 Hecata and V5 Lasombra):
 * 102291 Pit of Contemplation, 102290 The Gate of Acheron, 101215 Puppet Master.
 */
class V5HecataLasombraBatch2Test {

    private record Table(
            Environment env,
            Game game,
            PlayerView alice,
            UUID aliceExt,
            PlayerView bob,
            UUID bobExt,
            PlayerView carol,
            UUID carolExt) {
    }

    private static Table createThreePlayerTable() {
        Cards cards = StandardCards.create();
        Environment env = Environment.builder()
                .cards(cards)
                .views(Views.instance())
                .gameActionDefinitions(StandardGameActions.create(cards))
                .actionDefinitions(StandardGameActions.actionDefinitions(cards))
                .actionEffectDefinitions(StandardGameActions.actionEffectDefinitions(cards))
                .referendumDefinitions(StandardGameActions.referendumDefinitions(cards))
                .combatEffectDefinitions(StandardGameActions.combatEffectDefinitions(cards))
                .build();
        UUID gameId = UUID.randomUUID();
        Entity gameE = EntityUtils.createTestGame(gameId);
        gameE.set(Attributes.ROUND, "1");
        gameE.set(Attributes.PHASE, Phase.MINION.name());
        gameE.set(Attributes.GAME_WINDOW, GameWindow.MINION_PHASE_ACTION.name());

        UUID aliceExt = UUID.randomUUID();
        UUID bobExt = UUID.randomUUID();
        UUID carolExt = UUID.randomUUID();
        Entity aliceE = EntityUtils.player("Alice", gameId, aliceExt);
        Entity bobE = EntityUtils.player("Bob", gameId, bobExt);
        Entity carolE = EntityUtils.player("Carol", gameId, carolExt);
        aliceE.set(Attributes.POOL, "20");
        bobE.set(Attributes.POOL, "20");
        carolE.set(Attributes.POOL, "20");
        aliceE.set(Attributes.HAND_SIZE, "7");
        bobE.set(Attributes.HAND_SIZE, "7");
        carolE.set(Attributes.HAND_SIZE, "7");
        aliceE.set(Attributes.PREY, bobE.id().toString());
        aliceE.set(Attributes.PREDATOR, carolE.id().toString());
        bobE.set(Attributes.PREY, carolE.id().toString());
        bobE.set(Attributes.PREDATOR, aliceE.id().toString());
        carolE.set(Attributes.PREY, aliceE.id().toString());
        carolE.set(Attributes.PREDATOR, bobE.id().toString());
        gameE.set(Attributes.ACTIVE_PLAYER, aliceE.id().toString());

        Game game = new Game.Builder()
                .environment(env)
                .id(gameId)
                .entity(gameE)
                .entity(aliceE)
                .entity(bobE)
                .entity(carolE)
                .build();
        game.reconcile();

        return new Table(
                env,
                game,
                game.getView(aliceE.id(), PlayerView.class),
                aliceExt,
                game.getView(bobE.id(), PlayerView.class),
                bobExt,
                game.getView(carolE.id(), PlayerView.class),
                carolExt);
    }

    private static CardView spawnMinion(Table t, PlayerView owner, String cardId, int blood) {
        Entity e = EntityUtils.card(cardId, Region.READY, owner.id(), owner.id());
        e.set(Attributes.BLOOD, String.valueOf(blood));
        e.set(Attributes.LOCKED, "false");
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), CardView.class);
    }

    private static CardView spawnHandCard(Table t, PlayerView owner, String cardId) {
        Entity e = EntityUtils.card(cardId, Region.HAND, owner.id(), owner.id());
        e.set(Attributes.INDEX, "0");
        t.game().registerEntity(e);
        t.game().reconcile();
        return t.game().getView(e.id(), CardView.class);
    }

    private static UUID extFor(Table t, UUID playerId) {
        if (playerId.equals(t.alice().id())) {
            return t.aliceExt();
        }
        return playerId.equals(t.bob().id()) ? t.bobExt() : t.carolExt();
    }

    private static void passCancelWindow(Table t) {
        int guard = 0;
        while ((t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW
                || t.game().view().currentWindow() == GameWindow.PAY_COST)
                && guard++ < 12) {
            if (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
                UUID prio = t.game().view().priorityPlayerId().orElse(null);
                if (prio == null) {
                    break;
                }
                t.game().queue().push(Events.passCancelPriority(prio));
                t.game().handleAllEvents();
            } else if (t.game().view().currentWindow() == GameWindow.PAY_COST) {
                UUID prio = t.game().view().priorityPlayerId().orElse(t.alice().id());
                t.game().input().receive(extFor(t, prio), ChooseGameAction.builder()
                        .gameId(t.game().id())
                        .playerId(prio)
                        .actionId(StandardGameActions.PAY_REMAINING_COST)
                        .subjectId(prio)
                        .build());
                t.game().handleAllEvents();
            }
        }
    }

    private static void passAllActionImpulse(Table t) {
        for (int i = 0; i < 12; i++) {
            ActionView current = t.game().view().currentAction().orElse(null);
            if (current == null || t.game().view().currentGameAction().isPresent()) {
                return;
            }
            UUID imp = current.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            if (current.state() == net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS
                    && current.canPlayerDeclineBlocks(imp)) {
                t.game().input().receive(extFor(t, imp), net.vekn.vtes.messages.DeclineBlocks.builder()
                        .gameId(t.game().id()).playerId(imp).build());
            } else {
                t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                        .gameId(t.game().id()).playerId(imp).build());
            }
            t.game().handleAllEvents();
        }
    }

    @Test
    void pitOfContemplationEntersWithCounterGainsCountersBanishesAndBurns() {
        Table t = createThreePlayerTable();
        CardView hecata1 = spawnMinion(t, t.alice(), "201725", 8);
        CardView hecata2 = spawnMinion(t, t.alice(), "201737", 6);
        CardView preyVamp = spawnMinion(t, t.bob(), "201717", 3); // cap 3
        CardView pit = spawnHandCard(t, t.alice(), "102291");

        // Hecata plays Pit of Contemplation at +1 stealth
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102291")
                .subjectId(hecata1.id())
                .providerId(pit.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        passAllActionImpulse(t);

        assertThat(pit.isInPlay()).isTrue();
        assertThat(pit.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Add 3 counters via Hecata +1 stealth action
        for (int i = 0; i < 3; i++) {
            hecata2.set(Attributes.LOCKED, false);
            t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                    .gameId(t.game().id())
                    .playerId(t.alice().id())
                    .actionId("102291:add_counter")
                    .subjectId(hecata2.id())
                    .providerId(pit.id())
                    .build());
            t.game().handleAllEvents();
            passCancelWindow(t);
            assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
            passAllActionImpulse(t);
        }
        assertThat(pit.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(4);

        // During Alice's next unlock phase, burn Pit to move preyVamp (cap 3 < 4) to uncontrolled
        t.game().view().nextTurn(); // Bob
        t.game().view().nextTurn(); // Carol
        t.game().view().nextTurn(); // Alice UNLOCK
        assertThat(t.game().view().phase()).isEqualTo(Phase.UNLOCK);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102291:unlock_banish")
                .subjectId(t.alice().id())
                .providerId(pit.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(preyVamp.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(pit.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(preyVamp.region()).isEqualTo(Region.UNCONTROLLED);

        // Also verify directed burn action on a fresh table
        Table t2 = createThreePlayerTable();
        spawnMinion(t2, t2.alice(), "201725", 8);
        CardView bobVamp = spawnMinion(t2, t2.bob(), "201803", 5);
        CardView pit2 = spawnHandCard(t2, t2.alice(), "102291");
        pit2.moveTo(Region.IN_PLAY);
        pit2.set(Attributes.COUNTERS, 1);
        t2.game().view().set(Attributes.ACTIVE_PLAYER, t2.bob().id());
        t2.game().reconcile();

        t2.game().input().receive(t2.bobExt(), ChooseGameAction.builder()
                .gameId(t2.game().id())
                .playerId(t2.bob().id())
                .actionId("102291:burn")
                .subjectId(bobVamp.id())
                .providerId(pit2.id())
                .build());
        t2.game().handleAllEvents();
        passCancelWindow(t2);
        passAllActionImpulse(t2);
        assertThat(pit2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void gateOfAcheronTicksAddsCountersPunishesPreyAndCanBeBurned() {
        Table t = createThreePlayerTable();
        CardView hecataCap6 = spawnMinion(t, t.alice(), "201737", 6);
        CardView hecataCap3 = spawnMinion(t, t.alice(), "201717", 3);
        CardView gate = spawnHandCard(t, t.alice(), "102290");

        // Bob has 2 library cards in Ash Heap
        Entity bobLib1 = EntityUtils.card("100644", Region.ASH_HEAP, t.bob().id(), t.bob().id());
        bobLib1.set(Attributes.INDEX, "0");
        Entity bobLib2 = EntityUtils.card("100644", Region.ASH_HEAP, t.bob().id(), t.bob().id());
        bobLib2.set(Attributes.INDEX, "1");
        t.game().registerEntity(bobLib1);
        t.game().registerEntity(bobLib2);
        t.game().reconcile();

        // Play Gate of Acheron at +1 stealth
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102290")
                .subjectId(hecataCap6.id())
                .providerId(gate.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        passAllActionImpulse(t);
        assertThat(gate.isInPlay()).isTrue();
        assertThat(gate.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Hecata cap < 4 cannot add counter; Hecata cap >= 4 can
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102290:add_counter")
                .subjectId(hecataCap3.id())
                .providerId(gate.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        hecataCap6.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102290:add_counter")
                .subjectId(hecataCap6.id())
                .providerId(gate.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);
        assertThat(gate.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);

        // Prey (Bob) unlock phase: 2 counters mandatory -> Bob chooses 1 ash heap card to remove + 1 pool to burn
        t.game().view().nextTurn(); // Bob UNLOCK
        t.game().handleAllEvents();
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        assertThatThrownBy(() -> t.game().view().nextPhase())
                .isInstanceOf(EngineInvalidArgumentException.class);
        int bobPoolBefore = t.bob().pool();

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("102290:resolve_unlock")
                .subjectId(t.bob().id())
                .providerId(gate.id())
                .build());
        t.game().handleAllEvents();
        var gateSpec = (net.vekn.vtes.client.ArgumentPromptSpec.NumberRangeSpec) t.game().view()
                .currentGameAction().orElseThrow().argumentPromptSpec().orElseThrow();
        assertThat(gateSpec.min()).isEqualTo(0);
        assertThat(gateSpec.max()).isEqualTo(2);
        assertThat(gateSpec.splitTotal()).isEqualTo(2);
        assertThat(gateSpec.leftLabel()).isEqualTo("pool");
        assertThat(gateSpec.rightLabel()).isEqualTo("cards");
        t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .argumentName(Attributes.AMOUNT)
                .value("1")
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();
        long removedCount = t.game().views()
                .filter(v -> t.bob().id().equals(v.ownerId()) && v.region() == Region.REMOVED)
                .count();
        assertThat(removedCount).isEqualTo(1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // Advance to Alice's unlock phase: mandatory unlock action adds 1 counter (2 -> 3)
        t.game().view().nextTurn(); // Carol
        t.game().handleAllEvents();
        t.game().view().nextTurn(); // Alice UNLOCK
        t.game().handleAllEvents();
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102290:unlock_counter")
                .subjectId(t.alice().id())
                .providerId(gate.id())
                .build());
        t.game().handleAllEvents();
        assertThat(gate.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();

        // Directed burn action burns The Gate of Acheron
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.carol().id());
        t.game().view().setPhase(Phase.MINION);
        CardView carolVamp = spawnMinion(t, t.carol(), "201803", 5);
        t.game().input().receive(t.carolExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.carol().id())
                .actionId("102290:burn")
                .subjectId(carolVamp.id())
                .providerId(gate.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);
        assertThat(gate.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void puppetMasterBleedsAtInferiorAndStealsYoungerVampireAtSuperior() {
        // [dom] bleed with +2 bleed
        Table tInf = createThreePlayerTable();
        CardView actorInf = spawnMinion(tInf, tInf.alice(), "201800", 6);
        actorInf.set(Disciplines.DOMINATE, "INFERIOR");
        CardView pmInf = spawnHandCard(tInf, tInf.alice(), "101215");

        int bobPoolBefore = tInf.bob().pool();
        tInf.game().input().receive(tInf.aliceExt(), ChooseGameAction.builder()
                .gameId(tInf.game().id())
                .playerId(tInf.alice().id())
                .actionId("101215")
                .subjectId(actorInf.id())
                .providerId(pmInf.id())
                .build());
        tInf.game().handleAllEvents();
        passCancelWindow(tInf);
        passAllActionImpulse(tInf);
        assertThat(actorInf.blood()).isEqualTo(4);
        assertThat(tInf.bob().pool()).isEqualTo(bobPoolBefore - 3);

        // [DOM] attach to younger vampire, prevent unlock, then burn on next minion phase to take control until end of turn
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 7);
        actor.set(Attributes.CAPACITY, 7);
        actor.set(Disciplines.DOMINATE, "SUPERIOR");
        CardView victim = spawnMinion(t, t.bob(), "201803", 4);
        victim.set(Attributes.CAPACITY, 4);
        CardView pm = spawnHandCard(t, t.alice(), "101215");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101215_2")
                .subjectId(actor.id())
                .providerId(pm.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(victim.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(pm.isInPlay()).isTrue();
        assertThat(pm.controllerId()).isEqualTo(t.alice().id());
        assertThat(pm.attachedTo()).contains(victim);
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(pm.optionalBoolean(Attributes.PUPPET_MASTER_ARMED, false)).isFalse();

        // Cannot burn in the same minion phase
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101215:take_control")
                .subjectId(t.alice().id())
                .providerId(pm.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Bob's unlock phase: victim does NOT unlock
        t.game().view().nextTurn(); // Bob UNLOCK
        t.game().handleAllEvents();
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Carol's turn -> Alice's next turn: Puppet Master becomes armed at unlock phase
        t.game().view().nextTurn(); // Carol
        t.game().handleAllEvents();
        t.game().view().nextTurn(); // Alice UNLOCK
        t.game().handleAllEvents();
        assertThat(pm.optionalBoolean(Attributes.PUPPET_MASTER_ARMED, false)).isTrue();

        // Alice's minion phase: mandatory take_control blocks ending the phase until burned
        t.game().view().setPhase(Phase.MINION);
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        assertThatThrownBy(() -> t.game().view().nextPhase())
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101215:take_control")
                .subjectId(t.alice().id())
                .providerId(pm.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();
        assertThat(pm.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(victim.controllerId()).isEqualTo(t.alice().id());

        // End of Alice's turn: control returns to Bob
        t.game().view().nextTurn(); // Bob
        assertThat(victim.controllerId()).isEqualTo(t.bob().id());
    }

    @Test
    void constantRevolutionTicksPunishesOtherMethuselahsAndCanBeBurnedForOnePool() {
        Table t = createThreePlayerTable();
        CardView anarch = spawnMinion(t, t.alice(), "201800", 5);
        anarch.set(Attributes.SECT, Sect.ANARCH.name());
        CardView revolution = spawnHandCard(t, t.alice(), "100416");

        // Bob has 2 cards in hand; Carol has 0 cards in hand
        spawnHandCard(t, t.bob(), "100644");
        spawnHandCard(t, t.bob(), "100644");

        // Anarch plays Constant Revolution at +1 stealth
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100416")
                .subjectId(anarch.id())
                .providerId(revolution.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        passAllActionImpulse(t);
        assertThat(revolution.isInPlay()).isTrue();
        assertThat(revolution.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // Bob's unlock phase: 1 counter mandatory; Bob burns 1 random hand card (no replacement, 0 pool)
        t.game().view().nextTurn(); // Bob UNLOCK
        t.game().handleAllEvents();
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        assertThatThrownBy(() -> t.game().view().nextPhase())
                .isInstanceOf(EngineInvalidArgumentException.class);
        int bobPoolBefore = t.bob().pool();

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100416:resolve_unlock")
                .subjectId(t.bob().id())
                .providerId(revolution.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .argumentName(Attributes.AMOUNT)
                .value("1")
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();
        assertThat(t.bob().hand()).hasSize(1);
        assertThat(t.bob().ashHeap()).hasSize(1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);

        // Carol's unlock phase: 0 hand cards -> mandatory unlock action lets Carol choose order, burning 1 pool
        int carolPoolBefore = t.carol().pool();
        t.game().view().nextTurn(); // Carol UNLOCK
        t.game().handleAllEvents();
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.game().input().receive(t.carolExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.carol().id())
                .actionId("100416:resolve_unlock")
                .subjectId(t.carol().id())
                .providerId(revolution.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.carolExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.carol().id())
                .argumentName(Attributes.AMOUNT)
                .value("0")
                .build());
        t.game().handleAllEvents();
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 1);
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();

        // Alice's unlock phase: mandatory unlock action adds 1 counter (1 -> 2)
        t.game().view().nextTurn(); // Alice UNLOCK
        t.game().handleAllEvents();
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100416:unlock_counter")
                .subjectId(t.alice().id())
                .providerId(revolution.id())
                .build());
        t.game().handleAllEvents();
        assertThat(revolution.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();

        // Bob's next unlock phase: 2 counters mandatory, 1 card left in hand -> burn 1 hand card + 1 pool
        t.game().view().nextTurn(); // Bob UNLOCK
        t.game().handleAllEvents();
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100416:resolve_unlock")
                .subjectId(t.bob().id())
                .providerId(revolution.id())
                .build());
        t.game().handleAllEvents();
        var revSpec2 = (net.vekn.vtes.client.ArgumentPromptSpec.NumberRangeSpec) t.game().view()
                .currentGameAction().orElseThrow().argumentPromptSpec().orElseThrow();
        assertThat(revSpec2.min()).isEqualTo(0);
        assertThat(revSpec2.max()).isEqualTo(1);
        assertThat(revSpec2.splitTotal()).isEqualTo(2);
        assertThat(revSpec2.leftLabel()).isEqualTo("pool");
        assertThat(revSpec2.rightLabel()).isEqualTo("cards");
        t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .argumentName(Attributes.AMOUNT)
                .value("1")
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(t.bob().hand()).isEmpty();
        assertThat(t.bob().ashHeap()).hasSize(2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // Bob's minion phase: directed burn action costs 1 pool and burns Constant Revolution
        t.game().view().setPhase(Phase.MINION);
        CardView bobVamp = spawnMinion(t, t.bob(), "201803", 5);
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100416:burn")
                .subjectId(bobVamp.id())
                .providerId(revolution.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(revolution.region()).isEqualTo(Region.ASH_HEAP);
    }
}
