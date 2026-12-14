package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsEtoF;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.exceptions.EngineInvalidArgumentException;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 10B Group 3 crypt vampires (20 special-text Group 3 vampires:
 * {@code 200212}, {@code 200224}, {@code 200332}, {@code 200351}, {@code 200378}, {@code 200379},
 * {@code 200401}, {@code 200402}, {@code 200403}, {@code 200414}, {@code 200423}, {@code 200428},
 * {@code 200431}, {@code 200448}, {@code 200456}, {@code 200462}, {@code 200499}, {@code 200503},
 * {@code 200589}, {@code 200604}).
 */
class VampireWave10BTest {

    private static final String CARD_ANCILLA = "100065";        // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)
    private static final String CARD_CONDITIONING = "100401";   // Conditioning ([dom] Action Modifier)
    private static final String CARD_OUTCAST_MAGE = "101337";   // Outcast Mage (Mage Ally, 2 pool)
    private static final String CARD_VENGEFUL_SPIRIT = "102107"; // Vengeful Spirit (Wraith Retainer)
    private static final String VAMP_CAM_SMALL = "200080";      // Andre LeRoux (Camarilla, cap 3)
    private static final String VAMP_RAV_SMALL = "200682";      // Jayakumar (Ravnos, cap 6)
    private static final String VAMP_HESHA = "200594";          // Hesha Ruhadze (G2)
    private static final String VAMP_SABBAT_OLDER = "200246";   // Carmen (Sabbat, cap 5)
    private static final String VAMP_TITLED = "200753";         // Karen Suadela (Prince, cap 7)

    @Test
    void bossCallihanBrunhildeDelizbietaDoctorStreckJuliusAndElizabethWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView bossBase = t.spawnVampire(t.alice(), "200212", 5);
        CardView torporVamp = t.spawnTorporVampire(t.alice(), VAMP_CAM_SMALL, 0);
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8);
        CardView doctorStreck = t.spawnVampire(t.alice(), "200351", 8);
        CardView juliusBase = t.spawnVampire(t.alice(), "200378", 5);
        CardView juliusAdv = t.spawnVampire(t.alice(), "200379", 5);
        CardView elizabeth = t.spawnVampire(t.alice(), "200414", 4);
        CardView bobRavnos = t.spawnVampire(t.bob(), VAMP_RAV_SMALL, 6);
        CardView delizbieta = t.spawnVampire(t.bob(), "200332", 7);
        CardView bobYounger = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 3);
        CardView bobHesha = t.spawnVampire(t.bob(), VAMP_HESHA, 6);
        t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // Dr. Julius Sutphen (ADV) (200379): fixed sect SABBAT, MERGED grants Archbishop + +1 strength vs Camarilla
        assertThat(juliusAdv.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.SABBAT);
        juliusAdv.set(Attributes.MERGED, true);
        assertThat(juliusAdv.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.ARCHBISHOP);

        t.enterMinionPhase(t.alice());

        // Brunhilde (ADV) (200224): Go Anarch costs 0 blood for controlled vampires (usable at 1 blood < 2, pays 0!)
        bossBase.set(Attributes.BLOOD, 1);
        t.playAction(t.alice(), StandardGameActions.GO_ANARCH, bossBase, bossBase);
        t.resolveCurrentActionUnblocked();
        assertThat(bossBase.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(bossBase.blood()).isEqualTo(1);
        bossBase.set(Attributes.BLOOD, 5);
        bossBase.set(Attributes.LOCKED, false);

        // Brunhilde (ADV) [MERGED]: D enter combat with a non-Anarch vampire (bobRavnos)
        // Also tests Delizbieta of the Dark Eyes (200332): +1 intercept on action directed at controlled Ravnos!
        brunhilde.set(Attributes.MERGED, true);
        t.playAction(t.alice(), "200224:merged_enter_combat", brunhilde, brunhilde,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobRavnos));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), delizbieta);
        assertThat(t.currentAction().intercept()).isEqualTo(1);
        t.currentAction().failCurrentBlock();
        t.resolveCurrentActionUnblocked(); // enters combat with bobRavnos
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Doctor Streck (200351): after successful bleed, Bob discards 1 card at random
        int bobHandBefore = t.bob().hand().size();
        t.declareBleed(t.alice(), doctorStreck);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().hand().size()).isEqualTo(bobHandBefore - 1);

        // Dr. Julius Sutphen (200378): younger vampire (cap 3 < 5) must burn 1 blood to attempt to block
        t.declareBleed(t.alice(), juliusBase);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        int youngerBefore = bobYounger.blood();
        t.declareBlock(t.bob(), bobYounger);
        assertThat(bobYounger.blood()).isEqualTo(youngerBefore - 1);
        t.currentAction().failCurrentBlock();
        t.resolveCurrentActionUnblocked();

        // Dr. Julius Sutphen (ADV) (200379): directed action burn 1 blood for +1 stealth when blocked; MERGED +1 strength vs Camarilla
        t.declareBleed(t.alice(), juliusAdv);
        int juliusAdvBefore = juliusAdv.blood();
        assertThat(isProvidedUsable(t, juliusAdv, "200379:directed_stealth", t.alice())).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobYounger).passActionImpulse(t.bob());
        assertThat(isProvidedUsable(t, juliusAdv, "200379:directed_stealth", t.alice())).isTrue();
        t.playAction(t.alice(), "200379:directed_stealth", t.alice(), juliusAdv);
        assertThat(juliusAdv.blood()).isEqualTo(juliusAdvBefore - 1);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        CombatView juliusCombat = t.startStandaloneCombat(juliusAdv, bobYounger);
        assertThat(juliusCombat.effectiveStrength(juliusAdv.id())).isEqualTo(2); // 1 base + 1 vs Camarilla
        juliusCombat.enterEndOfCombat();
        t.finishCombat();

        // Elizabeth Dimitros (200414): Hesha Ruhadze cannot block Elizabeth
        ActionView elizAct = t.declareBleed(t.alice(), elizabeth);
        assertThat(elizAct.isBlockingForbidden(bobHesha)).isTrue();
        t.resolveCurrentActionUnblocked();

        // Boss Callihan (200212): cannot rescue other vampires from torpor (placed last since negative test throws)
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.RESCUE, bossBase, bossBase,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, torporVamp)))
                .isInstanceOf(EngineInvalidArgumentException.class);
    }

    @Test
    void edithEnidEdwardNeallyEdwardVignesErebusAndErichthoWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView edith = t.spawnVampire(t.alice(), "200401", 5);
        CardView enid = t.spawnVampire(t.alice(), "200423", 5);
        CardView edwardNeally = t.spawnVampire(t.alice(), "200402", 7);
        CardView erebus = t.spawnVampire(t.alice(), "200428", 7);
        CardView erichtho = t.spawnVampire(t.alice(), "200431", 8);
        CardView edwardVignes = t.spawnVampire(t.bob(), "200403", 6);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 5);
        CardView bobDomCard = t.spawnHandCard(t.bob(), CARD_CONDITIONING);
        CardView wraithCard = t.spawnHandCard(t.alice(), CARD_VENGEFUL_SPIRIT);
        CardView mageCard = t.spawnHandCard(t.alice(), CARD_OUTCAST_MAGE);
        t.game().reconcile();

        // Edward Neally (200402): master phase action -> +1 EOT hand size
        t.enterMasterPhase(t.alice(), 1);
        assertThat(isProvidedUsable(t, edwardNeally, "200402:master_hand_size", t.alice())).isTrue();
        t.playAction(t.alice(), "200402:master_hand_size", t.alice(), edwardNeally);
        assertThat(t.alice().masterActions()).isEqualTo(0);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);

        t.enterMinionPhase(t.alice());

        // Edward Neally (200402): +1 stealth D action (1 blood) looking at prey's hand
        int edNeallyBefore = edwardNeally.blood();
        t.playAction(t.alice(), "200402:look_prey_hand", edwardNeally, edwardNeally,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(edwardNeally.blood()).isEqualTo(edNeallyBefore - 1);
        assertThat(edwardNeally.optionalString(CryptCardsEtoF.EDWARD_NEALLY_REVEALED_HAND))
                .isPresent();

        // Enid Blount (200423): Edith burns 1 blood to give Enid +1 stealth (repeatable while stealth is needed!)
        bobVamp.set(Attributes.INTERCEPT, 1);
        t.declareBleed(t.alice(), enid);
        int edithBefore = edith.blood();
        assertThat(isProvidedUsable(t, enid, "200423:edith_burn_stealth", t.alice())).isFalse();
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobVamp).passActionImpulse(t.bob());
        assertThat(isProvidedUsable(t, enid, "200423:edith_burn_stealth", t.alice())).isTrue();
        t.playAction(t.alice(), "200423:edith_burn_stealth", t.alice(), enid);
        t.playAction(t.alice(), "200423:edith_burn_stealth", t.alice(), enid);
        assertThat(edith.blood()).isEqualTo(edithBefore - 2);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        bobVamp.set(Attributes.INTERCEPT, 0);

        // Edith Blount (200401): with Enid ready, gets 1 optional maneuver and 1 optional press each combat
        CombatView edithCombat = t.startCombatAtStep(edith, bobVamp, CombatStep.DETERMINE_RANGE, t.alice());
        t.maneuver(t.alice(), t.findCombatEffect("200401:combat").id(), "200401:maneuver", CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(edithCombat.range()).isEqualTo(CombatRange.LONG);
        t.chooseStrike(t.alice(), net.vekn.vtes.enums.StrikeKind.NONE);
        t.chooseStrike(t.bob(), net.vekn.vtes.enums.StrikeKind.NONE);
        t.advanceCombatTo(CombatStep.PRESS);
        t.pressFromEffect(t.alice(), "200401:combat", "200401:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(edithCombat.round()).isEqualTo(2);
        edithCombat.enterEndOfCombat();
        t.finishCombat();

        // Erebus (200428) & Erichtho (200431): Wraith & Mage -1 cost discounts via CardCostCalculator
        Card wraithDef = wraithCard.card();
        CardCostCalculator.EffectiveCost erebusCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), wraithDef, wraithCard, GameActionType.ACTION, erebus, t.alice(), null,
                        CardCostCalculator.parsePrintedCost(wraithDef, Card.BLOOD_COST),
                        CardCostCalculator.parsePrintedCost(wraithDef, Card.POOL_COST),
                        0, 0));
        int baseWraithTotal = CardCostCalculator.parsePrintedCost(wraithDef, Card.BLOOD_COST)
                + CardCostCalculator.parsePrintedCost(wraithDef, Card.POOL_COST);
        assertThat(erebusCost.bloodCost() + erebusCost.poolCost()).isEqualTo(Math.max(0, baseWraithTotal - 1));

        Card mageDef = mageCard.card();
        CardCostCalculator.EffectiveCost erichthoCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), mageDef, mageCard, GameActionType.ACTION, erichtho, t.alice(), null,
                        CardCostCalculator.parsePrintedCost(mageDef, Card.BLOOD_COST),
                        CardCostCalculator.parsePrintedCost(mageDef, Card.POOL_COST),
                        0, 0));
        int baseMageTotal = CardCostCalculator.parsePrintedCost(mageDef, Card.BLOOD_COST)
                + CardCostCalculator.parsePrintedCost(mageDef, Card.POOL_COST);
        assertThat(erichthoCost.bloodCost() + erichthoCost.poolCost()).isEqualTo(Math.max(0, baseMageTotal - 1));

        // Edward Vignes (200403): burn [dom] card from hand to cause directed action targeting Edward to fail
        CardView brunhilde = t.spawnVampire(t.alice(), "200224", 8);
        brunhilde.set(Attributes.MERGED, true);
        t.playAction(t.alice(), "200224:merged_enter_combat", brunhilde, brunhilde,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, edwardVignes));
        t.passActionImpulse(t.alice());
        assertThat(isProvidedUsable(t, edwardVignes, "200403:burn_dom_fail_action", t.bob())).isTrue();
        t.playAction(t.bob(), "200403:burn_dom_fail_action", t.bob(), edwardVignes,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobDomCard));
        assertThat(bobDomCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(t.game().view().currentAction()).isEmpty();
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void ezeFalhuFeoGeminiGengisAdvHenriAndHoratioWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView eze = t.spawnVampire(t.alice(), "200448", 11);
        CardView feo = t.spawnVampire(t.alice(), "200462", 1);
        CardView gemini = t.spawnVampire(t.alice(), "200499", 5);
        CardView gengisAdv = t.spawnVampire(t.alice(), "200503", 3);
        CardView henri = t.spawnVampire(t.alice(), "200589", 7);
        CardView horatio = t.spawnVampire(t.alice(), "200604", 7);
        CardView falhu = t.spawnVampire(t.bob(), "200456", 8);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT_OLDER, 5);
        CardView bobTitled = t.spawnVampire(t.bob(), VAMP_TITLED, 7);
        CardView bobUncontrolled = t.spawnUncontrolled(t.bob(), VAMP_CAM_SMALL, 2);
        CardView ancilla = t.spawnHandCard(t.alice(), CARD_ANCILLA);
        t.game().reconcile();

        // Gengis (ADV) [MERGED] (200503): +1 level of Auspex (aus -> AUS) and Celerity (cel -> CEL)
        gengisAdv.set(Attributes.MERGED, true);
        assertThat(CardRequirements.hasSuperiorDiscipline("aus").test(t.game(), gengisAdv)).isTrue();
        assertThat(CardRequirements.hasSuperiorDiscipline("cel").test(t.game(), gengisAdv)).isTrue();

        // Unlock phase: Feo Ramos (200462) locked by older opponent Sabbat; Gemini (200499) drains prey uncontrolled -> pool
        t.enterUnlockPhase(t.alice());
        int sabbatBefore = bobSabbat.blood();
        t.playAction(t.bob(), "200462:lock_feo", bobSabbat, feo);
        assertThat(feo.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobSabbat.blood()).isEqualTo(sabbatBefore - 1);

        int bobPoolBefore = t.bob().pool();
        assertThat(isProvidedUsable(t, gemini, "200499:unlock_drain_prey_uncontrolled", t.alice())).isTrue();
        t.playAction(t.alice(), "200499:unlock_drain_prey_uncontrolled", t.alice(), gemini,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobUncontrolled));
        assertThat(bobUncontrolled.blood()).isEqualTo(1);
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 1);

        t.enterMinionPhase(t.alice());

        // Eze, The Demon Prince (200448): once/turn mandatory unlock after non-hunt action + +1 vote in referendum
        t.declareBleed(t.alice(), eze);
        t.resolveCurrentActionUnblocked();
        assertThat(eze.optionalBoolean(Attributes.LOCKED, false)).isFalse(); // unlocked once!
        // Second action this turn: Falhu Shibaba (200456) vulnerability — Laibon (Eze) locks Falhu & skips next unlock!
        int ezeBefore = eze.blood();
        t.playAction(t.alice(), "200456:laibon_lock_falhu", eze, falhu,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, falhu));
        t.resolveCurrentActionUnblocked();
        assertThat(eze.blood()).isEqualTo(ezeBefore - 1);
        assertThat(eze.optionalBoolean(Attributes.LOCKED, false)).isTrue(); // already used once/turn unlock!
        assertThat(falhu.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(falhu.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // Gengis (ADV) (200503): blocked by titled vampire -> SKIP_NEXT_UNLOCK set
        t.declareBleed(t.alice(), gengisAdv);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), bobTitled);
        t.passAllActionImpulse();
        assertThat(gengisAdv.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Henri Lavenant (200589): +1 hand size while in combat (7 -> 8, back to 7 after combat)
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);
        CombatView henriCombat = t.startStandaloneCombat(henri, bobSabbat);
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);
        henriCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(t.alice().effectiveHandSize()).isEqualTo(7);

        // Horatio Ballard (200604): untitled Camarilla calls +1 stealth political action to become Prince of Chicago
        // Also verifies Eze's +1 vote (Magaji 2 + 1 = 3 votes)!
        t.playAction(t.alice(), "200604:become_prince_chicago", horatio, horatio);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        ReferendumView ref = t.currentReferendum();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        assertThat(ref.totalVotesForMinion(eze)).isEqualTo(3); // Magaji (2) + Eze special (+1)
        t.castVotes(t.alice(), eze, VoteSide.FOR, 3);
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(horatio.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(horatio.optionalString(Attributes.CITY)).contains("Chicago");
        // No longer usable once titled!
        horatio.set(Attributes.LOCKED, false);
        assertThat(t.usableActions(horatio, horatio))
                .noneMatch(d -> "200604:become_prince_chicago".equals(d.id()));
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
