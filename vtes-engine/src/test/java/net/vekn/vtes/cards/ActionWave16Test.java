package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 16 (52 Minion Action cards across {@code StandardCardsActionsPart1},
 * {@code Part2}, and {@code Part3}).
 */
class ActionWave16Test {

    // Vampires
    private static final String APPIUS = "200124";        // Lasombra 10 Sabbat Black Hand Seraph DOM OBT POT
    private static final String AREDHEL = "200129";       // Salubri anti 5 Sabbat Black Hand
    private static final String AMELIA = "200071";        // Brujah anti 7 CEL POT PRE
    private static final String ANGELA = "200091";        // Daughter of Cacophony 5 MEL PRE
    private static final String AL_MUNTAQIM = "200037";   // True Brujah 8 POT TEM obf
    private static final String AIDAN = "200025";         // Tremere 7 THA DOM AUS
    private static final String ALABASTROM = "200039";    // Gargoyle 7
    private static final String AGRU = "200023";          // Ishtarri 6 Laibon
    private static final String ALCOAN = "200042";        // Harbinger of Skulls 7 NEC AUS CEL
    private static final String AGAITAS = "200019";       // Harbinger of Skulls 6
    private static final String ALEXIS = "200050";        // Ravnos 8 Red List CEL CHI OBF PRO
    private static final String ANKH = "200099";          // Ministry 6 PRE SER obf
    private static final String AMENOPHOBIS = "200073";   // Ministry 7 SER OBF
    private static final String AISHA = "200030";         // Toreador 9 Anarch AUS CEL PRE
    private static final String ARIANE = "200132";        // Brujah 3 Anarch
    private static final String ALUC = "201577";          // Ministry 5 Anarch
    private static final String ALEX_CAMILLE = "200047";  // Gangrel anti 5 Sabbat PRO
    private static final String DOVEY = "200371";         // Ahrimanes 7 SPI
    private static final String ADDISON = "201787";       // Ventrue 8 Camarilla Primogen
    private static final String ABID = "200007";          // Banu Haqim 7 Camarilla non-titled
    private static final String AIMERY = "200027";        // Ventrue anti 7 Sabbat
    private static final String BILLY = "200198";         // Ventrue anti 5 Sabbat
    private static final String ALICIA_B = "200054";      // Malkavian 9 DEM AUS
    private static final String CESEWAYO = "200262";      // Osebo 10 Laibon Magaji
    private static final String ABIKU = "200008";         // Osebo 6 Laibon
    private static final String ARRIETTE = "200141";      // Osebo 3 Laibon
    private static final String AMAVI = "200066";         // Akunanse 8 Laibon
    private static final String ADELAIDE = "200012";      // Malkavian 4 Camarilla
    private static final String ADRI = "200015";          // Ravnos 2
    private static final String AARON = "200002";         // Nosferatu anti 4 Sabbat

    // Helper cards
    private static final String GEHENNA = "100011";
    private static final String BLOOD_DOLL = "100199";
    private static final String MAGNUM = "100001";
    private static final String ENHANCED_SENSES = "100644";
    private static final String HACKERSPACE = "100876";
    private static final String RAVEN_SPY = "101550";
    private static final String BRIGITTE = "100254";

    // Wave 16 Part 1 IDs (17)
    private static final String BH_RITUAL = "100168";
    private static final String BLACK_META = "100169";
    private static final String BLOODWORK = "100225";
    private static final String BRICK_LAYING = "100253";
    private static final String CAT_BURGLARY = "100305";
    private static final String CHOIR = "100345";
    private static final String CLAN_IMPERSON = "100353";
    private static final String CLOTHOS_GIFT = "100365";
    private static final String CMD_LEGION = "100384";
    private static final String CRYPTIC_MISSION = "100477";
    private static final String CULL_HERD = "100479";
    private static final String DEFENDER_HAVEN = "100517";
    private static final String DESPIRAL = "100530";
    private static final String DISCIPLE_LAZ = "100552";
    private static final String EDGED_ILLUSION = "100615";
    private static final String EMERG_POWERS = "100635";
    private static final String ENTICEMENT = "100650";

    // Wave 16 Part 2 IDs (17)
    private static final String GEAR_UP = "100813";
    private static final String HARMONY = "100888";
    private static final String HAUNT = "100893";
    private static final String HEART_DARK = "100902";
    private static final String LIBERTY_CLUB = "101101";
    private static final String MARKED_TERR = "101170";
    private static final String MARTIAL_RITUS = "101173";
    private static final String MEMORY_FADING = "101200";
    private static final String MESU_BEDSHET = "101206";
    private static final String NEW_MOON_SIGIL = "101281";
    private static final String OF_NOBLE_BLOOD = "101315";
    private static final String POSSESSION = "101423";
    private static final String PRECOG_MOBILITY = "101476";
    private static final String PRIORITY_SHIFT = "101488";
    private static final String RAMPAGE = "101539";
    private static final String RECRUIT_PARTY = "101568";
    private static final String RECRUIT_EXER = "101570";

    // Wave 16 Part 3 IDs (18)
    private static final String THE_EMBRACE = "100633";
    private static final String THE_HAUNTING = "100894";
    private static final String RESTRUCTURE = "101615";
    private static final String RUMBLE = "101661";
    private static final String SCROUNGING = "101700";
    private static final String SHADOW_BEAST = "101740";
    private static final String SHADOW_TWIN = "101746";
    private static final String SHEEPDOG = "101762";
    private static final String SIRES_COMMAND = "101787";
    private static final String SLEIGHT_HAND = "101806";
    private static final String SOUL_SCAN = "101835";
    private static final String SPEED_THOUGHT = "101844";
    private static final String SUMMON_SOUL = "101898";
    private static final String SUMMON_SERPENT = "101901";
    private static final String SUSPENSION = "101911";
    private static final String VATICINATION = "102093";
    private static final String WELL_MARKED = "102172";
    private static final String WISE_SPIDER = "102187";

    @Test
    void part1BleedDisruptionAndEconomyWave16() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView appius = t.spawnVampire(t.alice(), APPIUS, 8);          // Black Hand Seraph 10 DOM OBT POT
        CardView aredhel = t.spawnVampire(t.alice(), AREDHEL, 3);        // Black Hand 5
        CardView amelia = t.spawnVampire(t.alice(), AMELIA, 6);          // CEL POT
        CardView angela = t.spawnVampire(t.alice(), ANGELA, 5);          // MEL
        CardView alMuntaqim = t.spawnVampire(t.alice(), AL_MUNTAQIM, 6); // TEM
        CardView aidan = t.spawnVampire(t.alice(), AIDAN, 5);            // Tremere THA
        CardView alexis = t.spawnVampire(t.alice(), ALEXIS, 6);          // CHI
        CardView ankh = t.spawnVampire(t.alice(), ANKH, 5);              // SER
        CardView bobSabbat = t.spawnVampire(t.bob(), AARON, 4);          // Sabbat 4
        CardView bobSmall = t.spawnVampire(t.bob(), ADRI, 2);            // cap 2

        // 1. Black Hand Ritual (100168): unlock younger Black Hand + burn Gehenna
        aredhel.set(Attributes.LOCKED, true);
        CardView bhr1 = t.spawnHandCard(t.alice(), BH_RITUAL);
        t.playCardAction(t.alice(), bhr1, 0, appius, Arg.of(Attributes.TARGET_MINION, aredhel.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(aredhel.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        appius.set(Attributes.LOCKED, false);
        CardView geh = t.spawnInPlayCard(t.bob(), GEHENNA);
        CardView bhr2 = t.spawnHandCard(t.alice(), BH_RITUAL);
        t.playCardAction(t.alice(), bhr2, 1, appius, Arg.of(Attributes.TARGET_CARD, geh.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(geh.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 2. Bloodwork (100225): +1 bleed (cap 2), +1 stealth since prey controls Sabbat
        int bobPool = t.bob().pool();
        CardView bw = t.spawnHandCard(t.alice(), BLOODWORK);
        t.playAction(t.alice(), BLOODWORK, aredhel, bw);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPool - 2);

        // 3. Brick Laying (100253) [POT]: lock younger vampire & inflict 1 damage
        CardView brick = t.spawnHandCard(t.alice(), BRICK_LAYING);
        t.playCardAction(t.alice(), brick, 1, amelia, Arg.of(Attributes.TARGET_MINION, bobSmall.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobSmall.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobSmall.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 4. Cat Burglary (100305) [CEL]: bleed Carol (cross-table), capped at 1 pool
        amelia.set(Attributes.LOCKED, false);
        int carolPool = t.carol().pool();
        CardView cat = t.spawnHandCard(t.alice(), CAT_BURGLARY);
        t.playCardAction(t.alice(), cat, 1, amelia, Arg.of(Attributes.TARGET_PLAYER, t.carol().id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(t.carol().pool()).isEqualTo(carolPool - 1);

        // 5. Choir (100345) [mel] put in play + [MEL] burn copies for 2 pool each
        CardView choir1 = t.spawnHandCard(t.alice(), CHOIR);
        t.playCardAction(t.alice(), choir1, 0, angela);
        t.resolveCurrentActionUnblocked();
        assertThat(choir1.isInPlay()).isTrue();
        angela.set(Attributes.LOCKED, false);
        int bobPool2 = t.bob().pool();
        CardView choir2 = t.spawnHandCard(t.alice(), CHOIR);
        t.playCardAction(t.alice(), choir2, 1, angela);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPool2 - 2);
        assertThat(choir1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 6. Command the Legion (100384) [dom]: lock 1 younger vampire (costs 2 blood)
        appius.set(Attributes.LOCKED, false);
        bobSabbat.set(Attributes.LOCKED, false);
        int appBlood = appius.optionalInteger(Attributes.BLOOD, 0);
        CardView cmd = t.spawnHandCard(t.alice(), CMD_LEGION);
        t.playCardAction(t.alice(), cmd, 0, appius, Arg.of(Attributes.TARGET_MINIONS, bobSabbat.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobSabbat.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(appius.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(appBlood - 2);

        // 7. Cryptic Mission (100477) [THA]: burn 1 blood on vampire + actor gains 1 blood
        aidan.set(Attributes.BLOOD, 3);
        CardView cm = t.spawnHandCard(t.alice(), CRYPTIC_MISSION);
        t.playCardAction(t.alice(), cm, 1, aidan, Arg.of(Attributes.TARGET_CARD, bobSabbat.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobSabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(aidan.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // 8. Cull the Herd (100479): discard allies/retainers from opponent's hand -> gain blood
        for (int i = 0; i < 5; i++) {
            t.spawnHandCard(t.bob(), BLOOD_DOLL);
        }
        CardView bobHandRet = t.spawnHandCard(t.bob(), RAVEN_SPY);
        CardView bobHandAlly = t.spawnHandCard(t.bob(), BRIGITTE);
        alMuntaqim.set(Attributes.BLOOD, 3);
        CardView cull = t.spawnHandCard(t.alice(), CULL_HERD);
        t.playAction(t.alice(), CULL_HERD, alMuntaqim, cull, Arg.of(Attributes.TARGET_PLAYER, t.bob().id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobHandRet.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(bobHandAlly.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(alMuntaqim.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4); // 3 - 1 cost + 2 discarded

        // 9. Edged Illusion (100615) [CHI]: 1 unpreventable dmg to each ready minion of chosen Methuselah
        CardView ei = t.spawnHandCard(t.alice(), EDGED_ILLUSION);
        t.playCardAction(t.alice(), ei, 1, alexis, Arg.of(Attributes.TARGET_PLAYER, t.bob().id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobSabbat.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 10. Enticement (100650) [SER]: burn Edge -> prey burns 3 pool
        t.game().view().setEdgeHolder(t.alice().id());
        int bobPool3 = t.bob().pool();
        CardView ent = t.spawnHandCard(t.alice(), ENTICEMENT);
        t.playCardAction(t.alice(), ent, 1, ankh);
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().edgeHolderId()).isEmpty();
        assertThat(t.bob().pool()).isEqualTo(bobPool3 - 3);
    }

    @Test
    void part1AttachmentsAndCryptWave16() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView appius = t.spawnVampire(t.alice(), APPIUS, 6);          // OBT Seraph
        CardView aidan = t.spawnVampire(t.alice(), AIDAN, 5);            // Tremere
        CardView garg = t.spawnVampire(t.alice(), "200486", 5);           // Fustuk (slave Gargoyle 6)
        CardView agru = t.spawnVampire(t.alice(), AGRU, 5);              // Ishtarri 6
        CardView alcoan = t.spawnVampire(t.alice(), ALCOAN, 5);          // Harbinger of Skulls 7
        CardView alMuntaqim = t.spawnVampire(t.alice(), AL_MUNTAQIM, 5); // TEM

        // 1. Black Metamorphosis (100169) [OBT]: attach to acting vampire
        CardView bm = t.spawnHandCard(t.alice(), BLACK_META);
        t.playCardAction(t.alice(), bm, 1, appius);
        t.resolveCurrentActionUnblocked();
        assertThat(bm.attachedToId()).contains(appius.id());

        // 2. Clan Impersonation (100353): override clan to "Nosferatu"
        CardView ci = t.spawnHandCard(t.alice(), CLAN_IMPERSON);
        t.playAction(t.alice(), CLAN_IMPERSON, aidan, ci, Arg.of(Attributes.CLAN, "Nosferatu"));
        t.resolveCurrentActionUnblocked();
        assertThat(aidan.value(Attributes.CLAN, "").value()).isEqualTo("Nosferatu");

        // 3. Clotho's Gift (100365) [TEM]: attach locked -> unlock bearer in minion phase
        CardView cg = t.spawnHandCard(t.alice(), CLOTHOS_GIFT);
        t.playCardAction(t.alice(), cg, 2, alMuntaqim);
        t.resolveCurrentActionUnblocked();
        assertThat(cg.attachedToId()).contains(alMuntaqim.id());
        assertThat(cg.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        cg.set(Attributes.LOCKED, false);
        alMuntaqim.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), CLOTHOS_GIFT + ":unlock", alMuntaqim, cg);
        assertThat(alMuntaqim.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(cg.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 4. Defender of the Haven (100517): attach to Gargoyle cap > 4
        aidan.set(Attributes.LOCKED, false);
        // Reset clan impersonation so Aidan is Tremere again
        StandardGameActions.burnPermanentToAshHeap(t.game(), ci);
        CardView dh = t.spawnHandCard(t.alice(), DEFENDER_HAVEN);
        t.playAction(t.alice(), DEFENDER_HAVEN, aidan, dh, Arg.of(Attributes.TARGET_MINION, garg.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(dh.attachedToId()).contains(garg.id());

        // 5. Despiral (100530): attach with 1 counter (+1 bleed) + add counter (+2 bleed)
        int baseBleed = agru.integerValue(Attributes.BLEED_AMOUNT, 0).value();
        CardView desp = t.spawnHandCard(t.alice(), DESPIRAL);
        t.playAction(t.alice(), DESPIRAL, agru, desp);
        t.resolveCurrentActionUnblocked();
        assertThat(desp.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(1);
        assertThat(agru.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(baseBleed + 1);
        agru.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), DESPIRAL + ":add_counter", agru, desp);
        t.resolveCurrentActionUnblocked();
        assertThat(desp.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(2);
        assertThat(agru.integerValue(Attributes.BLEED_AMOUNT, 0).value()).isEqualTo(baseBleed + 2);

        // 6. Disciple of Lazarus (100552): search crypt for Harbinger of Skulls -> uncontrolled
        CardView cryptHarb = t.spawnCryptCard(t.alice(), AGAITAS);
        CardView dol = t.spawnHandCard(t.alice(), DISCIPLE_LAZ);
        t.playCardAction(t.alice(), dol, 1, alcoan);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, cryptHarb.id().toString());
        assertThat(cryptHarb.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);

        // 7. Emergency Powers (100635): attach to Seraph -> +X votes for Gehenna in play
        t.spawnInPlayCard(t.bob(), GEHENNA);
        appius.set(Attributes.LOCKED, false);
        int votesBefore = appius.integerValue(Attributes.VOTES, 0).value();
        CardView ep = t.spawnHandCard(t.alice(), EMERG_POWERS);
        t.playAction(t.alice(), EMERG_POWERS, appius, ep);
        t.resolveCurrentActionUnblocked();
        assertThat(ep.attachedToId()).contains(appius.id());
        assertThat(appius.integerValue(Attributes.VOTES, 0).value()).isEqualTo(votesBefore + 1);
    }

    @Test
    void part2ActionsWave16() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView aisha = t.spawnVampire(t.alice(), AISHA, 5);            // Anarch PRE AUS CEL
        CardView angela = t.spawnVampire(t.alice(), ANGELA, 5);          // Daughter of Cacophony
        CardView alcoan = t.spawnVampire(t.alice(), ALCOAN, 6);          // NEC AUS
        CardView ankh = t.spawnVampire(t.alice(), ANKH, 6);              // Ministry SER OBF
        CardView addison = t.spawnVampire(t.alice(), ADDISON, 5);        // Camarilla Primogen
        CardView abid = t.spawnVampire(t.alice(), ABID, 4);              // Camarilla 7 non-titled
        CardView alexC = t.spawnVampire(t.alice(), ALEX_CAMILLE, 5);     // Gangrel anti Sabbat 5
        CardView dovey = t.spawnVampire(t.alice(), DOVEY, 5);            // SPI
        CardView aimery = t.spawnVampire(t.alice(), AIMERY, 5);          // Ventrue anti Sabbat 7
        CardView appius = t.spawnVampire(t.alice(), APPIUS, 5);          // Black Hand POT

        CardView bobAnarch1 = t.spawnVampire(t.bob(), ARIANE, 3);        // Anarch cap 3
        CardView bobAnarch2 = t.spawnVampire(t.bob(), ALUC, 3);          // Anarch cap 5
        CardView bobLoc = t.spawnInPlayCard(t.bob(), HACKERSPACE);
        CardView bobUnc = t.spawnUncontrolled(t.bob(), ADRI, 3);
        CardView bobRedList = t.spawnVampire(t.bob(), ALEXIS, 4);        // Red List

        // 1. Gear Up (100813) [pre]: unlock + +1 stealth
        CardView gu = t.spawnHandCard(t.alice(), GEAR_UP);
        t.playCardAction(t.alice(), gu, 1, aisha);
        t.resolveCurrentActionUnblocked();
        assertThat(aisha.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(aisha.integerValue(Attributes.STEALTH, 0).value()).isGreaterThanOrEqualTo(1);

        // 2. Harmony (100888): prey burns 3 pool per Choir controlled
        CardView choir = t.spawnInPlayCard(t.alice(), CHOIR);
        int bobPool = t.bob().pool();
        CardView harm = t.spawnHandCard(t.alice(), HARMONY);
        t.playAction(t.alice(), HARMONY, angela, harm);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPool - 3);
        assertThat(choir.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 3. Haunt (100893) [NEC]: burn non-Giovanni location
        CardView haunt = t.spawnHandCard(t.alice(), HAUNT);
        t.playCardAction(t.alice(), haunt, 1, alcoan, Arg.of(Attributes.TARGET_CARD, bobLoc.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLoc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 4. Heart of Darkness (100902) [SER]: attach to acting vampire
        CardView hod = t.spawnHandCard(t.alice(), HEART_DARK);
        t.playCardAction(t.alice(), hod, 1, ankh);
        t.resolveCurrentActionUnblocked();
        assertThat(hod.attachedToId()).contains(ankh.id());

        // 5. Liberty Club Intrigue (101101): lock up to 2 Anarch vampires cap <= 5 with SKIP_NEXT_UNLOCK
        CardView lci = t.spawnHandCard(t.alice(), LIBERTY_CLUB);
        t.playAction(t.alice(), LIBERTY_CLUB, addison, lci,
                Arg.of(Attributes.TARGET_MINIONS, bobAnarch1.id() + "," + bobAnarch2.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAnarch1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobAnarch1.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();
        assertThat(bobAnarch2.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 6. Marked Territory (101170): +2 stealth, attach & unlock
        CardView mt = t.spawnHandCard(t.alice(), MARKED_TERR);
        t.playAction(t.alice(), MARKED_TERR, alexC, mt);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        assertThat(mt.attachedToId()).contains(alexC.id());
        assertThat(alexC.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 7. Martial Ritus (101173): attach to younger Sabbat (+1 str) & unlock actor
        int strBefore = alexC.integerValue(Attributes.STRENGTH, 1).value();
        CardView mr = t.spawnHandCard(t.alice(), MARTIAL_RITUS);
        t.playAction(t.alice(), MARTIAL_RITUS, aimery, mr, Arg.of(Attributes.TARGET_MINION, alexC.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(aimery.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(alexC.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(strBefore + 1);

        // 8. Memory's Fading Glimpse (101200) [obf]: move prey's unc to crypt & blood to prey's pool
        int bobPool2 = t.bob().pool();
        CardView amen = t.spawnVampire(t.alice(), AMENOPHOBIS, 5);
        CardView mfg = t.spawnHandCard(t.alice(), MEMORY_FADING);
        t.playCardAction(t.alice(), mfg, 0, amen, Arg.of(Attributes.TARGET_CARD, bobUnc.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobUnc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.CRYPT);
        assertThat(t.bob().pool()).isEqualTo(bobPool2 + 3);

        // 9. Mesu Bedshet (101206): top crypt Ministry -> uncontrolled (+2 blood if younger)
        ankh.set(Attributes.LOCKED, false);
        CardView cryptMin = t.spawnCryptCard(t.alice(), ALUC); // Ministry cap 5 < ankh cap 6
        CardView mb = t.spawnHandCard(t.alice(), MESU_BEDSHET);
        t.playAction(t.alice(), MESU_BEDSHET, ankh, mb);
        t.resolveCurrentActionUnblocked();
        assertThat(cryptMin.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);
        assertThat(cryptMin.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(2);

        // 10. New Moon Sigil (101281) [SPI]: attach + burn 2 blood for +1 stealth
        CardView nms = t.spawnHandCard(t.alice(), NEW_MOON_SIGIL);
        t.playCardAction(t.alice(), nms, 1, dovey, Arg.of(Attributes.TARGET_MINION, dovey.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(nms.attachedToId()).contains(dovey.id());

        // 11. Of Noble Blood (101315): grant Primogen title to Camarilla cap > 5
        addison.set(Attributes.LOCKED, false);
        CardView onb = t.spawnHandCard(t.alice(), OF_NOBLE_BLOOD);
        t.playAction(t.alice(), OF_NOBLE_BLOOD, addison, onb, Arg.of(Attributes.TARGET_MINION, abid.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(abid.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRIMOGEN);

        // 12. Possession (101423) [NEC]: move vampire from ash heap to ready with 1 blood
        alcoan.set(Attributes.LOCKED, false);
        CardView ashVamp = t.spawnAshHeapCard(t.alice(), AARON);
        CardView poss = t.spawnHandCard(t.alice(), POSSESSION);
        t.playCardAction(t.alice(), poss, 1, alcoan, Arg.of(Attributes.TARGET_CARD, ashVamp.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(ashVamp.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.READY);
        assertThat(ashVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 13. Precognizant Mobility (101476) [AUS]: unlock any vampire
        alcoan.set(Attributes.LOCKED, false);
        ankh.set(Attributes.LOCKED, true);
        CardView pm = t.spawnHandCard(t.alice(), PRECOG_MOBILITY);
        t.playCardAction(t.alice(), pm, 1, alcoan, Arg.of(Attributes.TARGET_MINION, ankh.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(ankh.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 14. Priority Shift (101488): remove Red List from Alexis
        addison.set(Attributes.LOCKED, false);
        assertThat(bobRedList.booleanValue(Card.RED_LIST, false).value()).isTrue();
        CardView ps = t.spawnHandCard(t.alice(), PRIORITY_SHIFT);
        t.playAction(t.alice(), PRIORITY_SHIFT, addison, ps, Arg.of(Attributes.TARGET_MINION, bobRedList.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobRedList.booleanValue(Card.RED_LIST, false).value()).isFalse();

        // 15. Rampage (101539) [pot]: burn own location at +1 stealth
        CardView ownLoc = t.spawnInPlayCard(t.alice(), HACKERSPACE);
        CardView ramp = t.spawnHandCard(t.alice(), RAMPAGE);
        t.playAction(t.alice(), RAMPAGE, appius, ramp, Arg.of(Attributes.TARGET_CARD, ownLoc.id().toString()));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2); // +1 Appius +1 Rampage own loc
        t.resolveCurrentActionUnblocked();
        assertThat(ownLoc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 16. Recruiting Party (101568) & Recruitment Exercise (101570)
        CardView billyUnc = t.spawnUncontrolled(t.alice(), BILLY, 0);
        CardView rp = t.spawnHandCard(t.alice(), RECRUIT_PARTY);
        t.playAction(t.alice(), RECRUIT_PARTY, aimery, rp);
        t.resolveCurrentActionUnblocked();
        assertThat(billyUnc.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        appius.set(Attributes.LOCKED, false);
        CardView cryptBh = t.spawnCryptCard(t.alice(), AREDHEL);
        CardView re = t.spawnHandCard(t.alice(), RECRUIT_EXER);
        t.playAction(t.alice(), RECRUIT_EXER, appius, re);
        t.resolveCurrentActionUnblocked();
        assertThat(cryptBh.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);
        assertThat(cryptBh.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
    }

    @Test
    void part3ActionsWave16() {
        CardTestHarness t = CardTestHarness.threePlayer();
        CardView appius = t.spawnVampire(t.alice(), APPIUS, 6);          // Sabbat OBT
        CardView aliciaB = t.spawnVampire(t.alice(), ALICIA_B, 5);       // DEM AUS
        CardView alexis = t.spawnVampire(t.alice(), ALEXIS, 5);          // CHI PRO CEL
        CardView cesewayo = t.spawnVampire(t.alice(), CESEWAYO, 5);      // Laibon Magaji
        CardView alcoan = t.spawnVampire(t.alice(), ALCOAN, 5);          // NEC
        CardView ankh = t.spawnVampire(t.alice(), ANKH, 5);              // Ministry
        CardView alMuntaqim = t.spawnVampire(t.alice(), AL_MUNTAQIM, 5); // True Brujah
        CardView amavi = t.spawnVampire(t.alice(), AMAVI, 5);            // Akunanse Laibon

        CardView bobVamp = t.spawnVampire(t.bob(), ADELAIDE, 4);         // no CEL
        CardView bobAlly = t.spawnAlly(t.bob(), BRIGITTE, 3);
        CardView bobLaib1 = t.spawnVampire(t.bob(), ABIKU, 4);           // Osebo Laibon
        CardView bobLaib2 = t.spawnVampire(t.bob(), ARRIETTE, 3);        // Osebo Laibon

        // 1. The Embrace (100633): enters play as 1-cap vampire of same clan & sect
        CardView embrace = t.spawnHandCard(t.alice(), THE_EMBRACE);
        t.playAction(t.alice(), THE_EMBRACE, appius, embrace);
        t.resolveCurrentActionUnblocked();
        assertThat(embrace.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.READY);
        assertThat(embrace.optionalBoolean(Attributes.BECAME_VAMPIRE, false)).isTrue();
        assertThat(embrace.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(1);
        // Satisfy the newly Embraced 0-blood vampire's mandatory hunt before continuing
        t.playAction(t.alice(), StandardGameActions.HUNT, embrace, embrace);
        t.resolveCurrentActionUnblocked();
        // The Embrace prevents bleeding for the rest of that turn; clear for unrelated subsequent wave steps
        t.alice().set(Attributes.PLAYER_CANNOT_BLEED_THIS_TURN, (String) null);

        // 2. The Haunting (100894) [DEM]: +1 stealth, attach -> burns 1 blood at victim's unlock
        CardView haunting = t.spawnHandCard(t.alice(), THE_HAUNTING);
        t.playCardAction(t.alice(), haunting, 1, aliciaB, Arg.of(Attributes.TARGET_MINION, bobVamp.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(haunting.attachedToId()).contains(bobVamp.id());

        // 3. Restructure (101615) [DEM]: steal opponent's ally
        aliciaB.set(Attributes.LOCKED, false);
        CardView restr = t.spawnHandCard(t.alice(), RESTRUCTURE);
        t.playCardAction(t.alice(), restr, 1, aliciaB, Arg.of(Attributes.TARGET_MINION, bobAlly.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.controllerId()).isEqualTo(t.alice().id());

        // 4. Rumble (101661): Sabbat D enter combat with +1 hand size during combat
        appius.set(Attributes.LOCKED, false);
        int hsBefore = t.alice().handSize();
        CardView rumble = t.spawnHandCard(t.alice(), RUMBLE);
        t.playAction(t.alice(), RUMBLE, appius, rumble, Arg.of(Attributes.TARGET_MINION, bobVamp.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        assertThat(t.alice().handSize()).isEqualTo(hsBefore + 1);
        t.game().view().currentCombat().orElseThrow().enterEndOfCombat();
        t.finishCombat();
        assertThat(t.alice().handSize()).isEqualTo(hsBefore);

        // 5. Scrounging (101700): pick up to 2 of top 3 library cards to hand
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), BLOOD_DOLL);
        }
        CardView lib1 = t.spawnLibraryCard(t.alice(), BLOOD_DOLL);
        CardView lib2 = t.spawnLibraryCard(t.alice(), BLOOD_DOLL);
        t.spawnLibraryCard(t.alice(), BLOOD_DOLL);
        CardView scrounge = t.spawnHandCard(t.alice(), SCROUNGING);
        t.playAction(t.alice(), SCROUNGING, bobAlly, scrounge);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD_2, lib1.id() + "," + lib2.id());
        assertThat(lib1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(lib2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        t.discardDownToHandSize(t.alice(), lib1, lib2);

        // 6. Shadow of the Beast (101740) [PRO]: attach
        CardView sotb = t.spawnHandCard(t.alice(), SHADOW_BEAST);
        t.playCardAction(t.alice(), sotb, 1, alexis);
        t.resolveCurrentActionUnblocked();
        assertThat(sotb.attachedToId()).contains(alexis.id());

        // 7. Shadow Twin (101746) [OBT]: 1 dmg + attach (-1 stealth)
        appius.set(Attributes.LOCKED, false);
        int bobBlood = bobVamp.optionalInteger(Attributes.BLOOD, 0);
        CardView st = t.spawnHandCard(t.alice(), SHADOW_TWIN);
        t.playCardAction(t.alice(), st, 1, appius, Arg.of(Attributes.TARGET_CARD, bobVamp.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobVamp.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(bobBlood - 1);
        assertThat(st.attachedToId()).contains(bobVamp.id());
        assertThat(bobVamp.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);

        // 8. Sheepdog (101762): +4 blood + attach + DOES_NOT_UNLOCK ([LSJ 20050114])
        alcoan.set(Attributes.BLOOD, 1);
        CardView sheep = t.spawnHandCard(t.alice(), SHEEPDOG);
        t.playAction(t.alice(), SHEEPDOG, alcoan, sheep);
        t.resolveCurrentActionUnblocked();
        assertThat(alcoan.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(sheep.attachedToId()).contains(alcoan.id());
        assertThat(alcoan.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThanOrEqualTo(1);

        // 9. Sires Command, Childer Inherit (101787): Magaji locks 2 same-clan Laibon
        CardView sc = t.spawnHandCard(t.alice(), SIRES_COMMAND);
        t.playCardAction(t.alice(), sc, 1, cesewayo,
                Arg.of(Attributes.TARGET_MINIONS, bobLaib1.id() + "," + bobLaib2.id()));
        t.resolveCurrentActionUnblocked();
        assertThat(bobLaib1.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobLaib2.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 10. Sleight of Hand (101806) [CHI]: steal equipment from opponent's hand (resolution equip choice)
        alexis.set(Attributes.LOCKED, false);
        CardView bobHandGun = t.spawnHandCard(t.bob(), MAGNUM);
        CardView soh = t.spawnHandCard(t.alice(), SLEIGHT_HAND);
        t.playCardAction(t.alice(), soh, 1, alexis, Arg.of(Attributes.TARGET_PLAYER, t.bob().id().toString()));
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bobHandGun.id());
        assertThat(bobHandGun.attachedToId()).contains(alexis.id());

        // 11. Soul Scan (101835) [aus]: search crypt at resolution for younger vamp without OBF
        aliciaB.set(Attributes.LOCKED, false);
        CardView cryptTarget = t.spawnCryptCard(t.alice(), ADRI); // cap 2, no OBF
        CardView ss = t.spawnHandCard(t.alice(), SOUL_SCAN);
        t.playCardAction(t.alice(), ss, 0, aliciaB);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, cryptTarget.id());
        assertThat(cryptTarget.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);

        // 12. Speed of Thought (101844) [cel]: bleed capped at 1, non-CEL minions cannot block
        alexis.set(Attributes.LOCKED, false);
        CardView sot = t.spawnHandCard(t.alice(), SPEED_THOUGHT);
        t.playCardAction(t.alice(), sot, 0, alexis);
        ActionView sotAct = t.game().view().currentAction().orElseThrow();
        assertThat(sotAct.isBlockingForbidden(bobVamp)).isTrue();
        t.resolveCurrentActionUnblocked();

        // 13. Summon Soul (101898) [NEC]: remove from game & shuffle ash heap cards to library
        alcoan.set(Attributes.LOCKED, false);
        CardView ash1 = t.spawnAshHeapCard(t.alice(), BLOOD_DOLL);
        CardView sumSoul = t.spawnHandCard(t.alice(), SUMMON_SOUL);
        t.playCardAction(t.alice(), sumSoul, 1, alcoan, Arg.of(Attributes.TARGET_CARD, ash1.id().toString()));
        t.resolveCurrentActionUnblocked();
        assertThat(sumSoul.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.REMOVED);
        assertThat(ash1.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.LIBRARY);

        // 14. Summon the Serpent (101901): search crypt at resolution for SER vampire -> uncontrolled with 1 blood
        CardView cryptSer = t.spawnCryptCard(t.alice(), AMENOPHOBIS);
        CardView sts = t.spawnHandCard(t.alice(), SUMMON_SERPENT);
        t.playAction(t.alice(), SUMMON_SERPENT, ankh, sts);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, cryptSer.id());
        assertThat(cryptSer.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);
        assertThat(cryptSer.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);

        // 15. Suspension of Disbelief (101911) [CHI]: +1 bleed & +1 blood cost on bleed-reducing/redirecting reactions
        alexis.set(Attributes.LOCKED, false);
        CardView susp = t.spawnHandCard(t.alice(), SUSPENSION);
        t.playCardAction(t.alice(), susp, 1, alexis);
        Card deflectionCard = t.game().cards().byId("100516");
        CardCostCalculator.EffectiveCost reactCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(t.game(), deflectionCard, null, GameActionType.REACTION,
                        bobVamp, t.bob(), null, 1, 0, 0, 0, 0, 0,
                        deflectionCard.definedGameActions().getFirst()));
        assertThat(reactCost.bloodCost()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // 16. Vaticination (102093): +3 stealth, look at all hands at resolution and discard chosen card
        CardView bobHandCard = t.spawnHandCard(t.bob(), BLOOD_DOLL);
        CardView vat = t.spawnHandCard(t.alice(), VATICINATION);
        t.playAction(t.alice(), VATICINATION, alMuntaqim, vat);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();
        t.provideArg(t.alice(), Attributes.TARGET_CARD, bobHandCard.id().toString());
        assertThat(bobHandCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // 17. Well-Marked (102172) & Wise Spider (102187)
        CardView wm = t.spawnHandCard(t.alice(), WELL_MARKED);
        t.playAction(t.alice(), WELL_MARKED, amavi, wm);
        t.resolveCurrentActionUnblocked();
        assertThat(wm.attachedToId()).contains(amavi.id());
        assertThat(amavi.optionalBoolean(Attributes.LOCKED, false)).isFalse(); // cap 8 >= 5 unlocks

        int hsBeforeSpider = t.alice().handSize();
        CardView ws = t.spawnHandCard(t.alice(), WISE_SPIDER);
        t.playAction(t.alice(), WISE_SPIDER, amavi, ws);
        t.resolveCurrentActionUnblocked();
        assertThat(ws.attachedToId()).contains(amavi.id());
        assertThat(amavi.optionalBoolean(Attributes.UNLOCK_AT_END_OF_TURN, false)).isTrue();
        assertThat(t.alice().handSize()).isEqualTo(hsBeforeSpider + 1);
    }
}
