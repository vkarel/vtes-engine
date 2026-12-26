package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 56 Wave 22 Political Action cards implemented in
 * {@code net.vekn.vtes.cards.library.political}.
 */
class PoliticalWave22Test {

    // Verified test vampires & cards
    private static final String VAMP_JUSTICAR = "200060";         // Alonso Petrodon (cap 10, Nosferatu, Justicar)
    private static final String VAMP_INNER_CIRCLE = "200011";     // Adana de Sforza (cap 11, Brujah, Inner Circle)
    private static final String VAMP_PRINCE = "201529";           // Alexa Draper (cap 8, Ventrue, Prince)
    private static final String VAMP_ARCHBISHOP = "200017";       // Aeron (cap 9, Nosferatu antitribu, Archbishop)
    private static final String VAMP_BARON = "201664";            // Adrino Manauara (cap 8, Tzimisce, Anarch, Baron)
    private static final String VAMP_CARDINAL = "201733";         // Aaradhya (cap 10, Ventrue, Sabbat, Cardinal)
    private static final String VAMP_CAM_8 = "201623";            // Abraham DuSable (cap 8, Tremere, Camarilla)
    private static final String VAMP_MINISTRY = "200001";         // Aabbt Kindred (cap 4, Ministry)
    private static final String VAMP_BANU_HAQIM = "200004";       // Abd al-Rashid (cap 5, Banu Haqim)
    private static final String VAMP_LAIBON = "200008";           // Abiku (cap 6, Osebo, Laibon)
    private static final String VAMP_LOW_SABBAT = "200003";       // Aaron Duggan (cap 2, Lasombra, Sabbat)
    private static final String VAMP_BH_8 = "200038";             // Al-Muntathir (cap 8, Sabbat, Black Hand)
    private static final String VAMP_GIOVANNI = "200913";         // Marciana Giovanni (cap 2, Giovanni)
    private static final String VAMP_RAVNOS = "201246";           // Sasha Miklos (cap 2, Ravnos)
    private static final String VAMP_BRUJAH_ANTI = "200483";      // Frederick the Weak (cap 2, Brujah antitribu)
    private static final String VAMP_NOSFERATU = "200346";        // Dimple (cap 2, Nosferatu, Camarilla)
    private static final String VAMP_VENTRUE_2 = "201210";        // Rufina Soledad (cap 2, Ventrue, Camarilla)
    private static final String VAMP_TREMERE_THA = "200024";      // Ahrimane/Tremere — we use Abraham DuSable (tha)

    private static final String ALLY_ROYALS = "102217";           // 47th Street Royals
    private static final String EQUIP_JACKET = "101081";          // Leather Jacket
    private static final String EQUIP_MAGNUM = "100001";          // .44 Magnum (weapon)
    private static final String LOC_HAVEN = "100951";             // Hunting Ground / Location — verified below
    private static final String MASTER_BLOOD_DOLL = "100201";     // Blood Doll

    private static final List<String> ALL_56_IDS = List.of(
            // Group A (14)
            "100038", "100060", "100064", "100116", "100158", "100210", "100255",
            "100284", "100285", "100481", "100525", "100569", "100583", "100605",
            // Group B (14)
            "100737", "100790", "100829", "100922", "100923", "100928", "100960",
            "102383", "101003", "101004", "101022", "101052", "101053", "101069",
            // Group C (16)
            "101087", "101099", "101184", "101208", "101266", "101339", "101380",
            "101393", "101414", "101473", "101514", "101551", "101590", "101591",
            "101629", "101630", "101663",
            // Group D (11)
            "101666", "101667", "101668", "101723", "101815", "101915", "100623",
            "101192", "102022", "102042", "102200");

    @Test
    void all56Wave22PoliticalActionsAreRegisteredWithRealDefinitions() {
        assertThat(ALL_56_IDS).hasSize(56);
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_56_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 22 political card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Political card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    @Test
    void groupAAtoEPoliticalActions() {
        // 1. Alastor (100038): attaches to Camarilla vampire & equips optional equipment from library
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_JUSTICAR, 6);
        CardView host1 = t1.spawnVampire(t1.alice(), VAMP_CAM_8, 6);
        t1.alice().set(Attributes.HAND_SIZE, 0);
        CardView eq1 = t1.spawnLibraryCard(t1.alice(), EQUIP_JACKET);
        CardView c1 = t1.spawnHandCard(t1.alice(), "100038");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100038", a1, c1);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, host1);
        t1.advanceReferendumTo(ReferendumState.POLLING);
        t1.castVotes(t1.alice(), a1, VoteSide.FOR, 3);
        t1.passReferendumImpulse(t1.alice());
        t1.passReferendumImpulse(t1.bob());
        t1.provideArg(t1.alice(), Attributes.TARGET_CARD, eq1);
        t1.passCancelWindow();
        assertThat(c1.attachedToId()).contains(host1.id());
        assertThat(eq1.attachedToId()).contains(host1.id());

        // 2. Anathema (100060): attaches to ready vampire
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_PRINCE, 6);
        CardView v2 = t2.spawnVampire(t2.bob(), VAMP_CAM_8, 5);
        CardView c2 = t2.spawnHandCard(t2.alice(), "100060");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100060", a2, c2);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_MINION, v2);
        t2.resolveReferendumFor(t2.alice(), a2);
        assertThat(c2.attachedToId()).contains(v2.id());

        // 3. Ancient Influence (100064): gains highest cap, burns 5 pool (max 1 per game)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_PRINCE, 6); // cap 8
        CardView c3 = t3.spawnHandCard(t3.alice(), "100064");
        int aliceP3 = t3.alice().pool();
        int bobP3 = t3.bob().pool();
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "100064", a3, c3);
        t3.resolveCurrentActionUnblocked();
        t3.resolveReferendumFor(t3.alice(), a3);
        assertThat(t3.alice().pool()).isEqualTo(aliceP3 + 8 - 5);
        assertThat(t3.bob().pool()).isEqualTo(bobP3 - 5);

        // 4. Auto-da-fé (100116): controller chooses to burn 8 - cap pool or burn vampire
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView a4 = t4.spawnVampire(t4.alice(), VAMP_CARDINAL, 6);
        CardView v4 = t4.spawnVampire(t4.bob(), VAMP_MINISTRY, 4); // cap 4
        CardView c4 = t4.spawnHandCard(t4.alice(), "100116");
        int bobP4 = t4.bob().pool();
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "100116", a4, c4);
        t4.resolveCurrentActionUnblocked();
        t4.provideArg(t4.alice(), Attributes.TARGET_MINION, v4);
        t4.advanceReferendumTo(ReferendumState.POLLING);
        t4.castVotes(t4.alice(), a4, VoteSide.FOR, 3);
        t4.passReferendumImpulse(t4.alice());
        t4.passReferendumImpulse(t4.bob());
        t4.provideArg(t4.bob(), Attributes.OPTION, "PAY");
        t4.passCancelWindow();
        assertThat(t4.bob().pool()).isEqualTo(bobP4 - 4);

        // 5. Beyond Reproach (100158): puts in play
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView a5 = t5.spawnVampire(t5.alice(), VAMP_PRINCE, 6);
        CardView c5 = t5.spawnHandCard(t5.alice(), "100158");
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "100158", a5, c5);
        t5.resolveCurrentActionUnblocked();
        t5.resolveReferendumFor(t5.alice(), a5);
        assertThat(c5.region()).isEqualTo(Region.IN_PLAY);

        // 6. Blood Siege (100210): strips Prince title, makes Sabbat vampire Archbishop
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView a6 = t6.spawnVampire(t6.alice(), VAMP_CARDINAL, 6);
        CardView sab6 = t6.spawnVampire(t6.alice(), VAMP_LOW_SABBAT, 2);
        CardView prince6 = t6.spawnVampire(t6.bob(), VAMP_PRINCE, 6);
        CardView c6 = t6.spawnHandCard(t6.alice(), "100210");
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "100210", a6, c6);
        t6.resolveCurrentActionUnblocked();
        t6.provideArg(t6.alice(), Attributes.TARGET_MINION, sab6);
        t6.provideArg(t6.alice(), Attributes.TARGET_MINION_2, prince6);
        t6.resolveReferendumFor(t6.alice(), a6);
        assertThat(prince6.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        assertThat(sab6.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);

        // 7. Brinksmanship (100255): puts in play (1 pool)
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView a7 = t7.spawnVampire(t7.alice(), VAMP_PRINCE, 6);
        CardView c7 = t7.spawnHandCard(t7.alice(), "100255");
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "100255", a7, c7);
        t7.resolveCurrentActionUnblocked();
        t7.resolveReferendumFor(t7.alice(), a7);
        assertThat(c7.region()).isEqualTo(Region.IN_PLAY);

        // 8. Camarilla Exemplary (100284): marks Camarilla vampire BLOCK_ATTEMPT_BURN_BLOOD=1
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView a8 = t8.spawnVampire(t8.alice(), VAMP_PRINCE, 6);
        CardView c8 = t8.spawnHandCard(t8.alice(), "100284");
        t8.enterMinionPhase(t8.alice());
        t8.playAction(t8.alice(), "100284", a8, c8);
        t8.resolveCurrentActionUnblocked();
        t8.provideArg(t8.alice(), Attributes.TARGET_MINION, a8);
        t8.resolveReferendumFor(t8.alice(), a8);
        assertThat(a8.optionalInteger(Attributes.BLOCK_ATTEMPT_BURN_BLOOD, 0)).isEqualTo(1);

        // 9. Camarilla Threat (100285): puts in play
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView a9 = t9.spawnVampire(t9.alice(), VAMP_PRINCE, 6);
        CardView c9 = t9.spawnHandCard(t9.alice(), "100285");
        t9.enterMinionPhase(t9.alice());
        t9.playAction(t9.alice(), "100285", a9, c9);
        t9.resolveCurrentActionUnblocked();
        t9.resolveReferendumFor(t9.alice(), a9);
        assertThat(c9.region()).isEqualTo(Region.IN_PLAY);

        // 10. Cunctator Motion (100481): ante rearrangement
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView a10 = t10.spawnVampire(t10.alice(), VAMP_PRINCE, 6);
        CardView c10 = t10.spawnHandCard(t10.alice(), "100481");
        t10.enterMinionPhase(t10.alice());
        t10.playAction(t10.alice(), "100481", a10, c10);
        t10.resolveCurrentActionUnblocked();
        t10.resolveReferendumFor(t10.alice(), a10);
        assertThat(t10.game().view().optionalString(Attributes.OPTION)).contains("anteRearranged");

        // 11. Deploy the Hand (100525): gives chosen Methuselah a target counter, unlock damages ready minion
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView a11 = t11.spawnVampire(t11.alice(), VAMP_CARDINAL, 6);
        CardView bv11 = t11.spawnVampire(t11.bob(), VAMP_CAM_8, 5);
        CardView c11 = t11.spawnHandCard(t11.alice(), "100525");
        t11.enterMinionPhase(t11.alice());
        t11.playAction(t11.alice(), "100525", a11, c11);
        t11.resolveCurrentActionUnblocked();
        t11.provideArg(t11.alice(), Attributes.TARGET_PLAYERS, t11.bob().id().toString());
        t11.resolveReferendumFor(t11.alice(), a11);
        assertThat(t11.bob().optionalBoolean("deployTheHandCounter", false)).isTrue();
        t11.advanceToNextUnlock(t11.bob());
        t11.playAction(t11.bob(), "100525:unlock_damage", t11.bob(), c11,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bv11));
        assertThat(bv11.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 12. Dogs of War (100569): puts in play & burns to cancel Blood Hunt on Brujah antitribu
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView ba12 = t12.spawnVampire(t12.alice(), VAMP_BRUJAH_ANTI, 2);
        CardView card12 = t12.spawnVampire(t12.alice(), VAMP_CARDINAL, 6);
        CardView c12 = t12.spawnHandCard(t12.alice(), "100569");
        t12.enterMinionPhase(t12.alice());
        t12.playAction(t12.alice(), "100569", ba12, c12);
        t12.resolveCurrentActionUnblocked();
        t12.resolveReferendumFor(t12.alice(), card12);
        assertThat(c12.region()).isEqualTo(Region.IN_PLAY);
        StandardGameActions.startBloodHuntReferendum(t12.game(), ba12, t12.alice().id());
        t12.playAction(t12.alice(), "100569:cancel_blood_hunt", t12.alice(), c12);
        assertThat(c12.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t12.game().view().currentReferendum()).isEmpty();
        assertThat(ba12.region()).isEqualTo(Region.READY);

        // 13. Dramatic Upheaval (100583): swaps seats in 3-player table
        CardTestHarness t13 = CardTestHarness.threePlayer();
        CardView a13 = t13.spawnVampire(t13.alice(), VAMP_PRINCE, 6);
        CardView c13 = t13.spawnHandCard(t13.alice(), "100583");
        t13.enterMinionPhase(t13.alice());
        t13.playAction(t13.alice(), "100583", a13, c13);
        t13.resolveCurrentActionUnblocked();
        t13.provideArg(t13.alice(), Attributes.TARGET_PLAYER, t13.bob());
        t13.resolveReferendumFor(t13.alice(), a13);
        assertThat(t13.alice().prey().id()).isEqualTo(t13.carol().id());

        // 14. Eat the Rich (100605): chosen Methuselah burns 1 pool (+3 if ready titled vampire)
        CardTestHarness t14 = CardTestHarness.twoPlayer();
        CardView a14 = t14.spawnVampire(t14.alice(), VAMP_BARON, 6);
        t14.spawnVampire(t14.bob(), VAMP_PRINCE, 6);
        CardView c14 = t14.spawnHandCard(t14.alice(), "100605");
        int bobP14 = t14.bob().pool();
        t14.enterMinionPhase(t14.alice());
        t14.playAction(t14.alice(), "100605", a14, c14);
        t14.resolveCurrentActionUnblocked();
        t14.provideArg(t14.alice(), Attributes.TARGET_PLAYERS, t14.bob().id().toString());
        t14.resolveReferendumFor(t14.alice(), a14);
        assertThat(t14.bob().pool()).isEqualTo(bobP14 - 4);
    }

    @Test
    void groupBFtoKPoliticalActions() {
        // 15. First Tradition: The Masquerade (100737): mandatory unlock action burns 2 pool or skips turn
        CardTestHarness t15 = CardTestHarness.twoPlayer();
        CardView a15 = t15.spawnVampire(t15.alice(), VAMP_PRINCE, 6);
        CardView c15 = t15.spawnHandCard(t15.alice(), "100737");
        t15.enterMinionPhase(t15.alice());
        t15.playAction(t15.alice(), "100737", a15, c15);
        t15.resolveCurrentActionUnblocked();
        t15.resolveReferendumFor(t15.alice(), a15);
        assertThat(c15.region()).isEqualTo(Region.IN_PLAY);
        int bobP15 = t15.bob().pool();
        t15.advanceToNextUnlock(t15.bob());
        t15.playAction(t15.bob(), "100737:unlock_burn", t15.bob(), c15);
        t15.provideArg(t15.bob(), Attributes.OPTION, "PAY");
        t15.passCancelWindow();
        assertThat(t15.bob().pool()).isEqualTo(bobP15 - 2);

        // 16. Free States Rant (100790): allocates ceil(cap/2) blood burn (max 3/vamp)
        CardTestHarness t16 = CardTestHarness.twoPlayer();
        CardView a16 = t16.spawnVampire(t16.alice(), VAMP_BARON, 6); // cap 8 -> 4 points
        CardView b16a = t16.spawnVampire(t16.bob(), VAMP_CAM_8, 6);
        CardView b16b = t16.spawnVampire(t16.bob(), VAMP_MINISTRY, 4);
        CardView c16 = t16.spawnHandCard(t16.alice(), "100790");
        t16.enterMinionPhase(t16.alice());
        t16.playAction(t16.alice(), "100790", a16, c16);
        t16.resolveCurrentActionUnblocked();
        t16.provideArg(t16.alice(), Attributes.ALLOCATIONS, b16a.id() + "=3," + b16b.id() + "=1");
        t16.resolveReferendumFor(t16.alice(), a16);
        assertThat(b16a.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(b16b.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // 17. Giovanni Acceptance (100829): Giovanni can choose to become Camarilla
        CardTestHarness t17 = CardTestHarness.twoPlayer();
        CardView a17 = t17.spawnVampire(t17.alice(), VAMP_PRINCE, 6);
        CardView gio17 = t17.spawnVampire(t17.bob(), VAMP_GIOVANNI, 2);
        CardView c17 = t17.spawnHandCard(t17.alice(), "100829");
        t17.enterMinionPhase(t17.alice());
        t17.playAction(t17.alice(), "100829", a17, c17);
        t17.resolveCurrentActionUnblocked();
        t17.advanceReferendumTo(ReferendumState.POLLING);
        t17.castVotes(t17.alice(), a17, VoteSide.FOR, 2);
        t17.passReferendumImpulse(t17.alice());
        t17.passReferendumImpulse(t17.bob());
        t17.provideArg(t17.bob(), Attributes.OPTION, "YES");
        t17.passCancelWindow();
        assertThat(gio17.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);

        // 18. Hiding in the Open (100922): attaches to acting Laibon (+1 bleed)
        CardTestHarness t18 = CardTestHarness.twoPlayer();
        CardView lai18 = t18.spawnVampire(t18.alice(), VAMP_LAIBON, 5);
        CardView v18 = t18.spawnVampire(t18.alice(), VAMP_PRINCE, 6);
        CardView c18 = t18.spawnHandCard(t18.alice(), "100922");
        t18.enterMinionPhase(t18.alice());
        t18.playAction(t18.alice(), "100922", lai18, c18);
        t18.resolveCurrentActionUnblocked();
        t18.resolveReferendumFor(t18.alice(), v18);
        assertThat(c18.attachedToId()).contains(lai18.id());

        // 19. Hierophant (100923): attaches to Ministry (+1 vote)
        CardTestHarness t19 = CardTestHarness.twoPlayer();
        CardView min19 = t19.spawnVampire(t19.alice(), VAMP_MINISTRY, 4);
        CardView v19 = t19.spawnVampire(t19.alice(), VAMP_PRINCE, 6);
        CardView c19 = t19.spawnHandCard(t19.alice(), "100923");
        t19.enterMinionPhase(t19.alice());
        t19.playAction(t19.alice(), "100923", min19, c19);
        t19.resolveCurrentActionUnblocked();
        t19.provideArg(t19.alice(), Attributes.TARGET_MINION, min19);
        t19.resolveReferendumFor(t19.alice(), v19);
        assertThat(c19.attachedToId()).contains(min19.id());

        // 20. High Stakes (100928): Ventrue antes top library card
        CardTestHarness t20 = CardTestHarness.twoPlayer();
        CardView a20 = t20.spawnVampire(t20.alice(), VAMP_PRINCE, 6);
        t20.bob().set(Attributes.HAND_SIZE, 0);
        CardView lib20 = t20.spawnLibraryCard(t20.bob(), MASTER_BLOOD_DOLL);
        CardView c20 = t20.spawnHandCard(t20.alice(), "100928");
        t20.enterMinionPhase(t20.alice());
        t20.playAction(t20.alice(), "100928", a20, c20);
        t20.resolveCurrentActionUnblocked();
        t20.resolveReferendumFor(t20.alice(), a20);
        assertThat(lib20.region()).isEqualTo(Region.REMOVED);

        // 21. Imperator (100960): attaches to Camarilla cap 8+ vampire (+3 votes)
        CardTestHarness t21 = CardTestHarness.twoPlayer();
        CardView a21 = t21.spawnVampire(t21.alice(), VAMP_PRINCE, 6);
        CardView cam21 = t21.spawnVampire(t21.alice(), VAMP_CAM_8, 6);
        CardView c21 = t21.spawnHandCard(t21.alice(), "100960");
        t21.enterMinionPhase(t21.alice());
        t21.playAction(t21.alice(), "100960", a21, c21);
        t21.resolveCurrentActionUnblocked();
        t21.provideArg(t21.alice(), Attributes.TARGET_MINION, cam21);
        t21.resolveReferendumFor(t21.alice(), a21);
        assertThat(c21.attachedToId()).contains(cam21.id());

        // 22. Information Exchange (102383): Nosferatu allocates 3 pool burn & chooses card to discard
        CardTestHarness t22 = CardTestHarness.twoPlayer();
        CardView nos22 = t22.spawnVampire(t22.alice(), VAMP_JUSTICAR, 6);
        CardView bobHand22 = t22.spawnHandCard(t22.bob(), MASTER_BLOOD_DOLL);
        CardView c22 = t22.spawnHandCard(t22.alice(), "102383");
        int bobP22 = t22.bob().pool();
        t22.enterMinionPhase(t22.alice());
        t22.playAction(t22.alice(), "102383", nos22, c22);
        t22.resolveCurrentActionUnblocked();
        t22.provideArg(t22.alice(), Attributes.ALLOCATIONS, t22.bob().id() + "=3");
        t22.provideArg(t22.alice(), Attributes.TARGET_PLAYER, t22.bob());
        t22.advanceReferendumTo(ReferendumState.POLLING);
        t22.castVotes(t22.alice(), nos22, VoteSide.FOR, 3);
        t22.passReferendumImpulse(t22.alice());
        t22.passReferendumImpulse(t22.bob());
        t22.provideArg(t22.alice(), Attributes.TARGET_CARD, bobHand22);
        t22.passCancelWindow();
        assertThat(t22.bob().pool()).isEqualTo(bobP22 - 3);
        assertThat(bobHand22.region()).isEqualTo(Region.ASH_HEAP);

        // 23. Investiture (101003): grants Priscus to Sabbat vampire
        CardTestHarness t23 = CardTestHarness.twoPlayer();
        CardView card23 = t23.spawnVampire(t23.alice(), VAMP_CARDINAL, 6);
        CardView sab23 = t23.spawnVampire(t23.alice(), VAMP_LOW_SABBAT, 2);
        CardView c23 = t23.spawnHandCard(t23.alice(), "101003");
        t23.enterMinionPhase(t23.alice());
        t23.playAction(t23.alice(), "101003", card23, c23);
        t23.resolveCurrentActionUnblocked();
        t23.provideArg(t23.alice(), Attributes.TARGET_MINION, sab23);
        t23.resolveReferendumFor(t23.alice(), card23);
        assertThat(sab23.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRISCUS);

        // 24. Invitation Accepted (101004): Ministry can choose to become Camarilla
        CardTestHarness t24 = CardTestHarness.twoPlayer();
        CardView a24 = t24.spawnVampire(t24.alice(), VAMP_PRINCE, 6);
        CardView min24 = t24.spawnVampire(t24.bob(), VAMP_MINISTRY, 4);
        CardView c24 = t24.spawnHandCard(t24.alice(), "101004");
        t24.enterMinionPhase(t24.alice());
        t24.playAction(t24.alice(), "101004", a24, c24);
        t24.resolveCurrentActionUnblocked();
        t24.advanceReferendumTo(ReferendumState.POLLING);
        t24.castVotes(t24.alice(), a24, VoteSide.FOR, 2);
        t24.passReferendumImpulse(t24.alice());
        t24.passReferendumImpulse(t24.bob());
        t24.provideArg(t24.bob(), Attributes.OPTION, "YES");
        t24.passCancelWindow();
        assertThat(min24.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);

        // 25. Jericho Founding (101022): non-Camarilla burns locations unless controller repays pool cost
        CardTestHarness t25 = CardTestHarness.twoPlayer();
        CardView a25 = t25.spawnVampire(t25.alice(), VAMP_CARDINAL, 6);
        CardView loc25 = t25.spawnInPlayCard(t25.bob(), "102149"); // Warsaw Station (location)
        CardView c25 = t25.spawnHandCard(t25.alice(), "101022");
        t25.enterMinionPhase(t25.alice());
        t25.playAction(t25.alice(), "101022", a25, c25);
        t25.resolveCurrentActionUnblocked();
        t25.advanceReferendumTo(ReferendumState.POLLING);
        t25.castVotes(t25.alice(), a25, VoteSide.FOR, 3);
        t25.passReferendumImpulse(t25.alice());
        t25.passReferendumImpulse(t25.bob());
        t25.provideArg(t25.bob(), Attributes.OPTION, "BURN");
        t25.passCancelWindow();
        assertThat(loc25.region()).isEqualTo(Region.ASH_HEAP);

        // 26. Kindred Restructure (101052): Prince swaps seating order in 3-player table
        CardTestHarness t26 = CardTestHarness.threePlayer();
        CardView a26 = t26.spawnVampire(t26.alice(), VAMP_PRINCE, 6);
        CardView c26 = t26.spawnHandCard(t26.alice(), "101052");
        t26.enterMinionPhase(t26.alice());
        t26.playAction(t26.alice(), "101052", a26, c26);
        t26.resolveCurrentActionUnblocked();
        t26.provideArg(t26.alice(), Attributes.TARGET_PLAYER, t26.carol());
        t26.resolveReferendumFor(t26.alice(), a26);
        assertThat(t26.alice().predator().id()).isEqualTo(t26.bob().id());

        // 27. Kindred Segregation (101053): burns allies unless controller repays pool cost
        CardTestHarness t27 = CardTestHarness.twoPlayer();
        CardView a27 = t27.spawnVampire(t27.alice(), VAMP_PRINCE, 6);
        CardView ally27 = t27.spawnAlly(t27.bob(), ALLY_ROYALS, 2);
        CardView c27 = t27.spawnHandCard(t27.alice(), "101053");
        t27.enterMinionPhase(t27.alice());
        t27.playAction(t27.alice(), "101053", a27, c27);
        t27.resolveCurrentActionUnblocked();
        t27.advanceReferendumTo(ReferendumState.POLLING);
        t27.castVotes(t27.alice(), a27, VoteSide.FOR, 2);
        t27.passReferendumImpulse(t27.alice());
        t27.passReferendumImpulse(t27.bob());
        t27.provideArg(t27.bob(), Attributes.OPTION, "BURN");
        t27.passCancelWindow();
        assertThat(ally27.region()).isEqualTo(Region.ASH_HEAP);

        // 28. Kuta (101069): Laibon attaches to younger vampire cap <= 6
        CardTestHarness t28 = CardTestHarness.twoPlayer();
        CardView lai28 = t28.spawnVampire(t28.alice(), VAMP_LAIBON, 5); // cap 6
        CardView v28 = t28.spawnVampire(t28.alice(), VAMP_PRINCE, 6);
        CardView young28 = t28.spawnVampire(t28.bob(), VAMP_MINISTRY, 4); // cap 4
        CardView c28 = t28.spawnHandCard(t28.alice(), "101069");
        t28.enterMinionPhase(t28.alice());
        t28.playAction(t28.alice(), "101069", lai28, c28);
        t28.resolveCurrentActionUnblocked();
        t28.provideArg(t28.alice(), Attributes.TARGET_MINION, young28);
        t28.resolveReferendumFor(t28.alice(), v28);
        assertThat(c28.attachedToId()).contains(young28.id());
    }

    @Test
    void groupCLtoRPoliticalActions() {
        // 29. Legacy of Pander (101087): Sabbat puts in play
        CardTestHarness t29 = CardTestHarness.twoPlayer();
        CardView a29 = t29.spawnVampire(t29.alice(), VAMP_CARDINAL, 6);
        CardView c29 = t29.spawnHandCard(t29.alice(), "101087");
        t29.enterMinionPhase(t29.alice());
        t29.playAction(t29.alice(), "101087", a29, c29);
        t29.resolveCurrentActionUnblocked();
        t29.resolveReferendumFor(t29.alice(), a29);
        assertThat(c29.region()).isEqualTo(Region.IN_PLAY);

        // 30. Lextalionis (101099): locks all minions of chosen Methuselah (who gained VP since last turn) & skips next unlock
        CardTestHarness t30 = CardTestHarness.twoPlayer();
        CardView a30 = t30.spawnVampire(t30.alice(), VAMP_PRINCE, 6);
        CardView bv30 = t30.spawnVampire(t30.bob(), VAMP_CAM_8, 6);
        t30.bob().set(Attributes.LAST_VP_GAINED_TURN, t30.game().view().turnNumber());
        CardView c30 = t30.spawnHandCard(t30.alice(), "101099");
        t30.enterMinionPhase(t30.alice());
        t30.playAction(t30.alice(), "101099", a30, c30);
        t30.resolveCurrentActionUnblocked();
        t30.provideArg(t30.alice(), Attributes.TARGET_PLAYER, t30.bob());
        t30.resolveReferendumFor(t30.alice(), a30);
        assertThat(bv30.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bv30.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // 31. Masquerade Enforcement (101184): Prince puts in play
        CardTestHarness t31 = CardTestHarness.twoPlayer();
        CardView a31 = t31.spawnVampire(t31.alice(), VAMP_PRINCE, 6);
        CardView c31 = t31.spawnHandCard(t31.alice(), "101184");
        t31.enterMinionPhase(t31.alice());
        t31.playAction(t31.alice(), "101184", a31, c31);
        t31.resolveCurrentActionUnblocked();
        t31.resolveReferendumFor(t31.alice(), a31);
        assertThat(c31.region()).isEqualTo(Region.IN_PLAY);

        // 32. Might of the Camarilla (101208): each Methuselah burns an uncontrolled vampire
        CardTestHarness t32 = CardTestHarness.twoPlayer();
        CardView a32 = t32.spawnVampire(t32.alice(), VAMP_JUSTICAR, 6);
        CardView unc32 = t32.spawnUncontrolled(t32.bob(), VAMP_NOSFERATU, 1);
        CardView c32 = t32.spawnHandCard(t32.alice(), "101208");
        t32.enterMinionPhase(t32.alice());
        t32.playAction(t32.alice(), "101208", a32, c32);
        t32.resolveCurrentActionUnblocked();
        t32.resolveReferendumFor(t32.alice(), a32);
        assertThat(unc32.region()).isEqualTo(Region.ASH_HEAP);

        // 33. National Guard Support (101266): puts in play & gains counter on unlock
        CardTestHarness t33 = CardTestHarness.twoPlayer();
        CardView a33 = t33.spawnVampire(t33.alice(), VAMP_PRINCE, 6);
        CardView c33 = t33.spawnHandCard(t33.alice(), "101266");
        t33.enterMinionPhase(t33.alice());
        t33.playAction(t33.alice(), "101266", a33, c33);
        t33.resolveCurrentActionUnblocked();
        t33.resolveReferendumFor(t33.alice(), a33);
        assertThat(c33.region()).isEqualTo(Region.IN_PLAY);
        t33.advanceToNextUnlock(t33.alice());
        t33.playAction(t33.alice(), "101266:unlock_counter", t33.alice(), c33);
        assertThat(c33.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);

        // 34. Overseer (101339): grants Magaji title to acting Laibon (cap > 4)
        CardTestHarness t34 = CardTestHarness.twoPlayer();
        CardView lai34 = t34.spawnVampire(t34.alice(), VAMP_LAIBON, 5);
        CardView v34 = t34.spawnVampire(t34.alice(), VAMP_PRINCE, 6);
        CardView c34 = t34.spawnHandCard(t34.alice(), "101339");
        t34.enterMinionPhase(t34.alice());
        t34.playAction(t34.alice(), "101339", lai34, c34);
        t34.resolveCurrentActionUnblocked();
        t34.resolveReferendumFor(t34.alice(), v34);
        assertThat(lai34.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.MAGAJI);

        // 35. Peace Treaty (101380): burns in-play weapon equipment unless controller repays pool cost
        CardTestHarness t35 = CardTestHarness.twoPlayer();
        CardView a35 = t35.spawnVampire(t35.alice(), VAMP_PRINCE, 6);
        CardView bobV35 = t35.spawnVampire(t35.bob(), VAMP_CAM_8, 6);
        CardView gun35 = t35.attachInPlayCard(t35.bob(), bobV35, EQUIP_MAGNUM);
        CardView c35 = t35.spawnHandCard(t35.alice(), "101380");
        t35.enterMinionPhase(t35.alice());
        t35.playAction(t35.alice(), "101380", a35, c35);
        t35.resolveCurrentActionUnblocked();
        t35.advanceReferendumTo(ReferendumState.POLLING);
        t35.castVotes(t35.alice(), a35, VoteSide.FOR, 2);
        t35.passReferendumImpulse(t35.alice());
        t35.passReferendumImpulse(t35.bob());
        t35.provideArg(t35.bob(), Attributes.OPTION, "BURN");
        t35.passCancelWindow();
        assertThat(gun35.region()).isEqualTo(Region.ASH_HEAP);

        // 36. Persona Non Grata (101393): attaches to untitled vampire
        CardTestHarness t36 = CardTestHarness.twoPlayer();
        CardView a36 = t36.spawnVampire(t36.alice(), VAMP_PRINCE, 6);
        CardView target36 = t36.spawnVampire(t36.bob(), VAMP_CAM_8, 6);
        CardView c36 = t36.spawnHandCard(t36.alice(), "101393");
        t36.enterMinionPhase(t36.alice());
        t36.playAction(t36.alice(), "101393", a36, c36);
        t36.resolveCurrentActionUnblocked();
        t36.provideArg(t36.alice(), Attributes.TARGET_MINION, target36);
        t36.resolveReferendumFor(t36.alice(), a36);
        assertThat(c36.attachedToId()).contains(target36.id());

        // 37. Political Flux (101414): records chosen oust pool reward (1..12)
        CardTestHarness t37 = CardTestHarness.twoPlayer();
        CardView a37 = t37.spawnVampire(t37.alice(), VAMP_PRINCE, 6);
        CardView c37 = t37.spawnHandCard(t37.alice(), "101414");
        t37.enterMinionPhase(t37.alice());
        t37.playAction(t37.alice(), "101414", a37, c37);
        t37.resolveCurrentActionUnblocked();
        t37.provideArg(t37.alice(), Attributes.AMOUNT, "10");
        t37.resolveReferendumFor(t37.alice(), a37);
        assertThat(t37.game().view().optionalInteger(Attributes.POLITICAL_FLUX_OUST_POOL, 0)).isEqualTo(10);

        // 38. Praxis Solomon (101473): yields chosen contested card
        CardTestHarness t38 = CardTestHarness.twoPlayer();
        CardView a38 = t38.spawnVampire(t38.alice(), VAMP_PRINCE, 6);
        CardView loc38a = t38.spawnInPlayCard(t38.alice(), "102149");
        CardView loc38b = t38.spawnInPlayCard(t38.bob(), "102149");
        loc38a.set(Attributes.CONTESTED, true);
        loc38b.set(Attributes.CONTESTED, true);
        CardView c38 = t38.spawnHandCard(t38.alice(), "101473");
        t38.enterMinionPhase(t38.alice());
        t38.playAction(t38.alice(), "101473", a38, c38);
        t38.resolveCurrentActionUnblocked();
        t38.provideArg(t38.alice(), Attributes.TARGET_CARD, loc38b);
        t38.resolveReferendumFor(t38.alice(), a38);
        assertThat(loc38b.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(loc38a.isContested()).isFalse();

        // 39. Public Vilification (101514): titled Sabbat allocates 3 blood from younger opponent vampire
        CardTestHarness t39 = CardTestHarness.twoPlayer();
        CardView a39 = t39.spawnVampire(t39.alice(), VAMP_CARDINAL, 5); // cap 10
        CardView v39 = t39.spawnVampire(t39.bob(), VAMP_MINISTRY, 4); // cap 4
        CardView c39 = t39.spawnHandCard(t39.alice(), "101514");
        t39.enterMinionPhase(t39.alice());
        t39.playAction(t39.alice(), "101514", a39, c39);
        t39.resolveCurrentActionUnblocked();
        t39.provideArg(t39.alice(), Attributes.TARGET_MINION, v39);
        t39.provideArg(t39.alice(), Attributes.ALLOCATIONS, a39.id() + "=3");
        t39.resolveReferendumFor(t39.alice(), a39);
        assertThat(v39.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(a39.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(8);

        // 40. Ravnos Acceptance (101551): Ravnos can choose to become Camarilla
        CardTestHarness t40 = CardTestHarness.twoPlayer();
        CardView a40 = t40.spawnVampire(t40.alice(), VAMP_PRINCE, 6);
        CardView rav40 = t40.spawnVampire(t40.bob(), VAMP_RAVNOS, 2);
        CardView c40 = t40.spawnHandCard(t40.alice(), "101551");
        t40.enterMinionPhase(t40.alice());
        t40.playAction(t40.alice(), "101551", a40, c40);
        t40.resolveCurrentActionUnblocked();
        t40.advanceReferendumTo(ReferendumState.POLLING);
        t40.castVotes(t40.alice(), a40, VoteSide.FOR, 2);
        t40.passReferendumImpulse(t40.alice());
        t40.passReferendumImpulse(t40.bob());
        t40.provideArg(t40.bob(), Attributes.OPTION, "YES");
        t40.passCancelWindow();
        assertThat(rav40.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);

        // 41. Reinforcements (101590): chosen Methuselah chooses up to 3 library cards from ash heap & removes self
        CardTestHarness t41 = CardTestHarness.twoPlayer();
        CardView a41 = t41.spawnVampire(t41.alice(), VAMP_PRINCE, 6);
        for (int i = 0; i < 7; i++) {
            t41.spawnHandCard(t41.alice(), MASTER_BLOOD_DOLL);
        }
        CardView ash41 = t41.spawnAshHeapCard(t41.alice(), MASTER_BLOOD_DOLL);
        CardView c41 = t41.spawnHandCard(t41.alice(), "101590");
        t41.enterMinionPhase(t41.alice());
        t41.playAction(t41.alice(), "101590", a41, c41);
        t41.resolveCurrentActionUnblocked();
        t41.provideArg(t41.alice(), Attributes.TARGET_PLAYERS, t41.alice().id().toString());
        t41.advanceReferendumTo(ReferendumState.POLLING);
        t41.castVotes(t41.alice(), a41, VoteSide.FOR, 2);
        t41.passReferendumImpulse(t41.alice());
        t41.passReferendumImpulse(t41.bob());
        t41.provideArg(t41.alice(), Attributes.TARGET_CARD, ash41);
        t41.passCancelWindow();
        assertThat(ash41.region()).isEqualTo(Region.LIBRARY);
        assertThat(c41.region()).isEqualTo(Region.REMOVED);

        // 42. Reins of Power (101591): each Methuselah chooses a ready vampire; gains 6 pool, burns predator's chosen cap
        CardTestHarness t42 = CardTestHarness.twoPlayer();
        CardView a42 = t42.spawnVampire(t42.alice(), VAMP_PRINCE, 6); // cap 8
        CardView b42 = t42.spawnVampire(t42.bob(), VAMP_MINISTRY, 4); // cap 4
        CardView c42 = t42.spawnHandCard(t42.alice(), "101591");
        int aliceP42 = t42.alice().pool();
        int bobP42 = t42.bob().pool();
        t42.enterMinionPhase(t42.alice());
        t42.playAction(t42.alice(), "101591", a42, c42);
        t42.resolveCurrentActionUnblocked();
        t42.advanceReferendumTo(ReferendumState.POLLING);
        t42.castVotes(t42.alice(), a42, VoteSide.FOR, 2);
        t42.passReferendumImpulse(t42.alice());
        t42.passReferendumImpulse(t42.bob());
        t42.provideArg(t42.alice(), Attributes.TARGET_MINION, a42);
        t42.passCancelWindow();
        t42.provideArg(t42.bob(), Attributes.TARGET_MINION, b42);
        t42.passCancelWindow();
        assertThat(t42.alice().pool()).isEqualTo(aliceP42 + 6 - 4);
        assertThat(t42.bob().pool()).isEqualTo(bobP42 + 6 - 8);

        // 43. Reversal of Fortunes (101629): toggles playDirectionReversed
        CardTestHarness t43 = CardTestHarness.twoPlayer();
        CardView a43 = t43.spawnVampire(t43.alice(), VAMP_PRINCE, 6);
        CardView c43 = t43.spawnHandCard(t43.alice(), "101629");
        t43.enterMinionPhase(t43.alice());
        t43.playAction(t43.alice(), "101629", a43, c43);
        t43.resolveCurrentActionUnblocked();
        t43.resolveReferendumFor(t43.alice(), a43);
        assertThat(t43.game().view().optionalBoolean(Attributes.PLAY_DIRECTION_REVERSED, false)).isTrue();

        // 44. Revocation of Tyre (101630): Banu Haqim can choose to become Camarilla
        CardTestHarness t44 = CardTestHarness.twoPlayer();
        CardView a44 = t44.spawnVampire(t44.alice(), VAMP_PRINCE, 6);
        CardView bh44 = t44.spawnVampire(t44.bob(), VAMP_BANU_HAQIM, 4);
        CardView c44 = t44.spawnHandCard(t44.alice(), "101630");
        t44.enterMinionPhase(t44.alice());
        t44.playAction(t44.alice(), "101630", a44, c44);
        t44.resolveCurrentActionUnblocked();
        t44.advanceReferendumTo(ReferendumState.POLLING);
        t44.castVotes(t44.alice(), a44, VoteSide.FOR, 2);
        t44.passReferendumImpulse(t44.alice());
        t44.passReferendumImpulse(t44.bob());
        t44.provideArg(t44.bob(), Attributes.OPTION, "YES");
        t44.passCancelWindow();
        assertThat(bh44.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);

        // 45. Rumors of Gehenna (101663): puts in play storing chosen Methuselahs
        CardTestHarness t45 = CardTestHarness.twoPlayer();
        CardView a45 = t45.spawnVampire(t45.alice(), VAMP_PRINCE, 6);
        CardView c45 = t45.spawnHandCard(t45.alice(), "101663");
        t45.enterMinionPhase(t45.alice());
        t45.playAction(t45.alice(), "101663", a45, c45);
        t45.resolveCurrentActionUnblocked();
        t45.provideArg(t45.alice(), Attributes.TARGET_PLAYERS, t45.alice().id().toString());
        t45.resolveReferendumFor(t45.alice(), a45);
        assertThat(c45.region()).isEqualTo(Region.IN_PLAY);
    }

    @Test
    void groupDStoYPoliticalActions() {
        // 46. Sabbat Inquisitor (101666): attaches to Sabbat vampire as Inquisitor (+1 bleed)
        CardTestHarness t46 = CardTestHarness.twoPlayer();
        CardView a46 = t46.spawnVampire(t46.alice(), VAMP_CARDINAL, 6);
        CardView sab46 = t46.spawnVampire(t46.alice(), VAMP_LOW_SABBAT, 2);
        CardView c46 = t46.spawnHandCard(t46.alice(), "101666");
        t46.enterMinionPhase(t46.alice());
        t46.playAction(t46.alice(), "101666", a46, c46);
        t46.resolveCurrentActionUnblocked();
        t46.provideArg(t46.alice(), Attributes.TARGET_MINION, sab46);
        t46.resolveReferendumFor(t46.alice(), a46);
        assertThat(c46.attachedToId()).contains(sab46.id());
        assertThat(sab46.booleanValue("inquisitor", false).value()).isTrue();

        // 47. Sabbat Priest (101667): increments cumulative BLOCK_ATTEMPT_BURN_BLOOD counter
        CardTestHarness t47 = CardTestHarness.twoPlayer();
        CardView a47 = t47.spawnVampire(t47.alice(), VAMP_CARDINAL, 6);
        CardView c47 = t47.spawnHandCard(t47.alice(), "101667");
        t47.enterMinionPhase(t47.alice());
        t47.playAction(t47.alice(), "101667", a47, c47);
        t47.resolveCurrentActionUnblocked();
        t47.provideArg(t47.alice(), Attributes.TARGET_MINION, a47);
        t47.resolveReferendumFor(t47.alice(), a47);
        assertThat(a47.optionalInteger(Attributes.BLOCK_ATTEMPT_BURN_BLOOD, 0)).isEqualTo(1);

        // 48. Sabbat Threat (101668): adds threat counter & burns pool on unlock (card discards; player-level action)
        CardTestHarness t48 = CardTestHarness.twoPlayer();
        CardView a48 = t48.spawnVampire(t48.alice(), VAMP_PRINCE, 6);
        CardView c48 = t48.spawnHandCard(t48.alice(), "101668");
        t48.enterMinionPhase(t48.alice());
        t48.playAction(t48.alice(), "101668", a48, c48);
        t48.resolveCurrentActionUnblocked();
        t48.provideArg(t48.alice(), Attributes.TARGET_PLAYERS, t48.bob().id().toString());
        t48.resolveReferendumFor(t48.alice(), a48);
        assertThat(t48.bob().optionalInteger(Attributes.SABBAT_THREAT_COUNTERS, 0)).isEqualTo(1);
        int bobP48 = t48.bob().pool();
        t48.advanceToNextUnlock(t48.bob());
        t48.playAction(t48.bob(), "101668:unlock_burn", t48.bob(), null);
        assertThat(t48.bob().pool()).isEqualTo(bobP48 - 1);

        // 49. Seraph (101723): attaches to Black Hand cap > 5 vampire, gains 2 blood, becomes Seraph
        CardTestHarness t49 = CardTestHarness.twoPlayer();
        CardView bh49 = t49.spawnVampire(t49.alice(), VAMP_BH_8, 5);
        CardView card49 = t49.spawnVampire(t49.alice(), VAMP_CARDINAL, 6);
        CardView c49 = t49.spawnHandCard(t49.alice(), "101723");
        t49.enterMinionPhase(t49.alice());
        t49.playAction(t49.alice(), "101723", bh49, c49);
        t49.resolveCurrentActionUnblocked();
        t49.provideArg(t49.alice(), Attributes.TARGET_MINION, bh49);
        t49.resolveReferendumFor(t49.alice(), card49);
        assertThat(c49.attachedToId()).contains(bh49.id());
        assertThat(bh49.booleanValue(Card.SERAPH, false).value()).isTrue();
        assertThat(bh49.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(7);

        // 50. Snipe Hunt (101815): locks all vampires cap < 4 and applies global SKIP_NORMAL_UNLOCK while in play
        CardTestHarness t50 = CardTestHarness.twoPlayer();
        CardView a50 = t50.spawnVampire(t50.alice(), VAMP_PRINCE, 6);
        CardView small50 = t50.spawnVampire(t50.bob(), VAMP_VENTRUE_2, 2);
        CardView c50 = t50.spawnHandCard(t50.alice(), "101815");
        t50.enterMinionPhase(t50.alice());
        t50.playAction(t50.alice(), "101815", a50, c50);
        t50.resolveCurrentActionUnblocked();
        t50.resolveReferendumFor(t50.alice(), a50);
        assertThat(small50.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(small50.booleanValue(Attributes.SKIP_NORMAL_UNLOCK, false).value()).isTrue();

        // 51. Sweeper (101915): Baron attaches to ready Anarch vampire
        CardTestHarness t51 = CardTestHarness.twoPlayer();
        CardView bar51 = t51.spawnVampire(t51.alice(), VAMP_BARON, 6);
        CardView c51 = t51.spawnHandCard(t51.alice(), "101915");
        t51.enterMinionPhase(t51.alice());
        t51.playAction(t51.alice(), "101915", bar51, c51);
        t51.resolveCurrentActionUnblocked();
        t51.provideArg(t51.alice(), Attributes.TARGET_MINION, bar51);
        t51.resolveReferendumFor(t51.alice(), bar51);
        assertThat(c51.attachedToId()).contains(bar51.id());

        // 52. The Eldest Command Undeath (100623): Laibon pays X blood to burn prey vampire cap < X
        CardTestHarness t52 = CardTestHarness.twoPlayer();
        CardView lai52 = t52.spawnVampire(t52.alice(), VAMP_LAIBON, 5);
        CardView v52 = t52.spawnVampire(t52.alice(), VAMP_PRINCE, 6);
        CardView preyV52 = t52.spawnVampire(t52.bob(), VAMP_VENTRUE_2, 2); // cap 2 < 3
        CardView c52 = t52.spawnHandCard(t52.alice(), "100623");
        t52.enterMinionPhase(t52.alice());
        t52.playAction(t52.alice(), "100623", lai52, c52, Arg.of(Attributes.AMOUNT, "3"));
        t52.resolveCurrentActionUnblocked();
        t52.provideArg(t52.alice(), Attributes.TARGET_MINION, preyV52);
        t52.resolveReferendumFor(t52.alice(), v52);
        assertThat(preyV52.region()).isEqualTo(Region.ASH_HEAP);

        // 53. The Meddling of Semsith (101192): puts in play (-1 hand size to controller)
        CardTestHarness t53 = CardTestHarness.twoPlayer();
        CardView a53 = t53.spawnVampire(t53.alice(), VAMP_PRINCE, 6);
        CardView c53 = t53.spawnHandCard(t53.alice(), "101192");
        int hs53 = t53.alice().effectiveHandSize();
        t53.enterMinionPhase(t53.alice());
        t53.playAction(t53.alice(), "101192", a53, c53);
        t53.resolveCurrentActionUnblocked();
        t53.provideArg(t53.alice(), Attributes.TARGET_PLAYER, t53.bob());
        t53.resolveReferendumFor(t53.alice(), a53);
        assertThat(c53.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t53.alice().effectiveHandSize()).isEqualTo(hs53 - 1);

        // 54. Tribunal Judgment (102022): Sabbat deals damage equal to votes cast in most recent referendum since last turn
        CardTestHarness t54 = CardTestHarness.twoPlayer();
        CardView a54 = t54.spawnVampire(t54.alice(), VAMP_CARDINAL, 6);
        CardView target54 = t54.spawnVampire(t54.bob(), VAMP_PRINCE, 6);
        t54.game().view().set(Attributes.LAST_REFERENDUM_TURN, t54.game().view().turnNumber());
        t54.game().view().set(Attributes.LAST_REFERENDUM_VOTES, target54.id() + ":2");
        CardView c54 = t54.spawnHandCard(t54.alice(), "102022");
        t54.enterMinionPhase(t54.alice());
        t54.playAction(t54.alice(), "102022", a54, c54);
        t54.resolveCurrentActionUnblocked();
        t54.provideArg(t54.alice(), Attributes.TARGET_MINION, target54);
        t54.resolveReferendumFor(t54.alice(), a54);
        assertThat(target54.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // 55. Trumped-Up Charges (102042): attaches to minion and marks it Red List via AttributeEffect
        CardTestHarness t55 = CardTestHarness.twoPlayer();
        CardView a55 = t55.spawnVampire(t55.alice(), VAMP_PRINCE, 6);
        CardView target55 = t55.spawnVampire(t55.bob(), VAMP_CAM_8, 6);
        CardView c55 = t55.spawnHandCard(t55.alice(), "102042");
        t55.enterMinionPhase(t55.alice());
        t55.playAction(t55.alice(), "102042", a55, c55);
        t55.resolveCurrentActionUnblocked();
        t55.provideArg(t55.alice(), Attributes.TARGET_MINION, target55);
        t55.resolveReferendumFor(t55.alice(), a55);
        assertThat(c55.attachedToId()).contains(target55.id());
        assertThat(target55.booleanValue(Card.RED_LIST, false).value()).isTrue();

        // 56. Year of Fortune (102200): puts in play & grants +1 hand size to chosen Methuselahs
        CardTestHarness t56 = CardTestHarness.twoPlayer();
        CardView a56 = t56.spawnVampire(t56.alice(), VAMP_PRINCE, 6);
        CardView c56 = t56.spawnHandCard(t56.alice(), "102200");
        int hs56 = t56.alice().handSize();
        t56.enterMinionPhase(t56.alice());
        t56.playAction(t56.alice(), "102200", a56, c56);
        t56.resolveCurrentActionUnblocked();
        t56.provideArg(t56.alice(), Attributes.TARGET_PLAYERS, t56.alice().id().toString());
        t56.resolveReferendumFor(t56.alice(), a56);
        assertThat(c56.region()).isEqualTo(Region.IN_PLAY);
        assertThat(t56.alice().handSize()).isEqualTo(hs56 + 1);
    }
}
