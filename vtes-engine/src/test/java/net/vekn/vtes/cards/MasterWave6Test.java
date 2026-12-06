package net.vekn.vtes.cards;

import java.util.stream.Stream;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration and parameterized tests for all 37 Wave 6 keyword-structured Master cards
 * implemented in {@link net.vekn.vtes.effects.MasterCardFactories}.
 */
class MasterWave6Test {

    private static final String VAMP_BANU_HAQIM = "200004";       // Abd al-Rashid
    private static final String VAMP_GIOVANNI = "200069";         // Ambrogino Giovanni
    private static final String VAMP_AHRIMANE = "200306";         // Cynthia Ingold
    private static final String VAMP_TZIMISCE = "200113";         // Anton
    private static final String VAMP_LASOMBRA = "200003";         // Aaron Duggan
    private static final String VAMP_RAVNOS = "200084";           // Andrei Puxon
    private static final String VAMP_SALUBRI_ANTI = "200014";     // Adonai
    private static final String VAMP_GARGOYLE_SLAVE = "200467";   // Fidus (slave Gargoyle)
    private static final String VAMP_GANGREL_ANTI = "200205";     // Blaise
    private static final String VAMP_MINISTRY = "200001";         // Aabbt Kindred
    private static final String VAMP_VENTRUE_ANTI = "200198";     // Billy
    private static final String VAMP_VENTRUE_CAM = "200040";      // Alan Sovereign (cap 6, Camarilla)
    private static final String VAMP_BRUJAH_CAM = "201635";       // Adelino Da Silva (cap 5, Camarilla)
    private static final String VAMP_BLOOD_BROTHER = "200170";    // Barry
    private static final String VAMP_PANDER = "200090";           // Angela Decker
    private static final String VAMP_TOREADOR = "200016";         // Adrianne
    private static final String VAMP_LAIBON = "200992";           // Mina Grotius (cap 6, Laibon)
    private static final String VAMP_TREMERE_ANTI_TITLED = "200152"; // Ayelea (titled Tremere antitribu)
    private static final String VAMP_CARDINAL = "200070";         // Ambrosio Luis Moncada (Cardinal, cap 10)
    private static final String VAMP_PRINCE = "200107";           // Anson (Prince)
    private static final String VAMP_JUSTICAR = "200095";         // Angus the Unruled (Justicar)
    private static final String VAMP_SABBAT_NOBH = "200020";      // Agatha (Sabbat, not Black Hand)
    private static final String POL_ANARCHIST_UPRISING = "100059";
    private static final String EQUIP_JACKET = "101081";

    // -------------------------------------------------------------------------
    // Group A: 10 Clan/Discipline Cost-Reduction Paths
    // -------------------------------------------------------------------------

    static Stream<Arguments> allCostReductionPaths() {
        return Stream.of(
                Arguments.of("101358", VAMP_BANU_HAQIM, "qui"),
                Arguments.of("101359", VAMP_GIOVANNI, "nec"),
                Arguments.of("101362", VAMP_AHRIMANE, "spi"),
                Arguments.of("101364", VAMP_TZIMISCE, "vic"),
                Arguments.of("101365", VAMP_LASOMBRA, "obt"),
                Arguments.of("101366", VAMP_RAVNOS, "chi"),
                Arguments.of("101367", VAMP_SALUBRI_ANTI, "val"),
                Arguments.of("101368", VAMP_GARGOYLE_SLAVE, "vis"),
                Arguments.of("101370", VAMP_GANGREL_ANTI, "pro"),
                Arguments.of("101373", VAMP_MINISTRY, "ser"));
    }

    @ParameterizedTest
    @MethodSource("allCostReductionPaths")
    void pathReducesBloodCostForClanAndBurnsForUnpreventableDamage(
            String pathCardId, String clanVampId, String discCode) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView clanVamp = t.spawnVampire(t.alice(), clanVampId, 5);
        CardView outsider = t.spawnVampire(t.bob(), VAMP_VENTRUE_CAM, 5);
        CardView pathCard = t.spawnHandCard(t.alice(), pathCardId);
        t.game().reconcile();

        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), pathCard);
        assertThat(pathCard.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 1);

        // Synthetic 2-blood card requiring the path's discipline
        Card sampleDiscCard = CardBuilder.create("sample:" + discCode)
                .name("Sample " + discCode)
                .type("Combat")
                .disciplines(discCode)
                .bloodCost(2)
                .build();
        CostModifier.CostContext clanCtx = new CostModifier.CostContext(
                t.game(), sampleDiscCard, null, GameActionType.COMBAT, clanVamp, t.alice(), null, 2, 0, 0, 0);
        CostModifier.CostContext outsiderCtx = new CostModifier.CostContext(
                t.game(), sampleDiscCard, null, GameActionType.COMBAT, outsider, t.bob(), null, 2, 0, 0, 0);

        assertThat(CardCostCalculator.effectiveCost(clanCtx).bloodCost()).isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(outsiderCtx).bloodCost()).isEqualTo(2);

        // Bob's vampire burns the Path as a D action and takes 1 unpreventable damage
        t.enterMinionPhase(t.bob());
        t.playAction(t.bob(), pathCardId + ":burn", outsider, pathCard);
        t.resolveCurrentActionUnblocked();

        assertThat(pathCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(outsider.blood()).isEqualTo(4);
    }

    // -------------------------------------------------------------------------
    // Group B: 4 Investments (+ Swiss Cut cross-investment trigger)
    // -------------------------------------------------------------------------

    @Test
    void protractedShortTermVentrueAndSwissCutInvestmentsWorkAndTriggerSwissCut() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gio = t.spawnVampire(t.alice(), VAMP_GIOVANNI, 3);
        CardView va1 = t.spawnVampire(t.alice(), VAMP_VENTRUE_ANTI, 4);
        CardView va2 = t.spawnVampire(t.alice(), VAMP_VENTRUE_ANTI, 4);
        CardView swiss = t.spawnHandCard(t.alice(), "101917");
        CardView shortTerm = t.spawnHandCard(t.alice(), "101769");
        CardView protracted = t.spawnHandCard(t.alice(), "101502");
        CardView ventrueInv = t.spawnHandCard(t.alice(), "102110");
        t.game().reconcile();

        assertThat(va1.region()).isEqualTo(Region.READY);
        assertThat(va2.region()).isEqualTo(Region.READY);

        t.enterMasterPhase(t.alice(), 10);
        // Play Swiss Cut -> enters with 2 blood
        t.playMaster(t.alice(), swiss);
        assertThat(swiss.region()).isEqualTo(Region.IN_PLAY);
        assertThat(swiss.blood()).isEqualTo(2);

        // Play Short-Term Investment (cost 1, 3 blood) -> Swiss Cut gains +1 blood (3)
        t.playMaster(t.alice(), shortTerm);
        assertThat(shortTerm.blood()).isEqualTo(3);
        assertThat(swiss.blood()).isEqualTo(3);

        // Play Protracted Investment (cost 2, 5 blood) -> Swiss Cut gains +1 blood (4)
        t.playMaster(t.alice(), protracted);
        assertThat(protracted.blood()).isEqualTo(5);
        assertThat(swiss.blood()).isEqualTo(4);

        // Play Ventrue Investment (2 Ventrue antitribu -> 2 blood) -> Swiss Cut gains +1 blood (5)
        t.playMaster(t.alice(), ventrueInv);
        assertThat(ventrueInv.blood()).isEqualTo(2);
        assertThat(swiss.blood()).isEqualTo(5);

        // Withdraw all 2 blood from Ventrue Investment -> +2 pool and card burns
        int poolBefore = t.alice().pool();
        t.playAction(t.alice(), "102110:withdraw", t.alice(), ventrueInv);
        assertThat(ventrueInv.blood()).isEqualTo(1);
        t.playAction(t.alice(), "102110:withdraw", t.alice(), ventrueInv);
        assertThat(t.alice().pool()).isEqualTo(poolBefore + 2);
        assertThat(ventrueInv.region()).isEqualTo(Region.ASH_HEAP);

        // Swiss Cut moves 1 blood to ready Giovanni
        t.playAction(t.alice(), "101917:withdraw_giovanni", t.alice(), swiss,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, gio));
        assertThat(gio.blood()).isEqualTo(4);
        assertThat(swiss.blood()).isEqualTo(4);
    }

    // -------------------------------------------------------------------------
    // Group C: 6 Trophies
    // -------------------------------------------------------------------------

    @Test
    void trophyDomainGrantsInterceptAndOncePerActionUnlockBlock() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 5);
        CardView defender = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 5);
        CardView trophy = t.attachInPlayCard(t.bob(), defender, "102031");
        defender.set(Attributes.LOCKED, true);
        t.game().reconcile();

        assertThat(trophy.card().isTrophy()).isTrue();
        assertThat(defender.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), actor);
        t.passActionImpulseTo(t.bob());

        t.playAction(t.bob(), "102031:unlock_block", defender, trophy);
        assertThat(defender.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(defender.blood()).isEqualTo(4);
        assertThat(t.currentAction().blockingMinionId()).contains(defender.id());
        // Cannot use a second time on the same action
        defender.set(Attributes.LOCKED, true);
        assertThat(t.game().gameActionDefinitions().byId("102031:unlock_block")
                .isUsable(t.game(), trophy, defender)).isFalse();
    }

    @Test
    void trophyHuntingGroundLibraryReveredNoQuestionsAndSafePassageWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 2); // cap 6
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 5);
        CardView tHg = t.attachInPlayCard(t.alice(), aliceVamp, "102032");
        CardView tLib = t.attachInPlayCard(t.alice(), aliceVamp, "102033");
        CardView tRev = t.attachInPlayCard(t.alice(), aliceVamp, "102037");
        CardView tNq = t.attachInPlayCard(t.alice(), aliceVamp, "102034");
        CardView tSp = t.attachInPlayCard(t.alice(), aliceVamp, "102038");
        t.game().reconcile();

        // Trophy: Library -> +2 hand size (7 + 2 = 9)
        assertThat(tLib.card().isTrophy()).isTrue();
        assertThat(t.alice().handSize()).isEqualTo(9);

        // Trophy: Revered -> +2 bleed (1 base + 2 = 3)
        assertThat(tRev.card().isTrophy()).isTrue();
        assertThat(aliceVamp.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

        // Trophy: Hunting Ground -> +2 blood during unlock phase (2 -> 4)
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "102032:gain_blood", aliceVamp, tHg);
        assertThat(aliceVamp.blood()).isEqualTo(4);
        assertThat(t.game().gameActionDefinitions().byId("102032:gain_blood")
                .isUsable(t.game(), tHg, aliceVamp)).isFalse();

        // Trophy: No Questions -> 2 counters; burn counter on announce -> unblockable; burns at 0
        t.enterMinionPhase(t.alice());
        ActionView bleed1 = t.declareBleed(t.alice(), aliceVamp);
        t.playAction(t.alice(), "102034:unblockable", aliceVamp, tNq);
        assertThat(bleed1.isBlockingForbidden(bobVamp)).isTrue();
        assertThat(tNq.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        aliceVamp.set(Attributes.LOCKED, false);
        ActionView bleed2 = t.declareBleed(t.alice(), aliceVamp);
        t.playAction(t.alice(), "102034:unblockable", aliceVamp, tNq);
        assertThat(bleed2.isBlockingForbidden(bobVamp)).isTrue();
        assertThat(tNq.region()).isEqualTo(Region.ASH_HEAP);
        t.resolveCurrentActionUnblocked();

        // Trophy: Safe Passage -> while ready, cannot be targeted by Bob's directed actions
        assertThat(tSp.card().isTrophy()).isTrue();
        CardView otherAliceVamp = t.spawnVampire(t.alice(), VAMP_BRUJAH_CAM, 5);
        CardView bum = t.spawnHandCard(t.bob(), "100266"); // Bum's Rush
        t.game().reconcile();
        t.enterMinionPhase(t.bob());
        t.chooseAction(t.bob(), "100266", bobVamp, bum);
        assertThat(CardRequirements.isBlockedByTargetingImmunity(
                t.game().view().currentGameAction().orElseThrow(), aliceVamp)).isTrue();
        assertThat(CardRequirements.isBlockedByTargetingImmunity(
                t.game().view().currentGameAction().orElseThrow(), otherAliceVamp)).isFalse();
    }

    // -------------------------------------------------------------------------
    // Group D: 2 Hunting Ground Locations
    // -------------------------------------------------------------------------

    @Test
    void gurchonHallGivesOneBloodToTwoOldestReadyVampires() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView oldest = t.spawnVampire(t.alice(), VAMP_CARDINAL, 2);    // cap 10, Cardinal
        CardView middle = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 2); // cap 6
        CardView youngest = t.spawnVampire(t.alice(), VAMP_BRUJAH_CAM, 2); // cap 5
        CardView gh = t.spawnHandCard(t.alice(), "100871");
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), gh);
        assertThat(gh.region()).isEqualTo(Region.IN_PLAY);

        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "100871:gain_blood", t.alice(), gh);
        assertThat(oldest.blood()).isEqualTo(3);
        assertThat(middle.blood()).isEqualTo(3);
        assertThat(youngest.blood()).isEqualTo(2);
    }

    @Test
    void kingstonPenitentiaryWorksForOwnerAndCanBeRentedByOtherMethuselah() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 2);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 2);
        CardView kp = t.spawnHandCard(t.alice(), "101060");
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), kp);
        assertThat(kp.region()).isEqualTo(Region.IN_PLAY);

        // Alice's unlock phase: standard Hunting Ground gain 1 blood
        t.enterUnlockPhase(t.alice());
        String hgActionId = kp.card().providedGameActionIds().getFirst();
        t.playAction(t.alice(), hgActionId, t.alice(), kp,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceVamp));
        assertThat(aliceVamp.blood()).isEqualTo(3);

        // Bob's unlock phase: Bob pays 1 pool to Alice, locks Kingston Penitentiary, gains 1 blood on bobVamp
        int alicePoolBefore = t.alice().pool();
        int bobPoolBefore = t.bob().pool();
        t.enterUnlockPhase(t.bob());
        t.playAction(t.bob(), "101060:rent", t.bob(), kp,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore + 1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(kp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobVamp.blood()).isEqualTo(3);
    }

    // -------------------------------------------------------------------------
    // Group E: 15 Discipline, Trifle, Clan Buff & One-Shot Masters
    // -------------------------------------------------------------------------

    @Test
    void agentOfPowerAndSpontaneousPowerGrantChosenDisciplineAndAgentBurnsOnDiscard() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView v1 = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 5);
        CardView v2 = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 5);
        CardView aop = t.spawnHandCard(t.alice(), "100025");
        CardView sp = t.spawnHandCard(t.alice(), "101855");
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 2);
        // Agent of Power (trifle) grants Protean to Alan (who has no printed Protean)
        t.playMaster(t.alice(), aop,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, v1),
                CardTestHarness.Arg.of(Attributes.OPTION, Disciplines.PROTEAN));
        assertThat(aop.region()).isEqualTo(Region.IN_PLAY);
        assertThat(v1.enumValue(Disciplines.PROTEAN, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.INFERIOR);

        // Spontaneous Power (cost 2 pool) grants Obfuscate to Bob's vampire v2
        int poolBefore = t.alice().pool();
        t.playMaster(t.alice(), sp,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, v2),
                CardTestHarness.Arg.of(Attributes.OPTION, Disciplines.OBFUSCATE));
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 2);
        assertThat(v2.enumValue(Disciplines.OBFUSCATE, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.INFERIOR);

        // Entering Alice's discard phase burns Agent of Power, removing Protean from Alan
        t.enterDiscardPhase(t.alice());
        assertThat(aop.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(v1.enumValue(Disciplines.PROTEAN, DisciplineLevel.class).value()).isNull();
        // Spontaneous Power remains in play
        assertThat(sp.region()).isEqualTo(Region.IN_PLAY);
    }

    @Test
    void ancestorSpiritAddsBleedAndVoteWhenCallingReferendum() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView laibon = t.spawnVampire(t.alice(), VAMP_LAIBON, 5); // cap 6, Laibon
        CardView as = t.spawnHandCard(t.alice(), "100061");
        CardView pol = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), as, CardTestHarness.Arg.of(Attributes.TARGET_MINION, laibon));
        assertThat(laibon.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, laibon, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(laibon)).isEqualTo(1);
    }

    @Test
    void bayAndHowlAndConvergenceMoveBloodToUncontrolledClanVampire() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView ga1 = t.spawnVampire(t.alice(), VAMP_GANGREL_ANTI, 4);
        CardView ga2 = t.spawnVampire(t.alice(), VAMP_GANGREL_ANTI, 4);
        CardView gaUnc = t.spawnUncontrolled(t.alice(), VAMP_GANGREL_ANTI, 1);
        CardView p1 = t.spawnVampire(t.alice(), VAMP_PANDER, 3);
        CardView pUnc = t.spawnUncontrolled(t.alice(), VAMP_PANDER, 0);
        CardView bah = t.spawnHandCard(t.alice(), "100143");
        CardView conv = t.spawnHandCard(t.alice(), "100421");
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), bah, CardTestHarness.Arg.of(Attributes.TARGET_CARD, gaUnc));
        assertThat(ga1.blood()).isEqualTo(3);
        assertThat(ga2.blood()).isEqualTo(3);
        assertThat(gaUnc.blood()).isEqualTo(3);

        t.playMaster(t.alice(), conv, CardTestHarness.Arg.of(Attributes.TARGET_CARD, pUnc));
        assertThat(p1.blood()).isEqualTo(2);
        assertThat(pUnc.blood()).isEqualTo(1);
    }

    @Test
    void bloodBuffCadetAndFeralSpiritApplyOngoingTraitsAndDisciplines() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bb = t.spawnVampire(t.alice(), VAMP_BLOOD_BROTHER, 4);
        DisciplineLevel sanBefore = bb.enumValue(Disciplines.SANGUINUS, DisciplineLevel.class).value();
        CardView uncSab = t.spawnUncontrolled(t.alice(), VAMP_SABBAT_NOBH, 2);
        CardView gangrel = t.spawnVampire(t.alice(), VAMP_GANGREL_ANTI, 4);
        CardView buff = t.spawnHandCard(t.alice(), "100196");
        CardView cadet = t.spawnHandCard(t.alice(), "100275");
        CardView feral = t.spawnHandCard(t.alice(), "100721");
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 3);
        // Blood Buff -> +1 level of Sanguinus
        t.playMaster(t.alice(), buff, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bb));
        DisciplineLevel expectedSan = sanBefore != null ? sanBefore.addLevel() : DisciplineLevel.INFERIOR;
        assertThat(bb.enumValue(Disciplines.SANGUINUS, DisciplineLevel.class).value()).isEqualTo(expectedSan);

        // Cadet -> attached to uncontrolled Sabbat vampire, grants Black Hand
        t.playMaster(t.alice(), cadet, CardTestHarness.Arg.of(Attributes.TARGET_CARD, uncSab));
        assertThat(CardRequirements.isBlackHand().test(t.game(), uncSab)).isTrue();

        // Feral Spirit -> Gangrel antitribu becomes Ahrimane, Sabbat, +1 [spi], sterile
        t.playMaster(t.alice(), feral, CardTestHarness.Arg.of(Attributes.TARGET_MINION, gangrel));
        assertThat(CardRequirements.hasClan("Ahrimane").test(t.game(), gangrel)).isTrue();
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), gangrel)).isTrue();
        assertThat(gangrel.enumValue(Disciplines.SPIRITUS, DisciplineLevel.class).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(CardRequirements.isSterile().test(t.game(), gangrel)).isTrue();
    }

    @Test
    void carnivaleBurnsForStealthAndDealWithTheDevilRefreshesHand() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tor = t.spawnVampire(t.alice(), VAMP_TOREADOR, 5);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 5);
        CardView carn = t.spawnHandCard(t.alice(), "100299");
        CardView dwtd = t.spawnHandCard(t.alice(), "100506");
        CardView oldHand1 = t.spawnHandCard(t.alice(), EQUIP_JACKET);
        CardView oldHand2 = t.spawnHandCard(t.alice(), EQUIP_JACKET);
        for (int i = 0; i < 14; i++) {
            t.spawnLibraryCard(t.alice(), EQUIP_JACKET);
        }
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), carn, CardTestHarness.Arg.of(Attributes.TARGET_MINION, tor));
        assertThat(carn.region()).isEqualTo(Region.IN_PLAY);

        // Deal with the Devil discards remaining hand and draws up to hand size (7)
        t.playMaster(t.alice(), dwtd);
        assertThat(oldHand1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(oldHand2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.alice().hand()).hasSize(7);

        // Carnivale burns for +1 stealth during Toreador's action
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), tor);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.playAction(t.alice(), "100299:stealth", tor, carn);
        assertThat(bleed.stealth()).isEqualTo(1);
        assertThat(carn.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void framingAnAncientGrudgeStripsPrinceFreeAndJusticarForThreePool() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_VENTRUE_ANTI, 4);
        CardView prince = t.spawnVampire(t.bob(), VAMP_PRINCE, 5);
        CardView justicar = t.spawnVampire(t.bob(), VAMP_JUSTICAR, 5);
        CardView f1 = t.spawnHandCard(t.alice(), "100787");
        CardView f2 = t.spawnHandCard(t.alice(), "100787");
        t.game().reconcile();

        int poolBefore = t.alice().pool();
        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), f1, CardTestHarness.Arg.of(Attributes.TARGET_MINION, prince));
        assertThat(prince.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(t.alice().pool()).isEqualTo(poolBefore);

        t.playMaster(t.alice(), f2, CardTestHarness.Arg.of(Attributes.TARGET_MINION, justicar));
        assertThat(justicar.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(t.alice().pool()).isEqualTo(poolBefore - 3);
    }

    @Test
    void infamousWarlockBlocksVotingAndSenseVibrationsLocksForPlusOneVote() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView titledTremereAnti = t.spawnVampire(t.bob(), VAMP_TREMERE_ANTI_TITLED, 6);
        CardView laibon = t.spawnVampire(t.alice(), VAMP_LAIBON, 5);
        laibon.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR);
        CardView iw = t.spawnHandCard(t.alice(), "100976");
        CardView sv = t.spawnHandCard(t.alice(), "101719");
        CardView pol = t.spawnHandCard(t.alice(), POL_ANARCHIST_UPRISING);
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 2);
        t.playMaster(t.alice(), iw, CardTestHarness.Arg.of(Attributes.TARGET_MINION, titledTremereAnti));
        t.playMaster(t.alice(), sv, CardTestHarness.Arg.of(Attributes.TARGET_MINION, laibon));

        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), POL_ANARCHIST_UPRISING, laibon, pol);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.advanceReferendumTo(ReferendumState.POLLING);

        // Infamous Warlock prevents titled Tremere antitribu from casting votes or ballots
        assertThat(ref.isMinionEligibleToVote(titledTremereAnti)).isFalse();
        assertThat(ref.totalVotesForMinion(titledTremereAnti)).isEqualTo(0);

        // Sense Vibrations locks to grant +1 vote to attached Laibon
        int baseVotes = ref.totalVotesForMinion(laibon);
        t.playAction(t.alice(), "101719:vote", laibon, sv);
        assertThat(sv.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.totalVotesForMinion(laibon)).isEqualTo(baseVotes + 1);
    }

    @Test
    void intoTheFireAndOutOfTheFryingPanChangeSectAsTrifles() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView cam = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 5);
        CardView itf = t.spawnHandCard(t.alice(), "101000");
        CardView ootfp = t.spawnHandCard(t.alice(), "101336");
        t.game().reconcile();

        t.enterMasterPhase(t.alice(), 1);
        t.playMaster(t.alice(), itf, CardTestHarness.Arg.of(Attributes.TARGET_MINION, cam));
        assertThat(CardRequirements.hasSect(Sect.SABBAT).test(t.game(), cam)).isTrue();
        assertThat(t.alice().masterActions()).isEqualTo(1); // trifle refunded master action

        t.playMaster(t.alice(), ootfp, CardTestHarness.Arg.of(Attributes.TARGET_MINION, cam));
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(t.game(), cam)).isTrue();
    }
}
