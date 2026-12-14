package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 42 Wave 13 Political Action cards implemented in
 * {@code net.vekn.vtes.cards.library.political}.
 */
class PoliticalWave13Test {

    // Verified test vampires & cards
    private static final String VAMP_JUSTICAR = "200060";         // Alonso Petrodon (cap 10, Nosferatu, Justicar)
    private static final String VAMP_INNER_CIRCLE = "200011";     // Adana de Sforza (cap 11, Brujah, Inner Circle)
    private static final String VAMP_PRINCE = "201529";           // Alexa Draper (cap 8, Ventrue, Prince)
    private static final String VAMP_ARCHBISHOP = "200017";       // Aeron (cap 9, Nosferatu antitribu, Archbishop)
    private static final String VAMP_BARON = "201664";            // Adrino Manauara (cap 8, Tzimisce, Anarch, Baron)
    private static final String VAMP_SABBAT_10 = "201733";        // Aaradhya (cap 10, Ventrue, Sabbat, Cardinal)
    private static final String VAMP_VENTRUE_6 = "200040";        // Alan Sovereign (cap 6, Ventrue)
    private static final String VAMP_TREMERE_8 = "201623";        // Abraham DuSable (cap 8, Tremere, Camarilla)
    private static final String VAMP_MEL = "200091";              // Angela Preston (cap 5, Daughter of Cacophony, MEL)
    private static final String VAMP_MINISTRY = "200001";         // Aabbt Kindred (cap 4, Ministry)
    private static final String VAMP_BANU_HAQIM = "200004";       // Abd al-Rashid (cap 5, Banu Haqim)
    private static final String VAMP_CAITIFF = "200018";          // Afifa (cap 1, Caitiff)
    private static final String VAMP_GANGREL = "200077";          // Anastasia Grey (cap 3, Gangrel)
    private static final String VAMP_LAIBON = "200008";           // Abiku (cap 6, Osebo, Laibon)
    private static final String VAMP_LOW_CAP = "200003";          // Aaron Duggan (cap 2, Lasombra, Sabbat)
    private static final String VAMP_SERAPH = "200165";           // Banjoko (Black Hand, Seraph)

    private static final String ALLY_ROYALS = "102217";           // 47th Street Royals
    private static final String EQUIP_JACKET = "101081";          // Leather Jacket

    private static final List<String> ALL_42_IDS = List.of(
            // Group A (16)
            "100115", "100151", "100289", "100431", "100564", "100671", "100933", "101031",
            "101167", "101391", "101417", "101535", "100731", "101986", "102010", "102019",
            // Group B (19)
            "100371", "100382", "102271", "100411", "100672", "100700", "100732", "101109",
            "101260", "101377", "101390", "101499", "101583", "101671", "101699", "101379",
            "101709", "102004", "102099",
            // Group C (7)
            "100736", "100881", "101695", "101952", "102148", "102157", "102195");

    @Test
    void all42Wave13PoliticalActionsAreRegisteredWithRealDefinitions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_42_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 13 political card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Political card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // Group A: Global Pool, Blood & Burn Referendums (16 cards)
    // -------------------------------------------------------------------------

    @Test
    void groupAGlobalPoolBloodAndBurnReferendums() {
        // 1. Autarkis Persecution (100115): each Methuselah gains 1 pool per minion controlled
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_PRINCE, 6);
        t1.spawnAlly(t1.alice(), ALLY_ROYALS, 2);
        CardView c1 = t1.spawnHandCard(t1.alice(), "100115");
        int pool1 = t1.alice().pool();
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100115", a1, c1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.alice(), a1);
        assertThat(t1.alice().pool()).isEqualTo(pool1 + 2);

        // 2. Benefit Performance (100151): +1 pool per Daughter; non-Daughter voting FOR gains 1 blood
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView doc2 = t2.spawnVampire(t2.alice(), VAMP_MEL, 4);
        CardView prince2 = t2.spawnVampire(t2.alice(), VAMP_PRINCE, 4);
        CardView c2 = t2.spawnHandCard(t2.alice(), "100151");
        int pool2 = t2.alice().pool();
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100151", doc2, c2);
        t2.resolveCurrentActionUnblocked();
        t2.resolveReferendumFor(t2.alice(), prince2);
        assertThat(t2.alice().pool()).isEqualTo(pool2 + 1);
        assertThat(prince2.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 3. Can't Take it with You (100289): +1 pool, -1 per equipment/location/retainer
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_PRINCE, 6);
        CardView eq3 = t3.spawnHandCard(t3.alice(), EQUIP_JACKET);
        eq3.moveTo(Region.IN_PLAY);
        a3.attachView(eq3);
        CardView eq3b = t3.spawnHandCard(t3.alice(), EQUIP_JACKET);
        eq3b.moveTo(Region.IN_PLAY);
        a3.attachView(eq3b);
        t3.game().reconcile();
        CardView c3 = t3.spawnHandCard(t3.alice(), "100289");
        int pool3 = t3.alice().pool();
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "100289", a3, c3);
        t3.resolveCurrentActionUnblocked();
        t3.resolveReferendumFor(t3.alice(), a3);
        assertThat(t3.alice().pool()).isEqualTo(pool3 - 1); // +1 - 2

        // 4. Corruption's Purge (100431): Ministry burns 2 blood, goes to torpor if 0
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView a4 = t4.spawnVampire(t4.alice(), VAMP_PRINCE, 6);
        CardView min4 = t4.spawnVampire(t4.bob(), VAMP_MINISTRY, 2);
        CardView c4 = t4.spawnHandCard(t4.alice(), "100431");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "100431", a4, c4);
        t4.resolveCurrentActionUnblocked();
        t4.resolveReferendumFor(t4.alice(), a4);
        assertThat(min4.region()).isEqualTo(Region.TORPOR);

        // 5. Diversity (100564): +1 pool per distinct clan of ready vampires
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView a5 = t5.spawnVampire(t5.alice(), VAMP_PRINCE, 6); // Ventrue
        t5.spawnVampire(t5.alice(), VAMP_TREMERE_8, 6); // Tremere
        t5.spawnVampire(t5.alice(), VAMP_VENTRUE_6, 5); // Ventrue duplicate
        CardView c5 = t5.spawnHandCard(t5.alice(), "100564");
        int pool5 = t5.alice().pool();
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "100564", a5, c5);
        t5.resolveCurrentActionUnblocked();
        t5.resolveReferendumFor(t5.alice(), a5);
        assertThat(t5.alice().pool()).isEqualTo(pool5 + 2);

        // 6. Exclusion Principle (100671): +1 pool per ready Independent or Anarch vampire
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView a6 = t6.spawnVampire(t6.alice(), VAMP_BARON, 6); // Anarch
        t6.spawnVampire(t6.alice(), VAMP_BANU_HAQIM, 4); // Independent
        CardView c6 = t6.spawnHandCard(t6.alice(), "100671");
        int pool6 = t6.alice().pool();
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "100671", a6, c6);
        t6.resolveCurrentActionUnblocked();
        t6.resolveReferendumFor(t6.alice(), a6);
        assertThat(t6.alice().pool()).isEqualTo(pool6 + 2);

        // 7. Honor the Elders (100933): ready & uncontrolled vampires cap >= 8 gain 1 blood
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView a7 = t7.spawnVampire(t7.alice(), VAMP_PRINCE, 5); // cap 8
        CardView unc7 = t7.spawnUncontrolled(t7.alice(), VAMP_TREMERE_8, 2); // cap 8
        CardView c7 = t7.spawnHandCard(t7.alice(), "100933");
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "100933", a7, c7);
        t7.resolveCurrentActionUnblocked();
        t7.resolveReferendumFor(t7.alice(), a7);
        assertThat(a7.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6);
        assertThat(unc7.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 8. Justicar Retribution (101031): Camarilla burns all vampires with bleed >= 3
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView a8 = t8.spawnVampire(t8.alice(), VAMP_PRINCE, 6);
        CardView bleeder8 = t8.spawnVampire(t8.bob(), VAMP_GANGREL, 3);
        bleeder8.set(Attributes.BLEED_AMOUNT, 3);
        CardView c8 = t8.spawnHandCard(t8.alice(), "101031");
        t8.enterMinionPhase(t8.alice());
        t8.playAction(t8.alice(), "101031", a8, c8);
        t8.resolveCurrentActionUnblocked();
        t8.resolveReferendumFor(t8.alice(), a8);
        assertThat(bleeder8.region()).isEqualTo(Region.ASH_HEAP);

        // 9. Mark of the Damned (101167): burn X pool = vampires in prey's ash heap
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView a9 = t9.spawnVampire(t9.alice(), VAMP_PRINCE, 6);
        CardView dead9 = t9.spawnVampire(t9.bob(), VAMP_GANGREL, 0);
        dead9.moveTo(Region.ASH_HEAP);
        t9.game().reconcile();
        CardView c9 = t9.spawnHandCard(t9.alice(), "101167");
        int pool9 = t9.alice().pool();
        t9.enterMinionPhase(t9.alice());
        t9.playAction(t9.alice(), "101167", a9, c9);
        t9.resolveCurrentActionUnblocked();
        t9.resolveReferendumFor(t9.alice(), a9);
        assertThat(t9.alice().pool()).isEqualTo(pool9 - 1);

        // 10. Perpetual Care (101391): burn 2 pool per vampire in torpor controlled
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView a10 = t10.spawnVampire(t10.alice(), VAMP_PRINCE, 6);
        t10.spawnTorporVampire(t10.bob(), VAMP_GANGREL, 0);
        CardView c10 = t10.spawnHandCard(t10.alice(), "101391");
        int bobPool10 = t10.bob().pool();
        t10.enterMinionPhase(t10.alice());
        t10.playAction(t10.alice(), "101391", a10, c10);
        t10.resolveCurrentActionUnblocked();
        t10.resolveReferendumFor(t10.alice(), a10);
        assertThat(t10.bob().pool()).isEqualTo(bobPool10 - 2);

        // 11. Political Stranglehold (101417): +3 pool per vampire cap >= 8 (max 1/game)
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView a11 = t11.spawnVampire(t11.alice(), VAMP_PRINCE, 6); // cap 8
        CardView c11 = t11.spawnHandCard(t11.alice(), "101417");
        int pool11 = t11.alice().pool();
        t11.enterMinionPhase(t11.alice());
        t11.playAction(t11.alice(), "101417", a11, c11);
        t11.resolveCurrentActionUnblocked();
        t11.resolveReferendumFor(t11.alice(), a11);
        assertThat(t11.alice().pool()).isEqualTo(pool11 + 3);

        // 12. Rabble Razing (101535): vampires cap < 4 burn 1 blood
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView a12 = t12.spawnVampire(t12.alice(), VAMP_PRINCE, 6);
        CardView small12 = t12.spawnVampire(t12.bob(), VAMP_LOW_CAP, 2); // cap 2
        CardView c12 = t12.spawnHandCard(t12.alice(), "101535");
        t12.enterMinionPhase(t12.alice());
        t12.playAction(t12.alice(), "101535", a12, c12);
        t12.resolveCurrentActionUnblocked();
        t12.resolveReferendumFor(t12.alice(), a12);
        assertThat(small12.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(1);
        assertThat(a12.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(6);

        // 13. The Final Nights (100731): failed -> acting vampire burns 1 blood
        CardTestHarness t13 = CardTestHarness.twoPlayer();
        CardView a13 = t13.spawnVampire(t13.alice(), VAMP_TREMERE_8, 6); // untitled
        CardView bob13 = t13.spawnVampire(t13.bob(), VAMP_PRINCE, 6); // 2 votes
        CardView c13 = t13.spawnHandCard(t13.alice(), "100731");
        t13.enterMinionPhase(t13.alice());
        t13.playAction(t13.alice(), "100731", a13, c13);
        t13.resolveCurrentActionUnblocked();
        t13.resolveReferendum(t13.bob(), bob13, VoteSide.AGAINST, 2);
        assertThat(a13.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 14. Tithings (101986): Sabbat cap > 6 steals 1 pool from Methuselahs without cap > 6
        CardTestHarness t14 = CardTestHarness.twoPlayer();
        CardView a14 = t14.spawnVampire(t14.alice(), VAMP_SABBAT_10, 6); // cap 10, Sabbat
        t14.spawnVampire(t14.bob(), VAMP_LOW_CAP, 2); // cap 2
        CardView c14 = t14.spawnHandCard(t14.alice(), "101986");
        int alicePool14 = t14.alice().pool();
        int bobPool14 = t14.bob().pool();
        t14.enterMinionPhase(t14.alice());
        t14.playAction(t14.alice(), "101986", a14, c14);
        t14.resolveCurrentActionUnblocked();
        t14.resolveReferendumFor(t14.alice(), a14);
        assertThat(t14.alice().pool()).isEqualTo(alicePool14 + 1);
        assertThat(t14.bob().pool()).isEqualTo(bobPool14 - 1);

        // 15. Transfer of Power (102010): steal 1 pool from Methuselahs with more pool
        CardTestHarness t15 = CardTestHarness.twoPlayer();
        CardView a15 = t15.spawnVampire(t15.alice(), VAMP_PRINCE, 6);
        t15.alice().set(Attributes.POOL, 10);
        t15.bob().set(Attributes.POOL, 20);
        CardView c15 = t15.spawnHandCard(t15.alice(), "102010");
        t15.enterMinionPhase(t15.alice());
        t15.playAction(t15.alice(), "102010", a15, c15);
        t15.resolveCurrentActionUnblocked();
        t15.resolveReferendumFor(t15.alice(), a15);
        assertThat(t15.alice().pool()).isEqualTo(11);
        assertThat(t15.bob().pool()).isEqualTo(19);

        // 16. Treaty of Tyre Enforced (102019): each Methuselah burns X+1 pool (X = Banu Haqim controlled)
        CardTestHarness t16 = CardTestHarness.twoPlayer();
        CardView a16 = t16.spawnVampire(t16.alice(), VAMP_PRINCE, 6);
        t16.spawnVampire(t16.bob(), VAMP_BANU_HAQIM, 4);
        CardView c16 = t16.spawnHandCard(t16.alice(), "102019");
        int alicePool16 = t16.alice().pool();
        int bobPool16 = t16.bob().pool();
        t16.enterMinionPhase(t16.alice());
        t16.playAction(t16.alice(), "102019", a16, c16);
        t16.resolveCurrentActionUnblocked();
        t16.resolveReferendumFor(t16.alice(), a16);
        assertThat(t16.alice().pool()).isEqualTo(alicePool16 - 1);
        assertThat(t16.bob().pool()).isEqualTo(bobPool16 - 2);
    }

    // -------------------------------------------------------------------------
    // Group B1: Targeted Referendums (10 cards)
    // -------------------------------------------------------------------------

    @Test
    void groupBTargetedReferendumsPart1() {
        // 1. Code of Milan Suspended (100371): Edge holder burns 1 pool
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_SABBAT_10, 6);
        t1.game().view().setEdgeHolder(t1.bob().id());
        CardView c1 = t1.spawnHandCard(t1.alice(), "100371");
        int bobPool1 = t1.bob().pool();
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100371", a1, c1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.alice(), a1);
        assertThat(t1.bob().pool()).isEqualTo(bobPool1 - 1);

        // 2. Command of the Harpies (100382): ready Prince loses title
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_JUSTICAR, 6);
        CardView bobPrince = t2.spawnVampire(t2.bob(), VAMP_PRINCE, 6);
        CardView c2 = t2.spawnHandCard(t2.alice(), "100382");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100382", a2, c2);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_MINION, bobPrince);
        t2.resolveReferendumFor(t2.alice(), a2);
        assertThat(bobPrince.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // 3. Confiscation (102271): chosen vampire takes control of chosen equipment
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_PRINCE, 6);
        CardView bob3 = t3.spawnVampire(t3.bob(), VAMP_GANGREL, 3);
        CardView eq3 = t3.spawnHandCard(t3.bob(), EQUIP_JACKET);
        eq3.moveTo(Region.IN_PLAY);
        bob3.attachView(eq3);
        t3.game().reconcile();
        CardView c3 = t3.spawnHandCard(t3.alice(), "102271");
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "102271", a3, c3);
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.TARGET_CARD, eq3);
        t3.provideArg(t3.alice(), Attributes.TARGET_MINION, a3);
        t3.resolveReferendumFor(t3.alice(), a3);
        assertThat(eq3.controllerId()).isEqualTo(t3.alice().id());
        assertThat(a3.attachedViews()).anyMatch(v -> v.id().equals(eq3.id()));

        // 4. Consanguineous Condemnation (100411): lock all vampires of chosen clan
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView a4 = t4.spawnVampire(t4.alice(), VAMP_PRINCE, 6);
        CardView bobGangrel = t4.spawnVampire(t4.bob(), VAMP_GANGREL, 3);
        CardView c4 = t4.spawnHandCard(t4.alice(), "100411");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "100411", a4, c4);
        t4.resolveCurrentActionUnblocked();
        t4.provideArg(t4.alice(), Attributes.CLAN, "Gangrel");
        t4.resolveReferendumFor(t4.alice(), a4);
        assertThat(bobGangrel.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 5. Excommunication (100672): ready Archbishop loses title
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView a5 = t5.spawnVampire(t5.alice(), VAMP_SABBAT_10, 6);
        CardView bobArch = t5.spawnVampire(t5.bob(), VAMP_ARCHBISHOP, 6);
        CardView c5 = t5.spawnHandCard(t5.alice(), "100672");
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "100672", a5, c5);
        t5.resolveCurrentActionUnblocked();
        t5.provideArg(t5.alice(), Attributes.TARGET_MINION, bobArch);
        t5.resolveReferendumFor(t5.alice(), a5);
        assertThat(bobArch.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();

        // 6. Fanfare for Elysium (100700): [MEL] older vampire gains 1 blood & enters play; burn in combat
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView mel6 = t6.spawnVampire(t6.alice(), VAMP_MEL, 4); // cap 5
        CardView elder6 = t6.spawnVampire(t6.alice(), VAMP_PRINCE, 4); // cap 8
        CardView bob6 = t6.spawnVampire(t6.bob(), VAMP_GANGREL, 3);
        CardView c6 = t6.spawnHandCard(t6.alice(), "100700");
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "100700_2", mel6, c6);
        t6.resolveCurrentActionUnblocked();
        t6.provideArg(t6.alice(), Attributes.TARGET_MINIONS, elder6.id().toString());
        t6.resolveReferendumFor(t6.alice(), elder6);
        assertThat(elder6.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);
        assertThat(c6.region()).isEqualTo(Region.IN_PLAY);
        t6.startStandaloneCombat(elder6, bob6);
        assertThat(t6.currentCombat().step()).isEqualTo(CombatStep.BEFORE_RANGE);
        t6.playAction(t6.alice(), "100700:end_combat", t6.alice(), c6);
        assertThat(c6.region()).isEqualTo(Region.ASH_HEAP);

        // 7. Finding the Path (100732): chosen half burn 1 pool, unchosen gain 1 pool
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView a7 = t7.spawnVampire(t7.alice(), VAMP_PRINCE, 6);
        CardView c7 = t7.spawnHandCard(t7.alice(), "100732");
        int alicePool7 = t7.alice().pool();
        int bobPool7 = t7.bob().pool();
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "100732", a7, c7);
        t7.resolveCurrentActionUnblocked();
        t7.provideArg(t7.alice(), Attributes.TARGET_PLAYERS, t7.bob().id().toString());
        t7.resolveReferendumFor(t7.alice(), a7);
        assertThat(t7.bob().pool()).isEqualTo(bobPool7 - 1);
        assertThat(t7.alice().pool()).isEqualTo(alicePool7 + 1);

        // 8. Lily Prelude (101109): [MEL] allocate 4 pool burn + choose player gaining 1 pool
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView mel8 = t8.spawnVampire(t8.alice(), VAMP_MEL, 4);
        CardView prince8 = t8.spawnVampire(t8.alice(), VAMP_PRINCE, 6);
        CardView c8 = t8.spawnHandCard(t8.alice(), "101109");
        int alicePool8 = t8.alice().pool();
        int bobPool8 = t8.bob().pool();
        t8.enterMinionPhase(t8.alice());
        t8.playAction(t8.alice(), "101109_2", mel8, c8);
        t8.resolveCurrentActionUnblocked();
        t8.provideArg(t8.alice(), Attributes.ALLOCATIONS, t8.bob().id() + "=4");
        t8.provideArg(t8.alice(), Attributes.TARGET_PLAYER, t8.alice());
        t8.resolveReferendumFor(t8.alice(), prince8);
        assertThat(t8.bob().pool()).isEqualTo(bobPool8 - 4);
        assertThat(t8.alice().pool()).isEqualTo(alicePool8 + 1);

        // 9. My Kin Against the World (101260): unlock acting + younger same-clan vampire
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView a9 = t9.spawnVampire(t9.alice(), VAMP_PRINCE, 6); // Ventrue cap 8
        CardView young9 = t9.spawnVampire(t9.alice(), VAMP_VENTRUE_6, 4); // Ventrue cap 6
        young9.set(Attributes.LOCKED, true);
        CardView c9 = t9.spawnHandCard(t9.alice(), "101260");
        t9.enterMinionPhase(t9.alice());
        t9.playAction(t9.alice(), "101260", a9, c9);
        t9.resolveCurrentActionUnblocked();
        t9.provideArg(t9.alice(), Attributes.TARGET_MINIONS, young9.id().toString());
        t9.resolveReferendumFor(t9.alice(), a9);
        assertThat(a9.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(young9.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 10. Patsy (101377): Baron with Edge removes title and burns 2 pool from controller
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView baron10 = t10.spawnVampire(t10.alice(), VAMP_BARON, 6);
        CardView bobPrince10 = t10.spawnVampire(t10.bob(), VAMP_PRINCE, 6);
        t10.game().view().setEdgeHolder(t10.alice().id());
        CardView c10 = t10.spawnHandCard(t10.alice(), "101377");
        int bobPool10 = t10.bob().pool();
        t10.enterMinionPhase(t10.alice());
        t10.playAction(t10.alice(), "101377", baron10, c10);
        t10.resolveCurrentActionUnblocked();
        t10.provideArg(t10.alice(), Attributes.TARGET_MINION, bobPrince10);
        t10.resolveReferendumFor(t10.alice(), baron10);
        assertThat(t10.game().view().edgeHolderId()).isEmpty();
        assertThat(bobPrince10.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(t10.bob().pool()).isEqualTo(bobPool10 - 2);
    }

    // -------------------------------------------------------------------------
    // Group B2: Targeted Referendums Part 2 (9 cards)
    // -------------------------------------------------------------------------

    @Test
    void groupBTargetedReferendumsPart2() {
        // 1. Permanent Vacation (101390): remove ready ally from game
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_PRINCE, 6);
        CardView ally1 = t1.spawnAlly(t1.bob(), ALLY_ROYALS, 2);
        CardView c1 = t1.spawnHandCard(t1.alice(), "101390");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "101390", a1, c1);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, ally1);
        t1.resolveReferendumFor(t1.alice(), a1);
        assertThat(ally1.region()).isEqualTo(Region.REMOVED);

        // 2. Protect Thine Own (101499): Justicar burns non-Camarilla cap < 6
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_JUSTICAR, 6);
        CardView sab2 = t2.spawnVampire(t2.bob(), VAMP_LOW_CAP, 2);
        CardView c2 = t2.spawnHandCard(t2.alice(), "101499");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "101499", a2, c2);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_MINION, sab2);
        t2.resolveReferendumFor(t2.alice(), a2);
        assertThat(sab2.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Regaining the Upper Hand (101583): chosen Methuselah gets Edge
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_PRINCE, 6);
        CardView c3 = t3.spawnHandCard(t3.alice(), "101583");
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "101583", a3, c3);
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.TARGET_PLAYER, t3.alice());
        t3.resolveReferendumFor(t3.alice(), a3);
        assertThat(t3.game().view().hasEdge(t3.alice().id())).isTrue();

        // 4. Sacrifice (101671): Sabbat cap > 7 burns same-clan cap < 7
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView a4 = t4.spawnVampire(t4.alice(), VAMP_SABBAT_10, 6); // Ventrue cap 10
        CardView victim4 = t4.spawnVampire(t4.bob(), VAMP_VENTRUE_6, 5); // Ventrue cap 6
        CardView c4 = t4.spawnHandCard(t4.alice(), "101671");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "101671", a4, c4);
        t4.resolveCurrentActionUnblocked();
        t4.provideArg(t4.alice(), Attributes.TARGET_MINION, victim4);
        t4.resolveReferendumFor(t4.alice(), a4);
        assertThat(victim4.region()).isEqualTo(Region.ASH_HEAP);

        // 5. Screw the Masquerade! (101699): all burn 1 pool, chosen burns 1 extra
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView a5 = t5.spawnVampire(t5.alice(), VAMP_PRINCE, 6);
        CardView c5 = t5.spawnHandCard(t5.alice(), "101699");
        int alicePool5 = t5.alice().pool();
        int bobPool5 = t5.bob().pool();
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "101699", a5, c5);
        t5.resolveCurrentActionUnblocked();
        t5.provideArg(t5.alice(), Attributes.TARGET_PLAYER, t5.bob());
        t5.resolveReferendumFor(t5.alice(), a5);
        assertThat(t5.alice().pool()).isEqualTo(alicePool5 - 1);
        assertThat(t5.bob().pool()).isEqualTo(bobPool5 - 2);

        // 6. The Peace of Khetamon (101379): move torpor vampire to uncontrolled
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView a6 = t6.spawnVampire(t6.alice(), VAMP_PRINCE, 6);
        CardView torp6 = t6.spawnTorporVampire(t6.bob(), VAMP_GANGREL, 2);
        CardView c6 = t6.spawnHandCard(t6.alice(), "101379");
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "101379", a6, c6);
        t6.resolveCurrentActionUnblocked();
        t6.provideArg(t6.alice(), Attributes.TARGET_MINION, torp6);
        t6.resolveReferendumFor(t6.alice(), a6);
        assertThat(torp6.region()).isEqualTo(Region.UNCONTROLLED);

        // 7. The Secret Must Be Kept (101709): Laibon burns ally/retainer & controller burns 1 pool
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView laibon7 = t7.spawnVampire(t7.alice(), VAMP_LAIBON, 5);
        CardView ally7 = t7.spawnAlly(t7.bob(), ALLY_ROYALS, 2);
        CardView c7 = t7.spawnHandCard(t7.alice(), "101709");
        int bobPool7 = t7.bob().pool();
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "101709", laibon7, c7);
        t7.resolveCurrentActionUnblocked();
        t7.provideArg(t7.alice(), Attributes.TARGET_MINIONS, ally7.id().toString());
        t7.resolveReferendumFor(t7.alice(), laibon7);
        assertThat(ally7.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t7.bob().pool()).isEqualTo(bobPool7 - 1);

        // 8. Tradition Upheld (102004): Prince burns ready Caitiff
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView a8 = t8.spawnVampire(t8.alice(), VAMP_PRINCE, 6);
        CardView cait8 = t8.spawnVampire(t8.bob(), VAMP_CAITIFF, 1);
        CardView c8 = t8.spawnHandCard(t8.alice(), "102004");
        t8.enterMinionPhase(t8.alice());
        t8.playAction(t8.alice(), "102004", a8, c8);
        t8.resolveCurrentActionUnblocked();
        t8.provideArg(t8.alice(), Attributes.TARGET_MINION, cait8);
        t8.resolveReferendumFor(t8.alice(), a8);
        assertThat(cait8.region()).isEqualTo(Region.ASH_HEAP);

        // 9. Veles' Hunt (102099): Gangrel burns prey's ally (cost 3 pool)
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView gang9 = t9.spawnVampire(t9.alice(), VAMP_GANGREL, 3);
        CardView ally9 = t9.spawnAlly(t9.bob(), ALLY_ROYALS, 2);
        CardView c9 = t9.spawnHandCard(t9.alice(), "102099");
        t9.enterMinionPhase(t9.alice());
        t9.playAction(t9.alice(), "102099", gang9, c9);
        t9.resolveCurrentActionUnblocked();
        t9.provideArg(t9.alice(), Attributes.TARGET_MINION, ally9);
        t9.resolveReferendumFor(t9.alice(), gang9);
        assertThat(ally9.region()).isEqualTo(Region.ASH_HEAP);
    }

    // -------------------------------------------------------------------------
    // Group C: Permanent / Attached Political Actions (7 cards)
    // -------------------------------------------------------------------------

    @Test
    void groupCPermanentAndAttachedPoliticalActions() {
        // 1. Firebrand (100736): attach to Anarch; burn 1 blood to unlock younger Anarch
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView baron1 = t1.spawnVampire(t1.alice(), VAMP_BARON, 6); // cap 8, Anarch
        CardView youngAnarch = t1.spawnVampire(t1.alice(), VAMP_LOW_CAP, 2);
        youngAnarch.set(Attributes.SECT, "ANARCH");
        youngAnarch.set(Attributes.LOCKED, true);
        CardView c1 = t1.spawnHandCard(t1.alice(), "100736");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100736", baron1, c1);
        t1.resolveCurrentActionUnblocked();
        t1.resolveReferendumFor(t1.alice(), baron1);
        assertThat(c1.region()).isEqualTo(Region.IN_PLAY);
        t1.playAction(t1.alice(), "100736:unlock_anarch", baron1, c1,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, youngAnarch.id()));
        assertThat(youngAnarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(baron1.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 2. Hand Intervention (100881): attach to chosen Methuselah (-1 hand size); burn Edge to burn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_SABBAT_10, 6);
        int bobHand2 = t2.bob().handSize();
        CardView c2 = t2.spawnHandCard(t2.alice(), "100881");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100881", a2, c2);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_PLAYER, t2.bob());
        t2.resolveReferendumFor(t2.alice(), a2);
        assertThat(t2.bob().handSize()).isEqualTo(bobHand2 - 1);
        t2.game().view().setEdgeHolder(t2.bob().id());
        t2.playAction(t2.bob(), "100881:burn_edge", t2.bob(), c2);
        assertThat(c2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t2.bob().handSize()).isEqualTo(bobHand2);

        // 3. Scourge (101695): attach to same-sect vampire & unlock actor; rush cap <= 4
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_PRINCE, 6);
        CardView bobSmall3 = t3.spawnVampire(t3.bob(), VAMP_LOW_CAP, 2);
        CardView c3 = t3.spawnHandCard(t3.alice(), "101695");
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "101695", a3, c3);
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.TARGET_MINION, a3);
        t3.resolveReferendumFor(t3.alice(), a3);
        assertThat(a3.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(c3.region()).isEqualTo(Region.IN_PLAY);
        t3.playAction(t3.alice(), "101695:rush", a3, c3,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSmall3.id()));
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.game().view().currentCombat()).isPresent();

        // 4. Templar (101952): attach to Sabbat vampire -> rush opponent's vampire (+1 stealth)
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView a4 = t4.spawnVampire(t4.alice(), VAMP_SABBAT_10, 6);
        CardView bob4 = t4.spawnVampire(t4.bob(), VAMP_GANGREL, 3);
        CardView c4 = t4.spawnHandCard(t4.alice(), "101952");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "101952", a4, c4);
        t4.resolveCurrentActionUnblocked();
        t4.provideArg(t4.alice(), Attributes.TARGET_MINION, a4);
        t4.resolveReferendumFor(t4.alice(), a4);
        if (t4.game().view().currentWindow() == net.vekn.vtes.enums.GameWindow.POST_ACTION) {
            t4.passActionImpulse(t4.alice());
        }
        assertThat(c4.region()).isEqualTo(Region.IN_PLAY);
        a4.set(Attributes.LOCKED, false);
        t4.playAction(t4.alice(), "101952:rush", a4, c4,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bob4.id()));
        t4.resolveCurrentActionUnblocked();
        assertThat(t4.game().view().currentCombat()).isPresent();

        // 5. Warrant (102148): attach to younger vampire; any vampire rushes bearer (costs 1 blood)
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView a5 = t5.spawnVampire(t5.alice(), VAMP_PRINCE, 6);
        CardView young5 = t5.spawnVampire(t5.bob(), VAMP_GANGREL, 3);
        CardView c5 = t5.spawnHandCard(t5.alice(), "102148");
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "102148", a5, c5);
        t5.resolveCurrentActionUnblocked();
        t5.provideArg(t5.alice(), Attributes.TARGET_MINION, young5);
        t5.resolveReferendumFor(t5.alice(), a5);
        assertThat(c5.region()).isEqualTo(Region.IN_PLAY);
        a5.set(Attributes.LOCKED, false);
        t5.playAction(t5.alice(), "102148:rush", a5, c5);
        t5.resolveCurrentActionUnblocked();
        assertThat(t5.game().view().currentCombat()).isPresent();
        assertThat(a5.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(5);

        // 6. Watchtower: Greatest Fall (102157): Seraph gets +2 votes, enters play, locks for +1 blood to Sabbat
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView seraph6 = t6.spawnVampire(t6.alice(), VAMP_SERAPH, 4);
        CardView sab6 = t6.spawnVampire(t6.alice(), VAMP_LOW_CAP, 1);
        CardView c6 = t6.spawnHandCard(t6.alice(), "102157");
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "102157", seraph6, c6);
        t6.resolveCurrentActionUnblocked();
        ReferendumView ref6 = t6.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref6.totalVotesForMinion(seraph6)).isGreaterThanOrEqualTo(2);
        t6.resolveReferendumFor(t6.alice(), seraph6);
        assertThat(c6.region()).isEqualTo(Region.IN_PLAY);
        t6.playAction(t6.alice(), "102157:add_blood", t6.alice(), c6,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, sab6.id()));
        assertThat(sab6.integerValue(Attributes.BLOOD, 0).value()).isEqualTo(2);

        // 7. Wrath of the Inner Circle (102195): Inner Circle strips Justicar title and reduces capacity by 1
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView ic7 = t7.spawnVampire(t7.alice(), VAMP_INNER_CIRCLE, 6);
        CardView bobJust = t7.spawnVampire(t7.bob(), VAMP_JUSTICAR, 6); // cap 10, Justicar
        CardView c7 = t7.spawnHandCard(t7.alice(), "102195");
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "102195", ic7, c7);
        t7.resolveCurrentActionUnblocked();
        t7.provideArg(t7.alice(), Attributes.TARGET_MINION, bobJust);
        t7.resolveReferendumFor(t7.alice(), ic7);
        assertThat(bobJust.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(bobJust.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(9);
    }
}
