package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.Environment;
import net.vekn.vtes.Game;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.EffectDuration;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.MinionRestriction;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.CastVotes;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
import net.vekn.vtes.messages.DeclareBlock;
import net.vekn.vtes.messages.PassActionImpulse;
import net.vekn.vtes.messages.PassCombatImpulse;
import net.vekn.vtes.messages.PassReferendumImpulse;
import net.vekn.vtes.messages.ProvideGameActionArgument;
import net.vekn.vtes.model.Entity;
import net.vekn.vtes.utils.EntityUtils;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.Views;

/**
 * Integration tests for Batch V5HL-1 (6 library cards from V5 Hecata and V5 Lasombra):
 * 102282 Stygian Shroud, 102288 Consign to Oblivion, 102279 Pass Through Shadow,
 * 102283 Touch of Oblivion, 102270 Camarilla's Iron Fist, 102276 Expulsion.
 */
class V5HecataLasombraBatch1Test {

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
                UUID prioExt = prio.equals(t.alice().id()) ? t.aliceExt()
                        : (prio.equals(t.bob().id()) ? t.bobExt() : t.carolExt());
                t.game().input().receive(prioExt, ChooseGameAction.builder()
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
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt()
                    : (imp.equals(t.bob().id()) ? t.bobExt() : t.carolExt());
            t.game().input().receive(impExt, PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    private static void drainCombatToEnd(Table t) {
        for (int i = 0; i < 10; i++) {
            CombatView combat = t.game().view().currentCombat().orElse(null);
            if (combat == null) {
                return;
            }
            UUID imp = combat.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt()
                    : (imp.equals(t.bob().id()) ? t.bobExt() : t.carolExt());
            t.game().input().receive(impExt, PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void stygianShroudInferiorReducesInterceptAndSuperiorFailsAndLocksOutBlocker() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 6);
        actor.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView blocker1 = spawnMinion(t, t.bob(), "201803", 5);
        blocker1.set(Attributes.INTERCEPT, "1");
        CardView blocker2 = spawnMinion(t, t.bob(), "201803", 5);
        blocker2.set(Attributes.INTERCEPT, "1");

        CardView shroudInf = spawnHandCard(t, t.alice(), "102282");

        // Bleed Bob
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actor.id())
                .build());
        t.game().handleAllEvents();

        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(blocker1.id()).build());
        t.game().handleAllEvents();

        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        assertThat(action.intercept()).isEqualTo(1);

        // [obl] gives blocking minion -1 intercept
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102282")
                .subjectId(actor.id())
                .providerId(shroudInf.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(action.intercept()).isEqualTo(0);

        // Test [OBL] on a fresh table
        Table t2 = createThreePlayerTable();
        CardView actor2 = spawnMinion(t2, t2.alice(), "201800", 6);
        actor2.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView b1 = spawnMinion(t2, t2.bob(), "201803", 5);
        CardView b2 = spawnMinion(t2, t2.bob(), "201803", 5);
        CardView shroudSup = spawnHandCard(t2, t2.alice(), "102282");

        t2.game().input().receive(t2.aliceExt(), ChooseGameAction.builder()
                .gameId(t2.game().id())
                .playerId(t2.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actor2.id())
                .build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.aliceExt(), PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), DeclareBlock.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).minionId(b1.id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).build());
        t2.game().handleAllEvents();
        ActionView action2 = t2.game().view().currentAction().orElseThrow();

        // [OBL] burns 1 blood, fails block attempt, and forbids b1 from attempting again
        t2.game().input().receive(t2.aliceExt(), ChooseGameAction.builder()
                .gameId(t2.game().id())
                .playerId(t2.alice().id())
                .actionId("102282_2")
                .subjectId(actor2.id())
                .providerId(shroudSup.id())
                .build());
        t2.game().handleAllEvents();
        passCancelWindow(t2);

        assertThat(actor2.blood()).isEqualTo(5);
        assertThat(action2.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action2.blockingMinionId()).isEmpty();
        assertThat(action2.isBlockingForbidden(b1)).isTrue();
        assertThat(action2.isBlockingForbidden(b2)).isFalse();
    }

    @Test
    void consignToOblivionIncreasesReactionCostAndDelaysReplacement() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 6);
        actor.set(Disciplines.OBLIVION, "SUPERIOR");
        actor.set(Attributes.STEALTH, "1");
        CardView reactor = spawnMinion(t, t.bob(), "201803", 5);
        reactor.set(Disciplines.AUSPEX, "INFERIOR");

        CardView consign = spawnHandCard(t, t.alice(), "102288");
        CardView enhancedSenses = spawnHandCard(t, t.bob(), "100644"); // +1 intercept reaction (free)
        Entity libCard = EntityUtils.card("100644", Region.LIBRARY, t.bob().id(), t.bob().id());
        libCard.set(Attributes.INDEX, "0");
        t.game().registerEntity(libCard);
        t.game().reconcile();

        // Bleed Bob
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actor.id())
                .build());
        t.game().handleAllEvents();

        // Play Consign to Oblivion [OBL] during announcement/before block
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102288_2")
                .subjectId(actor.id())
                .providerId(consign.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(actor.blood()).isEqualTo(5);

        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        // Verify reaction cost is increased by +1 blood
        var cost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), t.env().cards().byId("100644"), enhancedSenses, GameActionType.REACTION,
                reactor, t.bob(), "100644", 0, 0, 0, 0));
        assertThat(cost.bloodCost()).isEqualTo(1);

        // Bob declares block with reactor (Bob holds impulse in BLOCK_ATTEMPT) and plays Enhanced Senses (+1 intercept)
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(reactor.id()).build());
        t.game().handleAllEvents();
        int bobHandBefore = t.bob().hand().size();
        t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100644")
                .subjectId(reactor.id())
                .providerId(enhancedSenses.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(reactor.blood()).isEqualTo(4);
        assertThat(t.bob().hand().size()).isEqualTo(bobHandBefore - 1);
        assertThat(t.bob().delayedReplacementCount()).isEqualTo(1);
    }

    @Test
    void passThroughShadowEndsCombatAndSuperiorAttachesForStealth() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 6);
        actor.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView ptsSup = spawnHandCard(t, t.alice(), "102279");

        CombatView combat = CombatView.createStandalone(t.game(), actor.id(), opp.id());
        combat.setStep(CombatStep.CHOOSE_STRIKES);
        combat.setRange(CombatRange.CLOSE);
        combat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);

        // Alice plays Pass Through Shadow [OBL]
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102279_2")
                .subjectId(actor.id())
                .providerId(ptsSup.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        // Bob chooses hand strike
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .kind(StrikeKind.HAND_STRIKE)
                .build());
        t.game().handleAllEvents();
        drainCombatToEnd(t);

        // Combat ends and Pass Through Shadow attaches to actor in play
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(actor.blood()).isEqualTo(5);
        assertThat(ptsSup.region()).isEqualTo(Region.IN_PLAY);
        assertThat(actor.attachedViews()).contains(ptsSup);

        // On a subsequent action, Bob blocks and Alice burns Pass Through Shadow for +1 stealth
        t.game().view().setPhase(Phase.MINION);
        t.game().view().setWindow(GameWindow.MINION_PHASE_ACTION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(actor.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(opp.id()).build());
        t.game().handleAllEvents();
        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102279:burn_stealth")
                .subjectId(actor.id())
                .providerId(ptsSup.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        ActionView bleedAction = t.game().view().currentAction().orElseThrow();
        assertThat(bleedAction.stealth()).isEqualTo(1);
        assertThat(ptsSup.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(actor.attachedViews()).doesNotContain(ptsSup);
    }

    @Test
    void touchOfOblivionInferiorPreventsTwoUnlocksAndSuperiorSendsToTorpor() {
        Table t = createThreePlayerTable();
        CardView actor = spawnMinion(t, t.alice(), "201800", 8);
        actor.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView oppVamp = spawnMinion(t, t.bob(), "201803", 5);
        oppVamp.set(Attributes.LOCKED, "true");
        CardView touchInf = spawnHandCard(t, t.alice(), "102283");

        // [obl]: attaches with 2 counters, prevents 2 unlocks, then burns
        CombatView c1 = CombatView.createStandalone(t.game(), actor.id(), oppVamp.id());
        c1.setStep(CombatStep.CHOOSE_STRIKES);
        c1.setRange(CombatRange.CLOSE);
        c1.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102283").subjectId(actor.id()).providerId(touchInf.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        drainCombatToEnd(t);

        assertThat(touchInf.region()).isEqualTo(Region.IN_PLAY);
        assertThat(touchInf.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(oppVamp.attachedViews()).contains(touchInf);

        // 1st unlock phase for Bob: burns 1 counter -> 1 remaining, oppVamp stays locked
        t.game().view().set(Attributes.ACTIVE_PLAYER, t.bob().id());
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();
        assertThat(oppVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(touchInf.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(touchInf.region()).isEqualTo(Region.IN_PLAY);

        // 2nd unlock phase for Bob: burns last counter -> Touch of Oblivion burns to ash heap, oppVamp stays locked
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();
        assertThat(oppVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(touchInf.region()).isEqualTo(Region.ASH_HEAP);

        // 3rd unlock phase for Bob: oppVamp unlocks normally
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();
        assertThat(oppVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // [OBL]: sends opposing vampire to torpor
        CardView touchSup = spawnHandCard(t, t.alice(), "102283");
        CombatView c2 = CombatView.createStandalone(t.game(), actor.id(), oppVamp.id());
        c2.setStep(CombatStep.CHOOSE_STRIKES);
        c2.setRange(CombatRange.CLOSE);
        c2.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_CHOOSE_STRIKES);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102283_2").subjectId(actor.id()).providerId(touchSup.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();
        drainCombatToEnd(t);

        assertThat(oppVamp.region()).isEqualTo(Region.TORPOR);
    }

    @Test
    void camarillasIronFistAllocatesFivePoolBurnAndGrantsOnePool() {
        Table t = createThreePlayerTable();
        CardView prince = spawnMinion(t, t.alice(), "201799", 7); // Camarilla Prince
        CardView ironFist = spawnHandCard(t, t.alice(), "102270");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102270")
                .subjectId(prince.id())
                .providerId(ironFist.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        // Pass action impulse to enter referendum
        passAllActionImpulse(t);

        // Term 1: choose Alice to gain 1 pool
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_PLAYER)
                .value(t.alice().id().toString())
                .build());
        t.game().handleAllEvents();

        // Term 2: allocate 5 points among Bob (3) and Carol (2)
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.ALLOCATIONS)
                .value(t.bob().id() + "=3," + t.carol().id() + "=2")
                .build());
        t.game().handleAllEvents();

        // Pass PRE_POLLING impulse to enter POLLING
        for (int i = 0; i < 4; i++) {
            ReferendumView ref = t.game().view().currentReferendum().orElse(null);
            if (ref == null || ref.state() != net.vekn.vtes.enums.ReferendumState.PRE_POLLING) {
                break;
            }
            UUID imp = ref.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt()
                    : (imp.equals(t.bob().id()) ? t.bobExt() : t.carolExt());
            t.game().input().receive(impExt, PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        // Alice casts Prince votes FOR, everyone passes polling
        t.game().input().receive(t.aliceExt(), CastVotes.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(prince.id()).side(VoteSide.FOR).amount(2).build());
        t.game().handleAllEvents();
        for (int i = 0; i < 4 && t.game().view().currentReferendum().isPresent(); i++) {
            UUID imp = t.game().view().currentReferendum().flatMap(ReferendumView::impulsePlayerId).orElse(null);
            if (imp == null) {
                break;
            }
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt()
                    : (imp.equals(t.bob().id()) ? t.bobExt() : t.carolExt());
            t.game().input().receive(impExt, PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        assertThat(t.alice().pool()).isEqualTo(21);
        assertThat(t.bob().pool()).isEqualTo(17);
        assertThat(t.carol().pool()).isEqualTo(18);
    }

    @Test
    void expulsionSilencesChosenMinionsFromBlockingReactingAndVotingThisTurn() {
        Table t = createThreePlayerTable();
        CardView prince = spawnMinion(t, t.alice(), "201799", 7);
        CardView silenced = spawnMinion(t, t.bob(), "201800", 6);
        silenced.set(Disciplines.AUSPEX, "INFERIOR");
        silenced.set(Attributes.TITLE, "PRINCE");
        CardView wakeReaction = spawnHandCard(t, t.bob(), "100645");
        CardView expulsion = spawnHandCard(t, t.alice(), "102276");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("102276")
                .subjectId(prince.id())
                .providerId(expulsion.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        passAllActionImpulse(t);

        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINIONS)
                .value(silenced.id().toString())
                .build());
        t.game().handleAllEvents();

        // Pass PRE_POLLING impulse to enter POLLING
        for (int i = 0; i < 4; i++) {
            ReferendumView ref = t.game().view().currentReferendum().orElse(null);
            if (ref == null || ref.state() != net.vekn.vtes.enums.ReferendumState.PRE_POLLING) {
                break;
            }
            UUID imp = ref.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt()
                    : (imp.equals(t.bob().id()) ? t.bobExt() : t.carolExt());
            t.game().input().receive(impExt, PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        t.game().input().receive(t.aliceExt(), CastVotes.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .sourceId(prince.id()).side(VoteSide.FOR).amount(2).build());
        t.game().handleAllEvents();
        for (int i = 0; i < 6 && t.game().view().currentReferendum().isPresent(); i++) {
            UUID imp = t.game().view().currentReferendum().flatMap(ReferendumView::impulsePlayerId).orElse(null);
            if (imp == null) {
                break;
            }
            UUID impExt = imp.equals(t.alice().id()) ? t.aliceExt()
                    : (imp.equals(t.bob().id()) ? t.bobExt() : t.carolExt());
            t.game().input().receive(impExt, PassReferendumImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }

        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_BLOCK)).isTrue();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isTrue();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isTrue();
        passCancelWindow(t);
        passAllActionImpulse(t);

        // Now Alice bleeds Bob with an unlocked vampire; silenced cannot block and cannot play reaction cards
        CardView bleeder = spawnMinion(t, t.alice(), "201800", 4);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(bleeder.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        ActionView bleed = t.game().view().currentAction().orElseThrow();
        assertThat(bleed.isBlockingForbidden(silenced)).isTrue();
        assertThatThrownBy(() -> t.game().input().receive(t.bobExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .actionId("100645")
                .subjectId(silenced.id())
                .providerId(wakeReaction.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
        assertThat(t.env().gameActionDefinitions().byId(StandardGameActions.CAST_VOTES)
                .isUsable(t.game(), silenced)).isFalse();

        // Next unlock phase clears the silence
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_BLOCK)).isFalse();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isFalse();
        assertThat(TimedMinionRestrictions.hasRestriction(silenced, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isFalse();
    }

    @Test
    void timedMinionRestrictionsSupportAllDurationsAndOverlappingEffects() {
        Table t = createThreePlayerTable();
        CardView aliceMinion = spawnMinion(t, t.alice(), "201800", 6);
        CardView bobMinion = spawnMinion(t, t.bob(), "201803", 5);

        // Apply overlapping restrictions with different durations
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_BLOCK, EffectDuration.END_OF_ACTION, t.alice().id(), "card_action");
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_BLOCK, EffectDuration.END_OF_TURN, t.alice().id(), "card_turn");
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_PLAY_REACTION_CARDS, EffectDuration.END_OF_COMBAT,
                t.alice().id(), "card_combat");
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS, EffectDuration.UNTIL_SOURCE_NEXT_UNLOCK,
                t.alice().id(), "card_src_unlock");
        TimedMinionRestrictions.apply(
                aliceMinion, MinionRestriction.CANNOT_BLOCK, EffectDuration.UNTIL_TARGET_NEXT_UNLOCK,
                t.bob().id(), "card_tgt_unlock");
        TimedMinionRestrictions.apply(
                bobMinion, MinionRestriction.CANNOT_BLOCK, EffectDuration.PERMANENT, t.alice().id(), "card_perm");

        // END_OF_ACTION expires when action clears, but overlapping END_OF_TURN & PERMANENT keep CANNOT_BLOCK active
        t.game().view().set(Attributes.CURRENT_ACTION, UUID.randomUUID());
        t.game().view().clearCurrentAction();
        assertThat(TimedMinionRestrictions.entries(bobMinion))
                .noneMatch(e -> e.duration() == EffectDuration.END_OF_ACTION);
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_BLOCK)).isTrue();

        // END_OF_COMBAT expires when combat clears
        t.game().view().set(Attributes.CURRENT_COMBAT, UUID.randomUUID());
        t.game().view().clearCurrentCombat();
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_PLAY_REACTION_CARDS))
                .isFalse();

        // Advance turn from Alice -> Bob: END_OF_TURN expires, UNTIL_SOURCE_NEXT_UNLOCK (source=Alice) stays,
        // UNTIL_TARGET_NEXT_UNLOCK (target=Alice) stays
        t.game().view().nextTurn();
        assertThat(TimedMinionRestrictions.entries(bobMinion))
                .noneMatch(e -> e.duration() == EffectDuration.END_OF_TURN);
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isTrue();
        assertThat(TimedMinionRestrictions.hasRestriction(aliceMinion, MinionRestriction.CANNOT_BLOCK)).isTrue();

        // Advance turn Bob -> Carol -> Alice: both UNTIL_SOURCE_NEXT_UNLOCK (Alice) and UNTIL_TARGET_NEXT_UNLOCK (Alice) expire
        t.game().view().nextTurn(); // Carol
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isTrue();
        t.game().view().nextTurn(); // Alice
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_CAST_VOTES_OR_BALLOTS))
                .isFalse();
        assertThat(TimedMinionRestrictions.hasRestriction(aliceMinion, MinionRestriction.CANNOT_BLOCK)).isFalse();

        // PERMANENT persists across turns and is removable by sourceCardId
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_BLOCK)).isTrue();
        TimedMinionRestrictions.removeBySourceCard(bobMinion, "card_perm");
        assertThat(TimedMinionRestrictions.hasRestriction(bobMinion, MinionRestriction.CANNOT_BLOCK)).isFalse();
        assertThat(bobMinion.optionalString(Attributes.TIMED_RESTRICTIONS)).isEmpty();
    }
}
