package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for the 14-card high-frequency Action Modifier batch:
 * Alacrity ({@code 100036}), Blanket of Night ({@code 100177}), Call of the Hungry Dead ({@code 100279}),
 * Deny ({@code 100524}), Fata Morgana ({@code 100707}), Forced March ({@code 100761}),
 * Form of the Serpent ({@code 100773}), Instantaneous Transformation ({@code 100994}),
 * Leverage ({@code 101098}), Murmur of the False Will ({@code 101256}), Plasmic Form ({@code 101402}),
 * Shroud of Absence ({@code 101774}), Spectral Divination ({@code 101843}), and Tenebrous Form ({@code 101957}).
 */
class ActionModifiersStaplesBatchTest {

    private static final String AMBROSIO = "200070"; // cap 10, aus for DOM OBT POT PRE
    private static final String ANGELICA = "200092"; // cap 10, cel obf DOM OBT POT
    private static final String AGAITAS = "200019"; // cap 6, for AUS NEC
    private static final String ANKLA_HOTEP = "200100"; // cap 9, pro CHI FOR OBF PRE
    private static final String APPOLONIUS = "200126"; // cap 10, dom CEL FOR POT PRE
    private static final String DARRELL = "200323"; // cap 6, CEL OBF PRO
    private static final String AMISA = "200074"; // cap 8, pre pro OBF SER
    private static final String ANATOLE = "200079"; // cap 8, dom for AUS DEM OBF
    private static final String CALIBAN = "200236"; // cap 6, ANI AUS VIC
    private static final String ANASTASIA = "200077"; // cap 3, ani pro
    private static final String WAR_GHOUL = "102144"; // ally

    @Test
    void allFourteenModifiersAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : List.of(
                "100036", "100177", "100279", "100524", "100707", "100761", "100773",
                "100994", "101098", "101256", "101402", "101774", "101843", "101957")) {
            assertThat(t.env().cards().byId(id).isImplemented())
                    .as("Card %s should be marked implemented", id)
                    .isTrue();
        }
    }

    @Test
    void alacrityGrantsStealthAndSuperiorCarriesOverRoundOneManeuverOnBlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), APPOLONIUS, 6); // CEL
        CardView bob = t.spawnVampire(t.bob(), ANATOLE, 6);
        bob.set(Attributes.INTERCEPT, 2); // Enough to block +1 stealth
        CardView alacrity = t.spawnHandCard(t.alice(), "100036");

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), alice);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bob);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "100036_2", alice, alacrity);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        assertThat(action.stealth()).isEqualTo(1);
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        CombatEffectView maneuverEffect = t.findCombatEffect("100036:maneuver");
        t.maneuver(t.alice(), maneuverEffect.id(), "maneuver", CombatRange.LONG);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
    }

    @Test
    void blanketOfNightGrantsStealthAndSuperiorLetsOtherVampireLockToFailBlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), AMBROSIO, 6); // OBT
        CardView helper = t.spawnVampire(t.alice(), ANGELICA, 6); // OBT
        CardView blocker = t.spawnVampire(t.bob(), ANATOLE, 6);
        blocker.set(Attributes.INTERCEPT, 2);
        CardView blanket = t.spawnHandCard(t.alice(), "100177");

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        assertThat(action.state()).isEqualTo(ActionState.BLOCK_ATTEMPT);

        // Acting vampire cannot play [OBT] (only another ready unlocked vampire can)
        assertThat(t.usableActions(blanket, actor).stream().map(GameActionDefinition::id))
                .doesNotContain("100177_2");
        // Helper vampire plays [OBT]: pays 1 blood, locks itself, fails the block, and forbids blocker from re-blocking
        t.playAction(t.alice(), "100177_2", helper, blanket);
        assertThat(helper.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(helper.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action.isBlockingForbidden(blocker)).isTrue();

        t.resolveCurrentActionUnblocked();
    }

    @Test
    void callOfTheHungryDeadReducesInterceptOrBurnsOneBloodToFailBlock() {
        // [nec]: -1 intercept during block attempt
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), AGAITAS, 1); // NEC
        CardView bob1 = t1.spawnVampire(t1.bob(), ANATOLE, 6);
        bob1.set(Attributes.INTERCEPT, 1);
        CardView call1 = t1.spawnHandCard(t1.alice(), "100279");

        t1.enterMinionPhase(t1.alice());
        ActionView action1 = t1.declareBleed(t1.alice(), alice1);
        t1.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t1.declareBlock(t1.bob(), bob1);
        t1.passActionImpulseTo(t1.alice());
        // Drop to 0 blood: superior [NEC] is NOT usable ([ANK 20210226]: cannot burn 1 blood), but [nec] IS usable
        alice1.set(Attributes.BLOOD, 0);
        assertThat(t1.usableActions(call1, alice1).stream().map(GameActionDefinition::id))
                .contains("100279")
                .doesNotContain("100279_2");
        t1.playAction(t1.alice(), "100279", alice1, call1);
        assertThat(action1.intercept()).isEqualTo(0);

        // [NEC]: burn 1 blood to fail block and forbid re-blocking
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), AGAITAS, 4);
        CardView bob2 = t2.spawnVampire(t2.bob(), ANATOLE, 6);
        bob2.set(Attributes.INTERCEPT, 2);
        CardView call2 = t2.spawnHandCard(t2.alice(), "100279");

        t2.enterMinionPhase(t2.alice());
        ActionView action2 = t2.declareBleed(t2.alice(), alice2);
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t2.declareBlock(t2.bob(), bob2);
        t2.passActionImpulseTo(t2.alice());
        t2.playAction(t2.alice(), "100279_2", alice2, call2);
        assertThat(alice2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(3);
        assertThat(action2.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(action2.isBlockingForbidden(bob2)).isTrue();
    }

    @Test
    void denyGrantsPressInCombatOrStealthAsModifier() {
        // [DEM]: +1 stealth as action modifier during a block attempt
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), ANATOLE, 6); // DEM
        CardView bob1 = t1.spawnVampire(t1.bob(), CALIBAN, 6);
        CardView deny1 = t1.spawnHandCard(t1.alice(), "100524");
        t1.enterMinionPhase(t1.alice());
        ActionView action = t1.declareBleed(t1.alice(), alice1);
        t1.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t1.declareBlock(t1.bob(), bob1);
        t1.passActionImpulseTo(t1.alice());
        t1.playAction(t1.alice(), "100524_2", alice1, deny1);
        assertThat(action.stealth()).isEqualTo(1);

        // [dem]: Press in combat
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), ANATOLE, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), CALIBAN, 6);
        CardView deny2 = t2.spawnHandCard(t2.alice(), "100524");
        CombatView combat = t2.startCombatAtStep(alice2, bob2, CombatStep.PRESS, t2.alice());
        t2.playAction(t2.alice(), "100524", alice2, deny2);
        t2.pressFromEffect(t2.alice(), "100524:inf", "press", PressDirection.CONTINUE);
        assertThat(combat.pressContinues()).isTrue();
        t2.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);
    }

    @Test
    void fataMorganaGrantsStealthOrLimitedBleedAndStealth() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), ANKLA_HOTEP, 6); // CHI
        CardView bob = t.spawnVampire(t.bob(), CALIBAN, 6);
        CardView fm = t.spawnHandCard(t.alice(), "100707");
        int bobPoolBefore = t.bob().pool();

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), alice);

        // Before blocks: only [CHI] +1 bleed (limited) is usable; stealth options are NOT usable
        assertThat(t.usableActions(fm, alice).stream().map(GameActionDefinition::id))
                .containsExactly("100707_2");

        // During a block attempt (intercept >= stealth): [CHI] +1 stealth and +1 bleed (limited) becomes usable
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bob);
        t.passActionImpulseTo(t.alice());
        assertThat(t.usableActions(fm, alice).stream().map(GameActionDefinition::id))
                .containsExactlyInAnyOrder("100707", "100707_2", "100707_3");
        t.playAction(t.alice(), "100707_3", alice, fm);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(action.stealth()).isEqualTo(1);
        assertThat(action.bleedAmount()).isEqualTo(2);
        assertThat(action.hasPlayedLimitedBleedModifier()).isTrue();

        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
    }

    @Test
    void forcedMarchUnlocksPostActionOrGrantsStealthAndBurnsOneBloodOnSuccessOncePerTurn() {
        // [cel][for]: post-action unlock on successful action, once per turn
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), APPOLONIUS, 6); // CEL FOR
        t1.spawnVampire(t1.bob(), CALIBAN, 6);
        CardView fm1 = t1.spawnHandCard(t1.alice(), "100761");
        CardView fm2 = t1.spawnHandCard(t1.alice(), "100761");

        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), alice1);
        t1.advanceActionTo(ActionState.POST_ACTION);
        assertThat(alice1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t1.playAction(t1.alice(), "100761", alice1, fm1);
        assertThat(alice1.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(alice1.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6);
        t1.passAllActionImpulse();

        // Second action same turn: Forced March cannot be played again this turn (POST_ACTION skipped automatically)
        t1.declareBleed(t1.alice(), alice1);
        assertThat(t1.usableActions(fm2, alice1)).isEmpty();
        t1.resolveCurrentActionUnblocked();
        assertThat(alice1.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // [CEL][FOR]: +1 stealth (only usable when stealth is needed); on success burns 1 blood to unlock
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), APPOLONIUS, 5);
        CardView bob2 = t2.spawnVampire(t2.bob(), CALIBAN, 6);
        CardView fmSup = t2.spawnHandCard(t2.alice(), "100761");

        t2.enterMinionPhase(t2.alice());
        ActionView action2 = t2.declareBleed(t2.alice(), alice2);
        assertThat(t2.usableActions(fmSup, alice2)).isEmpty();
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t2.declareBlock(t2.bob(), bob2);
        t2.passActionImpulseTo(t2.alice());
        t2.playAction(t2.alice(), "100761_2", alice2, fmSup);
        assertThat(action2.stealth()).isEqualTo(1);
        t2.passActionImpulseTo(t2.bob());
        t2.ceaseBlock(t2.bob());
        t2.resolveCurrentActionUnblocked();
        assertThat(alice2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        assertThat(alice2.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void formOfTheSerpentAndPlasmicFormCoverStealthManeuverAndDodge() {
        // Form of the Serpent [ser] +1 stealth and [SER] maneuver
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), AMISA, 6); // SER
        CardView bob1 = t1.spawnVampire(t1.bob(), CALIBAN, 6);
        CardView fots1 = t1.spawnHandCard(t1.alice(), "100773");
        CardView fots2 = t1.spawnHandCard(t1.alice(), "100773");

        t1.enterMinionPhase(t1.alice());
        ActionView action1 = t1.declareBleed(t1.alice(), alice1);
        t1.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t1.declareBlock(t1.bob(), bob1);
        t1.passActionImpulseTo(t1.alice());
        t1.playAction(t1.alice(), "100773", alice1, fots1);
        assertThat(action1.stealth()).isEqualTo(1);
        assertThat(alice1.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        t1.passActionImpulseTo(t1.bob());
        t1.ceaseBlock(t1.bob());
        t1.resolveCurrentActionUnblocked();

        CombatView combat1 = t1.startCombatAtStep(alice1, bob1, CombatStep.DETERMINE_RANGE, t1.alice());
        t1.playAction(t1.alice(), "100773_2", alice1, fots2);
        t1.maneuver(t1.alice(), t1.findCombatEffect("100773:sup").id(), "maneuver", CombatRange.LONG);
        assertThat(combat1.range()).isEqualTo(CombatRange.LONG);
        assertThat(alice1.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);

        // Plasmic Form [vic] +1 stealth and [VIC] Strike: dodge
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), CALIBAN, 6); // VIC
        CardView bob2 = t2.spawnVampire(t2.bob(), APPOLONIUS, 6);
        bob2.set(Attributes.STRENGTH, 3);
        CardView pf1 = t2.spawnHandCard(t2.alice(), "101402");
        CardView pf2 = t2.spawnHandCard(t2.alice(), "101402");

        t2.enterMinionPhase(t2.alice());
        ActionView action2 = t2.declareBleed(t2.alice(), alice2);
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t2.declareBlock(t2.bob(), bob2);
        t2.passActionImpulseTo(t2.alice());
        t2.playAction(t2.alice(), "101402", alice2, pf1);
        assertThat(action2.stealth()).isEqualTo(1);
        t2.passActionImpulseTo(t2.bob());
        t2.ceaseBlock(t2.bob());
        t2.resolveCurrentActionUnblocked();

        t2.startCombatAtStep(alice2, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), "101402_2", alice2, pf2);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.advanceCombatTo(CombatStep.PRESS);
        // Paid 1 blood for pf1 + 1 blood for pf2 = 4 blood left, dodged Bob's 3-damage strike
        assertThat(alice2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        t2.finishCombat();
    }

    @Test
    void instantaneousTransformationGrantsStealthOrPostActionUnlockOncePerTurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), DARRELL, 6); // CEL PRO
        CardView bob = t.spawnVampire(t.bob(), CALIBAN, 6);
        CardView it1 = t.spawnHandCard(t.alice(), "100994");
        CardView it2 = t.spawnHandCard(t.alice(), "100994");

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), alice);
        t.advanceActionTo(ActionState.POST_ACTION);
        t.playAction(t.alice(), "100994_2", alice, it1);
        assertThat(alice.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.passAllActionImpulse();

        // On second action same turn, inferior [cel][pro] +1 stealth IS usable during a block attempt
        ActionView action2 = t.declareBleed(t.alice(), alice);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bob);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "100994", alice, it2);
        assertThat(action2.stealth()).isEqualTo(1);

        // Even with another copy in hand, superior [CEL][PRO] remains unavailable this turn (POST_ACTION skipped)
        t.spawnHandCard(t.alice(), "100994");
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        assertThat(alice.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void leverageBurnsEdgeForUnlimitedBleedAndBurnsEdgeIfWouldGainIt() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), ANASTASIA, 3);
        t.spawnVampire(t.bob(), CALIBAN, 6);
        CardView leverage = t.spawnHandCard(t.alice(), "101098");
        int bobPoolBefore = t.bob().pool();

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), alice);

        // Without the Edge, Leverage is NOT usable
        assertThat(t.usableActions(leverage, alice)).isEmpty();

        // Give Alice the Edge -> Leverage is usable, burns the Edge, adds +1 UNLIMITED bleed
        t.game().view().setEdgeHolder(t.alice().id());
        t.playAction(t.alice(), "101098", alice, leverage);
        assertThat(t.game().view().edgeHolderId()).isEmpty();
        assertThat(action.bleedAmount()).isEqualTo(2);
        assertThat(action.hasPlayedLimitedBleedModifier()).isFalse();

        // Bleed succeeds -> Alice would gain the Edge, so it is burned instead
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(t.game().view().edgeHolderId()).isEmpty();
    }

    @Test
    void murmurOfTheFalseWillGrantsLimitedBleedOrRedirectsYoungerVampiresBleed() {
        // [dom]: +1 limited bleed
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), AMBROSIO, 6); // DOM
        t1.spawnVampire(t1.bob(), CALIBAN, 6);
        CardView murmur1 = t1.spawnHandCard(t1.alice(), "101256");

        t1.enterMinionPhase(t1.alice());
        ActionView action1 = t1.declareBleed(t1.alice(), alice1);
        t1.playAction(t1.alice(), "101256", alice1, murmur1);
        assertThat(action1.bleedAmount()).isEqualTo(2);
        assertThat(action1.hasPlayedLimitedBleedModifier()).isTrue();
        t1.resolveCurrentActionUnblocked();

        // [DOM]: redirect bleed from a younger vampire after blocks declined, locking reactor
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView youngerActor = t2.spawnVampire(t2.alice(), ANASTASIA, 3); // cap 3
        CardView olderReactor = t2.spawnVampire(t2.bob(), AMBROSIO, 6); // cap 10, DOM
        CardView murmur2 = t2.spawnHandCard(t2.bob(), "101256");
        int bobPoolBefore = t2.bob().pool();
        int carolPoolBefore = t2.carol().pool();

        t2.enterMinionPhase(t2.alice());
        ActionView action2 = t2.declareBleed(t2.alice(), youngerActor);
        t2.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t2.passActionImpulseTo(t2.bob());
        t2.playAction(t2.bob(), "101256_2", olderReactor, murmur2, Arg.of(Attributes.TARGET_PLAYER, t2.carol()));

        assertThat(olderReactor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(action2.targetPlayerId()).contains(t2.carol().id());
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.bob().pool()).isEqualTo(bobPoolBefore);
        assertThat(t2.carol().pool()).isEqualTo(carolPoolBefore - 1);
    }

    @Test
    void shroudOfAbsenceGrantsStealthAndSuperiorCarriesOverRoundOneSceOnBlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), AMBROSIO, 6); // DOM OBT
        CardView bob = t.spawnVampire(t.bob(), ANATOLE, 6);
        bob.set(Attributes.INTERCEPT, 2);
        CardView shroud = t.spawnHandCard(t.alice(), "101774");

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), alice);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bob);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101774_2", alice, shroud);
        assertThat(action.stealth()).isEqualTo(1);
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        CombatEffectView sceEffect = t.findCombatEffect("101774:sce");
        t.chooseCardStrike(t.alice(), StrikeKind.COMBAT_ENDS, sceEffect, "101774:sce");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6);
    }

    @Test
    void spectralDivinationGrantsStealthAsModifierOrInterceptAsReaction() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), AGAITAS, 6); // NEC
        CardView bob = t.spawnVampire(t.bob(), AGAITAS, 6); // NEC
        CardView sdMod = t.spawnHandCard(t.alice(), "101843");
        CardView sdReact = t.spawnHandCard(t.bob(), "101843");

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), alice);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bob);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101843", alice, sdMod);
        assertThat(action.stealth()).isEqualTo(1);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        t.passActionImpulseTo(t.bob());
        t.playAction(t.bob(), "101843_2", bob, sdReact);
        assertThat(action.intercept()).isEqualTo(1);
        assertThat(bob.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
    }

    @Test
    void tenebrousFormGrantsStealthAndSuperiorRequiresNonObtMinionsToBurnBloodToBlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), AMBROSIO, 6); // OBT
        CardView nonObtVamp = t.spawnVampire(t.bob(), ANATOLE, 4); // no obt
        nonObtVamp.set(Attributes.INTERCEPT, 2);
        CardView obtVamp = t.spawnVampire(t.bob(), ANGELICA, 4); // has OBT
        obtVamp.set(Attributes.INTERCEPT, 2);
        CardView ally = t.spawnAlly(t.bob(), WAR_GHOUL, 4); // ally cannot burn blood
        ally.set(Attributes.INTERCEPT, 2);
        CardView tf = t.spawnHandCard(t.alice(), "101957");

        t.enterMinionPhase(t.alice());
        ActionView action = t.declareBleed(t.alice(), alice);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        // First blocker triggers BLOCK_ATTEMPT so Tenebrous Form [OBT] can be played when stealth is needed
        t.declareBlock(t.bob(), obtVamp);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101957_2", alice, tf);
        assertThat(action.stealth()).isEqualTo(1);
        assertThat(alice.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // Return to SELECT_BLOCKERS to test block-attempt cost enforcement against subsequent blockers
        action.set(Attributes.STEALTH, 3); // exceed obtVamp's intercept 2 so Alice can pass & Bob can cease
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.passActionImpulseTo(t.bob());
        // Ally cannot pay blood cost to attempt to block
        assertThat(action.canMinionPayBlockAttemptCosts(ally)).isFalse();
        // Vampire with OBT pays 0 blood to attempt to block
        assertThat(action.doesCostSpecApplyTo(obtVamp, "BLOOD_NO_OBT:1")).isFalse();
        // Vampire without OBT burns 1 blood when attempting to block
        t.declareBlock(t.bob(), nonObtVamp);
        assertThat(nonObtVamp.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(3);
    }
}
