package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for the Combat Shard 2 audit
 * ({@code CombatCardsCtoE.java}, 71 cards: Call the Lamprey through Eyes of Blades),
 * covering systemic combat engine fixes, representative card defect fixes, and both newly
 * implemented full stubs ({@code Chiram's Hold} and {@code Coordinate Attacks}).
 */
class CombatShard2AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_ABID = "200007";             // Banu Haqim 7 AUS CEL OBF QUI
    private static final String VAMP_ADELAIDE = "200012";         // Malkavian 4
    private static final String VAMP_AIMERY = "200027";           // Ventrue anti 7 AUS DOM FOR ani pot
    private static final String VAMP_ADHIAMBO = "200013";         // Tzimisce 6 ANI VIC pot
    private static final String VAMP_ALEXIS = "200050";           // Ravnos 8 CEL CHI OBF PRO for
    private static final String VAMP_THE_BARON = "200167";        // Samedi 9 FOR NEC OBF THN dom
    private static final String VAMP_ANARCH_APPOLONIUS = "200126"; // Brujah 10 Anarch CEL POT PRE
    private static final String VAMP_BB_ILSE = "200628";          // Blood Brother G2 6 Torrance POT SAN for pro
    private static final String VAMP_BB_KARL = "200755";          // Blood Brother G2 5 Torrance SAN pot
    private static final String VAMP_BB_BARRY = "200170";         // Blood Brother G2 5 different circle
    private static final String IMBUED_BEATRICE = "200181";       // Imbued 3

    // Verified library cards
    private static final String CARD_MAGNUM = "100001";           // .44 Magnum (gun)
    private static final String CARD_BASEBALL_BAT = "100137";     // Baseball Bat (melee weapon)
    private static final String CARD_RAVEN_SPY = "101550";        // Raven Spy (Animal retainer)
    private static final String CARD_TASHA_MORGAN = "101943";     // Tasha Morgan (non-Animal retainer)
    private static final String CARD_BLOOD_OF_COBRA = "100205";   // Blood of the Cobra (0-cost [qui] combat)
    private static final String CARD_DODGE = "100567";            // Dodge (0-cost combat)
    private static final String CARD_IMMORTAL_GRAPPLE = "100959"; // Immortal Grapple (0-cost grapple)
    private static final String CARD_BLOODFORM = "100219";        // Bloodform ([VIC] non-agg immunity)
    private static final String CARD_APPARITION = "100076";       // Apparition ([chi] per-round prevent)
    private static final String CARD_ARMOR_OF_CAINE = "100087";   // Armor of Caine's Fury ([pre] DAMAGE_RESOLUTION prevent)
    private static final String CARD_SKIN_OF_ROCK = "101791";     // Skin of Rock ([for] prevent)
    private static final String CARD_GOVERNING = "100856";        // Govern the Unaligned ([dom] action)
    private static final String CARD_ENCHANT_KINDRED = "100640";  // Enchant Kindred ([pre] action)

    // ==================== STUB 1: CHIRAM'S HOLD (100343) ====================

    @Test
    void chiramsHoldIncreasesBloodCostByOneAndBurnsOnDiscardPhaseCopy() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView act = t.spawnVampire(t.alice(), VAMP_ABID, 5);
        CardView def = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView ashCobra = t.spawnAshHeapCard(t.alice(), CARD_BLOOD_OF_COBRA);
        CardView handCobra1 = t.spawnHandCard(t.alice(), CARD_BLOOD_OF_COBRA);
        CardView handCobra2 = t.spawnHandCard(t.alice(), CARD_BLOOD_OF_COBRA);
        CardView hold = t.spawnHandCard(t.bob(), "100343");
        CardView secondHold = t.spawnHandCard(t.bob(), "100343");

        CombatView cb = t.startCombatAtStep(act, def, CombatStep.BEFORE_RANGE, t.bob());
        t.playCardAction(t.bob(), hold, 0, def, Arg.of(Attributes.TARGET_CARD, ashCobra.id()));

        // Chiram's Hold attached to Alice; held combat card moved to REMOVED and attached to Chiram's Hold
        assertThat(hold.region()).isEqualTo(Region.IN_PLAY);
        assertThat(hold.attachedToId()).contains(t.alice().id());
        assertThat(hold.controllerId()).isEqualTo(t.alice().id());
        assertThat(ashCobra.region()).isEqualTo(Region.REMOVED);
        assertThat(ashCobra.attachedToId()).contains(hold.id());

        // Max 1 Chiram's Hold per Methuselah
        t.passCombatImpulseTo(t.bob());
        assertThat(t.usableActions(secondHold, def)).isEmpty();

        // Blood of the Cobra (printed 0 blood) now costs Alice's vampire +1 blood!
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        int bloodBefore = act.optionalInteger(Attributes.BLOOD, 0);
        t.playCardAction(t.alice(), handCobra1, 0, act);
        assertThat(act.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 1);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        // During Alice's discard phase, Alice discards a copy to burn Chiram's Hold & held card ([LSJ 20021128])
        t.enterDiscardPhase(t.alice());
        t.playAction(t.alice(), "100343:discard_burn", t.alice(), hold,
                Arg.of(Attributes.TARGET_CARD, handCobra2.id()));
        assertThat(handCobra2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(hold.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ashCobra.region()).isEqualTo(Region.ASH_HEAP);
    }

    // ==================== STUB 2: COORDINATE ATTACKS (100423) ====================

    @Test
    void coordinateAttacksQueuesFollowUpCombatForbidsRound1StrikeCardsAndGrantsSuperiorManeuver() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ilse = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 5);
        CardView karl = t.spawnVampire(t.alice(), VAMP_BB_KARL, 5);
        karl.set(Disciplines.SANGUINUS, "SUPERIOR");
        CardView barry = t.spawnVampire(t.alice(), VAMP_BB_BARRY, 5); // different circle
        barry.set(Disciplines.SANGUINUS, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView coord = t.spawnHandCard(t.alice(), "100423");
        CardView oppCobra = t.spawnHandCard(t.bob(), CARD_BLOOD_OF_COBRA);

        // 1. Not usable during PRESS ([RTR 20030519])
        CombatView cb1 = t.startCombatAtStep(ilse, opp, CombatStep.PRESS, t.alice());
        assertThat(t.usableActions(coord, karl)).isEmpty();

        // 2. Not usable when combat is continuing (pressContinues == true)
        cb1.setStep(CombatStep.END_OF_ROUND);
        cb1.setPressContinues(true);
        assertThat(t.usableActions(coord, karl)).isEmpty();

        // 3. Different circle rejected ([LSJ 20020609]); same circle usable when combat is ending
        cb1.setPressContinues(false);
        assertThat(t.usableActions(coord, barry)).isEmpty();
        assertThat(t.usableActions(coord, karl)).isNotEmpty();

        // Play [SAN] Coordinate Attacks: locks Karl and queues Karl vs opp
        t.playCardAction(t.alice(), coord, 1, karl);
        assertThat(karl.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // Pass END_OF_ROUND & END_OF_COMBAT -> follow-up combat starts with Karl acting first!
        t.passCombatStep(); // END_OF_ROUND -> END_OF_COMBAT
        t.passCombatStep(); // END_OF_COMBAT -> closes cb1 and starts queued combat
        CombatView cb2 = t.game().view().currentCombat().orElseThrow();
        assertThat(cb2.actingMinionId()).isEqualTo(karl.id());
        assertThat(cb2.defendingMinionId()).isEqualTo(opp.id());

        // [SAN] grants Karl an optional maneuver in Round 1
        t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(cb2.availableManeuverGrants(karl.id()))
                .anyMatch(m -> "100423:maneuver".equals(m.grant().grantId()));

        // Round 1: opposing minion cannot play strike cards from hand
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        assertThat(t.usableActions(oppCobra, opp)).isEmpty();
    }

    // ==================== SLICE 1 REGRESSIONS ====================

    @Test
    void callTheWildHuntMultiSelectDoesNotCrashAndReplacesDiscardedAnimals() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView adh = t.spawnVampire(t.alice(), VAMP_ADHIAMBO, 5);
        adh.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView raven1 = t.spawnHandCard(t.alice(), CARD_RAVEN_SPY);
        CardView raven2 = t.spawnHandCard(t.alice(), CARD_RAVEN_SPY);
        CardView tasha = t.spawnHandCard(t.alice(), CARD_TASHA_MORGAN); // NOT an animal
        CardView libCard1 = t.spawnLibraryCard(t.alice(), CARD_DODGE);
        CardView libCard2 = t.spawnLibraryCard(t.alice(), CARD_DODGE);
        CardView wildHunt = t.spawnHandCard(t.alice(), "100282");

        CombatView cb = t.startCombatAtStep(adh, opp, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), wildHunt, 1, adh,
                Arg.of(Attributes.TARGET_CARD, raven1.id() + "," + raven2.id()));
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Both Ravens burned to Ash Heap, Tasha untouched, replacement cards drawn, 2 env damage queued!
        assertThat(raven1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(raven2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(tasha.region()).isEqualTo(Region.HAND);
        assertThat(List.of(libCard1.region(), libCard2.region())).contains(Region.HAND);
        assertThat(cb.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp.id());
                    assertThat(p.sourceKind()).isEqualTo(DamageSourceKind.CARD);
                    assertThat(p.initialAmount()).isEqualTo(2);
                });
    }

    @Test
    void cleaveBypassesBloodformNonAggravatedImmunityAndBurnsWeaponAtEndOfAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), IMBUED_BEATRICE, 0);
        actor.set(Attributes.LIFE, 3);
        actor.set(Disciplines.VENGEANCE, "INFERIOR");
        CardView defender = t.spawnVampire(t.bob(), VAMP_ADHIAMBO, 5);
        CardView bat = t.attachInPlayCard(t.alice(), actor, CARD_BASEBALL_BAT);
        CardView cleave = t.spawnHandCard(t.alice(), "100358");
        CardView bloodform = t.spawnHandCard(t.bob(), CARD_BLOODFORM);

        CombatView cb = t.bleedAndBlock(t.alice(), actor, t.bob(), defender);
        t.playCardAction(t.alice(), cleave, 0, actor, Arg.of(Attributes.TARGET_CARD, bat.id()));
        t.passCombatImpulseTo(t.bob());
        t.playCardAction(t.bob(), bloodform, 1, defender); // [VIC] immune to non-aggravated damage
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseWeaponStrike(t.alice(), bat);
        t.chooseStrike(t.bob(), StrikeKind.NONE);

        // Cleave adds +1 (Baseball Bat 2 + 1 = 3) and bypasses Bloodform non-aggravated immunity!
        assertThat(cb.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(defender.id());
                    assertThat(p.initialAmount()).isEqualTo(3);
                    assertThat(p.ignoresNonAggravatedImmunity()).isTrue();
                });
        int defBloodBefore = defender.optionalInteger(Attributes.BLOOD, 0);
        t.passCombatStep();
        assertThat(defender.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(defBloodBefore - 3);
        t.finishCombat();
        // Action ends -> Cleave-enhanced weapon burns to Ash Heap ([LSJ 20060412])
        assertThat(bat.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void cobraFangsSendsToTorporOnNextUnlockAndOnlyWhenDamageInflicted() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView striker = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        striker.set(Disciplines.SERPENTIS, "SUPERIOR");
        CardView victim = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView fangs = t.spawnHandCard(t.alice(), "100370");

        t.startCombatAtStep(striker, victim, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), fangs, 1, striker); // [SER]
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // damage resolved -> Cobra Fangs [SER] sets COBRA_FANGS_TORPOR_PENDING
        t.finishCombat();

        assertThat(victim.region()).isEqualTo(Region.READY);
        assertThat(victim.optionalBoolean(Attributes.COBRA_FANGS_TORPOR_PENDING, false)).isTrue();
        // Next unlock phase for Bob -> victim goes to TORPOR
        t.advanceToNextUnlock(t.bob());
        assertThat(victim.region()).isEqualTo(Region.TORPOR);
        assertThat(victim.optionalBoolean(Attributes.COBRA_FANGS_TORPOR_PENDING, false)).isFalse();
    }

    @Test
    void stealBloodHelpersStealLifeFromImbuedAndIncapacitateAtZeroLife() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vamp = t.spawnVampire(t.alice(), VAMP_ABID, 3);
        vamp.set(Disciplines.OBTENEBRATION, "SUPERIOR");
        CardView imbued = t.spawnVampire(t.bob(), IMBUED_BEATRICE, 0);
        imbued.set(Attributes.LIFE, 1);
        CardView lamprey = t.spawnHandCard(t.alice(), "100281");

        CombatView cb = t.startCombatAtStep(vamp, imbued, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), lamprey, 1, vamp); // [OBT] steal 1 blood or life
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isGreaterThanOrEqualTo(3); // stole 1 life (4 -> 3 after 1 dmg)
        assertThat(imbued.optionalInteger(Attributes.LIFE, 0)).isZero();
        assertThat(imbued.region()).isEqualTo(Region.INCAPACITATED);
    }

    // ==================== SLICE 2 REGRESSIONS ====================

    @Test
    void damTheHeartsRiverBoostsAllIncomingDamageAndSuperiorAddsStrikeSurchargeAndOptionalNone() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView abid = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView dam = t.spawnHandCard(t.alice(), "100489");

        CombatView cb = t.startCombatAtStep(abid, opp, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), dam, 1, abid); // [QUI] +1 incoming damage, +1 blood strike surcharge, optional NONE
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);

        // Bob can optionally choose NONE ([LSJ 20090529])
        assertThat(cb.legalStrikeCandidates(opp.id()))
                .anyMatch(c -> c.kind() == StrikeKind.NONE);

        // If Bob chooses HAND_STRIKE, Bob pays 1 blood surcharge; Alice's 1 hand damage is boosted to 2!
        int bobBloodBefore = opp.optionalInteger(Attributes.BLOOD, 0);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBefore - 1);
        assertThat(cb.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp.id());
                    assertThat(p.initialAmount()).isEqualTo(2); // 1 base + 1 Dam the Heart's River
                });
    }

    @Test
    void deathOfTheDrumOnlyPreventableByFortitudeOrVisceratika() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView singer = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 5);
        singer.set(Disciplines.MELPOMINEE, "INFERIOR");
        CardView def = t.spawnVampire(t.bob(), VAMP_ALEXIS, 5); // has CHI and for
        def.set(Disciplines.PRESENCE, "INFERIOR");
        CardView drum = t.spawnHandCard(t.alice(), "100508");
        CardView apparition = t.spawnHandCard(t.bob(), CARD_APPARITION); // [chi] per-round prevent -> cannot prevent packet
        CardView armorPre = t.spawnHandCard(t.bob(), CARD_ARMOR_OF_CAINE); // [pre] DAMAGE_RESOLUTION prevent -> NOT usable
        CardView skinOfRock = t.spawnHandCard(t.bob(), CARD_SKIN_OF_ROCK); // [for] prevent -> usable!

        CombatView cb = t.startCombatAtStep(singer, def, CombatStep.BEFORE_RANGE, t.alice());
        t.passCombatImpulseTo(t.bob());
        t.playCardAction(t.bob(), apparition, 0, def); // attach [chi] per-round prevention
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        cb.setRange(CombatRange.LONG);
        t.playCardAction(t.alice(), drum, 1, singer); // [mel] 2R only preventable by [for] or [vis]
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.NONE);

        assertThat(cb.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob());
        // [LSJ 20050628]: Apparition ([chi]) gets no grant for the packet, Armor ([pre]) cannot be played, Skin of Rock ([for]) CAN!
        assertThat(cb.availablePreventionGrants(def.id())).isEmpty();
        assertThat(t.usableActions(armorPre, def)).isEmpty();
        assertThat(t.usableActions(skinOfRock, def)).isNotEmpty();
    }

    @Test
    void conquerTheBeastResetsCountersOnCardPlayAndCreepingInfectionGrantsSuperiorBleedBonus() {
        // 1. Conquer the Beast counter reset on card play
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView adh = t1.spawnVampire(t1.alice(), VAMP_ADHIAMBO, 5);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView ctb = t1.spawnHandCard(t1.alice(), "100408");
        CardView dodge = t1.spawnHandCard(t1.bob(), CARD_DODGE);
        CombatView cb1 = t1.startCombatAtStep(adh, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), ctb, 0, adh);
        assertThat(ctb.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
        ctb.set(Attributes.COUNTERS, 1);
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.playCardAction(t1.bob(), dodge, 0, opp); // Playing Dodge resets Conquer the Beast back to 3!
        assertThat(ctb.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // 2. Creeping Infection [THN] grants +1 bleed against attached minion's controller
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView baron = t2.spawnVampire(t2.alice(), VAMP_THE_BARON, 6);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView ci = t2.spawnHandCard(t2.alice(), "100443");
        t2.startCombatAtStep(baron, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), ci, 1, baron); // [THN]
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.finishCombat();
        assertThat(ci.attachedToId()).contains(opp2.id());
        assertThat(ci.optionalId(Attributes.CREEPING_INFECTION_BLEED_ACTOR)).contains(baron.id());

        t2.enterMinionPhase(t2.alice());
        int bobPoolBefore = t2.bob().pool();
        t2.declareBleed(t2.alice(), baron);
        t2.resolveCurrentActionUnblocked();
        assertThat(t2.bob().pool()).isEqualTo(bobPoolBefore - 3); // 1 base + 1 Baron innate + 1 Creeping Infection [THN]
    }

    @Test
    void disarmIgnoresEnvironmentalDamageAndDisengageCancelsGrappleWithNoCostPaid() {
        // 1. Disengage (100554) cancels opposing grapple with NO cost paid
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView app = t1.spawnVampire(t1.alice(), VAMP_ANARCH_APPOLONIUS, 6);
        CardView abid = t1.spawnVampire(t1.bob(), VAMP_ABID, 6);
        CardView grapple = t1.spawnHandCard(t1.alice(), CARD_IMMORTAL_GRAPPLE);
        CardView disengage = t1.spawnHandCard(t1.bob(), "100554");
        t1.startCombatAtStep(app, abid, CombatStep.BEFORE_STRIKES, t1.alice());
        int appBloodBefore = app.optionalInteger(Attributes.BLOOD, 0);
        t1.chooseAction(t1.alice(), t1.game().cards().byId(CARD_IMMORTAL_GRAPPLE).gameActionIds().get(0), app, grapple);
        t1.playCardAction(t1.bob(), disengage, 1, abid); // cancel grapple (cost NOT paid for grapple)
        assertThat(app.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(appBloodBefore);

        // 2. Disarm (100549) ignores environmental damage ([LSJ 20010812])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView app2 = t2.spawnVampire(t2.alice(), VAMP_ANARCH_APPOLONIUS, 6);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView disarm = t2.spawnHandCard(t2.alice(), "100549");
        CombatView cb2 = t2.startCombatAtStep(app2, opp2, CombatStep.DAMAGE_RESOLUTION, t2.alice());
        // Only environmental damage dealt to opp2 -> opposingStrikeDamageThisRound is 0 -> Disarm NOT usable
        cb2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb2.nextDamageSequence())
                .targetMinionId(opp2.id())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(app2.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .build());
        t2.passCombatStep();
        t2.advanceCombatTo(CombatStep.END_OF_ROUND);
        assertThat(t2.usableActions(disarm, app2)).isEmpty();
    }

    // ==================== SLICE 3 REGRESSIONS ====================

    @Test
    void dragonsBreathRoundsAddsSeparateAggravatedPacketTriggersRotschreckAndBurnsGun() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_ABID, 5);
        CardView bob = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView magnum = t.attachInPlayCard(t.alice(), alice, CARD_MAGNUM);
        CardView dbr = t.spawnHandCard(t.alice(), "100580");

        CombatView cb = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        // Not usable before gun strike is declared ([RTR 19990105])
        assertThat(t.usableActions(dbr, alice)).isEmpty();
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Combat pauses in RESOLVE_STRIKES because Alice holds Dragon's Breath Rounds
        assertThat(cb.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        t.playCardAction(t.alice(), dbr, 0, alice);
        // [LSJ 20001127-2]: Strike is now attempting aggravated damage -> Bob is Rötschreck-eligible
        assertThat(cb.isStrikeAttemptingAggravatedDamage(alice.id())).isTrue();

        t.passCombatStep(); // RESOLVE_STRIKES -> DAMAGE_RESOLUTION
        // [LSJ 20030419-2]: Base .44 Magnum damage stays NORMAL (2), plus separate +2 AGGRAVATED packet!
        assertThat(cb.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(bob.id());
                    assertThat(p.damageType()).isEqualTo(DamageType.NORMAL);
                    assertThat(p.initialAmount()).isEqualTo(2);
                })
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(bob.id());
                    assertThat(p.damageType()).isEqualTo(DamageType.AGGRAVATED);
                    assertThat(p.initialAmount()).isEqualTo(2);
                });
        // Gun burned after resolution
        assertThat(magnum.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void evilEyePaysBloodCostAndWorksWhenAwakenedAndDenialProhibitsActionThisTurn() {
        // 1. Evil Eye [MAL] (100668) pays 1 blood and works on a locked awakened vampire ([LSJ 20021011])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor = t1.spawnVampire(t1.alice(), VAMP_AIMERY, 5);
        CardView reactor = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        reactor.set(Disciplines.MALEFICIA, "SUPERIOR");
        reactor.set(Attributes.LOCKED, true);
        CardView evilEye = t1.spawnHandCard(t1.bob(), "100668");
        CardView govern = t1.spawnHandCard(t1.alice(), CARD_GOVERNING);

        t1.enterMinionPhase(t1.alice());
        t1.chooseAction(t1.alice(), t1.game().cards().byId(CARD_GOVERNING).gameActionIds().get(0), actor, govern);
        assertThat(t1.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        // Locked & not awake -> Evil Eye [MAL] not usable
        assertThat(t1.usableActions(evilEye, reactor)).isEmpty();
        // Once awakened -> Evil Eye [MAL] is usable despite being locked ([LSJ 20021011]) and pays 1 blood
        reactor.set(Attributes.STANDALONE_AWAKE_MINION, true);
        int reactorBloodBefore = reactor.optionalInteger(Attributes.BLOOD, 0);
        t1.playCardAction(t1.bob(), evilEye, 1, reactor); // [MAL] cancel action card (costs 1 blood)
        assertThat(reactor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(reactorBloodBefore - 1);
        assertThat(govern.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Denial of Aphrodite's Favor [dom][for] (100523) cancels [pre] Action and adds it to PROHIBITED_ACTIONS_THIS_TURN
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView younger = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 5); // cap 4
        younger.set(Disciplines.PRESENCE, "INFERIOR");
        CardView elder = t2.spawnVampire(t2.bob(), VAMP_AIMERY, 5); // cap 7, DOM FOR
        CardView enchant1 = t2.spawnHandCard(t2.alice(), CARD_ENCHANT_KINDRED);
        CardView enchant2 = t2.spawnHandCard(t2.alice(), CARD_ENCHANT_KINDRED);
        CardView denial = t2.spawnHandCard(t2.bob(), "100523");

        t2.enterMinionPhase(t2.alice());
        t2.chooseAction(t2.alice(), t2.game().cards().byId(CARD_ENCHANT_KINDRED).gameActionIds().get(0), younger, enchant1);
        t2.playCardAction(t2.bob(), denial, 0, elder); // [dom][for] cancel [pre] action + prohibit this turn
        assertThat(younger.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN).orElse(""))
                .contains(CARD_ENCHANT_KINDRED);
        assertThat(t2.usableActions(enchant2, younger)).isEmpty();
    }

    @Test
    void eyeOfUnforgivingHeavenGrantsTwoPoolOnBurnAndEyesOfBladesNegatesStrikesAndRetainers() {
        // 1. Eye of Unforgiving Heaven (100679) grants controller +2 pool when striker burns during strike resolution
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView striker = t1.spawnVampire(t1.alice(), VAMP_ABID, 0); // 0 blood -> 2 agg burns striker!
        striker.set(Disciplines.VALEREN, "INFERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView eye = t1.spawnHandCard(t1.alice(), "100679");
        int alicePoolBefore = t1.alice().pool();

        t1.startCombatAtStep(striker, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), eye, 0, striker);
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatStep(); // damage resolves -> striker burned -> Alice gains 2 pool!
        assertThat(t1.alice().pool()).isEqualTo(alicePoolBefore + 2);

        // 2. Eyes of Blades [AUS][CEL] (100681) allows NONE (no deadlock) and negates opposing strike & retainer damage
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView abid = t2.spawnVampire(t2.alice(), VAMP_ABID, 5); // AUS CEL
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView oppRaven = t2.attachInPlayCard(t2.bob(), opp2, CARD_RAVEN_SPY);
        oppRaven.set(Attributes.LIFE, 1);
        CardView eob = t2.spawnHandCard(t2.alice(), "100681");

        CombatView cb2 = t2.startCombatAtStep(abid, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), eob, 1, abid); // [AUS][CEL]
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Alice has legal NONE strike; Bob still has legal HAND_STRIKE (not deadlocked!)
        assertThat(cb2.legalStrikeCandidates(abid.id())).anyMatch(c -> c.kind() == StrikeKind.NONE);
        assertThat(cb2.legalStrikeCandidates(opp2.id())).anyMatch(c -> c.kind() == StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.alice(), StrikeKind.NONE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        // Both Bob's hand strike AND Bob's Raven Spy retainer damage have no effect on Alice!
        assertThat(cb2.pendingDamagePackets().stream()
                .filter(p -> abid.id().equals(p.targetMinionId()))
                .toList()).isEmpty();
        assertThat(abid.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }
}
