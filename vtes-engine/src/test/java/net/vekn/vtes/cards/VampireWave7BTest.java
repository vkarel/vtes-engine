package net.vekn.vtes.cards;

import java.util.stream.Stream;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration and parameterized tests for all 19 Wave 7B Group 4–7 crypt vampires implemented via
 * {@code net.vekn.vtes.cards.crypt}.
 */
class VampireWave7BTest {

    private static final String VAMP_VENTRUE_CAM = "200040";    // Alan Sovereign (cap 6, Camarilla)
    private static final String VAMP_TZIMISCE = "200113";       // Anton (Tzimisce, Sabbat)
    private static final String VAMP_SABBAT_CAP4 = "200020";    // Agatha (cap 4, Sabbat)
    private static final String VAMP_GIOVANNI_CAP4 = "200069";  // Ambrogino Giovanni (Giovanni)
    private static final String ALLY_ROYALS = "102217";         // 47th Street Royals

    @Test
    void cesewayoAndAlexCamilleBurnBloodForIntercept() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 5);
        actor.set(Attributes.STEALTH, 4);
        CardView cesewayo = t.spawnVampire(t.bob(), "200262", 5);
        CardView alex = t.spawnVampire(t.bob(), "200047", 5);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed1 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), cesewayo);
        t.playAction(t.bob(), "200262:burn_intercept", cesewayo, null);
        assertThat(bleed1.intercept()).isEqualTo(1);
        assertThat(cesewayo.blood()).isEqualTo(4);
        // Once each action for Cesewayo
        assertThat(t.game().gameActionDefinitions().byId("200262:burn_intercept")
                .isUsable(t.game(), cesewayo)).isFalse();
        t.ceaseBlock(t.bob());
        t.passActionImpulseTo(t.bob());

        // Alex Camille burns 1 blood for +1 intercept once per action (Cesewayo's ceased intercept does not carry over)
        t.declareBlock(t.bob(), alex);
        t.playAction(t.bob(), "200047:burn_intercept", alex, null);
        assertThat(bleed1.intercept()).isEqualTo(1);
        assertThat(alex.blood()).isEqualTo(4);
        assertThat(t.game().gameActionDefinitions().byId("200047:burn_intercept")
                .isUsable(t.game(), alex)).isFalse();
    }

    @Test
    void morrowAndVeejayBurnTwoBloodForStealth() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView morrow = t.spawnVampire(t.alice(), "201012", 5);
        CardView veejay = t.spawnVampire(t.alice(), "201433", 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE_CAM, 5);
        blocker.set(Attributes.INTERCEPT, 3);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView b1 = t.declareBleed(t.alice(), morrow);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "201012:burn_stealth", morrow, null);
        assertThat(b1.stealth()).isEqualTo(1);
        assertThat(morrow.blood()).isEqualTo(3);
        // Once each action for Morrow
        assertThat(t.game().gameActionDefinitions().byId("201012:burn_stealth")
                .isUsable(t.game(), morrow)).isFalse();
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // Veejay Vinod burns 2 blood for +1 stealth once per action ("During an action...")
        blocker.set(Attributes.LOCKED, false);
        ActionView b2 = t.declareBleed(t.alice(), veejay);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "201433:burn_stealth", veejay, null);
        assertThat(b2.stealth()).isEqualTo(1);
        assertThat(veejay.blood()).isEqualTo(3);
        assertThat(t.game().gameActionDefinitions().byId("201433:burn_stealth")
                .isUsable(t.game(), veejay)).isFalse();
    }

    @Test
    void virginieAndPapaLegbaBurnBloodForBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView virginie = t.spawnVampire(t.alice(), "201452", 5);
        CardView legba = t.spawnVampire(t.alice(), "201093", 5);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView b1 = t.declareBleed(t.alice(), virginie);
        t.playAction(t.alice(), "201452:burn_bleed", virginie, null);
        assertThat(b1.bleedAmount()).isEqualTo(2);
        assertThat(virginie.blood()).isEqualTo(4);
        assertThat(t.game().gameActionDefinitions().byId("201452:burn_bleed")
                .isUsable(t.game(), virginie)).isFalse();
        t.resolveCurrentActionUnblocked();

        ActionView b2 = t.declareBleed(t.alice(), legba);
        t.playAction(t.alice(), "201093:burn_bleed", legba, null);
        assertThat(b2.bleedAmount()).isEqualTo(2);
        assertThat(legba.blood()).isEqualTo(4);
    }

    static Stream<Arguments> selfDisciplineDiscountVampires() {
        return Stream.of(
                Arguments.of("201002", "cel"), // Mitru the Hunter
                Arguments.of("201081", "myt"), // Omme Enberbenight
                Arguments.of("200160", "obt")  // Badr, Shadow of Granada
        );
    }

    @ParameterizedTest
    @MethodSource("selfDisciplineDiscountVampires")
    void mitruOmmeAndBadrReduceDisciplineBloodCost(String vampId, String discCode) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), vampId, 5);
        t.game().reconcile();

        Card discCard = CardBuilder.create("sample:" + discCode)
                .name("Sample " + discCode)
                .type("Action")
                .disciplines(discCode)
                .bloodCost(2)
                .build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), discCard, null, GameActionType.ACTION, vamp, t.alice(), null, 2, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
    }

    @Test
    void angeliqueAuraReducesNecromancyCostForControlledHarbingersAndNizzamDealsAggravated() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView angelique = t.spawnVampire(t.alice(), "200093", 6);
        CardView outsider = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 5);
        CardView nizzam = t.spawnVampire(t.bob(), "201062", 6);
        t.game().reconcile();

        Card necCard = CardBuilder.create("sample:nec")
                .name("Sample Nec")
                .type("Action")
                .disciplines("nec")
                .bloodCost(2)
                .build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), necCard, null, GameActionType.ACTION, angelique, t.alice(), null, 2, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), necCard, null, GameActionType.ACTION, outsider, t.alice(), null, 2, 0, 0, 0)).bloodCost())
                .isEqualTo(2);

        CombatView combat = t.startStandaloneCombat(nizzam, angelique);
        assertThat(combat.handStrikeDamageType(nizzam.id())).isEqualTo(DamageType.AGGRAVATED);
        assertThat(combat.handStrikeDamageType(angelique.id())).isEqualTo(DamageType.NORMAL);
    }

    @Test
    void group4To7EnterCombatVampiresWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bakr = t.spawnVampire(t.alice(), "200163", 6);
        CardView baroque = t.spawnVampire(t.alice(), "200169", 5);
        CardView fergus = t.spawnVampire(t.alice(), "200463", 3);
        CardView dafina = t.spawnVampire(t.alice(), "201729", 6);
        CardView jozz = t.spawnVampire(t.alice(), "200728", 2);
        CardView nathaniel = t.spawnVampire(t.alice(), "201632", 6);
        CardView barachiel = t.spawnVampire(t.alice(), "201781", 6);
        CardView tzimisce = t.spawnVampire(t.alice(), VAMP_TZIMISCE, 6);

        CardView lockedSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_CAP4, 4); // cap 4, Sabbat
        lockedSabbat.set(Attributes.LOCKED, true);
        CardView ally = t.spawnAlly(t.bob(), ALLY_ROYALS, 2);
        CardView margarite = t.spawnVampire(t.bob(), "200918", 1);
        CardView giovanni = t.spawnVampire(t.bob(), VAMP_GIOVANNI_CAP4, 5);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Bakr: +1 stealth, costs 1 blood
        t.playAction(t.alice(), "200163:enter_combat", bakr, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, lockedSabbat));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bakr.blood()).isEqualTo(5);
        t.resolveHandStrikeCombat();

        // Baroque: younger non-Giovanni/Nosferatu (lockedSabbat cap 4 < 7)
        t.playAction(t.alice(), "200169:enter_combat", baroque, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, lockedSabbat));
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();
        assertThat(giovanni.isInPlay()).isTrue();

        // Fergus Alexander: locked Sabbat vampire
        t.playAction(t.alice(), "200463:enter_combat", fergus, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, lockedSabbat));
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        // Jozz: ally or vampire cap <= 4
        t.playAction(t.alice(), "200728:enter_combat", jozz, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, ally));
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        // Nathaniel Bordruff: locked vampire
        t.playAction(t.alice(), "201632:enter_combat", nathaniel, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, lockedSabbat));
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        // Dafina Hanganu: any minion
        t.playAction(t.alice(), "201729:enter_combat", dafina, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, giovanni));
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        // Barachiel: any minion
        t.playAction(t.alice(), "201781:enter_combat", barachiel, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, giovanni));
        t.resolveCurrentActionUnblocked();
        t.resolveHandStrikeCombat();

        // Margarite: Tzimisce rushes Margarite via provided action
        t.playAction(t.alice(), "200918:rushed_by_tzimisce", tzimisce, margarite);
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
    }
}
