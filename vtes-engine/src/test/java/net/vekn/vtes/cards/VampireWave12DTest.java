package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardHelpers;
import net.vekn.vtes.cards.crypt.CryptCardsL;
import net.vekn.vtes.cards.crypt.CryptCardsMaToMar;
import net.vekn.vtes.cards.crypt.CryptCardsPtoQ;
import net.vekn.vtes.cards.crypt.CryptCardsSaToSe;
import net.vekn.vtes.cards.crypt.CryptCardsShToSz;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.effects.standard.MinionActionResolvers;
import net.vekn.vtes.effects.ReferendumModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.Title;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import net.vekn.vtes.views.PlayerView;
import net.vekn.vtes.views.ReferendumView;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Integration tests for Wave 12D Group 2 Part 2 crypt vampires (20 special-text vampires:
 * {@code 200793}, {@code 200811}, {@code 200824}, {@code 200826}, {@code 200830}, {@code 200899},
 * {@code 200913}, {@code 201520}, {@code 201094}, {@code 201136}, {@code 201137}, {@code 201143},
 * {@code 201173}, {@code 201243}, {@code 201244}, {@code 201245}, {@code 201312}, {@code 201327},
 * {@code 201359}, {@code 201378}).
 */
class VampireWave12DTest {

    private static final String VAMP_VENTRUE = "200669";        // Jan Pieterzoon (Camarilla Ventrue, cap 7)
    private static final String VAMP_MINISTRY = "200777";       // Khalil Anvari (Ministry, cap 3)
    private static final String VAMP_TREMERE_ANTI = "201182";   // Reverend Blackwood (Tremere antitribu, cap 6)
    private static final String VAMP_NOSFERATU = "200064";      // Amadeo (Nosferatu, cap 3)

    private static final String CARD_EYE_OF_HAZIMEL = "100678"; // Eye of Hazimel (Equipment)
    private static final String CARD_THE_EMBRACE = "100633";    // The Embrace (putsVampireInPlay, 2 blood)
    private static final String CARD_BASTARD_SWORD = "100139";  // Bastard Sword (Equipment, 1 pool)
    private static final String CARD_AABBT_KINDRED = "200001";  // Aabbt Kindred (Crypt vampire)
    private static final String CARD_QETU_MUMMY = "101527";     // Qetu the Evil Doer (Mummy ally, 3 pool)
    private static final String CARD_REVENANT = "101628";       // Revenant (Retainer)
    private static final String CARD_HAY_RIDE = "100899";       // Hay Ride ([san], 1 blood)
    private static final String CARD_BLOOD_DOLL = "100199";     // Blood Doll (Master)

    @Test
    void blockEscapeSearchesAndActionAbilitiesWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(alice, CARD_BLOOD_DOLL);
            t.spawnHandCard(bob, CARD_BLOOD_DOLL);
        }

        CardView krassimir = t.spawnVampire(alice, "200793", 7);
        CardView lambachAdv = t.spawnVampire(alice, "200811", 10);
        CardView leDinhTho = t.spawnVampire(alice, "200824", 5);
        CardView makarios = t.spawnVampire(alice, "200899", 8);
        CardView marciana = t.spawnVampire(alice, "200913", 2);
        CardView nefertitiAdv = t.spawnVampire(alice, "201520", 10);
        CardView qadir = t.spawnVampire(alice, "201137", 9);
        CardView regDriscoll = t.spawnVampire(alice, "201173", 8);
        CardView aliceVentrue = t.spawnVampire(alice, VAMP_VENTRUE, 7);

        CardView bobRealVentrue = t.spawnVampire(bob, "201468", 9); // Wilhelm Waldburg (Ventrue)

        CardView eyeLib = t.spawnLibraryCard(alice, CARD_EYE_OF_HAZIMEL);
        CardView aabbtCrypt = t.spawnCryptCard(alice, CARD_AABBT_KINDRED);
        CardView bobLibDraw = t.spawnLibraryCard(bob, CARD_BLOOD_DOLL);
        CardView bobHandTarget = bob.hand().getFirst();
        t.game().reconcile();

        t.enterMinionPhase(alice);

        // Krassimir (200793): cannot use [cel]; once/turn unlock and end blocked action before block resolution
        assertThat(CardRequirements.isDisciplineUsageForbidden(t.game(), krassimir, Disciplines.CELERITY)).isTrue();
        t.declareBleed(alice, krassimir);
        t.passActionImpulse(alice);
        t.declareBlock(bob, bobRealVentrue);
        t.passActionImpulseTo(alice);
        t.declareBlocked(alice);
        // Bob passes ACTION_BLOCKED reaction impulse; engine opens ACTION_BLOCKED modifier/escape window for Alice
        t.passActionImpulse(bob);
        t.playAction(alice, "200793:escape_block", krassimir, krassimir);
        assertThat(krassimir.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.game().view().currentCombat()).isEmpty();
        assertThat(t.game().view().currentAction()).isEmpty();

        // Lambach (ADV) (200811): +1 stealth search library for Eye of Hazimel & equip free; MERGED unlock after Embrace
        t.playAction(alice, "200811:search_eye_of_hazimel", lambachAdv, lambachAdv,
                CardTestHarness.Arg.of(CryptCardHelpers.SEARCH_CARD, eyeLib));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(eyeLib.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.IN_PLAY);
        assertThat(eyeLib.optionalId(Attributes.ATTACHED_TO)).contains(lambachAdv.id());

        lambachAdv.set(Attributes.MERGED, true);
        lambachAdv.set(Attributes.LOCKED, false);
        CardView embrace = t.spawnHandCard(alice, CARD_THE_EMBRACE);
        String embraceActionId = t.game().cards().byId(CARD_THE_EMBRACE)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, embraceActionId, lambachAdv, embrace);
        t.advanceActionTo(net.vekn.vtes.enums.ActionState.POST_ACTION);
        // Optional POST_ACTION unlock: Lambach stays locked until controller activates it
        assertThat(lambachAdv.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(alice, "200811:merged_post_action_unlock", alice, lambachAdv);
        assertThat(lambachAdv.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.passActionImpulse(alice);

        // Le Dinh Tho (200824): -1 stealth when hunting; +1 stealth D discard 1 card from Bob's hand & Bob draws back
        leDinhTho.set(Attributes.BLOOD, 3);
        t.playAction(alice, StandardGameActions.HUNT, leDinhTho, leDinhTho);
        assertThat(t.currentAction().stealth()).isEqualTo(0); // +1 hunt base - 1 Le Dinh Tho = 0
        t.resolveCurrentActionUnblocked();

        leDinhTho.set(Attributes.LOCKED, false);
        int bobHandSizeBefore = bob.hand().size();
        t.playAction(alice, "200824:discard_hand_card", leDinhTho, leDinhTho,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, bob));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        t.playAction(alice, "200824:choose_hand_discard", alice, leDinhTho,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobHandTarget));
        assertThat(bobHandTarget.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(bobLibDraw.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        assertThat(bob.hand()).hasSize(bobHandSizeBefore);

        // Makarios (200899): D put seduction counter on Bob's Ventrue; seduced cannot block Makarios; burn as action
        t.playAction(alice, "200899:put_seduction", makarios, makarios,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobRealVentrue));
        t.resolveCurrentActionUnblocked();
        assertThat(bobRealVentrue.optionalInteger(CryptCardsMaToMar.MAKARIOS_SEDUCTION_COUNTERS, 0))
                .isEqualTo(1);
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, makarios, bobRealVentrue)).isTrue();

        // Marciana Giovanni (200913): Independent; bleed costs +1 blood; lock during action to give non-Sabbat +1 intercept
        assertThat(marciana.optionalEnum(Attributes.SECT, Sect.class, null)).isEqualTo(Sect.INDEPENDENT);
        int marcBlood = marciana.blood();
        t.declareBleed(alice, marciana);
        t.resolveCurrentActionUnblocked();
        assertThat(marciana.blood()).isEqualTo(marcBlood - 1);

        // Nefertiti (ADV) (201520): +1 stealth search crypt for Aabbt Kindred; MERGED unlock in minion phase
        t.playAction(alice, "201520:search_aabbt_kindred", nefertitiAdv, nefertitiAdv,
                CardTestHarness.Arg.of(CryptCardHelpers.SEARCH_CARD, aabbtCrypt));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(aabbtCrypt.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);
        nefertitiAdv.set(Attributes.MERGED, true);
        assertThat(nefertitiAdv.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        t.playAction(alice, "201520:merged_unlock", alice, nefertitiAdv);
        assertThat(nefertitiAdv.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Qadir ul-Ghani (201137): +1 stealth 1-blood action changes clan to any other clan
        int qadirBlood = qadir.blood();
        t.playAction(alice, "201137:change_clan", qadir, qadir,
                CardTestHarness.Arg.of(CryptCardsPtoQ.QADIR_NEW_CLAN, "VENTRUE"));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(qadir.blood()).isEqualTo(qadirBlood - 1);
        assertThat(CardRequirements.hasClan("Ventrue").test(t.game(), qadir)).isTrue();

        // Reg Driscoll (201173): after successful equip, move equipment to another ready minion Alice controls
        CardView sword = t.spawnHandCard(alice, CARD_BASTARD_SWORD);
        String swordActionId = t.game().cards().byId(CARD_BASTARD_SWORD)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        t.playAction(alice, swordActionId, regDriscoll, sword);
        t.resolveCurrentActionUnblocked();
        assertThat(sword.optionalId(Attributes.ATTACHED_TO)).contains(regDriscoll.id());
        t.playAction(alice, "201173:move_equipment", alice, regDriscoll,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceVentrue));
        assertThat(sword.optionalId(Attributes.ATTACHED_TO)).contains(aliceVentrue.id());

        // Now Bob's turn: Bob's seduced Ventrue burns seduction counter; Marciana locks to give aliceVentrue +1 intercept
        t.enterMinionPhase(bob);
        marciana.set(Attributes.LOCKED, false);
        t.playAction(bob, "200899:burn_seduction", bobRealVentrue, makarios);
        ActionView burnSedAct = t.currentAction();
        t.advanceActionTo(net.vekn.vtes.enums.ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(alice);
        t.playAction(alice, "200913:grant_intercept", alice, marciana,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceVentrue));
        assertThat(marciana.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        int ventrueBlood = aliceVentrue.blood();
        t.playAction(alice, "200913:use_intercept", aliceVentrue, marciana);
        assertThat(aliceVentrue.blood()).isEqualTo(ventrueBlood - 1);
        assertThat(ActionModifier.blockerInterceptDelta(t.game(), burnSedAct, bobRealVentrue, aliceVentrue))
                .isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobRealVentrue.optionalInteger(CryptCardsMaToMar.MAKARIOS_SEDUCTION_COUNTERS, 0))
                .isZero();
    }

    @Test
    void phaseTriggersLifecycleAndMergedTitleWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        for (int i = 0; i < 6; i++) {
            t.spawnHandCard(alice, CARD_BLOOD_DOLL);
            t.spawnHandCard(bob, CARD_BLOOD_DOLL);
        }

        CardView leandro = t.spawnVampire(alice, "200826", 11);
        CardView lena = t.spawnVampire(alice, "200830", 3);
        CardView pariah = t.spawnVampire(alice, "201094", 6);
        CardView qufur = t.spawnVampire(alice, "201143", 7);
        CardView sarrasineAdv = t.spawnVampire(alice, "201243", 8);
        CardView saschaAdv = t.spawnVampire(alice, "201245", 8);
        CardView sutekh = t.spawnVampire(alice, "201327", 11);
        CardView aliceMinistry = t.spawnVampire(alice, VAMP_MINISTRY, 2);

        CardView bobMinion = t.spawnVampire(bob, VAMP_NOSFERATU, 3);
        t.game().reconcile();

        // Lena Rowe (200830): cannot receive any title
        lena.set(Attributes.TITLE, Title.BISHOP);
        t.pushAndHandle(Events.checkGameState());
        assertThat(lena.optionalString(Attributes.TITLE)).isEmpty();

        // Sarrasine (ADV) (201243) [MERGED]: unlock phase put 1 corruption counter on prey's minion
        // Sutekh (201327): unlock phase move 1 blood between Sutekh & another Ministry
        sarrasineAdv.set(Attributes.MERGED, true);
        t.enterUnlockPhase(alice);
        t.playAction(alice, "201243:merged_unlock_corruption", alice, sarrasineAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinion));
        assertThat(MinionActionResolvers.corruptionCounters(bobMinion, alice.id())).isEqualTo(1);

        int sutBlood = sutekh.blood();
        int minBlood = aliceMinistry.blood();
        t.playAction(alice, "201327:unlock_move_blood", alice, sutekh,
                CardTestHarness.Arg.of(CryptCardsShToSz.SUTEKH_DIRECTION, "from_sutekh"),
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, aliceMinistry));
        assertThat(sutekh.blood()).isEqualTo(sutBlood - 1);
        assertThat(aliceMinistry.blood()).isEqualTo(minBlood + 1);

        // Pariah (201094): master phase discard master card; cannot take undirected non-hunt; D enter combat
        t.enterMasterPhase(alice, 1);
        CardView masterToDiscard = alice.hand().getFirst();
        t.playAction(alice, "201094:master_phase_upkeep", alice, pariah,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, masterToDiscard));
        assertThat(masterToDiscard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(pariah.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        t.enterMinionPhase(alice);
        // Pariah D enter combat with any minion
        t.playAction(alice, "201094:enter_combat", pariah, pariah,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinion));
        t.resolveCurrentActionUnblocked();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Check Sutekh (201327): +1 pool after any successful recruit of a mummy ally (Qetu 101527)
        CardView qetuCard = t.spawnHandCard(alice, CARD_QETU_MUMMY);
        String qetuActionId = t.game().cards().byId(CARD_QETU_MUMMY)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        int alicePoolBeforeQetu = alice.pool();
        t.playAction(alice, qetuActionId, aliceMinistry, qetuCard);
        t.resolveCurrentActionUnblocked();
        // Qetu costs 3 pool, Sutekh grants +1 pool -> net -2 pool
        assertThat(alice.pool()).isEqualTo(alicePoolBeforeQetu - 2);

        // Qufur am-Heru (201143): burned from play -> return from ash heap to uncontrolled in next influence phase
        qufur.burn();
        t.pushAndHandle(Events.checkGameState());
        assertThat(qufur.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(qufur.optionalBoolean(Attributes.QUFUR_RETURN_PENDING, false)).isTrue();
        t.enterPhase(alice, Phase.INFLUENCE);
        t.playAction(alice, "201143:return_to_uncontrolled", alice, qufur);
        assertThat(qufur.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.UNCONTROLLED);
        assertThat(qufur.blood()).isZero();

        // Leandro (200826): Bob's unlock phase prompts burn 1 pool or lose transfers next influence phase
        t.enterUnlockPhase(bob);
        assertThat(bob.optionalBoolean(CryptCardsL.LEANDRO_CHOICE_PENDING, false)).isTrue();
        t.playAction(bob, "200826:unlock_choice", bob, leandro,
                CardTestHarness.Arg.of(CryptCardsL.LEANDRO_CHOICE, "lose_transfers"));
        assertThat(bob.optionalBoolean(CryptCardsL.LEANDRO_LOSE_TRANSFERS, false)).isTrue();
        t.enterPhase(bob, Phase.INFLUENCE);
        assertThat(bob.transfers()).isZero();

        // Sascha Vykos (ADV) (201245): draw 1 card after Bob plays a master; [MERGED] Sabbat Cardinal (+1 vote)
        while (alice.hand().size() < alice.handSize()) {
            t.spawnHandCard(alice, CARD_BLOOD_DOLL);
        }
        CardView aliceLibDraw = t.spawnLibraryCard(alice, CARD_BLOOD_DOLL);
        t.enterMasterPhase(bob, 1);
        CardView bobMaster = bob.hand().getFirst();
        t.playMaster(bob, bobMaster, CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMinion));
        assertThat(saschaAdv.optionalInteger(CryptCardsSaToSe.SASCHA_ADV_DRAW_COUNT, 0)).isEqualTo(1);
        t.playAction(alice, "201245:draw_after_master", alice, saschaAdv);
        assertThat(aliceLibDraw.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.HAND);
        t.discardDownToHandSize(alice, aliceLibDraw);

        assertThat(CardRequirements.hasTitle(Title.CARDINAL).test(t.game(), saschaAdv)).isFalse();
        saschaAdv.set(Attributes.MERGED, true);
        assertThat(CardRequirements.hasTitle(Title.CARDINAL).test(t.game(), saschaAdv)).isTrue();
        assertThat(saschaAdv.enumValue(Attributes.TITLE, Title.class).value()).isEqualTo(Title.CARDINAL);
        assertThat(saschaAdv.enumValue(Attributes.TITLE, Title.class).value().votes()).isEqualTo(3);

        // Pariah cannot take undirected actions other than hunting (validateActionAnnouncement rejects)
        t.enterMinionPhase(alice);
        pariah.set(Attributes.LOCKED, false);
        CardView swordForPariah = t.spawnHandCard(alice, CARD_BASTARD_SWORD);
        String swordActId = t.game().cards().byId(CARD_BASTARD_SWORD)
                .gameActions(t.game()).findFirst().orElseThrow().id();
        assertThatThrownBy(() -> t.playAction(alice, swordActId, pariah, swordForPariah))
                .hasMessageContaining("Pariah cannot take undirected actions");
    }

    @Test
    void combatPressRetainerSuppressionAndCostModifierWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        PlayerView alice = t.alice();
        PlayerView bob = t.bob();

        CardView pugfar = t.spawnVampire(alice, "201136", 5);
        CardView aliceTremereAnti = t.spawnVampire(alice, VAMP_TREMERE_ANTI, 6);
        CardView sascha = t.spawnVampire(alice, "201244", 8);
        CardView stanislava = t.spawnVampire(alice, "201312", 11);
        CardView terry = t.spawnVampire(alice, "201359", 5);
        CardView tom = t.spawnVampire(alice, "201378", 3);

        CardView bobVamp = t.spawnVampire(bob, VAMP_NOSFERATU, 3);
        CardView bobAlly = t.spawnAlly(bob, CARD_QETU_MUMMY, 3);
        CardView bobRetainer = t.attachInPlayCard(bob, bobVamp, CARD_REVENANT);
        t.game().reconcile();

        // Pugfar (201136): Flight; burn 1 blood to give controlled Tremere antitribu a press
        assertThat(CardRequirements.hasDiscipline(Disciplines.FLIGHT).test(t.game(), pugfar)).isTrue();
        CombatView tremCombat = t.startStandaloneCombat(aliceTremereAnti, bobVamp);
        tremCombat.set(Attributes.COMBAT_STEP, CombatStep.PRESS);
        tremCombat.set(Attributes.IMPULSE_PLAYER, alice.id());
        int pugBlood = pugfar.blood();
        t.playAction(alice, "201136:grant_press", aliceTremereAnti, pugfar);
        assertThat(pugfar.blood()).isEqualTo(pugBlood - 1);
        tremCombat.enterEndOfCombat();
        t.finishCombat();

        // Terry (201359): once/combat burn 1 blood for a press (innate CombatEffect PressGrant)
        CombatView terryCombat = t.startStandaloneCombat(terry, bobVamp);
        terryCombat.set(Attributes.COMBAT_STEP, CombatStep.PRESS);
        terryCombat.set(Attributes.IMPULSE_PLAYER, alice.id());
        int terryBlood = terry.blood();
        t.pressFromEffect(alice, "201359:combat", "201359:press", net.vekn.vtes.enums.PressDirection.CONTINUE);
        assertThat(terry.blood()).isEqualTo(terryBlood - 1);
        terryCombat.enterEndOfCombat();
        t.finishCombat();

        // Stanislava (201312): allies cannot block her; retainers on opposing combatant lose abilities
        assertThat(ActionModifier.isBlockingForbidden(t.game(), null, stanislava, bobAlly)).isTrue();
        CombatView stanCombat = t.startStandaloneCombat(stanislava, bobVamp);
        assertThat(net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(t.game(), bobRetainer)).isTrue();
        stanCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(net.vekn.vtes.effects.CombatModifier.isPermanentSuppressed(t.game(), bobRetainer)).isFalse();

        // Sascha Vykos (201244): after opposing vampire in combat goes to torpor, +2 hand size until EOT
        CombatView saschaCombat = t.startStandaloneCombat(sascha, bobVamp);
        bobVamp.moveTo(Region.TORPOR);
        bobVamp.set(Attributes.LOCKED, true);
        saschaCombat.enterEndOfCombat();
        t.finishCombat();
        assertThat(sascha.optionalBoolean(CryptCardsSaToSe.SASCHA_HAND_SIZE_READY, false)).isTrue();
        int baseHandSize = alice.handSize();
        t.playAction(alice, "201244:torpor_hand_size", alice, sascha);
        assertThat(alice.handSize()).isEqualTo(baseHandSize + 2);
        t.game().view().set(Attributes.ACTIVE_PLAYER, alice.id());
        t.game().view().setPhase(Phase.DISCARD);
        t.game().view().setPhase(Phase.UNLOCK);
        t.game().handleAllEvents();
        assertThat(alice.handSize()).isEqualTo(baseHandSize);

        // Tom (201378): cards requiring [san] cost +1 blood
        Card hayRide = t.game().cards().byId(CARD_HAY_RIDE);
        Card swordCard = t.game().cards().byId(CARD_BASTARD_SWORD);
        var sanCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), hayRide, null, GameActionType.MODIFIER, tom, alice, null, 1, 0, 0, 0));
        assertThat(sanCost.bloodCost()).isEqualTo(2);
        var nonSanCost = CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), swordCard, null, GameActionType.ACTION, tom, alice, null, 0, 1, 0, 0));
        assertThat(nonSanCost.bloodCost()).isZero();
    }
}
