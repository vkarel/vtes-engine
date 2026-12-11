package net.vekn.vtes.cards;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Batch 2 core VTES keyword rules:
 * {@code Blood Cursed}, {@code Red List} (marking and entering combat),
 * {@code Slave} (directed-action restriction and combat interception),
 * and {@code Vehicle} (max one vehicle per minion).
 */
class CoreKeywordRulesBatch2Test {

    private static final String AMBROGINO_RED_LIST = "200069"; // Giovanni, cap 9, Red List, ADV
    private static final String ABD_AL_RASHID_BLOOD_CURSED = "200004"; // Banu Haqim, Blood Cursed
    private static final String CEDRIC_TREMERE_SLAVE = "200257"; // Gargoyle, Tremere slave
    private static final String AMBROSIO = "200070"; // Lasombra, cap 10
    private static final String ANATOLE = "200079"; // Malkavian, cap 8
    private static final String ANASTASIA = "200077"; // Gangrel, cap 3
    private static final String SPORT_BIKE = "101856"; // Vehicle
    private static final String HELICOPTER = "100909"; // Vehicle
    private static final String AMARANTH = "100043"; // Combat diablerie

    @Test
    void bloodCursedVampireCannotCommitDiablerieAsActionOrInCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.env().cards().byId(ABD_AL_RASHID_BLOOD_CURSED).isBloodCursed()).isTrue();
        assertThat(t.env().cards().byId(ANATOLE).isBloodCursed()).isFalse();
        CardView cursed = t.spawnVampire(t.alice(), ABD_AL_RASHID_BLOOD_CURSED, 5);
        CardView normal = t.spawnVampire(t.alice(), ANATOLE, 6);
        CardView torporVictim = t.spawnTorporVampire(t.bob(), ANASTASIA, 0);

        t.enterMinionPhase(t.alice());
        GameActionDefinition diablerieDef = t.game().gameActionDefinitions().byId(StandardGameActions.DIABLERIE);
        assertThat(diablerieDef.isAssignable(t.game(), cursed)).isFalse();
        assertThat(diablerieDef.isAssignable(t.game(), normal)).isTrue();

        // Combat diablerie (e.g. Amaranth) also blocked for Blood Cursed vampire
        CardView combatVictim = t.spawnVampire(t.bob(), ANASTASIA, 1);
        CombatView combat = t.startCombatAtStep(cursed, combatVictim, CombatStep.CHOOSE_STRIKES, t.alice());
        combat.recordPendingRegionChange(new PendingRegionChange(
                combatVictim.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        StandardGameActions.performCombatDiablerie(t.game(), combat, cursed, combatVictim);
        assertThat(combatVictim.region()).isEqualTo(Region.READY);
        assertThat(torporVictim.region()).isEqualTo(Region.TORPOR);
        assertThat(t.env().cards().byId(AMARANTH).isImplemented()).isTrue();
    }

    @Test
    void redListMinionCanBeMarkedInMasterPhaseAndEnteredIntoCombatAtPlusOneStealthForOneBlood() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView hunter = t.spawnVampire(t.alice(), AMBROSIO, 6);
        CardView redList = t.spawnVampire(t.bob(), AMBROGINO_RED_LIST, 9);
        assertThat(t.env().cards().byId(AMBROGINO_RED_LIST).isRedList()).isTrue();

        // Master phase: Alice spends 1 master phase action to mark Bob's Red List vampire
        t.enterMasterPhase(t.alice(), 1);
        t.playAction(t.alice(), StandardGameActions.RED_LIST_MARK, t.alice(), redList);
        assertThat(t.alice().masterActions()).isEqualTo(0);
        assertThat(redList.optionalId(Attributes.RED_LIST_MARKED_BY)).contains(t.alice().id());

        // Minion phase: Alice's vampire enters combat with the marked Red List minion at +1 stealth for 1 blood
        t.enterMinionPhase(t.alice());
        t.chooseAction(t.alice(), StandardGameActions.RED_LIST_ENTER_COMBAT, hunter, redList);
        t.passCancelWindow();
        ActionView action = t.currentAction();
        assertThat(action.stealth()).isEqualTo(1);
        assertThat(action.isDirected()).isTrue();

        t.resolveCurrentActionUnblocked();
        assertThat(hunter.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        CombatView combat = t.currentCombat();
        assertThat(combat.actingMinionId()).isEqualTo(hunter.id());
        assertThat(combat.defendingMinionId()).isEqualTo(redList.id());

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // Same vampire cannot enter combat with Red List a second time this turn
        hunter.set(Attributes.LOCKED, false);
        GameActionDefinition enterDef = t.game().gameActionDefinitions()
                .byId(StandardGameActions.RED_LIST_ENTER_COMBAT);
        assertThat(enterDef.isUsable(t.game(), redList, hunter)).isFalse();
    }

    @Test
    void slaveCannotTakeDirectedActionsWithoutReadyMasterClanAndCanInterceptBlockedMasterCombat() {
        CardTestHarness t = CardTestHarness.threePlayer();
        assertThat(t.env().cards().byId(CEDRIC_TREMERE_SLAVE).slaveClan()).contains("Tremere");
        CardView slave = t.spawnVampire(t.alice(), CEDRIC_TREMERE_SLAVE, 6);
        CardView blocker = t.spawnVampire(t.bob(), ANATOLE, 6);

        t.enterMinionPhase(t.alice());
        GameActionDefinition bleedDef = t.game().gameActionDefinitions().byId(StandardGameActions.BLEED);
        GameActionDefinition huntDef = t.game().gameActionDefinitions().byId(StandardGameActions.HUNT);

        // Without a ready Tremere, the Tremere slave CANNOT take directed actions (bleed), but CAN hunt (undirected)
        assertThat(bleedDef.isUsable(t.game(), slave, slave)).isFalse();
        assertThat(huntDef.isUsable(t.game(), slave, slave)).isTrue();

        // Spawn a ready Tremere master -> now the slave CAN take directed actions
        CardView master = t.spawnVampire(t.alice(), AMBROSIO, 6);
        master.set(Attributes.CLAN, "Tremere");
        assertThat(bleedDef.isUsable(t.game(), slave, slave)).isTrue();

        // When the Tremere master is blocked, the ready unlocked slave locks during ACTION_BLOCKED,
        // unlocks the master, and enters combat with the blocker instead
        t.declareBleed(t.alice(), master);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passActionImpulseTo(t.alice());
        assertThat(t.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);

        t.playAction(t.alice(), StandardGameActions.SLAVE_INTERCEPT_COMBAT, slave, slave);
        assertThat(slave.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(master.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Pass remaining impulse in ACTION_BLOCKED -> combat opens between SLAVE and BLOCKER (not master)
        t.passAllActionImpulse();
        CombatView combat = t.currentCombat();
        assertThat(combat.actingMinionId()).isEqualTo(slave.id());
        assertThat(combat.defendingMinionId()).isEqualTo(blocker.id());
    }

    @Test
    void vehicleEquipmentEnforcesMaxOneVehiclePerMinionAcrossDifferentVehicles() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView alice = t.spawnVampire(t.alice(), AMBROSIO, 6);
        CardView bike = t.spawnHandCard(t.alice(), SPORT_BIKE);
        CardView heli = t.spawnHandCard(t.alice(), HELICOPTER);
        assertThat(t.env().cards().byId(SPORT_BIKE).isVehicle()).isTrue();
        assertThat(t.env().cards().byId(HELICOPTER).isVehicle()).isTrue();

        t.enterMinionPhase(t.alice());
        // Before equipping any vehicle, both Sport Bike and Helicopter are usable
        assertThat(t.usableActions(bike, alice)).isNotEmpty();
        assertThat(t.usableActions(heli, alice)).isNotEmpty();

        // Attach Sport Bike -> Helicopter (a different vehicle) is no longer usable on the same minion
        t.attachInPlayCard(t.alice(), alice, SPORT_BIKE);
        assertThat(CardRequirements.hasAttachedVehicle().test(t.game(), alice)).isTrue();
        assertThat(t.usableActions(bike, alice)).isEmpty();
        assertThat(t.usableActions(heli, alice)).isEmpty();
    }
}
