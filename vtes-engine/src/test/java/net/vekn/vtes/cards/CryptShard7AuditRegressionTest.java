package net.vekn.vtes.cards;

import java.util.List;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardsG;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.combat.StrikeCandidate;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.DisciplineLevel;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.enums.VoteSide;
import net.vekn.vtes.events.Events;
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
 * Regression test suite verifying all systemic, P0, stub, P1, P2, P3, and untested-only fixes
 * from the Crypt Shard 7 ({@code CryptCardsG}) 8-point audit.
 */
class CryptShard7AuditRegressionTest {

    private static final String CARD_GEHENNA_EVENT = "100011";     // Absimiliard's Army (Gehenna Event)
    private static final String CARD_ANCILLA_EMP = "100065";       // Ancilla Empowerment (Political Action)
    private static final String CARD_BLOOD_DOLL = "100199";        // Blood Doll (Master)
    private static final String CARD_BUMS_RUSH = "100266";         // Bum's Rush (Enter Combat Action)
    private static final String CARD_OUTCAST_MAGE = "101337";      // Outcast Mage (Mage Ally, 2 pool)
    private static final String CARD_POWERBASE_MTL = "101439";     // Powerbase: Montreal (Unique Location)
    private static final String CARD_RAVEN_SPY = "101550";         // Raven Spy (Retainer)
    private static final String CARD_SECURE_HAVEN = "101711";      // Secure Haven (Haven Master)
    private static final String CARD_SUMMON_SOUL = "101898";       // Summon Soul ([nec] Action)
    private static final String CARD_UNDUE_INFLUENCE = "102067";   // Undue Influence (Anarch Action)
    private static final String CARD_VENTRUE_HQ = "102109";        // Ventrue Headquarters (Ventrue Master Location)
    private static final String CARD_WAR_GHOUL = "102144";         // War Ghoul (Ally)

    private static final String VAMP_CAM_CAP4 = "200002";          // Aaron Bathurst (Camarilla, cap 4)
    private static final String VAMP_PRINCE_CAM = "200107";        // Anson (Camarilla Prince, cap 8)
    private static final String VAMP_GIOVANNI = "200525";          // Gloria Giovanni (Giovanni, cap 4, NEC)
    private static final String VAMP_LASOMBRA = "200544";          // Guido Lucciano (Sabbat Lasombra, cap 5)
    private static final String VAMP_HUMO = "200613";              // Humo (Nosferatu antitribu, cap 6)
    private static final String VAMP_TREMERE = "200442";           // Tremere vampire
    private static final String VAMP_TREMERE_ANTI = "200507";      // Gerald FitzGerald (Tremere antitribu)
    private static final String VAMP_BISHOP = "200500";            // General Perfidio Díos (Sabbat Bishop)
    private static final String IMBUED_MAMAN = "200907";           // Maman Boumba (Imbued, cap 4)

    private static boolean hasSelfAction(CardView minion, String actionId) {
        return minion.usableGameActions().stream().anyMatch(d -> actionId.equals(d.id()));
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().byId(actionId);
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    @Test
    void p0SelfReachabilityAndRulings() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gabrielle = t.spawnVampire(t.alice(), "200489", 10);
        CardView giovanni = t.spawnVampire(t.alice(), "200521", 6);
        CardView bystander = t.spawnVampire(t.alice(), VAMP_CAM_CAP4, 4);
        CardView gravitnir = t.spawnVampire(t.bob(), "200535", 8);
        CardView bobBystander = t.spawnVampire(t.bob(), VAMP_PRINCE_CAM, 8);
        CardView bobImbued = t.spawnVampire(t.bob(), IMBUED_MAMAN, 2);
        bobImbued.set(Attributes.LIFE, 2);
        CardView ash1 = t.spawnAshHeapCard(t.bob(), CARD_BLOOD_DOLL);
        t.spawnAshHeapCard(t.bob(), CARD_BLOOD_DOLL);
        CardView alicePol = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();

        // 1. 200489 Gabrielle di Righetti: self-reachable, NOT leaked, steals Imbued life -> INCAPACITATED, NRA enforced
        t.enterMinionPhase(t.alice());
        assertThat(hasSelfAction(gabrielle, "200489:steal_blood_life")).isTrue();
        assertThat(hasSelfAction(bystander, "200489:steal_blood_life")).isFalse();
        t.playAction(t.alice(), "200489:steal_blood_life", gabrielle, gabrielle,
                Arg.of(Attributes.TARGET_MINION, bobImbued));
        t.resolveCurrentActionUnblocked();
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);
        gabrielle.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(gabrielle, "200489:steal_blood_life")).isFalse();

        // 2. 200521 Giovanni del Georgio: self-reachable, NOT leaked, NRA enforced even when blocked!
        assertThat(hasSelfAction(giovanni, "200521:ash_hunt")).isTrue();
        assertThat(hasSelfAction(bystander, "200521:ash_hunt")).isFalse();
        t.playAction(t.alice(), "200521:ash_hunt", giovanni, giovanni,
                Arg.of(Attributes.TARGET_CARD, ash1));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bobBystander);
        t.currentAction().set(Attributes.INTERCEPT, 2);
        t.resolveCurrentActionUnblocked();
        if (t.game().view().currentCombat().isPresent()) {
            t.currentCombat().enterEndOfCombat();
            t.finishCombat();
        }
        giovanni.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(giovanni, "200521:ash_hunt")).isFalse();

        // 3. 200535 Gravitnir: self-reachable during POLLING with impulse, NOT leaked, resets CONSECUTIVE_PASSES
        t.playAction(t.alice(), alicePol.card().gameActionIds().getFirst(), bystander, alicePol);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        assertThat(hasSelfAction(gravitnir, "200535:force_abstain")).isFalse(); // Alice holds impulse
        t.passReferendumImpulse(t.alice());
        assertThat(hasSelfAction(gravitnir, "200535:force_abstain")).isTrue();
        assertThat(hasSelfAction(bobBystander, "200535:force_abstain")).isFalse();
        ref.set(Attributes.CONSECUTIVE_PASSES, 1);
        t.playAction(t.bob(), "200535:force_abstain", gravitnir, gravitnir);
        assertThat(ref.isMinionAbstaining(bystander.id())).isTrue();
        assertThat(ref.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        t.resolveReferendum(null, null, VoteSide.FOR, 0);
    }

    @Test
    void stubCardsAndGotsdamWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gabi = t.spawnVampire(t.alice(), "200487", 5);
        CardView gabrielT = t.spawnVampire(t.alice(), "201527", 4);
        CardView gharston = t.spawnVampire(t.alice(), "200511", 4);
        CardView gotsdam = t.spawnVampire(t.alice(), "200530", 9);
        CardView greensleeves = t.spawnVampire(t.alice(), "200536", 7);
        CardView humo = t.spawnVampire(t.alice(), VAMP_HUMO, 6);
        CardView grimgroth = t.spawnVampire(t.alice(), "201522", 10);
        CardView aliceTremere = t.spawnVampire(t.alice(), VAMP_TREMERE, 6);
        CardView gualtiero = t.spawnVampire(t.alice(), "200542", 7);
        CardView aliceGiov = t.spawnVampire(t.alice(), VAMP_GIOVANNI, 4);
        CardView guillaume = t.spawnVampire(t.alice(), "200545", 9);
        CardView guillermo = t.spawnVampire(t.alice(), "200546", 6);
        CardView gustavB = t.spawnVampire(t.alice(), "200550", 10);
        CardView gwenllian = t.spawnVampire(t.alice(), "201642", 9);
        CardView gwyedd = t.spawnVampire(t.alice(), "200556", 10);

        CardView bobGiangaleazzo = t.spawnVampire(t.bob(), "200514", 8);
        CardView bobCap4 = t.spawnVampire(t.bob(), VAMP_CAM_CAP4, 4);
        CardView aliceLasombra = t.spawnVampire(t.alice(), VAMP_LASOMBRA, 5);

        CardView anarchHand = t.spawnHandCard(t.alice(), CARD_UNDUE_INFLUENCE);
        CardView mageCard = t.spawnHandCard(t.alice(), CARD_OUTCAST_MAGE);
        CardView ravenCard = t.spawnHandCard(t.alice(), CARD_RAVEN_SPY);
        CardView havenCard = t.spawnHandCard(t.alice(), CARD_SECURE_HAVEN);
        CardView necActionCard = t.spawnHandCard(t.alice(), CARD_SUMMON_SOUL);
        CardView alicePol = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // 1. 200487 Gabi: round-1 opposing Strike: dodge forbidden; own dodge allowed; round-2 opposing dodge allowed
        CombatView gabiCombat = t.startStandaloneCombat(gabi, bobCap4);
        StrikeCandidate dodge = StrikeCandidate.builder(StrikeKind.DODGE)
                .allowedRanges(CombatRange.CLOSE, CombatRange.LONG)
                .build();
        assertThat(gabiCombat.strikeRestrictionReason(bobCap4.id(), dodge)).isPresent();
        assertThat(gabiCombat.strikeRestrictionReason(gabi.id(), dodge)).isEmpty();
        gabiCombat.set(Attributes.COMBAT_ROUND, 2);
        assertThat(gabiCombat.strikeRestrictionReason(bobCap4.id(), dodge)).isEmpty();
        gabiCombat.enterEndOfCombat();
        t.finishCombat();

        // 2. 201527 Gabriel Tremblay: once/combat discard Anarch card for +1 strength
        CombatView gabCombat = t.startCombatAtStep(gabrielT, bobCap4, CombatStep.BEFORE_RANGE, t.alice());
        int strBefore = gabCombat.effectiveStrength(gabrielT.id());
        gabCombat.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(isProvidedUsable(t, gabrielT, "201527:anarch_strength", t.alice())).isTrue();
        t.playAction(t.alice(), "201527:anarch_strength", t.alice(), gabrielT,
                Arg.of(Attributes.TARGET_CARD, anarchHand));
        assertThat(gabCombat.effectiveStrength(gabrielT.id())).isEqualTo(strBefore + 1);
        assertThat(gabCombat.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        assertThat(isProvidedUsable(t, gabrielT, "201527:anarch_strength", t.alice())).isFalse();
        gabCombat.enterEndOfCombat();
        t.finishCombat();

        // 3. 200530 Gotsdam: 1-blood Strike: combat ends + treats aggravated combat damage as normal
        CombatView gotsCombat = t.startCombatAtStep(gotsdam, bobCap4, CombatStep.CHOOSE_STRIKES, t.alice());
        int gotsBloodBefore = gotsdam.blood();
        assertThat(hasSelfAction(gotsdam, "200530:combat_ends")).isTrue();
        t.playAction(t.alice(), "200530:combat_ends", gotsdam, gotsdam);
        assertThat(gotsdam.blood()).isEqualTo(gotsBloodBefore - 1);
        assertThat(gotsCombat.declaredStrike(gotsdam.id())).isPresent();
        assertThat(gotsCombat.declaredStrike(gotsdam.id()).orElseThrow().kind()).isEqualTo(StrikeKind.COMBAT_ENDS);
        gotsCombat.enterEndOfCombat();
        t.finishCombat();

        CombatView gotsAggCombat = t.startCombatAtStep(gotsdam, bobCap4, CombatStep.DAMAGE_RESOLUTION, t.alice());
        int gotsBeforeAgg = gotsdam.blood();
        gotsAggCombat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(gotsAggCombat.nextDamageSequence())
                .targetMinionId(gotsdam.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobCap4.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(1)
                .build());
        t.passCombatImpulse(t.alice());
        t.passCombatImpulse(t.bob());
        assertThat(gotsdam.region()).isEqualTo(Region.READY);
        assertThat(gotsdam.blood()).isEqualTo(gotsBeforeAgg - 1);
        gotsAggCombat.enterEndOfCombat();
        t.finishCombat();

        // 4. 200511 Gharston Roland: first action allowed; after any action this turn, cannot act
        t.enterMinionPhase(t.alice());
        assertThat(hasSelfAction(gharston, StandardGameActions.BLEED)).isTrue();
        ActionView humoBleed = t.declareBleed(t.alice(), humo);
        // 5. 200536 Greensleeves: burn 1 blood to give controlled ready Humo +1 bleed
        int bleedBeforeGs = humoBleed.bleedAmount();
        humoBleed.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(hasSelfAction(greensleeves, "200536:boost_humo_bleed")).isTrue();
        t.playAction(t.alice(), "200536:boost_humo_bleed", greensleeves, greensleeves);
        assertThat(humoBleed.bleedAmount()).isEqualTo(bleedBeforeGs + 1);
        assertThat(humoBleed.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        t.resolveCurrentActionUnblocked();
        // Now ACTIONS_THIS_MINION_PHASE > 0, so Gharston cannot act!
        assertThat(hasSelfAction(gharston, StandardGameActions.BLEED)).isFalse();
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.BLEED, gharston, gharston))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Gharston Roland");
        assertThat(gharston.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // 6. 200514 Giangaleazzo: Lasombra rush (NRA) + Gehenna discard-phase burn-1-blood unlock
        assertThat(t.game().gameActionDefinitions().byId("200514:lasombra_enter_combat")
                .isUsable(t.game(), bobGiangaleazzo, aliceLasombra)).isTrue();
        assertThat(t.game().gameActionDefinitions().byId("200514:lasombra_enter_combat")
                .isAssignable(t.game(), gabi)).isFalse();
        t.playAction(t.alice(), "200514:lasombra_enter_combat", aliceLasombra, bobGiangaleazzo);
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();
        aliceLasombra.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId("200514:lasombra_enter_combat")
                .isUsable(t.game(), bobGiangaleazzo, aliceLasombra)).isFalse();

        t.spawnInPlayCard(t.alice(), CARD_GEHENNA_EVENT);
        bobGiangaleazzo.set(Attributes.LOCKED, true);
        t.enterDiscardPhase(t.bob());
        assertThat(hasSelfAction(bobGiangaleazzo, "200514:gehenna_discard_unlock")).isTrue();
        t.playAction(t.bob(), "200514:gehenna_discard_unlock", bobGiangaleazzo, bobGiangaleazzo);
        assertThat(bobGiangaleazzo.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        // 7. 201522 Grimgroth: -2 pool for controlled Tremere recruiting Mage ally while ready (0 in torpor)
        CostModifier.CostContext mageCtx = new CostModifier.CostContext(
                t.game(), mageCard.card(), mageCard, GameActionType.ACTION, aliceTremere, t.alice(), null,
                0, 2, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(mageCtx).poolCost()).isZero();
        grimgroth.moveTo(Region.TORPOR);
        assertThat(CardCostCalculator.effectiveCost(mageCtx).poolCost()).isEqualTo(2);

        // 8. 200542 Gualtiero Ghiberti: once/player-turn boost Giovanni [nec] action announcement (+1 stealth)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), necActionCard.card().gameActionIds().getFirst(), aliceGiov, necActionCard);
        assertThat(isProvidedUsable(t, gualtiero, "200542:boost_nec_action", t.alice())).isTrue();
        int stealthBeforeGualt = t.currentAction().stealth();
        t.playAction(t.alice(), "200542:boost_nec_action", t.alice(), gualtiero,
                Arg.of(Attributes.OPTION, "STEALTH"));
        assertThat(t.currentAction().stealth()).isEqualTo(stealthBeforeGualt + 1);
        assertThat(isProvidedUsable(t, gualtiero, "200542:boost_nec_action", t.alice())).isFalse();
        t.resolveCurrentActionUnblocked();

        // 9. 200545 Guillaume Giovanni: +1 hand size per uncontested controlled location ([LSJ 20080107]) + +1 stealth on employ
        int baseHand = t.alice().handSize();
        CardView loc1 = t.spawnInPlayCard(t.alice(), CARD_POWERBASE_MTL);
        t.game().reconcile();
        assertThat(t.alice().handSize()).isEqualTo(baseHand + 1);
        loc1.set(Attributes.CONTESTED, true);
        assertThat(t.alice().handSize()).isEqualTo(baseHand);
        loc1.set(Attributes.CONTESTED, false);
        guillaume.set(Disciplines.ANIMALISM, DisciplineLevel.INFERIOR);
        t.playAction(t.alice(), ravenCard.card().gameActionIds().getFirst(), guillaume, ravenCard);
        assertThat(t.currentAction().stealth()).isEqualTo(2); // 1 base + 1 Guillaume
        t.resolveCurrentActionUnblocked();

        // 10. 200546 Guillermo Arsuaga: -1 pool on Haven even in TORPOR ([LSJ 20011022])
        guillermo.moveTo(Region.TORPOR);
        CostModifier.CostContext havenCtx = new CostModifier.CostContext(
                t.game(), havenCard.card(), havenCard, GameActionType.MASTER, guillermo, t.alice(), null,
                0, 1, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(havenCtx).poolCost()).isZero();

        // 11. 200550 Gustav Breidenstein: lock during POLLING for +5 votes, resets CONSECUTIVE_PASSES
        gabi.set(Attributes.LOCKED, false);
        t.playAction(t.alice(), alicePol.card().gameActionIds().getFirst(), gabi, alicePol);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        int gustavVotesBefore = ref.totalVotesForMinion(gustavB);
        ref.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(isProvidedUsable(t, gustavB, "200550:lock_for_votes", t.alice())).isTrue();
        t.playAction(t.alice(), "200550:lock_for_votes", t.alice(), gustavB);
        assertThat(gustavB.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(ref.totalVotesForMinion(gustavB)).isEqualTo(gustavVotesBefore + 5);
        assertThat(ref.optionalInteger(Attributes.CONSECUTIVE_PASSES, 99)).isZero();
        assertThat(isProvidedUsable(t, gustavB, "200550:lock_for_votes", t.alice())).isFalse();
        t.resolveReferendum(null, null, VoteSide.FOR, 0);

        // 12. 201642 Gwenllian Arwyn: burn 1 blood during BLOCK_ATTEMPT (even in TORPOR on Rescue Self, [LSJ 20011022]) for -1 blocker intercept
        gwenllian.moveTo(Region.TORPOR);
        gwenllian.set(Attributes.LOCKED, false);
        ActionView gwenAct = t.playAction(t.alice(), StandardGameActions.RESCUE_SELF, gwenllian, gwenllian)
                .currentAction();
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bobCap4);
        gwenAct.set(Attributes.INTERCEPT, 1);
        t.passActionImpulse(t.bob());
        int intBeforeGwen = gwenAct.intercept();
        assertThat(hasSelfAction(gwenllian, "201642:reduce_blocker_intercept")).isTrue();
        t.playAction(t.alice(), "201642:reduce_blocker_intercept", gwenllian, gwenllian);
        assertThat(gwenAct.intercept()).isEqualTo(intBeforeGwen - 1);
        t.resolveCurrentActionUnblocked();

        // 13. 200556 Gwyedd: younger vampire who fails to block undirected action locks after resolution (even if failed)
        CardView gwyeddPol = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.game().reconcile();
        ActionView gwyeddAct = t.playAction(t.alice(), gwyeddPol.card().gameActionIds().getFirst(), gwyedd, gwyeddPol)
                .currentAction();
        gwyeddAct.set(Attributes.STEALTH, 2);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.declareBlock(t.bob(), bobCap4);
        t.ceaseBlock(t.bob());
        assertThat(bobCap4.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        gwyeddAct.failFromEffect();
        t.game().handleAllEvents();
        if (t.game().view().currentAction().isPresent()) {
            t.resolveCurrentActionUnblocked();
        }
        assertThat(bobCap4.optionalBoolean(Attributes.LOCKED, false)).isTrue();
    }

    @Test
    void systemicAndP1P2FixesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView gem = t.spawnVampire(t.alice(), "200498", 6);
        CardView gathii = t.spawnVampire(t.alice(), "201672", 5);
        CardView giotto = t.spawnVampire(t.alice(), "200520", 7);
        CardView goratrix = t.spawnVampire(t.alice(), "200528", 10);
        CardView goratrixAdvUnc = t.spawnUncontrolled(t.alice(), "200529", 0);
        CardView gunther = t.spawnVampire(t.alice(), "200548", 7);
        CardView gustavM = t.spawnVampire(t.alice(), "200551", 8);
        CardView aliceBishop = t.spawnVampire(t.alice(), VAMP_BISHOP, 5);
        CardView gwenBrand = t.spawnVampire(t.alice(), "200553", 3);
        CardView gerald = t.spawnVampire(t.alice(), "200507", 7);
        CardView gratiano = t.spawnVampire(t.alice(), "200534", 8);
        CardView guardian = t.spawnVampire(t.alice(), "201641", 4);
        CardView grotesqueUnc = t.spawnUncontrolled(t.alice(), "200541", 3);

        CardView bobAlly = t.spawnAlly(t.bob(), CARD_WAR_GHOUL, 3);
        CardView bobImbued = t.spawnVampire(t.bob(), IMBUED_MAMAN, 2);
        bobImbued.set(Attributes.LIFE, 2);
        CardView ventrueHq = t.spawnHandCard(t.alice(), CARD_VENTRUE_HQ);
        CardView alicePol = t.spawnHandCard(t.alice(), CARD_ANCILLA_EMP);
        t.spawnLibraryCard(t.alice(), CARD_BUMS_RUSH);
        t.game().reconcile();

        // 1. 200541 Grotesque: entering READY with 0 eligible locations immediately removes itself ([LSJ 20091216])
        grotesqueUnc.moveTo(Region.READY);
        assertThat(grotesqueUnc.region()).isEqualTo(Region.REMOVED);

        // 2. 200498 Gem Ghastly: "You and Gem can play cards requiring a Ventrue" -> Ventrue Headquarters Master!
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.game().gameActionDefinitions().byId(ventrueHq.card().gameActionIds().getFirst())
                .isUsable(t.game(), ventrueHq, t.alice())).isTrue();
        t.playAction(t.alice(), ventrueHq.card().gameActionIds().getFirst(), t.alice(), ventrueHq);
        assertThat(ventrueHq.region()).isEqualTo(Region.IN_PLAY);
        assertThat(gem.isInPlay()).isTrue();

        // Now with Ventrue Headquarters (a location) in play, a second Grotesque arms GROTESQUE_BIND_PENDING!
        CardView grotesque2 = t.spawnUncontrolled(t.alice(), "200541", 3);
        grotesque2.moveTo(Region.READY);
        assertThat(grotesque2.region()).isEqualTo(Region.READY);
        assertThat(grotesque2.optionalBoolean(Attributes.GROTESQUE_BIND_PENDING, false)).isTrue();
        grotesque2.set(Attributes.GROTESQUE_BIND_PENDING, (String) null);

        // 3. 201672 Gathii: usable in AS_THE_ACTION_IS_ANNOUNCED without gaining stealth ([ANK 20231031])
        t.enterMinionPhase(t.alice());
        ActionView gathiiBleed = t.declareBleed(t.alice(), gathii);
        t.spawnLibraryCard(t.alice(), CARD_BUMS_RUSH);
        t.game().reconcile();
        assertThat(gathiiBleed.state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(isProvidedUsable(t, gathii, "201672:reveal_top", t.alice())).isTrue();
        t.playAction(t.alice(), "201672:reveal_top", t.alice(), gathii);
        assertThat(gathiiBleed.stealth()).isZero();
        t.resolveCurrentActionUnblocked();

        // 4. 201641 The Guardian: rejected directed action leaves Guardian UNLOCKED (pre-mutation validation!)
        int actionsBeforeGuard = t.game().view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0);
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.BLEED, guardian, guardian))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Guardian");
        assertThat(guardian.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().optionalInteger(Attributes.ACTIONS_THIS_MINION_PHASE, 0))
                .isEqualTo(actionsBeforeGuard);

        // 5. 200520 Giotto Verducci: ally blocks for 0 blood cost (not barred!)
        ActionView giottoBleed = t.declareBleed(t.alice(), giotto);
        assertThat(ActionModifier.blockAttemptBloodCost(t.game(), giottoBleed, giotto, bobAlly)).isZero();
        t.resolveCurrentActionUnblocked();

        // 6. 200528 Goratrix: ranged strike steals 2 life from Imbued -> INCAPACITATED ([ANK 20190701])
        CombatView gorCombat = t.startCombatAtStep(goratrix, bobImbued, CombatStep.CHOOSE_STRIKES, t.alice());
        var gorEff = gorCombat.attachedEffects().stream()
                .filter(e -> "200528:combat".equals(e.definitionId()))
                .findFirst().orElseThrow();
        gorCombat.chooseStrike(t.alice().id(), StrikeKind.SPECIAL, null, gorEff.id(), "200528:combat", false, false);
        gorCombat.chooseStrike(t.bob().id(), StrikeKind.HAND_STRIKE, null, null, null, false, false);
        t.game().handleAllEvents();
        assertThat(bobImbued.region()).isEqualTo(Region.INCAPACITATED);
        gorCombat.enterEndOfCombat();
        t.finishCombat();

        // 7. 200529 Goratrix (ADV): merging Anarch base Goratrix changes sect to CAMARILLA ([ANK 20180524])
        goratrix.set(Attributes.SECT, Sect.ANARCH);
        StandardMinionLifecycleActions.performVampireMerge(t.game(), goratrix, goratrixAdvUnc);
        assertThat(goratrix.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);

        // 8. 200548 Gunther: discard-phase unlock works in TORPOR ([LSJ 20011022])
        gunther.moveTo(Region.TORPOR);
        gunther.set(Attributes.LOCKED, true);
        t.enterDiscardPhase(t.alice());
        assertThat(hasSelfAction(gunther, "200548:discard_unlock")).isTrue();
        t.playAction(t.alice(), "200548:discard_unlock", gunther, gunther);
        assertThat(gunther.optionalBoolean(Attributes.LOCKED, true)).isFalse();

        // 9. 200551 Gustav Mallenhous: can target own controller's Bishop + NRA enforced
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200551:remove_title", gustavM, gustavM,
                Arg.of(Attributes.TARGET_MINION, aliceBishop));
        t.resolveCurrentActionUnblocked();
        assertThat(aliceBishop.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        gustavM.set(Attributes.LOCKED, false);
        assertThat(hasSelfAction(gustavM, "200551:remove_title")).isFalse();

        // 10. 200553 Gwen Brand: 4+ founder counters do NOT apply in TORPOR
        gwenBrand.set(CryptCardsG.GWEN_FOUNDER_COUNTERS, 4);
        assertThat(gwenBrand.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        gwenBrand.moveTo(Region.TORPOR);
        assertThat(gwenBrand.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(1);

        // 11. 200534 Gratiano: retains +1 ballot under CONTESTED_TITLE ([LSJ 20040519]) & cannot split ballots ([LSJ 20051113-2])
        t.playAction(t.alice(), alicePol.card().gameActionIds().getFirst(), gratiano, alicePol);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        ReferendumView ref = t.currentReferendum();
        gratiano.set(Attributes.CONTESTED_TITLE, true);
        assertThat(ref.totalBallotsForMinion(gratiano)).isEqualTo(1);
        gratiano.set(Attributes.CONTESTED_TITLE, false);
        assertThat(ref.totalBallotsForMinion(gratiano)).isEqualTo(2);
        t.game().queue().push(Events.castBallot(t.alice().id(), gratiano.id(), VoteSide.FOR));
        t.game().handleAllEvents();
        assertThatThrownBy(() -> ref.castBallot(t.alice().id(), gratiano.id(), VoteSide.AGAINST))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("same side");
        t.resolveReferendum(null, null, VoteSide.FOR, 0);

        // 12. 200507 Gerald FitzGerald: runtime Card.BLACK_HAND recognized by CardRequirements.isBlackHand()
        CardView sabbatYoung = t.spawnVampire(t.alice(), VAMP_LASOMBRA, 5);
        t.enterUnlockPhase(t.alice());
        t.playAction(t.alice(), "200507:make_black_hand", t.alice(), gerald,
                Arg.of(Attributes.TARGET_MINION, sabbatYoung));
        assertThat(CardRequirements.isBlackHand().test(t.game(), sabbatYoung)).isTrue();
        assertThat(t.game().cards().byId(VAMP_TREMERE_ANTI).name()).contains("Gerald");
    }

    @Test
    void untestedOnlyShard7CardsVerified() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        List<String> untestedIds = List.of(
                "200488", "200494", "200496", "201718", "201548",
                "200506", "200509", "200513", "200515",
                "200523", "200524", "201753", "200525", "201755", "200537", "201589", "200538",
                "200543", "201515", "200544", "200547", "200552", "200554", "200555");
        for (String id : untestedIds) {
            CardView v = t.spawnVampire(t.alice(), id, 1);
            assertThat(v.card().id()).isEqualTo(id);
            assertThat(v.integerValue(Attributes.CAPACITY, 0).value()).isGreaterThan(0);
        }
        CardView gabrielCam = t.spawnVampire(t.bob(), "200488", 5);
        CardView gatjil = t.spawnVampire(t.bob(), "200496", 5);
        CardView gwendolyn = t.spawnVampire(t.bob(), "200554", 11);
        CardView greger = t.spawnVampire(t.bob(), "200538", 7);
        t.game().reconcile();

        assertThat(CardRequirements.isBlackHand().test(t.game(), gabrielCam)).isTrue();
        assertThat(CardRequirements.isBlackHand().test(t.game(), gatjil)).isTrue();
        assertThat(gwendolyn.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);
        assertThat(gwendolyn.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.INNER_CIRCLE);
        assertThat(greger.enumValue(Attributes.TITLE, Title.class, null).value()).isEqualTo(Title.PRINCE);
        assertThat(greger.value(Attributes.CITY).value()).isEqualTo("Stockholm");
    }
}
