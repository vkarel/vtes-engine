package net.vekn.vtes.cards;

import net.vekn.vtes.enums.*;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 52 Wave 17 Master cards implemented in
 * {@code net.vekn.vtes.cards.library.master}.
 */
class MasterWave17Test {

    // Verified test vampires & cards
    private static final String VAMP_BRUJAH_PRINCE = "201155";   // Rake (G1, Brujah, Prince, cap 6)
    private static final String VAMP_JUSTICAR = "200095";        // Angus the Unruled (G1, Camarilla, Justicar, cap 10)
    private static final String VAMP_TREMERE = "201623";         // Abraham DuSable (Tremere, cap 8)
    private static final String VAMP_SLAVE_GARGOYLE = "200467";  // Fidus (G2, Gargoyle, slave, cap 4)
    private static final String VAMP_DAUGHTER = "200026";        // Aimee Laroux (Daughter of Cacophony, cap 2)
    private static final String VAMP_SAMEDI = "200006";          // Abebe (Samedi, cap 4)
    private static final String VAMP_BLACK_HAND = "200038";      // Al-Muntathir (Black Hand, Sabbat, cap 8)
    private static final String VAMP_SABBAT = "201733";          // Aaradhya (Sabbat, Cardinal, cap 10)
    private static final String VAMP_SABBAT_LOW = "200003";      // Aaron Duggan (Lasombra, Sabbat, cap 2)
    private static final String VAMP_BANU_IND = "200035";        // Al-Ashrad (Banu Haqim, Independent, cap 9)
    private static final String VAMP_GIOVANNI = "200010";        // Accorri Giovanni (Giovanni, cap 6)
    private static final String VAMP_TOR_ANTI = "200067";        // Amber (Toreador antitribu, cap 5, non-titled)
    private static final String VAMP_KIASYD = "200172";          // Bartholomew (Kiasyd, cap 8)
    private static final String VAMP_MINISTRY = "200001";        // Aabbt Kindred (Ministry, cap 4)
    private static final String VAMP_TREMERE_ANTI = "200152";    // Ayelea (Tremere antitribu, cap 10)
    private static final String VAMP_HARBINGER = "200019";       // Agaitas (Harbinger of Skulls, cap 6)
    private static final String VAMP_CAITIFF = "200312";         // Dan Murdock (Caitiff, cap 3)
    private static final String VAMP_BAALI_INF = "200520";       // Giotto Verducci (Baali, infernal, cap 7)
    private static final String VAMP_BAALI_YOUNG = "200605";     // The Horde (Baali, infernal, cap 3)
    private static final String VAMP_NOS_ANTI = "200002";        // Aaron Bathurst (Nosferatu antitribu, cap 4)
    private static final String VAMP_MALKAVIAN = "200045";       // Aleph (Malkavian, cap 4)
    private static final String VAMP_VENTRUE = "201529";         // Alexa Draper (Ventrue, Prince, cap 8)
    private static final String VAMP_SCARCE = "200206";          // Blanche Hill (Salubri, scarce, cap 6)

    private static final String ALLY_MUMMY = "101527";           // Qetu the Evil Doer (Mummy)
    private static final String EQUIP_MAGNUM = "100001";         // .44 Magnum (weapon)
    private static final String COMBAT_POT = "100271";           // Burning Wrath ([pot] Combat)
    private static final String ACTION_THA = "100088";           // Armor of Terra ([tha] Action)
    private static final String CARD_GOVERN = "100845";          // Govern the Unaligned
    private static final String POL_ANARCHIST_UPRISING = "100059";
    private static final String LOC_ACADEMY = "100015";          // Academic Hunting Ground (location)

    private static final List<String> ALL_52_IDS = List.of(
            // Part 1 (18)
            "100035", "100041", "100073", "100140", "100186", "100207",
            "100277", "102269", "100302", "100314", "100385", "100402",
            "100420", "100424", "100546", "100548", "100590", "100779",
            // Part 2 (17)
            "100831", "100853", "100880", "100884", "100906", "100908",
            "100926", "100967", "100979", "100993", "100997", "101036",
            "101076", "101346", "101352", "101361", "101431",
            // Part 3 (17)
            "102368", "102375", "102378", "102387", "102366", "101726",
            "101749", "101802", "101842", "101849", "102390", "101868",
            "101956", "101157", "101172", "101881", "102108");

    private static boolean isLocked(CardView view) {
        return view.optionalBoolean(Attributes.LOCKED, false);
    }

    private static void resolveUnblocked(CardTestHarness t) {
        t.resolveCurrentActionUnblocked();
    }

    @Test
    void all52Wave17MastersAreRegisteredWithRealDefinitions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_52_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 17 master: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Master %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // Part 1: 18 Master Cards
    // -------------------------------------------------------------------------

    @Test
    void part1MastersLocationsAurasAndContracts() {
        // 1. Al's Army Apparatus (100035): minion phase lock -> search library for weapon to hand, discard 1
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_BRUJAH_PRINCE, 5);
        CardView apparatus = t1.spawnHandCard(t1.alice(), "100035");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playAction(t1.alice(), "100035", t1.alice(), apparatus);
        assertThat(apparatus.region()).isEqualTo(Region.IN_PLAY);
        CardView weapon = t1.spawnLibraryCard(t1.alice(), EQUIP_MAGNUM);
        CardView discardMe = t1.spawnHandCard(t1.alice(), CARD_GOVERN);
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100035:search_weapon", t1.alice(), apparatus,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, weapon.id()));
        // Follow-up discard prompt runs after searched weapon enters hand
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, discardMe.id());
        assertThat(isLocked(apparatus)).isTrue();
        assertThat(weapon.region()).isEqualTo(Region.HAND);
        assertThat(discardMe.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Alvusia (100041): enters with counters for Tremere + Gargoyle; burn counter -> slave Gargoyle +1 strength
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_TREMERE, 5);
        CardView garg = t2.spawnVampire(t2.alice(), VAMP_SLAVE_GARGOYLE, 4);
        CardView alvusia = t2.spawnHandCard(t2.alice(), "100041");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playAction(t2.alice(), "100041", t2.alice(), alvusia);
        assertThat(alvusia.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        t2.enterMinionPhase(t2.alice());
        t2.declareBleed(t2.alice(), garg);
        int baseStr = garg.integerValue(Attributes.STRENGTH, 1).value();
        t2.playAction(t2.alice(), "100041:buff", t2.alice(), alvusia,
                CardTestHarness.Arg.of(Attributes.OPTION, "STRENGTH"),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, garg.id()));
        assertThat(garg.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(baseStr + 1);
        assertThat(alvusia.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // 3. Antediluvian Awakening (100073): active player burns 1 pool on unlock phase end
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView aw = t3.spawnHandCard(t3.alice(), "100073");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playAction(t3.alice(), "100073", t3.alice(), aw);
        int bobPoolBefore = t3.bob().pool();
        t3.enterUnlockPhase(t3.bob());
        t3.playAction(t3.bob(), "100073:unlock_burn", t3.bob(), aw);
        assertThat(t3.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // 4. Bastille Opera House (100140): lock during polling -> direct votes = ready Daughters of Cacophony
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        t4.spawnVampire(t4.alice(), VAMP_DAUGHTER, 2);
        CardView voter = t4.spawnVampire(t4.alice(), VAMP_JUSTICAR, 6);
        CardView bastille = t4.spawnHandCard(t4.alice(), "100140");
        CardView pol = t4.spawnHandCard(t4.alice(), POL_ANARCHIST_UPRISING);
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playAction(t4.alice(), "100140", t4.alice(), bastille);
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), POL_ANARCHIST_UPRISING, voter, pol);
        resolveUnblocked(t4);
        ReferendumView ref4 = t4.advanceReferendumTo(ReferendumState.POLLING);
        int availBefore = ref4.availableVotesForPlayer(t4.alice());
        t4.playAction(t4.alice(), "100140:votes", t4.alice(), bastille);
        assertThat(isLocked(bastille)).isTrue();
        assertThat(ref4.availableVotesForPlayer(t4.alice())).isEqualTo(availBefore + 1);

        // 5. Blessings of the Loa (100186): Samedi cap 4+ gets +1 bleed per torpored vampire prey controls
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView samedi = t5.spawnVampire(t5.alice(), VAMP_SAMEDI, 4);
        t5.spawnTorporVampire(t5.bob(), VAMP_SABBAT_LOW, 1);
        t5.spawnTorporVampire(t5.bob(), VAMP_DAUGHTER, 1);
        CardView loa = t5.spawnHandCard(t5.alice(), "100186");
        t5.enterMasterPhase(t5.alice(), 1);
        t5.playAction(t5.alice(), "100186", t5.alice(), loa);
        t5.enterMinionPhase(t5.alice());
        ActionView bleed5 = t5.declareBleed(t5.alice(), samedi);
        assertThat(bleed5.bleedAmount()).isGreaterThanOrEqualTo(3);

        // 6. Blood Puppy (100207): enters with 3 blood; unlock BURN_ALL moves all blood to pool & burns
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView puppy = t6.spawnHandCard(t6.alice(), "100207");
        t6.enterMasterPhase(t6.alice(), 1);
        t6.playAction(t6.alice(), "100207", t6.alice(), puppy);
        assertThat(puppy.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        int poolBefore6 = t6.alice().pool();
        t6.enterUnlockPhase(t6.alice());
        t6.playAction(t6.alice(), "100207:unlock_use", t6.alice(), puppy,
                CardTestHarness.Arg.of(Attributes.OPTION, "BURN_ALL"));
        assertThat(t6.alice().pool()).isEqualTo(poolBefore6 + 3);
        assertThat(puppy.region()).isEqualTo(Region.ASH_HEAP);

        // 7. Cairo Int'l Airport (100277): directed action burns 1 blood from prey's uncontrolled minion
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView actor7 = t7.spawnVampire(t7.alice(), VAMP_TREMERE, 5);
        CardView bobUnc = t7.spawnUncontrolled(t7.bob(), VAMP_SABBAT_LOW, 2);
        CardView cairo = t7.spawnHandCard(t7.alice(), "100277");
        t7.enterMasterPhase(t7.alice(), 1);
        t7.playAction(t7.alice(), "100277", t7.alice(), cairo);
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "100277:burn_uncontrolled_blood", actor7, cairo,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobUnc.id()));
        resolveUnblocked(t7);
        assertThat(bobUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 8. Camarilla Conclave (102269): 4 counters; burn 1 for +1 stealth on Camarilla political action
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView justicar = t8.spawnVampire(t8.alice(), VAMP_JUSTICAR, 6);
        CardView blocker8 = t8.spawnVampire(t8.bob(), VAMP_TREMERE, 5);
        CardView conclave = t8.spawnHandCard(t8.alice(), "102269");
        CardView pol8 = t8.spawnHandCard(t8.alice(), POL_ANARCHIST_UPRISING);
        t8.enterMasterPhase(t8.alice(), 1);
        t8.playAction(t8.alice(), "102269", t8.alice(), conclave);
        assertThat(conclave.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(4);
        t8.enterMinionPhase(t8.alice());
        t8.playAction(t8.alice(), POL_ANARCHIST_UPRISING, justicar, pol8);
        ActionView act8 = t8.currentAction();
        int stealthBefore = act8.stealth();
        blocker8.set(Attributes.INTERCEPT, stealthBefore);
        t8.passActionImpulseTo(t8.bob());
        t8.declareBlock(t8.bob(), blocker8);
        t8.passActionImpulseTo(t8.alice());
        t8.playAction(t8.alice(), "102269:use", t8.alice(), conclave,
                CardTestHarness.Arg.of(Attributes.OPTION, "STEALTH"));
        assertThat(act8.stealth()).isEqualTo(stealthBefore + 1);
        assertThat(conclave.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // 9. Carthage Remembered (100302): Brujah prince gets +1 stealth on bleed actions
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView brujahPrince = t9.spawnVampire(t9.alice(), VAMP_BRUJAH_PRINCE, 5);
        CardView carthage = t9.spawnHandCard(t9.alice(), "100302");
        t9.enterMasterPhase(t9.alice(), 1);
        t9.playAction(t9.alice(), "100302", t9.alice(), carthage);
        t9.enterMinionPhase(t9.alice());
        ActionView bleed9 = t9.declareBleed(t9.alice(), brujahPrince);
        assertThat(bleed9.stealth()).isEqualTo(1);

        // 10. Census Taker (100314): attached to Black Hand; lock to give another Sabbat +1 bleed
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView bh = t10.spawnVampire(t10.alice(), VAMP_BLACK_HAND, 5);
        CardView sab = t10.spawnVampire(t10.alice(), VAMP_SABBAT, 6);
        CardView ct = t10.spawnHandCard(t10.alice(), "100314");
        t10.enterMasterPhase(t10.alice(), 1);
        t10.playAction(t10.alice(), "100314", t10.alice(), ct,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bh.id()));
        t10.enterMinionPhase(t10.alice());
        ActionView bleed10 = t10.declareBleed(t10.alice(), sab);
        int bleedBefore10 = bleed10.bleedAmount();
        t10.playAction(t10.alice(), "100314:support", bh, ct,
                CardTestHarness.Arg.of(Attributes.OPTION, "BLEED"),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, sab.id()));
        assertThat(isLocked(bh)).isTrue();
        assertThat(bleed10.bleedAmount()).isEqualTo(bleedBefore10 + 1);
    }

    @Test
    void part1RemainingMastersContractsSearchAndVotes() {
        // 11. Communal Haven: Cathedral (100385): lock in master phase to move blood between ready Sabbat vampires
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView sab1 = t11.spawnVampire(t11.alice(), VAMP_SABBAT, 5);
        CardView sab2 = t11.spawnVampire(t11.alice(), VAMP_SABBAT_LOW, 0);
        CardView cathedral = t11.spawnHandCard(t11.alice(), "100385");
        t11.enterMasterPhase(t11.alice(), 1);
        t11.playAction(t11.alice(), "100385", t11.alice(), cathedral);
        t11.playAction(t11.alice(), "100385:transfer", t11.alice(), cathedral,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, sab1.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION_2, sab2.id()),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2"),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ""));
        assertThat(isLocked(cathedral)).isTrue();
        assertThat(sab1.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(sab2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 12. Conductor (100402): unlocked Daughters of Cacophony get +1 vote
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView d1 = t12.spawnVampire(t12.alice(), VAMP_DAUGHTER, 2);
        CardView d2 = t12.spawnVampire(t12.alice(), VAMP_DAUGHTER, 2);
        CardView conductor = t12.spawnHandCard(t12.alice(), "100402");
        t12.enterMasterPhase(t12.alice(), 1);
        t12.playAction(t12.alice(), "100402", t12.alice(), conductor,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, d1.id()));
        assertThat(d1.integerValue(Attributes.VOTES, 0).value()).isEqualTo(1);
        assertThat(d2.integerValue(Attributes.VOTES, 0).value()).isEqualTo(1);

        // 13. Contract (100420): chosen Banu Haqim can enter combat with attached minion at +1 stealth
        CardTestHarness t13 = CardTestHarness.twoPlayer();
        CardView banu = t13.spawnVampire(t13.alice(), VAMP_BANU_IND, 6);
        CardView target13 = t13.spawnVampire(t13.bob(), VAMP_TREMERE, 5);
        CardView contract = t13.spawnHandCard(t13.alice(), "100420");
        t13.enterMasterPhase(t13.alice(), 1);
        t13.playAction(t13.alice(), "100420", t13.alice(), contract,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target13.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION_2, banu.id()));
        t13.enterMinionPhase(t13.alice());
        t13.playAction(t13.alice(), "100420:enter_combat", banu, contract,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target13.id()));
        assertThat(t13.currentAction().stealth()).isEqualTo(1);

        // 14. Coroner's Contact (100424): search crypt for Samedi -> uncontrolled with 1 blood
        CardTestHarness t14 = CardTestHarness.twoPlayer();
        CardView cryptSamedi = t14.spawnCryptCard(t14.alice(), VAMP_SAMEDI);
        CardView cc = t14.spawnHandCard(t14.alice(), "100424");
        t14.enterMasterPhase(t14.alice(), 1);
        t14.playAction(t14.alice(), "100424", t14.alice(), cc,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, cryptSamedi.id()));
        assertThat(cryptSamedi.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(cryptSamedi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 15. Dirty Contract (100546): chosen Samedi enters combat with attached non-Nosferatu/non-Giovanni minion
        CardTestHarness t15 = CardTestHarness.twoPlayer();
        CardView samedi15 = t15.spawnVampire(t15.alice(), VAMP_SAMEDI, 4);
        CardView target15 = t15.spawnVampire(t15.bob(), VAMP_BRUJAH_PRINCE, 5);
        CardView dc = t15.spawnHandCard(t15.alice(), "100546");
        t15.enterMasterPhase(t15.alice(), 1);
        t15.playAction(t15.alice(), "100546", t15.alice(), dc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target15.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION_2, samedi15.id()));
        t15.enterMinionPhase(t15.alice());
        t15.playAction(t15.alice(), "100546:enter_combat", samedi15, dc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target15.id()));
        assertThat(t15.currentAction().stealth()).isEqualTo(1);

        // 16. Dis Pater (100548): remove 7 ash heap cards -> Giovanni bleed gets +1 bleed (BLOCKS_DECLINED)
        CardTestHarness t16 = CardTestHarness.twoPlayer();
        CardView gio = t16.spawnVampire(t16.alice(), VAMP_GIOVANNI, 5);
        CardView dp = t16.spawnHandCard(t16.alice(), "100548");
        java.util.List<String> ashIds16 = new java.util.ArrayList<>();
        for (int i = 0; i < 7; i++) {
            ashIds16.add(t16.spawnAshHeapCard(t16.alice(), CARD_GOVERN).id().toString());
        }
        t16.enterMasterPhase(t16.alice(), 1);
        t16.playAction(t16.alice(), "100548", t16.alice(), dp);
        t16.enterMinionPhase(t16.alice());
        ActionView bleed16 = t16.declareBleed(t16.alice(), gio);
        t16.passActionImpulseTo(t16.bob());
        t16.declineBlocks(t16.bob());
        int bleedBefore16 = bleed16.bleedAmount();
        t16.playAction(t16.alice(), "100548:bleed_boost", t16.alice(), dp,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD_2, String.join(",", ashIds16)));
        assertThat(bleed16.bleedAmount()).isEqualTo(bleedBefore16 + 1);
        assertThat(t16.alice().ashHeap()).isEmpty();

        // 17. Drop Point Network (100590): remove 7 ash heap cards -> fetch minion card from library & discard 1
        CardTestHarness t17 = CardTestHarness.twoPlayer();
        t17.spawnVampire(t17.alice(), VAMP_BLACK_HAND, 5);
        java.util.List<String> ashIds17 = new java.util.ArrayList<>();
        for (int i = 0; i < 7; i++) {
            ashIds17.add(t17.spawnAshHeapCard(t17.alice(), CARD_GOVERN).id().toString());
        }
        CardView libAction = t17.spawnLibraryCard(t17.alice(), ACTION_THA);
        CardView handDiscard17 = t17.spawnHandCard(t17.alice(), CARD_GOVERN);
        CardView dpn = t17.spawnHandCard(t17.alice(), "100590");
        t17.enterMasterPhase(t17.alice(), 1);
        t17.playAction(t17.alice(), "100590", t17.alice(), dpn,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD_2, String.join(",", ashIds17)),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, libAction.id()));
        t17.provideArg(t17.alice(), Attributes.TARGET_CARD, handDiscard17.id().toString());
        assertThat(libAction.region()).isEqualTo(Region.HAND);
        assertThat(handDiscard17.region()).isEqualTo(Region.ASH_HEAP);

        // 18. Foundation Exhibit (100779): non-titled Toreador antitribu you control gets +1 vote
        CardTestHarness t18 = CardTestHarness.twoPlayer();
        CardView torAnti = t18.spawnVampire(t18.alice(), VAMP_TOR_ANTI, 4);
        CardView fe = t18.spawnHandCard(t18.alice(), "100779");
        t18.enterMasterPhase(t18.alice(), 1);
        t18.playAction(t18.alice(), "100779", t18.alice(), fe);
        assertThat(torAnti.integerValue(Attributes.VOTES, 0).value()).isEqualTo(1);
    }

    // -------------------------------------------------------------------------
    // Part 2: 17 Master Cards
    // -------------------------------------------------------------------------

    @Test
    void part2MastersBloodLocationsAurasAndContracts() {
        // 19. Gird Minions (100831): move pool to controlled vampires via allocation
        CardTestHarness t19 = CardTestHarness.twoPlayer();
        CardView vamp19 = t19.spawnVampire(t19.alice(), VAMP_TREMERE, 2);
        CardView gird = t19.spawnHandCard(t19.alice(), "100831");
        int poolBefore19 = t19.alice().pool();
        t19.enterMasterPhase(t19.alice(), 1);
        t19.playAction(t19.alice(), "100831", t19.alice(), gird,
                CardTestHarness.Arg.of(Attributes.ALLOCATIONS, vamp19.id() + ":3"));
        assertThat(t19.alice().pool()).isEqualTo(poolBefore19 - 3);
        assertThat(vamp19.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // 20. Great Symposium (100853): fetch Kiasyd from crypt to uncontrolled + distribute 3 blood
        CardTestHarness t20 = CardTestHarness.twoPlayer();
        t20.spawnVampire(t20.alice(), VAMP_KIASYD, 5);
        CardView cryptKiasyd = t20.spawnCryptCard(t20.alice(), VAMP_KIASYD);
        CardView gs = t20.spawnHandCard(t20.alice(), "100853");
        t20.enterMasterPhase(t20.alice(), 1);
        t20.playAction(t20.alice(), "100853", t20.alice(), gs,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, cryptKiasyd.id()));
        t20.provideArg(t20.alice(), Attributes.ALLOCATIONS, cryptKiasyd.id() + ":3");
        assertThat(cryptKiasyd.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(cryptKiasyd.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 21. Hand Contract (100880): trifle contract; chosen Black Hand enters combat at +1 stealth
        CardTestHarness t21 = CardTestHarness.twoPlayer();
        CardView bh21 = t21.spawnVampire(t21.alice(), VAMP_BLACK_HAND, 5);
        CardView target21 = t21.spawnVampire(t21.bob(), VAMP_TREMERE, 5);
        CardView hc = t21.spawnHandCard(t21.alice(), "100880");
        t21.enterMasterPhase(t21.alice(), 1);
        t21.playAction(t21.alice(), "100880", t21.alice(), hc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target21.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION_2, bh21.id()));
        t21.enterMinionPhase(t21.alice());
        t21.playAction(t21.alice(), "100880:enter_combat", bh21, hc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target21.id()));
        assertThat(t21.currentAction().stealth()).isEqualTo(1);

        // 22. Haqim's Law: Judgment (100884): lock Ind/Anarch Banu Haqim to attach on younger vampire
        CardTestHarness t22 = CardTestHarness.twoPlayer();
        CardView banu22 = t22.spawnVampire(t22.alice(), VAMP_BANU_IND, 6);
        CardView young22 = t22.spawnVampire(t22.bob(), VAMP_SABBAT_LOW, 2);
        CardView hlj = t22.spawnHandCard(t22.alice(), "100884");
        t22.enterMasterPhase(t22.alice(), 1);
        t22.playAction(t22.alice(), "100884", t22.alice(), hlj,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION_2, banu22.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, young22.id()));
        assertThat(isLocked(banu22)).isTrue();
        assertThat(hlj.region()).isEqualTo(Region.IN_PLAY);

        // 23. Heartblood of the Clan (100906): Banu Haqim adds blood as action; influence moves to uncontrolled Banu Haqim
        CardTestHarness t23 = CardTestHarness.twoPlayer();
        CardView banu23 = t23.spawnVampire(t23.alice(), VAMP_BANU_IND, 6);
        CardView uncBanu = t23.spawnUncontrolled(t23.alice(), VAMP_BANU_IND, 0);
        CardView hb = t23.spawnHandCard(t23.alice(), "100906");
        t23.enterMasterPhase(t23.alice(), 1);
        t23.playAction(t23.alice(), "100906", t23.alice(), hb);
        t23.enterMinionPhase(t23.alice());
        t23.playAction(t23.alice(), "100906:add_blood", banu23, hb);
        resolveUnblocked(t23);
        assertThat(hb.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        t23.enterPhase(t23.alice(), Phase.INFLUENCE);
        t23.playAction(t23.alice(), "100906:move_to_uncontrolled", t23.alice(), hb,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, uncBanu.id()),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "1"));
        assertThat(uncBanu.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 24. Heidelberg Castle, Germany (100908): lock outside action to move blood between ready vampires
        CardTestHarness t24 = CardTestHarness.twoPlayer();
        CardView v24a = t24.spawnVampire(t24.alice(), VAMP_TREMERE, 5);
        CardView v24b = t24.spawnVampire(t24.alice(), VAMP_SABBAT_LOW, 0);
        CardView heid = t24.spawnHandCard(t24.alice(), "100908");
        t24.enterMasterPhase(t24.alice(), 1);
        t24.playAction(t24.alice(), "100908", t24.alice(), heid);
        t24.playAction(t24.alice(), "100908:transfer", t24.alice(), heid,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, v24a.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION_2, v24b.id()),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2"),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, ""));
        assertThat(v24b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 25. High Museum of Art, Atlanta (100926): +4 pool on play; steal transfers -4/+4 pool
        CardTestHarness t25 = CardTestHarness.twoPlayer();
        CardView bobStealer = t25.spawnVampire(t25.bob(), VAMP_TREMERE, 5);
        CardView hma = t25.spawnHandCard(t25.alice(), "100926");
        int alicePoolBefore25 = t25.alice().pool();
        t25.enterMasterPhase(t25.alice(), 1);
        t25.playAction(t25.alice(), "100926", t25.alice(), hma);
        assertThat(t25.alice().pool()).isEqualTo(alicePoolBefore25 + 4);
        int bobPoolBefore25 = t25.bob().pool();
        t25.enterMinionPhase(t25.bob());
        t25.playAction(t25.bob(), "100926:steal", bobStealer, hma);
        resolveUnblocked(t25);
        assertThat(t25.alice().pool()).isEqualTo(alicePoolBefore25);
        assertThat(t25.bob().pool()).isEqualTo(bobPoolBefore25 + 4);

        // 26. In Memory of the Two Lands (100967): counters = Ministry + mummies; burn counter -> mummy +1 bleed
        CardTestHarness t26 = CardTestHarness.twoPlayer();
        t26.spawnVampire(t26.alice(), VAMP_MINISTRY, 4);
        CardView mummy = t26.spawnAlly(t26.alice(), ALLY_MUMMY, 3);
        CardView imotl = t26.spawnHandCard(t26.alice(), "100967");
        t26.enterMasterPhase(t26.alice(), 1);
        t26.playAction(t26.alice(), "100967", t26.alice(), imotl);
        assertThat(imotl.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        t26.enterMinionPhase(t26.alice());
        ActionView bleed26 = t26.declareBleed(t26.alice(), mummy);
        int bleedBefore26 = bleed26.bleedAmount();
        t26.playAction(t26.alice(), "100967:buff", t26.alice(), imotl,
                CardTestHarness.Arg.of(Attributes.OPTION, "BLEED"),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, mummy.id()));
        assertThat(bleed26.bleedAmount()).isEqualTo(bleedBefore26 + 1);

        // 27. Infernal Pact (100979): attached Tremere antitribu gets chosen discipline at SUPERIOR
        CardTestHarness t27 = CardTestHarness.twoPlayer();
        CardView treAnti = t27.spawnVampire(t27.alice(), VAMP_TREMERE_ANTI, 6);
        CardView pact = t27.spawnHandCard(t27.alice(), "100979");
        t27.enterMasterPhase(t27.alice(), 1);
        t27.playAction(t27.alice(), "100979", t27.alice(), pact,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, treAnti.id()),
                CardTestHarness.Arg.of(Attributes.OPTION, Disciplines.POTENCE));
        assertThat(net.vekn.vtes.cards.CardRequirements.hasSuperiorDiscipline(Disciplines.POTENCE)
                .test(t27.game(), treAnti)).isTrue();
        // [LSJ 19980303]: Plays cards as though having superior, without actually possessing the Discipline.
        assertThat(treAnti.enumValue(Disciplines.POTENCE, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.NONE);
    }

    @Test
    void part2RemainingMastersInstabilityToPowerbaseBarranquilla() {
        // 28. Instability (100993): prey takes uncontrolled Edge; gain 2 pool; once per turn
        CardTestHarness t28 = CardTestHarness.twoPlayer();
        CardView inst = t28.spawnHandCard(t28.alice(), "100993");
        int poolBefore28 = t28.alice().pool();
        t28.enterMasterPhase(t28.alice(), 1);
        t28.playAction(t28.alice(), "100993", t28.alice(), inst);
        t28.provideArg(t28.bob(), Attributes.OPTION, "YES");
        assertThat(t28.alice().pool()).isEqualTo(poolBefore28 + 2);
        assertThat(t28.game().view().edgeHolderId()).contains(t28.bob().id());

        // 29. Insurance Scam (100997): lock & burn locations for pool
        CardTestHarness t29 = CardTestHarness.twoPlayer();
        CardView scam = t29.spawnHandCard(t29.alice(), "100997");
        CardView loc29 = t29.spawnInPlayCard(t29.alice(), LOC_ACADEMY);
        t29.enterMasterPhase(t29.alice(), 1);
        t29.playAction(t29.alice(), "100997", t29.alice(), scam);
        int poolBefore29 = t29.alice().pool();
        t29.playAction(t29.alice(), "100997:burn_locations", t29.alice(), scam,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD_2, loc29.id()));
        assertThat(isLocked(scam)).isTrue();
        assertThat(loc29.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t29.alice().pool()).isEqualTo(poolBefore29 + 1);

        // 30. Kaymakli Nightmares (101036): returns uncontrolled to crypt, refunds blood to pool, replaces count
        CardTestHarness t30 = CardTestHarness.twoPlayer();
        t30.spawnUncontrolled(t30.alice(), VAMP_SABBAT_LOW, 2);
        t30.spawnCryptCard(t30.alice(), VAMP_DAUGHTER);
        int poolBefore30 = t30.alice().pool();
        CardView km = t30.spawnHandCard(t30.alice(), "101036");
        t30.enterMasterPhase(t30.alice(), 1);
        t30.playAction(t30.alice(), "101036", t30.alice(), km);
        assertThat(t30.alice().pool()).isEqualTo(poolBefore30 + 2);

        // 31. Lazarene Inquisitor (101076): attached Harbinger burns up to 2 blood from ready vampire at +1 stealth
        CardTestHarness t31 = CardTestHarness.twoPlayer();
        CardView harb = t31.spawnVampire(t31.alice(), VAMP_HARBINGER, 5);
        CardView target31 = t31.spawnVampire(t31.bob(), VAMP_TREMERE, 5);
        CardView li = t31.spawnHandCard(t31.alice(), "101076");
        t31.enterMasterPhase(t31.alice(), 1);
        t31.playAction(t31.alice(), "101076", t31.alice(), li,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, harb.id()));
        t31.enterMinionPhase(t31.alice());
        t31.playAction(t31.alice(), "101076:inquire", harb, li,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target31.id()),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2"));
        assertThat(t31.currentAction().stealth()).isEqualTo(1);
        resolveUnblocked(t31);
        assertThat(target31.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 32. Palla Grande (101346): enters with 3 counters; Toreador antitribu get +1 bleed
        CardTestHarness t32 = CardTestHarness.twoPlayer();
        CardView tor32 = t32.spawnVampire(t32.alice(), VAMP_TOR_ANTI, 4);
        CardView pg = t32.spawnHandCard(t32.alice(), "101346");
        t32.enterMasterPhase(t32.alice(), 1);
        t32.playAction(t32.alice(), "101346", t32.alice(), pg);
        assertThat(pg.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);
        t32.enterMinionPhase(t32.alice());
        ActionView bleed32 = t32.declareBleed(t32.alice(), tor32);
        assertThat(bleed32.bleedAmount()).isEqualTo(2);

        // 33. Paris Opera House (101352): lock for Daughter of Cacophony +1 stealth
        CardTestHarness t33 = CardTestHarness.twoPlayer();
        CardView d33 = t33.spawnVampire(t33.alice(), VAMP_DAUGHTER, 2);
        CardView blocker33 = t33.spawnVampire(t33.bob(), VAMP_TREMERE, 5);
        CardView poh = t33.spawnHandCard(t33.alice(), "101352");
        t33.enterMasterPhase(t33.alice(), 1);
        t33.playAction(t33.alice(), "101352", t33.alice(), poh);
        t33.enterMinionPhase(t33.alice());
        ActionView bleed33 = t33.declareBleed(t33.alice(), d33);
        t33.passActionImpulseTo(t33.bob());
        t33.declareBlock(t33.bob(), blocker33);
        t33.passActionImpulseTo(t33.alice());
        t33.playAction(t33.alice(), "101352:stealth_daughter", t33.alice(), poh);
        assertThat(isLocked(poh)).isTrue();
        assertThat(bleed33.stealth()).isEqualTo(1);

        // 34. Path of Evil Revelations (101361): master phase burn 1 pool -> unlock all infernal minions
        CardTestHarness t34 = CardTestHarness.twoPlayer();
        CardView inf34 = t34.spawnVampire(t34.alice(), VAMP_BAALI_INF, 5);
        inf34.set(Attributes.LOCKED, true);
        CardView poer = t34.spawnHandCard(t34.alice(), "101361");
        t34.enterMasterPhase(t34.alice(), 1);
        t34.playAction(t34.alice(), "101361", t34.alice(), poer);
        int poolBefore34 = t34.alice().pool();
        t34.playAction(t34.alice(), "101361:unlock_infernal", t34.alice(), poer);
        assertThat(t34.alice().pool()).isEqualTo(poolBefore34 - 1);
        assertThat(isLocked(inf34)).isFalse();

        // 35. Powerbase: Barranquilla (101431): enters with X blood = Sabbat capacity; unlock moves 1 to pool
        CardTestHarness t35 = CardTestHarness.twoPlayer();
        CardView sab35 = t35.spawnVampire(t35.alice(), VAMP_SABBAT_LOW, 2);
        CardView pbb = t35.spawnHandCard(t35.alice(), "101431");
        t35.enterMasterPhase(t35.alice(), 1);
        t35.playAction(t35.alice(), "101431", t35.alice(), pbb,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, sab35.id()));
        assertThat(pbb.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        int poolBefore35 = t35.alice().pool();
        t35.enterUnlockPhase(t35.alice());
        t35.playAction(t35.alice(), "101431:unlock_gain", t35.alice(), pbb);
        assertThat(t35.alice().pool()).isEqualTo(poolBefore35 + 1);
        assertThat(pbb.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
    }

    // -------------------------------------------------------------------------
    // Part 3: 17 Master Cards
    // -------------------------------------------------------------------------

    @Test
    void part3MastersLocationsCryptSearchAndAuras() {
        // 36. Academia de Campeões, São Paulo (102368): discard phase lock -> move up to 2 [pot] combat from ash heap to library
        CardTestHarness t36 = CardTestHarness.twoPlayer();
        t36.spawnVampire(t36.alice(), VAMP_BRUJAH_PRINCE, 5);
        CardView ashPot = t36.spawnAshHeapCard(t36.alice(), COMBAT_POT);
        for (int i = 0; i < 7; i++) {
            t36.spawnHandCard(t36.alice(), CARD_GOVERN);
        }
        CardView acad = t36.spawnHandCard(t36.alice(), "102368");
        t36.enterMasterPhase(t36.alice(), 1);
        t36.playAction(t36.alice(), "102368", t36.alice(), acad);
        t36.enterDiscardPhase(t36.alice());
        t36.playAction(t36.alice(), "102368:recycle", t36.alice(), acad,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD_2, ashPot.id()));
        assertThat(isLocked(acad)).isTrue();
        assertThat(ashPot.region()).isEqualTo(Region.LIBRARY);

        // 37. Convento da Penha, Vila Velha (102375): other player locks and pays 1 pool to controller for +1 stealth on political
        CardTestHarness t37 = CardTestHarness.twoPlayer();
        CardView bobPol = t37.spawnVampire(t37.bob(), VAMP_JUSTICAR, 6);
        CardView blocker37 = t37.spawnVampire(t37.alice(), VAMP_TREMERE, 5);
        CardView pol37 = t37.spawnHandCard(t37.bob(), POL_ANARCHIST_UPRISING);
        CardView conv = t37.spawnHandCard(t37.alice(), "102375");
        t37.enterMasterPhase(t37.alice(), 1);
        t37.playAction(t37.alice(), "102375", t37.alice(), conv);
        int alicePoolBefore37 = t37.alice().pool();
        int bobPoolBefore37 = t37.bob().pool();
        t37.enterMinionPhase(t37.bob());
        t37.playAction(t37.bob(), POL_ANARCHIST_UPRISING, bobPol, pol37);
        int stealthBefore37 = t37.currentAction().stealth();
        blocker37.set(Attributes.INTERCEPT, stealthBefore37);
        t37.passActionImpulseTo(t37.alice());
        t37.declareBlock(t37.alice(), blocker37);
        t37.passActionImpulseTo(t37.bob());
        t37.playAction(t37.bob(), "102375:stealth", t37.bob(), conv);
        assertThat(isLocked(conv)).isTrue();
        assertThat(t37.alice().pool()).isEqualTo(alicePoolBefore37 + 1);
        assertThat(t37.bob().pool()).isEqualTo(bobPoolBefore37 - 1);
        assertThat(t37.currentAction().stealth()).isEqualTo(stealthBefore37 + 1);

        // 38. Double Spiral Corporation (102378): lock in influence phase -> +1 transfer
        CardTestHarness t38 = CardTestHarness.twoPlayer();
        CardView dsc = t38.spawnHandCard(t38.alice(), "102378");
        t38.enterMasterPhase(t38.alice(), 1);
        t38.playAction(t38.alice(), "102378", t38.alice(), dsc);
        t38.enterPhase(t38.alice(), Phase.INFLUENCE);
        int trBefore = t38.alice().transfers();
        t38.playAction(t38.alice(), "102378:transfer", t38.alice(), dsc);
        assertThat(isLocked(dsc)).isTrue();
        assertThat(t38.alice().transfers()).isEqualTo(trBefore + 1);

        // 39. Palavra Sagrada, Rio de Janeiro (102387): lock ready Caitiff -> +1 stealth on action
        CardTestHarness t39 = CardTestHarness.twoPlayer();
        CardView caitiff = t39.spawnVampire(t39.alice(), VAMP_CAITIFF, 3);
        CardView actor39 = t39.spawnVampire(t39.alice(), VAMP_TREMERE, 5);
        CardView blocker39 = t39.spawnVampire(t39.bob(), VAMP_TREMERE, 5);
        CardView ps = t39.spawnHandCard(t39.alice(), "102387");
        t39.enterMasterPhase(t39.alice(), 1);
        t39.playAction(t39.alice(), "102387", t39.alice(), ps);
        t39.enterMinionPhase(t39.alice());
        ActionView bleed39 = t39.declareBleed(t39.alice(), actor39);
        t39.passActionImpulseTo(t39.bob());
        t39.declareBlock(t39.bob(), blocker39);
        t39.passActionImpulseTo(t39.alice());
        t39.playAction(t39.alice(), "102387:support", t39.alice(), ps,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, caitiff.id()),
                CardTestHarness.Arg.of(Attributes.OPTION, "STEALTH"));
        assertThat(isLocked(caitiff)).isTrue();
        assertThat(bleed39.stealth()).isEqualTo(1);

        // 40. Porto de Santos (102366): +1 pool, each Methuselah moves 1 of top 3 crypt to uncontrolled
        CardTestHarness t40 = CardTestHarness.twoPlayer();
        CardView ac1 = t40.spawnCryptCard(t40.alice(), VAMP_DAUGHTER);
        t40.spawnCryptCard(t40.alice(), VAMP_CAITIFF);
        CardView bc1 = t40.spawnCryptCard(t40.bob(), VAMP_SABBAT_LOW);
        int poolBefore40 = t40.alice().pool();
        CardView pds = t40.spawnHandCard(t40.alice(), "102366");
        t40.enterMasterPhase(t40.alice(), 1);
        t40.playAction(t40.alice(), "102366", t40.alice(), pds);
        t40.provideArg(t40.alice(), Attributes.TARGET_CARD, ac1.id());
        t40.provideArg(t40.bob(), Attributes.TARGET_CARD, bc1.id());
        assertThat(t40.alice().pool()).isEqualTo(poolBefore40 + 1);
        assertThat(ac1.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(bc1.region()).isEqualTo(Region.UNCONTROLLED);

        // 41. Sermon of Caine (101726): move blood from one ready vampire to another
        CardTestHarness t41 = CardTestHarness.twoPlayer();
        CardView v41a = t41.spawnVampire(t41.alice(), VAMP_TREMERE, 5);
        CardView v41b = t41.spawnVampire(t41.alice(), VAMP_SABBAT_LOW, 0);
        CardView soc = t41.spawnHandCard(t41.alice(), "101726");
        t41.enterMasterPhase(t41.alice(), 1);
        t41.playAction(t41.alice(), "101726", t41.alice(), soc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, v41a.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION_2, v41b.id()),
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2"));
        assertThat(v41a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(v41b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 42. Shakar: the Hunt (101749): Black Hand contract; burns if attached minion leaves ready region
        CardTestHarness t42 = CardTestHarness.twoPlayer();
        t42.spawnVampire(t42.alice(), VAMP_BLACK_HAND, 5);
        CardView target42 = t42.spawnVampire(t42.bob(), VAMP_TREMERE, 5);
        CardView shakar = t42.spawnHandCard(t42.alice(), "101749");
        t42.enterMasterPhase(t42.alice(), 1);
        t42.playAction(t42.alice(), "101749", t42.alice(), shakar,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target42.id()));
        assertThat(shakar.region()).isEqualTo(Region.IN_PLAY);
        t42.game().queue().push(Events.changeMinionRegion(target42.id(), Region.TORPOR, RegionChangeCause.CARD_EFFECT));
        t42.game().handleAllEvents();
        assertThat(shakar.region()).isEqualTo(Region.ASH_HEAP);

        // 43. Slave Auction (101802): enters with X blood = players in game; master phase action moves 1 to pool
        CardTestHarness t43 = CardTestHarness.twoPlayer();
        CardView sa = t43.spawnHandCard(t43.alice(), "101802");
        t43.enterMasterPhase(t43.alice(), 2);
        t43.playAction(t43.alice(), "101802", t43.alice(), sa);
        assertThat(sa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
        int poolBefore43 = t43.alice().pool();
        t43.playAction(t43.alice(), "101802:take_blood", t43.alice(), sa);
        assertThat(t43.alice().pool()).isEqualTo(poolBefore43 + 1);
        assertThat(sa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
    }

    @Test
    void part3RemainingMastersSpecializationToVentrueDirectorate() {
        // 44. Specialization (101842): unlock phase lock & discard pair -> +1 pool & draw 2
        CardTestHarness t44 = CardTestHarness.twoPlayer();
        CardView spec = t44.spawnHandCard(t44.alice(), "101842");
        CardView dup1 = t44.spawnHandCard(t44.alice(), CARD_GOVERN);
        CardView dup2 = t44.spawnHandCard(t44.alice(), CARD_GOVERN);
        t44.spawnLibraryCard(t44.alice(), ACTION_THA);
        t44.spawnLibraryCard(t44.alice(), COMBAT_POT);
        t44.enterMasterPhase(t44.alice(), 1);
        t44.playAction(t44.alice(), "101842", t44.alice(), spec);
        int poolBefore44 = t44.alice().pool();
        t44.enterUnlockPhase(t44.alice());
        t44.playAction(t44.alice(), "101842:discard_pair", t44.alice(), spec,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, dup1.id()));
        assertThat(isLocked(spec)).isTrue();
        assertThat(dup1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(dup2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t44.alice().pool()).isEqualTo(poolBefore44 + 1);

        // 45. Spirit Summoning Chamber (101849): lock + burn 1 blood from Tremere antitribu -> fetch [tha] minion card
        CardTestHarness t45 = CardTestHarness.twoPlayer();
        CardView ta45 = t45.spawnVampire(t45.alice(), VAMP_TREMERE_ANTI, 5);
        CardView ssc = t45.spawnHandCard(t45.alice(), "101849");
        t45.enterMasterPhase(t45.alice(), 1);
        t45.playAction(t45.alice(), "101849", t45.alice(), ssc);
        CardView libTha = t45.spawnLibraryCard(t45.alice(), ACTION_THA);
        CardView disc45 = t45.spawnHandCard(t45.alice(), CARD_GOVERN);
        t45.playAction(t45.alice(), "101849:search", t45.alice(), ssc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, ta45.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, libTha.id()));
        assertThat(isLocked(ssc)).isTrue();
        assertThat(ta45.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(libTha.region()).isEqualTo(Region.HAND);
        // Under hand size (2 <= 7), no discard is forced; FRAGMENT_DISCARD_PENDING is flagged for over-limit hands.
        assertThat(disc45.region()).isEqualTo(Region.HAND);

        // 46. St. Patrick's Cathedral, New York (102390): unlock phase lock -> reorder top 3 library
        CardTestHarness t46 = CardTestHarness.twoPlayer();
        t46.spawnVampire(t46.alice(), VAMP_SABBAT_LOW, 2);
        for (int i = 0; i < 7; i++) {
            t46.spawnHandCard(t46.alice(), CARD_GOVERN);
        }
        CardView stp = t46.spawnHandCard(t46.alice(), "102390");
        t46.enterMasterPhase(t46.alice(), 1);
        t46.playAction(t46.alice(), "102390", t46.alice(), stp);
        t46.enterUnlockPhase(t46.alice());
        CardView libA = t46.spawnLibraryCard(t46.alice(), CARD_GOVERN);
        CardView libB = t46.spawnLibraryCard(t46.alice(), ACTION_THA);
        CardView libC = t46.spawnLibraryCard(t46.alice(), COMBAT_POT);
        t46.playAction(t46.alice(), "102390:scry", t46.alice(), stp,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD_2, libC.id() + "," + libA.id() + "," + libB.id()),
                CardTestHarness.Arg.of(Attributes.OPTION, "KEEP_TOP"));
        assertThat(isLocked(stp)).isTrue();
        assertThat(t46.alice().library().getFirst().id()).isEqualTo(libC.id());

        // 47. Steam Tunnels (101868): master phase lock -> peek top 3 of prey's library
        CardTestHarness t47 = CardTestHarness.twoPlayer();
        t47.spawnVampire(t47.alice(), VAMP_NOS_ANTI, 4);
        for (int i = 0; i < 7; i++) {
            t47.spawnHandCard(t47.bob(), CARD_GOVERN);
        }
        CardView preyTop = t47.spawnLibraryCard(t47.bob(), CARD_GOVERN);
        CardView st = t47.spawnHandCard(t47.alice(), "101868");
        t47.enterMasterPhase(t47.alice(), 2);
        t47.playAction(t47.alice(), "101868", t47.alice(), st);
        t47.playAction(t47.alice(), "101868:peek", t47.alice(), st);
        assertThat(isLocked(st)).isTrue();
        assertThat(st.optionalString(Attributes.OPTION).orElse("")).contains(preyTop.id().toString());

        // 48. Tend the Flock (101956): infernal Baali adds 3 blood to younger infernal uncontrolled vampire
        CardTestHarness t48 = CardTestHarness.twoPlayer();
        CardView baali48 = t48.spawnVampire(t48.alice(), VAMP_BAALI_INF, 5);
        CardView youngUnc = t48.spawnUncontrolled(t48.alice(), VAMP_BAALI_YOUNG, 0);
        CardView ttf = t48.spawnHandCard(t48.alice(), "101956");
        t48.enterMasterPhase(t48.alice(), 1);
        t48.playAction(t48.alice(), "101956", t48.alice(), ttf,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, baali48.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, youngUnc.id()));
        assertThat(youngUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 49. The Malkavian Seven Miseries (101157): political actions get -1 stealth
        CardTestHarness t49 = CardTestHarness.twoPlayer();
        t49.spawnVampire(t49.alice(), VAMP_MALKAVIAN, 4);
        CardView voter49 = t49.spawnVampire(t49.alice(), VAMP_JUSTICAR, 6);
        CardView pol49 = t49.spawnHandCard(t49.alice(), POL_ANARCHIST_UPRISING);
        CardView msm = t49.spawnHandCard(t49.alice(), "101157");
        t49.enterMasterPhase(t49.alice(), 1);
        t49.playAction(t49.alice(), "101157", t49.alice(), msm);
        t49.enterMinionPhase(t49.alice());
        t49.playAction(t49.alice(), POL_ANARCHIST_UPRISING, voter49, pol49);
        assertThat(t49.currentAction().stealth()).isEqualTo(0);

        // 50. The Marrakesh Codex (101172): lock -> reorder top 4 library
        CardTestHarness t50 = CardTestHarness.twoPlayer();
        for (int i = 0; i < 7; i++) {
            t50.spawnHandCard(t50.alice(), CARD_GOVERN);
        }
        CardView codex = t50.spawnHandCard(t50.alice(), "101172");
        t50.enterMasterPhase(t50.alice(), 1);
        t50.playAction(t50.alice(), "101172", t50.alice(), codex);
        CardView mA = t50.spawnLibraryCard(t50.alice(), CARD_GOVERN);
        CardView mB = t50.spawnLibraryCard(t50.alice(), ACTION_THA);
        t50.playAction(t50.alice(), "101172:reorder", t50.alice(), codex,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD_2, mB.id() + "," + mA.id()));
        assertThat(isLocked(codex)).isTrue();
        assertThat(t50.alice().library().getFirst().id()).isEqualTo(mB.id());

        // 51. The Stranger Among Us (101881): search crypt for scarce vampire -> uncontrolled
        CardTestHarness t51 = CardTestHarness.twoPlayer();
        CardView cryptScarce = t51.spawnCryptCard(t51.alice(), VAMP_SCARCE);
        CardView sau = t51.spawnHandCard(t51.alice(), "101881");
        t51.enterMasterPhase(t51.alice(), 1);
        t51.playAction(t51.alice(), "101881", t51.alice(), sau,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, cryptScarce.id()));
        assertThat(cryptScarce.region()).isEqualTo(Region.UNCONTROLLED);

        // 52. Ventrue Directorate Assembly (102108): ready Ventrue get +1 vote during political actions
        CardTestHarness t52 = CardTestHarness.twoPlayer();
        CardView ven52 = t52.spawnVampire(t52.alice(), VAMP_VENTRUE, 5);
        CardView vda = t52.spawnHandCard(t52.alice(), "102108");
        CardView pol52 = t52.spawnHandCard(t52.alice(), "101053"); // Kindred Segregation (untitled political action)
        int votesBefore52 = ven52.integerValue(Attributes.VOTES, 0).value();
        t52.enterMasterPhase(t52.alice(), 1);
        t52.playAction(t52.alice(), "102108", t52.alice(), vda);
        assertThat(ven52.integerValue(Attributes.VOTES, 0).value()).isEqualTo(votesBefore52);
        t52.enterMinionPhase(t52.alice());
        t52.playCardAction(t52.alice(), pol52, 0, ven52);
        t52.passAllActionImpulse();
        assertThat(ven52.integerValue(Attributes.VOTES, 0).value()).isEqualTo(votesBefore52 + 1);
    }
}
