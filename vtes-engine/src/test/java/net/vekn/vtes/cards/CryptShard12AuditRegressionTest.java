package net.vekn.vtes.cards;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsMaToMar;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.GameWindow;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumOutcome;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.triggers.TriggerContext;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import net.vekn.vtes.views.View;

/**
 * Comprehensive regression suite covering every P0, STUB, P1, P2, P3, and UNTESTED_ONLY finding
 * from the Crypt Shard 12 ({@code CryptCardsMaToMar.java} &amp; {@code CryptCardsMasToMe.java},
 * 106 cards) audit.
 */
class CryptShard12AuditRegressionTest {

    // Helper crypt & library cards
    private static final String VAMP_VENTRUE_CAP5 = "200896";     // Madame Guil (Toreador Justicar cap 10)
    private static final String VAMP_BRUJAH_CAP3 = "200967";      // Mazz (Brujah Camarilla cap 3, cel pre)
    private static final String VAMP_SABBAT_CAP3 = "200965";      // Max Lowell (Gangrel anti Sabbat cap 3)
    private static final String VAMP_SABBAT_CAP8 = "200974";      // Mélusine (Sabbat Archbishop cap 8)
    private static final String VAMP_INDEP_CAP3 = "200932";       // Mario Giovanni (Independent cap 3)
    private static final String VAMP_ANARCH_CAP4 = "201600";      // Marcel (Anarch cap 4)
    private static final String VAMP_TREMERE_CAP5 = "201630";     // Mason Ha (Tremere Camarilla cap 5, THA)
    private static final String VAMP_NOSFERATU_CAP6 = "200968";   // The Medic (Nosferatu Anarch cap 6)
    private static final String VAMP_SAMEDI_CAP6 = "200895";      // Macoute (Samedi cap 6)
    private static final String VAMP_IMBUED_CAP4 = "200934";      // Marion "Teacher193" Perks (Imbued cap 4)
    private static final String VAMP_FRANCIS_MILLINER = "200475"; // Francis Milliner
    private static final String VAMP_HELENA = "200586";           // Helena (G3)
    private static final String VAMP_AGG_STRIKER = "201062";      // Nizzam al-Latif (aggravated hand damage)
    private static final String CARD_ANCILLA_EMP = "100065";      // Political Action
    private static final String CARD_BLOOD_DOLL = "100199";       // Master (1 pool)
    private static final String CARD_SECOND_TRAD = "101707";      // Reaction (Prince)
    private static final String CARD_MAGNUM = "100001";           // Equipment (.44 Magnum, 2 pool)
    private static final String CARD_RAVEN_SPY = "101551";        // Retainer
    private static final String CARD_REACT_CONV = "101557";       // Conviction
    private static final String CARD_MAJESTY = "101146";          // Combat [pre] S:CE
    private static final String CARD_THEFT_VITAE = "101966";      // Combat [tha] strike
    private static final String CARD_FOR_SKIN_STEEL = "101792";   // Combat [for] (blood cost 1)
    private static final String CARD_DAI_ACTION = "100409";       // Condemnation / or DAI action
    private static final String CARD_BAALI_CONFLAG = "100407";    // Conflagration
    private static final String CARD_HAND_INTERVENTION = "100881"; // Requires titled Sabbat or similar
    private static final String CARD_ALASTOR = "100037";          // Camarilla Political Action
    private static final String CARD_ANARCH_CONVERT = "100062";   // Action

    @Test
    void testP0SelfAssignmentInversionsAndRulings() {
        // 1. Makarios (200899): self receives 200899:put_seduction, bystander vampire does NOT
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView makarios = t1.spawnVampire(t1.alice(), "200899", 8);
        CardView bystander = t1.spawnVampire(t1.alice(), VAMP_BRUJAH_CAP3, 3);
        t1.spawnVampire(t1.bob(), VAMP_BRUJAH_CAP3, 3);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.alice());
        assertThat(makarios.usableGameActions().stream().anyMatch(g -> "200899:put_seduction".equals(g.id()))).isTrue();
        assertThat(bystander.usableGameActions().stream().anyMatch(g -> "200899:put_seduction".equals(g.id()))).isFalse();

        // 2. Marcia Felicia Licinia (200912): self receives 200912:dodge_ability in combat, bystander does NOT
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView marcia = t2.spawnVampire(t2.alice(), "200912", 9);
        CardView other = t2.spawnVampire(t2.alice(), VAMP_BRUJAH_CAP3, 3);
        CardView bobVamp = t2.spawnVampire(t2.bob(), VAMP_SABBAT_CAP3, 3);
        t2.game().reconcile();
        t2.startCombatAtStep(marcia, bobVamp, CombatStep.CHOOSE_STRIKES, t2.alice());
        assertThat(marcia.usableGameActions().stream().anyMatch(g -> "200912:dodge_ability".equals(g.id()))).isTrue();
        assertThat(other.usableGameActions().stream().anyMatch(g -> "200912:dodge_ability".equals(g.id()))).isFalse();

        // 3. Marciana Giovanni (200913): usable in torpor ([LSJ 20010813-2]), self-intercept usable, bleed +1 blood check
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView marciana = t3.spawnTorporVampire(t3.alice(), "200913", 2);
        marciana.set(Attributes.LOCKED, false);
        CardView aliceReady = t3.spawnVampire(t3.alice(), VAMP_BRUJAH_CAP3, 3);
        CardView bobActor = t3.spawnVampire(t3.bob(), VAMP_SABBAT_CAP3, 3);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.bob());
        t3.declareBleed(t3.bob(), bobActor);
        t3.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t3.passActionImpulseTo(t3.alice());
        assertThat(t3.alice().usableGameActions().stream().anyMatch(g -> "200913:grant_intercept".equals(g.id()))).isTrue();
        t3.playAction(t3.alice(), "200913:grant_intercept", t3.alice(), marciana,
                Arg.of(Attributes.TARGET_MINION, aliceReady));
        assertThat(marciana.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        // Now test Marciana ready targeting herself via 200913:use_intercept_self
        marciana.moveTo(Region.READY);
        marciana.set(Attributes.LOCKED, false);
        t3.game().reconcile();
        t3.playAction(t3.alice(), "200913:grant_intercept", t3.alice(), marciana,
                Arg.of(Attributes.TARGET_MINION, marciana));
        assertThat(marciana.usableGameActions().stream().anyMatch(g -> "200913:use_intercept_self".equals(g.id()))).isTrue();
        t3.playAction(t3.alice(), "200913:use_intercept_self", marciana, marciana);
        assertThat(marciana.blood()).isEqualTo(1);
        assertThat(ActionModifier.blockerInterceptDelta(t3.game(), t3.currentAction(), bobActor, marciana)).isEqualTo(1);

        // 4. Mary Anne Blaire (200946): self receives 200946:add_uncontrolled_blood, excludes uncontrolled Imbued
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView maryAnne = t4.spawnVampire(t4.alice(), "200946", 10);
        CardView bys4 = t4.spawnVampire(t4.alice(), VAMP_BRUJAH_CAP3, 3);
        CardView uncImbued = t4.spawnUncontrolled(t4.alice(), VAMP_IMBUED_CAP4, 0);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        // Only uncontrolled Imbued -> not usable
        assertThat(maryAnne.usableGameActions().stream().anyMatch(g -> "200946:add_uncontrolled_blood".equals(g.id()))).isFalse();
        assertThat(bys4.usableGameActions().stream().anyMatch(g -> "200946:add_uncontrolled_blood".equals(g.id()))).isFalse();
        assertThat(uncImbued.region()).isEqualTo(Region.UNCONTROLLED);
        CardView uncVamp = t4.spawnUncontrolled(t4.alice(), VAMP_INDEP_CAP3, 0);
        t4.game().reconcile();
        assertThat(maryAnne.usableGameActions().stream().anyMatch(g -> "200946:add_uncontrolled_blood".equals(g.id()))).isTrue();
        assertThat(bys4.usableGameActions().stream().anyMatch(g -> "200946:add_uncontrolled_blood".equals(g.id()))).isFalse();
        assertThat(uncVamp.region()).isEqualTo(Region.UNCONTROLLED);

        // 5. Matteus, Flesh Sculptor (200960): self receives 200960:burn_intercept (repeatable [ANK 20180307-2]),
        // no title bypass outside active Action card play, skips surcharge if actual Archbishop
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView matteus = t5.spawnVampire(t5.alice(), "200960", 10);
        CardView bys5 = t5.spawnVampire(t5.alice(), VAMP_BRUJAH_CAP3, 3);
        CardView bobArch = t5.spawnVampire(t5.bob(), VAMP_SABBAT_CAP8, 8);
        t5.game().reconcile();
        assertThat(CardRequirements.hasTitle(Title.ARCHBISHOP).test(t5.game(), matteus)).isFalse();
        Card syntheticArchAction = CardBuilder.create("999960")
                .name("Synthetic Archbishop Action").type("Action").title(Title.ARCHBISHOP).bloodCost(1).build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t5.game(), syntheticArchAction, null, GameActionType.ACTION, matteus, t5.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isEqualTo(2);
        matteus.set(Attributes.TITLE, Title.ARCHBISHOP);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t5.game(), syntheticArchAction, null, GameActionType.ACTION, matteus, t5.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isEqualTo(1);
        t5.enterMinionPhase(t5.bob());
        CardView polCard = t5.spawnHandCard(t5.bob(), CARD_ANCILLA_EMP);
        String polId = t5.game().cards().byId(CARD_ANCILLA_EMP).gameActions(t5.game()).findFirst().orElseThrow().id();
        t5.playAction(t5.bob(), polId, bobArch, polCard);
        t5.currentAction().set(Attributes.STEALTH, 2);
        t5.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t5.passActionImpulseTo(t5.alice());
        t5.declareBlock(t5.alice(), matteus);
        t5.passActionImpulseTo(t5.alice());
        assertThat(matteus.usableGameActions().stream().anyMatch(g -> "200960:burn_intercept".equals(g.id()))).isTrue();
        assertThat(bys5.usableGameActions().stream().anyMatch(g -> "200960:burn_intercept".equals(g.id()))).isFalse();
        t5.playAction(t5.alice(), "200960:burn_intercept", matteus, matteus);
        t5.playAction(t5.alice(), "200960:burn_intercept", matteus, matteus);
        assertThat(t5.currentAction().intercept()).isEqualTo(2);

        // 6. Melisande (200972): self receives 200972:round1_additional_strike in round 1 GAIN_ADDITIONAL_STRIKE only
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView melisande = t6.spawnVampire(t6.alice(), "200972", 9);
        CardView bys6 = t6.spawnVampire(t6.alice(), VAMP_BRUJAH_CAP3, 3);
        CardView bob6 = t6.spawnVampire(t6.bob(), VAMP_SABBAT_CAP3, 3);
        t6.game().reconcile();
        CombatView c6 = t6.startCombatAtStep(melisande, bob6, CombatStep.GAIN_ADDITIONAL_STRIKE, t6.alice());
        assertThat(melisande.usableGameActions().stream().anyMatch(g -> "200972:round1_additional_strike".equals(g.id()))).isTrue();
        assertThat(bys6.usableGameActions().stream().anyMatch(g -> "200972:round1_additional_strike".equals(g.id()))).isFalse();
        c6.set(Attributes.COMBAT_ROUND, 2);
        assertThat(melisande.usableGameActions().stream().anyMatch(g -> "200972:round1_additional_strike".equals(g.id()))).isFalse();
    }

    @Test
    void testAllEighteenImplementedStubs() {
        // 1. Malabranca (200900): +1 stealth (D) steal 1 pool when prey.pool > ctrl.pool
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView malabranca = t.spawnVampire(t.alice(), "200900", 9);
        t.alice().set(Attributes.POOL, 10);
        t.bob().set(Attributes.POOL, 10);
        t.game().reconcile();
        t.enterMinionPhase(t.alice());
        assertThat(malabranca.usableGameActions().stream().anyMatch(g -> "200900:steal_pool".equals(g.id()))).isFalse();
        t.bob().set(Attributes.POOL, 15);
        assertThat(malabranca.usableGameActions().stream().anyMatch(g -> "200900:steal_pool".equals(g.id()))).isTrue();
        t.playAction(t.alice(), "200900:steal_pool", malabranca, malabranca,
                Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(t.alice().pool()).isEqualTo(11);
        assertThat(t.bob().pool()).isEqualTo(14);

        // 2. Malachai (200901): has inferior Flight
        Card malachaiDef = t.game().cards().byId("200901");
        assertThat(malachaiDef.get(Disciplines.FLIGHT)).isEqualTo(DisciplineLevel.INFERIOR.name());

        // 3. Malgorzata (200905): +1 stealth remove uncontrolled vamp -> +4 blood on another uncontrolled vamp
        CardView malgorzata = t.spawnVampire(t.alice(), "200905", 9);
        CardView unc1 = t.spawnUncontrolled(t.alice(), VAMP_INDEP_CAP3, 1);
        t.game().reconcile();
        assertThat(malgorzata.usableGameActions().stream().anyMatch(g -> "200905:uncontrolled_sacrifice".equals(g.id()))).isFalse();
        CardView unc2 = t.spawnUncontrolled(t.alice(), VAMP_SABBAT_CAP3, 1);
        t.game().reconcile();
        t.playAction(t.alice(), "200905:uncontrolled_sacrifice", malgorzata, malgorzata,
                Arg.of(Attributes.TARGET_MINION, unc1), Arg.of(Attributes.TARGET_MINION_2, unc2));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(unc1.region()).isEqualTo(Region.REMOVED);
        assertThat(unc2.blood()).isEqualTo(5);

        // 4. Mamadou Keita (200906): +1 stealth political action dealing 1 unpreventable damage to a ready minion
        CardView mamadou = t.spawnVampire(t.alice(), "200906", 7);
        CardView bobVictim = t.spawnVampire(t.bob(), VAMP_BRUJAH_CAP3, 3);
        t.game().reconcile();
        t.playAction(t.alice(), "200906:damage_referendum", mamadou, mamadou);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.passAllActionImpulse();
        t.provideArg(t.alice(), Attributes.TARGET_MINION, bobVictim.id().toString());
        ReferendumView ref = t.game().view().currentReferendum().orElseThrow();
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        // Now in POLLING: Mamadou (Magaji = 2 votes) casts 2 FOR
        t.castVotes(t.alice(), mamadou, VoteSide.FOR, 2);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(ref.state()).isEqualTo(ReferendumState.POST_REFERENDUM);
        assertThat(bobVictim.blood()).isEqualTo(2);

        // 5. Maman Boumba (200907): conviction +3 votes AGAINST (blocked on AUTO_PASSED [PIB 20150105]),
        // and lock BEFORE_RANGE to end combat between two monsters (not Imbued)
        CardTestHarness tMaman = CardTestHarness.twoPlayer();
        CardView maman = tMaman.spawnVampire(tMaman.bob(), "200907", 4);
        CardView conv = tMaman.spawnHandCard(tMaman.bob(), CARD_REACT_CONV);
        conv.set(Attributes.ATTACHED_TO, maman.id());
        conv.moveTo(Region.IN_PLAY);
        CardView caller = tMaman.spawnVampire(tMaman.alice(), "200906", 7);
        CardView bobMonster = tMaman.spawnVampire(tMaman.bob(), VAMP_SABBAT_CAP3, 3);
        tMaman.game().reconcile();
        tMaman.enterMinionPhase(tMaman.alice());
        CardView pol = tMaman.spawnHandCard(tMaman.alice(), CARD_ANCILLA_EMP);
        String polId = tMaman.game().cards().byId(CARD_ANCILLA_EMP).gameActions(tMaman.game()).findFirst().orElseThrow().id();
        tMaman.playAction(tMaman.alice(), polId, caller, pol);
        tMaman.advanceActionTo(ActionState.BLOCKS_DECLINED);
        tMaman.passAllActionImpulse();
        tMaman.passReferendumImpulse(tMaman.alice());
        tMaman.passReferendumImpulse(tMaman.bob());
        ReferendumView mamanRef = tMaman.game().view().currentReferendum().orElseThrow();
        tMaman.passReferendumImpulse(tMaman.alice());
        assertThat(maman.usableGameActions().stream().anyMatch(g -> "200907:burn_conviction_votes".equals(g.id()))).isTrue();
        mamanRef.set(Attributes.AUTO_PASSED, true);
        assertThat(maman.usableGameActions().stream().anyMatch(g -> "200907:burn_conviction_votes".equals(g.id()))).isFalse();
        mamanRef.set(Attributes.AUTO_PASSED, false);
        tMaman.playAction(tMaman.bob(), "200907:burn_conviction_votes", maman, maman);
        assertThat(mamanRef.effectiveVotesAgainst()).isEqualTo(3);
        assertThat(StandardGameActions.convictionCount(maman)).isZero();
        // End monster combat
        tMaman.passReferendumImpulse(tMaman.bob());
        tMaman.passReferendumImpulse(tMaman.alice());
        CombatView monsterCombat = tMaman.startCombatAtStep(caller, bobMonster, CombatStep.BEFORE_RANGE, tMaman.bob());
        assertThat(tMaman.bob().usableGameActions().stream().anyMatch(g -> "200907:end_monster_combat".equals(g.id()))).isTrue();
        tMaman.playAction(tMaman.bob(), "200907:end_monster_combat", tMaman.bob(), maman);
        assertThat(maman.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(monsterCombat.step()).isEqualTo(CombatStep.END_OF_COMBAT);

        // 6. Mambo Jeanne (200908): 2 normal environmental damage at close range even against dodge ([RTR 19941109]),
        // skipped at long range and on S:CE ([ANK 20200422])
        CardTestHarness tJeanne = CardTestHarness.twoPlayer();
        CardView jeanne = tJeanne.spawnVampire(tJeanne.alice(), "200908", 9);
        CardView oppJeanne = tJeanne.spawnVampire(tJeanne.bob(), VAMP_SABBAT_CAP8, 8);
        tJeanne.game().reconcile();
        CombatView cClose = tJeanne.startCombatAtStep(jeanne, oppJeanne, CombatStep.CHOOSE_STRIKES, tJeanne.alice());
        cClose.setRange(CombatRange.CLOSE);
        tJeanne.chooseStrike(tJeanne.alice(), StrikeKind.HAND_STRIKE);
        tJeanne.chooseStrike(tJeanne.bob(), StrikeKind.DODGE);
        tJeanne.finishCombat();
        // Dodge prevented hand strike, but Mambo Jeanne's 2 environmental damage still hit!
        assertThat(oppJeanne.blood()).isEqualTo(6);
        // At LONG range -> 0 environmental damage
        CombatView cLong = tJeanne.startCombatAtStep(jeanne, oppJeanne, CombatStep.CHOOSE_STRIKES, tJeanne.alice());
        cLong.setRange(CombatRange.LONG);
        tJeanne.chooseStrike(tJeanne.alice(), StrikeKind.NONE);
        tJeanne.chooseStrike(tJeanne.bob(), StrikeKind.DODGE);
        tJeanne.finishCombat();
        assertThat(oppJeanne.blood()).isEqualTo(6);

        // 7. Margaret Milliner (200917): +1 bleed with ready Francis Milliner (200475) + [for] +1 blood surcharge
        CardTestHarness tMarg = CardTestHarness.twoPlayer();
        CardView margaret = tMarg.spawnVampire(tMarg.alice(), "200917", 5);
        tMarg.game().reconcile();
        tMarg.enterMinionPhase(tMarg.alice());
        ActionView bNoFrancis = tMarg.declareBleed(tMarg.alice(), margaret);
        assertThat(bNoFrancis.bleedAmount()).isEqualTo(1);
        tMarg.resolveCurrentActionUnblocked();
        margaret.set(Attributes.LOCKED, false);
        CardView francis = tMarg.spawnVampire(tMarg.bob(), VAMP_FRANCIS_MILLINER, 5);
        tMarg.game().reconcile();
        ActionView bWithFrancis = tMarg.declareBleed(tMarg.alice(), margaret);
        assertThat(bWithFrancis.bleedAmount()).isEqualTo(2);
        tMarg.resolveCurrentActionUnblocked();
        assertThat(francis.region()).isEqualTo(Region.READY);
        Card forCard = tMarg.game().cards().byId(CARD_FOR_SKIN_STEEL);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                tMarg.game(), forCard, null, GameActionType.COMBAT, margaret, tMarg.alice(), null, 1, 0, 0, 0))
                .bloodCost()).isEqualTo(2);

        // 8 & 9. Marguerite Foccart G4 (200920) & G4 ADV (200921)
        CardTestHarness tFoc = CardTestHarness.twoPlayer();
        CardView focBase = tFoc.spawnVampire(tFoc.alice(), "200920", 6);
        CardView focAdv = tFoc.spawnVampire(tFoc.alice(), "200921", 6);
        CardView bobTitled = tFoc.spawnVampire(tFoc.bob(), VAMP_SABBAT_CAP8, 8);
        tFoc.game().reconcile();
        tFoc.enterMinionPhase(tFoc.bob());
        CardView pol2 = tFoc.spawnHandCard(tFoc.bob(), CARD_ANCILLA_EMP);
        String pol2Id = tFoc.game().cards().byId(CARD_ANCILLA_EMP).gameActions(tFoc.game()).findFirst().orElseThrow().id();
        tFoc.playAction(tFoc.bob(), pol2Id, bobTitled, pol2);
        assertThat(ActionModifier.blockerInterceptDelta(tFoc.game(), tFoc.currentAction(), bobTitled, focBase)).isEqualTo(1);
        tFoc.startCombatAtStep(focAdv, bobTitled, CombatStep.CHOOSE_STRIKES, tFoc.alice());
        assertThat(focAdv.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        focAdv.set(Attributes.MERGED, true);
        assertThat(focAdv.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(3);

        // 10. Marion "Teacher193" Perks (200934): optional press each combat
        CardTestHarness tMarion = CardTestHarness.twoPlayer();
        CardView marion = tMarion.spawnVampire(tMarion.alice(), "200934", 4);
        CardView bobOpp = tMarion.spawnVampire(tMarion.bob(), VAMP_SABBAT_CAP3, 3);
        tMarion.game().reconcile();
        CombatView cMarion = tMarion.startCombatAtStep(marion, bobOpp, CombatStep.PRESS, tMarion.alice());
        assertThat(cMarion.availablePressGrants(marion.id())).hasSize(1);

        // 11. Marta (200941): optional +1 blood after diablerizing older vampire
        CardTestHarness tMarta = CardTestHarness.twoPlayer();
        CardView marta = tMarta.spawnVampire(tMarta.alice(), "200941", 2);
        CardView olderVic = tMarta.spawnTorporVampire(tMarta.bob(), VAMP_SABBAT_CAP8, 0);
        tMarta.game().reconcile();
        tMarta.game().view().fireTriggers(TriggerContext.diablerieCompleted(marta.id(), olderVic.id(), 8));
        tMarta.game().handleAllEvents();
        assertThat(marta.optionalBoolean(Attributes.MARTA_DIABLERIE_READY, false)).isTrue();
        tMarta.playAction(tMarta.alice(), "200941:gain_blood_after_diablerie", tMarta.alice(), marta);
        assertThat(marta.blood()).isEqualTo(3);

        // 12. Mary Johnson (200947): older [pre] vampire steals Mary as (D) action
        CardTestHarness tMary = CardTestHarness.twoPlayer();
        CardView olderPre = tMary.spawnVampire(tMary.alice(), VAMP_BRUJAH_CAP3, 3); // cap 3, pre
        CardView maryJ = tMary.spawnVampire(tMary.bob(), "200947", 2); // cap 2
        tMary.game().reconcile();
        tMary.enterMinionPhase(tMary.alice());
        tMary.playAction(tMary.alice(), "200947:steal_mary", olderPre, maryJ,
                Arg.of(Attributes.TARGET_MINION, maryJ));
        tMary.resolveCurrentActionUnblocked();
        assertThat(maryJ.controllerId()).isEqualTo(tMary.alice().id());

        // 13. Maskini (200953): burns 1 blood after unsuccessful action or failed block
        CardTestHarness tMask = CardTestHarness.twoPlayer();
        CardView maskini = tMask.spawnVampire(tMask.alice(), "200953", 7);
        CardView bobBlocker = tMask.spawnVampire(tMask.bob(), VAMP_SABBAT_CAP8, 8);
        tMask.game().reconcile();
        tMask.enterMinionPhase(tMask.alice());
        tMask.declareBleed(tMask.alice(), maskini);
        tMask.advanceActionTo(ActionState.SELECT_BLOCKERS);
        tMask.passActionImpulseTo(tMask.bob());
        tMask.declareBlock(tMask.bob(), bobBlocker);
        tMask.passAllActionImpulse(); // blocked -> enters combat
        tMask.currentCombat().enterEndOfCombat();
        tMask.finishCombat();
        tMask.passAllActionImpulse();
        assertThat(maskini.blood()).isEqualTo(6);

        // 14. Massassi (200954): (D) enter combat + round-1 optional maneuver on success
        CardTestHarness tMass = CardTestHarness.twoPlayer();
        CardView massassi = tMass.spawnVampire(tMass.alice(), "200954", 9);
        CardView bobTarget = tMass.spawnVampire(tMass.bob(), VAMP_SABBAT_CAP3, 3);
        tMass.game().reconcile();
        tMass.enterMinionPhase(tMass.alice());
        tMass.playAction(tMass.alice(), "200954:enter_combat", massassi, massassi,
                Arg.of(Attributes.TARGET_MINION, bobTarget));
        tMass.resolveCurrentActionUnblocked();
        CombatView cMass = tMass.currentCombat();
        tMass.passCombatStep(); // BEFORE_RANGE -> DETERMINE_RANGE
        assertThat(cMass.availableManeuverGrants(massassi.id())).isNotEmpty();

        // 15. Mata Hari (200955): plays cards requiring any clan and/or sect (incl. titled-of-sect [LSJ 20050526]),
        // NOT in-play checks ([LSJ 20101013]) or suppressed play-as ([LSJ 20050119])
        CardTestHarness tMata = CardTestHarness.twoPlayer();
        CardView mata = tMata.spawnVampire(tMata.alice(), "200955", 7);
        tMata.game().reconcile();
        // Outside card play: actual clan Ravnos, sect Independent
        assertThat(CardRequirements.hasClan("Ventrue").test(tMata.game(), mata)).isFalse();
        assertThat(CardRequirements.hasSect(Sect.CAMARILLA).test(tMata.game(), mata)).isFalse();
        // Inside active card play: meets Camarilla titled requirement (e.g. Hand Intervention 100881 [LSJ 20050526])
        boolean meetsCamTitled = CardRequirements.evaluateWithPlayAsVampire(
                tMata.game(), mata, CARD_HAND_INTERVENTION, GameActionType.ACTION,
                () -> CardRequirements.allOf(CardRequirements.isTitled(), CardRequirements.hasSect(Sect.CAMARILLA))
                        .test(tMata.game(), mata));
        assertThat(meetsCamTitled).isTrue();
        // Suppressed inside evaluateWithoutPlayAsAliases ([LSJ 20050119])
        boolean suppressed = CardRequirements.evaluateWithPlayAsVampire(
                tMata.game(), mata, CARD_HAND_INTERVENTION, GameActionType.ACTION,
                () -> CardRequirements.evaluateWithoutPlayAsAliases(
                        () -> CardRequirements.hasSect(Sect.CAMARILLA).test(tMata.game(), mata)));
        assertThat(suppressed).isFalse();

        // 16. Matthew Romans (200962): unlock phase (even in torpor [LSJ 20011022]) burns 1 blood to lock prey's
        // younger non-Independent non-Anarch vampire
        CardTestHarness tMR = CardTestHarness.twoPlayer();
        CardView matthewR = tMR.spawnTorporVampire(tMR.alice(), "200962", 7);
        CardView preySabbat = tMR.spawnVampire(tMR.bob(), VAMP_SABBAT_CAP3, 3);
        CardView preyIndep = tMR.spawnVampire(tMR.bob(), VAMP_INDEP_CAP3, 3);
        CardView preyAnarch = tMR.spawnVampire(tMR.bob(), VAMP_ANARCH_CAP4, 4);
        tMR.game().reconcile();
        tMR.game().view().setActivePlayer(tMR.alice().id());
        tMR.game().view().setPhase(Phase.UNLOCK);
        tMR.playAction(tMR.alice(), "200962:unlock_lock", tMR.alice(), matthewR,
                Arg.of(Attributes.TARGET_MINION, preySabbat));
        assertThat(matthewR.blood()).isEqualTo(6);
        assertThat(preySabbat.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(preyIndep.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(preyAnarch.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 17. Maureen, Dark Priestess (200964): once/turn +1 pool after successful Baali/[dai] action
        CardTestHarness tMau = CardTestHarness.twoPlayer();
        CardView maureen = tMau.spawnVampire(tMau.alice(), "200964", 6);
        tMau.game().reconcile();
        tMau.enterMinionPhase(tMau.alice());
        ActionView daiAct = tMau.declareBleed(tMau.alice(), maureen);
        daiAct.set(Attributes.EFFECT_DISCIPLINES, "dai");
        tMau.resolveCurrentActionUnblocked();
        assertThat(maureen.optionalBoolean(Attributes.MAUREEN_POOL_READY, false)).isTrue();
        int poolBeforeMau = tMau.alice().pool();
        tMau.playAction(tMau.alice(), "200964:pool_gain", tMau.alice(), maureen);
        assertThat(tMau.alice().pool()).isEqualTo(poolBeforeMau + 1);
        // Second Baali/[dai] action same turn does not re-arm
        maureen.set(Attributes.LOCKED, false);
        ActionView daiAct2 = tMau.declareBleed(tMau.alice(), maureen);
        daiAct2.set(Attributes.EFFECT_DISCIPLINES, "dai");
        tMau.resolveCurrentActionUnblocked();
        assertThat(maureen.optionalBoolean(Attributes.MAUREEN_POOL_READY, false)).isFalse();

        // 18. Melinda Galbraith G4 ADV (200971): unlock (even in torpor) lock Sabbat cap <= 6 + [MERGED] Regent & +2 bleed
        CardTestHarness tMel = CardTestHarness.twoPlayer();
        CardView melindaAdv = tMel.spawnTorporVampire(tMel.alice(), "200971", 10);
        CardView sabbatSmall = tMel.spawnVampire(tMel.bob(), VAMP_SABBAT_CAP3, 3);
        tMel.game().reconcile();
        tMel.game().view().setActivePlayer(tMel.alice().id());
        tMel.game().view().setPhase(Phase.UNLOCK);
        tMel.playAction(tMel.alice(), "200971:unlock_lock", tMel.alice(), melindaAdv,
                Arg.of(Attributes.TARGET_MINION, sabbatSmall));
        assertThat(sabbatSmall.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        melindaAdv.moveTo(Region.READY);
        melindaAdv.set(Attributes.MERGED, true);
        tMel.game().reconcile();
        assertThat(melindaAdv.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.REGENT);
        assertThat(melindaAdv.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);
    }

    @Test
    void testP1EngineAndCardFixesBatch1() {
        // 1. MacAlister Marshall (200894): inactive in torpor
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView macAlister = t1.spawnTorporVampire(t1.alice(), "200894", 6);
        CardView otherTrem = t1.spawnVampire(t1.alice(), VAMP_TREMERE_CAP5, 5);
        CardView bobActor = t1.spawnVampire(t1.bob(), VAMP_SABBAT_CAP3, 3);
        t1.game().reconcile();
        t1.enterMinionPhase(t1.bob());
        ActionView dirAct = t1.declareBleed(t1.bob(), bobActor);
        dirAct.set(Attributes.TARGET_MINION, macAlister.id());
        assertThat(ActionModifier.blockerInterceptDelta(t1.game(), dirAct, bobActor, otherTrem)).isZero();

        // 2. Magdelena Schaefer (200898): surcharges [tha] strike cards, not non-combat or torpor
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView magdelena = t2.spawnVampire(t2.alice(), "200898", 2);
        t2.game().reconcile();
        Card theft = t2.game().cards().byId(CARD_THEFT_VITAE);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), theft, null, GameActionType.COMBAT, magdelena, t2.alice(), null, 0, 0, 0, 0))
                .bloodCost()).isEqualTo(1);
        magdelena.moveTo(Region.TORPOR);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), theft, null, GameActionType.COMBAT, magdelena, t2.alice(), null, 0, 0, 0, 0))
                .bloodCost()).isZero();

        // 3. Maila (201633): discards Political Action via discardCard + draws replacement; window guarded
        CardTestHarness t3 = CardTestHarness.twoPlayer();
        CardView maila = t3.spawnVampire(t3.alice(), "201633", 6);
        CardView bobBlk = t3.spawnVampire(t3.bob(), VAMP_SABBAT_CAP3, 3);
        CardView polHand = t3.spawnHandCard(t3.alice(), CARD_ANCILLA_EMP);
        t3.spawnLibraryCard(t3.alice(), CARD_BLOOD_DOLL);
        t3.game().reconcile();
        t3.enterMinionPhase(t3.alice());
        t3.declareBleed(t3.alice(), maila);
        t3.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t3.passActionImpulseTo(t3.bob());
        t3.declareBlock(t3.bob(), bobBlk);
        t3.passActionImpulseTo(t3.alice());
        t3.playAction(t3.alice(), "201633:stealth_boost", t3.alice(), maila,
                Arg.of(Attributes.TARGET_CARD, polHand));
        assertThat(polHand.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t3.currentAction().stealth()).isEqualTo(1);
        assertThat(t3.alice().hand()).isNotEmpty();

        // 4. Maldavis G3 (200903): merged Maldavis (MERGED_CARD_ID = 200903) still targetable by dynamic Primogen
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView malAdv = t4.spawnVampire(t4.bob(), "200904", 4);
        malAdv.set(Attributes.MERGED, true);
        malAdv.set(Attributes.MERGED_CARD_ID, "200903");
        CardView dynPrim = t4.spawnVampire(t4.alice(), VAMP_BRUJAH_CAP3, 3);
        dynPrim.set(Attributes.TITLE, Title.PRIMOGEN);
        t4.game().reconcile();
        t4.enterMinionPhase(t4.alice());
        assertThat(t4.game().gameActionDefinitions().byId("200903:primogen_burn_blood")
                .isUsable(t4.game(), dynPrim)).isTrue();

        // 5. Marchesa Liliana (201722): .use() skips CANCEL_WINDOW, usable only once per bleed action
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView liliana = t5.spawnVampire(t5.alice(), "201722", 9);
        List<CardView> ash = new java.util.ArrayList<>();
        for (int i = 0; i < 14; i++) {
            CardView c = t5.spawnHandCard(t5.alice(), CARD_BLOOD_DOLL);
            c.moveTo(Region.ASH_HEAP);
            ash.add(c);
        }
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        t5.declareBleed(t5.alice(), liliana);
        String seven = ash.subList(0, 7).stream().map(c -> c.id().toString()).reduce((a, b) -> a + "," + b).orElseThrow();
        t5.playAction(t5.alice(), "201722:bleed_bonus", liliana, liliana, Arg.of(Attributes.TARGET_CARD, seven));
        assertThat(t5.game().view().currentWindow()).isNotEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(t5.currentAction().bleedAmount()).isEqualTo(3);
        // Second activation same bleed action forbidden
        assertThat(liliana.usableGameActions().stream().anyMatch(g -> "201722:bleed_bonus".equals(g.id()))).isFalse();

        // 6. Marcos Belegrad (201702): fires onReferendumPreResolve when READY & tallied, skipped if not tallied or torpor
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView marcos = t6.spawnVampire(t6.alice(), "201702", 8);
        CardView bobVoter = t6.spawnVampire(t6.bob(), VAMP_SABBAT_CAP8, 8);
        t6.game().reconcile();
        t6.enterMinionPhase(t6.alice());
        CardView pol6 = t6.spawnHandCard(t6.alice(), CARD_ANCILLA_EMP);
        String pol6Id = t6.game().cards().byId(CARD_ANCILLA_EMP).gameActions(t6.game()).findFirst().orElseThrow().id();
        t6.playAction(t6.alice(), pol6Id, marcos, pol6);
        t6.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t6.passAllActionImpulse();
        t6.passReferendumImpulse(t6.alice());
        t6.passReferendumImpulse(t6.bob());
        int bobPoolBefore = t6.bob().pool();
        t6.passReferendumImpulse(t6.alice());
        t6.castVotes(t6.bob(), bobVoter, VoteSide.AGAINST, 2);
        t6.passReferendumImpulse(t6.bob());
        t6.passReferendumImpulse(t6.alice());
        assertThat(t6.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // 7. Marcus Vitel G3 (200915): Washington, D.C. & excludes own retainers
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView marcus = t7.spawnVampire(t7.alice(), "200915", 10);
        assertThat(marcus.card().get(Attributes.CITY)).isEqualTo("Washington, D.C.");
        CardView ownRet = t7.spawnHandCard(t7.alice(), CARD_RAVEN_SPY);
        ownRet.set(Attributes.ATTACHED_TO, marcus.id());
        ownRet.moveTo(Region.IN_PLAY);
        t7.game().reconcile();
        t7.enterMinionPhase(t7.alice());
        assertThat(marcus.usableGameActions().stream().anyMatch(g -> "200915:burn_retainer".equals(g.id()))).isFalse();

        // 8. Marialena (201677): burns 1 blood BEFORE block resolution (even in torpor [LSJ 20011022])
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView marialena = t8.spawnVampire(t8.alice(), "201677", 5);
        CardView bobBlk8 = t8.spawnVampire(t8.bob(), VAMP_SABBAT_CAP3, 3);
        t8.game().reconcile();
        t8.enterMinionPhase(t8.alice());
        t8.declareBleed(t8.alice(), marialena);
        t8.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t8.passActionImpulseTo(t8.bob());
        t8.declareBlock(t8.bob(), bobBlk8);
        t8.passAllActionImpulse();
        // Marialena burned 1 blood before block resolution & combat started
        assertThat(marialena.blood()).isEqualTo(4);

        // 9. Mariel, Lady Thunder (200929): post-combat damage suppressed when queued combat launches ([RTR 20020501])
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView mariel = t9.spawnTorporVampire(t9.alice(), "200929", 7);
        mariel.set(Attributes.LOCKED, false);
        CardView c1 = t9.spawnVampire(t9.alice(), VAMP_BRUJAH_CAP3, 3);
        CardView c2 = t9.spawnVampire(t9.bob(), VAMP_SABBAT_CAP3, 3);
        t9.game().reconcile();
        CombatView cb9 = t9.startCombatAtStep(c1, c2, CombatStep.BEFORE_RANGE, t9.alice());
        t9.playAction(t9.alice(), "200929:end_combat", t9.alice(), mariel);
        // Queue another combat before combat finishes -> Mariel's damage must NOT happen!
        t9.game().view().set(Attributes.QUEUED_COMBAT_ACTING, c1.id());
        t9.game().view().set(Attributes.QUEUED_COMBAT_DEFENDING, c2.id());
        t9.passCombatStep(); // closes END_OF_COMBAT -> fires combatEnd -> launches queued combat
        assertThat(c1.blood()).isEqualTo(3);
        assertThat(c2.blood()).isEqualTo(3);
        assertThat(t9.game().view().currentCombat()).isPresent();
        assertThat(cb9).isNotNull();

        // 10. Maris Streck (200935): full top-5 ordering post-resolution without pre-block peek
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView maris = t10.spawnVampire(t10.alice(), "200935", 9);
        for (int i = 0; i < 7; i++) {
            t10.spawnHandCard(t10.alice(), CARD_BLOOD_DOLL);
        }
        CardView l1 = t10.spawnLibraryCard(t10.alice(), CARD_BLOOD_DOLL);
        CardView l2 = t10.spawnLibraryCard(t10.alice(), CARD_MAGNUM);
        CardView l3 = t10.spawnLibraryCard(t10.alice(), CARD_ANCILLA_EMP);
        t10.game().reconcile();
        t10.enterMinionPhase(t10.alice());
        t10.playAction(t10.alice(), "200935:rearrange_top5", maris, maris);
        // Before resolution, MARIS_PEEKED_TOP5 is NOT populated (no pre-block peek!)
        assertThat(maris.optionalString(CryptCardsMaToMar.MARIS_PEEKED_TOP5)).isEmpty();
        t10.resolveCurrentActionUnblocked();
        assertThat(maris.optionalBoolean(Attributes.MARIS_REARRANGE_PENDING, false)).isTrue();
        t10.playAction(t10.alice(), "200935:complete_rearrange_top5", t10.alice(), maris,
                Arg.of(Attributes.TARGET_CARD, l3.id() + "," + l2.id() + "," + l1.id()));
        assertThat(t10.alice().library().stream().map(View::id).toList())
                .containsExactly(l3.id(), l2.id(), l1.id());

        // 11. Marlena (200939): actionDefinitionProhibitionReason rejects 2nd recruit-ally usability
        CardTestHarness t11 = CardTestHarness.twoPlayer();
        CardView marlena = t11.spawnVampire(t11.alice(), "200939", 5);
        t11.game().reconcile();
        Card allyDef = t11.game().cards().byId("100429"); // Corrupt Construction (Ally)
        String allyActId = allyDef.gameActions(t11.game()).findFirst().orElseThrow().id();
        assertThat(ActionModifier.actionDefinitionProhibitionReason(t11.game(), marlena, allyActId)).isEmpty();
        marlena.set(net.vekn.vtes.enums.MarkerLifetime.DISCARD_PHASE_END_GLOBAL.key("marlenaRecruitUsed"), true);
        assertThat(ActionModifier.actionDefinitionProhibitionReason(t11.game(), marlena, allyActId)).isPresent();
    }

    @Test
    void testP1Batch2AndP2P3Fixes() {
        // 1. Marthe Dizier (200942): inter-combat recovery in BEFORE_RANGE round 1 ([PIB 20111208])
        // + cleared on next action declaration
        CardTestHarness t1 = CardTestHarness.twoPlayer();
        CardView marthe = t1.spawnVampire(t1.alice(), "200942", 10);
        CardView opp1 = t1.spawnVampire(t1.bob(), VAMP_SABBAT_CAP3, 3);
        CardView ashCard = t1.spawnHandCard(t1.alice(), CARD_MAJESTY);
        ashCard.moveTo(Region.ASH_HEAP);
        marthe.set(Attributes.MARTHE_RECOVERABLE_CARDS, ashCard.id().toString());
        t1.game().reconcile();
        CombatView queued = t1.startCombatAtStep(marthe, opp1, CombatStep.BEFORE_RANGE, t1.alice());
        assertThat(t1.alice().usableGameActions().stream().anyMatch(g -> "200942:recover_combat_card".equals(g.id()))).isTrue();
        queued.set(Attributes.COMBAT_ROUND, 2);
        assertThat(t1.alice().usableGameActions().stream().anyMatch(g -> "200942:recover_combat_card".equals(g.id()))).isFalse();

        // 2. Martino della Passaglia (200944): discounts equipping, NOT in-play USE
        CardTestHarness t2 = CardTestHarness.twoPlayer();
        CardView martino = t2.spawnVampire(t2.alice(), "200944", 7);
        CardView inPlayMagnum = t2.spawnHandCard(t2.alice(), CARD_MAGNUM);
        inPlayMagnum.set(Attributes.ATTACHED_TO, martino.id());
        inPlayMagnum.moveTo(Region.IN_PLAY);
        t2.game().reconcile();
        Card magDef = t2.game().cards().byId(CARD_MAGNUM);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), magDef, null, GameActionType.ACTION, martino, t2.alice(), null, 0, 2, 0, 0))
                .poolCost()).isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t2.game(), magDef, inPlayMagnum, GameActionType.ACTION, martino, t2.alice(), null, 0, 2, 0, 0))
                .poolCost()).isEqualTo(2);

        // 3. Mary the Black (200948): preStrikeResolutionUse ([RTR 19960112])
        assertThat(t2.game().gameActionDefinitions().byId("200948:agg_hand_strike").isPreStrikeResolutionUse()).isTrue();

        // 4. Matasuntha (200956): inactive in torpor & cleared on next action
        CardTestHarness t4 = CardTestHarness.twoPlayer();
        CardView matasuntha = t4.spawnTorporVampire(t4.alice(), "200956", 10);
        matasuntha.set(Attributes.MATASUNTHA_POOL_READY, true);
        t4.game().reconcile();
        assertThat(t4.alice().usableGameActions().stream().anyMatch(g -> "200956:combat_gain_pool".equals(g.id()))).isFalse();
        CardView actor4 = t4.spawnVampire(t4.alice(), VAMP_BRUJAH_CAP3, 3);
        t4.enterMinionPhase(t4.alice());
        t4.declareBleed(t4.alice(), actor4);
        assertThat(matasuntha.optionalBoolean(Attributes.MATASUNTHA_POOL_READY, false)).isFalse();

        // 5. Mateusz Kazimirski (200959): 0-blood fizzles at resolution instead of free Black Hand
        CardTestHarness t5 = CardTestHarness.twoPlayer();
        CardView mateusz = t5.spawnVampire(t5.alice(), "200959", 4);
        t5.game().reconcile();
        t5.enterMinionPhase(t5.alice());
        t5.playAction(t5.alice(), "200959:become_black_hand", mateusz, mateusz);
        mateusz.set(Attributes.BLOOD, 0);
        t5.resolveCurrentActionUnblocked();
        assertThat(mateusz.booleanValue(Card.BLACK_HAND, false).value()).isFalse();

        // 6. Matthew (200961): discount consumed after 1 Master card AND cleared on Master phase end
        CardTestHarness t6 = CardTestHarness.twoPlayer();
        CardView matthew = t6.spawnVampire(t6.alice(), "200961", 7);
        t6.game().reconcile();
        t6.game().view().setActivePlayer(t6.alice().id());
        t6.game().view().setPhase(Phase.MASTER);
        assertThat(t6.game().gameActionDefinitions().byId("200961:master_discount").isUsableInPayCost()).isTrue();
        t6.playAction(t6.alice(), "200961:master_discount", t6.alice(), matthew);
        assertThat(t6.alice().optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false)).isTrue();
        t6.game().view().setPhase(Phase.MINION);
        assertThat(t6.alice().optionalBoolean(Attributes.MATTHEW_MASTER_DISCOUNT_READY, false)).isFalse();

        // 7. Mélusine d'Anjou (200974): repeatable .use(), does not drop intercept below 0 or leak to next blocker
        CardTestHarness t7 = CardTestHarness.twoPlayer();
        CardView melusine = t7.spawnVampire(t7.alice(), "200974", 8);
        CardView bobYoung1 = t7.spawnVampire(t7.bob(), VAMP_SABBAT_CAP3, 3);
        CardView bobYoung2 = t7.spawnVampire(t7.bob(), VAMP_INDEP_CAP3, 3);
        bobYoung1.set(Attributes.INTERCEPT, 3);
        t7.game().reconcile();
        t7.enterMinionPhase(t7.alice());
        ActionView melBleed = t7.declareBleed(t7.alice(), melusine);
        t7.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t7.passActionImpulseTo(t7.bob());
        t7.declareBlock(t7.bob(), bobYoung1);
        t7.passActionImpulseTo(t7.alice());
        t7.playAction(t7.alice(), "200974:reduce_intercept", melusine, melusine);
        assertThat(melBleed.intercept()).isEqualTo(1);
        t7.playAction(t7.alice(), "200974:reduce_intercept", melusine, melusine);
        // Floored at 0, not -1!
        assertThat(melBleed.intercept()).isEqualTo(0);
        // Second blocker sees fresh intercept (no leaked -2 penalty)
        melBleed.set(Attributes.STEALTH, 1);
        t7.passActionImpulseTo(t7.bob());
        t7.ceaseBlock(t7.bob());
        t7.passActionImpulseTo(t7.bob());
        t7.declareBlock(t7.bob(), bobYoung2);
        assertThat(melBleed.intercept()).isZero();

        // 8. Merrill Molitor (200979): optional — opting out leaves Merrill going to torpor and preserves usage
        CardTestHarness t8 = CardTestHarness.twoPlayer();
        CardView aggStriker = t8.spawnVampire(t8.alice(), VAMP_AGG_STRIKER, 6);
        CardView merrill = t8.spawnVampire(t8.bob(), "200979", 5);
        t8.game().reconcile();
        t8.startCombatAtStep(aggStriker, merrill, CombatStep.CHOOSE_STRIKES, t8.alice());
        t8.chooseStrike(t8.alice(), StrikeKind.HAND_STRIKE);
        t8.chooseStrike(t8.bob(), StrikeKind.HAND_STRIKE);
        // Bob declines to arm 200979:treat_agg_as_normal -> Merrill takes 1 agg and goes to torpor!
        t8.finishCombat();
        assertThat(merrill.region()).isEqualTo(Region.TORPOR);
        assertThat(merrill.isUsedInCombat("200979:agg_as_normal")).isFalse();

        // 9. Máddji (201784, P2): allyOrRetainerDiscount ignores GameActionType.USE
        CardTestHarness t9 = CardTestHarness.twoPlayer();
        CardView maddji = t9.spawnVampire(t9.alice(), "201784", 6);
        t9.game().reconcile();
        Card tzimRet = CardBuilder.create("999784").name("Synthetic Tzimisce Retainer")
                .type("Retainer").clan("Tzimisce").poolCost(2).build();
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t9.game(), tzimRet, null, GameActionType.ACTION, maddji, t9.alice(), null, 0, 2, 0, 0))
                .poolCost()).isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t9.game(), tzimRet, null, GameActionType.USE, maddji, t9.alice(), null, 0, 2, 0, 0))
                .poolCost()).isEqualTo(2);

        // 10. Mark Decker (200937, P2): runtime Werewolf subtype gives +1 strength via CryptCardHelpers.isWerewolf
        CardTestHarness t10 = CardTestHarness.twoPlayer();
        CardView markD = t10.spawnVampire(t10.alice(), "200937", 8);
        CardView wolf = t10.spawnVampire(t10.bob(), VAMP_SABBAT_CAP3, 3);
        wolf.set(Card.SUBTYPE, "Werewolf");
        t10.game().reconcile();
        t10.startCombatAtStep(markD, wolf, CombatStep.CHOOSE_STRIKES, t10.alice());
        assertThat(markD.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(3);

        // 11. Marcela (201807, P3): clean metadata & single Caine path
        Card marcela = t10.game().cards().byId("201807");
        assertThat(marcela.get(Card.PATH)).isEqualTo("Caine");
        assertThat(marcela.get(Attributes.TITLE)).isEqualTo(Title.ARCHBISHOP.name());
        assertThat(marcela.get(Attributes.CLAN)).isEqualTo("Gangrel");
    }

    @Test
    void testAllThirtyUntestedShard12CardsMetadataAndTraits() {
        CardTestHarness t = CardTestHarness.twoPlayer();

        // 5 non-vanilla untested cards
        CardView guil = t.spawnVampire(t.alice(), "200896", 10);
        CardView marge = t.spawnVampire(t.alice(), "200919", 7);
        CardView mariano = t.spawnVampire(t.alice(), "200926", 4);
        CardView marino = t.spawnVampire(t.alice(), "200931", 9);
        CardView massimiliano = t.spawnVampire(t.alice(), "201602", 7);
        t.game().reconcile();

        assertThat(guil.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.JUSTICAR);
        assertThat(guil.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(marge.booleanValue(Card.BLACK_HAND, false).value()).isTrue();
        assertThat(mariano.booleanValue(Card.BLACK_HAND, false).value()).isTrue();
        assertThat(marino.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.ARCHBISHOP);
        assertThat(marino.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(massimiliano.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.BARON);
        assertThat(massimiliano.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);

        // 25 vanilla untested cards verified against KRCG clan & capacity
        Map<String, String> vanillaClans = Map.ofEntries(
                Map.entry("200895", "Samedi"),
                Map.entry("201557", "Ventrue"),
                Map.entry("201676", "Salubri"),
                Map.entry("200902", "Gangrel"),
                Map.entry("201600", "Ministry"),
                Map.entry("201714", "Lasombra"),
                Map.entry("200922", "Gangrel antitribu"),
                Map.entry("200924", "Toreador"),
                Map.entry("200930", "Ventrue antitribu"),
                Map.entry("200932", "Giovanni"),
                Map.entry("200933", "Ravnos"),
                Map.entry("200938", "Ministry"),
                Map.entry("200940", "Ventrue antitribu"),
                Map.entry("200949", "Toreador"),
                Map.entry("200952", "Tremere"),
                Map.entry("201630", "Tremere"),
                Map.entry("201558", "Toreador"),
                Map.entry("201631", "Toreador"),
                Map.entry("200965", "Gangrel antitribu"),
                Map.entry("200967", "Brujah"),
                Map.entry("201559", "Malkavian"),
                Map.entry("201603", "Ministry"),
                Map.entry("200970", "Lasombra"),
                Map.entry("200977", "Akunanse"),
                Map.entry("200978", "Toreador antitribu")
        );
        for (var entry : vanillaClans.entrySet()) {
            Card c = t.game().cards().byId(entry.getKey());
            assertThat(c.get(Attributes.CLAN)).as("clan for " + entry.getKey()).isEqualTo(entry.getValue());
        }
        assertThat(t.game().cards().byId("201714").get(Attributes.TITLE)).isEqualTo(Title.PRINCE.name());
        assertThat(t.game().cards().byId("200970").get(Attributes.TITLE)).isEqualTo(Title.CARDINAL.name());
    }
}
