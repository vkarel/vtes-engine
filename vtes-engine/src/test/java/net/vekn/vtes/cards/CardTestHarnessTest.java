package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

/**
 * Unit tests verifying {@link CardTestHarness} table setup, spawning, phase switching,
 * and synthetic cancel-window helpers.
 */
class CardTestHarnessTest {

    @Test
    void twoPlayerAndThreePlayerTablesShareImmutableEnvironmentAndWireSeating() {
        CardTestHarness two = CardTestHarness.twoPlayer();
        CardTestHarness three = CardTestHarness.threePlayer();

        assertThat(two.env()).isSameAs(three.env());
        assertThat(two.cards()).isSameAs(CardTestHarness.sharedCards());
        assertThat(two.carol()).isNull();
        assertThat(two.carolExt()).isNull();
        assertThat(two.alice().prey().id()).isEqualTo(two.bob().id());
        assertThat(two.bob().prey().id()).isEqualTo(two.alice().id());

        assertThat(three.carol()).isNotNull();
        assertThat(three.alice().prey().id()).isEqualTo(three.bob().id());
        assertThat(three.bob().prey().id()).isEqualTo(three.carol().id());
        assertThat(three.carol().prey().id()).isEqualTo(three.alice().id());
        assertThat(three.extFor(three.carol())).isEqualTo(three.carolExt());
        assertThatThrownBy(() -> two.extFor(UUID.randomUUID()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void spawnHelpersPopulateRegionsAndPhaseHelpersUpdateWindow() {
        CardTestHarness t = CardTestHarness.threePlayer();

        CardView torpor = t.spawnTorporVampire(t.alice(), "201587", 2);
        CardView uncontrolled = t.spawnUncontrolled(t.alice(), "201580", 1);
        CardView ally = t.spawnAlly(t.alice(), "102217", 2);
        CardView lib = t.spawnLibraryCard(t.alice(), "100208");
        CardView ash = t.spawnAshHeapCard(t.alice(), "100744");

        assertThat(torpor.region()).isEqualTo(Region.TORPOR);
        assertThat(torpor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(uncontrolled.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(ally.region()).isEqualTo(Region.READY);
        assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);
        assertThat(lib.region()).isEqualTo(Region.LIBRARY);
        assertThat(ash.region()).isEqualTo(Region.ASH_HEAP);

        t.enterUnlockPhase(t.bob());
        assertThat(t.game().view().phase()).isEqualTo(Phase.UNLOCK);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.UNLOCK_PHASE);
        assertThat(t.game().view().activePlayerId()).isEqualTo(t.bob().id());

        t.enterMasterPhase(t.carol(), 2);
        assertThat(t.game().view().phase()).isEqualTo(Phase.MASTER);
        assertThat(t.carol().masterActions()).isEqualTo(2);
    }

    @Test
    void syntheticCancelWindowOpensCancelPriorityOnTargetPlayer() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView salubri = t.spawnVampire(t.alice(), "201663", 4);
        CardView opp = t.spawnVampire(t.bob(), "201579", 4);
        CardView rage = t.spawnHandCard(t.bob(), "102336");
        t.startStandaloneCombat(opp, salubri);

        UUID gaId = t.openSyntheticCancelWindow(t.bob(), opp, rage, "102336", t.alice());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t.game().view().priorityPlayerId()).contains(t.alice().id());
        assertThat(t.game().view().currentGameAction().orElseThrow().id()).isEqualTo(gaId);
    }

    @Test
    void bleedAndBlockStartCombatAtStepAndReferendumHelpersDriveFullFlows() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView prince = t.spawnVampire(t.alice(), "201799", 7);
        CardView blocker = t.spawnVampire(t.bob(), "201579", 4);

        CombatView combat = t.bleedAndBlock(t.alice(), prince, t.bob(), blocker);
        assertThat(combat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES)
                .chooseStrike(t.alice(), StrikeKind.HAND_STRIKE)
                .chooseStrike(t.bob(), StrikeKind.HAND_STRIKE)
                .finishCombat();
        assertThat(t.game().view().currentCombat()).isEmpty();

        t.advanceToNextUnlock(t.alice());
        assertThat(prince.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        t.enterMinionPhase(t.alice());
        CardView salon = t.spawnHandCard(t.alice(), "100056");
        CardView baron = t.spawnVampire(t.alice(), "201664", 2);
        assertThat(t.usableActions(salon, baron)).isNotEmpty();

        t.playFirstUsableAction(t.alice(), baron, salon);
        t.passAllActionImpulse();
        t.resolveReferendumFor(t.alice(), baron);
        assertThat(t.game().view().currentReferendum()).isEmpty();
        assertThat(baron.blood()).isEqualTo(3);

        CombatView direct = t.startCombatAtStep(prince, blocker, CombatStep.CHOOSE_STRIKES, t.alice());
        assertThat(direct.step()).isEqualTo(CombatStep.CHOOSE_STRIKES);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.COMBAT_CHOOSE_STRIKES);
    }
}
