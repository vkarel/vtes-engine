package net.vekn.vtes.cards;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.effects.ActionModifier;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.StrikeKind;
import net.vekn.vtes.events.Events;
import net.vekn.vtes.views.ActionView;
import net.vekn.vtes.views.Attributes;
import net.vekn.vtes.views.CardView;
import net.vekn.vtes.views.CombatView;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration tests for Wave 9A Group 5 crypt vampires (20 special-text Group 5 vampires:
 * {@code 200005}, {@code 200027}, {@code 200028}, {@code 200038}, {@code 200080}, {@code 200105},
 * {@code 200131}, {@code 200142}, {@code 200145}, {@code 200146}, {@code 200226}, {@code 200246},
 * {@code 201513}, {@code 200270}, {@code 200278}, {@code 200279}, {@code 200321}, {@code 200322},
 * {@code 200344}, {@code 200460}).
 */
class VampireWave9ATest {

    private static final String ALLY_MUMMY = "101527";          // Qetu the Evil Doer (Mummy)
    private static final String ALLY_WEREWOLF = "101602";       // Renegade Garou (Werewolf)
    private static final String CARD_MAGNUM = "100001";         // .44 Magnum (Equipment, 2 pool)
    private static final String CARD_FLAMETHROWER = "100742";   // Flamethrower (Equipment, 4 pool)
    private static final String CARD_LOCATION = "100037";       // Alamut (Location, 2 pool)
    private static final String CARD_GEHENNA = "100011";        // Absimiliard's Army (Gehenna Event)
    private static final String CARD_THA_COMBAT = "101588";     // Rego Motum ([tha] Combat)
    private static final String CARD_CEL_COMBAT = "100744";     // Flash ([cel] Combat, DETERMINE_RANGE)
    private static final String CARD_POLITICAL = "101053";      // Kine Resources Contested
    private static final String VAMP_CAM_CAP5 = "200105";       // Anne-Marie (Camarilla, cap 5)
    private static final String VAMP_CAM_CAP8 = "200131";       // Ariadne (Camarilla, cap 8)
    private static final String VAMP_TB_1 = "200891";           // Lydia (True Brujah)
    private static final String VAMP_TB_2 = "200988";           // Mikael Birkholm (True Brujah)
    private static final String VAMP_TB_3 = "201274";           // Shalmath (True Brujah)

    @Test
    void abdelsobekAimeryAisataAndAlMuntathirWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView abdel = t.spawnVampire(t.alice(), "200005", 5);
        CardView mummy = t.spawnAlly(t.alice(), ALLY_MUMMY, 3);
        mummy.set(Attributes.LOCKED, true);
        CardView aimery = t.spawnVampire(t.alice(), "200027", 7);
        CardView aisata = t.spawnVampire(t.alice(), "200028", 7);
        CardView alMuntathir = t.spawnVampire(t.alice(), "200038", 8);
        CardView youngCam = t.spawnVampire(t.bob(), VAMP_CAM_CAP5, 5);
        CardView olderCam = t.spawnVampire(t.bob(), VAMP_CAM_CAP8, 8);
        CardView libCard1 = t.spawnLibraryCard(t.alice(), CARD_LOCATION);
        CardView libCard2 = t.spawnLibraryCard(t.alice(), CARD_MAGNUM);
        for (int i = 0; i < 7; i++) {
            t.spawnHandCard(t.alice(), CARD_LOCATION);
        }
        t.game().reconcile();

        // Aisata Swanou: during master phase, draw 1 card and move 1 hand card to top of library
        t.enterMasterPhase(t.alice(), 1);
        int handBefore = t.alice().hand().size();
        t.playAction(t.alice(), "200028:master_draw", t.alice(), aisata);
        assertThat(t.alice().hand().size()).isEqualTo(handBefore + 1);
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.playAction(t.alice(), "200028:master_return", t.alice(), aisata,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, libCard1),
                CardTestHarness.Arg.of(Attributes.OPTION, "TOP_OF_LIBRARY"));
        assertThat(t.alice().hand().size()).isEqualTo(handBefore);
        assertThat(t.alice().library().getFirst().id()).isEqualTo(libCard1.id());
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();
        assertThat(libCard2.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.LIBRARY);

        // Abdelsobek: unlock controlled mummy as a +1 stealth action
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "200005:unlock_vampire_or_mummy", abdel, abdel,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, mummy));
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(mummy.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Aimery Methuin: younger Camarilla gets -1 intercept (-1 vs cap 5), older Camarilla gets 0 (cap 8)
        ActionView aimeryBleed = t.declareBleed(t.alice(), aimery);
        assertThat(ActionModifier.actorInterceptDelta(t.game(), aimeryBleed, aimery, youngCam)).isEqualTo(-1);
        assertThat(ActionModifier.actorInterceptDelta(t.game(), aimeryBleed, aimery, olderCam)).isEqualTo(0);
        t.resolveCurrentActionUnblocked();

        // Al-Muntathir: cannot use [cel] cards; burns if controller controls 4+ True Brujah
        assertThat(CardRequirements.vampireWith("cel").test(t.game(), alMuntathir)).isFalse();
        t.spawnVampire(t.alice(), VAMP_TB_1, 5);
        t.spawnVampire(t.alice(), VAMP_TB_2, 5);
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(alMuntathir.isInPlay()).isTrue();
        t.spawnVampire(t.alice(), VAMP_TB_3, 5);
        t.game().queue().push(Events.checkGameState());
        t.game().handleAllEvents();
        assertThat(alMuntathir.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
    }

    @Test
    void andreAnneMarieAriadneArtMorganAndBulscuWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView andre = t.spawnVampire(t.alice(), "200080", 3);
        CardView anneMarie = t.spawnVampire(t.alice(), "200105", 5);
        CardView ariadne = t.spawnVampire(t.alice(), "200131", 8);
        CardView art = t.spawnVampire(t.alice(), "200142", 8);
        CardView bulscu = t.spawnVampire(t.alice(), "200226", 8);
        CardView werewolf = t.spawnAlly(t.alice(), ALLY_WEREWOLF, 5);
        werewolf.set(Attributes.LOCKED, true);
        CardView bobTorpor = t.spawnTorporVampire(t.bob(), VAMP_TB_1, 0);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_LOCATION);
        CardView bobCheapEquip = t.attachInPlayCard(t.bob(), bobTorpor, CARD_MAGNUM);
        CardView bobExpEquip = t.attachInPlayCard(t.bob(), bobTorpor, CARD_FLAMETHROWER);
        t.game().reconcile();

        // Anne-Marie Bourgeois: equipment costs -1 pool (Magnum 2 -> 1), other vampires pay 2
        Card magnum = t.game().cards().byId(CARD_MAGNUM);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), magnum, null, GameActionType.ACTION, anneMarie, t.alice(), null, 0, 2, 0, 0)).poolCost())
                .isEqualTo(1);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), magnum, null, GameActionType.ACTION, andre, t.alice(), null, 0, 2, 0, 0)).poolCost())
                .isEqualTo(2);

        // Ariadne: +1 hunt (2 blood) and blood hunts cannot be called on Ariadne
        assertThat(ariadne.booleanValue(Attributes.CANNOT_CALL_BLOOD_HUNT, false).value()).isTrue();
        ariadne.set(Attributes.BLOOD, 4);
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), StandardGameActions.HUNT, ariadne, null);
        t.resolveCurrentActionUnblocked();
        assertThat(ariadne.blood()).isEqualTo(6);

        // Art Morgan: unlock controlled werewolf during minion phase
        t.playAction(t.alice(), "200142:unlock_werewolf", t.alice(), art,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, werewolf));
        assertThat(werewolf.optionalBoolean(Attributes.LOCKED, false)).isFalse();

        // Andre LeRoux: reduce Anne-Marie's successful bleed (1 -> 0) to give Andre +2 bleed (1 -> 3)
        int bobPoolBefore = t.bob().pool();
        t.declareBleed(t.alice(), anneMarie);
        t.advanceActionTo(ActionState.BLOCKS_DECLINED);
        t.playAction(t.alice(), "200080:bleed_boost", t.alice(), andre);
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore);
        assertThat(andre.integerValue(Attributes.BLEED_AMOUNT, 1).value()).isEqualTo(3);

        // Bulscu: cannot steal without Edge; with Edge steals <=3-cost equip, not 4-cost Flamethrower
        assertThat(t.game().cards().byId("200226").gameActions(t.game()).findFirst().orElseThrow()
                .isUsable(t.game(), bulscu, bulscu)).isFalse();
        t.game().view().set(Attributes.EDGE_HOLDER, t.alice().id());
        t.playAction(t.alice(), "200226:steal_loc_or_equip", bulscu, bulscu,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobCheapEquip));
        t.resolveCurrentActionUnblocked();
        assertThat(bobCheapEquip.controllerId()).isEqualTo(t.alice().id());
        assertThat(bobCheapEquip.optionalId(Attributes.ATTACHED_TO)).contains(bulscu.id());
        assertThat(bobLoc.controllerId()).isEqualTo(t.bob().id());
        assertThat(bobExpEquip.controllerId()).isEqualTo(t.bob().id());
    }

    @Test
    void asgureshAshHarrisonCharlesDelmareAndFedericoCombatWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView asguresh = t.spawnVampire(t.alice(), "200145", 6);
        CardView ash = t.spawnVampire(t.alice(), "200146", 7);
        CardView charles = t.spawnVampire(t.alice(), "201513", 8);
        CardView federico = t.spawnVampire(t.alice(), "200460", 7);
        CardView bobVamp = t.spawnVampire(t.bob(), VAMP_CAM_CAP5, 5);
        CardView bobCelCard = t.spawnHandCard(t.bob(), CARD_CEL_COMBAT);
        t.game().reconcile();

        // Asguresh: cancel opposing combat card (Flash) in CANCEL_WINDOW without cost paid
        int bobBloodBeforeCancel = bobVamp.blood();
        t.startCombatAtStep(asguresh, bobVamp, CombatStep.DETERMINE_RANGE, t.bob());
        t.chooseAction(t.bob(), bobCelCard.card().gameActionIds().getFirst(), bobVamp, bobCelCard);
        t.playAction(t.alice(), "200145:cancel_combat_card", t.alice(), asguresh);
        t.passCancelWindow();
        assertThat(bobCelCard.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);
        assertThat(bobVamp.blood()).isEqualTo(bobBloodBeforeCancel);
        t.resolveHandStrikeCombat();

        // Ash Harrison: at long range, strike for 1R aggravated damage (sends bobVamp to torpor!)
        CombatView ashCombat = t.startCombatAtStep(ash, bobVamp, CombatStep.CHOOSE_STRIKES, t.alice());
        ashCombat.set(Attributes.COMBAT_RANGE, CombatRange.LONG);
        t.chooseCardStrike(t.alice(), StrikeKind.SPECIAL, ash, "200146:1r_agg");
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
        assertThat(bobVamp.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.TORPOR);

        // Charles Delmare: 1 optional press each combat (continue into round 2)
        bobVamp.set(Attributes.REGION, Region.READY);
        bobVamp.set(Attributes.BLOOD, 8);
        CombatView charlesCombat = t.startCombatAtStep(charles, bobVamp, CombatStep.PRESS, t.alice());
        t.pressFromEffect(t.alice(), "201513:combat", "201513:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(charlesCombat.round()).isEqualTo(2);
        t.resolveHandStrikeCombat();

        // Federico di Padua: 1 optional maneuver on round 1 only
        CombatView fedCombat = t.startCombatAtStep(federico, bobVamp, CombatStep.DETERMINE_RANGE, t.alice());
        t.maneuverFromCard(t.alice(), federico, "200460", "200460:maneuver", CombatRange.LONG);
        t.passCombatImpulse(t.bob());
        t.passCombatImpulse(t.alice());
        assertThat(fedCombat.range()).isEqualTo(CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrike(t.bob(), StrikeKind.NONE);
        t.finishCombat();
    }

    @Test
    void carmenChaviClaudioBaseAndAdvDarkSelinaDarleneAndDiegoWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView carmen = t.spawnVampire(t.alice(), "200246", 5);
        CardView chavi = t.spawnVampire(t.alice(), "200270", 7);
        CardView claudio = t.spawnVampire(t.alice(), "200278", 9);
        CardView claudioAdv = t.spawnVampire(t.bob(), "200279", 9);
        CardView darkSelina = t.spawnVampire(t.alice(), "200321", 9);
        CardView darlene = t.spawnVampire(t.alice(), "200322", 2);
        CardView diego = t.spawnVampire(t.alice(), "200344", 8);
        CardView equipInHand = t.spawnHandCard(t.alice(), CARD_MAGNUM);
        CardView polInHand = t.spawnHandCard(t.alice(), CARD_POLITICAL);
        CardView thaCardInHand = t.spawnHandCard(t.bob(), CARD_THA_COMBAT);
        CardView bobLoc = t.spawnInPlayCard(t.bob(), CARD_LOCATION);
        t.game().reconcile();

        // Chavi Oraczko: +1 hand size while ready (7 -> 8)
        assertThat(t.alice().effectiveHandSize()).isEqualTo(8);

        // Claudio Severino (base): mandatory unlock-phase 1 pool burn when no Gehenna is in play
        int alicePoolBefore = t.alice().pool();
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isTrue();
        t.playAction(t.alice(), "200278:unlock_burn_pool", t.alice(), claudio);
        assertThat(t.alice().pool()).isEqualTo(alicePoolBefore - 1);
        // When a Gehenna card is in play, Claudio's unlock burn is not required
        t.spawnInPlayCard(t.bob(), CARD_GEHENNA);
        t.enterUnlockPhase(t.alice());
        assertThat(t.game().view().hasMandatoryGameActions()).isFalse();

        // Claudio Severino (base): opposing vampire's combat cards cost +1 blood
        t.startStandaloneCombat(claudio, claudioAdv);
        Card thaCombat = t.game().cards().byId(CARD_THA_COMBAT);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), thaCombat, null, GameActionType.COMBAT, claudioAdv, t.bob(), null, 0, 0, 0, 0)).bloodCost())
                .isEqualTo(1);
        t.resolveHandStrikeCombat();

        // Darlene Killian: allies and retainers cost +1 blood
        Card allyCard = t.game().cards().byId(ALLY_MUMMY);
        assertThat(CardCostCalculator.effectiveCost(new CostModifier.CostContext(
                t.game(), allyCard, null, GameActionType.ACTION, darlene, t.alice(), null, 0, 3, 0, 0)).bloodCost())
                .isEqualTo(1);

        // Carmen (Sabbat): non-Camarilla vampire you control gets +1 stealth on equip actions (.44 Magnum base 1 + 1 = 2)
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), equipInHand.card().gameActionIds().getFirst(), carmen, equipInHand);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();

        // Dark Selina: +1 stealth during political actions (base 1 + 1 = 2)
        t.playAction(t.alice(), polInHand.card().gameActionIds().getFirst(), darkSelina, polInHand);
        assertThat(t.game().view().currentAction().orElseThrow().stealth()).isEqualTo(2);
        t.resolveCurrentActionUnblocked();
        t.resolveReferendumFor(t.alice(), darkSelina);

        // Chavi Oraczko: burn 1 blood for +1 stealth during an action (when a block is declared)
        int chaviBlood = chavi.blood();
        ActionView chaviBleed = t.declareBleed(t.alice(), chavi);
        t.passActionImpulse(t.alice());
        t.declareBlock(t.bob(), claudioAdv);
        t.passActionImpulse(t.bob());
        t.playAction(t.alice(), "200270:burn_stealth", chavi, chavi);
        assertThat(chavi.blood()).isEqualTo(chaviBlood - 1);
        assertThat(chaviBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();

        // Diego Giovanni: burn opponent's location as a Ⓓ action costing 2 blood
        int diegoBlood = diego.blood();
        t.playAction(t.alice(), "200344:burn_location", diego, diego,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, bobLoc));
        t.resolveCurrentActionUnblocked();
        assertThat(diego.blood()).isEqualTo(diegoBlood - 2);
        assertThat(bobLoc.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        // Claudio Severino (ADV): discard [tha] card in discard phase for +1 pool; [MERGED] +1 stealth
        int bobPoolBefore = t.bob().pool();
        t.enterDiscardPhase(t.bob());
        t.playAction(t.bob(), "200279:discard_tha_pool", t.bob(), claudioAdv,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, thaCardInHand));
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore + 1);
        assertThat(thaCardInHand.optionalEnum(Attributes.REGION, Region.class, null)).isEqualTo(Region.ASH_HEAP);

        claudioAdv.set(Attributes.MERGED, true);
        claudio.set(Attributes.LOCKED, false);
        t.enterMinionPhase(t.bob());
        int advBlood = claudioAdv.blood();
        ActionView advBleed = t.declareBleed(t.bob(), claudioAdv);
        t.passActionImpulse(t.bob());
        t.declareBlock(t.alice(), claudio);
        t.passActionImpulse(t.alice());
        t.playAction(t.bob(), "200279:merged_stealth", claudioAdv, claudioAdv);
        assertThat(claudioAdv.blood()).isEqualTo(advBlood - 1);
        assertThat(advBleed.stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
    }
}
