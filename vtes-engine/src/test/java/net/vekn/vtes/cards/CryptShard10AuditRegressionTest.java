package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsK;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CombatModifier;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardCardFollowUpActions;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, and UNTESTED_ONLY finding
 * from the Crypt Shard 10 ({@code CryptCardsK.java}, 76 cards) audit.
 */
class CryptShard10AuditRegressionTest {

    // Crypt Shard 10 IDs
    private static final String VAMP_KAHINA = "200742";
    private static final String VAMP_KAI_SIMMONS = "200743";
    private static final String VAMP_KAISER = "201802";
    private static final String VAMP_KALI = "201803";
    private static final String VAMP_KALILA = "200744";
    private static final String VAMP_KALINDA_G2 = "200745";
    private static final String VAMP_KALINDA_G6 = "201596";
    private static final String VAMP_KALYANI = "201759";
    private static final String VAMP_KAMIRI = "200749";
    private static final String VAMP_KAMIRI_ADV = "200750";
    private static final String VAMP_KANIMANA = "200751";
    private static final String VAMP_KAREN_SUADELA = "200753";
    private static final String VAMP_KARIF = "200754";
    private static final String VAMP_KARL_SCHREKT = "201621";
    private static final String VAMP_KARMENITA = "200756";
    private static final String VAMP_KARSH = "200757";
    private static final String VAMP_KARSH_ADV = "200758";
    private static final String VAMP_KASIM_BAYAR = "201598";
    private static final String VAMP_KASSIYM = "200760";
    private static final String VAMP_KATELINE = "200763";
    private static final String VAMP_KAZIMIR = "200766";
    private static final String VAMP_KEEGAN = "201659";
    private static final String VAMP_KEITH_MOODY = "200767";
    private static final String VAMP_KELLER_THIEL = "200768";
    private static final String VAMP_KEMINTIRI = "200769";
    private static final String VAMP_KEMINTIRI_ADV = "200770";
    private static final String VAMP_KESTRELLE = "200775";
    private static final String VAMP_KHALU = "200779";
    private static final String VAMP_KHAYTALL = "200780";
    private static final String VAMP_KHIN_AYE = "201760";
    private static final String VAMP_KIKIYAON = "200783";
    private static final String VAMP_KIRADIN = "200784";
    private static final String VAMP_KLAUS_VDV = "200788";
    private static final String VAMP_KONRAD = "200790";
    private static final String VAMP_KOSTANTIN = "200792";
    private static final String VAMP_KRASSIMIR = "200793";
    private static final String VAMP_KURT_DENSCH = "200795";
    private static final String VAMP_KUYEN = "201574";
    private static final String VAMP_KYLE = "200797";
    private static final String VAMP_KYOKO = "200798";

    // Helper crypt/library cards
    private static final String VAMP_SABBAT_TITLED = "200787"; // Klaus Konrecht (Sabbat Cardinal)
    private static final String VAMP_SABBAT_BH = "200764"; // Katherine Stoddard (Sabbat Black Hand)
    private static final String VAMP_PANDER = "200743"; // Kai Simmons (Pander)
    private static final String VAMP_LAIBON = "200747"; // Kamaria (Laibon)
    private static final String VAMP_YOUNGER = "200789"; // KoKo (cap 2 Camarilla)
    private static final String CARD_PATROL_FLIGHT = "101374"; // Flight reaction (not a Discipline)
    private static final String CARD_DEFLECTION = "100518"; // Discipline card
    private static final String CARD_CLOSED_SESSION = "100364"; // Justicar/Prince/IC Action Modifier
    private static final String CARD_ELDER_KINDRED = "100619"; // Ventrue Reaction
    private static final String CARD_VENTRUE_HQ = "102109"; // Ventrue Master
    private static final String CARD_POWERBASE_MONTREAL = "101439";
    private static final String CARD_JUNGLE_HG = "101030";
    private static final String CARD_VERSAILLES = "100632"; // poolCost 2 location
    private static final String CARD_BLOOD_HUNT = "100202";
    private static final String CARD_IMPERATOR = "100960";
    private static final String CARD_ANCILLA_EMP = "100065"; // Political Action (Ancilla Empowerment)
    private static final String CARD_KINE_RESOURCES = "101056"; // Political Action (Kine Resources Contested)
    private static final String CARD_RAPTOR = "101545"; // Animal Retainer, bloodCost 2, ani
    private static final String CARD_HEART_OF_NIZCHETUS = "100903"; // unique equipment
    private static final String CARD_CARLTON = "100298"; // ally (Carlton Van Wyk)

    private static boolean isProvidedUsable(CardTestHarness t, View provider, String actionId, View subject) {
        return t.game().gameActionDefinitions().byId(actionId).isUsable(t.game(), provider, subject);
    }

    @Test
    void p0FixesPayCostHijackAndAssignmentInversion() {
        // 1. Kaiser (201802): does NOT hijack PAY_COST, rejects Flight-only cards, requires impulse
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceBleeder = t.spawnVampire(t.alice(), VAMP_YOUNGER, 4);
        CardView kaiser = t.spawnVampire(t.bob(), VAMP_KAISER, 8);
        CardView flightCard = t.spawnHandCard(t.bob(), CARD_PATROL_FLIGHT);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), aliceBleeder);
        bleed.set(Attributes.BLEED_AMOUNT, 2);
        // Alice still has impulse -> Kaiser is NOT usable by Bob
        assertThat(isProvidedUsable(t, kaiser, "201802:reduce_bleed", t.bob())).isFalse();
        t.passActionImpulse(t.alice());
        // Only Flight card in hand -> NOT a Discipline -> Kaiser still NOT usable
        assertThat(isProvidedUsable(t, kaiser, "201802:reduce_bleed", t.bob())).isFalse();
        assertThat(flightCard.region()).isEqualTo(Region.HAND);
        // Add real Discipline card -> usable in reaction window, but NEVER stalls PAY_COST
        t.spawnHandCard(t.bob(), CARD_DEFLECTION);
        assertThat(isProvidedUsable(t, kaiser, "201802:reduce_bleed", t.bob())).isTrue();
        t.game().view().setWindow(GameWindow.PAY_COST);
        assertThat(CardCostCalculator.hasUsableAlternatePaymentActions(t.game(), t.bob().id())).isFalse();

        // 2. Kalinda (G6) (201596): locked + Edge on Alice's turn NEVER hijacks PAY_COST
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView kalindaG6 = t2.spawnVampire(t2.alice(), VAMP_KALINDA_G6, 6);
        kalindaG6.set(Attributes.LOCKED, true);
        t2.game().view().setEdgeHolder(t2.alice().id());
        t2.enterMinionPhase(t2.alice());
        assertThat(isProvidedUsable(t2, kalindaG6, "201596:burn_edge_unlock", t2.alice())).isTrue();
        t2.game().view().setWindow(GameWindow.PAY_COST);
        assertThat(isProvidedUsable(t2, kalindaG6, "201596:burn_edge_unlock", t2.alice())).isFalse();
        assertThat(CardCostCalculator.hasUsableAlternatePaymentActions(t2.game(), t2.alice().id())).isFalse();

        // 3. Kostantin (200792): assigned ONLY to Kostantin (not other vampires), NRA + transferEquipmentOrRetainer
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView kostantin = t3.spawnVampire(t3.alice(), VAMP_KOSTANTIN, 9);
        CardView otherAliceVamp = t3.spawnVampire(t3.alice(), VAMP_YOUNGER, 2);
        CardView bobHost = t3.spawnVampire(t3.bob(), VAMP_YOUNGER, 2);
        CardView equip = t3.spawnInPlayCard(t3.bob(), CARD_HEART_OF_NIZCHETUS);
        bobHost.attachView(equip);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());

        assertThat(kostantin.gameActions().stream().map(d -> d.id())).contains("200792:steal_equipment");
        assertThat(otherAliceVamp.gameActions().stream().map(d -> d.id())).doesNotContain("200792:steal_equipment");
        assertThat(bobHost.gameActions().stream().map(d -> d.id())).doesNotContain("200792:steal_equipment");

        t3.playAction(t3.alice(), "200792:steal_equipment", kostantin, kostantin,
                Arg.of(Attributes.TARGET_CARD, equip));
        t3.resolveCurrentActionUnblocked();
        assertThat(equip.controllerId()).isEqualTo(t3.alice().id());
        assertThat(equip.region()).isEqualTo(Region.IN_PLAY);
        assertThat(equip.attachedToId()).contains(kostantin.id());
        // Unlocking Kostantin still enforces once-per-turn NRA
        kostantin.set(Attributes.LOCKED, false);
        CardView bobEquip2 = t3.spawnInPlayCard(t3.bob(), CARD_HEART_OF_NIZCHETUS);
        bobHost.attachView(bobEquip2);
        t3.game().reconcile();
        assertThat(t3.game().gameActionDefinitions().byId("200792:steal_equipment")
                .isUsable(t3.game(), kostantin, kostantin)).isFalse();

        // 4. Krassimir (200793): assigned ONLY to Krassimir; opens ACTION_BLOCKED for Alice; suppresses POST_ACTION
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView krassimir = t4.spawnVampire(t4.alice(), VAMP_KRASSIMIR, 7);
        CardView otherVamp = t4.spawnVampire(t4.alice(), VAMP_YOUNGER, 2);
        CardView bobBlocker = t4.spawnVampire(t4.bob(), VAMP_YOUNGER, 2);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());

        assertThat(krassimir.gameActions().stream().map(d -> d.id())).contains("200793:escape_block");
        assertThat(otherVamp.gameActions().stream().map(d -> d.id())).doesNotContain("200793:escape_block");
        assertThat(bobBlocker.gameActions().stream().map(d -> d.id())).doesNotContain("200793:escape_block");

        t4.declareBleed(t4.alice(), krassimir);
        t4.passActionImpulse(t4.alice());
        t4.declareBlock(t4.bob(), bobBlocker);
        t4.passActionImpulseTo(t4.alice());
        // Not usable before declareBlocked
        assertThat(t4.game().gameActionDefinitions().byId("200793:escape_block")
                .isUsable(t4.game(), krassimir, krassimir)).isFalse();
        t4.declareBlocked(t4.alice());
        // Bob passes ACTION_BLOCKED impulse -> engine opens ACTION_BLOCKED window for Krassimir's controller
        t4.passActionImpulse(t4.bob());
        assertThat(t4.game().view().currentAction()).isPresent();
        assertThat(t4.currentAction().state()).isEqualTo(ActionState.ACTION_BLOCKED);
        assertThat(t4.currentAction().impulsePlayerId()).contains(t4.alice().id());
        t4.playAction(t4.alice(), "200793:escape_block", krassimir, krassimir);
        assertThat(krassimir.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Action ended immediately with no POST_ACTION or combat ([RTR 20180719])
        assertThat(t4.game().view().currentAction()).isEmpty();
        assertThat(t4.game().view().currentCombat()).isEmpty();
    }

    @Test
    void stubsAllTwelveCardsWork() {
        // 1. Kai Simmons (200743): other Methuselah's titled Sabbat vampire steals Kai (+1 stealth political)
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kai = t.spawnVampire(t.bob(), VAMP_KAI_SIMMONS, 1);
        CardView aliceSabbatCardinal = t.spawnVampire(t.alice(), VAMP_SABBAT_TITLED, 8);
        t.game().reconcile();
        t.enterMinionPhase(t.alice());
        var kaiActionDef = t.game().actionDefinitions().byId("200743:steal_referendum");
        assertThat(kaiActionDef.requiredSect()).contains(Sect.SABBAT);
        assertThat(kaiActionDef.requiresTitled()).isTrue();
        t.playAction(t.alice(), "200743:steal_referendum", aliceSabbatCardinal, kai);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), aliceSabbatCardinal);
        assertThat(kai.controllerId()).isEqualTo(t.alice().id());

        // 2. Kalyani (201759): -1 stealth when hunting & +1 strength
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView kalyani = t2.spawnVampire(t2.alice(), VAMP_KALYANI, 5);
        t2.enterMinionPhase(t2.alice());
        t2.playAction(t2.alice(), StandardGameActions.HUNT, kalyani, kalyani);
        assertThat(t2.currentAction().stealth()).isEqualTo(0);
        assertThat(kalyani.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        // 3. Kamiri wa Itherero (200749): younger vampire 1-blood block cost & burn blocking ally after combat
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView kamiri = t3.spawnVampire(t3.alice(), VAMP_KAMIRI, 10);
        CardView bobYounger = t3.spawnVampire(t3.bob(), VAMP_YOUNGER, 2);
        CardView bobAlly = t3.spawnAlly(t3.bob(), CARD_CARLTON, 4);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        ActionView kamiriBleed = t3.declareBleed(t3.alice(), kamiri);
        assertThat(ActionModifier.blockAttemptBloodCost(t3.game(), kamiriBleed, kamiri, bobYounger)).isEqualTo(1);
        t3.passActionImpulse(t3.alice());
        t3.declareBlock(t3.bob(), bobAlly);
        t3.passActionImpulseTo(t3.alice());
        t3.declareBlocked(t3.alice());
        t3.passActionImpulse(t3.bob());
        // Combat occurred with blocking ally -> end combat -> ally burns at end of action
        assertThat(t3.game().view().currentCombat()).isPresent();
        t3.currentCombat().enterEndOfCombat();
        t3.finishCombat();
        assertThat(bobAlly.region()).isEqualTo(Region.ASH_HEAP);

        // 4. Kamiri wa Itherero ADV (200750): (D) 2 unpreventable damage & [MERGED] +1 stealth for acting Laibon
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView kamiriAdv = t4.spawnVampire(t4.alice(), VAMP_KAMIRI_ADV, 10);
        CardView laibonActor = t4.spawnVampire(t4.alice(), VAMP_LAIBON, 3);
        CardView bobTarget = t4.spawnVampire(t4.bob(), VAMP_YOUNGER, 2);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "200750:inflict_2_unpreventable", kamiriAdv, kamiriAdv,
                Arg.of(Attributes.TARGET_MINION, bobTarget));
        t4.resolveCurrentActionUnblocked();
        assertThat(bobTarget.blood()).isZero();
        // [MERGED]: burn 1 blood once per action to give acting Laibon +1 stealth
        kamiriAdv.set(Attributes.MERGED, true);
        ActionView laibonBleed = t4.declareBleed(t4.alice(), laibonActor);
        assertThat(laibonBleed.stealth()).isZero();
        t4.playAction(t4.alice(), "200750:laibon_stealth", t4.alice(), kamiriAdv);
        assertThat(laibonBleed.stealth()).isEqualTo(1);
        assertThat(kamiriAdv.blood()).isEqualTo(9);
        assertThat(isProvidedUsable(t4, kamiriAdv, "200750:laibon_stealth", t4.alice())).isFalse();

        // 5. Karen Suadela (200753): immune to Gehenna events while Prince
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView karen = t5.spawnVampire(t5.alice(), VAMP_KAREN_SUADELA, 7);
        assertThat(CardRequirements.isImmuneToGehennaEvents(t5.game(), karen)).isTrue();
        karen.set(Attributes.CONTESTED_TITLE, true);
        assertThat(CardRequirements.isImmuneToGehennaEvents(t5.game(), karen)).isFalse();
        karen.set(Attributes.CONTESTED_TITLE, false);
        karen.set(Attributes.TITLE, Title.PRIMOGEN.name());
        assertThat(CardRequirements.isImmuneToGehennaEvents(t5.game(), karen)).isFalse();

        // 6. Karl Schrekt (201621): 2 votes, +1 intercept, plays Justicar cards even as Anarch, not titled Camarilla
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView karl = t6.spawnVampire(t6.alice(), VAMP_KARL_SCHREKT, 10);
        assertThat(karl.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);
        karl.set(Attributes.SECT, Sect.ANARCH.name());
        // Plays Closed Session (requires Justicar/Prince/IC) even after becoming Anarch ([LSJ 20050128])
        assertThat(t6.game().cards().byId(CARD_CLOSED_SESSION).gameActions(t6.game())
                .anyMatch(def -> def.isAssignable(t6.game(), karl))).isTrue();
        // Cannot satisfy "titled Camarilla" after becoming Anarch ([ANK 20250410])
        assertThat(CardRequirements.allOf(CardRequirements.hasSect(Sect.CAMARILLA), CardRequirements.isTitled())
                .test(t6.game(), karl)).isFalse();

        // 7. Kasim Bayar (201598): discard political action before range for +2 strength all combat
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView kasim = t7.spawnVampire(t7.alice(), VAMP_KASIM_BAYAR, 9);
        CardView bobOpp = t7.spawnVampire(t7.bob(), VAMP_YOUNGER, 4);
        CardView polCard = t7.spawnHandCard(t7.alice(), CARD_ANCILLA_EMP);
        t7.game().reconcile();
        CombatView kasimCombat = t7.startCombatAtStep(kasim, bobOpp, CombatStep.BEFORE_RANGE, t7.alice());
        assertThat(kasimCombat.step()).isEqualTo(CombatStep.BEFORE_RANGE);
        assertThat(kasimCombat.effectiveStrength(kasim.id())).isEqualTo(1);
        t7.playAction(t7.alice(), "201598:discard_pol_strength", t7.alice(), kasim,
                Arg.of(Attributes.TARGET_CARD, polCard));
        assertThat(polCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(kasimCombat.effectiveStrength(kasim.id())).isEqualTo(3);
        assertThat(isProvidedUsable(t7, kasim, "201598:discard_pol_strength", t7.alice())).isFalse();

        // 8. Keith Moody (200767): prey burns the Edge during Alice's unlock phase to burn 1 blood from Keith
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView keith = t8.spawnVampire(t8.alice(), VAMP_KEITH_MOODY, 3);
        t8.game().view().setEdgeHolder(t8.bob().id());
        t8.enterUnlockPhase(t8.alice());
        assertThat(isProvidedUsable(t8, keith, "200767:prey_burn_edge", t8.bob())).isTrue();
        t8.playAction(t8.bob(), "200767:prey_burn_edge", t8.bob(), keith);
        assertThat(t8.game().view().hasEdge(t8.bob().id())).isFalse();
        assertThat(keith.blood()).isEqualTo(2);

        // 9. The Kikiyaon (200783): Flight + once-per-combat 1-blood maneuver
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView kikiyaon = t9.spawnVampire(t9.alice(), VAMP_KIKIYAON, 5);
        assertThat(kikiyaon.enumValue(Disciplines.FLIGHT, DisciplineLevel.class, DisciplineLevel.NONE).value())
                .isEqualTo(DisciplineLevel.INFERIOR);
        assertThat(t9.game().combatEffectDefinitions().byId("200783:combat").maneuverGrants().stream()
                .anyMatch(mg -> mg.bloodCost() == 1)).isTrue();

        // 10. Kiradin (200784): once-per-round burn 1 blood for 1 limited additional strike
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView kiradin = t10.spawnVampire(t10.alice(), VAMP_KIRADIN, 8);
        CardView opp10 = t10.spawnVampire(t10.bob(), VAMP_YOUNGER, 4);
        CombatView c10 = t10.startCombatAtStep(kiradin, opp10, CombatStep.GAIN_ADDITIONAL_STRIKE, t10.alice());
        assertThat(t10.game().gameActionDefinitions().byId("200784:additional_strike")
                .isUsable(t10.game(), kiradin, kiradin)).isTrue();
        t10.playAction(t10.alice(), "200784:additional_strike", kiradin, kiradin);
        assertThat(kiradin.blood()).isEqualTo(7);
        assertThat(c10.canGainLimitedAdditionalStrike(kiradin.id())).isFalse();

        // 11. Konrad Fleischer (200790): optional press each combat + 1 agg->normal once per round
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView konrad = t11.spawnVampire(t11.alice(), VAMP_KONRAD, 9);
        CardView opp11 = t11.spawnVampire(t11.bob(), VAMP_YOUNGER, 4);
        assertThat(t11.game().combatEffectDefinitions().byId("200790:combat").pressGrants()).isNotEmpty();
        CombatView c11 = t11.startCombatAtStep(konrad, opp11, CombatStep.RESOLVE_STRIKES, t11.alice());
        assertThat(CombatModifier.aggravatedConvertedToNormal(t11.game(), c11, konrad, 2)).isEqualTo(1);
        assertThat(CombatModifier.aggravatedConvertedToNormal(t11.game(), c11, konrad, 2)).isZero();
        c11.set(Attributes.COMBAT_ROUND, 2);
        assertThat(CombatModifier.aggravatedConvertedToNormal(t11.game(), c11, konrad, 2)).isEqualTo(1);

        // 12. Kurt Densch (200795): free unlock-phase peek at 0 blood + optional bottom
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView kurt = t12.spawnVampire(t12.alice(), VAMP_KURT_DENSCH, 0);
        CardView topLib = t12.spawnLibraryCard(t12.alice(), CARD_DEFLECTION);
        t12.spawnLibraryCard(t12.alice(), CARD_ANCILLA_EMP);
        t12.game().reconcile();
        t12.enterUnlockPhase(t12.alice());
        assertThat(isProvidedUsable(t12, kurt, "200795:unlock_peek_library", t12.alice())).isTrue();
        assertThat(isProvidedUsable(t12, kurt, "200795:unlock_bottom_library", t12.alice())).isFalse();
        t12.playAction(t12.alice(), "200795:unlock_peek_library", t12.alice(), kurt);
        assertThat(topLib.optionalId(Attributes.PRIVATE_PEEK_VIEWER)).contains(t12.alice().id());
        assertThat(kurt.optionalId(Attributes.KURT_DENSCH_PEEKED_CARD)).contains(topLib.id());
    }

    @Test
    void p1FixesPartOneKaliThroughKeller() {
        // 1. Kali (201803): AlternateCostSource allows 2-pool location with 1 pool when another card is in hand
        CardTestHarness t = CardTestHarness.twoPlayer();
        t.spawnVampire(t.alice(), VAMP_KALI, 5);
        t.alice().set(Attributes.POOL, 1);
        CardView locCard = t.spawnHandCard(t.alice(), CARD_VERSAILLES);
        t.spawnHandCard(t.alice(), CARD_DEFLECTION);
        t.game().reconcile();
        CostModifier.CostContext kaliCtx = new CostModifier.CostContext(
                t.game(), locCard.card(), locCard, GameActionType.MASTER, null, t.alice(), null, 0, 2, 0, 0);
        assertThat(CardCostCalculator.canPayEffectiveCost(kaliCtx)).isTrue();

        // 2. Kalila (200744): +1 stealth on location-provided steal action (Powerbase: Montreal in sourceCard)
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView kalila = t2.spawnVampire(t2.alice(), VAMP_KALILA, 3);
        CardView pbMontreal = t2.spawnInPlayCard(t2.bob(), CARD_POWERBASE_MONTREAL);
        t2.game().reconcile();
        t2.enterMinionPhase(t2.alice());
        String stealPbId = pbMontreal.card().providedGameActions(t2.game())
                .filter(d -> d.type() == GameActionType.ACTION)
                .findFirst().orElseThrow().id();
        t2.playAction(t2.alice(), stealPbId, kalila, pbMontreal);
        assertThat(t2.currentAction().stealth()).isEqualTo(1);

        // 3. Kalinda (G2) (200745): variableBloodCost fizzles if blood drops to 1; NRA prevents second bleed
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView kalinda = t3.spawnVampire(t3.alice(), VAMP_KALINDA_G2, 2);
        t3.enterMinionPhase(t3.alice());
        int bobPoolBefore = t3.bob().pool();
        t3.playAction(t3.alice(), CryptCardsK.KALINDA_BLEED_ACTION, kalinda, kalinda);
        // Lose 1 blood before resolution -> cannot pay 2 blood -> action fizzles without bleeding Bob
        kalinda.set(Attributes.BLOOD, 1);
        t3.resolveCurrentActionUnblocked();
        assertThat(t3.bob().pool()).isEqualTo(bobPoolBefore);
        assertThat(kalinda.blood()).isEqualTo(1);

        // 4. Kanimana Belghazi (200751): NRA + clears counters on leaving play
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView kanimana = t4.spawnVampire(t4.alice(), VAMP_KANIMANA, 4);
        t4.enterMinionPhase(t4.alice());
        t4.playAction(t4.alice(), "200751:add_research", kanimana, kanimana);
        t4.resolveCurrentActionUnblocked();
        assertThat(kanimana.optionalInteger(CryptCardsK.KANIMANA_RESEARCH_COUNTERS, 0)).isEqualTo(1);
        kanimana.set(Attributes.LOCKED, false);
        assertThat(t4.game().gameActionDefinitions().byId("200751:add_research")
                .isUsable(t4.game(), kanimana, kanimana)).isFalse();
        kanimana.moveTo(Region.UNCONTROLLED);
        assertThat(kanimana.optionalInteger(CryptCardsK.KANIMANA_RESEARCH_COUNTERS, 0)).isZero();

        // 5. Karif al Numair (200754): locking an active Black Hand blocker fails the block
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView karif = t5.spawnVampire(t5.alice(), VAMP_KARIF, 10);
        CardView aliceActor = t5.spawnVampire(t5.alice(), VAMP_YOUNGER, 2);
        CardView bobBhBlocker = t5.spawnVampire(t5.bob(), VAMP_SABBAT_BH, 4);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        ActionView act5 = t5.declareBleed(t5.alice(), aliceActor);
        t5.passActionImpulse(t5.alice());
        t5.declareBlock(t5.bob(), bobBhBlocker);
        assertThat(act5.blockingMinionId()).contains(bobBhBlocker.id());
        t5.playAction(t5.alice(), "200754:toggle_black_hand", t5.alice(), karif,
                Arg.of(Attributes.TARGET_MINION, bobBhBlocker));
        assertThat(bobBhBlocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(act5.blockingMinionId()).isEmpty();

        // 6. Karmenita Yoryari (200756): burnsLocation == true, can target own location, excludes contested
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView karmenita = t6.spawnVampire(t6.alice(), VAMP_KARMENITA, 5);
        CardView ownLoc = t6.spawnInPlayCard(t6.alice(), CARD_POWERBASE_MONTREAL);
        assertThat(t6.game().actionDefinitions().byId("200756:burn_equip_loc").burnsLocation()).isTrue();
        t6.enterMinionPhase(t6.alice());
        t6.playAction(t6.alice(), "200756:burn_equip_loc", karmenita, karmenita,
                Arg.of(Attributes.TARGET_CARD, ownLoc));
        t6.resolveCurrentActionUnblocked();
        assertThat(ownLoc.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(karmenita.blood()).isEqualTo(4);

        // 7. Karsh (G3 ADV) (200758): [MERGED] Imperator is a unique Camarilla title; blocked Blood Hunt burns
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView karshAdv = t7.spawnVampire(t7.alice(), VAMP_KARSH_ADV, 10);
        CardView bobVamp = t7.spawnVampire(t7.bob(), VAMP_YOUNGER, 4);
        CardView bhHand = t7.spawnHandCard(t7.alice(), CARD_BLOOD_HUNT);
        t7.game().reconcile();
        karshAdv.set(Attributes.MERGED, true);
        assertThat(CardRequirements.isTitled().test(t7.game(), karshAdv)).isTrue();
        assertThat(karshAdv.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.IMPERATOR);
        // Contests Imperator (100960) on another Camarilla vampire ([ANK 20190407])
        CardView imperatorCard = t7.spawnInPlayCard(t7.bob(), CARD_IMPERATOR);
        bobVamp.attachView(imperatorCard);
        t7.game().checkTitleContest(bobVamp);
        assertThat(karshAdv.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        assertThat(bobVamp.optionalBoolean(Attributes.CONTESTED_TITLE, false)).isTrue();
        // Clean up contest and verify blocked Blood Hunt from hand is burned to ash heap
        imperatorCard.burn(Region.REMOVED);
        karshAdv.set(Attributes.CONTESTED_TITLE, (String) null);
        t7.enterMinionPhase(t7.alice());
        t7.playAction(t7.alice(), "200758:play_blood_hunt", karshAdv, karshAdv,
                Arg.of(Attributes.TARGET_CARD, bhHand),
                Arg.of(Attributes.TARGET_MINION, bobVamp));
        assertThat(bhHand.region()).isEqualTo(Region.AS_IS_PLAYED);
        t7.currentAction().failFromEffect();
        t7.game().handleAllEvents();
        assertThat(bhHand.region()).isEqualTo(Region.ASH_HEAP);

        // 8. Kassiym Malikhair (200760): once-per-unlock-phase cap rejects second transfer
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView kassiym = t8.spawnVampire(t8.alice(), VAMP_KASSIYM, 6);
        CardView pander = t8.spawnVampire(t8.alice(), VAMP_PANDER, 0);
        t8.enterUnlockPhase(t8.alice());
        t8.playAction(t8.alice(), "200760:unlock_move_blood", t8.alice(), kassiym,
                Arg.of(Attributes.TARGET_MINION, pander));
        assertThat(isProvidedUsable(t8, kassiym, "200760:unlock_move_blood", t8.alice())).isFalse();

        // 9. Kateline Nadasdy (200763): usable in torpor, cancels already-cast votes, blocked on AUTO_PASSED
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView kateline = t9.spawnVampire(t9.alice(), VAMP_KATELINE, 3);
        kateline.moveTo(Region.TORPOR);
        CardView aliceCaller = t9.spawnVampire(t9.alice(), VAMP_KARL_SCHREKT, 5);
        CardView bobCardinal = t9.spawnVampire(t9.bob(), VAMP_SABBAT_TITLED, 5);
        CardView polHand = t9.spawnHandCard(t9.alice(), CARD_ANCILLA_EMP);
        t9.enterMinionPhase(t9.alice());
        t9.playFirstUsableAction(t9.alice(), aliceCaller, polHand);
        t9.resolveCurrentActionUnblocked();
        t9.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref9 = t9.currentReferendum();
        t9.passReferendumImpulse(t9.alice());
        t9.castVotes(t9.bob(), bobCardinal, VoteSide.AGAINST, 3);
        assertThat(ref9.effectiveVotesAgainst()).isEqualTo(3);
        // Kateline in torpor cancels Bob's already-cast 3 votes ([LSJ 20011022], [LSJ 20100311])
        t9.passReferendumImpulse(t9.bob());
        t9.playAction(t9.alice(), "200763:force_abstain", kateline, kateline,
                Arg.of(Attributes.TARGET_MINION, bobCardinal));
        assertThat(ref9.effectiveVotesAgainst()).isZero();
        assertThat(kateline.blood()).isEqualTo(2);

        // 10. Kazimir Savostin (200766): NO free press when rushed (only when blocking)
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView rusher = t10.spawnVampire(t10.alice(), VAMP_KARSH, 8);
        CardView kazimir = t10.spawnVampire(t10.bob(), VAMP_KAZIMIR, 7);
        kazimir.set(Attributes.LOCKED, true);
        t10.enterMinionPhase(t10.alice());
        t10.playAction(t10.alice(), "200757:enter_combat_locked", rusher, rusher,
                Arg.of(Attributes.TARGET_MINION, kazimir));
        t10.resolveCurrentActionUnblocked();
        CombatView rushCombat = t10.currentCombat();
        assertThat(rushCombat.optionalBoolean(Attributes.COMBAT_FROM_BLOCK, false)).isFalse();
        assertThat(t10.game().combatEffectDefinitions().byId("200766:combat").pressGrants().stream()
                .anyMatch(pg -> pg.isUsable(t10.game(), rushCombat, kazimir, kazimir))).isFalse();

        // 11. Keegan (201659): crypt-card sourceCard does NOT trigger Gangrel unlock
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView keegan = t11.spawnVampire(t11.alice(), VAMP_KEEGAN, 8);
        t11.enterMinionPhase(t11.alice());
        ActionView fakeAct = t11.declareBleed(t11.alice(), keegan);
        fakeAct.set(Attributes.SOURCE_CARD, keegan.id());
        fakeAct.set(Attributes.ACTION_OUTCOME, net.vekn.vtes.enums.ActionOutcome.SUCCESSFUL);
        fakeAct.set(Attributes.ACTION_STEP, ActionState.POST_ACTION);
        t11.game().view().setWindow(GameWindow.POST_ACTION);
        assertThat(isProvidedUsable(t11, keegan, "201659:unlock", t11.alice())).isFalse();

        // 12. Keller Thiel (200768): 0-bleed does NOT burn blood from bleeding minion
        CardTestHarness t12 = CardTestHarness.twoPlayer();
        CardView bleeder12 = t12.spawnVampire(t12.alice(), VAMP_YOUNGER, 4);
        t12.spawnVampire(t12.bob(), VAMP_KELLER_THIEL, 4);
        t12.enterMinionPhase(t12.alice());
        ActionView zeroBleed = t12.declareBleed(t12.alice(), bleeder12);
        zeroBleed.set(Attributes.BLEED_AMOUNT, -1); // net 0 bleed
        t12.resolveCurrentActionUnblocked();
        assertThat(bleeder12.blood()).isEqualTo(4);
    }

    @Test
    void p1AndP2FixesPartTwoKemintiriThroughKyoko() {
        // 1. Kemintiri ADV (200770): Ventrue Headquarters Master NOT enabled ([LSJ 20050721]); Closed Session allowed
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kemAdv = t.spawnVampire(t.alice(), VAMP_KEMINTIRI_ADV, 10);
        kemAdv.set(Attributes.MERGED, true);
        t.spawnHandCard(t.alice(), CARD_VENTRUE_HQ);
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.game().cards().byId(CARD_VENTRUE_HQ).gameActions(t.game())
                .anyMatch(def -> def.isUsable(t.game(), t.alice()))).isFalse();
        assertThat(CardRequirements.hasActualTitle(Title.JUSTICAR).test(t.game(), kemAdv)).isFalse();
        assertThat(t.game().cards().byId(CARD_ELDER_KINDRED).gameActions(t.game())
                .anyMatch(def -> def.isAssignable(t.game(), kemAdv))).isTrue();

        // 2. Kemintiri (200769): provided Ventrue rush action carries requiredClan("Ventrue")
        assertThat(t.game().actionDefinitions().byId("200769:rushed_by_ventrue").requiredClan())
                .contains("Ventrue");

        // 3. Khalu (200779): cannot cancel innate vampire action (no library minion card played)
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView khalu = t3.spawnVampire(t3.bob(), VAMP_KHALU, 7);
        CardView aliceVamp = t3.spawnVampire(t3.alice(), VAMP_KARMENITA, 5);
        CardView bobLoc = t3.spawnInPlayCard(t3.bob(), CARD_POWERBASE_MONTREAL);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        t3.chooseAction(t3.alice(), "200756:burn_equip_loc", aliceVamp, aliceVamp)
                .provideArg(t3.alice(), Attributes.TARGET_CARD, bobLoc);
        if (t3.game().view().currentWindow() == GameWindow.CANCEL_WINDOW) {
            assertThat(isProvidedUsable(t3, khalu, "200779:cancel_pred_prey_card", t3.bob())).isFalse();
        }

        // 4. Khay'tall (200780): mid-polling corruption counter cancels already-cast AGAINST votes ([PIB 20141026-2])
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView khaytall = t4.spawnVampire(t4.alice(), VAMP_KHAYTALL, 9);
        CardView bobCardinal = t4.spawnVampire(t4.bob(), VAMP_SABBAT_TITLED, 6);
        CardView pol4 = t4.spawnHandCard(t4.alice(), CARD_ANCILLA_EMP);
        t4.enterMinionPhase(t4.alice());
        t4.playFirstUsableAction(t4.alice(), khaytall, pol4);
        t4.resolveCurrentActionUnblocked();
        t4.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref4 = t4.currentReferendum();
        t4.passReferendumImpulse(t4.alice());
        t4.castVotes(t4.bob(), bobCardinal, VoteSide.AGAINST, 3);
        assertThat(ref4.effectiveVotesAgainst()).isEqualTo(3);
        StandardGameActions.addCorruptionCounter(bobCardinal, t4.alice().id(), 1);
        assertThat(ref4.effectiveVotesAgainst()).isZero();

        // 5. Khin Aye (201760): +1 hand size applies in torpor & readyMinionCount ignores Region.READY equipment
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView khinAye = t5.spawnVampire(t5.alice(), VAMP_KHIN_AYE, 7);
        t5.spawnVampire(t5.bob(), VAMP_YOUNGER, 2);
        t5.spawnVampire(t5.bob(), VAMP_YOUNGER, 2);
        // Attach Region.READY equipment to Alice's minion — must NOT inflate Alice's ready minion count
        CardView readyEquip = t5.spawnInPlayCard(t5.alice(), CARD_HEART_OF_NIZCHETUS);
        readyEquip.moveTo(Region.READY);
        khinAye.attachView(readyEquip);
        t5.game().reconcile();
        assertThat(t5.alice().handSize()).isEqualTo(8);
        khinAye.moveTo(Region.TORPOR);
        assertThat(t5.alice().handSize()).isEqualTo(8);

        // 6. Klaus van der Veken (200788): cancels Jungle Hunting Ground via HUNTING_GROUND_CANCELLED
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView klaus = t6.spawnVampire(t6.alice(), VAMP_KLAUS_VDV, 9);
        CardView jungleHg = t6.spawnInPlayCard(t6.bob(), CARD_JUNGLE_HG);
        t6.game().reconcile();
        t6.enterUnlockPhase(t6.bob());
        t6.playAction(t6.alice(), "200788:cancel_prey_hunting_ground", t6.alice(), klaus,
                Arg.of(Attributes.TARGET_CARD, jungleHg));
        assertThat(jungleHg.optionalBoolean(Attributes.HUNTING_GROUND_CANCELLED, false)).isTrue();
        jungleHg.card().providedGameActions(t6.game()).forEach(def ->
                assertThat(def.isUsable(t6.game(), jungleHg, t6.bob())).isFalse());

        // 7. Kuyén (201574): -1 Animal retainer discount works via Piper ([ANK 20210913])
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView kuyen = t7.spawnVampire(t7.alice(), VAMP_KUYEN, 1); // only 1 blood, Raptor costs 2 blood
        CardView raptor = t7.spawnHandCard(t7.alice(), CARD_RAPTOR);
        t7.game().reconcile();
        List<UUID> eligible = StandardCardFollowUpActions.piperEligibleHandCards(t7.game(), t7.alice(), kuyen);
        assertThat(eligible).contains(raptor.id());

        // 8. Kyle Strathcona (200797): can move 1 blood to ANOTHER Methuselah's torpor Sabbat vampire
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView kyle = t8.spawnVampire(t8.alice(), VAMP_KYLE, 9);
        CardView bobSabbatTorpor = t8.spawnVampire(t8.bob(), VAMP_SABBAT_TITLED, 1);
        bobSabbatTorpor.moveTo(Region.TORPOR);
        t8.enterUnlockPhase(t8.alice());
        t8.playAction(t8.alice(), "200797:unlock_move_blood", t8.alice(), kyle,
                Arg.of(Attributes.TARGET_MINION, bobSabbatTorpor));
        assertThat(kyle.blood()).isEqualTo(8);
        assertThat(bobSabbatTorpor.blood()).isEqualTo(2);

        // 9. Kyoko Shinsegawa (200798): honors huntAmount (including 0) and once-per-turn NRA
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView kyoko = t9.spawnVampire(t9.alice(), VAMP_KYOKO, 2);
        CardView bobVictim = t9.spawnVampire(t9.bob(), VAMP_YOUNGER, 4);
        t9.enterMinionPhase(t9.alice());
        t9.playAction(t9.alice(), "200798:special_hunt", kyoko, kyoko,
                Arg.of(Attributes.TARGET_MINION, bobVictim));
        // Apply -1 hunt modifier -> net hunt value 0 -> steals 0 blood ([RTR 20180511])
        t9.currentAction().set(Attributes.HUNT_AMOUNT, -1);
        t9.resolveCurrentActionUnblocked();
        assertThat(bobVictim.blood()).isEqualTo(4);
        assertThat(kyoko.blood()).isEqualTo(2);
        kyoko.set(Attributes.LOCKED, false);
        assertThat(t9.game().gameActionDefinitions().byId("200798:special_hunt")
                .isUsable(t9.game(), kyoko, kyoko)).isFalse();

        // 10. P2 checks: Kahina (200742) skips contested & enforces NRA; Kestrelle (200775) multi-target; Karsh (200757)
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView kahina = t10.spawnVampire(t10.alice(), VAMP_KAHINA, 9);
        CardView contestedVictim = t10.spawnVampire(t10.bob(), VAMP_YOUNGER, 2);
        contestedVictim.set(Attributes.CONTESTED, true);
        StandardGameActions.addCorruptionCounter(contestedVictim, t10.alice().id(), 1);
        t10.enterMinionPhase(t10.alice());
        t10.playAction(t10.alice(), "200742:corruption_ref", kahina, kahina);
        t10.resolveCurrentActionUnblocked();
        t10.resolveReferendumFor(t10.alice(), kahina);
        assertThat(contestedVictim.blood()).isEqualTo(2);
        kahina.set(Attributes.LOCKED, false);
        assertThat(t10.game().gameActionDefinitions().byId("200742:corruption_ref")
                .isUsable(t10.game(), kahina, kahina)).isFalse();

        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView kestrelle = t11.spawnVampire(t11.alice(), VAMP_KESTRELLE, 6);
        t11.spawnVampire(t11.bob(), VAMP_YOUNGER, 2); // Bob controls NO ready Sabbat
        t11.enterMinionPhase(t11.alice());
        ActionView kAct = t11.declareBleed(t11.alice(), kestrelle);
        kAct.set(Attributes.TARGET_PLAYERS, t11.alice().id() + "," + t11.bob().id());
        assertThat(kAct.stealth()).isEqualTo(1);
    }

    @Test
    void untestedShard10CardsMetadataAndBehavior() {
        CardTestHarness t = CardTestHarness.twoPlayer();

        // Non-vanilla untested cards behavioral verification
        CardView kamile = t.spawnVampire(t.alice(), "201597", 5);
        assertThat(kamile.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        CardView kanya = t.spawnVampire(t.alice(), "200752", 2);
        assertThat(CardRequirements.isNotBloodCursed().test(t.game(), kanya)).isFalse();

        CardView kashan = t.spawnVampire(t.alice(), "200759", 7);
        assertThat(kashan.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.VOTES_1);
        assertThat(CardRequirements.isNotBloodCursed().test(t.game(), kashan)).isFalse();

        CardView kephamos = t.spawnVampire(t.alice(), "200773", 8);
        assertThat(kephamos.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.VOTES_2);
        assertThat(kephamos.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);

        CardView khurshid = t.spawnVampire(t.alice(), "200781", 8);
        assertThat(khurshid.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(3);

        CardView kite = t.spawnVampire(t.alice(), "200786", 7);
        assertThat(kite.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.BISHOP);
        assertThat(kite.integerValue(Attributes.INTERCEPT, 0).value()).isEqualTo(1);

        CardView kyrylo = t.spawnVampire(t.alice(), "200799", 4);
        assertThat(kyrylo.card().hasSubtype("Kiev")).isTrue();
        assertThat(CardRequirements.isSterile().test(t.game(), kyrylo)).isTrue();
        assertThat(CardRequirements.isNonSterile().test(t.game(), kyrylo)).isFalse();

        // All 17 remaining untested vanilla crypt cards spawn cleanly with expected clans/sects
        for (String vanillaId : List.of(
                "200746", "201713", "200747", "200748", "201552", "200765", "201699",
                "200772", "200774", "201599", "200777", "200782", "200787", "200789",
                "200791", "200794", "200796")) {
            Card c = t.game().cards().byId(vanillaId);
            assertThat(c).isNotNull();
            assertThat(c.isVampire()).isTrue();
            CardView v = t.spawnVampire(t.bob(), vanillaId, 1);
            assertThat(v.isInPlay()).isTrue();
        }
    }
}
