package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.enums.ActionOutcome;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 52 Wave 18 Action Modifiers (30) and Reactions (22)
 * implemented in {@code net.vekn.vtes.cards.library.modifier}.
 */
class ModifierReactionWave18Test {

    // Verified test vampires & helper cards
    private static final String VAMP_BANU_QUI = "200035";       // Al-Ashrad (cap 9, QUI AUS THA)
    private static final String VAMP_YOUNG = "200003";          // Aaron Duggan (cap 2, Lasombra, Sabbat)
    private static final String VAMP_BB_1 = "200628";           // Ilse (cap 6, Blood Brother, Torrance Circle, POT SAN)
    private static final String VAMP_BB_2 = "200652";           // Jack (cap 5, Blood Brother, Torrance Circle, cel for pot san)
    private static final String VAMP_SERAPH = "200165";         // Banjoko (cap 5, Sabbat, Seraph, DOM obt)
    private static final String VAMP_ANARCH_PRO = "201499";     // Zack North (cap 6, Anarch, ANI PRO for pot)
    private static final String VAMP_ANARCH_DEM = "201121";     // Philip van Vermeer IV (cap 7, Anarch, AUS DEM OBF dom)
    private static final String VAMP_ANARCH_AUS = "200314";     // Dancin' Dana (cap 6, Anarch, AUS CEL dom obf)
    private static final String VAMP_NOS_OBF = "200022";        // Agrippina (cap 4, Nosferatu, OBF)
    private static final String VAMP_ABO = "200957";            // Matata (cap 9, Laibon, ABO ANI FOR aus cel obf)
    private static final String VAMP_TEM_AUS = "200038";        // Al-Muntathir (cap 8, Sabbat, Black Hand, AUS FOR PRE TEM obf qui)
    private static final String VAMP_MYT = "200172";            // Bartholomew (cap 8, Sabbat, AUS MYT NEC dom obt)
    private static final String VAMP_VAL = "200014";            // Adonai (cap 7, Salubri anti, AUS VAL for)
    private static final String VAMP_OBE_AUS = "200963";        // Matthias (cap 7, Salubri, AUS FOR OBE nec)
    private static final String VAMP_CHI_AUS = "200578";        // Hazimel (cap 11, Ravnos, ANI AUS CHI FOR POT dem)
    private static final String VAMP_DAI_BAALI = "200597";      // High Priest Angra Mainyu (cap 8, Baali, infernal, dem ser DAI OBF PRE)
    private static final String VAMP_GURUHI = "200448";         // Eze (cap 11, Guruhi, Laibon, ANI NEC POT PRE THA aus)
    private static final String VAMP_VENTRUE_ANTI = "200198";   // Billy (cap 5, Ventrue antitribu, Sabbat, AUS dom for)
    private static final String VAMP_MINISTRY_OBF = "200074";   // Amisa (cap 8, Ministry, OBF SER pre pro)
    private static final String VAMP_JUSTICAR = "200095";       // Angus the Unruled (cap 10, Camarilla, Justicar)
    private static final String VAMP_OBT = "200070";            // Ambrosio Luis Moncada (cap 10, Lasombra, OBT)

    private static final String ALLY_BRIGITTE = "100254";       // Brigitte Gebauer (ally)
    private static final String EQUIP_VEHICLE = "100045";       // Ambulance (vehicle)
    private static final String POL_AU = "100059";              // Anarchist Uprising
    private static final String CARD_GOVERN = "100845";         // Govern the Unaligned

    private static final List<String> ALL_52_IDS = List.of(
            // 30 Action Modifiers
            "100193", "100270", "100352", "100380", "100433", "100446",
            "102376", "100513", "100540", "100571", "100689", "100758",
            "100905", "101001", "101064", "101146", "101177", "101199",
            "101214", "101224", "101286", "101378", "101478", "101505",
            "101511", "101533", "101540", "101572", "101606", "101718",
            // 22 Reactions
            "100118", "100189", "100224", "100293", "100404", "100406",
            "100498", "100690", "100729", "100730", "100835", "100868",
            "100920", "101010", "101130", "101201", "101218", "101227",
            "101477", "101516", "102081", "102129");

    private static boolean isLocked(CardView v) {
        return v.optionalBoolean(Attributes.LOCKED, false);
    }

    @Test
    void all52Wave18CardsAreRegisteredWithRealDefinitions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_52_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 18 card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    // -------------------------------------------------------------------------
    // Action Modifiers (30 cards)
    // -------------------------------------------------------------------------

    @Test
    void actionModifiersBatch1BloodAwakeningToIntoThinAir() {
        // 1. Blood Awakening (100193) [QUI]: fails younger vampire's block attempt
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView banu = t1.spawnVampire(t1.alice(), VAMP_BANU_QUI, 5);
        CardView young = t1.spawnVampire(t1.bob(), VAMP_YOUNG, 2);
        CardView ba = t1.spawnHandCard(t1.alice(), "100193");
        t1.enterMinionPhase(t1.alice());
        ActionView act1 = t1.declareBleed(t1.alice(), banu);
        t1.passActionImpulse(t1.alice());
        t1.declareBlock(t1.bob(), young);
        t1.passActionImpulseTo(t1.alice());
        t1.playCardAction(t1.alice(), ba, 1, banu);
        assertThat(act1.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(act1.blockingMinionId()).isEmpty();

        // 2. Burning Touch (100270) [VAL]: +1 bleed (limited)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView val = t2.spawnVampire(t2.alice(), VAMP_VAL, 5);
        CardView bt = t2.spawnHandCard(t2.alice(), "100270");
        t2.enterMinionPhase(t2.alice());
        ActionView act2 = t2.declareBleed(t2.alice(), val);
        int bleedBefore2 = act2.bleedAmount();
        t2.playCardAction(t2.alice(), bt, 2, val);
        assertThat(act2.bleedAmount()).isEqualTo(bleedBefore2 + 1);

        // 3. Claiming the Body (100352) [SAN]: locks blocker, unlocks acting Blood Brother, ends action
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView bb1 = t3.spawnVampire(t3.alice(), VAMP_BB_1, 5);
        CardView bb2 = t3.spawnVampire(t3.alice(), VAMP_BB_2, 5);
        CardView blocker3 = t3.spawnVampire(t3.bob(), VAMP_YOUNG, 2);
        CardView ctb = t3.spawnHandCard(t3.alice(), "100352");
        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), bb2);
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), blocker3);
        t3.passActionImpulseTo(t3.alice());
        t3.declareBlocked(t3.alice());
        t3.passActionImpulse(t3.bob());
        t3.playCardAction(t3.alice(), ctb, 1, bb1);
        assertThat(isLocked(blocker3)).isTrue();
        assertThat(isLocked(bb2)).isFalse();
        assertThat(t3.game().view().currentAction()).isEmpty();

        // 4. Command (100380) [DOM]: fails blocking ally, locks it, and attaches Command (DOES_NOT_UNLOCK)
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView dom = t4.spawnVampire(t4.alice(), VAMP_SERAPH, 5);
        CardView ally = t4.spawnAlly(t4.bob(), ALLY_BRIGITTE, 2);
        CardView cmd = t4.spawnHandCard(t4.alice(), "100380");
        t4.enterMinionPhase(t4.alice());
        ActionView act4 = t4.declareBleed(t4.alice(), dom);
        t4.passActionImpulse(t4.alice());
        t4.declareBlock(t4.bob(), ally);
        t4.passActionImpulseTo(t4.alice());
        t4.playCardAction(t4.alice(), cmd, 1, dom);
        assertThat(isLocked(ally)).isTrue();
        assertThat(cmd.region()).isEqualTo(Region.IN_PLAY);
        assertThat(cmd.attachedToId()).contains(ally.id());
        assertThat(ally.integerValue(Attributes.DOES_NOT_UNLOCK, 0).value()).isGreaterThan(0);
        assertThat(act4.blockingMinionId()).isEmpty();

        // 5. Council of Seraphim (100433): Sabbat blocker's attempt fails
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView seraph = t5.spawnVampire(t5.alice(), VAMP_SERAPH, 5);
        CardView sabBlocker = t5.spawnVampire(t5.bob(), VAMP_YOUNG, 2);
        CardView cos = t5.spawnHandCard(t5.alice(), "100433");
        t5.enterMinionPhase(t5.alice());
        ActionView act5 = t5.declareBleed(t5.alice(), seraph);
        t5.passActionImpulse(t5.alice());
        t5.declareBlock(t5.bob(), sabBlocker);
        t5.passActionImpulseTo(t5.alice());
        t5.playCardAction(t5.alice(), cos, 0, seraph);
        assertThat(act5.blockingMinionId()).isEmpty();

        // 6. CrimethInc. (100446) [pro]: unlocks acting Anarch after successful Anarch action
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView anPro = t6.spawnVampire(t6.alice(), VAMP_ANARCH_PRO, 5);
        CardView ci = t6.spawnHandCard(t6.alice(), "100446");
        CardView cr = t6.spawnHandCard(t6.alice(), "100416");
        t6.enterMinionPhase(t6.alice());
        t6.playCardAction(t6.alice(), cr, 0, anPro);
        ActionView act6 = t6.game().view().currentAction().orElseThrow();
        act6.set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        act6.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        anPro.set(Attributes.LOCKED, true);
        t6.playCardAction(t6.alice(), ci, 0, anPro);
        assertThat(isLocked(anPro)).isFalse();

        // 7. Deadly Secrets (102376) [obf] +1 bleed; [OBF] abstains vampire during polling
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView nos = t7.spawnVampire(t7.alice(), VAMP_NOS_OBF, 4);
        CardView ds = t7.spawnHandCard(t7.alice(), "102376");
        t7.enterMinionPhase(t7.alice());
        ActionView act7 = t7.declareBleed(t7.alice(), nos);
        t7.playCardAction(t7.alice(), ds, 0, nos);
        assertThat(act7.bleedAmount()).isEqualTo(2);

        // 8. Deed the Heart's Desire (100513) [QUI]: chosen younger vampire cannot block or play reactions
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView banu8 = t8.spawnVampire(t8.alice(), VAMP_BANU_QUI, 5);
        CardView young8 = t8.spawnVampire(t8.bob(), VAMP_YOUNG, 2);
        CardView dhd = t8.spawnHandCard(t8.alice(), "100513");
        t8.enterMinionPhase(t8.alice());
        ActionView act8 = t8.declareBleed(t8.alice(), banu8);
        t8.playCardAction(t8.alice(), dhd, 1, banu8, Arg.of(Attributes.TARGET_MINION, young8.id()));
        assertThat(act8.isBlockingForbidden(young8)).isTrue();

        // 9. Devil-Channel: Throat (100540) [ABO]: fails younger blocker and locks it
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView abo = t9.spawnVampire(t9.alice(), VAMP_ABO, 6);
        CardView young9 = t9.spawnVampire(t9.bob(), VAMP_YOUNG, 2);
        CardView dct = t9.spawnHandCard(t9.alice(), "100540");
        t9.enterMinionPhase(t9.alice());
        ActionView act9 = t9.declareBleed(t9.alice(), abo);
        t9.passActionImpulse(t9.alice());
        t9.declareBlock(t9.bob(), young9);
        t9.passActionImpulseTo(t9.alice());
        t9.playCardAction(t9.alice(), dct, 2, abo);
        assertThat(isLocked(young9)).isTrue();
        assertThat(act9.blockingMinionId()).isEmpty();

        // 10. Domain of Evernight (100571) [obf] +1 stealth & [tem] aggravated vampire combat damage
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView tem = t10.spawnVampire(t10.alice(), VAMP_TEM_AUS, 6);
        CardView doe = t10.spawnHandCard(t10.alice(), "100571");
        t10.enterMinionPhase(t10.alice());
        ActionView act10 = t10.declareBleed(t10.alice(), tem);
        t10.playCardAction(t10.alice(), doe, 1, tem);
        assertThat(act10.optionalBoolean(Attributes.ALL_VAMPIRE_DAMAGE_AGGRAVATED, false)).isTrue();

        // 11. Fae Contortion (100689) [MYT]: +1 stealth
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView myt = t11.spawnVampire(t11.alice(), VAMP_MYT, 5);
        CardView b11 = t11.spawnVampire(t11.bob(), VAMP_YOUNG, 2);
        CardView fc = t11.spawnHandCard(t11.alice(), "100689");
        t11.enterMinionPhase(t11.alice());
        ActionView act11 = t11.declareBleed(t11.alice(), myt);
        t11.passActionImpulse(t11.alice());
        t11.declareBlock(t11.bob(), b11);
        t11.passActionImpulseTo(t11.alice());
        t11.playCardAction(t11.alice(), fc, 3, myt);
        assertThat(act11.stealth()).isEqualTo(1);

        // 12. Force of Personality (100758) [PRE]: non-zombie allies cannot block
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView pre12 = t12.spawnVampire(t12.alice(), VAMP_TEM_AUS, 5);
        CardView ally12 = t12.spawnAlly(t12.bob(), ALLY_BRIGITTE, 2);
        CardView fop = t12.spawnHandCard(t12.alice(), "100758");
        t12.enterMinionPhase(t12.alice());
        ActionView act12 = t12.declareBleed(t12.alice(), pre12);
        t12.playCardAction(t12.alice(), fop, 1, pre12);
        assertThat(act12.isBlockingForbidden(ally12)).isTrue();

        // 13. Heart's Desire (100905) [AUS][CHI]: +2 bleed (limited) & fails younger blocker
        CardTestHarness t13 = CardTestHarness.twoPlayer();
        CardView chi = t13.spawnVampire(t13.alice(), VAMP_CHI_AUS, 6);
        CardView young13 = t13.spawnVampire(t13.bob(), VAMP_YOUNG, 2);
        CardView hd = t13.spawnHandCard(t13.alice(), "100905");
        t13.enterMinionPhase(t13.alice());
        ActionView act13 = t13.declareBleed(t13.alice(), chi);
        int bleedBefore13 = act13.bleedAmount();
        t13.passActionImpulse(t13.alice());
        t13.declareBlock(t13.bob(), young13);
        t13.passActionImpulseTo(t13.alice());
        t13.playCardAction(t13.alice(), hd, 1, chi);
        assertThat(act13.bleedAmount()).isEqualTo(bleedBefore13 + 2);
        assertThat(act13.blockingMinionId()).isEmpty();

        // 14. Into Thin Air (101001) [OBF]: +2 stealth
        CardTestHarness t14 = CardTestHarness.twoPlayer();
        CardView obf14 = t14.spawnVampire(t14.alice(), VAMP_NOS_OBF, 4);
        CardView b14 = t14.spawnVampire(t14.bob(), VAMP_YOUNG, 2);
        CardView ita = t14.spawnHandCard(t14.alice(), "101001");
        t14.enterMinionPhase(t14.alice());
        ActionView act14 = t14.declareBleed(t14.alice(), obf14);
        t14.passActionImpulse(t14.alice());
        t14.declareBlock(t14.bob(), b14);
        t14.passActionImpulseTo(t14.alice());
        t14.playCardAction(t14.alice(), ita, 1, obf14);
        assertThat(act14.stealth()).isEqualTo(2);
    }

    @Test
    void actionModifiersBatch2KnottedCordToSenseTheSin() {
        // 15. Knotted Cord (101064): infernal forces younger vampire to abstain during polling
        CardTestHarness t15 = CardTestHarness.twoPlayer();
        CardView inf = t15.spawnVampire(t15.alice(), VAMP_DAI_BAALI, 5);
        CardView young15 = t15.spawnVampire(t15.bob(), VAMP_YOUNG, 2);
        CardView pol15 = t15.spawnHandCard(t15.alice(), POL_AU);
        CardView kc = t15.spawnHandCard(t15.alice(), "101064");
        t15.enterMinionPhase(t15.alice());
        t15.playAction(t15.alice(), POL_AU, inf, pol15);
        t15.resolveCurrentActionUnblocked();
        ReferendumView ref15 = t15.advanceReferendumTo(ReferendumState.POLLING);
        t15.playCardAction(t15.alice(), kc, 0, inf, Arg.of(Attributes.TARGET_MINION, young15.id()));
        assertThat(ref15.abstainingMinionIds()).contains(young15.id());

        // 16. Make an Example (101146): non-acting Guruhi deals 2 damage to acting Laibon & blocker, ends action
        CardTestHarness t16 = CardTestHarness.twoPlayer();
        CardView guruhi = t16.spawnVampire(t16.alice(), VAMP_GURUHI, 6);
        CardView laibon = t16.spawnVampire(t16.alice(), VAMP_ABO, 5);
        CardView blocker16 = t16.spawnVampire(t16.bob(), VAMP_MYT, 5);
        CardView mae = t16.spawnHandCard(t16.alice(), "101146");
        t16.enterMinionPhase(t16.alice());
        t16.declareBleed(t16.alice(), laibon);
        t16.passActionImpulse(t16.alice());
        t16.declareBlock(t16.bob(), blocker16);
        t16.passActionImpulseTo(t16.alice());
        t16.declareBlocked(t16.alice());
        t16.passActionImpulseTo(t16.alice());
        t16.playCardAction(t16.alice(), mae, 0, guruhi);
        assertThat(isLocked(blocker16)).isTrue();
        assertThat(laibon.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(blocker16.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t16.game().view().currentAction()).isEmpty();

        // 17. Masca (101177) [obf]: +1 stealth
        CardTestHarness t17 = CardTestHarness.twoPlayer();
        CardView obf17 = t17.spawnVampire(t17.alice(), VAMP_NOS_OBF, 4);
        CardView b17 = t17.spawnVampire(t17.bob(), VAMP_YOUNG, 2);
        CardView masca = t17.spawnHandCard(t17.alice(), "101177");
        t17.enterMinionPhase(t17.alice());
        ActionView act17 = t17.declareBleed(t17.alice(), obf17);
        t17.passActionImpulse(t17.alice());
        t17.declareBlock(t17.bob(), b17);
        t17.passActionImpulseTo(t17.alice());
        t17.playCardAction(t17.alice(), masca, 0, obf17);
        assertThat(act17.stealth()).isEqualTo(1);

        // 18. Memory Rift (101199) [dem]: titled vampire cannot block
        CardTestHarness t18 = CardTestHarness.twoPlayer();
        CardView anDem = t18.spawnVampire(t18.alice(), VAMP_ANARCH_DEM, 5);
        CardView justicar = t18.spawnVampire(t18.bob(), VAMP_JUSTICAR, 6);
        CardView mr = t18.spawnHandCard(t18.alice(), "101199");
        t18.enterMinionPhase(t18.alice());
        ActionView act18 = t18.declareBleed(t18.alice(), anDem);
        t18.playCardAction(t18.alice(), mr, 0, anDem,
                Arg.of(Attributes.EFFECT_DISCIPLINES, "dem"),
                Arg.of(Attributes.TARGET_MINION, justicar.id()));
        assertThat(act18.isBlockingForbidden(justicar)).isTrue();

        // 19. Mind of the Wilds (101214) [ANI][AUS]: +1 stealth & combat carryover
        CardTestHarness t19 = CardTestHarness.twoPlayer();
        CardView aniAus = t19.spawnVampire(t19.alice(), VAMP_CHI_AUS, 6);
        CardView b19 = t19.spawnVampire(t19.bob(), VAMP_YOUNG, 2);
        CardView motw = t19.spawnHandCard(t19.alice(), "101214");
        t19.enterMinionPhase(t19.alice());
        ActionView act19 = t19.declareBleed(t19.alice(), aniAus);
        t19.passActionImpulse(t19.alice());
        t19.declareBlock(t19.bob(), b19);
        t19.passActionImpulseTo(t19.alice());
        t19.playCardAction(t19.alice(), motw, 1, aniAus);
        assertThat(act19.stealth()).isEqualTo(1);

        // 20. Mirror's Visage (101224) [chi]: unlocks acting vamp, locks blocker, ends action
        CardTestHarness t20 = CardTestHarness.twoPlayer();
        CardView chi20 = t20.spawnVampire(t20.alice(), VAMP_CHI_AUS, 6);
        CardView b20 = t20.spawnVampire(t20.bob(), VAMP_YOUNG, 2);
        CardView mv = t20.spawnHandCard(t20.alice(), "101224");
        t20.enterMinionPhase(t20.alice());
        t20.declareBleed(t20.alice(), chi20);
        t20.passActionImpulse(t20.alice());
        t20.declareBlock(t20.bob(), b20);
        t20.passActionImpulseTo(t20.alice());
        // Not usable during BLOCK_ATTEMPT (must be blocked first -> ACTION_BLOCKED)
        assertThat(t20.game().cards().byId("101224").gameActions(t20.game()).toList().getFirst()
                .isUsable(t20.game(), mv, chi20)).isFalse();
        t20.declareBlocked(t20.alice());
        t20.passActionImpulseTo(t20.alice());
        t20.playCardAction(t20.alice(), mv, 0, chi20);
        assertThat(isLocked(chi20)).isFalse();
        assertThat(isLocked(b20)).isTrue();
        assertThat(t20.game().view().currentAction()).isEmpty();

        // 21. Nightshades (101286) [OBT]: -1 intercept during block attempt
        CardTestHarness t21 = CardTestHarness.twoPlayer();
        CardView obt21 = t21.spawnVampire(t21.alice(), VAMP_OBT, 5);
        CardView b21 = t21.spawnVampire(t21.bob(), VAMP_YOUNG, 2);
        b21.set(Attributes.INTERCEPT, 2);
        CardView ns = t21.spawnHandCard(t21.alice(), "101286");
        t21.enterMinionPhase(t21.alice());
        ActionView act21 = t21.declareBleed(t21.alice(), obt21);
        t21.passActionImpulse(t21.alice());
        t21.declareBlock(t21.bob(), b21);
        t21.passActionImpulseTo(t21.alice());
        t21.playCardAction(t21.alice(), ns, 1, obt21, Arg.of(Attributes.TARGET_MINION, b21.id()));
        assertThat(act21.intercept()).isEqualTo(1);

        // 22. Patterns in the Chaos (101378) [DEM]: peeks target's hand after successful bleed
        CardTestHarness t22 = CardTestHarness.twoPlayer();
        CardView dem22 = t22.spawnVampire(t22.alice(), VAMP_ANARCH_DEM, 5);
        CardView bobCard = t22.spawnHandCard(t22.bob(), CARD_GOVERN);
        CardView pic = t22.spawnHandCard(t22.alice(), "101378");
        t22.enterMinionPhase(t22.alice());
        ActionView act22 = t22.declareBleed(t22.alice(), dem22);
        act22.set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        act22.set(Attributes.ACTION_OUTCOME, ActionOutcome.SUCCESSFUL);
        t22.playCardAction(t22.alice(), pic, 1, dem22);
        assertThat(act22.optionalString(Attributes.OPTION).orElse("")).contains(bobCard.id().toString());

        // 23. Predator's Mastery (101478) [ABO]: +1 bleed & cap < 5 vampires cannot block
        CardTestHarness t23 = CardTestHarness.twoPlayer();
        CardView abo23 = t23.spawnVampire(t23.alice(), VAMP_ABO, 6);
        CardView young23 = t23.spawnVampire(t23.bob(), VAMP_YOUNG, 2);
        CardView pm = t23.spawnHandCard(t23.alice(), "101478");
        t23.enterMinionPhase(t23.alice());
        ActionView act23 = t23.declareBleed(t23.alice(), abo23);
        t23.playCardAction(t23.alice(), pm, 2, abo23);
        assertThat(act23.bleedAmount()).isEqualTo(2);
        assertThat(act23.isBlockingForbidden(young23)).isTrue();

        // 24. Psalm of the Damned (101505) [pre]: burns 1 pool for +1 bleed
        CardTestHarness t24 = CardTestHarness.twoPlayer();
        CardView pre24 = t24.spawnVampire(t24.alice(), VAMP_TEM_AUS, 5);
        CardView pod = t24.spawnHandCard(t24.alice(), "101505");
        int poolBefore24 = t24.alice().pool();
        t24.enterMinionPhase(t24.alice());
        ActionView act24 = t24.declareBleed(t24.alice(), pre24);
        t24.playCardAction(t24.alice(), pod, 0, pre24);
        assertThat(t24.alice().pool()).isEqualTo(poolBefore24 - 1);
        assertThat(act24.bleedAmount()).isEqualTo(2);

        // 25. Psychomachia (101511) [DAI]: deals 1 unpreventable damage to younger blocker & fails block
        CardTestHarness t25 = CardTestHarness.twoPlayer();
        CardView dai = t25.spawnVampire(t25.alice(), VAMP_DAI_BAALI, 5);
        CardView young25 = t25.spawnVampire(t25.bob(), VAMP_YOUNG, 2);
        CardView psy = t25.spawnHandCard(t25.alice(), "101511");
        t25.enterMinionPhase(t25.alice());
        ActionView act25 = t25.declareBleed(t25.alice(), dai);
        t25.passActionImpulse(t25.alice());
        t25.declareBlock(t25.bob(), young25);
        t25.passActionImpulseTo(t25.alice());
        t25.declareBlocked(t25.alice());
        t25.passActionImpulseTo(t25.alice());
        t25.playCardAction(t25.alice(), psy, 2, dai);
        assertThat(young25.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(act25.blockingMinionId()).isEmpty();

        // 26. Quicksilver Contemplation (101533) [AUS][TEM]: +2 bleed (unlimited)
        CardTestHarness t26 = CardTestHarness.twoPlayer();
        CardView tem26 = t26.spawnVampire(t26.alice(), VAMP_TEM_AUS, 6);
        CardView qc = t26.spawnHandCard(t26.alice(), "101533");
        t26.enterMinionPhase(t26.alice());
        ActionView act26 = t26.declareBleed(t26.alice(), tem26);
        t26.playCardAction(t26.alice(), qc, 3, tem26);
        assertThat(act26.bleedAmount()).isEqualTo(3);

        // 27. Random Patterns (101540) [aus][dem]: +1 intercept
        CardTestHarness t27 = CardTestHarness.twoPlayer();
        CardView actor27 = t27.spawnVampire(t27.alice(), VAMP_NOS_OBF, 4);
        CardView react27 = t27.spawnVampire(t27.bob(), VAMP_ANARCH_DEM, 5);
        CardView rp = t27.spawnHandCard(t27.bob(), "101540");
        t27.enterMinionPhase(t27.alice());
        ActionView act27 = t27.declareBleed(t27.alice(), actor27);
        act27.set(Attributes.STEALTH, 1);
        t27.passActionImpulse(t27.alice());
        t27.declareBlock(t27.bob(), react27);
        t27.playCardAction(t27.bob(), rp, 0, react27);
        assertThat(act27.intercept()).isEqualTo(1);

        // 28. Recurring Contemplation (101572) [TEM]: forbids younger blocker and burns 1 blood to lock it
        CardTestHarness t28 = CardTestHarness.twoPlayer();
        CardView tem28 = t28.spawnVampire(t28.alice(), VAMP_TEM_AUS, 6);
        CardView young28 = t28.spawnVampire(t28.bob(), VAMP_YOUNG, 2);
        CardView rc = t28.spawnHandCard(t28.alice(), "101572");
        t28.enterMinionPhase(t28.alice());
        ActionView act28 = t28.declareBleed(t28.alice(), tem28);
        t28.playCardAction(t28.alice(), rc, 2, tem28, Arg.of(Attributes.TARGET_MINION, young28.id()));
        assertThat(isLocked(young28)).isTrue();
        assertThat(act28.isBlockingForbidden(young28)).isTrue();

        // 29. Repulsion (101606) [OBE]: attaches for permanent +1 stealth
        CardTestHarness t29 = CardTestHarness.twoPlayer();
        CardView obe = t29.spawnVampire(t29.alice(), VAMP_OBE_AUS, 5);
        CardView rep = t29.spawnHandCard(t29.alice(), "101606");
        t29.enterMinionPhase(t29.alice());
        t29.declareBleed(t29.alice(), obe);
        t29.playCardAction(t29.alice(), rep, 2, obe);
        assertThat(rep.region()).isEqualTo(Region.IN_PLAY);
        assertThat(obe.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(1);

        // 30. Sense the Sin (101718) [DAI]: +2 bleed (limited)
        CardTestHarness t30 = CardTestHarness.twoPlayer();
        CardView dai30 = t30.spawnVampire(t30.alice(), VAMP_DAI_BAALI, 5);
        CardView sts = t30.spawnHandCard(t30.alice(), "101718");
        t30.enterMinionPhase(t30.alice());
        ActionView act30 = t30.declareBleed(t30.alice(), dai30);
        t30.playCardAction(t30.alice(), sts, 2, dai30);
        assertThat(act30.bleedAmount()).isEqualTo(3);
    }

    // -------------------------------------------------------------------------
    // Reactions (22 cards)
    // -------------------------------------------------------------------------

    @Test
    void reactionsBatch1AversionToGuardianVigil() {
        // 31. Aversion (100118) [val]: burns 1 pool to reduce bleed by 3
        CardTestHarness t31 = CardTestHarness.twoPlayer();
        CardView actor31 = t31.spawnVampire(t31.alice(), VAMP_GURUHI, 6);
        CardView val31 = t31.spawnVampire(t31.bob(), VAMP_VAL, 5);
        CardView av31 = t31.spawnHandCard(t31.bob(), "100118");
        int bobPoolBefore = t31.bob().pool();
        t31.enterMinionPhase(t31.alice());
        ActionView act31 = t31.declareBleed(t31.alice(), actor31);
        act31.set(Attributes.BLEED_AMOUNT, 4);
        int bleedBefore31 = act31.bleedAmount();
        t31.passActionImpulse(t31.alice());
        t31.playCardAction(t31.bob(), av31, 1, val31, Arg.of(Attributes.AMOUNT, "1"));
        assertThat(t31.bob().pool()).isEqualTo(bobPoolBefore - 1);
        assertThat(act31.bleedAmount()).isEqualTo(bleedBefore31 - 3);

        // 32. Bliss (100189): registered with cancel-frenzy and [DOM][PRE] S:CE
        CardTestHarness t32 = CardTestHarness.twoPlayer();
        assertThat(t32.game().cards().byId("100189").gameActionIds()).hasSize(2);

        // 33. Bloodstorm of Chorazin (100224): Baali blocks younger vamp -> locks, deals 1 damage, ends action
        CardTestHarness t33 = CardTestHarness.twoPlayer();
        CardView young33 = t33.spawnVampire(t33.alice(), VAMP_YOUNG, 2);
        CardView baali = t33.spawnVampire(t33.bob(), VAMP_DAI_BAALI, 5);
        CardView boc = t33.spawnHandCard(t33.bob(), "100224");
        t33.enterMinionPhase(t33.alice());
        t33.declareBleed(t33.alice(), young33);
        t33.passActionImpulse(t33.alice());
        t33.declareBlock(t33.bob(), baali);
        t33.passActionImpulseTo(t33.alice());
        t33.declareBlocked(t33.alice());
        t33.passActionImpulseTo(t33.bob());
        t33.playCardAction(t33.bob(), boc, 0, baali);
        assertThat(isLocked(baali)).isTrue();
        assertThat(young33.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t33.game().view().currentAction()).isEmpty();

        // 34. Car Bomb (100293): Anarch locks; if acting minion has vehicle, burns vehicle, 2 damage, action fails
        CardTestHarness t34 = CardTestHarness.twoPlayer();
        CardView actor34 = t34.spawnVampire(t34.alice(), VAMP_MYT, 5);
        CardView vehicle = t34.attachInPlayCard(t34.alice(), actor34, EQUIP_VEHICLE);
        CardView an34 = t34.spawnVampire(t34.bob(), VAMP_ANARCH_PRO, 5);
        CardView cb = t34.spawnHandCard(t34.bob(), "100293");
        t34.enterMinionPhase(t34.alice());
        t34.declareBleed(t34.alice(), actor34);
        t34.passActionImpulse(t34.alice());
        t34.playCardAction(t34.bob(), cb, 0, an34);
        assertThat(isLocked(an34)).isTrue();
        assertThat(vehicle.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(actor34.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(t34.game().view().currentAction()).isEmpty();

        // 35. Conflict of Interests (100404): cancels votes of same-clan vampire during referendum
        CardTestHarness t35 = CardTestHarness.twoPlayer();
        CardView v35a = t35.spawnVampire(t35.alice(), VAMP_VENTRUE_ANTI, 4);
        CardView v35b = t35.spawnVampire(t35.bob(), VAMP_VENTRUE_ANTI, 4);
        CardView pol35 = t35.spawnHandCard(t35.alice(), POL_AU);
        CardView coi = t35.spawnHandCard(t35.bob(), "100404");
        t35.enterMinionPhase(t35.alice());
        t35.playAction(t35.alice(), POL_AU, v35a, pol35);
        t35.resolveCurrentActionUnblocked();
        ReferendumView ref35 = t35.advanceReferendumTo(ReferendumState.POLLING);
        t35.passReferendumImpulse(t35.alice());
        t35.playCardAction(t35.bob(), coi, 0, v35b, Arg.of(Attributes.TARGET_MINION, v35a.id()));
        assertThat(ref35.abstainingMinionIds()).contains(v35a.id());

        // 36. Confusion of the Eye (100406) [obf]: reduces younger vampire's bleed by 1
        CardTestHarness t36 = CardTestHarness.twoPlayer();
        CardView young36 = t36.spawnVampire(t36.alice(), VAMP_YOUNG, 2);
        CardView obf36 = t36.spawnVampire(t36.bob(), VAMP_MINISTRY_OBF, 5);
        CardView cote = t36.spawnHandCard(t36.bob(), "100406");
        t36.enterMinionPhase(t36.alice());
        ActionView act36 = t36.declareBleed(t36.alice(), young36);
        t36.passActionImpulse(t36.alice());
        t36.playCardAction(t36.bob(), cote, 0, obf36);
        assertThat(act36.bleedAmount()).isEqualTo(0);

        // 37. Darksight (100498) [obt]: +1 intercept
        CardTestHarness t37 = CardTestHarness.twoPlayer();
        CardView actor37 = t37.spawnVampire(t37.alice(), VAMP_NOS_OBF, 4);
        CardView obt37 = t37.spawnVampire(t37.bob(), VAMP_SERAPH, 5);
        CardView dark = t37.spawnHandCard(t37.bob(), "100498");
        t37.enterMinionPhase(t37.alice());
        ActionView act37 = t37.declareBleed(t37.alice(), actor37);
        act37.set(Attributes.STEALTH, 1);
        t37.passActionImpulse(t37.alice());
        t37.declareBlock(t37.bob(), obt37);
        t37.playCardAction(t37.bob(), dark, 0, obt37);
        assertThat(act37.intercept()).isEqualTo(1);

        // 38. Faerie Wards (100690) [MYT]: action fails, locks reacting vamp, acting minion skips next unlock
        CardTestHarness t38 = CardTestHarness.twoPlayer();
        CardView young38 = t38.spawnVampire(t38.alice(), VAMP_YOUNG, 2);
        CardView myt38 = t38.spawnVampire(t38.bob(), VAMP_MYT, 6);
        CardView fw = t38.spawnHandCard(t38.bob(), "100690");
        t38.enterMinionPhase(t38.alice());
        t38.declareBleed(t38.alice(), young38);
        t38.passActionImpulse(t38.alice());
        t38.playCardAction(t38.bob(), fw, 2, myt38);
        assertThat(isLocked(myt38)).isTrue();
        assertThat(young38.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();
        assertThat(t38.game().view().currentAction()).isEmpty();

        // 39. Fillip (100729): locked vamp wakes younger locked vamp you control for this action
        CardTestHarness t39 = CardTestHarness.twoPlayer();
        CardView actor39 = t39.spawnVampire(t39.alice(), VAMP_NOS_OBF, 4);
        CardView older39 = t39.spawnVampire(t39.bob(), VAMP_MYT, 5);
        CardView younger39 = t39.spawnVampire(t39.bob(), VAMP_YOUNG, 2);
        older39.set(Attributes.LOCKED, true);
        younger39.set(Attributes.LOCKED, true);
        CardView fil = t39.spawnHandCard(t39.bob(), "100729");
        t39.enterMinionPhase(t39.alice());
        ActionView act39 = t39.declareBleed(t39.alice(), actor39);
        t39.passActionImpulse(t39.alice());
        t39.playCardAction(t39.bob(), fil, 0, older39, Arg.of(Attributes.TARGET_MINION, younger39.id()));
        assertThat(act39.isAwakeForAction(younger39.id())).isTrue();

        // 40. Final Loosening (100730) [dem]: +4 votes during polling
        CardTestHarness t40 = CardTestHarness.twoPlayer();
        CardView caller40 = t40.spawnVampire(t40.alice(), VAMP_JUSTICAR, 6);
        CardView anDem40 = t40.spawnVampire(t40.bob(), VAMP_ANARCH_DEM, 5);
        CardView pol40 = t40.spawnHandCard(t40.alice(), POL_AU);
        CardView fl = t40.spawnHandCard(t40.bob(), "100730");
        t40.enterMinionPhase(t40.alice());
        t40.playAction(t40.alice(), POL_AU, caller40, pol40);
        t40.resolveCurrentActionUnblocked();
        ReferendumView ref40 = t40.advanceReferendumTo(ReferendumState.POLLING);
        t40.passReferendumImpulse(t40.alice());
        int baseVotes40 = ref40.totalVotesForMinion(anDem40);
        t40.playCardAction(t40.bob(), fl, 0, anDem40);
        assertThat(ref40.totalVotesForMinion(anDem40)).isEqualTo(baseVotes40 + 4);

        // 41. Glare of Lies (100835) [AUS][OBE]: reduces bleed by 1 per Action Modifier in acting controller's hand
        CardTestHarness t41 = CardTestHarness.twoPlayer();
        CardView actor41 = t41.spawnVampire(t41.alice(), VAMP_GURUHI, 6);
        t41.spawnHandCard(t41.alice(), "101001"); // Action Modifier #1
        t41.spawnHandCard(t41.alice(), "100380"); // Action Modifier #2
        CardView obe41 = t41.spawnVampire(t41.bob(), VAMP_OBE_AUS, 5);
        CardView gol = t41.spawnHandCard(t41.bob(), "100835");
        t41.enterMinionPhase(t41.alice());
        ActionView act41 = t41.declareBleed(t41.alice(), actor41);
        act41.set(Attributes.BLEED_AMOUNT, 3);
        int bleedBefore41 = act41.bleedAmount();
        t41.passActionImpulse(t41.alice());
        t41.playCardAction(t41.bob(), gol, 1, obe41);
        assertThat(act41.bleedAmount()).isEqualTo(bleedBefore41 - 2);

        // 42. Guardian Vigil (100868) [aus]: +1 intercept
        CardTestHarness t42 = CardTestHarness.twoPlayer();
        CardView actor42 = t42.spawnVampire(t42.alice(), VAMP_NOS_OBF, 4);
        CardView anAus = t42.spawnVampire(t42.bob(), VAMP_ANARCH_AUS, 5);
        CardView gv = t42.spawnHandCard(t42.bob(), "100868");
        t42.enterMinionPhase(t42.alice());
        ActionView act42 = t42.declareBleed(t42.alice(), actor42);
        act42.set(Attributes.STEALTH, 1);
        t42.passActionImpulse(t42.alice());
        t42.declareBlock(t42.bob(), anAus);
        t42.playCardAction(t42.bob(), gv, 0, anAus, Arg.of(Attributes.EFFECT_DISCIPLINES, "aus"));
        assertThat(act42.intercept()).isEqualTo(1);
    }

    @Test
    void reactionsBatch2HideTheHeartToVoiceOfMadness() {
        // 43. Hide the Heart (100920) [VAL]: reduces bleed against you by 2
        CardTestHarness t43 = CardTestHarness.twoPlayer();
        CardView actor43 = t43.spawnVampire(t43.alice(), VAMP_GURUHI, 6);
        CardView val43 = t43.spawnVampire(t43.bob(), VAMP_VAL, 5);
        CardView hth = t43.spawnHandCard(t43.bob(), "100920");
        t43.enterMinionPhase(t43.alice());
        ActionView act43 = t43.declareBleed(t43.alice(), actor43);
        act43.set(Attributes.BLEED_AMOUNT, 3);
        int bleedBefore43 = act43.bleedAmount();
        t43.passActionImpulse(t43.alice());
        t43.playCardAction(t43.bob(), hth, 2, val43);
        assertThat(act43.bleedAmount()).isEqualTo(bleedBefore43 - 2);

        // 44. Irregular Protocol (101010): locks reacting vampire to force acting vampire to abstain
        CardTestHarness t44 = CardTestHarness.twoPlayer();
        CardView caller44 = t44.spawnVampire(t44.alice(), VAMP_JUSTICAR, 6);
        CardView react44 = t44.spawnVampire(t44.bob(), VAMP_MYT, 5);
        CardView pol44 = t44.spawnHandCard(t44.alice(), POL_AU);
        CardView ip = t44.spawnHandCard(t44.bob(), "101010");
        t44.enterMinionPhase(t44.alice());
        t44.playAction(t44.alice(), POL_AU, caller44, pol44);
        t44.resolveCurrentActionUnblocked();
        ReferendumView ref44 = t44.advanceReferendumTo(ReferendumState.POLLING);
        t44.passReferendumImpulse(t44.alice());
        t44.playCardAction(t44.bob(), ip, 0, react44);
        assertThat(isLocked(react44)).isTrue();
        assertThat(ref44.abstainingMinionIds()).contains(caller44.id());

        // 45. Loyalist (101130): Ventrue antitribu gets +3 votes against referendum
        CardTestHarness t45 = CardTestHarness.twoPlayer();
        CardView caller45 = t45.spawnVampire(t45.alice(), VAMP_MYT, 6);
        CardView loy45 = t45.spawnVampire(t45.bob(), VAMP_VENTRUE_ANTI, 4);
        loy45.set(Attributes.LOCKED, true);
        CardView pol45 = t45.spawnHandCard(t45.alice(), POL_AU);
        CardView loyalist = t45.spawnHandCard(t45.bob(), "101130");
        t45.enterMinionPhase(t45.alice());
        t45.playAction(t45.alice(), POL_AU, caller45, pol45);
        t45.resolveCurrentActionUnblocked();
        ReferendumView ref45 = t45.advanceReferendumTo(ReferendumState.POLLING);
        t45.passReferendumImpulse(t45.alice());
        t45.playCardAction(t45.bob(), loyalist, 0, loy45);
        // [LSJ 20031119]: gaining Loyalist's +3 against-only votes immediately forces the vampire to vote AGAINST
        assertThat(ref45.castVotesAgainst()).isEqualTo(3);
        assertThat(ref45.availableVotesForMinion(loy45, net.vekn.vtes.enums.VoteSide.AGAINST)).isZero();

        // 46. Mental Maze (101201) [OBF]: Ministry pays 0 blood, ends action without locking
        CardTestHarness t46 = CardTestHarness.twoPlayer();
        CardView young46 = t46.spawnVampire(t46.alice(), VAMP_YOUNG, 2);
        CardView min46 = t46.spawnVampire(t46.bob(), VAMP_MINISTRY_OBF, 5);
        CardView mm = t46.spawnHandCard(t46.bob(), "101201");
        t46.enterMinionPhase(t46.alice());
        t46.declareBleed(t46.alice(), young46);
        t46.passActionImpulse(t46.alice());
        t46.declareBlock(t46.bob(), min46);
        t46.passActionImpulseTo(t46.alice());
        t46.declareBlocked(t46.alice());
        t46.passActionImpulseTo(t46.bob());
        t46.playCardAction(t46.bob(), mm, 3, min46);
        assertThat(min46.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        assertThat(isLocked(min46)).isFalse();
        assertThat(t46.game().view().currentAction()).isEmpty();

        // 47. Ministry (101218): Black Hand gets +3 intercept vs Sabbat acting vampire
        CardTestHarness t47 = CardTestHarness.twoPlayer();
        CardView sab47 = t47.spawnVampire(t47.alice(), VAMP_MYT, 5);
        CardView bh47 = t47.spawnVampire(t47.bob(), VAMP_TEM_AUS, 6);
        CardView mini = t47.spawnHandCard(t47.bob(), "101218");
        t47.enterMinionPhase(t47.alice());
        ActionView act47 = t47.declareBleed(t47.alice(), sab47);
        act47.set(Attributes.STEALTH, 1);
        t47.passActionImpulse(t47.alice());
        t47.declareBlock(t47.bob(), bh47);
        t47.playCardAction(t47.bob(), mini, 0, bh47);
        assertThat(act47.intercept()).isEqualTo(3);

        // 48. Mistaken Identity (101227): Ventrue antitribu hunting fails and goes to torpor
        CardTestHarness t48 = CardTestHarness.twoPlayer();
        CardView va48 = t48.spawnVampire(t48.alice(), VAMP_VENTRUE_ANTI, 3);
        CardView react48 = t48.spawnVampire(t48.bob(), VAMP_MYT, 5);
        CardView mi = t48.spawnHandCard(t48.bob(), "101227");
        t48.enterMinionPhase(t48.alice());
        t48.playAction(t48.alice(), net.vekn.vtes.effects.standard.StandardGameActions.HUNT, va48, va48);
        t48.passActionImpulse(t48.alice());
        t48.playCardAction(t48.bob(), mi, 0, react48);
        t48.game().handleAllEvents();
        assertThat(t48.game().view().currentAction()).isEmpty();
        assertThat(va48.region()).isEqualTo(Region.TORPOR);

        // 49. Predator's Communion (101477) [ABO]: locked vampire unlocks when vampire is acting
        CardTestHarness t49 = CardTestHarness.twoPlayer();
        CardView actor49 = t49.spawnVampire(t49.alice(), VAMP_NOS_OBF, 4);
        CardView abo49 = t49.spawnVampire(t49.bob(), VAMP_ABO, 6);
        abo49.set(Attributes.LOCKED, true);
        CardView pc = t49.spawnHandCard(t49.bob(), "101477");
        t49.enterMinionPhase(t49.alice());
        t49.declareBleed(t49.alice(), actor49);
        t49.passActionImpulse(t49.alice());
        t49.playCardAction(t49.bob(), pc, 2, abo49);
        assertThat(isLocked(abo49)).isFalse();

        // 50. Pulling Strings (101516) [DOM]: forces older vampire to abstain
        CardTestHarness t50 = CardTestHarness.twoPlayer();
        CardView older50 = t50.spawnVampire(t50.alice(), VAMP_JUSTICAR, 6);
        CardView dom50 = t50.spawnVampire(t50.bob(), VAMP_SERAPH, 5);
        CardView pol50 = t50.spawnHandCard(t50.alice(), POL_AU);
        CardView ps = t50.spawnHandCard(t50.bob(), "101516");
        t50.enterMinionPhase(t50.alice());
        t50.playAction(t50.alice(), POL_AU, older50, pol50);
        t50.resolveCurrentActionUnblocked();
        ReferendumView ref50 = t50.advanceReferendumTo(ReferendumState.POLLING);
        t50.passReferendumImpulse(t50.alice());
        t50.playCardAction(t50.bob(), ps, 1, dom50, Arg.of(Attributes.TARGET_MINION, older50.id()));
        assertThat(ref50.abstainingMinionIds()).contains(older50.id());

        // 51. Unseen Hibernation (102081) [ABO]: locked vampire cancels directed action targeting self by younger vamp
        CardTestHarness t51 = CardTestHarness.twoPlayer();
        CardView young51 = t51.spawnVampire(t51.alice(), VAMP_YOUNG, 2);
        CardView abo51 = t51.spawnVampire(t51.bob(), VAMP_ABO, 6);
        abo51.set(Attributes.LOCKED, true);
        CardView uh = t51.spawnHandCard(t51.bob(), "102081");
        t51.enterMinionPhase(t51.alice());
        ActionView act51 = t51.declareBleed(t51.alice(), young51);
        act51.set(Attributes.TARGET_MINION, abo51.id());
        t51.passActionImpulse(t51.alice());
        t51.playCardAction(t51.bob(), uh, 2, abo51);
        assertThat(t51.game().view().currentAction()).isEmpty();

        // 52. Voice of Madness (102129) [DEM]: locks blocker, acting younger minion burns 1 blood, ends action
        CardTestHarness t52 = CardTestHarness.twoPlayer();
        CardView young52 = t52.spawnVampire(t52.alice(), VAMP_YOUNG, 2);
        CardView dem52 = t52.spawnVampire(t52.bob(), VAMP_ANARCH_DEM, 5);
        CardView vom = t52.spawnHandCard(t52.bob(), "102129");
        t52.enterMinionPhase(t52.alice());
        t52.declareBleed(t52.alice(), young52);
        t52.passActionImpulse(t52.alice());
        t52.declareBlock(t52.bob(), dem52);
        t52.passActionImpulseTo(t52.alice());
        t52.declareBlocked(t52.alice());
        t52.passActionImpulseTo(t52.bob());
        t52.playCardAction(t52.bob(), vom, 1, dem52);
        assertThat(isLocked(dem52)).isTrue();
        assertThat(young52.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(1);
        assertThat(t52.game().view().currentAction()).isEmpty();
    }
}
