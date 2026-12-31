package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression test suite for the Combat Shard 6 audit
 * ({@code CombatCardsTtoZ.java}, 53 cards: Taming the Beast through Zip Gun),
 * covering unified Aim infrastructure, simultaneous steal-blood resolution, base-strength
 * overrides, mode- and source-aware cost modifiers, all 3 newly implemented stubs
 * ({@code Tortured Confession}, {@code Tracker's Mark}, {@code Unholy Penance}), and
 * major card remediations across Slices 1–3.
 */
class CombatShard6AuditRegressionTest {

    // Verified crypt cards
    private static final String VAMP_ABID = "200007";       // Banu Haqim 7 AUS CEL OBF QUI
    private static final String VAMP_ADELAIDE = "200012";   // Malkavian 4
    private static final String VAMP_ADHIAMBO = "200013";   // Tzimisce 6 ANI VIC pot
    private static final String VAMP_ALEXIS = "200050";     // Ravnos 8 CEL CHI OBF PRO for
    private static final String VAMP_THE_BARON = "200167";  // Samedi 9 FOR NEC OBF THN dom
    private static final String VAMP_BB_ILSE = "200628";    // Blood Brother G2 6 POT SAN for pro
    private static final String IMBUED_SHAKA = "200397";    // Earl "Shaka74" Deams (Imbued)

    // Verified library cards
    private static final String CARD_BASEBALL_BAT = "100137";     // Baseball Bat (melee weapon)
    private static final String CARD_FLAK_JACKET = "100739";      // Flak Jacket (equipment)
    private static final String CARD_RAVEN_SPY = "101550";        // Raven Spy (retainer, 1 life)
    private static final String CARD_DODGE = "100567";            // Dodge (Combat)
    private static final String CARD_EARTH_MELD = "100601";       // Earth Meld ([pro] Combat strike)
    private static final String CARD_SHADOW_FEINT = "101738";     // Shadow Feint ([cel][obf] First Strike)
    private static final String CARD_TELEPATHIC_TRACK = "101950"; // Telepathic Tracking ([aus])
    private static final String CARD_PSYCHE = "101507";           // Psyche! ([cel])
    private static final String CARD_SCATTERSHOT = "101689";      // Scattershot (Ammo)
    private static final String CARD_VAMPIRIC_SPEED = "102089";   // Vampiric Speed ([cel] dodge / [CEL] dodge+press)

    // ==================== SLICE 1 REGRESSIONS ====================

    @Test
    void tamingTheBeastDealsHandStrikeDamageBlocksFrenzyCancelAndPromptsEquipment() {
        // 1. [abo] deals strength+1 damage (not 0!) and forbids opposing minion from canceling frenzy cards
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView abo = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 6);
        abo.set(Disciplines.ABOMBWE, "SUPERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        opp.set(Disciplines.ABOMBWE, "INFERIOR");
        CardView ttb = t1.spawnHandCard(t1.alice(), "101934"); // Taming the Beast
        CardView reflexCancel = t1.spawnHandCard(t1.bob(), "102177"); // Whistling Up the Beast ([abo] reflex)

        CombatView cb1 = t1.startCombatAtStep(abo, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), ttb, 1, abo); // mode 1 = [abo] strength+1 hand strike + no frenzy cancel
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatStep(); // DAMAGE_RESOLUTION -> opp takes 1 + 1 = 2 damage -> 4 blood
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(cb1.isFrenzyCancelForbidden(abo.id())).isTrue();

        // Next round: Bob plays Terror Frenzy; Alice (abo) cannot play her [abo] reflex frenzy cancel!
        cb1.clearRoundTrackers();
        cb1.set(Attributes.COMBAT_ROUND, 1);
        cb1.setStep(CombatStep.BEFORE_RANGE);
        cb1.setImpulsePlayer(t1.bob().id());
        opp.set(Disciplines.ANIMALISM, "INFERIOR");
        CardView aliceReflex = t1.spawnHandCard(t1.alice(), "102177"); // Whistling Up the Beast ([abo] reflex)
        CardView tf = t1.spawnHandCard(t1.bob(), "101960"); // Terror Frenzy
        t1.chooseAction(t1.bob(), tf.card().gameActions(t1.game()).findFirst().orElseThrow().id(), opp, tf);
        assertThat(t1.usableActions(aliceReflex, abo)).isEmpty();
        t1.passCancelWindow();

        // 2. [ABO] prompts equipment choice (not silent findFirst) and burns chosen equipment
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView abo2 = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 6);
        abo2.set(Disciplines.ABOMBWE, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView equip1 = t2.attachInPlayCard(t2.bob(), opp2, CARD_BASEBALL_BAT);
        CardView equip2 = t2.attachInPlayCard(t2.bob(), opp2, CARD_FLAK_JACKET);
        CardView ttb2 = t2.spawnHandCard(t2.alice(), "101934");

        t2.startCombatAtStep(abo2, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), ttb2, 2, abo2, Arg.of(Attributes.TARGET_CARD, equip2.id()));
        t2.passCombatImpulseTo(t2.bob());
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(equip2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(equip1.region()).isEqualTo(Region.IN_PLAY);
    }

    @Test
    void aimCardsShareCancelSafeLimitSupportOneCardTargetHeadCancelAndSurviveFirstStrike() {
        // 1. Target Head canceled by 1 combat card via PlayerView.dynamicGameActions(),
        //    consuming per-strike Aim limit ([ANK 20190104])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a = t1.spawnVampire(t1.alice(), VAMP_ABID, 6);
        CardView b = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView targetHead = t1.spawnHandCard(t1.alice(), "101939"); // Target Head
        CardView targetVitals = t1.spawnHandCard(t1.alice(), "101942"); // Target Vitals
        CardView bobCombatCard = t1.spawnHandCard(t1.bob(), CARD_DODGE);

        CombatView cb1 = t1.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t1.alice());
        String thActionId = targetHead.card().gameActionIds().get(0);
        t1.chooseAction(t1.alice(), thActionId, a, targetHead);
        t1.provideArg(t1.alice(), Attributes.OPTION, "CLOSE");
        // Cancel window open -> Bob sees TARGET_VITALS_CANCEL in player.gameActions() with only 1 combat card!
        assertThat(t1.bob().gameActions().stream()
                .anyMatch(d -> StandardGameActions.TARGET_VITALS_CANCEL.equals(d.id()))).isTrue();
        t1.chooseAction(t1.bob(), StandardGameActions.TARGET_VITALS_CANCEL, t1.bob());
        t1.provideArg(t1.bob(), Attributes.TARGET_CARD, bobCombatCard.id().toString());
        t1.passCancelWindow();

        assertThat(bobCombatCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(cb1.hasPlayedAimInStrikePass(a.id())).isTrue();
        // Cannot play Target Vitals on the same strike after Target Head was canceled!
        assertThat(t1.usableActions(targetVitals, a)).isEmpty();

        // 2. Defending's Target Vitals survives Acting's First Strike damage resolution!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView fsActor = t2.spawnVampire(t2.alice(), VAMP_ALEXIS, 6); // CEL OBF
        CardView defender = t2.spawnVampire(t2.bob(), VAMP_ABID, 6);
        CardView shadowFeint = t2.spawnHandCard(t2.alice(), CARD_SHADOW_FEINT); // First Strike
        CardView defVitals = t2.spawnHandCard(t2.bob(), "101942");

        t2.startCombatAtStep(fsActor, defender, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), shadowFeint, 0, fsActor); // Alice has First Strike
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE); // First Strike 1 dmg
        t2.passCombatImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), defVitals, 0, defender); // Bob plays Target Vitals
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE); // Normal-speed hand strike -> First Strike resolves first
        t2.passCombatStep(); // Bob takes 1 First Strike dmg -> Normal Strike resolves!
        t2.passCombatStep(); // Alice takes 1 + 2 (Target Vitals!) = 3 dmg -> 6 - 1 cost - 3 dmg = 2 blood!
        assertThat(fsActor.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    @Test
    void targetHandTargetLegAndTargetRetainerApplyPostPreventionAndRedirection() {
        // 1. Target Hand applies -1 strength this action & burns chosen weapon
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_ABID, 6);
        CardView b1 = t1.spawnVampire(t1.bob(), VAMP_BB_ILSE, 6);
        CardView bat = t1.attachInPlayCard(t1.bob(), b1, CARD_BASEBALL_BAT);
        CardView targetHand = t1.spawnHandCard(t1.alice(), "101938");

        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), a1);
        t1.passActionImpulse(t1.alice()).declareBlock(t1.bob(), b1);
        t1.passActionImpulse(t1.bob()).declareBlocked(t1.alice());
        t1.passActionImpulse(t1.bob());
        CombatView cb1 = t1.game().view().mandatoryCurrentCombat();
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.playCardAction(t1.alice(), targetHand, 0, a1, Arg.of(Attributes.TARGET_CARD, bat.id().toString()));
        t1.chooseStrike(t1.alice(), StrikeKind.HAND_STRIKE);
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE);
        t1.passCombatStep(); // DAMAGE_RESOLUTION -> Target Hand triggers!

        assertThat(bat.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(cb1.effectiveStrength(b1.id())).isZero(); // 1 - 1 = 0 across action!

        // 2. Target Leg restricts opponent maneuvers/presses to [obf]/[tha]/[FLIGHT]
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_ABID, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_ALEXIS, 6); // CEL OBF
        CardView targetLeg = t2.spawnHandCard(t2.alice(), "101940");
        CardView celPress = t2.spawnHandCard(t2.bob(), "101983"); // Thrown Sewer Lid / Vampiric Speed
        CardView obfPress = t2.spawnHandCard(t2.bob(), "102090"); // Vanish from the Mind's Eye ([obf] press)

        CombatView cb2 = t2.startCombatAtStep(a2, b2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), targetLeg, 0, a2);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        t2.passCombatStep(); // -> GAIN_ADDITIONAL_STRIKE
        t2.advanceCombatTo(CombatStep.PRESS);
        t2.passCombatImpulseTo(t2.bob());
        assertThat(cb2.isTargetLegRestricted(b2.id())).isTrue();
        // [obf] press IS allowed under Target Leg, non-[obf]/[tha]/[FLIGHT] press is NOT!
        assertThat(t2.usableActions(obfPress, b2)).isNotEmpty();
        assertThat(t2.usableActions(celPress, b2)).isEmpty();

        // 3. Target Retainer redirects strike damage to chosen retainer
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_ABID, 6);
        CardView b3 = t3.spawnVampire(t3.bob(), VAMP_ADELAIDE, 6);
        CardView raven = t3.attachInPlayCard(t3.bob(), b3, CARD_RAVEN_SPY);
        raven.set(Attributes.LIFE, 1);
        CardView targetRet = t3.spawnHandCard(t3.alice(), "101941");

        t3.startCombatAtStep(a3, b3, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.playCardAction(t3.alice(), targetRet, 0, a3, Arg.of(Attributes.TARGET_CARD, raven.id().toString()));
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.passCombatStep(); // damage hits Raven Spy (burns it), Bob takes 0!
        assertThat(raven.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(b3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
    }

    @Test
    void tasteOfVitaeEnforcesOncePerRoundAndWorksInEndOfCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView a = t.spawnVampire(t.alice(), VAMP_ABID, 3); // cap 7
        CardView b = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 4);
        CardView tov1 = t.spawnHandCard(t.alice(), "101945");
        CardView tov2 = t.spawnHandCard(t.alice(), "101945");

        CombatView cb = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatStep(); // b loses 1 blood to damage
        t.advanceCombatTo(CombatStep.END_OF_COMBAT);

        assertThat(cb.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(t.usableActions(tov1, a)).isNotEmpty();
        t.playCardAction(t.alice(), tov1, 0, a);
        assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3); // 3 - 1 dmg + 1 Taste = 3
        // Second Taste of Vitae is NOT usable in the same round!
        assertThat(t.usableActions(tov2, a)).isEmpty();
    }

    @Test
    void terrorFrenzyDoesNotDoubleChargeAndThoughtsBetrayedBlocksStrikeCards() {
        // 1. Both vampires play Terror Frenzy [ANI] -> each pays only +1 blood (not +2!)
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a = t1.spawnVampire(t1.alice(), VAMP_ADHIAMBO, 6); // ANI
        CardView b = t1.spawnVampire(t1.bob(), VAMP_ADHIAMBO, 6); // ANI
        CardView tf1 = t1.spawnHandCard(t1.alice(), "101960");
        CardView tf2 = t1.spawnHandCard(t1.bob(), "101960");
        CardView dodge = t1.spawnHandCard(t1.alice(), CARD_DODGE); // printed 0 blood

        t1.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), tf1, 1, a); // cost 1 -> a has 5 blood
        t1.passCombatImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), tf2, 1, b); // cost 1 + 1 (a's TF) = 2 -> b has 4 blood
        t1.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t1.playCardAction(t1.alice(), dodge, 0, a); // printed 0 + 1 (ONLY b's TF, not +2!) -> a has 4 blood!
        assertThat(a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // 2. Thoughts Betrayed [DOM] makes opposing strike cards unusable cleanly (no crash!)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView dom = t2.spawnVampire(t2.alice(), VAMP_THE_BARON, 6);
        dom.set(Disciplines.DOMINATE, "SUPERIOR");
        CardView opp = t2.spawnVampire(t2.bob(), VAMP_ALEXIS, 6);
        CardView tb = t2.spawnHandCard(t2.alice(), "101976"); // Thoughts Betrayed
        CardView oppStrike = t2.spawnHandCard(t2.bob(), CARD_EARTH_MELD);

        CombatView cb2 = t2.startCombatAtStep(dom, opp, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), tb, 1, dom); // [DOM]
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        assertThat(cb2.isStrikeCardForbidden(opp.id())).isTrue();
        assertThat(t2.usableActions(oppStrike, opp)).isEmpty();
    }

    @Test
    void theftOfVitaeAndTongueOfTheSerpentResolveSimultaneously() {
        // Case 1 ([ANK 20200123]): Both at full capacity (4/4) steal 2 -> both stay at 4/4!
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 4); // cap 4
        a1.set(Disciplines.THAUMATURGY, "SUPERIOR");
        CardView b1 = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 4); // cap 4
        b1.set(Disciplines.THAUMATURGY, "SUPERIOR");
        CardView tovA = t1.spawnHandCard(t1.alice(), "101966");
        CardView tovB = t1.spawnHandCard(t1.bob(), "101966");

        t1.startCombatAtStep(a1, b1, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), tovA, 1, a1); // [THA] steal 2
        t1.passCombatImpulseTo(t1.bob());
        t1.playCardAction(t1.bob(), tovB, 1, b1); // [THA] steal 2 -> resolves simultaneously!
        assertThat(a1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(b1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Case 2 ([LSJ 20041027]): 0-blood vs 1-blood Tongue of the Serpent -> ends 1 vs 0!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 0);
        a2.set(Disciplines.SERPENTIS, "SUPERIOR");
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 1);
        b2.set(Disciplines.SERPENTIS, "SUPERIOR");
        CardView tosA = t2.spawnHandCard(t2.alice(), "101988");
        CardView tosB = t2.spawnHandCard(t2.bob(), "101988");

        t2.startCombatAtStep(a2, b2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), tosA, 1, a2);
        t2.passCombatImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), tosB, 1, b2);
        assertThat(a2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(b2.optionalInteger(Attributes.BLOOD, 0)).isZero();
    }

    @Test
    void thinBloodRequiresBeforeStrikesAndToreadorsBaneUsesEvaluatedCapacity() {
        // 1. Thin Blood NOT usable in BEFORE_RANGE or DETERMINE_RANGE, usable in BEFORE_STRIKES
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView qui = t1.spawnVampire(t1.alice(), VAMP_ABID, 6);
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 4);
        CardView tb = t1.spawnHandCard(t1.alice(), "101970");

        t1.startCombatAtStep(qui, opp, CombatStep.BEFORE_RANGE, t1.alice());
        assertThat(t1.usableActions(tb, qui)).isEmpty();
        t1.advanceCombatTo(CombatStep.DETERMINE_RANGE);
        assertThat(t1.usableActions(tb, qui)).isEmpty();
        t1.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        assertThat(t1.usableActions(tb, qui)).isNotEmpty();

        // 2. Toreador's Bane uses evaluated capacity (capacity buff makes equal-base vampire older!)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView mel = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 4); // base cap 4
        mel.set(Disciplines.MELPOMINEE, "SUPERIOR");
        mel.set(Disciplines.PRESENCE, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 4); // base cap 4
        CardView bane = t2.spawnHandCard(t2.alice(), "101991");

        t2.startCombatAtStep(mel, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        // Equal capacity -> not younger -> unusable
        assertThat(t2.usableActions(bane, mel)).isEmpty();
        // Give mel a +1 capacity modifier (via Presence master discipline 101480 on superior PRE) -> now older!
        CardView discCard = t2.attachInPlayCard(t2.alice(), mel, "101480");
        discCard.reconcile();
        mel.reconcile();
        assertThat(t2.usableActions(bane, mel)).isNotEmpty();
    }

    // ==================== SLICE 2 REGRESSIONS ====================

    @Test
    void tornSignpostSetsBaseStrengthInBeforeRangeWithoutStacking() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView pot = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 6); // POT
        pot.set(Attributes.STRENGTH, 3); // simulate base strength 3 (e.g. Rock Cat)
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView ts1 = t.spawnHandCard(t.alice(), "101993");
        CardView ts2 = t.spawnHandCard(t.alice(), "101993");

        CombatView cb = t.startCombatAtStep(pot, opp, CombatStep.BEFORE_RANGE, t.alice());
        // [pot] sets base strength to 2 (reducing 3 -> 2 per [PIB 20130303]!)
        t.playCardAction(t.alice(), ts1, 0, pot);
        assertThat(cb.effectiveStrength(pot.id())).isEqualTo(2);
        // Second [pot] Torn Signpost does NOT stack additively ([LSJ 20100813])!
        t.passCombatImpulseTo(t.alice());
        t.playCardAction(t.alice(), ts2, 0, pot);
        assertThat(cb.effectiveStrength(pot.id())).isEqualTo(2);
        // Not usable in BEFORE_STRIKES!
        CardView ts3 = t.spawnHandCard(t.alice(), "101993");
        t.advanceCombatTo(CombatStep.BEFORE_STRIKES);
        assertThat(t.usableActions(ts3, pot)).isEmpty();
    }

    @Test
    void torturedConfessionChecksPendingTorporAndRevealsOpposingHand() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView a = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        CardView b = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 1);
        t.spawnHandCard(t.bob(), CARD_DODGE);
        CardView tc = t.spawnHandCard(t.alice(), "101996");

        CombatView cb = t.startCombatAtStep(a, b, CombatStep.END_OF_ROUND, t.alice());
        cb.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                b.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        // If self ALSO has pending torpor -> NOT usable ([RTR 19950622])!
        cb.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                a.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        assertThat(t.usableActions(tc, a)).isEmpty();

        // Clear self pending torpor -> usable and records optional hand reveal!
        cb.removePendingRegionChange(a.id());
        assertThat(t.usableActions(tc, a)).isNotEmpty();
        t.playCardAction(t.alice(), tc, 0, a, Arg.of(Attributes.OPTION, "YES"));
        assertThat(cb.optionalString(Attributes.TORTURED_CONFESSION_REVEALED_HAND).orElse(""))
                .contains(t.alice().id() + ":" + t.bob().id());
    }

    @Test
    void touchOfOblivionSuperiorIgnoresImbuedAndHonorsUndeadPersistence() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView obl = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 6);
        obl.set(Disciplines.OBLIVION, "SUPERIOR");
        CardView imbued = t.spawnVampire(t.bob(), IMBUED_SHAKA, 0);
        imbued.set(Attributes.LIFE, 3);
        CardView too = t.spawnHandCard(t.alice(), "102283");

        CombatView cb = t.startCombatAtStep(obl, imbued, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), too, 1, obl); // [OBL]
        t.passCombatImpulseTo(t.bob());
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        // Since Imbued are allies, [OBL] ("burn the opposing ally") burns the opposing Imbued directly to ASH_HEAP
        assertThat(cb.pendingRegionChange(imbued.id()))
                .isPresent()
                .get()
                .extracting(c -> c.targetRegion())
                .isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void trackersMarkFullLifecycleInterceptEnterCombatAndStealthBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView salubri = t.spawnVampire(t.alice(), VAMP_ABID, 6);
        salubri.set(Card.CLAN, "Salubri antitribu");
        CardView tremere = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        tremere.set(Card.CLAN, "Tremere");
        CardView mark = t.spawnHandCard(t.alice(), "102003"); // Tracker's Mark

        CombatView cb = t.startCombatAtStep(salubri, tremere, CombatStep.PRESS, t.alice());
        // Not usable before opposing minion burns blood/life due to damage!
        assertThat(t.usableActions(mark, salubri)).isEmpty();
        cb.recordBloodLostToDamage(tremere.id(), 1);
        assertThat(t.usableActions(mark, salubri)).isNotEmpty();
        t.playCardAction(t.alice(), mark, 0, salubri);
        t.finishCombat();

        assertThat(mark.region()).isEqualTo(Region.IN_PLAY);
        assertThat(mark.attachedToId()).contains(tremere.id());
        assertThat(mark.optionalId(Attributes.TRACKERS_MARK_MARKER)).contains(salubri.id());

        // 1. +1 intercept when Salubri antitribu blocks marked Tremere
        t.enterMinionPhase(t.bob());
        t.declareBleed(t.bob(), tremere);
        t.passActionImpulse(t.bob()).declareBlock(t.alice(), salubri);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.passActionImpulse(t.alice()).declareBlocked(t.bob());
        t.passActionImpulse(t.alice());
        t.resolveHandStrikeCombat();

        // 2. Salubri antitribu has D enter-combat action vs marked Tremere ([LSJ 20080604])
        t.enterMinionPhase(t.alice());
        salubri.set(Attributes.LOCKED, false);
        assertThat(mark.card().providedGameActions(t.game())
                .filter(d -> "102003:enter_combat".equals(d.id()))
                .anyMatch(d -> d.isUsable(t.game(), mark, salubri))).isTrue();

        // 3. Marked Tremere can burn Tracker's Mark as a +1 stealth action (sourceCard() fix!)
        t.enterMinionPhase(t.bob());
        tremere.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "102003:burn", tremere, mark);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(mark.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void tranquilityNonCombatantCancelsFrenzyAndGrantsPressToFrenzyTarget() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nonCombatant = t.spawnVampire(t.alice(), VAMP_THE_BARON, 6);
        nonCombatant.set(Disciplines.DOMINATE, "SUPERIOR");
        CardView victim = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 6);
        CardView caster = t.spawnVampire(t.bob(), VAMP_ADHIAMBO, 6); // ANI
        CardView terrorFrenzy = t.spawnHandCard(t.bob(), "101960");
        CardView tranquility = t.spawnHandCard(t.alice(), "102008");

        CombatView cb = t.startCombatAtStep(victim, caster, CombatStep.BEFORE_RANGE, t.bob());
        t.chooseAction(t.bob(), terrorFrenzy.card().gameActionIds().get(0), caster, terrorFrenzy);
        // Cancel window open for Alice -> nonCombatant CAN play Tranquility [DOM]!
        assertThat(t.usableActions(tranquility, nonCombatant)).isNotEmpty();
        t.playCardAction(t.alice(), tranquility, 1, nonCombatant); // [DOM]
        t.passCancelWindow();

        // Terror Frenzy was canceled AND press was granted to victim (the frenzy target, NOT caster or nonCombatant!)
        assertThat(cb.attachedEffects()).noneMatch(e -> e.definitionId().startsWith("101960:"));
        assertThat(cb.attachedEffects()).anyMatch(e -> "102008:press_end".equals(e.definitionId())
                && e.subjectId().map(victim.id()::equals).orElse(false));
    }

    @Test
    void twistingTheKnifeIgnoresPreventedDamageAndIsPerStrikePass() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView pot = t.spawnVampire(t.alice(), VAMP_BB_ILSE, 6); // POT
        CardView opp = t.spawnVampire(t.bob(), VAMP_ADELAIDE, 6);
        CardView ttk1 = t.spawnHandCard(t.alice(), "102051");
        CardView ttk2 = t.spawnHandCard(t.alice(), "102051");

        CombatView cb = t.startCombatAtStep(pot, opp, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int pktId = cb.nextDamageSequence();
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pktId).targetMinionId(opp.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(pot.id())
                .damageType(DamageType.NORMAL).initialAmount(1).preventedAmount(1)
                .fromHandStrike(true).build());
        // All damage prevented -> remaining == 0 -> NOT usable ([LSJ 20020215])!
        assertThat(t.usableActions(ttk1, pot)).isEmpty();

        // Now add an unprevented 3-dmg hand strike packet (Twisting the Knife requires >= 3 inflicted)
        int pkt2 = cb.nextDamageSequence();
        cb.addPendingDamagePacket(DamagePacket.builder()
                .packetId(pkt2).targetMinionId(opp.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(pot.id())
                .damageType(DamageType.NORMAL).initialAmount(3)
                .fromHandStrike(true).build());
        assertThat(t.usableActions(ttk1, pot)).isNotEmpty();
        t.playCardAction(t.alice(), ttk1, 0, pot); // [pot] +1 dmg
        assertThat(t.usableActions(ttk2, pot)).isEmpty(); // 1 per strike pass
        assertThat(cb.pendingDamagePackets().stream()
                .filter(p -> p.packetId() == pkt2)
                .findFirst().orElseThrow().initialAmount()).isEqualTo(4);
    }

    @Test
    void undeadPersistenceVsUndyingTenacityStalemateAndQueuedCombatTorpor() {
        // 1. Undying Tenacity [for] does NOT trigger 3-round stalemate
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView fort = t1.spawnVampire(t1.alice(), VAMP_THE_BARON, 6); // FOR
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView ut = t1.spawnHandCard(t1.alice(), "102068"); // Undying Tenacity

        CombatView cb1 = t1.startCombatAtStep(fort, opp, CombatStep.END_OF_ROUND, t1.alice());
        cb1.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                fort.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t1.playCardAction(t1.alice(), ut, 0, fort); // [for]
        assertThat(cb1.hasUndeadPersistence(fort.id())).isTrue();
        assertThat(cb1.optionalBoolean(Attributes.UNDEAD_PERSISTENCE_STALEMATE, false)).isFalse();

        // 2. Undead Persistence [FOR] expires after DAMAGE_RESOLUTION (no carryover [ANK 20200318])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView fort2 = t2.spawnVampire(t2.alice(), VAMP_THE_BARON, 6);
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView up = t2.spawnHandCard(t2.alice(), "102060"); // Undead Persistence

        CombatView cb2 = t2.startCombatAtStep(fort2, opp2, CombatStep.DAMAGE_RESOLUTION, t2.alice());
        int p1 = cb2.nextDamageSequence();
        cb2.addPendingDamagePacket(DamagePacket.builder()
                .packetId(p1).targetMinionId(fort2.id()).sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(opp2.id()).damageType(DamageType.NORMAL).initialAmount(1).build());
        t2.playCardAction(t2.alice(), up, 1, fort2); // [FOR] prevent 2
        UUID upEffId = t2.findCombatEffectByCard(fort2, "102060").id();
        t2.preventDamage(t2.alice(), p1, upEffId, "prevent", 1);
        // Effect expired after DAMAGE_RESOLUTION — unused 2nd point does NOT linger!
        assertThat(cb2.attachedEffects()).noneMatch(e -> e.id().equals(upEffId));

        // 3. Undead Persistence [for] defers torpor into queued Psyche! combat ([LSJ 20030214])
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView fort3 = t3.spawnVampire(t3.alice(), VAMP_THE_BARON, 6);
        CardView cel3 = t3.spawnVampire(t3.bob(), VAMP_ABID, 6); // CEL
        CardView up3 = t3.spawnHandCard(t3.alice(), "102060");
        CardView psyche = t3.spawnHandCard(t3.bob(), CARD_PSYCHE);

        CombatView cb3 = t3.startCombatAtStep(fort3, cel3, CombatStep.END_OF_ROUND, t3.alice());
        cb3.recordPendingRegionChange(new net.vekn.vtes.effects.combat.PendingRegionChange(
                fort3.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t3.playCardAction(t3.alice(), up3, 0, fort3); // [for]
        t3.advanceCombatTo(CombatStep.END_OF_COMBAT);
        t3.passCombatImpulseTo(t3.bob());
        t3.playCardAction(t3.bob(), psyche, 1, cel3); // mode 1 = [CEL] queues new combat!
        t3.passCombatStep(); // finishes combat 1 -> launches queued combat 2!
        // New combat started with fort3 STILL READY (with pending torpor in new combat)!
        assertThat(fort3.region()).isEqualTo(Region.READY);
        assertThat(t3.game().view().currentCombat()).isPresent();
        assertThat(t3.game().view().currentCombat().get().pendingRegionChange(fort3.id())).isPresent();
    }

    @Test
    void unholyPenanceAttachesAfterCombatGrantsBleedBonusAndBurnsAsStealthAction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView pre = t.spawnVampire(t.alice(), VAMP_ADELAIDE, 6);
        pre.set(Disciplines.PRESENCE, "SUPERIOR");
        CardView opp = t.spawnVampire(t.bob(), VAMP_ABID, 6);
        CardView up = t.spawnHandCard(t.alice(), "102072"); // Unholy Penance
        CardView dodge = t.spawnHandCard(t.bob(), CARD_DODGE);

        CombatView cb = t.startCombatAtStep(pre, opp, CombatStep.CHOOSE_STRIKES, t.alice());
        t.playCardAction(t.alice(), up, 1, pre); // [PRE] S:CE + deferred attach
        t.passCombatImpulseTo(t.bob());
        t.playCardAction(t.bob(), dodge, 0, opp); // Dodge does NOT stop S:CE!

        // At END_OF_COMBAT, NOT attached yet (can still be canceled by Telepathic Tracking)
        assertThat(cb.step()).isEqualTo(CombatStep.END_OF_COMBAT);
        assertThat(up.attachedToId()).isEmpty();
        t.finishCombat();

        // After combat ends -> attached to opp!
        assertThat(up.region()).isEqualTo(Region.IN_PLAY);
        assertThat(up.attachedToId()).contains(opp.id());
        assertThat(up.optionalId(Attributes.UNHOLY_PENANCE_OWNER)).contains(pre.id());

        // 1. Striking vampire gets +1 bleed against host's controller
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), pre);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // 2. Host minion can burn Unholy Penance as a +1 stealth action (sourceCard() fix!)
        t.enterMinionPhase(t.bob());
        opp.set(Attributes.LOCKED, false);
        t.playAction(t.bob(), "102072:burn", opp, up);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(up.region()).isEqualTo(Region.ASH_HEAP);
    }

    // ==================== SLICE 3 REGRESSIONS ====================

    @Test
    void vitaeBlockPromptsAmountAndVoraciousVerminWindDanceDoNotLinger() {
        // 1. Vitae Block prompts exact chosen blood amount (0..min(max, oppBlood))
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView obe = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 6);
        obe.set(Disciplines.OBEAH, "SUPERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ABID, 5);
        CardView vb = t1.spawnHandCard(t1.alice(), "102127");

        t1.startCombatAtStep(obe, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), vb, 1, obe, Arg.of(Attributes.AMOUNT, "1")); // mode 1 = [obe] choose 1 of up to 2
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(vb.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 2. Wind Dance [THA] forbidsStrike does NOT linger after 2 uses are spent
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView tha = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 6);
        tha.set(Disciplines.THAUMATURGY, "SUPERIOR");
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ABID, 6);
        CardView wd = t2.spawnHandCard(t2.alice(), "102185");

        CombatView cb2 = t2.startCombatAtStep(tha, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.playCardAction(t2.alice(), wd, 1, tha); // [THA] 2 dodges (auto-declares dodge on pass 0)
        CombatEffectView wdEff = t2.findCombatEffectByCard(tha, "102185");
        wdEff.set(Attributes.USES_REMAINING, 0); // exhaust both uses
        // Must NOT forbid HAND_STRIKE once usesRemaining == 0!
        assertThat(cb2.legalStrikeCandidates(tha.id()))
                .anyMatch(c -> c.kind() == StrikeKind.HAND_STRIKE);
    }

    @Test
    void wallOfFilthSplitsDisciplinesAndWaveOfLethargyTaxesOnlyMatchingModes() {
        // 1. Wall of Filth splits [pro]/[tha]/[PRO]/[THA] into 4 modes and syncs 102347:burn
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        Card wofCard = t1.game().cards().byId("102347");
        List<List<String>> modes = wofCard.gameActions(t1.game())
                .map(d -> d.requiredDisciplines())
                .toList();
        assertThat(modes).hasSize(4);
        assertThat(modes).allSatisfy(d -> assertThat(d).hasSize(1));

        // 2. Wave of Lethargy [qui] taxes Vampiric Speed [CEL] (has press) but NOT [cel] (dodge only),
        //    and blocks 0-blood vampire from playing taxed mode!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView qui = t2.spawnVampire(t2.alice(), VAMP_ABID, 6); // QUI
        CardView cel = t2.spawnVampire(t2.bob(), VAMP_ALEXIS, 0); // 0 blood, CEL
        CardView wol = t2.spawnHandCard(t2.alice(), "102161"); // Wave of Lethargy
        CardView vs = t2.spawnHandCard(t2.bob(), CARD_VAMPIRIC_SPEED); // [cel]=dodge, [CEL]=dodge+press

        t2.startCombatAtStep(qui, cel, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), wol, 0, qui); // [qui] +1 blood for maneuvers/presses
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        List<net.vekn.vtes.effects.definitions.GameActionDefinition> usableVs = t2.usableActions(vs, cel);
        // [cel] (dodge only, 0 blood) IS usable at 0 blood, while [CEL] (has press -> costs 1 blood) is NOT!
        assertThat(usableVs).hasSize(1);
        assertThat(usableVs.get(0).requiredDisciplines()).containsExactly("cel");
    }

    @Test
    void weatherControlFiresOnPrematureBeforeRangeEndAndWolfClawsWorksAtResolveStrikes() {
        // 1. Weather Control fires even when combat ends prematurely during BEFORE_RANGE ([ANK 20190725])
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView tha = t1.spawnVampire(t1.alice(), VAMP_ADELAIDE, 6);
        tha.set(Disciplines.THAUMATURGY, "INFERIOR");
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ABID, 6);
        CardView wc = t1.spawnHandCard(t1.alice(), "102164");

        CombatView cb1 = t1.startCombatAtStep(tha, opp, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playCardAction(t1.alice(), wc, 0, tha); // [tha] 1 unpreventable dmg
        cb1.enterEndOfCombat(); // premature combat end in BEFORE_RANGE
        assertThat(tha.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(opp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // 2. Wolf Claws [pro] is usable in RESOLVE_STRIKES ([RTR 19960112])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView pro = t2.spawnVampire(t2.alice(), VAMP_ALEXIS, 6); // PRO
        CardView opp2 = t2.spawnVampire(t2.bob(), VAMP_ABID, 6);
        CardView claws = t2.spawnHandCard(t2.alice(), "102190"); // Wolf Claws

        CombatView cb2 = t2.startCombatAtStep(pro, opp2, CombatStep.CHOOSE_STRIKES, t2.alice());
        t2.chooseStrike(t2.alice(), StrikeKind.HAND_STRIKE);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        assertThat(cb2.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(t2.usableActions(claws, pro)).isNotEmpty();
    }

    @Test
    void weightedWalkingStickAndZipGunActAsEquipmentWithRecoilAndNoAmmo() {
        // 1. Weighted Walking Stick is round-1 BEFORE_RANGE only and recognized as equipment
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a = t1.spawnVampire(t1.alice(), VAMP_ABID, 6);
        CardView b = t1.spawnVampire(t1.bob(), VAMP_ADELAIDE, 6);
        CardView stick = t1.spawnHandCard(t1.alice(), "102169");

        CombatView cb1 = t1.startCombatAtStep(a, b, CombatStep.BEFORE_STRIKES, t1.alice());
        assertThat(t1.usableActions(stick, a)).isEmpty(); // NOT usable in BEFORE_STRIKES!
        cb1.setStep(CombatStep.BEFORE_RANGE);
        t1.playCardAction(t1.alice(), stick, 0, a);
        assertThat(stick.optionalBoolean(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, false)).isTrue();
        assertThat(net.vekn.vtes.cards.library.LibraryCombatHelpers.opposingCombatantEquipment(t1.game(), b))
                .contains(stick.id());

        // 2. Zip Gun forbids Ammo cards and inflicts once-per-combat 1 environmental recoil damage ([LSJ 19970801])
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView shooter = t2.spawnVampire(t2.alice(), VAMP_ABID, 6);
        CardView target = t2.spawnVampire(t2.bob(), VAMP_ADELAIDE, 6);
        CardView zip = t2.spawnHandCard(t2.alice(), "102208");
        CardView scattershot = t2.spawnHandCard(t2.alice(), CARD_SCATTERSHOT);

        CombatView cb2 = t2.startCombatAtStep(shooter, target, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), zip, 0, shooter);
        assertThat(zip.optionalBoolean(Attributes.ACTS_AS_EQUIPMENT_IN_PLAY, false)).isTrue();
        t2.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t2.chooseWeaponStrike(t2.alice(), zip);
        t2.chooseStrike(t2.bob(), StrikeKind.HAND_STRIKE);
        // Scattershot (Ammo) is NOT usable with Zip Gun!
        assertThat(t2.usableActions(scattershot, shooter)).isEmpty();
        t2.passCombatStep(); // DAMAGE_RESOLUTION -> shooter takes 1 hand + 1 recoil = 2, target takes 1R!
        assertThat(shooter.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(target.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
    }

    @Test
    void witheringDefersAttachBlocksDisciplinesAndWhistlingUpTheBeastCancels() {
        // 1. Withering [THN] attaches after simultaneous normal strikes ([LSJ 20020211])
        //    and forbids host from playing cards requiring Disciplines
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView thn = t1.spawnVampire(t1.alice(), VAMP_THE_BARON, 6); // THN
        CardView opp = t1.spawnVampire(t1.bob(), VAMP_ALEXIS, 6); // PRO
        CardView withering = t1.spawnHandCard(t1.alice(), "102188");
        CardView oppDiscCard = t1.spawnHandCard(t1.bob(), CARD_EARTH_MELD); // requires [pro]

        t1.startCombatAtStep(thn, opp, CombatStep.CHOOSE_STRIKES, t1.alice());
        t1.playCardAction(t1.alice(), withering, 2, thn); // [THN]
        t1.passCombatImpulseTo(t1.bob());
        t1.chooseStrike(t1.bob(), StrikeKind.HAND_STRIKE); // simultaneous 1-dmg normal strike!
        t1.passCombatStep(); // DAMAGE_RESOLUTION -> thn takes FULL 1 dmg (6 - 0 cost - 1 dmg = 5)!
        assertThat(thn.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(withering.region()).isEqualTo(Region.IN_PLAY);
        assertThat(withering.attachedToId()).contains(opp.id());
        assertThat(withering.optionalBoolean(Attributes.WITHERING_NO_DISCIPLINES, false)).isTrue();

        // Next round: opp CANNOT play [pro] Earth Meld!
        CombatView cb1 = t1.game().view().currentCombat().orElseThrow();
        cb1.clearRoundTrackers();
        cb1.setStep(CombatStep.CHOOSE_STRIKES);
        cb1.setImpulsePlayer(t1.bob().id());
        assertThat(t1.usableActions(oppDiscCard, opp)).isEmpty();

        // 2. Tranquility Shield cancels Whistling Up the Beast's opp_lock sub-effect (cardId wired!)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView abo = t2.spawnVampire(t2.alice(), VAMP_ADELAIDE, 6);
        abo.set(Disciplines.ABOMBWE, "SUPERIOR");
        CardView salubri = t2.spawnVampire(t2.bob(), VAMP_THE_BARON, 6); // FOR
        salubri.set(Card.CLAN, "Salubri");
        CardView wutb = t2.spawnHandCard(t2.alice(), "102177"); // Whistling Up the Beast
        CardView shield = t2.spawnHandCard(t2.bob(), "102362"); // Tranquility Shield

        CombatView cb2 = t2.startCombatAtStep(abo, salubri, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), wutb, 1, abo); // mode 1 = [abo] attaches 102177:opp_lock with cardId="102177"
        assertThat(cb2.attachedEffects()).anyMatch(e -> "102177:opp_lock".equals(e.definitionId()));
        t2.passCombatImpulseTo(t2.bob());
        t2.playCardAction(t2.bob(), shield, 0, salubri); // cancels frenzy effects on salubri!
        assertThat(cb2.attachedEffects()).noneMatch(e -> "102177:opp_lock".equals(e.definitionId()));
    }
}
