package net.vekn.vtes.cards;

import java.util.stream.Stream;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration and parameterized tests for all 18 Wave 7A Group 1–3 crypt vampires implemented via
 * {@code net.vekn.vtes.cards.crypt}.
 */
class VampireWave7ATest {

    private static final String VAMP_VENTRUE_CAM = "200040";      // Alan Sovereign (cap 6)
    private static final String VAMP_SMALL_CAP3 = "200609";       // Huang (cap 1)
    private static final String VAMP_LASOMBRA = "200003";         // Aaron Duggan (Lasombra)
    private static final String VAMP_GANGREL_ANTI = "200205";     // Blaise (Gangrel antitribu)
    private static final String POL_ANARCHIST_UPRISING = "100059";

    static Stream<Arguments> burnForInterceptVampires() {
        return Stream.of(
                Arguments.of("200083", true),  // Andreas (once per turn)
                Arguments.of("200029", true),  // Aisha (once per turn)
                Arguments.of("200814", false), // Larry (once per action)
                Arguments.of("201111", false)  // Persia (once per action)
        );
    }

    @ParameterizedTest
    @MethodSource("burnForInterceptVampires")
    void burnBloodForInterceptWorksAndEnforcesLimit(String vampId, boolean oncePerTurn) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 5);
        actor.set(Attributes.STEALTH, 3);
        CardView blocker = t.spawnVampire(t.bob(), vampId, 5);
        t.game().reconcile();

        String actionId = vampId + ":burn_intercept";
        t.enterMinionPhase(t.alice());
        ActionView bleed1 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        t.playAction(t.bob(), actionId, blocker, null);
        assertThat(bleed1.intercept()).isEqualTo(1);
        assertThat(blocker.blood()).isEqualTo(4);
        // Not usable a second time in the same action
        assertThat(t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), blocker)).isFalse();

        // Second action in the same turn: once-per-turn remains locked, once-per-action refreshes
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        actor.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        assertThat(t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), blocker))
                .isEqualTo(!oncePerTurn);
    }

    @Test
    void franciscoBurnsBloodForBleedOncePerTurnAndStefanoBurnsForVote() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView francisco = t.spawnVampire(t.alice(), "200476", 6);
        CardView stefano = t.spawnVampire(t.bob(), "201314", 6);
        CardView pol = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), francisco);
        t.playAction(t.alice(), "200476:burn_bleed", francisco, null);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        assertThat(francisco.blood()).isEqualTo(5);
        assertThat(t.game().gameActionDefinitions().byId("200476:burn_bleed")
                .isUsable(t.game(), francisco)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Stefano Giovanni burns 1 blood for +1 vote once per referendum during polling
        francisco.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, francisco, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        int baseVotes = ref.totalVotesForMinion(stefano);
        t.playAction(t.bob(), "201314:burn_vote", stefano, null);
        assertThat(ref.totalVotesForMinion(stefano)).isEqualTo(baseVotes + 1);
        assertThat(stefano.blood()).isEqualTo(5);
        assertThat(t.game().gameActionDefinitions().byId("201314:burn_vote")
                .isUsable(t.game(), stefano)).isFalse();
    }

    @Test
    void basiliaAndThetmesDealAggravatedHandDamageInCombat() {
        for (String vampId : new String[] { "200174", "201365" }) {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView agg = t.spawnVampire(t.alice(), vampId, 6);
            CardView def = t.spawnVampire(t.bob(), VAMP_VENTRUE_CAM, 5);
            t.game().reconcile();

            CombatView combat = t.startStandaloneCombat(agg, def);
            assertThat(combat.handStrikeDamageType(agg.id())).isEqualTo(DamageType.AGGRAVATED);
            assertThat(combat.handStrikeDamageType(def.id())).isEqualTo(DamageType.NORMAL);
        }
    }

    @Test
    void donCruezHasBloodManeuverMartyHasBloodPressAndGuntherUnlocksInDiscard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView don = t.spawnVampire(t.alice(), "200362", 6);
        CardView marty = t.spawnVampire(t.bob(), "200945", 6);
        CardView gunther = t.spawnVampire(t.alice(), "200548", 5);
        gunther.set(Attributes.LOCKED, true);
        t.game().reconcile();

        // Don Cruez: 1 maneuver grant with blood cost 1
        CombatView combat = t.startCombatAtStep(don, marty, CombatStep.DETERMINE_RANGE, t.alice());
        var grants = combat.availableManeuverGrants(don.id());
        assertThat(grants).hasSize(1);
        assertThat(grants.getFirst().grant().bloodCost()).isEqualTo(1);

        // Marty Lechtansi: innate press grant with blood cost 1 in PRESS step -> presses to CONTINUE ([PIB 20150121])
        combat.setStep(CombatStep.PRESS);
        combat.setImpulsePlayer(t.bob().id());
        var pressGrants = combat.availablePressGrants(marty.id());
        assertThat(pressGrants).hasSize(1);
        assertThat(pressGrants.getFirst().grant().bloodCost()).isEqualTo(1);
        t.press(t.bob(), pressGrants.getFirst().sourceId(), pressGrants.getFirst().grant().grantId(),
                net.vekn.vtes.enums.PressDirection.CONTINUE);
        assertThat(marty.blood()).isEqualTo(5);
        assertThat(combat.pressContinues()).isTrue();
        assertThat(combat.availablePressGrants(marty.id())).isEmpty();

        // Gunther: burns 1 blood during Alice's discard phase to unlock
        t.passCombatStep();
        t.enterDiscardPhase(t.alice());
        t.playAction(t.alice(), "200548:discard_unlock", gunther, null);
        assertThat(gunther.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(gunther.blood()).isEqualTo(4);
    }

    @Test
    void ameliaAnkaEllenFenceGlyconAndHuangEnterCombatActionsWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView amelia = t.spawnVampire(t.alice(), "200071", 5);
        CardView anka = t.spawnVampire(t.alice(), "200098", 4);
        CardView ellen = t.spawnVampire(t.alice(), "200416", 5);
        CardView glycon = t.spawnVampire(t.alice(), "200526", 5);
        CardView ga = t.spawnVampire(t.alice(), VAMP_GANGREL_ANTI, 4);

        CardView huang = t.spawnVampire(t.bob(), VAMP_SMALL_CAP3, 1); // cap 1
        CardView lasombra = t.spawnVampire(t.bob(), VAMP_LASOMBRA, 4);
        lasombra.set(Attributes.LOCKED, true);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Amelia rushes cap <= 3 vampire at +1 stealth
        t.playAction(t.alice(), "200071:enter_combat", amelia, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, huang));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
        t.resolveHandStrikeCombat();

        // Anka rushes Lasombra
        t.playAction(t.alice(), "200098:enter_combat", anka, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, lasombra));
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
        t.resolveHandStrikeCombat();

        // Ellen Fence rushes locked predator/prey minion
        t.playAction(t.alice(), "200416:enter_combat", ellen, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, lasombra));
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
        t.resolveHandStrikeCombat();

        // Glycon rushes locked minion
        t.playAction(t.alice(), "200526:enter_combat", glycon, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, lasombra));
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
        t.resolveHandStrikeCombat();

        // Huang: Gangrel antitribu rushes Huang via provided action
        CardView huang2 = t.spawnVampire(t.bob(), VAMP_SMALL_CAP3, 1);
        t.game().reconcile();
        t.playAction(t.alice(), "200609:rushed_by_gangrel_antitribu", ga, huang2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
    }

    @Test
    void horrockAndUnaReduceDisciplineBloodCosts() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView horrock = t.spawnVampire(t.alice(), "200606", 5);
        CardView una = t.spawnVampire(t.alice(), "201407", 5);
        t.game().reconcile();

        Card proCard = CardBuilder.create("sample:pro")
                .name("Sample Pro")
                .type("Action")
                .disciplines("pro")
                .bloodCost(2)
                .build();
        Card forCombatCard = CardBuilder.create("sample:for_combat")
                .name("Sample For Combat")
                .type("Combat")
                .disciplines("for")
                .bloodCost(2)
                .build();
        Card forNonCombatCard = CardBuilder.create("sample:for_mod")
                .name("Sample For Mod")
                .type("Action Modifier")
                .disciplines("for")
                .bloodCost(2)
                .build();

        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), proCard, null, GameActionType.ACTION, horrock, t.alice(), null, 2, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), forCombatCard, null, GameActionType.COMBAT, una, t.alice(), null, 2, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
        // Una only discounts combat cards requiring Fortitude, not Action Modifiers
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), forNonCombatCard, null, GameActionType.MODIFIER, una, t.alice(), null, 2, 0, 0, 0)).bloodCost())
                .isEqualTo(2);
    }
}
