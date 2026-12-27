package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * End-to-end tests for Batch A of the 2-Player allowed Action cards.
 */
class TwoPlayerActionsBatchATest {

    private record Setup(CardTestHarness t, CardView aliceVamp, CardView bobVamp) {
    }

    private static Setup createFixture(String aliceVampId, String bobVampId) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.alice().set(Attributes.POOL, 30);
        t.bob().set(Attributes.POOL, 30);
        CardView aliceVamp = t.spawnVampire(t.alice(), aliceVampId, 4);
        CardView bobVamp = t.spawnVampire(t.bob(), bobVampId, 4);
        return new Setup(t, aliceVamp, bobVamp);
    }

    @Test
    void entrancementBleedsAtInferiorAndStealsAllyAtSuperior() {
        Setup s = createFixture("201635", "201711"); // Adelino (pre)
        CardTestHarness t = s.t();
        CardView entrancement1 = t.spawnHandCard(t.alice(), "100652");

        // Inferior [pre]: bleed with +1 bleed (total 2)
        List<GameActionDefinition> infDefs = t.usableActions(entrancement1, s.aliceVamp());
        assertThat(infDefs).hasSize(1);
        t.playAction(t.alice(), infDefs.getFirst().id(), s.aliceVamp(), entrancement1)
                .passAllActionImpulse();

        assertThat(t.bob().pool()).isEqualTo(28);

        // Superior [PRE]: unlock & switch to Marcos Belegrad (PRE), steal Bob's ally
        s.aliceVamp().set(Attributes.LOCKED, false);
        CardView marcos = t.spawnVampire(t.alice(), "201702", 4);
        CardView bobAlly = t.spawnAlly(t.bob(), "102293", 3);
        CardView entrancement2 = t.spawnHandCard(t.alice(), "100652");

        List<GameActionDefinition> supDefs = t.usableActions(entrancement2, marcos);
        assertThat(supDefs).hasSize(2);

        t.playAction(t.alice(), supDefs.get(1).id(), marcos, entrancement2,
                Arg.of(Attributes.TARGET_MINION, bobAlly));

        ActionView action = t.currentAction();
        assertThat(action.isDirected()).isTrue();
        assertThat(action.stealth()).isEqualTo(1);

        t.passAllActionImpulse();
        assertThat(bobAlly.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobAlly.region()).isEqualTo(Region.READY);
        assertThat(bobAlly.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
    }

    @Test
    void farMasteryStealsRetainerDirectedOrUndirectedAndStealsAllyAtSuperior() {
        Setup s = createFixture("201711", "201710"); // Braden (dom), Azucena (DOM)
        CardTestHarness t = s.t();

        // 1) Own other vampire has a retainer -> [dom] is UNDIRECTED
        CardView aliceOtherVamp = t.spawnVampire(t.alice(), "201725", 4);
        CardView ownRetainer = t.attachInPlayCard(t.alice(), aliceOtherVamp, "102360");
        ownRetainer.set(Attributes.LIFE, 2);

        CardView fm1 = t.spawnHandCard(t.alice(), "100703");
        List<GameActionDefinition> infDefs = t.usableActions(fm1, s.aliceVamp());
        assertThat(infDefs).hasSize(1);

        t.playAction(t.alice(), infDefs.getFirst().id(), s.aliceVamp(), fm1,
                Arg.of(Attributes.TARGET_CARD, ownRetainer));

        ActionView action1 = t.currentAction();
        assertThat(action1.isDirected()).isFalse();
        assertThat(action1.stealth()).isEqualTo(1);
        t.passAllActionImpulse();

        assertThat(ownRetainer.attachedToId()).contains(s.aliceVamp().id());
        assertThat(ownRetainer.controllerId()).isEqualTo(t.alice().id());

        // 2) Opponent vampire has a retainer -> [dom] is DIRECTED
        CardView bobRetainer = t.attachInPlayCard(t.bob(), s.bobVamp(), "102360");
        bobRetainer.set(Attributes.LIFE, 2);
        s.aliceVamp().set(Attributes.LOCKED, false);
        CardView fm2 = t.spawnHandCard(t.alice(), "100703");

        t.playFirstUsableAction(t.alice(), s.aliceVamp(), fm2, Arg.of(Attributes.TARGET_CARD, bobRetainer));

        ActionView action2 = t.currentAction();
        assertThat(action2.isDirected()).isTrue();
        t.passAllActionImpulse();

        assertThat(bobRetainer.attachedToId()).contains(s.aliceVamp().id());
        assertThat(bobRetainer.controllerId()).isEqualTo(t.alice().id());

        // 3) Superior [DOM] steals Bob's ally
        CardView aliceDomSup = t.spawnVampire(t.alice(), "201710", 4);
        CardView bobAlly = t.spawnAlly(t.bob(), "102293", 3);
        CardView fm3 = t.spawnHandCard(t.alice(), "100703");
        List<GameActionDefinition> supDefs = t.usableActions(fm3, aliceDomSup);
        assertThat(supDefs).hasSize(2);

        t.playAction(t.alice(), supDefs.get(1).id(), aliceDomSup, fm3,
                        Arg.of(Attributes.TARGET_MINION, bobAlly))
                .passAllActionImpulse();

        assertThat(bobAlly.controllerId()).isEqualTo(t.alice().id());
    }

    @Test
    void fifthTraditionHospitalityAddsFourBloodCappedAtCapacityToReadyOrTorporVampire() {
        Setup s = createFixture("201702", "201711"); // Marcos (Prince), Braden (cap 4)
        CardTestHarness t = s.t();
        CardView nonPrince = t.spawnVampire(t.alice(), "201711", 4);
        CardView hosp = t.spawnHandCard(t.alice(), "100727");

        assertThat(t.usableActions(hosp, nonPrince)).isEmpty();
        List<GameActionDefinition> defs = t.usableActions(hosp, s.aliceVamp());
        assertThat(defs).hasSize(1);

        s.bobVamp().moveTo(Region.TORPOR);
        s.bobVamp().set(Attributes.BLOOD, 2); // cap 4 -> gains 2, capped at 4

        t.playAction(t.alice(), defs.getFirst().id(), s.aliceVamp(), hosp,
                Arg.of(Attributes.TARGET_MINION, s.bobVamp()));

        ActionView action = t.currentAction();
        assertThat(action.isDirected()).isFalse();
        assertThat(action.stealth()).isEqualTo(1);
        t.passAllActionImpulse();

        assertThat(s.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(s.bobVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void fleetnessBleedsAtInferiorAndEntersCombatWithLockedMinionAndManeuverAtSuperior() {
        Setup s = createFixture("201635", "201711"); // Adelino (cel)
        CardTestHarness t = s.t();
        CardView fl1 = t.spawnHandCard(t.alice(), "100747");

        List<GameActionDefinition> infDefs = t.usableActions(fl1, s.aliceVamp());
        assertThat(infDefs).hasSize(1);
        t.playAction(t.alice(), infDefs.getFirst().id(), s.aliceVamp(), fl1);

        ActionView bleedAction = t.currentAction();
        assertThat(bleedAction.stealth()).isEqualTo(1);
        t.passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(29);

        // Superior [CEL]: requires locked target, grants maneuver carryover
        CardView marcos = t.spawnVampire(t.alice(), "201702", 4);
        CardView fl2 = t.spawnHandCard(t.alice(), "100747");
        // Without a locked minion controlled by another Methuselah, only [cel] bleed is usable
        assertThat(t.usableActions(fl2, marcos)).hasSize(1);

        CardView bobUnlocked = t.spawnVampire(t.bob(), "200015", 4);
        s.bobVamp().set(Attributes.LOCKED, true);
        GameActionDefinition supDef = t.usableActions(fl2, marcos).get(1);

        t.chooseAction(t.alice(), supDef.id(), marcos, fl2);

        // Unlocked minion must be rejected
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_MINION, bobUnlocked))
                .isInstanceOf(RuntimeException.class);

        t.provideArg(t.alice(), Attributes.TARGET_MINION, s.bobVamp())
                .passCancelWindow()
                .passAllActionImpulse();

        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(t.currentCombat().attachedEffects())
                .anyMatch(e -> "100747:maneuver".equals(e.definitionId()));
    }

    @Test
    void fourthTraditionAccountingAddsThreeBloodToYoungerUncontrolledVampire() {
        Setup s = createFixture("201702", "201711"); // Marcos (Prince, cap 8)
        CardTestHarness t = s.t();
        CardView younger = t.spawnUncontrolled(t.alice(), "200015", 0);
        CardView fourth = t.spawnHandCard(t.alice(), "100782");

        List<GameActionDefinition> defs = t.usableActions(fourth, s.aliceVamp());
        assertThat(defs).hasSize(1);

        t.playAction(t.alice(), defs.getFirst().id(), s.aliceVamp(), fourth,
                Arg.of(Attributes.TARGET_CARD, younger));

        ActionView action = t.currentAction();
        assertThat(action.isDirected()).isFalse();
        assertThat(action.stealth()).isEqualTo(1);
        t.passAllActionImpulse();

        assertThat(s.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(younger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void restorationGainsTwoOrThreeBloodCappedAtCapacity() {
        Setup s = createFixture("200015", "201711"); // Adri (for, cap 2)
        CardTestHarness t = s.t();
        s.aliceVamp().set(Attributes.BLOOD, 1);
        CardView r1 = t.spawnHandCard(t.alice(), "101613");

        List<GameActionDefinition> infDefs = t.usableActions(r1, s.aliceVamp());
        assertThat(infDefs).hasSize(1);
        t.playAction(t.alice(), infDefs.getFirst().id(), s.aliceVamp(), r1)
                .passAllActionImpulse();
        assertThat(s.aliceVamp().optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        CardView anja = t.spawnVampire(t.alice(), "201725", 1); // FOR, cap 8
        CardView r2 = t.spawnHandCard(t.alice(), "101613");
        List<GameActionDefinition> supDefs = t.usableActions(r2, anja);
        assertThat(supDefs).hasSize(2);
        t.playAction(t.alice(), supDefs.get(1).id(), anja, r2)
                .passAllActionImpulse();
        assertThat(anja.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void rewildingBurnsOpponentLocationAndTwoPool() {
        Setup s = createFixture("200077", "201711"); // Anastasia Grey (Gangrel)
        CardTestHarness t = s.t();
        CardView aliceLoc = t.attachInPlayCard(t.alice(), t.alice(), "100135");
        CardView bobLoc = t.attachInPlayCard(t.bob(), t.bob(), "100135");
        CardView rewilding = t.spawnHandCard(t.alice(), "101632");

        assertThat(t.usableActions(rewilding, s.bobVamp())).isEmpty();
        List<GameActionDefinition> defs = t.usableActions(rewilding, s.aliceVamp());
        assertThat(defs).hasSize(1);

        t.chooseAction(t.alice(), defs.getFirst().id(), s.aliceVamp(), rewilding);

        // Own location must be rejected
        assertThatThrownBy(() -> t.provideArg(t.alice(), Attributes.TARGET_CARD, aliceLoc))
                .isInstanceOf(RuntimeException.class);

        t.provideArg(t.alice(), Attributes.TARGET_CARD, bobLoc)
                .passCancelWindow()
                .passAllActionImpulse();

        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.bob().pool()).isEqualTo(28);
    }

    @Test
    void lineBrawlStealsPoolEntersCombatAndBleedsForAnarch() {
        Setup s = createFixture("201576", "201711"); // Aline Gadeke (Anarch, cel/POT/PRE)
        CardTestHarness t = s.t();
        CardView nonAnarch = t.spawnVampire(t.alice(), "201635", 4);
        CardView lb1 = t.spawnHandCard(t.alice(), "102229");

        assertThat(t.usableActions(lb1, nonAnarch)).isEmpty();
        List<GameActionDefinition> defs = t.usableActions(lb1, s.aliceVamp());
        assertThat(defs).hasSize(3);

        // [cel]: steal 1 pool from Bob
        t.playAction(t.alice(), defs.get(0).id(), s.aliceVamp(), lb1, Arg.of(Attributes.TARGET_PLAYER, t.bob()))
                .passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(29);
        assertThat(t.alice().pool()).isEqualTo(31);

        // [pre]: bleed with +1 bleed (total 2)
        s.aliceVamp().set(Attributes.LOCKED, false);
        CardView lb2 = t.spawnHandCard(t.alice(), "102229");
        t.playAction(t.alice(), t.usableActions(lb2, s.aliceVamp()).get(2).id(), s.aliceVamp(), lb2)
                .passAllActionImpulse();
        assertThat(t.bob().pool()).isEqualTo(27);

        // [pot]: enter combat with bobVamp
        s.aliceVamp().set(Attributes.LOCKED, false);
        CardView lb3 = t.spawnHandCard(t.alice(), "102229");
        t.playAction(t.alice(), t.usableActions(lb3, s.aliceVamp()).get(1).id(), s.aliceVamp(), lb3,
                        Arg.of(Attributes.TARGET_MINION, s.bobVamp()))
                .passAllActionImpulse();
        assertThat(t.game().view().currentCombat()).isPresent();
    }

    @Test
    void umbrousClutchEntersCombatAtInferiorAndGrantsManeuverAtSuperior() {
        Setup s = createFixture("201711", "201710"); // Braden (obl), Azucena (OBL)
        CardTestHarness t = s.t();
        CardView uc1 = t.spawnHandCard(t.alice(), "102306");

        List<GameActionDefinition> infDefs = t.usableActions(uc1, s.aliceVamp());
        assertThat(infDefs).hasSize(1);
        t.playAction(t.alice(), infDefs.getFirst().id(), s.aliceVamp(), uc1,
                Arg.of(Attributes.TARGET_MINION, s.bobVamp()));

        ActionView action1 = t.currentAction();
        assertThat(action1.stealth()).isEqualTo(1);
        t.passAllActionImpulse();

        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(t.currentCombat().attachedEffects())
                .noneMatch(e -> "102306:maneuver".equals(e.definitionId()));

        // Superior [OBL]: enters combat with 1 optional maneuver carryover
        Setup s2 = createFixture("201710", "201710");
        CardTestHarness t2 = s2.t();
        CardView uc2 = t2.spawnHandCard(t2.alice(), "102306");
        List<GameActionDefinition> supDefs = t2.usableActions(uc2, s2.aliceVamp());
        assertThat(supDefs).hasSize(2);

        t2.playAction(t2.alice(), supDefs.get(1).id(), s2.aliceVamp(), uc2,
                        Arg.of(Attributes.TARGET_MINION, s2.bobVamp()))
                .passAllActionImpulse();

        assertThat(t2.game().view().currentCombat()).isPresent();
        assertThat(t2.currentCombat().attachedEffects())
                .anyMatch(e -> "102306:maneuver".equals(e.definitionId()));
    }
}
