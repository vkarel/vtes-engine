package net.vekn.vtes.effects.standard;

import net.vekn.vtes.cards.CardRequirements;
import net.vekn.vtes.cards.CardTestHarness;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for the standard innate {@link StandardGameActions#GO_ANARCH} minion action
 * (+1 stealth, undirected, base cost 2 blood; usable by an untitled non-Anarch vampire;
 * changes the acting vampire's sect to {@link Sect#ANARCH}).
 */
class GoAnarchActionTest {

    // Sarah Cobbler (G1): Tremere, Cap 4, Camarilla (untitled)
    private static final String SARAH_UNTITLED_CAMARILLA = "201238";
    // Alexa Draper (G6): Ventrue, Cap 8, Camarilla Prince (titled)
    private static final String ALEXA_TITLED_CAMARILLA = "201529";
    // Rayne (G6): Brujah, Cap 2, Anarch (untitled, already Anarch)
    private static final String RAYNE_ANARCH = "201610";

    private static boolean isGoAnarchUsable(CardTestHarness t, CardView vampire) {
        return t.game().gameActionDefinitions()
                .byId(StandardGameActions.GO_ANARCH)
                .isUsable(t.game(), vampire, vampire);
    }

    @Test
    void untitledNonAnarchVampireBecomesAnarchAtPlusOneStealthForTwoBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sarah = t.spawnVampire(t.alice(), SARAH_UNTITLED_CAMARILLA, 4);

        t.enterMinionPhase(t.alice());
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), sarah)).isTrue();
        assertThat(isGoAnarchUsable(t, sarah)).isTrue();

        t.playAction(t.alice(), StandardGameActions.GO_ANARCH, sarah, null);
        ActionView action = t.currentAction();
        assertThat(action.isDirected()).isFalse();
        assertThat(action.stealth()).isEqualTo(1);

        t.resolveCurrentActionUnblocked();

        assertThat(sarah.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), sarah)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), sarah)).isFalse();

        // Already Anarch now: cannot Go Anarch again
        sarah.set(Attributes.LOCKED, false);
        assertThat(isGoAnarchUsable(t, sarah)).isFalse();
    }

    @Test
    void usabilityRestrictionsRejectTitledAnarchAndInsufficientBloodVampires() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alexa = t.spawnVampire(t.alice(), ALEXA_TITLED_CAMARILLA, 8);
        CardView sarahLow = t.spawnVampire(t.alice(), SARAH_UNTITLED_CAMARILLA, 1);

        t.enterMinionPhase(t.alice());
        assertThat(isGoAnarchUsable(t, alexa)).isFalse();
        assertThat(isGoAnarchUsable(t, sarahLow)).isFalse();

        // Spawning an Anarch vampire lowers Go Anarch cost to 1 blood for Alice's vampires
        CardView rayne = t.spawnVampire(t.alice(), RAYNE_ANARCH, 2);
        CardView sarahEmpty = t.spawnVampire(t.alice(), SARAH_UNTITLED_CAMARILLA, 0);
        assertThat(isGoAnarchUsable(t, rayne)).isFalse();
        assertThat(isGoAnarchUsable(t, sarahLow)).isTrue();
        assertThat(isGoAnarchUsable(t, sarahEmpty)).isFalse();
    }

    @Test
    void goAnarchCostsOnlyOneBloodWhenControllerControlsReadyAnarchVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), RAYNE_ANARCH, 2);
        CardView sarah = t.spawnVampire(t.alice(), SARAH_UNTITLED_CAMARILLA, 1);

        t.enterMinionPhase(t.alice());
        assertThat(isGoAnarchUsable(t, sarah)).isTrue();

        t.playAction(t.alice(), StandardGameActions.GO_ANARCH, sarah, null);
        t.resolveCurrentActionUnblocked();

        assertThat(sarah.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), sarah)).isTrue();
    }

    @Test
    void blockedGoAnarchDoesNotPayBloodOrChangeSect() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView sarah = t.spawnVampire(t.alice(), SARAH_UNTITLED_CAMARILLA, 4);
        CardView blocker = t.spawnVampire(t.bob(), ALEXA_TITLED_CAMARILLA, 8);
        blocker.set(Attributes.INTERCEPT, 1);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.GO_ANARCH, sarah, null);
        ActionView action = t.currentAction();
        t.passActionImpulse(t.alice());
        action.declareBlock(t.bob().id(), blocker.id());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // Did not pay 2 blood for Go Anarch (only lost 1 blood from Alexa's 1-str hand strike)
        assertThat(sarah.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), sarah)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.ANARCH).test(t.game(), sarah)).isFalse();
    }
}
