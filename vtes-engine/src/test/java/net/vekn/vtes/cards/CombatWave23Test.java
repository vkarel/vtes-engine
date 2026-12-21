package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.DeclaredStrike;
import net.vekn.vtes.effects.combat.PendingRegionChange;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for all 42 Wave 23 Combat cards implemented in
 * {@code net.vekn.vtes.cards.library.combat}.
 */
class CombatWave23Test {

    // Verified test vampires
    private static final String ABID = "200007";            // Banu Haqim 7 AUS CEL OBF QUI
    private static final String AIMERY = "200027";          // Ventrue anti 7 AUS DOM FOR ani pot
    private static final String BLANCHE = "200206";         // Salubri 6 FOR OBE aus
    private static final String ALICIA = "200054";          // Malkavian anti 9 AUS DEM OBF POT PRE
    private static final String ACCORRI = "200010";         // Giovanni 6 DOM POT ani nec
    private static final String THE_BARON = "200167";       // Samedi 9 FOR NEC OBF THN dom
    private static final String ADONAI = "200014";          // Salubri anti 7 AUS VAL for
    private static final String AL_ASHRAD = "200035";       // Banu Haqim 9 CEL QUI THA aus obf
    private static final String ADHIAMBO = "200013";        // Tzimisce 6 ANI VIC pot
    private static final String ALEXIS = "200050";          // Ravnos 8 CEL CHI OBF PRO for
    private static final String BB_ILSE = "200628";         // Blood Brother G2 6 POT SAN for pro
    private static final String BB_BARRY = "200170";        // Blood Brother G2 5 ani for pot san vic
    private static final String AMELIA = "200071";          // Brujah anti 7 CEL POT PRE
    private static final String ADELAIDE = "200012";        // Malkavian 4
    private static final String ANARCH_ZACK = "201499";     // Gangrel 6 Anarch ANI PRO for pot
    private static final String ANARCH_APPOLONIUS = "200126"; // Brujah 10 Anarch CEL POT PRE

    // Helper cards
    private static final String MAGNUM = "100001";          // .44 Magnum (ranged gun)
    private static final String BANG_NAKH = "100130";       // Bang Nakh (melee weapon)
    private static final String BRIGITTE = "100254";        // Brigitte Gebauer (ally)
    private static final String COMBAT_STUB = "100205";     // Blood of the Cobra (combat card)

    private static final List<String> ALL_42_IDS = List.of(
            // Part 1 (25)
            "100205", "100232", "100241", "100257", "100343", "100408", "100423", "100681",
            "100789", "100814", "100861", "100900", "100907", "100935", "100954", "100962",
            "100977", "101057", "101066", "101071", "101096", "101111", "101137", "101142",
            "101181",
            // Part 2 (17)
            "102373", "101561", "101756", "101851", "101885", "101888", "101889", "101921",
            "101938", "101939", "101940", "101941", "101996", "102003", "102051", "102072",
            "102208");

    @Test
    void all42Wave23CombatCardsAreRegisteredWithRealDefinitions() {
        assertThat(ALL_42_IDS).hasSize(42);
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_42_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 23 combat card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Combat card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    @Test
    void part1Batch1BloodOfTheCobraThroughHorridReality() {
        // 1. Blood of the Cobra (100205) [qui]: 1R strike
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), ABID, 5);
        CardView b1 = t1.spawnVampire(t1.bob(), ADELAIDE, 4);
        CardView c1 = t1.spawnHandCard(t1.alice(), "100205");
        CombatView cb1 = t1.startCombatAtStep(a1, b1, CombatStep.CHOOSE_STRIKES, t1.alice());
        cb1.setRange(CombatRange.LONG);
        t1.playCardAction(t1.alice(), c1, 0, a1);
        assertThat(cb1.declaredStrike(a1.id())).isPresent();

        // 2. Bollix (100232) [cel]: Anarch maneuver/press grant
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), ANARCH_APPOLONIUS, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), ADELAIDE, 4);
        CardView c2 = t2.spawnHandCard(t2.alice(), "100232");
        CombatView cb2 = t2.startCombatAtStep(a2, b2, CombatStep.DETERMINE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), c2, 0, a2);
        assertThat(cb2.attachedEffects()).isNotEmpty();

        // 3. Botched Move (100241): cancel window reveals matching copy & cancels
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), ABID, 5);
        CardView b3 = t3.spawnVampire(t3.bob(), ADELAIDE, 4);
        CardView bm3 = t3.spawnHandCard(t3.bob(), "100241");
        CardView cobra3 = t3.spawnHandCard(t3.alice(), "100205");
        t3.alice().set(Attributes.HAND_SIZE, 0);
        CardView copy3 = t3.spawnLibraryCard(t3.alice(), "100205");
        t3.startCombatAtStep(a3, b3, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.chooseAction(t3.alice(), t3.game().cards().byId("100205").gameActionIds().get(0), a3, cobra3);
        t3.playCardAction(t3.bob(), bm3, 0, b3);
        assertThat(copy3.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Brother's Blood (100257) [san]: non-combatant same-circle Blood Brother (Torrance: Ilse + Karl) burns blood to heal circle-mate
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView ilse4 = t4.spawnVampire(t4.alice(), BB_ILSE, 5);
        CardView karl4 = t4.spawnVampire(t4.alice(), "200755", 4);
        CardView opp4 = t4.spawnVampire(t4.bob(), ADELAIDE, 4);
        CardView bb4 = t4.spawnHandCard(t4.alice(), "100257");
        CombatView cb4 = t4.startCombatAtStep(ilse4, opp4, CombatStep.DAMAGE_RESOLUTION, t4.alice());
        cb4.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb4.nextDamageSequence()).targetMinionId(ilse4.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(opp4.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());
        t4.playCardAction(t4.alice(), bb4, 0, karl4);
        t4.passCombatImpulseTo(t4.alice());
        t4.playAction(t4.alice(), "100257:burn_blood", karl4, bb4, Arg.of(Attributes.BLOOD_TO_BURN, "1"));
        assertThat(karl4.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        t4.passCombatStep(); // resolve damage: 1 healed by Karl's blood, 1 mended by Ilse
        assertThat(ilse4.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // 5. Chiram's Hold (100343): defending vampire attaches to acting controller with ash combat card
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView act5 = t5.spawnVampire(t5.alice(), ADELAIDE, 4);
        CardView def5 = t5.spawnVampire(t5.bob(), ABID, 5);
        CardView ash5 = t5.spawnAshHeapCard(t5.alice(), COMBAT_STUB);
        CardView ch5 = t5.spawnHandCard(t5.bob(), "100343");
        t5.startCombatAtStep(act5, def5, CombatStep.BEFORE_RANGE, t5.bob());
        t5.playCardAction(t5.bob(), ch5, 0, def5, Arg.of(Attributes.TARGET_CARD, ash5.id()));
        assertThat(ch5.attachedToId()).contains(t5.alice().id());
        assertThat(ash5.attachedToId()).contains(ch5.id());

        // 6. Conquer the Beast (100408) [ani]: puts in play with 3 counters, equipment forbidden
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView a6 = t6.spawnVampire(t6.alice(), ADHIAMBO, 5);
        CardView b6 = t6.spawnVampire(t6.bob(), ADELAIDE, 4);
        CardView c6 = t6.spawnHandCard(t6.alice(), "100408");
        t6.startCombatAtStep(a6, b6, CombatStep.BEFORE_RANGE, t6.alice());
        t6.playCardAction(t6.alice(), c6, 0, a6);
        assertThat(c6.attachedToId()).contains(a6.id());
        assertThat(c6.optionalInteger(Attributes.COUNTERS, 0)).isEqualTo(3);

        // 7. Coordinate Attacks (100423) [san]: locks non-combatant same-circle Blood Brother at end of round
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView ilse7 = t7.spawnVampire(t7.alice(), BB_ILSE, 5);
        CardView karl7 = t7.spawnVampire(t7.alice(), "200755", 4);
        CardView opp7 = t7.spawnVampire(t7.bob(), ADELAIDE, 4);
        CardView ca7 = t7.spawnHandCard(t7.alice(), "100423");
        t7.startCombatAtStep(ilse7, opp7, CombatStep.END_OF_ROUND, t7.alice());
        t7.playCardAction(t7.alice(), ca7, 0, karl7);
        assertThat(karl7.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 8. Eyes of Blades (100681) [aus][cel]: dodge strike
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView a8 = t8.spawnVampire(t8.alice(), ABID, 5);
        CardView b8 = t8.spawnVampire(t8.bob(), ADELAIDE, 4);
        CardView c8 = t8.spawnHandCard(t8.alice(), "100681");
        CombatView cb8 = t8.startCombatAtStep(a8, b8, CombatStep.CHOOSE_STRIKES, t8.alice());
        t8.playCardAction(t8.alice(), c8, 0, a8);
        assertThat(cb8.declaredStrike(a8.id())).map(DeclaredStrike::kind).contains(StrikeKind.DODGE);

        // 9. Free Fight (100789) [san]: locks combatant and chosen same-circle Blood Brothers (Torrance: Ilse + Karl)
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView ilse9 = t9.spawnVampire(t9.alice(), BB_ILSE, 5);
        CardView karl9 = t9.spawnVampire(t9.alice(), "200755", 4);
        CardView opp9 = t9.spawnVampire(t9.bob(), ADELAIDE, 4);
        CardView ff9 = t9.spawnHandCard(t9.alice(), "100789");
        t9.startCombatAtStep(ilse9, opp9, CombatStep.BEFORE_RANGE, t9.alice());
        t9.playCardAction(t9.alice(), ff9, 0, ilse9,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, karl9.id().toString()));
        assertThat(ilse9.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(karl9.optionalBoolean(Attributes.LOCKED, false)).isTrue();

        // 10. Gemini's Mirror (100814) [obf]: dodge + maneuver
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView a10 = t10.spawnVampire(t10.alice(), ABID, 5);
        CardView b10 = t10.spawnVampire(t10.bob(), ADELAIDE, 4);
        CardView c10 = t10.spawnHandCard(t10.alice(), "100814");
        CombatView cb10 = t10.startCombatAtStep(a10, b10, CombatStep.CHOOSE_STRIKES, t10.alice());
        t10.playCardAction(t10.alice(), c10, 0, a10);
        assertThat(cb10.declaredStrike(a10.id())).map(DeclaredStrike::kind).contains(StrikeKind.DODGE);

        // 11. Groundfighting (100861): Anarch maneuver/press grant
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView a11 = t11.spawnVampire(t11.alice(), ANARCH_ZACK, 5);
        CardView b11 = t11.spawnVampire(t11.bob(), ADELAIDE, 4);
        CardView c11 = t11.spawnHandCard(t11.alice(), "100861");
        CombatView cb11 = t11.startCombatAtStep(a11, b11, CombatStep.DETERMINE_RANGE, t11.alice());
        t11.playCardAction(t11.alice(), c11, 0, a11);
        assertThat(cb11.attachedEffects()).isNotEmpty();

        // 12. Haymaker (100900): hand strike +1 dmg at close range (BEFORE_STRIKES) & grants opponent first strike
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView a12 = t12.spawnVampire(t12.alice(), ADELAIDE, 4);
        CardView b12 = t12.spawnVampire(t12.bob(), ABID, 5);
        CardView c12 = t12.spawnHandCard(t12.alice(), "100900");
        CombatView cb12 = t12.startCombatAtStep(a12, b12, CombatStep.BEFORE_STRIKES, t12.alice());
        t12.playCardAction(t12.alice(), c12, 0, a12);
        assertThat(cb12.attachedEffects()).anyMatch(e -> "100900:haymaker".equals(e.definition().id()));
        assertThat(cb12.attachedEffects()).anyMatch(e -> "100900:opp_fs".equals(e.definition().id()));

        // 13. Heaven's Gate (100907) [OBE]: saves dying ally & ends combat
        CardTestHarness t13 = CardTestHarness.twoPlayer();
        CardView ally13 = t13.spawnAlly(t13.alice(), BRIGITTE, 0);
        CardView blanche13 = t13.spawnVampire(t13.alice(), BLANCHE, 5);
        CardView opp13 = t13.spawnVampire(t13.bob(), ADELAIDE, 4);
        CardView hg13 = t13.spawnHandCard(t13.alice(), "100907");
        CombatView cb13 = t13.startCombatAtStep(ally13, opp13, CombatStep.DAMAGE_RESOLUTION, t13.alice());
        cb13.recordPendingRegionChange(new PendingRegionChange(
                ally13.id(), Region.ASH_HEAP, RegionChangeCause.ZERO_LIFE));
        t13.playCardAction(t13.alice(), hg13, 2, blanche13,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, ally13.id().toString()));
        assertThat(ally13.optionalInteger(Attributes.LIFE, 0)).isGreaterThanOrEqualTo(1);

        // 14. Horrid Reality (100935) [chi]: equips first weapon from library for free
        CardTestHarness t14 = CardTestHarness.twoPlayer();
        CardView a14 = t14.spawnVampire(t14.alice(), ALEXIS, 5);
        CardView b14 = t14.spawnVampire(t14.bob(), ADELAIDE, 4);
        t14.alice().set(Attributes.HAND_SIZE, 0);
        CardView w14 = t14.spawnLibraryCard(t14.alice(), BANG_NAKH);
        CardView c14 = t14.spawnHandCard(t14.alice(), "100935");
        t14.startCombatAtStep(a14, b14, CombatStep.BEFORE_RANGE, t14.alice());
        t14.playCardAction(t14.alice(), c14, 0, a14);
        assertThat(w14.attachedToId()).contains(a14.id());
    }

    @Test
    void part1Batch2IllusionsThroughMasqueOfJudas() {
        // 15. Illusions of the Kindred (100954) [CHI]: brings bottom crypt vampire to ready at full cap at combat end
        CardTestHarness t15 = CardTestHarness.twoPlayer();
        CardView a15 = t15.spawnVampire(t15.alice(), ALEXIS, 5);
        CardView b15 = t15.spawnVampire(t15.bob(), ADELAIDE, 4);
        CardView crypt15 = t15.spawnCryptCard(t15.alice(), ADELAIDE);
        CardView c15 = t15.spawnHandCard(t15.alice(), "100954");
        t15.startCombatAtStep(a15, b15, CombatStep.BEFORE_RANGE, t15.alice());
        t15.playCardAction(t15.alice(), c15, 1, a15);
        t15.passCombatStep();
        assertThat(crypt15.region()).isEqualTo(Region.READY);
        assertThat(crypt15.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);
        assertThat(t15.currentCombat().actingMinionId()).isEqualTo(crypt15.id());

        // 16. Imposing Phantasm (100962) [CHI]: +1 strength & limited additional strike
        CardTestHarness t16 = CardTestHarness.twoPlayer();
        CardView a16 = t16.spawnVampire(t16.alice(), ALEXIS, 5);
        CardView b16 = t16.spawnVampire(t16.bob(), ADELAIDE, 4);
        CardView c16 = t16.spawnHandCard(t16.alice(), "100962");
        CombatView cb16 = t16.startCombatAtStep(a16, b16, CombatStep.BEFORE_RANGE, t16.alice());
        int strBefore = cb16.effectiveStrength(a16.id());
        t16.playCardAction(t16.alice(), c16, 1, a16);
        assertThat(cb16.effectiveStrength(a16.id())).isEqualTo(strBefore + 1);

        // 17. Infection (100977) [THN]: attaches to opposing vampire at end of round after inflicting damage
        CardTestHarness t17 = CardTestHarness.twoPlayer();
        CardView a17 = t17.spawnVampire(t17.alice(), THE_BARON, 5);
        CardView b17 = t17.spawnVampire(t17.bob(), ADELAIDE, 4);
        CardView c17 = t17.spawnHandCard(t17.alice(), "100977");
        CombatView cb17 = t17.startCombatAtStep(a17, b17, CombatStep.END_OF_ROUND, t17.alice());
        cb17.set(Attributes.DEFENDING_DAMAGE_INFLICTED_ROUND, 1);
        t17.playCardAction(t17.alice(), c17, 2, a17);
        assertThat(c17.attachedToId()).contains(b17.id());

        // 18. King of the Mountain (101057) [for]: prevents all damage
        CardTestHarness t18 = CardTestHarness.twoPlayer();
        CardView a18 = t18.spawnVampire(t18.alice(), AIMERY, 5);
        CardView b18 = t18.spawnVampire(t18.bob(), ADELAIDE, 4);
        CardView c18 = t18.spawnHandCard(t18.alice(), "101057");
        CombatView cb18 = t18.startCombatAtStep(a18, b18, CombatStep.DAMAGE_RESOLUTION, t18.alice());
        cb18.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb18.nextDamageSequence()).targetMinionId(a18.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(b18.id())
                .damageType(DamageType.NORMAL).initialAmount(3).build());
        t18.playCardAction(t18.alice(), c18, 0, a18);
        assertThat(cb18.pendingDamagePackets()).isEmpty();

        // 19. Kraken's Kiss (101066) [VIC]: strength+1 ranged strike + press
        CardTestHarness t19 = CardTestHarness.twoPlayer();
        CardView a19 = t19.spawnVampire(t19.alice(), ADHIAMBO, 5);
        CardView b19 = t19.spawnVampire(t19.bob(), ADELAIDE, 4);
        CardView c19 = t19.spawnHandCard(t19.alice(), "101066");
        CombatView cb19 = t19.startCombatAtStep(a19, b19, CombatStep.CHOOSE_STRIKES, t19.alice());
        cb19.setRange(CombatRange.LONG);
        t19.playCardAction(t19.alice(), c19, 1, a19);
        assertThat(cb19.declaredStrike(a19.id())).isPresent();

        // 20. Lam Into (101071) [pot]: Anarch hand strike +2 damage
        CardTestHarness t20 = CardTestHarness.twoPlayer();
        CardView a20 = t20.spawnVampire(t20.alice(), ANARCH_ZACK, 5);
        CardView b20 = t20.spawnVampire(t20.bob(), ADELAIDE, 4);
        CardView c20 = t20.spawnHandCard(t20.alice(), "101071");
        CombatView cb20 = t20.startCombatAtStep(a20, b20, CombatStep.CHOOSE_STRIKES, t20.alice());
        t20.playCardAction(t20.alice(), c20, 1, a20, CardTestHarness.Arg.of(Attributes.TARGET_CARD, ""));
        assertThat(cb20.declaredStrike(a20.id())).map(DeclaredStrike::kind).contains(StrikeKind.HAND_STRIKE);

        // 21. Lessons in the Steel (101096) [AUS][FOR]: discards chosen card from opposing controller's hand after taking damage
        CardTestHarness t21 = CardTestHarness.twoPlayer();
        CardView a21 = t21.spawnVampire(t21.alice(), AIMERY, 5);
        CardView b21 = t21.spawnVampire(t21.bob(), ADELAIDE, 4);
        CardView bobHand21 = t21.spawnHandCard(t21.bob(), COMBAT_STUB);
        CardView c21 = t21.spawnHandCard(t21.alice(), "101096");
        CombatView cb21 = t21.startCombatAtStep(a21, b21, CombatStep.DAMAGE_RESOLUTION, t21.alice());
        cb21.set(Attributes.ACTING_DAMAGE_INFLICTED_ROUND, 1);
        t21.playCardAction(t21.alice(), c21, 1, a21,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobHand21.id().toString()));
        assertThat(bobHand21.region()).isEqualTo(Region.ASH_HEAP);

        // 22. Liquefy the Mortal Coil (101111) [vic]: burns 3 blood from younger vampire
        CardTestHarness t22 = CardTestHarness.twoPlayer();
        CardView a22 = t22.spawnVampire(t22.alice(), ADHIAMBO, 5); // cap 6
        CardView b22 = t22.spawnVampire(t22.bob(), ADELAIDE, 4); // cap 4
        CardView c22 = t22.spawnHandCard(t22.alice(), "101111");
        CombatView cb22 = t22.startCombatAtStep(a22, b22, CombatStep.CHOOSE_STRIKES, t22.alice());
        t22.playCardAction(t22.alice(), c22, 0, a22);
        assertThat(cb22.declaredStrike(a22.id())).isPresent();

        // 23. Machine Blitz (101137) [THA]: ranged strike against opponent with weapon
        CardTestHarness t23 = CardTestHarness.twoPlayer();
        CardView a23 = t23.spawnVampire(t23.alice(), AL_ASHRAD, 5);
        CardView b23 = t23.spawnVampire(t23.bob(), ADELAIDE, 4);
        CardView bobGun23 = t23.attachInPlayCard(t23.bob(), b23, MAGNUM);
        CardView c23 = t23.spawnHandCard(t23.alice(), "101137");
        CombatView cb23 = t23.startCombatAtStep(a23, b23, CombatStep.CHOOSE_STRIKES, t23.alice());
        t23.playCardAction(t23.alice(), c23, 1, a23, Arg.of(Attributes.TARGET_CARD, bobGun23.id()));
        assertThat(cb23.declaredStrike(a23.id())).isPresent();

        // 24. Magazine (101142): attaches to gun on minion before range and stores ammo card from hand
        CardTestHarness t24 = CardTestHarness.twoPlayer();
        CardView a24 = t24.spawnVampire(t24.alice(), ADELAIDE, 4);
        CardView b24 = t24.spawnVampire(t24.bob(), ABID, 5);
        CardView gun24 = t24.attachInPlayCard(t24.alice(), a24, MAGNUM);
        CardView ammo24 = t24.spawnHandCard(t24.alice(), "101160");
        CardView c24 = t24.spawnHandCard(t24.alice(), "101142");
        t24.startCombatAtStep(a24, b24, CombatStep.BEFORE_RANGE, t24.alice());
        t24.playCardAction(t24.alice(), c24, 0, a24,
                Arg.of(Attributes.TARGET_CARD, gun24.id()),
                Arg.of(Attributes.MAGAZINE_STORED_AMMO, ammo24.id()));
        assertThat(c24.attachedToId()).contains(gun24.id());
        assertThat(c24.optionalId(Attributes.MAGAZINE_STORED_AMMO)).contains(ammo24.id());

        // 25. Masque of Judas (101181) [AUS][OBF]: opponent discards 2 cards
        CardTestHarness t25 = CardTestHarness.twoPlayer();
        CardView a25 = t25.spawnVampire(t25.alice(), ABID, 5); // cap 7
        CardView b25 = t25.spawnVampire(t25.bob(), ADELAIDE, 4); // cap 4
        CardView h25a = t25.spawnHandCard(t25.bob(), COMBAT_STUB);
        CardView h25b = t25.spawnHandCard(t25.bob(), COMBAT_STUB);
        CardView c25 = t25.spawnHandCard(t25.alice(), "101181");
        t25.startCombatAtStep(a25, b25, CombatStep.BEFORE_RANGE, t25.alice());
        t25.playCardAction(t25.alice(), c25, 1, a25);
        assertThat(h25a.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(h25b.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void part2All17CombatCards() {
        // 26. Chave de Braço (102373) [POT]: hand strike +2 dmg
        CardTestHarness t26 = CardTestHarness.twoPlayer();
        CardView a26 = t26.spawnVampire(t26.alice(), AMELIA, 5);
        CardView b26 = t26.spawnVampire(t26.bob(), ADELAIDE, 4);
        CardView c26 = t26.spawnHandCard(t26.alice(), "102373");
        CombatView cb26 = t26.startCombatAtStep(a26, b26, CombatStep.CHOOSE_STRIKES, t26.alice());
        t26.playCardAction(t26.alice(), c26, 1, a26);
        assertThat(cb26.declaredStrike(a26.id())).map(DeclaredStrike::kind).contains(StrikeKind.HAND_STRIKE);

        // 27. Reality Mirror (101561): Malkavian antitribu plays combat card from opponent's ash heap as if from hand
        CardTestHarness t27 = CardTestHarness.twoPlayer();
        CardView a27 = t27.spawnVampire(t27.alice(), ALICIA, 5);
        CardView b27 = t27.spawnVampire(t27.bob(), ADELAIDE, 4);
        CardView ash27 = t27.spawnAshHeapCard(t27.bob(), COMBAT_STUB);
        CardView c27 = t27.spawnHandCard(t27.alice(), "101561");
        CombatView cb27 = t27.startCombatAtStep(a27, b27, CombatStep.CHOOSE_STRIKES, t27.alice());
        t27.playCardAction(t27.alice(), c27, 0, a27, Arg.of(Attributes.TARGET_CARD, ash27.id()));
        assertThat(cb27.declaredStrike(a27.id())).isPresent();
        assertThat(ash27.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(ash27.controllerId()).isEqualTo(t27.bob().id());

        // 28. Shared Strength (101756) [FOR]: non-combatant grants superior Fortitude to combatant
        CardTestHarness t28 = CardTestHarness.twoPlayer();
        CardView a28 = t28.spawnVampire(t28.alice(), ADELAIDE, 4);
        CardView helper28 = t28.spawnVampire(t28.alice(), AIMERY, 5);
        CardView b28 = t28.spawnVampire(t28.bob(), ABID, 5);
        CardView c28 = t28.spawnHandCard(t28.alice(), "101756");
        t28.startCombatAtStep(a28, b28, CombatStep.BEFORE_RANGE, t28.alice());
        t28.playCardAction(t28.alice(), c28, 1, helper28, Arg.of(Attributes.TARGET_CARD, a28.id()));
        assertThat(a28.enumValue(Disciplines.FORTITUDE, DisciplineLevel.class, null).value())
                .isEqualTo(DisciplineLevel.SUPERIOR);

        // 29. Spiritual Guidance (101851): Giovanni plays combat card from ash heap as if from hand (removed when burned)
        CardTestHarness t29 = CardTestHarness.twoPlayer();
        CardView a29 = t29.spawnVampire(t29.alice(), ACCORRI, 5);
        CardView b29 = t29.spawnVampire(t29.bob(), ADELAIDE, 4);
        CardView ash29 = t29.spawnAshHeapCard(t29.alice(), "101852"); // Spiritual Intervention ([nec], playable by ACCORRI)
        CardView c29 = t29.spawnHandCard(t29.alice(), "101851");
        CombatView cb29 = t29.startCombatAtStep(a29, b29, CombatStep.CHOOSE_STRIKES, t29.alice());
        t29.playCardAction(t29.alice(), c29, 0, a29, Arg.of(Attributes.TARGET_CARD, ash29.id()));
        assertThat(cb29.declaredStrike(a29.id())).isPresent();
        assertThat(ash29.region()).isEqualTo(Region.REMOVED);

        // 30. Strike at the True Flesh (101885) [QUI]: attaches round combat effect before melee weapon resolution
        CardTestHarness t30 = CardTestHarness.twoPlayer();
        CardView a30 = t30.spawnVampire(t30.alice(), ABID, 5);
        CardView b30 = t30.spawnVampire(t30.bob(), ADELAIDE, 4);
        CardView w30 = t30.attachInPlayCard(t30.alice(), a30, BANG_NAKH);
        CardView c30 = t30.spawnHandCard(t30.alice(), "101885");
        CombatView cb30 = t30.startCombatAtStep(a30, b30, CombatStep.CHOOSE_STRIKES, t30.alice());
        t30.chooseWeaponStrike(t30.alice(), w30);
        t30.chooseStrike(t30.bob(), StrikeKind.HAND_STRIKE);
        t30.playCardAction(t30.alice(), c30, 1, a30);
        assertThat(cb30.attachedEffects()).isNotEmpty();

        // 31. Stunt Cycle (101888) [POT]: long-range 4R strike + prevent 2
        CardTestHarness t31 = CardTestHarness.twoPlayer();
        CardView a31 = t31.spawnVampire(t31.alice(), AMELIA, 5);
        CardView b31 = t31.spawnVampire(t31.bob(), ADELAIDE, 4);
        CardView c31 = t31.spawnHandCard(t31.alice(), "101888");
        CombatView cb31 = t31.startCombatAtStep(a31, b31, CombatStep.CHOOSE_STRIKES, t31.alice());
        cb31.setRange(CombatRange.LONG);
        t31.playCardAction(t31.alice(), c31, 1, a31);
        assertThat(cb31.declaredStrike(a31.id())).isPresent();

        // 32. Stutter-Step (101889) [CEL]: close-range hand strike + dodge
        CardTestHarness t32 = CardTestHarness.twoPlayer();
        CardView a32 = t32.spawnVampire(t32.alice(), ABID, 5);
        CardView b32 = t32.spawnVampire(t32.bob(), ADELAIDE, 4);
        CardView c32 = t32.spawnHandCard(t32.alice(), "101889");
        CombatView cb32 = t32.startCombatAtStep(a32, b32, CombatStep.CHOOSE_STRIKES, t32.alice());
        t32.playCardAction(t32.alice(), c32, 1, a32);
        assertThat(cb32.declaredStrike(a32.id())).map(DeclaredStrike::kind).contains(StrikeKind.HAND_STRIKE);

        // 33. Sword of the Righteous (101921) [VAL]: enhances melee weapon & grants 1 prevention
        CardTestHarness t33 = CardTestHarness.twoPlayer();
        CardView a33 = t33.spawnVampire(t33.alice(), ADONAI, 5);
        CardView b33 = t33.spawnVampire(t33.bob(), ADELAIDE, 4);
        CardView w33 = t33.attachInPlayCard(t33.alice(), a33, BANG_NAKH);
        CardView c33 = t33.spawnHandCard(t33.alice(), "101921");
        CombatView cb33 = t33.startCombatAtStep(a33, b33, CombatStep.BEFORE_RANGE, t33.alice());
        t33.playCardAction(t33.alice(), c33, 2, a33, Arg.of(Attributes.TARGET_CARD, w33.id()));
        assertThat(cb33.attachedEffects()).isNotEmpty();

        // 34. Target Hand (101938): Aim played at choose strikes
        CardTestHarness t34 = CardTestHarness.twoPlayer();
        CardView a34 = t34.spawnVampire(t34.alice(), ADELAIDE, 4);
        CardView b34 = t34.spawnVampire(t34.bob(), ABID, 5);
        CardView c34 = t34.spawnHandCard(t34.alice(), "101938");
        CombatView cb34 = t34.startCombatAtStep(a34, b34, CombatStep.CHOOSE_STRIKES, t34.alice());
        t34.playCardAction(t34.alice(), c34, 0, a34);
        assertThat(cb34.attachedEffects()).isNotEmpty();

        // 35. Target Head (101939): Aim played at choose strikes
        CardTestHarness t35 = CardTestHarness.twoPlayer();
        CardView a35 = t35.spawnVampire(t35.alice(), ADELAIDE, 4);
        CardView b35 = t35.spawnVampire(t35.bob(), ABID, 5);
        CardView c35 = t35.spawnHandCard(t35.alice(), "101939");
        CombatView cb35 = t35.startCombatAtStep(a35, b35, CombatStep.CHOOSE_STRIKES, t35.alice());
        t35.playCardAction(t35.alice(), c35, 0, a35, Arg.of(Attributes.OPTION, "NONE"));
        assertThat(cb35.attachedEffects()).isNotEmpty();

        // 36. Target Leg (101940): Aim played at choose strikes
        CardTestHarness t36 = CardTestHarness.twoPlayer();
        CardView a36 = t36.spawnVampire(t36.alice(), ADELAIDE, 4);
        CardView b36 = t36.spawnVampire(t36.bob(), ABID, 5);
        CardView c36 = t36.spawnHandCard(t36.alice(), "101940");
        CombatView cb36 = t36.startCombatAtStep(a36, b36, CombatStep.CHOOSE_STRIKES, t36.alice());
        t36.playCardAction(t36.alice(), c36, 0, a36);
        assertThat(cb36.attachedEffects()).isNotEmpty();

        // 37. Target Retainer (101941): Aim played at choose strikes
        CardTestHarness t37 = CardTestHarness.twoPlayer();
        CardView a37 = t37.spawnVampire(t37.alice(), ADELAIDE, 4);
        CardView b37 = t37.spawnVampire(t37.bob(), ABID, 5);
        CardView c37 = t37.spawnHandCard(t37.alice(), "101941");
        CombatView cb37 = t37.startCombatAtStep(a37, b37, CombatStep.CHOOSE_STRIKES, t37.alice());
        t37.playCardAction(t37.alice(), c37, 0, a37);
        assertThat(cb37.attachedEffects()).isNotEmpty();

        // 38. Tortured Confession (101996): usable when opposing vampire goes to torpor, ends combat
        CardTestHarness t38 = CardTestHarness.twoPlayer();
        CardView a38 = t38.spawnVampire(t38.alice(), ABID, 5);
        CardView b38 = t38.spawnVampire(t38.bob(), ADELAIDE, 4);
        CardView c38 = t38.spawnHandCard(t38.alice(), "101996");
        CombatView cb38 = t38.startCombatAtStep(a38, b38, CombatStep.DAMAGE_RESOLUTION, t38.alice());
        cb38.recordPendingRegionChange(new PendingRegionChange(
                b38.id(), Region.TORPOR, RegionChangeCause.UNMENDED_DAMAGE));
        t38.playCardAction(t38.alice(), c38, 0, a38, Arg.of(Attributes.OPTION, "YES"));
        assertThat(cb38.step()).isEqualTo(CombatStep.END_OF_COMBAT);

        // 39. Tracker's Mark (102003): Salubri antitribu attaches to opposing minion after damage loss
        CardTestHarness t39 = CardTestHarness.twoPlayer();
        CardView a39 = t39.spawnVampire(t39.alice(), ADONAI, 5);
        CardView b39 = t39.spawnVampire(t39.bob(), ADELAIDE, 4);
        CardView c39 = t39.spawnHandCard(t39.alice(), "102003");
        CombatView cb39 = t39.startCombatAtStep(a39, b39, CombatStep.DAMAGE_RESOLUTION, t39.alice());
        cb39.recordBloodLostToDamage(b39.id(), 1);
        t39.playCardAction(t39.alice(), c39, 0, a39);
        assertThat(c39.attachedToId()).contains(b39.id());

        // 40. Twisting the Knife (102051) [POT]: adds +1 damage when inflicting 3+ hand/melee damage
        CardTestHarness t40 = CardTestHarness.twoPlayer();
        CardView a40 = t40.spawnVampire(t40.alice(), AMELIA, 5);
        CardView b40 = t40.spawnVampire(t40.bob(), ADELAIDE, 4);
        CardView c40 = t40.spawnHandCard(t40.alice(), "102051");
        CombatView cb40 = t40.startCombatAtStep(a40, b40, CombatStep.DAMAGE_RESOLUTION, t40.alice());
        cb40.addPendingDamagePacket(DamagePacket.builder()
                .packetId(cb40.nextDamageSequence()).targetMinionId(b40.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(a40.id())
                .damageType(DamageType.NORMAL).initialAmount(3).fromHandStrike(true).build());
        t40.playCardAction(t40.alice(), c40, 1, a40);
        assertThat(cb40.pendingDamagePackets().getFirst().initialAmount()).isEqualTo(4);

        // 41. Unholy Penance (102072) [PRE]: Strike: combat ends
        CardTestHarness t41 = CardTestHarness.twoPlayer();
        CardView a41 = t41.spawnVampire(t41.alice(), AMELIA, 5);
        CardView b41 = t41.spawnVampire(t41.bob(), ADELAIDE, 4);
        CardView c41 = t41.spawnHandCard(t41.alice(), "102072");
        CombatView cb41 = t41.startCombatAtStep(a41, b41, CombatStep.CHOOSE_STRIKES, t41.alice());
        t41.playCardAction(t41.alice(), c41, 1, a41);
        assertThat(cb41.declaredStrike(a41.id())).map(DeclaredStrike::kind).contains(StrikeKind.COMBAT_ENDS);

        // 42. Zip Gun (102208): equips onto minion as permanent gun before range
        CardTestHarness t42 = CardTestHarness.twoPlayer();
        CardView a42 = t42.spawnVampire(t42.alice(), ADELAIDE, 4);
        CardView b42 = t42.spawnVampire(t42.bob(), ABID, 5);
        CardView c42 = t42.spawnHandCard(t42.alice(), "102208");
        t42.startCombatAtStep(a42, b42, CombatStep.BEFORE_RANGE, t42.alice());
        t42.playCardAction(t42.alice(), c42, 0, a42);
        assertThat(c42.attachedToId()).contains(a42.id());
        assertThat(c42.optionalCard().flatMap(Card::weaponDefinition)).isPresent();
    }
}
