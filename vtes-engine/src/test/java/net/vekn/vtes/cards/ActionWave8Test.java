package net.vekn.vtes.cards;

import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 32 Wave 8 Action cards implemented in
 * {@link net.vekn.vtes.effects.ActionCardFactories}.
 */
class ActionWave8Test {

    private static final String VAMP_VENTRUE_CAM = "200040";    // Alan Sovereign (cap 6, Camarilla)
    private static final String VAMP_BRUJAH_CAM = "201635";     // Adelino Da Silva (cap 5, Camarilla)
    private static final String VAMP_ANARCH = "200314";         // Dancin' Dana ADV (Anarch, cap 6)
    private static final String VAMP_PRINCE = "200107";         // Anson (Prince, cap 8)
    private static final String VAMP_CARDINAL = "200070";       // Ambrosio Luis Moncada (Cardinal, Sabbat, cap 10)
    private static final String VAMP_TOR_ANTI = "200133";       // Arianne (Toreador antitribu)
    private static final String VAMP_TOREADOR = "200016";       // Adrianne (Toreador)
    private static final String VAMP_NOSFERATU = "200061";      // Alonzo Guillen (Nosferatu, cap 6)
    private static final String VAMP_OSEBO_MAGAJI = "200262";   // Cesewayo (Osebo, Laibon, Magaji, cap 10)
    private static final String VAMP_LAIBON_CAP6 = "200992";    // Mina Grotius (Laibon, cap 6)
    private static final String VAMP_BLACK_HAND = "200129";     // Aredhel (Black Hand)
    private static final String VAMP_MALKAVIAN_CAP5 = "201111"; // Persia (has dem, cap 5)
    private static final String ALLY_ROYALS = "102217";         // 47th Street Royals (life 2)
    private static final String EQUIP_JACKET = "101081";        // Leather Jacket (non-melee equipment)
    private static final String EQUIP_SWORD = "100139";         // Bastard Sword (melee weapon)
    private static final String LOC_ARCANE = "100081";          // Arcane Library (location)
    private static final String LOC_KINGSTON = "101060";        // Kingston Penitentiary (hunting ground)

    // -------------------------------------------------------------------------
    // Group 1: Bleed Actions (6 cards)
    // -------------------------------------------------------------------------

    @Test
    void gremlinsLossAndNightMovesResolveBleedsAndEquipmentDestruction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 6);
        actor.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.MYTHERCERIA, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.QUIETUS, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.OBFUSCATE, DisciplineLevel.SUPERIOR);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 5);
        CardView jacket = t.attachInPlayCard(t.bob(), bobVamp, EQUIP_JACKET);
        CardView sword = t.attachInPlayCard(t.bob(), bobVamp, EQUIP_SWORD);
        CardView grem1 = t.spawnHandCard(t.alice(), "100856");
        CardView grem2 = t.spawnHandCard(t.alice(), "100856");
        CardView loss1 = t.spawnHandCard(t.alice(), "101124");
        CardView loss2 = t.spawnHandCard(t.alice(), "101124");
        CardView nm = t.spawnHandCard(t.alice(), "101283");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Gremlins [myt]: +1 stealth burns non-melee equipment (Leather Jacket)
        t.playAction(t.alice(), "100856_2", actor, grem1, CardTestHarness.Arg.of(Attributes.TARGET_CARD, jacket));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(jacket.region()).isEqualTo(Region.ASH_HEAP);

        // Gremlins [MYT]: +1 stealth, +1 bleed
        actor.set(Attributes.LOCKED, false);
        int poolBefore = t.bob().pool();
        t.playAction(t.alice(), "100856_3", actor, grem2);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(poolBefore - 2);

        // Loss [qui]: burns equipment on prey's minion (sword), costs 1 blood
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101124", actor, loss1, CardTestHarness.Arg.of(Attributes.TARGET_CARD, sword));
        t.resolveCurrentActionUnblocked();
        assertThat(sword.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(actor.blood()).isEqualTo(5);

        // Loss [QUI]: +2 bleed (costs 1 blood)
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101124_2", actor, loss2);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        assertThat(actor.blood()).isEqualTo(4);

        // Night Moves [OBF]: +6 stealth bleed capped at 1 pool
        actor.set(Attributes.LOCKED, false);
        actor.set(Attributes.BLEED_AMOUNT, 3);
        int bobPoolBeforeNm = t.bob().pool();
        t.playAction(t.alice(), "101283_2", actor, nm, CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(t.currentAction().stealth()).isEqualTo(6);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBeforeNm - 1); // capped at 1
    }

    @Test
    void skullduggeryRayzeelsSongAndFlurryOfActionWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 6);
        anarch.set(Disciplines.OBFUSCATE, DisciplineLevel.INFERIOR);
        anarch.set(Disciplines.PRESENCE, DisciplineLevel.INFERIOR);
        anarch.set(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR);
        anarch.set(Disciplines.VALEREN, DisciplineLevel.SUPERIOR);
        anarch.set(Disciplines.CELERITY, DisciplineLevel.SUPERIOR);
        CardView blocker = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 5);
        blocker.set(Attributes.INTERCEPT, 2);
        CardView ally = t.spawnAlly(t.alice(), ALLY_ROYALS, 1); // damaged (1 < 2)
        ally.set(Attributes.LOCKED, true);
        CardView skObf = t.spawnHandCard(t.alice(), "101796");
        CardView skPre = t.spawnHandCard(t.alice(), "101796");
        CardView rsAni = t.spawnHandCard(t.alice(), "101555");
        CardView rsVal = t.spawnHandCard(t.alice(), "101555");
        CardView flurrySup = t.spawnHandCard(t.alice(), "100752");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Skullduggery [obf]: +1 stealth bleed + maneuver carryover when blocked
        t.playAction(t.alice(), "101796", anarch, skObf);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), blocker);
        t.passActionImpulseTo(t.alice());
        t.declareBlocked(t.alice());
        t.passAllActionImpulse();
        assertThat(t.findCombatEffect("101796:maneuver")).isNotNull();
        t.resolveHandStrikeCombat();

        // Skullduggery [pre]: +1 bleed
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101796_2", anarch, skPre);
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Rayzeel's Song [ani]: burns 1 blood to unlock ally
        anarch.set(Attributes.LOCKED, false);
        int bloodBeforeRs = anarch.blood();
        t.playAction(t.alice(), "101555", anarch, rsAni, CardTestHarness.Arg.of(Attributes.TARGET_MINION, ally));
        t.resolveCurrentActionUnblocked();
        assertThat(ally.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(anarch.blood()).isEqualTo(bloodBeforeRs - 1);

        // Rayzeel's Song [VAL]: heals damaged ally +1 life (1 -> 2)
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101555_3", anarch, rsVal, CardTestHarness.Arg.of(Attributes.TARGET_MINION, ally));
        t.resolveCurrentActionUnblocked();
        assertThat(ally.optionalInteger(Attributes.LIFE, 0)).isEqualTo(2);

        // Flurry of Action [CEL]: bleeds and unlocks on success
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100752_2", anarch, flurrySup);
        t.resolveCurrentActionUnblocked();
        assertThat(anarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();
    }

    // -------------------------------------------------------------------------
    // Group 2: Enter Combat / Rush Actions (5 cards)
    // -------------------------------------------------------------------------

    @Test
    void diveBombPurityOfTheBeastSenseDeathBloodHuntAndWarPartyWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView prince = t.spawnVampire(t.alice(), VAMP_PRINCE, 6);
        prince.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
        prince.set(Disciplines.VALEREN, DisciplineLevel.SUPERIOR);
        CardView cardinal = t.spawnVampire(t.alice(), VAMP_CARDINAL, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 5);
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_ROYALS, 2);
        CardView dive = t.spawnHandCard(t.alice(), "100561");
        CardView purity = t.spawnHandCard(t.alice(), "101522");
        CardView sense = t.spawnHandCard(t.alice(), "101716");
        CardView bh = t.spawnHandCard(t.alice(), "100202");
        CardView wp = t.spawnHandCard(t.alice(), "102145");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Dive Bomb: +1 stealth rush with maneuver carryover
        t.playAction(t.alice(), "100561", prince, dive, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.findCombatEffect("100561:maneuver")).isNotNull();
        t.resolveHandStrikeCombat();

        // Purity of the Beast: +1 stealth rush prey's ally with +2 strength carryover
        prince.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101522", prince, purity, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(t.findCombatEffect("101522:str")).isNotNull();
        t.resolveHandStrikeCombat();

        // Sense Death [VAL]: +1 stealth rush with press + maneuver carryover
        prince.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101716_3", prince, sense, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(t.findCombatEffect("101716:press")).isNotNull();
        assertThat(t.findCombatEffect("101716:maneuver")).isNotNull();
        t.resolveHandStrikeCombat();

        // Blood Hunt attaches to untitled vampire and provides +1 stealth rush
        prince.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100202", prince, bh, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(bh.region()).isEqualTo(Region.IN_PLAY);
        t.playAction(t.alice(), "100202:enter_combat", cardinal, bh);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.currentCombat()).isNotNull();
        t.resolveHandStrikeCombat();

        // War Party attaches to untitled vampire
        cardinal.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "102145", cardinal, wp, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobVamp));
        t.resolveCurrentActionUnblocked();
        assertThat(wp.region()).isEqualTo(Region.IN_PLAY);
    }

    // -------------------------------------------------------------------------
    // Group 3: Burn Permanent / Damage / Torpor / Lock Actions (9 cards)
    // -------------------------------------------------------------------------

    @Test
    void arsonPoisonTheWellReleasePrincipiaAndWorldsACanvasWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 8);
        anarch.set(Disciplines.QUIETUS, DisciplineLevel.SUPERIOR);
        anarch.set(Disciplines.NECROMANCY, DisciplineLevel.SUPERIOR);
        anarch.set(Disciplines.AUSPEX, DisciplineLevel.INFERIOR);
        anarch.set(Disciplines.SERPENTIS, DisciplineLevel.INFERIOR);
        anarch.set(Disciplines.DOMINATE, DisciplineLevel.INFERIOR);
        anarch.set(Disciplines.VICISSITUDE, DisciplineLevel.INFERIOR);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 6);
        CardView bobUnc = t.spawnUncontrolled(t.bob(), VAMP_BRUJAH_CAM, 5);
        CardView bobAlly = t.spawnAlly(t.bob(), ALLY_ROYALS, 2);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), LOC_ARCANE);
        CardView bobHg = t.spawnInPlayCard(t.bob(), LOC_KINGSTON);
        CardView arson = t.spawnHandCard(t.alice(), "100094");
        CardView poison = t.spawnHandCard(t.alice(), "101407");
        CardView release = t.spawnHandCard(t.alice(), "101593");
        CardView pdQui = t.spawnHandCard(t.alice(), "101486");
        CardView canvasDom = t.spawnHandCard(t.alice(), "102193");
        CardView canvasVic = t.spawnHandCard(t.alice(), "102193");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Arson burns location
        t.playAction(t.alice(), "100094", anarch, arson, CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLoc.region()).isEqualTo(Region.ASH_HEAP);

        // Poison the Well [QUI] burns all opponents' hunting grounds
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101407_2", anarch, poison);
        t.resolveCurrentActionUnblocked();
        assertThat(bobHg.region()).isEqualTo(Region.ASH_HEAP);

        // Release of the Shackled Soul [NEC] burns prey's ally at +1 stealth (costs 1 blood)
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101593_2", anarch, release, CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobAlly));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(anarch.blood()).isEqualTo(7);

        // Principia Discordia [qui]: burns 1 blood from unlocked vampire & locks it
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101486_2", anarch, pdQui, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobPrince));
        t.resolveCurrentActionUnblocked();
        assertThat(bobPrince.blood()).isEqualTo(5);
        assertThat(bobPrince.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // The World's a Canvas [dom]: burns floor(5/2)=2 blood from prey's uncontrolled crypt card (costs 2)
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "102193", anarch, canvasDom, CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobUnc));
        t.resolveCurrentActionUnblocked();
        assertThat(bobUnc.blood()).isEqualTo(3);

        // The World's a Canvas [vic]: burns 4 blood from ready titled non-Anarch vampire
        anarch.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "102193_3", anarch, canvasVic, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobPrince));
        t.resolveCurrentActionUnblocked();
        assertThat(bobPrince.blood()).isEqualTo(1);
    }

    @Test
    void nosferatuPerformanceArtHorseshoesJarTheSoulAndSleepOfReasonWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView nos = t.spawnVampire(t.alice(), VAMP_NOSFERATU, 6); // cap 6 > 5 -> +1 stealth
        nos.set(Disciplines.POTENCE, DisciplineLevel.SUPERIOR);
        nos.set(Disciplines.NECROMANCY, DisciplineLevel.SUPERIOR);
        nos.set(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR);
        CardView toreador = t.spawnVampire(t.bob(), VAMP_TOREADOR, 4);
        CardView target2 = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAM, 4);
        CardView npa = t.spawnHandCard(t.alice(), "101301");
        CardView hs = t.spawnHandCard(t.alice(), "100937");
        CardView jts = t.spawnHandCard(t.alice(), "101021");
        CardView sor = t.spawnHandCard(t.alice(), "101803");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Nosferatu Performance Art: +1 stealth for cap > 5, sends Toreador to torpor (costs 2 blood)
        t.playAction(t.alice(), "101301", nos, npa, CardTestHarness.Arg.of(Attributes.TARGET_CARD, toreador));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(toreador.region()).isEqualTo(Region.TORPOR);
        assertThat(nos.blood()).isEqualTo(4);

        // Horseshoes [POT]: inflicts 2 unpreventable damage (target2 blood 4 -> 2)
        nos.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100937_2", nos, hs, CardTestHarness.Arg.of(Attributes.TARGET_MINION, target2));
        t.resolveCurrentActionUnblocked();
        assertThat(target2.blood()).isEqualTo(2);

        // Jar the Soul [NEC]: locks target2 and burns 1 blood (2 -> 1)
        nos.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101021_2", nos, jts, CardTestHarness.Arg.of(Attributes.TARGET_MINION, target2));
        t.resolveCurrentActionUnblocked();
        assertThat(target2.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(target2.blood()).isEqualTo(1);

        // Sleep of Reason [DEM]: sends target2 (with <= 1 blood) to torpor (costs 2 blood)
        nos.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101803_2", nos, sor, CardTestHarness.Arg.of(Attributes.TARGET_MINION, target2));
        t.resolveCurrentActionUnblocked();
        assertThat(target2.region()).isEqualTo(Region.TORPOR);
        assertThat(nos.blood()).isEqualTo(2);
    }

    // -------------------------------------------------------------------------
    // Group 4: Torpor Rescue, Blood Gain, Pool Gain & Buff Actions (12 cards)
    // -------------------------------------------------------------------------

    @Test
    void healingTouchRootOfVitalitySenseVitalityAndDismembermentWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView actor = t.spawnVampire(t.alice(), VAMP_VENTRUE_CAM, 4);
        actor.set(Disciplines.OBEAH, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.VICISSITUDE, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.FORTITUDE, DisciplineLevel.INFERIOR);
        actor.set(Disciplines.VALEREN, DisciplineLevel.SUPERIOR);
        actor.set(Disciplines.SERPENTIS, DisciplineLevel.SUPERIOR);
        CardView torp1 = t.spawnTorporVampire(t.alice(), VAMP_BRUJAH_CAM, 0);
        CardView torp2 = t.spawnTorporVampire(t.alice(), VAMP_BRUJAH_CAM, 0);
        CardView torp3 = t.spawnTorporVampire(t.alice(), VAMP_BRUJAH_CAM, 0);
        CardView bobTitledTorp = t.spawnTorporVampire(t.bob(), VAMP_PRINCE, 0); // Toreador Prince
        CardView bobToreador = t.spawnVampire(t.bob(), VAMP_TOREADOR, 3);
        CardView ht = t.spawnHandCard(t.alice(), "100901");
        CardView rov = t.spawnHandCard(t.alice(), "101652");
        CardView svFor = t.spawnHandCard(t.alice(), "101720");
        CardView svVal = t.spawnHandCard(t.alice(), "101720");
        CardView dism = t.spawnHandCard(t.alice(), "100556");
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        // Healing Touch [OBE]: rescues torp1 + 1 blood (costs 1 blood)
        t.playAction(t.alice(), "100901_3", actor, ht, CardTestHarness.Arg.of(Attributes.TARGET_MINION, torp1));
        t.resolveCurrentActionUnblocked();
        assertThat(torp1.region()).isEqualTo(Region.READY);
        assertThat(torp1.blood()).isEqualTo(1);
        assertThat(actor.blood()).isEqualTo(3);

        // Root of Vitality [vic]: rescues torp2
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101652", actor, rov, CardTestHarness.Arg.of(Attributes.TARGET_MINION, torp2));
        t.resolveCurrentActionUnblocked();
        assertThat(torp2.region()).isEqualTo(Region.READY);

        // Sense Vitality [for]: acting vampire gains 2 blood (3 -> 5)
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101720", actor, svFor);
        t.resolveCurrentActionUnblocked();
        assertThat(actor.blood()).isEqualTo(5);

        // Sense Vitality [VAL]: rescues torp3 + 1 blood
        actor.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "101720_3", actor, svVal, CardTestHarness.Arg.of(Attributes.TARGET_MINION, torp3));
        t.resolveCurrentActionUnblocked();
        assertThat(torp3.region()).isEqualTo(Region.READY);
        assertThat(torp3.blood()).isEqualTo(1);

        // Dismemberment of Osiris [SER]: burns titled Toreador in torpor, ready Toreador burns 1 blood, Bob burns 1 pool
        actor.set(Attributes.LOCKED, false);
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "100556_2", actor, dism, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTitledTorp));
        t.resolveCurrentActionUnblocked();
        assertThat(bobTitledTorp.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobToreador.blood()).isEqualTo(2);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);
    }

    @Test
    void poolGainBloodFeastEntrenchingEnforcerTheCallReunionAndBelongingWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView torAnti = t.spawnVampire(t.alice(), VAMP_TOR_ANTI, 4);
        CardView cardinal = t.spawnVampire(t.alice(), VAMP_CARDINAL, 5); // cap 10, Sabbat
        cardinal.set(Disciplines.AUSPEX, DisciplineLevel.SUPERIOR);
        cardinal.set(Disciplines.DEMENTATION, DisciplineLevel.SUPERIOR);
        CardView osebo = t.spawnVampire(t.alice(), VAMP_OSEBO_MAGAJI, 5); // Osebo, Magaji, cap 10
        CardView bh = t.spawnVampire(t.alice(), VAMP_BLACK_HAND, 4);
        CardView uncDem = t.spawnUncontrolled(t.alice(), VAMP_MALKAVIAN_CAP5, 0);
        CardView uncBh = t.spawnUncontrolled(t.alice(), VAMP_BLACK_HAND, 0);
        CardView uncLaibon = t.spawnUncontrolled(t.alice(), VAMP_LAIBON_CAP6, 0);

        CardView artScam = t.spawnHandCard(t.alice(), "100099");
        CardView darkMirror = t.spawnHandCard(t.alice(), "100494");
        CardView bloodFeast = t.spawnHandCard(t.alice(), "100200");
        CardView entrench = t.spawnHandCard(t.alice(), "100653");
        CardView enforcer = t.spawnHandCard(t.alice(), "100642");
        CardView theCall = t.spawnHandCard(t.alice(), "100278");
        CardView reunion = t.spawnHandCard(t.alice(), "101621");
        CardView belonging = t.spawnHandCard(t.alice(), "100150");
        t.game().reconcile();

        int poolStart = t.alice().pool();
        t.enterMinionPhase(t.alice());

        // Art Scam (+2 pool)
        t.playAction(t.alice(), "100099", torAnti, artScam);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(poolStart + 2);

        // Dark Mirror of the Mind (+2 pool, cap >= 8)
        t.playAction(t.alice(), "100494", cardinal, darkMirror);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(poolStart + 4);

        // Blood Feast (costs 1 blood, each ready Sabbat vampire gains 1 blood)
        cardinal.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100200", cardinal, bloodFeast);
        t.resolveCurrentActionUnblocked();
        assertThat(cardinal.blood()).isEqualTo(5); // 5 - 1 + 1
        assertThat(torAnti.blood()).isEqualTo(5);  // 4 + 1

        // Entrenching (>= 4 blood -> +4 blood)
        cardinal.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100653", cardinal, entrench);
        t.resolveCurrentActionUnblocked();
        assertThat(cardinal.blood()).isEqualTo(9); // 5 + 4

        // Enforcer attaches to Osebo for +1 strength
        t.playAction(t.alice(), "100642", osebo, enforcer);
        t.resolveCurrentActionUnblocked();
        assertThat(enforcer.region()).isEqualTo(Region.IN_PLAY);
        assertThat(osebo.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        // The Call [AUS][DEM] adds 3 blood to younger uncontrolled [dem] vampire
        cardinal.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100278_2", cardinal, theCall, CardTestHarness.Arg.of(Attributes.TARGET_CARD, uncDem));
        t.resolveCurrentActionUnblocked();
        assertThat(uncDem.blood()).isEqualTo(3);

        // Reunion Kamut adds 2 blood to uncontrolled Black Hand vampire
        t.playAction(t.alice(), "101621", bh, reunion, CardTestHarness.Arg.of(Attributes.TARGET_CARD, uncBh));
        t.resolveCurrentActionUnblocked();
        assertThat(uncBh.blood()).isEqualTo(2);

        // Belonging Grants Protection adds 2 blood to younger uncontrolled Laibon
        osebo.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), "100150_2", osebo, belonging, CardTestHarness.Arg.of(Attributes.TARGET_CARD, uncLaibon));
        t.resolveCurrentActionUnblocked();
        assertThat(uncLaibon.blood()).isEqualTo(2);
    }
}
