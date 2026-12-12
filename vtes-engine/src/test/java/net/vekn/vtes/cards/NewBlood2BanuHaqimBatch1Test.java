package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for New Blood II (NB2) — Banu Haqim (NB2:PBH) Batch 3a cards:
 * Kali's Fang (101032), Lightning Reflexes (101107), Weather Control (102164),
 * Judgment: Camarilla Segregation (101028), Khabar: Glory (101043),
 * and Closed Session (100364).
 */
class NewBlood2BanuHaqimBatch1Test {

    // Kassandra Tassaki (G6): Banu Haqim, Cap 6, Camarilla Prince, obf CEL THA
    private static final String KASSANDRA = "201604";
    // Alexa Draper (G6): Ventrue, Cap 8, Camarilla Prince, for pot DOM PRE
    private static final String ALEXA = "201529";
    // Atiena (G6): Brujah, Cap 6, Anarch Baron (non-Camarilla)
    private static final String ATIENA = "201579";
    // Raptor (Retainer)
    private static final String RAPTOR = "101545";
    // Dog Pack (Retainer, 1 life)
    private static final String DOG_PACK = "100568";
    // Kine Resources Contested (Political Action)
    private static final String KINE_RESOURCES = "101056";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allBanuHaqimBatch3aCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("101032", "101107", "102164", "101028", "101043", "100364")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void kalisFangUniqueMeleeWeaponDealsStrengthPlusOneAggravated() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView fang = t.spawnHandCard(t.alice(), "101032");

        int alicePoolBefore = t.alice().pool();
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), fang, 0, kassandra);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        assertThat(fang.region()).isEqualTo(Region.IN_PLAY);
        assertThat(fang.attachedToId()).contains(kassandra.id());
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 2);

        // Strike with Kali's Fang: strength(1) + 1 = 2 aggravated damage
        // 1st aggravated sends Alexa to torpor; 2nd aggravated burns 1 blood (8 -> 7)
        t.startStandaloneCombat(kassandra, alexa);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseWeaponStrike(t.alice(), fang);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(alexa.region()).isEqualTo(Region.TORPOR);
        assertThat(alexa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
    }

    @Test
    void lightningReflexesInferiorAndSuperiorGrantLimitedAdditionalStrikes() {
        // Inferior [cel]: 1 blood cost -> 1 limited additional strike
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView k1 = t1.spawnVampire(t1.alice(), KASSANDRA, 6);
        CardView a1 = t1.spawnVampire(t1.bob(), ALEXA, 8);
        CardView lr1 = t1.spawnHandCard(t1.alice(), "101107");

        t1.enterMinionPhase(t1.alice());
        CombatView c1 = t1.startCombatAtStep(k1, a1, CombatStep.GAIN_ADDITIONAL_STRIKE, t1.alice());
        t1.playCardAction(t1.alice(), lr1, 0, k1);
        assertThat(k1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(c1.additionalStrikes(k1.id())).isEqualTo(1);
        assertThat(c1.canGainLimitedAdditionalStrike(k1.id())).isFalse();

        // Superior [CEL]: 1 blood cost + burn X=2 blood -> 2 limited additional strikes (6 -> 3 blood)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView k2 = t2.spawnVampire(t2.alice(), KASSANDRA, 6);
        CardView a2 = t2.spawnVampire(t2.bob(), ALEXA, 8);
        CardView lr2 = t2.spawnHandCard(t2.alice(), "101107");

        t2.enterMinionPhase(t2.alice());
        CombatView c2 = t2.startCombatAtStep(k2, a2, CombatStep.GAIN_ADDITIONAL_STRIKE, t2.alice());
        t2.playCardAction(t2.alice(), lr2, 1, k2, Arg.of(Attributes.BLOOD_TO_BURN, "2"));
        assertThat(k2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(c2.additionalStrikes(k2.id())).isEqualTo(2);
        assertThat(c2.canGainLimitedAdditionalStrike(k2.id())).isFalse();
    }

    @Test
    void weatherControlSuperiorDealsEscalatingUnpreventableDamageToCombatantsAndRetainers() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView kRetainer = t.attachInPlayCard(t.alice(), kassandra, RAPTOR);
        kRetainer.set(Attributes.LIFE, 3);
        CardView aRetainer = t.attachInPlayCard(t.bob(), alexa, DOG_PACK);
        aRetainer.set(Attributes.LIFE, 1);

        CardView wc1 = t.spawnHandCard(t.alice(), "102164");
        CardView wc2 = t.spawnHandCard(t.alice(), "102164");

        t.enterMinionPhase(t.alice());
        t.startStandaloneCombat(kassandra, alexa);
        CombatView combat = t.currentCombat();

        // Play Weather Control at superior [THA] in round 1 BEFORE_RANGE
        t.playCardAction(t.alice(), wc1, 1, kassandra);
        // Cannot play a second Weather Control in the same combat
        assertThat(t.usableActions(wc2, kassandra)).isEmpty();

        // Pass BEFORE_RANGE -> enters DAMAGE_RESOLUTION for round 1 (1 environmental dmg each)
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(kassandra.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(alexa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);
        assertThat(kRetainer.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(aRetainer.region()).isEqualTo(Region.ASH_HEAP);

        // Complete round 1 with HAND_STRIKE (each loses 1 blood: 5->4, 7->6) and press to round 2
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        combat.setPressContinues(true);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(combat.round()).isEqualTo(2);

        // Round 2 BEFORE_RANGE -> deals 2 unpreventable environmental damage to combatants & retainers
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(kassandra.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(alexa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(kRetainer.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void judgmentCamarillaSegregationMandatoryUnlockBurnStacksAndMasterPhaseBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView atiena = t.spawnVampire(t.bob(), ATIENA, 6); // Anarch (non-Camarilla)
        CardView j1 = t.spawnHandCard(t.alice(), "101028");
        CardView j2 = t.spawnHandCard(t.alice(), "101028");

        // Prince Kassandra puts two copies into play (+1 stealth, 1 blood each)
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), j1, 0, kassandra);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(j1.region()).isEqualTo(Region.IN_PLAY);

        kassandra.set(Attributes.LOCKED, false);
        t.playCardAction(t.alice(), j2, 0, kassandra);
        t.resolveCurrentActionUnblocked();
        assertThat(j2.region()).isEqualTo(Region.IN_PLAY);

        // Alice (only Camarilla vampires) has NO mandatory unlock burn
        t.advanceToNextUnlock(t.alice());
        assertThat(t.alice().hasMandatoryGameActions()).isFalse();

        // Bob (controls non-Camarilla Atiena) MUST perform both mandatory unlock-phase actions (stacked)
        int bobPoolBefore = t.bob().pool();
        t.advanceToNextUnlock(t.bob());
        assertThat(t.bob().hasMandatoryGameActions()).isTrue();

        t.playAction(t.bob(), "101028:unlock_burn", t.bob(), j1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(t.bob().hasMandatoryGameActions()).isTrue();

        t.playAction(t.bob(), "101028:unlock_burn", t.bob(), j2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(t.bob().hasMandatoryGameActions()).isFalse();

        // Bob's Master phase: optionally burn Atiena to burn j1
        t.enterMasterPhase(t.bob(), 1);
        t.playAction(t.bob(), "101028:burn", t.bob(), j1, Arg.of(Attributes.TARGET_MINION, atiena.id()));
        assertThat(atiena.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(j1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(j2.region()).isEqualTo(Region.IN_PLAY);

        // Next unlock phase: Bob controls no non-Camarilla vampires -> j2 does NOT trigger
        t.advanceToNextUnlock(t.bob());
        assertThat(t.bob().hasMandatoryGameActions()).isFalse();
    }

    @Test
    void khabarGloryFirstActionGateBleedBonusPreyOustAndUnlockBurn() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView glory = t.spawnHandCard(t.alice(), "101043");

        // Performing a non-mandatory action first makes Khabar: Glory unusable this turn
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), kassandra);
        t.resolveCurrentActionUnblocked();
        kassandra.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(glory, kassandra)).isEmpty();

        // Next turn: flag resets -> Khabar: Glory is usable at +1 stealth, attaches & unlocks actor
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), glory, 0, kassandra);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        assertThat(glory.region()).isEqualTo(Region.IN_PLAY);
        assertThat(glory.attachedToId()).contains(kassandra.id());
        assertThat(kassandra.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Kassandra bleeds Bob (2 pool left) for 2 (+1 bleed) -> ousts Bob -> Alice gets +6 + 4 = +10 pool
        t.bob().set(Attributes.POOL, 2);
        int alicePoolBefore = t.alice().pool();
        t.declareBleed(t.alice(), kassandra);
        ActionView bleed = t.currentAction();
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        assertThat(t.bob().isOusted()).isTrue();
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 10);

        // Next unlock phase for Alice: Khabar: Glory burns via mandatory unlock action
        t.advanceToNextUnlock(t.alice());
        assertThat(t.alice().hasMandatoryGameActions()).isTrue();
        t.playAction(t.alice(), "101043:unlock_burn", t.alice(), glory);
        assertThat(glory.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().hasMandatoryGameActions()).isFalse();
    }

    @Test
    void closedSessionProhibitsNonCamarillaVotesBeforeAnyVotesAreCast() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kassandra = t.spawnVampire(t.alice(), KASSANDRA, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8); // Camarilla Prince (2 votes)
        CardView atiena = t.spawnVampire(t.bob(), ATIENA, 6); // Anarch Baron (2 votes)
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);
        CardView closed1 = t.spawnHandCard(t.alice(), "100364");
        CardView closed2 = t.spawnHandCard(t.alice(), "100364");

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), krc, 0, kassandra);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS, t.alice().id() + ":1," + t.bob().id() + ":3");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // Before Closed Session: both Alexa and Atiena have 2 votes
        assertThat(ref.totalVotesForMinion(alexa)).isEqualTo(2);
        assertThat(ref.totalVotesForMinion(atiena)).isEqualTo(2);

        // Kassandra plays Closed Session -> non-Camarilla Atiena loses ability to vote
        t.playCardAction(t.alice(), closed1, 0, kassandra);
        assertThat(ref.isMinionEligibleToVote(atiena)).isFalse();
        assertThat(ref.totalVotesForMinion(atiena)).isEqualTo(0);
        assertThat(ref.isMinionEligibleToVote(alexa)).isTrue();
        assertThat(ref.totalVotesForMinion(alexa)).isEqualTo(2);

        // Once a vote is cast, Closed Session is no longer usable
        t.castVotes(t.alice(), kassandra, VoteSide.FOR, 2);
        assertThat(t.usableActions(closed2, kassandra)).isEmpty();
    }
}
