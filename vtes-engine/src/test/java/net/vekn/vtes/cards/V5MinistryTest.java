package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

/**
 * Integration tests for V5 Ministry preconstructed deck (Batches V5Min-1 & V5Min-2):
 * 101326 Opium Den, 100601 Earth Meld, 100374 Codex of the Edenic Groundskeepers,
 * 100903 Heart of Nizchetus, 100771 Form of Mist, 102221 Enchanting Gaze,
 * 102233 Revelation of the Serpent.
 */
class V5MinistryTest {

    @Test
    void opiumDenLocksToGiveMinistryPlusOneStealth() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ministry = t.spawnVampire(t.alice(), "201800", 5);
        ministry.set(Attributes.CLAN, "Ministry");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        CardView opiumDen = t.spawnHandCard(t.alice(), "101326");

        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1).playMaster(t.alice(), opiumDen);

        assertThat(opiumDen.isInPlay()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), ministry);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), opp).passActionImpulse(t.bob());

        int stealthBefore = action.stealth();
        t.playAction(t.alice(), "101326:use", ministry, opiumDen);

        assertThat(opiumDen.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.stealth()).isEqualTo(stealthBefore + 1);
    }

    @Test
    void earthMeldEndsCombatAndUnlocksAtSuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView vampire = t.spawnVampire(t.alice(), "201800", 5);
        vampire.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        CardView earthMeld = t.spawnHandCard(t.alice(), "100601");

        CombatView combat = t.bleedAndBlock(t.alice(), vampire, t.bob(), opp);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(vampire.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Play Earth Meld [PRO] -> ends combat and unlocks vampire
        t.playAction(t.alice(), "100601_2", vampire, earthMeld)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                .finishCombat()
                .passAllActionImpulse();

        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(vampire.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(vampire.blood()).isEqualTo(5);
    }

    @Test
    void codexOfTheEdenicGroundskeepersPenalizesBleedStealthAndBleedsForPlusThreeWhenDefenseless() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView vampire = t.spawnVampire(t.alice(), "201800", 5);
        CardView codex = t.spawnHandCard(t.alice(), "100374");

        // Equip Codex
        t.playAction(t.alice(), "100374", vampire, codex).passAllActionImpulse();
        assertThat(codex.isInPlay()).isTrue();
        assertThat(vampire.attachedViews()).contains(codex);

        // Normal bleed stealth suffers -2 (not floored at 0; needs +2 stealth to reach 0)
        vampire.set(Attributes.LOCKED, false);
        ActionView normalBleed = t.declareBleed(t.alice(), vampire);
        assertThat(normalBleed.stealth()).isEqualTo(-2);
        normalBleed.set(Attributes.STEALTH, 1);
        assertThat(normalBleed.stealth()).isEqualTo(-1);
        normalBleed.set(Attributes.STEALTH, 2);
        assertThat(normalBleed.stealth()).isEqualTo(0);
        normalBleed.set(Attributes.STEALTH, 3);
        assertThat(normalBleed.stealth()).isEqualTo(1);
        t.passAllActionImpulse();

        // Bob controls no ready unlocked minions -> 100374:bleed costs 1 blood and bleeds for 1 + 3 = 4
        vampire.set(Attributes.LOCKED, false);
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "100374:bleed", vampire, codex);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(4);
        t.passAllActionImpulse();

        assertThat(vampire.blood()).isEqualTo(4);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 4);
    }

    @Test
    void heartOfNizchetusDrawsUpToThreeAndMovesSameCountToBottomOfLibrary() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView vampire = t.spawnVampire(t.alice(), "201800", 5);
        CardView heart = t.spawnHandCard(t.alice(), "100903");

        t.playAction(t.alice(), "100903", vampire, heart).passAllActionImpulse();
        assertThat(heart.isInPlay()).isTrue();
        t.alice().set(Attributes.HAND_SIZE, 0);

        CardView lib0 = t.spawnLibraryCard(t.alice(), "100601");
        CardView lib1 = t.spawnLibraryCard(t.alice(), "100771");
        CardView lib2 = t.spawnLibraryCard(t.alice(), "101326");
        CardView lib3 = t.spawnLibraryCard(t.alice(), "102221");

        // During unlock phase: draw 2 cards, then move 2 cards to bottom of library
        t.enterUnlockPhase(t.alice())
                .playAction(t.alice(), "100903:draw", t.alice(), heart, Arg.of(Attributes.AMOUNT, "2"));

        assertThat(lib0.region()).isEqualTo(Region.HAND);
        assertThat(lib1.region()).isEqualTo(Region.HAND);
        assertThat(t.alice().optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0)).isEqualTo(2);

        t.playAction(t.alice(), "100903:bottom", t.alice(), heart, Arg.of(Attributes.TARGET_CARD, lib0))
                .playAction(t.alice(), "100903:bottom", t.alice(), heart, Arg.of(Attributes.TARGET_CARD, lib1));

        assertThat(t.alice().optionalInteger(Attributes.HEART_OF_NIZCHETUS_PENDING_BOTTOM, 0)).isEqualTo(0);
        assertThat(t.alice().library()).containsExactly(lib2, lib3, lib0, lib1);

        // Cannot draw a second time in the same round
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "100903:draw", t.alice(), heart))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void formOfMistDodgeAndSuperiorContinueWithStealthAndOncePerAction() {
        // 1. Inferior [pro]: Strike: dodge prevents opposing hand strike damage
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView vampire1 = t1.spawnVampire(t1.alice(), "201800", 5);
        vampire1.set(Disciplines.PROTEAN, "INFERIOR");
        CardView opp1 = t1.spawnVampire(t1.bob(), "201803", 5);
        CardView formInf = t1.spawnHandCard(t1.alice(), "100771");

        t1.bleedAndBlock(t1.alice(), vampire1, t1.bob(), opp1);
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .playAction(t1.alice(), "100771", vampire1, formInf)
                .chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE)
                .finishCombat()
                .passAllActionImpulse();
        assertThat(vampire1.blood()).isEqualTo(5);

        // 2. Superior [PRO]: S:CE with continueActionAfterCombat burns 1 blood, adds +1 stealth,
        // resumes action in SELECT_BLOCKERS, and enforces once-per-action superior limit
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView vampire2 = t2.spawnVampire(t2.alice(), "201800", 5);
        vampire2.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), "201803", 5);
        CardView opp2b = t2.spawnVampire(t2.bob(), "201804", 5);
        CardView formSup1 = t2.spawnHandCard(t2.alice(), "100771");
        CardView formSup2 = t2.spawnHandCard(t2.alice(), "100771");

        t2.bleedAndBlock(t2.alice(), vampire2, t2.bob(), opp2);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .playAction(t2.alice(), "100771_3", vampire2, formSup1)
                .chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE)
                .finishCombat();

        ActionView resumed = t2.currentAction();
        assertThat(resumed.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(resumed.stealth()).isEqualTo(1);
        assertThat(vampire2.blood()).isEqualTo(4);

        // Previous blocker (opp2) cannot attempt to block this action again
        t2.passActionImpulse(t2.alice());
        assertThatThrownBy(() -> t2.declareBlock(t2.bob(), opp2))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Another minion (opp2b with +1 intercept) blocks into a new combat where superior Form of Mist is blocked
        opp2b.set(Attributes.INTERCEPT, 1);
        t2.declareBlock(t2.bob(), opp2b)
                .passActionImpulse(t2.bob())
                .passAllActionImpulse()
                .advanceCombatTo(CombatStep.CHOOSE_STRIKES);

        assertThatThrownBy(() -> t2.chooseAction(t2.alice(), "100771_2", vampire2, formSup2))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
        assertThatThrownBy(() -> t2.chooseAction(t2.alice(), "100771_3", vampire2, formSup2))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");
    }

    @Test
    void enchantingGazeStealthAndSuperiorFailBlockWithCorruptionCounter() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ministry = t.spawnVampire(t.alice(), "201800", 5);
        ministry.set(Disciplines.PRESENCE, "SUPERIOR");
        ministry.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        opp.set(Attributes.INTERCEPT, 1);
        StandardGameActions.addCorruptionCounter(opp, t.alice().id(), 1);
        CardView gaze = t.spawnHandCard(t.alice(), "102221");

        ActionView action = t.declareBleed(t.alice(), ministry);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), opp);
        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        t.passActionImpulse(t.bob())
                .playAction(t.alice(), "102221_2", ministry, gaze);
        assertThat(action.stealth()).isEqualTo(1);

        t.playAction(t.alice(), StandardGameActions.ENCHANTING_GAZE_FAIL_BLOCK, ministry, null);

        assertThat(StandardGameActions.corruptionCounters(opp, t.alice().id())).isEqualTo(0);
        assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action.optionalInteger(Attributes.ENCHANTING_GAZE_FAIL_USES, 0)).isEqualTo(0);

        assertThatThrownBy(() -> t.declareBlock(t.bob(), opp))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void revelationOfTheSerpentLimitedBleedStealthAndSuperiorUnlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ministry = t.spawnVampire(t.alice(), "201800", 5);
        ministry.set(Disciplines.PRESENCE, "SUPERIOR");
        ministry.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), "201803", 5);
        StandardGameActions.addCorruptionCounter(opp, t.alice().id(), 2);
        CardView rev = t.spawnHandCard(t.alice(), "102233");
        CardView rev2 = t.spawnHandCard(t.alice(), "102233");

        int bobPoolBefore = t.bob().pool();
        ActionView action = t.declareBleed(t.alice(), ministry);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), opp);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "102233_4", ministry, rev);

        assertThat(action.stealth()).isEqualTo(1);
        assertThat(action.bleedAmount()).isEqualTo(2);

        // Limited bleed: a second Revelation of the Serpent cannot be played on the same action
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "102233", ministry, rev2))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("not usable");

        t.passActionImpulseTo(t.bob()).ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(ministry.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Superior follow-up prompt: burn 2 corruption counters from Bob's minion to unlock
        assertThat(t.game().view().currentGameAction())
                .isPresent()
                .get()
                .satisfies(ga -> assertThat(ga.definition().id())
                        .isEqualTo(StandardGameActions.REVELATION_OF_THE_SERPENT_UNLOCK));
        t.provideArg(t.alice(), Attributes.TARGET_MINION, opp);

        assertThat(StandardGameActions.corruptionCounters(opp, t.alice().id())).isEqualTo(0);
        assertThat(ministry.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }
}
