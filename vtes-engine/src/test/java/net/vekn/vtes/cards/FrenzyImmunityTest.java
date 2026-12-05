package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static net.vekn.vtes.cards.CardTestHarness.Arg;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tests for frenzy card tagging and unified frenzy immunity across innate vampire text,
 * attached equipment/paths ({@link Attributes#FRENZY_IMMUNE}), and combat-scoped frenzy blocks.
 */
class FrenzyImmunityTest {

    private static final List<String> ALL_FRENZY_CARD_IDS = List.of(
            "100141", // Battle Frenzy
            "100222", // Bloodlust
            "100261", // Brujah Frenzy
            "100489", // Dam the Heart's River
            "100515", // Deep Song
            "100537", // Devil-Channel: Back
            "100538", // Devil-Channel: Feet
            "100539", // Devil-Channel: Hands
            "100540", // Devil-Channel: Throat
            "100585", // Drawing Out the Beast
            "100647", // Enrage
            "100791", // Frenzy
            "101654", // Rötschreck
            "101696", // Scourge of Alecto
            "101960", // Terror Frenzy
            "102177", // Whistling Up the Beast
            "102336"  // Rage of Apedemak
    );

    @Test
    void allOfficialFrenzyCardsAreMarkedAsFrenzy() {
        CardTestHarness t = CardTestHarness.threePlayer();
        for (String id : ALL_FRENZY_CARD_IDS) {
            assertThat(t.env().cards().byId(id).isFrenzy())
                    .as("Card %s should be marked with .frenzy()", id)
                    .isTrue();
        }
    }

    @Test
    void innateVampireFrenzyImmunityBlocksDeepSongFrenzyTerrorFrenzyAndRotschreck() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8); // ANI FOR PRO
        CardView aleister = t.spawnVampire(t.bob(), "200043", 7); // Aleister Crowley (frenzyImmune)
        CardView gotsdam = t.spawnVampire(t.bob(), "200530", 9); // Gotsdam (frenzyImmune)
        CardView laecanus = t.spawnVampire(t.bob(), "200806", 5); // Laecanus (frenzyImmune)
        CardView colin = t.spawnVampire(t.bob(), "200286", 3); // normal vampire (not immune)

        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), aleister)).isTrue();
        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), gotsdam)).isTrue();
        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), laecanus)).isTrue();
        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), colin)).isFalse();
        assertThat(CardRequirements.canBeAffectedByFrenzy().test(t.game(), aleister)).isFalse();
        assertThat(CardRequirements.canBeAffectedByFrenzy().test(t.game(), colin)).isTrue();

        // Superior Deep Song [ANI] (Frenzy rush) rejects frenzy-immune Aleister
        CardView deepSong = t.spawnHandCard(t.alice(), "100515");
        t.chooseAction(t.alice(), "100515_2", brunhilde, deepSong);
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, aleister))
                .isInstanceOf(EngineInvalidArgumentException.class);
        t.provideArg(t.alice(), Attributes.TARGET_MINION, colin).passCancelWindow();
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Combat against Aleister: Terror Frenzy and Rötschreck cannot target Aleister
        brunhilde.set(Attributes.LOCKED, false);
        CardView rage = t.spawnHandCard(t.alice(), "102058");
        CardView terrorFrenzy = t.spawnHandCard(t.alice(), "101960");
        CardView rotschreck = t.spawnHandCard(t.bob(), "101654");

        t.declareBleed(t.alice(), brunhilde);
        t.playAction(t.alice(), "102058_2", brunhilde, rage);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), aleister);
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        assertThat(combat.isFrenzyBlocked(aleister.id())).isTrue();
        assertThat(combat.isFrenzyBlocked(brunhilde.id())).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("101960")
                .isUsable(t.game(), terrorFrenzy, brunhilde)).isFalse();
        assertThat(t.game().gameActionDefinitions().byId("101960_2")
                .isUsable(t.game(), terrorFrenzy, brunhilde)).isFalse();

        // Even after Brunhilde declares an aggravated strike, Aleister is not an eligible Rötschreck target
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThat(combat.isStrikeAttemptingAggravatedDamage(brunhilde.id())).isTrue();
        assertThat(combat.isRotschreckTargetEligible(aleister.id())).isFalse();
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(t.game().gameActionDefinitions().byId("101654")
                .isUsable(t.game(), rotschreck, t.bob())).isFalse();
    }

    @Test
    void equipmentAndAttachedPathGrantDynamicFrenzyImmunity() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8);
        CardView colin = t.spawnVampire(t.bob(), "200286", 5);
        CardView finger = t.spawnHandCard(t.alice(), "101785"); // Sire's Index Finger
        CardView path = t.spawnInPlayCard(t.bob(), "101371"); // The Path of the Scorched Heart
        CardView frenzy = t.spawnHandCard(t.bob(), "100791");

        assertThat(t.env().cards().byId("101785").isImplemented()).isTrue();
        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), brunhilde)).isFalse();
        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), colin)).isFalse();

        // Equip Sire's Index Finger on Brunhilde -> Brunhilde becomes frenzy-immune
        t.playAction(t.alice(), "101785", brunhilde, finger);
        t.resolveCurrentActionUnblocked();
        assertThat(finger.isInPlay()).isTrue();
        assertThat(finger.optionalId(Attributes.ATTACHED_TO)).contains(brunhilde.id());
        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), brunhilde)).isTrue();

        // Attach Path of the Scorched Heart on Colin -> Colin becomes frenzy-immune too
        colin.attachView(path);
        path.set(Attributes.ATTACHED_TO, colin.id());
        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), colin)).isTrue();

        // Start combat between two frenzy-immune vampires -> Frenzy cannot be played on either
        brunhilde.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), brunhilde);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), colin);
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        assertThat(combat.isFrenzyBlocked(brunhilde.id())).isTrue();
        assertThat(combat.isFrenzyBlocked(colin.id())).isTrue();
        t.passCombatImpulse(t.alice());
        t.bob().set(Attributes.MASTER_ACTIONS, 1);
        assertThat(t.game().gameActionDefinitions().byId("100791")
                .isUsable(t.game(), frenzy, t.bob())).isFalse();

        // Removing Sire's Index Finger revokes Brunhilde's frenzy immunity immediately
        brunhilde.detachView(finger);
        finger.moveTo(net.vekn.vtes.enums.Region.ASH_HEAP);
        brunhilde.reconcile();
        assertThat(CardRequirements.isFrenzyImmune().test(t.game(), brunhilde)).isFalse();
        assertThat(combat.isFrenzyBlocked(brunhilde.id())).isFalse();
        t.playMaster(t.bob(), frenzy, Arg.of(Attributes.TARGET_MINION, brunhilde));
        assertThat(combat.isEquipmentForbidden(brunhilde.id())).isTrue();
    }
}
