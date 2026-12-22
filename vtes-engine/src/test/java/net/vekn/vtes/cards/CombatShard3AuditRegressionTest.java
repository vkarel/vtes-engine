package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for the Combat Shard 3 audit
 * ({@code CombatCardsFtoL.java}, 73 cards: Fade from View through Lucky Blow),
 * covering systemic combat engine fixes, all 6 newly implemented major clauses,
 * and representative card defect fixes across all 3 slices.
 */
class CombatShard3AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_ABID = "200007";       // Banu Haqim 7 AUS CEL OBF QUI
    private static final String VAMP_ADELAIDE = "200012";   // Malkavian 4
    private static final String VAMP_ADHIAMBO = "200013";   // Tzimisce 6 ANI VIC pot
    private static final String VAMP_ALEXIS = "200050";     // Ravnos 8 CEL CHI OBF PRO for
    private static final String VAMP_THE_BARON = "200167";  // Samedi 9 FOR NEC OBF THN dom
    private static final String VAMP_BB_ILSE = "200628";    // Blood Brother G2 6 Torrance POT SAN for pro
    private static final String VAMP_BB_KARL = "200755";    // Blood Brother G2 5 Torrance SAN pot
    private static final String IMBUED_MAR_JUD = "200397";  // Earl "Shaka74" Deams (Imbued jud mar viz)

    // Verified library cards
    private static final String CARD_MAGNUM = "100001";           // .44 Magnum (gun)
    private static final String CARD_BASEBALL_BAT = "100137";     // Baseball Bat (melee weapon)
    private static final String CARD_CRYPTS_SONS = "100476";      // Crypt's Sons (1R combat-damage retainer)
    private static final String CARD_VAGRANT = "102087";          // Vagabond Mystic (ally)
    private static final String CARD_DODGE = "100567";            // Dodge (0-cost combat)
    private static final String CARD_HEXE = "100915";             // Hexe ([STR] 1R unpreventable agg)
    private static final String CARD_IMMORTAL_GRAPPLE = "100959"; // Immortal Grapple

    // ==================== SLICE 1 REGRESSIONS ====================

    @Test
    void fataAmriaBlocksSuperiorDisciplinesAndUnlockBurnPreservesUnlockedState() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView caster = t.spawnVampire(t.alice(), VAMP_ALEXIS, 5); // CHI
        CardView victim = t.spawnVampire(t.bob(), VAMP_ABID, 5); // AUS CEL OBF QUI
        CardView fata = t.spawnHandCard(t.alice(), "100706");
        CardView dodge = t.spawnHandCard(t.bob(), "100744"); // Flash [CEL] / [cel]

        t.startCombatAtStep(caster, victim, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), fata, 0, caster); // [chi] close-range strike attaching Fata Amria
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();

        assertThat(fata.region()).isEqualTo(Region.IN_PLAY);
        assertThat(fata.attachedToId()).contains(victim.id());

        // Victim cannot play superior [CEL] action of Flash while Fata Amria is attached
        t.startCombatAtStep(victim, caster, CombatStep.DETERMINE_RANGE, t.bob());
        List<String> flashActionIds = t.usableActions(dodge, victim).stream()
                .map(d -> d.requiredDisciplines().toString())
                .toList();
        assertThat(flashActionIds).noneMatch(s -> s.contains("CEL"));
        t.resolveHandStrikeCombat();

        // Already-unlocked victim during unlock phase is NOT locked when burning Fata Amria ([LSJ 20010814-3])
        victim.set(Attributes.LOCKED, false);
        t.enterUnlockPhase(t.bob());
        t.playAction(t.bob(), "100706:burn_instead_unlock", victim, fata);
        assertThat(fata.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(victim.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void farFatuusSuperiorPreventionSurvivesStrikeResolution() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alexis = t.spawnVampire(t.alice(), VAMP_ALEXIS, 5); // CHI
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView magnum = t.attachInPlayCard(t.bob(), opp, CARD_MAGNUM);
        CardView ff = t.spawnHandCard(t.alice(), "100702");

        CombatView cb = t.startCombatAtStep(alexis, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        cb.setRange(CombatRange.LONG);
        t.playCardAction(t.alice(), ff, 1, alexis); // [CHI] 1R + prevent 2 this round
        t.passCombatImpulseTo(t.bob());
        t.chooseWeaponStrike(t.bob(), magnum); // Bob shoots Alexis at LONG range -> 2 pending damage on Alexis!

        assertThat(cb.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(cb.availablePreventionGrants(alexis.id())).isNotEmpty();
    }

    @Test
    void fleshOfMarbleRespectsUnpreventableAndInfRunsBeforeAggConversion() {
        // 1. [PRO] does NOT prevent unpreventable aggravated damage (Hexe [STR])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView alexis = t1.spawnVampire(t1.alice(), VAMP_ALEXIS, 5); // PRO
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        opp.set(Disciplines.STRIGA, "SUPERIOR");
        CardView fom = t1.spawnHandCard(t1.alice(), "100749");

        CombatView cb1 = t1.startCombatAtStep(alexis, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), fom, 1, alexis); // [PRO]
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        cb1.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb1.nextDamageSequence())
                .targetMinionId(alexis.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp.id())
                .sourceCardId(CARD_HEXE)
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .unpreventable(true)
                .build());
        t1.passCombatStep();
        // Unpreventable 2 agg still hits Alexis -> sent to torpor!
        assertThat(cb1.pendingRegionChange(alexis.id())).isPresent();

        // 2. [pro] runs BEFORE aggravated-to-normal conversion ([LSJ 20040812-2])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView alexis2 = t2.spawnVampire(t2.alice(), VAMP_ALEXIS, 6);
        alexis2.set(Disciplines.SERPENTIS, "INFERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView fomInf = t2.spawnHandCard(t2.alice(), "100749");
        CardView ignoreSer = t2.spawnHandCard(t2.alice(), "100949"); // [ser] treat strike agg as normal

        CombatView cb2 = t2.startCombatAtStep(alexis2, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), fomInf, 0, alexis2); // [pro]
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        cb2.setRange(CombatRange.LONG);
        t2.chooseStrike(t2.alice(), StrikeKind.NONE);
        t2.chooseStrike(t2.bob(), StrikeKind.NONE);
        int bloodBefore = alexis2.optionalInteger(Attributes.BLOOD, 0);
        cb2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb2.nextDamageSequence())
                .targetMinionId(alexis2.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp2.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(3)
                .build());
        cb2.setStep(CombatStep.DAMAGE_RESOLUTION);
        t2.passCombatImpulseTo(t2.alice());
        t2.playCardAction(t2.alice(), ignoreSer, 0, alexis2); // [ser] treat opposing strike agg as normal
        t2.passCombatStep();
        // 3 agg converted to normal AFTER [pro] -> [pro] must NOT reduce it to 1!
        assertThat(alexis2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore - 3);
    }

    @Test
    void forearmBlockPreventsNextHandStrikeAndGrantsNextRoundOnlyFirstStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_ABID, 5);
        CardView bob = t.spawnVampire(t.bob(), VAMP_ADHIAMBO, 5); // strength 1
        bob.set(Attributes.STRENGTH, 3);
        CardView fb = t.spawnHandCard(t.alice(), "100763");

        CombatView cb = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), fb, 0, alice);
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);

        // Mandatory 2 damage prevented from Bob's 3-damage hand strike -> only 1 remains!
        assertThat(cb.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(alice.id());
                    assertThat(p.preventedAmount()).isEqualTo(2);
                    assertThat(p.remaining()).isEqualTo(1);
                });
        t.passCombatStep(); // resolve damage
        t.advanceCombatTo(CombatStep.PRESS);
        cb.setPressContinues(true);
        t.passCombatStep(); // PRESS -> END_OF_ROUND
        t.passCombatStep(); // END_OF_ROUND -> Round 2 BEFORE_RANGE
        assertThat(cb.round()).isEqualTo(2);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Round 2 initial strike HAS First Strike from Forearm Block
        assertThat(cb.legalStrikeCandidates(alice.id()))
                .anyMatch(c -> c.kind() == StrikeKind.HAND_STRIKE && c.firstStrike());
    }

    @Test
    void fracturaCopiesAmountAndRestrictsAdditionalStrikesToHandStrikes() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        alice.set(Disciplines.STRIGA, "INFERIOR");
        CardView bat = t.attachInPlayCard(t.alice(), alice, CARD_BASEBALL_BAT);
        CardView bob = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView fractura = t.spawnHandCard(t.alice(), "100783");

        CombatView cb = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), fractura, 1, alice, Arg.of(Attributes.AMOUNT, "2")); // [str] X=2
        assertThat(alice.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(cb.optionalInteger(Attributes.ACTING_ADDITIONAL_STRIKES, 0)).isEqualTo(2);

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // resolve pass 0 damage
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES); // strikePass == 1
        assertThat(cb.strikePass()).isEqualTo(1);
        // Weapon strike (Baseball Bat) forbidden on Fractura additional strike pass; hand strike allowed!
        assertThat(cb.legalStrikeCandidates(alice.id()))
                .noneMatch(c -> c.kind() == StrikeKind.WEAPON_STRIKE && bat.id().equals(c.weaponCardId()));
        assertThat(cb.legalStrikeCandidates(alice.id()))
                .anyMatch(c -> c.kind() == StrikeKind.HAND_STRIKE);
    }

    @Test
    void freeFightLocksChosenBloodBrotherAndSwapsCombatantBeforeRange() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ilse = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 5);
        CardView karl = t.spawnVampire(t.alice(), VAMP_BB_KARL, 5);
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView ff = t.spawnHandCard(t.alice(), "100789");

        CombatView cb = t.startCombatAtStep(ilse, opp, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), ff, 0, ilse, Arg.of(Attributes.TARGET_MINION, karl.id()));
        assertThat(karl.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ff.region()).isEqualTo(Region.IN_PLAY);

        // Swap Ilse out for Karl before range!
        t.passCombatImpulseTo(t.alice());
        t.playAction(t.alice(), "100789:swap", ilse, ff, Arg.of(Attributes.TARGET_MINION, karl.id()));
        assertThat(cb.actingMinionId()).isEqualTo(karl.id());
    }

    @Test
    void glaserRoundsUsableOnlyInResolveStrikesOnSecondGunStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_ABID, 5);
        CardView magnum = t.attachInPlayCard(t.alice(), alice, CARD_MAGNUM);
        CardView bob = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView glaser = t.spawnHandCard(t.alice(), "100836");

        CombatView cb = t.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t.alice());
        // Not usable on first gun strike ([RTR 19941109])
        assertThat(t.usableActions(glaser, alice)).isEmpty();
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cb.gunStrikeCountThisCombat(magnum.id())).isEqualTo(1);
        t.passCombatStep(); // damage
        t.advanceCombatTo(CombatStep.PRESS);
        cb.setPressContinues(true);
        t.passCombatStep(); // PRESS -> END_OF_ROUND
        t.passCombatStep(); // END_OF_ROUND -> Round 2 BEFORE_RANGE
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Still NOT usable before strike declaration ([RTR 19990105])
        assertThat(t.usableActions(glaser, alice)).isEmpty();
        t.chooseWeaponStrike(t.alice(), magnum);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        // Now in RESOLVE_STRIKES on 2nd gun strike -> Glaser Rounds IS usable and adds +2!
        assertThat(cb.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        t.playCardAction(t.alice(), glaser, 0, alice);
        t.passCombatStep(); // RESOLVE_STRIKES -> DAMAGE_RESOLUTION
        assertThat(cb.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(bob.id());
                    assertThat(p.initialAmount()).isEqualTo(4); // 2 base + 2 Glaser Rounds
                });
    }

    // ==================== SLICE 2 REGRESSIONS ====================

    @Test
    void immortalGrappleEnforcesOncePerRoundAndSuperiorLocksNextRoundClose() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ilse = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 5); // POT
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView ig1 = t.spawnHandCard(t.alice(), CARD_IMMORTAL_GRAPPLE);
        CardView ig2 = t.spawnHandCard(t.alice(), CARD_IMMORTAL_GRAPPLE);

        CombatView cb = t.startCombatAtStep(ilse, opp, CombatStep.BEFORE_STRIKES, t.alice());
        t.playCardAction(t.alice(), ig1, 1, ilse); // [POT]
        t.passCombatImpulseTo(t.alice());
        // Once-per-round limit ([ANK 20200525-2])
        assertThat(t.usableActions(ig2, ilse)).isEmpty();

        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // damage
        t.advanceCombatTo(CombatStep.PRESS);
        // [POT] press allows EITHER direction (continue OR end)
        assertThat(cb.availablePressGrants(ilse.id()))
                .anyMatch(g -> g.grant().direction() == PressDirection.EITHER);
        cb.setPressContinues(true);
        t.passCombatStep(); // PRESS -> END_OF_ROUND
        t.passCombatStep(); // END_OF_ROUND -> Round 2 BEFORE_RANGE
        assertThat(cb.round()).isEqualTo(2);
        assertThat(cb.range()).isEqualTo(CombatRange.CLOSE);
        assertThat(cb.isRangeSetThisRound()).isTrue(); // skips DETERMINE_RANGE ([RTR 19970630])
    }

    @Test
    void immenseSizeForbidsOpposingGrappleAndHungerOfMardukReusableInRound() {
        // 1. Immense Size forbids opposing Immortal Grapple & [VIC] press expires after played round
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView adh = t1.spawnVampire(t1.alice(), VAMP_ADHIAMBO, 5); // VIC
        CardView ilse = t1.spawnVampire(t1.bob(), VAMP_BB_ILSE, 5); // POT
        CardView immense = t1.spawnHandCard(t1.alice(), "100958");
        CardView grapple = t1.spawnHandCard(t1.bob(), CARD_IMMORTAL_GRAPPLE);

        CombatView cb1 = t1.startCombatAtStep(adh, ilse, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), immense, 1, adh); // [VIC]
        t1.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        t1.passCombatImpulseTo(t1.bob());
        assertThat(t1.usableActions(grapple, ilse)).isEmpty();

        // 2. Hunger of Marduk reusable across additional strike passes ([ANK 20220207])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView abid = t2.spawnVampire(t2.alice(), VAMP_ABID, 5);
        abid.set(Disciplines.BLOOD_SORCERY, "INFERIOR");
        CardView opp = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView hunger = t2.spawnHandCard(t2.alice(), "102227");

        CombatView cb2 = t2.startCombatAtStep(abid, opp, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), hunger, 0, abid);
        cb2.addAdditionalStrikes(abid.id(), 1);
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        var cand0 = cb2.legalStrikeCandidates(abid.id()).stream()
                .filter(c -> c.kind() == StrikeKind.SPECIAL).findFirst().orElseThrow();
        cb2.chooseStrike(t2.alice().id(), cand0.kind(), null, cand0.sourceCardId(), cand0.strikeDefinitionId(), false, false);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatStep(); // damage
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES); // pass 1
        assertThat(cb2.strikePass()).isEqualTo(1);
        assertThat(cb2.legalStrikeCandidates(abid.id()))
                .anyMatch(c -> c.kind() == StrikeKind.SPECIAL && "102227:inf".equals(c.strikeDefinitionId()));
    }

    @Test
    void ignoreTheSearingFlamesSuperiorGrantsTrueAggravatedImmunity() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alice = t.spawnVampire(t.alice(), VAMP_ABID, 5);
        alice.set(Disciplines.DAIMOINON, "SUPERIOR");
        CardView bob = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView ignore = t.spawnHandCard(t.alice(), "100949");

        CombatView cb = t.startCombatAtStep(alice, bob, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), ignore, 2, alice); // [DAI] true aggravated immunity
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        cb.setRange(CombatRange.LONG);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        int bloodBefore = alice.optionalInteger(Attributes.BLOOD, 0);
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb.nextDamageSequence())
                .targetMinionId(alice.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bob.id())
                .sourceCardId(CARD_HEXE)
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .unpreventable(true)
                .build());
        cb.setStep(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep();
        // True immunity ignores even unpreventable aggravated damage ([LSJ 20010627])!
        assertThat(alice.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bloodBefore);
        assertThat(cb.pendingRegionChange(alice.id())).isEmpty();
    }

    @Test
    void illusionsOfTheKindredQueuesNonContestingIllusionCombatAndRemovesAfter() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alexis = t.spawnVampire(t.alice(), VAMP_ALEXIS, 5); // CHI
        CardView bob = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        // Put another Adelaide in Alice's crypt to test NON_CONTESTING ([LSJ 20030419])
        CardView illusionCrypt = t.spawnCryptCard(t.alice(), VAMP_ADELAIDE);
        CardView illusions = t.spawnHandCard(t.alice(), "100954");

        CombatView cb1 = t.bleedAndBlock(t.alice(), alexis, t.bob(), bob);
        t.playCardAction(t.alice(), illusions, 0, alexis); // [chi]
        // Deferred until combat actually ends ([RTR 20020501])
        assertThat(illusionCrypt.region()).isEqualTo(Region.CRYPT);
        t.passCombatStep(); // END_OF_COMBAT -> finishCombat -> pulls illusion & launches Combat 2!

        assertThat(illusionCrypt.region()).isEqualTo(Region.READY);
        assertThat(illusionCrypt.isContested()).isFalse();
        assertThat(bob.isContested()).isFalse();
        assertThat(t.game().view().currentCombat()).isPresent();
        CombatView cb2 = t.game().view().currentCombat().get();
        assertThat(cb2.id()).isNotEqualTo(cb1.id());
        assertThat(cb2.actingMinionId()).isEqualTo(illusionCrypt.id());

        // Finishing Combat 2 removes illusionary vampire from the game ([PIB 20110810])
        t.resolveHandStrikeCombat();
        assertThat(illusionCrypt.region()).isEqualTo(Region.REMOVED);
    }

    @Test
    void imprisonChargesAtStrikeDeclarationAndAllowsOptionalNone() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView imbued = t.spawnVampire(t.alice(), IMBUED_MAR_JUD, 0);
        imbued.set(Attributes.LIFE, 4);
        imbued.set(Attributes.CONVICTION, 3);
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView imprison = t.spawnHandCard(t.alice(), "100963");

        CombatView cb = t.startCombatAtStep(imbued, opp, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), imprison, 0, imbued);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);

        // Opposing monster can optionally declare NONE ([LSJ 20071017])
        assertThat(cb.legalStrikeCandidates(opp.id())).anyMatch(c -> c.kind() == StrikeKind.NONE);
        // Declaring a strike immediately charges 1 blood at declaration ([LSJ 20090703])
        int oppBloodBefore = opp.optionalInteger(Attributes.BLOOD, 0);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(oppBloodBefore - 1);
    }

    @Test
    void imposingPhantasmHealsOnlyDamageLostNotSpentBlood() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alexis = t.spawnVampire(t.alice(), VAMP_ALEXIS, 5); // CHI
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView phantasm = t.spawnHandCard(t.alice(), "100962");
        CardView spendCard = t.spawnHandCard(t.bob(), "100738"); // Fists of Death (1 blood)
        opp.set(Disciplines.POTENCE, "INFERIOR");

        CombatView cb = t.startCombatAtStep(alexis, opp, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), phantasm, 0, alexis); // [chi]
        t.passCombatImpulseTo(t.bob());
        t.playCardAction(t.bob(), spendCard, 0, opp); // Bob spends 1 blood on a card (6 -> 5)
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        cb.setRange(CombatRange.LONG);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb.nextDamageSequence())
                .targetMinionId(opp.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(alexis.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(2)
                .build());
        cb.setStep(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep(); // Bob loses 2 blood to damage (5 -> 3)
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t.finishCombat();
        // Heals ONLY the 2 blood lost to damage (3 -> 5), NOT the 1 blood spent on Fists of Death!
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    // ==================== SLICE 3 REGRESSIONS ====================

    @Test
    void increasedStrengthBoostsImprovisedTacticsPotenceStrike() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ilse = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 5); // POT
        ilse.set(Attributes.SECT, Sect.ANARCH);
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 5);
        CardView incStr = t.spawnHandCard(t.alice(), "100971");
        CardView impTac = t.spawnHandCard(t.alice(), "100965");

        CombatView cb = t.startCombatAtStep(ilse, opp, CombatStep.BEFORE_RANGE, t.alice());
        t.playCardAction(t.alice(), incStr, 0, ilse); // [pot] +1 damage on Potence strikes
        t.passCombatImpulseTo(t.alice());
        t.playCardAction(t.alice(), impTac, 1, ilse); // [pot] long-range 2R strike
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        cb.setRange(CombatRange.LONG);
        var cand = cb.legalStrikeCandidates(ilse.id()).stream()
                .filter(c -> "100965:pot".equals(c.strikeDefinitionId()))
                .findFirst().orElseThrow();
        cb.chooseStrike(t.alice().id(), cand.kind(), null, cand.sourceCardId(), cand.strikeDefinitionId(), false, false);
        t.chooseStrike(t.bob(), StrikeKind.NONE);

        // [LSJ 20030611]: 2 base + 1 Increased Strength = 3!
        assertThat(cb.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(opp.id());
                    assertThat(p.initialAmount()).isEqualTo(3);
                });
    }

    @Test
    void infectionThnBlocksSpecificActorAndHeavensGateRestrictsAllyThisTurn() {
        // 1. Infection [THN] prevents host from blocking the vampire who played it
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView baron = t1.spawnVampire(t1.alice(), VAMP_THE_BARON, 6); // THN
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView infection = t1.spawnHandCard(t1.alice(), "100977");

        CombatView cb1 = t1.startCombatAtStep(baron, opp, CombatStep.DAMAGE_RESOLUTION, t1.alice());
        cb1.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb1.nextDamageSequence())
                .targetMinionId(opp.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(baron.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(1)
                .build());
        t1.passCombatStep(); // damage inflicted
        t1.advanceCombatTo(CombatStep.END_OF_ROUND);
        t1.playCardAction(t1.alice(), infection, 2, baron); // [THN]
        t1.finishCombat();
        assertThat(infection.attachedToId()).contains(opp.id());

        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), baron);
        assertThat(t1.currentAction().isBlockingForbidden(opp)).isTrue();

        // 2. Heaven's Gate [obe] saves dying ally and restricts acting/blocking this turn ([ANK 20220429])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView attacker = t2.spawnVampire(t2.alice(), VAMP_ABID, 5);
        CardView ally = t2.spawnAlly(t2.bob(), CARD_VAGRANT, 2);
        CardView saver = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        saver.set(Disciplines.OBEAH, "INFERIOR");
        CardView hg = t2.spawnHandCard(t2.bob(), "100907");

        CombatView cb2 = t2.startCombatAtStep(attacker, ally, CombatStep.END_OF_ROUND, t2.bob());
        cb2.recordPendingRegionChange(new PendingRegionChange(
                ally.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
        t2.playCardAction(t2.bob(), hg, 1, saver, Arg.of(Attributes.TARGET_MINION, ally.id()));
        t2.finishCombat();
        assertThat(ally.region()).isEqualTo(Region.READY);
        assertThat(ally.isUsedThisTurn("100907:restricted")).isTrue();
    }

    @Test
    void inflictReflectsRetainerDamageAndKingOfMountainDestroysMeleeWeapon() {
        // 1. Inflict reflects retainer combat damage via DamagePacket
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView imbued = t1.spawnVampire(t1.alice(), IMBUED_MAR_JUD, 0);
        imbued.set(Attributes.LIFE, 4);
        imbued.set(Attributes.CONVICTION, 2);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView retainer = t1.attachInPlayCard(t1.bob(), opp, CARD_CRYPTS_SONS);
        retainer.set(Attributes.LIFE, 3);
        CardView inflict = t1.spawnHandCard(t1.alice(), "100982");

        CombatView cb1 = t1.startCombatAtStep(imbued, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), inflict, 0, imbued);
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        cb1.setRange(CombatRange.LONG);
        t1.chooseStrike(t1.alice(), StrikeKind.NONE);
        t1.chooseStrike(t1.bob(), StrikeKind.NONE);
        // Crypt's Sons dealt 1R to imbued -> Inflict reflects 1 back to Crypt's Sons via DamagePacket!
        assertThat(cb1.pendingDamagePackets())
                .anySatisfy(p -> {
                    assertThat(p.targetMinionId()).isEqualTo(retainer.id());
                    assertThat(p.initialAmount()).isEqualTo(1);
                });

        // 2. King of the Mountain [for] destroys opposing melee weapon in DAMAGE_RESOLUTION
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView baron = t2.spawnVampire(t2.alice(), VAMP_THE_BARON, 5); // FOR
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView bat = t2.attachInPlayCard(t2.bob(), opp2, CARD_BASEBALL_BAT);
        CardView king = t2.spawnHandCard(t2.alice(), "101057");

        CombatView cb2 = t2.startCombatAtStep(baron, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseWeaponStrike(t2.bob(), bat);
        assertThat(cb2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        assertThat(cb2.lastDeclaredWeaponId(opp2.id())).contains(bat.id());
        t2.playCardAction(t2.alice(), king, 0, baron); // [for] prevent 2 & destroy melee weapon
        assertThat(bat.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void krakensKissTorporAtFourDamageAndLiquefySuperiorDiablerieNextRound() {
        // 1. Kraken's Kiss sends striker to torpor after taking 4+ post-play damage ([LSJ 20010610])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView adh = t1.spawnVampire(t1.alice(), VAMP_ADHIAMBO, 6); // VIC
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView kk = t1.spawnHandCard(t1.alice(), "101066");

        CombatView cb1 = t1.startCombatAtStep(adh, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), kk, 0, adh); // [vic]
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        // Add 3 extra damage so total post-play damage taken by Adhiambo is 4
        cb1.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb1.nextDamageSequence())
                .targetMinionId(adh.id())
                .sourceKind(DamageSourceKind.CARD)
                .sourceEntityId(opp.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .build());
        t1.passCombatStep(); // damage resolves -> 4 damage taken -> torpor pending!
        assertThat(cb1.pendingRegionChange(adh.id()))
                .isPresent()
                .get()
                .extracting(PendingRegionChange::targetRegion)
                .isEqualTo(Region.TORPOR);

        // 2. Liquefy the Mortal Coil [VIC] forbids own round-1 strike (allowing NONE) & grants round-2 diablerie
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView adh2 = t2.spawnVampire(t2.alice(), VAMP_ADHIAMBO, 6); // cap 6, VIC
        CardView younger = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 4); // cap 4
        CardView liquefy = t2.spawnHandCard(t2.alice(), "101111");

        CombatView cb2 = t2.startCombatAtStep(adh2, younger, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), liquefy, 1, adh2); // [VIC]
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Adhiambo can only declare NONE; Adelaide still has HAND_STRIKE!
        assertThat(cb2.legalStrikeCandidates(adh2.id())).allMatch(c -> c.kind() == StrikeKind.NONE);
        assertThat(cb2.legalStrikeCandidates(younger.id())).anyMatch(c -> c.kind() == StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.alice(), StrikeKind.NONE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatStep(); // damage
        t2.advanceCombatTo(CombatStep.PRESS);
        cb2.setPressContinues(true);
        t2.passCombatStep(); // PRESS -> END_OF_ROUND
        t2.passCombatStep(); // END_OF_ROUND -> Round 2 BEFORE_RANGE
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        // Round 2 has Liquefy diablerie strike!
        assertThat(cb2.legalStrikeCandidates(adh2.id()))
                .anyMatch(c -> "101111:diablerie_strike".equals(c.strikeDefinitionId()));
    }

    @Test
    void lovingAgonyDodgeSkipsDamageAndKissOfCathariAndLeadFistPreserveMetadataAndPress() {
        // 1. Loving Agony dodged skips post-combat damage ([LSJ 19980526]) & [VAL] unlock works in END_OF_COMBAT
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView alice = t1.spawnVampire(t1.alice(), VAMP_ABID, 5);
        alice.set(Disciplines.VALEREN, "SUPERIOR");
        alice.set(Attributes.LOCKED, true);
        CardView bob = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 5);
        CardView la = t1.spawnHandCard(t1.alice(), "101128");
        CardView dodge = t1.spawnHandCard(t1.bob(), CARD_DODGE);

        CombatView cb1 = t1.startCombatAtStep(alice, bob, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), la, 2, alice); // [VAL]
        t1.passCombatImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), dodge, 0, bob); // Bob dodges!
        assertThat(cb1.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        // [ANK 20180618]: Alice can optionally burn 1 raw blood to unlock during END_OF_COMBAT!
        t1.playAction(t1.alice(), "101128:val_unlock", alice, la);
        assertThat(alice.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        int bobBloodBefore = bob.optionalInteger(Attributes.BLOOD, 0);
        t1.finishCombat();
        assertThat(bob.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBefore); // 0 post-combat damage!

        // 2. Kiss of Cathari populates requiredDisciplines() ([LSJ 20011204-3])
        Card kissCard = t1.game().cards().byId("102330");
        assertThat(kissCard.gameActions(t1.game())).allSatisfy(ga ->
                assertThat(ga.requiredDisciplines()).isNotEmpty());

        // 3. Lead Fist [vis] press survives strike resolution!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView garg = t2.spawnVampire(t2.alice(), VAMP_ABID, 5);
        garg.set(Disciplines.VISCERATIKA, "INFERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 5);
        CardView lf = t2.spawnHandCard(t2.alice(), "101077");

        CombatView cb2 = t2.startCombatAtStep(garg, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), lf, 1, garg); // [vis]
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatStep(); // damage
        t2.advanceCombatTo(CombatStep.PRESS);
        assertThat(cb2.availablePressGrants(garg.id())).isNotEmpty();
    }
}
