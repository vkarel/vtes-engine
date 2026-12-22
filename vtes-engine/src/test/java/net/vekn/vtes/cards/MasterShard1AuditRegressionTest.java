package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Masters Shard 1
 * ({@code MasterCardsAtoB.java}: {@code Abombwe} {@code 100009} through
 * {@code Burial Site Hunting Ground} {@code 102311}), covering all systemic engine
 * fixes, substantive remediations, and newly implemented stubs across Slices 1–3.
 */
class MasterShard1AuditRegressionTest {

    private static final String VAMP_VENTRUE = "200040";      // Alan Sovereign (Camarilla Ventrue, cap 6)
    private static final String VAMP_LAIBON = "200871";       // Lucian, the Perfect (Laibon Guruhi, cap 11)
    private static final String VAMP_SMALL = "200076";        // Anarch Convert (Anarch, cap 1)
    private static final String VAMP_TOREADOR = "200083";     // Andreas (Toreador, cap 9)
    private static final String VAMP_BRUJAH = "201635";       // Adelino Da Silva (Brujah, cap 5)
    private static final String VAMP_SABBAT = "201733";       // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_TREMERE = "200025";      // Tremere (cap 7)
    private static final String VAMP_GARGOYLE = "200251";     // Gargoyle
    private static final String VAMP_OSEBO = "200095";        // Osebo
    private static final String ALLY_CARLTON = "100298";      // Carlton Van Wyk (Ally)
    private static final String EQUIP_MAGNUM = "100001";      // .44 Magnum (ranged)
    private static final String EQUIP_IVORY_BOW = "101014";   // Ivory Bow (exempt from Anachronism)
    private static final String EQUIP_KERRIE = "101039";      // Kerrie (hybrid melee/ranged, [LSJ 20060825])
    private static final String EQUIP_KEVLAR = "101040";      // Kevlar Vest (non-electronic/vehicle/weapon Equipment, 2 pool)

    @Test
    void all69MasterShard1CardsAreRegisteredAndImplementedWithAccurateTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> shard1Ids = List.of(
                "100009", "100012", "102368", "100015", "100017", "100018", "100019", "100023",
                "100025", "100026", "100035", "100037", "100041", "100049", "100050", "100052",
                "100054", "100055", "100058", "100061", "100067", "100070", "100073", "100081",
                "100082", "100085", "102369", "100095", "100096", "100098", "100101", "100104",
                "100106", "100108", "100114", "100120", "100126", "102371", "100135", "100136",
                "100140", "100141", "100143", "100154", "100156", "102287", "100165", "102351",
                "100172", "100178", "100181", "100184", "100186", "100188", "100196", "100199",
                "100207", "100216", "100221", "100242", "100245", "100247", "102236", "100258",
                "100260", "100261", "100268", "100269", "102311");
        assertThat(shard1Ids).hasSize(69);

        for (String id : shard1Ids) {
            Card c = t.cards().byId(id);
            assertThat(c).as("Card %s registered", id).isNotNull();
            assertThat(c.isImplemented()).as("Card %s (%s) implemented", id, c.name()).isTrue();
        }
        // Key metadata checks fixed in Pass 1A/1B
        assertThat(t.cards().byId("100017").isUnique()).isTrue();
        assertThat(t.cards().byId("100023").isUnique()).isTrue();
        assertThat(t.cards().byId("102371").isUnique()).isTrue();
        assertThat(t.cards().byId("102371").isLocation()).isTrue();
        assertThat(t.cards().byId("100178").isUnique()).isTrue();
        assertThat(t.cards().byId("100216").isUnique()).isTrue();
        assertThat(t.cards().byId("102236").isUnique()).isTrue();
        assertThat(t.cards().byId("102236").isLocation()).isTrue();
        assertThat(t.cards().byId("100258").isUnique()).isTrue();
        assertThat(t.cards().byId("100165").get(Attributes.SECT)).isEqualTo(Sect.SABBAT.name());
        assertThat(t.cards().byId("100085").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("100012").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("100067").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("100141").hasSubtype("Out-of-turn")).isTrue();
        assertThat(t.cards().byId("100261").hasSubtype("Out-of-turn")).isTrue();
        // Agent of Power (100025): Discipline card visible to diablerie/Bima ([LSJ 20071001-1])
        CardView aop = t.spawnHandCard(t.alice(), "100025");
        assertThat(StandardGameActions.isDisciplineCard(aop)).isTrue();
    }

    @Test
    void abombweRequiresLaibonOrProteanAndAnachronismExemptsIvoryBowAndBlocksKerrie() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nonLaibon = t.spawnVampire(t.alice(), VAMP_VENTRUE, 6); // no pro, Camarilla
        CardView abombwe = t.spawnHandCard(t.alice(), "100009");
        t.enterMasterPhase(t.alice(), 2);
        // Abombwe cannot be played when no Laibon or [pro] vampire is in play
        assertThat(t.game().gameActionDefinitions().byId("100009")
                .isUsable(t.game(), abombwe, t.alice())).isFalse();
        // Give a torpor Laibon vampire -> Abombwe becomes usable (torpor allowed!)
        CardView torporLaibon = t.spawnTorporVampire(t.alice(), VAMP_LAIBON, 5);
        t.game().reconcile();
        assertThat(t.game().gameActionDefinitions().byId("100009")
                .isUsable(t.game(), abombwe, t.alice())).isTrue();
        assertThat(torporLaibon.region()).isEqualTo(Region.TORPOR);

        // Anachronism (100050): exempts Ivory Bow (101014), burns .44 Magnum & Kerrie ([LSJ 20060825]), blocks future ranged equip
        assertThat(StandardCardFollowUpActions.isRangedWeaponOtherThanIvoryBow(t.cards().byId(EQUIP_IVORY_BOW))).isFalse();
        assertThat(StandardCardFollowUpActions.isRangedWeaponOtherThanIvoryBow(t.cards().byId(EQUIP_MAGNUM))).isTrue();
        assertThat(StandardCardFollowUpActions.isRangedWeaponOtherThanIvoryBow(t.cards().byId(EQUIP_KERRIE))).isTrue();

        CardView elder = t.spawnVampire(t.bob(), VAMP_LAIBON, 8);
        CardView bow = t.attachInPlayCard(t.bob(), elder, EQUIP_IVORY_BOW);
        CardView kerrie = t.attachInPlayCard(t.bob(), elder, EQUIP_KERRIE);
        CardView anach = t.spawnHandCard(t.alice(), "100050");
        t.playMaster(t.alice(), anach, Arg.of(Attributes.TARGET_MINION, elder));
        assertThat(bow.region()).isEqualTo(Region.IN_PLAY);       // Ivory Bow survives!
        assertThat(kerrie.region()).isEqualTo(Region.ASH_HEAP);   // Hybrid Kerrie burns!
        assertThat(elder.booleanValue(Attributes.CANNOT_HAVE_OR_USE_RANGED_WEAPONS, false).value()).isTrue();

        // Ongoing restriction prevents equipping another ranged weapon from hand
        CardView magnumHand = t.spawnHandCard(t.bob(), EQUIP_MAGNUM);
        t.enterMinionPhase(t.bob());
        assertThat(t.game().gameActionDefinitions().byId(EQUIP_MAGNUM)
                .isUsable(t.game(), magnumHand, elder)).isFalse();
        assertThat(nonLaibon.isInPlay()).isTrue();
    }

    @Test
    void achingBeautyBurnsOnlyWhenBlockedAndAnarchRailroadCannotBeHijackedByOpponent() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView tor = t.spawnVampire(t.alice(), VAMP_TOREADOR, 6);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_VENTRUE, 5);
        t.attachInPlayCard(t.alice(), tor, "100018"); // Aching Beauty
        t.enterMinionPhase(t.alice());

        int bobPoolBefore = t.bob().pool();
        t.declareBleed(t.alice(), tor);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), blocker);
        // Block attempted (not yet blocked): Aching Beauty has NOT burned pool yet!
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);
        t.passActionImpulse(t.bob()).declareBlocked(t.alice()).passActionImpulse(t.bob());
        // Now blocked -> burned 1 pool before block resolution ([ANK 20220116])
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // Anarch Railroad (100054): Bob's acting Anarch cannot hijack Alice's Anarch Railroad!
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView aliceRailroad = t2.spawnInPlayCard(t2.alice(), "100054");
        t2.alice().attachView(aliceRailroad);
        CardView bobAnarch = t2.spawnVampire(t2.bob(), VAMP_SMALL, 1);
        CardView aliceBlocker = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 5);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.bob());
        t2.declareBleed(t2.bob(), bobAnarch);
        t2.passActionImpulse(t2.bob()).declareBlock(t2.alice(), aliceBlocker).passActionImpulse(t2.alice());
        assertThat(bobAnarch.usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.ANARCH_RAILROAD_STEALTH);
    }

    @Test
    void arcaneLibraryUncappedTheBarrensControllerAndCancelWindowAndArtOfLoveTemporaryReturn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView unc = t.spawnUncontrolled(t.alice(), VAMP_TREMERE, 7); // cap 7 Tremere, already at 7 blood
        CardView lib = t.spawnInPlayCard(t.alice(), "100081");
        t.alice().attachView(lib);
        t.game().reconcile();
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        t.playAction(t.alice(), "100081:use", t.alice(), lib, Arg.of(Attributes.TARGET_MINION, unc));
        // Uncontrolled Tremere is NOT capped at capacity!
        assertThat(unc.blood()).isEqualTo(8);

        // The Barrens (100135): Bob cannot use Alice's The Barrens, and it is forbidden in CANCEL_WINDOW ([RTR 20040501])
        CardView barrens = t.spawnInPlayCard(t.alice(), "100135");
        t.alice().attachView(barrens);
        t.spawnHandCard(t.alice(), "100104");
        t.spawnHandCard(t.bob(), "100104");
        t.game().reconcile();
        t.enterMasterPhase(t.bob(), 1);
        assertThat(t.bob().usableGameActions()).extracting(d -> d.id()).doesNotContain("100135:use");
        t.enterMasterPhase(t.alice(), 1);
        t.game().view().setWindow(GameWindow.CANCEL_WINDOW);
        assertThat(t.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("100135:use");

        // The Art of Love (100096): temporarily steals opponent's ally and returns it at end of turn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView torAnti = t2.spawnVampire(t2.alice(), "200082", 5);
        torAnti.set(Attributes.CLAN, "Toreador antitribu");
        CardView bobAlly = t2.spawnAlly(t2.bob(), ALLY_CARLTON, 3);
        CardView artOfLove = t2.spawnHandCard(t2.alice(), "100096");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), artOfLove, Arg.of(Attributes.TARGET_MINION, bobAlly));
        assertThat(bobAlly.controllerId()).isEqualTo(t2.alice().id());
        assertThat(bobAlly.optionalId(Attributes.TEMPORARY_CONTROL_RETURN_TO)).contains(t2.bob().id());
        assertThat(bobAlly.optionalId(Attributes.TEMPORARY_CONTROL_STEALER)).contains(t2.alice().id());
        // End of turn returns ally to Bob
        StandardGameActions.returnTemporaryControlMinions(t2.game());
        assertThat(bobAlly.controllerId()).isEqualTo(t2.bob().id());
    }

    @Test
    void artisticallyIneptBrainwashBlindSpotBloodDollAndBureaucraticOverloadFixes() {
        // 1. Artistically Inept (100101): Toreador cannot block attached Brujah, and Toreador receives 100101:burn
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView brujah = t1.spawnVampire(t1.alice(), VAMP_BRUJAH, 5);
        CardView tor = t1.spawnVampire(t1.bob(), VAMP_TOREADOR, 6);
        CardView ai = t1.attachInPlayCard(t1.alice(), brujah, "100101");
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), brujah);
        t1.passActionImpulse(t1.alice());
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> t1.declareBlock(t1.bob(), tor))
                .isInstanceOf(net.vekn.vtes.exceptions.EngineInvalidArgumentException.class);
        t1.resolveCurrentActionUnblocked();
        t1.enterMinionPhase(t1.bob());
        assertThat(tor.usableGameActions()).extracting(d -> d.id()).contains("100101:burn");
        assertThat(ai.isInPlay()).isTrue();

        // 2. Brainwash (100245): blocks influence transfers, remains in play on uncontrolled, broadcasts 100245:burn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView unc = t2.spawnUncontrolled(t2.bob(), VAMP_SMALL, 1);
        CardView bobReady = t2.spawnVampire(t2.bob(), VAMP_VENTRUE, 5);
        CardView bw = t2.spawnHandCard(t2.alice(), "100245");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), bw, Arg.of(Attributes.TARGET_CARD, unc));
        assertThat(bw.isInPlay()).isTrue();
        t2.enterPhase(t2.bob(), Phase.INFLUENCE);
        t2.bob().set(Attributes.TRANSFERS, 4);
        assertThat(unc.usableGameActions()).extracting(d -> d.id())
                .doesNotContain(StandardGameActions.INFLUENCE_TO, StandardGameActions.INFLUENCE_FROM);
        t2.enterMinionPhase(t2.bob());
        assertThat(bobReady.usableGameActions()).extracting(d -> d.id()).contains("100245:burn");

        // 3. Blood Doll (100199): attaches to torpor vampire and moves pool to blood above capacity without locking
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView torporVamp = t3.spawnTorporVampire(t3.alice(), VAMP_SMALL, 1); // cap 1, blood 1
        CardView bd = t3.spawnHandCard(t3.alice(), "100199");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), bd, Arg.of(Attributes.TARGET_MINION, torporVamp));
        assertThat(bd.attachedToId()).contains(torporVamp.id());
        t3.playAction(t3.alice(), "100199:pool_to_blood", torporVamp, bd);
        assertThat(torporVamp.blood()).isEqualTo(2); // uncapped above capacity 1!
        assertThat(bd.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bd.isUsedThisTurn()).isTrue();

        // 4. Bureaucratic Overload (100269): contests uniqueness + surcharges non-card political actions (Black Forest Base)
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView bo1 = t4.spawnHandCard(t4.alice(), "100269");
        CardView bo2 = t4.spawnHandCard(t4.bob(), "100269");
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playMaster(t4.alice(), bo1);
        CardView sab = t4.spawnVampire(t4.alice(), VAMP_SABBAT, 6);
        CardView bfb = t4.spawnInPlayCard(t4.alice(), "100165");
        t4.alice().attachView(bfb);
        t4.game().reconcile();
        var polDef = t4.game().gameActionDefinitions().byId("100165:pol");
        var polCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t4.game(), bfb.card(), bfb, GameActionType.ACTION, sab, t4.alice(), null, 0, 0, 0, 0, 0, 0, polDef));
        assertThat(polCost.bloodCost()).isEqualTo(1); // +1 blood from Bureaucratic Overload!
        t4.enterMasterPhase(t4.bob(), 1);
        t4.playMaster(t4.bob(), bo2);
        assertThat(bo1.isContested()).isTrue();
        assertThat(bo2.isContested()).isTrue();
    }

    @Test
    void blessedResilienceRequiresBurnedFromPlayAndBrujahDebateLocksTorporBrujahAndAllowsAllyBurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView vNotFromPlay = t.spawnVampire(t.alice(), "200018", 2);
        vNotFromPlay.set(Disciplines.FORTITUDE, "INFERIOR");
        vNotFromPlay.set(Disciplines.NECROMANCY, "INFERIOR");
        vNotFromPlay.moveTo(Region.ASH_HEAP); // NOT burned from play!
        CardView br = t.spawnHandCard(t.alice(), "100181");
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.game().gameActionDefinitions().byId("100181")
                .isUsable(t.game(), br, t.alice())).isFalse();

        // Brujah Debate (100260): oldest Brujah in torpor is eligible ([LSJ 20010508]) & clanless Ally can burn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView torporOldBrujah = t2.spawnTorporVampire(t2.alice(), VAMP_BRUJAH, 5); // cap 5 Brujah in torpor
        torporOldBrujah.set(Attributes.CAPACITY, 8);
        CardView readyYoungBrujah = t2.spawnVampire(t2.alice(), VAMP_BRUJAH, 4);
        readyYoungBrujah.set(Attributes.CAPACITY, 4);
        CardView ally = t2.spawnAlly(t2.bob(), ALLY_CARLTON, 3);
        CardView debate = t2.spawnInPlayCard(t2.alice(), "100260");
        t2.alice().attachView(debate);
        t2.game().reconcile();
        assertThat(net.vekn.vtes.cards.library.LibraryMasterHelpers.oldestReadyBrujahIds(t2.game(), t2.alice().id()))
                .containsExactly(torporOldBrujah.id());
        t2.enterMinionPhase(t2.bob());
        assertThat(ally.usableGameActions()).extracting(d -> d.id()).contains("100260:burn");
    }

    @Test
    void stubsAshurTabletsBountyBritishMuseumBrothersGrimmAndBleedingTheVineWorkEndToEnd() {
        // 1. Ashur Tablets (100106): 1/turn play limit + 3rd copy removes all copies in play & gains +3 pool
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView ash1 = t1.spawnInPlayCard(t1.alice(), "100106");
        t1.alice().attachView(ash1);
        CardView ash2 = t1.spawnInPlayCard(t1.alice(), "100106");
        t1.alice().attachView(ash2);
        CardView bobAsh = t1.spawnInPlayCard(t1.bob(), "100106");
        t1.bob().attachView(bobAsh);
        CardView ash3 = t1.spawnHandCard(t1.alice(), "100106");
        CardView ashExtra = t1.spawnHandCard(t1.alice(), "100106");
        t1.enterMasterPhase(t1.alice(), 2);
        int poolBefore = t1.alice().pool();
        t1.playMaster(t1.alice(), ash3);
        assertThat(t1.alice().pool()).isEqualTo(poolBefore + 3);
        assertThat(ash1.region()).isEqualTo(Region.REMOVED);
        assertThat(ash2.region()).isEqualTo(Region.REMOVED);
        assertThat(ash3.region()).isEqualTo(Region.REMOVED);
        assertThat(bobAsh.region()).isEqualTo(Region.REMOVED);
        // Cannot play a second Ashur Tablets this turn!
        assertThat(t1.game().gameActionDefinitions().byId("100106")
                .isUsable(t1.game(), ashExtra, t1.alice())).isFalse();

        // 2. The British Museum, London (102236): +1 hand size & -1 pool on non-electronic/vehicle/weapon equipment
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vamp = t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 5);
        int baseHandSize = t2.alice().handSize();
        CardView museum = t2.spawnHandCard(t2.alice(), "102236");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playMaster(t2.alice(), museum);
        assertThat(t2.alice().handSize()).isEqualTo(baseHandSize + 1);
        Card kevlarCard = t2.cards().byId(EQUIP_KEVLAR);
        var discounted = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), kevlarCard, null, GameActionType.ACTION, vamp, t2.alice(), null, 0, 2, 0, 0));
        assertThat(discounted.poolCost()).isEqualTo(1); // 2 - 1 = 1!

        // 3. Bounty (100242): enters with X+1 counters
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView target = t3.spawnVampire(t3.bob(), VAMP_VENTRUE, 5);
        CardView bounty = t3.spawnHandCard(t3.alice(), "100242");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playMaster(t3.alice(), bounty,
                Arg.of(Attributes.TARGET_MINION, target),
                Arg.of(Attributes.AMOUNT, "2"));
        assertThat(bounty.optionalInteger(Attributes.BOUNTY_COUNTERS, 0)).isEqualTo(3);

        // 4. Bleeding the Vine (100178): unique non-OOT master, locks in CANCEL_WINDOW to cancel opponent's Master & refund 1 MPA
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView btv = t4.spawnInPlayCard(t4.alice(), "100178");
        t4.alice().attachView(btv);
        CardView bobAsc = t4.spawnHandCard(t4.bob(), "100104");
        t4.game().reconcile();
        t4.enterMasterPhase(t4.bob(), 1);
        t4.chooseAction(t4.bob(), "100104", t4.bob(), bobAsc);
        // CANCEL_WINDOW opens with priority on Alice -> Alice locks Bleeding the Vine to cancel!
        t4.playAction(t4.alice(), "100178:cancel", t4.alice(), btv);
        assertThat(btv.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(t4.bob().pool()).isEqualTo(20); // Ascendance canceled
        assertThat(t4.bob().masterActions()).isEqualTo(1); // refunded 1 MPA!

        // 5. Brothers Grimm (100258): reaches 5 counters in unlock phase -> burns and gains +5 pool
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView bg = t5.spawnInPlayCard(t5.alice(), "100258");
        t5.alice().attachView(bg);
        bg.set(Attributes.BROTHERS_GRIMM_COUNTERS, 4);
        t5.game().reconcile();
        int alicePoolBefore = t5.alice().pool();
        t5.enterUnlockPhase(t5.alice());
        t5.playAction(t5.alice(), "100258:unlock_counter", t5.alice(), bg);
        assertThat(bg.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t5.alice().pool()).isEqualTo(alicePoolBefore + 5);
    }

    @Test
    void alvusiaLastCounterStrengthSurvivesBurnAndBurialSiteHealsWraithAllyAndRejectsNonPathVampire() {
        // Alvusia (100041): burning the LAST counter still grants +1 strength for the current action!
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_TREMERE, 5); // allows slave Gargoyle Fidus to act
        CardView garg = t1.spawnVampire(t1.alice(), "200467", 4); // Fidus (slave Gargoyle)
        CardView alv = t1.spawnInPlayCard(t1.alice(), "100041");
        t1.alice().attachView(alv);
        alv.set(Attributes.COUNTERS, 1);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());
        t1.declareBleed(t1.alice(), garg);
        int baseStr = garg.integerValue(Attributes.STRENGTH, 1).value();
        t1.playAction(t1.alice(), "100041:buff", t1.alice(), alv,
                Arg.of(Attributes.OPTION, "STRENGTH"),
                Arg.of(Attributes.TARGET_MINION, garg));
        assertThat(alv.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(garg.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(baseStr + 1);

        // Burial Site Hunting Ground (102311): rejects non-Path-of-Death vampire; heals Wraith/Zombie ally +1 life
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_VENTRUE, 3); // NOT Path of Death and the Soul!
        CardView bshg = t2.spawnInPlayCard(t2.alice(), "102311");
        t2.alice().attachView(bshg);
        t2.game().reconcile();
        t2.enterUnlockPhase(t2.alice());
        assertThat(t2.alice().usableGameActions()).extracting(d -> d.id()).doesNotContain("102311_2");

        // Spawn a damaged Zombie ally that can gain life (Freakish Conglomeration 102324, starting life 3)
        CardView zombie = t2.spawnAlly(t2.alice(), "102324", 2);
        t2.game().reconcile();
        t2.playAction(t2.alice(), "102311_2", t2.alice(), bshg, Arg.of(Attributes.TARGET_MINION, zombie));
        assertThat(zombie.optionalInteger(Attributes.LIFE, 0)).isEqualTo(3);
    }
}
