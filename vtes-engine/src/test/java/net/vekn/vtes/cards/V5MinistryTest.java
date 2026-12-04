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
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.messages.ChooseGameAction;
import net.vekn.vtes.messages.ChooseStrike;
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
 * Integration tests for V5 Ministry preconstructed deck (Batches V5Min-1 & V5Min-2):
 * 101326 Opium Den, 100601 Earth Meld, 100374 Codex of the Edenic Groundskeepers,
 * 100903 Heart of Nizchetus, 100771 Form of Mist, 102221 Enchanting Gaze,
 * 102233 Revelation of the Serpent.
 */
class V5MinistryTest {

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

    private static CardView spawnLibraryCard(Table t, PlayerView owner, String cardId, int index) {
        Entity e = EntityUtils.card(cardId, Region.LIBRARY, owner.id(), owner.id());
        e.set(Attributes.INDEX, String.valueOf(index));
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
        for (int i = 0; i < 12; i++) {
            ActionView current = t.game().view().currentAction().orElse(null);
            if (current == null || t.game().view().currentGameAction().isPresent()) {
                return;
            }
            UUID imp = current.impulsePlayerId().orElse(null);
            if (imp == null) {
                return;
            }
            t.game().input().receive(extFor(t, imp), PassActionImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    private static void passAllCombatImpulse(Table t) {
        for (int i = 0; i < 12 && t.game().view().currentCombat().isPresent(); i++) {
            CombatView cv = t.game().view().currentCombat().orElse(null);
            if (cv == null || cv.step() == CombatStep.CHOOSE_STRIKES) {
                break;
            }
            UUID imp = cv.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
    }

    @Test
    void opiumDenLocksToGiveMinistryPlusOneStealth() {
        Table t = createThreePlayerTable();
        CardView ministry = spawnMinion(t, t.alice(), "201800", 5);
        ministry.set(Attributes.CLAN, "Ministry");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView opiumDen = spawnHandCard(t, t.alice(), "101326");

        t.game().view().setPhase(Phase.MASTER);
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        int poolBefore = t.alice().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101326")
                .subjectId(t.alice().id())
                .providerId(opiumDen.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(opiumDen.isInPlay()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

        t.game().view().setPhase(Phase.MINION);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(ministry.id())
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

        ActionView action = t.game().view().currentAction().orElseThrow();
        int stealthBefore = action.stealth();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("101326:use")
                .subjectId(ministry.id())
                .providerId(opiumDen.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(opiumDen.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.stealth()).isEqualTo(stealthBefore + 1);
    }

    @Test
    void earthMeldEndsCombatAndUnlocksAtSuperior() {
        Table t = createThreePlayerTable();
        CardView vampire = spawnMinion(t, t.alice(), "201800", 5);
        vampire.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        CardView earthMeld = spawnHandCard(t, t.alice(), "100601");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(vampire.id())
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
        passAllActionImpulse(t);

        CombatView combat = t.game().view().currentCombat().orElseThrow();
        passAllCombatImpulse(t);
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(vampire.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Play Earth Meld [PRO] -> ends combat and unlocks vampire
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100601_2")
                .subjectId(vampire.id())
                .providerId(earthMeld.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        t.game().input().receive(t.bobExt(), ChooseStrike.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t.game().handleAllEvents();

        for (int i = 0; i < 12 && t.game().view().currentCombat().isPresent(); i++) {
            CombatView cur = t.game().view().currentCombat().orElse(null);
            if (cur == null) {
                break;
            }
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t.game().input().receive(extFor(t, imp), PassCombatImpulse.builder()
                    .gameId(t.game().id()).playerId(imp).build());
            t.game().handleAllEvents();
        }
        passAllActionImpulse(t);

        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(vampire.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(vampire.blood()).isEqualTo(5);
    }

    @Test
    void codexOfTheEdenicGroundskeepersPenalizesBleedStealthAndBleedsForPlusThreeWhenDefenseless() {
        Table t = createThreePlayerTable();
        CardView vampire = spawnMinion(t, t.alice(), "201800", 5);
        CardView codex = spawnHandCard(t, t.alice(), "100374");

        // Equip Codex
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100374")
                .subjectId(vampire.id())
                .providerId(codex.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);
        assertThat(codex.isInPlay()).isTrue();
        assertThat(vampire.attachedViews()).contains(codex);

        // Normal bleed stealth suffers -2 (not floored at 0; needs +2 stealth to reach 0)
        vampire.set(Attributes.LOCKED, false);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED)
                .subjectId(vampire.id())
                .build());
        t.game().handleAllEvents();
        ActionView normalBleed = t.game().view().currentAction().orElseThrow();
        assertThat(normalBleed.stealth()).isEqualTo(-2);
        normalBleed.set(Attributes.STEALTH, 1);
        assertThat(normalBleed.stealth()).isEqualTo(-1);
        normalBleed.set(Attributes.STEALTH, 2);
        assertThat(normalBleed.stealth()).isEqualTo(0);
        normalBleed.set(Attributes.STEALTH, 3);
        assertThat(normalBleed.stealth()).isEqualTo(1);
        passAllActionImpulse(t);

        // Bob controls no ready unlocked minions -> 100374:bleed costs 1 blood and bleeds for 1 + 3 = 4
        vampire.set(Attributes.LOCKED, false);
        int bobPoolBefore = t.bob().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100374:bleed")
                .subjectId(vampire.id())
                .providerId(codex.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        ActionView codexBleed = t.game().view().currentAction().orElseThrow();
        assertThat(codexBleed.bleedAmount()).isEqualTo(4);
        passAllActionImpulse(t);

        assertThat(vampire.blood()).isEqualTo(4);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 4);
    }

    @Test
    void heartOfNizchetusDrawsUpToThreeAndMovesSameCountToBottomOfLibrary() {
        Table t = createThreePlayerTable();
        CardView vampire = spawnMinion(t, t.alice(), "201800", 5);
        CardView heart = spawnHandCard(t, t.alice(), "100903");

        // Equip Heart of Nizchetus
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100903")
                .subjectId(vampire.id())
                .providerId(heart.id())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        passAllActionImpulse(t);
        assertThat(heart.isInPlay()).isTrue();
        t.alice().set(Attributes.HAND_SIZE, 0);

        CardView lib0 = spawnLibraryCard(t, t.alice(), "100601", 0);
        CardView lib1 = spawnLibraryCard(t, t.alice(), "100771", 1);
        CardView lib2 = spawnLibraryCard(t, t.alice(), "101326", 2);
        CardView lib3 = spawnLibraryCard(t, t.alice(), "102221", 3);

        // During unlock phase: draw 2 cards, then move 2 cards to bottom of library
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100903:draw")
                .subjectId(t.alice().id())
                .providerId(heart.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.AMOUNT)
                .value("2")
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(lib0.region()).isEqualTo(Region.HAND);
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0)).isEqualTo(2);

        // Put lib0 and lib1 on bottom of library
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100903:bottom")
                .subjectId(t.alice().id())
                .providerId(heart.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(lib0.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100903:bottom")
                .subjectId(t.alice().id())
                .providerId(heart.id())
                .build());
        t.game().handleAllEvents();
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_CARD)
                .value(lib1.id().toString())
                .build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(t.alice().optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0)).isEqualTo(0);
        assertThat(t.alice().library()).containsExactly(lib2, lib3, lib0, lib1);

        // Cannot draw a second time in the same round
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .actionId("100903:draw")
                .subjectId(t.alice().id())
                .providerId(heart.id())
                .build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void formOfMistDodgeAndSuperiorContinueWithStealthAndOncePerAction() {
        // 1. Inferior [pro]: Strike: dodge prevents opposing hand strike damage
        Table t1 = createThreePlayerTable();
        CardView vampire1 = spawnMinion(t1, t1.alice(), "201800", 5);
        vampire1.set(Disciplines.PROTEAN, "INFERIOR");
        CardView opp1 = spawnMinion(t1, t1.bob(), "201803", 5);
        CardView formInf = spawnHandCard(t1, t1.alice(), "100771");

        t1.game().input().receive(t1.aliceExt(), ChooseGameAction.builder()
                .gameId(t1.game().id()).playerId(t1.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(vampire1.id()).build());
        t1.game().handleAllEvents();
        t1.game().input().receive(t1.aliceExt(), PassActionImpulse.builder()
                .gameId(t1.game().id()).playerId(t1.alice().id()).build());
        t1.game().handleAllEvents();
        t1.game().input().receive(t1.bobExt(), DeclareBlock.builder()
                .gameId(t1.game().id()).playerId(t1.bob().id()).minionId(opp1.id()).build());
        t1.game().handleAllEvents();
        t1.game().input().receive(t1.bobExt(), PassActionImpulse.builder()
                .gameId(t1.game().id()).playerId(t1.bob().id()).build());
        t1.game().handleAllEvents();
        passAllActionImpulse(t1);

        CombatView combat1 = t1.game().view().currentCombat().orElseThrow();
        passAllCombatImpulse(t1);
        assertThat(combat1.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);

        t1.game().input().receive(t1.aliceExt(), ChooseGameAction.builder()
                .gameId(t1.game().id()).playerId(t1.alice().id())
                .actionId("100771").subjectId(vampire1.id()).providerId(formInf.id()).build());
        t1.game().handleAllEvents();
        passCancelWindow(t1);

        t1.game().input().receive(t1.bobExt(), ChooseStrike.builder()
                .gameId(t1.game().id()).playerId(t1.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t1.game().handleAllEvents();
        for (int i = 0; i < 12 && t1.game().view().currentCombat().isPresent(); i++) {
            CombatView cur = t1.game().view().currentCombat().orElse(null);
            if (cur == null) {
                break;
            }
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t1.game().input().receive(extFor(t1, imp), PassCombatImpulse.builder()
                    .gameId(t1.game().id()).playerId(imp).build());
            t1.game().handleAllEvents();
        }
        passAllActionImpulse(t1);
        assertThat(vampire1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // 2. Superior [PRO]: S:CE with continueActionAfterCombat burns 1 blood, adds +1 stealth,
        // resumes action in BLOCKS_DECLINED, and enforces once-per-action superior limit
        Table t2 = createThreePlayerTable();
        CardView vampire2 = spawnMinion(t2, t2.alice(), "201800", 5);
        vampire2.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp2 = spawnMinion(t2, t2.bob(), "201803", 5);
        CardView opp2b = spawnMinion(t2, t2.bob(), "201804", 5);
        CardView formSup1 = spawnHandCard(t2, t2.alice(), "100771");
        CardView formSup2 = spawnHandCard(t2, t2.alice(), "100771");

        t2.game().input().receive(t2.aliceExt(), ChooseGameAction.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(vampire2.id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.aliceExt(), PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), DeclareBlock.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).minionId(opp2.id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).build());
        t2.game().handleAllEvents();
        passAllActionImpulse(t2);

        CombatView combat2 = t2.game().view().currentCombat().orElseThrow();
        passAllCombatImpulse(t2);

        t2.game().input().receive(t2.aliceExt(), ChooseGameAction.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id())
                .actionId("100771_3").subjectId(vampire2.id()).providerId(formSup1.id()).build());
        t2.game().handleAllEvents();
        passCancelWindow(t2);
        t2.game().input().receive(t2.bobExt(), ChooseStrike.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).kind(StrikeKind.HAND_STRIKE).build());
        t2.game().handleAllEvents();

        for (int i = 0; i < 12 && t2.game().view().currentCombat().isPresent(); i++) {
            CombatView cur = t2.game().view().currentCombat().orElse(null);
            if (cur == null) {
                break;
            }
            UUID imp = cur.impulsePlayerId().orElse(null);
            if (imp == null) {
                break;
            }
            t2.game().input().receive(extFor(t2, imp), PassCombatImpulse.builder()
                    .gameId(t2.game().id()).playerId(imp).build());
            t2.game().handleAllEvents();
        }

        // Action resumes in SELECT_BLOCKERS with +1 stealth and 1 blood burned
        ActionView resumed = t2.game().view().currentAction().orElseThrow();
        assertThat(resumed.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(resumed.stealth()).isEqualTo(1);
        assertThat(vampire2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Previous blocker (opp2) cannot attempt to block this action again
        t2.game().input().receive(t2.aliceExt(), PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id()).build());
        t2.game().handleAllEvents();
        assertThatThrownBy(() -> t2.game().input().receive(t2.bobExt(), DeclareBlock.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).minionId(opp2.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Another minion (opp2b with +1 intercept) can legally block, entering a new combat
        // in the same action where a second Form of Mist at superior cannot be played
        opp2b.set(Attributes.INTERCEPT, 1);
        t2.game().input().receive(t2.bobExt(), DeclareBlock.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).minionId(opp2b.id()).build());
        t2.game().handleAllEvents();
        t2.game().input().receive(t2.bobExt(), PassActionImpulse.builder()
                .gameId(t2.game().id()).playerId(t2.bob().id()).build());
        t2.game().handleAllEvents();
        passAllActionImpulse(t2);

        passAllCombatImpulse(t2);
        assertThatThrownBy(() -> t2.game().input().receive(t2.aliceExt(), ChooseGameAction.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id())
                .actionId("100771_2").subjectId(vampire2.id()).providerId(formSup2.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
        assertThatThrownBy(() -> t2.game().input().receive(t2.aliceExt(), ChooseGameAction.builder()
                .gameId(t2.game().id()).playerId(t2.alice().id())
                .actionId("100771_3").subjectId(vampire2.id()).providerId(formSup2.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void enchantingGazeStealthAndSuperiorFailBlockWithCorruptionCounter() {
        Table t = createThreePlayerTable();
        CardView ministry = spawnMinion(t, t.alice(), "201800", 5);
        ministry.set(Disciplines.PRESENCE, "SUPERIOR");
        ministry.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        opp.set(Attributes.INTERCEPT, 1);
        StandardGameActions.addCorruptionCounter(opp, t.alice().id(), 1);
        CardView gaze = spawnHandCard(t, t.alice(), "102221");

        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(ministry.id()).build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102221_2").subjectId(ministry.id()).providerId(gaze.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);
        assertThat(action.stealth()).isEqualTo(1);

        t.game().input().receive(t.aliceExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.alice().id()).build());
        t.game().handleAllEvents();

        // Bob attempts to block with opp (who has 1 of Alice's corruption counters)
        t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(opp.id()).build());
        t.game().handleAllEvents();
        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);

        t.game().input().receive(t.bobExt(), PassActionImpulse.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).build());
        t.game().handleAllEvents();

        // Alice burns 1 corruption counter from opp to fail the block attempt
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.ENCHANTING_GAZE_FAIL_BLOCK)
                .subjectId(ministry.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(StandardGameActions.corruptionCounters(opp, t.alice().id())).isEqualTo(0);
        assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0)).isEqualTo(0);

        // Same minion cannot attempt to block this action again
        assertThatThrownBy(() -> t.game().input().receive(t.bobExt(), DeclareBlock.builder()
                .gameId(t.game().id()).playerId(t.bob().id()).minionId(opp.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void revelationOfTheSerpentLimitedBleedStealthAndSuperiorUnlock() {
        Table t = createThreePlayerTable();
        CardView ministry = spawnMinion(t, t.alice(), "201800", 5);
        ministry.set(Disciplines.PRESENCE, "SUPERIOR");
        ministry.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = spawnMinion(t, t.bob(), "201803", 5);
        StandardGameActions.addCorruptionCounter(opp, t.alice().id(), 2);
        CardView rev = spawnHandCard(t, t.alice(), "102233");
        CardView rev2 = spawnHandCard(t, t.alice(), "102233");

        int bobPoolBefore = t.bob().pool();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId(StandardGameActions.BLEED).subjectId(ministry.id()).build());
        t.game().handleAllEvents();

        ActionView action = t.game().view().currentAction().orElseThrow();
        t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102233_4").subjectId(ministry.id()).providerId(rev.id()).build());
        t.game().handleAllEvents();
        passCancelWindow(t);

        assertThat(action.stealth()).isEqualTo(1);
        assertThat(action.bleedAmount()).isEqualTo(2);

        // Limited bleed: a second Revelation of the Serpent cannot be played on the same action
        assertThatThrownBy(() -> t.game().input().receive(t.aliceExt(), ChooseGameAction.builder()
                .gameId(t.game().id()).playerId(t.alice().id())
                .actionId("102233").subjectId(ministry.id()).providerId(rev2.id()).build()))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        passAllActionImpulse(t);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(ministry.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Superior follow-up prompt: burn 2 corruption counters from Bob's minion to unlock
        assertThat(t.game().view().currentGameAction())
                .isPresent()
                .get()
                .satisfies(ga -> assertThat(ga.definition().id())
                        .isEqualTo(StandardGameActions.REVELATION_OF_THE_SERPENT_UNLOCK));
        t.game().input().receive(t.aliceExt(), ProvideGameActionArgument.builder()
                .gameId(t.game().id())
                .playerId(t.alice().id())
                .argumentName(Attributes.TARGET_MINION)
                .value(opp.id().toString())
                .build());
        t.game().handleAllEvents();

        assertThat(StandardGameActions.corruptionCounters(opp, t.alice().id())).isEqualTo(0);
        assertThat(ministry.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }
}
