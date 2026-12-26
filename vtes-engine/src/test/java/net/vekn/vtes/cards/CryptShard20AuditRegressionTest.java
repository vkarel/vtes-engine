package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsWtoZ;
import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.standard.StandardMinionLifecycleActions;
import net.vekn.vtes.enums.*;
import net.vekn.vtes.views.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Comprehensive regression tests for Crypt Shard 20 ({@code CryptCardsWtoZ.java}, 60 cards),
 * covering all 53 non-PASS cards from the Shard 20 audit: 4 P0 ownership fixes, 10 newly
 * implemented STUBs (plus Changeling subtypes), 13 P1 mechanics/ruling fixes, 5 P2 edge-case
 * fixes, and all 21 previously untested vanilla/trait cards.
 */
class CryptShard20AuditRegressionTest {

    private static final String VAMP_BRUJAH = "200237";         // Generic Brujah (cap 4)
    private static final String VAMP_PRINCE_BERLIN = "200550";  // Gustav Breidenstein (Prince of Berlin, cap 10)
    private static final String VAMP_LAIBON = "201505";         // Zhara (Laibon, cap 4)
    private static final String VAMP_VIRI = "201453";           // Viri (G6, Blood Brother Budapest)
    private static final String VAMP_GABI = "200487";           // Gabi (G6, Blood Brother Budapest)

    private static final String CARD_ANCILLA_EMP = "100065";    // Ancilla Empowerment (Political Action)

    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment Weapon, 2 pool)
    private static final String CARD_KALIS_FANG = "101032";     // Kali's Fang (Banu Haqim Equipment)
    private static final String CARD_MAGIC_SMITH = "101143";    // Magic of the Smith (Action: equip)
    private static final String CARD_CONTRACT = "100355";       // Clandestine Contract (Contract)
    private static final String CARD_CARLTON = "100298";        // Carlton Van Wyk (Unique Ally, 4 pool)
    private static final String CARD_MYLAN = "101261";          // Mylan Horseed (Changeling Ally)
    private static final String CARD_MUSE = "100338";           // Childling Muse (Changeling Retainer)
    private static final String CARD_SUCCUBUS = "101892";       // Succubus (Demon Ally)
    private static final String CARD_SIMMONS = "101015";        // J. S. Simmons, Esq. (Retainer, 1 pool)
    private static final String CARD_TASHA = "101943";          // Tasha Morgan (Retainer, 1 pool)
    private static final String CARD_CONVICTION = "101557";     // React with Conviction (Conviction)
    private static final String CARD_GO_ANARCH = "100840";      // Go Anarch (.makesAnarch())
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master targeting vampire)
    private static final String CARD_HUNTING_GROUND = "100015"; // Academic Hunting Ground (Location, 2 pool)
    private static final String CARD_ECHO_HARMONIES = "100608"; // Echo of Harmonies ([mel pre])
    private static final String CARD_BLOOD_FURY = "100201";     // Blood Fury (Combat, 1 blood)

    private static List<String> usableActionIds(CardView minion) {
        return minion.usableGameActions().stream()
                .map(def -> def.id())
                .toList();
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView subject) {
        return provider.card().providedGameActions(t.game())
                .filter(d -> actionId.equals(d.id()))
                .findFirst()
                .map(d -> d.isUsable(t.game(), provider, subject))
                .orElse(false);
    }

    private static void spawnLibraryFiller(CardTestHarness t, PlayerView player, int count) {
        for (int i = 0; i < count; i++) {
            t.spawnLibraryCard(player, CARD_BLOOD_DOLL);
        }
    }

    // =========================================================================
    // 1. P0 Ownership & Core Fixes: Watenda, Wolf Valentine, Yong-Sun, Zahir
    // =========================================================================

    @Test
    void p0OwnershipWatendaWolfValentineYongSunAndZahirWorkOnlyOnThemselves() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView watenda = t.spawnVampire(alice, "201464", 3);
        CardView wolf = t.spawnVampire(alice, "201473", 4);
        CardView yongSun = t.spawnVampire(alice, "201488", 10);
        CardView zahir = t.spawnVampire(alice, "201500", 6);
        CardView bystander = t.spawnVampire(alice, VAMP_BRUJAH, 4);
        CardView bobTremere = t.spawnVampire(bob, "201470", 8); // William Thorbecke (Tremere)

        t.spawnCryptCard(bob, VAMP_BRUJAH);
        t.spawnCryptCard(bob, VAMP_BRUJAH);
        CardView contract = t.spawnLibraryCard(alice, CARD_CONTRACT);
        spawnLibraryFiller(t, alice, 3);
        t.game().reconcile();

        // Yong-Sun (201488) & Zahir (201500): appear in own usableGameActions() during Minion phase,
        // NEVER on bystander, and Yong-Sun is NOT usable in Unlock phase or on opponent's turn
        t.enterUnlockPhase(alice);
        assertThat(usableActionIds(yongSun)).doesNotContain("201488:burn_prey_crypt");
        t.enterMinionPhase(bob);
        assertThat(usableActionIds(yongSun)).doesNotContain("201488:burn_prey_crypt");

        t.enterMinionPhase(alice);
        assertThat(usableActionIds(yongSun)).contains("201488:burn_prey_crypt");
        assertThat(usableActionIds(bystander)).doesNotContain("201488:burn_prey_crypt");
        assertThat(usableActionIds(zahir)).contains("201500:search_contract");
        assertThat(usableActionIds(bystander)).doesNotContain("201500:search_contract");

        // Execute Zahir search
        t.playAction(alice, "201500:search_contract", zahir, zahir,
                CardTestHarness.Arg.of("searchLibraryCard", contract));
        t.resolveCurrentActionUnblocked();
        assertThat(contract.region()).isEqualTo(Region.HAND);

        // Execute Yong-Sun crypt burn
        int bobCryptBefore = bob.crypt().size();
        t.playAction(alice, "201488:burn_prey_crypt", yongSun, yongSun,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, bob));
        t.resolveCurrentActionUnblocked();
        assertThat(bob.crypt()).hasSize(bobCryptBefore - 1);

        // Wolf Valentine (201473): usableGameActions() includes press vs Tremere only on Wolf, not bystander
        CombatView wolfCombat = t.startCombatAtStep(wolf, bobTremere, CombatStep.PRESS, alice);
        assertThat(usableActionIds(wolf)).contains("201473:tremere_press");
        assertThat(usableActionIds(bystander)).doesNotContain("201473:tremere_press");
        wolfCombat.enterEndOfCombat();
        t.finishCombat();

        // Watenda (201464): usableGameActions() includes cancel in CANCEL_WINDOW only on Watenda, not bystander
        bobTremere.set(Disciplines.THAUMATURGY, "SUPERIOR");
        CombatView watCombat = t.startCombatAtStep(watenda, bobTremere, CombatStep.CHOOSE_STRIKES, bob);
        CardView bloodFury = t.spawnHandCard(bob, CARD_BLOOD_FURY);
        String furyId = t.game().cards().byId(CARD_BLOOD_FURY).gameActions(t.game()).findFirst().orElseThrow().id();
        t.chooseAction(bob, furyId, bobTremere, bloodFury);
        assertThat(t.game().view().currentWindow()).isEqualTo(GameWindow.CANCEL_WINDOW);
        assertThat(usableActionIds(watenda)).contains("201464:cancel_combat_card");
        assertThat(usableActionIds(bystander)).doesNotContain("201464:cancel_combat_card");
        // Without priority, Watenda cannot cancel
        t.game().view().set(Attributes.PRIORITY_PLAYER, bob.id());
        assertThat(usableActionIds(watenda)).doesNotContain("201464:cancel_combat_card");
        t.game().view().set(Attributes.PRIORITY_PLAYER, alice.id());
        int watBlood = watenda.blood();
        t.playAction(alice, "201464:cancel_combat_card", watenda, watenda);
        assertThat(watenda.blood()).isEqualTo(watBlood - 1);
        assertThat(watenda.isUsedInCombat("201464:cancel_combat_card")).isTrue();
        watCombat.enterEndOfCombat();
        t.finishCombat();
    }

    // =========================================================================
    // 2. STUBs Batch 1: Wamukota, White Lily, Winterlich (+ Changeling Subtypes)
    // =========================================================================

    @Test
    void stubsWamukotaWhiteLilyAndWinterlichWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView wamukota = t.spawnVampire(alice, "201463", 9);
        CardView zharaLaibon = t.spawnVampire(alice, VAMP_LAIBON, 4);
        CardView whiteLily = t.spawnVampire(alice, "201467", 8);
        CardView winterlich = t.spawnVampire(alice, "201471", 7);
        CardView bobBlocker = t.spawnVampire(bob, VAMP_BRUJAH, 4);

        spawnLibraryFiller(t, alice, 6);
        t.enterMinionPhase(alice);

        // Wamukota (201463): another controlled Laibon blocked while equipping -> lock Wamukota & blocker,
        // action continues as if unblocked and resolves equipping .44 Magnum!
        for (CardView c : List.copyOf(alice.hand())) {
            c.moveTo(Region.ASH_HEAP);
        }
        alice.reconcile();
        bobBlocker.set(Attributes.INTERCEPT, 1);
        CardView magnumForZhara = t.spawnHandCard(alice, CARD_MAGNUM);
        String equipMagnumId = magnumForZhara.card().gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, equipMagnumId, zharaLaibon, magnumForZhara);
        // Pass AS_THE_ACTION_IS_ANNOUNCED -> SELECT_BLOCKERS (impulse Bob) -> Bob declares block -> Alice declares blocked
        // -> Bob passes pre-block reaction -> ACTION_BLOCKED opens for Alice (Wamukota!)
        t.passActionImpulse(alice).declareBlock(bob, bobBlocker);
        t.passActionImpulse(bob).declareBlocked(alice).passActionImpulse(bob);
        ActionView blockedEquip = t.currentAction();
        assertThat(blockedEquip.state()).isEqualTo(ActionState.ACTION_BLOCKED);
        assertThat(isProvidedUsable(t, wamukota, "201463:intercept_block", alice)).isTrue();
        t.playAction(alice, "201463:intercept_block", alice, wamukota);
        assertThat(wamukota.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(bobBlocker.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(blockedEquip.state()).isEqualTo(ActionState.BLOCKS_DECLINED);
        t.resolveCurrentActionUnblocked();
        assertThat(magnumForZhara.region()).isEqualTo(Region.IN_PLAY);
        assertThat(magnumForZhara.attachedToId()).contains(zharaLaibon.id());
        bobBlocker.set(Attributes.INTERCEPT, 0);
        bobBlocker.set(Attributes.LOCKED, false);

        // White Lily (201467): once per combat before range, equip weapon from hand paying cost as normal
        CardView magnumForLily = t.spawnHandCard(alice, CARD_MAGNUM);
        int alicePoolBefore = alice.pool();
        CombatView lilyCombat = t.startCombatAtStep(whiteLily, bobBlocker, CombatStep.BEFORE_RANGE, alice);
        assertThat(usableActionIds(whiteLily)).contains("201467:before_range_weapon_equip");
        t.playAction(alice, "201467:before_range_weapon_equip", whiteLily, whiteLily,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, magnumForLily));
        assertThat(magnumForLily.region()).isEqualTo(Region.IN_PLAY);
        assertThat(magnumForLily.attachedToId()).contains(whiteLily.id());
        assertThat(alice.pool()).isEqualTo(alicePoolBefore - 2);
        // Once per combat enforced
        t.spawnHandCard(alice, CARD_MAGNUM);
        assertThat(usableActionIds(whiteLily)).doesNotContain("201467:before_range_weapon_equip");
        lilyCombat.enterEndOfCombat();
        t.finishCombat();

        // Winterlich (201471): all 6 Changeling cards carry subtype "Changeling";
        // Winterlich bypasses Changeling ally requirements (even under evaluateWithoutPlayAsAliases [LSJ 20100413])
        // and discounts Changelings by 1 pool while ready & uncontested
        for (String cid : List.of("100500", "100579", "102382", "101261", "101737", "100338")) {
            assertThat(t.game().cards().byId(cid).hasSubtype("Changeling"))
                    .as("Card %s should have subtype Changeling", cid)
                    .isTrue();
        }
        Card mylanCard = t.game().cards().byId(CARD_MYLAN);
        CardView mylanHand = t.spawnHandCard(alice, CARD_MYLAN);
        // Mylan Horseed normally requires Giovanni, which Kiasyd Winterlich lacks
        boolean canRecruitMylan = CardRequirements.evaluateWithoutPlayAsAliases(() ->
                CardRequirements.evaluateWithPlayAsVampire(t.game(), winterlich, CARD_MYLAN, GameActionType.ACTION,
                        () -> CardRequirements.hasClan(Clan.GIOVANNI).test(t.game(), winterlich)));
        assertThat(canRecruitMylan).isTrue();
        // Ready Winterlich gives -1 pool discount on Changeling (Mylan printed 4 -> effective 3)
        CostModifier.CostContext mylanCtx = new CostModifier.CostContext(
                t.game(), mylanCard, mylanHand, GameActionType.ACTION, winterlich, alice, null, 0, 4, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(mylanCtx).poolCost()).isEqualTo(3);
        // Retainer Childling Muse (100338) also gets -1 pool discount (printed 1 -> 0)
        Card museCard = t.game().cards().byId(CARD_MUSE);
        CostModifier.CostContext museCtx = new CostModifier.CostContext(
                t.game(), museCard, null, GameActionType.ACTION, winterlich, alice, null, 0, 1, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(museCtx).poolCost()).isEqualTo(0);
        // In torpor, Winterlich grants neither bypass nor discount
        winterlich.moveTo(Region.TORPOR);
        assertThat(CardCostCalculator.effectiveCost(mylanCtx).poolCost()).isEqualTo(4);
        boolean torporCanRecruit = CardRequirements.evaluateWithPlayAsVampire(
                t.game(), winterlich, CARD_MYLAN, GameActionType.ACTION,
                () -> CardRequirements.hasClan(Clan.GIOVANNI).test(t.game(), winterlich));
        assertThat(torporCanRecruit).isFalse();
    }

    // =========================================================================
    // 3. STUBs Batch 2: Xeper, Xian Quan, Yavu Matebo
    // =========================================================================

    @Test
    void stubsXeperXianQuanAndYavuMateboWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView xeper = t.spawnVampire(alice, "201480", 7);
        CardView extraInfernal = t.spawnVampire(alice, VAMP_BRUJAH, 4);
        extraInfernal.set(Card.INFERNAL, true);
        CardView xian = t.spawnVampire(bob, "201481", 4);
        CardView yavu = t.spawnVampire(bob, "201484", 8);
        CardView aliceYounger = t.spawnVampire(alice, VAMP_BRUJAH, 4);
        CardView bobAlly = t.spawnAlly(bob, CARD_CARLTON, 4);

        spawnLibraryFiller(t, alice, 4);
        spawnLibraryFiller(t, bob, 4);
        t.game().reconcile();

        // Xeper (201480): +1 vote per ready unique infernal vampire controlled (Xeper + extraInfernal = 2)
        t.enterMinionPhase(alice);
        CardView ancilla = t.spawnHandCard(alice, CARD_ANCILLA_EMP);
        t.playFirstUsableAction(alice, aliceYounger, ancilla);
        t.resolveCurrentActionUnblocked();
        int xeperVotes = ReferendumModifier.minionVoteBonus(t.game(), t.currentReferendum(), xeper);
        assertThat(xeperVotes).isEqualTo(2);
        // Finish referendum cleanly
        t.advanceReferendumTo(net.vekn.vtes.enums.ReferendumState.POLLING);
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        t.passReferendumImpulse(alice);
        t.passReferendumImpulse(bob);
        aliceYounger.set(Attributes.LOCKED, false);
        // Xeper D steal ally action
        assertThat(usableActionIds(xeper)).contains("201480:steal_ally");
        t.playAction(alice, "201480:steal_ally", xeper, xeper,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobAlly));
        t.resolveCurrentActionUnblocked();
        assertThat(bobAlly.controllerId()).isEqualTo(alice.id());

        // Yavu Matebo (201484): ready (even if locked) burns 2 blood to fail younger vampire's action as announced,
        // breaks temporary control (controller reverts to owner), and moves to owner's uncontrolled region
        yavu.set(Attributes.LOCKED, true);
        yavu.set(Attributes.OWNER, bob.id());
        yavu.set(Attributes.CONTROLLER, bob.id());
        t.declareBleed(alice, aliceYounger);
        t.passActionImpulse(alice); // impulse passes to Bob right after announcement
        assertThat(isProvidedUsable(t, yavu, "201484:fail_action_as_announced", bob)).isTrue();
        t.playAction(bob, "201484:fail_action_as_announced", bob, yavu);
        assertThat(yavu.region()).isEqualTo(Region.UNCONTROLLED);
        assertThat(yavu.blood()).isEqualTo(6);
        assertThat(yavu.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(yavu.controllerId()).isEqualTo(bob.id());
        // Action was failed from effect
        if (t.game().view().currentAction().isPresent()) {
            assertThat(t.currentAction().outcome()).contains(ActionOutcome.FAILED);
            t.passActionImpulse(alice);
            if (t.game().view().currentAction().isPresent()) {
                t.passActionImpulse(bob);
            }
        }

        // Xian "DziDzat155" Quan (201481): blocks a monster (vampire), survives combat ready -> POST_ACTION opens
        // for Bob to put a Conviction card from hand or ash heap onto Xian
        CardView convInAsh = t.spawnAshHeapCard(bob, CARD_CONVICTION);
        CardView aliceMonster = t.spawnVampire(alice, "201461", 5);
        CombatView xianCombat = t.bleedAndBlock(alice, aliceMonster, bob, xian);
        xianCombat.enterEndOfCombat();
        t.finishCombat();
        // At end of blocked action, POST_ACTION opens for Bob because Xian is still ready and has Conviction in ash heap
        ActionView blockedAct = t.currentAction();
        assertThat(blockedAct.state()).isEqualTo(ActionState.POST_ACTION);
        assertThat(isProvidedUsable(t, xian, "201481:gain_conviction_post_block", bob)).isTrue();
        t.playAction(bob, "201481:gain_conviction_post_block", bob, xian,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, convInAsh));
        assertThat(convInAsh.region()).isEqualTo(Region.IN_PLAY);
        assertThat(convInAsh.attachedToId()).contains(xian.id());
    }

    // =========================================================================
    // 4. STUBs Batch 3: Ysador the Foul, Zhenga, Zizi, Zygodat
    // =========================================================================

    @Test
    void stubsYsadorZhengaZiziAndZygodatWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView ysador = t.spawnVampire(alice, "201491", 10);
        CardView zhenga = t.spawnVampire(alice, "201506", 5);
        CardView zizi = t.spawnVampire(alice, "201508", 3);
        CardView viri = t.spawnVampire(alice, VAMP_VIRI, 6);
        CardView gabi = t.spawnVampire(alice, VAMP_GABI, 5);
        CardView zygodat = t.spawnVampire(alice, "201511", 6);

        CardView bobNormal = t.spawnVampire(bob, VAMP_BRUJAH, 4);
        CardView bobInfernal = t.spawnVampire(bob, "201480", 7); // Xeper (Infernal)
        CardView bobDemon = t.spawnAlly(bob, CARD_SUCCUBUS, 3);   // Succubus (Demon)

        spawnLibraryFiller(t, alice, 14);
        spawnLibraryFiller(t, bob, 14);
        t.game().reconcile();

        // Ysador the Foul (201491): forbids non-infernal, non-demon opponents from maneuvering to close
        CombatView cNormal = t.startCombatAtStep(ysador, bobNormal, CombatStep.DETERMINE_RANGE, bob);
        cNormal.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        assertThat(cNormal.isManeuverToCloseForbidden(bobNormal.id())).isTrue();
        assertThat(cNormal.isManeuverToCloseForbidden(ysador.id())).isFalse();
        cNormal.enterEndOfCombat();
        t.finishCombat();

        CombatView cInfernal = t.startCombatAtStep(ysador, bobInfernal, CombatStep.DETERMINE_RANGE, bob);
        cInfernal.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        assertThat(cInfernal.isManeuverToCloseForbidden(bobInfernal.id())).isFalse();
        cInfernal.enterEndOfCombat();
        t.finishCombat();

        CombatView cDemon = t.startCombatAtStep(ysador, bobDemon, CombatStep.DETERMINE_RANGE, bob);
        cDemon.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        assertThat(cDemon.isManeuverToCloseForbidden(bobDemon.id())).isFalse();
        cDemon.enterEndOfCombat();
        t.finishCombat();

        // Zizi (201508): with Viri ready, lock Zizi to unlock locked Budapest Blood Brother Gabi
        gabi.set(Attributes.LOCKED, true);
        t.enterMinionPhase(alice);
        assertThat(isProvidedUsable(t, zizi, "201508:unlock_brother", alice)).isTrue();
        t.playAction(alice, "201508:unlock_brother", alice, zizi,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, gabi));
        assertThat(zizi.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(gabi.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        // Without Viri ready, Zizi cannot use ability
        zizi.set(Attributes.LOCKED, false);
        gabi.set(Attributes.LOCKED, true);
        viri.moveTo(Region.TORPOR);
        assertThat(isProvidedUsable(t, zizi, "201508:unlock_brother", alice)).isFalse();
        // [LSJ 20010702]: locking Zizi while attempting to block (not awake) fails the block
        viri.moveTo(Region.READY);
        t.enterMinionPhase(bob);
        t.declareBleed(bob, bobNormal);
        t.passActionImpulse(bob);
        t.declareBlock(alice, zizi);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.BLOCK_ATTEMPT);
        t.playAction(alice, "201508:unlock_brother", alice, zizi,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, gabi));
        assertThat(t.currentAction().blockingMinionId()).isEmpty();
        assertThat(t.currentAction().state()).isEqualTo(ActionState.SELECT_BLOCKERS);
        t.resolveCurrentActionUnblocked();

        // Zhenga (201506): announce employ action, burn 2 blood -> on success deploy 2 extra retainers from hand
        // without mid-sequence hand replacement ([LSJ 20060530-1])
        t.enterMinionPhase(alice);
        for (CardView c : List.copyOf(alice.hand())) {
            c.moveTo(Region.ASH_HEAP);
        }
        alice.reconcile();
        CardView primaryRetainer = t.spawnHandCard(alice, CARD_SIMMONS);
        CardView extraRetainer1 = t.spawnHandCard(alice, CARD_TASHA);
        CardView extraAlly2 = t.spawnHandCard(alice, CARD_CARLTON);
        String employId = primaryRetainer.card().gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, employId, zhenga, primaryRetainer);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.AS_THE_ACTION_IS_ANNOUNCED);
        assertThat(isProvidedUsable(t, zhenga, "201506:announce_burn_blood", alice)).isTrue();
        t.playAction(alice, "201506:announce_burn_blood", alice, zhenga,
                CardTestHarness.Arg.of(Attributes.AMOUNT, "2"));
        assertThat(zhenga.blood()).isEqualTo(3);
        // Resolve primary employ unblocked -> stops at POST_ACTION because Zhenga can deploy extra allies/retainers!
        t.passActionImpulse(alice).passActionImpulse(bob);
        t.passActionImpulse(alice).passActionImpulse(bob);
        ActionView zhengaPost = t.currentAction();
        assertThat(zhengaPost.state()).isEqualTo(ActionState.POST_ACTION);
        int libBeforeExtra1 = alice.library().size();
        t.playAction(alice, "201506:deploy_extra_ally_or_retainer", alice, zhenga,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, extraRetainer1));
        assertThat(extraRetainer1.region()).isEqualTo(Region.IN_PLAY);
        assertThat(extraRetainer1.attachedToId()).contains(zhenga.id());
        // [LSJ 20060530-1]: NO mid-sequence replacement draw while 1 deploy remains!
        assertThat(alice.library().size()).isEqualTo(libBeforeExtra1);
        t.playAction(alice, "201506:deploy_extra_ally_or_retainer", alice, zhenga,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, extraAlly2));
        assertThat(extraAlly2.region()).isEqualTo(Region.UNCONTROLLED);
        // After final deploy completes, hand replacement fires
        assertThat(alice.library().size()).isLessThan(libBeforeExtra1);
        t.passActionImpulse(alice);
        if (t.game().view().currentAction().isPresent()) {
            t.passActionImpulse(bob);
        }

        // Zygodat (201511): after successful bleed, optionally burn top 2 cards of bled Methuselah's library
        int bobLibBefore = bob.library().size();
        t.declareBleed(alice, zygodat);
        t.passActionImpulse(alice).passActionImpulse(bob);
        t.passActionImpulse(alice).passActionImpulse(bob);
        assertThat(t.currentAction().state()).isEqualTo(ActionState.POST_ACTION);
        assertThat(isProvidedUsable(t, zygodat, "201511:burn_bled_library", alice)).isTrue();
        t.playAction(alice, "201511:burn_bled_library", alice, zygodat);
        assertThat(bob.library()).hasSize(bobLibBefore - 2);
        t.passActionImpulse(alice);
        if (t.game().view().currentAction().isPresent()) {
            t.passActionImpulse(bob);
        }
    }

    // =========================================================================
    // 5. P1 Batch 1: Walker Grimes, Wilhelm Waldburg, William Biltmore,
    //                Xaviar ADV, Xipe Totec
    // =========================================================================

    @Test
    void p1Batch1WalkerWilhelmWilliamBiltmoreXaviarAdvAndXipeTotecWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView walker = t.spawnVampire(alice, "201462", 1);
        CardView wilhelm = t.spawnVampire(alice, "201468", 9);
        CardView bill = t.spawnVampire(alice, "201469", 9);
        CardView xaviarBase = t.spawnVampire(alice, "201477", 10);
        CardView xaviarAdv = t.spawnVampire(alice, "201478", 10);
        CardView xipe = t.spawnVampire(alice, "201482", 9);
        CardView bobPrince = t.spawnVampire(bob, VAMP_PRINCE_BERLIN, 10);
        CardView bobBlocker = t.spawnVampire(bob, VAMP_BRUJAH, 4);

        t.game().reconcile();

        // Walker Grimes (201462): +1 pool on controller's master targeting Walker via TARGET_MINION_2,
        // NOT when Walker is in torpor or contested
        Card bloodDollCard = t.game().cards().byId(CARD_BLOOD_DOLL);
        CardView dollHand = t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        GameActionView syntheticMaster = GameActionView.builder(t.game())
                .gameActionId(dollHand.card().gameActions(t.game()).findFirst().orElseThrow().id())
                .ownerId(alice.id())
                .controllerId(alice.id())
                .attribute(Attributes.SUBJECT, alice.id())
                .providerId(dollHand.id())
                .build();
        syntheticMaster.set(Attributes.TARGET_MINION_2, walker.id());
        t.game().view().set(Attributes.GAME_ACTION, syntheticMaster.id());
        CostModifier.CostContext masterCtx = new CostModifier.CostContext(
                t.game(), bloodDollCard, dollHand, GameActionType.MASTER, null, alice, null, 0, 1, 0, 0);
        assertThat(CardCostCalculator.effectiveCost(masterCtx).poolCost()).isEqualTo(2);
        // Contested Walker does not add surcharge
        walker.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(CardCostCalculator.effectiveCost(masterCtx).poolCost()).isEqualTo(1);
        walker.set(Attributes.CONTESTED_IN_PLAY, false);
        // Torpor Walker does not add surcharge
        walker.moveTo(Region.TORPOR);
        assertThat(CardCostCalculator.effectiveCost(masterCtx).poolCost()).isEqualTo(1);
        t.game().view().clearGameAction();
        t.game().removeEntity(syntheticMaster.id());

        // Wilhelm Waldburg (201468): contesting Prince of Berlin costs Bob 2 blood (1 + 1),
        // yielding costs 0 blood, and torpor Wilhelm does not add surcharge
        wilhelm.set(Attributes.CONTESTED_TITLE, true);
        bobPrince.set(Attributes.CONTESTED_TITLE, true);
        assertThat(t.game().titleContestBloodCost(bobPrince)).isEqualTo(2);
        wilhelm.moveTo(Region.TORPOR);
        assertThat(t.game().titleContestBloodCost(bobPrince)).isEqualTo(1);
        wilhelm.moveTo(Region.READY);
        int bobPrinceBlood = bobPrince.blood();
        t.enterUnlockPhase(bob);
        t.playAction(bob, StandardGameActions.YIELD_TITLE_CONTEST, bobPrince, null);
        assertThat(bobPrince.blood()).isEqualTo(bobPrinceBlood);

        // William Biltmore (201469): requires impulse and resets CONSECUTIVE_PASSES to 0
        t.enterMinionPhase(alice);
        t.declareBleed(alice, bill);
        t.passActionImpulse(alice);
        t.declareBlock(bob, bobBlocker);
        // Bob has impulse right now -> Alice cannot use William yet
        ActionView billAct = t.currentAction();
        billAct.set(Attributes.IMPULSE_PLAYER, bob.id());
        assertThat(isProvidedUsable(t, bill, "201469:burn_for_stealth", alice)).isFalse();
        billAct.set(Attributes.IMPULSE_PLAYER, alice.id());
        billAct.set(Attributes.CONSECUTIVE_PASSES, 1);
        assertThat(isProvidedUsable(t, bill, "201469:burn_for_stealth", alice)).isTrue();
        t.playAction(alice, "201469:burn_for_stealth", alice, bill);
        assertThat(billAct.stealth()).isEqualTo(1);
        assertThat(billAct.consecutivePasses()).isZero();
        t.resolveCurrentActionUnblocked();

        // Xaviar (ADV) (201478) merge: burns attached .makesAnarch() card ([ANK 20180524])
        CardView goAnarch = t.spawnInPlayCard(alice, CARD_GO_ANARCH);
        xaviarBase.attachView(goAnarch);
        t.game().reconcile();
        StandardMinionLifecycleActions.performVampireMerge(t.game(), xaviarBase, xaviarAdv);
        t.game().handleAllEvents();
        assertThat(goAnarch.region()).isEqualTo(Region.ASH_HEAP);

        // Xipe Totec (201482): cannot steal a unique ally if controller already controls one (no self-contesting);
        // stealing an opponent's unique ally when a THIRD Methuselah controls a copy triggers cross-player contesting
        CardView aliceCarlton = t.spawnAlly(alice, CARD_CARLTON, 4);
        CardView bobCarlton = t.spawnAlly(bob, CARD_CARLTON, 4);
        assertThat(t.game().gameActionDefinitions().byId("201482:steal_ally_or_retainer")
                .isUsable(t.game(), xipe, xipe)).isFalse();
        aliceCarlton.moveTo(Region.ASH_HEAP);
        t.game().reconcile();

        CardTestHarness t3 = CardTestHarness.threePlayer();
        CardView xipe3 = t3.spawnVampire(t3.alice(), "201482", 10);
        CardView bobCarlton3 = t3.spawnAlly(t3.bob(), CARD_CARLTON, 4);
        CardView carolCarlton3 = t3.spawnAlly(t3.carol(), CARD_CARLTON, 4);
        bobCarlton3.set(Attributes.CONTESTED_IN_PLAY, false);
        carolCarlton3.set(Attributes.CONTESTED_IN_PLAY, false);
        t3.enterMinionPhase(t3.alice());
        int xipeBloodBefore = xipe3.blood();
        t3.playAction(t3.alice(), "201482:steal_ally_or_retainer", xipe3, xipe3,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobCarlton3));
        t3.resolveCurrentActionUnblocked();
        assertThat(xipe3.blood()).isEqualTo(xipeBloodBefore - 1);
        assertThat(bobCarlton3.controllerId()).isEqualTo(t3.alice().id());
        assertThat(bobCarlton3.isContested()).isTrue();
        assertThat(carolCarlton3.isContested()).isTrue();
    }

    // =========================================================================
    // 6. P1 Batch 2: Yazid Tamari, Yitzak, Yseult, Yusuf, Zack North ADV,
    //                Zane, Zayyat, Zelios
    // =========================================================================

    @Test
    void p1Batch2YazidYitzakYseultYusufZackAdvZaneZayyatAndZeliosWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView yazidBase = t.spawnVampire(alice, "201485", 8);
        CardView yazidAdv = t.spawnVampire(alice, "201486", 8);
        CardView yitzak = t.spawnVampire(alice, "201487", 7);
        CardView aliceYoung = t.spawnVampire(alice, VAMP_BRUJAH, 4);
        CardView yseult = t.spawnVampire(alice, "201492", 6);
        CardView yusuf = t.spawnVampire(alice, "201495", 5);
        CardView zackBase = t.spawnVampire(alice, "201498", 6);
        CardView zackAdv = t.spawnVampire(alice, "201499", 6);
        CardView zane = t.spawnVampire(alice, "201501", 5);
        CardView zayyat = t.spawnVampire(alice, "201502", 10);
        CardView zelios = t.spawnVampire(alice, "201504", 8);
        CardView bobPrince = t.spawnVampire(bob, VAMP_PRINCE_BERLIN, 10);
        CardView bobYoung = t.spawnVampire(bob, VAMP_BRUJAH, 4);

        spawnLibraryFiller(t, alice, 14);
        t.game().reconcile();

        // Yazid Tamari (201485 + 201486): merge retains Seraph, becomes Anarch, clears Sabbat title,
        // and allows subsequent sect changes!
        yazidBase.set(Attributes.TITLE, Title.BISHOP);
        StandardMinionLifecycleActions.performVampireMerge(t.game(), yazidBase, yazidAdv);
        assertThat(yazidBase.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(yazidBase.booleanValue(Card.SERAPH, false).value()).isTrue();
        assertThat(yazidBase.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        yazidBase.set(Attributes.SECT, Sect.CAMARILLA);
        assertThat(yazidBase.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.CAMARILLA);

        // Yitzak (201487): cannot target own younger vampire aliceYoung; only opposing bobYoung
        t.enterMinionPhase(alice);
        assertThat(usableActionIds(yitzak)).contains("201487:lock_younger");
        bobYoung.moveTo(Region.TORPOR);
        assertThat(usableActionIds(yitzak)).doesNotContain("201487:lock_younger");
        bobYoung.moveTo(Region.READY);
        assertThat(usableActionIds(yitzak)).contains("201487:lock_younger");

        // Yseult (201492): playing Echo of Harmonies at [pre] does NOT arm extra draw ([LSJ 20011204-3]);
        // playing 2 cards at [mel] queues 2 independent extra draws
        CardView echoPre = t.spawnHandCard(alice, CARD_ECHO_HARMONIES);
        CardView echoMel1 = t.spawnHandCard(alice, CARD_ECHO_HARMONIES);
        CardView echoMel2 = t.spawnHandCard(alice, CARD_ECHO_HARMONIES);
        CardView pol1 = t.spawnHandCard(alice, "100115"); // Autarkis Persecution (gains pool, no oust)
        CardView pol2 = t.spawnHandCard(alice, "100564"); // Diversity (gains pool, no oust)
        CardView pol3 = t.spawnHandCard(alice, "100151"); // Benefit Performance (gains pool, no oust)
        String preModeId = echoPre.card().gameActions(t.game())
                .filter(d -> d.requiredDisciplines().stream().anyMatch("pre"::equalsIgnoreCase))
                .findFirst().orElseThrow().id();
        String melModeId = echoPre.card().gameActions(t.game())
                .filter(d -> d.requiredDisciplines().stream().anyMatch("mel"::equalsIgnoreCase))
                .findFirst().orElseThrow().id();
        t.playFirstUsableAction(alice, yseult, pol1);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.playAction(alice, preModeId, yseult, echoPre);
        assertThat(yseult.optionalInteger(Attributes.YSEULT_EXTRA_DRAWS_PENDING, 0)).isZero();
        assertThat(isProvidedUsable(t, yseult, "201492:mel_extra_draw", alice)).isFalse();
        t.passReferendumImpulse(alice).passReferendumImpulse(bob);
        if (t.game().view().currentReferendum().isPresent()) {
            t.passReferendumImpulse(alice).passReferendumImpulse(bob);
        }
        t.passAllActionImpulse();
        // Play two separate [mel] Echo of Harmonies across two political actions to verify integer counter queues 2 draws
        yseult.set(Attributes.LOCKED, false);
        t.playFirstUsableAction(alice, yseult, pol2);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.playAction(alice, melModeId, yseult, echoMel1);
        t.passReferendumImpulse(alice).passReferendumImpulse(bob);
        if (t.game().view().currentReferendum().isPresent()) {
            t.passReferendumImpulse(alice).passReferendumImpulse(bob);
        }
        t.passAllActionImpulse();
        yseult.set(Attributes.LOCKED, false);
        t.playFirstUsableAction(alice, yseult, pol3);
        t.resolveCurrentActionUnblocked();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.playAction(alice, melModeId, yseult, echoMel2);
        assertThat(yseult.optionalInteger(Attributes.YSEULT_EXTRA_DRAWS_PENDING, 0)).isEqualTo(2);
        t.playAction(alice, "201492:mel_extra_draw", alice, yseult);
        assertThat(yseult.optionalInteger(Attributes.YSEULT_EXTRA_DRAWS_PENDING, 0)).isEqualTo(1);
        t.discardDownToHandSize(alice, alice.hand().getFirst());
        t.playAction(alice, "201492:mel_extra_draw", alice, yseult);
        assertThat(yseult.optionalInteger(Attributes.YSEULT_EXTRA_DRAWS_PENDING, 0)).isZero();
        t.discardDownToHandSize(alice, alice.hand().getFirst());
        t.passReferendumImpulse(alice).passReferendumImpulse(bob);
        if (t.game().view().currentReferendum().isPresent()) {
            t.passReferendumImpulse(alice).passReferendumImpulse(bob);
        }
        t.passAllActionImpulse();

        // Yusuf (201495): indirect equip of Banu Haqim equipment via Magic of the Smith arms unlock
        yusuf.set(Disciplines.THAUMATURGY, "INFERIOR");
        CardView kalisInLib = t.spawnLibraryCard(alice, CARD_KALIS_FANG);
        CardView magicSmith = t.spawnHandCard(alice, CARD_MAGIC_SMITH);
        String magicId = magicSmith.card().gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, magicId, yusuf, magicSmith,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, kalisInLib));
        t.resolveCurrentActionUnblocked();
        assertThat(yusuf.optionalBoolean(CryptCardsWtoZ.YUSUF_UNLOCK_READY, false)).isTrue();

        // Zack North (ADV) (201499): merge clears non-Anarch title ([ANK 20180524]) and
        // merged agg hand works in RESOLVE_STRIKES pre-strike-resolution window ([RTR 19960112])
        zackBase.set(Attributes.TITLE, Title.PRINCE);
        zackBase.set(Attributes.CITY, "Chicago");
        StandardMinionLifecycleActions.performVampireMerge(t.game(), zackBase, zackAdv);
        assertThat(zackBase.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.ANARCH);
        assertThat(zackBase.enumValue(Attributes.TITLE, Title.class, null).value()).isNull();
        CombatView zackCombat = t.startCombatAtStep(zackBase, bobYoung, CombatStep.CHOOSE_STRIKES, alice);
        t.chooseStrike(alice, StrikeKind.HAND_STRIKE);
        t.chooseStrike(bob, StrikeKind.HAND_STRIKE);
        assertThat(zackCombat.step()).isEqualTo(CombatStep.RESOLVE_STRIKES);
        assertThat(isProvidedUsable(t, zackBase, "201499:merged_agg_hand", alice)).isTrue();
        t.playAction(alice, "201499:merged_agg_hand", alice, zackBase);
        assertThat(zackCombat.handStrikeDamageType(zackBase.id())).isEqualTo(DamageType.AGGRAVATED);
        zackCombat.enterEndOfCombat();
        t.finishCombat();

        // Zane (201501): cannot target a Prince whose title is already contested
        t.enterMinionPhase(alice);
        bobPrince.set(Attributes.CONTESTED_TITLE, true);
        assertThat(usableActionIds(zane)).doesNotContain("201501:contest_prince_title");
        bobPrince.set(Attributes.CONTESTED_TITLE, false);
        assertThat(usableActionIds(zane)).contains("201501:contest_prince_title");

        // Zayyat (201502): stealth boost checks impulse & resets CONSECUTIVE_PASSES
        bobYoung.set(Attributes.INTERCEPT, 1);
        t.declareBleed(alice, zayyat);
        t.passActionImpulse(alice);
        t.declareBlock(bob, bobYoung);
        ActionView zayAct = t.currentAction();
        zayAct.set(Attributes.IMPULSE_PLAYER, bob.id());
        assertThat(isProvidedUsable(t, zayyat, "201502:burn_2_stealth_2", alice)).isFalse();
        zayAct.set(Attributes.IMPULSE_PLAYER, alice.id());
        zayAct.set(Attributes.CONSECUTIVE_PASSES, 1);
        t.playAction(alice, "201502:burn_2_stealth_2", alice, zayyat);
        assertThat(zayAct.stealth()).isEqualTo(2);
        assertThat(zayAct.consecutivePasses()).isZero();
        t.resolveCurrentActionUnblocked();
        bobYoung.set(Attributes.INTERCEPT, 0);

        // Zelios (201504): alternate cost source rejects already in-play locations and suppressed Zelios
        Card locCard = t.game().cards().byId(CARD_HUNTING_GROUND);
        CardView locInHand = t.spawnHandCard(alice, CARD_HUNTING_GROUND);
        CardView locInPlay = t.spawnInPlayCard(alice, CARD_HUNTING_GROUND);
        CostModifier.CostContext handLocCtx = new CostModifier.CostContext(
                t.game(), locCard, locInHand, GameActionType.MASTER, null, alice, null, 0, 2, 0, 0);
        CostModifier.CostContext inPlayLocCtx = new CostModifier.CostContext(
                t.game(), locCard, locInPlay, GameActionType.USE, null, alice, null, 0, 2, 0, 0);
        assertThat(CryptCardsWtoZ.zeliosAlternateCostSource().availablePoolContribution(handLocCtx, 0))
                .isEqualTo(8);
        assertThat(CryptCardsWtoZ.zeliosAlternateCostSource().availablePoolContribution(inPlayLocCtx, 0))
                .isZero();
    }

    // =========================================================================
    // 7. P2 Batch: William Thorbecke, Xaviar, Zhara, Zubeida
    // =========================================================================

    @Test
    void p2BatchWilliamThorbeckeXaviarZharaAndZubeidaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView thorbecke = t.spawnVampire(alice, "201470", 10);
        CardView aliceImbued = t.spawnVampire(alice, "201481", 4);
        CardView xaviar = t.spawnVampire(alice, "201477", 10);
        CardView zhara = t.spawnTorporVampire(alice, "201505", 2);
        CardView zubeida = t.spawnVampire(alice, "201510", 8);
        CardView bobBig = t.spawnVampire(bob, "201468", 9); // cap 9 (> 6)

        t.game().reconcile();

        // William Thorbecke (201470): can unlock controlled Imbued in discard phase
        aliceImbued.set(Attributes.LOCKED, true);
        t.enterDiscardPhase(alice);
        assertThat(isProvidedUsable(t, thorbecke, "201470:discard_unlock_minion", alice)).isTrue();
        t.playAction(alice, "201470:discard_unlock_minion", alice, thorbecke,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceImbued));
        assertThat(aliceImbued.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(thorbecke.blood()).isEqualTo(8);

        // Xaviar (201477): strength boost respects isAnyContested() and isUsedInCombat
        CombatView xavCombat = t.startCombatAtStep(xaviar, bobBig, CombatStep.BEFORE_RANGE, alice);
        assertThat(usableActionIds(xaviar)).contains("201477:strength");
        xaviar.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(usableActionIds(xaviar)).doesNotContain("201477:strength");
        xaviar.set(Attributes.CONTESTED_IN_PLAY, false);
        t.playAction(alice, "201477:strength", xaviar, xaviar);
        assertThat(xaviar.blood()).isEqualTo(8);
        assertThat(usableActionIds(xaviar)).doesNotContain("201477:strength");
        xavCombat.enterEndOfCombat();
        t.finishCombat();

        // Zhara (201505): self-rescue costs 1 normally, 2 when contested
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(t.game(), zhara, zhara)).isEqualTo(1);
        zhara.set(Attributes.CONTESTED_IN_PLAY, true);
        assertThat(StandardMinionLifecycleActions.effectiveRescueCost(t.game(), zhara, zhara)).isEqualTo(2);
        zhara.set(Attributes.CONTESTED_IN_PLAY, false);

        // Zubeida (201510): +1 bleed when target has no ready uncontested vampire cap > 6
        t.enterMinionPhase(alice);
        bobBig.set(Attributes.CONTESTED_IN_PLAY, true);
        ActionView zubBleedContested = t.declareBleed(alice, zubeida);
        assertThat(zubBleedContested.bleedAmount()).isEqualTo(2); // 1 base + 1 Zubeida
        t.resolveCurrentActionUnblocked();

        bobBig.set(Attributes.CONTESTED_IN_PLAY, false);
        zubeida.set(Attributes.LOCKED, false);
        ActionView zubBleedUncontested = t.declareBleed(alice, zubeida);
        assertThat(zubBleedUncontested.bleedAmount()).isEqualTo(1); // blocked by ready uncontested cap 9
        t.resolveCurrentActionUnblocked();
    }

    // =========================================================================
    // 8. All 21 UNTESTED_ONLY Vanilla / Trait Cards Metadata Verification
    // =========================================================================

    @Test
    void all21PreviouslyUntestedShard20CardsHaveAccurateKrcgMetadata() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        Cards cards = t.game().cards();

        assertCard(cards, "201461", "Brujah antitribu", "5", "3", Sect.SABBAT, null, null, true, false);
        assertCard(cards, "201594", "Banu Haqim", "5", "6", Sect.CAMARILLA, Title.PRINCE, "Algiers", false, false);
        assertCard(cards, "201573", "Nosferatu", "5", "6", Sect.CAMARILLA, null, null, false, false);
        assertCard(cards, "201466", "Tzimisce", "3", "2", Sect.SABBAT, null, null, false, false);
        assertCard(cards, "201690", "Tzimisce", "5", "6", Sect.ANARCH, null, null, false, false);
        assertCard(cards, "201474", "Nosferatu", "4", "3", Sect.CAMARILLA, null, null, false, false);
        assertCard(cards, "201475", "Gangrel antitribu", "4", "2", Sect.SABBAT, null, null, false, false);
        assertCard(cards, "201479", "Gangrel antitribu", "7", "4", Sect.SABBAT, Title.PRISCUS, null, false, false);
        assertCard(cards, "201778", "Ministry", "3", "6", Sect.SABBAT, null, null, false, false);
        assertThat(cards.byId("201778").get(Card.PATH)).isEqualTo("Cathari");
        assertCard(cards, "201691", "Salubri", "4", "7", Sect.INDEPENDENT, null, null, false, false);
        assertCard(cards, "201483", "Tremere antitribu", "6", "3", Sect.SABBAT, null, null, true, false);
        assertCard(cards, "201490", "Malkavian antitribu", "3", "2", Sect.SABBAT, null, null, false, false);
        assertCard(cards, "201779", "Tremere", "2", "6", Sect.SABBAT, null, null, false, false);
        assertThat(cards.byId("201779").get(Card.PATH)).isEqualTo("Death and the Soul");
        assertCard(cards, "201494", "Tzimisce", "5", "4", Sect.SABBAT, Title.BISHOP, null, false, false);
        assertCard(cards, "201493", "Brujah", "4", "1", Sect.CAMARILLA, null, null, false, false);
        assertCard(cards, "201496", "Toreador", "3", "3", Sect.CAMARILLA, null, null, false, false);
        assertCard(cards, "201497", "Gangrel antitribu", "7", "2", Sect.SABBAT, null, null, false, false);
        assertCard(cards, "201498", "Gangrel", "6", "1", Sect.CAMARILLA, null, null, false, false);
        assertThat(cards.byId("201498").get(Card.STRENGTH)).isEqualTo("2");
        assertCard(cards, "201692", "Ravnos", "4", "7", Sect.ANARCH, null, null, false, false);
        assertCard(cards, "201780", "Lasombra", "5", "6", Sect.SABBAT, null, null, false, false);
        assertThat(cards.byId("201780").get(Card.PATH)).isEqualTo("Death and the Soul");
        assertCard(cards, "201507", "Ravnos", "2", "3", Sect.SABBAT, null, null, false, false);
    }

    private static void assertCard(
            Cards cards,
            String id,
            String clan,
            String capacity,
            String group,
            Sect sect,
            Title title,
            String city,
            boolean blackHand,
            boolean scarce) {
        Card c = cards.byId(id);
        assertThat(c).as("Card %s", id).isNotNull();
        assertThat(c.get(Card.CLAN)).isEqualTo(clan);
        assertThat(c.get(Card.CAPACITY)).isEqualTo(capacity);
        assertThat(c.get(Card.GROUP)).isEqualTo(group);
        assertThat(c.get(Card.SECT)).isEqualTo(sect.name());
        if (title != null) {
            assertThat(c.get(Card.TITLE)).isEqualTo(title.name());
        }
        if (city != null) {
            assertThat(c.get(Card.CITY)).isEqualTo(city);
        }
        assertThat("true".equalsIgnoreCase(c.get(Card.BLACK_HAND))).isEqualTo(blackHand);
        assertThat("true".equalsIgnoreCase(c.get(Card.SCARCE))).isEqualTo(scarce);
    }
}
