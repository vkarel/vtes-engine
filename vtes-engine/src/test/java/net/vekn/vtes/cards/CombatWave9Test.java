package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.RegionChangeCause;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests covering all 42 Wave 9 Combat cards across pre-range lockouts, first-strike
 * and undodgeable buffs, specialized strikes, and maneuver/press/environmental combat utilities.
 */
class CombatWave9Test {

    private static final String VAMP_NEC = "200019";        // Agaitas (for NEC, cap 6)
    private static final String VAMP_CEL_OBF = "200011";    // Adana de Sforza (CEL OBF POT PRE PRO, cap 11)
    private static final String VAMP_CEL_QUI = "200004";    // Abd al-Rashid (obf CEL QUI, cap 5)
    private static final String VAMP_POT_FOR = "201733";    // Aaradhya (ANI FOR POT PRE, cap 10)
    private static final String VAMP_OBT_POT = "201734";    // Abderrahim (tha AUS DOM OBL POT, cap 9)
    private static final String VAMP_OBT = "201575";        // Alicia Cortez (CEL OBT, cap 5)
    private static final String VAMP_THA = "201623";        // Abraham DuSable (THA, cap 4)
    private static final String VAMP_VIS = "200039";        // Alabastrom (for POT VIS, cap 7)
    private static final String VAMP_CHI = "200025";        // Aidan Lyle (CHI THA, cap 5)
    private static final String VAMP_DAI = "200104";        // Annazir (DAI OBF POT PRE, cap 9)
    private static final String VAMP_SPI = "200306";        // Cynthia Ingold (ani for pre SPI, cap 6)
    private static final String VAMP_VAL = "200014";        // Adonai (for VAL, cap 7)
    private static final String VAMP_OBE = "200206";        // Blanche Hill (aus FOR OBE, cap 6)
    private static final String VAMP_THN = "200167";        // The Baron (dom FOR NEC OBF THN, cap 9)
    private static final String VAMP_MEL = "200091";        // Angela Preston (for MEL PRE, cap 5)
    private static final String VAMP_TOREADOR = "200016";   // Adrianne (Toreador)
    private static final String VAMP_GARGOYLE = "200465";   // Ferox (Gargoyle, ani FOR POT VIS)
    private static final String VAMP_ANARCH = "201582";     // Crystal Lynn (Anarch, OBF PRE PRO)
    private static final String VAMP_BLACK_HAND = "200038"; // Al-Muntathir (Black Hand, AUS FOR PRE TEM)
    private static final String ALLY_ROYALS = "102217";       // 47th Street Royals (ally)
    private static final String WEAPON_MELEE = "100139";    // Bastard Sword (melee, 3 dmg)
    private static final String WEAPON_RANGED = "100001";   // .44 Magnum (ranged, 2R)
    private static final String RETAINER_CARD = "100286";   // Camarilla Vitae Slave (retainer)
    private static final String MASTER_DISC = "100070";     // Animalism (Master: discipline)

    @Test
    void all42Wave9CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> ids = List.of(
                "100187", "101678", "101679", "101738", "101782", "100124", "101538", "101847",
                "100734", "101976", "101970", "100214", "100027", "100040", "100066", "100183",
                "101760", "100377", "100576", "100741", "102381", "101128", "101493", "101637",
                "101991", "102106", "101871", "102163", "100252", "100321", "100349", "100439",
                "100495", "101530", "101918", "101209", "100702", "101077", "101508", "101268",
                "100264", "100511");
        assertThat(ids).hasSize(42);
        for (String id : ids) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    @Test
    void group1PreRangeLockoutsAndFirstStrikeWork() {
        // 1. Blight [NEC] (100187): -1 strength, forbids opposing additional strikes & press to continue
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_NEC, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_CEL_OBF, 5);
            CardView blight = t.spawnHandCard(t.alice(), "100187");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            int strBefore = c.effectiveStrength(b.id());
            t.playAction(t.alice(), "100187_2", a, blight);
            assertThat(c.effectiveStrength(b.id())).isEqualTo(strBefore - 1);
            assertThat(c.canGainAdditionalStrike(b.id())).isFalse();
            assertThat(c.canGainLimitedAdditionalStrike(b.id())).isFalse();
            assertThat(c.isPressToContinueForbidden(b.id())).isTrue();
        }

        // 2. Sanguinary Wind [CEL] (101678): makes strikes undodgeable
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_OBF, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView sw = t.spawnHandCard(t.alice(), "101678");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_STRIKES, t.alice());
            t.playAction(t.alice(), "101678_2", a, sw);
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(c.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
            assertThat(t.damagePacketFor(b)).isNotNull();
        }

        // 3. Sanguine Entrapment (101679): [cel][qui] forbids dodge; [CEL][QUI] forbids S:CE
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_QUI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView se = t.spawnHandCard(t.alice(), "101679");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "101679", a, se);
            assertThat(c.strikeRestrictionReason(b.id(),
                    net.vekn.vtes.effects.combat.StrikeCandidate.builder(StrikeKind.DODGE)
                            .allowedRanges(CombatRange.CLOSE, CombatRange.LONG).build())).isPresent();
        }
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_QUI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView se = t.spawnHandCard(t.alice(), "101679");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "101679_2", a, se);
            assertThat(c.strikeRestrictionReason(b.id(),
                    net.vekn.vtes.effects.combat.StrikeCandidate.builder(StrikeKind.COMBAT_ENDS)
                            .allowedRanges(CombatRange.CLOSE, CombatRange.LONG).build())).isPresent();
        }

        // 4. Shadow Feint [CEL][OBF] (101738): grants First Strike + undodgeable
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_OBF, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 0);
            CardView sf = t.spawnHandCard(t.alice(), "101738");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "101738_2", a, sf);
            assertThat(c.legalStrikeCandidates(a.id()).stream()
                    .anyMatch(sc -> sc.kind() == StrikeKind.HAND_STRIKE && sc.firstStrike())).isTrue();
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            // Bob takes first-strike damage and goes to torpor before dealing damage back
            t.passCombatStep();
            assertThat(c.isGoingToTorpor(b.id())).isTrue();
            // Shadow Feint (1 blood) is free for Adana de Sforza (-1 combat card cost); Bob deals no damage back
            assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        }

        // 5. Silence of Death [QUI] (101782): first strike for hand & melee + maneuver
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_QUI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView sod = t.spawnHandCard(t.alice(), "101782");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "101782_2", a, sod);
            assertThat(c.legalStrikeCandidates(a.id()).stream()
                    .anyMatch(sc -> sc.kind() == StrikeKind.HAND_STRIKE && sc.firstStrike())).isTrue();
            CombatEffectView eff = t.findCombatEffectByCard(a, "101782");
            assertThat(eff.definition().maneuverGrants()).hasSize(1);
        }

        // 6. Backstab [CEL] (100124): blocking vampire round 1 gets initial first strike + limited add strike
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 4);
            CardView b = t.spawnVampire(t.bob(), VAMP_CEL_OBF, 6);
            CardView bs = t.spawnHandCard(t.bob(), "100124");
            t.game().reconcile();

            CombatView c = t.bleedAndBlock(t.alice(), a, t.bob(), b);
            t.passCombatImpulseTo(t.bob());
            t.playAction(t.bob(), "100124_2", b, bs);
            assertThat(c.legalStrikeCandidates(b.id()).stream()
                    .anyMatch(sc -> sc.kind() == StrikeKind.HAND_STRIKE && sc.firstStrike())).isTrue();
            assertThat(c.additionalStrikes(b.id())).isEqualTo(1);
        }
    }

    @Test
    void group1AggravatedScalingStrengthAndDirectBloodBurnWork() {
        // 7. Raking Talons (101538): Gargoyle aggravated hand strikes for combat
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_GARGOYLE, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView rt = t.spawnHandCard(t.alice(), "101538");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "101538", a, rt);
            assertThat(c.handStrikeDamageType(a.id())).isEqualTo(DamageType.AGGRAVATED);
        }

        // 8. Spirit Claws (101847): [pro] combat agg; [PRO][SPI] action permanent agg
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_SPI, 5);
            a.set(Disciplines.PROTEAN, DisciplineLevel.SUPERIOR);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView sc = t.spawnHandCard(t.alice(), "101847");
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.playAction(t.alice(), "101847_3", a, sc);
            t.resolveCurrentActionUnblocked();
            assertThat(sc.region()).isEqualTo(Region.IN_PLAY);
            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            assertThat(c.handStrikeDamageType(a.id())).isEqualTo(DamageType.AGGRAVATED);
        }

        // 9. Fire in the Blood [POT] (100734): +1 str round 1, +2 str round 2
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 6);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 6);
            CardView fitb = t.spawnHandCard(t.alice(), "100734");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            int baseStr = c.effectiveStrength(a.id());
            t.playAction(t.alice(), "100734_2", a, fitb);
            assertThat(c.effectiveStrength(a.id())).isEqualTo(baseStr + 1);
            CombatEffectView eff = t.findCombatEffectByCard(a, "100734");
            eff.definition().onRoundEnd(t.game(), c, eff);
            assertThat(c.effectiveStrength(a.id())).isEqualTo(baseStr + 2);
        }

        // 10. Thoughts Betrayed (101976): [dom] 1 damage round 1; [DOM] forbids strike cards
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THN, 6);
            a.set(Disciplines.DOMINATE, DisciplineLevel.SUPERIOR);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView tb = t.spawnHandCard(t.alice(), "101976");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "101976_2", a, tb);
            assertThat(c.strikeRestrictionReason(b.id(),
                    net.vekn.vtes.effects.combat.StrikeCandidate.builder(StrikeKind.SPECIAL)
                            .sourceCardId(java.util.UUID.randomUUID())
                            .allowedRanges(CombatRange.CLOSE).build())).isPresent();
        }

        // 11. Thin Blood [QUI] (101970): opposing vampire burns 2 blood
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_QUI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView tb = t.spawnHandCard(t.alice(), "101970");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.BEFORE_STRIKES, t.alice());
            t.playAction(t.alice(), "101970_2", a, tb);
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        }

        // 12. Blood to Water [THA] (100214): round 2+, opposing vampire burns 5 blood
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_POT_FOR, 7);
            CardView btw = t.spawnHandCard(t.alice(), "100214");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_STRIKES, t.alice());
            c.set(Attributes.COMBAT_ROUND, 2);
            t.playAction(t.alice(), "100214_2", a, btw);
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        }
    }

    @Test
    void group2StrikesAhrimanAlphaAnestheticEquipAndDonnybrookWork() {
        // 13. Ahriman's Demesne [OBT] (100027): long range round 2+, 1R agg burns torporing vampire
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_OBT, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 3);
            CardView ad = t.spawnHandCard(t.alice(), "100027");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            c.set(Attributes.COMBAT_ROUND, 2);
            c.setRange(CombatRange.LONG);
            t.playAction(t.alice(), "100027_2", a, ad);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            // Try non-dodged scenario: re-verify damage packet on fresh harness
            CardTestHarness t2 = CardTestHarness.twoPlayer();
            CardView a2 = t2.spawnVampire(t2.alice(), VAMP_OBT, 5);
            CardView b2 = t2.spawnVampire(t2.bob(), VAMP_THA, 3);
            CardView ad2 = t2.spawnHandCard(t2.alice(), "100027");
            t2.game().reconcile();
            CombatView c2 = t2.startCombatAtStep(a2, b2, CombatStep.CHOOSE_STRIKES, t2.alice());
            c2.set(Attributes.COMBAT_ROUND, 2);
            c2.setRange(CombatRange.LONG);
            t2.playAction(t2.alice(), "100027_2", a2, ad2);
            t2.chooseStrike(t2.bob(), StrikeKind.NONE);
            t2.passCombatStep(); // damage resolution -> torpor pending
            t2.passCombatStep(); // end of round -> upgraded to ASH_HEAP
            t2.passCombatStep(); // end of combat -> burned
            assertThat(b2.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 14. Alpha Glint [ANI][FOR] (100040): before range ends combat immediately
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 6);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView ag = t.spawnHandCard(t.alice(), "100040");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "100040_2", a, ag);
            assertThat(c.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        }

        // 15. Anesthetic Touch [OBE] (100066): first strike hand strike, ends combat before opponent strikes
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_OBE, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView at = t.spawnHandCard(t.alice(), "100066");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "100066_3", a, at);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            t.passCombatStep(); // resolve Alice's first strike damage -> combat ends immediately
            assertThat(c.step()).isEqualTo(CombatStep.END_OF_COMBAT);
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
            assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5); // Bob never struck back
        }

        // 16. Blessing of Durga Syn [CHI] (100183): steals opposing equipment with first strike
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CHI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView sword = t.attachInPlayCard(t.bob(), b, WEAPON_MELEE);
            CardView bds = t.spawnHandCard(t.alice(), "100183");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "100183_2", a, bds, CardTestHarness.Arg.of(Attributes.TARGET_CARD, sword));
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(sword.optionalId(Attributes.ATTACHED_TO)).contains(a.id());
        }

        // 17. Shattering Blow [POT] (101760): destroys opposing equipment with first strike
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView sword = t.attachInPlayCard(t.bob(), b, WEAPON_MELEE);
            CardView sb = t.spawnHandCard(t.alice(), "101760");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "101760_2", a, sb, CardTestHarness.Arg.of(Attributes.TARGET_CARD, sword));
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(sword.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 18. Collapse the Arches [VIS] (100377): blocker of directed action, long range, 4R undodgeable first strike
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THA, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_VIS, 5);
            CardView cta = t.spawnHandCard(t.bob(), "100377");
            t.game().reconcile();

            CombatView c = t.bleedAndBlock(t.alice(), a, t.bob(), b);
            c.setRange(CombatRange.LONG);
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            t.chooseStrike(t.alice(), StrikeKind.DODGE);
            t.playAction(t.bob(), "100377_3", b, cta);
            assertThat(t.damagePacketFor(a).initialAmount()).isEqualTo(4);
        }

        // 19. Donnybrook (100576): Anarch [pro] agg hand strike
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_ANARCH, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView db = t.spawnHandCard(t.alice(), "100576");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "100576_2", a, db);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).damageType()).isEqualTo(DamageType.AGGRAVATED);
        }

        // 20. Flames of the Netherworld [DAI] (100741): 1R aggravated
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_DAI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView fotn = t.spawnHandCard(t.alice(), "100741");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            c.setRange(CombatRange.LONG);
            t.playAction(t.alice(), "100741_3", a, fotn);
            t.chooseStrike(t.bob(), StrikeKind.NONE);
            assertThat(t.damagePacketFor(b).damageType()).isEqualTo(DamageType.AGGRAVATED);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(1);
        }
    }

    @Test
    void group2StrikesHalitoLovingProjectileRiposteToreadorVengeanceStillWeaknessWork() {
        // 21. Halito Negro [OBL] (102381): 3R to opposing minion and 2R to opposing retainer
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_OBT_POT, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView ret = t.attachInPlayCard(t.bob(), b, RETAINER_CARD);
            ret.set(Attributes.LIFE, 2);
            CardView hn = t.spawnHandCard(t.alice(), "102381");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "102381_2", a, hn);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(3);
            t.passCombatStep();
            assertThat(ret.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 22. Loving Agony [VAL] (101128): S:CE + unlock + 1 unpreventable post-combat damage
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_VAL, 5);
            a.set(Attributes.LOCKED, true);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView la = t.spawnHandCard(t.alice(), "101128");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "101128_4", a, la);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            t.passCombatStep(); // END_OF_COMBAT -> finishCombat
            assertThat(a.optionalBoolean(Attributes.LOCKED, false)).isFalse();
            assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 1 card cost + 1 unlock
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 1 unpreventable post-combat dmg
        }

        // 23. Projectile [CEL] (101493): ranged weapon undodgeable + limited additional strike
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_OBF, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView gun = t.attachInPlayCard(t.alice(), a, WEAPON_RANGED);
            CardView proj = t.spawnHandCard(t.alice(), "101493");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "101493_2", a, proj, CardTestHarness.Arg.of(Attributes.TARGET_CARD, gun));
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(2);
            assertThat(c.additionalStrikes(a.id())).isEqualTo(1);
        }

        // 24. Riposte [CEL] (101637): round 2+ S:CE + 2 unpreventable post-combat damage at close
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_OBF, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView rip = t.spawnHandCard(t.alice(), "101637");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            c.set(Attributes.COMBAT_ROUND, 2);
            t.playAction(t.alice(), "101637_2", a, rip);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            t.passCombatStep();
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        }

        // 25. Toreador's Bane [MEL] (101991): S:CE continuing bleed vs Toreador
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_MEL, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_TOREADOR, 5);
            CardView tb = t.spawnHandCard(t.alice(), "101991");
            t.game().reconcile();

            CombatView c = t.bleedAndBlock(t.alice(), a, t.bob(), b);
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            t.playAction(t.alice(), "101991_3", a, tb);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(c.continueActionAfterCombat()).isTrue();
        }

        // 26. Vengeance of Samiel [VAL] (102106): melee weapon +2 undodgeable
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_VAL, 5); // Adonai (+1 strength vs Tremere)
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 6);   // Abraham DuSable (Tremere)
            CardView sword = t.attachInPlayCard(t.alice(), a, WEAPON_MELEE); // Bastard Sword: str(2)+1 = 3 dmg
            CardView vos = t.spawnHandCard(t.alice(), "102106");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "102106_3", a, vos, CardTestHarness.Arg.of(Attributes.TARGET_CARD, sword));
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(5);
        }

        // 27. Still the Mortal Flesh [DOM] (101871): burns opposing ally
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_OBT_POT, 5);
            CardView ally = t.spawnAlly(t.bob(), ALLY_ROYALS, 3);
            CardView stmf = t.spawnHandCard(t.alice(), "101871");
            t.game().reconcile();

            t.startCombatAtStep(a, ally, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "101871_3", a, stmf);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            t.passCombatStep(); // damage/end
            t.passCombatStep();
            t.passCombatStep();
            assertThat(ally.region()).isEqualTo(Region.ASH_HEAP);
        }

        // 28. Weakness [QUI] (102163): burns Master: Discipline card & deals 1 damage
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_QUI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView disc = t.attachInPlayCard(t.bob(), b, MASTER_DISC);
            CardView wk = t.spawnHandCard(t.alice(), "102163");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "102163_2", a, wk, CardTestHarness.Arg.of(Attributes.TARGET_CARD, disc));
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(disc.region()).isEqualTo(Region.ASH_HEAP);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(1);
        }
    }

    @Test
    void group3ManeuversPressesRangeEnvDamageAndDecapitateWork() {
        // 29. Brick by Brick [VIS] (100252): sets range to LONG before determine range
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_VIS, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView bbb = t.spawnHandCard(t.alice(), "100252");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "100252_4", a, bbb);
            assertThat(c.range()).isEqualTo(CombatRange.LONG);
            t.passCombatStep();
            assertThat(c.step()).isEqualTo(CombatStep.BEFORE_STRIKES);
        }

        // 30. Chameleon's Colors [SPI] (100321): long range S:CE continues non-bleed action
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_SPI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            b.set(Attributes.INTERCEPT, 1); // Hunt has +1 stealth
            CardView cc = t.spawnHandCard(t.alice(), "100321");
            t.game().reconcile();

            t.enterMinionPhase(t.alice());
            t.chooseAction(t.alice(), StandardGameActions.HUNT, a);
            t.passActionImpulseTo(t.bob());
            t.declareBlock(t.bob(), b);
            t.passAllActionImpulse();
            CombatView c = t.currentCombat();
            c.setRange(CombatRange.LONG);
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            t.playAction(t.alice(), "100321_4", a, cc);
            t.chooseStrike(t.bob(), StrikeKind.NONE);
            assertThat(c.continueActionAfterCombat()).isTrue();
        }

        // 31. Circle (100349): Flight press + grants optional maneuver next round
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_GARGOYLE, 5);
            a.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView cir = t.spawnHandCard(t.alice(), "100349");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.PRESS, t.alice());
            t.playAction(t.alice(), "100349", a, cir);
            t.pressFromCard(t.alice(), a, "100349", "press", PressDirection.CONTINUE);
            t.advanceCombatTo(CombatStep.DETERMINE_RANGE);
            assertThat(c.round()).isEqualTo(2);
            CombatEffectView nextMan = t.findCombatEffect("100349:next_man");
            assertThat(nextMan).isNotNull();
            t.maneuver(t.alice(), nextMan.id(), "maneuver", CombatRange.LONG);
            assertThat(c.range()).isEqualTo(CombatRange.LONG);
        }

        // 32. Crawling Chamber [VIS] (100439): 1R damage during press step
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_VIS, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView cc = t.spawnHandCard(t.alice(), "100439");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "100439_4", a, cc);
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            t.chooseStrike(t.alice(), StrikeKind.DODGE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> PRESS triggers 1R damage -> DAMAGE_RESOLUTION
            assertThat(c.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(1);
        }

        // 33. Dark Steel [OBT][POT] (100495): 2 environmental damage at close range + maneuver to close
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_OBT, 5);
            a.set(Disciplines.POTENCE, DisciplineLevel.SUPERIOR);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView ds = t.spawnHandCard(t.alice(), "100495");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
            t.playAction(t.alice(), "100495_2", a, ds);
            assertThat(t.findCombatEffect("100495:man_close")).isNotNull();
            t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
            t.chooseStrike(t.alice(), StrikeKind.DODGE);
            t.chooseStrike(t.bob(), StrikeKind.DODGE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(2);
        }

        // 34. Quick Meld [PRO] (101530): 2 maneuver grants (free + 1 blood)
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CEL_OBF, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView qm = t.spawnHandCard(t.alice(), "101530");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.DETERMINE_RANGE, t.alice());
            t.playAction(t.alice(), "101530_2", a, qm);
            CombatEffectView eff = t.findCombatEffectByCard(a, "101530");
            assertThat(eff.definition().maneuverGrants()).hasSize(2);
            assertThat(eff.definition().maneuverGrants().get(1).bloodCost()).isEqualTo(1);
        }

        // 35. Swoop (101918): Flight maneuver to close + +1 strength on initial strike only
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_GARGOYLE, 5);
            a.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 4);
            CardView sw = t.spawnHandCard(t.alice(), "101918");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.DETERMINE_RANGE, t.alice());
            c.setRange(CombatRange.LONG);
            int baseStr = c.effectiveStrength(a.id());
            t.playAction(t.alice(), "101918", a, sw);
            assertThat(c.effectiveStrength(a.id())).isEqualTo(baseStr + 1);
            c.set(Attributes.STRIKE_PASS, 1);
            assertThat(c.effectiveStrength(a.id())).isEqualTo(baseStr);
        }

        // 36. Mighty Grapple [POT] (101209): hand strike +1 + optional press to continue
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView mg = t.spawnHandCard(t.alice(), "101209");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "101209_2", a, mg, CardTestHarness.Arg.of(Attributes.TARGET_CARD, ""));
            CombatEffectView eff = t.findCombatEffectByCard(a, "101209");
            assertThat(eff.definition().pressGrants()).hasSize(1);
            assertThat(eff.definition().pressGrants().getFirst().direction()).isEqualTo(PressDirection.CONTINUE);
        }

        // 37. Far Fatuus [CHI] (100702): 2R + unlimited minion-strike prevention this round
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_CHI, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView ff = t.spawnHandCard(t.alice(), "100702");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            c.setRange(CombatRange.LONG);
            t.playAction(t.alice(), "100702_2", a, ff);
            CombatEffectView eff = t.findCombatEffectByCard(a, "100702");
            assertThat(eff.definition().preventionSpecs()).hasSize(1);
            assertThat(eff.definition().preventionSpecs().getFirst().amount()).isEqualTo(Integer.MAX_VALUE);
        }

        // 38. Lead Fist [VIS] (101077): hand strike +2 + 1-blood press to continue
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_VIS, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView lf = t.spawnHandCard(t.alice(), "101077");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "101077_3", a, lf);
            CombatEffectView eff = t.findCombatEffectByCard(a, "101077");
            assertThat(eff.definition().pressGrants().getFirst().bloodCost()).isEqualTo(1);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).initialAmount()).isGreaterThanOrEqualTo(3);
        }

        // 39. Psychic Assault [AUS] (101508): 2R unpreventable for Black Hand vampire
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_BLACK_HAND, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 5);
            CardView pa = t.spawnHandCard(t.alice(), "101508");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "101508_2", a, pa);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(2);
            assertThat(t.damagePacketFor(b).unpreventable()).isTrue();
        }

        // 40. Necrosis [THN] (101268): hand strike +2 + 1 unpreventable press-step damage
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_THN, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 6);
            CardView nec = t.spawnHandCard(t.alice(), "101268");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "101268_3", a, nec);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            t.passCombatStep(); // damage resolution (b: 6 -> 3)
            t.passCombatStep(); // GAIN_ADDITIONAL_STRIKE -> PRESS triggers 1 unpreventable dmg -> b: 3 -> 2
            assertThat(b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        }

        // 41. Brute Force [POT] (100264): delayed replacement + melee weapon +3
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 6);
            CardView sword = t.attachInPlayCard(t.alice(), a, WEAPON_MELEE); // Bastard Sword: str+1 = 2 dmg
            CardView bf = t.spawnHandCard(t.alice(), "100264");
            t.game().reconcile();

            t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
            t.playAction(t.alice(), "100264_2", a, bf, CardTestHarness.Arg.of(Attributes.TARGET_CARD, sword));
            assertThat(t.alice().optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0)).isEqualTo(1);
            t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
            assertThat(t.damagePacketFor(b).initialAmount()).isEqualTo(5);
        }

        // 42. Decapitate [POT] (100511): burns opposing vampire going to torpor
        {
            CardTestHarness t = CardTestHarness.twoPlayer();
            CardView a = t.spawnVampire(t.alice(), VAMP_POT_FOR, 5);
            CardView b = t.spawnVampire(t.bob(), VAMP_THA, 0);
            CardView decap = t.spawnHandCard(t.alice(), "100511");
            t.game().reconcile();

            CombatView c = t.startCombatAtStep(a, b, CombatStep.END_OF_ROUND, t.alice());
            c.recordPendingRegionChange(new PendingRegionChange(
                    b.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
            t.playAction(t.alice(), "100511_2", a, decap);
            t.passCombatStep(); // END_OF_ROUND -> END_OF_COMBAT
            t.passCombatStep(); // finishCombat -> burns b
            assertThat(b.region()).isEqualTo(Region.ASH_HEAP);
        }
    }
}
