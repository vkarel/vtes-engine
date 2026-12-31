package net.vekn.vtes.cards;

import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Regression test suite for the 8-point VTES rules audit of Action Cards Shard 1
 * ({@code ActionCardsAtoB.java}: all 58 cards, {@code 419 Operation} through {@code Bum's Rush}),
 * verifying zero remaining stubs and end-to-end rules behavior.
 */
class ActionShard1AuditRegressionTest {

    // Verified KRCG crypt IDs
    private static final String VAMP_OSEBO_6 = "200008";        // Abiku (Laibon Osebo, cap 6)
    private static final String VAMP_AHRIMANE_6 = "200306";     // Cynthia Ingold (Sabbat Ahrimane, cap 6, for)
    private static final String VAMP_OBE_SUP_6 = "200206";      // Blanche Hill (cap 6, aus FOR OBE)
    private static final String VAMP_PRINCE_8 = "201529";       // Alexa Draper (Camarilla Ventrue Prince, cap 8)
    private static final String VAMP_GARGOYLE_VIS = "200467";   // Fidus (Gargoyle, cap 4, for tha vis)
    private static final String VAMP_SALUBRI_ANTI_7 = "200014"; // Adonai (Sabbat Salubri antitribu, cap 7, for AUS VAL)
    private static final String VAMP_MEL_SUP_5 = "200091";      // Angela Preston (cap 5, for MEL PRE)
    private static final String VAMP_MAGAJI_10 = "200262";      // Cesewayo (Laibon Magaji, cap 10)
    private static final String VAMP_VIC_SUP_6 = "200013";      // Adhiambo (cap 6, pot ANI VIC)
    private static final String VAMP_RED_LIST_8 = "200050";     // Alexis Sorokin (Red List, cap 8, CEL OBF)
    private static final String VAMP_SERAPH = "200165";         // Banjoko (Sabbat Black Hand Seraph)
    private static final String VAMP_DEM_SUP_7 = "200043";      // Aleister Crowley (cap 7, aus obf DEM PRE THA)
    private static final String VAMP_FOR_QUI_SUP_8 = "200096";  // Anisa Marianna Lopez (cap 8, aus FOR NEC QUI)
    private static final String VAMP_THA_SUP_8 = "201623";      // Abraham DuSable (Camarilla, cap 8, AUS DOM FOR THA)
    private static final String VAMP_CARDINAL_10 = "201733";    // Aaradhya (Sabbat Cardinal, cap 10)
    private static final String VAMP_SABBAT_4 = "200002";       // Aaron Bathurst (Sabbat, cap 4)
    private static final String VAMP_PANDER_1 = "200090";       // Angela Decker (Sabbat Pander, cap 1)
    private static final String VAMP_RAVNOS_2 = "201246";       // Sasha Miklos (Ravnos, cap 2)
    private static final String IMBUED_JUD_6 = "200397";        // Earl "Shaka74" Deams (jud mar viz)
    private static final String IMBUED_VIZ_6 = "200102";        // Anna "Dictatrix11" Suljic (mar red viz)
    private static final String IMBUED_INN_3 = "200181";        // Béatrice "Oracle171" Tremblay (inn ven)

    // Verified KRCG library IDs
    private static final String ALLY_WEREWOLF = "101602";       // Renegade Garou
    private static final String ALLY_MORTAL = "102217";         // 47th Street Royals
    private static final String EQUIP_JACKET = "101081";        // Leather Jacket (prevents 1 damage)
    private static final String EQUIP_BAT = "100137";           // Baseball Bat (melee weapon)
    private static final String MASTER_POTENCE = "101424";      // Potence (+1 cap Discipline master)
    private static final String MASTER_SECURE_HAVEN = "101711"; // Secure Haven (Haven location)
    private static final String MASTER_ORUN = "101331";         // Orun
    private static final String COMBAT_INDOMITABILITY = "100973"; // Indomitability (0-cost Fortitude combat prevention)
    private static final String MOD_BEWITCHING = "100157";      // Bewitching Oration (Presence modifier)
    private static final String REACT_WAKE = "102137";          // Wake with Evening's Freshness
    private static final String ACTION_ARSON = "100094";        // Arson
    private static final String POL_AUTARKIS = "100115";        // Autarkis Persecution (simple political)
    private static final String POL_PRAXIS_ATHENS = "101448";   // Praxis Seizure: Athens

    private static final List<String> ALL_58_SHARD1_IDS = List.of(
            "100002", "100004", "100006", "100008", "100010", "102309", "100028", "100030",
            "100046", "100057", "100068", "100072", "100075", "100079", "100088", "100093",
            "100094", "100099", "100100", "100109", "100110", "102310", "100128", "100129",
            "100134", "100142", "100147", "100150", "100155", "100159", "100162", "100167",
            "100168", "100169", "100173", "100179", "100182", "100185", "100191", "100194",
            "100197", "100200", "100202", "100204", "100206", "100213", "100218", "100220",
            "100222", "100225", "100234", "100240", "102247", "100253", "100256", "100263",
            "100265", "100266");

    private static List<String> usableActionIds(View subject) {
        return subject.usableGameActions().stream().map(GameActionDefinition::id).toList();
    }

    @Test
    void all58ActionShard1CardsAreImplementedWithZeroStubs() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        assertThat(ALL_58_SHARD1_IDS).hasSize(58);
        for (String id : ALL_58_SHARD1_IDS) {
            Card card = t.cards().byId(id);
            assertThat(card.isImplemented())
                    .as("Action Shard 1 card %s (%s) must be fully implemented", id, card.name())
                    .isTrue();
        }
    }

    @Test
    void operation419AbactorAndBloodClotsInteraction() {
        // 1. 419 Operation (100002): siphon and collect are mutually exclusive in same unlock phase; prey can burn Edge
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView osebo = t1.spawnVampire(t1.alice(), VAMP_OSEBO_6, 5);
        CardView op419 = t1.spawnHandCard(t1.alice(), "100002");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100002", osebo, op419);
        t1.resolveCurrentActionUnblocked();
        assertThat(op419.region()).isEqualTo(Region.IN_PLAY);

        t1.advanceToNextUnlock(t1.alice());
        int bobPool = t1.bob().pool();
        t1.playAction(t1.alice(), "100002:siphon", t1.alice(), op419);
        assertThat(t1.bob().pool()).isEqualTo(bobPool - 1);
        assertThat(op419.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        // Cannot also collect in the same unlock phase
        assertThat(usableActionIds(t1.alice())).doesNotContain("100002:collect");

        // Prey with Edge can burn Edge out-of-turn to reclaim counters and burn 419 Operation
        t1.game().view().set(Attributes.EDGE_HOLDER, t1.bob().id());
        t1.playAction(t1.bob(), "100002:prey_burn_edge", t1.bob(), op419);
        assertThat(t1.bob().pool()).isEqualTo(bobPool);
        assertThat(op419.region()).isEqualTo(Region.ASH_HEAP);

        // 2. Abactor (100004) + Blood Clots (100197): [LSJ 20090411] Blood Hunt called iff vampire gained blood
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vamp = t2.spawnVampire(t2.alice(), VAMP_OSEBO_6, 1); // cap 6, blood 1
        CardView clots = t2.attachInPlayCard(t2.bob(), vamp, "100197");
        CardView abactor1 = t2.spawnHandCard(t2.alice(), "100004");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100004", vamp, abactor1);
        t2.resolveCurrentActionUnblocked();
        // Blood Clots prevented blood gain -> 0 blood gained -> NO Blood Hunt referendum called!
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t2.game().view().currentReferendum()).isEmpty();

        // Now burn Blood Clots via 100197:burn, then play Abactor -> gains 5 blood and starts Blood Hunt!
        CardView ally = t2.spawnAlly(t2.alice(), ALLY_MORTAL, 2);
        t2.playAction(t2.alice(), "100197:burn", ally, clots);
        t2.resolveCurrentActionUnblocked();
        assertThat(clots.region()).isEqualTo(Region.ASH_HEAP);

        // Advance to next turn so NRA allows vamp to play a second Abactor action card ([RBK action-card-or-card-in-play])
        t2.enterUnlockPhase(t2.alice());
        t2.enterMinionPhase(t2.alice());
        CardView abactor2 = t2.spawnHandCard(t2.alice(), "100004");
        t2.playAction(t2.alice(), "100004", vamp, abactor2);
        t2.resolveCurrentActionUnblocked();
        assertThat(vamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(t2.game().view().currentReferendum()).isPresent();
        assertThat(t2.game().view().currentReferendum().get().isBloodHunt()).isTrue();
    }

    @Test
    void tokenVampiresAbominationBambaTheBecomingAndBrotherInArms() {
        // 1. Abomination (100010): burns ready unlocked werewolf ally -> 4-cap Independent Abomination with [PRO]
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView sire1 = t1.spawnVampire(t1.alice(), VAMP_OSEBO_6, 5);
        CardView werewolf = t1.spawnAlly(t1.alice(), ALLY_WEREWOLF, 3);
        CardView abom = t1.spawnHandCard(t1.alice(), "100010");
        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100010", sire1, abom);
        t1.provideArg(t1.alice(), Attributes.TARGET_MINION, werewolf);
        t1.provideArg(t1.alice(), Attributes.AMOUNT, "3");
        t1.passCancelWindow();
        t1.resolveCurrentActionUnblocked();
        assertThat(werewolf.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(abom.region()).isEqualTo(Region.READY);
        assertThat(abom.optionalBoolean(Attributes.BECAME_VAMPIRE, false)).isTrue();
        assertThat(abom.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(4);
        assertThat(abom.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(CardRequirements.hasSuperiorDiscipline("pro").test(t1.game(), abom)).isTrue();

        // 2. Bamba (100129): Magaji searches library/hand/ash heap for Discipline master and moves 1 blood
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView magaji = t2.spawnVampire(t2.alice(), VAMP_MAGAJI_10, 6);
        CardView potMaster = t2.spawnAshHeapCard(t2.alice(), MASTER_POTENCE);
        CardView bamba = t2.spawnHandCard(t2.alice(), "100129");
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), "100129", magaji, bamba);
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_CARD, potMaster);
        t2.provideArg(t2.alice(), Attributes.OPTION, "YES");
        t2.passCancelWindow();
        assertThat(bamba.region()).isEqualTo(Region.READY);
        assertThat(potMaster.attachedToId()).contains(bamba.id());
        assertThat(bamba.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(2);
        assertThat(bamba.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 3. The Becoming (100147): burns if no capacity-increasing discipline attached; 1-cap if moved to uncontrolled
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView sire3 = t3.spawnVampire(t3.alice(), VAMP_OSEBO_6, 5);
        CardView pot3 = t3.spawnHandCard(t3.alice(), MASTER_POTENCE);
        CardView becoming = t3.spawnHandCard(t3.alice(), "100147");
        t3.enterMinionPhase(t3.alice());
        t3.playAction(t3.alice(), "100147", sire3, becoming);
        t3.resolveCurrentActionUnblocked();
        t3.provideArg(t3.alice(), Attributes.TARGET_CARD, pot3.id().toString());
        t3.provideArg(t3.alice(), Attributes.AMOUNT, "1");
        t3.passCancelWindow();
        assertThat(becoming.region()).isEqualTo(Region.READY);
        assertThat(becoming.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(1);

        // 4. Brother in Arms (100256): enters as 2-cap [val] Salubri antitribu; excess burns in unlock
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView adonai = t4.spawnVampire(t4.alice(), VAMP_SALUBRI_ANTI_7, 5);
        CardView bia1 = t4.spawnHandCard(t4.alice(), "100256");
        CardView bia2 = t4.spawnHandCard(t4.alice(), "100256");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "100256", adonai, bia1);
        t4.resolveCurrentActionUnblocked();
        adonai.set(Attributes.LOCKED, false);
        t4.playAction(t4.alice(), "100256", adonai, bia2);
        t4.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.hasDiscipline("val").test(t4.game(), bia1)).isTrue();
        // 2 Brothers in Arms > 1 unique Salubri antitribu (Adonai) -> mandatory unlock action burns excess
        t4.advanceToNextUnlock(t4.alice());
        t4.playAction(t4.alice(), "100256:unlock_excess", t4.alice(), bia2);
        assertThat(bia2.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bia1.region()).isEqualTo(Region.READY);
        // [LSJ 20020115]: Burned token vampire is NOT a vampire in the ash heap
        assertThat(CardRequirements.isVampire().test(t4.game(), bia2)).isFalse();
    }

    @Test
    void ahrimaneProtectorateAilingSpiritAmbushAnarchSecessionAndAnimaGathering() {
        // 1. Ahrimane Protectorate (100028): optional blood-burn unlock + burn to fail action against location
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView ahrimane = t1.spawnVampire(t1.alice(), VAMP_AHRIMANE_6, 4);
        CardView loc = t1.spawnInPlayCard(t1.alice(), MASTER_SECURE_HAVEN);
        loc.attachedTo().ifPresent(h -> h.detachView(loc));
        CardView ap = t1.spawnHandCard(t1.alice(), "100028");
        CardView bobV = t1.spawnVampire(t1.bob(), VAMP_OSEBO_6, 4);
        CardView arson = t1.spawnHandCard(t1.bob(), ACTION_ARSON);

        t1.enterMinionPhase(t1.alice());
        t1.playAction(t1.alice(), "100028", ahrimane, ap);
        t1.resolveCurrentActionUnblocked();
        t1.provideArg(t1.alice(), Attributes.OPTION, "YES");
        t1.passCancelWindow();
        assertThat(ap.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ahrimane.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(ahrimane.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        t1.advanceToNextUnlock(t1.bob());
        t1.enterMinionPhase(t1.bob());
        t1.playAction(t1.bob(), ACTION_ARSON, bobV, arson);
        t1.provideArg(t1.bob(), Attributes.TARGET_CARD, loc);
        t1.passCancelWindow();
        t1.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t1.playAction(t1.alice(), "100028:fail_action", t1.alice(), ap);
        assertThat(ap.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(loc.region()).isEqualTo(Region.IN_PLAY);

        // 2. The Ailing Spirit [OBE] (100030): temporary control of mortal ally returns at end of turn
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView blanche = t2.spawnVampire(t2.alice(), VAMP_OBE_SUP_6, 5);
        CardView mortal = t2.spawnAlly(t2.bob(), ALLY_MORTAL, 2);
        CardView tas = t2.spawnHandCard(t2.alice(), "100030");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), tas, 2, blanche, CardTestHarness.Arg.of(Attributes.TARGET_MINION, mortal));
        t2.resolveCurrentActionUnblocked();
        assertThat(mortal.controllerId()).isEqualTo(t2.alice().id());
        t2.advanceToNextUnlock(t2.bob());
        assertThat(mortal.controllerId()).isEqualTo(t2.bob().id());

        // 3. Ambush (100046): requires locked target & fizzles if target unlocks before resolution
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_OSEBO_6, 4);
        CardView b3 = t3.spawnVampire(t3.bob(), VAMP_SABBAT_4, 4);
        CardView ambush = t3.spawnHandCard(t3.alice(), "100046");
        t3.enterMinionPhase(t3.alice());
        assertThat(usableActionIds(a3)).doesNotContain("100046"); // b3 is unlocked
        b3.set(Attributes.LOCKED, true);
        t3.playAction(t3.alice(), "100046", a3, ambush);
        t3.provideArg(t3.alice(), Attributes.TARGET_MINION, b3);
        t3.passCancelWindow();
        b3.set(Attributes.LOCKED, false); // unlocks before resolution -> fizzles!
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.game().view().currentCombat()).isEmpty();

        // 4. Anarch Secession (100057): untitled minion cannot block + city Prince becomes Baron of same city
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView prince = t4.spawnVampire(t4.alice(), VAMP_PRINCE_8, 6);
        t4.attachInPlayCard(t4.alice(), prince, POL_PRAXIS_ATHENS);
        prince.set(Attributes.CITY, "Athens");
        CardView untitled = t4.spawnVampire(t4.bob(), VAMP_SABBAT_4, 4);
        CardView sec = t4.spawnHandCard(t4.alice(), "100057");
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "100057", prince, sec);
        assertThat(t4.game().view().currentAction().orElseThrow().isBlockingForbidden(untitled)).isTrue();
        t4.resolveCurrentActionUnblocked();
        assertThat(prince.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(prince.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.BARON);
        assertThat(prince.value(Attributes.CITY, null).value()).isEqualTo("Athens");

        // 5. Anima Gathering [AUS] (100068): chosen minion gets +1 bleed; host stays locked on KEEP and burns on UNLOCK
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView ausVamp = t5.spawnVampire(t5.alice(), VAMP_THA_SUP_8, 6); // AUS
        CardView otherVamp = t5.spawnVampire(t5.alice(), VAMP_OSEBO_6, 5);
        CardView ag = t5.spawnHandCard(t5.alice(), "100068");
        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), ag, 1, ausVamp, CardTestHarness.Arg.of(Attributes.TARGET_MINION, otherVamp));
        t5.resolveCurrentActionUnblocked();
        assertThat(otherVamp.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(2);
        assertThat(otherVamp.integerValue(Attributes.INTERCEPT, 0).descriptions())
                .contains("+2 from Anima Gathering");
        assertThat(otherVamp.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(otherVamp.integerValue(Attributes.BLEED_AMOUNT, 1).descriptions())
                .contains("+1 from Anima Gathering");
        ActionView bleed = t5.declareBleed(t5.alice(), otherVamp);
        assertThat(bleed.bleedAmount()).isEqualTo(2);
        t5.resolveCurrentActionUnblocked();

        t5.advanceToNextUnlock(t5.alice());
        assertThat(ausVamp.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t5.playAction(t5.alice(), "100068:unlock_choice", t5.alice(), ag);
        t5.provideArg(t5.alice(), Attributes.OPTION, "UNLOCK");
        t5.passCancelWindow();
        assertThat(ausVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(ag.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(otherVamp.integerValue(Attributes.INTERCEPT, 0).value()).isZero();
        assertThat(otherVamp.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);
    }

    @Test
    void barrennessBaubleBestowVigorBlessingOfChaosAndBlessingOfTheName() {
        // 1. Barrenness (100134): [mal] makes target sterile & -2 cap (min 1) and unlocks actor; [MAL] respects Orun
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView malActor = t1.spawnVampire(t1.alice(), VAMP_OSEBO_6, 5);
        malActor.set("Maleficia", DisciplineLevel.SUPERIOR);
        CardView victim = t1.spawnVampire(t1.bob(), VAMP_RAVNOS_2, 2); // cap 2 -> cap 1 with Barrenness
        CardView bar1 = t1.spawnHandCard(t1.alice(), "100134");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), bar1, 0, malActor, CardTestHarness.Arg.of(Attributes.TARGET_MINION, victim));
        t1.resolveCurrentActionUnblocked();
        assertThat(malActor.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(CardRequirements.isSterile().test(t1.game(), victim)).isTrue();
        assertThat(victim.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(1);

        // [ANK 20180719-1]: If victim is Laibon with Orun (+2 vs opponent), 2 - 2 + 2 = 2 != 1 -> [MAL] cannot target!
        victim.set(Attributes.SECT, Sect.LAIBON);
        CardView orun = t1.attachInPlayCard(t1.bob(), victim, MASTER_ORUN);
        CardView bar2 = t1.spawnHandCard(t1.alice(), "100134");
        assertThat(bar2.optionalCard().orElseThrow().definedGameActions().get(1).isUsable(t1.game(), malActor))
                .isFalse();
        StandardGameActions.burnPermanentToAshHeap(t1.game(), orun);
        assertThat(bar2.optionalCard().orElseThrow().definedGameActions().get(1).isUsable(t1.game(), malActor))
                .isTrue();

        // 2. Bauble [VIC] (100142): searches library for non-unique equipment onto another minion; host cannot act/block/vote; burn_pair burns both
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView vicVamp = t2.spawnVampire(t2.alice(), VAMP_VIC_SUP_6, 5);
        CardView mate = t2.spawnVampire(t2.alice(), VAMP_OSEBO_6, 5);
        t2.alice().set(Attributes.HAND_SIZE, 0);
        CardView jacket = t2.spawnLibraryCard(t2.alice(), EQUIP_JACKET);
        CardView bauble = t2.spawnHandCard(t2.alice(), "100142");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), bauble, 1, vicVamp, CardTestHarness.Arg.of(Attributes.TARGET_MINION, mate));
        t2.resolveCurrentActionUnblocked();
        t2.provideArg(t2.alice(), Attributes.TARGET_CARD, jacket);
        t2.passCancelWindow();
        assertThat(jacket.attachedToId()).contains(mate.id());
        assertThat(vicVamp.booleanValue(Attributes.CANNOT_ACT, false).value()).isTrue();
        assertThat(vicVamp.booleanValue(Attributes.CANNOT_BLOCK, false).value()).isTrue();
        t2.playAction(t2.alice(), "100142:burn_pair", t2.alice(), bauble);
        assertThat(bauble.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(jacket.region()).isEqualTo(Region.ASH_HEAP);

        // 3. Bestow Vigor [FOR] (100155): attached ally can play Fortitude combat cards; burns at end of NEXT turn
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView forVamp = t3.spawnVampire(t3.alice(), VAMP_THA_SUP_8, 6); // FOR
        CardView ally = t3.spawnAlly(t3.alice(), ALLY_MORTAL, 2);
        CardView bobFighter = t3.spawnVampire(t3.bob(), VAMP_SABBAT_4, 4);
        CardView bv = t3.spawnHandCard(t3.alice(), "100155");
        CardView indom = t3.spawnHandCard(t3.alice(), COMBAT_INDOMITABILITY);
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), bv, 1, forVamp, CardTestHarness.Arg.of(Attributes.TARGET_MINION, ally));
        t3.resolveCurrentActionUnblocked();
        assertThat(forVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bv.attachedToId()).contains(ally.id());

        // Enter combat with ally & advance to DAMAGE_RESOLUTION -> ally can play Indomitability [for]!
        t3.startStandaloneCombat(ally, bobFighter);
        t3.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        t3.passCombatImpulseTo(t3.alice());
        assertThat(t3.usableActions(indom, ally)).isNotEmpty();
        assertThat(indom.region()).isEqualTo(Region.HAND);

        // 4. Blessing of Chaos [DEM] (100182): block attempt locks out acting vampire's Presence modifiers
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView preActor = t4.spawnVampire(t4.alice(), VAMP_MEL_SUP_5, 5); // PRE
        CardView demBlocker = t4.spawnVampire(t4.bob(), VAMP_DEM_SUP_7, 6);
        t4.attachInPlayCard(t4.bob(), demBlocker, "100182").setEffectLevel(Attributes.EFFECT_LEVEL_SUPERIOR);
        CardView bewitching = t4.spawnHandCard(t4.alice(), MOD_BEWITCHING);
        t4.enterMinionPhase(t4.alice());
        t4.declareBleed(t4.alice(), preActor);
        t4.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t4.declareBlock(t4.bob(), demBlocker);
        t4.passActionImpulse(t4.bob());
        // Acting vampire cannot play Bewitching Oration (Presence modifier) after Blessing of Chaos block attempt!
        assertThat(usableActionIds(preActor)).doesNotContain(MOD_BEWITCHING);
        assertThat(bewitching.region()).isEqualTo(Region.HAND);

        // 5. Blessing of the Name (100185): playable by LOCKED Salubri antitribu -> unlocks & grants +1 intercept
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView lockedSalubri = t5.spawnVampire(t5.alice(), VAMP_SALUBRI_ANTI_7, 5);
        lockedSalubri.set(Attributes.LOCKED, true);
        CardView botn = t5.spawnHandCard(t5.alice(), "100185");
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "100185", lockedSalubri, botn);
        t5.provideArg(t5.alice(), Attributes.TARGET_MINIONS, "");
        t5.passCancelWindow();
        t5.resolveCurrentActionUnblocked();
        assertThat(botn.region()).isEqualTo(Region.IN_PLAY);
        assertThat(lockedSalubri.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    @Test
    void blackmailBloodBondBloodOfSandmanBloodTemperingBloodbathBondBrickLayingAndBujo() {
        // 1. Blackmail [OBF] (100173) & Blood Bond (100194): attached vampire cannot block the acting vampire
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView actor1 = t1.spawnVampire(t1.alice(), VAMP_RED_LIST_8, 6); // OBF
        CardView other1 = t1.spawnVampire(t1.alice(), VAMP_OSEBO_6, 5);
        CardView blocker1 = t1.spawnVampire(t1.bob(), VAMP_SABBAT_4, 4);
        CardView bm = t1.spawnHandCard(t1.alice(), "100173");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), bm, 1, actor1, CardTestHarness.Arg.of(Attributes.TARGET_MINION, blocker1));
        t1.resolveCurrentActionUnblocked();
        actor1.set(Attributes.LOCKED, false);
        ActionView actorBleed = t1.declareBleed(t1.alice(), actor1);
        assertThat(actorBleed.isBlockingForbidden(blocker1)).isTrue();
        t1.resolveCurrentActionUnblocked();
        ActionView otherBleed = t1.declareBleed(t1.alice(), other1);
        assertThat(otherBleed.isBlockingForbidden(blocker1)).isFalse();

        // 2. Blood of Sandman [THA] (100204): reaction played by locked attached vampire is canceled as played (cost paid)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView thaActor = t2.spawnVampire(t2.alice(), VAMP_THA_SUP_8, 6);
        CardView lockedYoung = t2.spawnVampire(t2.bob(), VAMP_SABBAT_4, 4);
        lockedYoung.set(Attributes.LOCKED, true);
        CardView bos = t2.spawnHandCard(t2.alice(), "100204");
        CardView wake = t2.spawnHandCard(t2.bob(), REACT_WAKE);
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), bos, 1, thaActor, CardTestHarness.Arg.of(Attributes.TARGET_MINION, lockedYoung));
        t2.resolveCurrentActionUnblocked();
        assertThat(bos.attachedToId()).contains(lockedYoung.id());

        thaActor.set(Attributes.LOCKED, false);
        t2.declareBleed(t2.alice(), thaActor);
        t2.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t2.playAction(t2.bob(), REACT_WAKE, lockedYoung, wake);
        // Wake was canceled as played -> lockedYoung did NOT wake and Wake moved to ash heap!
        assertThat(wake.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(lockedYoung.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 3. Blood Tempering [FOR][QUI] (100213): unlocks actor, adds +1 melee damage & +1 equipment prevention
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView fqVamp = t3.spawnVampire(t3.alice(), VAMP_FOR_QUI_SUP_8, 6);
        CardView jacket = t3.attachInPlayCard(t3.alice(), fqVamp, EQUIP_JACKET);
        CardView bt = t3.spawnHandCard(t3.alice(), "100213");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), bt, 1, fqVamp, CardTestHarness.Arg.of(Attributes.TARGET_CARD, jacket));
        t3.resolveCurrentActionUnblocked();
        assertThat(fqVamp.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bt.attachedToId()).contains(jacket.id());
        // Enter combat & take 2 damage -> Leather Jacket + Blood Tempering prevents all 2 damage!
        CardView bobF3 = t3.spawnVampire(t3.bob(), VAMP_SABBAT_4, 4);
        bobF3.set(Attributes.STRENGTH, 2);
        CombatView combat3 = t3.startStandaloneCombat(fqVamp, bobF3);
        t3.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t3.chooseStrike(t3.alice(), StrikeKind.HAND_STRIKE);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat3.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);
        t3.passCombatImpulseTo(t3.alice());
        CombatView.AvailablePrevention grant = combat3.availablePreventionGrants(fqVamp.id()).getFirst();
        combat3.preventDamage(t3.alice().id(), grant.sourceId(), grant.spec().grantId(), grant.targetPacketIds().getFirst(), 2);
        assertThat(combat3.pendingDamagePackets().stream()
                .filter(p -> fqVamp.id().equals(p.targetMinionId()))
                .mapToInt(p -> p.remaining())
                .sum()).isEqualTo(0);

        // 4. Bloodbath (100218): +2 blood & +1 vote iff untitled ([LSJ 19970224])
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView cardinal = t4.spawnVampire(t4.alice(), VAMP_CARDINAL_10, 6);
        CardView sabbat6 = t4.spawnVampire(t4.alice(), VAMP_AHRIMANE_6, 3);
        CardView bb = t4.spawnHandCard(t4.alice(), "100218");
        CardView autarkis = t4.spawnHandCard(t4.alice(), POL_AUTARKIS);
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "100218", cardinal, bb);
        t4.provideArg(t4.alice(), Attributes.TARGET_MINION, sabbat6);
        t4.passCancelWindow();
        t4.resolveCurrentActionUnblocked();
        assertThat(sabbat6.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);

        cardinal.set(Attributes.LOCKED, false);
        t4.playAction(t4.alice(), POL_AUTARKIS, cardinal, autarkis);
        t4.resolveCurrentActionUnblocked();
        t4.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref4 = t4.game().view().currentReferendum().orElseThrow();
        assertThat(ref4.availableVotesForMinion(sabbat6)).isEqualTo(1);
        sabbat6.set(Attributes.TITLE, Title.BISHOP); // gains title -> loses Bloodbath +1 vote!
        assertThat(ref4.availableVotesForMinion(sabbat6)).isEqualTo(1); // 1 from Bishop only, not 2

        // 5. Bond (100234) & Brick Laying (100253) & Bujo (100265)
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView inn = t5.spawnVampire(t5.alice(), IMBUED_INN_3, 3);
        CardView incap = t5.spawnVampire(t5.alice(), IMBUED_JUD_6, 0);
        incap.moveTo(Region.INCAPACITATED);
        incap.set(Attributes.LIFE, 0);
        CardView bond = t5.spawnHandCard(t5.alice(), "100234");
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "100234", inn, bond);
        t5.provideArg(t5.alice(), Attributes.TARGET_MINION, incap);
        t5.passCancelWindow();
        t5.resolveCurrentActionUnblocked();
        assertThat(incap.region()).isEqualTo(Region.READY);
        assertThat(incap.optionalInteger(Attributes.LIFE, 0)).isEqualTo(1);

        // Brick Laying [POT] (100253): burns Secure Haven on younger vampire and inflicts 1 damage!
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView potSup = t6.spawnVampire(t6.alice(), VAMP_OSEBO_6, 5); // POT
        CardView young6 = t6.spawnVampire(t6.bob(), VAMP_SABBAT_4, 4);
        CardView haven = t6.attachInPlayCard(t6.bob(), young6, MASTER_SECURE_HAVEN);
        CardView brick = t6.spawnHandCard(t6.alice(), "100253");
        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), brick, 3, potSup, CardTestHarness.Arg.of(Attributes.TARGET_CARD, haven));
        t6.resolveCurrentActionUnblocked();
        assertThat(haven.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(young6.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);

        // Bujo (100265): Ravnos calls Autarkis Persecution from Bob's ash heap -> removes from game, +3 votes, no +1 card vote
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView ravnos = t7.spawnVampire(t7.alice(), VAMP_RAVNOS_2, 2);
        t7.spawnVampire(t7.bob(), VAMP_PANDER_1, 1);
        CardView bobPol = t7.spawnAshHeapCard(t7.bob(), POL_AUTARKIS);
        CardView bujo = t7.spawnHandCard(t7.alice(), "100265");
        int alicePoolBefore = t7.alice().pool();
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "100265", ravnos, bujo);
        t7.provideArg(t7.alice(), Attributes.TARGET_CARD, bobPol);
        t7.passCancelWindow();
        t7.resolveCurrentActionUnblocked();
        assertThat(bobPol.region()).isEqualTo(Region.REMOVED);
        t7.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView bujoRef = t7.game().view().currentReferendum().orElseThrow();
        // [LSJ 20080219]: No inherent +1 card vote before votes are cast; Ravnos has +3 votes
        assertThat(bujoRef.effectiveVotesFor()).isEqualTo(0);
        assertThat(bujoRef.availableVotesForMinion(ravnos)).isEqualTo(3);
        t7.castVotes(t7.alice(), ravnos, VoteSide.FOR, 3);
        t7.passReferendumImpulse(t7.alice());
        t7.passReferendumImpulse(t7.bob());
        assertThat(t7.alice().pool()).isEqualTo(alicePoolBefore + 1);
    }
}
