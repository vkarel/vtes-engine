package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Integration tests for combat continuation cards at {@link CombatStep#END_OF_COMBAT}:
 * 101507 Psyche!, 101950 Telepathic Tracking, 101595 Relentless Reaper, and
 * 101405 Pocket Out of Time.
 */
class CombatContinuationCardsTest {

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
        if (playerId.equals(t.bob().id())) {
            return t.bobExt();
        }
        return t.carolExt();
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
        int guard = 0;
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentCombat().isEmpty()
                && guard++ < 20) {
            ActionView act = t.game().view().currentAction().orElseThrow();
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            if (act.state() == net.vekn.vtes.enums.ActionState.BLOCK_ATTEMPT && act.blockingMinionId().isPresent()) {
                if (imp.equals(act.actingPlayerId()) && act.intercept() >= act.stealth()) {
                    t.game().input().receive(extFor(t, imp),
                            net.vekn.vtes.messages.DeclareBlocked.builder()
                                    .gameId(t.game().id()).playerId(imp).build());
                } else if (act.canPlayerCeaseBlock(imp)) {
                    t.game().input().receive(extFor(t, imp),
                            net.vekn.vtes.messages.CeaseBlock.builder()
                                    .gameId(t.game().id()).playerId(imp).build());
                } else {
                    t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                            .gameId(t.game().id()).playerId(imp).build());
                }
            } else {
                t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                        .gameId(t.game().id()).playerId(imp).build());
            }
            t.game().handleAllEvents();
        }
    }

    private static void passCombatUntilStep(Table t, CombatStep targetStep) {
        int guard = 0;
        while (t.game().view().currentCombat().isPresent()
                && t.game().view().currentCombat().get().step() != targetStep
                && guard++ < 20) {
            CombatView cur = t.game().view().currentCombat().orElseThrow();
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    private static void finishEndOfCombat(Table t, UUID expectedCombatId) {
        int guard = 0;
        while (t.game().view().currentCombat()
                .filter(c -> expectedCombatId.equals(c.id()))
                .isPresent()
                && guard++ < 10) {
            CombatView cur = t.game().view().currentCombat().orElseThrow();
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    private static CombatView startBlockedBleedCombatWithFormOfMist(Table t, CardView actor, CardView blocker) {
        CardView form = spawnHandCard(t, t.alice(), "100771");
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(actor.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        passAllActionImpulse(t);

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        passCombatUntilStep(t, CombatStep.CHOOSE_STRIKES);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100771_3").subjectId(actor.id()).providerId(form.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        passCombatUntilStep(t, CombatStep.END_OF_COMBAT);
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(combat.continueActionAfterCombat()).isTrue();
        return combat;
    }

    @Test
    void psycheQueuesNewCombatCancelsFormOfMistAndBlocksSecondQueue() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 5);
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView blocker = spawnMinion(t, t.bob(), "201803", 5);
        blocker.set(Disciplines.CELERITY, "SUPERIOR");
        CardView psyche1 = spawnHandCard(t, t.bob(), "101507");
        CardView psyche2 = spawnHandCard(t, t.bob(), "101507");

        CombatView firstCombat = startBlockedBleedCombatWithFormOfMist(t, actor, blocker);
        UUID firstCombatId = firstCombat.id();

        // Alice passes impulse in END_OF_COMBAT -> Bob gets impulse
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        // Bob plays Psyche! [CEL] -> queues new combat and cancels Form of Mist's after-combat effect
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101507_2").subjectId(blocker.id()).providerId(psyche1.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(StandardGameActions.hasQueuedCombat(t.game())).isTrue();
        assertThat(firstCombat.continueActionAfterCombat()).isFalse();

        // Cannot queue another combat while one is already queued
        assertThatThrownBy(() -> t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101507_2").subjectId(blocker.id()).providerId(psyche2.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Finish END_OF_COMBAT -> new combat launches immediately, Form of Mist did not burn blood or continue action
        finishEndOfCombat(t, firstCombatId);
        CombatView secondCombat = t.game().view().currentCombat().orElseThrow();
        assertThat(secondCombat.id()).isNotEqualTo(firstCombatId);
        assertThat(StandardGameActions.hasQueuedCombat(t.game())).isFalse();
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void telepathicTrackingStartsNewRoundIgnoringQueuedCombatAndCancelsFormOfMist() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 5);
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView blocker = spawnMinion(t, t.bob(), "201803", 5);
        blocker.set(Disciplines.CELERITY, "SUPERIOR");
        blocker.set(Disciplines.AUSPEX, "SUPERIOR");
        CardView psyche = spawnHandCard(t, t.bob(), "101507");
        CardView telepathic = spawnHandCard(t, t.bob(), "101950");

        CombatView combat = startBlockedBleedCombatWithFormOfMist(t, actor, blocker);

        // Pass to Bob, Bob plays Psyche! [CEL] to queue a combat
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101507_2").subjectId(blocker.id()).providerId(psyche.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        // Alice passes impulse back to Bob so Bob can play Telepathic Tracking [AUS]
        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        // Even with a combat already queued, Telepathic Tracking [AUS] starts a new round!
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101950_2").subjectId(blocker.id()).providerId(telepathic.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.impulsePlayerId()).contains(t.alice().id());
        assertThat(combat.continueActionAfterCombat()).isFalse();
        assertThat(blocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(StandardGameActions.hasQueuedCombat(t.game())).isTrue();
    }

    @Test
    void relentlessReaperBurnsBloodStartsNewRoundAndCancelsFormOfMist() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 5);
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView blocker = spawnMinion(t, t.bob(), "201803", 5);
        blocker.set(Disciplines.THANATOSIS, "SUPERIOR");
        CardView reaper = spawnHandCard(t, t.bob(), "101595");

        CombatView combat = startBlockedBleedCombatWithFormOfMist(t, actor, blocker);

        t.game().input().receive(t.aliceExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("101595_3").subjectId(blocker.id()).providerId(reaper.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.continueActionAfterCombat()).isFalse();
        assertThat(blocker.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void pocketOutOfTimeQueuesCombatCancelsFormOfMistAndPersistsForAction() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 5);
        actor.set(Disciplines.PROTEAN, "SUPERIOR");
        actor.set(Disciplines.TEMPORIS, "SUPERIOR");
        CardView blocker = spawnMinion(t, t.bob(), "201803", 5);
        CardView pocket = spawnHandCard(t, t.alice(), "101405");

        CombatView firstCombat = startBlockedBleedCombatWithFormOfMist(t, actor, blocker);
        UUID firstCombatId = firstCombat.id();

        // Alice plays Pocket Out of Time [TEM] at END_OF_COMBAT -> burns 1 blood, queues combat, cancels Form of Mist
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101405_4").subjectId(actor.id()).providerId(pocket.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(firstCombat.continueActionAfterCombat()).isFalse();
        assertThat(StandardGameActions.hasQueuedCombat(t.game())).isTrue();

        finishEndOfCombat(t, firstCombatId);
        CombatView secondCombat = t.game().view().currentCombat().orElseThrow();
        UUID secondCombatId = secondCombat.id();
        assertThat(secondCombatId).isNotEqualTo(firstCombatId);

        // Play through second combat to END_OF_COMBAT
        passCombatUntilStep(t, CombatStep.CHOOSE_STRIKES);
        t.game().input().receive(t.aliceExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        passCombatUntilStep(t, CombatStep.END_OF_COMBAT);

        // After the second combat ends, Alice can use Pocket Out of Time's ongoing ability to queue a 3rd combat
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.POCKET_OUT_OF_TIME_QUEUE_COMBAT)
                .subjectId(actor.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(StandardGameActions.hasQueuedCombat(t.game())).isTrue();

        finishEndOfCombat(t, secondCombatId);
        CombatView thirdCombat = t.game().view().currentCombat().orElseThrow();
        assertThat(thirdCombat.id()).isNotEqualTo(secondCombatId);
    }
}
