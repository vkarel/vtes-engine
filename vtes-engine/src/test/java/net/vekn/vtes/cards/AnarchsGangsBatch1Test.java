package net.vekn.vtes.cards;

import net.vekn.vtes.enums.*;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Anarchs Gangs ({@code Anarchs:PAG}) Batch 1 cards:
 * Fake Out ({@code 100693}), Lucky Blow ({@code 101131}),
 * Pushing the Limit ({@code 101524}), Sacrament of Carnage ({@code 101669}),
 * Skin of Rock ({@code 101791}), Thrown Sewer Lid ({@code 101983}),
 * Undead Strength ({@code 102061}), and Meat Hook ({@code 101191}).
 */
class AnarchsGangsBatch1Test {

    private static final String APPOLONIUS = "200126"; // dom CEL FOR POT PRE (cap 10)
    private static final String KARL = "200755"; // pre san FOR POT (cap 6)
    private static final String BRUNHILDE = "200224"; // ANI FOR PRO (cap 8, no pot)

    @Test
    void allBatch1CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : List.of(
                "100693", "101131", "101524", "101669", "101791", "101983", "102061", "101191")) {
            assertThat(t.env().cards().byId(id).isImplemented())
                    .as("Card %s should be marked implemented", id)
                    .isTrue();
        }
    }

    @Test
    void fakeOutGrantsManeuverAndDelaysReplacementUntilAfterCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), KARL, 6);
        CardView bob = t.spawnVampire(t.bob(), BRUNHILDE, 6);
        CardView fakeOut = t.spawnHandCard(t.alice(), "100693");
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), "101791");
        }
        t.spawnLibraryCard(t.alice(), "101791");
        assertThat(t.alice().hand()).hasSize(7);

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.DETERMINE_RANGE, t.alice());
        t.playAction(t.alice(), "100693", alice, fakeOut);
        assertThat(t.alice().delayedReplacementCount()).isEqualTo(1);
        assertThat(t.alice().hand()).hasSize(6);
        assertThat(combat.range()).isEqualTo(CombatRange.LONG);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();

        assertThat(t.alice().delayedReplacementCount()).isZero();
        assertThat(t.alice().hand()).hasSize(7);
    }

    @Test
    void luckyBlowBoostsHandOrMeleeStrikeAndDelaysReplacementUntilAfterCombat() {
        // 1. Hand strike mode (+1 damage, inherits aggravated from Bone Spur, delays replacement)
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), BRUNHILDE, 6);
        CardView bob1 = t1.spawnVampire(t1.bob(), KARL, 6);
        CardView boneSpur = t1.spawnHandCard(t1.alice(), "100237");
        CardView luckyBlow = t1.spawnHandCard(t1.alice(), "101131");
        for (int i = 0; i < 5; i++) {
            t1.spawnHandCard(t1.alice(), "101791");
        }
        t1.spawnLibraryCard(t1.alice(), "101791");
        t1.spawnLibraryCard(t1.alice(), "101791");
        assertThat(t1.alice().hand()).hasSize(7);

        CombatView c1 = t1.startCombatAtStep(alice1, bob1, CombatStep.BEFORE_STRIKES, t1.alice());
        t1.playAction(t1.alice(), "100237", alice1, boneSpur);
        assertThat(t1.alice().hand()).hasSize(7); // Bone Spur replaced immediately

        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.playAction(t1.alice(), "101131", alice1, luckyBlow, Arg.of(Attributes.TARGET_CARD, ""));
        assertThat(t1.alice().hand()).hasSize(6); // Lucky Blow NOT replaced yet
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);

        var aggPacket = c1.pendingDamagePackets().stream()
                .filter(p -> bob1.id().equals(p.targetMinionId()))
                .findFirst().orElseThrow();
        assertThat(aggPacket.initialAmount()).isEqualTo(2);
        assertThat(aggPacket.damageType()).isEqualTo(DamageType.AGGRAVATED);

        t1.finishCombat();
        assertThat(bob1.region()).isEqualTo(Region.TORPOR);
        assertThat(t1.alice().hand()).hasSize(7); // Replaced after combat

        // 2. Melee weapon mode (Meat Hook: str 1 + 1 + Lucky Blow 1 = 3 damage + Meat Hook continue press)
        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), BRUNHILDE, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), KARL, 6);
        CardView meatHook = t2.attachInPlayCard(t2.alice(), alice2, "101191");
        CardView luckyBlow2 = t2.spawnHandCard(t2.alice(), "101131");

        CombatView c2 = t2.startCombatAtStep(alice2, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), "101131", alice2, luckyBlow2, Arg.of(Attributes.TARGET_CARD, meatHook));
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.advanceCombatTo(CombatStep.PRESS);

        assertThat(bob2.blood()).isEqualTo(3); // 6 - 3
        assertThat(c2.availablePressGrants(alice2.id())).isNotEmpty(); // Meat Hook continue press granted
        t2.finishCombat();
    }

    @Test
    void pushingTheLimitAndUndeadStrengthBoostHandAndMeleeWeaponStrikes() {
        // Pushing the Limit [pot] (+2 hand) & [POT] (+3 melee weapon)
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), KARL, 6);
        CardView bob1 = t1.spawnVampire(t1.bob(), BRUNHILDE, 8);
        CardView ptlInf = t1.spawnHandCard(t1.alice(), "101524");

        t1.startCombatAtStep(alice1, bob1, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playAction(t1.alice(), "101524", alice1, ptlInf, Arg.of(Attributes.TARGET_CARD, ""));
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.finishCombat();
        assertThat(alice1.blood()).isEqualTo(4); // 6 - 1 cost - 1 strike
        assertThat(bob1.blood()).isEqualTo(5); // 8 - (1 + 2)

        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), KARL, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), BRUNHILDE, 8);
        CardView meatHook = t2.attachInPlayCard(t2.alice(), alice2, "101191");
        CardView ptlSup = t2.spawnHandCard(t2.alice(), "101524");

        t2.startCombatAtStep(alice2, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playAction(t2.alice(), "101524_2", alice2, ptlSup, Arg.of(Attributes.TARGET_CARD, meatHook));
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.finishCombat();
        assertThat(bob2.blood()).isEqualTo(3); // 8 - (1 + 1 + 3)

        // Undead Strength [pot] (+1 hand, free) & [POT] (+2 melee weapon, free)
        CardTestHarness t3 = CardTestHarness.threePlayer();
        CardView alice3 = t3.spawnVampire(t3.alice(), KARL, 6);
        CardView bob3 = t3.spawnVampire(t3.bob(), BRUNHILDE, 8);
        CardView usInf = t3.spawnHandCard(t3.alice(), "102061");

        t3.startCombatAtStep(alice3, bob3, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.playAction(t3.alice(), "102061", alice3, usInf, Arg.of(Attributes.TARGET_CARD, ""));
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.finishCombat();
        assertThat(alice3.blood()).isEqualTo(5); // 6 - 0 cost - 1 strike
        assertThat(bob3.blood()).isEqualTo(6); // 8 - (1 + 1)

        CardTestHarness t4 = CardTestHarness.threePlayer();
        CardView alice4 = t4.spawnVampire(t4.alice(), KARL, 6);
        CardView bob4 = t4.spawnVampire(t4.bob(), BRUNHILDE, 8);
        CardView meatHook4 = t4.attachInPlayCard(t4.alice(), alice4, "101191");
        CardView usSup = t4.spawnHandCard(t4.alice(), "102061");

        t4.startCombatAtStep(alice4, bob4, CombatStep.CHOOSE_STRIKES, t4.alice());
        t4.playAction(t4.alice(), "102061_2", alice4, usSup, Arg.of(Attributes.TARGET_CARD, meatHook4));
        t4.chooseStrike(t4.bob(), StrikeKind.HAND_STRIKE);
        t4.finishCombat();
        assertThat(bob4.blood()).isEqualTo(4); // 8 - (1 + 1 + 2)
    }

    @Test
    void sacramentOfCarnageDeals2RAtInferiorAnd3RAtSuperior() {
        CardTestHarness t1 = CardTestHarness.threePlayer();
        CardView alice1 = t1.spawnVampire(t1.alice(), KARL, 6);
        CardView bob1 = t1.spawnVampire(t1.bob(), BRUNHILDE, 8);
        CardView sacInf = t1.spawnHandCard(t1.alice(), "101669");

        CombatView c1 = t1.startCombatAtStep(alice1, bob1, CombatStep.CHOOSE_STRIKES, t1.alice());
        c1.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t1.playAction(t1.alice(), "101669", alice1, sacInf);
        t1.chooseStrike(t1.bob(), StrikeKind.NONE);
        t1.finishCombat();
        assertThat(alice1.blood()).isEqualTo(5);
        assertThat(bob1.blood()).isEqualTo(6);

        CardTestHarness t2 = CardTestHarness.threePlayer();
        CardView alice2 = t2.spawnVampire(t2.alice(), KARL, 6);
        CardView bob2 = t2.spawnVampire(t2.bob(), BRUNHILDE, 8);
        CardView sacSup = t2.spawnHandCard(t2.alice(), "101669");

        CombatView c2 = t2.startCombatAtStep(alice2, bob2, CombatStep.CHOOSE_STRIKES, t2.alice());
        c2.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t2.playAction(t2.alice(), "101669_2", alice2, sacSup);
        t2.chooseStrike(t2.bob(), StrikeKind.NONE);
        t2.finishCombat();
        assertThat(alice2.blood()).isEqualTo(5);
        assertThat(bob2.blood()).isEqualTo(5);
    }

    @Test
    void skinOfRockPrevents1AtInferiorAnd2AtSuperiorWithoutCarryover() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), KARL, 6);
        CardView bob = t.spawnVampire(t.bob(), BRUNHILDE, 6);
        CardView carrion = t.spawnHandCard(t.bob(), "100301");
        CardView skinInf = t.spawnHandCard(t.alice(), "101791");
        CardView skinSup = t.spawnHandCard(t.alice(), "101791");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        // Cannot play without pending damage
        assertThat(t.game().gameActionDefinitions().byId("101791")
                .isUsable(t.game(), skinInf, alice)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("101791_2")
                .isUsable(t.game(), skinSup, alice)).isFalse();

        // Bob plays Carrion Crows (1 environmental damage) + strikes for 1 -> two 1-damage packets on Alice
        t.passCombatImpulse(t.alice()).playAction(t.bob(), "100301", bob, carrion);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        var alicePackets = combat.pendingDamagePackets().stream()
                .filter(p -> alice.id().equals(p.targetMinionId()))
                .toList();
        assertThat(alicePackets).hasSize(2);

        // Play Skin of Rock [FOR] (prevent 2): splits across simultaneous packets in the same DAMAGE_RESOLUTION
        t.passCombatImpulseTo(t.alice()).playAction(t.alice(), "101791_2", alice, skinSup);
        UUID skinSupEffId = t.findCombatEffectByCard(alice, "101791").id();
        t.preventDamage(t.alice(), alicePackets.get(0).packetId(), skinSupEffId, "prevent", 1);
        t.passCombatImpulseTo(t.alice());
        t.preventDamage(t.alice(), alicePackets.get(1).packetId(), skinSupEffId, "prevent", 1);
        t.passCombatStep(); // Bob's pending 1 damage resolves -> DAMAGE_RESOLUTION completes
        assertThat(alice.blood()).isEqualTo(6);
        // After DAMAGE_RESOLUTION finishes, Skin of Rock [FOR] expires and cannot carry over to a later strike
        assertThat(combat.attachedEffects()).noneMatch(e -> e.id().equals(skinSupEffId));

        // Verify [FOR] unused 2nd point does not carry over across separate DAMAGE_RESOLUTION steps
        // and [for] prevents 1 damage in a single DAMAGE_RESOLUTION step
        combat.clearRoundTrackers();
        combat.set(Attributes.COMBAT_ROUND, 2);
        int singlePktId = combat.nextDamageSequence();
        combat.addPendingDamagePacket(net.vekn.vtes.effects.combat.DamagePacket.builder()
                .packetId(singlePktId).targetMinionId(alice.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.setImpulsePlayer(t.alice().id());
        CardView skinSup2 = t.spawnHandCard(t.alice(), "101791");
        t.playAction(t.alice(), "101791_2", alice, skinSup2);
        UUID skinSup2EffId = t.findCombatEffectByCard(alice, "101791").id();
        t.preventDamage(t.alice(), singlePktId, skinSup2EffId, "prevent", 1);
        // Unused 2nd point expired when DAMAGE_RESOLUTION completed — cannot carry over to later damage!
        assertThat(combat.attachedEffects()).noneMatch(e -> e.id().equals(skinSup2EffId));

        // Play Skin of Rock [for] (prevent 1) on a subsequent 1-damage packet
        int thirdPktId = combat.nextDamageSequence();
        combat.addPendingDamagePacket(net.vekn.vtes.effects.combat.DamagePacket.builder()
                .packetId(thirdPktId).targetMinionId(alice.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(bob.id())
                .damageType(DamageType.NORMAL).initialAmount(1).build());
        combat.setStep(CombatStep.DAMAGE_RESOLUTION);
        combat.setImpulsePlayer(t.alice().id());
        t.playAction(t.alice(), "101791", alice, skinInf);
        UUID skinInfEffId = combat.attachedEffects().stream()
                .filter(e -> "101791:inf".equals(e.definition().id()))
                .findFirst().orElseThrow().id();
        t.preventDamage(t.alice(), thirdPktId, skinInfEffId, "prevent", 1);
        t.finishCombat();

        assertThat(alice.blood()).isEqualTo(6);
    }

    @Test
    void thrownSewerLidRequiresLongRangeDeals3RAndSuperiorGrantsRoundPress() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), KARL, 6);
        CardView bob = t.spawnVampire(t.bob(), BRUNHILDE, 8);
        CardView lid = t.spawnHandCard(t.alice(), "101983");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        // Unusable at CLOSE range
        assertThat(t.game().gameActionDefinitions().byId("101983")
                .isUsable(t.game(), lid, alice)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("101983_2")
                .isUsable(t.game(), lid, alice)).isFalse();

        // Usable at LONG range: deals 3R and grants optional press for this round
        combat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t.playAction(t.alice(), "101983_2", alice, lid);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);

        assertThat(bob.blood()).isEqualTo(5); // 8 - 3
        t.pressFromEffect(t.alice(), "101983:press", "press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);
        // Optional press expired after Round 1
        assertThat(combat.attachedEffects().stream()
                .filter(e -> "101983:press".equals(e.definition().id()))).isEmpty();
        combat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void meatHookEquipsStrikesOncePerRoundGrantsContinuePressOncePerCombatAndPotenceCanDestroyWithFirstStrike() {
        // 1. Equip action at +1 stealth, 0 cost
        CardTestHarness tEquip = CardTestHarness.threePlayer();
        CardView equipper = tEquip.spawnVampire(tEquip.alice(), APPOLONIUS, 8);
        CardView hookInHand = tEquip.spawnHandCard(tEquip.alice(), "101191");
        tEquip.enterMinionPhase(tEquip.alice());
        tEquip.playAction(tEquip.alice(), "101191", equipper, hookInHand);
        tEquip.resolveCurrentActionUnblocked();
        assertThat(hookInHand.region()).isEqualTo(Region.IN_PLAY);
        assertThat(equipper.attachedViews()).contains(hookInHand);

        // 2. Strike: str+1, once per round (second copy allowed), continue press once per combat (only if not dodged)
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), APPOLONIUS, 8);
        CardView bob = t.spawnVampire(t.bob(), BRUNHILDE, 8);
        CardView hook1 = t.attachInPlayCard(t.alice(), alice, "101191");
        CardView hook2 = t.attachInPlayCard(t.alice(), alice, "101191");
        CardView blur = t.spawnHandCard(t.alice(), "100227");

        CombatView combat = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), hook1, "101191:strike");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        t.passCombatImpulseTo(t.alice()).playAction(t.alice(), "100227", alice, blur); // 1 additional strike
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES); // Additional strike pass 1
        assertThat(combat.strikePass()).isEqualTo(1);
        // Same hook1 cannot be used twice in the same round, but second copy hook2 CAN
        assertThatThrownBy(() -> t.chooseWeaponStrike(t.alice(), hook1, "101191:strike"))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.chooseWeaponStrike(t.alice(), hook2, "101191:strike");

        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(bob.blood()).isEqualTo(4); // 8 - 2 - 2
        // Continue press granted by hook1 -> press to continue into Round 2
        t.pressFromEffect(t.alice(), "101191:press", "press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(combat.round()).isEqualTo(2);
        // Round 2: striking with hook1 again does NOT grant a second press (once each combat per Meat Hook)
        t.chooseWeaponStrike(t.alice(), hook1, "101191:strike");
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(combat.availablePressGrants(alice.id())).isEmpty();
        t.finishCombat();

        // 3. Opposing vampire with [pot] destroys Meat Hook at CLOSE range as First Strike costing 1 blood
        CardTestHarness tDestroy = CardTestHarness.threePlayer();
        CardView bearer = tDestroy.spawnVampire(tDestroy.alice(), BRUNHILDE, 6);
        CardView potVamp = tDestroy.spawnVampire(tDestroy.bob(), KARL, 6);
        CardView hook = tDestroy.attachInPlayCard(tDestroy.alice(), bearer, "101191");
        hook.syncProvidedGameActions();

        CombatView cDestroy = tDestroy.startCombatAtStep(bearer, potVamp, CombatStep.CHOOSE_STRIKES, tDestroy.alice());
        tDestroy.chooseWeaponStrike(tDestroy.alice(), hook, "101191:strike");
        assertThat(tDestroy.game().gameActionDefinitions().byId("101191:destroy")
                .isUsable(tDestroy.game(), hook, potVamp)).isTrue();
        tDestroy.playAction(tDestroy.bob(), "101191:destroy", potVamp, hook);
        tDestroy.finishCombat();

        // Karl paid 1 blood (6 -> 5), Meat Hook destroyed in First Strike -> bearer's weapon strike fizzles!
        assertThat(potVamp.blood()).isEqualTo(5);
        assertThat(hook.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bearer.attachedViews()).doesNotContain(hook);
        assertThat(tDestroy.game().view().currentCombat()).isEmpty();
    }
}
