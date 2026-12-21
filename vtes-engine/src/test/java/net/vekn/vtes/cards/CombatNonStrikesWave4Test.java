package net.vekn.vtes.cards;

import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatEffectView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Parameterized and edge-case tests for Wave 4 (24 non-strike Combat cards: damage prevention,
 * presses, maneuvers, range setters, additional strikes, and strength modifiers).
 */
class CombatNonStrikesWave4Test {

    private static final String VAMP_FOR = "201733";       // Aaradhya (ANI FOR POT PRE)
    private static final String VAMP_PRO = "200011";       // Adana de Sforza (CEL OBF POT PRE PRO)
    private static final String VAMP_CHI = "200025";       // Aidan Lyle (CHI THA)
    private static final String VAMP_DAI = "200104";       // Annazir (DAI OBF POT PRE)
    private static final String VAMP_NEC = "200019";       // Agaitas (for NEC)
    private static final String VAMP_OBT = "201575";       // Alicia Cortez (CEL OBT)
    private static final String VAMP_QUI = "200004";       // Abd al-Rashid (obf CEL QUI)
    private static final String VAMP_SPI = "200306";       // Cynthia Ingold (ani for pre SPI)
    private static final String VAMP_THA = "201623";       // Abraham DuSable (THA)
    private static final String VAMP_VAL = "200014";       // Adonai (for VAL)
    private static final String VAMP_VIS = "200039";       // Alabastrom (for POT VIS)
    private static final String VAMP_POT_SER = "200228";   // Bupe Kuila (OBF POT SER)
    private static final String VAMP_GANGREL_A = "200034"; // Aksinya Daclau (Gangrel antitribu)

    @Test
    void allWave4CardsAreMarkedImplemented() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        for (String id : List.of(
                "101608", "101876", "101082", "100089", "100076", "100021", "101793", "102054",
                "102068", "100949", "100087", "101323", "102090", "100838", "101246", "100558",
                "101883", "100376", "101744", "101714", "100925", "101741", "100738", "100553")) {
            assertThat(t.cards().byId(id).isImplemented())
                    .as("Card %s should be implemented", id)
                    .isTrue();
        }
    }

    static Stream<Arguments> directPreventionCards() {
        return Stream.of(
                Arguments.of("101608", "101608", VAMP_FOR, 1),       // Resilience [for]
                Arguments.of("101608", "101608_2", VAMP_FOR, 3),     // Resilience [FOR]
                Arguments.of("101876", "101876_3", VAMP_VIS, 1),     // Stonestrength [vis]
                Arguments.of("101876", "101876_4", VAMP_VIS, 2),     // Stonestrength [VIS]
                Arguments.of("101082", "101082", VAMP_GANGREL_A, 4), // Leathery Hide
                Arguments.of("100089", "100089", VAMP_FOR, 3),       // Armor of Vitality [for]
                Arguments.of("102068", "102068_3", VAMP_FOR, 1),     // Undying Tenacity [FOR]
                Arguments.of("100087", "100087", VAMP_FOR, 1)        // Armor of Caine's Fury [pre]
        );
    }

    @ParameterizedTest
    @MethodSource("directPreventionCards")
    void preventionCardAttachesPreventionSpecDuringDamageResolution(
            String cardId, String actionId, String defenderId, int expectedPreventAmount) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView attacker = t.spawnVampire(t.alice(), VAMP_FOR, 6);
        CardView defender = t.spawnVampire(t.bob(), defenderId, 6);
        CardView card = t.spawnHandCard(t.bob(), cardId);
        CardView bangNakh = t.attachInPlayCard(t.alice(), attacker, "100130"); // 3 dmg
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(attacker, defender, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), bangNakh);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        assertThat(combat.step()).isEqualTo(CombatStep.DAMAGE_RESOLUTION);

        t.passCombatImpulseTo(t.bob());
        t.playAction(t.bob(), actionId, defender, card);
        CombatEffectView eff = t.findCombatEffectByCard(defender, cardId);
        assertThat(eff).isNotNull();
        assertThat(eff.definition().preventionSpecs()).isNotEmpty();
        assertThat(eff.definition().preventionSpecs().getFirst().amount()).isEqualTo(expectedPreventAmount);
    }

    @Test
    void armorOfVitalitySuperiorDestroysOpposingMeleeWeapon() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView attacker = t.spawnVampire(t.alice(), VAMP_FOR, 6);
        CardView defender = t.spawnVampire(t.bob(), VAMP_FOR, 6);
        CardView sword = t.attachInPlayCard(t.alice(), attacker, "100139"); // Bastard Sword (melee)
        CardView armor = t.spawnHandCard(t.bob(), "100089");
        t.game().reconcile();

        t.startCombatAtStep(attacker, defender, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), sword);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatImpulseTo(t.bob());
        t.playAction(t.bob(), "100089_2", defender, armor);
        CombatEffectView armorEff = t.findCombatEffectByCard(defender, "100089");
        net.vekn.vtes.effects.combat.DamagePacket swordPkt = t.currentCombat().pendingDamagePackets().stream()
                .filter(p -> defender.id().equals(p.targetMinionId()))
                .findFirst()
                .orElseThrow();
        t.passCombatImpulseTo(t.bob());
        t.game().input().receive(t.bobExt(), net.vekn.vtes.messages.PreventDamage.builder()
                .gameId(t.game().id())
                .playerId(t.bob().id())
                .sourceId(armorEff.id())
                .grantId("prevent")
                .packetId(swordPkt.packetId())
                .amount(swordPkt.remaining())
                .build());
        t.game().handleAllEvents();

        assertThat(sword.region()).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void apparitionDelaysReplacementAndPreventsEachRound() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceVamp = t.spawnVampire(t.alice(), VAMP_CHI, 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_THA, 6);
        CardView app = t.spawnHandCard(t.alice(), "100076");
        t.game().reconcile();

        t.startCombatAtStep(aliceVamp, bobVamp, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), "100076_2", aliceVamp, app);

        CombatEffectView eff = t.findCombatEffectByCard(aliceVamp, "100076");
        assertThat(eff).isNotNull();
        assertThat(eff.definition().preventionSpecs().getFirst().amount()).isEqualTo(2);
        assertThat(t.alice().optionalInteger(Attributes.DELAYED_COMBAT_REPLACEMENTS, 0)).isGreaterThanOrEqualTo(1);
    }

    @Test
    void adaptabilityAndIgnoreTheSearingFlamesHandleAggravatedDamage() {
        // Adaptability [pro] treats aggravated as normal; [PRO] prevents all aggravated
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_PRO, 6);
        CardView b1 = t1.spawnVampire(t1.bob(), VAMP_THA, 6);
        CardView adapt = t1.spawnHandCard(t1.alice(), "100021");
        t1.game().reconcile();

        t1.startCombatAtStep(a1, b1, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playAction(t1.alice(), "100021", a1, adapt);
        CombatEffectView eff1 = t1.findCombatEffectByCard(a1, "100021");
        assertThat(eff1.definition().treatStrikeAggravatedAsNormal()).isTrue();

        // Ignore the Searing Flames [DAI] burns 1 blood and grants unlimited agg prevention this round
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_DAI, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_THA, 6);
        CardView ignore = t2.spawnHandCard(t2.alice(), "100949");
        t2.game().reconcile();

        t2.startCombatAtStep(a2, b2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playAction(t2.alice(), "100949_3", a2, ignore);
        assertThat(a2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(5);
        CombatEffectView eff2 = t2.findCombatEffectByCard(a2, "100949");
        assertThat(eff2.definition().immuneToAggravatedDamage()).isTrue();
    }

    @Test
    void skinOfTheAdderAndArmorOfCainesFuryAndTyphonicBeastApplyCombatBuffs() {
        // Skin of the Adder [SER]: max 1 per combat, prevent 1/round + +1 hand strike damage
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_POT_SER, 6);
        CardView b1 = t1.spawnVampire(t1.bob(), VAMP_THA, 6);
        CardView skin1 = t1.spawnHandCard(t1.alice(), "101793");
        CardView skin2 = t1.spawnHandCard(t1.alice(), "101793");
        t1.game().reconcile();

        CombatView c1 = t1.startCombatAtStep(a1, b1, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playAction(t1.alice(), "101793_2", a1, skin1);
        assertThat(c1.handStrikeDamageBonus(a1.id())).isEqualTo(1);
        assertThat(t1.game().gameActionDefinitions().byId("101793_2").isUsable(t1.game(), skin2, a1)).isFalse();

        // Armor of Caine's Fury [VAL]: blocks frenzy and prevents 2/round
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_VAL, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_THA, 6);
        CardView caine = t2.spawnHandCard(t2.alice(), "100087");
        t2.game().reconcile();

        CombatView c2 = t2.startCombatAtStep(a2, b2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playAction(t2.alice(), "100087_3", a2, caine);
        assertThat(c2.isFrenzyBlocked(a2.id())).isTrue();

        // Typhonic Beast [POT][SER]: +1 strength + prevent 1/round + press
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_POT_SER, 6);
        CardView b3 = t3.spawnVampire(t3.bob(), VAMP_THA, 6);
        CardView typh = t3.spawnHandCard(t3.alice(), "102054");
        t3.game().reconcile();

        CombatView c3 = t3.startCombatAtStep(a3, b3, CombatStep.BEFORE_RANGE, t3.alice());
        t3.playAction(t3.alice(), "102054_3", a3, typh);
        assertThat(c3.effectiveStrength(a3.id())).isEqualTo(2);
        assertThat(t3.findCombatEffectByCard(a3, "102054").definition().pressGrants()).hasSize(1);
    }

    @Test
    void undyingTenacityInferiorDefersTorporUntilEndOfCombat() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView a = t.spawnVampire(t.alice(), VAMP_FOR, 6);
        CardView b = t.spawnVampire(t.bob(), VAMP_FOR, 1); // 1 blood -> Bang Nakh sends to torpor
        CardView bangNakh = t.attachInPlayCard(t.alice(), a, "100130");
        CardView tenacity = t.spawnHandCard(t.bob(), "102068");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(a, b, CombatStep.CHOOSE_STRIKES, t.alice());
        t.chooseWeaponStrike(t.alice(), bangNakh);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.passCombatImpulse(t.alice());
        t.passCombatImpulse(t.bob()); // damage applied -> Bob is going to torpor!

        assertThat(combat.isGoingToTorpor(b.id())).isTrue();
        t.passCombatImpulseTo(t.bob());
        t.playAction(t.bob(), "102068", b, tenacity);
        assertThat(combat.hasUndeadPersistence(b.id())).isTrue();
    }

    static Stream<Arguments> pressAndManeuverCards() {
        return Stream.of(
                Arguments.of("101323", "101323", VAMP_FOR, CombatStep.PRESS, false, true),
                Arguments.of("102090", "102090_2", VAMP_PRO, CombatStep.PRESS, false, true),
                Arguments.of("100838", "100838", VAMP_PRO, CombatStep.PRESS, false, true),
                Arguments.of("100838", "100838_2", VAMP_PRO, CombatStep.DETERMINE_RANGE, true, false),
                Arguments.of("101246", "101246", VAMP_THA, CombatStep.PRESS, false, true),
                Arguments.of("101246", "101246_2", VAMP_THA, CombatStep.DETERMINE_RANGE, true, false),
                Arguments.of("100558", "100558_3", VAMP_PRO, CombatStep.DETERMINE_RANGE, true, true),
                Arguments.of("100925", "100925", VAMP_FOR, CombatStep.DETERMINE_RANGE, true, false));
    }

    @ParameterizedTest
    @MethodSource("pressAndManeuverCards")
    void pressAndManeuverCardsAttachExpectedGrants(
            String cardId, String actionId, String vampId, CombatStep step,
            boolean hasManeuver, boolean hasPress) {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView a = t.spawnVampire(t.alice(), vampId, 6);
        CardView b = t.spawnVampire(t.bob(), VAMP_THA, 6);
        CardView card = t.spawnHandCard(t.alice(), cardId);
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(a, b, step, t.alice());
        if (step == CombatStep.PRESS && ("101323".equals(cardId) || "101246".equals(cardId))) {
            combat.setPressContinues(true);
        }
        t.playAction(t.alice(), actionId, a, card);
        CombatEffectView eff = t.findCombatEffectByCard(a, cardId);
        assertThat(eff).isNotNull();
        assertThat(eff.definition().maneuverGrants().isEmpty()).isEqualTo(!hasManeuver);
        assertThat(eff.definition().pressGrants().isEmpty()).isEqualTo(!hasPress);
        if (step == CombatStep.DETERMINE_RANGE && hasManeuver) {
            assertThat(combat.range()).isEqualTo(CombatRange.LONG);
        }
        if (step == CombatStep.PRESS && hasPress) {
            assertThat(combat.lastPressMinionId()).contains(a.id());
        }
    }

    @Test
    void rangeSettersSetCombatRangeBeforeDetermine() {
        // Cold Aura [NEC]: sets range to LONG + press to end
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView a1 = t1.spawnVampire(t1.alice(), VAMP_NEC, 6);
        CardView b1 = t1.spawnVampire(t1.bob(), VAMP_THA, 6);
        CardView cold = t1.spawnHandCard(t1.alice(), "100376");
        t1.game().reconcile();

        CombatView c1 = t1.startCombatAtStep(a1, b1, CombatStep.BEFORE_RANGE, t1.alice());
        t1.playAction(t1.alice(), "100376_2", a1, cold);
        assertThat(c1.range()).isEqualTo(CombatRange.LONG);
        assertThat(t1.findCombatEffectByCard(a1, "100376").definition().pressGrants()).hasSize(1);

        // Shadow Step [OBT]: burn 2 blood to set range LONG
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView a2 = t2.spawnVampire(t2.alice(), VAMP_OBT, 6);
        CardView b2 = t2.spawnVampire(t2.bob(), VAMP_THA, 6);
        CardView step = t2.spawnHandCard(t2.alice(), "101744");
        t2.game().reconcile();

        CombatView c2 = t2.startCombatAtStep(a2, b2, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playAction(t2.alice(), "101744_3", a2, step);
        assertThat(c2.range()).isEqualTo(CombatRange.LONG);
        assertThat(a2.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // Selective Silence [QUI]: round 1 only, burn 1 blood to set range LONG
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView a3 = t3.spawnVampire(t3.alice(), VAMP_QUI, 5);
        CardView b3 = t3.spawnVampire(t3.bob(), VAMP_THA, 6);
        CardView silence = t3.spawnHandCard(t3.alice(), "101714");
        t3.game().reconcile();

        CombatView c3 = t3.startCombatAtStep(a3, b3, CombatStep.BEFORE_RANGE, t3.alice());
        t3.playAction(t3.alice(), "101714_3", a3, silence);
        assertThat(c3.range()).isEqualTo(CombatRange.LONG);
        assertThat(a3.optionalInteger(Attributes.BLOOD, 0)).isEqualTo(4);

        // High Ground with Flight vs non-Flight: sets range LONG before range
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView a4 = t4.spawnVampire(t4.alice(), VAMP_VIS, 6);
        a4.set(Disciplines.FLIGHT, DisciplineLevel.INFERIOR);
        CardView b4 = t4.spawnVampire(t4.bob(), VAMP_THA, 6);
        CardView hg = t4.spawnHandCard(t4.alice(), "100925");
        t4.game().reconcile();

        CombatView c4 = t4.startCombatAtStep(a4, b4, CombatStep.BEFORE_RANGE, t4.alice());
        t4.playAction(t4.alice(), "100925_2", a4, hg);
        assertThat(c4.range()).isEqualTo(CombatRange.LONG);
    }

    @Test
    void strengthModifiersAndShadowOfTheWolfModifyCombatStrengthAndStrikes() {
        // Strength of the Bear [SPI] + Fists of Death [POT] + Disease [QUI] + Shadow of the Wolf [PRO]
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView a = t.spawnVampire(t.alice(), VAMP_SPI, 6);
        CardView b = t.spawnVampire(t.bob(), VAMP_QUI, 5);
        CardView bear = t.spawnHandCard(t.alice(), "101883");
        CardView disease = t.spawnHandCard(t.bob(), "100553");
        t.game().reconcile();

        CombatView combat = t.startCombatAtStep(a, b, CombatStep.BEFORE_RANGE, t.alice());
        t.playAction(t.alice(), "101883_3", a, bear); // +1 str + press
        assertThat(combat.effectiveStrength(a.id())).isEqualTo(2);

        t.passCombatImpulseTo(t.bob());
        t.playAction(t.bob(), "100553_2", b, disease); // -2 str on opposing minion (a)
        assertThat(combat.effectiveStrength(a.id())).isEqualTo(0);

        // Fists of Death [POT] (+2 str) + Shadow of the Wolf [PRO] (+1 str + 1 limited add strike + press)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView pro = t2.spawnVampire(t2.alice(), VAMP_PRO, 8);
        CardView opp = t2.spawnVampire(t2.bob(), VAMP_THA, 6);
        CardView fists = t2.spawnHandCard(t2.alice(), "100738");
        CardView wolf = t2.spawnHandCard(t2.alice(), "101741");
        t2.game().reconcile();

        CombatView c2 = t2.startCombatAtStep(pro, opp, CombatStep.BEFORE_RANGE, t2.alice());
        t2.playAction(t2.alice(), "100738_2", pro, fists);
        assertThat(c2.effectiveStrength(pro.id())).isEqualTo(3);

        t2.passCombatImpulseTo(t2.alice());
        t2.playAction(t2.alice(), "101741_2", pro, wolf);
        // [LSJ 19970331]: Shadow of the Wolf's +1 strength applies ONLY on the additional strike pass
        assertThat(c2.effectiveStrength(pro.id())).isEqualTo(3);
        c2.set(Attributes.STRIKE_PASS, 1);
        assertThat(c2.effectiveStrength(pro.id())).isEqualTo(4);
        assertThat(c2.additionalStrikes(pro.id())).isEqualTo(1);
    }
}
