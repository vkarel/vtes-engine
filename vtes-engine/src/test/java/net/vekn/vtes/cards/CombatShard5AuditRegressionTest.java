package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for the Combat Shard 5 audit
 * ({@code CombatCardsS.java}, 56 cards: Sacrament of Carnage through Sympathetic Agony),
 * covering systemic combat prevention lifecycle fixes, cancel-safe limits, and all major
 * card remediations across Slices 1–3.
 */
class CombatShard5AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_ABID = "200007";       // Banu Haqim 7 AUS CEL OBF QUI
    private static final String VAMP_ADELAIDE = "200012";   // Malkavian 4
    private static final String VAMP_ADHIAMBO = "200013";   // Tzimisce 6 ANI VIC pot
    private static final String VAMP_ALEXIS = "200050";     // Ravnos 8 CEL CHI OBF PRO for
    private static final String VAMP_THE_BARON = "200167";  // Samedi 9 FOR NEC OBF THN dom
    private static final String VAMP_BB_ILSE = "200628";    // Blood Brother G2 6 Torrance POT SAN for pro
    private static final String IMBUED_MAR_JUD = "200397";  // Earl "Shaka74" Deams (Imbued)

    // Verified library cards
    private static final String CARD_MAGNUM = "100001";           // .44 Magnum (ranged gun, 2R)
    private static final String CARD_BASEBALL_BAT = "100137";     // Baseball Bat (melee weapon)
    private static final String CARD_FLAK_JACKET = "100739";      // Flak Jacket (equipment prevention)
    private static final String CARD_IMMORTAL_GRAPPLE = "100959"; // Immortal Grapple
    private static final String CARD_TELEPATHIC_TRACK = "101950"; // Telepathic Tracking ([AUS])
    private static final String CARD_ORUN = "101331";             // Orun (Laibon attachment)
    private static final String CARD_RAVEN_SPY = "101550";        // Raven Spy (Animal retainer)
    private static final String CARD_ACROBATICS = "100020";       // Acrobatics ([CEL] dodge + add strike)
    private static final String CARD_DODGE = "100567";            // Dodge

    // ==================== SLICE 1 REGRESSIONS ====================

    @Test
    void saveFaceUsableFromTorporWithChoiceAndDeferredCappedBloodGain() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView olderTorpor = t.spawnVampire(t.alice(), VAMP_ALEXIS, 5); // Ravnos 8
        olderTorpor.moveTo(Region.TORPOR);
        t.game().reconcile();
        CardView younger = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 2); // capacity 4
        younger.set(Card.CLAN, "Ravnos");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 5);
        CardView saveFace = t.spawnHandCard(t.alice(), "101684"); // Save Face

        CombatView cb = t.startCombatAtStep(younger, opp, CombatStep.PRESS, t.alice());
        assertThat(t.usableActions(saveFace, olderTorpor)).isNotEmpty();
        t.playCardAction(t.alice(), saveFace, 0, olderTorpor, Arg.of(Attributes.TARGET_MINION, younger.id()));

        // Blood gain is deferred until after combat ends
        assertThat(younger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        // Satisfy mandatory press and finish combat
        t.passCombatImpulseTo(t.alice());
        var press = cb.availablePressGrants(younger.id()).get(0);
        cb.declarePress(t.alice().id(), press.sourceId(), press.grant().grantId(), PressDirection.CONTINUE);
        // End combat cleanly
        cb.setPressContinues(false);
        t.finishCombat();
        assertThat(younger.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
    }

    @Test
    void scattershotReducesTwoDamageGunToZeroAtLongRangeAndWorksAtResolveStrikes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView shooter = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        CardView target = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView magnum = t.attachInPlayCard(t.alice(), shooter, CARD_MAGNUM); // 2R gun
        CardView scattershot = t.spawnHandCard(t.alice(), "101689"); // Scattershot (.ammo())

        assertThat(scattershot.card().isAmmo()).isTrue();
        CombatView cb = t.startCombatAtStep(shooter, target, CombatStep.CHOOSE_STRIKES, t.alice());
        cb.setRange(CombatRange.LONG);
        // Not usable in CHOOSE_STRIKES ([RTR 19990105])
        assertThat(t.usableActions(scattershot, shooter)).isEmpty();

        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(cb.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        t.playCardAction(t.alice(), scattershot, 0, shooter);
        t.passCombatStep(); // resolves strikes -> 2 - 2 = 0 damage packet removed!

        assertThat(target.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
    }

    @Test
    void scorpionsTouchDefersStrengthPenaltyAfterSimultaneousStrikesAndBurnsImbuedLife() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView qui = t.spawnVampire(t.alice(), VAMP_ABID, 6); // QUI
        CardView imbued = t.spawnVampire(t.bob(), IMBUED_MAR_JUD, 0);
        imbued.set(Attributes.LIFE, 3);
        CardView st = t.spawnHandCard(t.alice(), "101694"); // Scorpion's Touch

        t.startCombatAtStep(qui, imbued, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), st, 1, qui, Arg.of(Attributes.TARGET_CARD, "")); // [QUI] hand strike
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE); // simultaneous normal strike!
        t.passCombatStep(); // DAMAGE_RESOLUTION
        t.finishCombat();

        // Imbued's simultaneous normal-speed strike dealt full 1 damage to qui (1 blood lost -> 5 - 1 cost = 4)
        // and Scorpion's Touch attached afterward!
        assertThat(qui.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(st.region()).isEqualTo(Region.IN_PLAY);
        assertThat(st.attachedToId()).contains(imbued.id());

        // [QUI] unlock phase burn reduces Imbued life to 0 -> INCAPACITATED
        imbued.set(Attributes.LIFE, 1);
        t.enterUnlockPhase(t.bob());
        t.playAction(t.bob(), "101694:unlock_burn_blood", imbued, st);
        assertThat(imbued.optionalInteger(Attributes.LIFE, 0)).isZero();
        assertThat(imbued.region()).isEqualTo(Region.INCAPACITATED);
    }

    @Test
    void sculptTheFleshDoesNotAttachWhenDodgedAndInfTriggersRotschreck() {
        // 1. [PRO] does NOT attach when dodged
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView pro = t1.spawnVampire(t1.alice(), VAMP_ADHIAMBO, 6); // Tzimisce
        pro.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView stf = t1.spawnHandCard(t1.alice(), "102260"); // Sculpt the Flesh
        CardView dodge = t1.spawnHandCard(t1.bob(), CARD_DODGE);

        t1.startCombatAtStep(pro, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), stf, 1, pro); // [PRO]
        t1.passCombatImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), dodge, 0, opp);
        t1.finishCombat();
        assertThat(stf.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(stf.attachedToId()).isEmpty();

        // 2. [pro] aggravated hand strike is detected by isRotschreckTargetEligible
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView pro2 = t2.spawnVampire(t2.alice(), VAMP_ADHIAMBO, 6); // Tzimisce
        pro2.set(Disciplines.PROTEAN, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView stf2 = t2.spawnHandCard(t2.alice(), "102260");
        CombatView cb2 = t2.startCombatAtStep(pro2, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), stf2, 0, pro2); // [pro] aggravated hand strike
        assertThat(cb2.isRotschreckTargetEligible(opp2.id())).isTrue();
    }

    @Test
    void serpentsNumbingKissDefersLockAttachHonorsDodgeAndCancelsOnContinue() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ser = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 6);
        ser.set(Disciplines.PRESENCE, "SUPERIOR");
        ser.set(Disciplines.SERPENTIS, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6); // AUS
        CardView snk = t.spawnHandCard(t.alice(), "101727");
        CardView tt = t.spawnHandCard(t.bob(), CARD_TELEPATHIC_TRACK);

        CombatView cb = t.startCombatAtStep(ser, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), snk, 1, ser); // [PRE][SER] S:CE + deferred burn/lock/attach
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // At END_OF_COMBAT: blood NOT burned yet, opponent NOT locked yet, card NOT attached yet!
        assertThat(cb.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(ser.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(opp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(snk.attachedToId()).isEmpty();

        // Continuing combat via Telepathic Tracking cancels the after-combat effect ([RTR 20020501])
        t.passCombatImpulseTo(t.bob());
        t.playCardAction(t.bob(), tt, 1, opp);
        assertThat(cb.round()).isEqualTo(2);
        assertThat(cb.optionalString(Attributes.SERPENTS_NUMBING_KISS_PENDING).orElse("")).isBlank();
    }

    @Test
    void shadowOfTheWolfOnlyBoostsAdditionalStrikeAndShapeMasteryProhibitsReplay() {
        // 1. [LSJ 19970331]: Shadow of the Wolf +1 strength applies ONLY on strikePass > 0
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView pro = t1.spawnVampire(t1.alice(), VAMP_ALEXIS, 6); // PRO
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView sotw = t1.spawnHandCard(t1.alice(), "101741");

        CombatView cb1 = t1.startCombatAtStep(pro, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), sotw, 0, pro); // [pro]
        assertThat(cb1.effectiveStrength(pro.id())).isEqualTo(1); // strikePass == 0 -> NO +1!
        cb1.set(Attributes.STRIKE_PASS, 1);
        assertThat(cb1.effectiveStrength(pro.id())).isEqualTo(2); // strikePass == 1 -> +1!

        // 2. Shape Mastery [pro] cancels opponent's [obt]/[pro]/[vic] combat card and prohibits replay this action
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView pro2 = t2.spawnVampire(t2.alice(), VAMP_ALEXIS, 6); // PRO
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ABID, 6);
        opp2.set(Disciplines.PROTEAN, "INFERIOR");
        CardView sm = t2.spawnHandCard(t2.alice(), "101754"); // Shape Mastery
        CardView earthMeld1 = t2.spawnHandCard(t2.bob(), "100601"); // Earth Meld ([pro] combat card)
        CardView earthMeld2 = t2.spawnHandCard(t2.bob(), "100601");

        CombatView cb2 = t2.startCombatAtStep(opp2, pro2, CombatStep.CHOOSE_STRIKES, t2.bob());
        t2.chooseAction(t2.bob(), earthMeld1.card().gameActions(t2.game()).findFirst().orElseThrow().id(), opp2, earthMeld1);
        // Cancel window opens for Alice -> play Shape Mastery [pro]
        t2.playCardAction(t2.alice(), sm, 0, pro2);
        t2.passCancelWindow();

        assertThat(cb2.isCombatCardProhibitedForAction(opp2.id(), "100601")).isTrue();
        assertThat(t2.usableActions(earthMeld2, opp2)).isEmpty();
    }

    // ==================== SLICE 2 REGRESSIONS ====================

    @Test
    void sharedStrengthDoesNotDowngradeSuperiorAndShotgunRitualSupportsDualPlay() {
        // 1. Shared Strength [for] does NOT downgrade a vampire who already has [FOR]
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView helper = t1.spawnVampire(t1.alice(), VAMP_THE_BARON, 6); // FOR
        CardView combatant = t1.spawnVampire(t1.alice(), VAMP_THE_BARON, 6); // already FOR
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView ss = t1.spawnHandCard(t1.alice(), "101756");

        t1.startCombatAtStep(combatant, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), ss, 0, helper, Arg.of(Attributes.TARGET_CARD, combatant.id()));
        assertThat(combatant.enumValue(Disciplines.FORTITUDE, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);
        t1.resolveHandStrikeCombat();
        assertThat(combatant.enumValue(Disciplines.FORTITUDE, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // 2. Dual Shotgun Ritual does not clobber first player's round-1 Blood Sorcery allowance
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView tha1 = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 6);
        tha1.set(Disciplines.THAUMATURGY, "SUPERIOR");
        CardView tha2 = t2.spawnVampire(t2.bob(), VAMP_ABID, 6);
        tha2.set(Disciplines.THAUMATURGY, "SUPERIOR");
        CardView sr1 = t2.spawnHandCard(t2.alice(), "101770");
        CardView sr2 = t2.spawnHandCard(t2.bob(), "101770");

        t2.startCombatAtStep(tha1, tha2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), sr1, 0, tha1);
        t2.passCombatImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), sr2, 0, tha2);
        assertThat(StandardGameActions.allowsFirstRoundBloodSorceryStrike(t2.game(), tha1)).isTrue();
        assertThat(StandardGameActions.allowsFirstRoundBloodSorceryStrike(t2.game(), tha2)).isTrue();
    }

    @Test
    void shoulderDropOnlyUsableAfterHandStrikeDamageAndTransitionsToDamageResolution() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView pot = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 6); // POT
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView sd = t.spawnHandCard(t.alice(), "101771"); // Shoulder Drop

        CombatView cb = t.startCombatAtStep(pot, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // DAMAGE_RESOLUTION -> opp takes 1 hand dmg -> GAIN_ADDITIONAL_STRIKE

        assertThat(cb.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
        assertThat(cb.hasInflictedHandDamageThisPass(pot.id())).isTrue();
        t.playCardAction(t.alice(), sd, 0, pot);
        // Must enter DAMAGE_RESOLUTION for the +1 Shoulder Drop damage packet!
        assertThat(cb.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep(); // applies +1 dmg -> back to GAIN_ADDITIONAL_STRIKE
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // 6 - 1 hand - 1 Shoulder Drop = 4
        assertThat(cb.step()).isEqualTo(CombatStep.GAIN_ADDITIONAL_STRIKE);
    }

    @Test
    void skinOfSteelPreventsAllStrikeDamageAndSkinTrapAllowsNoneWithoutSoftLock() {
        // 1. Skin of Steel [for] prevents ALL opposing minion strike damage (e.g., 5 damage!)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView fort = t1.spawnVampire(t1.alice(), VAMP_THE_BARON, 6); // FOR
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_BB_ILSE, 6);
        CardView sos = t1.spawnHandCard(t1.alice(), "101792"); // Skin of Steel

        CombatView cb1 = t1.startCombatAtStep(fort, opp, CombatStep.DAMAGE_RESOLUTION, t1.alice());
        cb1.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb1.nextDamageSequence())
                .targetMinionId(fort.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(5)
                .build());
        t1.playCardAction(t1.alice(), sos, 0, fort); // [for] prevent all from opposing strike
        var sosGrant = cb1.availablePreventionGrants(fort.id()).get(0);
        t1.preventDamage(t1.alice(), sosGrant.targetPacketIds().get(0), sosGrant.sourceId(), sosGrant.spec().grantId(), 5);
        assertThat(fort.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // 6 - 1 blood cost; all 5 damage prevented
        // [for] STRIKE effect expires after DAMAGE_RESOLUTION completes!
        assertThat(cb1.attachedEffects()).noneMatch(e -> "101792".equals(e.optionalCardId().orElse(null)));

        // 2. Skin Trap [VIC] prompts opponent; declining forbids strikes but STILL allows StrikeKind.NONE
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vic = t2.spawnVampire(t2.alice(), VAMP_ADHIAMBO, 6); // VIC
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView st = t2.spawnHandCard(t2.alice(), "101795"); // Skin Trap

        CombatView cb2 = t2.startCombatAtStep(vic, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), st, 1, vic); // [VIC] opens burn-choice prompt for Bob
        t2.provideArg(t2.bob(), Attributes.OPTION, "DECLINE");
        assertThat(opp2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // did not burn blood
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(cb2.legalStrikeCandidates(opp2.id()))
                .extracting(c -> c.kind())
                .containsExactly(StrikeKind.NONE);
    }

    @Test
    void soakEnforcesOncePerRoundAndSplitsAcrossMultiplePackets() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView fort = t.spawnVampire(t.alice(), VAMP_THE_BARON, 6); // FOR
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView soak1 = t.spawnHandCard(t.alice(), "101817");
        CardView soak2 = t.spawnHandCard(t.alice(), "101817");

        CombatView cb = t.startCombatAtStep(fort, opp, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int p1 = cb.nextDamageSequence();
        int p2 = cb.nextDamageSequence();
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(p1).targetMinionId(fort.id()).sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id()).damageType(DamageType.NORMAL).initialAmount(1).build());
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(p2).targetMinionId(fort.id()).sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(opp.id()).damageType(DamageType.NORMAL).initialAmount(1).build());

        t.playCardAction(t.alice(), soak1, 0, fort); // [for] prevent 2
        // Second Soak is NOT usable in the same round!
        assertThat(t.usableActions(soak2, fort)).isEmpty();

        // Split Soak's 2 points across both simultaneous packets!
        UUID soakEffId = t.findCombatEffectByCard(fort, "101817").id();
        t.preventDamage(t.alice(), p1, soakEffId, "prevent", 1);
        t.passCombatImpulseTo(t.alice());
        t.preventDamage(t.alice(), p2, soakEffId, "prevent", 1);
        assertThat(fort.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
    }

    @Test
    void soulBurnHonorsDodgeAndSoulgrinderSplitsSingleDisciplineModes() {
        // 1. [LSJ 20040928]: Dodging Soul Burn does NOT suppress opposing weapons
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView tha = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 6);
        tha.set(Disciplines.THAUMATURGY, "SUPERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ABID, 6);
        CardView sb = t1.spawnHandCard(t1.alice(), "101829");
        CardView dodge = t1.spawnHandCard(t1.bob(), CARD_DODGE);

        CombatView cb1 = t1.startCombatAtStep(tha, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), sb, 1, tha); // [THA]
        t1.passCombatImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), dodge, 0, opp);
        assertThat(cb1.isWeaponDamageSuppressedThisRound(opp.id())).isFalse();

        // 2. [LSJ 20011204-3]: Soulgrinder defines 4 single-discipline modes with exact requiredDisciplines
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        Card soulgrinder = t2.game().cards().byId("102340");
        List<List<String>> modeDiscs = soulgrinder.gameActions(t2.game())
                .map(d -> d.requiredDisciplines())
                .toList();
        assertThat(modeDiscs).hasSize(4);
        assertThat(modeDiscs).allSatisfy(d -> assertThat(d).hasSize(1));
    }

    // ==================== SLICE 3 REGRESSIONS ====================

    @Test
    void spiritualGuidancePlaysFromAshHeapAndRemovesCardFromGame() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gio = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 6);
        gio.set(Card.CLAN, "Giovanni");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView ashDodge = t.spawnHandCard(t.alice(), CARD_DODGE);
        ashDodge.moveTo(Region.ASH_HEAP);
        t.alice().reconcile();
        CardView sg = t.spawnHandCard(t.alice(), "101851"); // Spiritual Guidance

        CombatView cb = t.startCombatAtStep(gio, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), sg, 0, gio, Arg.of(Attributes.TARGET_CARD, ashDodge.id()));
        assertThat(cb.declaredStrike(gio.id())).map(d -> d.kind()).contains(StrikeKind.DODGE);
        assertThat(ashDodge.region()).isEqualTo(Region.REMOVED);
    }

    @Test
    void strikeAtTheTrueFleshAllowsEquipmentPreventionButBlocksFortitude() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView defender = t.spawnVampire(t.alice(), VAMP_THE_BARON, 6); // FOR (active player)
        CardView flakJacket = t.attachInPlayCard(t.alice(), defender, CARD_FLAK_JACKET); // equipment prevention
        CardView skinOfRock = t.spawnHandCard(t.alice(), "101791"); // Skin of Rock ([for])
        CardView meleeStriker = t.spawnVampire(t.bob(), VAMP_ABID, 6); // QUI
        CardView bat = t.attachInPlayCard(t.bob(), meleeStriker, CARD_BASEBALL_BAT);
        CardView sattf = t.spawnHandCard(t.bob(), "101885"); // Strike at the True Flesh

        CombatView cb = t.startCombatAtStep(defender, meleeStriker, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseWeaponStrike(t.bob(), bat);
        assertThat(cb.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        t.passCombatImpulseTo(t.bob());
        t.playCardAction(t.bob(), sattf, 0, meleeStriker); // [none]
        t.passCombatStep(); // -> DAMAGE_RESOLUTION

        assertThat(cb.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(cb.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(defender.id());
                    assertThat(p.onlyEquipmentOrStrikePreventable()).isTrue();
                });
        // Alice CANNOT play Skin of Rock (Fortitude), but CAN use Flak Jacket (Equipment)!
        t.passCombatImpulseTo(t.alice());
        assertThat(t.usableActions(skinOfRock, defender)).isEmpty();
        var flakGrant = cb.availablePreventionGrants(defender.id()).stream()
                .filter(g -> g.spec().grantId().equals(CARD_FLAK_JACKET + ":prevent"))
                .findFirst().orElseThrow();
        cb.preventDamage(t.alice().id(), flakGrant.sourceId(), flakGrant.spec().grantId(),
                flakGrant.targetPacketIds().getFirst(), 1);
        assertThat(cb.pendingDamagePackets().stream()
                .filter(p -> p.targetMinionId().equals(defender.id()))
                .mapToInt(DamagePacket::remaining).sum()).isEqualTo(1); // Baseball Bat 2 - 1 prevented = 1
    }

    @Test
    void stuntCycleAllowsOpposingCelerityBurnOneBloodToPreventAll() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView pot = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 6); // POT
        CardView cel = t.spawnVampire(t.bob(), VAMP_ABID, 6); // CEL
        CardView sc = t.spawnHandCard(t.alice(), "101888"); // Stunt Cycle

        CombatView cb = t.startCombatAtStep(pot, cel, CombatStep.CHOOSE_STRIKES, t.alice());
        cb.setRange(CombatRange.LONG);
        t.playCardAction(t.alice(), sc, 0, pot); // [pot] 3R MINION damage
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.NONE);

        assertThat(cb.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatImpulseTo(t.bob());
        var celGrants = cb.availablePreventionGrants(cel.id());
        assertThat(celGrants).isNotEmpty();
        var grant = celGrants.get(0);
        t.preventDamage(t.bob(), grant.targetPacketIds().get(0), grant.sourceId(), grant.spec().grantId(), 3);
        // Bob burned 1 blood to prevent all 3 damage -> 6 - 1 = 5 blood!
        assertThat(cel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void stutterStepSuperiorGenuinelyDodgesFirstStrikeBlocksAcrobaticsAndRejectsImmortalGrapple() {
        // 1. [ANK 20180913-1]: Stutter-Step [CEL] dodges opposing First Strike AND lands hand strike,
        //    and [LSJ 20011214-5] forbids Acrobatics [CEL]
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView cel = t1.spawnVampire(t1.alice(), VAMP_ABID, 6); // CEL
        CardView fsOpp = t1.spawnVampire(t1.bob(), VAMP_ALEXIS, 6); // CEL CHI OBF
        CardView ss = t1.spawnHandCard(t1.alice(), "101889"); // Stutter-Step
        CardView shadowFeint = t1.spawnHandCard(t1.bob(), "101738"); // [cel][obf] First Strike
        CardView acro = t1.spawnHandCard(t1.alice(), CARD_ACROBATICS);

        CombatView cb1 = t1.startCombatAtStep(cel, fsOpp, CombatStep.BEFORE_RANGE, t1.bob());
        t1.playCardAction(t1.bob(), shadowFeint, 0, fsOpp); // Bob has First Strike!
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.playCardAction(t1.alice(), ss, 1, cel); // [CEL] dodge + hand strike
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatStep(); // DAMAGE_RESOLUTION (Bob's First Strike dodged, Alice's hand strike hits Bob!)
        assertThat(cel.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6); // Dodged Bob's First Strike!
        assertThat(fsOpp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // 6 - 1 cost - 1 hand strike = 4
        assertThat(cb1.isAdditionalStrikesForbidden(cel.id())).isTrue();
        assertThat(t1.usableActions(acro, cel)).isEmpty();

        // 2. [LSJ 20010919]: Stutter-Step [CEL] is NOT usable under Immortal Grapple (dodge illegal)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView cel2 = t2.spawnVampire(t2.alice(), VAMP_ABID, 6);
        CardView pot2 = t2.spawnVampire(t2.bob(), VAMP_BB_ILSE, 6);
        CardView ig = t2.spawnHandCard(t2.bob(), CARD_IMMORTAL_GRAPPLE);
        CardView ss2 = t2.spawnHandCard(t2.alice(), "101889");
        t2.startCombatAtStep(cel2, pot2, CombatStep.BEFORE_STRIKES, t2.bob());
        t2.playCardAction(t2.bob(), ig, 0, pot2); // Immortal Grapple: only hand strikes
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(t2.usableActions(ss2, cel2)).isEmpty();
    }

    @Test
    void summonSpiritBeastWorksInCombatSupportsZeroAndBurnsAfterMinionPhase() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView spi = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 6);
        spi.set(Disciplines.SPIRITUS, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView raven = t.spawnHandCard(t.alice(), CARD_RAVEN_SPY);
        raven.moveTo(Region.ASH_HEAP);
        t.alice().reconcile();
        CardView ssb = t.spawnHandCard(t.alice(), "101899");

        t.enterMinionPhase(t.alice());
        t.startCombatAtStep(spi, opp, CombatStep.BEFORE_RANGE, t.alice());
        // Mode index 3 = [spi] Combat
        t.playCardAction(t.alice(), ssb, 3, spi, Arg.of(Attributes.TARGET_CARD, raven.id().toString()));
        assertThat(raven.region()).isEqualTo(Region.IN_PLAY);
        assertThat(raven.attachedToId()).contains(spi.id());
        assertThat(raven.optionalString(Attributes.SUMMON_SPIRIT_BEAST_EXPIRY)).contains("CURRENT");

        // End minion phase -> raven burns to ash heap!
        t.resolveHandStrikeCombat();
        t.pushAndHandle(Events.switchPhase(Phase.INFLUENCE));
        assertThat(raven.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void superiorMettleExpiresAfterPassAndOngoingPaidGrantCoversMultiPacketInitialStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView fort = t.spawnVampire(t.alice(), VAMP_THE_BARON, 6); // FOR
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView sm = t.spawnHandCard(t.alice(), "101905"); // Superior Mettle

        // Play [FOR] in Round 1 DAMAGE_RESOLUTION -> creates 101905:sup_ongoing (1 blood -> prevent all initial strike)
        CombatView cb = t.startCombatAtStep(fort, opp, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int r1p = cb.nextDamageSequence();
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(r1p).targetMinionId(fort.id()).sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id()).damageType(DamageType.NORMAL).initialAmount(2).build());
        t.playCardAction(t.alice(), sm, 1, fort); // [FOR], cost 1 blood -> 5 blood left
        UUID smEffId = t.findCombatEffectByCard(fort, "101905").id();
        t.preventDamage(t.alice(), r1p, smEffId, "prevent_all", 2);
        // Free STRIKE prevent-all expired after DAMAGE_RESOLUTION; sup_ongoing stays for combat!
        assertThat(cb.attachedEffects()).noneMatch(e -> "101905:sup".equals(e.definitionId()));
        assertThat(cb.attachedEffects()).anyMatch(e -> "101905:sup_ongoing".equals(e.definitionId()));

        // Simulate Round 2 initial strike with TWO simultaneous opposing minion packets
        cb.clearRoundTrackers();
        cb.set(Attributes.COMBAT_ROUND, 2);
        cb.set(Attributes.STRIKE_PASS, 0);
        int r2p1 = cb.nextDamageSequence();
        int r2p2 = cb.nextDamageSequence();
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(r2p1).targetMinionId(fort.id()).sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id()).damageType(DamageType.NORMAL).initialAmount(2).build());
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(r2p2).targetMinionId(fort.id()).sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id()).damageType(DamageType.AGGRAVATED).initialAmount(1).build());
        cb.setStep(CombatStep.DAMAGE_RESOLUTION);
        cb.setImpulsePlayer(t.alice().id());

        UUID ongoingId = cb.attachedEffects().stream()
                .filter(e -> "101905:sup_ongoing".equals(e.definitionId()))
                .findFirst().orElseThrow().id();
        t.preventDamage(t.alice(), r2p1, ongoingId, "prevent_initial", 2);
        t.passCombatImpulseTo(t.alice());
        t.preventDamage(t.alice(), r2p2, ongoingId, "prevent_initial", 1);
        // Paid ONLY 1 blood total for BOTH packets of the Round 2 initial strike! (5 -> 4 blood)
        assertThat(fort.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
    }

    @Test
    void supernaturalResistanceUsesRealOrunIdAndSympatheticAgonyLocksOpponentNotSelf() {
        // 1. Supernatural Resistance works with 3 real Orun (101331) and cancels opposing discipline strike card
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView laibon = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 6);
        laibon.set(Attributes.SECT, Sect.LAIBON);
        t1.attachInPlayCard(t1.alice(), laibon, CARD_ORUN);
        t1.attachInPlayCard(t1.alice(), laibon, CARD_ORUN);
        t1.attachInPlayCard(t1.alice(), laibon, CARD_ORUN);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ABID, 6); // QUI
        CardView sr = t1.spawnHandCard(t1.alice(), "101906"); // Supernatural Resistance
        CardView scorpionsTouch = t1.spawnHandCard(t1.bob(), "101694"); // [qui] strike card (not cel/pot!)

        t1.startCombatAtStep(opp, laibon, CombatStep.CHOOSE_STRIKES, t1.bob());
        t1.chooseAction(t1.bob(), scorpionsTouch.card().gameActions(t1.game()).findFirst().orElseThrow().id(),
                opp, scorpionsTouch);
        t1.provideArg(t1.bob(), Attributes.TARGET_CARD, "");
        assertThat(t1.usableActions(sr, laibon)).isNotEmpty();

        // 2. Sympathetic Agony triggers when THIS vampire takes damage and locks OPPONENT (not self!)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView chiFor = t2.spawnVampire(t2.alice(), VAMP_ALEXIS, 6); // CHI for
        chiFor.set(Disciplines.FORTITUDE, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ABID, 6);
        CardView sa = t2.spawnHandCard(t2.alice(), "101923"); // Sympathetic Agony

        CombatView cb2 = t2.startCombatAtStep(chiFor, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), sa, 1, chiFor); // [CHI][FOR]
        // Before taking damage, NEITHER vampire is locked out of additional strikes!
        assertThat(cb2.isAdditionalStrikesForbidden(chiFor.id())).isFalse();
        assertThat(cb2.isAdditionalStrikesForbidden(opp2.id())).isFalse();

        // Advance to CHOOSE_STRIKES -> Bob hits Alice -> Alice takes damage -> OPPONENT (Bob) is locked out, NOT Alice!
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatStep(); // DAMAGE_RESOLUTION
        assertThat(cb2.isAdditionalStrikesForbidden(chiFor.id())).isFalse();
        assertThat(cb2.isAdditionalStrikesForbidden(opp2.id())).isTrue();
    }
}
