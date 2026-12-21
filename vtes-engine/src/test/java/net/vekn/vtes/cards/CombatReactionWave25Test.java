package net.vekn.vtes.cards;

import net.vekn.vtes.cards.library.LibraryCardSupport;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 25 — remaining {@code Combat / Reaction} cards:
 * <ul>
 *   <li>{@code 100005} — Abandoning the Flesh</li>
 *   <li>{@code 100447} — Crimson Fury</li>
 *   <li>{@code 101307} — The Oath</li>
 *   <li>{@code 101581} — Reform Body</li>
 * </ul>
 */
class CombatReactionWave25Test {

    // Vampire with dem, ani, vic set as needed
    private static final String VAMPIRE_A = "200694";
    private static final String VAMPIRE_B = "200558";

    @Test
    void shouldMarkAllFourCombatReactionCardsImplemented() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : new String[]{"100005", "100447", "101307", "101581"}) {
            assertThat(t.cards().byId(id).isImplemented()).as("card %s implemented", id).isTrue();
        }
    }

    @Test
    void shouldRemoveVampireFromGamePutAbandoningTheFleshInPlayAndGrantBleedBonus() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView victim = t.spawnVampire(t.bob(), VAMPIRE_B, 2);
        victim.set(Disciplines.DEMENTATION, "INFERIOR");
        CardView secondDem = t.spawnVampire(t.bob(), VAMPIRE_A, 5);
        secondDem.set(Disciplines.DEMENTATION, "INFERIOR");
        CardView attacker = t.spawnVampire(t.alice(), VAMPIRE_A, 6);

        CombatView combat = t.startCombatAtStep(attacker, victim, CombatStep.DAMAGE_RESOLUTION, t.bob());
        combat.recordPendingRegionChange(new PendingRegionChange(
                victim.id(), Region.ASH_HEAP, RegionChangeCause.UNMENDED_DAMAGE));
        CardView abandoning = t.spawnHandCard(t.bob(), "100005");
        t.playAction(t.bob(), "100005:combat", victim, abandoning);

        assertThat(victim.region()).isEqualTo(Region.REMOVED);
        assertThat(abandoning.region()).isEqualTo(Region.IN_PLAY);
        assertThat(combat.isBeingBurned(victim.id())).isFalse();
        t.finishCombat();

        // Bob can now lock Abandoning the Flesh during a bleed by a [dem] vampire for +1 bleed
        t.enterMinionPhase(t.bob());
        int carolPoolBefore = t.carol().pool();
        t.declareBleed(t.bob(), secondDem);
        t.playAction(t.bob(), "100005:bleed", secondDem, abandoning);
        t.resolveCurrentActionUnblocked();

        assertThat(abandoning.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 2);
    }

    @Test
    void shouldCancelDiablerieWithInferiorCrimsonFuryAndBurnBothWithSuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView diablerist = t.spawnVampire(t.alice(), VAMPIRE_A, 5);
        CardView victim = t.spawnTorporVampire(t.bob(), VAMPIRE_B, 2);
        victim.set(Disciplines.ANIMALISM, "INFERIOR");

        // Inferior [ani]: cancels diablerie and diablerist burns 1 blood
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, diablerist, diablerist,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, victim));
        t.passActionImpulseTo(t.bob());
        CardView cfInf = t.spawnHandCard(t.bob(), "100447");
        t.playAction(t.bob(), "100447:inf_reaction", victim, cfInf);
        t.resolveCurrentActionUnblocked();

        assertThat(victim.region()).isEqualTo(Region.TORPOR);
        assertThat(diablerist.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Superior [ANI]: burns both victim and diablerist (use a second diablerist to satisfy NRA)
        CardView diablerist2 = t.spawnVampire(t.alice(), VAMPIRE_A, 5);
        victim.set(Disciplines.ANIMALISM, "SUPERIOR");
        victim.set(Attributes.BLOOD, 2);
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, diablerist2, diablerist2,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, victim));
        t.passActionImpulseTo(t.bob());
        CardView cfSup = t.spawnHandCard(t.bob(), "100447");
        t.playAction(t.bob(), "100447:sup_reaction", victim, cfSup);
        t.resolveCurrentActionUnblocked();

        assertThat(victim.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(diablerist2.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void shouldSaveFromBurnAndGainTwoBloodWithSuperiorReformBody() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView attacker = t.spawnVampire(t.alice(), VAMPIRE_A, 6);
        CardView victim = t.spawnVampire(t.bob(), VAMPIRE_B, 1);
        victim.set(Disciplines.VICISSITUDE, "SUPERIOR");

        CombatView combat = t.startCombatAtStep(attacker, victim, CombatStep.DAMAGE_RESOLUTION, t.bob());
        combat.recordPendingRegionChange(new PendingRegionChange(
                victim.id(), Region.ASH_HEAP, RegionChangeCause.UNMENDED_DAMAGE));
        CardView reform = t.spawnHandCard(t.bob(), "101581");
        t.playAction(t.bob(), "101581:sup_combat", victim, reform);

        assertThat(combat.isBeingBurned(victim.id())).isFalse();
        assertThat(combat.isGoingToTorpor(victim.id())).isTrue();
        assertThat(victim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void shouldPlaceOathCountersAndForbidBlockingAtTwoCounters() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView bobVamp = t.spawnVampire(t.bob(), VAMPIRE_B, 4);
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMPIRE_A, 6);

        // First oath counter via combat (triggered after Alice stole/gained blood)
        CombatView oathCombat = t.startStandaloneCombat(aliceVamp, bobVamp);
        oathCombat.recordOathEligiblePair(aliceVamp.id(), bobVamp.id());
        t.passCombatImpulseTo(t.bob());
        CardView oath = t.spawnHandCard(t.bob(), "101307");
        t.playAction(t.bob(), "101307:combat", bobVamp, oath);
        assertThat(LibraryCardSupport.oathCountersFrom(aliceVamp, bobVamp.id())).isEqualTo(1);
        assertThat(oath.region()).isEqualTo(Region.IN_PLAY);
        assertThat(oath.attachedToId()).contains(bobVamp.id());
        t.resolveHandStrikeCombat();

        // Second oath counter via directed action provided by The Oath
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), "101307:add_counter", bobVamp, oath,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(LibraryCardSupport.oathCountersFrom(aliceVamp, bobVamp.id())).isEqualTo(2);

        // Alice's vampire with 2 oath counters from Bob's vampire is now forbidden from blocking Bob's vampire
        bobVamp.set(Attributes.LOCKED, false);
        t.declareBleed(t.bob(), bobVamp);
        assertThat(t.currentAction().isBlockingForbidden(aliceVamp)).isTrue();
    }
}
