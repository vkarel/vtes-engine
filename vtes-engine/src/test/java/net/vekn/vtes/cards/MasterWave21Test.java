package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 52 Wave 21 Master cards implemented in
 * {@code net.vekn.vtes.cards.library.master}.
 */
class MasterWave21Test {

    // Verified test vampires
    private static final String VAMP_JUSTICAR = "200095";       // Angus the Unruled (cap 10, Gangrel, Justicar)
    private static final String VAMP_BRUJAH = "200126";         // Appolonius (cap 10, Brujah, Anarch)
    private static final String VAMP_KIASYD = "200172";         // Bartholomew (cap 8, Kiasyd, Sabbat)
    private static final String VAMP_VENTRUE_8 = "200335";      // Democritus (cap 10, Ventrue, Camarilla)
    private static final String VAMP_VENTRUE_ANTI = "200198";   // Billy (cap 5, Ventrue antitribu, Sabbat)
    private static final String VAMP_BH = "200038";             // Al-Muntathir (cap 8, Sabbat, Black Hand)
    private static final String VAMP_GANGREL_ANTI = "200205";   // Blaise (cap 7, Gangrel antitribu, Sabbat)
    private static final String VAMP_TZIMISCE = "200013";       // Adhiambo (cap 6, Tzimisce)
    private static final String VAMP_MALK = "200012";           // Adelaide Davis (cap 4, Malkavian)
    private static final String VAMP_MALK_ANTI = "200054";      // Alicia Barrows (cap 9, Malkavian antitribu)
    private static final String VAMP_SCARCE = "200206";         // Blanche Hill (cap 6, Salubri, scarce)
    private static final String VAMP_BANU = "200035";           // Al-Ashrad (cap 9, Banu Haqim)
    private static final String VAMP_SAMEDI = "200167";         // The Baron (cap 9, Samedi)
    private static final String VAMP_TOR_ANTI = "200251";       // Carter (cap 2, Toreador antitribu, Sabbat)
    private static final String VAMP_MINISTRY = "200074";       // Amisa (cap 8, Ministry)
    private static final String VAMP_NOS = "200271";            // Chester DuBois (cap 7, Nosferatu)
    private static final String VAMP_BB_ILSE = "200628";        // Ilse (cap 6, Blood Brother G2)
    private static final String VAMP_BB_BARRY = "200170";       // Barry (cap 5, Blood Brother G2)
    private static final String VAMP_YOUNG = "200003";          // Aaron Duggan (cap 2, Lasombra, Sabbat)

    // Helper cards
    private static final String EQUIP_MAGNUM = "100001";        // .44 Magnum (ranged weapon)
    private static final String EQUIP_ASSAULT = "100107";       // Assault Rifle (pool 5, heavy weapon)
    private static final String ALLY_BRIGITTE = "100254";       // Brigitte Gebauer (ally)
    private static final String EVENT_ARMY = "100011";          // Absimiliard's Army (Event)
    private static final String POL_AU = "100059";              // Anarchist Uprising

    private static final List<String> ALL_52_IDS = List.of(
            // Part 1 (16)
            "100012", "100050", "100101", "100188", "100245", "100268", "100269", "100326",
            "100480", "100491", "100522", "100574", "100606", "100630", "100654", "100775",
            // Part 2 (26)
            "100805", "100830", "100895", "100938", "100942", "100943", "100951", "100968",
            "100975", "101013", "101086", "101091", "101150", "101152", "101228", "101278",
            "101308", "101383", "101394", "101442", "101500", "101548", "101569", "101586",
            "101601", "101710",
            // Part 3 (10)
            "100096", "100449", "100490", "100946", "101708", "101927", "101969", "102029",
            "102039", "102132");

    @Test
    void all52Wave21MasterCardsAreRegisteredWithRealDefinitions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_52_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 21 card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    @Test
    void part1All16MasterCards() {
        // 1. Absolution of the Diabolist (100012): OOT cancels impending blood hunt burn
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView just1 = t1.spawnVampire(t1.alice(), VAMP_JUSTICAR, 6);
        CardView ab1 = t1.spawnHandCard(t1.alice(), "100012");
        t1.enterMinionPhase(t1.alice());
        t1.alice().set(Attributes.MASTER_ACTIONS, 1);
        ReferendumView bhRef = StandardGameActions.startBloodHuntReferendum(t1.game(), just1, t1.alice().id());
        bhRef.set(Attributes.BLOOD_HUNT_BURN_PENDING, true);
        t1.playCardAction(t1.alice(), ab1, 0, t1.alice());
        assertThat(t1.game().view().currentReferendum()).isEmpty();
        assertThat(just1.region()).isEqualTo(Region.READY);

        // 2. Anachronism (100050): attaches to cap > 6 vamp and burns ranged weapon on it
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView v2 = t2.spawnVampire(t2.bob(), VAMP_VENTRUE_8, 6);
        CardView gun2 = t2.attachInPlayCard(t2.bob(), v2, EQUIP_MAGNUM);
        CardView an2 = t2.spawnHandCard(t2.alice(), "100050");
        t2.enterMasterPhase(t2.alice(), 1);
        t2.playCardAction(t2.alice(), an2, 0, t2.alice(), Arg.of(Attributes.TARGET_MINION, v2.id()));
        assertThat(gun2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(an2.attachedToId()).contains(v2.id());

        // 3. Artistically Inept (100101): Brujah attaches to Brujah
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView b3 = t3.spawnVampire(t3.alice(), VAMP_BRUJAH, 6);
        CardView ai3 = t3.spawnHandCard(t3.alice(), "100101");
        t3.enterMasterPhase(t3.alice(), 1);
        t3.playCardAction(t3.alice(), ai3, 0, t3.alice(), Arg.of(Attributes.TARGET_MINION, b3.id()));
        assertThat(ai3.attachedToId()).contains(b3.id());

        // 4. Blind Spot (100188): marks prey minion cannot block
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView a4 = t4.spawnVampire(t4.alice(), VAMP_BRUJAH, 6);
        CardView p4 = t4.spawnVampire(t4.bob(), VAMP_YOUNG, 2);
        CardView bs4 = t4.spawnHandCard(t4.alice(), "100188");
        t4.enterMasterPhase(t4.alice(), 1);
        t4.playCardAction(t4.alice(), bs4, 0, t4.alice(),
                Arg.of(Attributes.TARGET_MINION, a4.id()),
                Arg.of(Attributes.TARGET_MINION_2, p4.id()));
        assertThat(net.vekn.vtes.views.ActionView.isBlindSpotForbiddenAgainst(p4, a4.id())).isTrue();

        // 5. Brainwash (100245): attaches to prey's uncontrolled minion
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView unc5 = t5.spawnUncontrolled(t5.bob(), VAMP_YOUNG, 1);
        CardView bw5 = t5.spawnHandCard(t5.alice(), "100245");
        t5.enterMasterPhase(t5.alice(), 1);
        t5.playCardAction(t5.alice(), bw5, 0, t5.alice(), Arg.of(Attributes.TARGET_CARD, unc5.id()));
        assertThat(bw5.attachedToId()).contains(unc5.id());

        // 6. Burden the Mind (100268): attaches to minion
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView v6 = t6.spawnVampire(t6.bob(), VAMP_MALK, 4);
        CardView btm6 = t6.spawnHandCard(t6.alice(), "100268");
        t6.enterMasterPhase(t6.alice(), 1);
        t6.playCardAction(t6.alice(), btm6, 0, t6.alice(), Arg.of(Attributes.TARGET_MINION, v6.id()));
        assertThat(btm6.attachedToId()).contains(v6.id());

        // 7. Bureaucratic Overload (100269): puts in play
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView bo7 = t7.spawnHandCard(t7.alice(), "100269");
        t7.enterMasterPhase(t7.alice(), 1);
        t7.playCardAction(t7.alice(), bo7, 0, t7.alice());
        assertThat(bo7.region()).isEqualTo(Region.IN_PLAY);

        // 8. Chanjelin Ward (100326): Kiasyd attaches to vampire
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView k8 = t8.spawnVampire(t8.alice(), VAMP_KIASYD, 5);
        CardView cw8 = t8.spawnHandCard(t8.alice(), "100326");
        t8.enterMasterPhase(t8.alice(), 1);
        t8.playCardAction(t8.alice(), cw8, 0, t8.alice(), Arg.of(Attributes.TARGET_MINION, k8.id()));
        assertThat(cw8.attachedToId()).contains(k8.id());

        // 9. Cultivated Blood Shortage (100480): puts in play
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView cbs9 = t9.spawnHandCard(t9.alice(), "100480");
        t9.enterMasterPhase(t9.alice(), 1);
        t9.playCardAction(t9.alice(), cbs9, 0, t9.alice());
        assertThat(cbs9.region()).isEqualTo(Region.IN_PLAY);

        // 10. Danse Macabre (100491): discards on play and marks controlled Sabbat vampire for turn
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView sab10 = t10.spawnVampire(t10.alice(), VAMP_KIASYD, 5);
        CardView dm10 = t10.spawnHandCard(t10.alice(), "100491");
        t10.enterMasterPhase(t10.alice(), 1);
        t10.playCardAction(t10.alice(), dm10, 0, t10.alice(), Arg.of(Attributes.TARGET_MINION, sab10.id()));
        assertThat(dm10.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(sab10.optionalBoolean(Attributes.DANSE_MACABRE_UNLOCK, false)).isTrue();

        // 11. Demonstration (100522): Ventrue antitribu puts in play
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        t11.spawnVampire(t11.alice(), VAMP_VENTRUE_ANTI, 4);
        CardView dem11 = t11.spawnHandCard(t11.alice(), "100522");
        t11.enterMasterPhase(t11.alice(), 1);
        t11.playCardAction(t11.alice(), dem11, 0, t11.alice());
        assertThat(dem11.region()).isEqualTo(Region.IN_PLAY);

        // 12. Dominion (100574): attaches to Black Hand vampire
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView bh12 = t12.spawnVampire(t12.alice(), VAMP_BH, 5);
        CardView dom12 = t12.spawnHandCard(t12.alice(), "100574");
        t12.enterMasterPhase(t12.alice(), 1);
        t12.playCardAction(t12.alice(), dom12, 0, t12.alice(), Arg.of(Attributes.TARGET_MINION, bh12.id()));
        assertThat(dom12.attachedToId()).contains(bh12.id());

        // 13. Ebony Fox Hunt (100606): OOT cancels blood hunt on Black Hand vampire
        CardTestHarness t13 = CardTestHarness.twoPlayer();
        CardView bh13 = t13.spawnVampire(t13.alice(), VAMP_BH, 5);
        CardView efh13 = t13.spawnHandCard(t13.alice(), "100606");
        t13.enterMinionPhase(t13.alice());
        t13.alice().set(Attributes.MASTER_ACTIONS, 1);
        StandardGameActions.startBloodHuntReferendum(t13.game(), bh13, t13.alice().id());
        t13.playCardAction(t13.alice(), efh13, 0, t13.alice());
        assertThat(t13.game().view().currentReferendum()).isEmpty();

        // 14. Elysium: Sforzesco Castle (100630): puts unique location in play
        CardTestHarness t14 = CardTestHarness.twoPlayer();
        CardView esc14 = t14.spawnHandCard(t14.alice(), "100630");
        t14.enterMasterPhase(t14.alice(), 1);
        t14.playCardAction(t14.alice(), esc14, 0, t14.alice());
        assertThat(esc14.region()).isEqualTo(Region.IN_PLAY);

        // 15. Ephor (100654): attaches to Ventrue cap >= 8 for +1 intercept & +1 vote
        CardTestHarness t15 = CardTestHarness.twoPlayer();
        CardView ven15 = t15.spawnVampire(t15.alice(), VAMP_VENTRUE_8, 6);
        int baseVotes15 = ven15.integerValue(Attributes.VOTES, 0).value();
        CardView eph15 = t15.spawnHandCard(t15.alice(), "100654");
        t15.enterMasterPhase(t15.alice(), 1);
        t15.playCardAction(t15.alice(), eph15, 0, t15.alice(), Arg.of(Attributes.TARGET_MINION, ven15.id()));
        assertThat(ven15.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        assertThat(ven15.integerValue(Attributes.VOTES, 0).value()).isEqualTo(baseVotes15 + 1);

        // 16. Fortschritt Library (100775): searches library for Event card to hand
        CardTestHarness t16 = CardTestHarness.twoPlayer();
        for (int i = 0; i < 6; i++) {
            t16.spawnHandCard(t16.alice(), EQUIP_MAGNUM);
        }
        CardView ev16 = t16.spawnLibraryCard(t16.alice(), EVENT_ARMY);
        CardView fl16 = t16.spawnHandCard(t16.alice(), "100775");
        t16.enterMasterPhase(t16.alice(), 1);
        t16.playCardAction(t16.alice(), fl16, 0, t16.alice(), Arg.of(Attributes.TARGET_CARD, ev16.id()));
        assertThat(ev16.region()).isEqualTo(Region.HAND);
    }

    @Test
    void part2All26MasterCards() {
        // 17. Gangrel Conspiracy (100805): OOT cancels a passed blood hunt on a Gangrel antitribu ([LSJ 20081203-2])
        CardTestHarness t17 = CardTestHarness.twoPlayer();
        CardView ga17 = t17.spawnVampire(t17.alice(), VAMP_GANGREL_ANTI, 5);
        CardView gc17 = t17.spawnHandCard(t17.alice(), "100805");
        t17.enterMinionPhase(t17.alice());
        t17.alice().set(Attributes.MASTER_ACTIONS, 1);
        ReferendumView bhRef17 = StandardGameActions.startBloodHuntReferendum(t17.game(), ga17, t17.alice().id());
        bhRef17.set(Attributes.BLOOD_HUNT_BURN_PENDING, true);
        t17.playCardAction(t17.alice(), gc17, 0, t17.alice());
        assertThat(t17.game().view().currentReferendum()).isEmpty();
        assertThat(ga17.region()).isEqualTo(Region.READY);

        // 18. Giovanni Discrimination (100830): puts in play
        CardTestHarness t18 = CardTestHarness.twoPlayer();
        CardView gd18 = t18.spawnHandCard(t18.alice(), "100830");
        t18.enterMasterPhase(t18.alice(), 1);
        t18.playCardAction(t18.alice(), gd18, 0, t18.alice());
        assertThat(gd18.region()).isEqualTo(Region.IN_PLAY);

        // 19. Haven Affinity (100895): attaches to Tzimisce
        CardTestHarness t19 = CardTestHarness.twoPlayer();
        CardView tz19 = t19.spawnVampire(t19.alice(), VAMP_TZIMISCE, 5);
        CardView ha19 = t19.spawnHandCard(t19.alice(), "100895");
        t19.enterMasterPhase(t19.alice(), 1);
        t19.playCardAction(t19.alice(), ha19, 0, t19.alice(), Arg.of(Attributes.TARGET_MINION, tz19.id()));
        assertThat(ha19.attachedToId()).contains(tz19.id());

        // 20. Hospital Food (100938): Anarch puts location in play
        CardTestHarness t20 = CardTestHarness.twoPlayer();
        t20.spawnVampire(t20.alice(), VAMP_BRUJAH, 5);
        CardView hf20 = t20.spawnHandCard(t20.alice(), "100938");
        t20.enterMasterPhase(t20.alice(), 1);
        t20.playCardAction(t20.alice(), hf20, 0, t20.alice());
        assertThat(hf20.region()).isEqualTo(Region.IN_PLAY);

        // 21. House of Sorrow (100942): puts location in play
        CardTestHarness t21 = CardTestHarness.twoPlayer();
        CardView hos21 = t21.spawnHandCard(t21.alice(), "100942");
        t21.enterMasterPhase(t21.alice(), 1);
        t21.playCardAction(t21.alice(), hos21, 0, t21.alice());
        assertThat(hos21.region()).isEqualTo(Region.IN_PLAY);

        // 22. Humanitas (100943): attaches to ready vampire
        CardTestHarness t22 = CardTestHarness.twoPlayer();
        CardView v22 = t22.spawnVampire(t22.alice(), VAMP_MALK, 4);
        CardView hum22 = t22.spawnHandCard(t22.alice(), "100943");
        t22.enterMasterPhase(t22.alice(), 1);
        t22.playCardAction(t22.alice(), hum22, 0, t22.alice(), Arg.of(Attributes.TARGET_MINION, v22.id()));
        assertThat(hum22.attachedToId()).contains(v22.id());

        // 23. Illegal Search and Seizure (100951): burns heavy weapon & deals 1 unpreventable dmg
        CardTestHarness t23 = CardTestHarness.twoPlayer();
        CardView b23 = t23.spawnVampire(t23.bob(), VAMP_MALK, 4);
        CardView rifle23 = t23.attachInPlayCard(t23.bob(), b23, EQUIP_ASSAULT);
        CardView iss23 = t23.spawnHandCard(t23.alice(), "100951");
        t23.enterMasterPhase(t23.alice(), 1);
        t23.playCardAction(t23.alice(), iss23, 0, t23.alice(), Arg.of(Attributes.TARGET_CARD, rifle23.id()));
        assertThat(rifle23.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(b23.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 24. Inbase Discotek, Frankfurt (100968): puts location in play
        CardTestHarness t24 = CardTestHarness.twoPlayer();
        CardView idf24 = t24.spawnHandCard(t24.alice(), "100968");
        t24.enterMasterPhase(t24.alice(), 1);
        t24.playCardAction(t24.alice(), idf24, 0, t24.alice());
        assertThat(idf24.region()).isEqualTo(Region.IN_PLAY);

        // 25. Infamous Insurgent (100975): attaches to Red List Anarch for +2 votes
        CardTestHarness t25 = CardTestHarness.twoPlayer();
        CardView an25 = t25.spawnVampire(t25.alice(), VAMP_BRUJAH, 5);
        an25.set(Card.RED_LIST, true);
        int baseVotes25 = an25.integerValue(Attributes.VOTES, 0).value();
        CardView ii25 = t25.spawnHandCard(t25.alice(), "100975");
        t25.enterMasterPhase(t25.alice(), 1);
        t25.playCardAction(t25.alice(), ii25, 0, t25.alice(), Arg.of(Attributes.TARGET_MINION, an25.id()));
        assertThat(an25.integerValue(Attributes.VOTES, 0).value()).isEqualTo(baseVotes25 + 2);

        // 26. Island of Yiaros (101013): Ventrue puts location in play
        CardTestHarness t26 = CardTestHarness.twoPlayer();
        t26.spawnVampire(t26.alice(), VAMP_VENTRUE_8, 6);
        CardView ioy26 = t26.spawnHandCard(t26.alice(), "101013");
        t26.enterMasterPhase(t26.alice(), 1);
        t26.playCardAction(t26.alice(), ioy26, 0, t26.alice());
        assertThat(ioy26.region()).isEqualTo(Region.IN_PLAY);

        // 27. Legacy of Caine (101086): attaches to other player's cap > 6 vamp & prohibits standard HUNT via ActionModifier
        CardTestHarness t27 = CardTestHarness.twoPlayer();
        CardView v27 = t27.spawnVampire(t27.bob(), VAMP_VENTRUE_8, 6);
        CardView loc27 = t27.spawnHandCard(t27.alice(), "101086");
        t27.enterMasterPhase(t27.alice(), 1);
        t27.playCardAction(t27.alice(), loc27, 0, t27.alice(), Arg.of(Attributes.TARGET_MINION, v27.id()));
        assertThat(loc27.attachedToId()).contains(v27.id());
        t27.enterMinionPhase(t27.bob());
        assertThat(v27.usableGameActions().stream().anyMatch(d -> StandardGameActions.HUNT.equals(d.id()))).isFalse();

        // 28. Legendary Vampire (101091): attaches to cap >= 7 vamp who entered ready during last influence phase
        CardTestHarness t28 = CardTestHarness.twoPlayer();
        t28.game().view().set(Attributes.ROUND, 2);
        CardView v28 = t28.spawnVampire(t28.alice(), VAMP_VENTRUE_8, 6);
        v28.set(Attributes.INFLUENCE_READY_TURN, 1);
        v28.set(Attributes.INFLUENCE_READY_PLAYER, t28.alice().id());
        int baseBleed28 = v28.integerValue(Attributes.BLEED_AMOUNT, 1).value();
        int baseVotes28 = v28.integerValue(Attributes.VOTES, 0).value();
        CardView lv28 = t28.spawnHandCard(t28.alice(), "101091");
        t28.enterMasterPhase(t28.alice(), 1);
        t28.playCardAction(t28.alice(), lv28, 0, t28.alice(), Arg.of(Attributes.TARGET_MINION, v28.id()));
        assertThat(v28.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(baseBleed28 + 2);
        assertThat(v28.integerValue(Attributes.VOTES, 0).value()).isEqualTo(baseVotes28 + 2);

        // 29. Malkavian Dementia (101150): takes control of other Methuselah's Malkavian
        CardTestHarness t29 = CardTestHarness.twoPlayer();
        CardView m29 = t29.spawnVampire(t29.bob(), VAMP_MALK, 4);
        CardView md29 = t29.spawnHandCard(t29.alice(), "101150");
        t29.enterMasterPhase(t29.alice(), 1);
        t29.playCardAction(t29.alice(), md29, 0, t29.alice(), Arg.of(Attributes.TARGET_MINION, m29.id()));
        assertThat(m29.controllerId()).isEqualTo(t29.alice().id());

        // 30. Malkavian Derangement: Paranoia (101152): attaches to Malk anti & prohibits actions
        CardTestHarness t30 = CardTestHarness.twoPlayer();
        CardView ma30 = t30.spawnVampire(t30.bob(), VAMP_MALK_ANTI, 5);
        CardView mdp30 = t30.spawnHandCard(t30.alice(), "101152");
        t30.enterMasterPhase(t30.alice(), 1);
        t30.playCardAction(t30.alice(), mdp30, 0, t30.alice(), Arg.of(Attributes.TARGET_MINION, ma30.id()));
        assertThat(mdp30.attachedToId()).contains(ma30.id());
        t30.enterMinionPhase(t30.bob());
        assertThat(ma30.usableGameActions().stream().anyMatch(d -> StandardGameActions.BLEED.equals(d.id()))).isFalse();

        // 31. Mistrust (101228): moves ready scarce vampire to uncontrolled
        CardTestHarness t31 = CardTestHarness.twoPlayer();
        CardView sc31 = t31.spawnVampire(t31.bob(), VAMP_SCARCE, 4);
        CardView mis31 = t31.spawnHandCard(t31.alice(), "101228");
        t31.enterMasterPhase(t31.alice(), 1);
        t31.playCardAction(t31.alice(), mis31, 0, t31.alice(), Arg.of(Attributes.TARGET_MINION, sc31.id()));
        assertThat(sc31.region()).isEqualTo(Region.UNCONTROLLED);

        // 32. New in Town (101278): attaches to cap < 8 vamp who became ready since last turn for -1 stealth
        CardTestHarness t32 = CardTestHarness.twoPlayer();
        t32.game().view().set(Attributes.ROUND, 2);
        CardView v32 = t32.spawnVampire(t32.bob(), VAMP_MALK, 4);
        v32.set(Attributes.INFLUENCE_READY_TURN, 1);
        v32.set(Attributes.INFLUENCE_READY_PLAYER, t32.bob().id());
        CardView nit32 = t32.spawnHandCard(t32.alice(), "101278");
        t32.enterMasterPhase(t32.alice(), 1);
        t32.playCardAction(t32.alice(), nit32, 0, t32.alice(), Arg.of(Attributes.TARGET_MINION, v32.id()));
        assertThat(v32.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);

        // 33. Oath of Loyalty (101308): attaches to other player's Banu Haqim
        CardTestHarness t33 = CardTestHarness.twoPlayer();
        CardView bh33 = t33.spawnVampire(t33.bob(), VAMP_BANU, 5);
        CardView ool33 = t33.spawnHandCard(t33.alice(), "101308");
        t33.enterMasterPhase(t33.alice(), 1);
        t33.playCardAction(t33.alice(), ool33, 0, t33.alice(), Arg.of(Attributes.TARGET_MINION, bh33.id()));
        assertThat(ool33.attachedToId()).contains(bh33.id());

        // 34. Pentex Loves You! (101383): puts location in play
        CardTestHarness t34 = CardTestHarness.twoPlayer();
        CardView ply34 = t34.spawnHandCard(t34.alice(), "101383");
        t34.enterMasterPhase(t34.alice(), 1);
        t34.playCardAction(t34.alice(), ply34, 0, t34.alice());
        assertThat(ply34.region()).isEqualTo(Region.IN_PLAY);

        // 35. Personal Involvement (101394): prey burns 3 pool when prey has more pool
        CardTestHarness t35 = CardTestHarness.twoPlayer();
        t35.bob().set(Attributes.POOL, 25);
        CardView pi35 = t35.spawnHandCard(t35.alice(), "101394");
        t35.enterMasterPhase(t35.alice(), 1);
        t35.playCardAction(t35.alice(), pi35, 0, t35.alice());
        assertThat(t35.bob().pool()).isEqualTo(22);

        // 36. Powerbase: Savannah (101442): puts location in play
        CardTestHarness t36 = CardTestHarness.twoPlayer();
        CardView pbs36 = t36.spawnHandCard(t36.alice(), "101442");
        t36.enterMasterPhase(t36.alice(), 1);
        t36.playCardAction(t36.alice(), pbs36, 0, t36.alice());
        assertThat(pbs36.region()).isEqualTo(Region.IN_PLAY);

        // 37. Protected Resources (101500): puts in play
        CardTestHarness t37 = CardTestHarness.twoPlayer();
        CardView pr37 = t37.spawnHandCard(t37.alice(), "101500");
        t37.enterMasterPhase(t37.alice(), 1);
        t37.playCardAction(t37.alice(), pr37, 0, t37.alice());
        assertThat(pr37.region()).isEqualTo(Region.IN_PLAY);

        // 38. Ravager (101548): Kiasyd attaches to Kiasyd
        CardTestHarness t38 = CardTestHarness.twoPlayer();
        CardView k38 = t38.spawnVampire(t38.alice(), VAMP_KIASYD, 5);
        CardView rav38 = t38.spawnHandCard(t38.alice(), "101548");
        t38.enterMasterPhase(t38.alice(), 1);
        t38.playCardAction(t38.alice(), rav38, 0, t38.alice(), Arg.of(Attributes.TARGET_MINION, k38.id()));
        assertThat(rav38.attachedToId()).contains(k38.id());

        // 39. Recruitment (101569): moves crypt vampire to uncontrolled
        CardTestHarness t39 = CardTestHarness.twoPlayer();
        CardView crypt39 = t39.spawnCryptCard(t39.alice(), VAMP_YOUNG);
        CardView rec39 = t39.spawnHandCard(t39.alice(), "101569");
        t39.enterMasterPhase(t39.alice(), 1);
        t39.playCardAction(t39.alice(), rec39, 0, t39.alice(), Arg.of(Attributes.TARGET_CARD, crypt39.id()));
        assertThat(crypt39.region()).isEqualTo(Region.UNCONTROLLED);

        // 40. Regenerative Blood (101586): Samedi attaches to Samedi
        CardTestHarness t40 = CardTestHarness.twoPlayer();
        CardView sam40 = t40.spawnVampire(t40.alice(), VAMP_SAMEDI, 5);
        CardView rb40 = t40.spawnHandCard(t40.alice(), "101586");
        t40.enterMasterPhase(t40.alice(), 1);
        t40.playCardAction(t40.alice(), rb40, 0, t40.alice(), Arg.of(Attributes.TARGET_MINION, sam40.id()));
        assertThat(rb40.attachedToId()).contains(sam40.id());

        // 41. Remover (101601): attaches to Black Hand vampire
        CardTestHarness t41 = CardTestHarness.twoPlayer();
        CardView bh41 = t41.spawnVampire(t41.alice(), VAMP_BH, 5);
        CardView rem41 = t41.spawnHandCard(t41.alice(), "101601");
        t41.enterMasterPhase(t41.alice(), 1);
        t41.playCardAction(t41.alice(), rem41, 0, t41.alice(), Arg.of(Attributes.TARGET_MINION, bh41.id()));
        assertThat(rem41.attachedToId()).contains(bh41.id());

        // 42. Secret Passage (101710): attaches to ready minion
        CardTestHarness t42 = CardTestHarness.twoPlayer();
        CardView v42 = t42.spawnVampire(t42.alice(), VAMP_MALK, 4);
        CardView sp42 = t42.spawnHandCard(t42.alice(), "101710");
        t42.enterMasterPhase(t42.alice(), 1);
        t42.playCardAction(t42.alice(), sp42, 0, t42.alice(), Arg.of(Attributes.TARGET_MINION, v42.id()));
        assertThat(sp42.attachedToId()).contains(v42.id());
    }

    @Test
    void part3All10MasterCards() {
        // 43. The Art of Love (100096): Toreador antitribu takes control of opponent's ally
        CardTestHarness t43 = CardTestHarness.twoPlayer();
        t43.spawnVampire(t43.alice(), VAMP_TOR_ANTI, 2);
        CardView ally43 = t43.spawnAlly(t43.bob(), ALLY_BRIGITTE, 2);
        CardView aol43 = t43.spawnHandCard(t43.alice(), "100096");
        t43.enterMasterPhase(t43.alice(), 1);
        t43.playCardAction(t43.alice(), aol43, 0, t43.alice(), Arg.of(Attributes.TARGET_MINION, ally43.id()));
        assertThat(ally43.controllerId()).isEqualTo(t43.alice().id());

        // 44. The Crocodile Temple (100449): Ministry puts location in play
        CardTestHarness t44 = CardTestHarness.twoPlayer();
        t44.spawnVampire(t44.alice(), VAMP_MINISTRY, 5);
        CardView ct44 = t44.spawnHandCard(t44.alice(), "100449");
        t44.enterMasterPhase(t44.alice(), 1);
        t44.playCardAction(t44.alice(), ct44, 0, t44.alice());
        assertThat(ct44.region()).isEqualTo(Region.IN_PLAY);

        // 45. The Damned (100490): attaches to cap < 5 vampire
        CardTestHarness t45 = CardTestHarness.twoPlayer();
        CardView v45 = t45.spawnVampire(t45.bob(), VAMP_MALK, 4);
        CardView td45 = t45.spawnHandCard(t45.alice(), "100490");
        t45.enterMasterPhase(t45.alice(), 1);
        t45.playCardAction(t45.alice(), td45, 0, t45.alice(), Arg.of(Attributes.TARGET_MINION, v45.id()));
        assertThat(td45.attachedToId()).contains(v45.id());

        // 46. The Hunt Club (100946): attaches to ready vampire
        CardTestHarness t46 = CardTestHarness.twoPlayer();
        CardView v46 = t46.spawnVampire(t46.alice(), VAMP_MALK, 4);
        CardView hc46 = t46.spawnHandCard(t46.alice(), "100946");
        t46.enterMasterPhase(t46.alice(), 1);
        t46.playCardAction(t46.alice(), hc46, 0, t46.alice(), Arg.of(Attributes.TARGET_MINION, v46.id()));
        assertThat(hc46.attachedToId()).contains(v46.id());

        // 47. The Secret Library of Alexandria (101708): Nosferatu puts location in play
        CardTestHarness t47 = CardTestHarness.twoPlayer();
        t47.spawnVampire(t47.alice(), VAMP_NOS, 5);
        CardView sla47 = t47.spawnHandCard(t47.alice(), "101708");
        t47.enterMasterPhase(t47.alice(), 1);
        t47.playCardAction(t47.alice(), sla47, 0, t47.alice());
        assertThat(sla47.region()).isEqualTo(Region.IN_PLAY);

        // 48. Tajdid (101927): Banu Haqim lifts Blood Curse
        CardTestHarness t48 = CardTestHarness.twoPlayer();
        CardView banu48 = t48.spawnVampire(t48.alice(), VAMP_BANU, 5);
        banu48.set(Card.BLOOD_CURSED, true);
        CardView taj48 = t48.spawnHandCard(t48.alice(), "101927");
        t48.enterMasterPhase(t48.alice(), 1);
        t48.playCardAction(t48.alice(), taj48, 0, t48.alice());
        assertThat(banu48.booleanValue(Card.BLOOD_CURSED, false).value()).isFalse();

        // 49. Thicker than Blood (101969): moves same-circle unique Blood Brother from uncontrolled to ready
        CardTestHarness t49 = CardTestHarness.twoPlayer();
        CardView chicago1 = t49.spawnVampire(t49.alice(), "200170", 5); // Bobby Lemon (Chicago circle)
        CardView chicago2 = t49.spawnUncontrolled(t49.alice(), "200697", 2); // Jerry (Chicago circle)
        CardView ttb49 = t49.spawnHandCard(t49.alice(), "101969");
        t49.enterMasterPhase(t49.alice(), 1);
        t49.playCardAction(t49.alice(), ttb49, 0, t49.alice(),
                Arg.of(Attributes.TARGET_MINION, chicago1.id()),
                Arg.of(Attributes.TARGET_CARD, chicago2.id()));
        assertThat(chicago2.region()).isEqualTo(Region.READY);

        // 50. Trophy: Diablerie (102029): plays unattached, then moves onto Red List killer & grants CANNOT_CALL_BLOOD_HUNT
        CardTestHarness t50 = CardTestHarness.twoPlayer();
        CardView v50 = t50.spawnVampire(t50.alice(), VAMP_MALK, 4);
        CardView rl50 = t50.spawnVampire(t50.bob(), VAMP_MALK, 4);
        rl50.set(Card.RED_LIST, true);
        CardView td50 = t50.spawnHandCard(t50.alice(), "102029");
        t50.enterMasterPhase(t50.alice(), 1);
        t50.playCardAction(t50.alice(), td50, 0, t50.alice());
        assertThat(td50.region()).isEqualTo(Region.IN_PLAY);
        StandardGameActions.openRedListTrophySearchIfApplicable(t50.game(), v50, rl50);
        t50.provideArg(t50.alice(), Attributes.TARGET_CARD, td50.id());
        assertThat(v50.booleanValue(Attributes.CANNOT_CALL_BLOOD_HUNT, false).value()).isTrue();

        // 51. Trophy: Wealth (102039): plays unattached, then moves onto Red List killer with 5 counters
        CardTestHarness t51 = CardTestHarness.twoPlayer();
        CardView v51 = t51.spawnVampire(t51.alice(), VAMP_MALK, 4);
        CardView rl51 = t51.spawnVampire(t51.bob(), VAMP_MALK, 4);
        rl51.set(Card.RED_LIST, true);
        CardView tw51 = t51.spawnHandCard(t51.alice(), "102039");
        t51.enterMasterPhase(t51.alice(), 1);
        t51.playCardAction(t51.alice(), tw51, 0, t51.alice());
        StandardGameActions.openRedListTrophySearchIfApplicable(t51.game(), v51, rl51);
        t51.provideArg(t51.alice(), Attributes.TARGET_CARD, tw51.id());
        assertThat(tw51.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(5);

        // 52. Vox Domini (102132): OOT fails active referendum
        CardTestHarness t52 = CardTestHarness.twoPlayer();
        CardView caller52 = t52.spawnVampire(t52.alice(), VAMP_JUSTICAR, 6);
        CardView pol52 = t52.spawnHandCard(t52.alice(), POL_AU);
        CardView vd52 = t52.spawnHandCard(t52.bob(), "102132");
        t52.enterMinionPhase(t52.alice());
        t52.playAction(t52.alice(), POL_AU, caller52, pol52);
        t52.resolveCurrentActionUnblocked();
        ReferendumView ref52 = t52.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref52).isNotNull();
        t52.bob().set(Attributes.MASTER_ACTIONS, 1);
        t52.passReferendumImpulse(t52.alice());
        t52.playCardAction(t52.bob(), vd52, 0, t52.bob());
        assertThat(t52.game().view().currentReferendum().flatMap(ReferendumView::outcome))
                .contains(ReferendumOutcome.FAILED);
    }
}
