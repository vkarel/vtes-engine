package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 47 Wave 12 Master cards implemented in
 * {@code net.vekn.vtes.cards.library.master}.
 */
class MasterWave12Test {

    // Verified test vampires & cards
    private static final String VAMP_GIOVANNI = "200010";         // Accorri Giovanni (cap 6, Giovanni, nec)
    private static final String VAMP_FOR_NEC = "200093";          // Angelique (cap 9, FOR NEC)
    private static final String VAMP_SALUBRI_ANTI = "200014";     // Adonai (cap 7, Salubri antitribu, VAL)
    private static final String VAMP_DAUGHTER = "200026";         // Aimee Laroux (cap 2, Daughter of Cacophony)
    private static final String VAMP_GANGREL = "200077";          // Anastasia Grey (cap 3, Gangrel)
    private static final String VAMP_BRUJAH_ANTI_4 = "200046";    // Alessandro Garcia (cap 4, Brujah antitribu)
    private static final String VAMP_ISHTARRI = "200009";         // Abu Nuwasi (cap 3, Ishtarri, Laibon)
    private static final String VAMP_RAVNOS = "200015";           // Adri, The Seeker (cap 2, Ravnos)
    private static final String VAMP_SAMEDI = "200006";           // Abebe (cap 4, Samedi)
    private static final String VAMP_NOS_ANTI = "200002";         // Aaron Bathurst (cap 4, Nosferatu antitribu)
    private static final String VAMP_MINISTRY = "200001";         // Aabbt Kindred (cap 4, Ministry)
    private static final String VAMP_MINISTRY_10 = "201736";      // Agnieszka (cap 10, Ministry)
    private static final String VAMP_TRUE_BRUJAH = "200037";      // Al-Muntaquim (cap 8, True Brujah)
    private static final String VAMP_GANGREL_ANTI = "200034";     // Aksinya Daclau (cap 9, Gangrel antitribu)
    private static final String VAMP_TOR_ANTI = "200067";         // Amber (cap 5, Toreador antitribu)
    private static final String VAMP_TOREADOR = "200016";         // Adrianne (cap 6, Toreador)
    private static final String VAMP_SERAPH = "200165";           // Banjoko (Black Hand, Seraph)
    private static final String VAMP_BLACK_HAND = "200038";       // Al-Muntathir (cap 8, Black Hand)
    private static final String VAMP_TREMERE = "201623";          // Abraham DuSable (cap 8, Tremere, Camarilla)
    private static final String VAMP_PRIMOGEN = "201787";         // Addison Payne (cap 8, Ventrue, Primogen)
    private static final String VAMP_PRINCE = "201529";           // Alexa Draper (cap 8, Ventrue, Prince)
    private static final String VAMP_SABBAT = "201733";           // Aaradhya (cap 10, Sabbat, Cardinal)
    private static final String VAMP_LOW_CAP = "200003";          // Aaron Duggan (cap 2, Lasombra, Sabbat)

    private static final String CARD_ACADEMIC_HG = "100015";      // Academic Hunting Ground
    private static final String CARD_CHAIR_OF_HADES = "100318";   // [nec] action
    private static final String POL_ANARCHIST_UPRISING = "100059";

    private static final List<String> ALL_47_IDS = List.of(
            // Part 1 (10)
            "100019", "100026", "100082", "100181", "100221",
            "100347", "100383", "100646", "100662", "100793",
            // Part 2 (22)
            "100803", "100839", "100843", "100940", "100985",
            "101012", "101048", "101097", "101112", "101120", "101189",
            "101207", "101237", "101238", "101294", "101300", "101335",
            "101410", "101433", "101434", "101577", "101704",
            // Part 3 (15)
            "101748", "101912", "101924", "101933", "100098", "100667",
            "101127", "102001", "102080", "102086", "102134", "102155",
            "102156", "102388", "102369");

    @Test
    void all47Wave12MastersAreRegisteredWithRealDefinitions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_47_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 12 master: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Master %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // Part 1: 10 Master Cards
    // -------------------------------------------------------------------------

    @Test
    void part1MastersLocationsTriflesAndOneShots() {
        // 1. Acquired Ventrue Assets (100019): enters with 1 blood per Giovanni; master phase move 1 blood -> burns at 0
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView gio = t1.spawnVampire(t1.alice(), VAMP_GIOVANNI, 3);
        CardView ava = t1.spawnHandCard(t1.alice(), "100019");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playAction(t1.alice(), "100019", t1.alice(), ava);
        assertThat(ava.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ava.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        t1.playAction(t1.alice(), "100019:move_blood", t1.alice(), ava,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, gio.id()));
        assertThat(gio.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(4);
        assertThat(ava.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Aggressive Tactics (100026): -1 hand size to chosen Methuselah
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView at = t2.spawnHandCard(t2.alice(), "100026");
        int bobHandSizeBefore = t2.bob().handSize();
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playAction(t2.alice(), "100026", t2.alice(), at,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t2.bob().id()));
        assertThat(t2.bob().handSize()).isEqualTo(bobHandSizeBefore - 1);

        // 3. Arcanum Chapterhouse, Alexandria (100082): prey burns 1 pool per Hunting Ground in unlock phase
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView ac = t3.spawnHandCard(t3.alice(), "100082");
        CardView bobHg = t3.spawnHandCard(t3.bob(), CARD_ACADEMIC_HG);
        bobHg.moveTo(Region.IN_PLAY);
        t3.bob().attachView(bobHg);
        t3.game().reconcile();
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playAction(t3.alice(), "100082", t3.alice(), ac);
        int bobPoolBefore = t3.bob().pool();
        t3.enterUnlockPhase(t3.bob());
        t3.playAction(t3.bob(), "100082:unlock_burn", t3.bob(), ac);
        assertThat(t3.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // 4. Blessed Resilience (100181): move FOR+NEC vampire from ash heap to ready with 0 blood
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView deadVamp = t4.spawnVampire(t4.alice(), VAMP_FOR_NEC, 3);
        deadVamp.moveTo(Region.ASH_HEAP);
        t4.game().reconcile();
        CardView br = t4.spawnHandCard(t4.alice(), "100181");
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playAction(t4.alice(), "100181", t4.alice(), br,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, deadVamp.id()));
        assertThat(deadVamp.region()).isEqualTo(Region.READY);
        assertThat(deadVamp.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(0);

        // 5. Blooding by the Code (100221): Salubri antitribu gains +1 strength, +1 capacity
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView salubri = t5.spawnVampire(t5.alice(), VAMP_SALUBRI_ANTI, 5);
        int capBefore = salubri.integerValue(Attributes.CAPACITY, 0).value();
        int strBefore = salubri.integerValue(Attributes.STRENGTH, 1).value();
        CardView bbc = t5.spawnHandCard(t5.alice(), "100221");
        t5.enterMasterPhase(t5.alice(), 1);
        t5.playAction(t5.alice(), "100221", t5.alice(), bbc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, salubri.id()));
        assertThat(salubri.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(capBefore + 1);
        assertThat(salubri.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(strBefore + 1);

        // 6. Church of the Order of St. Blaise (100347): Sabbat; lock to add 1 counter to another location
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        t6.spawnVampire(t6.alice(), VAMP_SABBAT, 6);
        CardView chicago = t6.spawnHandCard(t6.alice(), "101434");
        chicago.moveTo(Region.IN_PLAY);
        chicago.set(Attributes.BLOOD, 1);
        t6.alice().attachView(chicago);
        t6.game().reconcile();
        CardView church = t6.spawnHandCard(t6.alice(), "100347");
        t6.enterMasterPhase(t6.alice(), 1);
        t6.playAction(t6.alice(), "100347", t6.alice(), church);
        t6.playAction(t6.alice(), "100347:add_counter", t6.alice(), church,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, chicago.id()));
        assertThat(chicago.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 7. Command Performance (100383): lock in minion phase to unlock Daughter of Cacophony
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView doc = t7.spawnVampire(t7.alice(), VAMP_DAUGHTER, 2);
        CardView cp = t7.spawnHandCard(t7.alice(), "100383");
        t7.enterMasterPhase(t7.alice(), 1);
        t7.playAction(t7.alice(), "100383", t7.alice(), cp);
        doc.set(Attributes.LOCKED, true);
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "100383:unlock", t7.alice(), cp,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, doc.id()));
        assertThat(doc.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 8. Ennoia's Theater (100646): lock in influence phase for +1 transfer
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        t8.spawnVampire(t8.alice(), VAMP_GANGREL, 3);
        CardView et = t8.spawnHandCard(t8.alice(), "100646");
        t8.enterMasterPhase(t8.alice(), 1);
        t8.playAction(t8.alice(), "100646", t8.alice(), et);
        t8.enterPhase(t8.alice(), Phase.INFLUENCE);
        int xfersBefore = t8.alice().transfers();
        t8.playAction(t8.alice(), "100646:transfer", t8.alice(), et);
        assertThat(t8.alice().transfers()).isEqualTo(xfersBefore + 1);

        // 9. Esgrima (100662): trifle; lock in polling for +3 votes to cap > 6 vamp; passes to predator in discard
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView bigVamp = t9.spawnVampire(t9.alice(), VAMP_TREMERE, 6); // cap 8
        CardView esgrima = t9.spawnHandCard(t9.alice(), "100662");
        CardView pol9 = t9.spawnHandCard(t9.alice(), POL_ANARCHIST_UPRISING);
        t9.enterMasterPhase(t9.alice(), 1);
        t9.playAction(t9.alice(), "100662", t9.alice(), esgrima);
        assertThat(t9.alice().masterActions()).isEqualTo(1); // Trifle refunded master action
        t9.enterMinionPhase(t9.alice());
        t9.playAction(t9.alice(), POL_ANARCHIST_UPRISING, bigVamp, pol9);
        t9.resolveCurrentActionUnblocked();
        ReferendumView ref9 = t9.advanceReferendumTo(ReferendumState.POLLING);
        int baseVotes9 = ref9.totalVotesForMinion(bigVamp);
        t9.playAction(t9.alice(), "100662:votes", t9.alice(), esgrima,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bigVamp.id()));
        assertThat(ref9.totalVotesForMinion(bigVamp)).isEqualTo(baseVotes9 + 3);
        t9.resolveReferendumFor(t9.alice(), bigVamp);
        t9.enterDiscardPhase(t9.alice());
        assertThat(esgrima.controllerId()).isEqualTo(t9.bob().id());

        // 10. From a Sinking Ship (100793): steal minion from Methuselah with <= 3 pool
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        t10.bob().set(Attributes.POOL, 3);
        CardView bobSmall = t10.spawnVampire(t10.bob(), VAMP_LOW_CAP, 2);
        CardView fss = t10.spawnHandCard(t10.alice(), "100793");
        t10.enterMasterPhase(t10.alice(), 1);
        t10.playAction(t10.alice(), "100793", t10.alice(), fss,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall.id()));
        assertThat(bobSmall.controllerId()).isEqualTo(t10.alice().id());
    }

    // -------------------------------------------------------------------------
    // Part 2A: Blood, Pool & Uncontrolled Locations (11 cards)
    // -------------------------------------------------------------------------

    @Test
    void part2MastersBloodPoolAndUncontrolledLocations() {
        // 1. Gang Territory (100803): lock in influence phase to add 1 blood to uncontrolled Brujah antitribu
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        t1.spawnVampire(t1.alice(), VAMP_BRUJAH_ANTI_4, 4);
        CardView uncBa = t1.spawnUncontrolled(t1.alice(), "200071", 1); // Amelia (Brujah antitribu)
        CardView gt = t1.spawnHandCard(t1.alice(), "100803");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playAction(t1.alice(), "100803", t1.alice(), gt);
        t1.enterPhase(t1.alice(), Phase.INFLUENCE);
        t1.playAction(t1.alice(), "100803:add_blood", t1.alice(), gt,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, uncBa.id()));
        assertThat(uncBa.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 2. Glutton (100839): lock to unlock Ishtarri (burns 1 blood)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView ish = t2.spawnVampire(t2.alice(), VAMP_ISHTARRI, 3);
        CardView glutton = t2.spawnHandCard(t2.alice(), "100839");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playAction(t2.alice(), "100839", t2.alice(), glutton);
        ish.set(Attributes.LOCKED, true);
        t2.playAction(t2.alice(), "100839:unlock", t2.alice(), glutton,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, ish.id()));
        assertThat(ish.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(ish.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(2);

        // 3. Goodnight, Sweet Prince (100843): lock Ravnos, burn top crypt card -> if Prince gain 2 pool
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView rav = t3.spawnVampire(t3.alice(), VAMP_RAVNOS, 2);
        CardView topPrince = t3.spawnCryptCard(t3.bob(), VAMP_PRINCE);
        CardView gsp = t3.spawnHandCard(t3.alice(), "100843");
        int poolBefore3 = t3.alice().pool();
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playAction(t3.alice(), "100843", t3.alice(), gsp,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, rav.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t3.bob().id()));
        assertThat(rav.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(topPrince.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t3.alice().pool()).isEqualTo(poolBefore3); // -2 cost +2 prince bonus

        // 4. Houngan (100940): attach to Samedi; gains 1 blood in unlock phase; may lock for +1 blood
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView samedi = t4.spawnVampire(t4.alice(), VAMP_SAMEDI, 1);
        CardView houngan = t4.spawnHandCard(t4.alice(), "100940");
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playAction(t4.alice(), "100940", t4.alice(), houngan,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, samedi.id()));
        t4.enterUnlockPhase(t4.alice());
        t4.playAction(t4.alice(), "100940:unlock_gain", t4.alice(), houngan);
        assertThat(samedi.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(2);
        t4.playAction(t4.alice(), "100940:lock_extra_blood", samedi, houngan);
        assertThat(samedi.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(3);
        assertThat(samedi.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 5. Khobar Towers, Al-Khubar (101048): unlock phase lock to remove ready minion for capacity pool
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView min5 = t5.spawnVampire(t5.alice(), VAMP_MINISTRY, 4); // cap 4
        CardView khobar = t5.spawnHandCard(t5.alice(), "101048");
        t5.enterMasterPhase(t5.alice(), 1);
        t5.playAction(t5.alice(), "101048", t5.alice(), khobar);
        int poolBefore5 = t5.alice().pool();
        t5.enterUnlockPhase(t5.alice());
        t5.playAction(t5.alice(), "101048:remove_for_pool", t5.alice(), khobar,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, min5.id()));
        assertThat(min5.region()).isEqualTo(Region.REMOVED);
        assertThat(t5.alice().pool()).isEqualTo(poolBefore5 + 4);

        // 6. Letter from Vienna (101097): lock all ready Tremere
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView trem6 = t6.spawnVampire(t6.bob(), VAMP_TREMERE, 6);
        CardView lfv = t6.spawnHandCard(t6.alice(), "101097");
        t6.enterMasterPhase(t6.alice(), 1);
        t6.playAction(t6.alice(), "101097", t6.alice(), lfv);
        assertThat(trem6.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 7. Liquidation (101112): burn 7 top library cards to gain 3 pool
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        for (int i = 0; i < 6; i++) {
            t7.spawnHandCard(t7.alice(), "101097");
        }
        CardView liq = t7.spawnHandCard(t7.alice(), "101112");
        for (int i = 0; i < 8; i++) {
            t7.spawnLibraryCard(t7.alice(), "101097");
        }
        int poolBefore7 = t7.alice().pool();
        t7.enterMasterPhase(t7.alice(), 1);
        t7.playAction(t7.alice(), "101112", t7.alice(), liq);
        assertThat(t7.alice().pool()).isEqualTo(poolBefore7 + 3);
        assertThat(t7.alice().library()).hasSize(1);

        // 8. Mbare Market, Harare (101189): lock to add 1 blood to uncontrolled Laibon
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView uncLaibon = t8.spawnUncontrolled(t8.alice(), VAMP_ISHTARRI, 1);
        CardView mbare = t8.spawnHandCard(t8.alice(), "101189");
        t8.enterMasterPhase(t8.alice(), 1);
        t8.playAction(t8.alice(), "101189", t8.alice(), mbare);
        t8.playAction(t8.alice(), "101189:add_blood", t8.alice(), mbare,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, uncLaibon.id()));
        assertThat(uncLaibon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 9. Metro Underground (101207): discard phase lock & burn 1 pool to unlock vampire
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView v9 = t9.spawnVampire(t9.alice(), VAMP_TREMERE, 6);
        CardView metro = t9.spawnHandCard(t9.alice(), "101207");
        t9.enterMasterPhase(t9.alice(), 1);
        t9.playAction(t9.alice(), "101207", t9.alice(), metro);
        v9.set(Attributes.LOCKED, true);
        int poolBefore9 = t9.alice().pool();
        t9.enterDiscardPhase(t9.alice());
        t9.playAction(t9.alice(), "101207:unlock", t9.alice(), metro,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, v9.id()));
        assertThat(v9.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t9.alice().pool()).isEqualTo(poolBefore9 - 1);

        // 10. Momentum's Edge (101237): requires >= 1 VP; unlock phase lock to gain 1 pool
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        t10.alice().set(Attributes.VICTORY_POINTS, 1);
        CardView me = t10.spawnHandCard(t10.alice(), "101237");
        t10.enterMasterPhase(t10.alice(), 1);
        t10.playAction(t10.alice(), "101237", t10.alice(), me);
        int poolBefore10 = t10.alice().pool();
        t10.enterUnlockPhase(t10.alice());
        t10.playAction(t10.alice(), "101237:gain_pool", t10.alice(), me);
        assertThat(t10.alice().pool()).isEqualTo(poolBefore10 + 1);

        // 11. Nosferatu Kingdom (101300): influence phase lock to add 1 blood to uncontrolled Nosferatu antitribu
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        t11.spawnVampire(t11.alice(), VAMP_NOS_ANTI, 4);
        CardView uncNos = t11.spawnUncontrolled(t11.alice(), "200017", 1); // Aeron (Nosferatu antitribu)
        CardView nk = t11.spawnHandCard(t11.alice(), "101300");
        t11.enterMasterPhase(t11.alice(), 1);
        t11.playAction(t11.alice(), "101300", t11.alice(), nk);
        t11.enterPhase(t11.alice(), Phase.INFLUENCE);
        t11.playAction(t11.alice(), "101300:add_blood", t11.alice(), nk,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, uncNos.id()));
        assertThat(uncNos.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);
    }

    // -------------------------------------------------------------------------
    // Part 2B: Stealth, Intercept, Combat, Powerbases & Sect (11 cards)
    // -------------------------------------------------------------------------

    @Test
    void part2MastersCombatStealthInterceptAndPowerbases() {
        // 1. Information Network (100985): Nosferatu antitribu +1 intercept
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_TREMERE, 6);
        actor1.set(Attributes.STEALTH, 1);
        CardView nosBob = t1.spawnVampire(t1.bob(), VAMP_NOS_ANTI, 4);
        CardView infoNet = t1.spawnHandCard(t1.bob(), "100985");
        t1.enterMasterPhase(t1.bob(), 1);
        t1.playAction(t1.bob(), "100985", t1.bob(), infoNet);
        t1.enterMinionPhase(t1.alice());
        ActionView act1 = t1.declareBleed(t1.alice(), actor1);
        t1.passActionImpulse(t1.alice());
        t1.declareBlock(t1.bob(), nosBob);
        t1.playAction(t1.bob(), "100985:intercept", nosBob, infoNet);
        assertThat(act1.intercept()).isEqualTo(1);

        // 2. Ishtarri Warlord (101012): attach to Ishtarri -> combat maneuver/press grant
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView ish = t2.spawnVampire(t2.alice(), VAMP_ISHTARRI, 3);
        CardView iw = t2.spawnHandCard(t2.alice(), "101012");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playAction(t2.alice(), "101012", t2.alice(), iw,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, ish.id()));
        assertThat(iw.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ish.attachedViews()).anyMatch(v -> v.id().equals(iw.id()));

        // 3. London Evening Star (101120): lock for +1 intercept to any blocking minion
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView actor3 = t3.spawnVampire(t3.alice(), VAMP_TREMERE, 6);
        actor3.set(Attributes.STEALTH, 1);
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_GANGREL, 3);
        CardView les = t3.spawnHandCard(t3.bob(), "101120");
        t3.enterMasterPhase(t3.bob(), 1);
        t3.playAction(t3.bob(), "101120", t3.bob(), les);
        t3.enterMinionPhase(t3.alice());
        ActionView act3 = t3.declareBleed(t3.alice(), actor3);
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), bob3);
        t3.playAction(t3.bob(), "101120:intercept", bob3, les);
        assertThat(act3.intercept()).isEqualTo(1);

        // 4. Monastery of Shadows (101238): +1 hand size; lock for +1 stealth to cap >= 8 vamp
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView big4 = t4.spawnVampire(t4.alice(), VAMP_TREMERE, 6); // cap 8
        CardView blocker4 = t4.spawnVampire(t4.bob(), VAMP_GANGREL, 3);
        int handBefore4 = t4.alice().handSize();
        CardView mos = t4.spawnHandCard(t4.alice(), "101238");
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playAction(t4.alice(), "101238", t4.alice(), mos);
        assertThat(t4.alice().handSize()).isEqualTo(handBefore4 + 1);
        t4.enterMinionPhase(t4.alice());
        ActionView act4 = t4.declareBleed(t4.alice(), big4);
        t4.passActionImpulse(t4.alice());
        t4.declareBlock(t4.bob(), blocker4);
        t4.passActionImpulse(t4.bob());
        t4.playAction(t4.alice(), "101238:stealth", big4, mos);
        assertThat(act4.stealth()).isEqualTo(1);

        // 5. Nocturn Theater (101294): unlock phase lock card + own vamp to lock prey minion
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView own5 = t5.spawnVampire(t5.alice(), VAMP_TREMERE, 6);
        CardView prey5 = t5.spawnVampire(t5.bob(), VAMP_GANGREL, 3);
        CardView nt = t5.spawnHandCard(t5.alice(), "101294");
        t5.enterMasterPhase(t5.alice(), 1);
        t5.playAction(t5.alice(), "101294", t5.alice(), nt);
        t5.enterUnlockPhase(t5.alice());
        t5.playAction(t5.alice(), "101294:lock_prey_minion", t5.alice(), nt,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION_2, own5.id()),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, prey5.id()));
        assertThat(own5.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(prey5.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 6. Out of Control (101335): burn a Brujah antitribu with capacity <= 5
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView smallBa = t6.spawnVampire(t6.bob(), VAMP_BRUJAH_ANTI_4, 4);
        CardView ooc = t6.spawnHandCard(t6.alice(), "101335");
        t6.enterMasterPhase(t6.alice(), 1);
        t6.playAction(t6.alice(), "101335", t6.alice(), ooc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, smallBa.id()));
        assertThat(smallBa.region()).isEqualTo(Region.ASH_HEAP);

        // 7. Police Department (101410): lock in press step for press to end combat
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView alice7 = t7.spawnVampire(t7.alice(), VAMP_TREMERE, 6);
        CardView bob7 = t7.spawnVampire(t7.bob(), VAMP_GANGREL, 3);
        CardView pd = t7.spawnHandCard(t7.alice(), "101410");
        t7.enterMasterPhase(t7.alice(), 1);
        t7.playAction(t7.alice(), "101410", t7.alice(), pd);
        t7.enterMinionPhase(t7.alice());
        CombatView c7 = t7.startStandaloneCombat(alice7, bob7);
        t7.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t7.chooseStrike(t7.alice(), StrikeKind.DODGE);
        t7.chooseStrike(t7.bob(), StrikeKind.DODGE);
        t7.advanceCombatTo(CombatStep.PRESS);
        c7.setPressContinues(true);
        t7.playAction(t7.alice(), "101410:press_end", alice7, pd);
        assertThat(pd.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(c7.pressContinues()).isFalse();

        // 8. Powerbase: Cape Verde (101433): lock in master phase to move 1 blood from Giovanni to pool
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView gio8 = t8.spawnVampire(t8.alice(), VAMP_GIOVANNI, 4);
        CardView pcv = t8.spawnHandCard(t8.alice(), "101433");
        t8.enterMasterPhase(t8.alice(), 1);
        t8.playAction(t8.alice(), "101433", t8.alice(), pcv);
        int poolBefore8 = t8.alice().pool();
        t8.playAction(t8.alice(), "101433:blood_to_pool", t8.alice(), pcv,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, gio8.id()));
        assertThat(gio8.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(3);
        assertThat(t8.alice().pool()).isEqualTo(poolBefore8 + 1);

        // 9. Powerbase: Chicago (101434): unlock phase add 1 blood, then collect to pool on next unlock
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView pchi = t9.spawnHandCard(t9.alice(), "101434");
        t9.enterMasterPhase(t9.alice(), 1);
        t9.playAction(t9.alice(), "101434", t9.alice(), pchi);
        t9.enterUnlockPhase(t9.alice());
        t9.playAction(t9.alice(), "101434:add_blood", t9.alice(), pchi);
        assertThat(pchi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        pchi.set(Attributes.LOCKED, false);
        int poolBefore9 = t9.alice().pool();
        t9.playAction(t9.alice(), "101434:collect_pool", t9.alice(), pchi);
        assertThat(t9.alice().pool()).isEqualTo(poolBefore9 + 1);
        assertThat(pchi.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(0);

        // 10. Redeem the Lost Soul (101577): remove cap 8 vampire from ash heap -> gain 4 pool
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView dead10 = t10.spawnVampire(t10.alice(), VAMP_TREMERE, 0); // cap 8
        dead10.moveTo(Region.ASH_HEAP);
        t10.game().reconcile();
        CardView rls = t10.spawnHandCard(t10.alice(), "101577");
        int poolBefore10 = t10.alice().pool();
        t10.enterMasterPhase(t10.alice(), 1);
        t10.playAction(t10.alice(), "101577", t10.alice(), rls,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, dead10.id()));
        assertThat(dead10.region()).isEqualTo(Region.REMOVED);
        assertThat(t10.alice().pool()).isEqualTo(poolBefore10 + 4);

        // 11. Seattle Committee (101704): lock in master phase to make untitled non-Anarch vampire Anarch
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView cam11 = t11.spawnVampire(t11.alice(), VAMP_TREMERE, 6);
        CardView sc = t11.spawnHandCard(t11.alice(), "101704");
        t11.enterMasterPhase(t11.alice(), 1);
        t11.playAction(t11.alice(), "101704", t11.alice(), sc);
        t11.playAction(t11.alice(), "101704:make_anarch", t11.alice(), sc,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, cam11.id()));
        assertThat(cam11.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
    }

    // -------------------------------------------------------------------------
    // Part 3A: Attachments, Locations & One-Shots (9 cards)
    // -------------------------------------------------------------------------

    @Test
    void part3MastersAttachmentsLocationsAndOneShots() {
        // 1. Shakar (101748): Black Hand vampire enters combat with younger non-Black Hand vampire
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView bh1 = t1.spawnVampire(t1.alice(), VAMP_BLACK_HAND, 6); // cap 8
        CardView target1 = t1.spawnVampire(t1.bob(), VAMP_GANGREL, 3); // cap 3
        CardView shakar = t1.spawnHandCard(t1.alice(), "101748");
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playAction(t1.alice(), "101748", t1.alice(), shakar,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bh1.id()));
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "101748:rush", bh1, shakar,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, target1.id()));
        t1.resolveCurrentActionUnblocked();
        assertThat(t1.game().view().currentCombat()).isPresent();

        // 2. Svadharma (101912): add 2 blood to ready Ravnos
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView rav2 = t2.spawnVampire(t2.alice(), VAMP_RAVNOS, 0); // cap 2
        CardView svad = t2.spawnHandCard(t2.alice(), "101912");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playAction(t2.alice(), "101912", t2.alice(), svad,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, rav2.id()));
        assertThat(rav2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(2);

        // 3. Tabriz Assembly (101924): True Brujah; +1 hand size; unlock phase True Brujah gains 1 blood
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView tb = t3.spawnVampire(t3.alice(), VAMP_TRUE_BRUJAH, 4);
        int handBefore3 = t3.alice().handSize();
        CardView tabriz = t3.spawnHandCard(t3.alice(), "101924");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playAction(t3.alice(), "101924", t3.alice(), tabriz);
        assertThat(t3.alice().handSize()).isEqualTo(handBefore3 + 1);
        t3.enterUnlockPhase(t3.alice());
        t3.playAction(t3.alice(), "101924:gain_blood", t3.alice(), tabriz,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, tb.id()));
        assertThat(tb.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 4. Talons of the Dead (101933): Gangrel antitribu gets aggravated hand damage
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView ga4 = t4.spawnVampire(t4.alice(), VAMP_GANGREL_ANTI, 6);
        CardView bob4 = t4.spawnVampire(t4.bob(), VAMP_GANGREL, 3);
        CardView talons = t4.spawnHandCard(t4.alice(), "101933");
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playAction(t4.alice(), "101933", t4.alice(), talons,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, ga4.id()));
        t4.enterMinionPhase(t4.alice());
        t4.startStandaloneCombat(ga4, bob4);
        assertThat(t4.currentCombat().handStrikeDamageType(ga4.id())).isEqualTo(DamageType.AGGRAVATED);

        // 5. The Art of Pain (100098): Toreador antitribu gets +2 strength
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView ta5 = t5.spawnVampire(t5.alice(), VAMP_TOR_ANTI, 4);
        int strBefore5 = ta5.integerValue(Attributes.STRENGTH, 1).value();
        CardView aop = t5.spawnHandCard(t5.alice(), "100098");
        t5.enterMasterPhase(t5.alice(), 1);
        t5.playAction(t5.alice(), "100098", t5.alice(), aop,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, ta5.id()));
        assertThat(ta5.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(strBefore5 + 2);

        // 6. The Eternals of Sirius (100667): gain 5 pool (net +1) or +5 blood to uncontrolled Ministry cap >= 9
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        t6.spawnVampire(t6.alice(), VAMP_MINISTRY, 4);
        CardView uncMin = t6.spawnUncontrolled(t6.alice(), VAMP_MINISTRY_10, 0);
        CardView eos = t6.spawnHandCard(t6.alice(), "100667");
        t6.enterMasterPhase(t6.alice(), 1);
        t6.playAction(t6.alice(), "100667_2", t6.alice(), eos,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, uncMin.id()));
        assertThat(uncMin.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        // 7. The Louvre, Paris (101127): Toreador; lock to lock a Toreador
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView tor7 = t7.spawnVampire(t7.alice(), VAMP_TOREADOR, 5);
        CardView louvre = t7.spawnHandCard(t7.alice(), "101127");
        t7.enterMasterPhase(t7.alice(), 1);
        t7.playAction(t7.alice(), "101127", t7.alice(), louvre);
        t7.playAction(t7.alice(), "101127:lock", t7.alice(), louvre,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, tor7.id()));
        assertThat(tor7.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 8. Unnatural Disaster (102080): burn a location
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView loc8 = t8.spawnHandCard(t8.bob(), CARD_ACADEMIC_HG);
        loc8.moveTo(Region.IN_PLAY);
        t8.bob().attachView(loc8);
        t8.game().reconcile();
        CardView ud = t8.spawnHandCard(t8.alice(), "102080");
        t8.enterMasterPhase(t8.alice(), 1);
        t8.playAction(t8.alice(), "102080", t8.alice(), ud,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, loc8.id()));
        assertThat(loc8.region()).isEqualTo(Region.ASH_HEAP);

        // 9. Vulnerability (102134): burn a vampire in torpor
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView torp9 = t9.spawnVampire(t9.bob(), VAMP_GANGREL, 0);
        torp9.moveTo(Region.TORPOR);
        t9.game().reconcile();
        CardView vuln = t9.spawnHandCard(t9.alice(), "102134");
        t9.enterMasterPhase(t9.alice(), 1);
        t9.playAction(t9.alice(), "102134", t9.alice(), vuln,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, torp9.id()));
        assertThat(torp9.region()).isEqualTo(Region.ASH_HEAP);
    }

    // -------------------------------------------------------------------------
    // Part 3B: Post-Action Locations, Edge, Watchtowers & Titles (6 cards)
    // -------------------------------------------------------------------------

    @Test
    void part3MastersPostActionWatchtowersAndTitles() {
        // 1. Tower of London (102001): Giovanni; lock in POST_ACTION after [nec] action to gain 1 pool
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView gio1 = t1.spawnVampire(t1.alice(), VAMP_GIOVANNI, 4);
        CardView targetAlly1 = t1.spawnAlly(t1.bob(), "100298", 2); // Carlton Van Wyk (Mortal ally)
        CardView tol = t1.spawnHandCard(t1.alice(), "102001");
        CardView chair = t1.spawnHandCard(t1.alice(), CARD_CHAIR_OF_HADES);
        t1.enterMasterPhase(t1.alice(), 1);
        t1.playAction(t1.alice(), "102001", t1.alice(), tol);
        int poolBefore1 = t1.alice().pool();
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), CARD_CHAIR_OF_HADES, gio1, chair,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, targetAlly1.id()));
        t1.advanceActionTo(ActionState.POST_ACTION);
        t1.playAction(t1.alice(), "102001:gain_pool", gio1, tol);
        assertThat(t1.alice().pool()).isEqualTo(poolBefore1 + 1);
        assertThat(tol.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 2. Using the Advantage (102086): Nosferatu antitribu; unlock phase with Edge -> gain 1 pool
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        t2.spawnVampire(t2.alice(), VAMP_NOS_ANTI, 4);
        t2.game().view().setEdgeHolder(t2.alice().id());
        CardView uta = t2.spawnHandCard(t2.alice(), "102086");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playAction(t2.alice(), "102086", t2.alice(), uta);
        int poolBefore2 = t2.alice().pool();
        t2.enterUnlockPhase(t2.alice());
        t2.playAction(t2.alice(), "102086:edge_pool", t2.alice(), uta);
        assertThat(t2.alice().pool()).isEqualTo(poolBefore2 + 1);

        // 3 & 4. Watchtower: Chosen are Called (102155) & Watchtower: Four Ride Forth (102156)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView seraph = t3.spawnVampire(t3.alice(), VAMP_SERAPH, 6);
        CardView wt1 = t3.spawnHandCard(t3.alice(), "102155");
        CardView wt2 = t3.spawnHandCard(t3.alice(), "102156");
        for (int i = 0; i < 5; i++) {
            t3.spawnHandCard(t3.alice(), "101097");
        }
        for (int i = 0; i < 4; i++) {
            t3.spawnLibraryCard(t3.alice(), "101097");
        }
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playAction(t3.alice(), "102155", t3.alice(), wt1);
        assertThat(wt1.region()).isEqualTo(Region.IN_PLAY);
        t3.alice().set(Attributes.MASTER_ACTIONS, 2);
        int handBefore3 = t3.alice().hand().size();
        t3.playAction(t3.alice(), "102155:draw3", t3.alice(), wt1);
        assertThat(t3.alice().hand().size()).isGreaterThanOrEqualTo(handBefore3 + 3);
        t3.discardDownToHandSize(t3.alice(), wt2);
        // Playing a second Watchtower burns the first one
        t3.playAction(t3.alice(), "102156", t3.alice(), wt2);
        assertThat(wt1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(wt2.region()).isEqualTo(Region.IN_PLAY);
        seraph.set(Attributes.LOCKED, true);
        t3.enterDiscardPhase(t3.alice());
        t3.playAction(t3.alice(), "102156:unlock_bh", t3.alice(), wt2,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, seraph.id()));
        assertThat(seraph.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 5. Respected Representative (102388): +1 blood and Camarilla Primogen title
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView cam5 = t5.spawnVampire(t5.alice(), VAMP_TREMERE, 5); // untitled, Cam, cap 8
        CardView rr = t5.spawnHandCard(t5.alice(), "102388");
        t5.enterMasterPhase(t5.alice(), 1);
        t5.playAction(t5.alice(), "102388", t5.alice(), rr,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, cam5.id()));
        assertThat(cam5.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6);
        assertThat(cam5.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRIMOGEN);

        // 6. The Art Hole, New York (102369): requires Primogen; lock in POST_ACTION to unlock Primogen
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView prim6 = t6.spawnVampire(t6.alice(), VAMP_PRIMOGEN, 6);
        CardView artHole = t6.spawnHandCard(t6.alice(), "102369");
        t6.enterMasterPhase(t6.alice(), 1);
        t6.playAction(t6.alice(), "102369", t6.alice(), artHole);
        t6.enterMinionPhase(t6.alice());
        t6.declareBleed(t6.alice(), prim6);
        t6.advanceActionTo(ActionState.POST_ACTION);
        assertThat(prim6.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t6.playAction(t6.alice(), "102369:unlock_primogen", prim6, artHole);
        assertThat(prim6.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(artHole.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }
}
