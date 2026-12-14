package net.vekn.vtes.cards;

import java.util.List;
import java.util.UUID;

import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Anarchs Gangs ({@code Anarchs:PAG}) precon crypt vampires:
 * David Morgan, The Scourge ({@code 200326}), Eddie Gaines ({@code 200400}),
 * Gengis ({@code 200502}), Gerard Rafin ({@code 200510}),
 * Hrothulf ({@code 200608}), and Ruth McGinley ({@code 201212}).
 */
class AnarchsCryptBatch1Test {

    private static final String DAVID_MORGAN = "200326"; // cap 3, +1 intercept vs cap <= 2
    private static final String EDDIE_GAINES = "200400"; // cap 1, skip next unlock after hunt
    private static final String GENGIS = "200502"; // cap 3, Brujah takeover
    private static final String GERARD_RAFIN = "200510"; // cap 6, unlock peek prey hand
    private static final String HROTHULF = "200608"; // cap 8, burn Edge to enter combat
    private static final String RUTH_MCGINLEY = "201212"; // cap 6, first strike with gun
    private static final String ALLISON_MALLER = "200056"; // Brujah
    private static final String MAGNUM = "100001"; // .44 Magnum (gun)
    private static final String IVORY_BOW = "101014"; // Ivory Bow (ranged, not a gun)

    @Test
    void davidMorganGetsInterceptOnlyAgainstCapacityTwoOrLessVampires() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView eddie = t.spawnVampire(t.alice(), EDDIE_GAINES, 1); // cap 1
        CardView gengis = t.spawnVampire(t.alice(), GENGIS, 3); // cap 3
        CardView david = t.spawnVampire(t.bob(), DAVID_MORGAN, 3);

        // Against cap 1 vampire -> +1 intercept
        t.declareBleed(t.alice(), eddie);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), david);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passAllActionImpulse().resolveHandStrikeCombat();

        // Against cap 3 vampire -> 0 intercept
        david.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), gengis);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), david);
        assertThat(t.currentAction().intercept()).isZero();
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passAllActionImpulse().resolveHandStrikeCombat();
    }

    @Test
    void eddieGainesSkipsNextNormalUnlockAfterSuccessfulHunt() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView eddie = t.spawnVampire(t.alice(), EDDIE_GAINES, 0);

        // Hunt succeeds -> Eddie gains 1 blood, locks, and is marked SKIP_NEXT_UNLOCK
        t.playAction(t.alice(), StandardGameActions.HUNT, eddie, null);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        assertThat(eddie.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(1);
        assertThat(eddie.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(eddie.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // Next unlock phase for Alice: Eddie stays locked, flag clears
        t.enterUnlockPhase(t.alice());
        assertThat(eddie.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(eddie.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isFalse();

        // Following unlock phase for Alice: Eddie unlocks normally
        t.enterDiscardPhase(t.alice());
        t.enterUnlockPhase(t.alice());
        assertThat(eddie.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Non-hunt action (bleed) unlocks normally on next unlock phase
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), eddie);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();
        assertThat(eddie.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(eddie.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isFalse();
        t.enterUnlockPhase(t.alice());
        assertThat(eddie.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void gengisCanBeTakenByOtherPlayersBrujahCannotBlockAndReturnsAtEndOfTurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView bobBrujah = t.spawnVampire(t.alice(), ALLISON_MALLER, 4);
        CardView aliceNonBrujah = t.spawnVampire(t.alice(), DAVID_MORGAN, 3);
        CardView gengis = t.spawnVampire(t.bob(), GENGIS, 3);
        CardView bobOtherBrujah = t.spawnVampire(t.bob(), ALLISON_MALLER, 4);
        t.game().reconcile();

        // Non-Brujah and same-controller Brujah cannot use Gengis's takeover action
        assertThat(aliceNonBrujah.usableGameActions())
                .noneMatch(d -> "200502:take_control".equals(d.id()));
        assertThat(bobOtherBrujah.usableGameActions())
                .noneMatch(d -> "200502:take_control".equals(d.id()));
        assertThat(bobBrujah.usableGameActions())
                .anyMatch(d -> "200502:take_control".equals(d.id()));

        // Lock Gengis? First verify unlocked Gengis cannot block the takeover action
        t.playAction(t.alice(), "200502:take_control", bobBrujah, gengis);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        assertThat(t.currentAction().isBlockingForbidden(gengis)).isTrue();
        assertThatThrownBy(() -> t.declareBlock(t.bob(), gengis))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Lock Gengis before resolution to verify he unlocks on takeover
        gengis.set(Attributes.LOCKED, true);
        t.resolveCurrentActionUnblocked();

        assertThat(gengis.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(gengis.controllerId()).isEqualTo(t.alice().id());
        assertThat(gengis.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO)).contains(t.bob().id());

        // End of turn returns Gengis to Bob
        t.game().view().nextTurn();
        t.game().handleAllEvents();
        assertThat(gengis.controllerId()).isEqualTo(t.bob().id());
        assertThat(gengis.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO)).isEmpty();
    }

    @Test
    void gerardRafinLooksAtRandomPreyHandCardDuringUnlockPhase() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView gerard = t.spawnVampire(t.alice(), GERARD_RAFIN, 6);
        CardView bobCard1 = t.spawnHandCard(t.bob(), "100504");
        CardView bobCard2 = t.spawnHandCard(t.bob(), "100244");
        t.game().reconcile();

        // Not usable in Minion phase
        assertThat(t.alice().usableGameActions())
                .noneMatch(d -> "200510:look_prey_hand".equals(d.id()));

        // Usable once during Alice's Unlock phase while Gerard is ready and prey has cards
        t.enterUnlockPhase(t.alice());
        assertThat(t.alice().usableGameActions())
                .anyMatch(d -> "200510:look_prey_hand".equals(d.id()));

        t.playAction(t.alice(), "200510:look_prey_hand", t.alice(), gerard);
        UUID revealed = gerard.optionalId(Attributes.LAST_REVEALED_CARD).orElse(null);
        assertThat(revealed).isIn(bobCard1.id(), bobCard2.id());

        // Cannot be used a second time in the same turn
        assertThat(t.alice().usableGameActions())
                .noneMatch(d -> "200510:look_prey_hand".equals(d.id()));
    }

    @Test
    void hrothulfBurnsEdgeToEnterCombatAndKeepsEdgeIfBlocked() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView hrothulf = t.spawnVampire(t.alice(), HROTHULF, 8);
        CardView bobTarget = t.spawnVampire(t.bob(), DAVID_MORGAN, 3);
        CardView bobBlocker = t.spawnVampire(t.bob(), GERARD_RAFIN, 6);
        t.game().reconcile();

        // Not usable without the Edge
        assertThat(hrothulf.usableGameActions())
                .noneMatch(d -> "200608:enter_combat".equals(d.id()));

        // Give Alice the Edge -> usable
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        assertThat(hrothulf.usableGameActions())
                .anyMatch(d -> "200608:enter_combat".equals(d.id()));

        // Blocked action does NOT burn the Edge [LSJ 20030519]
        t.playAction(t.alice(), "200608:enter_combat", hrothulf, hrothulf,
                Arg.of(Attributes.TARGET_MINION, bobTarget.id()));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob()).declareBlock(t.bob(), bobBlocker);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passAllActionImpulse().resolveHandStrikeCombat();
        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).contains(t.alice().id());

        // NRA: even if unlocked on the same turn after being blocked, cannot repeat 200608:enter_combat
        hrothulf.set(Attributes.LOCKED, false);
        assertThat(hrothulf.usableGameActions())
                .noneMatch(d -> "200608:enter_combat".equals(d.id()));

        // Next turn: unblocked action burns the Edge and enters combat with target
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.playAction(t.alice(), "200608:enter_combat", hrothulf, hrothulf,
                Arg.of(Attributes.TARGET_MINION, bobTarget.id()));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        assertThat(t.game().view().optionalId(Attributes.EDGE_HOLDER)).isEmpty();
        assertThat(t.currentCombat().defendingMinionId()).isEqualTo(bobTarget.id());
        t.resolveHandStrikeCombat();
    }

    @Test
    void ruthMcGinleyGetsFirstStrikeWithGunButNotWithIvoryBow() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView ruth = t.spawnVampire(t.alice(), RUTH_MCGINLEY, 6);
        CardView victim = t.spawnVampire(t.bob(), EDDIE_GAINES, 1); // 1 blood -> 2 damage sends to torpor
        CardView magnum = t.attachInPlayCard(t.alice(), ruth, MAGNUM);
        CardView ivoryBow = t.attachInPlayCard(t.alice(), ruth, IVORY_BOW);

        CombatView combat = t.startCombatAtStep(ruth, victim, CombatStep.CHOOSE_STRIKES, t.alice());
        List<net.vekn.vtes.effects.combat.StrikeCandidate> closeCandidates = combat.legalStrikeCandidates(ruth.id());
        assertThat(closeCandidates)
                .anyMatch(c -> magnum.id().equals(c.weaponCardId()) && c.firstStrike());

        // At LONG range, Ivory Bow (non-gun ranged weapon) does NOT gain First Strike
        combat.setRange(net.vekn.vtes.enums.CombatRange.LONG);
        List<net.vekn.vtes.effects.combat.StrikeCandidate> longCandidates = combat.legalStrikeCandidates(ruth.id());
        assertThat(longCandidates)
                .anyMatch(c -> magnum.id().equals(c.weaponCardId()) && c.firstStrike());
        assertThat(longCandidates)
                .anyMatch(c -> ivoryBow.id().equals(c.weaponCardId()) && !c.firstStrike());
        combat.setRange(net.vekn.vtes.enums.CombatRange.CLOSE);

        // Ruth strikes with .44 Magnum (First Strike) -> sends victim to torpor before victim's hand strike resolves!
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(victim.region()).isEqualTo(Region.TORPOR);
        assertThat(ruth.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6); // took 0 damage!
    }
}
