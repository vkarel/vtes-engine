package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.Views;

/**
 * Integration tests for Batch V5Bru-1 (V5 Brujah preconstructed deck):
 * 101532 Quickness, 101239 Monkey Wrench, 102218 Bait and Switch,
 * 101772 Show of Force, 100052 The Anarch Free Press.
 */
class V5BrujahTest {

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
            t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    private static void passAllActionImpulseUntilState(Table t, ActionState targetState) {
        int guard = 0;
        while (t.game().view().currentAction().isPresent()
                && t.game().view().currentAction().get().state() != targetState
                && t.game().view().currentCombat().isEmpty()
                && guard++ < 20) {
            ActionView act = t.game().view().currentAction().orElseThrow();
            UUID imp = act.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    private static void enterBlockedBleedCombat(Table t, CardView actor, CardView blocker) {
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
    }

    @Test
    void quicknessGrantsLimitedAndUnlimitedAdditionalStrikeOncePerRound() {
        Table t = createThreePlayerTable();
        CardView brujah = spawnMinion(t, t.alice(), "201800", 5);
        brujah.set(Disciplines.CELERITY, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView q1 = spawnHandCard(t, t.alice(), "101532");
        CardView q2 = spawnHandCard(t, t.alice(), "101532");

        enterBlockedBleedCombat(t, brujah, opp);
        CombatView combat = t.game().view().currentCombat().orElseThrow();

        // Superior [CEL]: +1 unlimited additional strike in BEFORE_RANGE
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101532_2").subjectId(brujah.id()).providerId(q1.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(combat.additionalStrikes(brujah.id())).isEqualTo(1);
        assertThat(combat.limitedAdditionalStrikeUsed(brujah.id())).isFalse();

        // Bob passes impulse back to Alice
        t.game().input().receive(t.bobExt(), PassCombatImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        // Cannot play a second Quickness in the same round
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101532").subjectId(brujah.id()).providerId(q2.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void monkeyWrenchPaysVariableBloodForLimitedBleedBonus() {
        Table t = createThreePlayerTable();
        CardView anarch = spawnMinion(t, t.alice(), "201800", 5);
        anarch.set(Attributes.SECT, Sect.ANARCH.name());
        CardView wrench = spawnHandCard(t, t.alice(), "101239");

        int bobPoolBefore = t.bob().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(anarch.id()).build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101239").subjectId(anarch.id()).providerId(wrench.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.AMOUNT).value("3").build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(anarch.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(action.bleedAmount()).isEqualTo(4);

        passAllActionImpulse(t);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 4);
    }

    @Test
    void baitAndSwitchLocksBaronAndRedirectsBleedAfterBlocksDeclined() {
        Table t = createThreePlayerTable();
        CardView bleeder = spawnMinion(t, t.alice(), "201800", 5);
        CardView baron = spawnMinion(t, t.bob(), "201803", 5);
        baron.set(Attributes.TITLE, Title.BARON.name());
        CardView bait = spawnHandCard(t, t.bob(), "102218");

        int carolPoolBefore = t.carol().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(bleeder.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        // Bob and Carol decline blocks -> BLOCKS_DECLINED
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.DeclineBlocks.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        passAllActionImpulseUntilState(t, ActionState.BLOCKS_DECLINED);
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.state()).isEqualTo(ActionState.BLOCKS_DECLINED);

        // Alice passes impulse in BLOCKS_DECLINED -> Bob plays Bait and Switch targeting Carol
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .actionId("102218").subjectId(baron.id()).providerId(bait.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .argumentName(Attributes.TARGET_PLAYER).value(t.carol().id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(baron.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.targetPlayerId()).contains(t.carol().id());
        assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);

        passAllActionImpulse(t);
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 1);
    }

    @Test
    void showOfForceBleedsAndGrantsStrengthWhenBlockedInRoundOne() {
        Table t = createThreePlayerTable();
        CardView brujah = spawnMinion(t, t.alice(), "201800", 5);
        brujah.set(Disciplines.POTENCE, "SUPERIOR");
        brujah.set(Disciplines.PRESENCE, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView show = spawnHandCard(t, t.alice(), "101772");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("101772_2").subjectId(brujah.id()).providerId(show.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.bleedAmount()).isEqualTo(3);

        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(opp.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();
        passAllActionImpulse(t);

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        int baseStrength = combat.effectiveStrength(brujah.id());

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.SHOW_OF_FORCE_STRENGTH_SUP)
                .subjectId(brujah.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(combat.effectiveStrength(brujah.id())).isEqualTo(baseStrength + 2);
    }

    @Test
    void anarchFreePressGrantsInterceptAndAddsBloodAfterAnarchHunt() {
        Table t = createThreePlayerTable();
        CardView anarch = spawnMinion(t, t.alice(), "201800", 3);
        anarch.set(Attributes.SECT, Sect.ANARCH.name());
        CardView press = spawnHandCard(t, t.alice(), "100052");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        int poolBefore = t.alice().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100052").subjectId(t.alice().id()).providerId(press.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(press.isInPlay()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

        // Anarch hunts successfully -> follow-up prompt locks Press to add +1 blood (total +2)
        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.HUNT).subjectId(anarch.id()).build());
        t.game().handleAllEvents();
        passAllActionImpulse(t);

        assertThat(t.game().view().currentGameAction())
                .isPresent()
                .get()
                .satisfies(ga -> assertThat(ga.definition().id())
                        .isEqualTo(StandardGameActions.ANARCH_FREE_PRESS_HUNT));
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.ANARCH_FREE_PRESS_CHOICE).value("YES").build());
        t.game().handleAllEvents();
        passAllActionImpulse(t);

        assertThat(press.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(anarch.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // Unlock press and anarch and test +1 intercept reaction (Carol is Alice's predator)
        press.set(Attributes.LOCKED, false);
        anarch.set(Attributes.LOCKED, false);
        CardView carolMinion = spawnMinion(t, t.carol(), "201803", 5);
        carolMinion.set(Attributes.STEALTH, 1);
        t.game().view().setActivePlayer(t.carol().id());
        t.game().input().receive(t.carolExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.carol().id())
                .actionId(StandardGameActions.BLEED).subjectId(carolMinion.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.carolExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.carol().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).minionId(anarch.id()).build());
        t.game().handleAllEvents();

        ActionView act = t.game().view().currentAction().orElseThrow();
        int interceptBefore = act.intercept();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100052:intercept").subjectId(anarch.id()).providerId(press.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(press.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(act.intercept()).isEqualTo(interceptBefore + 1);
    }

    @Test
    void carfaxAbbeyFeedsOneAnarchOrTwoWithReadyBaron() {
        Table t = createThreePlayerTable();
        CardView anarch1 = spawnMinion(t, t.alice(), "201800", 2);
        anarch1.set(Attributes.SECT, Sect.ANARCH.name());
        CardView anarch2 = spawnMinion(t, t.alice(), "201803", 2);
        anarch2.set(Attributes.SECT, Sect.ANARCH.name());
        CardView carfax = spawnHandCard(t, t.alice(), "100297");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100297").subjectId(t.alice().id()).providerId(carfax.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(carfax.isInPlay()).isTrue();

        // Without a ready Baron, Carfax feeds 1 Anarch
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100297_2").subjectId(t.alice().id()).providerId(carfax.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(anarch1.id().toString()).build());
        t.game().handleAllEvents();
        assertThat(anarch1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Second feed is blocked without a ready Baron
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100297_2").subjectId(t.alice().id()).providerId(carfax.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // With a ready Baron, Carfax can feed a second Anarch in the same unlock phase
        anarch1.set(Attributes.TITLE, Title.BARON.name());
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100297_2").subjectId(t.alice().id()).providerId(carfax.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(anarch2.id().toString()).build());
        t.game().handleAllEvents();
        assertThat(anarch2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void frontalAssaultEntersCombatGainsPoolOnPreyTorporAndBurnsInInfluencePhase() {
        Table t = createThreePlayerTable();
        CardView brujah = spawnMinion(t, t.alice(), "201800", 5);
        CardView preyMinion1 = spawnMinion(t, t.bob(), "201803", 5);
        CardView preyMinion2 = spawnMinion(t, t.bob(), "201804", 5);
        CardView frontal = spawnHandCard(t, t.alice(), "100794");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100794").subjectId(t.alice().id()).providerId(frontal.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(frontal.isInPlay()).isTrue();

        // Minion enters combat with prey's minion via Frontal Assault
        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100794:enter_combat").subjectId(brujah.id()).providerId(frontal.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(preyMinion1.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);
        assertThat(t.game().view().currentCombat()).isPresent();
        t.game().view().currentCombat().ifPresent(CombatView::enterEndOfCombat);
        while (t.game().view().currentCombat().isPresent()) {
            CombatView c = t.game().view().currentCombat().orElseThrow();
            UUID imp = c.impulsePlayerId().orElseThrow();
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        // When ready prey minion goes to torpor, Alice gains 1 pool
        int alicePoolBefore = t.alice().pool();
        t.game().queue().push(Events.changeMinionRegion(preyMinion1.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 1);

        // Entering INFLUENCE phase burns Frontal Assault and burns 1 pool per remaining ready prey minion (1)
        t.game().view().setPhase(Phase.INFLUENCE);
        t.game().handleAllEvents();
        assertThat(frontal.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore);
    }

    @Test
    void heroicMightGrantsStrengthStrikesAndBurnsInTorpor() {
        Table t = createThreePlayerTable();
        CardView brujah = spawnMinion(t, t.alice(), "201800", 6);
        brujah.set(Disciplines.POTENCE, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        Entity eqE = EntityUtils.card("100001", Region.IN_PLAY, t.bob().id(), t.bob().id());
        t.game().registerEntity(eqE);
        CardView eq = t.game().getView(eqE.id(), CardView.class);
        opp.attachView(eq);
        t.game().reconcile();

        CardView heroic = spawnHandCard(t, t.alice(), "100913");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100913_2").subjectId(brujah.id()).providerId(heroic.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);

        assertThat(heroic.isInPlay()).isTrue();
        assertThat(brujah.attachedViews()).contains(heroic);
        assertThat(brujah.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Combat: +2 strength at superior and can strike: burn equipment & strike: 2R
        brujah.set(Attributes.LOCKED, false);
        enterBlockedBleedCombat(t, brujah, opp);
        CombatView combat = t.game().view().currentCombat().orElseThrow();
        assertThat(combat.effectiveStrength(brujah.id())).isEqualTo(3);

        // Pass BEFORE_RANGE to CHOOSE_STRIKES
        while (t.game().view().currentCombat().isPresent()
                && t.game().view().currentCombat().get().step() != CombatStep.CHOOSE_STRIKES) {
            UUID imp = combat.impulsePlayerId().orElseThrow();
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100913:burn_equipment").subjectId(brujah.id()).providerId(heroic.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id())
                .kind(net.vekn.vtes.enums.StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        while (t.game().view().currentCombat().isPresent()) {
            CombatView c = t.game().view().currentCombat().orElseThrow();
            UUID imp = c.impulsePlayerId().orElseThrow();
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        assertThat(eq.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Entering torpor burns Heroic Might
        t.game().queue().push(Events.changeMinionRegion(brujah.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(heroic.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void carversMeatPackingPlacesHostageBlocksRescueAddsBloodAndBurnsCounters() {
        Table t = createThreePlayerTable();
        CardView rescuer = spawnMinion(t, t.alice(), "201800", 5);
        CardView smallVamp = spawnMinion(t, t.bob(), "201803", 3);
        smallVamp.set(Attributes.CAPACITY, 3);
        CardView carvers = spawnHandCard(t, t.alice(), "100303");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100303").subjectId(t.alice().id()).providerId(carvers.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(carvers.isInPlay()).isTrue();

        // Small vampire goes to torpor -> gets 1 hostage counter
        t.game().queue().push(Events.changeMinionRegion(smallVamp.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t.game().handleAllEvents();
        assertThat(smallVamp.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0)).isEqualTo(1);

        // Cannot rescue or diablerize while hostage counters are present
        t.game().view().setPhase(Phase.MINION);
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.RESCUE).subjectId(rescuer.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        // Lock Carver's during Master phase to add X=1 blood to rescuer
        t.game().view().setPhase(Phase.MASTER);
        rescuer.set(Attributes.CAPACITY, 7);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100303:add_blood").subjectId(t.alice().id()).providerId(carvers.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(rescuer.id().toString()).build());
        t.game().handleAllEvents();
        assertThat(carvers.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(rescuer.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);

        // During Unlock phase, ready vampire burns 2 blood to burn hostage counters
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().view().setWindow(GameWindow.UNLOCK_PHASE);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("100303:burn_hostage").subjectId(rescuer.id()).providerId(carvers.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION).value(smallVamp.id().toString()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(rescuer.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(smallVamp.optionalInteger(Attributes.HOSTAGE_COUNTERS, 0)).isEqualTo(0);
    }
}
