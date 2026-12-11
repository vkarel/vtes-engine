package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 11H Group 2 crypt vampires (the final 2 non-deferred Group 2 Part 1
 * special-text vampires: {@code 200019} Agaitas, The Scholar of Antiquities and {@code 200036}
 * Al-Ashrad, Amr of Alamut (ADV)).
 */
class VampireWave11HTest {

    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master, 0 cost)
    private static final String CARD_DRAIN_ESSENCE = "100582";  // Drain Essence ([tha] strike, not round 1)
    private static final String CARD_CAULDRON = "100309";       // Cauldron of Blood ([tha] strike, not round 1)
    private static final String CARD_ELDRITCH = "100624";       // Eldritch Glimmer ([tha] strike, not round 1)
    private static final String CARD_WALK_OF_FLAME = "102139";  // Walk of Flame ([tha] strike, not round 1)
    private static final String CARD_ANCILLA_EMP = "100065";    // Ancilla Empowerment (Political Action)
    private static final String VAMP_THA_OTHER = "200246";      // Carmen (Tremere antitribu, THA, cap 5)
    private static final String VAMP_BOB_DUMMY = "200003";      // Aaron Duggan (cap 2)

    @Test
    void agaitasDrawsReplacementFaceUpFromPreysLibraryWhenArmed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView agaitas = t.spawnVampire(t.alice(), "200019", 6);
        CardView aliceOwnLib = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        CardView bobPreyLib = t.spawnLibraryCard(t.bob(), CARD_DRAIN_ESSENCE);

        // Give both Alice and Bob 7 cards in hand so neither auto-draws library cards early
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        }
        CardView playedMaster = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();
        t.enterMasterPhase(t.alice(), 2);

        // Arm Agaitas so next replacement draw comes face-up from prey's library
        t.playAction(t.alice(), "200019:arm_prey_library_draw", t.alice(), agaitas);
        assertThat(agaitas.optionalBoolean(CryptCardHelpers.AGAITAS_PREY_DRAW_ARMED, false)).isTrue();

        // Playing Blood Doll triggers replacement draw -> draws bobPreyLib face-up into Alice's hand
        t.playMaster(t.alice(), playedMaster, CardTestHarness.Arg.of(Attributes.TARGET_MINION, agaitas));
        assertThat(bobPreyLib.region()).isEqualTo(Region.HAND);
        assertThat(bobPreyLib.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobPreyLib.ownerId()).isEqualTo(t.bob().id());
        assertThat(bobPreyLib.optionalBoolean(CryptCardHelpers.AGAITAS_FACE_UP, false)).isTrue();
        assertThat(t.alice().hand()).anyMatch(c -> c.id().equals(bobPreyLib.id()));
        assertThat(aliceOwnLib.region()).isEqualTo(Region.LIBRARY);
        assertThat(agaitas.optionalBoolean(CryptCardHelpers.AGAITAS_PREY_DRAW_ARMED, false)).isFalse();

        // When not armed, next card played draws normally from Alice's own library
        CardView secondMaster = t.alice().hand().stream()
                .filter(c -> CARD_BLOOD_DOLL.equals(c.cardId()))
                .findFirst()
                .orElseThrow();
        t.playMaster(t.alice(), secondMaster, CardTestHarness.Arg.of(Attributes.TARGET_MINION, agaitas));
        assertThat(aliceOwnLib.region()).isEqualTo(Region.HAND);
    }

    @Test
    void alAshradAdvRoundOneThaStrikesAndMergedInnerCircleBleedWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alAshrad = t.spawnVampire(t.alice(), "200036", 9);
        CardView otherTha = t.spawnVampire(t.alice(), VAMP_THA_OTHER, 5);
        CardView bobOpp = t.spawnVampire(t.bob(), VAMP_BOB_DUMMY, 2);

        CardView drain = t.spawnHandCard(t.alice(), CARD_DRAIN_ESSENCE);
        CardView cauldron = t.spawnHandCard(t.alice(), CARD_CAULDRON);
        CardView eldritch = t.spawnHandCard(t.alice(), CARD_ELDRITCH);
        CardView walk = t.spawnHandCard(t.alice(), CARD_WALK_OF_FLAME);
        CardView polCard = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        // Round 1 of combat: Al-Ashrad (ADV) CAN use [tha] strikes forbidden on round 1
        CombatView combat1 = t.startStandaloneCombat(alAshrad, bobOpp);
        combat1.set(Attributes.COMBAT_STEP, CombatStep.CHOOSE_STRIKES);
        combat1.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        assertThat(combat1.round()).isEqualTo(1);
        assertThat(StandardGameActions.allowsFirstRoundBloodSorceryStrike(t.game(), alAshrad)).isTrue();
        assertThat(t.usableActions(drain, alAshrad)).isNotEmpty();
        assertThat(t.usableActions(cauldron, alAshrad)).isNotEmpty();
        assertThat(t.usableActions(eldritch, alAshrad)).isNotEmpty();
        assertThat(t.usableActions(walk, alAshrad)).isNotEmpty();
        combat1.enterEndOfCombat();
        t.finishCombat();

        // Round 1 of combat: another [THA] vampire CANNOT use those strikes without Shotgun Ritual
        CombatView combat2 = t.startStandaloneCombat(otherTha, bobOpp);
        combat2.set(Attributes.COMBAT_STEP, CombatStep.CHOOSE_STRIKES);
        combat2.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        assertThat(StandardGameActions.allowsFirstRoundBloodSorceryStrike(t.game(), otherTha)).isFalse();
        assertThat(t.usableActions(drain, otherTha)).isEmpty();
        assertThat(t.usableActions(cauldron, otherTha)).isEmpty();
        assertThat(t.usableActions(eldritch, otherTha)).isEmpty();
        assertThat(t.usableActions(walk, otherTha)).isEmpty();
        // With Shotgun Ritual option active on combat2, otherTha CAN use them on round 1
        combat2.set(Attributes.OPTION, "shotgunRitual:" + otherTha.id());
        assertThat(StandardGameActions.allowsFirstRoundBloodSorceryStrike(t.game(), otherTha)).isTrue();
        assertThat(t.usableActions(drain, otherTha)).isNotEmpty();
        combat2.enterEndOfCombat();
        t.finishCombat();

        // Unmerged Al-Ashrad (ADV): NOT titled, NO Inner Circle votes, NO +1 bleed
        t.enterMinionPhase(t.alice());
        assertThat(CardRequirements.isTitled().test(t.game(), alAshrad)).isFalse();
        assertThat(CardRequirements.hasTitle(Title.INNER_CIRCLE).test(t.game(), alAshrad)).isFalse();
        ActionView unmergedBleed = t.declareBleed(t.alice(), alAshrad);
        assertThat(unmergedBleed.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // [MERGED] Al-Ashrad (ADV): Banu Haqim Inner Circle (4 votes, titled) + +1 bleed
        alAshrad.set(Attributes.MERGED, true);
        t.enterUnlockPhase(t.alice());
        t.enterMinionPhase(t.alice());
        assertThat(CardRequirements.isTitled().test(t.game(), alAshrad)).isTrue();
        assertThat(CardRequirements.hasTitle(Title.INNER_CIRCLE).test(t.game(), alAshrad)).isTrue();
        assertThat(CardRequirements.isNonTitled().test(t.game(), alAshrad)).isFalse();

        ActionView mergedBleed = t.declareBleed(t.alice(), alAshrad);
        assertThat(mergedBleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        alAshrad.set(Attributes.LOCKED, false);
        t.playCardAction(t.alice(), polCard, 0, alAshrad);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        assertThat(ReferendumModifier.minionVoteBonus(t.game(), ref, alAshrad))
                .isEqualTo(Title.INNER_CIRCLE.votes());
    }
}
