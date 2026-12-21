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
 * Integration tests for all 52 Wave 19 Combat cards implemented in
 * {@code net.vekn.vtes.cards.library.combat}.
 */
class CombatWave19Test {

    // Verified test vampires
    private static final String THE_BARON = "200167";       // Samedi 9 FOR NEC OBF THN dom
    private static final String ADONAI = "200014";          // Salubri anti 7 AUS VAL for
    private static final String AL_ASHRAD = "200035";       // Banu Haqim 9 CEL QUI THA aus obf
    private static final String AMAVI = "200066";           // Akunanse 8 Laibon ABO ANI FOR pre pro
    private static final String ADHIAMBO = "200013";        // Tzimisce 6 ANI VIC pot
    private static final String ALEXIS = "200050";          // Ravnos 8 CEL CHI OBF PRO for
    private static final String BB_ILSE = "200628";         // Blood Brother G2 6 POT SAN for pro
    private static final String BB_BARRY = "200170";        // Blood Brother G2 5 ani for pot san vic
    private static final String ANKH = "200099";            // Ministry 6 PRE SER obf
    private static final String ARCADIAN = "200127";        // Kiasyd 8 DOM MYT OBT chi
    private static final String GIOTTO = "200520";          // Baali 7 DAI OBF for pot pre
    private static final String AMELIA = "200071";          // Brujah anti 7 CEL POT PRE
    private static final String ALABASTROM = "200039";      // Gargoyle 7 POT VIS aus cel for FLIGHT
    private static final String ADELAIDE = "200012";        // Malkavian 4
    private static final String ADRINO = "201664";          // Tzimisce 8 Anarch ANI DOM PRO pot
    private static final String ANARCH_ZACK = "201499";     // Gangrel 6 Anarch ANI PRO for pot

    // Helper cards
    private static final String MAGNUM = "100001";          // .44 Magnum (ranged gun, pool 2)
    private static final String BANG_NAKH = "100130";       // Bang Nakh (melee weapon, pool 2)
    private static final String RAVEN_SPY = "101550";       // Raven Spy (retainer)
    private static final String BRIGITTE = "100254";        // Brigitte Gebauer (ally, pool 2)
    private static final String AYE = "100120";             // Aye
    private static final String ORUN = "101331";            // Orun

    private static final List<String> ALL_52_IDS = List.of(
            // Part 1 (32)
            "100105", "100113", "100121", "100153", "100190", "100238", "100282", "100304",
            "100363", "100370", "100392", "100443", "100489", "100496", "100497", "100538",
            "100555", "100580", "100625", "100711", "100753", "100763", "100783", "100836",
            "100850", "100915", "100958", "100971", "100980", "101005", "101027", "101160",
            // Part 2 (20)
            "101044", "101244", "101269", "101314", "101330", "101485", "101525", "101544",
            "101626", "101648", "101684", "101689", "101694", "101770", "101771", "101795",
            "101869", "101923", "101979", "102188");

    @Test
    void all52Wave19CombatCardsAreRegisteredWithRealDefinitions() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : ALL_52_IDS) {
            Card card = t.game().cards().byId(id);
            assertThat(card).as("Missing Wave 19 card: %s", id).isNotNull();
            assertThat(card.gameActionIds())
                    .as("Card %s (%s) must declare at least one gameAction", id, card.name())
                    .isNotEmpty();
        }
    }

    @Test
    void part1Batch1AshesToAshesThroughDisguisedWeapon() {
        // 1. Ashes to Ashes (100105) [THN]: prevents damage, unlocks, gains 2 blood, goes to torpor
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView baron = t1.spawnVampire(t1.alice(), THE_BARON, 4);
        CardView opp1 = t1.spawnVampire(t1.bob(), ADELAIDE, 4);
        CardView ata = t1.spawnHandCard(t1.alice(), "100105");
        CombatView c1 = t1.startCombatAtStep(baron, opp1, CombatStep.DAMAGE_RESOLUTION, t1.alice());
        c1.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c1.nextDamageSequence()).targetMinionId(baron.id())
                .sourceKind(DamageSourceKind.MINION).sourceEntityId(opp1.id())
                .damageType(DamageType.NORMAL).initialAmount(3).build());
        baron.set(Attributes.LOCKED, true);
        t1.playCardAction(t1.alice(), ata, 2, baron);
        assertThat(c1.isGoingToTorpor(baron.id())).isTrue();
        assertThat(c1.step()).isEqualTo(CombatStep.END_OF_ROUND);
        assertThat(baron.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(baron.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t1.passCombatStep(); // END_OF_ROUND -> END_OF_COMBAT
        t1.finishCombat();
        assertThat(baron.region()).isEqualTo(Region.TORPOR);

        // 2. Aura Reading (100113) [AUS]: +2 hand size during combat
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView adonai = t2.spawnVampire(t2.alice(), ADONAI, 5);
        CardView opp2 = t2.spawnVampire(t2.bob(), ADELAIDE, 4);
        CardView ar = t2.spawnHandCard(t2.alice(), "100113");
        int hsBefore = t2.alice().handSize();
        t2.startCombatAtStep(adonai, opp2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playCardAction(t2.alice(), ar, 1, adonai);
        assertThat(t2.alice().handSize()).isEqualTo(hsBefore + 2);

        // 3. Baal's Bloody Talons (100121) [QUI]: playable in RESOLVE_STRIKES, upgrades melee weapon to +1 aggravated
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView ashrad = t3.spawnVampire(t3.alice(), AL_ASHRAD, 5);
        CardView opp3 = t3.spawnVampire(t3.bob(), ADELAIDE, 4);
        CardView melee = t3.attachInPlayCard(t3.alice(), ashrad, BANG_NAKH);
        CardView bbt = t3.spawnHandCard(t3.alice(), "100121");
        CombatView c3 = t3.startCombatAtStep(ashrad, opp3, CombatStep.CHOOSE_STRIKES, t3.alice());
        t3.chooseWeaponStrike(t3.alice(), melee);
        t3.chooseStrike(t3.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c3.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        t3.playCardAction(t3.alice(), bbt, 1, ashrad);
        t3.passCombatImpulse(t3.bob());
        DamagePacket meleePkt = c3.pendingDamagePackets().stream()
                .filter(p -> opp3.id().equals(p.targetMinionId()))
                .findFirst()
                .orElseThrow();
        assertThat(meleePkt.damageType()).isEqualTo(DamageType.AGGRAVATED);
        assertThat(meleePkt.initialAmount()).isEqualTo(4);

        // 4. Bestial Vengeance (100153) [ANI]: frenzy immunity + 2 damage during strike resolution
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView amavi = t4.spawnVampire(t4.alice(), AMAVI, 6);
        CardView opp4 = t4.spawnVampire(t4.bob(), ADELAIDE, 4);
        CardView ret = t4.attachInPlayCard(t4.alice(), amavi, RAVEN_SPY);
        CardView bv = t4.spawnHandCard(t4.alice(), "100153");
        CombatView c4 = t4.startCombatAtStep(amavi, opp4, CombatStep.BEFORE_RANGE, t4.alice());
        t4.playCardAction(t4.alice(), bv, 1, amavi, Arg.of(Attributes.TARGET_CARD, ret.id()));
        assertThat(c4.isFrenzyBlocked(amavi.id())).isTrue();

        // 5. Blissful Agony (100190) [ani]: hand strike at +1 damage
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView amavi5 = t5.spawnVampire(t5.alice(), AMAVI, 6);
        CardView opp5 = t5.spawnVampire(t5.bob(), ADELAIDE, 4);
        CardView ba = t5.spawnHandCard(t5.alice(), "100190");
        CombatView c5 = t5.startCombatAtStep(amavi5, opp5, CombatStep.CHOOSE_STRIKES, t5.alice());
        t5.playCardAction(t5.alice(), ba, 0, amavi5);
        assertThat(c5.declaredStrike(amavi5.id())).isPresent();

        // 6. Bonecraft (100238) [VIC]: attaches with -2 strength after strike resolution
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView vic = t6.spawnVampire(t6.alice(), ADHIAMBO, 5);
        CardView opp6 = t6.spawnVampire(t6.bob(), ADELAIDE, 4);
        CardView bc = t6.spawnHandCard(t6.alice(), "100238");
        CombatView c6 = t6.startCombatAtStep(vic, opp6, CombatStep.CHOOSE_STRIKES, t6.alice());
        t6.playCardAction(t6.alice(), bc, 1, vic);
        t6.chooseStrike(t6.bob(), StrikeKind.HAND_STRIKE);
        t6.passCombatStep(); // complete damage resolution -> Bonecraft attaches
        assertThat(bc.region()).isEqualTo(Region.IN_PLAY);
        assertThat(bc.attachedToId()).contains(opp6.id());

        // 7. Call the Wild Hunt (100282) [ani][pro]: immune to frenzy cards
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView zack = t7.spawnVampire(t7.alice(), ANARCH_ZACK, 5);
        CardView opp7 = t7.spawnVampire(t7.bob(), ADELAIDE, 4);
        CardView cwh = t7.spawnHandCard(t7.alice(), "100282");
        CombatView c7 = t7.startCombatAtStep(zack, opp7, CombatStep.BEFORE_RANGE, t7.alice());
        t7.playCardAction(t7.alice(), cwh, 0, zack);
        assertThat(c7.isFrenzyBlocked(zack.id())).isTrue();

        // 8. Caseless Rounds (100304): Ammo grants gun-restricted limited additional strike during RESOLVE_STRIKES
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView actor8 = t8.spawnVampire(t8.alice(), AMELIA, 5);
        CardView opp8 = t8.spawnVampire(t8.bob(), ADELAIDE, 4);
        CardView gun8 = t8.attachInPlayCard(t8.alice(), actor8, MAGNUM);
        CardView cr = t8.spawnHandCard(t8.alice(), "100304");
        CombatView c8 = t8.startCombatAtStep(actor8, opp8, CombatStep.CHOOSE_STRIKES, t8.alice());
        t8.chooseWeaponStrike(t8.alice(), gun8);
        t8.chooseStrike(t8.bob(), StrikeKind.HAND_STRIKE);
        t8.playCardAction(t8.alice(), cr, 0, actor8);
        assertThat(c8.additionalStrikes(actor8.id())).isEqualTo(1);
        assertThat(c8.optionalId(Attributes.ACTING_RESTRICTED_ADDITIONAL_STRIKE_WEAPON)).contains(gun8.id());

        // 9. Clockwerx (100363) [SAN]: moves equipment from same-circle Blood Brother (Torrance: Ilse + Karl)
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView ilse = t9.spawnVampire(t9.alice(), BB_ILSE, 5);
        CardView karl = t9.spawnVampire(t9.alice(), "200755", 5);
        CardView opp9 = t9.spawnVampire(t9.bob(), ADELAIDE, 4);
        CardView eq9 = t9.attachInPlayCard(t9.alice(), karl, MAGNUM);
        CardView cw = t9.spawnHandCard(t9.alice(), "100363");
        t9.startCombatAtStep(ilse, opp9, CombatStep.BEFORE_STRIKES, t9.alice());
        t9.playCardAction(t9.alice(), cw, 1, ilse, Arg.of(Attributes.TARGET_CARD, eq9.id()));
        assertThat(eq9.attachedToId()).contains(ilse.id());

        // 10. Cobra Fangs (100370) [ser]: hand strike marks ally for burn after action/combat
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView ser = t10.spawnVampire(t10.alice(), ANKH, 5);
        CardView ally10 = t10.spawnAlly(t10.bob(), BRIGITTE, 3);
        CardView cf = t10.spawnHandCard(t10.alice(), "100370");
        t10.startCombatAtStep(ser, ally10, CombatStep.CHOOSE_STRIKES, t10.alice());
        t10.playCardAction(t10.alice(), cf, 0, ser);
        t10.chooseStrike(t10.bob(), StrikeKind.HAND_STRIKE);
        t10.finishCombat();
        assertThat(ally10.region()).isEqualTo(Region.ASH_HEAP);

        // 11. Concealed Weapon (100392): equips non-unique <3 pool weapon from hand
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView actor11 = t11.spawnVampire(t11.alice(), AMELIA, 5);
        CardView opp11 = t11.spawnVampire(t11.bob(), ADELAIDE, 4);
        CardView gun11 = t11.spawnHandCard(t11.alice(), MAGNUM);
        CardView conw = t11.spawnHandCard(t11.alice(), "100392");
        t11.startCombatAtStep(actor11, opp11, CombatStep.BEFORE_RANGE, t11.alice());
        t11.playCardAction(t11.alice(), conw, 0, actor11, Arg.of(Attributes.TARGET_CARD, gun11.id()));
        assertThat(gun11.region()).isEqualTo(Region.IN_PLAY);
        assertThat(gun11.attachedToId()).contains(actor11.id());

        // 12. Creeping Infection (100443) [THN]: hand strike attaches to opposing minion
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView baron12 = t12.spawnVampire(t12.alice(), THE_BARON, 5);
        CardView opp12 = t12.spawnVampire(t12.bob(), ADELAIDE, 4);
        CardView ci = t12.spawnHandCard(t12.alice(), "100443");
        t12.startCombatAtStep(baron12, opp12, CombatStep.CHOOSE_STRIKES, t12.alice());
        t12.playCardAction(t12.alice(), ci, 1, baron12);
        t12.chooseStrike(t12.bob(), StrikeKind.HAND_STRIKE);
        assertThat(ci.region()).isEqualTo(Region.IN_PLAY);
        assertThat(ci.attachedToId()).contains(opp12.id());

        // 13. Dam the Heart's River (100489) [QUI]: attaches combat buff & strike surcharge
        CardTestHarness t13 = CardTestHarness.twoPlayer();
        CardView qui13 = t13.spawnVampire(t13.alice(), AL_ASHRAD, 5);
        CardView opp13 = t13.spawnVampire(t13.bob(), ADELAIDE, 4);
        CardView dhr = t13.spawnHandCard(t13.alice(), "100489");
        CombatView c13 = t13.startCombatAtStep(qui13, opp13, CombatStep.BEFORE_RANGE, t13.alice());
        t13.playCardAction(t13.alice(), dhr, 1, qui13);
        assertThat(c13.hasPlayedCombatCardInCombat(qui13.id(), "100489")).isTrue();

        // 14. Darkling Trickery (100496) [obt]: press to end combat
        CardTestHarness t14 = CardTestHarness.twoPlayer();
        CardView obt14 = t14.spawnVampire(t14.alice(), ARCADIAN, 5);
        CardView opp14 = t14.spawnVampire(t14.bob(), ADELAIDE, 4);
        CardView dt = t14.spawnHandCard(t14.alice(), "100496");
        CombatView c14 = t14.startCombatAtStep(obt14, opp14, CombatStep.PRESS, t14.alice());
        c14.setPressContinues(true);
        t14.playCardAction(t14.alice(), dt, 0, obt14);
        assertThat(c14.pressContinues()).isFalse();

        // 15. Darkness Within (100497) [OBT]: puts card in play, grants maneuver, drains on strike resolve
        CardTestHarness t15 = CardTestHarness.twoPlayer();
        CardView obt15 = t15.spawnVampire(t15.alice(), ARCADIAN, 5);
        CardView opp15 = t15.spawnVampire(t15.bob(), ADELAIDE, 4);
        CardView dw = t15.spawnHandCard(t15.alice(), "100497");
        CombatView c15 = t15.startCombatAtStep(obt15, opp15, CombatStep.BEFORE_RANGE, t15.alice());
        t15.playCardAction(t15.alice(), dw, 1, obt15);
        assertThat(c15.hasPlayedCombatCardInCombat(obt15.id(), "100497")).isTrue();
        assertThat(dw.region()).isEqualTo(Region.IN_PLAY);

        // 16. Devil-Channel: Feet (100538) [ABO]: dodge + press + locks Aye to unlock
        CardTestHarness t16 = CardTestHarness.twoPlayer();
        CardView amavi16 = t16.spawnVampire(t16.alice(), AMAVI, 6);
        CardView opp16 = t16.spawnVampire(t16.bob(), ADELAIDE, 4);
        CardView aye16 = t16.attachInPlayCard(t16.alice(), amavi16, AYE);
        amavi16.set(Attributes.LOCKED, true);
        CardView dcf = t16.spawnHandCard(t16.alice(), "100538");
        t16.startCombatAtStep(amavi16, opp16, CombatStep.CHOOSE_STRIKES, t16.alice());
        t16.playCardAction(t16.alice(), dcf, 2, amavi16);
        assertThat(aye16.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(amavi16.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 17. Disguised Weapon (100555) [OBF]: equips weapon during choose strikes
        CardTestHarness t17 = CardTestHarness.twoPlayer();
        CardView obf17 = t17.spawnVampire(t17.alice(), THE_BARON, 5);
        CardView opp17 = t17.spawnVampire(t17.bob(), ADELAIDE, 4);
        CardView gun17 = t17.spawnHandCard(t17.alice(), MAGNUM);
        CardView dw17 = t17.spawnHandCard(t17.alice(), "100555");
        t17.startCombatAtStep(obf17, opp17, CombatStep.CHOOSE_STRIKES, t17.alice());
        t17.playCardAction(t17.alice(), dw17, 1, obf17, Arg.of(Attributes.TARGET_CARD, gun17.id()));
        assertThat(gun17.attachedToId()).contains(obf17.id());
    }

    @Test
    void part1Batch2DragonsBreathThroughManstopperRounds() {
        // 18. Dragon's Breath Rounds (100580): Ammo adds separate +2 aggravated packet and burns gun after resolution
        CardTestHarness t18 = CardTestHarness.twoPlayer();
        CardView a18 = t18.spawnVampire(t18.alice(), AMELIA, 5);
        CardView o18 = t18.spawnVampire(t18.bob(), ADELAIDE, 4);
        CardView g18 = t18.attachInPlayCard(t18.alice(), a18, MAGNUM);
        CardView dbr = t18.spawnHandCard(t18.alice(), "100580");
        CombatView c18 = t18.startCombatAtStep(a18, o18, CombatStep.CHOOSE_STRIKES, t18.alice());
        t18.chooseWeaponStrike(t18.alice(), g18);
        t18.chooseStrike(t18.bob(), StrikeKind.HAND_STRIKE);
        t18.playCardAction(t18.alice(), dbr, 0, a18);
        t18.passCombatStep(); // resolve strikes -> base 2 normal + separate 2 aggravated, gun burned
        assertThat(c18.pendingDamagePackets())
                .anyMatch(p -> o18.id().equals(p.targetMinionId())
                        && p.damageType() == DamageType.NORMAL && p.initialAmount() == 2)
                .anyMatch(p -> o18.id().equals(p.targetMinionId())
                        && p.damageType() == DamageType.AGGRAVATED && p.initialAmount() == 2);
        assertThat(g18.region()).isEqualTo(Region.ASH_HEAP);

        // 19. Elemental Stoicism (100625) [for][obf]: treats aggravated damage as normal
        CardTestHarness t19 = CardTestHarness.twoPlayer();
        CardView baron19 = t19.spawnVampire(t19.alice(), THE_BARON, 5);
        CardView o19 = t19.spawnVampire(t19.bob(), ADELAIDE, 4);
        CardView es = t19.spawnHandCard(t19.alice(), "100625");
        CombatView c19 = t19.startCombatAtStep(baron19, o19, CombatStep.BEFORE_RANGE, t19.alice());
        t19.playCardAction(t19.alice(), es, 1, baron19);
        assertThat(c19.attachedEffects()).anyMatch(e -> e.definition().treatAggravatedAsNormal());

        // 20. Fear of the Void Below (100711) [DAI]: defaults to long range + press to end
        CardTestHarness t20 = CardTestHarness.twoPlayer();
        CardView dai20 = t20.spawnVampire(t20.alice(), GIOTTO, 5);
        CardView o20 = t20.spawnVampire(t20.bob(), ADELAIDE, 4);
        CardView fvb = t20.spawnHandCard(t20.alice(), "100711");
        CombatView c20 = t20.startCombatAtStep(dai20, o20, CombatStep.BEFORE_RANGE, t20.alice());
        t20.playCardAction(t20.alice(), fvb, 2, dai20);
        assertThat(c20.range()).isEqualTo(CombatRange.LONG);

        // 21. Focus the Blood (100753): Banu Haqim attaches card & gains 1 blood
        CardTestHarness t21 = CardTestHarness.twoPlayer();
        CardView bh21 = t21.spawnVampire(t21.alice(), AL_ASHRAD, 5);
        CardView o21 = t21.spawnVampire(t21.bob(), ADELAIDE, 4);
        CardView ftb = t21.spawnHandCard(t21.alice(), "100753");
        t21.startCombatAtStep(bh21, o21, CombatStep.BEFORE_RANGE, t21.alice());
        t21.playCardAction(t21.alice(), ftb, 0, bh21);
        assertThat(bh21.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);
        assertThat(ftb.attachedToId()).contains(bh21.id());

        // 22. Forearm Block (100763): strike + first strike scope
        CardTestHarness t22 = CardTestHarness.twoPlayer();
        CardView a22 = t22.spawnVampire(t22.alice(), AMELIA, 5);
        CardView o22 = t22.spawnVampire(t22.bob(), ADELAIDE, 4);
        CardView fb = t22.spawnHandCard(t22.alice(), "100763");
        CombatView c22 = t22.startCombatAtStep(a22, o22, CombatStep.CHOOSE_STRIKES, t22.alice());
        t22.playCardAction(t22.alice(), fb, 0, a22);
        assertThat(c22.declaredStrike(a22.id())).isPresent();

        // 23. Fractura (100783) [cel]: dodge
        CardTestHarness t23 = CardTestHarness.twoPlayer();
        CardView cel23 = t23.spawnVampire(t23.alice(), AMELIA, 5);
        CardView o23 = t23.spawnVampire(t23.bob(), ADELAIDE, 4);
        CardView frac = t23.spawnHandCard(t23.alice(), "100783");
        CombatView c23 = t23.startCombatAtStep(cel23, o23, CombatStep.CHOOSE_STRIKES, t23.alice());
        t23.playCardAction(t23.alice(), frac, 0, cel23);
        assertThat(c23.declaredStrike(cel23.id()).map(DeclaredStrike::kind)).contains(StrikeKind.DODGE);

        // 24. Glaser Rounds (100836): Ammo +2 damage on 2nd strike with gun (RESOLVE_STRIKES)
        CardTestHarness t24 = CardTestHarness.twoPlayer();
        CardView a24 = t24.spawnVampire(t24.alice(), AMELIA, 5);
        CardView o24 = t24.spawnVampire(t24.bob(), ADELAIDE, 4);
        CardView g24 = t24.attachInPlayCard(t24.alice(), a24, MAGNUM);
        CardView gr = t24.spawnHandCard(t24.alice(), "100836");
        CombatView c24 = t24.startCombatAtStep(a24, o24, CombatStep.CHOOSE_STRIKES, t24.alice());
        c24.set(Attributes.GUN_STRIKE_COUNTS_COMBAT, g24.id() + "=1");
        t24.chooseWeaponStrike(t24.alice(), g24);
        t24.chooseStrike(t24.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c24.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        t24.playCardAction(t24.alice(), gr, 0, a24);
        t24.passCombatStep();
        assertThat(c24.pendingDamagePackets()).anyMatch(p -> o24.id().equals(p.targetMinionId())
                && p.initialAmount() == 4);

        // 25. Grasp of the Python (100850) [SER]: hand strike + press to continue
        CardTestHarness t25 = CardTestHarness.twoPlayer();
        CardView ser25 = t25.spawnVampire(t25.alice(), ANKH, 5);
        CardView o25 = t25.spawnVampire(t25.bob(), ADELAIDE, 4);
        CardView gop = t25.spawnHandCard(t25.alice(), "100850");
        CombatView c25 = t25.startCombatAtStep(ser25, o25, CombatStep.CHOOSE_STRIKES, t25.alice());
        t25.playCardAction(t25.alice(), gop, 1, ser25);
        assertThat(c25.declaredStrike(ser25.id()).map(DeclaredStrike::kind)).contains(StrikeKind.HAND_STRIKE);

        // 26. Hexe (100915) [dai]: 2R damage
        CardTestHarness t26 = CardTestHarness.twoPlayer();
        CardView dai26 = t26.spawnVampire(t26.alice(), GIOTTO, 5);
        CardView o26 = t26.spawnVampire(t26.bob(), ADELAIDE, 4);
        CardView hexe = t26.spawnHandCard(t26.alice(), "100915");
        CombatView c26 = t26.startCombatAtStep(dai26, o26, CombatStep.CHOOSE_STRIKES, t26.alice());
        t26.playCardAction(t26.alice(), hexe, 0, dai26);
        t26.chooseStrike(t26.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c26.pendingDamagePackets()).anyMatch(p -> o26.id().equals(p.targetMinionId())
                && p.initialAmount() == 2);

        // 27. Immense Size (100958) [VIC]: attaches grapple lockout & press
        CardTestHarness t27 = CardTestHarness.twoPlayer();
        CardView vic27 = t27.spawnVampire(t27.alice(), ADHIAMBO, 5);
        CardView o27 = t27.spawnVampire(t27.bob(), ADELAIDE, 4);
        CardView isz = t27.spawnHandCard(t27.alice(), "100958");
        CombatView c27 = t27.startCombatAtStep(vic27, o27, CombatStep.BEFORE_RANGE, t27.alice());
        t27.playCardAction(t27.alice(), isz, 1, vic27);
        assertThat(c27.hasPlayedCombatCardInCombat(vic27.id(), "100958")).isTrue();
        assertThat(c27.isGrappleCardForbidden(o27.id())).isTrue();

        // 28. Increased Strength (100971) [POT]: attaches Potence damage buff
        CardTestHarness t28 = CardTestHarness.twoPlayer();
        CardView pot28 = t28.spawnVampire(t28.alice(), AMELIA, 5);
        CardView o28 = t28.spawnVampire(t28.bob(), ADELAIDE, 4);
        CardView inc = t28.spawnHandCard(t28.alice(), "100971");
        CombatView c28 = t28.startCombatAtStep(pot28, o28, CombatStep.BEFORE_RANGE, t28.alice());
        t28.playCardAction(t28.alice(), inc, 1, pot28);
        assertThat(c28.attachedEffects()).anyMatch(e -> "100971:POT".equals(e.definition().id()));

        // 29. Infernal Pursuit (100980) [CEL]: draws additional card
        CardTestHarness t29 = CardTestHarness.twoPlayer();
        CardView cel29 = t29.spawnVampire(t29.alice(), AMELIA, 5);
        CardView o29 = t29.spawnVampire(t29.bob(), ADELAIDE, 4);
        t29.spawnLibraryCard(t29.alice(), MAGNUM);
        CardView ip = t29.spawnHandCard(t29.alice(), "100980");
        CombatView c29 = t29.startCombatAtStep(cel29, o29, CombatStep.BEFORE_RANGE, t29.alice());
        t29.playCardAction(t29.alice(), ip, 1, cel29);
        assertThat(c29.optionalString(Attributes.INFERNAL_PURSUIT_PLAYERS).orElse(""))
                .contains(t29.alice().id().toString());

        // 30. Invoke Poison Glands (101005) [ABO]: hand strike +X Orun damage
        CardTestHarness t30 = CardTestHarness.twoPlayer();
        CardView abo30 = t30.spawnVampire(t30.alice(), AMAVI, 6);
        CardView o30 = t30.spawnVampire(t30.bob(), ADELAIDE, 4);
        t30.attachInPlayCard(t30.alice(), abo30, ORUN);
        t30.attachInPlayCard(t30.alice(), abo30, ORUN);
        CardView ipg = t30.spawnHandCard(t30.alice(), "101005");
        CombatView c30 = t30.startCombatAtStep(abo30, o30, CombatStep.CHOOSE_STRIKES, t30.alice());
        t30.playCardAction(t30.alice(), ipg, 2, abo30);
        t30.chooseStrike(t30.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c30.pendingDamagePackets()).anyMatch(p -> o30.id().equals(p.targetMinionId())
                && p.initialAmount() >= 3);

        // 31. Jua Vema (101027) [FOR]: locks Aye and treats aggravated as normal
        CardTestHarness t31 = CardTestHarness.twoPlayer();
        CardView for31 = t31.spawnVampire(t31.alice(), AMAVI, 6);
        CardView o31 = t31.spawnVampire(t31.bob(), ADELAIDE, 4);
        CardView aye31 = t31.attachInPlayCard(t31.alice(), for31, AYE);
        CardView jv = t31.spawnHandCard(t31.alice(), "101027");
        CombatView c31 = t31.startCombatAtStep(for31, o31, CombatStep.BEFORE_RANGE, t31.alice());
        t31.playCardAction(t31.alice(), jv, 1, for31,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aye31.id().toString()));
        assertThat(aye31.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(c31.attachedEffects()).anyMatch(e -> e.definition().treatAggravatedAsNormal());

        // 32. Manstopper Rounds (101160): Ammo +1 damage on gun packet
        CardTestHarness t32 = CardTestHarness.twoPlayer();
        CardView a32 = t32.spawnVampire(t32.alice(), AMELIA, 5);
        CardView o32 = t32.spawnVampire(t32.bob(), ADELAIDE, 4);
        CardView g32 = t32.attachInPlayCard(t32.alice(), a32, MAGNUM);
        CardView msr = t32.spawnHandCard(t32.alice(), "101160");
        CombatView c32 = t32.startCombatAtStep(a32, o32, CombatStep.CHOOSE_STRIKES, t32.alice());
        t32.chooseWeaponStrike(t32.alice(), g32);
        t32.chooseStrike(t32.bob(), StrikeKind.HAND_STRIKE);
        c32.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c32.nextDamageSequence()).targetMinionId(o32.id())
                .sourceKind(DamageSourceKind.CARD).sourceEntityId(g32.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());
        t32.playCardAction(t32.alice(), msr, 0, a32);
        assertThat(c32.pendingDamagePackets().getFirst().initialAmount()).isEqualTo(3);
    }

    @Test
    void part2All20CombatCards() {
        // 33. The Khabar: Honor (101044): Banu Haqim hand strike at +3 damage
        CardTestHarness t33 = CardTestHarness.twoPlayer();
        CardView bh33 = t33.spawnVampire(t33.alice(), AL_ASHRAD, 5);
        CardView o33 = t33.spawnVampire(t33.bob(), ADELAIDE, 4);
        CardView kh = t33.spawnHandCard(t33.alice(), "101044");
        CombatView c33 = t33.startCombatAtStep(bh33, o33, CombatStep.CHOOSE_STRIKES, t33.alice());
        c33.set(Attributes.CONTRACT_HUNTER_ID, bh33.id());
        t33.playCardAction(t33.alice(), kh, 0, bh33);
        t33.chooseStrike(t33.bob(), StrikeKind.HAND_STRIKE);
        assertThat(c33.pendingDamagePackets()).anyMatch(p -> o33.id().equals(p.targetMinionId())
                && p.initialAmount() >= 4);

        // 34. Morphean Blow (101244) [val]: S:CE + deferred attach & prohibits actions/blocking after combat
        CardTestHarness t34 = CardTestHarness.twoPlayer();
        CardView val34 = t34.spawnVampire(t34.alice(), ADONAI, 5);
        CardView o34 = t34.spawnVampire(t34.bob(), ADELAIDE, 4);
        CardView mb = t34.spawnHandCard(t34.alice(), "101244");
        t34.startCombatAtStep(val34, o34, CombatStep.CHOOSE_STRIKES, t34.alice());
        t34.playCardAction(t34.alice(), mb, 1, val34);
        t34.chooseStrike(t34.bob(), StrikeKind.HAND_STRIKE);
        assertThat(mb.attachedToId()).isEmpty();
        t34.finishCombat();
        assertThat(mb.attachedToId()).contains(o34.id());
        assertThat(o34.optionalString(Attributes.PROHIBITED_ACTIONS_THIS_TURN)).contains("*");

        // 35. Neebi (101269): Laibon with 3 Aye sets range to LONG before determine range
        CardTestHarness t35 = CardTestHarness.twoPlayer();
        CardView l35 = t35.spawnVampire(t35.alice(), AMAVI, 6);
        CardView o35 = t35.spawnVampire(t35.bob(), ADELAIDE, 4);
        t35.attachInPlayCard(t35.alice(), l35, AYE);
        t35.attachInPlayCard(t35.alice(), l35, AYE);
        t35.attachInPlayCard(t35.alice(), l35, AYE);
        CardView neebi = t35.spawnHandCard(t35.alice(), "101269");
        CombatView c35 = t35.startCombatAtStep(l35, o35, CombatStep.BEFORE_RANGE, t35.alice());
        t35.playCardAction(t35.alice(), neebi, 0, l35, Arg.of(Attributes.OPTION, "LONG"));
        assertThat(c35.range()).isEqualTo(CombatRange.LONG);

        // 36. Octopod (101314) [SAN]: non-combatant Blood Brother (same Torrance circle) gives 2 limited additional strikes
        CardTestHarness t36 = CardTestHarness.twoPlayer();
        CardView ilse36 = t36.spawnVampire(t36.alice(), BB_ILSE, 5);
        CardView karl36 = t36.spawnVampire(t36.alice(), "200755", 5);
        CardView o36 = t36.spawnVampire(t36.bob(), ADELAIDE, 4);
        CardView oct = t36.spawnHandCard(t36.alice(), "101314");
        CombatView c36 = t36.startCombatAtStep(karl36, o36, CombatStep.BEFORE_RANGE, t36.alice());
        t36.playCardAction(t36.alice(), oct, 1, ilse36);
        assertThat(c36.additionalStrikes(karl36.id())).isEqualTo(2);

        // 37. Orgy of Blood (101330): opposing ally being burned -> each controlled vamp gains X blood
        CardTestHarness t37 = CardTestHarness.twoPlayer();
        CardView a37 = t37.spawnVampire(t37.alice(), AMELIA, 3);
        CardView ally37 = t37.spawnAlly(t37.bob(), BRIGITTE, 2);
        CardView oob = t37.spawnHandCard(t37.alice(), "101330");
        CombatView c37 = t37.startCombatAtStep(a37, ally37, CombatStep.DAMAGE_RESOLUTION, t37.alice());
        c37.recordPendingRegionChange(new PendingRegionChange(
                ally37.id(), Region.ASH_HEAP, RegionChangeCause.UNMENDED_DAMAGE));
        t37.playCardAction(t37.alice(), oob, 0, a37);
        assertThat(a37.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(6);

        // 38. Primal Instincts (101485) [aus]: strike dodge
        CardTestHarness t38 = CardTestHarness.twoPlayer();
        CardView aus38 = t38.spawnVampire(t38.alice(), ADONAI, 5);
        CardView o38 = t38.spawnVampire(t38.bob(), ADELAIDE, 4);
        CardView pi = t38.spawnHandCard(t38.alice(), "101485");
        CombatView c38 = t38.startCombatAtStep(aus38, o38, CombatStep.CHOOSE_STRIKES, t38.alice());
        t38.playCardAction(t38.alice(), pi, 0, aus38);
        assertThat(c38.declaredStrike(aus38.id()).map(DeclaredStrike::kind)).contains(StrikeKind.DODGE);

        // 39. Putrefaction (101525) [THN]: 1 damage + attaches -1 stealth
        CardTestHarness t39 = CardTestHarness.twoPlayer();
        CardView thn39 = t39.spawnVampire(t39.alice(), THE_BARON, 5);
        CardView o39 = t39.spawnVampire(t39.bob(), ADELAIDE, 4);
        CardView put = t39.spawnHandCard(t39.alice(), "101525");
        t39.startCombatAtStep(thn39, o39, CombatStep.CHOOSE_STRIKES, t39.alice());
        t39.playCardAction(t39.alice(), put, 2, thn39);
        t39.chooseStrike(t39.bob(), StrikeKind.HAND_STRIKE);
        assertThat(put.attachedToId()).contains(o39.id());
        assertThat(o39.integerValue(Attributes.STEALTH, 0).value()).isEqualTo(-1);

        // 40. Rapid Thought (101544) [CEL]: swaps strike choice order to opponent
        CardTestHarness t40 = CardTestHarness.twoPlayer();
        CardView cel40 = t40.spawnVampire(t40.alice(), AMELIA, 5);
        CardView o40 = t40.spawnVampire(t40.bob(), ADELAIDE, 4);
        CardView rt = t40.spawnHandCard(t40.alice(), "101544");
        CombatView c40 = t40.startCombatAtStep(cel40, o40, CombatStep.CHOOSE_STRIKES, t40.alice());
        t40.playCardAction(t40.alice(), rt, 2, cel40);
        assertThat(c40.impulsePlayerId()).contains(t40.bob().id());

        // 41. Revelation of Wrath (101626) [SER]: puts 2 corruption counters if opp dealt 3+ strike damage
        CardTestHarness t41 = CardTestHarness.twoPlayer();
        CardView ser41 = t41.spawnVampire(t41.alice(), ANKH, 5);
        CardView o41 = t41.spawnVampire(t41.bob(), ADELAIDE, 4);
        CardView row = t41.spawnHandCard(t41.alice(), "101626");
        CombatView c41 = t41.startCombatAtStep(ser41, o41, CombatStep.END_OF_ROUND, t41.alice());
        c41.set(Attributes.DEFENDING_RAW_STRIKE_NORMAL_ROUND, 3);
        t41.playCardAction(t41.alice(), row, 1, ser41);
        assertThat(net.vekn.vtes.effects.standard.MinionActionResolvers.corruptionCounters(
                o41, t41.alice().id())).isEqualTo(2);

        // 42. Roll (101648) [FLIGHT]: grants maneuver and returns from ash heap to hand
        CardTestHarness t42 = CardTestHarness.twoPlayer();
        CardView fli42 = t42.spawnVampire(t42.alice(), ALABASTROM, 5);
        fli42.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
        CardView o42 = t42.spawnVampire(t42.bob(), ADELAIDE, 4);
        CardView roll = t42.spawnHandCard(t42.alice(), "101648");
        CombatView c42 = t42.startCombatAtStep(fli42, o42, CombatStep.DETERMINE_RANGE, t42.alice());
        t42.playCardAction(t42.alice(), roll, 0, fli42);
        assertThat(c42.range()).isEqualTo(CombatRange.LONG);

        // 43. Save Face (101684): non-combatant Blood Brother gives younger same-clan mandatory press
        CardTestHarness t43 = CardTestHarness.twoPlayer();
        CardView older43 = t43.spawnVampire(t43.alice(), BB_ILSE, 5);
        CardView young43 = t43.spawnVampire(t43.alice(), BB_BARRY, 3);
        CardView o43 = t43.spawnVampire(t43.bob(), AMELIA, 5);
        CardView sf = t43.spawnHandCard(t43.alice(), "101684");
        CombatView c43 = t43.startCombatAtStep(young43, o43, CombatStep.PRESS, t43.alice());
        t43.playCardAction(t43.alice(), sf, 0, older43, Arg.of(Attributes.TARGET_MINION, young43.id()));
        assertThat(c43.hasUnfulfilledMandatoryPress(young43.id())).isTrue();

        // 44. Scattershot (101689): Ammo +2 damage at close range during RESOLVE_STRIKES
        CardTestHarness t44 = CardTestHarness.twoPlayer();
        CardView a44 = t44.spawnVampire(t44.alice(), AMELIA, 5);
        CardView o44 = t44.spawnVampire(t44.bob(), ADELAIDE, 4);
        CardView g44 = t44.attachInPlayCard(t44.alice(), a44, MAGNUM);
        CardView sc = t44.spawnHandCard(t44.alice(), "101689");
        CombatView c44 = t44.startCombatAtStep(a44, o44, CombatStep.CHOOSE_STRIKES, t44.alice());
        t44.chooseWeaponStrike(t44.alice(), g44);
        t44.chooseStrike(t44.bob(), StrikeKind.HAND_STRIKE);
        c44.addPendingDamagePacket(DamagePacket.builder()
                .packetId(c44.nextDamageSequence()).targetMinionId(o44.id())
                .sourceKind(DamageSourceKind.CARD).sourceEntityId(g44.id())
                .damageType(DamageType.NORMAL).initialAmount(2).build());
        t44.playCardAction(t44.alice(), sc, 0, a44);
        assertThat(c44.pendingDamagePackets().getFirst().initialAmount()).isEqualTo(4);

        // 45. Scorpion's Touch (101694) [QUI]: hand strike + attaches -1 strength
        CardTestHarness t45 = CardTestHarness.twoPlayer();
        CardView qui45 = t45.spawnVampire(t45.alice(), AL_ASHRAD, 5);
        CardView o45 = t45.spawnVampire(t45.bob(), ADELAIDE, 4);
        CardView st = t45.spawnHandCard(t45.alice(), "101694");
        t45.startCombatAtStep(qui45, o45, CombatStep.CHOOSE_STRIKES, t45.alice());
        t45.playCardAction(t45.alice(), st, 1, qui45, Arg.of(Attributes.TARGET_CARD, ""));
        t45.chooseStrike(t45.bob(), StrikeKind.HAND_STRIKE);
        assertThat(st.attachedToId()).contains(o45.id());

        // 46. Shotgun Ritual (101770) [THA]: marks first-round ritual + press to continue
        CardTestHarness t46 = CardTestHarness.twoPlayer();
        CardView tha46 = t46.spawnVampire(t46.alice(), AL_ASHRAD, 5);
        CardView o46 = t46.spawnVampire(t46.bob(), ADELAIDE, 4);
        CardView sr = t46.spawnHandCard(t46.alice(), "101770");
        CombatView c46 = t46.startCombatAtStep(tha46, o46, CombatStep.BEFORE_RANGE, t46.alice());
        t46.playCardAction(t46.alice(), sr, 1, tha46);
        assertThat(net.vekn.vtes.effects.standard.StandardGameActions
                .allowsFirstRoundBloodSorceryStrike(t46.game(), tha46)).isTrue();

        // 47. Shoulder Drop (101771): +1 damage packet and opp cannot press this round
        CardTestHarness t47 = CardTestHarness.twoPlayer();
        CardView a47 = t47.spawnVampire(t47.alice(), AMELIA, 5);
        CardView o47 = t47.spawnVampire(t47.bob(), ADELAIDE, 4);
        CardView sd = t47.spawnHandCard(t47.alice(), "101771");
        CombatView c47 = t47.startCombatAtStep(a47, o47, CombatStep.GAIN_ADDITIONAL_STRIKE, t47.alice());
        c47.set(Attributes.HAND_DAMAGE_INFLICTED_PASS_ACTING, true);
        t47.playCardAction(t47.alice(), sd, 0, a47);
        assertThat(c47.isCannotPressThisRound(o47.id())).isTrue();
        assertThat(c47.pendingDamagePackets()).anyMatch(p -> o47.id().equals(p.targetMinionId())
                && p.initialAmount() == 1);

        // 48. Skin Trap (101795) [VIC]: opponent may burn 1 blood to strike & forbids dodge
        CardTestHarness t48 = CardTestHarness.twoPlayer();
        CardView vic48 = t48.spawnVampire(t48.alice(), ADHIAMBO, 5);
        CardView o48 = t48.spawnVampire(t48.bob(), ADELAIDE, 4);
        CardView skt = t48.spawnHandCard(t48.alice(), "101795");
        CombatView c48 = t48.startCombatAtStep(vic48, o48, CombatStep.BEFORE_RANGE, t48.alice());
        t48.playCardAction(t48.alice(), skt, 1, vic48);
        t48.provideArg(t48.bob(), Attributes.OPTION, "BURN");
        assertThat(o48.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(3);
        assertThat(c48.hasRoundUsedAction(vic48.id() + ":101795")).isTrue();

        // 49. Steely Tenacity (101869) [ani]: Anarch hand strike +1 damage + press
        CardTestHarness t49 = CardTestHarness.twoPlayer();
        CardView an49 = t49.spawnVampire(t49.alice(), ADRINO, 5);
        CardView o49 = t49.spawnVampire(t49.bob(), ADELAIDE, 4);
        CardView sten = t49.spawnHandCard(t49.alice(), "101869");
        CombatView c49 = t49.startCombatAtStep(an49, o49, CombatStep.CHOOSE_STRIKES, t49.alice());
        t49.playCardAction(t49.alice(), sten, 0, an49);
        assertThat(c49.declaredStrike(an49.id()).map(DeclaredStrike::kind)).contains(StrikeKind.HAND_STRIKE);

        // 50. Sympathetic Agony (101923) [chi][for]: opponent cannot press after dealing damage to this vampire
        CardTestHarness t50 = CardTestHarness.twoPlayer();
        CardView cf50 = t50.spawnVampire(t50.alice(), ALEXIS, 5);
        CardView o50 = t50.spawnVampire(t50.bob(), ADELAIDE, 4);
        CardView sa = t50.spawnHandCard(t50.alice(), "101923");
        CombatView c50 = t50.startCombatAtStep(cf50, o50, CombatStep.PRESS, t50.alice());
        c50.recordDamageInflicted(cf50.id(), 1);
        t50.playCardAction(t50.alice(), sa, 0, cf50);
        assertThat(c50.isCannotPressThisRound(o50.id())).isTrue();

        // 51. Three's a Crowd (101979): non-combatant Blood Brother (same Torrance circle) sets close range + press to continue
        CardTestHarness t51 = CardTestHarness.twoPlayer();
        CardView ilse51 = t51.spawnVampire(t51.alice(), BB_ILSE, 5);
        CardView karl51 = t51.spawnVampire(t51.alice(), "200755", 5);
        CardView o51 = t51.spawnVampire(t51.bob(), ADELAIDE, 4);
        CardView tac = t51.spawnHandCard(t51.alice(), "101979");
        CombatView c51 = t51.startCombatAtStep(karl51, o51, CombatStep.BEFORE_RANGE, t51.alice());
        c51.setRange(CombatRange.LONG);
        t51.playCardAction(t51.alice(), tac, 0, ilse51);
        assertThat(c51.range()).isEqualTo(CombatRange.CLOSE);

        // 52. Withering (102188) [THN]: hand strike + attaches -1 strength
        CardTestHarness t52 = CardTestHarness.twoPlayer();
        CardView thn52 = t52.spawnVampire(t52.alice(), THE_BARON, 5);
        CardView o52 = t52.spawnVampire(t52.bob(), ADELAIDE, 4);
        CardView with = t52.spawnHandCard(t52.alice(), "102188");
        t52.startCombatAtStep(thn52, o52, CombatStep.CHOOSE_STRIKES, t52.alice());
        t52.playCardAction(t52.alice(), with, 2, thn52);
        t52.chooseStrike(t52.bob(), StrikeKind.HAND_STRIKE);
        assertThat(with.attachedToId()).contains(o52.id());
    }
}
