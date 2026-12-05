package net.vekn.vtes.cards;

import java.util.List;
import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for New Blood (NB) batch 1 cards:
 * Conceal (100391), Anarchist Uprising (100059), Malkavian Justicar (101154),
 * Rat's Warning (101547), and Mind Numb (101211).
 */
class NewBloodBatch1Test {

    // Gilbert Duane (Camarilla Malkavian, Cap 7, AUS DOM OBF, Prince)
    private static final String GILBERT = "200517";
    // Zebulon (Camarilla Malkavian, Cap 5, aus dom pro OBF, untitled)
    private static final String ZEBULON = "201503";
    // Chester DuBois (Camarilla Nosferatu, Cap 7, for obf ANI POT)
    private static final String CHESTER = "200271";
    // Gideon Fontaine (Camarilla Ventrue, Cap 3, PRE)
    private static final String GIDEON = "200516";
    // Anson (Camarilla Toreador, Cap 8, Prince)
    private static final String ANSON = "200105";

    private static boolean isUsable(CardTestHarness t, String actionId, View subject, View provider) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void allBatchCardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of("100391", "100059", "101154", "101547", "101211")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void concealBurnsEquipmentAtInferiorAndLocationAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), GILBERT, 7);
        CardView bobVamp = t.spawnVampire(t.bob(), ANSON, 8);
        CardView magnum = t.attachInPlayCard(t.bob(), bobVamp, "100001"); // .44 Magnum (Equipment)
        CardView manse = t.attachInPlayCard(t.bob(), bobVamp, "101114"); // Living Manse (Location, NOT equipment)
        CardView conceal1 = t.spawnHandCard(t.alice(), "100391");
        CardView conceal2 = t.spawnHandCard(t.alice(), "100391");

        t.enterMinionPhase(t.alice());
        // [obf]: burn equipment (.44 Magnum)
        t.playAction(t.alice(), "100391", actor, conceal1, Arg.of(Attributes.TARGET_CARD, magnum));
        t.resolveCurrentActionUnblocked();
        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(manse.region()).isEqualTo(Region.IN_PLAY);

        // No more in-play equipment (Living Manse counts as location, not equipment) -> [obf] not usable
        actor.set(Attributes.LOCKED, false);
        t.game().reconcile();
        assertThat(isUsable(t, "100391", actor, conceal2)).isFalse();
        assertThat(isUsable(t, "100391_2", actor, conceal2)).isTrue();

        // [OBF]: burn location (Living Manse)
        t.playAction(t.alice(), "100391_2", actor, conceal2, Arg.of(Attributes.TARGET_CARD, manse));
        t.resolveCurrentActionUnblocked();
        assertThat(manse.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void anarchistUprisingBurnsOnePoolPerControlledMinionForEachMethuselah() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caller = t.spawnVampire(t.alice(), GILBERT, 7);
        caller.set(Attributes.TITLE, Title.PRINCE.name());
        t.spawnVampire(t.bob(), ANSON, 8);
        t.spawnVampire(t.bob(), GIDEON, 3);
        t.spawnTorporVampire(t.bob(), ZEBULON, 0);
        // Uncontrolled vampire does NOT count as controlled minion
        t.spawnUncontrolled(t.alice(), CHESTER, 2);
        CardView uprising = t.spawnHandCard(t.alice(), "100059");
        t.game().reconcile();

        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "100059", caller, uprising);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), caller);

        // Alice controls 1 minion (caller); Bob controls 3 minions (2 ready + 1 torpor)
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);
    }

    @Test
    void malkavianJusticarGrantsMalkavianBonusVoteAndUniqueJusticarTitle() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView zebulon = t.spawnVampire(t.alice(), ZEBULON, 5); // untitled Camarilla Malkavian
        CardView anson = t.spawnVampire(t.bob(), ANSON, 8); // non-Malkavian
        CardView card = t.spawnHandCard(t.alice(), "101154");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101154", zebulon, card);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, zebulon);

        ReferendumView ref = t.currentReferendum();
        assertThat(ref).isNotNull();
        // Untitled Malkavian gets +1 vote during Malkavian Justicar referendum
        assertThat(ref.totalVotesForMinion(zebulon)).isEqualTo(1);
        assertThat(ref.totalVotesForMinion(anson)).isEqualTo(0);

        t.resolveReferendumFor(t.alice(), zebulon);

        assertThat(card.region()).isEqualTo(Region.IN_PLAY);
        assertThat(zebulon.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.JUSTICAR);
        assertThat(t.cards().byId("101154").isUnique()).isTrue();
    }

    @Test
    void ratsWarningUnlocksLockedVampireDuringBleedAndGrantsCarryoverPressAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bleeder = t.spawnVampire(t.alice(), ANSON, 8);
        CardView defender = t.spawnVampire(t.bob(), CHESTER, 7);
        defender.set(Attributes.LOCKED, true);
        CardView ratsWarning = t.spawnHandCard(t.bob(), "101547");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), bleeder);
        t.passActionImpulse(t.alice());

        assertThat(isUsable(t, "101547_2", defender, ratsWarning)).isTrue();
        t.playAction(t.bob(), "101547_2", defender, ratsWarning);
        assertThat(defender.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Now unlocked defender blocks the bleed -> enters combat with 101547:press carryover
        t.declareBlock(t.bob(), defender);
        t.passAllActionImpulse();

        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(t.findCombatEffect("101547:press")).isNotNull();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);

        // Defender uses the optional press from Rat's Warning [ANI] to continue to round 2
        t.pressFromEffect(t.bob(), "101547:press", "press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(t.currentCombat().round()).isEqualTo(2);
        t.resolveHandStrikeCombat();
    }

    @Test
    void mindNumbStunsUnlockedVampireWithSuperiorStealthAndSkipsNextUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), GIDEON, 3);
        CardView victim = t.spawnVampire(t.bob(), ANSON, 8);
        CardView mindNumb = t.spawnHandCard(t.alice(), "101211");

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "101211_2", actor, mindNumb, Arg.of(Attributes.TARGET_MINION, victim));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // 1 blood paid, victim locked with 1 stun counter
        assertThat(actor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(victim.optionalInteger(Attributes.STUN_COUNTERS, 0)).isEqualTo(1);

        // During Bob's next unlock phase, stun prevents unlocking and consumes the stun counter
        t.enterUnlockPhase(t.bob());
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(victim.optionalInteger(Attributes.STUN_COUNTERS, 0)).isEqualTo(0);

        // Following unlock phase, victim unlocks normally
        t.enterUnlockPhase(t.bob());
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }
}
