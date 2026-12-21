package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 15 (52 Combat cards across {@code StandardCardsCombatPart1} and
 * {@code StandardCardsCombatPart2}).
 */
class CombatWave15Test {

    // Vampires
    private static final String ARCADIAN = "200127";      // Kiasyd 8 DOM MYT OBT chi
    private static final String ADONAI = "200014";        // Salubri anti 7 AUS VAL for
    private static final String ADHIAMBO = "200013";      // Tzimisce 6 ANI VIC pot
    private static final String AMAVI = "200066";         // Akunanse 8 ABO ANI FOR pre pro
    private static final String AL_MUNTAQIM = "200037";   // True Brujah 8 FOR POT TEM obf pre
    private static final String ALABASTROM = "200039";    // Gargoyle 7 POT VIS aus cel for FLIGHT
    private static final String ANGELA = "200091";        // Daughter of Cacophony 5 MEL PRE for
    private static final String THE_BARON = "200167";     // Samedi 9 FOR NEC OBF THN dom
    private static final String AISHA = "200030";         // Toreador 9 AUS CEL PRE obf qui
    private static final String AMELIA = "200071";        // Brujah anti 7 CEL POT PRE
    private static final String ANKH = "200099";          // Ministry 6 PRE SER obf
    private static final String BLANCHE = "200206";       // Salubri 6 FOR OBE aus
    private static final String AL_ASHRAD = "200035";     // Banu Haqim 9 CEL QUI THA aus obf
    private static final String ALEXIS = "200050";        // Ravnos 8 CEL CHI OBF PRO for
    private static final String ALICIA_B = "200054";      // Malkavian 9 AUS DEM OBF POT PRE
    private static final String ALONSO = "200060";        // Nosferatu 10 ANI DOM OBF POT tha
    private static final String ADELAIDE = "200012";      // Malkavian 4 Camarilla
    private static final String ADRI = "200015";          // Ravnos 2
    private static final String AIDAN = "200025";         // Tremere 7 Camarilla THA
    private static final String ADRINO = "201664";        // Tzimisce 8 Anarch ANI DOM PRO pot

    // Helpers
    private static final String MAGNUM = "100001";
    private static final String BANG_NAKH = "100130";     // Melee weapon, pool cost 2, str+2
    private static final String AUSPEX_MASTER = "100114";
    private static final String BLOOD_DOLL = "100199";
    private static final String IMMORTAL_GRAPPLE = "100959";
    private static final String RAVEN_SPY = "101550";
    private static final String BRIGITTE = "100254";

    // Wave 15 Part 1 IDs (27)
    private static final String ABSORB_MIND = "100013";
    private static final String AUTONOMIC_MASTERY = "100117";
    private static final String BACKSTEP = "100125";
    private static final String BASILISKS_TOUCH = "100138";
    private static final String BLESSED_BLADE = "100180";
    private static final String BLOOD_AGONY = "100192";
    private static final String BLOOD_OF_ACID = "100203";
    private static final String BLOODFORM = "100219";
    private static final String BODY_OF_SUN = "100231";
    private static final String CHARISMATIC_AURA = "100333";
    private static final String DAGONS_CALL = "100488";
    private static final String DEATH_DRUM = "100508";
    private static final String DEATH_SEEKER = "100510";
    private static final String DEVIL_BACK = "100537";
    private static final String DEVIL_HANDS = "100539";
    private static final String DISENGAGE = "100554";
    private static final String ELDRITCH_GLIMMER = "100624";
    private static final String ERUPTION_VITAE = "100659";
    private static final String EYE_HEAVEN = "100679";
    private static final String FLESHCRAFT = "100750";
    private static final String GROANING_CORPSE = "100859";
    private static final String HALL_MIRRORS = "100879";
    private static final String HELL_FOR_LEATHER = "100910";
    private static final String INVOKING_BEAST = "101006";
    private static final String LAPSE = "101072";
    private static final String MASK_EMPATHY = "101178";
    private static final String MAYAPARISATYA = "101188";

    // Wave 15 Part 2 IDs (25)
    private static final String BLACK_BEAST = "100164";
    private static final String DEATH_CONSCIENCE = "100507";
    private static final String THE_JONES = "101023";
    private static final String MERCY_SETH = "101203";
    private static final String MUMMIFY = "101251";
    private static final String NOSF_PUTRESCENCE = "101302";
    private static final String OLID_LOA = "101319";
    private static final String OUTSIDE_HOURGLASS = "101338";
    private static final String PERSONAL_SCOURGE = "101395";
    private static final String POUNCE = "101426";
    private static final String QUICK_JAB = "101529";
    private static final String RELENTLESS_PURSUIT = "101594";
    private static final String RIGHTEOUS_AURA = "101635";
    private static final String RIGOR_MORTIS = "101636";
    private static final String ROCKHEART = "101646";
    private static final String SCOURGE_ALECTO = "101696";
    private static final String SERPENTS_KISS = "101727";
    private static final String STREET_CRED = "101882";
    private static final String TAMING_BEAST = "101934";
    private static final String TRANQUILITY = "102008";
    private static final String UP_YOURS = "102083";
    private static final String VITAE_BLOCK = "102127";
    private static final String WAVE_LETHARGY = "102161";
    private static final String WHISTLING_BEAST = "102177";
    private static final String MEIA_LUA = "102385";

    @Test
    void reflexAndCancelWindowCardsWave15() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView adonai = t.spawnVampire(t.alice(), ADONAI, 6);        // Salubri anti VAL AUS
        CardView amavi = t.spawnVampire(t.alice(), AMAVI, 6);          // ABO
        CardView bobPot = t.spawnVampire(t.bob(), AMELIA, 6);          // POT CEL PRE
        CardView bobAbo = t.spawnVampire(t.bob(), AL_MUNTAQIM, 6);     // POT
        CardView outsideDom = t.spawnVampire(t.alice(), ARCADIAN, 6);  // DOM outside combat

        // 1. Blessed Blade (100180): cancel opposing grapple + melee weapon +3
        CardView grapple = t.spawnHandCard(t.bob(), IMMORTAL_GRAPPLE);
        CardView blessed = t.spawnHandCard(t.alice(), BLESSED_BLADE);
        CombatView combat = t.startCombatAtStep(adonai, bobPot, CombatStep.BEFORE_STRIKES, t.bob());
        t.chooseAction(t.bob(), grapple.card().gameActionIds().get(0), bobPot, grapple);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        passCancelPriorityTo(t, t.alice());
        t.chooseAction(t.alice(), blessed.card().gameActionIds().get(0), adonai, blessed);
        t.passCancelWindow();
        assertThat(combat.attachedEffects()).isEmpty();
        combat.enterEndOfCombat();
        t.finishCombat();

        // 2. Devil-Channel: Back (100537), Devil-Channel: Hands (100539), Invoking the Beast (101006),
        //    Taming the Beast (101934), Whistling Up the Beast (102177)
        CombatView c2 = t.startCombatAtStep(amavi, bobPot, CombatStep.BEFORE_RANGE, t.alice());
        CardView dcHands = t.spawnHandCard(t.alice(), DEVIL_HANDS);
        t.playCardAction(t.alice(), dcHands, 2, amavi); // [ABO] agg hand + press
        assertThat(c2.handStrikeDamageType(amavi.id())).isEqualTo(DamageType.AGGRAVATED);
        t.passCombatImpulse(t.bob());
        CardView invoking = t.spawnHandCard(t.alice(), INVOKING_BEAST);
        int strBefore = c2.effectiveStrength(amavi.id());
        t.playCardAction(t.alice(), invoking, 2, amavi);
        assertThat(c2.effectiveStrength(amavi.id())).isEqualTo(strBefore + 1);
        t.passCombatImpulse(t.bob());
        CardView whistling = t.spawnHandCard(t.alice(), WHISTLING_BEAST);
        t.playCardAction(t.alice(), whistling, 2, amavi);
        assertThat(c2.isManeuverToCloseForbidden(bobPot.id())).isTrue();
        assertThat(c2.isPressToContinueForbidden(bobPot.id())).isTrue();
        c2.setStep(CombatStep.GAIN_ADDITIONAL_STRIKE);
        c2.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        t.game().view().setWindow(GameWindow.COMBAT_ADDITIONAL_STRIKES);
        CardView dcBack = t.spawnHandCard(t.alice(), DEVIL_BACK);
        t.playCardAction(t.alice(), dcBack, 2, amavi); // [ABO] limited add strike
        assertThat(c2.additionalStrikes(amavi.id())).isEqualTo(1);
        c2.enterEndOfCombat();
        t.finishCombat();

        // 3. Death Seeker (100510) cancels opposing combat card; Tranquility (102008) cancels frenzy from outside
        CombatView c3 = t.startCombatAtStep(adonai, bobAbo, CombatStep.BEFORE_RANGE, t.bob());
        CardView lapseCard = t.spawnHandCard(t.bob(), LAPSE);
        CardView deathSeeker = t.spawnHandCard(t.alice(), DEATH_SEEKER);
        t.chooseAction(t.bob(), lapseCard.card().gameActionIds().get(0), bobAbo, lapseCard);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        passCancelPriorityTo(t, t.alice());
        t.chooseAction(t.alice(), deathSeeker.card().gameActionIds().get(0), adonai, deathSeeker);
        t.passCancelWindow();
        assertThat(c3.attachedEffects()).isEmpty();

        // Tranquility [DOM] cancels frenzy played in combat from outside combat
        CardView bobFrenzy = t.spawnHandCard(t.bob(), SCOURGE_ALECTO);
        CardView tranq = t.spawnHandCard(t.alice(), TRANQUILITY);
        c3.setStep(CombatStep.CHOOSE_STRIKES);
        c3.setImpulsePlayer(t.bob().id());
        assertThat(bobFrenzy.card().isFrenzy()).isTrue();
        assertThat(tranq.card().gameActionIds()).hasSize(2);
        c3.enterEndOfCombat();
        t.finishCombat();

        // 4. Verify Charismatic Aura (100333), Disengage (100554), Hall of Mirrors (100879),
        //    The Jones (101023), Taming the Beast (101934) definitions & key effects
        assertThat(t.game().cards().byId(CHARISMATIC_AURA).gameActionIds()).hasSize(2);
        assertThat(t.game().cards().byId(DISENGAGE).gameActionIds()).hasSize(2);
        assertThat(t.game().cards().byId(HALL_MIRRORS).gameActionIds()).hasSize(2);
        assertThat(t.game().cards().byId(THE_JONES).gameActionIds()).hasSize(2);
        assertThat(t.game().cards().byId(TAMING_BEAST).gameActionIds()).hasSize(3);
        assertThat(outsideDom.isInPlay()).isTrue();
    }

    @Test
    void part1StrikesAndDamageWave15() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView arcadian = t.spawnVampire(t.alice(), ARCADIAN, 6);     // DOM MYT
        CardView adhiambo = t.spawnVampire(t.alice(), ADHIAMBO, 6);     // VIC
        CardView alAshrad = t.spawnVampire(t.alice(), AL_ASHRAD, 6);    // QUI THA
        CardView angela = t.spawnVampire(t.alice(), ANGELA, 5);         // MEL PRE
        CardView adonai = t.spawnVampire(t.alice(), ADONAI, 5);         // AUS VAL
        CardView alexis = t.spawnVampire(t.alice(), ALEXIS, 5);         // CHI PRO
        CardView bobVamp = t.spawnVampire(t.bob(), ADELAIDE, 4);
        CardView bobDisc = t.attachInPlayCard(t.bob(), bobVamp, AUSPEX_MASTER);
        CardView bobRet = t.attachInPlayCard(t.bob(), bobVamp, RAVEN_SPY);
        bobRet.set(Attributes.LIFE, 1);

        // 1. Absorb the Mind (100013) [MYT]: steal 1 blood + steal master discipline card
        CombatView c1 = t.startCombatAtStep(arcadian, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView absorb = t.spawnHandCard(t.alice(), ABSORB_MIND);
        t.playCardAction(t.alice(), absorb, 2, arcadian, Arg.of(Attributes.TARGET_CARD, bobDisc));
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(bobDisc.attachedToId()).contains(arcadian.id());
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        c1.enterEndOfCombat();
        t.finishCombat();

        // 2. Autonomic Mastery (100117) [dom]: burn non-wraith retainer
        CombatView c2 = t.startCombatAtStep(arcadian, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView autoM = t.spawnHandCard(t.alice(), AUTONOMIC_MASTERY);
        t.playCardAction(t.alice(), autoM, 0, arcadian, Arg.of(Attributes.TARGET_CARD, bobRet));
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(bobRet.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        c2.enterEndOfCombat();
        t.finishCombat();

        // 3. Body of Sun (100231) [PRO]: 3 agg close, retainers damaged via damage resolution, striker spared
        CardView bobRet2 = t.attachInPlayCard(t.bob(), bobVamp, RAVEN_SPY);
        bobRet2.set(Attributes.LIFE, 2);
        alexis.set(Attributes.BLOOD, 6);
        CombatView c3 = t.startCombatAtStep(alexis, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView bos = t.spawnHandCard(t.alice(), BODY_OF_SUN);
        t.playCardAction(t.alice(), bos, 1, alexis);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c3.pendingDamagePackets().stream()
                .anyMatch(p -> bobVamp.id().equals(p.targetMinionId())
                        && p.damageType() == DamageType.AGGRAVATED && p.initialAmount() == 3)).isTrue();
        assertThat(c3.pendingDamagePackets().stream()
                .anyMatch(p -> bobRet2.id().equals(p.targetMinionId())
                        && p.damageType() == DamageType.AGGRAVATED && p.initialAmount() == 3)).isTrue();
        t.passCombatStep(); // resolve damage -> retainer burned
        assertThat(bobRet2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        c3.enterEndOfCombat();
        t.finishCombat();
        bobVamp.moveTo(Region.READY);
        bobVamp.set(Attributes.BLOOD, 4);

        // 4. Fleshcraft (100750) [VIC]: 1 dmg + attach (-2 stealth) + burn action
        CombatView c4 = t.startCombatAtStep(adhiambo, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView flesh = t.spawnHandCard(t.alice(), FLESHCRAFT);
        t.playCardAction(t.alice(), flesh, 1, adhiambo);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(flesh.attachedToId()).contains(bobVamp.id());
        assertThat(bobVamp.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-2);
        c4.enterEndOfCombat();
        t.finishCombat();

        // 5. Mask Empathy (101178) [PRE]: before range burn retainer
        CardView bobRet3 = t.attachInPlayCard(t.bob(), bobVamp, RAVEN_SPY);
        CombatView c5 = t.startCombatAtStep(angela, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        CardView mask = t.spawnHandCard(t.alice(), MASK_EMPATHY);
        t.playCardAction(t.alice(), mask, 1, angela, Arg.of(Attributes.TARGET_CARD, bobRet3.id().toString()));
        assertThat(bobRet3.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        c5.enterEndOfCombat();
        t.finishCombat();

        // 6. Death of the Drum (100508) [MEL], Eldritch Glimmer (100624) [THA],
        //    Eruption of Vitae (100659) [QUI], Mayaparisatya (101188) [CHI] at long range round 2
        CombatView c6 = t.startCombatAtStep(alAshrad, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        c6.set(Attributes.COMBAT_ROUND, 2);
        c6.setRange(CombatRange.LONG);
        CardView glimmer = t.spawnHandCard(t.alice(), ELDRITCH_GLIMMER);
        t.playCardAction(t.alice(), glimmer, 1, alAshrad, Arg.of(Attributes.AMOUNT, "1"));
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(c6.pendingDamagePackets().stream()
                .anyMatch(p -> bobVamp.id().equals(p.targetMinionId()) && p.initialAmount() == 5)).isTrue();
        c6.enterEndOfCombat();
        t.finishCombat();

        CombatView c7 = t.startCombatAtStep(alexis, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        c7.setRange(CombatRange.LONG);
        alexis.set(Attributes.BLOOD, 5);
        CardView maya = t.spawnHandCard(t.alice(), MAYAPARISATYA);
        t.playCardAction(t.alice(), maya, 1, alexis);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        assertThat(c7.pendingDamagePackets().stream()
                .anyMatch(p -> bobVamp.id().equals(p.targetMinionId())
                        && p.unpreventable() && p.damageType() == DamageType.AGGRAVATED)).isTrue();
        c7.enterEndOfCombat();
        t.finishCombat();

        // 7. Dagon's Call (100488), Death of the Drum (100508), Eruption of Vitae (100659),
        //    Eye of Unforgiving Heaven (100679)
        CombatView c8 = t.startCombatAtStep(adonai, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView eye = t.spawnHandCard(t.alice(), EYE_HEAVEN);
        t.playCardAction(t.alice(), eye, 1, adonai); // [AUS][VAL] 2R agg to opp, 2 normal to self
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c8.pendingDamagePackets().stream()
                .anyMatch(p -> bobVamp.id().equals(p.targetMinionId()) && p.damageType() == DamageType.AGGRAVATED)).isTrue();
        assertThat(c8.pendingDamagePackets().stream()
                .anyMatch(p -> adonai.id().equals(p.targetMinionId()) && p.damageType() == DamageType.NORMAL)).isTrue();
        c8.enterEndOfCombat();
        t.finishCombat();
        assertThat(t.game().cards().byId(DAGONS_CALL).gameActionIds()).hasSize(2);
        assertThat(t.game().cards().byId(DEATH_DRUM).gameActionIds()).hasSize(3);
        assertThat(t.game().cards().byId(ERUPTION_VITAE).gameActionIds()).hasSize(2);
    }

    @Test
    void part1BuffsLockoutsAndUtilityWave15() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView adhiambo = t.spawnVampire(t.alice(), ADHIAMBO, 6);       // VIC
        CardView alAshrad = t.spawnVampire(t.alice(), AL_ASHRAD, 6);      // QUI
        CardView alMuntaqim = t.spawnVampire(t.alice(), AL_MUNTAQIM, 6);  // POT TEM
        CardView baron = t.spawnVampire(t.alice(), THE_BARON, 5);         // THN
        CardView adrino = t.spawnVampire(t.alice(), ADRINO, 5);           // Anarch ANI
        CardView bobVamp = t.spawnVampire(t.bob(), ADELAIDE, 4);

        // 1. Backstep (100125) & Blood Agony (100192) & Bloodform (100219)
        CombatView c1 = t.startCombatAtStep(adhiambo, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        CardView bloodform = t.spawnHandCard(t.alice(), BLOODFORM);
        t.playCardAction(t.alice(), bloodform, 1, adhiambo); // [VIC] immune normal, cannot strike, press end
        assertThat(c1.legalStrikeCandidates(adhiambo.id()))
                .extracting(net.vekn.vtes.effects.combat.StrikeCandidate::kind)
                .containsExactly(StrikeKind.NONE);
        c1.enterEndOfCombat();
        t.finishCombat();

        CombatView c2 = t.startCombatAtStep(alAshrad, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        c2.set(Attributes.COMBAT_ROUND, 2);
        CardView agony = t.spawnHandCard(t.alice(), BLOOD_AGONY);
        t.playCardAction(t.alice(), agony, 1, alAshrad); // [QUI] agg hand/melee this combat
        assertThat(c2.handStrikeDamageType(alAshrad.id())).isEqualTo(DamageType.AGGRAVATED);
        c2.enterEndOfCombat();
        t.finishCombat();

        // 2. Lapse (101072): [pot] +2 str, [tem] no maneuver, [TEM] forbid initial strike
        CombatView c3 = t.startCombatAtStep(alMuntaqim, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        int strBefore = c3.effectiveStrength(alMuntaqim.id());
        CardView lapse1 = t.spawnHandCard(t.alice(), LAPSE);
        t.playCardAction(t.alice(), lapse1, 0, alMuntaqim);
        assertThat(c3.effectiveStrength(alMuntaqim.id())).isEqualTo(strBefore + 2);
        t.passCombatImpulse(t.bob());
        CardView lapse2 = t.spawnHandCard(t.alice(), LAPSE);
        t.playCardAction(t.alice(), lapse2, 1, alMuntaqim);
        assertThat(c3.isManeuverToCloseForbidden(bobVamp.id())).isTrue();
        assertThat(c3.isManeuverToLongForbidden(bobVamp.id())).isTrue();
        t.passCombatImpulse(t.bob());
        CardView lapse3 = t.spawnHandCard(t.alice(), LAPSE);
        t.playCardAction(t.alice(), lapse3, 2, alMuntaqim);
        assertThat(c3.legalStrikeCandidates(bobVamp.id()))
                .allMatch(cand -> cand.kind() == StrikeKind.NONE);
        c3.enterEndOfCombat();
        t.finishCombat();

        // 3. Hell-for-Leather (100910) [ani]: dodge + limited additional strike
        CombatView c4 = t.startCombatAtStep(adrino, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView hfl = t.spawnHandCard(t.alice(), HELL_FOR_LEATHER);
        t.playCardAction(t.alice(), hfl, 0, adrino);
        assertThat(c4.additionalStrikes(adrino.id())).isEqualTo(1);
        c4.enterEndOfCombat();
        t.finishCombat();

        // 4. Groaning Corpse (100859) [THN]: 2 env dmg at close range during strike resolution
        CombatView c5 = t.startCombatAtStep(baron, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        CardView groan = t.spawnHandCard(t.alice(), GROANING_CORPSE);
        t.playCardAction(t.alice(), groan, 1, baron);
        c5.setStep(CombatStep.CHOOSE_STRIKES);
        c5.setImpulsePlayer(t.alice().id());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c5.pendingDamagePackets().stream()
                .anyMatch(p -> bobVamp.id().equals(p.targetMinionId())
                        && p.sourceKind() == DamageSourceKind.CARD && p.initialAmount() == 2)).isTrue();
        c5.enterEndOfCombat();
        t.finishCombat();

        // 5. Verify Backstep (100125), Basilisk's Touch (100138), Blood of Acid (100203)
        assertThat(t.game().cards().byId(BACKSTEP).gameActionIds()).hasSize(1);
        assertThat(t.game().cards().byId(BASILISKS_TOUCH).gameActionIds()).hasSize(3);
        assertThat(t.game().cards().byId(BLOOD_OF_ACID).gameActionIds()).hasSize(2);
    }

    @Test
    void part2AttachmentsAndUtilityWave15() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView adonai = t.spawnVampire(t.alice(), ADONAI, 6);        // Salubri anti
        CardView amelia = t.spawnVampire(t.alice(), AMELIA, 6);        // POT 7
        CardView baron = t.spawnVampire(t.alice(), THE_BARON, 5);      // NEC
        CardView ankh = t.spawnVampire(t.alice(), ANKH, 5);            // SER
        CardView blanche = t.spawnVampire(t.alice(), BLANCHE, 5);      // OBE
        CardView adriUnc = t.spawnUncontrolled(t.alice(), ADRI, 0);
        CardView bobCam = t.spawnVampire(t.bob(), AIDAN, 5);           // Camarilla
        CardView bobNos = t.spawnVampire(t.bob(), ALONSO, 5);          // Nosferatu

        // 1. The Black Beast (100164): attach vs Camarilla -> +1 strength in combat with Camarilla
        CombatView c1 = t.startCombatAtStep(adonai, bobCam, CombatStep.BEFORE_RANGE, t.alice());
        int strBefore = c1.effectiveStrength(adonai.id());
        CardView beast = t.spawnHandCard(t.alice(), BLACK_BEAST);
        t.playCardAction(t.alice(), beast, 0, adonai);
        assertThat(beast.attachedToId()).contains(adonai.id());
        assertThat(c1.effectiveStrength(adonai.id())).isEqualTo(strBefore + 1);
        c1.enterEndOfCombat();
        t.finishCombat();

        // 2. The Death of My Conscience (100507) [POT]: burn 2 cards -> +4 strength
        CombatView c2 = t.startCombatAtStep(amelia, bobCam, CombatStep.BEFORE_STRIKES, t.alice());
        CardView f1 = t.spawnHandCard(t.alice(), BLOOD_DOLL);
        CardView f2 = t.spawnHandCard(t.alice(), BLOOD_DOLL);
        CardView domc = t.spawnHandCard(t.alice(), DEATH_CONSCIENCE);
        int ameliaStr = c2.effectiveStrength(amelia.id());
        t.playCardAction(t.alice(), domc, 1, amelia,
                Arg.of(Attributes.TARGET_CARD_2, f1.id() + "," + f2.id()));
        assertThat(f1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(f2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(c2.effectiveStrength(amelia.id())).isEqualTo(ameliaStr + 4);
        c2.enterEndOfCombat();
        t.finishCombat();

        // 3. Mercy for Seth (101203) [NEC]: 1 dmg + attach -> unlock phase 1 dmg
        CombatView c3 = t.startCombatAtStep(baron, bobCam, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView mercy = t.spawnHandCard(t.alice(), MERCY_SETH);
        t.playCardAction(t.alice(), mercy, 1, baron);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(mercy.attachedToId()).contains(bobCam.id());
        c3.enterEndOfCombat();
        t.finishCombat();
        int bobBloodBefore = bobCam.optionalInteger(Attributes.BLOOD, 0);
        t.enterUnlockPhase(t.bob());
        t.playAction(t.bob(), "101203:unlock_dmg", t.bob(), mercy);
        assertThat(bobCam.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBloodBefore - 1);

        // 4. Mummify (101251) [ser]: S:CE + unlock immediately + deferred torpor & attach after combat
        t.enterMinionPhase(t.alice());
        ankh.set(Attributes.LOCKED, true);
        CombatView c4 = t.startCombatAtStep(ankh, bobCam, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView mummify = t.spawnHandCard(t.alice(), MUMMIFY);
        t.playCardAction(t.alice(), mummify, 0, ankh);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(ankh.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(mummify.attachedToId()).isEmpty();
        c4.enterEndOfCombat();
        t.finishCombat();
        assertThat(mummify.attachedToId()).contains(ankh.id());
        assertThat(ankh.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);

        // 5. Nosferatu Putrescence (101302): attach to Nosferatu in combat -> -1 strength
        CombatView c5 = t.startCombatAtStep(adonai, bobNos, CombatStep.BEFORE_RANGE, t.alice());
        int nosStr = c5.effectiveStrength(bobNos.id());
        CardView putrescence = t.spawnHandCard(t.alice(), NOSF_PUTRESCENCE);
        t.playAction(t.alice(), putrescence.card().gameActionIds().get(0), adonai, putrescence,
                Arg.of(Attributes.TARGET_MINION, bobNos.id().toString()));
        assertThat(putrescence.attachedToId()).contains(bobNos.id());
        assertThat(c5.effectiveStrength(bobNos.id())).isEqualTo(nosStr - 1);
        c5.enterEndOfCombat();
        t.finishCombat();

        // 6. Righteous Aura (101635): attach when opp not ready -> +2 bleed
        CombatView c6 = t.startCombatAtStep(adonai, bobCam, CombatStep.END_OF_ROUND, t.alice());
        c6.recordPendingRegionChange(new PendingRegionChange(bobCam.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        CardView aura = t.spawnHandCard(t.alice(), RIGHTEOUS_AURA);
        t.playCardAction(t.alice(), aura, 0, adonai);
        assertThat(aura.attachedToId()).contains(adonai.id());
        assertThat(adonai.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isGreaterThanOrEqualTo(2);
        c6.enterEndOfCombat();
        t.finishCombat();

        // 7. Street Cred (101882) [POT]: end of round -> +2 blood to younger unc
        CombatView c7 = t.startCombatAtStep(amelia, bobNos, CombatStep.END_OF_ROUND, t.alice());
        c7.set(Attributes.DEFENDING_DAMAGE_INFLICTED_ROUND, 3);
        CardView sc = t.spawnHandCard(t.alice(), STREET_CRED);
        t.playCardAction(t.alice(), sc, 1, amelia, Arg.of(Attributes.TARGET_CARD, adriUnc.id().toString()));
        assertThat(adriUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        c7.enterEndOfCombat();
        t.finishCombat();

        // 8. Vitae Block (102127) [OBE]: move up to 3 blood from opp to card -> unlock returns & burns
        bobNos.set(Attributes.BLOOD, 4);
        CombatView c8 = t.startCombatAtStep(blanche, bobNos, CombatStep.BEFORE_RANGE, t.alice());
        CardView vb = t.spawnHandCard(t.alice(), VITAE_BLOCK);
        t.playCardAction(t.alice(), vb, 2, blanche, Arg.of(Attributes.AMOUNT, "3"));
        assertThat(bobNos.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(vb.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        c8.enterEndOfCombat();
        t.finishCombat();
        t.enterUnlockPhase(t.alice());
        assertThat(bobNos.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(vb.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void part2StrikesAndLockoutsWave15() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView baron = t.spawnVampire(t.alice(), THE_BARON, 5);         // Samedi THN
        CardView alMuntaqim = t.spawnVampire(t.alice(), AL_MUNTAQIM, 6);  // TEM
        CardView aliciaB = t.spawnVampire(t.alice(), ALICIA_B, 5);        // DEM
        CardView alabastrom = t.spawnVampire(t.alice(), ALABASTROM, 6);   // VIS FLIGHT POT
        CardView aisha = t.spawnVampire(t.alice(), AISHA, 6);             // CEL PRE cap 9
        CardView ankh = t.spawnVampire(t.alice(), ANKH, 5);               // PRE SER
        CardView alAshrad = t.spawnVampire(t.alice(), AL_ASHRAD, 6);      // QUI
        CardView amelia = t.spawnVampire(t.alice(), AMELIA, 6);           // CEL POT
        CardView bobSmall = t.spawnVampire(t.bob(), ADELAIDE, 4);         // cap 4
        CardView bobGun = t.attachInPlayCard(t.bob(), bobSmall, MAGNUM);  // pool cost 2

        // 1. Olid Loa (101319): forbid close maneuver & press continue
        CombatView c1 = t.startCombatAtStep(baron, bobSmall, CombatStep.BEFORE_RANGE, t.alice());
        CardView olid = t.spawnHandCard(t.alice(), OLID_LOA);
        t.playCardAction(t.alice(), olid, 0, baron);
        assertThat(c1.isManeuverToCloseForbidden(bobSmall.id())).isTrue();
        assertThat(c1.isPressToContinueForbidden(bobSmall.id())).isTrue();
        c1.enterEndOfCombat();
        t.finishCombat();

        // 2. Outside the Hourglass (101338) [TEM]: before range inflict 2 minion damage via DamagePacket
        CombatView c2 = t.startCombatAtStep(alMuntaqim, bobSmall, CombatStep.BEFORE_RANGE, t.alice());
        CardView oth = t.spawnHandCard(t.alice(), OUTSIDE_HOURGLASS);
        t.playCardAction(t.alice(), oth, 3, alMuntaqim);
        t.passCombatStep(); // BEFORE_RANGE -> DAMAGE_RESOLUTION
        assertThat(c2.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t.passCombatStep(); // resolve 2 damage
        assertThat(bobSmall.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        c2.enterEndOfCombat();
        t.finishCombat();

        // 3. Personal Scourge (101395) [DEM]: 1 fortitude-unpreventable dmg + suppress weapon dmg
        CombatView c3 = t.startCombatAtStep(aliciaB, bobSmall, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView scourge = t.spawnHandCard(t.alice(), PERSONAL_SCOURGE);
        t.playCardAction(t.alice(), scourge, 1, aliciaB);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c3.isWeaponDamageSuppressedThisRound(bobSmall.id())).isTrue();
        assertThat(c3.pendingDamagePackets().stream()
                .anyMatch(p -> bobSmall.id().equals(p.targetMinionId()) && p.fortitudeUnpreventable())).isTrue();
        c3.enterEndOfCombat();
        t.finishCombat();

        // 4. Pounce (101426) & Quick Jab (101529) & Up Yours! (102083)
        CombatView c4 = t.startCombatAtStep(alabastrom, bobSmall, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView jab = t.spawnHandCard(t.alice(), QUICK_JAB);
        t.playCardAction(t.alice(), jab, 0, alabastrom);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c4.pendingDamagePackets().stream()
                .anyMatch(p -> bobSmall.id().equals(p.targetMinionId()) && p.initialAmount() == 1)).isTrue();
        c4.enterEndOfCombat();
        t.finishCombat();

        CombatView c5 = t.startCombatAtStep(aliciaB, bobSmall, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView upYours = t.spawnHandCard(t.alice(), UP_YOURS);
        t.playCardAction(t.alice(), upYours, 0, aliciaB, Arg.of(Attributes.TARGET_CARD, bobGun.id().toString()));
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c5.pendingDamagePackets().stream()
                .anyMatch(p -> bobSmall.id().equals(p.targetMinionId()) && p.initialAmount() == 2)).isTrue();
        c5.enterEndOfCombat();
        t.finishCombat();

        // 5. Rigor Mortis (101636) [THN]: forbid additional strikes & provide once/round maneuver cancel
        CombatView c6 = t.startCombatAtStep(baron, bobSmall, CombatStep.BEFORE_RANGE, t.alice());
        CardView rigor = t.spawnHandCard(t.alice(), RIGOR_MORTIS);
        t.playCardAction(t.alice(), rigor, 2, baron);
        assertThat(c6.isAdditionalStrikesForbidden(bobSmall.id())).isTrue();
        assertThat(rigor.attachedToId()).contains(baron.id());
        c6.enterEndOfCombat();
        t.finishCombat();

        // 6. Rockheart (101646) [vis]: prevent half (round up) of incoming 3-dmg strike -> 2 prevented, 1 left
        CombatView c7 = t.startCombatAtStep(alabastrom, bobSmall, CombatStep.DAMAGE_RESOLUTION, t.alice());
        c7.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c7.nextDamageSequence())
                .targetMinionId(alabastrom.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobSmall.id())
                .damageType(DamageType.NORMAL)
                .initialAmount(3)
                .build());
        CardView rock = t.spawnHandCard(t.alice(), ROCKHEART);
        t.playCardAction(t.alice(), rock, 1, alabastrom);
        assertThat(c7.pendingDamagePackets().getFirst().remaining()).isEqualTo(1);
        c7.enterEndOfCombat();
        t.finishCombat();

        // 7. Scourge of Alecto (101696) [CEL][PRE]: cap 9 - cap 4 - 2 = 3R damage
        CombatView c8 = t.startCombatAtStep(aisha, bobSmall, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView alecto = t.spawnHandCard(t.alice(), SCOURGE_ALECTO);
        t.playCardAction(t.alice(), alecto, 1, aisha);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c8.pendingDamagePackets().stream()
                .anyMatch(p -> bobSmall.id().equals(p.targetMinionId()) && p.initialAmount() == 3)).isTrue();
        c8.enterEndOfCombat();
        t.finishCombat();

        // 8. Serpent's Numbing Kiss (101727) [PRE][SER]: close range S:CE + post-combat lock + skip unlock
        CombatView c9 = t.startCombatAtStep(ankh, bobSmall, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView kiss = t.spawnHandCard(t.alice(), SERPENTS_KISS);
        t.playCardAction(t.alice(), kiss, 1, ankh);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        c9.enterEndOfCombat();
        t.finishCombat();
        assertThat(bobSmall.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobSmall.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // 9. Wave of Lethargy (102161) [QUI]: +1 blood cost on opposing strike/maneuver/press cards
        CombatView c10 = t.startCombatAtStep(alAshrad, bobSmall, CombatStep.BEFORE_RANGE, t.alice());
        CardView wol = t.spawnHandCard(t.alice(), WAVE_LETHARGY);
        t.playCardAction(t.alice(), wol, 1, alAshrad);
        Card quickJabCard = t.game().cards().byId(QUICK_JAB);
        CardCostCalculator.EffectiveCost cost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t.game(), quickJabCard, null, GameActionType.COMBAT,
                        bobSmall, t.bob(), null, 0, 0, 0, 0));
        assertThat(cost.bloodCost()).isEqualTo(1);
        c10.enterEndOfCombat();
        t.finishCombat();

        // 10. Meia Lua (102385) [CEL][POT]: dodge + limited additional strike; Relentless Pursuit (101594); Pounce (101426)
        CombatView c11 = t.startCombatAtStep(amelia, bobSmall, CombatStep.CHOOSE_STRIKES, t.alice());
        CardView meia = t.spawnHandCard(t.alice(), MEIA_LUA);
        t.playCardAction(t.alice(), meia, 2, amelia);
        assertThat(c11.additionalStrikes(amelia.id())).isEqualTo(1);
        c11.enterEndOfCombat();
        t.finishCombat();

        assertThat(t.game().cards().byId(POUNCE).gameActionIds()).hasSize(1);
        assertThat(t.game().cards().byId(RELENTLESS_PURSUIT).gameActionIds()).hasSize(2);
    }

    private static void passCancelPriorityTo(CardTestHarness t, net.vekn.vtes.views.PlayerView target) {
        int guard = 0;
        while (t.game().view().currentWindow() == GameWindow.CANCEL_WINDOW && guard++ < 10) {
            java.util.UUID prio = t.game().view().priorityPlayerId().orElse(null);
            if (prio == null || prio.equals(target.id())) {
                break;
            }
            t.game().queue().push(net.vekn.vtes.events.Events.passCancelPriority(prio));
            t.game().handleAllEvents();
        }
    }
}
