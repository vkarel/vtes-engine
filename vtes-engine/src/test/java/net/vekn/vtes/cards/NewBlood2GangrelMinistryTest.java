package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.PressDirection;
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
 * Integration tests for New Blood II (NB2) — Gangrel (NB2:PG) and Ministry (NB2:PMi) cards:
 * Dog Pack (100568), Raptor (101545), Flesh of Marble (100749), Wolf Claws (102190),
 * Gangrel Revel (100807), Waters of Duat (102159), Cave of Apples (100311),
 * Ferraille (100722), and Reckless Agitation (101567).
 */
class NewBlood2GangrelMinistryTest {

    // Casey Snyder (G6): Gangrel, Cap 6, Anarch Baron, ani cel for PRO
    private static final String CASEY = "201521";
    // Algirdas (G6): Cap 7, Sabbat Bishop, pot ANI CEL THA
    private static final String ALGIRDAS = "201738";
    // Aluc Romas de Leon (G6): Ministry, Cap 5, Anarch, aus obf pro PRE
    private static final String ALUC = "201577";
    // Adri, The Seeker (G6): Ravnos, Cap 2, Independent
    private static final String ADRI = "200015";
    // Alexa Draper (G6): Ventrue, Cap 8, Camarilla Prince
    private static final String ALEXA = "201529";
    // Catatonic Fear ([pre] Strike: combat ends)
    private static final String CATATONIC_FEAR = "100307";
    // Thaumaturgy (Discipline master card)
    private static final String THAUMATURGY = "101965";
    // Kine Resources Contested (Political Action)
    private static final String KINE_RESOURCES = "101056";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allGangrelAndMinistryBatch1CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of(
                "100568", "101545", "100749", "102190", "100807",
                "102159", "100311", "100722", "101567")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void dogPackForbidsOpposingMinionFromStrikingCombatEnds() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView casey = t.spawnVampire(t.alice(), CASEY, 6);
        CardView aluc = t.spawnVampire(t.bob(), ALUC, 5);
        CardView dogPack = t.spawnHandCard(t.alice(), "100568");
        CardView catatonic = t.spawnHandCard(t.bob(), CATATONIC_FEAR);

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), dogPack, 0, casey);
        t.resolveCurrentActionUnblocked();
        assertThat(dogPack.region()).isEqualTo(Region.IN_PLAY);
        assertThat(dogPack.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // In combat against Casey (with Dog Pack), Bob's Aluc cannot play Catatonic Fear (Strike: combat ends)
        casey.set(Attributes.LOCKED, false);
        t.startStandaloneCombat(casey, aluc);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThat(isUsable(t, CATATONIC_FEAR, aluc, catatonic)).isFalse();
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
    }

    @Test
    void raptorGrantsInterceptAndSuperiorReducesOpposingHandSizeDuringCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView algirdas = t.spawnVampire(t.alice(), ALGIRDAS, 7);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView raptor = t.spawnHandCard(t.alice(), "101545");

        // Employ Raptor at superior [ANI]
        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), raptor, 1, algirdas);
        t.resolveCurrentActionUnblocked();
        assertThat(raptor.region()).isEqualTo(Region.IN_PLAY);
        assertThat(raptor.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);

        // Employer gets +1 intercept when blocking
        algirdas.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), alexa);
        ActionView bleed = t.currentAction();
        t.passActionImpulse(t.bob());
        bleed.declareBlock(t.alice().id(), algirdas.id());
        assertThat(bleed.intercept()).isEqualTo(1);

        // While Algirdas is in combat with Alexa, Bob's effectiveHandSize drops by 1
        int bobHandSizeBefore = t.bob().effectiveHandSize();
        t.passAllActionImpulse();
        CombatView combat = t.currentCombat();
        assertThat(combat.isCombatant(algirdas.id())).isTrue();
        assertThat(t.bob().effectiveHandSize()).isEqualTo(bobHandSizeBefore - 1);
        t.resolveHandStrikeCombat();
        assertThat(t.bob().effectiveHandSize()).isEqualTo(bobHandSizeBefore);
    }

    @Test
    void fleshOfMarbleAutoPreventsAdditionalDamageInSameRoundAtInferiorAndSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView casey = t.spawnVampire(t.alice(), CASEY, 6);
        CardView aluc = t.spawnVampire(t.bob(), ALUC, 5);
        CardView fomInf = t.spawnHandCard(t.alice(), "100749");
        CardView fomSup = t.spawnHandCard(t.alice(), "100749");
        CardView wolfClaws = t.spawnHandCard(t.bob(), "102190");

        // Give Aluc +2 strength (strength = 3) so normal hand strike deals 3 damage
        aluc.set(Attributes.STRENGTH, 3);

        // 1. Inferior [pro]: 3 normal damage reduced to 1
        t.enterMinionPhase(t.alice());
        int caseyBlood1 = casey.optionalInteger(Attributes.BLOOD, 0);
        t.startStandaloneCombat(casey, aluc);
        t.playAction(t.alice(), "100749", casey, fomInf);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(casey.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(caseyBlood1 - 1);

        // 2. Superior [PRO] vs 3 aggravated damage (Wolf Claws [pro]): reduced to 1 aggravated.
        //    First aggravated point sends Casey to torpor without burning blood; 2nd & 3rd points are prevented
        //    (otherwise 3 aggravated against 1 blood would burn Casey to ash heap)!
        casey.set(Attributes.BLOOD, 1);
        aluc.set(Attributes.BLOOD, 5);
        t.startStandaloneCombat(casey, aluc);
        t.playAction(t.alice(), "100749_2", casey, fomSup);
        t.playAction(t.bob(), "102190", aluc, wolfClaws);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(casey.region()).isEqualTo(Region.TORPOR);
        assertThat(casey.optionalInteger(Attributes.BLOOD, -1)).isEqualTo(1);
    }

    @Test
    void wolfClawsMakesHandStrikesAggravatedAtInferiorAndGrantsPressAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView casey = t.spawnVampire(t.alice(), CASEY, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView wcInf = t.spawnHandCard(t.alice(), "102190");
        CardView wcSup = t.spawnHandCard(t.alice(), "102190");

        // 1. Inferior [pro]: hand strike deals aggravated damage (sending Alexa to torpor)
        t.enterMinionPhase(t.alice());
        t.startStandaloneCombat(casey, alexa);
        t.playAction(t.alice(), "102190", casey, wcInf);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(t.damagePacketFor(alexa).damageType()).isEqualTo(DamageType.AGGRAVATED);
        t.finishCombat();
        assertThat(alexa.region()).isEqualTo(Region.TORPOR);

        // 2. Superior [PRO]: press during PRESS step
        alexa.moveTo(Region.READY);
        alexa.set(Attributes.LOCKED, false);
        CombatView combat2 = t.startStandaloneCombat(casey, alexa);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.advanceCombatTo(CombatStep.PRESS);
        t.playAction(t.alice(), "102190_2", casey, wcSup);
        t.pressFromEffect(t.alice(), "102190:sup", "press", PressDirection.CONTINUE);
        assertThat(combat2.pressContinues()).isTrue();
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.DODGE);
        t.chooseStrike(t.bob(), StrikeKind.DODGE);
        t.finishCombat();
    }

    @Test
    void gangrelRevelBoostsControlledGangrelStrengthAndNonRavnosCanBurnIt() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView casey = t.spawnVampire(t.alice(), CASEY, 6);
        CardView alexa = t.spawnVampire(t.bob(), ALEXA, 8);
        CardView adriRavnos = t.spawnVampire(t.bob(), ADRI, 2);
        CardView revel = t.spawnHandCard(t.alice(), "100807");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), revel);
        assertThat(revel.region()).isEqualTo(Region.IN_PLAY);

        // Gangrel Casey gets +1 strength in combat (base 1 + 1 = 2)
        CombatView combat = t.startStandaloneCombat(casey, alexa);
        assertThat(combat.effectiveStrength(casey.id())).isEqualTo(2);
        assertThat(combat.effectiveStrength(alexa.id())).isEqualTo(1);
        t.resolveHandStrikeCombat();

        // Ravnos cannot burn Gangrel Revel, non-Ravnos Alexa can
        t.enterMinionPhase(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("100807:burn")
                .isAssignable(t.game(), adriRavnos)).isFalse();
        t.playAction(t.bob(), "100807:burn", alexa, revel);
        t.resolveCurrentActionUnblocked();
        assertThat(revel.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void watersOfDuatCreatesOneCapMinistryVampireAndAttachesDisciplineFromLibrary() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aluc = t.spawnVampire(t.alice(), ALUC, 5);
        CardView waters = t.spawnHandCard(t.alice(), "102159");
        CardView thaum = t.spawnLibraryCard(t.alice(), THAUMATURGY);

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), waters, 0, aluc);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().definition().putsVampireInPlay()).isTrue();
        t.resolveCurrentActionUnblocked();

        // Waters of Duat became a 1-capacity Ministry vampire with 0 blood
        assertThat(waters.region()).isEqualTo(Region.READY);
        assertThat(CardRequirements.isVampire().test(t.game(), waters)).isTrue();
        assertThat(CardRequirements.hasClan("Ministry").test(t.game(), waters)).isTrue();
        assertThat(waters.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(1);
        assertThat(waters.optionalInteger(Attributes.BLOOD, -1)).isZero();

        // Follow-up prompt attaches Discipline master card from library
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.WATERS_OF_DUAT_DISCIPLINE);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, thaum);

        assertThat(thaum.region()).isEqualTo(Region.IN_PLAY);
        assertThat(thaum.optionalId(Attributes.ATTACHED_TO)).contains(waters.id());
        assertThat(CardRequirements.hasDiscipline("tha").test(t.game(), waters)).isTrue();
    }

    @Test
    void caveOfApplesPlacesCorruptionCountersAndStealsPreyYoungerVampireWhenThresholdMet() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aluc = t.spawnVampire(t.alice(), ALUC, 5);
        CardView adriYoung = t.spawnVampire(t.bob(), ADRI, 2);
        CardView cave = t.spawnHandCard(t.alice(), "100311");

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), cave);
        assertThat(cave.region()).isEqualTo(Region.IN_PLAY);

        // Counter 1 of 2 -> below capacity 2, no steal prompt yet
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100311:corrupt", aluc, cave, Arg.of(Attributes.TARGET_MINION, adriYoung.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(StandardGameActions.corruptionCounters(adriYoung, t.alice().id())).isEqualTo(1);
        assertThat(t.game().view().currentGameAction()).isEmpty();
        assertThat(adriYoung.controllerId()).isEqualTo(t.bob().id());

        // Counter 2 of 2 -> equals capacity 2, steal prompt opens -> Alice steals Adri!
        aluc.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100311:corrupt", aluc, cave, Arg.of(Attributes.TARGET_MINION, adriYoung.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentGameAction()).isPresent();
        assertThat(t.game().view().currentGameAction().orElseThrow().definition().id())
                .isEqualTo(StandardGameActions.CAVE_OF_APPLES_STEAL);
        t.provideArg(t.alice(), Attributes.OPTION, "STEAL");

        assertThat(StandardGameActions.corruptionCounters(adriYoung, t.alice().id())).isZero();
        assertThat(adriYoung.controllerId()).isEqualTo(t.alice().id());
    }

    @Test
    void ferrailleBurnsOnePoolOncePerTurnForThreePollingVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aluc = t.spawnVampire(t.alice(), ALUC, 5);
        CardView ferraille = t.spawnHandCard(t.alice(), "100722");
        CardView krc = t.spawnHandCard(t.alice(), KINE_RESOURCES);

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), ferraille);
        assertThat(ferraille.region()).isEqualTo(Region.IN_PLAY);

        t.enterMinionPhase(t.alice());
        t.playCardAction(t.alice(), krc, 0, aluc);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS,
                t.alice().id() + ":1," + t.bob().id() + ":3");
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        int poolBefore = t.alice().pool();
        assertThat(isUsable(t, "100722:votes", t.alice(), ferraille)).isTrue();
        t.playAction(t.alice(), "100722:votes", t.alice(), ferraille,
                Arg.of(Attributes.VOTE_SIDE, VoteSide.FOR.name()));

        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);
        assertThat(ref.castVotesFor()).isEqualTo(3);
        // Once per turn: cannot be used again this turn
        assertThat(isUsable(t, "100722:votes", t.alice(), ferraille)).isFalse();
    }

    @Test
    void recklessAgitationAllocatesSixPoolBurnAcrossAtLeastTwoOtherMethuselahs() {
        // Cannot be played in a 2-player game (only 1 other Methuselah)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aluc2 = t2.spawnVampire(t2.alice(), ALUC, 5);
        CardView ra2 = t2.spawnHandCard(t2.alice(), "101567");
        t2.enterMinionPhase(t2.alice());
        assertThat(isUsable(t2, "101567", aluc2, ra2)).isFalse();

        // In a 3-player game, allocates 6 points among Bob and Carol and burns their pool on pass
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aluc = t.spawnVampire(t.alice(), ALUC, 5);
        CardView casey = t.spawnVampire(t.alice(), CASEY, 6);
        CardView ra = t.spawnHandCard(t.alice(), "101567");

        t.enterMinionPhase(t.alice());
        int bobPoolBefore = t.bob().pool();
        int carolPoolBefore = t.carol().pool();
        t.playCardAction(t.alice(), ra, 0, aluc);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.ALLOCATIONS,
                t.bob().id() + ":4," + t.carol().id() + ":2");
        t.resolveReferendumFor(t.alice(), casey);

        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 4);
        assertThat(t.carol().pool()).isEqualTo(carolPoolBefore - 2);
    }
}
