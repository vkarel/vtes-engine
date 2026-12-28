package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 52 Wave 20 Action cards implemented in
 * {@code net.vekn.vtes.cards.library.action}.
 */
class ActionWave20Test {

    // Verified test vampires
    private static final String VAMP_OSEBO = "200779";          // Khalu (cap 7, Osebo, Laibon, AUS CEL POT ani pro)
    private static final String VAMP_NOS6 = "200271";           // Chester DuBois (cap 7, Nosferatu, ANI POT for obf)
    private static final String VAMP_GIOVANNI = "200069";       // Ambrogino Giovanni (cap 9, Giovanni, DOM NEC POT THA aus)
    private static final String VAMP_CAITIFF = "200312";        // Dan Murdock (cap 3, Caitiff, aus obf)
    private static final String VAMP_ANARCH_PRE = "200126";     // Appolonius (cap 10, Brujah, Anarch, CEL FOR POT PRE dom)
    private static final String VAMP_SABBAT_ARCH = "200063";    // Alvaro (cap 9, Lasombra, Sabbat, Archbishop, OBT POT dom pre)
    private static final String VAMP_SERAPH = "200165";         // Banjoko (cap 5, Lasombra, Sabbat, Seraph, DOM obt pot)
    private static final String VAMP_OBF = "200074";            // Amisa (cap 8, Ministry, OBF SER pre pro)
    private static final String VAMP_DEM_AUS = "200054";        // Alicia Barrows (cap 9, Malk anti, AUS DEM OBF POT PRE)
    private static final String VAMP_TEM_PRE = "200038";        // Al-Muntathir (cap 8, Sabbat, Black Hand, AUS FOR PRE TEM obf qui)
    private static final String VAMP_PRO_CHI = "200050";        // Alexis Sorokin (cap 8, Ravnos, CEL CHI OBF PRO for)
    private static final String VAMP_MYT = "200172";            // Bartholomew (cap 8, Sabbat, AUS MYT NEC dom obt)
    private static final String VAMP_OBE = "200963";            // Matthias (cap 7, Salubri, AUS FOR OBE nec)
    private static final String VAMP_BB_ILSE = "200628";        // Ilse (cap 6, Blood Brother G2, POT SAN for pro)
    private static final String VAMP_BB_BARRY = "200170";       // Barry (cap 5, Blood Brother G2, ani for pot san vic)
    private static final String VAMP_YOUNG = "200003";          // Aaron Duggan (cap 2, Lasombra, Sabbat)
    private static final String VAMP_MALK = "200012";           // Adelaide Davis (cap 4, Malkavian)
    private static final String VAMP_JUSTICAR = "200095";       // Angus the Unruled (cap 10, Camarilla, Justicar)

    // Helper cards
    private static final String EQUIP_MAGNUM = "100001";        // .44 Magnum (pool 2)
    private static final String LOC_ALAMUT = "100037";          // Alamut (location)
    private static final String CARD_CONTRACT = "101487";       // Priority Contract
    private static final String CARD_ORUN = "101331";           // Orun
    private static final String CARD_GOVERN = "100845";         // Govern the Unaligned

    private static final List<String> ALL_52_IDS = List.of(
            // Part 1 (20)
            "100002", "100004", "100057", "100072", "100173", "100191", "100194", "100263", "100300", "100313",
            "100318", "100336", "100413", "100430", "100514", "100531", "100587", "100603", "100666", "100673",
            // Part 2 (22)
            "100733", "100735", "100889", "100896", "100917", "100931", "100952", "101016", "101034", "101161",
            "101176", "101185", "101212", "101357", "101446", "101474", "101489", "101509", "101510", "101549",
            "101574", "101579",
            // Part 3 (10)
            "100030", "101604", "101625", "101688", "101690", "101722", "101755", "101831", "101895", "102122");

    private static boolean isLocked(CardView v) {
        return v.optionalBoolean(Attributes.LOCKED, false);
    }

    @Test
    void all52Wave20ActionCardsAreRegisteredWithRealDefinitions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_52_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 20 card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    @Test
    void part1All20ActionCards() {
        // 1. 419 Operation (100002): Osebo puts in play
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView osebo = t1.spawnVampire(t1.alice(), VAMP_OSEBO, 5);
        CardView op = t1.spawnHandCard(t1.alice(), "100002");
        t1.enterMinionPhase(t1.alice());
        t1.playCardAction(t1.alice(), op, 0, osebo);
        t1.resolveCurrentActionUnblocked();
        assertThat(op.region()).isEqualTo(Region.IN_PLAY);

        // 2. Abactor (100004): hunts for +5 blood and starts blood hunt referendum
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView v2 = t2.spawnVampire(t2.alice(), VAMP_OSEBO, 1);
        CardView ab = t2.spawnHandCard(t2.alice(), "100004");
        t2.enterMinionPhase(t2.alice());
        t2.playCardAction(t2.alice(), ab, 0, v2);
        t2.resolveCurrentActionUnblocked();
        assertThat(v2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(t2.game().view().currentReferendum()).isPresent();

        // 3. Anarch Secession (100057): titled non-Anarch becomes Anarch
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView arch3 = t3.spawnVampire(t3.alice(), VAMP_SABBAT_ARCH, 5);
        CardView as = t3.spawnHandCard(t3.alice(), "100057");
        t3.enterMinionPhase(t3.alice());
        t3.playCardAction(t3.alice(), as, 0, arch3);
        t3.resolveCurrentActionUnblocked();
        assertThat(arch3.optionalEnum(Attributes.SECT, Sect.class)).contains(Sect.ANARCH);

        // 4. Anonymous Freight (100072): equips non-location equipment from hand at +3 stealth
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView v4 = t4.spawnVampire(t4.alice(), VAMP_OSEBO, 5);
        CardView eq4 = t4.spawnHandCard(t4.alice(), EQUIP_MAGNUM);
        CardView af = t4.spawnHandCard(t4.alice(), "100072");
        t4.enterMinionPhase(t4.alice());
        t4.playCardAction(t4.alice(), af, 0, v4, Arg.of(Attributes.TARGET_CARD, eq4.id()));
        t4.resolveCurrentActionUnblocked();
        assertThat(eq4.region()).isEqualTo(Region.IN_PLAY);
        assertThat(eq4.attachedToId()).contains(v4.id());

        // 5. Blackmail (100173) [obf]: locks ready target vampire
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView obf5 = t5.spawnVampire(t5.alice(), VAMP_OBF, 5);
        CardView target5 = t5.spawnVampire(t5.bob(), VAMP_MALK, 4);
        CardView bm = t5.spawnHandCard(t5.alice(), "100173");
        t5.enterMinionPhase(t5.alice());
        t5.playCardAction(t5.alice(), bm, 0, obf5, Arg.of(Attributes.TARGET_MINION, target5.id()));
        t5.resolveCurrentActionUnblocked();
        assertThat(isLocked(target5)).isTrue();

        // 6. Blithe Acceptance (100191) [obf]: attaches +1 stealth
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView obf6 = t6.spawnVampire(t6.alice(), VAMP_OBF, 5);
        CardView ba = t6.spawnHandCard(t6.alice(), "100191");
        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), ba, 0, obf6);
        t6.resolveCurrentActionUnblocked();
        assertThat(ba.attachedToId()).contains(obf6.id());
        assertThat(obf6.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);

        // 7. Blood Bond (100194): attaches to target vampire
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView v7 = t7.spawnVampire(t7.alice(), VAMP_OBF, 5);
        CardView target7 = t7.spawnVampire(t7.bob(), VAMP_MALK, 4);
        CardView bb = t7.spawnHandCard(t7.alice(), "100194");
        t7.enterMinionPhase(t7.alice());
        t7.playCardAction(t7.alice(), bb, 0, v7, Arg.of(Attributes.TARGET_MINION, target7.id()));
        t7.resolveCurrentActionUnblocked();
        assertThat(bb.attachedToId()).contains(target7.id());

        // 8. Brutal Influence (100263) [pot]: bleed +1 (+1 per locked Orun)
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView pot8 = t8.spawnVampire(t8.alice(), VAMP_OSEBO, 5);
        int baseBleed8 = pot8.integerValue(Attributes.BLEED_AMOUNT, 1).value();
        t8.attachInPlayCard(t8.alice(), pot8, CARD_ORUN);
        CardView bi = t8.spawnHandCard(t8.alice(), "100263");
        int bobPool8 = t8.bob().pool();
        t8.enterMinionPhase(t8.alice());
        t8.playCardAction(t8.alice(), bi, 0, pot8, Arg.of(Attributes.AMOUNT, "1"));
        t8.resolveCurrentActionUnblocked();
        assertThat(t8.bob().pool()).isEqualTo(bobPool8 - (baseBleed8 + 2));

        // 9. Carrion Coffin (100300) [PRO]: attaches to acting vampire
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView pro9 = t9.spawnVampire(t9.alice(), VAMP_PRO_CHI, 5);
        CardView cc = t9.spawnHandCard(t9.alice(), "100300");
        t9.enterMinionPhase(t9.alice());
        t9.playCardAction(t9.alice(), cc, 1, pro9);
        t9.resolveCurrentActionUnblocked();
        assertThat(cc.attachedToId()).contains(pro9.id());

        // 10. Celestial Harmony (100313) [aus]: reveals prey's hand
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView aus10 = t10.spawnVampire(t10.alice(), VAMP_OSEBO, 5);
        t10.spawnHandCard(t10.bob(), CARD_GOVERN);
        t10.spawnHandCard(t10.bob(), CARD_GOVERN);
        CardView ch = t10.spawnHandCard(t10.alice(), "100313");
        t10.enterMinionPhase(t10.alice());
        t10.playCardAction(t10.alice(), ch, 0, aus10, Arg.of(Attributes.TARGET_PLAYER, t10.bob().id()));
        t10.resolveCurrentActionUnblocked();
        assertThat(ch.region()).isEqualTo(Region.ASH_HEAP);

        // 11. Chair of Hades (100318) [NEC]: removes cap <= 2 vampire from game
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView nec11 = t11.spawnVampire(t11.alice(), VAMP_GIOVANNI, 5);
        CardView young11 = t11.spawnVampire(t11.bob(), VAMP_YOUNG, 2);
        CardView coh = t11.spawnHandCard(t11.alice(), "100318");
        t11.enterMinionPhase(t11.alice());
        t11.playCardAction(t11.alice(), coh, 1, nec11, Arg.of(Attributes.TARGET_CARD, young11.id()));
        t11.resolveCurrentActionUnblocked();
        assertThat(young11.region()).isEqualTo(Region.REMOVED);

        // 12. Cheat the Fates (100336) [TEM]: bleeds and unlocks
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView tem12 = t12.spawnVampire(t12.alice(), VAMP_TEM_PRE, 6);
        CardView ctf = t12.spawnHandCard(t12.alice(), "100336");
        int bobPool12 = t12.bob().pool();
        t12.enterMinionPhase(t12.alice());
        t12.playCardAction(t12.alice(), ctf, 2, tem12);
        t12.resolveCurrentActionUnblocked();
        assertThat(t12.bob().pool()).isLessThan(bobPool12);
        assertThat(isLocked(tem12)).isFalse();

        // 13. Consecration Rites (100413): Sabbat titled attaches to controlled location
        CardTestHarness t13 = CardTestHarness.twoPlayer();
        CardView arch13 = t13.spawnVampire(t13.alice(), VAMP_SABBAT_ARCH, 5);
        CardView loc13 = t13.spawnInPlayCard(t13.alice(), LOC_ALAMUT);
        CardView cr = t13.spawnHandCard(t13.alice(), "100413");
        t13.enterMinionPhase(t13.alice());
        t13.playCardAction(t13.alice(), cr, 0, arch13, Arg.of(Attributes.TARGET_CARD, loc13.id()));
        t13.resolveCurrentActionUnblocked();
        assertThat(cr.attachedToId()).contains(loc13.id());

        // 14. Corruption (100430): Ministry adds corruption counter (and optionally steals at threshold)
        CardTestHarness t14 = CardTestHarness.twoPlayer();
        CardView min14 = t14.spawnVampire(t14.alice(), VAMP_OBF, 5);
        CardView victim14 = t14.spawnVampire(t14.bob(), VAMP_YOUNG, 2);
        net.vekn.vtes.effects.standard.MinionActionResolvers.addCorruptionCounter(victim14, t14.alice().id(), 1);
        CardView corr = t14.spawnHandCard(t14.alice(), "100430");
        t14.enterMinionPhase(t14.alice());
        t14.playCardAction(t14.alice(), corr, 0, min14, Arg.of(Attributes.TARGET_MINION, victim14.id()));
        t14.resolveCurrentActionUnblocked();
        t14.provideArg(t14.alice(), Attributes.OPTION, "STEAL");
        assertThat(victim14.controllerId()).isEqualTo(t14.alice().id());

        // 15. Deep Cover Agent (100514): Seraph attaches to younger ready vampire
        CardTestHarness t15 = CardTestHarness.twoPlayer();
        CardView seraph15 = t15.spawnVampire(t15.alice(), VAMP_SERAPH, 5);
        CardView young15 = t15.spawnVampire(t15.bob(), VAMP_YOUNG, 2);
        CardView dca = t15.spawnHandCard(t15.alice(), "100514");
        t15.enterMinionPhase(t15.alice());
        t15.playCardAction(t15.alice(), dca, 0, seraph15, Arg.of(Attributes.TARGET_MINION, young15.id()));
        t15.resolveCurrentActionUnblocked();
        assertThat(dca.attachedToId()).contains(young15.id());

        // 16. Destructive Secrets (100531): Nosferatu marks target cannot block Nosferatu until EOT
        CardTestHarness t16 = CardTestHarness.twoPlayer();
        CardView nos16 = t16.spawnVampire(t16.alice(), VAMP_NOS6, 5);
        CardView target16 = t16.spawnVampire(t16.bob(), VAMP_MALK, 4);
        CardView ds = t16.spawnHandCard(t16.alice(), "100531");
        t16.enterMinionPhase(t16.alice());
        t16.playCardAction(t16.alice(), ds, 0, nos16, Arg.of(Attributes.TARGET_MINION, target16.id()));
        t16.resolveCurrentActionUnblocked();
        assertThat(target16.optionalString(Attributes.CANNOT_BLOCK_CLAN_EOT)).contains("Nosferatu");

        // 17. Dream World (100587) [PRE]: puts in play granting +1 bleed to all minions
        CardTestHarness t17 = CardTestHarness.twoPlayer();
        CardView pre17 = t17.spawnVampire(t17.alice(), VAMP_TEM_PRE, 5);
        int baseBleed17 = pre17.integerValue(Attributes.BLEED_AMOUNT, 1).value();
        CardView dw = t17.spawnHandCard(t17.alice(), "100587");
        t17.enterMinionPhase(t17.alice());
        t17.playCardAction(t17.alice(), dw, 1, pre17);
        t17.resolveCurrentActionUnblocked();
        assertThat(dw.region()).isEqualTo(Region.IN_PLAY);
        assertThat(pre17.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(baseBleed17 + 1);

        // 18. Earth-Feeder (100603): Laibon hunts & attaches
        CardTestHarness t18 = CardTestHarness.twoPlayer();
        CardView laibon18 = t18.spawnVampire(t18.alice(), VAMP_OSEBO, 2);
        CardView ef = t18.spawnHandCard(t18.alice(), "100603");
        t18.enterMinionPhase(t18.alice());
        t18.playCardAction(t18.alice(), ef, 0, laibon18);
        t18.resolveCurrentActionUnblocked();
        assertThat(laibon18.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(ef.attachedToId()).contains(laibon18.id());

        // 19. Eternal Vigilance (100666): Sabbat titled attaches to self
        CardTestHarness t19 = CardTestHarness.twoPlayer();
        CardView arch19 = t19.spawnVampire(t19.alice(), VAMP_SABBAT_ARCH, 5);
        CardView ev = t19.spawnHandCard(t19.alice(), "100666");
        t19.enterMinionPhase(t19.alice());
        t19.playCardAction(t19.alice(), ev, 0, arch19);
        t19.resolveCurrentActionUnblocked();
        assertThat(ev.attachedToId()).contains(arch19.id());

        // 20. Exile (100673) [pre]: locks younger vampire and unlocks acting vampire
        CardTestHarness t20 = CardTestHarness.twoPlayer();
        CardView pre20 = t20.spawnVampire(t20.alice(), VAMP_TEM_PRE, 5);
        CardView young20 = t20.spawnVampire(t20.bob(), VAMP_YOUNG, 2);
        CardView ex = t20.spawnHandCard(t20.alice(), "100673");
        t20.enterMinionPhase(t20.alice());
        t20.playCardAction(t20.alice(), ex, 0, pre20, Arg.of(Attributes.TARGET_MINION, young20.id()));
        t20.resolveCurrentActionUnblocked();
        assertThat(isLocked(young20)).isTrue();
        assertThat(isLocked(pre20)).isFalse();
    }

    @Test
    void part2All22ActionCards() {
        // 21. Fire Dance (100733): attaches to Sabbat vampire
        CardTestHarness t21 = CardTestHarness.twoPlayer();
        CardView arch21 = t21.spawnVampire(t21.alice(), VAMP_SABBAT_ARCH, 5);
        CardView fd = t21.spawnHandCard(t21.alice(), "100733");
        t21.enterMinionPhase(t21.alice());
        t21.playCardAction(t21.alice(), fd, 0, arch21, Arg.of(Attributes.TARGET_MINION, arch21.id()));
        t21.resolveCurrentActionUnblocked();
        assertThat(fd.attachedToId()).contains(arch21.id());

        // 22. Fire on the Mountain (100735): Laibon diablerizes locked torpor vamp & starts blood hunt
        CardTestHarness t22 = CardTestHarness.twoPlayer();
        CardView l22 = t22.spawnVampire(t22.alice(), VAMP_OSEBO, 5);
        CardView torp22 = t22.spawnVampire(t22.bob(), VAMP_YOUNG, 2);
        torp22.moveTo(Region.TORPOR);
        torp22.set(Attributes.LOCKED, true);
        t22.game().reconcile();
        CardView fotm = t22.spawnHandCard(t22.alice(), "100735");
        t22.enterMinionPhase(t22.alice());
        t22.playCardAction(t22.alice(), fotm, 0, l22, Arg.of(Attributes.TARGET_MINION, torp22.id()));
        t22.resolveCurrentActionUnblocked();
        t22.game().handleAllEvents();
        assertThat(torp22.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t22.game().view().currentReferendum()).isPresent();

        // 23. Harvest Rites (100889): Sabbat attaches to self
        CardTestHarness t23 = CardTestHarness.twoPlayer();
        CardView sab23 = t23.spawnVampire(t23.alice(), VAMP_SABBAT_ARCH, 5);
        CardView hr = t23.spawnHandCard(t23.alice(), "100889");
        t23.enterMinionPhase(t23.alice());
        t23.playCardAction(t23.alice(), hr, 0, sab23);
        t23.resolveCurrentActionUnblocked();
        assertThat(hr.attachedToId()).contains(sab23.id());

        // 24. Haven Hunting (100896): Anarch puts in play
        CardTestHarness t24 = CardTestHarness.twoPlayer();
        CardView an24 = t24.spawnVampire(t24.alice(), VAMP_ANARCH_PRE, 5);
        CardView hh = t24.spawnHandCard(t24.alice(), "100896");
        t24.enterMinionPhase(t24.alice());
        t24.playCardAction(t24.alice(), hh, 0, an24);
        t24.resolveCurrentActionUnblocked();
        assertThat(hh.region()).isEqualTo(Region.IN_PLAY);

        // 25. Hidden Pathways (100917) [OBF]: puts in play
        CardTestHarness t25 = CardTestHarness.twoPlayer();
        CardView obf25 = t25.spawnVampire(t25.alice(), VAMP_OBF, 5);
        CardView hp = t25.spawnHandCard(t25.alice(), "100917");
        t25.enterMinionPhase(t25.alice());
        t25.playCardAction(t25.alice(), hp, 1, obf25);
        t25.resolveCurrentActionUnblocked();
        assertThat(hp.region()).isEqualTo(Region.IN_PLAY);

        // 26. Hive Mind (100931) [san]: unlocks acting BB and same-circle BB (Torrance: Ilse + Karl)
        CardTestHarness t26 = CardTestHarness.twoPlayer();
        CardView ilse26 = t26.spawnVampire(t26.alice(), VAMP_BB_ILSE, 5);
        CardView karl26 = t26.spawnVampire(t26.alice(), "200755", 5);
        karl26.set(Attributes.LOCKED, true);
        CardView hm = t26.spawnHandCard(t26.alice(), "100931");
        t26.enterMinionPhase(t26.alice());
        t26.playCardAction(t26.alice(), hm, 0, ilse26, Arg.of(Attributes.TARGET_MINION, karl26.id()));
        t26.resolveCurrentActionUnblocked();
        assertThat(isLocked(ilse26)).isFalse();
        assertThat(isLocked(karl26)).isFalse();

        // 27. Illegalism (100952) [cel][pre]: Anarch bleeds +1 and unlocks
        CardTestHarness t27 = CardTestHarness.twoPlayer();
        CardView an27 = t27.spawnVampire(t27.alice(), VAMP_ANARCH_PRE, 5);
        CardView ill = t27.spawnHandCard(t27.alice(), "100952");
        int bobPool27 = t27.bob().pool();
        t27.enterMinionPhase(t27.alice());
        t27.playCardAction(t27.alice(), ill, 0, an27, Arg.of(Attributes.EFFECT_DISCIPLINES, "cel,pre")); // cel + pre
        t27.resolveCurrentActionUnblocked();
        assertThat(t27.bob().pool()).isLessThan(bobPool27);
        assertThat(isLocked(an27)).isFalse();

        // 28. Jack of Both Sides (101016): equips equipment from hand at -1 pool cost
        CardTestHarness t28 = CardTestHarness.twoPlayer();
        CardView v28 = t28.spawnVampire(t28.alice(), VAMP_OSEBO, 5);
        CardView eq28 = t28.spawnHandCard(t28.alice(), EQUIP_MAGNUM);
        CardView jobs = t28.spawnHandCard(t28.alice(), "101016");
        int poolBefore28 = t28.alice().pool();
        t28.enterMinionPhase(t28.alice());
        t28.playCardAction(t28.alice(), jobs, 0, v28, Arg.of(Attributes.TARGET_CARD, eq28.id()));
        t28.resolveCurrentActionUnblocked();
        assertThat(eq28.attachedToId()).contains(v28.id());
        assertThat(t28.alice().pool()).isEqualTo(poolBefore28 - 1);

        // 29. Kaymakli Barrier (101034): attaches to younger ready vampire
        CardTestHarness t29 = CardTestHarness.twoPlayer();
        CardView v29 = t29.spawnVampire(t29.alice(), VAMP_OSEBO, 5);
        CardView y29 = t29.spawnVampire(t29.bob(), VAMP_YOUNG, 2);
        CardView kb = t29.spawnHandCard(t29.alice(), "101034");
        t29.enterMinionPhase(t29.alice());
        t29.playCardAction(t29.alice(), kb, 0, v29, Arg.of(Attributes.TARGET_MINION, y29.id()));
        t29.resolveCurrentActionUnblocked();
        assertThat(kb.attachedToId()).contains(y29.id());

        // 30. Mantle of the Bestial Majesty (101161) [PRO]: unlocks and +1 strength
        CardTestHarness t30 = CardTestHarness.twoPlayer();
        CardView pro30 = t30.spawnVampire(t30.alice(), VAMP_PRO_CHI, 5);
        int strBefore30 = pro30.integerValue(Attributes.STRENGTH, 1).value();
        CardView mbm = t30.spawnHandCard(t30.alice(), "101161");
        t30.enterMinionPhase(t30.alice());
        t30.playCardAction(t30.alice(), mbm, 1, pro30);
        t30.resolveCurrentActionUnblocked();
        assertThat(isLocked(pro30)).isFalse();
        assertThat(pro30.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(strBefore30 + 1);

        // 31. Masai Blood Milk (101176): Laibon attaches to self
        CardTestHarness t31 = CardTestHarness.twoPlayer();
        CardView l31 = t31.spawnVampire(t31.alice(), VAMP_OSEBO, 5);
        CardView mbmilk = t31.spawnHandCard(t31.alice(), "101176");
        t31.enterMinionPhase(t31.alice());
        t31.playCardAction(t31.alice(), mbmilk, 0, l31);
        t31.resolveCurrentActionUnblocked();
        assertThat(mbmilk.attachedToId()).contains(l31.id());

        // 32. Mass Reality (101185) [CHI]: puts in play at superior effect level (+2 weapon strike damage)
        CardTestHarness t32 = CardTestHarness.twoPlayer();
        CardView chi32 = t32.spawnVampire(t32.alice(), VAMP_PRO_CHI, 5);
        CardView mr = t32.spawnHandCard(t32.alice(), "101185");
        t32.enterMinionPhase(t32.alice());
        t32.playCardAction(t32.alice(), mr, 1, chi32);
        t32.resolveCurrentActionUnblocked();
        assertThat(mr.region()).isEqualTo(Region.IN_PLAY);
        assertThat(mr.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);

        // 33. Mind of a Child (101212) [DEM]: attaches -1 capacity
        CardTestHarness t33 = CardTestHarness.twoPlayer();
        CardView dem33 = t33.spawnVampire(t33.alice(), VAMP_DEM_AUS, 6);
        CardView victim33 = t33.spawnVampire(t33.bob(), VAMP_MALK, 4);
        int capBefore33 = victim33.integerValue(Attributes.CAPACITY, 0).value();
        CardView moc = t33.spawnHandCard(t33.alice(), "101212");
        t33.enterMinionPhase(t33.alice());
        t33.playCardAction(t33.alice(), moc, 1, dem33, Arg.of(Attributes.TARGET_MINION, victim33.id()));
        t33.resolveCurrentActionUnblocked();
        assertThat(victim33.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(capBefore33 - 1);

        // 34. Patagia (101357): Nosferatu attaches to self
        CardTestHarness t34 = CardTestHarness.twoPlayer();
        CardView nos34 = t34.spawnVampire(t34.alice(), VAMP_NOS6, 5);
        CardView pat = t34.spawnHandCard(t34.alice(), "101357");
        t34.enterMinionPhase(t34.alice());
        t34.playCardAction(t34.alice(), pat, 0, nos34);
        t34.resolveCurrentActionUnblocked();
        assertThat(pat.attachedToId()).contains(nos34.id());

        // 35. Praetorian Backer (101446): Seraph attaches to non-BH Sabbat cap > 6 -> Cardinal
        CardTestHarness t35 = CardTestHarness.twoPlayer();
        CardView seraph35 = t35.spawnVampire(t35.alice(), VAMP_SERAPH, 5);
        CardView sab35 = t35.spawnVampire(t35.alice(), VAMP_MYT, 5);
        CardView pb = t35.spawnHandCard(t35.alice(), "101446");
        t35.enterMinionPhase(t35.alice());
        t35.playCardAction(t35.alice(), pb, 0, seraph35, Arg.of(Attributes.TARGET_MINION, sab35.id()));
        t35.resolveCurrentActionUnblocked();
        assertThat(sab35.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.CARDINAL);

        // 36. Precision (101474) [CEL]: names a card, discards prey's copy, and prompts to burn 1 blood + 1 prey pool
        CardTestHarness t36 = CardTestHarness.twoPlayer();
        CardView cel36 = t36.spawnVampire(t36.alice(), VAMP_OSEBO, 5);
        CardView preyCard36 = t36.spawnHandCard(t36.bob(), CARD_GOVERN);
        CardView prec = t36.spawnHandCard(t36.alice(), "101474");
        int bobPool36 = t36.bob().pool();
        t36.enterMinionPhase(t36.alice());
        t36.playCardAction(t36.alice(), prec, 1, cel36, Arg.of(Attributes.OPTION, "Govern the Unaligned"));
        t36.resolveCurrentActionUnblocked();
        t36.provideArg(t36.alice(), Attributes.OPTION, "BURN");
        assertThat(preyCard36.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t36.bob().pool()).isEqualTo(bobPool36 - 1);

        // 37. Prison of the Mind (101489) [DEM]: attaches -1 stealth, -2 intercept
        CardTestHarness t37 = CardTestHarness.twoPlayer();
        CardView dem37 = t37.spawnVampire(t37.alice(), VAMP_DEM_AUS, 6);
        CardView v37 = t37.spawnVampire(t37.bob(), VAMP_MALK, 4);
        CardView potm = t37.spawnHandCard(t37.alice(), "101489");
        t37.enterMinionPhase(t37.alice());
        t37.playCardAction(t37.alice(), potm, 1, dem37, Arg.of(Attributes.TARGET_MINION, v37.id()));
        t37.resolveCurrentActionUnblocked();
        assertThat(potm.region()).isEqualTo(Region.IN_PLAY);
        assertThat(potm.attachedToId()).contains(v37.id());
        assertThat(v37.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);
        assertThat(v37.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(-2);

        // 38. Psychic Projection (101509) [AUS]: puts in play +1 intercept for all minions
        CardTestHarness t38 = CardTestHarness.twoPlayer();
        CardView aus38 = t38.spawnVampire(t38.alice(), VAMP_OSEBO, 5);
        CardView pp = t38.spawnHandCard(t38.alice(), "101509");
        t38.enterMinionPhase(t38.alice());
        t38.playCardAction(t38.alice(), pp, 1, aus38);
        t38.resolveCurrentActionUnblocked();
        assertThat(aus38.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        // 39. Psychic Veil (101510) [OBF]: resolves to ash heap and grants +1 stealth to all minions this turn
        CardTestHarness t39 = CardTestHarness.twoPlayer();
        CardView obf39 = t39.spawnVampire(t39.alice(), VAMP_OBF, 5);
        CardView pv = t39.spawnHandCard(t39.alice(), "101510");
        t39.enterMinionPhase(t39.alice());
        t39.playCardAction(t39.alice(), pv, 1, obf39);
        t39.resolveCurrentActionUnblocked();
        assertThat(pv.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t39.alice().optionalInteger(Attributes.PLAYER_MINIONS_STEALTH_THIS_TURN, 0)).isEqualTo(1);

        // 40. Rave (101549): moves blood and equipment to another ready vampire you control at resolution
        CardTestHarness t40 = CardTestHarness.twoPlayer();
        CardView a40 = t40.spawnVampire(t40.alice(), VAMP_OSEBO, 5);
        CardView b40 = t40.spawnVampire(t40.alice(), VAMP_MALK, 1);
        CardView eq40 = t40.attachInPlayCard(t40.alice(), a40, EQUIP_MAGNUM);
        CardView rave = t40.spawnHandCard(t40.alice(), "101549");
        t40.enterMinionPhase(t40.alice());
        t40.playCardAction(t40.alice(), rave, 0, a40);
        t40.resolveCurrentActionUnblocked();
        // Move 2 blood
        t40.provideArg(t40.alice(), Attributes.OPTION, "MOVE_BLOOD");
        t40.provideArg(t40.alice(), Attributes.TARGET_MINION, b40.id());
        t40.provideArg(t40.alice(), Attributes.AMOUNT, "2");
        t40.provideArg(t40.alice(), Attributes.TARGET_CARD, "");
        // Move equipment
        t40.provideArg(t40.alice(), Attributes.OPTION, "MOVE_EQUIPMENT");
        t40.provideArg(t40.alice(), Attributes.TARGET_MINION, b40.id());
        t40.provideArg(t40.alice(), Attributes.AMOUNT, "0");
        t40.provideArg(t40.alice(), Attributes.TARGET_CARD, eq40.id());
        // Finish
        t40.provideArg(t40.alice(), Attributes.OPTION, "DONE");
        t40.provideArg(t40.alice(), Attributes.TARGET_MINION, "");
        t40.provideArg(t40.alice(), Attributes.AMOUNT, "0");
        t40.provideArg(t40.alice(), Attributes.TARGET_CARD, "");
        assertThat(b40.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(eq40.attachedToId()).contains(b40.id());

        // 41. Red List (101574): titled vampire marks younger vampire Red List
        CardTestHarness t41 = CardTestHarness.twoPlayer();
        CardView just41 = t41.spawnVampire(t41.alice(), VAMP_JUSTICAR, 6);
        CardView y41 = t41.spawnVampire(t41.bob(), VAMP_YOUNG, 2);
        CardView rl = t41.spawnHandCard(t41.alice(), "101574");
        t41.enterMinionPhase(t41.alice());
        t41.playCardAction(t41.alice(), rl, 0, just41, Arg.of(Attributes.TARGET_MINION, y41.id()));
        t41.resolveCurrentActionUnblocked();
        assertThat(y41.booleanValue(Card.RED_LIST, false).value()).isTrue();

        // 42. Redistribution (101579) [SAN]: gains 1 blood and unlocks acting Blood Brother
        CardTestHarness t42 = CardTestHarness.twoPlayer();
        CardView ilse42 = t42.spawnVampire(t42.alice(), VAMP_BB_ILSE, 3);
        CardView red = t42.spawnHandCard(t42.alice(), "101579");
        t42.enterMinionPhase(t42.alice());
        t42.playCardAction(t42.alice(), red, 1, ilse42);
        t42.resolveCurrentActionUnblocked();
        assertThat(ilse42.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(isLocked(ilse42)).isFalse();
    }

    @Test
    void part3All10ActionCards() {
        // 43. The Ailing Spirit (100030) [OBE]: takes control of Malkavian
        CardTestHarness t43 = CardTestHarness.twoPlayer();
        CardView obe43 = t43.spawnVampire(t43.alice(), VAMP_OBE, 5);
        CardView malk43 = t43.spawnVampire(t43.bob(), VAMP_MALK, 4);
        CardView tas = t43.spawnHandCard(t43.alice(), "100030");
        t43.enterMinionPhase(t43.alice());
        t43.playCardAction(t43.alice(), tas, 2, obe43, Arg.of(Attributes.TARGET_MINION, malk43.id()));
        t43.resolveCurrentActionUnblocked();
        assertThat(malk43.controllerId()).isEqualTo(t43.alice().id());

        // 44. Repair the Undead Flesh (101604) [FOR]: attaches at superior (2-blood mend rate)
        CardTestHarness t44 = CardTestHarness.twoPlayer();
        CardView for44 = t44.spawnVampire(t44.alice(), VAMP_OBE, 5);
        CardView ruf = t44.spawnHandCard(t44.alice(), "101604");
        t44.enterMinionPhase(t44.alice());
        t44.playCardAction(t44.alice(), ruf, 1, for44);
        t44.resolveCurrentActionUnblocked();
        assertThat(ruf.attachedToId()).contains(for44.id());
        assertThat(ruf.optionalString(Attributes.EFFECT_LEVEL)).contains(Attributes.EFFECT_LEVEL_SUPERIOR);

        // 45. Revelation of the Sire (101625): younger Caitiff joins actor's clan via AttributeEffect and gains +1 cap
        CardTestHarness t45 = CardTestHarness.twoPlayer();
        CardView sire45 = t45.spawnVampire(t45.alice(), VAMP_OSEBO, 5);
        CardView cait45 = t45.spawnVampire(t45.alice(), VAMP_CAITIFF, 2);
        int capBefore45 = cait45.integerValue(Attributes.CAPACITY, 0).value();
        CardView ros = t45.spawnHandCard(t45.alice(), "101625");
        t45.enterMinionPhase(t45.alice());
        t45.playCardAction(t45.alice(), ros, 0, sire45, Arg.of(Attributes.TARGET_MINION, cait45.id()));
        t45.resolveCurrentActionUnblocked();
        assertThat(cait45.value(Attributes.CLAN).value()).isEqualTo("Osebo");
        assertThat(cait45.integerValue(Attributes.CAPACITY, 0).value()).isEqualTo(capBefore45 + 1);

        // 46. Scarlet Lore (101688) [nec]: moves minion card from ash heap to top of library
        CardTestHarness t46 = CardTestHarness.twoPlayer();
        CardView nec46 = t46.spawnVampire(t46.alice(), VAMP_GIOVANNI, 5);
        for (int i = 0; i < 6; i++) {
            t46.spawnHandCard(t46.alice(), CARD_GOVERN);
        }
        CardView ashCard46 = t46.spawnAshHeapCard(t46.alice(), CARD_GOVERN);
        CardView sl = t46.spawnHandCard(t46.alice(), "101688");
        t46.enterMinionPhase(t46.alice());
        t46.playCardAction(t46.alice(), sl, 0, nec46, Arg.of(Attributes.TARGET_CARD, ashCard46.id()));
        t46.resolveCurrentActionUnblocked();
        assertThat(ashCard46.region()).isEqualTo(Region.LIBRARY);

        // 47. SchreckNET (101690): Nosferatu cap >= 6 puts in play and unlocks
        CardTestHarness t47 = CardTestHarness.twoPlayer();
        CardView nos47 = t47.spawnVampire(t47.alice(), VAMP_NOS6, 5);
        CardView sn = t47.spawnHandCard(t47.alice(), "101690");
        t47.enterMinionPhase(t47.alice());
        t47.playCardAction(t47.alice(), sn, 0, nos47);
        t47.resolveCurrentActionUnblocked();
        assertThat(sn.region()).isEqualTo(Region.IN_PLAY);
        assertThat(isLocked(nos47)).isFalse();

        // 48. Sensory Overload (101722) [chi]: attaches & prohibits actions
        CardTestHarness t48 = CardTestHarness.twoPlayer();
        CardView chi48 = t48.spawnVampire(t48.alice(), VAMP_PRO_CHI, 5);
        CardView target48 = t48.spawnVampire(t48.bob(), VAMP_MALK, 4);
        CardView so = t48.spawnHandCard(t48.alice(), "101722");
        t48.enterMinionPhase(t48.alice());
        t48.playCardAction(t48.alice(), so, 0, chi48, Arg.of(Attributes.TARGET_MINION, target48.id()));
        t48.resolveCurrentActionUnblocked();
        assertThat(so.attachedToId()).contains(target48.id());
        assertThat(target48.booleanValue(Attributes.CANNOT_ACT, false).value()).isTrue();
        assertThat(target48.booleanValue(Attributes.CANNOT_BLOCK, false).value()).isTrue();

        // 49. Shared Nightmare (101755) [chi]: marks prey's younger vampire cannot block or vote
        CardTestHarness t49 = CardTestHarness.twoPlayer();
        CardView chi49 = t49.spawnVampire(t49.alice(), VAMP_PRO_CHI, 6);
        CardView y49 = t49.spawnVampire(t49.bob(), VAMP_YOUNG, 2);
        CardView shn = t49.spawnHandCard(t49.alice(), "101755");
        t49.enterMinionPhase(t49.alice());
        t49.playCardAction(t49.alice(), shn, 0, chi49, Arg.of(Attributes.TARGET_MINIONS, y49.id()));
        t49.resolveCurrentActionUnblocked();
        assertThat(net.vekn.vtes.effects.TimedMinionRestrictions.hasRestriction(
                y49, net.vekn.vtes.enums.MinionRestriction.CANNOT_BLOCK)).isTrue();

        // 50. Soul Feasting (101831) [NEC]: hunts for +2 blood
        CardTestHarness t50 = CardTestHarness.twoPlayer();
        CardView nec50 = t50.spawnVampire(t50.alice(), VAMP_GIOVANNI, 2);
        CardView sf = t50.spawnHandCard(t50.alice(), "101831");
        t50.enterMinionPhase(t50.alice());
        t50.playCardAction(t50.alice(), sf, 1, nec50, Arg.of(Attributes.TARGET_CARD, ""));
        t50.resolveCurrentActionUnblocked();
        assertThat(nec50.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // 51. Sudario Refraction (101895): Giovanni moves 3 library cards from ash heap to top of library
        CardTestHarness t51 = CardTestHarness.twoPlayer();
        CardView gio51 = t51.spawnVampire(t51.alice(), VAMP_GIOVANNI, 5);
        for (int i = 0; i < 6; i++) {
            t51.spawnHandCard(t51.alice(), CARD_GOVERN);
        }
        CardView ashCard51 = t51.spawnAshHeapCard(t51.alice(), CARD_GOVERN);
        CardView ashCard51b = t51.spawnAshHeapCard(t51.alice(), CARD_GOVERN);
        CardView ashCard51c = t51.spawnAshHeapCard(t51.alice(), CARD_GOVERN);
        // Spawn a card in library so [LSJ 20080612-2] empty-library refill doesn't draw before the 3 discards
        t51.spawnLibraryCard(t51.alice(), CARD_GOVERN);
        CardView sr = t51.spawnHandCard(t51.alice(), "101895");
        t51.enterMinionPhase(t51.alice());
        t51.playCardAction(t51.alice(), sr, 0, gio51,
                Arg.of(Attributes.TARGET_CARD, ashCard51.id() + "," + ashCard51b.id() + "," + ashCard51c.id()));
        t51.resolveCurrentActionUnblocked();
        // The 3 moved cards were placed on top of library and then drawn back to hand size (replacing the 3 random discards)
        assertThat(t51.alice().hand().size()).isEqualTo(t51.alice().effectiveHandSize());
        assertThat(ashCard51.region()).isIn(Region.LIBRARY, Region.HAND);

        // 52. Violation of Trust (102122): burns contract attached to controlled minion
        CardTestHarness t52 = CardTestHarness.twoPlayer();
        CardView v52 = t52.spawnVampire(t52.alice(), VAMP_OSEBO, 5);
        CardView contract52 = t52.attachInPlayCard(t52.alice(), v52, CARD_CONTRACT);
        CardView vot = t52.spawnHandCard(t52.alice(), "102122");
        t52.enterMinionPhase(t52.alice());
        t52.playCardAction(t52.alice(), vot, 0, v52, Arg.of(Attributes.TARGET_CARD, contract52.id()));
        t52.resolveCurrentActionUnblocked();
        assertThat(contract52.region()).isEqualTo(Region.ASH_HEAP);
    }
}
