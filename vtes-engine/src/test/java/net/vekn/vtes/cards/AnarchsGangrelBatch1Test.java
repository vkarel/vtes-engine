package net.vekn.vtes.cards;

import net.vekn.vtes.enums.*;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Anarchs Gangrel ({@code Anarchs:PG}) Batch 1 (7 non-combat cards):
 * Horrific Countenance (100936), The Kiss of Ra (101062), Uncontrollable Rage (102058),
 * Force of Will (100759), Frenzy (100791), Rötschreck (101654), and Secret Horde (101707).
 */
class AnarchsGangrelBatch1Test {

    @Test
    void allBatch1CardsAreImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : List.of("100936", "101062", "102058", "100759", "100791", "101654", "101707")) {
            assertThat(t.env().cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void horrificCountenanceUnlocksBlockerAndMakesActionUnblockable() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8); // Gangrel FOR PRO
        CardView colin = t.spawnVampire(t.bob(), "200286", 3);
        CardView horrific = t.spawnHandCard(t.alice(), "100936");

        int bobPoolBefore = t.bob().pool();
        ActionView action = t.declareBleed(t.alice(), brunhilde);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), colin);
        // Bob passes -> Alice declares blocked -> Bob passes -> opens ACTION_BLOCKED modifier window for Alice
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());

        assertThat(action.state()).isEqualTo(ActionState.ACTION_BLOCKED);
        assertThat(t.game().view().currentCombat()).isEmpty();

        // Alice plays Horrific Countenance (4 blood)
        t.playAction(t.alice(), "100936", brunhilde, horrific);
        assertThat(brunhilde.blood()).isEqualTo(4);
        assertThat(colin.optionalBoolean(Attributes.LOCKED, true)).isFalse();
        assertThat(action.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        assertThat(action.isBlockingForbidden(colin)).isTrue();
        assertThat(t.game().view().currentCombat()).isEmpty();

        // Action finishes unblocked and bleeds Bob for 1
        t.passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void theKissOfRaCancelsBlockBurnsTwoBloodEndsActionAndSuperiorSendsToTorpor() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8); // FOR
        CardView camille = t.spawnVampire(t.bob(), "200240", 5); // has FOR -> ineligible blocker
        CardView colin = t.spawnVampire(t.bob(), "200286", 3); // no FOR -> eligible blocker
        CardView kiss1 = t.spawnHandCard(t.alice(), "101062");
        CardView kiss2 = t.spawnHandCard(t.alice(), "101062");

        // Negative: blocker has [for] -> Kiss of Ra is not usable
        t.declareBleed(t.alice(), brunhilde);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), camille);
        assertThat(t.game().gameActionDefinitions().byId("101062").isUsable(t.game(), kiss1, brunhilde)).isFalse();
        t.currentAction().set(Attributes.STEALTH, 1);
        t.ceaseBlock(t.bob()).passActionImpulse(t.alice());
        t.currentAction().set(Attributes.STEALTH, 0);

        // Inferior [for]: blocker without [for] burns 2 blood, action ends without combat, no NRA block on repeat
        t.declareBlock(t.bob(), colin);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101062", brunhilde, kiss1);
        assertThat(brunhilde.blood()).isEqualTo(5);
        assertThat(colin.blood()).isEqualTo(1);
        assertThat(colin.region()).isEqualTo(Region.READY);
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentCombat()).isEmpty();

        // Brunhilde can undertake the same action again once unlocked (action was canceled before resolution)
        brunhilde.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), brunhilde);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        colin.set(Attributes.BLOOD, 3);
        t.declareBlock(t.bob(), colin);
        t.passActionImpulseTo(t.alice());

        // Superior [FOR]: blocker burns 2 blood AND is sent to torpor
        t.playAction(t.alice(), "101062_2", brunhilde, kiss2);
        assertThat(brunhilde.blood()).isEqualTo(2);
        assertThat(colin.blood()).isEqualTo(1);
        assertThat(colin.region()).isEqualTo(Region.TORPOR);
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void uncontrollableRageGrantsAggravatedBonusHandDamageAsActionAnnounced() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8); // PRO
        CardView colin = t.spawnVampire(t.bob(), "200286", 5);
        CardView rage = t.spawnHandCard(t.alice(), "102058");

        ActionView action = t.declareBleed(t.alice(), brunhilde);
        assertThat(action.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);

        // Superior [PRO]: +2 hand strike damage, aggravated (2 blood cost)
        t.playAction(t.alice(), "102058_2", brunhilde, rage);
        assertThat(brunhilde.blood()).isEqualTo(6);
        assertThat(action.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);

        // Bob blocks -> combat begins with Uncontrollable Rage carried over
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), colin);
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        assertThat(combat.handStrikeDamageBonus(brunhilde.id())).isEqualTo(2);
        assertThat(combat.handStrikeDamageType(brunhilde.id())).isEqualTo(DamageType.AGGRAVATED);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        // Brunhilde deals 1 (strength) + 2 = 3 aggravated damage to Colin
        assertThat(combat.pendingDamagePackets()).anyMatch(p ->
                colin.id().equals(p.targetMinionId())
                        && p.damageType() == DamageType.AGGRAVATED
                        && p.initialAmount() == 3);
    }

    @Test
    void forceOfWillRequiresLockedVampireAndAppliesPostResolutionAggravatedDamage() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8); // FOR
        CardView colin = t.spawnVampire(t.bob(), "200286", 5);
        CardView fow1 = t.spawnHandCard(t.alice(), "100759");
        CardView fow2 = t.spawnHandCard(t.alice(), "100759");
        CardView kiss = t.spawnHandCard(t.alice(), "101062");

        // Negative: cannot be used by an unlocked vampire
        assertThatThrownBy(() -> t.chooseAction(t.alice(), "100759", brunhilde, fow1))
                .isInstanceOf(EngineInvalidArgumentException.class);

        // Positive [for] unblocked: locked vampire bleeds at +1 (total 2), then takes 2 unpreventable aggravated damage
        brunhilde.set(Attributes.LOCKED, true);
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "100759", brunhilde, fow1);
        t.resolveCurrentActionUnblocked();

        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        // 8 - 1 (blood cost) - 2 (aggravated damage burns 1 blood for 1st point, torpor on 2nd) -> torpor
        assertThat(brunhilde.region()).isEqualTo(Region.TORPOR);

        // Positive: canceled before resolution by The Kiss of Ra -> NO Force of Will post-resolution damage!
        brunhilde.moveTo(Region.READY);
        brunhilde.set(Attributes.BLOOD, 8);
        brunhilde.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), "100759_2", brunhilde, fow2); // 1 blood cost -> 7 blood
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), colin);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101062", brunhilde, kiss); // 3 blood cost (Force of Will cost unpaid on cancel) -> 5 blood
        assertThat(brunhilde.region()).isEqualTo(Region.READY);
        assertThat(brunhilde.blood()).isEqualTo(5);
    }

    @Test
    void secretHordeInvestsXPoolAndWithdrawsOneBloodPerMasterAction() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView hordeZero = t.spawnHandCard(t.alice(), "101707");
        CardView hordeTwo = t.spawnHandCard(t.alice(), "101707");

        // X = 0 burns immediately
        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 5);
        t.playMaster(t.alice(), hordeZero, Arg.of(Attributes.AMOUNT, "0"));
        assertThat(t.alice().pool()).isEqualTo(poolBefore);
        assertThat(hordeZero.region()).isEqualTo(Region.ASH_HEAP);

        // X = 2 pays 2 pool and enters play with 4 blood
        t.playMaster(t.alice(), hordeTwo, Arg.of(Attributes.AMOUNT, "2"));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(hordeTwo.isInPlay()).isTrue();
        assertThat(hordeTwo.blood()).isEqualTo(4);

        // Withdraw 1 blood -> pool 4 times; burns when empty
        for (int i = 1; i <= 3; i++) {
            t.alice().set(Attributes.MASTER_ACTIONS, 1);
            t.playAction(t.alice(), "101707:withdraw", t.alice(), hordeTwo);
            assertThat(hordeTwo.isInPlay()).isTrue();
            assertThat(hordeTwo.blood()).isEqualTo(4 - i);
            assertThat(t.alice().pool()).isEqualTo(poolBefore - 2 + i);
        }
        t.alice().set(Attributes.MASTER_ACTIONS, 1);
        t.playAction(t.alice(), "101707:withdraw", t.alice(), hordeTwo);
        assertThat(hordeTwo.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 2);
    }

    @Test
    void frenzyForbidsEquipmentAndPressToEndAndAddsContinuePressForRound() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8);
        CardView colin = t.spawnVampire(t.bob(), "200286", 5);
        CardView magnum = t.spawnInPlayCard(t.alice(), "100001"); // .44 Magnum
        brunhilde.attachView(magnum);
        magnum.set(Attributes.ATTACHED_TO, brunhilde.id());
        CardView frenzy = t.spawnHandCard(t.bob(), "100791");

        // Start combat in Alice's turn -> Bob is non-active player
        t.declareBleed(t.alice(), brunhilde);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), colin);
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        // Alice passes impulse in BEFORE_RANGE -> Bob now holds combat impulse
        t.passCombatImpulse(t.alice());
        t.bob().set(Attributes.MASTER_ACTIONS, 1);

        // Bob plays Frenzy out-of-turn on Alice's Brunhilde
        t.playMaster(t.bob(), frenzy, Arg.of(Attributes.TARGET_MINION, brunhilde));
        assertThat(frenzy.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(combat.isEquipmentForbidden(brunhilde.id())).isTrue();
        assertThat(combat.isPressToEndForbidden(brunhilde.id())).isTrue();
        assertThat(combat.pressContinues()).isTrue();

        // Brunhilde cannot strike with .44 Magnum in round 1
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.legalStrikeCandidates(brunhilde.id()))
                .noneMatch(c -> c.kind() == StrikeKind.WEAPON_STRIKE);

        // Complete strikes -> press step automatically continues to round 2 without extra press
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(combat.pressContinues()).isTrue();
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
        // End of round 1 -> continues to round 2; Frenzy effect expires
        t.passCombatImpulse(t.alice()).passCombatImpulse(t.bob());
        assertThat(combat.round()).isEqualTo(2);
        assertThat(combat.isEquipmentForbidden(brunhilde.id())).isFalse();
        assertThat(combat.isPressToEndForbidden(brunhilde.id())).isFalse();
    }

    @Test
    void rotschreckEndsCombatLocksAndSendsToTorporPreventsUnlockAndBurnsNextUnlock() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8); // PRO
        CardView colin = t.spawnVampire(t.bob(), "200286", 5);
        CardView rage = t.spawnHandCard(t.alice(), "102058");
        CardView rotschreck = t.spawnHandCard(t.bob(), "101654");

        // Alice plays Uncontrollable Rage [PRO] so Brunhilde's hand strikes are aggravated
        t.declareBleed(t.alice(), brunhilde);
        t.playAction(t.alice(), "102058_2", brunhilde, rage);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), colin);
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.range()).isEqualTo(CombatRange.CLOSE);

        // Negative: before any aggravated strike is declared, Rötschreck is not usable
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(combat.isRotschreckTargetEligible(colin.id())).isFalse();

        // Alice declares aggravated HAND_STRIKE -> impulse passes to Bob in CHOOSE_STRIKES
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThat(combat.isStrikeAttemptingAggravatedDamage(brunhilde.id())).isTrue();
        assertThat(combat.isRotschreckTargetEligible(colin.id())).isTrue();

        // Bob plays Rötschreck out-of-turn on Colin (receiving the aggravated strike)
        t.playMaster(t.bob(), rotschreck, Arg.of(Attributes.TARGET_MINION, colin));

        // During END_OF_COMBAT, Rötschreck is attached and torpor is pending until combat actually ends
        assertThat(combat.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(colin.region()).isEqualTo(Region.READY);
        assertThat(rotschreck.isInPlay()).isTrue();
        assertThat(rotschreck.optionalId(Attributes.ATTACHED_TO)).contains(colin.id());

        // Combat finishes without being restarted -> Colin is locked and sent to torpor
        t.finishCombat();
        assertThat(colin.region()).isEqualTo(Region.TORPOR);
        assertThat(colin.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Even if rescued to READY before Bob's next unlock phase, Colin does NOT unlock as normal
        // and Rötschreck burns during Bob's next unlock phase
        colin.moveTo(Region.READY);
        colin.set(Attributes.LOCKED, true);
        t.game().view().nextTurn(); // Bob's UNLOCK phase
        t.game().handleAllEvents();

        assertThat(colin.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.game().view().canEndCurrentPhase()).isFalse();
        t.playAction(t.bob(), "101654:burn_on_unlock", t.bob(), rotschreck);
        assertThat(rotschreck.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().canEndCurrentPhase()).isTrue();
    }

    @Test
    void rotschreckTorporFizzlesWhenTargetedMinionRestartsCombatWithPsycheOrTelepathicTracking() {
        // Case A: Psyche! [CEL] starts a new combat at END_OF_COMBAT -> Rötschreck's torpor fizzles
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView brunhilde1 = t1.spawnVampire(t1.alice(), "200224", 8); // PRO
        CardView felicia1 = t1.spawnVampire(t1.bob(), "200461", 5); // pre AUS CEL
        CardView rage1 = t1.spawnHandCard(t1.alice(), "102058");
        CardView rotschreck1 = t1.spawnHandCard(t1.bob(), "101654");
        CardView psyche = t1.spawnHandCard(t1.bob(), "101507");

        t1.declareBleed(t1.alice(), brunhilde1);
        t1.playAction(t1.alice(), "102058_2", brunhilde1, rage1);
        t1.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t1.declareBlock(t1.bob(), felicia1);
        t1.passAllActionImpulse();

        CombatView combat1 = t1.currentCombat();
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.bob().set(Attributes.MASTER_ACTIONS, 1);
        t1.playMaster(t1.bob(), rotschreck1, Arg.of(Attributes.TARGET_MINION, felicia1));
        assertThat(combat1.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(combat1.optionalId(Attributes.ROTSCHRECK_PENDING_TARGET)).contains(felicia1.id());

        // Felicia restarts combat with Psyche! [CEL] during END_OF_COMBAT
        t1.passCombatImpulse(t1.alice());
        t1.playAction(t1.bob(), "101507_2", felicia1, psyche);
        assertThat(combat1.optionalId(Attributes.ROTSCHRECK_PENDING_TARGET)).isEmpty();

        // Combat 1 finishes without sending Felicia to torpor, launching Combat 2 immediately
        t1.passCombatImpulse(t1.alice()).passCombatImpulse(t1.bob());
        assertThat(felicia1.region()).isEqualTo(Region.READY);
        assertThat(t1.game().view().currentCombat()).isPresent();
        CombatView combat2 = t1.currentCombat();
        assertThat(combat2.id()).isNotEqualTo(combat1.id());
        combat2.enterEndOfCombat();
        t1.finishCombat();
        assertThat(felicia1.region()).isEqualTo(Region.READY);

        // Case B: Telepathic Tracking [AUS] restarts combat into round 2 -> Rötschreck's torpor fizzles
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView brunhilde2 = t2.spawnVampire(t2.alice(), "200224", 8); // PRO
        CardView felicia2 = t2.spawnVampire(t2.bob(), "200461", 5); // pre AUS CEL
        CardView rage2 = t2.spawnHandCard(t2.alice(), "102058");
        CardView rotschreck2 = t2.spawnHandCard(t2.bob(), "101654");
        CardView tracking = t2.spawnHandCard(t2.bob(), "101950");

        t2.declareBleed(t2.alice(), brunhilde2);
        t2.playAction(t2.alice(), "102058_2", brunhilde2, rage2);
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t2.declareBlock(t2.bob(), felicia2);
        t2.passAllActionImpulse();

        CombatView c2 = t2.currentCombat();
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.bob().set(Attributes.MASTER_ACTIONS, 1);
        t2.playMaster(t2.bob(), rotschreck2, Arg.of(Attributes.TARGET_MINION, felicia2));
        assertThat(c2.step()).isEqualTo(CombatStep.END_OF_COMBAT);

        // Felicia continues combat into round 2 via Telepathic Tracking [AUS]
        t2.passCombatImpulse(t2.alice());
        t2.playAction(t2.bob(), "101950_2", felicia2, tracking);
        assertThat(c2.round()).isEqualTo(2);
        assertThat(c2.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(c2.optionalId(Attributes.ROTSCHRECK_PENDING_TARGET)).isEmpty();

        // Ending round 2 leaves Felicia in READY (torpor fizzled)
        c2.enterEndOfCombat();
        t2.finishCombat();
        assertThat(felicia2.region()).isEqualTo(Region.READY);
    }
}
