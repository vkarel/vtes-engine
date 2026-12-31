package net.vekn.vtes.cards;

import net.vekn.vtes.cards.CardTestHarness.Arg;
import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.DrawContext;
import net.vekn.vtes.effects.TimedMinionRestrictions;
import net.vekn.vtes.effects.combat.PressGrant;
import net.vekn.vtes.effects.definitions.GameActionDefinition;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Regression test suite verifying all systemic, P0, P1, P2, stub, and coverage fixes from
 * the Crypt Shard 1 ({@code CryptCardsAaToAl}) 8-point audit.
 */
class CryptShard1AuditRegressionTest {

    private static final String CARD_MAGNUM = "100001";             // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_PROTRACTED_INV = "101502";     // Protracted Investment (Master, Investment)
    private static final String CARD_ANKARA_CITADEL = "100071";     // The Ankara Citadel, Turkey (Tremere Equipment)
    private static final String CARD_BLOOD_SIEGE = "100210";        // Blood Siege (targets actual Prince)
    private static final String CARD_PAPILLON = "101350";           // Papillon (requires Baron/Prince/Archbishop)
    private static final String CARD_SECOND_TRADITION = "101706";   // Second Tradition: Domain (Prince Reaction)
    private static final String CARD_ABACTOR = "100004";            // Abactor (disciplineless ActionKind.HUNT)
    private static final String CARD_RENEGADE_GAROU = "101602";     // Renegade Garou (Werewolf ally)
    private static final String CARD_COAGULATED_ENTITY = "100369";  // Coagulated Entity ([san] 1 blood)
    private static final String CARD_KRC = "101053";                // Kine Resources Contested (Political Action)
    private static final String CARD_FREAK_DRIVE = "100788";        // Freak Drive ([for] 1 blood post-action)
    private static final String CARD_MIRROR_WALK = "101223";        // Mirror Walk ([tha])
    private static final String CARD_BLOOD_DOLL = "100199";         // Blood Doll (Master)
    private static final String CARD_GEHENNA_DRAGONBOUND = "100581"; // Dragonbound (Gehenna Event)
    private static final String CARD_BUMS_RUSH = "100266";          // Bum's Rush (Enter combat)
    private static final String CARD_BLOOD_FURY = "100201";         // Blood Fury (Combat, 1 blood)

    private static final String VAMP_VANILLA_CAP2 = "200003";       // Aaron Duggan (cap 2)
    private static final String VAMP_VANILLA_CAP4 = "200002";       // Aaron Bathurst (cap 4)
    private static final String VAMP_TOREADOR = "200016";           // Adrianne (Toreador, cap 6)
    private static final String VAMP_ANARCH = "200039";             // Alabástrom (Anarch, cap 7)

    private static boolean isProvidedUsable(CardTestHarness t, CardView provider, String actionId, PlayerView subject) {
        GameActionDefinition def = t.game().gameActionDefinitions().byId(actionId);
        return def.isAssignable(t.game(), subject) && def.isUsable(t.game(), provider, subject);
    }

    @Test
    void roundIncrementsOnNextTurnAndAislingG6UnlocksAgainOnNextTurn() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aisling = t.spawnVampire(t.alice(), "201788", 7);
        CardView tha1 = t.spawnHandCard(t.alice(), CARD_MIRROR_WALK);
        CardView tha2 = t.spawnHandCard(t.alice(), CARD_MIRROR_WALK);
        CardView tha3 = t.spawnHandCard(t.alice(), CARD_MIRROR_WALK);

        int round1 = t.game().view().optionalInteger(Attributes.ROUND, 1);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), aisling);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(isProvidedUsable(t, aisling, "201788:unlock", t.alice())).isTrue();

        t.playAction(t.alice(), "201788:unlock", t.alice(), aisling, Arg.of(Attributes.TARGET_CARD, tha1));
        assertThat(aisling.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(tha1.region()).isEqualTo(Region.ASH_HEAP);
        // Already unlocked + already used this turn -> not usable again
        assertThat(isProvidedUsable(t, aisling, "201788:unlock", t.alice())).isFalse();
        t.passActionImpulse(t.alice());

        // Advance through Bob's turn back to Alice's turn -> ROUND must increment and Aisling can unlock again
        t.game().view().nextTurn();
        assertThat(t.game().view().optionalInteger(Attributes.ROUND, 1)).isEqualTo(round1 + 1);
        t.game().view().nextTurn();
        assertThat(t.game().view().optionalInteger(Attributes.ROUND, 1)).isEqualTo(round1 + 2);

        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), aisling);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(isProvidedUsable(t, aisling, "201788:unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "201788:unlock", t.alice(), aisling, Arg.of(Attributes.TARGET_CARD, tha2));
        assertThat(aisling.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(tha3.region()).isEqualTo(Region.HAND);
    }

    @Test
    void abdelsobekAndAlexisSorokinAssignedOnlyToSelfAndAlexisStealsOnlyFromOpponent() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView abdel = t.spawnVampire(t.alice(), "200005", 5);
        CardView alexis = t.spawnVampire(t.alice(), "200050", 8);
        CardView otherAlice = t.spawnVampire(t.alice(), VAMP_VANILLA_CAP4, 4);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_VANILLA_CAP2, 2);

        otherAlice.set(Attributes.LOCKED, true);
        CardView ownEq = t.attachInPlayCard(t.alice(), otherAlice, CARD_MAGNUM);
        CardView oppTorporEq = t.attachInPlayCard(t.bob(), bobTorpor, CARD_MAGNUM);
        t.game().reconcile();

        // Abdelsobek gets his own unlock action; other vampires do NOT
        assertThat(abdel.gameActions().stream().map(GameActionDefinition::id))
                .contains("200005:unlock_vampire_or_mummy");
        assertThat(otherAlice.gameActions().stream().map(GameActionDefinition::id))
                .doesNotContain("200005:unlock_vampire_or_mummy");
        assertThat(bobTorpor.gameActions().stream().map(GameActionDefinition::id))
                .doesNotContain("200005:unlock_vampire_or_mummy");

        // Alexis gets her own dodge & steal actions; other vampires do NOT
        assertThat(alexis.gameActions().stream().map(GameActionDefinition::id))
                .contains("200050:dodge", "200050:steal_equipment");
        assertThat(otherAlice.gameActions().stream().map(GameActionDefinition::id))
                .doesNotContain("200050:dodge", "200050:steal_equipment");

        // Abdelsobek unlocks controlled locked vampire
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200005:unlock_vampire_or_mummy", abdel, abdel,
                Arg.of(Attributes.TARGET_MINION, otherAlice));
        t.resolveCurrentActionUnblocked();
        assertThat(otherAlice.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Alexis steals from opponent's torpor vampire (cannot steal own equipment)
        t.playAction(t.alice(), "200050:steal_equipment", alexis, alexis,
                Arg.of(Attributes.TARGET_MINION, bobTorpor),
                Arg.of(Attributes.TARGET_CARD, oppTorporEq));
        t.resolveCurrentActionUnblocked();
        assertThat(oppTorporEq.attachedToId()).contains(alexis.id());
        assertThat(oppTorporEq.controllerId()).isEqualTo(t.alice().id());
        assertThat(ownEq.attachedToId()).contains(otherAlice.id());
        // With no opponent equipment remaining, Alexis's steal is no longer usable (cannot target own equipment)
        alexis.set(Attributes.LOCKED, false);
        GameActionDefinition stealDef = t.game().gameActionDefinitions().byId("200050:steal_equipment");
        assertThat(stealDef.isUsable(t.game(), alexis, alexis)).isFalse();
    }

    @Test
    void abrahamMellonPlaysTremereCardAndAddisonPayneIsNotActualPrince() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView abraham = t.spawnVampire(t.alice(), "201634", 8);
        CardView addison = t.spawnVampire(t.alice(), "201787", 8);
        CardView adonai = t.spawnVampire(t.bob(), "200014", 7);

        CardView ankara = t.spawnHandCard(t.alice(), CARD_ANKARA_CITADEL);
        CardView papillon = t.spawnHandCard(t.alice(), CARD_PAPILLON);
        CardView secondTrad = t.spawnHandCard(t.alice(), CARD_SECOND_TRADITION);
        t.game().reconcile();

        // Abraham Mellon can play Tremere-requiring equipment from hand
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActions(ankara, abraham)).isNotEmpty();

        // When contested, Abraham Mellon cannot play Tremere-requiring equipment
        abraham.set(Attributes.CONTESTED, true);
        assertThat(t.usableActions(ankara, abraham)).isEmpty();
        abraham.set(Attributes.CONTESTED, false);

        // Abraham Mellon is NOT treated as Tremere for in-play effects (Adonai +1 strength vs Tremere)
        assertThat(CardRequirements.hasClan(Clan.TREMERE).test(t.game(), abraham)).isFalse();
        CombatView combat = t.startStandaloneCombat(adonai, abraham);
        assertThat(adonai.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(1);
        combat.enterEndOfCombat();
        t.finishCombat();

        // Addison Payne does NOT satisfy Papillon (Master requiring actual Baron/Prince/Archbishop)
        t.enterMasterPhase(t.alice(), 1);
        assertThat(t.usableActions(papillon, t.alice())).isEmpty();
        assertThat(CardRequirements.hasActualTitle(Title.PRINCE).test(t.game(), addison)).isFalse();
        assertThat(CardRequirements.hasActualTitle(Title.PRIMOGEN).test(t.game(), addison)).isTrue();
        // Still assignable to Prince-requiring minion cards (Second Tradition)
        GameActionDefinition secTradDef = secondTrad.card().gameActions(t.game()).findFirst().orElseThrow();
        assertThat(secTradDef.isAssignable(t.game(), addison)).isTrue();
    }

    @Test
    void aliciaCortezAlineGadekeAndAaradhyaOpenPostActionNaturally() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliciaC = t.spawnVampire(t.alice(), "201575", 8);
        CardView aline = t.spawnTorporVampire(t.alice(), "201576", 4);
        CardView anarch = t.spawnVampire(t.alice(), VAMP_ANARCH, 7);
        CardView aaradhya = t.spawnVampire(t.alice(), "201733", 10);
        CardView bobYoung = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP2, 2);

        CardView polHand = t.spawnHandCard(t.alice(), CARD_KRC);
        CardView aaradhyaPol = t.spawnHandCard(t.alice(), CARD_KRC);
        aline.set(Attributes.LOCKED, true);
        t.game().reconcile();

        // Alicia Cortez: real successful directed action automatically opens POST_ACTION without manual hack
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), aliciaC);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(isProvidedUsable(t, aliciaC, "201575:post_action_lock", t.alice())).isTrue();
        t.playAction(t.alice(), "201575:post_action_lock", t.alice(), aliciaC,
                Arg.of(Attributes.SOURCE_CARD, polHand),
                Arg.of(Attributes.TARGET_MINION, bobYoung));
        assertThat(bobYoung.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.passActionImpulse(t.alice());

        // Aline Gädeke: usable even in torpor [LSJ 20011022] after controlled Anarch's action
        t.declareBleed(t.alice(), anarch);
        t.advanceActionTo(ActionState.POST_ACTION);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(isProvidedUsable(t, aline, "201576:unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "201576:unlock", t.alice(), aline);
        assertThat(aline.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(aline.blood()).isEqualTo(3);
        t.passActionImpulse(t.alice());

        // Aaradhya: unlocks in POST_ACTION after successful political action even if referendum fails
        t.playFirstUsableAction(t.alice(), aaradhya, aaradhyaPol);
        t.resolveCurrentActionUnblocked();
        // Fail referendum by voting AGAINST with Aaradhya
        t.resolveReferendum(t.alice(), aaradhya, VoteSide.AGAINST, 3);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.POST_ACTION);
        assertThat(isProvidedUsable(t, aaradhya, "201733:unlock", t.alice())).isTrue();
        t.playAction(t.alice(), "201733:unlock", t.alice(), aaradhya);
        assertThat(aaradhya.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.passActionImpulse(t.alice());
    }

    @Test
    void implementedStubsAgiAgnieszkaAbderrahimAiyanaAndAabbtKindredWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView agi = t.spawnVampire(t.alice(), "200021", 6);
        CardView agnieszka = t.spawnVampire(t.alice(), "201736", 10);
        CardView abderrahim = t.spawnTorporVampire(t.alice(), "201734", 9);
        CardView youngAlice = t.spawnVampire(t.alice(), VAMP_VANILLA_CAP4, 4);
        CardView aiyana = t.spawnVampire(t.alice(), "200032", 3);
        CardView aabbt = t.spawnVampire(t.alice(), "200001", 4);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        CardView bobWerewolf = t.spawnAlly(t.bob(), CARD_RENEGADE_GAROU, 5);

        // Ági (200021): [san] card costs 1 fewer blood
        Card coagulated = t.cards().byId(CARD_COAGULATED_ENTITY);
        CardCostCalculator.EffectiveCost agiCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), coagulated, null, GameActionType.ACTION, agi, t.alice(), null, 1, 0, 0, 0));
        assertThat(agiCost.bloodCost()).isZero();
        CardCostCalculator.EffectiveCost otherCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), coagulated, null, GameActionType.ACTION, youngAlice, t.alice(), null, 1, 0, 0, 0));
        assertThat(otherCost.bloodCost()).isEqualTo(1);

        // Agnieszka (201736): burn 1 blood to strike: combat ends
        CombatView agCombat = t.startStandaloneCombat(agnieszka, bobVamp);
        agCombat.set(Attributes.COMBAT_STEP, CombatStep.CHOOSE_STRIKES);
        agCombat.set(Attributes.IMPULSE_PLAYER, t.alice().id());
        int agBloodBefore = agnieszka.blood();
        t.playAction(t.alice(), "201736:strike_combat_ends", agnieszka, agnieszka);
        assertThat(agnieszka.blood()).isEqualTo(agBloodBefore - 1);
        agCombat.enterEndOfCombat();
        t.finishCombat();

        // Abderrahim (201734): burn 1 blood (even in torpor [LSJ 20011022]) for +1 stealth to younger vampire
        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), youngAlice);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobVamp).passActionImpulse(t.bob());
        assertThat(isProvidedUsable(t, abderrahim, "201734:stealth", t.alice())).isTrue();
        t.playAction(t.alice(), "201734:stealth", t.alice(), abderrahim);
        assertThat(bleed.stealth()).isEqualTo(1);
        assertThat(abderrahim.blood()).isEqualTo(8);
        t.resolveCurrentActionUnblocked();

        // Aiyana (200032): gets press + burn-1-blood prevent-all vs Werewolf, NOT vs regular vampire
        CombatView vsWolf = t.startStandaloneCombat(aiyana, bobWerewolf);
        assertThat(vsWolf.attachedEffects().stream().anyMatch(e -> "200032:vs_werewolf".equals(e.definition().id())))
                .isTrue();
        vsWolf.enterEndOfCombat();
        t.finishCombat();

        CombatView vsVamp = t.startStandaloneCombat(aiyana, bobVamp);
        assertThat(vsVamp.attachedEffects().stream().anyMatch(e -> "200032:vs_werewolf".equals(e.definition().id())))
                .isFalse();
        vsVamp.enterEndOfCombat();
        t.finishCombat();

        // Aabbt Kindred (200001): prevents 1 damage each combat
        CombatView aabbtCombat = t.startStandaloneCombat(aabbt, bobVamp);
        assertThat(aabbtCombat.attachedEffects().stream().anyMatch(e -> "200001:combat".equals(e.definition().id())))
                .isTrue();
        aabbtCombat.enterEndOfCombat();
        t.finishCombat();
    }

    @Test
    void aabbtKindredCannotPerformDirectedActionsUnlessNefertitiIsReady() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aabbt = t.spawnVampire(t.alice(), "200001", 3);
        CardView aliceTorpor = t.spawnTorporVampire(t.alice(), VAMP_VANILLA_CAP4, 0);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_VANILLA_CAP4, 2);
        CardView nefertitiTorpor = t.spawnTorporVampire(t.bob(), "201042", 4);
        t.enterMinionPhase(t.alice());

        // Without ready Nefertiti (even with Nefertiti in torpor): bleed is prohibited and hidden from usability
        assertThat(t.usableActionIds(aabbt)).doesNotContain(StandardGameActions.BLEED);
        assertThat(ActionModifier.actionDefinitionProhibitionReason(t.game(), aabbt, StandardGameActions.BLEED))
                .isPresent();
        // Undirected hunt is still allowed
        assertThat(t.usableActionIds(aabbt)).contains(StandardGameActions.HUNT);
        // Dynamically-directed rescue of opponent's torpor vampire is rejected on announcement
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.RESCUE, aabbt, aabbt,
                Arg.of(Attributes.TARGET_MINION, bobTorpor)))
                .hasMessageContaining("Nefertiti");
        // Undirected rescue of own torpor vampire is allowed
        t.playAction(t.alice(), StandardGameActions.RESCUE, aabbt, aabbt,
                Arg.of(Attributes.TARGET_MINION, aliceTorpor));
        t.resolveCurrentActionUnblocked();
        assertThat(aliceTorpor.region()).isEqualTo(Region.READY);

        // Moving base Nefertiti (201042) to ready (even under Bob's control) unlocks directed actions
        aabbt.set(Attributes.LOCKED, false);
        nefertitiTorpor.moveTo(Region.READY);
        nefertitiTorpor.set(Attributes.LOCKED, false);
        t.game().reconcile();
        assertThat(t.usableActionIds(aabbt)).contains(StandardGameActions.BLEED);
        int bobPoolBefore = t.bob().pool();
        t.declareBleed(t.alice(), aabbt);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 1);

        // Contested Nefertiti does NOT count as ready
        aabbt.set(Attributes.LOCKED, false);
        nefertitiTorpor.set(Attributes.CONTESTED, true);
        t.game().reconcile();
        assertThat(t.usableActionIds(aabbt)).doesNotContain(StandardGameActions.BLEED);

        // Ready Nefertiti (ADV) (201520) also unlocks directed actions
        nefertitiTorpor.moveTo(Region.ASH_HEAP);
        nefertitiTorpor.set(Attributes.CONTESTED, false);
        t.spawnVampire(t.alice(), "201520", 10);
        t.game().reconcile();
        assertThat(t.usableActionIds(aabbt)).contains(StandardGameActions.BLEED);
    }

    @Test
    void alanSovereignAdvEquipsWithZeroPoolUsingInvestmentCounters() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView alanAdv = t.spawnVampire(t.alice(), "200041", 6);
        CardView inv = t.spawnInPlayCard(t.alice(), CARD_PROTRACTED_INV);
        inv.set(Attributes.BLOOD, 3);
        CardView magnum = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        t.alice().set(Attributes.POOL, 1);
        t.game().reconcile();

        // With 1 pool (< 2 pool cost) and 3 investment counters, Magnum (2 pool) is usable thanks to Alan ADV AlternateCostSource
        t.enterMinionPhase(t.alice());
        assertThat(t.usableActions(magnum, alanAdv)).isNotEmpty();
        t.playFirstUsableAction(t.alice(), alanAdv, magnum);
        t.passActionImpulseTo(t.bob());
        t.declineBlocks(t.bob());
        t.passActionImpulse(t.alice());
        t.passActionImpulse(t.bob());
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);

        // Pay both pool costs from investment counters via PAY_COST -> Alice keeps her 1 pool!
        t.chooseAction(t.alice(), "200041:equip_from_investment", t.alice(), alanAdv);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, inv);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.PAY_COST);
        t.chooseAction(t.alice(), "200041:equip_from_investment", t.alice(), alanAdv);
        t.provideArg(t.alice(), Attributes.TARGET_CARD, inv);
        assertThat(inv.blood()).isEqualTo(1);
        assertThat(t.alice().pool()).isEqualTo(1);
        assertThat(magnum.region()).isEqualTo(Region.IN_PLAY);
    }

    @Test
    void abrahamDuSableInterceptDoesNotLeakAndInnateInterceptIgnoresReactionRestriction() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView aliceBleeder = t.spawnVampire(t.alice(), VAMP_VANILLA_CAP4, 4);
        CardView abraham = t.spawnVampire(t.bob(), "201623", 8);
        CardView secondBlocker = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP2, 2);
        CardView aisha = t.spawnVampire(t.bob(), "200029", 5);
        CardView bobTha = t.spawnHandCard(t.bob(), CARD_MIRROR_WALK);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());
        ActionView bleed = t.declareBleed(t.alice(), aliceBleeder);
        bleed.set(Attributes.STEALTH, 2);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), abraham);
        t.passActionImpulseTo(t.bob());
        t.playAction(t.bob(), "201623:discard_tha", t.bob(), abraham, Arg.of(Attributes.TARGET_CARD, bobTha));
        assertThat(bleed.intercept()).isEqualTo(1);
        assertThat(bleed.optionalInteger(Attributes.CONSECUTIVE_PASSES, 0)).isZero();

        // Abraham ceases block -> intercept must NOT leak to secondBlocker
        t.ceaseBlock(t.bob());
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), secondBlocker);
        assertThat(bleed.intercept()).isZero();
        t.passActionImpulseTo(t.bob());
        t.ceaseBlock(t.bob());

        // Aisha's innate burnBloodForIntercept is NOT blocked by CANNOT_PLAY_REACTION_CARDS
        TimedMinionRestrictions.apply(aisha, MinionRestriction.CANNOT_PLAY_REACTION_CARDS,
                net.vekn.vtes.enums.EffectDuration.END_OF_ACTION, t.alice().id(), "test");
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), aisha);
        t.passActionImpulseTo(t.bob());
        GameActionDefinition aishaBurn = t.game().gameActionDefinitions().byId("200029:burn_intercept");
        assertThat(aishaBurn.isUsable(t.game(), aisha, aisha)).isTrue();
    }

    @Test
    void agaitasRestoresOwnerOnDiscardAndSkipsDelayedReplacementAndAelswithFiresBeforeBlockWindow() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView agaitas = t.spawnVampire(t.alice(), "200019", 6);
        CardView preyLibCard = t.spawnLibraryCard(t.bob(), CARD_BLOOD_DOLL);
        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.bob(), CARD_BLOOD_DOLL);
        }
        CardView aliceMaster = t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        t.game().reconcile();

        // Agaitas draws prey's card via card-play replacement; when discarded, it returns to prey's (owner's) ash heap
        t.enterMasterPhase(t.alice(), 1);
        t.playAction(t.alice(), "200019:arm_prey_library_draw", t.alice(), agaitas);
        t.playMaster(t.alice(), aliceMaster, Arg.of(Attributes.TARGET_MINION, agaitas));
        assertThat(preyLibCard.region()).isEqualTo(Region.HAND);
        assertThat(preyLibCard.controllerId()).isEqualTo(t.alice().id());
        t.alice().discardCard(preyLibCard);
        assertThat(preyLibCard.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(preyLibCard.controllerId()).isEqualTo(t.bob().id());
        assertThat(preyLibCard.optionalBoolean(CryptCardHelpers.AGAITAS_FACE_UP, false)).isFalse();

        // Delayed replacement draw is NOT intercepted by Agaitas [LSJ 20020718]
        t.spawnLibraryCard(t.bob(), CARD_BLOOD_DOLL);
        t.playAction(t.alice(), "200019:arm_prey_library_draw", t.alice(), agaitas);
        t.alice().setActiveDrawContext(DrawContext.cardPlayReplacement(null, CARD_BUMS_RUSH, agaitas.id()).asDelayed());
        assertThat(isProvidedUsable(t, agaitas, "200019:draw_from_prey_library", t.alice())).isFalse();
        t.alice().consumeActiveDrawContext();

        // Aelswith (201735): burns 1 pool before combat; if blocker controller is ousted, combat does NOT start
        CardView aelswith = t.spawnVampire(t.alice(), "201735", 7);
        CardView bobBlocker = t.spawnVampire(t.bob(), VAMP_VANILLA_CAP4, 4);
        t.bob().set(Attributes.POOL, 1);
        t.enterMinionPhase(t.alice());
        t.declareBleed(t.alice(), aelswith);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobBlocker);
        t.passAllActionImpulse();
        assertThat(t.bob().isOusted()).isTrue();
        assertThat(t.game().view().currentCombat()).isEmpty();
    }

    @Test
    void p1AndP2LogicFixesAcrossShard1() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView adana = t.spawnVampire(t.alice(), "200011", 11);
        CardView adrino = t.spawnVampire(t.alice(), "201664", 6);
        CardView adisa = t.spawnVampire(t.alice(), "201636", 3);
        CardView aliceOwnYoung = t.spawnVampire(t.alice(), VAMP_VANILLA_CAP2, 2);
        CardView alAshradBase = t.spawnVampire(t.alice(), "200035", 9);
        CardView alAshradAdv = t.spawnUncontrolled(t.alice(), "200036", 9);
        CardView alMuntaquim = t.spawnVampire(t.alice(), "200037", 8);
        CardView caitiff1 = t.spawnVampire(t.alice(), "200048", 1);
        CardView caitiff2 = t.spawnVampire(t.alice(), "200048", 1);
        CardView alexandra = t.spawnTorporVampire(t.alice(), "200049", 11);
        CardView aliciaB = t.spawnVampire(t.alice(), "200054", 9);
        CardView alonzo = t.spawnVampire(t.alice(), "200061", 5);
        CardView bobToreador = t.spawnVampire(t.bob(), VAMP_TOREADOR, 6);
        CardView bobGe1 = t.spawnHandCard(t.bob(), CARD_GEHENNA_DRAGONBOUND);
        CardView bobGe2 = t.spawnHandCard(t.bob(), CARD_GEHENNA_DRAGONBOUND);
        CardView abactor = t.spawnHandCard(t.alice(), CARD_ABACTOR);
        t.game().reconcile();

        // Adana (200011): discounts variable-blood combat cards, NOT in-play permanent combat abilities
        Card bloodFury = t.cards().byId(CARD_BLOOD_FURY);
        CardCostCalculator.EffectiveCost varCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), bloodFury, null, GameActionType.COMBAT, adana, t.alice(), null, 0, 0, 2, 0));
        assertThat(varCost.bloodCost()).isEqualTo(1);
        CardCostCalculator.EffectiveCost inPlayCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), bloodFury, adana, GameActionType.COMBAT, adana, t.alice(), null, 1, 0, 0, 0));
        assertThat(inPlayCost.bloodCost()).isEqualTo(1);

        // Adrino (201664): press grant is mandatory
        PressGrant adrinoPress = t.cards().byId("201664").definedCombatEffectDefinitions().getFirst()
                .pressGrants().getFirst();
        assertThat(adrinoPress.isMandatory()).isTrue();
        assertThat(adrino.id()).isNotNull();

        // Adisa (201636): cannot rush own controller's younger vampire; hunt action card sets SKIP_NEXT_UNLOCK
        t.enterMinionPhase(t.alice());
        GameActionDefinition adisaRushDef = t.game().gameActionDefinitions().byId("201636:enter_combat");
        assertThat(adisaRushDef.isUsable(t.game(), adisa, adisa)).isFalse();
        assertThat(aliceOwnYoung.id()).isNotNull();
        t.playFirstUsableAction(t.alice(), adisa, abactor);
        t.resolveCurrentActionUnblocked();
        // Abactor starts a Blood Hunt referendum -> resolve it (against) so the hunt action finishes
        if (t.game().view().currentReferendum().isPresent()) {
            t.resolveReferendum(t.alice(), adana, VoteSide.AGAINST, 4);
        }
        assertThat(adisa.optionalBoolean(Attributes.SKIP_NEXT_UNLOCK, false)).isTrue();

        // Al-Ashrad (200035 + 200036): real merge -> in-play vampire gets bleed == 3 & actual Title.INNER_CIRCLE
        StandardGameActions.performVampireMerge(t.game(), alAshradBase, alAshradAdv);
        t.game().reconcile();
        assertThat(alAshradBase.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.INNER_CIRCLE);
        ActionView mergedBleed = t.declareBleed(t.alice(), alAshradBase);
        assertThat(mergedBleed.bleedAmount()).isEqualTo(3);
        t.resolveCurrentActionUnblocked();

        // Al-Muntaquim (200037): Caitiff burn strictly once per unlock phase
        t.enterUnlockPhase(t.alice());
        assertThat(isProvidedUsable(t, alMuntaquim, "200037:burn_caitiff_bleed", t.alice())).isTrue();
        t.playAction(t.alice(), "200037:burn_caitiff_bleed", t.alice(), alMuntaquim,
                Arg.of(Attributes.TARGET_MINION, caitiff1));
        assertThat(isProvidedUsable(t, alMuntaquim, "200037:burn_caitiff_bleed", t.alice())).isFalse();
        assertThat(caitiff2.isInPlay()).isTrue();

        // Alicia Barrows (200054): player can choose only 1 of 2 Gehenna events
        t.game().view().setEdgeHolder(t.alice().id());
        t.playAction(t.alice(), "200054:edge_discard_gehenna", t.alice(), aliciaB,
                Arg.of(Attributes.TARGET_PLAYER, t.bob()),
                Arg.of(Attributes.TARGET_CARD, bobGe1.id().toString()));
        assertThat(bobGe1.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(bobGe2.region()).isEqualTo(Region.HAND);

        // Alonzo Guillen (200061): private attribute records hand while public ActionLogView never leaks card names
        java.util.Set<UUID> logsBeforeAlonzo = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .map(net.vekn.vtes.views.View::id)
                .collect(java.util.stream.Collectors.toSet());
        t.game().view().setEdgeHolder(t.alice().id());
        t.playAction(t.alice(), "200061:burn_edge_look", t.alice(), alonzo,
                Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(alonzo.optionalString("alonzoLastRevealedHand")).isPresent();
        assertThat(alonzo.optionalString("alonzoLastRevealedHand").orElse("")).contains("Dragonbound");
        boolean alonzoPublicLogLeaked = t.game().views()
                .filter(ActionLogView.class::isInstance)
                .filter(v -> !logsBeforeAlonzo.contains(v.id()))
                .map(ActionLogView.class::cast)
                .anyMatch(l -> l.detail().orElse("").contains("Dragonbound")
                        || (l.label() != null && l.label().contains("Dragonbound")));
        assertThat(alonzoPublicLogLeaked).isFalse();

        // Alexandra (200049): usable in torpor [LSJ 20011022] & locking blocking Toreador fails block [LSJ 20010702]
        t.enterMinionPhase(t.alice());
        ActionView bleedForAlex = t.declareBleed(t.alice(), aliciaB);
        t.passActionImpulse(t.alice()).declareBlock(t.bob(), bobToreador);
        assertThat(isProvidedUsable(t, alexandra, "200049:lock_or_unlock_toreador", t.alice())).isTrue();
        t.playAction(t.alice(), "200049:lock_or_unlock_toreador", t.alice(), alexandra,
                Arg.of(Attributes.TARGET_MINION, bobToreador));
        assertThat(bobToreador.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bleedForAlex.state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        assertThat(bleedForAlex.blockingMinionId()).isEmpty();
        t.resolveCurrentActionUnblocked();

        // Alvaro (200063): does NOT arm on Blood Hunt referendum
        CardView alvaro = t.spawnTorporVampire(t.alice(), "200063", 5);
        ReferendumView bh = ReferendumView.builder(t.game())
                .referendumDefinitionId(StandardGameActions.BLOOD_HUNT_REFERENDUM)
                .callingPlayerId(t.alice().id())
                .build();
        bh.set(Attributes.BLOOD_HUNT, true);
        bh.set(Attributes.REFERENDUM_STATE, ReferendumState.POLLING);
        t.game().view().set(Attributes.CURRENT_REFERENDUM, bh.id());
        t.game().view().fireTriggersNow(net.vekn.vtes.triggers.TriggerContext.referendumResolved(
                bh.id(), net.vekn.vtes.enums.ReferendumOutcome.PASSED, true));
        assertThat(isProvidedUsable(t, alvaro, "200063:abstain_gain_blood", t.alice())).isFalse();
    }

    @Test
    void untestedKeywordStatAndHuntCardVampiresWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView allanyan = t.spawnVampire(t.alice(), "200055", 5);
        CardView agru = t.spawnVampire(t.alice(), "200023", 4);
        CardView abid = t.spawnVampire(t.alice(), "200007", 5);
        CardView aliKar = t.spawnVampire(t.alice(), "200053", 6);
        CardView alu = t.spawnVampire(t.alice(), "200062", 2);
        CardView abiku = t.spawnVampire(t.alice(), "200008", 5);
        CardView abactor = t.spawnHandCard(t.alice(), CARD_ABACTOR);
        t.game().reconcile();

        assertThat(allanyan.integerValue(Attributes.STRENGTH, 1).value()).isEqualTo(2);
        assertThat(agru.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(2);
        assertThat(abid.card().isBloodCursed()).isTrue();
        assertThat(aliKar.card().isBloodCursed()).isTrue();
        assertThat(alu.card().isBloodCursed()).isTrue();

        // Abiku (200008): gets +1 stealth on hunt action cards (ActionKind.HUNT), not just StandardGameActions.HUNT
        t.enterMinionPhase(t.alice());
        t.playFirstUsableAction(t.alice(), abiku, abactor);
        assertThat(t.currentAction().stealth()).isEqualTo(2);
    }
}
