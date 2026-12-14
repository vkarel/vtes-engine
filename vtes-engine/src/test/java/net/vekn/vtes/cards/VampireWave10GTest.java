package net.vekn.vtes.cards;

import net.vekn.vtes.cards.crypt.CryptCardsMaToMar;
import net.vekn.vtes.cards.crypt.CryptCardsPtoQ;

import net.vekn.vtes.effects.CardCostCalculator;
import net.vekn.vtes.effects.CostModifier;
import net.vekn.vtes.effects.combat.DamagePacket;
import net.vekn.vtes.effects.standard.StandardGameActions;
import net.vekn.vtes.enums.ActionState;
import net.vekn.vtes.enums.CombatRange;
import net.vekn.vtes.enums.CombatStep;
import net.vekn.vtes.enums.DamageSourceKind;
import net.vekn.vtes.enums.DamageType;
import net.vekn.vtes.enums.GameActionType;
import net.vekn.vtes.enums.Phase;
import net.vekn.vtes.enums.PressDirection;
import net.vekn.vtes.enums.ReferendumState;
import net.vekn.vtes.enums.Region;
import net.vekn.vtes.enums.Sect;
import net.vekn.vtes.enums.StrikeKind;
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
 * Integration tests for Wave 10G Group 3 crypt vampires (18 special-text Group 3 vampires:
 * {@code 200439}, {@code 200500}, {@code 200504}, {@code 200564}, {@code 200667}, {@code 200757},
 * {@code 200798}, {@code 201622}, {@code 201343}, {@code 200840}, {@code 200868}, {@code 200935},
 * {@code 200939}, {@code 201144}, {@code 201239}, {@code 201261}, {@code 201393}, {@code 201454}).
 */
class VampireWave10GTest {

    private static final String CARD_ALIA = "100039";             // Alia, God's Messenger (Ally)
    private static final String CARD_ARSON = "100094";            // Arson (D action targeting location)
    private static final String CARD_BARRENS = "100135";          // The Barrens (Location)
    private static final String CARD_BLOOD_DOLL = "100199";       // Blood Doll (Master)
    private static final String CARD_VIS_MOD = "100412";          // Conscripted Statue ([vis] Action Modifier)
    private static final String CARD_OUTCAST_MAGE = "101337";     // Outcast Mage (Mage Ally)
    private static final String CARD_WEREWOLF_PACK = "102174";    // Werewolf Pack (Werewolf Ally)
    private static final String VAMP_CAM_SMALL = "200080";        // Andre LeRoux (Camarilla, cap 3)
    private static final String VAMP_SABBAT = "200246";           // Carmen (Sabbat, cap 5)
    private static final String VAMP_MINISTRY = "200414";         // Elizabeth Dimitros (Ministry)
    private static final String VAMP_PRINCE = "200753";           // Karen Suadela (Camarilla Prince, 2 votes)

    @Test
    void etiennePerfidioGeninaHannaJalanAndKarshWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView etienne = t.spawnVampire(t.alice(), "200439", 8);
        CardView perfidio = t.spawnVampire(t.alice(), "200500", 5);
        CardView genina = t.spawnVampire(t.alice(), "200504", 8);
        CardView hanna = t.spawnVampire(t.alice(), "200564", 2);
        CardView jalan = t.spawnVampire(t.alice(), "200667", 9);
        CardView karsh = t.spawnVampire(t.alice(), "200757", 10);
        CardView aliceBarrens = t.spawnInPlayCard(t.alice(), CARD_BARRENS);

        CardView bobMinistry = t.spawnVampire(t.bob(), VAMP_MINISTRY, 5);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView bobPrince = t.spawnVampire(t.bob(), VAMP_PRINCE, 7);
        CardView bobTorpor = t.spawnVampire(t.bob(), VAMP_CAM_SMALL, 0);
        bobTorpor.moveTo(Region.TORPOR);
        CardView bobArson = t.spawnHandCard(t.bob(), CARD_ARSON);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Étienne Fauberge (200439): hand strikes are aggravated in combat with Ministry (normal vs non-Baali/Ministry)
        CombatView etVsMin = t.startStandaloneCombat(etienne, bobMinistry);
        assertThat(etVsMin.handStrikeDamageType(etienne.id())).isEqualTo(DamageType.AGGRAVATED);
        etVsMin.enterEndOfCombat();
        t.finishCombat();

        CombatView etVsSab = t.startStandaloneCombat(etienne, bobSabbat);
        assertThat(etVsSab.handStrikeDamageType(etienne.id())).isEqualTo(DamageType.NORMAL);
        etVsSab.enterEndOfCombat();
        t.finishCombat();

        // Hanna Redmonds (200564): older opposing vampire (bobSabbat cap 5 > 2) gets 1 optional maneuver OR press on round 1
        CombatView hannaCombat = t.startCombatAtStep(hanna, bobSabbat, CombatStep.DETERMINE_RANGE, t.alice());
        t.passCombatImpulse(t.alice());
        t.maneuver(t.bob(), t.findCombatEffect("200564:combat").id(), "200564:maneuver", CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(hannaCombat.range()).isEqualTo(CombatRange.LONG);
        hannaCombat.enterEndOfCombat();
        t.finishCombat();

        // Jalan-Aajav (200667): once/round burn 1 blood to treat agg damage as normal + 1 optional press each combat
        CombatView jalanCombat = t.startStandaloneCombat(jalan, bobSabbat);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        int jalanBefore = jalan.blood();
        assertThat(isProvidedUsable(t, jalan, "200667:agg_as_normal", t.alice())).isTrue();
        t.playAction(t.alice(), "200667:agg_as_normal", t.alice(), jalan);
        assertThat(jalan.blood()).isEqualTo(jalanBefore - 1);
        assertThat(isProvidedUsable(t, jalan, "200667:agg_as_normal", t.alice())).isFalse();
        // Verify aggravated damage resolves as normal (Jalan stays READY instead of going to TORPOR!)
        jalanCombat.addPendingDamagePacket(DamagePacket.builder()
                .packetId(jalanCombat.nextDamageSequence())
                .targetMinionId(jalan.id())
                .sourceKind(DamageSourceKind.MINION)
                .sourceEntityId(bobSabbat.id())
                .damageType(DamageType.AGGRAVATED)
                .initialAmount(2)
                .build());
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.advanceCombatTo(CombatStep.PRESS);
        assertThat(jalan.region()).isEqualTo(Region.READY);
        t.pressFromEffect(t.alice(), "200667:combat", "200667:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(jalanCombat.round()).isEqualTo(2);
        jalanCombat.enterEndOfCombat();
        t.finishCombat();

        // Karsh (200757): D enter combat with locked opponent non-Camarilla vampire (bobSabbat) + once/round agg->normal
        bobSabbat.set(Attributes.BLOOD, 5);
        bobSabbat.set(Attributes.LOCKED, true);
        t.playAction(t.alice(), "200757:enter_combat_locked", karsh, karsh,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSabbat));
        t.resolveCurrentActionUnblocked();
        CombatView karshCombat = t.currentCombat();
        assertThat(karshCombat).isNotNull();
        assertThat(isProvidedUsable(t, karsh, "200757:agg_as_normal", t.alice())).isTrue();
        t.playAction(t.alice(), "200757:agg_as_normal", t.alice(), karsh);
        assertThat(isProvidedUsable(t, karsh, "200757:agg_as_normal", t.alice())).isFalse();
        karshCombat.enterEndOfCombat();
        t.finishCombat();

        // Genina, The Red Poet (200504): +1 stealth on diablerie; passed Blood Hunt sends Genina to TORPOR instead of burning!
        t.playAction(t.alice(), StandardGameActions.DIABLERIE, genina, genina,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobTorpor));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        ReferendumView bhRef = t.currentReferendum();
        assertThat(bhRef).isNotNull();
        t.passCancelWindow();
        t.advanceReferendumTo(ReferendumState.POLLING);
        t.passReferendumImpulse(t.alice());
        t.castVotes(t.bob(), bobPrince, VoteSide.FOR, 2);
        t.passReferendumImpulse(t.bob());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.alice());
        t.passReferendumImpulse(t.bob());
        assertThat(genina.region()).isEqualTo(Region.TORPOR);

        // Bob's turn: General Perfidio Díos (200500) burns 1 blood to unlock against Arson targeting Alice's Barrens;
        // Étienne Fauberge (200439) makes directed action targeting him cost +1 blood!
        t.enterMinionPhase(t.bob());
        perfidio.set(Attributes.LOCKED, true);
        t.playFirstUsableAction(t.bob(), bobMinistry, bobArson,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, aliceBarrens));
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        int perfBefore = perfidio.blood();
        assertThat(isProvidedUsable(t, perfidio, "200500:unlock_block_location", t.alice())).isTrue();
        t.playAction(t.alice(), "200500:unlock_block_location", t.alice(), perfidio);
        assertThat(perfidio.blood()).isEqualTo(perfBefore - 1);
        assertThat(perfidio.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(t.currentAction().blockingMinionId()).contains(perfidio.id());
        t.resolveCurrentActionUnblocked();
        if (t.game().view().currentCombat().isPresent()) {
            t.currentCombat().enterEndOfCombat();
            t.finishCombat();
        }

        // Directed action targeting Étienne costs +1 blood (test using Bob's Karsh-like action or Ignazio/Yitzak)
        CardView bobYitzak = t.spawnVampire(t.bob(), "201487", 5);
        etienne.set(Attributes.CAPACITY, 6); // make Etienne younger so Yitzak can target him
        t.game().reconcile();
        int yitzakBefore = bobYitzak.blood();
        t.playAction(t.bob(), "201487:lock_younger", bobYitzak, bobYitzak,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, etienne));
        t.resolveCurrentActionUnblocked();
        assertThat(bobYitzak.blood()).isEqualTo(yitzakBefore - 1);
    }

    @Test
    void kyokoLenTarbabyLisandroLucasMarisAndMarlenaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView kyoko = t.spawnVampire(t.alice(), "200798", 3);
        CardView len = t.spawnVampire(t.alice(), "201622", 8);
        CardView tarbaby = t.spawnVampire(t.alice(), "201343", 8);
        CardView lisandro = t.spawnVampire(t.alice(), "200840", 9);
        CardView maris = t.spawnVampire(t.alice(), "200935", 9);
        CardView marlena = t.spawnVampire(t.alice(), "200939", 5);

        CardView lucas = t.spawnVampire(t.bob(), "200868", 10);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        CardView alia1 = t.spawnHandCard(t.alice(), CARD_ALIA);
        CardView alia2 = t.spawnHandCard(t.alice(), CARD_OUTCAST_MAGE);
        while (t.alice().hand().size() < 7) {
            t.spawnHandCard(t.alice(), CARD_BLOOD_DOLL);
        }
        CardView lib1 = t.spawnLibraryCard(t.alice(), CARD_BLOOD_DOLL);
        CardView lib2 = t.spawnLibraryCard(t.alice(), CARD_BARRENS);
        CardView lib3 = t.spawnLibraryCard(t.alice(), CARD_ARSON);
        t.game().reconcile();

        // Lisandro Giovanni (200840): satisfies Samedi and Ventrue antitribu clan requirements
        assertThat(CardRequirements.meetsClanRequirement("Samedi").test(t.game(), lisandro)).isTrue();
        assertThat(CardRequirements.meetsClanRequirement("Ventrue antitribu").test(t.game(), lisandro)).isTrue();
        assertThat(CardRequirements.meetsClanRequirement("Toreador").test(t.game(), lisandro)).isFalse();

        // Len Konopka (201622) & Tarbaby Jack (201343): ready at start of influence phase -> +2 transfers (1 + 2 = 3)
        assertThat(len.region()).isEqualTo(Region.READY);
        assertThat(tarbaby.region()).isEqualTo(Region.READY);
        t.enterPhase(t.alice(), Phase.INFLUENCE);
        assertThat(t.alice().transfers()).isGreaterThanOrEqualTo(3);

        t.enterMinionPhase(t.alice());

        // Kyoko Shinsegawa (200798): +1 stealth D special hunt steals 1 blood from another ready vampire
        int kyokoBefore = kyoko.blood();
        int bobSabBefore = bobSabbat.blood();
        t.playAction(t.alice(), "200798:special_hunt", kyoko, kyoko,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSabbat));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(kyoko.blood()).isEqualTo(kyokoBefore + 1);
        assertThat(bobSabbat.blood()).isEqualTo(bobSabBefore - 1);

        // Maris Streck (200935): +1 stealth action peeks and rearranges top 5 library cards after resolution (moves lib3 to top)
        assertThat(t.alice().library().getFirst().id()).isEqualTo(lib1.id());
        t.playAction(t.alice(), "200935:rearrange_top5", maris, maris);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(maris.optionalString(CryptCardsMaToMar.MARIS_PEEKED_TOP5)).isPresent();
        t.playAction(t.alice(), "200935:complete_rearrange_top5", t.alice(), maris,
                CardTestHarness.Arg.of(Attributes.TARGET_CARD, lib3));
        assertThat(t.alice().library().getFirst().id()).isEqualTo(lib3.id());
        assertThat(lib2.region()).isEqualTo(Region.LIBRARY);

        // Maris Streck (200935): even while locked, burns 1 blood to give blocking minion +1 intercept when stealth > intercept;
        // Lucas Halton (200868): once/turn burns 1 blood instead of locking for a successful block!
        len.set(Attributes.STEALTH, 1);
        ActionView lenBleed = t.declareBleed(t.alice(), len);
        t.advanceActionTo(ActionState.SELECT_BLOCKERS);
        t.passActionImpulseTo(t.bob());
        t.declareBlock(t.bob(), lucas);
        int marisBefore = maris.blood();
        assertThat(maris.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t, maris, "200935:burn_for_intercept", t.alice())).isTrue();
        t.playAction(t.alice(), "200935:burn_for_intercept", t.alice(), maris);
        assertThat(maris.blood()).isEqualTo(marisBefore - 1);
        assertThat(lenBleed.intercept()).isEqualTo(1);

        int lucasBefore = lucas.blood();
        t.passAllActionImpulse(); // block succeeds -> enters combat (round 1 BEFORE_RANGE), Lucas locked by block
        assertThat(lucas.optionalBoolean(Attributes.LOCKED, false)).isTrue();
        assertThat(isProvidedUsable(t, lucas, "200868:block_stay_unlocked", t.bob())).isTrue();
        t.playAction(t.bob(), "200868:block_stay_unlocked", t.bob(), lucas);
        assertThat(lucas.blood()).isEqualTo(lucasBefore - 1);
        assertThat(lucas.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Marlena (200939): does not lock on recruit ally action, and can perform only 1 recruit ally action/turn
        t.playFirstUsableAction(t.alice(), marlena, alia1);
        assertThat(marlena.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        t.resolveCurrentActionUnblocked();
        assertThat(marlena.optionalBoolean(Attributes.LOCKED, false)).isFalse();
        assertThat(alia2.region()).isEqualTo(Region.HAND);

        // Negative checks placed last since announce() throws:
        // Kyoko does not have the standard hunt action usable and cannot announce it
        kyoko.set(Attributes.LOCKED, false);
        assertThat(t.game().gameActionDefinitions().byId(StandardGameActions.HUNT)
                .isUsable(t.game(), kyoko, kyoko)).isFalse();
        assertThatThrownBy(() -> t.playAction(t.alice(), StandardGameActions.HUNT, kyoko, kyoko))
                .isInstanceOf(EngineInvalidArgumentException.class)
                .hasMessageContaining("Kyoko");
    }

    @Test
    void quincySarahSelenaTupdogAndVirstaniaWork() {
        CardTestHarness t = CardTestHarness.twoPlayer();
        CardView quincy = t.spawnVampire(t.alice(), "201144", 4);
        CardView sarah = t.spawnVampire(t.alice(), "201239", 2);
        CardView selena = t.spawnVampire(t.alice(), "201261", 6);
        CardView tupdog = t.spawnVampire(t.alice(), "201393", 1);
        CardView virstania = t.spawnVampire(t.alice(), "201454", 7);
        CardView visMod = t.spawnHandCard(t.alice(), CARD_VIS_MOD);
        CardView topCrypt = t.spawnCryptCard(t.alice(), VAMP_CAM_SMALL);

        CardView bobMage = t.spawnAlly(t.bob(), CARD_OUTCAST_MAGE, 2);
        CardView bobWerewolf = t.spawnAlly(t.bob(), CARD_WEREWOLF_PACK, 3);
        CardView bobSabbat = t.spawnVampire(t.bob(), VAMP_SABBAT, 5);
        t.game().reconcile();

        t.enterMinionPhase(t.alice());

        // Tupdog (201393): non-unique, Flight, [vis] cards cost -1 blood, D enter combat with any minion
        assertThat(tupdog.card().isUnique()).isFalse();
        assertThat(tupdog.card().get(Disciplines.FLIGHT)).isNotBlank();
        CardCostCalculator.EffectiveCost visCost = CardCostCalculator.effectiveCost(
                new CostModifier.CostContext(
                        t.game(), visMod.card(), visMod, GameActionType.MODIFIER, tupdog, t.alice(), null,
                        1, 0, 0, 0));
        assertThat(visCost.bloodCost()).isZero();

        t.playAction(t.alice(), "201393:enter_combat_any", tupdog, tupdog,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobSabbat));
        t.resolveCurrentActionUnblocked();
        assertThat(t.game().view().currentCombat()).isPresent();
        t.currentCombat().enterEndOfCombat();
        t.finishCombat();

        // Virstania, The Great Mother (201454): slave Gargoyle (Tupdog) frees itself & becomes Independent (+1 stealth),
        // then as non-slave Gargoyle bleeds at +1 bleed costing 1 blood!
        tupdog.set(Attributes.LOCKED, false);
        assertThat(CardRequirements.isSlave().test(t.game(), tupdog)).isTrue();
        t.playAction(t.alice(), "201454:free_slave_gargoyle", tupdog, virstania);
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(CardRequirements.isSlave().test(t.game(), tupdog)).isFalse();
        assertThat(tupdog.enumValue(Attributes.SECT, Sect.class, null).value()).isEqualTo(Sect.INDEPENDENT);

        tupdog.set(Attributes.LOCKED, false);
        tupdog.set(Attributes.BLOOD, 2);
        int bobPoolBefore = t.bob().pool();
        t.playAction(t.alice(), "201454:gargoyle_bleed", tupdog, virstania,
                CardTestHarness.Arg.of(Attributes.TARGET_PLAYER, t.bob()));
        assertThat(t.currentAction().bleedAmount()).isEqualTo(2); // base 1 + Virstania 1
        t.resolveCurrentActionUnblocked();
        assertThat(t.bob().pool()).isEqualTo(bobPoolBefore - 2);
        assertThat(tupdog.blood()).isEqualTo(1); // paid 1 blood

        // Sarah Raines (201239): optional maneuver and optional press vs mage ally (Outcast Mage)
        sarah.set(Attributes.BLOOD, 3);
        CombatView sarahCombat = t.startCombatAtStep(sarah, bobMage, CombatStep.DETERMINE_RANGE, t.alice());
        t.maneuver(t.alice(), t.findCombatEffect("201239:combat").id(), "201239:maneuver", CombatRange.LONG);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        assertThat(sarahCombat.range()).isEqualTo(CombatRange.LONG);
        t.chooseStrike(t.alice(), StrikeKind.NONE);
        t.chooseStrikeDefinition(t.bob(), StrikeKind.SPECIAL, "101337:combat");
        t.advanceCombatTo(CombatStep.PRESS);
        t.pressFromEffect(t.alice(), "201239:combat", "201239:press", PressDirection.CONTINUE);
        t.advanceCombatTo(CombatStep.BEFORE_RANGE);
        assertThat(sarahCombat.round()).isEqualTo(2);
        sarahCombat.enterEndOfCombat();
        t.finishCombat();

        // Selena (201261): damage inflicted by a werewolf (Werewolf Pack) is upgraded to aggravated!
        CombatView selenaCombat = t.startStandaloneCombat(selena, bobWerewolf);
        t.advanceCombatTo(CombatStep.CHOOSE_STRIKES);
        t.chooseStrike(t.alice(), StrikeKind.HAND_STRIKE);
        t.chooseStrike(t.bob(), StrikeKind.HAND_STRIKE);
        t.finishCombat();
        assertThat(selena.region()).isEqualTo(Region.TORPOR); // aggravated damage sent Selena to torpor!
        assertThat(selenaCombat).isNotNull();

        // Quincy, The Trapper (201144): burns predator/prey ally (bobMage) with two +1 stealth D actions
        t.playAction(t.alice(), "201144:trap_ally", quincy, quincy,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMage));
        assertThat(t.currentAction().stealth()).isEqualTo(1);
        t.resolveCurrentActionUnblocked();
        assertThat(bobMage.optionalInteger(CryptCardsPtoQ.QUINCY_TRAP_COUNTERS, 0)).isEqualTo(1);
        assertThat(bobMage.region()).isEqualTo(Region.READY);

        // [ANK 20170202] / NRA: Quincy cannot repeat the same trap action in the same turn; advance to next turn
        t.advanceToNextUnlock(t.alice());
        t.enterMinionPhase(t.alice());
        t.playAction(t.alice(), "201144:trap_ally", quincy, quincy,
                CardTestHarness.Arg.of(Attributes.TARGET_MINION, bobMage));
        t.resolveCurrentActionUnblocked();
        t.pushAndHandle(Events.checkGameState());
        assertThat(bobMage.region()).isEqualTo(Region.ASH_HEAP);

        // Tupdog (201393): after end of controller's minion phase, burns & moves top crypt card to uncontrolled
        t.playAction(t.alice(), StandardGameActions.END_PHASE, t.alice(), t.alice());
        t.pushAndHandle(Events.checkGameState());
        assertThat(tupdog.region()).isEqualTo(Region.ASH_HEAP);
        assertThat(topCrypt.region()).isEqualTo(Region.UNCONTROLLED);
    }

    private static boolean isProvidedUsable(
            CardTestHarness t, CardView provider, String actionId, PlayerView player) {
        return player.gameActionEntries().stream()
                .filter(e -> actionId.equals(e.definition().id()) && provider.id().equals(e.providerId()))
                .anyMatch(e -> e.definition().isUsable(t.game(), provider, player));
    }
}
