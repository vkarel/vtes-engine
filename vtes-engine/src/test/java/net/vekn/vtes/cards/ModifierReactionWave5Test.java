package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.effects.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 30 Wave 5 Action Modifiers and Reactions implemented in
 * {@link net.vekn.vtes.effects.ModifierReactionFactories}.
 */
class ModifierReactionWave5Test {

    // Standard test vampires / allies / cards
    private static final String VAMP_CAM_VENTRUE = "200040";      // Alan Sovereign (cap 6, Camarilla)
    private static final String VAMP_CAM_BRUJAH = "201635";       // Adelino Da Silva (cap 5, Camarilla)
    private static final String VAMP_DAUGHTER_1 = "200091";       // Angela Preston (Daughter of Cacophony)
    private static final String VAMP_DAUGHTER_2 = "200258";       // Celeste (Daughter of Cacophony)
    private static final String VAMP_KIASYD = "200172";           // Bartholomew (Kiasyd)
    private static final String VAMP_BANU_HAQIM = "200004";       // Abd al-Rashid (Banu Haqim)
    private static final String VAMP_VENTRUE_ANTI = "200198";     // Billy (Ventrue antitribu)
    private static final String VAMP_PRIMOGEN = "200083";         // Andreas (Primogen, Camarilla)
    private static final String VAMP_ANARCH = "200314";           // Dancin' Dana (Anarch, cap 6)
    private static final String VAMP_SERAPH = "200165";           // Banjoko (Black Hand, Seraph)
    private static final String VAMP_BLACK_HAND = "200129";       // Aredhel (Black Hand, non-Seraph)
    private static final String ALLY_ROYALS = "102217";           // 47th Street Royals (life 2)
    private static final String EQUIP_LEATHER_JACKET = "101081";  // Leather Jacket (cost 1 pool)
    private static final String POL_ANARCHIST_UPRISING = "100059"; // Zero-terms political action

    // -------------------------------------------------------------------------
    // Wave 5A: Action Modifiers (15 cards)
    // -------------------------------------------------------------------------

    @Test
    void animalMagnetismGrantsVotesAtInferiorAndSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Disciplines.ANIMALISM, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR);
        CardView pol1 = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        CardView pol2 = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        CardView am1 = t.spawnHandCard(t.alice(), "100069");
        CardView am2 = t.spawnHandCard(t.alice(), "100069");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, actor, pol1);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref1 = t.advanceReferendumTo(ReferendumState.POLLING);
        int baseVotes1 = ref1.totalVotesForMinion(actor);

        // Inferior [ani][obf]: +1 vote
        t.playAction(t.alice(), "100069", actor, am1);
        assertThat(ref1.totalVotesForMinion(actor)).isEqualTo(baseVotes1 + 1);
        t.resolveReferendumFor(t.alice(), actor);

        // Superior [ANI][OBF]: +3 votes in a fresh referendum
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, actor, pol2);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref2 = t.advanceReferendumTo(ReferendumState.POLLING);
        int baseVotes2 = ref2.totalVotesForMinion(actor);
        t.playAction(t.alice(), "100069_2", actor, am2);
        assertThat(ref2.totalVotesForMinion(actor)).isEqualTo(baseVotes2 + 3);
    }

    @Test
    void truthOfAThousandLiesAddsBleedAtInferiorAndUnlocksPostActionAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 6);
        actor.set(Disciplines.SERPENTIS, DisciplineLevel.SUPERIOR);
        CardView card1 = t.spawnHandCard(t.alice(), "102044");
        CardView card2 = t.spawnHandCard(t.alice(), "102044");
        t.game().reconcile();

        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "102044", actor, card1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);

        // Resolve bleed unblocked (card1 already played on this action, so test post-action on next action)
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 3);

        // Second bleed: resolve unblocked -> post-action window opens -> play [SER] to unlock
        actor.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        t.playAction(t.alice(), "102044_2", actor, card2);
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(actor.blood()).isEqualTo(2); // 6 - 2 - 2
    }

    @Test
    void inevitabilityOfTheVoidScalesWithTargetAshHeapAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.NECROMANCY, DisciplineLevel.SUPERIOR);
        for (int i = 0; i < 23; i++) {
            t.spawnAshHeapCard(t.bob(), EQUIP_LEATHER_JACKET);
        }
        CardView infCard = t.spawnHandCard(t.alice(), "100974");
        CardView supCard = t.spawnHandCard(t.alice(), "100974");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "100974_2", actor, supCard);
        // 23 cards in Bob's ash heap -> +2 bleed (base 1 + 2 = 3)
        assertThat(bleed.bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();

        // Also test inferior +1 bleed on a fresh bleed
        actor.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "100974", actor, infCard);
        assertThat(bleed2.bleedAmount()).isEqualTo(2);
    }

    @Test
    void virtuosaSupportsStealthBleedAndUnblockableAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_DAUGHTER_1, 8);
        actor.set(Disciplines.PRESENCE, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.MELPOMINEE, DisciplineLevel.SUPERIOR);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        CardView v1 = t.spawnHandCard(t.alice(), "102124");
        CardView v2 = t.spawnHandCard(t.alice(), "102124");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        // [MEL] as action is announced: unblockable
        t.playAction(t.alice(), "102124_4", actor, v1);
        assertThat(bleed.isBlockingForbidden(blocker)).isTrue();
        assertThat(actor.blood()).isEqualTo(5);
        t.resolveCurrentActionUnblocked();

        // [mel] +2 bleed (limited) on a fresh bleed
        actor.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "102124_2", actor, v2);
        assertThat(bleed2.bleedAmount()).isEqualTo(3);
        assertThat(actor.blood()).isEqualTo(2);
    }

    @Test
    void empoweringThePuppetKingWorksForNonActingUnlockedAndLockedAtSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_BRUJAH, 5);
        CardView helper = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        helper.set(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR);
        CardView card1 = t.spawnHandCard(t.alice(), "100639");
        CardView card2 = t.spawnHandCard(t.alice(), "100639");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        // Inferior [dom]: ready unlocked non-acting vampire gives +1 bleed
        t.playAction(t.alice(), "100639", helper, card1);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Superior [DOM]: locked non-acting vampire can still play it
        actor.set(Attributes.LOCKED, false);
        helper.set(Attributes.LOCKED, true);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        assertThat(t.game().gameActionDefinitions().byId("100639").isUsable(t.game(), helper)).isFalse();
        t.playAction(t.alice(), "100639_2", helper, card2);
        assertThat(bleed2.bleedAmount()).isEqualTo(2);
    }

    @Test
    void ensembleAddsBleedPerUnlockedDaughterAndLocksAllDaughters() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView d1 = t.spawnVampire(t.alice(), VAMP_DAUGHTER_1, 5);
        CardView d2 = t.spawnVampire(t.alice(), VAMP_DAUGHTER_2, 5);
        CardView d3 = t.spawnVampire(t.alice(), VAMP_DAUGHTER_1, 5);
        CardView card = t.spawnHandCard(t.alice(), "100649");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // d1 locks on declaring bleed; d2 and d3 remain unlocked -> +2 bleed, and all get locked
        ActionView bleed = t.declareBleed(t.alice(), d1);
        t.playAction(t.alice(), "100649", d1, card);

        assertThat(bleed.bleedAmount()).isEqualTo(3); // 1 base + 2 unlocked Daughters
        assertThat(d1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(d2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(d3.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void adhocracyCoversBleedVotesAndStrengthCarryover() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_ANARCH, 6);
        actor.set(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.CHIMERSTRY, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.POTENCE, DisciplineLevel.INFERIOR);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        CardView cAni = t.spawnHandCard(t.alice(), "100022");
        CardView cPot = t.spawnHandCard(t.alice(), "100022");
        CardView cChi = t.spawnHandCard(t.alice(), "100022");
        CardView pol = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        t.game().reconcile();

        // [ani]: +1 bleed
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "100022", actor, cAni);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // [pot]: +1 strength carryover if blocked (separate action since same card name)
        actor.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "100022_3", actor, cPot);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        CombatView combat = t.currentCombat();
        assertThat(combat).isNotNull();
        assertThat(t.findCombatEffect("100022:str")).isNotNull();
        t.resolveHandStrikeCombat();

        // [chi]: +3 votes during polling step
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, actor, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        int baseVotes = ref.totalVotesForMinion(actor);
        t.playAction(t.alice(), "100022_2", actor, cChi);
        assertThat(ref.totalVotesForMinion(actor)).isEqualTo(baseVotes + 3);
    }

    @Test
    void smokeAndMirrorsCoversChiCarryoverObfRestrictionAndObtInterceptPenalty() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_ANARCH, 6);
        actor.set(Disciplines.CHIMERSTRY, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.OBFUSCATE, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.OBTENEBRATION, DisciplineLevel.INFERIOR);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        blocker.set(Attributes.INTERCEPT, 2);
        CardView cChi = t.spawnHandCard(t.alice(), "101813");
        CardView cObf = t.spawnHandCard(t.alice(), "101813");
        CardView cObt = t.spawnHandCard(t.alice(), "101813");
        CardView equip = t.spawnHandCard(t.alice(), EQUIP_LEATHER_JACKET);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        // [obf] is NOT usable during bleed action
        assertThat(t.game().gameActionDefinitions().byId("101813_2").isUsable(t.game(), actor)).isFalse();

        // [chi]: +1 stealth and maneuver carryover if blocked
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101813", actor, cChi);
        assertThat(bleed.stealth()).isEqualTo(1);
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        assertThat(t.findCombatEffect("101813:maneuver")).isNotNull();
        t.resolveHandStrikeCombat();

        // [obt]: -1 intercept against blocking vampire on a second action
        actor.set(Attributes.LOCKED, false);
        blocker.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101813_3", actor, cObt);
        assertThat(bleed2.intercept()).isEqualTo(1); // 2 - 1
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // [obf]: +2 stealth IS usable on an equip action
        actor.set(Attributes.LOCKED, false);
        blocker.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), EQUIP_LEATHER_JACKET, actor, equip);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101813_2", actor, cObf);
        assertThat(t.currentAction().stealth()).isEqualTo(3); // equip base 1 + 2
    }

    @Test
    void zephyrUnlocksAfterBlockedActionAtInferiorAndSuperior() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 6);
        actor.set(Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        CardView z1 = t.spawnHandCard(t.alice(), "102205");
        CardView z2 = t.spawnHandCard(t.alice(), "102205");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.bleedAndBlock(t.alice(), actor, t.bob(), blocker);
        t.resolveHandStrikeCombat();
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);

        // Inferior [cel]: sets UNLOCK_AT_END_OF_TURN
        t.playAction(t.alice(), "102205", actor, z1);
        assertThat(actor.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false)).isTrue();
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.passAllActionImpulse();

        // Superior [CEL]: unlocks immediately on a second blocked action
        actor.set(Attributes.LOCKED, false);
        blocker.set(Attributes.LOCKED, false);
        t.bleedAndBlock(t.alice(), actor, t.bob(), blocker);
        t.resolveHandStrikeCombat();
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        t.playAction(t.alice(), "102205_2", actor, z2);
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void asTheCrowUnlocksFlightMinionOncePerTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 6);
        actor.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
        CardView crow1 = t.spawnHandCard(t.alice(), "100102");
        CardView crow2 = t.spawnHandCard(t.alice(), "100102");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.advanceActionTo(ActionState.POST_ACTION);

        t.playAction(t.alice(), "100102", actor, crow1);
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(actor.isUsedThisTurn("100102")).isTrue();
        // Second copy not usable this turn
        assertThat(t.game().gameActionDefinitions().byId("100102").isUsable(t.game(), actor)).isFalse();
        assertThat(crow2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void seraphsSecondUnlocksActingBlackHandVampireOncePerTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bhVamp = t.spawnVampire(t.alice(), VAMP_BLACK_HAND, 5);
        CardView seraph = t.spawnVampire(t.alice(), VAMP_SERAPH, 5);
        CardView ss1 = t.spawnHandCard(t.alice(), "101724");
        CardView ss2 = t.spawnHandCard(t.alice(), "101724");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), bhVamp);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(bhVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        t.playAction(t.alice(), "101724", seraph, ss1);
        assertThat(bhVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(seraph.isUsedThisTurn("101724")).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("101724").isUsable(t.game(), seraph)).isFalse();
        assertThat(ss2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void backroomDealGrantsStealthToPrimogenOrCamarillaAndLimitsOncePerAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView primogen = t.spawnVampire(t.alice(), VAMP_PRIMOGEN, 5);
        CardView camVamp = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        CardView bd1 = t.spawnHandCard(t.alice(), "102370");
        CardView bd2 = t.spawnHandCard(t.alice(), "102370");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), camVamp);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());

        // Non-acting Primogen gives acting Camarilla vampire +1 stealth
        t.playAction(t.alice(), "102370_2", primogen, bd1);
        assertThat(bleed.stealth()).isEqualTo(1);

        // Max 1 Backroom Deal per action
        assertThat(t.game().gameActionDefinitions().byId("102370_2").isUsable(t.game(), primogen)).isFalse();
        assertThat(bd2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void molesTunnelingHandlesInterceptPenaltyAndStealthLevels() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 6); // cap 6
        actor.set(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.SPIRITUS, DisciplineLevel.SUPERIOR);
        CardView youngerBlocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5); // cap 5 < 6
        youngerBlocker.set(Attributes.INTERCEPT, 2);
        CardView mAni = t.spawnHandCard(t.alice(), "101234");
        CardView mSpiSup = t.spawnHandCard(t.alice(), "101234");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), youngerBlocker);
        t.passActionImpulseTo(t.alice());

        // [ani]: -1 intercept vs younger vampire (costs 1 blood)
        t.playAction(t.alice(), "101234", actor, mAni);
        assertThat(bleed.intercept()).isEqualTo(1);
        assertThat(actor.blood()).isEqualTo(5);
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        t.resolveHandStrikeCombat();

        // [SPI]: +2 stealth and burns 1 extra blood (total 2 blood) on a fresh bleed
        actor.set(Attributes.LOCKED, false);
        youngerBlocker.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), youngerBlocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "101234_3", actor, mSpiSup);
        assertThat(bleed2.stealth()).isEqualTo(2);
        assertThat(actor.blood()).isEqualTo(2); // 6 - 1 [ani] - 1 combat damage - 2 [SPI]
    }

    @Test
    void hagsWrinklesAppliesOnlyToEquipActionsAndUnlocksOnSuccess() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Disciplines.OBFUSCATE, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.THANATOSIS, DisciplineLevel.SUPERIOR);
        CardView equip = t.spawnHandCard(t.alice(), EQUIP_LEATHER_JACKET);
        CardView hw = t.spawnHandCard(t.alice(), "100877");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Not usable during bleed
        t.declareBleed(t.alice(), actor);
        assertThat(t.game().gameActionDefinitions().byId("100877").isUsable(t.game(), actor)).isFalse();
        t.resolveCurrentActionUnblocked();

        // Usable during equip action: [THN] +1 stealth (when stealth is needed) and unlocks on success
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_CAM_VENTRUE, 5);
        bobBlocker.set(Attributes.INTERCEPT, 1);
        t.game().reconcile();
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), EQUIP_LEATHER_JACKET, actor, equip);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), bobBlocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "100877_3", actor, hw);
        assertThat(t.currentAction().stealth()).isEqualTo(2); // 1 base equip + 1
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();
        assertThat(actor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void innocentBystanderRemovesTopCryptCardOnSuccessfulBleed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VENTRUE_ANTI, 5);
        CardView cryptCard = t.spawnCryptCard(t.bob(), VAMP_CAM_BRUJAH);
        CardView ib = t.spawnHandCard(t.alice(), "100987");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.playAction(t.alice(), "100987", actor, ib);
        t.resolveCurrentActionUnblocked();

        assertThat(cryptCard.region()).isEqualTo(Region.REMOVED);
        assertThat(t.bob().crypt()).isEmpty();
    }

    // -------------------------------------------------------------------------
    // Wave 5B: Reactions (15 cards)
    // -------------------------------------------------------------------------

    @Test
    void dreadGazeAndSurpriseInfluenceGrantVotesDuringReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        CardView voter = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        voter.set(Disciplines.PRESENCE, DisciplineLevel.SUPERIOR);
        CardView pol1 = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        CardView pol2 = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        CardView dgInf = t.spawnHandCard(t.bob(), "100586");
        CardView dgSup = t.spawnHandCard(t.bob(), "100586");
        CardView si = t.spawnHandCard(t.bob(), "101909");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, actor, pol1);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref1 = t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        int baseVotes1 = ref1.totalVotesForMinion(voter);

        t.playAction(t.bob(), "100586", voter, dgInf);
        assertThat(ref1.totalVotesForMinion(voter)).isEqualTo(baseVotes1 + 2);
        t.playAction(t.bob(), "101909", voter, si);
        assertThat(ref1.totalVotesForMinion(voter)).isEqualTo(baseVotes1 + 4);
        t.resolveReferendumFor(t.bob(), voter);

        // Superior Dread Gaze in a second referendum: +4 votes
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, actor, pol2);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref2 = t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        int baseVotes2 = ref2.totalVotesForMinion(voter);
        t.playAction(t.bob(), "100586_2", voter, dgSup);
        assertThat(ref2.totalVotesForMinion(voter)).isEqualTo(baseVotes2 + 4);
    }

    @Test
    void earsOfTheHareGrantsInterceptAtProSpiAndSuperiorSpi() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Attributes.STEALTH, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        blocker.set(Disciplines.PROTEAN, DisciplineLevel.INFERIOR);
        blocker.set(Disciplines.SPIRITUS, DisciplineLevel.SUPERIOR);
        CardView ePro = t.spawnHandCard(t.bob(), "100599");
        CardView eSpi = t.spawnHandCard(t.bob(), "100599");
        CardView eSup = t.spawnHandCard(t.bob(), "100599");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed1 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        // [pro]: burns 1 blood for +1 intercept
        t.playAction(t.bob(), "100599", blocker, ePro);
        assertThat(bleed1.intercept()).isEqualTo(1);
        assertThat(blocker.blood()).isEqualTo(4);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // [spi]: +1 intercept (no blood burned)
        actor.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.playAction(t.bob(), "100599_2", blocker, eSpi);
        assertThat(bleed2.intercept()).isEqualTo(1);
        assertThat(blocker.blood()).isEqualTo(4);
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // [SPI]: +2 intercept
        actor.set(Attributes.LOCKED, false);
        ActionView bleed3 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.playAction(t.bob(), "100599_3", blocker, eSup);
        assertThat(bleed3.intercept()).isEqualTo(2);
    }

    @Test
    void legworkRequiresZeroInterceptAndDelaysReplacementUntilUnlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Attributes.STEALTH, 3);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        CardView lw1 = t.spawnHandCard(t.bob(), "101093");
        CardView lw2 = t.spawnHandCard(t.bob(), "101093");
        t.spawnLibraryCard(t.bob(), EQUIP_LEATHER_JACKET);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        t.playAction(t.bob(), "101093", blocker, lw1);
        assertThat(bleed.intercept()).isEqualTo(1);
        assertThat(blocker.blood()).isEqualTo(4);
        assertThat(t.bob().optionalString(Attributes.DELAYED_REPLACEMENTS)).isPresent()
                .get().asString().contains("UNLOCK");

        // Second copy is NOT usable since intercept is now > 0
        assertThat(t.game().gameActionDefinitions().byId("101093").isUsable(t.game(), blocker)).isFalse();
        assertThat(lw2.region()).isEqualTo(Region.HAND);
    }

    @Test
    void sonarDelaysReplacementUntilDiscardAndSuperiorWorksOnUndirected() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        blocker.set(Disciplines.PROTEAN, DisciplineLevel.SUPERIOR);
        CardView equip = t.spawnHandCard(t.alice(), EQUIP_LEATHER_JACKET);
        CardView sonar = t.spawnHandCard(t.bob(), "101824");
        t.spawnLibraryCard(t.bob(), EQUIP_LEATHER_JACKET);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Undirected equip action (base stealth 1)
        t.playAction(t.alice(), EQUIP_LEATHER_JACKET, actor, equip);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        // Inferior [pro] requires directed action
        assertThat(t.game().gameActionDefinitions().byId("101824").isUsable(t.game(), blocker)).isFalse();

        // Superior [PRO] works on undirected actions and delays replacement until DISCARD
        t.playAction(t.bob(), "101824_2", blocker, sonar);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        assertThat(t.bob().optionalString(Attributes.DELAYED_REPLACEMENTS)).isPresent()
                .get().asString().contains("DISCARD");
    }

    @Test
    void eyesOfTheNightAndQuickenSightAttachCombatCarryoverWhenBlocking() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Attributes.STEALTH, 3);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        blocker.set(Disciplines.OBTENEBRATION, DisciplineLevel.SUPERIOR);
        blocker.set(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR);
        blocker.set(Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        CardView eotn = t.spawnHandCard(t.bob(), "100685");
        CardView qs = t.spawnHandCard(t.bob(), "101531");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        t.playAction(t.bob(), "100685_2", blocker, eotn);
        t.playAction(t.bob(), "101531_2", blocker, qs);
        assertThat(bleed.intercept()).isEqualTo(3); // 1 + 2

        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        assertThat(t.findCombatEffect("100685:maneuver_or_press")).isNotNull();
        assertThat(t.findCombatEffect("101531:maneuver")).isNotNull();
    }

    @Test
    void eyesOfTheDeadAndDeadliestSinTriggerDuringDiablerie() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Attributes.STEALTH, 4);
        CardView victim = t.spawnTorporVampire(t.bob(), VAMP_CAM_VENTRUE, 0);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        blocker.set(Disciplines.NECROMANCY, DisciplineLevel.SUPERIOR);
        CardView eotd = t.spawnHandCard(t.bob(), "100684");
        CardView dsin = t.spawnHandCard(t.bob(), "100505");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, actor, null,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, victim));
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);

        // Eyes of the Dead [NEC]: +2 intercept against diablerie targeting Bob's vampire
        t.playAction(t.bob(), "100684_2", blocker, eotd);
        // The Deadliest Sin: +2 intercept and +2 strength carryover
        t.playAction(t.bob(), "100505", blocker, dsin);
        assertThat(t.currentAction().intercept()).isEqualTo(4);

        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        assertThat(t.findCombatEffect("100505:str")).isNotNull();
    }

    @Test
    void emboldenedCouncilorGrantsInterceptOrUnlocksLockedPrimogenToBlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        CardView primogen = t.spawnVampire(t.bob(), VAMP_PRIMOGEN, 5);
        primogen.set(Attributes.LOCKED, true);
        CardView ecUnlock = t.spawnHandCard(t.bob(), "102379");
        CardView ecInt = t.spawnHandCard(t.bob(), "102379");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        actor.set(Attributes.STEALTH, 1);
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        // Locked Primogen unlocks and automatically attempts to block
        t.playAction(t.bob(), "102379_2", primogen, ecUnlock);
        assertThat(primogen.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.currentAction().blockingMinionId()).contains(primogen.id());
        t.ceaseBlock(t.bob());
        t.resolveCurrentActionUnblocked();

        // Separate action: unlocked Primogen plays +1 intercept mode
        actor.set(Attributes.LOCKED, false);
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), primogen);
        t.playAction(t.bob(), "102379", primogen, ecInt);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
    }

    @Test
    void covincraftReducesBleedOrGrantsFourVotes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Attributes.BLEED_AMOUNT, 2);
        CardView kiasyd = t.spawnVampire(t.bob(), VAMP_KIASYD, 5);
        CardView covBleed = t.spawnHandCard(t.bob(), "100437");
        CardView covVotes = t.spawnHandCard(t.bob(), "100437");
        CardView pol = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        t.game().reconcile();

        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());
        t.playAction(t.bob(), "100437", kiasyd, covBleed);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1); // 2 - 1

        // Referendum mode: +4 votes
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, actor, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        int baseVotes = ref.totalVotesForMinion(kiasyd);
        t.playAction(t.bob(), "100437_2", kiasyd, covVotes);
        assertThat(ref.totalVotesForMinion(kiasyd)).isEqualTo(baseVotes + 4);
    }

    @Test
    void folderolReducesBleedAgainstSelfAndOthersAtSuperior() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Attributes.BLEED_AMOUNT, 3);
        CardView bobVamp1 = t.spawnVampire(t.bob(), VAMP_KIASYD, 5);
        bobVamp1.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR);
        CardView bobVamp2 = t.spawnVampire(t.bob(), VAMP_KIASYD, 5);
        bobVamp2.set(Disciplines.MYTHERCERIA, DisciplineLevel.INFERIOR);
        CardView carolVamp = t.spawnVampire(t.carol(), VAMP_KIASYD, 5);
        carolVamp.set(Disciplines.MYTHERCERIA, DisciplineLevel.SUPERIOR);
        CardView fAus = t.spawnHandCard(t.bob(), "100755");
        CardView fMyt = t.spawnHandCard(t.bob(), "100755");
        CardView fSup = t.spawnHandCard(t.carol(), "100755");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor); // targets Bob (prey)
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());

        // [aus] burns 1 blood to reduce bleed against Bob by 1
        t.playAction(t.bob(), "100755", bobVamp1, fAus);
        assertThat(bobVamp1.blood()).isEqualTo(4);
        assertThat(bleed.bleedAmount()).isEqualTo(2);

        // [MYT] Carol (not the target) reduces bleed against Bob by 1
        t.passActionImpulseTo(t.carol());
        t.playAction(t.carol(), "100755_3", carolVamp, fSup);
        assertThat(bleed.bleedAmount()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // [myt] on a fresh bleed reduces bleed against Bob by 1 without burning blood
        actor.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());
        t.playAction(t.bob(), "100755_2", bobVamp2, fMyt);
        assertThat(bobVamp2.blood()).isEqualTo(5);
        assertThat(bleed2.bleedAmount()).isEqualTo(2);
    }

    @Test
    void keepItSimpleReducesBleedByActingStealth() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        actor.set(Attributes.BLEED_AMOUNT, 4);
        actor.set(Attributes.STEALTH, 2);
        CardView defender = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        CardView kis = t.spawnHandCard(t.bob(), "101038");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());

        t.playAction(t.bob(), "101038", defender, kis);
        assertThat(defender.blood()).isEqualTo(4);
        assertThat(bleed.bleedAmount()).isEqualTo(2); // 4 - 2 stealth
    }

    @Test
    void ecstasyReducesBleedAndBurnsActorBloodAtSuperiorWhenZeroed() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 5);
        CardView defender = t.spawnVampire(t.bob(), VAMP_CAM_BRUJAH, 5);
        defender.set(Disciplines.SERPENTIS, DisciplineLevel.SUPERIOR);
        CardView ec = t.spawnHandCard(t.bob(), "100610");
        t.game().reconcile();

        int bobPoolBefore = t.bob().pool();
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor); // bleed 1
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());

        t.playAction(t.bob(), "100610_2", defender, ec);
        t.resolveCurrentActionUnblocked();

        // Bleed resolved for 0 -> Bob loses 0 pool and Alice's vampire burns 1 blood
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);
        assertThat(actor.blood()).isEqualTo(4);
    }

    @Test
    void nestOfEaglesReducesBleedByThreeVsSmallOrAllyAndRejectsBanuHaqimOrFlight() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView smallVamp = t.spawnVampire(t.alice(), VAMP_CAM_BRUJAH, 5); // cap 5
        smallVamp.set(Attributes.BLEED_AMOUNT, 4);
        CardView bigVamp = t.spawnVampire(t.alice(), VAMP_CAM_VENTRUE, 6); // cap 6
        bigVamp.set(Attributes.BLEED_AMOUNT, 4);
        CardView ally = t.spawnAlly(t.alice(), ALLY_ROYALS, 2);
        ally.set(Attributes.BLEED_AMOUNT, 3);
        CardView bhActor = t.spawnVampire(t.alice(), VAMP_BANU_HAQIM, 5);
        CardView defender = t.spawnVampire(t.bob(), VAMP_BANU_HAQIM, 5);
        CardView ne1 = t.spawnHandCard(t.bob(), "101274");
        CardView ne2 = t.spawnHandCard(t.bob(), "101274");
        CardView ne3 = t.spawnHandCard(t.bob(), "101274");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Cap 5 vampire -> -3 bleed
        ActionView b1 = t.declareBleed(t.alice(), smallVamp);
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());
        t.playAction(t.bob(), "101274", defender, ne1);
        assertThat(b1.bleedAmount()).isEqualTo(1); // 4 - 3
        t.resolveCurrentActionUnblocked();

        // Cap 6 vampire -> -1 bleed
        ActionView b2 = t.declareBleed(t.alice(), bigVamp);
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());
        t.playAction(t.bob(), "101274", defender, ne2);
        assertThat(b2.bleedAmount()).isEqualTo(3); // 4 - 1
        t.resolveCurrentActionUnblocked();

        // Ally -> -3 bleed
        ActionView b3 = t.declareBleed(t.alice(), ally);
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());
        t.playAction(t.bob(), "101274", defender, ne3);
        assertThat(b3.bleedAmount()).isEqualTo(0); // 3 - 3
        t.resolveCurrentActionUnblocked();

        // Banu Haqim actor -> NOT usable
        t.declareBleed(t.alice(), bhActor);
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulseTo(t.bob());
        assertThat(t.game().gameActionDefinitions().byId("101274").isUsable(t.game(), defender)).isFalse();
        assertThat(List.of(ne1, ne2, ne3)).allMatch(c -> c.region() == Region.ASH_HEAP);
    }
}
